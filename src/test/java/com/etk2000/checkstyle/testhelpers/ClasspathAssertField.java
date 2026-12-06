package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper for a classpath supertype whose inherited field is named {@code Assert}, so inside a
 * subclass the name reads as that field and obscures an imported {@code org.junit.Assert}.
 */
public class ClasspathAssertField {
	/** What the field holds: something with an {@code assertEquals} of its own. */
	public static class Checker {
		public void assertEquals(@Nonnull Object expected, @Nonnull Object actual) {
		}
	}

	protected final Checker Assert = new Checker();
}