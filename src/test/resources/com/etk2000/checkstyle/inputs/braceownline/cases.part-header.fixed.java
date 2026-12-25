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

// === case: header_over_limit ===
class InputBraceOwnLineHeaderOverLimitSliceViolation {
	void m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, int x) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa + x
				> bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
			--x;
			++x;
		}
	}
}
// === end ===