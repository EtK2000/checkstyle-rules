package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ReflectionUtil.UNKNOWN_TYPE_KEY;

import com.etk2000.checkstyle.ast.AstDisplay;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that flags if-else chains whose condition is an equality
 * comparison ({@code X == Y} or {@code X != Y}) and whose branches each use
 * one of the equality operands. Inside the true branch of {@code ==} (or false
 * branch of {@code !=}), X and Y are interchangeable, so the if-else collapses
 * to a single statement.
 *
 * <p>For {@code ==}, the surviving value is the else-branch value; for
 * {@code !=}, the surviving value is the then-branch value.
 *
 * <p>Examples that fire:
 * <ul>
 *     <li>{@code if (a == b) r = a; else r = b;} -> {@code r = b;}</li>
 *     <li>{@code if (a == b) return a; else return b;} -> {@code return b;}</li>
 *     <li>{@code if (a == b) return a; return b;} -> {@code return b;}</li>
 *     <li>{@code if (a != b) r = a; else r = b;} -> {@code r = a;}</li>
 *     <li>{@code if (a != b) return a; return b;} -> {@code return a;}</li>
 * </ul>
 * Operands and branch values must all be pure (no side effects), and the collapse must be provably
 * sound: the operands compare exactly ({@link #comparesExactly}), two primitive types that differ
 * only collapse into a primitive destination, which boxes neither, and the operand the
 * collapse no longer evaluates has nothing to lose ({@link #isStableOperand}).
 */
public class RedundantEqualityBranchCheck extends AbstractAstCheck {
	private record BranchInfo(@Nonnull BranchKind kind, @Nullable DetailAST target, @Nonnull DetailAST value) {}

	public enum BranchKind {
		ASSIGN,
		RETURN
	}

	/**
	 * The classification of a redundant equality if-else. Lines are 0-based and inclusive.
	 * {@code target} is the assignment target text for {@link BranchKind#ASSIGN} and
	 * {@code null} for a return. When an uninitialized {@code T target;} declaration sits immediately
	 * above the assign form and a bare {@code return target;} immediately below, and the declaration
	 * can go with them ({@link #isDeletable}), {@code declLine} and {@code collapseReturnLine} carry
	 * their 0-based lines (both {@code -1} otherwise). {@code firstColumn} is the code-point column the
	 * collapsed statements start at on the first line of the collapse, and {@code endColumn} the one
	 * just past their last token on its last line. {@code leadLine} is the first line of the statement
	 * holding the code ahead of the collapse on its first line, whose indent that code is laid out at.
	 */
	public record Redundancy(
			@Nonnull BranchKind kind,
			@Nullable String target,
			@Nonnull String hint,
			int startLine,
			int endLine,
			int declLine,
			int collapseReturnLine,
			int firstColumn,
			int endColumn,
			int leadLine
	) {}

	private static final Set<Integer> IMPLICITLY_STATIC_FIELD_OWNERS =
			Set.of(TokenTypes.ANNOTATION_DEF, TokenTypes.INTERFACE_DEF);
	private static final Set<Integer> STATEMENT_LISTS = Set.of(TokenTypes.OBJBLOCK, TokenTypes.SLIST);
	private static final Set<String> FLOATING = Set.of("double", "float");
	private static final String MSG_KEY = "redundant.equality.branch";
	/** The key {@link #operandKey} gives {@code null} and {@code this}, which {@link ProvenTypes} types as nothing in particular. */
	private static final String REFERENCE_KEY = "java.lang.Object";

	/**
	 * Classifies {@code ifAst} as a redundant equality if-else, returning the collapse or {@code null}
	 * when it does not fire.
	 */
	@CheckReturnValue
	@Nullable
	public static Redundancy classify(@Nonnull DetailAST ifAst, @Nonnull List<String> lines) {
		if (ifAst.getType() != TokenTypes.LITERAL_IF)
			return null;
		final var lparen = ifAst.findFirstToken(TokenTypes.LPAREN);
		if (lparen == null)
			return null;
		final var condExpr = lparen.getNextSibling();
		if (condExpr == null || condExpr.getType() != TokenTypes.EXPR)
			return null;
		final var condition = condExpr.getFirstChild();
		if (condition == null
				|| (condition.getType() != TokenTypes.EQUAL && condition.getType() != TokenTypes.NOT_EQUAL))
			return null;

		final var leftOp = condition.getFirstChild();
		final var rightOp = leftOp != null ? leftOp.getNextSibling() : null;
		if (leftOp == null || rightOp == null)
			return null;
		if (!AstQuery.isPureExpression(leftOp) || !AstQuery.isPureExpression(rightOp))
			return null;

		final var leftText = AstDisplay.displayText(leftOp);
		final var rightText = AstDisplay.displayText(rightOp);

		final var rparen = ifAst.findFirstToken(TokenTypes.RPAREN);
		if (rparen == null)
			return null;
		final var thenBody = rparen.getNextSibling();
		if (thenBody == null)
			return null;

		final var thenBranch = extractBranch(thenBody);
		if (thenBranch == null)
			return null;

		final BranchInfo elseBranch;
		final DetailAST last;
		final var elseAst = ifAst.findFirstToken(TokenTypes.LITERAL_ELSE);
		if (elseAst != null) {
			final var elseBody = elseAst.getFirstChild();
			if (elseBody == null)
				return null;
			elseBranch = extractBranch(elseBody);
			if (elseBranch == null)
				return null;
			last = ifAst;
		}
		else {
			if (thenBranch.kind() != BranchKind.RETURN)
				return null;
			final var nextStmt = ifAst.getNextSibling();
			if (nextStmt == null || nextStmt.getType() != TokenTypes.LITERAL_RETURN)
				return null;
			final var nextExpr = nextStmt.findFirstToken(TokenTypes.EXPR);
			if (nextExpr == null)
				return null;
			final var nextValue = nextExpr.getFirstChild();
			if (nextValue == null)
				return null;
			elseBranch = new BranchInfo(BranchKind.RETURN, null, nextValue);
			last = nextStmt;
		}

		if (thenBranch.kind() != elseBranch.kind())
			return null;
		// structurally rather than through a render: a render normalises spacing, which is what this
		// test wants, but it also drops whatever it does not format (a `new`'s type arguments and
		// anonymous body, a call's lambda argument), so two different lvalues can render alike and
		// the collapse would keep the then one while deleting the else one
		if (thenBranch.kind() == BranchKind.ASSIGN
				&& !AstQuery.astStructuralEquals(thenBranch.target(), elseBranch.target()))
			return null;

		if (!AstQuery.isPureExpression(thenBranch.value()) || !AstQuery.isPureExpression(elseBranch.value()))
			return null;
		if (thenBranch.kind() == BranchKind.ASSIGN
				&& (targetMayChange(thenBranch.target(), thenBranch.value())
						|| targetMayChange(thenBranch.target(), elseBranch.value())))
			return null;

		final var thenValueText = AstDisplay.displayText(thenBranch.value());
		final var elseValueText = AstDisplay.displayText(elseBranch.value());
		if (!leftText.equals(thenValueText) && !rightText.equals(thenValueText))
			return null;
		if (!leftText.equals(elseValueText) && !rightText.equals(elseValueText))
			return null;

		final var hint = condition.getType() == TokenTypes.EQUAL ? elseValueText : thenValueText;
		final var kind = thenBranch.kind();
		final var types = ProvenTypes.forFileOf(ifAst);
		final var leftKey = operandKey(types, leftOp);
		final var rightKey = operandKey(types, rightOp);
		if (!comparesExactly(leftKey, rightKey))
			return null;
		// two primitive types compare equal values, which still box to different classes
		if (!leftKey.equals(rightKey) && ProvenTypes.isPrimitive(leftKey)
				&& !ProvenTypes.isPrimitive(kind == BranchKind.ASSIGN
						? types.keyOf(thenBranch.target())
						: types.returnedTypeKey(ifAst)
				))
			return null;
		// the collapse keeps the hint, so only the other operand loses its evaluation
		if (!isStableOperand(types, rightText.equals(hint) ? leftOp : rightOp))
			return null;
		// unlike the hint, the target goes into the emitted statement as code, so it is sliced from
		// the source rather than rendered: a renderer normalises what it understands and silently
		// drops what it does not, which for an assignment target means emitting something that does
		// not compile
		final String target;
		if (kind != BranchKind.ASSIGN)
			target = null;
		else {
			target = AstSpan.sliceNode(lines, thenBranch.target());
			if (target == null)
				return null;
		}
		final var startLine = ifAst.getLineNo() - 1;
		final var endLine = AstQuery.lastLine(last) - 1;

		if (kind == BranchKind.ASSIGN && elseAst != null) {
			final var decl = previousStatement(ifAst);
			final var next = ifAst.getNextSibling();
			if (decl != null && decl.getType() == TokenTypes.VARIABLE_DEF
					&& next != null && next.getType() == TokenTypes.LITERAL_RETURN
					&& isUninitializedDeclOf(decl, target)
					&& returnsBareName(next, target)
					&& isDeletable(decl)) {
				return new Redundancy(
						kind,
						target,
						hint,
						startLine,
						endLine,
						AstQuery.firstLine(decl) - 1,
						AstQuery.lastLine(next) - 1,
						AstQuery.firstColumn(decl),
						endColumn(next),
						leadLine(decl)
				);
			}
		}

		return new Redundancy(
				kind, target, hint, startLine, endLine, -1, -1, ifAst.getColumnNo(), endColumn(last), leadLine(ifAst)
		);
	}

	/**
	 * Locates the {@code LITERAL_IF} the check reported at {@code (line, column)} (0-based) in
	 * {@code root} and classifies it, or {@code null} when no such if-node exists.
	 */
	@CheckReturnValue
	@Nullable
	public static Redundancy classifyAt(@Nonnull DetailAST root, @Nonnull List<String> lines, int line, int column) {
		final var ifAst = AstQuery.findNodeAt(root, line, column, node -> node.getType() == TokenTypes.LITERAL_IF);
		return ifAst == null ? null : classify(ifAst, lines);
	}

	/**
	 * Whether operands of the types {@code leftKey} and {@code rightKey} compare so that one stands in
	 * for the other: two references compare by identity, and two integral, {@code char} or
	 * {@code boolean} values by value. A floating-point comparison is not exact ({@code -0.0 == 0.0}),
	 * and a primitive against a box unboxes, so dropping it would also drop its
	 * {@link NullPointerException}. An unproven type is neither.
	 */
	@CheckReturnValue
	private static boolean comparesExactly(@Nullable String leftKey, @Nullable String rightKey) {
		if (leftKey == null || rightKey == null || UNKNOWN_TYPE_KEY.equals(leftKey)
				|| UNKNOWN_TYPE_KEY.equals(rightKey))
			return false;

		final var primitive = ProvenTypes.isPrimitive(leftKey);
		if (primitive != ProvenTypes.isPrimitive(rightKey))
			return false;
		return !primitive || !FLOATING.contains(leftKey) && !FLOATING.contains(rightKey);
	}

	/**
	 * The method whose body holds {@code node}, or {@code null} when a lambda comes first, whose
	 * {@code return} has no declared type to compare. A constructor or initializer cannot hold the
	 * {@code return value;} that leads here, so only a lambda can stand between.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST enclosingMethod(@Nonnull DetailAST node) {
		for (var ancestor = node.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
			if (ancestor.getType() == TokenTypes.METHOD_DEF)
				return ancestor;
			if (ancestor.getType() == TokenTypes.LAMBDA)
				return null;
		}
		return null;
	}

	/** The code-point column just past the last token of {@code ast}. */
	@CheckReturnValue
	private static int endColumn(@Nonnull DetailAST ast) {
		var last = ast;
		for (var child = ast.getLastChild(); child != null; child = child.getLastChild())
			last = child;
		return last.getColumnNo() + last.getText().codePointCount(0, last.getText().length());
	}

	@CheckReturnValue
	@Nullable
	private static BranchInfo extractBranch(@Nonnull DetailAST body) {
		final var stmt = AstQuery.unwrapSingleStatementBlock(body);
		if (stmt == null)
			return null;

		if (stmt.getType() == TokenTypes.EXPR) {
			final var inner = stmt.getFirstChild();
			if (inner == null || inner.getType() != TokenTypes.ASSIGN)
				return null;
			// grouping parens around the whole lvalue (`((r)) = a;`) are its siblings rather than its
			// parent, so they are stepped over and the collapse writes the bare target
			var lhs = inner.getFirstChild();
			while (lhs != null && lhs.getType() == TokenTypes.LPAREN)
				lhs = lhs.getNextSibling();
			var rhs = lhs != null ? lhs.getNextSibling() : null;
			while (rhs != null && rhs.getType() == TokenTypes.RPAREN)
				rhs = rhs.getNextSibling();
			if (lhs == null || rhs == null)
				return null;
			return new BranchInfo(BranchKind.ASSIGN, lhs, rhs);
		}

		if (stmt.getType() == TokenTypes.LITERAL_RETURN) {
			final var expr = stmt.findFirstToken(TokenTypes.EXPR);
			if (expr == null)
				return null;
			final var value = expr.getFirstChild();
			if (value == null)
				return null;
			return new BranchInfo(BranchKind.RETURN, null, value);
		}

		return null;
	}

	/**
	 * Whether the static field {@code field} is a constant variable (JLS 4.12.4), which javac inlines
	 * so that reading it initializes no class: {@code final}, of a primitive type or {@code String},
	 * initialized by literals and operators over them, over other such fields of this file and over
	 * bare names of classpath constants ({@link ReflectionUtil#isConstantField}). Division and
	 * remainder are refused, since {@code 1 / 0} is no constant and throws instead, and so is anything
	 * this does not read (a cast, {@code ?:}, a call, a qualified name).
	 */
	@CheckReturnValue
	private static boolean isConstant(@Nonnull ProvenTypes types, @Nonnull DetailAST field) {
		final var visited = new HashSet<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(field);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			switch (node.getType()) {
				case TokenTypes.BAND, TokenTypes.BNOT, TokenTypes.BOR, TokenTypes.BSR, TokenTypes.BXOR, TokenTypes.EQUAL,
				     TokenTypes.EXPR, TokenTypes.GE, TokenTypes.GT, TokenTypes.LAND, TokenTypes.LE, TokenTypes.LNOT,
				     TokenTypes.LOR, TokenTypes.LT, TokenTypes.MINUS, TokenTypes.NOT_EQUAL, TokenTypes.PLUS, TokenTypes.SL,
				     TokenTypes.SR, TokenTypes.STAR, TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS -> {
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						pending.push(child);
				}
				case TokenTypes.CHAR_LITERAL, TokenTypes.LITERAL_FALSE, TokenTypes.LITERAL_TRUE, TokenTypes.LPAREN,
				     TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG, TokenTypes.RPAREN,
				     TokenTypes.STRING_LITERAL -> {
				}
				case TokenTypes.IDENT -> {
					// a null key is a name a classpath supertype may bind instead
					if (types.keyOf(node) == null)
						return false;
					final var declarator = AstResolve.variableDeclarator(node, node.getText());
					if (declarator == null) {
						final var owner = types.classpathFieldOwner(node);
						if (owner == null
								|| !ReflectionUtil.isConstantField(owner, node.getText(), types.packageName()))
							return false;
					}
					else if (declarator.getType() != TokenTypes.VARIABLE_DEF)
						return false;
					else
						pending.push(declarator);
				}
				case TokenTypes.VARIABLE_DEF -> {
					if (!visited.add(node))
						continue;

					final var modifiers = node.findFirstToken(TokenTypes.MODIFIERS);
					final var typeKey = types.typeKey(node.findFirstToken(TokenTypes.TYPE));
					final var assign = node.findFirstToken(TokenTypes.ASSIGN);
					final var initializer = assign == null ? null : assign.getFirstChild();
					if (modifiers.findFirstToken(TokenTypes.FINAL) == null
							&& !IMPLICITLY_STATIC_FIELD_OWNERS.contains(node.getParent().getParent().getType())
							|| !ProvenTypes.isPrimitive(typeKey) && !ProvenTypes.STRING_FQCN.equals(typeKey)
							|| initializer == null)
						return false;
					pending.push(initializer);
				}
				default -> {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Whether {@code decl}, the uninitialized declaration above an assign-form if-else that a
	 * {@code return} of its name follows, can be deleted with them so that {@code return value;}
	 * replaces all three. Only then does nothing else depend on it: it declares that one name (a
	 * declarator beside it, {@code int s = compute(), r;}, would go too); it sits in a block of its
	 * own, not straight in a {@code case} group, whose later cases share its scope
	 * ({@code case 2: r = 5;}); it carries no annotation, which would be dropped; and its type is the
	 * enclosing method's return type, so returning the value converts it exactly as assigning it did
	 * ({@code double r = intValue; return r;} in a method returning {@code Object} returns a
	 * {@code Double}, which {@code return intValue;} would not).
	 */
	@CheckReturnValue
	private static boolean isDeletable(@Nonnull DetailAST decl) {
		// the declaration ahead of the if is the last declarator of its statement, so only a COMMA can precede it
		final var previous = decl.getPreviousSibling();
		if (previous != null && previous.getType() == TokenTypes.COMMA)
			return false;
		final var block = decl.getParent();
		if (block == null || block.getParent() == null || block.getParent().getType() == TokenTypes.CASE_GROUP)
			return false;
		final var modifiers = decl.findFirstToken(TokenTypes.MODIFIERS);
		if (modifiers != null && modifiers.findFirstToken(TokenTypes.ANNOTATION) != null)
			return false;
		final var method = enclosingMethod(decl);
		final var declaredType = decl.findFirstToken(TokenTypes.TYPE);
		return method != null && declaredType != null
				&& AstDisplay.displayText(declaredType).equals(
						AstDisplay.displayText(method.findFirstToken(TokenTypes.TYPE))
				);
	}

	/**
	 * Whether the name {@code ident} reads a variable only its own scope can write: a local, a
	 * parameter or a pattern variable, unlike a field or a record component, which a call may write.
	 */
	@CheckReturnValue
	private static boolean isLocal(@Nonnull DetailAST ident) {
		final var name = ident.getText();
		if (AstResolve.patternVariableInScope(ident, name) != null)
			return true;

		final var declarator = AstResolve.variableDeclarator(ident, name);
		if (declarator != null) {
			return declarator.getType() != TokenTypes.RECORD_COMPONENT_DEF
					&& declarator.getParent().getType() != TokenTypes.OBJBLOCK;
		}
		return ProvenTypes.nakedParameterLambda(ident, name) != null;
	}

	/**
	 * Whether reading the variable {@code declarator} declares can be dropped: any local, parameter,
	 * resource or record component, and a field {@link #isStableField} keeps, but not an enum
	 * constant, whose read initializes its enum.
	 */
	@CheckReturnValue
	private static boolean isStableDeclarator(@Nonnull ProvenTypes types, @Nonnull DetailAST declarator) {
		return switch (declarator.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> false;
			case TokenTypes.VARIABLE_DEF -> declarator.getParent().getType() != TokenTypes.OBJBLOCK
					|| isStableField(types, declarator);
			default -> true;
		};
	}

	/**
	 * Whether reading the field {@code field} of this file can be dropped: an instance field that is
	 * not {@code volatile}, since dropping a volatile read drops its happens-before edge too, or a
	 * constant ({@link #isConstant}). Any other static read may be the one that initializes its class.
	 */
	@CheckReturnValue
	private static boolean isStableField(@Nonnull ProvenTypes types, @Nonnull DetailAST field) {
		if (isStatic(field))
			return isConstant(types, field);
		return field.findFirstToken(TokenTypes.MODIFIERS).findFirstToken(TokenTypes.LITERAL_VOLATILE) == null;
	}

	/**
	 * Whether reading the member {@code dot} names can be dropped: a field of this file read through
	 * {@code this}, {@code super} or either qualified by an enclosing class, none of which can be
	 * null, or through a type of this file; an inherited classpath field read through those keywords
	 * that {@link ReflectionUtil#isDroppableFieldRead} keeps; or a classpath constant read through
	 * its class ({@code Integer.MAX_VALUE}). A value receiver ({@code a.f}, {@code arr.length}) may be
	 * null, and a member neither this file nor a readable class declares may be anything.
	 */
	@CheckReturnValue
	private static boolean isStableMember(@Nonnull ProvenTypes types, @Nonnull DetailAST dot) {
		final var qualifier = dot.getFirstChild();
		final var name = dot.getLastChild().getText();
		final var body = receiverBody(types, qualifier, dot);
		final var declarator = body == null ? null : AstResolve.fieldDeclaratorIn(body, name);
		if (declarator != null)
			return isStableDeclarator(types, declarator);

		final var owner = types.classpathFieldOwner(dot);
		if (owner != null)
			return ReflectionUtil.isDroppableFieldRead(owner, name, types.packageName());
		final var type = types.typeNamedBy(qualifier, dot);
		return type != null && !type.startsWith("#") && ReflectionUtil.isConstantField(type, name, types.packageName());
	}

	@CheckReturnValue
	private static boolean isStableName(@Nonnull ProvenTypes types, @Nonnull DetailAST ident) {
		final var name = ident.getText();
		if (AstResolve.patternVariableInScope(ident, name) != null)
			return true;

		final var declarator = AstResolve.variableDeclarator(ident, name);
		if (declarator != null)
			return isStableDeclarator(types, declarator);
		if (ProvenTypes.nakedParameterLambda(ident, name) != null)
			return true;

		final var owner = types.classpathFieldOwner(ident);
		return owner != null && ReflectionUtil.isDroppableFieldRead(owner, name, types.packageName());
	}

	/**
	 * Whether {@code operand}, the equality operand the collapse no longer evaluates, has nothing to
	 * lose: no exception, no class initialization and no volatile read. Its type is already proven
	 * ({@link #comparesExactly}), so a sign in front of it unboxes nothing.
	 */
	@CheckReturnValue
	private static boolean isStableOperand(@Nonnull ProvenTypes types, @Nonnull DetailAST operand) {
		final var unsigned = unsigned(operand);
		return switch (unsigned.getType()) {
			case TokenTypes.CHAR_LITERAL, TokenTypes.LITERAL_FALSE, TokenTypes.LITERAL_NULL, TokenTypes.LITERAL_THIS,
			     TokenTypes.LITERAL_TRUE, TokenTypes.NUM_INT, TokenTypes.NUM_LONG, TokenTypes.STRING_LITERAL -> true;
			case TokenTypes.DOT -> isStableMember(types, unsigned);
			case TokenTypes.IDENT -> isStableName(types, unsigned);
			default -> false;
		};
	}

	/** Whether the field {@code field} is static: written so, or a member of an interface or annotation type. */
	@CheckReturnValue
	private static boolean isStatic(@Nonnull DetailAST field) {
		return field.findFirstToken(TokenTypes.MODIFIERS).findFirstToken(TokenTypes.LITERAL_STATIC) != null
				|| IMPLICITLY_STATIC_FIELD_OWNERS.contains(field.getParent().getParent().getType());
	}

	@CheckReturnValue
	private static boolean isUninitializedDeclOf(@Nonnull DetailAST varDef, @Nonnull String name) {
		final var ident = varDef.findFirstToken(TokenTypes.IDENT);
		return ident != null && ident.getText().equals(name) && varDef.findFirstToken(TokenTypes.ASSIGN) == null;
	}

	/**
	 * The 0-based first line of the statement or member holding the token right before
	 * {@code node}: the code ahead of {@code node} on its line ends that statement, so that line's
	 * indent is the one the code is laid out at, even when the line itself starts elsewhere (a text
	 * block's closing line, a wrapped argument list).
	 */
	@CheckReturnValue
	private static int leadLine(@Nonnull DetailAST node) {
		var statement = tokenBefore(node);
		if (statement == null)
			return AstQuery.firstLine(node) - 1;
		while (statement.getParent() != null && !STATEMENT_LISTS.contains(statement.getParent().getType()))
			statement = statement.getParent();
		// an expression statement or a declaration hangs its `;` beside it rather than under it
		if (statement.getType() == TokenTypes.SEMI && statement.getPreviousSibling() != null)
			statement = statement.getPreviousSibling();
		return AstQuery.firstLine(statement) - 1;
	}

	/**
	 * The key of the type {@code operand} has ({@link ProvenTypes#keyOf}), {@link #REFERENCE_KEY} for
	 * {@code null} and {@code this}. A sign promotes its operand ({@link ProvenTypes#unaryPromoted}),
	 * so {@code +c} over a {@code char} is an {@code int} and boxes to an {@link Integer}, and over a
	 * box it unboxes, which nothing here types.
	 */
	@CheckReturnValue
	@Nullable
	private static String operandKey(@Nonnull ProvenTypes types, @Nonnull DetailAST operand) {
		final var unsigned = unsigned(operand);
		if (unsigned.getType() == TokenTypes.LITERAL_NULL || unsigned.getType() == TokenTypes.LITERAL_THIS)
			return REFERENCE_KEY;

		final var key = types.keyOf(unsigned);
		return unsigned == operand ? key : ProvenTypes.unaryPromoted(key);
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST previousStatement(@Nonnull DetailAST node) {
		var prev = node.getPreviousSibling();
		while (prev != null && prev.getType() == TokenTypes.SEMI)
			prev = prev.getPreviousSibling();
		return prev;
	}

	/**
	 * Whether {@code value}, a pure expression ({@link AstQuery#isPureExpression}), reads nothing a
	 * call or a constructor could write: only literals, {@code this} and locals ({@link #isLocal}).
	 */
	@CheckReturnValue
	private static boolean readsOnlyLocals(@Nonnull DetailAST value) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(value);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			switch (node.getType()) {
				case TokenTypes.DOT, TokenTypes.INDEX_OP -> {
					return false;
				}
				case TokenTypes.IDENT -> {
					if (!isLocal(node))
						return false;
				}
				default -> {
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						stack.push(child);
				}
			}
		}
		return true;
	}

	/**
	 * The body of this file's type whose members {@code qualifier}, written before a member at
	 * {@code at}, reads: the enclosing type's for {@code this}, an enclosing class's for
	 * {@code Outer.this}, its superclass's for either with {@code super} instead, and the named
	 * type's for a type name. Null for a value or a type declared elsewhere.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST receiverBody(
			@Nonnull ProvenTypes types, @Nonnull DetailAST qualifier, @Nonnull DetailAST at
	) {
		final var keyword = qualifier.getType() == TokenTypes.DOT ? qualifier.getLastChild() : qualifier;
		if (keyword.getType() != TokenTypes.LITERAL_SUPER && keyword.getType() != TokenTypes.LITERAL_THIS) {
			final var key = types.typeNamedBy(qualifier, at);
			return key == null ? null : types.sameFileBody(key);
		}

		final DetailAST body;
		if (keyword == qualifier) {
			var scope = at.getParent();
			while (scope != null && scope.getType() != TokenTypes.OBJBLOCK)
				scope = scope.getParent();
			body = scope;
		}
		else {
			final var outer = AstText.typeName(qualifier.getFirstChild());
			final var classDef = outer == null ? null : AstResolve.sameFileClassDef(at, outer);
			body = classDef == null ? null : classDef.findFirstToken(TokenTypes.OBJBLOCK);
		}
		return body == null || keyword.getType() == TokenTypes.LITERAL_THIS ? body : superclassBody(body);
	}

	@CheckReturnValue
	private static boolean returnsBareName(@Nonnull DetailAST returnStmt, @Nonnull String name) {
		final var expr = returnStmt.findFirstToken(TokenTypes.EXPR);
		if (expr == null)
			return false;
		final var value = expr.getFirstChild();
		return value != null && value.getType() == TokenTypes.IDENT
				&& value.getNextSibling() == null && value.getText().equals(name);
	}

	/**
	 * The body of this file's class that the type whose body is {@code body} extends, which
	 * {@code super} reads: the {@code extends} clause's for a class, the named type's for an anonymous
	 * class, and the enum's for an enum constant's body. Null where that superclass is declared
	 * elsewhere, or {@code body} names none.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST superclassBody(@Nonnull DetailAST body) {
		final var owner = body.getParent();
		return switch (owner.getType()) {
			case TokenTypes.CLASS_DEF -> {
				final var extendsClause = owner.findFirstToken(TokenTypes.EXTENDS_CLAUSE);
				yield extendsClause == null
						? null
						: AstResolve.sameFileTypeBody(extendsClause, AstText.typeName(extendsClause.getFirstChild()));
			}
			case TokenTypes.ENUM_CONSTANT_DEF, TokenTypes.LITERAL_NEW -> {
				final var inherited = AstResolve.inheritedBodies(body);
				yield inherited.isEmpty() ? null : inherited.getFirst();
			}
			default -> null;
		};
	}

	/**
	 * Whether evaluating the assignment target {@code target}, which runs after the condition and
	 * before the branch's value (JLS 15.26.1), may change what {@code value} reads, so that the
	 * collapse, which stores one value for both branches, would store a different one: a write in the
	 * target that {@link #writeMayChange} cannot rule out, or a call or a constructor, which may write
	 * any field or array element, though never a local.
	 */
	@CheckReturnValue
	private static boolean targetMayChange(@Nonnull DetailAST target, @Nonnull DetailAST value) {
		if (AstQuery.isSideEffectFree(target))
			return false;

		final var stack = new ArrayDeque<DetailAST>();
		stack.push(target);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var type = node.getType();
			final var runsCode = type == TokenTypes.METHOD_CALL
					|| type == TokenTypes.LITERAL_NEW && node.findFirstToken(TokenTypes.ARRAY_DECLARATOR) == null;
			final var writes = type == TokenTypes.DEC || type == TokenTypes.INC || type == TokenTypes.POST_DEC
					|| type == TokenTypes.POST_INC || AstQuery.isAssignmentOperator(type);
			if (runsCode && !readsOnlyLocals(value) || writes && writeMayChange(node, value))
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/** The last token ahead of {@code node} in its parent, or the parent itself when none is. */
	@CheckReturnValue
	@Nullable
	private static DetailAST tokenBefore(@Nonnull DetailAST node) {
		var before = node.getPreviousSibling();
		if (before == null)
			return node.getParent();
		while (before.getLastChild() != null)
			before = before.getLastChild();
		return before;
	}

	/** {@code operand} without the signs in front of it. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST unsigned(@Nonnull DetailAST operand) {
		var unsigned = operand;
		while (unsigned.getType() == TokenTypes.UNARY_MINUS || unsigned.getType() == TokenTypes.UNARY_PLUS)
			unsigned = unsigned.getFirstChild();
		return unsigned;
	}

	/**
	 * Whether the increment, decrement or assignment {@code write} may change what {@code value}
	 * reads: it writes a variable or field named as a name in {@code value} is, or something
	 * other than a named one, such as an array element or a parenthesized operand.
	 */
	@CheckReturnValue
	private static boolean writeMayChange(@Nonnull DetailAST write, @Nonnull DetailAST value) {
		final var operand = write.getFirstChild();
		final var written = switch (operand.getType()) {
			case TokenTypes.DOT -> operand.getLastChild().getText();
			case TokenTypes.IDENT -> operand.getText();
			default -> null;
		};
		if (written == null)
			return true;

		final var stack = new ArrayDeque<DetailAST>();
		stack.push(value);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && node.getText().equals(written))
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/** Drops the resolver {@link #classify} built for this file, which would otherwise pin its tree on this thread. */
	@Override
	public void finishTree(@Nullable DetailAST rootAST) {
		ProvenTypes.clearForRoot();
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.LITERAL_IF};
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		final var redundancy = classify(ast, List.of(getLines()));
		if (redundancy != null)
			log(ast, MSG_KEY, redundancy.hint());
	}
}