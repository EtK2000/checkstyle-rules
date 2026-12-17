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
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

@Isolated
public class CheckstyleFixIntegrationTest {
	record FixOutput(@Nonnull String content, @Nonnull ApplyFixesResult result) {}

	record MultiPassOutput(@Nonnull String content, boolean pass1NeedsAnotherPass, int pass2FixCount) {}

	private static final String TRAILING_NEWLINE_SINGLE = "delete_single_trailing_empty_line";
	private static final String TRAILING_NEWLINE_TOPIC = "trailingnewline";

	private int verifyCleanCallCount;

	@Nonnull
	@TempDir
	Path tempDir;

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

	private void assertMinSdkGate(@Nonnull String topic, @Nonnull String caseName, @Nonnull String belowSdk, @Nonnull String atSdk) throws Exception {
		assertMinSdkGate(caseName, FixerTestUtil.strippedSlice(topic, caseName), TestResources.loadCaseSlice(topic, caseName).fixedLines(), belowSdk, atSdk);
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
	private FixOutput assertPipelineFix(@Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		return assertFullFix(caseName, slice.inputLines(), slice.fixedLines(), expectedFixCount, expectedNeedsAnotherPass, MIN_SDK);
	}

	private void assertSettles(@Nonnull String caseName, @Nonnull List<String> inputLines, @Nonnull List<String> fixedLines, int expectedPasses) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", inputLines));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(expectedPasses, CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", fixedLines), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@Nonnull
	private FixOutput assertSliceFix(@Nonnull String topic, @Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass, @Nonnull String minSdk) throws Exception {
		final var fixedLines = TestResources.loadCaseSlice(topic, caseName).fixedLines();
		return assertFullFix(caseName, FixerTestUtil.strippedSlice(topic, caseName), fixedLines, expectedFixCount, expectedNeedsAnotherPass, minSdk);
	}

	@Test
	public void doExecuteNormalModeAnotherPassFlag() throws Exception {
		final var file = tempDir.resolve("AnotherPass.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", FixerTestUtil.strippedSlice("preferstandardcharsets", "for_name_utf_8")));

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
		return FullPipelineRunner.runChecks(file, minSdk);
	}

	@Nonnull
	private FixOutput runFixAndGetResult(@Nonnull File file, @Nonnull String minSdk) throws Exception {
		final var violations = runChecks(file, minSdk);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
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
		final var fx = TestResources.loadCaseSlice(PIPELINE_TOPIC, "explicit_initialization_stale_event_inside_field_sorting_span");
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
				List.of("cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line"),
				output.result().skippedReasons().get("FieldConsolidationCheck")
		);
		verifyFixedOutputClean(file, output.content(), MIN_SDK, false);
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
			"nounnecessarythis, remove_this_six_reads_on_one_line, 2",
			"recordformatting, fix_brace_open_next_line_and_empty_split, 2",
			"recordformatting, fix_brace_open_next_line_and_non_empty_same_line, 2",
			"recordformatting, fix_component_and_non_empty_body_on_rparen_line, 2",
			"recordformatting, fix_open_brace_comment_on_brace_line, 2",
			"recordformatting, fix_open_brace_comment_own_line, 2"
	})
	@ParameterizedTest
	void testFixUntilSettledTopic(@Nonnull String topic, @Nonnull String caseName, int expectedPasses) throws Exception {
		assertSettles(caseName, FixerTestUtil.strippedSlice(topic, caseName), TestResources.loadCaseSlice(topic, caseName).fixedLines(), expectedPasses);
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

	@Test
	public void testJitInefficiencyToArraySized() throws Exception {
		assertSliceFix("jitinefficiency", "allocation_to_array_sized_size_expr", 1, false, "29");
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

	/**
	 * The closing event re-lays-out the whole call, so the opening event sits on a line that fix changed and
	 * is held back to the next pass, which finds the call clean.
	 */
	@Test
	public void testMultilineOpenCloseGeneral() throws Exception {
		final var output = assertSliceFix("multilinecallformatting", "open_close_two_args_collapse", 1, true, MIN_SDK);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), output.result().skippedReasons().get("MultilineCallFormattingCheck"));
	}

	@Test
	public void testMultipleChecksSkipReasons() throws Exception {
		final var output = assertPipelineFix("multiple_checks_skip_reasons", 1, false);
		assertTrue(output.result().skippedReasons().containsKey("ControlFlowBracesCheck"));
		assertEquals(
				SkipMessages.CONTROL_FLOW_SKIP_MULTILINE_HEADER,
				output.result().skippedReasons().get("ControlFlowBracesCheck").getFirst()
		);
	}

	@Test
	public void testNoUnnecessaryThisCommentAroundDot() throws Exception {
		final var output = assertSliceFix("nounnecessarythis", "remove_this_comment_before_and_after_dot_one_pass", 2, false, MIN_SDK);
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
		final var output = assertSliceFix("preferexactassertion", "qualified_assert_negated_instance_of_falls_back_to_negation", 1, false, MIN_SDK);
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
		assertEquals(String.join("\n", "package com.example;", "", "import android.R;", "", "class Foo {", "\tR r;", "}"), content);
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
		assertEquals(String.join(separator, TestResources.loadCaseSlice("preferimport", caseName).fixedLines()), content);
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
	public void testPreferSpecificApiImportLineWithTrailingWhitespaceStillDetected() throws Exception {
		assertFullFix(
				"import_line_with_trailing_whitespace_still_detected",
				List.of(
						"import java.util.Arrays; ",
						"import java.util.List;",
						"class T {",
						"\tList<String> run() {",
						"\t\treturn Arrays.asList(\"a\", \"b\");",
						"\t}",
						"}"
				),
				List.of(
						"import java.util.Arrays;",
						"import java.util.List;",
						"class T {",
						"\tList<String> run() {",
						"\t\treturn List.of(\"a\", \"b\");",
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
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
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
		final var input = String.join("\n", FixerTestUtil.strippedSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE));
		final var file = tempDir.resolve("TrailingNewlineDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(1, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(file, String.join("\n", TestResources.loadCaseSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE).fixedLines()), MIN_SDK, false);
	}

	@Test
	public void testTrailingNewlinePlusWhitespaceDryRunCountsBoth() throws Exception {
		final var input = String.join("\n", FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE)) + "\n";
		final var file = tempDir.resolve("TrailingNewlinePlusWsDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(file, String.join("\n", TestResources.loadCaseSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE).fixedLines()), MIN_SDK, false);
	}

	@Test
	public void testTrailingNewlineSingleWrittenByDoExecute() throws Exception {
		final var file = tempDir.resolve("TrailingNewlineDoExecute.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", FixerTestUtil.strippedSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE)));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		final var written = Files.readString(file.toPath());
		assertEquals(String.join("\n", TestResources.loadCaseSlice(TRAILING_NEWLINE_TOPIC, TRAILING_NEWLINE_SINGLE).fixedLines()), written);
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
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		verifyFixedOutputClean(file, String.join("\n", lines), MIN_SDK, result.needsAnotherPass());
	}

	private void verifyFixedOutputClean(@Nonnull File file, @Nonnull String content, @Nonnull String minSdk, boolean needsAnotherPass) throws Exception {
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