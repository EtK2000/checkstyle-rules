package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper binding {@link ClasspathBoxSam}'s type variable to a subtype of what its sibling
 * returns. javac's descriptor is {@code Integer m()}, although {@code T} erases to {@code Object},
 * so ranking the candidates by erasure answers the wider {@code Number}.
 */
@FunctionalInterface
public interface ClasspathBoxNumberDiamond extends ClasspathBoxSam<Integer>, ClasspathNumberSam {}