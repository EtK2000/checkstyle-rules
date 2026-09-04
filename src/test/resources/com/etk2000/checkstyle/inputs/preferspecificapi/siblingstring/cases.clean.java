package com.etk2000.checkstyle.inputs.preferspecificapi.siblingstring;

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

	Object text(Object value) {
		return String.format("a %s", value);
	}
}