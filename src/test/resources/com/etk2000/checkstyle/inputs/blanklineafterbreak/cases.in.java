package com.etk2000.checkstyle.inputs.blanklineafterbreak;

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