package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper a subclass inherits methods named as JUnit replacements from, but no
 * {@code assertTrue}: an unqualified {@code assertTrue(...)} there binds to JUnit's, while its
 * rewrite to {@code assertInstanceOf} or {@code assertFalse} would bind to these.
 */
public class ClasspathAssertReplacementHelpers {
	public void assertFalse(boolean condition) {
	}

	public void assertInstanceOf(@Nonnull Class<?> type, @Nonnull Object value) {
	}
}