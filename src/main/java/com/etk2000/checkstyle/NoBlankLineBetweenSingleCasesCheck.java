package com.etk2000.checkstyle;

import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.BitSet;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Checkstyle check that flags blank lines between consecutive single-line switch cases
 * (case + one statement like return/throw/yield).
 *
 * <p>Covers both switch syntaxes: a traditional {@code case X:} group spanning the
 * label line plus its statement line, and an arrow case ({@code case X -> ...}) that
 * fits on one line.
 */
public class NoBlankLineBetweenSingleCasesCheck extends AbstractAstCheck {
	private static final String MSG_BRACED = "no.blank.line.after.braced.case";
	private static final String MSG_KEY = "no.blank.line.between.single.cases";

	@CheckReturnValue
	private static boolean isBracedCase(@Nonnull DetailAST caseNode) {
		final var slist = caseNode.findFirstToken(TokenTypes.SLIST);
		if (slist == null)
			return false;
		// an arrow case's own body block is that SLIST; a colon group's statements
		// already live in one, so its block is a second SLIST nested inside
		if (caseNode.getType() == TokenTypes.SWITCH_RULE)
			return true;
		for (var child = slist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.SLIST)
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isCaseNode(@Nonnull DetailAST node) {
		return node.getType() == TokenTypes.CASE_GROUP || node.getType() == TokenTypes.SWITCH_RULE;
	}

	@CheckReturnValue
	private static boolean isSingleLineCase(@Nonnull DetailAST caseNode) {
		final var startLine = caseNode.getLineNo();
		final var endLine = AstQuery.lastLine(caseNode);

		// a braced body is excluded because its closing brace already separates it
		// from the next case
		if (caseNode.getType() == TokenTypes.SWITCH_RULE)
			return endLine == startLine && !isBracedCase(caseNode);

		if (endLine - startLine != 1)
			return false;

		final var slist = caseNode.findFirstToken(TokenTypes.SLIST);
		if (slist == null) {
			for (var child = caseNode.getFirstChild(); child != null; child = child.getNextSibling()) {
				switch (child.getType()) {
					case TokenTypes.LITERAL_CASE, TokenTypes.LITERAL_DEFAULT -> {}
					case TokenTypes.LITERAL_RETURN, TokenTypes.LITERAL_THROW,
					     TokenTypes.LITERAL_YIELD -> {
						return true;
					}
					default -> {
						return false;
					}
				}
			}
			return false;
		}

		for (var child = slist.getFirstChild(); child != null; child = child.getNextSibling()) {
			switch (child.getType()) {
				case TokenTypes.LITERAL_RETURN, TokenTypes.LITERAL_THROW,
				     TokenTypes.LITERAL_YIELD -> {
					return true;
				}
				case TokenTypes.RCURLY, TokenTypes.SEMI -> {}
				default -> {
					return false;
				}
			}
		}
		return false;
	}

	/**
	 * Marks the 0-based indices of {@code lines} that are blank and begin outside a
	 * block comment or text block. A blank line inside one is part of its text, so
	 * counting it as separation would report a gap that only rewriting that text
	 * could close.
	 */
	@CheckReturnValue
	@Nonnull
	public static BitSet separatorBlankLines(@Nonnull List<String> lines) {
		return separatorBlankLines(lines, 0, lines.size(), LexerState.NONE);
	}

	/**
	 * {@link #separatorBlankLines(List)} over lines {@code [from, to)} only, for a caller that
	 * already knows the {@code entry} state line {@code from} begins in. Bits keep the indices of
	 * {@code lines}.
	 */
	@CheckReturnValue
	@Nonnull
	public static BitSet separatorBlankLines(@Nonnull List<String> lines, int from, int to, @Nonnull LexerState entry) {
		final var separators = new BitSet(to);
		var state = entry;
		for (var i = from; i < to; ++i) {
			final var line = lines.get(i);
			if (!state.inMultilineLiteral() && line.isBlank())
				separators.set(i);
			state = JavaLineScanner.stateAfter(line, state);
		}
		return separators;
	}

	@Nonnull
	private BitSet separatorBlankLines = new BitSet();

	@Override
	public void beginTree(@Nonnull DetailAST rootAst) {
		separatorBlankLines = separatorBlankLines(List.of(getLines()));
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.LITERAL_SWITCH};
	}

	/**
	 * Whether a {@linkplain #separatorBlankLines separator blank line} sits strictly
	 * between 1-based lines {@code prevEnd} and {@code currStart}.
	 */
	@CheckReturnValue
	private boolean hasBlankLineBetween(int prevEnd, int currStart) {
		final var next = separatorBlankLines.nextSetBit(prevEnd);
		return next >= 0 && next < currStart - 1;
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		DetailAST prevCase = null;
		var prevBraced = false;
		DetailAST prevSingleCase = null;

		for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (!isCaseNode(child)) {
				prevCase = null;
				prevBraced = false;
				prevSingleCase = null;
				continue;
			}

			if (prevBraced && prevCase != null
					&& hasBlankLineBetween(AstQuery.lastLine(prevCase), child.getLineNo()))
				log(child, MSG_BRACED);

			if (isSingleLineCase(child)) {
				if (prevSingleCase != null
						&& hasBlankLineBetween(AstQuery.lastLine(prevSingleCase), child.getLineNo()))
					log(child, MSG_KEY);
				prevSingleCase = child;
			}
			else
				prevSingleCase = null;

			prevBraced = isBracedCase(child);
			prevCase = child;
		}
	}
}