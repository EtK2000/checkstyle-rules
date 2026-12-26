package com.etk2000.checkstyle.inputs.prefervar;

// === case: overload_selection_unchanged_under_var_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedUnderVarSliceViolation {
	static void take(List<String> values) {
		System.out.println(values);
	}

	static void take(String value) {
		System.out.println(value);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: reassigned_and_passed_to_an_overload_converts ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedAndPassedToAnOverloadConvertsSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = new ArrayList<>();
		take(items);
	}
}
// === end ===

// === case: reassigned_and_passed_to_an_overload_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.LinkedList
class InputPreferVarReassignedAndPassedToAnOverloadOverAWiderDeclarationWarnsSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new LinkedList<>();
		take(items);
	}
}
// === end ===

// === case: same_file_array_narrowing_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileArrayNarrowingOverloadWarnsSliceViolation {
	static class FooStream implements Closeable {
		@Override
		public void close() {
		}
	}

	static FooStream[] create() {
		return new FooStream[0];
	}

	static String take(Closeable[] value) {
		return "Closeables";
	}

	static String take(FooStream[] value) {
		return "FooStreams";
	}

	void m() {
		final Closeable[] value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_constructor_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileConstructorOverloadWarnsSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static class Sink {
		Sink(Closeable value) {
		}

		Sink(Box<?> value) {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(value));
	}
}
// === end ===

