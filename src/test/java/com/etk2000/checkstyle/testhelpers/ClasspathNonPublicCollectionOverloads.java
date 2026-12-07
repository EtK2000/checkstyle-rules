package com.etk2000.checkstyle.testhelpers;

import java.util.ArrayList;
import java.util.Collection;

import javax.annotation.Nonnull;

/**
 * Test helper whose public overloads taking a {@code Collection} sit beside non-public ones taking an
 * {@code ArrayList}, which a call from a subclass or from this package binds to instead, so widening
 * an {@code ArrayList} argument there moves the call to another overload. {@code add} has only the
 * public one.
 */
public class ClasspathNonPublicCollectionOverloads {
	public static class Sub extends ClasspathNonPublicCollectionOverloads {
		public Sub(@Nonnull Collection<?> items) {
			super(items);
		}
	}

	public static void add(@Nonnull Collection<?> items) {
	}

	static void pack(@Nonnull ArrayList<?> items) {
	}

	public static void pack(@Nonnull Collection<?> items) {
	}

	protected static void put(@Nonnull ArrayList<?> items) {
	}

	public static void put(@Nonnull Collection<?> items) {
	}

	protected ClasspathNonPublicCollectionOverloads(@Nonnull ArrayList<?> items) {
	}

	public ClasspathNonPublicCollectionOverloads(@Nonnull Collection<?> items) {
	}
}