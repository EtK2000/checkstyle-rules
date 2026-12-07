package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose static {@code assertTrue} an implementor does not inherit (JLS 8.4.8), so an
 * unqualified {@code assertTrue(...)} there still binds to a static import of JUnit's.
 */
public interface ClasspathAssertTrueInterfaceStatic {
	static void assertTrue(boolean condition) {
	}
}