package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * {@link ClasspathSearchableEnum} with only its {@code indexOf(String)}, so no rewrite to {@code contains}
 * or to the char overload can compile. Its constant is named apart, so a file statically importing
 * both still compiles.
 */
public enum ClasspathIndexOnlyEnum {
	bare;

	@CheckReturnValue
	public int indexOf(@Nonnull String text) {
		return name().indexOf(text);
	}
}