package com.etk2000.checkstyle.inputs.preferliteralsuffix;

// === case: annotated_parameter_subject ===
class InputPreferLiteralSuffixAnnotatedParameterSubjectSliceViolation {
	long m(@Deprecated int x) {
		return (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: binary_literal_small ===
class InputPreferLiteralSuffixBinaryLiteralSmallSliceViolation {
	long m(int x) {
		return (long) x | 0b1010; // violation: Use 'L' suffix on '0b1010' instead of a cast.
	}
}
// === end ===

// === case: block_comment_spanning_the_fold ===
class InputPreferLiteralSuffixBlockCommentSpanningTheFoldSliceViolation {
	long m(int x) {
		return (long /* c // violation: Use 'L' suffix on '100' instead of a cast.
			*/ ) x * 100;
	}
}
// === end ===

// === case: cast_rewrite_narrower_than_its_line ===
class InputPreferLiteralSuffixCastRewriteNarrowerThanItsLineSliceViolation {
	long m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return (long) aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_rewrite_over_limit_narrower_than_its_line ===
class InputPreferLiteralSuffixCastRewriteOverLimitNarrowerThanItsLineSliceViolation {
	long m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
		return (long) aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_before_cast ===
class InputPreferLiteralSuffixCommentBeforeCastSliceViolation {
	long m(int x) {
		return /* c */ (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_between_cast_and_subject ===
class InputPreferLiteralSuffixCommentBetweenCastAndSubjectSliceViolation {
	long m(int x) {
		return (long) /* c */ x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_between_operator_and_literal ===
class InputPreferLiteralSuffixCommentBetweenOperatorAndLiteralSliceViolation {
	long m(int x) {
		return (long) x * /* c */ 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_between_subject_and_operator ===
class InputPreferLiteralSuffixCommentBetweenSubjectAndOperatorSliceViolation {
	long m(int x) {
		return (long) x /* c */ * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_in_folded_subject ===
// skip-reason: cannot replace the cast with a suffix: a text block or comment inside the expression cannot survive the rewrite
class InputPreferLiteralSuffixCommentInFoldedSubjectSliceViolation {
	long m(int x) {
		return (long) x /* c // violation: Use 'L' suffix on '100' instead of a cast.
			*/ * 100;
	}
}
// === end ===

// === case: comment_inside_cast_parens ===
class InputPreferLiteralSuffixCommentInsideCastParensSliceViolation {
	long m(int x) {
		return (/* c */ long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: comment_trailing_the_line ===
class InputPreferLiteralSuffixCommentTrailingTheLineSliceViolation {
	long m(int x) {
		return (long) x * 100; // keep me // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: complex_cast_subject_field_access ===
class InputPreferLiteralSuffixComplexCastSubjectFieldAccessSliceViolation {
	long m(int[] arr) {
		return (long) arr.length * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: decimal_underscores_with_double_cast ===
class InputPreferLiteralSuffixDecimalUnderscoresWithDoubleCastSliceViolation {
	double m(int x) {
		return (double) x * 1_000; // violation: Use 'd' suffix on '1_000' instead of a cast.
	}
}
// === end ===

// === case: directive_comment_between_cast_and_subject_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferLiteralSuffixDirectiveCommentBetweenCastAndSubjectSkippedSliceViolation {
	long m(int x) {
		return (long) /* NOSONAR */ x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: displaced_comment_with_open_literal_tail ===
// skip-reason: cannot replace the cast with a suffix: a text block or comment inside the expression cannot survive the rewrite
class InputPreferLiteralSuffixDisplacedCommentWithOpenLiteralTailSliceViolation {
	long m(int x) {
		return (/* c */ long) x * 100; /* tail // violation: Use 'L' suffix on '100' instead of a cast.
			*/
	}
}
// === end ===

// === case: escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferLiteralSuffixEscapedCommentEndSkippedSliceViolation {
	long m(int x, int y) {
		return (long) /* first \u002a\u002f y + /* second */ x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: folded_line_exactly_at_budget ===
class InputPreferLiteralSuffixFoldedLineExactlyAtBudgetSliceViolation {
	int aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (long) (aLongParameterName + anotherLongParameterName + aThirdLongParameterName // violation: Use 'L' suffix on '100' instead of a cast.
				+ aFourthParameterValue) * 100;
	}
}
// === end ===

// === case: folded_line_one_over_budget ===
class InputPreferLiteralSuffixFoldedLineOneOverBudgetSliceViolation {
	int aFourthParameterValue, aLongParameterName, anotherLongParameterName, aThirdLongParameterName;

	long m() {
		return (long) (aLongParameterName + anotherLongParameterName + aThirdLongParameterName // violation: Use 'L' suffix on '1000' instead of a cast.
				+ aFourthParameterValue) * 1000;
	}
}
// === end ===

// === case: folded_line_over_budget ===
class InputPreferLiteralSuffixFoldedLineOverBudgetSliceViolation {
	long m(int aLongParameterName, int anotherLongParameterName, int aThirdLongParameterName) {
		return (long) (aLongParameterName + anotherLongParameterName + aThirdLongParameterName // violation: Use 'L' suffix on '100' instead of a cast.
				+ aLongParameterName + anotherLongParameterName) * 100;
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
					return (long) (aLongParameterName + anotherLongParameterName + aThirdLongParameterName // violation: Use 'L' suffix on '100' instead of a cast.
							+ aFourthOperand) * 100;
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
		return (long) (aLongParameterName + anotherLongParameterName + aThirdLongParameterName + aFourthLongParameterName // violation: Use 'L' suffix on '100' instead of a cast.
				+ aLongParameterName) * 100;
	}
}
// === end ===

// === case: hex_literal ===
class InputPreferLiteralSuffixHexLiteralSliceViolation {
	long m(int x) {
		return (long) x * 0xFF; // violation: Use 'L' suffix on '0xFF' instead of a cast.
	}
}
// === end ===

// === case: hex_literal_positive_31bit ===
class InputPreferLiteralSuffixHexLiteralPositive31BitSliceViolation {
	long m(int x) {
		return (long) x | 0x7FFFFFFF; // violation: Use 'L' suffix on '0x7FFFFFFF' instead of a cast.
	}
}
// === end ===

// === case: hex_literal_with_underscores ===
class InputPreferLiteralSuffixHexLiteralWithUnderscoresSliceViolation {
	long m(int x) {
		return (long) x | 0xFF_FF; // violation: Use 'L' suffix on '0xFF_FF' instead of a cast.
	}
}
// === end ===

// === case: lambda_argument_call_subject ===
class InputPreferLiteralSuffixLambdaArgumentCallSubjectSliceViolation {
	interface IntCalc {
		int value();
	}

	void m() {
		final long y = (long) run(() -> 1) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: line_comment_before_next_line_subject ===
class InputPreferLiteralSuffixLineCommentBeforeNextLineSubjectSliceViolation {
	long m(int x) {
		return (long) // c // violation: Use 'L' suffix on '100' instead of a cast.
			x * 100;
	}
}
// === end ===

// === case: line_comment_inside_multi_line_cast ===
class InputPreferLiteralSuffixLineCommentInsideMultiLineCastSliceViolation {
	long m(int x) {
		return (long // c // violation: Use 'L' suffix on '100' instead of a cast.
			) x * 100;
	}
}
// === end ===

// === case: literal_binary_underscores ===
class InputPreferLiteralSuffixLiteralBinaryUnderscoresSliceViolation {
	long m(int x) {
		return (long) x | 0b1010_1010; // violation: Use 'L' suffix on '0b1010_1010' instead of a cast.
	}
}
// === end ===

// === case: literal_decimal_underscores ===
class InputPreferLiteralSuffixLiteralDecimalUnderscoresSliceViolation {
	long m(int x) {
		return (long) x * 1_000; // violation: Use 'L' suffix on '1_000' instead of a cast.
	}
}
// === end ===

// === case: literal_integer_max_value ===
class InputPreferLiteralSuffixLiteralIntegerMaxValueSliceViolation {
	long m(int x) {
		return (long) x * 2147483647; // violation: Use 'L' suffix on '2147483647' instead of a cast.
	}
}
// === end ===

// === case: literal_integer_min_value ===
class InputPreferLiteralSuffixLiteralIntegerMinValueSliceViolation {
	long m(int x) {
		return (long) x * -2147483648; // violation: Use 'L' suffix on '-2147483648' instead of a cast.
	}
}
// === end ===

// === case: literal_octal ===
class InputPreferLiteralSuffixLiteralOctalSliceViolation {
	long m(int x) {
		return (long) x * 010; // violation: Use 'L' suffix on '010' instead of a cast.
	}
}
// === end ===

// === case: literal_octal_positive_31bit ===
class InputPreferLiteralSuffixLiteralOctalPositive31bitSliceViolation {
	long m(int x) {
		return (long) x | 017777777777; // violation: Use 'L' suffix on '017777777777' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_arithmetic ===
class InputPreferLiteralSuffixLiteralOnLeftArithmeticSliceViolation {
	long m(int x) {
		return 100 + (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_bitwise ===
class InputPreferLiteralSuffixLiteralOnLeftBitwiseSliceViolation {
	long m(int x) {
		return 255 & (long) x; // violation: Use 'L' suffix on '255' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_comparison ===
class InputPreferLiteralSuffixLiteralOnLeftComparisonSliceViolation {
	boolean m(int x) {
		return 100 < (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_double ===
class InputPreferLiteralSuffixLiteralOnLeftDoubleSliceViolation {
	double m(int x) {
		return 100 * (double) x; // violation: Use 'd' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_equals ===
class InputPreferLiteralSuffixLiteralOnLeftEqualsSliceViolation {
	boolean m(int x) {
		return 100 == (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_float ===
class InputPreferLiteralSuffixLiteralOnLeftFloatSliceViolation {
	float m(int x) {
		return 100 * (float) x; // violation: Use 'f' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_greater_than ===
class InputPreferLiteralSuffixLiteralOnLeftGreaterThanSliceViolation {
	boolean m(int x) {
		return 100 > (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_greater_than_or_equal ===
class InputPreferLiteralSuffixLiteralOnLeftGreaterThanOrEqualSliceViolation {
	boolean m(int x) {
		return 100 >= (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_less_than_or_equal ===
class InputPreferLiteralSuffixLiteralOnLeftLessThanOrEqualSliceViolation {
	boolean m(int x) {
		return 100 <= (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_left_not_equal ===
class InputPreferLiteralSuffixLiteralOnLeftNotEqualSliceViolation {
	boolean m(int x) {
		return 100 != (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_line_above ===
class InputPreferLiteralSuffixLiteralOnLineAboveSliceViolation {
	long m(int x) {
		return 100
			+ (long) x; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: literal_on_next_line ===
class InputPreferLiteralSuffixLiteralOnNextLineSliceViolation {
	long m(int x) {
		return (long) x * // violation: Use 'L' suffix on '100' instead of a cast.
			100;
	}
}
// === end ===

// === case: literal_sign_with_space ===
class InputPreferLiteralSuffixLiteralSignWithSpaceSliceViolation {
	long m(int x) {
		return (long) x * - 100; // violation: Use 'L' suffix on '-100' instead of a cast.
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
		final long y = (long) run(Ints::one) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}

	int run(IntCalc c) {
		return c.value();
	}
}
// === end ===

// === case: multi_line_cast ===
class InputPreferLiteralSuffixMultiLineCastSliceViolation {
	long m(int x) {
		return (long // violation: Use 'L' suffix on '100' instead of a cast.
			) x * 100;
	}
}
// === end ===

// === case: multi_line_cast_literal_on_left ===
class InputPreferLiteralSuffixMultiLineCastLiteralOnLeftSliceViolation {
	long m(int x) {
		return 100 + ( // violation: Use 'L' suffix on '100' instead of a cast.
			long
			) x;
	}
}
// === end ===

// === case: multi_line_ternary ===
class InputPreferLiteralSuffixMultiLineTernarySliceViolation {
	long m(boolean flag, int x) {
		return flag
			? (long) x // violation: Use 'L' suffix on '0' instead of a cast.
			: 0;
	}
}
// === end ===

// === case: negated_literal_left ===
class InputPreferLiteralSuffixNegatedLiteralLeftSliceViolation {
	long m(int x) {
		return -100 + (long) x; // violation: Use 'L' suffix on '-100' instead of a cast.
	}
}
// === end ===

// === case: negated_literal_right ===
class InputPreferLiteralSuffixNegatedLiteralRightSliceViolation {
	long m(int x) {
		return (long) x * -100; // violation: Use 'L' suffix on '-100' instead of a cast.
	}
}
// === end ===

// === case: negated_literal_with_double_cast ===
class InputPreferLiteralSuffixNegatedLiteralWithDoubleCastSliceViolation {
	double m(int x) {
		return (double) x * -100; // violation: Use 'd' suffix on '-100' instead of a cast.
	}
}
// === end ===

// === case: negated_zero_with_long_cast ===
class InputPreferLiteralSuffixNegatedZeroWithLongCastSliceViolation {
	long m(int x) {
		return (long) x * -0; // violation: Use 'L' suffix on '-0' instead of a cast.
	}
}
// === end ===

// === case: nested_same_type_cast ===
class InputPreferLiteralSuffixNestedSameTypeCastSliceViolation {
	long m(int x) {
		return (long) (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: non_identifier_cast_subject ===
class InputPreferLiteralSuffixNonIdentifierCastSubjectSliceViolation {
	long m(int x) {
		return (long) (x) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: operator_on_next_line ===
class InputPreferLiteralSuffixOperatorOnNextLineSliceViolation {
	long m(int x) {
		return (long) x // violation: Use 'L' suffix on '100' instead of a cast.
			* 100;
	}
}
// === end ===

// === case: positive_unary_literal_left ===
class InputPreferLiteralSuffixPositiveUnaryLiteralLeftSliceViolation {
	long m(int x) {
		return +100 + (long) x; // violation: Use 'L' suffix on '+100' instead of a cast.
	}
}
// === end ===

// === case: positive_unary_literal_right ===
class InputPreferLiteralSuffixPositiveUnaryLiteralRightSliceViolation {
	long m(int x) {
		return (long) x * +100; // violation: Use 'L' suffix on '+100' instead of a cast.
	}
}
// === end ===

// === case: positive_zero_with_double_cast ===
class InputPreferLiteralSuffixPositiveZeroWithDoubleCastSliceViolation {
	double m(int x) {
		return (double) x * +0; // violation: Use 'd' suffix on '+0' instead of a cast.
	}
}
// === end ===

// === case: supplementary_codepoint_in_subject ===
class InputPreferLiteralSuffixSupplementaryCodepointInSubjectSliceViolation {
	long m(int x𝟙) {
		return (long) x𝟙 * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_double ===
class InputPreferLiteralSuffixTernaryCastDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? (double) x : 0; // violation: Use 'd' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_float ===
class InputPreferLiteralSuffixTernaryCastFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? (float) x : 0; // violation: Use 'f' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_on_false ===
class InputPreferLiteralSuffixTernaryCastOnFalseSliceViolation {
	long m(boolean flag, int x) {
		return flag ? 0 : (long) x; // violation: Use 'L' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_on_false_double ===
class InputPreferLiteralSuffixTernaryCastOnFalseDoubleSliceViolation {
	double m(boolean flag, int x) {
		return flag ? 0 : (double) x; // violation: Use 'd' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_on_false_float ===
class InputPreferLiteralSuffixTernaryCastOnFalseFloatSliceViolation {
	float m(boolean flag, int x) {
		return flag ? 0 : (float) x; // violation: Use 'f' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_on_false_with_negative_literal_left ===
class InputPreferLiteralSuffixTernaryCastOnFalseWithNegativeLiteralLeftSliceViolation {
	long m(boolean flag, int x) {
		return flag ? -1 : (long) x; // violation: Use 'L' suffix on '-1' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_on_true ===
class InputPreferLiteralSuffixTernaryCastOnTrueSliceViolation {
	long m(boolean flag, int x) {
		return flag ? (long) x : 0; // violation: Use 'L' suffix on '0' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_with_negative_literal ===
class InputPreferLiteralSuffixTernaryCastWithNegativeLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? (long) x : -1; // violation: Use 'L' suffix on '-1' instead of a cast.
	}
}
// === end ===

// === case: ternary_cast_with_positive_literal ===
class InputPreferLiteralSuffixTernaryCastWithPositiveLiteralSliceViolation {
	long m(boolean flag, int x) {
		return flag ? (long) x : +1; // violation: Use 'L' suffix on '+1' instead of a cast.
	}
}
// === end ===

// === case: two_casts_on_one_line ===
class InputPreferLiteralSuffixTwoCastsOnOneLineSliceViolation {
	long m(int a, int b) {
		return (long) a * 100 + (long) b * 200; // violation: Use 'L' suffix on '100' instead of a cast. // violation: Use 'L' suffix on '200' instead of a cast.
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
		) + (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===