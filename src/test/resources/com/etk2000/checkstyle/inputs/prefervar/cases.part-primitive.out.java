package com.etk2000.checkstyle.inputs.prefervar;

// === case: primitive_local_annotated_and_non_final_converts ===
class InputPreferVarPrimitiveLocalAnnotatedAndNonFinalConvertsSliceViolation {
	int m(String text) {
		@SuppressWarnings("unused")
		final var n = text.length();
		var m = text.length();
		m += n;
		return m;
	}
}
// === end ===

// === case: primitive_local_arithmetic_converts ===
class InputPreferVarPrimitiveLocalArithmeticConvertsSliceViolation {
	void m(int a, int b, short small, long l, float f) {
		final var sum = a + b;
		final var promoted = a + small;
		final var negated = -small;
		final var shifted = l << a;
		final var bits = a & b;
		final var half = a / 2.0;
		final var difference = a - b;
		final var product = a * b;
		final var ratio = a / b;
		final var remainder = a % b;
		final var signedShift = a >> 1;
		final var unsignedShift = a >>> 1;
		final var either = a | b;
		final var exclusive = a ^ b;
		final var inverted = ~a;
		final var unaryPlus = +small;
		final var byLong = a << l;
		final var mixed = l + a;
		final var scaled = f * a;
		final long wideSum = a + b;
		final double quotient = a / 2;
	}
}
// === end ===

// === case: primitive_local_conditional_converts ===
class InputPreferVarPrimitiveLocalConditionalConvertsSliceViolation {
	void m(boolean flag, int a, int b, short small) {
		final var max = flag ? a : b;
		final var one = flag ? 1 : 2;
		final long wide = flag ? a : b;
		final int mixed = flag ? a : small;
	}
}
// === end ===

// === case: primitive_local_field_access_converts ===
// imports: java.awt.Point
class InputPreferVarPrimitiveLocalFieldAccessConvertsSliceViolation {
	void m(int[] values, Point point) {
		final var length = values.length;
		final var max = Integer.MAX_VALUE;
		final var px = point.x;
		final long wideLength = values.length;
	}
}
// === end ===

// === case: primitive_local_generic_method_warns ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferVarPrimitiveLocalGenericMethodWarnsSliceViolation {
	int m(List<Integer> ints) {
		final int max = Collections.max(ints);
		return max;
	}
}
// === end ===

// === case: primitive_local_generic_method_with_primitive_return ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferVarPrimitiveLocalGenericMethodWithPrimitiveReturnSliceViolation {
	int m(List<String> words) {
		final var index = Collections.binarySearch(words, "b");
		return index;
	}
}
// === end ===

// === case: primitive_local_method_exact_each_primitive_converts ===
// imports: java.nio.ByteBuffer
class InputPreferVarPrimitiveLocalMethodExactEachPrimitiveConvertsSliceViolation {
	void m(String text, ByteBuffer buffer, short small, int bits, double d) {
		final var b = buffer.get();
		final var c = text.charAt(0);
		final var s = Short.reverseBytes(small);
		final var t = System.nanoTime();
		final var f = Float.intBitsToFloat(bits);
		final var r = Math.sqrt(d);
		final var e = text.isEmpty();
	}
}
// === end ===

// === case: primitive_local_method_int_into_int_converts ===
class InputPreferVarPrimitiveLocalMethodIntIntoIntConvertsSliceViolation {
	int m(String text) {
		final var n = text.length();
		return n;
	}
}
// === end ===

// === case: primitive_local_method_narrow_short_into_int_warns ===
class InputPreferVarPrimitiveLocalMethodNarrowShortIntoIntWarnsSliceViolation {
	int m(short small) {
		final int i = Short.reverseBytes(small);
		return i;
	}
}
// === end ===

// === case: primitive_local_method_unboxing_warns ===
// imports: java.util.List
class InputPreferVarPrimitiveLocalMethodUnboxingWarnsSliceViolation {
	void m(String text, List<Integer> ints) {
		final int v = Integer.valueOf(text);
		final int f = ints.get(1);
		final boolean b = Boolean.valueOf(text);
	}
}
// === end ===

// === case: primitive_local_method_widening_warns ===
// imports: java.nio.ByteBuffer
class InputPreferVarPrimitiveLocalMethodWideningWarnsSliceViolation {
	void m(String text, ByteBuffer buffer, int bits) {
		final long l = text.length();
		final int ci = text.charAt(0);
		final double w = Float.intBitsToFloat(bits);
		final long bl = buffer.get();
	}
}
// === end ===

// === case: primitive_local_module_class_receiver_converts ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPrimitiveReturns
class InputPreferVarPrimitiveLocalModuleClassReceiverConvertsSliceViolation {
	void m(ClasspathPrimitiveReturns turn) {
		final var damage = turn.modifier(1);
		final int narrow = turn.small();
		final int unboxed = turn.boxed();
	}
}
// === end ===

// === case: primitive_local_module_class_receiver_same_package_converts ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalModuleClassReceiverSamePackageConvertsSliceViolation {
	int m(ClasspathPrimitiveReturns turn) {
		final var damage = turn.modifier(1);
		final int narrow = turn.small();
		return damage + narrow;
	}
}
// === end ===

// === case: primitive_local_name_and_index_converts ===
class InputPreferVarPrimitiveLocalNameAndIndexConvertsSliceViolation {
	void m(int a, int[] values, Integer boxed) {
		final var copy = a;
		final var first = values[0];
		final long wideFirst = values[0];
		final long wide = a;
		final int unboxed = boxed;
	}
}
// === end ===

// === case: primitive_local_negated_narrow_constant_warns ===
class InputPreferVarPrimitiveLocalNegatedNarrowConstantWarnsSliceViolation {
	static final short SMALL = 3;

