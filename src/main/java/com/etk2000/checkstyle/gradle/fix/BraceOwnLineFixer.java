package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.BraceOwnLineCheck;
import com.etk2000.checkstyle.BraceOwnLineCheck.BraceSite;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstQuery;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Fixer for {@code BraceOwnLineCheck}: pulls the opening brace up onto the header's last line.
 *
 * <p>A comment trailing the header stays at the end of the joined line, after the brace. Every
 * other comment between the header and the brace, including one ahead of the brace on its own line,
 * becomes the block's first line. What follows the brace on its line rides up with it, unless the
 * header's comment is already there, a comment moved into the block, or a comment in it would act on
 * the header's line; it then follows them as the block's next line, splitting a block that closes on
 * the brace line.
 *
 * <p>A brace indented differently from its statement has the block re-indented to the statement's
 * indent, which is refused when a text block inside would change value.
 */
final class BraceOwnLineFixer implements CheckstyleFixer {
	/**
	 * Whether what follows the brace on its line holds a comment that would act on the header's line: a
	 * tool directive in the block, which would start covering the header, or any comment when that line
	 * holds an empty statement, which it would mark as deliberate.
	 */
	@CheckReturnValue
	private static boolean holdsCommentTiedToItsLine(
			@Nonnull List<String> lines, @Nonnull BraceSite site, int headerLine
	) {
		final var braceLine = site.brace().getLineNo() - 1;
		final var braceText = lines.get(braceLine);
		final var start = new TextPos(
				braceLine, LineText.charIndexOfColumn(braceText, site.brace().getColumnNo()) + 1
		);
		final var lineEnd = new TextPos(braceLine, braceText.length());
		final var blockEnd = site.close().getLineNo() == site.brace().getLineNo()
				? new TextPos(braceLine, LineText.charIndexOfColumn(braceText, site.close().getColumnNo()))
				: lineEnd;
		return SpanComments.holdsDirective(lines, new TextSpan(start, blockEnd))
				|| !SpanComments.inside(lines, new TextSpan(start, lineEnd), List.of()).isEmpty()
						&& FixerAst.holdsEmptyStatement(
								lines, site.owner(), headerLine, 0, lines.get(headerLine).length()
						);
	}

	/**
	 * {@code line} with its {@code from} indent prefix replaced by {@code to}, or {@code null} when
	 * it does not start with that prefix.
	 */
	@CheckReturnValue
	@Nullable
	private static String reindented(@Nonnull String line, @Nonnull String from, @Nonnull String to) {
		return line.startsWith(from) ? to + line.substring(from.length()) : null;
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		final var site = requireNonNull(
				BraceOwnLineCheck.siteAt(root, lineIndex, LineText.columnOfCharIndex(lines.get(lineIndex), column))
		);

		final var headerLine = site.headerEndLine() - 1;
		final var braceLine = site.brace().getLineNo() - 1;
		final var closeLine = site.close().getLineNo() - 1;
		final var braceText = lines.get(braceLine);
		final var braceIndex = LineText.charIndexOfColumn(braceText, site.brace().getColumnNo());
		final var statementIndent = LineText.extractIndent(lines.get(AstQuery.firstLine(site.owner()) - 1));
		final var bodyIndent = statementIndent + '\t';
		final var masked = FixerAst.maskAll(lines);

		final var headerText = lines.get(headerLine);
		final var codeEnd = masked.get(headerLine).stripTrailing().length();
		final var headerComment = headerText.substring(codeEnd).strip();

		// lines between the header and the brace are comments or blank. A block comment the header
		// line opens keeps its continuation lines verbatim right below it; any other comment moves
		// into the block at the body indent, a multi-line one shifted as a whole
		final var moved = new ArrayList<String>();
		var state = FixerAst.entryState(lines, headerLine + 1);
		var continuesHeaderComment = state.inBlockComment();
		var openerIndent = "";
		for (var i = headerLine + 1; i <= braceLine; ++i) {
			final var text = i == braceLine ? braceText.substring(0, braceIndex) : lines.get(i);
			if (state.inBlockComment()) {
				if (continuesHeaderComment)
					moved.add(text.stripTrailing());
				else {
					final var shifted = reindented(text, openerIndent, bodyIndent);
					moved.add((shifted == null ? text : shifted).stripTrailing());
				}
			}
			else if (!text.isBlank()) {
				openerIndent = LineText.extractIndent(text);
				moved.add(bodyIndent + text.strip());
			}
			state = JavaLineScanner.stateAfter(text, state);
			if (!state.inBlockComment())
				continuesHeaderComment = false;
		}

		final var afterBrace = braceText.substring(braceIndex + 1).stripTrailing();
		final var result = new ArrayList<String>();
		final var head = headerText.substring(0, codeEnd) + " {";
		// riding up ahead of moved comments would put the brace line's text out of source order, and a
		// block comment it leaves open would take the moved ones in, the first `*/` among them ending it
		if (headerComment.isEmpty() && moved.isEmpty() && !holdsCommentTiedToItsLine(lines, site, headerLine))
			result.add(head + afterBrace);
		else {
			result.add(headerComment.isEmpty() ? head : head + ' ' + headerComment);
			result.addAll(moved);
			if (closeLine == braceLine) {
				final var closeIndex = LineText.charIndexOfColumn(braceText, site.close().getColumnNo());
				final var inner = braceText.substring(braceIndex + 1, closeIndex).strip();
				if (!inner.isEmpty())
					result.add(bodyIndent + inner);
				result.add(statementIndent + braceText.substring(closeIndex).stripTrailing());
			}
			else if (!afterBrace.isBlank())
				result.add(bodyIndent + afterBrace.strip());
		}

		final var braceEntry = FixerAst.entryState(lines, braceLine);
		// a brace line that begins inside a block comment is indented for the comment, not the brace
		final var braceIndent = braceEntry.inBlockComment() ? statementIndent : LineText.extractIndent(braceText);
		if (closeLine == braceLine || braceIndent.equals(statementIndent))
			return new FixResult(headerLine, braceLine, result);

		// shifting every line of a text block by the same prefix keeps its incidental indentation,
		// and with it the value; a content line that lacks the prefix cannot shift with the rest
		state = JavaLineScanner.stateAfter(braceText, braceEntry);
		for (var i = braceLine + 1; i <= closeLine; ++i) {
			final var text = lines.get(i);
			final var shifted = text.isBlank() ? text : reindented(text, braceIndent, statementIndent);
			if (shifted == null && state.inTextBlock())
				return new SkipResult(SkipMessages.BRACE_OWN_LINE_SKIP_TEXT_BLOCK);
			result.add(shifted == null ? text : shifted);
			state = JavaLineScanner.stateAfter(text, state);
		}
		return new FixResult(headerLine, closeLine, result);
	}
}