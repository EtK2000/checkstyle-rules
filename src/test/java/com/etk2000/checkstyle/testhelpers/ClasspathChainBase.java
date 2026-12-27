package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper for a classpath supertype declaring package-private methods, which a subclass
 * inherits only while every class between them sits in this package (JLS 8.4.8).
 */
public class ClasspathChainBase {
	static int measureStatic(@Nonnull String text) {
		return text.length();
	}

	int measure(@Nonnull String text) {
		return text.length();
	}
}