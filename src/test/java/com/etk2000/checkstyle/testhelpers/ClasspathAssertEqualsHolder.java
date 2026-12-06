package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper for a non-JUnit class a static import may bring {@code assertEquals} in from, beside
 * JUnit's. Its arity matches no JUnit overload a slice calls, so both imports compile together.
 */
public final class ClasspathAssertEqualsHolder {
	public static void assertEquals(int expected, int actual, int delta) {
	}

	private ClasspathAssertEqualsHolder() {
	}
}