package com.etk2000.checkstyle.inputs.testcodeannotations;

import java.util.List;

class InputTestCodeAnnotationsPipeline {
	record Point(String label) {}

	@Deprecated
	static String[] unnamed() {
		return new String[]{"a"};
	}

	String name;

	InputTestCodeAnnotationsPipeline(String name) {
		this.name = name;
	}

	int count(List<String> values) {
		return values.size();
	}

	String orDefault(String value, String fallback) {
		if (value == null)
			return fallback;
		return value;
	}

	@ParameterizedTest
	void test(String s) {}

	int twice(int x) {
		return x * 2;
	}
}