package com.etk2000.checkstyle.ast;

import com.etk2000.checkstyle.JavaNaming;
import com.etk2000.checkstyle.ProvenTypes;
import com.etk2000.checkstyle.ReflectionUtil;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Resolves a name to a type, from the same file where possible and by reflection otherwise.
 *
 * @apiNote These answers are a best effort, not the JLS: same-file overloads are picked by arity,
 *          the scope ascent is name-blind past an ancestor homonym, and a type parameter can
 *          resolve to an unrelated imported class of the same name. A {@code null} means
 *          "unknown", never "no such type". So an answer from here must not on its own gate a
 *          rewrite of user source, which {@code config/checkstyle/import-control.xml} enforces by
 *          barring the fix package from importing this class.
 */
public final class AstResolve {
	/**
	 * A name that some scope binds. A null {@code typeName} means the binder is there but its
	 * type cannot be spelled.
	 */
	private record Binding(@Nullable String typeName, @Nullable DetailAST declarator) {}

	/** A condition read for the patterns it introduces when it evaluates to {@code whenTrue}. */
	private record Condition(@Nonnull DetailAST node, boolean whenTrue) {}

	/** The bare name a {@code var} declarator is initialized from, or null for any other declarator. */
	@CheckReturnValue
	@Nullable
	public static DetailAST aliasSource(@Nullable DetailAST declarator) {
		if (declarator == null
				|| declarator.getType() != TokenTypes.RESOURCE && declarator.getType() != TokenTypes.VARIABLE_DEF)
			return null;

		final var type = declarator.findFirstToken(TokenTypes.TYPE);
		final var written = type == null ? null : type.getFirstChild();
		if (written == null || written.getType() != TokenTypes.IDENT || !"var".equals(written.getText()))
			return null;

		final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
		final var value = assign == null ? null : assign.getFirstChild();
		final var init = value != null && value.getType() == TokenTypes.EXPR ? value.getFirstChild() : value;
		return init != null && init.getType() == TokenTypes.IDENT ? init : null;
	}

	/**
	 * The type a {@code var} initialized from the bare name {@code ident} takes, as javac infers it:
	 * the type of the pattern or the variable the name reads, an array for a varargs parameter, and
	 * through as many such copies as lead back to one. Null where that variable's own type is not
	 * written either, as a naked lambda parameter's is not, and on a declarator that reads itself,
	 * which javac rejects.
	 */
	@CheckReturnValue
	@Nullable
	private static String aliasTypeName(@Nonnull DetailAST ident) {
		final var seen = new HashSet<DetailAST>();
		for (var source = ident; ; ) {
			final var name = source.getText();
			final var pattern = patternVariableInScope(source, name);
			if (pattern != null)
				return patternTypeName(pattern);

			final var binding = variableBinding(source, name);
			if (binding == null || patternMayBindAcrossClassBody(source, name, binding)
					|| !seen.add(binding.declarator()))
				return null;

			final var declared = valueTypeName(binding);
			final var next = declared == null ? aliasSource(binding.declarator()) : null;
			if (next == null) {
				return declared != null || binding.declarator() == null
						? declared
						: varargsTypeName(binding.declarator());
			}
			source = next;
		}
	}

	/**
	 * The binding of {@code varName} among {@code scope}'s direct children, or null when nothing
	 * there binds it. A non-null {@code origin} restricts the answer to the declarators already in
	 * scope there, which is what a frame handing out its names one statement at a time needs; a
	 * frame binding its names across the whole of itself, as parameters and fields do, passes null.
	 *
	 * <p>Where {@code origin} sits inside {@code scope}, the walk runs back from the child holding
	 * it, since nothing after that child is in scope and one scope never declares a name twice. A
	 * chain of {@code var} copies then reads each link in time independent of the block's length.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding bindingAmong(
			@Nullable DetailAST scope,
			@Nonnull String varName,
			@Nullable DetailAST origin
	) {
		if (scope == null)
			return null;

		var holder = origin;
		while (holder != null && holder.getParent() != scope)
			holder = holder.getParent();
		for (var child = holder; child != null; child = child.getPreviousSibling()) {
			if (bindsName(child, varName) && declaresBefore(child, origin))
				return new Binding(variableTypeName(child, varName), child);
		}
		if (holder != null)
			return null;

		for (var child = scope.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (bindsName(child, varName) && (origin == null || declaresBefore(child, origin)))
				return new Binding(variableTypeName(child, varName), child);
		}
		return null;
	}

	/**
	 * Whether {@code node} is a declarator introducing {@code varName}, an enum constant included,
	 * which is a field of its enum (JLS 8.9.1) and spells no type. The {@code TYPE} test separates a
	 * declaring resource from a try-with-resources reference to an existing variable, which carries
	 * the same identifier without binding it.
	 */
	@CheckReturnValue
	private static boolean bindsName(@Nonnull DetailAST node, @Nonnull String varName) {
		final var type = node.getType();
		if (type != TokenTypes.ENUM_CONSTANT_DEF && type != TokenTypes.PARAMETER_DEF && type != TokenTypes.RESOURCE
				&& type != TokenTypes.VARIABLE_DEF)
			return false;
		if (type != TokenTypes.ENUM_CONSTANT_DEF && node.findFirstToken(TokenTypes.TYPE) == null)
			return false;

		final var ident = node.findFirstToken(TokenTypes.IDENT);
		return ident != null && varName.equals(ident.getText());
	}

	/**
	 * The breaks {@code statement} holds. A lambda or class body is not entered, since no break
	 * leaves one.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> breaksIn(@Nonnull DetailAST statement) {
		final var breaks = new ArrayList<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(statement);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			switch (node.getType()) {
				case TokenTypes.LAMBDA, TokenTypes.OBJBLOCK -> {
				}
				case TokenTypes.LITERAL_BREAK -> breaks.add(node);
				default -> {
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						pending.push(child);
				}
			}
		}
		return breaks;
	}

	/**
	 * Whether a labeled break in {@code statement} ({@link #breaksIn}) leaves it for one of the
	 * labels {@code labeled} wraps it in, so the labeled statement can complete normally even where
	 * {@code statement} cannot (JLS 14.22). A break of a label inside {@code statement} stays in it,
	 * and one of a label further out leaves the labeled statement abruptly.
	 */
	@CheckReturnValue
	private static boolean breaksLabelOf(@Nonnull DetailAST labeled, @Nonnull DetailAST statement) {
		return breaksIn(statement).stream().anyMatch(exit -> {
			if (exit.findFirstToken(TokenTypes.IDENT) == null)
				return false;

			final var target = breakTarget(exit);
			return isWithin(target, labeled) && !isWithin(target, statement);
		});
	}

	/**
	 * Whether the unlabeled {@code breakStatement} targets a loop or {@code switch} written between
	 * it and {@code body}, {@code body} itself included, rather than the loop {@code body} belongs
	 * to. A break that is the whole of {@code body} targets that loop.
	 */
	@CheckReturnValue
	private static boolean breaksNestedTarget(@Nonnull DetailAST breakStatement, @Nonnull DetailAST body) {
		for (var node = breakStatement; ; node = node.getParent()) {
			final var type = node.getType();
			if (type == TokenTypes.LITERAL_DO || type == TokenTypes.LITERAL_FOR || type == TokenTypes.LITERAL_SWITCH
					|| type == TokenTypes.LITERAL_WHILE)
				return true;
			if (node == body)
				return false;
		}
	}

	/**
	 * The labeled statement the labeled {@code breakStatement} leaves (JLS 14.15): the nearest one
	 * enclosing it with its label, since no label repeats one it is nested in (JLS 14.7). Labels are
	 * a namespace of their own, so a variable of the same name has no part in it. One always
	 * encloses it, since javac rejects a break of a label that does not.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST breakTarget(@Nonnull DetailAST breakStatement) {
		final var label = breakStatement.findFirstToken(TokenTypes.IDENT).getText();
		var node = breakStatement.getParent();
		while (node.getType() != TokenTypes.LABELED_STAT || !label.equals(node.getFirstChild().getText()))
			node = node.getParent();
		return node;
	}

	/**
	 * The return type of {@code call}, resolved either as a same-file method or by reflecting on
	 * the receiver's type. A receiver that resolves to a same-file type yields null unless the call
	 * reads a record component: the classpath cannot confirm its other members.
	 */
	@CheckReturnValue
	@Nullable
	private static String callReturnTypeName(
			@Nonnull DetailAST call,
			@Nullable String packageName,
			@Nonnull Set<String> imports
	) {
		final var first = call.getFirstChild();
		if (first == null)
			return null;

		final var elist = call.findFirstToken(TokenTypes.ELIST);
		final var arity = elist == null ? 0 : AstQuery.countArguments(elist);

		if (first.getType() == TokenTypes.IDENT)
			return resolveSameFileMethodReturnType(call, first.getText(), arity);

		if (first.getType() != TokenTypes.DOT)
			return null;

		final var methodName = AstText.lastIdent(first);
		final var qualifier = first.getFirstChild();
		if (methodName != null && qualifier != null) {
			// the receiver walk below has an arm for neither qualifier, and would answer unknown for
			// a method this file can read
			if (qualifier.getType() == TokenTypes.LITERAL_THIS)
				return resolveSameFileMethodReturnType(call, methodName, arity);

			if (qualifier.getType() == TokenTypes.LITERAL_SUPER) {
				final var body = enclosingBody(call);
				return body == null ? null : inheritedMethodReturnType(body, methodName, arity);
			}
		}

		final var receiverType = getReceiverTypeName(call, packageName, imports);
		if (methodName == null || receiverType == null)
			return null;

		final var fqcn = ReflectionUtil.resolveClassName(receiverType, packageName, imports);
		if (fqcn != null)
			return ReflectionUtil.getMethodReturnTypeName(fqcn, methodName, arity);

		return arity == 0 ? recordComponentTypeName(call, receiverType, methodName) : null;
	}

