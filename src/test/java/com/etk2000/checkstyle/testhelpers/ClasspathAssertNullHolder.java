package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper for a non-JUnit class a static import may bring {@code assertNull} in from, the name
 * an assertion rewrite adds. Its arity matches no JUnit overload, so a call of it binds here alone.
 */
public final class ClasspathAssertNullHolder {
	public static void assertNull(int first, int second) {
	}

	private ClasspathAssertNullHolder() {
	}
}