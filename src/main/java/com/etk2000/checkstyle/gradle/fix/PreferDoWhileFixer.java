package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.ControlFlowBracesCheck;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.PreferDoWhileCheck;
import com.etk2000.checkstyle.PreferDoWhileCheck.DoWhileTarget;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstIndent;
import com.etk2000.checkstyle.format.SpanEdges;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Collapses a {@code while} loop and the statement it duplicates into a {@code do-while}, deleting
 * the duplicate.
 */
class PreferDoWhileFixer implements CheckstyleFixer {
	/** The tier {@link ControlFlowBracesCheck#determineTier} returns for a body that stays on the {@code do} line. */
	private static final int TIER_2 = 2;

	/**
	 * The emitted replacement. Anything ahead of the span on its first line (a {@code case} label, an
	 * earlier statement) keeps that line and the do-while starts below it, since the AST-derived
	 * indent places the statement correctly whether or not something precedes it.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> emitted(
			@Nonnull SpanEdges edges, @Nonnull String indent, @Nonnull List<String> statement
	) {
		final var lines = new ArrayList<String>(statement.size() + 1);
		final var head = edges.prefix().stripTrailing();
		if (head.isBlank())
			lines.add(indent + statement.getFirst().stripLeading());
		else {
			lines.add(head);
			lines.add(statement.getFirst());
		}
		lines.addAll(statement.subList(1, statement.size()));
		return lines;
	}

	/**
	 * The lines of {@code body}, a span across several lines, shifted so the first starts {@code tabs}
	 * deep. Every later line keeps its indent relative to {@code reference}, the column the body's
	 * first line counts from ({@link #referenceColumn}), written with tabs and clamped at column 0. A
	 * line inside a text block keeps its whitespace, which belongs to the literal, and one inside a
	 * block comment keeps the spaces past its last whole tab, which align the comment's {@code *}.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> keptLines(@Nonnull List<String> lines, @Nonnull TextSpan body, int tabs, int reference) {
		final var start = body.start();
		final var end = body.end();
		final var first = lines.get(start.line()).substring(start.index());
		final var kept = new ArrayList<String>(end.line() - start.line() + 1);
		kept.add("\t".repeat(tabs) + first);
		final var shift = tabs * LineLength.TAB_WIDTH - reference;
		var state = JavaLineScanner.stateAfter(first, LexerState.NONE);
		for (var i = start.line() + 1; i <= end.line(); ++i) {
			final var line = i == end.line() ? lines.get(i).substring(0, end.index()) : lines.get(i);
			final var indent = LineText.extractIndent(line);
			if (state.inTextBlock())
				kept.add(line);
			else if (indent.length() == line.length())
				kept.add("");
			else {
				final var width = Math.max(0, LineLength.tabExpandedLength(indent) + shift);
				final var spaces = state.inBlockComment() ? width % LineLength.TAB_WIDTH : 0;
				final var shifted = "\t".repeat(width / LineLength.TAB_WIDTH) + " ".repeat(spaces);
				kept.add(shifted + line.substring(indent.length()));
			}
			state = JavaLineScanner.stateAfter(line, state);
		}
		return kept;
	}

	/**
	 * {@code body}, the copied body, run on to the end of its last line when only comments follow it
	 * there and one of them cannot merge (a tool directive): that comment acts on the line, which the
	 * do-while keeps, so it stays beside it.
	 */
	@CheckReturnValue
	@Nonnull
	private static TextSpan keptRegion(@Nonnull List<String> lines, @Nonnull TextSpan body) {
		final var end = body.end();
		final var line = lines.get(end.line());
		final var tail = new TextSpan(end, new TextPos(end.line(), line.length()));
		final var rest = line.substring(end.index());
		if (!JavaLineScanner.stripCommentsAndStrings(rest, LexerState.NONE).isBlank()
				|| JavaLineScanner.stateAfter(rest, LexerState.NONE).inMultilineLiteral()
				|| SpanComments.mergeable(SpanComments.inside(lines, tail, List.of())))
			return body;
		return new TextSpan(body.start(), tail.end());
	}

	/**
	 * The column the later lines of {@code body} are indented relative to: the indent of its first
	 * line when nothing but comments opened on that line comes before the body there, else that of
	 * the line {@code whileAst} starts, or the loop's own indent ({@link AstIndent#tabsFor}) when
	 * something comes before the {@code while} there too. A line that begins inside a block comment
	 * or text block is indented for that literal, not for the body.
	 */
	@CheckReturnValue
	private static int referenceColumn(
			@Nonnull List<String> lines, @Nonnull TextSpan body, @Nonnull DetailAST whileAst
	) {
		final var whileIndex = whileAst.getLineNo() - 1;
		final var whileLine = lines.get(whileIndex);
		final var whileColumn = LineText.charIndexOfColumn(whileLine, whileAst.getColumnNo());
		var state = LexerState.NONE;
		for (var i = whileIndex; i < body.start().line(); ++i)
			state = JavaLineScanner.stateAfter(i == whileIndex ? whileLine.substring(whileColumn) : lines.get(i), state);
		final var first = lines.get(body.start().line());
		if (!state.inMultilineLiteral()
				&& JavaLineScanner.stripCommentsAndStrings(first.substring(0, body.start().index()), LexerState.NONE).isBlank())
			return LineLength.tabExpandedLength(LineText.extractIndent(first));
		return whileLine.substring(0, whileColumn).isBlank()
				? LineLength.tabExpandedLength(LineText.extractIndent(whileLine))
				: AstIndent.tabsFor(whileAst) * LineLength.TAB_WIDTH;
	}

