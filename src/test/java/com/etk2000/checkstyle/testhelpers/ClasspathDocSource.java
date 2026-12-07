package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Test helper for a classpath supertype whose inherited methods return a {@link ClasspathDoc} or a {@code String}. */
public class ClasspathDocSource {
	@Nonnull
	public static ClasspathDoc create() {
		return new ClasspathDoc();
	}

	@CheckReturnValue
	@Nonnull
	public String label() {
		return "";
	}

	@Nonnull
	protected ClasspathDoc source() {
		return new ClasspathDoc();
	}

	@Nonnull
	public ClasspathDoc text() {
		return new ClasspathDoc();
	}

	@Nonnull
	public ClasspathDoc text(int index) {
		return new ClasspathDoc();
	}
}