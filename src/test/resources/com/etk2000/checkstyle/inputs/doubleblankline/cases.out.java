package com.etk2000.checkstyle.inputs.doubleblankline;

// === case: collapse_blank_inside_block_comment ===
class InputCollapseBlankInsideBlockComment {
	/* first

	second */
	int x;
}
// === end ===

// === case: collapse_triple_blank_to_single ===
class InputCollapseTripleBlankToSingle {
	/* first

	second */
	int x;
}
// === end ===

// === case: skip_blank_inside_text_block ===
// skip-reason: cannot remove the blank line: it is text block content
class InputSkipBlankInsideTextBlock {
	String json = """
			line1


			line2
			""";
}
// === end ===