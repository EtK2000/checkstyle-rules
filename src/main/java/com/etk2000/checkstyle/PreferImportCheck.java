package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that flags fully qualified type names, preferring
 * an import statement instead. Covers annotations, type references
 * (fields, parameters, return types, locals, generics, casts),
 * extends/implements clauses, throws clauses, and {@code new} expressions
 * (all syntactic), plus expression-position qualifiers: static method-call
 * receivers ({@code java.util.List.of(...)}), method references
 * ({@code java.util.Collections::sort}), static field/constant access
 * ({@code java.lang.Integer.MAX_VALUE}), class literals
 * ({@code java.util.List.class}), and FQNs in annotation argument values
 * ({@code @Cap(java.lang.Integer.MAX_VALUE)}). Expression positions are
 * confirmed by reflection (the qualifier must resolve to a loadable class), so a
 * bare {@code SimpleClass.method()} is left to {@link PreferStaticImportCheck}.
 * The flagged part stops at a type whose next segment is also a field this file sees, which
 * outranks a member type of that name there (JLS 6.5.2), and is a warning when those fields cannot
 * be read ({@link #expressionTypePrefix}).
 * Such a qualifier is not flagged where a variable named like its simple name
 * may be in scope ({@link VariableScope#lookupVariable}), since the variable
 * would take over the shortened name, nor where one named like its first segment is,
 * since the written name is then a field access, and is a warning when a class that
 * answer depends on cannot be read; a
 * class literal and a constructor reference name a type, so they still are.
 *
 * <p>A name whose simple name already names another type where it is written is not flagged at
 * any position, since no import could shorten it ({@link VariableScope#lookupType}): a type
 * parameter, local class or member type of this file in scope there, a member type a supertype
 * passes down, a single-type import, a top-level type of this file, a member type a static import
 * brings in, a same-package type, or a {@code java.lang} type. A declaration out of scope, or one
 * that names the qualified type itself, does not count. Where that answer depends on a class that
 * cannot be read (a supertype, or a static import's class wherever its import outranks the other
 * types of the name), the name is a warning at every position.
 *
 * <p>Nor is a name flagged when another name the file reports, error or warning, is another type of
 * the same simple name, since only one of the two could be imported ({@link #finishTree}). A name
 * whose simple name already names it where it is written is still flagged, and a name silent for
 * any other reason, or flagged with {@code prefer.import.nested}, does not count. An Android
 * {@code R} kept qualified on purpose (below) is left out of this entirely.
 *
 * <p>A name its simple name binds to nothing yet needs an import, which would take over every use
 * of that simple name written bare elsewhere in the file ({@link #shortNameTaken}). A bare use a
 * variable, a type of the file, a member type a supertype passes down or a single-type import
 * already binds does not count. Where a
 * type-import-on-demand provably gives one of the others that name, and no variable of it may be in
 * scope, the qualified name is not flagged; where the binding of one cannot be decided (an on-demand
 * import whose package cannot be read, a binder this file cannot see), it is a warning. So is a name
 * whose first segment is a type rather than a package, since that type cannot be resolved. A member
 * type written through a type that inherits it ({@code java.util.HashMap.Entry}) is a warning with
 * its own message, since the import has to spell its canonical name (JLS 7.5.1). A file of the
 * unnamed package writing a member type through a class of that package is not flagged at any
 * position, since no import can name it ({@link #throughUnnamedPackageType}).
 *
 * <p>Generic type arguments are flagged uniformly in every enclosing context
 * (declared types, {@code new} expressions, method-call/reference type
 * witnesses, casts), including wildcard bounds ({@code ? extends java.util.Map}).
 * As type positions they are flagged unconditionally, without the reflection
 * gate the expression-position qualifiers use.
 *
 * <p>When a segment before the last carries type arguments, a diamond included,
 * only the part up to and including the first such segment is reported:
 * {@code com.foo.Outer<String>.Inner} reports {@code com.foo.Outer}, and
 * {@code Box<String>.Item} reports nothing, since importing {@code Item} would
 * name the raw owner's member type. A method reference whose qualifier carries
 * type arguments on any segment, the last included, names a type, so it is
 * judged like one, even beside a variable of the shortened name.
 *
 * <p>A type-position qualifier whose leading segment is not a package but a type
 * already in scope ({@code Map.Entry} when {@code java.util.Map} is imported, a
 * {@code java.lang} type, a same-package type, or a non-enclosing type declared
 * in this file) is not fully qualified, so it is flagged with the distinct
 * {@code prefer.import.nested} message advising the nested type be imported
 * directly. A dotted name whose leading {@code pkg.Class} prefix loads from the
 * classpath is a genuine FQN and keeps the {@code prefer.import} message even
 * when its leading segment collides with an in-file type name that does not
 * enclose it.
 *
 * <p>A class literal anywhere inside the arguments of an annotation {@code ignoredAnnotations}
 * lists is not flagged ({@link #insideIgnoredAnnotation}), since such an annotation names types
 * for a tool rather than for this code. Any other name inside it still is, the annotation's own
 * name included.
 *
 * <p>In an Android module, a reported class named {@code R} that no file of the module imports
 * ({@code android.R}, {@code com.google.android.material.R}) is a warning rather than an error,
 * since keeping it qualified is how Android code tells it apart from the app's own {@code R}
 * ({@link AndroidModule#keepsQualified}). In a file that writes that app {@code R} bare, no import,
 * type parameter or type of the file binding the name at that use, it is not flagged at all, since
 * an import would shadow it ({@link AndroidModule#appRTakesName}).
 */
public class PreferImportCheck extends AbstractAstCheck {
	/**
	 * How a simple name written bare reads ({@link #nameRole}): as a type, or as an ambiguous name a
	 * variable of that name in scope would take (JLS 6.5.2).
	 */
	private enum NameRole {
		AMBIGUOUS,
		TYPE
	}

	/**
	 * A name the check reports at {@code anchor} with {@code msgKey} once the file ends, unless a
	 * homonym holds it back ({@link #finishTree}). {@code bindsItself} when its simple name names it
	 * where it is written.
	 */
	private record PendingReport(
			@Nonnull DetailAST anchor,
			boolean bindsItself,
			@Nonnull String msgKey,
			@Nonnull String qualifiedName
	) {}

	/**
	 * A name the check may report: logged at {@code anchor}, naming the dotted name {@code name}
	 * heads. An {@code expression} site is an expression-position qualifier, whose {@code name} is
	 * the part of it that resolves to a class; any other is a type-position name.
	 */
	private record Site(@Nonnull DetailAST anchor, @Nonnull DetailAST name, boolean expression, boolean fieldUnread) {}

	/**
	 * The type an expression qualifier starts with ({@link #expressionTypePrefix}). {@code fieldUnread}
	 * when it stopped at a member type because the fields that could obscure it cannot be read.
	 */
	private record TypePrefix(@Nonnull String name, boolean fieldUnread) {}

	private static final int MAX_RESOLVABLE_DOTS = 16;
	/** The default {@code ignoredAnnotations}, comma separated as the config spells it: jia's import annotations. */
	public static final String DEFAULT_IGNORED_ANNOTATIONS = "com.etk2000.jia.Import,com.etk2000.jia.Imports";
	private static final String MSG_KEY = "prefer.import";
	private static final String MSG_KEY_ANNOTATED_WARNING = "prefer.import.annotated.warning";
	private static final String MSG_KEY_NESTED = "prefer.import.nested";
	private static final String MSG_KEY_NONCANONICAL_WARNING = "prefer.import.noncanonical.warning";
	private static final String MSG_KEY_R_WARNING = "prefer.import.r.warning";
	private static final String MSG_KEY_WARNING = "prefer.import.warning";

	/** {@code sites} with {@code site} added when there is one, allocated for the first. */
	@CheckReturnValue
	@Nonnull
	private static List<Site> addSite(@Nonnull List<Site> sites, @Nullable Site site) {
		if (site == null)
			return sites;
		final var grown = sites.isEmpty() ? new ArrayList<Site>() : sites;
		grown.add(site);
		return grown;
	}

	private static void buildQualifiedName(@Nonnull DetailAST ast, @Nonnull StringBuilder sb) {
		if (ast.getType() == TokenTypes.DOT) {
			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() == TokenTypes.ANNOTATIONS || child.getType() == TokenTypes.TYPE_ARGUMENTS)
					continue;
				if (!sb.isEmpty() && sb.charAt(sb.length() - 1) != '.')
					sb.append('.');
				buildQualifiedName(child, sb);
			}
		}
		else if (ast.getType() != TokenTypes.TYPE_ARGUMENTS)
			sb.append(ast.getText());
	}

	/** Whether a segment of the dotted name {@code dot} heads, the last one included, carries type arguments. */
	@CheckReturnValue
	private static boolean carriesTypeArguments(@Nonnull DetailAST dot) {
		for (var spine = dot; spine.getType() == TokenTypes.DOT; spine = spine.getFirstChild()) {
			if (spine.findFirstToken(TokenTypes.TYPE_ARGUMENTS) != null)
				return true;
		}
		return false;
	}

	/** Adds every simple name the tree {@code root} heads writes bare where it may read as a type ({@link #nameRole}), by name. */
	private static void collectBareNames(@Nonnull DetailAST root, @Nonnull Map<String, List<DetailAST>> out) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && nameRole(node) != null)
				out.computeIfAbsent(node.getText(), name -> new ArrayList<>()).add(node);
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() != TokenTypes.IMPORT && child.getType() != TokenTypes.STATIC_IMPORT)
					stack.push(child);
			}
		}
	}

	private static void collectFileTypeNames(@Nonnull DetailAST root, @Nonnull Set<String> out) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				final var isTypeDef = switch (child.getType()) {
					case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF,
					     TokenTypes.INTERFACE_DEF, TokenTypes.RECORD_DEF -> true;
					default -> false;
				};
				if (isTypeDef) {
					final var ident = child.findFirstToken(TokenTypes.IDENT);
					if (ident != null)
						out.add(ident.getText());
				}
				stack.push(child);
			}
		}
	}

	/** The site of the expression qualifier {@code qualifier}, or null when no prefix of it resolves to a class. */
	@CheckReturnValue
	@Nullable
	private static Site expressionSite(@Nonnull DetailAST qualifier) {
		final var typeChain = isClassLiteral(qualifier) ? qualifier.getFirstChild() : qualifier;
		// only a pure dotted-identifier receiver can be a type qualifier; an
		// impure chain (array index, cast, nested call) is never an FQN, and
		// feeding it to FullIdent could yield a misleading partial name
		if (!AstQuery.isPureDotChainOrIdent(typeChain))
			return null;
		final var chainName = FullIdent.createFullIdent(typeChain).getText();
		final TypePrefix prefix;
		if (isClassLiteral(qualifier) || isConstructorReference(qualifier)) {
			final var typeName = resolvableTypePrefix(chainName);
			prefix = typeName == null ? null : new TypePrefix(typeName, false);
		}
		else
			prefix = expressionTypePrefix(chainName, qualifier);
		if (prefix == null)
			return null;
		var name = typeChain;
		for (var dropped = chainName.substring(prefix.name().length()).chars().filter(c -> c == '.').count(); dropped > 0; --dropped)
			name = AstText.firstRealChild(name);
		return new Site(qualifier, name, true, prefix.fieldUnread());
	}

	/**
	 * The type the ambiguous expression qualifier {@code dottedName}, written at {@code qualifier},
	 * starts with, or {@code null} if none resolves. That type is its shortest dotted prefix that loads
	 * ({@link ReflectionUtil#isResolvableClass}), never a single segment, which keeps bare
	 * {@code SimpleClass.member} out of scope. Each next segment extends it while that segment names a
	 * member type and no field the file's package sees, since after a type name a field outranks a
	 * member type of its name (JLS 6.5.2). It stops, {@code fieldUnread}, at a member type whose
	 * owner's fields cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	private static TypePrefix expressionTypePrefix(@Nonnull String dottedName, @Nonnull DetailAST qualifier) {
		final var segments = dottedName.split("\\.");
		var type = segments[0];
		var next = 1;
		do {
			if (next == segments.length)
				return null;
			type += '.' + segments[next++];
		}
		while (!ReflectionUtil.isResolvableClass(type));
		final var packageName = AstText.getPackageName(qualifier);
		while (next < segments.length) {
			final var member = type + '.' + segments[next];
			if (!ReflectionUtil.isResolvableClass(member))
				break;
			final var field = ReflectionUtil.declaresFieldNamed(type, segments[next], packageName);
			if (field == null)
				return new TypePrefix(type, true);
			if (field)
				break;
			type = member;
			++next;
		}
		return new TypePrefix(type, false);
	}

	/**
	 * Whether shortening {@code qualifiedName}, written as the name {@code name} of the file at
	 * {@code filePath}, to its simple name needs an import of it: not where that simple name already
	 * names it there ({@link VariableScope#lookupType}), nor for a type of the file's own package, which
	 * binds it even where it cannot be loaded ({@link #inFilePackage}). Shared with the fixer.
	 */
	@CheckReturnValue
	public static boolean importNeeded(
			@Nonnull DetailAST name, @Nonnull String qualifiedName, @Nullable String filePath
	) {
		final var root = AstQuery.fileRoot(name);
		final var packageName = AstText.getPackageName(root);
		if (inFilePackage(packageName, qualifiedName))
			return false;
		final var imports = importsOf(root);
		final var scope = new VariableScope(
				root, packageName, simpleName -> ReflectionUtil.resolveClassName(simpleName, packageName, imports)
		);
		return scope.lookupType(
				name,
				qualifiedName,
				simpleName -> !isNamedAfter(filePath, simpleName) && siblingSourceFileExists(filePath, simpleName)
		) != TypeBinding.ITSELF;
	}

	/** The names the single-type and on-demand imports of the file {@code root} heads import. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> importsOf(@Nonnull DetailAST root) {
		final var imports = new HashSet<String>();
		for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IMPORT) {
				final var fqn = FullIdent.createFullIdentBelow(child).getText();
				if (!fqn.isEmpty())
					imports.add(fqn);
			}
		}
		return imports;
	}

	/**
	 * Whether {@code qualifiedName} names a type of the package {@code packageName}, the file's own,
	 * whose simple name then binds it with no import, even where the type cannot be loaded.
	 */
	@CheckReturnValue
	private static boolean inFilePackage(@Nullable String packageName, @Nonnull String qualifiedName) {
		return NullnessFamily.packageOf(qualifiedName).equals(packageName);
	}

	@CheckReturnValue
	private static boolean isClassLiteral(@Nonnull DetailAST qualifier) {
		if (qualifier.getType() != TokenTypes.DOT)
			return false;
		final var last = qualifier.getLastChild();
		return last != null && last.getType() == TokenTypes.LITERAL_CLASS;
	}

	@CheckReturnValue
	private static boolean isConstructorReference(@Nonnull DetailAST qualifier) {
		final var parent = qualifier.getParent();
		return parent.getType() == TokenTypes.METHOD_REF && parent.getLastChild().getType() == TokenTypes.LITERAL_NEW;
	}

	@CheckReturnValue
	private static boolean isHandledDotParent(int parentType) {
		return switch (parentType) {
			case TokenTypes.ANNOTATION, TokenTypes.DOT, TokenTypes.EXTENDS_CLAUSE,
			     TokenTypes.IMPLEMENTS_CLAUSE, TokenTypes.IMPORT, TokenTypes.LITERAL_NEW,
			     TokenTypes.LITERAL_THROWS, TokenTypes.METHOD_CALL, TokenTypes.METHOD_REF,
			     TokenTypes.PACKAGE_DEF, TokenTypes.STATIC_IMPORT, TokenTypes.TYPE,
			     TokenTypes.TYPE_ARGUMENT, TokenTypes.TYPE_LOWER_BOUNDS,
			     TokenTypes.TYPE_UPPER_BOUNDS -> true;
			default -> false;
		};
	}

	/**
	 * Whether {@code filePath}, the file being checked, is named after {@code simpleName}. Its name
	 * proves no type of that name beside it, since the file need not declare one, so it is never a
	 * sibling source.
	 */
	@CheckReturnValue
	private static boolean isNamedAfter(@Nullable String filePath, @Nonnull String simpleName) {
		return filePath != null && new File(filePath).getName().equals(simpleName + JavaFiles.JAVA_SUFFIX);
	}

	/**
	 * Whether {@code qualifier}, what a method reference is taken on, can only name a type, never a
	 * variable: in {@code X::new}, or with an annotation, type arguments or {@code []} written before
	 * the {@code ::}. The type arguments of {@code x::<String>m} are the same sibling, but follow it.
	 */
	@CheckReturnValue
	private static boolean isTypeOnlyQualifier(@Nonnull DetailAST qualifier) {
		final var methodRef = qualifier.getParent();
		final var annotated = qualifier != methodRef.getFirstChild();
		if (annotated || isConstructorReference(qualifier) || carriesTypeArguments(qualifier))
			return true;
		final var next = qualifier.getNextSibling();
		return next.getLineNo() < methodRef.getLineNo()
				|| next.getLineNo() == methodRef.getLineNo() && next.getColumnNo() < methodRef.getColumnNo();
	}

	/** What {@code methodRef} is taken on, past the annotations a type there may have in front. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST methodRefQualifier(@Nonnull DetailAST methodRef) {
		final var first = methodRef.getFirstChild();
		return first.getType() == TokenTypes.ANNOTATIONS ? first.getNextSibling() : first;
	}

	/**
	 * How the identifier {@code ident} reads when it is written bare, or null when it is no type use:
	 * a declared name, a member selected through something else, a method name, a variable read, or
	 * a package or import name. In a type position (a type, a type argument or bound, a clause, a
	 * {@code new}, an annotation name, a class literal or a method reference's
	 * {@linkplain #isTypeOnlyQualifier type-only qualifier}) it is a TYPE; at the head of an expression
	 * ({@code List.of()}, {@code List::of}) it is AMBIGUOUS.
	 */
	@CheckReturnValue
	@Nullable
	private static NameRole nameRole(@Nonnull DetailAST ident) {
		final var parent = ident.getParent();
		if (parent.getType() != TokenTypes.DOT)
			return roleAt(ident);
		if (parent.getFirstChild() != ident)
			return null;
		var top = parent;
		var classLiteral = isClassLiteral(top);
		while (top.getParent().getType() == TokenTypes.DOT && top.getParent().getFirstChild() == top) {
			top = top.getParent();
			classLiteral |= isClassLiteral(top);
		}
		return classLiteral ? NameRole.TYPE : roleAt(top);
	}

	/**
	 * Whether {@code qualifiedName}'s leading segment names a type declaration
	 * lexically enclosing {@code node}. Such a self-qualification
	 * ({@code Enclosing.Nested} inside {@code Enclosing}) is never an import
	 * candidate: the simple name suffices in the body and the qualifier is
	 * compiler-required in the enclosing type's own header, so it is not flagged.
	 *
	 * <p>That holds even when the whole name also loads as a class: the enclosing type is in scope,
	 * so it obscures a package of the same name (JLS 6.4.2), and inside a class named {@code java}
	 * {@code java.lang.Runnable} names that class's member, never the JDK's {@code Runnable}.
	 */
	@CheckReturnValue
	private static boolean namesEnclosingType(@Nonnull DetailAST node, @Nonnull String qualifiedName) {
		final var firstDot = qualifiedName.indexOf('.');
		if (firstDot < 0)
			return false;
		final var head = qualifiedName.substring(0, firstDot);
		for (var ancestor = node.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
			final var isTypeDef = switch (ancestor.getType()) {
				case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF,
				     TokenTypes.INTERFACE_DEF, TokenTypes.RECORD_DEF -> true;
				default -> false;
			};
			if (isTypeDef) {
				final var ident = ancestor.findFirstToken(TokenTypes.IDENT);
				if (ident != null && ident.getText().equals(head))
					return true;
			}
		}
		return false;
	}

	@CheckReturnValue
	@Nonnull
	private static String qualifiedName(@Nonnull DetailAST dot) {
		final var sb = new StringBuilder();
		buildQualifiedName(dot, sb);
		return sb.toString();
	}

	/**
	 * The DOT whose dotted text is the name the check reports at the 0-based {@code line} and
	 * code-point {@code column} of the file {@code root} heads, or null when it reports nothing
	 * there. The anchor a violation is logged at is not always that name: a {@code new} keyword, an
	 * annotation's {@code @} or an expression qualifier whose resolvable prefix is shorter than the
	 * chain.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST reportedNameAt(@Nonnull DetailAST root, int line, int column) {
		final var found = new Site[1];
		final Predicate<DetailAST> anchorsSite = node -> {
			found[0] = siteAnchoredAt(node);
			return found[0] != null;
		};
		return AstQuery.findNodeAt(root, line, column, anchorsSite) == null ? null : found[0].name();
	}

	/**
	 * The DOT naming the part of the dotted name {@code dot} heads that is reported: the prefix up
	 * to and including the first segment before the last that carries type arguments (a diamond
	 * counts), or the whole name when none does. Null when that prefix is the first segment alone,
	 * since importing the member type would name the raw owner's: {@code Box<String>.Item} cannot be
	 * shortened.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST reportedPart(@Nonnull DetailAST dot) {
		var part = dot;
		for (var spine = dot; spine.getType() == TokenTypes.DOT; spine = spine.getFirstChild()) {
			if (spine.getLastChild().getType() == TokenTypes.TYPE_ARGUMENTS)
				part = spine;
			final var left = spine.getFirstChild();
			if (left.getNextSibling().getType() == TokenTypes.TYPE_ARGUMENTS)
				return null;
		}
		return part;
	}

	/**
	 * The fully-qualified type prefix of a dotted name that names a type outright (a type name, a class
	 * literal's, a constructor reference's), or {@code null} if none resolves. Returns the longest dotted prefix of
	 * {@code dottedName} (including the whole string) that loads as a class via
	 * {@link ReflectionUtil#isResolvableClass}; a single-segment name never
	 * matches, which keeps bare {@code SimpleClass.member} out of scope.
	 */
	@CheckReturnValue
	@Nullable
	private static String resolvableTypePrefix(@Nonnull String dottedName) {
		for (var name = dottedName; name.indexOf('.') >= 0; name = name.substring(0, name.lastIndexOf('.'))) {
			if (ReflectionUtil.isResolvableClass(name))
				return name;
		}
		return null;
	}

	/**
	 * How the name {@code name}, a simple name or the outermost DOT of a dotted one, reads where it is
	 * written: TYPE in a type position, null as a package name, AMBIGUOUS anywhere else, in an
	 * expression, except that a simple name there is a variable or method name, and so null, unless a
	 * method reference is taken on it.
	 */
	@CheckReturnValue
	@Nullable
	private static NameRole roleAt(@Nonnull DetailAST name) {
		final var parent = name.getParent();
		return switch (parent.getType()) {
			case TokenTypes.ANNOTATION, TokenTypes.ARRAY_DECLARATOR, TokenTypes.EXTENDS_CLAUSE,
			     TokenTypes.IMPLEMENTS_CLAUSE, TokenTypes.LITERAL_NEW, TokenTypes.LITERAL_THROWS,
			     TokenTypes.PERMITS_CLAUSE, TokenTypes.TYPE, TokenTypes.TYPE_ARGUMENT,
			     TokenTypes.TYPE_LOWER_BOUNDS, TokenTypes.TYPE_UPPER_BOUNDS -> NameRole.TYPE;
			case TokenTypes.METHOD_REF -> {
				if (methodRefQualifier(parent) != name)
					yield null;
				yield isTypeOnlyQualifier(name) ? NameRole.TYPE : NameRole.AMBIGUOUS;
			}
			case TokenTypes.PACKAGE_DEF -> null;
			default -> name.getType() == TokenTypes.DOT ? NameRole.AMBIGUOUS : null;
		};
	}

	/**
	 * Whether the name logged at {@code anchor} is a later alternative of a multi-catch with an
	 * annotation on its last segment ({@code | java.io.@Ann IOException}). Shortened, the annotation
	 * would directly follow the {@code |}, where Checkstyle's tree has no node for it, so
	 * {@code UnusedImports} would report its import and {@link #shortNameTaken} would miss the use.
	 */
	@CheckReturnValue
	private static boolean shorteningHidesAnnotation(@Nonnull DetailAST anchor) {
		final var previous = anchor.getPreviousSibling();
		return previous != null && previous.getType() == TokenTypes.BOR
				&& anchor.findFirstToken(TokenTypes.ANNOTATIONS) != null;
	}

	/**
	 * The site logged at {@code node}, or null when none is. A site's anchor is the token visited
	 * or a descendant of it, so only {@code node} and its ancestors can yield one.
	 */
	@CheckReturnValue
	@Nullable
	private static Site siteAnchoredAt(@Nonnull DetailAST node) {
		for (var visited = node; visited != null; visited = visited.getParent()) {
			for (var site : sitesOf(visited)) {
				if (site.anchor() == node)
					return site;
			}
		}
		return null;
	}

	/** The sites visiting {@code ast} may report, in the order the check judges them. */
	@CheckReturnValue
	@Nonnull
	private static List<Site> sitesOf(@Nonnull DetailAST ast) {
		List<Site> sites = List.of();
		switch (ast.getType()) {
			case TokenTypes.ANNOTATION, TokenTypes.LITERAL_NEW -> {
				final var dot = ast.findFirstToken(TokenTypes.DOT);
				if (dot != null)
					sites = addSite(sites, typeSite(ast, dot));
			}
			case TokenTypes.DOT -> {
				if (!isHandledDotParent(ast.getParent().getType()))
					sites = addSite(sites, expressionSite(ast));
			}
			// a TYPE holds several names in a multi-catch, whose alternatives are siblings with a BOR between
			case TokenTypes.EXTENDS_CLAUSE, TokenTypes.IMPLEMENTS_CLAUSE,
			     TokenTypes.LITERAL_THROWS, TokenTypes.TYPE -> {
				for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
					if (child.getType() == TokenTypes.DOT)
						sites = addSite(sites, typeSite(child, child));
				}
			}
			case TokenTypes.METHOD_CALL -> {
				final var dot = ast.getFirstChild();
				if (dot.getType() == TokenTypes.DOT)
					sites = addSite(sites, expressionSite(dot.getFirstChild()));
			}
			case TokenTypes.METHOD_REF -> {
				final var qualifier = methodRefQualifier(ast);
				sites = addSite(
						sites,
						carriesTypeArguments(qualifier) ? typeSite(qualifier, qualifier) : expressionSite(qualifier)
				);
			}
			case TokenTypes.TYPE_ARGUMENTS -> {
				for (var arg = ast.getFirstChild(); arg != null; arg = arg.getNextSibling()) {
					if (arg.getType() != TokenTypes.TYPE_ARGUMENT)
						continue;
					final var dot = typeArgumentQualifier(arg);
					if (dot != null)
						sites = addSite(sites, typeSite(dot, dot));
				}
			}
			default -> {
			}
		}
		return sites;
	}

	/**
	 * The DOT node naming the qualified type of a single {@code TYPE_ARGUMENT},
	 * or {@code null} when the argument is a simple name, an unbounded wildcard,
	 * or a wildcard bound to a simple name.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST typeArgumentQualifier(@Nonnull DetailAST typeArgument) {
		for (var child = typeArgument.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.DOT)
				return child;
			if (child.getType() == TokenTypes.TYPE_LOWER_BOUNDS || child.getType() == TokenTypes.TYPE_UPPER_BOUNDS) {
				for (var bound = child.getFirstChild(); bound != null; bound = bound.getNextSibling()) {
					if (bound.getType() == TokenTypes.DOT)
						return bound;
				}
			}
		}
		return null;
	}

	/**
	 * The site of the dotted type name {@code dot} heads, logged at {@code anchor}, or, when only a
	 * prefix of it is reported ({@link #reportedPart}), at that prefix. Null when nothing of it is.
	 */
	@CheckReturnValue
	@Nullable
	private static Site typeSite(@Nonnull DetailAST anchor, @Nonnull DetailAST dot) {
		final var part = reportedPart(dot);
		return part == null ? null : new Site(part == dot ? anchor : part, part, false, false);
	}

	/**
	 * Whether the tree {@code root} heads writes a simple name {@code R} where it names a type or heads a
	 * dotted name outside its package and import declarations, which name no type by a simple name,
	 * at least once where no type parameter or type of the file binds it
	 * ({@link VariableScope#fileBindsTypeName}).
	 */
	@CheckReturnValue
	private static boolean writesBareR(@Nonnull DetailAST root, @Nonnull VariableScope scope) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && SourceRootImports.R.equals(node.getText())) {
				final var parent = node.getParent();
				final var namesType = parent.getType() == TokenTypes.DOT
						? parent.getFirstChild() == node
						: parent.getType() == TokenTypes.TYPE || parent.getType() == TokenTypes.TYPE_ARGUMENT;
				if (namesType && !scope.fileBindsTypeName(node, SourceRootImports.R))
					return true;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				final var type = child.getType();
				if (type != TokenTypes.IMPORT && type != TokenTypes.PACKAGE_DEF && type != TokenTypes.STATIC_IMPORT)
					stack.push(child);
			}
		}
		return false;
	}

	private final List<PendingReport> pendingReports = new ArrayList<>();
	/** {@link #shortNameTaken} by qualified name, worked out once per file. */
	private final Map<String, ScopeLookup> shortNameUses = new HashMap<>();
	private final Map<String, Boolean> siblingSources = new HashMap<>();
	private final Set<String> fileTypeNames = new HashSet<>(), imports = new HashSet<>();
	/** {@link #writesUnimportedR}, worked out once per file when first needed. */
	@Nullable
	private Boolean writesUnimportedR;
	/** The file's bare names ({@link #collectBareNames}), collected once per file when first needed. */
	@Nullable
	private Map<String, List<DetailAST>> bareNames;
	@Nonnull
	private Set<String> ignoredAnnotations = Set.of(DEFAULT_IGNORED_ANNOTATIONS.split(","));
	@Nullable
	private String packageName;
	@Nullable
	private VariableScope variableScope;

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		fileTypeNames.clear();
		imports.clear();
		pendingReports.clear();
		shortNameUses.clear();
		siblingSources.clear();
		bareNames = null;
		packageName = null;
		writesUnimportedR = null;

		// a comments-only or empty file has no compilation unit, so checkstyle passes a null root
		if (rootAST == null)
			return;

		packageName = AstText.getPackageName(rootAST);
		imports.addAll(importsOf(rootAST));
		collectFileTypeNames(rootAST, fileTypeNames);
		variableScope = new VariableScope(
				rootAST, packageName, name -> ReflectionUtil.resolveClassName(name, packageName, imports)
		);
	}

	/**
	 * Logs the reports held back while the file was visited, except a name whose simple name another
	 * reported name of another type ({@link #typeKey}) shares, since only one of them could be imported,
	 * unless its simple name already names it where it is written. An Android {@code R} kept qualified
	 * on purpose ({@link AndroidModule#keepsQualified}) neither holds a name back nor is held back.
	 */
	@Override
	public void finishTree(@Nullable DetailAST rootAST) {
		final var namesBySimpleName = new HashMap<String, Set<String>>();
		for (var report : pendingReports) {
			if (!MSG_KEY_R_WARNING.equals(report.msgKey())) {
				namesBySimpleName.computeIfAbsent(AstText.simpleName(report.qualifiedName()), name -> new HashSet<>())
						.add(typeKey(report.qualifiedName()));
			}
		}
		for (var report : pendingReports) {
			final var heldBack = !report.bindsItself()
					&& !MSG_KEY_R_WARNING.equals(report.msgKey())
					&& namesBySimpleName.get(AstText.simpleName(report.qualifiedName())).size() > 1;
			if (heldBack)
				continue;
			if (MSG_KEY.equals(report.msgKey()))
				log(report.anchor(), MSG_KEY, report.qualifiedName());
			else
				logWarning(report.anchor(), report.msgKey(), report.qualifiedName());
		}
	}

	/**
	 * Flags the expression qualifier {@code qualifier}, whose resolvable part {@code name} heads,
	 * with a warning when {@code fieldUnread} leaves unproven whether that part ends there.
	 */
	private void flagExpressionQualifier(@Nonnull DetailAST qualifier, @Nonnull DetailAST name, boolean fieldUnread) {
		if (isClassLiteral(qualifier) && insideIgnoredAnnotation(qualifier))
			return;
		final var prefix = FullIdent.createFullIdent(name).getText();
		if (throughUnnamedPackageType(prefix))
			return;
		final var binding = variableScope.lookupType(qualifier, prefix, this::siblingSource);
		if (binding == TypeBinding.OTHER)
			return;
		// a class literal and a constructor reference name a type outright, but any other qualifier
		// is an ambiguous name, which a variable of the shortened name would take over (JLS 6.5.2)
		final var namesType = isClassLiteral(qualifier) || isConstructorReference(qualifier);
		// the written name's head is ambiguous too: a variable named like it makes the whole name a
		// field access, not a qualified type
		final var variable = namesType
				? ScopeLookup.ABSENT
				: ScopeLookup.anyOf(
						variableScope.lookupVariable(qualifier, prefix.substring(0, prefix.indexOf('.'))),
						variableScope.lookupVariable(qualifier, AstText.simpleName(prefix))
				);
		if (variable == ScopeLookup.FOUND)
			return;
		if (binding != TypeBinding.UNKNOWN && variable == ScopeLookup.ABSENT && !fieldUnread)
			logReported(qualifier, prefix, binding);
		else
			report(qualifier, binding, MSG_KEY_WARNING, prefix);
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.ANNOTATION,
				TokenTypes.DOT,
				TokenTypes.EXTENDS_CLAUSE,
				TokenTypes.IMPLEMENTS_CLAUSE,
				TokenTypes.LITERAL_NEW,
				TokenTypes.LITERAL_THROWS,
				TokenTypes.METHOD_CALL,
				TokenTypes.METHOD_REF,
				TokenTypes.TYPE,
				TokenTypes.TYPE_ARGUMENTS
		};
	}

	/** Whether {@code node} sits inside the arguments of an annotation {@link #namesIgnoredAnnotation} matches. */
	@CheckReturnValue
	private boolean insideIgnoredAnnotation(@Nonnull DetailAST node) {
		for (var ancestor = node.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
			if (ancestor.getType() == TokenTypes.ANNOTATION && namesIgnoredAnnotation(ancestor))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code qualifiedName}'s leading segment names a type already in
	 * scope rather than a package, making the whole a nested-type reference
	 * ({@code Map.Entry} with {@code Map} imported) rather than a fully-qualified
	 * name. A dotted name whose leading {@code pkg.Class} prefix loads from the
	 * classpath is a genuine FQN and returns {@code false} even when its leading
	 * segment collides with an in-scope type name (reflection wins). A name deeper
	 * than {@link #MAX_RESOLVABLE_DOTS} is treated as an FQN without a reflection
	 * scan.
	 */
	@CheckReturnValue
	private boolean isNestedThroughType(@Nonnull String qualifiedName) {
		final var firstDot = qualifiedName.indexOf('.');
		if (firstDot < 0)
			return false;
		if (qualifiedName.chars().filter(c -> c == '.').count() > MAX_RESOLVABLE_DOTS)
			return false;
		if (!rootNamesTypeInScope(qualifiedName.substring(0, firstDot)))
			return false;
		return resolvableTypePrefix(qualifiedName) == null;
	}

	/** Flags the type-position name {@code name} heads, logged at {@code anchor}. */
	private void logQualifiedType(@Nonnull DetailAST anchor, @Nonnull DetailAST name) {
		final var qualifiedName = qualifiedName(name);
		if (namesEnclosingType(anchor, qualifiedName) || throughUnnamedPackageType(qualifiedName))
			return;
		if (isNestedThroughType(qualifiedName)) {
			final var lastDot = qualifiedName.lastIndexOf('.');
			logWarning(
					anchor, MSG_KEY_NESTED, qualifiedName.substring(0, lastDot), qualifiedName.substring(lastDot + 1)
			);
			return;
		}
		final var binding = variableScope.lookupType(anchor, qualifiedName, this::siblingSource);
		if (binding == TypeBinding.UNKNOWN)
			report(anchor, binding, MSG_KEY_WARNING, qualifiedName);
		else if (binding != TypeBinding.OTHER)
			logReported(anchor, qualifiedName, binding);
	}

	/**
	 * Reports {@code qualifiedName} at {@code anchor}, whose simple name reads as {@code binding} there:
	 * an error, a warning for an Android {@code R} the project never imports
	 * ({@link AndroidModule#keepsQualified}), or nothing for one whose short name the app's own
	 * {@code R} takes ({@link AndroidModule#appRTakesName}). Where the simple name binds nothing, the
	 * import shortening it needs must not change what the name reads as elsewhere in the file
	 * ({@link #shortNameTaken}): nothing is reported where it provably would, and a warning where it
	 * may. That import must spell the canonical name, so a member type written through a type that
	 * inherits it ({@link ReflectionUtil#inheritedMemberCanonicalName}) is a warning too, as is one
	 * written through a class whose member types cannot be read, which may be either, and one whose
	 * annotation the tree would lose ({@link #shorteningHidesAnnotation}).
	 */
	private void logReported(@Nonnull DetailAST anchor, @Nonnull String qualifiedName, @Nonnull TypeBinding binding) {
		if (SourceRootImports.R.equals(AstText.simpleName(qualifiedName))) {
			final var module = AndroidModule.of(getFilePath());
			if (module.appRTakesName(() -> writesUnimportedR(anchor)))
				return;
			if (module.keepsQualified(qualifiedName)) {
				report(anchor, binding, MSG_KEY_R_WARNING, qualifiedName);
				return;
			}
		}
		final var taken = binding == TypeBinding.NONE
				? shortNameUses.computeIfAbsent(qualifiedName, name -> shortNameTaken(anchor, name))
				: ScopeLookup.ABSENT;
		final var canonical = taken == ScopeLookup.ABSENT && binding == TypeBinding.NONE
				? ReflectionUtil.inheritedMemberCanonicalName(qualifiedName, packageName)
				: null;
		if (ReflectionUtil.UNKNOWN_TYPE_KEY.equals(canonical) || taken == ScopeLookup.UNKNOWN)
			report(anchor, binding, MSG_KEY_WARNING, qualifiedName);
		else if (canonical != null)
			report(anchor, binding, MSG_KEY_NONCANONICAL_WARNING, qualifiedName);
		else if (taken == ScopeLookup.ABSENT) {
			final var msgKey = shorteningHidesAnnotation(anchor) ? MSG_KEY_ANNOTATED_WARNING : MSG_KEY;
			report(anchor, binding, msgKey, qualifiedName);
		}
	}

	/**
	 * Whether {@code annotation} names a type {@code ignoredAnnotations} lists, matched by name: that
	 * name written out, or its simple name brought in by a single-type import of it, an on-demand
	 * import of its package or this file being in its package, with no other type of the name
	 * taking it over there ({@link VariableScope#lookupType}).
	 */
	@CheckReturnValue
	private boolean namesIgnoredAnnotation(@Nonnull DetailAST annotation) {
		final var name = FullIdent.createFullIdent(annotation.getFirstChild().getNextSibling()).getText();
		final var filePackage = packageName == null ? "" : packageName;
		for (var listed : ignoredAnnotations) {
			if (listed.equals(name))
				return true;
			if (!AstText.simpleName(listed).equals(name))
				continue;
			final var listedPackage = NullnessFamily.packageOf(listed);
			final var brought = imports.contains(listed) || imports.contains(listedPackage + ".*")
					|| listedPackage.equals(filePackage);
			if (brought && variableScope.lookupType(annotation, listed, this::siblingSource) != TypeBinding.OTHER)
				return true;
		}
		return false;
	}

	/** Holds back reporting {@code qualifiedName} at {@code anchor} with {@code msgKey} until the file ends ({@link #finishTree}). */
	private void report(
			@Nonnull DetailAST anchor,
			@Nonnull TypeBinding binding,
			@Nonnull String msgKey,
			@Nonnull String qualifiedName
	) {
		pendingReports.add(new PendingReport(anchor, binding == TypeBinding.ITSELF, msgKey, qualifiedName));
	}

	@CheckReturnValue
	private boolean rootNamesTypeInScope(@Nonnull String root) {
		return fileTypeNames.contains(root)
				|| ReflectionUtil.resolveClassName(root, packageName, imports) != null
				|| siblingSource(root);
	}

	/**
	 * Sets the fully qualified names of the annotations whose class literal arguments are never
	 * flagged, such as jia's {@code com.etk2000.jia.Import}.
	 * <p>Called by Checkstyle via reflection when {@code ignoredAnnotations} is set in the config.</p>
	 */
	public void setIgnoredAnnotations(@Nonnull String... annotations) {
		ignoredAnnotations = Set.copyOf(List.of(annotations));
	}

	/**
	 * Whether a single-type import of {@code qualifiedName}, whose simple name binds nothing where the
	 * file at {@code node} reports it, would change what that simple name reads as elsewhere in the
	 * file. FOUND where a bare use of it provably reads as another type a type-import-on-demand brings
	 * in, which the import would take over (JLS 6.4.1); UNKNOWN where one may: a bare use the
	 * on-demand imports that cannot be read may bind, one binding nothing visible (a generated
	 * same-package class), one in a scope that depends on a class that cannot be read, and a name whose
	 * head is no package but a type that does not resolve, which leaves nothing to import; ABSENT
	 * otherwise. A bare use bound by a scope of the file (a type parameter, a local or member type, an
	 * inherited member type) outranks the import, and a type of the file's own package outranks every
	 * on-demand import ({@link #inFilePackage}), so neither counts.
	 */
	@CheckReturnValue
	@Nonnull
	private ScopeLookup shortNameTaken(@Nonnull DetailAST node, @Nonnull String qualifiedName) {
		final var head = qualifiedName.substring(0, qualifiedName.indexOf('.'));
		if (!JavaNaming.looksLikePackage(head) && resolvableTypePrefix(qualifiedName) == null)
			return ScopeLookup.UNKNOWN;
		if (inFilePackage(packageName, qualifiedName))
			return ScopeLookup.ABSENT;
		if (bareNames == null) {
			bareNames = new HashMap<>();
			collectBareNames(AstQuery.fileRoot(node), bareNames);
		}
		final var simpleName = AstText.simpleName(qualifiedName);
		var taken = ScopeLookup.ABSENT;
		for (var use : bareNames.getOrDefault(simpleName, List.of())) {
			final var variable = nameRole(use) == NameRole.AMBIGUOUS
					? variableScope.lookupVariable(use, simpleName)
					: ScopeLookup.ABSENT;
			if (variable == ScopeLookup.FOUND)
				continue;
			final var binding = variableScope.lookupType(use, qualifiedName, this::siblingSource);
			if (binding == TypeBinding.ITSELF || binding == TypeBinding.OTHER)
				continue;
			final var onDemand =
					binding == TypeBinding.NONE ? variableScope.onDemandTypeLookup(simpleName) : ScopeLookup.UNKNOWN;
			if (onDemand == ScopeLookup.FOUND && variable == ScopeLookup.ABSENT)
				return ScopeLookup.FOUND;
			taken = ScopeLookup.UNKNOWN;
		}
		return taken;
	}

	/**
	 * Whether a source file of {@code simpleName} other than the checked file ({@link #isNamedAfter})
	 * sits beside it ({@link #siblingSourceFileExists}), worked out once per file.
	 */
	@CheckReturnValue
	private boolean siblingSource(@Nonnull String simpleName) {
		return siblingSources.computeIfAbsent(
				simpleName, name -> !isNamedAfter(getFilePath(), name) && siblingSourceFileExists(name)
		);
	}

	/**
	 * Whether {@code qualifiedName}, written in a file of the unnamed package, starts with a class of
	 * that package that loads, so that it names a member type of that class, which no import can name
	 * (JLS 7.5).
	 */
	@CheckReturnValue
	private boolean throughUnnamedPackageType(@Nonnull String qualifiedName) {
		return packageName == null
				&& ReflectionUtil.isResolvableClass(qualifiedName.substring(0, qualifiedName.indexOf('.')));
	}

	/**
	 * The type {@code qualifiedName} names, as one name per type: the canonical name of a member type
	 * written through a type that inherits it ({@link ReflectionUtil#inheritedMemberCanonicalName}),
	 * or else {@code qualifiedName} as written.
	 */
	@CheckReturnValue
	@Nonnull
	private String typeKey(@Nonnull String qualifiedName) {
		final var canonical = ReflectionUtil.inheritedMemberCanonicalName(qualifiedName, packageName);
		return canonical == null || ReflectionUtil.UNKNOWN_TYPE_KEY.equals(canonical) ? qualifiedName : canonical;
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		for (var site : sitesOf(ast)) {
			if (site.expression())
				flagExpressionQualifier(site.anchor(), site.name(), site.fieldUnread());
			else
				logQualifiedType(site.anchor(), site.name());
		}
	}

	/**
	 * Whether the file {@code node} sits in writes an unbound bare {@code R} ({@link #writesBareR}) while no
	 * single-type import binds the name, so that {@code R} is one of its package or an on-demand import.
	 */
	@CheckReturnValue
	private boolean writesUnimportedR(@Nonnull DetailAST node) {
		if (writesUnimportedR == null) {
			writesUnimportedR = !variableScope.importsSingleType(SourceRootImports.R)
					&& writesBareR(AstQuery.fileRoot(node), variableScope);
		}
		return writesUnimportedR;
	}
}