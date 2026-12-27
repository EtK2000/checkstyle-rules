package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_CASE;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.gradle.CheckstylePlugin;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

@Isolated
public class CheckstyleFixIntegrationTest {
	/**
	 * What a long line a fix left becomes: the slice's own output, that output with the operand ending
	 * its first broken line moved down to the next, its arguments one per line, or itself.
	 */
	private enum RewrapShape {
		FIXED,
		OPERAND_MOVED_DOWN,
		PER_ITEM,
		UNWRAPPED
	}

	record FixOutput(@Nonnull String content, @Nonnull ApplyFixesResult result) {}

	record MultiPassOutput(@Nonnull String content, boolean pass1NeedsAnotherPass, int pass2FixCount) {}

	private static final String TRAILING_NEWLINE_SINGLE = "delete_single_trailing_empty_line";
	private static final String TRAILING_NEWLINE_TOPIC = "trailingnewline";

	/**
	 * Per fixer, a slice whose fix writes a line exactly as wide as the limit given, and the file one
	 * column lower: the same slice settled again, now with that line re-wrapped. The re-wrap's own
	 * slices settle at two limits one column apart that lay their long line out differently.
	 */
	@Nonnull
	private static Stream<Arguments> fixPastTheConfiguredLimitProvider() {
		return Stream.of(
				limitRow("preferbulkoperation", "array_copy_fold_at_line_budget", 120, 2),
				limitRow(
						"preferbulkoperation",
						"array_copy_fold_at_line_budget",
						119,
						3,
						"class InputPreferBulkOperationArrayCopyFoldAtLineBudgetSliceViolation {",
						"\tvoid m(int[] destinationForTheCopyOps, int[] sourceElementsToBeCopiedIn) {",
						"\t\tSystem.arraycopy(",
						"\t\t\t\tsourceElementsToBeCopiedIn, 0, destinationForTheCopyOps, 0, sourceElementsToBeCopiedIn.length",
						"\t\t);",
						"\t}",
						"}"
				),
				limitRow("preferdowhile", "emitted_body_line_at_line_budget", 120, 2),
				limitRow(
						"preferdowhile",
						"emitted_body_line_at_line_budget",
						119,
						4,
						"class InputPreferDoWhileEmittedBodyLineAtLineBudgetSliceViolation {",
						"\tvoid m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {",
						"\t\tdo {",
						"\t\t\taccumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue",
						"\t\t\t\t\t+ 100000;",
						"\t\t} while (accumulatorValue < firstOperandValue);",
						"\t}",
						"}"
				),
				limitRow(PIPELINE_TOPIC, "rewrap_assign_ternary_fits_after_break", 118, 3),
				limitRow(
						PIPELINE_TOPIC,
						"rewrap_assign_ternary_fits_after_break",
						117,
						3,
						"class T {",
						"\tlong value = flag",
						"\t\t\t? 3000000000L",
						"\t\t\t: " + "b".repeat(84) + ";",
						"}"
				),
				limitRow(PIPELINE_TOPIC, "rewrap_comparison_tail_call_split", 121, 3),
				limitRow(
						PIPELINE_TOPIC,
						"rewrap_comparison_tail_call_split",
						122,
						3,
						"class T {",
						"\tlong m(int k) {",
						"\t\tif (check(3000000000L, " + "b".repeat(85) + ") < 0)",
						"\t\t\tuse(k);",
						"\t\treturn check(",
						"\t\t\t\t3000000000L, " + "b".repeat(85),
						"\t\t) != null;",
						"\t}",
						"}"
				),
				limitRow(
						PIPELINE_TOPIC,
						"rewrap_inner_logical_call_too_long",
						133,
						3,
						"class T {",
						"\tvoid m(int k) {",
						"\t\tif (!(flag",
						"\t\t\t\t&& check(3000000000L, " + "b".repeat(90) + ")))",
						"\t\t\tuse(k);",
						"\t}",
						"}"
				),
				limitRow(
						PIPELINE_TOPIC,
						"rewrap_inner_logical_call_too_long",
						134,
						2,
						"class T {",
						"\tvoid m(int k) {",
						"\t\tif (!(flag && check(3000000000L, " + "b".repeat(90) + ")))",
						"\t\t\tuse(k);",
						"\t}",
						"}"
				),
				limitRow("preferliteralsuffix", "folded_line_exactly_at_budget", 120, 2),
				limitRow(
						"preferliteralsuffix",
						"folded_line_exactly_at_budget",
						119,
						3,
						"class InputPreferLiteralSuffixFoldedLineExactlyAtBudgetSliceViolation {",
						"\tint aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;",
						"",
						"\tlong m() {",
						"\t\treturn (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthParameterValue)",
						"\t\t\t\t* 100L;",
						"\t}",
						"}"
				),
				limitRow("prefermathmethod", "if_max_fold_exactly_at_line_budget", 120, 2),
				limitRow(
						"prefermathmethod",
						"if_max_fold_exactly_at_line_budget",
						119,
						3,
						"class InputPreferMathMethodIfMaxFoldExactlyAtLineBudgetSliceViolation {",
						"\tint anotherVeryLongFieldNameUsedToFillTheProjectBudget, aVeryLongFieldNameUsedToFillTheProjectLine;",
						"",
						"\tint m() {",
						"\t\treturn Math.max(",
						"\t\t\t\taVeryLongFieldNameUsedToFillTheProjectLine, anotherVeryLongFieldNameUsedToFillTheProjectBudget",
						"\t\t);",
						"\t}",
						"}"
				),
				limitRow("preferstaticimport", "comments_grow_single_line_to_budget", 120, 3),
				limitRow(
						"preferstaticimport",
						"comments_grow_single_line_to_budget",
						119,
						4,
						"import static java.util.Objects.isNull;",
						"",
						"class InputPreferStaticImportSpansCommentsGrowSingleLineToBudgetSliceViolation {",
						"\tboolean first(Object someParameterName, boolean theOtherFlagSet) {",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\treturn isNull(someParameterName) && theOtherFlagSet;",
						"\t}",
						"",
						"\tboolean second(Object someParameterName, boolean theOtherFlagSet) {",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\t/**/",
						"\t\treturn isNull(someParameterName) && theOtherFlagSet;",
						"\t}",
						"}"
				),
				limitRow("redundantannotationsyntax", "empty_parens_fold_at_limit", 117, 3),
				limitRow(
						"redundantannotationsyntax",
						"empty_parens_fold_at_limit",
						116,
						4,
						"class InputRedundantAnnotationSyntaxEmptyParensFoldAtLimitSliceViolation {",
						"\t/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */",
						"\t@B",
						"\tint field;",
						"}"
				),
				limitRow("redundantarraycreation", "multiline_fold_at_line_budget", 114, 4),
				limitRow(
						"redundantarraycreation",
						"multiline_fold_at_line_budget",
						113,
						5,
						"import java.util.List;",
						"@SuppressWarnings(\"unused\")",
						"class InputRedundantArrayCreationMultilineFoldAtLineBudgetSliceViolation {",
						"\tvoid m() {",
						"\t\tList.of(",
						"\t\t\t\t\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\", \"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb\"",
						"\t\t);",
						"\t}",
						"}"
				)
		);
	}

	/**
	 * A row of {@link #fixPastTheConfiguredLimitProvider}: {@code wrapped} is the whole file the run
	 * leaves, or empty when that is the slice's own pipeline output.
	 */
	@Nonnull
	private static Arguments limitRow(
			@Nonnull String topic,
			@Nonnull String caseName,
			int limit,
			int expectedPasses,
			@Nonnull String... wrapped
	) {
		return Arguments.of(topic, caseName, limit, expectedPasses, List.of(wrapped));
	}

	@Nonnull
	private static Stream<Arguments> rewrapLineSeparatorProvider() {
		final var arguments = new ArrayList<Arguments>();
		for (var caseName : List.of("rewrap_args_continuation_one_line_at_budget", "rewrap_comment_moved_then_assign_break", "rewrap_operator_additive")) {
			for (var separator : List.of("\n", "\r\n", "\r"))
				arguments.add(Arguments.of(caseName, separator));
		}
		return arguments.stream();
	}

	private int verifyCleanCallCount;

	@Nonnull
	@TempDir
	Path tempDir;
	/** The Java release every check of the test runs at, lowered only by {@link #assertJavaReleaseGate}. */
	@Nonnull
	private String javaRelease = String.valueOf(Integer.MAX_VALUE);

