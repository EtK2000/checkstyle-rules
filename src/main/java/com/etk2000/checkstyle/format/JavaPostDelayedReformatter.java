package com.etk2000.checkstyle.format;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.ast.AstQuery;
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
 * Re-lays-out a {@code Handler.postDelayed(inlineBlock, delay)} call (as classified by
 * {@link ArgLayoutClassifier#isPostDelayedWithInlineBlock}), where the first argument is a braced lambda
 * or an anonymous class, into its canonical shape: when the first argument is a braced lambda whose body
 * is a single expression statement and the whole call fits within the caller's max line width, the braces
 * are unwrapped and the call is collapsed onto one line ({@code handler.postDelayed(() -> stmt, delay);});
 * otherwise (a multi-statement / non-expression lambda body, an anonymous class, or a collapsed form that
 * exceeds the width) the block opens on the {@code (} line, its body stays multi-line, and the closing
 * {@code }, delay);} lands on one line after the body.
 */
public final class JavaPostDelayedReformatter {
	private static void addCode(@Nonnull List<String> out, @Nonnull String text) {
		if (!text.isBlank())
			out.add(text.strip());
	}

	/**
	 * Re-lays-out {@code call} (a {@code postDelayed} {@code METHOD_CALL} with a braced-lambda or
	 * anonymous-class first argument and a delay second argument). {@code lines} are the current source lines the {@code call}
	 * AST was parsed from; the one-line form is produced only when it fits within {@code maxLineWidth}
	 * (tabs expanded to {@code tabWidth}).
	 */
	@CheckReturnValue
	@Nonnull
	public static Result reformat(@Nonnull List<String> lines, @Nonnull DetailAST call, int maxLineWidth, int tabWidth) {
		// a METHOD_CALL has no LPAREN child: the call token itself sits at the opening `(`
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		final var elist = call.findFirstToken(TokenTypes.ELIST);
		if (rparen == null || elist == null)
			return new CannotReformat(Reason.STALE);

		DetailAST lambdaArg = null, delayArg = null;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.COMMA)
				continue;
			if (lambdaArg == null)
				lambdaArg = child;
			else if (delayArg == null)
				delayArg = child;
			else
				return new CannotReformat(Reason.STALE);
		}
		if (lambdaArg == null || delayArg == null)
			return new CannotReformat(Reason.STALE);

		// a braced lambda's body is an SLIST, an anonymous class's an OBJBLOCK; the SLIST node IS the lambda's
		// `{`, while an OBJBLOCK has an LCURLY child
		final var block = ArgLayoutClassifier.directInlineBlock(lambdaArg);
		if (block == null)
			return new CannotReformat(Reason.STALE);
		final var braceBody = block.getType() == TokenTypes.LAMBDA
				? block.findFirstToken(TokenTypes.SLIST) : block.findFirstToken(TokenTypes.OBJBLOCK);
		if (braceBody == null)
			return new CannotReformat(Reason.STALE);
		final var lcurly = braceBody.getType() == TokenTypes.SLIST ? braceBody : braceBody.findFirstToken(TokenTypes.LCURLY);
		final var rcurly = braceBody.findFirstToken(TokenTypes.RCURLY);
		if (lcurly == null || rcurly == null)
			return new CannotReformat(Reason.STALE);

		final var openIdx = call.getLineNo() - 1;
		final var lcurlyIdx = lcurly.getLineNo() - 1;
		final var lcurlyCol = SpanReformat.charColumn(lines, lcurly);
		final var rcurlyIdx = rcurly.getLineNo() - 1;
		final var rcurlyCol = SpanReformat.charColumn(lines, rcurly);
		final var closeIdx = rparen.getLineNo() - 1;
		final var rparenCol = SpanReformat.charColumn(lines, rparen);
		if (openIdx < 0 || closeIdx >= lines.size() || openIdx > lcurlyIdx || lcurlyIdx > rcurlyIdx || rcurlyIdx > closeIdx)
			return new CannotReformat(Reason.STALE);
		// a prior same-pass edit that shifted the columns without shifting line numbers would otherwise slice
		// at the wrong character
		if (!SpanReformat.pointsAt(lines, lcurlyIdx, lcurlyCol, '{')
				|| !SpanReformat.pointsAt(lines, rcurlyIdx, rcurlyCol, '}')
				|| !SpanReformat.pointsAt(lines, closeIdx, rparenCol, ')'))
			return new CannotReformat(Reason.STALE);

		var lexer = SpanReformat.lexerStateAt(lines, openIdx);
		for (var i = openIdx; i < closeIdx; ++i) {
			if (SpanReformat.hasTrailingLineComment(lines.get(i), lexer))
				return new CannotReformat(Reason.COMMENT_ON_JOINED_LINE);
			lexer = JavaLineScanner.stateAfter(lines.get(i), lexer);
		}
		if (SpanReformat.hasEscapedDelimiter(lines, openIdx, closeIdx))
			return new CannotReformat(Reason.ESCAPED_DELIMITER);
		if (SpanReformat.beginsInMultilineLiteral(lines, openIdx, closeIdx + 1))
			return new CannotReformat(Reason.MULTILINE_LITERAL);

		final var baseTabs = SpanReformat.leadingTabs(lines.get(openIdx));
		final var firstLineIndent = SpanReformat.firstLineIndent(lines, openIdx);
		final var suffix = lines.get(closeIdx).substring(rparenCol);

		// unwrapping the braces around anything but a single expression statement would emit uncompilable source
		final var expression = AstQuery.singleExpressionStatementBody(braceBody);
		if (expression != null) {
			// the statement's `;` is cut by position, since a block comment after it hides it from a text test
			final var semi = expression.getNextSibling();
			final var semiIdx = semi.getLineNo() - 1;
			final var semiCol = SpanReformat.charColumn(lines, semi);
			if (!SpanReformat.pointsAt(lines, semiIdx, semiCol, ';'))
				return new CannotReformat(Reason.STALE);
			final var head = SpanReformat.collapse(SpanReformat.slice(lines, openIdx, 0, lcurlyIdx, lcurlyCol));
			final var bodyFragments = SpanReformat.slice(lines, lcurlyIdx, lcurlyCol + 1, semiIdx, semiCol);
			bodyFragments.addAll(SpanReformat.slice(lines, semiIdx, semiCol + 1, rcurlyIdx, rcurlyCol));
			final var body = SpanReformat.collapse(bodyFragments);
			final var afterBrace = SpanReformat.collapse(SpanReformat.slice(lines, rcurlyIdx, rcurlyCol + 1, closeIdx, rparenCol));
			final var oneLine = firstLineIndent + head + " " + body + afterBrace + suffix;
			if (SpanReformat.tabExpandedWidth(oneLine, tabWidth) <= maxLineWidth)
				return new Reformatted(openIdx, closeIdx, List.of(oneLine));
		}

		final var broken = new ArrayList<String>();
		broken.add(firstLineIndent + SpanReformat.collapse(SpanReformat.slice(lines, openIdx, 0, lcurlyIdx, lcurlyCol + 1)));
		// code sharing a line with the `{` or the `}` moves onto its own body line
		if (lcurlyIdx == rcurlyIdx)
			addCode(broken, lines.get(lcurlyIdx).substring(lcurlyCol + 1, rcurlyCol));
		else {
			addCode(broken, lines.get(lcurlyIdx).substring(lcurlyCol + 1));
			for (var i = lcurlyIdx + 1; i < rcurlyIdx; ++i)
				broken.add(lines.get(i));
			addCode(broken, lines.get(rcurlyIdx).substring(0, rcurlyCol));
		}
		broken.add(SpanReformat.collapse(SpanReformat.slice(lines, rcurlyIdx, rcurlyCol, closeIdx, rparenCol + 1)) + suffix.substring(1));
		return new Reformatted(openIdx, closeIdx, JavaSpanReindenter.reindent(broken, baseTabs, SpanReformat.lexerStateAt(lines, openIdx)));
	}

	private JavaPostDelayedReformatter() {
	}
}