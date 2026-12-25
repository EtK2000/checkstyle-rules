package com.etk2000.checkstyle.inputs.prefervar;

// === case: all_object_arguments_drop_across_a_block_comment ===
// imports: java.util.ArrayList
class InputPreferVarAllObjectDropAcrossBlockCommentSliceViolation {
	void m() {
		final var items = new ArrayList<> /* keep
				*/ ();
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_drop_across_a_comment_inside_the_parens ===
// imports: java.util.ArrayList
class InputPreferVarCommentInsideParensSliceViolation {
	void m() {
		final var items = new ArrayList<>( /* keep */ );
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_drop_across_a_line_break ===
// imports: java.util.ArrayList
class InputPreferVarAllObjectDropAcrossLineBreakSliceViolation {
	void m() {
		final var items = new ArrayList<>
				();
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_drop_across_a_line_comment ===
// imports: java.util.ArrayList
class InputPreferVarAllObjectDropAcrossLineCommentSliceViolation {
	void m() {
		final var items = new ArrayList<> // keep
				();
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_drop_across_a_paren_line_break ===
// imports: java.util.ArrayList
class InputPreferVarParenLineBreakSliceViolation {
	void m() {
		final var items = new ArrayList<>
				(
				);
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_drop_with_an_argument_on_the_next_line ===
// imports: java.util.ArrayList
class InputPreferVarAllObjectArgumentOnNextLineSliceViolation {
	void m() {
		final var items = new ArrayList<>
				(4);
		System.out.println(items);
	}
}
// === end ===

// === case: all_object_arguments_survive_a_pinning_argument_on_the_next_line ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarAllObjectPinningArgumentOnNextLineSliceViolation {
	void m(List<String> names) {
		final var items = new ArrayList<Object>
				(names);
		System.out.println(items);
	}
}
// === end ===

// === case: annotated_local_variable ===
// imports: javax.annotation.Nonnull
class InputPreferVarAnnotatedLocalVariableViolation {
	void m() {
		@Nonnull
		final var s = "hello";
	}
}
// === end ===

// === case: annotation_multiple ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarAnnotationMultipleSliceViolation {
	void m(List<String> l) {
		for (@Deprecated @Nonnull var i : l)
			System.out.println(i);
	}
}
// === end ===

// === case: annotation_plus_final ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarAnnotationPlusFinalSliceViolation {
	void m(List<String> l) {
		for (@Nonnull final var i : l)
			System.out.println(i);
	}
}
// === end ===

// === case: annotation_unbalanced_paren_string ===
class InputPreferVarAnnotationUnbalancedParenStringSliceViolation {
	void m() {
		@SuppressWarnings("(") var s = "";
	}
}
// === end ===

// === case: annotation_with_args ===
class InputPreferVarAnnotationWithArgsSliceViolation {
	void m() {
		@SuppressWarnings("x") var s = "";
	}
}
// === end ===

// === case: anonymous_class_with_object_type_arg ===
// imports: java.util.Comparator
class InputPreferVarDiamondAnonymousClassWithObjectTypeArgSliceViolation {
	void m() {
		final var cmp = new Comparator<>() {
			@Override
			public int compare(Object a, Object b) {
				return 0;
			}
		};
	}
}
// === end ===

// === case: array_type ===
class InputPreferVarArrayTypeSliceViolation {
	void m() {
		var a = new String[5];
	}
}
// === end ===

// === case: boolean_bitwise_operator ===
class InputPreferVarBooleanBitwiseOperatorSliceViolation {
	void m(boolean flag, int x, int y) {
		final var b = flag & x < y;
	}
}
// === end ===

// === case: boolean_bitwise_operator_boxed_operand ===
class InputPreferVarBooleanBitwiseOperatorBoxedOperandSliceViolation {
	void m(boolean flag, Boolean boxed) {
		final var b = flag & boxed;
	}
}
// === end ===

// === case: boolean_bitwise_operator_boxed_operands ===
class InputPreferVarBooleanBitwiseOperatorBoxedOperandsSliceViolation {
	void m(Boolean boxed, Boolean other) {
		final var b = boxed | other;
	}
}
// === end ===

// === case: boolean_bitwise_operator_unproven_operand_warns ===
// imports: java.util.Objects
class InputPreferVarBooleanBitwiseOperatorUnprovenOperandWarnsSliceViolation {
	void m(boolean flag, Boolean boxed) {
		final boolean b = (flag) & Objects.requireNonNull(boxed);
	}
}
// === end ===

// === case: boolean_bitwise_xor_operator ===
class InputPreferVarBooleanBitwiseXorOperatorSliceViolation {
	void m(boolean flag, Boolean boxed) {
		final var b = flag ^ boxed;
	}
}
// === end ===

// === case: boolean_from_boolean_call ===
// imports: java.util.List
class InputPreferVarBooleanFromBooleanCallSliceViolation {
	void m(List<String> list) {
		final var b = list.isEmpty();
	}
}
// === end ===

// === case: boolean_from_boolean_parameter ===
class InputPreferVarBooleanFromBooleanParameterSliceViolation {
	void m(boolean flag) {
		final var b = flag;
	}
}
// === end ===

// === case: boolean_from_boxed_parameter_warns ===
class InputPreferVarBooleanFromBoxedParameterWarnsSliceViolation {
	void m(Boolean boxed) {
		final boolean b = boxed;
	}
}
// === end ===

// === case: boolean_from_comparison_switch ===
class InputPreferVarBooleanFromComparisonSwitchSliceViolation {
	void m(int k, int x, int y) {
		final var b = switch (k) {
			case 1 -> x < y;
			default -> x > y;
		};
	}
}
// === end ===

// === case: boolean_from_mixed_switch_warns ===
class InputPreferVarBooleanFromMixedSwitchWarnsSliceViolation {
	void m(int k, boolean flag, Boolean boxed) {
		final boolean b = switch (k) {
			case 1 -> flag;
			default -> boxed;
		};
	}
}
// === end ===

// === case: boolean_from_mixed_ternary ===
class InputPreferVarBooleanFromMixedTernarySliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		final var b = pick ? flag : boxed;
	}
}
// === end ===

// === case: boolean_from_parenthesized_arm_ternary_warns ===
class InputPreferVarBooleanFromParenthesizedArmTernaryWarnsSliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		final boolean b = pick ? (flag) : boxed;
	}
}
// === end ===

// === case: boolean_from_parenthesized_condition_ternary_warns ===
class InputPreferVarBooleanFromParenthesizedConditionTernaryWarnsSliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		final boolean b = (pick) ? flag : boxed;
	}
}
// === end ===

// === case: boolean_logical_operators ===
class InputPreferVarBooleanLogicalOperatorsSliceViolation {
	void m(boolean flag, Object o, int x, int y) {
		final var b = !flag && (o instanceof String || x < y);
	}
}
// === end ===

// === case: boxed_type_from_boxed_constructor ===
class InputPreferVarBoxedTypeFromBoxedConstructorSliceViolation {
	void m() {
		final var i = new Integer(5);
		System.out.println(i);
	}
}
// === end ===

// === case: boxed_type_from_boxed_initializer ===
class InputPreferVarBoxedTypeFromBoxedInitializerSliceViolation {
	void m() {
		final var b = Byte.valueOf((byte) 5);
		System.out.println(b);
	}
}
// === end ===

// === case: boxed_type_from_qualified_boxed_initializer ===
class InputPreferVarBoxedTypeFromQualifiedBoxedInitializerSliceViolation {
	void m() {
		final var boxed = java.lang.Integer.valueOf(5);
		System.out.println(boxed);
	}
}
// === end ===

// === case: call_on_a_field_of_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnAFieldOfAnImportedUnloadableClassIsNotResolvableSliceViolation {
	Registry registry;

