package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.addElement;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.overwrite;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.runUntilSettled;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.suppressions;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_CASE;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineFixed;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.JavaFiles;
import com.etk2000.checkstyle.NoArrayTrailingCommaCheck;
import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.ast.AstTestSupport;
import com.etk2000.checkstyle.gradle.CheckstylePlugin;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Filter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

@Isolated
public class CheckstyleFixNoFixTest {
	/** Throws what {@link #THROWN} holds for a file once a long line of it is about to be wrapped, whose events alone have the file as source. */
	public static class FailingWraps implements Filter {
		static final Map<String, Throwable> THROWN = new HashMap<>();

		@Override
		public boolean accept(@Nonnull AuditEvent event) {
			final var thrown = event.getSource() instanceof File file ? THROWN.get(file.getName()) : null;
			if (thrown instanceof Error error)
				throw error;
			if (thrown != null)
				throw (RuntimeException) thrown;
			return true;
		}
	}

	record FixOutput(@Nonnull String content, @Nonnull ApplyFixesResult result) {}

	private static final String BRACED = "do_execute_dry_run_does_not_modify_file";
	/** A class behind the end of a comment spelled with unicode escapes, split so that this file holds no such end. */
	private static final String HIDING_CODE = "/* first \\" + "u002a\\" + "u002f class Hidden {} /* second */";
	private static final String LEFT_ON_DISK = "Rewritten before the failure and left on disk: ";
	private static final String MERGE_SUPPRESSED_LINE_SETTLED =
			String.join("\n", "class T {", "\tprivate int count = 5, total;", "}");
	private static final String ONE_OVER = "rewrap_assign_field_one_over";
	private static final String STOPPED_AFTER_TWO =
			"Stopped after 2 fix passes with files still changing, run the task again to finish them: ";
	private static final String TOPIC = "nofix";
	private static final String VALID_SUPPRESSIONS = suppressions("");

	/** {@link #BRACED} with {@link #ONE_OVER}'s field below its own, so a fix writes a line past the limit in it. */
	@CheckReturnValue
	@Nonnull
	private static String bracedAndOneOver() throws Exception {
		return pipelineSource(BRACED).replace("\n}", "\n" + pipelineSource(ONE_OVER).split("\n")[1] + "\n}");
	}

	/**
	 * The two files in name order. A pass takes files whose paths share a hash bucket in the order they
	 * are listed, so a test swapping their roles to see both orders cannot list one role first.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<File> byName(@Nonnull File first, @Nonnull File second) {
		return Stream.of(first, second).sorted().toList();
	}

	/**
	 * The {@code T.java} of a preferstandardcharsets scenario whose charset report turns on an empty
	 * sibling file the test writes beside it. Alone, the report is an error the slice harnesses fix.
	 */
	@CheckReturnValue
	@Nonnull
	private static String charsetScenarioSource(@Nonnull String scenario) throws Exception {
		return String.join(
				"\n",
				TestResources.readResourceLines(
						"/com/etk2000/checkstyle/inputs/preferstandardcharsets/" + scenario + "/T.java"
				)
		);
	}

	@Nonnull
	private static DefaultConfiguration failingWraps(@Nonnull Map<String, Throwable> thrown) throws Exception {
		FailingWraps.THROWN.clear();
		FailingWraps.THROWN.putAll(thrown);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		config.addChild(new DefaultConfiguration(FailingWraps.class.getName()));
		return config;
	}

	@CheckReturnValue
	@Nonnull
	private static String topicSliceSource(@Nonnull String topic, @Nonnull String caseName) throws Exception {
		return String.join("\n", FixerTestUtil.strippedSlice(topic, caseName));
	}

	@Nonnull
	@TempDir
	Path tempDir;

	private void assertCharsetLiteralWarningLeavesFileUnchanged(@Nonnull String caseName) throws Exception {
		assertCharsetLiteralWarningLeavesSourceUnchanged(pipelineSource(caseName));
	}

	/**
	 * Runs the pipeline on a fixture whose only charset report has to stay a warning, because the
	 * fact that rules out the fix is file-level (an import, a top-level type, a package) and would
	 * leak into every other slice of the topic's whole-file run.
	 */
	private void assertCharsetLiteralWarningLeavesSourceUnchanged(@Nonnull String content) throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		Files.writeString(file.toPath(), content);

