package com.etk2000.checkstyle.inputs.preferliteralsuffix;

// === case: cast_at_end_of_line_subject_next ===
class InputPreferLiteralSuffixCastAtEndOfLineSubjectNextSliceViolation {
	long m(int x) {
		return (long) // violation: Use 'L' suffix on '100' instead of a cast.
			x * 100;
	}
}
// === end ===

// === case: cast_does_not_widen_an_enum_constant_double_field ===
class InputPreferLiteralSuffixCastDoesNotWidenAnEnumConstantDoubleFieldSliceViolation {
	enum Palette {
		LIGHT;

		static long scaled() {
			return (long) LIGHT.ratio * 100;
		}

		double ratio;
	}
}
// === end ===

// === case: cast_in_braceless_if_body ===
class InputPreferLiteralSuffixCastInBracelessIfBodySliceViolation {
	long m(boolean flag, int x, long total) {
		if (flag)
			total = (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
		return total;
	}
}
// === end ===

// === case: cast_in_for_condition ===
class InputPreferLiteralSuffixCastInForConditionSliceViolation {
	long m(long total) {
		for (int i = 1; (long) i < 100; ++i) // violation: Use 'L' suffix on '100' instead of a cast.
			total += i;
		return total;
	}
}
// === end ===

// === case: cast_in_multi_declarator ===
class InputPreferLiteralSuffixCastInMultiDeclaratorSliceViolation {
	long m(int x) {
		final long a = (long) x * 100, b = 2; // violation: Use 'L' suffix on '100' instead of a cast.
		return a + b;
	}
}
// === end ===

// === case: cast_in_switch_rule ===
class InputPreferLiteralSuffixCastInSwitchRuleSliceViolation {
	long m(int sel, int x) {
		return switch (sel) {
			case 1 -> (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
			default -> 0;
		};
	}
}
// === end ===

// === case: cast_in_ternary_condition ===
class InputPreferLiteralSuffixCastInTernaryConditionSliceViolation {
	long m(int x) {
		return ((long) x > 100) ? 1 : 2; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_inside_anonymous_class ===
class InputPreferLiteralSuffixCastInsideAnonymousClassSliceViolation {
	interface Calc {
		long value();
	}

	Calc m(int x) {
		return new Calc() {
			@Override
			public long value() {
				return (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
			}
		};
	}
}
// === end ===

// === case: cast_inside_block_lambda ===
class InputPreferLiteralSuffixCastInsideBlockLambdaSliceViolation {
	interface Calc {
		long value();
	}

	Calc m(int x) {
		return () -> {
			final long base = (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
			return base + 1;
		};
	}
}
// === end ===

// === case: cast_inside_lambda_body ===
class InputPreferLiteralSuffixCastInsideLambdaBodySliceViolation {
	interface Calc {
		long value();
	}

	Calc m(int x) {
		return () -> (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_inside_static_initializer ===
class InputPreferLiteralSuffixCastInsideStaticInitializerSliceViolation {
	private static final int BASE = 7;

	private static final long TOTAL;

	static {
		TOTAL = (long) BASE * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}

	long m() {
		return TOTAL;
	}
}
// === end ===

// === case: cast_subject_array_access ===
class InputPreferLiteralSuffixCastSubjectArrayAccessSliceViolation {
	long m(int[] arr, int i) {
		return (long) arr[i] * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_bitwise_not ===
class InputPreferLiteralSuffixCastSubjectBitwiseNotSliceViolation {
	long m(int x) {
		return (long) ~x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_chained_call ===
class InputPreferLiteralSuffixCastSubjectChainedCallSliceViolation {
	long m(String s) {
		return (long) s.trim().length() * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_char_literal_paren ===
class InputPreferLiteralSuffixCastSubjectCharLiteralParenSliceViolation {
	long m(String s) {
		return (long) s.indexOf(')') * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_char_variable ===
class InputPreferLiteralSuffixCastSubjectCharVariableSliceViolation {
	long m(char c) {
		return (long) c * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_float_under_double_cast ===
class InputPreferLiteralSuffixCastSubjectFloatUnderDoubleCastSliceViolation {
	double m(float f) {
		return (double) f * 100; // violation: Use 'd' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_long_under_double_cast ===
class InputPreferLiteralSuffixCastSubjectLongUnderDoubleCastSliceViolation {
	double m(long v) {
		return (double) v * 100; // violation: Use 'd' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_long_under_float_cast ===
class InputPreferLiteralSuffixCastSubjectLongUnderFloatCastSliceViolation {
	float m(long v) {
		return (float) v * 100; // violation: Use 'f' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_long_variable ===
class InputPreferLiteralSuffixCastSubjectLongVariableSliceViolation {
	long m(long v) {
		return (long) v * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_method_call ===
class InputPreferLiteralSuffixCastSubjectMethodCallSliceViolation {
	int len(String s) {
		return s.length();
	}

	long m(String s) {
		return (long) len(s) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_nested_array_access ===
class InputPreferLiteralSuffixCastSubjectNestedArrayAccessSliceViolation {
	long m(int[][] grid, int i, int j) {
		return (long) grid[i][j] * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_nested_cast ===
class InputPreferLiteralSuffixCastSubjectNestedCastSliceViolation {
	long m(long x) {
		return (long) (int) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_nested_field_access ===
class InputPreferLiteralSuffixCastSubjectNestedFieldAccessSliceViolation {
	long m(int[][] grid) {
		return (long) grid[0].length * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_nested_parenthesized_binary ===
class InputPreferLiteralSuffixCastSubjectNestedParenthesizedBinarySliceViolation {
	long m(int a, int b, int c) {
		return (long) ((a + b) + c) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_parenthesized_binary ===
class InputPreferLiteralSuffixCastSubjectParenthesizedBinarySliceViolation {
	long m(int x, int y) {
		return (long) (x + y) * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_prefix_increment ===
class InputPreferLiteralSuffixCastSubjectPrefixIncrementSliceViolation {
	long m(int i) {
		return (long) ++i * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_split_across_lines ===
class InputPreferLiteralSuffixCastSubjectSplitAcrossLinesSliceViolation {
	long m(String s) {
		return (long) s // violation: Use 'L' suffix on '100' instead of a cast.
			.length() * 100;
	}
}
// === end ===

// === case: cast_subject_string_with_operator ===
class InputPreferLiteralSuffixCastSubjectStringWithOperatorSliceViolation {
	long m() {
		return (long) "a*b".indexOf('*') * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_string_with_paren ===
class InputPreferLiteralSuffixCastSubjectStringWithParenSliceViolation {
	long m() {
		return (long) "a)b".length() * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_text_block ===
// skip-reason: cannot replace the cast with a suffix: a text block or comment inside the expression cannot survive the rewrite
class InputPreferLiteralSuffixCastSubjectTextBlockSliceViolation {
	long m() {
		return (long) """ // violation: Use 'L' suffix on '100' instead of a cast.
				ab""".length() * 100;
	}
}
// === end ===

// === case: cast_subject_this_field ===
class InputPreferLiteralSuffixCastSubjectThisFieldSliceViolation {
	private int value;

	long m(int value) {
		return (long) this.value * 100 + value; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_subject_unary_minus ===
class InputPreferLiteralSuffixCastSubjectUnaryMinusSliceViolation {
	long m(int x) {
		return (long) -x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_double_multiply ===
class InputPreferLiteralSuffixCastToDoubleMultiplySliceViolation {
	double m(int x) {
		return (double) x * 100; // violation: Use 'd' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_float_multiply ===
class InputPreferLiteralSuffixCastToFloatMultiplySliceViolation {
	float m(int x) {
		return (float) x * 100; // violation: Use 'f' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_add ===
class InputPreferLiteralSuffixCastToLongAddSliceViolation {
	long m(int x) {
		return (long) x + 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_bitwise_and ===
class InputPreferLiteralSuffixCastToLongBitwiseAndSliceViolation {
	long m(int x) {
		return (long) x & 255; // violation: Use 'L' suffix on '255' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_bitwise_or ===
class InputPreferLiteralSuffixCastToLongBitwiseOrSliceViolation {
	long m(int x) {
		return (long) x | 255; // violation: Use 'L' suffix on '255' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_bitwise_xor ===
class InputPreferLiteralSuffixCastToLongBitwiseXorSliceViolation {
	long m(int x) {
		return (long) x ^ 255; // violation: Use 'L' suffix on '255' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_divide ===
class InputPreferLiteralSuffixCastToLongDivideSliceViolation {
	long m(int x) {
		return (long) x / 10; // violation: Use 'L' suffix on '10' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_equals ===
class InputPreferLiteralSuffixCastToLongEqualsSliceViolation {
	boolean m(int x) {
		return (long) x == 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_greater_than ===
class InputPreferLiteralSuffixCastToLongGreaterThanSliceViolation {
	boolean m(int x) {
		return (long) x > 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_greater_than_or_equal ===
class InputPreferLiteralSuffixCastToLongGreaterThanOrEqualSliceViolation {
	boolean m(int x) {
		return (long) x >= 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_less_than ===
class InputPreferLiteralSuffixCastToLongLessThanSliceViolation {
	boolean m(int x) {
		return (long) x < 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_less_than_or_equal ===
class InputPreferLiteralSuffixCastToLongLessThanOrEqualSliceViolation {
	boolean m(int x) {
		return (long) x <= 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_modulo ===
class InputPreferLiteralSuffixCastToLongModuloSliceViolation {
	long m(int x) {
		return (long) x % 7; // violation: Use 'L' suffix on '7' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_multiply ===
class InputPreferLiteralSuffixCastToLongMultiplySliceViolation {
	long m(int x) {
		return (long) x * 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_not_equal ===
class InputPreferLiteralSuffixCastToLongNotEqualSliceViolation {
	boolean m(int x) {
		return (long) x != 100; // violation: Use 'L' suffix on '100' instead of a cast.
	}
}
// === end ===

// === case: cast_to_long_subtract ===
class InputPreferLiteralSuffixCastToLongSubtractSliceViolation {
	long m(int x) {
		return (long) x - 50; // violation: Use 'L' suffix on '50' instead of a cast.
	}
}
// === end ===

// === case: cast_widens_an_enum_constant_ordinal ===
class InputPreferLiteralSuffixCastWidensAnEnumConstantOrdinalSliceViolation {
	enum Palette {
		LIGHT;

		static long scaled() {
			return (long) LIGHT.ordinal() * 100; // violation: Use 'L' suffix on '100' instead of a cast.
		}
	}
}
// === end ===