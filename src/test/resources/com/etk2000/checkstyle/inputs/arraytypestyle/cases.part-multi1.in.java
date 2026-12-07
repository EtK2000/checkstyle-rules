package com.etk2000.checkstyle.inputs.arraytypestyle;

// === case: multi_line_abstract_method_return ===
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMultiLineAbstractMethodReturnSliceViolation {
	abstract int method()
			[]; // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_block_comment_spans_across_lines_followed_by_comma ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineBlockCommentSpansAcrossLinesFollowedByCommaSliceViolation {
	int x
		[] /* // violation: Array brackets must be on the type, not after 'x'.
fake */, y;
}
// === end ===

// === case: multi_line_block_comment_spans_across_lines_with_fake_comma ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineBlockCommentSpansAcrossLinesWithFakeCommaSliceViolation {
	int x
		[] /* // violation: Array brackets must be on the type, not after 'x'.
fake , */;
}
// === end ===

// === case: multi_line_block_comment_spans_lines_containing_comma ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineBlockCommentSpansLinesContainingCommaSliceViolation {
	int x[] /* // violation: Array brackets must be on the type, not after 'x'.
fake , inside
*/ , y;
}
// === end ===

// === case: multi_line_bracket_line_has_initializer ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineBracketLineHasInitializerSliceViolation {
	int x
			[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_bracket_line_has_method_body ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineBracketLineHasMethodBodySliceViolation {
	int method()
			[] { return null; } // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_final_modifier ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineFinalModifierSliceViolation {
	final int x
			[] = {1}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_final_with_annotation ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineFinalWithAnnotationSliceViolation {
	@Deprecated
	final int x
			[]; // violation: Array brackets must be on the type, not after 'x'.
	int size;

	InputArrayTypeStyleMultiLineFinalWithAnnotationSliceViolation(int[] x) {
		this.x = x;
	}
}
// === end ===

// === case: multi_line_generic_method_return ===
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMultiLineGenericMethodReturnSliceViolation {
	abstract <T> T method()
			[]; // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_line_comment_before_comma_on_next_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineLineCommentBeforeCommaOnNextLineSliceViolation {
	int x
			[] = {1} // comment // violation: Array brackets must be on the type, not after 'x'.
	, y = 3;
}
// === end ===

// === case: multi_line_line_comment_triple_quote_does_not_block ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineLineCommentTripleQuoteDoesNotBlockSliceViolation {
	int x
			[] // """ // violation: Array brackets must be on the type, not after 'x'.
	= {1};
}
// === end ===

// === case: multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMethodReturnSliceViolation {
	int method()
			[] // violation: Array brackets must be on the type, not after 'method'.
			{ return null; }
}
// === end ===

// === case: multi_line_method_return_throws_on_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMethodReturnThrowsOnNextLineSliceViolation {
	int method()
			[] // violation: Array brackets must be on the type, not after 'method'.
			throws IllegalStateException { return null; }
}
// === end ===

// === case: multi_line_method_return_with_comment_on_prev_line ===
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMultiLineMethodReturnWithCommentOnPrevLineSliceViolation {
	abstract int method() // comment
			[]; // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_method_return_with_comment_on_prev_line_and_body ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMethodReturnWithCommentOnPrevLineAndBodySliceViolation {
	int method() // comment
			[] // violation: Array brackets must be on the type, not after 'method'.
			{ return null; }
}
// === end ===

