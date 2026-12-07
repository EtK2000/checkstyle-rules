package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper for a classpath interface whose default methods return a {@link ClasspathDoc}. */
public interface ClasspathDocProvider {
	@Nonnull
	default ClasspathDoc doc() {
		return new ClasspathDoc();
	}

	@Nonnull
	default ClasspathDoc doc(int index) {
		return new ClasspathDoc();
	}
}