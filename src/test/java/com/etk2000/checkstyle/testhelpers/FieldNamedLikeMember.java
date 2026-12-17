package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;

/**
 * Test helper: a static field and a member type sharing the name {@code Inner}, the shape a Kotlin
 * companion object compiles to. After a type name, javac reads {@code FieldNamedLikeMember.Inner} in
 * an expression as the field (JLS 6.5.2), so {@code FieldNamedLikeMember.Inner.length()} calls
 * {@link String#length()} on it. Its {@link Hidden} field is private, which no other class sees, so
 * {@code FieldNamedLikeMember.Hidden.length()} written elsewhere calls the member type's method.
 * Its {@link Packaged} field is package-private, so it hides the member type in this package only.
 */
public class FieldNamedLikeMember {
	public static class Hidden {
		@CheckReturnValue
		public static int length() {
			return -1;
		}
	}

	public static class Inner {
		@CheckReturnValue
		public static int length() {
			return -1;
		}
	}

	public static class Packaged {
		@CheckReturnValue
		static int length() {
			return -1;
		}
	}

	private static final String Hidden = "field";
	public static final String Inner = "field";
	static final String Packaged = "field";
}