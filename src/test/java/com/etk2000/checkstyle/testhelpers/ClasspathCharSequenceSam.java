package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/** Test helper declaring a return between {@link ClasspathObjectSam}'s and {@link ClasspathStringSam}'s. */
public interface ClasspathCharSequenceSam {
	@Nonnull
	CharSequence m();
}