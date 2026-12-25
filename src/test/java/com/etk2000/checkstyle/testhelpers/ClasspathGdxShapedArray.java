package com.etk2000.checkstyle.testhelpers;

import javax.annotation.Nonnull;

/**
 * Test helper with the constructors of libGDX's {@code com.badlogic.gdx.utils.Array}. An {@code int}
 * argument selects only {@code (int)}, which mentions no type variable, so
 * {@code new ClasspathGdxShapedArray<>(args.length)} infers {@code Object}, while
 * {@code (ClasspathGdxShapedArray<? extends T>)} and {@code (T[])} take the type from their argument.
 */
public class ClasspathGdxShapedArray<T> {
	public ClasspathGdxShapedArray() {
	}

	public ClasspathGdxShapedArray(int capacity) {
	}

	public ClasspathGdxShapedArray(@Nonnull Class<?> arrayType) {
	}

	public ClasspathGdxShapedArray(@Nonnull ClasspathGdxShapedArray<? extends T> array) {
	}

	public ClasspathGdxShapedArray(@Nonnull T[] array) {
	}

	public ClasspathGdxShapedArray(boolean ordered, int capacity) {
	}

	public ClasspathGdxShapedArray(boolean ordered, int capacity, @Nonnull Class<?> arrayType) {
	}

	public ClasspathGdxShapedArray(boolean ordered, @Nonnull T[] array, int start, int count) {
	}
}