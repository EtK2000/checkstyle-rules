package com.etk2000.checkstyle.inputs.prefervar;

// === case: receiver_field_hiding_then_call_warns ===
class InputPreferVarReceiverFieldHidingThenCallWarnsSliceViolation {
	static class Base {
		String name = "base";
	}

	static class Derived extends Base {
		String name = "derived";
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.name.length());
	}
}
// === end ===

// === case: receiver_field_hiding_through_a_chained_call_warns ===
class InputPreferVarReceiverFieldHidingThroughAChainedCallWarnsSliceViolation {
	static class Base {
		String name = "base";

		Base self() {
			return this;
		}
	}

	static class Derived extends Base {
		String name = "derived";

		@Override
		Derived self() {
			return this;
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.self().name);
	}
}
// === end ===

// === case: receiver_field_hiding_warns ===
class InputPreferVarReceiverFieldHidingWarnsSliceViolation {
	static class Base {
		String name = "base";
	}

	static class Derived extends Base {
		String name = "derived";
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.name);
	}
}
// === end ===

// === case: receiver_field_not_hidden_warns ===
class InputPreferVarReceiverFieldNotHiddenWarnsSliceViolation {
	static class Base {
		String name = "base";
	}

	static class Derived extends Base {
		String label = "derived";
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.name);
	}
}
// === end ===

// === case: receiver_for_init_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverForInitWarnsSliceViolation {
	void m() {
		for (Collection<Integer> ids = new ArrayList<>(); ids.remove(1); ) // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(ids);
	}
}
// === end ===

// === case: receiver_in_a_lambda_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverInALambdaWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Runnable task = () -> ids.remove(1);
		task.run();
	}
}
// === end ===

// === case: receiver_interface_constant_hiding_warns ===
class InputPreferVarReceiverInterfaceConstantHidingWarnsSliceViolation {
	interface Shape {
		int SIZE = 1;
	}

	static class Circle implements Shape {
		static final int SIZE = 2;
	}

	static Circle create() {
		return new Circle();
	}

	void m() {
		final Shape shape = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shape.SIZE);
	}
}
// === end ===

// === case: receiver_list_remove_int_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverListRemoveIntWarnsSliceViolation {
	void m() {
		final List<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(ids.remove(1));
	}
}
// === end ===

// === case: receiver_method_reference_cast_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.IntFunction
class InputPreferVarReceiverMethodReferenceCastWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final IntFunction<Object> remover = ((Collection<Integer>) ids)::remove;
		System.out.println(remover.apply(1));
	}
}
// === end ===

// === case: receiver_method_reference_class_type_variable_overload_warns ===
// imports: java.util.function.Function
class InputPreferVarReceiverMethodReferenceClassTypeVariableOverloadWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived<T extends CharSequence> extends Base {
		String use(T value) {
			return "T";
		}
	}

	static Derived<String> create() {
		return new Derived<>();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Function<String, String> use = item::use;
		System.out.println(use.apply("x"));
	}
}
// === end ===

// === case: receiver_method_reference_new_overload_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.IntFunction
class InputPreferVarReceiverMethodReferenceNewOverloadWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final IntFunction<Object> remover = ids::remove;
		System.out.println(remover.apply(1));
	}
}
// === end ===

// === case: receiver_method_reference_on_a_chained_call_warns ===
// imports: java.util.function.Function
class InputPreferVarReceiverMethodReferenceOnAChainedCallWarnsSliceViolation {
	static class Base {
		Base self() {
			return this;
		}

		String take(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		@Override
		Derived self() {
			return this;
		}

		String take(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Function<String, String> take = item.self()::take;
		System.out.println(take.apply("x"));
	}
}
// === end ===

// === case: receiver_method_reference_parenthesized_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.IntFunction
class InputPreferVarReceiverMethodReferenceParenthesizedWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final IntFunction<Object> remover = (ids)::remove;
		System.out.println(remover.apply(1));
	}
}
// === end ===

// === case: receiver_method_reference_parenthesized_without_overloads_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.Supplier
class InputPreferVarReceiverMethodReferenceParenthesizedWithoutOverloadsWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Supplier<Integer> size = (ids)::size;
		System.out.println(size.get());
	}
}
// === end ===

