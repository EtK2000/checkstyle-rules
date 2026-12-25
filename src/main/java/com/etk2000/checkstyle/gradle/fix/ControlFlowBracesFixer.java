package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.ControlFlowBracesCheck;
import com.etk2000.checkstyle.ControlFlowBracesCheck.ControlBody;
import com.etk2000.checkstyle.ControlFlowBracesCheck.DoWhileShape;
import com.etk2000.checkstyle.ControlFlowBracesCheck.OneLinerBody;
import com.etk2000.checkstyle.EscapedDelimiters;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.SourceComments;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstIndent;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.format.JavaSpanReindenter;
import com.etk2000.checkstyle.format.SpanReformat;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.jetbrains.annotations.VisibleForTesting;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Fixer for {@code ControlFlowBracesCheck}. Non-do-while statements get their
 * one-liner body moved to its own line, unnecessary braces removed, or missing
 * braces added. Do-while violations are reshaped to their formatting tier.
 */
public final class ControlFlowBracesFixer implements CheckstyleFixer {
	/**
	 * Text the reshaped do-while has to carry over from lines its replacement
	 * range covers but the two/three-line tier form would otherwise drop.
	 *
	 * @param doLineTrailer  what followed the {@code do} (or its {@code &#123;}),
	 *                       appended to the emitted {@code do} line
	 * @param beforeWhile    whole lines sitting between the body and the
	 *                       {@code while}, re-emitted ahead of it
	 */
	private record CarriedText(@Nonnull String doLineTrailer, @Nonnull List<String> beforeWhile) {
		static final CarriedText NONE = new CarriedText("", List.of());
	}

	/**
	 * The indents a statement whose body moves or gets braces is re-emitted with.
	 *
	 * @param own    that of the statement itself and of its {@code &#125;}
	 * @param after  that of the code sharing the body's last line, which goes below the body
	 */
	private record StatementIndents(@Nonnull String own, @Nonnull String after) {
		/**
		 * The indents of {@code keyword}'s statement, {@code own} being {@code ownTabs} levels deep. The
		 * code after the body belongs as many levels further out as the tree puts it.
		 */
		@CheckReturnValue
		@Nonnull
		static StatementIndents of(@Nonnull String own, int ownTabs, @Nonnull DetailAST keyword) {
			final var nextTabs = AstIndent.tabsFor(ControlFlowBracesCheck.nextAfterBody(keyword));
			return new StatementIndents(own, outdent(own, ownTabs - nextTabs));
		}
	}

	/**
	 * A do-while's terminator as the reshaped statement re-emits it.
	 *
	 * @param line    line the closing {@code while} sits on
	 * @param index   index of the keyword on that line
	 * @param before  what shares that line ahead of the clause and cannot ride
	 *                with it, i.e. the body's own tail when the {@code while} is
	 *                cuddled onto it. Empty when only whitespace or a comment
	 *                precedes the keyword, which the clause keeps instead
	 * @param clause  the text re-emitted as the statement's terminator
	 */
	@VisibleForTesting
	record Terminator(int line, int index, @Nonnull String before, @Nonnull String clause) {}

	/**
	 * Whether unwrapping {@code elseKeyword}'s block, whose sole statement is {@code soleIf}, leaves an
	 * {@code else} that {@link #mergeElseIf} then refuses, or whose comments it puts behind the
	 * {@code if}, where one would mark an empty statement on that line as deliberate.
	 * {@code headerLine} holds the {@code else}, {@code braceLine} its {@code &#123;}.
	 */
	@CheckReturnValue
	private static boolean blocksElseIfMerge(
			@Nonnull List<String> lines,
			@Nonnull DetailAST elseKeyword,
			@Nonnull DetailAST soleIf,
			int headerLine,
			int braceLine
	) {
		final var elseText = lines.get(headerLine);
		final var elseIdx = LineText.charIndexOfColumn(elseText, elseKeyword.getColumnNo());
		if (elseText.substring(0, elseIdx).isBlank())
			return braceLine > headerLine && opensInsideLiteral(lines, headerLine + 1);

		final var ifLine = soleIf.getLineNo() - 1;
		final var beforeIf = new TextSpan(
				new TextPos(headerLine, elseIdx + "else".length()),
				new TextPos(ifLine, LineText.charIndexOfColumn(lines.get(ifLine), soleIf.getColumnNo()))
		);
		if (SpanComments.inside(lines, beforeIf, List.of()).isEmpty())
			return false;
		if (AstQuery.containsType(soleIf, TokenTypes.EMPTY_STAT)
				|| FixerAst.holdsEmptyStatement(lines, elseKeyword, headerLine, 0, elseIdx)
				|| SpanComments.holdsDirective(lines, new TextSpan(beforeIf.start(), new TextPos(ifLine, 0))))
			return true;
		for (var line = headerLine + 1; line <= ifLine; ++line) {
			if (opensInsideLiteral(lines, line))
				return true;
		}
		return false;
	}

	/**
	 * Where a body stops on its last line, {@code endColumn} being the check's column for it. The line's
	 * own length means nothing follows the body there.
	 */
	@CheckReturnValue
	private static int bodyEndIndex(@Nonnull String lastLine, int endColumn) {
		final var end = LineText.charIndexOfColumn(lastLine, endColumn);
		return end < 0 ? lastLine.length() : end;
	}

	/**
	 * Whether every bracket opened in {@code masked} between {@code openLine} and
	 * {@code closeLine} also closes there. The do-while's brace removal locates the
	 * block's {@code &#125;} by taking the next line that starts with one, which is
	 * only the block's own when the body in between is self-contained: an
	 * anonymous class or array initializer split across lines puts its own
	 * {@code &#125;} first, and dropping that line would destroy it. The check's
	 * one-statement-one-line invariant rules this out for the buffer it saw, but a
	 * sibling fixer may have reshaped the body since.
	 */
	@CheckReturnValue
	private static boolean bodyIsBalanced(@Nonnull List<String> masked, int openLine, int closeLine) {
		var depth = 0;
		for (var i = openLine + 1; i < closeLine; ++i) {
			for (var j = 0; j < masked.get(i).length(); ++j) {
				switch (masked.get(i).charAt(j)) {
					case '(', '[', '{' -> ++depth;
					case ')', ']', '}' -> --depth;
					default -> { }
				}
				if (depth < 0)
					return false;
			}
		}
		return depth == 0;
	}

	/**
	 * Adds {@code &#123;} to the header's last line, ahead of a {@code //} comment there or of a block
	 * comment that runs on below, and closes the block after the body lines {@code bodyStart..bodyEnd}.
	 * {@code endIndex} is where the body stops on its last line: the comments past it stay inside the
	 * braces, those closing on a later line and the {@linkplain #lastCommentBelow comment lines below the
	 * body} included, and code after them is re-emitted below the closing brace.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt braceBody(
			@Nonnull List<String> lines,
			int headerLine,
			@Nonnull StatementIndents indents,
			int bodyStart,
			int bodyEnd,
			int endIndex
	) {
		final var after = codeAfter(lines, bodyEnd, endIndex);
		if (FixerAst.entryState(lines, after.line() + 1).inTextBlock())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		final var lastLine = lines.get(after.line());
		final var codeStart = after.index();

		final var headerText = lines.get(headerLine);
		// the body starts below, so only a comment can still be open after the header's code
		final var commentIdx = opensInsideLiteral(lines, headerLine + 1)
				? FixerAst.maskAll(lines).get(headerLine).stripTrailing().length()
				: findTrailingComment(headerText, FixerAst.entryState(lines, headerLine));
		final var result = new ArrayList<String>();
		if (commentIdx >= 0) {
			result.add(
					headerText.substring(0, commentIdx).stripTrailing() + " { "
							+ headerText.substring(commentIdx).stripLeading()
			);
		}
		else
			result.add(headerText + " {");
		result.addAll(lines.subList(bodyStart, after.line()));
		if (codeStart < 0) {
			final var blockEnd = lastCommentBelow(lines, after.line(), indents.own());
			result.addAll(lines.subList(after.line(), blockEnd + 1));
			result.add(indents.own() + "}");
			return new FixResult(headerLine, blockEnd, result);
		}
		result.add(lastLine.substring(0, codeStart).stripTrailing());
		result.add(indents.own() + "}");
		result.add(indents.after() + lastLine.substring(codeStart).stripTrailing());
		return new FixResult(headerLine, after.line(), result);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt buildTierResult(
			int tier,
			@Nonnull String bodyText,
			@Nonnull String whileClause,
			int startLine,
			int endLine,
			@Nonnull String indent,
			@Nonnull CarriedText carried
	) {
		if (bodyText.isBlank() || isCommentOnly(bodyText))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_COMMENT_ONLY);

		// a text block spans lines the reshaped body cannot carry
		if (JavaLineScanner.stateAfter(bodyText, JavaLineScanner.LexerState.NONE).inTextBlock())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_TEXT_BLOCK);

		final var trailer = carried.doLineTrailer();
		final var result = new ArrayList<String>();
		switch (tier) {
			case 2 -> {
				// tier 2 puts the body on the do line, so a trailer would land behind
				// the body's own line comment and be swallowed by it
				if (!trailer.isEmpty() && findTrailingComment(bodyText) >= 0)
					return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
				result.add(indent + "do " + bodyText + (trailer.isEmpty() ? "" : " " + trailer));
			}
			default -> {
				result.add(indent + "do" + (trailer.isEmpty() ? "" : " " + trailer));
				result.add(indent + "\t" + bodyText);
			}
		}
		result.addAll(carried.beforeWhile());
		result.add(indent + whileClause);
		return new FixResult(startLine, endLine, result);
	}

	/**
	 * Where the code after a body ending at {@code bodyEnd} of line {@code bodyLine} starts, past the
	 * comments that annotate the body, on the line the last of them closes on. The index is -1 when
	 * nothing but comments and a stray {@code ;} follows the body up to the end of that line.
	 */
	@CheckReturnValue
	@Nonnull
	private static TextPos codeAfter(@Nonnull List<String> lines, int bodyLine, int bodyEnd) {
		var line = bodyLine;
		var text = lines.get(line);
		var index = bodyEnd;
		var inComment = index == text.length() && opensInsideLiteral(lines, line + 1);
		while (true) {
			if (inComment) {
				final var close = text.indexOf("*/", index);
				inComment = close < 0;
				if (inComment)
					text = lines.get(++line);
				index = inComment ? 0 : close + 2;
				continue;
			}
			while (index < text.length() && Character.isWhitespace(text.charAt(index)))
				++index;
			if (index == text.length() || text.startsWith("//", index))
				return new TextPos(line, -1);
			if (text.startsWith("/*", index)) {
				inComment = true;
				index += 2;
			}
			else if (text.charAt(index) == ';' && isCommentOnly(text.substring(index)))
				++index;
			else
				return new TextPos(line, index);
		}
	}

