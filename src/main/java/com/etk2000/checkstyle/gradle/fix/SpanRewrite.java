package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.format.SpanEdges;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Turns a span a check located into the single line that replaces it, keeping whatever the span's
 * own first and last lines held outside it.
 *
 * <p>The counterpart to {@link AstSplice} for a fixer working from a {@link TextSpan} rather than
 * from a node, and for one whose span may run across lines: {@code AstSplice} refuses a cross-line
 * span by design, because its callers rewrite a token in place rather than fold a construct.
 */
final class SpanRewrite {
	/** Whether a line of {@code span} past its first one begins inside a text block. */
	@CheckReturnValue
	private static boolean crossesATextBlock(@Nonnull List<String> lines, @Nonnull TextSpan span) {
		var state = LexerState.NONE;
		for (var i = span.start().line(); i < span.end().line(); ++i) {
			final var line = lines.get(i);
			state = JavaLineScanner.stateAfter(line.substring(i == span.start().line() ? span.start().index() : 0), state);
			if (state.inTextBlock())
				return true;
		}
		return false;
	}

	/**
	 * The comments written inside {@code span} that {@code emitted} does not carry again, in source
	 * order: the text the replacement would lose. A comment counts as carried only when {@code emitted}
	 * holds it as a comment: the same text inside a string literal there does not carry it.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> droppedComments(@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull String emitted) {
		final var carried = SpanComments.inside(
				List.of(emitted),
				new TextSpan(new TextPos(0, 0), new TextPos(0, emitted.length())),
				List.of()
		);
		final var dropped = new ArrayList<String>();
		var from = 0;
		for (var comment : SpanComments.inside(lines, span, List.of())) {
			final var at = carried.subList(from, carried.size()).indexOf(comment);
			if (at < 0)
				dropped.add(comment);
			else
				from += at + 1;
		}
		return dropped;
	}

	/**
	 * Whether the text of {@code [start, end)} ends inside a block comment or a text block it opened
	 * itself. Such a span cannot be replaced at all: the lines carrying the rest of the literal sit
	 * below {@code end} and are left behind, orphaned, once its opener goes. That is true whether or
	 * not the span is folded, so this applies to a single-line span as much as to a multi-line one.
	 *
	 * <p>Package-visible because a fixer that assembles its own replacement rather than going through
	 * {@link #replacing} owes the same guard, and a second copy of it would drift from this one.
	 */
	@CheckReturnValue
	static boolean leavesALiteralOpen(
			@Nonnull List<String> lines, @Nonnull TextPos start, @Nonnull TextPos end
	) {
		var state = LexerState.NONE;
		for (var i = start.line(); i <= end.line(); ++i) {
			final var line = lines.get(i);
			state = JavaLineScanner.stateAfter(
					line.substring(i == start.line() ? start.index() : 0, i == end.line() ? end.index() : line.length()),
					state
			);
		}
		return state.inMultilineLiteral();
	}

	/**
	 * Whether {@code fix} pushes a line past {@link LineLength#MAX_LINE_LENGTH} that was not already
	 * past it. A span whose own source is already over the budget cannot be brought under it by
	 * folding, and refusing those would keep the construct for good.
	 */
	@CheckReturnValue
	static boolean lengthensPastBudget(
			@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull FixResult fix
	) {
		if (fix.replacement().stream().noneMatch(SpanRewrite::overBudget))
			return false;

		for (var line = span.start().line(); line <= span.end().line(); ++line) {
			if (overBudget(lines.get(line)))
				return false;
		}
		return true;
	}

	/**
	 * Whether {@link #replacingKeepingComments} refuses {@code span} because a comment it would merge
	 * into the one trailing comment is not {@linkplain SpanComments#mergeable mergeable}, so a caller
	 * can tell that refusal from the others.
	 */
	@CheckReturnValue
	static boolean mergesAnUnmergeableComment(@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull String emitted) {
		if (AstSpan.outOfBounds(lines, span.start(), span.end()))
			return false;
		final var dropped = droppedComments(lines, span, emitted);
		return mergesComments(span, dropped) && !SpanComments.mergeable(dropped);
	}

	/**
	 * Whether {@link #replacingKeepingComments} joins {@code dropped} into one trailing comment, rather
	 * than having none to keep or following the emitted text with a one-line span's block comments.
	 */
	@CheckReturnValue
	private static boolean mergesComments(@Nonnull TextSpan span, @Nonnull List<String> dropped) {
		return !dropped.isEmpty() && (span.start().line() != span.end().line()
				|| !dropped.stream().allMatch(comment -> comment.startsWith("/*")));
	}

	@CheckReturnValue
	private static boolean overBudget(@Nonnull String line) {
		return LineLength.tabExpandedLength(line) > LineLength.MAX_LINE_LENGTH;
	}

