package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper restating {@link ClasspathBoxSam}'s method, so a subinterface can inherit two halves bound alike or apart. */
public interface ClasspathSecondBoxSam<T> {
	@Nonnull
	T m();
}