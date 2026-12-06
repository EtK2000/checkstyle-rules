package com.etk2000.checkstyle.inputs.braceownline;

// === case: fallback_line_comment_after_brace ===
class InputBraceOwnLineFallbackLineCommentAfterBraceSliceViolation {
	void m(int x) {
		if (x > 0) // note
			--x;
	}
}
// === end ===