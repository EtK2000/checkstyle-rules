package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Flags loops that add/put/copy elements one at a time when a bulk operation exists
 * ({@code addAll}, {@code Collections.addAll}, {@code putAll}, {@code System.arraycopy},
 * {@code Arrays.fill}).
 */
public class PreferBulkOperationCheck extends AbstractResolvingCheck {
	public enum BulkKind {
		ADD_ALL,
		ARRAY_COPY,
		COLLECTIONS_ADD_ALL,
		FILL,
		PUT_ALL
	}

	/**
	 * A bulk-operation opportunity the check reports. {@code first}/{@code second} are the display
	 * texts the message and fixer use ({@code target}/{@code source} for add/put; {@code src}/
	 * {@code dst} for arraycopy; {@code arr}/{@code value} for fill), sliced verbatim from the source.
	 * The 0-based span {@code [startLine:startIndex, endLine:endIndex)} covers the whole {@code for}
	 * statement when {@link #statementForm}, otherwise the {@code forEach} call expression.
	 *
	 * <p>{@code startIndex}/{@code endIndex} are <em>char</em> indices into their own line, already
	 * converted from the code-point columns {@link DetailAST} reports, so they may be handed to
	 * {@link String#substring} directly and must not be compared against an AST column. Contrast
	 * {@link #classifyAt}, whose {@code column} parameter is a code-point column because it is
	 * matched against AST positions.
	 *
	 * <p>{@code sourceMayBeCopied} marks an {@link BulkKind#ADD_ALL} whose target's {@code addAll} may
	 * copy the source into an array first ({@link #addAllMayCopy}), which the check only warns about.
	 *
	 * @see LineText#charIndexOfColumn
	 */
	public record BulkOp(
			@Nonnull BulkKind kind,
			@Nonnull String first,
			@Nonnull String second,
			int startLine,
			int startIndex,
			int endLine,
			int endIndex,
			boolean statementForm,
			boolean sourceMayBeCopied
	) {}

	/**
	 * A classified opportunity plus the operand nodes the type gate needs: the source and target
	 * collections for the add/put kinds, the source and destination arrays for
	 * {@link BulkKind#ARRAY_COPY}, and the value and the array for {@link BulkKind#FILL}.
	 */
	private record KindArgs(
			@Nonnull BulkKind kind,
			@Nonnull String first,
			@Nonnull String second,
			@Nullable DetailAST sourceExpr,
			@Nullable DetailAST targetExpr,
			boolean sourceMayBeCopied
	) {
		KindArgs(
				@Nonnull BulkKind kind,
				@Nonnull String first,
				@Nonnull String second,
				@Nullable DetailAST sourceExpr,
				@Nullable DetailAST targetExpr
		) {
			this(kind, first, second, sourceExpr, targetExpr, false);
		}

		@CheckReturnValue
		@Nonnull
		KindArgs withKind(@Nonnull BulkKind replacement) {
			return new KindArgs(replacement, first, second, sourceExpr, targetExpr, sourceMayBeCopied);
		}

		@CheckReturnValue
		@Nonnull
		KindArgs withSourceMayBeCopied(boolean mayBeCopied) {
			return new KindArgs(kind, first, second, sourceExpr, targetExpr, mayBeCopied);
		}
	}

	private static final Map<String, String> BOXES = Map.of(
			"boolean", "java.lang.Boolean",
			"byte", "java.lang.Byte",
			"char", "java.lang.Character",
			"double", "java.lang.Double",
			"float", "java.lang.Float",
			"int", "java.lang.Integer",
			"long", "java.lang.Long",
			"short", "java.lang.Short"
	);
	/**
	 * The boxes an {@code int} constant narrows into on assignment (JLS 5.2), which no method
	 * argument does: {@code Arrays.fill(Byte[], 0)} boxes an {@code Integer} instead.
	 */
	private static final Set<String> NARROWING_BOXES =
			Set.of("java.lang.Byte", "java.lang.Character", "java.lang.Short");
	/**
	 * The declared target classes whose {@code addAll} adds the source's elements one at a time
	 * without copying it into an array first, so the rewrite is reported as an error.
	 */
	private static final Set<String> NON_COPYING_ADD_ALL_TARGETS = Set.of(
			"java.util.ArrayDeque",
			"java.util.EnumSet",
			"java.util.HashSet",
			"java.util.LinkedHashSet",
			"java.util.PriorityQueue",
			"java.util.TreeSet"
	);
	private static final Set<Integer> UNARY_OPERATORS = Set.of(TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS);
	private static final String ARRAYS_FQCN = "java.util.Arrays";
	private static final String COLLECTION_FQCN = "java.util.Collection";
	private static final String COLLECTIONS_FQCN = "java.util.Collections";
	private static final String ITERABLE_FQCN = "java.lang.Iterable";
	private static final String MAP_FQCN = "java.util.Map";

	static final String MSG_ADDALL = "prefer.bulk.addall";
	private static final String MSG_ADDALL_WARNING = "prefer.bulk.addall.warning";
	static final String MSG_ARRAYCOPY = "prefer.bulk.arraycopy";
	static final String MSG_COLLECTIONSADDALL = "prefer.bulk.collectionsaddall";
	static final String MSG_FILL = "prefer.bulk.fill";
	static final String MSG_PUTALL = "prefer.bulk.putall";
	private static final String SYSTEM_FQCN = "java.lang.System";

	/**
	 * Whether the {@code addAll} of a target declared as {@code targetFqcn} may copy its argument into
	 * an array before adding, as {@code ArrayList}'s and {@code CopyOnWriteArraySet}'s do: any type
	 * but one of the {@link #NON_COPYING_ADD_ALL_TARGETS}. A subclass of one of those may override
	 * {@code addAll}, and an interface may hold any implementation at runtime.
	 */
	@CheckReturnValue
	private static boolean addAllMayCopy(@Nonnull String targetFqcn) {
		return !NON_COPYING_ADD_ALL_TARGETS.contains(targetFqcn);
	}

