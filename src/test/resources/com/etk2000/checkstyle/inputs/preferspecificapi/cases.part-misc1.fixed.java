// === case: as_list_fresh_string_arrays ===
// imports: java.util.List
class InputSpecificApiArraysAsListFreshStringArraysSliceViolation {
	void three() {
		final var list = List.of("a", "b", "c");
	}

	void two() {
		final var list = List.of("a", "b");
	}
}
// === end ===

// === case: equals_empty_qualified_string_parameter ===
class InputSpecificApiStringMethodEqualsEmptyQualifiedStringParameterSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===