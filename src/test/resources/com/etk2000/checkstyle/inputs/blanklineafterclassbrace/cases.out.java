package com.etk2000.checkstyle.inputs.blanklineafterclassbrace;

// === case: delete_blank_after_brace_below_text_block ===
class InputDeleteBlankAfterBraceBelowTextBlock {
	String text = """
			x
			""";
}

class InputDeleteBlankAfterBraceBelowTextBlockOther {
	int y;
}
// === end ===

// === case: delete_single_blank_after_class_brace ===
class InputDeleteSingleBlankAfterClassBrace {
	int x;
}
// === end ===