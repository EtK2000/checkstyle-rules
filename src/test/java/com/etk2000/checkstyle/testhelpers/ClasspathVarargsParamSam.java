package com.etk2000.checkstyle.testhelpers;

/** Test helper spelling its parameter as varargs, for inheriting beside the array spelling. */
@FunctionalInterface
public interface ClasspathVarargsParamSam {
	void m(String... parts);
}