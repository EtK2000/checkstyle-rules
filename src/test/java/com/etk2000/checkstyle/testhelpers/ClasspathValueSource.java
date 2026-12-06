package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;

/** Test helper for a classpath supertype whose inherited method returns its type parameter. */
public class ClasspathValueSource<T> {
	@CheckReturnValue
	public T value() {
		return null;
	}
}