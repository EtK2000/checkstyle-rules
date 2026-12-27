package com.etk2000.checkstyle.work;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** One method per library call {@link WorkInstrumenter#CHARGED} lists, run instrumented by {@link WorkCounterTest}. */
final class ChargedCalls {
	static void arrayListAdd(@Nonnull List<Object> list, int index, @Nullable Object element) {
		((ArrayList<Object>) list).add(index, element);
	}

	static void arrayListAddFirst(@Nonnull List<Object> list, @Nullable Object element) {
		((ArrayList<Object>) list).addFirst(element);
	}

	@CheckReturnValue
	static boolean arrayListContains(@Nonnull List<Object> list, @Nullable Object element) {
		return ((ArrayList<Object>) list).contains(element);
	}

	@CheckReturnValue
	static int arrayListIndexOf(@Nonnull List<Object> list, @Nullable Object element) {
		return ((ArrayList<Object>) list).indexOf(element);
	}

	@CheckReturnValue
	@Nullable
	static Object arrayListRemove(@Nonnull List<Object> list, int index) {
		return ((ArrayList<Object>) list).remove(index);
	}

	@CheckReturnValue
	@Nullable
	static Object arrayListRemoveFirst(@Nonnull List<Object> list) {
		return ((ArrayList<Object>) list).removeFirst();
	}

	@CheckReturnValue
	@Nonnull
	static String builderToString(@Nonnull StringBuilder builder) {
		return builder.toString();
	}

	@CheckReturnValue
	static int codePointCount(@Nonnull String text, int start, int end) {
		return text.codePointCount(start, end);
	}

	@CheckReturnValue
	static boolean contains(@Nonnull String text, @Nonnull CharSequence part) {
		return text.contains(part);
	}

	@CheckReturnValue
	@Nonnull
	static List<Object> copyOf(@Nonnull Collection<Object> elements) {
		return List.copyOf(elements);
	}

	@CheckReturnValue
	static boolean find(@Nonnull Pattern pattern, @Nonnull String text) {
		return pattern.matcher(text).find();
	}

	@CheckReturnValue
	@Nullable
	static DetailAST findFirstToken(@Nonnull DetailAST ast, int type) {
		return ast.findFirstToken(type);
	}

	@CheckReturnValue
	static int getChildCount(@Nonnull DetailAST ast, int type) {
		return ast.getChildCount(type);
	}

	@CheckReturnValue
	@Nullable
	static DetailAST getLastChild(@Nonnull DetailAST ast) {
		return ast.getLastChild();
	}

	@CheckReturnValue
	@Nullable
	static String groupOf(@Nonnull Pattern pattern, @Nonnull String text) {
		final var matcher = pattern.matcher(text);
		return matcher.find() ? matcher.group() : null;
	}

	@CheckReturnValue
	static int indexOfChar(@Nonnull String text, int character) {
		return text.indexOf(character);
	}

	@CheckReturnValue
	static int indexOfCharFrom(@Nonnull String text, int character, int from) {
		return text.indexOf(character, from);
	}

	@CheckReturnValue
	static int indexOfText(@Nonnull String text, @Nonnull String part) {
		return text.indexOf(part);
	}

	@CheckReturnValue
	static int indexOfTextFrom(@Nonnull String text, @Nonnull String part, int from) {
		return text.indexOf(part, from);
	}

	@CheckReturnValue
	static boolean isBlank(@Nonnull String text) {
		return text.isBlank();
	}

	@CheckReturnValue
	static int lastIndexOfChar(@Nonnull String text, int character) {
		return text.lastIndexOf(character);
	}

	@CheckReturnValue
	static int lastIndexOfCharFrom(@Nonnull String text, int character, int from) {
		return text.lastIndexOf(character, from);
	}

	static void listAdd(@Nonnull List<Object> list, int index, @Nullable Object element) {
		list.add(index, element);
	}

	static void listAddFirst(@Nonnull List<Object> list, @Nullable Object element) {
		list.addFirst(element);
	}

	@CheckReturnValue
	static boolean listContains(@Nonnull List<Object> list, @Nullable Object element) {
		return list.contains(element);
	}

	@CheckReturnValue
	static int listIndexOf(@Nonnull List<Object> list, @Nullable Object element) {
		return list.indexOf(element);
	}

	@CheckReturnValue
	@Nullable
	static Object listRemove(@Nonnull List<Object> list, int index) {
		return list.remove(index);
	}

	@CheckReturnValue
	@Nullable
	static Object listRemoveFirst(@Nonnull List<Object> list) {
		return list.removeFirst();
	}

	@CheckReturnValue
	@Nonnull
	static BigInteger newBigInteger(@Nonnull String digits, int radix) {
		return new BigInteger(digits, radix);
	}

	@CheckReturnValue
	static int offsetByCodePoints(@Nonnull String text, int index, int codePoints) {
		return text.offsetByCodePoints(index, codePoints);
	}

	@CheckReturnValue
	@Nonnull
	static String strip(@Nonnull String text) {
		return text.strip();
	}

	@CheckReturnValue
	@Nonnull
	static String substring(@Nonnull String text, int start, int end) {
		return text.substring(start, end);
	}

	@CheckReturnValue
	@Nonnull
	static String substringFrom(@Nonnull String text, int start) {
		return text.substring(start);
	}

	@CheckReturnValue
	@Nonnull
	static String trim(@Nonnull String text) {
		return text.trim();
	}

	private ChargedCalls() {
	}
}