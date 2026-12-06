package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose first two inherited returns are incomparable while the third narrows both.
 * javac's descriptor is {@code String m()}, so folding the candidates pairwise refuses an interface
 * javac accepts a lambda for, and does so only for this order of the supertypes.
 */
@FunctionalInterface
public interface ClasspathSiblingBranchDiamond
		extends ClasspathComparableSam, ClasspathCharSequenceSam, ClasspathStringSam {}