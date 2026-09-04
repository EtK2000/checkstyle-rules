package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper inheriting {@code m(T)} beside {@code m(U)} from two of its own type variables. They
 * are different methods however a use site binds them, so javac refuses a lambda for it even
 * written {@code ClasspathBoundedSinksDiamond<Integer, Integer>}.
 */
public interface ClasspathBoundedSinksDiamond<T, U extends Number> extends ClasspathParamBoxSam<T>, ClasspathParamNumberBoxSam<U> {}