package com.etk2000.checkstyle.inputs.fieldconsolidation;

class L<T> {
	class Inner<U> {
		class Leaf {
		}
	}
}

// === case: final_split_two_runs_merge ===
class InputFieldConsolidationViolationFinalSplitTwoRunsMerge {
	final int alpha = 1, gamma = 2;
	final int beta, delta;

	InputFieldConsolidationViolationFinalSplitTwoRunsMerge() {
		beta = 0;
		delta = 0;
	}
}
// === end ===

// === case: fqn_annotation ===
class InputFieldConsolidationViolationFqnAnnotation {
	@java.lang.Deprecated
	int alpha, beta;
}
// === end ===

// === case: fqn_type ===
// imports: java.util.List
class InputFieldConsolidationViolationFqnType {
	java.util.List<String> alpha, beta;
}
// === end ===

// === case: fqn_type_no_generics ===
class InputFieldConsolidationViolationFqnTypeNoGenerics {
	java.lang.Object alpha, beta;
}
// === end ===

// === case: generic_type ===
// imports: java.util.List
class InputFieldConsolidationViolationGeneric {
	List<String> names, words;
}
// === end ===

// === case: generic_with_array_type_arg ===
// imports: java.util.List
class InputFieldConsolidationViolationGenericArrayTypeArg {
	List<String[]> alpha, beta;
}
// === end ===

// === case: hoisted_block_comment_joins ===
class InputFieldConsolidationViolationHoistedBlockCommentJoins {
	// why beta
	int alpha, beta;
}
// === end ===

// === case: hoisted_comment_holding_block_close_joins ===
class InputFieldConsolidationViolationHoistedCommentHoldingBlockCloseJoins {
	// ends */ here
	int alpha, beta;
}
// === end ===

// === case: hoisted_comments_join_into_one_line ===
class InputFieldConsolidationViolationHoistedCommentsJoinIntoOneLine {
	// why beta why gamma
	int alpha, beta, gamma;
}
// === end ===

// === case: identical_moved_comments_join_both ===
class InputFieldConsolidationViolationIdenticalMovedCommentsJoinBoth {
	// px px
	int alpha, beta, gamma;
}
// === end ===

// === case: identical_trailing_and_moved_comment_both_kept ===
class InputFieldConsolidationViolationIdenticalTrailingAndMovedCommentBothKept {
	// px
	int alpha, beta; // px
}
// === end ===

// === case: init_c_style_prev ===
class InputFieldConsolidationViolationInitCStylePrev {
	int[] alpha = {1}, beta, gamma;
}
// === end ===

// === case: init_continuation_before_trailing_comma ===
class InputFieldConsolidationViolationInitContinuationBeforeTrailingComma {
	int alpha, beta, delta, gamma = 10;
}
// === end ===

// === case: init_continuation_line_opens_with_equals ===
class InputFieldConsolidationViolationInitContinuationLineOpensWithEquals {
	int alpha, beta, gamma = alpha;
}
// === end ===

// === case: init_continuation_name_with_initializer ===
class InputFieldConsolidationViolationInitContinuationNameWithInitializer {
	int alpha, beta, gamma = 10;
}
// === end ===

// === case: init_continuation_without_name ===
class InputFieldConsolidationViolationInitContinuationWithoutName {
	int alpha, beta, gamma = 10;
}
// === end ===

// === case: init_f_f ===
class InputFieldConsolidationViolationInitFF {
	int first = 1, second = 2;
}
// === end ===

// === case: init_f_u ===
class InputFieldConsolidationViolationInitFU {
	int active = 1, passive;
}
// === end ===

// === case: init_forward_read_reader_inside_run_keeps_read_field_out ===
class InputFieldConsolidationViolationInitForwardReadReaderInsideRunKeepsReadFieldOut {
	private int alpha, total = this.count * 2;
	private int count = 3;
}
// === end ===

