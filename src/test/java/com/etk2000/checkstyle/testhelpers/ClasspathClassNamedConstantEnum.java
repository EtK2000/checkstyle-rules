package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper enum whose constant is named {@code String}, so a static import of it brings in a
 * variable that obscures {@code java.lang.String} (JLS 6.5.2), with a fixed-arity {@code format}
 * and a variable-arity {@code join} of its own.
 */
public enum ClasspathClassNamedConstantEnum {
	String;

	@CheckReturnValue
	@Nonnull
	public CharSequence format(@Nonnull CharSequence pattern, @Nonnull Object[] args) {
		return pattern;
	}

	@CheckReturnValue
	@Nonnull
	public CharSequence join(@Nonnull CharSequence delimiter, @Nonnull CharSequence... parts) {
		return delimiter;
	}
}