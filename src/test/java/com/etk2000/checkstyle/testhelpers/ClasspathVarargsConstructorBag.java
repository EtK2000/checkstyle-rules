package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper: a generic class with a varargs constructor beside a fixed-arity one that mentions no
 * type variable.
 */
public class ClasspathVarargsConstructorBag<T> {
	public ClasspathVarargsConstructorBag(int capacity) {
	}

	public ClasspathVarargsConstructorBag(@Nonnull String... names) {
	}
}