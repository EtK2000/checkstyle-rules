// === case: line_comment_between_cast_and_subject ===
// skip-reason: cannot remove the cast: the text it spans cannot be rewritten without losing a comment or a literal
class InputRedundantCastLineCommentBeforeSubjectSliceViolation {
	void m(String s) {
		final var t = (String)
				// note
				s;
	}
}
// === end ===

// === case: multi_line_cast_parens ===
class InputRedundantCastMultiLineCastParensSliceViolation {
	void m(String s) {
		final var t = s;
	}
}
// === end ===

// === case: multi_line_subject_below ===
class InputRedundantCastMultiLineSubjectBelowSliceViolation {
	void m(String s) {
		final var t = s;
	}
}
// === end ===

// === case: same_type_cast_field ===
class InputRedundantCastSameTypeFieldRefSliceViolation {
	int sameField;

	void m() {
		final var x = sameField;
	}
}
// === end ===

// === case: same_type_cast_foreach ===
// imports: java.util.List
class InputRedundantCastSameTypeForeachSliceViolation {
	void m(List<String> list) {
		for (var s : list)
			System.out.println(s);
	}
}
// === end ===

// === case: same_type_cast_forinit ===
class InputRedundantCastSameTypeForInitSliceViolation {
	void m() {
		for (var i = 0; i < 10; ++i)
			System.out.println(i);
	}
}
// === end ===

// === case: same_type_cast_parameter ===
class InputRedundantCastSameTypeParameterSliceViolation {
	void m(String s) {
		final var x = s;
	}
}
// === end ===

// === case: same_type_cast_variable_int ===
class InputRedundantCastSameTypeVarIntSliceViolation {
	void m() {
		final var x = 5;
		final var y = x;
	}
}
// === end ===

// === case: same_type_cast_variable_string ===
class InputRedundantCastSameTypeVarStringSliceViolation {
	void m() {
		final var s = "hi";
		final var t = s;
	}
}
// === end ===

// === case: same_type_field_long ===
class InputRedundantCastSameTypeLongFieldSliceViolation {
	long x = 5;
}
// === end ===

// === case: same_type_nested_cast ===
class InputRedundantCastSameTypeNestedSliceViolation {
	void m(Object obj) {
		final var s = (String) obj;
	}
}
// === end ===

// === case: sibling_double_literal ===
class InputRedundantCastSiblingDoubleSliceViolation {
	void m() {
		final var x = 5;
		final var d = x * 1.5;
	}
}
// === end ===

// === case: sibling_double_literal_long_cast ===
class InputRedundantCastSiblingDoubleLongCastSliceViolation {
	void m(int x) {
		final var d = x * 1.5;
	}
}
// === end ===

// === case: sibling_float_literal ===
class InputRedundantCastSiblingFloatSliceViolation {
	void m() {
		final var x = 5;
		final var d = x * 1.5f;
	}
}
// === end ===

// === case: sibling_long_literal ===
class InputRedundantCastSiblingLongLiteralSliceViolation {
	void m() {
		final var x = 5;
		final var y = x * 100L;
	}
}
// === end ===

// === case: sibling_long_variable ===
class InputRedundantCastSiblingLongVarSliceViolation {
	void m() {
		final var x = 5;
		final long y = 10;
		final var z = x * y;
	}
}
// === end ===

// === case: sibling_wider_comparison ===
class InputRedundantCastSiblingComparisonSliceViolation {
	void m() {
		final var x = 5;
		final long y = 10;
		final var b = x == y;
	}
}
// === end ===

// === case: ternary_false_branch ===
class InputRedundantCastTernaryFalseBranchSliceViolation {
	void m(boolean flag) {
		final var x = 5;
		final long y = flag ? 0 : x;
	}
}
// === end ===

// === case: ternary_return ===
class InputRedundantCastTernaryReturnSliceViolation {
	long m(boolean flag) {
		final var x = 5;
		return flag ? x : 0;
	}
}
// === end ===

// === case: ternary_true_branch ===
class InputRedundantCastTernaryTrueBranchSliceViolation {
	void m(boolean flag) {
		final var x = 5;
		final long y = flag ? x : 0;
	}
}
// === end ===

// === case: ternary_with_long_reassignment ===
class InputRedundantCastTernaryLongReassignSliceViolation {
	void m(boolean flag) {
		final var x = 5;
		final var z = 10;
		long y = 0;
		y = flag ? x : z;
	}
}
// === end ===

// === case: ternary_with_long_target ===
class InputRedundantCastTernaryLongTargetSliceViolation {
	void m(boolean flag) {
		final var x = 5;
		final var z = 10;
		final long y = flag ? x : z;
	}
}
// === end ===

// === case: text_block_holding_comment_opener_above_receiver_paren ===
class InputRedundantCastTextBlockHoldingCommentOpenerAboveReceiverParenSliceViolation {
	int m(String s) {
		final var text = """
/*
""";
		return s.length();
	}
}
// === end ===

// === case: widening_char_to_int ===
class InputRedundantCastWideningCharToIntSliceViolation {
	void m() {
		final var c = 'a';
		final int x = c;
	}
}
// === end ===

// === case: widening_float_to_double ===
class InputRedundantCastWideningFloatToDoubleSliceViolation {
	void m() {
		final var f = 5.0f;
		final double x = f;
	}
}
// === end ===

// === case: widening_in_return ===
class InputRedundantCastWideningInReturnSliceViolation {
	long m() {
		final var x = 5;
		return x;
	}
}
// === end ===

// === case: widening_in_return_wider ===
class InputRedundantCastWideningInReturnWiderSliceViolation {
	double m() {
		final var x = 5;
		return x;
	}
}
// === end ===

// === case: widening_in_standalone_assign ===
class InputRedundantCastWideningStandaloneAssignSliceViolation {
	void m() {
		final var x = 5;
		long y = 0;
		y = x;
	}
}
// === end ===

// === case: widening_int_to_double ===
class InputRedundantCastWideningIntToDoubleSliceViolation {
	void m() {
		final var x = 5;
		final double widened = x;
	}
}
// === end ===

// === case: widening_int_to_float ===
class InputRedundantCastWideningIntToFloatSliceViolation {
	void m() {
		final var x = 5;
		final float widened = x;
	}
}
// === end ===

// === case: widening_int_to_long ===
class InputRedundantCastWideningIntToLongSliceViolation {
	void m() {
		final var x = 5;
		final long widened = x;
	}
}
// === end ===

// === case: widening_long_to_double ===
class InputRedundantCastWideningLongToDoubleSliceViolation {
	void m() {
		final var x = 5L;
		final double d = x;
	}
}
// === end ===

// === case: widening_long_to_float ===
class InputRedundantCastWideningLongToFloatSliceViolation {
	void m() {
		final var x = 5L;
		final float f = x;
	}
}
// === end ===