	/** The region a copied node's text comes from, so a comment written inside it travels with it. */
	@CheckReturnValue
	@Nullable
	private static TextSpan regionOf(@Nonnull List<String> lines, @Nonnull DetailAST node) {
		final var start = AstSpan.spanStart(lines, node);
		final var end = AstSpan.spanEnd(lines, node);
		return start == null || end == null ? null : new TextSpan(start, end);
	}

	/**
	 * The one comment carrying every comment in {@code span} outside the {@code kept} regions, an
	 * empty string when there is none, or null when one of them cannot merge.
	 */
	@CheckReturnValue
	@Nullable
	private static String relocatedAround(
			@Nonnull List<String> lines, @Nonnull TextSpan span, @Nonnull List<TextSpan> kept
	) {
		final var comments = new ArrayList<String>();
		for (var gap : AstSpan.gaps(span, kept))
			comments.addAll(SpanComments.inside(lines, gap, List.of()));
		return SpanComments.mergeable(comments) ? SpanComments.merge(comments) : null;
	}

	/**
	 * The edit collapsing {@code target} into a do-while, or a skip when the fold would lose text.
	 * The body's terminating semicolon is its sibling rather than its child, braced or not, so it is
	 * picked up explicitly to keep the emitted statement complete.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt rewrite(@Nonnull List<String> lines, @Nonnull DoWhileTarget target) {
		final var semi = target.bodyStatement().getNextSibling();
		if (semi == null || semi.getType() != TokenTypes.SEMI)
			return new SkipResult(SkipMessages.PREFER_DO_WHILE_SKIP_NO_TERMINATOR);

		final var start = AstSpan.spanStart(lines, target.precedingStatement());
		final var end = AstSpan.spanEnd(lines, target.whileAst());
		if (AstSpan.outOfBounds(lines, start, end))
			return new SkipResult(SkipMessages.FIX_BOUNDS);
		final var span = AstSpan.extendedOverTrailingComment(lines, start, end);
		final var bodyRegion = regionOf(lines, target.bodyStatement());
		final var conditionRegion = regionOf(lines, target.condition());
		final var bodyEnd = AstSpan.spanEnd(lines, semi);
		if (bodyRegion == null || conditionRegion == null || bodyEnd == null)
			return new SkipResult(SkipMessages.FIX_BOUNDS);
		// the copy runs past the terminator, so the region it is copied from has to reach there too:
		// a comment between the body's last token and its `;` travels with the copy, and relocating
		// it as well would emit it twice
		final var copiedBody = new TextSpan(bodyRegion.start(), bodyEnd);
		final var condition = AstSpan.sliceSpan(lines, conditionRegion.start(), conditionRegion.end());
		if (condition == null)
			return new SkipResult(SkipMessages.PREFER_DO_WHILE_SKIP_UNSLICEABLE);

		final var edges = SpanEdges.of(
				lines, span.start().line(), span.start().index(), span.end().line(), span.end().index()
		);
		final var tabs = AstIndent.tabsFor(target.whileAst());
		final var indent = "\t".repeat(tabs);
		final var statement = new ArrayList<String>();
		if (copiedBody.start().line() != copiedBody.end().line()) {
			final var kept = keptRegion(lines, copiedBody);
			final var relocated = relocatedAround(lines, span, List.of(conditionRegion, kept));
			if (relocated == null)
				return new SkipResult(SkipMessages.FIX_UNMERGEABLE_COMMENT);
			if (!relocated.isEmpty())
				statement.add(indent + relocated);
			statement.add(indent + "do {");
			statement.addAll(keptLines(lines, kept, tabs + 1, referenceColumn(lines, kept, target.whileAst())));
			statement.add(indent + "} while (" + condition + ");" + edges.suffix());
		}
		else {
			final var relocated = SpanComments.relocate(lines, span, List.of(conditionRegion, copiedBody));
			if (relocated == null)
				return new SkipResult(SkipMessages.FIX_UNMERGEABLE_COMMENT);
			final var comment = edges.appendableComment(relocated);
			// a suffix opening a literal takes nothing after it, so the displaced comment goes above
			if (!comment.equals(relocated))
				statement.add(indent + relocated);
			final var body = lines.get(copiedBody.start().line())
					.substring(copiedBody.start().index(), copiedBody.end().index());
			if (ControlFlowBracesCheck.determineTier(target.bodyStatement()) == TIER_2)
				statement.add(indent + "do " + body);
			else {
				statement.add(indent + "do");
				statement.add(indent + '\t' + body);
			}
			statement.add(indent + "while (" + condition + ");" + edges.suffix() + (comment.isEmpty() ? "" : ' ' + comment));
		}

		return new FixResult(span.start().line(), span.end().line(), emitted(edges, indent, statement));
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var target = FixerAst.locate(lines, lineIndex, column, PreferDoWhileCheck::targetAt);
		return target == null ? FixerAst.noTarget(lines, lineIndex, column) : rewrite(lines, target);
	}
}