package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: annotation_arg_char_close_paren ===
class InputLambdaParamAnnotationArgCharCloseParenSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A(')') int a, int y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'int'. // violation: Annotated lambda parameter must use 'var' instead of 'int'.
	}
}
// === end ===

// === case: annotation_arg_close_paren ===
class InputLambdaParamAnnotationArgCloseParenSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A(")") String x, String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: annotation_arg_comma_string ===
class InputLambdaParamAnnotationArgCommaStringSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A("a,b") String x, String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: annotation_arg_open_paren ===
class InputLambdaParamAnnotationArgOpenParenSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A("(") String x, String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: annotation_arg_string_arrow ===
class InputLambdaParamAnnotationArgStringArrowSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A(") ->") String x, int y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'int'.
	}
}
// === end ===

// === case: block_comment_before_annotation ===
// imports: java.util.List
class InputLambdaParamBlockCommentBeforeAnnotationSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((/* c */ @A String x) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: block_comment_before_arrow ===
// imports: java.util.List
class InputLambdaParamBlockCommentBeforeArrowSliceViolation {
	void m(List<String> list) {
		list.forEach((/* ) -> */ String x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: block_comment_trailing_name ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameSliceViolation {
	void m(List<String> list) {
		list.forEach((String x /* c */) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: block_comment_trailing_name_annotated ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameAnnotatedSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((@A String x /* c */) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: block_comment_trailing_name_second_param ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameSecondParamSliceViolation {
	void m(List<String> list) {
		list.sort((String x, String y /* c */) -> x.compareTo(y)); // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: implicit_array_type ===
// imports: java.util.function.Consumer
class InputLambdaParamImplicitArrayTypeSliceViolation {
	void m() {
		final Consumer<String[]> c = (String[] x) -> System.out.println(x.length); // violation: Lambda parameter must use an implicit type instead of 'String[]'.
	}
}
// === end ===

// === case: implicit_primitive_type ===
// imports: java.util.function.IntConsumer
class InputLambdaParamImplicitPrimitiveTypeSliceViolation {
	void m() {
		final IntConsumer c = (int x) -> System.out.println(x); // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: multiline_annotated_both_lines ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineAnnotatedBothLinesSliceViolation {
	@interface A {}

	@interface B {}

	void m() {
		final Comparator<String> c = (@A String x, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				@B String y) -> x.compareTo(y); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_annotated_on_first_line ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineAnnotatedOnFirstLineSliceViolation {
	@interface A {}

	void m() {
		final Comparator<String> c = (@A String x, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				String y) -> x.compareTo(y); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_annotated_on_second_line ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineAnnotatedOnSecondLineSliceViolation {
	@interface A {}

	void m() {
		final Comparator<String> c = (String x, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String y) -> x.compareTo(y); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_arrow_after_close_paren ===
// imports: java.util.Comparator
class InputLambdaParamMultilineArrowAfterCloseParenSliceViolation {
	void m() {
		final Comparator<String> c = (String x, String y) // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				-> x.compareTo(y);
	}
}
// === end ===

// === case: multiline_break_after_comma ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineBreakAfterCommaSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_break_after_open_paren ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBreakAfterOpenParenSliceViolation {
	void m() {
		final Comparator<String> c = (
				String x, String y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_break_before_close_paren ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBreakBeforeCloseParenSliceViolation {
	void m() {
		final Comparator<String> c = (String x, String y // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				) -> x.compareTo(y);
	}
}
// === end ===

// === case: multiline_budget_exactly_at_limit ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineBudgetExactlyAtLimitSliceViolation {
	void m() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String secondParameterPaddedTo36CharsAbcdef) -> 0; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_budget_relaxation_arm ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBudgetRelaxationArmSliceViolation {
	void m() {
		final Comparator<String> c = (String firstParameterWithAnExtremelyLongDescriptiveNameHere, String secondParameterWithALongName // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
		) -> 0;
	}
}
// === end ===

// === case: multiline_budget_relaxation_at_equality ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBudgetRelaxationAtEqualitySliceViolation {
	void m() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc, String secondParameterPaddedTo37CharsAbcdefg // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
		) -> 0 + 1234;
	}
}
// === end ===

// === case: multiline_budget_widest_interior_line_at_equality ===
// imports: java.util.Comparator
// imports: java.util.Map
class InputLambdaParamMultilineBudgetWidestInteriorLineAtEqualitySliceViolation {
	void m() {
		final Comparator<Map<Integer, Integer>> c = (
				Map<Integer, Integer> firstParameterPaddedTo37CharactersAbc, Map<Integer, Integer> secondParameterPaddedTo37CharsAbcdefg // violation: Lambda parameter must use an implicit type instead of 'Map<Integer, Integer>'. // violation: Lambda parameter must use an implicit type instead of 'Map<Integer, Integer>'.
		) -> 0;
	}
}
// === end ===

// === case: multiline_budget_widest_last_line_at_equality ===
// imports: java.util.Comparator
// imports: java.util.Set
class InputLambdaParamMultilineBudgetWidestLastLineAtEqualitySliceViolation {
	void m() {
		final Comparator<Set<Character>> c = (
				Set<Character> firstParameterPaddedTo37CharactersAbc, Set<Character> secondParameterPaddedTo37CharsAbcdefg) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Set<Character>'. // violation: Lambda parameter must use an implicit type instead of 'Set<Character>'.
	}
}
// === end ===

// === case: multiline_budget_widest_last_line_at_equality_annotated ===
// imports: java.util.Comparator
// imports: java.util.Map
class InputLambdaParamMultilineBudgetWidestLastLineAtEqualityAnnotatedSliceViolation {
	@interface A {}

	@interface B {}

	void m() {
		final Comparator<Map<Character, String>> c = (
				@A Map<Character, String> firstParameterPaddedTo37CharactersAbc, @B Map<Character, String> secondParameterPaddedTo37CharsAbcdefg) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'Map<Character, String>'. // violation: Annotated lambda parameter must use 'var' instead of 'Map<Character, String>'.
	}
}
// === end ===

// === case: multiline_comment_after_the_list ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineCommentAfterTheListSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); /* tail */ // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_comment_before_the_list ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineCommentBeforeTheListSliceViolation {
	void m() {
		final Comparator<String> c = /* note */ (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_curried_lambdas_sharing_a_line ===
// multi-fix-expected
class InputLambdaParamMultilineCurriedLambdasSharingALineSliceViolation {
	void m() {
		final Bi b = (String p, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String q) -> (String r, // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				String s) -> p; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_inner_list_with_clean_outer ===
// multi-fix-expected
class InputLambdaParamMultilineInnerListWithCleanOuterSliceViolation {
	void m() {
		final Bi b = (p, q) -> (String r, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String s) -> p; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_open_and_close_alone ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineOpenAndCloseAloneSliceViolation {
	void m() {
		final Comparator<String> c = (
				String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y // violation: Lambda parameter must use an implicit type instead of 'String'.
		) -> x.compareTo(y);
	}
}
// === end ===

// === case: multiline_outer_list_with_nested_naked_lambda ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineOuterListWithNestedNakedLambdaSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.chars().map(z -> z).sum() - y.length(); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_parens_arrow_after_close_paren ===
// imports: java.util.function.UnaryOperator
class InputLambdaParamMultilineParensArrowAfterCloseParenSliceViolation {
	void m() {
		final UnaryOperator<String> u = (x)
				-> x; // violation: Remove the unnecessary parentheses around the single lambda parameter.
	}
}
// === end ===

// === case: multiline_parens_break_after_open_paren ===
// imports: java.util.function.UnaryOperator
class InputLambdaParamMultilineParensBreakAfterOpenParenSliceViolation {
	void m() {
		final UnaryOperator<String> u = (
				x) -> x; // violation: Remove the unnecessary parentheses around the single lambda parameter.
	}
}
// === end ===

// === case: multiline_parens_break_before_close_paren ===
// imports: java.util.function.UnaryOperator
class InputLambdaParamMultilineParensBreakBeforeCloseParenSliceViolation {
	void m() {
		final UnaryOperator<String> u = (x
				) -> x; // violation: Remove the unnecessary parentheses around the single lambda parameter.
	}
}
// === end ===

// === case: multiline_single_annotated_param ===
// imports: java.util.function.UnaryOperator
class InputLambdaParamMultilineSingleAnnotatedParamSliceViolation {
	@interface A {}

	void m() {
		final UnaryOperator<String> u = (
				@A String x) -> x; // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_single_explicit_param ===
// imports: java.util.function.UnaryOperator
class InputLambdaParamMultilineSingleExplicitParamSliceViolation {
	void m() {
		final UnaryOperator<String> u = (String x // violation: Lambda parameter must use an implicit type instead of 'String'.
				) -> x;
	}
}
// === end ===

// === case: multiline_string_literal_masking_to_itself ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineStringLiteralMaskingToItselfSliceViolation {
	@interface A {}

	void m() {
		final Comparator<String> c = (@A(" ") String x, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				@A(" ") String y) -> x.compareTo(y); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_each_own_line ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsEachOwnLineSliceViolation {
	void m() {
		final Tri t = (String a, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String b, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_first_annotated ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsFirstAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final Tri t = (@A String a, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				String b, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				String c) -> a + b + c; // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_last_annotated ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsLastAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final Tri t = (String a, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				String b, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String c) -> a + b + c; // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_middle_annotated ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsMiddleAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final Tri t = (String a, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String b, // violation: Annotated lambda parameter must use 'var' instead of 'String'.
				String c) -> a + b + c; // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_two_on_first_line ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsTwoOnFirstLineSliceViolation {
	void m() {
		final Tri t = (String a, String b, // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_two_on_last_line ===
// multi-fix-expected
class InputLambdaParamMultilineThreeParamsTwoOnLastLineSliceViolation {
	void m() {
		final Tri t = (String a, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String b, String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_two_type_names ===
// multi-fix-expected
class InputLambdaParamMultilineTwoTypeNamesSliceViolation {
	void m() {
		final BiFn f = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				int y) -> x; // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: multiline_var_type ===
// imports: java.util.Comparator
// multi-fix-expected
class InputLambdaParamMultilineVarTypeSliceViolation {
	void m() {
		final Comparator<String> c = (var x, // violation: Lambda parameter must use an implicit type instead of 'var'.
				var y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'var'.
	}
}
// === end ===

// === case: nested_lambda_inner_annotation_arg_paren ===
// imports: java.util.List
class InputLambdaParamNestedInnerAnnotationArgParenSliceViolation {
	@interface A {}

	void m(List<List<String>> lists) {
		lists.forEach(inner -> inner.forEach((@A(")") String y) -> System.out.println(y))); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: no_space_before_arrow ===
class InputLambdaParamNoSpaceBeforeArrowSliceViolation {
	void m() {
		final F f = (String[] s)-> s.length; // violation: Lambda parameter must use an implicit type instead of 'String[]'.
	}
}
// === end ===

// === case: parens_braced_body ===
// imports: java.util.List
class InputLambdaParamParensBracedBodySliceViolation {
	void m(List<String> list) {
		list.forEach((x) -> { // violation: Remove the unnecessary parentheses around the single lambda parameter.
			System.out.println(x);
		});
	}
}
// === end ===

// === case: parens_expression_body ===
// imports: java.util.List
class InputLambdaParamParensExpressionBodySliceViolation {
	void m(List<String> list) {
		list.forEach((x) -> System.out.println(x)); // violation: Remove the unnecessary parentheses around the single lambda parameter.
	}
}
// === end ===

// === case: remove_type_all_primitive_types ===
class InputLambdaParamRemoveTypeAllPrimitiveTypesSliceViolation {
	void m() {
		final F f = (boolean a, byte b, char c, double d, float e, long g, short h) -> 0; // violation: Lambda parameter must use an implicit type instead of 'boolean'. // violation: Lambda parameter must use an implicit type instead of 'byte'. // violation: Lambda parameter must use an implicit type instead of 'char'. // violation: Lambda parameter must use an implicit type instead of 'double'. // violation: Lambda parameter must use an implicit type instead of 'float'. // violation: Lambda parameter must use an implicit type instead of 'long'. // violation: Lambda parameter must use an implicit type instead of 'short'.
	}
}
// === end ===

// === case: remove_type_c_style_array_interior_space ===
class InputLambdaParamRemoveTypeCStyleArrayInteriorSpaceSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a[ ], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_last ===
class InputLambdaParamRemoveTypeCStyleArrayLastSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a, int y[]) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int'. // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_array_middle ===
class InputLambdaParamRemoveTypeCStyleArrayMiddleSliceViolation {
	void m() {
		final TriConsumer<X, Y, Z> t = (int a, int b[], int c) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int'. // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_multi ===
class InputLambdaParamRemoveTypeCStyleArrayMultiSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_multidim ===
class InputLambdaParamRemoveTypeCStyleArrayMultidimSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a[][], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_single ===
// imports: java.util.function.Consumer
class InputLambdaParamRemoveTypeCStyleArraySingleSliceViolation {
	void m() {
		final Consumer<X> c = (int a[]) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_array_space_before_bracket ===
class InputLambdaParamRemoveTypeCStyleArraySpaceBeforeBracketSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a [], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_tab_before_name ===
class InputLambdaParamRemoveTypeCStyleArrayTabBeforeNameSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int	a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type ===
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int[] a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type_spaced ===
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSpacedSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int [ ] a [ ], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_mixed_with_java_style ===
class InputLambdaParamRemoveTypeCStyleMixedWithJavaStyleSliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int a[], int[] b) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_object_array ===
class InputLambdaParamRemoveTypeCStyleObjectArraySliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (String a[], String y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'String[]'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_generic_array_param ===
class InputLambdaParamRemoveTypeGenericArrayParamSliceViolation {
	void m() {
		final BiFunction<X, Y, Z> c = (Map<String, Integer> m, Integer x[]) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'. // violation: Lambda parameter must use an implicit type instead of 'Integer[]'.
	}
}
// === end ===

// === case: remove_type_generic_param_with_comma ===
class InputLambdaParamRemoveTypeGenericParamWithCommaSliceViolation {
	void m() {
		final BiFunction<X, Y, Z> c = (Map<String, Integer> m, Integer x) -> m.size() + x; // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'. // violation: Lambda parameter must use an implicit type instead of 'Integer'.
	}
}
// === end ===

// === case: remove_type_generic_single_param ===
class InputLambdaParamRemoveTypeGenericSingleParamSliceViolation {
	void m() {
		final Function<X, Z> c = (Map<String, Integer> m) -> m.size(); // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'.
	}
}
// === end ===

// === case: remove_type_java_style_array ===
class InputLambdaParamRemoveTypeJavaStyleArraySliceViolation {
	void m() {
		final BiConsumer<X, Y> c = (int[] a, int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_multi_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeMultiSliceViolation {
	void m(List<String> list) {
		list.sort((String x, String y) -> x.compareTo(y)); // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_nested_generics_param ===
class InputLambdaParamRemoveTypeNestedGenericsParamSliceViolation {
	void m() {
		final BiFunction<X, Y, Z> c = (Map<String, List<Integer>> m, Map<Integer, String> n) -> {}; // violation: Lambda parameter must use an implicit type instead of 'Map<String, List<Integer>>'. // violation: Lambda parameter must use an implicit type instead of 'Map<Integer, String>'.
	}
}
// === end ===

// === case: remove_type_qualified_arg_inside_type_args ===
class InputLambdaParamRemoveTypeQualifiedArgInsideTypeArgsSliceViolation {
	class Outer {
		class Inner {}

		void m() {
			final F f = (List<Outer.Inner> l) -> 0; // violation: Lambda parameter must use an implicit type instead of 'List<Outer.Inner>'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_array ===
class InputLambdaParamRemoveTypeQualifiedArraySliceViolation {
	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.Inner[] a) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner[]'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_c_style_array ===
class InputLambdaParamRemoveTypeQualifiedCStyleArraySliceViolation {
	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.Inner a[]) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner[]'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_three_segments ===
class InputLambdaParamRemoveTypeQualifiedThreeSegmentsSliceViolation {
	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = (Outer.Mid.Leaf o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Mid.Leaf'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_two_segments ===
class InputLambdaParamRemoveTypeQualifiedTwoSegmentsSliceViolation {
	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_both ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsBothSliceViolation {
	class Outer<T> {
		class Inner<U> {}

		void m() {
			final F f = (Outer<String>.Inner<Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<String>.Inner<Integer>'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_inner ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsInnerSliceViolation {
	class Outer {
		class Inner<U> {}

		void m() {
			final F f = (Outer.Inner<Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner<Integer>'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_outer ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsOuterSliceViolation {
	class Outer<T> {
		class Inner {}

		void m() {
			final F f = (Outer<String>.Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<String>.Inner'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_varargs ===
class InputLambdaParamRemoveTypeQualifiedVarargsSliceViolation {
	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.Inner... a) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner...'.
		}
	}
}
// === end ===

// === case: remove_type_qualified_wildcard_args ===
class InputLambdaParamRemoveTypeQualifiedWildcardArgsSliceViolation {
	class Outer<T> {
		class Inner<U> {}

		void m() {
			final F f = (Outer<? extends Number>.Inner<? super Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<? extends Number>.Inner<? super Integer>'.
		}
	}
}
// === end ===

// === case: remove_type_single_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeSingleSliceViolation {
	void m(List<String> list) {
		list.forEach((String x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_tab_between_type_and_name ===
// imports: java.util.List
class InputLambdaParamRemoveTypeTabSliceViolation {
	void m(List<String> list) {
		list.forEach((String	x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_trailing_space_in_list ===
class InputLambdaParamRemoveTypeTrailingSpaceSliceViolation {
	void m() {
		final F f = (String a , String b , String c ) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_varargs_primitive ===
class InputLambdaParamRemoveTypeVarargsPrimitiveSliceViolation {
	void m() {
		final F f = (int... xs) -> xs.length; // violation: Lambda parameter must use an implicit type instead of 'int...'.
	}
}
// === end ===

// === case: remove_type_varargs_reference ===
class InputLambdaParamRemoveTypeVarargsReferenceSliceViolation {
	void m() {
		final F f = (String... parts) -> parts.length; // violation: Lambda parameter must use an implicit type instead of 'String...'.
	}
}
// === end ===

// === case: remove_type_wildcard_bare ===
class InputLambdaParamRemoveTypeWildcardBareSliceViolation {
	void m() {
		final F f = (List<?> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<?>'.
	}
}
// === end ===

// === case: remove_type_wildcard_lower ===
class InputLambdaParamRemoveTypeWildcardLowerSliceViolation {
	void m() {
		final F f = (List<? super Integer> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<? super Integer>'.
	}
}
// === end ===

// === case: remove_type_wildcard_upper ===
class InputLambdaParamRemoveTypeWildcardUpperSliceViolation {
	void m() {
		final F f = (List<? extends Number> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<? extends Number>'.
	}
}
// === end ===

// === case: replace_type_with_var_all_primitive_types ===
class InputLambdaParamReplaceTypeWithVarAllPrimitiveTypesSliceViolation {
	@interface A {}

	void m() {
		final F f = (@A boolean a, byte b, char c, double d, float e, long g, short h) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'boolean'. // violation: Annotated lambda parameter must use 'var' instead of 'byte'. // violation: Annotated lambda parameter must use 'var' instead of 'char'. // violation: Annotated lambda parameter must use 'var' instead of 'double'. // violation: Annotated lambda parameter must use 'var' instead of 'float'. // violation: Annotated lambda parameter must use 'var' instead of 'long'. // violation: Annotated lambda parameter must use 'var' instead of 'short'.
	}
}
// === end ===

// === case: replace_type_with_var_annotated ===
// imports: java.util.List
class InputLambdaParamReplaceVarAnnotatedSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((@A String x) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_annotation_with_args ===
class InputLambdaParamReplaceVarAnnotationWithArgsSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A("v") String x, String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_annotation_with_comma_args ===
class InputLambdaParamReplaceVarAnnotationWithCommaArgsSliceViolation {
	@interface A {
		int x();

		int y();
	}

	void m() {
		final BiFunction<X, Y, Z> c = (@A(x = 1, y = 2) Map<String, Integer> m, Integer x) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'Map<String, Integer>'. // violation: Annotated lambda parameter must use 'var' instead of 'Integer'.
	}
}
// === end ===

// === case: replace_type_with_var_both_params_annotated ===
// imports: java.util.List
class InputLambdaParamReplaceVarBothParamsAnnotatedSliceViolation {
	@interface A {}

	@interface B {}

	void m(List<String> list) {
		list.sort((@A String x, @B String y) -> x.compareTo(y)); // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_c_style_annotated ===
class InputLambdaParamReplaceVarCStyleAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A int a[], String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'int[]'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_c_style_both ===
class InputLambdaParamReplaceVarCStyleBothSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A int a[], int b[]) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'int[]'. // violation: Annotated lambda parameter must use 'var' instead of 'int[]'.
	}
}
// === end ===

// === case: replace_type_with_var_c_style_multidim ===
class InputLambdaParamReplaceVarCStyleMultidimSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A int a[][], String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'int[][]'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_c_style_non_annotated ===
class InputLambdaParamReplaceVarCStyleNonAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A String x, int b[]) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'int[]'.
	}
}
// === end ===

// === case: replace_type_with_var_c_style_non_annotated_multidim ===
class InputLambdaParamReplaceVarCStyleNonAnnotatedMultidimSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A String x, int b[][]) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'int[][]'.
	}
}
// === end ===

// === case: replace_type_with_var_drops_type_use_annotation_on_qualified_type ===
class InputLambdaParamReplaceTypeWithVarDropsTypeUseAnnotationOnQualifiedTypeSliceViolation {
	@interface A {}

	@interface B {}

	class Outer {
		class Inner {}

		void m() {
			final F f = (@B Outer.@A Inner o) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'Outer.Inner'.
		}
	}
}
// === end ===

// === case: replace_type_with_var_first_param_annotated_multi ===
// imports: java.util.List
class InputLambdaParamReplaceVarFirstParamAnnotatedMultiSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.sort((@A String x, String y) -> x.compareTo(y)); // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_java_style_annotated ===
class InputLambdaParamReplaceVarJavaStyleAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A int[] a, String y) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'int[]'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_java_style_non_annotated ===
class InputLambdaParamReplaceVarJavaStyleNonAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<X, Y> c = (@A String x, int[] b) -> {}; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'int[]'.
	}
}
// === end ===

// === case: replace_type_with_var_multi_annotation ===
// imports: java.util.List
class InputLambdaParamReplaceVarMultiAnnotationSliceViolation {
	@interface A {}

	@interface B {}

	void m(List<String> list) {
		list.forEach((@A @B String x) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_qualified_type ===
class InputLambdaParamReplaceTypeWithVarQualifiedTypeSliceViolation {
	@interface A {}

	class Outer {
		class Inner {}

		void m() {
			final F f = (@A Outer.Inner o) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'Outer.Inner'.
		}
	}
}
// === end ===

// === case: replace_type_with_var_qualified_type_in_group ===
class InputLambdaParamReplaceTypeWithVarQualifiedTypeInGroupSliceViolation {
	@interface A {}

	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = (@A Outer.Mid o, Outer.Mid.Leaf p) -> 0; // violation: Annotated lambda parameter must use 'var' instead of 'Outer.Mid'. // violation: Annotated lambda parameter must use 'var' instead of 'Outer.Mid.Leaf'.
		}
	}
}
// === end ===

// === case: replace_type_with_var_second_param_annotated_multi ===
// imports: java.util.List
class InputLambdaParamReplaceVarSecondParamAnnotatedMultiSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.sort((String x, @A String y) -> x.compareTo(y)); // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_three_params_last_annotated ===
class InputLambdaParamReplaceVarThreeParamsLastSliceViolation {
	@interface A {}

	void m() {
		final F f = (String a, String b, @A String c) -> a + b + c; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_three_params_middle_annotated ===
class InputLambdaParamReplaceVarThreeParamsMiddleSliceViolation {
	@interface A {}

	void m() {
		final F f = (String a, @A String b, String c) -> a + b + c; // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'. // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: replace_type_with_var_varargs_annotated ===
class InputLambdaParamReplaceVarVarargsSliceViolation {
	@interface A {}

	void m() {
		final F f = (@A String... parts) -> parts.length; // violation: Annotated lambda parameter must use 'var' instead of 'String...'.
	}
}
// === end ===

// === case: string_arrow_after_arrow_unchanged ===
// imports: java.util.List
class InputLambdaParamStringArrowAfterArrowSliceViolation {
	void m(List<String> list) {
		list.forEach((String x) -> System.out.println("a->b")); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: string_paren_after_arrow_unchanged ===
// imports: java.util.List
class InputLambdaParamStringParenAfterArrowSliceViolation {
	void m(List<String> list) {
		list.forEach((x) -> System.out.println(")")); // violation: Remove the unnecessary parentheses around the single lambda parameter.
	}
}
// === end ===

// === case: two_arrows_on_one_line ===
class InputLambdaParamTwoArrowsOnOneLineSliceViolation {
	void m() {
		final F f = (String a) -> () -> System.out.println(a); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: type_use_annotation_on_array_dimension ===
class InputLambdaParamTypeUseAnnotationOnArrayDimensionSliceViolation {
	@interface A {}

	void m() {
		final Consumer<String[]> c = (String @A [] s) -> {}; // violation: Lambda parameter must use an implicit type instead of 'String[]'.
	}
}
// === end ===

// === case: type_use_annotation_on_middle_segment ===
class InputLambdaParamTypeUseAnnotationOnMiddleSegmentSliceViolation {
	@interface A {}

	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = (Outer.@A Mid.Leaf o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Mid.Leaf'.
		}
	}
}
// === end ===

// === case: type_use_annotation_on_qualified_type ===
class InputLambdaParamTypeUseAnnotationOnQualifiedTypeSliceViolation {
	@interface A {}

	class Inner {}

	void m() {
		final Consumer<Inner> c = (InputLambdaParamTypeUseAnnotationOnQualifiedTypeSliceViolation.@A Inner o) -> {}; // violation: Lambda parameter must use an implicit type instead of 'InputLambdaParamTypeUseAnnotationOnQualifiedTypeSliceViolation.Inner'.
	}
}
// === end ===

// === case: type_use_annotation_on_type_argument ===
class InputLambdaParamTypeUseAnnotationOnTypeArgumentSliceViolation {
	@interface A {}

	void m() {
		final Consumer<List<String>> c = (List<@A String> l) -> {}; // violation: Lambda parameter must use an implicit type instead of 'List<String>'.
	}
}
// === end ===

// === case: type_use_annotation_on_varargs ===
class InputLambdaParamTypeUseAnnotationOnVarargsSliceViolation {
	@interface A {}

	void m() {
		final F f = (String @A ... parts) -> parts.length; // violation: Lambda parameter must use an implicit type instead of 'String...'.
	}
}
// === end ===

// === case: type_use_annotation_stacked_on_qualified_type ===
class InputLambdaParamTypeUseAnnotationStackedOnQualifiedTypeSliceViolation {
	@interface A {}

	@interface B {}

	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.@A @B Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner'.
		}
	}
}
// === end ===

// === case: type_use_annotation_with_args_on_qualified_type ===
class InputLambdaParamTypeUseAnnotationWithArgsOnQualifiedTypeSliceViolation {
	@interface A {
		String name();
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.@A(name = "v") Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner'.
		}
	}
}
// === end ===

// === case: var ===
// multi-fix-expected
// imports: java.util.List
class InputLambdaParamVarViolation {
	@interface C {}

	@interface D {}

	void annotatedExplicitSingle(List<String> list) {
		list.forEach((@C String x) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}

	void annotatedMultiAnnotation(List<String> list) {
		list.forEach((@C @D String x) -> System.out.println(x)); // violation: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: var_multi_param ===
// imports: java.util.List
class InputLambdaParamVarMultiSliceViolation {
	void m(List<String> list) {
		list.sort((var x, var y) -> x.compareTo(y)); // violation: Lambda parameter must use an implicit type instead of 'var'. // violation: Lambda parameter must use an implicit type instead of 'var'.
	}
}
// === end ===

// === case: var_single_param ===
// imports: java.util.List
class InputLambdaParamVarSingleSliceViolation {
	void m(List<String> list) {
		list.forEach((var x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'var'.
	}
}
// === end ===