package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.ast.AstQuery;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

class FinalLocalVariableFixer implements CheckstyleFixer {
	/**
	 * The local variable declarator whose name the check reported at this position, or null when
	 * something else is there.
	 *
	 * <p>A field is refused rather than finalized: the check reports locals, so a declarator found
	 * under an {@code OBJBLOCK} means a sibling fix moved the text under the reported position.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST declaratorAt(@Nonnull DetailAST root, int line, int column) {
		final var name = AstQuery.findNodeAt(root, line, column, FinalLocalVariableFixer::isDeclaratorName);
		return name == null || name.getParent().getParent().getType() == TokenTypes.OBJBLOCK
				? null
				: name.getParent();
	}

	/**
	 * The declarators {@code declarator} shares its declaration with, itself included, in source
	 * order. {@code int x = 5, y = 6;} parses as two {@code VARIABLE_DEF} siblings joined by a
	 * {@code COMMA}, each carrying its own {@code MODIFIERS} and {@code TYPE} positioned on the one
	 * the source actually writes.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> declaratorRun(@Nonnull DetailAST declarator) {
		var first = declarator;
		for (var previous = first.getPreviousSibling();
				previous != null && previous.getType() == TokenTypes.COMMA
						&& previous.getPreviousSibling() != null
						&& previous.getPreviousSibling().getType() == TokenTypes.VARIABLE_DEF;
				previous = first.getPreviousSibling())
			first = previous.getPreviousSibling();

		final var run = new ArrayList<DetailAST>();
		for (var node = first; node != null && node.getType() == TokenTypes.VARIABLE_DEF; ) {
			run.add(node);
			final var comma = node.getNextSibling();
			node = comma != null && comma.getType() == TokenTypes.COMMA ? comma.getNextSibling() : null;
		}
		return run;
	}

	@CheckReturnValue
	private static boolean isDeclaratorName(@Nonnull DetailAST node) {
		return node.getType() == TokenTypes.IDENT
				&& node.getParent() != null
				&& node.getParent().getType() == TokenTypes.VARIABLE_DEF;
	}

	/**
	 * Whether the check reported the name of {@code declarator} too. {@code final} binds the whole
	 * declaration, so a run of declarators can only take it when every one of them is effectively
	 * final, and the check reports exactly the ones that are.
	 */
	@CheckReturnValue
	private static boolean isReported(@Nonnull List<String> lines, @Nonnull DetailAST declarator) {
		final var name = requireNonNull(declarator.findFirstToken(TokenTypes.IDENT));
		final var position = requireNonNull(AstSpan.tokenStart(lines, name));
		return FixContext.isReportedPosition(position.line(), position.index());
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var declarator = FixerAst.locate(lines, lineIndex, charColumn, FinalLocalVariableFixer::declaratorAt);
		if (declarator == null) {
			return new SkipResult(FixerAst.parseOrNull(lines) == null
					? SkipMessages.FINAL_LOCAL_SKIP_UNPARSEABLE
					: SkipMessages.FINAL_LOCAL_SKIP_STALE
			);
		}

		final var run = declaratorRun(declarator);
		if (run.size() > 1) {
			for (var sibling : run) {
				if (!isReported(lines, sibling))
					return new SkipResult(SkipMessages.FINAL_LOCAL_MULTI_VAR);
			}
		}

		if (AstQuery.hasModifier(declarator, TokenTypes.FINAL))
			return new SkipResult(SkipMessages.FINAL_LOCAL_ALREADY_FINAL);

		// the declaration's own first type token, not the reported name's line: a type spanning
		// lines puts the name's line in the middle of the type, and a statement sharing the line
		// puts the declaration past it. The TYPE node rather than the declarator keeps `final`
		// after any annotation, where the modifier belongs
		final var type = requireNonNull(declarator.findFirstToken(TokenTypes.TYPE));
		final var start = requireNonNull(AstSpan.spanStart(lines, type));
		final var line = lines.get(start.line());
		final var fixed = line.substring(0, start.index()) + "final " + line.substring(start.index());
		return new FixResult(start.line(), start.line(), List.of(fixed));
	}
}