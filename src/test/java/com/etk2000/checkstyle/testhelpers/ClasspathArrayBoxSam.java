package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper restating {@link ClasspathVarargsBoxSam}'s method with an array parameter instead of varargs. */
public interface ClasspathArrayBoxSam<T> {
	@Nonnull
	T m(@Nonnull String[] parts);
}