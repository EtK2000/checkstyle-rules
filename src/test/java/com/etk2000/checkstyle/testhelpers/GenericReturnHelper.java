package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Test helper simulating a class like Android's View that has
 * a method-level generic return type not inferable from arguments.
 */
public class GenericReturnHelper {
	@Nonnull
	public static GenericReturnHelper create() {
		return new GenericReturnHelper();
	}

	@CheckReturnValue
	@Nullable
	public <T> T find(int id) {
		return null;
	}
}