	void m() {
		final String name = registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_a_local_of_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
class InputPreferVarCallOnALocalOfAnImportedUnloadableClassIsNotResolvableSliceViolation {
	void m() {
		final var registry = new Registry();
		final String name = registry.lookup("k");
		System.out.println(name);
	}
}
// === end ===

// === case: call_on_a_parameter_of_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnAParameterOfAnImportedUnloadableClassIsNotResolvableSliceViolation {
	void m(Registry registry) {
		final String name = registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_a_qualified_unloadable_class_parameter_is_not_resolvable ===
// imports: java.util.Objects
class InputPreferVarCallOnAQualifiedUnloadableClassParameterIsNotResolvableSliceViolation {
	void m(com.example.Registry registry) {
		final String name = registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_a_static_imported_enum_constant ===
// package: com.etk2000.checkstyle.inputs.prefervar
// imports: static com.etk2000.checkstyle.inputs.prefervar.InputPreferVarCallOnAStaticImportedEnumConstantSliceViolation.Palette.light
class InputPreferVarCallOnAStaticImportedEnumConstantSliceViolation {
	enum Palette {
		light
	}

	void m() {
		final var label = light.name();
		System.out.println(label);
	}
}
// === end ===

// === case: call_on_a_type_variable_bounded_by_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnATypeVariableBoundedByAnImportedUnloadableClassIsNotResolvableSliceViolation {
	<R extends Registry> void m(R registry) {
		final String name = registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_a_var_of_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnAVarOfAnImportedUnloadableClassIsNotResolvableSliceViolation {
	void m() {
		final var registry = new Registry();
		final String name = registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_a_variable_named_like_an_enclosing_type_converts ===
class InputPreferVarCallOnAVariableNamedLikeAnEnclosingTypeConvertsSliceViolation {
	static class Box {
		static <T> T trim() {
			return null;
		}

		void m(String Box) {
			final var text = Box.trim();
			System.out.println(text);
		}
	}
}
// === end ===

// === case: call_on_an_element_of_an_imported_unloadable_class_array_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnAnElementOfAnImportedUnloadableClassArrayIsNotResolvableSliceViolation {
	void m(Registry[] registries) {
		final String name = registries[0].lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: call_on_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.util.Objects
class InputPreferVarCallOnAnImportedUnloadableClassIsNotResolvableSliceViolation {
	void m() {
		final String name = Registry.lookup("k");
		final var text = Objects.toString(1);
		System.out.println(name + text);
	}
}
// === end ===

// === case: cast_intersection_through_a_var_warns ===
// imports: java.io.Serializable
class InputPreferVarCastIntersectionThroughAVarWarnsSliceViolation {
	void m(Runnable other) {
		final var task = (Runnable & Serializable) () -> System.out.println("run");
		Runnable current = task;
		current = other;
		System.out.println(current);
	}
}
// === end ===

// === case: cast_intersection_warns ===
// imports: java.io.Serializable
// imports: java.util.Comparator
class InputPreferVarCastIntersectionWarnsSliceViolation {
	void m(Comparator<String> other) {
		Comparator<String> byLength = (Comparator<String> & Serializable) (first, second) -> Integer.compare(first.length(), second.length());
		byLength = other;
		System.out.println(byLength);
	}
}
// === end ===

// === case: cast_to_matching_type ===
class InputPreferVarLiteralMismatchCastToMatchingTypeSliceViolation {
	void m(Object obj, int x) {
		final var cf = (float) x;
		final var cl = (long) x;
		final var cs = (String) obj;
	}
}
// === end ===

// === case: classpath_call_return_type_does_not_narrow ===
// imports: java.util.Map
class InputPreferVarClasspathCallReturnTypeDoesNotNarrowSliceViolation {
	void m(Map<String, String> values) {
		var first = values.get("k");
		first = "x";
		System.out.println(first);
	}
}
// === end ===

// === case: code_line_with_comment_ending_in_open_paren ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarCodeLineWithCommentEndingInOpenParenSliceViolation {
	void m() {
		System.out.println("x"); // note (
		final List<String> values = new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: code_line_with_comment_ending_in_open_paren_exact ===
// imports: java.util.ArrayList
class InputPreferVarCodeLineWithCommentEndingInOpenParenExactSliceViolation {
	void m() {
		System.out.println("x"); // note (
		final var values = new ArrayList<String>();
		System.out.println(values);
	}
}
// === end ===

// === case: comma_in_block_comment_not_multi_var ===
class InputPreferVarCommaInBlockCommentNotMultiVarSliceViolation {
	void m() {
		var x = "ab" /* a, b */;
	}
}
// === end ===

// === case: comma_in_char_literal_not_multi_var ===
class InputPreferVarCommaInCharLiteralNotMultiVarSliceViolation {
	void m() {
		var c = ',';
	}
}
// === end ===

// === case: comma_in_method_call_not_multi_var ===
class InputPreferVarCommaInMethodCallNotMultiVarSliceViolation {
	String m(String a, String b) {
		return a + b;
	}

	void n(String a, String b) {
		var x = m(a, b);
	}
}
// === end ===

// === case: comma_in_string_not_multi_var ===
class InputPreferVarCommaInStringNotMultiVarSliceViolation {
	void m() {
		var x = "a,b";
	}
}
// === end ===

// === case: comment_between_name_and_assignment_unterminated ===
// skip-reason: cannot rewrite the declaration: the reported position is not a declaration this fixer recognizes
// imports: java.util.List
class InputPreferVarCommentBetweenNameAndAssignmentUnterminatedSliceViolation {
	void m(List<String> x) {
		final List<String> l /* note
				spanning */ = x;
		System.out.println(l);
	}
}
// === end ===

// === case: comment_between_type_and_name ===
// imports: java.util.List
class InputPreferVarCommentBetweenTypeAndNameSliceViolation {
	void m(List<String> x) {
		var /* c */ l = x;
	}
}
// === end ===

// === case: comment_between_type_and_name_unterminated ===
// skip-reason: cannot rewrite the declaration: the reported position is not a declaration this fixer recognizes
// imports: java.util.List
class InputPreferVarCommentBetweenTypeAndNameUnterminatedSliceViolation {
	void m(List<String> x) {
		final List<String> /* note
				spanning */ l = x;
		System.out.println(l);
	}
}
// === end ===

// === case: comment_ending_in_open_paren_above_declaration ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarCommentEndingInOpenParenAboveDeclarationSliceViolation {
	void m() {
		// keep this comment intact (
		final List<String> values = new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: comment_ending_in_open_paren_above_declaration_exact ===
// imports: java.util.ArrayList
class InputPreferVarCommentEndingInOpenParenAboveDeclarationExactSliceViolation {
	void m() {
		// keep this comment intact (
		final var values = new ArrayList<String>();
		System.out.println(values);
	}
}
// === end ===

// === case: conditional_initializer_reassigned_beyond_the_arm_type_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarConditionalInitializerReassignedBeyondTheArmTypeSliceViolation {
	void m(boolean flag) {
		List<String> items = flag ? new ArrayList<>() : new ArrayList<>();
		items = new LinkedList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: conditional_initializer_with_a_non_new_arm_and_no_type_arguments ===
class InputPreferVarConditionalInitializerWithANonNewArmAndNoTypeArgumentsSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived makeDerived() {
		return new Derived();
	}

	void m(boolean flag) {
		final Base item = flag ? makeDerived() : new Derived();
		System.out.println(item);
	}
}
// === end ===

// === case: conditional_initializer_with_a_non_new_arm_and_no_type_arguments_exact ===
class InputPreferVarConditionalInitializerWithANonNewArmAndNoTypeArgumentsExactSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived makeDerived() {
		return new Derived();
	}

	void m(boolean flag) {
		final var item = flag ? makeDerived() : new Derived();
		System.out.println(item);
	}
}
// === end ===

// === case: conditional_initializer_with_differing_arms_reassigned_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarConditionalInitializerWithDifferingArmsReassignedSliceViolation {
	void m(boolean flag) {
		List<String> items = flag ? new ArrayList<>() : new LinkedList<>();
		items = new LinkedList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: constructor_call ===
// imports: java.util.HashMap
class InputPreferVarConstructorCallSliceViolation {
	void m() {
		final var obj = new Object();
		final var map = new HashMap<String, Integer>();
	}
}
// === end ===

// === case: declared_object_type_args ===
// imports: java.util.ArrayList
// imports: java.util.HashMap
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarDeclaredObjectTypeArgsSliceViolation {
	void m() {
		final List<Object> values = new ArrayList<>();
		final Map<Object, Object> pairs = new HashMap<>();
		System.out.println(values.size() + pairs.size());
	}
}
// === end ===

// === case: declared_object_type_args_exact ===
// imports: java.util.ArrayList
// imports: java.util.HashMap
class InputPreferVarDeclaredObjectTypeArgsExactSliceViolation {
	void m() {
		final var values = new ArrayList<>();
		final var pairs = new HashMap<>();
		System.out.println(values.size() + pairs.size());
	}
}
// === end ===

// === case: declared_object_type_args_later_non_object ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarDeclaredObjectTypeArgsLaterNonObjectSliceViolation {
	void m() {
		final Map<Object, String> mixed = new HashMap<>();
		System.out.println(mixed);
	}
}
// === end ===

// === case: declared_object_type_args_later_non_object_exact ===
// imports: java.util.HashMap
class InputPreferVarDeclaredObjectTypeArgsLaterNonObjectExactSliceViolation {
	void m() {
		final var mixed = new HashMap<Object, String>();
		System.out.println(mixed);
	}
}
// === end ===

// === case: declared_object_type_args_with_constructor_argument ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDeclaredObjectTypeArgsWithConstructorArgumentSliceViolation {
	void m(List<String> names) {
		final List<Object> values = new ArrayList<>(names);
		System.out.println(values);
	}
}
// === end ===

// === case: declared_object_type_args_with_constructor_argument_exact ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDeclaredObjectTypeArgsWithConstructorArgumentExactSliceViolation {
	void m(List<String> names) {
		final var values = new ArrayList<Object>(names);
		System.out.println(values);
	}
}
// === end ===

// === case: declared_type_arguments_exceed_constructed_class_arity_warns ===
// imports: java.util.Map
// imports: java.util.Properties
class InputPreferVarDeclaredTypeArgumentsExceedConstructedClassArityWarnsSliceViolation {
	void m() {
		final Map<Object, Object> props = new Properties();
		System.out.println(props.size());
	}
}
// === end ===

// === case: double_escaped_backslash_before_a_multi_var_comma_warns ===
class InputPreferVarDoubleEscapedBackslashSliceViolation {
	void m() {
		final String x = "\\", y = "z";
	}
}
// === end ===

// === case: equals_comparison_not_assignment ===
class InputPreferVarEqualsComparisonNotAssignmentSliceViolation {
	void m(int x, int y) {
		final var b = x == y;
	}
}
// === end ===

// === case: exact_annotated_type_argument_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactAnnotatedTypeArgumentConvertsSliceViolation {
	@interface Ann {
	}

	void m() {
		final var items = new ArrayList<@Ann String>();
		System.out.println(items);
	}
}
// === end ===

// === case: exact_array_element_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactArrayElementConvertsSliceViolation {
	void m(ArrayList<String>[] lists) {
		final var first = lists[0];
		System.out.println(first);
	}
}
// === end ===

// === case: exact_cast_to_a_raw_type_converts ===
// imports: java.util.List
class InputPreferVarExactCastInitializerDroppedByASiblingFixStaysExplicitSliceViolation {
	void m(List<String> typed) {
		final var raw = (List) typed;
		System.out.println(raw);
	}
}
// === end ===

// === case: exact_classpath_call_converts ===
// imports: java.io.IOException
// imports: java.io.InputStream
// imports: java.nio.file.Files
// imports: java.nio.file.Path
class InputPreferVarExactClasspathCallConvertsSliceViolation {
	void m(Path path) throws IOException {
		final var in = Files.newInputStream(path);
		System.out.println(in);
	}
}
// === end ===