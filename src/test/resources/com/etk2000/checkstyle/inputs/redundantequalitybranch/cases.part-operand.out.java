package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: operand_array_reference_both ===
class InputRedundantEqualityOperandArrayReferenceBothSliceViolation {
	int[] m(int[] a, int[] b) {
		return b;
	}
}
// === end ===

// === case: operand_boolean_both ===
class InputRedundantEqualityOperandBooleanBothSliceViolation {
	boolean m(boolean a, boolean b) {
		return b;
	}
}
// === end ===

// === case: operand_boxed_against_null ===
class InputRedundantEqualityOperandBoxedAgainstNullSliceViolation {
	Integer m(Integer a) {
		return null;
	}
}
// === end ===

// === case: operand_boxed_both ===
class InputRedundantEqualityOperandBoxedBothSliceViolation {
	Integer m(Integer a, Integer b) {
		return b;
	}
}
// === end ===

// === case: operand_boxed_floating_both ===
class InputRedundantEqualityOperandBoxedFloatingBothSliceViolation {
	Double m(Double a, Double b) {
		return b;
	}
}
// === end ===

// === case: operand_byte_and_short_into_int ===
class InputRedundantEqualityOperandByteAndShortIntoIntSliceViolation {
	int m(byte a, short b) {
		return b;
	}
}
// === end ===

