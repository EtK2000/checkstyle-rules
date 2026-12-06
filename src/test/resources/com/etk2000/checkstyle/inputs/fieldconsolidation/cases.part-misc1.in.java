package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: after_multi_var ===
class InputFieldConsolidationViolationAfterMultiVar {
	int a, b;
	int c; // violation: Fields 'c' and 'b' (type 'int') must be declared on one line.
}
// === end ===

// === case: annotated_dimension_after_generic_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationAnnotatedDimensionAfterGenericMatch {
	List<String> @ViolationTypeAnn [] alpha;
	List<String> @ViolationTypeAnn [] beta; // violation: Fields 'beta' and 'alpha' (type 'List<String> @ViolationTypeAnn []') must be declared on one line.
}
// === end ===

// === case: annotated_dimension_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationAnnotatedDimensionMatch {
	String @ViolationTypeAnn [] alpha;
	String @ViolationTypeAnn [] beta; // violation: Fields 'beta' and 'alpha' (type 'String @ViolationTypeAnn []') must be declared on one line.
}
// === end ===

// === case: annotated_dimension_param_order_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface Multi {
	int a() default 0;

	int b() default 0;
}

class InputFieldConsolidationViolationAnnotatedDimensionParamOrderMatch {
	String @Multi(b = 2, a = 1) [] alpha;
	String @Multi(a = 1, b = 2) [] beta; // violation: Fields 'beta' and 'alpha' (type 'String @Multi(a=1,b=2) []') must be declared on one line.
}
// === end ===

// === case: annotated_lower_bound_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationAnnotatedLowerBoundMatch {
	List<? super @ViolationTypeAnn Number> alpha;
	List<? super @ViolationTypeAnn Number> beta; // violation: Fields 'beta' and 'alpha' (type 'List<? super @ViolationTypeAnn Number>') must be declared on one line.
}
// === end ===

// === case: annotated_multi_dimension_match ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationAnnotatedMultiDimensionMatch {
	String @ViolationTypeAnn [] @ViolationTypeAnn [] alpha;
	String @ViolationTypeAnn [] @ViolationTypeAnn [] beta; // violation: Fields 'beta' and 'alpha' (type 'String @ViolationTypeAnn [] @ViolationTypeAnn []') must be declared on one line.
}
// === end ===

// === case: annotated_upper_bound ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationAnnotatedBound {
	List<? extends @ViolationTypeAnn Number> alpha;
	List<? extends @ViolationTypeAnn Number> beta; // violation: Fields 'beta' and 'alpha' (type 'List<? extends @ViolationTypeAnn Number>') must be declared on one line.
}
// === end ===

// === case: annotation_line_trailing_comment_merges ===
class InputFieldConsolidationViolationAnnotationLineTrailingComment {
	@Deprecated
	int alpha;
	@Deprecated // kept for the legacy wire format
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: annotation_order_swapped ===
class InputFieldConsolidationViolationAnnotationOrder {
	@Deprecated
	@SuppressWarnings("unused")
	int alpha;
	@SuppressWarnings("unused")
	@Deprecated
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: annotation_value_whitespace_variant_match ===
@interface Multi {
	int a() default 0;

