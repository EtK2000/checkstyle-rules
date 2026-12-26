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
class InputSpecificApiRuntimeEmptyListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Collections.emptyList().contains("a")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}

	void copyIntoArrayList() {
		final var copy = new ArrayList<>(Collections.emptyList()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}

	void forEach() {
		for (var name : Collections.emptyList()) // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
			System.out.println(name);
	}

	void isEmpty() {
		System.out.println(Collections.emptyList().isEmpty()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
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
// imports: java.util.TreeMap
class InputSpecificApiRuntimeEmptyMapReadsSliceViolation {
	void containsKeyLiteral() {
		System.out.println(Collections.emptyMap().containsKey("k")); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void containsValueLiteral() {
		System.out.println(Collections.emptyMap().containsValue("v")); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void copyIntoHashMap() {
		final var copy = new HashMap<>(Collections.emptyMap()); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void copyIntoLinkedHashMap() {
		final var copy = new LinkedHashMap<>(Collections.emptyMap()); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void copyIntoTreeMap() {
		final var copy = new TreeMap<>(Collections.emptyMap()); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void forEach() {
		Collections.emptyMap().forEach((key, value) -> System.out.println(key)); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void getLiteral() {
		System.out.println(Collections.emptyMap().get("k")); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void getOrDefaultLiteral() {
		System.out.println(Collections.emptyMap().getOrDefault("k", null)); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void hashCodeValue() {
		System.out.println(Collections.emptyMap().hashCode()); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void isEmpty() {
		System.out.println(Collections.emptyMap().isEmpty()); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}

	void toStringValue() {
		final var text = Collections.emptyMap().toString(); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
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
class InputSpecificApiRuntimeEmptySetReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Collections.emptySet().contains("a")); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of()' instead of 'Collections.emptySet()'.
	}

	void copyIntoHashSet() {
		final var copy = new HashSet<>(Collections.emptySet()); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of()' instead of 'Collections.emptySet()'.
	}

	void forEach() {
		for (var name : Collections.emptySet()) // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of()' instead of 'Collections.emptySet()'.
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
		assertEquals(names, Collections.emptyList()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}

	void expected(List<String> names) {
		assertEquals(Arrays.asList("a", "b"), names); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void iterable(List<String> names) {
		assertIterableEquals(Arrays.asList("a", "b"), names); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void qualified(List<String> names) {
		Assert.assertEquals(Arrays.asList("a", "b"), names); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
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
class InputSpecificApiRuntimeSingletonListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Collections.singletonList("a").contains("b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Collections.singletonList(...)'.
	}

	void forEach() {
		for (var name : Collections.singletonList("a")) // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Collections.singletonList(...)'.
			System.out.println(name);
	}

	void receiverSize() {
		System.out.println(Collections.singletonList("a").size()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Collections.singletonList(...)'.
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
class InputSpecificApiRuntimeSingletonMapReadsSliceViolation {
	void forEach() {
		Collections.singletonMap("k", "v").forEach((key, value) -> System.out.println(key)); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of(...)' instead of 'Collections.singletonMap(...)'.
	}

	void getLiteral() {
		System.out.println(Collections.singletonMap("k", "v").get("k")); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of(...)' instead of 'Collections.singletonMap(...)'.
	}
}
// === end ===

// === case: runtime_singleton_reads ===
// imports: java.util.Collections
// imports: java.util.HashSet
class InputSpecificApiRuntimeSingletonReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Collections.singleton("a").contains("a")); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of(...)' instead of 'Collections.singleton(...)'.
	}

	void copyIntoHashSet() {
		final var copy = new HashSet<>(Collections.singleton("a")); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of(...)' instead of 'Collections.singleton(...)'.
	}

	void forEach() {
		for (var name : Collections.singleton("a")) // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of(...)' instead of 'Collections.singleton(...)'.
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
class InputSpecificApiRuntimeTwoSafeCallsOnOneLineSliceViolation {
	void m() {
		final var text = "x" + Arrays.asList("a") + Collections.emptyList(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'. // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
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
class InputSpecificApiRuntimeUnmodifiableAsListReadsSliceViolation {
	void containsLiteral() {
		System.out.println(Collections.unmodifiableList(Arrays.asList("a", "b")).contains("c")); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}

	void empty() {
		final var none = Collections.unmodifiableList(Arrays.asList()); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}

	void forEach() {
		for (var name : Collections.unmodifiableList(Arrays.asList("a", "b"))) // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
			System.out.println(name);
	}

	void receiverSize() {
		System.out.println(Collections.unmodifiableList(Arrays.asList("a", "b")).size()); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===