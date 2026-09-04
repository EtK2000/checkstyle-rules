package com.etk2000.checkstyle.testhelpers;

/** Test helper whose varargs method returns the type variable a subinterface binds. */
public interface ClasspathVarargsBoxSam<T> {
	T m(String... parts);
}