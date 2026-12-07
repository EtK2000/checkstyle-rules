package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The string a {@code @MethodSource} value spells, read from its file alone: a string literal
 * without escapes, a field with a constant value (JLS 15.29) named simply or through a type the file
 * declares once, and concatenations and parentheses of those. Anything else is unknown.
 */
final class MethodSourceConstants {
	private static final Set<Integer> TYPE_DEFINITIONS = Set.of(
			TokenTypes.ANNOTATION_DEF,
			TokenTypes.CLASS_DEF,
			TokenTypes.ENUM_DEF,
			TokenTypes.INTERFACE_DEF,
			TokenTypes.RECORD_DEF
	);
	private static final String DELIMITERS = "#()";

	/**
	 * The field the simple name {@code use} reads binds to, or null when it may bind to something
	 * the file does not show: a local variable or lambda parameter of an enclosing block (whose
	 * scope the walk leaves at a block, lambda or anonymous class), a field a type between the use
	 * and the declaration inherits from a supertype, or no declaration of the file. A type's own
	 * annotation does not see its members (JLS 6.3), so the walk skips the type it annotates.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST bindingOf(@Nonnull DetailAST use) {
		var previous = use;
		for (var scope = use.getParent(); scope != null; previous = scope, scope = scope.getParent()) {
			final var type = scope.getType();
			if (type == TokenTypes.LAMBDA || type == TokenTypes.LITERAL_NEW || type == TokenTypes.SLIST)
				return null;
			if (!TYPE_DEFINITIONS.contains(type) || previous.getType() == TokenTypes.MODIFIERS)
				continue;

			final var field = fieldOf(scope, use.getText());
			if (field != null)
				return field;
			if (scope.findFirstToken(TokenTypes.EXTENDS_CLAUSE) != null || scope.findFirstToken(TokenTypes.IMPLEMENTS_CLAUSE) != null)
				return null;
		}
		return null;
	}

	/**
	 * The value of {@code field}'s initializer, or null when it has none or reads itself through
	 * the fields in {@code reading}, a cycle no compiling annotation holds but an edited file can.
	 */
	@CheckReturnValue
	@Nullable
	private static String constantOf(@Nullable DetailAST field, @Nonnull Set<String> imported, @Nonnull Set<DetailAST> reading) {
		if (field == null || !reading.add(field))
			return null;
		final var initializer = field.findFirstToken(TokenTypes.ASSIGN);
		final var value = initializer == null ? null : valueOf(initializer.getFirstChild(), imported, reading);
		reading.remove(field);
		return value;
	}

	/** The field named {@code name} that {@code type} itself declares, or null. */
	@CheckReturnValue
	@Nullable
	private static DetailAST fieldOf(@Nonnull DetailAST type, @Nonnull String name) {
		for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.VARIABLE_DEF && name.equals(member.findFirstToken(TokenTypes.IDENT).getText()))
				return member;
		}
		return null;
	}

	/** The text of a string literal, or null when it has an escape, which this reading does not decode. */
	@CheckReturnValue
	@Nullable
	private static String literalOf(@Nonnull DetailAST literal) {
		final var text = literal.getText();
		return text.indexOf('\\') < 0 ? text.substring(1, text.length() - 1) : null;
	}

	/**
	 * The text every method name an unknown {@code value} may spell ends with: its last operand's
	 * value when it is a concatenation whose last operand is known and holds none of the
	 * {@code #}, {@code (} and {@code )} that set a class or parameter list apart, else the empty
	 * string. {@code imported} holds the simple names the file's single-type imports bind.
	 */
	@CheckReturnValue
	@Nonnull
	static String suffixOf(@Nonnull DetailAST value, @Nonnull Set<String> imported) {
		final var node = AstQuery.unwrapParensAndExpr(value);
		if (node.getType() != TokenTypes.PLUS)
			return "";
		final var last = valueOf(AstQuery.unwrapParensAndExprFromEnd(node.getLastChild()), imported, new HashSet<>());
		if (last == null || last.chars().anyMatch(c -> DELIMITERS.indexOf(c) >= 0))
			return "";
		return last.stripTrailing();
	}

	/**
	 * The type the file declares once under the simple name {@code name}, or null when it declares
	 * none or several, or a single-type import in {@code imported} spells the name too.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST typeNamed(@Nonnull DetailAST anywhere, @Nonnull String name, @Nonnull Set<String> imported) {
		if (imported.contains(name))
			return null;
		var root = anywhere;
		while (root.getParent() != null)
			root = root.getParent();
		DetailAST found = null;
		for (var type : AstQuery.collectMatching(root, ast -> TYPE_DEFINITIONS.contains(ast.getType()))) {
			if (!name.equals(type.findFirstToken(TokenTypes.IDENT).getText()))
				continue;

			if (found != null)
				return null;
			found = type;
		}
		return found;
	}

	/**
	 * The string {@code value}, a {@code @MethodSource} value, spells, or null when the file alone
	 * cannot tell. {@code imported} holds the simple names the file's single-type imports bind.
	 */
	@CheckReturnValue
	@Nullable
	static String valueOf(@Nonnull DetailAST value, @Nonnull Set<String> imported) {
		return valueOf(value, imported, new HashSet<>());
	}

	@CheckReturnValue
	@Nullable
	private static String valueOf(@Nonnull DetailAST value, @Nonnull Set<String> imported, @Nonnull Set<DetailAST> reading) {
		final var node = AstQuery.unwrapParensAndExpr(value);
		return switch (node.getType()) {
			case TokenTypes.DOT -> {
				final var qualifier = node.getFirstChild();
				if (qualifier.getType() != TokenTypes.IDENT)
					yield null;
				final var type = typeNamed(node, qualifier.getText(), imported);
				yield type == null ? null : constantOf(fieldOf(type, node.getLastChild().getText()), imported, reading);
			}
			case TokenTypes.IDENT -> constantOf(bindingOf(node), imported, reading);
			case TokenTypes.PLUS -> {
				final var left = valueOf(AstQuery.unwrapParensAndExpr(node.getFirstChild()), imported, reading);
				final var right = valueOf(AstQuery.unwrapParensAndExprFromEnd(node.getLastChild()), imported, reading);
				yield left == null || right == null ? null : left + right;
			}
			case TokenTypes.STRING_LITERAL -> literalOf(node);
			default -> null;
		};
	}

	private MethodSourceConstants() {
	}
}