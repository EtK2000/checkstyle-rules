package com.etk2000.checkstyle.inputs.prefervar;

// === case: receiver_same_file_override_of_an_inherited_member_type_parameter_warns ===
class InputPreferVarReceiverSameFileOverrideOfAnInheritedMemberTypeParameterWarnsSliceViolation {
	static class QuietThread extends Thread {
		@Override
		public void setUncaughtExceptionHandler(UncaughtExceptionHandler handler) {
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

// === case: receiver_same_file_override_spelled_qualified_warns ===
// imports: java.util.Date
class InputPreferVarReceiverSameFileOverrideSpelledQualifiedWarnsSliceViolation {
	static class Store {
		String put(Date value) {
			return "Store";
		}
	}

	static class TimedStore extends Store {
		@Override
		String put(java.util.Date value) {
			return "TimedStore";
		}
	}

	static TimedStore create() {
		return new TimedStore();
	}

	void m() {
		final Store store = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(store.put(new Date()));
	}
}
// === end ===

// === case: receiver_same_file_override_through_a_qualified_inner_supertype_warns ===
class InputPreferVarReceiverSameFileOverrideThroughAQualifiedInnerSupertypeWarnsSliceViolation {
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

		@Override
		String put(Integer value) {
			return "Sub";
		}
	}
}
// === end ===

// === case: receiver_same_file_override_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileOverrideThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Labels extends MissingBox {
		String put(String value) {
			return "Labels";
		}
	}

