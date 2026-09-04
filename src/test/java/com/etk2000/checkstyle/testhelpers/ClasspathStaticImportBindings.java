package com.etk2000.checkstyle.testhelpers;

import java.util.ArrayList;
import java.util.List;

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
		public Object toChars(int codePoint) {
			return codePoint;
		}
	}

	public static class Copier {
		public List<String> unmodifiableList(ArrayList<String> items) {
			return items;
		}
	}

	public static class Encoder {
		public String encode(String text, String charset) {
			return text;
		}
	}

	public static class Hasher {
		public Integer hash(Object[] values) {
			return values.length;
		}
	}

	public static class Indexed {
		public Object get(int index) {
			return null;
		}
	}

	public static class Items {
		public static Object get(int index) {
			return null;
		}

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

	public static Object Charset() {
		return null;
	}

	public static Object Paths() {
		return null;
	}
}