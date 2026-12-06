package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper taking concretely the parameter a bound {@link ClasspathParamBoxSam} takes as a variable. */
public interface ClasspathParamStringSam {
	void m(@Nonnull String value);
}