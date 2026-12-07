package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: one_liner_after_block_comment_close_reading_do ===
class InputControlFlowBracesOneLinerAfterBlockCommentCloseReadingDoSliceViolation {
	void m(int x) {
		/* note:
		do the decrement */ if (x > 0) --x; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_comment_below_statement_keeps_comment ===
class InputControlFlowBracesOneLinerAfterCommentBelowStatementKeepsCommentSliceViolation {
	void m(int x) {
		a();
		/* note */ if (x > 0) b(); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_statement_body_spanning_lines ===
class InputControlFlowBracesOneLinerAfterStatementBodySpanningLinesSliceViolation {
	void m(boolean flag) {
		a(); if (flag) b( // violation: Control flow body must be on its own line.
				1
		);
	}
}
// === end ===

// === case: one_liner_after_statement_for ===
class InputControlFlowBracesOneLinerAfterStatementForSliceViolation {
	void m() {
		a(); for (var i = 0; i < 10; ++i) b(i); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_statement_if ===
class InputControlFlowBracesOneLinerAfterStatementIfSliceViolation {
	void m(boolean flag) {
		a(); if (flag) b(); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_statement_labeled_for ===
class InputControlFlowBracesOneLinerAfterStatementLabeledForSliceViolation {
	void m() {
		a(); outer: for (var i = 0; i < 10; ++i) b(i); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_statement_spanning_lines ===
class InputControlFlowBracesOneLinerAfterStatementSpanningLinesSliceViolation {
	void m(boolean flag) {
		a(
				1
		); if (flag) b(); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_after_statement_while ===
class InputControlFlowBracesOneLinerAfterStatementWhileSliceViolation {
	void m(boolean flag) {
		a(); while (flag) b(); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_body_spanning_lines ===
class InputControlFlowBracesOneLinerBodySpanningLinesSliceViolation {
	void m(int x) {
		if (x > 0) for (var i = 0; i < 10; ++i) // violation: Control flow body must be on its own line.
			System.out.println(i);
	}
}
// === end ===

// === case: one_liner_comments_and_header_braces ===
class InputControlFlowBracesOneLinerCommentsAndHeaderBracesSliceViolation {
	void m(int x) {
		for (var s : new String[]{"a"}) System.out.println(s); // violation: Control flow body must be on its own line.
		if (x > 0) /* pre */ --x; // violation: Control flow body must be on its own line.
		if (x > 1) --x; // note // violation: Control flow body must be on its own line.
		if (x > 2) --x; /* note */ // violation: Control flow body must be on its own line.
		if (x > 3) --x; ++x; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_cuddled_else ===
class InputControlFlowBracesOneLinerCuddledElseSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		} else --x; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_do_while_body ===
class InputControlFlowBracesOneLinerDoWhileBodySliceViolation {
	private InputControlFlowBracesOneLinerDoWhileBodySliceViolation helper() {
		return this;
	}

	void m(int x) {
		if (x > 0) do // violation: Control flow body must be on its own line.
			x = helper().value();
		while (x > 0);
	}

	private int value() {
		return 0;
	}
}
// === end ===

// === case: one_liner_dotted_continuation_body ===
// imports: java.util.List
class InputControlFlowBracesOneLinerDottedContinuationBodySliceViolation {
	void m(int x, List<Integer> list) {
		if (x > 0) list // violation: Control flow body must be on its own line.
				.add(1);
	}
}
// === end ===

// === case: one_liner_else_text_block_blank_line ===
class InputControlFlowBracesOneLinerElseTextBlockBlankLineSliceViolation {
	private boolean a;
	private String s;

	private void b() { }

	void m() {
		if (a) b(); // violation: Control flow body must be on its own line.
		else s = """

				t
				"""; // violation@opener: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_else_with_trailing_statement ===
class InputControlFlowBracesOneLinerElseWithTrailingStatementSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
		else for (var i = 0; i < 2; ++i) // violation: Control flow body must be on its own line.
			--x; System.out.println(x);
	}
}
// === end ===

// === case: one_liner_for_loop ===
class InputControlFlowBracesOneLinerForLoopSliceViolation {
	void m() {
		for (int i = 0; i < 10; ++i) System.out.println(i); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_if_else_if_same_line ===
class InputControlFlowBracesOneLinerIfElseIfSameLineSliceViolation {
	void m(int x) {
		if (x > 0) --x; else if (x < 0) ++x; // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_if_else_same_line ===
class InputControlFlowBracesOneLinerIfElseSameLineSliceViolation {
	void m(int x) {
		if (x > 0) --x; else ++x; // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_if_statement ===
class InputControlFlowBracesOneLinerIfStatementSliceViolation {
	void m(int x) {
		if (x > 0) --x; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_if_with_else_on_next_line ===
class InputControlFlowBracesOneLinerIfWithElseOnNextLineSliceViolation {
	void m(int x) {
		if (x > 0) --x; // violation: Control flow body must be on its own line.
		else
			++x;
	}
}
// === end ===

// === case: one_liner_lambda_block_body ===
class InputControlFlowBracesOneLinerLambdaBlockBodySliceViolation {
	private static void run(Runnable action) {
		action.run();
	}

	void m(int x) {
		if (x > 0) run(() -> { // violation: Control flow body must be on its own line.
			System.out.println(x);

			System.out.println(-x);
		});
	}
}
// === end ===

// === case: one_liner_multi_line_body_then_else ===
class InputControlFlowBracesOneLinerMultiLineBodyThenElseSliceViolation {
	void m(int x) {
		if (x > 0) for (var i = 0; i < 2; ++i) // violation: Control flow body must be on its own line.
			--x; else {
			++x;
			System.out.println(x);
		}
	}
}
// === end ===

// === case: one_liner_multi_line_body_then_statement ===
class InputControlFlowBracesOneLinerMultiLineBodyThenStatementSliceViolation {
	private static void log(int value) {
		System.out.println(value);
	}

	private static void run(Runnable action) {
		action.run();
	}

	void m(int x) {
		if (x > 0) run(() -> { // violation: Control flow body must be on its own line.
			log(x);
		}); log(-x);
	}
}
// === end ===

// === case: one_liner_multi_line_body_unterminated_block_comment ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOneLinerMultiLineBodyUnterminatedBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) x = x // violation: Control flow body must be on its own line.
				+ 1; /* multi
				       line */
		System.out.println(x);
	}
}
// === end ===

// === case: one_liner_multiline_header_for ===
// skip-reason: cannot reshape the body: the control flow header spans multiple lines
class InputControlFlowBracesOneLinerMultilineHeaderForSliceViolation {
	void m(int[] values, int x) {
		for (var i = 0; // violation: Control flow body must be on its own line.
				i < values.length; ++i) x += values[i];
	}
}
// === end ===

// === case: one_liner_multiline_header_if ===
// skip-reason: cannot reshape the body: the control flow header spans multiple lines
class InputControlFlowBracesOneLinerMultilineHeaderIfSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Control flow body must be on its own line.
				&& b) --x;
	}
}
// === end ===

// === case: one_liner_multiline_header_while ===
// skip-reason: cannot reshape the body: the control flow header spans multiple lines
class InputControlFlowBracesOneLinerMultilineHeaderWhileSliceViolation {
	void m(boolean a, int x) {
		while (a // violation: Control flow body must be on its own line.
				&& x > 0) --x;
	}
}
// === end ===

// === case: one_liner_nested_for ===
class InputControlFlowBracesOneLinerNestedForSliceViolation {
	void m() {
		for (var i = 0; i < 3; ++i) for (var j = 0; j < 3; ++j) System.out.println(i + j); // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_nested_if ===
class InputControlFlowBracesOneLinerNestedIfSliceViolation {
	void m(int x) {
		if (x > 0) if (x > 5) --x; // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_nested_if_with_else ===
class InputControlFlowBracesOneLinerNestedIfWithElseSliceViolation {
	void m(int x) {
		if (x > 0) if (x > 5) --x; else ++x; // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_semicolon_on_next_line ===
class InputControlFlowBracesOneLinerSemicolonOnNextLineSliceViolation {
	void m(int x) {
		if (x > 0) System.out.println(x) // violation: Control flow body must be on its own line.
				;
	}
}
// === end ===

// === case: one_liner_statement_kinds ===
class InputControlFlowBracesOneLinerStatementKindsSliceViolation {
	void m(int x) {
		int[] arr = {1, 2};
		var name = "a";
		if (x > 0) return; // violation: Control flow body must be on its own line.
		if (x < 0) throw new IllegalStateException(); // violation: Control flow body must be on its own line.
		if (x > 5) arr = new int[]{3, 4}; // violation: Control flow body must be on its own line.
		if (x > 6) name = ";"; // violation: Control flow body must be on its own line.
		if (x > 7) System.out.println(/* ; */ name + arr.length); // violation: Control flow body must be on its own line.
		while (x > 8) break; // violation: Control flow body must be on its own line.
		for (var i = 0; i < x; ++i) continue; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_supplementary_char ===
class InputControlFlowBracesOneLinerSupplementaryCharSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0) System.out.println(𝐀); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_supplementary_char_before_else ===
class InputControlFlowBracesOneLinerSupplementaryCharBeforeElseSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0) --𝐀; else ++𝐀; // violation: Control flow body must be on its own line. // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_switch_body ===
class InputControlFlowBracesOneLinerSwitchBodySliceViolation {
	void m(int x) {
		if (x > 0) switch (x) { // violation: Control flow body must be on its own line.
			case 1 -> System.out.println(1);
			default -> System.out.println(x);
		}
	}
}
// === end ===

// === case: one_liner_tab_after_keyword ===
class InputControlFlowBracesOneLinerTabAfterKeywordSliceViolation {
	void m(int x) {
		if	(x > 0) --x; // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_text_block_body ===
class InputControlFlowBracesOneLinerTextBlockBodySliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) s = """
				text
				"""; // violation@opener: Control flow body must be on its own line.
		System.out.println(s);
	}
}
// === end ===

// === case: one_liner_try_body ===
class InputControlFlowBracesOneLinerTryBodySliceViolation {
	void m(int x) {
		if (x > 0) try { // violation: Control flow body must be on its own line.
			System.out.println(x);
		}
		finally {
			System.out.println(-x);
		}
	}
}
// === end ===

// === case: one_liner_while_loop ===
class InputControlFlowBracesOneLinerWhileLoopSliceViolation {
	void m(int x) {
		while (x > 0) --x; // violation: Control flow body must be on its own line.
	}
}
// === end ===