	/**
	 * The comments ahead of the brace at {@code braceIdx} of line {@code braceLine}, as a line at
	 * {@code indent}, or as written when a comment opened on a line above closes there.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> commentAhead(
			@Nonnull List<String> lines, int braceLine, int braceIdx, @Nonnull String indent
	) {
		final var comment = lines.get(braceLine).substring(0, braceIdx).stripTrailing();
		if (comment.isEmpty())
			return List.of();
		return List.of(opensInsideLiteral(lines, braceLine) ? comment : indent + comment.stripLeading());
	}

	@CheckReturnValue
	private static boolean endsInComment(@Nonnull String line, @Nonnull String masked) {
		return line.stripTrailing().length() > masked.stripTrailing().length();
	}

	@CheckReturnValue
	private static int findTrailingComment(@Nonnull String line) {
		return JavaLineScanner.firstLineComment(line, JavaLineScanner.LexerState.NONE);
	}

	/**
	 * As {@link #findTrailingComment(String)}, for a whole line whose entry state
	 * may carry a block comment or text block from above. A cold scan would read
	 * that carried content as code and miss the comment the line really opens.
	 */
	@CheckReturnValue
	private static int findTrailingComment(@Nonnull String line, @Nonnull LexerState state) {
		return JavaLineScanner.firstLineComment(line, state);
	}

	/**
	 * First line after the header that carries anything, a blank line inside a comment included.
	 * Scanned rather than taken from the AST so a comment sitting between the header and the
	 * statement is wrapped with the body instead of stranded.
	 */
	@CheckReturnValue
	private static int firstBodyLine(@Nonnull List<String> lines, int headerLine) {
		var bodyStart = headerLine + 1;
		while (bodyStart < lines.size() && lines.get(bodyStart).isBlank() && !opensInsideLiteral(lines, bodyStart))
			++bodyStart;
		return bodyStart < lines.size() ? bodyStart : -1;
	}

