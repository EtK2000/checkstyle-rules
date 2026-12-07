package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper for a bare call that both a single static import from {@link Single} and an
 * on-demand import of {@link OnDemand} reach. Every {@code OnDemand} method returns
 * {@code String}, and what {@code Single} has under the same name decides whether the single import
 * hides it.
 */
public class ClasspathStaticImportOverloads {
	public static class Base {
		@CheckReturnValue
		public static int inherited(int value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		static StringBuilder pkgInherited(@Nonnull String value) {
			return new StringBuilder(value);
		}
	}

	public static class OnDemand {
		@CheckReturnValue
		@Nonnull
		public static String fieldOnly(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String generic(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String hidden(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String Holder(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String inherited(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String instanceOnly(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String otherArity(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String otherParam(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String pkgInherited(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String prot(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String sameParam(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String varargs(@Nonnull String value) {
			return value;
		}

		@CheckReturnValue
		@Nonnull
		public static String viaInterface(@Nonnull String value) {
			return value;
		}
	}

	public static class Single extends Base implements Statics {
		public static class Holder {
		}

		public static final int fieldOnly = 0;

		public static <T> int generic(@Nonnull T value) {
			return value.hashCode();
		}

		static int hidden(@Nonnull String value) {
			return value.length();
		}

		@CheckReturnValue
		public static int otherArity(int first, int second) {
			return first + second;
		}

		@CheckReturnValue
		public static int otherParam(int value) {
			return value;
		}

		protected static int prot(@Nonnull String value) {
			return value.length();
		}

		public static int sameParam(@Nonnull String value) {
			return value.length();
		}

		@CheckReturnValue
		public static int varargs(@Nonnull int... values) {
			return values.length;
		}

		public int instanceOnly(@Nonnull String value) {
			return value.length();
		}
	}

	public interface Statics {
		@CheckReturnValue
		static int viaInterface(int value) {
			return value;
		}
	}
}