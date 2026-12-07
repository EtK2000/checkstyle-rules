package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper declaring a reference return that narrows {@link ClasspathObjectSam}'s. */
public interface ClasspathStringSam {
	@Nonnull
	String m();
}