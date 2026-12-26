// === case: cast_rewrite_over_limit_narrower_than_its_line ===
class InputPreferLiteralSuffixCastRewriteOverLimitNarrowerThanItsLineSliceViolation {
	long m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
				* 100L;
	}
}
// === end ===

// === case: folded_line_one_over_budget ===
class InputPreferLiteralSuffixFoldedLineOneOverBudgetSliceViolation {
	int aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthParameterValue)
				* 1000L;
	}
}
// === end ===

// === case: folded_line_over_budget_only_after_tab_expansion ===
class InputPreferLiteralSuffixFoldedLineOverBudgetOnlyAfterTabExpansionSliceViolation {
	int aFourthOperand, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		synchronized (this) {
			synchronized (this) {
				synchronized (this) {
					return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthOperand)
							* 100L;
				}
			}
		}
	}
}
// === end ===

// === case: lambda_argument_call_subject ===
class InputPreferLiteralSuffixLambdaArgumentCallSubjectSliceViolation {
	interface IntCalc {
		int value();
	}

	void m() {
		final var y = run(() -> 1) * 100L;
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: method_reference_argument_call_subject ===
class InputPreferLiteralSuffixMethodReferenceArgumentCallSubjectSliceViolation {
	interface IntCalc {
		int value();
	}

	static class Ints {
		static int one() {
			return 1;
		}
	}

	void m() {
		final var y = run(Ints::one) * 100L;
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: multi_line_ternary ===
class InputPreferLiteralSuffixMultiLineTernarySliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : 0;
	}
}
// === end ===

// === case: nested_same_type_cast ===
class InputPreferLiteralSuffixNestedSameTypeCastSliceViolation {
	long m(int x) {
		return x * 100L;
	}
}
// === end ===

// === case: ternary_cast_double ===
class InputPreferLiteralSuffixTernaryCastDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? x : 0;
	}
}
// === end ===

// === case: ternary_cast_float ===
class InputPreferLiteralSuffixTernaryCastFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? x : 0;
	}
}
// === end ===

// === case: ternary_cast_on_false ===
class InputPreferLiteralSuffixTernaryCastOnFalseSliceViolation {
	long m(boolean flag, int x) {
		return flag ? 0 : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_double ===
class InputPreferLiteralSuffixTernaryCastOnFalseDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? 0 : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_float ===
class InputPreferLiteralSuffixTernaryCastOnFalseFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? 0 : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_with_negative_literal_left ===
class InputPreferLiteralSuffixTernaryCastOnFalseWithNegativeLiteralLeftSliceViolation {
	long m(boolean flag, int x) {
		return flag ? -1 : x;
	}
}
// === end ===

// === case: ternary_cast_on_true ===
class InputPreferLiteralSuffixTernaryCastOnTrueSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : 0;
	}
}
// === end ===

// === case: ternary_cast_with_negative_literal ===
class InputPreferLiteralSuffixTernaryCastWithNegativeLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : -1;
	}
}
// === end ===

// === case: ternary_cast_with_positive_literal ===
class InputPreferLiteralSuffixTernaryCastWithPositiveLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : +1;
	}
}
// === end ===