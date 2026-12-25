package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.ControlFlowBracesCheck;
import com.etk2000.checkstyle.ControlFlowBracesCheck.ControlBody;
import com.etk2000.checkstyle.ControlFlowBracesCheck.DoWhileShape;
import com.etk2000.checkstyle.ControlFlowBracesCheck.OneLinerBody;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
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
	 * The check's classification of a keyword already in hand, which needs no walk of the tree to
	 * find it.
	 */
	private record KeywordSite(@Nonnull DetailAST keyword) implements Site {
		@Nullable
		@Override
		public ControlBody body() {
			return ControlFlowBracesCheck.bodyOf(keyword);
		}

		@Nullable
		@Override
		public DetailAST doKeyword() {
			return keyword.getType() == TokenTypes.LITERAL_DO ? keyword : null;
		}

		@Nullable
		@Override
		public DetailAST elseIfSplit() {
			return keyword.getType() == TokenTypes.LITERAL_ELSE && ControlFlowBracesCheck.isElseIfSplit(keyword)
					? keyword
					: null;
		}

		@Nonnull
		@Override
		public DetailAST keyword() {
			return keyword;
		}

		@Nullable
		@Override
		public OneLinerBody oneLiner() {
			return ControlFlowBracesCheck.oneLinerBodyOf(keyword);
		}

		@Override
		public boolean rebindsElse() {
			return ControlFlowBracesCheck.unwrapRebindsElse(keyword);
		}

		@Nullable
		@Override
		public DoWhileShape shape() {
			return ControlFlowBracesCheck.shapeOf(keyword);
		}
	}

	/**
	 * The check's classification of whatever it reported at {@code (line, column)} of {@code root}.
	 */
	private record PositionSite(@Nonnull DetailAST root, int line, int column) implements Site {
		@Nullable
		@Override
		public ControlBody body() {
			return ControlFlowBracesCheck.bodyAt(root, line, column);
		}

		@Nullable
		@Override
		public DetailAST doKeyword() {
			return AstQuery.findNodeAt(root, line, column, node -> node.getType() == TokenTypes.LITERAL_DO);
		}

		@Nullable
		@Override
		public DetailAST elseIfSplit() {
			return ControlFlowBracesCheck.elseIfSplitAt(root, line, column);
		}

		@Nullable
		@Override
		public DetailAST keyword() {
			return AstQuery.findNodeAt(root, line, column, ControlFlowBracesFixer::isControlKeyword);
		}

		@Nullable
		@Override
		public OneLinerBody oneLiner() {
			return ControlFlowBracesCheck.oneLinerBodyAt(root, line, column);
		}

		@Override
		public boolean rebindsElse() {
			return ControlFlowBracesCheck.unwrapRebindsElse(root, line, column);
		}

		@Nullable
		@Override
		public DoWhileShape shape() {
			return ControlFlowBracesCheck.shapeAt(root, line, column);
		}
	}

	/**
	 * What the check classifies at a violation, asked lazily since each route needs only some of
	 * the answers.
	 */
	private interface Site {
		@CheckReturnValue
		@Nullable
		ControlBody body();

		@CheckReturnValue
		@Nullable
		DetailAST doKeyword();

		@CheckReturnValue
		@Nullable
		DetailAST elseIfSplit();

		@CheckReturnValue
		@Nullable
		DetailAST keyword();

		@CheckReturnValue
		@Nullable
		OneLinerBody oneLiner();

		@CheckReturnValue
		boolean rebindsElse();

		@CheckReturnValue
		@Nullable
		DoWhileShape shape();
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
	 * Where the one-liner body stops on the header's last line: at the {@code else}
	 * that continues the statement, else where the body's span ends, else at the
	 * end of the line (nothing follows the body there).
	 */
	@CheckReturnValue
	private static int bodyEnd(@Nonnull String line, int bodyStart, @Nonnull OneLinerBody body) {
		final var elseStart = LineText.charIndexOfColumn(line, body.elseColumn());
		if (elseStart > bodyStart)
			return elseStart;
		final var semiEnd = LineText.charIndexOfColumn(line, body.endColumn());
		return semiEnd > bodyStart ? semiEnd : line.length();
	}

	/**
	 * Where a multi-line one-liner body stops on its last line. The line's own
	 * length means nothing follows the body there.
	 */
	@CheckReturnValue
	private static int bodyEndOnLastLine(@Nonnull String endText, @Nonnull OneLinerBody body, int lastLine) {
		if (body.endLine() != lastLine)
			return endText.length();
		final var end = LineText.charIndexOfColumn(endText, body.endColumn());
		return end < 0 ? endText.length() : end;
	}

	/**
	 * Whether every bracket opened in {@code masked} between {@code openLine} and
	 * {@code closeLine} also closes there. The brace-removal paths locate the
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
	 * {@code endIndex} is where the body stops on its last line: code past it is re-emitted after the
	 * closing brace, while a comment ahead of that code stays inside the braces.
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
		// a literal can open after the body's terminating `;`, which would put the
		// emitted `}` inside it
		if (leavesLiteralOpen(lines, headerLine, bodyEnd))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		final var lastLine = lines.get(bodyEnd);
		final var codeStart = codeAfter(lastLine, endIndex);

		final var headerText = lines.get(headerLine);
		// the body starts below, so only a comment can still be open after the header's code
		final var commentIdx = leavesLiteralOpen(lines, headerLine, headerLine)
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
		for (var i = bodyStart; i < bodyEnd; ++i)
			result.add(lines.get(i));
		result.add(codeStart < 0 ? lastLine : lastLine.substring(0, codeStart).stripTrailing());
		result.add(indents.own() + "}");
		if (codeStart >= 0)
			result.add(indents.after() + lastLine.substring(codeStart).stripTrailing());
		return new FixResult(headerLine, bodyEnd, result);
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
	 * Where the code after a body ending at {@code bodyEnd} starts on {@code line}, or -1 when nothing
	 * but comments follows the body there. Comments ahead of that code annotate the body.
	 */
	@CheckReturnValue
	private static int codeAfter(@Nonnull String line, int bodyEnd) {
		if (isCommentOnly(line.substring(bodyEnd)))
			return -1;
		var start = bodyEnd;
		while (true) {
			while (Character.isWhitespace(line.charAt(start)))
				++start;
			if (!line.startsWith("/*", start))
				return start;
			start = line.indexOf("*/", start + 2) + 2;
		}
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
	 * The fix for the violation at {@code (lineIndex, charColumn)}, classified by {@code site}.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixAt(@Nonnull List<String> lines, int lineIndex, int charColumn, @Nonnull Site site) {
		final var line = lines.get(lineIndex);
		final var stripped = line.stripLeading();
		final var indent = LineText.extractIndent(line);
		// a line whose carried comment content opens with `do ` holds no do-while there: the keyword
		// text is literal content
		final var opensWithDo = !FixerAst.entryState(lines, lineIndex).inMultilineLiteral()
				&& LineText.startsWithWord(stripped, "do");

		final var doKeyword = site.doKeyword();
		if (doKeyword == null) {
			// an `if` or `else` written after `do` on its line is reported at its own keyword, where no
			// do-while starts
			if (opensWithDo)
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE);

			final var split = site.elseIfSplit();
			if (split != null)
				return fixElseIfSplit(lines, split);

			final var keyword = requireNonNull(site.keyword());
			final var indentedAt = indentedStatement(keyword);
			final var indents = StatementIndents.of(
					LineText.extractIndent(lines.get(indentedAt.getLineNo() - 1)), lineTabs(indentedAt), keyword
			);
			final var oneLiner = site.oneLiner();
			if (oneLiner == null)
				return fixNonDoWhileFromAst(lines, indents, site, requireNonNull(site.body()));
			final var statement = statementAfterCode(lines, lineIndex, keyword);
			return statement == null
					? fixNonDoWhileOneLiner(lines, indents, oneLiner)
					: fixOneLinerAfterCode(lines, keyword, statement, oneLiner);
		}

		// every reshape rebuilds the `do` line from its indent, so a do-while ahead of the keyword would
		// be lost. Reshaping that one first puts this one on a line of its own
		if (charColumn != indent.length() && opensWithDo)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_NESTED_DO);
		final var shape = site.shape();
		if (shape == null)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ON_DO_LINE);
		return charColumn == indent.length()
				? fixDoWhile(lines, lineIndex, indent, shape)
				: fixDoAfterCode(lines, lineIndex, charColumn, doKeyword, shape);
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

		final var closeLineStripped = lines.get(closeBraceLine).stripLeading();
		// the `}` was found on the masked buffer, so a close line that begins inside a
		// multi-line literal carries raw text ahead of it that every index below,
		// which assumes char 0 is that brace, would misread
		if (!JavaLineScanner.opensWith(lines.get(closeBraceLine), masked.get(closeBraceLine), '}'))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		if (!bodyIsBalanced(masked, braceLine, closeBraceLine))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);
		// searched on a masked copy so a `while` inside a comment or literal on the
		// close-brace line is not mistaken for the condition; the mask preserves
		// columns, so the index addresses `closeLineStripped` itself. The opensWith
		// guard above put the `}` at index 0, so a hit is never 0 and the substring
		// ranges below are always valid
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
		if (!afterClose.isEmpty())
			carriedLines.add(indent + afterClose);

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
		return buildTierResult(
				shape.tier(),
				bodyStripped,
				closeLineStripped.substring(whileIdx),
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
		final var line = lines.get(lineIndex);
		final var stripped = line.stripLeading();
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

		return fixOnDoLine(lines, lineIndex, indent.length(), line, indent, shape);
	}

	/**
	 * Merges every {@code else} of the chain starting at {@code elseKeyword} whose body is an
	 * {@code if} on a later line into {@code else if}, innermost first so the earlier lines keep their
	 * indices, then re-indents everything the outermost such {@code if} owns, its whole {@code else}
	 * chain included, to the structure the parser gave it rather than to how it was indented.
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
		for (var i = splits.size() - 1; i >= 0; --i) {
			if (!mergeElseIf(work, startLine, splits.get(i)) && i == 0)
				return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);
		}

		// the reindenter reads the span as statements, so a `}` cuddled ahead of the outermost `else`,
		// which closes a block opened before the span, is set aside and put back afterwards
		final var elseText = lines.get(startLine);
		final var cuddle = elseText.substring(0, LineText.charIndexOfColumn(elseText, elseKeyword.getColumnNo()));
		if (!cuddle.isBlank())
			work.set(0, work.getFirst().substring(cuddle.length()));
		final var reindented = new ArrayList<>(JavaSpanReindenter.reindent(work, SpanReformat.leadingTabs(elseText)));
		if (!cuddle.isBlank())
			reindented.set(0, cuddle + reindented.getFirst().stripLeading());
		return new FixResult(startLine, endLine, reindented);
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

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileBraceOnOwnLine(
			@Nonnull List<String> lines,
			int headerLine,
			int braceLine,
			@Nonnull String indent
	) {
		final var masked = FixerAst.maskAll(lines);
		final var bodyLine = JavaLineScanner.nextCodeLine(masked, braceLine + 1);
		if (isVariableDeclaration(lines.get(bodyLine).stripLeading()))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_DECLARATION_BODY);

		// anything sharing the brace line goes with it when the line is dropped,
		// including a comment the line-comment scan does not see. A line the AST
		// placed the block on but whose text does not open with `{` cannot be read
		// that way at all
		if (!JavaLineScanner.opensWith(lines.get(braceLine), masked.get(braceLine), '{')
				|| !lines.get(braceLine).stripLeading().substring(1).isBlank())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);

		// the block's `}` ends the body's own line, which the check never reports
		final var closeBrace = JavaLineScanner.nextCodeLine(masked, bodyLine + 1);
		if (closeBrace < 0)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED);

		final var closeMasked = masked.get(closeBrace);
		final var closeStripped = lines.get(closeBrace).stripLeading();
		if (!closeMasked.stripLeading().startsWith("}"))
			return splitCloseBraceOffBody(lines, masked, bodyLine, closeBrace, indent);
		if (!JavaLineScanner.opensWith(lines.get(closeBrace), closeMasked, '}'))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		if (!bodyIsBalanced(masked, bodyLine - 1, closeBrace))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);

		final var result = new ArrayList<String>();
		result.add(lines.get(headerLine));
		// the replaced range covers the lines around the body, and the masked scan
		// steps over comment-only ones, so they have to be re-emitted
		result.addAll(keptLines(lines, headerLine, braceLine));
		result.addAll(keptLines(lines, braceLine, bodyLine));
		result.add(lines.get(bodyLine));
		result.addAll(keptLines(lines, bodyLine, closeBrace));

		final var afterBrace = closeStripped.substring(1).stripLeading();
		if (!afterBrace.isEmpty())
			result.add(indent + afterBrace);

		return new FixResult(headerLine, closeBrace, result);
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
			@Nonnull Site site,
			@Nonnull ControlBody body
	) {
		if (!body.block())
			return fixNonDoWhileMissingBracesFromAst(lines, indents, body);
		// both brace-removal routes below drop the block's two brace lines without
		// looking at what surrounds it, so the re-binding has to be refused here
		if (site.rebindsElse())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ELSE_REBIND);
		final var headerLine = body.headerLine();
		return body.line() == headerLine
				? fixNonDoWhileUnnecessaryBraces(
						lines,
						headerLine,
						LineText.charIndexOfColumn(lines.get(headerLine), body.column()),
						indents.own()
				)
				: fixNonDoWhileBraceOnOwnLine(lines, headerLine, body.line(), indents.own());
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

		final var lastLine = lines.get(bodyEnd);
		// with no terminating `;` and nothing resuming on the body's last line, the
		// body owns the rest of it
		final var endIndex = body.endLine() == bodyEnd
				? LineText.charIndexOfColumn(lastLine, body.endColumn())
				: lastLine.length();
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
		final var lastLine = Math.max(body.lastLine(), headerLine);
		final var multiLine = lastLine > headerLine;
		// only the multi-line shape emits a closing brace, which a literal still open
		// after the body's last line would swallow
		if (multiLine && leavesLiteralOpen(lines, headerLine, lastLine))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_UNTERMINATED_LITERAL);

		final var endText = lines.get(lastLine);
		final var bodyEnd = multiLine ? bodyEndOnLastLine(endText, body, lastLine) : bodyEnd(line, bodyStart, body);

		final var codeStart = codeAfter(endText, bodyEnd);
		final var bodyText = (multiLine || codeStart < 0
				? line.substring(bodyStart)
				: line.substring(bodyStart, codeStart)).stripTrailing();
		final var head = line.substring(0, bodyStart).stripTrailing();
		final var result = new ArrayList<String>();
		result.add(multiLine ? head + " {" : head);
		result.add(indents.own() + '\t' + bodyText);
		for (var i = headerLine + 1; i <= lastLine; ++i) {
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

		return new FixResult(headerLine, lastLine, result);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixNonDoWhileUnnecessaryBraces(
			@Nonnull List<String> lines,
			int headerLine,
			int braceIdx,
			@Nonnull String indent
	) {
		final var line = lines.get(headerLine);
		// a line comment after the `{` documents the statement, not the block, so it
		// stays on the header's line rather than being dropped with the brace
		final var commentIdx = findTrailingComment(line, FixerAst.entryState(lines, headerLine));
		// anything else after the `{` is code (or a block comment the line-comment
		// scan does not see), and rebuilding the header's line would drop it
		if (!(commentIdx > braceIdx ? line.substring(braceIdx + 1, commentIdx) : line.substring(braceIdx + 1)).isBlank())
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);

		final var bracelessHeader = commentIdx > braceIdx
				? line.substring(0, braceIdx).stripTrailing() + " " + line.substring(commentIdx).stripTrailing()
				: line.substring(0, braceIdx).stripTrailing();

		final var masked = FixerAst.maskAll(lines);
		final var bodyLine = JavaLineScanner.nextCodeLine(masked, headerLine + 1);
		if (isVariableDeclaration(lines.get(bodyLine).stripLeading()))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_DECLARATION_BODY);

		// the block's `}` ends the body's own line, which the check never reports
		final var closeBrace = JavaLineScanner.nextCodeLine(masked, bodyLine + 1);
		if (closeBrace < 0)
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED);

		final var closeMasked = masked.get(closeBrace);
		final var closeStripped = lines.get(closeBrace).stripLeading();
		if (!closeMasked.stripLeading().startsWith("}"))
			return splitCloseBraceOffBody(lines, masked, bodyLine, closeBrace, indent);
		if (!JavaLineScanner.opensWith(lines.get(closeBrace), closeMasked, '}'))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_BRACE_LINE_CONTENT);
		if (!bodyIsBalanced(masked, bodyLine - 1, closeBrace))
			return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);

		final var result = new ArrayList<String>();
		result.add(bracelessHeader);
		// the brace lines go away but anything between them does not: the masked scan
		// steps over comment-only lines, and the replacement range covers them
		result.addAll(keptLines(lines, headerLine, bodyLine));
		result.add(lines.get(bodyLine));
		result.addAll(keptLines(lines, bodyLine, closeBrace));

		final var afterBrace = closeStripped.substring(1).stripLeading();
		if (!afterBrace.isEmpty())
			result.add(indent + afterBrace);

		return new FixResult(headerLine, closeBrace, result);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOnDoLine(
			@Nonnull List<String> lines,
			int lineIndex,
			int doIdx,
			@Nonnull String line,
			@Nonnull String indent,
			@Nonnull DoWhileShape shape
	) {
		final var afterDo = line.substring(doIdx + 2).stripLeading();
		final var terminator = terminatorAt(lines, shape);
		if (shape.bodySpansLines())
			return fixOnDoLineMissingBraces(lines, lineIndex, afterDo, indent, terminator);
		if (terminator.line() == lineIndex) {
			return fixOnDoLineWhileSameLine(
					line, line.length() - afterDo.length(), terminator, lineIndex, indent, shape.tier()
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

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOnDoLineWhileSameLine(
			@Nonnull String line,
			int bodyIdx,
			@Nonnull Terminator terminator,
			int lineIndex,
			@Nonnull String indent,
			int tier
	) {
		return buildTierResult(
				tier,
				line.substring(bodyIdx, terminator.index()).stripTrailing(),
				terminator.clause(),
				lineIndex,
				lineIndex,
				indent,
				CarriedText.NONE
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
	 * Whether a block comment or text block is still open after the lines
	 * {@code from..to}. State is threaded from the top of the buffer rather than
	 * started cold at {@code from}: a line reading {@code """;} in isolation looks
	 * like an opener when it is really a closer.
	 */
	@CheckReturnValue
	private static boolean leavesLiteralOpen(@Nonnull List<String> lines, int from, int to) {
		if (to >= lines.size())
			throw new IndexOutOfBoundsException(to);
		return FixerAst.entryState(lines, to < from ? from : to + 1).inMultilineLiteral();
	}

	/**
	 * How many levels deep the line {@code statement} is on belongs, going by the outermost construct
	 * that starts there: the method's level for {@code void m() { if (a) b(); }}.
	 */
	@CheckReturnValue
	private static int lineTabs(@Nonnull DetailAST statement) {
		var outermost = statement;
		for (var node = statement.getParent(); node.getParent() != null
				&& AstQuery.firstLine(node) == statement.getLineNo(); node = node.getParent()) {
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
	 * the buffer's lines from {@code startLine} on. A comment on the {@code else} line or ahead of the
	 * {@code if} moves to the end of the merged header, unless a comment already ends that header;
	 * those, and any comment between the two lines, move onto their own lines above the {@code else}.
	 * A cuddled {@code } else} has no line of its own above it, so every comment goes to the end of the
	 * header there, after a {@code //} comment already ending it as part of its text. Returns false,
	 * leaving {@code work} untouched, for a block comment that spans lines where it cannot keep doing
	 * so (opened on the {@code else} line, or between the lines of a cuddled {@code else}), and for a
	 * cuddled {@code else}'s comments behind a header that ends inside a block comment or text block.
	 */
	@CheckReturnValue
	private static boolean mergeElseIf(@Nonnull List<String> work, int startLine, @Nonnull DetailAST elseKeyword) {
		final var ifKeyword = elseKeyword.getFirstChild();
		final var rparen = ifKeyword.findFirstToken(TokenTypes.RPAREN);
		final var elseRow = elseKeyword.getLineNo() - 1 - startLine;
		final var ifRow = ifKeyword.getLineNo() - 1 - startLine;
		final var headerRow = (rparen == null ? ifKeyword.getLineNo() : rparen.getLineNo()) - 1 - startLine;

		final var elseText = work.get(elseRow);
		final var elseIdx = LineText.charIndexOfColumn(elseText, elseKeyword.getColumnNo());
		final var afterElse = elseText.substring(elseIdx + "else".length());
		if (JavaLineScanner.stateAfter(afterElse, LexerState.NONE).inBlockComment())
			return false;
		final var cuddle = elseText.substring(0, elseIdx);
		final var cuddled = !cuddle.isBlank();

		final var between = new ArrayList<String>();
		var state = LexerState.NONE;
		var multiLineBetween = false;
		for (var row = elseRow + 1; row < ifRow; ++row) {
			final var text = work.get(row);
			if (!text.isBlank() || state.inBlockComment())
				between.add(text);
			state = JavaLineScanner.stateAfter(text, state);
			multiLineBetween |= state.inBlockComment();
		}
		final var ifText = work.get(ifRow);
		final var ifIdx = LineText.charIndexOfColumn(ifText, ifKeyword.getColumnNo());
		final var beforeIf = ifText.substring(0, ifIdx);
		// a comment that closes ahead of the `if` continues the lines between rather than leading it
		if (state.inBlockComment())
			between.add(beforeIf.stripTrailing());
		final var leading = afterElse.isBlank() ? List.<String>of() : List.of(afterElse.strip());
		final var ahead = beforeIf.isBlank() || state.inBlockComment() ? List.<String>of() : List.of(beforeIf.strip());

		final var merged = new ArrayList<>(work.subList(ifRow, headerRow + 1));
		merged.set(0, cuddle + "else " + ifText.substring(ifIdx));
		final var header = merged.getLast();
		final var headerEntry = SpanReformat.lexerStateAt(merged, merged.size() - 1);
		final var headerExit = JavaLineScanner.stateAfter(header, headerEntry);
		final var above = new ArrayList<String>();
		final var trailing = new ArrayList<String>();
		if (cuddled) {
			if (multiLineBetween)
				return false;
			trailing.addAll(leading);
			for (var line : between)
				trailing.add(line.strip());
			trailing.addAll(ahead);
		}
		else if (JavaLineScanner.firstLineComment(header, headerEntry) >= 0 || headerExit.inMultilineLiteral()) {
			above.addAll(leading);
			above.addAll(shiftedComments(between, cuddle));
			above.addAll(ahead);
		}
		else {
			trailing.addAll(leading);
			above.addAll(shiftedComments(between, cuddle));
			trailing.addAll(ahead);
		}
		if (!trailing.isEmpty()) {
			// only a cuddled `else` gets here with a header still inside a literal, which would swallow
			// the comments
			if (headerExit.inMultilineLiteral())
				return false;
			merged.set(merged.size() - 1, header.stripTrailing() + ' ' + String.join(" ", trailing));
		}

		final var replaced = work.subList(elseRow, headerRow + 1);
		replaced.clear();
		replaced.addAll(above);
		replaced.addAll(merged);
		return true;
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
	 * {@code comments}, comment lines read in order from code, moved to {@code indent}. A block
	 * comment's continuation lines shift by as much as the line opening it, which keeps them lined up
	 * under it; one not carrying the opener's indent stays as written.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> shiftedComments(@Nonnull List<String> comments, @Nonnull String indent) {
		final var shifted = new ArrayList<String>(comments.size());
		var state = LexerState.NONE;
		var openerIndent = "";
		for (var line : comments) {
			if (!state.inBlockComment()) {
				openerIndent = LineText.extractIndent(line);
				shifted.add(indent + line.stripLeading());
			}
			else
				shifted.add(line.startsWith(openerIndent) ? indent + line.substring(openerIndent.length()) : line);
			state = JavaLineScanner.stateAfter(line, state);
		}
		return shifted;
	}

	/**
	 * Moves the block's {@code &#125;} off {@code closeLine}, where a body statement that opened on
	 * {@code bodyLine} ends ({@code do --x;\n while (x > 0); &#125;}), onto a line of its own. The body spans
	 * lines, so the braces stay: removing them would leave a body the check reports as missing them.
	 * Whatever follows the {@code &#125;} (an {@code else}, a comment) stays with it as written.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt splitCloseBraceOffBody(
			@Nonnull List<String> lines,
			@Nonnull List<String> masked,
			int bodyLine,
			int closeLine,
			@Nonnull String indent
	) {
		var depth = 0;
		for (var i = bodyLine; i <= closeLine; ++i) {
			final var text = masked.get(i);
			for (var j = 0; j < text.length(); ++j) {
				switch (text.charAt(j)) {
					case '(', '[', '{' -> ++depth;
					case ')', ']', '}' -> --depth;
					default -> { }
				}
				if (depth >= 0)
					continue;
				// a comment line ahead of the statement made the check count one body line, but the block
				// closes on the statement's own line, so `closeLine` lies past it
				if (i != closeLine)
					return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);
				final var line = lines.get(closeLine);
				return new FixResult(
						closeLine, closeLine, List.of(line.substring(0, j).stripTrailing(), indent + line.substring(j))
				);
			}
		}
		return new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE);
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
	 * {@code attempt}, or a skip when a comment on the lines it replaces {@linkplain SpanComments#hidesCode
	 * hides code}. For a check asking whether a fix would run: the fix task itself leaves such a file alone.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt unlessHidingCode(@Nonnull List<String> lines, @Nonnull FixAttempt attempt) {
		if (!(attempt instanceof FixResult fix))
			return attempt;
		// read from where a literal carried into the first line opens, or its text would pass for code
		var startLine = fix.startLine();
		while (opensInsideLiteral(lines, startLine))
			--startLine;
		final var replaced =
				new TextSpan(new TextPos(startLine, 0), new TextPos(fix.endLine(), lines.get(fix.endLine()).length()));
		return SpanComments.hidesCode(SpanComments.inside(lines, replaced, List.of()))
				? new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ESCAPED_DELIMITER)
				: attempt;
	}

	/**
	 * Whether fixing the unnecessary braces the check reports at {@code keyword} succeeds, rather
	 * than being refused.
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
				&& unlessHidingCode(lines, fixAt(lines, lineIndex, charColumn, new KeywordSite(keyword)))
						instanceof FixResult result
				&& result.startLine() == headerLine;
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		final var column = LineText.columnOfCharIndex(lines.get(lineIndex), charColumn);
		return fixAt(lines, lineIndex, charColumn, new PositionSite(root, lineIndex, column));
	}
}