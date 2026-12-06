package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose two candidates share a parameter type only once the type variable is
 * substituted: the erasures read {@code (Object)} and {@code (String)}. javac gives it one abstract
 * {@code m(String)} and accepts a lambda, so comparing erased parameters instead of substituted ones
 * refuses an interface that has a descriptor.
 */
@FunctionalInterface
public interface ClasspathParamSubstitutedDiamond extends ClasspathParamBoxSam<String>, ClasspathParamStringSam {}