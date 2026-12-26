package com.etk2000.checkstyle.inputs.prefervar;

// === case: pattern_variable_after_a_labeled_negated_if_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableAfterALabeledNegatedIfConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		check: if (!(cause instanceof IOException error))
			return;
		final IOException shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(shown);
	}
}
// === end ===

// === case: pattern_variable_after_a_negated_if_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableAfterANegatedIfConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		if (!(cause instanceof IOException error))
			return;
		final IOException shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(shown);
	}
}
// === end ===

// === case: pattern_variable_after_a_negated_if_shadows_a_field_warns ===
// imports: java.io.IOException
class InputPreferVarPatternVariableAfterANegatedIfShadowsAFieldWarnsSliceViolation {
	Exception error;

	void m(Object cause) {
		if (!(cause instanceof IOException error))
			return;
		final Exception shown = error; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shown);
	}
}
// === end ===

// === case: pattern_variable_after_a_while_with_an_inner_labeled_break_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableAfterAWhileWithAnInnerLabeledBreakConvertsSliceViolation {
	Exception error;

	void m(Throwable cause) {
		while (!(cause instanceof IOException error)) {
			inner: {
				if (cause.getCause() == null)
					break inner;
				cause = cause.getCause();
			}
		}
		final IOException shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(shown);
	}
}
// === end ===

// === case: pattern_variable_in_a_case_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableInACaseConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		switch (cause) {
			case IOException error -> {
				final IOException shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(shown);
			}
			default -> System.out.println(cause);
		}
	}
}
// === end ===

// === case: pattern_variable_in_a_case_shadows_a_field_warns ===
// imports: java.io.IOException
class InputPreferVarPatternVariableInACaseShadowsAFieldWarnsSliceViolation {
	Exception error;

	void m(Object cause) {
		switch (cause) {
			case IOException error -> {
				final Exception shown = error; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				System.out.println(shown);
			}
			default -> System.out.println(cause);
		}
	}
}
// === end ===

// === case: pattern_variable_in_a_conditional_arm_shadows_a_field_warns ===
// imports: java.io.IOException
// imports: java.util.function.Supplier
class InputPreferVarPatternVariableInAConditionalArmShadowsAFieldWarnsSliceViolation {
	static String describe(Supplier<String> supplier) {
		return supplier.get();
	}

	Exception error;

	void m(Object cause) {
		final var text = cause instanceof IOException error ? describe(() -> {
			final Exception shown = error; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			return String.valueOf(shown);
		}) : "none";
		System.out.println(text);
	}
}
// === end ===

// === case: pattern_variable_in_a_negated_if_else_shadows_a_field_warns ===
// imports: java.io.IOException
class InputPreferVarPatternVariableInANegatedIfElseShadowsAFieldWarnsSliceViolation {
	Exception error;

	void m(Object cause) {
		if (!(cause instanceof IOException error))
			System.out.println(cause);
		else {
			final Exception shown = error; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(shown);
		}
	}
}
// === end ===

// === case: pattern_variable_in_an_if_then_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableInAnIfThenConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		if (cause instanceof IOException error) {
			final IOException shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(shown);
		}
	}
}
// === end ===

// === case: pattern_variable_in_an_or_right_operand_shadows_a_field_warns ===
// imports: java.io.IOException
// imports: java.util.function.BooleanSupplier
class InputPreferVarPatternVariableInAnOrRightOperandShadowsAFieldWarnsSliceViolation {
	static boolean check(BooleanSupplier supplier) {
		return supplier.getAsBoolean();
	}

	Exception error;

	void m(Object cause) {
		if (!(cause instanceof IOException error) || check(() -> {
			final Exception shown = error; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			return shown.getMessage() == null;
		}))
			return;
		System.out.println(cause);
	}
}
// === end ===

// === case: pattern_variable_of_another_name_leaves_the_field_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableOfAnotherNameLeavesTheFieldConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		if (cause instanceof IOException failure)
			System.out.println(failure);
		final Exception shown = error; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(shown);
	}
}
// === end ===

