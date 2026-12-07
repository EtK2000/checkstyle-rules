package com.etk2000.checkstyle.testhelpers;

import com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Target;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;

/**
 * Test helper: a classpath generic class whose inner classes pass members named like JDK classes
 * down to a subclass written {@code ClasspathGenericInnerMembers<Object>.StringInner}, whose type
 * arguments sit on the qualifier, so the subclass reads the inner class at its erased name. Its
 * generic {@link Box} is read that way with its own argument unread as well.
 */
public class ClasspathGenericInnerMembers<T> {
	public class ArraysInner {
		public final Target Arrays = new Target();
	}

	public class Box<U> {
		@CheckReturnValue
		@Nullable
		public U get() {
			return null;
		}
	}

	public class StringInner {
		public static class String {
			@CheckReturnValue
			public int length() {
				return 0;
			}
		}
	}
}