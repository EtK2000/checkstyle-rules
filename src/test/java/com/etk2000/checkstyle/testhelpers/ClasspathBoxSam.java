package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper whose abstract method returns the type variable a subinterface binds. */
public interface ClasspathBoxSam<T> {
	@Nonnull
	T m();
}