	short m() {
		final short negated = -SMALL;
		return negated;
	}
}
// === end ===

// === case: primitive_local_non_public_overload_other_package_converts ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathNonPublicPrimitiveOverloads
class InputPreferVarPrimitiveLocalNonPublicOverloadOtherPackageConvertsSliceViolation {
	void m(ClasspathNonPublicPrimitiveOverloads meter) {
		final var read = meter.read("ms");
		final var scaled = meter.scaled("ms");
		final var parsed = ClasspathNonPublicPrimitiveOverloads.parse("ms");
	}
}
// === end ===

// === case: primitive_local_non_public_overload_same_package_warns ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalNonPublicOverloadSamePackageWarnsSliceViolation {
	void m(ClasspathNonPublicPrimitiveOverloads meter) {
		final long read = meter.read("ms");
		final long scaled = meter.scaled("ms");
		final long parsed = ClasspathNonPublicPrimitiveOverloads.parse("ms");
	}
}
// === end ===

// === case: primitive_local_non_public_overload_subclass_other_package ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathNonPublicPrimitiveOverloads
class InputPreferVarPrimitiveLocalNonPublicOverloadSubclassOtherPackageSliceViolation extends ClasspathNonPublicPrimitiveOverloads {
	void m() {
		final var read = this.read("ms");
		final var superRead = super.read("ms");
		final long scaled = this.scaled("ms");
		final long bare = read("ms");
	}
}
// === end ===

// === case: primitive_local_non_public_overload_subclass_same_package_warns ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalNonPublicOverloadSubclassSamePackageWarnsSliceViolation extends ClasspathNonPublicPrimitiveOverloads {
	void m() {
		final long read = this.read("ms");
		final long superRead = super.read("ms");
		final long bare = read("ms");
	}
}
// === end ===

// === case: primitive_local_overload_disagreeing_returns_warns ===
class InputPreferVarPrimitiveLocalOverloadDisagreeingReturnsWarnsSliceViolation {
	void m(int i, int j, long l) {
		final long min = Math.min(i, l);
		final int minInt = Math.min(i, j);
	}
}
// === end ===

// === case: primitive_local_overload_unprovable_warns ===
class InputPreferVarPrimitiveLocalOverloadUnprovableWarnsSliceViolation {
	int m() {
		final int least = Math.min(missing.count(), 1);
		return least;
	}
}
// === end ===

// === case: primitive_local_parenthesized_initializer ===
class InputPreferVarPrimitiveLocalParenthesizedInitializerSliceViolation {
	void m(String text) {
		final var n = (text.length());
		final long w = (text.length());
	}
}
// === end ===

// === case: primitive_local_same_file_method ===
class InputPreferVarPrimitiveLocalSameFileMethodSliceViolation {
	int count() {
		return 1;
	}

	void m() {
		final var n = count();
		final int s = small();
	}

	short small() {
		return 1;
	}
}
// === end ===

// === case: primitive_local_shadowing_local_in_anonymous_class_warns ===
class InputPreferVarPrimitiveLocalShadowingLocalInAnonymousClassWarnsSliceViolation {
	short n;

	void m() {
		final var n = 5;
		new Object() {
			void k() {
				final short s = n;
			}
		};
	}
}
// === end ===

// === case: primitive_local_shadowing_local_in_lambda_warns ===
class InputPreferVarPrimitiveLocalShadowingLocalInLambdaWarnsSliceViolation {
	short n;

	void m() {
		final var n = 5;
		run(() -> {
			final short s = n;
		});
	}
}
// === end ===

// === case: primitive_local_signed_char_literal ===
class InputPreferVarPrimitiveLocalSignedCharLiteralSliceViolation {
	void m() {
		final char plus = +'a';
		final var negated = -'a';
		final var plain = 'a';
	}
}
// === end ===

// === case: primitive_local_static_final_constant_converts ===
class InputPreferVarPrimitiveLocalStaticFinalConstantConvertsSliceViolation {
	static class Lim {
		static final short S = 3;
	}

	int m(short x) {
		final var limit = Lim.S;
		final byte b = limit;
		return switch (x) {
			case limit -> b;
			default -> 0;
		};
	}
}
// === end ===

// === case: primitive_local_static_imported_field_converts ===
// imports: static java.lang.Integer.MAX_VALUE
class InputPreferVarPrimitiveLocalStaticImportedFieldConvertsSliceViolation {
	int m() {
		final var max = MAX_VALUE;
		return max;
	}
}
// === end ===

// === case: primitive_local_static_imported_method_converts ===
// imports: static java.lang.Math.abs
// imports: static java.lang.Math.sqrt
class InputPreferVarPrimitiveLocalStaticImportedMethodConvertsSliceViolation {
	double m(int a, double d) {
		final var root = sqrt(d);
		final int absolute = abs(a);
		return root + absolute;
	}
}
// === end ===

// === case: primitive_local_switch_expression_converts ===
class InputPreferVarPrimitiveLocalSwitchExpressionConvertsSliceViolation {
	int m(int k, int a, int b) {
		final var v = switch (k) {
			case 1 -> a;
			default -> b;
		};
		final var yielded = switch (k) {
			case 1 -> a;
			default -> {
				yield b;
			}
		};
		final long wideSwitch = switch (k) {
			case 1 -> a;
			default -> b;
		};
		return v + yielded + (int) wideSwitch;
	}
}
// === end ===

// === case: primitive_local_unresolvable_receiver_is_silent ===
class InputPreferVarPrimitiveLocalUnresolvableReceiverIsSilentSliceViolation {
	int m(Texture texture) {
		final int width = texture.getWidth();
		return width;
	}
}
// === end ===