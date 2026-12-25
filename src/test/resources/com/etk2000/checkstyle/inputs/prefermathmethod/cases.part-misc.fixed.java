package com.etk2000.checkstyle.inputs.prefermathmethod;

// === case: if_abs_fold_over_limit_narrower_than_its_padded_condition ===
class InputPreferMathMethodIfAbsFoldOverLimitNarrowerThanItsPaddedConditionSliceViolation {
	int m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return Math.abs(
				aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
		);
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
				else {
					return Math.max(
							firstOperandNamedToPassTheLimitOnceTabbedIn, secondOperandNamedToPassTheLimitOnceTabbed
					);
				}
			}
		}
	}
}
// === end ===

// === case: if_max_fold_one_over_line_budget ===
class InputPreferMathMethodIfMaxFoldOneOverLineBudgetSliceViolation {
	int anotherVeryLongFieldNameUsedToFillTheProjectBudget, aVeryLongFieldNameUsedToFillTheProjectLines;

	int m() {
		return Math.max(
				aVeryLongFieldNameUsedToFillTheProjectLines, anotherVeryLongFieldNameUsedToFillTheProjectBudget
		);
	}
}
// === end ===

// === case: if_max_fold_wider_than_an_already_over_line ===
class InputPreferMathMethodIfMaxFoldWiderThanAnAlreadyOverLineSliceViolation {
	int firstOperandWhoseLongNameTakesTheConditionLinePastAll, secondOperandWhoseLongNameTakesTheConditionLinesPast;

	int m() {
		return Math.max(
				firstOperandWhoseLongNameTakesTheConditionLinePastAll,
				secondOperandWhoseLongNameTakesTheConditionLinesPast
		);
	}
}
// === end ===

// === case: ternary_fold_already_over_line_budget ===
class InputPreferMathMethodTernaryFoldAlreadyOverLineBudgetSliceViolation {
	int alpha, aVeryLongOperandNameThatPushesTheFirstSpannedLineOfThisTernaryPastTheLimitOnItsOwnAlreadyIndeed, beta;

	int m() {
		return aVeryLongOperandNameThatPushesTheFirstSpannedLineOfThisTernaryPastTheLimitOnItsOwnAlreadyIndeed
				+ (Math.max(alpha, beta));
	}
}
// === end ===

// === case: ternary_fold_one_over_line_budget ===
class InputPreferMathMethodTernaryFoldOneOverLineBudgetSliceViolation {
	int alpha, beta, firstOperandWithALongName, secondOperandWithALongName, trailingOperandPadding;

	int m() {
		return firstOperandWithALongName + secondOperandWithALongName + (Math.max(alpha, beta))
				+ trailingOperandPadding;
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
					return firstOperandWithALongName + secondOperandWithALongName + (Math.max(alpha, beta))
							+ trailingOperandName;
				}
			}
		}
	}
}
// === end ===