package com.etk2000.checkstyle.inputs.prefervar;

// === case: primitive_local_annotated_and_non_final_converts ===
class InputPreferVarPrimitiveLocalAnnotatedAndNonFinalConvertsSliceViolation {
	int m(String text) {
		@SuppressWarnings("unused")
		final int n = text.length(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		int m = text.length(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		m += n;
		return m;
	}
}
// === end ===

// === case: primitive_local_arithmetic_converts ===
class InputPreferVarPrimitiveLocalArithmeticConvertsSliceViolation {
	void m(int a, int b, short small, long l, float f) {
		final int sum = a + b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int promoted = a + small; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int negated = -small; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long shifted = l << a; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int bits = a & b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double half = a / 2.0; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int difference = a - b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int product = a * b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int ratio = a / b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int remainder = a % b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int signedShift = a >> 1; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int unsignedShift = a >>> 1; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int either = a | b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int exclusive = a ^ b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int inverted = ~a; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int unaryPlus = +small; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int byLong = a << l; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long mixed = l + a; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final float scaled = f * a; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long wideSum = a + b; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final double quotient = a / 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_conditional_converts ===
class InputPreferVarPrimitiveLocalConditionalConvertsSliceViolation {
	void m(boolean flag, int a, int b, short small) {
		final int max = flag ? a : b; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int one = flag ? 1 : 2; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long wide = flag ? a : b; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int mixed = flag ? a : small; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_field_access_converts ===
// imports: java.awt.Point
class InputPreferVarPrimitiveLocalFieldAccessConvertsSliceViolation {
	void m(int[] values, Point point) {
		final int length = values.length; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int max = Integer.MAX_VALUE; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int px = point.x; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long wideLength = values.length; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_generic_method_warns ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferVarPrimitiveLocalGenericMethodWarnsSliceViolation {
	int m(List<Integer> ints) {
		final int max = Collections.max(ints); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return max;
	}
}
// === end ===

// === case: primitive_local_generic_method_with_primitive_return ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferVarPrimitiveLocalGenericMethodWithPrimitiveReturnSliceViolation {
	int m(List<String> words) {
		final int index = Collections.binarySearch(words, "b"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		return index;
	}
}
// === end ===

// === case: primitive_local_method_exact_each_primitive_converts ===
// imports: java.nio.ByteBuffer
class InputPreferVarPrimitiveLocalMethodExactEachPrimitiveConvertsSliceViolation {
	void m(String text, ByteBuffer buffer, short small, int bits, double d) {
		final byte b = buffer.get(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final char c = text.charAt(0); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final short s = Short.reverseBytes(small); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long t = System.nanoTime(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final float f = Float.intBitsToFloat(bits); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double r = Math.sqrt(d); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final boolean e = text.isEmpty(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_method_int_into_int_converts ===
class InputPreferVarPrimitiveLocalMethodIntIntoIntConvertsSliceViolation {
	int m(String text) {
		final int n = text.length(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		return n;
	}
}
// === end ===

// === case: primitive_local_method_narrow_short_into_int_warns ===
class InputPreferVarPrimitiveLocalMethodNarrowShortIntoIntWarnsSliceViolation {
	int m(short small) {
		final int i = Short.reverseBytes(small); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return i;
	}
}
// === end ===

// === case: primitive_local_method_unboxing_warns ===
// imports: java.util.List
class InputPreferVarPrimitiveLocalMethodUnboxingWarnsSliceViolation {
	void m(String text, List<Integer> ints) {
		final int v = Integer.valueOf(text); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int f = ints.get(1); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final boolean b = Boolean.valueOf(text); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_method_widening_warns ===
// imports: java.nio.ByteBuffer
class InputPreferVarPrimitiveLocalMethodWideningWarnsSliceViolation {
	void m(String text, ByteBuffer buffer, int bits) {
		final long l = text.length(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int ci = text.charAt(0); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final double w = Float.intBitsToFloat(bits); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long bl = buffer.get(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_module_class_receiver_converts ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPrimitiveReturns
class InputPreferVarPrimitiveLocalModuleClassReceiverConvertsSliceViolation {
	void m(ClasspathPrimitiveReturns turn) {
		final int damage = turn.modifier(1); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int narrow = turn.small(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int unboxed = turn.boxed(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_module_class_receiver_same_package_converts ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalModuleClassReceiverSamePackageConvertsSliceViolation {
	int m(ClasspathPrimitiveReturns turn) {
		final int damage = turn.modifier(1); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int narrow = turn.small(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return damage + narrow;
	}
}
// === end ===

// === case: primitive_local_name_and_index_converts ===
class InputPreferVarPrimitiveLocalNameAndIndexConvertsSliceViolation {
	void m(int a, int[] values, Integer boxed) {
		final int copy = a; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int first = values[0]; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long wideFirst = values[0]; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long wide = a; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int unboxed = boxed; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_negated_narrow_constant_warns ===
class InputPreferVarPrimitiveLocalNegatedNarrowConstantWarnsSliceViolation {
	static final short SMALL = 3;

	short m() {
		final short negated = -SMALL; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return negated;
	}
}
// === end ===

// === case: primitive_local_non_public_overload_other_package_converts ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathNonPublicPrimitiveOverloads
class InputPreferVarPrimitiveLocalNonPublicOverloadOtherPackageConvertsSliceViolation {
	void m(ClasspathNonPublicPrimitiveOverloads meter) {
		final long read = meter.read("ms"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long scaled = meter.scaled("ms"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long parsed = ClasspathNonPublicPrimitiveOverloads.parse("ms"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_non_public_overload_same_package_warns ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalNonPublicOverloadSamePackageWarnsSliceViolation {
	void m(ClasspathNonPublicPrimitiveOverloads meter) {
		final long read = meter.read("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long scaled = meter.scaled("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long parsed = ClasspathNonPublicPrimitiveOverloads.parse("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_non_public_overload_subclass_other_package ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathNonPublicPrimitiveOverloads
class InputPreferVarPrimitiveLocalNonPublicOverloadSubclassOtherPackageSliceViolation extends ClasspathNonPublicPrimitiveOverloads {
	void m() {
		final long read = this.read("ms"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long superRead = super.read("ms"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long scaled = this.scaled("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long bare = read("ms");
	}
}
// === end ===

// === case: primitive_local_non_public_overload_subclass_same_package_warns ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferVarPrimitiveLocalNonPublicOverloadSubclassSamePackageWarnsSliceViolation extends ClasspathNonPublicPrimitiveOverloads {
	void m() {
		final long read = this.read("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long superRead = super.read("ms"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long bare = read("ms");
	}
}
// === end ===

// === case: primitive_local_overload_disagreeing_returns_warns ===
class InputPreferVarPrimitiveLocalOverloadDisagreeingReturnsWarnsSliceViolation {
	void m(int i, int j, long l) {
		final long min = Math.min(i, l); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int minInt = Math.min(i, j); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_overload_unprovable_warns ===
class InputPreferVarPrimitiveLocalOverloadUnprovableWarnsSliceViolation {
	int m() {
		final int least = Math.min(missing.count(), 1); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return least;
	}
}
// === end ===

// === case: primitive_local_parenthesized_initializer ===
class InputPreferVarPrimitiveLocalParenthesizedInitializerSliceViolation {
	void m(String text) {
		final int n = (text.length()); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long w = (text.length()); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_same_file_method ===
class InputPreferVarPrimitiveLocalSameFileMethodSliceViolation {
	int count() {
		return 1;
	}

	void m() {
		final int n = count(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int s = small(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final int n = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		new Object() {
			void k() {
				final short s = n; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			}
		};
	}
}
// === end ===

// === case: primitive_local_shadowing_local_in_lambda_warns ===
class InputPreferVarPrimitiveLocalShadowingLocalInLambdaWarnsSliceViolation {
	short n;

	void m() {
		final int n = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		run(() -> {
			final short s = n; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		});
	}
}
// === end ===

// === case: primitive_local_signed_char_literal ===
class InputPreferVarPrimitiveLocalSignedCharLiteralSliceViolation {
	void m() {
		final char plus = +'a';
		final int negated = -'a'; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final char plain = 'a'; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: primitive_local_static_final_constant_converts ===
class InputPreferVarPrimitiveLocalStaticFinalConstantConvertsSliceViolation {
	static class Lim {
		static final short S = 3;
	}

	int m(short x) {
		final short limit = Lim.S; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final byte b = limit; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final int max = MAX_VALUE; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		return max;
	}
}
// === end ===

// === case: primitive_local_static_imported_method_converts ===
// imports: static java.lang.Math.abs
// imports: static java.lang.Math.sqrt
class InputPreferVarPrimitiveLocalStaticImportedMethodConvertsSliceViolation {
	double m(int a, double d) {
		final double root = sqrt(d); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int absolute = abs(a); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		return root + absolute;
	}
}
// === end ===

// === case: primitive_local_switch_expression_converts ===
class InputPreferVarPrimitiveLocalSwitchExpressionConvertsSliceViolation {
	int m(int k, int a, int b) {
		final int v = switch (k) { // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			case 1 -> a;
			default -> b;
		};
		final int yielded = switch (k) { // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			case 1 -> a;
			default -> {
				yield b;
			}
		};
		final long wideSwitch = switch (k) { // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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