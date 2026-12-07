package com.etk2000.checkstyle.inputs.blanklineafterbreak;

// === case: insert_blank_after_semicolon_on_next_line ===
class InputInsertBlankAfterSemicolonOnNextLine {
	void m(int x) {
		switch (x) {
			case 1:
				first();
				break // violation: Add a blank line after break; before the next case/default.
				;
			case 2:
				second();
			default:
				third();
				break;
		}
	}
}
// === end ===

// === case: insert_blank_before_case ===
class InputInsertBlankBeforeCase {
	void m(int x) {
		switch (x) {
			case 1:
				first();
				break; // violation: Add a blank line after break; before the next case/default.
			case 2:
				second();
			default:
				third();
				break;
		}
	}
}
// === end ===

// === case: insert_blank_below_text_block ===
class InputInsertBlankBelowTextBlock {
	String text = """
			x
			""";

	void m(int x) {
		switch (x) {
			case 1:
				first();
				break; // violation: Add a blank line after break; before the next case/default.
			case 2:
				second();
			default:
				third();
				break;
		}
	}
}
// === end ===