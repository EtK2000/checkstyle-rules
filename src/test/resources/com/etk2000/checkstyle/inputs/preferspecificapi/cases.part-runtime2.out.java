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
		final List<String> first = List.of("a"), second = List.of("b");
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
// imports: java.util.List
class InputSpecificApiRuntimeAsListParenthesizedReceiverSliceViolation {
	void m() {
		System.out.println((List.of("a", "b")).size());
	}
}
// === end ===

// === case: runtime_as_list_proven_elements ===
// imports: java.io.Serializable
// imports: java.util.Arrays
// imports: java.util.List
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
			final var one = List.of(InputSpecificApiRuntimeAsListProvenElementsSliceViolation.this, "b");
		}
	}

	static final String CONSTANT = "c";
	static final String CONSTANT_ALIAS = CONSTANT;
	static final String CONSTANT_CHOICE = 1 > 0 ? "a" : "b";
	static final String CONSTANT_SUM = "a" + 1;

	int count;

	void booleanLiteral() {
		final var one = List.of(true, "b");
	}

	void castLambda() {
		final var one = List.of((Runnable) () -> System.out.println("run"), "b");
	}

	void castLiteral() {
		final var one = List.of((Object) "a", "b");
	}

	void charLiteral() {
		final var one = List.of('a', "b");
	}

	void classLiteral() {
		final var one = List.of(String.class, "b");
	}

	void classpathConstant() {
		final var one = List.of(JarFile.MANIFEST_NAME, "b");
	}

	void comparison(int n) {
		final var one = List.of(n > 1, "b");
	}

	void compoundAssignment(String text) {
		final var one = List.of(text += "x", "b");
	}

	void constant() {
		final var one = List.of(CONSTANT, "b");
	}

	void constantAlias() {
		final var one = List.of(CONSTANT_ALIAS, "b");
	}

	void constantChoice() {
		final var one = List.of(CONSTANT_CHOICE, "b");
	}

	void constantSum() {
		final var one = List.of(CONSTANT_SUM, "b");
	}

	void doubleLiteral() {
		final var one = List.of(1.5, "b");
	}

	void enumConstant() {
		final var one = List.of(TimeUnit.SECONDS, "b");
	}

	void finalLocal() {
		final var local = "x";
		final var one = List.of(local, "b");
	}

	void floatLiteral() {
		final var one = List.of(1.5f, "b");
	}

	void hexLiteral() {
		final var one = List.of(0xFF, "b");
	}

	void instanceofTest(Object o) {
		final var one = List.of(o instanceof String, "b");
	}

	void integerValueOf() {
		final var one = List.of(Integer.valueOf(1), "b");
	}

	void intersectionCast() {
		final var one = List.of((Runnable & Serializable) () -> System.out.println("run"), "b");
	}

	void intLiteral() {
		final var one = List.of(1, "b");
	}

	void longLiteral() {
		final var one = List.of(1L, "b");
	}

	void methodReference() {
		final var one = List.of((Runnable) System.out::println, "b");
	}

	void negation(boolean flag) {
		final var one = List.of(!flag, "b");
	}

	void negative() {
		final var one = List.of(-1, "b");
	}

	void nestedTernary(boolean flag, boolean other) {
		final var one = List.of(flag ? (other ? "a" : "b") : "c", "d");
	}

	void newArray() {
		final var one = List.of(new int[0], "b");
	}

	void newObject() {
		final var one = List.of(new StringBuilder(), "b");
	}

	void parenthesized() {
		final var one = List.of(("a"), "b");
	}

	void patternVariable(Object o) {
		if (o instanceof String text) {
			final var one = List.of(text, "b");
		}
	}

	void prefixIncrement() {
		var i = 1;
		final var one = List.of(++i, "b");
	}

	void primitiveCall(String s) {
		final var one = List.of(s.length(), "b");
	}

	void primitiveConstants() {
		final var one = List.of(Double.NaN, Integer.MIN_VALUE);
	}

	void primitiveField() {
		final var one = List.of(count, "b");
	}

	void primitiveParameter(int n) {
		final var one = List.of(n, "b");
	}

	void sameFileConstant() {
		final var one = List.of(Names.FIRST, "b");
	}

	void sameFileEnumConstant() {
		final var one = List.of(Color.RED, "b");
	}

	void singleClassLiteral() {
		final var one = List.of(String.class);
	}

	void singleNewObject() {
		final var one = List.of(new StringBuilder());
	}

	void singleThis() {
		final var one = List.of(this);
	}

	void stringConcat(String s) {
		final var one = List.of("a" + s, "b");
	}

	void stringJoin() {
		final var one = List.of(String.join(",", "a"), "b");
	}

	void stringValueOf() {
		final var one = List.of(String.valueOf(1), "b");
	}

	void sum(int n) {
		final var one = List.of(n + 1, "b");
	}

	void ternaryLiterals(boolean flag) {
		final var one = List.of(flag ? "a" : "c", "b");
	}

	void textBlock() {
		final var one = List.of("b", """
				a
				""");
	}

	void thisReference() {
		final var one = List.of(this, "b");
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
// imports: java.util.List
class InputSpecificApiRuntimeAsListReceiverSizeSliceViolation {
	void m() {
		System.out.println(List.of("a", "b").size());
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
// imports: java.util.List
class InputSpecificApiRuntimeAsListStringJoinSliceViolation {
	void m() {
		final var joined = String.join(",", List.of("a", "b"));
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
		final var kept = IntStream.range(0, 3).boxed().toList();
	}

	void filterNonNull(List<String> names) {
		final var kept = names.stream().filter(Objects::nonNull).toList();
	}

	void stepsAfterFilter(List<String> names) {
		final var kept = names.stream().filter(Objects::nonNull).distinct().sorted().toList();
	}

	void streamOfLiterals() {
		final var kept = Stream.of("a", "b").toList();
	}
}
// === end ===

// === case: runtime_copy_of_list_factory_source ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeCopyOfListFactorySourceSliceViolation {
	int m() {
		return List.copyOf(List.of("a", "b")).size();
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
		return Map.copyOf(Map.of("k", "v")).size();
	}

	String mapOfEntries() {
		return Map.copyOf(Map.ofEntries(Map.entry("k", "v"))).get("k");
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
		return Set.copyOf(Set.of("a", "b")).contains("a");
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