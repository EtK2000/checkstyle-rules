package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.ast.AstIndent;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Splits a line Checkstyle's {@code OneStatementPerLine} reports. The check reports a {@code ;} whose
 * statement starts on the line the previous {@code ;} ended, so the line breaks just ahead of the
 * statement that follows that previous {@code ;}, and whatever trails the previous statement (a
 * comment) stays with it. A block opened on that line around the split is expanded instead of being
 * cut in half, so its braces each end up on a line of their own.
 */
class OneStatementPerLineFixer implements CheckstyleFixer {
	/**
	 * A line break inserted ahead of {@code token}, whose line then starts with {@code tabs} tabs.
	 *
	 * @param shift how many tabs deeper than the tree places it the brace of the block this break
	 *              expands is written, when that brace opens its line (a GNU-style brace), else 0
	 */
	private record Break(@Nonnull DetailAST token, @Nonnull TextPos at, int shift, int tabs) {}

	/** The reported {@code ;} and the {@code ;} the check saw just before it. */
	private record Statements(@Nonnull DetailAST previous, @Nonnull DetailAST reported) {}

	/** Adds a break ahead of {@code token} unless only whitespace precedes it on its line. */
	private static void addBreak(
			@Nonnull List<String> lines, @Nonnull List<Break> breaks, @Nonnull DetailAST token, int tabs
	) {
		addBreak(lines, breaks, token, 0, tabs);
	}

	private static void addBreak(
			@Nonnull List<String> lines, @Nonnull List<Break> breaks, @Nonnull DetailAST token, int shift, int tabs
	) {
		final var at = AstSpan.tokenStart(lines, token);
		if (at != null && !lines.get(at.line()).substring(0, at.index()).isBlank())
			breaks.add(new Break(token, at, shift, tabs));
	}

	/**
	 * Adds the breaks that put {@code statements}' reported statement on a line of its own, or none
	 * when it already starts on a line other than the previous statement's, which is the check's own
	 * test: a fix earlier in the pass may already have moved it.
	 */
	private static void addBreaks(
			@Nonnull List<String> lines, @Nonnull List<Break> breaks, @Nonnull Statements statements
	) {
		final var previous = statements.previous();
		final var reported = statements.reported();
		final var current = reported.getPreviousSibling() == null ? reported : reported.getPreviousSibling();
		if (current.getLineNo() != previous.getLineNo())
			return;

		final Set<DetailAST> previousAncestors = Collections.newSetFromMap(new IdentityHashMap<>());
		for (var node = previous; node != null; node = node.getParent())
			previousAncestors.add(node);
		var common = reported;
		while (!previousAncestors.contains(common))
			common = common.getParent();

		// the `;` ending a declaration of several variables sits under its first one, so the check
		// visits it ahead of a `;` written inside a later initializer (an anonymous class body). The
		// reported statement then lies inside the declaration, and the blocks around it are what share
		// the line with the declaration
		if (isAfter(previous, reported)) {
			expandBlocksAround(lines, breaks, reported, common);
			return;
		}

		var previousBranch = previous;
		while (previousBranch.getParent() != common)
			previousBranch = previousBranch.getParent();
		// a declaration of several variables continues past the sibling holding its `;`
		var nextStatement = previousBranch.getNextSibling();
		while (nextStatement != reported && !isAfter(AstSpan.startToken(nextStatement), previous))
			nextStatement = nextStatement.getNextSibling();
		// the reported statement encloses the previous one (a one-line anonymous class or switch
		// ending a declaration), so no statement starts between them and the blocks around the
		// previous one are what put both on the line
		if (nextStatement == reported) {
			expandBlocksAround(lines, breaks, previous, common);
			return;
		}

		for (var block = previous.getParent(); block != null; block = block.getParent()) {
			final var close = closeBrace(block);
			final var open = close == null ? null : openBrace(block);
			if (open == null)
				continue;
			final var belowCommon = isBelow(block, common);
			// a block closed between the two statements stays whole on the line
			if (open.getLineNo() == previous.getLineNo() && !belowCommon)
				expand(lines, breaks, block, open, close);
			// a block opened on an earlier line closes on this one: its brace leaves the previous
			// statement's line
			else if (open.getLineNo() != previous.getLineNo() && belowCommon)
				addBreak(lines, breaks, close, AstIndent.tabsFor(close));
		}
		// a try's block opens on the line its resources end, so it is expanded where it is
		if (previousBranch.getType() == TokenTypes.RESOURCE_SPECIFICATION)
			expandBlocksAround(lines, breaks, reported, common);
		else
			addBreak(lines, breaks, AstSpan.startToken(nextStatement), AstIndent.tabsFor(nextStatement));
	}

