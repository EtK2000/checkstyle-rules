package com.etk2000.checkstyle.inputs.multilinecallformatting;

import org.json.JSONObject;

class InputMultilineCallLinesLeakB {
	Object payload;

	void fillerOne() {
	}

	void fillerThree() {
	}

	void fillerTwo() {
	}

	void m() {
		payload = new JSONObject()
				.put("k", 1);
	}
}