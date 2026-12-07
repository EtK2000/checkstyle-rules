package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper declaring the widest reference return, to be inherited beside a narrower one. */
public interface ClasspathObjectSam {
	@Nonnull
	Object m();
}