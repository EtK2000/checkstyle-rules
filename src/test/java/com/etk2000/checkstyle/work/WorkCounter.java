package com.etk2000.checkstyle.work;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Counts the work instrumented code does: one for every method entered and every loop iteration
 * ({@link WorkInstrumenter}), plus what the library calls listed there scan, shift or copy. The methods
 * named after such a call stand in for it, with its result and its exceptions.
 *
 * <p>The count is one for the whole JVM, so code counting at the same time on another thread adds to it.
 */
public final class WorkCounter {
	private static final int LATIN_1_MAX = 0xFF;
	/** Instrumented code adds to this directly. */
	public static long count;
	@Nullable
	private static String failure;

	public static void add(@Nonnull List<Object> list, int index, @Nullable Object element) {
		list.add(index, element);
		count += list.size() - 1 - index;
	}

	public static void addFirst(@Nonnull List<Object> list, @Nullable Object element) {
		list.addFirst(element);
		count += list.size() - 1;
	}

	@CheckReturnValue
	public static int codePointCount(@Nonnull String text, int start, int end) {
		final var codePoints = text.codePointCount(start, end);
		// the JDK holds a text without chars past Latin-1 in bytes, and subtracts for it
		if (text.chars().anyMatch(c -> c > LATIN_1_MAX))
			count += end - start;
		return codePoints;
	}

	@CheckReturnValue
	public static boolean contains(@Nonnull List<?> list, @Nullable Object element) {
		return indexOf(list, element) >= 0;
	}

	@CheckReturnValue
	public static boolean contains(@Nonnull String text, @Nonnull CharSequence part) {
		return indexOf(text, part.toString()) >= 0;
	}

	@CheckReturnValue
	@Nonnull
	public static List<?> copyOf(@Nonnull Collection<?> elements) {
		final var copy = List.copyOf(elements);
		if (copy != elements)
			count += copy.size();
		return copy;
	}

	/** The work counted so far. Fails when a class could not be instrumented, since its work is missing. */
	@CheckReturnValue
	public static long count() {
		if (failure != null)
			throw new IllegalStateException(failure);
		return count;
	}

	static void failWith(@Nullable String message) {
		failure = message;
	}

	@CheckReturnValue
	@Nullable
	public static DetailAST findFirstToken(@Nonnull DetailAST ast, int type) {
		for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
			++count;
			if (child.getType() == type)
				return child;
		}
		return null;
	}

	@CheckReturnValue
	public static int getChildCount(@Nonnull DetailAST ast, int type) {
		count += ast.getChildCount();
		return ast.getChildCount(type);
	}

	@CheckReturnValue
	@Nullable
	public static DetailAST getLastChild(@Nonnull DetailAST ast) {
		count += ast.getChildCount();
		return ast.getLastChild();
	}

	@CheckReturnValue
	public static int indexOf(@Nonnull List<?> list, @Nullable Object element) {
		return scanned(list.indexOf(element), 0, list.size());
	}

	@CheckReturnValue
	public static int indexOf(@Nonnull String text, int character) {
		return scanned(text.indexOf(character), 0, text.length());
	}

	@CheckReturnValue
	public static int indexOf(@Nonnull String text, @Nonnull String part) {
		return scanned(text.indexOf(part), 0, text.length());
	}

	@CheckReturnValue
	public static int indexOf(@Nonnull String text, int character, int from) {
		return scanned(text.indexOf(character, from), from, text.length());
	}

	@CheckReturnValue
	public static int indexOf(@Nonnull String text, @Nonnull String part, int from) {
		return scanned(text.indexOf(part, from), from, text.length());
	}

	@CheckReturnValue
	public static boolean isBlank(@Nonnull String text) {
		count += text.length() - text.stripLeading().length();
		return text.isBlank();
	}

	@CheckReturnValue
	public static int lastIndexOf(@Nonnull String text, int character) {
		return lastIndexOf(text, character, text.length() - 1);
	}

	@CheckReturnValue
	public static int lastIndexOf(@Nonnull String text, int character, int from) {
		final var found = text.lastIndexOf(character, from);
		count += Math.max(-1, Math.min(from, text.length() - 1)) - found;
		return found;
	}

	@CheckReturnValue
	@Nonnull
	public static Matcher matcher(@Nonnull Pattern pattern, @Nullable CharSequence text) {
		return pattern.matcher(text == null ? null : new CountedText(text));
	}

	@CheckReturnValue
	public static int offsetByCodePoints(@Nonnull String text, int index, int codePoints) {
		final var offset = text.offsetByCodePoints(index, codePoints);
		count += Math.abs(offset - index);
		return offset;
	}

	/** Charges for the {@code BigInteger} about to be read from {@code digits}, in time quadratic in them. */
	public static void parsing(@Nullable String digits, int radix) {
		if (digits != null)
			count += (long) digits.length() * digits.length();
	}

	@Nullable
	public static Object remove(@Nonnull List<?> list, int index) {
		final var removed = list.remove(index);
		count += list.size() - index;
		return removed;
	}

	@Nullable
	public static Object removeFirst(@Nonnull List<?> list) {
		final var removed = list.removeFirst();
		count += list.size();
		return removed;
	}

	/** {@code found}, what a search from {@code from} answered, charged for what it passed over of {@code length}. */
	@CheckReturnValue
	private static int scanned(int found, int from, int length) {
		count += Math.max(0, (found < 0 ? length : found) - Math.max(0, from));
		return found;
	}

	@CheckReturnValue
	@Nonnull
	public static String strip(@Nonnull String text) {
		return trimmed(text, text.strip());
	}

	@CheckReturnValue
	@Nonnull
	public static String substring(@Nonnull String text, int start) {
		return substring(text, start, text.length());
	}

	@CheckReturnValue
	@Nonnull
	public static String substring(@Nonnull String text, int start, int end) {
		final var part = text.substring(start, end);
		if (part.length() != text.length())
			count += part.length();
		return part;
	}

	@CheckReturnValue
	@Nonnull
	public static String toString(@Nonnull StringBuilder builder) {
		count += builder.length();
		return builder.toString();
	}

	@CheckReturnValue
	@Nonnull
	public static String trim(@Nonnull String text) {
		return trimmed(text, text.trim());
	}

	/** {@code trimmed}, charged for all of {@code text} when anything was cut off it. */
	@CheckReturnValue
	@Nonnull
	private static String trimmed(@Nonnull String text, @Nonnull String trimmed) {
		if (trimmed.length() != text.length())
			count += text.length();
		return trimmed;
	}

	private WorkCounter() {
	}
}