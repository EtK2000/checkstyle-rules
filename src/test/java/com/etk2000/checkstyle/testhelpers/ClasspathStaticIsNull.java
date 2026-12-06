package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;

/**
 * Test helper giving a subclass a static {@code isNull(Object)} without declaring one in the file,
 * so a local class named {@code Objects} that extends it has a call {@code Objects.isNull(a)} that
 * is no {@code java.util.Objects} call.
 */
public class ClasspathStaticIsNull {
	@CheckReturnValue
	public static boolean isNull(@Nullable Object value) {
		return value == null;
	}
}