package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: hidden_code_after_do_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterDoBodySliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x; /* first \u002a\u002f while (x > 0); do ++x; /* second */
		while (x > 0);
	}
}
// === end ===

// === case: hidden_code_after_do_body_in_braces ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterDoBodyInBracesSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* first \u002a\u002f x -= 7; /* second */
		} while (x > 0);
	}
}
// === end ===

// === case: hidden_code_after_else_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterElseBodySliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else // violation: Multi-line control flow body must have braces.
			while (x > -5)
				++x; /* first \u002a\u002f x += 7; /* second */
	}
}
// === end ===

// === case: hidden_code_after_else_body_in_braces ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterElseBodyInBracesSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else { // violation: Remove the unnecessary braces from the single-line control flow body.
			++x; /* first \u002a\u002f x += 7; /* second */
		}
	}
}
// === end ===

// === case: hidden_code_after_escaped_line_break ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterEscapedLineBreakSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; // first \u000a x += 7;
		}
	}
}
// === end ===

// === case: hidden_code_after_for_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterForBodySliceViolation {
	void m(int x) {
		for (var i = 0; i < 3; ++i) // violation: Multi-line control flow body must have braces.
			if (x > i)
				--x; /* first \u002a\u002f x += 7; /* second */
	}
}
// === end ===

// === case: hidden_code_after_if_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterIfBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x; /* first \u002a\u002f x += 7; /* second */
	}
}
// === end ===

// === case: hidden_code_after_if_body_in_braces ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterIfBodyInBracesSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* first \u002a\u002f x += 7; /* second */
		}
	}
}
// === end ===

// === case: hidden_code_after_if_header ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterIfHeaderSliceViolation {
	void m(int x) {
		if (x > 0) /* first \u002a\u002f x += 7; /* second */ // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: hidden_code_after_if_header_closing_a_comment ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterIfHeaderClosingACommentSliceViolation {
	void m(int x) {
		/* the guard
		   isn't */ if (x > 0) /* first \u002a\u002f x += 7; /* second */ // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: hidden_code_after_multiline_if_header ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterMultilineIfHeaderSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Multi-line control flow body must have braces.
				&& b) /* first \u002a\u002f x += 7; /* second */
			x = x
					+ 1;
	}
}
// === end ===

// === case: hidden_code_after_one_liner_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterOneLinerBodySliceViolation {
	private static void run(Runnable action) {
		action.run();
	}

	void m(int x) {
		if (x > 0) run(() -> { // violation: Control flow body must be on its own line.
			System.out.println(x);
		}); /* first \u002a\u002f x += 7; /* second */
	}
}
// === end ===

// === case: hidden_code_after_while_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeAfterWhileBodySliceViolation {
	void m(int x) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x; /* first \u002a\u002f x -= 7; /* second */
	}
}
// === end ===

// === case: hidden_code_boundary_escaped_end_in_line_comment ===
class InputControlFlowBracesHiddenCodeBoundaryEscapedEndInLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) // guard \u002a\u002f // violation: Multi-line control flow body must have braces.
			if (x > 5) // inner \u002a\u002f
				--x; // body \u002a\u002f
	}
}
// === end ===

// === case: hidden_code_boundary_harmless_escape ===
class InputControlFlowBracesHiddenCodeBoundaryHarmlessEscapeSliceViolation {
	void m(int x) {
		if (x > 0) /* guard \u0041 */ // violation: Multi-line control flow body must have braces.
			if (x > 5) /* inner \u0041 */
				--x; /* body \u0041 */
	}
}
// === end ===

// === case: hidden_code_boundary_harmless_escape_in_braces ===
class InputControlFlowBracesHiddenCodeBoundaryHarmlessEscapeInBracesSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* body \u0041 */
		}
	}
}
// === end ===

// === case: hidden_code_boundary_past_the_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeBoundaryPastTheBodySliceViolation {
	void m(int x) {
		++x; /* before \u002a\u002f x += 7; /* second */
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
		++x; /* after \u002a\u002f x += 7; /* second */
	}
}
// === end ===

// === case: hidden_code_inside_if_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesHiddenCodeInsideIfBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x; /* first \u002a\u002f else ++x; if (x < 9) x += 7; /* second */
			else
				x = 0;
	}
}
// === end ===