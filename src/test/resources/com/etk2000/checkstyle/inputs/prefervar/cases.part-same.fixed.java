// === case: exact_switch_same_class_arms_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactSwitchSameClassArmsConvertsSliceViolation {
	void m(int key) {
		final var items = switch (key) {
			case 1 -> new ArrayList<String>();
			default -> new ArrayList<String>(16);
		};
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_fqcn_different_spelling_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToTheSameFqcnDifferentSpellingConvertsSliceViolation {
	void m(boolean flag) {
		var items = new ArrayList<String>();
		if (flag)
			items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_fqcn_different_spelling_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedToTheSameFqcnDifferentSpellingOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>();
		if (flag)
			items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: sibling_block_same_name_reassignment ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarSiblingBlockSameNameReassignmentSliceViolation {
	void m(boolean flag) {
		if (flag) {
			List<String> items = new ArrayList<>();
			items = new LinkedList<>();
			System.out.println(items);
		}
		final List<String> items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===