	/**
	 * The fix for the violation at {@code (lineIndex, charColumn)}, where {@code keyword} is, or null
	 * when no control keyword starts there.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixAt(
			@Nonnull List<String> lines, int lineIndex, int charColumn, @Nullable DetailAST keyword
	) {
		final var line = lines.get(lineIndex);
		final var stripped = line.stripLeading();
		final var indent = LineText.extractIndent(line);
		// a line whose carried comment content opens with `do ` holds no do-while there: the keyword
		// text is literal content
		final var opensWithDo = !FixerAst.entryState(lines, lineIndex).inMultilineLiteral()
				&& LineText.startsWithWord(stripped, "do");

		if (keyword == null || keyword.getType() != TokenTypes.LITERAL_DO) {
			// an `if` or `else` written after `do` on its line is reported at its own keyword, where no
			// do-while starts
			if (opensWithDo)
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE);

			requireNonNull(keyword);
			if (keyword.getType() == TokenTypes.LITERAL_ELSE && ControlFlowBracesCheck.isElseIfSplit(keyword))
				return fixElseIfSplit(lines, keyword);

			final var indentedAt = indentedStatement(keyword);
			final var indentedLine = indentedAt.getLineNo() - 1;
			final var tabs = lineTabs(indentedAt);
			// the whitespace opening a line a comment or text block closes on is that literal's own
			final var own = opensInsideLiteral(lines, indentedLine)
					? "\t".repeat(tabs)
					: LineText.extractIndent(lines.get(indentedLine));
			final var indents = StatementIndents.of(own, tabs, keyword);
			final var oneLiner = ControlFlowBracesCheck.oneLinerBodyOf(keyword);
			if (oneLiner == null) {
				return fixNonDoWhileFromAst(
						lines, indents, keyword, requireNonNull(ControlFlowBracesCheck.bodyOf(keyword))
				);
			}
			final var statement = statementAfterCode(lines, lineIndex, keyword);
			return statement == null
					? fixNonDoWhileOneLiner(lines, indents, oneLiner)
					: fixOneLinerAfterCode(lines, keyword, statement, oneLiner);
		}

		// every reshape rebuilds the `do` line from its indent, so a do-while ahead of the keyword would
		// be lost. Reshaping that one first puts this one on a line of its own
		if (charColumn != indent.length() && opensWithDo)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_NESTED_DO);
		final var shape = ControlFlowBracesCheck.shapeOf(keyword);
		if (shape == null)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE);
		return charColumn == indent.length()
				? fixDoWhile(lines, lineIndex, indent, shape)
				: fixDoAfterCode(lines, lineIndex, charColumn, keyword, shape);
	}

	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static FixAttempt fixBracedBody(
			@Nonnull List<String> lines,
			int lineIndex,
			int braceLine,
			@Nonnull String indent,
			@Nonnull DoWhileShape shape,
			@Nonnull String doLineTrailer
	) {
		// searched on a masked buffer so a `}` inside a string, comment, or text block
		// is not mistaken for the block's own brace
		final var masked = FixerAst.maskAll(lines);
		var closeBraceLine = -1;
		for (var i = braceLine + 1; i < lines.size(); ++i) {
			if (masked.get(i).stripLeading().startsWith("}")) {
				closeBraceLine = i;
				break;
			}
		}
		// the block's `}` shares a line with the body's tail (`- 1; } while (x > 0); } }`), and no
		// later line opens with one either
		if (closeBraceLine < 0)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);

		// whatever follows the `{` goes with the line when it is rebuilt: a comment
		// travels to the new `do` line, but a statement there has nowhere to land
		final var openLine = lines.get(braceLine);
		final var afterBrace = openLine.substring(openLine.indexOf('{') + 1).strip();
		// the block comment or text block runs on into the body below, so the text
		// there is its content and carrying the opener up would swallow the rest of
		// the file
		if (opensUnterminatedLiteral(afterBrace))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);
		if (!afterBrace.isEmpty() && !isCommentOnly(afterBrace))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);

		// the `do` line's own comment and the brace line's cannot both ride the single
		// reshaped `do` line: a `//` trailer would swallow whatever follows it
		if (!doLineTrailer.isEmpty() && !afterBrace.isEmpty())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		final var trailer = doLineTrailer.isEmpty() ? afterBrace : doLineTrailer;

		final var bodyLines = new ArrayList<String>();
		for (var i = braceLine + 1; i < closeBraceLine; ++i)
			bodyLines.add(lines.get(i));

		// empty body has no statement to keep; emitting `do\n\twhile(...)` would be invalid Java
		if (bodyLines.isEmpty())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_EMPTY_BODY);

		// The check flags unnecessary braces only on a single-line braced body; a multi-line braced
		// body is check-clean. Removing its braces would leave a multi-line braceless body the check
		// would then flag as missing braces, so refuse rather than corrupt it.
		if (bodyLines.size() > 1)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_MULTILINE_BRACED);

		final var bodyStripped = bodyLines.getFirst().stripLeading();
		if (isVariableDeclaration(bodyStripped))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_DECLARATION_BODY);

		// the end of a comment opened on the body's line has nowhere to go
		if (opensInsideLiteral(lines, closeBraceLine))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		final var closeBraceIdx = masked.get(closeBraceLine).indexOf('}');
		final var closeLineStripped = lines.get(closeBraceLine).substring(closeBraceIdx);
		if (!bodyIsBalanced(masked, braceLine, closeBraceLine))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);
		// searched on a masked copy so a `while` inside a comment or literal on the
		// close-brace line is not mistaken for the condition; the mask preserves
		// columns, so the index addresses `closeLineStripped` itself. The `}` is at index 0,
		// so a hit is never 0 and the substring ranges below are always valid
		final var whileIdx = LineText.indexOfWord(maskLiteralsAndComments(closeLineStripped), "while");
		// the close-brace line is dropped whole, so whatever shares it with the `}`
		// has to be re-emitted; only a comment can be, code there would have no home
		final var afterClose = (whileIdx < 0
				? closeLineStripped.substring(1)
				: closeLineStripped.substring(1, whileIdx)).strip();
		// the block comment or text block runs on past the close-brace line, so
		// re-emitting just its opener ahead of the `while` would strand the text it
		// covers
		if (opensUnterminatedLiteral(afterClose))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);
		if (!afterClose.isEmpty() && !isCommentOnly(afterClose))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);

		final var carriedLines = new ArrayList<String>();
		// a comment between the keyword and its own-line `{` sits inside the replaced
		// range, so it has to travel too
		carriedLines.addAll(keptLines(lines, lineIndex, braceLine));
		final var beforeClose = lines.get(closeBraceLine).substring(0, closeBraceIdx).strip();
		final var staysWithWhile = whileIdx >= 0 && SourceComments.isAnyDirective(beforeClose);
		if (!staysWithWhile) {
			carriedLines.addAll(commentAhead(lines, closeBraceLine, closeBraceIdx, indent + '\t'));
			if (!afterClose.isEmpty())
				carriedLines.add(indent + afterClose);
		}

		if (whileIdx < 0) {
			final var nextWhile = shape.whileLine();
			// the parse puts the `while` below the block's `}`; a rewrite ending above it would
			// cover too few lines and drop the rest of the statement, so a breach is a bug
			if (nextWhile <= closeBraceLine) {
				throw new IllegalStateException(
						"do-while `while` at line " + nextWhile + " is not below its `}` at line " + closeBraceLine
				);
			}
			carriedLines.addAll(keptLines(lines, closeBraceLine, nextWhile));
			return buildTierResult(
					shape.tier(),
					bodyStripped,
					lines.get(nextWhile).stripLeading(),
					lineIndex,
					nextWhile,
					indent,
					new CarriedText(trailer, carriedLines)
			);
		}
		final var whileClause = closeLineStripped.substring(whileIdx);
		final var closeComments = afterClose.isEmpty() ? beforeClose : beforeClose + ' ' + afterClose;
		return buildTierResult(
				shape.tier(),
				bodyStripped,
				staysWithWhile ? closeComments + ' ' + whileClause : whileClause,
				lineIndex,
				closeBraceLine,
				indent,
				new CarriedText(trailer, carriedLines)
		);
	}

	/**
	 * Moves the code ahead of the do-while's {@code do}, or ahead of the labels on it, to a line of its
	 * own and reshapes the do-while from the next line. In a statement list the do-while takes the
	 * indent of the line the statement ahead of it starts on, or with none, of its own line, walking
	 * back past lines that open inside a block comment or text block. As the braceless body of another
	 * statement it goes one level deeper.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixDoAfterCode(
			@Nonnull List<String> lines,
			int lineIndex,
			int charColumn,
			@Nonnull DetailAST doKeyword,
			@Nonnull DoWhileShape shape
	) {
		final var line = lines.get(lineIndex);
		var statement = doKeyword;
		var statementStart = charColumn;
		while (statement.getParent().getType() == TokenTypes.LABELED_STAT
				&& statement.getParent().getFirstChild().getLineNo() == doKeyword.getLineNo()) {
			statement = statement.getParent();
			statementStart = LineText.charIndexOfColumn(line, statement.getFirstChild().getColumnNo());
		}

		final var inList = statement.getParent().getType() == TokenTypes.SLIST;
		final var previous = inList ? statement.getPreviousSibling() : null;
		// a statement's `;` is a sibling of the expression or declaration ahead of it
		var indentLine = previous == null
				? indentedStatement(doKeyword).getLineNo() - 1
				: AstQuery.firstLine(previous.getType() == TokenTypes.SEMI ? previous.getPreviousSibling() : previous)
						- 1;
		while (opensInsideLiteral(lines, indentLine))
			--indentLine;
		final var indent = LineText.extractIndent(lines.get(indentLine)) + (inList ? "" : "\t");

		// the code ahead stays on a line of its own in the reshaped buffer, so a block comment it closes
		// still closes before the `do`
		final var prefix = line.substring(0, statementStart).stripTrailing();
		final var doLine = indent + line.substring(charColumn);
		final var split = new ArrayList<>(lines);
		split.set(lineIndex, prefix);
		split.add(lineIndex + 1, doLine);
		final var whileColumn = shape.whileLine() == lineIndex
				? LineText.columnOfCharIndex(
						doLine, LineText.charIndexOfColumn(line, shape.whileColumn()) - charColumn + indent.length()
				)
				: shape.whileColumn();
		final var splitShape = new DoWhileShape(
				shape.tier(),
				shape.whileLine() + 1,
				whileColumn,
				shape.whileOnBodyLine(),
				shape.bodySpansLines()
		);
		final var attempt = fixDoWhile(split, lineIndex + 1, indent, splitShape);
		if (!(attempt instanceof FixResult reshaped))
			return attempt;

		final var label = line.substring(statementStart, charColumn);
		final var replacement = new ArrayList<String>();
		if (!prefix.isBlank())
			replacement.add(prefix);
		replacement.add(indent + label + reshaped.replacement().getFirst().substring(indent.length()));
		replacement.addAll(reshaped.replacement().subList(1, reshaped.replacement().size()));
		return new FixResult(lineIndex, reshaped.endLine() - 1, replacement, reshaped.importsToAdd());
	}

	/**
	 * The reshape of the do-while whose {@code do} opens line {@code lineIndex}.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixDoWhile(
			@Nonnull List<String> lines, int lineIndex, @Nonnull String indent, @Nonnull DoWhileShape shape
	) {
		final var stripped = lines.get(lineIndex).stripLeading();
		// every reshape re-emits the terminator's line at the keyword's indent, so a
		// line that begins inside a block comment or text block would have its
		// content moved away from the opener it belongs to
		if (opensInsideLiteral(lines, shape.whileLine()))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		// the separator after `do` is optional (`do{` is legal), so the shape is
		// decided by what follows the keyword rather than by a fixed prefix
		final var afterKeyword = stripped.substring(2).stripLeading();
		if (afterKeyword.startsWith("{"))
			return fixBracedBody(lines, lineIndex, lineIndex, indent, shape, "");

		// a text block gets the more specific reason: it cannot be carried onto the
		// reshaped line at all, not merely "it opened here"
		final var afterState = JavaLineScanner.stateAfter(afterKeyword, JavaLineScanner.LexerState.NONE);
		if (afterState.inTextBlock())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_TEXT_BLOCK);
		if (afterState.inBlockComment())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		if (afterKeyword.isEmpty() || isCommentOnly(afterKeyword))
			return fixOwnLine(lines, lineIndex, indent, shape, afterKeyword);

		return fixOnDoLine(lines, lineIndex, afterKeyword, indent, shape);
	}

	/**
	 * Merges every {@code else} of the chain starting at {@code elseKeyword} whose body is an
	 * {@code if} on a later line into {@code else if}, innermost first so the earlier lines keep their
	 * indices, then re-indents everything the outermost such {@code if} owns, its whole {@code else}
	 * chain included, to the structure the parser gave it rather than to how it was indented. The
	 * {@linkplain #lastCommentBelow comment lines below its last body} move out with that body.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixElseIfSplit(@Nonnull List<String> lines, @Nonnull DetailAST elseKeyword) {
		final var startLine = elseKeyword.getLineNo() - 1;
		final var endLine = AstQuery.lastLine(elseKeyword.getFirstChild()) - 1;
		if (SpanReformat.hasEscapedDelimiter(lines, startLine, endLine))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ESCAPED_DELIMITER);

		final var splits = new ArrayList<DetailAST>();
		for (var link = elseKeyword; link != null && link.getFirstChild().getType() == TokenTypes.LITERAL_IF;
		     link = link.getFirstChild().findFirstToken(TokenTypes.LITERAL_ELSE)) {
			if (ControlFlowBracesCheck.isElseIfSplit(link))
				splits.add(link);
		}

		// an inner link that cannot merge stays split and reports its own refusal from its own event;
		// only the reported one's refusal leaves nothing to fix
		final var work = new ArrayList<>(lines.subList(startLine, endLine + 1));
		var mergedLevels = 0;
		for (var i = splits.size() - 1; i >= 0; --i) {
			final var split = splits.get(i);
			final var refusal = mergeElseIf(lines, work, startLine, split);
			if (refusal == null) {
				mergedLevels += SpanReformat.leadingTabs(lines.get(split.getFirstChild().getLineNo() - 1))
						- SpanReformat.leadingTabs(lines.get(split.getLineNo() - 1));
			}
			else if (i == 0)
				return new SkipResult(refusal);
		}

		// the reindenter reads the span as statements, so a `}` cuddled ahead of the outermost `else`,
		// which closes a block opened before the span, is set aside and put back afterwards
		final var elseText = lines.get(startLine);
		final var cuddle = elseText.substring(0, LineText.charIndexOfColumn(elseText, elseKeyword.getColumnNo()));
		if (!cuddle.isBlank())
			work.set(0, work.getFirst().substring(cuddle.length()));
		final var elseTabs = SpanReformat.leadingTabs(elseText);
		final var reindented = new ArrayList<>(JavaSpanReindenter.reindent(work, elseTabs));
		keepCommentsUnderBodies(work, reindented);
		if (!cuddle.isBlank())
			reindented.set(0, cuddle + reindented.getFirst().stripLeading());

		final var elseIndent = LineText.extractIndent(elseText);
		// a literal the last body line leaves open runs through the lines below, which are its text
		final var lastComment =
				opensInsideLiteral(lines, endLine + 1) ? endLine : lastCommentBelow(lines, endLine, elseIndent);
		final var levels = mergedLevels;
		final UnaryOperator<String> outToBody = indent -> {
			final var moved = outdent(indent, levels);
			return moved.length() < elseIndent.length() ? elseIndent : moved;
		};
		reindented.addAll(shiftedComments(lines.subList(endLine + 1, lastComment + 1), outToBody));
		return new FixResult(startLine, lastComment, reindented);
	}

	/**
	 * Wraps a multi-line braceless do-while body in braces. The {@code while} can
	 * be cuddled onto the body's last line, in which case that line splits: the
	 * body part stays where it is and the terminator moves down to the added
	 * closing brace.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixMissingBraces(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull String indent,
			@Nonnull String doLineTrailer,
			@Nonnull Terminator terminator
	) {
		final var result = new ArrayList<String>();
		result.add(indent + "do {" + (doLineTrailer.isEmpty() ? "" : " " + doLineTrailer));
		for (var i = lineIndex + 1; i < terminator.line(); ++i)
			result.add(lines.get(i));
		if (!terminator.before().isBlank())
			result.add(terminator.before());
		result.add(indent + "} " + terminator.clause());
		return new FixResult(lineIndex, terminator.line(), result);
	}

	/**
	 * Adds or removes the braces of a body that is no one-liner. Only the header's last line is
	 * rewritten, so the lines of a header above it stay as written.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileFromAst(
			@Nonnull List<String> lines,
			@Nonnull StatementIndents indents,
			@Nonnull DetailAST keyword,
			@Nonnull ControlBody body
	) {
		if (!body.block())
			return fixNonDoWhileMissingBracesFromAst(lines, indents, body);
		// the brace removal does not look at what surrounds the block, so the re-binding has to be
		// refused here
		return ControlFlowBracesCheck.unwrapRebindsElse(keyword)
				? new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ELSE_REBIND)
				: fixNonDoWhileUnnecessaryBraces(lines, keyword, body, indents);
	}

	/**
	 * Wraps a braceless multi-line body in braces, taking its extent from the
	 * check's AST. The parser decides which {@code else} belongs inside the body
	 * and which binds to an enclosing {@code if}, so no text rule has to.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileMissingBracesFromAst(
			@Nonnull List<String> lines,
			@Nonnull StatementIndents indents,
			@Nonnull ControlBody body
	) {
		final var bodyStart = firstBodyLine(lines, body.headerLine());
		final var bodyEnd = body.lastLine();
		// a one-line braceless body is never reported missing its braces, so an earlier fix in
		// this pass joined it onto one line
		if (bodyEnd <= bodyStart)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED);

		final var endIndex = bodyEndIndex(lines.get(bodyEnd), body.endColumn());
		return braceBody(lines, body.headerLine(), indents, bodyStart, bodyEnd, endIndex);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileOneLiner(
			@Nonnull List<String> lines,
			@Nonnull StatementIndents indents,
			@Nonnull OneLinerBody body
	) {
		final var headerLine = body.line();
		final var line = lines.get(headerLine);
		final var bodyStart = LineText.charIndexOfColumn(line, body.column());
		final var bodyLine = body.lastLine();
		final var multiLine = bodyLine > headerLine;

		final var after = codeAfter(lines, bodyLine, bodyEndIndex(lines.get(bodyLine), body.endColumn()));
		// only the multi-line shape emits a closing brace, so only it has to reach past a comment that
		// closes on a later line
		final var lastLine = multiLine ? after.line() : headerLine;
		if (multiLine && FixerAst.entryState(lines, lastLine + 1).inTextBlock())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		final var endText = lines.get(lastLine);
		final var codeStart = after.line() == lastLine ? after.index() : -1;
		final var bodyText = (multiLine || codeStart < 0
				? line.substring(bodyStart)
				: line.substring(bodyStart, codeStart)).stripTrailing();
		final var head = line.substring(0, bodyStart).stripTrailing();
		final var result = new ArrayList<String>();
		result.add(multiLine ? head + " {" : head);
		result.add(indents.own() + '\t' + bodyText);
		final var blockEnd =
				multiLine && codeStart < 0 ? lastCommentBelow(lines, lastLine, indents.own()) : lastLine;
		for (var i = headerLine + 1; i <= blockEnd; ++i) {
			// indenting a blank line would leave whitespace-only content behind
			final var continuation = i == lastLine && codeStart >= 0
					? endText.substring(0, codeStart).stripTrailing()
					: lines.get(i);
			result.add(continuation.isBlank() ? continuation : '\t' + continuation);
		}
		if (multiLine)
			result.add(indents.own() + '}');
		if (codeStart >= 0)
			result.add(indents.after() + endText.substring(codeStart).stripTrailing());

		return new FixResult(headerLine, blockEnd, result);
	}

	/**
	 * Removes the braces of {@code body}, whose {@code &#123;} is on the header's last line or on one of
	 * its own. A comment after a {@code &#123;} on the header's line stays there. One after an own-line
	 * {@code &#123;} joins the header, unless a comment already sits between the two or it is a tool
	 * directive, which would start covering the header. It then gets a line of its own above the body,
	 * as do a comment ahead of an own-line {@code &#123;} and one on an {@code else} whose body is a sole
	 * {@code if}, since {@link #mergeElseIf} would move it behind that {@code if}, and one that would
	 * join an empty statement on the header's line. A comment ahead of the {@code &#125;} gets a line of its
	 * own below the body, unless it acts on the code after that brace: a directive, or any comment when
	 * that code holds an empty statement. Under a cuddled {@code else} whose body is a sole {@code if},
	 * a tool directive on the {@code else} line {@linkplain #moveDirectiveIntoBlock keeps the braces}.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileUnnecessaryBraces(
			@Nonnull List<String> lines,
			@Nonnull DetailAST keyword,
			@Nonnull ControlBody body,
			@Nonnull StatementIndents indents
	) {
		final var indent = indents.own();
		final var braceLine = body.line();
		final var braceText = lines.get(braceLine);
		final var braceIdx = LineText.charIndexOfColumn(braceText, body.column());
		final var masked = FixerAst.maskAll(lines);
		if (!masked.get(braceLine).substring(braceIdx + 1).isBlank())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);

		final var bodyLine = JavaLineScanner.nextCodeLine(masked, braceLine + 1);
		if (isVariableDeclaration(masked.get(bodyLine).stripLeading()))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_DECLARATION_BODY);

		final var headerLine = body.headerLine();
		final var braceComment = braceText.substring(braceIdx + 1).strip();
		// the block's `}` ends the body's own line, which the check never reports
		final var closeBrace = JavaLineScanner.nextCodeLine(masked, bodyLine + 1);
		if (closeBrace < 0)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED);

		final var closeText = lines.get(closeBrace);
		final var closeMasked = masked.get(closeBrace);
		final var close = keyword.findFirstToken(TokenTypes.SLIST).findFirstToken(TokenTypes.RCURLY);
		// -1 when the block closes on another line than the first one with code below the body's
		final var closeIdx = close.getLineNo() - 1 == closeBrace
				? LineText.charIndexOfColumn(closeText, close.getColumnNo())
				: -1;
		if (!closeMasked.stripLeading().startsWith("}")) {
			if (closeIdx < 0)
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);
			// the body spans lines (`do --x;\n while (x > 0); }`), so without its braces the check would
			// report them missing: they stay, and the `}` moves to its own line with what follows it
			return new FixResult(
					closeBrace,
					closeBrace,
					List.of(closeText.substring(0, closeIdx).stripTrailing(), indent + closeText.substring(closeIdx))
			);
		}

		final var soleIf = keyword.getType() == TokenTypes.LITERAL_ELSE
				? keyword.getFirstChild().findFirstToken(TokenTypes.LITERAL_IF)
				: null;
		if (soleIf != null) {
			final var directiveMoved = braceLine == headerLine
					? moveDirectiveIntoBlock(lines, keyword, headerLine, braceIdx, indent)
					: null;
			if (directiveMoved != null)
				return directiveMoved;
			if (blocksElseIfMerge(lines, keyword, soleIf, headerLine, braceLine))
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		}
		// the `}` opening that line closes something in the body (`run(new Task() {\n});`)
		if (closeMasked.indexOf('}') != closeIdx)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);

		final var bodyIndent = indent + '\t';
		final var ownLine = braceLine != headerLine;
		final var aboveBody = new ArrayList<String>();
		if (ownLine) {
			aboveBody.addAll(keptLines(lines, headerLine, braceLine));
			aboveBody.addAll(commentAhead(lines, braceLine, braceIdx, bodyIndent));
		}
		var header = ownLine ? lines.get(headerLine) : braceText.substring(0, braceIdx).stripTrailing();
		if (!braceComment.isEmpty()) {
			final var joinsHeader = soleIf == null
					&& (!ownLine || aboveBody.isEmpty() && !endsInComment(header, masked.get(headerLine))
							&& !SourceComments.isAnyDirective(braceComment)
							&& !FixerAst.holdsEmptyStatement(lines, keyword, headerLine, 0, header.length()));
			if (joinsHeader)
				header = header.stripTrailing() + ' ' + braceComment;
			else
				aboveBody.add(bodyIndent + braceComment);
		}

		final var result = new ArrayList<String>();
		result.add(header);
		result.addAll(aboveBody);
		result.addAll(keptLines(lines, braceLine, bodyLine));
		result.add(lines.get(bodyLine));
		result.addAll(keptLines(lines, bodyLine, closeBrace));
		final var afterBrace = closeText.substring(closeIdx + 1).stripLeading();
		final var beforeClose = closeText.substring(0, closeIdx).strip();
		final var codeFollows = !closeMasked.substring(closeIdx + 1).isBlank();
		if (!beforeClose.isEmpty() && codeFollows
				&& (SourceComments.isAnyDirective(beforeClose)
						|| FixerAst.holdsEmptyStatement(lines, keyword, closeBrace, closeIdx, closeText.length())))
			result.add(commentAhead(lines, closeBrace, closeIdx, indents.after()).getFirst() + ' ' + afterBrace);
		else {
			result.addAll(commentAhead(lines, closeBrace, closeIdx, bodyIndent));
			if (!afterBrace.isEmpty())
				result.add((codeFollows ? indents.after() : indent) + afterBrace);
		}

		return new FixResult(headerLine, closeBrace, result);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOnDoLine(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull String afterDo,
			@Nonnull String indent,
			@Nonnull DoWhileShape shape
	) {
		final var terminator = terminatorAt(lines, shape);
		if (shape.bodySpansLines())
			return fixOnDoLineMissingBraces(lines, lineIndex, afterDo, indent, terminator);
		if (terminator.line() == lineIndex) {
			final var line = lines.get(lineIndex);
			return buildTierResult(
					shape.tier(),
					line.substring(line.length() - afterDo.length(), terminator.index()).stripTrailing(),
					terminator.clause(),
					lineIndex,
					lineIndex,
					indent,
					CarriedText.NONE
			);
		}

		return fixOnDoLineWhileNextLine(lines, afterDo, lineIndex, indent, shape);
	}

	/**
	 * Wraps a braceless body that opens on the {@code do} line and runs onto later lines in braces.
	 * The body moves below the {@code do}, and every line after it, a text block's included, moves
	 * one level deeper with it, which keeps a text block's incidental indentation and so its value.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOnDoLineMissingBraces(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull String afterDo,
			@Nonnull String indent,
			@Nonnull Terminator terminator
	) {
		final var result = new ArrayList<String>();
		result.add(indent + "do {");
		result.add(indent + '\t' + afterDo.stripTrailing());
		for (var i = lineIndex + 1; i < terminator.line(); ++i) {
			final var line = lines.get(i);
			result.add(line.isBlank() ? line : '\t' + line);
		}
		if (!terminator.before().isBlank())
			result.add('\t' + terminator.before());
		result.add(indent + "} " + terminator.clause());
		return new FixResult(lineIndex, terminator.line(), result);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOnDoLineWhileNextLine(
			@Nonnull List<String> lines,
			@Nonnull String afterDo,
			int lineIndex,
			@Nonnull String indent,
			@Nonnull DoWhileShape shape
	) {
		final var whileLine = shape.whileLine();
		return buildTierResult(
				shape.tier(),
				afterDo.stripTrailing(),
				lines.get(whileLine).stripLeading(),
				lineIndex,
				whileLine,
				indent,
				new CarriedText("", keptLines(lines, lineIndex, whileLine))
		);
	}

	/**
	 * Moves the code ahead of {@code statement}, the one-liner {@code keyword} starts, to a line of its
	 * own and the body below the statement, which takes the indent the tree gives it.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOneLinerAfterCode(
			@Nonnull List<String> lines,
			@Nonnull DetailAST keyword,
			@Nonnull DetailAST statement,
			@Nonnull OneLinerBody body
	) {
		final var lineIndex = keyword.getLineNo() - 1;
		final var tabs = AstIndent.tabsFor(statement);
		final var indent = "\t".repeat(tabs);
		final var attempt = fixNonDoWhileOneLiner(lines, StatementIndents.of(indent, tabs, keyword), body);
		if (!(attempt instanceof FixResult moved))
			return attempt;

		final var rewritten = new ArrayList<>(lines.subList(lineIndex, moved.startLine()));
		rewritten.addAll(moved.replacement());
		final var start = requireNonNull(AstSpan.tokenStart(lines, AstSpan.startToken(statement))).index();
		final var head = rewritten.getFirst();
		final var replacement = new ArrayList<String>();
		replacement.add(head.substring(0, start).stripTrailing());
		replacement.add(indent + head.substring(start));
		replacement.addAll(rewritten.subList(1, rewritten.size()));
		return new FixResult(lineIndex, moved.endLine(), replacement);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOwnLine(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull String indent,
			@Nonnull DoWhileShape shape,
			@Nonnull String doLineTrailer
	) {
		final var bodyStart = firstBodyLine(lines, lineIndex);
		// a comment between the `do` and its own-line `{` still leaves a braced body:
		// treating the comment as the body would brace the existing block a second time
		final var masked = FixerAst.maskAll(lines);
		final var braceLine = JavaLineScanner.nextCodeLine(masked, bodyStart);
		if (braceLine >= 0 && masked.get(braceLine).stripLeading().startsWith("{")) {
			// the `{` shares its line with a comment ahead of it, so every index below
			// (which assumes the brace is the line's first char) would misread it
			if (!JavaLineScanner.opensWith(lines.get(braceLine), masked.get(braceLine), '{'))
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
			return fixBracedBody(lines, lineIndex, braceLine, indent, shape, doLineTrailer);
		}

		final var terminator = terminatorAt(lines, shape);
		final var whileLine = shape.whileLine();
		// a terminator cuddled onto the body's last line leaves that line part of the
		// body, so the body runs one line further than the `while` line alone says
		final var lastBodyLine = shape.whileOnBodyLine() ? whileLine : whileLine - 1;
		// the body is the empty statement of a `do;`, which the check never reports
		if (lastBodyLine < bodyStart)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED);

		// a blank line before the `while` does not make the body multi-line
		var bodyEnd = lastBodyLine;
		while (bodyEnd > bodyStart && lines.get(bodyEnd).isBlank())
			--bodyEnd;
		if (bodyEnd > bodyStart)
			return fixMissingBraces(lines, lineIndex, indent, doLineTrailer, terminator);

		return buildTierResult(
				shape.tier(),
				lastBodyLine == whileLine ? terminator.before().stripLeading() : lines.get(bodyStart).stripLeading(),
				terminator.clause(),
				lineIndex,
				whileLine,
				indent,
				new CarriedText(doLineTrailer, keptLines(lines, bodyStart, whileLine))
		);
	}

	/**
	 * The statement whose line has the indent {@code keyword}'s statement is written at: its own, or,
	 * for a keyword sharing the line another control statement's header ends on
	 * ({@code if (a\n&& b) if (c)}), that statement, since a continued header's last line has the
	 * continuation's indent.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST indentedStatement(@Nonnull DetailAST keyword) {
		var outermost = keyword;
		var parent = keyword.getParent();
		while (parent.getType() == TokenTypes.LABELED_STAT || isControlKeyword(parent)
				&& ControlFlowBracesCheck.headerEndLine(parent) == outermost.getLineNo()) {
			if (parent.getType() != TokenTypes.LABELED_STAT)
				outermost = parent;
			parent = parent.getParent();
		}
		return outermost;
	}

	/**
	 * Returns whether the body has no real statement: comment-only, possibly with a
	 * trailing empty {@code ;}. An unterminated block comment blanks the rest of the
	 * text, so it reads as comment-only too.
	 */
	@CheckReturnValue
	private static boolean isCommentOnly(@Nonnull String bodyText) {
		final var code = maskLiteralsAndComments(bodyText).strip();
		return code.isEmpty() || code.equals(";");
	}

