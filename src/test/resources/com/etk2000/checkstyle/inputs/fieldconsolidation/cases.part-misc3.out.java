package com.etk2000.checkstyle.inputs.fieldconsolidation;

class L<T> {
	class Inner<U> {
		class Leaf {
		}
	}
}

// === case: pin_runs_runs_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsRunsMergesInSourceOrder {
	private int zeta = Integer.parseInt("1"), alpha = Integer.parseInt("2");
}
// === end ===

// === case: pin_runs_three_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsThreeMergesInSourceOrder {
	private int zeta = Integer.parseInt("1"), mid = Integer.parseInt("2"), alpha = Integer.parseInt("3");
}
// === end ===

// === case: pin_sort_partial_pins_merges ===
class InputFieldConsolidationViolationPinSortPartialPinsMerges {
	private int mid, zeta = Integer.parseInt("1"), alpha = 2;
}
// === end ===

// === case: prev_c_style_comment_among_declarators_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentAmongDeclaratorsMerges {
	// legacy
	int[] alpha, beta, gamma;
}
// === end ===

// === case: prev_c_style_comment_before_semicolon_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentBeforeSemicolonMerges {
	// legacy
	int[] alpha, beta;
}
// === end ===

// === case: prev_c_style_comment_before_type_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentBeforeTypeMerges {
	/* legacy */ int[] alpha, beta;
}
// === end ===

// === case: prev_c_style_line_closes_carried_block_comment_merges ===
class InputFieldConsolidationViolationPrevCStyleLineClosesCarriedBlockCommentMerges {
	/* legacy
	 */ int[] alpha, beta;
}
// === end ===

// === case: prev_comment_holding_brackets_merges ===
class InputFieldConsolidationViolationPrevCommentHoldingBracketsMerges {
	int alpha /* [] */, beta;
}
// === end ===

// === case: prev_doc_comment_after_first_token_merges ===
class InputFieldConsolidationViolationPrevDocCommentAfterFirstTokenMerges {
	private /** d */ int alpha, beta;
}
// === end ===

// === case: prev_doc_comment_before_semicolon_merges ===
class InputFieldConsolidationViolationPrevDocCommentBeforeSemicolonMerges {
	private int alpha /** d */, beta;
}
// === end ===

// === case: prev_empty_block_comment_line_above_merges ===
class InputFieldConsolidationViolationPrevEmptyBlockCommentLineAboveMerges {
	/**/
	private int alpha, beta;
}
// === end ===

// === case: prev_empty_block_comment_merges ===
class InputFieldConsolidationViolationPrevEmptyBlockCommentMerges {
	/**/ int alpha, beta;
}
// === end ===

// === case: prev_field_type_on_earlier_line ===
class InputFieldConsolidationViolationPrevFieldTypeOnEarlierLine {
	int[]
			alpha, beta;
}
// === end ===

// === case: prev_follows_documented_field_line_merges ===
class InputFieldConsolidationViolationPrevFollowsDocumentedFieldLineMerges {
	/** A. */ private int alpha;
	private int beta, gamma;
}
// === end ===

// === case: prev_leading_block_comment_merges ===
class InputFieldConsolidationViolationPrevLeadingBlockCommentMerges {
	/* in pixels */
	private int height, width;
}
// === end ===

// === case: prev_leading_line_comment_merges ===
class InputFieldConsolidationViolationPrevLeadingLineCommentMerges {
	// in pixels
	private int height, width;
}
// === end ===

// === case: prev_line_adjacent_block_comments ===
class InputFieldConsolidationViolationPrevLineAdjacentBlockComments {
	int /* ; *//* x */ alpha, beta;
}
// === end ===

// === case: prev_line_annotation_with_semicolon_in_string ===
class InputFieldConsolidationViolationPrevLineAnnotationSemicolonInString {
	@SuppressWarnings("a;b") int alpha, beta;
}
// === end ===

// === case: prev_line_block_comment_closes_and_merges ===
class InputFieldConsolidationViolationPrevLineBlockCommentCloses {
	int /* multi
	line */ alpha, beta;
}
// === end ===

