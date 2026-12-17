// === case: field_assigned_above_shadowing_local ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarFieldAssignedAboveShadowingLocalSliceViolation {
	private List<String> items = new ArrayList<>();

	void m() {
		items = new LinkedList<>();
		final List<String> items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: final_class_shortcut_fully_qualified_warns ===
// imports: java.time.Duration
class InputPreferVarFinalClassShortcutFullyQualifiedWarnsSliceViolation {
	void m(Holder holder) {
		final Duration total = holder.total;
		System.out.println(total);
	}
}
// === end ===

// === case: multi_dim_array ===
class InputPreferVarMultiDimArraySliceViolation {
	void m() {
		final var m = new int[3][3];
	}
}
// === end ===