package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.INTEGRATION_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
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

	private int verifyCleanCallCount;

	@TempDir
	Path tempDir;

	@Nonnull
	private FixOutput assertFullFix(@Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass) throws Exception {
		return assertFullFix(caseName, expectedFixCount, expectedNeedsAnotherPass, MIN_SDK);
	}

	@Nonnull
	private FixOutput assertFullFix(@Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass, @Nonnull String minSdk) throws Exception {
		return assertFullFixTopic(INTEGRATION_TOPIC, caseName, expectedFixCount, expectedNeedsAnotherPass, minSdk);
	}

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

	@Nonnull
	private FixOutput assertFullFixTopic(@Nonnull String topic, @Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass, @Nonnull String minSdk) throws Exception {
		final var fx = TestResources.loadCase(topic, caseName);
		return assertFullFix(caseName, fx.inputLines(), fx.fixedLines(), expectedFixCount, expectedNeedsAnotherPass, minSdk);
	}

	private void assertMinSdkGate(@Nonnull String caseName, @Nonnull String belowSdk, @Nonnull String atSdk) throws Exception {
		final var fx = TestResources.loadCase(INTEGRATION_TOPIC, caseName);
		final var input = String.join("\n", fx.inputLines());
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), input);
		assertEquals(input, runFixAndGetResult(file, belowSdk).content());
		assertEquals(String.join("\n", fx.fixedLines()), runFixAndGetResult(file, atSdk).content());
	}

	@Nonnull
	private FixOutput assertPipelineFix(@Nonnull String caseName, int expectedFixCount, boolean expectedNeedsAnotherPass) throws Exception {
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		return assertFullFix(caseName, slice.inputLines(), slice.fixedLines(), expectedFixCount, expectedNeedsAnotherPass, MIN_SDK);
	}

	@Test
	public void doExecuteNormalModeAnotherPassFlag() throws Exception {
		final var file = tempDir.resolve("AnotherPass.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "do_execute_charset_for_name").inputLines()));

		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		assertEquals(1, result[0]);
		assertEquals(1, result[1]);
		verifyFixedOutputClean(file, Files.readString(file.toPath()), MIN_SDK, true);
	}

	@Test
	public void doExecuteNormalModePrintsSummary() throws Exception {
		final var file = tempDir.resolve("NormalSummary.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "array_trailing_comma").inputLines()));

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
		Files.writeString(file.toPath(), String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "array_trailing_comma").inputLines()));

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
		final var content = String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "e2e_dry_vs_normal_run_fixable_count").inputLines());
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
	 * ControlFlowBraces reports the {@code if} and the {@code else} of an {@code if}-{@code else}
	 * written after {@code do} on its line, where no do-while starts, and refuses both. The
	 * do-while's own event is put off behind them, and reshapes the statement on the next pass.
	 */
	@Test
	public void testControlFlowBracesIfElseOnADoLineSkips() throws Exception {
		final var fx = TestResources.loadCaseSlice("redundantequalitybranch", "if_after_do");
		final var file = tempDir.resolve("IfElseOnADoLine.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var output = runFixAndGetResult(file, MIN_SDK);
		assertEquals(
				List.of(SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE, SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE, SkipMessages.FIX_SUPPRESSED),
				output.result().skippedReasons().get("ControlFlowBracesCheck")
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
			"explicit_initialization_stale_event_inside_field_consolidation_span, 3",
			"field_consolidation_explicit_init_session, 4",
			"field_consolidation_explicit_init_shrunk_line, 3",
			"field_consolidation_explicit_init_shrunk_line_three_fields, 4",
			"field_consolidation_explicit_init_stale_same_line, 4",
			"field_consolidation_explicit_init_shortens_long_initializer, 3",
			"field_consolidation_explicit_init_stale_same_line_wrapped, 2",
			"field_consolidation_interleaved_three_keys_fold, 2",
			"field_consolidation_prefer_import_shortens_long_initializer, 3",
			"field_consolidation_suppressed_field_sorting_source_order, 2",
			"field_consolidation_suppressed_outer_nested_sorted, 3",
			"field_consolidation_wrapping_four_long_fields, 2",
			"field_sorting_move_exposes_field_consolidation_pair, 4",
			"no_unnecessary_this_six_reads_on_one_line, 2",
			"prefer_import_inside_field_consolidation_span_keeps_import, 3",
			"record_formatting_component_and_non_empty_body_on_rparen_line, 2",
			"record_formatting_open_brace_comment_on_brace_line, 2",
			"record_formatting_open_brace_comment_own_line, 2",
			"record_formatting_open_brace_next_line_and_empty_split, 2",
			"record_formatting_open_brace_next_line_and_non_empty_same_line, 2",
			"unused_import_held_back_by_deferral_deleted_next_pass, 3"
	})
	@ParameterizedTest
	void testFixUntilSettled(@Nonnull String caseName, int expectedPasses) throws Exception {
		final var fx = TestResources.loadCase(INTEGRATION_TOPIC, caseName);
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(expectedPasses, CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", fx.fixedLines()), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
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
		final var fx = TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName);
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		assertEquals(expectedPasses, CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS));
		final var content = Files.readString(file.toPath());
		assertEquals(String.join("\n", fx.fixedLines()), content);
		verifyFixedOutputClean(file, content, MIN_SDK, false);
	}

	@Test
	public void testJitInefficiencyToArraySized() throws Exception {
		assertFullFix("jit_inefficiency_to_array_sized", 1, false, "29");
	}

	@Test
	public void testMinSdkGatesCharsetForName() throws Exception {
		assertMinSdkGate("prefer_standard_charsets_for_name", "18", "19");
	}

	@Test
	public void testMinSdkGatesCharsetScanner() throws Exception {
		assertMinSdkGate("prefer_standard_charsets_scanner", "33", "34");
	}

	@Test
	public void testMinSdkGatesCharsetStoreToXml() throws Exception {
		assertMinSdkGate("prefer_standard_charsets_store_to_xml", "34", "35");
	}

	@Test
	public void testMinSdkGatesCharsetUrlEncoder() throws Exception {
		assertMinSdkGate("prefer_standard_charsets_url_encoder", "32", "33");
	}

	@Test
	public void testMinSdkGatesCollectionsSort() throws Exception {
		assertMinSdkGate("prefer_specific_api_collections_sort_retains_collections_with_surviving_call", "23", "24");
	}

	@Test
	public void testMinSdkGatesStringFormat() throws Exception {
		assertMinSdkGate("prefer_specific_api_string_format", "33", "34");
	}

	@Test
	public void testMinSdkGatesToArray() throws Exception {
		assertMinSdkGate("prefer_specific_api_to_array_new_zero", "32", "33");
	}

	@Test
	public void testMixedFixAndSkipFromSameCheck() throws Exception {
		final var output = assertFullFix("mixed_fix_and_skip_from_same_check", 2, true);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), output.result().skippedReasons().get("FieldSortingCheck"));
	}

	/**
	 * The closing event re-lays-out the whole call, so the opening event sits on a line that fix changed and
	 * is held back to the next pass, which finds the call clean.
	 */
	@Test
	public void testMultilineOpenCloseGeneral() throws Exception {
		final var output = assertFullFix("multiline_open_close_general", 1, true);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), output.result().skippedReasons().get("MultilineCallFormattingCheck"));
	}

	@Test
	public void testMultipleChecksSkipReasons() throws Exception {
		final var output = assertFullFix("multiple_checks_skip_reasons", 1, false);
		assertTrue(output.result().skippedReasons().containsKey("ControlFlowBracesCheck"));
		assertEquals(
				SkipMessages.CONTROL_FLOW_SKIP_MULTILINE_HEADER,
				output.result().skippedReasons().get("ControlFlowBracesCheck").getFirst()
		);
	}

	@Test
	public void testNoUnnecessaryThisCommentAroundDot() throws Exception {
		final var output = assertFullFix("no_unnecessary_this_comment_around_dot", 2, false);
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
		final var output = assertFullFix("no_unnecessary_this_dot_on_next_line", 1, false);
		assertTrue(output.result().skippedReasons().getOrDefault("NoUnnecessaryThisCheck", List.of()).isEmpty());
	}

	@Test
	public void testPreferExactAssertionNegationChainParity() throws Exception {
		final var output = assertFullFix("prefer_exact_assertion_negation_chain_parity", 6, false);
		assertTrue(output.result().skippedReasons().isEmpty());
	}

	@Test
	public void testPreferExactAssertionQualifiedJunit4NegationFallback() throws Exception {
		final var output = assertFullFix("prefer_exact_assertion_qualified_junit4_negation_fallback", 1, false);
		assertTrue(output.result().skippedReasons().isEmpty());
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
		Files.writeString(file.toPath(), String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "prefer_specific_api_zero_fixes_no_trigger").inputLines()));

		final var violations = runChecks(file);
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		assertEquals(0, result.fixCount());
		assertFalse(result.needsAnotherPass());
		verifyFixedOutputClean(file, String.join("\n", lines), MIN_SDK, false);
	}

	@Test
	public void testRedundantImportContiguousSuppressesDuplicate() throws Exception {
		final var output = assertFullFix("redundant_import_contiguous_suppresses_duplicate", 1, true);
		assertFalse(output.result().skippedReasons().isEmpty());
		assertTrue(
				output.result().skippedReasons().values().stream()
						.anyMatch(reasons -> reasons.contains(SkipMessages.FIX_SUPPRESSED))
		);
	}

	@Test
	public void testTrailingNewlineDryRunHintCountsSingleNewline() throws Exception {
		final var fx = TestResources.loadCase(INTEGRATION_TOPIC, "trailing_newline_single");
		final var input = String.join("\n", fx.inputLines());
		final var file = tempDir.resolve("TrailingNewlineDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(1, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(file, String.join("\n", fx.fixedLines()), MIN_SDK, false);
	}

	@Test
	public void testTrailingNewlinePlusWhitespaceDryRunCountsBoth() throws Exception {
		final var fx = TestResources.loadCase(INTEGRATION_TOPIC, "trailing_newline_plus_whitespace");
		final var input = String.join("\n", fx.inputLines());
		final var file = tempDir.resolve("TrailingNewlinePlusWsDryRun.java").toFile();
		Files.writeString(file.toPath(), input);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));
		assertEquals(2, result[1]);
		assertEquals(input, Files.readString(file.toPath()));
		verifyFixedOutputClean(file, String.join("\n", fx.fixedLines()), MIN_SDK, false);
	}

	@Test
	public void testTrailingNewlineSingleWrittenByDoExecute() throws Exception {
		final var fx = TestResources.loadCase(INTEGRATION_TOPIC, "trailing_newline_single");
		final var file = tempDir.resolve("TrailingNewlineDoExecute.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", fx.inputLines()));
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		final var written = Files.readString(file.toPath());
		assertEquals(String.join("\n", fx.fixedLines()), written);
		assertFalse(written.endsWith("\n"));
		assertEquals(1, result[1]);
		verifyFixedOutputClean(file, written, MIN_SDK, false);
	}

	@Test
	public void testVerifyCleanHandlesMultiPassStabilization() throws Exception {
		final var content = String.join("\n", TestResources.loadCase(INTEGRATION_TOPIC, "verify_clean_handles_multi_pass_stabilization").inputLines());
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