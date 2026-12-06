package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper whose {@code assertTrue} overloads a subclass inherits, so an unqualified
 * {@code assertTrue(...)} there binds to them rather than to a static import of JUnit's, through a
 * supertype the check cannot see. One overload takes three arguments and one takes the message
 * first, shapes no JUnit {@code assertTrue} has.
 */
public class ClasspathAssertionHelpers {
	public void assertTrue(boolean condition) {
	}

	public void assertTrue(@Nonnull String message, boolean condition) {
	}

	public void assertTrue(boolean condition, @Nonnull String message, @Nonnull String detail) {
	}
}