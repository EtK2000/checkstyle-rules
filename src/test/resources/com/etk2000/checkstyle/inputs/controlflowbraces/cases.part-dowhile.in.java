package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: do_while_tier2_assign_unary_minus_rhs ===
class InputControlFlowBracesDoWhileTier2AssignUnaryMinusRhsSliceViolation {
	void m(int x) {
		do x = -x; while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier2_while_same_line_list_add ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier2WhileSameLineListAddSliceViolation {
	void m() {
		final var list = List.of("a");
		do list.add("b"); while (list.size() < 10); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier2_while_same_line_simple ===
class InputControlFlowBracesDoWhileTier2WhileSameLineSimpleSliceViolation {
	void m(int x) {
		do --x; while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_as_tier2_complex_rhs ===
class InputControlFlowBracesDoWhileTier3AsTier2ComplexRhsSliceViolation {
	void m(int x, int y) {
		do x += 5 * y; // violation: Control flow body must be on its own line.
		while (x < 100);
	}
}
// === end ===

// === case: do_while_tier3_as_tier2_dotted_chain ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3AsTier2DottedChainSliceViolation {
	void m() {
		final var list = List.of("a");
		do list.subList(0, 1).clear(); // violation: Control flow body must be on its own line.
		while (!list.isEmpty());
	}
}
// === end ===

// === case: do_while_tier3_assign_chained_rhs ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3AssignChainedRhsSliceViolation {
	void m(int x) {
		final var list = List.of("a");
		do x = list.subList(0, 1).size(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_assign_new_rhs ===
class InputControlFlowBracesDoWhileTier3AssignNewRhsSliceViolation {
	void m(int x, Object o) {
		do o = new Object(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_assign ===
class InputControlFlowBracesDoWhileTier3OneLinerAssignSliceViolation {
	void m(int x, int y) {
		do x = x + y; while (x < 100); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_for ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedForSliceViolation {
	void m(int x) {
		do for (;;) { break; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if_block_comment_brace ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfBlockCommentBraceSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } /* } */ while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if_while_on_next_line ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfWhileOnNextLineSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_switch ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedSwitchSliceViolation {
	void m(int x) {
		do switch (x) { default -> --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_synchronized ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedSynchronizedSliceViolation {
	void m(int x) {
		final var lock = new Object();
		do synchronized (lock) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_try_with_resources ===
// imports: java.io.StringReader
class InputControlFlowBracesDoWhileTier3OneLinerBracedTryWithResourcesSliceViolation {
	void m(int x) {
		do try (var r = new StringReader("a")) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_while ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedWhileSliceViolation {
	void m(int x) {
		do while (x > 5) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_dotted_chain ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3OneLinerDottedChainSliceViolation {
	void m(int x) {
		final var list = List.of("a");
		do list.subList(0, 1).clear(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_new ===
class InputControlFlowBracesDoWhileTier3OneLinerNewSliceViolation {
	void m(int x) {
		do new Object(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_while_same_line_chained_call ===
class InputControlFlowBracesDoWhileTier3WhileSameLineChainedCallSliceViolation {
	void m(int x) {
		do // violation: Do-while 'while' clause must be on its own line.
			x = text().trim().length(); while (x > 0);
	}

	private String text() {
		return " a ";
	}
}
// === end ===

// === case: do_while_tier3_while_same_line_complex_rhs ===
class InputControlFlowBracesDoWhileTier3WhileSameLineComplexRhsSliceViolation {
	void m(int x, int y) {
		do // violation: Do-while 'while' clause must be on its own line.
			x = x + y; while (x < 100);
	}
}
// === end ===

// === case: on_do_line_block_comment_opens ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOnDoLineBlockCommentOpensSliceViolation {
	void m(int x) {
		do /* multi // violation: Do-while body must be on the 'do' line.
		   line */
			x = 5;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_call_ending_in_do_word ===
class InputControlFlowBracesOnDoLineBodyCallEndingInDoWordSliceViolation {
	void m(int x) {
		do undo(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}

	private void undo() { }
}
// === end ===

// === case: on_do_line_body_call_starting_with_do_word ===
class InputControlFlowBracesOnDoLineBodyCallStartingWithDoWordSliceViolation {
	private void doWork() { }

	void m(int x) {
		do doWork(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_body_call_supplementary_after_do_word ===
class InputControlFlowBracesOnDoLineBodyCallSupplementaryAfterDoWordSliceViolation {
	private void do𝐀() { }

	void m(int x) {
		do do𝐀(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_body_call_supplementary_before_do_word ===
class InputControlFlowBracesOnDoLineBodyCallSupplementaryBeforeDoWordSliceViolation {
	void m(int x) {
		do 𝐀do(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}

	private void 𝐀do() { }
}
// === end ===

// === case: on_do_line_body_runs_onto_while_line ===
// skip-reason: cannot reshape the do-while body: it runs onto the line its closing while shares
// imports: java.util.List
class InputControlFlowBracesOnDoLineBodyRunsOntoWhileLineSliceViolation {
	void m(List<Integer> list) {
		do list // violation: Multi-line control flow body must have braces.
				.add(1); while (list.size() < 10);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines ===
// skip-reason: cannot reshape the do-while body: it does not end in a semicolon
class InputControlFlowBracesOnDoLineBodySpansLinesSliceViolation {
	void m(int x) {
		do x = x // violation: Multi-line control flow body must have braces.
				+ 1;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_starting_with_while_word ===
class InputControlFlowBracesOnDoLineBodyStartingWithWhileWordSliceViolation {
	void m(int x) {
		var whileCount = 0;
		do whileCount = x + 1; // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_comment_line_before_while ===
class InputControlFlowBracesOnDoLineCommentLineBeforeWhileSliceViolation {
	void m(int x, int y) {
		do x = x + y; // violation: Control flow body must be on its own line.
		// keep going
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_false_while_in_body ===
class InputControlFlowBracesOnDoLineFalseWhileInBodySliceViolation {
	void m() {
		final int whileTimer = 5;
		var whileVar = 0;
		do ++whileVar; while (whileTimer > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_nested_do_while_terminator ===
class InputControlFlowBracesOnDoLineNestedDoWhileTerminatorSliceViolation {
	void m(int x) {
		do do { --x; ++x; } while (x > 5); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: on_do_line_preceded_by_sibling_do_while ===
// skip-reason: cannot reshape the do-while: it shares its line with another do-while
class InputControlFlowBracesOnDoLinePrecededBySiblingDoWhileSliceViolation {
	void m(int x, int y) {
		do; while (x > 0); do --y; while (y > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_sibling_while_loop_after_terminator ===
class InputControlFlowBracesOnDoLineSiblingWhileLoopAfterTerminatorSliceViolation {
	void m(int x, int y) {
		do --x; while (x > 0); while (y > 0) { --y; } // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_while_deeper_indent ===
class InputControlFlowBracesOnDoLineWhileDeeperIndentSliceViolation {
	void m(int x, int y) {
		do x = x + y; // violation: Control flow body must be on its own line.
			while (x < 100);
	}
}
// === end ===

// === case: on_do_line_while_inside_comment_body ===
class InputControlFlowBracesOnDoLineWhileInsideCommentBodySliceViolation {
	void m(int x, int y) {
		do x = x + y; // ; while // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_while_inside_string_body ===
// imports: java.util.List
class InputControlFlowBracesOnDoLineWhileInsideStringBodySliceViolation {
	void m(List<String> list) {
		String s;
		do s = list.getFirst().replace("; while", ""); // violation: Control flow body must be on its own line.
		while (s != null);
	}
}
// === end ===

// === case: on_do_line_while_nested_in_braced_body ===
class InputControlFlowBracesOnDoLineWhileNestedInBracedBodySliceViolation {
	void m(int x, int d) {
		do if (d > 0) { --x; while (d > 0) { --d; } } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: on_do_line_while_nested_in_condition_lambda ===
// imports: java.util.function.BooleanSupplier
class InputControlFlowBracesOnDoLineWhileNestedInConditionLambdaSliceViolation {
	private boolean a, c;

	private void b() { }

	void m() {
		do b(); while (test(() -> { if (a) { b(); } while (c) { b(); } return true; })); // violation: Do-while 'while' clause must be on its own line.
	}

	private boolean test(BooleanSupplier s) {
		return s.getAsBoolean();
	}
}
// === end ===

// === case: on_do_line_while_word_inside_body ===
class InputControlFlowBracesOnDoLineWhileWordInsideBodySliceViolation {
	void m(int x) {
		final var whileCount = 0;
		do x = whileCount + 1; // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===