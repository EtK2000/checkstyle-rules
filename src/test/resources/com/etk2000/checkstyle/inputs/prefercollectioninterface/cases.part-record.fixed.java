// === case: record_component_flags_once_with_a_compact_constructor_warns ===
// imports: java.util.ArrayList
record InputCollectionInterfaceCompactCtorSliceViolation(ArrayList<String> rows) {
	InputCollectionInterfaceCompactCtorSliceViolation {
		rows = new ArrayList<>(rows);
	}
}
// === end ===