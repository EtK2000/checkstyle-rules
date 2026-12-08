package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper: a package-private {@code SINK} that takes only an {@code ArrayList}, hiding the
 * public {@link ClasspathSinkHolder#SINK} that takes any {@code List}, so in this package
 * {@code ClasspathSinkHolderChild.SINK} reads this one, though {@link Class#getFields} lists only
 * the inherited public field.
 */
public class ClasspathSinkHolderChild extends ClasspathSinkHolder {
	static final ArrayListSink SINK = new ArrayListSink();
}