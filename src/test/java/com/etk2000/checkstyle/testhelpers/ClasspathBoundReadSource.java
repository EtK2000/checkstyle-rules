package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper whose generic methods are bounded by the class's type parameter, so an implementation
 * binding it gets a javac bridge for each.
 */
public interface ClasspathBoundReadSource<X> {
	@Nonnull
	<T extends X> T read();

	@Nonnull
	<T extends X> T read(@Nonnull X... keys);
}