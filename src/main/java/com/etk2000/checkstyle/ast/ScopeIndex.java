package com.etk2000.checkstyle.ast;

import com.etk2000.checkstyle.ProvenTypes;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * What the scopes of one file declare, by name, each scope read once when it is first asked about, so
 * looking a name up takes work independent of how much the scope holds.
 */
public final class ScopeIndex {
	@CheckReturnValue
	@Nonnull
	private static Map<String, List<DetailAST>> byName(
			@Nonnull DetailAST scope, @Nonnull Predicate<DetailAST> declares
	) {
		final var byName = new HashMap<String, List<DetailAST>>();
		collect(scope, declares, byName);
		return byName;
	}

	private static void collect(
			@Nonnull DetailAST scope,
			@Nonnull Predicate<DetailAST> declares,
			@Nonnull Map<String, List<DetailAST>> byName
	) {
		for (var child = scope.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var ident = declares.test(child) ? child.findFirstToken(TokenTypes.IDENT) : null;
			if (ident != null)
				byName.computeIfAbsent(ident.getText(), name -> new ArrayList<>(1)).add(child);
		}
	}

	/**
	 * Whether {@code node} declares a variable, an enum constant included, which is a field of its enum
	 * (JLS 8.9.1) and spells no type. The {@code TYPE} test separates a declaring resource from a
	 * try-with-resources reference to an existing variable, which carries the same identifier without
	 * binding it.
	 */
	@CheckReturnValue
	private static boolean declaresVariable(@Nonnull DetailAST node) {
		return switch (node.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> true;
			case TokenTypes.PARAMETER_DEF, TokenTypes.RECORD_COMPONENT_DEF, TokenTypes.RESOURCE,
			     TokenTypes.VARIABLE_DEF -> node.findFirstToken(TokenTypes.TYPE) != null;
			default -> false;
		};
	}

	@CheckReturnValue
	@Nonnull
	static ScopeIndex of(@Nonnull DetailAST node) {
		return ProvenTypes.scopeIndex(AstQuery.fileRoot(node));
	}

	private final Map<DetailAST, Map<String, List<DetailAST>>> caseGroupVariables = new HashMap<>(),
			types = new HashMap<>(), variables = new HashMap<>();

	@CheckReturnValue
	@Nonnull
	List<DetailAST> caseGroupVariables(@Nonnull DetailAST switchNode, @Nonnull String name) {
		return caseGroupVariables.computeIfAbsent(switchNode, key -> {
			final var byName = new HashMap<String, List<DetailAST>>();
			for (var group = key.getFirstChild(); group != null; group = group.getNextSibling()) {
				final var statements =
						group.getType() == TokenTypes.CASE_GROUP ? group.findFirstToken(TokenTypes.SLIST) : null;
				if (statements != null)
					collect(statements, ScopeIndex::declaresVariable, byName);
			}
			return byName;
		}).getOrDefault(name, List.of());
	}

	/**
	 * The body of the type named {@code name} that {@code scope}, a block, a body or the file, itself
	 * declares, or null. With {@code upTo}, a child of {@code scope}, only the declarations up to and
	 * including it count: a local class is in scope from its own declaration on (JLS 6.3).
	 */
	@CheckReturnValue
	@Nullable
	public DetailAST typeBody(@Nonnull DetailAST scope, @Nonnull String name, @Nullable DetailAST upTo) {
		for (var typeDef : types(scope, name)) {
			// the two spans are disjoint, so any position in each orders them without a walk of upTo's subtree
			if (upTo == null || typeDef == upTo
					|| DocComments.position(typeDef.findFirstToken(TokenTypes.IDENT)) < DocComments.position(upTo))
				return typeDef.findFirstToken(TokenTypes.OBJBLOCK);
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	List<DetailAST> types(@Nonnull DetailAST scope, @Nonnull String name) {
		return switch (scope.getType()) {
			case TokenTypes.COMPILATION_UNIT, TokenTypes.OBJBLOCK, TokenTypes.SLIST -> types
					.computeIfAbsent(scope, key -> byName(key, node -> TokenUtil.isTypeDeclaration(node.getType())))
					.getOrDefault(name, List.of());
			default -> List.of();
		};
	}

	@CheckReturnValue
	@Nonnull
	List<DetailAST> variables(@Nonnull DetailAST scope, @Nonnull String name) {
		return variables.computeIfAbsent(scope, key -> byName(key, ScopeIndex::declaresVariable))
				.getOrDefault(name, List.of());
	}
}