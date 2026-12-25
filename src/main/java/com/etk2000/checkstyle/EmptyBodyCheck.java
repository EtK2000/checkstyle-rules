package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that flags empty if/else-if/else bodies (error),
 * empty while/for/do-while bodies (warning, since spin-waits are a valid use case),
 * empty static/instance initializer blocks (error, no valid use case), and stray
 * empty statements (error).
 *
 * <p>A clause body written as a bare {@code ;} is accepted when a comment sits on the
 * semicolon's own line: the semicolon is load-bearing (the clause cannot be written
 * without it) and the comment is what marks the no-op deliberate. A braced empty body
 * gets no such escape, since {@code ;} plus a comment is the sanctioned form; neither
 * does a stray {@code ;}, which is not a clause body, so it can simply go while any
 * comment on its line stays.
 *
 * @see InfiniteEmptyLoopCheck for infinite empty loops at error severity
 */
public class EmptyBodyCheck extends AbstractAstCheck {
	/** What evaluating an operand of a given static type may run: an unboxing, or a {@code toString}. */
	private enum OperandKind {
		PRIMITIVE,
		REFERENCE,
		STRING,
		UNPROVEN
	}

	/** Operators that unbox each operand and produce a primitive. */
	private static final Set<Integer> UNBOXING_OPERATORS = Set.of(
			TokenTypes.BAND,
			TokenTypes.BNOT,
			TokenTypes.BOR,
			TokenTypes.BSR,
			TokenTypes.BXOR,
			TokenTypes.DIV,
			TokenTypes.GE,
			TokenTypes.GT,
			TokenTypes.LAND,
			TokenTypes.LE,
			TokenTypes.LNOT,
			TokenTypes.LOR,
			TokenTypes.LT,
			TokenTypes.MINUS,
			TokenTypes.MOD,
			TokenTypes.SL,
			TokenTypes.SR,
			TokenTypes.STAR,
			TokenTypes.UNARY_MINUS,
			TokenTypes.UNARY_PLUS
	);
	private static final String MSG_DO = "empty.do";
	private static final String MSG_ELSE = "empty.else";
	private static final String MSG_FOR = "empty.for";
	private static final String MSG_IF = "empty.if";
	private static final String MSG_INSTANCE_INIT = "empty.instance.init";
	private static final String MSG_SEMI = "empty.semi";
	private static final String MSG_STATIC_INIT = "empty.static.init";
	private static final String MSG_WHILE = "empty.while";

	/**
	 * Whether an {@code ==} or {@code !=} between operands of kinds {@code left} and {@code right} can throw:
	 * when it unboxes one side to compare it with a primitive, or when a side is unproven. One against
	 * {@code null}, or between two references, compares references and unboxes neither.
	 */
	@CheckReturnValue
	private static boolean comparisonMayThrow(
			@Nullable DetailAST leftNode,
			@Nonnull OperandKind left,
			@Nullable DetailAST rightNode,
			@Nonnull OperandKind right
	) {
		if (leftNode != null && leftNode.getType() == TokenTypes.LITERAL_NULL
				|| rightNode != null && rightNode.getType() == TokenTypes.LITERAL_NULL)
			return false;
		return left == OperandKind.UNPROVEN || right == OperandKind.UNPROVEN
				|| (left == OperandKind.PRIMITIVE) != (right == OperandKind.PRIMITIVE);
	}

	/**
	 * Whether a {@code +} between operands of kinds {@code left} and {@code right} can throw. A
	 * concatenation calls {@code toString} on any side that is neither a {@code String} nor a primitive,
	 * and an addition unboxes both sides, so either is safe only on those kinds.
	 */
	@CheckReturnValue
	private static boolean concatenationMayThrow(@Nonnull OperandKind left, @Nonnull OperandKind right) {
		if (left != OperandKind.STRING && right != OperandKind.STRING)
			return left != OperandKind.PRIMITIVE || right != OperandKind.PRIMITIVE;
		return left == OperandKind.REFERENCE || left == OperandKind.UNPROVEN
				|| right == OperandKind.REFERENCE || right == OperandKind.UNPROVEN;
	}