// === case: init_forward_read_run_starting_after_reader_merges ===
class InputFieldConsolidationViolationInitForwardReadRunStartingAfterReaderMerges {
	private long total = this.count * 2L;
	private int base, count = 3;
}
// === end ===

// === case: init_on_violation_line ===
class InputFieldConsolidationViolationInitOnViolationLine {
	int alpha, beta, gamma = 10;
}
// === end ===

// === case: init_on_violation_line_without_semicolon ===
class InputFieldConsolidationViolationInitOnViolationLineWithoutSemicolon {
	int alpha, beta, delta, gamma = 10;
}
// === end ===

// === case: init_prev_first ===
class InputFieldConsolidationViolationInitPrevFirst {
	int alpha = 1, beta, gamma;
}
// === end ===

// === case: init_prev_last ===
class InputFieldConsolidationViolationInitPrevLast {
	int alpha, beta = 1, gamma;
}
// === end ===

// === case: init_prev_middle ===
class InputFieldConsolidationViolationInitPrevMiddle {
	int alpha, beta = 1, delta, gamma;
}
// === end ===

// === case: init_qualified_read_of_other_object_merges ===
class InputFieldConsolidationViolationInitQualifiedReadOfOtherObjectMerges {
	private static InputFieldConsolidationViolationInitQualifiedReadOfOtherObjectMerges other;
	private int total = other.count * 2, count = 3;
}
// === end ===

// === case: init_u_f ===
class InputFieldConsolidationViolationInitUF {
	int alpha, beta = 1;
}
// === end ===

// === case: inner_class ===
class InputFieldConsolidationViolationInnerClass {
	static class Inner {
		int alpha, beta;
	}
}
// === end ===

// === case: later_doc_comment_after_annotation_moves ===
class InputFieldConsolidationViolationLaterDocCommentAfterAnnotationMoves {
	// d
	@Deprecated
	int alpha, beta;
}
// === end ===

// === case: later_reader_of_moved_declaration_merges ===
class InputFieldConsolidationViolationLaterReaderOfMovedDeclarationMerges {
	int alpha, beta = 2;
	String label;
	long copy = beta;
}
// === end ===

// === case: length_boundary_array_initializer ===
class InputFieldConsolidationViolationLengthBoundaryArrayInitializer {
	int[] abc = {1, 2, 3, 4, 5, 6, 7, 8, 9}, alpha;
}
// === end ===

// === case: length_boundary_c_style_brackets_not_counted ===
class InputFieldConsolidationViolationLengthBoundaryCStyleBracketsNotCounted {
	int[] alpha, n12345678901234567890123456 = {1};
}
// === end ===

// === case: length_boundary_cast ===
class InputFieldConsolidationViolationLengthBoundaryCast {
	int alpha, n123456789012 = (int) 123456789.0;
}
// === end ===

// === case: length_boundary_char_escape ===
class InputFieldConsolidationViolationLengthBoundaryCharEscape {
	char alpha, n12345678901234567890123456 = 'a';
}
// === end ===

// === case: length_boundary_comment_counted ===
class InputFieldConsolidationViolationLengthBoundaryCommentCounted {
	int alpha, n1234567890123456 = 1 /* c */ + 2;
}
// === end ===

// === case: length_boundary_diamond ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputFieldConsolidationViolationLengthBoundaryDiamond {
	List<String> first, n123456789012 = new ArrayList<>();
}
// === end ===

// === case: length_boundary_first_declaration ===
class InputFieldConsolidationViolationLengthBoundaryFirstDeclaration {
	String s = "123456789012345678901234567", t;
}
// === end ===

// === case: length_boundary_hex_literal ===
class InputFieldConsolidationViolationLengthBoundaryHexLiteral {
	int alpha, n1234567890123456789 = 0xFF_FF_FF;
}
// === end ===

// === case: length_boundary_lambda ===
class InputFieldConsolidationViolationLengthBoundaryLambda {
	Runnable first, r = () -> System.out.println("h");
}
// === end ===