	int b() default 0;
}

class InputFieldConsolidationViolationAnnotationValueWhitespaceVariantMatch {
	@Multi(a = -1)
	int alpha;
	@Multi(a = - 1)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: anonymous_class ===
class InputFieldConsolidationViolationAnonymousClass {
	Runnable r = new Runnable() {
		int alpha;
		int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.

		@Override
		public void run() {
		}
	};
}
// === end ===

// === case: anonymous_class_initialized_fields ===
class InputFieldConsolidationViolationAnonymousClassInitializedFields {
	Runnable r = new Runnable() {
		int alpha = 1;
		int beta = 2; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.

		@Override
		public void run() {}
	};
}
// === end ===

// === case: array_type_both_c_style ===
class InputFieldConsolidationViolationArrayTypeBothCStyle {
	int alpha[];
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_both_c_style_merged_three_fields ===
class InputFieldConsolidationViolationArrayTypeBothCStyleMerged {
	int alpha[];
	int beta[], gamma[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_both_c_style_multidimensional ===
class InputFieldConsolidationViolationArrayTypeBothCStyleMultidim {
	int alpha[][];
	int beta[][]; // violation: Fields 'beta' and 'alpha' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_both_java_style ===
class InputFieldConsolidationViolationArrayTypeBothJavaStyle {
	int[] alpha;
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_both_java_style_multidimensional ===
class InputFieldConsolidationViolationArrayTypeBothJavaStyleMultidimensional {
	int[][] alpha;
	int[][] beta; // violation: Fields 'beta' and 'alpha' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_curr_only ===
class InputFieldConsolidationViolationArrayTypeCStyleCurrOnly {
	int[] alpha;
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_curr_only_multidimensional ===
class InputFieldConsolidationViolationArrayTypeCStyleCurrOnlyMultidim {
	int[][] alpha;
	int beta[][]; // violation: Fields 'beta' and 'alpha' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_curr_space_before_brackets ===
class InputFieldConsolidationViolationArrayTypeCStyleCurrSpaceBeforeBrackets {
	int alpha[];
	int beta [], gamma[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_generic_array_type_merges ===
// imports: java.util.List
class InputFieldConsolidationViolationArrayTypeCStylePrevGenericArrayType {
	List<String>[] alpha[];
	List<String>[][] beta; // violation: Fields 'beta' and 'alpha' (type 'List<String>[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_generic_type_merges ===
// imports: java.util.List
class InputFieldConsolidationViolationArrayTypeCStylePrevGenericType {
	List<String> alpha[];
	List<String>[] beta; // violation: Fields 'beta' and 'alpha' (type 'List<String>[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_java_style_curr ===
class InputFieldConsolidationViolationArrayTypeCStylePrevJavaStyleCurr {
	int alpha[];
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_java_style_curr_multidim ===
class InputFieldConsolidationViolationArrayTypeCStylePrevJavaStyleCurrMultidim {
	int alpha[][];
	int[][] beta; // violation: Fields 'beta' and 'alpha' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_multi_var ===
class InputFieldConsolidationViolationArrayTypeCStylePrevMultiVar {
	int alpha[], beta[];
	int gamma[]; // violation: Fields 'gamma' and 'beta' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_multi_var_multidimensional ===
class InputFieldConsolidationViolationArrayTypeCStylePrevMultiVarMultidim {
	int alpha[][], beta[][];
	int[][] gamma; // violation: Fields 'gamma' and 'beta' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_qualified_type_annotation_merges ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationArrayTypeCStylePrevQualifiedTypeAnnotation {
	java.lang.@ViolationTypeAnn String alpha[];
	java.lang.@ViolationTypeAnn String[] beta; // violation: Fields 'beta' and 'alpha' (type 'java.lang.@ViolationTypeAnn String[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_space_before_brackets ===
class InputFieldConsolidationViolationArrayTypeCStylePrevSpaceBeforeBrackets {
	int alpha [];
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_type_argument_annotation_merges ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationArrayTypeCStylePrevTypeArgumentAnnotation {
	List<@ViolationTypeAnn String> alpha[];
	List<@ViolationTypeAnn String>[] beta; // violation: Fields 'beta' and 'alpha' (type 'List<@ViolationTypeAnn String>[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_with_final_modifier ===
class InputFieldConsolidationViolationArrayTypeCStylePrevWithFinal {
	final int alpha[];
	final int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.

	InputFieldConsolidationViolationArrayTypeCStylePrevWithFinal(int[] alpha, int[] beta) {
		this.alpha = alpha;
		this.beta = beta;
	}
}
// === end ===

// === case: array_type_c_style_prev_with_modifier_annotation_type_dims_merges ===
class InputFieldConsolidationViolationArrayTypeCStylePrevWithModifierAnnotationTypeDims {
	@Deprecated int[] alpha[];
	@Deprecated int[][] beta; // violation: Fields 'beta' and 'alpha' (type 'int[][]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_with_tab_before_semicolon ===
class InputFieldConsolidationViolationArrayTypeCStylePrevWithTab {
	int alpha[]	;
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: array_type_c_style_prev_with_trailing_line_comment ===
class InputFieldConsolidationViolationArrayTypeCStylePrevWithTrailing {
	int alpha[]; // a note
	int beta[]; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: backward_scan_hits_text_block_annotation ===
class InputFieldConsolidationViolationTextBlockAnnotation {
	@SuppressWarnings("""
		x;
		""") String p;
	@SuppressWarnings("""
		x;
		""") String q; // violation: Fields 'q' and 'p' (type 'String') must be declared on one line.
}
// === end ===

// === case: blank_line_between_merges ===
class InputFieldConsolidationViolationBlankLineBetweenMerges {
	int alpha;

	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: blank_lines_around_other_type_field_kept ===
class InputFieldConsolidationViolationBlankLinesAroundOtherTypeFieldKept {
	int alpha;

	String label;

	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: boolean_primitive ===
class InputFieldConsolidationViolationBoolean {
	boolean active;
	boolean visible; // violation: Fields 'visible' and 'active' (type 'boolean') must be declared on one line.
}
// === end ===

// === case: both_lines_trailing_comment_merges ===
class InputFieldConsolidationViolationBothLinesTrailingComment {
	int alpha; // vertical extent
	int beta; // horizontal extent // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: c_style_brackets_on_line_after_name_merges ===
class InputFieldConsolidationViolationCStyleBracketsOnLineAfterNameMerges {
	int alpha
			[];
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_chain_moves_above_first_line ===
class InputFieldConsolidationViolationCarriedBlockCommentChainMovesAboveFirstLine {
	/* first
	 */ /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_code_ahead_nothing_to_move_merges ===
class InputFieldConsolidationViolationCarriedBlockCommentCodeAheadNothingToMoveMerges {
	static class Item {
	}

	char zulu = 'z'; /* legacy
	 */ Item alpha;
	Item beta; // violation: Fields 'beta' and 'alpha' (type 'Item') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_code_ahead_of_chain_skips ===
// skip-reason: cannot consolidate: the merged declaration opens inside a block comment that starts after other code, leaving the comments that have to move no line of their own above it
class InputFieldConsolidationViolationCarriedBlockCommentCodeAheadOfChainSkips {
	char zulu = 'z'; /* first
	 */ /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_code_ahead_skips ===
// skip-reason: cannot consolidate: the merged declaration opens inside a block comment that starts after other code, leaving the comments that have to move no line of their own above it
class InputFieldConsolidationViolationCarriedBlockCommentCodeAheadSkips {
	char zulu = 'z'; /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_code_inside_chain_skips ===
// skip-reason: cannot consolidate: the merged declaration opens inside a block comment that starts after other code, leaving the comments that have to move no line of their own above it
class InputFieldConsolidationViolationCarriedBlockCommentCodeInsideChainSkips {
	/* first
	 */ char zulu = 'z'; /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_comment_ahead_moves_above_line ===
class InputFieldConsolidationViolationCarriedBlockCommentCommentAheadMovesAboveLine {
	/* note */ /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_moves_above ===
class InputFieldConsolidationViolationCarriedBlockCommentMovesAbove {
	/* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_rebuilt_moves_above ===
class InputFieldConsolidationViolationCarriedBlockCommentRebuiltMovesAbove {
	/* legacy
	 */ int alpha[];
	int[] /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_supplementary_char_comment_ahead_moves_above_line ===
class InputFieldConsolidationViolationCarriedBlockCommentSupplementaryCharCommentAheadMovesAboveLine {
	/* 𝑥 */ /* legacy
	 */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: carried_block_comment_with_comment_after_moves_above ===
class InputFieldConsolidationViolationCarriedBlockCommentWithCommentAfterMovesAbove {
	/* legacy
	 */ /* kept */ int alpha;
	int /* moved */ beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: collapse_anonymous_class_one_line_body ===
class InputFieldConsolidationViolationCollapseAnonymousClassOneLineBody {
	Object alpha = new Object() {};
	Object beta = // violation: Fields 'beta' and 'alpha' (type 'Object') must be declared on one line.
			new Object() { int c; };
}
// === end ===

// === case: collapse_array_initializer ===
class InputFieldConsolidationViolationCollapseArrayInitializer {
	int[] alpha;
	int[] beta = { // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
			1, 2
	};
}
// === end ===

// === case: collapse_binary_operator ===
class InputFieldConsolidationViolationCollapseBinaryOperator {
	int alpha;
	int beta = 1 // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			+ 2;
}
// === end ===

// === case: collapse_binary_operator_break_after ===
class InputFieldConsolidationViolationCollapseBinaryOperatorBreakAfter {
	int alpha;
	int beta = 1 + // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			2;
}
// === end ===

// === case: collapse_block_lambda_on_one_line ===
class InputFieldConsolidationViolationCollapseBlockLambdaOnOneLine {
	Runnable alpha;
	Runnable beta = // violation: Fields 'beta' and 'alpha' (type 'Runnable') must be declared on one line.
			() -> { System.gc(); };
}
// === end ===

// === case: collapse_both_declarations ===
class InputFieldConsolidationViolationCollapseBothDeclarations {
	int alpha =
			1;
	int beta = // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			2;
}
// === end ===

// === case: collapse_c_style_brackets_first_declaration ===
class InputFieldConsolidationViolationCollapseCStyleBracketsFirstDeclaration {
	int alpha[] =
			{1};
	int[] beta; // violation: Fields 'beta' and 'alpha' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: collapse_chained_call ===
class InputFieldConsolidationViolationCollapseChainedCall {
	String alpha;
	String beta = "60" // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
			.trim();
}
// === end ===

// === case: collapse_empty_lambda_block ===
class InputFieldConsolidationViolationCollapseEmptyLambdaBlock {
	Runnable alpha;
	Runnable beta = () -> { // violation: Fields 'beta' and 'alpha' (type 'Runnable') must be declared on one line.
	};
}
// === end ===

// === case: collapse_first_declaration_sorted_after_later ===
class InputFieldConsolidationViolationCollapseFirstDeclarationSortedAfterLater {
	int zeta =
			1;
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: collapse_later_declaration_sorted_first ===
class InputFieldConsolidationViolationCollapseLaterDeclarationSortedFirst {
	int zeta;
	int alpha = // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
			1;
}
// === end ===

// === case: collapse_split_after_equals_first_declaration ===
class InputFieldConsolidationViolationCollapseSplitAfterEqualsFirstDeclaration {
	int alpha =
			12;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: collapse_split_after_equals_later_declaration ===
class InputFieldConsolidationViolationCollapseSplitAfterEqualsLaterDeclaration {
	int alpha;
	int beta = // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			12;
}
// === end ===

// === case: collapse_supplementary_char_name_split_after_equals ===
class InputFieldConsolidationViolationCollapseSupplementaryCharNameSplitAfterEquals {
	int alpha;
	int b𝑥 = // violation: Fields 'b𝑥' and 'alpha' (type 'int') must be declared on one line.
			5;
}
// === end ===

// === case: collapse_switch_on_one_line ===
class InputFieldConsolidationViolationCollapseSwitchOnOneLine {
	int a;
	int b = // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
			switch (a) { default -> 1; };
}
// === end ===

// === case: collapse_ternary ===
class InputFieldConsolidationViolationCollapseTernary {
	int alpha;
	int beta = 1 > 0 // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			? 1
			: 2;
}
// === end ===

// === case: comma_merge_through_annotation_array_arg ===
@interface ArrayParam {
	int[] value();
}

class InputFieldConsolidationViolationNamedArrayParam {
	@ArrayParam({1, 2})
	int alpha;
	@ArrayParam({1, 2})
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: comma_merge_through_annotation_named_params ===
@interface Multi {
	int a() default 0;

	int b() default 0;
}

class InputFieldConsolidationViolationNamedParams {
	@Multi(a = 1, b = 2)
	int alpha;
	@Multi(a = 1, b = 2)
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: comma_merge_through_explicit_value_array ===
@interface ArrayParam {
	int[] value();
}

class InputFieldConsolidationViolationExplicitValueArray {
	@ArrayParam(value = {1, 2})
	int alpha;
	@ArrayParam(value = {1, 2})
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: comma_merge_through_paren_annotation_array_value ===
class InputFieldConsolidationViolationComplexParam {
	@SuppressWarnings({"unused", "all"})
	int alpha;
	@SuppressWarnings({"unused", "all"})
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: comment_inside_rebuilt_first_initializer_sorted_after_initialized_stays_in_place ===
class InputFieldConsolidationViolationCommentInsideRebuiltFirstInitializerSortedAfterInitializedStaysInPlace {
	int zeta = /* note */ 1;
	int alpha = 2; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: comment_line_inside_later_declaration_moves ===
class InputFieldConsolidationViolationCommentLineInsideLaterDeclarationMoves {
	@Deprecated
	int alpha;
	@Deprecated
	// why
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: compound_array_match ===
class InputFieldConsolidationViolationCompoundArray {
	String[][] alpha;
	String[] beta[]; // violation: Fields 'beta' and 'alpha' (type 'String[][]') must be declared on one line.
}
// === end ===

// === case: constant_between_blank_lines_merges_past ===
class InputFieldConsolidationViolationConstantBetweenBlankLinesMergesPast {
	static int alpha;

	static final int LIMIT = 5;

	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: constant_between_blank_static_finals_merges_past ===
class InputFieldConsolidationViolationConstantBetweenBlankStaticFinalsMergesPast {
	static final int ALPHA;
	static final int LIMIT = 5;
	static final int GAMMA; // violation: Fields 'GAMMA' and 'ALPHA' (type 'int') must be declared on one line.

	static {
		ALPHA = 1;
		GAMMA = 2;
	}
}
// === end ===

// === case: constant_between_statics_merges_past ===
class InputFieldConsolidationViolationConstantBetweenStaticsMergesPast {
	static int alpha;
	static final int LIMIT = 5;
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: constant_interleaved_with_run_stays_apart ===
class InputFieldConsolidationViolationConstantInterleavedWithRunStaysApart {
	static int alpha;
	static final int A = 1;
	static int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	static final int B = 2;
}
// === end ===

// === case: constant_reading_earlier_run_member_merges_past ===
class InputFieldConsolidationViolationConstantReadingEarlierRunMemberMergesPast {
	static int alpha = 1;
	static final int LIMIT = alpha + 1;
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: constant_running_code_inert_neighbour_merges_past ===
class InputFieldConsolidationViolationConstantRunningCodeInertNeighbourMergesPast {
	static int alpha = 1;
	static final int LIMIT = Integer.parseInt("5");
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: constant_split_between_statics_merges_past ===
class InputFieldConsolidationViolationConstantSplitBetweenStaticsMergesPast {
	static int alpha;
	static final int LIMIT =
			5;
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: constant_with_trailing_directive_between_merges_past ===
class InputFieldConsolidationViolationConstantWithTrailingDirectiveBetweenMergesPast {
	static int alpha;
	static final int LIMIT = 5; // NOSONAR
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: continuation_at_declaration_indent_merges ===
class InputFieldConsolidationViolationContinuationAtDeclarationIndentMerges {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	gamma;
}
// === end ===

// === case: continuation_comment_between_names_no_semicolon_merges ===
class InputFieldConsolidationViolationContinuationCommentBetweenNamesNoSemicolonMerges {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma, /* x */ delta,
			epsilon;
}
// === end ===

// === case: continuation_inside_carried_block_comment_moves_verbatim ===
class InputFieldConsolidationViolationContinuationInsideCarriedBlockComment {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			beta, /* note
			more text
			*/ gamma;
}
// === end ===

// === case: continuation_line_comment_after_trailing_comma_merges ===
class InputFieldConsolidationViolationContinuationLineCommentAfterTrailingCommaMerges {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma, // x
			delta;
}
// === end ===

// === case: continuation_line_comment_before_last_name ===
class InputFieldConsolidationViolationContinuationLineCommentBeforeLastName {
	int a;
	int b, // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
			c, /* x */ d;
}
// === end ===

// === case: continuation_line_comment_before_semicolon ===
class InputFieldConsolidationViolationContinuationLineCommentBeforeSemicolon {
	int a;
	int b, // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
			c /* x */;
}
// === end ===

// === case: continuation_space_indent_one_past_declaration_merges ===
class InputFieldConsolidationViolationContinuationSpaceIndentOnePastDeclarationMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
     beta;
}
// === end ===

// === case: continuation_space_indent_ties_declaration_merges ===
class InputFieldConsolidationViolationContinuationSpaceIndentTiesDeclarationMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
    beta;
}
// === end ===

// === case: continuation_with_block_comment_line_merges ===
class InputFieldConsolidationViolationContinuationWithBlockCommentLineMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			/* single-line block comment */
			beta;
}
// === end ===

// === case: continuation_with_comment_line_after_collected_name_merges ===
class InputFieldConsolidationViolationContinuationWithCommentLineAfterCollectedNameMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			beta,
			// comment about gamma
			gamma;
}
// === end ===

// === case: continuation_with_comment_line_merges ===
class InputFieldConsolidationViolationContinuationWithCommentLineMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			// comment about beta
			beta;
}
// === end ===

// === case: continuation_with_javadoc_line_merges ===
class InputFieldConsolidationViolationContinuationWithJavadocLineMerges {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			/** Javadoc for beta */
			beta;
}
// === end ===

// === case: continuation_with_line_and_multi_line_comments_moves_both ===
class InputFieldConsolidationViolationContinuationWithLineAndMultiLineCommentsMovesBoth {
	int prevName;
	int alpha, // first // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			/* second
			 */ beta;
}
// === end ===

// === case: continuation_with_multi_line_block_comment_moves_verbatim ===
class InputFieldConsolidationViolationContinuationWithMultiLineBlockCommentMovesVerbatim {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			/*
			 * multi-line comment
			 */
			beta;
}
// === end ===

// === case: continuation_with_multi_line_directive_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationContinuationWithMultiLineDirectiveSkips {
	int alpha;
	int beta, // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			/* NOSONAR
			 */ gamma;
}
// === end ===

// === case: continuation_with_multi_line_javadoc_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationContinuationWithMultiLineJavadocSkips {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			/**
			 * Javadoc for beta
			 */
			beta;
}
// === end ===

// === case: dependency_ahead_of_run_start_merges ===
class InputFieldConsolidationViolationDependencyAheadOfRunStartMerges {
	String label = "v";
	int base;
	int max = label.length(); // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: dependency_crossing_starts_new_run ===
class InputFieldConsolidationViolationDependencyCrossingStartsNewRun {
	int alpha = 1;
	String label = "v" + alpha;
	int beta = label.length();
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: dependency_on_merged_member_between_merges ===
class InputFieldConsolidationViolationDependencyOnMergedMemberBetweenMerges {
	int alpha;
	int beta = 1; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	String label;
	int gamma = beta; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: enum_constant_body_fields ===
enum InputFieldConsolidationViolationEnumConstantBody {
	A {
		int alpha;
		int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: enum_trailing_comma_before_fields ===
enum InputFieldConsolidationViolationEnumTrailingComma {
	A,
	B,;

	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: enum_with_fields ===
enum InputFieldConsolidationViolationEnum {
	A,
	B;

	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: final_fields ===
class InputFieldConsolidationViolationFinal {
	final int alpha;
	final int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.

	InputFieldConsolidationViolationFinal(int alpha, int beta) {
		this.alpha = alpha;
		this.beta = beta;
	}
}
// === end ===