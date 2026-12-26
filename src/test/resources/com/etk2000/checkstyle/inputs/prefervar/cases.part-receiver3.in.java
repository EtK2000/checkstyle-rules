package com.etk2000.checkstyle.inputs.prefervar;

// === case: receiver_same_file_classpath_supertype_list_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverSameFileClasspathSupertypeListWarnsSliceViolation {
	static class Special extends ArrayList<Integer> {
	}

	static Special create() {
		return new Special();
	}

	void m() {
		final List<Integer> ids = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(ids.remove(1));
	}
}
// === end ===

// === case: receiver_same_file_classpath_supertype_overload_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverSameFileClasspathSupertypeOverloadWarnsSliceViolation {
	static class Special extends ArrayList<Integer> {
	}

	static Special create() {
		return new Special();
	}

	void m() {
		final Collection<Integer> ids = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(ids.remove(1));
	}
}
// === end ===

// === case: receiver_same_file_classpath_supertype_same_simple_name_overload_warns ===
// imports: java.util.Timer
// imports: java.util.TimerTask
class InputPreferVarReceiverSameFileClasspathSupertypeSameSimpleNameOverloadWarnsSliceViolation {
	static class SqlTimer extends Timer {
		void schedule(TimerTask task, java.sql.Date time) {
		}
	}

	static SqlTimer create() {
		return new SqlTimer();
	}

	void m(TimerTask task) {
		final Timer timer = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		timer.schedule(task, new java.sql.Date(0));
	}
}
// === end ===

// === case: receiver_same_file_concrete_overload_of_a_passed_through_type_variable_warns ===
class InputPreferVarReceiverSameFileConcreteOverloadOfAPassedThroughTypeVariableWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Labels<T> extends Box<T> {
		String put(String value) {
			return "Labels";
		}
	}

	static Labels<String> create() {
		return new Labels<>();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_default_method_overload_warns ===
class InputPreferVarReceiverSameFileDefaultMethodOverloadWarnsSliceViolation {
	interface Named {
		default String draw(String value) {
			return "String";
		}
	}

	interface Shape {
		String draw(Object value);
	}

	static class Circle implements Named, Shape {
		@Override
		public String draw(Object value) {
			return "Object";
		}
	}

	static Circle create() {
		return new Circle();
	}

	void m() {
		final Shape shape = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shape.draw("x"));
	}
}
// === end ===

// === case: receiver_same_file_different_arity_warns ===
class InputPreferVarReceiverSameFileDifferentArityWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(Object first, Object second) {
			return "pair";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_erased_override_of_a_chained_method_type_variable_warns ===
class InputPreferVarReceiverSameFileErasedOverrideOfAChainedMethodTypeVariableWarnsSliceViolation {
	static class Base {
		<U extends CharSequence, T extends U> String accept(T value) {
			return "T";
		}
	}

	static class Derived extends Base {
		@Override
		String accept(CharSequence value) {
			return "CharSequence";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.accept("x"));
	}
}
// === end ===

// === case: receiver_same_file_erased_override_of_a_method_type_variable_warns ===
class InputPreferVarReceiverSameFileErasedOverrideOfAMethodTypeVariableWarnsSliceViolation {
	static class Base {
		<T extends CharSequence> String accept(T value) {
			return "T";
		}
	}

	static class Derived extends Base {
		@Override
		String accept(CharSequence value) {
			return "CharSequence";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.accept("x"));
	}
}
// === end ===

// === case: receiver_same_file_generic_override_warns ===
class InputPreferVarReceiverSameFileGenericOverrideWarnsSliceViolation {
	static class Box<T> {
		void put(T value) {
		}
	}

	static class IntBox extends Box<Integer> {
		@Override
		void put(Integer value) {
		}
	}

	static IntBox create() {
		return new IntBox();
	}

	void m() {
		final Box<Integer> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		box.put(1);
	}
}
// === end ===

// === case: receiver_same_file_interface_object_override_warns ===
class InputPreferVarReceiverSameFileInterfaceObjectOverrideWarnsSliceViolation {
	interface Shape {
		String draw(Object value);
	}

	static class Circle implements Shape {
		@Override
		public String draw(Object value) {
			return "Object";
		}

		@Override
		public String toString() {
			return "circle";
		}
	}

	static Circle create() {
		return new Circle();
	}

	void m(Object other) {
		final Shape shape = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shape.toString() + shape.equals(other));
	}
}
// === end ===

// === case: receiver_same_file_interface_overload_warns ===
class InputPreferVarReceiverSameFileInterfaceOverloadWarnsSliceViolation {
	interface Shape {
		String draw(Object value);
	}

	static class Circle implements Shape {
		@Override
		public String draw(Object value) {
			return "Object";
		}

		public String draw(String value) {
			return "String";
		}
	}

