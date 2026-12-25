package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: braced_body_do_after_two_statements_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterTwoStatementsSplitsLineSliceViolation {
	void m(int x, int y) {
		--y;
		++y;
		do --x;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_false_while_in_body ===
class InputControlFlowBracesOnDoLineFalseWhileInBodySliceViolation {
	void m() {
		final var whileTimer = 5;
		var whileVar = 0;
		do ++whileVar;
		while (whileTimer > 0);
	}
}
// === end ===

// === case: on_do_line_nested_do_while_terminator ===
class InputControlFlowBracesOnDoLineNestedDoWhileTerminatorSliceViolation {
	void m(int x) {
		do {
			do {
				--x;
				++x;
			} while (x > 5);
		} while (x > 0);
	}
}
// === end ===

// === case: on_do_line_preceded_by_sibling_do_while ===
// skip-reason: cannot reshape the do-while: it shares its line with another do-while
class InputControlFlowBracesOnDoLinePrecededBySiblingDoWhileSliceViolation {
	void m(int x, int y) {
		do; while (x > 0);
		do --y;
		while (y > 0);
	}
}
// === end ===

// === case: on_do_line_sibling_while_loop_after_terminator ===
class InputControlFlowBracesOnDoLineSiblingWhileLoopAfterTerminatorSliceViolation {
	void m(int x, int y) {
		do --x;
		while (x > 0);
		while (y > 0) { --y; }
	}
}
// === end ===

// === case: on_do_line_while_nested_in_braced_body ===
class InputControlFlowBracesOnDoLineWhileNestedInBracedBodySliceViolation {
	void m(int x, int d) {
		do {
			if (d > 0) {
				--x;
				while (d > 0) { --d; }
			}
		} while (x > 0);
	}
}
// === end ===

// === case: on_do_line_while_nested_in_condition_lambda ===
// imports: java.util.function.BooleanSupplier
class InputControlFlowBracesOnDoLineWhileNestedInConditionLambdaSliceViolation {
	private boolean a, c;

	private void b() { }

	void m() {
		do b();
		while (test(() -> {
			if (a) { b(); }
			while (c) { b(); }
			return true;
		}));
	}

	private boolean test(BooleanSupplier s) {
		return s.getAsBoolean();
	}
}
// === end ===