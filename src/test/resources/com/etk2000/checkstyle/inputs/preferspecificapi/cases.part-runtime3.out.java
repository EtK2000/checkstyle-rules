package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_empty_list_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeEmptyListHazardsNotReportedSliceViolation {
	void addAllEmpty() {
		final List<String> none = Collections.emptyList();
		none.addAll(List.of());
	}

	void clear() {
		final List<String> none = Collections.emptyList();
		none.clear();
	}

	boolean containsNull() {
		final List<String> none = Collections.emptyList();
		return none.contains(null);
	}

	int indexOfNull() {
		final List<String> none = Collections.emptyList();
		return none.indexOf(null);
	}

	void removeIf() {
		final List<String> none = Collections.emptyList();
		none.removeIf(String::isEmpty);
	}

	void removeObject() {
		final List<String> none = Collections.emptyList();
		none.remove("a");
	}

	void replaceAll() {
		final List<String> none = Collections.emptyList();
		none.replaceAll(String::trim);
	}

	void sort() {
		final List<String> none = Collections.emptyList();
		none.sort(null);
	}
}
// === end ===

// === case: runtime_empty_list_reads ===
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeEmptyListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(List.of().contains("a"));
	}

	void copyIntoArrayList() {
		final var copy = new ArrayList<>(List.of());
	}

	void forEach() {
		for (var name : List.of())
			System.out.println(name);
	}

	void isEmpty() {
		System.out.println(List.of().isEmpty());
	}
}
// === end ===

// === case: runtime_empty_map_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeEmptyMapHazardsNotReportedSliceViolation {
	void clear() {
		final Map<String, String> none = Collections.emptyMap();
		none.clear();
	}

	boolean containsKeyNull() {
		final Map<String, String> none = Collections.emptyMap();
		return none.containsKey(null);
	}

	boolean containsValueNull() {
		final Map<String, String> none = Collections.emptyMap();
		return none.containsValue(null);
	}

	Object entrySet() {
		final Map<String, String> none = Collections.emptyMap();
		return none.entrySet();
	}

	String getNull() {
		final Map<String, String> none = Collections.emptyMap();
		return none.get(null);
	}

	String getOrDefaultNull() {
		final Map<String, String> none = Collections.emptyMap();
		return none.getOrDefault(null, "d");
	}

	String getParameterKey(String key) {
		final Map<String, String> none = Collections.emptyMap();
		return none.get(key);
	}

	Object keySet() {
		final Map<String, String> none = Collections.emptyMap();
		return none.keySet();
	}

	void putAllEmpty() {
		final Map<String, String> none = Collections.emptyMap();
		none.putAll(Map.of());
	}

	String remove() {
		final Map<String, String> none = Collections.emptyMap();
		return none.remove("k");
	}

	Object values() {
		final Map<String, String> none = Collections.emptyMap();
		return none.values();
	}
}
// === end ===

// === case: runtime_empty_map_reads ===
// imports: java.util.Collections
// imports: java.util.HashMap
// imports: java.util.LinkedHashMap
// imports: java.util.Map
// imports: java.util.TreeMap
class InputSpecificApiRuntimeEmptyMapReadsSliceViolation {
	void containsKeyLiteral() {
		System.out.println(Map.of().containsKey("k"));
	}

	void containsValueLiteral() {
		System.out.println(Map.of().containsValue("v"));
	}

	void copyIntoHashMap() {
		final var copy = new HashMap<>(Map.of());
	}

	void copyIntoLinkedHashMap() {
		final var copy = new LinkedHashMap<>(Map.of());
	}

	void copyIntoTreeMap() {
		final var copy = new TreeMap<>(Map.of());
	}

	void forEach() {
		Map.of().forEach((key, value) -> System.out.println(key));
	}

	void getLiteral() {
		System.out.println(Map.of().get("k"));
	}

	void getOrDefaultLiteral() {
		System.out.println(Map.of().getOrDefault("k", null));
	}

	void hashCodeValue() {
		System.out.println(Map.of().hashCode());
	}

	void isEmpty() {
		System.out.println(Map.of().isEmpty());
	}

	void toStringValue() {
		final var text = Map.of().toString();
	}
}
// === end ===

