package com.etk2000.checkstyle.inputs.redundantcast;

// === case: block_comment_after_subject_in_wrap ===
class InputRedundantCastCommentAfterSubjectSliceViolation {
	int m(String s) {
		return /* legacy */ s.length();
	}
}
// === end ===

// === case: block_comment_both_sides_of_subject ===
class InputRedundantCastCommentBothSidesSliceViolation {
	int m(String s) {
		return /* a */ /* b */ s.length();
	}
}
// === end ===

// === case: block_comment_hides_method_call ===
class InputRedundantCastBlockCommentHidesCallSliceViolation {
	String foo(String x) {
		return x;
	}

	int m(String s) {
		return foo /* note */(s).length();
	}
}
// === end ===

// === case: block_comment_in_receiver_wrap ===
class InputRedundantCastBlockCommentInReceiverSliceViolation {
	int m(String s) {
		return /* note */ s.length();
	}
}
// === end ===

// === case: block_comment_in_receiver_wrap_no_space ===
class InputRedundantCastCommentInWrapNoSpaceSliceViolation {
	int m(String s) {
		return/* note */ s.length();
	}
}
// === end ===

// === case: cast_with_inline_block_comment ===
class InputRedundantCastInlineBlockCommentSliceViolation {
	void m() {
		final String s = /* preserved */ null;
	}
}
// === end ===

// === case: cast_with_leading_block_comment ===
class InputRedundantCastLeadingBlockCommentSliceViolation {
	void m() {
		/* leading */ final String s = null;
	}
}
// === end ===

// === case: cast_with_two_block_comments ===
class InputRedundantCastTwoBlockCommentsSliceViolation {
	void m() {
		final String s = /* a */ /* b */ null;
	}
}
// === end ===

// === case: compound_assignment_band ===
class InputRedundantCastCompoundBandSliceViolation {
	void m(long x, int y) {
		x &= y;
	}
}
// === end ===

// === case: compound_assignment_bor ===
class InputRedundantCastCompoundBorSliceViolation {
	void m(long x, int y) {
		x |= y;
	}
}
// === end ===

// === case: compound_assignment_bsr ===
class InputRedundantCastCompoundBsrSliceViolation {
	void m(long x, int y) {
		x >>>= y;
	}
}
// === end ===

// === case: compound_assignment_bxor ===
class InputRedundantCastCompoundBxorSliceViolation {
	void m(long x, int y) {
		x ^= y;
	}
}
// === end ===

// === case: compound_assignment_div ===
class InputRedundantCastCompoundDivSliceViolation {
	void m(long x, int y) {
		x /= y;
	}
}
// === end ===

// === case: compound_assignment_minus ===
class InputRedundantCastCompoundMinusSliceViolation {
	void m(long x, int y) {
		x -= y;
	}
}
// === end ===

// === case: compound_assignment_mod ===
class InputRedundantCastCompoundModSliceViolation {
	void m(long x, int y) {
		x %= y;
	}
}
// === end ===

// === case: compound_assignment_plus ===
class InputRedundantCastCompoundPlusSliceViolation {
	void m(long x, int y) {
		x += y;
	}
}
// === end ===

// === case: compound_assignment_plus_double_target ===
class InputRedundantCastCompoundPlusDoubleTargetSliceViolation {
	void m(double d, int y) {
		d += y;
	}
}
// === end ===

// === case: compound_assignment_sl ===
class InputRedundantCastCompoundSlSliceViolation {
	void m(long x, int y) {
		x <<= y;
	}
}
// === end ===

// === case: compound_assignment_sr ===
class InputRedundantCastCompoundSrSliceViolation {
	void m(long x, int y) {
		x >>= y;
	}
}
// === end ===

// === case: compound_assignment_star ===
class InputRedundantCastCompoundStarSliceViolation {
	void m(long x, int y) {
		x *= y;
	}
}
// === end ===

// === case: division_before_relocated_comment ===
class InputRedundantCastDivisionBeforeCommentSliceViolation {
	int m(int a, int b) {
		return a/ /* round down */ b;
	}
}
// === end ===

// === case: division_before_wrapped_cast_comment ===
class InputRedundantCastDivisionBeforeWrappedCommentSliceViolation {
	int m(int a, int i) {
		return a/ /* c */ i*2;
	}
}
// === end ===

// === case: double_wrap_receiver ===
class InputRedundantCastDoubleWrapReceiverSliceViolation {
	int m(String s) {
		return s.length();
	}
}
// === end ===

