package com.etk2000.checkstyle.inputs.blanklinebeforeclosingbrace;

// === case: delete_single_blank_before_close_brace ===
class InputDeleteSingleBlankBeforeCloseBrace {
	int x; // violation: Closing brace must not be preceded by a blank line.

}
// === end ===

// === case: fix_blank_after_text_block_close ===
class InputFixBlankAfterTextBlockClose {
	String text = """
			x
			"""; // violation: Closing brace must not be preceded by a blank line.

}
// === end ===

// === case: fix_blank_inside_block_comment ===
class InputFixBlankInsideBlockComment {
	/* note // violation: Closing brace must not be preceded by a blank line.

	}
	*/
}
// === end ===

// === case: skip_blank_inside_text_block ===
// skip-reason: cannot remove the blank line: it is text block content
class InputSkipBlankInsideTextBlock {
	String json = """
			{
				"a": 1 // violation: Closing brace must not be preceded by a blank line.

			}
			""";
}
// === end ===