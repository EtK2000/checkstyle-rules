package com.etk2000.checkstyle.testhelpers;

/** Test helper like {@link ClasspathParamBoxSam} with a bounded type variable, so its erased parameter is {@code Number}. */
public interface ClasspathParamNumberBoxSam<U extends Number> {
	void m(U value);
}