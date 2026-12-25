package com.etk2000.checkstyle.testhelpers;

import java.util.Collection;

import javax.annotation.Nonnull;

/**
 * Test helper: a generic inner class, whose constructors take the enclosing instance as a leading
 * parameter their generic signature leaves out, one of them mentioning its type variable.
 */
public class ClasspathOuterWithGenericInner {
	public class Box<T> {
		public Box(int capacity) {
		}

		public Box(@Nonnull Collection<? extends T> items) {
		}
	}
}