// === case: length_boundary_leading_comment_counted ===
class InputFieldConsolidationViolationLengthBoundaryLeadingCommentCounted {
	int alpha, n12345678901234567890 = /* c */ 1;
}
// === end ===

// === case: length_boundary_long_name ===
class InputFieldConsolidationViolationLengthBoundaryLongName {
	int alpha, n1234567890123456789012345678 = 1;
}
// === end ===

// === case: length_boundary_method_call ===
class InputFieldConsolidationViolationLengthBoundaryMethodCall {
	String first, s = String.valueOf(123456789012L);
}
// === end ===

// === case: length_boundary_method_reference ===
class InputFieldConsolidationViolationLengthBoundaryMethodReference {
	Runnable first, printerRefs = System.out::println;
}
// === end ===

// === case: length_boundary_new_with_arguments ===
class InputFieldConsolidationViolationLengthBoundaryNewWithArguments {
	Object first, o = new StringBuilder("12345678");
}
// === end ===

// === case: length_boundary_no_initializer_long_name ===
class InputFieldConsolidationViolationLengthBoundaryNoInitializerLongName {
	int alpha, n123456789012345678901234567890;
}
// === end ===

// === case: length_boundary_numeric_suffix ===
class InputFieldConsolidationViolationLengthBoundaryNumericSuffix {
	long alpha, n123456789012345 = 9_999_999_999L;
}
// === end ===

// === case: length_boundary_one_char_name ===
class InputFieldConsolidationViolationLengthBoundaryOneCharName {
	String first, s = "123456789012345678901234567";
}
// === end ===

// === case: length_boundary_qualified_constant ===
class InputFieldConsolidationViolationLengthBoundaryQualifiedConstant {
	int alpha, n1234567890 = Thread.MAX_PRIORITY;
}
// === end ===

// === case: length_boundary_single_line_anonymous_class ===
class InputFieldConsolidationViolationLengthBoundarySingleLineAnonymousClass {
	final Object first = new Object() {}, n12345678901234 = new Object() {};
}
// === end ===

// === case: length_boundary_split_value_joined ===
class InputFieldConsolidationViolationLengthBoundarySplitValueJoined {
	String first, s = "123456789012345678901" + "x";
}
// === end ===

// === case: length_boundary_split_value_tight_join ===
class InputFieldConsolidationViolationLengthBoundarySplitValueTightJoin {
	String b = "12345678901234567890".trim(), first;
}
// === end ===

// === case: length_boundary_string_escapes ===
class InputFieldConsolidationViolationLengthBoundaryStringEscapes {
	String first, s = "\n\n\n\n\n\n\n\n\n\n\n\n\nx";
}
// === end ===

// === case: length_boundary_supplementary_code_points ===
class InputFieldConsolidationViolationLengthBoundarySupplementaryCodePoints {
	String first, s = "𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥";
}
// === end ===

// === case: length_boundary_ternary ===
class InputFieldConsolidationViolationLengthBoundaryTernary {
	int alpha, n12 = 1 > 0 ? 1_000_000 : 999_999;
}
// === end ===

// === case: length_boundary_type_witness ===
// imports: java.util.List
class InputFieldConsolidationViolationLengthBoundaryTypeWitness {
	List<Integer> first, n1234567 = List.<Integer>of(1, 2);
}
// === end ===

// === case: length_boundary_underscores ===
class InputFieldConsolidationViolationLengthBoundaryUnderscores {
	int alpha, n12345678901234 = 100_000 + 1_000;
}
// === end ===

// === case: length_boundary_whitespace_around_equals ===
class InputFieldConsolidationViolationLengthBoundaryWhitespaceAroundEquals {
	int alpha, n1234567890123456789012345678   =   1;
}
// === end ===

// === case: line_count_directive_one_line_merges ===
class InputFieldConsolidationViolationLineCountDirectiveOneLineMerges {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int alpha = 1;
	int beta = 2, gamma = 3;
}
// === end ===

