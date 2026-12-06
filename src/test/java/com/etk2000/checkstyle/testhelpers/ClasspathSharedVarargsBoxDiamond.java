package com.etk2000.checkstyle.testhelpers;

/** Test helper whose two halves differ only in varargs, both returning one type variable. */
@FunctionalInterface
public interface ClasspathSharedVarargsBoxDiamond<T> extends ClasspathVarargsBoxSam<T>, ClasspathArrayBoxSam<T> {}