package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper whose static {@code label()} returns a {@code String}: a call through the interface,
 * or through a static import of it, reaches it, while an implementor does not inherit it (JLS 8.4.8).
 */
public interface ClasspathStringLabelInterface {
	@CheckReturnValue
	@Nonnull
	static String label() {
		return "";
	}
}