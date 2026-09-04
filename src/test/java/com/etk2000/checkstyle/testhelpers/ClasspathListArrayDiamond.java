package com.etk2000.checkstyle.testhelpers;

/** Test helper narrowing {@code Object[] m()} to {@code List<String>[] m()}, whose key carries the arguments before the array suffix. */
@FunctionalInterface
public interface ClasspathListArrayDiamond extends ClasspathObjectArraySam, ClasspathListArraySam {}