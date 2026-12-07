package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;

/**
 * Test helper whose static {@code label()} returns a {@code String}: a call through the interface,
 * or through a static import of it, reaches it, while an implementor does not inherit it (JLS 8.4.8).
 */
public interface ClasspathStringLabelInterface {
	@CheckReturnValue
	static String label() {
		return "";
	}
}