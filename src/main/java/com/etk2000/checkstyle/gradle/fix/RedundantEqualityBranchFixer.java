package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.RedundantEqualityBranchCheck;
import com.etk2000.checkstyle.RedundantEqualityBranchCheck.BranchKind;
import com.etk2000.checkstyle.format.SpanEdges;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Collapses a redundant equality if-else reported by {@code RedundantEqualityBranchCheck}. Reuses the
 * check's {@link RedundantEqualityBranchCheck#classifyAt AST classifier} (so the collapse rule lives in
 * one place) and rewrites the reported line span, keeping the code that shares its first line ahead
 * of the collapse (an {@code else} or label it is the body of, a statement before it) on a line of
 * its own and the code that shares its last line after it. Every comment the collapsed lines held is
 * kept (see {@link #scanComments}).
 */
class RedundantEqualityBranchFixer implements CheckstyleFixer {
	/**
	 * The comments {@link #scanComments} found in a collapse span that the collapse has to carry, and
	 * whether the code kept after the span on its last line ends in one of its own.
	 */
	private record CommentScan(@Nonnull List<String> moved, boolean tail) {}

	@CheckReturnValue
	private static boolean endsWithWord(@Nonnull String text, @Nonnull String word) {
		return text.endsWith(word) && LineText.isWordAt(text, text.length() - word.length(), word);
	}

	/**
	 * Whether the statement collapsed after {@code lead} is the body of what {@code lead} ends with
	 * ({@code else}, {@code do}, a condition's closing parenthesis, a label's or case's colon, a
	 * block's opening brace), rather than one more statement after it.
	 */
	@CheckReturnValue
	private static boolean opensBody(@Nonnull String lead) {
		return switch (lead.charAt(lead.length() - 1)) {
			case ')', ':', '{' -> true;
			default -> endsWithWord(lead, "do") || endsWithWord(lead, "else");
		};
	}

	/**
	 * Every comment on lines {@code [start, end]}, in source order and as written, sorted by where it
	 * starts: {@code lead} before index {@code from} on {@code start}, which stays with the code kept
	 * ahead of the collapse; {@code tail} from index {@code to} on {@code end}, which stays with the
	 * code kept after it; {@code moved} for the rest, which the collapse discards with the span's code
	 * and so has to carry. Null when one of the moved comments, or a lead one, is a block comment that
	 * runs on past its line, or the span starts inside one: the collapse would cut it apart. The scan
	 * starts in the state the lines above leave, so a span opening on a text block's closing line
	 * ({@code """; if (a == b) r = a; // keep}) is read as code and comment rather than as text.
	 */
	@CheckReturnValue
	@Nullable
	private static CommentScan scanComments(@Nonnull List<String> lines, int start, int from, int end, int to) {
		var state = FixerAst.entryState(lines, start);
		if (state.inBlockComment())
			return null;
		final var moved = new ArrayList<String>();
		var tail = false;
		for (var i = start; i <= end; ++i) {
			final var line = lines.get(i);
			var scanState = state;
			var pos = 0;
			while (pos < line.length()) {
				final var marker = JavaLineScanner.firstCommentMarker(line.substring(pos), scanState);
				if (marker < 0)
					break;
				final var at = pos + marker;
				final var inTail = i == end && at >= to;
				final var close = line.startsWith("//", at) ? line.length() : line.indexOf("*/", at + 2);
				if (close < 0) {
					if (!inTail)
						return null;
					tail = true;
					break;
				}
				final var commentEnd = line.startsWith("//", at) ? line.length() : close + 2;
				if (inTail)
					tail = true;
				else if (i != start || at >= from)
					moved.add(line.substring(at, commentEnd).stripTrailing());
				scanState = LexerState.NONE;
				pos = commentEnd;
			}
			state = JavaLineScanner.stateAfter(line, state);
		}
		return new CommentScan(List.copyOf(moved), tail);
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var redundancy = FixerAst.locate(
				lines,
				lineIndex,
				charColumn,
				(root, line, column) -> RedundantEqualityBranchCheck.classifyAt(root, lines, line, column)
		);
		if (redundancy == null)
			return FixerAst.noTarget(lines, lineIndex, charColumn);

		final int start;
		final int end;
		final String statement;
		if (redundancy.declLine() >= 0) {
			start = redundancy.declLine();
			end = redundancy.collapseReturnLine();
			statement = "return " + redundancy.hint() + ";";
		}
		else {
			start = redundancy.startLine();
			end = redundancy.endLine();
			statement = redundancy.kind() == BranchKind.ASSIGN
					? redundancy.target() + " = " + redundancy.hint() + ";"
					: "return " + redundancy.hint() + ";";
		}
		if (start < 0 || start > end || end >= lines.size())
			return new SkipResult(SkipMessages.FIX_BOUNDS);

		final var firstLine = lines.get(start);
		final var lastLine = lines.get(end);
		final var from = LineText.charIndexOfColumn(firstLine, redundancy.firstColumn());
		final var to = LineText.charIndexOfColumn(lastLine, redundancy.endColumn());
		final var comments = scanComments(lines, start, from, end, to);
		if (comments == null)
			return new SkipResult(SkipMessages.REDUNDANT_EQUALITY_SKIP_COMMENT);

		final var lead = firstLine.substring(0, from).stripTrailing();
		final var tail = lastLine.substring(to).stripTrailing();
		// a lone comment trails the statement it was written in; more, a tail already ending in one,
		// or a tail opening a text block, after which nothing may follow, each go on a line of their
		// own above it
		final var trailing = comments.moved().size() == 1 && !comments.tail()
				&& !SpanEdges.appendableAfter(comments.moved().getFirst(), tail).isEmpty();
		final var collapsed = statement + tail + (trailing ? " " + comments.moved().getFirst() : "");
		// a lead holding nothing but a comment belongs to no statement of its own
		final var leadCode = JavaLineScanner.stripCommentsAndStrings(
				firstLine, FixerAst.entryState(lines, start)
		).substring(0, from);
		final var indent = leadCode.isBlank()
				? LineText.extractIndent(firstLine)
				: LineText.extractIndent(lines.get(redundancy.leadLine())) + (opensBody(lead) ? "\t" : "");
		final var replacement = new ArrayList<String>();
		if (!lead.isBlank())
			replacement.add(lead);
		if (!trailing) {
			for (var comment : comments.moved())
				replacement.add(indent + comment);
		}
		replacement.add(indent + collapsed);
		return new FixResult(start, end, replacement);
	}
}