	@CheckReturnValue
	private static boolean isControlKeyword(@Nonnull DetailAST node) {
		return switch (node.getType()) {
			case TokenTypes.LITERAL_DO, TokenTypes.LITERAL_ELSE, TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_IF, TokenTypes.LITERAL_WHILE -> true;
			default -> false;
		};
	}

	/**
	 * Whether the whitespace at {@code i} sits inside a qualified name, i.e. a
	 * {@code .} follows or precedes it across the run of spaces.
	 */
	@CheckReturnValue
	private static boolean isDotSpacing(@Nonnull String s, int i) {
		if (s.charAt(i) != ' ' && s.charAt(i) != '\t')
			return false;
		var next = i + 1;
		while (next < s.length() && (s.charAt(next) == ' ' || s.charAt(next) == '\t'))
			++next;
		if (next < s.length() && s.charAt(next) == '.')
			return true;
		var prev = i;
		do --prev;
		while (prev >= 0 && (s.charAt(prev) == ' ' || s.charAt(prev) == '\t'));
		return prev >= 0 && s.charAt(prev) == '.';
	}

	@CheckReturnValue
	private static boolean isVariableDeclaration(@Nonnull String stripped) {
		// masking blanks comment and literal content first: a leading `/* note */`
		// would otherwise hide the declaration behind it, an apostrophe inside a
		// comment would open a char literal that swallows the rest of the line, and
		// a paren inside a literal would be counted as nesting
		var s = maskLiteralsAndComments(stripped).strip();
		// skip leading annotations (e.g., @SuppressWarnings("unused") int x = 5;),
		// including qualified names, whose dots would otherwise end the name scan
		// and leave a leading `.` that no longer parses as a declaration
		while (s.startsWith("@")) {
			var j = 1;
			while (j < s.length() && (s.charAt(j) == '.' || isDotSpacing(s, j) || LineText.identEnd(s, j) > j))
				j = s.charAt(j) == '.' || isDotSpacing(s, j) ? j + 1 : LineText.identEnd(s, j);
			j = pastGroup(s, j, '(', ')');
			s = s.substring(j).strip();
		}

		if (LineText.startsWithSeparatedWord(s, "final") || LineText.startsWithSeparatedWord(s, "var"))
			return true;

		final var end = LineText.identEnd(s, 0);
		if (end == 0 || end >= s.length())
			return false;

		final var firstWord = s.substring(0, end);

		return switch (firstWord) {
			case "assert", "break", "case", "continue", "default", "do", "else", "for",
			     "if", "new", "return", "super", "switch", "synchronized", "this",
			     "throw", "try", "while", "yield" -> false;
			default -> {
				var i = end;
				while (i < s.length() && s.charAt(i) == '.')
					i = LineText.identEnd(s, i + 1);
				i = pastGroup(s, i, '<', '>');
				while (i + 1 < s.length() && s.charAt(i) == '[' && s.charAt(i + 1) == ']')
					i += 2;
				var afterType = i;
				while (afterType < s.length() && Character.isWhitespace(s.charAt(afterType)))
					++afterType;
				yield afterType > i && afterType < s.length()
						&& Character.isJavaIdentifierStart(s.codePointAt(afterType));
			}
		};
	}

