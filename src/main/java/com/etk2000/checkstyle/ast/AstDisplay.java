package com.etk2000.checkstyle.ast;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Renders an AST subtree as the source text a violation message shows. */
public final class AstDisplay {
	/**
	 * An operand together with the number of grouping parentheses written around it. The parser
	 * makes those parentheses siblings of the operand, so the depth cannot be read off the operand
	 * itself and travels with it instead.
	 */
	private record Parenthesized(@Nonnull DetailAST node, int depth) {}

	/**
	 * Adds {@code node}'s children to {@code parts} in source order, past comments and the
	 * punctuation a caller writes itself ({@code <}, {@code >}, {@code ]}). Type-use annotations are
	 * written only when {@code annotated}. A qualified name's {@code DOT} carries every segment after
	 * the first as a sibling {@code IDENT}, with that segment's annotations just ahead of it, so
	 * {@code dotted} writes the {@code .} the parser keeps as the parent instead.
	 */
	private static void addTypeParts(
			@Nonnull List<Object> parts, @Nonnull DetailAST node, boolean dotted, boolean annotated
	) {
		var afterAnnotations = false;
		var first = true;
		for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child)) {
			final var kind = child.getType();
			if (kind == TokenTypes.GENERIC_END || kind == TokenTypes.GENERIC_START || kind == TokenTypes.RBRACK
					|| kind == TokenTypes.ANNOTATIONS && !annotated)
				continue;
			if (dotted && !first && !afterAnnotations && (kind == TokenTypes.ANNOTATIONS || kind == TokenTypes.IDENT))
				parts.add(".");
			else if (!dotted && !first && kind == TokenTypes.ANNOTATIONS)
				parts.add(" ");
			if (kind != TokenTypes.ANNOTATIONS)
				parts.add(child);
			else {
				for (var annotation = AstText.firstRealChild(child); annotation != null; annotation = AstText.nextRealSibling(annotation))
					parts.add(annotationText(annotation) + " ");
			}
			afterAnnotations = kind == TokenTypes.ANNOTATIONS;
			first = false;
		}
	}

	/**
	 * An annotation as {@code @} and its {@link AstText#annotationIdentity}, so {@code @A(1)} and
	 * {@code @A(value = 1)} read alike, or its leaf text when it nests past
	 * {@link AstText#MAX_ANNOTATION_DEPTH}.
	 */
	@CheckReturnValue
	@Nonnull
	private static String annotationText(@Nonnull DetailAST annotation) {
		final var identity = AstText.annotationIdentity(annotation, AstText.MAX_ANNOTATION_DEPTH);
		return identity == null ? AstText.exprText(annotation) : "@" + identity;
	}

	/**
	 * Appends a childless node's own text, except for a grouping {@code (}, whose group continues
	 * in its siblings.
	 */
	private static void appendLeaf(
			@Nonnull StringBuilder sb, @Nonnull Deque<Object> stack, @Nonnull DetailAST node
	) {
		if (node.getType() != TokenTypes.LPAREN) {
			sb.append(node.getText());
			return;
		}

		var depth = 1;
		var inner = AstText.nextRealSibling(node);
		for (; inner != null && inner.getType() == TokenTypes.LPAREN; inner = AstText.nextRealSibling(inner))
			++depth;
		if (inner == null)
			sb.append(node.getText());
		else
			stack.push(new Parenthesized(inner, depth));
	}

	/**
	 * The text of a cast's type. Leaf concatenation alone runs a type-use annotation into the type
	 * name it annotates ({@code (@A String)} as {@code @AString}), because the space between them
	 * belongs to neither token.
	 */
	@CheckReturnValue
	@Nonnull
	private static String castTypeText(@Nonnull DetailAST type) {
		final var annotations = type.findFirstToken(TokenTypes.ANNOTATIONS);
		if (annotations == null || AstText.firstRealChild(annotations) == null)
			return AstText.exprText(type);

		final var sb = new StringBuilder();
		for (var child = AstText.firstRealChild(type); child != null; child = AstText.nextRealSibling(child)) {
			if (child.getType() != TokenTypes.ANNOTATIONS)
				sb.append(AstText.exprText(child));
			else {
				for (var annotation = AstText.firstRealChild(child); annotation != null; annotation = AstText.nextRealSibling(annotation))
					sb.append(AstText.exprText(annotation)).append(' ');
			}
		}
		return sb.toString();
	}

	/**
	 * Builds human-readable text for an expression AST.
	 * Unlike {@link AstText#exprText} which is designed for equality comparison,
	 * this includes operators, dots, and brackets for display in messages.
	 * Uses an iterative stack to avoid StackOverflowError on deeply nested
	 * expressions.
	 */
	@CheckReturnValue
	@Nonnull
	public static String displayText(@Nonnull DetailAST ast) {
		final var sb = new StringBuilder();
		final var stack = new ArrayDeque<>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var task = stack.pop();
			if (task instanceof String text) {
				sb.append(text);
				continue;
			}
			// the stack is popped in output order, so the closing parens are pushed first
			if (task instanceof Parenthesized group) {
				for (var k = 0; k < group.depth(); ++k)
					stack.push(")");
				stack.push(group.node());
				for (var k = 0; k < group.depth(); ++k)
					stack.push("(");
				continue;
			}
			final var node = (DetailAST) task;
			if (AstText.isCommentToken(node.getType()))
				continue;

			// a cased token can still arrive as a leaf: the STAR of `import java.util.*` is
			// childless, and every binary arm below would push its null operand onto a
			// null-hostile ArrayDeque
			final var rawFirst = AstText.firstRealChild(node);
			if (rawFirst == null) {
				appendLeaf(sb, stack, node);
				continue;
			}

			// the operands have to be selected past any comment node, not just rendered past one
			// (`a./*c*/b` puts the comment where the DOT's right operand belongs), and past any
			// grouping parenthesis, which the parser leaves as a SIBLING of the expression it
			// wraps rather than its parent: `(a) > (b)` is GT{LPAREN, a, RPAREN, LPAREN, b,
			// RPAREN}, so taking the first two children reads `(` as the left operand and `a` as
			// the right one, dropping `b` and both `)`
			final var operands = operandsOf(node);
			final var first = operandAt(operands, 0);
			final var second = operandAt(operands, 1);
			switch (node.getType()) {
				case TokenTypes.BAND -> {
					stack.push(second);
					stack.push(" & ");
					stack.push(first);
				}
				case TokenTypes.BNOT -> {
					stack.push(first);
					stack.push("~");
				}
				case TokenTypes.BOR -> {
					stack.push(second);
					stack.push(" | ");
					stack.push(first);
				}
				case TokenTypes.BSR -> {
					stack.push(second);
					stack.push(" >>> ");
					stack.push(first);
				}
				case TokenTypes.BXOR -> {
					stack.push(second);
					stack.push(" ^ ");
					stack.push(first);
				}
				case TokenTypes.DEC -> {
					stack.push(first);
					stack.push("--");
				}
				case TokenTypes.DIV -> {
					stack.push(second);
					stack.push(" / ");
					stack.push(first);
				}
				case TokenTypes.DOT -> {
					stack.push(second);
					stack.push(".");
					stack.push(first);
				}
				case TokenTypes.EQUAL -> {
					stack.push(second);
					stack.push(" == ");
					stack.push(first);
				}
				case TokenTypes.EXPR -> {
					if (second == null)
						stack.push(first);
					else
						sb.append(AstText.exprText(node));
				}
				case TokenTypes.GE -> {
					stack.push(second);
					stack.push(" >= ");
					stack.push(first);
				}
				case TokenTypes.GT -> {
					stack.push(second);
					stack.push(" > ");
					stack.push(first);
				}
				case TokenTypes.INC -> {
					stack.push(first);
					stack.push("++");
				}
				case TokenTypes.INDEX_OP -> {
					stack.push("]");
					stack.push(second);
					stack.push("[");
					stack.push(first);
				}
				case TokenTypes.LAND -> {
					stack.push(second);
					stack.push(" && ");
					stack.push(first);
				}
				case TokenTypes.LE -> {
					stack.push(second);
					stack.push(" <= ");
					stack.push(first);
				}
				case TokenTypes.LITERAL_NEW -> {
					// the fallback spells this one wrongly in two ways: the node's own `new` is not
					// emitted because it has children, and an argument-less ELIST is childless, so
					// its own text (the node type's name) is appended in place of nothing
					final var name = AstText.findNewClassName(node);
					final var arrayDeclarator = node.findFirstToken(TokenTypes.ARRAY_DECLARATOR);
					if (name == null || arrayDeclarator != null)
						sb.append(AstText.exprText(node));
					else {
						final var elist = node.findFirstToken(TokenTypes.ELIST);
						final var newArgs = new ArrayList<DetailAST>();
						for (var child = elist == null ? null : elist.getFirstChild(); child != null; child = child.getNextSibling()) {
							if (child.getType() == TokenTypes.EXPR)
								newArgs.add(child);
						}
						stack.push(")");
						for (var k = newArgs.size() - 1; k >= 0; --k) {
							stack.push(newArgs.get(k));
							if (k > 0)
								stack.push(", ");
						}
						stack.push("(");
						stack.push("new " + name);
					}
				}
				case TokenTypes.LNOT -> {
					stack.push(first);
					stack.push("!");
				}
				case TokenTypes.LOR -> {
					stack.push(second);
					stack.push(" || ");
					stack.push(first);
				}
				case TokenTypes.LT -> {
					stack.push(second);
					stack.push(" < ");
					stack.push(first);
				}
				case TokenTypes.METHOD_CALL -> {
					final var elist = node.findFirstToken(TokenTypes.ELIST);
					final var callArgs = new ArrayList<DetailAST>();
					for (var child = elist == null ? null : elist.getFirstChild(); child != null; child = child.getNextSibling()) {
						if (child.getType() == TokenTypes.EXPR)
							callArgs.add(child);
					}
					stack.push(")");
					for (var k = callArgs.size() - 1; k >= 0; --k) {
						stack.push(callArgs.get(k));
						if (k > 0)
							stack.push(", ");
					}
					stack.push("(");
					stack.push(first);
				}
				case TokenTypes.MINUS -> {
					stack.push(second);
					stack.push(" - ");
					stack.push(first);
				}
				case TokenTypes.MOD -> {
					stack.push(second);
					stack.push(" % ");
					stack.push(first);
				}
				case TokenTypes.NOT_EQUAL -> {
					stack.push(second);
					stack.push(" != ");
					stack.push(first);
				}
				case TokenTypes.PLUS -> {
					stack.push(second);
					stack.push(" + ");
					stack.push(first);
				}
				case TokenTypes.POST_DEC -> {
					stack.push("--");
					stack.push(first);
				}
				case TokenTypes.POST_INC -> {
					stack.push("++");
					stack.push(first);
				}
				case TokenTypes.QUESTION -> {
					// the `:` is an operand-position child of its own, so the false branch is the
					// fourth: indexing past it survives parens that a sibling walk would miscount
					stack.push(operandAt(operands, 3));
					stack.push(" : ");
					stack.push(second);
					stack.push(" ? ");
					stack.push(first);
				}
				case TokenTypes.SL -> {
					stack.push(second);
					stack.push(" << ");
					stack.push(first);
				}
				case TokenTypes.SR -> {
					stack.push(second);
					stack.push(" >> ");
					stack.push(first);
				}
				case TokenTypes.STAR -> {
					stack.push(second);
					stack.push(" * ");
					stack.push(first);
				}
				case TokenTypes.TYPE -> sb.append(typeText(node, true));
				case TokenTypes.TYPECAST -> {
					// the cast's own `)` closes the type, so the operand starts after it and any
					// grouping parens around the operand are the siblings that follow
					var operand = AstText.nextRealSibling(node.findFirstToken(TokenTypes.RPAREN));
					var depth = 0;
					for (; operand != null && operand.getType() == TokenTypes.LPAREN; operand = AstText.nextRealSibling(operand))
						++depth;
					if (operand != null)
						stack.push(depth == 0 ? operand : new Parenthesized(operand, depth));
					stack.push(") ");
					stack.push(castTypeText(rawFirst));
					stack.push("(");
				}
				case TokenTypes.UNARY_MINUS -> {
					stack.push(first);
					stack.push(fuses(first, TokenTypes.UNARY_MINUS, TokenTypes.DEC) ? "- " : "-");
				}
				case TokenTypes.UNARY_PLUS -> {
					stack.push(first);
					stack.push(fuses(first, TokenTypes.UNARY_PLUS, TokenTypes.INC) ? "+ " : "+");
				}
				// A compound node type the switch does not format (e.g. a method reference, a
				// lambda) falls back to leaf-text concatenation so its operands are rendered
				// instead of dropped. Leaves never reach here.
				default -> sb.append(AstText.exprText(node));
			}
		}
		return sb.toString();
	}

	/**
	 * Whether a sign operator's own text would run into the operand's, which happens when the
	 * operand opens with the same sign: {@code - -a} is not {@code --a} and {@code - --a} is not
	 * {@code ---a}, each spelling a different operator or none at all. A parenthesized operand never
	 * fuses, since its {@code (} already separates the two.
	 */
	@CheckReturnValue
	private static boolean fuses(@Nullable Object operand, int sameSign, int sameSignOperator) {
		return operand instanceof DetailAST node
				&& (node.getType() == sameSign || node.getType() == sameSignOperator);
	}

	/**
	 * The operand at {@code index}, as a bare node when nothing is written around it and as a
	 * {@link Parenthesized} when something is, or {@code null} when the node has no such operand.
	 */
	@CheckReturnValue
	@Nullable
	private static Object operandAt(@Nonnull List<Parenthesized> operands, int index) {
		if (index >= operands.size())
			return null;
		final var operand = operands.get(index);
		return operand.depth() == 0 ? operand.node() : operand;
	}

	/**
	 * The node's operands in source order, each carrying the grouping-parenthesis depth written
	 * around it.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Parenthesized> operandsOf(@Nonnull DetailAST node) {
		final var operands = new ArrayList<Parenthesized>();
		var depth = 0;
		for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child)) {
			if (child.getType() == TokenTypes.LPAREN)
				++depth;
			else if (child.getType() != TokenTypes.RPAREN) {
				operands.add(new Parenthesized(child, depth));
				depth = 0;
			}
		}
		return operands;
	}

	/**
	 * The type of a {@code PARAMETER_DEF} as written, for a message: every segment, type argument,
	 * wildcard bound and array dimension (a C-style one on the name too, which the parser moves into
	 * the type), and {@code ...} for varargs. Type-use annotations are left out, and whitespace is
	 * normalised, so {@code Map.@A Entry<String,Integer>} reads {@code Map.Entry<String, Integer>}.
	 * Iterative, so a deeply nested type argument cannot overflow the stack. Empty when the parameter
	 * has no written type.
	 */
	@CheckReturnValue
	@Nonnull
	public static String parameterTypeText(@Nonnull DetailAST paramDef) {
		// an implicit parameter still carries a TYPE, childless, whose own text is the token's name
		final var type = paramDef.findFirstToken(TokenTypes.TYPE);
		final var written = type != null && AstText.firstRealChild(type) != null ? typeText(type, false) : "";
		return paramDef.findFirstToken(TokenTypes.ELLIPSIS) != null ? written + "..." : written;
	}

	/**
	 * A type as written: every segment, type argument, wildcard bound and array dimension (a C-style
	 * one too, which the parser moves into the type), with whitespace normalised and type-use
	 * annotations kept only when {@code annotated}. Iterative, so a deeply nested type argument
	 * cannot overflow the stack.
	 */
	@CheckReturnValue
	@Nonnull
	private static String typeText(@Nonnull DetailAST type, boolean annotated) {
		final var sb = new StringBuilder();
		final var stack = new ArrayDeque<>();
		stack.push(type);
		while (!stack.isEmpty()) {
			final var task = stack.pop();
			if (task instanceof String text) {
				sb.append(text);
				continue;
			}
			final var node = (DetailAST) task;
			if (AstText.firstRealChild(node) == null) {
				sb.append(node.getText());
				continue;
			}

			final var parts = new ArrayList<>();
			switch (node.getType()) {
				case TokenTypes.ARRAY_DECLARATOR -> {
					addTypeParts(parts, node, false, annotated);
					parts.add("[]");
				}
				case TokenTypes.DOT -> addTypeParts(parts, node, true, annotated);
				case TokenTypes.TYPE_ARGUMENTS -> {
					parts.add("<");
					for (var child = AstText.firstRealChild(node); child != null; child = AstText.nextRealSibling(child)) {
						if (child.getType() != TokenTypes.TYPE_ARGUMENT)
							continue;
						if (parts.size() > 1)
							parts.add(", ");
						parts.add(child);
					}
					parts.add(">");
				}
				case TokenTypes.TYPE_LOWER_BOUNDS -> {
					parts.add(" super ");
					addTypeParts(parts, node, false, annotated);
				}
				case TokenTypes.TYPE_UPPER_BOUNDS -> {
					parts.add(" extends ");
					addTypeParts(parts, node, false, annotated);
				}
				default -> addTypeParts(parts, node, false, annotated);
			}
			for (var k = parts.size() - 1; k >= 0; --k)
				stack.push(parts.get(k));
		}
		return sb.toString();
	}

	private AstDisplay() {
	}
}