		final var charsetReports = runChecks(file).stream()
				.filter(event -> event.getSourceName().endsWith("PreferStandardCharsetsCheck"))
				.map(event -> event.getSeverityLevel().getName() + ": " + event.getMessage())
				.toList();
		assertEquals(
				List.of(
						"warning: Consider 'StandardCharsets.UTF_8' instead of the charset name \"UTF-8\" where a 'Charset' overload accepts it."
				),
				charsetReports
		);
		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
	}

	private void assertSliceUnchangedWithSkips(
			@Nonnull String topic,
			@Nonnull String caseName,
			@Nonnull String fileName,
			@Nonnull Map<String, List<String>> skips
	) throws Exception {
		assertSourceUnchangedWithSkips(topicSliceSource(topic, caseName), fileName, skips);
	}

	/** Runs the pipeline on {@code content} written to {@code fileName}, which must end unchanged with exactly {@code skips}. */
	private void assertSourceUnchangedWithSkips(
			@Nonnull String content, @Nonnull String fileName, @Nonnull Map<String, List<String>> skips
	) throws Exception {
		final var file = tempDir.resolve(fileName).toFile();
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(skips, output.result().skippedReasons());
	}

	@Test
	public void collectJavaFilesEmptyDir() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("empty"));
		final var files = new ArrayList<File>();
		JavaFiles.collect(dir, files);
		assertTrue(files.isEmpty());
	}

	@Test
	public void collectJavaFilesFiltersNonJava() throws Exception {
		final var dir = tempDir.resolve("src");
		TestResources.writeScenario(TOPIC, "collect_java_files_filters_non_java", dir);
		Files.writeString(dir.resolve("B.txt"), "not java");
		final var files = new ArrayList<File>();
		JavaFiles.collect(dir, files);
		assertEquals(2, files.size());
		assertTrue(files.stream().allMatch(f -> f.getName().endsWith(".java")));
	}

	@Test
	public void collectJavaFilesNonExistentDir() throws Exception {
		final var dir = tempDir.resolve("does-not-exist");
		final var files = new ArrayList<File>();
		JavaFiles.collect(dir, files);
		assertTrue(files.isEmpty());
	}

	@Test
	public void collectJavaFilesRecursive() throws Exception {
		final var dir = tempDir.resolve("src");
		TestResources.writeScenario(TOPIC, "collect_java_files_recursive", dir);
		final var files = new ArrayList<File>();
		JavaFiles.collect(dir, files);
		assertEquals(2, files.size());
	}

	@Test
	public void doExecuteDryRunAnotherPassFlag() throws Exception {
		final var file = tempDir.resolve("DryPass.java").toFile();
		Files.writeString(file.toPath(), topicSliceSource("preferstandardcharsets", "for_name_as_charset_argument"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(1, result[0]);
		assertEquals(1, result[1]);
	}

	@Test
	public void doExecuteDryRunDoesNotModifyFile() throws Exception {
		final var file = tempDir.resolve("DryExec.java").toFile();
		final var original = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), original);

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(1, result[1]);
		assertEquals(original, Files.readString(file.toPath()));
	}

	@Test
	public void doExecuteDryRunFixableButAllSkipped() throws Exception {
		final var file = tempDir.resolve("DrySkip.java").toFile();
		Files.writeString(file.toPath(), topicSliceSource("controlflowbraces", "text_block_body_refused"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(0, result[1]);
	}

	@Test
	public void doExecuteDryRunFixableCountMatchesViolations() throws Exception {
		final var file = tempDir.resolve("DryAnnot.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_fixable_count_matches_violations"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
	}

	@Test
	public void doExecuteDryRunReportsAFileItCouldNotProcessWithoutSummarizing() throws Exception {
		final var inputLines = FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE);
		final var brokenInput = String.join("\n", inputLines.subList(0, inputLines.size() - 1));
		final var broken = tempDir.resolve("Broken.java").toFile();
		Files.writeString(broken.toPath(), brokenInput);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			result = CheckstyleFixAction.doExecute(config, true, List.of(broken));
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertEquals(brokenInput, Files.readString(broken.toPath()));
		assertEquals(
				"Skipping " + broken + ": 4:7: mismatched input '<EOF>' expecting '}'" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteDryRunReportsAFileItsFixesLeaveUnparseableAndCountsTheRest() throws Exception {
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		final var broken = tempDir.resolve("BrokenFix.java").toFile();
		final var sound = tempDir.resolve("SoundFix.java").toFile();
		Files.writeString(broken.toPath(), input);
		Files.writeString(sound.toPath(), input);
		final CheckstyleFixer breaksOneFile = (lines, lineIndex, column) -> new FixResult(
				lineIndex,
				lineIndex,
				List.of(FixContext.getFilePath().endsWith(
						"BrokenFix.java"
				) ? "}{" : lines.get(lineIndex).replace(",}", "}"))
		);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			result = CheckstyleFixAction.doExecute(
					config,
					true,
					List.of(broken, sound),
					new ArrayList<>(),
					new HashMap<>(),
					new HashSet<>(),
					new HashSet<>(),
					Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOneFile),
					Map.of()
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[1]);
		assertEquals(input, Files.readString(broken.toPath()));
		assertEquals(input, Files.readString(sound.toPath()));
		assertEquals(
				"NoArrayTrailingCommaCheck fix at " + broken
						+ ":2 left the file unparseable: 2:1: mismatched input '{' expecting <EOF>"
						+ System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteDryRunReturnsCorrectCount() throws Exception {
		final var file = tempDir.resolve("DryCount.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_returns_correct_count"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
	}

	@Test
	public void doExecuteDryRunSuppressesSummaryOutput() throws Exception {
		final var file = tempDir.resolve("DrySilent.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));

		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			CheckstyleFixAction.doExecute(config, true, List.of(file));
		}
		finally {
			System.setOut(origOut);
		}
		assertFalse(captured.toString().contains("Fixed"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"\n", "\r\n", "\r"})
	public void doExecuteFoldsASplitNameInTheFilesLineEnding(@Nonnull String separator) throws Exception {
		final var caseName = "line_break_after_dot_nested_import_strips";
		final var file = tempDir.resolve("Ending.java");
		Files.writeString(file, String.join(separator, FixerTestUtil.strippedSlice("preferimport", caseName)));

		CheckstyleFixAction.doExecute(CheckstyleFixAction.createCheckerConfig(MIN_SDK), false, List.of(file.toFile()));
		assertEquals(
				String.join(separator, TestResources.loadCaseSlice("preferimport", caseName).fixedLines()),
				Files.readString(file)
		);
	}

	@Test
	public void doExecuteForNameStaticImportStaysInItsOwnFile() throws Exception {
		final var dir = tempDir.resolve("pair");
		TestResources.writeScenario(
				"preferstandardcharsets", "do_execute_for_name_static_import_stays_in_its_file", dir
		);
		final var withImport = dir.resolve("A.java").toFile();
		final var inherited = dir.resolve("B.java").toFile();
		final var inheritedSource = Files.readString(inherited.toPath());

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		CheckstyleFixAction.doExecute(config, false, List.of(withImport, inherited));
		assertTrue(Files.readString(withImport.toPath()).contains("return StandardCharsets.UTF_8;"));
		assertEquals(inheritedSource, Files.readString(inherited.toPath()));
	}

	@Test
	public void doExecuteForNameWildcardImportStaysInItsOwnFile() throws Exception {
		final var dir = tempDir.resolve("pair");
		TestResources.writeScenario(
				"preferstandardcharsets", "do_execute_for_name_wildcard_import_stays_in_its_file", dir
		);
		final var withImport = dir.resolve("A.java").toFile();
		final var wildcard = dir.resolve("B.java").toFile();
		final var wildcardSource = Files.readString(wildcard.toPath());

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		CheckstyleFixAction.doExecute(config, false, List.of(withImport, wildcard));
		assertTrue(Files.readString(withImport.toPath()).contains("return StandardCharsets.UTF_8;"));
		assertEquals(wildcardSource, Files.readString(wildcard.toPath()));
	}

	@ParameterizedTest
	@ValueSource(strings = {"\n", "\r\n", "\r"})
	public void doExecuteKeepsTheFilesLineEnding(@Nonnull String separator) throws Exception {
		final var source = pipelineSource("do_execute_dry_run_does_not_modify_file");
		final var lf = tempDir.resolve("Lf.java");
		final var file = tempDir.resolve("Ending.java");
		Files.writeString(lf, source);
		Files.writeString(file, source.replace("\n", separator));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		CheckstyleFixAction.doExecute(config, false, List.of(lf.toFile(), file.toFile()));
		final var fixed = Files.readString(lf);
		assertNotEquals(source, fixed);
		assertEquals(fixed.replace("\n", separator), Files.readString(file));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void doExecuteLeavesAFileHidingCodeAndFixesTheRest(boolean dryRun) throws Exception {
		final var twoViolations = pipelineSource(BRACED).replace("\n}", "\n\tprivate int[] others = {1,};\n}");
		final var hiding = save("Hiding.java", twoViolations + "\n" + HIDING_CODE);
		final var sound = save("Sound.java", pipelineSource(BRACED));
		final var changed = new ArrayList<File>();
		final var unprocessed = new HashSet<File>();
		final var unsettled = new HashSet<>(List.of(hiding, sound));
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final int[] result;
		try {
			result = CheckstyleFixAction.doExecute(
					CheckstyleFixAction.createCheckerConfig(MIN_SDK),
					dryRun,
					List.of(hiding, sound),
					changed,
					new HashMap<>(),
					unprocessed,
					unsettled,
					Map.of(NoArrayTrailingCommaCheck.class.getName(), new NoArrayTrailingCommaFixer()),
					Map.of()
			);
		}
		finally {
			System.setOut(origOut);
		}
		assertArrayEquals(new int[]{0, 1, 0}, result);
		assertEquals(twoViolations + "\n" + HIDING_CODE, Files.readString(hiding.toPath()));
		assertEquals(List.of(sound), changed);
		assertEquals(Set.of(), unprocessed);
		assertEquals(Set.of(sound), unsettled);
		final var out = captured.toString();
		if (dryRun)
			assertEquals("", out);
		else {
			assertEquals("Fixed 1 violations in 1 files (2 skipped)", out.lines().findFirst().orElseThrow());
			assertTrue(out.contains(SkipMessages.FIX_HIDDEN_CODE), out);
		}
	}

	@Test
	public void doExecuteSkipsAFileThatDoesNotParseAndFixesTheRest() throws Exception {
		final var inputLines = FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE);
		// the same source without its closing brace, so it stops parsing while the trailing
		// whitespace stays exactly where a line-based module reports it without one
		final var brokenInput = String.join("\n", inputLines.subList(0, inputLines.size() - 1));
		final var broken = tempDir.resolve("Broken.java").toFile();
		final var sound = tempDir.resolve("Sound.java").toFile();
		Files.writeString(broken.toPath(), brokenInput);
		Files.writeString(sound.toPath(), String.join("\n", inputLines));
		final var changed = new ArrayList<File>();
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			result = CheckstyleFixAction.doExecute(
					config,
					false,
					List.of(broken, sound),
					changed,
					new HashMap<>(),
					new HashSet<>(),
					new HashSet<>(),
					CheckstyleFixAction.FIXERS,
					CheckstyleFixAction.MODULE_ID_FIXERS
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertEquals(brokenInput, Files.readString(broken.toPath()));
		assertEquals(
				String.join(
						"\n",
						TestResources.loadCaseSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE).fixedLines()
				),
				Files.readString(sound.toPath())
		);
		assertEquals(List.of(sound), changed);
		assertEquals(
				"Skipping " + broken + ": 4:7: mismatched input '<EOF>' expecting '}'" + System.lineSeparator()
						+ "Could not process: [" + broken + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteThrowsWhenItsFixesLeaveAFileUnparseable() throws Exception {
		final var file = tempDir.resolve("BrokenFix.java").toFile();
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), input);
		final CheckstyleFixer breaksTheParse =
				(lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("}{"));
		final var changed = new ArrayList<File>();
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final FixBrokeParseError error;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			error = assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.doExecute(
							config,
							false,
							List.of(file),
							changed,
							new HashMap<>(),
							new HashSet<>(),
							new HashSet<>(),
							Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksTheParse),
							Map.of()
					)
			);
		}
		finally {
			System.setOut(origOut);
		}
		assertEquals(
				"NoArrayTrailingCommaCheck fix at " + file
						+ ":2 left the file unparseable: 2:1: mismatched input '{' expecting <EOF>",
				error.getMessage()
		);
		assertEquals(input, Files.readString(file.toPath()));
		assertEquals(List.of(), changed);
		assertEquals("", captured.toString());
	}

	@Test
	public void doExecuteWritesAFileItsFixesLeaveParseable() throws Exception {
		final var file = tempDir.resolve("SoundFix.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));
		final var changed = new ArrayList<File>();
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(
				config,
				false,
				List.of(file),
				changed,
				new HashMap<>(),
				new HashSet<>(),
				new HashSet<>(),
				Map.of(NoArrayTrailingCommaCheck.class.getName(), new NoArrayTrailingCommaFixer()),
				Map.of()
		);
		assertEquals(List.of(file), changed);
		assertEquals(1, result[1]);
		assertFalse(Files.readString(file.toPath()).contains(",}"));
	}

	@Test
	public void doExecuteZeroViolationsReturnsZeros() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("no_violations"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(0, result[1]);
	}

	@Test
	public void e2eMixedFixableAndUnfixableViolations() throws Exception {
		final var file = tempDir.resolve("E2EMixed.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("mixed_two_fixable_one_skipped"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));

		assertEquals(2, result[1]);
	}

	@Test
	public void e2eMultipleFilesAggregatesCount() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("multi"));
		final var f1 = dir.resolve("A.java").toFile();
		final var f2 = dir.resolve("B.java").toFile();
		Files.writeString(f1.toPath(), pipelineSource("all_fixable_single_violation"));
		Files.writeString(f2.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(f1, f2));
		assertEquals(2, result[1]);
	}

	@Test
	public void fixUntilSettledAtMaxPassesCountsAnEarlierWrapOnce() throws Exception {
		final var changing = save("A.java", bracedAndOneOver());
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var calls = new AtomicInteger();
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, settled),
				3,
				(lines, lineIndex, column) -> calls.incrementAndGet() == 2 ? new SkipResult("settled for one pass") : addElement(lines, lineIndex)
		);
		assertEquals(4, run.passes());
		assertEquals(List.of("Rewrapped 2 long lines in 2 files"), run.rewraps());
		assertEquals(
				Set.of(changing),
				run.filesNamedAfter(
						"Stopped after 4 fix passes with files still changing, run the task again to finish them: "
				)
		);
	}

	@Test
	public void fixUntilSettledAtMaxPassesHonorsLineLengthSuppressions() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		save("suppressions.xml", suppressions("<suppress checks=\"LineLength\" files=\"B\\.java\" />"));
		final var config = CheckstyleFixAction.createCheckerConfig(
				MIN_SDK, CheckstylePlugin.UNLIMITED, LineLength.DEFAULT_MAX_LINE_LENGTH, tempDir.toFile()
		);
		final var run = runUntilSettled(
				config, List.of(changing, settled), 2, (lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(
				pipelineSource(ONE_OVER).replace("3000000000l", "3000000000L"), Files.readString(settled.toPath())
		);
		assertEquals(List.of(), run.rewraps());
		assertEquals(Set.of(changing), run.filesNamedAfter(STOPPED_AFTER_TWO));
	}

	@Test
	public void fixUntilSettledAtMaxPassesLeavesAFileChangedInTheLastPass() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var fixed = save("B.java", pipelineSource(ONE_OVER));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, fixed),
				1,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(1, run.passes());
		assertEquals(pipelineSource(ONE_OVER).replace("3000000000l", "3000000000L"), Files.readString(fixed.toPath()));
		assertEquals(List.of(), run.rewraps());
		assertEquals(
				Set.of(changing, fixed),
				run.filesNamedAfter(
						"Stopped after 1 fix passes with files still changing, run the task again to finish them: "
				)
		);
	}

	@Test
	public void fixUntilSettledAtMaxPassesLeavesTheLongLineOfAFileStillChanging() throws Exception {
		final var changing = save("A.java", bracedAndOneOver());
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing),
				2,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(
				bracedAndOneOver().replace("{1, 2,}", "{1, 2, 3, 3,}").replace("3000000000l", "3000000000L"),
				Files.readString(changing.toPath())
		);
		assertEquals(List.of(), run.rewraps());
	}

	@Test
	public void fixUntilSettledAtMaxPassesPrintsNoRewrapWithoutLongLines() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource("do_execute_suppressed_upper_ell"));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, settled),
				2,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(List.of(), run.rewraps());
		assertEquals(Set.of(changing), run.filesNamedAfter(STOPPED_AFTER_TWO));
	}

	@Test
	public void fixUntilSettledAtMaxPassesThrowsWhenTheWrapFails() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var suppressions = save("suppressions.xml", VALID_SUPPRESSIONS);
		final var calls = new AtomicInteger();
		final var config = CheckstyleFixAction.createCheckerConfig(
				MIN_SDK, CheckstylePlugin.UNLIMITED, LineLength.DEFAULT_MAX_LINE_LENGTH, tempDir.toFile()
		);
		final CheckstyleFixer breaksTheSuppressions = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 2)
				overwrite(suppressions, "<suppressions><suppress");
			return addElement(lines, lineIndex);
		};
		final var run = runUntilSettled(config, List.of(changing, settled), 2, breaksTheSuppressions);
		assertInstanceOf(CheckstyleException.class, run.thrown());
		assertEquals(0, run.thrown().getSuppressed().length);
		assertEquals(Set.of(changing, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledAtMaxPassesWrappedFileOwingBraces() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource("rewrap_assign_braceless_body"));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, settled),
				2,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(
				pipelineSource("rewrap_assign_braceless_body").replace("3000000000l + ", "3000000000L\n\t\t\t\t\t+ "),
				Files.readString(settled.toPath())
		);
		assertEquals(Set.of(changing, settled), run.filesNamedAfter(STOPPED_AFTER_TWO));
	}

	@CsvSource({"100", "120"})
	@ParameterizedTest
	public void fixUntilSettledAtMaxPassesWrapsSettledFiles(int limit) throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, limit, null),
				List.of(changing, settled),
				2,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(2, run.passes());
		assertEquals(pipelineSource(BRACED).replace("{1, 2,}", "{1, 2, 3, 3,}"), Files.readString(changing.toPath()));
		assertEquals(pipelineFixed(ONE_OVER), Files.readString(settled.toPath()));
		assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
		assertEquals(Set.of(changing, settled), run.filesNamedAfter(STOPPED_AFTER_TWO));
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, LineLength.max(), "the run left its limit set on this thread");
	}

	@Test
	public void fixUntilSettledCleanFileRunsOnePass() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		final var source = pipelineSource("no_violations");
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(
				1,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(source, Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledDoesNotRecheckUnwritableFile() throws Exception {
		final var file = tempDir.resolve("ReadOnly.java").toFile();
		final var source = pipelineSource("do_execute_dry_run_returns_correct_count");
		Files.writeString(file.toPath(), source);
		assertTrue(file.setWritable(false));
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final IOException error;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(
							config,
							List.of(file),
							CheckstyleFixAction.MAX_FIX_PASSES,
							CheckstyleFixAction.FIXERS,
							CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			file.setWritable(true);
			System.setErr(origErr);
		}
		assertEquals(
				"Fixed and wrote every readable file; could not process 1 of them, listed above", error.getMessage()
		);
		assertEquals(source, Files.readString(file.toPath()));
		assertTrue(
				captured.toString().contains(
						"Could not write " + file.getAbsolutePath() + ": " + AccessDeniedException.class.getName()
				),
				captured::toString
		);
		assertEquals(
				1,
				captured.toString().lines().filter(line -> line.startsWith("Could not write ")).count(),
				captured::toString
		);
	}

	@Test
	public void fixUntilSettledLeavesAFileHidingCodeWithALongLine() throws Exception {
		final var source = pipelineSource(ONE_OVER) + "\n" + HIDING_CODE;
		final var hiding = save("Hiding.java", source);
		final var sound = save("Sound.java", pipelineSource(ONE_OVER));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK), List.of(hiding, sound), CheckstyleFixAction.MAX_FIX_PASSES, new NoArrayTrailingCommaFixer()
		);
		assertNull(run.thrown());
		assertEquals(source, Files.readString(hiding.toPath()));
		assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
		assertEquals("", run.err());
	}

	@Test
	public void fixUntilSettledLeavesAnUntouchedLongLine() throws Exception {
		final var file = tempDir.resolve("Untouched.java").toFile();
		final var source = pipelineSource("rewrap_untouched_long_line_only");
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(
				1,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(source, Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledLeavesNoResolverBehind() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var longCall = "name(ctx.getString(R.string." + "x".repeat(70) + ", first, second))";
		final var source = String.join(
				"\n",
				"import android.content.Context;",
				"",
				"class T {",
				"\tvoid names(Context ctx) {",
				"\t\tfinal String[] names = {" + longCall + ",};",
				"\t}",
				"}"
		);
		final var wrapped = save("B.java", source);
		final var commaFixer = new NoArrayTrailingCommaFixer();
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, wrapped),
				2,
				(lines, lineIndex, column) -> lines.get(lineIndex).contains("getString")
						? commaFixer.fix(lines, lineIndex, column)
						: addElement(lines, lineIndex)
		);
		assertNull(run.thrown());
		assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
		assertFalse(AstTestSupport.holdsResolver());
	}

	@Test
	public void fixUntilSettledMaxPassesZeroStillRunsOnce() throws Exception {
		final var file = tempDir.resolve("Stats.java").toFile();
		final var fx = TestResources.loadCaseSlice(PIPELINE_TOPIC, "fix_until_settled_one_pass_merge_suppressed_line");
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(
				1,
				CheckstyleFixAction.fixUntilSettled(
						config, List.of(file), 0, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(String.join("\n", fx.fixedLines()), Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledRechecksOnlyRewrittenFiles() throws Exception {
		final var fixed = tempDir.resolve("Fixed.java").toFile();
		final var skipped = tempDir.resolve("Skipped.java").toFile();
		final var skippedSource = topicSliceSource("controlflowbraces", "text_block_body_refused");
		Files.writeString(fixed.toPath(), pipelineSource("do_execute_dry_run_returns_correct_count"));
		Files.writeString(skipped.toPath(), skippedSource);

		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final int passes;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			passes = CheckstyleFixAction.fixUntilSettled(
					config,
					List.of(fixed, skipped),
					CheckstyleFixAction.MAX_FIX_PASSES,
					CheckstyleFixAction.FIXERS,
					CheckstyleFixAction.MODULE_ID_FIXERS
			);
		}
		finally {
			System.setOut(origOut);
		}
		// a pass that re-checked the skip-only file would print its own "Fixed 0 violations" summary
		assertEquals(2, passes);
		assertEquals(
				1, captured.toString().lines().filter(line -> line.startsWith("Fixed ")).count(), captured::toString
		);
		assertEquals(skippedSource, Files.readString(skipped.toPath()));
	}

	/**
	 * A run cut off with its one file still changing wraps nothing. One whose last allowed pass finds
	 * nothing to fix still wraps, and the pass checking the wrapped file runs past {@code maxPasses}.
	 */
	@CsvSource({
			"1, 1, false, true",
			"2, 3, true, false"
	})
	@ParameterizedTest
	public void fixUntilSettledRewrapAtMaxPasses(
			int maxPasses, int expectedPasses, boolean wrapped, boolean stopped
	) throws Exception {
		final var file = tempDir.resolve("OneOver.java").toFile();
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_assign_field_one_over");
		final var source = String.join("\n", slice.inputLines());
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(
					expectedPasses,
					CheckstyleFixAction.fixUntilSettled(
							config,
							List.of(file),
							maxPasses,
							CheckstyleFixAction.FIXERS,
							CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(
				wrapped ? String.join("\n", slice.fixedLines()) : source.replace("3000000000l", "3000000000L"),
				Files.readString(file.toPath())
		);
		assertEquals(
				stopped
						? "Stopped after " + expectedPasses
								+ " fix passes with files still changing, run the task again to finish them: ["
								+ file.getAbsoluteFile() + "]" + System.lineSeparator()
						: "",
				captured.toString()
		);
	}

	/**
	 * The pass that only wraps the long line is not one of {@code maxPasses}: the pass after it adds
	 * the braces the wrapped body owes, and one more finds nothing left when the limit allows it.
	 */
	@CsvSource({
			"2, 3, true",
			"3, 4, false"
	})
	@ParameterizedTest
	public void fixUntilSettledRewrapOnlyPassIsNotOneOfMaxPasses(
			int maxPasses, int expectedPasses, boolean stopped
	) throws Exception {
		final var file = tempDir.resolve("Braceless.java").toFile();
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_assign_braceless_body");
		Files.writeString(file.toPath(), String.join("\n", slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(
					expectedPasses,
					CheckstyleFixAction.fixUntilSettled(
							config,
							List.of(file),
							maxPasses,
							CheckstyleFixAction.FIXERS,
							CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(String.join("\n", slice.fixedLines()), Files.readString(file.toPath()));
		assertEquals(
				stopped
						? "Stopped after " + expectedPasses
								+ " fix passes with files still changing, run the task again to finish them: ["
								+ file.getAbsoluteFile() + "]" + System.lineSeparator()
						: "",
				captured.toString()
		);
	}

	/**
	 * A line counts once however many steps wrapped it, two lines of the same text twice, and a file
	 * once however many lines; nothing is printed when nothing was wrapped.
	 */
	@CsvSource({
			"rewrap_assign_field_at_budget, 1, 2, ''",
			"rewrap_assign_field_one_over, 2, 3, Rewrapped 2 long lines in 2 files",
			"rewrap_comment_moved_then_assign_break, 1, 3, Rewrapped 1 long lines in 1 files",
			"rewrap_comment_two_lines_of_one_statement, 1, 3, Rewrapped 2 long lines in 1 files",
			"rewrap_two_identical_touched_long_lines, 1, 3, Rewrapped 2 long lines in 1 files",
			"rewrap_two_touched_long_lines, 1, 3, Rewrapped 2 long lines in 1 files"
	})
	@ParameterizedTest
	public void fixUntilSettledRewrapSummary(
			@Nonnull String caseName, int fileCount, int expectedPasses, @Nonnull String expected
	) throws Exception {
		final var files = new ArrayList<File>();
		for (var i = 0; i < fileCount; ++i) {
			final var file = tempDir.resolve("Summary" + i + ".java").toFile();
			Files.writeString(file.toPath(), pipelineSource(caseName));
			files.add(file);
		}
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final int passes;
		try {
			passes = CheckstyleFixAction.fixUntilSettled(
					config,
					files,
					CheckstyleFixAction.MAX_FIX_PASSES,
					CheckstyleFixAction.FIXERS,
					CheckstyleFixAction.MODULE_ID_FIXERS
			);
		}
		finally {
			System.setOut(origOut);
		}
		assertEquals(expectedPasses, passes);
		assertEquals(
				expected.isEmpty() ? List.of() : List.of(expected),
				captured.toString().lines().filter(line -> line.startsWith("Rewrapped ")).toList()
		);
	}

	/**
	 * Each file's long lines are weighed against that file's own text before the fixes, so a line a
	 * fix produced is wrapped though another file of the run holds the same text untouched.
	 */
	@Test
	public void fixUntilSettledRewrapWeighsEachFileAgainstItsOwnSource() throws Exception {
		final var untouchedSlice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_untouched_beside_touched");
		final var fixedSlice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_assign_field_one_over");
		final var untouchedSource = String.join("\n", untouchedSlice.inputLines());
		final var fixedSource = String.join("\n", fixedSlice.inputLines());
		assertTrue(
				untouchedSource.startsWith(fixedSource.replace("3000000000l", "3000000000L").replace("\n}", "")),
				"the fix in the second file must produce the long line the first holds untouched"
		);
		final var untouched = tempDir.resolve("Untouched.java").toFile();
		final var fixed = tempDir.resolve("Fixed.java").toFile();
		Files.writeString(untouched.toPath(), untouchedSource);
		Files.writeString(fixed.toPath(), fixedSource);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(
				3,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(untouched, fixed),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(String.join("\n", untouchedSlice.fixedLines()), Files.readString(untouched.toPath()));
		assertEquals(String.join("\n", fixedSlice.fixedLines()), Files.readString(fixed.toPath()));
	}

	@Test
	public void fixUntilSettledSettlesEveryFile() throws Exception {
		final var stats = tempDir.resolve("Stats.java").toFile();
		final var clean = tempDir.resolve("Clean.java").toFile();
		final var cleanSource = pipelineSource("no_violations");
		Files.writeString(stats.toPath(), pipelineSource("fix_until_settled_one_pass_merge_suppressed_line"));
		Files.writeString(clean.toPath(), cleanSource);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(
					3,
					CheckstyleFixAction.fixUntilSettled(
							config,
							List.of(stats, clean),
							CheckstyleFixAction.MAX_FIX_PASSES,
							CheckstyleFixAction.FIXERS,
							CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(MERGE_SUPPRESSED_LINE_SETTLED, Files.readString(stats.toPath()));
		assertEquals(cleanSource, Files.readString(clean.toPath()));
		assertFalse(captured.toString().contains("Stopped after"), captured::toString);
	}

	/**
	 * The one-pass output is spelled out here: it leaves {@code debug} below the non-final fields,
	 * which FieldSortingCheck rejects in a lint-clean fixture.
	 */
	@Test
	public void fixUntilSettledStopsAtMaxPasses() throws Exception {
		final var file = tempDir.resolve("Player.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("fix_until_settled_one_pass_merge_stale_line"));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(
					1,
					CheckstyleFixAction.fixUntilSettled(
							config, List.of(file), 1, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		final var afterOnePass = String.join(
				"\n",
				"class T {",
				"\t// reset on connect",
				"\tprivate int retries = 0, volume = 5;",
				"\tprivate final boolean debug = false;",
				"}"
		);
		assertEquals(afterOnePass, Files.readString(file.toPath()));
		assertEquals(
				"Stopped after 1 fix passes with files still changing, run the task again to finish them: ["
						+ file.getAbsoluteFile() + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowCountsAnEarlierWrap() throws Exception {
		final var breaks = save("A.java", bracedAndOneOver());
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksOnPassThree = (lines, lineIndex, column) -> switch (calls.incrementAndGet()) {
			case 1 -> addElement(lines, lineIndex);
			case 2 -> new SkipResult("settled for one pass");
			default -> new FixResult(lineIndex, lineIndex, List.of("}{"));
		};
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(breaks, settled),
				CheckstyleFixAction.MAX_FIX_PASSES,
				breaksOnPassThree
		);
		assertInstanceOf(FixBrokeParseError.class, run.thrown());
		assertEquals(List.of("Rewrapped 2 long lines in 2 files"), run.rewraps());
		assertEquals(Set.of(breaks, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledThrowFromTheSettleWrapIsNotRetried() throws Exception {
		final var file = save("A.java", bracedAndOneOver());
		final var suppressions = save("suppressions.xml", VALID_SUPPRESSIONS);
		final var calls = new AtomicInteger();
		final var config = CheckstyleFixAction.createCheckerConfig(
				MIN_SDK, CheckstylePlugin.UNLIMITED, LineLength.DEFAULT_MAX_LINE_LENGTH, tempDir.toFile()
		);
		final CheckstyleFixer breaksTheSuppressions = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 1)
				return addElement(lines, lineIndex);
			overwrite(suppressions, "<suppressions><suppress");
			return new SkipResult("settled");
		};
		final var run =
				runUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, breaksTheSuppressions);
		assertInstanceOf(CheckstyleException.class, run.thrown());
		assertEquals(0, run.thrown().getSuppressed().length);
		assertEquals(Set.of(file), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledThrowKeepsEarlierPassesWrites() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassTwo.java").toFile();
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksOnPassTwo = (lines, lineIndex, column) -> new FixResult(
				lineIndex,
				lineIndex,
				List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}") : "}{")
		);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOnPassTwo),
						Map.of()
				)
		);
		assertEquals(2, calls.get());
		assertEquals(input.replace("{1, 2,}", "{1, 2, 3,}"), Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledThrowLeavesAFileWithAPendingFix() throws Exception {
		final var fixedFirst = new HashSet<Boolean>();
		for (var breaker : List.of("A.java", "B.java")) {
			final var breaks = save(breaker, pipelineSource(BRACED));
			final var pending = save(breaker.equals("A.java") ? "B.java" : "A.java", bracedAndOneOver());
			final var breakerCalls = new AtomicInteger();
			final var pendingCalls = new AtomicInteger();
			final CheckstyleFixer breaksOneFile = (lines, lineIndex, column) -> {
				if (lines.size() > 3) {
					pendingCalls.incrementAndGet();
					return addElement(lines, lineIndex);
				}
				return breakerCalls.incrementAndGet() == 1
						? addElement(lines, lineIndex)
						: new FixResult(lineIndex, lineIndex, List.of("}{"));
			};
			final var run = runUntilSettled(
					CheckstyleFixAction.createCheckerConfig(MIN_SDK),
					byName(breaks, pending),
					CheckstyleFixAction.MAX_FIX_PASSES,
					breaksOneFile
			);
			assertInstanceOf(FixBrokeParseError.class, run.thrown());
			assertTrue(Files.readString(pending.toPath()).contains("a = 3000000000L;"));
			assertEquals(List.of(), run.rewraps());
			fixedFirst.add(pendingCalls.get() == 2);
		}
		assertEquals(Set.of(true, false), fixedFirst, "one of the two orders never ran");
	}

	@Test
	public void fixUntilSettledThrowLeavesTheBrokenFileAlone() throws Exception {
		final var file = save("A.java", bracedAndOneOver());
		final var calls = new AtomicInteger();
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(file),
				CheckstyleFixAction.MAX_FIX_PASSES,
				(lines, lineIndex, column) -> calls.incrementAndGet() == 1 ? addElement(lines, lineIndex) : new FixResult(lineIndex, lineIndex, List.of("}{"))
		);
		assertInstanceOf(FixBrokeParseError.class, run.thrown());
		assertEquals(
				bracedAndOneOver().replace("{1, 2,}", "{1, 2, 3,}").replace("3000000000l", "3000000000L"),
				Files.readString(file.toPath())
		);
		assertEquals(List.of(), run.rewraps());
	}

	@Test
	public void fixUntilSettledThrowNamesTheFilesAlreadyWritten() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassTwo.java").toFile();
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksOnPassTwo = (lines, lineIndex, column) -> new FixResult(
				lineIndex,
				lineIndex,
				List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}") : "}{")
		);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOnPassTwo);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(
							config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of()
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(
				"Rewritten before the failure and left on disk: [" + file.getAbsoluteFile() + "]"
						+ System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowNamesTheFileTheFailingPassAlreadyWrote() throws Exception {
		final var first = tempDir.resolve("A.java").toFile();
		final var second = tempDir.resolve("B.java").toFile();
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(first.toPath(), input);
		Files.writeString(second.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksTheSecondFile = (lines, lineIndex, column) -> new FixResult(
				lineIndex,
				lineIndex,
				List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace(",}", "}") : "}{")
		);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksTheSecondFile);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(
							config, List.of(first, second), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of()
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(2, calls.get());
		// the listener groups by file name in a HashMap, so which of the two is fixed first depends
		// on the temp directory's path: the one still holding the input is the one that broke
		final var written = Files.readString(first.toPath()).equals(input) ? second : first;
		assertEquals(
				"Rewritten before the failure and left on disk: [" + written.getAbsoluteFile() + "]"
						+ System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowOfAnotherErrorWrapsSettledFiles() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var error = new InternalError("not survivable");
		final var calls = new AtomicInteger();
		final CheckstyleFixer throwsOnPassThree = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 3)
				throw error;
			return addElement(lines, lineIndex);
		};
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, settled),
				CheckstyleFixAction.MAX_FIX_PASSES,
				throwsOnPassThree
		);
		assertSame(error, run.thrown());
		assertEquals(pipelineFixed(ONE_OVER), Files.readString(settled.toPath()));
	}

	@Test
	public void fixUntilSettledThrowOnTheFirstPassWrapsNothing() throws Exception {
		final var breaks = save("A.java", pipelineSource(BRACED));
		final var other = save("B.java", pipelineSource(ONE_OVER));
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(breaks, other),
				CheckstyleFixAction.MAX_FIX_PASSES,
				(lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("}{"))
		);
		assertInstanceOf(FixBrokeParseError.class, run.thrown());
		// whether its fix landed depends on which of the two the pass took first
		assertEquals(pipelineSource(ONE_OVER), Files.readString(other.toPath()).replace("3000000000L", "3000000000l"));
		assertEquals(List.of(), run.rewraps());
	}

	@Test
	public void fixUntilSettledThrowOnThePassThatWroteNothingNamesNoFile() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassOne.java").toFile();
		final var input = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), input);
		final CheckstyleFixer breaks = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("}{"));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaks);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(
							config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of()
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals("", captured.toString());
		assertEquals(input, Files.readString(file.toPath()));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void fixUntilSettledThrowOutOfMemoryWrapsNothing(boolean asCause) throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var outOfMemory = new OutOfMemoryError("out of heap");
		final var error = asCause ? new Error("wrapped", outOfMemory) : outOfMemory;
		final var calls = new AtomicInteger();
		final CheckstyleFixer throwsOnPassThree = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 3)
				throw error;
			return addElement(lines, lineIndex);
		};
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(changing, settled),
				CheckstyleFixAction.MAX_FIX_PASSES,
				throwsOnPassThree
		);
		assertSame(error, run.thrown());
		assertEquals(
				pipelineSource(ONE_OVER).replace("3000000000l", "3000000000L"), Files.readString(settled.toPath())
		);
		assertEquals(List.of(), run.rewraps());
		assertEquals(Set.of(changing, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledThrowsAfterTheLastPassWhenCheckstyleCouldNotProcessAFile() throws Exception {
		final var inputLines = FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE);
		final var brokenInput = String.join("\n", inputLines.subList(0, inputLines.size() - 1));
		final var firstBroken = tempDir.resolve("FirstBroken.java").toFile();
		final var secondBroken = tempDir.resolve("SecondBroken.java").toFile();
		final var settles = tempDir.resolve("Settles.java").toFile();
		Files.writeString(firstBroken.toPath(), brokenInput);
		Files.writeString(secondBroken.toPath(), brokenInput);
		Files.writeString(settles.toPath(), pipelineSource("fix_until_settled_one_pass_merge_suppressed_line"));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var files = List.of(firstBroken, secondBroken, settles);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(
							config,
							files,
							CheckstyleFixAction.MAX_FIX_PASSES,
							CheckstyleFixAction.FIXERS,
							CheckstyleFixAction.MODULE_ID_FIXERS
					)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(
				"Fixed and wrote every readable file; could not process 2 of them, listed above", error.getMessage()
		);
		assertEquals(MERGE_SUPPRESSED_LINE_SETTLED, Files.readString(settles.toPath()));
		assertEquals(brokenInput, Files.readString(firstBroken.toPath()));
		assertEquals(brokenInput, Files.readString(secondBroken.toPath()));
		// later passes re-check only the rewritten file, so the two are counted once over the run
		// rather than once per pass
		assertEquals(
				1,
				captured.toString().lines().filter(line -> line.startsWith("Could not process: ")).count(),
				captured::toString
		);
		assertTrue(captured.toString().contains("Rewritten and left on disk: [" + settles + "]"), captured::toString);
	}

	/** The VM can throw one shared error twice, and a throwable cannot suppress itself. */
	@Test
	public void fixUntilSettledThrowSuppressesNoErrorThrownTwice() throws Exception {
		final var changing = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var error = new InternalError("thrown twice");
		final var calls = new AtomicInteger();
		final CheckstyleFixer throwsOnPassThree = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 3)
				throw error;
			return addElement(lines, lineIndex);
		};
		final var run = runUntilSettled(
				failingWraps(Map.of("B.java", error)),
				List.of(changing, settled),
				CheckstyleFixAction.MAX_FIX_PASSES,
				throwsOnPassThree
		);
		assertSame(error, run.thrown());
		assertEquals(0, error.getSuppressed().length);
		assertEquals(Set.of(changing, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledThrowSurvivesAFailingWrap() throws Exception {
		final var breaks = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var suppressions = save("suppressions.xml", VALID_SUPPRESSIONS);
		final var calls = new AtomicInteger();
		final var config = CheckstyleFixAction.createCheckerConfig(
				MIN_SDK, CheckstylePlugin.UNLIMITED, LineLength.DEFAULT_MAX_LINE_LENGTH, tempDir.toFile()
		);
		final CheckstyleFixer breaksBoth = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() < 3)
				return addElement(lines, lineIndex);
			overwrite(suppressions, "<suppressions><suppress");
			return new FixResult(lineIndex, lineIndex, List.of("}{"));
		};
		final var run =
				runUntilSettled(config, List.of(breaks, settled), CheckstyleFixAction.MAX_FIX_PASSES, breaksBoth);
		assertInstanceOf(FixBrokeParseError.class, run.thrown());
		assertEquals(1, run.thrown().getSuppressed().length);
		assertInstanceOf(CheckstyleException.class, run.thrown().getSuppressed()[0]);
		assertEquals(Set.of(breaks, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	/** A warning is never fixed, so a file left with nothing else is settled whether the failing pass had reached it or not. */
	@Test
	public void fixUntilSettledThrowWrapsAFileLeftWithAWarning() throws Exception {
		final var warned = pipelineSource("test_prefer_import_unreadable_scope_warning_not_fixed");
		final var source = warned.replaceFirst("\n", "\n" + pipelineSource(ONE_OVER).split("\n")[1] + "\n\n");
		for (var breaker : List.of("A.java", "B.java")) {
			final var breaks = save(breaker, pipelineSource(BRACED));
			final var settled = save(breaker.equals("A.java") ? "B.java" : "A.java", source);
			final var calls = new AtomicInteger();
			final var run = runUntilSettled(
					CheckstyleFixAction.createCheckerConfig(MIN_SDK),
					List.of(breaks, settled),
					CheckstyleFixAction.MAX_FIX_PASSES,
					(lines, lineIndex, column) -> calls.incrementAndGet() == 1 ? addElement(lines, lineIndex) : new FixResult(lineIndex, lineIndex, List.of("}{"))
			);
			assertInstanceOf(FixBrokeParseError.class, run.thrown());
			assertEquals(
					source.replace(" = 3000000000l;", " =\n\t\t\t3000000000L;"), Files.readString(settled.toPath())
			);
		}
	}

	/** The failing pass leaves the other file's only error as it is, so that file is settled once the pass has reached it. */
	@Test
	public void fixUntilSettledThrowWrapsAFileWhoseErrorsWereAllSkipped() throws Exception {
		final var reachedFirst = new HashSet<Boolean>();
		for (var breaker : List.of("A.java", "B.java")) {
			final var breaks = save(breaker, pipelineSource(BRACED));
			final var skipped = save(breaker.equals("A.java") ? "B.java" : "A.java", bracedAndOneOver());
			final var breakerCalls = new AtomicInteger();
			final var skippedCalls = new AtomicInteger();
			final CheckstyleFixer breaksOneFile = (lines, lineIndex, column) -> {
				if (lines.size() > 3) {
					skippedCalls.incrementAndGet();
					return new SkipResult("left as is");
				}
				return breakerCalls.incrementAndGet() == 1
						? addElement(lines, lineIndex)
						: new FixResult(lineIndex, lineIndex, List.of("}{"));
			};
			final var run = runUntilSettled(
					CheckstyleFixAction.createCheckerConfig(MIN_SDK),
					byName(breaks, skipped),
					CheckstyleFixAction.MAX_FIX_PASSES,
					breaksOneFile
			);
			assertInstanceOf(FixBrokeParseError.class, run.thrown());
			final var reached = skippedCalls.get() == 2;
			if (reached) {
				assertEquals(
						bracedAndOneOver().replace(" = 3000000000l;", " =\n\t\t\t3000000000L;"),
						Files.readString(skipped.toPath())
				);
				assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
			}
			reachedFirst.add(reached);
		}
		assertEquals(Set.of(true, false), reachedFirst, "one of the two orders never ran");
	}

	/** The settled file was clean in the very pass that breaks, or already in the one before it. */
	@CsvSource({"2", "3"})
	@ParameterizedTest
	public void fixUntilSettledThrowWrapsSettledFilesFirst(int breakingPass) throws Exception {
		final var breaks = save("A.java", pipelineSource(BRACED));
		final var settled = save("B.java", pipelineSource(ONE_OVER));
		final var calls = new AtomicInteger();
		final var run = runUntilSettled(
				CheckstyleFixAction.createCheckerConfig(MIN_SDK),
				List.of(breaks, settled),
				CheckstyleFixAction.MAX_FIX_PASSES,
				(lines, lineIndex, column) -> calls.incrementAndGet() < breakingPass ? addElement(lines, lineIndex) : new FixResult(lineIndex, lineIndex, List.of("}{"))
		);
		assertInstanceOf(FixBrokeParseError.class, run.thrown());
		assertEquals(pipelineFixed(ONE_OVER), Files.readString(settled.toPath()));
		assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
		assertEquals(Set.of(breaks, settled), run.filesNamedAfter(LEFT_ON_DISK));
	}

	/** Out of memory ends the wraps at once, keeping a failure of an earlier one, so the order of the two files shows. */
	@Test
	public void fixUntilSettledWrapOutOfMemoryStopsTheWraps() throws Exception {
		final var suppressed = new HashSet<List<Throwable>>();
		final var failure = new IllegalStateException("cannot wrap");
		for (var failing : List.of("A.java", "B.java")) {
			final var other = failing.equals("A.java") ? "B.java" : "A.java";
			final var files = byName(save(failing, pipelineSource(ONE_OVER)), save(other, pipelineSource(ONE_OVER)));
			final var outOfMemory = new OutOfMemoryError("out of heap");
			final var run = runUntilSettled(
					failingWraps(Map.of(failing, failure, other, outOfMemory)),
					files,
					CheckstyleFixAction.MAX_FIX_PASSES,
					(lines, lineIndex, column) -> addElement(lines, lineIndex)
			);
			assertSame(outOfMemory, run.thrown());
			suppressed.add(List.of(outOfMemory.getSuppressed()));
		}
		assertEquals(Set.of(List.of(), List.of(failure)), suppressed);
	}

	@ParameterizedTest
	@ValueSource(strings = {"A.java", "B.java"})
	public void fixUntilSettledWrapsTheFilesBesideOneItsWrapFailsOn(@Nonnull String failing) throws Exception {
		final var fails = save(failing, pipelineSource(ONE_OVER));
		final var other = save(failing.equals("A.java") ? "B.java" : "A.java", pipelineSource(ONE_OVER));
		final var failure = new IllegalStateException("cannot wrap");
		final var run = runUntilSettled(
				failingWraps(Map.of(failing, failure)),
				List.of(fails, other),
				CheckstyleFixAction.MAX_FIX_PASSES,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertSame(failure, run.thrown());
		assertEquals(pipelineSource(ONE_OVER).replace("3000000000l", "3000000000L"), Files.readString(fails.toPath()));
		assertEquals(pipelineFixed(ONE_OVER), Files.readString(other.toPath()));
		assertEquals(List.of("Rewrapped 1 long lines in 1 files"), run.rewraps());
		assertEquals(Set.of(fails, other), run.filesNamedAfter(LEFT_ON_DISK));
	}

	@Test
	public void fixUntilSettledWrapThrowsTheFirstFailureWithTheOthersSuppressed() throws Exception {
		final var files = List.of(save("A.java", pipelineSource(ONE_OVER)), save("B.java", pipelineSource(ONE_OVER)));
		final var error = new InternalError("cannot wrap");
		final var exception = new IllegalStateException("cannot wrap");
		final var run = runUntilSettled(
				failingWraps(Map.of("A.java", error, "B.java", exception)),
				files,
				CheckstyleFixAction.MAX_FIX_PASSES,
				(lines, lineIndex, column) -> addElement(lines, lineIndex)
		);
		assertEquals(Set.of(error, exception), Set.of(run.thrown(), run.thrown().getSuppressed()[0]));
		assertEquals(1, run.thrown().getSuppressed().length);
	}

	@Nonnull
	private List<AuditEvent> runChecks(@Nonnull File file) throws Exception {
		return FullPipelineRunner.runChecks(file, MIN_SDK);
	}

	@Nonnull
	private FixOutput runFixAndGetResult(@Nonnull File file) throws Exception {
		final var violations = runChecks(file);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		return new FixOutput(String.join("\n", lines), result);
	}

	@Nonnull
	private File save(@Nonnull String name, @Nonnull String content) throws Exception {
		return Files.writeString(tempDir.resolve(name), content).toFile();
	}

	@Test
	public void testAllSkippedHasReasons() throws Exception {
		assertSliceUnchangedWithSkips(
				"controlflowbraces",
				"text_block_body_refused",
				"AllSkipped.java",
				Map.of("ControlFlowBracesCheck", List.of(SkipMessages.CONTROL_FLOW_SKIP_TEXT_BLOCK))
		);
	}

	@Test
	public void testApplyFixesSkipsUnknownViolations() throws Exception {
		final var file = tempDir.resolve("Unknown.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));

		final var violations = runChecks(file);
		assertFalse(violations.isEmpty());

		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, Map.of(), Map.of());
		assertEquals(0, result.fixCount());
		assertEquals(Map.of("NoArrayTrailingCommaCheck", List.of(SkipMessages.FIX_NO_FIXER)), result.skippedReasons());
	}

	/** The name is respelled as a unicode escape here: the fixture file cannot spell one. */
	@Test
	public void testArrayTypeStyleEscapedNameSkipped() throws Exception {
		final var file = tempDir.resolve("ArrTypeStyleEscapedName.java").toFile();
		final var input = topicSliceSource("arraytypestyle", "simple_c_style").replace("field", "\\" + "u0061");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(
				Map.of("ArrayTypeStyleCheck", List.of(SkipMessages.ARRAY_TYPE_STYLE_SKIP_UNICODE_ESCAPE)),
				output.result().skippedReasons()
		);
	}

	@Test
	public void testArrayTypeStyleMultiVarDepthMismatchSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"arraytypestyle",
				"multi_var_mixed_depth_one_then_two",
				"ArrTypeStyleMultiVarDepth.java",
				Map.of(
						"ArrayTypeStyleCheck",
						List.of(
								SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE,
								SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE
						)
				)
		);
	}

	@Test
	public void testArrayTypeStyleMultiVarWithInitializerSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"arraytypestyle",
				"main",
				"ArrTypeStyleMultiVarInit.java",
				Map.of(
						"ArrayTypeStyleCheck", List.of(SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE, SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE),
						"PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY, SkipMessages.FIX_SEVERITY)
				)
		);
	}

	@Test
	public void testBraceOwnLineTextBlockSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"braceownline",
				"gnu_indent_text_block_content_unshiftable",
				"BraceOwnLineTextBlock.java",
				Map.of("BraceOwnLineCheck", List.of(SkipMessages.BRACE_OWN_LINE_SKIP_TEXT_BLOCK))
		);
	}

	@Test
	public void testCleanFileNoViolationsNoReasons() throws Exception {
		assertSourceUnchangedWithSkips(pipelineSource("no_violations"), "Clean.java", Map.of());
	}

	/** The char is respelled as a unicode-escaped quote here: the fixture file cannot spell one. */
	@Test
	public void testControlFlowElseIfSplitEscapedDelimiterSkipped() throws Exception {
		final var file = tempDir.resolve("ElseIfSplitEscapedDelimiter.java").toFile();
		final var input = pipelineSource(
				"test_control_flow_else_if_split_escaped_delimiter_skipped"
		).replace("Q", "\\" + "u0022");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(
				Map.of("ControlFlowBracesCheck", List.of(SkipMessages.CONTROL_FLOW_SKIP_ESCAPED_DELIMITER)),
				output.result().skippedReasons()
		);
	}

	@CsvSource({
			"preferbulkoperation, for_each_add_all_braceless, PreferBulkOperationCheck",
			"preferspecificapi, runtime_as_list_fresh_reference_array_of_three_warns, PreferSpecificApiCheck",
			"preferspecificapi, unmodifiable_as_list_fresh_array_of_three_warns, PreferSpecificApiCheck"
	})
	@ParameterizedTest
	public void testCopyingCollectionRewriteWarningLeftUnfixed(
			@Nonnull String topic, @Nonnull String caseName, @Nonnull String check
	) throws Exception {
		assertSliceUnchangedWithSkips(topic, caseName, "T.java", Map.of(check, List.of(SkipMessages.FIX_SEVERITY)));
	}

	/** The declared name is respelled as a unicode escape here: the fixture file cannot spell one. */
	@Test
	public void testExplicitInitializationEarlierWriteEscapedNameSkipped() throws Exception {
		final var file = tempDir.resolve("ExplicitInitEarlierWriteEscapedName.java").toFile();
		final var input = topicSliceSource("explicitinitialization", "earlier_call_writer").replace(
				"int count", "int \\" + "u0063ount"
		);
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(
				Map.of("ExplicitInitializationCheck", List.of(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE)),
				output.result().skippedReasons()
		);
	}

	@Test
	public void testExplicitInitializationEarlierWriteSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"explicitinitialization",
				"earlier_call_writer",
				"T.java",
				Map.of("ExplicitInitializationCheck", List.of(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE))
		);
	}

	@Test
	public void testExplicitInitializationStaticSingletonSkipped() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("test_explicit_initialization_static_singleton_skipped"),
				"T.java",
				Map.of("ExplicitInitializationCheck", List.of(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE))
		);
	}

	@Test
	public void testExplicitInitializationSuperConstructorOverrideSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"explicitinitialization",
				"super_constructor_override_writes",
				"T.java",
				Map.of("ExplicitInitializationCheck", List.of(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE))
		);
	}

	@Test
	public void testFieldConsolidationWrappingPreExistingMultiLineNotFlagged() throws Exception {
		final var file = tempDir.resolve("FieldConsPreWrap.java").toFile();
		final var content = pipelineSource("test_field_consolidation_wrapping_pre_existing_multi_line_not_flagged");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
	}

	@Test
	public void testFieldSortingEnumAlreadySorted() throws Exception {
		final var file = tempDir.resolve("SortedEnum.java").toFile();
		final var content = pipelineSource("test_field_sorting_enum_already_sorted");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
	}

	@Test
	public void testFieldSortingEnumOrderWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("EnumOrder.java").toFile();
		final var content = topicSliceSource("fieldsorting", "reorder_two_constants_warns");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(Map.of("FieldSortingCheck", List.of(SkipMessages.FIX_SEVERITY)), output.result().skippedReasons());
	}

	/** {@code #} stands for a backslash: this file cannot spell a unicode escape. */
	@ParameterizedTest
	@ValueSource(strings = {
			"// first #u002a#u002f second",
			"/* first #u0041 second */",
			"/*#u002f first */",
			"/* first ##u002a/ second */",
			"class Extra { String text = \"/* #u002a#u002f\"; }",
			"class Extra { char star = '#u002a', slash = '#u002f'; }",
			"class Extra { String text = \"\"\"\n\t\t/* #u002a#u002f\n\t\t\"\"\"; }",
			"// first #u0041 second",
			"// first ##u000a second",
			"// first #user second",
			"/* first #u000a second */",
			"class Extra { String text = \"#u005c#u005c\"; }",
			"class Extra { String text = \"#u005cn\"; }",
			"class Extra { String text = \"can#u0027t\"; }",
			"class Extra { char quote = '#u0022'; }"
	})
	public void testHiddenCodeNearMissesStillFixed(@Nonnull String harmless) throws Exception {
		final var output =
				runFixAndGetResult(save("Harmless.java", pipelineSource(BRACED) + "\n" + harmless.replace('#', '\\')));
		assertTrue(output.content().contains("{1, 2}"), output.content());
		assertTrue(
				output.result().skippedReasons().values().stream().noneMatch(reasons ->
						reasons.contains(SkipMessages.FIX_HIDDEN_CODE)
				),
				() -> output.result().skippedReasons().toString()
		);
	}

	@CsvSource({
			"arraytypestyle, simple_c_style, ArrayTypeStyleCheck",
			"braceownline, class_extends_implements_multiline, BraceOwnLineCheck",
			"constructorassignmentorder, alphabetical_simple, ConstructorAssignmentOrderCheck",
			"explicitinitialization, earlier_call_private_non_writer, ExplicitInitializationCheck",
			"finallocalvariable, add_final_after_two_tabs, FinalLocalVariableCheck",
			"noarraytrailingcomma, remove_trailing_comma_inline, NoArrayTrailingCommaCheck",
			"noenumtrailingsemicolon, annotated_enum, NoEnumTrailingSemicolonCheck",
			"preferprefixincrement, array_operand, PreferPrefixIncrementCheck",
			"prefervar, local_generic_class_diamond, PreferVarCheck",
			"redundantequalitybranch, assign_bare_collapse, RedundantEqualityBranchCheck",
			"redundantimport, delete_first_line, RedundantImportCheck",
			"unusedimports, deletes_import_with_trailing_line_comment, UnusedImportsCheck"
	})
	@ParameterizedTest
	public void testHiddenCodeRefusesTheFile(
			@Nonnull String topic, @Nonnull String caseName, @Nonnull String checkName
	) throws Exception {
		final var source = topicSliceSource(topic, caseName);
		final var fixable = runFixAndGetResult(save("Fixable.java", source));
		assertNotEquals(source, fixable.content());

		final var output = runFixAndGetResult(save("Hiding.java", source + "\n" + HIDING_CODE));
		assertEquals(source + "\n" + HIDING_CODE, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(Set.of(SkipMessages.FIX_HIDDEN_CODE), Set.copyOf(output.result().skippedReasons().get(checkName)));
	}

	/** {@code #} stands for a backslash: this file cannot spell a unicode escape. */
	@ParameterizedTest
	@ValueSource(strings = {
			"/* first *#u002f class Hidden {} /* second */",
			"/* first #u002a/ class Hidden {} /* second */",
			"/** first #u002a#u002f class Hidden {} /** second */",
			"/* first\n#u002A#uu002F class Hidden {} /* second */",
			"class Extra {} /* plain */ /* first #u002a#u002f class Hidden {} /* second */",
			"// first #u000a class Hidden {}",
			"// first #uu000D class Hidden {}",
			"class Extra { String text = \"a#u0022; String hidden = #u0022b\"; }",
			"class Extra { String text = \"#u005c\" + \"; void hidden() {} // \";\n}",
			"class Extra { char mark = '#u005c''; }",
			"class Extra { String text = \"\"\"\n\t\ta#u0022\"\"; String hidden = \"\"#u0022\n\t\tb\"\"\"; }"
	})
	public void testHiddenCodeSpellings(@Nonnull String hiding) throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource(BRACED) + "\n" + hiding.replace('#', '\\'),
				"Hiding.java",
				Map.of("NoArrayTrailingCommaCheck", List.of(SkipMessages.FIX_HIDDEN_CODE))
		);
	}

	@Test
	public void testLineCountSuppressionCommentRefusesPreferImport() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferimport",
				"line_count_prefer_import_refused",
				"LineCount.java",
				Map.of("PreferImportCheck", List.of(SkipMessages.FIX_LINE_COUNT_SUPPRESSION))
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"line_count_after_text_block_refused",
			"line_count_block_comment_after_text_block_refused",
			"line_count_block_comment_spanning_lines_refused",
			"line_count_over_run_refused",
			"line_count_signed_over_run_refused",
			"line_count_zero_above_run_refused"
	})
	public void testLineCountSuppressionCommentRefusesTheFile(@Nonnull String caseName) throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource(caseName),
				"LineCount.java",
				Map.of("FieldConsolidationCheck", List.of(SkipMessages.FIX_LINE_COUNT_SUPPRESSION))
		);
	}

	@Test
	public void testMultilineClosePullupCommentSkip() throws Exception {
		assertSliceUnchangedWithSkips(
				"multilinecallformatting",
				"lambda_not_on_closing_line_trailing_comment_skip",
				"MultilineClosePullupComment.java",
				Map.of("MultilineCallFormattingCheck", List.of(SkipMessages.MULTILINE_PUT_SKIP_COMMENT))
		);
	}

	@Test
	public void testMultilineOpenCloseLiteralSeparatorSkip() throws Exception {
		assertSliceUnchangedWithSkips(
				"multilinecallformatting",
				"open_close_block_comment_url_separator_skip",
				"MultilineOpenCloseLiteralSeparator.java",
				Map.of(
						"MultilineCallFormattingCheck",
						List.of(
								SkipMessages.MULTILINE_ARGS_SKIP_LITERAL_SEPARATOR,
								SkipMessages.MULTILINE_ARGS_SKIP_LITERAL_SEPARATOR
						)
				)
		);
	}

	@Test
	public void testMultilinePullUpTailCommentSkip() throws Exception {
		assertSliceUnchangedWithSkips(
				"multilinecallformatting",
				"lambda_not_on_opening_line_trailing_comment_skip",
				"MultilinePullUpTailComment.java",
				Map.of(
						"MultilineCallFormattingCheck",
						List.of(
								SkipMessages.MULTILINE_PUT_SKIP_COMMENT_JOIN,
								SkipMessages.MULTILINE_PUT_SKIP_COMMENT_JOIN
						)
				)
		);
	}

	@Test
	public void testMultilineStackedClosersAlignedWithOpeningLine() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("multiline_stacked_closers_aligned_with_opening_line"), "StackedClosers.java", Map.of()
		);
	}

	@Test
	public void testNoViolations() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("test_no_violations"));

		final var violations = runChecks(file);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	/** No file of the Android module imports {@code android.R}, so the app's own {@code R} may take the short name and the report stays a warning. */
	@Test
	public void testPreferImportAndroidRWarningNotFixed() throws Exception {
		Files.createDirectories(tempDir.resolve("src/main/java/com/example"));
		Files.writeString(tempDir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		assertSourceUnchangedWithSkips(
				"package com.example;\n\nclass Foo {\n\tandroid.R r;\n}",
				"src/main/java/com/example/Foo.java",
				Map.of("PreferImportCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	/** The full-pipeline slices drop unused imports, so they cannot show UnusedImports reporting the import of {@code Ann}. */
	@Test
	public void testPreferImportAnnotatedLaterAlternativeNotFixed() throws Exception {
		assertSourceUnchangedWithSkips(
				String.join(
						"\n",
						"import com.foo.Ann;",
						"",
						"class T {",
						"\tvoid read(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (IllegalStateException | java.util.@Ann NoSuchElementException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"}"
				),
				"T.java",
				Map.of("PreferImportCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferImportQualifierAnnotationSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferimport",
				"annotated_middle_segment_imported_fqn_skip",
				"T.java",
				Map.of("PreferImportCheck", List.of(SkipMessages.IMPORT_SKIP_QUALIFIER_ANNOTATION))
		);
	}

	@Test
	public void testPreferImportSplitNameDirectiveSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferimport",
				"split_name_directive_line_comment_skip",
				"T.java",
				Map.of(
						"PreferImportCheck", List.of(SkipMessages.IMPORT_SKIP_UNMOVABLE_COMMENT),
						"UnusedImportsCheck", List.of(SkipMessages.UNUSED_IMPORTS_NOW_USED)
				)
		);
	}

	@Test
	public void testPreferImportUnreadableScopeWarningNotFixed() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("test_prefer_import_unreadable_scope_warning_not_fixed"),
				"T.java",
				Map.of("PreferImportCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferMathMethodSkipsMultilineTernaryWithComment() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefermathmethod",
				"ternary_multiline_comment_line_before_question_skip",
				"MathMulti.java",
				Map.of("PreferMathMethodCheck", List.of(SkipMessages.MATH_METHOD_SKIP))
		);
	}

	/** An enum constant is typed as its enum, so a {@code get(0)} it declares is not a list's. */
	@Test
	public void testPreferSpecificApiEnumConstantGetZeroNotReported() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferspecificapi", "enum_constant_receiver_not_reported_qualified", "T.java", Map.of()
		);
	}

	@Test
	public void testPreferSpecificApiStripOnSameFileTypeNotReported() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("test_prefer_specific_api_strip_on_same_file_type_not_reported"),
				"StripSameFile.java",
				Map.of()
		);
	}

	/** {@code super.label} reads the nearest supertype's field, whose type does not resolve, not the farther {@code String} one. */
	@Test
	public void testPreferSpecificApiSuperFieldHiddenByAnUnresolvableFieldNotReported() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferspecificapi", "super_field_hidden_by_a_nearer_field_not_reported", "T.java", Map.of()
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameCommentSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferstandardcharsets",
				"for_name_comment_inside_call",
				"ForNameComment.java",
				Map.of(
						"PreferStandardCharsetsCheck",
						Collections.nCopies(5, SkipMessages.PREFER_STANDARD_CHARSETS_SKIP_FOR_NAME_COMMENT)
				)
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameInheritedBareCallWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged(
				"test_prefer_standard_charsets_for_name_inherited_bare_call_warns"
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameMultilineSkipped() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferstandardcharsets",
				"for_name_argument_on_its_own_line",
				"ForNameMultiline.java",
				Map.of(
						"PreferStandardCharsetsCheck",
						List.of(SkipMessages.PREFER_STANDARD_CHARSETS_SKIP_FOR_NAME_MULTILINE)
				)
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameStaticStarImportWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged(
				"test_prefer_standard_charsets_for_name_static_star_import_warns"
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameTopLevelCharsetClassNotReported() throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content =
				pipelineSource("test_prefer_standard_charsets_for_name_top_level_charset_class_not_reported");
		Files.writeString(file.toPath(), content);

		assertEquals(
				List.of(),
				runChecks(file).stream().filter(event ->
						event.getSourceName().endsWith("PreferStandardCharsetsCheck")
				).toList()
		);
		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
	}

	@Test
	public void testPreferStandardCharsetsForNameWildcardImportInPackageWarns() throws Exception {
		assertCharsetLiteralWarningLeavesSourceUnchanged(
				pipelineSource("test_prefer_standard_charsets_for_name_wildcard_import_in_package_warns")
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameWildcardImportSiblingCharsetWarns() throws Exception {
		Files.writeString(tempDir.resolve("Charset.java"), "");
		assertCharsetLiteralWarningLeavesSourceUnchanged(charsetScenarioSource("wildcard_import_sibling_charset"));
	}

	@Test
	public void testPreferStandardCharsetsLiteralWarningNotFixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"preferstandardcharsets",
				"literal_plain_string_parameters",
				"CharsetLiteralWarn.java",
				Map.of("PreferStandardCharsetsCheck", Collections.nCopies(9, SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferStandardCharsetsSiblingShimWarns() throws Exception {
		Files.writeString(tempDir.resolve("StandardCharsets.java"), "");
		assertCharsetLiteralWarningLeavesSourceUnchanged(charsetScenarioSource("sibling_standard_charsets_shim"));
	}

	@Test
	public void testPreferStandardCharsetsStandardCharsetsForeignImportWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged(
				"test_prefer_standard_charsets_standard_charsets_foreign_import_warns"
		);
	}

	@Test
	public void testPreferStandardCharsetsStandardCharsetsTopLevelShimWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged(
				"test_prefer_standard_charsets_standard_charsets_top_level_shim_warns"
		);
	}

	@Test
	public void testPreferStandardCharsetsUnreadableStaticOnDemandOwnerNotFixed() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("test_prefer_standard_charsets_unreadable_static_on_demand_owner_not_fixed"),
				"T.java",
				Map.of("PreferStandardCharsetsCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferStaticImportLineCommentInSpanSkipped() throws Exception {
		// the check needs two occurrences before it reports at all, so both of them skip
		assertSliceUnchangedWithSkips(
				"preferstaticimport",
				"line_comment_in_span",
				"T.java",
				Map.of(
						"PreferStaticImportCheck",
						List.of(
								SkipMessages.PREFER_STATIC_IMPORT_SKIP_UNSLICEABLE,
								SkipMessages.PREFER_STATIC_IMPORT_SKIP_UNSLICEABLE
						)
				)
		);
	}

	@Test
	public void testPreferVarNarrowingWithoutUsesNotFixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefervar",
				"narrowing_new_without_uses_warns",
				"NarrowingWarn.java",
				Map.of("PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferVarPrimitiveWideningMethodWarnsUnfixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefervar",
				"primitive_local_method_widening_warns",
				"WideningWarn.java",
				Map.of(
						"PreferVarCheck",
						List.of(
								SkipMessages.FIX_SEVERITY,
								SkipMessages.FIX_SEVERITY,
								SkipMessages.FIX_SEVERITY,
								SkipMessages.FIX_SEVERITY
						)
				)
		);
	}

	@Test
	public void testPreferVarReceiverOverloadWarningNotFixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefervar",
				"receiver_collection_remove_int_warns",
				"ReceiverWarn.java",
				Map.of("PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferVarTernaryArgumentWarningNotFixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefervar",
				"overload_selection_through_a_ternary_true_arm_warns",
				"TernaryWarn.java",
				Map.of("PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferVarTryResourceWarningNotFixed() throws Exception {
		assertSliceUnchangedWithSkips(
				"prefervar",
				"try_resource_overload_selection_changes_warns",
				"TryResourceWarn.java",
				Map.of("PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testPreferVarWarningNotFixed() throws Exception {
		assertSourceUnchangedWithSkips(
				pipelineSource("test_prefer_var_warning_not_fixed"),
				"VarWarn.java",
				Map.of("PreferVarCheck", List.of(SkipMessages.FIX_SEVERITY))
		);
	}

	@Test
	public void testUnusedImportUnterminatedBlockCommentSkipped() throws Exception {
		assertSourceUnchangedWithSkips(
				String.join(
						"\n",
						TestResources.readResourceLines(
								"/com/etk2000/checkstyle/inputs/unusedimports/InputUnusedImportsUnterminatedBlockComment.java"
						)
				),
				"UnusedImportUnterminatedBlockComment.java",
				Map.of("UnusedImportsCheck", List.of(SkipMessages.UNUSED_IMPORTS_MALFORMED))
		);
	}

	@Test
	public void writeAtomicallyFailedMoveLeavesNoTemporaryFile() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("Dir.java"));
		Files.writeString(dir.resolve("child"), "kept");
		assertThrows(IOException.class, () -> CheckstyleFixAction.writeAtomically(dir, "new"));
		try (var listing = Files.list(tempDir)) {
			assertEquals(List.of(dir), listing.toList());
		}
		assertEquals("kept", Files.readString(dir.resolve("child")));
	}

	@Test
	public void writeAtomicallyKeepsPermissions() throws Exception {
		final var file = tempDir.resolve("Perms.java");
		Files.writeString(file, "old");
		final var permissions = PosixFilePermissions.fromString("rw-r-----");
		Files.setPosixFilePermissions(file, permissions);
		CheckstyleFixAction.writeAtomically(file, "new");
		assertEquals("new", Files.readString(file));
		assertEquals(permissions, Files.getPosixFilePermissions(file));
		try (var listing = Files.list(tempDir)) {
			assertEquals(List.of(file), listing.toList());
		}
	}

	@Test
	public void writeAtomicallyRefusesUnwritableFile() throws Exception {
		final var file = tempDir.resolve("ReadOnly.java");
		Files.writeString(file, "old");
		assertTrue(file.toFile().setWritable(false));
		try {
			assertThrows(AccessDeniedException.class, () -> CheckstyleFixAction.writeAtomically(file, "new"));
		}
		finally {
			file.toFile().setWritable(true);
		}
		assertEquals("old", Files.readString(file));
		try (var listing = Files.list(tempDir)) {
			assertEquals(List.of(file), listing.toList());
		}
	}

	@Test
	public void writeAtomicallyWritesInPlaceInDirectoryTakingNoNewFiles() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("locked"));
		final var file = Files.writeString(dir.resolve("Locked.java"), "old");
		assertTrue(dir.toFile().setWritable(false));
		try {
			CheckstyleFixAction.writeAtomically(file, "new");
		}
		finally {
			dir.toFile().setWritable(true);
		}
		assertEquals("new", Files.readString(file));
		try (var listing = Files.list(dir)) {
			assertEquals(List.of(file), listing.toList());
		}
	}

	/** A new inode would leave the other link holding the old text. */
	@Test
	public void writeAtomicallyWritesInPlaceThroughHardLink() throws Exception {
		final var file = Files.writeString(tempDir.resolve("Linked.java"), "old");
		final var link = Files.createLink(tempDir.resolve("Other.java"), file);
		final var inode = Files.readAttributes(file, BasicFileAttributes.class).fileKey();
		CheckstyleFixAction.writeAtomically(file, "new");
		assertEquals("new", Files.readString(link));
		assertEquals(inode, Files.readAttributes(file, BasicFileAttributes.class).fileKey());
		try (var listing = Files.list(tempDir)) {
			assertEquals(List.of(file, link), listing.sorted().toList());
		}
	}

	@Test
	public void writeAtomicallyWritesThroughSymlink() throws Exception {
		final var real = Files.writeString(tempDir.resolve("Real.java"), "old");
		final var link = Files.createSymbolicLink(tempDir.resolve("Link.java"), real);
		CheckstyleFixAction.writeAtomically(link, "new");
		assertTrue(Files.isSymbolicLink(link));
		assertEquals("new", Files.readString(real));
		try (var listing = Files.list(tempDir)) {
			assertEquals(List.of(link, real), listing.sorted().toList());
		}
	}
}