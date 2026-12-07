package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper returning an array of the type variable a subinterface binds. */
public interface ClasspathBoxArraySam<T> {
	@Nonnull
	T[] m();
}