	/**
	 * Whether {@code statement} cannot complete normally (JLS 14.22), as far as it is read here: a
	 * {@code return}, {@code throw}, {@code break}, {@code continue} or {@code yield}, a block whose
	 * last statement cannot, an {@code if} with an {@code else} where neither branch can, and a
	 * labeled statement whose statement cannot and that no break of its label leaves
	 * ({@link #breaksLabelOf}). Any other statement answers false, which leaves a pattern after it out
	 * of scope.
	 */
	@CheckReturnValue
	private static boolean cannotCompleteNormally(@Nullable DetailAST statement) {
		final var pending = new ArrayDeque<DetailAST>();
		if (statement != null)
			pending.push(statement);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			switch (node.getType()) {
				case TokenTypes.LABELED_STAT -> {
					if (breaksLabelOf(node, node.getLastChild()))
						return false;
					pending.push(node.getLastChild());
				}
				case TokenTypes.LITERAL_BREAK, TokenTypes.LITERAL_CONTINUE, TokenTypes.LITERAL_RETURN,
				     TokenTypes.LITERAL_THROW, TokenTypes.LITERAL_YIELD -> {
				}
				case TokenTypes.LITERAL_IF -> {
					final var otherwise = node.findFirstToken(TokenTypes.LITERAL_ELSE);
					if (otherwise == null)
						return false;
					pending.push(ifBranch(node));
					pending.push(otherwise.getFirstChild());
				}
				case TokenTypes.SLIST -> {
					final var last = node.getLastChild();
					final var lastStatement =
							last != null && last.getType() == TokenTypes.RCURLY ? last.getPreviousSibling() : last;
					if (lastStatement == null)
						return false;
					pending.push(lastStatement);
				}
				default -> {
					return false;
				}
			}
		}
		return statement != null;
	}

	/**
	 * The pattern declaring {@code varName} among the patterns of the {@code case} label
	 * {@code literalCase}, its record components included, or else among those its guard
	 * introduces when true.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST caseLabelPattern(@Nonnull DetailAST literalCase, @Nonnull String varName) {
		for (var label = literalCase.getFirstChild(); label != null; label = label.getNextSibling()) {
			final var guard =
					label.getType() == TokenTypes.PATTERN_DEF ? label.findFirstToken(TokenTypes.LITERAL_WHEN) : null;
			final var found = patternDeclaring(guard == null ? label : guard.getFirstChild(), varName);
			if (found != null)
				return found;
			final var guarded = guard == null ? null : patternVariableWhen(guard.getLastChild(), true, varName);
			if (guarded != null)
				return guarded;
		}
		return null;
	}

	@CheckReturnValue
	private static int countParameters(@Nonnull DetailAST parameters) {
		var count = 0;
		for (var child = parameters.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.PARAMETER_DEF)
				++count;
		}
		return count;
	}

	/**
	 * The return type the body {@code objBlock} declares for {@code methodName} at {@code arity}.
	 * Null when it declares no such overload, when the one it declares spells a return type
	 * {@link #getTypeName} cannot name, or when two overloads at that arity disagree.
	 */
	@CheckReturnValue
	@Nullable
	private static String declaredMethodReturnTypeIn(
			@Nonnull DetailAST objBlock, @Nonnull String methodName, int arity
	) {
		String matched = null;
		for (var child = objBlock.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.METHOD_DEF)
				continue;
			final var ident = child.findFirstToken(TokenTypes.IDENT);
			if (ident == null || !methodName.equals(ident.getText()))
				continue;
			final var params = child.findFirstToken(TokenTypes.PARAMETERS);
			if ((params == null ? 0 : countParameters(params)) != arity)
				continue;
			final var typeNode = child.findFirstToken(TokenTypes.TYPE);
			final var typeName = typeNode == null ? null : getTypeName(typeNode);
			if (typeName == null)
				continue;
			if (matched != null && !matched.equals(typeName))
				return null;
			matched = typeName;
		}
		return matched;
	}

	/**
	 * The body of a type {@code name} names by being declared in an enclosing scope of {@code scope}.
	 * A block's local class counts only from its own declaration on (JLS 6.3).
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST declaredTypeBody(@Nonnull DetailAST scope, @Nonnull String name) {
		for (DetailAST frame = scope, inner = null; frame != null; inner = frame, frame = frame.getParent()) {
			final var upTo = frame.getType() == TokenTypes.SLIST ? inner : null;
			for (var child = frame.getFirstChild(); child != null; child = child.getNextSibling()) {
				final var type = child.getType();
				final var isTypeDef = type == TokenTypes.CLASS_DEF || type == TokenTypes.ENUM_DEF
						|| type == TokenTypes.INTERFACE_DEF || type == TokenTypes.RECORD_DEF
						|| type == TokenTypes.ANNOTATION_DEF;
				final var ident = isTypeDef ? child.findFirstToken(TokenTypes.IDENT) : null;
				if (ident != null && name.equals(ident.getText()))
					return child.findFirstToken(TokenTypes.OBJBLOCK);
				if (child == upTo)
					break;
			}
		}

		final var def = sameFileClassDef(scope, name);
		return def == null ? null : def.findFirstToken(TokenTypes.OBJBLOCK);
	}

	/**
	 * Whether {@code declarator} already binds its name where {@code origin} sits. A local's scope
	 * starts at its own declarator (JLS 6.3), so one written further down the block binds nothing
	 * at {@code origin} and the name there still belongs to whatever encloses the block.
	 *
	 * <p>The name token answers rather than the declaration's start, for two reasons: the two
	 * declarators of {@code int a = 0, b = 1} report the same start, and an {@code origin} inside a
	 * declarator's own initializer sits past its name, which is where its scope has already begun.
	 */
	@CheckReturnValue
	private static boolean declaresBefore(@Nonnull DetailAST declarator, @Nonnull DetailAST origin) {
		final var ident = declarator.findFirstToken(TokenTypes.IDENT);
		if (ident == null)
			return true;

		final var line = AstQuery.firstLine(origin);
		return ident.getLineNo() == line
				? ident.getColumnNo() <= AstQuery.firstColumn(origin)
				: ident.getLineNo() < line;
	}

	/**
	 * The binding of {@code varName} a statement group of the switch before {@code caseGroup}
	 * declares, the nearest first. A switch block is one scope for its locals, so a local of an
	 * earlier group stays in scope in every later one, as javac reads it.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding earlierCaseGroupBinding(@Nonnull DetailAST caseGroup, @Nonnull String varName) {
		for (var earlier = caseGroup.getPreviousSibling(); earlier != null; earlier = earlier.getPreviousSibling()) {
			final var binding = bindingAmong(earlier.findFirstToken(TokenTypes.SLIST), varName, null);
			if (binding != null)
				return binding;
		}
		return null;
	}

	/**
	 * The type of the value an array access reads: the array expression's type with one dimension
	 * stripped.
	 */
	@CheckReturnValue
	@Nullable
	private static String elementTypeName(
			@Nonnull DetailAST indexOp,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		final var array = indexOp.getFirstChild();
		if (array == null)
			return null;

		final var arrayType = expressionTypeName(array, packageName, imports, memo, depth);
		return arrayType != null && arrayType.endsWith("[]")
				? arrayType.substring(0, arrayType.length() - 2)
				: null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST enclosingBody(@Nonnull DetailAST node) {
		for (var frame = node.getParent(); frame != null; frame = frame.getParent()) {
			if (frame.getType() == TokenTypes.OBJBLOCK)
				return frame;
		}
		return null;
	}

	/**
	 * The name of the type parameter {@code name} that {@code node} or the nearest declaration
	 * enclosing it introduces, so a nested declaration's own {@code A} shadows an outer one, or null
	 * when none does.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST enclosingTypeParameter(@Nonnull DetailAST node, @Nonnull String name) {
		for (var scope = node; scope != null; scope = scope.getParent()) {
			final var parameters = scope.findFirstToken(TokenTypes.TYPE_PARAMETERS);
			for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
				final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
						? parameter.findFirstToken(TokenTypes.IDENT)
						: null;
				if (ident != null && name.equals(ident.getText()))
					return ident;
			}
		}
		return null;
	}

	/**
	 * The type name of the value {@code expr} evaluates to, or null when this file's scope cannot
	 * determine it. The answer is spelled the way {@link ReflectionUtil#resolveClassName} accepts:
	 * either a simple name the file's imports resolve, or an already-qualified one. An array reads
	 * as {@code Foo[]} when it comes from a declaration, but reflection spells a method's array
	 * return in JVM form ({@code [Ljava.lang.String;}), so a caller testing for arrays must accept
	 * both.
	 */
	@CheckReturnValue
	@Nullable
	public static String expressionTypeName(
			@Nonnull DetailAST expr,
			@Nullable String packageName,
			@Nonnull Set<String> imports
	) {
		return expressionTypeName(expr, packageName, imports, new IdentityHashMap<>(), 0);
	}

	/**
	 * The memoized body of {@link #expressionTypeName}. {@code memo} is both the cycle guard and
	 * the work cache, and it has to be both:
	 *
	 * <ul>
	 *     <li>a name can resolve through itself, as in {@code for (var items : items)} where the
	 *     iterable is a field the loop variable shadows. The scope walk counts the loop variable as
	 *     in scope over its own iterable, so it hands back the loop's own declarator and the
	 *     resolution re-enters on the same node;</li>
	 *     <li>{@link #ternaryTypeName} resolves both branches, so a chain of
	 *     {@code var v = c ? u : u;} doubles the work per level and costs 2^n without a cache.</li>
	 * </ul>
	 *
	 * <p>A node already in progress is held as a null value, and answers null: this class's
	 * "unknown". So does a read {@link ProvenTypes#MAX_DEPTH} reads deep ({@code depth}), since each
	 * one recurses and a long enough chain of names would overflow the stack.
	 */
	@CheckReturnValue
	@Nullable
	private static String expressionTypeName(
			@Nonnull DetailAST expr,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		final var node = AstQuery.unwrapParensAndExpr(expr);
		if (node == null || depth >= ProvenTypes.MAX_DEPTH)
			return null;
		if (memo.containsKey(node)) {
			final var cached = memo.get(node);
			return cached == null ? null : cached.orElse(null);
		}

		memo.put(node, null);
		final var resolved = switch (node.getType()) {
			case TokenTypes.DOT -> fieldAccessTypeName(node, packageName, imports);
			case TokenTypes.IDENT -> identTypeName(node, packageName, imports, memo, depth + 1);
			case TokenTypes.INDEX_OP -> elementTypeName(node, packageName, imports, memo, depth + 1);
			case TokenTypes.METHOD_CALL -> callReturnTypeName(node, packageName, imports);
			case TokenTypes.QUESTION -> ternaryTypeName(node, packageName, imports, memo, depth + 1);
			case TokenTypes.TYPECAST -> {
				final var type = node.findFirstToken(TokenTypes.TYPE);
				yield type == null ? null : getTypeName(type);
			}
			default -> null;
		};
		memo.put(node, Optional.ofNullable(resolved));
		return resolved;
	}

	/**
	 * The declared type of the field {@code dot} reads, for the qualifier shapes whose owning type
	 * this file can name: {@code this.f}, {@code Outer.this.f}, and {@code Type.F} or
	 * {@code variable.f} where the owner is declared in this file.
	 */
	@CheckReturnValue
	@Nullable
	private static String fieldAccessTypeName(
			@Nonnull DetailAST dot,
			@Nullable String packageName,
			@Nonnull Set<String> imports
	) {
		final var qualifier = dot.getFirstChild();
		final var field = dot.getLastChild();
		if (qualifier == null || field == null || qualifier == field || field.getType() != TokenTypes.IDENT)
			return null;
		final var fieldName = field.getText();

		if (qualifier.getType() == TokenTypes.LITERAL_THIS)
			return resolveSameFileFieldType(dot, null, fieldName);

		// Outer.this.f: the inner DOT holds the outer type name and the `this`
		if (qualifier.getType() == TokenTypes.DOT) {
			final var outer = qualifier.getFirstChild();
			return qualifier.getLastChild().getType() == TokenTypes.LITERAL_THIS
					&& outer != null && outer.getType() == TokenTypes.IDENT
					? resolveSameFileFieldType(dot, outer.getText(), fieldName)
					: null;
		}

		if (qualifier.getType() != TokenTypes.IDENT)
			return null;

		// JLS 6.4.2 obscuring: a variable hides a type of the same name, so the binding is asked
		// first even for a capitalised qualifier, which otherwise reads as a type name
		final var qualifierName = qualifier.getText();
		final var ownerType = resolveVariableType(dot, qualifierName);
		if (ownerType != null)
			return resolveSameFileFieldType(dot, ownerType, fieldName);

		// with no binding, only a type name is left to try; reading a lowercase qualifier as one
		// would make resolveSameFileFieldType answer off the *enclosing* class instead. A binding
		// whose type is not written still obscures the type
		return JavaNaming.looksLikeType(qualifierName)
				&& !variableIsBound(dot, qualifierName)
				? resolveSameFileFieldType(dot, qualifierName, fieldName)
				: null;
	}

	/**
	 * The binding of {@code fieldName} on the type whose body is {@code objBlock}, whether declared
	 * there, declared as one of a record's components, or inherited from a same-file supertype.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding fieldBindingIn(@Nonnull DetailAST objBlock, @Nonnull String fieldName) {
		final var own = ownFieldBinding(objBlock, fieldName);
		return own != null ? own : inheritedFieldBinding(objBlock, fieldName);
	}

	/**
	 * The declarator of the field {@code fieldName} on the type whose body is {@code objBlock}
	 * ({@link #fieldBindingIn}): a field's {@code VARIABLE_DEF} or a record's component, or null when
	 * the body neither declares nor inherits one from a same-file supertype.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST fieldDeclaratorIn(@Nonnull DetailAST objBlock, @Nonnull String fieldName) {
		final var binding = fieldBindingIn(objBlock, fieldName);
		return binding == null ? null : binding.declarator();
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST fileRoot(@Nonnull DetailAST node) {
		var root = node;
		while (root.getParent() != null)
			root = root.getParent();
		return root;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findEnclosingClassDef(@Nonnull DetailAST node) {
		for (var p = node.getParent(); p != null; p = p.getParent()) {
			final var t = p.getType();
			if (t == TokenTypes.CLASS_DEF || t == TokenTypes.INTERFACE_DEF
					|| t == TokenTypes.ENUM_DEF || t == TokenTypes.RECORD_DEF)
				return p;
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findInnerClassDef(@Nonnull DetailAST classDef, @Nonnull String className) {
		final var objBlock = classDef.findFirstToken(TokenTypes.OBJBLOCK);
		if (objBlock == null)
			return null;
		for (var child = objBlock.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var t = child.getType();
			if (t != TokenTypes.CLASS_DEF && t != TokenTypes.INTERFACE_DEF
					&& t != TokenTypes.ENUM_DEF && t != TokenTypes.RECORD_DEF)
				continue;
			final var ident = child.findFirstToken(TokenTypes.IDENT);
			if (ident != null && className.equals(ident.getText()))
				return child;
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findSameFileClassDef(@Nonnull DetailAST node, @Nonnull String className) {
		for (var enclosing = findEnclosingClassDef(node); enclosing != null; enclosing = findEnclosingClassDef(enclosing)) {
			final var found = findInnerClassDef(enclosing, className);
			if (found != null)
				return found;
		}
		for (var child = fileRoot(node).getFirstChild(); child != null; child = child.getNextSibling()) {
			final var t = child.getType();
			if (t == TokenTypes.CLASS_DEF || t == TokenTypes.INTERFACE_DEF
					|| t == TokenTypes.ENUM_DEF || t == TokenTypes.RECORD_DEF) {
				final var ident = child.findFirstToken(TokenTypes.IDENT);
				if (ident != null && className.equals(ident.getText()))
					return child;
			}
		}
		return null;
	}

	/**
	 * The first non-null answer {@code probe} gives for a body in {@code roots} or one they inherit
	 * from as {@code supertypes} lists it, or null when none answers. Bodies are probed depth first in
	 * the order they are listed, each once ({@code visited}), so a same-file inheritance cycle, which
	 * does not compile but parses, terminates. The bodies still to read are kept on a stack of the
	 * walk's own, so a hierarchy of any depth cannot overflow the thread's.
	 */
	@Nullable
	public static <T> T firstInHierarchy(
			@Nonnull List<DetailAST> roots,
			@Nonnull Function<DetailAST, List<DetailAST>> supertypes,
			@Nonnull Set<DetailAST> visited,
			@Nonnull Function<DetailAST, T> probe
	) {
		final var pending = new ArrayDeque<Iterator<DetailAST>>();
		pending.push(roots.iterator());
		while (!pending.isEmpty()) {
			final var level = pending.peek();
			if (!level.hasNext()) {
				pending.pop();
				continue;
			}

			final var body = level.next();
			if (!visited.add(body))
				continue;

			final var answer = probe.apply(body);
			if (answer != null)
				return answer;

			pending.push(supertypes.apply(body).iterator());
		}
		return null;
	}

	/**
	 * The element type a for-each binding takes, for the case its own declaration cannot spell:
	 * {@code for (var row : grid)} over a {@code char[][]} binds {@code row} to {@code char[]}.
	 * Only an array iterable answers; a {@code Collection}'s element type lives in a type argument
	 * the loop header does not carry.
	 */
	@CheckReturnValue
	@Nullable
	private static String forEachElementTypeName(
			@Nonnull DetailAST declarator,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		final var clause = declarator.getParent();
		if (clause == null || clause.getType() != TokenTypes.FOR_EACH_CLAUSE)
			return null;

		// a COLON sits between the declarator and the iterable, so the EXPR is not the next sibling
		var iterable = declarator.getNextSibling();
		while (iterable != null && iterable.getType() != TokenTypes.EXPR)
			iterable = iterable.getNextSibling();
		if (iterable == null)
			return null;

		final var iterableType = expressionTypeName(iterable, packageName, imports, memo, depth);
		return iterableType != null && iterableType.endsWith("[]")
				? iterableType.substring(0, iterableType.length() - 2)
				: null;
	}

	/**
	 * Finds the type name of the receiver in a dotted method call.
	 * For {@code obj.method()}, finds the declared type of {@code obj}
	 * (field, parameter, or local variable).
	 * For {@code Type.method()}, returns {@code Type} directly (static call), unless a variable of
	 * that name is in scope, a statically imported enum constant included, which obscures the type
	 * and answers with its own declared type. Where that type is unknown, or a static import may
	 * bring the name in as something else, the answer is {@code null}.
	 * For chained calls, returns {@code null};
	 * use {@link #getReceiverTypeName(DetailAST, String, Set)} for chain resolution.
	 *
	 * <p>Deliberately package-private: it is the base case the 3-argument overload loops on, and
	 * its {@code null} for a chain reads as "unknown", which several detectors treat as "fire".
	 * A caller outside this package that reached for the obvious single-argument form would get
	 * the fail-open answer.
	 */
	@CheckReturnValue
	@Nullable
	static String getReceiverTypeName(@Nonnull DetailAST methodCall) {
		final var firstChild = methodCall.getFirstChild();
		if (firstChild == null || firstChild.getType() != TokenTypes.DOT)
			return null;

		final var receiver = firstChild.getFirstChild();
		if (receiver == null)
			return null;

		if (receiver.getType() == TokenTypes.DOT) {
			final var qualifier = receiver.getFirstChild();
			if (qualifier == null || qualifier.getType() != TokenTypes.LITERAL_THIS)
				return null;

			// resolved as a field, not through resolveVariableType: `this.` is required
			// precisely when a local or parameter shadows the field, and that shadow must
			// not be what answers here
			final var fieldName = qualifier.getNextSibling();
			return fieldName == null || fieldName.getType() != TokenTypes.IDENT
					? null
					: resolveSameFileFieldType(methodCall, null, fieldName.getText());
		}

		if (receiver.getType() != TokenTypes.IDENT)
			return null;

		// JLS 6.4.2 obscuring: a binder whose type cannot be spelled still obscures, so it answers
		// "unknown" rather than letting the name fall through to the type reading
		final var receiverName = receiver.getText();
		final var bound = resolveVariableType(methodCall, receiverName);
		if (bound != null)
			return bound;
		if (variableIsBound(methodCall, receiverName))
			return null;

		// a statically imported constant is a variable in scope, which a name reads as ahead of a
		// type (JLS 6.5.2)
		final var imported = staticImportedEnumConstantTypeName(methodCall, receiverName);
		if (imported != null)
			return imported;
		if (staticImportMayBind(methodCall, receiverName))
			return null;

		return JavaNaming.looksLikeType(receiverName) ? receiverName : null;
	}

	/**
	 * Like {@link #getReceiverTypeName(DetailAST)} but also resolves
	 * chained method calls (e.g. {@code fragment.requireView().findViewById()})
	 * by walking the chain and using reflection to resolve intermediate return types.
	 * Each type a chain link is called on is read through {@code resolver}, which
	 * answers the fully qualified name a simple one denotes or null.
	 */
	@CheckReturnValue
	@Nullable
	public static String getReceiverTypeName(
			@Nonnull DetailAST methodCall, @Nonnull Function<String, String> resolver
	) {
		// iterative rather than recursive, so a very long chain cannot overflow the stack
		final var methodNames = new ArrayDeque<String>();
		final var argCounts = new ArrayDeque<Integer>();
		var current = methodCall;
		String baseType;
		while (true) {
			final var simple = getReceiverTypeName(current);
			if (simple != null) {
				baseType = simple;
				break;
			}
			final var firstChild = current.getFirstChild();
			if (firstChild == null || firstChild.getType() != TokenTypes.DOT)
				return null;
			final var receiver = firstChild.getFirstChild();
			if (receiver == null || receiver.getType() != TokenTypes.METHOD_CALL)
				return null;
			final var innerDot = receiver.getFirstChild();
			if (innerDot == null || innerDot.getType() != TokenTypes.DOT)
				return null;
			final var innerMethodName = AstText.lastIdent(innerDot);
			if (innerMethodName == null)
				return null;
			methodNames.push(innerMethodName);
			final var innerArgs = receiver.findFirstToken(TokenTypes.ELIST);
			argCounts.push(innerArgs == null ? 0 : AstQuery.countArguments(innerArgs));
			current = receiver;
		}

		var type = baseType;
		while (!methodNames.isEmpty()) {
			final var fqcn = resolver.apply(type);
			if (fqcn == null)
				return null;
			type = ReflectionUtil.getMethodReturnTypeName(fqcn, methodNames.pop(), argCounts.pop());
			if (type == null)
				return null;
		}
		return type;
	}

	/**
	 * {@link #getReceiverTypeName(DetailAST, Function)}, resolving each chain link's type through
	 * {@code packageName} and {@code imports} ({@link ReflectionUtil#resolveClassName}).
	 */
	@CheckReturnValue
	@Nullable
	public static String getReceiverTypeName(
			@Nonnull DetailAST methodCall,
			@Nullable String packageName,
			@Nonnull Set<String> imports
	) {
		return getReceiverTypeName(methodCall, name -> ReflectionUtil.resolveClassName(name, packageName, imports));
	}

	@CheckReturnValue
	@Nullable
	private static String getTypeName(@Nonnull DetailAST typeNode) {
		// descend through nested ARRAY_DECLARATORs; some AST shapes nest them
		// around the base type, others leave them as siblings of the base.
		var dimensions = 0;
		var inner = typeNode.getFirstChild();
		while (inner != null && inner.getType() == TokenTypes.ARRAY_DECLARATOR) {
			++dimensions;
			inner = inner.getFirstChild();
		}
		if (inner == null)
			return null;

		for (var sib = inner.getNextSibling(); sib != null; sib = sib.getNextSibling()) {
			if (sib.getType() == TokenTypes.ARRAY_DECLARATOR)
				++dimensions;
		}

		final var arraySuffix = "[]".repeat(dimensions);
		return switch (inner.getType()) {
			// dottedName walks the DOT chain only; FullIdent would also consume
			// sibling ARRAY_DECLARATOR/TYPE_ARGUMENTS and double-count brackets.
			case TokenTypes.DOT -> AstText.dottedName(inner) + arraySuffix;
			case TokenTypes.IDENT -> "var".equals(inner.getText()) ? null : inner.getText() + arraySuffix;
			// primitives have no methods, but primitive arrays are objects
			case TokenTypes.LITERAL_BOOLEAN, TokenTypes.LITERAL_BYTE,
			     TokenTypes.LITERAL_CHAR, TokenTypes.LITERAL_DOUBLE,
			     TokenTypes.LITERAL_FLOAT, TokenTypes.LITERAL_INT,
			     TokenTypes.LITERAL_LONG, TokenTypes.LITERAL_SHORT ->
					dimensions == 0 ? null : inner.getText() + arraySuffix;
			default -> null;
		};
	}

	/**
	 * The pattern of {@code scope} declaring {@code varName} whose scope (JLS 6.3.1, 6.3.2) holds
	 * {@code previous}, the child of {@code scope} the read sits under. A condition governs the
	 * right operand of its {@code &&} when true and of its {@code ||} when false, an {@code if}'s
	 * then-branch and a {@code ?:}'s first arm when true, the {@code else} and the second arm when
	 * false, a {@code while} body, and a basic {@code for}'s body and update, when true; a
	 * {@code do} body is not in scope of its condition. A {@code case} label's pattern, and what its
	 * guard introduces when true, governs the guard and the rule or statement group. In a block, an
	 * earlier statement introduces patterns into the statements after it
	 * ({@link #patternIntroducedBy}), read through {@code introduced}, the file's memo for
	 * {@code varName} ({@link ProvenTypes#introducedPatterns}).
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST governingPattern(
			@Nonnull DetailAST scope,
			@Nonnull DetailAST previous,
			@Nonnull String varName,
			@Nonnull Map<DetailAST, Optional<DetailAST>> introduced
	) {
		return switch (scope.getType()) {
			case TokenTypes.CASE_GROUP -> {
				DetailAST found = null;
				if (previous.getType() == TokenTypes.SLIST) {
					for (var child = scope.getFirstChild(); child != null && found == null; child = child.getNextSibling()) {
						if (child.getType() == TokenTypes.LITERAL_CASE)
							found = caseLabelPattern(child, varName);
					}
				}
				yield found;
			}
			// a parenthesized right operand is not the last child; the RPAREN is
			case TokenTypes.LAND, TokenTypes.LOR ->
					previous == AstQuery.unwrapParensAndExprFromEnd(scope.getLastChild())
							? patternVariableWhen(scope.getFirstChild(), scope.getType() == TokenTypes.LAND, varName)
							: null;

			case TokenTypes.LITERAL_FOR -> {
				final var condition = loopCondition(scope);
				yield condition == null || previous.getType() == TokenTypes.FOR_INIT
						|| previous.getType() == TokenTypes.FOR_CONDITION
						? null
						: patternVariableWhen(condition, true, varName);
			}
			case TokenTypes.LITERAL_IF -> {
				// the condition is identified by node, not by token type: a braceless body that is
				// an expression statement is an EXPR too, and must not read as the condition
				final var condition = scope.findFirstToken(TokenTypes.EXPR);
				yield previous == condition
						? null
						: patternVariableWhen(condition, previous.getType() != TokenTypes.LITERAL_ELSE, varName);
			}
			case TokenTypes.LITERAL_WHEN -> previous == scope.getLastChild() ? patternDeclaring(scope.getFirstChild(), varName) : null;
			case TokenTypes.LITERAL_WHILE -> {
				final var condition = scope.findFirstToken(TokenTypes.EXPR);
				yield previous == condition ? null : patternVariableWhen(condition, true, varName);
			}
			case TokenTypes.QUESTION -> {
				final var condition = AstQuery.unwrapParensAndExpr(scope.getFirstChild());
				if (previous == condition)
					yield null;

				var beforeColon = true;
				for (var child = scope.getFirstChild(); child != null && child != previous; child = child.getNextSibling()) {
					if (child.getType() == TokenTypes.COLON)
						beforeColon = false;
				}
				yield patternVariableWhen(scope.getFirstChild(), beforeColon, varName);
			}
			case TokenTypes.SLIST -> patternIntroducedBefore(previous, varName, introduced);
			case TokenTypes.SWITCH_RULE -> previous.getType() == TokenTypes.LITERAL_CASE ? null : caseLabelPattern(scope.getFirstChild(), varName);
			default -> null;
		};
	}

	@CheckReturnValue
	@Nullable
	private static String identTypeName(
			@Nonnull DetailAST ident,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		final var varName = ident.getText();

		final var inScopePattern = patternVariableInScope(ident, varName);
		if (inScopePattern != null)
			return patternTypeName(inScopePattern);

		final var binding = variableBinding(ident, varName);
		if (patternMayBindAcrossClassBody(ident, varName, binding))
			return null;
		if (binding == null)
			return patternVariableTypeName(ident, varName);

		final var declarator = binding.declarator();
		final var declared = valueTypeName(binding);
		if (declared != null)
			return declared;
		if (declarator == null)
			return null;

		final var varargs = varargsTypeName(declarator);
		if (varargs != null)
			return varargs;

		final var inferred = inferredVarTypeName(declarator, packageName, imports, memo, depth);
		return inferred != null ? inferred : forEachElementTypeName(declarator, packageName, imports, memo, depth);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST ifBranch(@Nonnull DetailAST ifStatement) {
		return ifStatement.findFirstToken(TokenTypes.RPAREN).getNextSibling();
	}

	@CheckReturnValue
	@Nullable
	private static String inferredVarTypeName(
			@Nonnull DetailAST declarator,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
		final var initializer = assign == null ? null : assign.getFirstChild();
		return initializer == null ? null : expressionTypeName(initializer, packageName, imports, memo, depth);
	}

	/**
	 * Whether {@code from}, sitting inside {@code clause}, is in a for-each's iterable, where the
	 * loop's own variable is not yet in scope (JLS 6.3, 14.14.2).
	 */
	@CheckReturnValue
	private static boolean inForEachIterable(@Nonnull DetailAST clause, @Nonnull DetailAST from) {
		if (clause.getType() != TokenTypes.FOR_EACH_CLAUSE)
			return false;

		var holder = from;
		while (holder != null && holder.getParent() != clause)
			holder = holder.getParent();
		return holder != null && holder.getType() == TokenTypes.EXPR;
	}

	/**
	 * The same-file bodies {@code objBlock} inherits members from. Two owners name their supertype
	 * somewhere other than an extends or implements clause, so {@link #supertypeBodies} finds nothing
	 * for either: an anonymous class's body hangs off a {@code LITERAL_NEW} and inherits the type the
	 * {@code new} names, and an enum constant's body subclasses the enum whose body encloses it.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<DetailAST> inheritedBodies(@Nonnull DetailAST objBlock) {
		final var owner = objBlock.getParent();
		if (owner == null)
			return List.of();

		return switch (owner.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> {
				final var enumBody = owner.getParent();
				yield enumBody == null || enumBody.getType() != TokenTypes.OBJBLOCK
						? List.of()
						: List.of(enumBody);
			}
			case TokenTypes.LITERAL_NEW -> {
				final var body = sameFileTypeBody(owner, AstText.findNewClassName(owner));
				yield body == null ? List.of() : List.of(body);
			}
			default -> supertypeBodies(objBlock);
		};
	}

	/**
	 * The binding of a field named {@code varName} on a same-file supertype of the class whose body
	 * is {@code objBlock}, at any depth, or null.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding inheritedFieldBinding(@Nonnull DetailAST objBlock, @Nonnull String varName) {
		return firstInHierarchy(
				inheritedBodies(objBlock),
				AstResolve::inheritedBodies,
				new HashSet<>(),
				superBlock -> bindingAmong(superBlock, varName, null)
		);
	}

	/**
	 * The body of a member type named {@code name} that {@code objBlock} inherits. Supertype names
	 * are resolved with {@link #declaredTypeBody} rather than {@link #sameFileTypeBody}, because the
	 * latter falls back to this walk with a fresh visited set, which a same-file inheritance cycle
	 * turns into unbounded recursion.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST inheritedMemberType(@Nonnull DetailAST objBlock, @Nonnull String name) {
		final Function<DetailAST, List<DetailAST>> supertypes =
				body -> supertypeBodies(body, AstResolve::declaredTypeBody);
		return firstInHierarchy(
				supertypes.apply(objBlock), supertypes, new HashSet<>(), superBody -> memberTypeBody(superBody, name)
		);
	}

	/**
	 * The declared return type of {@code methodName} at {@code arity} on a same-file supertype of
	 * the type whose body is {@code objBlock}, at any depth, or null.
	 */
	@CheckReturnValue
	@Nullable
	private static String inheritedMethodReturnType(
			@Nonnull DetailAST objBlock, @Nonnull String methodName, int arity
	) {
		return firstInHierarchy(
				inheritedBodies(objBlock),
				AstResolve::inheritedBodies,
				new HashSet<>(),
				superBlock -> declaredMethodReturnTypeIn(superBlock, methodName, arity)
		);
	}

	/**
	 * Whether a type enclosing {@code site}, or a same-file supertype of one, names a supertype this
	 * file does not declare, an anonymous class's {@code new} type included. A field that supertype
	 * passes down may shadow a static import (JLS 6.4.1), and nothing here reads it.
	 */
	@CheckReturnValue
	private static boolean inheritsFromOutsideTheFile(@Nonnull DetailAST site) {
		final var pending = new ArrayDeque<DetailAST>();
		for (var scope = site.getParent(); scope != null; scope = scope.getParent()) {
			if (scope.getType() == TokenTypes.OBJBLOCK)
				pending.push(scope);
		}

		final var seen = new HashSet<DetailAST>();
		while (!pending.isEmpty()) {
			final var body = pending.pop();
			if (!seen.add(body))
				continue;

			final var owner = body.getParent();
			if (owner.getType() == TokenTypes.LITERAL_NEW) {
				final var superBody = sameFileTypeBody(owner, AstText.findNewClassName(owner));
				if (superBody == null)
					return true;
				pending.push(superBody);
			}
			for (var clause = owner.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
				if (clause.getType() != TokenTypes.EXTENDS_CLAUSE && clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
					continue;

				for (var name = clause.getFirstChild(); name != null; name = name.getNextSibling()) {
					final var written = AstText.typeName(name);
					if (written == null)
						continue;

					final var superBody = sameFileTypeBody(owner, written);
					if (superBody == null)
						return true;
					pending.push(superBody);
				}
			}
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isWithin(@Nonnull DetailAST node, @Nonnull DetailAST ancestor) {
		for (var current = node; current != null; current = current.getParent()) {
			if (current == ancestor)
				return true;
		}
		return false;
	}

	/**
	 * The binding of {@code varName} among a lambda's parameters. A single implicitly typed
	 * parameter is a bare {@code IDENT} child with no {@code PARAMETERS} node at all.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding lambdaBinding(@Nonnull DetailAST lambda, @Nonnull String varName) {
		final var params = lambda.findFirstToken(TokenTypes.PARAMETERS);
		if (params != null)
			return bindingAmong(params, varName, null);

		final var naked = lambda.getFirstChild();
		return naked != null && naked.getType() == TokenTypes.IDENT && varName.equals(naked.getText())
				? new Binding(null, null)
				: null;
	}

	/** The statement the {@code do}, {@code while} or {@code for} loop {@code loop} repeats. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST loopBody(@Nonnull DetailAST loop) {
		return loop.getType() == TokenTypes.LITERAL_DO ? loop.getFirstChild() : ifBranch(loop);
	}

	/**
	 * The condition of the {@code do}, {@code while} or {@code for} loop {@code loop}, or null for a
	 * {@code for} written without one and a for-each. A {@code do}'s comes after its body, which may
	 * itself be an expression statement.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST loopCondition(@Nonnull DetailAST loop) {
		return switch (loop.getType()) {
			case TokenTypes.LITERAL_DO -> loop.findFirstToken(TokenTypes.DO_WHILE).getNextSibling().getNextSibling();
			case TokenTypes.LITERAL_FOR -> {
				final var condition = loop.findFirstToken(TokenTypes.FOR_CONDITION);
				yield condition == null ? null : condition.findFirstToken(TokenTypes.EXPR);
			}
			default -> loop.findFirstToken(TokenTypes.EXPR);
		};
	}

	/**
	 * Whether the body of {@code loop} holds a break that may leave the loop (JLS 14.15,
	 * {@link #breaksIn}): an unlabeled one outside any loop or {@code switch} nested in the body,
	 * and a labeled one whose target is not inside the body, the body itself included
	 * ({@link #breakTarget}). A {@code continue} never leaves it.
	 */
	@CheckReturnValue
	private static boolean mayBreakOut(@Nonnull DetailAST loop) {
		final var body = loopBody(loop);
		return breaksIn(body).stream().anyMatch(exit -> {
			if (exit.findFirstToken(TokenTypes.IDENT) == null)
				return !breaksNestedTarget(exit, body);

			return !isWithin(breakTarget(exit), body);
		});
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST memberTypeBody(@Nonnull DetailAST objBlock, @Nonnull String name) {
		for (var member = objBlock.getFirstChild(); member != null; member = member.getNextSibling()) {
			final var ident = member.findFirstToken(TokenTypes.IDENT);
			final var body =
					ident != null && name.equals(ident.getText()) ? member.findFirstToken(TokenTypes.OBJBLOCK) : null;
			if (body != null)
				return body;
		}
		return null;
	}

	/**
	 * The return type of {@code methodName} at {@code arity} on the type whose body is
	 * {@code objBlock}, whether declared there, implicit as a record component's accessor, or
	 * inherited from a same-file supertype.
	 */
	@CheckReturnValue
	@Nullable
	private static String methodReturnTypeIn(@Nonnull DetailAST objBlock, @Nonnull String methodName, int arity) {
		final var own = declaredMethodReturnTypeIn(objBlock, methodName, arity);
		if (own != null)
			return own;

		final var component = arity == 0 ? recordComponentBinding(objBlock.getParent(), methodName) : null;
		return component != null ? component.typeName() : inheritedMethodReturnType(objBlock, methodName, arity);
	}

	/**
	 * The binding of {@code fieldName} the type whose body is {@code objBlock} declares itself, as a
	 * field or one of a record's components, or null.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding ownFieldBinding(@Nonnull DetailAST objBlock, @Nonnull String fieldName) {
		final var own = bindingAmong(objBlock, fieldName, null);
		return own != null ? own : recordComponentBinding(objBlock.getParent(), fieldName);
	}

	/**
	 * The pattern variable declaring {@code varName} in the pattern {@code pattern}, a record pattern's
	 * components included at any depth, or null when it declares none.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST patternDeclaring(@Nonnull DetailAST pattern, @Nonnull String varName) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(pattern);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.PATTERN_VARIABLE_DEF) {
				final var ident = node.findFirstToken(TokenTypes.IDENT);
				if (ident != null && varName.equals(ident.getText()) && node.findFirstToken(TokenTypes.TYPE) != null)
					return node;
			}
			else if (node.getType() == TokenTypes.RECORD_PATTERN_DEF
					|| node.getType() == TokenTypes.RECORD_PATTERN_COMPONENTS
					|| node.getType() == TokenTypes.PATTERN_DEF) {
				for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
					stack.push(child);
			}
		}
		return null;
	}

	/**
	 * The pattern declaring {@code varName} that a statement before {@code statement} in its block
	 * introduces into the statements after it ({@link #patternIntroducedBy}), the nearest first, or
	 * null when none does. What each walked statement, with the statements before it, introduces
	 * is kept in {@code memo}, the file's ({@link ProvenTypes#introducedPatterns}), so the reads of
	 * one block share one walk back through it rather than each taking its own. The caller looks
	 * the memo up once per read: finding the file from here at every enclosing block would climb
	 * the whole nesting once per level of it.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST patternIntroducedBefore(
			@Nonnull DetailAST statement,
			@Nonnull String varName,
			@Nonnull Map<DetailAST, Optional<DetailAST>> memo
	) {
		final var walked = new ArrayList<DetailAST>();
		DetailAST found = null;
		for (var earlier = statement.getPreviousSibling(); earlier != null; earlier = earlier.getPreviousSibling()) {
			final var known = memo.get(earlier);
			if (known != null) {
				found = known.orElse(null);
				break;
			}

			walked.add(earlier);
			found = patternIntroducedBy(earlier, varName);
			if (found != null)
				break;
		}

		final var answer = Optional.ofNullable(found);
		for (var node : walked)
			memo.put(node, answer);
		return found;
	}

	/**
	 * The pattern {@code statement} introduces for {@code varName} into the statements after it in
	 * its block (JLS 6.3.2). An {@code if} introduces its condition's when false where the
	 * then-branch cannot complete normally ({@link #cannotCompleteNormally}), and when true where the
	 * {@code else} cannot; code after an {@code if} neither of whose branches can complete normally
	 * is unreachable, which javac rejects, so one branch is enough to tell. A {@code while}, a
	 * {@code do} and a basic {@code for} introduce their condition's when false, unless a break may
	 * leave the loop ({@link #mayBreakOut}). A label introduces what its statement does (JLS
	 * 6.3.2.7), unless a break of one of its labels leaves it with the pattern unmatched
	 * ({@link #breaksLabelOf}); for a loop that break already leaves the loop.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST patternIntroducedBy(@Nonnull DetailAST statement, @Nonnull String varName) {
		var unlabeled = statement;
		while (unlabeled.getType() == TokenTypes.LABELED_STAT)
			unlabeled = unlabeled.getLastChild();

		return switch (unlabeled.getType()) {
			case TokenTypes.LITERAL_DO, TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_WHILE -> {
				final var condition = loopCondition(unlabeled);
				final var pattern = condition == null ? null : patternVariableWhen(condition, false, varName);
				yield pattern == null || mayBreakOut(unlabeled) ? null : pattern;
			}
			case TokenTypes.LITERAL_IF -> {
				final var pattern = patternIntroducedByIf(unlabeled, varName);
				yield pattern == null || breaksLabelOf(statement, unlabeled) ? null : pattern;
			}
			default -> null;
		};
	}

	/** The pattern the {@code if} statement {@code ifStatement} introduces, as {@link #patternIntroducedBy} reads it. */
	@CheckReturnValue
	@Nullable
	private static DetailAST patternIntroducedByIf(@Nonnull DetailAST ifStatement, @Nonnull String varName) {
		final var condition = ifStatement.findFirstToken(TokenTypes.EXPR);
		if (cannotCompleteNormally(ifBranch(ifStatement)))
			return patternVariableWhen(condition, false, varName);

		final var otherwise = ifStatement.findFirstToken(TokenTypes.LITERAL_ELSE);
		return otherwise != null && cannotCompleteNormally(otherwise.getFirstChild())
				? patternVariableWhen(condition, true, varName)
				: null;
	}

	/**
	 * Whether a pattern declaring {@code varName} is in scope where a class body enclosing
	 * {@code from} is written ({@link #governingPattern}, read past class bodies), so a read of the
	 * name in that body binds either that pattern or a member the body declares or inherits.
	 * {@code binding}, what {@link #variableBinding} finds for the name at {@code from}, settles it
	 * when it sits inside the outermost class body within the pattern's scope: a local, a parameter
	 * or a field declared there or in a body nested in it is nearer than the pattern.
	 */
	@CheckReturnValue
	private static boolean patternMayBindAcrossClassBody(
			@Nonnull DetailAST from, @Nonnull String varName, @Nullable Binding binding
	) {
		if (!patternVariableIsBound(from, varName))
			return false;

		final var introduced = ProvenTypes.introducedPatterns(fileRoot(from), varName);
		DetailAST classBody = null;
		var previous = from;
		for (var scope = from.getParent(); scope != null; previous = scope, scope = scope.getParent()) {
			if (scope.getType() == TokenTypes.OBJBLOCK)
				classBody = scope;
			else if (classBody != null && governingPattern(scope, previous, varName, introduced) != null)
				return binding == null || binding.declarator() == null || !isWithin(binding.declarator(), classBody);
		}
		return false;
	}

	/** The type the pattern variable {@code pattern} declares, null when its {@code var} spells none. */
	@CheckReturnValue
	@Nullable
	private static String patternTypeName(@Nonnull DetailAST pattern) {
		return getTypeName(pattern.findFirstToken(TokenTypes.TYPE));
	}

	/**
	 * The pattern declaring {@code varName} that is in scope at {@code from} (JLS 6.3.1, 6.3.2,
	 * {@link #governingPattern}), or null when none is. The walk stops at a class body: a member the
	 * body declares or inherits may hide the pattern there (JLS 6.4.1), which
	 * {@link #patternMayBindAcrossClassBody} asks. A record pattern's {@code var} component is
	 * answered too, its {@code TYPE} spelling no type.
	 *
	 * <p>Narrow on purpose, unlike {@link #patternVariableTypeName}. This answer outranks a field of
	 * the same name, so a pattern from an unrelated branch answering here would mistype every later
	 * read of that field. Where a scope is not modelled (a loop a break may leave) the answer is
	 * null.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST patternVariableInScope(@Nonnull DetailAST from, @Nonnull String varName) {
		if (!patternVariableIsBound(from, varName))
			return null;

		final var introduced = ProvenTypes.introducedPatterns(fileRoot(from), varName);
		var previous = from;
		for (var scope = from.getParent(); scope != null && scope.getType() != TokenTypes.OBJBLOCK; previous = scope, scope = scope.getParent()) {
			final var found = governingPattern(scope, previous, varName, introduced);
			if (found != null)
				return found;
		}
		return null;
	}

	/**
	 * Whether a pattern anywhere in the file {@code from} sits in binds {@code varName}, asked without
	 * reference to the type it binds: a primitive type pattern spells no type name, and
	 * {@link #patternVariableTypeName} answers null for it exactly as it does for a name no pattern
	 * binds at all. The root itself sits in no file and answers false.
	 */
	@CheckReturnValue
	public static boolean patternVariableIsBound(@Nonnull DetailAST from, @Nonnull String varName) {
		return from.getParent() != null && ProvenTypes.filePatternNames(fileRoot(from)).contains(varName);
	}

	@CheckReturnValue
	@Nullable
	private static String patternVariableTypeIn(@Nonnull DetailAST scope, @Nonnull String varName) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(scope);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.PATTERN_VARIABLE_DEF) {
				final var ident = node.findFirstToken(TokenTypes.IDENT);
				final var type = node.findFirstToken(TokenTypes.TYPE);
				if (ident != null && varName.equals(ident.getText()) && type != null)
					return getTypeName(type);
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return null;
	}

	/**
	 * The type a pattern variable named {@code varName} declares, whether its pattern is an
	 * {@code instanceof}'s, a {@code case} label's or a record pattern's component. Pattern
	 * variables are not declared in any enclosing scope's child list, so {@link #variableBinding}
	 * never sees them; the declaration hangs off the pattern itself.
	 *
	 * <p>Scoping is not modelled: a name matching any pattern under an enclosing node answers, even
	 * where Java would consider it out of scope. Over-answering is safe for callers that use the
	 * type to refuse a rewrite, and the alternative is re-implementing definite assignment.
	 */
	@CheckReturnValue
	@Nullable
	private static String patternVariableTypeName(@Nonnull DetailAST from, @Nonnull String varName) {
		for (var scope = from.getParent(); scope != null; scope = scope.getParent()) {
			final var found = patternVariableTypeIn(scope, varName);
			if (found != null)
				return found;
		}
		return null;
	}

	/**
	 * The pattern {@code condition} introduces for {@code varName} when it evaluates to
	 * {@code whenTrue} (JLS 6.3.1): an {@code instanceof} pattern, a record pattern's component
	 * included, when true; through {@code !} with the outcome flipped; through either operand of
	 * {@code &&} when true and of {@code ||} when false. A single {@code &} or {@code |} introduces
	 * nothing.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST patternVariableWhen(
			@Nonnull DetailAST condition, boolean whenTrue, @Nonnull String varName
	) {
		final var stack = new ArrayDeque<Condition>();
		stack.push(new Condition(condition, whenTrue));
		while (!stack.isEmpty()) {
			final var pending = stack.pop();
			final var node = pending.node();
			switch (node.getType()) {
				case TokenTypes.EXPR -> stack.push(new Condition(node.getFirstChild(), pending.whenTrue()));
				case TokenTypes.LAND, TokenTypes.LOR -> {
					// a parenthesized operand is a child of its own, so the LPAREN before it is skipped
					// rather than walked to it a second time, which doubles the walk at every level
					if (pending.whenTrue() == (node.getType() == TokenTypes.LAND)) {
						for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
							if (child.getType() != TokenTypes.LPAREN)
								stack.push(new Condition(child, pending.whenTrue()));
						}
					}
				}
				case TokenTypes.LITERAL_INSTANCEOF -> {
					if (pending.whenTrue()) {
						for (var child = node.getFirstChild().getNextSibling(); child != null; child = child.getNextSibling()) {
							final var pattern = patternDeclaring(child, varName);
							if (pattern != null)
								return pattern;
						}
					}
				}
				case TokenTypes.LNOT -> stack.push(new Condition(node.getFirstChild(), !pending.whenTrue()));
				// a grouping paren is a sibling of what it groups
				case TokenTypes.LPAREN -> stack.push(new Condition(node.getNextSibling(), pending.whenTrue()));
				default -> {
				}
			}
		}
		return null;
	}

	/**
	 * Where the type {@link #getReceiverTypeName(DetailAST, String, Set)} answers for
	 * {@code methodCall}'s receiver is written, which is where a simple type name in it is read
	 * (JLS 6.5.5.1): the declarator of the variable or {@code this.} field the receiver reads
	 * ({@link #variableTypeSite}, {@link #sameFileFieldDeclarator}), and {@code methodCall} itself for a
	 * type named at the call or a type read off a chained call's return.
	 */
	@CheckReturnValue
	@Nonnull
	public static DetailAST receiverTypeSite(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.getFirstChild();
		final var receiver = dot == null || dot.getType() != TokenTypes.DOT ? null : dot.getFirstChild();
		final DetailAST site;
		if (receiver == null)
			site = null;
		else if (receiver.getType() == TokenTypes.IDENT) {
			site = resolveVariableType(methodCall, receiver.getText()) == null
					? null
					: variableTypeSite(methodCall, receiver.getText());
		}
		else if (receiver.getType() == TokenTypes.DOT
				&& receiver.getFirstChild().getType() == TokenTypes.LITERAL_THIS
				&& receiver.getLastChild().getType() == TokenTypes.IDENT)
			site = sameFileFieldDeclarator(methodCall, null, receiver.getLastChild().getText());
		else
			site = null;
		return site == null ? methodCall : site;
	}

	/**
	 * The binding a record's component declaration gives {@code componentName}, or null when
	 * {@code recordDef} is not a record or declares no such component. The components hang off the
	 * {@code RECORD_DEF} rather than off its body, so {@link #bindingAmong} never reaches them.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding recordComponentBinding(@Nullable DetailAST recordDef, @Nonnull String componentName) {
		final var components = recordDef == null || recordDef.getType() != TokenTypes.RECORD_DEF
				? null
				: recordDef.findFirstToken(TokenTypes.RECORD_COMPONENTS);
		if (components == null)
			return null;

		for (var child = components.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.RECORD_COMPONENT_DEF)
				continue;

			final var ident = child.findFirstToken(TokenTypes.IDENT);
			final var type = child.findFirstToken(TokenTypes.TYPE);
			if (ident != null && componentName.equals(ident.getText()) && type != null) {
				// varargsTypeName appends one dimension to the element it reads, so it undercounts a
				// component that declares its own, as `char[]... rows` does. Ask getTypeName first,
				// which counts them all, and keep varargsTypeName for the scalar element it cannot name
				final var declared = getTypeName(type);
				if (declared == null)
					return new Binding(varargsTypeName(child), child);

				return new Binding(
						child.findFirstToken(TokenTypes.ELLIPSIS) == null ? declared : declared + "[]",
						child
				);
			}
		}
		return null;
	}

	/**
	 * The type of the record component {@code componentName} on the same-file record
	 * {@code recordType}, which is also the return type of its implicit accessor. Null when the
	 * type is not a record declared here, declares no such component, or spells the component with
	 * a type {@link #recordComponentBinding} cannot name.
	 */
	@CheckReturnValue
	@Nullable
	private static String recordComponentTypeName(
			@Nonnull DetailAST scope,
			@Nonnull String recordType,
			@Nonnull String componentName
	) {
		final var binding = recordComponentBinding(sameFileClassDef(scope, recordType), componentName);
		return binding == null ? null : binding.typeName();
	}

	/**
	 * Resolve the type of a field declared on a same-file class definition.
	 * If {@code className} is null, the field is read off the body {@code this} names at
	 * {@code scope}; otherwise locates the named type within the same compilation unit and
	 * resolves the field there.
	 *
	 * <p>Only the nearest body answers, because that is the one {@code this} names. A binding it
	 * supplies stands even when the type is unspellable: looking further out would report a different
	 * field, with an {@code int total} hiding a {@code String total} reading back as a String.
	 */
	@CheckReturnValue
	@Nullable
	public static String resolveSameFileFieldType(
			@Nonnull DetailAST scope, @Nullable String className, @Nonnull String fieldName
	) {
		final var binding = sameFileFieldBinding(scope, className, fieldName);
		return binding == null ? null : binding.typeName();
	}

	/**
	 * Resolve the declared return type of a method named {@code methodName}
	 * with parameter count {@code arity} on any enclosing same-file class, or on a same-file
	 * supertype of one.
	 * Returns null when no overload at that arity has a spellable return type, or
	 * when the overloads at that arity return different types.
	 *
	 * <p>The frames are class bodies rather than type definitions, which is what brings an anonymous
	 * class's and an enum constant's own bodies into the walk: each declares members that hide a
	 * same-named one on the class enclosing it, yet neither hangs off a type definition.
	 */
	@CheckReturnValue
	@Nullable
	public static String resolveSameFileMethodReturnType(
			@Nonnull DetailAST scope, @Nonnull String methodName, int arity
	) {
		for (var body = enclosingBody(scope); body != null; body = enclosingBody(body)) {
			final var found = methodReturnTypeIn(body, methodName, arity);
			if (found != null)
				return found;
		}
		return null;
	}

	/**
	 * The type {@code varName} is declared with where {@code from} sits, or null when nothing binds
	 * it or the type is not written. A pattern in scope there ({@link #patternVariableInScope})
	 * declares it ahead of a field of the name, and one that may be in scope across a class body
	 * ({@link #patternMayBindAcrossClassBody}) leaves it unknown. A varargs parameter has the array
	 * type (JLS 8.4.1), and a {@code var} copy of another name takes that name's type
	 * ({@link #aliasTypeName}).
	 */
	@CheckReturnValue
	@Nullable
	public static String resolveVariableType(@Nonnull DetailAST from, @Nonnull String varName) {
		final var pattern = patternVariableInScope(from, varName);
		if (pattern != null)
			return patternTypeName(pattern);

		final var binding = variableBinding(from, varName);
		if (binding == null || patternMayBindAcrossClassBody(from, varName, binding))
			return null;

		final var declared = valueTypeName(binding);
		final var source = declared == null ? aliasSource(binding.declarator()) : null;
		if (source != null)
			return aliasTypeName(source);

		return declared != null || binding.declarator() == null ? declared : varargsTypeName(binding.declarator());
	}

	/**
	 * The same-file type {@code className} resolves to from {@code scope}, or null when the
	 * compilation unit declares no such type. The name may be qualified ({@code Outer.Box}), in
	 * which case each segment after the first is looked up inside the previous one.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST sameFileClassDef(@Nonnull DetailAST scope, @Nonnull String className) {
		final var segments = className.split("\\.");
		if (segments.length == 0)
			return null;

		var classDef = findSameFileClassDef(scope, segments[0]);
		for (var i = 1; i < segments.length && classDef != null; ++i)
			classDef = findInnerClassDef(classDef, segments[i]);
		return classDef;
	}

	@CheckReturnValue
	@Nullable
	private static Binding sameFileFieldBinding(
			@Nonnull DetailAST scope, @Nullable String className, @Nonnull String fieldName
	) {
		final DetailAST body;
		if (className == null)
			body = enclosingBody(scope);
		else {
			final var classDef = sameFileClassDef(scope, className);
			body = classDef == null ? null : classDef.findFirstToken(TokenTypes.OBJBLOCK);
		}
		return body == null ? null : fieldBindingIn(body, fieldName);
	}

	/**
	 * The declarator of the field {@link #resolveSameFileFieldType} reads the type of, which is where
	 * that type is written; null where it reads none.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST sameFileFieldDeclarator(
			@Nonnull DetailAST scope, @Nullable String className, @Nonnull String fieldName
	) {
		final var binding = sameFileFieldBinding(scope, className, fieldName);
		return binding == null ? null : binding.declarator();
	}

	/**
	 * The body of the same-file type {@code name} names from {@code scope}, resolved the way Java
	 * scoping does: the innermost enclosing scope that declares the name wins, so a local class
	 * shadows a same-named type declared further out. A name no enclosing scope declares may still
	 * be a member type inherited from a supertype, which is in scope without appearing in any frame.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST sameFileTypeBody(@Nonnull DetailAST scope, @Nullable String name) {
		if (name == null)
			return null;

		final var declared = declaredTypeBody(scope, name);
		if (declared != null)
			return declared;

		for (var frame = scope; frame != null; frame = frame.getParent()) {
			final var inherited = frame.getType() == TokenTypes.OBJBLOCK ? inheritedMemberType(frame, name) : null;
			if (inherited != null)
				return inherited;
		}
		return null;
	}

	/**
	 * The classes the static imports of the file {@code root} heads import from: the single static
	 * imports of {@code name}, or with a null {@code name}, the static on-demand imports.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> staticImportClasses(@Nonnull DetailAST root, @Nullable String name) {
		final var owners = new ArrayList<String>();
		for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.STATIC_IMPORT)
				continue;

			final var imported = child.findFirstToken(TokenTypes.DOT);
			final var onDemand = imported.getLastChild().getType() == TokenTypes.STAR;
			if (name == null ? onDemand : !onDemand && name.equals(imported.getLastChild().getText()))
				owners.add(FullIdent.createFullIdent(imported.getFirstChild()).getText());
		}
		return owners;
	}

	/**
	 * The enum constant a static import brings {@code name} in as where {@code site} is, when this
	 * file declares its enum: a single static import of the name, or failing any, a static on-demand
	 * import of the enum (JLS 7.5.3, 7.5.4). Null when none does. Whether a nearer declaration of the
	 * name shadows the import is the caller's question.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST staticImportedEnumConstant(@Nonnull DetailAST site, @Nonnull String name) {
		final var root = fileRoot(site);
		final var packageName = AstText.getPackageName(root);
		if (packageName == null)
			return null;

		for (var owner : staticImportOwners(root, name)) {
			final var enumDef = owner.startsWith(packageName + '.')
					? sameFileClassDef(root, owner.substring(packageName.length() + 1))
					: null;
			if (enumDef == null || enumDef.getType() != TokenTypes.ENUM_DEF)
				continue;

			for (var member = enumDef.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
				if (member.getType() == TokenTypes.ENUM_CONSTANT_DEF
						&& name.equals(member.findFirstToken(TokenTypes.IDENT).getText()))
					return member;
			}
		}
		return null;
	}

	/**
	 * The type of the enum constant a static import brings {@code name} in as where {@code site} is:
	 * the enum's name as the import writes it after the package for one this file declares
	 * ({@link #staticImportedEnumConstant}), its binary name for one on the classpath. Null when no
	 * import brings in such a constant, and for a classpath one when a field a supertype from outside
	 * the file passes down may shadow the import ({@link #inheritsFromOutsideTheFile}); the caller
	 * has already ruled out every nearer binding this file shows. A same-file enum's name answers
	 * even then: no rule can confirm a method on a type reflection cannot load, so it stays silent.
	 */
	@CheckReturnValue
	@Nullable
	private static String staticImportedEnumConstantTypeName(@Nonnull DetailAST site, @Nonnull String name) {
		final var sameFile = staticImportedEnumConstant(site, name);
		if (sameFile != null) {
			final var path = new ArrayDeque<String>();
			for (var type = sameFile.getParent().getParent(); type != null; type = findEnclosingClassDef(type))
				path.push(type.findFirstToken(TokenTypes.IDENT).getText());
			return String.join(".", path);
		}

		final var owners = staticImportOwners(fileRoot(site), name);
		if (owners.isEmpty() || inheritsFromOutsideTheFile(site))
			return null;
		for (var owner : owners) {
			final var type = ReflectionUtil.enumConstantTypeName(owner, name);
			if (type != null)
				return type;
		}
		return null;
	}

	/**
	 * Whether a static import of the file {@code site} sits in may bring {@code name} in as something
	 * {@link #staticImportedEnumConstantTypeName} does not answer for: a variable, which obscures the
	 * type of the name (JLS 6.4.2, 6.5.2), or a member type, which shadows it (JLS 6.4.1). An
	 * on-demand import whose class cannot be read passes nothing. The name is then not known to name
	 * the type it spells.
	 */
	@CheckReturnValue
	public static boolean staticImportMayBind(@Nonnull DetailAST site, @Nonnull String name) {
		final var scope = ProvenTypes.staticImportScope(fileRoot(site));
		return scope.staticImportMayBindVariable(name, true) || scope.staticImportMayBindType(name);
	}

	/**
	 * The classes the static imports of the file {@code root} heads bring {@code name} in from: those
	 * of the single static imports of the name, or when there are none, every static on-demand
	 * import's, since a single one shadows them all (JLS 6.4.1).
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> staticImportOwners(@Nonnull DetailAST root, @Nonnull String name) {
		final var singles = staticImportClasses(root, name);
		return singles.isEmpty() ? staticImportClasses(root, null) : singles;
	}

	/**
	 * The bodies of {@code objBlock}'s direct supertypes that are declared in the same file.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<DetailAST> supertypeBodies(@Nonnull DetailAST objBlock) {
		return supertypeBodies(objBlock, AstResolve::sameFileTypeBody);
	}

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> supertypeBodies(
			@Nonnull DetailAST objBlock,
			@Nonnull BiFunction<DetailAST, String, DetailAST> resolver
	) {
		final var typeDef = objBlock.getParent();
		if (typeDef == null)
			return List.of();

		final var bodies = new ArrayList<DetailAST>();
		for (var clause = typeDef.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
			if (clause.getType() != TokenTypes.EXTENDS_CLAUSE && clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
				continue;

			for (var name = clause.getFirstChild(); name != null; name = name.getNextSibling()) {
				final var written = AstText.typeName(name);
				final var superBlock = written == null ? null : resolver.apply(typeDef, written);
				if (superBlock != null)
					bodies.add(superBlock);
			}
		}
		return bodies;
	}

	/**
	 * The type both branches of {@code question} evaluate to, or null when either is unknown or
	 * they disagree. Answering with one branch's type would describe a value the other branch can
	 * also produce, so a disagreement is "unknown" rather than a pick.
	 */
	@CheckReturnValue
	@Nullable
	private static String ternaryTypeName(
			@Nonnull DetailAST question,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Map<DetailAST, Optional<String>> memo,
			int depth
	) {
		// a grouping paren is a sibling rather than a wrapper, so a parenthesized condition or branch
		// occupies the slot its operand would; the COLON is the one landmark neither can displace
		final var colon = question.findFirstToken(TokenTypes.COLON);
		final var whenTrue = colon == null
				? null
				: AstQuery.unwrapParensAndExprFromEnd(colon.getPreviousSibling());
		final var whenFalse = AstQuery.unwrapParensAndExprFromEnd(question.getLastChild());
		if (whenTrue == null || whenFalse == null || whenFalse == whenTrue)
			return null;

		final var trueType = expressionTypeName(whenTrue, packageName, imports, memo, depth);
		return trueType != null && trueType.equals(expressionTypeName(whenFalse, packageName, imports, memo, depth))
				? trueType
				: null;
	}

	/**
	 * The type of the value {@code binding}'s name holds: its declared type, with the dimension a
	 * varargs parameter adds. The {@code ELLIPSIS} sits beside the {@code TYPE}, so the declared
	 * name is the element type. A record component is the exception: recordComponentBinding already
	 * applied the dimension.
	 */
	@CheckReturnValue
	@Nullable
	private static String valueTypeName(@Nonnull Binding binding) {
		final var declarator = binding.declarator();
		final var declared = binding.typeName();
		return declared != null && declarator != null && declarator.getType() != TokenTypes.RECORD_COMPONENT_DEF
				&& declarator.findFirstToken(TokenTypes.ELLIPSIS) != null
				? declared + "[]"
				: declared;
	}

	/**
	 * The array type a varargs declaration whose element is a <em>scalar primitive</em> takes:
	 * {@code char... cs} is a {@code char[]}, but a bare primitive carries no dimension, so
	 * {@link #getTypeName} answers null and the {@code ELLIPSIS} is the only evidence left. Null for
	 * every other element, an array one included: one {@code []} is all this appends, so
	 * {@code char[]... rows} would read back a dimension short. Null when {@code declarator} is not
	 * varargs.
	 */
	@CheckReturnValue
	@Nullable
	private static String varargsTypeName(@Nonnull DetailAST declarator) {
		if (declarator.findFirstToken(TokenTypes.ELLIPSIS) == null)
			return null;

		final var type = declarator.findFirstToken(TokenTypes.TYPE);
		final var element = type == null ? null : type.getFirstChild();
		if (element == null)
			return null;

		return switch (element.getType()) {
			case TokenTypes.LITERAL_BOOLEAN, TokenTypes.LITERAL_BYTE,
			     TokenTypes.LITERAL_CHAR, TokenTypes.LITERAL_DOUBLE,
			     TokenTypes.LITERAL_FLOAT, TokenTypes.LITERAL_INT,
			     TokenTypes.LITERAL_LONG, TokenTypes.LITERAL_SHORT -> element.getText() + "[]";
			default -> null;
		};
	}

	/**
	 * The binding {@code varName} has where {@code from} sits, walking outwards through the
	 * enclosing scopes, or null when nothing binds it.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding variableBinding(@Nonnull DetailAST from, @Nonnull String varName) {
		return variableBinding(from, varName, true);
	}

	/**
	 * {@link #variableBinding(DetailAST, String)}, reading a field an enclosing body's same-file
	 * supertype passes down only with {@code inherited}.
	 */
	@CheckReturnValue
	@Nullable
	private static Binding variableBinding(@Nonnull DetailAST from, @Nonnull String varName, boolean inherited) {
		var previous = from;
		for (var scope = from.getParent(); scope != null; previous = scope, scope = scope.getParent()) {
			final var binding = switch (scope.getType()) {
				case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF ->
						bindingAmong(scope.findFirstToken(TokenTypes.PARAMETERS), varName, null);

				case TokenTypes.LAMBDA -> lambdaBinding(scope, varName);
				case TokenTypes.LITERAL_CATCH -> bindingAmong(scope, varName, null);

				case TokenTypes.LITERAL_FOR -> {
					final var each = inForEachIterable(previous, from)
							? null
							: bindingAmong(scope.findFirstToken(TokenTypes.FOR_EACH_CLAUSE), varName, from);
					yield each != null ? each : bindingAmong(scope.findFirstToken(TokenTypes.FOR_INIT), varName, from);
				}
				case TokenTypes.LITERAL_TRY -> {
					// a resource is in scope only inside the try block and the specification, there
					// from its own declarator on
					final var inResourceScope = previous.getType() == TokenTypes.SLIST
							|| previous.getType() == TokenTypes.RESOURCE_SPECIFICATION;
					final var spec = inResourceScope ? scope.findFirstToken(TokenTypes.RESOURCE_SPECIFICATION) : null;
					yield spec == null ? null : bindingAmong(spec.findFirstToken(TokenTypes.RESOURCES), varName, from);
				}
				case TokenTypes.OBJBLOCK -> inherited ? fieldBindingIn(scope, varName) : ownFieldBinding(scope, varName);
				case TokenTypes.SLIST -> {
					final var own = bindingAmong(scope, varName, from);
					yield own != null || scope.getParent().getType() != TokenTypes.CASE_GROUP
							? own
							: earlierCaseGroupBinding(scope.getParent(), varName);
				}
				default -> null;
			};

			if (binding != null)
				return binding;
		}
		return null;
	}

	/**
	 * The declarator {@code varName} names where {@code from} sits ({@link #variableBinding}): a
	 * local, a parameter, a resource, a field or a record component. Null when nothing binds the
	 * name, and for an implicitly typed lambda parameter, which has no declarator of its own.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST variableDeclarator(@Nonnull DetailAST from, @Nonnull String varName) {
		final var binding = variableBinding(from, varName);
		return binding == null ? null : binding.declarator();
	}

	/**
	 * Whether {@code varName} resolves to a declarator in scope at {@code from}. A non-null
	 * {@link #resolveVariableType} is not the same question: that answers null both when nothing
	 * binds the name and when a binding exists whose declarator spells no readable type, as
	 * {@code var} does.
	 *
	 * <p>A pattern binds a name too, so it counts here, but only where it is in scope at
	 * {@code from}, a class body between them included ({@link #patternMayBindAcrossClassBody}).
	 */
	@CheckReturnValue
	public static boolean variableIsBound(@Nonnull DetailAST from, @Nonnull String varName) {
		return variableBinding(from, varName) != null
				|| patternVariableInScope(from, varName) != null
				|| patternMayBindAcrossClassBody(from, varName, null);
	}

	/**
	 * {@link #variableIsBound} without the fields a same-file supertype passes down: a local, a
	 * parameter, a resource, a pattern, or a field or record component an enclosing body declares
	 * itself. For a caller that reads inherited fields with its own supertype resolution.
	 */
	@CheckReturnValue
	public static boolean variableIsDeclaredInScope(@Nonnull DetailAST from, @Nonnull String varName) {
		return variableBinding(from, varName, false) != null
				|| patternVariableInScope(from, varName) != null
				|| patternMayBindAcrossClassBody(from, varName, null);
	}

	/**
	 * The type name of the {@code index}-th type argument of {@code varName}'s declared type, or
	 * null when the declaration spells no such argument. {@code Map<String, List<String>> m} gives
	 * {@code List} at index 1, and {@code Outer<String>.Inner<Integer> v} gives {@code Integer} at
	 * index 0, never its qualifier's {@code String}.
	 */
	@CheckReturnValue
	@Nullable
	public static String variableTypeArgumentName(
			@Nonnull DetailAST from,
			@Nonnull String varName,
			int index
	) {
		final var binding = variableBinding(from, varName);
		if (binding == null || binding.declarator() == null)
			return null;

		final var type = binding.declarator().findFirstToken(TokenTypes.TYPE);
		if (type == null)
			return null;

		final var typeArguments = AstQuery.declaredTypeArguments(type);
		if (typeArguments == null)
			return null;

		var seen = 0;
		for (var arg = typeArguments.getFirstChild(); arg != null; arg = arg.getNextSibling()) {
			if (arg.getType() != TokenTypes.TYPE_ARGUMENT)
				continue;
			if (seen++ == index)
				return getTypeName(arg);
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static String variableTypeName(@Nonnull DetailAST node, @Nonnull String varName) {
		// an enum constant's type is its enum (JLS 8.9.1), even when it has a body of its own
		if (node.getType() == TokenTypes.ENUM_CONSTANT_DEF)
			return node.getParent().getParent().findFirstToken(TokenTypes.IDENT).getText();
		if (node.getType() != TokenTypes.VARIABLE_DEF && node.getType() != TokenTypes.PARAMETER_DEF
				&& node.getType() != TokenTypes.RESOURCE)
			return null;

		final var ident = node.findFirstToken(TokenTypes.IDENT);
		if (ident == null || !varName.equals(ident.getText()))
			return null;

		final var type = node.findFirstToken(TokenTypes.TYPE);
		if (type == null)
			return null;

		final var typeName = getTypeName(type);
		if (typeName != null)
			return typeName;

		if (node.getType() == TokenTypes.VARIABLE_DEF || node.getType() == TokenTypes.RESOURCE) {
			final var assign = node.findFirstToken(TokenTypes.ASSIGN);
			if (assign == null)
				return null;
			final var assignChild = assign.getFirstChild();
			if (assignChild == null)
				return null;
			final var init = assignChild.getType() == TokenTypes.EXPR ? assignChild.getFirstChild() : assignChild;
			if (init == null)
				return null;
			if (init.getType() == TokenTypes.STRING_LITERAL)
				return "String";
			if (init.getType() == TokenTypes.METHOD_CALL) {
				final var receiver = init.getFirstChild();
				if (receiver != null && receiver.getType() == TokenTypes.IDENT) {
					final var elist = init.findFirstToken(TokenTypes.ELIST);
					var arity = 0;
					if (elist != null) {
						for (var c = elist.getFirstChild(); c != null; c = c.getNextSibling()) {
							if (c.getType() != TokenTypes.COMMA)
								++arity;
						}
					}
					return resolveSameFileMethodReturnType(node, receiver.getText(), arity);
				}
				return null;
			}
			if (init.getType() != TokenTypes.LITERAL_NEW)
				return null;

			var dimensions = 0;
			for (var child = init.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.ARRAY_DECLARATOR)
					++dimensions;
			}

			final var className = AstText.findNewClassName(init);
			if (className != null)
				return className + "[]".repeat(dimensions);
			for (var child = init.getFirstChild(); child != null; child = child.getNextSibling()) {
				switch (child.getType()) {
					case TokenTypes.LITERAL_BOOLEAN, TokenTypes.LITERAL_BYTE,
					     TokenTypes.LITERAL_CHAR, TokenTypes.LITERAL_DOUBLE,
					     TokenTypes.LITERAL_FLOAT, TokenTypes.LITERAL_INT,
					     TokenTypes.LITERAL_LONG, TokenTypes.LITERAL_SHORT -> {
						return child.getText() + "[]".repeat(dimensions);
					}
					default -> {
					}
				}
			}
			return null;
		}
		return null;
	}

	/**
	 * Where the type {@link #resolveVariableType} answers for {@code varName} at {@code from} is
	 * written: the variable's declarator, or for a {@code var} copy of another name, the declarator or
	 * pattern of the variable the copies lead back to ({@link #aliasTypeName}). A simple type name is
	 * read where it is written (JLS 6.5.5.1), so a type declared around {@code from} but not around
	 * that site does not shadow it. A pattern in scope at {@code from} is its own site, ahead of a
	 * field of the name. Null when nothing binds the name, a pattern may bind it across a class body
	 * ({@link #patternMayBindAcrossClassBody}), or the copies lead nowhere.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST variableTypeSite(@Nonnull DetailAST from, @Nonnull String varName) {
		final var inScope = patternVariableInScope(from, varName);
		if (inScope != null)
			return inScope;

		final var binding = variableBinding(from, varName);
		if (binding == null || patternMayBindAcrossClassBody(from, varName, binding))
			return null;

		var source = binding.typeName() == null ? aliasSource(binding.declarator()) : null;
		if (source == null)
			return binding.declarator();

		final var seen = new HashSet<DetailAST>();
		while (true) {
			final var name = source.getText();
			final var pattern = patternVariableInScope(source, name);
			if (pattern != null)
				return pattern;

			final var copied = variableBinding(source, name);
			if (copied == null || patternMayBindAcrossClassBody(source, name, copied) || !seen.add(copied.declarator()))
				return null;
			final var next = valueTypeName(copied) == null ? aliasSource(copied.declarator()) : null;
			if (next == null)
				return copied.declarator();
			source = next;
		}
	}

	private AstResolve() {
	}
}