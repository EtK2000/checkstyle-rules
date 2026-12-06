package com.etk2000.checkstyle.testhelpers;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Test helper whose public static fields and methods are named like JDK classes, so a static import
 * of a field, or of the whole class, brings in a variable that obscures the type of that name
 * (JLS 6.4.2), while a static import of a method of that name brings in no variable. Each field's
 * type has a method named like the JDK one with a different signature, so a rewrite meant for the
 * JDK class does not compile against it. Its member type {@link Items}, brought in by a static
 * import, is a type receiver of static {@code get} and {@code size} methods, which no
 * {@code getFirst()} or {@code getLast()} replaces.
 */
public class ClasspathStaticImportBindings {
	public static class CharSource {
		@CheckReturnValue
		public Object toChars(int codePoint) {
			return codePoint;
		}
	}

	public static class Copier {
		@CheckReturnValue
		public List<String> unmodifiableList(@Nonnull ArrayList<String> items) {
			return items;
		}
	}

	public static class Encoder {
		@CheckReturnValue
		public String encode(@Nonnull String text, @Nonnull String charset) {
			return text;
		}
	}

	public static class Hasher {
		@CheckReturnValue
		public Integer hash(@Nonnull Object[] values) {
			return values.length;
		}
	}

	public static class Indexed {
		@CheckReturnValue
		public Object get(int index) {
			return null;
		}
	}

	public static class Items {
		@CheckReturnValue
		public static Object get(int index) {
			return null;
		}

		@CheckReturnValue
		public static int size() {
			return 0;
		}
	}

	public static final Object Collectors = null;
	public static final CharSource Character = new CharSource();
	public static final Copier Collections = new Copier();
	public static final Encoder URLEncoder = new Encoder();
	public static final Hasher Objects = new Hasher();
	public static final Indexed List = new Indexed();

	@CheckReturnValue
	public static Object Charset() {
		return null;
	}

	@CheckReturnValue
	public static Object Paths() {
		return null;
	}
}