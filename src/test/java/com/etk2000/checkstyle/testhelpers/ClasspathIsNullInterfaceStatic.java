package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;

/**
 * Test helper whose static {@code isNull(Object)} an implementor does not inherit (JLS 8.4.8), so a
 * bare {@code isNull(a)} there still binds to a static import of {@code java.util.Objects}'.
 */
public interface ClasspathIsNullInterfaceStatic {
	@CheckReturnValue
	static boolean isNull(@Nullable Object value) {
		return value == null;
	}
}