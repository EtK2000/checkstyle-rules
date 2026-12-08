package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper: a classpath interface declaring {@code int} constants named like the fields
 * {@link ClasspathBoxedField#f} and {@link ClasspathFieldStability#flag}, which a {@code super} read
 * in a class extending either and implementing this never reaches (JLS 15.11.2).
 */
public interface ClasspathIntConstantInterface {
	int f = 0;
	int flag = 0;
}