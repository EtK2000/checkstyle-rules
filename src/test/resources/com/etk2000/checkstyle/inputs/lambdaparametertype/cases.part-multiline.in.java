package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: multiline_annotated_both_lines ===
// imports: java.util.Comparator
class InputLambdaParamMultilineAnnotatedBothLinesSliceViolation {
	@interface A {}

	@interface B {}

	void m() {
		final Comparator<String> c = (@A String x, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				@B String y) -> x.compareTo(y); // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_annotated_on_first_line ===
// imports: java.util.Comparator
class InputLambdaParamMultilineAnnotatedOnFirstLineSliceViolation {
	@interface A {}

	void m() {
		final Comparator<String> c = (@A String x, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				String y) -> x.compareTo(y); // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_annotated_on_second_line ===
// imports: java.util.Comparator
class InputLambdaParamMultilineAnnotatedOnSecondLineSliceViolation {
	@interface A {}

	void m() {
		final Comparator<String> c = (String x, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String y) -> x.compareTo(y); // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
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
class InputLambdaParamMultilineBudgetExactlyAtLimitSliceViolation {
	void m() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc, // violation [maxLineLength>=120]: Lambda parameter must use an implicit type instead of 'String'.
				String secondParameterPaddedTo36CharsAbcdef) -> 0; // violation [maxLineLength>=120]: Lambda parameter must use an implicit type instead of 'String'.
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
				@A Map<Character, String> firstParameterPaddedTo37CharactersAbc, @B Map<Character, String> secondParameterPaddedTo37CharsAbcdefg) -> 0; // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'Map<Character, String>'. // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'Map<Character, String>'.
	}
}
// === end ===

// === case: multiline_comment_after_the_list ===
// imports: java.util.Comparator
class InputLambdaParamMultilineCommentAfterTheListSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); /* tail */ // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_comment_before_the_list ===
// imports: java.util.Comparator
class InputLambdaParamMultilineCommentBeforeTheListSliceViolation {
	void m() {
		final Comparator<String> c = /* note */ (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_comment_inside_list_on_interior_line ===
// imports: java.util.Comparator
class InputLambdaParamMultilineCommentInsideListOnInteriorLineSliceViolation {
	void m() {
		final Comparator<String> c = (
				/* note */ String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y // violation: Lambda parameter must use an implicit type instead of 'String'.
		) -> x.compareTo(y);
	}
}
// === end ===

// === case: multiline_comment_inside_list_on_last_line ===
// imports: java.util.Comparator
class InputLambdaParamMultilineCommentInsideListOnLastLineSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y /* note */) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_comment_inside_list_trailing_first_line ===
// imports: java.util.Comparator
class InputLambdaParamMultilineCommentInsideListTrailingFirstLineSliceViolation {
	void m() {
		final Comparator<String> c = (String x, // first // violation: Lambda parameter must use an implicit type instead of 'String'.
				String y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_curried_lambdas_sharing_a_line ===
// imports: java.util.function.BinaryOperator
class InputLambdaParamMultilineCurriedLambdasSharingALineSliceViolation {
	interface Bi {
		BinaryOperator<String> apply(String p, String q);
	}

	void m() {
		final Bi b = (String p, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String q) -> (String r, // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				String s) -> p; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_inner_list_with_clean_outer ===
// imports: java.util.function.BinaryOperator
class InputLambdaParamMultilineInnerListWithCleanOuterSliceViolation {
	interface Bi {
		BinaryOperator<String> apply(String p, String q);
	}

	void m() {
		final Bi b = (p, q) -> (String r, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String s) -> p; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_open_and_close_alone ===
// imports: java.util.Comparator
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
				@A String x) -> x; // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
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
class InputLambdaParamMultilineStringLiteralMaskingToItselfSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final Comparator<String> c = (@A(" ") String x, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				@A(" ") String y) -> x.compareTo(y); // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_each_own_line ===
class InputLambdaParamMultilineThreeParamsEachOwnLineSliceViolation {
	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (String a, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String b, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_first_annotated ===
class InputLambdaParamMultilineThreeParamsFirstAnnotatedSliceViolation {
	@interface A {}

	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (@A String a, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				String b, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				String c) -> a + b + c; // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_last_annotated ===
class InputLambdaParamMultilineThreeParamsLastAnnotatedSliceViolation {
	@interface A {}

	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (String a, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				String b, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String c) -> a + b + c; // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_middle_annotated ===
class InputLambdaParamMultilineThreeParamsMiddleAnnotatedSliceViolation {
	@interface A {}

	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (String a, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				@A String b, // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
				String c) -> a + b + c; // violation [javaRelease>=11]: Annotated lambda parameter must use 'var' instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_two_on_first_line ===
class InputLambdaParamMultilineThreeParamsTwoOnFirstLineSliceViolation {
	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (String a, String b, // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
				String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_three_params_two_on_last_line ===
class InputLambdaParamMultilineThreeParamsTwoOnLastLineSliceViolation {
	interface Tri {
		String apply(String a, String b, String c);
	}

	void m() {
		final Tri t = (String a, // violation: Lambda parameter must use an implicit type instead of 'String'.
				String b, String c) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: multiline_two_type_names ===
class InputLambdaParamMultilineTwoTypeNamesSliceViolation {
	interface BiFn {
		String apply(String x, int y);
	}

	void m() {
		final BiFn f = (String x, // violation: Lambda parameter must use an implicit type instead of 'String'.
				int y) -> x; // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: multiline_var_type ===
// imports: java.util.Comparator
class InputLambdaParamMultilineVarTypeSliceViolation {
	void m() {
		final Comparator<String> c = (var x, // violation: Lambda parameter must use an implicit type instead of 'var'.
				var y) -> x.compareTo(y); // violation: Lambda parameter must use an implicit type instead of 'var'.
	}
}
// === end ===