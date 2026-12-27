package com.etk2000.checkstyle.work;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Calls that look like one {@link WorkInstrumenter#CHARGED} lists, or do as much work, and stay as they
 * are, for {@link WorkCounterTest} to run instrumented.
 */
final class UnchargedCalls {
	private static final class Names extends ArrayList<Object> {
		@CheckReturnValue
		@Override
		public boolean contains(@Nullable Object element) {
			return super.contains(element);
		}
	}

	private static final class Searcher {
		@CheckReturnValue
		int indexOf(int character) {
			return character;
		}
	}

	@CheckReturnValue
	static boolean addLast(@Nonnull List<Object> list) {
		return list.add("z");
	}

	@CheckReturnValue
	static int builderIndexOf(@Nonnull StringBuilder builder) {
		return builder.indexOf("z");
	}

	@CheckReturnValue
	@Nonnull
	static String builderSubstring(@Nonnull StringBuilder builder) {
		return builder.substring(1);
	}

	@CheckReturnValue
	static int childCount(@Nonnull DetailAST ast) {
		return ast.getChildCount();
	}

	@CheckReturnValue
	static boolean collectionContains(@Nonnull Collection<Object> elements) {
		return elements.contains("z");
	}

	static void concatenationInALoop(int n) {
		var text = "";
		for (var i = 0; i < n; ++i)
			text = withOneMore(text);
	}

	@CheckReturnValue
	static boolean dequeContains(@Nonnull Deque<Object> elements) {
		return elements.contains("z");
	}

	@CheckReturnValue
	static int indexOfInRange(@Nonnull String text) {
		return text.indexOf('z', 0, 3);
	}

	@CheckReturnValue
	static boolean linkedListContains(@Nonnull LinkedList<Object> elements) {
		return elements.contains("z");
	}

	@CheckReturnValue
	@Nonnull
	static List<String> methodReference(@Nonnull String text) {
		return Stream.of(text).map(String::strip).toList();
	}

	@CheckReturnValue
	@Nonnull
	static Object newNames() {
		return new Names();
	}

	@CheckReturnValue
	@Nonnull
	static Object newSearcher() {
		return new Searcher();
	}

	@CheckReturnValue
	@Nullable
	static DetailAST nextSibling(@Nonnull DetailAST ast) {
		return ast.getNextSibling();
	}

	@CheckReturnValue
	@Nonnull
	static String objectToString(@Nonnull Object builder) {
		return builder.toString();
	}

	@CheckReturnValue
	@Nonnull
	static DetailAST parse(@Nonnull FileText text) throws CheckstyleException {
		return JavaParser.parseFileText(text, Options.WITHOUT_COMMENTS);
	}

	@CheckReturnValue
	static boolean removeElement(@Nonnull List<Object> list) {
		return list.remove((Object) "a");
	}

	static void replaceInALoop(@Nonnull String text) {
		var length = 0;
		for (var i = 0; i < text.length(); ++i)
			length += text.replace('z', 'y').length();
	}

	@CheckReturnValue
	static int sameNameElsewhere(@Nonnull Object searcher) {
		return ((Searcher) searcher).indexOf(5);
	}

	@CheckReturnValue
	static boolean setContains(@Nonnull Set<Object> elements) {
		return elements.contains("z");
	}

	@CheckReturnValue
	static boolean superCall(@Nonnull Object names) {
		return ((Names) names).contains("z");
	}

	@CheckReturnValue
	@Nonnull
	private static String withOneMore(@Nonnull String text) {
		return text + "x";
	}

	private UnchargedCalls() {
	}
}