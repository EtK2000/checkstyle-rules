package com.etk2000.checkstyle.inputs.controlflowbraces;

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