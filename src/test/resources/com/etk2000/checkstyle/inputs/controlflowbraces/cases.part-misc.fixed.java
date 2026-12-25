package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: brace_on_own_line_do_body_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoBodyOnBraceLineSliceViolation {
	void m(int x) {
		do { --x;
		} while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_comment_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoCommentOnBraceLineSliceViolation {
	void m(int x) {
		do {
			/* note */
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_with_comment_on_do_and_body ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoWithCommentOnDoAndBodySliceViolation {
	void m(int x) {
		do { // note
			--x; // pending
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_with_comment_on_do_and_brace ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoWithCommentOnDoAndBraceSliceViolation {
	void m(int x) {
		do { // note
			// brace note
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_if_body_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineIfBodyOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) { --x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_close_brace_after_text_block ===
class InputControlFlowBracesBraceOnOwnLineIfCloseBraceAfterTextBlockSliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) {
			s = """
} """;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: brace_on_own_line_if_close_brace_cuddled_after_do_while ===
class InputControlFlowBracesBraceOnOwnLineIfCloseBraceCuddledAfterDoWhileSliceViolation {
	void m(boolean b, int x) {
		if (b) {
			do --x;
			while (x > 0);
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_close_brace_cuddled ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderCloseBraceCuddledSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			do --x;
			while (x > 0);
		}
	}
}
// === end ===

// === case: braced_body_no_line_opens_with_close_brace ===
// skip-reason: cannot reshape the body: the block does not end where the body does
class InputControlFlowBracesBracedBodyNoLineOpensWithCloseBraceSliceViolation {
	void m(int x) {
		do {
			x = x
					- 1;
		} while (x > 0); } }
// === end ===

// === case: braced_body_spans_lines_before_cuddled_close_brace ===
// skip-reason: cannot remove the braces: the do-while body spans multiple lines
class InputControlFlowBracesBracedBodySpansLinesBeforeCuddledCloseBraceSliceViolation {
	void m(int x) {
		do {
			x = x
					- 1;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_tier3_this_chained_call ===
class InputControlFlowBracesBracedTier3ThisChainedCallSliceViolation {
	private void chain() { }

	private InputControlFlowBracesBracedTier3ThisChainedCallSliceViolation helper() {
		return this;
	}

	void m(int x) {
		do
			helper().chain();
		while (x > 0);
	}
}
// === end ===

// === case: missing_braces_text_block_opens_after_body ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesMissingBracesTextBlockOpensAfterBodySliceViolation {
	void m(String s, int x) {
		if (x > 0) {
			x = x
					+ 1;
		}
		s = """
				t
				""";
	}
}
// === end ===

// === case: nested_inner_for_with_if ===
class InputControlFlowBracesNestedInnerForWithIfSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (var i = 0; i < x; ++i) {
				if (i > 0)
					System.out.println(i);
			}
		}
	}
}
// === end ===

// === case: non_do_while_one_liners ===
// imports: java.util.List
class InputControlFlowBracesNonDoWhileOneLinersSliceViolation {
	void elseOneLiner(int x) {
		if (x > 0)
			System.out.println("positive");
		else
			System.out.println("negative");
	}

	void method(int x) {
		if (x > 0)
			System.out.println("positive");
		while (x > 0)
			--x;
		for (var i = 0; i < x; ++i)
			System.out.println(i);
		final var list = List.of("a");
		for (var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: one_liner_text_block_opens_after_body ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOneLinerTextBlockOpensAfterBodySliceViolation {
	void m(String s, int x) {
		if (x > 0) {
			x = x
					+ 1;
		}
		s = """
				t
				""";
	}
}
// === end ===