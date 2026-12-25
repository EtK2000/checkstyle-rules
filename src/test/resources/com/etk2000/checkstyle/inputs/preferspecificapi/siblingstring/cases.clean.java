package com.etk2000.checkstyle.inputs.preferspecificapi.siblingstring;

import java.util.Arrays;

class InputPreferSpecificApiSiblingStringClean {
	int at(String text) {
		return text.indexOf("a");
	}

	boolean blank(String text) {
		return text.length() == 0;
	}

	boolean has(String text) {
		return text.indexOf("a") >= 0;
	}

	Object joined() {
		return String.join(",", Arrays.asList("a", "b"));
	}

	Object text(Object value) {
		return String.format("a %s", value);
	}

	int valued(int value) {
		return Arrays.asList(String.valueOf(value), "b").size();
	}
}