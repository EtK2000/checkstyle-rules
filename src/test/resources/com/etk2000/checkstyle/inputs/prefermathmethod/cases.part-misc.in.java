package com.etk2000.checkstyle.inputs.prefermathmethod;

// === case: abs_ge ===
class InputPreferMathMethodTernaryAbsGeSliceViolation {
	int m(int a) {
		return a >= 0 ? a : -a; // violation: Use 'Math.abs(a)' instead of 'a >= 0 ? a : -a'.
	}
}
// === end ===

// === case: abs_ge_zero_left ===
class InputPreferMathMethodTernaryAbsGeZeroLeftSliceViolation {
	int m(int a) {
		return 0 >= a ? -a : a; // violation: Use 'Math.abs(a)' instead of '0 >= a ? -a : a'.
	}
}
// === end ===

// === case: abs_gt ===
class InputPreferMathMethodTernaryAbsGtSliceViolation {
	int m(int a) {
		return a > 0 ? a : -a; // violation: Use 'Math.abs(a)' instead of 'a > 0 ? a : -a'.
	}
}
// === end ===

// === case: abs_gt_zero_left ===
class InputPreferMathMethodTernaryAbsGtZeroLeftSliceViolation {
	int m(int a) {
		return 0 > a ? -a : a; // violation: Use 'Math.abs(a)' instead of '0 > a ? -a : a'.
	}
}
// === end ===

// === case: abs_le ===
class InputPreferMathMethodTernaryAbsLeSliceViolation {
	int m(int a) {
		return a <= 0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a <= 0 ? -a : a'.
	}
}
// === end ===

// === case: abs_le_zero_left ===
class InputPreferMathMethodTernaryAbsLeZeroLeftSliceViolation {
	int m(int a) {
		return 0 <= a ? a : -a; // violation: Use 'Math.abs(a)' instead of '0 <= a ? a : -a'.
	}
}
// === end ===

// === case: abs_literal_operand_decimal ===
class InputPreferMathMethodTernaryAbsLiteralOperandDecimalSliceViolation {
	int m() {
		return 15 > 0 ? 15 : -15; // violation: Use 'Math.abs(15)' instead of '15 > 0 ? 15 : -15'.
	}
}
// === end ===

// === case: abs_literal_operand_hex ===
class InputPreferMathMethodTernaryAbsLiteralOperandHexSliceViolation {
	int m() {
		return 0x0F > 0 ? 0x0F : -0x0F; // violation: Use 'Math.abs(0x0F)' instead of '0x0F > 0 ? 0x0F : -0x0F'.
	}
}
// === end ===

// === case: abs_lt ===
class InputPreferMathMethodTernaryAbsLtSliceViolation {
	int m(int a) {
		return a < 0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0 ? -a : a'.
	}
}
// === end ===

// === case: abs_lt_zero_left ===
class InputPreferMathMethodTernaryAbsLtZeroLeftSliceViolation {
	int m(int a) {
		return 0 < a ? a : -a; // violation: Use 'Math.abs(a)' instead of '0 < a ? a : -a'.
	}
}
// === end ===

// === case: abs_pre_decrement_zero_left ===
class InputPreferMathMethodTernaryAbsPreDecrementZeroLeftSliceViolation {
	int m(int i) {
		return 0 > --i ? -i : i; // violation: Use 'Math.abs(--i)' instead of '0 > --i ? -i : i'.
	}
}
// === end ===

// === case: abs_pre_increment ===
class InputPreferMathMethodTernaryAbsPreIncrementSliceViolation {
	int m(int i) {
		return ++i > 0 ? i : -i; // violation: Use 'Math.abs(++i)' instead of '++i > 0 ? i : -i'.
	}
}
// === end ===

// === case: abs_with_array_access ===
class InputPreferMathMethodTernaryAbsWithArrayAccessSliceViolation {
	int m(int[] arr) {
		return arr[0] < 0 ? -arr[0] : arr[0]; // violation: Use 'Math.abs(arr[0])' instead of 'arr[0] < 0 ? -arr[0] : arr[0]'.
	}
}
// === end ===

