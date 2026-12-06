package com.etk2000.checkstyle.inputs.prefervar;

// === case: conditional_diamond_whose_class_cannot_take_the_declared_arguments_warns ===
// imports: java.util.function.Function
class InputPreferVarConditionalDiamondWhoseClassCannotTakeTheDeclaredArgumentsWarnsSliceViolation {
	static class MyFunc<T> implements Function<T, Integer> {
		@Override
		public Integer apply(T value) {
			return 0;
		}
	}

	static class MyPair<A> extends Src<A, Integer> {
	}

	static class Src<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m(boolean flag, int key) {
		final Function<String, Integer> everyArmTernary = flag ? new MyFunc<>() : new MyFunc<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		final Function<String, Integer> everyArmSwitch = switch (key) { default -> new MyFunc<>(); }; // violation (warning): Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> firstArmCannotTake = flag ? new MyPair<>() : new Src<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> secondArmCannotTake = flag ? new Src<>() : new MyPair<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> switchArmCannotTake = switch (key) { case 1 -> new Src<>(); default -> new MyPair<>(); }; // violation (warning): Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> nestedArmCannotTake = flag ? new Src<>() : key == 1 ? new Src<>() : new MyPair<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		final java.util.function.Function<String, Integer> qualifiedArmCannotTake = flag ? new MyFunc<>() : new MyFunc<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(everyArmTernary);
		System.out.println(everyArmSwitch);
		System.out.println(firstArmCannotTake);
		System.out.println(secondArmCannotTake);
		System.out.println(switchArmCannotTake);
		System.out.println(nestedArmCannotTake);
		System.out.println(qualifiedArmCannotTake);
	}
}
// === end ===

