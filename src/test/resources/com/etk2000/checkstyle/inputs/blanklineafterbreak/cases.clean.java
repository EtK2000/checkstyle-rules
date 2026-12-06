package com.etk2000.checkstyle.inputs.blanklineafterbreak;

class InputBlankLineAfterBreakClean {
	void m(int x) {
		switch (x) {
			case 1:
				first();
				break;

			case 2:
				second();
			default:
				third();
				break;
		}
	}
}