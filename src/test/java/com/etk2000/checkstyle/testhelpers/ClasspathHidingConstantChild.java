package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper: a package-private {@code long} constant {@code X} hiding the public {@code int} one
 * of {@link ClasspathHidingConstantBase}, so a same-package static import of {@code X} reads this
 * one, though {@link Class#getFields} lists only the inherited public field.
 */
public class ClasspathHidingConstantChild extends ClasspathHidingConstantBase {
	static final long X = 1;
}