// === case: prev_line_block_comment_spanning_multiple_fields ===
class InputFieldConsolidationViolationPrevLineBlockCommentSpanning {
	// comment
	int /* comment */ alpha, beta;
}
// === end ===

// === case: prev_line_block_comment_with_semicolon ===
class InputFieldConsolidationViolationPrevLineBlockCommentWithSemicolon {
	int /* ; */ alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_escaped_backslash ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedBackslash {
	@Ann('\\') int alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_escaped_quote ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedQuote {
	@Ann('\'') int alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_semicolon ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharSemicolon {
	@Ann(';') int alpha, beta;
}
// === end ===

// === case: prev_line_trailing_comment_not_ending_with_semicolon ===
class InputFieldConsolidationViolationPrevLineTrailingCommentNoSemicolon {
	int alpha, beta; // field comment
}
// === end ===

// === case: prev_line_trailing_comment_with_semicolon ===
class InputFieldConsolidationViolationPrevLineTrailingCommentWithSemicolon {
	int alpha, beta; // see init();
}
// === end ===

// === case: prev_same_line_block_comment_merges ===
class InputFieldConsolidationViolationPrevSameLineBlockCommentMerges {
	private int height, width; /* in pixels */
}
// === end ===

// === case: prev_split_semicolon_comment_merges ===
class InputFieldConsolidationViolationPrevSplitSemicolonCommentMerges {
	// note
	String first, second;
}
// === end ===

// === case: prev_split_semicolon_comment_multi_name_merges ===
class InputFieldConsolidationViolationPrevSplitSemicolonCommentMultiNameMerges {
	// note
	int alpha, beta, gamma;
}
// === end ===

// === case: primitives_two_int ===
class InputFieldConsolidationViolationPrimitives {
	int alpha, beta;
}
// === end ===

// === case: protected_fields ===
class InputFieldConsolidationViolationProtected {
	protected int alpha, beta;
}
// === end ===

// === case: qualified_type_annotation_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class Outer {
	static class Inner {
	}
}

@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationQualifiedTypeAnnotationMatch {
	Outer.@ViolationTypeAnn Inner alpha, beta;
}
// === end ===

// === case: qualified_type_argument_annotation_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class Outer {
	static class Inner {
	}
}

@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationQualifiedTypeArgumentAnnotationMatch {
	List<Outer.@ViolationTypeAnn Inner> alpha, beta;
}
// === end ===

// === case: range_directive_formatter_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveFormatterTrailingNonRunLineSkips {
	String header; // @formatter:off
	int alpha = 7;
	long footer; // @formatter:on
	int beta = 42;
}
// === end ===

// === case: range_directive_off_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveOffTrailingNonRunLineSkips {
	String header; // CHECKSTYLE:OFF
	int alpha = 7;
	long footer; // CHECKSTYLE:ON
	int beta = 42;
}
// === end ===

// === case: range_directive_on_alone_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveOnAloneTrailingNonRunLineSkips {
	int alpha = 7;
	long footer; // CHECKSTYLE:ON
	int beta = 42;
}
// === end ===

// === case: range_directive_past_run_merges ===
class InputFieldConsolidationViolationRangeDirectivePastRunMerges {
	int alpha = 7, beta = 42;
	long footer; // CHECKSTYLE:OFF
}
// === end ===

// === case: range_directive_region_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveRegionTrailingNonRunLineSkips {
	String header; //region Tuning
	int alpha = 7;
	long footer; //endregion
	int beta = 42;
}
// === end ===

// === case: record_static_fields ===
record InputFieldConsolidationViolationRecord(int x) {
	static String first, second;
}
// === end ===

// === case: references_two_string ===
class InputFieldConsolidationViolationReferences {
	String first, second;
}
// === end ===

// === case: reformat_first_break_after_name ===
class InputFieldConsolidationViolationReformatFirstBreakAfterName {
	int alpha = 5, beta;
}
// === end ===

