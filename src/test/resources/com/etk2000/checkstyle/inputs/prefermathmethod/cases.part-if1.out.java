package com.etk2000.checkstyle.inputs.prefermathmethod;

// === case: if_abs_compound_assign ===
class InputPreferMathMethodIfAbsCompoundAssignSliceViolation {
	int m(int a, int r) {
		r -= Math.abs(a);
		return r;
	}
}
// === end ===

// === case: if_abs_decl_array_target ===
class InputPreferMathMethodIfAbsDeclArrayTargetSliceViolation {
	int m(int[] r, int i, int a) {
		r[i] = Math.abs(a);
		return r[i];
	}
}
// === end ===

// === case: if_abs_decl_ge ===
class InputPreferMathMethodIfAbsDeclGeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_ge_zero_left ===
class InputPreferMathMethodIfAbsDeclGeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_gt ===
class InputPreferMathMethodIfAbsDeclGtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_gt_zero_left ===
class InputPreferMathMethodIfAbsDeclGtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_le ===
class InputPreferMathMethodIfAbsDeclLeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_le_zero_left ===
class InputPreferMathMethodIfAbsDeclLeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_lt ===
class InputPreferMathMethodIfAbsDeclLtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_lt_zero_left ===
class InputPreferMathMethodIfAbsDeclLtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_this_target ===
class InputPreferMathMethodIfAbsDeclThisTargetSliceViolation {
	int x;

	int m(int a) {
		this.x = Math.abs(a);
		return x;
	}
}
// === end ===

// === case: if_abs_decl_zero_binary ===
class InputPreferMathMethodIfAbsDeclZeroBinarySliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_zero_double_refuses ===
// skip-reason: cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone
class InputPreferMathMethodIfAbsDeclZeroDoubleRefusesSliceViolation {
	double m(double a) {
		double r;
		if (a < 0.0)
			r = -a;
		else
			r = a;
		return r;
	}
}
// === end ===

// === case: if_abs_decl_zero_hex ===
class InputPreferMathMethodIfAbsDeclZeroHexSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_decl_zero_underscore ===
class InputPreferMathMethodIfAbsDeclZeroUnderscoreSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_ge ===
class InputPreferMathMethodIfAbsIfElseReturnGeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_ge_zero_left ===
class InputPreferMathMethodIfAbsIfElseReturnGeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_gt ===
class InputPreferMathMethodIfAbsIfElseReturnGtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_gt_zero_left ===
class InputPreferMathMethodIfAbsIfElseReturnGtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_le ===
class InputPreferMathMethodIfAbsIfElseReturnLeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_le_zero_left ===
class InputPreferMathMethodIfAbsIfElseReturnLeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt ===
class InputPreferMathMethodIfAbsIfElseReturnLtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt_braced_both ===
class InputPreferMathMethodIfAbsIfElseReturnLtBracedBothSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt_braced_cuddled ===
class InputPreferMathMethodIfAbsIfElseReturnLtBracedCuddledSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt_braced_else ===
class InputPreferMathMethodIfAbsIfElseReturnLtBracedElseSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt_braced_if ===
class InputPreferMathMethodIfAbsIfElseReturnLtBracedIfSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_if_else_return_lt_zero_left ===
class InputPreferMathMethodIfAbsIfElseReturnLtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_pre_increment ===
class InputPreferMathMethodIfAbsPreIncrementSliceViolation {
	int m(int i, int r) {
		r = Math.abs(++i);
		return r;
	}
}
// === end ===

// === case: if_abs_trailing_return_ge ===
class InputPreferMathMethodIfAbsTrailingReturnGeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_ge_zero_left ===
class InputPreferMathMethodIfAbsTrailingReturnGeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_gt ===
class InputPreferMathMethodIfAbsTrailingReturnGtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_gt_zero_left ===
class InputPreferMathMethodIfAbsTrailingReturnGtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_le ===
class InputPreferMathMethodIfAbsTrailingReturnLeSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_le_zero_left ===
class InputPreferMathMethodIfAbsTrailingReturnLeZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_lt ===
class InputPreferMathMethodIfAbsTrailingReturnLtSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_lt_braced ===
class InputPreferMathMethodIfAbsTrailingReturnLtBracedSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_abs_trailing_return_lt_zero_left ===
class InputPreferMathMethodIfAbsTrailingReturnLtZeroLeftSliceViolation {
	int m(int a) {
		return Math.abs(a);
	}
}
// === end ===

