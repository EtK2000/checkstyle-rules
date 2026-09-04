package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import java.util.List;

class Collections {
	static List<String> emptyList() {
		return null;
	}

	static void sort(List<String> items) {
	}

	static List<String> unmodifiableList(List<String> items) {
		return items;
	}
}