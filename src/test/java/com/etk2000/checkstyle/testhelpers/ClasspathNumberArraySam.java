package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper returning a concrete array a bound {@link ClasspathBoxArraySam} substitutes under. */
public interface ClasspathNumberArraySam {
	@Nonnull
	Number[] m();
}