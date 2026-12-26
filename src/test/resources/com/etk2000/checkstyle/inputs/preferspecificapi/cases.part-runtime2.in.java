package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_as_list_local_view_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalViewNotReportedSliceViolation {
	Object iterator() {
		final var names = Arrays.asList("a");
		return names.iterator();
	}

	Object listIterator() {
		final var names = Arrays.asList("a");
		return names.listIterator();
	}

	Object parallelStream() {
		final var names = Arrays.asList("a");
		return names.parallelStream();
	}

	Object subList() {
		final var names = Arrays.asList("a", "b");
		return names.subList(0, 1);
	}

	Object[] toArrayWithoutArgument() {
		final var names = Arrays.asList("a");
		return names.toArray();
	}
}
// === end ===

// === case: runtime_as_list_multi_declarator ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListMultiDeclaratorSliceViolation {
	void m() {
		final List<String> first = Arrays.asList("a"), second = Arrays.asList("b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'. // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_multi_declarator_alias_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListMultiDeclaratorAliasNotReportedSliceViolation {
	void m() {
		final List<String> first = Arrays.asList("a"), second = first;
	}
}
// === end ===

// === case: runtime_as_list_parenthesized_receiver ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListParenthesizedReceiverSliceViolation {
	void m() {
		System.out.println((Arrays.asList("a", "b")).size()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_proven_elements ===
// imports: java.io.Serializable
// imports: java.util.Arrays
// imports: java.util.concurrent.TimeUnit
// imports: java.util.jar.JarFile
class InputSpecificApiRuntimeAsListProvenElementsSliceViolation {
	enum Color {
		RED
	}

	static class Names {
		static final String FIRST = "f";
	}

	class Inner {
		void outerThis() {
			final var one = Arrays.asList(InputSpecificApiRuntimeAsListProvenElementsSliceViolation.this, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
	}

	static final String CONSTANT = "c";
	static final String CONSTANT_ALIAS = CONSTANT;
	static final String CONSTANT_CHOICE = 1 > 0 ? "a" : "b";
	static final String CONSTANT_SUM = "a" + 1;

	int count;

	void booleanLiteral() {
		final var one = Arrays.asList(true, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void castLambda() {
		final var one = Arrays.asList((Runnable) () -> System.out.println("run"), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void castLiteral() {
		final var one = Arrays.asList((Object) "a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void charLiteral() {
		final var one = Arrays.asList('a', "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void classLiteral() {
		final var one = Arrays.asList(String.class, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void classpathConstant() {
		final var one = Arrays.asList(JarFile.MANIFEST_NAME, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void comparison(int n) {
		final var one = Arrays.asList(n > 1, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void compoundAssignment(String text) {
		final var one = Arrays.asList(text += "x", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void constant() {
		final var one = Arrays.asList(CONSTANT, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void constantAlias() {
		final var one = Arrays.asList(CONSTANT_ALIAS, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void constantChoice() {
		final var one = Arrays.asList(CONSTANT_CHOICE, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void constantSum() {
		final var one = Arrays.asList(CONSTANT_SUM, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void doubleLiteral() {
		final var one = Arrays.asList(1.5, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void enumConstant() {
		final var one = Arrays.asList(TimeUnit.SECONDS, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void finalLocal() {
		final var local = "x";
		final var one = Arrays.asList(local, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void floatLiteral() {
		final var one = Arrays.asList(1.5f, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void hexLiteral() {
		final var one = Arrays.asList(0xFF, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void instanceofTest(Object o) {
		final var one = Arrays.asList(o instanceof String, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void integerValueOf() {
		final var one = Arrays.asList(Integer.valueOf(1), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void intersectionCast() {
		final var one = Arrays.asList((Runnable & Serializable) () -> System.out.println("run"), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void intLiteral() {
		final var one = Arrays.asList(1, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void longLiteral() {
		final var one = Arrays.asList(1L, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void methodReference() {
		final var one = Arrays.asList((Runnable) System.out::println, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void negation(boolean flag) {
		final var one = Arrays.asList(!flag, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void negative() {
		final var one = Arrays.asList(-1, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void nestedTernary(boolean flag, boolean other) {
		final var one = Arrays.asList(flag ? (other ? "a" : "b") : "c", "d"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void newArray() {
		final var one = Arrays.asList(new int[0], "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void newObject() {
		final var one = Arrays.asList(new StringBuilder(), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void parenthesized() {
		final var one = Arrays.asList(("a"), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void patternVariable(Object o) {
		if (o instanceof String text) {
			final var one = Arrays.asList(text, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
	}

	void prefixIncrement() {
		var i = 1;
		final var one = Arrays.asList(++i, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void primitiveCall(String s) {
		final var one = Arrays.asList(s.length(), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void primitiveConstants() {
		final var one = Arrays.asList(Double.NaN, Integer.MIN_VALUE); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void primitiveField() {
		final var one = Arrays.asList(count, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void primitiveParameter(int n) {
		final var one = Arrays.asList(n, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void sameFileConstant() {
		final var one = Arrays.asList(Names.FIRST, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void sameFileEnumConstant() {
		final var one = Arrays.asList(Color.RED, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void singleClassLiteral() {
		final var one = Arrays.asList(String.class); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void singleNewObject() {
		final var one = Arrays.asList(new StringBuilder()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void singleThis() {
		final var one = Arrays.asList(this); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void stringConcat(String s) {
		final var one = Arrays.asList("a" + s, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void stringJoin() {
		final var one = Arrays.asList(String.join(",", "a"), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void stringValueOf() {
		final var one = Arrays.asList(String.valueOf(1), "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void sum(int n) {
		final var one = Arrays.asList(n + 1, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void ternaryLiterals(boolean flag) {
		final var one = Arrays.asList(flag ? "a" : "c", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void textBlock() {
		final var one = Arrays.asList("b", """
				a
				"""); // violation [javaRelease>=9][minSdk>=30] @opener: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void thisReference() {
		final var one = Arrays.asList(this, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_receiver_mutated_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListReceiverMutatedNotReportedSliceViolation {
	void m() {
		Arrays.asList("b", "a").sort(null);
	}
}
// === end ===

// === case: runtime_as_list_receiver_null_query_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListReceiverNullQueryNotReportedSliceViolation {
	void m() {
		System.out.println(Arrays.asList("a", "b").contains(null));
	}
}
// === end ===

// === case: runtime_as_list_receiver_size ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListReceiverSizeSliceViolation {
	void m() {
		System.out.println(Arrays.asList("a", "b").size()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_single_array_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListSingleArrayNotReportedSliceViolation {
	void finalLocalArray() {
		final String[] values = {"a", "b"};
		final var one = Arrays.asList(values);
	}

	<T> void genericParameter(T value) {
		final var one = Arrays.asList(value);
	}

	void intArrayParameter(int[] values) {
		final var one = Arrays.asList(values);
	}

	void objectParameter(Object value) {
		final var one = Arrays.asList(value);
	}

	void sizedArray() {
		final var one = Arrays.asList(new String[2]);
	}

	void sizedPrimitiveMatrix() {
		final var one = Arrays.asList(new int[2][]);
	}

	void stringArrayParameter(String[] values) {
		final var one = Arrays.asList(values);
	}

	void varargsParameter(String... values) {
		final var one = Arrays.asList(values);
	}
}
// === end ===

// === case: runtime_as_list_string_join ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListStringJoinSliceViolation {
	void m() {
		final var joined = String.join(",", Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_unknown_consumers_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
// imports: java.util.Vector
// imports: java.util.function.Supplier
class InputSpecificApiRuntimeAsListUnknownConsumersNotReportedSliceViolation {
	static class Text {
		static String join(String delimiter, List<String> parts) {
			return delimiter + parts;
		}
	}

	List<String> kept;

	Object anonymousClassField() {
		return new Object() {
			final List<String> names = Arrays.asList("a");
		};
	}

	void fieldAssigned() {
		kept = Arrays.asList("a");
	}

	Supplier<List<String>> lambdaBody() {
		return () -> Arrays.asList("a");
	}

	void otherJdkConstructor() {
		final var copy = new Vector<>(Arrays.asList("a"));
	}

	String otherJoin() {
		return Text.join(",", Arrays.asList("a"));
	}

	List<String> returned() {
		return Arrays.asList("a");
	}

	void stringValueOf() {
		final var text = String.valueOf(Arrays.asList("a"));
	}

	List<String> ternaryArm(boolean flag) {
		return flag ? Arrays.asList("a") : List.of();
	}

	void unknownArgument() {
		use(Arrays.asList("a"));
	}

	String unqualifiedJoin() {
		return join(",", Arrays.asList("a"));
	}

	List<String> yielded(int code) {
		return switch (code) {
			case 1 -> Arrays.asList("a");
			default -> List.of();
		};
	}
}
// === end ===

// === case: runtime_as_list_unproven_elements_not_reported ===
// imports: java.io.File
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListUnprovenElementsNotReportedSliceViolation {
	static class Box {
		String label;
	}

	static class Names {
		static final String LATER = String.valueOf(2);
	}

	static class Text {
		static String valueOf(int value) {
			return null;
		}
	}

	static final Object NOT_A_STRING = "o";
	static final String NOT_CONSTANT = String.valueOf(1);
	static final String NULL_CONSTANT = null;
	static final String BLANK;

	static String notFinal = "n";

	static {
		BLANK = "b";
	}

	String field;

	void annotatedParameter(@Deprecated String s) {
		final var one = Arrays.asList(s, "b");
	}

	void arrayElement(String[] values) {
		final var one = Arrays.asList(values[0], "b");
	}

	void assignment(String text) {
		final var one = Arrays.asList(text = "x", "b");
	}

	void bareCall() {
		final var one = Arrays.asList(label(), "b");
	}

	void blankFinal() {
		final var one = Arrays.asList(BLANK, "b");
	}

	void boxedParameter(Integer boxed) {
		final var one = Arrays.asList(boxed, 2);
	}

	void castNull() {
		final var one = Arrays.asList((String) null, "b");
	}

	void castUnknown(Object o) {
		final var one = Arrays.asList((String) o, "b");
	}

	void classpathNonConstant() {
		final var one = Arrays.asList(File.separator, "b");
	}

	void forEachVariable(List<String> names) {
		for (var name : names)
			System.out.println(Arrays.asList(name, "b").size());
	}

	<T> void genericParameter(T value) {
		final var one = Arrays.asList(value, "b");
	}

	void localOfParameter(String s) {
		final var local = s;
		final var one = Arrays.asList(local, "b");
	}

	void methodCall(String s) {
		final var one = Arrays.asList(s.trim(), "b");
	}

	void nonConstantStaticFinal() {
		final var one = Arrays.asList(NOT_CONSTANT, "b");
	}

	void nonStringConstant() {
		final var one = Arrays.asList(NOT_A_STRING, "b");
	}

	void notFinalStatic() {
		final var one = Arrays.asList(notFinal, "b");
	}

	void nullConstant() {
		final var one = Arrays.asList(NULL_CONSTANT, "b");
	}

	void nullFirst() {
		final var one = Arrays.asList(null, "b", "c");
	}

	void nullLast() {
		final var one = Arrays.asList("a", "b", null);
	}

	void nullMiddle() {
		final var one = Arrays.asList("a", null, "c");
	}

	void otherStringMethod() {
		final var one = Arrays.asList(String.copyValueOf(new char[]{'a'}), "b");
	}

	void otherValueOf() {
		final var one = Arrays.asList(Text.valueOf(1), "b");
	}

	void qualifiedField(Box box) {
		final var one = Arrays.asList(box.label, "b");
	}

	void reassignedLocal(boolean flag) {
		var local = "x";
		if (flag)
			local = null;
		final var one = Arrays.asList(local, "b");
	}

	void sameFileNonConstant() {
		final var one = Arrays.asList(Names.LATER, "b");
	}

	void singleParameter(String s) {
		final var one = Arrays.asList(s);
	}

	void stringField() {
		final var one = Arrays.asList(field, "b");
	}

	void stringParameter(String s) {
		final var one = Arrays.asList(s, "b");
	}

	void ternaryNullArm(boolean flag) {
		final var one = Arrays.asList(flag ? "a" : null, "b");
	}

	void ternaryParameterArm(boolean flag, String s) {
		final var one = Arrays.asList(flag ? s : "a", "b");
	}
}
// === end ===

// === case: runtime_collect_hazards_not_reported ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.function.Predicate
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectHazardsNotReportedSliceViolation {
	static class Checks {
		static boolean nonNull(Object value) {
			return value != null;
		}
	}

	static class Streams {
		static Stream<String> of(String value) {
			return Stream.of(value);
		}
	}

	void bareSource() {
		final var kept = source().collect(Collectors.toUnmodifiableList());
	}

	void boxedObjectStream(List<String> names) {
		final var kept = names.stream().boxed().collect(Collectors.toUnmodifiableList());
	}

	boolean containsNull() {
		final var kept = Stream.of("a").collect(Collectors.toUnmodifiableList());
		return kept.contains(null);
	}

	void emptyStreamOf() {
		final var kept = Stream.of().collect(Collectors.toUnmodifiableList());
	}

	void filterLambda(List<String> names) {
		final var kept = names.stream().filter(name -> name != null).collect(Collectors.toUnmodifiableList());
	}

	void isNullFilter(List<String> names) {
		final var kept = names.stream().filter(Objects::isNull).collect(Collectors.toUnmodifiableList());
	}

	void localStream() {
		final var stream = Stream.of("a");
		final var kept = stream.collect(Collectors.toUnmodifiableList());
	}

	void otherNonNullFilter(List<String> names) {
		final var kept = names.stream().filter(Checks::nonNull).collect(Collectors.toUnmodifiableList());
	}

	void otherStreamOf() {
		final var kept = Streams.of("a").collect(Collectors.toUnmodifiableList());
	}

	List<String> returned() {
		return Stream.of("a").collect(Collectors.toUnmodifiableList());
	}

	void streamOfArray(String[] values) {
		final var kept = Stream.of(values).collect(Collectors.toUnmodifiableList());
	}

	void streamOfFinalLocalArray() {
		final String[] values = {"a"};
		final var kept = Stream.of(values).collect(Collectors.toUnmodifiableList());
	}

	void streamOfParameter(String s) {
		final var kept = Stream.of(s).collect(Collectors.toUnmodifiableList());
	}

	void unprovenSource(List<String> names) {
		final var kept = names.stream().sorted().collect(Collectors.toUnmodifiableList());
	}

	void variableFilter(List<String> names, Predicate<String> keep) {
		final var kept = names.stream().filter(keep).collect(Collectors.toUnmodifiableList());
	}
}
// === end ===

// === case: runtime_collect_null_free_streams ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
// imports: java.util.stream.IntStream
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectNullFreeStreamsSliceViolation {
	void boxed() {
		final var kept = IntStream.range(0, 3).boxed().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void filterNonNull(List<String> names) {
		final var kept = names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void stepsAfterFilter(List<String> names) {
		final var kept = names.stream().filter(Objects::nonNull).distinct().sorted().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void streamOfLiterals() {
		final var kept = Stream.of("a", "b").collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: runtime_copy_of_list_factory_source ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeCopyOfListFactorySourceSliceViolation {
	int m() {
		return Collections.unmodifiableList(List.of("a", "b")).size(); // violation [javaRelease>=10][minSdk>=31]: Use 'List.copyOf(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===

// === case: runtime_copy_of_list_hazards_not_reported ===
// imports: static java.util.List.of
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeCopyOfListHazardsNotReportedSliceViolation {
	static class Lists {
		static List<String> of(String... items) {
			return new ArrayList<>();
		}
	}

	static final List<String> UNSET = Collections.unmodifiableList(List.of());

	List<String> bareCallSource() {
		return Collections.unmodifiableList(source());
	}

	List<String> freshArrayList(List<String> names) {
		return Collections.unmodifiableList(new ArrayList<>(names));
	}

	boolean isUnset(List<String> names) {
		return names == UNSET;
	}

	List<String> localFactory() {
		final var source = List.of("a");
		return Collections.unmodifiableList(source);
	}

	List<String> parameterSource(List<String> names) {
		return Collections.unmodifiableList(names);
	}

	List<String> returnedFactory() {
		return Collections.unmodifiableList(List.of("a", "b"));
	}

	List<String> staticImportedFactory() {
		return Collections.unmodifiableList(of("a"));
	}

	List<String> streamToList(List<String> names) {
		return Collections.unmodifiableList(names.stream().toList());
	}

	List<String> userFactory() {
		return Collections.unmodifiableList(Lists.of("a"));
	}
}
// === end ===

// === case: runtime_copy_of_map_factory_sources ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeCopyOfMapFactorySourcesSliceViolation {
	int mapOf() {
		return Collections.unmodifiableMap(Map.of("k", "v")).size(); // violation [javaRelease>=10][minSdk>=31]: Use 'Map.copyOf(...)' instead of 'Collections.unmodifiableMap(...)'.
	}

	String mapOfEntries() {
		return Collections.unmodifiableMap(Map.ofEntries(Map.entry("k", "v"))).get("k"); // violation [javaRelease>=10][minSdk>=31]: Use 'Map.copyOf(...)' instead of 'Collections.unmodifiableMap(...)'.
	}
}
// === end ===

// === case: runtime_copy_of_map_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.LinkedHashMap
// imports: java.util.Map
class InputSpecificApiRuntimeCopyOfMapHazardsNotReportedSliceViolation {
	Map<String, String> linkedSource(Map<String, String> map) {
		return Collections.unmodifiableMap(new LinkedHashMap<>(map));
	}

	Map<String, String> parameterSource(Map<String, String> map) {
		return Collections.unmodifiableMap(map);
	}

	Map<String, String> returnedFactory() {
		return Collections.unmodifiableMap(Map.of("k", "v"));
	}
}
// === end ===

// === case: runtime_copy_of_set_factory_source ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiRuntimeCopyOfSetFactorySourceSliceViolation {
	boolean m() {
		return Collections.unmodifiableSet(Set.of("a", "b")).contains("a"); // violation [javaRelease>=10][minSdk>=31]: Use 'Set.copyOf(...)' instead of 'Collections.unmodifiableSet(...)'.
	}
}
// === end ===

// === case: runtime_copy_of_set_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.Comparator
// imports: java.util.LinkedHashSet
// imports: java.util.Set
// imports: java.util.TreeSet
class InputSpecificApiRuntimeCopyOfSetHazardsNotReportedSliceViolation {
	Set<String> comparatorTreeSet() {
		return Collections.unmodifiableSet(new TreeSet<>(Comparator.reverseOrder()));
	}

	Set<String> linkedSource(Set<String> set) {
		return Collections.unmodifiableSet(new LinkedHashSet<>(set));
	}

	Set<String> parameterSource(Set<String> set) {
		return Collections.unmodifiableSet(set);
	}

	Set<String> returnedFactory() {
		return Collections.unmodifiableSet(Set.of("a", "b"));
	}
}
// === end ===