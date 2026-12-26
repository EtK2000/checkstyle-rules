package com.etk2000.checkstyle;

import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiRule;
import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Whether a collection rewrite {@link PreferSpecificApiCheck} reports keeps what the code does at
 * runtime. What the rewrites produce ({@code List.of}, {@code Set.of}, {@code Map.of} and the
 * {@code copyOf}s) is not what they replace: it throws on a null element, key or value and on a null
 * query, refuses the mutations {@code Arrays.asList} and the empty and singleton collections accept,
 * copies where {@code Arrays.asList} and {@code Collections.unmodifiableList} are views, and
 * {@code List.of()} is one shared instance. {@code Stream.toList()} differs the other way: it accepts
 * the null element and null query that {@code Collectors.toUnmodifiableList()} throws on. So a rewrite
 * is reported only where every value it stores is proven non-null ({@link #provenNonNull}) and its
 * result is only read in ways both answer alike ({@link #readOnly}).
 */
record CollectionRewriteSafety(@Nonnull ProvenTypes types, @Nonnull Set<String> siblingTypes) {
	/**
	 * What a rewritten call evaluates to, which decides the read-only calls it may receive: a list or
	 * a set, which share every read-only call a set declares, or a map.
	 */
	private enum Kind {
		COLLECTION,
		MAP
	}

	/**
	 * A read-only call a rewritten result may receive: how many arguments it takes, and whether its
	 * first one must be proven non-null, since the JDK factories' collections throw on a null query.
	 */
	private record ReadOnlyCall(int arity, boolean provesArgument) {}

	/** The fewest elements {@code List.of} copies its varargs array for; it keeps up to two in fields. */
	private static final int LIST_OF_COPIED_LENGTH = 3;
	/** The most elements a fixed-arity {@code List.of} overload takes; more go through its varargs one. */
	private static final int LIST_OF_FIXED_ARITY = 10;
	/**
	 * How deep a proof follows nested expressions, constants, locals and stream steps. A constant
	 * initialized to itself, which only code that does not compile writes, would otherwise recurse
	 * without end; compiling code nested deeper is left unproven.
	 */
	private static final int MAX_PROOF_DEPTH = 16;
	private static final Map<String, Set<String>> NEVER_NULL_METHODS = Map.of(
			"java.lang.Integer", Set.of("valueOf"),
			"java.lang.String", Set.of("join", "valueOf")
	);
	private static final Map<Kind, Map<String, ReadOnlyCall>> READ_ONLY_CALLS = Map.of(
			Kind.COLLECTION, Map.ofEntries(
					Map.entry("contains", new ReadOnlyCall(1, true)),
					Map.entry("equals", new ReadOnlyCall(1, false)),
					Map.entry("forEach", new ReadOnlyCall(1, false)),
					Map.entry("get", new ReadOnlyCall(1, false)),
					Map.entry("getFirst", new ReadOnlyCall(0, false)),
					Map.entry("getLast", new ReadOnlyCall(0, false)),
					Map.entry("hashCode", new ReadOnlyCall(0, false)),
					Map.entry("indexOf", new ReadOnlyCall(1, true)),
					Map.entry("isEmpty", new ReadOnlyCall(0, false)),
					Map.entry("lastIndexOf", new ReadOnlyCall(1, true)),
					Map.entry("size", new ReadOnlyCall(0, false)),
					Map.entry("stream", new ReadOnlyCall(0, false)),
					Map.entry("toArray", new ReadOnlyCall(1, false)),
					Map.entry("toString", new ReadOnlyCall(0, false))
			),
			Kind.MAP, Map.of(
					"containsKey", new ReadOnlyCall(1, true),
					"containsValue", new ReadOnlyCall(1, true),
					"equals", new ReadOnlyCall(1, false),
					"forEach", new ReadOnlyCall(1, false),
					"get", new ReadOnlyCall(1, true),
					"getOrDefault", new ReadOnlyCall(2, true),
					"hashCode", new ReadOnlyCall(0, false),
					"isEmpty", new ReadOnlyCall(0, false),
					"size", new ReadOnlyCall(0, false),
					"toString", new ReadOnlyCall(0, false)
			)
	);
	/** The {@code Collections.unmodifiableX} methods, by the interface whose factories they may wrap. */
	private static final Map<String, String> WRAPPED_INTERFACES = Map.of(
			"unmodifiableList", "List",
			"unmodifiableMap", "Map",
			"unmodifiableSet", "Set"
	);
	/** The {@code java.util} collections a variable is commonly declared as, each with a {@code stream()}. */
	private static final Set<String> COLLECTION_TYPES =
			Set.of("ArrayList", "Collection", "HashSet", "LinkedHashSet", "LinkedList", "List", "Set");
	/** Operators that make a constant expression of constant operands (JLS 15.29). */
	private static final Set<Integer> CONSTANT_OPERATORS = Set.of(
			TokenTypes.BAND, TokenTypes.BNOT, TokenTypes.BOR, TokenTypes.BSR, TokenTypes.BXOR,
			TokenTypes.DIV, TokenTypes.EQUAL, TokenTypes.GE, TokenTypes.GT, TokenTypes.LAND,
			TokenTypes.LE, TokenTypes.LNOT, TokenTypes.LOR, TokenTypes.LT, TokenTypes.MINUS,
			TokenTypes.MOD, TokenTypes.NOT_EQUAL, TokenTypes.PLUS, TokenTypes.SL, TokenTypes.SR,
			TokenTypes.STAR, TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS
	);
	/**
	 * The {@code java.util} classes whose one-argument constructor copies a collection or map,
	 * leaving the argument unread afterwards.
	 */
	private static final Set<String> COPYING_CLASSES = Set.of(
			"ArrayDeque", "ArrayList", "HashMap", "HashSet", "LinkedHashMap", "LinkedHashSet", "LinkedList", "TreeMap", "TreeSet"
	);
	private static final Set<String> IMMUTABLE_FACTORIES = Set.of("copyOf", "of", "ofEntries");
	private static final Set<String> JUNIT_EQUALITY_ASSERTIONS = Set.of("assertEquals", "assertIterableEquals");
	/**
	 * Operators that always evaluate to a value, a primitive, which boxes, or a concatenated String,
	 * whatever their operands. The comparisons, {@code !}, {@code &&}, {@code ||} and
	 * {@code instanceof} are not among them: their {@code boolean} type is proven without them.
	 */
	private static final Set<Integer> NON_NULL_OPERATORS = Set.of(
			TokenTypes.BAND, TokenTypes.BAND_ASSIGN, TokenTypes.BNOT, TokenTypes.BOR,
			TokenTypes.BOR_ASSIGN, TokenTypes.BSR, TokenTypes.BSR_ASSIGN, TokenTypes.BXOR,
			TokenTypes.BXOR_ASSIGN, TokenTypes.DEC, TokenTypes.DIV, TokenTypes.DIV_ASSIGN,
			TokenTypes.INC, TokenTypes.MINUS, TokenTypes.MINUS_ASSIGN, TokenTypes.MOD, TokenTypes.MOD_ASSIGN,
			TokenTypes.PLUS, TokenTypes.PLUS_ASSIGN, TokenTypes.POST_DEC, TokenTypes.POST_INC,
			TokenTypes.SL, TokenTypes.SL_ASSIGN, TokenTypes.SR, TokenTypes.SR_ASSIGN,
			TokenTypes.STAR, TokenTypes.STAR_ASSIGN, TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS
	);
	private static final Set<Integer> NON_NULL_TOKENS = Set.of(
			TokenTypes.ARRAY_INIT, TokenTypes.CHAR_LITERAL, TokenTypes.LAMBDA, TokenTypes.LITERAL_FALSE,
			TokenTypes.LITERAL_NEW, TokenTypes.LITERAL_THIS, TokenTypes.LITERAL_TRUE, TokenTypes.METHOD_REF,
			TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG,
			TokenTypes.STRING_LITERAL, TokenTypes.TEXT_BLOCK_LITERAL_BEGIN
	);
	private static final Set<String> PRIMITIVE_STREAMS = Set.of(
			"java.util.stream.DoubleStream", "java.util.stream.IntStream", "java.util.stream.LongStream"
	);
	/** The nodes an expression statement stands in: a block, or a statement whose body has no braces. */
	private static final Set<Integer> STATEMENT_HOLDERS = Set.of(
			TokenTypes.LITERAL_DO, TokenTypes.LITERAL_ELSE, TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_IF,
			TokenTypes.LITERAL_WHILE, TokenTypes.SLIST
	);
	/** The {@code Stream} methods that answer a {@code Stream} whatever their arguments. */
	private static final Set<String> STREAM_STEPS = Set.of(
			"distinct", "dropWhile", "filter", "flatMap", "limit", "map", "mapMulti", "peek", "skip", "sorted", "takeWhile"
	);
	/** Stream steps that pass on only elements of their own receiver. */
	private static final Set<String> SUBSET_STREAM_STEPS = Set.of("distinct", "filter", "limit", "skip", "sorted");
	private static final String STREAM_FQCN = "java.util.stream.Stream";

	@CheckReturnValue
	private static boolean assignsAny(@Nonnull List<DetailAST> names, @Nonnull String name) {
		for (var ident : names) {
			if (writesName(ident.getParent(), name))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST blockAround(@Nonnull DetailAST node) {
		var scope = node.getParent();
		while (scope.getType() != TokenTypes.SLIST && scope.getType() != TokenTypes.OBJBLOCK)
			scope = scope.getParent();
		return scope;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST castOperand(@Nonnull DetailAST typecast) {
		return AstQuery.unwrapParensAndExpr(typecast.findFirstToken(TokenTypes.RPAREN).getNextSibling());
	}

	/**
	 * The first child of {@code node} that is not a parenthesis: the receiver of a {@code DOT}, the
	 * target of an assignment. The parser keeps the parentheses of {@code (x).y} as siblings.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST firstOperand(@Nonnull DetailAST node) {
		return AstQuery.unwrapParensAndExpr(node.getFirstChild());
	}

	/** Whether {@code creation}, an array {@code new}, makes a one-dimensional array of a primitive type. */
	@CheckReturnValue
	private static boolean isPrimitiveVector(@Nonnull DetailAST creation) {
		var dimensions = 0;
		for (var child = creation.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.ARRAY_DECLARATOR)
				++dimensions;
		}
		return dimensions == 1 && ProvenTypes.isPrimitive(creation.getFirstChild().getText());
	}

	@CheckReturnValue
	@Nonnull
	private static Kind kindOf(@Nonnull DetailAST call) {
		return switch (methodName(call)) {
			case "emptyMap", "singletonMap", "unmodifiableMap" -> Kind.MAP;
			default -> Kind.COLLECTION;
		};
	}

	/**
	 * Whether the {@code List.of} that {@code rule} rewrites {@code call} into copies an array the
	 * replaced {@code Arrays.asList}, bare or under {@code unmodifiableList}, only views: either it
	 * passes more than {@link #LIST_OF_FIXED_ARITY} elements, which only the varargs overload takes,
	 * or its sole argument is a fresh array of references with {@link #LIST_OF_COPIED_LENGTH} or more
	 * initializer elements, which {@code List.of} takes as its varargs array. A one-dimensional
	 * primitive array is a single element of the list instead.
	 */
	@CheckReturnValue
	static boolean listOfCopiesArray(@Nonnull ApiRule rule, @Nonnull DetailAST call) {
		final var asList = switch (rule) {
			case ARRAYS_AS_LIST -> call;
			case UNMODIFIABLE_AS_LIST -> firstOperand(call.findFirstToken(TokenTypes.ELIST));
			default -> null;
		};
		if (asList == null)
			return false;

		final var arguments = AstQuery.argumentsIn(asList);
		if (arguments.size() > LIST_OF_FIXED_ARITY)
			return true;
		if (arguments.size() != 1)
			return false;

		final var creation = AstQuery.unwrapParensAndExpr(arguments.getFirst());
		final var initializer = creation.findFirstToken(TokenTypes.ARRAY_INIT);
		if (creation.getType() != TokenTypes.LITERAL_NEW || initializer == null || isPrimitiveVector(creation))
			return false;

		final var elements = initializer.getChildCount() - initializer.getChildCount(TokenTypes.COMMA)
				- initializer.getChildCount(TokenTypes.RCURLY);
		return elements >= LIST_OF_COPIED_LENGTH;
	}

	@CheckReturnValue
	@Nonnull
	private static String methodName(@Nonnull DetailAST call) {
		final var name = AstQuery.getMethodName(call);
		return name == null ? "" : name;
	}

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> operands(@Nonnull DetailAST node) {
		final var operands = new ArrayList<DetailAST>();
		for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var type = child.getType();
			if (type != TokenTypes.COLON && type != TokenTypes.LPAREN && type != TokenTypes.RPAREN)
				operands.add(child);
		}
		return operands;
	}

	/**
	 * Whether {@code rule}'s rewrite of {@code call}, which the check's detector accepted, keeps the
	 * code's runtime behavior. The rules that rewrite no collection always do.
	 */
	@CheckReturnValue
	static boolean preservesBehavior(
			@Nonnull ApiRule rule, @Nonnull DetailAST call, @Nonnull Set<String> siblingTypes
	) {
		final var safety = new CollectionRewriteSafety(ProvenTypes.forFileOf(call, siblingTypes), siblingTypes);
		return switch (rule) {
			case ARRAYS_AS_LIST -> safety.asListElementsProven(call) && safety.readOnly(call);
			case COLLECT_TO_LIST -> safety.streamNeverNull(firstOperand(call.getFirstChild()), 0)
					&& safety.holderTakesStreamList(call)
					&& safety.readOnly(call);
			case COLLECTIONS_COPY_OF -> safety.wrapsImmutableFactory(call) && safety.readOnly(call);
			case COLLECTIONS_FACTORY -> safety.factoryElementsProven(call) && safety.readOnly(call);
			case UNMODIFIABLE_AS_LIST -> safety.asListElementsProven(
					firstOperand(call.findFirstToken(TokenTypes.ELIST))
			)
					&& safety.readOnly(call);
			default -> true;
		};
	}

	@CheckReturnValue
	private static boolean readsLocal(@Nonnull DetailAST node, @Nonnull DetailAST scope, @Nonnull String name) {
		return node.getType() == TokenTypes.IDENT
				&& name.equals(node.getText())
				&& readsVariable(node)
				&& !shadowedBetween(node, scope, name);
	}

	/**
	 * Whether the bare name {@code ident} may read a variable: it is not the member a {@code .} or
	 * {@code ::} selects, nor the name of a method it calls. Anything else of the name, a label or a
	 * declaration included, is taken to be a read, which only ever refuses a rewrite.
	 */
	@CheckReturnValue
	private static boolean readsVariable(@Nonnull DetailAST ident) {
		final var parent = ident.getParent();
		return switch (parent.getType()) {
			case TokenTypes.DOT, TokenTypes.METHOD_REF -> firstOperand(parent) == ident;
			case TokenTypes.METHOD_CALL -> false;
			default -> true;
		};
	}

	/**
	 * The node holding the scope of the local {@code declarator}: its block, or for a block of a
	 * {@code switch} case group, the {@code switch}, since the later case groups are in scope too.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST scopeOf(@Nonnull DetailAST declarator) {
		final var block = declarator.getParent();
		final var group = block.getParent();
		return group.getType() == TokenTypes.CASE_GROUP ? group.getParent() : block;
	}

	/**
	 * Whether a type between {@code ident} and {@code scope}, the node holding the scope of the local
	 * {@code name}, hides that local: a local record, whose components are its fields, or a class or
	 * anonymous class whose body declares a field of the name. A field a body inherits is not seen
	 * here, so such a read is taken to be the local's.
	 */
	@CheckReturnValue
	private static boolean shadowedBetween(@Nonnull DetailAST ident, @Nonnull DetailAST scope, @Nonnull String name) {
		for (var ancestor = ident.getParent(); ancestor != scope; ancestor = ancestor.getParent()) {
			if (ancestor.getType() == TokenTypes.RECORD_DEF
					|| ancestor.getType() == TokenTypes.OBJBLOCK
							&& AstQuery.declaredMember(ancestor, TokenTypes.VARIABLE_DEF, name) != null)
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code node} assigns the bare name {@code name}, parenthesized or not. An increment or
	 * decrement, which never leaves a null, does not count.
	 */
	@CheckReturnValue
	private static boolean writesName(@Nonnull DetailAST node, @Nonnull String name) {
		if (!AstQuery.isAssignmentOperator(node.getType()))
			return false;

		final var target = firstOperand(node);
		return target.getType() == TokenTypes.IDENT && name.equals(target.getText());
	}

	/**
	 * Whether {@code call}, an {@code Arrays.asList}, rewrites to a list of the same elements: every
	 * argument proven non-null, since {@code List.of} throws on a null element, and a sole argument
	 * either proven no array or a fresh one ({@link #freshArrayNeverHoldsNull}). {@code asList(array)}
	 * is a view writing through to {@code array}, where {@code List.of(array)} is a copy.
	 */
	@CheckReturnValue
	private boolean asListElementsProven(@Nonnull DetailAST call) {
		final var arguments = AstQuery.argumentsIn(call);
		if (arguments.size() == 1) {
			return freshArrayNeverHoldsNull(arguments.getFirst())
					|| provenNonNull(arguments.getFirst(), 0) && provenNonArray(arguments.getFirst());
		}

		for (var argument : arguments) {
			if (!provenNonNull(argument, 0))
				return false;
		}
		return true;
	}

	/**
	 * Whether the expression {@code node} is a compile-time constant (JLS 15.29), which javac inlines
	 * wherever it is read, so even a read before its field's initializer runs sees the value.
	 */
	@CheckReturnValue
	private boolean constantExpression(@Nonnull DetailAST node, int depth) {
		final var expression = AstQuery.unwrapParensAndExpr(node);
		if (depth > MAX_PROOF_DEPTH)
			return false;

		return switch (expression.getType()) {
			case TokenTypes.CHAR_LITERAL, TokenTypes.LITERAL_FALSE, TokenTypes.LITERAL_TRUE, TokenTypes.NUM_DOUBLE,
			     TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG, TokenTypes.STRING_LITERAL,
			     TokenTypes.TEXT_BLOCK_LITERAL_BEGIN -> true;
			case TokenTypes.DOT -> {
				final var owner = types.typeNamedBy(firstOperand(expression), expression);
				yield owner != null && constantField(owner, expression.getLastChild().getText(), depth);
			}
			case TokenTypes.IDENT -> {
				final var declarator = types.declaratorOf(expression);
				yield declarator != null && constantVariable(declarator, depth + 1);
			}
			case TokenTypes.TYPECAST -> {
				final var cast = expression.findFirstToken(TokenTypes.TYPE).getFirstChild();
				yield (ProvenTypes.isPrimitive(cast.getText())
						|| ProvenTypes.STRING_FQCN.equals(types.keyOf(expression)))
						&& constantExpression(castOperand(expression), depth + 1);
			}
			default -> {
				if (expression.getType() != TokenTypes.QUESTION && !CONSTANT_OPERATORS.contains(expression.getType()))
					yield false;
				for (var operand : operands(expression)) {
					if (!constantExpression(operand, depth + 1))
						yield false;
				}
				yield true;
			}
		};
	}

	/**
	 * Whether the field {@code name} of the type {@code owner} names is a constant variable, of this
	 * file ({@link #constantVariable}) or of a class on the classpath.
	 */
	@CheckReturnValue
	private boolean constantField(@Nonnull String owner, @Nonnull String name, int depth) {
		final var body = types.sameFileBody(owner);
		if (body == null)
			return ReflectionUtil.isConstantField(owner, name, types.packageName());

		final var field = AstQuery.declaredMember(body, TokenTypes.VARIABLE_DEF, name);
		return field != null && constantVariable(field, depth + 1);
	}

	/**
	 * Whether the qualified name {@code dot} reads a value that is never null: a class literal, a
	 * qualified {@code this}, an enum constant read outside the body of its enum
	 * ({@link #nameNeverNull}), or a constant variable ({@link #constantField}).
	 */
	@CheckReturnValue
	private boolean constantMember(@Nonnull DetailAST dot, int depth) {
		final var member = dot.getLastChild();
		if (member.getType() == TokenTypes.LITERAL_CLASS || member.getType() == TokenTypes.LITERAL_THIS)
			return true;

		final var owner = types.typeNamedBy(firstOperand(dot), dot);
		if (owner == null)
			return false;

		if (constantField(owner, member.getText(), depth))
			return true;

		final var body = types.sameFileBody(owner);
		return body == null
				? ReflectionUtil.enumConstantTypeName(owner, member.getText()) != null
				: AstQuery.declaredMember(body, TokenTypes.ENUM_CONSTANT_DEF, member.getText()) != null
						&& !ProvenTypes.encloses(body, dot);
	}

	/**
	 * Whether {@code declarator} is a constant variable (JLS 4.12.4) of this file: a {@code final}
	 * variable, an interface's field being one whether it says so or not (JLS 9.3), of a primitive
	 * type or {@code String}, initialized to a constant expression.
	 */
	@CheckReturnValue
	private boolean constantVariable(@Nonnull DetailAST declarator, int depth) {
		if (!AstQuery.hasModifier(declarator, TokenTypes.FINAL) && !FieldSortingCheck.isInterfaceMember(declarator))
			return false;

		final var key = ProvenTypes.declaredTypeKey(declarator);
		final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
		return (ProvenTypes.isPrimitive(key) || ProvenTypes.STRING_FQCN.equals(key))
				&& assign != null && constantExpression(assign.getFirstChild(), depth);
	}

	/**
	 * Whether the {@code Collections} factory {@code call} rewrites to a collection of the same
	 * elements: a singleton's element, or each of a singleton map's key and value, is proven non-null
	 * ({@code List.of(null)} throws), and a singleton's is not an array, which {@code List.of} and
	 * {@code Set.of} would spread into its elements where {@code singletonList} holds the array itself.
	 * The empty factories store nothing.
	 */
	@CheckReturnValue
	private boolean factoryElementsProven(@Nonnull DetailAST call) {
		final var arguments = AstQuery.argumentsIn(call);
		for (var argument : arguments) {
			if (!provenNonNull(argument, 0))
				return false;
		}
		return !"singleton".equals(methodName(call)) && !"singletonList".equals(methodName(call))
				|| provenNonArray(arguments.getFirst());
	}

	/**
	 * Whether {@code argument}, the sole argument of an {@code Arrays.asList}, is an array created
	 * right there, which nothing else holds, so the view {@code asList} gives of it and the copy
	 * {@code List.of} makes cannot be told apart, and whose elements are never null: a
	 * one-dimensional primitive array is one non-null element of both lists, and any other needs an
	 * initializer of proven elements.
	 */
	@CheckReturnValue
	private boolean freshArrayNeverHoldsNull(@Nonnull DetailAST argument) {
		final var creation = AstQuery.unwrapParensAndExpr(argument);
		if (creation.getType() != TokenTypes.LITERAL_NEW
				|| creation.findFirstToken(TokenTypes.ARRAY_DECLARATOR) == null)
			return false;

		if (isPrimitiveVector(creation))
			return true;

		final var initializer = creation.findFirstToken(TokenTypes.ARRAY_INIT);
		if (initializer == null)
			return false;

		for (var element = initializer.getFirstChild(); element != null; element = element.getNextSibling()) {
			if (element.getType() != TokenTypes.COMMA && element.getType() != TokenTypes.RCURLY
					&& !provenNonNull(element, 0))
				return false;
		}
		return true;
	}

	/**
	 * Whether what {@code call}, a {@code collect} into a list, is written into still compiles with
	 * {@code Stream.toList()}. The collector's element type is inferred from the type the call is
	 * assigned to, so {@code List<Object>} takes the strings of a stream, where {@code toList()}
	 * answers a list of the stream's own element type. So a local has to be written {@code var}, or
	 * with that very type as its one type argument; no other read-only use needs one wider.
	 */
	@CheckReturnValue
	private boolean holderTakesStreamList(@Nonnull DetailAST call) {
		final var assign = call.getParent().getParent();
		if (call.getParent().getType() != TokenTypes.EXPR || assign.getType() != TokenTypes.ASSIGN)
			return true;

		final var local = assign.getParent();
		if (PreferSpecificApiCheck.isVarLocal(local))
			return true;

		final var written = ProvenTypes.declaredTypeKey(local);
		final var element = streamElementKey(firstOperand(call.getFirstChild()));
		return written != null && ProvenTypes.isExact(element)
				&& List.of(element).equals(ProvenTypes.arguments(written));
	}

	/**
	 * Whether the local {@code declarator} holds a rewritten result of {@code kind} that every read
	 * of it in scope only reads ({@link #readOnlyUse}). An assignment of it is no such read, so a
	 * reassigned local is refused. A field, or a {@code for} loop's local, is not tracked.
	 */
	@CheckReturnValue
	private boolean localOnlyRead(@Nonnull DetailAST declarator, @Nonnull Kind kind) {
		if (declarator.getParent().getType() != TokenTypes.SLIST)
			return false;

		final var name = declarator.findFirstToken(TokenTypes.IDENT).getText();
		final var scope = scopeOf(declarator);
		for (var read : namesAfter(declarator, scope)) {
			if (readsLocal(read, scope, name) && !readOnlyUse(read, kind))
				return false;
		}
		return true;
	}

	/**
	 * Whether {@code ident}, a bare name, reads a value that is never null: an enum constant read
	 * outside the body of its enum, a constant variable, or a local or pattern variable never
	 * assigned again, initialized to one proven so. While an enum initializes, a constant its
	 * constructor or a static initializer reads ahead of that constant's creation is still null. A
	 * record pattern's component may bind a null component, so only a type pattern's variable is
	 * proven.
	 */
	@CheckReturnValue
	private boolean nameNeverNull(@Nonnull DetailAST ident, int depth) {
		final var declarator = types.declaratorOf(ident);
		if (declarator == null)
			return false;

		return switch (declarator.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> !ProvenTypes.encloses(declarator.getParent(), ident);
			case TokenTypes.PATTERN_VARIABLE_DEF -> declarator.getParent().getType() != TokenTypes.RECORD_PATTERN_COMPONENTS
					&& !types.reassigned(
							declarator,
							pattern -> assignsAny(
									types.namesUnder(blockAround(pattern), ident.getText()), ident.getText()
							)
					);
			case TokenTypes.VARIABLE_DEF -> {
				if (declarator.getParent().getType() == TokenTypes.OBJBLOCK)
					yield constantVariable(declarator, depth + 1);

				final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
				yield declarator.getParent().getType() == TokenTypes.SLIST
						&& !types.reassigned(
								declarator, local -> assignsAny(namesAfter(local, scopeOf(local)), ident.getText())
						)
						&& assign != null
						&& provenNonNull(assign.getFirstChild(), depth + 1);
			}
			default -> false;
		};
	}

	/**
	 * The bare names of what the local {@code declarator} declares under {@code scope} after it, its
	 * own initializer left out: the names in its scope that may read or assign it.
	 */
	@CheckReturnValue
	@Nonnull
	private List<DetailAST> namesAfter(@Nonnull DetailAST declarator, @Nonnull DetailAST scope) {
		final var own = declarator.findFirstToken(TokenTypes.IDENT);
		final var names = types.namesUnder(scope, own.getText());
		var from = names.indexOf(own) + 1;
		while (from < names.size() && ProvenTypes.encloses(declarator, names.get(from)))
			++from;
		return names.subList(from, names.size());
	}

	/**
	 * Whether {@code call} is a JDK static method that never answers null
	 * ({@link #NEVER_NULL_METHODS}), its class written as the simple name the imports bring in.
	 */
	@CheckReturnValue
	private boolean neverNullCall(@Nonnull DetailAST call) {
		final var dot = call.getFirstChild();
		if (dot.getType() != TokenTypes.DOT)
			return false;

		final var receiver = firstOperand(dot);
		final var method = dot.getLastChild().getText();
		for (var entry : NEVER_NULL_METHODS.entrySet()) {
			if (entry.getValue().contains(method)
					&& PreferSpecificApiCheck.isClassReceiver(receiver, entry.getKey(), call, siblingTypes))
				return true;
		}
		return false;
	}

	/** Whether {@code argument} is {@code Objects::nonNull}, {@code Objects} the JDK's. */
	@CheckReturnValue
	private boolean nonNullFilter(@Nonnull DetailAST argument) {
		final var reference = AstQuery.unwrapParensAndExpr(argument);
		return reference.getType() == TokenTypes.METHOD_REF
				&& "nonNull".equals(reference.getLastChild().getText())
				&& PreferSpecificApiCheck.isClassReceiver(
						reference.getFirstChild(), "java.util.Objects", reference, siblingTypes
				);
	}

	/**
	 * Whether the static type of {@code argument} is proven to be no array, so a varargs factory
	 * binds it as one element rather than spreading it. Its type arguments need not be proven, and
	 * {@code this}, a class literal and a {@code new} of a class need no type at all.
	 */
	@CheckReturnValue
	private boolean provenNonArray(@Nonnull DetailAST argument) {
		final var expression = AstQuery.unwrapParensAndExpr(argument);
		if (expression.getType() == TokenTypes.LITERAL_THIS
				|| expression.getType() == TokenTypes.DOT
						&& expression.getLastChild().getType() == TokenTypes.LITERAL_CLASS
				|| expression.getType() == TokenTypes.LITERAL_NEW
						&& expression.findFirstToken(TokenTypes.ARRAY_DECLARATOR) == null)
			return true;

		final var key = types.keyOf(expression);
		return key != null && !ReflectionUtil.UNKNOWN_TYPE_KEY.equals(key) && !key.endsWith("[]");
	}

	/** Whether the expression {@code node} is proven never to evaluate to null. */
	@CheckReturnValue
	private boolean provenNonNull(@Nonnull DetailAST node, int depth) {
		final var expression = AstQuery.unwrapParensAndExpr(node);
		if (depth > MAX_PROOF_DEPTH)
			return false;
		if (NON_NULL_TOKENS.contains(expression.getType()) || ProvenTypes.isPrimitive(types.keyOf(expression)))
			return true;

		return switch (expression.getType()) {
			case TokenTypes.DOT -> constantMember(expression, depth);
			case TokenTypes.IDENT -> nameNeverNull(expression, depth);
			case TokenTypes.LITERAL_SWITCH -> switchNeverNull(expression, depth);
			case TokenTypes.METHOD_CALL -> neverNullCall(expression);
			case TokenTypes.QUESTION -> {
				final var operands = operands(expression);
				yield provenNonNull(operands.get(1), depth + 1) && provenNonNull(operands.get(2), depth + 1);
			}
			case TokenTypes.TYPECAST -> provenNonNull(castOperand(expression), depth + 1);
			default -> NON_NULL_OPERATORS.contains(expression.getType());
		};
	}

	@CheckReturnValue
	private boolean provenPrimitiveStream(@Nonnull DetailAST node) {
		final var key = types.keyOf(AstQuery.unwrapParensAndExpr(node));
		return key != null && PRIMITIVE_STREAMS.contains(key);
	}

	/**
	 * Whether {@code node} is proven to be a {@code java.util.stream.Stream}: by its type, as a
	 * {@code Stream.of} or {@code Arrays.stream} (whose primitive overloads take no
	 * {@code collect(Collector)}), the {@code stream()} of a JDK collection
	 * ({@link #writtenAsJdkCollection}), a primitive stream's {@code mapToObj}, or a
	 * {@link #STREAM_STEPS} step over one, whose own type a lambda argument leaves unproven.
	 */
	@CheckReturnValue
	private boolean provenStream(@Nonnull DetailAST node, int depth) {
		final var stream = AstQuery.unwrapParensAndExpr(node);
		final var key = types.keyOf(stream);
		if (key != null && STREAM_FQCN.equals(ProvenTypes.base(key)))
			return true;
		if (depth > MAX_PROOF_DEPTH || stream.getType() != TokenTypes.METHOD_CALL
				|| stream.getFirstChild().getType() != TokenTypes.DOT)
			return false;

		final var receiver = firstOperand(stream.getFirstChild());
		final var method = methodName(stream);
		return switch (method) {
			case "mapToObj" -> provenPrimitiveStream(receiver);
			case "of" -> PreferSpecificApiCheck.isClassReceiver(receiver, STREAM_FQCN, stream, siblingTypes);
			case "stream" -> PreferSpecificApiCheck.isClassReceiver(receiver, "java.util.Arrays", stream, siblingTypes)
					|| receiver.getType() == TokenTypes.IDENT && writtenAsJdkCollection(receiver);
			default -> STREAM_STEPS.contains(method) && provenStream(receiver, depth + 1);
		};
	}

	/**
	 * Whether the rewritten {@code call} is only read: a discarded expression statement, the
	 * initializer of a local that is only read ({@link #localOnlyRead}), or a read-only use of the
	 * call itself ({@link #readOnlyUse}). Anything else, a {@code return} first among them, hands the
	 * result to code that may mutate it, query it with a null or compare it by identity.
	 */
	@CheckReturnValue
	private boolean readOnly(@Nonnull DetailAST call) {
		final var kind = kindOf(call);
		final var parent = call.getParent();
		if (parent.getType() == TokenTypes.EXPR) {
			final var holder = parent.getParent();
			if (STATEMENT_HOLDERS.contains(holder.getType()))
				return true;
			if (holder.getType() == TokenTypes.ASSIGN)
				return localOnlyRead(holder.getParent(), kind);
		}
		return readOnlyUse(call, kind);
	}

	/**
	 * Whether {@code argument}, of a call or constructor whose {@code ELIST} is {@code elist}, is only
	 * read there: the argument of a JDK copy constructor ({@link #COPYING_CLASSES}) with no class
	 * body, the iterable of {@code String.join}, or an argument of a JUnit assertion that compares by
	 * {@code equals} ({@link #JUNIT_EQUALITY_ASSERTIONS}).
	 */
	@CheckReturnValue
	private boolean readOnlyArgument(@Nonnull DetailAST elist) {
		final var owner = elist.getParent();
		if (owner.getType() == TokenTypes.LITERAL_NEW) {
			final var type = owner.getFirstChild();
			return owner.findFirstToken(TokenTypes.OBJBLOCK) == null
					&& COPYING_CLASSES.contains(type.getText())
					&& types.importsSingleType(owner, type.getText())
					&& types.namesImportedJdkType(type, owner, "java.util." + type.getText());
		}

		final var method = methodName(owner);
		if (JUNIT_EQUALITY_ASSERTIONS.contains(method)) {
			return PreferSpecificApiCheck.junitHolderFqcn(owner) != null
					&& PreferSpecificApiCheck.bindsToImports(owner, method, types);
		}

		final var dot = owner.getFirstChild();
		return "join".equals(method)
				&& dot.getType() == TokenTypes.DOT
				&& PreferSpecificApiCheck.isClassReceiver(
						firstOperand(dot), ProvenTypes.STRING_FQCN, owner, siblingTypes
				);
	}

	/**
	 * Whether {@code call}, received by a result of {@code kind}, only reads it, and in a way the
	 * JDK factories' collections answer alike ({@link #READ_ONLY_CALLS}): a query whose argument
	 * could be null is not one, since those collections throw on it, and nor is a list's
	 * {@code get} where a catch tells the two index errors apart, since which of them an index out of
	 * range throws changes with the rewrite.
	 */
	@CheckReturnValue
	private boolean readOnlyCall(@Nonnull DetailAST call, @Nonnull Kind kind) {
		final var method = methodName(call);
		final var allowed = READ_ONLY_CALLS.get(kind).get(method);
		final var arguments = AstQuery.argumentsIn(call);
		return allowed != null
				&& allowed.arity() == arguments.size()
				&& (!allowed.provesArgument() || provenNonNull(arguments.getFirst(), 0))
				&& (kind == Kind.MAP || !"get".equals(method)
						|| !PreferSpecificApiCheck.catchesArrayIndexErrorApart(call));
	}

	/**
	 * Whether {@code expression}, the rewritten call or a read of the local holding it, is only read
	 * where it is written: the receiver of a read-only call ({@link #readOnlyCall}), an operand of a
	 * string concatenation, what {@code +=} appends to a string, the iterable of a for-each, or a
	 * read-only argument ({@link #readOnlyArgument}).
	 */
	@CheckReturnValue
	private boolean readOnlyUse(@Nonnull DetailAST expression, @Nonnull Kind kind) {
		final var parent = expression.getParent();
		return switch (parent.getType()) {
			case TokenTypes.DOT -> parent.getParent().getType() == TokenTypes.METHOD_CALL
					&& readOnlyCall(parent.getParent(), kind);
			case TokenTypes.EXPR -> {
				final var holder = parent.getParent();
				yield holder.getType() == TokenTypes.FOR_EACH_CLAUSE
						|| holder.getType() == TokenTypes.ELIST && readOnlyArgument(holder);
			}
			case TokenTypes.PLUS -> true;
			case TokenTypes.PLUS_ASSIGN -> firstOperand(parent) != expression;
			default -> false;
		};
	}

	/**
	 * The type of the elements of {@code node}, a stream {@link #streamNeverNull} accepted, or null
	 * where it is not proven: the type argument of the stream, or of the one its
	 * {@link #SUBSET_STREAM_STEPS} steps are over, or the one type of a {@code Stream.of}'s arguments.
	 */
	@CheckReturnValue
	@Nullable
	private String streamElementKey(@Nonnull DetailAST node) {
		final var stream = AstQuery.unwrapParensAndExpr(node);
		final var key = types.keyOf(stream);
		if (key != null && STREAM_FQCN.equals(ProvenTypes.base(key))) {
			final var elements = ProvenTypes.arguments(key);
			if (elements != null && ProvenTypes.isExact(elements.getFirst()))
				return elements.getFirst();
		}
		if (stream.getType() != TokenTypes.METHOD_CALL || stream.getFirstChild().getType() != TokenTypes.DOT)
			return null;

		final var receiver = firstOperand(stream.getFirstChild());
		final var method = methodName(stream);
		if (SUBSET_STREAM_STEPS.contains(method))
			return provenStream(receiver, 0) ? streamElementKey(receiver) : null;
		if (!"of".equals(method)
				|| !PreferSpecificApiCheck.isClassReceiver(receiver, STREAM_FQCN, stream, siblingTypes))
			return null;

		final var keys = new HashSet<String>();
		for (var argument : AstQuery.argumentsIn(stream))
			keys.add(types.keyOf(AstQuery.unwrapParensAndExpr(argument)));
		final var only = keys.size() == 1 ? keys.iterator().next() : null;
		return ProvenTypes.isPrimitive(only) ? null : only;
	}

	/**
	 * Whether the stream {@code node} is proven to hold no null: {@code Stream.of} of proven
	 * elements, a primitive stream's {@code boxed()}, a {@code filter(Objects::nonNull)} of a proven
	 * stream ({@link #provenStream}), since another library's type may filter alike and have no
	 * {@code toList()}, or a {@link #SUBSET_STREAM_STEPS} step over such a stream.
	 */
	@CheckReturnValue
	private boolean streamNeverNull(@Nonnull DetailAST node, int depth) {
		final var stream = AstQuery.unwrapParensAndExpr(node);
		if (depth > MAX_PROOF_DEPTH || stream.getType() != TokenTypes.METHOD_CALL
				|| stream.getFirstChild().getType() != TokenTypes.DOT)
			return false;

		final var receiver = firstOperand(stream.getFirstChild());
		final var arguments = AstQuery.argumentsIn(stream);
		final var step = methodName(stream);
		if ("filter".equals(step) && arguments.size() == 1 && nonNullFilter(arguments.getFirst())
				&& provenStream(receiver, 0))
			return true;
		if (SUBSET_STREAM_STEPS.contains(step))
			return streamNeverNull(receiver, depth + 1);
		if ("boxed".equals(step))
			return provenPrimitiveStream(receiver);
		if (!"of".equals(step) || arguments.isEmpty()
				|| !PreferSpecificApiCheck.isClassReceiver(receiver, STREAM_FQCN, stream, siblingTypes))
			return false;

		for (var argument : arguments) {
			if (!provenNonNull(argument, 0))
				return false;
		}
		return arguments.size() > 1 || provenNonArray(arguments.getFirst());
	}

	/**
	 * Whether every arm of the {@code switch} expression {@code node} is a {@code ->} whose value is
	 * proven non-null, or a {@code throw}. An arm with a block, or a {@code :} case group, is not read.
	 */
	@CheckReturnValue
	private boolean switchNeverNull(@Nonnull DetailAST node, int depth) {
		for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.CASE_GROUP)
				return false;
			if (child.getType() != TokenTypes.SWITCH_RULE)
				continue;

			final var arm = child.findFirstToken(TokenTypes.LAMBDA).getNextSibling();
			if (arm.getType() != TokenTypes.LITERAL_THROW
					&& (arm.getType() != TokenTypes.EXPR || !provenNonNull(arm, depth + 1)))
				return false;
		}
		return true;
	}

	/**
	 * Whether the {@code Collections.unmodifiableX} call {@code call} wraps an inline call of a
	 * static factory ({@link #IMMUTABLE_FACTORIES}) of the JDK interface it returns
	 * ({@link #WRAPPED_INTERFACES}): every one of them returns an immutable collection that
	 * {@code copyOf} hands back as is, so no view turns into a snapshot, and its elements were already
	 * refused a null.
	 */
	@CheckReturnValue
	private boolean wrapsImmutableFactory(@Nonnull DetailAST call) {
		final var source = firstOperand(call.findFirstToken(TokenTypes.ELIST));
		return source.getType() == TokenTypes.METHOD_CALL
				&& IMMUTABLE_FACTORIES.contains(methodName(source))
				&& source.getFirstChild().getType() == TokenTypes.DOT
				&& PreferSpecificApiCheck.isClassReceiver(
						firstOperand(source.getFirstChild()),
						"java.util." + WRAPPED_INTERFACES.get(methodName(call)),
						source,
						siblingTypes
				);
	}

	/**
	 * Whether the variable {@code ident} reads is declared with the simple name of a JDK collection
	 * ({@link #COLLECTION_TYPES}). This also reads one inside a class whose supertype cannot be
	 * read, where {@link ProvenTypes#keyOf} proves no type: such a supertype is taken not to declare
	 * a member type of a JDK name ({@link ProvenTypes#namesImportedJdkType}).
	 */
	@CheckReturnValue
	private boolean writtenAsJdkCollection(@Nonnull DetailAST ident) {
		final var declarator = types.declaratorOf(ident);
		final var type = declarator == null ? null : declarator.findFirstToken(TokenTypes.TYPE);
		if (type == null)
			return false;

		final var name = type.getFirstChild();
		return COLLECTION_TYPES.contains(name.getText())
				&& PreferSpecificApiCheck.isClassReceiver(name, "java.util." + name.getText(), ident, siblingTypes);
	}
}