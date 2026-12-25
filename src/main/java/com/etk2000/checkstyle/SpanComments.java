package com.etk2000.checkstyle;

import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Works out which comments a rewrite cannot leave where they are, and what single trailing comment
 * they become. Shared by the checks and fixers that re-emit a multi-line span on fewer lines than it
 * occupied: every comment inside such a span either travels with text the rewrite copies verbatim, or
 * has to be moved, because a {@code //} comment on a joined line would comment out the code after it.
 */
public final class SpanComments {
	/** The end of a block comment with its star, its slash or both spelled as a unicode escape. */
	private static final Pattern ESCAPED_END =
			Pattern.compile("(?<!\\\\)(?:\\\\\\\\)*+\\\\u+002[Aa](?:/|\\\\u+002[Ff])|\\*\\\\u+002[Ff]");

	/**
	 * The index just past the comment starting at {@code at} in {@code text}, or {@code text.length()}
	 * when it runs to the end of the line (a {@code //} comment, or a block comment still open there).
	 */
	@CheckReturnValue
	private static int commentEnd(@Nonnull String text, int at, @Nonnull LexerState state) {
		if (state.inBlockComment()) {
			final var close = JavaLineScanner.multilineLiteralCloseIndex(text, state);
			return close < 0 ? text.length() : close;
		}
		if (text.startsWith("//", at))
			return text.length();
		final var close = text.indexOf("*/", at + 2);
		return close < 0 ? text.length() : close + 2;
	}

	/**
	 * Whether {@code comments}, the ones inside {@code span}, are a single comment that ends both the
	 * span and its last line, and that still trails the same code once {@code emitted} replaces the
	 * span. On a one-line span it stays on that line after the same code, so even a tool directive
	 * acts on what it did. On a span of several lines that holds only when the code ahead of it on
	 * the last line is exactly the last line of {@code emitted}: a rewrite that folds lines together
	 * puts other code beside it, which a directive acting on its own line would then cover too. Not
	 * when its unicode escapes do not all read as plain characters, for the reason {@link #mergeable}
	 * gives.
	 */
	@CheckReturnValue
	private static boolean endsItsLine(
			@Nonnull List<String> lines,
			@Nonnull TextSpan span,
			@Nonnull List<String> comments,
			@Nullable String emitted
	) {
		if (comments.size() != 1)
			return false;
		final var oneLine = span.start().line() == span.end().line();
		final var line = lines.get(span.end().line());
		final var comment = comments.getFirst().stripTrailing();
		final var code = line.substring(oneLine ? span.start().index() : 0, span.end().index()).stripTrailing();
		if (!line.substring(span.end().index()).isBlank() || !code.endsWith(comment)
				|| JavaStringLiterals.translateUnicodeEscapes(comment) == null)
			return false;
		return oneLine || emitted != null && code.substring(0, code.length() - comment.length()).strip()
				.equals(emitted.substring(emitted.lastIndexOf('\n') + 1).strip());
	}

	/**
	 * Whether a block comment of {@code comments}, listed as {@link #inside} or
	 * {@link SourceComments#scan} lists them, holds a <code>*&#47;</code> spelled with unicode escapes.
	 * It ends the comment for javac alone, so what reads here as the rest of the comment is code, and a
	 * rewrite working from this reading would move, delete or misplace it.
	 */
	@CheckReturnValue
	public static boolean hidesCode(@Nonnull List<String> comments) {
		var inBlock = false;
		for (var comment : comments) {
			if (!inBlock && comment.startsWith("//"))
				continue;
			// the star of an opener cannot be the one ending the comment
			final var from = inBlock ? 0 : "/*".length();
			if (ESCAPED_END.matcher(comment).find(from))
				return true;
			inBlock = !comment.stripTrailing().substring(from).endsWith("*/");
		}
		return false;
	}

	/** Whether a comment written inside {@code span} is a {@linkplain SourceComments#isAnyDirective directive}. */
	@CheckReturnValue
	public static boolean holdsDirective(@Nonnull List<String> lines, @Nonnull TextSpan span) {
		for (var comment : inside(lines, span, List.of())) {
			if (SourceComments.isAnyDirective(comment))
				return true;
		}
		return false;
	}

	/**
	 * Every comment written inside {@code span}, in source order and exactly as written. A block
	 * comment inside one of the {@code kept} regions is left out, because it travels with the text
	 * copied from there; a {@code //} comment is listed even from a kept region, since anything
	 * re-emitted after it on the same line would be commented out. A block comment written across lines
	 * comes back one piece per line, and a later piece starting with {@code //} is still its text.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> inside(
			@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull List<TextSpan> kept
	) {
		final var found = new ArrayList<String>();
		for (var piece : pieces(lines, span)) {
			if (!piece.continuesBlock() && piece.text().startsWith("//")
					|| !insideAny(kept, piece.line(), piece.index()))
				found.add(piece.text());
		}
		return found;
	}

	@CheckReturnValue
	private static boolean insideAny(@Nonnull List<TextSpan> regions, int line, int index) {
		for (var region : regions) {
			final var afterStart = line > region.start().line()
					|| (line == region.start().line() && index >= region.start().index());
			final var beforeEnd = line < region.end().line()
					|| (line == region.end().line() && index < region.end().index());
			if (afterStart && beforeEnd)
				return true;
		}
		return false;
	}

	/**
	 * Every comment written inside {@code span}, in source order, each on one line: a block comment
	 * written across lines comes back once, its lines stripped and joined with a single space, where
	 * {@link #inside} gives one piece per line. For a rewrite that folds the span onto one line and
	 * re-emits its comments there.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> insideOnOneLine(@Nonnull List<String> lines, @Nonnull TextSpan span) {
		final var found = new ArrayList<String>();
		StringBuilder open = null;
		for (var piece : pieces(lines, span)) {
			final var text = piece.text().strip();
			if (open == null)
				open = new StringBuilder(text);
			else if (!text.isEmpty())
				open.append(' ').append(text);
			if (!piece.runsOn()) {
				found.add(open.toString());
				open = null;
			}
		}
		return found;
	}

	/**
	 * Joins the comments relocated out of a rewritten span into a single trailing comment. Each
	 * comment's delimiters and surrounding whitespace are stripped and the non-empty remainders joined
	 * with a single space under one leading {@code // }. A block comment written across lines comes as
	 * one piece per line ({@link #inside}), so a piece after one left open is block text, even one
	 * that starts with {@code //}, and only its {@code *} margin and the closing {@code *}{@code /} go.
	 * Content-less comments are dropped; an empty string is returned when nothing survives.
	 */
	@CheckReturnValue
	@Nonnull
	public static String merge(@Nonnull List<String> comments) {
		final var texts = new ArrayList<String>();
		var inBlock = false;
		for (var comment : comments) {
			var text = comment.strip();
			if (!inBlock && text.startsWith("//"))
				text = text.substring(2);
			else {
				if (!inBlock && text.startsWith("/*"))
					text = text.substring(2);
				inBlock = !text.endsWith("*/");
				if (!inBlock)
					text = text.substring(0, text.length() - 2);
				while (text.startsWith("*"))
					text = text.substring(1);
			}
			text = text.strip();
			if (!text.isEmpty())
				texts.add(text);
		}
		return texts.isEmpty() ? "" : "// " + String.join(" ", texts);
	}

	/**
	 * Whether {@link #merge} can join {@code comments} into one {@code //} comment without changing what
	 * the file means. Not when one is a tool directive: the merge moves it onto a line it was not
	 * written for, or into one comment with another directive ({@code // CHECKSTYLE:OFF} and
	 * {@code // CHECKSTYLE:ON} would become one), which changes the lines it acts on. Not when one's
	 * unicode escapes do not all read as plain characters: an escaped line terminator is prose inside
	 * a block comment but ends a {@code //} comment, turning the rest of the merged text into code
	 * (JLS 3.3). Not when one {@linkplain #hidesCode hides code}.
	 */
	@CheckReturnValue
	public static boolean mergeable(@Nonnull List<String> comments) {
		for (var comment : comments) {
			if (SourceComments.isAnyDirective(comment) || JavaStringLiterals.translateUnicodeEscapes(comment) == null)
				return false;
		}
		return !hidesCode(comments);
	}

	/** The pieces of every comment written inside {@code span}, in source order, one per line a comment is written on. */
	@CheckReturnValue
	@Nonnull
	private static List<CommentPiece> pieces(@Nonnull List<String> lines, @Nonnull TextSpan span) {
		final var found = new ArrayList<CommentPiece>();
		var state = LexerState.NONE;
		for (var i = span.start().line(); i <= span.end().line(); ++i) {
			final var line = lines.get(i);
			final var from = i == span.start().line() ? span.start().index() : 0;
			final var to = i == span.end().line() ? span.end().index() : line.length();
			final var text = line.substring(from, to);
			final var lineEnd = JavaLineScanner.stateAfter(text, state);
			var scanState = state;
			var scan = 0;
			while (scan < text.length()) {
				final var marker = JavaLineScanner.firstCommentMarker(text.substring(scan), scanState);
				if (marker < 0)
					break;
				final var at = scan + marker;
				final var close = commentEnd(text, at, scanState);
				final var runsOn = close >= text.length() && lineEnd.inBlockComment();
				found.add(new CommentPiece(
						i, from + at, text.substring(at, close), scanState.inBlockComment(), runsOn
				));
				if (close >= text.length())
					break;
				// a closed comment leaves the lexer where it started, and `scan` never lands in a literal
				scanState = LexerState.NONE;
				scan = Math.max(close, scan + 1);
			}
			state = lineEnd;
		}
		return found;
	}

	/**
	 * The one trailing comment carrying everything inside {@code span} that the rewrite cannot leave in
	 * place ({@link #inside}), in source order, or an empty string when nothing has to move.
	 *
	 * <p>Null when a comment that moves is not {@linkplain #mergeable mergeable}, unless it is the
	 * only one and already {@linkplain #endsItsLine ends the line} it would trail. A directive
	 * anywhere else ends up after code it was written ahead of, or on a line holding code it was not
	 * written beside, which changes the lines it acts on. Null as well when any comment in
	 * {@code span} {@linkplain #hidesCode hides code}, one inside a kept region included.
	 */
	@CheckReturnValue
	@Nullable
	public static String relocate(
			@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull List<TextSpan> kept
	) {
		return relocate(lines, span, kept, null);
	}

	/**
	 * {@link #relocate(List, TextSpan, List)} for a rewrite whose replacement text {@code emitted} is
	 * known, which also keeps a lone comment ending a span of several lines when the last line of
	 * {@code emitted} holds the same code it trailed.
	 */
	@CheckReturnValue
	@Nullable
	public static String relocate(
			@Nonnull List<String> lines,
			@Nonnull TextSpan span,
			@Nonnull List<TextSpan> kept,
			@Nullable String emitted
	) {
		if (hidesCode(inside(lines, span, List.of())))
			return null;
		final var comments = inside(lines, span, kept);
		return mergeable(comments) || endsItsLine(lines, span, comments, emitted) ? merge(comments) : null;
	}

	private SpanComments() {
	}
}