package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.ast.AstQuery;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

class AvoidNoArgumentSuperCallFixer implements CheckstyleFixer {
	/**
	 * Whether {@code node} is the redundant form the check reports: a {@code super(...)} constructor
	 * call with no arguments and no qualifier.
	 *
	 * <p>A qualified call ({@code outer.super();}) carries its qualifier as the first child where an
	 * unqualified one carries the {@code (}. It is how an inner class's superclass constructor is
	 * reached rather than a redundancy, so the check never reports it, and deleting it would remove
	 * a required call.
	 */
	@CheckReturnValue
	private static boolean isBareSuperCall(@Nonnull DetailAST node) {
		if (node.getType() != TokenTypes.SUPER_CTOR_CALL || node.getFirstChild().getType() != TokenTypes.LPAREN)
			return false;
		final var arguments = node.findFirstToken(TokenTypes.ELIST);
		return arguments != null && arguments.getChildCount() == 0;
	}

	/**
	 * Whether nothing but whitespace stands between {@code left} and {@code right}. Only a comment
	 * can, since every other token of the call is one of the two, and deleting the call would take
	 * the comment with it.
	 */
	@CheckReturnValue
	private static boolean onlyWhitespaceBetween(
			@Nonnull List<String> lines, @Nonnull DetailAST left, @Nonnull DetailAST right
	) {
		return AstSpan.sliceVerbatim(
				lines,
				requireNonNull(AstSpan.tokenEnd(lines, left)),
				requireNonNull(AstSpan.tokenStart(lines, right))
		).isBlank();
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST superCallAt(@Nonnull DetailAST root, int line, int column) {
		return AstQuery.findNodeAt(root, line, column, AvoidNoArgumentSuperCallFixer::isBareSuperCall);
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var call = FixerAst.locate(lines, lineIndex, column, AvoidNoArgumentSuperCallFixer::superCallAt);
		if (call == null) {
			return new SkipResult(FixerAst.parseOrNull(lines) == null
					? SkipMessages.AVOID_SUPER_SKIP_UNPARSEABLE
					: SkipMessages.AVOID_SUPER_SKIP_CONSTRUCT_CHANGED
			);
		}

		// the terminating `;` is a child of the call, so the span covers the whole statement and a
		// fix never leaves a stray semicolon behind
		final var openParen = requireNonNull(call.findFirstToken(TokenTypes.LPAREN));
		final var closeParen = requireNonNull(call.findFirstToken(TokenTypes.RPAREN));
		final var terminator = requireNonNull(call.findFirstToken(TokenTypes.SEMI));
		if (!onlyWhitespaceBetween(lines, call, openParen)
				|| !onlyWhitespaceBetween(lines, openParen, closeParen)
				|| !onlyWhitespaceBetween(lines, closeParen, terminator))
			return new SkipResult(SkipMessages.AVOID_SUPER_SKIP_COMMENT);

		final var start = requireNonNull(AstSpan.tokenStart(lines, call));
		final var end = requireNonNull(AstSpan.tokenEnd(lines, terminator));
		final var before = lines.get(start.line()).substring(0, start.index());
		final var after = lines.get(end.line()).substring(end.index());
		if ((before + after).isBlank())
			return new FixResult(start.line(), end.line(), List.of());

		final var rejoined = (before.strip() + " " + after.strip()).strip();
		return new FixResult(start.line(), end.line(), List.of(LineText.extractIndent(before) + rejoined));
	}
}