// === case: primitive_array_conditional_argument_agreeing_arms_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArrayConditionalArgumentAgreeingArmsWarnsSliceViolation {
	void m(boolean flag, int[] first, int[] second) {
		final int[] values = Objects.requireNonNull(flag ? first : second); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_argument_null_arm_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArrayConditionalArgumentNullArmWarnsSliceViolation {
	void m(boolean flag, int[] first) {
		final int[] values = Objects.requireNonNull(flag ? first : null); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_name_arms_converts ===
class InputPreferVarPrimitiveArrayConditionalNameArmsConvertsSliceViolation {
	void m(boolean flag, int[] other) {
		final int[] values = flag ? new int[0] : other; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_one_null_arm_warns ===
class InputPreferVarPrimitiveArrayConditionalOneNullArmWarnsSliceViolation {
	void m(boolean flag, int[] other) {
		final int[] values = flag ? null : other; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_new_converts ===
class InputPreferVarPrimitiveArrayNewConvertsSliceViolation {
	void m() {
		final int[] values = new int[3]; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int[][] grid = new int[3][3]; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(values.length + grid.length);
	}
}
// === end ===

// === case: primitive_array_proven_initializers_convert ===
class InputPreferVarPrimitiveArrayProvenInitializersConvertSliceViolation {
	void m(Object source, int[] typed, int[][] rows) {
		final int[] cast = (int[]) source; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int[] name = typed; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int[] element = rows[0]; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int[] call = typed.clone(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(cast.length + name.length + element.length + call.length);
	}
}
// === end ===

// === case: primitive_array_switch_argument_agreeing_arms_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArraySwitchArgumentAgreeingArmsWarnsSliceViolation {
	void m(int kind, int[] first, int[] second) {
		final int[] values = Objects.requireNonNull(switch (kind) { case 1 -> first; default -> second; }); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_with_non_literal_expression ===
class InputPreferVarLiteralMismatchPrimitiveWithNonLiteralExpressionSliceViolation {
	void m(int a, byte b, boolean flag) {
		final float fAdd = a + b; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int fCast = (byte) a; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long lMul = a * b; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long lShift = a << b; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long tern = flag ? 1L : 2L; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int piParen = (5); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final float pfCast = ((float) a); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: qualified_constructor_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondQualifiedConstructorNameSliceViolation {
	void m() {
		final var list = new java.util.ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: qualified_new_matching_simple_name ===
class InputPreferVarQualifiedNewMatchingSimpleNameSliceViolation {
	void m() {
		final Object o = new java.lang.Object(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final StringBuilder sb = new java.lang.StringBuilder(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(o);
		System.out.println(sb);
	}
}
// === end ===

// === case: qualified_new_whose_simple_name_collides_with_the_declared_type_warns ===
class InputPreferVarQualifiedNewWhoseSimpleNameCollidesWithTheDeclaredTypeWarnsSliceViolation {
	static class Api {
		static class Cache<K, V> {
		}
	}

	static class Impl {
		static class Cache<V> extends Api.Cache<String, V> {
		}
	}

	void m() {
		final Api.Cache<String, Integer> cache = new Impl.Cache<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(cache);
	}
}
// === end ===

// === case: qualified_object_type_arg ===
// imports: java.util.ArrayList
class InputPreferVarDiamondQualifiedObjectTypeArgSliceViolation {
	void m() {
		final var list = new ArrayList<java.lang.Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: qualified_type ===
// imports: java.util.List
class InputPreferVarQualifiedTypeSliceViolation {
	void m(List<String> x) {
		java.util.List<String> l = x; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: qualified_type_annotation_on_previous_line ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarQualifiedTypeAnnotationOnPreviousLineSliceViolation {
	void m(List<String> x) {
		@Nonnull
		final java.util.List<String> l = x; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: qualified_type_argument_nested_not_widening ===
// imports: java.util.Map
class InputPreferVarQualifiedTypeArgumentNestedNotWideningSliceViolation {
	void m(Map<String, java.util.List<String>> src) {
		final Map<String, java.util.List<String>> index = src; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(index);
	}
}
// === end ===

// === case: qualified_type_argument_not_widening ===
// imports: java.util.Map
class InputPreferVarQualifiedTypeArgumentNotWideningSliceViolation {
	static class Types {
		static class Number {
		}
	}

	void m(Map<String, Types.Number> src) {
		final Map<String, Types.Number> index = src; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(index);
	}
}
// === end ===

// === case: qualified_type_final ===
// imports: java.util.List
class InputPreferVarQualifiedTypeFinalSliceViolation {
	void m(List<String> x) {
		final java.util.List<String> l = x; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: qualified_types_are_reported_at_their_first_token_warns ===
class InputPreferVarQualifiedTypesAreReportedAtTheirFirstTokenWarnsSliceViolation {
	@interface Marker {
	}

	static class Outer {
		static final class Res<T> implements AutoCloseable {
			@Override
			public void close() {
			}
		}
	}

	<T> T acquire() {
		return null;
	}

	void m(Holder holder, String x, String y) throws Exception {
		try (@Marker java.lang.AutoCloseable wide = new Outer.Res<String>()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(wide);
		}
		try (@Marker java.lang.AutoCloseable typed = this.<java.lang.AutoCloseable>acquire()) { // violation (warning): Consider using an explicit type instead of type arguments on 'acquire'.
			System.out.println(typed);
		}
		for (final java.lang.String item : holder.items) // violation (warning) [javaRelease>=10]: For-each variable should use 'var' instead of an explicit type.
			System.out.println(item);
		final java.util.List<String> first = java.util.List.of(x), second = java.util.List.of(y); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final java.util.List<String> empty = java.util.Collections.<String>emptyList(); // violation (warning): Consider using an explicit type instead of type arguments on 'emptyList'.
		System.out.println(first + "" + second + empty);
	}
}
// === end ===

// === case: raw_anonymous_class_member_reads_its_erasure_warns ===
// imports: java.util.List
class InputPreferVarRawAnonymousClassMemberReadsItsErasureWarnsSliceViolation {
	static class Base<T> {
		List<String> names() {
			return null;
		}
	}

	Object parameterized() {
		return new Base<Integer>() {
			void m() {
				final List<String> names = names(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(names);
			}
		};
	}

	Object raw() {
		return new Base() {
			void m() {
				final List<String> names = names(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				System.out.println(names);
			}
		};
	}
}
// === end ===

// === case: raw_lambda_target_parameter_reads_its_erasure_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathRawErasureSam
// imports: java.util.List
class InputPreferVarRawLambdaTargetParameterReadsItsErasureWarnsSliceViolation {
	void parameterized() {
		final ClasspathRawErasureSam<String> sam = (names, value) -> {
			final List<String> copy = names; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final String text = value; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(text);
			return copy;
		};
		System.out.println(sam);
	}

	void raw() {
		final ClasspathRawErasureSam sam = (names, value) -> {
			final List<String> copy = names; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(value);
			return copy;
		};
		System.out.println(sam);
	}

	void wildcard() {
		final ClasspathRawErasureSam<?> sam = (names, value) -> {
			final List<String> copy = names; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(value);
			return copy;
		};
		System.out.println(sam);
	}
}
// === end ===

// === case: raw_supertype_member_reads_its_erasure_warns ===
// imports: java.util.List
class InputPreferVarRawSupertypeMemberReadsItsErasureWarnsSliceViolation {
	static class Base<T> {
		List<String> field;

		List<String> names() {
			return null;
		}
	}

	static class ParameterizedSub extends Base<Integer> {
		void m() {
			final List<String> names = names(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final List<String> copy = field; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(names);
			System.out.println(copy);
		}
	}

	static class RawSub extends Base {
		void m() {
			final List<String> names = names(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			final List<String> copy = field; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(names);
			System.out.println(copy);
		}
	}

	void read(ParameterizedSub parameterized, RawSub raw) {
		final List<String> fromParameterized = parameterized.names(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final List<String> fromRaw = raw.names(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(fromParameterized);
		System.out.println(fromRaw);
	}
}
// === end ===

// === case: reassigned_from_a_resolvable_to_an_unresolvable_name_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedFromAResolvableToAnUnresolvableNameConvertsSliceViolation {
	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = new Absent();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_from_a_resolvable_to_an_unresolvable_name_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedFromAResolvableToAnUnresolvableNameOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new Absent();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_name_shadowed_by_a_nested_class_converts ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarReassignedNameShadowedByANestedClassConvertsSliceViolation {
	void m() {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Runnable task = new Runnable() {
			private List<String> items;

			@Override
			public void run() {
				items = new LinkedList<>();
			}
		};
		System.out.println(items);
		System.out.println(task);
	}
}
// === end ===

// === case: reassigned_name_shadowed_by_a_nested_class_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarReassignedNameShadowedByANestedClassOverAWiderDeclarationWarnsSliceViolation {
	void m() {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Runnable task = new Runnable() {
			private List<String> items;

			@Override
			public void run() {
				items = new LinkedList<>();
			}
		};
		System.out.println(items);
		System.out.println(task);
	}
}
// === end ===

// === case: reassigned_to_a_different_type_converts ===
class InputPreferVarReassignedToADifferentTypeConvertsSliceViolation {
	void m(boolean flag) {
		Object value = new Object(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			value = "x";
		System.out.println(value);
	}
}
// === end ===

// === case: reassigned_to_a_different_type_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarReassignedToADifferentTypeOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new LinkedList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_a_non_constructed_value_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToANonConstructedValueConvertsSliceViolation {
	void m(boolean flag, ArrayList<String> other) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = other;
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_a_non_constructed_value_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedToANonConstructedValueOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag, List<String> other) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = other;
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_null_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToNullConvertsSliceViolation {
	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = null;
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_null_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedToNullOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = null;
		System.out.println(items);
	}
}
// === end ===

// === case: record_component_copy_typed_by_a_nested_string ===
record InputPreferVarRecordComponentCopyTypedByANestedStringSliceViolation(String text) {
	static class String {
	}

	Object copy() {
		final String copy = text; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.

		return copy;
	}
}
// === end ===

// === case: simple_declared_type_qualified_new ===
class InputPreferVarSimpleDeclaredTypeQualifiedNewSliceViolation {
	static class Box<T> {
	}

	void m() {
		final Box<String> boxed = new InputPreferVarSimpleDeclaredTypeQualifiedNewSliceViolation.Box<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(boxed);
	}
}
// === end ===

// === case: simple_int ===
class InputPreferVarSimpleIntSliceViolation {
	void m() {
		int x = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: simple_string ===
class InputPreferVarSimpleStringSliceViolation {
	void m() {
		String s = "hi"; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: single_object_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.LinkedHashSet
class InputPreferVarDiamondSingleObjectTypeArgSliceViolation {
	void m() {
		final var list = new ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var set = new LinkedHashSet<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var parenWrapped = (new ArrayList<Object>()); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: static_star_import_call_refused ===
// imports: static java.util.Collections.*
// imports: java.util.List
class InputPreferVarStaticStarImportCallRefusedSliceViolation {
	void m() {
		final List<String> names = emptyList();
		System.out.println(names);
	}
}
// === end ===

// === case: super_field_initializer ===
class InputPreferVarSuperFieldInitializerBase {
	int count;
}

class InputPreferVarSuperFieldInitializerSliceViolation extends InputPreferVarSuperFieldInitializerBase {
	void m() {
		final int value = super.count; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(value);
	}
}
// === end ===

// === case: supplementary_char_before_type ===
// imports: java.util.Map
class InputPreferVarSupplementaryCharBeforeTypeSliceViolation {
	void m(Map<String, String> map) {
		/* 𝛼 */ for (Map.Entry<String, String> entry : map.entrySet()) // violation [javaRelease>=10]: For-each variable must use 'var' instead of an explicit type.
			System.out.println(entry);
	}
}
// === end ===

// === case: supplementary_char_in_type_name ===
class InputPreferVarSupplementaryCharInTypeNameSliceViolation {
	static class Fo𝛼o {
	}

	private Fo𝛼o build() {
		return new Fo𝛼o();
	}

	void m() {
		final Fo𝛼o value = build(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Fo𝛼o 𝛼value = build(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: two_tab_indent ===
class InputPreferVarTwoTabIndentSliceViolation {
	static class Inner {
		void m() {
			int x = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		}
	}
}
// === end ===

// === case: type_on_own_line ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineSliceViolation {
	void m(List<String> x) {
		List<String> // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				l = x;
	}
}
// === end ===

// === case: type_on_own_line_with_trailing_comment ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineWithTrailingCommentSliceViolation {
	void m(List<String> x) {
		List<String> // note // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				l = x;
		System.out.println(l);
	}
}
// === end ===

// === case: type_variable_bounded_by_a_final_class_warns ===
class InputPreferVarTypeVariableBoundedByAFinalClassWarnsSliceViolation {
	record Label(String text) {}

	<T extends Label> void m(T label) {
		final Label copy = label; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(copy.text());
	}
}
// === end ===

// === case: unproven_field_access_initializer_warns ===
// imports: java.util.List
class InputPreferVarUnprovenFieldAccessInitializerWarnsSliceViolation {
	void m(Registry registry) {
		final List<String> names = registry.names; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: unproven_identifier_initializer_warns ===
// imports: java.util.List
class InputPreferVarUnprovenIdentifierInitializerWarnsSliceViolation {
	void m() {
		final var raw = Registry.load();
		final List<String> names = raw; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: unproven_this_initializer_warns ===
class InputPreferVarUnprovenThisInitializerWarnsSliceViolation {
	void m() {
		final InputPreferVarUnprovenThisInitializerWarnsSliceViolation self = this; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(self);
	}
}
// === end ===