package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose static methods, named as JUnit replacements, an implementor does not inherit
 * (JLS 8.4.8), so a rewrite to {@code assertInstanceOf} or {@code assertFalse} there still binds to
 * JUnit's.
 */
public interface ClasspathAssertReplacementInterfaceStatic {
	static void assertFalse(int code) {
	}

	static void assertInstanceOf(int code) {
	}
}