package com.etk2000.checkstyle.inputs.braceownline;

// === case: fallback_line_comment_after_brace ===
class InputBraceOwnLineFallbackLineCommentAfterBraceSliceViolation {
	void m(int x) {
		if (x > 0) // note
			--x;
	}
}
// === end ===

// === case: nested_if_on_header_line ===
class InputBraceOwnLineNestedIfOnHeaderLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a) {
			if (b) {
				--x;
				++x;
			}
		}
	}
}
// === end ===