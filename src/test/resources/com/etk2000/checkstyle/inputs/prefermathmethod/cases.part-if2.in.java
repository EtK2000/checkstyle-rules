package com.etk2000.checkstyle.inputs.prefermathmethod;

// === case: if_max_directive_comment_inside_condition_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferMathMethodIfMaxDirectiveCommentInsideConditionSkippedSliceViolation {
	int m(int a, int b, int r) {
		if (a /* NOSONAR */ > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_double_operands ===
class InputPreferMathMethodIfMaxDoubleOperandsSliceViolation {
	double m(double a, double b) {
		double r;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_else_if_assign ===
class InputPreferMathMethodIfMaxElseIfAssignSliceViolation {
	int m(boolean cond, int a, int b, int r) {
		if (cond)
			r = 0;
		else if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_else_if_chain ===
class InputPreferMathMethodIfMaxElseIfChainSliceViolation {
	int m(boolean cond, int a, int b) {
		if (cond)
			return 0;
		else if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_max_else_if_chain_comments_merge_past_the_limit ===
class InputPreferMathMethodIfMaxElseIfChainCommentsMergePastTheLimitSliceViolation {
	int pick(int firstMeasuredQuantityValue, int secondMeasuredQuantityValue, boolean flag) {
		int resultingValueOfTheComparison;
		if (flag) {
			resultingValueOfTheComparison = 0;
		} else if (firstMeasuredQuantityValue > secondMeasuredQuantityValue) { // the first comment explains the larger pick // violation: Replace this if-else with 'Math.max(firstMeasuredQuantityValue, secondMeasuredQuantityValue)'.
			resultingValueOfTheComparison = firstMeasuredQuantityValue;
		} else {
			resultingValueOfTheComparison = secondMeasuredQuantityValue; // the second comment explains the fallback
		}
		return resultingValueOfTheComparison;
	}
}
// === end ===

// === case: if_max_else_if_cuddled_brace ===
class InputPreferMathMethodIfMaxElseIfCuddledBraceSliceViolation {
	int m(boolean cond, int a, int b) {
		if (cond) {
			return 0;
		} else if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_max_field_access_operands ===
class InputPreferMathMethodIfMaxFieldAccessOperandsSliceViolation {
	int x;

	int m(InputPreferMathMethodIfMaxFieldAccessOperandsSliceViolation other, int r) {
		if (x > other.x) // violation: Replace this if-else with 'Math.max(x, other.x)'.
			r = x;
		else
			r = other.x;
		return r;
	}
}
// === end ===

// === case: if_max_field_named_like_target_no_collapse ===
class InputPreferMathMethodIfMaxFieldNamedLikeTargetNoCollapseSliceViolation {
	int r;

	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_field_target ===
class InputPreferMathMethodIfMaxFieldTargetSliceViolation {
	int x;

	int m(InputPreferMathMethodIfMaxFieldTargetSliceViolation t, int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			t.x = a;
		else
			t.x = b;
		return t.x;
	}
}
// === end ===

// === case: if_max_fold_over_line_budget ===
class InputPreferMathMethodIfMaxFoldOverLineBudgetSliceViolation {
	int anotherVeryLongFieldNameUsedToFillTheProjectBudget, aVeryLongFieldNameUsedToFillTheProjectLineBudget;

	int m() {
		if (aVeryLongFieldNameUsedToFillTheProjectLineBudget // violation: Replace this if-else with 'Math.max(aVeryLongFieldNameUsedToFillTheProjectLineBudget, anotherVeryLongFieldNameUsedToFillTheProjectBudget)'.
				> anotherVeryLongFieldNameUsedToFillTheProjectBudget)
			return aVeryLongFieldNameUsedToFillTheProjectLineBudget;
		return anotherVeryLongFieldNameUsedToFillTheProjectBudget;
	}
}
// === end ===

// === case: if_max_if_else_return_ge ===
class InputPreferMathMethodIfMaxIfElseReturnGeSliceViolation {
	int m(int a, int b) {
		if (a >= b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_gt ===
class InputPreferMathMethodIfMaxIfElseReturnGtSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_gt_blank_before_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBlankBeforeElseSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;

		else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_both ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedBothSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		}
		else {
			return b;
		}
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_both_blank_before_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedBothBlankBeforeElseSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		}

		else {
			return b;
		}
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_cuddled ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedCuddledSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		} else {
			return b;
		}
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_cuddled_unbraced_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedCuddledUnbracedElseSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		} else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedElseSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		else {
			return b;
		}
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_else_blank_before_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedElseBlankBeforeElseSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;

		else {
			return b;
		}
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_if ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedIfSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		}
		else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_gt_braced_if_blank_before_else ===
class InputPreferMathMethodIfMaxIfElseReturnGtBracedIfBlankBeforeElseSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		}

		else
			return b;
	}
}
// === end ===

// === case: if_max_if_else_return_le ===
class InputPreferMathMethodIfMaxIfElseReturnLeSliceViolation {
	int m(int a, int b) {
		if (a <= b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return b;
		else
			return a;
	}
}
// === end ===

// === case: if_max_if_else_return_lt ===
class InputPreferMathMethodIfMaxIfElseReturnLtSliceViolation {
	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return b;
		else
			return a;
	}
}
// === end ===

// === case: if_max_if_return_pre_increment ===
class InputPreferMathMethodIfMaxIfReturnPreIncrementSliceViolation {
	int m(int a, int b) {
		if (++a > b) // violation: Replace this if-else with 'Math.max(++a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_max_in_static_initializer ===
class InputPreferMathMethodIfMaxInStaticInitializerSliceViolation {
	static int a, b, value;

	static {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			value = a;
		else
			value = b;
	}
}
// === end ===

// === case: if_max_in_try_block ===
class InputPreferMathMethodIfMaxInTryBlockSliceViolation {
	int m(int a, int b) {
		try {
			if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
				return a;
			return b;
		}
		finally {
			System.out.println();
		}
	}
}
// === end ===

// === case: if_max_init_overwrite ===
class InputPreferMathMethodIfMaxInitOverwriteSliceViolation {
	int m(int a, int b) {
		var r = b;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		return r;
	}
}
// === end ===

// === case: if_max_init_overwrite_blank_line_above ===
class InputPreferMathMethodIfMaxInitOverwriteBlankLineAboveSliceViolation {
	int m(int a, int b) {
		var r = b;

		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		return r;
	}
}
// === end ===

// === case: if_max_init_overwrite_braced ===
class InputPreferMathMethodIfMaxInitOverwriteBracedSliceViolation {
	int m(int a, int b) {
		var r = b;
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		}
		return r;
	}
}
// === end ===

// === case: if_max_init_overwrite_comment_above_decl_survives ===
class InputPreferMathMethodIfMaxInitOverwriteCommentAboveDeclSurvivesSliceViolation {
	int m(int a, int b) {
		// the running best
		var r = b;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		return r;
	}
}
// === end ===

// === case: if_max_init_overwrite_comment_line_above ===
class InputPreferMathMethodIfMaxInitOverwriteCommentLineAboveSliceViolation {
	int m(int a, int b) {
		var r = b;
		// start from b
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		return r;
	}
}
// === end ===

// === case: if_max_init_overwrite_multi_decl_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxInitOverwriteMultiDeclRefusesSliceViolation {
	long m(long q, int b) {
		long s = q, r = b;
		if (s > b) // violation: Replace this if-else with 'Math.max(s, b)'.
			r = s;
		return r;
	}
}
// === end ===

// === case: if_max_labelled_statement_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxLabelledStatementRefusesSliceViolation {
	int m(int a, int b, int r) {
		pick: if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_lambda_if_return ===
// imports: java.util.function.IntBinaryOperator
class InputPreferMathMethodIfMaxLambdaIfReturnSliceViolation {
	IntBinaryOperator m() {
		return (a, b) -> {
			if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
				return a;
			return b;
		};
	}
}
// === end ===

// === case: if_max_multiline_condition ===
class InputPreferMathMethodIfMaxMultilineConditionSliceViolation {
	int m(int a, int b) {
		if (a // violation: Replace this if-else with 'Math.max(a, b)'.
				> b)
			return a;
		return b;
	}
}
// === end ===

// === case: if_max_multiline_then_body ===
class InputPreferMathMethodIfMaxMultilineThenBodySliceViolation {
	int m(int a, int b, int r) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r =
					a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_nested_in_unbraced_if ===
class InputPreferMathMethodIfMaxNestedInUnbracedIfSliceViolation {
	int m(boolean cond, int a, int b, int r) {
		if (cond)
			if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
				r = a;
			else
				r = b;
		return r;
	}
}
// === end ===

// === case: if_max_super_access_operands ===
class InputPreferMathMethodIfMaxSuperAccessOperandsSliceBase {
	int x;
}

class InputPreferMathMethodIfMaxSuperAccessOperandsSliceViolation extends InputPreferMathMethodIfMaxSuperAccessOperandsSliceBase {
	int m(int b, int r) {
		if (super.x > b) // violation: Replace this if-else with 'Math.max(super.x, b)'.
			r = super.x;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_then_body_on_if_line ===
class InputPreferMathMethodIfMaxThenBodyOnIfLineSliceViolation {
	int m(int a, int b, int r) {
		if (a > b) r = a; // violation: Replace this if-else with 'Math.max(a, b)'.
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_this_target ===
class InputPreferMathMethodIfMaxThisTargetSliceViolation {
	int x;

	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			this.x = a;
		else
			this.x = b;
		return x;
	}
}
// === end ===

// === case: if_max_trailing_comment_after_else ===
class InputPreferMathMethodIfMaxTrailingCommentAfterElseSliceViolation {
	int m(int a, int b, int r) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b; // the smaller one
		return r;
	}
}
// === end ===

// === case: if_max_trailing_comment_after_header ===
class InputPreferMathMethodIfMaxTrailingCommentAfterHeaderSliceViolation {
	int m(int a, int b, int r) {
		if (a > b) // keep the larger // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_trailing_comment_after_trailing_return ===
class InputPreferMathMethodIfMaxTrailingCommentAfterTrailingReturnSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		return b; // the smaller one
	}
}
// === end ===

// === case: if_max_trailing_return_blank_before_return ===
class InputPreferMathMethodIfMaxTrailingReturnBlankBeforeReturnSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;

		return b;
	}
}
// === end ===

// === case: if_max_trailing_return_ge ===
class InputPreferMathMethodIfMaxTrailingReturnGeSliceViolation {
	int m(int a, int b) {
		if (a >= b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		return b;
	}
}
// === end ===

// === case: if_max_trailing_return_gt ===
class InputPreferMathMethodIfMaxTrailingReturnGtSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		return b;
	}
}
// === end ===

// === case: if_max_trailing_return_gt_braced ===
class InputPreferMathMethodIfMaxTrailingReturnGtBracedSliceViolation {
	int m(int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		}
		return b;
	}
}
// === end ===

// === case: if_max_trailing_return_le ===
class InputPreferMathMethodIfMaxTrailingReturnLeSliceViolation {
	int m(int a, int b) {
		if (a <= b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return b;
		return a;
	}
}
// === end ===

// === case: if_max_trailing_return_lt ===
class InputPreferMathMethodIfMaxTrailingReturnLtSliceViolation {
	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return b;
		return a;
	}
}
// === end ===

// === case: if_max_two_comments_merged ===
class InputPreferMathMethodIfMaxTwoCommentsMergedSliceViolation {
	int m(int a, int b) {
		if (a > b) { // first // violation: Replace this if-else with 'Math.max(a, b)'.
			// second
			return a;
		}
		else {
			return b;
		}
	}
}
// === end ===

// === case: if_min_decl_ge ===
class InputPreferMathMethodIfMinDeclGeSliceViolation {
	int m(int a, int b) {
		int r;
		if (a >= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			r = b;
		else
			r = a;
		return r;
	}
}
// === end ===

// === case: if_min_decl_gt ===
class InputPreferMathMethodIfMinDeclGtSliceViolation {
	int m(int a, int b) {
		int r;
		if (a > b) // violation: Replace this if-else with 'Math.min(a, b)'.
			r = b;
		else
			r = a;
		return r;
	}
}
// === end ===

// === case: if_min_decl_le ===
class InputPreferMathMethodIfMinDeclLeSliceViolation {
	int m(int a, int b) {
		int r;
		if (a <= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_min_decl_lt ===
class InputPreferMathMethodIfMinDeclLtSliceViolation {
	int m(int a, int b) {
		int r;
		if (a < b) // violation: Replace this if-else with 'Math.min(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_min_if_else_return_ge ===
class InputPreferMathMethodIfMinIfElseReturnGeSliceViolation {
	int m(int a, int b) {
		if (a >= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return b;
		else
			return a;
	}
}
// === end ===

// === case: if_min_if_else_return_gt ===
class InputPreferMathMethodIfMinIfElseReturnGtSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return b;
		else
			return a;
	}
}
// === end ===

// === case: if_min_if_else_return_le ===
class InputPreferMathMethodIfMinIfElseReturnLeSliceViolation {
	int m(int a, int b) {
		if (a <= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_min_if_else_return_lt ===
class InputPreferMathMethodIfMinIfElseReturnLtSliceViolation {
	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		else
			return b;
	}
}
// === end ===

// === case: if_min_if_else_return_lt_braced_both ===
class InputPreferMathMethodIfMinIfElseReturnLtBracedBothSliceViolation {
	int m(int a, int b) {
		if (a < b) { // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		}
		else {
			return b;
		}
	}
}
// === end ===

// === case: if_min_if_else_return_lt_braced_cuddled ===
class InputPreferMathMethodIfMinIfElseReturnLtBracedCuddledSliceViolation {
	int m(int a, int b) {
		if (a < b) { // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		} else {
			return b;
		}
	}
}
// === end ===

// === case: if_min_if_else_return_lt_braced_else ===
class InputPreferMathMethodIfMinIfElseReturnLtBracedElseSliceViolation {
	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		else {
			return b;
		}
	}
}
// === end ===

// === case: if_min_if_else_return_lt_braced_if ===
class InputPreferMathMethodIfMinIfElseReturnLtBracedIfSliceViolation {
	int m(int a, int b) {
		if (a < b) { // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		}
		else
			return b;
	}
}
// === end ===

// === case: if_min_this_target ===
class InputPreferMathMethodIfMinThisTargetSliceViolation {
	int x;

	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.min(a, b)'.
			this.x = a;
		else
			this.x = b;
		return x;
	}
}
// === end ===

// === case: if_min_trailing_return_ge ===
class InputPreferMathMethodIfMinTrailingReturnGeSliceViolation {
	int m(int a, int b) {
		if (a >= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return b;
		return a;
	}
}
// === end ===

// === case: if_min_trailing_return_gt ===
class InputPreferMathMethodIfMinTrailingReturnGtSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return b;
		return a;
	}
}
// === end ===

// === case: if_min_trailing_return_le ===
class InputPreferMathMethodIfMinTrailingReturnLeSliceViolation {
	int m(int a, int b) {
		if (a <= b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		return b;
	}
}
// === end ===

// === case: if_min_trailing_return_lt ===
class InputPreferMathMethodIfMinTrailingReturnLtSliceViolation {
	int m(int a, int b) {
		if (a < b) // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		return b;
	}
}
// === end ===

// === case: if_min_trailing_return_lt_braced ===
class InputPreferMathMethodIfMinTrailingReturnLtBracedSliceViolation {
	int m(int a, int b) {
		if (a < b) { // violation: Replace this if-else with 'Math.min(a, b)'.
			return a;
		}
		return b;
	}
}
// === end ===

// === case: if_plain_assign_bare ===
class InputPreferMathMethodIfPlainAssignBareSliceViolation {
	void m(int r, int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_bare_braced_both ===
class InputPreferMathMethodIfPlainAssignBareBracedBothSliceViolation {
	void m(int r, int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		}
		else {
			r = b;
		}
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_bare_braced_cuddled ===
class InputPreferMathMethodIfPlainAssignBareBracedCuddledSliceViolation {
	void m(int r, int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		} else {
			r = b;
		}
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_bare_braced_else ===
class InputPreferMathMethodIfPlainAssignBareBracedElseSliceViolation {
	void m(int r, int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else {
			r = b;
		}
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_bare_braced_if ===
class InputPreferMathMethodIfPlainAssignBareBracedIfSliceViolation {
	void m(int r, int a, int b) {
		if (a > b) { // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		}
		else
			r = b;
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_decl_clause_false_falls_back_to_bare ===
class InputPreferMathMethodIfPlainAssignDeclClauseFalseFallsBackToBareSliceViolation {
	int m(int a, int b, int r) {
		System.out.println("hi");
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_plain_assign_decl_return ===
class InputPreferMathMethodIfPlainAssignDeclReturnSliceViolation {
	int m(int a, int b) {
		final int r;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_plain_assign_decl_var_mismatch_falls_back_to_bare ===
class InputPreferMathMethodIfPlainAssignDeclVarMismatchFallsBackToBareSliceViolation {
	int m(int a, int b, int r) {
		int s;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_plain_assign_decl_without_trailing_return_falls_back_to_bare ===
class InputPreferMathMethodIfPlainAssignDeclWithoutTrailingReturnFallsBackToBareSliceViolation {
	void m(int a, int b) {
		int r;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
	}
}
// === end ===

// === case: if_plain_assign_return_clause_false_falls_back_to_bare ===
class InputPreferMathMethodIfPlainAssignReturnClauseFalseFallsBackToBareSliceViolation {
	void m(int a, int b) {
		int r;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		System.out.println(r);
	}
}
// === end ===

// === case: if_plain_assign_return_var_mismatch_falls_back_to_bare ===
class InputPreferMathMethodIfPlainAssignReturnVarMismatchFallsBackToBareSliceViolation {
	int m(int a, int b, int s) {
		int r;
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return s;
	}
}
// === end ===

// === case: if_return_else_clause_false_falls_to_trailing ===
class InputPreferMathMethodIfReturnElseClauseFalseFallsToTrailingSliceViolation {
	int m(int a, int b) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			return a;
		return b;
		// dummy
	}
}
// === end ===

// === case: if_zero_indent_comment_ternary ===
class InputPreferMathMethodIfZeroIndentCommentTernarySliceViolation {
	int m(int a, int b, int x, int y) {
		int r;
if (a > b) // keep in sync with x > y ? x : y below // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a;
		else
			r = b;
		return r + x + y;
	}
}
// === end ===