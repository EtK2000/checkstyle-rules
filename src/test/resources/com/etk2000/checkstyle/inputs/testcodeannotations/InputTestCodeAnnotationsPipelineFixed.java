package com.etk2000.checkstyle.inputs.testcodeannotations;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

class InputTestCodeAnnotationsPipeline {
	@CheckReturnValue
	@Deprecated
	static String[] unnamed() {
		return new String[]{"a"};
	}

	int count(@Nonnull List<String> values) {
		return values.size();
	}

	@CheckReturnValue
	String orDefault(@Nullable String value, @Nonnull String fallback) {
		if (value == null)
			return fallback;
		return value;
	}

	@ParameterizedTest
	void test(@Nonnull String s) {}

	@CheckReturnValue
	int twice(int x) {
		return x * 2;
	}
}