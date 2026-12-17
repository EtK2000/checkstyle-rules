// === case: record_accessor_is_refused_when_its_name_is_interrupted ===
// imports: java.util.List
// skip-reason: cannot replace the type: a record component and its accessor cannot be rewritten as one edit
class InputCollectionInterfaceInterruptedAccessorSliceViolation {
	private record Rows(List<String> items) {
		@Override
		public /* q */ List<String> items() {
			return items;
		}
	}
}
// === end ===

// === case: record_component_flags_once_with_a_compact_constructor_warns ===
// imports: java.util.ArrayList
record InputCollectionInterfaceCompactCtorSliceViolation(ArrayList<String> rows) {
	InputCollectionInterfaceCompactCtorSliceViolation {
		rows = new ArrayList<>(rows);
	}
}
// === end ===

// === case: record_component_is_refused_when_its_name_is_interrupted ===
// imports: java.util.List
// skip-reason: cannot replace the type: a record component and its accessor cannot be rewritten as one edit
class InputCollectionInterfaceInterruptedComponentSliceViolation {
	private record Rows(/* q */ List<String> items) {}
}
// === end ===