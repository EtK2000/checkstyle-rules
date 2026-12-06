package com.etk2000.checkstyle.inputs.arraytypestyle;

// === case: multi_var_same_depth_anonymous_class_field ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthAnonymousClassFieldSliceViolation {
	private final Object holder = new Object() {
		int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
	};
}
// === end ===

// === case: multi_var_same_depth_array_valued_annotation ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthArrayValuedAnnotationSliceViolation {
	@SuppressWarnings({"rawtypes", "unused"})
	int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_block_comment_spans_lines ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthBlockCommentSpansLinesSliceViolation {
	int alpha[] /* note // violation: Array brackets must be on the type, not after 'alpha'.
			more */, beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_brace_init_with_commas ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthBraceInitWithCommasSliceViolation {
	int alpha[] = {1, 2}, beta[] = {3, 4}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_call_init_with_commas ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCallInitWithCommasSliceViolation {
	void m() {
		final int alpha[] = pair(1, 2), beta[] = pair(3, 4); // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}

	private int[] pair(int first, int second) {
		return new int[]{first, second};
	}
}
// === end ===

// === case: multi_var_same_depth_cast_and_ternary_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCastAndTernaryInitSliceViolation {
	void m(Object source, int[] first, int[] second, boolean cond) {
		final int alpha[] = (int[]) source, beta[] = cond ? first : second; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: multi_var_same_depth_char_init_with_comma ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCharInitWithCommaSliceViolation {
	char alpha[] = {','}, beta[] = {'\''}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_comma_on_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCommaOnNextLineSliceViolation {
	int alpha[] // violation: Array brackets must be on the type, not after 'alpha'.
			, beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_comment_after_comma ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCommentAfterCommaSliceViolation {
	int alpha[], /* note */ beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_comment_after_type ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCommentAfterTypeSliceViolation {
	int /* note */ alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_comment_between_declarators ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthCommentBetweenDeclaratorsSliceViolation {
	int alpha[] /* [], note */, beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_declaration_annotation ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthDeclarationAnnotationSliceViolation {
	@Deprecated
	int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_declarators_on_two_lines ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthDeclaratorsOnTwoLinesSliceViolation {
	int alpha[], // violation: Array brackets must be on the type, not after 'alpha'.
			beta[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_enum_field ===
@SuppressWarnings("unused")
enum InputArrayTypeStyleMultiVarSameDepthEnumFieldSliceViolation {
	FIRST;

	int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_field ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthFieldSliceViolation {
	int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_for_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthForInitSliceViolation {
	void m(int[] first, int[] second, boolean cond) {
		for (int alpha[] = first, beta[] = second; cond; alpha = beta) // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
			break;
	}
}
// === end ===

// === case: multi_var_same_depth_for_init_call_with_commas ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthForInitCallWithCommasSliceViolation {
	void m(boolean cond) {
		for (int alpha[] = pair(1, 2), beta[] = pair(3, 4); cond; alpha = beta) // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
			break;
	}

	private int[] pair(int first, int second) {
		return new int[]{first, second};
	}
}
// === end ===

// === case: multi_var_same_depth_generic ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthGenericSliceViolation {
	List<String> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_in_call_argument_lambda ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthInCallArgumentLambdaSliceViolation {
	void m() {
		run(() -> { final int alpha[], beta[]; }); // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
	}

	void run(Runnable task) {
		task.run();
	}
}
// === end ===

// === case: multi_var_same_depth_index_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthIndexInitSliceViolation {
	void m(int[][] grid) {
		final int alpha[] = grid[0], beta[] = grid[1]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: multi_var_same_depth_initializer_spans_lines ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthInitializerSpansLinesSliceViolation {
	int alpha[] = {1, // violation: Array brackets must be on the type, not after 'alpha'.
			2}, beta[] = {3}; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_interface_constant ===
@SuppressWarnings("unused")
interface InputArrayTypeStyleMultiVarSameDepthInterfaceConstantSliceViolation {
	int ALPHA[] = {1}, BETA[] = {2}; // violation: Array brackets must be on the type, not after 'ALPHA'. // violation: Array brackets must be on the type, not after 'BETA'.
}
// === end ===

// === case: multi_var_same_depth_lambda_body_local ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthLambdaBodyLocalSliceViolation {
	void m() {
		final Runnable task = () -> {
			final int alpha[] = {1}, beta[] = {2}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
			alpha[0] = beta[0];
		};
		task.run();
	}
}
// === end ===

// === case: multi_var_same_depth_local_array_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthLocalArrayInitSliceViolation {
	void multiVarSame() {
		final int alpha[] = {1}, beta[] = {2}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: multi_var_same_depth_method_ref_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthMethodRefInitSliceViolation {
	Runnable alpha[] = {System::gc}, beta[] = {}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_mixed_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthMixedInitSliceViolation {
	int alpha[] = {1}, beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_nested_generic ===
// imports: java.util.List
// imports: java.util.Map
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthNestedGenericSliceViolation {
	Map<String, List<Integer>> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_qualified_generic ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthQualifiedGenericSliceViolation {
	static class Box {
		static class Item<T> {}
	}

	Box.Item<String> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_record_static_field ===
@SuppressWarnings("unused")
record InputArrayTypeStyleMultiVarSameDepthRecordStaticFieldSliceViolation() {
	static int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_space_between_bracket_pairs ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthSpaceBetweenBracketPairsSliceViolation {
	int alpha[] [], beta[][]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_static_final_constant ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthStaticFinalConstantSliceViolation {
	private static final int ALPHA[] = {1}, BETA[] = {2}; // violation: Array brackets must be on the type, not after 'ALPHA'. // violation: Array brackets must be on the type, not after 'BETA'.
}
// === end ===

// === case: multi_var_same_depth_static_initializer_local ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthStaticInitializerLocalSliceViolation {
	static {
		final int alpha[] = {1}, beta[] = {2}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: multi_var_same_depth_string_init_with_comma ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthStringInitWithCommaSliceViolation {
	String alpha[] = {","}, beta[] = {"z"}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_supplementary_char_before_type ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthSupplementaryCharBeforeTypeSliceViolation {
	/* 𝒜 */ int alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_switch_rule_local ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthSwitchRuleLocalSliceViolation {
	void m(int key) {
		switch (key) {
			case 1 -> {
				final int alpha[] = {1}, beta[] = {2}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
				alpha[0] = beta[0];
			}
			default -> System.gc();
		}
	}
}
// === end ===

// === case: multi_var_same_depth_tab_between_type_and_name ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTabBetweenTypeAndNameSliceViolation {
	int	alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_text_block_in_first_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTextBlockInFirstInitSliceViolation {
	String alpha[] = {"""
			x"""}, beta[] = {"y"}; // violation@opener: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_text_block_in_last_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTextBlockInLastInitSliceViolation {
	String alpha[] = {"x"}, beta[] = {"""
			y"""}; // violation@opener: Array brackets must be on the type, not after 'alpha'. // violation@opener: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_three_declarators ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthThreeDeclaratorsSliceViolation {
	int alpha[], beta[], gamma[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'. // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===

// === case: multi_var_same_depth_trailing_line_comment ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTrailingLineCommentSliceViolation {
	int alpha[], beta[]; // gamma[], delta // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_two_dim ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTwoDimSliceViolation {
	int alpha[][], beta[][]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_two_dim_nested_brace_init ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTwoDimNestedBraceInitSliceViolation {
	int alpha[][] = {{1, 2}, {3}}, beta[][] = {{4}}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_type_args_with_brackets ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTypeArgsWithBracketsSliceViolation {
	List<int[]> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_type_on_previous_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTypeOnPreviousLineSliceViolation {
	void m() {
		final int
				alpha[] = {1}, beta[] = {2}; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: multi_var_same_depth_type_use_annotation_in_type_args ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthTypeUseAnnotationInTypeArgsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	List<@A String> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_whitespace_before_brackets ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthWhitespaceBeforeBracketsSliceViolation {
	int alpha [], beta []; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_whitespace_inside_first_brackets ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthWhitespaceInsideFirstBracketsSliceViolation {
	int alpha[ ], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_whitespace_inside_later_brackets ===
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthWhitespaceInsideLaterBracketsSliceViolation {
	int alpha[], beta[ ]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_same_depth_wildcard_generic ===
// imports: java.util.List
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSameDepthWildcardGenericSliceViolation {
	List<? extends Number> alpha[], beta[]; // violation: Array brackets must be on the type, not after 'alpha'. // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_sibling_brackets_on_next_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSiblingBracketsOnNextLineSliceViolation {
	int alpha[], beta // violation: Array brackets must be on the type, not after 'alpha'.
			[]; // violation: Array brackets must be on the type, not after 'beta'.
}
// === end ===

// === case: multi_var_spanning_brace_init_on_single_line ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarSpanningBraceInitOnSingleLineSliceViolation {
	void m() {
		final int x[] = {1, // violation: Array brackets must be on the type, not after 'x'.
				2}, y = 3;
	}
}
// === end ===

// === case: multi_var_string_escaped_quote ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarStringEscapedQuoteSliceViolation {
	String x[] = {"a\"b"}, y = "z"; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_var_string_literal_init ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarStringLiteralInitSliceViolation {
	String x[] = {","}, y = "z"; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: multi_var_with_initializer ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleMultiVarWithInitializerSliceViolation {
	int gamma[] = {1}, delta = 2; // violation: Array brackets must be on the type, not after 'gamma'.
}
// === end ===