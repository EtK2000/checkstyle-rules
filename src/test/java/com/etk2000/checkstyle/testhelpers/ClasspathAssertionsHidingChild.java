package com.etk2000.checkstyle.testhelpers;

import org.junit.jupiter.api.Assertions;

/**
 * Test helper extending JUnit's {@link Assertions} whose own static {@code assertTrue} hides
 * JUnit's, so an unqualified {@code assertTrue(...)} in a subclass binds to this helper.
 */
public class ClasspathAssertionsHidingChild extends Assertions {
	public static void assertTrue(boolean condition) {
	}
}