	@Nonnull
	private FixOutput assertFullFix(
			@Nonnull String caseName,
			@Nonnull List<String> inputLines,
			@Nonnull List<String> fixedLines,
			int expectedFixCount,
			boolean expectedNeedsAnotherPass,
			@Nonnull String minSdk
	) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", inputLines));
		final var output = runFixAndGetResult(file, minSdk);
		assertAll(
				() -> assertEquals(String.join("\n", fixedLines), output.content(), "content"),
				() -> assertEquals(expectedFixCount, output.result().fixCount(), "fixCount"),
				() -> assertEquals(expectedNeedsAnotherPass, output.result().needsAnotherPass(), "needsAnotherPass")
		);
		return output;
	}

	/** {@link #assertMinSdkGate(String, String, String, String)} for the Java release, at an unlimited minSdk. */
	private void assertJavaReleaseGate(
			@Nonnull String topic, @Nonnull String caseName, @Nonnull String belowRelease, @Nonnull String atRelease
	) throws Exception {
		assertJavaReleaseGate(
				caseName,
				FixerTestUtil.strippedSlice(topic, caseName),
				TestResources.loadCaseSlice(topic, caseName).fixedLines(),
				belowRelease,
				atRelease
		);
	}

	private void assertJavaReleaseGate(
			@Nonnull String caseName,
			@Nonnull List<String> inputLines,
			@Nonnull List<String> fixedLines,
			@Nonnull String belowRelease,
			@Nonnull String atRelease
	) throws Exception {
		final var input = String.join("\n", inputLines);
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), input);
		javaRelease = belowRelease;
		assertEquals(input, runFixAndGetResult(file, MIN_SDK).content());
		javaRelease = atRelease;
		assertEquals(String.join("\n", fixedLines), runFixAndGetResult(file, MIN_SDK).content());
	}

	private void assertMinSdkGate(
			@Nonnull String topic, @Nonnull String caseName, @Nonnull String belowSdk, @Nonnull String atSdk
	) throws Exception {
		assertMinSdkGate(
				caseName,
				FixerTestUtil.strippedSlice(topic, caseName),
				TestResources.loadCaseSlice(topic, caseName).fixedLines(),
				belowSdk,
				atSdk
		);
	}

	private void assertMinSdkGate(
			@Nonnull String caseName,
			@Nonnull List<String> inputLines,
			@Nonnull List<String> fixedLines,
			@Nonnull String belowSdk,
			@Nonnull String atSdk
	) throws Exception {
		final var input = String.join("\n", inputLines);
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), input);
		assertEquals(input, runFixAndGetResult(file, belowSdk).content());
		assertEquals(String.join("\n", fixedLines), runFixAndGetResult(file, atSdk).content());
	}

	@Nonnull
	private FixOutput assertPipelineFix(
			@Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass
	) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		return assertFullFix(
				caseName, slice.inputLines(), slice.fixedLines(), expectedFixCount, expectedNeedsAnotherPass, MIN_SDK
		);
	}

	private void assertSettles(
			@Nonnull String caseName,
			@Nonnull List<String> inputLines,
			@Nonnull List<String> fixedLines,
			int expectedPasses
	) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", inputLines));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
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
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", fixedLines), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@Nonnull
	private FixOutput assertSliceFix(
			@Nonnull String topic,
			@Nonnull String caseName,
			int expectedFixCount,
			boolean expectedNeedsAnotherPass,
			@Nonnull String minSdk
	) throws Exception {
		final var fixedLines = TestResources.loadCaseSlice(topic, caseName).fixedLines();
		return assertFullFix(
				caseName,
				FixerTestUtil.strippedSlice(topic, caseName),
				fixedLines,
				expectedFixCount,
				expectedNeedsAnotherPass,
				minSdk
		);
	}

	@Test
	public void doExecuteNormalModeAnotherPassFlag() throws Exception {
		final var file = tempDir.resolve("AnotherPass.java").toFile();
		Files.writeString(
				file.toPath(),
				String.join("\n", FixerTestUtil.strippedSlice("preferstandardcharsets", "for_name_utf_8"))
		);

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		assertEquals(1, result[0]);
		assertEquals(1, result[1]);
		verifyFixedOutputClean(file, Files.readString(file.toPath()), MIN_SDK, true);
	}

	@Test
	public void doExecuteNormalModePrintsSummary() throws Exception {
		final var file = tempDir.resolve("NormalSummary.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));

		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured));
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			CheckstyleFixAction.doExecute(config, false, List.of(file));
		}
		finally {
			System.setOut(origOut);
		}
		assertTrue(captured.toString().contains("Fixed"));
		verifyFixedOutputClean(file, Files.readString(file.toPath()), MIN_SDK, false);
	}

	@Test
	public void doExecuteNormalModeWritesFile() throws Exception {
		final var file = tempDir.resolve("NormalExec.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		assertEquals(0, result[0]);
		assertEquals(1, result[1]);
		final var written = Files.readString(file.toPath());
		assertFalse(written.contains(",}"));
		assertFalse(written.endsWith("\n"));
		verifyFixedOutputClean(file, written, MIN_SDK, false);
	}

	@Test
	public void e2eFixableCountMatchesBetweenDryRunAndNormalRun() throws Exception {
		final var content = pipelineSource("e2e_dry_vs_normal_run_fixable_count");
		final var file1 = tempDir.resolve("E2E1.java").toFile();
		Files.writeString(file1.toPath(), content);

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var dryResult = CheckstyleFixAction.doExecute(config, true, List.of(file1));

		Files.writeString(file1.toPath(), content);
		final var normalResult = CheckstyleFixAction.doExecute(config, false, List.of(file1));

		assertEquals(3, dryResult[1]);
		assertEquals(dryResult[1], normalResult[1]);
		verifyFixedOutputClean(file1, Files.readString(file1.toPath()), MIN_SDK, false);
	}

	@Nonnull
	private List<AuditEvent> runChecks(@Nonnull File file) throws Exception {
		return FullPipelineRunner.runChecks(file, MIN_SDK);
	}

	@Nonnull
	private List<AuditEvent> runChecks(@Nonnull File file, @Nonnull String minSdk) throws Exception {
		return FullPipelineRunner.runChecks(file, minSdk, javaRelease);
	}

	@Nonnull
	private FixOutput runFixAndGetResult(@Nonnull File file, @Nonnull String minSdk) throws Exception {
		final var violations = runChecks(file, minSdk);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		final var content = String.join("\n", lines);
		if (result.fixCount() > 0)
			verifyFixedOutputClean(file, content, minSdk, result.needsAnotherPass());
		return new FixOutput(content, result);
	}

	@Nonnull
	private MultiPassOutput runFixMultiPass(@Nonnull File file) throws Exception {
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var pass1NeedsAnotherPass = CheckstyleFixAction.doExecute(config, false, List.of(file))[0] != 0;
		var pass2FixCount = 0;
		var pass2NeedsAnotherPass = false;
		if (pass1NeedsAnotherPass) {
			final var pass2Result = CheckstyleFixAction.doExecute(config, false, List.of(file));
			pass2FixCount = pass2Result[1];
			pass2NeedsAnotherPass = pass2Result[0] != 0;
		}
		final var content = Files.readString(file.toPath());
		verifyFixedOutputClean(file, content, MIN_SDK, pass2NeedsAnotherPass);
		return new MultiPassOutput(content, pass1NeedsAnotherPass, pass2FixCount);
	}

	@BeforeEach
	void setUp() {
		verifyCleanCallCount = 0;
	}

	@AfterEach
	void tearDown() {
		assertEquals(1, verifyCleanCallCount, "verifyFixedOutputClean must be called exactly once per test");
	}

	@Test
	public void testAllFixedNoSkipReasons() throws Exception {
		final var output = assertPipelineFix("all_fixed_no_skip_reasons", 2, false);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"braced_body_comment_before_close_brace_variants",
			"close_brace_comment_then_code",
			"comment_open_after_body_then_code",
			"comment_open_after_nested_bodies",
			"comments_beside_both_braces",
			"one_liner_comment_open_after_body_every_keyword",
			"open_brace_comment_spans_lines",
			"own_line_brace_comment_header_has_comment",
			"own_line_brace_comment_spans_lines",
			"unnecessary_braces_else_sole_if_comment"
	})
	public void testCommentBesideBraceSecondRunChangesNothing(@Nonnull String caseName) throws Exception {
		final var fixed = TestResources.loadCaseSlice("controlflowbraces", caseName).fixedLines();
		assertSettles(caseName, fixed, fixed, 1);
	}

	/**
	 * ControlFlowBraces refuses the {@code if} and the {@code else} of an {@code if}-{@code else}
	 * written after {@code do} on its line, where no do-while starts. OneStatementPerLine reports that
	 * line too and splits the {@code else} and the {@code while} off it, which leaves
	 * ControlFlowBraces and RedundantEqualityBranch a shape they reshape.
	 */
	@Test
	public void testControlFlowBracesIfElseOnADoLineSplitByOneStatementPerLine() throws Exception {
		assertSettles(
				"if_else_on_a_do_line",
				FixerTestUtil.strippedSlice("redundantequalitybranch", "if_after_do"),
				List.of(
						"class InputRedundantEqualityIfAfterDoSliceViolation {",
						"\tint r;",
						"",
						"\tvoid m(int a, int b) {",
						"\t\tdo r = b;",
						"\t\twhile (r < 0);",
						"\t}",
						"}"
				),
				3
		);
	}

	@Test
	public void testExplicitInitializationStaleEventFixedOnSecondPass() throws Exception {
		final var fx = TestResources.loadCaseSlice(
				PIPELINE_TOPIC, "explicit_initialization_stale_event_inside_field_sorting_span"
		);
		final var file = tempDir.resolve("StaleEvent.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var output = runFixMultiPass(file);
		assertTrue(output.pass1NeedsAnotherPass());
		assertEquals(1, output.pass2FixCount());
		assertEquals(String.join("\n", fx.fixedLines()), output.content());
	}

	@Test
	public void testFieldConsolidationToolDirectiveSkipReported() throws Exception {
		final var fx = TestResources.loadCaseSlice(PIPELINE_TOPIC, "field_consolidation_tool_directive_skipped");
		final var file = tempDir.resolve("ToolDirective.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var output = runFixAndGetResult(file, MIN_SDK);
		assertEquals(String.join("\n", fx.inputLines()), output.content());
		assertEquals(0, output.result().fixCount());
		assertEquals(
				List.of(
						"cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line"
				),
				output.result().skippedReasons().get("FieldConsolidationCheck")
		);
		verifyFixedOutputClean(file, output.content(), MIN_SDK, false);
	}

	@CsvSource({
			"preferbulkoperation, array_copy_fold_over_budget_only_after_tab_expansion, 3",
			"preferbulkoperation, array_copy_fold_over_line_budget, 3",
			"preferbulkoperation, array_copy_fold_over_line_budget_with_directive_comment, 2",
			"preferdowhile, emitted_body_line_equals_its_source_line_stays_long, 2",
			"preferdowhile, emitted_body_line_one_over_line_budget, 4",
			"preferdowhile, emitted_body_line_over_budget_only_after_tab_expansion, 4",
			"preferdowhile, emitted_body_line_wider_than_an_already_over_line, 4",
			"preferdowhile, emitted_do_line_narrower_than_an_already_over_line, 4",
			"preferdowhile, emitted_while_line_over_budget, 3",
			"preferdowhile, line_budget_exceeded, 4",
			"preferdowhile, multiline_body_braced_loop_while_line_over_limit, 3",
			"preferdowhile, multiline_body_kept_line_over_limit_stays_long, 3",
			"preferdowhile, multiline_body_shifted_line_over_limit_rewrapped, 4",
			"preferdowhile, multiline_body_while_line_over_limit, 4",
			"preferliteralsuffix, cast_rewrite_over_limit_narrower_than_its_line, 3",
			"preferliteralsuffix, folded_line_one_over_budget, 3",
			"preferliteralsuffix, folded_line_over_budget, 2",
			"preferliteralsuffix, folded_line_over_budget_only_after_tab_expansion, 3",
			"preferliteralsuffix, folded_line_wider_than_an_already_over_line, 2",
			"prefermathmethod, if_abs_fold_over_limit_narrower_than_its_padded_condition, 3",
			"prefermathmethod, if_max_after_else_fold_over_budget_only_after_tab_expansion, 4",
			"prefermathmethod, if_max_else_if_chain_comments_merge_past_the_limit, 4",
			"prefermathmethod, if_max_fold_one_over_line_budget, 3",
			"prefermathmethod, if_max_fold_over_line_budget, 3",
			"prefermathmethod, if_max_fold_wider_than_an_already_over_line, 3",
			"prefermathmethod, ternary_fold_one_over_line_budget, 3",
			"prefermathmethod, ternary_fold_over_budget_only_after_tab_expansion, 3",
			"prefermathmethod, ternary_fold_over_line_budget_with_directive_comment, 2",
			"preferstaticimport, comments_grow_single_line_past_budget, 4",
			"preferstaticimport, dot_at_end_of_line_over_the_line_budget, 4",
			"preferstaticimport, dot_at_end_of_line_over_the_line_budget_only_after_tab_expansion, 4",
			"preferstaticimport, dot_at_end_of_line_over_the_line_budget_with_directive_comment, 3",
			"redundantannotationsyntax, empty_parens_fold_over_limit, 4",
			"redundantannotationsyntax, empty_parens_fold_over_limit_only_after_tab_expansion, 4",
			"redundantannotationsyntax, empty_parens_fold_over_limit_with_directive_comment, 3",
			"redundantarraycreation, empty_array_fold_over_line_budget, 4",
			"redundantarraycreation, empty_array_fold_over_line_budget_breaks_at_the_operator, 3",
			"redundantarraycreation, empty_array_fold_over_line_budget_with_preceding_arg, 3",
			"redundantarraycreation, multiline_fold_over_line_budget, 5",
			"redundantarraycreation, multiline_fold_over_line_budget_only_after_tab_expansion, 3",
			"redundantarraycreation, multiline_fold_over_line_budget_with_directive_comment, 4"
	})
	@ParameterizedTest
	void testFixUntilSettledFixesPastTheLimit(
			@Nonnull String topic, @Nonnull String caseName, int expectedPasses
	) throws Exception {
		assertSettles(
				caseName,
				FixerTestUtil.strippedSlice(topic, caseName),
				FixerTestUtil.pipelineFixedLines(topic, caseName),
				expectedPasses
		);
	}

	@MethodSource("fixPastTheConfiguredLimitProvider")
	@ParameterizedTest
	void testFixUntilSettledFixPastTheConfiguredLimit(
			@Nonnull String topic,
			@Nonnull String caseName,
			int limit,
			int expectedPasses,
			@Nonnull List<String> wrapped
	) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", FixerTestUtil.strippedSlice(topic, caseName)));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, limit, null);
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
		final var content = Files.readString(file.toPath());
		assertEquals(
				String.join("\n", wrapped.isEmpty() ? FixerTestUtil.pipelineFixedLines(topic, caseName) : wrapped),
				content
		);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	/**
	 * The greedy slice's line is 126 wide and its first broken line fills to exactly 120, so a limit
	 * one lower moves that line's last operand down, and the line's own width leaves it whole.
	 */
	@CsvSource({
			"119, OPERAND_MOVED_DOWN, 3",
			"120, FIXED, 3",
			"125, FIXED, 3",
			"126, UNWRAPPED, 2"
	})
	@ParameterizedTest
	void testFixUntilSettledOperatorBreakFollowsTheConfiguredLimit(
			int limit, @Nonnull RewrapShape shape, int expectedPasses
	) throws Exception {
		final var caseName = "rewrap_operator_greedy_at_limit";
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		final var expected = new ArrayList<String>();
		switch (shape) {
			case FIXED -> expected.addAll(slice.fixedLines());
			case OPERAND_MOVED_DOWN -> {
				expected.addAll(slice.fixedLines());
				var first = 0;
				while (!expected.get(first).startsWith("\t\treturn "))
					++first;
				final var line = expected.get(first);
				final var last = line.lastIndexOf(" + ");
				expected.set(
						first + 1,
						"\t\t\t\t+ " + line.substring(last + " + ".length()) + " " + expected.get(first + 1).strip()
				);
				expected.set(first, line.substring(0, last));
			}
			case UNWRAPPED -> {
				for (var line : slice.inputLines())
					expected.add(line.replace("3000000000l", "3000000000L"));
			}
		}
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, limit, null);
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
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", expected), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@CsvSource({
			"array_type_style_multi_var_final_local_cascade, 3",
			"explicit_initialization_stale_event_inside_field_consolidation_span, 3",
			"field_consolidation_and_annotation_reorder_with_comment_between, 2",
			"field_consolidation_explicit_init_session, 4",
			"field_consolidation_explicit_init_shortens_long_initializer, 3",
			"field_consolidation_explicit_init_shrunk_line_three_fields, 4",
			"field_consolidation_explicit_init_stale_same_line_wrapped, 2",
			"field_consolidation_interleaved_three_keys_fold, 2",
			"field_consolidation_prefer_import_shortens_long_initializer, 3",
			"field_consolidation_suppressed_field_sorting_source_order, 2",
			"field_consolidation_suppressed_outer_nested_sorted, 3",
			"field_consolidation_wrapping_four_long_fields, 2",
			"field_sorting_move_exposes_field_consolidation_pair, 4",
			"field_sorting_split_final_rejoins_field_consolidation, 3",
			"fix_until_settled_one_pass_merge_stale_line, 4",
			"prefer_import_add_import_beside_collection_interface_same_simple_name, 3",
			"prefer_import_add_import_beside_specific_api_same_simple_name, 2",
			"prefer_import_add_import_expression_site, 2",
			"prefer_import_add_import_held_back_reverse_order, 2",
			"prefer_import_add_import_inside_field_sorting_move, 3",
			"prefer_import_add_import_on_demand_homonym_stays_qualified, 3",
			"prefer_import_add_import_same_fqn_three_sites, 2",
			"prefer_import_add_import_wildcard_bare_beside_collection_interface, 2",
			"prefer_import_add_import_wildcard_strip_beside_collection_interface, 2",
			"prefer_import_add_import_wildcard_strip_beside_specific_api, 2",
			"prefer_import_comment_inside_charset_qualifier, 4",
			"prefer_import_inside_field_consolidation_span_keeps_import, 3",
			"prefer_import_last_segment_annotation_after_modifier_cascade, 3",
			"prefer_import_last_segment_annotation_field_cascade, 3",
			"prefer_import_last_segment_annotation_local_variable_target_cascade, 3",
			"prefer_import_last_segment_annotation_unreadable_then_field_target_cascade, 3",
			"prefer_import_nested_outer_import_becomes_unused, 2",
			"prefer_import_split_name_explicit_init_same_continuation_line, 3",
			"prefer_import_split_name_fold_holds_same_line_event, 3",
			"prefer_import_split_name_keeps_binding_import, 2",
			"prefer_specific_api_assert_junit5_beside_unused_junit4_import, 4",
			"prefer_specific_api_redundant_import_plus_usage_rewrite, 3",
			"prefer_static_import_constant_alias_alone_in_chunk, 4",
			"unused_import_held_back_by_deferral_deleted_next_pass, 3"
	})
	@ParameterizedTest
	void testFixUntilSettledPipeline(@Nonnull String caseName, int expectedPasses) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		assertSettles(caseName, slice.inputLines(), slice.fixedLines(), expectedPasses);
	}

	@CsvSource({
			"rewrap_args_after_text_block_end, 3",
			"rewrap_args_after_text_block_end_deeper_content, 3",
			"rewrap_args_annotation_nested_left, 2",
			"rewrap_args_annotation_pairs, 3",
			"rewrap_args_block_lambda_argument_body_left, 3",
			"rewrap_args_call_statement, 3",
			"rewrap_args_case_group_label_line, 3",
			"rewrap_args_cast_lambda_body_call_splits, 3",
			"rewrap_args_chain_continuation_led_by_dot, 3",
			"rewrap_args_chain_first_call_second_round, 3",
			"rewrap_args_chain_last_call_only, 3",
			"rewrap_args_chain_receiver_before_ternary_argument, 3",
			"rewrap_args_chain_type_witness, 3",
			"rewrap_args_chained_constructor, 3",
			"rewrap_args_chained_constructor_call_resplit, 3",
			"rewrap_args_chained_constructor_in_expression_left, 2",
			"rewrap_args_chained_constructor_index_left, 2",
			"rewrap_args_chained_constructor_parenthesized_left, 2",
			"rewrap_args_chained_constructor_parenthesized_root_left, 2",
			"rewrap_args_comment_directive_stays, 2",
			"rewrap_args_comment_label_blocks, 2",
			"rewrap_args_comment_moved_then_split, 3",
			"rewrap_args_compute_if_absent, 3",
			"rewrap_args_continuation_one_line_at_budget, 3",
			"rewrap_args_continuation_one_over_per_line, 3",
			"rewrap_args_control_conditions, 3",
			"rewrap_args_ctor_call_shared_argument_line_splits, 3",
			"rewrap_args_ctor_call_this, 3",
			"rewrap_args_declarators_win, 3",
			"rewrap_args_delimiters_in_literals, 3",
			"rewrap_args_enum_constant, 3",
			"rewrap_args_enum_constant_shared_argument_line_splits, 3",
			"rewrap_args_enum_constant_with_body, 3",
			"rewrap_args_get_quantity_string, 3",
			"rewrap_args_get_string, 3",
			"rewrap_args_get_string_unknown_receiver, 3",
			"rewrap_args_label_refused, 2",
			"rewrap_args_lambda_after_text_block_end_deeper_content, 3",
			"rewrap_args_map_of, 3",
			"rewrap_args_nested_inner_resplit, 3",
			"rewrap_args_nested_outer_fits, 3",
			"rewrap_args_nested_outer_per_line_inner_fits, 3",
			"rewrap_args_nested_sole_call_outer_first, 3",
			"rewrap_args_new_parenthesized_outer, 3",
			"rewrap_args_new_shared_argument_line_left, 2",
			"rewrap_args_non_sole_lambda, 3",
			"rewrap_args_non_sole_new, 3",
			"rewrap_args_not_shorter_stays, 2",
			"rewrap_args_post_delayed, 3",
			"rewrap_args_post_delayed_final_multi_declarator, 3",
			"rewrap_args_post_delayed_final_multi_declarator_no_initializer, 3",
			"rewrap_args_put_key_call_left, 2",
			"rewrap_args_put_new, 3",
			"rewrap_args_qualified_new, 3",
			"rewrap_args_r_id_lambda, 3",
			"rewrap_args_rcurly_led_refused, 2",
			"rewrap_args_set_of, 3",
			"rewrap_args_shared_argument_line_after_item_left, 2",
			"rewrap_args_shared_argument_line_left, 2",
			"rewrap_args_shorter_wraps, 3",
			"rewrap_args_side_by_side_last_first, 3",
			"rewrap_args_side_by_side_last_refused, 3",
			"rewrap_args_sole_anonymous_class, 3",
			"rewrap_args_sole_arrays_as_list, 3",
			"rewrap_args_sole_block_lambda_final_multi_declarator, 3",
			"rewrap_args_sole_block_lambda_final_multi_declarator_no_initializer, 3",
			"rewrap_args_sole_braced_lambda, 3",
			"rewrap_args_sole_braceless_lambda_body_call_left, 2",
			"rewrap_args_sole_call_argument_outer_equal_length, 3",
			"rewrap_args_sole_call_argument_outer_never_shorter, 3",
			"rewrap_args_sole_call_argument_outer_one_shorter, 3",
			"rewrap_args_sole_lambda, 3",
			"rewrap_args_sole_lambda_body_resplit, 3",
			"rewrap_args_sole_list_copy_of, 3",
			"rewrap_args_sole_list_of, 3",
			"rewrap_args_sole_new, 3",
			"rewrap_args_super_one_never_shorter, 2",
			"rewrap_args_super_parenthesized_outer, 3",
			"rewrap_args_super_parenthesized_outer_call, 3",
			"rewrap_args_super_parenthesized_outer_cast, 3",
			"rewrap_args_super_parenthesized_outer_ternary, 3",
			"rewrap_args_super_qualified, 3",
			"rewrap_args_super_shared_argument_line_left, 2",
			"rewrap_args_super_sole_lambda, 3",
			"rewrap_args_super_two, 3",
			"rewrap_args_supplementary_at_budget, 3",
			"rewrap_args_supplementary_one_over, 3",
			"rewrap_args_switch_arm_assignment, 3",
			"rewrap_args_switch_arm_call, 3",
			"rewrap_args_tab_at_budget, 3",
			"rewrap_args_tab_one_over, 3",
			"rewrap_args_text_block_argument_line, 3",
			"rewrap_args_text_block_last_refused, 2",
			"rewrap_args_this_lambda, 3",
			"rewrap_arrow_body_operators, 3",
			"rewrap_assign_array_initializer_rhs, 3",
			"rewrap_assign_braceless_body, 4",
			"rewrap_assign_braceless_do, 4",
			"rewrap_assign_braceless_do_tier2_body_on_do_line, 4",
			"rewrap_assign_braceless_else, 4",
			"rewrap_assign_braceless_for, 4",
			"rewrap_assign_braceless_for_each, 4",
			"rewrap_assign_braceless_while, 4",
			"rewrap_assign_call_split_directly, 3",
			"rewrap_assign_chained_first_operand, 3",
			"rewrap_assign_field_at_budget, 2",
			"rewrap_assign_field_one_over, 3",
			"rewrap_assign_fits_once_annotation_moves, 3",
			"rewrap_assign_lambda_rhs, 3",
			"rewrap_assign_new_rhs, 3",
			"rewrap_assign_ternary_fits_after_break, 3",
			"rewrap_assign_ternary_rhs, 3",
			"rewrap_chain_all_tiny_arguments_widest_first, 3",
			"rewrap_comment_argument_label_stays, 3",
			"rewrap_comment_argument_line, 3",
			"rewrap_comment_case_group_label_line, 3",
			"rewrap_comment_catch_lines, 3",
			"rewrap_comment_clause_semicolon_stays, 2",
			"rewrap_comment_directive_stays, 2",
			"rewrap_comment_do_while_while_line, 3",
			"rewrap_comment_else_brace_pulled_up, 3",
			"rewrap_comment_else_if_braceless, 3",
			"rewrap_comment_else_if_branches, 3",
			"rewrap_comment_else_if_condition_continuation, 3",
			"rewrap_comment_else_if_existing_comment, 3",
			"rewrap_comment_else_if_nested_in_catch, 3",
			"rewrap_comment_else_if_two_trailing, 3",
			"rewrap_comment_empty_catch, 3",
			"rewrap_comment_escaped_line_terminator_stays, 1",
			"rewrap_comment_escaped_plain_character_moves, 3",
			"rewrap_comment_finally_brace_pulled_up, 3",
			"rewrap_comment_line_moves, 3",
			"rewrap_comment_moved_then_assign_break, 3",
			"rewrap_comment_multi_catch_brace_pulled_up, 3",
			"rewrap_comment_refused_after_block_comment_close, 2",
			"rewrap_comparison_tail_call_split, 3",
			"rewrap_comparison_tail_chain, 3",
			"rewrap_comparison_tail_left, 2",
			"rewrap_comparison_tail_operand, 3",
			"rewrap_condition_continued_led_by_operator, 3",
			"rewrap_condition_continued_statements, 3",
			"rewrap_declarators_field_four, 3",
			"rewrap_declarators_not_shorter_stays, 2",
			"rewrap_for_header_calls_left, 2",
			"rewrap_for_header_ternary_argument_wraps, 3",
			"rewrap_guard_group_body_call_first, 3",
			"rewrap_guard_group_long_guard, 3",
			"rewrap_guard_group_without_body_call, 3",
			"rewrap_guard_plain_body_call_first, 3",
			"rewrap_inner_comparison_left, 2",
			"rewrap_inner_logical_argument_line, 3",
			"rewrap_inner_logical_call_too_long, 3",
			"rewrap_inner_logical_calls_side_by_side, 3",
			"rewrap_inner_logical_conditions, 3",
			"rewrap_inner_logical_long_tail, 3",
			"rewrap_inner_logical_long_tail_call_splits, 3",
			"rewrap_inner_logical_long_tail_left, 2",
			"rewrap_inner_logical_nested, 3",
			"rewrap_inner_logical_short_comparison_tail, 3",
			"rewrap_inner_logical_short_comparison_tail_left, 2",
			"rewrap_line_from_first_of_several_passes, 4",
			"rewrap_multiline_header_brace_at_limit, 3",
			"rewrap_multiline_header_else_if_call, 4",
			"rewrap_multiline_header_for, 4",
			"rewrap_multiline_header_if, 4",
			"rewrap_multiline_header_rewrapped_too, 4",
			"rewrap_multiline_header_while, 4",
			"rewrap_operator_additive, 3",
			"rewrap_operator_annotated_field_initializer, 4",
			"rewrap_operator_annotation_nested_left, 2",
			"rewrap_operator_annotation_value, 3",
			"rewrap_operator_anonymous_class_operand, 3",
			"rewrap_operator_argument_label_left, 2",
			"rewrap_operator_argument_line, 3",
			"rewrap_operator_array_initializer_left, 3",
			"rewrap_operator_arrow_and_method_ref_kept, 3",
			"rewrap_operator_assignment_targets, 3",
			"rewrap_operator_bitwise, 3",
			"rewrap_operator_block_lambda_among_several_left, 3",
			"rewrap_operator_block_lambda_body, 3",
			"rewrap_operator_braceless_body_braced, 4",
			"rewrap_operator_calls_side_by_side, 3",
			"rewrap_operator_case_group_return, 3",
			"rewrap_operator_casts, 3",
			"rewrap_operator_char_literal_operands, 3",
			"rewrap_operator_comment_moved_then_break, 3",
			"rewrap_operator_comparisons_kept, 3",
			"rewrap_operator_declarator_continuation_line, 3",
			"rewrap_operator_declarators, 3",
			"rewrap_operator_directive_left, 2",
			"rewrap_operator_do_while_condition, 3",
			"rewrap_operator_do_while_condition_after_brace, 3",
			"rewrap_operator_else_if_condition, 3",
			"rewrap_operator_enum, 3",
			"rewrap_operator_equality, 3",
			"rewrap_operator_for_header_left, 2",
			"rewrap_operator_generics_not_operators, 3",
			"rewrap_operator_greedy_at_limit, 3",
			"rewrap_operator_greedy_condition_paren, 3",
			"rewrap_operator_greedy_one_over, 3",
			"rewrap_operator_greedy_semicolon_at_limit, 3",
			"rewrap_operator_greedy_semicolon_one_over, 3",
			"rewrap_operator_if_condition, 3",
			"rewrap_operator_if_condition_braced, 3",
			"rewrap_operator_inline_comment_moved_then_break, 3",
			"rewrap_operator_instanceof, 3",
			"rewrap_operator_intersection_cast_kept, 3",
			"rewrap_operator_label_left, 2",
			"rewrap_operator_logical, 3",
			"rewrap_operator_mid_line_tab, 3",
			"rewrap_operator_multiplicative, 3",
			"rewrap_operator_nested_class_indent, 3",
			"rewrap_operator_nested_lambda_body, 3",
			"rewrap_operator_nested_ternary_operand, 3",
			"rewrap_operator_operand_line_breaks_at_its_level, 3",
			"rewrap_operator_operand_over_limit_first_left, 2",
			"rewrap_operator_operand_over_limit_middle, 3",
			"rewrap_operator_operator_text_in_string, 3",
			"rewrap_operator_parenthesized_left_operand, 3",
			"rewrap_operator_parenthesized_right_operand, 3",
			"rewrap_operator_parenthesized_whole_left, 2",
			"rewrap_operator_pattern_matching, 3",
			"rewrap_operator_postfix_operand, 3",
			"rewrap_operator_precedence_a_plus_b_times_c, 3",
			"rewrap_operator_precedence_and_or, 3",
			"rewrap_operator_precedence_times_kept, 3",
			"rewrap_operator_relational, 3",
			"rewrap_operator_return_greedy_fill, 3",
			"rewrap_operator_rhs_after_assignment_break, 3",
			"rewrap_operator_shared_argument_line_left, 2",
			"rewrap_operator_shift, 3",
			"rewrap_operator_sole_lambda_body, 3",
			"rewrap_operator_sole_ternary_operand, 3",
			"rewrap_operator_string_concat, 3",
			"rewrap_operator_supplementary_before_operator, 3",
			"rewrap_operator_switch_expression_operand_left, 2",
			"rewrap_operator_switch_guard, 3",
			"rewrap_operator_switch_selector, 3",
			"rewrap_operator_ternary_condition_line, 3",
			"rewrap_operator_ternary_operand, 3",
			"rewrap_operator_ternary_root_not_broken, 3",
			"rewrap_operator_text_block_lines_left, 2",
			"rewrap_operator_then_operand_split, 3",
			"rewrap_operator_this_super, 3",
			"rewrap_operator_unary_operands, 3",
			"rewrap_operator_untouched_left, 1",
			"rewrap_operator_while_condition, 3",
			"rewrap_operator_yield, 3",
			"rewrap_params_abstract, 3",
			"rewrap_params_ctor, 3",
			"rewrap_params_method, 3",
			"rewrap_params_receiver, 3",
			"rewrap_params_record_components, 3",
			"rewrap_params_record_components_per_line_when_they_fit, 3",
			"rewrap_params_varargs_generics, 3",
			"rewrap_ternary_among_several_fits, 3",
			"rewrap_ternary_among_several_still_long, 3",
			"rewrap_ternary_argument_logical_condition, 3",
			"rewrap_ternary_assignment_break_refused, 3",
			"rewrap_ternary_block_lambda_body_left, 3",
			"rewrap_ternary_call_and_in_sole_argument_condition, 3",
			"rewrap_ternary_call_chained_in_sole_argument_condition, 3",
			"rewrap_ternary_call_compared_in_multiline_condition_left, 2",
			"rewrap_ternary_call_compared_in_sole_argument_condition, 3",
			"rewrap_ternary_call_in_branch, 3",
			"rewrap_ternary_call_in_condition, 3",
			"rewrap_ternary_call_in_sole_argument_branch, 3",
			"rewrap_ternary_call_in_sole_argument_condition, 3",
			"rewrap_ternary_call_in_this_argument_condition, 3",
			"rewrap_ternary_call_negated_in_sole_argument_condition, 3",
			"rewrap_ternary_chained_constructor_index_left, 2",
			"rewrap_ternary_compound_assignment, 3",
			"rewrap_ternary_declarator_break_refused, 3",
			"rewrap_ternary_for_header_left, 2",
			"rewrap_ternary_inside_expression_left, 2",
			"rewrap_ternary_lambda_body_left, 3",
			"rewrap_ternary_logical_condition_first, 3",
			"rewrap_ternary_nested_false_branch, 3",
			"rewrap_ternary_nested_in_unwrapped_outer_left, 2",
			"rewrap_ternary_nested_true_branch, 3",
			"rewrap_ternary_parenthesized_condition, 3",
			"rewrap_ternary_postfix_false_branch, 3",
			"rewrap_ternary_r_id, 3",
			"rewrap_ternary_return, 3",
			"rewrap_ternary_return_assignment_left, 2",
			"rewrap_ternary_short_call_condition_first, 3",
			"rewrap_ternary_sole_argument, 3",
			"rewrap_ternary_sole_argument_after_text_block_end, 3",
			"rewrap_ternary_sole_argument_after_text_block_end_deeper_content, 3",
			"rewrap_ternary_sole_argument_chain_condition, 3",
			"rewrap_ternary_sole_argument_ctor_call, 3",
			"rewrap_ternary_sole_argument_enum_constant, 3",
			"rewrap_ternary_sole_argument_in_lambda_body_left, 2",
			"rewrap_ternary_sole_argument_in_non_last_argument_left, 2",
			"rewrap_ternary_sole_argument_new, 3",
			"rewrap_ternary_sole_argument_parenthesized_condition, 3",
			"rewrap_ternary_sole_argument_super, 3",
			"rewrap_ternary_sole_argument_super_parenthesized_outer, 3",
			"rewrap_ternary_spread_argument_shared_line_left, 2",
			"rewrap_ternary_this, 3",
			"rewrap_ternary_yield_left, 2",
			"rewrap_try_existing_resource_stays, 2",
			"rewrap_try_single_resource_and_while_condition_split_inward, 3",
			"rewrap_try_single_resource_two_inner_calls, 3",
			"rewrap_try_two_resources, 3",
			"rewrap_try_two_resources_fit_shared_line, 3",
			"rewrap_try_two_resources_trailing_semicolon, 3",
			"rewrap_two_touched_long_lines, 3",
			"rewrap_untouched_beside_touched, 3"
	})
	@ParameterizedTest
	void testFixUntilSettledRewrap(@Nonnull String caseName, int expectedPasses) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		assertSettles(caseName, slice.inputLines(), slice.fixedLines(), expectedPasses);
	}

	@CsvSource({
			"rewrap_assign_field_at_budget, 119, true, 3",
			"rewrap_assign_field_at_budget, 120, false, 2",
			"rewrap_assign_field_one_over, 121, false, 2",
			"rewrap_two_touched_long_lines, 100, true, 3",
			"rewrap_two_touched_long_lines, 140, false, 2"
	})
	@ParameterizedTest
	void testFixUntilSettledRewrapFollowsTheConfiguredLimit(
			@Nonnull String caseName, int limit, boolean wrapped, int expectedPasses
	) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		final var expected = new ArrayList<String>();
		for (var line : slice.inputLines()) {
			final var fixed = line.replace("3000000000l;", "3000000000L;");
			if (wrapped && !fixed.equals(line)) {
				expected.add(fixed.substring(0, fixed.indexOf(" = ")) + " =");
				expected.add("\t\t\t3000000000L;");
			}
			else
				expected.add(fixed);
		}
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, limit, null);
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
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, LineLength.max(), "the run left its limit set on this thread");
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", expected), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	/** Both lines are 120 wide, over the configured limit but not the default one, and only the second is fixed. */
	@Test
	void testFixUntilSettledRewrapKeepsAnUntouchedLineOverTheConfiguredLimit() throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_untouched_beside_touched");
		final var source = String.join("\n", slice.inputLines()).replace("long a", "long ").replace("long b", "long ");
		assertEquals(
				List.of(120, 120),
				source.lines().filter(line -> line.startsWith("\t")).map(LineLength::tabExpandedLength).toList()
		);
		final var file = tempDir.resolve("Untouched.java").toFile();
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, 100, null);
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
		final var content = Files.readString(file.toPath());
		assertEquals(source.replace(" = 3000000000l;", " =\n\t\t\t3000000000L;"), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@MethodSource("rewrapLineSeparatorProvider")
	@ParameterizedTest
	void testFixUntilSettledRewrapKeepsLineSeparator(
			@Nonnull String caseName, @Nonnull String separator
	) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		final var file = tempDir.resolve("Separator.java").toFile();
		Files.writeString(file.toPath(), String.join(separator, slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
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
		final var content = Files.readString(file.toPath());
		assertEquals(String.join(separator, slice.fixedLines()), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	/**
	 * The arguments slice's line is 144 wide and its arguments' shared line 120, so they share it at a
	 * limit of 120 and part at 119; the return slice's line is 138 wide. Each line wraps below its own
	 * width and stays at it.
	 */
	@CsvSource({
			"rewrap_args_continuation_one_line_at_budget, 119, PER_ITEM, 3",
			"rewrap_args_continuation_one_line_at_budget, 120, FIXED, 3",
			"rewrap_args_continuation_one_line_at_budget, 143, FIXED, 3",
			"rewrap_args_continuation_one_line_at_budget, 144, UNWRAPPED, 2",
			"rewrap_ternary_return, 137, FIXED, 3",
			"rewrap_ternary_return, 138, UNWRAPPED, 2"
	})
	@ParameterizedTest
	void testFixUntilSettledRewrapSplitFollowsTheConfiguredLimit(
			@Nonnull String caseName,
			int limit,
			@Nonnull RewrapShape shape,
			int expectedPasses
	) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		final var expected = new ArrayList<String>();
		switch (shape) {
			case FIXED -> expected.addAll(slice.fixedLines());
			case PER_ITEM -> {
				for (var line : slice.fixedLines()) {
					final var shared = line.indexOf("3000000000L, ");
					if (shared < 0)
						expected.add(line);
					else {
						expected.add(line.substring(0, shared) + "3000000000L,");
						expected.add(line.substring(0, shared) + line.substring(shared + "3000000000L, ".length()));
					}
				}
			}
			case UNWRAPPED -> {
				for (var line : slice.inputLines())
					expected.add(line.replace("3000000000l", "3000000000L"));
			}
		}
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK, CheckstylePlugin.UNLIMITED, limit, null);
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
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", expected), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@CsvSource({
			"nounnecessarythis, remove_this_six_reads_on_one_line, 2",
			"preferdowhile, multiline_body_nested_prefer_do_while, 3",
			"preferdowhile, multiline_body_tier3_same_layout_as_pre, 3",
			"recordformatting, fix_brace_open_next_line_and_empty_split, 2",
			"recordformatting, fix_brace_open_next_line_and_non_empty_same_line, 2",
			"recordformatting, fix_component_and_non_empty_body_on_rparen_line, 2",
			"recordformatting, fix_open_brace_comment_on_brace_line, 2",
			"recordformatting, fix_open_brace_comment_own_line, 2"
	})
	@ParameterizedTest
	void testFixUntilSettledTopic(
			@Nonnull String topic, @Nonnull String caseName, int expectedPasses
	) throws Exception {
		assertSettles(
				caseName,
				FixerTestUtil.strippedSlice(topic, caseName),
				TestResources.loadCaseSlice(topic, caseName).fixedLines(),
				expectedPasses
		);
	}

	/**
	 * RedundantImport and UnusedImports both report a {@code java.lang} import, so the second delete
	 * lands on whatever line moved up into its place; a blank there goes only when no blank is left
	 * separating what surrounds it.
	 */
	@CsvSource({
			"all_imports_removed_keeps_package_blank, 3",
			"java_lang_import_opening_the_file_takes_its_blank, 2",
			"last_import_keeps_blank_before_class, 2"
	})
	@ParameterizedTest
	void testImportCascadeBlankLine(@Nonnull String caseName, int expectedPasses) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		assertSettles(caseName, slice.inputLines(), slice.fixedLines(), expectedPasses);
	}

	@CsvSource({
			"prefermathmethod, clamp_cast_arg, 20, 21",
			"preferspecificapi, as_list_multiple_args, 8, 9",
			"preferspecificapi, chained_call_get_zero, 20, 21",
			"preferspecificapi, chained_call_resolved_remove_first, 20, 21",
			"preferspecificapi, char_sequence_length_equals_zero, 14, 15",
			"preferspecificapi, collect_to_unmodifiable_list, 15, 16",
			"preferspecificapi, format_one_arg, 14, 15",
			"preferspecificapi, get_size_minus_one, 20, 21",
			"preferspecificapi, remove_last, 20, 21",
			"preferspecificapi, sort_beside_a_surviving_collections_call, 7, 8",
			"preferspecificapi, to_array_string, 10, 11",
			"preferspecificapi, unmodifiable_as_list, 9, 10",
			"preferstandardcharsets, for_name_utf_8, 6, 7",
			"preferstandardcharsets, specific_scanner_path_keeps_io_exception, 9, 10",
			"prefervar, for_each, 9, 10"
	})
	@ParameterizedTest
	public void testJavaReleaseGatesTheFix(
			@Nonnull String topic, @Nonnull String caseName, @Nonnull String belowRelease, @Nonnull String atRelease
	) throws Exception {
		assertJavaReleaseGate(topic, caseName, belowRelease, atRelease);
	}

	/**
	 * A {@code StringBuilder} has {@code isEmpty} from Java 15, so below it the loop's {@code isEmpty}
	 * read keeps the concatenation. The local is {@code var}, which PreferVar leaves alone at both.
	 */
	@Test
	public void testJavaReleaseGatesTheJitIsEmptyFix() throws Exception {
		assertJavaReleaseGate(
				"jit_is_empty",
				List.of(
						"import java.util.List;",
						"class T {",
						"\tvoid m(List<String> list) {",
						"\t\tvar s = \"z\";",
						"\t\tfor (var x : list)",
						"\t\t\ts = s + s.isEmpty() + x;",
						"\t\tSystem.out.println(s);",
						"\t}",
						"}"
				),
				List.of(
						"import java.util.List;",
						"class T {",
						"\tvoid m(List<String> list) {",
						"\t\tfinal var sb = new StringBuilder();",
						"\t\tsb.append(\"z\");",
						"\t\tfor (var x : list)",
						"\t\t\tsb.append(sb.isEmpty()).append(x);",
						"\t\tfinal var s = sb.toString();",
						"\t\tSystem.out.println(s);",
						"\t}",
						"}"
				),
				"14",
				"15"
		);
	}

	/** {@code Predicate.not} is Java 11, so below it both qualified calls stay. */
	@Test
	public void testJavaReleaseGatesThePredicateNotStaticImport() throws Exception {
		assertJavaReleaseGate(
				"predicate_not",
				FixerTestUtil.strippedSlice("preferstaticimport", "predicate_not_two_uses"),
				List.of(
						"import static java.util.function.Predicate.not;",
						"",
						"import java.util.List;",
						"import java.util.function.Predicate;",
						"class InputPreferStaticImportPredicateNotTwoUsesSliceViolation {",
						"\tList<String> twoUses(List<String> list) {",
						"\t\treturn list.stream()",
						"\t\t\t\t.filter(not(String::isEmpty))",
						"\t\t\t\t.filter(not(s -> s.startsWith(\"#\")))",
						"\t\t\t\t.toList();",
						"\t}",
						"}"
				),
				"10",
				"11"
		);
	}

	@Test
	public void testJitInefficiencyToArraySized() throws Exception {
		assertSliceFix("jitinefficiency", "allocation_to_array_sized_size_expr", 1, false, "29");
	}

	@Test
	public void testLongLineFalseBranchOfASoleTernaryArgumentSettles() throws Exception {
		final var operand = "b".repeat(85);
		assertSettles(
				"long_line_false_branch_of_a_sole_ternary_argument",
				List.of(
						"class T {",
						"\tvoid m() {",
						"\t\tuse(flag",
						"\t\t\t\t? dddd",
						"\t\t\t\t: 3000000000l + " + operand + " + cccc",
						"\t\t);",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tvoid m() {",
						"\t\tuse(flag",
						"\t\t\t\t? dddd",
						"\t\t\t\t: 3000000000L + " + operand,
						"\t\t\t\t\t\t+ cccc",
						"\t\t);",
						"\t}",
						"}"
				),
				3
		);
	}

	@Test
	public void testLongLineStackedOperandLinesSettle() throws Exception {
		final var a1 = "p".repeat(60);
		final var a2 = "q".repeat(60);
		final var b1 = "r".repeat(100);
		final var parameters = List.of(
				"\tboolean m(",
				"\t\t\tboolean " + a1 + ",",
				"\t\t\tboolean " + a2 + ",",
				"\t\t\tboolean " + b1 + ",",
				"\t\t\tboolean bb,",
				"\t\t\tboolean done,",
				"\t\t\tlong first",
				"\t) {"
		);
		final var input = new ArrayList<>(List.of("class T {"));
		input.addAll(parameters);
		input.addAll(List.of(
				"\t\treturn 3000000000l > first || " + a1 + " && " + a2 + " || " + b1 + " && bb || done;", "\t}", "}"
		));
		final var fixed = new ArrayList<>(List.of("class T {"));
		fixed.addAll(parameters);
		fixed.addAll(List.of(
				"\t\treturn 3000000000L > first",
				"\t\t\t\t|| " + a1,
				"\t\t\t\t\t\t&& " + a2,
				"\t\t\t\t|| " + b1,
				"\t\t\t\t\t\t&& bb",
				"\t\t\t\t|| done;",
				"\t}",
				"}"
		));
		assertSettles("long_line_stacked_operand_lines", input, fixed, 3);
	}

	@Test
	public void testLongLineTrueBranchOfASoleTernaryArgumentSettles() throws Exception {
		final var operand = "b".repeat(85);
		assertSettles(
				"long_line_true_branch_of_a_sole_ternary_argument",
				List.of(
						"class T {",
						"\tvoid m() {",
						"\t\tuse(flag",
						"\t\t\t\t? 3000000000l + " + operand + " + cccc",
						"\t\t\t\t: dddd",
						"\t\t);",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tvoid m() {",
						"\t\tuse(flag",
						"\t\t\t\t? 3000000000L + " + operand,
						"\t\t\t\t\t\t+ cccc",
						"\t\t\t\t: dddd",
						"\t\t);",
						"\t}",
						"}"
				),
				3
		);
	}

	@Test
	public void testMinSdkGatesCharsetForName() throws Exception {
		assertMinSdkGate("preferstandardcharsets", "for_name_utf_8", "18", "19");
	}

	@Test
	public void testMinSdkGatesCharsetScanner() throws Exception {
		assertMinSdkGate("preferstandardcharsets", "specific_scanner_path_keeps_io_exception", "33", "34");
	}

	@Test
	public void testMinSdkGatesCharsetStoreToXml() throws Exception {
		assertMinSdkGate("preferstandardcharsets", "charset_api_35_store_to_xml_output_stream_parameter", "34", "35");
	}

	@Test
	public void testMinSdkGatesCharsetUrlEncoder() throws Exception {
		assertMinSdkGate("preferstandardcharsets", "reflected_call_other_args_scanned", "32", "33");
	}

	@Test
	public void testMinSdkGatesCollectionsSort() throws Exception {
		assertMinSdkGate("preferspecificapi", "sort_beside_a_surviving_collections_call", "23", "24");
	}

	@Test
	public void testMinSdkGatesStringFormat() throws Exception {
		assertMinSdkGate("preferspecificapi", "format_one_arg", "33", "34");
	}

	@Test
	public void testMinSdkGatesToArray() throws Exception {
		assertMinSdkGate("preferspecificapi", "to_array_string", "32", "33");
	}

	@Test
	public void testMixedFixAndSkipFromSameCheck() throws Exception {
		final var output = assertPipelineFix("mixed_fix_and_skip_from_same_check", 2, true);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), output.result().skippedReasons().get("FieldSortingCheck"));
	}

	/** The literal fixes on both header lines land before the braces on the second one go. */
	@Test
	public void testMultilineHeaderConditionFixesSettle() throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "multiline_header_condition_fixes");
		assertSettles("multiline_header_condition_fixes", slice.inputLines(), slice.fixedLines(), 3);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"rewrap_multiline_header_brace_at_limit",
			"rewrap_multiline_header_else_if_call",
			"rewrap_multiline_header_for",
			"rewrap_multiline_header_if",
			"rewrap_multiline_header_rewrapped_too",
			"rewrap_multiline_header_while"
	})
	public void testMultilineHeaderRewrapSecondRunChangesNothing(@Nonnull String caseName) throws Exception {
		final var fixed = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName).fixedLines();
		assertSettles(caseName, fixed, fixed, 1);
	}

	/**
	 * The closing event re-lays-out the whole call, so the opening event sits on a line that fix changed and
	 * is held back to the next pass, which finds the call clean.
	 */
	@Test
	public void testMultilineOpenCloseGeneral() throws Exception {
		final var output = assertSliceFix("multilinecallformatting", "open_close_two_args_collapse", 1, true, MIN_SDK);
		assertEquals(
				List.of(SkipMessages.FIX_SUPPRESSED),
				output.result().skippedReasons().get("MultilineCallFormattingCheck")
		);
	}

	@Test
	public void testMultilineStackedCloserMisalignedOver120Realigned() throws Exception {
		final var output = assertSliceFix(
				"multilinecallformatting", "chained_constructor_stacked_closer_misaligned_over_120", 1, false, MIN_SDK
		);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@Test
	public void testMultipleChecksMultilineHeaderUnwrapped() throws Exception {
		final var output = assertPipelineFix("multiple_checks_multiline_header_unwrapped", 2, false);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@Test
	public void testMultipleChecksSkipReasons() throws Exception {
		final var output = assertPipelineFix("multiple_checks_skip_reasons", 1, false);
		assertTrue(output.result().skippedReasons().containsKey("ControlFlowBracesCheck"));
		assertEquals(
				SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT,
				output.result().skippedReasons().get("ControlFlowBracesCheck").getFirst()
		);
	}

	@Test
	public void testNoUnnecessaryThisCommentAroundDot() throws Exception {
		final var output = assertSliceFix(
				"nounnecessarythis", "remove_this_comment_before_and_after_dot_one_pass", 2, false, MIN_SDK
		);
		assertTrue(output.content().contains("/* c */"));
		assertTrue(output.content().contains("/* d */"));
		assertTrue(output.result().skippedReasons().getOrDefault("NoUnnecessaryThisCheck", List.of()).isEmpty());
	}

	/**
	 * The continuation line is tab-indented, so the reported column is tab-expanded while the char
	 * index the fixer works from is not. A wrong conversion in {@code FixerAst.locate} mangles this
	 * case and no other.
	 */
	@Test
	public void testNoUnnecessaryThisDotOnNextLine() throws Exception {
		final var output = assertSliceFix("nounnecessarythis", "remove_this_dot_on_next_line", 1, false, MIN_SDK);
		assertTrue(output.result().skippedReasons().getOrDefault("NoUnnecessaryThisCheck", List.of()).isEmpty());
	}

	/**
	 * ControlFlowBraces moves the {@code if} off the line it shares with an earlier statement and its
	 * body down, and PreferDirectBooleanReturn then collapses the pair. OneStatementPerLine keeps the
	 * input out of every slice.
	 */
	@Test
	public void testPreferDirectBooleanReturnCodeBeforeIfSettles() throws Exception {
		assertSettles(
				"prefer_direct_boolean_return_code_before_if",
				List.of(
						"class T {",
						"\tboolean set;",
						"",
						"\tboolean f(boolean flag) {",
						"\t\tset = flag; if (flag) return true;",
						"\t\treturn false;",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tboolean set;",
						"",
						"\tboolean f(boolean flag) {",
						"\t\tset = flag;",
						"\t\treturn flag;",
						"\t}",
						"}"
				),
				3
		);
	}

	/**
	 * The redundant {@code if} is a do-while body whose {@code while} shares the {@code else} branch's
	 * line, which OneStatementPerLine keeps out of every slice. ControlFlowBraces braces the body
	 * before OneStatementPerLine would split the line, so the {@code while} cuddles the brace.
	 */
	@Test
	public void testPreferDirectBooleanReturnCuddledWhileSettles() throws Exception {
		assertSettles(
				"prefer_direct_boolean_return_unbraced_parent_cuddled_while",
				List.of(
						"class T {",
						"\tboolean f(boolean a, String s) {",
						"\t\tdo",
						"\t\t\tif (s.isEmpty() && s.isBlank())",
						"\t\t\t\treturn true;",
						"\t\t\telse",
						"\t\t\t\treturn true; while (a);",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tboolean f(boolean a, String s) {",
						"\t\tdo {",
						"\t\t\tif (s.isEmpty())",
						"\t\t\t\ts.isBlank();",
						"\t\t\treturn true;",
						"\t\t} while (a);",
						"\t}",
						"}"
				),
				2
		);
	}

	/**
	 * A redundant {@code if} nested in an unbraced one, with both {@code else} branches on the same
	 * line: OneStatementPerLine and ControlFlowBraces split the line before PreferDirectBooleanReturn
	 * hoists the call. OneStatementPerLine keeps the line out of every slice.
	 */
	@Test
	public void testPreferDirectBooleanReturnElseSuffixSettles() throws Exception {
		assertSettles(
				"prefer_direct_boolean_return_unbraced_parent_else_suffix",
				List.of(
						"class T {",
						"\tboolean f(boolean a) {",
						"\t\tif (a) if (log()) return true; else return true; else return false;",
						"\t}",
						"",
						"\tboolean log() {",
						"\t\treturn true;",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tboolean f(boolean a) {",
						"\t\tif (a) {",
						"\t\t\tlog();",
						"\t\t\treturn true;",
						"\t\t}",
						"\t\telse",
						"\t\t\treturn false;",
						"\t}",
						"",
						"\tboolean log() {",
						"\t\treturn true;",
						"\t}",
						"}"
				),
				5
		);
	}

	/** An {@code if}-{@code else} pair on one line, which OneStatementPerLine keeps out of every slice. */
	@Test
	public void testPreferDirectBooleanReturnInlineElseSettles() throws Exception {
		assertSettles(
				"prefer_direct_boolean_return_two_statements_with_inline_else",
				List.of(
						"class T {",
						"\tboolean f(boolean a) {",
						"\t\tif (a) return true; else return false;",
						"\t}",
						"}"
				),
				List.of(
						"class T {",
						"\tboolean f(boolean a) {",
						"\t\treturn a;",
						"\t}",
						"}"
				),
				4
		);
	}

	/**
	 * The loop is braced: a braceless one spanning lines is ControlFlowBraces' to fix first, which takes
	 * the first pass.
	 */
	@Test
	public void testPreferDoWhileKeepsAMultiLineBodyBraced() throws Exception {
		assertSliceFix("preferdowhile", "multiline_body_braced_loop", 1, false, MIN_SDK);
	}

	/**
	 * Dropping the negations leaves a comparison, which the next pass reports and refuses without
	 * the operand types. A slice cannot hold the refused error its fix leaves behind.
	 */
	@Test
	public void testPreferExactAssertionNegationChainComparisonHandoffSettles() throws Exception {
		assertSettles(
				"prefer_exact_assertion_negation_chain_comparison_handoff",
				List.of(
						"import org.junit.jupiter.api.Assertions;",
						"class T {",
						"\tvoid f(int a, int b) {",
						"\t\tAssertions.assertTrue(!!(a == b));",
						"\t}",
						"}"
				),
				List.of(
						"import org.junit.jupiter.api.Assertions;",
						"class T {",
						"\tvoid f(int a, int b) {",
						"\t\tAssertions.assertTrue(a == b);",
						"\t}",
						"}"
				),
				2
		);
	}

	@Test
	public void testPreferExactAssertionNegationChainParity() throws Exception {
		final var output = assertSliceFix("preferexactassertion", "negation_chain_parity_six_sites", 6, false, MIN_SDK);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@Test
	public void testPreferExactAssertionQualifiedJunit4NegationFallback() throws Exception {
		final var output = assertSliceFix(
				"preferexactassertion", "qualified_assert_negated_instance_of_falls_back_to_negation", 1, false, MIN_SDK
		);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@Test
	public void testPreferImportAddsImportCrlf() throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "prefer_import_add_import_package_no_imports");
		final var file = tempDir.resolve("Crlf.java").toFile();
		Files.writeString(file.toPath(), String.join("\r\n", slice.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(1, CheckstyleFixAction.doExecute(config, false, List.of(file))[1]);
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\r\n", slice.fixedLines()), content);
		verifyFixedOutputClean(file, content, MIN_SDK, true);
	}

	/** Where the one pass puts the import it adds, against the package line, the imports and what heads the file. */
	@CsvSource({
			"prefer_import_add_import_before_javadoc_class, 1",
			"prefer_import_add_import_below_license_header, 1",
			"prefer_import_add_import_below_static_only, 1",
			"prefer_import_add_import_default_package_no_imports, 1",
			"prefer_import_add_import_into_new_group, 1",
			"prefer_import_add_import_into_same_group, 1",
			"prefer_import_add_import_nested_sorts_before_outer, 1",
			"prefer_import_add_import_package_no_imports, 1",
			"prefer_import_add_import_split_name_tab_indented, 1",
			"prefer_import_add_import_two_fqns_two_imports, 2"
	})
	@ParameterizedTest
	public void testPreferImportAddsImportPlacement(@Nonnull String caseName, int expectedFixCount) throws Exception {
		assertPipelineFix(caseName, expectedFixCount, true);
	}

	/** Another file of the Android module imports {@code android.R}, so the report is an error and the fix adds the import. */
	@Test
	public void testPreferImportAndroidRErrorAddsImport() throws Exception {
		TestResources.writeScenario("preferimport", "android_r_imported_elsewhere", tempDir);
		final var file = tempDir.resolve("src/main/java/com/example/Foo.java").toFile();
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(1, CheckstyleFixAction.doExecute(config, false, List.of(file))[1]);
		final var content = Files.readString(file.toPath());
		assertEquals(
				String.join("\n", "package com.example;", "", "import android.R;", "", "class Foo {", "\tR r;", "}"),
				content
		);
		verifyFixedOutputClean(file, content, MIN_SDK, true);
	}

	/** The fold lands on a line the initializer's removal already rewrote, in the same pass. */
	@Test
	public void testPreferImportFoldAfterExplicitInitOnLastLine() throws Exception {
		assertPipelineFix("prefer_import_split_name_explicit_init_on_last_line", 2, false);
	}

	/**
	 * The name binds through an import sharing its line with another, which the fixer reads from the
	 * parse tree, so the strip lands in the same pass that splits the imports. A slice cannot hold two
	 * imports on one line.
	 */
	@Test
	public void testPreferImportLineSharingImportStripsInOnePass() throws Exception {
		assertSettles(
				"prefer_import_line_sharing_import",
				List.of(
						"package com.example;",
						"",
						"import java.util.List; import java.util.concurrent.Future;",
						"",
						"class T {",
						"\tjava.util.concurrent.Future<List<String>> future;",
						"}"
				),
				List.of(
						"package com.example;",
						"",
						"import java.util.List;",
						"import java.util.concurrent.Future;",
						"",
						"class T {",
						"\tFuture<List<String>> future;",
						"}"
				),
				2
		);
	}

	@Test
	public void testPreferImportMultiCatchShortensEveryAlternative() throws Exception {
		assertFullFix(
				"add_import_multi_catch",
				FixerTestUtil.strippedSlice("preferimport", "add_import_multi_catch"),
				List.of(
						"import java.io.UncheckedIOException;",
						"import java.util.ConcurrentModificationException;",
						"",
						"class InputPreferImportAddImportMultiCatchSliceViolation {",
						"\tvoid read(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (UncheckedIOException | ConcurrentModificationException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"}"
				),
				2,
				true,
				MIN_SDK
		);
	}

	@Test
	public void testPreferImportParameterisedOwnerUnimportedAddsImport() throws Exception {
		assertFullFix(
				"parameterised_owner_classpath_fqn_adds_import",
				FixerTestUtil.strippedSlice("preferimport", "parameterised_owner_classpath_fqn_adds_import"),
				List.of(
						"import com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter;",
						"",
						"class InputPreferImportParameterisedOwnerClasspathFqnAddsImportSliceViolation {",
						"\tClasspathGenericOuter<String>.Inner qualified;",
						"}"
				),
				1,
				true,
				MIN_SDK
		);
	}

	/** Reported on the deeper-tabbed continuation line, so the event's tab-expanded column has to be converted. */
	@Test
	public void testPreferImportSplitAnnotatedLastSegmentTwoAdds() throws Exception {
		final var caseName = "annotated_last_segment_qualified_unreadable_annotation_strips";
		assertFullFix(
				caseName,
				FixerTestUtil.strippedSlice("preferimport", caseName),
				List.of(
						"import com.bar.Ann;",
						"import com.foo.Outer;",
						"class InputPreferImportAnnotatedLastSegmentQualifiedUnreadableAnnotationStripsSliceViolation {",
						"\t@Ann",
						"\tOuter field;",
						"}"
				),
				2,
				true,
				MIN_SDK
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {"\n", "\r\n", "\r"})
	public void testPreferImportSplitNameKeepsLineEnding(@Nonnull String separator) throws Exception {
		final var caseName = "line_break_after_dot_nested_import_strips";
		final var file = tempDir.resolve("LineEnding.java").toFile();
		Files.writeString(file.toPath(), String.join(separator, FixerTestUtil.strippedSlice("preferimport", caseName)));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(1, CheckstyleFixAction.doExecute(config, false, List.of(file))[1]);
		final var content = Files.readString(file.toPath());
		assertEquals(
				String.join(separator, TestResources.loadCaseSlice("preferimport", caseName).fixedLines()), content
		);
		verifyFixedOutputClean(file, content, MIN_SDK, true);
	}

	@Test
	public void testPreferImportSplitNameTabIndentedContinuationLine() throws Exception {
		assertSliceFix("preferimport", "line_break_reported_on_continuation_strips", 1, false, MIN_SDK);
	}

	/** The shared inserter compares whole import lines, so the nested type's import sorts above its owner's ({@code .} before {@code ;}). */
	@Test
	public void testPreferImportTrailingDotWrapOuterOnlyImportAddsNestedImport() throws Exception {
		assertFullFix(
				"trailing_dot_wrap_outer_only_import_adds_import",
				FixerTestUtil.strippedSlice("preferimport", "trailing_dot_wrap_outer_only_import_adds_import"),
				List.of(
						"import java.util.Map.Entry;",
						"import java.util.Map;",
						"class InputPreferImportTrailingDotWrapImportedNestedSliceViolation {",
						"\tEntry<String, String> entry;",
						"\tMap<String, String> map;",
						"}"
				),
				1,
				true,
				MIN_SDK
		);
	}

	@Test
	public void testPreferImportTwoSplitNamesOnePass() throws Exception {
		assertSliceFix("preferimport", "line_break_two_names_bottom_in_place_first_strips", 2, false, MIN_SDK);
	}

	@Test
	public void testPreferImportWrappedMultiCatchTabIndented() throws Exception {
		assertSettles(
				"prefer_import_wrapped_multi_catch",
				List.of(
						"class T {",
						"\tvoid perLine(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (java.io.UncheckedIOException",
						"\t\t\t\t| java.time.DateTimeException",
						"\t\t\t\t| java.util.NoSuchElementException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"",
						"\tvoid split(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (java.io.",
						"\t\t\t\tUncheckedIOException | java.util.",
						"\t\t\t\tNoSuchElementException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"}"
				),
				List.of(
						"import java.io.UncheckedIOException;",
						"import java.time.DateTimeException;",
						"import java.util.NoSuchElementException;",
						"",
						"class T {",
						"\tvoid perLine(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (UncheckedIOException",
						"\t\t\t\t| DateTimeException",
						"\t\t\t\t| NoSuchElementException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"",
						"\tvoid split(Runnable task) {",
						"\t\ttry {",
						"\t\t\ttask.run();",
						"\t\t}",
						"\t\tcatch (UncheckedIOException | NoSuchElementException e) {",
						"\t\t\tthrow new IllegalStateException(e);",
						"\t\t}",
						"\t}",
						"}"
				),
				2
		);
	}

	@Test
	public void testPreferSpecificApiImportLineWithTrailingWhitespaceStillDetected() throws Exception {
		assertFullFix(
				"import_line_with_trailing_whitespace_still_detected",
				List.of(
						"import java.util.Arrays; ",
						"import java.util.List;",
						"class T {",
						"\tboolean run(List<String> other) {",
						"\t\treturn Arrays.asList(\"a\", \"b\").equals(other);",
						"\t}",
						"}"
				),
				List.of(
						"import java.util.Arrays;",
						"import java.util.List;",
						"class T {",
						"\tboolean run(List<String> other) {",
						"\t\treturn List.of(\"a\", \"b\").equals(other);",
						"\t}",
						"}"
				),
				2,
				true,
				MIN_SDK
		);
	}

	@Test
	public void testPreferSpecificApiZeroFixesNoTrigger() throws Exception {
		final var file = tempDir.resolve("ZeroFixes.java").toFile();
		Files.writeString(file.toPath(), pipelineSource("no_violations"));

		final var violations = runChecks(file);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertFalse(result.needsAnotherPass());
		verifyFixedOutputClean(file, String.join("\n", lines), MIN_SDK, false);
	}

	/**
	 * In the default package a {@code java.nio.charset.*} import is the only source of
	 * {@code StandardCharsets}, so no import is added. Every slice is synthesized into a package,
	 * where the same import warns instead, since a sibling type could take the name.
	 */
	@Test
	public void testPreferStandardCharsetsForNameWildcardImportInDefaultPackageFixed() throws Exception {
		assertFullFix(
				"for_name_wildcard_import_in_default_package",
				List.of(
						"import java.nio.charset.*;",
						"",
						"class T {",
						"\tCharset run() {",
						"\t\treturn Charset.forName(\"UTF-8\");",
						"\t}",
						"}"
				),
				List.of(
						"import java.nio.charset.*;",
						"",
						"class T {",
						"\tCharset run() {",
						"\t\treturn StandardCharsets.UTF_8;",
						"\t}",
						"}"
				),
				1,
				false,
				MIN_SDK
		);
	}

	@Test
	public void testPreferVarDropsObjectTypeArgumentsTheConstructorArgumentsCannotInfer() throws Exception {
		assertSliceFix(
				"prefervar",
				"declared_object_type_args_drop_for_a_constructor_without_type_variables_exact",
				4,
				false,
				MIN_SDK
		);
	}

	@Test
	public void testPreferVarPrimitiveMethodReturn() throws Exception {
		assertSliceFix("prefervar", "primitive_local_method_int_into_int_converts", 1, false, MIN_SDK);
	}

	@Test
	public void testRedundantAnnotationSyntaxKeepsALineCommentAfterValueEq() throws Exception {
		assertSliceFix(
				"redundantannotationsyntax",
				"multi_line_explicit_value_line_comment_after_eq_on_open_line",
				1,
				false,
				MIN_SDK
		);
	}

	@Test
	public void testRedundantImportContiguousSuppressesDuplicate() throws Exception {
		final var output = assertPipelineFix("redundant_import_contiguous_suppresses_duplicate", 1, true);
		assertFalse(output.result().skippedReasons().isEmpty());
		assertTrue(
				output.result().skippedReasons().values().stream()
						.anyMatch(reasons -> reasons.contains(SkipMessages.FIX_SUPPRESSED))
		);
	}

	@Test
	public void testTrailingNewlineDryRunHintCountsSingleNewline() throws Exception {
		final var input =
				String.join("\n", FixerTestUtil.strippedSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE));
		final var file = tempDir.resolve("TrailingNewlineDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(1, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(
				file,
				String.join(
						"\n", TestResources.loadCaseSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE).fixedLines()
				),
				MIN_SDK,
				false
		);
	}

	@Test
	public void testTrailingNewlinePlusWhitespaceDryRunCountsBoth() throws Exception {
		final var input =
				String.join("\n", FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE))
						+ "\n";
		final var file = tempDir.resolve("TrailingNewlinePlusWsDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(
				file,
				String.join(
						"\n",
						TestResources.loadCaseSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE).fixedLines()
				),
				MIN_SDK,
				false
		);
	}

	@Test
	public void testTrailingNewlineSingleWrittenByDoExecute() throws Exception {
		final var file = tempDir.resolve("TrailingNewlineDoExecute.java").toFile();
		Files.writeString(
				file.toPath(),
				String.join("\n", FixerTestUtil.strippedSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE))
		);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		final var written = Files.readString(file.toPath());
		assertEquals(
				String.join(
						"\n", TestResources.loadCaseSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE).fixedLines()
				),
				written
		);
		assertFalse(written.endsWith("\n"));
		assertEquals(1, result[1]);
		verifyFixedOutputClean(file, written, MIN_SDK, false);
	}

	@Test
	public void testVerifyCleanHandlesMultiPassStabilization() throws Exception {
		final var content = pipelineSource("verify_clean_handles_multi_pass_stabilization");
		final var file = tempDir.resolve("VerMulti.java").toFile();
		Files.writeString(file.toPath(), content);
		final var violations = runChecks(file);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		verifyFixedOutputClean(file, String.join("\n", lines), MIN_SDK, result.needsAnotherPass());
	}

	private void verifyFixedOutputClean(
			@Nonnull File file, @Nonnull String content, @Nonnull String minSdk, boolean needsAnotherPass
	) throws Exception {
		++verifyCleanCallCount;
		Files.writeString(file.toPath(), content);
		if (needsAnotherPass) {
			final var violations = runChecks(file, minSdk);
			final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
			final var secondPassResult = CheckstyleFixAction.applyFixes(
					lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
			);
			assertFalse(secondPassResult.needsAnotherPass(), "Second pass should not require a third pass");
			Files.writeString(file.toPath(), String.join("\n", lines));
		}
		final var finalViolations = runChecks(file, minSdk);
		final var finalLines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var finalResult = CheckstyleFixAction.applyFixes(
				finalLines, finalViolations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, finalResult.fixCount(), "Fixed output still has fixable violations");
	}
}