package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: cuddled_else_if_braced ===
class InputRedundantEqualityCuddledElseIfBracedSliceViolation {
	int r;

	void m(int a, int b, boolean c) {
		if (c)
			r = 0;
		else
			r = b;
	}
}
// === end ===

// === case: if_after_do ===
class InputRedundantEqualityIfAfterDoSliceViolation {
	int r;

	void m(int a, int b) {
		do r = b;
		while (r < 0);
	}
}
// === end ===

// === case: if_after_open_brace ===
class InputRedundantEqualityIfAfterOpenBraceSliceViolation {
	int r;

	void m(int a, int b) {
		r = b;
	}
}
// === end ===

// === case: moved_comment_above_tail_opening_text_block ===
class InputRedundantEqualityMovedCommentAboveTailOpeningTextBlockSliceViolation {
	int r;
	String s;

	void m(int a, int b) {
		// keep
		r = b;
		s = """
				x
				""";
	}
}
// === end ===

// === case: single_line_tail_code_and_comment ===
class InputRedundantEqualitySingleLineTailCodeAndCommentSliceViolation {
	int count, r;

	void m(int a, int b) {
		r = b;
		++count; // note
	}
}
// === end ===

// === case: supplementary_char_ahead_of_collapse ===
class InputRedundantEqualitySupplementaryCharAheadOfCollapseSliceViolation {
	int count, r;
	String s;

	void m(int a, int b) {
		s = "𝑥";
		r = b;
		++count;
	}
}
// === end ===