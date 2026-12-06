package com.etk2000.checkstyle.testhelpers;

/** Test helper inheriting a raw {@code List[] m()} beside {@code List<String>[] m()}, one erasure spelled raw and parameterised. */
@FunctionalInterface
public interface ClasspathRawListArrayDiamond extends ClasspathRawListArraySam, ClasspathListArraySam {}