// === case: runtime_empty_set_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiRuntimeEmptySetHazardsNotReportedSliceViolation {
	void clear() {
		final Set<String> none = Collections.emptySet();
		none.clear();
	}

	boolean containsNull() {
		final Set<String> none = Collections.emptySet();
		return none.contains(null);
	}

	boolean remove() {
		final Set<String> none = Collections.emptySet();
		return none.remove("a");
	}
}
// === end ===

// === case: runtime_empty_set_reads ===
// imports: java.util.Collections
// imports: java.util.HashSet
// imports: java.util.Set
class InputSpecificApiRuntimeEmptySetReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Set.of().contains("a"));
	}

	void copyIntoHashSet() {
		final var copy = new HashSet<>(Set.of());
	}

	void forEach() {
		for (var name : Set.of())
			System.out.println(name);
	}
}
// === end ===

// === case: runtime_junit_assertions ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertIterableEquals
// imports: org.junit.Assert
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeJunitAssertionsSliceViolation {
	void actual(List<String> names) {
		assertEquals(names, List.of());
	}

	void expected(List<String> names) {
		assertEquals(List.of("a", "b"), names);
	}

	void iterable(List<String> names) {
		assertIterableEquals(List.of("a", "b"), names);
	}

	void qualified(List<String> names) {
		Assert.assertEquals(List.of("a", "b"), names);
	}
}
// === end ===

// === case: runtime_junit_identity_and_look_alike_not_reported ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNotSame
// imports: static org.junit.jupiter.api.Assertions.assertSame
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeJunitIdentityAndLookAlikeNotReportedSliceViolation {
	static class Checks {
		static void assertEquals(Object expected, Object actual) {
			System.out.println(expected == actual);
		}
	}

	void assertEquals(Object expected, Object actual) {
		System.out.println(expected == actual);
	}

	void lookAlike(List<String> names) {
		assertEquals(Arrays.asList("a"), names);
	}

	void notSame(List<String> names) {
		assertNotSame(Arrays.asList("a"), names);
	}

	void qualifiedLookAlike(List<String> names) {
		Checks.assertEquals(Arrays.asList("a"), names);
	}

	void same(List<String> names) {
		assertSame(Arrays.asList("a"), names);
	}
}
// === end ===

// === case: runtime_junit_other_holder_not_reported ===
// imports: static com.example.Checks.assertEquals
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeJunitOtherHolderNotReportedSliceViolation {
	void m(List<String> names) {
		assertEquals(Arrays.asList("a"), names);
	}
}
// === end ===

// === case: runtime_singleton_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.List
// imports: java.util.Set
class InputSpecificApiRuntimeSingletonHazardsNotReportedSliceViolation {
	void arrayArgument(String[] values) {
		final var one = Collections.singleton(values);
	}

	boolean containsNull() {
		final Set<String> one = Collections.singleton("a");
		return one.contains(null);
	}

	void nullLiteral() {
		final var one = Collections.singleton(null);
	}

	void parameter(String s) {
		final var one = Collections.singleton(s);
	}

	boolean removeNotFound() {
		final Set<String> one = Collections.singleton("a");
		return one.remove("b");
	}

	boolean retainAll() {
		final Set<String> one = Collections.singleton("a");
		return one.retainAll(List.of("a"));
	}
}
// === end ===

// === case: runtime_singleton_list_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeSingletonListHazardsNotReportedSliceViolation {
	void arrayArgument(String[] values) {
		final var one = Collections.singletonList(values);
	}

	boolean containsNull() {
		final List<String> one = Collections.singletonList("a");
		return one.contains(null);
	}

	void finalLocalArray() {
		final String[] values = {"a"};
		final var one = Collections.singletonList(values);
	}

	void freshArrayArgument() {
		final var one = Collections.singletonList(new String[]{"a"});
	}

	void nullLiteral() {
		final var one = Collections.singletonList(null);
	}

	void parameter(String s) {
		final var one = Collections.singletonList(s);
	}

	void replaceAll() {
		final List<String> one = Collections.singletonList("a");
		one.replaceAll(String::trim);
	}

	void sorted() {
		final List<String> one = Collections.singletonList("a");
		one.sort(null);
	}
}
// === end ===

