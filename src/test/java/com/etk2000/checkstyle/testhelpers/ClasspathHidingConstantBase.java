package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper: a classpath class with a public {@code int} constant {@code X}, which
 * {@link ClasspathHidingConstantChild} hides with a package-private {@code long} one.
 */
public class ClasspathHidingConstantBase {
	public static final int X = 2;
}