	/**
	 * Whether the bulk method this opportunity names actually applies to its operands' types: the
	 * source assignable to {@code Collection}/{@code Map}, and the target declaring
	 * {@code addAll}/{@code putAll}; for the array kinds, that the bulk call stores what the loop
	 * stores ({@link #arrayCopyKeepsElements}, {@link #fillStoresValue}). A type the file's scope
	 * cannot resolve answers no, so a rewrite is refused rather than guessed.
	 *
	 * <p>The array kinds reach {@link #rewriteKeepsTarget} here rather than in
	 * {@link #checkIndexedArrayOp}, which classifies before a type is known. That costs
	 * {@code arr[i] = arr[i]}, a self-copy {@code System.arraycopy} would in fact preserve.
	 */
	@CheckReturnValue
	@Nullable
	private static KindArgs applyTypeGate(
			@Nonnull KindArgs kindArgs, @Nonnull ResolutionScope scope, @Nullable String filePath
	) {
		if (kindArgs.sourceExpr() == null || kindArgs.targetExpr() == null)
			return null;

		if (kindArgs.kind() == BulkKind.ARRAY_COPY) {
			return rewriteKeepsTarget(kindArgs.targetExpr(), kindArgs.sourceExpr())
					&& arrayCopyKeepsElements(kindArgs.sourceExpr(), kindArgs.targetExpr()) ? kindArgs : null;
		}
		if (kindArgs.kind() == BulkKind.FILL) {
			return rewriteKeepsTarget(kindArgs.targetExpr(), kindArgs.sourceExpr())
					&& fillStoresValue(kindArgs.targetExpr(), kindArgs.sourceExpr()) ? kindArgs : null;
		}

		final var isMap = kindArgs.kind() == BulkKind.PUT_ALL;
		final var elementsFqcn = isMap ? MAP_FQCN : COLLECTION_FQCN;

		final var targetFqcn = resolvedTypeOf(kindArgs.targetExpr(), scope, filePath);
		if (targetFqcn == null)
			return null;
		if (!ReflectionUtil.declaresMethodErasure(targetFqcn, isMap ? "putAll" : "addAll", List.of(elementsFqcn)))
			return null;

		// an object array has no addAll overload but does have Collections.addAll, so it
		// reclassifies rather than refusing; a primitive array has no boxing-free bulk API.
		// Collections.addAll takes a Collection, which declaring addAll(Collection) does not imply
		if (!isMap && isObjectArraySource(kindArgs.sourceExpr(), scope)) {
			return ReflectionUtil.acceptsValueOfType(COLLECTION_FQCN, targetFqcn)
					? kindArgs.withKind(BulkKind.COLLECTIONS_ADD_ALL)
					: null;
		}

		final var sourceFqcn = resolvedTypeOf(kindArgs.sourceExpr(), scope, filePath);
		return sourceFqcn != null && ReflectionUtil.acceptsValueOfType(elementsFqcn, sourceFqcn)
				? kindArgs.withSourceMayBeCopied(!isMap && addAllMayCopy(targetFqcn))
				: null;
	}

	/**
	 * Whether {@code System.arraycopy} stores into {@code target} what the loop's element-wise
	 * assignment from {@code source} does: both component types proven, and either both the same
	 * primitive or both references. Where the loop widens, boxes or unboxes an element,
	 * {@code arraycopy} throws {@link ArrayStoreException} instead.
	 */
	@CheckReturnValue
	private static boolean arrayCopyKeepsElements(@Nonnull DetailAST source, @Nonnull DetailAST target) {
		final var types = ProvenTypes.forFileOf(source);
		final var sourceComponent = componentKey(types, source);
		final var targetComponent = componentKey(types, target);
		if (sourceComponent == null || targetComponent == null)
			return false;
		return BOXES.containsKey(sourceComponent)
				? sourceComponent.equals(targetComponent)
				: !BOXES.containsKey(targetComponent);
	}

