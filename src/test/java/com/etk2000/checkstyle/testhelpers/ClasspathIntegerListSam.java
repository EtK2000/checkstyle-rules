package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.Nonnull;

/** Test helper returning a concretely parameterised {@code List}. */
public interface ClasspathIntegerListSam {
	@Nonnull
	List<Integer> m();
}