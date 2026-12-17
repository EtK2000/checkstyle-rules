package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * What a simple name binds at a point of one file. A variable obscures a type of the same name
 * (JLS 6.4.2), so a check about to make the code read a simple name as a type asks here first; the
 * type lookups ({@link #lookupType}) answer which type, if any, the name already reads as, following
 * the JLS 6.4.1 scope order. Built once per file, since it reads the file's imports and caches
 * per-member pattern names.
 */
public final class VariableScope {
	/**
	 * A type a name reads as: one declared in this file ({@code declaration}, a type declaration, an
	 * anonymous class's {@code new} or a type parameter), a class outside it ({@code fqcn}), or
	 * neither, when it cannot be read.
	 */
	private record TypeRef(@Nullable DetailAST declaration, @Nullable String fqcn) {}

	private static final String ENUM = "java.lang.Enum";
	/** What {@link #walkSupertypes} answers when a type declared in this file declares the field. */
	private static final String SAME_FILE_FIND = "#same-file";
	/** Two different types the name may read as, which javac rejects. */
	private static final TypeRef AMBIGUOUS_TYPE = new TypeRef(null, ReflectionUtil.AMBIGUOUS_TYPE_KEY);
	/** A type a class that cannot be read decides. */
	private static final TypeRef UNKNOWN_TYPE = new TypeRef(null, null);

	/**
	 * The type declaration named {@code name} among {@code scope}'s children, only those before
	 * {@code before} when it is one of them.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST declaredType(@Nonnull DetailAST scope, @Nonnull String name, @Nullable DetailAST before) {
		for (var child = scope.getFirstChild(); child != null && child != before; child = child.getNextSibling()) {
			if (isTypeDeclaration(child.getType()) && name.equals(child.findFirstToken(TokenTypes.IDENT).getText()))
				return child;
		}
		return null;
	}

	@CheckReturnValue
	private static boolean declaresEnumConstant(@Nonnull DetailAST objBlock, @Nonnull String name) {
		for (var member = objBlock.getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.ENUM_CONSTANT_DEF && name.equals(member.findFirstToken(TokenTypes.IDENT).getText()))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code declaration}, a type declaration or an anonymous class's {@code new}, itself
	 * declares a field or enum constant named {@code name} in its body.
	 */
	@CheckReturnValue
	private static boolean declaresField(@Nonnull DetailAST declaration, @Nonnull String name) {
		final var body = declaration.findFirstToken(TokenTypes.OBJBLOCK);
		if (body == null)
			return false;
		for (var member = body.getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.VARIABLE_DEF && name.equals(member.findFirstToken(TokenTypes.IDENT).getText()))
				return true;
		}
		return declaresEnumConstant(body, name);
	}

	/**
	 * Whether {@code declaration}, a type declaration, itself declares a field named {@code name} a
	 * static import may bring in: a static one, which every field of an interface or annotation type
	 * is, and not private, since the import sits outside the class body (JLS 6.6.1, 7.5.3), or an
	 * enum constant.
	 */
	@CheckReturnValue
	private static boolean declaresStaticField(@Nonnull DetailAST declaration, @Nonnull String name) {
		final var body = declaration.findFirstToken(TokenTypes.OBJBLOCK);
		if (body == null)
			return false;
		final var implicitlyStatic = declaration.getType() == TokenTypes.INTERFACE_DEF || declaration.getType() == TokenTypes.ANNOTATION_DEF;
		for (var member = body.getFirstChild(); member != null; member = member.getNextSibling()) {
			if (member.getType() == TokenTypes.VARIABLE_DEF && name.equals(member.findFirstToken(TokenTypes.IDENT).getText())
					&& (implicitlyStatic || AstQuery.hasModifier(member, TokenTypes.LITERAL_STATIC))
					&& !AstQuery.hasModifier(member, TokenTypes.LITERAL_PRIVATE))
				return true;
		}
		return declaresEnumConstant(body, name);
	}

	/** Whether an earlier case group of a switch enclosing {@code site} declares a local named {@code name}. */
	@CheckReturnValue
	private static boolean earlierCaseGroupDeclares(@Nonnull DetailAST site, @Nonnull String name) {
		for (var group = site.getParent(); group != null; group = group.getParent()) {
			if (group.getType() != TokenTypes.CASE_GROUP)
				continue;
			// a switch block is one scope, so such a local reaches every later group; only the last
			// group can be empty, so every earlier one has a statement list
			for (var earlier = group.getPreviousSibling(); earlier != null; earlier = earlier.getPreviousSibling()) {
				if (earlier.getType() != TokenTypes.CASE_GROUP)
					continue;
				for (var statement = earlier.findFirstToken(TokenTypes.SLIST).getFirstChild(); statement != null; statement = statement.getNextSibling()) {
					if (statement.getType() == TokenTypes.VARIABLE_DEF && name.equals(statement.findFirstToken(TokenTypes.IDENT).getText()))
						return true;
				}
			}
		}
		return false;
	}

	/** The owners of the type bodies enclosing {@code node}, innermost first: declarations and anonymous classes' {@code new}. */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> enclosingOwners(@Nonnull DetailAST node) {
		final var owners = new ArrayList<DetailAST>();
		for (var scope = node.getParent(); scope != null; scope = scope.getParent()) {
			if (scope.getType() == TokenTypes.OBJBLOCK)
				owners.add(scope.getParent());
		}
		return owners;
	}

	/**
	 * Whether {@code site} lies inside the declaration of a variable named {@code name}. javac reads a
	 * local's or a resource's own annotations in that variable's scope, while
	 * {@link AstResolve#variableIsBound} only binds the name from the name onwards.
	 */
	@CheckReturnValue
	private static boolean insideDeclarationOf(@Nonnull DetailAST site, @Nonnull String name) {
		for (var node = site.getParent(); node != null; node = node.getParent()) {
			final var ident = node.getType() == TokenTypes.VARIABLE_DEF || node.getType() == TokenTypes.RESOURCE ? node.findFirstToken(TokenTypes.IDENT) : null;
			if (ident != null && name.equals(ident.getText()))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isPrivate(@Nonnull DetailAST declaration) {
		final var modifiers = declaration.findFirstToken(TokenTypes.MODIFIERS);
		return modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_PRIVATE) != null;
	}

	/** Whether {@code type} names one type that can be read: one declared in this file, or a single class outside it. */
	@CheckReturnValue
	private static boolean isReadable(@Nullable TypeRef type) {
		return type != null && (type.declaration() != null || type.fqcn() != null && !type.equals(AMBIGUOUS_TYPE));
	}

	/**
	 * Whether the member type declaration {@code declaration} is static, as a static import needs:
	 * declared so, a nested interface, enum, record or annotation, or a member of an interface.
	 */
	@CheckReturnValue
	private static boolean isStaticMember(@Nonnull DetailAST declaration) {
		final var modifiers = declaration.findFirstToken(TokenTypes.MODIFIERS);
		if (declaration.getType() != TokenTypes.CLASS_DEF || modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null)
			return true;
		final var enclosing = declaration.getParent().getParent().getType();
		return enclosing == TokenTypes.INTERFACE_DEF || enclosing == TokenTypes.ANNOTATION_DEF;
	}

	@CheckReturnValue
	private static boolean isTypeDeclaration(int type) {
		return switch (type) {
			case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF,
			     TokenTypes.INTERFACE_DEF, TokenTypes.RECORD_DEF -> true;
			default -> false;
		};
	}

	/** What a probe answer means: nothing found, a class that cannot be read, or a find. */
	@CheckReturnValue
	@Nonnull
	private static ScopeLookup lookupOf(@Nullable String answer) {
		if (answer == null)
			return ScopeLookup.ABSENT;
		return ReflectionUtil.UNKNOWN_TYPE_KEY.equals(answer) ? ScopeLookup.UNKNOWN : ScopeLookup.FOUND;
	}

	/**
	 * Whether the member type {@code member} a simple name reads as, a class outside this file, is
	 * {@code qualifiedName}: ITSELF for that class, OTHER for another or two of them, UNKNOWN when a
	 * class it depends on cannot be read.
	 */
	@CheckReturnValue
	@Nonnull
	private static TypeBinding otherThan(@Nonnull TypeRef member, @Nonnull String qualifiedName) {
		if (member.equals(UNKNOWN_TYPE))
			return TypeBinding.UNKNOWN;
		return member.fqcn().equals(ReflectionUtil.binaryName(qualifiedName)) ? TypeBinding.ITSELF : TypeBinding.OTHER;
	}

	/**
	 * The supertype names {@code owner}, a type declaration or an anonymous class's {@code new},
	 * writes. A name the text does not spell as a plain or dotted name is a null entry.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> supertypeNames(@Nonnull DetailAST owner) {
		final var names = new ArrayList<String>();
		if (owner.getType() == TokenTypes.LITERAL_NEW) {
			names.add(AstText.findNewClassName(owner));
			return names;
		}
		for (var clause = owner.getFirstChild(); clause != null; clause = clause.getNextSibling()) {
			if (clause.getType() != TokenTypes.EXTENDS_CLAUSE && clause.getType() != TokenTypes.IMPLEMENTS_CLAUSE)
				continue;
			for (var name = clause.getFirstChild(); name != null; name = name.getNextSibling()) {
				if (name.getType() == TokenTypes.IDENT || name.getType() == TokenTypes.DOT)
					names.add(AstText.typeName(name));
			}
		}
		return names;
	}

	/**
	 * The type parameter named {@code name} that {@code owner}, a generic class, interface, record,
	 * method or constructor, declares, or null when it declares none of that name.
	 */
	@CheckReturnValue
	@Nullable
	static DetailAST typeParameter(@Nonnull DetailAST owner, @Nonnull String name) {
		final var parameters = owner.findFirstToken(TokenTypes.TYPE_PARAMETERS);
		for (var parameter = parameters == null ? null : parameters.getFirstChild(); parameter != null; parameter = parameter.getNextSibling()) {
			if (parameter.getType() == TokenTypes.TYPE_PARAMETER && name.equals(parameter.findFirstToken(TokenTypes.IDENT).getText()))
				return parameter;
		}
		return null;
	}

	private final List<String> onDemandOwners = new ArrayList<>();
	private final List<String> typeOnDemandOwners = new ArrayList<>();
	private final Map<DetailAST, List<TypeRef>> supertypes = new HashMap<>();
	private final Map<DetailAST, Map<String, Optional<TypeRef>>> memberTypes = new HashMap<>();
	private final Map<DetailAST, Set<String>> memberPatterns = new HashMap<>();
	private final Map<String, Optional<String>> probes = new HashMap<>();
	private final Map<String, List<String>> staticImports = new HashMap<>();
	private final Set<String> singleTypeImports = new HashSet<>();
	@Nullable
	private final DetailAST root;
	@Nonnull
	private final Function<String, String> resolver;
	@Nullable
	private final String packageName;

	/**
	 * The scope of the file {@code root} heads, in {@code packageName}, with {@code resolver} giving
	 * the class a type name written in the file resolves to (null when it does not).
	 */
	public VariableScope(@Nullable DetailAST root, @Nullable String packageName, @Nonnull Function<String, String> resolver) {
		this.packageName = packageName;
		this.resolver = resolver;
		this.root = root;
		for (var child = root == null ? null : root.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IMPORT) {
				final var imported = FullIdent.createFullIdentBelow(child).getText();
				if (imported.endsWith(".*"))
					typeOnDemandOwners.add(imported.substring(0, imported.length() - 2));
				else
					singleTypeImports.add(imported.substring(imported.lastIndexOf('.') + 1));
				continue;
			}
			if (child.getType() != TokenTypes.STATIC_IMPORT)
				continue;
			final var imported = child.findFirstToken(TokenTypes.DOT);
			if (imported.getLastChild().getType() == TokenTypes.STAR)
				onDemandOwners.add(FullIdent.createFullIdent(imported.getFirstChild()).getText());
			else
				staticImports.computeIfAbsent(imported.getLastChild().getText(), name -> new ArrayList<>()).add(FullIdent.createFullIdent(imported).getText());
		}
	}

	/**
	 * The canonical name of {@code declaration}, a type declared in this file, or null when it has
	 * none: a type parameter, a local class, or a member of one or of an anonymous class.
	 */
	@CheckReturnValue
	@Nullable
	private String canonicalName(@Nonnull DetailAST declaration) {
		if (!isTypeDeclaration(declaration.getType()))
			return null;
		final var name = new StringBuilder(declaration.findFirstToken(TokenTypes.IDENT).getText());
		var owner = declaration;
		while (owner.getParent() != null && owner.getParent().getType() == TokenTypes.OBJBLOCK) {
			owner = owner.getParent().getParent();
			if (!isTypeDeclaration(owner.getType()))
				return null;
			name.insert(0, owner.findFirstToken(TokenTypes.IDENT).getText() + '.');
		}
		if (owner.getParent() != null && owner.getParent().getType() != TokenTypes.COMPILATION_UNIT)
			return null;
		return packageName == null ? name.toString() : packageName + '.' + name;
	}

	/**
	 * The type the simple type name {@code simpleName} names where {@code node} is written, in the
	 * scopes this file opens around it, innermost first: a local class declared earlier in an
	 * enclosing block or the one {@code node} sits in, the member types an enclosing body declares or
	 * inherits ({@link #memberType}), which javac also reads a record's components in, ahead of its type
	 * parameters, and the type parameters of an enclosing generic declaration, which javac also reads
	 * that declaration's own annotations in, unlike JLS 6.3. Null when none of them does.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef enclosingScopeType(@Nonnull DetailAST node, @Nonnull String simpleName) {
		var child = node;
		for (var frame = node.getParent(); frame != null; frame = frame.getParent()) {
			switch (frame.getType()) {
				case TokenTypes.CLASS_DEF, TokenTypes.CTOR_DEF, TokenTypes.INTERFACE_DEF,
				     TokenTypes.METHOD_DEF, TokenTypes.RECORD_DEF -> {
					final var member = child.getType() == TokenTypes.RECORD_COMPONENTS ? memberType(frame, simpleName, false) : null;
					if (member != null)
						return member;
					final var parameter = typeParameter(frame, simpleName);
					if (parameter != null)
						return new TypeRef(parameter, null);
				}
				case TokenTypes.OBJBLOCK -> {
					final var member = memberType(frame.getParent(), simpleName, false);
					if (member != null)
						return member;
				}
				case TokenTypes.SLIST -> {
					final var local = isTypeDeclaration(child.getType()) && simpleName.equals(child.findFirstToken(TokenTypes.IDENT).getText())
							? child
							: declaredType(frame, simpleName, child);
					if (local != null)
						return new TypeRef(local, null);
				}
				default -> {
				}
			}
			child = frame;
		}
		return null;
	}

	/**
	 * A field named {@code name} that {@code fqcn} shows this file's package, by inheritance or, with
	 * {@code staticImport}, through a static on-demand import: {@code fqcn} itself when it does, null
	 * when it does not, {@link ReflectionUtil#UNKNOWN_TYPE_KEY} when its fields cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	private String fieldProbe(@Nonnull String fqcn, @Nonnull String name, boolean staticImport) {
		final Supplier<String> read = () -> {
			final var seen = ReflectionUtil.seesField(fqcn, name, packageName, staticImport);
			if (seen == null)
				return ReflectionUtil.UNKNOWN_TYPE_KEY;
			return seen ? fqcn : null;
		};
		return probe(fqcn + (staticImport ? "#static#" : "#field#") + name, read);
	}

	/**
	 * Whether the simple type name {@code simpleName}, written at {@code site}, names a type parameter,
	 * local class or member type in scope there ({@link #enclosingScopeType}). A member type a class that
	 * cannot be read decides does not count.
	 */
	@CheckReturnValue
	boolean fileBindsTypeName(@Nonnull DetailAST site, @Nonnull String simpleName) {
		final var scoped = enclosingScopeType(site, simpleName);
		return scoped != null && !UNKNOWN_TYPE.equals(scoped);
	}

	/**
	 * The member type named {@code name} that {@code declaration} (a type declaration or an anonymous
	 * class's {@code new}) declares or inherits (JLS 8.5) along every path through its supertypes,
	 * in this file or outside it; with {@code staticOnly} only a static one, which a static import
	 * brings in. A declaration of the name hides its class's supertypes' ones, and one a supertype
	 * declares privately is not passed down. A worklist, since a generated file can chain thousands
	 * of supertypes.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef findMemberType(@Nonnull DetailAST declaration, @Nonnull String name, boolean staticOnly) {
		final var found = new LinkedHashSet<TypeRef>();
		final var pending = new ArrayDeque<DetailAST>();
		final var seen = new HashSet<DetailAST>();
		var unknown = false;
		pending.add(declaration);
		while (!pending.isEmpty()) {
			final var current = pending.poll();
			if (!seen.add(current))
				continue;
			final var body = current.findFirstToken(TokenTypes.OBJBLOCK);
			final var declared = body == null ? null : declaredType(body, name, null);
			if (declared != null) {
				if ((current == declaration || !isPrivate(declared)) && (!staticOnly || isStaticMember(declared)))
					found.add(new TypeRef(declared, null));
				continue;
			}
			for (var supertype : supertypesOf(current)) {
				if (supertype.declaration() != null)
					pending.add(supertype.declaration());
				else {
					final var member = supertype.fqcn() == null ? ReflectionUtil.UNKNOWN_TYPE_KEY : memberTypeProbe(supertype.fqcn(), name, staticOnly);
					if (ReflectionUtil.UNKNOWN_TYPE_KEY.equals(member))
						unknown = true;
					else if (member != null)
						found.add(new TypeRef(null, member));
				}
			}
		}
		if (unknown)
			return UNKNOWN_TYPE;
		if (found.size() > 1)
			return AMBIGUOUS_TYPE;
		return found.isEmpty() ? null : found.getFirst();
	}

	/**
	 * Whether the leading segment of {@code qualifiedName} may name a type a type-import-on-demand of
	 * the file brings in ({@link #onDemandTypeOf}), which would make the whole name a member type
	 * reached through that type rather than a fully qualified name (JLS 6.4.2). A leading segment that
	 * {@link JavaNaming#looksLikePackage looks like a package} is taken as one, and a prefix of the name
	 * that loads as a class settles it as fully qualified.
	 */
	@CheckReturnValue
	private boolean headMayBeOnDemandType(@Nonnull String qualifiedName) {
		if (typeOnDemandOwners.isEmpty())
			return false;
		var head = qualifiedName;
		while (head.indexOf('.') >= 0) {
			if (ReflectionUtil.isResolvableClass(head))
				return false;
			head = head.substring(0, head.lastIndexOf('.'));
		}
		if (JavaNaming.looksLikePackage(head))
			return false;
		for (var owner : typeOnDemandOwners) {
			if (onDemandTypeOf(owner, head) != null)
				return true;
		}
		return false;
	}

	/**
	 * Whether a type-import-on-demand of the file brings in {@code qualifiedName} under its simple
	 * name (JLS 7.5.2): one of the package or class declaring it. javac brings in only the member
	 * types a class declares, so one of a class {@code qualifiedName} reaches an inherited member
	 * type through ({@link ReflectionUtil#inheritedMemberCanonicalName}), or may, does not count. The
	 * implicit one of {@code java.lang} is the caller's to weigh.
	 */
	@CheckReturnValue
	private boolean importsOnDemand(@Nonnull String qualifiedName) {
		return typeOnDemandOwners.contains(qualifiedName.substring(0, Math.max(qualifiedName.lastIndexOf('.'), 0)))
				&& ReflectionUtil.inheritedMemberCanonicalName(qualifiedName, packageName) == null;
	}

	/** Whether a single-type import of the file names a type {@code name} (JLS 7.5.1). */
	@CheckReturnValue
	boolean importsSingleType(@Nonnull String name) {
		return singleTypeImports.contains(name);
	}

	/**
	 * What {@code qualifiedName}'s simple name, written at {@code site}, names, read nearest scope first
	 * (JLS 6.4.1, 6.5.5.1): a type parameter, local class or member type of this file in scope there,
	 * or a member type a supertype of the nearest enclosing body that has one passes down
	 * ({@link #enclosingScopeType}), a single-type import, a top-level type of this file, a member type
	 * a single static import brings in, a type of this file's package (a class that loads, or one
	 * {@code siblingSource} finds a source file beside this one for), and last a {@code java.lang} type
	 * and the member types the static on-demand imports bring in, together. OTHER for another type, or
	 * two the name may read as; ITSELF for {@code qualifiedName}; NONE for nothing; UNKNOWN when the
	 * scope that decides depends on a class that cannot be read. A static on-demand import that cannot
	 * be read only competes with an on-demand import that brings in {@code qualifiedName} itself
	 * ({@link #importsOnDemand}, or another static one), since a single-type import of any other name
	 * outranks it.
	 *
	 * <p>A type-import-on-demand never takes the name, since one whose contents cannot be read cannot
	 * prove it, but it decides two answers. Where an on-demand import, static or not, brings in
	 * {@code qualifiedName} itself, another one that may bring in a type of the name makes it ambiguous
	 * ({@link #onDemandMayBringOther}): UNKNOWN. And where nothing brings it in, the name's leading
	 * segment may be a type one brings in ({@link #headMayBeOnDemandType}): UNKNOWN too.
	 */
	@CheckReturnValue
	@Nonnull
	public TypeBinding lookupType(@Nonnull DetailAST site, @Nonnull String qualifiedName, @Nonnull Predicate<String> siblingSource) {
		final var simpleName = qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1);
		final var nearest = nearestType(
				site,
				simpleName,
				type -> otherTypeThan(type, qualifiedName),
				resolved -> qualifiedName.equals(resolved) ? TypeBinding.ITSELF : TypeBinding.OTHER
		);
		if (nearest != null)
			return nearest;
		final var samePackage = packageName == null ? simpleName : packageName + '.' + simpleName;
		if (siblingSource.test(simpleName) || packageName != null && ReflectionUtil.isResolvableClass(samePackage))
			return qualifiedName.equals(samePackage) ? TypeBinding.ITSELF : TypeBinding.OTHER;
		final var javaLang = JavaLangClasses.forJavaTarget(Integer.MAX_VALUE).contains(simpleName);
		var itself = false;
		var unknown = false;
		for (var owner : onDemandOwners) {
			final var member = staticMemberTypeOf(owner, simpleName);
			if (UNKNOWN_TYPE.equals(member))
				unknown = true;
			else if (member != null) {
				if (otherTypeThan(member, qualifiedName) == TypeBinding.OTHER)
					return TypeBinding.OTHER;
				itself = true;
			}
		}
		if (javaLang && !qualifiedName.equals(JavaLangClasses.PACKAGE_PREFIX + simpleName))
			return TypeBinding.OTHER;
		if (javaLang || importsOnDemand(qualifiedName))
			return unknown || onDemandMayBringOther(qualifiedName) ? TypeBinding.UNKNOWN : TypeBinding.ITSELF;
		if (headMayBeOnDemandType(qualifiedName))
			return TypeBinding.UNKNOWN;
		if (itself)
			return unknown || onDemandMayBringOther(qualifiedName) ? TypeBinding.UNKNOWN : TypeBinding.ITSELF;
		return TypeBinding.NONE;
	}

	/**
	 * Whether a variable named {@code name} may be in scope at {@code site}, so a simple name written
	 * there reads as that variable rather than a type. FOUND for a declarator
	 * {@link AstResolve#variableIsDeclaredInScope} finds, a local of an earlier case group, an enum
	 * constant, the declaration {@code site} sits in, any pattern of the name in an enclosing member
	 * ({@link ProvenTypes#mayBindPattern}), a single static import of the name whose class has a
	 * field or a member type of the name ({@link #singleStaticImportLookup}), a static field or enum
	 * constant a static on-demand import brings in, or a field a supertype of an enclosing body passes
	 * down, its name read nearest scope first ({@link #resolveSimpleTypeName}).
	 * A member type is no variable, but it takes the name ahead of the type imports just the same. A
	 * single static import of a method alone brings in neither. Classes outside the file are read by
	 * reflection, so UNKNOWN when none of those binds but a class they depend on cannot be read: a
	 * supertype whose name does not resolve, one that does not load or whose fields cannot be read,
	 * or such a static import owner.
	 */
	@CheckReturnValue
	@Nonnull
	public ScopeLookup lookupVariable(@Nonnull DetailAST site, @Nonnull String name) {
		if (AstResolve.variableIsDeclaredInScope(site, name)
				|| earlierCaseGroupDeclares(site, name)
				|| insideDeclarationOf(site, name)
				|| ProvenTypes.mayBindPattern(site, name, member -> memberPatterns.computeIfAbsent(member, ProvenTypes::patternNames)))
			return ScopeLookup.FOUND;
		final var single = singleStaticImportLookup(name);
		if (single == ScopeLookup.FOUND)
			return single;
		final var onDemand = onDemandLookup(name);
		if (onDemand == ScopeLookup.FOUND)
			return onDemand;
		final var inherited = lookupOf(walkSupertypes(enclosingOwners(site), owner -> declaresField(owner, name), fqcn -> fieldProbe(fqcn, name, false)));
		if (inherited != ScopeLookup.ABSENT)
			return inherited;
		return single == ScopeLookup.UNKNOWN ? single : onDemand;
	}

	/**
	 * The member type named {@code name} that {@code declaration} declares or inherits
	 * ({@link #findMemberType}), worked out once per file. Null when there is none,
	 * {@link #UNKNOWN_TYPE} when a class the answer depends on cannot be read or the lookup comes back
	 * to itself, which only a cyclic hierarchy does, and {@link #AMBIGUOUS_TYPE} for two different ones.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef memberType(@Nonnull DetailAST declaration, @Nonnull String name, boolean staticOnly) {
		final var cache = memberTypes.computeIfAbsent(declaration, ignored -> new HashMap<>());
		final var key = staticOnly ? name + "#static" : name;
		final var cached = cache.get(key);
		if (cached != null)
			return cached.orElse(null);
		cache.put(key, Optional.of(UNKNOWN_TYPE));
		final var found = findMemberType(declaration, name, staticOnly);
		cache.put(key, Optional.ofNullable(found));
		return found;
	}

	/**
	 * The binary name of the member type named {@code simpleName} that a subclass of {@code fqcn} in
	 * this file's package inherits, or with {@code staticOnly} that a static import of it there brings
	 * in ({@link ReflectionUtil#inheritedMemberClass}), memoized for the file.
	 */
	@CheckReturnValue
	@Nullable
	private String memberTypeProbe(@Nonnull String fqcn, @Nonnull String simpleName, boolean staticOnly) {
		return probe(fqcn + (staticOnly ? "#static-member#" : "#member#") + simpleName, () -> ReflectionUtil.inheritedMemberClass(fqcn, simpleName, staticOnly, packageName));
	}

	/**
	 * What {@code simpleName}, written at {@code node}, reads as in the scopes ahead of its package
	 * (JLS 6.4.1), nearest first: the scopes this file opens around it ({@link #enclosingScopeType}),
	 * a single-type import, a top-level type of the file, then a static member type a single static
	 * import of the name brings in. {@code imported} answers for a single-type import, given the class
	 * the resolver reads the name as, and {@code bound} for the others. Null when none takes the name.
	 */
	@CheckReturnValue
	@Nullable
	private <T> T nearestType(@Nonnull DetailAST node, @Nonnull String simpleName, @Nonnull Function<TypeRef, T> bound, @Nonnull Function<String, T> imported) {
		final var scoped = enclosingScopeType(node, simpleName);
		if (scoped != null)
			return bound.apply(scoped);
		if (singleTypeImports.contains(simpleName))
			return imported.apply(resolver.apply(simpleName));
		final var topLevel = root == null ? null : declaredType(root, simpleName, null);
		if (topLevel != null)
			return bound.apply(new TypeRef(topLevel, null));
		final var staticallyImported = staticImportedType(simpleName);
		return staticallyImported == null ? null : bound.apply(staticallyImported);
	}

	/** Whether a static on-demand import of the file brings in a field named {@code name} ({@link #staticFieldOf}). */
	@CheckReturnValue
	@Nonnull
	private ScopeLookup onDemandLookup(@Nonnull String name) {
		var unknown = false;
		for (var owner : onDemandOwners) {
			final var lookup = staticFieldOf(owner, name);
			if (lookup == ScopeLookup.FOUND)
				return lookup;
			unknown |= lookup == ScopeLookup.UNKNOWN;
		}
		return unknown ? ScopeLookup.UNKNOWN : ScopeLookup.ABSENT;
	}

	/**
	 * Whether a type-import-on-demand of the file, other than one of the package or class declaring
	 * {@code qualifiedName}, may bring in another type of its simple name ({@link #onDemandTypeOf}),
	 * which makes the simple name ambiguous (JLS 7.5.2).
	 */
	@CheckReturnValue
	private boolean onDemandMayBringOther(@Nonnull String qualifiedName) {
		final var lastDot = qualifiedName.lastIndexOf('.');
		final var container = qualifiedName.substring(0, lastDot);
		for (var owner : typeOnDemandOwners) {
			if (owner.equals(container))
				continue;
			final var type = onDemandTypeOf(owner, qualifiedName.substring(lastDot + 1));
			if (type != null && otherThan(type, qualifiedName) != TypeBinding.ITSELF)
				return true;
		}
		return false;
	}

	/**
	 * Whether a type-import-on-demand of the file brings in a type named {@code simpleName}
	 * ({@link #onDemandTypeOf}): FOUND when one provably does, UNKNOWN when one whose contents cannot be
	 * read may, ABSENT when none does.
	 */
	@CheckReturnValue
	@Nonnull
	ScopeLookup onDemandTypeLookup(@Nonnull String simpleName) {
		var unknown = false;
		for (var owner : typeOnDemandOwners) {
			final var type = onDemandTypeOf(owner, simpleName);
			if (UNKNOWN_TYPE.equals(type))
				unknown = true;
			else if (type != null)
				return ScopeLookup.FOUND;
		}
		return unknown ? ScopeLookup.UNKNOWN : ScopeLookup.ABSENT;
	}

	/**
	 * The type a type-import-on-demand of {@code owner}, a package or a class, brings in as
	 * {@code simpleName}: null when it provably brings none, {@link #UNKNOWN_TYPE} when that cannot be
	 * told. Only an owner in {@code java.*} can be read, since no class outside the JDK may be declared
	 * there: a package by whether the class loads, a class by the member types it declares or inherits
	 * ({@link #memberTypeProbe}).
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef onDemandTypeOf(@Nonnull String owner, @Nonnull String simpleName) {
		if (!owner.startsWith(JavaNaming.JDK_PACKAGE_PREFIX))
			return UNKNOWN_TYPE;
		if (ReflectionUtil.isResolvableClass(owner)) {
			final var member = memberTypeProbe(owner, simpleName, false);
			if (member == null)
				return null;
			return ReflectionUtil.UNKNOWN_TYPE_KEY.equals(member) ? UNKNOWN_TYPE : new TypeRef(null, member);
		}
		final var loaded = ReflectionUtil.binaryName(owner + '.' + simpleName);
		return loaded == null ? null : new TypeRef(null, loaded);
	}

	/**
	 * Whether {@code type}, the type a simple name reads as, is {@code qualifiedName}:
	 * {@link #otherThan}, except that a type declared in this file is compared by its canonical name,
	 * which a type parameter, a local class and a member of either lack.
	 */
	@CheckReturnValue
	@Nonnull
	private TypeBinding otherTypeThan(@Nonnull TypeRef type, @Nonnull String qualifiedName) {
		if (type.declaration() != null)
			return qualifiedName.equals(canonicalName(type.declaration())) ? TypeBinding.ITSELF : TypeBinding.OTHER;
		return otherThan(type, qualifiedName);
	}

	/** What {@code compute} answers for {@code key}, worked out once per file. */
	@CheckReturnValue
	@Nullable
	private String probe(@Nonnull String key, @Nonnull Supplier<String> compute) {
		return probes.computeIfAbsent(key, ignored -> Optional.ofNullable(compute.get())).orElse(null);
	}

	/**
	 * The type the simple type name {@code simpleName} names where {@code node} is written, nearest
	 * scope first (JLS 6.4.1, 6.5.5.1): the scopes this file opens around it
	 * ({@link #enclosingScopeType}), then the compilation unit (a single-type import, a top-level type
	 * of the file, a static member type a single static import of the name brings in), then the
	 * package, and last the on-demand imports, {@code java.lang} and the static member types a static
	 * on-demand import brings in, together. Null when none does, {@link #UNKNOWN_TYPE} when the scope
	 * that decides depends on a class that cannot be read, and {@link #AMBIGUOUS_TYPE} for two answers.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef resolveSimpleTypeName(@Nonnull DetailAST node, @Nonnull String simpleName) {
		final var nearest = nearestType(node, simpleName, type -> type, resolved -> new TypeRef(null, resolved));
		if (nearest != null)
			return nearest;
		final var resolved = resolver.apply(simpleName);
		if (resolved != null && resolved.equals(packageName == null ? simpleName : packageName + '.' + simpleName))
			return new TypeRef(null, resolved);
		final var answers = new LinkedHashSet<TypeRef>();
		if (resolved != null)
			answers.add(new TypeRef(null, resolved));
		for (var owner : onDemandOwners) {
			final var member = staticMemberTypeOf(owner, simpleName);
			if (UNKNOWN_TYPE.equals(member))
				return UNKNOWN_TYPE;
			if (member != null)
				answers.add(member);
		}
		if (answers.size() > 1)
			return AMBIGUOUS_TYPE;
		return answers.isEmpty() ? null : answers.getFirst();
	}

	/**
	 * The type the type name {@code written} names in {@code owner}'s header, read in the scope
	 * enclosing {@code owner} ({@link #resolveSimpleTypeName}); {@link #UNKNOWN_TYPE} when it does not
	 * resolve. A dotted name is read through its head: a type of this file by its member types, a class
	 * outside it by appending the rest, and the whole name as fully qualified when the head does not
	 * resolve.
	 */
	@CheckReturnValue
	@Nonnull
	private TypeRef resolveTypeName(@Nonnull DetailAST owner, @Nonnull String written) {
		final var segments = written.split("\\.");
		var current = resolveSimpleTypeName(owner, segments[0]);
		if (segments.length > 1 && !isReadable(current))
			return new TypeRef(null, written);
		for (var i = 1; i < segments.length && isReadable(current); ++i) {
			if (current.declaration() == null)
				return new TypeRef(null, current.fqcn() + '.' + String.join(".", List.of(segments).subList(i, segments.length)));
			current = memberType(current.declaration(), segments[i], false);
		}
		return isReadable(current) ? current : UNKNOWN_TYPE;
	}

	/** The declaration of {@code owner}, a class name a static import writes, when this file declares it. */
	@CheckReturnValue
	@Nullable
	private DetailAST sameFileOwner(@Nonnull String owner) {
		return root == null || packageName == null || !owner.startsWith(packageName + '.')
				? null
				: AstResolve.sameFileClassDef(root, owner.substring(packageName.length() + 1));
	}

	/**
	 * Whether a single static import of {@code name} brings in a field or a member type of the name,
	 * so the name reads as something other than the type the type imports bring in: FOUND when one
	 * does, UNKNOWN when none does but one names a class that cannot be read.
	 */
	@CheckReturnValue
	@Nonnull
	ScopeLookup singleStaticImportLookup(@Nonnull String name) {
		var unknown = false;
		for (var imported : staticImports.getOrDefault(name, List.of())) {
			final var owner = imported.substring(0, imported.lastIndexOf('.'));
			final var field = staticFieldOf(owner, name);
			final var member = staticMemberTypeOf(owner, name);
			if (field == ScopeLookup.FOUND || member != null && !UNKNOWN_TYPE.equals(member))
				return ScopeLookup.FOUND;
			unknown |= field == ScopeLookup.UNKNOWN || UNKNOWN_TYPE.equals(member);
		}
		return unknown ? ScopeLookup.UNKNOWN : ScopeLookup.ABSENT;
	}

	/**
	 * Whether a static import of {@code owner} brings in a field named {@code name}: a static field
	 * the class lets this file's package see, or, for a class declared in this file, a non-private
	 * static field or enum constant it declares of the name ({@link #declaresStaticField}) or that
	 * its supertypes pass down.
	 */
	@CheckReturnValue
	@Nonnull
	private ScopeLookup staticFieldOf(@Nonnull String owner, @Nonnull String name) {
		final var sameFile = sameFileOwner(owner);
		return sameFile == null
				? lookupOf(fieldProbe(owner, name, true))
				: lookupOf(walkSupertypes(List.of(sameFile), declaration -> declaresStaticField(declaration, name), fqcn -> fieldProbe(fqcn, name, true)));
	}

	/**
	 * The classpath class whose static field named {@code name} the static imports of the file bring
	 * in: the one a single static import of the name brings it from, or failing that the one a static
	 * on-demand import does, which a single one shadows (JLS 6.4.1). Null when none does, when two
	 * owners do, which only code that does not compile reads, when an owner cannot be read, so
	 * another may bring the field, or when the owner is declared in this file.
	 */
	@CheckReturnValue
	@Nullable
	String staticImportedFieldOwner(@Nonnull String name) {
		final var single = new ArrayList<String>();
		for (var imported : staticImports.getOrDefault(name, List.of()))
			single.add(imported.substring(0, imported.lastIndexOf('.')));
		final var owners = new LinkedHashSet<String>();
		for (var candidates : List.of(single, onDemandOwners)) {
			for (var owner : candidates) {
				final var lookup = staticFieldOf(owner, name);
				if (lookup == ScopeLookup.UNKNOWN)
					return null;
				if (lookup == ScopeLookup.FOUND)
					owners.add(owner);
			}
			if (!owners.isEmpty())
				break;
		}
		return owners.size() != 1 || sameFileOwner(owners.getFirst()) != null ? null : owners.getFirst();
	}

	/**
	 * The static member type named {@code simpleName} a single static import of the name brings in
	 * ({@link #staticMemberTypeOf}); one of a field or method is passed over. Null when none does,
	 * {@link #UNKNOWN_TYPE} when none does but an imported class cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef staticImportedType(@Nonnull String simpleName) {
		var unknown = false;
		for (var imported : staticImports.getOrDefault(simpleName, List.of())) {
			final var member = staticMemberTypeOf(imported.substring(0, imported.lastIndexOf('.')), simpleName);
			if (UNKNOWN_TYPE.equals(member))
				unknown = true;
			else if (member != null)
				return member;
		}
		return unknown ? UNKNOWN_TYPE : null;
	}

	/**
	 * Whether a static import of the file may bring in a member type named {@code name}, which takes
	 * the name ahead of a type-import-on-demand and {@code java.lang} (JLS 6.4.1): a single static
	 * import of the name that brings one in or whose class cannot be read, or, where no single-type
	 * import names the type (JLS 7.5.1), a static on-demand import that brings one in. An on-demand
	 * import whose class cannot be read is {@link #staticImportMayBindVariable}'s to weigh, as that
	 * class cannot be read for a field either.
	 */
	@CheckReturnValue
	public boolean staticImportMayBindType(@Nonnull String name) {
		if (staticImportedType(name) != null)
			return true;
		if (singleTypeImports.contains(name))
			return false;

		for (var owner : onDemandOwners) {
			final var member = staticMemberTypeOf(owner, name);
			if (member != null && !UNKNOWN_TYPE.equals(member))
				return true;
		}
		return false;
	}

	/**
	 * Whether a static import of the file may bring in a variable named {@code name}, which obscures
	 * a type of that name (JLS 6.4.2): a single static import of the name whose owner has such a
	 * field or cannot be read, or a static on-demand import that brings one in
	 * ({@link #onDemandLookup}) or, unless {@code unreadPassesNothing}, whose owner cannot be read.
	 * A single static import of a method of the name brings in none.
	 */
	@CheckReturnValue
	public boolean staticImportMayBindVariable(@Nonnull String name, boolean unreadPassesNothing) {
		for (var imported : staticImports.getOrDefault(name, List.of())) {
			if (staticFieldOf(imported.substring(0, imported.lastIndexOf('.')), name) != ScopeLookup.ABSENT)
				return true;
		}
		final var onDemand = onDemandLookup(name);
		return onDemand == ScopeLookup.FOUND || onDemand == ScopeLookup.UNKNOWN && !unreadPassesNothing;
	}

	/**
	 * The static member type named {@code simpleName} a static import of {@code owner} brings in: read
	 * by {@link #memberType} when this file declares {@code owner}, by reflection otherwise.
	 */
	@CheckReturnValue
	@Nullable
	private TypeRef staticMemberTypeOf(@Nonnull String owner, @Nonnull String simpleName) {
		final var sameFile = sameFileOwner(owner);
		if (sameFile != null)
			return memberType(sameFile, simpleName, true);
		final var member = memberTypeProbe(owner, simpleName, true);
		if (member == null)
			return null;
		return ReflectionUtil.UNKNOWN_TYPE_KEY.equals(member) ? UNKNOWN_TYPE : new TypeRef(null, member);
	}

	/**
	 * The supertypes {@code owner}'s header names, resolved once per file, and for an enum the
	 * {@code java.lang.Enum} it extends without naming it (JLS 8.9), whose member type
	 * {@code EnumDesc} it inherits. No other
	 * implicit supertype ({@code Object}, {@code Record}, {@code Annotation}) declares a member type.
	 * An inheritance cycle, which only invalid code has, meets the owner again while it is being read
	 * and sees no supertypes.
	 */
	@CheckReturnValue
	@Nonnull
	private List<TypeRef> supertypesOf(@Nonnull DetailAST owner) {
		final var cached = supertypes.get(owner);
		if (cached != null)
			return cached;
		supertypes.put(owner, List.of());
		final var resolved = new ArrayList<TypeRef>();
		if (owner.getType() == TokenTypes.ENUM_DEF)
			resolved.add(new TypeRef(null, ENUM));
		for (var written : supertypeNames(owner))
			resolved.add(written == null ? UNKNOWN_TYPE : resolveTypeName(owner, written));
		supertypes.put(owner, resolved);
		return resolved;
	}

	/**
	 * The first find on a supertype of the bodies {@code start} owns: a same-file one {@code declares}
	 * answers for and that is followed to its own supertypes, or one declared outside the file
	 * {@code probe} answers for; a worklist rather than recursion, since a generated file can chain
	 * thousands of them. {@code probe} answers null for nothing found and
	 * {@link ReflectionUtil#UNKNOWN_TYPE_KEY} for a class it cannot read; the walk answers null when
	 * nothing is found anywhere, and that key when a supertype it met does not resolve or cannot be
	 * read.
	 */
	@CheckReturnValue
	@Nullable
	private String walkSupertypes(@Nonnull List<DetailAST> start, @Nonnull Predicate<DetailAST> declares, @Nonnull Function<String, String> probe) {
		final var pending = new ArrayDeque<>(start);
		final var seen = new HashSet<DetailAST>();
		var unknown = false;
		while (!pending.isEmpty()) {
			final var owner = pending.poll();
			if (!seen.add(owner))
				continue;
			if (declares.test(owner))
				return SAME_FILE_FIND;
			for (var supertype : supertypesOf(owner)) {
				if (supertype.declaration() != null) {
					pending.add(supertype.declaration());
					continue;
				}
				final var answer = supertype.fqcn() == null ? ReflectionUtil.UNKNOWN_TYPE_KEY : probe.apply(supertype.fqcn());
				if (lookupOf(answer) == ScopeLookup.FOUND)
					return answer;
				unknown |= answer != null;
			}
		}
		return unknown ? ReflectionUtil.UNKNOWN_TYPE_KEY : null;
	}
}