package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper for a classpath type that is not {@code String} but declares {@code replaceAll} and
 * {@code strip}, with neither {@code replace} nor {@code isBlank}, so a rewrite to either does not
 * compile.
 */
public class ClasspathDoc {
	@CheckReturnValue
	public boolean isEmpty() {
		return true;
	}

	@CheckReturnValue
	public int length() {
		return 0;
	}

	@CheckReturnValue
	@Nonnull
	public ClasspathDoc replaceAll(@Nonnull String regex, @Nonnull String replacement) {
		return this;
	}

	@CheckReturnValue
	@Nonnull
	public ClasspathDoc strip() {
		return this;
	}
}