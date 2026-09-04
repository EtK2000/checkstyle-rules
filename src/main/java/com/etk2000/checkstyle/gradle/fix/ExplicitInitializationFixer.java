package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.FieldConsolidationCheck;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.utils.ScopeUtil;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

class ExplicitInitializationFixer implements CheckstyleFixer {
	private static final String CODE_BETWEEN_TOKENS = "code between the declarator's tokens: ";

	/** The position just past the last code character before {@code pos}, comments skipped. */
	@CheckReturnValue
	@Nonnull
	private static TextPos codeEndBefore(@Nonnull List<String> masked, @Nonnull TextPos pos) {
		var line = pos.line();
		var before = masked.get(line).substring(0, pos.index());
		while (before.isBlank())
			before = masked.get(--line);
		return new TextPos(line, before.stripTrailing().length());
	}

	/** The Java identifier starting at char {@code start} of {@code line}, empty when none does. */
	@CheckReturnValue
	@Nonnull
	private static String identifierAt(@Nonnull String line, int start) {
		var end = start;
		while (end < line.length() && Character.isJavaIdentifierPart(line.codePointAt(end)))
			end += Character.charCount(line.codePointAt(end));
		return line.substring(start, end);
	}

	@CheckReturnValue
	private static boolean isDeclaratorName(@Nonnull DetailAST node) {
		return node.getType() == TokenTypes.IDENT && node.getParent().getType() == TokenTypes.VARIABLE_DEF;
	}

	/**
	 * Whether {@code ExplicitInitializationCheck} reports {@code declarator}, whose initializer
	 * expression starts with {@code value}, mirroring the check's private rules.
	 */
	@CheckReturnValue
	private static boolean isReportedDefault(@Nonnull DetailAST declarator, @Nonnull DetailAST value) {
		if (ScopeUtil.isLocalVariableDef(declarator) || ScopeUtil.isInInterfaceOrAnnotationBlock(declarator)
				|| declarator.findFirstToken(TokenTypes.MODIFIERS).findFirstToken(TokenTypes.FINAL) != null)
			return false;
		if (value.getType() == TokenTypes.LITERAL_NULL)
			return true;
		return switch (declarator.findFirstToken(TokenTypes.TYPE).getFirstChild().getType()) {
			case TokenTypes.LITERAL_BOOLEAN -> value.getType() == TokenTypes.LITERAL_FALSE;
			case TokenTypes.LITERAL_BYTE, TokenTypes.LITERAL_DOUBLE, TokenTypes.LITERAL_FLOAT, TokenTypes.LITERAL_INT,
			     TokenTypes.LITERAL_LONG, TokenTypes.LITERAL_SHORT -> isZero(value);
			case TokenTypes.LITERAL_CHAR -> isZero(value) || "'\\0'".equals(value.getText());
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isZero(@Nonnull DetailAST value) {
		return switch (value.getType()) {
			case TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG ->
					Double.compare(CheckUtil.parseDouble(value.getText(), value.getType()), 0.0) == 0;
			default -> false;
		};
	}

	/**
	 * True when {@code message} quotes {@code name}, as the check's message quotes the variable
	 * ({@code Variable 'name' explicitly initialized to ...}). The only other quoted text is the
	 * initializer, a literal no identifier can spell.
	 */
	@CheckReturnValue
	private static boolean namesVariable(@Nonnull String message, @Nonnull String name) {
		return !name.isEmpty() && message.contains("'" + name + "'");
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var line = lines.get(lineIndex);
		if (charColumn < 0 || charColumn >= line.length())
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);

		// a sibling fix may have rebuilt the line under the event (a merge putting another
		// declarator first), so the name at the column must be the one the violation reports
		final var reported = FixContext.getViolationMessage();
		if (reported != null && !namesVariable(reported, identifierAt(line, charColumn)))
			return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_STALE);

		final var root = FixerAst.parseOrNull(lines);
		if (root == null)
			return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_UNPARSEABLE);
		final var column = LineText.columnOfCharIndex(line, charColumn);
		final var name = AstQuery.findNodeAt(root, lineIndex, column, ExplicitInitializationFixer::isDeclaratorName);
		final var assign = name == null ? null : name.getParent().findFirstToken(TokenTypes.ASSIGN);
		if (assign == null)
			return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_STALE);
		final var declarator = name.getParent();
		final var value = assign.getFirstChild().getFirstChild();
		if (!isReportedDefault(declarator, value))
			return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP);
		if (EarlierFieldWrites.mayBeWrittenEarlier(lines, root, declarator))
			return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE);

		final var eq = requireNonNull(AstSpan.tokenStart(lines, assign));
		final var valueStart = requireNonNull(AstSpan.tokenStart(lines, value));
		final var valueEnd = requireNonNull(AstSpan.tokenEnd(lines, value));
		final var terminator = requireNonNull(AstSpan.tokenStart(lines, requireNonNull(FieldConsolidationCheck.declaratorBound(declarator))));
		final var head = codeEndBefore(FixerAst.maskAll(lines), eq);

		final var blockComments = new ArrayList<String>();
		final var lineComments = new ArrayList<String>();
		final var gaps = List.of(
				AstSpan.sliceVerbatim(lines, head, eq),
				AstSpan.sliceVerbatim(lines, requireNonNull(AstSpan.tokenEnd(lines, assign)), valueStart),
				AstSpan.sliceVerbatim(lines, valueEnd, terminator)
		);
		for (var gap : gaps) {
			for (var i = 0; i < gap.length(); ) {
				if (Character.isWhitespace(gap.charAt(i)))
					++i;
				else if (gap.startsWith("//", i)) {
					// the token after a line comment sits on a later line, so the gap holds its line break
					final var end = gap.indexOf('\n', i);
					lineComments.add(gap.substring(i, end).stripTrailing());
					i = end;
				}
				else {
					final var close = gap.indexOf("*/", i + 2);
					if (!gap.startsWith("/*", i) || close < 0)
						throw new IllegalStateException(CODE_BETWEEN_TOKENS + gap.substring(i));
					blockComments.add(gap.substring(i, close + 2));
					i = close + 2;
				}
			}
		}

		final var terminatorLine = lines.get(terminator.line());
		var tail = terminatorLine.substring(terminator.index());
		// a line comment cannot stay ahead of the terminator, so it moves to the end of the
		// terminator's line, ahead of any line comment already there
		if (!lineComments.isEmpty()) {
			final var entryState = FixerAst.entryState(lines, terminator.line());
			if (JavaLineScanner.stateAfter(terminatorLine, entryState).inMultilineLiteral())
				return new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_LINE_COMMENT_NO_HOME);
			final var moved = String.join(" ", lineComments);
			final var existing = JavaLineScanner.firstLineComment(terminatorLine, entryState);
			tail = existing < 0
					? tail.stripTrailing() + " " + moved
					: tail.substring(0, existing - terminator.index()).stripTrailing() + " " + moved + " " + terminatorLine.substring(existing);
		}
		final var kept = blockComments.isEmpty() ? "" : " " + String.join(" ", blockComments);
		final var rebuilt = lines.get(head.line()).substring(0, head.index()) + kept + tail;
		return new FixResult(head.line(), terminator.line(), List.of(rebuilt.split("\n", -1)));
	}
}