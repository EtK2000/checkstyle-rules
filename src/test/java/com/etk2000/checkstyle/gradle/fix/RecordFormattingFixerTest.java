package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseFixMultiViolation;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.RecordFormattingCheck;

import java.util.List;

import org.junit.jupiter.api.Test;

public class RecordFormattingFixerTest {
	private static final String TOPIC = "recordformatting";

	private final CheckstyleFixer fixer = new RecordFormattingFixer();

	/** Not a slice: the `{` violation survives, so the buffer never reaches a fixed point. */
	@Test
	public void testFixBraceOpenAfterLineCommentAndEmptySplitCollapsesOnly() {
		assertEquals(
				new FixResult(1, 2, List.of("\t{}")),
				fixer.fix(List.of("\trecord R(int a) // note", "\t{", "\t}"), 2, 1)
		);
	}

	/** {@link #testFixBraceOpenAfterLineCommentAndEmptySplitCollapsesOnly} for a body the `}` event splits. */
	@Test
	public void testFixBraceOpenAfterLineCommentAndNonEmptySameLineSplitsOnly() {
		assertEquals(
				new FixResult(1, 1, List.of("\t{", "\t\tvoid m() {}", "\t}")),
				fixer.fix(List.of("\trecord R(int a) // note", "\t{ void m() {} }"), 1, 15)
		);
	}

