package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper for a classpath supertype declaring a member type named {@code Assert}, so inside a
 * subclass the name reads as that type and shadows an imported {@code org.junit.Assert}.
 */
public class ClasspathAssertMemberType {
	public static class Assert {
		public static void assertEquals(@Nonnull Object expected, @Nonnull Object actual) {
		}

		public static void assertTrue(boolean condition, boolean other) {
		}
	}
}