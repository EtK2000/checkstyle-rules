package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose two candidates agree on every key and differ only in {@code isVarArgs()}. A
 * caller may spread arguments through the varargs half, so the varargs spelling is the answer.
 */
@FunctionalInterface
public interface ClasspathVarargsArrayDiamond extends ClasspathVarargsParamSam, ClasspathArrayParamSam {}