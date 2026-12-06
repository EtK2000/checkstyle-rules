package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper taking the type variable a subinterface binds, so its erased parameter is {@code Object}. */
public interface ClasspathParamBoxSam<T> {
	void m(@Nonnull T value);
}