package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper for a classpath supertype whose inherited field is named {@code plain}, so inside a
 * subclass the name reads as that field and shadows a statically imported
 * {@link ClasspathSearchableEnum#plain}.
 */
public class ClasspathPlainField {
	protected final StringBuilder plain = new StringBuilder();
}