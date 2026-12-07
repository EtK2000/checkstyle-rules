package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;

/**
 * Test helper: a classpath generic class with an inner class, whose type takes the enclosing
 * instance's type arguments ({@code ClasspathGenericOuter<String>.Inner}), which a raw
 * {@code ClasspathGenericOuter.Inner} leaves out, erasing {@link Inner#names()} to a raw
 * {@code List} (JLS 4.8). Its static {@link Mid} gives a parameterised middle segment under a
 * non-generic qualifier ({@code ClasspathGenericOuter.Mid<String>.Leaf}).
 */
public class ClasspathGenericOuter<T> {
	public static class Mid<B> {
		public class Leaf {}
	}

	public class Inner {
		@CheckReturnValue
		@Nullable
		public List<String> names() {
			return null;
		}

		@CheckReturnValue
		@Nullable
		public T value() {
			return null;
		}
	}
}