// === case: reformat_first_break_after_type ===
class InputFieldConsolidationViolationReformatFirstBreakAfterType {
	int
			alpha = 5, beta;
}
// === end ===

// === case: reformat_first_break_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstBreakBeforeSemicolon {
	int alpha = 5, beta;
}
// === end ===

// === case: reformat_first_break_everywhere ===
class InputFieldConsolidationViolationReformatFirstBreakEverywhere {
	int
			alpha = 5, beta;
}
// === end ===

// === case: reformat_first_break_inside_value ===
class InputFieldConsolidationViolationReformatFirstBreakInsideValue {
	int alpha = 1 + 2, beta;
}
// === end ===

// === case: reformat_first_no_space_around_equals ===
class InputFieldConsolidationViolationReformatFirstNoSpaceAroundEquals {
	int alpha=5, beta;
}
// === end ===

// === case: reformat_first_no_value_break_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstNoValueBreakBeforeSemicolon {
	int alpha, beta;
}
// === end ===

// === case: reformat_first_space_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstSpaceBeforeSemicolon {
	int alpha = 5, beta;
}
// === end ===

// === case: reformat_first_spaces_around_equals ===
class InputFieldConsolidationViolationReformatFirstSpacesAroundEquals {
	int alpha  =  5, beta;
}
// === end ===

// === case: reformat_first_tabs_around_equals ===
class InputFieldConsolidationViolationReformatFirstTabsAroundEquals {
	int alpha	=	5, beta;
}
// === end ===

// === case: reformat_later_break_after_name ===
class InputFieldConsolidationViolationReformatLaterBreakAfterName {
	int alpha, beta = 5;
}
// === end ===

// === case: reformat_later_break_after_type ===
class InputFieldConsolidationViolationReformatLaterBreakAfterType {
	int alpha, beta = 5;
}
// === end ===

// === case: reformat_later_break_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterBreakBeforeSemicolon {
	int alpha, beta = 5;
}
// === end ===

// === case: reformat_later_break_everywhere ===
class InputFieldConsolidationViolationReformatLaterBreakEverywhere {
	int alpha, beta = 5;
}
// === end ===

// === case: reformat_later_no_space_around_equals ===
class InputFieldConsolidationViolationReformatLaterNoSpaceAroundEquals {
	int alpha, beta=5;
}
// === end ===

// === case: reformat_later_no_value_break_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterNoValueBreakBeforeSemicolon {
	int alpha, beta;
}
// === end ===

// === case: reformat_later_space_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterSpaceBeforeSemicolon {
	int alpha, beta = 5;
}
// === end ===

// === case: reformat_later_tabs_around_equals ===
class InputFieldConsolidationViolationReformatLaterTabsAroundEquals {
	int alpha, beta	=	5;
}
// === end ===

// === case: reformat_multi_name_first_break_after_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstBreakAfterComma {
	int alpha = 1,
			beta = 2, gamma;
}
// === end ===

// === case: reformat_multi_name_first_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstBreakBeforeComma {
	int alpha = 1, beta = 2, gamma;
}
// === end ===

// === case: reformat_multi_name_first_later_name_split ===
class InputFieldConsolidationViolationReformatMultiNameFirstLaterNameSplit {
	int alpha, beta = 2, gamma;
}
// === end ===

// === case: reformat_multi_name_first_middle_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstMiddleBreakBeforeComma {
	int alpha, beta, delta, gamma;
}
// === end ===

// === case: reformat_multi_name_later_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameLaterBreakBeforeComma {
	int alpha, beta = 1, gamma = 2;
}
// === end ===

// === case: repeated_annotation_same_order_match ===
// imports: java.lang.annotation.Repeatable
@Repeatable(Tags.class)
@interface Tag {
	String value();
}

@interface Tags {
	Tag[] value();
}

class InputFieldConsolidationViolationRepeatedAnnotationSameOrderMatch {
	@Tag("x")
	@Tag("y")
	int alpha, beta;
}
// === end ===

// === case: repeated_annotation_with_distinct_swapped_match ===
// imports: java.lang.annotation.Repeatable
@Repeatable(Tags.class)
@interface Tag {
	String value();
}

