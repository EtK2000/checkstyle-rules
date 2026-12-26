package com.etk2000.checkstyle.inputs.prefervar;

// === case: narrowing_resource_factory_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarNarrowingResourceFactoryWarnsSliceViolation {
	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable reader = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(reader);
		}
	}
}
// === end ===

// === case: super_field_try_resource ===
// imports: java.io.IOException
// imports: java.io.Reader
class InputPreferVarSuperFieldTryResourceBase {
	Reader reader;
}

class InputPreferVarSuperFieldTryResourceSliceViolation extends InputPreferVarSuperFieldTryResourceBase {
	void m() throws IOException {
		try (Reader open = super.reader) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(open);
		}
	}
}
// === end ===

// === case: try_existing_variable_narrowing_local_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryExistingVariableNarrowingLocalWarnsSliceViolation {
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
		final Closeable existing = openReader(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		try (existing) {
			System.out.println(use(existing));
		}
	}
}
// === end ===

// === case: try_resource_annotated_qualified_generic_type_converts ===
class InputPreferVarTryResourceAnnotatedQualifiedGenericTypeConvertsSliceViolation {
	@interface Marker {
	}

	static class Outer {
		static final class Res<T> implements AutoCloseable {
			@Override
			public void close() {
			}
		}
	}

	void m() {
		try (@Marker Outer.Res<String> res = new Outer.Res<>()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(res);
		}
	}
}
// === end ===

// === case: try_resource_annotated_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceAnnotatedWarnsSliceViolation {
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
		try (@Deprecated Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_resource_both_of_two_narrow_warn ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceBothOfTwoNarrowWarnSliceViolation {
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
		try (Closeable a = openReader(); Closeable b = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type. // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(use(a) + use(b));
		}
	}
}
// === end ===

// === case: try_resource_call_on_a_declared_variable_converts ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceCallOnADeclaredVariableConvertsSliceViolation {
	static class Holder {
		BufferedReader open() {
			return new BufferedReader(new StringReader(""));
		}
	}

	static Holder holder = new Holder();

	void m() throws IOException {
		try (BufferedReader reader = holder.open()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(reader.read());
		}
	}
}
// === end ===

// === case: try_resource_call_on_a_variable_of_an_imported_unloadable_class_is_not_resolvable ===
// imports: com.example.Registry
// imports: java.io.BufferedReader
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceCallOnAVariableOfAnImportedUnloadableClassIsNotResolvableSliceViolation {
	void m(Registry registry) throws IOException {
		try (BufferedReader reader = registry.open()) {
			System.out.println(reader.read());
		}
		try (BufferedReader other = new BufferedReader(new StringReader(""))) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(other.read());
		}
	}
}
// === end ===

// === case: try_resource_first_of_two_narrows_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceFirstOfTwoNarrowsWarnsSliceViolation {
	static class Wrapper implements Closeable {
		Wrapper(Closeable inner) {
		}

		@Override
		public void close() {
		}
	}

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
		try (Closeable a = openReader(); Wrapper b = new Wrapper(null)) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type. // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(use(a) + b);
		}
	}
}
// === end ===

// === case: try_resource_imported_classpath_call_converts ===
// imports: java.io.IOException
// imports: java.io.InputStream
// imports: java.nio.file.Files
// imports: java.nio.file.Path
class InputPreferVarTryResourceImportedClasspathCallConvertsSliceViolation {
	static Path path;

	void m() throws IOException {
		try (InputStream in = Files.newInputStream(path)) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_resource_initializer_reading_a_field_a_later_resource_shadows_warns ===
class InputPreferVarTryResourceInitializerReadingAFieldALaterResourceShadowsWarnsSliceViolation {
	static class Field {
		Sub open() {
			return new Sub();
		}
	}

	static class Opener implements AutoCloseable {
		@Override
		public void close() {
		}

		Res open() {
			return new Res();
		}
	}

	static class Res implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	static class Sub extends Res {
	}

	Field source;

	void earlier() {
		try (Opener source = new Opener(); Res second = source.open()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type. // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(second);
		}
	}

	void later() {
		try (Res first = source.open(); Opener source = new Opener()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type. // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(first);
		}
	}
}
// === end ===

// === case: try_resource_inside_a_field_initializer_lambda_converts ===
// imports: java.util.Scanner
class InputPreferVarTryResourceInsideAFieldInitializerLambdaConvertsSliceViolation {
	final Runnable task = () -> {
		try (Scanner scanner = new Scanner("a")) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(scanner.next());
		}
	};
}
// === end ===

// === case: try_resource_inside_a_multi_variable_local_initializer_converts ===
class InputPreferVarTryResourceInsideAMultiVariableLocalInitializerConvertsSliceViolation {
	static final class Pair<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m() {
		final Runnable first = () -> { // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			try (Pair<String, Integer> pair = new Pair<>()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
				System.out.println(pair);
			}
		}, second = first;
		second.run();
	}
}
// === end ===

