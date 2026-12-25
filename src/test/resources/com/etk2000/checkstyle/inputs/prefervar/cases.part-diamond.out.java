package com.etk2000.checkstyle.inputs.prefervar;

// === case: classpath_constructor_type_variable_of_its_own ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathTypeVariableConstructors
class InputPreferVarClasspathConstructorTypeVariableOfItsOwnSliceViolation {
	void m() {
		final var unbounded = new ClasspathTypeVariableConstructors<>("s", 1);
		final var selfBounded = new ClasspathTypeVariableConstructors<>("s", "t", 1);
	}
}
// === end ===

// === case: classpath_inner_class_object_type_args_drop_for_a_constructor_without_type_variables ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathOuterWithGenericInner
class InputPreferVarClasspathInnerClassObjectTypeArgsDropSliceViolation extends ClasspathOuterWithGenericInner {
	void m() {
		final var sized = new Box<>(4);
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
		final Function<String, Integer> everyArmTernary = flag ? new MyFunc<>() : new MyFunc<>();
		final Function<String, Integer> everyArmSwitch = switch (key) { default -> new MyFunc<>(); };
		final Src<String, Integer> firstArmCannotTake = flag ? new MyPair<>() : new Src<>();
		final Src<String, Integer> secondArmCannotTake = flag ? new Src<>() : new MyPair<>();
		final Src<String, Integer> switchArmCannotTake = switch (key) { case 1 -> new Src<>(); default -> new MyPair<>(); };
		final Src<String, Integer> nestedArmCannotTake = flag ? new Src<>() : key == 1 ? new Src<>() : new MyPair<>();
		final java.util.function.Function<String, Integer> qualifiedArmCannotTake = flag ? new MyFunc<>() : new MyFunc<>();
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
		final var tuned = new HashMap<>(8, 0.5f);
		final var copied = new HashMap<Object, Object>(source);
		final var qualified = new HashMap<>(8, 0.5f);
	}
}
// === end ===

// === case: declared_object_type_args_drop_for_a_constructor_without_type_variables_exact ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGdxShapedArray
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarDeclaredObjectTypeArgsDropForAConstructorWithoutTypeVariablesExactSliceViolation {
	void m(String[] args, ClasspathGdxShapedArray<String> other) {
		final var processing = new ArrayBlockingQueue<>(args.length);
		final var slots = new ClasspathGdxShapedArray<>(args.length);
		final var copy = new ClasspathGdxShapedArray<Object>(other);
		final var pending = new ClasspathGdxShapedArray<>(args.length);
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
		final var bag = new Bag<Object>(4);
		final var sack = new ClasspathVarargsConstructorBag<Object>(4);
		final var widget = new Widget<Object>(4);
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
		final var box = new Box<>(4);
		final var pinned = new Pinned<Object>(4);
	}
}
// === end ===

// === case: declared_object_type_args_to_an_interface_warns ===
// imports: java.util.Queue
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarDeclaredObjectTypeArgsToAnInterfaceWarnsSliceViolation {
	void m() {
		final Queue<Object> queue = new ArrayBlockingQueue<>(4);
	}
}
// === end ===