	/**
	 * The edit replacing {@code span} with {@code emitted}, or null when that replacement is unsafe
	 * or would change nothing.
	 *
	 * <p>Null covers four cases, all of which a caller treats the same way (leave the violation
	 * alone): the span does not describe a sliceable region; {@code emitted} carries a line
	 * terminator; the span cannot be replaced, either because folding it onto one line would lose a
	 * comment or because its own text leaves a literal open; the result is the source text.
	 *
	 * <p>Which of the four a caller can actually reach depends on what its span may contain. One
	 * whose interior is an arbitrary expression list, such as {@link RedundantArrayCreationFixer},
	 * can reach the text-block cause and has to tell it apart from the comment one. One whose span
	 * is a fixed grammatical shape cannot: every position inside a {@link PreferBulkOperationFixer}
	 * span is either structural or an operand the check already refuses when it carries a text
	 * block, so a comment is the only cause left there and the single reason it maps to is exact.
	 * That fixer carries no bounds guard of its own, so the out-of-bounds cause is part of that
	 * claim rather than someone else's: every position in its span is read off this same buffer by
	 * the classifier.
	 *
	 * <p>Note what is <em>not</em> refused. A comment written inside a <strong>single-line</strong>
	 * span is discarded along with the rest of the span's text, because nothing is being folded and
	 * the comment sits in the region the caller asked to replace. A caller whose emitted text does not
	 * carry that comment again goes through {@link #replacingKeepingComments} instead.
	 *
	 * <p>A multi-line span whose text strips to nothing is refused rather than folded, which is a
	 * stricter answer than the fold's safety needs; it falls out of using {@code sliceSpan} as the
	 * gate. No caller folds whitespace, so it has not been worth a separate predicate.
	 */
	@CheckReturnValue
	@Nullable
	static FixResult replacing(@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull String emitted) {
		final var start = span.start();
		final var end = span.end();
		if (AstSpan.outOfBounds(lines, start, end))
			return null;
		// a terminator inside the emitted text would go into one element of the replacement, where
		// it desynchronises every later line index: a FixResult counts its lines by element
		if (emitted.indexOf('\n') >= 0 || emitted.indexOf('\r') >= 0)
			return null;
		// folding a multi-line span onto one line is only safe when nothing inside it needs a line
		// of its own: a `//` comment would comment out everything appended after it, and a text
		// block's opening delimiter must be the last thing on its line. sliceSpan refuses a comment
		// or a literal carried INTO a line, which is why the gate is its result rather than a scan
		// written again here; what it does not refuse is a span whose own last line LEAVES one open,
		// because it tests the carried-in state at the top of each line and discards the state the
		// final line produces. Measured: a span ending in `"""` sliced to `foo("""` and folded,
		// deleting the opener and orphaning the block's content on the lines below.
		if ((start.line() != end.line() && AstSpan.sliceSpan(lines, start, end) == null)
				|| leavesALiteralOpen(lines, start, end))
			return null;

		final var edges = SpanEdges.of(lines, start.line(), start.index(), end.line(), end.index());
		final var rewritten = edges.prefix() + emitted + edges.suffix();
		// a position that resolved to a construct already in this form would otherwise count as a
		// fix and send the file round the pipeline again, up to the pass limit, without ever
		// changing anything. Only a single-line span can come back unchanged, since folding several
		// lines into one always sheds lines
		if (start.line() == end.line() && rewritten.equals(lines.get(start.line())))
			return null;
		return new FixResult(start.line(), end.line(), List.of(rewritten));
	}

	/**
	 * {@link #replacing}, keeping the text of every comment inside {@code span} that {@code emitted}
	 * does not carry again. Block comments on a one-line span follow the emitted text, where they
	 * stood; any other set, one holding a {@code //} comment or one a fold joins onto a single line,
	 * becomes one trailing comment at the end of that line. Null when {@link #replacing} would refuse
	 * the span for its own reasons, when the line's own tail leaves a block comment or a text block
	 * open, where a trailing comment cannot go, and when a comment that would join the trailing one is
	 * not {@linkplain SpanComments#mergeable mergeable}.
	 */
	@CheckReturnValue
	@Nullable
	static FixResult replacingKeepingComments(@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull String emitted) {
		final var start = span.start();
		final var end = span.end();
		if (AstSpan.outOfBounds(lines, start, end))
			return null;
		final var dropped = droppedComments(lines, span, emitted);
		if (dropped.isEmpty())
			return replacing(lines, span, emitted);
		if (!mergesComments(span, dropped))
			return replacing(lines, span, emitted + ' ' + String.join(" ", dropped));
		if (!SpanComments.mergeable(dropped) || emitted.indexOf('\n') >= 0 || emitted.indexOf('\r') >= 0 || leavesALiteralOpen(lines, start, end)
				|| crossesATextBlock(lines, span))
			return null;

		final var edges = SpanEdges.of(lines, start.line(), start.index(), end.line(), end.index());
		final var merged = SpanComments.merge(dropped);
		final var comment = edges.appendableComment(merged);
		if (comment.isEmpty() && !merged.isEmpty())
			return null;
		final var rewritten = edges.prefix() + emitted + edges.suffix() + (comment.isEmpty() ? "" : ' ' + comment);
		return new FixResult(start.line(), end.line(), List.of(rewritten));
	}

	private SpanRewrite() {
	}
}