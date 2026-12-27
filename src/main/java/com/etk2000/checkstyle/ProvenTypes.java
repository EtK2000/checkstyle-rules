package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ReflectionUtil.AMBIGUOUS_TYPE_KEY;
import static com.etk2000.checkstyle.ReflectionUtil.UNKNOWN_TYPE_KEY;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The exact static type of an expression, as far as one file's syntax tree and the classpath prove
 * it and no further: what a rewrite that depends on that type, as {@code var} does, may rest on. A
 * type is answered as a key:
 * <ul>
 *     <li>a class on the classpath is its binary name ({@code java.util.Map$Entry}), a type this
 *     file declares is {@code #} and the position of its body, and a type variable this file declares
 *     is {@code '} and the position of its name;</li>
 *     <li>type arguments follow between angle brackets, separated by commas, and every array
 *     dimension adds a {@code []};</li>
 *     <li>{@link ReflectionUtil#UNKNOWN_TYPE_KEY} stands for any part that is not proven, as a
 *     diamond's arguments or a method's own type variable are.</li>
 * </ul>
 * A key is exact when no part of it is unknown. A name nothing resolves has no key at all.
 *
 * <p>A call proves its type only through a receiver whose own type is proven, a written type, a
 * class name, {@code this}, {@code super} or a {@code new}, and only when every method it may bind to
 * returns that one type. One with a poly expression for an argument is refused. One instance serves
 * one file: the positions it hands out name that file's declarations.
 */
public final class ProvenTypes {
	/**
	 * The methods of one name and arity a call in a hierarchy may bind to, whether any method of the
	 * name was seen at all, and whether part of the hierarchy could not be read, which makes the rest
	 * no proof.
	 */
	private record Candidates(@Nonnull List<ExactMethod> methods, boolean named, boolean unknown) {
		/**
		 * What each candidate declares for the argument at {@code index}: a varargs method's trailing
		 * parameter read as its component, since an argument there is one element, and
		 * {@link ReflectionUtil#UNKNOWN_TYPE_KEY} for a candidate that takes no such argument at all,
		 * so one that cannot answer never passes for agreement with one that can.
		 */
		@CheckReturnValue
		@Nonnull
		private List<String> parameterKeys(int index) {
			return methods.stream().map(method -> {
				final var parameters = method.parameters();
				if (index < parameters.size() && !(method.varargs() && index == parameters.size() - 1))
					return parameters.get(index);
				if (!method.varargs() || parameters.isEmpty())
					return UNKNOWN_TYPE_KEY;

				final var trailing = parameters.getLast();
				return trailing.endsWith("[]") ? trailing.substring(0, trailing.length() - 2) : UNKNOWN_TYPE_KEY;
			}).toList();
		}

		@CheckReturnValue
		@Nonnull
		private List<String> returnKeys() {
			return methods.stream().map(ExactMethod::returnType).toList();
		}
	}

	/**
	 * A field {@link #fieldReadFrom} found: its type's key, and the classpath class it was read
	 * through, or null for one this file declares.
	 */
	private record FieldRead(@Nullable String key, @Nullable String classpathOwner) {}

	/** One method {@link #candidates} found, and how many supertype levels down. */
	private record Found(@Nonnull ExactMethod method, int depth) {}

	/**
	 * A node {@link #readDown} entered, with what {@link #keyOf} restores once its read answers: the
	 * cuts and deepest level before it, and the depth it was entered at.
	 */
	private record Frame(@Nonnull DetailAST node, int cutsBefore, int deepestBefore, int level) {}

	/**
	 * A body a walk of a hierarchy ({@link #candidates}, {@link #fieldKeyFrom}) still has to read,
	 * with what its type parameters are bound to and how its instance members read there.
	 */
	private record Level(
			@Nonnull DetailAST body,
			@Nonnull Map<String, String> bindings,
			int depth,
			@Nonnull Reading reading
	) {}

	/**
	 * A {@link #keyOf} answer, and how many levels below its node the read that gave it went: read
	 * again at a depth where that many more would pass {@link #MAX_DEPTH}, it answers nothing, as
	 * reading it afresh there would.
	 */
	private record Proof(@Nullable String key, int height) {}

	private record Qualifier(@Nonnull String key, boolean isType) {}

	private record RootBeside(@Nonnull DetailAST root, @Nonnull Set<String> siblingTypes, @Nonnull ProvenTypes types) {}

	/**
	 * What a read of a name or declarator gives: its key, or, where that is whatever the expression
	 * {@code forward} reads as (a {@code var} local's initializer), that expression instead, so
	 * {@link #readDown} follows a {@code var} chain without recursing.
	 */
	private record Step(@Nullable String key, @Nullable DetailAST forward) {
		@CheckReturnValue
		@Nonnull
		private static Step of(@Nullable String key) {
			return new Step(key, null);
		}
	}

	/**
	 * A direct supertype as its declaration writes it ({@link #supertypes}): its key, null where it
	 * has none or only an unknown one, the class it names with its type arguments erased, unknown
	 * where nothing resolves, and how the instance members of that class read through it. A name
	 * with arguments on a qualifier ({@code Outer<String>.Inner}), or an inner class of a generic
	 * class written raw ({@link #writesRaw}), has no key, but which members a class declares and
	 * inherits does not depend on its type arguments (JLS 4.8, 8.2), so the walks for member types,
	 * fields and methods still read the erased class.
	 */
	private record Supertype(@Nullable String key, @Nonnull String base, @Nonnull Reading reading) {
		@CheckReturnValue
		@Nonnull
		private static Supertype of(@Nullable String key) {
			return new Supertype(key, key == null ? UNKNOWN_TYPE_KEY : ProvenTypes.base(key), Reading.WRITTEN);
		}
	}

	/**
	 * How the instance members of a type a walk reads are typed (JLS 4.8): {@code WRITTEN} through
	 * the type arguments it is written with; {@code RAW} for a raw type, each as its erasure; and
	 * {@code EITHER} where the file does not say whether it is raw, so only a type both readings
	 * give, one without type arguments, is proven. A static member is never erased.
	 */
	private enum Reading {
		EITHER,
		RAW,
		WRITTEN
	}

	/**
	 * How many levels deep {@link #keyOf}, and {@link AstResolve#expressionTypeName} with it, read
	 * before the outermost read answers nothing: a chain of that many links ({@code a.b().c()...},
	 * {@code var a1 = a0; var a2 = a1; ...}) proves nothing a shorter one would not, and a deeper call
	 * chain, which recurses per link where a {@code var} chain does not, would overflow the stack.
	 */
	public static final int MAX_DEPTH = 256;
	/**
	 * The longest key worth carrying. A type argument that doubles at every link
	 * ({@code C1<T> extends C0<Map<T, T>>}) grows a key exponentially, so a longer one reads as
	 * {@link ReflectionUtil#UNKNOWN_TYPE_KEY} instead, and a {@link ReflectionUtil} exact lookup that
	 * would build one answers nothing.
	 */
	static final int MAX_KEY_LENGTH = 4096;
	private static final Candidates UNKNOWN_CANDIDATES = new Candidates(List.of(), false, true);
	private static final Set<String> PRIMITIVES = Set.of(
			"boolean", "byte", "char", "double", "float", "int", "long", "short", "void"
	);
	static final String BOOLEAN = "boolean";
	private static final String BOOLEAN_FQCN = "java.lang.Boolean";
	private static final String ITERABLE_FQCN = "java.lang.Iterable";
	private static final String OBJECT_FQCN = "java.lang.Object";
	static final String STRING_FQCN = "java.lang.String";
	/**
	 * The resolver {@link #forRoot} last built on this thread, beside the root it reads. A fixer asks
	 * for one per event, and every event of a buffer it has not changed shares the parse, so the
	 * memos carry from one event to the next instead of being rebuilt from the file each time. Only
	 * the latest root is held, and {@link #clearForRoot} drops it once a file is done, since a pooled
	 * Gradle worker thread would otherwise pin that tree and, through it, this class's loader.
	 */
	private static final ThreadLocal<Entry<DetailAST, ProvenTypes>> LAST_ROOT = new ThreadLocal<>();
	/** The resolver {@link #forRootBeside} last built on this thread, held as {@link #LAST_ROOT} is. */
	private static final ThreadLocal<RootBeside> LAST_ROOT_BESIDE = new ThreadLocal<>();

	/** The single key every one of {@code keys} is, or null when there are none or they differ. */
	@CheckReturnValue
	@Nullable
	private static String agree(@Nullable List<String> keys) {
		if (keys == null || keys.isEmpty())
			return null;

		final var first = keys.getFirst();
		for (var key : keys) {
			if (!first.equals(key))
				return null;
		}
		return first;
	}

	/** The type arguments {@code key} writes on its outermost type, in order, or null when it writes none. */
	@CheckReturnValue
	@Nullable
	static List<String> arguments(@Nonnull String key) {
		final var open = key.indexOf('<');
		if (open < 0)
			return null;

		final var found = new ArrayList<String>();
		var depth = 0;
		var start = open + 1;
		for (var i = start; i < key.length(); ++i) {
			switch (key.charAt(i)) {
				case ',' -> {
					if (depth == 0) {
						found.add(key.substring(start, i));
						start = i + 1;
					}
				}
				case '<' -> ++depth;
				case '>' -> {
					if (depth == 0) {
						found.add(key.substring(start, i));
						return found;
					}
					--depth;
				}
				default -> {
				}
			}
		}
		return found;
	}

	/** The class or type variable {@code key} names, without its type arguments or dimensions. */
	@CheckReturnValue
	@Nonnull
	static String base(@Nonnull String key) {
		var end = 0;
		while (end < key.length() && key.charAt(end) != '<' && key.charAt(end) != '[')
			++end;
		return key.substring(0, end);
	}

	/**
	 * Binary numeric promotion (JLS 5.6.2) of the primitive types {@code left} and {@code right}:
	 * {@code double}, {@code float} or {@code long} when either side is one, in that order, and
	 * {@code int} otherwise. Null when either is no numeric primitive.
	 */
	@CheckReturnValue
	@Nullable
	private static String binaryPromoted(@Nullable String left, @Nullable String right) {
		final var leftPromoted = unaryPromoted(left);
		final var rightPromoted = unaryPromoted(right);
		if (leftPromoted == null || rightPromoted == null)
			return null;
		for (var wider : List.of("double", "float", "long")) {
			if (wider.equals(leftPromoted) || wider.equals(rightPromoted))
				return wider;
		}
		return "int";
	}

	/**
	 * The type arguments a classpath supertype {@code base}, written as {@code bound} (null for one
	 * without a key), is read through under {@code reading}: none for a raw one, which
	 * {@link ReflectionUtil} reads erased, and otherwise those written, or where there is no key
	 * every one unknown, an empty list for a class without type parameters, so an inner class of a
	 * generic class does not read as raw. A key without arguments on a class that is not raw names
	 * one that is neither generic nor an inner class of one ({@link #writesRaw}). Under
	 * {@link Reading#EITHER} the written arguments are not read either: the raw reading erases them,
	 * so every one is unknown.
	 */
	@CheckReturnValue
	@Nullable
	private static List<String> classpathArguments(
			@Nullable String bound, @Nonnull String base, @Nonnull Reading reading
	) {
		if (reading == Reading.RAW)
			return null;
		return bound == null || reading == Reading.EITHER
				? Collections.nCopies(Math.max(ReflectionUtil.declaredTypeParameterCount(base), 0), UNKNOWN_TYPE_KEY)
				: arguments(bound);
	}

	/**
	 * The methods a call of {@code methodName} with {@code arity} arguments, made in
	 * {@code fromPackage}, may bind to through the classpath class {@code fqcn} written with
	 * {@code typeArguments}, unknown when they cannot be read.
	 */
	@CheckReturnValue
	@Nonnull
	private static Candidates classpathCandidates(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			int arity,
			@Nullable List<String> typeArguments,
			boolean statics,
			@Nullable String fromPackage
	) {
		final var methods =
				ReflectionUtil.exactMethods(fqcn, methodName, arity, typeArguments, statics, false, fromPackage);
		return methods == null ? UNKNOWN_CANDIDATES : new Candidates(methods, !methods.isEmpty(), false);
	}

	public static void clearForRoot() {
		LAST_ROOT.remove();
		LAST_ROOT_BESIDE.remove();
	}

	/** {@link #conditionalArms(DetailAST, boolean)} refusing a braced rule body. */
	@CheckReturnValue
	@Nullable
	static List<DetailAST> conditionalArms(@Nonnull DetailAST value) {
		return conditionalArms(value, false);
	}

	/**
	 * Every arm of a conditional or switch-expression {@code value}, nested ones flattened, or null
	 * when one cannot be read: a parenthesized arm, which a rewrite of the arms cannot reach, or a
	 * colon-form switch, which yields through statements. With {@code yields}, a braced rule body's
	 * arms are the values its {@code yield} statements give, unless it holds a switch of its own,
	 * whose {@code yield}s may leave either; without, such a body cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	static List<DetailAST> conditionalArms(@Nonnull DetailAST value, boolean yields) {
		final var arms = new ArrayList<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(value);
		while (!pending.isEmpty()) {
			final var popped = pending.pop();
			final var arm = popped.getType() == TokenTypes.EXPR ? popped.getFirstChild() : popped;
			if (arm == null || arm.getType() == TokenTypes.LPAREN)
				return null;

			if (arm.getType() == TokenTypes.QUESTION) {
				final var condition = arm.getFirstChild();
				final var trueArm = condition == null ? null : condition.getNextSibling();
				final var colon = trueArm == null ? null : trueArm.getNextSibling();
				final var falseArm = colon == null ? null : colon.getNextSibling();
				// a parenthesised condition adds LPAREN/RPAREN siblings, so every position shifts
				// and the node after the true arm is no longer the colon
				if (falseArm == null || colon.getType() != TokenTypes.COLON)
					return null;
				pending.push(trueArm);
				pending.push(falseArm);
				continue;
			}
			if (arm.getType() != TokenTypes.LITERAL_SWITCH) {
				arms.add(arm);
				continue;
			}

			// only the arrow form carries its value as the sibling of the '->'
			var sawRule = false;
			for (var rule = arm.getFirstChild(); rule != null; rule = rule.getNextSibling()) {
				if (rule.getType() != TokenTypes.SWITCH_RULE)
					continue;
				sawRule = true;
				final var arrow = rule.findFirstToken(TokenTypes.LAMBDA);
				final var body = arrow == null ? null : arrow.getNextSibling();
				if (body == null)
					return null;
				if (body.getType() != TokenTypes.SLIST)
					pending.push(body);
				else if (!yields || !pushYields(body, pending))
					return null;
			}
			if (!sawRule)
				return null;
		}
		return arms;
	}

	/**
	 * The body of the type named {@code name} that {@code frame}, a block, a body or the file, itself
	 * declares, or null. With {@code upTo}, a child of {@code frame}, only the declarations up to and
	 * including it count: a local class is in scope from its own declaration on (JLS 6.3).
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST declaredMemberType(
			@Nonnull DetailAST frame, @Nonnull String name, @Nullable DetailAST upTo
	) {
		for (var child = frame.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var type = child.getType();
			final var isTypeDef = type == TokenTypes.ANNOTATION_DEF || type == TokenTypes.CLASS_DEF
					|| type == TokenTypes.ENUM_DEF || type == TokenTypes.INTERFACE_DEF || type == TokenTypes.RECORD_DEF;
			final var ident = isTypeDef ? child.findFirstToken(TokenTypes.IDENT) : null;
			if (ident != null && name.equals(ident.getText()))
				return child.findFirstToken(TokenTypes.OBJBLOCK);
			if (child == upTo)
				return null;
		}
		return null;
	}

	/**
	 * Every name a declaration under {@code first} or a later sibling of it declares: a type, a type
	 * parameter, a field, an enum constant, a record component, a parameter, a local, a resource, a
	 * pattern or a lambda's bare parameter. A node that declares nothing but has an {@code IDENT}
	 * child of its own only adds a name, which costs a skipped scan and never a wrong answer.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> declaredNamesFrom(@Nonnull DetailAST first) {
		final var names = new HashSet<String>();
		final var pending = new ArrayDeque<DetailAST>();
		for (var node = first; node != null; node = node.getNextSibling())
			pending.push(node);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			if (declaresName(node.getType())) {
				final var ident = node.findFirstToken(TokenTypes.IDENT);
				if (ident != null)
					names.add(ident.getText());
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				pending.push(child);
		}
		return names;
	}

	/**
	 * The key of the type the variable {@code declarator} declares, proven through a {@code var}
	 * (its initializer, or the elements of the array or {@code Iterable} a for-each walks) as well as
	 * read off a written type, or null when nothing here proves one.
	 */
	@CheckReturnValue
	@Nullable
	public static String declaredTypeKey(@Nonnull DetailAST declarator) {
		return forFileOf(declarator).declaredKey(declarator);
	}

	/**
	 * Whether the type whose body is {@code body} declares the field or record component
	 * {@code declarator} itself, rather than inheriting it.
	 */
	@CheckReturnValue
	private static boolean declaresField(@Nonnull DetailAST body, @Nonnull DetailAST declarator) {
		return declarator.getType() == TokenTypes.RECORD_COMPONENT_DEF
				? declarator.getParent().getParent() == body.getParent()
				: encloses(body, declarator);
	}

	@CheckReturnValue
	private static boolean declaresName(int type) {
		return switch (type) {
			case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_CONSTANT_DEF, TokenTypes.ENUM_DEF,
			     TokenTypes.INTERFACE_DEF, TokenTypes.LAMBDA, TokenTypes.PARAMETER_DEF, TokenTypes.PATTERN_VARIABLE_DEF,
			     TokenTypes.RECORD_COMPONENT_DEF, TokenTypes.RECORD_DEF, TokenTypes.RESOURCE, TokenTypes.TYPE_PARAMETER,
			     TokenTypes.VARIABLE_DEF -> true;
			default -> false;
		};
	}

	@CheckReturnValue
	static boolean encloses(@Nonnull DetailAST outer, @Nonnull DetailAST node) {
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			if (parent == outer)
				return true;
		}
		return false;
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
	 * The type an instance member of a raw type declaring {@code key} reads as (JLS 4.8): its
	 * erasure, every type argument dropped, or unknown when that is a type variable's, whose bound
	 * is not read here.
	 */
	@CheckReturnValue
	@Nonnull
	private static String erasedMemberKey(@Nonnull String key) {
		final var erased = new StringBuilder();
		var depth = 0;
		for (var i = 0; i < key.length(); ++i) {
			final var c = key.charAt(i);
			if (c == '<')
				++depth;
			else if (c == '>')
				--depth;
			else if (depth == 0)
				erased.append(c);
		}
		return erased.indexOf("'") >= 0 || erased.indexOf(UNKNOWN_TYPE_KEY) >= 0 ? UNKNOWN_TYPE_KEY : erased.toString();
	}

	/** {@code key} without its outermost type arguments: {@code java.util.List<java.lang.String>[]} is {@code java.util.List[]}. */
	@CheckReturnValue
	@Nonnull
	static String erasure(@Nonnull String key) {
		final var open = key.indexOf('<');
		if (open < 0)
			return key;

		var depth = 0;
		for (var i = open; i < key.length(); ++i) {
			if (key.charAt(i) == '<')
				++depth;
			else if (key.charAt(i) == '>') {
				--depth;
				if (depth == 0)
					return key.substring(0, open) + key.substring(i + 1);
			}
		}
		return key.substring(0, open);
	}

	/**
	 * The names every pattern in the file {@code root} heads declares ({@link #patternNames}), read
	 * once per file through the resolver {@link #forRoot} holds.
	 */
	@CheckReturnValue
	@Nonnull
	public static Set<String> filePatternNames(@Nonnull DetailAST root) {
		return forRoot(root).memberPatterns.computeIfAbsent(root, ProvenTypes::patternNames);
	}

	@CheckReturnValue
	@Nonnull
	static ProvenTypes forFileOf(@Nonnull DetailAST node) {
		return forFileOf(node, Set.of());
	}

	/** {@link #forRootBeside} the root of the file {@code node} is in. */
	@CheckReturnValue
	@Nonnull
	static ProvenTypes forFileOf(@Nonnull DetailAST node, @Nonnull Set<String> siblingTypes) {
		var root = node;
		while (root.getParent() != null)
			root = root.getParent();
		return forRootBeside(root, siblingTypes);
	}

	/**
	 * A resolver over {@code root}'s own import and package declarations, for a caller that has a
	 * parsed file but no check instance. It resolves names through
	 * {@link ReflectionUtil#resolveClassName} alone, without the sibling-file rule of
	 * {@link AbstractResolvingCheck}'s {@code resolveBeside}, so a check with a per-file lifecycle
	 * should use that class instead; this exists for a {@code static} classifier, which is handed a
	 * root and nothing else.
	 * The one last built on this thread is handed back for the same root ({@link #LAST_ROOT}).
	 */
	@CheckReturnValue
	@Nonnull
	static ProvenTypes forRoot(@Nonnull DetailAST root) {
		final var last = LAST_ROOT.get();
		if (last != null && last.getKey() == root)
			return last.getValue();

		final var types = freshForRoot(root);
		LAST_ROOT.set(Map.entry(root, types));
		return types;
	}

	/**
	 * {@link #forRoot}, for a file beside which source files declare {@code siblingTypes}, resolving
	 * names through {@link AbstractResolvingCheck#resolveBeside}. The one last built on this thread is
	 * handed back for the same root and types ({@link #LAST_ROOT_BESIDE}).
	 */
	@CheckReturnValue
	@Nonnull
	static ProvenTypes forRootBeside(@Nonnull DetailAST root, @Nonnull Set<String> siblingTypes) {
		if (siblingTypes.isEmpty())
			return forRoot(root);

		final var last = LAST_ROOT_BESIDE.get();
		if (last != null && last.root() == root && last.siblingTypes().equals(siblingTypes))
			return last.types();

		final var imports = new HashSet<String>();
		final var scope = readScope(root, imports);
		final var types = new ProvenTypes(
				name -> AbstractResolvingCheck.resolveBeside(name, scope, imports, siblingTypes::contains), scope
		);
		LAST_ROOT_BESIDE.set(new RootBeside(root, siblingTypes, types));
		return types;
	}

	/** A resolver {@link #forRoot} would build for {@code root}, with none of its memos shared. */
	@CheckReturnValue
	@Nonnull
	static ProvenTypes freshForRoot(@Nonnull DetailAST root) {
		final var imports = new HashSet<String>();
		final var scope = readScope(root, imports);
		return new ProvenTypes(name -> ReflectionUtil.resolveClassName(name, scope, imports), scope);
	}

	/**
	 * The memo of the pattern declaring {@code name} that each statement of a block in the file
	 * {@code root}, with the statements before it, introduces into the statements after it, empty
	 * where none does, held per file through the resolver {@link #forRoot} holds.
	 */
	@CheckReturnValue
	@Nonnull
	public static Map<DetailAST, Optional<DetailAST>> introducedPatterns(
			@Nonnull DetailAST root, @Nonnull String name
	) {
		return forRoot(root).introducedPatternsByName.computeIfAbsent(name, ignored -> new HashMap<>());
	}

	@CheckReturnValue
	private static boolean isBooleanOrBoxed(@Nullable String key) {
		return BOOLEAN.equals(key) || BOOLEAN_FQCN.equals(key);
	}

	@CheckReturnValue
	static boolean isExact(@Nullable String key) {
		return key != null && !key.contains(UNKNOWN_TYPE_KEY);
	}

	/**
	 * Whether the type whose body is {@code body} is an inner class (JLS 8.1.3) of a generic class: a
	 * member class that is not static, enclosed by a generic class directly or through further inner
	 * classes. A member of an interface is static, as is every enum, record and interface, and a
	 * local or anonymous class is no member at all.
	 */
	@CheckReturnValue
	private static boolean isInnerClassOfGeneric(@Nonnull DetailAST body) {
		var owner = body.getParent();
		while (owner.getType() == TokenTypes.CLASS_DEF) {
			final var modifiers = owner.findFirstToken(TokenTypes.MODIFIERS);
			final var enclosingBody = owner.getParent();
			if (modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null
					|| enclosingBody == null || enclosingBody.getType() != TokenTypes.OBJBLOCK)
				return false;

			final var enclosing = enclosingBody.getParent();
			if (enclosing.getType() == TokenTypes.ANNOTATION_DEF || enclosing.getType() == TokenTypes.INTERFACE_DEF)
				return false;
			if (enclosing.findFirstToken(TokenTypes.TYPE_PARAMETERS) != null)
				return true;
			owner = enclosing;
		}
		return false;
	}

	/**
	 * Whether {@code cast} names more than one bound ({@code (Runnable & Serializable) () -> {}}): its
	 * type is the intersection, which no one key carries, so the first bound proves nothing.
	 */
	@CheckReturnValue
	static boolean isIntersectionCast(@Nonnull DetailAST cast) {
		return cast.findFirstToken(TokenTypes.TYPE_EXTENSION_AND) != null;
	}

	/** Whether a nearer method among {@code found} overrides {@code candidate}: the same exact parameter types. */
	@CheckReturnValue
	private static boolean isOverridden(@Nonnull Found candidate, @Nonnull List<Found> found) {
		final var parameters = candidate.method().parameters();
		if (!parameters.stream().allMatch(ProvenTypes::isExact))
			return false;

		for (var nearer : found) {
			if (nearer.depth() < candidate.depth() && nearer.method().parameters().equals(parameters))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	static boolean isPrimitive(@Nullable String key) {
		return key != null && PRIMITIVES.contains(key);
	}

	/**
	 * Whether {@code node} is a body a {@code return} belongs to. A constructor, a compact
	 * constructor and an initialiser block return from nothing, but {@code return 1;} inside one still
	 * <em>parses</em>, so the walk has to stop at them rather than climb to the method around them.
	 */
	@CheckReturnValue
	private static boolean isReturnScope(@Nonnull DetailAST node) {
		return switch (node.getType()) {
			case TokenTypes.COMPACT_CTOR_DEF, TokenTypes.CTOR_DEF, TokenTypes.INSTANCE_INIT,
			     TokenTypes.LAMBDA, TokenTypes.METHOD_DEF, TokenTypes.STATIC_INIT -> true;
			default -> false;
		};
	}

	/**
	 * Whether the field {@code declarator} is static, which a raw type never erases: one written so,
	 * or a field of an interface, which is implicitly so (JLS 9.3). A record component is not, and
	 * the static fields of an enum or annotation type are never read through a raw type, since
	 * neither is generic.
	 */
	@CheckReturnValue
	private static boolean isStaticField(@Nonnull DetailAST declarator) {
		if (declarator.getType() != TokenTypes.VARIABLE_DEF)
			return false;

		final var modifiers = declarator.findFirstToken(TokenTypes.MODIFIERS);
		return modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null
				|| declarator.getParent().getParent().getType() == TokenTypes.INTERFACE_DEF;
	}

	/**
	 * Whether {@code qualifier} is a {@code super} receiver, bare or qualified by an enclosing class
	 * ({@code Outer.super}). A member read through one starts at the supertypes, skipping the
	 * declarations the type makes itself, which is what tells it apart from {@code this}.
	 */
	@CheckReturnValue
	private static boolean isSuperQualifier(@Nonnull DetailAST qualifier) {
		return qualifier.getType() == TokenTypes.LITERAL_SUPER
				|| qualifier.getType() == TokenTypes.DOT
				&& qualifier.getLastChild().getType() == TokenTypes.LITERAL_SUPER;
	}

	/**
	 * Whether a pattern of a method, constructor, initializer, field initializer or enum constant's
	 * arguments enclosing {@code at} declares a variable named {@code name}, {@code patternsOf}
	 * giving the names a member's patterns declare ({@link #patternNames}).
	 */
	@CheckReturnValue
	static boolean mayBindPattern(
			@Nonnull DetailAST at,
			@Nonnull String name,
			@Nonnull Function<DetailAST, Set<String>> patternsOf
	) {
		for (var node = at; node.getParent() != null; node = node.getParent()) {
			final var type = node.getType();
			final var isMember = node.getParent().getType() == TokenTypes.OBJBLOCK && type != TokenTypes.ANNOTATION_DEF
					&& type != TokenTypes.CLASS_DEF && type != TokenTypes.ENUM_DEF
					&& type != TokenTypes.INTERFACE_DEF && type != TokenTypes.RECORD_DEF;
			// an enum constant's body methods are members of their own, so only its arguments count here
			final var scope = type == TokenTypes.ENUM_CONSTANT_DEF ? node.findFirstToken(TokenTypes.ELIST) : node;
			if (isMember && scope != null && patternsOf.apply(scope).contains(name))
				return true;
		}
		return false;
	}

	/**
	 * The lambda whose sole parameter, written without parentheses, binds {@code name} at {@code at},
	 * or null when another declaration does or nothing does. Such a parameter is the one binder with
	 * no declarator of its own, which is what tells it apart: any other binding would have answered
	 * {@link AstResolve#variableDeclarator} before this is asked, and a name a lambda parameter binds
	 * cannot be redeclared beneath it.
	 */
	@CheckReturnValue
	@Nullable
	static DetailAST nakedParameterLambda(@Nonnull DetailAST at, @Nonnull String name) {
		for (var scope = at.getParent(); scope != null; scope = scope.getParent()) {
			final var parameter = scope.getType() == TokenTypes.LAMBDA ? scope.getFirstChild() : null;
			if (parameter != null && parameter.getType() == TokenTypes.IDENT && name.equals(parameter.getText()))
				return scope;
		}
		return null;
	}

	/**
	 * How many parameters {@code parameters} writes before {@code declarator}, or -1 when
	 * {@code declarator} is no child of {@code parameters}.
	 */
	@CheckReturnValue
	private static int parameterIndex(@Nonnull DetailAST parameters, @Nonnull DetailAST declarator) {
		var index = 0;
		for (var parameter = parameters.getFirstChild(); parameter != declarator; parameter = parameter.getNextSibling()) {
			if (parameter == null)
				return -1;
			if (parameter.getType() == TokenTypes.PARAMETER_DEF)
				++index;
		}
		return index;
	}

	/** The names every {@code instanceof} or record pattern inside {@code scope} declares. */
	@CheckReturnValue
	@Nonnull
	static Set<String> patternNames(@Nonnull DetailAST scope) {
		final var names = new HashSet<String>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(scope);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			final var ident =
					node.getType() == TokenTypes.PATTERN_VARIABLE_DEF ? node.findFirstToken(TokenTypes.IDENT) : null;
			if (ident != null)
				names.add(ident.getText());
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				pending.push(child);
		}
		return names;
	}

	/**
	 * Pushes onto {@code arms} the value of every {@code yield} of the braced rule body {@code block},
	 * past the lambda and class bodies inside it, whose {@code yield}s are their own. False when a
	 * switch nested in it may take a {@code yield} for itself or pass it on.
	 */
	@CheckReturnValue
	private static boolean pushYields(@Nonnull DetailAST block, @Nonnull Deque<DetailAST> arms) {
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(block);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			switch (node.getType()) {
				case TokenTypes.LAMBDA, TokenTypes.OBJBLOCK -> {
					continue;
				}
				case TokenTypes.LITERAL_SWITCH -> {
					return false;
				}
				case TokenTypes.LITERAL_YIELD -> arms.push(node.getFirstChild());
				default -> {
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						pending.push(child);
				}
			}
		}
		return true;
	}

	/** {@link #readAs(String, Reading)} over every type the instance method {@code method} declares. */
	@CheckReturnValue
	@Nonnull
	private static ExactMethod readAs(@Nonnull ExactMethod method, @Nonnull Reading reading) {
		if (reading == Reading.WRITTEN)
			return method;

		final var parameters = method.parameters().stream().map(parameter -> readAs(parameter, reading)).toList();
		return new ExactMethod(parameters, readAs(method.returnType(), reading), method.varargs());
	}

	/** {@code key}, the type an instance member declares, as it reads under {@code reading}. */
	@CheckReturnValue
	@Nonnull
	private static String readAs(@Nonnull String key, @Nonnull Reading reading) {
		return switch (reading) {
			case EITHER -> key.indexOf('<') < 0 ? key : UNKNOWN_TYPE_KEY;
			case RAW -> erasedMemberKey(key);
			case WRITTEN -> key;
		};
	}

	/**
	 * Adds the name each import of the compilation unit {@code root} brings in to {@code imports}, and
	 * returns its package, null for the default package.
	 */
	@Nullable
	static String readScope(@Nonnull DetailAST root, @Nonnull Set<String> imports) {
		String packageName = null;
		for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
			switch (child.getType()) {
				case TokenTypes.IMPORT -> {
					final var imported = FullIdent.createFullIdentBelow(child).getText();
					if (!imported.isEmpty())
						imports.add(imported);
				}
				case TokenTypes.PACKAGE_DEF -> packageName = AstText.getPackageName(child);
				default -> {
				}
			}
		}
		return packageName;
	}

	/**
	 * Whether the declaration of the type whose body is {@code body}, its header included, names a
	 * type parameter of a declaration around it, by its simple name anywhere. A key for the type
	 * carries no arguments for those parameters, so only a type that names none of them reads the
	 * same whatever an enclosing instance's type is ({@code Outer<String>.Inner}).
	 */
	@CheckReturnValue
	private static boolean readsEnclosingTypeParameter(@Nonnull DetailAST body) {
		final var names = new HashSet<String>();
		for (var scope = body.getParent().getParent(); scope != null; scope = scope.getParent()) {
			final var parameters = scope.findFirstToken(TokenTypes.TYPE_PARAMETERS);
			for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
				final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
						? parameter.findFirstToken(TokenTypes.IDENT)
						: null;
				if (ident != null)
					names.add(ident.getText());
			}
		}

		final var pending = new ArrayDeque<DetailAST>();
		pending.push(body.getParent());
		while (!pending.isEmpty() && !names.isEmpty()) {
			for (var child = pending.pop().getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.IDENT && names.contains(child.getText()))
					return true;
				pending.push(child);
			}
		}
		return false;
	}

	/**
	 * The body whose members {@code this} or {@code super}, written as {@code qualifier} before a
	 * member at {@code at}, reads from: the enclosing type's for a bare keyword, and the named
	 * enclosing class's for one qualified by it. Null when that class is not declared in this file.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST receiverBody(@Nonnull DetailAST qualifier, @Nonnull DetailAST at) {
		if (qualifier.getType() == TokenTypes.LITERAL_SUPER || qualifier.getType() == TokenTypes.LITERAL_THIS)
			return enclosingBody(at);

		final var outer = AstText.typeName(qualifier.getFirstChild());
		final var classDef = outer == null ? null : AstResolve.sameFileClassDef(at, outer);
		return classDef == null ? null : classDef.findFirstToken(TokenTypes.OBJBLOCK);
	}

	/**
	 * Whether something in scope at {@code site} takes the leading simple name of {@code typeName}
	 * ahead of the imports and {@code java.lang} ({@link #shadowsImportedTypeName}), read through the
	 * file {@code site} sits in ({@link #forRoot}). Such a type is the file's own or a member type it
	 * inherits, so {@code typeName} names nothing an import or {@code java.lang} brings in there.
	 */
	@CheckReturnValue
	static boolean shadowedAt(@Nonnull DetailAST site, @Nonnull String typeName) {
		var end = 0;
		while (end < typeName.length() && Character.isJavaIdentifierPart(typeName.charAt(end)))
			++end;

		return forFileOf(site).shadowsImportedTypeName(typeName.substring(0, end), site);
	}

	/**
	 * The scope that reads the static imports of the file {@code root} heads, built once per file
	 * through the resolver {@link #forRoot} holds.
	 */
	@CheckReturnValue
	@Nonnull
	public static VariableScope staticImportScope(@Nonnull DetailAST root) {
		return forRoot(root).staticImportsOf(root);
	}

	/**
	 * {@code key} with every type variable read through {@code bindings}. One {@code bindings} does
	 * not bind is unknown: a member read through a receiver only knows the type variables the
	 * receiver's type binds.
	 */
	@CheckReturnValue
	@Nonnull
	private static String substitute(@Nonnull String key, @Nonnull Map<String, String> bindings) {
		if (key.indexOf('\'') < 0)
			return key;

		final var substituted = new StringBuilder();
		var i = 0;
		while (i < key.length()) {
			if (key.charAt(i) != '\'') {
				substituted.append(key.charAt(i));
				++i;
				continue;
			}

			var end = i + 1;
			while (end < key.length() && "<>,[".indexOf(key.charAt(end)) < 0)
				++end;
			substituted.append(bindings.getOrDefault(key.substring(i, end), UNKNOWN_TYPE_KEY));
			if (substituted.length() > MAX_KEY_LENGTH)
				return UNKNOWN_TYPE_KEY;
			i = end;
		}
		return substituted.toString();
	}

	/**
	 * Whether the method {@code methodDef} takes a call of {@code arity} arguments. A receiver
	 * parameter ({@code Foo this}) takes none.
	 */
	@CheckReturnValue
	private static boolean takesArity(@Nonnull DetailAST methodDef, int arity) {
		final var parameters = methodDef.findFirstToken(TokenTypes.PARAMETERS);
		var count = 0;
		var varargs = false;
		for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
			if (parameter.getType() == TokenTypes.PARAMETER_DEF && parameter.findFirstToken(TokenTypes.IDENT) != null) {
				++count;
				varargs = parameter.findFirstToken(TokenTypes.ELLIPSIS) != null;
			}
		}
		return varargs ? arity >= count - 1 : arity == count;
	}

	/**
	 * Unary numeric promotion (JLS 5.6.1): the narrow integral types become {@code int}. Null for
	 * anything but a numeric primitive, a box included, whose unboxing is not proven here.
	 */
	@CheckReturnValue
	@Nullable
	static String unaryPromoted(@Nullable String key) {
		return switch (key == null ? "" : key) {
			case "byte", "char", "int", "short" -> "int";
			case "double", "float", "long" -> key;
			default -> null;
		};
	}

	/** The primitive type a box {@code key} unboxes to (JLS 5.1.8), or {@code key} itself when it is no box. */
	@CheckReturnValue
	@Nullable
	private static String unboxed(@Nullable String key) {
		return switch (key == null ? "" : key) {
			case BOOLEAN_FQCN -> BOOLEAN;
			case "java.lang.Byte" -> "byte";
			case "java.lang.Character" -> "char";
			case "java.lang.Double" -> "double";
			case "java.lang.Float" -> "float";
			case "java.lang.Integer" -> "int";
			case "java.lang.Long" -> "long";
			case "java.lang.Short" -> "short";
			default -> key;
		};
	}

	/** Whether {@code written}, the first child of a declaration's type, is the reserved type name {@code var}. */
	@CheckReturnValue
	private static boolean writesVar(@Nullable DetailAST written) {
		return written != null && written.getType() == TokenTypes.IDENT && "var".equals(written.getText())
				&& written.getNextSibling() == null;
	}

	/**
	 * Every {@link #keyOf} answer reached without a cut, so a node an expression reads more than
	 * once, as each link of {@code var b1 = b0 & b0} does, is read once rather than once per path to
	 * it. An answer a cut shaped holds only where it was given: a name read inside its own
	 * initializer answers nothing there and its type everywhere else.
	 */
	private final Map<DetailAST, Proof> proofs = new HashMap<>();
	private final Map<DetailAST, Map<String, List<DetailAST>>> methodsByName = new HashMap<>();
	/** {@link #namesUnder} each scope node asked about, every name's in document order. */
	private final Map<DetailAST, Map<String, List<DetailAST>>> namesByScope = new HashMap<>();
	private final Map<DetailAST, Boolean> reassignedDeclarators = new HashMap<>();
	/**
	 * {@link #supertypes} of each body read without a cut. Reading a supertype's name walks every
	 * enclosing body's supertypes in turn, so without it a query from a body nested k deep reads the
	 * outer ones once per path to them, exponentially many times.
	 */
	private final Map<DetailAST, List<Supertype>> supertypesByBody = new HashMap<>();
	private final Map<DetailAST, VariableScope> staticImportScopes = new HashMap<>();
	/** {@link #declaredNamesFrom} of each file's first top-level node. */
	private final Map<DetailAST, Set<String>> declaredNames = new HashMap<>();
	private final Map<DetailAST, Set<String>> memberPatterns = new HashMap<>();
	private final Map<List<DetailAST>, Boolean> inheritsOtherwise = new HashMap<>();
	private final Map<String, Optional<Boolean>> classpathFields = new HashMap<>();
	private final Map<String, DetailAST> declarations = new HashMap<>();
	private final Map<String, String> memberClasses = new HashMap<>();
	/** {@link #introducedPatterns} of each name. */
	private final Map<String, Map<DetailAST, Optional<DetailAST>>> introducedPatternsByName = new HashMap<>();
	private final Set<DetailAST> inProgress = new HashSet<>();
	private final Set<DetailAST> readingInheritance = new HashSet<>();
	private final Set<DetailAST> resolvingMembers = new HashSet<>();

	@Nonnull
	private final Function<String, String> resolver;
	@Nullable
	private final String packageName;

	/**
	 * Set when a read went past {@link #MAX_DEPTH}, so the rest of that outermost read answers
	 * nothing at once: every node under the cut is uncached, so reading on would cost a pass per
	 * path to each of them.
	 */
	private boolean tooDeep;
	/** How many reads a guard has cut so far; an answer is cached only if this did not move. */
	private int cuts;
	/** The deepest level the read in progress has gone, which a {@link Proof}'s height is taken from. */
	private int deepest;
	private int depth;

	/**
	 * @param resolver    the qualified name a simple class name resolves to in the file, or null
	 * @param packageName the file's package, which decides the package-private member types a
	 *                    classpath supertype passes down; null for the default package
	 */
	ProvenTypes(@Nonnull Function<String, String> resolver, @Nullable String packageName) {
		this.packageName = packageName;
		this.resolver = resolver;
	}

	/**
	 * The type the call that {@code arguments} belongs to declares for the parameter {@code argument}
	 * is passed to, or null unless every method the call may bind to declares the same one. An
	 * overload set that disagrees there proves nothing, which is the same answer a poly argument gets
	 * from {@link #callKey}; unlike a return type, a parameter type does not depend on the other
	 * arguments, so the overload set is read with the poly ones left in place.
	 *
	 * <p>A constructor's parameters are not read: nothing resolves the constructors of a classpath
	 * class here, so an argument of {@code new Thread(() -> run())} proves no type.
	 */
	@CheckReturnValue
	@Nullable
	private String argumentTargetKey(@Nonnull DetailAST arguments, @Nonnull DetailAST argument) {
		final var call = arguments.getParent();
		if (call == null || call.getType() != TokenTypes.METHOD_CALL)
			return null;

		var index = 0;
		for (var sibling = arguments.getFirstChild(); sibling != argument; sibling = sibling.getNextSibling()) {
			if (sibling == null)
				return null;
			if (sibling.getType() == TokenTypes.COMMA)
				++index;
		}

		final var found = callCandidates(call, false);
		return found.unknown() ? null : agree(found.parameterKeys(index));
	}

	/**
	 * The type of the arithmetic {@code operator}: {@code String} for a {@code +} with a
	 * {@code String} operand (JLS 15.18.1), whatever the other is, and otherwise the binary numeric
	 * promotion of its operands, each box unboxed first ({@link #binaryPromoted}).
	 */
	@CheckReturnValue
	@Nullable
	private String arithmeticKey(@Nonnull DetailAST operator) {
		final var left = keyOf(operator.getFirstChild());
		final var right = keyOf(AstQuery.unwrapParensAndExprFromEnd(operator.getLastChild()));
		if (operator.getType() == TokenTypes.PLUS && (STRING_FQCN.equals(left) || STRING_FQCN.equals(right)))
			return STRING_FQCN;
		return binaryPromoted(unboxed(left), unboxed(right));
	}

	/**
	 * The one type every arm of {@code conditional} proves, or, for a {@code ?:} whose arms are all
	 * {@code boolean} or {@code Boolean} with at least one {@code boolean}, {@code boolean}: that is a
	 * boolean conditional (JLS 15.25), which unboxes its {@code Boolean} arm wherever it stands. A switch expression gets no such rule,
	 * since in an invocation context it is a poly expression typed by its target and stays boxed.
	 */
	@CheckReturnValue
	@Nullable
	private String armsKey(@Nonnull DetailAST conditional) {
		final var arms = conditionalArms(conditional, true);
		if (arms == null)
			return null;

		final var keys = new ArrayList<String>();
		for (var arm : arms) {
			final var key = keyOf(arm);
			if (key == null)
				return null;

			keys.add(key);
		}
		if (conditional.getType() == TokenTypes.QUESTION
				&& keys.contains(BOOLEAN)
				&& keys.stream().allMatch(ProvenTypes::isBooleanOrBoxed))
			return BOOLEAN;
		return agree(keys);
	}

	/**
	 * The classes a bare call of {@code methodName} at {@code call} may bind to through the static
	 * imports: those of the single static imports of the name, or failing any, every static on-demand
	 * import's, since a single one shadows them all (JLS 6.4.1). Null when an enclosing class may
	 * declare a method of the name ({@link #enclosingClassMayDeclare}), which takes the call ahead of
	 * every import (JLS 15.12.1).
	 */
	@CheckReturnValue
	@Nullable
	List<String> bareCallImportOwners(@Nonnull DetailAST call, @Nonnull String methodName) {
		if (enclosingClassMayDeclare(call, methodName))
			return null;

		final var singles = new ArrayList<String>();
		final var onDemand = new ArrayList<String>();
		for (var imported : PreferExactAssertionCheck.staticImportFqns(call)) {
			final var member = PreferExactAssertionCheck.staticImportMember(imported);
			if (member == null)
				onDemand.add(PreferExactAssertionCheck.staticImportClassFqn(imported));
			else if (member.equals(methodName))
				singles.add(PreferExactAssertionCheck.staticImportClassFqn(imported));
		}
		return singles.isEmpty() ? onDemand : singles;
	}

	/**
	 * The methods a bare call may bind to: those of the innermost enclosing class with a method of
	 * that name (JLS 15.12.1), or failing any, the ones the static imports bring in. A single static
	 * import that brings in a static method of the name hides every on-demand one of it, as javac
	 * reads JLS 6.4.1 ({@link ReflectionUtil#seesStaticMethod}).
	 */
	@CheckReturnValue
	@Nonnull
	private Candidates bareCandidates(@Nonnull DetailAST call, @Nonnull String methodName, int arity) {
		final var enclosing = enclosingCandidates(call, methodName, arity);
		if (enclosing != null)
			return enclosing;

		final var singles = new ArrayList<String>();
		final var onDemand = new ArrayList<String>();
		for (var imported : PreferExactAssertionCheck.staticImportFqns(call)) {
			final var owner = PreferExactAssertionCheck.staticImportClassFqn(imported);
			final var member = PreferExactAssertionCheck.staticImportMember(imported);
			if (owner == null)
				continue;
			if (member == null)
				onDemand.add(owner);
			else if (member.equals(methodName)) {
				final var importsMethod = ReflectionUtil.seesStaticMethod(owner, methodName, packageName);
				if (importsMethod == null)
					return UNKNOWN_CANDIDATES;
				if (importsMethod)
					singles.add(owner);
			}
		}

		final var methods = new ArrayList<ExactMethod>();
		for (var owner : singles.isEmpty() ? onDemand : singles) {
			final var found = ReflectionUtil.exactMethods(owner, methodName, arity, null, true, false, packageName);
			if (found == null)
				return UNKNOWN_CANDIDATES;

			methods.addAll(found);
		}
		return new Candidates(methods, !methods.isEmpty(), false);
	}

	/**
	 * The type a bare name gives its read, {@code declarator} binding it at {@code ident}: what the
	 * declaration writes, or, for a field a body around {@code ident} inherits rather than declares,
	 * that field read through the hierarchy down to it ({@link #fieldKeyFrom}), so the type
	 * arguments on the way bind its type variables and a raw supertype erases it (JLS 4.8).
	 */
	@CheckReturnValue
	@Nonnull
	private Step bareFieldStep(@Nonnull DetailAST ident, @Nonnull String name, @Nonnull DetailAST declarator) {
		for (var body = enclosingBody(ident); body != null && !declaresField(body, declarator); body = enclosingBody(body)) {
			if (AstResolve.fieldDeclaratorIn(body, name) == declarator)
				return Step.of(fieldKeyFrom(ownLevel(body), name, false));
		}
		return declaredStep(declarator);
	}

	/**
	 * What the type parameters of the type whose body is {@code body} read as through a type
	 * written with {@code arguments}: each the argument at its index, or unknown when the counts
	 * differ, as for a raw type or a diamond. A type parameter of a declaration enclosing the type
	 * is the same one inside it, so it reads as itself.
	 */
	@CheckReturnValue
	@Nonnull
	private Map<String, String> bindings(@Nonnull DetailAST body, @Nullable List<String> arguments) {
		final var parameters = typeParameterTokens(body);
		final var bindings = new HashMap<String, String>();
		for (var scope = body.getParent().getParent(); scope != null; scope = scope.getParent()) {
			final var enclosing = scope.findFirstToken(TokenTypes.TYPE_PARAMETERS);
			for (var parameter = enclosing == null ? null : enclosing.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
				final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
						? parameter.findFirstToken(TokenTypes.IDENT)
						: null;
				if (ident != null)
					bindings.putIfAbsent(position("'", ident), position("'", ident));
			}
		}
		for (var i = 0; i < parameters.size(); ++i) {
			final var bound =
					arguments != null && arguments.size() == parameters.size() ? arguments.get(i) : UNKNOWN_TYPE_KEY;
			bindings.put(parameters.get(i), bound);
		}
		return bindings;
	}

	/**
	 * {@code boolean} for a {@code &}, {@code |} or {@code ^} whose operands are both proven
	 * {@code boolean} or {@code Boolean}, where those operators are logical rather than bitwise
	 * (JLS 15.22.2), and otherwise the binary numeric promotion of its integral operands, each box
	 * unboxed first (JLS 15.22.1).
	 */
	@CheckReturnValue
	@Nullable
	private String bitwiseOperatorKey(@Nonnull DetailAST operator) {
		final var left = keyOf(operator.getFirstChild());
		final var right = keyOf(AstQuery.unwrapParensAndExprFromEnd(operator.getLastChild()));
		return isBooleanOrBoxed(left) && isBooleanOrBoxed(right)
				? BOOLEAN
				: binaryPromoted(unboxed(left), unboxed(right));
	}

	/** {@link #callCandidates(DetailAST, boolean)}, refusing a call with a poly argument. */
	@CheckReturnValue
	@Nonnull
	private Candidates callCandidates(@Nonnull DetailAST call) {
		return callCandidates(call, true);
	}

	/**
	 * The methods {@code call} may bind to, unknown when the file does not say. With
	 * {@code refusePoly}, an argument whose own type comes from the parameter it is passed to
	 * ({@link #hasPolyArgument}) makes the answer unknown, since which candidate the call selects then
	 * decides what it returns; a caller reading a parameter type instead does not ask that, and
	 * refusing there would leave every lambda-bearing call unreadable.
	 */
	@CheckReturnValue
	@Nonnull
	private Candidates callCandidates(@Nonnull DetailAST call, boolean refusePoly) {
		final var methodName = AstQuery.getMethodName(call);
		final var arguments = call.findFirstToken(TokenTypes.ELIST);
		if (methodName == null || arguments == null || refusePoly && hasPolyArgument(arguments))
			return UNKNOWN_CANDIDATES;

		final var arity = AstQuery.countArguments(arguments);
		final var callee = call.getFirstChild();
		if (callee.getType() == TokenTypes.IDENT)
			return bareCandidates(call, methodName, arity);
		// explicit type arguments pick the method's own type variables, which no key here carries
		if (callee.getType() != TokenTypes.DOT || callee.findFirstToken(TokenTypes.TYPE_ARGUMENTS) != null)
			return UNKNOWN_CANDIDATES;

		final var receiver = callee.getFirstChild();
		if (receiver.getType() == TokenTypes.LITERAL_SUPER) {
			final var body = enclosingBody(call);
			return body == null ? UNKNOWN_CANDIDATES : candidates(ownLevel(body), methodName, arity, false, true);
		}

		final var qualifier = qualifier(receiver, call);
		return qualifier == null
				? UNKNOWN_CANDIDATES
				: memberCandidates(qualifier.key(), methodName, arity, qualifier.isType());
	}

	@CheckReturnValue
	@Nullable
	private String callKey(@Nonnull DetailAST call) {
		final var found = callCandidates(call);
		return found.unknown() ? null : agree(found.returnKeys());
	}

	/**
	 * What a call of {@code methodName} with {@code arity} arguments may return when it binds in the
	 * type whose body {@code start} reads: the methods it declares, a record component's implicit
	 * accessor, an enum's implicit {@code values()} and {@code valueOf(String)}, and what it
	 * inherits, through same-file supertypes and classpath ones alike, {@code Object} included,
	 * each instance one read as its level's {@link Reading}. Only static ones when {@code statics},
	 * and only inherited ones when {@code skipOwn}, as for {@code super.m()}. A method a nearer one
	 * overrides, the same exact parameter types, is no candidate, so a covariant override is read at
	 * its own return type. A call without arguments binds a fixed-arity method whenever there is one
	 * (JLS 15.12.2.2), so a varargs one is then no candidate either. A supertype nothing resolves
	 * makes the answer unknown, since it may declare one, and one without a key ({@link Supertype})
	 * is read at its erased class with every type variable unknown.
	 */
	@CheckReturnValue
	@Nonnull
	private Candidates candidates(
			@Nonnull Level start,
			@Nonnull String methodName,
			int arity,
			boolean statics,
			boolean skipOwn
	) {
		return candidates(start, methodName, arity, statics, skipOwn, Set.of());
	}

	/**
	 * {@link #candidates(Level, String, int, boolean, boolean)}, where a classpath method one of
	 * {@code ignoredDeclarers} declares leaves the answer unnamed.
	 */
	@CheckReturnValue
	@Nonnull
	private Candidates candidates(
			@Nonnull Level start,
			@Nonnull String methodName,
			int arity,
			boolean statics,
			boolean skipOwn,
			@Nonnull Set<String> ignoredDeclarers
	) {
		final var found = new ArrayList<Found>();
		var named = false;
		final var visited = new HashSet<DetailAST>();
		final var pending = new ArrayDeque<Level>();
		pending.add(start);
		while (!pending.isEmpty()) {
			final var level = pending.poll();
			if (!visited.add(level.body()))
				continue;

			if (level.depth() > 0 || !skipOwn)
				named |= ownCandidates(level, methodName, arity, statics, found);

			for (var supertype : supertypes(level.body())) {
				final var bound = supertype.key() == null ? null : substitute(supertype.key(), level.bindings());
				final var base = bound == null ? supertype.base() : base(bound);
				if (UNKNOWN_TYPE_KEY.equals(base))
					return new Candidates(List.of(), named, true);

				final var superBody = base.startsWith("#") ? declarations.get(base) : null;
				if (superBody != null) {
					pending.add(superLevel(level, supertype, bound, superBody));
					continue;
				}

				final var reading = readingOf(level, supertype, base);
				final var methods = ReflectionUtil.exactMethods(
						base, methodName, arity, classpathArguments(bound, base, reading), statics, true, packageName
				);
				final var declares = ReflectionUtil.inheritsMethodNamed(base, methodName, ignoredDeclarers, packageName);
				if (methods == null || declares == null)
					return new Candidates(List.of(), named, true);
				named |= declares;
				for (var method : methods) {
					found.add(new Found(
							reading == Reading.EITHER ? readAs(method, reading) : method, level.depth() + 1
					));
				}
			}
		}

		final var kept = found.stream().filter(candidate -> !isOverridden(candidate, found)).toList();
		final var fixedArity = arity == 0 && kept.stream().anyMatch(candidate -> !candidate.method().varargs());
		final var methods = kept.stream()
				.filter(candidate -> !fixedArity || !candidate.method().varargs())
				.map(Found::method)
				.toList();
		return new Candidates(methods, named, false);
	}

	@CheckReturnValue
	@Nullable
	private String castKey(@Nonnull DetailAST cast) {
		final var type = cast.findFirstToken(TokenTypes.TYPE);
		return type == null || isIntersectionCast(cast) ? null : typeKey(type);
	}

	/**
	 * Whether the classpath class {@code fqcn} or a supertype of it has a field named {@code name}
	 * that a subclass in this file's package may inherit ({@link ReflectionUtil#declaresFieldNamed}),
	 * or cannot be read, so may have one, unless {@code unreadPassesNothing}.
	 */
	@CheckReturnValue
	private boolean classpathDeclaresField(@Nonnull String fqcn, @Nonnull String name, boolean unreadPassesNothing) {
		final var declares = classpathFields.computeIfAbsent(
				fqcn + '#' + name,
				key -> Optional.ofNullable(ReflectionUtil.declaresFieldNamed(fqcn, name, packageName))
		);
		return declares.orElse(!unreadPassesNothing);
	}

	/**
	 * Whether a field this file cannot see may bind {@code name} at {@code at} ahead of
	 * {@code declarator}, the declaration the file shows binding it (null when it shows none). A body
	 * the walk out from {@code at} leaves before it reaches the declarator's inherits the non-private
	 * fields of its classpath supertypes, each read at its erased class ({@link Supertype}), and such
	 * a field shadows any outer variable of the name (JLS 6.4.1); a supertype nothing reads may
	 * declare one too. Same-file supertypes need no look:
	 * the walk that found {@code declarator} already read their fields.
	 */
	@CheckReturnValue
	private boolean classpathFieldMayBind(@Nonnull DetailAST at, @Nonnull String name, @Nullable DetailAST declarator) {
		return classpathFieldMayBind(at, name, declarator, false);
	}

	/**
	 * {@link #classpathFieldMayBind(DetailAST, String, DetailAST)}, where with
	 * {@code unreadPassesNothing} a supertype that cannot be read is taken to pass down no field of
	 * the name.
	 */
	@CheckReturnValue
	private boolean classpathFieldMayBind(
			@Nonnull DetailAST at,
			@Nonnull String name,
			@Nullable DetailAST declarator,
			boolean unreadPassesNothing
	) {
		for (var body = enclosingBody(at); body != null; body = enclosingBody(body)) {
			if (declarator != null
					&& (encloses(body, declarator) || AstResolve.fieldDeclaratorIn(body, name) == declarator))
				return false;

			final var visited = new HashSet<DetailAST>();
			final var pending = new ArrayDeque<DetailAST>();
			pending.add(body);
			while (!pending.isEmpty()) {
				final var level = pending.poll();
				if (!visited.add(level))
					continue;

				for (var supertype : supertypes(level)) {
					final var base = supertype.base();
					final var superBody = base.startsWith("#") ? declarations.get(base) : null;
					if (superBody != null)
						pending.add(superBody);
					else if (UNKNOWN_TYPE_KEY.equals(base)
							? !unreadPassesNothing
							: classpathDeclaresField(base, name, unreadPassesNothing))
						return true;
				}
			}
		}
		return false;
	}

	/**
	 * The classpath class whose field {@code read} reads, where its type is proven: a bare
	 * name no declaration of this file binds ({@link #classpathFieldRead}), or a member read through
	 * {@code this}, {@code super} or either qualified by an enclosing class
	 * ({@link #fieldReadFrom}). Null for anything else.
	 */
	@CheckReturnValue
	@Nullable
	String classpathFieldOwner(@Nonnull DetailAST read) {
		final FieldRead found;
		if (read.getType() == TokenTypes.IDENT) {
			final var name = read.getText();
			found = AstResolve.patternVariableInScope(read, name) != null || mayBindPattern(read, name)
					|| AstResolve.variableDeclarator(read, name) != null || nakedParameterLambda(read, name) != null
					|| AstResolve.staticImportedEnumConstant(read, name) != null
					? null
					: classpathFieldRead(read, name);
		}
		else {
			final var qualifier = read.getFirstChild();
			final var member = read.getLastChild();
			final var keyword = qualifier.getType() == TokenTypes.DOT ? qualifier.getLastChild() : qualifier;
			final var receiver = keyword.getType() == TokenTypes.LITERAL_SUPER
					|| keyword.getType() == TokenTypes.LITERAL_THIS
					? receiverBody(qualifier, read)
					: null;
			found = receiver == null || member.getType() != TokenTypes.IDENT
					? null
					: fieldReadFrom(
							ownLevel(receiver), member.getText(), keyword.getType() == TokenTypes.LITERAL_SUPER
					);
		}
		return found == null || !isExact(found.key()) ? null : found.classpathOwner();
	}

	/**
	 * The field the bare name {@code ident} reads where no variable of this file binds it: one a body
	 * around it inherits from a classpath supertype, the innermost such body first (JLS 6.4.1), or
	 * failing that a static field the file's static imports bring in
	 * ({@link VariableScope#staticImportedFieldOwner}). Null when neither does.
	 */
	@CheckReturnValue
	@Nullable
	private FieldRead classpathFieldRead(@Nonnull DetailAST ident, @Nonnull String name) {
		if (classpathFieldMayBind(ident, name, null)) {
			for (var body = enclosingBody(ident); body != null; body = enclosingBody(body)) {
				final var read = fieldReadFrom(ownLevel(body), name, false);
				if (read != null)
					return read;
			}
			return null;
		}

		final var owner = staticImportsOf(ident).staticImportedFieldOwner(name);
		return owner == null
				? null
				: new FieldRead(ReflectionUtil.exactInheritedFieldType(owner, name, null, packageName), owner);
	}

	/**
	 * The declaration of this file the bare name {@code ident} reads, as {@link #identStep} finds it:
	 * a pattern in scope, a declarator, or an enum constant a static import brings in. Null where
	 * {@link #identStep} proves no declaration: a pattern of the enclosing member may bind the name
	 * where its scope is not modelled, a classpath field may bind it ahead of the declaration found,
	 * a lambda's bare parameter declares it, or nothing of this file declares it.
	 */
	@CheckReturnValue
	@Nullable
	DetailAST declaratorOf(@Nonnull DetailAST ident) {
		final var name = ident.getText();
		final var pattern = AstResolve.patternVariableInScope(ident, name);
		if (pattern != null)
			return pattern;
		if (mayBindPattern(ident, name))
			return null;

		final var declarator = AstResolve.variableDeclarator(ident, name);
		if (declarator != null)
			return classpathFieldMayBind(ident, name, declarator) ? null : declarator;
		if (nakedParameterLambda(ident, name) != null)
			return null;

		final var imported = AstResolve.staticImportedEnumConstant(ident, name);
		return imported == null || classpathFieldMayBind(ident, name, null) ? null : imported;
	}

	/**
	 * The type a declarator gives its name: the written type, an array one for a varargs parameter,
	 * and where none is written its initializer's, a for-each's element ({@link #iteratedKey}), or the one the
	 * functional interface a lambda implements gives the parameter at that position. A lambda
	 * parameter is the only declarator whose {@code TYPE} node can be empty; {@code var} spells one
	 * that reads the same way. An enum constant writes no type at all, and is of its enum's
	 * (JLS 8.9.1), a body of its own included.
	 */
	@CheckReturnValue
	@Nullable
	private String declaredKey(@Nonnull DetailAST declarator) {
		final var step = declaredStep(declarator);
		return step.forward() == null ? step.key() : keyOf(step.forward());
	}

	/** {@link #declaredKey}, the initializer to read on to where the declarator writes no type. */
	@CheckReturnValue
	@Nonnull
	private Step declaredStep(@Nonnull DetailAST declarator) {
		if (declarator.getType() == TokenTypes.ENUM_CONSTANT_DEF)
			return Step.of(selfKey(declarator.getParent()));

		final var type = declarator.findFirstToken(TokenTypes.TYPE);
		if (type == null)
			return Step.of(null);

		final var written = type.getFirstChild();
		if (written != null && !writesVar(written)) {
			final var key = typeKey(type);
			return Step.of(key == null || declarator.findFirstToken(TokenTypes.ELLIPSIS) == null ? key : key + "[]");
		}

		final var parent = declarator.getParent();
		if (parent != null && parent.getType() == TokenTypes.PARAMETERS) {
			final var lambda = parent.getParent();
			return Step.of(lambda == null || lambda.getType() != TokenTypes.LAMBDA
					? null
					: lambdaParameterKey(lambda, parameterIndex(parent, declarator))
			);
		}
		if (parent != null && parent.getType() == TokenTypes.FOR_EACH_CLAUSE) {
			final var iterable = parent.findFirstToken(TokenTypes.EXPR);
			return Step.of(iterable == null ? null : iteratedKey(iterable));
		}

		final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
		return assign == null || assign.getFirstChild() == null
				? Step.of(null)
				: new Step(null, assign.getFirstChild());
	}

	@CheckReturnValue
	@Nullable
	private String elementKey(@Nonnull DetailAST indexOp) {
		final var array = indexOp.getFirstChild();
		final var arrayKey = array == null ? null : keyOf(array);
		return arrayKey != null && arrayKey.endsWith("[]") ? arrayKey.substring(0, arrayKey.length() - 2) : null;
	}

	/**
	 * The methods of the innermost class enclosing {@code call} that declares or inherits a method
	 * named {@code methodName}, which is where a bare call of that name binds (JLS 15.12.1); unknown
	 * when a class on the way has a hierarchy that cannot be read, and null when none has one.
	 */
	@CheckReturnValue
	@Nullable
	private Candidates enclosingCandidates(@Nonnull DetailAST call, @Nonnull String methodName, int arity) {
		for (var body = enclosingBody(call); body != null; body = enclosingBody(body)) {
			final var found = candidates(ownLevel(body), methodName, arity, false, false);
			if (found.unknown())
				return UNKNOWN_CANDIDATES;
			if (found.named())
				return found;
		}
		return null;
	}

	/**
	 * Whether a bare call of {@code methodName} at {@code call} binds to a method an enclosing class
	 * is seen to declare or inherit, of any arity: unlike {@link #enclosingClassMayDeclare}, a
	 * supertype that cannot be read counts as declaring none, so the walk goes on to the next
	 * enclosing class.
	 */
	@CheckReturnValue
	boolean enclosingClassDeclares(@Nonnull DetailAST call, @Nonnull String methodName) {
		for (var body = enclosingBody(call); body != null; body = enclosingBody(body)) {
			if (candidates(ownLevel(body), methodName, 0, false, false).named())
				return true;
		}
		return false;
	}

	/**
	 * The classpath class among {@code holders} a bare call of {@code methodName} at {@code call}
	 * binds to: the innermost enclosing class that declares or inherits a method of that name, of any
	 * arity ({@link #enclosingClassDeclares}), has it only from that holder. Null when no enclosing
	 * class has one, or when the innermost one has it from anywhere else.
	 */
	@CheckReturnValue
	@Nullable
	String enclosingClassHolder(@Nonnull DetailAST call, @Nonnull String methodName, @Nonnull Set<String> holders) {
		for (var body = enclosingBody(call); body != null; body = enclosingBody(body)) {
			final var level = ownLevel(body);
			if (!candidates(level, methodName, 0, false, false).named())
				continue;

			for (var holder : holders) {
				if (!candidates(level, methodName, 0, false, false, Set.of(holder)).named())
					return holder;
			}
			return null;
		}
		return null;
	}

	/**
	 * Whether a bare call of {@code methodName} at {@code call} may bind to a method of an enclosing
	 * class rather than to a static import: one declares or inherits a method of that name, of any
	 * arity, or has a hierarchy that cannot be read, as a classpath supertype that does not load.
	 */
	@CheckReturnValue
	boolean enclosingClassMayDeclare(@Nonnull DetailAST call, @Nonnull String methodName) {
		return enclosingCandidates(call, methodName, 0) != null;
	}

	/**
	 * What the type parameters of the type whose body is {@code body}, and those of the declarations
	 * around it, read as when it is a supertype read at its erased class ({@link Supertype}): each
	 * unknown, since no arguments written for them are read, not even the ones a qualifier writes
	 * ({@code Outer<String>.Inner}).
	 */
	@CheckReturnValue
	@Nonnull
	private Map<String, String> erasedBindings(@Nonnull DetailAST body) {
		final var erased = new HashMap<String, String>();
		for (var parameter : bindings(body, null).keySet())
			erased.put(parameter, UNKNOWN_TYPE_KEY);
		return erased;
	}

	/**
	 * The method {@code methodDef} declares, its types read through {@code bindings}: a type
	 * variable they leave unbound, the method's own included, is unknown.
	 */
	@CheckReturnValue
	@Nonnull
	private ExactMethod exactMethod(@Nonnull DetailAST methodDef, @Nonnull Map<String, String> bindings) {
		final var parameters = new ArrayList<String>();
		var varargs = false;
		final var declared = methodDef.findFirstToken(TokenTypes.PARAMETERS);
		for (var parameter = declared == null ? null : declared.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
			if (parameter.getType() != TokenTypes.PARAMETER_DEF || parameter.findFirstToken(TokenTypes.IDENT) == null)
				continue;

			final var key = declaredKey(parameter);
			parameters.add(key == null ? UNKNOWN_TYPE_KEY : substitute(key, bindings));
			varargs = parameter.findFirstToken(TokenTypes.ELLIPSIS) != null;
		}

		final var type = methodDef.findFirstToken(TokenTypes.TYPE);
		final var returnType = type == null ? null : typeKey(type);
		return new ExactMethod(
				parameters, returnType == null ? UNKNOWN_TYPE_KEY : readThrough(returnType, bindings), varargs
		);
	}

	@CheckReturnValue
	@Nullable
	private String fieldKey(@Nonnull DetailAST dot) {
		final var qualifier = dot.getFirstChild();
		final var member = dot.getLastChild();
		if (qualifier == null || member == qualifier || member.getType() != TokenTypes.IDENT)
			return null;

		// a super receiver reads past the type's own declarations, which no Qualifier key can express
		if (isSuperQualifier(qualifier))
			return inheritedFieldKey(qualifier, dot, member.getText());

		final var owner = qualifier(qualifier, dot);
		return owner == null ? null : memberFieldKey(owner.key(), member.getText());
	}

	/** The type of the field {@link #fieldReadFrom} finds, or null when it finds none. */
	@CheckReturnValue
	@Nullable
	private String fieldKeyFrom(@Nonnull Level start, @Nonnull String fieldName, boolean superRead) {
		final var read = fieldReadFrom(start, fieldName, superRead);
		return read == null ? null : read.key();
	}

	/**
	 * The field {@code fieldName} that the type whose body {@code start} reads declares or
	 * inherits: the nearest declaration, read through the type arguments the hierarchy binds on the
	 * way down to it, an instance one as its level's {@link Reading}. A field hides rather than
	 * overrides, so the nearest one wins outright, unlike {@link #candidates}, where every method
	 * found has to agree on a return type. One whose type this file cannot read answers nothing,
	 * never a farther field's type; a supertype without a key ({@link Supertype}) is read at its
	 * erased class. A {@code superRead} ({@code super.f}) skips the type's own declarations and
	 * starts at its superclass alone, never its own superinterfaces (JLS 15.11.2), which is the
	 * first of its {@link #supertypes}.
	 *
	 * <p>Unknown when a supertype cannot be read or is a type variable, since either may declare the
	 * field. A cycle needs no guard of its own here: every path in reaches {@link #keyOf}, whose
	 * {@code inProgress} set and {@code MAX_DEPTH} already stop one. Null when no type on the way
	 * has the field.
	 */
	@CheckReturnValue
	@Nullable
	private FieldRead fieldReadFrom(@Nonnull Level start, @Nonnull String fieldName, boolean superRead) {
		final var visited = new HashSet<DetailAST>();
		final var pending = new ArrayDeque<Level>();
		pending.add(start);
		while (!pending.isEmpty()) {
			final var level = pending.poll();
			if (!visited.add(level.body()))
				continue;

			final var declarator =
					level.depth() > 0 || !superRead ? AstResolve.fieldDeclaratorIn(level.body(), fieldName) : null;
			if (declarator != null && declaresField(level.body(), declarator)) {
				final var declared = declaredKey(declarator);
				return new FieldRead(
						declared == null || isStaticField(declarator)
								? declared
								: readAs(readThrough(declared, level.bindings()), level.reading()),
						null
				);
			}

			final var supertypes = supertypes(level.body());
			for (var supertype : level.depth() == 0 && superRead ? List.of(supertypes.getFirst()) : supertypes) {
				final var bound = supertype.key() == null ? null : substitute(supertype.key(), level.bindings());
				final var base = bound == null ? supertype.base() : base(bound);
				final var superBody = base.startsWith("#") ? declarations.get(base) : null;
				if (superBody != null) {
					pending.add(superLevel(level, supertype, bound, superBody));
					continue;
				}
				if (UNKNOWN_TYPE_KEY.equals(base) || base.startsWith("'"))
					return new FieldRead(UNKNOWN_TYPE_KEY, null);

				final var reading = readingOf(level, supertype, base);
				final var field = ReflectionUtil.exactInheritedFieldType(
						base, fieldName, classpathArguments(bound, base, reading), packageName
				);
				if (field != null)
					return new FieldRead(reading == Reading.EITHER ? readAs(field, reading) : field, base);
				// it may declare the field and only be unreadable at this one, so an answer here would guess
				if (classpathDeclaresField(base, fieldName, false))
					return new FieldRead(UNKNOWN_TYPE_KEY, null);
			}
		}
		return null;
	}

	/**
	 * Whether a declaration anywhere in the file holding {@code at} declares {@code name}. Where none
	 * does, no same-file variable, pattern or type can bind the name, so a caller skips the scans of
	 * every enclosing body that would look for one, which per name read cost the size of the class.
	 */
	@CheckReturnValue
	private boolean fileDeclares(@Nonnull DetailAST at, @Nonnull String name) {
		var top = at;
		while (top.getParent() != null)
			top = top.getParent();
		while (top.getPreviousSibling() != null)
			top = top.getPreviousSibling();
		return declaredNames.computeIfAbsent(top, ProvenTypes::declaredNamesFrom).contains(name);
	}

	/**
	 * The functional interface a lambda or method reference is given where it sits: the variable it
	 * initialises or is assigned to, the parameter it is passed to, the type it is cast to, the method
	 * it is returned from, or, when it is another lambda's body, that lambda's return type. A
	 * conditional and a parenthesised position hand down the target they were given themselves, and an
	 * array initialiser hands its elements one dimension less. Null where this file proves none.
	 *
	 * <p>Only {@link #keyOf} calls this, so a lambda that reaches itself through its own target is
	 * stopped by the {@code inProgress} set, as one that reaches itself through a receiver is. The
	 * answer is the position's type only where that type is a functional interface: {@code Object o =
	 * q -> q} does not compile, and reading the lambda as an {@code Object} would let a call holding
	 * one pass for resolved ({@link #hasPolyArgument}).
	 */
	@CheckReturnValue
	@Nullable
	private String functionalTargetKey(@Nonnull DetailAST functional) {
		final var target = targetTypeKey(functional);
		return samOf(target) == null ? null : target;
	}

	/**
	 * Whether a call's arguments hold a poly expression, whose type comes from the parameter it is
	 * passed to: a lambda, a method reference, {@code null}, a diamond, or a call, conditional or
	 * switch whose own type is not proven.
	 */
	@CheckReturnValue
	boolean hasPolyArgument(@Nonnull DetailAST arguments) {
		for (var child = arguments.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var argument = AstQuery.unwrapParensAndExpr(child);
			if (argument == null)
				continue;

			switch (argument.getType()) {
				case TokenTypes.LAMBDA, TokenTypes.LITERAL_SWITCH, TokenTypes.METHOD_CALL,
				     TokenTypes.METHOD_REF, TokenTypes.QUESTION -> {
					if (!isExact(keyOf(argument)))
						return true;
				}
				case TokenTypes.LITERAL_NEW -> {
					final var typeArguments = AstQuery.findNewClassTypeArguments(argument);
					if (typeArguments != null && typeArguments.findFirstToken(TokenTypes.TYPE_ARGUMENT) == null)
						return true;
				}
				case TokenTypes.LITERAL_NULL -> {
					return true;
				}
				default -> {
				}
			}
		}
		return false;
	}

	/**
	 * The type of the classpath field that binds the bare name {@code ident}, or a name its
	 * {@code var} copies lead back to ({@link AstResolve#aliasSource}), ahead of the outer variable
	 * this file shows for it (JLS 6.4.1), unknown when that type cannot be read. Null when no such
	 * field does. A supertype that cannot be read is taken to pass down none.
	 */
	@CheckReturnValue
	@Nullable
	String hidingFieldKey(@Nonnull DetailAST ident) {
		final var seen = new HashSet<DetailAST>();
		for (var source = ident; source != null; ) {
			final var name = source.getText();
			final var pattern = AstResolve.patternVariableInScope(source, name);
			final var declarator = pattern == null ? AstResolve.variableDeclarator(source, name) : pattern;
			if (declarator == null || !seen.add(declarator))
				return null;
			if (classpathFieldMayBind(source, name, declarator, true)) {
				final var read = classpathFieldRead(source, name);
				return read == null || read.key() == null ? UNKNOWN_TYPE_KEY : read.key();
			}
			source = AstResolve.aliasSource(declarator);
		}
		return null;
	}

	/**
	 * The type a bare name reads as: a pattern governing it ({@link #patternKey}), the declarator
	 * binding it ({@link #bareFieldStep}), or, for a lambda's sole parameter written without parentheses
	 * and so without a declarator of its own, what the target type gives it
	 * ({@link #lambdaParameterKey}), or failing all of those, the enum of a constant of this file a
	 * static import brings in ({@link AstResolve#staticImportedEnumConstant}), or the type of the
	 * classpath field a body around it inherits or a static import brings in
	 * ({@link #classpathFieldRead}). Null for a name a pattern of the enclosing member may bind where
	 * its scope is not modelled ({@link #mayBindPattern}), or a classpath field may bind ahead of the
	 * declaration found ({@link #classpathFieldMayBind}).
	 */
	@CheckReturnValue
	@Nonnull
	private Step identStep(@Nonnull DetailAST ident) {
		final var name = ident.getText();
		final var pattern = AstResolve.patternVariableInScope(ident, name);
		if (pattern != null)
			return Step.of(patternKey(pattern));
		if (mayBindPattern(ident, name))
			return Step.of(null);

		final var declarator = AstResolve.variableDeclarator(ident, name);
		if (declarator != null) {
			return classpathFieldMayBind(ident, name, declarator)
					? Step.of(null)
					: bareFieldStep(ident, name, declarator);
		}

		final var lambda = nakedParameterLambda(ident, name);
		if (lambda != null)
			return Step.of(lambdaParameterKey(lambda, 0));

		final var imported = AstResolve.staticImportedEnumConstant(ident, name);
		if (imported != null)
			return classpathFieldMayBind(ident, name, null) ? Step.of(null) : declaredStep(imported);

		final var read = classpathFieldRead(ident, name);
		return Step.of(read == null || !isExact(read.key()) ? null : read.key());
	}

	/**
	 * Whether a single-type import of the file holding {@code at} names a type {@code name}, which a
	 * class of the file's package declared in another file cannot shadow (JLS 6.4.1, 7.5.1), while
	 * without one such a class takes the name ahead of every on-demand import and {@code java.lang}.
	 */
	@CheckReturnValue
	boolean importsSingleType(@Nonnull DetailAST at, @Nonnull String name) {
		return staticImportsOf(at).importsSingleType(name);
	}

	/**
	 * The type of the field {@code fieldName} read through the {@code super} receiver
	 * {@code qualifier} written at {@code at} ({@link #fieldKeyFrom}), the receiver's own body
	 * skipped, since {@code super.x} names the field a declaration there would hide.
	 */
	@CheckReturnValue
	@Nullable
	private String inheritedFieldKey(@Nonnull DetailAST qualifier, @Nonnull DetailAST at, @Nonnull String fieldName) {
		final var receiver = receiverBody(qualifier, at);
		return receiver == null ? null : fieldKeyFrom(ownLevel(receiver), fieldName, true);
	}

	/**
	 * The member type named {@code name} that the type whose body is {@code body} inherits (JLS
	 * 8.5): one a same-file supertype declares, or one a classpath supertype declares or inherits,
	 * each supertype read at its erased class ({@link Supertype}). Null when none does, and unknown when a supertype cannot be read or passes down two different
	 * ones (which javac rejects), or the walk comes back to a body it is already resolving, which only
	 * a cyclic hierarchy does. With {@code unreadPassesNothing}, a supertype that cannot be read is
	 * taken to pass down no member type of the name.
	 */
	@CheckReturnValue
	@Nullable
	private String inheritedMemberType(@Nonnull DetailAST body, @Nonnull String name, boolean unreadPassesNothing) {
		if (!resolvingMembers.add(body)) {
			++cuts;
			return UNKNOWN_TYPE_KEY;
		}

		try {
			final var visited = new HashSet<DetailAST>();
			final var pending = new ArrayDeque<DetailAST>();
			pending.add(body);
			while (!pending.isEmpty()) {
				final var level = pending.poll();
				if (!visited.add(level))
					continue;

				final var declared = level == body ? null : declaredMemberType(level, name, null);
				if (declared != null)
					return position("#", declared);

				for (var supertype : supertypes(level)) {
					final var base = supertype.base();
					final var superBody = base.startsWith("#") ? declarations.get(base) : null;
					if (superBody != null) {
						pending.add(superBody);
						continue;
					}
					if (UNKNOWN_TYPE_KEY.equals(base)) {
						if (unreadPassesNothing)
							continue;
						return UNKNOWN_TYPE_KEY;
					}

					final var cacheKey = base + '#' + name;
					if (!memberClasses.containsKey(cacheKey)) {
						memberClasses.put(
								cacheKey, ReflectionUtil.inheritedMemberClass(base, name, false, packageName)
						);
					}
					final var member = memberClasses.get(cacheKey);
					if (member != null && !(unreadPassesNothing && UNKNOWN_TYPE_KEY.equals(member)))
						return AMBIGUOUS_TYPE_KEY.equals(member) ? UNKNOWN_TYPE_KEY : member;
				}
			}
			return null;
		}
		finally {
			resolvingMembers.remove(body);
		}
	}

	/**
	 * Whether the type whose body is {@code body}, inside the class whose body is {@code declaring},
	 * inherits that class other than as its own instance type, which makes a member class of it,
	 * named simply inside {@code body}, the member of another instance type: raw
	 * ({@code new Outer() { Inner copy; }} names the raw {@code Outer.Inner}), with other type
	 * arguments, or through another class, whose arguments are not followed. A supertype nothing
	 * resolves may be any of these, and so may a supertype name that leads back to {@code body}
	 * while it is still being read, which only a cyclic hierarchy does.
	 *
	 * <p>Answers are kept per pair, since {@link #writesRaw} asks for every body between a name and
	 * its declaring class, and reading a supertype name there asks again for the bodies around it:
	 * uncached, k nested classes each extending an inner class of a generic class cost 3^k. An
	 * answer given while a cyclic hierarchy was being read can only be a refusal too many.
	 */
	@CheckReturnValue
	private boolean inheritsDeclaringClassOtherwise(@Nonnull DetailAST body, @Nonnull DetailAST declaring) {
		final var pair = List.of(body, declaring);
		final var known = inheritsOtherwise.get(pair);
		if (known != null)
			return known;
		if (!readingInheritance.add(body)) {
			++cuts;
			return true;
		}

		try {
			final var declaringKey = position("#", declaring);
			final var self = selfKey(declaring);
			final var visited = new HashSet<DetailAST>();
			final var pending = new ArrayDeque<DetailAST>();
			pending.add(body);
			var otherwise = false;
			while (!otherwise && !pending.isEmpty()) {
				final var level = pending.poll();
				if (!visited.add(level))
					continue;

				for (var supertype : supertypes(level)) {
					final var key = supertype.key();
					final var base = key == null ? UNKNOWN_TYPE_KEY : base(key);
					if (UNKNOWN_TYPE_KEY.equals(base)
							|| base.equals(declaringKey) && (level != body || !key.equals(self))) {
						otherwise = true;
						break;
					}

					final var superBody = base.startsWith("#") ? declarations.get(base) : null;
					if (superBody != null)
						pending.add(superBody);
				}
			}
			inheritsOtherwise.put(pair, otherwise);
			return otherwise;
		}
		finally {
			readingInheritance.remove(body);
		}
	}

	/**
	 * Whether the class {@code key} names declares type parameters, so one written without type
	 * arguments is raw (JLS 4.8): from this file's declaration or, for a classpath class, by
	 * reflection.
	 */
	@CheckReturnValue
	private boolean isGeneric(@Nonnull String key) {
		if (key.startsWith("#")) {
			final var body = declarations.get(key);
			return body != null && !typeParameterTokens(body).isEmpty();
		}
		return !key.startsWith("'") && !UNKNOWN_TYPE_KEY.equals(key)
				&& ReflectionUtil.declaredTypeParameterCount(key) > 0;
	}

	/**
	 * The type a for-each over {@code iterable} gives its variable (JLS 14.14.2): an array's element
	 * type, or the one argument {@code Iterable} takes among the iterable's supertypes
	 * ({@link #supertypeArguments}). Null when neither is proven, which a raw iterable is not: its
	 * elements are {@code Object}s, whatever its {@code iterator()} declares.
	 */
	@CheckReturnValue
	@Nullable
	String iteratedKey(@Nonnull DetailAST iterable) {
		final var key = keyOf(iterable);
		if (key == null)
			return null;
		if (key.endsWith("[]"))
			return key.substring(0, key.length() - 2);

		final var arguments = supertypeArguments(key, ITERABLE_FQCN);
		return arguments == null ? null : arguments.getFirst();
	}

	/** The key of the type {@code expression} evaluates to, or null when nothing here proves one. */
	@CheckReturnValue
	@Nullable
	String keyOf(@Nonnull DetailAST expression) {
		final var frames = new ArrayDeque<Frame>();
		try {
			var key = readDown(expression, frames);
			for (var frame = frames.peek(); frame != null; frame = frames.peek()) {
				key = key == null || key.length() <= MAX_KEY_LENGTH ? key : UNKNOWN_TYPE_KEY;
				if (cuts == frame.cutsBefore())
					proofs.put(frame.node(), new Proof(key, deepest - frame.level()));
				leave(frames.pop());
			}
			return key;
		}
		finally {
			for (var frame = frames.poll(); frame != null; frame = frames.poll())
				leave(frame);
		}
	}

	/**
	 * The type the functional interface {@code lambda} implements gives its parameter at
	 * {@code index}, or null when this file proves no target type, the target is no functional
	 * interface, or its method takes fewer parameters than the lambda writes, as non-compiling code
	 * may.
	 */
	@CheckReturnValue
	@Nullable
	private String lambdaParameterKey(@Nonnull DetailAST lambda, int index) {
		final var sam = samOf(keyOf(lambda));
		return sam == null || index < 0 || index >= sam.parameters().size() ? null : sam.parameters().get(index);
	}

	/**
	 * The type the functional interface {@code lambda} implements returns, which an expression body
	 * must produce and a {@code return} inside a block body must hand back. Null when unproven.
	 */
	@CheckReturnValue
	@Nullable
	String lambdaReturnKey(@Nonnull DetailAST lambda) {
		final var sam = samOf(keyOf(lambda));
		return sam == null ? null : sam.returnType();
	}

	/** Restores what entering {@code frame}'s node changed, once its read answers or throws. */
	private void leave(@Nonnull Frame frame) {
		deepest = Math.max(frame.deepestBefore(), deepest);
		if (--depth == 0)
			tooDeep = false;
		inProgress.remove(frame.node());
	}

	/** {@link #mayBindPattern(DetailAST, String, Function)}, reading each member's patterns once. */
	@CheckReturnValue
	boolean mayBindPattern(@Nonnull DetailAST at, @Nonnull String name) {
		return mayBindPattern(at, name, member -> memberPatterns.computeIfAbsent(member, ProvenTypes::patternNames));
	}

	/**
	 * Whether the simple name of the JDK class {@code fqcn}, written at {@code at} where the file does
	 * not write it yet, would denote that class once the file single-type imports it: the imports
	 * resolve the name to that class or to nothing, so the import is no duplicate of another and
	 * shadows no type an on-demand import brings in for other uses of the name (JLS 7.5.1, 6.4.1),
	 * and nothing in scope takes the name ahead of the imports ({@link #namesImportedJdkType}). A
	 * class of the file's package declared in another file is not seen here.
	 */
	@CheckReturnValue
	boolean mayImportJdkType(@Nonnull DetailAST at, @Nonnull String fqcn) {
		final var name = fqcn.substring(fqcn.lastIndexOf('.') + 1);
		final var resolved = resolver.apply(name);
		return (resolved == null || fqcn.equals(resolved)) && namesImportedType(name, at, at, true);
	}

	/**
	 * The methods a call of {@code methodName} with {@code arity} arguments may bind to on a value
	 * or, with {@code statics}, a type named {@code owner}. A type variable's members are its
	 * bound's, and an array's are {@link Object}'s plus a {@code clone} that returns the array.
	 */
	@CheckReturnValue
	@Nonnull
	private Candidates memberCandidates(@Nonnull String owner, @Nonnull String methodName, int arity, boolean statics) {
		final var receiver = throughBounds(owner);
		if (receiver == null)
			return UNKNOWN_CANDIDATES;

		if (receiver.endsWith("[]")) {
			return "clone".equals(methodName) && arity == 0
					? new Candidates(List.of(new ExactMethod(List.of(), receiver, false)), true, false)
					: classpathCandidates(OBJECT_FQCN, methodName, arity, null, false, packageName);
		}

		final var base = base(receiver);
		if (UNKNOWN_TYPE_KEY.equals(base) || PRIMITIVES.contains(base))
			return UNKNOWN_CANDIDATES;

		final var body = base.startsWith("#") ? declarations.get(base) : null;
		return body == null
				? classpathCandidates(base, methodName, arity, arguments(receiver), statics, packageName)
				: candidates(receiverLevel(body, arguments(receiver)), methodName, arity, statics, false);
	}

	/**
	 * The type of the field {@code fieldName} read off a value or a type named {@code owner}: one a
	 * classpath class has as this file's package reads it, a package-private one hiding a public one
	 * included ({@link ReflectionUtil#exactInheritedFieldType}), or the nearest one a same-file type
	 * declares or inherits ({@link #fieldKeyFrom}).
	 */
	@CheckReturnValue
	@Nullable
	private String memberFieldKey(@Nonnull String owner, @Nonnull String fieldName) {
		if (owner.endsWith("[]"))
			return "length".equals(fieldName) ? "int" : null;

		final var base = base(owner);
		if (UNKNOWN_TYPE_KEY.equals(base) || PRIMITIVES.contains(base) || base.startsWith("'"))
			return null;

		final var body = base.startsWith("#") ? declarations.get(base) : null;
		return body == null
				? ReflectionUtil.exactInheritedFieldType(base, fieldName, arguments(owner), packageName)
				: fieldKeyFrom(receiverLevel(body, arguments(owner)), fieldName, false);
	}

	/**
	 * The member type named {@code name} the type whose body is {@code body} declares, when
	 * {@code declaredInFile} says the file declares the name at all, or else inherits
	 * ({@link #inheritedMemberType}); null when it has none.
	 */
	@CheckReturnValue
	@Nullable
	private String memberTypeOf(
			@Nonnull DetailAST body, @Nonnull String name, boolean declaredInFile, boolean unreadPassesNothing
	) {
		final var declared = declaredInFile ? declaredMemberType(body, name, null) : null;
		return declared == null ? inheritedMemberType(body, name, unreadPassesNothing) : position("#", declared);
	}

	/**
	 * The key of the type {@code name} names, a class name or a primitive keyword, resolved where it
	 * is written, or spelled as written when {@code spelled}, with the type arguments written on it.
	 * Arguments written on a qualifier ({@code Outer<String>.Inner}) belong to an enclosing
	 * instance no key carries, so such a name has none, unless it is a same-file class whose
	 * declaration names no type parameter around it ({@link #readsEnclosingTypeParameter}), which
	 * reads the same whatever those arguments are. An inner class of a generic class written raw
	 * ({@link #writesRaw}) is unknown. An empty argument list, a diamond, is unknown.
	 */
	@CheckReturnValue
	@Nullable
	private String nameKey(@Nonnull DetailAST name, @Nullable DetailAST typeArguments, boolean spelled) {
		if (PRIMITIVES.contains(name.getText()) && name.getType() != TokenTypes.IDENT
				&& name.getType() != TokenTypes.DOT)
			return name.getText();

		var arguments = typeArguments;
		var qualifierArguments = false;
		var nestedQualifierArguments = false;
		if (name.getType() == TokenTypes.DOT) {
			for (var segment = name; segment != null && segment.getType() == TokenTypes.DOT; segment = segment.getFirstChild()) {
				for (var child = segment.getFirstChild(); child != null; child = child.getNextSibling()) {
					if (child.getType() != TokenTypes.TYPE_ARGUMENTS)
						continue;
					// the last segment's own arguments close the outermost name; any others sit between
					// two names, on a qualifier
					if (segment == name && child.getNextSibling() == null)
						arguments = child;
					else {
						qualifierArguments = true;
						nestedQualifierArguments |= segment != name;
					}
				}
			}
		}
		else if (name.getType() != TokenTypes.IDENT)
			return null;

		final var text = AstText.typeName(name);
		final var resolved = resolvedName(text, name);
		final var base = spelled ? text : resolved;
		if (base == null)
			return null;
		if (qualifierArguments) {
			final var body = resolved != null && resolved.startsWith("#") ? declarations.get(resolved) : null;
			if (body == null || readsEnclosingTypeParameter(body))
				return nestedQualifierArguments ? null : UNKNOWN_TYPE_KEY;
		}
		else if (resolved != null && writesRaw(name, resolved))
			return UNKNOWN_TYPE_KEY;
		if (arguments == null)
			return base;

		final var keys = new StringJoiner(",", "<", ">");
		var count = 0;
		for (var argument = arguments.getFirstChild(); argument != null; argument = argument.getNextSibling()) {
			if (argument.getType() != TokenTypes.TYPE_ARGUMENT)
				continue;
			final var key = typeKey(argument, spelled);
			if (key == null)
				return null;
			keys.add(key);
			++count;
		}
		return count == 0 ? base + "<" + UNKNOWN_TYPE_KEY + ">" : base + keys;
	}

	/**
	 * {@link #namesImportedType(DetailAST, DetailAST)} for the simple name of the JDK class
	 * {@code fqcn}, where the class the file's type imports, its package and {@code java.lang} bring
	 * in under the name must also be that one: a name a single-type import of another class or an
	 * on-demand import of another package supplies, another JDK one included ({@code java.awt.List}
	 * for {@code java.util.List}), or that nothing the file imports supplies, is not that class there
	 * (JLS 6.4.1, 7.5). A supertype that cannot be read is taken to pass down neither a field nor a
	 * member type of the name, which a class the checks cannot load (an Android or same-project class)
	 * is taken not to reuse. A static on-demand import's class that cannot be read may bring in a
	 * field of the name, which obscures the type even beside a single-type import of it (JLS 6.4.2,
	 * 6.5.2), so the name is not that class there. A member type it brings in cannot take the name in
	 * compiling code: a single-type import shadows it (JLS 6.4.1), and beside an on-demand one the
	 * name would be ambiguous (JLS 7.5.2). A same-package class declared in another file, which does
	 * not load either, is the caller's to rule out ({@link #importsSingleType}).
	 */
	@CheckReturnValue
	boolean namesImportedJdkType(@Nonnull DetailAST qualifier, @Nonnull DetailAST at, @Nonnull String fqcn) {
		return fqcn.equals(resolver.apply(qualifier.getText()))
				&& !staticImportsOf(at).staticImportMayBindVariable(qualifier.getText(), false)
				&& namesImportedType(qualifier, at, true);
	}

	/**
	 * Whether the simple name {@code qualifier}, written before a member at {@code at}, denotes the
	 * type the file's imports bring in, as {@link #qualifier} reads one: no variable obscures it
	 * (JLS 6.4.2), whether the file shows the variable, a static import may bring it in or a classpath
	 * supertype may pass a field down, no static import brings in a member type of the name ahead of
	 * the type imports, and no type in scope shadows it (JLS 6.4.1), declared, local or inherited
	 * alike.
	 */
	@CheckReturnValue
	boolean namesImportedType(@Nonnull DetailAST qualifier, @Nonnull DetailAST at) {
		return namesImportedType(qualifier, at, false);
	}

	@CheckReturnValue
	private boolean namesImportedType(
			@Nonnull DetailAST qualifier, @Nonnull DetailAST at, boolean unreadPassesNothing
	) {
		return namesImportedType(qualifier.getText(), qualifier, at, unreadPassesNothing);
	}

	/**
	 * {@link #namesImportedType(DetailAST, DetailAST, boolean)} for the simple name {@code name},
	 * written at {@code site}, which is {@code at} itself or sits inside it.
	 */
	@CheckReturnValue
	private boolean namesImportedType(
			@Nonnull String name, @Nonnull DetailAST site, @Nonnull DetailAST at, boolean unreadPassesNothing
	) {
		if (fileDeclares(at, name) && (AstResolve.variableIsBound(at, name) || mayBindPattern(site, name)))
			return false;

		final var imports = staticImportsOf(at);
		return !imports.staticImportMayBindVariable(name, unreadPassesNothing)
				&& !imports.staticImportMayBindType(name)
				&& !classpathFieldMayBind(site, name, null, unreadPassesNothing)
				&& scopedName(name, at, unreadPassesNothing) == null;
	}

	/**
	 * Whether {@code key}, a resolved class name, names an inner class of a generic class, in this
	 * file ({@link #isInnerClassOfGeneric(DetailAST)}) or on the classpath
	 * ({@link ReflectionUtil#isInnerClassOfGeneric}).
	 */
	@CheckReturnValue
	private boolean namesInnerClassOfGeneric(@Nonnull String key) {
		if (key.startsWith("#")) {
			final var body = declarations.get(key);
			return body != null && isInnerClassOfGeneric(body);
		}
		return !key.startsWith("'") && !UNKNOWN_TYPE_KEY.equals(key) && ReflectionUtil.isInnerClassOfGeneric(key);
	}

	/**
	 * Every bare name {@code name} under {@code scope}, in document order. The names under a scope
	 * are gathered once, so asking after each local of a long block reads the block once.
	 */
	@CheckReturnValue
	@Nonnull
	List<DetailAST> namesUnder(@Nonnull DetailAST scope, @Nonnull String name) {
		return namesByScope.computeIfAbsent(scope, node -> {
			final var byName = new HashMap<String, List<DetailAST>>();
			for (var ident : AstQuery.collectMatching(node, candidate -> candidate.getType() == TokenTypes.IDENT))
				byName.computeIfAbsent(ident.getText(), text -> new ArrayList<>()).add(ident);
			return byName;
		}).getOrDefault(name, List.of());
	}

	/**
	 * The key of the object or array {@code literalNew} creates, resolved or, with {@code spelled},
	 * as written. An anonymous class's type has no name, so it has no key.
	 */
	@CheckReturnValue
	@Nullable
	String newKey(@Nonnull DetailAST literalNew, boolean spelled) {
		if (literalNew.findFirstToken(TokenTypes.OBJBLOCK) != null)
			return null;

		DetailAST name = null;
		var dimensions = 0;
		for (var child = literalNew.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.ARRAY_DECLARATOR)
				++dimensions;
			else if (name == null && (child.getType() == TokenTypes.IDENT || child.getType() == TokenTypes.DOT
					|| PRIMITIVES.contains(child.getText())))
				name = child;
		}
		if (name == null)
			return null;

		final var arguments =
				name.getType() == TokenTypes.IDENT ? AstQuery.findNewClassTypeArguments(literalNew) : null;
		final var key = nameKey(name, arguments, spelled);
		return key == null ? null : key + "[]".repeat(dimensions);
	}

	/** The key {@code node}, entered by {@link #readDown} and no name, gives when read afresh. */
	@CheckReturnValue
	@Nullable
	private String nodeKey(@Nonnull DetailAST node) {
		return switch (node.getType()) {
			case TokenTypes.BAND, TokenTypes.BOR, TokenTypes.BXOR -> bitwiseOperatorKey(node);
			// a shift's type is its left operand's alone (JLS 15.19)
			case TokenTypes.BNOT, TokenTypes.BSR, TokenTypes.SL, TokenTypes.SR, TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS ->
					unaryPromoted(unboxed(keyOf(node.getFirstChild())));
			case TokenTypes.CHAR_LITERAL -> "char";
			case TokenTypes.DIV, TokenTypes.MINUS, TokenTypes.MOD, TokenTypes.PLUS, TokenTypes.STAR ->
					arithmeticKey(node);
			case TokenTypes.DOT -> fieldKey(node);
			case TokenTypes.EQUAL, TokenTypes.GE, TokenTypes.GT, TokenTypes.LAND, TokenTypes.LE,
			     TokenTypes.LITERAL_FALSE, TokenTypes.LITERAL_INSTANCEOF, TokenTypes.LITERAL_TRUE,
			     TokenTypes.LNOT, TokenTypes.LOR, TokenTypes.LT, TokenTypes.NOT_EQUAL -> BOOLEAN;
			case TokenTypes.INDEX_OP -> elementKey(node);
			case TokenTypes.LAMBDA -> functionalTargetKey(node);
			case TokenTypes.LITERAL_NEW -> newKey(node, false);
			case TokenTypes.LITERAL_SWITCH, TokenTypes.QUESTION -> armsKey(node);
			case TokenTypes.LITERAL_THIS -> thisKey(node);
			case TokenTypes.METHOD_CALL -> callKey(node);
			case TokenTypes.METHOD_REF -> functionalTargetKey(node);
			case TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT ->
					node.getText().endsWith("f") || node.getText().endsWith("F") ? "float" : "double";
			case TokenTypes.NUM_INT -> "int";
			case TokenTypes.NUM_LONG -> "long";
			case TokenTypes.STRING_LITERAL, TokenTypes.TEXT_BLOCK_LITERAL_BEGIN -> STRING_FQCN;
			case TokenTypes.TYPECAST -> castKey(node);
			default -> null;
		};
	}

	/**
	 * The type parameters of the type whose body is {@code body}, each bound to itself, as a call
	 * made inside that type sees them.
	 */
	@CheckReturnValue
	@Nonnull
	private Map<String, String> ownBindings(@Nonnull DetailAST body) {
		return bindings(body, typeParameterTokens(body));
	}

	/**
	 * Adds to {@code found} what {@code level}'s body itself offers a call of {@code methodName}
	 * with {@code arity} arguments ({@link #candidates}), and answers whether it has a method of
	 * that name a call from below can reach at all. A supertype's private methods and an
	 * interface's static ones are not inherited (JLS 8.4.8), so they count for neither. A record
	 * component's accessor is implicit unless a method without parameters declares it.
	 */
	private boolean ownCandidates(
			@Nonnull Level level,
			@Nonnull String methodName,
			int arity,
			boolean statics,
			@Nonnull List<Found> found
	) {
		final var body = level.body();
		final var owner = body.getParent();
		var named = false;
		var accessor = owner.getType() == TokenTypes.RECORD_DEF;
		final var byName = methodsByName.computeIfAbsent(body, ignored -> {
			final var methods = new HashMap<String, List<DetailAST>>();
			for (var member = body.getFirstChild(); member != null; member = member.getNextSibling()) {
				if (member.getType() == TokenTypes.METHOD_DEF) {
					methods.computeIfAbsent(
							member.findFirstToken(TokenTypes.IDENT).getText(), name -> new ArrayList<>()
					).add(member);
				}
			}
			return methods;
		});
		for (var member : byName.getOrDefault(methodName, List.of())) {
			final var modifiers = member.findFirstToken(TokenTypes.MODIFIERS);
			final var isStatic = modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null;
			final var isPrivate = modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_PRIVATE) != null;
			if (level.depth() > 0 && (isPrivate || (isStatic && owner.getType() == TokenTypes.INTERFACE_DEF)))
				continue;
			named = true;

			final var method =
					readAs(exactMethod(member, level.bindings()), isStatic ? Reading.WRITTEN : level.reading());
			if (method.parameters().isEmpty() && !method.varargs())
				accessor = false;
			if (takesArity(member, arity) && (!statics || isStatic))
				found.add(new Found(method, level.depth()));
		}

		if (accessor && arity == 0 && !statics) {
			final var component = AstResolve.fieldDeclaratorIn(body, methodName);
			final var key = component == null || component.getType() != TokenTypes.RECORD_COMPONENT_DEF
					? null
					: declaredKey(component);
			if (key != null) {
				named = true;
				found.add(new Found(
						new ExactMethod(List.of(), readAs(readThrough(key, level.bindings()), level.reading()), false),
						level.depth()
				));
			}
		}

		if (owner.getType() == TokenTypes.ENUM_DEF && ("values".equals(methodName) || "valueOf".equals(methodName))) {
			named = true;
			final var self = position("#", body);
			if ("values".equals(methodName) && arity == 0)
				found.add(new Found(new ExactMethod(List.of(), self + "[]", false), level.depth()));
			else if ("valueOf".equals(methodName) && arity == 1)
				found.add(new Found(new ExactMethod(List.of(STRING_FQCN), self, false), level.depth()));
		}
		return named;
	}

	@CheckReturnValue
	@Nonnull
	private Level ownLevel(@Nonnull DetailAST body) {
		return new Level(body, ownBindings(body), 0, Reading.WRITTEN);
	}

	/** The file's package, null for the default package. */
	@CheckReturnValue
	@Nullable
	String packageName() {
		return packageName;
	}

	/**
	 * The type the pattern variable {@code pattern} binds: the type it writes, or for a record
	 * pattern's {@code var} component, the type the record declares that component with (JLS
	 * 14.30.1), the record's type parameters read as the arguments the record pattern writes. Null
	 * for a record this file does not declare, and for a generic one whose pattern writes no
	 * arguments, which javac infers (JLS 18.5.5).
	 */
	@CheckReturnValue
	@Nullable
	private String patternKey(@Nonnull DetailAST pattern) {
		final var type = pattern.findFirstToken(TokenTypes.TYPE);
		final var written = type.getFirstChild();
		if (!writesVar(written))
			return typeKey(type);

		// javac takes `var` only as a record component's pattern
		final var components = pattern.getParent();
		if (components.getType() != TokenTypes.RECORD_PATTERN_COMPONENTS)
			return null;

		final var recordKey = typeKey(components.getParent().findFirstToken(TokenTypes.TYPE));
		final var body = recordKey == null ? null : declarations.get(base(recordKey));
		if (body == null || body.getParent().getType() != TokenTypes.RECORD_DEF)
			return null;

		final var arguments = arguments(recordKey);
		if (arguments == null && !typeParameterTokens(body).isEmpty())
			return null;

		var remaining = 0;
		for (var before = pattern.getPreviousSibling(); before != null; before = before.getPreviousSibling()) {
			if (before.getType() != TokenTypes.COMMA)
				++remaining;
		}
		var component = body.getParent().findFirstToken(TokenTypes.RECORD_COMPONENTS).getFirstChild();
		for (; component != null; component = component.getNextSibling()) {
			if (component.getType() != TokenTypes.RECORD_COMPONENT_DEF)
				continue;
			if (remaining == 0)
				break;
			--remaining;
		}
		final var key = component == null ? null : declaredKey(component);
		return key == null ? null : readThrough(key, bindings(body, arguments));
	}

	/** The token naming the same-file declaration {@code node}, registered so the key leads back to it. */
	@Nonnull
	private String position(@Nonnull String prefix, @Nonnull DetailAST node) {
		final var token = prefix + node.getLineNo() + ":" + node.getColumnNo();
		declarations.put(token, node);
		return token;
	}

	/**
	 * What {@code qualifier}, written before a member at {@code at}, denotes: the type of
	 * {@code this} or {@code Outer.this}, a type it names, or the type of the value it is. A
	 * variable obscures a type of the same name (JLS 6.4.2), so a name in scope as one is a value,
	 * a statically imported enum constant of this file included, and a name a static import may
	 * bring in as a field proves nothing.
	 */
	@CheckReturnValue
	@Nullable
	private Qualifier qualifier(@Nonnull DetailAST qualifier, @Nonnull DetailAST at) {
		if (qualifier.getType() == TokenTypes.LITERAL_THIS) {
			final var body = enclosingBody(at);
			return body == null ? null : new Qualifier(selfKey(body), false);
		}
		if (qualifier.getType() == TokenTypes.DOT && qualifier.getLastChild().getType() == TokenTypes.LITERAL_THIS) {
			final var outer = AstText.typeName(qualifier.getFirstChild());
			final var classDef = outer == null ? null : AstResolve.sameFileClassDef(at, outer);
			final var body = classDef == null ? null : classDef.findFirstToken(TokenTypes.OBJBLOCK);
			return body == null ? null : new Qualifier(selfKey(body), false);
		}

		if (AstQuery.isPureDotChainOrIdent(qualifier)) {
			var head = qualifier;
			while (head.getType() == TokenTypes.DOT)
				head = head.getFirstChild();
			if (!AstResolve.variableIsBound(at, head.getText())
					&& AstResolve.staticImportedEnumConstant(head, head.getText()) == null) {
				// a variable obscures the type, and one the file does not show may still be in scope
				if (mayBindPattern(head, head.getText()) || classpathFieldMayBind(head, head.getText(), null)
						|| staticImportsOf(at).staticImportMayBindVariable(head.getText(), false))
					return null;

				final var typeName = AstText.typeName(qualifier);
				final var type = typeName == null ? null : resolvedName(typeName, at);
				if (type != null && !type.startsWith("'"))
					return new Qualifier(type, true);
				if (qualifier.getType() == TokenTypes.IDENT)
					return null;
			}
		}

		final var key = keyOf(qualifier);
		return key == null ? null : new Qualifier(key, false);
	}

	/**
	 * Reads {@code expression}, and each {@code var} initializer a name in it reads as
	 * ({@link #identStep}) in a loop rather than a recursion, pushing a {@link Frame} on
	 * {@code frames} for each node it enters, and answers the key the last one read gives: a cached
	 * {@link Proof}'s, a fresh one, or null where a guard cuts the read.
	 */
	@CheckReturnValue
	@Nullable
	private String readDown(@Nonnull DetailAST expression, @Nonnull Deque<Frame> frames) {
		var node = AstQuery.unwrapParensAndExpr(expression);
		while (node != null) {
			final var proof = proofs.get(node);
			if (depth + (proof == null ? 0 : proof.height()) >= MAX_DEPTH)
				tooDeep = true;
			// a name can resolve through itself, as `for (var items : items)` does
			if (tooDeep || proof == null && !inProgress.add(node)) {
				++cuts;
				return null;
			}
			if (proof != null) {
				deepest = Math.max(deepest, depth + proof.height());
				return proof.key();
			}

			frames.push(new Frame(node, cuts, deepest, depth));
			deepest = depth;
			++depth;
			if (node.getType() != TokenTypes.IDENT)
				return nodeKey(node);

			final var step = identStep(node);
			if (step.forward() == null)
				return step.key();
			node = AstQuery.unwrapParensAndExpr(step.forward());
		}
		return null;
	}

	/**
	 * How the instance members of {@code base}, the class {@code supertype} names on the type
	 * {@code level} reads, read there: as the supertype is written, unless {@code level} is raw or
	 * may be, since the supertypes of a raw type are the erasures of the written ones (JLS 4.8), which
	 * leaves a class that is neither generic nor an inner class of a generic class as written.
	 */
	@CheckReturnValue
	@Nonnull
	private Reading readingOf(@Nonnull Level level, @Nonnull Supertype supertype, @Nonnull String base) {
		if (level.reading() == Reading.WRITTEN || !isGeneric(base) && !namesInnerClassOfGeneric(base))
			return supertype.reading();
		return level.reading() == Reading.RAW || supertype.reading() == Reading.RAW ? Reading.RAW : Reading.EITHER;
	}

	/**
	 * {@code key}, the type a member declares, read through {@code bindings}, or unknown when it
	 * names a same-file inner class of a generic class ({@link #isInnerClassOfGeneric(DetailAST)})
	 * and {@code bindings} bind a type parameter of an enclosing class to anything but itself. The
	 * key carries no arguments for the enclosing instance, so it is that type only read through the
	 * declaring instance itself: {@code strings.inner()} on an {@code Outer<String>} is an
	 * {@code Outer<String>.Inner}, and on a raw {@code Outer} a raw one.
	 */
	@CheckReturnValue
	@Nonnull
	private String readThrough(@Nonnull String key, @Nonnull Map<String, String> bindings) {
		for (var start = key.indexOf('#'); start >= 0; start = key.indexOf('#', start + 1)) {
			var end = start + 1;
			while (end < key.length() && "<>,[".indexOf(key.charAt(end)) < 0)
				++end;
			final var body = declarations.get(key.substring(start, end));
			if (body != null && isInnerClassOfGeneric(body) && rebindsEnclosingTypeParameters(body, bindings))
				return UNKNOWN_TYPE_KEY;
		}
		return substitute(key, bindings);
	}

	/**
	 * Whether {@code assigns} finds the variable {@code declarator} declares assigned again, asked
	 * once per declarator, since every read of the variable asks it.
	 */
	@CheckReturnValue
	boolean reassigned(@Nonnull DetailAST declarator, @Nonnull Predicate<DetailAST> assigns) {
		return reassignedDeclarators.computeIfAbsent(declarator, assigns::test);
	}

	@CheckReturnValue
	private boolean rebindsEnclosingTypeParameters(@Nonnull DetailAST body, @Nonnull Map<String, String> bindings) {
		for (var scope = body.getParent().getParent(); scope != null; scope = scope.getParent()) {
			final var parameters = scope.findFirstToken(TokenTypes.TYPE_PARAMETERS);
			for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
				final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
						? parameter.findFirstToken(TokenTypes.IDENT)
						: null;
				final var token = ident == null ? null : position("'", ident);
				if (token != null && !token.equals(bindings.get(token)))
					return true;
			}
		}
		return false;
	}

	/**
	 * The level a member read through a value or a type of the type whose body is {@code body},
	 * written with {@code arguments}, starts at: a generic type written without any is raw
	 * (JLS 4.8), as a diamond or a wildcard is not.
	 */
	@CheckReturnValue
	@Nonnull
	private Level receiverLevel(@Nonnull DetailAST body, @Nullable List<String> arguments) {
		return arguments == null && !typeParameterTokens(body).isEmpty()
				? new Level(body, erasedBindings(body), 0, Reading.RAW)
				: new Level(body, bindings(body, arguments), 0, Reading.WRITTEN);
	}

	/**
	 * The key of the class or type variable {@code name} denotes at {@code scope}: its leading
	 * name as the scope names it ({@link #scopedName}), or else as the imports resolve it, and any
	 * further names as members of that one. A qualified name nothing in scope or the imports leads
	 * is taken as fully qualified. Null when it names nothing.
	 */
	@CheckReturnValue
	@Nullable
	private String resolvedName(@Nonnull String name, @Nonnull DetailAST scope) {
		final var dot = name.indexOf('.');
		final var head = dot < 0 ? name : name.substring(0, dot);
		final var scoped = scopedName(head, scope);
		if (scoped != null && (dot < 0 || UNKNOWN_TYPE_KEY.equals(scoped)))
			return scoped;
		if (scoped != null && scoped.startsWith("'"))
			return null;
		if (scoped != null && scoped.startsWith("#")) {
			final var classDef = AstResolve.sameFileClassDef(scope, name);
			return classDef == null ? null : position("#", classDef.findFirstToken(TokenTypes.OBJBLOCK));
		}
		if (scoped != null)
			return ReflectionUtil.binaryName(scoped + name.substring(dot));

		final var resolvedHead = resolver.apply(head);
		if (resolvedHead == null && dot < 0)
			return null;
		return ReflectionUtil.binaryName(resolvedHead == null ? name : resolvedHead + name.substring(head.length()));
	}

	/**
	 * The type a {@code return} hands back: what the method around it declares, or, inside a lambda,
	 * what the functional interface that lambda implements returns. Null where neither is proven, and
	 * for a {@code return} a constructor or an initialiser block holds, which parses but returns from
	 * nothing.
	 */
	@CheckReturnValue
	@Nullable
	String returnedTypeKey(@Nonnull DetailAST returnNode) {
		var scope = returnNode.getParent();
		while (scope != null && !isReturnScope(scope))
			scope = scope.getParent();
		if (scope == null)
			return null;

		return switch (scope.getType()) {
			case TokenTypes.LAMBDA -> lambdaReturnKey(scope);
			case TokenTypes.METHOD_DEF -> typeKey(scope.findFirstToken(TokenTypes.TYPE));
			default -> null;
		};
	}

	/**
	 * The body of the same-file type {@code key} names, read through a type variable's bound
	 * ({@link #throughBounds}), or null when it names a classpath type or nothing proven.
	 */
	@CheckReturnValue
	@Nullable
	DetailAST sameFileBody(@Nonnull String key) {
		final var receiver = throughBounds(key);
		final var base = receiver == null ? null : base(receiver);
		return base != null && base.startsWith("#") ? declarations.get(base) : null;
	}

	/**
	 * The one abstract method of the functional interface {@code key} names, its types read through
	 * {@code key}'s own type arguments: {@link ReflectionUtil#exactSam} for a classpath interface, and
	 * the single body-less method for one this file declares. A raw generic interface gives the
	 * erasure of that method's types (JLS 9.9), unknown where one is a type variable
	 * ({@link #erasedMemberKey}). Null when {@code key} is null or names no interface with exactly
	 * one.
	 *
	 * <p>A same-file interface is read at its own declarations alone, so one that inherits the method
	 * it leaves abstract proves nothing.
	 */
	@CheckReturnValue
	@Nullable
	private ExactMethod samOf(@Nullable String key) {
		// an array declares no method of its own, and base() drops the dimensions along with the type
		// arguments, so without this an array-typed position would read its element type's method
		if (key == null || key.endsWith("[]"))
			return null;

		final var base = base(key);
		final var body = base.startsWith("#") ? declarations.get(base) : null;
		if (body == null) {
			if (base.startsWith("#") || base.startsWith("'") || UNKNOWN_TYPE_KEY.equals(base)
					|| PRIMITIVES.contains(base))
				return null;

			final var sam = ReflectionUtil.exactSam(base, arguments(key));
			return sam == null || arguments(key) != null || !isGeneric(base) ? sam : readAs(sam, Reading.RAW);
		}

		if (body.getParent().getType() != TokenTypes.INTERFACE_DEF)
			return null;

		DetailAST abstractMethod = null;
		for (var member = body.getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() != TokenTypes.METHOD_DEF || member.findFirstToken(TokenTypes.SLIST) != null)
				continue;
			if (abstractMethod != null)
				return null;

			abstractMethod = member;
		}
		if (abstractMethod == null)
			return null;

		final var level = receiverLevel(body, arguments(key));
		return readAs(exactMethod(abstractMethod, level.bindings()), level.reading());
	}

	/**
	 * What the simple name {@code name} denotes as a type at {@code scope} ahead of the imports
	 * (JLS 6.4.1), walking outwards: a type parameter, a type a block, a body or the file declares,
	 * or a member type a body inherits, from this file or the classpath alike, a record's own
	 * declared or inherited ones included in its header (JLS 6.3). Null when nothing in scope
	 * declares one, and unknown when a supertype on the way cannot be read, since it may.
	 */
	@CheckReturnValue
	@Nullable
	private String scopedName(@Nonnull String name, @Nonnull DetailAST scope) {
		return scopedName(name, scope, false);
	}

	/**
	 * {@link #scopedName(String, DetailAST)}, where with {@code unreadPassesNothing} a supertype that
	 * cannot be read is taken to pass down no member type of the name
	 * ({@link #inheritedMemberType}).
	 */
	@CheckReturnValue
	@Nullable
	private String scopedName(@Nonnull String name, @Nonnull DetailAST scope, boolean unreadPassesNothing) {
		final var declaredInFile = fileDeclares(scope, name);
		for (DetailAST frame = scope, inner = null; frame != null; inner = frame, frame = frame.getParent()) {
			// a record's member types are in scope in its header too (JLS 6.3), ahead of its type parameters
			if (frame.getType() == TokenTypes.RECORD_DEF
					&& inner == frame.findFirstToken(TokenTypes.RECORD_COMPONENTS)) {
				final var member = memberTypeOf(
						frame.findFirstToken(TokenTypes.OBJBLOCK), name, declaredInFile, unreadPassesNothing
				);
				if (member != null)
					return member;
			}

			final var parameters = declaredInFile ? frame.findFirstToken(TokenTypes.TYPE_PARAMETERS) : null;
			for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
				final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
						? parameter.findFirstToken(TokenTypes.IDENT)
						: null;
				if (ident != null && name.equals(ident.getText()))
					return position("'", ident);
			}

			final var type = frame.getType();
			final var found = switch (type) {
				case TokenTypes.COMPILATION_UNIT, TokenTypes.SLIST -> {
					final var declared = declaredInFile
							? declaredMemberType(frame, name, type == TokenTypes.SLIST ? inner : null)
							: null;
					yield declared == null ? null : position("#", declared);
				}
				case TokenTypes.OBJBLOCK -> memberTypeOf(frame, name, declaredInFile, unreadPassesNothing);
				default -> null;
			};
			if (found != null)
				return found;
		}
		return null;
	}

	/** The type of {@code this} in the body {@code body}: its own type parameters as its arguments. */
	@CheckReturnValue
	@Nonnull
	private String selfKey(@Nonnull DetailAST body) {
		final var self = position("#", body);
		final var parameters = typeParameterTokens(body);
		return parameters.isEmpty() ? self : self + "<" + String.join(",", parameters) + ">";
	}

	/**
	 * Whether something in scope at {@code at} takes the simple type name {@code name} ahead of the
	 * imports and {@code java.lang} (JLS 6.4.1): a type parameter, a type a block, a body or the file
	 * declares, or a member type a body inherits ({@link #scopedName}), or a member type a static
	 * import brings in ({@link VariableScope#staticImportMayBindType}), which a single one does ahead
	 * of the on-demand imports and {@code java.lang}, and an on-demand one leaves the name ambiguous
	 * beside them. A supertype that cannot be read is taken to pass none down: the names asked here
	 * are the JDK's, which a class the checks cannot load (an Android or same-project base class) is
	 * taken not to reuse for a member type.
	 */
	@CheckReturnValue
	boolean shadowsImportedTypeName(@Nonnull String name, @Nonnull DetailAST at) {
		return scopedName(name, at, true) != null || staticImportsOf(at).staticImportMayBindType(name);
	}

	/** The key of the type a {@code TYPE} node writes, spelled as written ({@link #typeKey(DetailAST, boolean)}). */
	@CheckReturnValue
	@Nullable
	String spelling(@Nonnull DetailAST type) {
		return typeKey(type, true);
	}

	@CheckReturnValue
	@Nonnull
	private VariableScope staticImportsOf(@Nonnull DetailAST at) {
		var root = at;
		while (root.getParent() != null)
			root = root.getParent();
		return staticImportScopes.computeIfAbsent(root, file -> new VariableScope(file, packageName, resolver));
	}

	/**
	 * The level a walk reads the same-file supertype whose body is {@code superBody} at, written as
	 * {@code supertype} on the type {@code level} reads and keyed {@code bound} there (null where it
	 * has no key): its type parameters bound to the written arguments where it reads as written, and
	 * otherwise unknown ({@link #erasedBindings}).
	 */
	@CheckReturnValue
	@Nonnull
	private Level superLevel(
			@Nonnull Level level, @Nonnull Supertype supertype, @Nullable String bound, @Nonnull DetailAST superBody
	) {
		final var reading = readingOf(level, supertype, position("#", superBody));
		final var bindings = reading == Reading.WRITTEN && bound != null
				? bindings(superBody, arguments(bound))
				: erasedBindings(superBody);
		return new Level(superBody, bindings, level.depth() + 1, reading);
	}

	/**
	 * The type arguments the classpath interface or class {@code supertypeFqcn} takes among the
	 * supertypes of the type {@code key} names, read through its type arguments: on a same-file type,
	 * through each level of its hierarchy as written; on a classpath one, by reflection
	 * ({@link ReflectionUtil#supertypeArguments}). A type variable is read as its bound. Null where
	 * the way to {@code supertypeFqcn} is raw or may be ({@link Reading}), or none is found. In
	 * compiling code every way to it gives the same arguments (JLS 8.1.5), so the first found
	 * answers, and a supertype nothing resolves cannot contradict it.
	 */
	@CheckReturnValue
	@Nullable
	private List<String> supertypeArguments(@Nonnull String key, @Nonnull String supertypeFqcn) {
		final var receiver = throughBounds(key);
		if (receiver == null)
			return null;

		final var base = base(receiver);
		final var body = base.startsWith("#") ? declarations.get(base) : null;
		if (body == null)
			return ReflectionUtil.supertypeArguments(base, arguments(receiver), supertypeFqcn);

		final var visited = new HashSet<DetailAST>();
		final var pending = new ArrayDeque<Level>();
		pending.add(receiverLevel(body, arguments(receiver)));
		while (!pending.isEmpty()) {
			final var level = pending.poll();
			if (!visited.add(level.body()))
				continue;

			for (var supertype : supertypes(level.body())) {
				final var bound = supertype.key() == null ? null : substitute(supertype.key(), level.bindings());
				final var superBase = bound == null ? supertype.base() : base(bound);
				final var superBody = superBase.startsWith("#") ? declarations.get(superBase) : null;
				if (superBody != null)
					pending.add(superLevel(level, supertype, bound, superBody));
				else if (ReflectionUtil.acceptsValueOfType(supertypeFqcn, superBase)) {
					return readingOf(level, supertype, superBase) == Reading.WRITTEN
							? ReflectionUtil.supertypeArguments(
									superBase, classpathArguments(bound, superBase, Reading.WRITTEN), supertypeFqcn
							)
							: null;
				}
			}
		}
		return null;
	}

	/**
	 * {@link #supertypeArguments} for the type {@code expression} evaluates to ({@link #keyOf}), or
	 * null when that type is not proven.
	 */
	@CheckReturnValue
	@Nullable
	List<String> supertypeArgumentsOf(@Nonnull DetailAST expression, @Nonnull String supertypeFqcn) {
		final var key = keyOf(expression);
		return key == null ? null : supertypeArguments(key, supertypeFqcn);
	}

	/**
	 * The direct supertypes of the type whose body is {@code body}, each written with the type
	 * arguments its declaration gives it: the extends and implements clauses, the type an anonymous
	 * class's {@code new} names, the enum an enum constant's body extends, and the implicit
	 * {@code Object}, {@code Enum} or {@code Record}. An interface lists {@code Object} too, whose
	 * public methods it has (JLS 9.2).
	 */
	@CheckReturnValue
	@Nonnull
	private List<Supertype> supertypes(@Nonnull DetailAST body) {
		final var cached = supertypesByBody.get(body);
		if (cached != null)
			return cached;

		final var cutsBefore = cuts;
		final var supertypes = supertypesAsWritten(body);
		if (cuts == cutsBefore)
			supertypesByBody.put(body, supertypes);
		return supertypes;
	}

	@CheckReturnValue
	@Nonnull
	private List<Supertype> supertypesAsWritten(@Nonnull DetailAST body) {
		final var owner = body.getParent();
		final var supertypes = new ArrayList<Supertype>();
		switch (owner.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> {
				final var enumBody = owner.getParent();
				supertypes.add(Supertype.of(enumBody == null ? null : selfKey(enumBody)));
				return supertypes;
			}
			case TokenTypes.ENUM_DEF -> supertypes.add(Supertype.of("java.lang.Enum<" + position("#", body) + ">"));
			case TokenTypes.LITERAL_NEW -> {
				var name = owner.getFirstChild();
				while (name != null && name.getType() != TokenTypes.IDENT && name.getType() != TokenTypes.DOT)
					name = name.getNextSibling();
				supertypes.add(name == null
						? Supertype.of(null)
						: writtenSupertype(
								name,
								name.getType() == TokenTypes.IDENT ? AstQuery.findNewClassTypeArguments(owner) : null
						)
				);
				supertypes.add(Supertype.of(OBJECT_FQCN));
				return supertypes;
			}
			case TokenTypes.RECORD_DEF -> supertypes.add(Supertype.of("java.lang.Record"));
			default -> {
				if (owner.getType() == TokenTypes.INTERFACE_DEF
						|| owner.findFirstToken(TokenTypes.EXTENDS_CLAUSE) == null)
					supertypes.add(Supertype.of(OBJECT_FQCN));
			}
		}

		for (var clause = owner.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
			if (clause.getType() != TokenTypes.EXTENDS_CLAUSE && clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
				continue;

			for (var name = clause.getFirstChild(); name != null; name = name.getNextSibling()) {
				if (name.getType() != TokenTypes.IDENT && name.getType() != TokenTypes.DOT)
					continue;
				final var arguments = name.getNextSibling();
				supertypes.add(
						writtenSupertype(
								name,
								arguments != null && arguments.getType() == TokenTypes.TYPE_ARGUMENTS ? arguments : null
						)
				);
			}
		}
		return supertypes;
	}

	/**
	 * The type of the position {@code functional} sits in, functional interface or not.
	 */
	@CheckReturnValue
	@Nullable
	private String targetTypeKey(@Nonnull DetailAST functional) {
		final var parent = functional.getParent();
		if (parent == null)
			return null;

		return switch (parent.getType()) {
			case TokenTypes.ARRAY_INIT -> {
				final var array = targetTypeKey(parent);
				yield array == null || !array.endsWith("[]") ? null : array.substring(0, array.length() - 2);
			}
			case TokenTypes.ASSIGN -> {
				final var declarator = parent.getParent();
				if (declarator != null && declarator.getType() == TokenTypes.VARIABLE_DEF)
					yield typeKey(declarator.findFirstToken(TokenTypes.TYPE));

				final var assigned = parent.getFirstChild();
				yield assigned == functional ? null : keyOf(assigned);
			}
			case TokenTypes.ELIST -> argumentTargetKey(parent, functional);
			case TokenTypes.EXPR, TokenTypes.QUESTION -> targetTypeKey(parent);
			case TokenTypes.LAMBDA -> lambdaReturnKey(parent);
			case TokenTypes.LITERAL_RETURN -> returnedTypeKey(parent);
			case TokenTypes.TYPECAST -> castKey(parent);
			default -> null;
		};
	}

	/**
	 * The type of {@code self}, a {@code this}, inside an enum constant's body: the constant's own
	 * class, a subclass of the enum that no declaration can name. Anywhere else nothing here proves
	 * it, so null.
	 */
	@CheckReturnValue
	@Nullable
	private String thisKey(@Nonnull DetailAST self) {
		final var body = enclosingBody(self);
		return body == null || body.getParent().getType() != TokenTypes.ENUM_CONSTANT_DEF ? null : selfKey(body);
	}

	/**
	 * {@code key}, or where it names a type variable, the bound its members are read off
	 * ({@link #typeVariableBound}), followed through as many type variables as lead on. Null where a
	 * bound is not one type, or the bounds lead back to a variable already passed.
	 */
	@CheckReturnValue
	@Nullable
	private String throughBounds(@Nonnull String key) {
		var receiver = key;
		final var seen = new HashSet<String>();
		while (base(receiver).startsWith("'")) {
			if (!seen.add(receiver))
				return null;

			receiver = typeVariableBound(base(receiver));
			if (receiver == null)
				return null;
		}
		return receiver;
	}

	/** The key of the type a {@code TYPE} or {@code TYPE_ARGUMENT} node writes, resolved where it is written. */
	@CheckReturnValue
	@Nullable
	String typeKey(@Nonnull DetailAST type) {
		return typeKey(type, false);
	}

	/**
	 * The key of the type a {@code TYPE} or {@code TYPE_ARGUMENT} node writes, its names resolved
	 * where they are written or, with {@code spelled}, as written. Annotations name no type, and a
	 * wildcard is unknown. A multi-catch parameter's union of types is of the least upper bound of
	 * its alternatives (JLS 14.20), which {@link #unionKey} resolves; written, it spells no one type.
	 */
	@CheckReturnValue
	@Nullable
	private String typeKey(@Nonnull DetailAST type, boolean spelled) {
		DetailAST name = null;
		DetailAST arguments = null;
		var dimensions = 0;
		for (var child = type.getFirstChild(); child != null; child = child.getNextSibling()) {
			switch (child.getType()) {
				case TokenTypes.ANNOTATION, TokenTypes.ANNOTATIONS, TokenTypes.BLOCK_COMMENT_BEGIN,
				     TokenTypes.SINGLE_LINE_COMMENT -> {
				}
				case TokenTypes.ARRAY_DECLARATOR -> ++dimensions;
				case TokenTypes.BOR -> {
					return spelled ? null : unionKey(type);
				}
				case TokenTypes.TYPE_ARGUMENTS -> arguments = child;
				case TokenTypes.WILDCARD_TYPE -> {
					return UNKNOWN_TYPE_KEY;
				}
				default -> {
					if (name == null)
						name = child;
				}
			}
		}
		if (name == null)
			return null;

		final var element = nameKey(name, arguments, spelled);
		return element == null ? null : element + "[]".repeat(dimensions);
	}

	/**
	 * The key of the type {@code qualifier}, written before a member at {@code at}, names, or null
	 * when it names none: a variable obscures it, or it reads as a value ({@link #qualifier}).
	 */
	@CheckReturnValue
	@Nullable
	String typeNamedBy(@Nonnull DetailAST qualifier, @Nonnull DetailAST at) {
		final var named = qualifier(qualifier, at);
		return named == null || !named.isType() ? null : named.key();
	}

	@CheckReturnValue
	@Nonnull
	private List<String> typeParameterTokens(@Nonnull DetailAST body) {
		final var parameters = body.getParent().findFirstToken(TokenTypes.TYPE_PARAMETERS);
		final var tokens = new ArrayList<String>();
		for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
			final var ident = parameter.getType() == TokenTypes.TYPE_PARAMETER
					? parameter.findFirstToken(TokenTypes.IDENT)
					: null;
			if (ident != null)
				tokens.add(position("'", ident));
		}
		return tokens;
	}

	/**
	 * The type a type variable's members are read off: its bound, or {@code Object} when it has
	 * none. Null for an intersection of bounds, whose members no one key carries.
	 */
	@CheckReturnValue
	@Nullable
	private String typeVariableBound(@Nonnull String token) {
		final var ident = declarations.get(token);
		final var bounds = ident == null ? null : ident.getParent().findFirstToken(TokenTypes.TYPE_UPPER_BOUNDS);
		if (bounds == null)
			return ident == null ? null : OBJECT_FQCN;
		if (bounds.findFirstToken(TokenTypes.TYPE_EXTENSION_AND) != null)
			return null;

		var name = bounds.getFirstChild();
		while (name != null && name.getType() != TokenTypes.IDENT && name.getType() != TokenTypes.DOT)
			name = name.getNextSibling();
		if (name == null)
			return null;

		final var arguments = name.getNextSibling();
		return nameKey(
				name, arguments != null && arguments.getType() == TokenTypes.TYPE_ARGUMENTS ? arguments : null, false
		);
	}

	/**
	 * The least upper bound of the alternatives the multi-catch {@code type} writes, where it is one
	 * class ({@link ReflectionUtil#leastUpperBound}). Null when an alternative is declared in this
	 * file or does not resolve, since only the classpath's hierarchies are read here.
	 */
	@CheckReturnValue
	@Nullable
	private String unionKey(@Nonnull DetailAST type) {
		final var alternatives = new ArrayList<String>();
		for (var child = type.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.IDENT && child.getType() != TokenTypes.DOT)
				continue;
			final var key = nameKey(child, null, false);
			if (key == null || !isExact(key) || key.startsWith("#") || key.startsWith("'"))
				return null;
			alternatives.add(key);
		}
		return ReflectionUtil.leastUpperBound(alternatives);
	}

	/**
	 * Whether {@code name}, which resolves to {@code key}, writes an inner class of a generic class
	 * ({@link #namesInnerClassOfGeneric}) without the enclosing instance's type arguments. Only a
	 * simple name written inside the body of the class declaring it reads as that body's own
	 * instance ({@code Inner} inside {@code Outer<T>} is {@code Outer<T>.Inner}), and only where no
	 * class in between inherits it otherwise ({@link #inheritsDeclaringClassOtherwise}). A qualified
	 * name ({@code Outer.Inner}) is raw (JLS 4.8), and an imported, inherited or classpath one is
	 * raw or takes arguments from a supertype, which the key cannot carry either.
	 */
	@CheckReturnValue
	private boolean writesRaw(@Nonnull DetailAST name, @Nonnull String key) {
		if (!namesInnerClassOfGeneric(key))
			return false;

		final var body = declarations.get(key);
		if (body == null || name.getType() != TokenTypes.IDENT)
			return true;

		final var declaring = body.getParent().getParent();
		if (!encloses(declaring, name))
			return true;
		for (var between = enclosingBody(name); between != null && between != declaring; between = enclosingBody(between)) {
			if (inheritsDeclaringClassOtherwise(between, declaring))
				return true;
		}
		return false;
	}

	/**
	 * The supertype the class or interface name {@code name} writes with {@code typeArguments}: its
	 * key ({@link #nameKey}), and failing one, the class the name resolves to with every argument
	 * erased. It reads raw (JLS 4.8) where a generic class is written without arguments, or an inner
	 * class of one is written as a member of that generic class ({@code Outer.Inner}). A simple name
	 * of such an inner class that does not read as its declaring instance ({@link #writesRaw}) may be
	 * raw, as an imported one is, or take arguments from a supertype, as an inherited one does, so
	 * its reading is {@link Reading#EITHER}.
	 */
	@CheckReturnValue
	@Nonnull
	private Supertype writtenSupertype(@Nonnull DetailAST name, @Nullable DetailAST typeArguments) {
		final var key = nameKey(name, typeArguments, false);
		if (key != null && !UNKNOWN_TYPE_KEY.equals(base(key))) {
			return new Supertype(
					key, base(key), arguments(key) == null && isGeneric(base(key)) ? Reading.RAW : Reading.WRITTEN
			);
		}

		final var erased = resolvedName(AstText.typeName(name), name);
		if (erased == null)
			return Supertype.of(null);
		if (!UNKNOWN_TYPE_KEY.equals(key))
			return new Supertype(null, erased, Reading.WRITTEN);
		if (name.getType() != TokenTypes.DOT)
			return new Supertype(null, erased, Reading.EITHER);

		// Outer<String>.Inner writes its qualifier's arguments between the two names
		final var qualifierArguments = name.findFirstToken(TokenTypes.TYPE_ARGUMENTS);
		if (qualifierArguments != null && qualifierArguments.getNextSibling() != null)
			return new Supertype(null, erased, Reading.WRITTEN);

		final var qualifier = AstText.typeName(name.getFirstChild());
		final var outer = qualifier == null ? null : resolvedName(qualifier, name);
		return new Supertype(null, erased, outer != null && isGeneric(outer) ? Reading.RAW : Reading.EITHER);
	}
}