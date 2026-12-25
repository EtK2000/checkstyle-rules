package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper: a generic class whose constructors declare type variables of their own, one bounded
 * by the class's type variable, one unbounded and one bounded by itself.
 */
public class ClasspathTypeVariableConstructors<T> {
	public <U extends T> ClasspathTypeVariableConstructors(@Nonnull U value) {
	}

	public <U> ClasspathTypeVariableConstructors(@Nonnull U value, int count) {
	}

	public <U extends Comparable<U>> ClasspathTypeVariableConstructors(@Nonnull U first, @Nonnull U second, int count) {
	}
}