package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Checkstyle check that flags explicit infinite loops with empty bodies:
 * {@code for(;;);}, {@code while(true);}, and {@code do; while(true);}.
 * These are almost certainly bugs (the program will hang).
 *
 * <p>This check must never opt into comment nodes. A guaranteed hang is a bug whatever comment
 * sits in the loop, and every node this check navigates by position breaks once comments are in
 * the tree. This deliberately diverges from {@code EmptyBodyCheck}, which does treat a comment on
 * a bare {@code ;} as marking the no-op intentional.
 */
public class InfiniteEmptyLoopCheck extends AbstractAstCheck {
	private static final Set<Integer> ITERATOR_TOKENS = Set.of(
			TokenTypes.ASSIGN,
			TokenTypes.BAND,
			TokenTypes.BAND_ASSIGN,
			TokenTypes.BNOT,
			TokenTypes.BOR,
			TokenTypes.BOR_ASSIGN,
			TokenTypes.BSR,
			TokenTypes.BSR_ASSIGN,
			TokenTypes.BXOR,
			TokenTypes.BXOR_ASSIGN,
			TokenTypes.CHAR_LITERAL,
			TokenTypes.COMMA,
			TokenTypes.DEC,
			TokenTypes.ELIST,
			TokenTypes.EXPR,
			TokenTypes.FOR_ITERATOR,
			TokenTypes.IDENT,
			TokenTypes.INC,
			TokenTypes.LITERAL_FALSE,
			TokenTypes.LITERAL_TRUE,
			TokenTypes.LNOT,
			TokenTypes.LPAREN,
			TokenTypes.MINUS,
			TokenTypes.MINUS_ASSIGN,
			TokenTypes.NUM_DOUBLE,
			TokenTypes.NUM_FLOAT,
			TokenTypes.NUM_INT,
			TokenTypes.NUM_LONG,
			TokenTypes.PLUS,
			TokenTypes.PLUS_ASSIGN,
			TokenTypes.POST_DEC,
			TokenTypes.POST_INC,
			TokenTypes.RPAREN,
			TokenTypes.SL,
			TokenTypes.SL_ASSIGN,
			TokenTypes.SR,
			TokenTypes.SR_ASSIGN,
			TokenTypes.STAR,
			TokenTypes.STAR_ASSIGN,
			TokenTypes.UNARY_MINUS,
			TokenTypes.UNARY_PLUS
	);
	private static final String MSG_DO = "empty.infinite.do";
	private static final String MSG_FOR = "empty.infinite.for";
	private static final String MSG_WHILE = "empty.infinite.while";

	/**
	 * Checks if a do-while has a {@code true} condition: {@code do ... while(true)}.
	 */
	@CheckReturnValue
	private static boolean isInfiniteDoWhile(@Nonnull DetailAST doAst) {
		final var rparen = doAst.findFirstToken(TokenTypes.RPAREN);
		if (rparen == null)
			return false;
		final var expr = rparen.getPreviousSibling();
		if (expr == null || expr.getType() != TokenTypes.EXPR)
			return false;
		final var child = expr.getFirstChild();
		return child != null && child.getType() == TokenTypes.LITERAL_TRUE;
	}

	/**
	 * Checks if a for loop is infinite: {@code for(;;)} or {@code for(;true;)}, with any init,
	 * since it runs once before the loop. An iterator only counts when nothing in it can throw
	 * out of the loop ({@link #ITERATOR_TOKENS}): a call, {@code new}, an array index or a
	 * division can, which ends the loop rather than hanging it.
	 */
	@CheckReturnValue
	private static boolean isInfiniteFor(@Nonnull DetailAST forAst) {
		final var cond = forAst.findFirstToken(TokenTypes.FOR_CONDITION);
		final var iter = forAst.findFirstToken(TokenTypes.FOR_ITERATOR);
		if (iter == null
				|| !AstQuery.collectMatching(iter, node -> !ITERATOR_TOKENS.contains(node.getType())).isEmpty())
			return false;
		if (cond == null)
			return false;
		if (cond.getChildCount() == 0)
			return true;
		final var expr = cond.getFirstChild();
		if (expr != null && expr.getType() == TokenTypes.EXPR) {
			final var child = expr.getFirstChild();
			return child != null && child.getType() == TokenTypes.LITERAL_TRUE;
		}
		return false;
	}

	/**
	 * Checks if a while loop has a {@code true} condition: {@code while(true)}.
	 */
	@CheckReturnValue
	private static boolean isInfiniteWhile(@Nonnull DetailAST whileAst) {
		final var expr = whileAst.findFirstToken(TokenTypes.EXPR);
		if (expr == null)
			return false;
		final var child = expr.getFirstChild();
		return child != null && child.getType() == TokenTypes.LITERAL_TRUE;
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.LITERAL_DO,
				TokenTypes.LITERAL_FOR,
				TokenTypes.LITERAL_WHILE
		};
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		switch (ast.getType()) {
			case TokenTypes.LITERAL_DO -> {
				final var body = ast.getFirstChild();
				if (body != null && AstQuery.isEmptyBody(body) && isInfiniteDoWhile(ast))
					log(ast, MSG_DO);
			}
			case TokenTypes.LITERAL_FOR -> {
				final var rparen = ast.findFirstToken(TokenTypes.RPAREN);
				if (rparen != null) {
					final var body = rparen.getNextSibling();
					if (body != null && AstQuery.isEmptyBody(body) && isInfiniteFor(ast))
						log(ast, MSG_FOR);
				}
			}
			case TokenTypes.LITERAL_WHILE -> {
				final var rparen = ast.findFirstToken(TokenTypes.RPAREN);
				if (rparen != null) {
					final var body = rparen.getNextSibling();
					if (body != null && AstQuery.isEmptyBody(body) && isInfiniteWhile(ast))
						log(ast, MSG_WHILE);
				}
			}
		}
	}
}