	/**
	 * Puts each comment line of {@code reindented} ahead of an {@code else} that {@code work}, the same
	 * lines before re-indenting, has deeper than that {@code else} back to as much deeper: it belongs to
	 * the body above it, where the re-indenting lines it up with the {@code else}.
	 */
	private static void keepCommentsUnderBodies(@Nonnull List<String> work, @Nonnull List<String> reindented) {
		// the reindenter may split a line, after which the two no longer line up
		if (work.size() != reindented.size())
			return;
		final var pending = new ArrayList<Integer>();
		var state = LexerState.NONE;
		for (var row = 0; row < work.size(); ++row) {
			final var text = work.get(row);
			final var code = JavaLineScanner.stripCommentsAndStrings(text, state).strip();
			if (!code.isEmpty()) {
				final var elseIndent = LineText.extractIndent(text);
				for (var comment : pending) {
					final var indent = LineText.extractIndent(work.get(comment));
					if (LineText.startsWithWord(code, "else") && indent.startsWith(elseIndent)) {
						reindented.set(
								comment,
								LineText.extractIndent(reindented.get(row)) + indent.substring(elseIndent.length())
										+ work.get(comment).strip()
						);
					}
				}
				pending.clear();
			}
			else if (!text.isBlank() && !state.inMultilineLiteral())
				pending.add(row);
			state = JavaLineScanner.stateAfter(text, state);
		}
	}

