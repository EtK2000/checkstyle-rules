package com.etk2000.checkstyle.format;

import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.format.SpanReformat.CannotReformat;
import com.etk2000.checkstyle.format.SpanReformat.Reason;
import com.etk2000.checkstyle.format.SpanReformat.Reformatted;
import com.etk2000.checkstyle.format.SpanReformat.Result;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Re-lays-out a multi-line ternary that is a call argument into the project's canonical shape: the
 * condition on the opening {@code (} line, {@code ? <trueBranch>} on the next line,
 * {@code : <falseBranch>} on the line after, and the closing {@code )} on its own line, with each
 * part collapsed onto a single line.
 *
 * <p>The source is sliced at the {@code (}, {@code ?}, {@code :} and {@code )} tokens (read off the
 * AST, so a nested ternary, string, or comment inside a branch is carried verbatim within its
 * segment). Because the whole ternary is re-emitted, this also satisfies the opening/closing layout
 * rules on the same ternary. Collapsing is refused when a {@code //} comment would be swallowed by a
 * joined segment; a segment that spans a text block or multi-line block comment is re-emitted verbatim
 * instead. A span that spells a delimiter as a Unicode escape is refused outright, since the literal scan
 * cannot see where it opens a literal or comment.
 *
 * <p>It applies no line-length policy: callers measure the returned lines and decide whether the result
 * is acceptable.
 */
public final class JavaTernaryReformatter {
	/**
	 * Appends a ternary segment to {@code out}: {@code prefix + <collapsed segment>} for a plain segment,
	 * or {@code prefix} then the segment's raw source lines when it spans a text block / multi-line comment
	 * (which cannot be joined onto one line). The segment is {@code lines[startIdx..endIdx]} bounded by
	 * {@code startCol} (exclusive on {@code startIdx}) and {@code endCol} (exclusive on {@code endIdx}).
	 */
	private static void emitSegment(@Nonnull List<String> out, @Nonnull List<String> lines, int startIdx, int startCol, int endIdx, int endCol, @Nonnull String prefix, boolean verbatim, @Nonnull List<String> fragments) {
		if (!verbatim) {
			out.add(prefix + SpanReformat.collapse(fragments));
			return;
		}
		final var raw = new ArrayList<String>();
		final var first = lines.get(startIdx).substring(startCol);
		if (!first.isBlank())
			raw.add(first.strip());
		for (var ln = startIdx + 1; ln < endIdx; ++ln)
			raw.add(lines.get(ln));
		// the literal has closed before the ?/:/) boundary; anything between it and the boundary is
		// non-significant whitespace, so drop it to avoid a trailing space on the emitted line
		final var last = lines.get(endIdx).substring(0, endCol).stripTrailing();
		if (!last.isBlank())
			raw.add(last);
		if (raw.isEmpty())
			out.add(prefix + SpanReformat.collapse(fragments));
		else {
			// when the ?/: ends its line, the first raw line is a whole source line; it begins in code (the
			// boundary token sits on the line above), so its indent is not literal content
			raw.set(0, prefix + raw.getFirst().stripLeading());
			out.addAll(raw);
		}
	}

	@CheckReturnValue
	private static DetailAST enclosingCall(@Nonnull DetailAST node) {
		for (var p = node.getParent(); p != null; p = p.getParent()) {
			final var t = p.getType();
			if (t == TokenTypes.CTOR_CALL || t == TokenTypes.ENUM_CONSTANT_DEF || t == TokenTypes.LITERAL_NEW || t == TokenTypes.METHOD_CALL
					|| t == TokenTypes.SUPER_CTOR_CALL)
				return p;
		}
		return null;
	}

	/** The index of the line holding {@code call}'s {@code (}. */
	@CheckReturnValue
	private static int openIndex(@Nonnull DetailAST call) {
		final var lparen = call.findFirstToken(TokenTypes.LPAREN);
		return (lparen != null ? lparen.getLineNo() : call.getLineNo()) - 1;
	}

	/**
	 * Re-lays-out the ternary whose {@code QUESTION} node is {@code question}. The ternary must be a call
	 * argument; {@code lines} are the current source lines the {@code question} AST was parsed from.
	 */
	@CheckReturnValue
	@Nonnull
	public static Result reformat(@Nonnull List<String> lines, @Nonnull DetailAST question) {
		final var openIdx = openIndex(enclosingCall(question));
		return reformat(lines, question, SpanReformat.lexerStateAt(lines, openIdx), SpanReformat.leadingTabs(lines.get(openIdx)));
	}

	/**
	 * {@link #reformat(List, DetailAST)} given {@code openState}, the state the line holding the call's
	 * {@code (} begins in, and {@code baseTabs}, the tabs its condition and {@code )} lines are
	 * indented by. The call may also be a {@code this(...)} or an enum constant.
	 */
	@CheckReturnValue
	@Nonnull
	public static Result reformat(@Nonnull List<String> lines, @Nonnull DetailAST question, @Nonnull LexerState openState, int baseTabs) {
		final var colon = question.findFirstToken(TokenTypes.COLON);
		final var call = enclosingCall(question);
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		final var openIdx = openIndex(call);
		final var qIdx = question.getLineNo() - 1;
		final var qCol = SpanReformat.charColumn(lines, question);
		final var cIdx = colon.getLineNo() - 1;
		final var cCol = SpanReformat.charColumn(lines, colon);
		final var closeIdx = rparen.getLineNo() - 1;
		final var closeCol = SpanReformat.charColumn(lines, rparen);

		if (SpanReformat.hasEscapedDelimiter(lines, openIdx, closeIdx))
			return new CannotReformat(Reason.ESCAPED_DELIMITER);

		final var beginsInLiteral = SpanReformat.beginsInMultilineLiteralByLine(lines, openIdx, closeIdx, openState);
		final var headVerbatim = spansLiteral(beginsInLiteral, openIdx, openIdx, qIdx);
		final var trueVerbatim = spansLiteral(beginsInLiteral, openIdx, qIdx, cIdx);
		final var falseVerbatim = spansLiteral(beginsInLiteral, openIdx, cIdx, closeIdx);

		final var headFragments = SpanReformat.slice(lines, openIdx, 0, qIdx, qCol);
		final var trueFragments = SpanReformat.slice(lines, qIdx, qCol + 1, cIdx, cCol);
		final var falseFragments = SpanReformat.slice(lines, cIdx, cCol + 1, closeIdx, closeCol);

		// a `//` comment on a joined line would swallow the rest, but only for a segment being COLLAPSED.
		// The head slice starts at column 0, so it needs the state threaded from the file start; the other
		// two start just past the `?`/`:`, which is code, so they begin in NONE
		if ((!headVerbatim && SpanReformat.swallowsComment(headFragments, openState))
				|| (!trueVerbatim && SpanReformat.swallowsComment(trueFragments, LexerState.NONE))
				|| (!falseVerbatim && SpanReformat.swallowsComment(falseFragments, LexerState.NONE)))
			return new CannotReformat(Reason.COMMENT_ON_JOINED_LINE);

		final var broken = new ArrayList<String>();
		emitSegment(broken, lines, openIdx, 0, qIdx, qCol, "", headVerbatim, headFragments);
		emitSegment(broken, lines, qIdx, qCol + 1, cIdx, cCol, "? ", trueVerbatim, trueFragments);
		emitSegment(broken, lines, cIdx, cCol + 1, closeIdx, closeCol, ": ", falseVerbatim, falseFragments);
		broken.add(lines.get(closeIdx).substring(closeCol));
		broken.set(0, SpanReformat.firstLineIndent(lines, openIdx, openState) + broken.getFirst());
		return new Reformatted(openIdx, closeIdx, JavaSpanReindenter.reindent(broken, baseTabs, openState));
	}

	@CheckReturnValue
	private static boolean spansLiteral(@Nonnull boolean[] beginsInLiteral, int openIdx, int fromIdx, int toIdx) {
		for (var ln = fromIdx + 1; ln <= toIdx; ++ln) {
			if (beginsInLiteral[ln - openIdx])
				return true;
		}
		return false;
	}

	private JavaTernaryReformatter() {
	}
}