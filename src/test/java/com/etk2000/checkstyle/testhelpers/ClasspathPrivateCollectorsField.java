package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper with only a private static field named {@code Collectors}: a static on-demand import
 * of the class brings in no variable of that name, since a private field is not imported (JLS 7.5.4).
 */
public class ClasspathPrivateCollectorsField {
	private static final Object Collectors = null;
}