// === case: line_count_directive_window_ending_at_first_of_run_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowEndingAtFirstOfRunSkips {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	int alpha = 1;
	int beta = 2;
	int gamma = 3;
}
// === end ===

// === case: line_count_directive_window_from_below_misses_run_merges ===
class InputFieldConsolidationViolationLineCountDirectiveWindowFromBelowMissesRunMerges {
	int alpha = 1, beta = 2;
	long other;
	String note; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_window_from_below_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowFromBelowSkips {
	int alpha = 1;
	int beta = 2;
	long other; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_window_on_semicolon_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowOnSemicolonLineSkips {
	int alpha = 1;
	int beta =
			2;
	long other; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_window_over_run_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowOverRunSkips {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 3 LINES
	int alpha = 1;
	int beta = 2;
	int gamma = 3;
}
// === end ===

// === case: line_count_directive_window_reaching_last_of_run_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowReachingLastOfRunSkips {
	int beta = 2;
	long other; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int gamma = 3;
}
// === end ===

// === case: line_count_directive_zero_count_above_run_merges ===
class InputFieldConsolidationViolationLineCountDirectiveZeroCountAboveRunMerges {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES
	long other;
	int alpha = 1, beta = 2;
}
// === end ===

// === case: line_count_directive_zero_count_on_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveZeroCountOnRunLineSkips {
	int alpha = 1;
	int beta = 2; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES
}
// === end ===

// === case: local_class_fields_merge ===
class InputFieldConsolidationViolationLocalClassFieldsMerge {
	void m() {
		class Local {
			int alpha, beta;
		}

		new Local();
	}
}
// === end ===

// === case: main ===
@interface Multi {
	int a() default 0;

	int b() default 0;
}

class InputFieldConsolidationViolationOtherPrimitives {
	byte alphaByte, betaByte;
	char alphaChar, betaChar;
	double alphaDouble, betaDouble;
	float alphaFloat, betaFloat;
	short alphaShort, betaShort;
}

class InputFieldConsolidationViolationParamOrder {
	@Multi(a = 1, b = 2)
	int alpha, beta;
}
// === end ===

// === case: merge_above_mixed_array_declaration ===
class InputFieldConsolidationViolationMergeAboveMixedArray {
	int alpha, gamma;
	int zebra, beta[];
}
// === end ===

// === case: modifier_order_variant_match ===
class InputFieldConsolidationViolationModifierOrderVariantMatch {
	private static int alpha, beta;
}
// === end ===

// === case: moved_comment_closing_on_a_line_that_stays_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationMovedCommentClosingOnALineThatStaysSkips {
	int alpha;
	int beta; /* c
	*/ long zulu;
}
// === end ===

// === case: moved_comment_from_other_field_closing_on_later_line_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentFromOtherFieldClosingOnLaterLineMovesVerbatim {
	/* c
	*/
	int alpha, beta;
	long zulu;
}
// === end ===

// === case: moved_comment_from_other_field_spanning_several_lines_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentFromOtherFieldSpanningSeveralLinesMovesVerbatim {
	/* c

	*/
	int alpha, beta;
	long zulu;
}
// === end ===

// === case: moved_comment_repeated_inside_later_initializer_kept_twice ===
class InputFieldConsolidationViolationMovedCommentRepeatedInsideLaterInitializerKeptTwice {
	// x
	int alpha, beta, gamma = /* x */ 1;
}
// === end ===

// === case: moved_comment_spanning_a_blank_line_between_later_declarations_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentSpanningABlankLineBetweenLaterDeclarationsMovesVerbatim {
	/* c

	*/
	int alpha, beta, prevName;
}
// === end ===

// === case: multiline_generic_prev_field_wraps ===
// imports: java.util.Map
class InputFieldConsolidationViolationMultilineGenericPrevWraps {
	Map<String,
			Integer> alpha, beta;
}
// === end ===

