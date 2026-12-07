package com.etk2000.checkstyle.inputs.braceownline;

// === case: header_comment_and_one_line_block ===
class InputBraceOwnLineHeaderCommentAndOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) { // a
			--x;
			++x;
		}
	}
}
// === end ===