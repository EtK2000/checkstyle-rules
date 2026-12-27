package com.etk2000.checkstyle.ast;

import com.etk2000.checkstyle.JavaNumericLiterals;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Structural navigation over an AST, plus the predicates that classify a node without
 * resolving any type.
 */
public final class AstQuery {
	private static final ThreadLocal<NodePositionIndex> POSITION_INDEX = new ThreadLocal<>();

	/** The {@code ELIST} children of {@code call} that are arguments rather than separators. */
	@CheckReturnValue
	@Nonnull
	public static List<DetailAST> argumentsIn(@Nonnull DetailAST call) {
		final var arguments = new ArrayList<DetailAST>();
		final var elist = call.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return arguments;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.COMMA)
				arguments.add(child);
		}
		return arguments;
	}

	/**
	 * Returns true if two AST subtrees are structurally identical: same
	 * token type, same text, same number of children, and recursively
	 * equal children in order. Uses a parallel iterative walk to avoid
	 * StackOverflowError on deeply nested expressions.
	 */
	@CheckReturnValue
	public static boolean astStructuralEquals(@Nonnull DetailAST a, @Nonnull DetailAST b) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(a);
		stack.push(b);
		while (!stack.isEmpty()) {
			final var nb = stack.pop();
			final var na = stack.pop();
			if (na.getType() != nb.getType())
				return false;
			if (!na.getText().equals(nb.getText()))
				return false;
			var ca = AstText.firstRealChild(na);
			var cb = AstText.firstRealChild(nb);
			while (ca != null && cb != null) {
				stack.push(ca);
				stack.push(cb);
				ca = AstText.nextRealSibling(ca);
				cb = AstText.nextRealSibling(cb);
			}
			// a differing child count shows up as one walk outliving the other. Comparing
			// getChildCount() instead counts the comment nodes a WITH_COMMENTS parse wove in, so
			// `i = i + 1` and `i = /*c*/ i + 1` come out unequal
			if (ca != null || cb != null)
				return false;
		}
		return true;
	}

	/** Drops this thread's {@linkplain #indexPositions registration}, so {@link #findNodeAt} walks again. */
	public static void clearPositionIndex() {
		POSITION_INDEX.remove();
	}

	@CheckReturnValue
	@Nonnull
	public static List<DetailAST> collectAnnotations(@Nonnull DetailAST modifiersOrAnnotations) {
		final var annotations = new ArrayList<DetailAST>();
		for (var child = modifiersOrAnnotations.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.ANNOTATION)
				annotations.add(child);
		}
		return annotations;
	}

	/**
	 * Collects the canonical type strings of all instance (non-static)
	 * fields in the given OBJBLOCK, returned sorted for multiset comparison.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> collectInstanceFieldTypes(@Nonnull DetailAST objBlock) {
		final var types = new ArrayList<String>();
		for (var child = objBlock.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.VARIABLE_DEF)
				continue;
			final var modifiers = child.findFirstToken(TokenTypes.MODIFIERS);
			if (modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null)
				continue;
			final var type = child.findFirstToken(TokenTypes.TYPE);
			if (type != null)
				types.add(AstText.canonicalType(type));
		}
		types.sort(null);
		return types;
	}

	@CheckReturnValue
	@Nonnull
	public static List<DetailAST> collectMatching(@Nonnull DetailAST root, @Nonnull Predicate<DetailAST> predicate) {
		final var matches = new ArrayList<DetailAST>();
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var current = stack.pop();
			if (predicate.test(current))
				matches.add(current);
			// children are pushed in reverse so matches stay in pre-order, which callers index positionally
			final var children = new ArrayDeque<DetailAST>();
			for (var child = current.getFirstChild(); child != null; child = child.getNextSibling())
				children.push(child);
			for (var child : children)
				stack.push(child);
		}
		return matches;
	}

	@CheckReturnValue
	@Nonnull
	public static Set<String> collectParameterNames(@Nonnull DetailAST defNode) {
		final var names = new HashSet<String>();
		final var params = defNode.findFirstToken(TokenTypes.PARAMETERS);
		if (params != null) {
			for (var child = params.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() != TokenTypes.PARAMETER_DEF)
					continue;
				final var ident = child.findFirstToken(TokenTypes.IDENT);
				if (ident != null)
					names.add(ident.getText());
			}
		}
		return names;
	}

	/**
	 * Collects the canonical type strings of all parameters in the given
	 * constructor or method definition, returned sorted for multiset comparison.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> collectParameterTypes(@Nonnull DetailAST defNode) {
		final var types = new ArrayList<String>();
		final var params = defNode.findFirstToken(TokenTypes.PARAMETERS);
		if (params != null) {
			for (var child = params.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() != TokenTypes.PARAMETER_DEF)
					continue;
				final var type = child.findFirstToken(TokenTypes.TYPE);
				if (type != null)
					types.add(AstText.canonicalType(type));
			}
		}
		types.sort(null);
		return types;
	}

	@CheckReturnValue
	public static boolean containsCastTo(@Nonnull DetailAST ast, @Nonnull String typeName, @Nonnull String exprText) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.TYPECAST) {
				final var castType = node.findFirstToken(TokenTypes.TYPE);
				// nextRealSibling: `(String) /*c*/ obj` puts the comment where the operand belongs,
				// so a blind getNextSibling compares the comment's text against the wanted one
				final var castExpr = AstText.nextRealSibling(node.findFirstToken(TokenTypes.RPAREN));
				if (castType != null && castExpr != null
						&& typeName.equals(AstText.typeText(castType))
						&& exprText.equals(AstText.exprText(castExpr)))
					return true;
			}
			for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child))
				stack.push(child);
		}
		return false;
	}

	@CheckReturnValue
	private static boolean containsStringValue(@Nonnull DetailAST ast, @Nonnull String value) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.STRING_LITERAL) {
					final var text = child.getText();
					if (text.length() >= 2 && value.equals(text.substring(1, text.length() - 1)))
						return true;
				}
				stack.push(child);
			}
		}
		return false;
	}

	/**
	 * Whether {@code root}'s subtree holds a {@code tokenType} token anywhere, {@code root} itself included.
	 */
	@CheckReturnValue
	public static boolean containsType(@Nonnull DetailAST root, int tokenType) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == tokenType)
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	@CheckReturnValue
	public static int countArguments(@Nonnull DetailAST elist) {
		// a lambda argument is a bare ELIST child rather than an EXPR, so counting EXPR alone
		// reads `f(() -> x)` as a no-argument call
		var count = 0;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.COMMA)
				++count;
		}
		return count;
	}

	/** The field, enum constant or member type, as {@code type} says, that the type body {@code objBlock} itself declares as {@code name}. */
	@CheckReturnValue
	@Nullable
	public static DetailAST declaredMember(@Nonnull DetailAST objBlock, int type, @Nonnull String name) {
		for (var member = objBlock.getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == type && name.equals(member.findFirstToken(TokenTypes.IDENT).getText()))
				return member;
		}
		return null;
	}

	/**
	 * The declared type's arguments, or null when it has none. A qualified type carries them on
	 * its {@code DOT} rather than on the {@code TYPE} node, after the qualifier's own
	 * ({@link #lastSegmentTypeArguments}).
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST declaredTypeArguments(@Nonnull DetailAST type) {
		final var onType = type.findFirstToken(TokenTypes.TYPE_ARGUMENTS);
		if (onType != null)
			return onType;

		final var first = type.getFirstChild();
		return first == null || first.getType() != TokenTypes.DOT ? null : lastSegmentTypeArguments(first);
	}

	/**
	 * The statement or member declaration {@code node} is written in: the child of the nearest
	 * enclosing block or type body, or the top-level declaration when there is none, its annotations
	 * included. A braceless body and a header count as part of the statement they belong to.
	 */
	@CheckReturnValue
	@Nonnull
	public static DetailAST enclosingStatement(@Nonnull DetailAST node) {
		var statement = node;
		while (statement.getParent() != null
				&& statement.getParent().getType() != TokenTypes.COMPILATION_UNIT
				&& statement.getParent().getType() != TokenTypes.OBJBLOCK
				&& statement.getParent().getType() != TokenTypes.SLIST)
			statement = statement.getParent();
		return statement;
	}

	/**
	 * Whether {@code statement} ends in an {@code if} that has no {@code else} of its own. A
	 * control statement's trailing substatement is what a later {@code else} would attach to, so
	 * the chain is followed down.
	 */
	@CheckReturnValue
	public static boolean endsWithDanglingIf(@Nonnull DetailAST statement) {
		for (var node = statement; ; ) {
			if (node.getType() == TokenTypes.LITERAL_IF) {
				final var elseAst = node.findFirstToken(TokenTypes.LITERAL_ELSE);
				if (elseAst == null)
					return true;
				node = elseAst;
				continue;
			}

			if (node.getType() != TokenTypes.LITERAL_ELSE
					&& node.getType() != TokenTypes.LITERAL_FOR
					&& node.getType() != TokenTypes.LITERAL_WHILE
					&& node.getType() != TokenTypes.LABELED_STAT)
				return false;

			final var body = substatementOf(node);
			if (body == null)
				return false;
			node = body;
		}
	}

	/** The root of the tree {@code node} sits in, the compilation unit for a parsed file. */
	@CheckReturnValue
	@Nonnull
	public static DetailAST fileRoot(@Nonnull DetailAST node) {
		var root = node;
		while (root.getParent() != null)
			root = root.getParent();
		return root;
	}

	/**
	 * Finds the class-level TYPE_ARGUMENTS on a LITERAL_NEW node,
	 * handling both simple names ({@code new Foo<T>()}) and qualified
	 * names ({@code new pkg.Foo<T>()}). Constructor-level type arguments
	 * ({@code new <T>Foo()}) are skipped. Returns {@code null} if no
	 * class-level type arguments exist (including diamond {@code <>}).
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST findNewClassTypeArguments(@Nonnull DetailAST literalNew) {
		// simple name: LITERAL_NEW > IDENT > TYPE_ARGUMENTS (as siblings)
		var pastClassName = false;
		for (var child = literalNew.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IDENT || child.getType() == TokenTypes.DOT)
				pastClassName = true;
			else if (pastClassName && child.getType() == TokenTypes.TYPE_ARGUMENTS)
				return child;
		}

		// qualified name: TYPE_ARGUMENTS may be nested inside the DOT subtree
		final var dot = literalNew.findFirstToken(TokenTypes.DOT);
		if (dot != null)
			return dot.findFirstToken(TokenTypes.TYPE_ARGUMENTS);

		return null;
	}

	/**
	 * Ascends to the compilation-unit root, then pre-order DFS for the first node
	 * located at the given (zero-based) {@code line} and {@code column} that
	 * satisfies {@code predicate}. The root carries no siblings, so one subtree covers the whole file.
	 * Answered from an index when the root is this thread's {@linkplain #indexPositions registered} one.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST findNodeAt(
			@Nonnull DetailAST root, int line, int column, @Nonnull Predicate<DetailAST> predicate
	) {
		final var top = fileRoot(root);
		final var index = POSITION_INDEX.get();
		if (index != null && index.top() == top)
			return index.find(line, column, predicate);
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(top);
		while (!stack.isEmpty()) {
			final var current = stack.pop();
			if (current.getLineNo() == line + 1 && current.getColumnNo() == column && predicate.test(current))
				return current;
			final var children = new ArrayDeque<DetailAST>();
			for (var child = current.getFirstChild(); child != null; child = child.getNextSibling())
				children.push(child);
			for (var child : children)
				stack.push(child);
		}
		return null;
	}

	/**
	 * Column of the earliest token in the subtree: the smallest column among the
	 * nodes sitting on {@link #firstLine(DetailAST)}. The subtree has to be
	 * walked because an imaginary node carries its operator's position rather
	 * than its first operand's ({@code EXPR} for {@code x = 5} sits at the
	 * {@code =}, not at the {@code x}).
	 *
	 * <p>Comment descendants are excluded, for the reason given on {@link #firstLine(DetailAST)}.
	 */
	@CheckReturnValue
	public static int firstColumn(@Nonnull DetailAST ast) {
		final var first = firstLine(ast);
		var column = Integer.MAX_VALUE;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getLineNo() == first && node.getColumnNo() < column)
				column = node.getColumnNo();
			for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child))
				stack.push(child);
		}
		return column;
	}

	/**
	 * Line of the earliest token in the subtree, excluding comment descendants: a leading comment
	 * attaches <em>forward</em>, into the subtree of the declaration that follows it, so counting
	 * it drags the span start back onto the comment's own line.
	 */
	@CheckReturnValue
	public static int firstLine(@Nonnull DetailAST ast) {
		var first = ast.getLineNo();
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var line = node.getLineNo();
			if (line < first)
				first = line;
			for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child))
				stack.push(child);
		}
		return first;
	}

	@CheckReturnValue
	@Nullable
	public static String getMethodName(@Nonnull DetailAST methodCall) {
		final var firstChild = methodCall.getFirstChild();
		if (firstChild == null)
			return null;
		if (firstChild.getType() == TokenTypes.IDENT)
			return firstChild.getText();
		if (firstChild.getType() == TokenTypes.DOT)
			return AstText.lastIdent(firstChild);
		return null;
	}

	@CheckReturnValue
	public static boolean hasModifier(@Nonnull DetailAST ast, int modifierType) {
		final var modifiers = ast.findFirstToken(TokenTypes.MODIFIERS);
		return modifiers != null && modifiers.findFirstToken(modifierType) != null;
	}

	@CheckReturnValue
	public static boolean hasSuppressWarnings(@Nonnull DetailAST modifiers, @Nonnull String key) {
		for (var child = modifiers.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.ANNOTATION)
				continue;
			if (!"SuppressWarnings".equals(AstText.annotationName(child)))
				continue;
			if (containsStringValue(child, key))
				return true;
		}
		return false;
	}

	/**
	 * True if {@code incDec} (an {@code INC}/{@code DEC}/{@code POST_INC}/{@code POST_DEC}) mutates an element
	 * of a freshly-created array, e.g. {@code (new int[]{a})[0]++}. Such a mutation targets a throwaway array
	 * whose backing store is never referenced again, so it has no observable side effect (the primitive was
	 * copied into the array by value).
	 */
	@CheckReturnValue
	private static boolean incrementsFreshArrayElement(@Nonnull DetailAST incDec) {
		var target = incDec.getFirstChild();
		while (target != null) {
			switch (target.getType()) {
				case TokenTypes.INDEX_OP -> target = target.getFirstChild();
				case TokenTypes.LITERAL_NEW -> {
					return target.findFirstToken(TokenTypes.ARRAY_DECLARATOR) != null;
				}
				case TokenTypes.LPAREN, TokenTypes.RPAREN -> target = target.getNextSibling();
				default -> {
					return false;
				}
			}
		}
		return false;
	}

	/**
	 * Lets {@link #findNodeAt} on this thread answer from a position index of {@code top}'s tree
	 * instead of walking it, for a tree that is never changed afterwards, since the index cannot see
	 * an edit. One tree at a time: registering another replaces it, and registering the same one keeps
	 * the index already built. A {@code top} with a parent never matches, because {@link #findNodeAt}
	 * climbs to the parentless node first.
	 */
	public static void indexPositions(@Nonnull DetailAST top) {
		final var current = POSITION_INDEX.get();
		if (current == null || current.top() != top)
			POSITION_INDEX.set(new NodePositionIndex(top));
	}

	@CheckReturnValue
	public static boolean isAssignmentOperator(int tokenType) {
		return switch (tokenType) {
			case TokenTypes.ASSIGN, TokenTypes.BAND_ASSIGN, TokenTypes.BOR_ASSIGN, TokenTypes.BSR_ASSIGN,
			     TokenTypes.BXOR_ASSIGN, TokenTypes.DIV_ASSIGN, TokenTypes.MINUS_ASSIGN, TokenTypes.MOD_ASSIGN,
			     TokenTypes.PLUS_ASSIGN, TokenTypes.SL_ASSIGN, TokenTypes.SR_ASSIGN, TokenTypes.STAR_ASSIGN -> true;
			default -> false;
		};
	}

	/** Whether {@code node} is the name of a variable declarator. */
	@CheckReturnValue
	public static boolean isDeclaratorName(@Nonnull DetailAST node) {
		return node.getType() == TokenTypes.IDENT
				&& node.getParent() != null
				&& node.getParent().getType() == TokenTypes.VARIABLE_DEF;
	}

	@CheckReturnValue
	public static boolean isEmptyBody(@Nonnull DetailAST body) {
		return switch (body.getType()) {
			case TokenTypes.EMPTY_STAT -> true;
			case TokenTypes.SLIST -> body.getChildCount() == 1
					&& body.getFirstChild().getType() == TokenTypes.RCURLY;
			default -> false;
		};
	}

	@CheckReturnValue
	public static boolean isPureDotChainOrIdent(@Nonnull DetailAST ast) {
		var cur = ast;
		while (true) {
			if (cur.getType() == TokenTypes.IDENT)
				return true;
			if (cur.getType() != TokenTypes.DOT)
				return false;
			final var left = AstText.firstRealChild(cur);
			if (left == null)
				return false;
			final var right = AstText.nextRealSibling(left);
			if (right == null || right.getType() != TokenTypes.IDENT)
				return false;
			cur = left;
		}
	}

	/**
	 * Returns true if the expression has no side effects.
	 * Pure: identifiers, field accesses, literals, array accesses,
	 * unary plus/minus.
	 * Not pure: anything else, operators included.
	 * Uses an iterative stack to avoid StackOverflowError on deeply nested
	 * expressions.
	 */
	@CheckReturnValue
	public static boolean isPureExpression(@Nonnull DetailAST ast) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			// a comment neither is nor contains an expression, so it must not reach the
			// default arm, which would report the whole subtree as impure
			if (AstText.isCommentToken(node.getType()))
				continue;

			switch (node.getType()) {
				case TokenTypes.CHAR_LITERAL, TokenTypes.IDENT, TokenTypes.LITERAL_FALSE,
				     TokenTypes.LITERAL_NULL, TokenTypes.LITERAL_SUPER, TokenTypes.LITERAL_THIS,
				     TokenTypes.LITERAL_TRUE,
				     TokenTypes.NUM_DOUBLE,
				     TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG,
				     TokenTypes.RBRACK, TokenTypes.STRING_LITERAL -> {
				}
				case TokenTypes.DOT, TokenTypes.EXPR, TokenTypes.INDEX_OP,
				     TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS -> {
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						stack.push(child);
				}
				default -> {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Returns true if evaluating {@code ast} cannot mutate program state: the subtree contains no
	 * method call, constructor invocation, assignment, or increment/decrement (except of a
	 * freshly-created array's element). Array creation ({@code new T[]{...}}) is permitted, since
	 * allocating an array runs no user code; its element and dimension expressions are still checked
	 * (a call inside them is a side effect).
	 */
	@CheckReturnValue
	public static boolean isSideEffectFree(@Nonnull DetailAST ast) {
		return isSideEffectFree(ast, false);
	}

	/**
	 * {@link #isSideEffectFree(DetailAST)}, or with {@code allowCalls} whether evaluating {@code ast}
	 * cannot write a variable: only an assignment other than a local declaration's initializer, or an
	 * increment/decrement, counts then, never a method call or constructor invocation.
	 */
	@CheckReturnValue
	public static boolean isSideEffectFree(@Nonnull DetailAST ast, boolean allowCalls) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var type = node.getType();
			switch (type) {
				case TokenTypes.DEC, TokenTypes.INC, TokenTypes.POST_DEC, TokenTypes.POST_INC -> {
					if (!incrementsFreshArrayElement(node))
						return false;
				}
				case TokenTypes.LITERAL_NEW -> {
					if (!allowCalls && node.findFirstToken(TokenTypes.ARRAY_DECLARATOR) == null)
						return false;
				}
				case TokenTypes.METHOD_CALL -> {
					if (!allowCalls)
						return false;
				}
				default -> {
					if (isAssignmentOperator(type)
							&& !(allowCalls && node.getParent().getType() == TokenTypes.VARIABLE_DEF))
						return false;
				}
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return true;
	}

	/**
	 * Whether {@code declarator} is the only declarator of its statement. A multi-declarator statement
	 * puts every name under its own {@code VARIABLE_DEF}, all of them sharing the one type's position.
	 */
	@CheckReturnValue
	public static boolean isSoleDeclarator(@Nonnull DetailAST declarator) {
		final var previous = declarator.getPreviousSibling();
		final var next = declarator.getNextSibling();
		return (previous == null || previous.getType() != TokenTypes.COMMA)
				&& (next == null || next.getType() != TokenTypes.COMMA);
	}

	/**
	 * Whether {@code node} is {@code this} or a qualified {@code Outer.this}, and with
	 * {@code superCounts} also {@code super} or {@code Outer.super}.
	 */
	@CheckReturnValue
	public static boolean isThisReference(@Nullable DetailAST node, boolean superCounts) {
		if (node == null)
			return false;
		final var keyword = node.getType() == TokenTypes.DOT ? node.getLastChild().getType() : node.getType();
		return keyword == TokenTypes.LITERAL_THIS || superCounts && keyword == TokenTypes.LITERAL_SUPER;
	}

	/** Whether {@code node} is {@code ancestor} or lies beneath it. */
	@CheckReturnValue
	public static boolean isWithin(@Nonnull DetailAST node, @Nonnull DetailAST ancestor) {
		for (var current = node; current != null; current = current.getParent()) {
			if (current == ancestor)
				return true;
		}
		return false;
	}

	/**
	 * Returns true if the AST node is a numeric literal whose value is zero.
	 */
	@CheckReturnValue
	public static boolean isZeroLiteral(@Nonnull DetailAST ast) {
		return switch (ast.getType()) {
			case TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT -> {
				final var value = JavaNumericLiterals.floatingValue(ast.getText());
				yield value != null && value == 0;
			}
			case TokenTypes.NUM_INT, TokenTypes.NUM_LONG -> {
				final var value = JavaNumericLiterals.integralValue(ast.getText());
				yield value != null && value == 0;
			}
			default -> false;
		};
	}

	@CheckReturnValue
	@Nullable
	public static DetailAST lastChildOfType(@Nonnull DetailAST parent, int type) {
		var child = parent.getLastChild();
		while (child != null && child.getType() != type)
			child = child.getPreviousSibling();
		return child;
	}

	@CheckReturnValue
	public static int lastLine(@Nonnull DetailAST ast) {
		var last = ast.getLineNo();
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var line = node.getLineNo();
			if (line > last)
				last = line;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return last;
	}

	/**
	 * The type arguments of the last segment of the qualified name {@code dot}, or null when it has
	 * none. A qualifier hangs its own arguments off the same {@code DOT}, as {@code Outer<String>}
	 * does in {@code Outer<String>.Inner<Integer>}, so only the ones after the last name are the
	 * named type's.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST lastSegmentTypeArguments(@Nonnull DetailAST dot) {
		DetailAST lastName = null;
		for (var child = dot.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IDENT)
				lastName = child;
		}

		final var next = lastName == null ? null : lastName.getNextSibling();
		return next != null && next.getType() == TokenTypes.TYPE_ARGUMENTS ? next : null;
	}

	/**
	 * Whether an {@code else} further out would re-bind if the statement chain holding {@code node}
	 * were opened up. Java attaches an {@code else} to the closest preceding {@code if} that lacks
	 * one, so a node reached from the then-branch of an {@code if} that owns an {@code else} is one
	 * whose own dangling {@code if} would capture that {@code else}. The climb passes through the
	 * constructs whose body is a trailing substatement, since those keep the enclosing {@code else}
	 * reachable; anything else ends it.
	 *
	 * <p>{@code node} must be a control keyword's body or the keyword itself. The first step asks
	 * whether the node arrived from a then-branch, which only a legal substatement can answer; a
	 * condition or paren child of an {@code if} makes that test vacuously true and reports a hazard
	 * that is not there.
	 */
	@CheckReturnValue
	public static boolean rebindsAFollowingElse(@Nonnull DetailAST node) {
		for (var current = node; ; ) {
			final var parent = current.getParent();
			if (parent == null)
				return false;

			if (parent.getType() == TokenTypes.LITERAL_IF) {
				final var elseAst = parent.findFirstToken(TokenTypes.LITERAL_ELSE);
				if (current != elseAst && elseAst != null)
					return true;
			}
			else if (parent.getType() != TokenTypes.LITERAL_ELSE
					&& parent.getType() != TokenTypes.LITERAL_DO
					&& parent.getType() != TokenTypes.LITERAL_FOR
					&& parent.getType() != TokenTypes.LITERAL_WHILE
					&& parent.getType() != TokenTypes.LABELED_STAT)
				return false;

			current = parent;
		}
	}

	/**
	 * If {@code body} is a single-statement block (per {@link #unwrapSingleStatementBlock}) whose sole
	 * statement is an expression statement ({@code EXPR}), returns that {@code EXPR}; otherwise
	 * {@code null}.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST singleExpressionStatementBody(@Nonnull DetailAST body) {
		final var single = unwrapSingleStatementBlock(body);
		return single != null && single.getType() == TokenTypes.EXPR ? single : null;
	}

	/**
	 * The statement a control keyword trails, which is what a later {@code else} would bind into.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST substatementOf(@Nonnull DetailAST keyword) {
		return switch (keyword.getType()) {
			case TokenTypes.LABELED_STAT -> AstText.nextRealSibling(AstText.firstRealChild(keyword));
			case TokenTypes.LITERAL_ELSE -> AstText.firstRealChild(keyword);
			case TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_WHILE ->
					AstText.nextRealSibling(keyword.findFirstToken(TokenTypes.RPAREN));
			default -> null;
		};
	}

	@CheckReturnValue
	public static int typeParameterCount(@Nonnull DetailAST classDef) {
		final var typeParams = classDef.findFirstToken(TokenTypes.TYPE_PARAMETERS);
		if (typeParams == null)
			return 0;

		var count = 0;
		for (var child = typeParams.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.TYPE_PARAMETER)
				++count;
		}
		return count;
	}

	/**
	 * Strips wrapping {@code LPAREN} and {@code EXPR} nodes from a value node,
	 * descending into the parenthesized/expression-wrapped inner node. Returns
	 * the first non-wrapper node, or {@code null} if the chain terminates.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST unwrapParensAndExpr(@Nullable DetailAST node) {
		var cur = node;
		while (cur != null) {
			if (cur.getType() == TokenTypes.LPAREN)
				cur = cur.getNextSibling();
			else if (cur.getType() == TokenTypes.EXPR)
				cur = cur.getFirstChild();
			else
				return cur;
		}
		return null;
	}

	/**
	 * The reverse of {@link #unwrapParensAndExpr}: walks backward from a binary operator's last child to
	 * its real right operand, stepping over a trailing {@code )} (and its inner) so a parenthesized right
	 * operand ({@code a && (b)}) resolves to {@code b}.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST unwrapParensAndExprFromEnd(@Nullable DetailAST node) {
		var cur = node;
		while (cur != null) {
			if (cur.getType() == TokenTypes.RPAREN)
				cur = cur.getPreviousSibling();
			else if (cur.getType() == TokenTypes.EXPR)
				cur = cur.getFirstChild();
			else
				return cur;
		}
		return null;
	}

	/**
	 * Unwraps a single-statement block. For a non-{@code SLIST} body, returns it
	 * unchanged; for an {@code SLIST}, returns its sole statement (ignoring
	 * {@code SEMI}/{@code RCURLY}, and any comment) or {@code null} when the block holds zero or
	 * more than one statement. A comment before the {@code RCURLY} would otherwise read as a
	 * second statement, and a comment-only block as a first one.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST unwrapSingleStatementBlock(@Nonnull DetailAST body) {
		if (body.getType() != TokenTypes.SLIST)
			return body;
		DetailAST single = null;
		for (var child = AstText.firstRealChild(body); child != null; child = AstText.nextRealSibling(child)) {
			if (child.getType() == TokenTypes.SEMI || child.getType() == TokenTypes.RCURLY)
				continue;
			if (single != null)
				return null;
			single = child;
		}
		return single;
	}

	private AstQuery() {
	}
}