	/**
	 * The lines strictly between {@code from} and {@code to} that carry content.
	 * Blank ones are dropped: the reshaped statement supplies its own line breaks,
	 * so keeping them would leave stray gaps inside it. A blank line reached while a
	 * block comment or text block is open is that literal's own content rather than a
	 * gap, so it is kept.
	 *
	 * <p>A {@code from} past the end of the buffer throws rather than reading the end-of-buffer
	 * state, which {@link FixerAst#entryState} would answer: with {@code to <= from + 1} the walk
	 * below reads nothing and cannot throw either, so the fixer would go on to build a
	 * {@code FixResult} over a line range that does not exist.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> keptLines(@Nonnull List<String> lines, int from, int to) {
		if (from >= lines.size())
			throw new IndexOutOfBoundsException(from);
		var state = FixerAst.entryState(lines, from + 1);

		final var kept = new ArrayList<String>();
		for (var i = from + 1; i < to; ++i) {
			final var line = lines.get(i);
			if (!line.isBlank() || state.inMultilineLiteral())
				kept.add(line);
			state = JavaLineScanner.stateAfter(line, state);
		}
		return kept;
	}

	/**
	 * The last of the comment lines right below {@code line}, where a body ends, that belong to that body:
	 * those indented deeper than {@code indent}, its statement's. A blank line ends them, as does a tool
	 * directive or fall-through marker, which acts on the code below. Returns {@code line} when there are
	 * none, or when the next code is indented deeper than {@code indent} too ({@code case 1: for (...)}),
	 * since they may then belong to it.
	 */
	@CheckReturnValue
	private static int lastCommentBelow(@Nonnull List<String> lines, int line, @Nonnull String indent) {
		final var masked = FixerAst.maskAll(lines);
		final var width = LineLength.tabExpandedLength(indent);
		final var next = JavaLineScanner.nextCodeLine(masked, line + 1);
		if (next >= 0 && LineLength.tabExpandedLength(LineText.extractIndent(lines.get(next))) > width)
			return line;
		var last = line;
		for (var i = line + 1; i < lines.size() && masked.get(i).isBlank(); ++i) {
			final var text = lines.get(i);
			if (!opensInsideLiteral(lines, i)
					&& (text.isBlank() || LineLength.tabExpandedLength(LineText.extractIndent(text)) <= width)
					|| SpanComments.holdsDirective(
							lines, new TextSpan(new TextPos(i, 0), new TextPos(i, text.length()))
					))
				break;
			if (!opensInsideLiteral(lines, i + 1))
				last = i;
		}
		return last;
	}