	/** Whether {@code expr} assigns, increments or decrements a bare name {@code name} anywhere in it. */
	@CheckReturnValue
	private static boolean assignsName(@Nonnull DetailAST expr, @Nonnull String name) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(expr);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var type = node.getType();
			if (AstQuery.isAssignmentOperator(type) || type == TokenTypes.DEC || type == TokenTypes.INC
					|| type == TokenTypes.POST_DEC || type == TokenTypes.POST_INC) {
				if (isIdent(AstQuery.unwrapParensAndExpr(node.getFirstChild()), name))
					return true;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachCall(@Nonnull DetailAST ast, @Nonnull List<String> lines) {
		if (!"forEach".equals(getCallMethodName(ast)))
			return null;

		final var sourceReceiver = getReceiver(ast);
		if (sourceReceiver == null || sourceReceiver.getType() == TokenTypes.METHOD_CALL)
			return null;

		final var elist = ast.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return null;

		DetailAST arg = null;
		var argCount = 0;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var type = child.getType();
			if (type == TokenTypes.LAMBDA || type == TokenTypes.METHOD_REF) {
				arg = child;
				++argCount;
			}
			else if (type == TokenTypes.EXPR) {
				final var inner = child.getFirstChild();
				if (inner != null) {
					final var innerType = inner.getType();
					if (innerType == TokenTypes.LAMBDA || innerType == TokenTypes.METHOD_REF)
						arg = inner;
				}
				++argCount;
			}
		}
		if (argCount != 1 || arg == null)
			return null;

		return arg.getType() == TokenTypes.METHOD_REF
				? checkForEachMethodRef(ast, lines, arg)
				: checkForEachLambdaBody(ast, lines, arg);
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachLambdaAdd(
			@Nonnull DetailAST ast,
			@Nonnull List<String> lines,
			@Nonnull DetailAST lambda,
			@Nonnull String paramName
	) {
		final var bodyStmt = getLambdaBodyStatement(lambda);
		if (bodyStmt == null || bodyStmt.getType() != TokenTypes.METHOD_CALL)
			return null;
		if (!"add".equals(getCallMethodName(bodyStmt)))
			return null;
		if (getArgCount(bodyStmt) != 1)
			return null;

		final var arg = getNthArg(bodyStmt, 0);
		if (arg == null || !isIdent(arg.getFirstChild(), paramName))
			return null;

		final var targetExpr = getReceiver(bodyStmt);
		final var target = sliceReceiver(lines, bodyStmt);
		final var source = sliceReceiver(lines, ast);
		final var sourceExpr = getReceiver(ast);
		if (targetExpr == null || target == null || source == null || sourceExpr == null
				|| referencesVar(targetExpr, paramName))
			return null;
		if (!rewriteKeepsTarget(targetExpr, sourceExpr))
			return null;

		return new KindArgs(BulkKind.ADD_ALL, target, source, sourceExpr, targetExpr);
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachLambdaBody(
			@Nonnull DetailAST ast, @Nonnull List<String> lines, @Nonnull DetailAST lambda
	) {
		final var paramNames = new String[2];
		var paramCount = 0;
		final var params = lambda.findFirstToken(TokenTypes.PARAMETERS);
		if (params != null) {
			for (var child = params.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.PARAMETER_DEF) {
					final var ident = child.findFirstToken(TokenTypes.IDENT);
					if (ident == null)
						return null;
					if (paramCount < paramNames.length)
						paramNames[paramCount] = ident.getText();
					++paramCount;
				}
			}
		}
		else {
			final var firstChild = lambda.getFirstChild();
			if (firstChild != null && firstChild.getType() == TokenTypes.IDENT) {
				paramNames[0] = firstChild.getText();
				paramCount = 1;
			}
		}

		if (paramCount == 2 && paramNames[0] != null && paramNames[1] != null)
			return checkForEachLambdaPut(ast, lines, lambda, paramNames);
		if (paramCount == 1 && paramNames[0] != null)
			return checkForEachLambdaAdd(ast, lines, lambda, paramNames[0]);
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachLambdaPut(
			@Nonnull DetailAST ast,
			@Nonnull List<String> lines,
			@Nonnull DetailAST lambda,
			@Nonnull String[] paramNames
	) {
		final var bodyStmt = getLambdaBodyStatement(lambda);
		if (bodyStmt == null || bodyStmt.getType() != TokenTypes.METHOD_CALL)
			return null;
		if (!"put".equals(getCallMethodName(bodyStmt)))
			return null;
		if (getArgCount(bodyStmt) != 2)
			return null;

		final var firstArg = getNthArg(bodyStmt, 0);
		if (firstArg == null || !isIdent(firstArg.getFirstChild(), paramNames[0]))
			return null;
		final var secondArg = getNthArg(bodyStmt, 1);
		if (secondArg == null || !isIdent(secondArg.getFirstChild(), paramNames[1]))
			return null;

		final var targetExpr = getReceiver(bodyStmt);
		final var target = sliceReceiver(lines, bodyStmt);
		final var source = sliceReceiver(lines, ast);
		final var sourceExpr = getReceiver(ast);
		if (targetExpr == null || target == null || source == null || sourceExpr == null
				|| referencesVar(targetExpr, paramNames[0]) || referencesVar(targetExpr, paramNames[1]))
			return null;
		if (!rewriteKeepsTarget(targetExpr, sourceExpr))
			return null;

		return new KindArgs(BulkKind.PUT_ALL, target, source, sourceExpr, targetExpr);
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachLoop(@Nonnull DetailAST ast, @Nonnull List<String> lines) {
		final var forEachClause = ast.findFirstToken(TokenTypes.FOR_EACH_CLAUSE);
		if (forEachClause == null)
			return null;

		final var varDef = forEachClause.findFirstToken(TokenTypes.VARIABLE_DEF);
		if (varDef == null)
			return null;
		final var iterVarIdent = varDef.findFirstToken(TokenTypes.IDENT);
		if (iterVarIdent == null)
			return null;
		final var iterVarName = iterVarIdent.getText();

		DetailAST sourceExpr = null;
		for (var child = forEachClause.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.EXPR) {
				sourceExpr = AstQuery.unwrapParensAndExpr(child);
				break;
			}
		}
		if (sourceExpr == null)
			return null;

		final var bodyStmt = getSingleBodyStatement(ast);
		if (bodyStmt == null || bodyStmt.getType() != TokenTypes.METHOD_CALL)
			return null;

		final var methodName = getCallMethodName(bodyStmt);
		final var targetExpr = getReceiver(bodyStmt);
		final var target = sliceReceiver(lines, bodyStmt);
		// the rewrite evaluates the target once, outside the loop, where the loop variable is not declared
		if (methodName == null || targetExpr == null || target == null || referencesVar(targetExpr, iterVarName))
			return null;

		if ("add".equals(methodName) && getArgCount(bodyStmt) == 1) {
			final var arg = getNthArg(bodyStmt, 0);
			final var source = AstSpan.sliceNode(lines, sourceExpr);
			if (arg != null && source != null && isIdent(arg.getFirstChild(), iterVarName)
					&& rewriteKeepsTarget(targetExpr, sourceExpr))
				return new KindArgs(BulkKind.ADD_ALL, target, source, sourceExpr, targetExpr);
		}
		else if ("put".equals(methodName) && getArgCount(bodyStmt) == 2) {
			if (sourceExpr.getType() != TokenTypes.METHOD_CALL)
				return null;
			if (!"entrySet".equals(getCallMethodName(sourceExpr)))
				return null;
			if (getArgCount(sourceExpr) != 0)
				return null;

			final var firstArg = getNthArg(bodyStmt, 0);
			final var secondArg = getNthArg(bodyStmt, 1);
			if (firstArg == null || secondArg == null)
				return null;
			if (!isNoArgCallOnVar(firstArg.getFirstChild(), iterVarName, "getKey"))
				return null;
			if (!isNoArgCallOnVar(secondArg.getFirstChild(), iterVarName, "getValue"))
				return null;

			final var mapReceiver = getReceiver(sourceExpr);
			if (mapReceiver == null)
				return null;

			final var map = AstSpan.sliceNode(lines, mapReceiver);
			if (map == null || !rewriteKeepsTarget(targetExpr, mapReceiver))
				return null;
			return new KindArgs(BulkKind.PUT_ALL, target, map, mapReceiver, targetExpr);
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkForEachMethodRef(
			@Nonnull DetailAST ast, @Nonnull List<String> lines, @Nonnull DetailAST methodRef
	) {
		final var method = methodRef.getLastChild();
		if (method == null || method.getType() != TokenTypes.IDENT || method == methodRef.getFirstChild())
			return null;
		final var methodName = method.getText();

		final var target = sliceMethodRefQualifier(lines, methodRef);
		final var source = sliceReceiver(lines, ast);
		if (target == null || source == null)
			return null;

		// the forEach call evaluates the source before its argument, whose qualifier is evaluated once, as the
		// reference is (JLS 15.12.4, 15.13.3); the bulk call evaluates the qualifier first
		final var sourceExpr = getReceiver(ast);
		final var targetExpr = AstQuery.unwrapParensAndExpr(methodRef.getFirstChild());
		if (sourceExpr == null || targetExpr == null || isSameExpression(targetExpr, sourceExpr)
				|| !swapKeepsValues(sourceExpr, targetExpr))
			return null;
		if ("put".equals(methodName))
			return new KindArgs(BulkKind.PUT_ALL, target, source, sourceExpr, targetExpr);
		if ("add".equals(methodName))
			return new KindArgs(BulkKind.ADD_ALL, target, source, sourceExpr, targetExpr);
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkIndexedAddAll(
			@Nonnull DetailAST bodyStmt,
			@Nonnull List<String> lines,
			@Nonnull String loopVar,
			@Nonnull DetailAST boundReceiver
	) {
		if (bodyStmt.getType() != TokenTypes.METHOD_CALL)
			return null;
		if (!"add".equals(getCallMethodName(bodyStmt)))
			return null;
		if (getArgCount(bodyStmt) != 1)
			return null;

		final var arg = getNthArg(bodyStmt, 0);
		if (arg == null)
			return null;
		final var argInner = arg.getFirstChild();
		if (argInner == null || argInner.getType() != TokenTypes.METHOD_CALL)
			return null;
		if (!"get".equals(getCallMethodName(argInner)))
			return null;
		if (getArgCount(argInner) != 1)
			return null;

		final var getArg = getNthArg(argInner, 0);
		if (getArg == null || !isIdent(getArg.getFirstChild(), loopVar))
			return null;

		final var getReceiverNode = getReceiver(argInner);
		if (getReceiverNode == null)
			return null;
		// the loop reads the source anew for each size() and get(i), the rewrite once
		if (!isSameExpression(getReceiverNode, boundReceiver) || referencesVar(boundReceiver, loopVar)
				|| !AstQuery.isPureExpression(boundReceiver))
			return null;

		final var targetExpr = getReceiver(bodyStmt);
		final var target = sliceReceiver(lines, bodyStmt);
		final var source = AstSpan.sliceNode(lines, boundReceiver);
		if (targetExpr == null || target == null || source == null || referencesVar(targetExpr, loopVar))
			return null;
		if (!rewriteKeepsTarget(targetExpr, boundReceiver))
			return null;

		return new KindArgs(BulkKind.ADD_ALL, target, source, boundReceiver, targetExpr);
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkIndexedArrayOp(
			@Nonnull DetailAST bodyStmt,
			@Nonnull List<String> lines,
			@Nonnull String loopVar,
			@Nonnull DetailAST boundArrayExpr
	) {
		if (bodyStmt.getType() != TokenTypes.ASSIGN)
			return null;

		final var lhs = bodyStmt.getFirstChild();
		if (lhs == null || lhs.getType() != TokenTypes.INDEX_OP)
			return null;

		final var lhsArray = lhs.getFirstChild();
		if (lhsArray == null)
			return null;
		final var lhsIndex = unwrapExpr(lhsArray.getNextSibling());
		// the rewrite evaluates the array once, outside the loop, where the loop variable is not declared
		if (!isIdent(lhsIndex, loopVar) || referencesVar(lhsArray, loopVar))
			return null;

		final var rhs = lhs.getNextSibling();
		if (rhs == null)
			return null;

		if (rhs.getType() == TokenTypes.INDEX_OP) {
			final var rhsArray = rhs.getFirstChild();
			if (rhsArray == null)
				return null;
			final var rhsIndex = unwrapExpr(rhsArray.getNextSibling());
			if (!isIdent(rhsIndex, loopVar) || referencesVar(rhsArray, loopVar))
				return null;
			if (!AstText.exprText(rhsArray).equals(AstText.exprText(boundArrayExpr)))
				return null;
			if (!AstQuery.isPureExpression(rhsArray) || !AstQuery.isPureExpression(lhsArray))
				return null;

			final var src = AstSpan.sliceNode(lines, rhsArray);
			final var dst = AstSpan.sliceNode(lines, lhsArray);
			if (src == null || dst == null)
				return null;
			return new KindArgs(BulkKind.ARRAY_COPY, src, dst, rhsArray, lhsArray);
		}
		if (AstQuery.isPureExpression(rhs) && AstQuery.isPureExpression(lhsArray) && !referencesVar(rhs, loopVar)) {
			if (!AstText.exprText(lhsArray).equals(AstText.exprText(boundArrayExpr)))
				return null;
			if (sharesName(rhs, lhsArray))
				return null;

			final var arr = AstSpan.sliceNode(lines, lhsArray);
			final var value = AstSpan.sliceNode(lines, rhs);
			if (arr == null || value == null)
				return null;
			return new KindArgs(BulkKind.FILL, arr, value, rhs, lhsArray);
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static KindArgs checkIndexedForLoop(@Nonnull DetailAST ast, @Nonnull List<String> lines) {
		final var forInit = ast.findFirstToken(TokenTypes.FOR_INIT);
		if (forInit == null)
			return null;
		final var varDef = forInit.findFirstToken(TokenTypes.VARIABLE_DEF);
		if (varDef == null)
			return null;

		var varDefCount = 0;
		for (var child = forInit.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.VARIABLE_DEF)
				++varDefCount;
		}
		if (varDefCount != 1)
			return null;

		final var loopVarIdent = varDef.findFirstToken(TokenTypes.IDENT);
		if (loopVarIdent == null)
			return null;
		final var loopVar = loopVarIdent.getText();

		final var assign = varDef.findFirstToken(TokenTypes.ASSIGN);
		if (assign == null)
			return null;
		final var initExpr = assign.findFirstToken(TokenTypes.EXPR);
		if (initExpr == null)
			return null;
		final var initValue = initExpr.getFirstChild();
		if (initValue == null || !AstQuery.isZeroLiteral(initValue))
			return null;

		final var forCond = ast.findFirstToken(TokenTypes.FOR_CONDITION);
		if (forCond == null)
			return null;
		final var condExpr = forCond.findFirstToken(TokenTypes.EXPR);
		if (condExpr == null)
			return null;
		final var comparison = condExpr.getFirstChild();
		if (comparison == null || comparison.getType() != TokenTypes.LT)
			return null;
		final var lhs = comparison.getFirstChild();
		if (lhs == null)
			return null;
		final var rhs = lhs.getNextSibling();
		if (rhs == null || !isIdent(lhs, loopVar))
			return null;

		final var forIter = ast.findFirstToken(TokenTypes.FOR_ITERATOR);
		if (forIter == null || !isSimpleIncrement(forIter, loopVar))
			return null;

		final var bodyStmt = getSingleBodyStatement(ast);
		if (bodyStmt == null)
			return null;

		if (rhs.getType() == TokenTypes.METHOD_CALL) {
			if ("size".equals(getCallMethodName(rhs)) && getArgCount(rhs) == 0) {
				final var boundReceiver = getReceiver(rhs);
				if (boundReceiver != null)
					return checkIndexedAddAll(bodyStmt, lines, loopVar, boundReceiver);
			}
		}
		else if (rhs.getType() == TokenTypes.DOT && "length".equals(getLastIdentInDot(rhs))) {
			final var arrayExpr = rhs.getFirstChild();
			if (arrayExpr != null)
				return checkIndexedArrayOp(bodyStmt, lines, loopVar, arrayExpr);
		}
		return null;
	}

	/**
	 * Classifies {@code ast} (a {@code METHOD_CALL} or {@code LITERAL_FOR}) as a bulk-operation
	 * opportunity, returning the {@link BulkOp} or {@code null} when it does not fire. {@code lines}
	 * is the source the AST was parsed from, used to slice receiver/operand display text verbatim,
	 * and {@code filePath} the file it was read from, beside which a same-package type may sit
	 * ({@link AbstractResolvingCheck#resolveBeside}); null when there is none.
	 */
	@CheckReturnValue
	@Nullable
	public static BulkOp classify(@Nonnull DetailAST ast, @Nonnull List<String> lines, @Nullable String filePath) {
		return classify(ast, lines, ResolutionScope.of(ast), filePath);
	}

	/** As {@link #classify(DetailAST, List, String)}, against the scope the caller already holds. */
	@CheckReturnValue
	@Nullable
	private static BulkOp classify(
			@Nonnull DetailAST ast,
			@Nonnull List<String> lines,
			@Nonnull ResolutionScope scope,
			@Nullable String filePath
	) {
		final var kindArgs = switch (ast.getType()) {
			case TokenTypes.LITERAL_FOR -> ast.findFirstToken(TokenTypes.FOR_EACH_CLAUSE) != null
					? checkForEachLoop(ast, lines)
					: checkIndexedForLoop(ast, lines);
			case TokenTypes.METHOD_CALL -> checkForEachCall(ast, lines);
			default -> null;
		};
		final var gated = kindArgs == null ? null : applyTypeGate(kindArgs, scope, filePath);
		if (gated == null || namedClassTaken(ast, gated.kind(), scope, filePath))
			return null;
		final var start = AstSpan.spanStart(lines, ast);
		final var end = AstSpan.spanEnd(lines, ast);
		if (start == null || end == null)
			return null;
		return new BulkOp(
				gated.kind(),
				gated.first(),
				gated.second(),
				start.line(),
				start.index(),
				end.line(),
				end.index(),
				ast.getType() == TokenTypes.LITERAL_FOR,
				gated.sourceMayBeCopied()
		);
	}

	/**
	 * Locates the {@code METHOD_CALL} or {@code LITERAL_FOR} the check reported at {@code (line,
	 * column)} (0-based) in {@code root} and classifies it, or {@code null} when no such node
	 * exists. {@code lines} is the source the AST was parsed from, and {@code filePath} the file it
	 * was read from, as {@link #classify(DetailAST, List, String)} takes them.
	 */
	@CheckReturnValue
	@Nullable
	public static BulkOp classifyAt(
			@Nonnull DetailAST root,
			@Nonnull List<String> lines,
			int line,
			int column,
			@Nullable String filePath
	) {
		final var node = AstQuery.findNodeAt(
				root,
				line,
				column,
				n -> n.getType() == TokenTypes.METHOD_CALL || n.getType() == TokenTypes.LITERAL_FOR
		);
		return node == null ? null : classify(node, lines, ResolutionScope.of(root), filePath);
	}

	@CheckReturnValue
	@Nullable
	private static String componentKey(@Nonnull ProvenTypes types, @Nonnull DetailAST array) {
		final var key = types.keyOf(array);
		if (key == null || !key.endsWith("[]"))
			return null;

		final var component = key.substring(0, key.length() - 2);
		return ReflectionUtil.UNKNOWN_TYPE_KEY.equals(ProvenTypes.base(component)) ? null : component;
	}

	/**
	 * Whether {@code Arrays.fill(array, value)} compiles and stores into {@code array} what the
	 * loop's {@code array[i] = value} does. The loop's assignment narrows an {@code int} constant to
	 * a {@code byte}, {@code short} or {@code char} element, or into their boxes (JLS 5.2), which a
	 * method argument never does (JLS 5.3): {@code Arrays.fill(byte[], 0)} does not compile, and
	 * {@code Arrays.fill(Byte[], 0)} stores an {@code Integer} and throws
	 * {@link ArrayStoreException}. So a primitive component needs the value's proven type, unboxed,
	 * to be it or to widen to it (JLS 5.1.2), and a reference component needs a primitive value's
	 * box to be assignable to it, while a value of any other or unproven type is stored as the loop
	 * stores it, except into the boxes the narrowing reaches.
	 */
	@CheckReturnValue
	private static boolean fillStoresValue(@Nonnull DetailAST array, @Nonnull DetailAST value) {
		final var types = ProvenTypes.forFileOf(array);
		final var component = componentKey(types, array);
		if (component == null)
			return false;

		final var valueKey = valueKey(types, value);
		if (BOXES.containsKey(component)) {
			final var primitive = valueKey == null ? null : unboxed(valueKey);
			return primitive != null
					&& (primitive.equals(component) || RedundantCastCheck.isWideningPrimitive(primitive, component));
		}
		return valueKey != null && BOXES.containsKey(valueKey)
				? ReflectionUtil.acceptsValueOfType(component, BOXES.get(valueKey))
				: valueKey != null || !NARROWING_BOXES.contains(component);
	}

	/**
	 * The type of a {@code forEach} lambda parameter, which carries no declared type of its own:
	 * {@code v} in {@code map.forEach((k, v) -> ...)} takes its type from {@code map}. A one-parameter
	 * lambda is {@code Iterable.forEach}'s {@code Consumer<T>}, a two-parameter one
	 * {@code Map.forEach}'s {@code BiConsumer<K, V>}, so the n-th parameter reads the n-th argument
	 * the receiver's type passes to {@code Iterable} or {@code Map}, through its supertypes
	 * ({@link ProvenTypes#supertypeArgumentsOf}): {@code class Tagged<K, V> extends ArrayList<V>}
	 * hands its elements {@code V}, not its first argument. Restricted to {@code forEach} precisely
	 * because that ordering is not general: {@code Map.merge}'s {@code BiFunction<V, V, V>} would
	 * map its first parameter to {@code V}.
	 */
	@CheckReturnValue
	@Nullable
	private static String forEachLambdaParamType(@Nonnull DetailAST ident) {
		for (var scopeNode = ident.getParent(); scopeNode != null; scopeNode = scopeNode.getParent()) {
			if (scopeNode.getType() != TokenTypes.LAMBDA)
				continue;

			final var index = lambdaParamIndex(scopeNode, ident.getText());
			if (index < 0)
				return null;

			final var elist = scopeNode.getParent();
			final var call = elist == null ? null : elist.getParent();
			if (call == null || call.getType() != TokenTypes.METHOD_CALL)
				return null;
			if (!"forEach".equals(getCallMethodName(call)))
				return null;

			final var receiver = getReceiver(call);
			if (receiver == null || receiver.getType() != TokenTypes.IDENT)
				return null;

			final var arity = lambdaParamCount(scopeNode);
			final var arguments = arity == 1 || arity == 2
					? ProvenTypes.forFileOf(receiver).supertypeArgumentsOf(
							receiver, arity == 1 ? ITERABLE_FQCN : MAP_FQCN
					)
					: null;
			final var argument = arguments == null || index >= arguments.size() ? null : arguments.get(index);
			final var base = ProvenTypes.isExact(argument) ? ProvenTypes.base(argument) : null;
			return base == null || base.startsWith("#") || base.startsWith("'") ? null : base;
		}
		return null;
	}

	@CheckReturnValue
	private static int getArgCount(@Nonnull DetailAST methodCall) {
		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		return elist == null ? 0 : AstQuery.countArguments(elist);
	}

	@CheckReturnValue
	@Nullable
	private static String getCallMethodName(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		return dot != null ? getLastIdentInDot(dot) : null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST getLambdaBodyStatement(@Nonnull DetailAST lambda) {
		final var hasParens = lambda.findFirstToken(TokenTypes.RPAREN) != null;
		var pastParams = false;
		for (var child = lambda.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (hasParens) {
				if (child.getType() == TokenTypes.RPAREN) {
					pastParams = true;
					continue;
				}
			}
			else if (!pastParams && child.getType() == TokenTypes.IDENT) {
				pastParams = true;
				continue;
			}
			if (!pastParams)
				continue;
			if (child.getType() == TokenTypes.EXPR)
				return child.getFirstChild();
			if (child.getType() == TokenTypes.SLIST) {
				final var first = child.getFirstChild();
				if (first == null || first.getType() != TokenTypes.EXPR)
					return null;
				var next = first.getNextSibling();
				if (next != null && next.getType() == TokenTypes.SEMI)
					next = next.getNextSibling();
				if (next == null || next.getType() != TokenTypes.RCURLY || next.getNextSibling() != null)
					return null;
				return first.getFirstChild();
			}
			return child;
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static String getLastIdentInDot(@Nonnull DetailAST dot) {
		var last = dot.getFirstChild();
		if (last == null)
			return null;
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		return last.getType() == TokenTypes.IDENT ? last.getText() : null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST getNthArg(@Nonnull DetailAST methodCall, int n) {
		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return null;
		var idx = 0;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.COMMA)
				continue;
			// indexed over the same children getArgCount counts, so a bare argument node (a
			// lambda or method reference is not EXPR-wrapped) reads as unsupported here rather
			// than shifting every later argument one position left
			if (idx == n)
				return child.getType() == TokenTypes.EXPR ? child : null;
			++idx;
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST getReceiver(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		// grouping parens are siblings under the DOT, so the first child of `(src).f()` is the LPAREN
		return dot != null ? AstQuery.unwrapParensAndExpr(dot.getFirstChild()) : null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST getSingleBodyStatement(@Nonnull DetailAST forAst) {
		final var rparen = forAst.findFirstToken(TokenTypes.RPAREN);
		if (rparen == null)
			return null;
		final var body = rparen.getNextSibling();
		if (body == null)
			return null;
		if (body.getType() == TokenTypes.SLIST) {
			final var first = body.getFirstChild();
			if (first == null || first.getType() != TokenTypes.EXPR)
				return null;
			var next = first.getNextSibling();
			if (next != null && next.getType() == TokenTypes.SEMI)
				next = next.getNextSibling();
			if (next == null || next.getType() != TokenTypes.RCURLY || next.getNextSibling() != null)
				return null;
			return first.getFirstChild();
		}
		return body.getType() == TokenTypes.EXPR ? body.getFirstChild() : null;
	}

	@CheckReturnValue
	private static boolean isIdent(@Nullable DetailAST ast, @Nonnull String name) {
		return ast != null && ast.getType() == TokenTypes.IDENT && name.equals(ast.getText());
	}

	/**
	 * Whether {@code expr} is a bare name binding a local variable or a parameter where it is read, which
	 * nothing outside its method or lambda can assign. A name binding nothing the file shows answers false.
	 */
	@CheckReturnValue
	private static boolean isLocalName(@Nonnull DetailAST expr) {
		if (expr.getType() != TokenTypes.IDENT)
			return false;

		final var declarator = AstResolve.variableDeclarator(expr, expr.getText());
		return declarator != null && switch (declarator.getType()) {
			case TokenTypes.PARAMETER_DEF, TokenTypes.RESOURCE -> true;
			case TokenTypes.VARIABLE_DEF -> declarator.getParent().getType() != TokenTypes.OBJBLOCK;
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isNoArgCallOnVar(
			@Nullable DetailAST ast,
			@Nonnull String varName,
			@Nonnull String methodName
	) {
		if (ast == null || ast.getType() != TokenTypes.METHOD_CALL)
			return false;
		return methodName.equals(getCallMethodName(ast)) && getArgCount(ast) == 0 && isIdent(getReceiver(ast), varName);
	}

	@CheckReturnValue
	private static boolean isNullLiteral(@Nullable DetailAST ast) {
		return ast != null && ast.getType() == TokenTypes.LITERAL_NULL;
	}

	/**
	 * Whether {@code expr} is a local or a parameter ({@link #isLocalName}) given the {@code null} literal
	 * anywhere: its initializer, or an assignment where the name binds it. The loop over an empty source
	 * never reads it, while the bulk call throws {@link NullPointerException}. Every definition counts, not
	 * only the one reaching the loop, so a {@code null} replaced before the loop refuses too.
	 */
	@CheckReturnValue
	private static boolean isNullLocal(@Nonnull DetailAST expr) {
		if (!isLocalName(expr))
			return false;

		final var name = expr.getText();
		final var declarator = AstResolve.variableDeclarator(expr, name);
		final var initializer = declarator.findFirstToken(TokenTypes.ASSIGN);
		if (initializer != null && isNullLiteral(AstQuery.unwrapParensAndExpr(initializer.getFirstChild())))
			return true;

		final var parent = declarator.getParent();
		final var scope = switch (parent.getType()) {
			case TokenTypes.FOR_EACH_CLAUSE, TokenTypes.FOR_INIT, TokenTypes.PARAMETERS -> parent.getParent();
			// a local declared in one switch group stays in scope in every group after it
			case TokenTypes.SLIST -> parent.getParent().getType() == TokenTypes.CASE_GROUP
					? parent.getParent().getParent()
					: parent;
			default -> parent;
		};
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(scope);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.ASSIGN && node != initializer) {
				final var assigned = AstQuery.unwrapParensAndExpr(node.getFirstChild());
				if (isIdent(assigned, name) && isNullLiteral(AstQuery.unwrapParensAndExprFromEnd(node.getLastChild()))
						&& AstResolve.variableDeclarator(assigned, name) == declarator)
					return true;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * Whether {@code expr} is an array whose component is a reference type, the only array shape
	 * {@code Collections.addAll} accepts. A declaration spells an array {@code Foo[]} while
	 * reflection spells it {@code [LFoo;}, so both are read here.
	 */
	@CheckReturnValue
	private static boolean isObjectArraySource(@Nonnull DetailAST expr, @Nonnull ResolutionScope scope) {
		// expressionTypeName's pattern-variable fallback over-answers, which its own contract says is
		// safe only for callers that REFUSE on the answer; this one rewrites on it
		if (expr.getType() == TokenTypes.IDENT && !AstResolve.variableIsBound(expr, expr.getText()))
			return false;

		final var name = AstResolve.expressionTypeName(expr, scope.packageName(), scope.imports());
		if (name == null)
			return false;

		// `[[I` and `[Ljava.lang.String;` are both arrays of a reference component; only a
		// single-bracket primitive descriptor such as `[I` is not
		if (name.startsWith("["))
			return name.startsWith("[[") || name.startsWith("[L");

		if (!name.endsWith("[]"))
			return false;

		final var component = name.substring(0, name.length() - 2);
		return component.endsWith("[]")
				|| ReflectionUtil.resolveClassName(component, scope.packageName(), scope.imports()) != null;
	}

	/**
	 * Whether {@code first} and {@code second} are written alike. A bulk call copying a collection into
	 * itself is not the loop it replaces: the loop over a growing list never ends or throws
	 * {@code ConcurrentModificationException}, while {@code list.addAll(list)} doubles it.
	 */
	@CheckReturnValue
	private static boolean isSameExpression(@Nonnull DetailAST first, @Nonnull DetailAST second) {
		return AstText.exprText(first).equals(AstText.exprText(second));
	}

	@CheckReturnValue
	private static boolean isSimpleIncrement(@Nonnull DetailAST forIter, @Nonnull String varName) {
		final var elist = forIter.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return false;
		var exprCount = 0;
		DetailAST expr = null;
		for (var child = elist.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.EXPR) {
				expr = child;
				++exprCount;
			}
		}
		if (exprCount != 1 || expr == null)
			return false;
		final var incr = expr.getFirstChild();
		if (incr == null)
			return false;
		if (incr.getType() != TokenTypes.INC && incr.getType() != TokenTypes.POST_INC)
			return false;
		return isIdent(incr.getFirstChild(), varName);
	}

	@CheckReturnValue
	private static int lambdaParamCount(@Nonnull DetailAST lambda) {
		final var params = lambda.findFirstToken(TokenTypes.PARAMETERS);
		return params == null ? 1 : params.getChildCount(TokenTypes.PARAMETER_DEF);
	}

	@CheckReturnValue
	private static int lambdaParamIndex(@Nonnull DetailAST lambda, @Nonnull String name) {
		final var params = lambda.findFirstToken(TokenTypes.PARAMETERS);
		if (params == null) {
			final var naked = lambda.getFirstChild();
			return naked != null && naked.getType() == TokenTypes.IDENT && name.equals(naked.getText()) ? 0 : -1;
		}

		var index = 0;
		for (var param = params.getFirstChild(); param != null; param = param.getNextSibling()) {
			if (param.getType() != TokenTypes.PARAMETER_DEF)
				continue;
			final var ident = param.findFirstToken(TokenTypes.IDENT);
			if (ident != null && name.equals(ident.getText()))
				return index;
			++index;
		}
		return -1;
	}

	@CheckReturnValue
	@Nonnull
	private static String messageKey(@Nonnull BulkKind kind) {
		return switch (kind) {
			case ADD_ALL -> MSG_ADDALL;
			case ARRAY_COPY -> MSG_ARRAYCOPY;
			case COLLECTIONS_ADD_ALL -> MSG_COLLECTIONSADDALL;
			case FILL -> MSG_FILL;
			case PUT_ALL -> MSG_PUTALL;
		};
	}

	/**
	 * Whether the JDK class the rewrite for {@code kind} names ({@code Collections}, {@code System}
	 * or {@code Arrays}) would not be that class at {@code site}, as
	 * {@link ProvenTypes#mayImportJdkType} reads it; or a source file of the name sits beside
	 * {@code filePath} and no single-type import names the JDK class, so a class of the file's
	 * package takes it (JLS 7.5.2).
	 */
	@CheckReturnValue
	private static boolean namedClassTaken(
			@Nonnull DetailAST site,
			@Nonnull BulkKind kind,
			@Nonnull ResolutionScope scope,
			@Nullable String filePath
	) {
		final var fqcn = switch (kind) {
			case ADD_ALL, PUT_ALL -> null;
			case ARRAY_COPY -> SYSTEM_FQCN;
			case COLLECTIONS_ADD_ALL -> COLLECTIONS_FQCN;
			case FILL -> ARRAYS_FQCN;
		};
		if (fqcn == null)
			return false;

		final var named = fqcn.substring(fqcn.lastIndexOf('.') + 1);
		return !ProvenTypes.forFileOf(site).mayImportJdkType(site, fqcn)
				|| !scope.imports().contains(fqcn) && siblingSourceFileExists(filePath, named);
	}

	@CheckReturnValue
	private static boolean referencesVar(@Nonnull DetailAST ast, @Nonnull String varName) {
		// avoids the unbounded recursion depth that the equivalent recursive walk would
		// incur on deeply-nested generated code
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && varName.equals(node.getText()))
				return true;
			for (var child = node.getLastChild(); child != null; child = child.getPreviousSibling())
				stack.push(child);
		}
		return false;
	}

	@CheckReturnValue
	@Nullable
	private static String resolvedTypeOf(
			@Nonnull DetailAST expr, @Nonnull ResolutionScope scope, @Nullable String filePath
	) {
		var name = AstResolve.expressionTypeName(expr, scope.packageName(), scope.imports());
		if (name == null && expr.getType() == TokenTypes.IDENT)
			name = forEachLambdaParamType(expr);
		return name == null ? null : resolveBeside(name, scope.packageName(), scope.imports(), filePath);
	}

	/**
	 * Whether the bulk call keeps what the loop does with {@code target}, which the call evaluates once
	 * and before {@code source}, while the loop evaluates the source first and the target once per
	 * element, so never over an empty source: the target is pure ({@link AstQuery#isPureExpression}),
	 * is not a local given {@code null} ({@link #isNullLocal}), is not the source
	 * ({@link #isSameExpression}), and both evaluate alike in either order ({@link #swapKeepsValues}).
	 */
	@CheckReturnValue
	private static boolean rewriteKeepsTarget(@Nonnull DetailAST target, @Nonnull DetailAST source) {
		return AstQuery.isPureExpression(target) && !isNullLocal(target) && !isSameExpression(target, source)
				&& swapKeepsValues(source, target);
	}

	/**
	 * Whether {@code value} reads a name {@code array} is written with. The loop re-reads its value
	 * after each store, so {@code arr[i] = -arr[0]} reads the element its first iteration replaced,
	 * while {@code Arrays.fill} reads the value once, before any store.
	 */
	@CheckReturnValue
	private static boolean sharesName(@Nonnull DetailAST value, @Nonnull DetailAST array) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(array);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && referencesVar(value, node.getText()))
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * Slices the source text of {@code methodRef}'s qualifier: from the qualifier's start up to the
	 * {@code ::} (the {@code METHOD_REF} node's own position), so a type witness ({@code x::<T>m})
	 * and the method name are excluded.
	 */
	@CheckReturnValue
	@Nullable
	private static String sliceMethodRefQualifier(@Nonnull List<String> lines, @Nonnull DetailAST methodRef) {
		final var first = methodRef.getFirstChild();
		if (first == null)
			return null;
		final var start = AstSpan.spanStart(lines, first);
		if (start == null || start.line() != methodRef.getLineNo() - 1)
			return null;
		final var lineText = lines.get(start.line());
		final var end = LineText.charIndexOfColumn(lineText, methodRef.getColumnNo());
		if (end < 0 || start.index() > end)
			return null;
		final var qualifier = lineText.substring(start.index(), end);
		return qualifier.isEmpty() ? null : qualifier;
	}

	/**
	 * Slices the source text of a dotted call's receiver: every child of the call's {@code DOT}
	 * except the trailing method-name identifier and a type witness ahead of it ({@code t.<T>add}).
	 * The witness belongs to the replaced call, and the bulk call it becomes is not generic. Returns
	 * {@code null} when the call has no dotted receiver.
	 */
	@CheckReturnValue
	@Nullable
	private static String sliceReceiver(@Nonnull List<String> lines, @Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;
		final var method = dot.getLastChild();
		final var first = dot.getFirstChild();
		if (method == null || first == null || first == method)
			return null;
		var lastReceiverChild = method.getPreviousSibling();
		if (lastReceiverChild != null && lastReceiverChild.getType() == TokenTypes.TYPE_ARGUMENTS)
			lastReceiverChild = lastReceiverChild.getPreviousSibling();
		if (lastReceiverChild == null)
			return null;
		return AstSpan.sliceSpan(lines, AstSpan.spanStart(lines, first), AstSpan.spanEnd(lines, lastReceiverChild));
	}

	/**
	 * Whether evaluating {@code later} before {@code earlier} gives each the value it has the other way
	 * round: when neither has a side effect ({@link AstQuery#isSideEffectFree}), or when one is a local or
	 * a parameter ({@link #isLocalName}) the other does not assign, since nothing else can. A call may
	 * assign any field, so {@code names.addAll(defaults())} is not
	 * {@code for (var name : defaults()) names.add(name)} where {@code defaults()} replaces the field
	 * {@code names}.
	 */
	@CheckReturnValue
	private static boolean swapKeepsValues(@Nonnull DetailAST earlier, @Nonnull DetailAST later) {
		if (AstQuery.isSideEffectFree(earlier) && AstQuery.isSideEffectFree(later))
			return true;
		return isLocalName(earlier) && !assignsName(later, earlier.getText())
				|| isLocalName(later) && !assignsName(earlier, later.getText());
	}

	/** The primitive type {@code key} names or boxes, or null for any other key. */
	@CheckReturnValue
	@Nullable
	private static String unboxed(@Nonnull String key) {
		if (BOXES.containsKey(key))
			return key;
		for (var box : BOXES.entrySet()) {
			if (box.getValue().equals(key))
				return box.getKey();
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST unwrapExpr(@Nullable DetailAST ast) {
		return ast != null && ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
	}

	/**
	 * The proven type of {@code value} ({@link ProvenTypes#keyOf}), or null when unproven. A unary
	 * {@code +} or {@code -} promotes its operand's unboxed type (JLS 5.6), which the key reading
	 * leaves unanswered.
	 */
	@CheckReturnValue
	@Nullable
	private static String valueKey(@Nonnull ProvenTypes types, @Nonnull DetailAST value) {
		var operand = AstQuery.unwrapParensAndExpr(value);
		var unary = false;
		while (operand != null && UNARY_OPERATORS.contains(operand.getType())) {
			unary = true;
			operand = AstQuery.unwrapParensAndExpr(operand.getFirstChild());
		}

		final var key = operand == null ? null : types.keyOf(operand);
		if (key == null || ReflectionUtil.UNKNOWN_TYPE_KEY.equals(ProvenTypes.base(key)))
			return null;
		if (!unary)
			return key;

		final var primitive = unboxed(key);
		return primitive == null ? null : switch (primitive) {
			case "byte", "char", "int", "short" -> "int";
			case "double", "float", "long" -> primitive;
			default -> null;
		};
	}

	// both held per file rather than rebuilt per token: `getDefaultTokens` registers two very
	// common tokens, so redoing either at each visit is quadratic in file size
	@Nonnull
	private List<String> sourceLines = List.of();

	@Nonnull
	private ResolutionScope scope = ResolutionScope.EMPTY;

	@Override
	protected void beginFile(@Nullable DetailAST rootAST) {
		// a bare instance has no file contents, which a null root is the only signal of
		sourceLines = rootAST == null ? List.of() : List.of(getLines());
		scope = ResolutionScope.of(rootAST);
	}

	@Override
	protected void finishFile(@Nullable DetailAST rootAST) {
		scope = ResolutionScope.EMPTY;
		sourceLines = List.of();
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.LITERAL_FOR, TokenTypes.METHOD_CALL};
	}

	@Override
	protected void visitScopedToken(@Nonnull DetailAST ast) {
		final var op = classify(ast, sourceLines, scope, filePath());
		if (op == null)
			return;

		if (op.sourceMayBeCopied())
			logWarning(ast, MSG_ADDALL_WARNING, op.first(), op.second());
		else
			log(ast, messageKey(op.kind()), op.first(), op.second());
	}
}