// === case: diamond_annotation_ending_in_var ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEndingInVarSliceViolation {
	@interface Autovar {}

	void m() {
		@Autovar var x = new ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_annotation_equal_sign ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEqualSignSliceViolation {
	void m() {
		@SuppressWarnings(value = "unchecked") var x = new ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_annotation_on_previous_line ===
// imports: java.util.HashMap
// imports: javax.annotation.Nonnull
class InputPreferVarDiamondAnnotationOnPreviousLineSliceViolation {
	void m() {
		@Nonnull
		final var map = new HashMap<Object, Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_carries_declared_type_arguments ===
// imports: java.util.ArrayList
// imports: java.util.HashMap
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarDiamondCarriesDeclaredTypeArgumentsSliceViolation {
	void m() {
		final Map<String, List<Integer>> nested = new HashMap<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		final ArrayList<String> concrete = new ArrayList<>(); // violation: Local variable must use 'var' instead of an explicit type.
		final List<String> iface = new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: diamond_in_nested_call_only ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDiamondInNestedCallOnlySliceViolation {
	static List<String> wrap(List<String> source) {
		return source;
	}

	void m() {
		final List<String> wrapped = wrap(new ArrayList<>()); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(wrapped);
	}
}
// === end ===

// === case: diamond_in_nested_call_only_exact ===
// skip-reason: cannot use a diamond: the declared type arguments belong to a diamond this fixer cannot reach
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDiamondInNestedCallOnlyExactSliceViolation {
	static List<String> wrap(List<String> source) {
		return source;
	}

	void m() {
		final ArrayList<String> wrapped = (ArrayList<String>) wrap(new ArrayList<>()); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(wrapped);
	}
}
// === end ===

// === case: diamond_new_in_comment ===
// imports: java.util.ArrayList
class InputPreferVarDiamondNewInCommentSliceViolation {
	void m() {
		final var values = /* new ArrayList<Object>() */ new ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_object_type_arguments_wrapped_onto_a_later_line ===
// imports: java.util.HashMap
// skip-reason: cannot use 'var': the declaration already uses it
class InputPreferVarDiamondObjectTypeArgumentsWrappedOntoALaterLineSliceViolation {
	void m() {
		final var map = new HashMap<Object, // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
				Object>();
		System.out.println(map);
	}
}
// === end ===

// === case: diamond_on_continuation_line ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarDiamondOnContinuationLineSliceViolation {
	void m() {
		final Map<String, String> lookup = // violation (warning): Local variable should use 'var' instead of an explicit type.
				new HashMap<>();
		System.out.println(lookup);
	}
}
// === end ===

// === case: diamond_on_continuation_line_exact ===
// skip-reason: cannot use a diamond: the declared type arguments belong to a diamond this fixer cannot reach
// imports: java.util.HashMap
class InputPreferVarDiamondOnContinuationLineExactSliceViolation {
	void m() {
		final HashMap<String, String> lookup = // violation: Local variable must use 'var' instead of an explicit type.
				new HashMap<>();
		System.out.println(lookup);
	}
}
// === end ===

// === case: diamond_on_continuation_line_type_wrapped ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarDiamondOnContinuationLineTypeWrappedSliceViolation {
	void m() {
		final Map<String, String> // violation (warning): Local variable should use 'var' instead of an explicit type.
				lookup =
				new HashMap<>();
		System.out.println(lookup);
	}
}
// === end ===

// === case: diamond_on_continuation_line_type_wrapped_exact ===
// skip-reason: cannot use a diamond: the declared type arguments belong to a diamond this fixer cannot reach
// imports: java.util.HashMap
class InputPreferVarDiamondOnContinuationLineTypeWrappedExactSliceViolation {
	void m() {
		final HashMap<String, String> // violation: Local variable must use 'var' instead of an explicit type.
				lookup =
				new HashMap<>();
		System.out.println(lookup);
	}
}
// === end ===

// === case: diamond_single_object_arg_with_whitespace ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSingleObjectArgWithWhitespaceSliceViolation {
	void m() {
		var a = new ArrayList< Object >(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_supplementary_type_name ===
class InputPreferVarDiamondSupplementaryTypeNameSliceViolation {
	static class Fo𝛼o<T> {}

	void m() {
		final var x = new Fo𝛼o<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		System.out.println(x);
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondSwitchExpressionAllArmsSliceViolation {
	void m(int key) {
		final List<String> values = switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); }; // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSwitchExpressionAllArmsExactSliceViolation {
	void m(int key) {
		final ArrayList<String> values = switch (key) { case 1 -> new ArrayList<>(); default -> new ArrayList<>(16); }; // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernaryArmIsSwitchSliceViolation {
	void m(boolean flag, int key) {
		final List<String> values = flag ? switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); } : new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryArmIsSwitchExactSliceViolation {
	void m(boolean flag, int key) {
		final ArrayList<String> values = flag ? switch (key) { case 1 -> new ArrayList<>(); default -> new ArrayList<>(16); } : new ArrayList<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_both_arms ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernaryBothArmsSliceViolation {
	void m(boolean useArray) {
		final List<String> values = useArray ? new ArrayList<>() : new LinkedList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_both_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryBothArmsExactSliceViolation {
	void m(boolean useArray) {
		final ArrayList<String> values = useArray ? new ArrayList<>() : new ArrayList<>(16); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_all_arms ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernaryNestedAllArmsSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final List<String> values = useArray ? new ArrayList<>() : useLinked ? new LinkedList<>() : new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedAllArmsExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final ArrayList<String> values = useArray ? new ArrayList<>() : useLinked ? new ArrayList<>(16) : new ArrayList<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_true_arm ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernaryNestedTrueArmSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final List<String> values = useArray ? useLinked ? new LinkedList<>() : new ArrayList<>() : new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_true_arm_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedTrueArmExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final ArrayList<String> values = useArray ? useLinked ? new ArrayList<>(16) : new ArrayList<>() : new ArrayList<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_second_arm_below ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernarySecondArmBelowSliceViolation {
	void m(boolean useArray) {
		final List<String> values = useArray ? new ArrayList<>() // violation (warning): Local variable should use 'var' instead of an explicit type.
				: new LinkedList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_second_arm_below_exact ===
// skip-reason: cannot use a diamond: the declared type arguments belong to a diamond this fixer cannot reach
// imports: java.util.ArrayList
class InputPreferVarDiamondTernarySecondArmBelowExactSliceViolation {
	void m(boolean useArray) {
		final ArrayList<String> values = useArray ? new ArrayList<>() // violation: Local variable must use 'var' instead of an explicit type.
				: new ArrayList<>(16);
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_three_object_args ===
class InputPreferVarDiamondThreeObjectArgsSliceViolation {
	static class Triple<A, B, C> {}

	void m() {
		var t = new Triple<Object, Object, Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_top_level_and_nested ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDiamondTopLevelAndNestedSliceViolation {
	static List<String> wrap(List<String> source) {
		return source;
	}

	void m() {
		final List<String> merged = new ArrayList<>(wrap(new ArrayList<>())); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(merged);
	}
}
// === end ===

// === case: diamond_top_level_and_nested_exact ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarDiamondTopLevelAndNestedExactSliceViolation {
	static List<String> wrap(List<String> source) {
		return source;
	}

	void m() {
		final ArrayList<String> merged = new ArrayList<>(wrap(new ArrayList<>())); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(merged);
	}
}
// === end ===

// === case: diamond_var_in_variable_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondVarInVariableNameSliceViolation {
	void m() {
		var myvar = new ArrayList<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: diamond_whose_class_cannot_take_the_declared_arguments_warns ===
// imports: java.util.function.Function
class InputPreferVarDiamondWhoseClassCannotTakeTheDeclaredArgumentsWarnsSliceViolation {
	static class MyFunc<T> implements Function<T, Integer> {
		@Override
		public Integer apply(T value) {
			return 0;
		}
	}

	void m() {
		final Function<String, Integer> converter = new MyFunc<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(converter);
	}
}
// === end ===

// === case: diamond_with_final ===
// imports: java.util.LinkedHashSet
class InputPreferVarDiamondWithFinalSliceViolation {
	void m() {
		final var s = new LinkedHashSet<Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: generic_var_with_diamond_new_warns ===
// imports: java.util.ArrayList
class InputPreferVarGenericVarWithDiamondNewSliceViolation {
	static <T> T cast(Object obj) {
		return null;
	}

	void m() {
		final var value = cast(new ArrayList<>()); // violation (warning): Consider using an explicit type ('var' with 'cast' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: local_generic_class_diamond ===
class InputPreferVarLocalGenericClassDiamondSliceViolation {
	static class Box<T> {
	}

	void m() {
		final Box<String> boxed = new Box<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(boxed);
	}
}
// === end ===

// === case: qualified_new_diamond_matching_qualified_name ===
class InputPreferVarQualifiedNewDiamondMatchingQualifiedNameSliceViolation {
	static class Outer {
		static class Box<T> {
		}
	}

	void m() {
		final Outer.Box<String> boxed = new Outer.Box<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(boxed);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond ===
// imports: java.util.List
class InputPreferVarQualifiedNewResolvableDiamondSliceViolation {
	void m() {
		final List<String> names = new java.util.ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond_exact ===
class InputPreferVarQualifiedNewResolvableDiamondExactSliceViolation {
	void m() {
		final java.util.ArrayList<String> names = new java.util.ArrayList<>(); // violation: Local variable must use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: raw_declared_type_with_a_diamond_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarRawDeclaredTypeWithADiamondWarnsSliceViolation {
	void m() {
		final List rawDiamond = new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
		System.out.println(rawDiamond);
	}
}
// === end ===

// === case: wrapped_initializer_without_diamond ===
// imports: java.util.List
class InputPreferVarWrappedInitializerWithoutDiamondSliceViolation {
	static List<String> build() {
		return null;
	}

	void m() {
		final List<String> values = // violation: Local variable must use 'var' instead of an explicit type.
				build();
		System.out.println(values);
	}
}
// === end ===