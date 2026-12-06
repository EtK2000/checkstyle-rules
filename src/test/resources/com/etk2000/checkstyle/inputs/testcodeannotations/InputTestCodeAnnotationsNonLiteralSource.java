package com.etk2000.checkstyle.inputs.testcodeannotations;

class InputTestCodeAnnotationsNonLiteralSource {
	private static final String PROVIDER = "values";

	static String[] values() {
		return new String[]{"a"};
	}

	@MethodSource(PROVIDER)
	@ParameterizedTest
	void test(String s) {}

	void use(String s) {}
}