	/**
	 * How many levels deep the line {@code statement} is on belongs, going by the outermost construct
	 * that starts there: the method's level for {@code void m() { if (a) b(); }}.
	 */
	@CheckReturnValue
	private static int lineTabs(@Nonnull DetailAST statement) {
		final var line = statement.getLineNo();
		var outermost = statement;
		// a node on an earlier line starts no later than there, which spares walking the block it opens
		for (var node = statement.getParent(); node.getParent() != null && node.getLineNo() >= line
				&& AstQuery.firstLine(node) == line; node = node.getParent()) {
			// a `case`'s statement list has no `{` of its own and sits a level below its label
			if (node.getParent().getType() != TokenTypes.CASE_GROUP)
				outermost = node;
		}
		return AstIndent.tabsFor(outermost);
	}

	/**
	 * Blanks every literal and comment in {@code s}, keeping length and column
	 * alignment.
	 */
	@CheckReturnValue
	@Nonnull
	private static String maskLiteralsAndComments(@Nonnull String s) {
		return JavaLineScanner.stripCommentsAndStrings(s, JavaLineScanner.LexerState.NONE);
	}

	/**
	 * Joins {@code elseKeyword}'s line with the line its {@code if} body starts on, in {@code work},
	 * the copy of {@code lines} from {@code startLine} on. A comment on the {@code else} line or ahead
	 * of the {@code if} moves to the end of the merged header, unless a comment already ends that header,
	 * it is a tool directive on the {@code else} line, which would start acting on the {@code if}, or the
	 * {@code if} or the header's line holds an empty statement, whose {@code ;} the comment would mark as
	 * deliberate; those, and any comment between the two lines, move onto their own lines above the
	 * {@code else}. A comment ahead of the {@code if} that is on such a {@code ;}'s line already goes to
	 * the end of that line, a block comment closing there included, since it marks the {@code ;}. A tool
	 * directive ahead of the {@code if} stays there, behind the {@code else}, when either move would take
	 * it off the {@code if}'s line. A cuddled {@code &#125; else} has no line of its own above it, so every
	 * other comment goes to the end of the header there, after a {@code //} comment already ending it as
	 * part of its text.
	 * Returns null once merged, else the reason not to, leaving {@code work} untouched: a block comment
	 * that spans lines where it cannot keep doing so (opened on the {@code else} line, or between the
	 * lines of a cuddled {@code else}), and a cuddled {@code else}'s tool directives above the {@code if}'s
	 * line, or its comments behind a header that ends inside a block comment or text block, that shares its
	 * line with an empty statement of the {@code if} no comment marks yet, or, unless they were all on the
	 * {@code else} line, with one ahead of the {@code else}. An empty statement after the {@code if} moves
	 * to the next line instead.
	 */
	@CheckReturnValue
	@Nullable
	private static String mergeElseIf(
			@Nonnull List<String> lines, @Nonnull List<String> work, int startLine, @Nonnull DetailAST elseKeyword
	) {
		final var ifKeyword = elseKeyword.getFirstChild();
		final var elseRow = elseKeyword.getLineNo() - 1 - startLine;
		final var ifRow = ifKeyword.getLineNo() - 1 - startLine;
		final var headerRow = ControlFlowBracesCheck.headerEndLine(ifKeyword) - 1 - startLine;

		final var elseText = work.get(elseRow);
		final var elseIdx = LineText.charIndexOfColumn(elseText, elseKeyword.getColumnNo());
		final var afterElse = elseText.substring(elseIdx + "else".length());
		if (JavaLineScanner.stateAfter(afterElse, LexerState.NONE).inBlockComment())
			return SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL;
		final var cuddle = elseText.substring(0, elseIdx);
		final var cuddled = !cuddle.isBlank();

		final var between = new ArrayList<String>();
		// where the comment still open at the end of `between` starts in it
		var openComment = 0;
		var state = LexerState.NONE;
		for (var row = elseRow + 1; row < ifRow; ++row) {
			final var text = work.get(row);
			if (!state.inBlockComment())
				openComment = between.size();
			if (!text.isBlank() || state.inBlockComment())
				between.add(text);
			state = JavaLineScanner.stateAfter(text, state);
			if (cuddled && state.inBlockComment())
				return SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL;
		}
		final var ifText = work.get(ifRow);
		final var ifIdx = LineText.charIndexOfColumn(ifText, ifKeyword.getColumnNo());
		final var beforeIf = ifText.substring(0, ifIdx);
		// a comment that closes ahead of the `if` continues the lines between rather than leading it
		if (state.inBlockComment())
			between.add(beforeIf.stripTrailing());
		final var leading = afterElse.isBlank() ? List.<String>of() : List.of(afterElse.strip());

		final var merged = new ArrayList<>(work.subList(ifRow, headerRow + 1));
		merged.set(0, cuddle + "else " + ifText.substring(ifIdx));
		final var header = merged.getLast();
		final var headerEntry = SpanReformat.lexerStateAt(merged, merged.size() - 1);
		final var headerExit = JavaLineScanner.stateAfter(header, headerEntry);
		final var headerEndsOpen =
				JavaLineScanner.firstLineComment(header, headerEntry) >= 0 || headerExit.inMultilineLiteral();
		final var above = new ArrayList<String>();
		final var below = new ArrayList<String>();
		final var trailing = new ArrayList<String>();
		// read from the source: a merge further in may already have moved the header's line in `work`
		final var headerLine = headerRow + startLine;
		final var headerSource = lines.get(headerLine);
		final var besideEmptyStatement =
				FixerAst.holdsEmptyStatement(lines, elseKeyword, headerLine, 0, headerSource.length());
		final var ownsEmptyStatement = AstQuery.containsType(ifKeyword, TokenTypes.EMPTY_STAT);
		final var marksEmptyStatement =
				besideEmptyStatement && headerRow == ifRow && !headerEndsOpen && !beforeIf.isBlank();
		final var headerTakesNone = headerEndsOpen || besideEmptyStatement || ownsEmptyStatement;
		var ahead = beforeIf.isBlank() || state.inBlockComment() ? List.<String>of() : List.of(beforeIf.strip());
		final var ifLine = ifRow + startLine;
		if (!ahead.isEmpty()
				&& (headerRow != ifRow || !cuddled && headerTakesNone && !marksEmptyStatement)
				&& SpanComments.holdsDirective(
						lines, new TextSpan(new TextPos(ifLine, 0), new TextPos(ifLine, ifIdx))
				)) {
			merged.set(0, cuddle + "else " + ifText.stripLeading());
			ahead = List.of();
		}
		final var elseEnd = new TextPos(elseRow + startLine, elseIdx + "else".length());
		var beforeComments = header.length();
		if (cuddled) {
			if (SpanComments.holdsDirective(lines, new TextSpan(elseEnd, new TextPos(ifLine, 0))))
				return SkipMessages.CONTROL_FLOW_SKIP_DIRECTIVE;
			trailing.addAll(leading);
			for (var line : between)
				trailing.add(line.strip());
			trailing.addAll(ahead);
			// a comment on the `else` line is beside an empty statement ahead of the `else` already
			if (trailing.size() > leading.size() && headerRow == ifRow
					&& FixerAst.holdsEmptyStatement(lines, elseKeyword, elseRow + startLine, 0, elseIdx))
				return SkipMessages.CONTROL_FLOW_SKIP_EMPTY_STATEMENT;
			final var headerSpan =
					new TextSpan(new TextPos(headerLine, 0), new TextPos(headerLine, headerSource.length()));
			if (!trailing.isEmpty() && besideEmptyStatement && ownsEmptyStatement
					&& SpanComments.inside(lines, headerSpan, List.of()).isEmpty())
				return SkipMessages.CONTROL_FLOW_SKIP_EMPTY_STATEMENT;
			// the open literal would swallow the comments
			if (!trailing.isEmpty() && headerExit.inMultilineLiteral())
				return SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL;
			if (!trailing.isEmpty() && besideEmptyStatement && !ownsEmptyStatement && !marksEmptyStatement) {
				// the empty statement is one after the `if`, so the `if` ends on this line
				final var ifEnd = requireNonNull(AstSpan.spanEnd(lines, ifKeyword));
				beforeComments -= headerSource.length() - ifEnd.index();
				merged.add(LineText.extractIndent(elseText) + header.substring(beforeComments).stripLeading());
			}
		}
		else {
			final var elseLine = new TextSpan(elseEnd, new TextPos(elseEnd.line(), elseText.length()));
			(headerTakesNone || SpanComments.holdsDirective(lines, elseLine) ? above : trailing).addAll(leading);
			if (marksEmptyStatement && state.inBlockComment()) {
				above.addAll(shiftedComments(between.subList(0, openComment), indent -> cuddle));
				trailing.add(between.get(openComment).strip());
				below.addAll(between.subList(openComment + 1, between.size()));
			}
			else {
				above.addAll(shiftedComments(between, indent -> cuddle));
				(headerTakesNone && !marksEmptyStatement ? above : trailing).addAll(ahead);
			}
		}
		if (!trailing.isEmpty()) {
			merged.set(
					headerRow - ifRow,
					header.substring(0, beforeComments).stripTrailing() + ' ' + String.join(" ", trailing)
			);
			merged.addAll(below);
		}

		final var replaced = work.subList(elseRow, headerRow + 1);
		replaced.clear();
		replaced.addAll(above);
		replaced.addAll(merged);
		return null;
	}

