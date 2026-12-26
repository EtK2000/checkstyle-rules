// === case: to_array_qualified ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayQualifiedSliceViolation {
	void toArrayQualified(List<String> list) {
		final var arr = list.toArray(String[]::new);
	}
}
// === end ===

// === case: unmodifiable_as_list_fresh_string_arrays ===
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListFreshStringArraysSliceViolation {
	void three() {
		final var list = List.of("a", "b", "c");
	}

	void two() {
		final var list = List.of("a", "b");
	}
}
// === end ===