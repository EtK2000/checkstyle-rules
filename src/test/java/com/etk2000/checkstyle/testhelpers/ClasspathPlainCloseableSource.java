package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Test helper with the same generic {@code read} overloads as {@link ClasspathBridgedCloseableSource}, and no bridges. */
public class ClasspathPlainCloseableSource {
	@CheckReturnValue
	@Nullable
	public <T extends AutoCloseable> T read() {
		return null;
	}

	@CheckReturnValue
	@Nullable
	public <T extends AutoCloseable> T read(@Nonnull AutoCloseable... keys) {
		return null;
	}
}