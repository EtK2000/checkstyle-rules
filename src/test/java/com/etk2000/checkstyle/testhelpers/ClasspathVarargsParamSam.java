package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper spelling its parameter as varargs, for inheriting beside the array spelling. */
@FunctionalInterface
public interface ClasspathVarargsParamSam {
	void m(@Nonnull String... parts);
}