@interface Tags {
	Tag[] value();
}

class InputFieldConsolidationViolationRepeatedAnnotationWithDistinctSwappedMatch {
	@Deprecated
	@Tag("x")
	@Tag("y")
	int alpha, beta;
}
// === end ===

// === case: same_annotation_params ===
class InputFieldConsolidationViolationSameParams {
	@SuppressWarnings("unused")
	int alpha, beta;
}
// === end ===

// === case: shorthand_vs_explicit_expr ===
class InputFieldConsolidationViolationShorthandVsExplicitExpr {
	@SuppressWarnings("unused")
	int alpha, beta;
}
// === end ===

// === case: shorthand_vs_explicit_nested ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationShorthandVsExplicitNested {
	@Container(@Inner)
	int alpha, beta;
}
// === end ===

// === case: sort_and_c_style_hoist_merges ===
class InputFieldConsolidationViolationSortAndCStyleHoistMerges {
	int[] alpha, zeta;
}
// === end ===

// === case: sort_anonymous_class_initializers_keeps_source_order ===
class InputFieldConsolidationViolationSortAnonymousClassInitializersKeepsSourceOrder {
	final Object zeta = new Object() {}, alpha = new Object() {};
}
// === end ===

// === case: sort_first_declaration_comment_between_names_moves ===
class InputFieldConsolidationViolationSortFirstDeclarationCommentBetweenNamesMoves {
	// why zeta
	int alpha, beta, zeta;
}
// === end ===

// === case: sort_first_trailing_comment_stays ===
class InputFieldConsolidationViolationSortFirstTrailingCommentStays {
	int alpha, zeta; // why zeta
}
// === end ===

// === case: sort_respects_dependency ===
class InputFieldConsolidationViolationSortRespectsDependency {
	int mid, zeta = 1, alpha = zeta;
}
// === end ===

// === case: stacked_dimension_annotation_same_order_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface Inner {}

@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationStackedDimensionAnnotationSameOrderMatch {
	String @ViolationTypeAnn @Inner [] alpha, beta;
}
// === end ===

// === case: static_fields ===
class InputFieldConsolidationViolationStatic {
	static int global, shared;
}
// === end ===

// === case: supplementary_char_ahead_of_rebuilt_first_declaration_merges ===
class InputFieldConsolidationViolationSupplementaryCharAheadOfRebuiltFirstDeclarationMerges {
	/* 𝑥 */ String alpha, zeta;
}
// === end ===

// === case: supplementary_char_first_declaration_kept_as_written_merges ===
class InputFieldConsolidationViolationSupplementaryCharFirstDeclarationKeptAsWrittenMerges {
	String alpha = "𝑥", beta; /* 𝑥 */
}
// === end ===

// === case: supplementary_identifier_merges ===
class InputFieldConsolidationViolationSupplementaryIdentifierMerges {
	int alpha, b𝑥;
}
// === end ===

// === case: tab_separated_multi_var_on_violation_line ===
class InputFieldConsolidationViolationTabSeparatedMultiVar {
	int a, b, c;
}
// === end ===

// === case: three_fields_bottom_up_first_pass ===
class InputFieldConsolidationViolationThreeFieldsBottomUpFirstPass {
	int a, b, c;
}
// === end ===

// === case: three_fields_bottom_up_second_pass ===
class InputFieldConsolidationViolationThreeFieldsBottomUpSecondPass {
	int a, b, c;
}
// === end ===

// === case: trailing_comment_of_first_declaration_closing_on_later_one_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationTrailingCommentOfFirstDeclarationClosingOnLaterOneSkips {
	int alpha; /* c
	*/ int beta;
}
// === end ===

// === case: two_interleaved_runs_merge ===
class InputFieldConsolidationViolationTwoInterleavedRunsMerge {
	int alpha, beta;
	String first, second;
}
// === end ===

// === case: type_argument_annotation_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationTypeArgumentAnnotationMatch {
	List<@ViolationTypeAnn String> alpha, beta;
}
// === end ===

