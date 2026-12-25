package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_as_list_compound_concat ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListCompoundConcatSliceViolation {
	String appended() {
		var text = "n: ";
		text += List.of("a", "b");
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
// imports: java.util.List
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
		return List.of(ALIAS, "b").size();
	}

	int enumConcat() {
		return Arrays.asList(MODE, "b").size();
	}

	int limit() {
		return List.of(LIMIT, "b").size();
	}
}
// === end ===

// === case: runtime_as_list_discarded_in_unbraced_bodies ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListDiscardedInUnbracedBodiesSliceViolation {
	void branches(boolean flag) {
		if (flag)
			List.of("a");
		else
			List.of("b");
	}

	void loops(boolean flag, List<String> names) {
		for (var name : names)
			List.of("c");
		do List.of("d");
		while (flag);
		while (flag)
			List.of("e");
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
// imports: java.util.List
class InputSpecificApiRuntimeAsListIncrementedElementsSliceViolation {
	int decremented() {
		Integer count = 1;
		--count;
		return List.of(count, "b").size();
	}

	int incremented() {
		Integer count = 1;
		++count;
		return List.of(count, "b").size();
	}
}
// === end ===

// === case: runtime_as_list_interface_constants ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListInterfaceConstantsSliceViolation {
	@interface Marker {
		String NAME = "n";
	}

	interface Names {
		String FIRST = "f", LATER = String.valueOf(1);
	}

	static class Reader implements Names {
		int annotationConstant() {
			return List.of(Marker.NAME, "b").size();
		}

		int bareConstant() {
			return List.of(FIRST, "b").size();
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
		final var names = List.of("a", "b");
		assertEquals(names, other);
	}

	void concatenated() {
		final var names = List.of("a", "b");
		System.out.println("n: " + names);
	}

	List<String> copied() {
		final var names = List.of("a", "b");
		return new ArrayList<>(names);
	}

	String joined() {
		final var names = List.of("a", "b");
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
		final var names = List.of("a", "b");
		System.out.println(names.size());
	}

	int element() {
		text = null;
		final var text = "x";
		return List.of(text, "b").size();
	}
}
// === end ===

// === case: runtime_as_list_nested_type_constants ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListNestedTypeConstantsSliceViolation {
	static class Holder {
		enum Color {
			RED
		}
	}

	int classpathConstant() {
		return List.of(Thread.State.NEW, "b").size();
	}

	int sameFileConstant() {
		return List.of(Holder.Color.RED, "b").size();
	}
}
// === end ===

// === case: runtime_as_list_own_enum_constant_variable ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListOwnEnumConstantVariableSliceViolation {
	enum Mode {
		A;

		static final String NAME = "n";

		static int named() {
			return List.of(Mode.NAME, "b").size();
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
// imports: java.util.List
class InputSpecificApiRuntimeAsListProvenPatternVariablesSliceViolation {
	record Size(int width, int height) {}

	int primitiveComponents(Object o) {
		if (o instanceof Size(int w, var h))
			return List.of("size", w, h).size();
		return 0;
	}

	int typePatternCase(Object o) {
		return switch (o) {
			case String text -> List.of(text, "b").size();
			default -> 0;
		};
	}
}
// === end ===

// === case: runtime_as_list_sole_argument_of_unknown_type_not_reported ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListSoleArgumentOfUnknownTypeNotReportedSliceViolation extends Base {
	int beside(Object o) {
		if (o instanceof String text)
			return List.of(text, "b").size();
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
// imports: java.util.List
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
		return List.of(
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
		final List<Integer> kept = IntStream.range(0, 3).boxed().toList();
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
		final var kept = source.stream().filter(Objects::nonNull).toList();
		return kept.size();
	}

	int collection(List<String> names) {
		final Collection<String> kept = names.stream().filter(Objects::nonNull).sorted().toList();
		return kept.size();
	}

	int mapped(List<String> names) {
		final List<Object> kept = names.stream().map(String::trim).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int same(List<String> names) {
		final List<String> kept = names.stream().filter(Objects::nonNull).toList();
		return kept.size();
	}

	int streamOfSame() {
		final Collection<String> kept = Stream.of("a", "b").limit(1).toList();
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
		final var kept = Arrays.stream(values).filter(Objects::nonNull).toList();
	}

	String concatenated(List<String> names) {
		var text = "";
		text = "n: " + names.stream().filter(Objects::nonNull).toList();
		return text;
	}

	void lookAlike(Source<String> source) {
		final var kept = source.filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
	}

	void mapped(List<String> names) {
		final var kept = names.stream().map(name -> name.trim()).filter(Objects::nonNull).toList();
	}

	void mappedToObjects() {
		final var kept = IntStream.range(0, 3).mapToObj(i -> "n" + i).filter(Objects::nonNull).toList();
	}

	void parameter(Stream<String> names) {
		final var kept = names.filter(Objects::nonNull).toList();
	}

	void streamOf(String s) {
		final var kept = Stream.of(s).filter(Objects::nonNull).toList();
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
		return Map.copyOf(Map.of("k", "v")).containsKey("k");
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
// imports: java.util.List
class InputSpecificApiRuntimeGetBesideAssertThrowsSliceViolation {
	void arrayIndex() {
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> Arrays.asList("a", "b").get(5));
	}

	void exactlyIndex() {
		assertThrowsExactly(IndexOutOfBoundsException.class, () -> Arrays.asList("a", "b").get(5));
	}

	void exactlyUnrelated() {
		assertThrowsExactly(IllegalStateException.class, () -> List.of("a", "b").get(5));
	}

	void index() {
		assertThrows(IndexOutOfBoundsException.class, () -> List.of("a", "b").get(5));
	}
}
// === end ===

// === case: runtime_get_expected_by_an_annotation ===
// imports: java.util.Arrays
// imports: java.util.List
// imports: org.junit.Test
class InputSpecificApiRuntimeGetExpectedByAnAnnotationSliceViolation {
	@Test(expected = ArrayIndexOutOfBoundsException.class)
	public void arrayIndex() {
		System.out.println(Arrays.asList("a", "b").get(5));
	}

	@Test(expected = IndexOutOfBoundsException.class)
	public void index() {
		System.out.println(List.of("a", "b").get(5));
	}
}
// === end ===

// === case: runtime_other_reads_where_array_index_is_caught_apart ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiRuntimeOtherReadsWhereArrayIndexIsCaughtApartSliceViolation {
	void m() {
		try {
			System.out.println(Map.of("k", "v").get("k"));
			System.out.println(List.of("a", "b").size());
		}
		catch (ArrayIndexOutOfBoundsException e) {
			System.out.println("array");
		}
	}
}
// === end ===