// === case: same_file_double_nested_qualified_parameter_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileDoubleNestedQualifiedParameterOverloadWarnsSliceViolation {
	static class Mid {
		static class Deep implements Closeable {
			@Override
			public void close() {
			}
		}
	}

	static Mid.Deep create() {
		return new Mid.Deep();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Mid.Deep value) {
		return "MidDeep";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_enum_type_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileEnumTypeOverloadWarnsSliceViolation {
	enum Mode implements Closeable {
		ON;

		@Override
		public void close() {
		}
	}

	static Mode create() {
		return Mode.ON;
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Mode value) {
		return "Mode";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_generic_declared_type_overload_warns ===
class InputPreferVarSameFileGenericDeclaredTypeOverloadWarnsSliceViolation {
	static class Holder<T> {
	}

	static class Sub<T> extends Holder<T> {
	}

	static Sub<String> create() {
		return new Sub<>();
	}

	static String take(Holder<String> value) {
		return "Holder";
	}

	static String take(Sub<String> value) {
		return "Sub";
	}

	void m() {
		final Holder<String> value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_generic_type_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileGenericTypeOverloadWarnsSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(Box<?> value) {
		return "Box";
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_inner_non_static_class_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileInnerNonStaticClassOverloadWarnsSliceViolation {
	class InnerStream implements Closeable {
		@Override
		public void close() {
		}
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(InnerStream value) {
		return "InnerStream";
	}

	InnerStream create() {
		return new InnerStream();
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_local_class_constructor_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingLocalClassConstructorOverloadWarnsSliceViolation {
	void m(boolean flag) {
		class LocalStream implements Closeable {
			@Override
			public void close() {
			}
		}

		class LocalSink {
			LocalSink(Closeable value) {
			}

			LocalSink(LocalStream value) {
			}
		}

		final Closeable value = flag ? new LocalStream() : new LocalStream(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new LocalSink(value));
	}
}
// === end ===

// === case: same_file_narrowing_nested_class_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingNestedClassOverloadWarnsSliceViolation {
	static class FooStream implements Closeable {
		@Override
		public void close() {
		}
	}

	static FooStream create() {
		return new FooStream();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(FooStream value) {
		return "FooStream";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_top_level_class_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingTopLevelClassOverloadWarnsSliceViolation {
	static InputPreferVarSameFileTopLevelStream create() {
		return new InputPreferVarSameFileTopLevelStream();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(InputPreferVarSameFileTopLevelStream value) {
		return "InputPreferVarSameFileTopLevelStream";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}

class InputPreferVarSameFileTopLevelStream implements Closeable {
	@Override
	public void close() {
	}
}
// === end ===

// === case: same_file_narrowing_via_extends_overload_warns ===
class InputPreferVarSameFileNarrowingViaExtendsOverloadWarnsSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived create() {
		return new Derived();
	}

	static String take(Base value) {
		return "Base";
	}

	static String take(Derived value) {
		return "Derived";
	}

	void m() {
		final Base value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_via_interface_extends_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingViaInterfaceExtendsOverloadWarnsSliceViolation {
	interface Lockable extends Closeable {
	}

	static class LockImpl implements Lockable {
		@Override
		public void close() {
		}
	}

	static LockImpl create() {
		return new LockImpl();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Lockable value) {
		return "Lockable";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_via_interface_overload_warns ===
class InputPreferVarSameFileNarrowingViaInterfaceOverloadWarnsSliceViolation {
	interface Shape {
	}

	static class Circle implements Shape {
	}

	static Circle create() {
		return new Circle();
	}

	static String take(Circle value) {
		return "Circle";
	}

	static String take(Shape value) {
		return "Shape";
	}

	void m() {
		final Shape value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_via_transitive_supertype_overload_warns ===
class InputPreferVarSameFileNarrowingViaTransitiveSupertypeOverloadWarnsSliceViolation {
	interface Shape {
	}

	static class Leaf extends Middle {
	}

	static class Middle implements Shape {
	}

	static Leaf create() {
		return new Leaf();
	}

	static String take(Middle value) {
		return "Middle";
	}

	static String take(Shape value) {
		return "Shape";
	}

	void m() {
		final Shape value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_record_type_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileRecordTypeOverloadWarnsSliceViolation {
	record Handle(int id) implements Closeable {
		@Override
		public void close() {
		}
	}

	static Handle create() {
		return new Handle(1);
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Handle value) {
		return "Handle";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_sealed_interface_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileSealedInterfaceOverloadWarnsSliceViolation {
	sealed interface Res extends Closeable permits ResImpl {
	}

	static final class ResImpl implements Res {
		@Override
		public void close() {
		}
	}

	static ResImpl create() {
		return new ResImpl();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Res value) {
		return "Res";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_type_extending_a_classpath_type_overload_warns ===
// imports: java.io.BufferedReader
// imports: java.io.StringReader
class InputPreferVarSameFileTypeExtendingAClasspathTypeOverloadWarnsSliceViolation {
	static class MyReader extends BufferedReader {
		MyReader() {
			super(new StringReader(""));
		}
	}

	static MyReader create() {
		return new MyReader();
	}

	static String take(BufferedReader value) {
		return "BufferedReader";
	}

	static String take(MyReader value) {
		return "MyReader";
	}

	void m() {
		final BufferedReader value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_type_shadowing_a_classpath_name_overload_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileTypeShadowingAClasspathNameOverloadWarnsSliceViolation {
	static class BufferedReader implements Closeable {
		@Override
		public void close() {
		}
	}

	static BufferedReader create() {
		return new BufferedReader();
	}

	static String take(BufferedReader value) {
		return "BufferedReader";
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: try_resource_constructor_overload_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceConstructorOverloadWarnsSliceViolation {
	static class Sink {
		Sink(BufferedReader reader) {
		}

		Sink(Closeable closeable) {
		}
	}

	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(new Sink(c));
		}
	}
}
// === end ===

// === case: try_resource_overload_selection_changes_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceOverloadSelectionChangesWarnsSliceViolation {
	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	static String use(BufferedReader reader) {
		return "reader";
	}

	static String use(Closeable closeable) {
		return "closeable";
	}

	void m() throws IOException {
		try (Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_resource_overload_selection_ignores_a_different_arity_still_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceOverloadSelectionIgnoresADifferentAritySliceViolation {
	static String describe(Closeable closeable) {
		return "closeable";
	}

	static String describe(BufferedReader reader, int limit) {
		return "reader";
	}

	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(describe(c));
		}
	}
}
// === end ===

// === case: try_resource_overload_selection_through_a_ternary_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceOverloadSelectionThroughATernaryWarnsSliceViolation {
	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	static String use(BufferedReader reader) {
		return "reader";
	}

	static String use(Closeable closeable) {
		return "closeable";
	}

	void m(boolean flag) throws IOException {
		try (Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(use(flag ? c : null));
		}
	}
}
// === end ===

// === case: try_resource_overload_selection_unchanged_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceOverloadSelectionUnchangedWarnsSliceViolation {
	static String describe(Closeable closeable) {
		return "closeable";
	}

	static String describe(String text) {
		return text;
	}

	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(describe(c));
		}
	}
}
// === end ===