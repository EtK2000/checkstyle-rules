package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose static {@code assertEquals} an implementor does not inherit (JLS 8.4.8), while
 * a static import on demand of the interface does bring it in (JLS 7.5.4). Its arity matches no
 * JUnit overload a slice calls.
 */
public interface ClasspathAssertEqualsInterfaceStatic {
	static void assertEquals(int expected, int actual, int delta) {
	}
}