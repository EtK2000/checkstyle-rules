package com.etk2000.checkstyle.inputs.fieldconsolidation;

class L<T> {
	class Inner<U> {
		class Leaf {
		}
	}
}

// === case: pin_runs_runs_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsRunsMergesInSourceOrder {
	private int zeta = Integer.parseInt("1");
	private int alpha = Integer.parseInt("2"); // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_runs_three_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsThreeMergesInSourceOrder {
	private int zeta = Integer.parseInt("1");
	private int mid = Integer.parseInt("2"); // violation: Fields 'mid' and 'zeta' (type 'int') must be declared on one line.
	private int alpha = Integer.parseInt("3"); // violation: Fields 'alpha' and 'mid' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_sort_partial_pins_merges ===
class InputFieldConsolidationViolationPinSortPartialPinsMerges {
	private int zeta = Integer.parseInt("1");
	private int mid; // violation: Fields 'mid' and 'zeta' (type 'int') must be declared on one line.
	private int alpha = 2; // violation: Fields 'alpha' and 'mid' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_c_style_comment_among_declarators_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentAmongDeclaratorsMerges {
	int alpha[], /* legacy */ beta[];
	int[] gamma; // violation: Fields 'gamma' and 'beta' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: prev_c_style_comment_before_semicolon_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentBeforeSemicolonMerges {
	int alpha[] /* legacy */;
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: prev_c_style_comment_before_type_merges ===
class InputFieldConsolidationViolationPrevCStyleCommentBeforeTypeMerges {
	/* legacy */ int alpha[];
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: prev_c_style_line_closes_carried_block_comment_merges ===
class InputFieldConsolidationViolationPrevCStyleLineClosesCarriedBlockCommentMerges {
	/* legacy
	 */ int alpha[];
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: prev_comment_holding_brackets_merges ===
class InputFieldConsolidationViolationPrevCommentHoldingBracketsMerges {
	int alpha /* [] */;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_doc_comment_after_first_token_merges ===
class InputFieldConsolidationViolationPrevDocCommentAfterFirstTokenMerges {
	private /** d */ int alpha;
	private int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_doc_comment_before_semicolon_merges ===
class InputFieldConsolidationViolationPrevDocCommentBeforeSemicolonMerges {
	private int alpha /** d */;
	private int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_empty_block_comment_line_above_merges ===
class InputFieldConsolidationViolationPrevEmptyBlockCommentLineAboveMerges {
	/**/
	private int alpha;
	private int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_empty_block_comment_merges ===
class InputFieldConsolidationViolationPrevEmptyBlockCommentMerges {
	/**/ int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_field_type_on_earlier_line ===
class InputFieldConsolidationViolationPrevFieldTypeOnEarlierLine {
	int
			alpha[];
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: prev_follows_documented_field_line_merges ===
class InputFieldConsolidationViolationPrevFollowsDocumentedFieldLineMerges {
	/** A. */ private int alpha;
	private int beta;
	private int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_leading_block_comment_merges ===
class InputFieldConsolidationViolationPrevLeadingBlockCommentMerges {
	/* in pixels */
	private int height;
	private int width; // violation: Fields 'width' and 'height' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_leading_line_comment_merges ===
class InputFieldConsolidationViolationPrevLeadingLineCommentMerges {
	// in pixels
	private int height;
	private int width; // violation: Fields 'width' and 'height' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_adjacent_block_comments ===
class InputFieldConsolidationViolationPrevLineAdjacentBlockComments {
	int /* ; *//* x */ alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_annotation_with_semicolon_in_string ===
class InputFieldConsolidationViolationPrevLineAnnotationSemicolonInString {
	@SuppressWarnings("a;b") int alpha;
	@SuppressWarnings("a;b") int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_block_comment_closes_and_merges ===
class InputFieldConsolidationViolationPrevLineBlockCommentCloses {
	int /* multi
	line */ alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_block_comment_spanning_multiple_fields ===
class InputFieldConsolidationViolationPrevLineBlockCommentSpanning {
	int /* comment */ alpha;
	int /* comment */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_block_comment_with_semicolon ===
class InputFieldConsolidationViolationPrevLineBlockCommentWithSemicolon {
	int /* ; */ alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_char_literal_with_escaped_backslash ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedBackslash {
	@Ann('\\') int alpha;
	@Ann('\\') int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_char_literal_with_escaped_quote ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedQuote {
	@Ann('\'') int alpha;
	@Ann('\'') int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_char_literal_with_semicolon ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharSemicolon {
	@Ann(';') int alpha;
	@Ann(';') int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_trailing_comment_not_ending_with_semicolon ===
class InputFieldConsolidationViolationPrevLineTrailingCommentNoSemicolon {
	int alpha; // field comment
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_line_trailing_comment_with_semicolon ===
class InputFieldConsolidationViolationPrevLineTrailingCommentWithSemicolon {
	int alpha; // see init();
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_same_line_block_comment_merges ===
class InputFieldConsolidationViolationPrevSameLineBlockCommentMerges {
	private int height; /* in pixels */
	private int width; // violation: Fields 'width' and 'height' (type 'int') must be declared on one line.
}
// === end ===

// === case: prev_split_semicolon_comment_merges ===
class InputFieldConsolidationViolationPrevSplitSemicolonCommentMerges {
	String first // note
			;
	String second; // violation: Fields 'second' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: prev_split_semicolon_comment_multi_name_merges ===
class InputFieldConsolidationViolationPrevSplitSemicolonCommentMultiNameMerges {
	int alpha, beta // note
			;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: primitives_two_int ===
class InputFieldConsolidationViolationPrimitives {
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: protected_fields ===
class InputFieldConsolidationViolationProtected {
	protected int alpha;
	protected int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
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
	Outer.@ViolationTypeAnn Inner alpha;
	Outer.@ViolationTypeAnn Inner beta; // violation: Fields 'beta' and 'alpha' (type 'Outer.@ViolationTypeAnn Inner') must be declared on one line.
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
	List<Outer.@ViolationTypeAnn Inner> alpha;
	List<Outer.@ViolationTypeAnn Inner> beta; // violation: Fields 'beta' and 'alpha' (type 'List<Outer.@ViolationTypeAnn Inner>') must be declared on one line.
}
// === end ===

// === case: range_directive_formatter_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveFormatterTrailingNonRunLineSkips {
	String header; // @formatter:off
	int alpha = 7;
	long footer; // @formatter:on
	int beta = 42; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: range_directive_off_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveOffTrailingNonRunLineSkips {
	String header; // CHECKSTYLE:OFF
	int alpha = 7;
	long footer; // CHECKSTYLE:ON
	int beta = 42; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: range_directive_on_alone_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveOnAloneTrailingNonRunLineSkips {
	int alpha = 7;
	long footer; // CHECKSTYLE:ON
	int beta = 42; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: range_directive_past_run_merges ===
class InputFieldConsolidationViolationRangeDirectivePastRunMerges {
	int alpha = 7;
	int beta = 42; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	long footer; // CHECKSTYLE:OFF
}
// === end ===

// === case: range_directive_region_trailing_non_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationRangeDirectiveRegionTrailingNonRunLineSkips {
	String header; //region Tuning
	int alpha = 7;
	long footer; //endregion
	int beta = 42; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: record_static_fields ===
record InputFieldConsolidationViolationRecord(int x) {
	static String first;
	static String second; // violation: Fields 'second' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: references_two_string ===
class InputFieldConsolidationViolationReferences {
	String first;
	String second; // violation: Fields 'second' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: reformat_first_break_after_name ===
class InputFieldConsolidationViolationReformatFirstBreakAfterName {
	int alpha
			= 5;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_break_after_type ===
class InputFieldConsolidationViolationReformatFirstBreakAfterType {
	int
			alpha = 5;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_break_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstBreakBeforeSemicolon {
	int alpha = 5
			;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_break_everywhere ===
class InputFieldConsolidationViolationReformatFirstBreakEverywhere {
	int
			alpha
			=
			5
			;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_break_inside_value ===
class InputFieldConsolidationViolationReformatFirstBreakInsideValue {
	int alpha = 1
			+ 2;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_no_space_around_equals ===
class InputFieldConsolidationViolationReformatFirstNoSpaceAroundEquals {
	int alpha=5;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_no_value_break_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstNoValueBreakBeforeSemicolon {
	int alpha
			;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_space_before_semicolon ===
class InputFieldConsolidationViolationReformatFirstSpaceBeforeSemicolon {
	int alpha = 5 ;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_spaces_around_equals ===
class InputFieldConsolidationViolationReformatFirstSpacesAroundEquals {
	int alpha  =  5;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_first_tabs_around_equals ===
class InputFieldConsolidationViolationReformatFirstTabsAroundEquals {
	int alpha	=	5;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_later_break_after_name ===
class InputFieldConsolidationViolationReformatLaterBreakAfterName {
	int alpha;
	int beta // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			= 5;
}
// === end ===

// === case: reformat_later_break_after_type ===
class InputFieldConsolidationViolationReformatLaterBreakAfterType {
	int alpha;
	int
			beta = 5; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_later_break_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterBreakBeforeSemicolon {
	int alpha;
	int beta = 5 // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			;
}
// === end ===

// === case: reformat_later_break_everywhere ===
class InputFieldConsolidationViolationReformatLaterBreakEverywhere {
	int alpha;
	int
			beta // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			=
			5
			;
}
// === end ===

// === case: reformat_later_no_space_around_equals ===
class InputFieldConsolidationViolationReformatLaterNoSpaceAroundEquals {
	int alpha;
	int beta=5; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_later_no_value_break_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterNoValueBreakBeforeSemicolon {
	int alpha;
	int beta // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			;
}
// === end ===

// === case: reformat_later_space_before_semicolon ===
class InputFieldConsolidationViolationReformatLaterSpaceBeforeSemicolon {
	int alpha;
	int beta = 5 ; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_later_tabs_around_equals ===
class InputFieldConsolidationViolationReformatLaterTabsAroundEquals {
	int alpha;
	int beta	=	5; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_multi_name_first_break_after_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstBreakAfterComma {
	int alpha = 1,
			beta = 2;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_multi_name_first_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstBreakBeforeComma {
	int alpha = 1
			, beta = 2;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_multi_name_first_later_name_split ===
class InputFieldConsolidationViolationReformatMultiNameFirstLaterNameSplit {
	int alpha, beta =
			2;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_multi_name_first_middle_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameFirstMiddleBreakBeforeComma {
	int alpha, beta
			, gamma;
	int delta; // violation: Fields 'delta' and 'gamma' (type 'int') must be declared on one line.
}
// === end ===

// === case: reformat_multi_name_later_break_before_comma ===
class InputFieldConsolidationViolationReformatMultiNameLaterBreakBeforeComma {
	int alpha;
	int beta = 1 // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			, gamma = 2;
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
	int alpha;
	@Tag("x")
	@Tag("y")
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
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
	int alpha;
	@Tag("x")
	@Deprecated
	@Tag("y")
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: same_annotation_params ===
class InputFieldConsolidationViolationSameParams {
	@SuppressWarnings("unused")
	int alpha;
	@SuppressWarnings("unused")
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: shorthand_vs_explicit_expr ===
class InputFieldConsolidationViolationShorthandVsExplicitExpr {
	@SuppressWarnings("unused")
	int alpha;
	@SuppressWarnings(value = "unused")
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: shorthand_vs_explicit_nested ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationShorthandVsExplicitNested {
	@Container(@Inner)
	int alpha;
	@Container(value = @Inner)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: sort_and_c_style_hoist_merges ===
class InputFieldConsolidationViolationSortAndCStyleHoistMerges {
	int zeta[];
	int[] alpha; // violation: Fields 'alpha' and 'zeta' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: sort_anonymous_class_initializers_keeps_source_order ===
class InputFieldConsolidationViolationSortAnonymousClassInitializersKeepsSourceOrder {
	final Object zeta = new Object() {
	};
	final Object alpha = new Object() { // violation: Fields 'alpha' and 'zeta' (type 'Object') must be declared on one line.
	};
}
// === end ===

// === case: sort_first_declaration_comment_between_names_moves ===
class InputFieldConsolidationViolationSortFirstDeclarationCommentBetweenNamesMoves {
	int zeta, // why zeta
			beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sort_first_trailing_comment_stays ===
class InputFieldConsolidationViolationSortFirstTrailingCommentStays {
	int zeta; // why zeta
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sort_respects_dependency ===
class InputFieldConsolidationViolationSortRespectsDependency {
	int zeta = 1;
	int mid; // violation: Fields 'mid' and 'zeta' (type 'int') must be declared on one line.
	int alpha = zeta; // violation: Fields 'alpha' and 'mid' (type 'int') must be declared on one line.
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
	String @ViolationTypeAnn @Inner [] alpha;
	String @ViolationTypeAnn @Inner [] beta; // violation: Fields 'beta' and 'alpha' (type 'String @ViolationTypeAnn @Inner []') must be declared on one line.
}
// === end ===

// === case: static_fields ===
class InputFieldConsolidationViolationStatic {
	static int global;
	static int shared; // violation: Fields 'shared' and 'global' (type 'int') must be declared on one line.
}
// === end ===

// === case: supplementary_char_ahead_of_rebuilt_first_declaration_merges ===
class InputFieldConsolidationViolationSupplementaryCharAheadOfRebuiltFirstDeclarationMerges {
	/* 𝑥 */ String zeta;
	String alpha; // violation: Fields 'alpha' and 'zeta' (type 'String') must be declared on one line.
}
// === end ===

// === case: supplementary_char_first_declaration_kept_as_written_merges ===
class InputFieldConsolidationViolationSupplementaryCharFirstDeclarationKeptAsWrittenMerges {
	String alpha = "𝑥"; /* 𝑥 */
	String beta; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: supplementary_identifier_merges ===
class InputFieldConsolidationViolationSupplementaryIdentifierMerges {
	int alpha;
	int b𝑥; // violation: Fields 'b𝑥' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: tab_separated_multi_var_on_violation_line ===
class InputFieldConsolidationViolationTabSeparatedMultiVar {
	int a;
	int b,	c; // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
}
// === end ===

// === case: three_fields_bottom_up_first_pass ===
class InputFieldConsolidationViolationThreeFieldsBottomUpFirstPass {
	int a;
	int b; // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
	int c; // violation: Fields 'c' and 'b' (type 'int') must be declared on one line.
}
// === end ===

// === case: three_fields_bottom_up_second_pass ===
class InputFieldConsolidationViolationThreeFieldsBottomUpSecondPass {
	int a;
	int b, c; // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
}
// === end ===

// === case: trailing_comment_of_first_declaration_closing_on_later_one_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationTrailingCommentOfFirstDeclarationClosingOnLaterOneSkips {
	int alpha; /* c
	*/ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: two_interleaved_runs_merge ===
class InputFieldConsolidationViolationTwoInterleavedRunsMerge {
	int alpha;
	String first;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	String second; // violation: Fields 'second' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: type_argument_annotation_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationTypeArgumentAnnotationMatch {
	List<@ViolationTypeAnn String> alpha;
	List<@ViolationTypeAnn String> beta; // violation: Fields 'beta' and 'alpha' (type 'List<@ViolationTypeAnn String>') must be declared on one line.
}
// === end ===

// === case: type_depth_just_under_cap ===
class InputFieldConsolidationViolationTypeDepthJustUnderCap {
	L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> alpha;
	L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> beta; // violation: Fields 'beta' and 'alpha' (type 'L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>') must be declared on one line.
}
// === end ===

// === case: unbounded_wildcard ===
// imports: java.util.List
class InputFieldConsolidationViolationUnboundedWildcard {
	List<?> alphaUnbounded;
	List<?> betaUnbounded; // violation: Fields 'betaUnbounded' and 'alphaUnbounded' (type 'List<?>') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_after_field_name_proceeds ===
class InputFieldConsolidationViolationBlockCommentAfterFieldName {
	int alpha;
	int beta; /* note */ // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_and_tab_ahead_of_type ===
class InputFieldConsolidationViolationBlockCommentAndTabAheadOfType {
	int alpha;
	/* 𝑥𝑥𝑥 */	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_carry_inner ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationBlockCommentCarryInner {
	int alpha; /* open
	comment */ int beta /* doc */; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_inside_char_literal_proceeds ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationBlockCommentInsideCharLiteral {
	@Ann('/') int alpha;
	@Ann('/') int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_inside_escaped_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideEscapedString {
	@SuppressWarnings("a\"/*b") int alpha;
	@SuppressWarnings("a\"/*b") int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_inside_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideString {
	@SuppressWarnings("a/*b") int alpha;
	@SuppressWarnings("a/*b") int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_post_name ===
class InputFieldConsolidationViolationBlockCommentPostName {
	int alpha;
	int beta /* doc */; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_block_comment_with_semicolon ===
class InputFieldConsolidationViolationBlockCommentWithSemicolon {
	int alpha;
	int /* ; */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_comment_above_continuation_merges ===
class InputFieldConsolidationViolationLineCommentAboveContinuationMerges {
	int alpha;
	int beta, // note // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma;
}
// === end ===

// === case: violation_line_starts_inside_block_comment ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationStartsInsideBlockComment {
	int alpha; /* open
	comment */ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: violation_line_trailing_block_comment_unclosed_bails ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationTrailingBlockCommentUnclosed {
	int alpha;
	int beta; /* note // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			continued */
}
// === end ===

// === case: wildcard_extends ===
// imports: java.util.List
class InputFieldConsolidationViolationWildcard {
	List<? extends Number> alphaList;
	List<? extends Number> betaList; // violation: Fields 'betaList' and 'alphaList' (type 'List<? extends Number>') must be declared on one line.
}
// === end ===

// === case: wildcard_super ===
// imports: java.util.List
class InputFieldConsolidationViolationWildcardSuper {
	List<? super Integer> alphaSuper;
	List<? super Integer> betaSuper; // violation: Fields 'betaSuper' and 'alphaSuper' (type 'List<? super Integer>') must be declared on one line.
}
// === end ===

// === case: with_annotations_on_own_line ===
// imports: android.widget.Button
@interface NonNull {}

class InputFieldConsolidationViolationWithAnnotationsOnOwnLine {
	@NonNull
	protected Button nextButton;
	@NonNull
	protected Button presetsButton; // violation: Fields 'presetsButton' and 'nextButton' (type 'Button') must be declared on one line.
}
// === end ===

// === case: with_escaped_quote_in_annotation_string ===
class InputFieldConsolidationViolationWithEscapedQuoteInAnn {
	@SuppressWarnings("a\"b") int alpha;
	@SuppressWarnings("a\"b") int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: with_multiple_annotations ===
@interface CheckResult {}

@interface NonNull {}

class InputFieldConsolidationViolationWithMultipleAnnotations {
	@CheckResult
	@NonNull
	String alpha;
	@CheckResult
	@NonNull
	String beta; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: with_violation_comment ===
class InputFieldConsolidationViolationWithViolationComment {
	int alpha;
	int beta; // beta note // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrapped_annotation_array_closes_on_violation_line_merges ===
class InputFieldConsolidationViolationWrappedAnnotationArrayClosesOnViolationLineMerges {
	@SuppressWarnings({"a", "b"}) int alpha;
	@SuppressWarnings({
			"a",
			"b"}) int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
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
	@Outer({@Element(1), @Element(2), @Element(3)}) int alpha;
	@Outer({@Element(1),
			@Element(2),
			@Element(3)})
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrapped_annotation_closes_on_violation_line_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationClosesOnViolationLineMerges {
	@Size(min = 1, max = 10, message = "m") String alpha;
	@Size(min = 1,
			max = 10,
			message = "m") String beta; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: wrapped_annotation_two_lines_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationTwoLinesMerges {
	@Size(min = 1, max = 10) String alpha;
	@Size(min = 1,
			max = 10) String beta; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===