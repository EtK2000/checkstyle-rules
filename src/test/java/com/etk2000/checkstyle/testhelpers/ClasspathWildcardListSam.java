package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.Nonnull;

/** Test helper returning a wildcard-parameterised type. */
public interface ClasspathWildcardListSam {
	@Nonnull
	List<? extends Number> m();
}