	/**
	 * The comments on the line of a cuddled {@code elseKeyword} moved to lines of their own at the start
	 * of its block, whose {@code &#123;} is at {@code braceIdx} of that line, when one is a tool directive:
	 * {@link #mergeElseIf} would refuse the {@code else} without its braces. Null when the {@code else}
	 * is not cuddled, no comment is a directive, or one runs on below.
	 */
	@CheckReturnValue
	@Nullable
	private static FixResult moveDirectiveIntoBlock(
			@Nonnull List<String> lines,
			@Nonnull DetailAST elseKeyword,
			int elseLine,
			int braceIdx,
			@Nonnull String indent
	) {
		final var text = lines.get(elseLine);
		final var elseIdx = LineText.charIndexOfColumn(text, elseKeyword.getColumnNo());
		final var elseEnd = elseIdx + "else".length();
		final var afterElse = new TextSpan(new TextPos(elseLine, elseEnd), new TextPos(elseLine, text.length()));
		if (text.substring(0, elseIdx).isBlank() || opensInsideLiteral(lines, elseLine + 1)
				|| !SpanComments.holdsDirective(lines, afterElse))
			return null;

		final var result = new ArrayList<String>();
		result.add(text.substring(0, elseEnd) + " {");
		for (var comments : List.of(text.substring(elseEnd, braceIdx), text.substring(braceIdx + 1))) {
			if (!comments.isBlank())
				result.add(indent + '\t' + comments.strip());
		}
		return new FixResult(elseLine, elseLine, result);
	}

	/**
	 * Whether a block comment or text block is still open where {@code lineIndex}
	 * begins, so the text there is that literal's content rather than code.
	 */
	@CheckReturnValue
	private static boolean opensInsideLiteral(@Nonnull List<String> lines, int lineIndex) {
		return FixerAst.entryState(lines, lineIndex).inMultilineLiteral();
	}

	/**
	 * Whether {@code s} opens a block comment or text block that does not close
	 * within it, so the text below continues inside that literal.
	 */
	@CheckReturnValue
	private static boolean opensUnterminatedLiteral(@Nonnull String s) {
		return JavaLineScanner.stateAfter(s, JavaLineScanner.LexerState.NONE).inMultilineLiteral();
	}

	/**
	 * {@code indent} less {@code levels} levels, each a tab or as many spaces as a tab is wide.
	 */
	@CheckReturnValue
	@Nonnull
	private static String outdent(@Nonnull String indent, int levels) {
		var end = indent.length();
		for (var i = 0; i < levels && end > 0; ++i) {
			if (indent.charAt(end - 1) == '\t')
				--end;
			else {
				for (var j = 0; j < LineLength.TAB_WIDTH && end > 0 && indent.charAt(end - 1) == ' '; ++j)
					--end;
			}
		}
		return indent.substring(0, end);
	}

	/**
	 * Index just past the group {@code open} opens at {@code start}, or {@code start}
	 * itself when the character there is not {@code open}. A group left unclosed runs
	 * to the end of {@code s}, so a truncated annotation or type argument list
	 * consumes the rest of the line rather than being re-scanned as declaration text.
	 */
	@CheckReturnValue
	private static int pastGroup(@Nonnull String s, int start, char open, char close) {
		if (start >= s.length() || s.charAt(start) != open)
			return start;
		var depth = 1;
		var i = start + 1;
		while (i < s.length() && depth > 0) {
			if (s.charAt(i) == open)
				++depth;
			else if (s.charAt(i) == close)
				--depth;
			++i;
		}
		return i;
	}

	/**
	 * Drops this thread's cached parse, mask and lexer states, which {@link #unwrapsBraces} fills
	 * from outside the fix pipeline that otherwise releases them.
	 */
	public static void releaseCache() {
		FixerAst.clearCache();
	}

	/**
	 * {@code comments}, comment lines read in order from code, each moved to the indent
	 * {@code indentFor} maps its own to. A block comment's continuation lines shift by as much as the
	 * line opening it, which keeps them lined up under it; one not carrying the opener's indent stays
	 * as written.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> shiftedComments(
			@Nonnull List<String> comments, @Nonnull UnaryOperator<String> indentFor
	) {
		final var shifted = new ArrayList<String>(comments.size());
		var state = LexerState.NONE;
		var indent = "";
		var openerIndent = "";
		for (var line : comments) {
			if (!state.inBlockComment()) {
				openerIndent = LineText.extractIndent(line);
				indent = indentFor.apply(openerIndent);
				shifted.add(indent + line.stripLeading());
			}
			else
				shifted.add(line.startsWith(openerIndent) ? indent + line.substring(openerIndent.length()) : line);
			state = JavaLineScanner.stateAfter(line, state);
		}
		return shifted;
	}

	/**
	 * The statement {@code keyword} starts, taking in the labels written on its line ahead of it, when
	 * an earlier statement of its statement list shares its line, else null.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST statementAfterCode(
			@Nonnull List<String> lines, int lineIndex, @Nonnull DetailAST keyword
	) {
		var statement = keyword;
		while (statement.getParent().getType() == TokenTypes.LABELED_STAT
				&& statement.getParent().getFirstChild().getLineNo() == keyword.getLineNo())
			statement = statement.getParent();
		if (statement.getParent().getType() != TokenTypes.SLIST || statement.getPreviousSibling() == null)
			return null;
		final var start = requireNonNull(AstSpan.tokenStart(lines, AstSpan.startToken(statement)));
		return FixerAst.maskAll(lines).get(lineIndex).substring(0, start.index()).isBlank() ? null : statement;
	}

	/**
	 * Splits the terminator's line around the {@code while} the check's AST located. The shape
	 * comes from a parse of these same lines, so a {@code while} off the buffer or past its line's
	 * end is a bug, and it throws rather than reshaping the wrong text.
	 */
	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static Terminator terminatorAt(@Nonnull List<String> lines, @Nonnull DoWhileShape shape) {
		if (shape.whileLine() < 0 || shape.whileLine() >= lines.size()) {
			throw new IllegalStateException(
					"do-while `while` at line " + shape.whileLine() + " is off a " + lines.size() + "-line buffer"
			);
		}
		final var text = lines.get(shape.whileLine());
		final var index = LineText.charIndexOfColumn(text, shape.whileColumn());
		if (index < 0) {
			throw new IllegalStateException(
					"do-while `while` at column " + shape.whileColumn() + " is past the end of line "
							+ shape.whileLine()
			);
		}
		final var before = text.substring(0, index).stripTrailing();
		// a comment ahead of the keyword annotates the statement, so it rides on the
		// re-emitted clause rather than being stranded on a line of its own. A `;` there
		// ends the body and stays with it, so isCommentOnly, which allows one, does not fit
		return maskLiteralsAndComments(before).isBlank()
				? new Terminator(shape.whileLine(), index, "", text.stripLeading())
				: new Terminator(shape.whileLine(), index, before, text.substring(index));
	}

	/**
	 * Whether fixing the unnecessary braces the check reports at {@code keyword} succeeds, rather
	 * than being refused. Not for {@code lines} that {@linkplain EscapedDelimiters#hideCode hide code},
	 * where the fix task runs no fixer.
	 */
	@CheckReturnValue
	public static boolean unwrapsBraces(@Nonnull List<String> lines, @Nonnull DetailAST keyword) {
		final var lineIndex = keyword.getLineNo() - 1;
		// called from a check, outside the pipeline's firewall, so a keyword the lines do not hold,
		// or one other than `do` with no body to unwrap, answers rather than throws
		final var headerLine = ControlFlowBracesCheck.headerEndLine(keyword) - 1;
		if (lineIndex < 0 || headerLine >= lines.size()
				|| keyword.getType() != TokenTypes.LITERAL_DO && ControlFlowBracesCheck.bodyOf(keyword) == null)
			return false;
		final var charColumn = LineText.charIndexOfColumn(lines.get(lineIndex), keyword.getColumnNo());
		// a fix starting below the header only splits a cuddled `}` off the body and keeps both braces
		return charColumn >= 0
				&& fixAt(lines, lineIndex, charColumn, keyword) instanceof FixResult result
				&& result.startLine() == headerLine;
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		final var column = LineText.columnOfCharIndex(lines.get(lineIndex), charColumn);
		return fixAt(
				lines,
				lineIndex,
				charColumn,
				AstQuery.findNodeAt(root, lineIndex, column, ControlFlowBracesFixer::isControlKeyword)
		);
	}
}