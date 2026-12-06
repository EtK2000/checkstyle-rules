package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper inheriting {@code m(T)} beside {@code m(String)}, where {@code T} is its own type
 * variable. javac judges the two on the declaration and refuses a lambda for it, even written
 * {@code ClasspathUseSiteSubstitutedDiamond<String>}, where the use site makes them read alike.
 */
public interface ClasspathUseSiteSubstitutedDiamond<T> extends ClasspathParamBoxSam<T>, ClasspathParamStringSam {}