	@Test
	public void testFixCloseBraceNoOpenBraceAboveSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("\t}"), 0, 1));
	}

	@Test
	public void testFixCloseBraceOnlyBlankLinesAboveSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("", "\t}"), 1, 1));
	}

	/**
	 * Char index 29 is the end of the fragment line's 29 chars (27 code points), which names no
	 * char to fix, while 28, the line's last char, is its closing brace.
	 */
	@Test
	public void testFixColumnPastCodePointCountSkips() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_column_past_code_point_count_returns_null", SkipMessages.FIX_POSITION_BOUNDS);
	}

	@Test
	public void testFixComponentBitshiftInAnnotation() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_bitshift_in_annotation");
	}

	@Test
	public void testFixComponentBlockCommentWithCommaInAnnotation() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_block_comment_with_comma_in_annotation");
	}

	@Test
	public void testFixComponentCanonicalSingleLineIsIdentity() {
		final var lines = List.of("\trecord R(int a, int b) {}");
		assertEquals(new FixResult(0, 0, lines), fixer.fix(lines, 0, 10));
	}

	@Test
	public void testFixComponentCanonicalStyleBFitsCollapses() {
		final var lines = List.of("\trecord R(", "\t\t\tint a,", "\t\t\tint b", "\t) {}");
		assertEquals(new FixResult(0, 3, List.of("\trecord R(int a, int b) {}")), fixer.fix(lines, 1, 3));
	}

	@Test
	public void testFixComponentCanonicalStyleBOverMaxIsIdentity() {
		final var lines = List.of(
				"\trecord R(",
				"\t\t\tint " + "a".repeat(60) + ",",
				"\t\t\tint " + "b".repeat(60),
				"\t) {}"
		);
		assertEquals(new FixResult(0, 3, lines), fixer.fix(lines, 1, 3));
	}

	@Test
	public void testFixComponentCollapseMixedToSingleLine() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_collapse_mixed_to_single_line");
	}

	@Test
	public void testFixComponentCommaInAnnotationParens() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_comma_in_annotation_parens");
	}

	@Test
	public void testFixComponentEmptyLeadingComponentSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_empty_leading_component_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentEmptyMiddleComponentSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_empty_middle_component_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentExpandWideLineToStyleB() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_expand_wide_line_to_style_b");
	}

	@Test
	public void testFixComponentGreaterEqualInAnnotation() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_greater_equal_in_annotation");
	}

	@Test
	public void testFixComponentGreaterThanInAnnotationInsideGenerics() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_greater_than_in_annotation_inside_generics");
	}

	@Test
	public void testFixComponentLessThanInAnnotation() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_less_than_in_annotation");
	}

	@Test
	public void testFixComponentLineCommentOnRparenLineSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_line_comment_on_rparen_line_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentNestedGenerics() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_nested_generics");
	}

	@Test
	public void testFixComponentNonComponentColumnSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("\trecord R(int a, int b) {}"), 0, 1));
	}

	@Test
	public void testFixComponentRecordKeywordAfterSupplementaryIdentCharSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_record_keyword_after_supplementary_ident_char_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentRightShiftInAnnotation() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_right_shift_in_annotation");
	}

	@Test
	public void testFixComponentTrailingCommaSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_trailing_comma_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentUnbalancedAngleBracketsSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_unbalanced_angle_brackets_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentUnterminatedBlockCommentInHeaderSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_unterminated_block_comment_in_header_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentUnterminatedStringHidingRecordKeywordSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_unterminated_string_hiding_record_keyword", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentUnterminatedStringInHeaderSkipsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_component_unterminated_string_in_header_returns_null", SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE);
	}

	@Test
	public void testFixComponentWithAnnotationComparisonInGenericBound() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_annotation_comparison_in_generic_bound");
	}

	@Test
	public void testFixComponentWithAnnotationGreaterThanInGenericBound() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_annotation_greater_than_in_generic_bound");
	}

	@Test
	public void testFixComponentWithBlockCommentInHeader() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_block_comment_in_header");
	}

	@Test
	public void testFixComponentWithBoundedGeneric() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_bounded_generic");
	}

	@Test
	public void testFixComponentWithGenericTypeArg() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_generic_type_arg");
	}

	@Test
	public void testFixComponentWithStringContainingRecordOnPriorLine() throws Exception {
		assertCaseFixMultiViolation(RecordFormattingCheck.class, fixer, TOPIC, "fix_component_with_string_containing_record_on_prior_line");
	}

	@Test
	public void testFixEmptyBodyCloseBlankLineBetweenBracesCollapses() {
		assertEquals(
				new FixResult(0, 2, List.of("\trecord R(int a) {}")),
				fixer.fix(List.of("\trecord R(int a) {", "", "\t}"), 2, 1)
		);
	}

	@Test
	public void testFixEmptyBodyCloseOnLineAfterUnterminatedString() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_empty_body_close_on_line_after_unterminated_string", "cannot collapse the empty record body: content around its braces would be lost");
	}

	@Test
	public void testFixEmptyBodyCloseOpenBraceLineHasContentSkips() {
		assertEquals(
				new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_EMPTY_BODY_CONTENT),
				fixer.fix(List.of("\trecord R(int a) { int x;", "\t}"), 1, 1)
		);
	}

	@Test
	public void testFixOpenBraceAfterUnterminatedBlockComment() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_open_brace_after_unterminated_block_comment", "cannot move the opening brace: its anchor line ends in a comment or an unterminated literal");
	}

	@Test
	public void testFixOpenBraceAfterUnterminatedCharLiteral() throws Exception {
		assertSkipResult(fixer, TOPIC, "fix_open_brace_after_unterminated_char_literal", "cannot move the opening brace: its anchor line ends in a comment or an unterminated literal");
	}

	@Test
	public void testFixOpenBraceNoAnchorAboveSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("\t{}"), 0, 1));
	}

	@Test
	public void testFixOpenBraceOnlyBlankLinesAboveSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("", "\t{}"), 1, 1));
	}

	@Test
	public void testFixSplitBodyOutsideRecordSkipsAsStale() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_STALE), fixer.fix(List.of("class T {", "\tvoid m() { int x; }", "}"), 1, 19));
	}

	@Test
	public void testFixSplitBodyUnparseableSkips() {
		assertEquals(new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE), fixer.fix(List.of("\t{ x }"), 0, 5));
	}
}