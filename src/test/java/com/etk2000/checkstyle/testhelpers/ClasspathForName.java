package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Test helper whose {@code forName} is not {@code Charset.forName}, for a variable named {@code Charset} to hold. */
public class ClasspathForName {
	@CheckReturnValue
	@Nonnull
	public Object forName(@Nonnull String name) {
		return name;
	}
}