// === case: escaped_comment_end_skipped ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputRedundantCastEscapedCommentEndSkippedSliceViolation {
	int m(String s) {
		return ((String) /* first \u002a\u002f name()).concat((String) /* second */ s).length();
	}
}
// === end ===

// === case: instanceof_after_receiver_wrap ===
class InputRedundantCastInstanceofAfterWrapSliceViolation {
	boolean m(String s) {
		return s instanceof Object;
	}
}
// === end ===

// === case: line_comment_between_cast_and_subject ===
// skip-reason: cannot remove the cast: the text it spans cannot be rewritten without losing a comment or a literal
class InputRedundantCastLineCommentBeforeSubjectSliceViolation {
	void m(String s) {
		final String t = (String)
				// note
				s;
	}
}
// === end ===

// === case: multi_line_cast_parens ===
class InputRedundantCastMultiLineCastParensSliceViolation {
	void m(String s) {
		final String t = s;
	}
}
// === end ===

// === case: multi_line_receiver_wrap_dot_below ===
class InputRedundantCastMultiLineReceiverWrapSliceViolation {
	int m(String s) {
		return s
				.length();
	}
}
// === end ===

// === case: multi_line_receiver_wrap_open_above ===
class InputRedundantCastMultiLineWrapOpenSliceViolation {
	int m(String s) {
		return s.length();
	}
}
// === end ===

// === case: multi_line_subject_below ===
class InputRedundantCastMultiLineSubjectBelowSliceViolation {
	void m(String s) {
		final String t = s;
	}
}
// === end ===

// === case: null_cast_assignment ===
class InputRedundantCastNullAssignmentSliceViolation {
	void m() {
		final String s = null;
	}
}
// === end ===

// === case: null_cast_assignment_different_target ===
class InputRedundantCastNullDifferentTargetSliceViolation {
	void m() {
		final Object o = null;
	}
}
// === end ===

// === case: null_cast_return ===
class InputRedundantCastNullReturnSliceViolation {
	String m() {
		return null;
	}
}
// === end ===

// === case: null_cast_return_different ===
class InputRedundantCastNullReturnDifferentSliceViolation {
	Object m() {
		return null;
	}
}
// === end ===

// === case: outer_paren_at_line_start ===
class InputRedundantCastOuterParenLineStartSliceViolation {
	void m(String s) {
s.length();
	}
}
// === end ===

// === case: path_a_prior_line_ident_rejected ===
class InputRedundantCastPriorLineIdentSliceViolation {
	String foo(String x) {
		return x;
	}

	int m(String s) {
		return foo
(s).length();
	}
}
// === end ===

// === case: path_b_inner_string_literal ===
class InputRedundantCastPathBInnerStringSliceViolation {
	String m() {
		return "x";
	}
}
// === end ===

// === case: path_b_outer_not_adjacent ===
class InputRedundantCastPathBOuterNotAdjacentSliceViolation {
	String m(String s) {
		return s;
	}
}
// === end ===

// === case: receiver_wrap_line_comment_after_subject ===
class InputRedundantCastReceiverWrapLineCommentSliceViolation {
	int m(String s) {
		return (s
				// note
				).length();
	}
}
// === end ===

// === case: return_with_trailing_block_comment ===
class InputRedundantCastReturnTrailingCommentSliceViolation {
	int m(String s) {
		return /* note */s.length();
	}
}
// === end ===

// === case: same_type_cast_array_one ===
class InputRedundantCastSameTypeArrayOneSliceViolation {
	void m(String[] arr) {
		final Object o = arr;
	}
}
// === end ===

// === case: same_type_cast_catch_parameter ===
class InputRedundantCastSameTypeCastCatchParameterSliceViolation {
	void m() {
		try {
			run();
		}
		catch (IllegalStateException e) {
			takesString(e.getMessage());
		}
	}
}
// === end ===

// === case: same_type_cast_field ===
class InputRedundantCastSameTypeFieldRefSliceViolation {
	int sameField;

	void m() {
		final int x = sameField;
	}
}
// === end ===

// === case: same_type_cast_foreach ===
// imports: java.util.List
class InputRedundantCastSameTypeForeachSliceViolation {
	void m(List<String> list) {
		for (String s : list)
			System.out.println(s);
	}
}
// === end ===

// === case: same_type_cast_forinit ===
class InputRedundantCastSameTypeForInitSliceViolation {
	void m() {
		for (int i = 0; i < 10; i++)
			System.out.println(i);
	}
}
// === end ===

