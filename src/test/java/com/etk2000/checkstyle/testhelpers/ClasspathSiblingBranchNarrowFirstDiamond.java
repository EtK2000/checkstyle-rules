package com.etk2000.checkstyle.testhelpers;

/**
 * {@link ClasspathSiblingBranchDiamond}'s supertypes with the narrowest first, the order a pairwise
 * fold happens to answer correctly. Paired with it, the two pin that the answer is order-independent.
 */
@FunctionalInterface
public interface ClasspathSiblingBranchNarrowFirstDiamond
		extends ClasspathStringSam, ClasspathCharSequenceSam, ClasspathComparableSam {}