	/**
	 * Whether {@code emptyStat}'s parent needs a statement there, so the {@code ;}
	 * cannot simply be deleted. {@code LABELED_STAT} qualifies on the same test
	 * ({@code label:} alone does not parse) but is not one of the clause forms the
	 * style rule covers, so it is left alone entirely rather than reported.
	 */
	@CheckReturnValue
	public static boolean isRequiredClauseBody(@Nonnull DetailAST emptyStat) {
		final var parent = emptyStat.getParent();
		return parent != null && switch (parent.getType()) {
			case TokenTypes.LABELED_STAT, TokenTypes.LITERAL_DO, TokenTypes.LITERAL_ELSE,
			     TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_IF, TokenTypes.LITERAL_WHILE -> true;
			default -> false;
		};
	}

	/**
	 * What evaluating {@code expression} produces, as far as {@code types} proves it. Every operator but
	 * {@code +} yields a primitive whatever it reads, and {@code +} yields a {@code String} once either side
	 * is one. An assignment or an increment yields the type of what it writes.
	 */
	@CheckReturnValue
	@Nonnull
	private static OperandKind kindOf(@Nullable DetailAST expression, @Nonnull ProvenTypes types) {
		final var value = AstQuery.unwrapParensAndExpr(expression);
		if (value == null)
			return OperandKind.UNPROVEN;
		final var type = value.getType();
		if (UNBOXING_OPERATORS.contains(type) || type == TokenTypes.EQUAL || type == TokenTypes.NOT_EQUAL
				|| type == TokenTypes.LITERAL_INSTANCEOF)
			return OperandKind.PRIMITIVE;
		if (type == TokenTypes.LITERAL_NULL || type == TokenTypes.LITERAL_NEW
				|| type == TokenTypes.DOT && value.getLastChild().getType() == TokenTypes.LITERAL_NEW)
			return OperandKind.REFERENCE;
		if (type == TokenTypes.PLUS) {
			final var left = kindOf(value.getFirstChild(), types);
			final var right = kindOf(AstQuery.unwrapParensAndExprFromEnd(value.getLastChild()), types);
			if (left == OperandKind.STRING || right == OperandKind.STRING)
				return OperandKind.STRING;
			return left == OperandKind.UNPROVEN || right == OperandKind.UNPROVEN
					? OperandKind.UNPROVEN
					: OperandKind.PRIMITIVE;
		}
		final var written = AstQuery.isAssignmentOperator(type) || type == TokenTypes.DEC || type == TokenTypes.INC
				|| type == TokenTypes.POST_DEC || type == TokenTypes.POST_INC;
		return kindOfKey(types.keyOf(written ? value.getFirstChild() : value));
	}

	/**
	 * The kind of a value whose type is {@code key}. A type variable may stand for a box, and an unproven
	 * type for anything.
	 */
	@CheckReturnValue
	@Nonnull
	private static OperandKind kindOfKey(@Nullable String key) {
		if (key == null || ReflectionUtil.UNKNOWN_TYPE_KEY.equals(key) || key.startsWith("'"))
			return OperandKind.UNPROVEN;
		if (ProvenTypes.isPrimitive(key))
			return OperandKind.PRIMITIVE;
		return ProvenTypes.STRING_FQCN.equals(key) ? OperandKind.STRING : OperandKind.REFERENCE;
	}

