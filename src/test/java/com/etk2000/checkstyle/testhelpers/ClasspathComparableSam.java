package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper whose return is incomparable with {@link ClasspathCharSequenceSam}'s while both are
 * supertypes of {@link ClasspathStringSam}'s, so a diamond over the three has one unique minimum
 * that no pairwise comparison of the first two can reach.
 */
public interface ClasspathComparableSam {
	@Nonnull
	Comparable<String> m();
}