package com.etk2000.checkstyle.inputs.preferliteralsuffix;

// === case: annotated_parameter_subject ===
class InputPreferLiteralSuffixAnnotatedParameterSubjectSliceViolation {
	long m(@Deprecated int x) {
		return x * 100L;
	}
}
// === end ===

// === case: binary_literal_small ===
class InputPreferLiteralSuffixBinaryLiteralSmallSliceViolation {
	long m(int x) {
		return x | 0b1010L;
	}
}
// === end ===

// === case: block_comment_spanning_the_fold ===
class InputPreferLiteralSuffixBlockCommentSpanningTheFoldSliceViolation {
	long m(int x) {
		return x * 100L; // c
	}
}
// === end ===

// === case: cast_rewrite_narrower_than_its_line ===
class InputPreferLiteralSuffixCastRewriteNarrowerThanItsLineSliceViolation {
	long m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa * 100L;
	}
}
// === end ===

// === case: cast_rewrite_over_limit_narrower_than_its_line ===
class InputPreferLiteralSuffixCastRewriteOverLimitNarrowerThanItsLineSliceViolation {
	long m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa * 100L;
	}
}
// === end ===

// === case: comment_before_cast ===
class InputPreferLiteralSuffixCommentBeforeCastSliceViolation {
	long m(int x) {
		return /* c */ x * 100L;
	}
}
// === end ===

// === case: comment_between_cast_and_subject ===
class InputPreferLiteralSuffixCommentBetweenCastAndSubjectSliceViolation {
	long m(int x) {
		return x * 100L; // c
	}
}
// === end ===

// === case: comment_between_operator_and_literal ===
class InputPreferLiteralSuffixCommentBetweenOperatorAndLiteralSliceViolation {
	long m(int x) {
		return x * /* c */ 100L;
	}
}
// === end ===

// === case: comment_between_subject_and_operator ===
class InputPreferLiteralSuffixCommentBetweenSubjectAndOperatorSliceViolation {
	long m(int x) {
		return x /* c */ * 100L;
	}
}
// === end ===

// === case: comment_in_folded_subject ===
// skip-reason: cannot replace the cast with a suffix: a text block or comment inside the expression cannot survive the rewrite
class InputPreferLiteralSuffixCommentInFoldedSubjectSliceViolation {
	long m(int x) {
		return (long) x /* c
			*/ * 100;
	}
}
// === end ===

// === case: comment_inside_cast_parens ===
class InputPreferLiteralSuffixCommentInsideCastParensSliceViolation {
	long m(int x) {
		return x * 100L; // c
	}
}
// === end ===

// === case: comment_trailing_the_line ===
class InputPreferLiteralSuffixCommentTrailingTheLineSliceViolation {
	long m(int x) {
		return x * 100L; // keep me
	}
}
// === end ===

// === case: complex_cast_subject_field_access ===
class InputPreferLiteralSuffixComplexCastSubjectFieldAccessSliceViolation {
	long m(int[] arr) {
		return arr.length * 100L;
	}
}
// === end ===

// === case: decimal_underscores_with_double_cast ===
class InputPreferLiteralSuffixDecimalUnderscoresWithDoubleCastSliceViolation {
	double m(int x) {
		return x * 1_000d;
	}
}
// === end ===

// === case: directive_comment_between_cast_and_subject_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferLiteralSuffixDirectiveCommentBetweenCastAndSubjectSkippedSliceViolation {
	long m(int x) {
		return (long) /* NOSONAR */ x * 100;
	}
}
// === end ===

// === case: displaced_comment_with_open_literal_tail ===
// skip-reason: cannot replace the cast with a suffix: a text block or comment inside the expression cannot survive the rewrite
class InputPreferLiteralSuffixDisplacedCommentWithOpenLiteralTailSliceViolation {
	long m(int x) {
		return (/* c */ long) x * 100; /* tail
			*/
	}
}
// === end ===

// === case: escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferLiteralSuffixEscapedCommentEndSkippedSliceViolation {
	long m(int x, int y) {
		return (long) /* first \u002a\u002f y + /* second */ x * 100;
	}
}
// === end ===

// === case: folded_line_exactly_at_budget ===
class InputPreferLiteralSuffixFoldedLineExactlyAtBudgetSliceViolation {
	int aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthParameterValue) * 100L;
	}
}
// === end ===

// === case: folded_line_one_over_budget ===
class InputPreferLiteralSuffixFoldedLineOneOverBudgetSliceViolation {
	int aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthParameterValue) * 1000L;
	}
}
// === end ===

// === case: folded_line_over_budget ===
class InputPreferLiteralSuffixFoldedLineOverBudgetSliceViolation {
	long m(int aLongParameterName, int anotherLongParameterName, int aThirdLongParameterName) {
		return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aLongParameterName + anotherLongParameterName) * 100L;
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
					return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthOperand) * 100L;
				}
			}
		}
	}
}
// === end ===

// === case: folded_line_wider_than_an_already_over_line ===
class InputPreferLiteralSuffixFoldedLineWiderThanAnAlreadyOverLineSliceViolation {
	int aFourthLongParameterName, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthLongParameterName + aLongParameterName) * 100L;
	}
}
// === end ===