	/** The brace closing {@code node}, or null when {@code node} is not a braced block. */
	@CheckReturnValue
	@Nullable
	private static DetailAST closeBrace(@Nonnull DetailAST node) {
		final var last = node.getLastChild();
		return last != null && last.getType() == TokenTypes.RCURLY ? last : null;
	}

	/**
	 * Whether {@code doWhile} is a do-while's {@code while} following a braced body whose closing
	 * brace also gets a break: the {@code while} then stays cuddled with that brace.
	 */
	@CheckReturnValue
	private static boolean cuddlesWithBrokenBrace(@Nonnull DetailAST doWhile, @Nonnull List<Break> breaks) {
		if (doWhile.getType() != TokenTypes.DO_WHILE)
			return false;
		final var body = doWhile.getPreviousSibling();
		final var close = body == null ? null : closeBrace(body);
		return close != null && breaks.stream().anyMatch(other -> other.token() == close);
	}

	/**
	 * The breaks that expand {@code block}: one after its opening brace and one ahead of its closing
	 * brace.
	 */
	private static void expand(
			@Nonnull List<String> lines,
			@Nonnull List<Break> breaks,
			@Nonnull DetailAST block,
			@Nonnull DetailAST open,
			@Nonnull DetailAST close
	) {
		var shift = 0;
		final var openAt = AstSpan.tokenStart(lines, open);
		if (openAt != null && lines.get(openAt.line()).substring(0, openAt.index()).isBlank()) {
			final var line = lines.get(openAt.line());
			var written = 0;
			while (written < line.length() && line.charAt(written) == '\t')
				++written;
			shift = written - AstIndent.tabsFor(block);
		}
		final var first = open == block ? block.getFirstChild() : open.getNextSibling();
		if (first != null && first != close)
			addBreak(lines, breaks, AstSpan.startToken(first), shift, AstIndent.tabsFor(first));
		// a switch's cases are not statements the check reports, but an expanded switch gives each its
		// own line all the same
		if (block.getType() == TokenTypes.LITERAL_SWITCH) {
			for (var label = first == null ? null : first.getNextSibling(); label != null && label != close; label = label.getNextSibling())
				addBreak(lines, breaks, AstSpan.startToken(label), shift, AstIndent.tabsFor(label));
		}
		addBreak(lines, breaks, close, shift, AstIndent.tabsFor(close));
	}

	/** Expands every block holding {@code inner} below {@code common} that opens on {@code inner}'s line. */
	private static void expandBlocksAround(
			@Nonnull List<String> lines, @Nonnull List<Break> breaks, @Nonnull DetailAST inner, @Nonnull DetailAST common
	) {
		for (var block = inner.getParent(); block != null && block != common; block = block.getParent()) {
			final var close = closeBrace(block);
			final var open = close == null ? null : openBrace(block);
			if (open != null && open.getLineNo() == inner.getLineNo())
				expand(lines, breaks, block, open, close);
		}
	}

	/** Whether {@code first} is written after {@code second}. */
	@CheckReturnValue
	private static boolean isAfter(@Nonnull DetailAST first, @Nonnull DetailAST second) {
		return first.getLineNo() > second.getLineNo()
				|| first.getLineNo() == second.getLineNo() && first.getColumnNo() > second.getColumnNo();
	}