// === case: abs_with_field_access ===
class InputPreferMathMethodTernaryAbsWithFieldAccessSliceViolation {
	int x;

	int m(InputPreferMathMethodTernaryAbsWithFieldAccessSliceViolation a) {
		return a.x < 0 ? -a.x : a.x; // violation: Use 'Math.abs(a.x)' instead of 'a.x < 0 ? -a.x : a.x'.
	}
}
// === end ===

// === case: abs_with_long_param ===
class InputPreferMathMethodTernaryAbsWithLongParamSliceViolation {
	long m(long a) {
		return a < 0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0 ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_binary ===
class InputPreferMathMethodTernaryAbsZeroBinarySliceViolation {
	int m(int a) {
		return a < 0b0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0b0 ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_double_refuses ===
// skip-reason: cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone
class InputPreferMathMethodTernaryAbsZeroDoubleRefusesSliceViolation {
	double m(double a) {
		return a < 0.0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0.0 ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_exponent_double_refuses ===
// skip-reason: cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone
class InputPreferMathMethodTernaryAbsZeroExponentDoubleRefusesSliceViolation {
	double m(double a) {
		return a < 0e5 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0e5 ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_hex ===
class InputPreferMathMethodTernaryAbsZeroHexSliceViolation {
	int m(int a) {
		return a < 0x0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0x0 ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_hex_float_refuses ===
// skip-reason: cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone
class InputPreferMathMethodTernaryAbsZeroHexFloatRefusesSliceViolation {
	float m(float a) {
		return a < 0x0p5f ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0x0p5f ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_hex_left ===
class InputPreferMathMethodTernaryAbsZeroHexLeftSliceViolation {
	int m(int a) {
		return 0x0 > a ? -a : a; // violation: Use 'Math.abs(a)' instead of '0x0 > a ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_long ===
class InputPreferMathMethodTernaryAbsZeroLongSliceViolation {
	long m(long a) {
		return a < 0L ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0L ? -a : a'.
	}
}
// === end ===

// === case: abs_zero_underscore ===
class InputPreferMathMethodTernaryAbsZeroUnderscoreSliceViolation {
	int m(int a) {
		return a < 0_0 ? -a : a; // violation: Use 'Math.abs(a)' instead of 'a < 0_0 ? -a : a'.
	}
}
// === end ===

// === case: clamp_after_foreign_max ===
class InputPreferMathMethodClampAfterForeignMaxSliceViolation {
	int m(int p, int q, int value) {
		return MyMath.max(p, q) + Math.max(0, Math.min(255, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(0, Math.min(255, value))'.
	}
}
// === end ===

// === case: clamp_bounds_out_of_order_not_reported ===
class InputPreferMathMethodClampBoundsOutOfOrderNotReportedSliceViolation {
	int m(int value) {
		return Math.max(10, Math.min(5, value)) + Math.min(5, Math.max(10, value));
	}
}
// === end ===

// === case: clamp_cast_arg ===
class InputPreferMathMethodClampCastArgSliceViolation {
	int m(long value) {
		return Math.max(0, Math.min(255, (int) value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp((int) value, 0, 255)' instead of 'Math.max(0, Math.min(255, (int) value))'.
	}
}
// === end ===

// === case: clamp_comment_paren_in_arg ===
class InputPreferMathMethodClampCommentParenInArgSliceViolation {
	int m(int value) {
		return Math.max(0 /* ) */, Math.min(255, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(0, Math.min(255, value))'.
	}
}
// === end ===

// === case: clamp_double_bounds ===
class InputPreferMathMethodClampDoubleBoundsSliceViolation {
	double m(double value) {
		return Math.max(0.5, Math.min(1.5, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0.5, 1.5)' instead of 'Math.max(0.5, Math.min(1.5, value))'.
	}
}
// === end ===

// === case: clamp_equal_bounds ===
class InputPreferMathMethodClampEqualBoundsSliceViolation {
	int m(int value) {
		return Math.max(5, Math.min(5, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 5, 5)' instead of 'Math.max(5, Math.min(5, value))'.
	}
}
// === end ===

// === case: clamp_float_bounds ===
class InputPreferMathMethodClampFloatBoundsSliceViolation {
	float m(float value) {
		return Math.max(0.5f, Math.min(1.5f, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0.5f, 1.5f)' instead of 'Math.max(0.5f, Math.min(1.5f, value))'.
	}
}
// === end ===

// === case: clamp_foreign_receiver_with_ternary ===
class InputPreferMathMethodClampForeignReceiverWithTernarySliceViolation {
	int m(int a, int b, int lo, int hi, int value) {
		return MyMath.max(lo, Math.min(hi, value)) + (a > b ? a : b); // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'.
	}
}
// === end ===

// === case: clamp_grouping_paren_arg ===
class InputPreferMathMethodClampGroupingParenArgSliceViolation {
	int m(int value) {
		return Math.max(0, Math.min(255, (value + 1))); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp((value + 1), 0, 255)' instead of 'Math.max(0, Math.min(255, (value + 1)))'.
	}
}
// === end ===

// === case: clamp_hex_bounds ===
class InputPreferMathMethodClampHexBoundsSliceViolation {
	int m(int value) {
		return Math.max(0x0, Math.min(0xFF, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0x0, 0xFF)' instead of 'Math.max(0x0, Math.min(0xFF, value))'.
	}
}
// === end ===

// === case: clamp_literal_paren_in_arg ===
class InputPreferMathMethodClampLiteralParenInArgSliceViolation {
	int m(String s) {
		return Math.max(0, Math.min(255, s.indexOf(')'))); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(s.indexOf(')'), 0, 255)' instead of 'Math.max(0, Math.min(255, s.indexOf(')')))'.
	}
}
// === end ===

// === case: clamp_max_min ===
class InputPreferMathMethodClampMaxMinSliceViolation {
	int m(int value) {
		return Math.max(0, Math.min(255, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(0, Math.min(255, value))'.
	}
}
// === end ===

// === case: clamp_max_min_nested_inner_arg ===
class InputPreferMathMethodClampMaxMinNestedInnerArgSliceViolation {
	int m(int a, int b) {
		return Math.max(0, Math.min(255, foo(a, b))); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(foo(a, b), 0, 255)' instead of 'Math.max(0, Math.min(255, foo(a, b)))'.
	}
}
// === end ===

// === case: clamp_max_min_nested_outer_arg ===
class InputPreferMathMethodClampMaxMinNestedOuterArgSliceViolation {
	int m(int x, int y, int value) {
		return Math.max(bar(x, y), Math.min(255, value));
	}
}
// === end ===

// === case: clamp_max_min_reversed_args ===
class InputPreferMathMethodClampMaxMinReversedArgsSliceViolation {
	int m(int value) {
		return Math.max(Math.min(255, value), 0); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(Math.min(255, value), 0)'.
	}
}
// === end ===

// === case: clamp_max_min_reversed_nested_arg ===
class InputPreferMathMethodClampMaxMinReversedNestedArgSliceViolation {
	int m(int a, int b) {
		return Math.max(Math.min(255, foo(a, b)), 0); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(foo(a, b), 0, 255)' instead of 'Math.max(Math.min(255, foo(a, b)), 0)'.
	}
}
// === end ===

// === case: clamp_max_min_value_first ===
class InputPreferMathMethodClampMaxMinValueFirstSliceViolation {
	int m(int value) {
		return Math.max(0, Math.min(value, 255)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(0, Math.min(value, 255))'.
	}
}
// === end ===

// === case: clamp_max_min_value_first_reversed_args ===
class InputPreferMathMethodClampMaxMinValueFirstReversedArgsSliceViolation {
	int m(int value) {
		return Math.max(Math.min(value, 255), 0); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.max(Math.min(value, 255), 0)'.
	}
}
// === end ===

// === case: clamp_min_max ===
class InputPreferMathMethodClampMinMaxSliceViolation {
	int m(int value) {
		return Math.min(255, Math.max(0, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.min(255, Math.max(0, value))'.
	}
}
// === end ===

// === case: clamp_min_max_nested_inner_arg ===
class InputPreferMathMethodClampMinMaxNestedInnerArgSliceViolation {
	int m(int a, int b) {
		return Math.min(255, Math.max(0, foo(a, b))); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(foo(a, b), 0, 255)' instead of 'Math.min(255, Math.max(0, foo(a, b)))'.
	}
}
// === end ===

// === case: clamp_min_max_reversed_args ===
class InputPreferMathMethodClampMinMaxReversedArgsSliceViolation {
	int m(int value) {
		return Math.min(Math.max(0, value), 255); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.min(Math.max(0, value), 255)'.
	}
}
// === end ===

// === case: clamp_min_max_reversed_nested_arg ===
class InputPreferMathMethodClampMinMaxReversedNestedArgSliceViolation {
	int m(int a, int b) {
		return Math.min(Math.max(0, foo(a, b)), 255); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(foo(a, b), 0, 255)' instead of 'Math.min(Math.max(0, foo(a, b)), 255)'.
	}
}
// === end ===

// === case: clamp_min_max_value_first ===
class InputPreferMathMethodClampMinMaxValueFirstSliceViolation {
	int m(int value) {
		return Math.min(255, Math.max(value, 0)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.min(255, Math.max(value, 0))'.
	}
}
// === end ===

// === case: clamp_min_max_value_first_reversed_args ===
class InputPreferMathMethodClampMinMaxValueFirstReversedArgsSliceViolation {
	int m(int value) {
		return Math.min(Math.max(value, 0), 255); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, 0, 255)' instead of 'Math.min(Math.max(value, 0), 255)'.
	}
}
// === end ===

// === case: clamp_negative_bound ===
class InputPreferMathMethodClampNegativeBoundSliceViolation {
	int m(int value) {
		return Math.max(-1, Math.min(1, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, -1, 1)' instead of 'Math.max(-1, Math.min(1, value))'.
	}
}
// === end ===

// === case: clamp_no_single_value_not_reported ===
class InputPreferMathMethodClampNoSingleValueNotReportedSliceViolation {
	int m(int a, int b) {
		return Math.max(0, Math.min(255, 7)) + Math.max(0, Math.min(a, b));
	}
}
// === end ===

// === case: clamp_non_literal_bound_not_reported ===
class InputPreferMathMethodClampNonLiteralBoundNotReportedSliceViolation {
	int m(int value, int lo, int hi) {
		return Math.max(lo, Math.min(255, value)) + Math.max(0, Math.min(hi, value));
	}

	int n(int value) {
		return Math.max((0), Math.min(255, value));
	}
}
// === end ===

// === case: clamp_string_paren_in_arg ===
class InputPreferMathMethodClampStringParenInArgSliceViolation {
	int m() {
		return Math.max(0, Math.min(255, "(".length())); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp("(".length(), 0, 255)' instead of 'Math.max(0, Math.min(255, "(".length()))'.
	}
}
// === end ===

// === case: clamp_ternary_arg ===
class InputPreferMathMethodClampTernaryArgSliceViolation {
	int m(int a, int b, boolean cond) {
		return Math.max(0, Math.min(255, cond ? a : b)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(cond ? a : b, 0, 255)' instead of 'Math.max(0, Math.min(255, cond ? a : b))'.
	}
}
// === end ===

// === case: clamp_zero_signs ===
class InputPreferMathMethodClampZeroSignsSliceViolation {
	double m(double value) {
		return Math.max(-0.0, Math.min(0.0, value)); // violation [javaRelease>=21][minSdk>=35]: Use 'Math.clamp(value, -0.0, 0.0)' instead of 'Math.max(-0.0, Math.min(0.0, value))'.
	}
}
// === end ===

// === case: clamp_zero_signs_out_of_order_not_reported ===
class InputPreferMathMethodClampZeroSignsOutOfOrderNotReportedSliceViolation {
	double m(double value) {
		return Math.max(0.0, Math.min(-0.0, value));
	}
}
// === end ===

// === case: if_abs_fold_narrower_than_its_padded_condition ===
class InputPreferMathMethodIfAbsFoldNarrowerThanItsPaddedConditionSliceViolation {
	int m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa               < 0) // violation: Replace this if-else with 'Math.abs(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa)'.
			return -aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
		else
			return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	}
}
// === end ===

// === case: if_abs_fold_over_limit_narrower_than_its_padded_condition ===
class InputPreferMathMethodIfAbsFoldOverLimitNarrowerThanItsPaddedConditionSliceViolation {
	int m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa                     < 0) // violation: Replace this if-else with 'Math.abs(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa)'.
			return -aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
		else
			return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	}
}
// === end ===

// === case: if_abs_fold_wider_than_every_line ===
class InputPreferMathMethodIfAbsFoldWiderThanEveryLineSliceViolation {
	int m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa < 0) // violation: Replace this if-else with 'Math.abs(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa)'.
			return -aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
		else
			return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	}
}
// === end ===

// === case: if_escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferMathMethodIfEscapedCommentEndSkippedSliceViolation {
	int m(int a, int b, int r) {
		if (a > b) // violation: Replace this if-else with 'Math.max(a, b)'.
			r = a; /* first \u002a\u002f else if (b > 2) r = 7; /* second */
		else
			r = b;
		return r;
	}
}
// === end ===

// === case: if_max_after_else_fold_over_budget_only_after_tab_expansion ===
class InputPreferMathMethodIfMaxAfterElseFoldOverBudgetOnlyAfterTabExpansionSliceViolation {
	int firstOperandNamedToPassTheLimitOnceTabbedIn, secondOperandNamedToPassTheLimitOnceTabbed;

	int m(boolean cond) {
		synchronized (this) {
			synchronized (this) {
				if (cond)
					return 0;
				else if (firstOperandNamedToPassTheLimitOnceTabbedIn > secondOperandNamedToPassTheLimitOnceTabbed) // violation: Replace this if-else with 'Math.max(firstOperandNamedToPassTheLimitOnceTabbedIn, secondOperandNamedToPassTheLimitOnceTabbed)'.
					return firstOperandNamedToPassTheLimitOnceTabbedIn;
				else
					return secondOperandNamedToPassTheLimitOnceTabbed;
			}
		}
	}
}
// === end ===

// === case: if_max_fold_exactly_at_line_budget ===
class InputPreferMathMethodIfMaxFoldExactlyAtLineBudgetSliceViolation {
	int anotherVeryLongFieldNameUsedToFillTheProjectBudget, aVeryLongFieldNameUsedToFillTheProjectLine;

	int m() {
		if (aVeryLongFieldNameUsedToFillTheProjectLine // violation: Replace this if-else with 'Math.max(aVeryLongFieldNameUsedToFillTheProjectLine, anotherVeryLongFieldNameUsedToFillTheProjectBudget)'.
				> anotherVeryLongFieldNameUsedToFillTheProjectBudget)
			return aVeryLongFieldNameUsedToFillTheProjectLine;
		return anotherVeryLongFieldNameUsedToFillTheProjectBudget;
	}
}
// === end ===

// === case: if_max_fold_one_over_line_budget ===
class InputPreferMathMethodIfMaxFoldOneOverLineBudgetSliceViolation {
	int anotherVeryLongFieldNameUsedToFillTheProjectBudget, aVeryLongFieldNameUsedToFillTheProjectLines;

	int m() {
		if (aVeryLongFieldNameUsedToFillTheProjectLines // violation: Replace this if-else with 'Math.max(aVeryLongFieldNameUsedToFillTheProjectLines, anotherVeryLongFieldNameUsedToFillTheProjectBudget)'.
				> anotherVeryLongFieldNameUsedToFillTheProjectBudget)
			return aVeryLongFieldNameUsedToFillTheProjectLines;
		return anotherVeryLongFieldNameUsedToFillTheProjectBudget;
	}
}
// === end ===

// === case: if_max_fold_wider_than_an_already_over_line ===
class InputPreferMathMethodIfMaxFoldWiderThanAnAlreadyOverLineSliceViolation {
	int firstOperandWhoseLongNameTakesTheConditionLinePastAll, secondOperandWhoseLongNameTakesTheConditionLinesPast;

	int m() {
		if (firstOperandWhoseLongNameTakesTheConditionLinePastAll > secondOperandWhoseLongNameTakesTheConditionLinesPast) // violation: Replace this if-else with 'Math.max(firstOperandWhoseLongNameTakesTheConditionLinePastAll, secondOperandWhoseLongNameTakesTheConditionLinesPast)'.
			return firstOperandWhoseLongNameTakesTheConditionLinePastAll;
		return secondOperandWhoseLongNameTakesTheConditionLinesPast;
	}
}
// === end ===

// === case: max_ge ===
class InputPreferMathMethodTernaryMaxGeSliceViolation {
	int m(int a, int b) {
		return a >= b ? a : b; // violation: Use 'Math.max(a, b)' instead of 'a >= b ? a : b'.
	}
}
// === end ===

// === case: max_gt ===
class InputPreferMathMethodTernaryMaxGtSliceViolation {
	int m(int a, int b) {
		return a > b ? a : b; // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'.
	}
}
// === end ===

// === case: max_le ===
class InputPreferMathMethodTernaryMaxLeSliceViolation {
	int m(int a, int b) {
		return a <= b ? b : a; // violation: Use 'Math.max(a, b)' instead of 'a <= b ? b : a'.
	}
}
// === end ===

// === case: max_lt ===
class InputPreferMathMethodTernaryMaxLtSliceViolation {
	int m(int a, int b) {
		return a < b ? b : a; // violation: Use 'Math.max(a, b)' instead of 'a < b ? b : a'.
	}
}
// === end ===

// === case: max_with_array_access ===
class InputPreferMathMethodTernaryMaxWithArrayAccessSliceViolation {
	int m(int[] arr) {
		return arr[0] > arr[1] ? arr[0] : arr[1]; // violation: Use 'Math.max(arr[0], arr[1])' instead of 'arr[0] > arr[1] ? arr[0] : arr[1]'.
	}
}
// === end ===

// === case: max_with_char_literal ===
class InputPreferMathMethodTernaryMaxWithCharLiteralSliceViolation {
	int m(int c) {
		return c > 'a' ? c : 'a'; // violation: Use 'Math.max(c, 'a')' instead of 'c > 'a' ? c : 'a''.
	}
}
// === end ===

// === case: max_with_field_access ===
class InputPreferMathMethodTernaryMaxWithFieldAccessSliceViolation {
	int x;

	int m(InputPreferMathMethodTernaryMaxWithFieldAccessSliceViolation a, InputPreferMathMethodTernaryMaxWithFieldAccessSliceViolation b) {
		return a.x > b.x ? a.x : b.x; // violation: Use 'Math.max(a.x, b.x)' instead of 'a.x > b.x ? a.x : b.x'.
	}
}
// === end ===

// === case: max_with_literal ===
class InputPreferMathMethodTernaryMaxWithLiteralSliceViolation {
	int m(int a) {
		return a > 5 ? a : 5; // violation: Use 'Math.max(a, 5)' instead of 'a > 5 ? a : 5'.
	}
}
// === end ===

// === case: max_with_mixed_case_underscore_identifiers ===
class InputPreferMathMethodTernaryMaxWithMixedCaseUnderscoreIdentifiersSliceViolation {
	int m(int aB_1, int b) {
		return aB_1 > b ? aB_1 : b; // violation: Use 'Math.max(aB_1, b)' instead of 'aB_1 > b ? aB_1 : b'.
	}
}
// === end ===

// === case: max_with_pre_decrement ===
class InputPreferMathMethodTernaryMaxWithPreDecrementSliceViolation {
	int m(int a, int b) {
		return --a > b ? a : b; // violation: Use 'Math.max(--a, b)' instead of '--a > b ? a : b'.
	}
}
// === end ===

// === case: max_with_pre_increment ===
class InputPreferMathMethodTernaryMaxWithPreIncrementSliceViolation {
	int m(int a, int b) {
		return ++a > b ? a : b; // violation: Use 'Math.max(++a, b)' instead of '++a > b ? a : b'.
	}
}
// === end ===

// === case: max_with_pre_increment_right_operand ===
class InputPreferMathMethodTernaryMaxWithPreIncrementRightOperandSliceViolation {
	int m(int a, int b) {
		return a > ++b ? a : b; // violation: Use 'Math.max(a, ++b)' instead of 'a > ++b ? a : b'.
	}
}
// === end ===

// === case: max_with_signed_exponent_literal ===
class InputPreferMathMethodTernaryMaxWithSignedExponentLiteralSliceViolation {
	double m(double a) {
		return a > 1.5e-3 ? a : 1.5e-3; // violation: Use 'Math.max(a, 1.5e-3)' instead of 'a > 1.5e-3 ? a : 1.5e-3'.
	}
}
// === end ===

// === case: max_with_signed_right_operand ===
class InputPreferMathMethodTernaryMaxWithSignedRightOperandSliceViolation {
	int m(int a, int b) {
		return a > -b ? a : -b; // violation: Use 'Math.max(a, -b)' instead of 'a > -b ? a : -b'.
	}
}
// === end ===

// === case: max_with_super_access ===
class InputPreferMathMethodTernaryMaxWithSuperAccessSliceBase {
	int x;
}

class InputPreferMathMethodTernaryMaxWithSuperAccessSliceViolation extends InputPreferMathMethodTernaryMaxWithSuperAccessSliceBase {
	int m(int b) {
		return super.x > b ? super.x : b; // violation: Use 'Math.max(super.x, b)' instead of 'super.x > b ? super.x : b'.
	}
}
// === end ===

// === case: min_ge ===
class InputPreferMathMethodTernaryMinGeSliceViolation {
	int m(int a, int b) {
		return a >= b ? b : a; // violation: Use 'Math.min(a, b)' instead of 'a >= b ? b : a'.
	}
}
// === end ===

// === case: min_gt ===
class InputPreferMathMethodTernaryMinGtSliceViolation {
	int m(int a, int b) {
		return a > b ? b : a; // violation: Use 'Math.min(a, b)' instead of 'a > b ? b : a'.
	}
}
// === end ===

// === case: min_le ===
class InputPreferMathMethodTernaryMinLeSliceViolation {
	int m(int a, int b) {
		return a <= b ? a : b; // violation: Use 'Math.min(a, b)' instead of 'a <= b ? a : b'.
	}
}
// === end ===

// === case: min_lt ===
class InputPreferMathMethodTernaryMinLtSliceViolation {
	int m(int a, int b) {
		return a < b ? a : b; // violation: Use 'Math.min(a, b)' instead of 'a < b ? a : b'.
	}
}
// === end ===

// === case: ternary_chained_inner ===
class InputPreferMathMethodTernaryChainedInnerSliceViolation {
	int m(int a, int b, int c) {
		return a > b ? a : b > c ? b : c; // violation: Use 'Math.max(b, c)' instead of 'b > c ? b : c'.
	}
}
// === end ===

// === case: ternary_fold_already_over_line_budget ===
class InputPreferMathMethodTernaryFoldAlreadyOverLineBudgetSliceViolation {
	int alpha, aVeryLongOperandNameThatPushesTheFirstSpannedLineOfThisTernaryPastTheLimitOnItsOwnAlreadyIndeed, beta;

	int m() {
		return aVeryLongOperandNameThatPushesTheFirstSpannedLineOfThisTernaryPastTheLimitOnItsOwnAlreadyIndeed + (alpha > beta
				? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
				: beta);
	}
}
// === end ===

// === case: ternary_fold_exactly_at_line_budget ===
class InputPreferMathMethodTernaryFoldExactlyAtLineBudgetSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandWithALongName, trailingOperandPadded;

	int m() {
		return firstOperandWithALongName + secondOperandWithALongName + (alpha > beta
				? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
				: beta) + trailingOperandPadded;
	}
}
// === end ===

// === case: ternary_fold_one_over_line_budget ===
class InputPreferMathMethodTernaryFoldOneOverLineBudgetSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandWithALongName, trailingOperandPadding;

	int m() {
		return firstOperandWithALongName + secondOperandWithALongName + (alpha > beta
				? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
				: beta) + trailingOperandPadding;
	}
}
// === end ===

// === case: ternary_fold_over_budget_only_after_tab_expansion ===
class InputPreferMathMethodTernaryFoldOverBudgetOnlyAfterTabExpansionSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandWithALongName, trailingOperandName;

	int m() {
		synchronized (this) {
			synchronized (this) {
				synchronized (this) {
					return firstOperandWithALongName + secondOperandWithALongName + (alpha > beta
							? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
							: beta) + trailingOperandName;
				}
			}
		}
	}
}
// === end ===

// === case: ternary_fold_over_line_budget_with_directive_comment ===
class InputPreferMathMethodTernaryFoldOverLineBudgetWithDirectiveCommentSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandWithALongName, trailingOperandPadding;

	int m() {
		return firstOperandWithALongName + secondOperandWithALongName + (alpha > beta
				? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
				: beta) + trailingOperandPadding; // NOSONAR
	}
}
// === end ===

// === case: ternary_fold_wider_than_every_spanned_line ===
class InputPreferMathMethodTernaryFoldWiderThanEverySpannedLineSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandName, trailingOperand;

	int m() {
		return firstOperandWithALongName + secondOperandName + (alpha > beta
				? alpha // violation: Use 'Math.max(alpha, beta)' instead of 'alpha > beta ? alpha : beta'.
				: beta) + trailingOperand;
	}
}
// === end ===

// === case: ternary_multiline_comment_line_before_question_skip ===
// skip-reason: cannot rewrite the expression: nothing here is a supported Math shape, or folding it would lose a comment
class InputPreferMathMethodTernaryMultilineCommentLineBeforeQuestionSkipSliceViolation {
	int m(int a, int b) {
		return a > b
			// note
			? a : b; // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'.
	}
}
// === end ===

// === case: ternary_multiline_plain ===
class InputPreferMathMethodTernaryMultilinePlainSliceViolation {
	int m(int a, int b) {
		return a > b
				? a // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'.
				: b;
	}
}
// === end ===

// === case: ternary_multiline_question_at_column_zero_comment ===
// skip-reason: cannot rewrite the expression: nothing here is a supported Math shape, or folding it would lose a comment
class InputPreferMathMethodTernaryMultilineQuestionAtColumnZeroCommentSliceViolation {
	int m(int a, int b, int x, int y) {
		final var r = a > b
? a // mirrors x > y ? x : y elsewhere // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'.
: b;
		return r + x + y;
	}
}
// === end ===

// === case: ternary_non_comparison_first_on_one_line ===
class InputPreferMathMethodTernaryNonComparisonFirstOnOneLineSliceViolation {
	int m(boolean flag, int a, int b, int c, int d) {
		return foo(flag ? a : b, c < d ? c : d); // violation: Use 'Math.min(c, d)' instead of 'c < d ? c : d'.
	}
}
// === end ===

// === case: ternary_two_on_one_line ===
class InputPreferMathMethodTernaryTwoOnOneLineSliceViolation {
	int m(int a, int b, int c, int d) {
		return foo(a > b ? a : b, c < d ? c : d); // violation: Use 'Math.max(a, b)' instead of 'a > b ? a : b'. // violation: Use 'Math.min(c, d)' instead of 'c < d ? c : d'.
	}
}
// === end ===