// === case: diamond_annotation_ending_in_var ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEndingInVarSliceViolation {
	@interface Autovar {}

	void m() {
		@Autovar var x = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_annotation_equal_sign ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEqualSignSliceViolation {
	void m() {
		@SuppressWarnings(value = "unchecked") var x = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_annotation_on_previous_line ===
// imports: java.util.HashMap
// imports: javax.annotation.Nonnull
class InputPreferVarDiamondAnnotationOnPreviousLineSliceViolation {
	void m() {
		@Nonnull
		final var map = new HashMap<>();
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
		final Map<String, List<Integer>> nested = new HashMap<>();
		final var concrete = new ArrayList<String>();
		final List<String> iface = new ArrayList<>();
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
		final List<String> wrapped = wrap(new ArrayList<>());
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
		final ArrayList<String> wrapped = (ArrayList<String>) wrap(new ArrayList<>());
		System.out.println(wrapped);
	}
}
// === end ===

// === case: diamond_new_in_comment ===
// imports: java.util.ArrayList
class InputPreferVarDiamondNewInCommentSliceViolation {
	void m() {
		final var values = /* new ArrayList<Object>() */ new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_object_type_arguments_wrapped_onto_a_later_line ===
// imports: java.util.HashMap
// skip-reason: cannot use 'var': the declaration already uses it
class InputPreferVarDiamondObjectTypeArgumentsWrappedOntoALaterLineSliceViolation {
	void m() {
		final var map = new HashMap<Object,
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
		final Map<String, String> lookup =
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
		final HashMap<String, String> lookup =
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
		final Map<String, String>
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
		final HashMap<String, String>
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
		var a = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_supplementary_type_name ===
class InputPreferVarDiamondSupplementaryTypeNameSliceViolation {
	static class Fo𝛼o<T> {}

	void m() {
		final var x = new Fo𝛼o<>();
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
		final List<String> values = switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); };
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSwitchExpressionAllArmsExactSliceViolation {
	void m(int key) {
		final var values = switch (key) { case 1 -> new ArrayList<String>(); default -> new ArrayList<String>(16); };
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
		final List<String> values = flag ? switch (key) { case 1 -> new ArrayList<>(); default -> new LinkedList<>(); } : new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryArmIsSwitchExactSliceViolation {
	void m(boolean flag, int key) {
		final var values = flag ? switch (key) { case 1 -> new ArrayList<String>(); default -> new ArrayList<String>(16); } : new ArrayList<String>();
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
		final List<String> values = useArray ? new ArrayList<>() : new LinkedList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_both_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryBothArmsExactSliceViolation {
	void m(boolean useArray) {
		final var values = useArray ? new ArrayList<String>() : new ArrayList<String>(16);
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
		final List<String> values = useArray ? new ArrayList<>() : useLinked ? new LinkedList<>() : new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedAllArmsExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final var values = useArray ? new ArrayList<String>() : useLinked ? new ArrayList<String>(16) : new ArrayList<String>();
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
		final List<String> values = useArray ? useLinked ? new LinkedList<>() : new ArrayList<>() : new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_true_arm_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedTrueArmExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final var values = useArray ? useLinked ? new ArrayList<String>(16) : new ArrayList<String>() : new ArrayList<String>();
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
		final List<String> values = useArray ? new ArrayList<>()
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
		final ArrayList<String> values = useArray ? new ArrayList<>()
				: new ArrayList<>(16);
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_three_object_args ===
class InputPreferVarDiamondThreeObjectArgsSliceViolation {
	static class Triple<A, B, C> {}

	void m() {
		var t = new Triple<>();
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
		final List<String> merged = new ArrayList<>(wrap(new ArrayList<>()));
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
		final var merged = new ArrayList<String>(wrap(new ArrayList<>()));
		System.out.println(merged);
	}
}
// === end ===

// === case: diamond_var_in_variable_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondVarInVariableNameSliceViolation {
	void m() {
		var myvar = new ArrayList<>();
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
		final Function<String, Integer> converter = new MyFunc<>();
		System.out.println(converter);
	}
}
// === end ===

// === case: diamond_with_final ===
// imports: java.util.LinkedHashSet
class InputPreferVarDiamondWithFinalSliceViolation {
	void m() {
		final var s = new LinkedHashSet<>();
	}
}
// === end ===

// === case: gdx_shaped_array_object_type_args_drop_for_an_int_argument ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGdxShapedArray
class InputPreferVarGdxShapedArrayObjectTypeArgsDropForAnIntArgumentSliceViolation {
	void m(char letter) {
		final var ordered = new ClasspathGdxShapedArray<>(true, 4);
		final var typed = new ClasspathGdxShapedArray<>(true, 4, String.class);
		final var widened = new ClasspathGdxShapedArray<>(letter);
		final var unboxed = new ClasspathGdxShapedArray<>(Integer.valueOf(4));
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
		final var value = cast(new ArrayList<>());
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
		final var cell = new Cell<>(seed);
	}
}
// === end ===

// === case: local_generic_class_diamond ===
class InputPreferVarLocalGenericClassDiamondSliceViolation {
	static class Box<T> {
	}

	void m() {
		final var boxed = new Box<String>();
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

		final var local = new Local<>(4);
	}
}
// === end ===

// === case: object_type_args_drop_for_a_constructor_without_type_variables ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsDropForAConstructorWithoutTypeVariablesSliceViolation {
	void m() {
		final var bounded = new ArrayBlockingQueue<>(4);
		final var fair = new ArrayBlockingQueue<>(4, true);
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
		final var sized =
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
		final var bounded = new ArrayBlockingQueue<>(pick());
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
		final var sized = new ArrayList<>(16);
		final var deque = new ArrayDeque<>(16);
		final var map = new HashMap<>(8);
		final var conditional = new HashMap<>(flag ? 4 : 8);
		final var slots = new AtomicReferenceArray<>(4);
	}
}
// === end ===

// === case: object_type_args_drop_with_nested_commas_in_an_argument ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsDropWithNestedCommasInAnArgumentSliceViolation {
	void m(int n) {
		final var queue = new ArrayBlockingQueue<>(Math.max(1, n), "a,b".isEmpty());
	}
}
// === end ===

// === case: object_type_args_with_arguments_on_the_next_line ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarObjectTypeArgsWithArgumentsOnTheNextLineSliceViolation {
	void m() {
		final var queue = new ArrayBlockingQueue<>
				(4);
	}
}
// === end ===

// === case: qualified_class_and_qualified_object_with_constructor_arguments ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarQualifiedClassAndQualifiedObjectWithConstructorArgumentsSliceViolation {
	void m() {
		final var qualifiedClass = new java.util.concurrent.ArrayBlockingQueue<>(4);
		final var qualifiedObject = new ArrayBlockingQueue<>(4);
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
		final var boxed = new Outer.Box<String>();
		System.out.println(boxed);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond ===
// imports: java.util.List
class InputPreferVarQualifiedNewResolvableDiamondSliceViolation {
	void m() {
		final List<String> names = new java.util.ArrayList<>();
		System.out.println(names);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond_exact ===
class InputPreferVarQualifiedNewResolvableDiamondExactSliceViolation {
	void m() {
		final var names = new java.util.ArrayList<String>();
		System.out.println(names);
	}
}
// === end ===

// === case: raw_declared_type_with_a_diamond_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarRawDeclaredTypeWithADiamondWarnsSliceViolation {
	void m() {
		final List rawDiamond = new ArrayList<>();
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
		final var reference = new AtomicReference<>(seed);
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
		final var fromLeaf = new Linked<>(leaf);
		final var fromShape = new Linked<>(shape, 4);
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
		final var holder = new Holder<>("s");
		final var ranked = new Ranked<>("s");
		final var shadowed = new Shadowed<>("s");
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
		final var box = new Box<>(4);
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
		final var inner = new Inner<>(4);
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
		final var mixed = new Mixed<>("a", "b");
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
		final var slots = new Slots<>(4, "a");
	}
}
// === end ===

// === case: same_file_record_canonical_constructor ===
class InputPreferVarSameFileRecordCanonicalConstructorSliceViolation {
	record Tag<T>(int id) {}

	void m() {
		final var tag = new Tag<>(4);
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
		final var sized = new Sized<>(names);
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
		final var nested = new Outer.Nested<>(4);
	}
}
// === end ===

// === case: two_object_type_args_drop_at_arity_two_and_three ===
// imports: java.util.HashMap
// imports: java.util.concurrent.ConcurrentHashMap
class InputPreferVarTwoObjectTypeArgsDropAtArityTwoAndThreeSliceViolation {
	void m() {
		final var tuned = new HashMap<>(8, 0.5f);
		final var concurrent = new ConcurrentHashMap<>(8, 0.5f, 2);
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
		final var values =
				build();
		System.out.println(values);
	}
}
// === end ===