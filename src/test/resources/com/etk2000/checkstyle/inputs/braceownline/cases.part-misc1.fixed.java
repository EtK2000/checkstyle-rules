package com.etk2000.checkstyle.inputs.braceownline;

// === case: between_comment_and_one_line_block ===
class InputBraceOwnLineBetweenCommentAndOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) {
			// m
			--x;
			++x;
		}
	}
}
// === end ===

// === case: gnu_indent_one_line_block ===
class InputBraceOwnLineGnuIndentOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
	}
}
// === end ===

// === case: if_empty_block ===
class InputBraceOwnLineIfEmptyBlockSliceViolation {
	void m(int x) {
	}
}
// === end ===