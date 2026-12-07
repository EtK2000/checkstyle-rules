package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;

/** Test helper for a classpath supertype whose inherited method returns its type parameter. */
public class ClasspathValueSource<T> {
	@CheckReturnValue
	@Nullable
	public T value() {
		return null;
	}
}