// === case: if_comparison_not_equality ===
class InputPreferMathMethodIfComparisonNotEqualitySliceViolation {
	int m(int a, int b) {
		return Math.min(a, b);
	}
}
// === end ===

// === case: if_condition_holds_a_ternary ===
class InputPreferMathMethodIfConditionHoldsATernarySliceViolation {
	int m(boolean[] flags, int a, int b, int r) {
		if (flags[Math.max(a, b)])
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_init_overwrite_merge_into_decl ===
class InputPreferMathMethodIfInitOverwriteMergeIntoDeclSliceViolation {
	void m(int a, int b) {
		var r = Math.max(a, b);
		System.out.println(r);
	}
}
// === end ===

// === case: if_max_allman_both ===
class InputPreferMathMethodIfMaxAllmanBothSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_array_access_operands ===
class InputPreferMathMethodIfMaxArrayAccessOperandsSliceViolation {
	int m(int[] arr, int i, int j, int r) {
		r = Math.max(arr[i], arr[j]);
		return r;
	}
}
// === end ===

// === case: if_max_array_target_split_by_comment_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxArrayTargetSplitByCommentRefusesSliceViolation {
	void m(int a, int b, int[] r, int i) {
		if (a > b)
			r[/* idx */
					i] = a;
		else
			r[i] = b;
	}
}
// === end ===

// === case: if_max_bare_return_below_no_collapse ===
class InputPreferMathMethodIfMaxBareReturnBelowNoCollapseSliceViolation {
	void m(int a, int b) {
		int r;
		r = Math.max(a, b);
		return;
	}
}
// === end ===

// === case: if_max_char_literal_comment_marker_operand ===
class InputPreferMathMethodIfMaxCharLiteralCommentMarkerOperandSliceViolation {
	int m(char c, int r) {
		r = Math.max(c, '/');
		return r;
	}
}
// === end ===

// === case: if_max_comment_before_else ===
class InputPreferMathMethodIfMaxCommentBeforeElseSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b); // pick the larger
	}
}
// === end ===

// === case: if_max_comment_before_trailing_return ===
class InputPreferMathMethodIfMaxCommentBeforeTrailingReturnSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b); // otherwise the other one
	}
}
// === end ===

// === case: if_max_comment_in_braced_then ===
class InputPreferMathMethodIfMaxCommentInBracedThenSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b); // a wins
	}
}
// === end ===

// === case: if_max_comment_inside_condition ===
class InputPreferMathMethodIfMaxCommentInsideConditionSliceViolation {
	int m(int a, int b, int r) {
		r = Math.max(a, b); // left
		return r;
	}
}
// === end ===

// === case: if_max_comment_unplaceable_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxCommentUnplaceableRefusesSliceViolation {
	int m(int a, int b) {
		int r;
		if (a > b) // prefer a
			r = a;
		else
			r = b;
		return r; /* note
		continues */
	}
}
// === end ===

