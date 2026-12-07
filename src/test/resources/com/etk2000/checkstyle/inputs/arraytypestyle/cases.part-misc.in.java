package com.etk2000.checkstyle.inputs.arraytypestyle;

// === case: block_comment_after_brackets_multi_var_next_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleBlockCommentAfterBracketsMultiVarNextLineSliceViolation {
	int x[] /* c // violation: Array brackets must be on the type, not after 'x'.
	*/, y;
}
// === end ===

// === case: block_comment_before_modifier ===
@SuppressWarnings("unused")
class InputArrayTypeStyleBlockCommentBeforeModifierSliceViolation {
	/* doc */ final int x[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: block_comment_containing_open_paren_before_bracket ===
@SuppressWarnings("unused")
class InputArrayTypeStyleBlockCommentContainingOpenParenBeforeBracketSliceViolation {
	/* ( */ int x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: bounded_wildcard_c_style ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleBoundedWildcardCStyleSliceViolation {
	List<? super Integer> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: char_literal_comma_in_multi_var_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleCharLiteralCommaInMultiVarInitSliceViolation {
	void m(char c, char a, char b) {
		final char x[] = {(c == ',' ? a : b)}, y = 'z'; // violation: Array brackets must be on the type, not after 'x'.
	}
}
// === end ===

// === case: char_literal_escaped_quote_multi_var ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleCharLiteralEscapedQuoteMultiVarSliceViolation {
	char x[] = {'\''}, y = 'z'; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: char_literal_with_paren_in_annotation_param ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCharLiteralWithParenInAnnotationParamSliceViolation {
	@interface A {
		char value();
	}

	int m(@A('(') int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: close_paren_in_char_literal_on_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCloseParenInCharLiteralOnMethodReturnSliceViolation {
	@interface A {
		char value();
	}

	int m(@A(')') int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: close_paren_in_string_literal_on_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCloseParenInStringLiteralOnMethodReturnSliceViolation {
	@interface A {
		String value();
	}

	int m(@A(")") int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: comma_after_brackets_in_variable_decl ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleCommaAfterBracketsInVariableDeclSliceViolation {
	int x[], y; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comma_in_trailing_line_comment_does_not_block ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCommaInTrailingLineCommentDoesNotBlockSliceViolation {
	int x[] = {1}; // hello, world // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comment_after_bracket_before_assignment ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentAfterBracketBeforeAssignmentSliceViolation {
	int x[] /* note */ = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comment_between_comma_and_ident_multi_var ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentBetweenCommaAndIdentMultiVarSliceViolation {
	void m(int[] a) {
		final int i = 0, /* note */ x[] = a; // violation: Array brackets must be on the type, not after 'x'.
	}
}
// === end ===

// === case: comment_between_ident_and_bracket ===
// skip-reason: cannot move the brackets: a comment sits between the name and the brackets
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentBetweenIdentAndBracketSliceViolation {
	int x /* note */ []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comment_spans_lines_before_bracket_line ===
// skip-reason: cannot move the brackets: a block comment between the type and them spans lines
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentSpansLinesBeforeBracketLineSliceViolation {
	int x /* a
			b */
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comment_spans_lines_between_method_name_and_params ===
// skip-reason: cannot move the brackets: a block comment between the type and them spans lines
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentSpansLinesBetweenMethodNameAndParamsSliceViolation {
	int method /* a
			b */ ()[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: comment_spans_lines_between_method_name_and_params_multi_line ===
// skip-reason: cannot move the brackets: a block comment between the type and them spans lines
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentSpansLinesBetweenMethodNameAndParamsMultiLineSliceViolation {
	int method /* a
			b */ ()
			[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: comment_spans_lines_between_name_and_brackets ===
// skip-reason: cannot move the brackets: a block comment between the type and them spans lines
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentSpansLinesBetweenNameAndBracketsSliceViolation {
	int x /* a
			b */ []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: comment_spans_lines_between_type_and_name ===
// skip-reason: cannot move the brackets: a block comment between the type and them spans lines
@SuppressWarnings("unused")
class InputArrayTypeStyleCommentSpansLinesBetweenTypeAndNameSliceViolation {
	int /* a
			b */ x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: compound_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCompoundCStyleSliceViolation {
	int x[][]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: compound_local ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCompoundLocalSliceViolation {
	void compoundLocal() {
		final int lc[][] = {{1}}; // violation: Array brackets must be on the type, not after 'lc'.
		lc[0][0] = 1;
	}
}
// === end ===

// === case: ctor_param ===
@SuppressWarnings("unused")
class InputArrayTypeStyleCtorParamSliceViolation {
	InputArrayTypeStyleCtorParamSliceViolation(int ctorParam[]) {} // violation: Array brackets must be on the type, not after 'ctorParam'.
}
// === end ===

// === case: declaration_continues_block_comment_spans_lines ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesBlockCommentSpansLinesSliceViolation {
	int x[] /* a // violation: Array brackets must be on the type, not after 'x'.
			b */ = {1};
}
// === end ===

// === case: declaration_continues_field_initializer ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesFieldInitializerSliceViolation {
	int x[] // violation: Array brackets must be on the type, not after 'x'.
			= {1};
}
// === end ===

// === case: declaration_continues_for_each ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesForEachSliceViolation {
	void m(int[][] grid) {
		for (int row[] // violation: Array brackets must be on the type, not after 'row'.
				: grid)
			row[0] = 1;
	}
}
// === end ===

// === case: declaration_continues_line_comment ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesLineCommentSliceViolation {
	int x[] // note // violation: Array brackets must be on the type, not after 'x'.
			= {1};
}
// === end ===

// === case: declaration_continues_method_brace_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesMethodBraceNextLineSliceViolation {
	int method()[] // violation: Array brackets must be on the type, not after 'method'.
	{
		return null;
	}
}
// === end ===

// === case: declaration_continues_method_throws_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesMethodThrowsNextLineSliceViolation {
	int method()[] // violation: Array brackets must be on the type, not after 'method'.
			throws IllegalStateException {
		return null;
	}
}
// === end ===

// === case: declaration_continues_second_pair_on_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesSecondPairOnNextLineSliceViolation {
	int x[] // violation: Array brackets must be on the type, not after 'x'.
			[];
}
// === end ===

// === case: escaped_apostrophe_in_char_literal ===
@SuppressWarnings("unused")
class InputArrayTypeStyleEscapedApostropheInCharLiteralSliceViolation {
	@interface A {
		char value();
	}

	int m(char c, @A('\'') int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: escaped_backslash_in_annotation_string_scans_correctly ===
@SuppressWarnings("unused")
class InputArrayTypeStyleEscapedBackslashInAnnotationStringScansCorrectlySliceViolation {
	@interface A {
		String value();
	}

	int m(@A("\\") int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: escaped_backslash_in_string_success_single_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleEscapedBackslashInStringSuccessSingleLineSliceViolation {
	String s[] = {"a\\b"}; // violation: Array brackets must be on the type, not after 's'.
}
// === end ===

// === case: escaped_quote_inside_annotation_string_scans_correctly ===
@SuppressWarnings("unused")
class InputArrayTypeStyleEscapedQuoteInsideAnnotationStringScansCorrectlySliceViolation {
	@interface A {
		String value();
	}

	int m(@A("\"") int x)[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: final_modifier ===
@SuppressWarnings("unused")
class InputArrayTypeStyleFinalModifierSliceViolation {
	final int x[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: for_each_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachCStyleSliceViolation {
	void m(int[][] grid) {
		for (int row[] : grid) // violation: Array brackets must be on the type, not after 'row'.
			row[0] = 1;
	}
}
// === end ===

// === case: for_each_compound ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachCompoundSliceViolation {
	void m(int[][][] cube) {
		for (int plane[][] : cube) // violation: Array brackets must be on the type, not after 'plane'.
			plane[0][0] = 1;
	}
}
// === end ===

// === case: for_each_method_not_treated_as_for_keyword ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachMethodNotTreatedAsForKeywordSliceViolation {
	void forEach(int x[]) {} // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: for_each_mixed_java_and_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachMixedJavaAndCStyleSliceViolation {
	void m(int[][][] cube) {
		for (int[] plane[] : cube) // violation: Array brackets must be on the type, not after 'plane'.
			plane[0][0] = 1;
	}
}
// === end ===

// === case: for_loop_multi_var ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleForLoopMultiVarSliceViolation {
	void m(int[] a, boolean cond) {
		for (int x[] = a, y = 1; cond; ++y) // violation: Array brackets must be on the type, not after 'x'.
			break;
	}
}
// === end ===

// === case: for_loop_single_var_fixed ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForLoopSingleVarFixedSliceViolation {
	void m(int[] a, int step) {
		for (int x[] = a; x.length < 10; step += 1) // violation: Array brackets must be on the type, not after 'x'.
			break;
	}
}
// === end ===

// === case: generic_method_multi_param_lambda ===
// imports: java.util.function.ObjIntConsumer
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaSliceViolation {
	ObjIntConsumer<int[]> b = (int a[], int y) -> {}; // violation: Array brackets must be on the type, not after 'a'.
}
// === end ===

// === case: generic_method_multi_param_lambda_c_style_on_last ===
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaCStyleOnLastSliceViolation {
	interface IntObjConsumer<T> {
		void accept(int first, T second);
	}

	IntObjConsumer<int[]> b = (int a, int y[]) -> {}; // violation: Array brackets must be on the type, not after 'y'.
}
// === end ===

// === case: generic_method_multi_param_lambda_c_style_on_middle ===
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaCStyleOnMiddleSliceViolation {
	interface TriConsumer<T> {
		void accept(int first, T second, int third);
	}

	TriConsumer<int[]> t = (int a, int b[], int c) -> {}; // violation: Array brackets must be on the type, not after 'b'.
}
// === end ===

// === case: generic_method_return_type ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodReturnTypeSliceViolation {
	List<String> m()[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: generic_return_nested_type_args ===
// imports: java.util.List
// imports: java.util.Map
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericReturnNestedTypeArgsSliceViolation {
	Map<String, List<Integer>> m()[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: generic_type_c_style ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericTypeCStyleSliceViolation {
	List<String> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: local_simple ===
@SuppressWarnings("unused")
class InputArrayTypeStyleLocalSimpleSliceViolation {
	void simpleLocal() {
		final int lb[] = {1}; // violation: Array brackets must be on the type, not after 'lb'.
		lb[0] = 0;
	}
}
// === end ===

// === case: main ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleViolation {
	void multiVarMixed() {
		final int gamma[] = {1}, delta = 0; // violation: Array brackets must be on the type, not after 'gamma'.
		gamma[0] = delta;
	}

	void multiVarMixedReversed() {
		final int epsilon = 0, zeta[] = {1}; // violation: Array brackets must be on the type, not after 'zeta'.
		zeta[0] = epsilon;
	}
}
// === end ===

// === case: method_compound_param ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodCompoundParamSliceViolation {
	void methodCompoundParam(int c[][]) { // violation: Array brackets must be on the type, not after 'c'.
		c[0][0] = 1;
	}
}
// === end ===

// === case: method_mixed_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodMixedReturnSliceViolation {
	int methodMixedReturn()[][] { // violation: Array brackets must be on the type, not after 'methodMixedReturn'.
		return null;
	}
}
// === end ===

// === case: method_multi_param_c_style_on_last ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodMultiParamCStyleOnLastSliceViolation {
	void m(int x, int y[]) {} // violation: Array brackets must be on the type, not after 'y'.
}
// === end ===

// === case: method_multi_param_c_style_on_middle ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodMultiParamCStyleOnMiddleSliceViolation {
	void m(int a, int b[], int c) {} // violation: Array brackets must be on the type, not after 'b'.
}
// === end ===

// === case: method_multi_param_comma_separated ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodMultiParamCommaSeparatedSliceViolation {
	void m(int a[], int b) {} // violation: Array brackets must be on the type, not after 'a'.
}
// === end ===

// === case: method_return_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodReturnCStyleSliceViolation {
	int methodReturnCStyle()[] { // violation: Array brackets must be on the type, not after 'methodReturnCStyle'.
		return null;
	}
}
// === end ===

// === case: method_return_type_abstract_semicolon ===
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMethodReturnTypeAbstractSemicolonSliceViolation {
	abstract int m()[]; // violation: Array brackets must be on the type, not after 'm'.
}
// === end ===

// === case: method_return_type_array_prefixed ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodReturnTypeArrayPrefixedSliceViolation {
	int[] m()[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: method_return_type_compound ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodReturnTypeCompoundSliceViolation {
	int method()[][] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: method_return_type_with_throws ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMethodReturnTypeWithThrowsSliceViolation {
	int method()[] throws Exception { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: mixed_declaration ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMixedDeclarationSliceViolation {
	void mixedDeclaration() {
		final int[] mx[] = {{1}}; // violation: Array brackets must be on the type, not after 'mx'.
		mx[0][0] = 1;
	}
}
// === end ===

// === case: mixed_java_and_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMixedJavaAndCStyleSliceViolation {
	int[] x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multiple_modifiers ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultipleModifiersSliceViolation {
	public static final int x[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multiple_type_args_c_style ===
// imports: java.util.Map
@SuppressWarnings("unused")
class InputArrayTypeStyleMultipleTypeArgsCStyleSliceViolation {
	Map<String, Integer> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: name_on_earlier_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleNameOnEarlierLineMethodReturnSliceViolation {
	int method
			()[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: name_on_earlier_line_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleNameOnEarlierLineMultiLineMethodReturnSliceViolation {
	int method
			()
			[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: nested_generic_c_style ===
// imports: java.util.List
// imports: java.util.Map
@SuppressWarnings("unused")
class InputArrayTypeStyleNestedGenericCStyleSliceViolation {
	Map<String, List<Integer>> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: no_code_before_blank_line_between ===
@SuppressWarnings("unused")
class InputArrayTypeStyleNoCodeBeforeBlankLineBetweenSliceViolation {
	int x

			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: no_code_before_line_comment_between ===
@SuppressWarnings("unused")
class InputArrayTypeStyleNoCodeBeforeLineCommentBetweenSliceViolation {
	int x
			// note
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: parameter_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleParameterCStyleSliceViolation {
	void m(int x[]) {} // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: params_span_lines_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleParamsSpanLinesMethodReturnSliceViolation {
	int method(
			int a
	)[] { // violation: Array brackets must be on the type, not after 'method'.
		return new int[a];
	}
}
// === end ===

// === case: params_span_lines_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleParamsSpanLinesMultiLineMethodReturnSliceViolation {
	int method(
			int a
	)
			[] { // violation: Array brackets must be on the type, not after 'method'.
		return new int[a];
	}
}
// === end ===

// === case: qualified_type_use_annotation_c_style ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@SuppressWarnings("unused")
class InputArrayTypeStyleQualifiedTypeUseAnnotationCStyleSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	static class Box {
		class Item {}
	}

	Box.@A Item x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: simple_c_style ===
class InputArrayTypeStyleSimpleCStyleSliceViolation {
	int field[]; // violation: Array brackets must be on the type, not after 'field'.
}
// === end ===

// === case: split_brackets_annotated_base_dimension ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleSplitBracketsAnnotatedBaseDimensionSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] x[ // violation: Array brackets must be on the type, not after 'x'.
			];
}
// === end ===

// === case: split_brackets_field ===
// skip-reason: cannot move the brackets: a [ and its ] are on different lines
@SuppressWarnings("unused")
class InputArrayTypeStyleSplitBracketsFieldSliceViolation {
	int x[ // violation: Array brackets must be on the type, not after 'x'.
			];
}
// === end ===

// === case: split_brackets_method_return ===
// skip-reason: cannot move the brackets: a [ and its ] are on different lines
@SuppressWarnings("unused")
class InputArrayTypeStyleSplitBracketsMethodReturnSliceViolation {
	int method()[ // violation: Array brackets must be on the type, not after 'method'.
			] {
		return null;
	}
}
// === end ===

// === case: split_brackets_on_bracket_line ===
// skip-reason: cannot move the brackets: a [ and its ] are on different lines
@SuppressWarnings("unused")
class InputArrayTypeStyleSplitBracketsOnBracketLineSliceViolation {
	int x
			[ // violation: Array brackets must be on the type, not after 'x'.
			];
}
// === end ===

// === case: split_brackets_second_pair ===
// skip-reason: cannot move the brackets: a [ and its ] are on different lines
@SuppressWarnings("unused")
class InputArrayTypeStyleSplitBracketsSecondPairSliceViolation {
	int x[][ // violation: Array brackets must be on the type, not after 'x'.
			];
}
// === end ===

// === case: static_array ===
@SuppressWarnings("unused")
class InputArrayTypeStyleStaticArraySliceViolation {
	static int sb[]; // violation: Array brackets must be on the type, not after 'sb'.
}
// === end ===

// === case: string_literal_with_paren_before_bracket ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleStringLiteralWithParenBeforeBracketSliceViolation {
	String s = "(", x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: tab_between_type_and_ident ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTabBetweenTypeAndIdentSliceViolation {
	int	x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: tab_indented ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTabIndentedSliceViolation {
		int x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: text_block_after_brackets_same_line ===
// skip-reason: cannot move the brackets: a possible text block prevents scanning the declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleTextBlockAfterBracketsSameLineSliceViolation {
	String x[] = """
			a""".split(","); // violation@opener: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: text_block_opener_after_brackets ===
// skip-reason: cannot move the brackets: a possible text block prevents scanning the declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleTextBlockOpenerAfterBracketsSliceViolation {
	String x[] // violation: Array brackets must be on the type, not after 'x'.
			= """
			a""".split(",");
}
// === end ===

// === case: triple_quote_in_block_comment_does_not_block ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTripleQuoteInBlockCommentDoesNotBlockSliceViolation {
	int x[] /* """ */ = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: triple_quote_in_line_comment_does_not_block ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTripleQuoteInLineCommentDoesNotBlockSliceViolation {
	int x[] = {1}; // """ in comment // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_on_earlier_line_annotated_base_dimension ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineAnnotatedBaseDimensionSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A []
			x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_on_earlier_line_field ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineFieldSliceViolation {
	int
			x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_on_earlier_line_for_each ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineForEachSliceViolation {
	void m(int[][] grid) {
		for (int
				row[] : grid) // violation: Array brackets must be on the type, not after 'row'.
			row[0] = 1;
	}
}
// === end ===

// === case: type_on_earlier_line_local ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineLocalSliceViolation {
	void m() {
		final int
				lb[] = {1}; // violation: Array brackets must be on the type, not after 'lb'.
		lb[0] = 0;
	}
}
// === end ===

// === case: type_on_earlier_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineMethodReturnSliceViolation {
	int
			method()[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: type_on_earlier_line_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineMultiLineMethodReturnSliceViolation {
	int
			method()
			[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: type_on_earlier_line_multi_line_var ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineMultiLineVarSliceViolation {
	final int
			x
			[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_on_earlier_line_param ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineParamSliceViolation {
	void m(
			int
					p[], // violation: Array brackets must be on the type, not after 'p'.
			int q
	) {
		p[0] = q;
	}
}
// === end ===

// === case: type_on_earlier_line_whitespace_before_brackets ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineWhitespaceBeforeBracketsSliceViolation {
	int
			x [] []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_parameter_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeParameterMethodReturnSliceViolation {
	<T> T m()[] { // violation: Array brackets must be on the type, not after 'm'.
		return null;
	}
}
// === end ===

// === case: type_use_annotation_in_type_args_c_style ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeUseAnnotationInTypeArgsCStyleSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	List<@A String> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_use_annotation_in_type_args_with_base_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeUseAnnotationInTypeArgsWithBaseBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	List<@A String>[] x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: type_use_annotation_on_bracket ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeUseAnnotationOnBracketSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Anno {}

	int x @Anno []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: whitespace_before_bracket ===
@SuppressWarnings("unused")
class InputArrayTypeStyleWhitespaceBeforeBracketSliceViolation {
	int x []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: whitespace_inside_brackets ===
@SuppressWarnings("unused")
class InputArrayTypeStyleWhitespaceInsideBracketsSliceViolation {
	int x[ ]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: wildcard_generic_c_style ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleWildcardGenericCStyleSliceViolation {
	List<? extends Number> x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: with_initializer ===
@SuppressWarnings("unused")
class InputArrayTypeStyleWithInitializerSliceViolation {
	int x[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: wrapped_params_c_style_on_first ===
@SuppressWarnings("unused")
class InputArrayTypeStyleWrappedParamsCStyleOnFirstSliceViolation {
	void m(
			int x[], // violation: Array brackets must be on the type, not after 'x'.
			int y
	) {
		x[0] = y;
	}
}
// === end ===

// === case: wrapped_params_c_style_on_last ===
@SuppressWarnings("unused")
class InputArrayTypeStyleWrappedParamsCStyleOnLastSliceViolation {
	void m(
			int x,
			int y[] // violation: Array brackets must be on the type, not after 'y'.
	) {
		y[0] = x;
	}
}
// === end ===