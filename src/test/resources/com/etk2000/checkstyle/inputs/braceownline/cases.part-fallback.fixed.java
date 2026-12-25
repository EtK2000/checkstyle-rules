package com.etk2000.checkstyle.inputs.braceownline;

// === case: fallback_close_brace_after_text_block ===
class InputBraceOwnLineFallbackCloseBraceAfterTextBlockSliceViolation {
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