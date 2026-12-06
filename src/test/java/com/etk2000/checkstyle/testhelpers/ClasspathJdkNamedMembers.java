package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Test helper whose holders each declare one public member type named like a JDK class, so a
 * subclass of a holder inherits that member type, which shadows the import or the {@code java.lang}
 * type of the name there (JLS 8.5, 6.4.1). One member type per holder: a member {@code String}
 * would otherwise capture the {@code String} another member's signature means.
 */
public class ClasspathJdkNamedMembers {
	public static class ArraysHolder {
		public static class Arrays {
			@CheckReturnValue
			public static List<CharSequence> asList(@Nonnull CharSequence... items) {
				return null;
			}
		}
	}

	public static class CollectionsHolder {
		public static class Collections {
			@CheckReturnValue
			public static <T> List<T> emptyList() {
				return null;
			}
		}
	}

	public static class HashMapHolder {
		public static class HashMap<K, V> {
			public void put(@Nonnull K key, @Nonnull V value) {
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
			@CheckReturnValue
			public E get(int index) {
				return null;
			}

			@CheckReturnValue
			public E remove(int index) {
				return null;
			}
		}
	}

	public static class MapHolder {
		public static class Map {
			@CheckReturnValue
			public static Object of() {
				return null;
			}
		}
	}

	public static class ObjectsHolder {
		public static class Objects {
			@CheckReturnValue
			public static boolean isNull(@Nullable Object value) {
				return value == null;
			}
		}
	}

	public static class PatternHolder {
		public static class Pattern {
			@CheckReturnValue
			public static Object compile(@Nonnull CharSequence regex) {
				return regex;
			}
		}
	}

	public static class ProcessBuilderHolder {
		public static class ProcessBuilder {
			public ProcessBuilder(String[] command) {
			}

			@CheckReturnValue
			public ProcessBuilder command(@Nonnull String[] parts) {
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
			@CheckReturnValue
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
			public void append(@Nonnull CharSequence text) {
			}
		}
	}

	public static class StringBuilderHolder {
		public static class StringBuilder {
			public void append(@Nonnull CharSequence text) {
			}
		}
	}

	public static class StringHolder {
		public static class String {
			@CheckReturnValue
			public static CharSequence format(@Nonnull CharSequence pattern, @Nonnull Object... args) {
				return pattern;
			}

			public String(CharSequence text) {
			}

			public String(byte[] data, CharSequence charset) {
			}

			@CheckReturnValue
			public byte[] getBytes(@Nonnull CharSequence charset) {
				return null;
			}

			public int indexOf(@Nonnull CharSequence text) {
				return text.length();
			}

			@CheckReturnValue
			public int length() {
				return 0;
			}

			@CheckReturnValue
			public boolean matches(@Nonnull CharSequence regex) {
				return false;
			}
		}
	}

	public static class SystemHolder {
		public static class System {
			public static void arraycopy(@Nonnull Object source, @Nonnull Object target) {
			}
		}
	}
}