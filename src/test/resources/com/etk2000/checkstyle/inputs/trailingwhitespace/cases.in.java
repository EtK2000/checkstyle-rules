package com.etk2000.checkstyle.inputs.trailingwhitespace;

// === case: trailing_whitespace_after_a_text_block_opener ===
class InputTrailingWhitespaceAfterATextBlockOpener {
	String text = """	
			body
			"""; // violation@opener: Line must not end with whitespace.
}
// === end ===