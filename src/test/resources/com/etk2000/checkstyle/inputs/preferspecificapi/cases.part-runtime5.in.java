package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_as_list_compound_concat ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListCompoundConcatSliceViolation {
	String appended() {
		var text = "n: ";
		text += Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return text;
	}

	Object target() {
		Object names = Arrays.asList("a", "b");
		names += "c";
		return names;
	}
}
// === end ===

// === case: runtime_as_list_constant_from_a_qualified_constant ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListConstantFromAQualifiedConstantSliceViolation {
	enum Mode {
		A
	}

	static class Names {
		static final String FIRST = "f";
	}

	static final String ALIAS = Names.FIRST;
	static final String LIMIT = "a" + Integer.MAX_VALUE;
	static final String MODE = "m" + Mode.A;

	int alias() {
		return Arrays.asList(ALIAS, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	int enumConcat() {
		return Arrays.asList(MODE, "b").size();
	}

	int limit() {
		return Arrays.asList(LIMIT, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_discarded_in_unbraced_bodies ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListDiscardedInUnbracedBodiesSliceViolation {
	void branches(boolean flag) {
		if (flag)
			Arrays.asList("a"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		else
			Arrays.asList("b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void loops(boolean flag, List<String> names) {
		for (var name : names)
			Arrays.asList("c"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		do Arrays.asList("d"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		while (flag);
		while (flag)
			Arrays.asList("e"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_hidden_by_a_nested_parameter_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListHiddenByANestedParameterNotReportedSliceViolation {
	Object m() {
		final var names = Arrays.asList("a", "b");
		System.out.println(names.size());
		return new Object() {
			void reset(List<String> names) {
				names.clear();
			}
		};
	}
}
// === end ===

// === case: runtime_as_list_incremented_elements ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListIncrementedElementsSliceViolation {
	int decremented() {
		Integer count = 1;
		--count;
		return Arrays.asList(count, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	int incremented() {
		Integer count = 1;
		++count;
		return Arrays.asList(count, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_interface_constants ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListInterfaceConstantsSliceViolation {
	@interface Marker {
		String NAME = "n";
	}

	interface Names {
		String FIRST = "f", LATER = String.valueOf(1);
	}

	static class Reader implements Names {
		int annotationConstant() {
			return Arrays.asList(Marker.NAME, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}

		int bareConstant() {
			return Arrays.asList(FIRST, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}

		int bareNotConstant() {
			return Arrays.asList(LATER, "b").size();
		}
	}
}
// === end ===

// === case: runtime_as_list_local_in_every_safe_context ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalInEverySafeContextSliceViolation {
	void asserted(List<String> other) {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		assertEquals(names, other);
	}

	void concatenated() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println("n: " + names);
	}

	List<String> copied() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return new ArrayList<>(names);
	}

	String joined() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return String.join(",", names);
	}
}
// === end ===

// === case: runtime_as_list_names_before_the_declaration ===
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListNamesBeforeTheDeclarationSliceViolation {
	private final List<String> names = new ArrayList<>();
	private String text;

	void collection() {
		names.clear();
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
	}

	int element() {
		text = null;
		final var text = "x";
		return Arrays.asList(text, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_nested_type_constants ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListNestedTypeConstantsSliceViolation {
	static class Holder {
		enum Color {
			RED
		}
	}

	int classpathConstant() {
		return Arrays.asList(Thread.State.NEW, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	int sameFileConstant() {
		return Arrays.asList(Holder.Color.RED, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_own_enum_constant_variable ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListOwnEnumConstantVariableSliceViolation {
	enum Mode {
		A;

		static final String NAME = "n";

		static int named() {
			return Arrays.asList(Mode.NAME, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
	}
}
// === end ===

// === case: runtime_as_list_parenthesized_method_reference_not_reported ===
// imports: java.util.Arrays
// imports: java.util.function.BiFunction
class InputSpecificApiRuntimeAsListParenthesizedMethodReferenceNotReportedSliceViolation {
	String doubly() {
		final var names = Arrays.asList("a", "b");
		final BiFunction<Integer, String, String> setter = ((names))::set;
		return setter.apply(0, "c");
	}

	String once() {
		final var names = Arrays.asList("a", "b");
		final BiFunction<Integer, String, String> setter = (names)::set;
		return setter.apply(0, "c");
	}
}
// === end ===

// === case: runtime_as_list_proven_pattern_variables ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListProvenPatternVariablesSliceViolation {
	record Size(int width, int height) {}

	int primitiveComponents(Object o) {
		if (o instanceof Size(int w, var h))
			return Arrays.asList("size", w, h).size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return 0;
	}

	int typePatternCase(Object o) {
		return switch (o) {
			case String text -> Arrays.asList(text, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
			default -> 0;
		};
	}
}
// === end ===

// === case: runtime_as_list_sole_argument_of_unknown_type_not_reported ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListSoleArgumentOfUnknownTypeNotReportedSliceViolation extends Base {
	int beside(Object o) {
		if (o instanceof String text)
			return Arrays.asList(text, "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return 0;
	}

	int sole(Object o) {
		if (o instanceof String text)
			return Arrays.asList(text).size();
		return 0;
	}
}
// === end ===

// === case: runtime_as_list_statement_operands_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListStatementOperandsNotReportedSliceViolation {
	void assertDetail(boolean flag) {
		assert flag : Arrays.asList("a", "b");
	}

	void switchRule(int code) {
		switch (code) {
			case 1 -> Arrays.asList("a", "b");
			default -> System.out.println(code);
		}
	}

	int switchSelector() {
		return switch (Arrays.asList("a", "b")) {
			case Object names -> names.hashCode();
		};
	}
}
// === end ===

// === case: runtime_as_list_static_imported_jdk_enum_constant_not_reported ===
// imports: static java.util.concurrent.TimeUnit.SECONDS
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListStaticImportedJdkEnumConstantNotReportedSliceViolation {
	int m() {
		return Arrays.asList(SECONDS, "b").size();
	}
}
// === end ===

// === case: runtime_as_list_switch_expression_elements ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListSwitchExpressionElementsSliceViolation {
	int blockArm(int code) {
		return Arrays.asList(
				switch (code) {
					case 1 -> {
						System.out.println(code);
						yield "a";
					}
					default -> "b";
				},
				"c"
		).size();
	}

	int nullArm(int code) {
		return Arrays.asList(
				switch (code) {
					case 1 -> null;
					default -> "b";
				},
				"c"
		).size();
	}

	int provenArms(int code) {
		return Arrays.asList( // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
				switch (code) {
					case 1 -> "a";
					case 2 -> throw new IllegalStateException();
					default -> "b";
				},
				"c"
		).size();
	}
}
// === end ===

// === case: runtime_as_list_unproven_declarations_not_reported ===
// imports: java.io.StringReader
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListUnprovenDeclarationsNotReportedSliceViolation {
	record Label(String text) {
		int m() {
			return Arrays.asList(text, "b").size();
		}
	}

	void caught() {
		try {
			System.out.println("a");
		}
		catch (IllegalStateException e) {
			System.out.println(Arrays.asList(e, "b").size());
		}
	}

	void resource() {
		try (var reader = new StringReader("a")) {
			System.out.println(Arrays.asList(reader, "b").size());
		}
	}
}
// === end ===

// === case: runtime_collect_beside_an_unreadable_supertype_not_reported ===
// imports: com.nonexistent.Base
// imports: java.util.Objects
// imports: java.util.stream.Collectors
class InputSpecificApiRuntimeCollectBesideAnUnreadableSupertypeNotReportedSliceViolation extends Base {
	enum Mode {
		ALL
	}

	int enumConstant() {
		return Mode.ALL.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int inheritedField() {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int otherType(Names names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}
}
// === end ===

// === case: runtime_collect_into_written_types ===
// imports: java.util.Collection
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
// imports: java.util.stream.IntStream
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectIntoWrittenTypesSliceViolation {
	int boxedSame() {
		final List<Integer> kept = IntStream.range(0, 3).boxed().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return kept.size();
	}

	int boxedWidened() {
		final List<Number> kept = IntStream.range(0, 3).boxed().collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int captured(List<? extends Number> source) {
		final List<Number> kept = source.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int capturedVar(List<? extends Number> source) {
		final var kept = source.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return kept.size();
	}

	int collection(List<String> names) {
		final Collection<String> kept = names.stream().filter(Objects::nonNull).sorted().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return kept.size();
	}

	int mapped(List<String> names) {
		final List<Object> kept = names.stream().map(String::trim).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int same(List<String> names) {
		final List<String> kept = names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return kept.size();
	}

	int streamOfSame() {
		final Collection<String> kept = Stream.of("a", "b").limit(1).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return kept.size();
	}

	int streamOfWidened() {
		final List<CharSequence> kept = Stream.of("a", "b").collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int widened(List<String> names) {
		final List<Object> kept = names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}
}
// === end ===

// === case: runtime_collect_non_null_filter_receivers ===
// imports: java.util.Arrays
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.function.Predicate
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
// imports: java.util.stream.IntStream
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectNonNullFilterReceiversSliceViolation {
	interface Source<T> {
		<R, A> Source<R> collect(Collector<? super T, A, R> collector);

		Source<T> filter(Predicate<? super T> keep);
	}

	void arraysStream(String[] values) {
		final var kept = Arrays.stream(values).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	String concatenated(List<String> names) {
		var text = "";
		text = "n: " + names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		return text;
	}

	void lookAlike(Source<String> source) {
		final var kept = source.filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
	}

	void mapped(List<String> names) {
		final var kept = names.stream().map(name -> name.trim()).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void mappedToObjects() {
		final var kept = IntStream.range(0, 3).mapToObj(i -> "n" + i).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void parameter(Stream<String> names) {
		final var kept = names.filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void streamOf(String s) {
		final var kept = Stream.of(s).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void unproven() {
		final var kept = source().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
	}
}
// === end ===

// === case: runtime_collect_unproven_receivers_not_reported ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectUnprovenReceiversNotReportedSliceViolation {
	static class Streams {
		static <T> Stream<List<T>> of(T value) {
			return Stream.of(List.of(value));
		}
	}

	int boxed() {
		return source().boxed().collect(Collectors.toUnmodifiableList()).size();
	}

	int boxedElements() {
		final List<Integer> kept = Stream.of(1, 2).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int mapped() {
		return source().map(name -> name).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int mappedToObjects() {
		return source().mapToObj(i -> "n").filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int mixedElements() {
		final List<Object> kept = Stream.of("a", 'b').collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int otherFactory() {
		final List<Object> kept = Streams.of("a").filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}
}
// === end ===

// === case: runtime_copy_of_map_queries ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeCopyOfMapQueriesSliceViolation {
	boolean hasKey() {
		return Collections.unmodifiableMap(Map.of("k", "v")).containsKey("k"); // violation [javaRelease>=10][minSdk>=31]: Use 'Map.copyOf(...)' instead of 'Collections.unmodifiableMap(...)'.
	}

	String nullKey() {
		return Collections.unmodifiableMap(Map.of("k", "v")).get(null);
	}
}
// === end ===

// === case: runtime_get_beside_assert_throws ===
// imports: static org.junit.jupiter.api.Assertions.assertThrows
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
// imports: java.util.Arrays
class InputSpecificApiRuntimeGetBesideAssertThrowsSliceViolation {
	void arrayIndex() {
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> Arrays.asList("a", "b").get(5));
	}

	void exactlyIndex() {
		assertThrowsExactly(IndexOutOfBoundsException.class, () -> Arrays.asList("a", "b").get(5));
	}

	void exactlyUnrelated() {
		assertThrowsExactly(IllegalStateException.class, () -> Arrays.asList("a", "b").get(5)); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void index() {
		assertThrows(IndexOutOfBoundsException.class, () -> Arrays.asList("a", "b").get(5)); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_get_expected_by_an_annotation ===
// imports: java.util.Arrays
// imports: org.junit.Test
class InputSpecificApiRuntimeGetExpectedByAnAnnotationSliceViolation {
	@Test(expected = ArrayIndexOutOfBoundsException.class)
	public void arrayIndex() {
		System.out.println(Arrays.asList("a", "b").get(5));
	}

	@Test(expected = IndexOutOfBoundsException.class)
	public void index() {
		System.out.println(Arrays.asList("a", "b").get(5)); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_other_reads_where_array_index_is_caught_apart ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiRuntimeOtherReadsWhereArrayIndexIsCaughtApartSliceViolation {
	void m() {
		try {
			System.out.println(Collections.singletonMap("k", "v").get("k")); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of(...)' instead of 'Collections.singletonMap(...)'.
			System.out.println(Arrays.asList("a", "b").size()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
		catch (ArrayIndexOutOfBoundsException e) {
			System.out.println("array");
		}
	}
}
// === end ===