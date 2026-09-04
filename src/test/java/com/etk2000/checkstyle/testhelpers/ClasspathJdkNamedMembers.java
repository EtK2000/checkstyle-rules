package com.etk2000.checkstyle.testhelpers;

import java.util.List;

/**
 * Test helper whose holders each declare one public member type named like a JDK class, so a
 * subclass of a holder inherits that member type, which shadows the import or the {@code java.lang}
 * type of the name there (JLS 8.5, 6.4.1). One member type per holder: a member {@code String}
 * would otherwise capture the {@code String} another member's signature means.
 */
public class ClasspathJdkNamedMembers {
	public static class ArraysHolder {
		public static class Arrays {
			public static List<CharSequence> asList(CharSequence... items) {
				return null;
			}
		}
	}

	public static class CollectionsHolder {
		public static class Collections {
			public static <T> List<T> emptyList() {
				return null;
			}
		}
	}

	public static class HashMapHolder {
		public static class HashMap<K, V> {
			public void put(K key, V value) {
			}
		}
	}

	public static class IntegerHolder {
		public static class Integer {
			public Integer(int value) {
			}
		}
	}

	public static class ListHolder {
		public static class List<E> {
			public E get(int index) {
				return null;
			}

			public E remove(int index) {
				return null;
			}
		}
	}

	public static class MapHolder {
		public static class Map {
			public static Object of() {
				return null;
			}
		}
	}

	public static class ObjectsHolder {
		public static class Objects {
			public static boolean isNull(Object value) {
				return value == null;
			}
		}
	}

	public static class PatternHolder {
		public static class Pattern {
			public static Object compile(CharSequence regex) {
				return regex;
			}
		}
	}

	public static class ProcessBuilderHolder {
		public static class ProcessBuilder {
			public ProcessBuilder(String[] command) {
			}

			public ProcessBuilder command(String[] parts) {
				return this;
			}
		}
	}

	public static class RunnableHolder {
		public abstract static class Runnable {
			public abstract void run();
		}
	}

	public static class SetHolder {
		public static class Set {
			public static Object of() {
				return null;
			}
		}
	}

	public static class SimpleDateFormatHolder {
		public static class SimpleDateFormat {
			public SimpleDateFormat(CharSequence pattern) {
			}
		}
	}

	public static class StringBufferHolder {
		public static class StringBuffer {
			public void append(CharSequence text) {
			}
		}
	}

	public static class StringBuilderHolder {
		public static class StringBuilder {
			public void append(CharSequence text) {
			}
		}
	}

	public static class StringHolder {
		public static class String {
			public static CharSequence format(CharSequence pattern, Object... args) {
				return pattern;
			}

			public String(CharSequence text) {
			}

			public String(byte[] data, CharSequence charset) {
			}

			public byte[] getBytes(CharSequence charset) {
				return null;
			}

			public int indexOf(CharSequence text) {
				return text.length();
			}

			public int length() {
				return 0;
			}

			public boolean matches(CharSequence regex) {
				return false;
			}
		}
	}

	public static class SystemHolder {
		public static class System {
			public static void arraycopy(Object source, Object target) {
			}
		}
	}
}