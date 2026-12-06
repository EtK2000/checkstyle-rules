package com.etk2000.checkstyle.testhelpers;

/** Test helper inheriting {@code List<? extends Number> m()} beside {@code List<Integer> m()}, a wildcard argument beside a concrete one. */
@FunctionalInterface
public interface ClasspathWildcardListDiamond extends ClasspathWildcardListSam, ClasspathIntegerListSam {}