// === case: multi_line_method_return_with_multi_throws ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMethodReturnWithMultiThrowsSliceViolation {
	int method()
			[] throws CloneNotSupportedException, InterruptedException { return null; } // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_multi_var ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMultiVarSliceViolation {
	int alpha, beta
			[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_line_multi_var_on_bracket_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMultiVarOnBracketLineSliceViolation {
	int x
			[], y; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_multi_var_on_following_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMultiVarOnFollowingLineSliceViolation {
	int x
			[] // violation: Array brackets must be on the type, not after 'x'.
	, y;
}
// === end ===

// === case: multi_line_multi_var_spanning_brace_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineMultiVarSpanningBraceInitSliceViolation {
	int x
			[] = {1, // violation: Array brackets must be on the type, not after 'x'.
			2}, y = 3;
}
// === end ===

// === case: multi_line_simple_var ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineSimpleVarSliceViolation {
	int x
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_string_literal_init_with_comma ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineStringLiteralInitWithCommaSliceViolation {
	String x
			[] = {","}, y = "z"; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_text_block_on_bracket_line ===
// skip-reason: cannot move the brackets: a possible text block prevents scanning the declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineTextBlockOnBracketLineSliceViolation {
	String x
			[] = """
			a""".split(","); // violation@opener: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_text_block_on_later_line ===
// skip-reason: cannot move the brackets: a possible text block prevents scanning the declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineTextBlockOnLaterLineSliceViolation {
	String x
			[] = // violation: Array brackets must be on the type, not after 'x'.
			"""
			a""".split(",");
}
// === end ===

// === case: multi_line_type_use_annotation_on_prev_line ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineTypeUseAnnotationOnPrevLineSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Anno {}

	int x @Anno
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_with_annotation ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineWithAnnotationSliceViolation {
	@Deprecated
	int x
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_with_block_comment_on_prev_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineWithBlockCommentOnPrevLineSliceViolation {
	int x /* note */
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_with_generic_prev_return ===
// imports: java.util.List
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMultiLineWithGenericPrevReturnSliceViolation {
	abstract List<String> method()
			[]; // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_with_generic_prev_var ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineWithGenericPrevVarSliceViolation {
	List<String> x
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_with_java_style_array_prev_return ===
@SuppressWarnings("unused")
abstract class InputArrayTypeStyleMultiLineWithJavaStyleArrayPrevReturnSliceViolation {
	abstract int[] method()
			[]; // violation: Array brackets must be on the type, not after 'method'.
}
// === end ===

// === case: multi_line_with_java_style_array_prev_var ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineWithJavaStyleArrayPrevVarSliceViolation {
	int[] x
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_line_with_string_literal_initializer ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiLineWithStringLiteralInitializerSliceViolation {
	String x
			[] = {"abc"}; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_var_base_type_annotated_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBaseTypeAnnotatedBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_base_type_brackets_first_only ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBaseTypeBracketsFirstOnlySliceViolation {
	int[] alpha[], beta; // violation: Array brackets must be on the type, not after 'alpha'.
}
// === end ===

// === case: multi_var_base_type_brackets_last_only ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBaseTypeBracketsLastOnlySliceViolation {
	int[] alpha, beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_base_type_brackets_same_depth ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBaseTypeBracketsSameDepthSliceViolation {
	int[] alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_brace_initializer ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBraceInitializerSliceViolation {
	int x[] = {1, 2}, y = 3; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_var_bracket_index_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarBracketIndexInitSliceViolation {
	void m(int[][] arr, int i) {
		final int x[] = arr[i], y = 3; // violation: Array brackets must be on the type, not after 'x'.
	}
}
// === end ===

// === case: multi_var_field_sorting_cascade ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarFieldSortingCascadeSliceViolation {
	int beta[], alpha[]; // violation: Array brackets must be on the type, not after 'beta'. // violation: Array brackets must be on the type, not after 'alpha'.
}
// === end ===

// === case: multi_var_function_call_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarFunctionCallInitSliceViolation {
	int[] foo(int a, int b) {
		return null;
	}

	void m(int a, int b) {
		final int x[] = foo(a, b), y = 3; // violation: Array brackets must be on the type, not after 'x'.
	}
}
// === end ===

// === case: multi_var_gap_annotation_between_sibling_bracket_pairs ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapAnnotationBetweenSiblingBracketPairsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int alpha[][], beta[] @A []; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_gap_annotation_on_own_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapAnnotationOnOwnBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int alpha @A [], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_gap_annotation_on_sibling_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapAnnotationOnSiblingBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int alpha[], beta @A []; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_gap_comment_inside_brackets ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapCommentInsideBracketsSliceViolation {
	int alpha[/* note */], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_gap_comment_own ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapCommentOwnSliceViolation {
	int alpha /* note */ [], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_gap_comment_sibling ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarGapCommentSiblingSliceViolation {
	int alpha[], beta /* note */ []; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_mixed_depth_declarator_starts_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthDeclaratorStartsLineSliceViolation {
	int alpha,
			beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_mixed_depth_for_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthForInitSliceViolation {
	void m(int[] first, int[][] grid, boolean cond) {
		for (int alpha[] = first, beta[][] = grid; cond; alpha = first) // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
			break;
	}
}
// === end ===

// === case: multi_var_mixed_depth_in_call_argument_lambda ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthInCallArgumentLambdaSliceViolation {
	void m() {
		run(() -> { final int alpha[], beta; }); // violation: Array brackets must be on the type, not after 'alpha'.
	}

	void run(Runnable task) {
		task.run();
	}
}
// === end ===

// === case: multi_var_mixed_depth_none_then_two ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthNoneThenTwoSliceViolation {
	int alpha, beta[][]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_mixed_depth_one_then_two ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthOneThenTwoSliceViolation {
	int alpha[], beta[][]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_mixed_depth_three_first ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthThreeFirstSliceViolation {
	int alpha[][], beta[], gamma[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===

// === case: multi_var_mixed_depth_three_last ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthThreeLastSliceViolation {
	int alpha[], beta[], gamma[][]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===

// === case: multi_var_mixed_depth_three_middle ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthThreeMiddleSliceViolation {
	int alpha[], beta[][], gamma[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===

// === case: multi_var_mixed_depth_three_none_in_middle ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthThreeNoneInMiddleSliceViolation {
	int alpha[], beta, gamma[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===

// === case: multi_var_mixed_depth_two_then_none ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthTwoThenNoneSliceViolation {
	int alpha[][], beta; // violation: Array brackets must be on the type, not after 'alpha'.
}
// === end ===

// === case: multi_var_mixed_depth_two_then_one ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthTwoThenOneSliceViolation {
	int alpha[][], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_mixed_depth_type_on_earlier_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarMixedDepthTypeOnEarlierLineSliceViolation {
	int
			alpha[], beta; // violation: Array brackets must be on the type, not after 'alpha'.
}
// === end ===

// === case: multi_var_own_brackets_on_next_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarOwnBracketsOnNextLineSliceViolation {
	int alpha
			[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_own_last_bracket_pair_on_next_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarOwnLastBracketPairOnNextLineSliceViolation {
	int alpha[] // violation: Array brackets must be on the type, not after 'alpha'.
			[], beta[][]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_prev ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarPrevSliceViolation {
	int alpha, beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_adjacent_declarations ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthAdjacentDeclarationsSliceViolation {
	int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
	long delta[]; // violation: Array brackets must be on the type, not after 'delta'.
	short epsilon[], gamma[]; // violation: Array brackets must be on the type, not after 'epsilon'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===