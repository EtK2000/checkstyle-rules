package com.etk2000.checkstyle.testhelpers;

/** Test helper inheriting {@code T m()} twice through one type variable, so a raw use leaves both returns unknown. */
@FunctionalInterface
public interface ClasspathSharedBoxDiamond<T> extends ClasspathBoxSam<T>, ClasspathSecondBoxSam<T> {}