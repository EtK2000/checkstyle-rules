package com.etk2000.checkstyle.testhelpers;

/**
 * {@link ClasspathBoxNumberDiamond}'s shape one array dimension up, so the substituted return is
 * built by the array arm of the key builder rather than its class arm. javac's descriptor is
 * {@code Integer[] m()}.
 */
@FunctionalInterface
public interface ClasspathBoxArrayNumberDiamond extends ClasspathBoxArraySam<Integer>, ClasspathNumberArraySam {}