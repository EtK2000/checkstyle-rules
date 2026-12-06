package com.etk2000.checkstyle.inputs.fieldconsolidation;

class L<T> {
	class Inner<U> {
		class Leaf {
		}
	}
}

// === case: final_split_two_runs_merge ===
class InputFieldConsolidationViolationFinalSplitTwoRunsMerge {
	final int alpha = 1;
	final int beta;
	final int gamma = 2; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
	final int delta; // violation: Fields 'delta' and 'beta' (type 'int') must be declared on one line.

	InputFieldConsolidationViolationFinalSplitTwoRunsMerge() {
		beta = 0;
		delta = 0;
	}
}
// === end ===

// === case: fqn_annotation ===
class InputFieldConsolidationViolationFqnAnnotation {
	@java.lang.Deprecated
	int alpha;
	@java.lang.Deprecated
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: fqn_type ===
// imports: java.util.List
class InputFieldConsolidationViolationFqnType {
	java.util.List<String> alpha;
	java.util.List<String> beta; // violation: Fields 'beta' and 'alpha' (type 'java.util.List<String>') must be declared on one line.
}
// === end ===

// === case: fqn_type_no_generics ===
class InputFieldConsolidationViolationFqnTypeNoGenerics {
	java.lang.Object alpha;
	java.lang.Object beta; // violation: Fields 'beta' and 'alpha' (type 'java.lang.Object') must be declared on one line.
}
// === end ===

// === case: generic_type ===
// imports: java.util.List
class InputFieldConsolidationViolationGeneric {
	List<String> names;
	List<String> words; // violation: Fields 'words' and 'names' (type 'List<String>') must be declared on one line.
}
// === end ===

// === case: generic_with_array_type_arg ===
// imports: java.util.List
class InputFieldConsolidationViolationGenericArrayTypeArg {
	List<String[]> alpha;
	List<String[]> beta; // violation: Fields 'beta' and 'alpha' (type 'List<String[]>') must be declared on one line.
}
// === end ===

// === case: hoisted_block_comment_joins ===
class InputFieldConsolidationViolationHoistedBlockCommentJoins {
	int alpha;
	int beta; /* why beta */ // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: hoisted_comment_holding_block_close_joins ===
class InputFieldConsolidationViolationHoistedCommentHoldingBlockCloseJoins {
	int alpha;
	int beta; // ends */ here // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: hoisted_comments_join_into_one_line ===
class InputFieldConsolidationViolationHoistedCommentsJoinIntoOneLine {
	int alpha;
	int beta; // why beta // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma; /* why gamma */ // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: identical_moved_comments_join_both ===
class InputFieldConsolidationViolationIdenticalMovedCommentsJoinBoth {
	int alpha;
	int beta; // px // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma; // px // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: identical_trailing_and_moved_comment_both_kept ===
class InputFieldConsolidationViolationIdenticalTrailingAndMovedCommentBothKept {
	int alpha; // px
	int beta; // px // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_c_style_prev ===
class InputFieldConsolidationViolationInitCStylePrev {
	int alpha[] = {1}, beta[];
	int[] gamma; // violation: Fields 'gamma' and 'beta' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: init_continuation_before_trailing_comma ===
class InputFieldConsolidationViolationInitContinuationBeforeTrailingComma {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma = 10,
			delta;
}
// === end ===

// === case: init_continuation_line_opens_with_equals ===
class InputFieldConsolidationViolationInitContinuationLineOpensWithEquals {
	int alpha;
	int beta, gamma // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			= alpha;
}
// === end ===

// === case: init_continuation_name_with_initializer ===
class InputFieldConsolidationViolationInitContinuationNameWithInitializer {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma = 10;
}
// === end ===

// === case: init_continuation_without_name ===
class InputFieldConsolidationViolationInitContinuationWithoutName {
	int alpha;
	int beta, gamma // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			= 10;
}
// === end ===

// === case: init_f_f ===
class InputFieldConsolidationViolationInitFF {
	int first = 1;
	int second = 2; // violation: Fields 'second' and 'first' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_f_u ===
class InputFieldConsolidationViolationInitFU {
	int active = 1;
	int passive; // violation: Fields 'passive' and 'active' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_forward_read_reader_inside_run_keeps_read_field_out ===
class InputFieldConsolidationViolationInitForwardReadReaderInsideRunKeepsReadFieldOut {
	private int alpha;
	private int total = this.count * 2; // violation: Fields 'total' and 'alpha' (type 'int') must be declared on one line.
	private int count = 3;
}
// === end ===

// === case: init_forward_read_run_starting_after_reader_merges ===
class InputFieldConsolidationViolationInitForwardReadRunStartingAfterReaderMerges {
	private long total = this.count * 2L;
	private int base;
	private int count = 3; // violation: Fields 'count' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_on_violation_line ===
class InputFieldConsolidationViolationInitOnViolationLine {
	int alpha;
	int beta, gamma = 10; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_on_violation_line_without_semicolon ===
class InputFieldConsolidationViolationInitOnViolationLineWithoutSemicolon {
	int alpha;
	int beta, gamma = 10, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			delta;
}
// === end ===

// === case: init_prev_first ===
class InputFieldConsolidationViolationInitPrevFirst {
	int alpha = 1, beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_prev_last ===
class InputFieldConsolidationViolationInitPrevLast {
	int alpha, beta = 1;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_prev_middle ===
class InputFieldConsolidationViolationInitPrevMiddle {
	int alpha, beta = 1, gamma;
	int delta; // violation: Fields 'delta' and 'gamma' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_qualified_read_of_other_object_merges ===
class InputFieldConsolidationViolationInitQualifiedReadOfOtherObjectMerges {
	private static InputFieldConsolidationViolationInitQualifiedReadOfOtherObjectMerges other;
	private int total = other.count * 2;
	private int count = 3; // violation: Fields 'count' and 'total' (type 'int') must be declared on one line.
}
// === end ===

// === case: init_u_f ===
class InputFieldConsolidationViolationInitUF {
	int alpha;
	int beta = 1; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: inner_class ===
class InputFieldConsolidationViolationInnerClass {
	static class Inner {
		int alpha;
		int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: later_doc_comment_after_annotation_moves ===
class InputFieldConsolidationViolationLaterDocCommentAfterAnnotationMoves {
	@Deprecated
	int alpha;
	@Deprecated /** d */ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: later_reader_of_moved_declaration_merges ===
class InputFieldConsolidationViolationLaterReaderOfMovedDeclarationMerges {
	int alpha;
	String label;
	int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	long copy = beta;
}
// === end ===

// === case: length_boundary_array_initializer ===
class InputFieldConsolidationViolationLengthBoundaryArrayInitializer {
	int[] alpha;
	int[] abc = {1, 2, 3, 4, 5, 6, 7, 8, 9}; // violation: Fields 'abc' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: length_boundary_c_style_brackets_not_counted ===
class InputFieldConsolidationViolationLengthBoundaryCStyleBracketsNotCounted {
	int[] alpha;
	int n12345678901234567890123456[] = {1}; // violation: Fields 'n12345678901234567890123456' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: length_boundary_cast ===
class InputFieldConsolidationViolationLengthBoundaryCast {
	int alpha;
	int n123456789012 = (int) 123456789.0; // violation: Fields 'n123456789012' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_char_escape ===
class InputFieldConsolidationViolationLengthBoundaryCharEscape {
	char alpha;
	char n12345678901234567890123456 = 'a'; // violation: Fields 'n12345678901234567890123456' and 'alpha' (type 'char') must be declared on one line.
}
// === end ===

// === case: length_boundary_comment_counted ===
class InputFieldConsolidationViolationLengthBoundaryCommentCounted {
	int alpha;
	int n1234567890123456 = 1 /* c */ + 2; // violation: Fields 'n1234567890123456' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_diamond ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputFieldConsolidationViolationLengthBoundaryDiamond {
	List<String> first;
	List<String> n123456789012 = new ArrayList<>(); // violation: Fields 'n123456789012' and 'first' (type 'List<String>') must be declared on one line.
}
// === end ===

// === case: length_boundary_first_declaration ===
class InputFieldConsolidationViolationLengthBoundaryFirstDeclaration {
	String s = "123456789012345678901234567";
	String t; // violation: Fields 't' and 's' (type 'String') must be declared on one line.
}
// === end ===

// === case: length_boundary_hex_literal ===
class InputFieldConsolidationViolationLengthBoundaryHexLiteral {
	int alpha;
	int n1234567890123456789 = 0xFF_FF_FF; // violation: Fields 'n1234567890123456789' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_lambda ===
class InputFieldConsolidationViolationLengthBoundaryLambda {
	Runnable first;
	Runnable r = () -> System.out.println("h"); // violation: Fields 'r' and 'first' (type 'Runnable') must be declared on one line.
}
// === end ===

// === case: length_boundary_leading_comment_counted ===
class InputFieldConsolidationViolationLengthBoundaryLeadingCommentCounted {
	int alpha;
	int n12345678901234567890 = /* c */ 1; // violation: Fields 'n12345678901234567890' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_long_name ===
class InputFieldConsolidationViolationLengthBoundaryLongName {
	int alpha;
	int n1234567890123456789012345678 = 1; // violation: Fields 'n1234567890123456789012345678' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_method_call ===
class InputFieldConsolidationViolationLengthBoundaryMethodCall {
	String first;
	String s = String.valueOf(123456789012L); // violation: Fields 's' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: length_boundary_method_reference ===
class InputFieldConsolidationViolationLengthBoundaryMethodReference {
	Runnable first;
	Runnable printerRefs = System.out::println; // violation: Fields 'printerRefs' and 'first' (type 'Runnable') must be declared on one line.
}
// === end ===

// === case: length_boundary_new_with_arguments ===
class InputFieldConsolidationViolationLengthBoundaryNewWithArguments {
	Object first;
	Object o = new StringBuilder("12345678"); // violation: Fields 'o' and 'first' (type 'Object') must be declared on one line.
}
// === end ===

// === case: length_boundary_no_initializer_long_name ===
class InputFieldConsolidationViolationLengthBoundaryNoInitializerLongName {
	int alpha;
	int n123456789012345678901234567890; // violation: Fields 'n123456789012345678901234567890' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_numeric_suffix ===
class InputFieldConsolidationViolationLengthBoundaryNumericSuffix {
	long alpha;
	long n123456789012345 = 9_999_999_999L; // violation: Fields 'n123456789012345' and 'alpha' (type 'long') must be declared on one line.
}
// === end ===

// === case: length_boundary_one_char_name ===
class InputFieldConsolidationViolationLengthBoundaryOneCharName {
	String first;
	String s = "123456789012345678901234567"; // violation: Fields 's' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: length_boundary_qualified_constant ===
class InputFieldConsolidationViolationLengthBoundaryQualifiedConstant {
	int alpha;
	int n1234567890 = Thread.MAX_PRIORITY; // violation: Fields 'n1234567890' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_single_line_anonymous_class ===
class InputFieldConsolidationViolationLengthBoundarySingleLineAnonymousClass {
	final Object first = new Object() {};
	final Object n12345678901234 = new Object() {}; // violation: Fields 'n12345678901234' and 'first' (type 'Object') must be declared on one line.
}
// === end ===

// === case: length_boundary_split_value_joined ===
class InputFieldConsolidationViolationLengthBoundarySplitValueJoined {
	String first;
	String s = "123456789012345678901" // violation: Fields 's' and 'first' (type 'String') must be declared on one line.
			+ "x";
}
// === end ===

// === case: length_boundary_split_value_tight_join ===
class InputFieldConsolidationViolationLengthBoundarySplitValueTightJoin {
	String first;
	String b = "12345678901234567890" // violation: Fields 'b' and 'first' (type 'String') must be declared on one line.
			.trim();
}
// === end ===

// === case: length_boundary_string_escapes ===
class InputFieldConsolidationViolationLengthBoundaryStringEscapes {
	String first;
	String s = "\n\n\n\n\n\n\n\n\n\n\n\n\nx"; // violation: Fields 's' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: length_boundary_supplementary_code_points ===
class InputFieldConsolidationViolationLengthBoundarySupplementaryCodePoints {
	String first;
	String s = "𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥"; // violation: Fields 's' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: length_boundary_ternary ===
class InputFieldConsolidationViolationLengthBoundaryTernary {
	int alpha;
	int n12 = 1 > 0 ? 1_000_000 : 999_999; // violation: Fields 'n12' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_type_witness ===
// imports: java.util.List
class InputFieldConsolidationViolationLengthBoundaryTypeWitness {
	List<Integer> first;
	List<Integer> n1234567 = List.<Integer>of(1, 2); // violation: Fields 'n1234567' and 'first' (type 'List<Integer>') must be declared on one line.
}
// === end ===

// === case: length_boundary_underscores ===
class InputFieldConsolidationViolationLengthBoundaryUnderscores {
	int alpha;
	int n12345678901234 = 100_000 + 1_000; // violation: Fields 'n12345678901234' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: length_boundary_whitespace_around_equals ===
class InputFieldConsolidationViolationLengthBoundaryWhitespaceAroundEquals {
	int alpha;
	int n1234567890123456789012345678   =   1; // violation: Fields 'n1234567890123456789012345678' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_one_line_merges ===
class InputFieldConsolidationViolationLineCountDirectiveOneLineMerges {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int alpha = 1;
	int beta = 2;
	int gamma = 3; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_window_ending_at_first_of_run_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowEndingAtFirstOfRunSkips {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	int alpha = 1;
	int beta = 2;
	int gamma = 3; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_window_from_below_misses_run_merges ===
class InputFieldConsolidationViolationLineCountDirectiveWindowFromBelowMissesRunMerges {
	int alpha = 1;
	int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	long other;
	String note; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_window_from_below_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowFromBelowSkips {
	int alpha = 1;
	int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	long other; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_window_on_semicolon_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowOnSemicolonLineSkips {
	int alpha = 1;
	int beta = // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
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
	int gamma = 3; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_window_reaching_last_of_run_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveWindowReachingLastOfRunSkips {
	int beta = 2;
	long other; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int gamma = 3; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_zero_count_above_run_merges ===
class InputFieldConsolidationViolationLineCountDirectiveZeroCountAboveRunMerges {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES
	long other;
	int alpha = 1;
	int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: line_count_directive_zero_count_on_run_line_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationLineCountDirectiveZeroCountOnRunLineSkips {
	int alpha = 1;
	int beta = 2; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: local_class_fields_merge ===
class InputFieldConsolidationViolationLocalClassFieldsMerge {
	void m() {
		class Local {
			int alpha;
			int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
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
	byte alphaByte;
	byte betaByte; // violation: Fields 'betaByte' and 'alphaByte' (type 'byte') must be declared on one line.
	char alphaChar;
	char betaChar; // violation: Fields 'betaChar' and 'alphaChar' (type 'char') must be declared on one line.
	double alphaDouble;
	double betaDouble; // violation: Fields 'betaDouble' and 'alphaDouble' (type 'double') must be declared on one line.
	float alphaFloat;
	float betaFloat; // violation: Fields 'betaFloat' and 'alphaFloat' (type 'float') must be declared on one line.
	short alphaShort;
	short betaShort; // violation: Fields 'betaShort' and 'alphaShort' (type 'short') must be declared on one line.
}

class InputFieldConsolidationViolationParamOrder {
	@Multi(a = 1, b = 2)
	int alpha;
	@Multi(b = 2, a = 1)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: merge_above_mixed_array_declaration ===
class InputFieldConsolidationViolationMergeAboveMixedArray {
	int alpha;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
	int zebra, beta[];
}
// === end ===

// === case: modifier_order_variant_match ===
class InputFieldConsolidationViolationModifierOrderVariantMatch {
	private static int alpha;
	static private int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: moved_comment_closing_on_a_line_that_stays_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationMovedCommentClosingOnALineThatStaysSkips {
	int alpha;
	int beta; /* c // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	*/ long zulu;
}
// === end ===

// === case: moved_comment_from_other_field_closing_on_later_line_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentFromOtherFieldClosingOnLaterLineMovesVerbatim {
	int alpha;
	long zulu; /* c
	*/ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: moved_comment_from_other_field_spanning_several_lines_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentFromOtherFieldSpanningSeveralLinesMovesVerbatim {
	int alpha;
	long zulu; /* c

	*/ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: moved_comment_repeated_inside_later_initializer_kept_twice ===
class InputFieldConsolidationViolationMovedCommentRepeatedInsideLaterInitializerKeptTwice {
	int alpha;
	int beta; /* x */ // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma = /* x */ 1; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: moved_comment_spanning_a_blank_line_between_later_declarations_moves_verbatim ===
class InputFieldConsolidationViolationMovedCommentSpanningABlankLineBetweenLaterDeclarationsMovesVerbatim {
	int prevName;
	int alpha; /* c // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.

	*/ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: multiline_generic_prev_field_wraps ===
// imports: java.util.Map
class InputFieldConsolidationViolationMultilineGenericPrevWraps {
	Map<String,
			Integer> alpha;
	Map<String, Integer> beta; // violation: Fields 'beta' and 'alpha' (type 'Map<String,Integer>') must be declared on one line.
}
// === end ===

// === case: multiline_generic_violation_field_wraps ===
// imports: java.util.Map
class InputFieldConsolidationViolationMultilineGenericViolationWraps {
	Map<String, Integer> alpha;
	Map<String,
			Integer> beta; // violation: Fields 'beta' and 'alpha' (type 'Map<String,Integer>') must be declared on one line.
}
// === end ===

// === case: named_nested_annotation ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationNamedNestedAnnotation {
	@Container(value = @Inner)
	int alpha;
	@Container(value = @Inner)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: nested_annotation ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationNestedAnnotation {
	@Container(@Inner)
	int alpha;
	@Container(@Inner)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: nested_generic ===
// imports: java.util.List
// imports: java.util.Map
class InputFieldConsolidationViolationNestedGeneric {
	Map<String, List<Integer>> alphaMap;
	Map<String, List<Integer>> betaMap; // violation: Fields 'betaMap' and 'alphaMap' (type 'Map<String,List<Integer>>') must be declared on one line.
}
// === end ===

// === case: nested_qualified_annotation_match ===
class InputFieldConsolidationViolationNestedQualifiedAnnotationMatch {
	@Container(@first.Inner)
	int alpha;
	@Container(@first.Inner)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_adjacent_across_other_type_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossOtherTypeMerges {
	int alpha;
	String label;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_adjacent_across_other_visibility_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossOtherVisibilityMerges {
	private int alpha;
	public int beta;
	private int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_adjacent_across_volatile_merges ===
class InputFieldConsolidationViolationNonAdjacentAcrossVolatileMerges {
	int alpha;
	volatile int beta;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_constant_anonymous_body_in_interface_fields_merge ===
interface InputFieldConsolidationViolationNonConstantAnonymousBodyInInterfaceFieldsMerge {
	Object HOLDER = new Object() {
		final int alpha = 1;
		final int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	};
}
// === end ===

// === case: non_constant_blank_static_final_multi_name_merges ===
class InputFieldConsolidationViolationNonConstantBlankStaticFinalMultiNameMerges {
	static final int beta, delta;
	static final int gamma; // violation: Fields 'gamma' and 'delta' (type 'int') must be declared on one line.

	static {
		beta = 1;
		delta = 2;
		gamma = 3;
	}
}
// === end ===

// === case: non_constant_class_fields_like_interface_constants_merge ===
class InputFieldConsolidationViolationNonConstantClassFieldsLikeInterfaceConstantsMerge {
	int ALPHA = 1;
	int BETA = 2; // violation: Fields 'BETA' and 'ALPHA' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_constant_class_nested_in_interface_fields_merge ===
interface InputFieldConsolidationViolationNonConstantClassNestedInInterfaceFieldsMerge {
	class Impl {
		int alpha = 1;
		int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: non_constant_enum_instance_finals_merge ===
enum InputFieldConsolidationViolationNonConstantEnumInstanceFinalsMerge {
	ONE;

	final int alpha = 1;
	final int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_constant_record_static_with_values_merge ===
record InputFieldConsolidationViolationNonConstantRecordStaticWithValuesMerge(int x) {
	static int alpha = 1;
	static int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_constant_static_final_without_value_merges ===
class InputFieldConsolidationViolationNonConstantStaticFinalWithoutValueMerges {
	static final int alpha;
	static final int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.

	static {
		alpha = 1;
		beta = 2;
	}
}
// === end ===

// === case: non_constant_static_objects_merge ===
class InputFieldConsolidationViolationNonConstantStaticObjectsMerge {
	static Object lock = new Object();
	static Object other = new Object(); // violation: Fields 'other' and 'lock' (type 'Object') must be declared on one line.
}
// === end ===

// === case: non_constant_static_transient_with_values_merge ===
class InputFieldConsolidationViolationNonConstantStaticTransientWithValuesMerge {
	private static transient int alpha = 1;
	private static transient int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: non_constant_static_with_values_merge ===
class InputFieldConsolidationViolationNonConstantStaticWithValuesMerge {
	static int alpha = 1;
	static int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: parameterized_qualifier_match ===
class InputFieldConsolidationViolationParameterizedQualifierMatch {
	L<String>.Inner<Integer> alpha;
	L<String>.Inner<Integer> beta; // violation: Fields 'beta' and 'alpha' (type 'L<String>.Inner<Integer>') must be declared on one line.
}
// === end ===

// === case: parameterized_qualifier_nested_match ===
class InputFieldConsolidationViolationParameterizedQualifierNestedMatch {
	L<String>.Inner<Integer>.Leaf alpha;
	L<String>.Inner<Integer>.Leaf beta; // violation: Fields 'beta' and 'alpha' (type 'L<String>.Inner<Integer>.Leaf') must be declared on one line.
}
// === end ===

// === case: paramless_annotation ===
class InputFieldConsolidationViolationParamlessAnnotation {
	@Deprecated
	int alpha;
	@Deprecated
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: paramless_variant ===
class InputFieldConsolidationViolationParamlessVariant {
	@Deprecated
	int alpha;
	@Deprecated()
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_cycle_with_dependency_keeps_source_order ===
class InputFieldConsolidationViolationPinCycleWithDependencyKeepsSourceOrder {
	private int total = size();
	private int size = 3; // violation: Fields 'size' and 'total' (type 'int') must be declared on one line.

	private int size() {
		return 0;
	}
}
// === end ===

// === case: pin_inert_joiner_sorting_above_unpinned_run_start_merges ===
class InputFieldConsolidationViolationPinInertJoinerSortingAboveUnpinnedRunStartMerges {
	private int max = Integer.parseInt("2");
	private int alpha; // violation: Fields 'alpha' and 'max' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_inert_joiner_sorting_after_pinned_run_start_merges ===
class InputFieldConsolidationViolationPinInertJoinerSortingAfterPinnedRunStartMerges {
	private String report = String.join("..", "a");
	private int alpha = Integer.parseInt("1");
	private int max; // violation: Fields 'max' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_inert_past_runs_merges ===
class InputFieldConsolidationViolationPinInertPastRunsMerges {
	private int base;
	private String report = String.join("..", "a", "b");
	private int max; // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_inert_runs_sorts ===
class InputFieldConsolidationViolationPinInertRunsSorts {
	private int zeta;
	private int alpha = Integer.parseInt("1"); // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_literal_between_merges ===
class InputFieldConsolidationViolationPinLiteralBetweenMerges {
	private int base = 1;
	private String label = "none";
	private int max = 3; // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_literal_runs_merges_in_source_order ===
class InputFieldConsolidationViolationPinLiteralRunsMergesInSourceOrder {
	private int zeta = 2;
	private int alpha = Integer.parseInt("1"); // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_other_group_runs_between_merges ===
class InputFieldConsolidationViolationPinOtherGroupRunsBetweenMerges {
	private int base = 1;
	private static int counter = Integer.parseInt("1");
	private int max = 2; // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_post_increment_merges_in_source_order ===
class InputFieldConsolidationViolationPinPostIncrementMergesInSourceOrder {
	private static int next;
	static int typeText = next++;
	static int typeImage = next++; // violation: Fields 'typeImage' and 'typeText' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_prefix_increment_merges_in_source_order ===
class InputFieldConsolidationViolationPinPrefixIncrementMergesInSourceOrder {
	private static int issued;

	private final int number = ++issued;
	private final int checksum = issued * 31; // violation: Fields 'checksum' and 'number' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_runs_ahead_of_run_start_merges ===
class InputFieldConsolidationViolationPinRunsAheadOfRunStartMerges {
	private String report = String.join("..", "a");
	private int base = 1;
	private int max = 2; // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_runs_literal_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsLiteralMergesInSourceOrder {
	private int zeta = Integer.parseInt("1");
	private int alpha = 2; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: pin_runs_own_member_then_literal_between_merges ===
class InputFieldConsolidationViolationPinRunsOwnMemberThenLiteralBetweenMerges {
	private int zeta = Integer.parseInt("1");
	private int mid = Integer.parseInt("2"); // violation: Fields 'mid' and 'zeta' (type 'int') must be declared on one line.
	private String label = "x";
	private int alpha = Integer.parseInt("3");
}
// === end ===

// === case: pin_runs_past_inert_merges_in_source_order ===
class InputFieldConsolidationViolationPinRunsPastInertMergesInSourceOrder {
	private int base = Integer.parseInt("1");
	private String label;
	private int max = Integer.parseInt("2"); // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===