	static Circle create() {
		return new Circle();
	}

	void m() {
		final Shape shape = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shape.draw("x"));
	}
}
// === end ===

// === case: receiver_same_file_interface_static_is_not_inherited_warns ===
class InputPreferVarReceiverSameFileInterfaceStaticIsNotInheritedWarnsSliceViolation {
	interface Helper {
		static String use(String value) {
			return "static";
		}
	}

	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base implements Helper {
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_interface_static_on_the_declared_type_is_not_inherited_warns ===
class InputPreferVarReceiverSameFileInterfaceStaticOnTheDeclaredTypeIsNotInheritedWarnsSliceViolation {
	interface Helper {
		static String use(String value) {
			return "static";
		}
	}

	static class Base implements Helper {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_intersection_bound_type_variable_overload_warns ===
class InputPreferVarReceiverSameFileIntersectionBoundTypeVariableOverloadWarnsSliceViolation {
	static class Base {
		String accept(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		<T extends java.lang.CharSequence & Comparable<T>> String accept(T value) {
			return "T";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.accept("x"));
	}
}
// === end ===

// === case: receiver_same_file_method_type_variable_overload_warns ===
class InputPreferVarReceiverSameFileMethodTypeVariableOverloadWarnsSliceViolation {
	static class Base {
		String accept(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		<T extends CharSequence> String accept(T value) {
			return "T";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.accept("x"));
	}
}
// === end ===

// === case: receiver_same_file_method_type_variable_override_warns ===
class InputPreferVarReceiverSameFileMethodTypeVariableOverrideWarnsSliceViolation {
	static class Base {
		<T extends CharSequence> String accept(T value) {
			return "Base";
		}
	}

	static class Derived extends Base {
		@Override
		<T extends CharSequence> String accept(T value) {
			return "Derived";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.accept("x"));
	}
}
// === end ===

// === case: receiver_same_file_new_overload_beside_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileNewOverloadBesideAnUnresolvableSupertypeWarnsSliceViolation {
	interface Shape {
		String draw(Object value);
	}

	static class Circle extends MissingBase implements Shape {
		@Override
		public String draw(Object value) {
			return "Object";
		}

		public String draw(String value) {
			return "String";
		}
	}

	static Circle create() {
		return new Circle();
	}

	void m() {
		final Shape shape = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(shape.draw("x"));
	}
}
// === end ===

// === case: receiver_same_file_new_overload_warns ===
class InputPreferVarReceiverSameFileNewOverloadWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_overload_beside_a_concrete_supertype_argument_warns ===
class InputPreferVarReceiverSameFileOverloadBesideAConcreteSupertypeArgumentWarnsSliceViolation {
	static class Animal {
	}

	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Dog extends Animal {
	}

	static class Kennel extends Box<Animal> {
		String put(Dog value) {
			return "Kennel";
		}
	}

	static Kennel create() {
		return new Kennel();
	}

	void m() {
		final Box<Animal> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(new Dog()));
	}
}
// === end ===

// === case: receiver_same_file_overload_of_a_different_enclosing_type_variable_warns ===
class InputPreferVarReceiverSameFileOverloadOfADifferentEnclosingTypeVariableWarnsSliceViolation<A extends Number, B extends CharSequence> {
	class Base {
		String put(A value) {
			return "Base";
		}
	}

	class Derived extends Base {
		String put(B value) {
			return "Derived";
		}
	}

	Derived create() {
		return new Derived();
	}

	void m() {
		final Base base = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(base.put(null));
	}
}
// === end ===

// === case: receiver_same_file_overload_of_a_shadowing_enclosing_type_variable_warns ===
class InputPreferVarReceiverSameFileOverloadOfAShadowingEnclosingTypeVariableWarnsSliceViolation<A extends Number> {
	class Base {
		String put(A value) {
			return "Base";
		}
	}

	class Middle<A extends CharSequence> {
		class Derived extends Base {
			String put(A value) {
				return "Derived";
			}
		}

		Derived create() {
			return new Derived();
		}

		void m() {
			final Base base = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(base.put(null));
		}
	}
}
// === end ===

// === case: receiver_same_file_overload_of_a_type_variable_array_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileOverloadOfATypeVariableArrayThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T[] values) {
			return "Box";
		}
	}

	static class Tags extends MissingBox {
		String put(String value) {
			return "Tags";
		}
	}

	static Tags create() {
		return new Tags();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_overload_of_an_enclosing_type_variable_parameter_warns ===
class InputPreferVarReceiverSameFileOverloadOfAnEnclosingTypeVariableParameterWarnsSliceViolation<T> {
	class Box {
		String put(T value) {
			return "Box";
		}
	}

	class Labels extends Box {
		String put(String value) {
			return "Labels";
		}
	}

	Labels create() {
		return new Labels();
	}

	void m() {
		final Box box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(null));
	}
}
// === end ===

// === case: receiver_same_file_overload_of_an_enclosing_type_variable_supertype_argument_warns ===
class InputPreferVarReceiverSameFileOverloadOfAnEnclosingTypeVariableSupertypeArgumentWarnsSliceViolation<A extends Number, B extends CharSequence> {
	class Base<T> {
		String put(T value) {
			return "Base";
		}
	}

	class Derived extends Base<A> {
		String put(B value) {
			return "Derived";
		}
	}

	Derived create() {
		return new Derived();
	}

	void m() {
		final Base<A> base = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(base.put(null));
	}
}
// === end ===

// === case: receiver_same_file_overload_on_a_same_file_parameter_type_warns ===
class InputPreferVarReceiverSameFileOverloadOnASameFileParameterTypeWarnsSliceViolation {
	static class Shape {
	}

	static class Circle extends Shape {
	}

	static class Base {
		String use(Shape value) {
			return "Shape";
		}
	}

	static class Derived extends Base {
		String use(Circle value) {
			return "Circle";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use(new Circle()));
	}
}
// === end ===

// === case: receiver_same_file_overload_on_the_declared_type_warns ===
class InputPreferVarReceiverSameFileOverloadOnTheDeclaredTypeWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Leaf extends Middle {
	}

	static class Middle extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Leaf create() {
		return new Leaf();
	}

	void m() {
		final Middle item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_overload_through_a_qualified_inner_supertype_warns ===
class InputPreferVarReceiverSameFileOverloadThroughAQualifiedInnerSupertypeWarnsSliceViolation {
	static class Host extends Outer<String> {
		Sub create() {
			return new Sub(this);
		}

		void m() {
			final Inner<Integer> inner = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(inner.put(null));
		}
	}

	static class Outer<A> {
		class Inner<T> {
			String put(T value) {
				return "Inner";
			}
		}
	}

	static class Sub extends Outer<String>.Inner<Integer> {
		Sub(Outer<String> outer) {
			outer.super();
		}

		String put(String value) {
			return "Sub";
		}
	}
}
// === end ===

// === case: receiver_same_file_overload_with_a_receiver_parameter_warns ===
class InputPreferVarReceiverSameFileOverloadWithAReceiverParameterWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(Derived this, String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_override_of_a_classpath_concrete_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReceiverSameFileOverrideOfAClasspathConcreteArgumentWarnsSliceViolation {
	static class Names extends ArrayList<String> {
		@Override
		public boolean add(String value) {
			return super.add(value);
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

// === case: receiver_same_file_override_of_a_classpath_member_type_parameter_warns ===
class InputPreferVarReceiverSameFileOverrideOfAClasspathMemberTypeParameterWarnsSliceViolation {
	static class QuietThread extends Thread {
		@Override
		public void setUncaughtExceptionHandler(Thread.UncaughtExceptionHandler handler) {
		}
	}

	static QuietThread create() {
		return new QuietThread();
	}

	void m() {
		final Thread thread = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		thread.setUncaughtExceptionHandler(null);
	}
}
// === end ===

// === case: receiver_same_file_override_of_a_same_file_type_argument_warns ===
class InputPreferVarReceiverSameFileOverrideOfASameFileTypeArgumentWarnsSliceViolation {
	static class Animal {
	}

	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Dog extends Animal {
	}

	static class Kennel extends Box<Animal> {
		@Override
		String put(Animal value) {
			return "Kennel";
		}
	}

	static Kennel create() {
		return new Kennel();
	}

	void m() {
		final Box<Animal> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(new Dog()));
	}
}
// === end ===

// === case: receiver_same_file_override_of_an_enclosing_type_variable_supertype_argument_warns ===
class InputPreferVarReceiverSameFileOverrideOfAnEnclosingTypeVariableSupertypeArgumentWarnsSliceViolation<A extends Number, B extends CharSequence> {
	class Base<T> {
		String put(T value) {
			return "Base";
		}
	}

	class Derived extends Base<A> {
		@Override
		String put(A value) {
			return "Derived";
		}
	}

	Derived create() {
		return new Derived();
	}

	void m() {
		final Base<A> base = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(base.put(null));
	}
}
// === end ===

// === case: receiver_same_file_override_of_an_enclosing_type_variable_warns ===
class InputPreferVarReceiverSameFileOverrideOfAnEnclosingTypeVariableWarnsSliceViolation<A extends Number, B extends CharSequence> {
	class Base {
		String put(A value) {
			return "Base";
		}
	}

	class Derived extends Base {
		@Override
		String put(A value) {
			return "Derived";
		}
	}

	Derived create() {
		return new Derived();
	}

	void m() {
		final Base base = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(base.put(null));
	}
}
// === end ===