// === case: hex_literal ===
class InputPreferLiteralSuffixHexLiteralSliceViolation {
	long m(int x) {
		return x * 0xFFL;
	}
}
// === end ===

// === case: hex_literal_positive_31bit ===
class InputPreferLiteralSuffixHexLiteralPositive31BitSliceViolation {
	long m(int x) {
		return x | 0x7FFFFFFFL;
	}
}
// === end ===

// === case: hex_literal_with_underscores ===
class InputPreferLiteralSuffixHexLiteralWithUnderscoresSliceViolation {
	long m(int x) {
		return x | 0xFF_FFL;
	}
}
// === end ===

// === case: lambda_argument_call_subject ===
class InputPreferLiteralSuffixLambdaArgumentCallSubjectSliceViolation {
	interface IntCalc {
		int value();
	}

	void m() {
		final long y = run(() -> 1) * 100L;
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: line_comment_before_next_line_subject ===
class InputPreferLiteralSuffixLineCommentBeforeNextLineSubjectSliceViolation {
	long m(int x) {
		return x * 100L; // c
	}
}
// === end ===

// === case: line_comment_inside_multi_line_cast ===
class InputPreferLiteralSuffixLineCommentInsideMultiLineCastSliceViolation {
	long m(int x) {
		return x * 100L; // c
	}
}
// === end ===

// === case: literal_binary_underscores ===
class InputPreferLiteralSuffixLiteralBinaryUnderscoresSliceViolation {
	long m(int x) {
		return x | 0b1010_1010L;
	}
}
// === end ===

// === case: literal_decimal_underscores ===
class InputPreferLiteralSuffixLiteralDecimalUnderscoresSliceViolation {
	long m(int x) {
		return x * 1_000L;
	}
}
// === end ===

// === case: literal_integer_max_value ===
class InputPreferLiteralSuffixLiteralIntegerMaxValueSliceViolation {
	long m(int x) {
		return x * 2147483647L;
	}
}
// === end ===

// === case: literal_integer_min_value ===
class InputPreferLiteralSuffixLiteralIntegerMinValueSliceViolation {
	long m(int x) {
		return x * -2147483648L;
	}
}
// === end ===

// === case: literal_octal ===
class InputPreferLiteralSuffixLiteralOctalSliceViolation {
	long m(int x) {
		return x * 010L;
	}
}
// === end ===

// === case: literal_octal_positive_31bit ===
class InputPreferLiteralSuffixLiteralOctalPositive31bitSliceViolation {
	long m(int x) {
		return x | 017777777777L;
	}
}
// === end ===

// === case: literal_on_left_arithmetic ===
class InputPreferLiteralSuffixLiteralOnLeftArithmeticSliceViolation {
	long m(int x) {
		return 100L + x;
	}
}
// === end ===

// === case: literal_on_left_bitwise ===
class InputPreferLiteralSuffixLiteralOnLeftBitwiseSliceViolation {
	long m(int x) {
		return 255L & x;
	}
}
// === end ===

// === case: literal_on_left_comparison ===
class InputPreferLiteralSuffixLiteralOnLeftComparisonSliceViolation {
	boolean m(int x) {
		return 100L < x;
	}
}
// === end ===

// === case: literal_on_left_double ===
class InputPreferLiteralSuffixLiteralOnLeftDoubleSliceViolation {
	double m(int x) {
		return 100d * x;
	}
}
// === end ===

// === case: literal_on_left_equals ===
class InputPreferLiteralSuffixLiteralOnLeftEqualsSliceViolation {
	boolean m(int x) {
		return 100L == x;
	}
}
// === end ===

// === case: literal_on_left_float ===
class InputPreferLiteralSuffixLiteralOnLeftFloatSliceViolation {
	float m(int x) {
		return 100f * x;
	}
}
// === end ===

// === case: literal_on_left_greater_than ===
class InputPreferLiteralSuffixLiteralOnLeftGreaterThanSliceViolation {
	boolean m(int x) {
		return 100L > x;
	}
}
// === end ===

// === case: literal_on_left_greater_than_or_equal ===
class InputPreferLiteralSuffixLiteralOnLeftGreaterThanOrEqualSliceViolation {
	boolean m(int x) {
		return 100L >= x;
	}
}
// === end ===

// === case: literal_on_left_less_than_or_equal ===
class InputPreferLiteralSuffixLiteralOnLeftLessThanOrEqualSliceViolation {
	boolean m(int x) {
		return 100L <= x;
	}
}
// === end ===

// === case: literal_on_left_not_equal ===
class InputPreferLiteralSuffixLiteralOnLeftNotEqualSliceViolation {
	boolean m(int x) {
		return 100L != x;
	}
}
// === end ===

// === case: literal_on_line_above ===
class InputPreferLiteralSuffixLiteralOnLineAboveSliceViolation {
	long m(int x) {
		return 100L + x;
	}
}
// === end ===

// === case: literal_on_next_line ===
class InputPreferLiteralSuffixLiteralOnNextLineSliceViolation {
	long m(int x) {
		return x * 100L;
	}
}
// === end ===

// === case: literal_sign_with_space ===
class InputPreferLiteralSuffixLiteralSignWithSpaceSliceViolation {
	long m(int x) {
		return x * - 100L;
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
		final long y = run(Ints::one) * 100L;
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: multi_line_cast ===
class InputPreferLiteralSuffixMultiLineCastSliceViolation {
	long m(int x) {
		return x * 100L;
	}
}
// === end ===

// === case: multi_line_cast_literal_on_left ===
class InputPreferLiteralSuffixMultiLineCastLiteralOnLeftSliceViolation {
	long m(int x) {
		return 100L + x;
	}
}
// === end ===

// === case: multi_line_ternary ===
class InputPreferLiteralSuffixMultiLineTernarySliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : 0L;
	}
}
// === end ===

// === case: negated_literal_left ===
class InputPreferLiteralSuffixNegatedLiteralLeftSliceViolation {
	long m(int x) {
		return -100L + x;
	}
}
// === end ===

// === case: negated_literal_right ===
class InputPreferLiteralSuffixNegatedLiteralRightSliceViolation {
	long m(int x) {
		return x * -100L;
	}
}
// === end ===

// === case: negated_literal_with_double_cast ===
class InputPreferLiteralSuffixNegatedLiteralWithDoubleCastSliceViolation {
	double m(int x) {
		return x * -100d;
	}
}
// === end ===

// === case: negated_zero_with_long_cast ===
class InputPreferLiteralSuffixNegatedZeroWithLongCastSliceViolation {
	long m(int x) {
		return x * -0L;
	}
}
// === end ===

// === case: nested_same_type_cast ===
class InputPreferLiteralSuffixNestedSameTypeCastSliceViolation {
	long m(int x) {
		return (long) x * 100L;
	}
}
// === end ===

// === case: non_identifier_cast_subject ===
class InputPreferLiteralSuffixNonIdentifierCastSubjectSliceViolation {
	long m(int x) {
		return (x) * 100L;
	}
}
// === end ===

// === case: operator_on_next_line ===
class InputPreferLiteralSuffixOperatorOnNextLineSliceViolation {
	long m(int x) {
		return x * 100L;
	}
}
// === end ===

// === case: positive_unary_literal_left ===
class InputPreferLiteralSuffixPositiveUnaryLiteralLeftSliceViolation {
	long m(int x) {
		return +100L + x;
	}
}
// === end ===

// === case: positive_unary_literal_right ===
class InputPreferLiteralSuffixPositiveUnaryLiteralRightSliceViolation {
	long m(int x) {
		return x * +100L;
	}
}
// === end ===

// === case: positive_zero_with_double_cast ===
class InputPreferLiteralSuffixPositiveZeroWithDoubleCastSliceViolation {
	double m(int x) {
		return x * +0d;
	}
}
// === end ===

// === case: supplementary_codepoint_in_subject ===
class InputPreferLiteralSuffixSupplementaryCodepointInSubjectSliceViolation {
	long m(int x𝟙) {
		return x𝟙 * 100L;
	}
}
// === end ===

// === case: ternary_cast_double ===
class InputPreferLiteralSuffixTernaryCastDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? x : 0d;
	}
}
// === end ===

