package com.etk2000.checkstyle.testhelpers;

import java.io.File;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper for a classpath class and method named like JDK ones that gained a {@code Charset}
 * overload late on Android ({@code Formatter}, {@code encode}), with no {@code Charset} overload of
 * their own.
 */
public class ClasspathGatedNames {
	public static class Formatter {
		public Formatter(@Nonnull File file, @Nonnull String name) {
		}
	}

	@CheckReturnValue
	@Nonnull
	public static String encode(@Nonnull String value) {
		return value;
	}
}