package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose generic methods are bounded by the class's type parameter, so an implementation
 * binding it gets a javac bridge for each.
 */
public interface ClasspathBoundReadSource<X> {
	<T extends X> T read();

	<T extends X> T read(X... keys);
}