	/**
	 * Whether evaluating {@code condition} can throw through its operands' types, which only resolving them
	 * shows: an operand that may be a null box where it is unboxed (the condition itself, or an operand of
	 * an arithmetic, comparison, logical, bitwise or shift operator, or of an {@code ==} against a
	 * primitive), or a string concatenation calling {@code toString} on an operand that is neither a
	 * {@code String} nor a primitive. An operand whose type is not proven may be either, so it counts. Nothing
	 * under a node {@code keptWhole} accepts is read, since that node is kept and throws as it did.
	 */
	@CheckReturnValue
	public static boolean mayThrowThroughTypes(@Nonnull DetailAST condition, @Nonnull Predicate<DetailAST> keptWhole) {
		final var types = ProvenTypes.forFileOf(condition);
		if (kindOf(condition, types) != OperandKind.PRIMITIVE)
			return true;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(condition);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node != condition && keptWhole.test(node))
				continue;
			final var type = node.getType();
			if (UNBOXING_OPERATORS.contains(type)) {
				for (var operand = node.getFirstChild(); operand != null; operand = operand.getNextSibling()) {
					if (operand.getType() != TokenTypes.LPAREN && operand.getType() != TokenTypes.RPAREN
							&& kindOf(operand, types) != OperandKind.PRIMITIVE)
						return true;
				}
			}
			else if (type == TokenTypes.PLUS || type == TokenTypes.EQUAL || type == TokenTypes.NOT_EQUAL) {
				final var leftNode = AstQuery.unwrapParensAndExpr(node.getFirstChild());
				final var rightNode = AstQuery.unwrapParensAndExprFromEnd(node.getLastChild());
				final var left = kindOf(leftNode, types);
				final var right = kindOf(rightNode, types);
				if (type == TokenTypes.PLUS ? concatenationMayThrow(left, right) : comparisonMayThrow(leftNode, left, rightNode, right))
					return true;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.EMPTY_STAT,
				TokenTypes.INSTANCE_INIT,
				TokenTypes.LITERAL_DO,
				TokenTypes.LITERAL_FOR,
				TokenTypes.LITERAL_IF,
				TokenTypes.LITERAL_WHILE,
				TokenTypes.STATIC_INIT
		};
	}

	@Nonnull
	@Override
	public int[] getRequiredTokens() {
		return new int[0];
	}

	/**
	 * Whether {@code body} is a bare {@code ;} sharing its physical line with a comment.
	 * Read off {@link com.puppycrawl.tools.checkstyle.api.FileContents}, which the lexer
	 * populates for every check: a trailing comment attaches forward in the AST, becoming
	 * a sibling of whatever follows the statement, so no comment-bearing tree can answer
	 * this.
	 */
	@CheckReturnValue
	private boolean isAnnotatedEmptyStatement(@Nonnull DetailAST body) {
		if (body.getType() != TokenTypes.EMPTY_STAT)
			return false;
		final var line = body.getLineNo();
		// the end column is the line's own length rather than an open bound: the
		// intersection test folds (line, column) into one number keyed on
		// Integer.MAX_VALUE, so an open bound would reach column 0 of the next line
		// and match a comment that merely follows the statement
		return getFileContents().hasIntersectionWithComment(line, 0, line, getLine(line - 1).length());
	}

	private void visitDo(@Nonnull DetailAST ast) {
		final var body = ast.getFirstChild();
		if (body != null && AstQuery.isEmptyBody(body) && !isAnnotatedEmptyStatement(body))
			logWarning(ast, MSG_DO);
	}

	private void visitEmptyStat(@Nonnull DetailAST ast) {
		if (!isRequiredClauseBody(ast))
			log(ast, MSG_SEMI);
	}

	private void visitIf(@Nonnull DetailAST ast) {
		final var thenBody = ast.findFirstToken(TokenTypes.SLIST);
		if (thenBody != null && AstQuery.isEmptyBody(thenBody))
			log(ast, MSG_IF);
		else if (thenBody == null) {
			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.EMPTY_STAT) {
					if (!isAnnotatedEmptyStatement(child))
						log(ast, MSG_IF);
					break;
				}
			}
		}

		final var elseAst = ast.findFirstToken(TokenTypes.LITERAL_ELSE);
		if (elseAst == null)
			return;

		final var elseBody = elseAst.getFirstChild();
		if (elseBody != null && AstQuery.isEmptyBody(elseBody) && !isAnnotatedEmptyStatement(elseBody))
			log(elseAst, MSG_ELSE);
	}

	private void visitInitializer(@Nonnull DetailAST ast, @Nonnull String msgKey) {
		final var slist = ast.findFirstToken(TokenTypes.SLIST);
		if (slist != null && AstQuery.isEmptyBody(slist))
			log(ast, msgKey);
	}

	private void visitLoop(@Nonnull DetailAST ast, @Nonnull String msgKey) {
		final var rparen = ast.findFirstToken(TokenTypes.RPAREN);
		if (rparen == null)
			return;
		final var body = rparen.getNextSibling();
		if (body != null && AstQuery.isEmptyBody(body) && !isAnnotatedEmptyStatement(body))
			logWarning(ast, msgKey);
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		switch (ast.getType()) {
			case TokenTypes.EMPTY_STAT -> visitEmptyStat(ast);
			case TokenTypes.INSTANCE_INIT -> visitInitializer(ast, MSG_INSTANCE_INIT);
			case TokenTypes.LITERAL_DO -> visitDo(ast);
			case TokenTypes.LITERAL_FOR -> visitLoop(ast, MSG_FOR);
			case TokenTypes.LITERAL_IF -> visitIf(ast);
			case TokenTypes.LITERAL_WHILE -> visitLoop(ast, MSG_WHILE);
			case TokenTypes.STATIC_INIT -> visitInitializer(ast, MSG_STATIC_INIT);
		}
	}
}