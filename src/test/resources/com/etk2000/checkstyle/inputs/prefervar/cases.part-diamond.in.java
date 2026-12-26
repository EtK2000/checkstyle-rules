package com.etk2000.checkstyle.inputs.prefervar;

// === case: classpath_constructor_type_variable_of_its_own ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathTypeVariableConstructors
class InputPreferVarClasspathConstructorTypeVariableOfItsOwnSliceViolation {
	void m() {
		final var unbounded = new ClasspathTypeVariableConstructors<Object>("s", 1); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var selfBounded = new ClasspathTypeVariableConstructors<Object>("s", "t", 1); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: classpath_inner_class_object_type_args_drop_for_a_constructor_without_type_variables ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathOuterWithGenericInner
class InputPreferVarClasspathInnerClassObjectTypeArgsDropSliceViolation extends ClasspathOuterWithGenericInner {
	void m() {
		final var sized = new Box<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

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
		final Function<String, Integer> everyArmTernary = flag ? new MyFunc<>() : new MyFunc<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Function<String, Integer> everyArmSwitch = switch (key) { default -> new MyFunc<>(); }; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> firstArmCannotTake = flag ? new MyPair<>() : new Src<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> secondArmCannotTake = flag ? new Src<>() : new MyPair<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> switchArmCannotTake = switch (key) { case 1 -> new Src<>(); default -> new MyPair<>(); }; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Src<String, Integer> nestedArmCannotTake = flag ? new Src<>() : key == 1 ? new Src<>() : new MyPair<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final java.util.function.Function<String, Integer> qualifiedArmCannotTake = flag ? new MyFunc<>() : new MyFunc<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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

// === case: declared_object_type_args_drop_at_arity_two_exact ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarDeclaredObjectTypeArgsDropAtArityTwoExactSliceViolation {
	void m(Map<String, Integer> source) {
		final HashMap<Object, Object> tuned = new HashMap<>(8, 0.5f); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final HashMap<Object, Object> copied = new HashMap<>(source); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final HashMap<java.lang.Object, Object> qualified = new HashMap<>(8, 0.5f); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: declared_object_type_args_drop_for_a_constructor_without_type_variables_exact ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGdxShapedArray
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarDeclaredObjectTypeArgsDropForAConstructorWithoutTypeVariablesExactSliceViolation {
	void m(String[] args, ClasspathGdxShapedArray<String> other) {
		final ArrayBlockingQueue<Object> processing = new ArrayBlockingQueue<>(args.length); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final ClasspathGdxShapedArray<Object> slots = new ClasspathGdxShapedArray<>(args.length); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final ClasspathGdxShapedArray<Object> copy = new ClasspathGdxShapedArray<>(other); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final var pending = new ClasspathGdxShapedArray<Object>(args.length); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: declared_object_type_args_keep_for_varargs_or_an_unresolvable_class_exact ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathVarargsConstructorBag
class InputPreferVarDeclaredObjectTypeArgsKeepForVarargsOrAnUnresolvableClassExactSliceViolation {
	static class Bag<T> {
		Bag(int n) {
		}

		Bag(String... names) {
		}
	}

	void m() {
		final Bag<Object> bag = new Bag<>(4); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final ClasspathVarargsConstructorBag<Object> sack = new ClasspathVarargsConstructorBag<>(4); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Widget<Object> widget = new Widget<>(4); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: declared_object_type_args_same_file_constructor_exact ===
class InputPreferVarDeclaredObjectTypeArgsSameFileConstructorExactSliceViolation {
	static class Box<T> {
		Box(int n) {
		}
	}

	static class Pinned<T> {
		Pinned(int n) {
		}

		Pinned(T seed) {
		}
	}

	void m() {
		final Box<Object> box = new Box<>(4); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Pinned<Object> pinned = new Pinned<>(4); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: declared_object_type_args_to_an_interface_warns ===
// imports: java.util.Queue
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarDeclaredObjectTypeArgsToAnInterfaceWarnsSliceViolation {
	void m() {
		final Queue<Object> queue = new ArrayBlockingQueue<>(4); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final Map<String, List<Integer>> nested = new HashMap<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final ArrayList<String> concrete = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final List<String> iface = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final List<String> wrapped = wrap(new ArrayList<>()); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final ArrayList<String> wrapped = (ArrayList<String>) wrap(new ArrayList<>()); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final Map<String, String> lookup = // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final HashMap<String, String> lookup = // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final Map<String, String> // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final HashMap<String, String> // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); }; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSwitchExpressionAllArmsExactSliceViolation {
	void m(int key) {
		final ArrayList<String> values = switch (key) { case 1 -> new ArrayList<>(); default -> new ArrayList<>(16); }; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = flag ? switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); } : new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryArmIsSwitchExactSliceViolation {
	void m(boolean flag, int key) {
		final ArrayList<String> values = flag ? switch (key) { case 1 -> new ArrayList<>(); default -> new ArrayList<>(16); } : new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = useArray ? new ArrayList<>() : new LinkedList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_both_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryBothArmsExactSliceViolation {
	void m(boolean useArray) {
		final ArrayList<String> values = useArray ? new ArrayList<>() : new ArrayList<>(16); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = useArray ? new ArrayList<>() : useLinked ? new LinkedList<>() : new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedAllArmsExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final ArrayList<String> values = useArray ? new ArrayList<>() : useLinked ? new ArrayList<>(16) : new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = useArray ? useLinked ? new LinkedList<>() : new ArrayList<>() : new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_true_arm_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedTrueArmExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final ArrayList<String> values = useArray ? useLinked ? new ArrayList<>(16) : new ArrayList<>() : new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> values = useArray ? new ArrayList<>() // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final ArrayList<String> values = useArray ? new ArrayList<>() // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final List<String> merged = new ArrayList<>(wrap(new ArrayList<>())); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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
		final ArrayList<String> merged = new ArrayList<>(wrap(new ArrayList<>())); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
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
		final Function<String, Integer> converter = new MyFunc<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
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

// === case: gdx_shaped_array_object_type_args_drop_for_an_int_argument ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGdxShapedArray
class InputPreferVarGdxShapedArrayObjectTypeArgsDropForAnIntArgumentSliceViolation {
	void m(char letter) {
		final var ordered = new ClasspathGdxShapedArray<Object>(true, 4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var typed = new ClasspathGdxShapedArray<Object>(true, 4, String.class); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var widened = new ClasspathGdxShapedArray<Object>(letter); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var unboxed = new ClasspathGdxShapedArray<Object>(Integer.valueOf(4)); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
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

// === case: inner_class_constructor_mentions_only_the_outer_type_variable ===
class InputPreferVarInnerClassConstructorMentionsOnlyTheOuterTypeVariableSliceViolation<T> {
	class Cell<U> {
		Cell(T seed) {
		}
	}

	void m(T seed) {
		final var cell = new Cell<Object>(seed); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: local_generic_class_diamond ===
class InputPreferVarLocalGenericClassDiamondSliceViolation {
	static class Box<T> {
	}

	void m() {
		final Box<String> boxed = new Box<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(boxed);
	}
}
// === end ===

// === case: local_generic_class_with_constructor_arguments ===
class InputPreferVarLocalGenericClassWithConstructorArgumentsSliceViolation {
	void m() {
		class Local<T> {
			Local(int n) {
			}
		}

		final var local = new Local<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: object_type_args_drop_for_a_constructor_without_type_variables ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsDropForAConstructorWithoutTypeVariablesSliceViolation {
	void m() {
		final var bounded = new ArrayBlockingQueue<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var fair = new ArrayBlockingQueue<Object>(4, true); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: object_type_args_drop_for_a_diamond_on_a_continuation_line_exact ===
class InputPreferVarObjectTypeArgsDropForADiamondOnAContinuationLineExactSliceViolation {
	static class Sized<T> {
		Sized(int n) {
		}
	}

	void m(int n) {
		final Sized<Object> sized = // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				new Sized<>(n);
		System.out.println(sized);
	}
}
// === end ===

// === case: object_type_args_drop_for_an_unproven_argument_of_the_only_constructor ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsDropForAnUnprovenArgumentOfTheOnlyConstructorSliceViolation {
	static <V> V pick() {
		return null;
	}

	void m() {
		final var bounded = new ArrayBlockingQueue<Object>(pick()); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: object_type_args_drop_when_the_arguments_select_no_type_variable_constructor ===
// imports: java.util.ArrayDeque
// imports: java.util.ArrayList
// imports: java.util.HashMap
// imports: java.util.concurrent.atomic.AtomicReferenceArray
class InputPreferVarObjectTypeArgsDropWhenTheArgumentsSelectNoTypeVariableConstructorSliceViolation {
	void m(boolean flag) {
		final var sized = new ArrayList<Object>(16); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var deque = new ArrayDeque<Object>(16); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var map = new HashMap<Object, Object>(8); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var conditional = new HashMap<Object, Object>(flag ? 4 : 8); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var slots = new AtomicReferenceArray<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: object_type_args_drop_with_nested_commas_in_an_argument ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsDropWithNestedCommasInAnArgumentSliceViolation {
	void m(int n) {
		final var queue = new ArrayBlockingQueue<Object>(Math.max(1, n), "a,b".isEmpty()); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: object_type_args_with_arguments_on_the_next_line ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsWithArgumentsOnTheNextLineSliceViolation {
	void m() {
		final var queue = new ArrayBlockingQueue<Object> // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
				(4);
	}
}
// === end ===

// === case: qualified_class_and_qualified_object_with_constructor_arguments ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarQualifiedClassAndQualifiedObjectWithConstructorArgumentsSliceViolation {
	void m() {
		final var qualifiedClass = new java.util.concurrent.ArrayBlockingQueue<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var qualifiedObject = new ArrayBlockingQueue<java.lang.Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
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
		final Outer.Box<String> boxed = new Outer.Box<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(boxed);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond ===
// imports: java.util.List
class InputPreferVarQualifiedNewResolvableDiamondSliceViolation {
	void m() {
		final List<String> names = new java.util.ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond_exact ===
class InputPreferVarQualifiedNewResolvableDiamondExactSliceViolation {
	void m() {
		final java.util.ArrayList<String> names = new java.util.ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: raw_declared_type_with_a_diamond_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarRawDeclaredTypeWithADiamondWarnsSliceViolation {
	void m() {
		final List rawDiamond = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(rawDiamond);
	}
}
// === end ===

// === case: same_file_class_shadows_a_jdk_name ===
class InputPreferVarSameFileClassShadowsAJdkNameSliceViolation {
	static class AtomicReference<T> {
		AtomicReference(String seed) {
		}
	}

	void m(String seed) {
		final var reference = new AtomicReference<Object>(seed); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_constructor_naming_a_static_member_class ===
class InputPreferVarSameFileConstructorNamingAStaticMemberClassSliceViolation {
	static class Linked<T> {
		static class Leaf {
		}

		interface Shape {
		}

		Linked(Leaf leaf) {
		}

		Linked(Shape shape, int n) {
		}
	}

	void m(Linked.Leaf leaf, Linked.Shape shape) {
		final var fromLeaf = new Linked<Object>(leaf); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var fromShape = new Linked<Object>(shape, 4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_constructor_type_variable_of_its_own ===
class InputPreferVarSameFileConstructorTypeVariableOfItsOwnSliceViolation {
	static class Holder<T> {
		<U> Holder(U value) {
		}
	}

	static class Ranked<T> {
		<U extends Comparable<U>> Ranked(U value) {
		}
	}

	static class Shadowed<T> {
		<T> Shadowed(T value) {
		}
	}

	void m() {
		final var holder = new Holder<Object>("s"); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var ranked = new Ranked<Object>("s"); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var shadowed = new Shadowed<Object>("s"); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_constructor_without_type_variable ===
class InputPreferVarSameFileConstructorWithoutTypeVariableSliceViolation {
	static class Box<T> {
		Box(int n) {
		}
	}

	void m() {
		final var box = new Box<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_inner_constructor_with_a_receiver_parameter ===
class InputPreferVarReceiverParameterSliceViolation {
	class Inner<T> {
		Inner(InputPreferVarReceiverParameterSliceViolation InputPreferVarReceiverParameterSliceViolation.this, int n) {
		}
	}

	void m() {
		final var inner = new Inner<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_primitive_parameter_rejects_a_reference_argument ===
class InputPreferVarSameFilePrimitiveParameterRejectsAReferenceArgumentSliceViolation {
	static class Mixed<T> {
		Mixed(int n, T seed) {
		}

		Mixed(String a, String b) {
		}
	}

	void m() {
		final var mixed = new Mixed<Object>("a", "b"); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_primitive_parameter_the_argument_cannot_take ===
class InputPreferVarSameFilePrimitiveParameterTheArgumentCannotTakeSliceViolation {
	static class Slots<T> {
		Slots(boolean ordered, T seed) {
		}

		Slots(int n, String label) {
		}
	}

	void m() {
		final var slots = new Slots<Object>(4, "a"); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_record_canonical_constructor ===
class InputPreferVarSameFileRecordCanonicalConstructorSliceViolation {
	record Tag<T>(int id) {}

	void m() {
		final var tag = new Tag<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: same_file_subclass_ignores_inherited_constructors ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.List
class InputPreferVarSameFileSubclassIgnoresInheritedConstructorsSliceViolation {
	static class Sized<T> extends ArrayList<T> {
		Sized(Collection<?> source) {
		}
	}

	void m(List<String> names) {
		final var sized = new Sized<Object>(names); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: static_nested_generic_with_constructor_arguments ===
class InputPreferVarStaticNestedGenericWithConstructorArgumentsSliceViolation {
	static class Outer {
		static class Nested<T> {
			Nested(int n) {
			}
		}
	}

	void m() {
		final var nested = new Outer.Nested<Object>(4); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: two_object_type_args_drop_at_arity_two_and_three ===
// imports: java.util.HashMap
// imports: java.util.concurrent.ConcurrentHashMap
class InputPreferVarTwoObjectTypeArgsDropAtArityTwoAndThreeSliceViolation {
	void m() {
		final var tuned = new HashMap<Object, Object>(8, 0.5f); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
		final var concurrent = new ConcurrentHashMap<Object, Object>(8, 0.5f, 2); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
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
		final List<String> values = // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				build();
		System.out.println(values);
	}
}
// === end ===