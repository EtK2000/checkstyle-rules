package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper spelling as an array the parameter {@link ClasspathVarargsParamSam} spells as varargs.
 * Varargs is no part of a signature, so the two are override-equivalent and differ only in a flag.
 */
@FunctionalInterface
public interface ClasspathArrayParamSam {
	void m(@Nonnull String[] parts);
}