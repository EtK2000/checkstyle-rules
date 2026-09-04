package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * A classpath enum with a lowercase constant, whose {@code indexOf} has a {@code contains} and a
 * {@code char} overload beside it, so a statically imported constant is read as this type rather
 * than failed open on.
 */
public enum ClasspathSearchableEnum {
	plain;

	@CheckReturnValue
	public boolean contains(@Nonnull String text) {
		return name().contains(text);
	}

	@CheckReturnValue
	public int indexOf(int character) {
		return name().indexOf(character);
	}

	@CheckReturnValue
	public int indexOf(@Nonnull String text) {
		return name().indexOf(text);
	}
}