package com.etk2000.checkstyle.testhelpers;

/** Test helper restating {@link ClasspathVarargsBoxSam}'s method with an array parameter instead of varargs. */
public interface ClasspathArrayBoxSam<T> {
	T m(String[] parts);
}