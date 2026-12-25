package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_CASE;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.FieldSortingCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The fix pipeline honours the {@code suppressions.xml} in the config directory the way the
 * checkstyle task does. These runs leave a suppressed violation in place on purpose, so they live
 * apart from {@link CheckstyleFixIntegrationTest}, whose every test verifies a violation-free result.
 */
public class CheckstyleFixSuppressionsTest {
	record SuppressedRun(int fixed, @Nonnull String content) {}

	/** A limit no slice's line reaches, so a run held to it never re-wraps. */
	private static final int NO_LIMIT_IN_REACH = 1000;
	private static final String REWRAP_ARGUMENTS = "rewrap_args_continuation_one_line_at_budget";
	private static final String REWRAP_AT_BUDGET = "rewrap_assign_field_at_budget";
	private static final String REWRAP_ONE_OVER = "rewrap_assign_field_one_over";
	private static final String SUPPRESS_FIELD_SORTING =
			"<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" />";
	private static final String SUPPRESSED_JAVA = "Suppressed.java";
	private static final String UPPER_ELL = "do_execute_suppressed_upper_ell";

	@CheckReturnValue
	@Nonnull
	private static String fixed(@Nonnull String caseName) throws IOException, URISyntaxException {
		return String.join("\n", TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName).fixedLines());
	}

	/** A {@code suppressions.xml} holding the one {@code suppress} element. */
	@CheckReturnValue
	@Nonnull
	private static String suppressions(@Nonnull String suppress) {
		return String.join(
				"\n",
				"<?xml version=\"1.0\"?>",
				"<!DOCTYPE suppressions PUBLIC \"-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN\" \"https://checkstyle.org/dtds/suppressions_1_2.dtd\">",
				"<suppressions>",
				suppress,
				"</suppressions>"
		);
	}

	@Nonnull
	@TempDir
	Path tempDir;

	/**
	 * Saves {@code source} as {@code Suppressed.java} and builds the checker config for a config
	 * directory holding {@code suppressionsXml} as its {@code suppressions.xml}, or no such file when
	 * it is null.
	 */
	@Nonnull
	private DefaultConfiguration configFor(@Nonnull String source, @Nullable String suppressionsXml) throws Exception {
		return configFor(source, suppressionsXml, LineLength.DEFAULT_MAX_LINE_LENGTH);
	}

	@Nonnull
	private DefaultConfiguration configFor(
			@Nonnull String source, @Nullable String suppressionsXml, int maxLineLength
	) throws Exception {
		Files.writeString(tempDir.resolve(SUPPRESSED_JAVA), source);
		final var configDirectory = Files.createDirectories(tempDir.resolve("config"));
		if (suppressionsXml != null)
			Files.writeString(configDirectory.resolve("suppressions.xml"), suppressionsXml);
		return CheckstyleFixAction.createCheckerConfig(
				String.valueOf(Integer.MAX_VALUE), maxLineLength, configDirectory.toFile()
		);
	}

	@Test
	public void doExecuteClearsTheSuppressionPredicateAfterAPassThatFixes() throws Exception {
		final var suppressedDuringThePass = new AtomicBoolean();
		final CheckstyleFixer records = (lines, lineIndex, column) -> {
			suppressedDuringThePass.set(FixContext.isSuppressed(FieldSortingCheck.class, lineIndex + 1));
			return new FixResult(
					lineIndex, lineIndex, List.of(lines.get(lineIndex).replace("3000000000l", "3000000000L"))
			);
		};
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(SUPPRESS_FIELD_SORTING));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var fixers = Map.of(UpperEllCheck.class.getName(), records);
		assertEquals(
				1,
				CheckstyleFixAction.doExecute(
						config,
						false,
						List.of(file),
						new ArrayList<>(),
						new HashMap<>(),
						new HashSet<>(),
						new HashSet<>(),
						fixers,
						Map.of()
				)[1]
		);
		assertTrue(
				suppressedDuringThePass.get(),
				"the predicate answered false during the pass, so the clear below proves nothing"
		);
		assertFalse(FixContext.isSuppressed(FieldSortingCheck.class, 1));
	}

	/**
	 * The predicate closes over the run's filters and the file being fixed, so a pass that throws
	 * must still drop it: a pooled worker thread outlives the run, and the next one to read it would
	 * answer from this file's suppressions.
	 */
	@Test
	public void doExecuteClearsTheSuppressionPredicateWhenAFixBreaksTheParse() throws Exception {
		final var suppressedDuringThePass = new AtomicBoolean();
		final CheckstyleFixer breaksTheParse = (lines, lineIndex, column) -> {
			suppressedDuringThePass.set(FixContext.isSuppressed(FieldSortingCheck.class, lineIndex + 1));
			return new FixResult(lineIndex, lineIndex, List.of("\tlong x = ("));
		};
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(SUPPRESS_FIELD_SORTING));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var fixers = Map.of(UpperEllCheck.class.getName(), breaksTheParse);
		assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.doExecute(
						config,
						false,
						List.of(file),
						new ArrayList<>(),
						new HashMap<>(),
						new HashSet<>(),
						new HashSet<>(),
						fixers,
						Map.of()
				)
		);
		assertTrue(
				suppressedDuringThePass.get(),
				"the predicate answered false during the pass, so the clear below proves nothing"
		);
		assertFalse(FixContext.isSuppressed(FieldSortingCheck.class, 1));
	}

	@Test
	public void doExecuteFixesAFileSuppressionsXmlLeavesOut() throws Exception {
		final var xml = suppressions("<suppress checks=\"UpperEllCheck\" files=\"Other\\.java\" />");
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), xml));
	}

	@Test
	public void doExecuteFixesAFileSuppressionsXmlPinsLinesInAnotherFile() throws Exception {
		final var xml = suppressions("<suppress checks=\"FieldSortingCheck\" files=\"Other\\.java\" lines=\"2\" />");
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), xml));
	}

	@Test
	public void doExecuteFixesWithoutASuppressionsXml() throws Exception {
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), null));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void doExecuteHandsFixersTheConfiguredLimitAndClearsIt(boolean breaks) throws Exception {
		final var seen = new AtomicInteger();
		final CheckstyleFixer records = (lines, lineIndex, column) -> {
			seen.set(LineLength.max());
			return new FixResult(
					lineIndex,
					lineIndex,
					List.of(breaks ? "\tlong x = (" : lines.get(lineIndex).replace("3000000000l", "3000000000L"))
			);
		};
		final var file = Files.writeString(tempDir.resolve(SUPPRESSED_JAVA), pipelineSource(UPPER_ELL)).toFile();
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE), 100, null);
		final var fixers = Map.of(UpperEllCheck.class.getName(), records);
		if (breaks) {
			assertThrows(
					FixBrokeParseError.class,
					() -> CheckstyleFixAction.doExecute(
							config,
							false,
							List.of(file),
							new ArrayList<>(),
							new HashMap<>(),
							new HashSet<>(),
							new HashSet<>(),
							fixers,
							Map.of()
					)
			);
		}
		else {
			assertEquals(
					1,
					CheckstyleFixAction.doExecute(
							config,
							false,
							List.of(file),
							new ArrayList<>(),
							new HashMap<>(),
							new HashSet<>(),
							new HashSet<>(),
							fixers,
							Map.of()
					)[1]
			);
		}
		assertEquals(100, seen.get());
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, LineLength.max());
	}

	@Test
	public void doExecuteMergesInTheOrderWrittenWhereSuppressionsXmlSuppressesFieldSorting() throws Exception {
		final var run = fixUnderSuppressions(
				pipelineSource("field_consolidation_names_out_of_order"), suppressions(SUPPRESS_FIELD_SORTING)
		);
		assertEquals(1, run.fixed());
		assertEquals(
				List.of("\tint zeta, alpha;"), run.content().lines().filter(line -> line.startsWith("\t")).toList()
		);
	}

	@CsvSource({"zeta, true", "beta, false"})
	@ParameterizedTest
	public void doExecuteMergesInTheOrderWrittenWhereSuppressionsXmlSuppressesFieldSortingByMessage(
			@Nonnull String found, boolean kept
	) throws Exception {
		final var source = pipelineSource("field_consolidation_names_out_of_order");
		final var run = fixUnderSuppressions(
				source,
				suppressions(
						"<suppress checks=\"FieldSortingCheck\" message=\"^Field 'alpha' must appear before '" + found
								+ "' \\(alphabetical order, same type\\)\\.$\" files=\"Suppressed\\.java\" />"
				)
		);
		if (kept) {
			assertEquals(1, run.fixed());
			assertEquals(
					List.of("\tint zeta, alpha;"), run.content().lines().filter(line -> line.startsWith("\t")).toList()
			);
		}
		else
			assertEquals(fixUnderSuppressions(source, null), run);
	}

	/**
	 * A {@code suppress} element pinning lines or columns in the file, whichever check it names, stops
	 * covering what it covered once a fix adds, removes or moves a line, so no fixer runs on the file.
	 */
	@CsvSource(delimiter = '|', value = {
			"<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" lines=\"2\" />",
			"<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" columns=\"1\" />",
			"<suppress checks=\"FieldSortingCheck\" lines=\"2\" />",
			"<suppress id=\"NoTrailingWhitespace\" files=\"Suppressed\" lines=\"1-3\" />"
	})
	@ParameterizedTest
	public void doExecuteRefusesAFileSuppressionsXmlPinsPositionsIn(@Nonnull String suppress) throws Exception {
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(suppress));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				FullPipelineRunner.runChecks(file, String.valueOf(Integer.MAX_VALUE)),
				CheckstyleFixAction.FIXERS,
				CheckstyleFixAction.MODULE_ID_FIXERS,
				SuppressionPositions.read(config).pinsPositionsIn(file.getPath())
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("UpperEllCheck", List.of(SkipMessages.FIX_SUPPRESSIONS_POSITIONS)), result.skippedReasons()
		);
		assertEquals(
				new SuppressedRun(0, pipelineSource(UPPER_ELL)),
				fixUnderSuppressions(pipelineSource(UPPER_ELL), suppressions(suppress))
		);
	}

	@Test
	public void doExecuteRefusesAMalformedSuppressionsXml() throws Exception {
		final var source = pipelineSource(UPPER_ELL);
		assertThrows(CheckstyleException.class, () -> fixUnderSuppressions(source, "<suppressions><suppress"));
	}

	@Test
	public void doExecuteSkipsACheckerModuleSuppressionsXmlSuppressesById() throws Exception {
		final var xml = suppressions("<suppress id=\"NoTrailingWhitespace\" files=\"Suppressed\\.java\" />");
		final var source =
				String.join("\n", FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE));
		assertEquals(new SuppressedRun(0, source), fixUnderSuppressions(source, xml));
	}

	@Test
	public void doExecuteSkipsAFileSuppressionsXmlSuppresses() throws Exception {
		final var xml = suppressions("<suppress checks=\"UpperEllCheck\" files=\"Suppressed\\.java\" />");
		final var source = pipelineSource(UPPER_ELL);
		assertEquals(new SuppressedRun(0, source), fixUnderSuppressions(source, xml));
	}

	/** Runs one fix pass over the file and config {@link #configFor} sets up. */
	@Nonnull
	private SuppressedRun fixUnderSuppressions(
			@Nonnull String source, @Nullable String suppressionsXml
	) throws Exception {
		final var config = configFor(source, suppressionsXml);
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		return new SuppressedRun(result[1], Files.readString(file.toPath()));
	}

	/**
	 * A fix that writes a line past the limit still lands where LineLength is suppressed, and the line
	 * stays as a run with no limit in reach leaves it: the re-wrap does not touch it, and nothing loops.
	 */
	@CsvSource({
			"preferbulkoperation, array_copy_fold_over_line_budget, 2",
			"preferdowhile, emitted_body_line_one_over_line_budget, 2",
			"preferliteralsuffix, folded_line_one_over_budget, 2",
			"prefermathmethod, if_max_fold_one_over_line_budget, 2",
			"preferstaticimport, dot_at_end_of_line_over_the_line_budget, 3",
			"redundantannotationsyntax, empty_parens_fold_over_limit_only_after_tab_expansion, 3",
			"redundantarraycreation, multiline_fold_over_line_budget_only_after_tab_expansion, 2"
	})
	@ParameterizedTest
	public void fixUntilSettledFixesPastTheLimitWhereSuppressionsXmlSuppressesLineLength(
			@Nonnull String topic,
			@Nonnull String caseName,
			int expectedPasses
	) throws Exception {
		final var source = String.join("\n", FixerTestUtil.strippedSlice(topic, caseName));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		CheckstyleFixAction.fixUntilSettled(
				configFor(source, null, NO_LIMIT_IN_REACH),
				List.of(file),
				CheckstyleFixAction.MAX_FIX_PASSES,
				CheckstyleFixAction.FIXERS,
				CheckstyleFixAction.MODULE_ID_FIXERS
		);
		final var unwrapped = Files.readString(file.toPath());
		assertNotEquals(source, unwrapped);
		assertTrue(
				unwrapped.lines().anyMatch(line ->
						LineLength.tabExpandedLength(line) > LineLength.DEFAULT_MAX_LINE_LENGTH
				)
		);
		final var config =
				configFor(source, suppressions("<suppress checks=\"LineLength\" files=\"Suppressed\\.java\" />"));
		assertEquals(
				expectedPasses,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(unwrapped, Files.readString(file.toPath()));
	}

	/**
	 * With ControlFlowBraces suppressed the {@code if} stays on the line after its {@code else}. Off the
	 * {@code else} line, the comment would leave the empty {@code else if} to be removed.
	 */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void fixUntilSettledKeepsACommentBetweenAnElseAndItsEmptyIf(boolean braced) throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice("emptybody", "else_if_merge_keeps_reason_on_long_line"));
		final var elseIndex = lines.indexOf("\t".repeat(2) + "else");
		final var ifLine = lines.get(elseIndex + 1);
		// lengthened, since the `else` line is shorter than the one the slice has the comment on
		final var comment = ifLine.substring(ifLine.indexOf(" //")) + "w".repeat(20);
		lines.set(elseIndex, lines.get(elseIndex) + comment);
		assertEquals(139, LineLength.tabExpandedLength(lines.get(elseIndex)));
		lines.set(elseIndex + 1, ifLine.substring(0, ifLine.indexOf(braced ? " //" : " {")));
		if (!braced)
			lines.set(elseIndex + 2, "\t".repeat(4) + ';');
		final var expected = String.join("\n", lines);
		// the trailing space is what a fix removes, which makes the long line one the run left
		final var source = expected.replace(comment, comment + ' ');
		final var config = configFor(
				source, suppressions("<suppress checks=\"ControlFlowBracesCheck\" files=\"Suppressed\\.java\" />")
		);
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		CheckstyleFixAction.fixUntilSettled(
				config,
				List.of(file),
				CheckstyleFixAction.MAX_FIX_PASSES,
				CheckstyleFixAction.FIXERS,
				CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(expected, Files.readString(file.toPath()));
	}

	@ParameterizedTest
	@ValueSource(strings = {REWRAP_ARGUMENTS, REWRAP_ONE_OVER})
	public void fixUntilSettledKeepsALineSuppressionsXmlSuppressesLineLengthOn(
			@Nonnull String caseName
	) throws Exception {
		final var config = configFor(
				pipelineSource(caseName),
				suppressions("<suppress checks=\"LineLength\" files=\"Suppressed\\.java\" />")
		);
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		assertEquals(
				2,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(pipelineSource(caseName).replace("3000000000l", "3000000000L"), Files.readString(file.toPath()));
	}

	/**
	 * Matched on its message alone, which names the limit and the line's width as LineLength reports
	 * them, so a message naming another width leaves the line to be wrapped.
	 */
	@CsvSource({"121, true, 2", "122, false, 3"})
	@ParameterizedTest
	public void fixUntilSettledKeepsALineSuppressionsXmlSuppressesLineLengthOnByMessage(
			int found, boolean kept, int expectedPasses
	) throws Exception {
		final var config = configFor(
				pipelineSource(REWRAP_ONE_OVER),
				suppressions(
						"<suppress message=\"^Line is longer than 120 characters \\(found " + found + "\\)\\.$\" />"
				)
		);
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		assertEquals(
				expectedPasses,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(
				kept ? pipelineSource(REWRAP_ONE_OVER).replace("3000000000l", "3000000000L") : fixed(REWRAP_ONE_OVER),
				Files.readString(file.toPath())
		);
	}

	/**
	 * Held to 100, the 120-wide line is reported against 100, so a message naming 100 keeps it, and one
	 * naming the default limit wraps it as a run without the suppression does.
	 */
	@CsvSource({"100, true, 2", "120, false, 3"})
	@ParameterizedTest
	public void fixUntilSettledKeepsALineSuppressionsXmlSuppressesLineLengthOnByMessageAtTheConfiguredLimit(
			int limit, boolean kept, int expectedPasses
	) throws Exception {
		final var source = pipelineSource(REWRAP_AT_BUDGET);
		final var unwrapped = source.replace("3000000000l", "3000000000L");
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		assertEquals(
				3,
				CheckstyleFixAction.fixUntilSettled(
						configFor(source, null, 100),
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		final var wrapped = Files.readString(file.toPath());
		assertNotEquals(unwrapped, wrapped);
		final var config = configFor(
				source,
				suppressions(
						"<suppress message=\"^Line is longer than " + limit + " characters \\(found 120\\)\\.$\" />"
				),
				100
		);
		assertEquals(
				expectedPasses,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(kept ? unwrapped : wrapped, Files.readString(file.toPath()));
	}

	@Test
	public void fixUntilSettledWrapsWhereSuppressionsXmlSuppressesAnotherCheck() throws Exception {
		final var config = configFor(pipelineSource(REWRAP_ONE_OVER), suppressions(SUPPRESS_FIELD_SORTING));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		assertEquals(
				3,
				CheckstyleFixAction.fixUntilSettled(
						config,
						List.of(file),
						CheckstyleFixAction.MAX_FIX_PASSES,
						CheckstyleFixAction.FIXERS,
						CheckstyleFixAction.MODULE_ID_FIXERS
				)
		);
		assertEquals(fixed(REWRAP_ONE_OVER), Files.readString(file.toPath()));
	}

	@Test
	public void readRefusesAMalformedSuppressionsXml() throws Exception {
		final var config = configFor(pipelineSource(UPPER_ELL), "<suppressions><suppress");
		final var thrown = assertThrows(CheckstyleException.class, () -> SuppressionPositions.read(config));
		assertTrue(thrown.getMessage().startsWith("Cannot read "));
	}
}