package com.etk2000.checkstyle.inputs.braceownline;

// === case: fallback_block_comment_after_brace ===
class InputBraceOwnLineFallbackBlockCommentAfterBraceSliceViolation {
	void m(int x) {
		if (x > 0) { /* important */ --x;
		}
	}
}
// === end ===

// === case: fallback_close_brace_after_text_block ===
class InputBraceOwnLineFallbackCloseBraceAfterTextBlockSliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) {
			s = """
} """; }
		System.out.println(s);
	}
}
// === end ===

// === case: fallback_comment_before_brace_on_brace_line ===
class InputBraceOwnLineFallbackCommentBeforeBraceOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) {
			/* note */
			--x;
		}
	}
}
// === end ===

// === case: fallback_comment_before_close_brace ===
class InputBraceOwnLineFallbackCommentBeforeCloseBraceSliceViolation {
	void m(int x) {
		if (x > 0) { --x;
		/* trailing note */ }
	}
}
// === end ===

// === case: fallback_cuddled_else_empty_if_comment_after_brace ===
class InputBraceOwnLineFallbackCuddledElseEmptyIfCommentAfterBraceSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* a */
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: fallback_cuddled_else_empty_if_comment_before_brace ===
class InputBraceOwnLineFallbackCuddledElseEmptyIfCommentBeforeBraceSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else {
			/* n */
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: fallback_cuddled_else_empty_if_comment_line_before_brace ===
class InputBraceOwnLineFallbackCuddledElseEmptyIfCommentLineBeforeBraceSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else {
			// n
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: fallback_cuddled_else_sole_if_comment_spans_lines ===
class InputBraceOwnLineFallbackCuddledElseSoleIfCommentSpansLinesSliceViolation {
	void m(boolean c, int x) {
		if (x > 5) {
			--x;
			++x;
		} else {
			/* a
					b */
			if (c) { --x; }
		}
	}
}
// === end ===

// === case: fallback_cuddled_else_statement_on_brace_line ===
class InputBraceOwnLineFallbackCuddledElseStatementOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		} else { ++x;
		}
	}
}
// === end ===

// === case: fallback_do_body_on_brace_line ===
class InputBraceOwnLineFallbackDoBodyOnBraceLineSliceViolation {
	void m(int x) {
		do { --x;
		} while (x > 0);
	}
}
// === end ===

// === case: fallback_do_comment_before_brace_on_brace_line ===
class InputBraceOwnLineFallbackDoCommentBeforeBraceOnBraceLineSliceViolation {
	void m(int x) {
		do {
			/* note */
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: fallback_do_comment_on_do_and_body ===
class InputBraceOwnLineFallbackDoCommentOnDoAndBodySliceViolation {
	void m(int x) {
		do { // note
			--x; // pending
		}
		while (x > 0);
	}
}
// === end ===

// === case: fallback_do_comment_on_do_and_brace ===
class InputBraceOwnLineFallbackDoCommentOnDoAndBraceSliceViolation {
	void m(int x) {
		do { // note
			// brace note
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: fallback_else_rebind ===
class InputBraceOwnLineFallbackElseRebindSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a) {
		if (a) {
			if (x > 0 && advance());
		}
		else
			System.out.println(x);
	}
}
// === end ===

// === case: fallback_else_sole_if_comment_spans_lines ===
class InputBraceOwnLineFallbackElseSoleIfCommentSpansLinesSliceViolation {
	void m(boolean c, int x) {
		if (x > 5)
			--x;
		else { /* a
				b */
			if (c) { ++x; }
		}
	}
}
// === end ===

// === case: fallback_else_statement_on_brace_line ===
class InputBraceOwnLineFallbackElseStatementOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
		else { ++x;
		}
	}
}
// === end ===

// === case: fallback_for_statement_on_brace_line ===
class InputBraceOwnLineFallbackForStatementOnBraceLineSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) { System.out.println(i);
		}
	}
}
// === end ===

// === case: fallback_hidden_code_in_string ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputBraceOwnLineFallbackHiddenCodeInStringSliceViolation {
	private final String quoted = "\u005c"/*";

	void m(int x) {
		if (x > quoted.length())
		{
			--x;
		}
	}
}
// === end ===

// === case: fallback_line_comment_after_brace ===
class InputBraceOwnLineFallbackLineCommentAfterBraceSliceViolation {
	void m(int x) {
		if (x > 0) { --x; // note
		}
	}
}
// === end ===

// === case: fallback_multiline_header ===
class InputBraceOwnLineFallbackMultilineHeaderSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) { --x;
		}
	}
}
// === end ===

// === case: fallback_statement_on_brace_line ===
class InputBraceOwnLineFallbackStatementOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) { --x;
		}
	}
}
// === end ===

// === case: fallback_while_statement_on_brace_line ===
class InputBraceOwnLineFallbackWhileStatementOnBraceLineSliceViolation {
	void m(int x) {
		while (x > 0) { --x;
		}
	}
}
// === end ===

// === case: nested_if_on_header_line ===
class InputBraceOwnLineNestedIfOnHeaderLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a) if (b) {
			--x;
			++x;
		}
	}
}
// === end ===