package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper whose public overloads taking an {@code Object} and returning {@code long} sit beside
 * non-public ones taking a {@code String} and returning {@code int}, which a call with a
 * {@code String} binds to instead wherever javac lets it see them: the package-private ones from
 * this package, the protected ones from this package or a subclass.
 */
public class ClasspathNonPublicPrimitiveOverloads {
	@CheckReturnValue
	public static long parse(@Nonnull Object unit) {
		return 0;
	}

	@CheckReturnValue
	static int parse(@Nonnull String unit) {
		return unit.length();
	}

	@CheckReturnValue
	public long read(@Nonnull Object unit) {
		return 0;
	}

	@CheckReturnValue
	int read(@Nonnull String unit) {
		return unit.length();
	}

	@CheckReturnValue
	public long scaled(@Nonnull Object unit) {
		return 0;
	}

	@CheckReturnValue
	protected int scaled(@Nonnull String unit) {
		return unit.length();
	}
}