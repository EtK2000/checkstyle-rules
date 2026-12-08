package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nullable;

/**
 * Test helper: a classpath superclass whose field {@code f} is boxed, so reading it may unbox a null.
 * A subclass that also implements {@link ClasspathIntConstantInterface} reads this field through
 * {@code super.f}, never the interface's constant of the same name (JLS 15.11.2).
 */
public class ClasspathBoxedField {
	@Nullable
	public Integer f;
}