// === case: try_resource_inside_a_primitive_local_initializer_converts ===
// imports: java.util.Scanner
// imports: java.util.function.IntSupplier
class InputPreferVarTryResourceInsideAPrimitiveLocalInitializerConvertsSliceViolation {
	static int measure(IntSupplier supplier) {
		return supplier.getAsInt();
	}

	void m() {
		final int length = measure(() -> { // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			try (Scanner scanner = new Scanner("a")) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
				return scanner.next().length();
			}
		});
		System.out.println(length);
	}
}
// === end ===

// === case: try_resource_inside_a_wrapped_explicit_array_initializer_converts ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
// imports: java.util.Scanner
class InputPreferVarTryResourceInsideAWrappedExplicitArrayInitializerConvertsSliceViolation {
	void m() {
		final Runnable[] tasks = // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				new Runnable[]{() -> {
					try (Scanner scanner = new Scanner("a")) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
						System.out.println(scanner.next());
					}
				}};
		System.out.println(tasks.length);
	}
}
// === end ===

// === case: try_resource_inside_a_wrapped_reference_local_initializer_converts ===
class InputPreferVarTryResourceInsideAWrappedReferenceLocalInitializerConvertsSliceViolation {
	static final class Pair<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	static <T> T wrap(T value) {
		return value;
	}

	void m() {
		final Runnable task = wrap(() -> {
			try (Pair<String, Integer> pair = new Pair<>()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
				System.out.println(pair);
			}
		});
		task.run();
	}
}
// === end ===

// === case: try_resource_join_exactly_at_line_budget ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryResourceJoinExactlyAtLineBudgetSliceViolation {
	void m() throws Exception {
		try (
				@SuppressWarnings("aLongSuppressionTokenNameUsedToFills")
				ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_resource_join_over_line_budget_falls_back ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryResourceJoinOverLineBudgetFallsBackSliceViolation {
	void m() throws Exception {
		try (
				@SuppressWarnings("aLongSuppressionTokenNameUsedToFillIt")
				ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_resource_narrowing_to_a_same_file_type_warns ===
// imports: java.io.Closeable
// imports: java.io.IOException
class InputPreferVarTryResourceNarrowingToASameFileTypeWarnsSliceViolation {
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

	void m() throws IOException {
		try (Closeable value = create()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(take(value));
		}
	}
}
// === end ===

// === case: try_resource_qualified_classpath_call_converts ===
// imports: java.io.IOException
// imports: java.io.InputStream
// imports: java.nio.file.Path
class InputPreferVarTryResourceQualifiedClasspathCallConvertsSliceViolation {
	static Path path;

	void m() throws IOException {
		try (InputStream in = java.nio.file.Files.newInputStream(path)) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_resource_qualified_type_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceQualifiedTypeWarnsSliceViolation {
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
		try (java.io.Closeable c = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_resource_referenced_by_a_later_resource_constructor_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceReferencedByALaterResourceConstructorWarnsSliceViolation {
	static class SinkResource implements Closeable {
		SinkResource(BufferedReader reader) {
		}

		SinkResource(Closeable closeable) {
		}

		@Override
		public void close() {
		}
	}

	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	void m() throws IOException {
		try (Closeable a = openReader(); SinkResource sink = new SinkResource(a)) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type. // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(sink);
		}
	}
}
// === end ===

// === case: try_resource_referenced_by_a_nested_try_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceReferencedByANestedTryWarnsSliceViolation {
	static class Wrapper implements Closeable {
		Wrapper(Closeable inner) {
		}

		@Override
		public void close() {
		}
	}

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
		try (Closeable a = openReader()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			try (Wrapper b = new Wrapper(null)) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
				System.out.println(use(a) + b);
			}
		}
	}
}
// === end ===

// === case: try_resource_use_after_the_try_is_another_variable_still_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceUseAfterTheTryIsAnotherVariableSliceViolation {
	static Closeable c;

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
			System.out.println(c);
		}
		System.out.println(use(c));
	}
}
// === end ===

// === case: try_resource_use_in_a_nested_lambda_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceUseInANestedLambdaWarnsSliceViolation {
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
			final Runnable task = () -> System.out.println(use(c));
			task.run();
		}
	}
}
// === end ===

