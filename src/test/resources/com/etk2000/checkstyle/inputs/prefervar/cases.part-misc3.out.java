package com.etk2000.checkstyle.inputs.prefervar;

// === case: pattern_variable_after_a_labeled_negated_if_converts ===
// imports: java.io.IOException
class InputPreferVarPatternVariableAfterALabeledNegatedIfConvertsSliceViolation {
	Exception error;

	void m(Object cause) {
		check: if (!(cause instanceof IOException error))
			return;
		final var shown = error;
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
		final var shown = error;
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
		final Exception shown = error;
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
		final var shown = error;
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
				final var shown = error;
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
				final Exception shown = error;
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
			final Exception shown = error;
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
			final Exception shown = error;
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
			final var shown = error;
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
			final Exception shown = error;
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
		final var shown = error;
		System.out.println(shown);
	}
}
// === end ===

// === case: primitive_array_conditional_argument_agreeing_arms_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArrayConditionalArgumentAgreeingArmsWarnsSliceViolation {
	void m(boolean flag, int[] first, int[] second) {
		final int[] values = Objects.requireNonNull(flag ? first : second);
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_argument_null_arm_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArrayConditionalArgumentNullArmWarnsSliceViolation {
	void m(boolean flag, int[] first) {
		final int[] values = Objects.requireNonNull(flag ? first : null);
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_name_arms_converts ===
class InputPreferVarPrimitiveArrayConditionalNameArmsConvertsSliceViolation {
	void m(boolean flag, int[] other) {
		final var values = flag ? new int[0] : other;
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_conditional_one_null_arm_warns ===
class InputPreferVarPrimitiveArrayConditionalOneNullArmWarnsSliceViolation {
	void m(boolean flag, int[] other) {
		final int[] values = flag ? null : other;
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_array_new_converts ===
class InputPreferVarPrimitiveArrayNewConvertsSliceViolation {
	void m() {
		final var values = new int[3];
		final var grid = new int[3][3];
		System.out.println(values.length + grid.length);
	}
}
// === end ===

// === case: primitive_array_proven_initializers_convert ===
class InputPreferVarPrimitiveArrayProvenInitializersConvertSliceViolation {
	void m(Object source, int[] typed, int[][] rows) {
		final var cast = (int[]) source;
		final var name = typed;
		final var element = rows[0];
		final var call = typed.clone();
		System.out.println(cast.length + name.length + element.length + call.length);
	}
}
// === end ===

// === case: primitive_array_switch_argument_agreeing_arms_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArraySwitchArgumentAgreeingArmsWarnsSliceViolation {
	void m(int kind, int[] first, int[] second) {
		final int[] values = Objects.requireNonNull(switch (kind) { case 1 -> first; default -> second; });
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_with_non_literal_expression ===
class InputPreferVarLiteralMismatchPrimitiveWithNonLiteralExpressionSliceViolation {
	void m(int a, byte b, boolean flag) {
		final float fAdd = a + b;
		final int fCast = (byte) a;
		final long lMul = a * b;
		final long lShift = a << b;
		final long tern = flag ? 1L : 2L;
		final var piParen = (5);
		final var pfCast = ((float) a);
	}
}
// === end ===

// === case: qualified_constructor_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondQualifiedConstructorNameSliceViolation {
	void m() {
		final var list = new java.util.ArrayList<>();
	}
}
// === end ===

// === case: qualified_new_matching_simple_name ===
class InputPreferVarQualifiedNewMatchingSimpleNameSliceViolation {
	void m() {
		final var o = new java.lang.Object();
		final var sb = new java.lang.StringBuilder();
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
		final Api.Cache<String, Integer> cache = new Impl.Cache<>();
		System.out.println(cache);
	}
}
// === end ===

// === case: qualified_object_type_arg ===
// imports: java.util.ArrayList
class InputPreferVarDiamondQualifiedObjectTypeArgSliceViolation {
	void m() {
		final var list = new ArrayList<>();
	}
}
// === end ===

// === case: qualified_type ===
// imports: java.util.List
class InputPreferVarQualifiedTypeSliceViolation {
	void m(List<String> x) {
		var l = x;
	}
}
// === end ===

// === case: qualified_type_annotation_on_previous_line ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarQualifiedTypeAnnotationOnPreviousLineSliceViolation {
	void m(List<String> x) {
		@Nonnull
		final var l = x;
	}
}
// === end ===

// === case: qualified_type_argument_nested_not_widening ===
// imports: java.util.Map
class InputPreferVarQualifiedTypeArgumentNestedNotWideningSliceViolation {
	void m(Map<String, java.util.List<String>> src) {
		final var index = src;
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
		final var index = src;
		System.out.println(index);
	}
}
// === end ===

// === case: qualified_type_final ===
// imports: java.util.List
class InputPreferVarQualifiedTypeFinalSliceViolation {
	void m(List<String> x) {
		final var l = x;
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
		try (@Marker java.lang.AutoCloseable wide = new Outer.Res<String>()) {
			System.out.println(wide);
		}
		try (@Marker java.lang.AutoCloseable typed = this.<java.lang.AutoCloseable>acquire()) {
			System.out.println(typed);
		}
		for (final java.lang.String item : holder.items)
			System.out.println(item);
		final java.util.List<String> first = java.util.List.of(x), second = java.util.List.of(y);
		final java.util.List<String> empty = java.util.Collections.<String>emptyList();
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
				final var names = names();
				System.out.println(names);
			}
		};
	}

	Object raw() {
		return new Base() {
			void m() {
				final List<String> names = names();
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
			final var copy = names;
			final var text = value;
			System.out.println(text);
			return copy;
		};
		System.out.println(sam);
	}

	void raw() {
		final ClasspathRawErasureSam sam = (names, value) -> {
			final List<String> copy = names;
			System.out.println(value);
			return copy;
		};
		System.out.println(sam);
	}

	void wildcard() {
		final ClasspathRawErasureSam<?> sam = (names, value) -> {
			final var copy = names;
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
			final var names = names();
			final var copy = field;
			System.out.println(names);
			System.out.println(copy);
		}
	}

	static class RawSub extends Base {
		void m() {
			final List<String> names = names();
			final List<String> copy = field;
			System.out.println(names);
			System.out.println(copy);
		}
	}

	void read(ParameterizedSub parameterized, RawSub raw) {
		final var fromParameterized = parameterized.names();
		final List<String> fromRaw = raw.names();
		System.out.println(fromParameterized);
		System.out.println(fromRaw);
	}
}
// === end ===

// === case: reassigned_from_a_resolvable_to_an_unresolvable_name_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedFromAResolvableToAnUnresolvableNameConvertsSliceViolation {
	void m(boolean flag) {
		var items = new ArrayList<String>();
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
		List<String> items = new ArrayList<>();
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
		var items = new ArrayList<String>();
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
		List<String> items = new ArrayList<>();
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
		var value = new Object();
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
		List<String> items = new ArrayList<>();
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
		var items = new ArrayList<String>();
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
		List<String> items = new ArrayList<>();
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
		var items = new ArrayList<String>();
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
		List<String> items = new ArrayList<>();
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
		final var copy = text;

		return copy;
	}
}
// === end ===

// === case: simple_declared_type_qualified_new ===
class InputPreferVarSimpleDeclaredTypeQualifiedNewSliceViolation {
	static class Box<T> {
	}

	void m() {
		final var boxed = new InputPreferVarSimpleDeclaredTypeQualifiedNewSliceViolation.Box<String>();
		System.out.println(boxed);
	}
}
// === end ===

// === case: simple_int ===
class InputPreferVarSimpleIntSliceViolation {
	void m() {
		var x = 5;
	}
}
// === end ===

// === case: simple_string ===
class InputPreferVarSimpleStringSliceViolation {
	void m() {
		var s = "hi";
	}
}
// === end ===

// === case: single_object_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.LinkedHashSet
class InputPreferVarDiamondSingleObjectTypeArgSliceViolation {
	void m() {
		final var list = new ArrayList<>();
		final var set = new LinkedHashSet<>();
		final var parenWrapped = (new ArrayList<>());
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
		final int value = super.count;
		System.out.println(value);
	}
}
// === end ===

// === case: supplementary_char_before_type ===
// imports: java.util.Map
class InputPreferVarSupplementaryCharBeforeTypeSliceViolation {
	void m(Map<String, String> map) {
		/* 𝛼 */ for (var entry : map.entrySet())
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
		final var value = build();
		final var 𝛼value = build();
	}
}
// === end ===

// === case: two_tab_indent ===
class InputPreferVarTwoTabIndentSliceViolation {
	static class Inner {
		void m() {
			var x = 5;
		}
	}
}
// === end ===

// === case: type_on_own_line ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineSliceViolation {
	void m(List<String> x) {
		var
				l = x;
	}
}
// === end ===

// === case: type_on_own_line_with_trailing_comment ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineWithTrailingCommentSliceViolation {
	void m(List<String> x) {
		var // note
				l = x;
		System.out.println(l);
	}
}
// === end ===

// === case: type_variable_bounded_by_a_final_class_warns ===
class InputPreferVarTypeVariableBoundedByAFinalClassWarnsSliceViolation {
	record Label(String text) {}

	<T extends Label> void m(T label) {
		final Label copy = label;
		System.out.println(copy.text());
	}
}
// === end ===

// === case: unproven_field_access_initializer_warns ===
// imports: java.util.List
class InputPreferVarUnprovenFieldAccessInitializerWarnsSliceViolation {
	void m(Registry registry) {
		final List<String> names = registry.names;
		System.out.println(names);
	}
}
// === end ===

// === case: unproven_identifier_initializer_warns ===
// imports: java.util.List
class InputPreferVarUnprovenIdentifierInitializerWarnsSliceViolation {
	void m() {
		final var raw = Registry.load();
		final List<String> names = raw;
		System.out.println(names);
	}
}
// === end ===

// === case: unproven_this_initializer_warns ===
class InputPreferVarUnprovenThisInitializerWarnsSliceViolation {
	void m() {
		final InputPreferVarUnprovenThisInitializerWarnsSliceViolation self = this;
		System.out.println(self);
	}
}
// === end ===