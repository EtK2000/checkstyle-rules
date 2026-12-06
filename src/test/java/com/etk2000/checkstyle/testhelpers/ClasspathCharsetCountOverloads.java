package com.etk2000.checkstyle.testhelpers;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;

import javax.annotation.Nonnull;

/**
 * Test helper whose charset-name overload takes a primitive ahead of the name, so a boxed argument
 * binds to it by unboxing, and whose {@code Charset} sibling declares a checked exception the name
 * overload's throws clause does not cover.
 */
public class ClasspathCharsetCountOverloads {
	public static void write(int count, @Nonnull Charset charset) throws IOException {
	}

	public static void write(int count, @Nonnull String charsetName) throws UnsupportedEncodingException {
	}
}