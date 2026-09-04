package com.etk2000.checkstyle.testhelpers;

/** Test helper taking the type variable a subinterface binds, so its erased parameter is {@code Object}. */
public interface ClasspathParamBoxSam<T> {
	void m(T value);
}