// === case: receiver_method_reference_with_type_arguments_warns ===
// imports: java.util.function.Function
class InputPreferVarReceiverMethodReferenceWithTypeArgumentsWarnsSliceViolation {
	static class Base {
		String accept(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		<T> String accept(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Function<String, String> accept = item::<String>accept;
		System.out.println(accept.apply("x"));
	}
}
// === end ===

// === case: receiver_method_reference_without_overloads_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.Supplier
class InputPreferVarReceiverMethodReferenceWithoutOverloadsWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Supplier<Integer> size = ids::size;
		System.out.println(size.get());
	}
}
// === end ===

// === case: receiver_method_reference_zero_parameter_overload_of_a_generic_warns ===
// imports: java.util.function.Consumer
// imports: java.util.function.Supplier
class InputPreferVarReceiverMethodReferenceZeroParameterOverloadOfAGenericWarnsSliceViolation {
	static class Box<T> {
		String take(T value) {
			return "T";
		}
	}

	static class Sub extends Box<String> {
		String take() {
			return "none";
		}
	}

	static Sub create() {
		return new Sub();
	}

	static void run(Consumer<String> action) {
		action.accept("x");
	}

	static void run(Supplier<String> action) {
		System.out.println(action.get());
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		run(box::take);
	}
}
// === end ===

// === case: receiver_object_methods_on_an_interface_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverObjectMethodsOnAnInterfaceWarnsSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items.toString() + items.getClass());
	}
}
// === end ===

// === case: receiver_parenthesized_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverParenthesizedWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println((ids).remove(1));
	}
}
// === end ===

// === case: receiver_same_file_array_override_of_a_type_variable_array_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileArrayOverrideOfATypeVariableArrayThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T[] values) {
			return "Box";
		}
	}

	static class Labels extends MissingBox {
		String put(String[] values) {
			return "Labels";
		}
	}

	static Labels create() {
		return new Labels();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(new String[0]));
	}
}
// === end ===

// === case: receiver_same_file_array_override_of_a_type_variable_warns ===
class InputPreferVarReceiverSameFileArrayOverrideOfATypeVariableWarnsSliceViolation {
	static class Box<T> {
		String put(T[] values) {
			return "T[]";
		}
	}

	static class StringBox extends Box<String> {
		@Override
		String put(String[] values) {
			return "String[]";
		}
	}

