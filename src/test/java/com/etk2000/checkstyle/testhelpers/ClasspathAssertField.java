package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper for a classpath supertype whose inherited field is named {@code Assert}, so inside a
 * subclass the name reads as that field and obscures an imported {@code org.junit.Assert}.
 */
public class ClasspathAssertField {
	/** What the field holds: something with an {@code assertEquals} of its own. */
	public static class Checker {
		public void assertEquals(Object expected, Object actual) {
		}
	}

	protected final Checker Assert = new Checker();
}