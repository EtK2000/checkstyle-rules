// === case: generic_type ===
// imports: java.util.List
class InputPreferVarGenericTypeSliceViolation {
	void m() {
		final var l = List.of();
	}
}
// === end ===

// === case: nested_generic ===
// imports: java.util.Map
class InputPreferVarNestedGenericSliceViolation {
	void m() {
		final var map = Map.of();
	}
}
// === end ===

// === case: static_call_generic_var ===
// imports: java.util.Collections
// imports: java.util.List
// imports: java.util.Optional
class InputPreferVarReflectionStaticCallGenericVarSliceViolation {
	void m() {
		final var list = List.of();
		final var opt = Optional.empty();
	}
}
// === end ===

// === case: wildcard_generic ===
// imports: java.util.List
class InputPreferVarWildcardGenericSliceViolation {
	void m() {
		final var l = List.of();
	}
}
// === end ===