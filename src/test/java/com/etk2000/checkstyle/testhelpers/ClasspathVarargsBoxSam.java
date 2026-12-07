package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper whose varargs method returns the type variable a subinterface binds. */
public interface ClasspathVarargsBoxSam<T> {
	@Nonnull
	T m(@Nonnull String... parts);
}