// === case: if_max_compound_assign ===
class InputPreferMathMethodIfMaxCompoundAssignSliceViolation {
	int m(int r, int a, int b) {
		r += Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_bit_and ===
class InputPreferMathMethodIfMaxCompoundAssignBitAndSliceViolation {
	int m(int r, int a, int b) {
		r &= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_bit_or ===
class InputPreferMathMethodIfMaxCompoundAssignBitOrSliceViolation {
	int m(int r, int a, int b) {
		r |= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_bit_xor ===
class InputPreferMathMethodIfMaxCompoundAssignBitXorSliceViolation {
	int m(int r, int a, int b) {
		r ^= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_braced_both ===
class InputPreferMathMethodIfMaxCompoundAssignBracedBothSliceViolation {
	int m(int r, int a, int b) {
		r += Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_braced_cuddled ===
class InputPreferMathMethodIfMaxCompoundAssignBracedCuddledSliceViolation {
	int m(int r, int a, int b) {
		r += Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_braced_else ===
class InputPreferMathMethodIfMaxCompoundAssignBracedElseSliceViolation {
	int m(int r, int a, int b) {
		r += Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_braced_if ===
class InputPreferMathMethodIfMaxCompoundAssignBracedIfSliceViolation {
	int m(int r, int a, int b) {
		r += Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_div ===
class InputPreferMathMethodIfMaxCompoundAssignDivSliceViolation {
	int m(int r, int a, int b) {
		r /= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_left_shift ===
class InputPreferMathMethodIfMaxCompoundAssignLeftShiftSliceViolation {
	int m(int r, int a, int b) {
		r <<= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_mod ===
class InputPreferMathMethodIfMaxCompoundAssignModSliceViolation {
	int m(int r, int a, int b) {
		r %= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_mul ===
class InputPreferMathMethodIfMaxCompoundAssignMulSliceViolation {
	int m(int r, int a, int b) {
		r *= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_right_shift ===
class InputPreferMathMethodIfMaxCompoundAssignRightShiftSliceViolation {
	int m(int r, int a, int b) {
		r >>= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_sub ===
class InputPreferMathMethodIfMaxCompoundAssignSubSliceViolation {
	int m(int r, int a, int b) {
		r -= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_compound_assign_unsigned_right_shift ===
class InputPreferMathMethodIfMaxCompoundAssignUnsignedRightShiftSliceViolation {
	int m(int r, int a, int b) {
		r >>>= Math.max(a, b);
		return r;
	}
}
// === end ===

// === case: if_max_decl_array_target ===
class InputPreferMathMethodIfMaxDeclArrayTargetSliceViolation {
	int m(int[] r, int i, int a, int b) {
		r[i] = Math.max(a, b);
		return r[i];
	}
}
// === end ===

// === case: if_max_decl_ge ===
class InputPreferMathMethodIfMaxDeclGeSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_gt ===
class InputPreferMathMethodIfMaxDeclGtSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_gt_braced_both ===
class InputPreferMathMethodIfMaxDeclGtBracedBothSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_gt_braced_cuddled ===
class InputPreferMathMethodIfMaxDeclGtBracedCuddledSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_gt_braced_else ===
class InputPreferMathMethodIfMaxDeclGtBracedElseSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_gt_braced_if ===
class InputPreferMathMethodIfMaxDeclGtBracedIfSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_le ===
class InputPreferMathMethodIfMaxDeclLeSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_lt ===
class InputPreferMathMethodIfMaxDeclLtSliceViolation {
	int m(int a, int b) {
		return Math.max(a, b);
	}
}
// === end ===

// === case: if_max_decl_multi_declarator_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxDeclMultiDeclaratorRefusesSliceViolation {
	long m(int b) {
		int s = b, r;
		if (s > b)
			r = s;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_decl_pre_decrement ===
class InputPreferMathMethodIfMaxDeclPreDecrementSliceViolation {
	int m(int a, int b) {
		return Math.max(--a, b);
	}
}
// === end ===

// === case: if_max_decl_pre_increment ===
class InputPreferMathMethodIfMaxDeclPreIncrementSliceViolation {
	int m(int a, int b) {
		return Math.max(++a, b);
	}
}
// === end ===

// === case: if_max_decl_pre_increment_right_operand ===
class InputPreferMathMethodIfMaxDeclPreIncrementRightOperandSliceViolation {
	int m(int a, int b) {
		return Math.max(a, ++b);
	}
}
// === end ===

// === case: if_max_decl_return_expression_falls_back_to_bare ===
class InputPreferMathMethodIfMaxDeclReturnExpressionFallsBackToBareSliceViolation {
	int m(int a, int b) {
		int r;
		r = Math.max(a, b);
		return r + 1;
	}
}
// === end ===

// === case: if_max_decl_split_by_comment_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxDeclSplitByCommentRefusesSliceViolation {
	void m(int a, int b) {
		var // note
				r = b;
		if (a > b)
			r = a;
		System.out.println(r);
	}
}
// === end ===

// === case: if_max_decl_with_initializer_falls_back_to_bare ===
class InputPreferMathMethodIfMaxDeclWithInitializerFallsBackToBareSliceViolation {
	int m(int a, int b) {
		var r = 7;
		r = Math.max(a, b);
		return r;
	}
}
// === end ===