	static Labels create() {
		return new Labels();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_override_warns ===
class InputPreferVarReceiverSameFileOverrideWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		@Override
		String use(Object value) {
			return "Object";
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

// === case: receiver_same_file_override_with_a_receiver_parameter_warns ===
class InputPreferVarReceiverSameFileOverrideWithAReceiverParameterWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		@Override
		String use(Derived this, Object value) {
			return "Derived";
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

// === case: receiver_same_file_primitive_array_overload_of_a_type_variable_array_warns ===
class InputPreferVarReceiverSameFilePrimitiveArrayOverloadOfATypeVariableArrayWarnsSliceViolation {
	static class Box<T> {
		String put(T[] values) {
			return "T[]";
		}
	}

	static class IntBox extends Box<Integer> {
		String put(int[] values) {
			return "int[]";
		}
	}

	static IntBox create() {
		return new IntBox();
	}

	void m() {
		final Box<Integer> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(null));
	}
}
// === end ===

// === case: receiver_same_file_primitive_overload_of_a_generic_warns ===
class InputPreferVarReceiverSameFilePrimitiveOverloadOfAGenericWarnsSliceViolation {
	static class Box<T> {
		void put(T value) {
		}
	}

	static class IntBox extends Box<Integer> {
		void put(int value) {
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

// === case: receiver_same_file_primitive_overload_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFilePrimitiveOverloadThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers extends MissingBox {
		String put(int value) {
			return "Numbers";
		}
	}

	static Numbers create() {
		return new Numbers();
	}

	void m() {
		final Box<Integer> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(5));
	}
}
// === end ===

// === case: receiver_same_file_record_override_of_a_generic_interface_warns ===
class InputPreferVarReceiverSameFileRecordOverrideOfAGenericInterfaceWarnsSliceViolation {
	interface Sink<T> {
		String put(T value);
	}

	record Labels(String name) implements Sink<String> {
		@Override
		public String put(String value) {
			return name;
		}
	}

	static Labels create() {
		return new Labels("x");
	}

	void m() {
		final Sink<String> sink = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(sink.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_same_simple_name_overload_warns ===
class InputPreferVarReceiverSameFileSameSimpleNameOverloadWarnsSliceViolation {
	static class Store {
		String put(java.util.Date value) {
			return "util";
		}
	}

	static class SqlStore extends Store {
		String put(java.sql.Date value) {
			return "sql";
		}
	}

	static SqlStore create() {
		return new SqlStore();
	}

	void m() {
		final Store store = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(store.put(new java.sql.Date(0)));
	}
}
// === end ===

// === case: receiver_same_file_static_hiding_warns ===
class InputPreferVarReceiverSameFileStaticHidingWarnsSliceViolation {
	static class Base {
		static String tag() {
			return "base";
		}
	}

	static class Derived extends Base {
		static String tag() {
			return "derived";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.tag());
	}
}
// === end ===

// === case: receiver_same_file_static_new_overload_warns ===
class InputPreferVarReceiverSameFileStaticNewOverloadWarnsSliceViolation {
	static class Base {
		static String tag(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		static String tag(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.tag("x"));
	}
}
// === end ===

// === case: receiver_same_file_static_not_hidden_warns ===
class InputPreferVarReceiverSameFileStaticNotHiddenWarnsSliceViolation {
	static class Base {
		static String tag() {
			return "base";
		}
	}

	static class Derived extends Base {
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.tag());
	}
}
// === end ===

// === case: receiver_same_file_transitive_overload_warns ===
class InputPreferVarReceiverSameFileTransitiveOverloadWarnsSliceViolation {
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
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_same_file_type_variable_array_overload_of_a_concrete_array_argument_warns ===
class InputPreferVarReceiverSameFileTypeVariableArrayOverloadOfAConcreteArrayArgumentWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers<E extends Number> extends Values {
		String put(E[] values) {
			return "Numbers";
		}
	}

	static class Values extends Box<Object[]> {
	}

	static Numbers<Integer> create() {
		return new Numbers<>();
	}

	void m() {
		final Values values = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(values.put(new Integer[0]));
	}
}
// === end ===

// === case: receiver_same_file_type_variable_array_overload_warns ===
class InputPreferVarReceiverSameFileTypeVariableArrayOverloadWarnsSliceViolation {
	static class Box<T> {
		String put(T[] values) {
			return "T[]";
		}
	}

	static class StringBox extends Box<String> {
		String put(String value) {
			return "String";
		}
	}

	static StringBox create() {
		return new StringBox();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(null));
	}
}
// === end ===

// === case: receiver_same_file_type_variable_overload_beside_a_concrete_supertype_argument_warns ===
class InputPreferVarReceiverSameFileTypeVariableOverloadBesideAConcreteSupertypeArgumentWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Numbers<E extends Number> extends Box<Integer> {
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

// === case: receiver_same_file_type_variable_overload_beside_another_passed_through_type_variable_warns ===
class InputPreferVarReceiverSameFileTypeVariableOverloadBesideAnotherPassedThroughTypeVariableWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Pair<A extends Number, B> extends Box<B> {
		String put(A value) {
			return "Pair";
		}
	}

	static Pair<Integer, String> create() {
		return new Pair<>();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put(null));
	}
}
// === end ===

// === case: receiver_same_file_type_variable_overload_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileTypeVariableOverloadThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived<T extends CharSequence> extends MissingBase {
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

// === case: receiver_same_file_type_variable_override_through_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileTypeVariableOverrideThroughAnUnresolvableSupertypeWarnsSliceViolation {
	static class Box<T> {
		String put(T value) {
			return "Box";
		}
	}

	static class Values<T> extends MissingBox<T> {
		String put(T value) {
			return "Values";
		}
	}

	static Values<String> create() {
		return new Values<>();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_unresolvable_parameter_type_override_warns ===
class InputPreferVarReceiverSameFileUnresolvableParameterTypeOverrideWarnsSliceViolation {
	static class Base {
		String use(Missing value) {
			return "Base";
		}
	}

	static class Derived extends Base {
		@Override
		String use(Missing value) {
			return "Derived";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item.use(null));
	}
}
// === end ===

// === case: receiver_same_file_unresolvable_supertype_warns ===
class InputPreferVarReceiverSameFileUnresolvableSupertypeWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base implements MissingType {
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

// === case: receiver_same_file_varargs_minimum_arity_warns ===
class InputPreferVarReceiverSameFileVarargsMinimumArityWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(Object first, Object second, Object... rest) {
			return "varargs";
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

// === case: receiver_same_file_varargs_overload_warns ===
class InputPreferVarReceiverSameFileVarargsOverloadWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(Object... values) {
			return "varargs";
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

// === case: receiver_same_file_varargs_override_of_a_type_variable_warns ===
class InputPreferVarReceiverSameFileVarargsOverrideOfATypeVariableWarnsSliceViolation {
	static class Box<T> {
		String put(T... values) {
			return "T...";
		}
	}

	static class StringBox extends Box<String> {
		@Override
		String put(String... values) {
			return "String...";
		}
	}

	static StringBox create() {
		return new StringBox();
	}

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.put("x"));
	}
}
// === end ===

// === case: receiver_same_file_zero_parameter_overload_of_a_generic_warns ===
class InputPreferVarReceiverSameFileZeroParameterOverloadOfAGenericWarnsSliceViolation {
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

	void m() {
		final Box<String> box = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(box.take("x"));
	}
}
// === end ===

// === case: receiver_shared_arity_overloads_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverSharedArityOverloadsWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(ids.toArray(Integer[]::new));
	}
}
// === end ===

// === case: receiver_through_a_call_result_warns ===
// imports: java.util.Objects
class InputPreferVarReceiverThroughACallResultWarnsSliceViolation {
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
		System.out.println(Objects.requireNonNull(item).use("x"));
	}
}
// === end ===

// === case: receiver_through_a_ternary_warns ===
class InputPreferVarReceiverThroughATernaryWarnsSliceViolation {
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

	void m(boolean flag) {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println((flag ? item : item).use("x"));
	}
}
// === end ===

// === case: receiver_through_a_ternary_without_overloads_warns ===
class InputPreferVarReceiverThroughATernaryWithoutOverloadsWarnsSliceViolation {
	static class Base {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		@Override
		String use(Object value) {
			return "Derived";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m(boolean flag) {
		final Base item = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println((flag ? item : item).use("x"));
	}
}
// === end ===

// === case: try_resource_receiver_new_overload_warns ===
class InputPreferVarTryResourceReceiverNewOverloadWarnsSliceViolation {
	static class Res implements AutoCloseable {
		@Override
		public void close() {
		}

		String use(Object value) {
			return "Object";
		}
	}

	static class SpecialRes extends Res {
		String use(String value) {
			return "String";
		}
	}

	static SpecialRes create() {
		return new SpecialRes();
	}

	void m() {
		try (Res resource = create()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(resource.use("x"));
		}
	}
}
// === end ===

// === case: try_resource_receiver_override_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceReceiverOverrideWarnsSliceViolation {
	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable reader = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			reader.close();
		}
	}
}
// === end ===

// === case: try_with_resources_body_call_on_resource_receiver ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryWithResourcesBodyCallOnResourceReceiverSliceViolation {
	void m(byte[] data) throws Exception {
		try (var in = new ByteArrayInputStream(data)) {
			final byte[] all = in.readAllBytes(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(all.length);
		}
	}
}
// === end ===