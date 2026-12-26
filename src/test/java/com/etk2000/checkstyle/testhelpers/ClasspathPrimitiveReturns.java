package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper standing in for a class another file of the checked module declares, whose methods
 * return a primitive, a narrower one and a box, each read off the classpath.
 */
public class ClasspathPrimitiveReturns {
	@CheckReturnValue
	@Nonnull
	public Integer boxed() {
		return 1;
	}

	@CheckReturnValue
	public int modifier(int amount) {
		return amount;
	}

	@CheckReturnValue
	public short small() {
		return 1;
	}
}