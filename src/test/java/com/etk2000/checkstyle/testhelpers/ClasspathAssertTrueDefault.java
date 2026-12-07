package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper giving an implementor an inherited default {@code assertTrue}, which an unqualified
 * {@code assertTrue(...)} there binds to rather than to a static import of JUnit's.
 */
public interface ClasspathAssertTrueDefault {
	default void assertTrue(boolean condition) {
	}
}