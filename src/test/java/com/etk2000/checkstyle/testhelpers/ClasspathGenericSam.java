package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper for an interface JLS 9.8 calls functional while JLS 15.27.3 gives no lambda for it:
 * its one abstract method declares a type parameter, which a lambda cannot.
 */
public interface ClasspathGenericSam {
	@Nonnull
	<T> T convert(@Nonnull Object raw);
}