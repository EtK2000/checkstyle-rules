package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose static {@code assertNull} an implementor does not inherit (JLS 8.4.8), while a
 * static import on demand of the interface does bring it in (JLS 7.5.4). Its arity matches no JUnit
 * overload, so a call of it binds here alone.
 */
public interface ClasspathAssertNullInterfaceStatic {
	static void assertNull(int first, int second) {
	}
}