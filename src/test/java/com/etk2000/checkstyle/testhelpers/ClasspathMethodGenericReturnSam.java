package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper whose one abstract method declares its own type parameter, which JLS 15.27.3 gives a
 * lambda no way to declare, for inheriting beside a non-generic sibling.
 */
public interface ClasspathMethodGenericReturnSam {
	@Nonnull
	<T> T m();
}