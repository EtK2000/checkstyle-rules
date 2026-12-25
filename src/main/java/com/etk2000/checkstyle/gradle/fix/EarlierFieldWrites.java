package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.FieldInitializers;
import com.etk2000.checkstyle.JavaStringLiterals;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.format.SpanReformat;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Whether code that runs before a field's own initializer may write the field, so that dropping an
 * initializer to the type's default would keep that earlier value instead of resetting it. Only
 * code in the same file is read; whatever it cannot see counts as a possible write when it can
 * reach the field.
 *
 * <p>The code that runs first is the same-kind code above the field in its class body: the
 * initializer blocks and field initializers (earlier declarators of the field's own statement
 * among them), for a static field in an enum, the enum's constants, for a static field, the
 * static initialization of the same-file types its class extends or implements, and for an
 * instance field, the construction of its class's same-file superclass. A write is an assignment,
 * compound assignment, increment or decrement of the field's name: bare and not shadowed, or
 * through {@code this}, {@code Outer.this}, the class's own name, or any qualifier that is not
 * provably another object ({@code super} or {@code Outer.super} in the field's own class body, or
 * a file-declared type that is not the field's class and extends nothing). That code reaches more
 * code: a call reaches every same-file method of the name, a {@code new} of a same-file class its
 * constructors, instance initializers and instance methods (and its superclass, when declared in
 * the file), a reference to another same-file type its static initialization (its same-file
 * supertypes' first), a lambda, method reference or anonymous class its own body, and a for-each
 * loop, a resource, and a {@code +} or {@code +=} with an operand that is not a literal (which may
 * be a string concatenation calling that operand's {@code toString}) the methods they call
 * implicitly.
 *
 * <p>A call also leaves the file unless the file shows where it goes: a bare or {@code this.}
 * call whose class, and every type that one extends or implements, is in the file and declares
 * the method, or a call through such a type's name. Reading a member through a name the file
 * declares neither as a type nor as a variable leaves the file too, since it may initialize a
 * class outside it.
 *
 * <p>The field may be written early when the reached code writes it; when it calls an overridable
 * method of the file (non-private, non-static, non-final, in a class that may be extended) and
 * the field is not private, since an override may write it; when it calls code outside the file
 * and either {@code this} escapes (as a value, through an inherited method, or into an external
 * superclass constructor of the field's class) or the field is a non-private static one; for a
 * private field, when it calls an overridable method or, for a static one, code outside the file,
 * and a way code outside the file can enter the file (a non-private method or constructor of any
 * of its types, or a type's class initialization) writes it; and, for an instance field of a
 * class with a supertype other than {@code Object} (an anonymous class and an enum always have
 * one), when a method of the class that can override one (non-private and non-static, final or
 * not, an enum constant's own methods included) writes it, since the superclass constructor may
 * call it before the field's initializer runs. A file where a unicode escape continues a name
 * always counts, since checkstyle's lexer splits that name and the tree no longer shows the code.
 */
final class EarlierFieldWrites {
	private static final List<String> FOR_EACH_CALLS = List.of("hasNext", "iterator", "next");
	/** Operands other than nested concatenations that a concatenation does not call a {@code toString} of the file's on: literals and parentheses. */
	private static final Set<Integer> NON_OBJECT_OPERANDS = Set.of(
			TokenTypes.CHAR_LITERAL,
			TokenTypes.LITERAL_FALSE,
			TokenTypes.LITERAL_NULL,
			TokenTypes.LITERAL_TRUE,
			TokenTypes.LPAREN,
			TokenTypes.NUM_DOUBLE,
			TokenTypes.NUM_FLOAT,
			TokenTypes.NUM_INT,
			TokenTypes.NUM_LONG,
			TokenTypes.RPAREN,
			TokenTypes.STRING_LITERAL,
			TokenTypes.TEXT_BLOCK_LITERAL_BEGIN
	);
	/** Parents under which a name chain is a type, a callee or a part of a longer chain rather than a member it reads. */
	private static final Set<Integer> NON_READ_PARENTS = Set.of(
			TokenTypes.ANNOTATION,
			TokenTypes.ARRAY_DECLARATOR,
			TokenTypes.DOT,
			TokenTypes.EXTENDS_CLAUSE,
			TokenTypes.IMPLEMENTS_CLAUSE,
			TokenTypes.LITERAL_NEW,
			TokenTypes.LITERAL_THROWS,
			TokenTypes.METHOD_CALL,
			TokenTypes.METHOD_REF,
			TokenTypes.PERMITS_CLAUSE,
			TokenTypes.RECORD_PATTERN_DEF,
			TokenTypes.TYPE,
			TokenTypes.TYPE_ARGUMENT,
			TokenTypes.TYPE_EXTENSION_AND,
			TokenTypes.TYPE_LOWER_BOUNDS,
			TokenTypes.TYPE_UPPER_BOUNDS
	);
	private static final String CLOSE = "close", OBJECT = "Object", TO_STRING = "toString";

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> constantBodies(@Nonnull DetailAST enumDef) {
		final var bodies = new ArrayList<DetailAST>();
		for (var member = enumDef.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			final var constantBody = member.getType() == TokenTypes.ENUM_CONSTANT_DEF
					? member.findFirstToken(TokenTypes.OBJBLOCK)
					: null;
			if (constantBody != null)
				bodies.add(constantBody);
		}
		return bodies;
	}

	/**
	 * The class body {@code node} is in: a type declaration, an anonymous class, an enum constant's
	 * body, or null outside every type.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST enclosingType(@Nonnull DetailAST node) {
		for (var child = node; child.getParent() != null; child = child.getParent()) {
			if (child.getType() == TokenTypes.OBJBLOCK)
				return child.getParent();
		}
		return null;
	}

	/**
	 * True when {@code thisNode} is used as a value ({@code f(this)}, {@code x = Outer.this}) rather
	 * than to select a member or a method ({@code this.x}, {@code Outer.this::m}).
	 */
	@CheckReturnValue
	private static boolean escapes(@Nonnull DetailAST thisNode) {
		final var qualified = thisNode.getParent().getType() == TokenTypes.DOT
				&& thisNode.getParent().getLastChild() == thisNode;
		final var parent = (qualified ? thisNode.getParent() : thisNode).getParent();
		return parent.getType() != TokenTypes.DOT && parent.getType() != TokenTypes.METHOD_REF;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST firstName(@Nonnull DetailAST name) {
		var first = name;
		while (first.getType() == TokenTypes.DOT)
			first = first.getFirstChild();
		return first;
	}

	@CheckReturnValue
	private static boolean isNameChain(@Nonnull DetailAST node) {
		if (node.getType() == TokenTypes.IDENT)
			return true;
		return node.getType() == TokenTypes.DOT && node.getChildCount() == 2 && isNameChain(node.getFirstChild())
				&& node.getLastChild().getType() == TokenTypes.IDENT;
	}

	@CheckReturnValue
	private static boolean isOverridable(@Nonnull DetailAST method) {
		if (AstQuery.hasModifier(method, TokenTypes.LITERAL_PRIVATE)
				|| AstQuery.hasModifier(method, TokenTypes.LITERAL_STATIC)
				|| AstQuery.hasModifier(method, TokenTypes.FINAL))
			return false;
		final var type = method.getParent().getParent();
		return switch (type.getType()) {
			case TokenTypes.CLASS_DEF -> !AstQuery.hasModifier(type, TokenTypes.FINAL);
			case TokenTypes.ENUM_DEF -> !constantBodies(type).isEmpty();
			case TokenTypes.INTERFACE_DEF -> true;
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isThisOrSuper(@Nonnull DetailAST node) {
		final var keyword = node.getType() == TokenTypes.DOT ? node.getLastChild().getType() : node.getType();
		return keyword == TokenTypes.LITERAL_THIS || keyword == TokenTypes.LITERAL_SUPER;
	}

	/** The last identifier of a type or member name ({@code Base}, {@code Outer.Base<T>}), or null when there is none. */
	@CheckReturnValue
	@Nullable
	private static DetailAST lastIdent(@Nonnull DetailAST name) {
		if (name.getType() == TokenTypes.IDENT)
			return name;
		if (name.getType() != TokenTypes.DOT)
			return null;
		for (var child = name.getLastChild(); child != null; child = child.getPreviousSibling()) {
			if (child.getType() == TokenTypes.IDENT)
				return child;
		}
		return null;
	}

	/**
	 * Whether code that may run before {@code declarator}'s initializer (a field of the file
	 * {@code lines} parses to {@code root}) may write the field.
	 */
	@CheckReturnValue
	static boolean mayBeWrittenEarlier(
			@Nonnull List<String> lines, @Nonnull DetailAST root, @Nonnull DetailAST declarator
	) {
		final var scan = new EarlierFieldWrites(lines, root, declarator);
		return scan.escapeSplitsName || scan.earlierCodeMayWrite() || scan.overriderMayWrite();
	}

	/**
	 * True when {@code expression}, a {@code +} chain or a single operand added with {@code +} or
	 * {@code +=}, holds an operand that is not a literal, whose {@code toString} a string
	 * concatenation calls. Operand types are not resolved, so a chain with no string literal counts
	 * too: any name in it may be a {@code String}.
	 */
	@CheckReturnValue
	private static boolean mayCallToString(@Nonnull DetailAST expression) {
		final var operands = new ArrayDeque<DetailAST>();
		operands.push(expression);
		while (!operands.isEmpty()) {
			final var operand = operands.pop();
			if (operand.getType() == TokenTypes.PLUS) {
				for (var child = operand.getFirstChild(); child != null; child = child.getNextSibling())
					operands.push(child);
			}
			else if (!NON_OBJECT_OPERANDS.contains(operand.getType()))
				return true;
		}
		return false;
	}

	/**
	 * The name of the class {@code type} extends ({@code Base} in {@code class T extends Base} and in
	 * {@code new Base() {}}), or null when it names none.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST superclassName(@Nonnull DetailAST type) {
		return switch (type.getType()) {
			case TokenTypes.CLASS_DEF -> {
				final var extendsClause = type.findFirstToken(TokenTypes.EXTENDS_CLAUSE);
				yield extendsClause == null ? null : typeName(extendsClause);
			}
			case TokenTypes.LITERAL_NEW -> typeName(type);
			default -> null;
		};
	}

	/**
	 * The type name among {@code node}'s children, past any type arguments or annotations before it
	 * ({@code Probe} in {@code new <T>Probe()}, {@code Base} in {@code extends @A Base}), or null when
	 * there is none.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST typeName(@Nonnull DetailAST node) {
		for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IDENT || child.getType() == TokenTypes.DOT)
				return child;
		}
		return null;
	}

	private final Deque<DetailAST> pending = new ArrayDeque<>();
	/** Memoized {@link #supertypesInFile} answers. */
	private final Map<DetailAST, Boolean> inFile = new IdentityHashMap<>();
	private final Map<String, List<DetailAST>> methods = new HashMap<>(), types = new HashMap<>();
	private final Set<DetailAST> constructed = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<DetailAST> initialized = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<DetailAST> scanned = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<String> variables = new HashSet<>();
	private final boolean isPrivate, isStatic;
	private final DetailAST body, declarator, owner;
	private final List<String> lines;
	private final String name;
	private boolean callsExternal, callsOverridable, escapeSplitsName, thisEscapes, writes;

	private EarlierFieldWrites(@Nonnull List<String> lines, @Nonnull DetailAST root, @Nonnull DetailAST declarator) {
		body = declarator.getParent();
		this.declarator = declarator;
		isPrivate = AstQuery.hasModifier(declarator, TokenTypes.LITERAL_PRIVATE);
		isStatic = AstQuery.hasModifier(declarator, TokenTypes.LITERAL_STATIC);
		this.lines = lines;
		name = nameOf(declarator.findFirstToken(TokenTypes.IDENT));
		owner = body.getParent();
		index(root);
	}

	/**
	 * Follows the call {@code site} makes of the method {@code ident} names on {@code receiver} (null
	 * for a bare call) to every same-file method of that name, and also out of the file unless the
	 * receiver provably looks the method up in the file. A call out of the file on the instance
	 * ({@code m()}, {@code this.m()}, {@code super.m()}) hands that method the instance.
	 */
	private void call(@Nullable DetailAST receiver, @Nullable DetailAST ident, @Nonnull DetailAST site) {
		final var method = ident == null ? null : nameOf(ident);
		if (method == null || !follow(method) || !resolvesInFile(receiver, site, method)) {
			callsExternal = true;
			thisEscapes |= receiver == null || isThisOrSuper(receiver);
		}
	}

	private void construct(@Nonnull DetailAST type) {
		if (!constructed.add(type))
			return;
		initialize(type);
		enqueueInstanceInitialization(type);
		for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			switch (member.getType()) {
				case TokenTypes.COMPACT_CTOR_DEF, TokenTypes.CTOR_DEF -> enqueue(member);
				case TokenTypes.METHOD_DEF -> {
					if (!AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC))
						enqueue(member);
				}
				default -> {
				}
			}
		}
		if (type.getType() == TokenTypes.ENUM_DEF)
			constructExternal(type);
		else if (type.getType() == TokenTypes.CLASS_DEF && type.findFirstToken(TokenTypes.EXTENDS_CLAUSE) != null)
			instantiate(superclassName(type), type);
	}

	/**
	 * Follows constructing a class outside the file: with {@code new}, when {@code subclass} is null,
	 * or as the superclass of {@code subclass}, which hands it the instance under construction.
	 */
	private void constructExternal(@Nullable DetailAST subclass) {
		callsExternal = true;
		thisEscapes |= subclass == owner;
	}

	/**
	 * True when a unicode escape continues the name {@code ident} starts, which checkstyle's lexer
	 * splits into separate tokens, so the tree no longer shows what the code writes.
	 */
	@CheckReturnValue
	private boolean continuesWithEscape(@Nonnull DetailAST ident) {
		final var start = SpanReformat.charColumn(lines, ident);
		if (start < 0)
			return false;
		final var line = lines.get(ident.getLineNo() - 1);
		final var end = start + ident.getText().length();
		return end < line.length() && line.charAt(end) == '\\';
	}

	/**
	 * The same-file types {@code typeName} names by its simple name, or null when it names none of
	 * them.
	 */
	@CheckReturnValue
	@Nullable
	private List<DetailAST> declaredTypes(@Nullable DetailAST typeName) {
		final var ident = typeName == null ? null : lastIdent(typeName);
		return ident == null ? null : types.get(nameOf(ident));
	}

	/**
	 * Whether {@code type}, or a type it extends or implements, declares a method named
	 * {@code method}. Only asked of a type whose supertypes are all in the file.
	 */
	@CheckReturnValue
	private boolean declares(@Nonnull DetailAST type, @Nonnull String method) {
		for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.METHOD_DEF
					&& method.equals(nameOf(member.findFirstToken(TokenTypes.IDENT))))
				return true;
		}
		final var supertypes = directSupertypes(type);
		return supertypes != null && supertypes.stream().anyMatch(supertype -> declares(supertype, method));
	}

	/**
	 * The same-file types {@code type} directly extends or implements, or null when one of them is
	 * outside the file. {@code Object}, and the {@code Enum} and {@code Record} an enum and a record
	 * implicitly extend, call no method of the file, so they are left out instead.
	 */
	@CheckReturnValue
	@Nullable
	private List<DetailAST> directSupertypes(@Nonnull DetailAST type) {
		final var names = new ArrayList<DetailAST>();
		switch (type.getType()) {
			case TokenTypes.ENUM_CONSTANT_DEF -> names.add(
					type.getParent().getParent().findFirstToken(TokenTypes.IDENT)
			);
			case TokenTypes.LITERAL_NEW -> names.add(typeName(type));
			default -> {
				for (var clause = type.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
					if (clause.getType() != TokenTypes.EXTENDS_CLAUSE
							&& clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
						continue;
					for (var supertype = clause.getFirstChild(); supertype != null; supertype = supertype.getNextSibling()) {
						if (supertype.getType() == TokenTypes.IDENT || supertype.getType() == TokenTypes.DOT)
							names.add(supertype);
					}
				}
			}
		}
		final var supertypes = new ArrayList<DetailAST>();
		for (var name : names) {
			final var ident = name == null ? null : lastIdent(name);
			if (ident != null && OBJECT.equals(nameOf(ident)))
				continue;
			final var declared = declaredTypes(name);
			if (declared == null)
				return null;
			supertypes.addAll(declared);
		}
		return supertypes;
	}

	private void drain() {
		while (!pending.isEmpty()) {
			final var root = pending.pop();
			final var shadowed = FieldInitializers.nonReads(root);
			final var nodes = new ArrayDeque<DetailAST>();
			nodes.push(root);
			while (!nodes.isEmpty()) {
				final var node = nodes.pop();
				inspect(node, shadowed);
				for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
					if (!scanned.contains(child))
						nodes.push(child);
				}
			}
		}
	}

	@CheckReturnValue
	private boolean earlierCodeMayWrite() {
		for (var member = body.getFirstChild(); member != declarator; member = member.getNextSibling()) {
			switch (member.getType()) {
				case TokenTypes.ENUM_CONSTANT_DEF -> {
					if (isStatic) {
						enqueue(member);
						construct(owner);
					}
				}
				case TokenTypes.INSTANCE_INIT -> {
					if (!isStatic)
						enqueue(member);
				}
				case TokenTypes.STATIC_INIT -> {
					if (isStatic)
						enqueue(member);
				}
				case TokenTypes.VARIABLE_DEF -> {
					if (AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC) == isStatic)
						enqueueInitializer(member);
				}
				default -> {
				}
			}
		}
		if (isStatic)
			initialize(owner);
		else {
			final var superclasses = declaredTypes(superclassName(owner));
			if (superclasses != null)
				superclasses.forEach(this::construct);
		}
		drain();
		if (writes || callsOverridable && !isPrivate || callsExternal && (thisEscapes || isStatic && !isPrivate))
			return true;
		// code that cannot name a private field can still reach the file's code that writes it
		if (!callsOverridable && !(callsExternal && isStatic))
			return false;
		enqueueEntryPoints();
		drain();
		return writes;
	}

	private void enqueue(@Nonnull DetailAST node) {
		if (scanned.add(node))
			pending.push(node);
	}

	/**
	 * Follows every way code outside the file can run the file's code: each type's class
	 * initialization, its non-private constructors (with its instance initializers and instance
	 * field initializers, also when it declares no constructor) and its non-private methods.
	 */
	private void enqueueEntryPoints() {
		for (var declared : types.values()) {
			for (var type : declared) {
				initialize(type);
				var constructors = 0;
				var openConstructors = 0;
				for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
					final var isConstructor = member.getType() == TokenTypes.COMPACT_CTOR_DEF
							|| member.getType() == TokenTypes.CTOR_DEF;
					if (isConstructor)
						++constructors;
					if (!isConstructor && member.getType() != TokenTypes.METHOD_DEF
							|| AstQuery.hasModifier(member, TokenTypes.LITERAL_PRIVATE))
						continue;
					if (isConstructor)
						++openConstructors;
					enqueue(member);
				}
				if (type.getType() == TokenTypes.CLASS_DEF && (constructors == 0 || openConstructors > 0))
					enqueueInstanceInitialization(type);
			}
		}
	}

	private void enqueueInitializer(@Nonnull DetailAST variable) {
		final var assign = variable.findFirstToken(TokenTypes.ASSIGN);
		if (assign != null)
			enqueue(assign);
	}

	private void enqueueInstanceInitialization(@Nonnull DetailAST type) {
		for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.INSTANCE_INIT)
				enqueue(member);
			else if (member.getType() == TokenTypes.VARIABLE_DEF
					&& !AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC))
				enqueueInitializer(member);
		}
	}

	/**
	 * Follows a call of a method named {@code method} to every same-file method of that name, and
	 * answers whether there is one.
	 */
	private boolean follow(@Nonnull String method) {
		final var targets = methods.get(method);
		if (targets == null)
			return false;
		for (var target : targets) {
			enqueue(target);
			callsOverridable |= isOverridable(target);
		}
		return true;
	}

	@CheckReturnValue
	private boolean hasSupertype() {
		return switch (owner.getType()) {
			case TokenTypes.CLASS_DEF -> {
				final var extendsClause = owner.findFirstToken(TokenTypes.EXTENDS_CLAUSE);
				final var supertype = extendsClause == null ? null : lastIdent(extendsClause.getFirstChild());
				yield extendsClause != null && (supertype == null || !OBJECT.equals(nameOf(supertype)));
			}
			case TokenTypes.ENUM_CONSTANT_DEF, TokenTypes.ENUM_DEF, TokenTypes.LITERAL_NEW -> true;
			default -> false;
		};
	}

	/**
	 * Follows a call the language makes on an object whose type it cannot see ({@code close} on a
	 * resource, {@code iterator} on what a for-each loop iterates, {@code toString} on a concatenated
	 * operand): to every same-file method of the name, and out of the file.
	 */
	private void implicitCall(@Nonnull String method) {
		callsExternal = true;
		follow(method);
	}

	private void index(@Nonnull DetailAST root) {
		final var nodes = new ArrayDeque<DetailAST>();
		for (var top = root; top != null; top = top.getNextSibling())
			nodes.push(top);
		while (!nodes.isEmpty()) {
			final var node = nodes.pop();
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				nodes.push(child);
			final var ident = node.findFirstToken(TokenTypes.IDENT);
			switch (node.getType()) {
				case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF, TokenTypes.INTERFACE_DEF, TokenTypes.RECORD_DEF ->
						types.computeIfAbsent(nameOf(ident), key -> new ArrayList<>()).add(node);
				case TokenTypes.IDENT -> escapeSplitsName |= continuesWithEscape(node);
				case TokenTypes.LAMBDA, TokenTypes.PARAMETER_DEF, TokenTypes.PATTERN_VARIABLE_DEF, TokenTypes.RECORD_COMPONENT_DEF,
				     TokenTypes.RESOURCE, TokenTypes.VARIABLE_DEF -> {
					if (ident != null)
						variables.add(nameOf(ident));
				}
				case TokenTypes.METHOD_DEF -> methods.computeIfAbsent(
						nameOf(ident), key -> new ArrayList<>()
				).add(node);
				default -> {
				}
			}
		}
	}

	/**
	 * Follows the class initialization of {@code type}: its same-file supertypes' first, then its
	 * own, unless it is the field's own class, whose own is already under way.
	 */
	private void initialize(@Nonnull DetailAST type) {
		if (!initialized.add(type))
			return;
		for (var clause = type.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
			if (clause.getType() != TokenTypes.EXTENDS_CLAUSE && clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
				continue;
			for (var supertype = clause.getFirstChild(); supertype != null; supertype = supertype.getNextSibling()) {
				final var ident = lastIdent(supertype);
				final var declared = ident == null ? null : types.get(nameOf(ident));
				if (declared != null)
					declared.forEach(this::initialize);
			}
		}
		if (type == owner)
			return;
		final var isInterface = type.getType() == TokenTypes.INTERFACE_DEF
				|| type.getType() == TokenTypes.ANNOTATION_DEF;
		for (var member = type.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null; member = member.getNextSibling()) {
			switch (member.getType()) {
				case TokenTypes.ENUM_CONSTANT_DEF -> {
					enqueue(member);
					construct(type);
				}
				case TokenTypes.STATIC_INIT -> enqueue(member);
				case TokenTypes.VARIABLE_DEF -> {
					if (isInterface || AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC))
						enqueueInitializer(member);
				}
				default -> {
				}
			}
		}
	}

	private void inspect(@Nonnull DetailAST node, @Nonnull Set<DetailAST> shadowed) {
		switch (node.getType()) {
			case TokenTypes.DEC, TokenTypes.INC, TokenTypes.POST_DEC, TokenTypes.POST_INC ->
					writes |= isFieldTarget(AstQuery.unwrapParensAndExpr(node.getFirstChild()), shadowed);
			case TokenTypes.DOT -> callsExternal |= readsOutsideType(node);
			case TokenTypes.FOR_EACH_CLAUSE -> FOR_EACH_CALLS.forEach(this::implicitCall);
			case TokenTypes.IDENT -> {
				final var declared = types.get(nameOf(node));
				if (declared != null)
					declared.forEach(this::initialize);
			}
			case TokenTypes.LITERAL_NEW -> {
				// a constructor reference's `new` is a bare token, followed with its METHOD_REF
				if (node.getParent().getType() != TokenTypes.METHOD_REF
						&& node.findFirstToken(TokenTypes.ARRAY_DECLARATOR) == null)
					instantiate(typeName(node), null);
			}
			case TokenTypes.LITERAL_THIS -> thisEscapes |= escapes(node);
			case TokenTypes.METHOD_CALL -> {
				final var callee = node.getFirstChild();
				call(callee.getType() == TokenTypes.DOT ? callee.getFirstChild() : null, lastIdent(callee), node);
			}
			case TokenTypes.METHOD_REF -> {
				final var target = node.getLastChild();
				if (target.getType() == TokenTypes.LITERAL_NEW)
					instantiate(node.getFirstChild(), null);
				else
					call(node.getFirstChild(), target.getType() == TokenTypes.IDENT ? target : null, node);
			}
			case TokenTypes.PLUS -> {
				if (node.getParent().getType() != TokenTypes.PLUS && mayCallToString(node))
					implicitCall(TO_STRING);
			}
			case TokenTypes.RESOURCE -> implicitCall(CLOSE);
			default -> {
				final var parent = node.getParent().getType();
				if (AstQuery.isAssignmentOperator(node.getType()) && parent != TokenTypes.RESOURCE
						&& parent != TokenTypes.VARIABLE_DEF)
					writes |= isFieldTarget(AstQuery.unwrapParensAndExpr(node.getFirstChild()), shadowed);
				if (node.getType() == TokenTypes.PLUS_ASSIGN && mayCallToString(node.getLastChild()))
					implicitCall(TO_STRING);
			}
		}
	}

	/**
	 * Follows creating an instance of the type {@code typeName} names: a same-file one's
	 * construction, or a call out of the file. {@code subclass} is the class whose construction
	 * runs it as its superclass's, or null for a {@code new} of it.
	 */
	private void instantiate(@Nullable DetailAST typeName, @Nullable DetailAST subclass) {
		final var ident = typeName == null ? null : lastIdent(typeName);
		final var declared = declaredTypes(typeName);
		if (declared != null)
			declared.forEach(this::construct);
		else if (ident == null || !OBJECT.equals(nameOf(ident)))
			constructExternal(subclass);
	}

	/** True when {@code target}, what an assignment, increment or decrement changes, is the field. */
	@CheckReturnValue
	private boolean isFieldTarget(@Nullable DetailAST target, @Nonnull Set<DetailAST> shadowed) {
		if (target == null)
			return false;
		// a local's raw text is undecoded, so an escaped name may match a local it does not name
		if (target.getType() == TokenTypes.IDENT) {
			return name.equals(nameOf(target))
					&& (ArrayTypeStyleFixer.isEscapedName(lines, target) || !shadowed.contains(target));
		}
		if (target.getType() != TokenTypes.DOT || target.getLastChild().getType() != TokenTypes.IDENT
				|| !name.equals(nameOf(target.getLastChild())))
			return false;
		final var qualifier = target.getFirstChild();
		if (qualifier.getType() == TokenTypes.LITERAL_SUPER)
			return enclosingType(target) != owner;
		if (qualifier.getType() == TokenTypes.DOT && qualifier.getLastChild().getType() == TokenTypes.LITERAL_SUPER)
			return !namesOwner(qualifier.getFirstChild());
		return !namesOtherType(qualifier);
	}

	/**
	 * The same-file types the name chain {@code name} names ({@code Holder}, {@code Outer.Holder}),
	 * or null when it is not a name chain, names none of them, or a variable of the file shares its
	 * first name, which javac would read instead.
	 */
	@CheckReturnValue
	@Nullable
	private List<DetailAST> namedTypes(@Nonnull DetailAST name) {
		if (!isNameChain(name))
			return null;
		return variables.contains(nameOf(firstName(name))) ? null : types.get(nameOf(requireNonNull(lastIdent(name))));
	}

	/** The identifier {@code ident} spells, with a leading unicode escape, which checkstyle's lexer leaves undecoded, decoded. */
	@CheckReturnValue
	@Nonnull
	private String nameOf(@Nonnull DetailAST ident) {
		if (!ArrayTypeStyleFixer.isEscapedName(lines, ident))
			return ident.getText();
		final var units = JavaStringLiterals.translateUnicodeEscapes("\\" + ident.getText());
		if (units == null)
			return ident.getText();
		final var decoded = new StringBuilder();
		for (var unit : units)
			decoded.append(unit.value());
		return decoded.toString();
	}

	/**
	 * True when {@code qualifier} names a same-file type other than the field's class (no type of
	 * that simple name is the field's class), which no variable of the file shares its first name
	 * with and which extends nothing, so it cannot inherit the field: a write through it writes
	 * another field.
	 */
	@CheckReturnValue
	private boolean namesOtherType(@Nonnull DetailAST qualifier) {
		final var declared = namedTypes(qualifier);
		return declared != null
				&& declared.stream().noneMatch(type ->
						type == owner || type.findFirstToken(TokenTypes.EXTENDS_CLAUSE) != null
				);
	}

	/** True when {@code name} names the field's class and no other type of the file. */
	@CheckReturnValue
	private boolean namesOwner(@Nonnull DetailAST name) {
		final var declared = namedTypes(name);
		return declared != null && declared.size() == 1 && declared.getFirst() == owner;
	}

	/**
	 * Whether a method that may override one the superclass constructor calls writes the field.
	 * It runs after {@link #earlierCodeMayWrite} found no write, so the code that already followed
	 * is known not to write the field and is not followed again.
	 */
	@CheckReturnValue
	private boolean overriderMayWrite() {
		if (isStatic || !hasSupertype())
			return false;
		final var bodies = new ArrayList<DetailAST>();
		bodies.add(body);
		if (owner.getType() == TokenTypes.ENUM_DEF)
			bodies.addAll(constantBodies(owner));
		for (var classBody : bodies) {
			for (var member = classBody.getFirstChild(); member != null; member = member.getNextSibling()) {
				if (member.getType() == TokenTypes.METHOD_DEF
						&& !AstQuery.hasModifier(member, TokenTypes.LITERAL_PRIVATE)
						&& !AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC))
					enqueue(member);
			}
		}
		drain();
		return writes;
	}

	/**
	 * True when {@code dot} reads a member through a name the file declares neither as a type nor as
	 * a variable ({@code Config.limit}), which may run the initialization of a class outside the file.
	 */
	@CheckReturnValue
	private boolean readsOutsideType(@Nonnull DetailAST dot) {
		if (NON_READ_PARENTS.contains(dot.getParent().getType()) || !isNameChain(dot))
			return false;
		final var first = nameOf(firstName(dot));
		return !types.containsKey(first) && !variables.contains(first);
	}

	/**
	 * The same-file types a call on {@code receiver} at {@code site} looks its method up in, or null
	 * when the file cannot show which type that is.
	 */
	@CheckReturnValue
	@Nullable
	private List<DetailAST> receiverTypes(@Nonnull DetailAST receiver, @Nonnull DetailAST site) {
		final var type = enclosingType(site);
		return switch (receiver.getType()) {
			case TokenTypes.LITERAL_SUPER -> type == null ? null : declaredTypes(superclassName(type));
			case TokenTypes.LITERAL_THIS -> type == null ? null : List.of(type);
			default -> namedTypes(isThisOrSuper(receiver) ? receiver.getFirstChild() : receiver);
		};
	}

	/**
	 * True when a call of {@code method} on {@code receiver} (null for a bare call) at {@code site}
	 * provably runs a method of the file: the type it looks the method up in is in the file, and so
	 * is every type that one extends or implements. For a bare call that type is the innermost
	 * enclosing one declaring or inheriting the method; when none does, a static import supplies it.
	 */
	@CheckReturnValue
	private boolean resolvesInFile(@Nullable DetailAST receiver, @Nonnull DetailAST site, @Nonnull String method) {
		if (receiver == null) {
			for (var type = enclosingType(site); type != null && supertypesInFile(type); type = enclosingType(type)) {
				if (declares(type, method))
					return true;
			}
			return false;
		}
		final var declared = receiverTypes(receiver, site);
		return declared != null && declared.stream().allMatch(this::supertypesInFile);
	}

	/**
	 * True when every type {@code type} extends or implements, directly or not, is in the file. A
	 * cycle, which only invalid code has, counts as leaving the file.
	 */
	@CheckReturnValue
	private boolean supertypesInFile(@Nonnull DetailAST type) {
		final var known = inFile.get(type);
		if (known != null)
			return known;
		inFile.put(type, false);
		final var supertypes = directSupertypes(type);
		final var allInFile = supertypes != null && supertypes.stream().allMatch(this::supertypesInFile);
		inFile.put(type, allInFile);
		return allInFile;
	}
}