// === case: ternary_cast_float ===
class InputPreferLiteralSuffixTernaryCastFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? x : 0f;
	}
}
// === end ===

// === case: ternary_cast_on_false ===
class InputPreferLiteralSuffixTernaryCastOnFalseSliceViolation {
	long m(boolean flag, int x) {
		return flag ? 0L : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_double ===
class InputPreferLiteralSuffixTernaryCastOnFalseDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? 0d : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_float ===
class InputPreferLiteralSuffixTernaryCastOnFalseFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? 0f : x;
	}
}
// === end ===

// === case: ternary_cast_on_false_with_negative_literal_left ===
class InputPreferLiteralSuffixTernaryCastOnFalseWithNegativeLiteralLeftSliceViolation {
	long m(boolean flag, int x) {
		return flag ? -1L : x;
	}
}
// === end ===

// === case: ternary_cast_on_true ===
class InputPreferLiteralSuffixTernaryCastOnTrueSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : 0L;
	}
}
// === end ===

// === case: ternary_cast_with_negative_literal ===
class InputPreferLiteralSuffixTernaryCastWithNegativeLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : -1L;
	}
}
// === end ===

// === case: ternary_cast_with_positive_literal ===
class InputPreferLiteralSuffixTernaryCastWithPositiveLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? x : +1L;
	}
}
// === end ===

// === case: two_casts_on_one_line ===
class InputPreferLiteralSuffixTwoCastsOnOneLineSliceViolation {
	long m(int a, int b) {
		return a * 100L + b * 200L;
	}
}
// === end ===

// === case: unrelated_wrap_outside_the_span ===
class InputPreferLiteralSuffixUnrelatedWrapOutsideTheSpanSliceViolation {
	int len(int a, int b) {
		return a + b;
	}

	long m(int a, int b, int x) {
		return len(
				a,
				b
		) + x * 100L;
	}
}
// === end ===