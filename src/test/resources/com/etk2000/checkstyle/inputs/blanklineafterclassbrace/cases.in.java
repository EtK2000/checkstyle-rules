package com.etk2000.checkstyle.inputs.blanklineafterclassbrace;

// === case: delete_blank_after_brace_below_text_block ===
class InputDeleteBlankAfterBraceBelowTextBlock {
	String text = """
			x
			""";
}

class InputDeleteBlankAfterBraceBelowTextBlockOther { // violation: Class/interface/enum/record body must not start with a blank line.

	int y;
}
// === end ===

// === case: delete_single_blank_after_class_brace ===
class InputDeleteSingleBlankAfterClassBrace { // violation: Class/interface/enum/record body must not start with a blank line.

	int x;
}
// === end ===