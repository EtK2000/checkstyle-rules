package com.etk2000.checkstyle.inputs.braceownline;

// === case: header_at_limit ===
class InputBraceOwnLineHeaderAtLimitSliceViolation {
	void m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, int x) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa + x > bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_between_and_brace_comments ===
class InputBraceOwnLineHeaderBetweenAndBraceCommentsSliceViolation {
	void m(int x) {
		if (x > 0) // a // violation: Opening brace must be on the same line as its header.
			// m
		{ // b
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_block_comment_ends_on_brace_line ===
class InputBraceOwnLineHeaderBlockCommentEndsOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) /* a // violation: Opening brace must be on the same line as its header.
			b */ {
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_char_brace ===
class InputBraceOwnLineHeaderCharBraceSliceViolation {
	void m(char c, int x) {
		if (c == '{') // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_comment_and_empty_braces ===
class InputBraceOwnLineHeaderCommentAndEmptyBracesSliceViolation {
	void noop() // a // violation: Opening brace must be on the same line as its header.
	{}
}
// === end ===

// === case: header_comment_and_one_line_block ===
class InputBraceOwnLineHeaderCommentAndOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) // a // violation: Opening brace must be on the same line as its header.
		{ --x; ++x; }
	}
}
// === end ===

// === case: header_comment_and_statement_on_brace_line ===
class InputBraceOwnLineHeaderCommentAndStatementOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) // a // violation: Opening brace must be on the same line as its header.
		{ --x;
			++x;
		}
	}
}
// === end ===

// === case: header_ends_in_text_block ===
class InputBraceOwnLineHeaderEndsInTextBlockSliceViolation {
	void m(String s, int x) {
		if (x > 0 // violation: Opening brace must be on the same line as its header.
				&& s.equals("""
				text
				"""))
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_multiline_block_comment_opens ===
class InputBraceOwnLineHeaderMultilineBlockCommentOpensSliceViolation {
	void m(int x) {
		if (x > 0) /* a // violation: Opening brace must be on the same line as its header.
			b */
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_over_limit ===
class InputBraceOwnLineHeaderOverLimitSliceViolation {
	void m(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, int x) {
		if (aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa + x > bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_string_with_brace ===
class InputBraceOwnLineHeaderStringWithBraceSliceViolation {
	void m(String s, int x) {
		if (s.equals("else {")) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_trailing_block_comment ===
class InputBraceOwnLineHeaderTrailingBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* why */ // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: header_trailing_line_comment ===
class InputBraceOwnLineHeaderTrailingLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) // why // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===