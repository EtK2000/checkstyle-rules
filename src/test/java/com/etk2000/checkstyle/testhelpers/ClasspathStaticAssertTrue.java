package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose static {@code assertTrue} a subclass inherits, so an unqualified
 * {@code assertTrue(...)} there, a static method's included, binds to it rather than to a static
 * import of JUnit's.
 */
public class ClasspathStaticAssertTrue {
	public static void assertTrue(boolean condition) {
	}
}