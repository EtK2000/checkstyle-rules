package com.etk2000.checkstyle.work;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.Collections;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Ways to do more than linear work by accident, for {@code ScalingAssertionsTest} to run instrumented. */
public final class PlantedRegressions {
	static void buildsTheTextEachTime(int n) {
		final var builder = new StringBuilder();
		var length = 0;
		for (var i = 0; i < n; ++i) {
			builder.append('x');
			length += builder.toString().length();
		}
	}

	static void containsBeforeEachAdd(int n) {
		final var seen = new ArrayList<Integer>();
		for (var i = 0; i < n; ++i) {
			if (!seen.contains(i))
				seen.add(i);
		}
	}

	static void cutsTheTextEachTime(int n) {
		var text = "x".repeat(n);
		while (!text.isEmpty())
			text = text.substring(1);
	}

	@CheckReturnValue
	static int exponential(int n) {
		return n == 0 ? 0 : exponential(n - 1) + exponential(n - 1);
	}

	/** {@code body} is that of a class with {@code n} fields. */
	static void findsTheLastTokenEachTime(int n, @Nonnull DetailAST body) {
		var line = 0;
		for (var i = 0; i < n; ++i)
			line += body.findFirstToken(TokenTypes.RCURLY).getLineNo();
	}

	@CheckReturnValue
	static int nestedLoop(int n) {
		var sum = 0;
		for (var i = 0; i < n; ++i) {
			for (var j = 0; j < n; ++j)
				++sum;
		}
		return sum;
	}

	static void removesFromTheEnd(int n) {
		final var list = new ArrayList<>(Collections.nCopies(n, 0));
		while (!list.isEmpty())
			list.removeLast();
	}

	static void removesFromTheStart(int n) {
		final var list = new ArrayList<>(Collections.nCopies(n, 0));
		while (!list.isEmpty())
			list.removeFirst();
	}

	private PlantedRegressions() {
	}
}