// === case: multiline_generic_violation_field_wraps ===
// imports: java.util.Map
class InputFieldConsolidationViolationMultilineGenericViolationWraps {
	Map<String, Integer> alpha, beta;
}
// === end ===

// === case: named_nested_annotation ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationNamedNestedAnnotation {
	@Container(value = @Inner)
	int alpha, beta;
}
// === end ===

// === case: nested_annotation ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationNestedAnnotation {
	@Container(@Inner)
	int alpha, beta;
}
// === end ===

// === case: nested_generic ===
// imports: java.util.List
// imports: java.util.Map
class InputFieldConsolidationViolationNestedGeneric {
	Map<String, List<Integer>> alphaMap, betaMap;
}
// === end ===

// === case: nested_qualified_annotation_match ===
class InputFieldConsolidationViolationNestedQualifiedAnnotationMatch {
	@Container(@first.Inner)
	int alpha, beta;
}
// === end ===

// === case: non_adjacent_across_other_type_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossOtherTypeMerges {
	int alpha, beta;
	String label;
}
// === end ===

// === case: non_adjacent_across_other_visibility_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossOtherVisibilityMerges {
	private int alpha, gamma;
	public int beta;
}
// === end ===

// === case: non_adjacent_across_volatile_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossVolatileMerges {
	int alpha, gamma;
	volatile int beta;
}
// === end ===

// === case: non_constant_anonymous_body_in_interface_fields_merge ===
interface InputFieldConsolidationViolationNonConstantAnonymousBodyInInterfaceFieldsMerge {
	Object HOLDER = new Object() {
		final int alpha = 1, beta = 2;
	};
}
// === end ===

// === case: non_constant_blank_static_final_multi_name_merges ===
class InputFieldConsolidationViolationNonConstantBlankStaticFinalMultiNameMerges {
	static final int beta, delta, gamma;

	static {
		beta = 1;
		delta = 2;
		gamma = 3;
	}
}
// === end ===

// === case: non_constant_class_fields_like_interface_constants_merge ===
class InputFieldConsolidationViolationNonConstantClassFieldsLikeInterfaceConstantsMerge {
	int ALPHA = 1, BETA = 2;
}
// === end ===

// === case: non_constant_class_nested_in_interface_fields_merge ===
interface InputFieldConsolidationViolationNonConstantClassNestedInInterfaceFieldsMerge {
	class Impl {
		int alpha = 1, beta = 2;
	}
}
// === end ===

// === case: non_constant_enum_instance_finals_merge ===
enum InputFieldConsolidationViolationNonConstantEnumInstanceFinalsMerge {
	ONE;

	final int alpha = 1, beta = 2;
}
// === end ===

// === case: non_constant_record_static_with_values_merge ===
record InputFieldConsolidationViolationNonConstantRecordStaticWithValuesMerge(int x) {
	static int alpha = 1, beta = 2;
}
// === end ===

// === case: non_constant_static_final_without_value_merges ===
class InputFieldConsolidationViolationNonConstantStaticFinalWithoutValueMerges {
	static final int alpha, beta;

	static {
		alpha = 1;
		beta = 2;
	}
}
// === end ===

// === case: non_constant_static_objects_merge ===
class InputFieldConsolidationViolationNonConstantStaticObjectsMerge {
	static Object lock = new Object(), other = new Object();
}
// === end ===

// === case: non_constant_static_transient_with_values_merge ===
class InputFieldConsolidationViolationNonConstantStaticTransientWithValuesMerge {
	private static transient int alpha = 1, beta = 2;
}
// === end ===

// === case: non_constant_static_with_values_merge ===
class InputFieldConsolidationViolationNonConstantStaticWithValuesMerge {
	static int alpha = 1, beta = 2;
}
// === end ===

// === case: parameterized_qualifier_match ===
class InputFieldConsolidationViolationParameterizedQualifierMatch {
	L<String>.Inner<Integer> alpha, beta;
}
// === end ===

