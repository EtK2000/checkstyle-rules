package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: unnecessary_braces_for_loops ===
// imports: java.util.List
class InputControlFlowBracesUnnecessaryBracesForLoopsSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i)
			System.out.println(i);

		final var list = List.of("a", "b");
		for (var item : list)
			System.out.println(item);
	}
}
// === end ===