	static StringBox create() {
		return new StringBox();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(new String[0]));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_of_a_classpath_concrete_argument_warns ===
// imports: java.util.ArrayList
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadOfAClasspathConcreteArgumentWarnsSliceViolation {
	static class Numbers<E extends Number> extends Values {
		public boolean add(E value) {
			return true;
		}
	}

	static class Values extends ArrayList<Object> {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.add(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_of_a_concrete_supertype_argument_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadOfAConcreteSupertypeArgumentWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers<E extends Number> extends Values {
		String put(E value) {
			return "Numbers";
		}
	}

	static class Values extends Box<Object> {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_of_a_qualified_supertype_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadOfAQualifiedSupertypeWarnsSliceViolation {
	static class Numbers<E extends Number> extends Values {
		String put(E value) {
			return "Numbers";
		}
	}

	static class Outer {
		static class Box<T> {
			String put(T value) {
				return "Box";
			}
		}
	}

	static class Values extends Outer.Box<Object> {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_of_a_raw_classpath_supertype_warns ===
// imports: java.util.ArrayList
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadOfARawClasspathSupertypeWarnsSliceViolation {
	static class Numbers<E extends Number> extends Values {
		public boolean add(E value) {
			return true;
		}
	}

	static class Values extends ArrayList {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.add(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_of_a_raw_supertype_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadOfARawSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers<E extends Number> extends Values {
		String put(E value) {
			return "Numbers";
		}
	}

	static class Values extends Box {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_through_a_generic_middle_class_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadThroughAGenericMiddleClassWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Middle<U> extends Box<U> {
	}

	static class Numbers<E extends Number> extends Values {
		String put(E value) {
			return "Numbers";
		}
	}

	static class Values extends Middle<Object> {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_overload_through_an_implements_clause_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverloadThroughAnImplementsClauseWarnsSliceViolation {
	interface Sink<T> {
		String put(T value);
	}

	abstract static class Numbers<E extends Number> extends Values {
		String put(E value) {
			return "Numbers";
		}
	}

	abstract static class Values implements Runnable, Sink<Object> {
		@Override
		public void run() {
		}
	}

	static Numbers<Integer> create() {
		return null;
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_override_of_a_classpath_generic_through_a_middle_class_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverSameFileBoundedTypeVariableOverrideOfAClasspathGenericThroughAMiddleClassWarnsSliceViolation {
	static class Middle<U> extends ArrayList<U> {
	}

	static class Numbers<E extends Number> extends Middle<E> {
		@Override
		public boolean add(E value) {
			return super.add(value);
		}
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final List<Integer> numbers = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(numbers.add(5));
	}
}
// === end ===

// === case: receiver_same_file_bounded_type_variable_override_warns ===
class InputPreferVarReceiverSameFileBoundedTypeVariableOverrideWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers<E extends Number> extends Box<E> {
		@Override
		String put(E value) {
			return "Numbers";
		}
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Box<Integer> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(5));
	}
}
// === end ===

// === case: receiver_same_file_class_type_variable_array_overload_warns ===
class InputPreferVarReceiverSameFileClassTypeVariableArrayOverloadWarnsSliceViolation {
	static class Base {
		String use(Object[] values) {
			return "Object[]";
		}
	}

	static class Derived<T extends CharSequence> extends Base {
		String use(T[] values) {
			return "T[]";
		}
	}

	static Derived<String> create() {
		return new Derived<>();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use(new String[0]));
	}
}
// === end ===

// === case: receiver_same_file_class_type_variable_overload_of_a_classpath_method_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverSameFileClassTypeVariableOverloadOfAClasspathMethodWarnsSliceViolation {
	static class Tags<T extends CharSequence> extends ArrayList<String> {
		public boolean remove(T value) {
			return false;
		}
	}

	static Tags<String> create() {
		return new Tags<>();
	}

	void m() {
		final Collection<String> tags = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(tags.remove("x"));
	}
}
// === end ===

// === case: receiver_same_file_class_type_variable_overload_warns ===
class InputPreferVarReceiverSameFileClassTypeVariableOverloadWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived<T extends CharSequence> extends Base {
		String use(T value) {
			return "T";
		}
	}

	static Derived<String> create() {
		return new Derived<>();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_class_type_variable_override_of_a_classpath_generic_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverSameFileClassTypeVariableOverrideOfAClasspathGenericWarnsSliceViolation {
	static class Names<T> extends ArrayList<T> {
		@Override
		public boolean add(T value) {
			return super.add(value);
		}
	}

	static Names<String> create() {
		return new Names<>();
	}

	void m() {
		final List<String> names = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names.add("x"));
	}
}
// === end ===

// === case: receiver_same_file_class_type_variable_override_warns ===
class InputPreferVarReceiverSameFileClassTypeVariableOverrideWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class SubBox<T> extends Box<T> {
		@Override
		String put(T value) {
			return "SubBox";
		}
	}

	static SubBox<String> create() {
		return new SubBox<>();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_classpath_implementation_of_a_same_file_generic_warns ===
// imports: java.util.ArrayList
class InputPreferVarReceiverSameFileClasspathImplementationOfASameFileGenericWarnsSliceViolation {
	interface Sink<T> {
		boolean add(T value);
	}

	static class Names extends ArrayList<String> implements Sink<String> {
	}

	static Names create() {
		return new Names();
	}

	void m() {
		final Sink<String> names = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names.add("x"));
	}
}
// === end ===

// === case: receiver_same_file_classpath_interface_static_is_not_inherited_warns ===
// imports: java.util.Comparator
class InputPreferVarReceiverSameFileClasspathInterfaceStaticIsNotInheritedWarnsSliceViolation {
	static class Base {
		String nullsFirst(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base implements Comparator<String> {
		@Override
		public int compare(String left, String right) {
			return 0;
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.nullsFirst(null));
	}
}
// === end ===

// === case: receiver_same_file_classpath_override_through_an_unresolvable_supertype_warns ===
// imports: java.util.List
class InputPreferVarReceiverSameFileClasspathOverrideThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Names extends MissingList {
		public boolean add(String value) {
			return true;
		}
	}

	static Names create() {
		return new Names();
	}

	void m() {
		final List<String> names = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names.add("x"));
	}
}
// === end ===