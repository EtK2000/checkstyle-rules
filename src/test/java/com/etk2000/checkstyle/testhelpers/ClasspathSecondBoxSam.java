package com.etk2000.checkstyle.testhelpers;

/** Test helper restating {@link ClasspathBoxSam}'s method, so a subinterface can inherit two halves bound alike or apart. */
public interface ClasspathSecondBoxSam<T> {
	T m();
}