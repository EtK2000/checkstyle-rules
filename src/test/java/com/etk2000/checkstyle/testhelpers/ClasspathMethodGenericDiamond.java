package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper inheriting a generic method beside the non-generic sibling whose signature is its
 * erasure, which JLS 8.4.2 makes override-equivalent so the declaration compiles. javac still
 * refuses a lambda for it, so it carries no {@code @FunctionalInterface}: keeping only the
 * non-generic candidate would report an anonymous class no lambda can replace.
 */
public interface ClasspathMethodGenericDiamond extends ClasspathMethodGenericReturnSam, ClasspathObjectSam {}