// === case: operand_char_and_int_into_int ===
class InputRedundantEqualityOperandCharAndIntIntoIntSliceViolation {
	int m(char a, int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_anonymous_super_field ===
class InputRedundantEqualityOperandDroppedAnonymousSuperFieldSliceBase {
	int x;

	int m() {
		return x;
	}
}

class InputRedundantEqualityOperandDroppedAnonymousSuperFieldSliceViolation {
	final InputRedundantEqualityOperandDroppedAnonymousSuperFieldSliceBase pick = new InputRedundantEqualityOperandDroppedAnonymousSuperFieldSliceBase() {
		int x;

		@Override
		int m() {
			return x;
		}
	};
}
// === end ===

// === case: operand_dropped_boolean_constant ===
class InputRedundantEqualityOperandDroppedBooleanConstantSliceViolation {
	static final boolean ON = true;

	boolean m(boolean b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_catch_parameter ===
class InputRedundantEqualityOperandDroppedCatchParameterSliceViolation {
	Object m(Object t) {
		try {
			return t.toString();
		}
		catch (IllegalStateException e) {
			return t;
		}
	}
}
// === end ===

// === case: operand_dropped_char_constant ===
class InputRedundantEqualityOperandDroppedCharConstantSliceViolation {
	static final char MARK = 'm';

	char m(char b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_char_literal ===
class InputRedundantEqualityOperandDroppedCharLiteralSliceViolation {
	char m(char c) {
		return c;
	}
}
// === end ===

// === case: operand_dropped_constant_of_constant ===
class InputRedundantEqualityOperandDroppedConstantOfConstantSliceViolation {
	static final int BASE = 8;
	static final int LIMIT = BASE * 2 + BASE;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_enum_constant_body_super_field ===
enum InputRedundantEqualityOperandDroppedEnumConstantBodySuperFieldSliceViolation {
	ONE {
		int x;

		@Override
		int m() {
			return x;
		}
	};

	int x;

	int m() {
		return x;
	}
}
// === end ===

// === case: operand_dropped_field ===
class InputRedundantEqualityOperandDroppedFieldSliceViolation {
	int plain;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_foreach_variable ===
class InputRedundantEqualityOperandDroppedForeachVariableSliceViolation {
	void m(Object[] items, Object t, Object[] out) {
		for (var e : items) {
			out[0] = t;
			out[1] = e;
		}
	}
}
// === end ===

// === case: operand_dropped_implicit_lambda_parameter ===
// imports: java.util.function.IntBinaryOperator
class InputRedundantEqualityOperandDroppedImplicitLambdaParameterSliceViolation {
	final IntBinaryOperator pick = (p, q) -> {
		return q;
	};
}
// === end ===

// === case: operand_dropped_inherited_field ===
class InputRedundantEqualityOperandDroppedInheritedFieldSliceBase {
	int x;
}

class InputRedundantEqualityOperandDroppedInheritedFieldSliceViolation extends InputRedundantEqualityOperandDroppedInheritedFieldSliceBase {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_int_literal ===
class InputRedundantEqualityOperandDroppedIntLiteralSliceViolation {
	int m(int a) {
		return a;
	}
}
// === end ===

// === case: operand_dropped_interface_constant ===
interface InputRedundantEqualityOperandDroppedInterfaceConstantSliceLimits {
	int LIMIT = 16;
}

class InputRedundantEqualityOperandDroppedInterfaceConstantSliceViolation implements InputRedundantEqualityOperandDroppedInterfaceConstantSliceLimits {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_long_constant ===
class InputRedundantEqualityOperandDroppedLongConstantSliceViolation {
	static final long BIG = 3000000000L;

	long m(long b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_long_literal ===
class InputRedundantEqualityOperandDroppedLongLiteralSliceViolation {
	long m(long a) {
		return a;
	}
}
// === end ===

// === case: operand_dropped_minus_constant ===
class InputRedundantEqualityOperandDroppedMinusConstantSliceViolation {
	static final int BASE = 8;
	static final int LOWER = BASE - 1;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_naked_lambda_parameter ===
// imports: java.util.function.IntUnaryOperator
class InputRedundantEqualityOperandDroppedNakedLambdaParameterSliceViolation {
	final IntUnaryOperator pick = p -> {
		final int r;
		r = 0;
		return r;
	};
}
// === end ===

// === case: operand_dropped_null_literal ===
class InputRedundantEqualityOperandDroppedNullLiteralSliceViolation {
	String m(String a) {
		return a;
	}
}
// === end ===

// === case: operand_dropped_outer_super_field ===
class InputRedundantEqualityOperandDroppedOuterSuperFieldSliceBase {
	int x;
}

class InputRedundantEqualityOperandDroppedOuterSuperFieldSliceViolation extends InputRedundantEqualityOperandDroppedOuterSuperFieldSliceBase {
	class Inner {
		int x;

		int m() {
			return x;
		}
	}
}
// === end ===

// === case: operand_dropped_outer_this_field ===
class InputRedundantEqualityOperandDroppedOuterThisFieldSliceViolation {
	class Inner {
		int plain;

		int m() {
			return plain;
		}
	}

	int plain;
}
// === end ===

// === case: operand_dropped_parenthesized_constant ===
class InputRedundantEqualityOperandDroppedParenthesizedConstantSliceViolation {
	static final int BASE = 8;
	static final int SCALED = (BASE + 1) * 2;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_pattern_variable ===
class InputRedundantEqualityOperandDroppedPatternVariableSliceViolation {
	void m(Object o, String t, Object[] out) {
		if (o instanceof String s) {
			out[0] = t;
			out[1] = s;
		}
	}
}
// === end ===

// === case: operand_dropped_qualified_same_file_constant ===
class InputRedundantEqualityOperandDroppedQualifiedSameFileConstantSliceViolation {
	static class Holder {
		static final int LIMIT = 16;
	}

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_record_component ===
record InputRedundantEqualityOperandDroppedRecordComponentSliceViolation(int a, int b) {
	int pick() {
		return b;
	}
}
// === end ===

// === case: operand_dropped_resource ===
// imports: java.io.StringReader
class InputRedundantEqualityOperandDroppedResourceSliceViolation {
	Object m(Object t) {
		try (var in = new StringReader("")) {
			return t;
		}
	}
}
// === end ===

// === case: operand_dropped_same_file_constant ===
class InputRedundantEqualityOperandDroppedSameFileConstantSliceViolation {
	static final int LIMIT = 1 << 4;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_signed_parameter ===
class InputRedundantEqualityOperandDroppedSignedParameterSliceViolation {
	int m(int a, int b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_string_constant ===
class InputRedundantEqualityOperandDroppedStringConstantSliceViolation {
	static final String NAME = "n";

	String m(String b) {
		return b;
	}
}
// === end ===

// === case: operand_dropped_super_field ===
class InputRedundantEqualityOperandDroppedSuperFieldSliceBase {
	int x;
}

class InputRedundantEqualityOperandDroppedSuperFieldSliceViolation extends InputRedundantEqualityOperandDroppedSuperFieldSliceBase {
	int x;

	int m() {
		return x;
	}
}
// === end ===

// === case: operand_dropped_switch_pattern_binding ===
class InputRedundantEqualityOperandDroppedSwitchPatternBindingSliceViolation {
	void m(Object o, Integer t, Object[] out) {
		switch (o) {
			case Integer i -> {
				out[0] = t;
				out[1] = i;
			}
			default -> out[0] = o;
		}
	}
}
// === end ===

// === case: operand_dropped_this_field ===
class InputRedundantEqualityOperandDroppedThisFieldSliceViolation {
	int plain;

	int m(int plain) {
		return plain;
	}
}
// === end ===

// === case: operand_dropped_unary_minus_literal ===
class InputRedundantEqualityOperandDroppedUnaryMinusLiteralSliceViolation {
	int m(int a) {
		return a;
	}
}
// === end ===

// === case: operand_long_and_int_return_long ===
class InputRedundantEqualityOperandLongAndIntReturnLongSliceViolation {
	long m(long a, int b) {
		return b;
	}
}
// === end ===

// === case: operand_null_literal ===
class InputRedundantEqualityOperandNullLiteralSliceViolation {
	String m(String a) {
		return null;
	}
}
// === end ===

// === case: operand_object_and_boxed ===
class InputRedundantEqualityOperandObjectAndBoxedSliceViolation {
	Object m(Object a, Integer b) {
		return b;
	}
}
// === end ===

// === case: operand_signed_byte_kept_into_int ===
class InputRedundantEqualityOperandSignedByteKeptIntoIntSliceViolation {
	int m(byte a, byte b) {
		return -a;
	}
}
// === end ===

// === case: operand_signed_char_dropped_into_int ===
class InputRedundantEqualityOperandSignedCharDroppedIntoIntSliceViolation {
	int m(char c, char d) {
		return d;
	}
}
// === end ===

// === case: operand_signed_chars_both_into_object ===
class InputRedundantEqualityOperandSignedCharsBothIntoObjectSliceViolation {
	Object m(char c, char d) {
		return +d;
	}
}
// === end ===

// === case: operand_string_both ===
class InputRedundantEqualityOperandStringBothSliceViolation {
	String m(String a, String b) {
		return b;
	}
}
// === end ===

// === case: operand_surviving_array_index ===
class InputRedundantEqualityOperandSurvivingArrayIndexSliceViolation {
	int m(int a, int[] arr, int i) {
		return arr[i];
	}
}
// === end ===

// === case: operand_surviving_array_index_not_equal ===
class InputRedundantEqualityOperandSurvivingArrayIndexNotEqualSliceViolation {
	int m(int[] arr, int i, int b) {
		return arr[i];
	}
}
// === end ===

// === case: operand_surviving_enum_constant ===
class InputRedundantEqualityOperandSurvivingEnumConstantSliceViolation {
	enum Color {
		GREEN,
		RED
	}

	Color m(Color e) {
		return Color.RED;
	}
}
// === end ===

// === case: operand_surviving_field_access ===
class InputRedundantEqualityOperandSurvivingFieldAccessSliceViolation {
	static class Cell {
		int f;
	}

	int m(int a, Cell c) {
		return c.f;
	}
}
// === end ===

// === case: operand_surviving_static_field ===
class InputRedundantEqualityOperandSurvivingStaticFieldSliceViolation {
	static class Holder {
		static int counter;
	}

	int m(int a) {
		return Holder.counter;
	}
}
// === end ===

// === case: operand_surviving_volatile_field ===
class InputRedundantEqualityOperandSurvivingVolatileFieldSliceViolation {
	volatile int flag;

	int m(int a) {
		return flag;
	}
}
// === end ===

// === case: operand_this_and_param_return ===
class InputRedundantEqualityOperandThisAndParamReturnSliceViolation {
	Object m(Object o) {
		return o;
	}
}
// === end ===

// === case: operand_type_variable_both ===
class InputRedundantEqualityOperandTypeVariableBothSliceViolation {
	<T> T m(T a, T b) {
		return b;
	}
}
// === end ===

// === case: operand_var_arithmetic_local ===
class InputRedundantEqualityOperandVarArithmeticLocalSliceViolation {
	int m(int a, int y) {
		final var b = y + 1;
		return b;
	}
}
// === end ===

// === case: operand_var_local_surviving ===
class InputRedundantEqualityOperandVarLocalSurvivingSliceViolation {
	int m(int a, int y) {
		final var b = y;
		return b;
	}
}
// === end ===