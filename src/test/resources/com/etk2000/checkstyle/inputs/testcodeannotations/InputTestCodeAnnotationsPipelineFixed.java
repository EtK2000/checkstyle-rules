package com.etk2000.checkstyle.inputs.testcodeannotations;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

class InputTestCodeAnnotationsPipeline {
	record Point(@Nonnull String label) {}

	@CheckReturnValue
	@Deprecated
	@Nonnull
	static String[] unnamed() {
		return new String[]{"a"};
	}

	@Nonnull
	String name;

	InputTestCodeAnnotationsPipeline(@Nonnull String name) {
		this.name = name;
	}

	int count(@Nonnull List<String> values) {
		return values.size();
	}

	@CheckReturnValue
	@Nonnull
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