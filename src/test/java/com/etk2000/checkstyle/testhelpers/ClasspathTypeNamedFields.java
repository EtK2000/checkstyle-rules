package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Test helper with static fields named like JDK and JUnit classes, so a static import of one, or
 * of the whole class, brings in a variable that obscures the type of that name (JLS 6.4.2). The
 * {@code Collectors} field is private, so only the method of that name is imported.
 */
public class ClasspathTypeNamedFields {
	/** What the fields hold: something with the methods each class's rule rewrites. */
	public static class Target {
		@CheckReturnValue
		@Nullable
		public List<String> asList(@Nonnull String... items) {
			return null;
		}

		public void assertEquals(@Nonnull Object expected, @Nonnull Object actual) {
		}

		@CheckReturnValue
		@Nullable
		public <T> List<T> emptyList() {
			return null;
		}

		@CheckReturnValue
		@Nonnull
		public CharSequence format(@Nonnull CharSequence pattern, @Nonnull Object... args) {
			return pattern;
		}
	}

	public static final Target Arrays = new Target();
	public static final Target Assert = new Target();
	public static final Target Collections = new Target();
	public static final Target String = new Target();
	private static final Target Collectors = new Target();

	@CheckReturnValue
	@Nonnull
	public static Object Collectors() {
		return Collectors;
	}
}