// === case: parameterized_qualifier_nested_match ===
class InputFieldConsolidationViolationParameterizedQualifierNestedMatch {
	L<String>.Inner<Integer>.Leaf alpha, beta;
}
// === end ===

// === case: paramless_annotation ===
class InputFieldConsolidationViolationParamlessAnnotation {
	@Deprecated
	int alpha, beta;
}
// === end ===

// === case: paramless_variant ===
class InputFieldConsolidationViolationParamlessVariant {
	@Deprecated
	int alpha, beta;
}
// === end ===

// === case: pin_cycle_with_dependency_keeps_source_order ===
class InputFieldConsolidationViolationPinCycleWithDependencyKeepsSourceOrder {
	private int total = size(), size = 3;

	private int size() {
		return 0;
	}
}
// === end ===

// === case: pin_inert_joiner_sorting_above_unpinned_run_start_merges ===
class InputFieldConsolidationViolationPinInertJoinerSortingAboveUnpinnedRunStartMerges {
	private int alpha, max = Integer.parseInt("2");
}
// === end ===

// === case: pin_inert_joiner_sorting_after_pinned_run_start_merges ===
class InputFieldConsolidationViolationPinInertJoinerSortingAfterPinnedRunStartMerges {
	private String report = String.join("..", "a");
	private int alpha = Integer.parseInt("1"), max;
}
// === end ===

// === case: pin_inert_past_runs_merges ===
class InputFieldConsolidationViolationPinInertPastRunsMerges {
	private int base, max;
	private String report = String.join("..", "a", "b");
}
// === end ===

// === case: pin_inert_runs_sorts ===
class InputFieldConsolidationViolationPinInertRunsSorts {
	private int alpha = Integer.parseInt("1"), zeta;
}
// === end ===

// === case: pin_literal_between_merges ===
class InputFieldConsolidationViolationPinLiteralBetweenMerges {
	private int base = 1, max = 3;
	private String label = "none";
}
// === end ===

// === case: pin_literal_runs_merges_in_source_order ===
class InputFieldConsolidationViolationPinLiteralRunsMergesInSourceOrder {
	private int zeta = 2, alpha = Integer.parseInt("1");
}
// === end ===

// === case: pin_other_group_runs_between_merges ===
class InputFieldConsolidationViolationPinOtherGroupRunsBetweenMerges {
	private int base = 1, max = 2;
	private static int counter = Integer.parseInt("1");
}
// === end ===

// === case: pin_post_increment_merges_in_source_order ===
class InputFieldConsolidationViolationPinPostIncrementMergesInSourceOrder {
	private static int next;
	static int typeText = next++, typeImage = next++;
}
// === end ===

// === case: pin_prefix_increment_merges_in_source_order ===
class InputFieldConsolidationViolationPinPrefixIncrementMergesInSourceOrder {
	private static int issued;

	private final int number = ++issued, checksum = issued * 31;
}
// === end ===

// === case: pin_runs_ahead_of_run_start_merges ===
class InputFieldConsolidationViolationPinRunsAheadOfRunStartMerges {
	private String report = String.join("..", "a");
	private int base = 1, max = 2;
}
// === end ===

// === case: pin_runs_literal_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsLiteralMergesInSourceOrder {
	private int zeta = Integer.parseInt("1"), alpha = 2;
}
// === end ===

// === case: pin_runs_own_member_then_literal_between_merges ===
class InputFieldConsolidationViolationPinRunsOwnMemberThenLiteralBetweenMerges {
	private int zeta = Integer.parseInt("1"), mid = Integer.parseInt("2");
	private String label = "x";
	private int alpha = Integer.parseInt("3");
}
// === end ===

// === case: pin_runs_past_inert_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsPastInertMergesInSourceOrder {
	private int base = Integer.parseInt("1"), max = Integer.parseInt("2");
	private String label;
}
// === end ===