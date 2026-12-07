package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nullable;

/** Test helper for a classpath supertype whose field is typed with its bare type parameter. */
public class ClasspathValueField<T> {
	@Nullable
	public T value;
}