// === case: runtime_singleton_list_reads ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeSingletonListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(List.of("a").contains("b"));
	}

	void forEach() {
		for (var name : List.of("a"))
			System.out.println(name);
	}

	void receiverSize() {
		System.out.println(List.of("a").size());
	}
}
// === end ===

// === case: runtime_singleton_map_hazards_not_reported ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeSingletonMapHazardsNotReportedSliceViolation {
	boolean containsKeyNull() {
		final Map<String, String> one = Collections.singletonMap("k", "v");
		return one.containsKey(null);
	}

	boolean containsValueNull() {
		final Map<String, String> one = Collections.singletonMap("k", "v");
		return one.containsValue(null);
	}

	String getNull() {
		final Map<String, String> one = Collections.singletonMap("k", "v");
		return one.get(null);
	}

	void keyParameter(String key) {
		final var one = Collections.singletonMap(key, "v");
	}

	void nullKey() {
		final var one = Collections.singletonMap(null, "v");
	}

	void nullValue() {
		final var one = Collections.singletonMap("k", null);
	}

	String removeOther() {
		final Map<String, String> one = Collections.singletonMap("k", "v");
		return one.remove("x");
	}

	void valueParameter(String value) {
		final var one = Collections.singletonMap("k", value);
	}
}
// === end ===

// === case: runtime_singleton_map_reads ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeSingletonMapReadsSliceViolation {
	void forEach() {
		Map.of("k", "v").forEach((key, value) -> System.out.println(key));
	}

	void getLiteral() {
		System.out.println(Map.of("k", "v").get("k"));
	}
}
// === end ===

// === case: runtime_singleton_reads ===
// imports: java.util.Collections
// imports: java.util.HashSet
// imports: java.util.Set
class InputSpecificApiRuntimeSingletonReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Set.of("a").contains("a"));
	}

	void copyIntoHashSet() {
		final var copy = new HashSet<>(Set.of("a"));
	}

	void forEach() {
		for (var name : Set.of("a"))
			System.out.println(name);
	}
}
// === end ===

// === case: runtime_static_imported_as_list_not_reported ===
// imports: static java.util.Arrays.asList
class InputSpecificApiRuntimeStaticImportedAsListNotReportedSliceViolation {
	void m() {
		System.out.println(asList("a", "b").size());
	}
}
// === end ===

// === case: runtime_two_safe_calls_on_one_line ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeTwoSafeCallsOnOneLineSliceViolation {
	void m() {
		final var text = "x" + List.of("a") + List.of();
	}
}
// === end ===

// === case: runtime_type_witness_empty_list_not_reported ===
// imports: java.util.Collections
class InputSpecificApiRuntimeTypeWitnessEmptyListNotReportedSliceViolation {
	void m() {
		System.out.println(Collections.<String>emptyList().size());
	}
}
// === end ===

// === case: runtime_unmodifiable_as_list_hazards_not_reported ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeUnmodifiableAsListHazardsNotReportedSliceViolation {
	void arrayArgument(String[] values) {
		final var one = Collections.unmodifiableList(Arrays.asList(values));
	}

	boolean containsNull() {
		final var one = Collections.unmodifiableList(Arrays.asList("a", "b"));
		return one.contains(null);
	}

	void nullElement() {
		final var one = Collections.unmodifiableList(Arrays.asList(null, "b"));
	}

	void parameterElement(String s) {
		final var one = Collections.unmodifiableList(Arrays.asList(s, "b"));
	}

	List<String> returned() {
		return Collections.unmodifiableList(Arrays.asList("a", "b"));
	}

	void setViaLocal() {
		final var one = Collections.unmodifiableList(Arrays.asList("a", "b"));
		one.set(0, "c");
	}
}
// === end ===

// === case: runtime_unmodifiable_as_list_reads ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiRuntimeUnmodifiableAsListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(List.of("a", "b").contains("c"));
	}

	void empty() {
		final var none = List.of();
	}

	void forEach() {
		for (var name : List.of("a", "b"))
			System.out.println(name);
	}

	void receiverSize() {
		System.out.println(List.of("a", "b").size());
	}
}
// === end ===