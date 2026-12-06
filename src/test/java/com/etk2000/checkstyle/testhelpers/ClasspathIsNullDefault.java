package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;

/**
 * Test helper giving an implementor an {@code isNull()} without declaring one in the file, so an
 * enum constant named {@code Objects} has a call {@code Objects.isNull()} that is no
 * {@code java.util.Objects} call.
 */
public interface ClasspathIsNullDefault {
	@CheckReturnValue
	default boolean isNull() {
		return false;
	}
}