// === case: try_resource_use_in_catch_is_another_variable_still_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceUseInCatchIsAnotherVariableSliceViolation {
	static Closeable c;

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
			System.out.println(c);
		}
		catch (IOException e) {
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_resource_use_in_finally_is_another_variable_still_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceUseInFinallyIsAnotherVariableSliceViolation {
	static Closeable c;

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
			System.out.println(c);
		}
		finally {
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_with_resources ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryWithResourcesSliceViolation {
	void m() throws Exception {
		try (ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_annotated ===
// imports: java.io.ByteArrayInputStream
// imports: javax.annotation.Nonnull
class InputPreferVarTryWithResourcesAnnotatedSliceViolation {
	void m() throws Exception {
		try (@Nonnull ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_annotation_on_previous_line ===
// imports: java.io.ByteArrayInputStream
// imports: javax.annotation.Nonnull
class InputPreferVarTryResAnnotationOnPreviousLineSliceViolation {
	void m() throws Exception {
		try (
				@Nonnull
				ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_body_assigns_an_array_on_the_same_line ===
// imports: java.util.Scanner
class InputPreferVarTryWithResourcesBodyAssignsAnArrayOnTheSameLineSliceViolation {
	void m(Scanner in, String[] a) throws Exception {
		try (Scanner sc = in) { a = new String[]{"b"}; } // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
		System.out.println(a.length);
	}
}
// === end ===

// === case: try_with_resources_conditional_arm_cannot_take_warns ===
class InputPreferVarTryWithResourcesConditionalArmCannotTakeWarnsSliceViolation {
	static class MyPair<A> extends Src<A, Integer> {
	}

	static class Src<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m(boolean flag) throws Exception {
		try (Src<String, Integer> armCannotTake = flag ? new Src<>() : new MyPair<>()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(armCannotTake);
		}
	}
}
// === end ===

// === case: try_with_resources_declared_supertype_warns ===
// imports: java.io.ByteArrayInputStream
// imports: java.io.InputStream
class InputPreferVarTryWithResourcesDeclaredSupertypeWarnsSliceViolation {
	void m() throws Exception {
		try (InputStream in = new ByteArrayInputStream(new byte[0])) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_diamond ===
class InputPreferVarTryWithResourcesDiamondSliceViolation {
	static class Pair<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m() throws Exception {
		try (Pair<String, Integer> p = new Pair<>()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(p);
		}
	}
}
// === end ===

// === case: try_with_resources_factory_initializer ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryWithResourcesFactoryInitializerSliceViolation {
	static ByteArrayInputStream open() {
		return new ByteArrayInputStream(new byte[0]);
	}

	void m() throws Exception {
		try (ByteArrayInputStream in = open()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_generic_type_arguments ===
class InputPreferVarTryWithResourcesGenericTypeArgumentsSliceViolation {
	static class Pair<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m() throws Exception {
		try (Pair<String, Integer> p = new Pair<String, Integer>()) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(p);
		}
	}
}
// === end ===

// === case: try_with_resources_mixed_ref_and_decl ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryMixedRefAndDeclSliceViolation {
	void m(ByteArrayInputStream existing) throws Exception {
		try (existing; ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(existing.read() + in.read());
		}
	}
}
// === end ===

// === case: try_with_resources_narrowing_close_warns ===
// imports: java.io.Reader
// imports: java.io.StringReader
class InputPreferVarTryWithResourcesNarrowingCloseWarnsSliceViolation {
	void m(String text) throws Exception {
		try (Reader reader = new StringReader(text)) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(reader.read());
		}
	}
}
// === end ===

// === case: try_with_resources_object_type_args_drop_for_a_constructor_without_type_variables ===
class InputPreferVarTryWithResourcesObjectTypeArgsDropSliceViolation {
	static class Res<T> implements AutoCloseable {
		Res(int n) {
		}

		@Override
		public void close() {
		}
	}

	void m() {
		try (Res<Object> res = new Res<>(4)) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(res);
		}
	}
}
// === end ===

// === case: try_with_resources_qualified_type ===
class InputPreferVarTryWithResourcesQualifiedTypeSliceViolation {
	void m() throws Exception {
		try (java.io.ByteArrayInputStream s = new java.io.ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			s.read();
		}
	}
}
// === end ===

// === case: try_with_resources_two_declarations ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryTwoDeclarationsSliceViolation {
	void m() throws Exception {
		try (
				ByteArrayInputStream a = new ByteArrayInputStream(new byte[0]); // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
				ByteArrayInputStream b = new ByteArrayInputStream(new byte[0])) { // violation [javaRelease>=10]: Try-with-resources variable must use 'var' instead of an explicit type.
			System.out.println(a.read() + b.read());
		}
	}
}
// === end ===

// === case: try_with_resources_whose_class_cannot_take_the_declared_arguments_warns ===
class InputPreferVarTryWithResourcesWhoseClassCannotTakeTheDeclaredArgumentsWarnsSliceViolation {
	static class MyPair<A> extends Src<A, Integer> {
	}

	static class Src<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m() throws Exception {
		try (Src<String, Integer> pair = new MyPair<>()) { // violation (warning) [javaRelease>=10]: Try-with-resources variable should use 'var' instead of an explicit type.
			System.out.println(pair);
		}
	}
}
// === end ===