// === case: same_type_cast_generic ===
// imports: java.util.List
class InputRedundantCastSameTypeGenericSliceViolation {
	void m(List<String> l) {
		final Object o = l;
	}
}
// === end ===

// === case: same_type_cast_new ===
class InputRedundantCastSameTypeNewSliceViolation {
	void m() {
		final Object x = new InputRedundantCastSameTypeNewSliceViolation();
	}
}
// === end ===

// === case: same_type_cast_parameter ===
class InputRedundantCastSameTypeParameterSliceViolation {
	void m(String s) {
		final String x = s;
	}
}
// === end ===

// === case: same_type_cast_pattern_variable_in_then_branch ===
class InputRedundantCastSameTypeCastPatternVariableInThenBranchSliceViolation {
	void m(Object o) {
		if (o instanceof String s)
			takesString(s);
	}
}
// === end ===

// === case: same_type_cast_raw_list ===
// imports: java.util.List
class InputRedundantCastSameTypeRawListSliceViolation {
	void m(List raw) {
		final Object o = raw;
	}
}
// === end ===

// === case: same_type_cast_receiver_paren ===
class InputRedundantCastReceiverParenSliceViolation {
	int m(String s) {
		return s.length();
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_dollar_id ===
class InputRedundantCastDollarIdSliceViolation {
	void foo$(String x) {}

	void m(String s) {
		foo$(s);
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_line_start ===
class InputRedundantCastReceiverParenLineStartSliceViolation {
	int m(String s) {
		return
s.length();
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_no_dot ===
class InputRedundantCastReceiverParenNoDotSliceViolation {
	String m(String s) {
		return s;
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_return_no_space ===
class InputRedundantCastReceiverParenReturnNoSpaceSliceViolation {
	int m(String s) {
		return s.length();
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_string_with_parens ===
class InputRedundantCastReceiverParenStringSliceViolation {
	int m() {
		return "x)y".length();
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_throw ===
class InputRedundantCastReceiverParenThrowSliceViolation extends RuntimeException {
	static void m(InputRedundantCastReceiverParenThrowSliceViolation e) {
		throw e.self();
	}

	InputRedundantCastReceiverParenThrowSliceViolation self() {
		return this;
	}
}
// === end ===

// === case: same_type_cast_receiver_paren_yield ===
class InputRedundantCastReceiverParenYieldSliceViolation {
	int m(int n, String s) {
		return switch (n) {
			case 1 -> {
				yield s.length();
			}
			default -> 0;
		};
	}
}
// === end ===

// === case: same_type_cast_resource ===
// imports: java.io.Closeable
class InputRedundantCastSameTypeCastResourceSliceViolation {
	void m() throws Exception {
		try (Closeable c = open()) {
			takesObject(c);
		}
	}
}
// === end ===

// === case: same_type_cast_return_no_space_no_wrap ===
class InputRedundantCastReturnNoSpaceNoWrapSliceViolation {
	String m(String s) {
		return s;
	}
}
// === end ===

// === case: same_type_cast_this ===
class InputRedundantCastSameTypeThisSliceViolation {
	InputRedundantCastSameTypeThisSliceViolation m() {
		return this;
	}
}
// === end ===

// === case: same_type_cast_this_enum_constant_body ===
enum InputRedundantCastSameTypeThisEnumConstantBodySliceViolation {
	A {
		@Override
		Object self() {
			return this;
		}
	};

	abstract Object self();
}
// === end ===

// === case: same_type_cast_this_local_class ===
class InputRedundantCastSameTypeThisLocalClassSliceViolation {
	void m() {
		class Local {
			Object self() {
				return this;
			}
		}
	}
}
// === end ===

// === case: same_type_cast_variable_int ===
class InputRedundantCastSameTypeVarIntSliceViolation {
	void m() {
		final int x = 5;
		final int y = x;
	}
}
// === end ===

// === case: same_type_cast_variable_string ===
class InputRedundantCastSameTypeVarStringSliceViolation {
	void m() {
		final String s = "hi";
		final String t = s;
	}
}
// === end ===

// === case: same_type_field_char ===
class InputRedundantCastSameTypeCharFieldSliceViolation {
	char x = 'a';
}
// === end ===

// === case: same_type_field_double ===
class InputRedundantCastSameTypeDoubleFieldSliceViolation {
	double x = 5.0;
}
// === end ===

// === case: same_type_field_float ===
class InputRedundantCastSameTypeFloatFieldSliceViolation {
	float x = 5.0f;
}
// === end ===

// === case: same_type_field_int ===
class InputRedundantCastSameTypeIntFieldSliceViolation {
	int x = 5;
}
// === end ===

// === case: same_type_field_long ===
class InputRedundantCastSameTypeLongFieldSliceViolation {
	long x = 5L;
}
// === end ===

// === case: same_type_field_string ===
class InputRedundantCastSameTypeStringFieldSliceViolation {
	String x = "hi";
}
// === end ===

// === case: same_type_nested_cast ===
class InputRedundantCastSameTypeNestedSliceViolation {
	void m(Object obj) {
		final String s = (String) obj;
	}
}
// === end ===

// === case: sibling_cast_both_operands_reports_only_the_right_one ===
class InputRedundantCastSiblingCastBothOperandsReportsOnlyTheRightOneSliceViolation {
	void m(int a, int b) {
		takesDouble((double) a / b);
	}
}
// === end ===

// === case: sibling_cast_three_operand_chain ===
class InputRedundantCastSiblingCastThreeOperandChainSliceViolation {
	void m(int a, int b, int c) {
		takesLong((long) a * b * (long) c);
	}
}
// === end ===

// === case: sibling_double_literal ===
class InputRedundantCastSiblingDoubleSliceViolation {
	void m() {
		final int x = 5;
		final double d = x * 1.5;
	}
}
// === end ===

// === case: sibling_double_literal_long_cast ===
class InputRedundantCastSiblingDoubleLongCastSliceViolation {
	void m(int x) {
		final double d = x * 1.5;
	}
}
// === end ===

// === case: sibling_float_literal ===
class InputRedundantCastSiblingFloatSliceViolation {
	void m() {
		final int x = 5;
		final float d = x * 1.5f;
	}
}
// === end ===

// === case: sibling_long_literal ===
class InputRedundantCastSiblingLongLiteralSliceViolation {
	void m() {
		final int x = 5;
		final long y = x * 100L;
	}
}
// === end ===

// === case: sibling_long_variable ===
class InputRedundantCastSiblingLongVarSliceViolation {
	void m() {
		final int x = 5;
		final long y = 10;
		final long z = x * y;
	}
}
// === end ===

// === case: sibling_wider_comparison ===
class InputRedundantCastSiblingComparisonSliceViolation {
	void m() {
		final int x = 5;
		final long y = 10;
		final boolean b = x == y;
	}
}
// === end ===

// === case: string_escape_quote ===
class InputRedundantCastStringEscapeQuoteSliceViolation {
	int m() {
		return "a\")b".length();
	}
}
// === end ===

// === case: supplementary_identifier_after_return ===
class InputRedundantCastSupplementaryIdentifierSliceViolation {
	String m(String 𝒜) {
		return 𝒜;
	}
}
// === end ===

// === case: supplementary_identifier_before_instanceof ===
class InputRedundantCastSupplementaryBeforeInstanceofSliceViolation {
	boolean m(String 𝒜) {
		return 𝒜 instanceof Object;
	}
}
// === end ===

// === case: ternary_both_branches_cast_reports_only_the_false_branch ===
class InputRedundantCastTernaryBothBranchesCastReportsOnlyTheFalseBranchSliceViolation {
	void m(boolean flag, int x, int y) {
		takesLong(flag ? (long) x : y);
	}
}
// === end ===

// === case: ternary_false_branch ===
class InputRedundantCastTernaryFalseBranchSliceViolation {
	void m(boolean flag) {
		final int x = 5;
		final long y = flag ? 0L : x;
	}
}
// === end ===

// === case: ternary_return ===
class InputRedundantCastTernaryReturnSliceViolation {
	long m(boolean flag) {
		final int x = 5;
		return flag ? x : 0L;
	}
}
// === end ===

// === case: ternary_sibling_gate_var_target ===
class InputRedundantCastTernarySiblingGateVarTargetSliceViolation {
	void m(boolean flag, int x) {
		final var z = flag ? x : 1L;
	}
}
// === end ===

// === case: ternary_true_branch ===
class InputRedundantCastTernaryTrueBranchSliceViolation {
	void m(boolean flag) {
		final int x = 5;
		final long y = flag ? x : 0L;
	}
}
// === end ===

// === case: ternary_with_long_reassignment ===
class InputRedundantCastTernaryLongReassignSliceViolation {
	void m(boolean flag) {
		final int x = 5;
		final int z = 10;
		long y = 0;
		y = flag ? x : z;
	}
}
// === end ===

// === case: ternary_with_long_target ===
class InputRedundantCastTernaryLongTargetSliceViolation {
	void m(boolean flag) {
		final int x = 5;
		final int z = 10;
		final long y = flag ? x : z;
	}
}
// === end ===

// === case: text_block_holding_comment_opener_above_receiver_paren ===
class InputRedundantCastTextBlockHoldingCommentOpenerAboveReceiverParenSliceViolation {
	int m(String s) {
		final String text = """
/*
""";
		return s.length();
	}
}
// === end ===

// === case: two_casts_one_line ===
class InputRedundantCastTwoCastsOneLineSliceViolation {
	int m(String a, String b) {
		return a.length() + b.length();
	}
}
// === end ===

// === case: widening_byte_to_int ===
class InputRedundantCastWideningByteToIntSliceViolation {
	void m() {
		final byte b = 5;
		final int x = b;
	}
}
// === end ===

// === case: widening_byte_to_short ===
class InputRedundantCastWideningByteToShortSliceViolation {
	void m() {
		final byte b = 5;
		final short x = b;
	}
}
// === end ===

// === case: widening_char_to_int ===
class InputRedundantCastWideningCharToIntSliceViolation {
	void m() {
		final char c = 'a';
		final int x = c;
	}
}
// === end ===

// === case: widening_float_to_double ===
class InputRedundantCastWideningFloatToDoubleSliceViolation {
	void m() {
		final float f = 5.0f;
		final double x = f;
	}
}
// === end ===

// === case: widening_in_return ===
class InputRedundantCastWideningInReturnSliceViolation {
	long m() {
		final int x = 5;
		return x;
	}
}
// === end ===

// === case: widening_in_return_wider ===
class InputRedundantCastWideningInReturnWiderSliceViolation {
	double m() {
		final int x = 5;
		return x;
	}
}
// === end ===

// === case: widening_in_standalone_assign ===
class InputRedundantCastWideningStandaloneAssignSliceViolation {
	void m() {
		final int x = 5;
		long y = 0;
		y = x;
	}
}
// === end ===

// === case: widening_int_to_double ===
class InputRedundantCastWideningIntToDoubleSliceViolation {
	void m() {
		final int x = 5;
		final double widened = x;
	}
}
// === end ===

// === case: widening_int_to_float ===
class InputRedundantCastWideningIntToFloatSliceViolation {
	void m() {
		final int x = 5;
		final float widened = x;
	}
}
// === end ===

// === case: widening_int_to_long ===
class InputRedundantCastWideningIntToLongSliceViolation {
	void m() {
		final int x = 5;
		final long widened = x;
	}
}
// === end ===

// === case: widening_long_to_double ===
class InputRedundantCastWideningLongToDoubleSliceViolation {
	void m() {
		final long x = 5L;
		final double d = x;
	}
}
// === end ===

// === case: widening_long_to_float ===
class InputRedundantCastWideningLongToFloatSliceViolation {
	void m() {
		final long x = 5L;
		final float f = x;
	}
}
// === end ===

// === case: widening_on_parameter ===
class InputRedundantCastWideningOnParameterSliceViolation {
	void m(int x) {
		final long y = x;
	}
}
// === end ===

// === case: widening_short_to_int ===
class InputRedundantCastWideningShortToIntSliceViolation {
	void m() {
		final short s = 5;
		final int x = s;
	}
}
// === end ===

// === case: widening_short_to_long ===
class InputRedundantCastWideningShortToLongSliceViolation {
	void m() {
		final short s = 5;
		final long x = s;
	}
}
// === end ===

// === case: wrap_keeps_comment_inside_subject ===
class InputRedundantCastCommentInsideSubjectSliceViolation {
	static class Foo {
		int hash() {
			return 0;
		}
	}

	int m() {
		return new Foo(/* note */).hash();
	}
}
// === end ===

// === case: wrap_keeps_multi_line_subject ===
class InputRedundantCastMultiLineSubjectWrapSliceViolation {
	abstract static class Base {
		abstract String name();

		abstract int size();
	}

	String m() {
		return (new Base() {
			@Override
			String name() {
				return "x";
			}

			@Override
			int size() {
				return 1;
			}
		}).name();
	}
}
// === end ===