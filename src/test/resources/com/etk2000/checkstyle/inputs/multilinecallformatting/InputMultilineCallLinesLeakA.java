package com.etk2000.checkstyle.inputs.multilinecallformatting;

class InputMultilineCallLinesLeakA {
	void m() {
		populatesLineCache();
	}

	void populatesLineCache() {
	}
}