// === case: type_depth_just_under_cap ===
class InputFieldConsolidationViolationTypeDepthJustUnderCap {
	L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> alpha, beta;
}
// === end ===

// === case: unbounded_wildcard ===
// imports: java.util.List
class InputFieldConsolidationViolationUnboundedWildcard {
	List<?> alphaUnbounded, betaUnbounded;
}
// === end ===

// === case: violation_line_block_comment_after_field_name_proceeds ===
class InputFieldConsolidationViolationBlockCommentAfterFieldName {
	// note
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_and_tab_ahead_of_type ===
class InputFieldConsolidationViolationBlockCommentAndTabAheadOfType {
	// 𝑥𝑥𝑥
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_carry_inner ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationBlockCommentCarryInner {
	int alpha; /* open
	comment */ int beta /* doc */;
}
// === end ===

// === case: violation_line_block_comment_inside_char_literal_proceeds ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationBlockCommentInsideCharLiteral {
	@Ann('/') int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_inside_escaped_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideEscapedString {
	@SuppressWarnings("a\"/*b") int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_inside_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideString {
	@SuppressWarnings("a/*b") int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_post_name ===
class InputFieldConsolidationViolationBlockCommentPostName {
	// doc
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_with_semicolon ===
class InputFieldConsolidationViolationBlockCommentWithSemicolon {
	// ;
	int alpha, beta;
}
// === end ===

// === case: violation_line_comment_above_continuation_merges ===
class InputFieldConsolidationViolationLineCommentAboveContinuationMerges {
	// note
	int alpha, beta, gamma;
}
// === end ===

// === case: violation_line_starts_inside_block_comment ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationStartsInsideBlockComment {
	int alpha; /* open
	comment */ int beta;
}
// === end ===

// === case: violation_line_trailing_block_comment_unclosed_bails ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationTrailingBlockCommentUnclosed {
	int alpha;
	int beta; /* note
			continued */
}
// === end ===

// === case: wildcard_extends ===
// imports: java.util.List
class InputFieldConsolidationViolationWildcard {
	List<? extends Number> alphaList, betaList;
}
// === end ===

// === case: wildcard_super ===
// imports: java.util.List
class InputFieldConsolidationViolationWildcardSuper {
	List<? super Integer> alphaSuper, betaSuper;
}
// === end ===

// === case: with_annotations_on_own_line ===
// imports: android.widget.Button
@interface NonNull {}

class InputFieldConsolidationViolationWithAnnotationsOnOwnLine {
	@NonNull
	protected Button nextButton, presetsButton;
}
// === end ===

// === case: with_escaped_quote_in_annotation_string ===
class InputFieldConsolidationViolationWithEscapedQuoteInAnn {
	@SuppressWarnings("a\"b") int alpha, beta;
}
// === end ===

// === case: with_multiple_annotations ===
@interface CheckResult {}

@interface NonNull {}

class InputFieldConsolidationViolationWithMultipleAnnotations {
	@CheckResult
	@NonNull
	String alpha, beta;
}
// === end ===

// === case: with_violation_comment ===
class InputFieldConsolidationViolationWithViolationComment {
	// beta note
	int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_array_closes_on_violation_line_merges ===
class InputFieldConsolidationViolationWrappedAnnotationArrayClosesOnViolationLineMerges {
	@SuppressWarnings({"a", "b"}) int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_closes_on_stacked_line_merges ===
@interface Element {
	int value();
}

@interface Outer {
	Element[] value();
}

class InputFieldConsolidationViolationWrappedAnnotationClosesOnStackedLineMerges {
	@Outer({@Element(1), @Element(2), @Element(3)}) int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_closes_on_violation_line_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationClosesOnViolationLineMerges {
	@Size(min = 1, max = 10, message = "m") String alpha, beta;
}
// === end ===

// === case: wrapped_annotation_two_lines_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationTwoLinesMerges {
	@Size(min = 1, max = 10) String alpha, beta;
}
// === end ===