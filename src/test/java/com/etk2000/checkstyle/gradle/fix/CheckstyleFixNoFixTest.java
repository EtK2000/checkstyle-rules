package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.NoArrayTrailingCommaCheck;
import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import javax.annotation.Nonnull;

@Isolated
public class CheckstyleFixNoFixTest {
	record FixOutput(@Nonnull String content, @Nonnull ApplyFixesResult result) {}

	private static final String TOPIC = "nofix";

	@TempDir
	Path tempDir;

	/**
	 * Runs the pipeline on a fixture whose only charset report has to stay a warning, because the
	 * fact that rules out the fix is file-level (an import, a top-level type, a package) and would
	 * leak into every other slice of the topic's whole-file run.
	 */
	private void assertCharsetLiteralWarningLeavesFileUnchanged(@Nonnull String caseName) throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, caseName);
		Files.writeString(file.toPath(), content);

		final var charsetReports = runChecks(file).stream()
				.filter(event -> event.getSourceName().endsWith("PreferStandardCharsetsCheck"))
				.map(event -> event.getSeverityLevel().getName() + ": " + event.getMessage())
				.toList();
		assertEquals(
				List.of("warning: Consider 'StandardCharsets.UTF_8' instead of the charset name \"UTF-8\" where a 'Charset' overload accepts it."),
				charsetReports
		);
		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
	}

	private void assertUnchangedWithSkip(@Nonnull String caseName, @Nonnull String checkName, @Nonnull String reason) throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, caseName);
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(Map.of(checkName, List.of(reason)), output.result().skippedReasons());
	}

	@Test
	public void collectJavaFilesEmptyDir() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("empty"));
		final var files = new ArrayList<File>();
		CheckstyleFixAction.collectJavaFiles(dir, files);
		assertTrue(files.isEmpty());
	}

	@Test
	public void collectJavaFilesFiltersNonJava() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("src"));
		Files.writeString(dir.resolve("A.java"), TestResources.loadCaseSource(TOPIC, "collect_java_files_filters_non_java_a"));
		Files.writeString(dir.resolve("B.txt"), "not java");
		Files.writeString(dir.resolve("C.java"), TestResources.loadCaseSource(TOPIC, "collect_java_files_filters_non_java_c"));
		final var files = new ArrayList<File>();
		CheckstyleFixAction.collectJavaFiles(dir, files);
		assertEquals(2, files.size());
		assertTrue(files.stream().allMatch(f -> f.getName().endsWith(".java")));
	}

	@Test
	public void collectJavaFilesNonExistentDir() throws Exception {
		final var dir = tempDir.resolve("does-not-exist");
		final var files = new ArrayList<File>();
		CheckstyleFixAction.collectJavaFiles(dir, files);
		assertTrue(files.isEmpty());
	}

	@Test
	public void collectJavaFilesRecursive() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("src"));
		final var sub = Files.createDirectory(dir.resolve("sub"));
		Files.writeString(dir.resolve("A.java"), TestResources.loadCaseSource(TOPIC, "collect_java_files_recursive_a"));
		Files.writeString(sub.resolve("B.java"), TestResources.loadCaseSource(TOPIC, "collect_java_files_recursive_b"));
		final var files = new ArrayList<File>();
		CheckstyleFixAction.collectJavaFiles(dir, files);
		assertEquals(2, files.size());
	}

	@Test
	public void doExecuteDryRunAnotherPassFlag() throws Exception {
		final var file = tempDir.resolve("DryPass.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_second_pass_flag"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(1, result[0]);
		assertEquals(1, result[1]);
	}

	@Test
	public void doExecuteDryRunDoesNotModifyFile() throws Exception {
		final var file = tempDir.resolve("DryExec.java").toFile();
		final var original = TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_does_not_modify_file");
		Files.writeString(file.toPath(), original);

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(1, result[1]);
		assertEquals(original, Files.readString(file.toPath()));
	}

	@Test
	public void doExecuteDryRunFixableButAllSkipped() throws Exception {
		final var file = tempDir.resolve("DrySkip.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_fixable_but_all_skipped"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(0, result[1]);
	}

	@Test
	public void doExecuteDryRunFixableCountMatchesViolations() throws Exception {
		final var file = tempDir.resolve("DryAnnot.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_fixable_count_matches_violations"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
	}

	@Test
	public void doExecuteDryRunReportsAFileItCouldNotProcessWithoutSummarizing() throws Exception {
		final var inputLines = TestResources.loadCase("integration", "trailing_whitespace").inputLines();
		final var brokenInput = String.join("\n", inputLines.subList(0, inputLines.size() - 1));
		final var broken = tempDir.resolve("Broken.java").toFile();
		Files.writeString(broken.toPath(), brokenInput);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			result = CheckstyleFixAction.doExecute(config, true, List.of(broken));
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertEquals(brokenInput, Files.readString(broken.toPath()));
		assertEquals(
				"Skipping " + broken + ": 2:8: mismatched input '<EOF>' expecting '}'" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteDryRunReportsAFileItsFixesLeaveUnparseableAndCountsTheRest() throws Exception {
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		final var broken = tempDir.resolve("BrokenFix.java").toFile();
		final var sound = tempDir.resolve("SoundFix.java").toFile();
		Files.writeString(broken.toPath(), input);
		Files.writeString(sound.toPath(), input);
		final CheckstyleFixer breaksOneFile = (lines, lineIndex, column) -> new FixResult(
				lineIndex,
				lineIndex,
				List.of(FixContext.getFilePath().endsWith("BrokenFix.java") ? "}{" : lines.get(lineIndex).replace(",}", "}"))
		);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			result = CheckstyleFixAction.doExecute(config, true, List.of(broken, sound), new ArrayList<>(), Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOneFile), Map.of());
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[1]);
		assertEquals(input, Files.readString(broken.toPath()));
		assertEquals(input, Files.readString(sound.toPath()));
		assertEquals(
				"NoArrayTrailingCommaCheck fix at " + broken + ":2 left the file unparseable: 2:1: mismatched input '{' expecting <EOF>" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteDryRunReturnsCorrectCount() throws Exception {
		final var file = tempDir.resolve("DryCount.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_returns_correct_count"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
	}

	@Test
	public void doExecuteDryRunSuppressesSummaryOutput() throws Exception {
		final var file = tempDir.resolve("DrySilent.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_suppresses_summary_output"));

		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			CheckstyleFixAction.doExecute(config, true, List.of(file));
		}
		finally {
			System.setOut(origOut);
		}
		assertFalse(captured.toString().contains("Fixed"));
	}

	@Test
	public void doExecuteForNameStaticImportStaysInItsOwnFile() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("pair"));
		final var withImport = dir.resolve("A.java").toFile();
		final var inherited = dir.resolve("B.java").toFile();
		Files.writeString(withImport.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_for_name_static_import_stays_in_its_file_a"));
		final var inheritedSource = TestResources.loadCaseSource(TOPIC, "do_execute_for_name_static_import_stays_in_its_file_b");
		Files.writeString(inherited.toPath(), inheritedSource);

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		CheckstyleFixAction.doExecute(config, false, List.of(withImport, inherited));
		assertTrue(Files.readString(withImport.toPath()).contains("return StandardCharsets.UTF_8;"));
		assertEquals(inheritedSource, Files.readString(inherited.toPath()));
	}

	@Test
	public void doExecuteForNameWildcardImportStaysInItsOwnFile() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("pair"));
		final var withImport = dir.resolve("A.java").toFile();
		final var wildcard = dir.resolve("B.java").toFile();
		Files.writeString(withImport.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_for_name_wildcard_import_stays_in_its_file_a"));
		final var wildcardSource = TestResources.loadCaseSource(TOPIC, "do_execute_for_name_wildcard_import_stays_in_its_file_b");
		Files.writeString(wildcard.toPath(), wildcardSource);

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		CheckstyleFixAction.doExecute(config, false, List.of(withImport, wildcard));
		assertTrue(Files.readString(withImport.toPath()).contains("return StandardCharsets.UTF_8;"));
		assertEquals(wildcardSource, Files.readString(wildcard.toPath()));
	}

	@Test
	public void doExecuteSkipsAFileThatDoesNotParseAndFixesTheRest() throws Exception {
		final var whitespace = TestResources.loadCase("integration", "trailing_whitespace");
		final var inputLines = whitespace.inputLines();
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
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			result = CheckstyleFixAction.doExecute(config, false, List.of(broken, sound), changed, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertEquals(brokenInput, Files.readString(broken.toPath()));
		assertEquals(String.join("\n", whitespace.fixedLines()), Files.readString(sound.toPath()));
		assertEquals(List.of(sound), changed);
		assertEquals(
				"Skipping " + broken + ": 2:8: mismatched input '<EOF>' expecting '}'" + System.lineSeparator()
						+ "Could not process: [" + broken + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void doExecuteThrowsWhenItsFixesLeaveAFileUnparseable() throws Exception {
		final var file = tempDir.resolve("BrokenFix.java").toFile();
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		Files.writeString(file.toPath(), input);
		final CheckstyleFixer breaksTheParse = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("}{"));
		final var changed = new ArrayList<File>();
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final FixBrokeParseError error;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			error = assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.doExecute(config, false, List.of(file), changed, Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksTheParse), Map.of())
			);
		}
		finally {
			System.setOut(origOut);
		}
		assertEquals("NoArrayTrailingCommaCheck fix at " + file + ":2 left the file unparseable: 2:1: mismatched input '{' expecting <EOF>", error.getMessage());
		assertEquals(input, Files.readString(file.toPath()));
		assertEquals(List.of(), changed);
		assertEquals("", captured.toString());
	}

	@Test
	public void doExecuteWritesAFileItsFixesLeaveParseable() throws Exception {
		final var file = tempDir.resolve("SoundFix.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines()));
		final var changed = new ArrayList<File>();
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file), changed, Map.of(NoArrayTrailingCommaCheck.class.getName(), new NoArrayTrailingCommaFixer()), Map.of());
		assertEquals(List.of(file), changed);
		assertEquals(1, result[1]);
		assertFalse(Files.readString(file.toPath()).contains(",}"));
	}

	@Test
	public void doExecuteZeroViolationsReturnsZeros() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_zero_violations_returns_zeros"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(0, result[1]);
	}

	@Test
	public void e2eMixedFixableAndUnfixableViolations() throws Exception {
		final var file = tempDir.resolve("E2EMixed.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "e2e_mixed_fixable_and_unfixable_violations"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));

		assertEquals(2, result[1]);
	}

	@Test
	public void e2eMultipleFilesAggregatesCount() throws Exception {
		final var dir = Files.createDirectory(tempDir.resolve("multi"));
		final var f1 = dir.resolve("A.java").toFile();
		final var f2 = dir.resolve("B.java").toFile();
		Files.writeString(f1.toPath(), TestResources.loadCaseSource(TOPIC, "e2e_multiple_files_aggregates_count_a"));
		Files.writeString(f2.toPath(), TestResources.loadCaseSource(TOPIC, "e2e_multiple_files_aggregates_count_b"));

		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(f1, f2));
		assertEquals(2, result[1]);
	}

	@Test
	public void fixUntilSettledCleanFileRunsOnePass() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		final var source = TestResources.loadCaseSource(TOPIC, "do_execute_zero_violations_returns_zeros");
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		assertEquals(1, CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		assertEquals(source, Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledDoesNotRecheckUnwritableFile() throws Exception {
		final var file = tempDir.resolve("ReadOnly.java").toFile();
		final var source = TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_returns_correct_count");
		Files.writeString(file.toPath(), source);
		assertTrue(file.setWritable(false));
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int passes;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			passes = CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		}
		finally {
			file.setWritable(true);
			System.setErr(origErr);
		}
		assertEquals(1, passes);
		assertEquals(source, Files.readString(file.toPath()));
		assertTrue(captured.toString().contains("Could not write " + file.getAbsolutePath() + ": " + AccessDeniedException.class.getName()), captured::toString);
	}

	@Test
	public void fixUntilSettledMaxPassesZeroStillRunsOnce() throws Exception {
		final var file = tempDir.resolve("Stats.java").toFile();
		final var fx = TestResources.loadCase(TOPIC, "fix_until_settled_one_pass_merge_suppressed_line");
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		assertEquals(1, CheckstyleFixAction.fixUntilSettled(config, List.of(file), 0, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		assertEquals(String.join("\n", fx.fixedLines()), Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledRechecksOnlyRewrittenFiles() throws Exception {
		final var fixed = tempDir.resolve("Fixed.java").toFile();
		final var skipped = tempDir.resolve("Skipped.java").toFile();
		Files.writeString(fixed.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_returns_correct_count"));
		Files.writeString(skipped.toPath(), TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_fixable_but_all_skipped"));

		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		final int passes;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
			passes = CheckstyleFixAction.fixUntilSettled(config, List.of(fixed, skipped), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		}
		finally {
			System.setOut(origOut);
		}
		// a pass that re-checked the skip-only file would print its own "Fixed 0 violations" summary
		assertEquals(2, passes);
		assertEquals(1, captured.toString().lines().filter(line -> line.startsWith("Fixed ")).count(), captured::toString);
		assertEquals(TestResources.loadCaseSource(TOPIC, "do_execute_dry_run_fixable_but_all_skipped"), Files.readString(skipped.toPath()));
	}

	@Test
	public void fixUntilSettledSettlesEveryFile() throws Exception {
		final var stats = tempDir.resolve("Stats.java").toFile();
		final var clean = tempDir.resolve("Clean.java").toFile();
		final var statsCase = TestResources.loadCase("integration", "field_consolidation_explicit_init_shrunk_line");
		final var cleanSource = TestResources.loadCaseSource(TOPIC, "do_execute_zero_violations_returns_zeros");
		Files.writeString(stats.toPath(), String.join("\n", statsCase.inputLines()));
		Files.writeString(clean.toPath(), cleanSource);
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(3, CheckstyleFixAction.fixUntilSettled(config, List.of(stats, clean), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(String.join("\n", statsCase.fixedLines()), Files.readString(stats.toPath()));
		assertEquals(cleanSource, Files.readString(clean.toPath()));
		assertFalse(captured.toString().contains("Stopped after"), captured::toString);
	}

	@Test
	public void fixUntilSettledStopsAtMaxPasses() throws Exception {
		final var file = tempDir.resolve("Player.java").toFile();
		final var fx = TestResources.loadCase(TOPIC, "fix_until_settled_one_pass_merge_stale_line");
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertEquals(1, CheckstyleFixAction.fixUntilSettled(config, List.of(file), 1, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(String.join("\n", fx.fixedLines()), Files.readString(file.toPath()));
		assertEquals(
				"Stopped after 1 fix passes with files still changing, run the task again to finish them: [" + file.getAbsoluteFile() + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowKeepsEarlierPassesWrites() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassTwo.java").toFile();
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		Files.writeString(file.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksOnPassTwo = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}") : "}{"));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOnPassTwo), Map.of())
		);
		assertEquals(2, calls.get());
		assertEquals(input.replace("{1, 2,}", "{1, 2, 3,}"), Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledThrowNamesTheFilesAlreadyWritten() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassTwo.java").toFile();
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		Files.writeString(file.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksOnPassTwo = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}") : "}{"));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksOnPassTwo);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of())
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(
				"Rewritten before the failure and left on disk: [" + file.getAbsoluteFile() + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowNamesTheFileTheFailingPassAlreadyWrote() throws Exception {
		final var first = tempDir.resolve("A.java").toFile();
		final var second = tempDir.resolve("B.java").toFile();
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		Files.writeString(first.toPath(), input);
		Files.writeString(second.toPath(), input);
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksTheSecondFile = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of(calls.incrementAndGet() == 1 ? lines.get(lineIndex).replace(",}", "}") : "}{"));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaksTheSecondFile);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(first, second), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of())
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
				"Rewritten before the failure and left on disk: [" + written.getAbsoluteFile() + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowOnThePassThatWroteNothingNamesNoFile() throws Exception {
		final var file = tempDir.resolve("BreaksOnPassOne.java").toFile();
		final var input = String.join("\n", TestResources.loadCase("integration", "array_trailing_comma").inputLines());
		Files.writeString(file.toPath(), input);
		final CheckstyleFixer breaks = (lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("}{"));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var fixers = Map.of(NoArrayTrailingCommaCheck.class.getName(), breaks);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, fixers, Map.of())
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals("", captured.toString());
		assertEquals(input, Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledThrowsAfterTheLastPassWhenCheckstyleCouldNotProcessAFile() throws Exception {
		final var whitespace = TestResources.loadCase("integration", "trailing_whitespace");
		final var inputLines = whitespace.inputLines();
		final var brokenInput = String.join("\n", inputLines.subList(0, inputLines.size() - 1));
		final var firstBroken = tempDir.resolve("FirstBroken.java").toFile();
		final var secondBroken = tempDir.resolve("SecondBroken.java").toFile();
		final var settles = tempDir.resolve("Settles.java").toFile();
		final var settlesCase = TestResources.loadCase("integration", "field_consolidation_explicit_init_shrunk_line");
		Files.writeString(firstBroken.toPath(), brokenInput);
		Files.writeString(secondBroken.toPath(), brokenInput);
		Files.writeString(settles.toPath(), String.join("\n", settlesCase.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var files = List.of(firstBroken, secondBroken, settles);
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, files, CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals("Fixed and wrote every readable file; could not process 2 of them, listed above", error.getMessage());
		assertEquals(String.join("\n", settlesCase.fixedLines()), Files.readString(settles.toPath()));
		assertEquals(brokenInput, Files.readString(firstBroken.toPath()));
		assertEquals(brokenInput, Files.readString(secondBroken.toPath()));
		// later passes re-check only the rewritten file, so the two are counted once over the run
		// rather than once per pass, which is what tells the accumulation from a plain assignment
		assertEquals(1, captured.toString().lines().filter(line -> line.startsWith("Could not process: ")).count(), captured::toString);
		assertTrue(captured.toString().contains("Rewritten and left on disk: [" + settles + "]"), captured::toString);
	}

	@Nonnull
	private List<AuditEvent> runChecks(@Nonnull File file) throws Exception {
		return FullPipelineRunner.runChecks(file, String.valueOf(Integer.MAX_VALUE));
	}

	@Nonnull
	private FixOutput runFixAndGetResult(@Nonnull File file) throws Exception {
		final var violations = runChecks(file);
		final var lines = new ArrayList<>(CheckstyleFixAction.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		return new FixOutput(String.join("\n", lines), result);
	}

	@Test
	public void testAllSkippedHasReasons() throws Exception {
		final var file = tempDir.resolve("AllSkipped.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_all_skipped_has_reasons"));

		final var output = runFixAndGetResult(file);
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().containsKey("ControlFlowBracesCheck"));
		final var reasons = output.result().skippedReasons().get("ControlFlowBracesCheck");
		assertFalse(reasons.isEmpty());
		assertEquals(SkipMessages.CONTROL_FLOW_SKIP_MULTILINE_HEADER, reasons.getFirst());
	}

	@Test
	public void testApplyFixesSkipsUnknownViolations() throws Exception {
		final var file = tempDir.resolve("Unknown.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_apply_fixes_skips_unknown_violations"));

		final var violations = runChecks(file);
		assertFalse(violations.isEmpty());

		final var lines = new ArrayList<>(CheckstyleFixAction.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, Map.of(), Map.of());
		assertEquals(0, result.fixCount());
		assertFalse(result.skippedReasons().isEmpty());
		assertTrue(
				result.skippedReasons().values().stream()
						.anyMatch(reasons -> reasons.contains(SkipMessages.FIX_NO_FIXER))
		);
	}

	/** The name is respelled as a unicode escape here: the fixture file cannot spell one. */
	@Test
	public void testArrayTypeStyleEscapedNameSkipped() throws Exception {
		final var file = tempDir.resolve("ArrTypeStyleEscapedName.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_array_type_style_escaped_name_skipped").replace("field", "\\" + "u0061");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.ARRAY_TYPE_STYLE_SKIP_UNICODE_ESCAPE)));
	}

	@Test
	public void testArrayTypeStyleMultiVarDepthMismatchSkipped() throws Exception {
		final var file = tempDir.resolve("ArrTypeStyleMultiVarDepth.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_array_type_style_multi_var_depth_mismatch_skipped");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE)));
	}

	@Test
	public void testArrayTypeStyleMultiVarWithInitializerSkipped() throws Exception {
		final var file = tempDir.resolve("ArrTypeStyleMultiVarInit.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_array_type_style_multi_var_with_initializer_skipped");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE)));
	}

	@Test
	public void testBraceOwnLineTextBlockSkipped() throws Exception {
		final var file = tempDir.resolve("BraceOwnLineTextBlock.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_brace_own_line_text_block_skipped");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.BRACE_OWN_LINE_SKIP_TEXT_BLOCK)));
	}

	@Test
	public void testCleanFileNoViolationsNoReasons() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_clean_file_no_violations_no_reasons"));

		final var output = runFixAndGetResult(file);
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	/** The char is respelled as a unicode-escaped quote here: the fixture file cannot spell one. */
	@Test
	public void testControlFlowElseIfSplitEscapedDelimiterSkipped() throws Exception {
		final var file = tempDir.resolve("ElseIfSplitEscapedDelimiter.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_control_flow_else_if_split_escaped_delimiter_skipped").replace("Q", "\\" + "u0022");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.CONTROL_FLOW_SKIP_ESCAPED_DELIMITER)));
	}

	/** The declared name is respelled as a unicode escape here: the fixture file cannot spell one. */
	@Test
	public void testExplicitInitializationEarlierWriteEscapedNameSkipped() throws Exception {
		final var file = tempDir.resolve("ExplicitInitEarlierWriteEscapedName.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_explicit_initialization_earlier_write_skipped").replace("int count", "int \\" + "u0063ount");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().values().stream().anyMatch(reasons -> reasons.contains(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE)));
	}

	@Test
	public void testExplicitInitializationEarlierWriteSkipped() throws Exception {
		assertUnchangedWithSkip("test_explicit_initialization_earlier_write_skipped", "ExplicitInitializationCheck", SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE);
	}

	@Test
	public void testExplicitInitializationStaticSingletonSkipped() throws Exception {
		assertUnchangedWithSkip("test_explicit_initialization_static_singleton_skipped", "ExplicitInitializationCheck", SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE);
	}

	@Test
	public void testExplicitInitializationSuperConstructorOverrideSkipped() throws Exception {
		assertUnchangedWithSkip("test_explicit_initialization_super_constructor_override_skipped", "ExplicitInitializationCheck", SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE);
	}

	@Test
	public void testFieldConsolidationWrappingPreExistingMultiLineNotFlagged() throws Exception {
		final var file = tempDir.resolve("FieldConsPreWrap.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_field_consolidation_wrapping_pre_existing_multi_line_not_flagged");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
	}

	@Test
	public void testFieldSortingEnumAlreadySorted() throws Exception {
		final var file = tempDir.resolve("SortedEnum.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_field_sorting_enum_already_sorted");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
	}

	@Test
	public void testFieldSortingEnumOrderWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("EnumOrder.java").toFile();
		final var content = TestResources.loadCaseSource("integration", "field_sorting_enum_reorder");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(Map.of("FieldSortingCheck", List.of(SkipMessages.FIX_SEVERITY)), output.result().skippedReasons());
	}

	@Test
	public void testFieldSortingFieldViolationNowFixed() throws Exception {
		final var file = tempDir.resolve("FieldOrder.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_field_sorting_field_violation_now_fixed"));

		final var output = runFixAndGetResult(file);
		assertEquals(TestResources.loadCaseExpected(TOPIC, "test_field_sorting_field_violation_now_fixed"), output.content());
		assertEquals(1, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
	}

	@Test
	public void testMultilineCloseCoOccurringInlineBlockNowFixed() throws Exception {
		final var file = tempDir.resolve("MultilineCloseCoOccurringInlineBlock.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_multiline_close_co_occurring_inline_block_now_fixed"));

		final var output = runFixAndGetResult(file);
		assertEquals(TestResources.loadCaseExpected(TOPIC, "test_multiline_close_co_occurring_inline_block_now_fixed"), output.content());
		assertEquals(1, output.result().fixCount());
		assertTrue(output.result().needsAnotherPass());
	}

	@Test
	public void testMultilineClosePullupCommentSkip() throws Exception {
		final var file = tempDir.resolve("MultilineClosePullupComment.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_multiline_close_pullup_comment_skip");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(
				output.result().skippedReasons().getOrDefault("MultilineCallFormattingCheck", List.of())
						.contains(SkipMessages.MULTILINE_PUT_SKIP_COMMENT)
		);
	}

	@Test
	public void testMultilineOpenCloseLiteralSeparatorSkip() throws Exception {
		final var file = tempDir.resolve("MultilineOpenCloseLiteralSeparator.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_multiline_open_close_literal_separator_skip");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(
				List.of(SkipMessages.MULTILINE_ARGS_SKIP_LITERAL_SEPARATOR, SkipMessages.MULTILINE_ARGS_SKIP_LITERAL_SEPARATOR),
				output.result().skippedReasons().get("MultilineCallFormattingCheck")
		);
	}

	@Test
	public void testMultilinePullUpTailCommentSkip() throws Exception {
		final var file = tempDir.resolve("MultilinePullUpTailComment.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_multiline_pull_up_tail_comment_skip");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(
				output.result().skippedReasons().getOrDefault("MultilineCallFormattingCheck", List.of())
						.contains(SkipMessages.MULTILINE_PUT_SKIP_COMMENT_JOIN)
		);
	}

	@Test
	public void testMultilinePutCommentSkip() throws Exception {
		final var file = tempDir.resolve("MultilinePutComment.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_multiline_put_comment_skip");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().containsKey("MultilineCallFormattingCheck"));
		assertTrue(
				output.result().skippedReasons().get("MultilineCallFormattingCheck")
						.contains(SkipMessages.MULTILINE_PUT_SKIP_COMMENT)
		);
	}

	@Test
	public void testNoViolations() throws Exception {
		final var file = tempDir.resolve("Clean.java").toFile();
		Files.writeString(file.toPath(), TestResources.loadCaseSource(TOPIC, "test_no_violations"));

		final var violations = runChecks(file);
		final var lines = new ArrayList<>(CheckstyleFixAction.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		assertEquals(0, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testPreferImportAmbiguousInheritedMemberTypeSkipped() throws Exception {
		assertUnchangedWithSkip("test_prefer_import_ambiguous_inherited_member_type_skipped", "PreferImportCheck", SkipMessages.IMPORT_SKIP_INHERITED_MEMBER_TYPE);
	}

	@Test
	public void testPreferImportInheritedMemberTypeSkipped() throws Exception {
		assertUnchangedWithSkip("test_prefer_import_inherited_member_type_skipped", "PreferImportCheck", SkipMessages.IMPORT_SKIP_INHERITED_MEMBER_TYPE);
	}

	@Test
	public void testPreferImportParameterisedOwnerUnimportedSkipped() throws Exception {
		assertUnchangedWithSkip("test_prefer_import_parameterised_owner_unimported_skipped", "PreferImportCheck", SkipMessages.IMPORT_SKIP_UNRESOLVABLE);
	}

	@Test
	public void testPreferImportStaticImportedMemberTypeSkipped() throws Exception {
		assertUnchangedWithSkip("test_prefer_import_static_imported_member_type_skipped", "PreferImportCheck", SkipMessages.IMPORT_SKIP_STATIC_IMPORT_MEMBER_TYPE);
	}

	@Test
	public void testPreferImportStaticImportOwnerUnreadableSkipped() throws Exception {
		assertUnchangedWithSkip(
				"test_prefer_import_static_import_owner_unreadable_skipped",
				"PreferImportCheck",
				SkipMessages.IMPORT_SKIP_STATIC_IMPORT_MEMBER_TYPE_UNKNOWN
		);
	}

	@Test
	public void testPreferImportUnreadableScopeWarningNotFixed() throws Exception {
		assertUnchangedWithSkip("test_prefer_import_unreadable_scope_warning_not_fixed", "PreferImportCheck", SkipMessages.FIX_SEVERITY);
	}

	@Test
	public void testPreferImportUnreadableSupertypeMemberTypeSkipped() throws Exception {
		assertUnchangedWithSkip(
				"test_prefer_import_unreadable_supertype_member_type_skipped",
				"PreferImportCheck",
				SkipMessages.IMPORT_SKIP_INHERITED_MEMBER_TYPE_UNKNOWN
		);
	}

	@Test
	public void testPreferMathMethodSkipsMultilineTernaryWithComment() throws Exception {
		final var file = tempDir.resolve("MathMulti.java").toFile();
		Files.writeString(
				file.toPath(),
				TestResources.loadCaseSource(TOPIC, "test_prefer_math_method_skips_multiline_ternary_with_comment")
		);

		final var output = runFixAndGetResult(file);
		assertEquals(0, output.result().fixCount());
		assertTrue(output.result().skippedReasons().containsKey("PreferMathMethodCheck"));
		assertTrue(
				output.result().skippedReasons().get("PreferMathMethodCheck")
						.contains(SkipMessages.MATH_METHOD_SKIP)
		);
	}

	/** An enum constant is typed as its enum, so a {@code get(0)} it declares is not a list's. */
	@Test
	public void testPreferSpecificApiEnumConstantGetZeroNotReported() throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_specific_api_enum_constant_get_zero_not_reported");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().skippedReasons().containsKey("PreferSpecificApiCheck"));
	}

	@Test
	public void testPreferSpecificApiStripOnSameFileTypeNotReported() throws Exception {
		final var file = tempDir.resolve("StripSameFile.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_specific_api_strip_on_same_file_type_not_reported");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().skippedReasons().containsKey("PreferSpecificApiCheck"));
	}

	/** {@code super.label} reads the nearest supertype's field, whose type does not resolve, not the farther {@code String} one. */
	@Test
	public void testPreferSpecificApiSuperFieldHiddenByAnUnresolvableFieldNotReported() throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_specific_api_super_field_hidden_by_an_unresolvable_field_not_reported");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().skippedReasons().containsKey("PreferSpecificApiCheck"));
	}

	@Test
	public void testPreferStandardCharsetsForNameCommentSkipped() throws Exception {
		final var file = tempDir.resolve("ForNameComment.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_standard_charsets_for_name_comment_skipped");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(
				List.of(SkipMessages.PREFER_STANDARD_CHARSETS_SKIP_FOR_NAME_COMMENT),
				output.result().skippedReasons().get("PreferStandardCharsetsCheck")
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameInheritedBareCallWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_for_name_inherited_bare_call_warns");
	}

	@Test
	public void testPreferStandardCharsetsForNameMultilineSkipped() throws Exception {
		final var file = tempDir.resolve("ForNameMultiline.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_standard_charsets_for_name_multiline_skipped");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(
				List.of(SkipMessages.PREFER_STANDARD_CHARSETS_SKIP_FOR_NAME_MULTILINE),
				output.result().skippedReasons().get("PreferStandardCharsetsCheck")
		);
	}

	@Test
	public void testPreferStandardCharsetsForNameStaticStarImportWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_for_name_static_star_import_warns");
	}

	@Test
	public void testPreferStandardCharsetsForNameTopLevelCharsetClassWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_for_name_top_level_charset_class_warns");
	}

	@Test
	public void testPreferStandardCharsetsForNameWildcardImportInPackageWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_for_name_wildcard_import_in_package_warns");
	}

	@Test
	public void testPreferStandardCharsetsForNameWildcardImportSiblingCharsetWarns() throws Exception {
		Files.writeString(tempDir.resolve("Charset.java"), "");
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_for_name_wildcard_import_sibling_charset_warns");
	}

	@Test
	public void testPreferStandardCharsetsLiteralWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("CharsetLiteralWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_standard_charsets_literal_warning_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(List.of(SkipMessages.FIX_SEVERITY), output.result().skippedReasons().get("PreferStandardCharsetsCheck"));
	}

	@Test
	public void testPreferStandardCharsetsSiblingShimWarns() throws Exception {
		Files.writeString(tempDir.resolve("StandardCharsets.java"), "");
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_sibling_shim_warns");
	}

	@Test
	public void testPreferStandardCharsetsStandardCharsetsForeignImportWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_standard_charsets_foreign_import_warns");
	}

	@Test
	public void testPreferStandardCharsetsStandardCharsetsTopLevelShimWarns() throws Exception {
		assertCharsetLiteralWarningLeavesFileUnchanged("test_prefer_standard_charsets_standard_charsets_top_level_shim_warns");
	}

	@Test
	public void testPreferStandardCharsetsUnreadableSupertypeNotFixed() throws Exception {
		assertUnchangedWithSkip("test_prefer_standard_charsets_unreadable_supertype_not_fixed", "PreferStandardCharsetsCheck", SkipMessages.FIX_SEVERITY);
	}

	@Test
	public void testPreferStaticImportLineCommentInSpanSkipped() throws Exception {
		final var file = tempDir.resolve("T.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_static_import_line_comment_in_span_skipped");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		// the check needs two occurrences before it reports at all, so both of them skip
		assertEquals(
				List.of(SkipMessages.PREFER_STATIC_IMPORT_SKIP_UNSLICEABLE, SkipMessages.PREFER_STATIC_IMPORT_SKIP_UNSLICEABLE),
				output.result().skippedReasons().get("PreferStaticImportCheck")
		);
	}

	@Test
	public void testPreferVarNarrowingWithoutUsesNotFixed() throws Exception {
		final var file = tempDir.resolve("NarrowingWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_var_narrowing_without_uses_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertEquals(List.of(SkipMessages.FIX_SEVERITY), output.result().skippedReasons().get("PreferVarCheck"));
	}

	@Test
	public void testPreferVarReceiverOverloadWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("ReceiverWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_var_receiver_overload_warning_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertTrue(output.result().skippedReasons().containsKey("PreferVarCheck"));
		assertTrue(output.result().skippedReasons().get("PreferVarCheck").contains(SkipMessages.FIX_SEVERITY));
	}

	@Test
	public void testPreferVarTernaryArgumentWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("TernaryWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_var_ternary_argument_warning_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertTrue(output.result().skippedReasons().containsKey("PreferVarCheck"));
		assertTrue(output.result().skippedReasons().get("PreferVarCheck").contains(SkipMessages.FIX_SEVERITY));
	}

	@Test
	public void testPreferVarTryResourceWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("TryResourceWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_var_try_resource_warning_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertTrue(
				output.result().skippedReasons().get("PreferVarCheck").contains(SkipMessages.FIX_SEVERITY)
		);
	}

	@Test
	public void testPreferVarWarningNotFixed() throws Exception {
		final var file = tempDir.resolve("VarWarn.java").toFile();
		final var content = TestResources.loadCaseSource(TOPIC, "test_prefer_var_warning_not_fixed");
		Files.writeString(file.toPath(), content);

		final var output = runFixAndGetResult(file);
		assertEquals(content, output.content());
		assertEquals(0, output.result().fixCount());
		assertFalse(output.result().needsAnotherPass());
		assertTrue(output.result().skippedReasons().containsKey("PreferVarCheck"));
		assertTrue(
				output.result().skippedReasons().get("PreferVarCheck").contains(SkipMessages.FIX_SEVERITY)
		);
	}

	@Test
	public void testUnusedImportUnterminatedBlockCommentSkipped() throws Exception {
		final var file = tempDir.resolve("UnusedImportUnterminatedBlockComment.java").toFile();
		final var input = TestResources.loadCaseSource(TOPIC, "test_unused_import_unterminated_block_comment_skipped");
		Files.writeString(file.toPath(), input);

		final var output = runFixAndGetResult(file);
		assertEquals(input, output.content());
		assertEquals(0, output.result().fixCount());
		assertTrue(
				output.result().skippedReasons().getOrDefault("UnusedImportsCheck", List.of())
						.contains(SkipMessages.UNUSED_IMPORTS_MALFORMED)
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