	/** Whether {@code node} is a strict descendant of {@code ancestor}. */
	@CheckReturnValue
	private static boolean isBelow(@Nonnull DetailAST node, @Nonnull DetailAST ancestor) {
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			if (parent == ancestor)
				return true;
		}
		return false;
	}

	/** The next node after {@code node} in a preorder walk of the tree, or null past the last one. */
	@CheckReturnValue
	@Nullable
	private static DetailAST nextInPreorder(@Nonnull DetailAST node) {
		if (node.getFirstChild() != null)
			return node.getFirstChild();

		var current = node;
		while (current != null && current.getNextSibling() == null)
			current = current.getParent();
		return current == null ? null : current.getNextSibling();
	}

	/** The brace opening {@code block}, which for a statement block is the block itself. */
	@CheckReturnValue
	@Nullable
	private static DetailAST openBrace(@Nonnull DetailAST block) {
		return block.getType() == TokenTypes.SLIST ? block : block.findFirstToken(TokenTypes.LCURLY);
	}

	/**
	 * The other statements the check reported whose previous statement ends on the line
	 * {@code target}'s does, so one fix splits that whole line: the pipeline holds back every other
	 * event on a line a multi-line fix rewrote, and leaving them to later passes costs one pass each.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Statements> reportedOnSameLine(@Nonnull List<String> lines, @Nonnull Statements target) {
		var root = target.reported();
		while (root.getParent() != null)
			root = root.getParent();
		final var group = new ArrayList<Statements>();
		DetailAST previous = null;
		for (var node = root; node != null; node = nextInPreorder(node)) {
			if (node.getType() != TokenTypes.SEMI)
				continue;
			if (previous != null && node != target.reported()
					&& previous.getLineNo() == target.previous().getLineNo()) {
				final var at = AstSpan.tokenStart(lines, node);
				if (at != null && FixContext.isReportedPosition(at.line(), at.index()))
					group.add(new Statements(previous, node));
			}
			previous = node;
		}
		return group;
	}

	/**
	 * Splits each line holding a break at its breaks, from {@code breaks}' first line to its last.
	 * The text ahead of a break keeps its line without the whitespace before the break, and the text
	 * from the break on starts the next line at the break's indentation. A line opening with a brace
	 * whose own indentation is off from where the tree puts it (a GNU-style brace) shifts every piece
	 * split off it by the same amount, so the fixer that later moves that brace shifts them back.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixResult split(@Nonnull List<String> lines, @Nonnull List<Break> breaks) {
		breaks.sort(Comparator.comparingInt((Break b) -> b.at().line()).thenComparingInt(b -> b.at().index()));
		final var firstLine = breaks.getFirst().at().line();
		final var lastLine = breaks.getLast().at().line();
		final var replacement = new ArrayList<String>();
		var next = 0;
		for (var lineIndex = firstLine; lineIndex <= lastLine; ++lineIndex) {
			final var line = lines.get(lineIndex);
			var shift = 0;
			for (var lineBreak : breaks) {
				if (lineBreak.at().line() == lineIndex && lineBreak.shift() != 0)
					shift = lineBreak.shift();
			}
			var from = 0;
			var tabs = -1;
			for (; next < breaks.size() && breaks.get(next).at().line() == lineIndex; ++next) {
				final var lineBreak = breaks.get(next);
				if (lineBreak.at().index() == from)
					continue;
				final var piece = line.substring(from, lineBreak.at().index()).stripTrailing();
				replacement.add(tabs < 0 ? piece : "\t".repeat(tabs) + piece);
				from = lineBreak.at().index();
				tabs = Math.max(0, lineBreak.tabs() + shift);
			}
			replacement.add(tabs < 0 ? line : "\t".repeat(tabs) + line.substring(from));
		}
		return new FixResult(firstLine, lastLine, replacement);
	}

	/**
	 * The {@code ;} at {@code (line, column)} and the {@code ;} before it in the order the check
	 * visits them, or null when no {@code ;} with one before it sits there.
	 */
	@CheckReturnValue
	@Nullable
	private static Statements statementsAt(@Nonnull DetailAST root, int line, int column) {
		DetailAST previous = null;
		for (var node = root; node != null; node = nextInPreorder(node)) {
			if (node.getType() != TokenTypes.SEMI)
				continue;
			if (node.getLineNo() - 1 == line && node.getColumnNo() == column)
				return previous == null ? null : new Statements(previous, node);
			previous = node;
		}
		return null;
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var target = FixerAst.locate(lines, lineIndex, column, OneStatementPerLineFixer::statementsAt);
		if (target == null)
			return FixerAst.noTarget(lines, lineIndex, column);

		final var breaks = new ArrayList<Break>();
		addBreaks(lines, breaks, target);
		if (breaks.isEmpty())
			return FixerAst.noTarget(lines, lineIndex, column);

		for (var other : reportedOnSameLine(lines, target))
			addBreaks(lines, breaks, other);
		// a do-while's `while` stays cuddled with the brace closing its body
		final var cuddled =
				breaks.stream().filter(lineBreak -> cuddlesWithBrokenBrace(lineBreak.token(), breaks)).toList();
		breaks.removeAll(cuddled);
		return split(lines, breaks);
	}
}