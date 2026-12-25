package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNullElse;
import static java.util.stream.Collectors.toUnmodifiableSet;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.jetbrains.annotations.VisibleForTesting;

/**
 * Enforces the main-code annotation rules on test code: a nullness annotation on every non-primitive
 * parameter of a helper method, {@code @ParameterizedTest} or constructor, on a helper's return
 * type, on every field but a {@code final} one with an inline value, and on every record component;
 * and {@code @CheckReturnValue} on a helper returning a value without side effects. Tests, lifecycle
 * methods, overrides and the providers a {@code @MethodSource} names are left alone. Only files
 * whose path matches {@link #setTestPathPattern} are test code.
 */
public class TestCodeAnnotationsCheck extends AbstractAstCheck {
	/**
	 * The annotation a fix writes, as the file can spell it: {@code importToAdd} is null when the
	 * file already imports {@code name}. {@code refusal} is non-null when the file cannot spell it,
	 * and says why.
	 */
	public record AnnotationChoice(@Nonnull String name, @Nullable String importToAdd, @Nullable Refusal refusal) {}

	/**
	 * What the file says about itself before any method is classified: the single-type imports by
	 * simple name in file order, with the names a family's on-demand import spells; the names two
	 * families' on-demand imports both spell, which no single-type import settles; the methods a
	 * {@code @MethodSource} names; for each {@code @MethodSource} value the file alone cannot read,
	 * the text the name of the method it names ends with ({@link MethodSourceConstants#suffixOf}); the
	 * annotation family a fix writes from; and the {@code @CheckReturnValue} it writes, null when
	 * neither that family nor {@code javax.annotation} has one on the classpath.
	 */
	public record FileFacts(
			@Nonnull Map<String, String> imports,
			@Nonnull Set<String> ambiguous,
			@Nonnull Set<String> providers,
			@Nonnull Set<String> unreadProviderSuffixes,
			@Nonnull NullnessFamily family,
			@Nullable String checkReturnValue
	) {}

	/** Why a file cannot spell the annotation a fix would write. */
	public enum Refusal {
		/** Another type already owns its simple name there, or two on-demand imports both spell it. */
		NAME_TAKEN,
		/**
		 * The family has no {@code CheckReturnValue} on the classpath (JSpecify and the Checker
		 * Framework have none, and a family whose non-null annotation loads without it, such as
		 * {@code org.jetbrains.annotations} before version 25, has none there either), and
		 * {@code javax.annotation}'s, the fallback, does not load either.
		 */
		UNAVAILABLE
	}

	/**
	 * A missing annotation the check reports on {@code declaration}: a method, field, parameter or
	 * record component. {@code ownLine} when it goes on a line of its own above the declaration (a
	 * method or field), otherwise inline before it.
	 */
	public record MissingAnnotation(
			@Nonnull DetailAST declaration,
			boolean ownLine,
			@Nonnull AnnotationChoice annotation
	) {}

	private enum MethodKind {
		EXEMPT,
		HELPER,
		PARAMETERIZED_TEST
	}

	private static final int CHECK_RETURN_VALUE_ROLE = 2;
	private static final int NONNULL_ROLE = 0;
	private static final int NULLABLE_ROLE = 1;
	private static final int[] TOKENS =
			{TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF, TokenTypes.RECORD_COMPONENT_DEF, TokenTypes.VARIABLE_DEF};
	/** The simple names a {@code @CheckReturnValue} of a family found on the classpath may have, the first loading one taken. */
	private static final List<String> DISCOVERED_CHECK_RETURN_VALUE_NAMES = List.of("CheckReturnValue", "CheckResult");
	/** The simple names a non-null annotation of a family found on the classpath may have, the first loading one taken. */
	private static final List<String> DISCOVERED_NONNULL_NAMES = List.of("NonNull", "Nonnull", "NotNull");
	/**
	 * The families this check knows, ahead of any it finds the project using, in the order a file
	 * importing none breaks a tie in: among those whose non-null annotation loads, the one its source
	 * root imports most, the earliest here on a tie or when the root imports none.
	 * {@code android.support.annotation} is the predecessor of {@code androidx.annotation}, so it
	 * follows it. JSpecify and the Checker Framework have no {@code @CheckReturnValue} of their own.
	 */
	@VisibleForTesting
	static final List<NullnessFamily> KNOWN_FAMILIES = List.of(
			new NullnessFamily(
					"androidx.annotation.NonNull", "androidx.annotation.Nullable", "androidx.annotation.CheckResult"
			),
			new NullnessFamily(
					"android.support.annotation.NonNull",
					"android.support.annotation.Nullable",
					"android.support.annotation.CheckResult"
			),
			new NullnessFamily(
					"javax.annotation.Nonnull", "javax.annotation.Nullable", "javax.annotation.CheckReturnValue"
			),
			new NullnessFamily(
					"org.jetbrains.annotations.NotNull",
					"org.jetbrains.annotations.Nullable",
					"org.jetbrains.annotations.CheckReturnValue"
			),
			new NullnessFamily("org.jspecify.annotations.NonNull", "org.jspecify.annotations.Nullable", null),
			new NullnessFamily(
					"org.checkerframework.checker.nullness.qual.NonNull",
					"org.checkerframework.checker.nullness.qual.Nullable",
					null
			)
	);
	/**
	 * A {@code src/test/} directory that is the file's last {@code src} directory, so a checkout that
	 * itself sits under some {@code src/test/} does not make its main sources test code.
	 */
	private static final Pattern DEFAULT_TEST_PATH =
			Pattern.compile("[\\\\/]src[\\\\/]test[\\\\/](?!.*[\\\\/]src[\\\\/])");
	/** The packages of {@link #KNOWN_FAMILIES}, which no family found on the classpath may come from. */
	private static final Set<String> KNOWN_PACKAGES =
			KNOWN_FAMILIES.stream().map(NullnessFamily::packageName).collect(toUnmodifiableSet());
	private static final Set<String> CHECK_RETURN_VALUE_NAMES = Set.of("CheckResult", "CheckReturnValue");
	private static final Set<String> EXEMPT_ANNOTATIONS = Set.of(
			"After", "AfterAll", "AfterClass", "AfterEach", "AfterGroups", "AfterMethod", "AfterSuite", "AfterTest",
			"Before", "BeforeAll", "BeforeClass", "BeforeEach", "BeforeGroups", "BeforeMethod", "BeforeSuite", "BeforeTest",
			"DataProvider", "Override", "Parameters", "RepeatedTest", "Test", "TestFactory", "TestTemplate"
	);
	/** The class-level defaults covering every nullness site, returns and fields included. */
	private static final Set<String> NONNULL_BY_DEFAULT_NAMES = Set.of("NotNullByDefault");
	/** The class-level defaults covering parameters, and so record components, which are parameters of the canonical constructor. */
	private static final Set<String> NONNULL_PARAMETERS_BY_DEFAULT_NAMES =
			Set.of("NotNullByDefault", "ParametersAreNonnullByDefault");
	private static final Set<String> NULLNESS_NAMES =
			Set.of("CheckForNull", "NonNull", "Nonnull", "NotNull", "Nullable");
	private static final Set<String> PARAMETERIZED_TEST = Set.of("ParameterizedTest");
	/** The simple name of a family's nullable annotation. */
	private static final String NULLABLE = "Nullable";
	/** The simple names a family's annotations go by ({@link SourceRootImports}). */
	static final Set<String> ROLE_NAMES = Stream.of(
			DISCOVERED_CHECK_RETURN_VALUE_NAMES, DISCOVERED_NONNULL_NAMES, List.of(NULLABLE)
	)
			.flatMap(List::stream)
			.collect(toUnmodifiableSet());
	/** The {@code @CheckReturnValue} standing in for a family's own when it has none ({@link #checkReturnValueOf}). */
	private static final String JAVAX_CHECK_RETURN_VALUE = "javax.annotation.CheckReturnValue";
	private static final String METHOD_SOURCE = "MethodSource";
	private static final String MSG_CHECK_RETURN_VALUE = "test.code.annotations.check.return.value";
	private static final String MSG_NULLNESS = "test.code.annotations.nullness";
	private static final String MSG_NULLNESS_CONSTRUCTOR = "test.code.annotations.nullness.constructor";
	private static final String MSG_NULLNESS_FIELD = "test.code.annotations.nullness.field";
	private static final String MSG_NULLNESS_RECORD_COMPONENT = "test.code.annotations.nullness.record.component";
	private static final String MSG_NULLNESS_RETURN = "test.code.annotations.nullness.return";

	/** Adds {@code value}, or each element when it is an array initializer, to {@code values}. */
	private static void addValues(@Nonnull DetailAST value, @Nonnull List<DetailAST> values) {
		if (value.getType() != TokenTypes.ANNOTATION_ARRAY_INIT) {
			values.add(value);
			return;
		}
		for (var element = value.getFirstChild(); element != null; element = element.getNextSibling()) {
			if (element.getType() != TokenTypes.COMMA && element.getType() != TokenTypes.RCURLY)
				values.add(element);
		}
	}

	/**
	 * Whether a declaration with {@code modifiers} (or record component annotations) and
	 * {@code type} carries a nullness annotation, or an enclosing type defaults it with one of
	 * {@code defaults}.
	 */
	@CheckReturnValue
	private static boolean annotatedOrDefaulted(
			@Nonnull DetailAST modifiers, @Nonnull DetailAST type, @Nonnull Set<String> defaults
	) {
		return hasAnnotation(modifiers, NULLNESS_NAMES) || hasTypeUseNullness(type)
				|| enclosingTypeHasAnnotation(modifiers, defaults);
	}

	/**
	 * The annotations of {@code candidates} in {@code pkg}, each once, which an on-demand import of
	 * it spells.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> annotationsIn(@Nonnull String pkg, @Nonnull List<NullnessFamily> candidates) {
		final var annotations = new LinkedHashSet<String>();
		for (var family : candidates) {
			for (var role : family.roles()) {
				if (pkg.equals(NullnessFamily.packageOf(role)))
					annotations.add(role);
			}
		}
		return annotations;
	}

	/**
	 * The {@code @CheckReturnValue} a file writing from {@code family} writes: its own, unless it has
	 * none or its non-null annotation loads without it (an {@code org.jetbrains.annotations} older
	 * than 25, say), where {@code javax.annotation}'s stands in when it loads and nothing does
	 * otherwise. A classpath on which the family does not load at all says nothing about its version,
	 * so the family's own stands.
	 */
	@CheckReturnValue
	@Nullable
	private static String checkReturnValueOf(@Nonnull NullnessFamily family, @Nonnull Predicate<String> loads) {
		final var own = family.checkReturnValue();
		if (own != null && (!loads.test(family.nonNull()) || loads.test(own)))
			return own;
		return loads.test(JAVAX_CHECK_RETURN_VALUE) ? JAVAX_CHECK_RETURN_VALUE : null;
	}

	/**
	 * The annotation playing {@code role} in the {@linkplain FileFacts#family family} a fix writes
	 * from. Refused when the file cannot spell it: another type owns its simple name there, an import
	 * from another package or an on-demand import of another family spells it too, or no family on
	 * the classpath has a {@code @CheckReturnValue}.
	 */
	@CheckReturnValue
	@Nonnull
	private static AnnotationChoice choose(@Nonnull FileFacts facts, int role) {
		final var fqcn = switch (role) {
			case CHECK_RETURN_VALUE_ROLE -> facts.checkReturnValue();
			case NONNULL_ROLE -> facts.family().nonNull();
			default -> facts.family().nullable();
		};
		if (fqcn == null) {
			return new AnnotationChoice(
					AstText.simpleName(requireNonNullElse(facts.family().checkReturnValue(), JAVAX_CHECK_RETURN_VALUE)),
					null,
					Refusal.UNAVAILABLE
			);
		}
		final var name = AstText.simpleName(fqcn);
		final var imported = facts.imports().get(name);
		if (facts.ambiguous().contains(name) || imported != null && !imported.equals(fqcn))
			return new AnnotationChoice(name, null, Refusal.NAME_TAKEN);
		return new AnnotationChoice(name, imported == null ? fqcn : null, null);
	}

	/**
	 * Whether {@code scope} compares {@code name} with {@code null}, or, for a {@code field}, also
	 * compares {@code this.name} with it or assigns or initializes either to it.
	 */
	@CheckReturnValue
	private static boolean comparedWithNull(@Nonnull DetailAST scope, @Nonnull String name, boolean field) {
		final Predicate<DetailAST> isOperation = ast -> switch (ast.getType()) {
			case TokenTypes.ASSIGN -> field;
			case TokenTypes.EQUAL, TokenTypes.NOT_EQUAL -> true;
			default -> false;
		};
		for (var operation : AstQuery.collectMatching(scope, isOperation)) {
			var sawName = operation.getParent().getType() == TokenTypes.VARIABLE_DEF
					&& name.equals(operation.getParent().findFirstToken(TokenTypes.IDENT).getText());
			var sawNull = false;
			for (var operand = operation.getFirstChild(); operand != null; operand = operand.getNextSibling()) {
				final var unwrapped = AstQuery.unwrapParensAndExpr(operand);
				if (unwrapped == null)
					continue;

				sawName |= names(unwrapped, name, field);
				sawNull |= unwrapped.getType() == TokenTypes.LITERAL_NULL;
			}
			if (sawName && sawNull)
				return true;
		}
		return false;
	}

	/**
	 * A family found from {@code nonNull} and {@code nullable}, whose {@code @CheckReturnValue} is
	 * the first of {@link #DISCOVERED_CHECK_RETURN_VALUE_NAMES} that {@code loads} in the package of
	 * {@code nonNull}, else none.
	 */
	@CheckReturnValue
	@Nonnull
	private static NullnessFamily discovered(
			@Nonnull String nonNull, @Nonnull String nullable, @Nonnull Predicate<String> loads
	) {
		return new NullnessFamily(
				nonNull,
				nullable,
				firstLoading(NullnessFamily.packageOf(nonNull), DISCOVERED_CHECK_RETURN_VALUE_NAMES, loads)
		);
	}

	/**
	 * The families the files of a source root use that this check does not know, each found from a
	 * package {@code rootImports} names (an import of a role name from it, or of all of it) where
	 * both a non-null annotation ({@link #DISCOVERED_NONNULL_NAMES}) and a {@code Nullable} load as
	 * annotation types; an import alone, of a type that does not load, never makes one. Its
	 * {@code @CheckReturnValue} is the first of {@link #DISCOVERED_CHECK_RETURN_VALUE_NAMES} that
	 * loads, else none. In package order.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<NullnessFamily> discoveredFamilies(
			@Nonnull Predicate<String> loads, @Nonnull SourceRootImports rootImports
	) {
		final var families = new ArrayList<NullnessFamily>();
		for (var pkg : rootImports.packages()) {
			final var nullable = pkg + '.' + NULLABLE;
			if (KNOWN_PACKAGES.contains(pkg) || !loads.test(nullable))
				continue;

			final var nonNull = firstLoading(pkg, DISCOVERED_NONNULL_NAMES, loads);
			if (nonNull != null)
				families.add(discovered(nonNull, nullable, loads));
		}
		return families;
	}

	/**
	 * Whether a type enclosing {@code ast} carries an annotation named in {@code names}, so a
	 * class-level default covers the members below it.
	 */
	@CheckReturnValue
	private static boolean enclosingTypeHasAnnotation(@Nonnull DetailAST ast, @Nonnull Set<String> names) {
		for (var parent = ast.getParent(); parent != null; parent = parent.getParent()) {
			switch (parent.getType()) {
				case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF, TokenTypes.INTERFACE_DEF,
				     TokenTypes.RECORD_DEF -> {
					if (hasAnnotation(parent.findFirstToken(TokenTypes.MODIFIERS), names))
						return true;
				}
				default -> {
				}
			}
		}
		return false;
	}

	/**
	 * What the check and its fixer both read off {@code root}, the file at {@code path}, before
	 * classifying any method. Null when the file imports no annotation family and none loads, so no
	 * annotation can be written and nothing is reported.
	 */
	@CheckReturnValue
	@Nullable
	public static FileFacts factsOf(@Nonnull DetailAST root, @Nullable String path) {
		return factsOf(root, ReflectionUtil::isAnnotationType, SourceRootImports.of(path));
	}

	/**
	 * {@link #factsOf(DetailAST, String)}, with {@code loads} saying which annotation types the
	 * classpath holds and {@code rootImports} what the file's source root imports.
	 */
	@CheckReturnValue
	@Nullable
	@VisibleForTesting
	static FileFacts factsOf(
			@Nonnull DetailAST root, @Nonnull Predicate<String> loads, @Nonnull SourceRootImports rootImports
	) {
		final var ideFamily = ideFamily(loads, rootImports.ide());
		final var candidates = new ArrayList<>(KNOWN_FAMILIES);
		candidates.addAll(discoveredFamilies(loads, rootImports));
		if (ideFamily != null && !candidates.contains(ideFamily))
			candidates.add(ideFamily);
		final var ambiguous = new HashSet<String>();
		final var imports = new LinkedHashMap<String, String>();
		final var singleType = new HashSet<String>();
		var otherOnDemand = false;
		for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.IMPORT)
				continue;

			final var name = child.getFirstChild();
			final var qualifier = AstText.dottedName(name.getFirstChild());
			final var simpleName = name.getLastChild().getText();
			if (!"*".equals(simpleName)) {
				// a single-type import shadows every on-demand one (JLS 6.4.1)
				if (singleType.add(simpleName))
					imports.put(simpleName, qualifier + '.' + simpleName);
			}
			else {
				final var spelled = annotationsIn(qualifier, candidates);
				for (var fqcn : spelled) {
					final var familyName = AstText.simpleName(fqcn);
					final var earlier = imports.putIfAbsent(familyName, fqcn);
					if (earlier != null && !earlier.equals(fqcn))
						ambiguous.add(familyName);
				}
				// the JDK's own packages declare no type named after a role
				otherOnDemand |= spelled.isEmpty() && !qualifier.startsWith(JavaNaming.JDK_PACKAGE_PREFIX);
			}
		}
		// a name only an on-demand import spells is ambiguous once another on-demand import may spell it
		// too: two families' imports, or one of a package whose types are unknown here
		for (var entry : imports.entrySet()) {
			if (otherOnDemand && !singleType.contains(entry.getKey()))
				ambiguous.add(entry.getKey());
		}
		ambiguous.removeAll(singleType);

		final var family = familyOf(imports, candidates, ideFamily, loads, rootImports);
		if (family == null)
			return null;
		final var providers = new HashSet<String>();
		final var unreadSuffixes = new HashSet<String>();
		for (var annotation : AstQuery.collectMatching(root, ast -> ast.getType() == TokenTypes.ANNOTATION)) {
			if (METHOD_SOURCE.equals(AstText.annotationName(annotation)))
				readProviders(annotation, singleType, providers, unreadSuffixes);
		}
		return new FileFacts(imports, ambiguous, providers, unreadSuffixes, family, checkReturnValueOf(family, loads));
	}

	/**
	 * The family a file writes from: the one an annotation of which the first of {@code imports}
	 * names; else of the {@code candidates} whose non-null annotation {@code loads}, the one
	 * {@code rootImports} counts most imports of, the earliest on a tie; else, when the root imports
	 * none of those, {@code ideFamily}, the one the IDE is set to write, so code a fix committed
	 * outweighs one machine's setting; else the earliest of those candidates; else null.
	 */
	@CheckReturnValue
	@Nullable
	private static NullnessFamily familyOf(
			@Nonnull Map<String, String> imports,
			@Nonnull List<NullnessFamily> candidates,
			@Nullable NullnessFamily ideFamily,
			@Nonnull Predicate<String> loads,
			@Nonnull SourceRootImports rootImports
	) {
		for (var fqcn : imports.values()) {
			for (var family : candidates) {
				if (family.roles().contains(fqcn))
					return family;
			}
		}

		NullnessFamily mostUsed = null;
		var mostUsedCount = 0;
		for (var family : candidates) {
			final var count = rootImports.count(family);
			if (count > mostUsedCount && loads.test(family.nonNull())) {
				mostUsed = family;
				mostUsedCount = count;
			}
		}
		if (mostUsed != null)
			return mostUsed;
		if (ideFamily != null)
			return ideFamily;

		for (var family : candidates) {
			if (loads.test(family.nonNull()))
				return family;
		}
		return null;
	}

	/** The first of {@code names} in {@code pkg} that {@code loads}, by fully qualified name, or null. */
	@CheckReturnValue
	@Nullable
	private static String firstLoading(
			@Nonnull String pkg, @Nonnull List<String> names, @Nonnull Predicate<String> loads
	) {
		for (var name : names) {
			final var fqcn = pkg + '.' + name;
			if (loads.test(fqcn))
				return fqcn;
		}
		return null;
	}

	@CheckReturnValue
	private static boolean hasAnnotation(@Nullable DetailAST modifiers, @Nonnull Set<String> names) {
		if (modifiers == null)
			return false;
		for (var annotation : AstQuery.collectAnnotations(modifiers)) {
			if (names.contains(AstText.annotationName(annotation)))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code type} spells a nullness annotation as a type-use annotation on the parameter's
	 * own type ({@code java.lang.@Nonnull String}, {@code String @Nonnull []}). Type arguments are
	 * not walked, since an annotation on {@code List<@Nonnull String>} speaks for the element.
	 */
	@CheckReturnValue
	private static boolean hasTypeUseNullness(@Nonnull DetailAST type) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(type);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.ANNOTATION && NULLNESS_NAMES.contains(AstText.annotationName(node)))
				return true;
			if (node.getType() == TokenTypes.TYPE_ARGUMENTS)
				continue;

			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * The family the IDE is set to write ({@link IdeNullnessDefaults}), or null when it sets none, or
	 * either annotation does not load as an annotation type, or names one this check does not read as
	 * nullness, whose fix the check would keep reporting. The known family with both annotations it
	 * is when there is one, else one whose {@code @CheckReturnValue} is the first of
	 * {@link #DISCOVERED_CHECK_RETURN_VALUE_NAMES} loading beside its non-null annotation.
	 */
	@CheckReturnValue
	@Nullable
	private static NullnessFamily ideFamily(@Nonnull Predicate<String> loads, @Nullable IdeNullnessDefaults ide) {
		if (ide == null || !NULLNESS_NAMES.contains(AstText.simpleName(ide.notNull()))
				|| !NULLNESS_NAMES.contains(AstText.simpleName(ide.nullable()))
				|| !loads.test(ide.notNull()) || !loads.test(ide.nullable()))
			return null;
		for (var family : KNOWN_FAMILIES) {
			if (family.nonNull().equals(ide.notNull()) && family.nullable().equals(ide.nullable()))
				return family;
		}
		return discovered(ide.notNull(), ide.nullable(), loads);
	}

	/** Whether {@code variable} is a field: a member of a class body rather than a local. */
	@CheckReturnValue
	private static boolean isField(@Nonnull DetailAST variable) {
		return variable.getParent().getType() == TokenTypes.OBJBLOCK;
	}

	@CheckReturnValue
	private static boolean isPrimitive(@Nonnull DetailAST declaration, @Nonnull DetailAST type) {
		if (declaration.findFirstToken(TokenTypes.ELLIPSIS) != null
				|| type.findFirstToken(TokenTypes.ARRAY_DECLARATOR) != null)
			return false;
		return switch (type.getFirstChild().getType()) {
			case TokenTypes.LITERAL_BOOLEAN, TokenTypes.LITERAL_BYTE, TokenTypes.LITERAL_CHAR, TokenTypes.LITERAL_DOUBLE,
			     TokenTypes.LITERAL_FLOAT, TokenTypes.LITERAL_INT, TokenTypes.LITERAL_LONG, TokenTypes.LITERAL_SHORT -> true;
			default -> false;
		};
	}

	/** Whether {@code path} is test code under the default {@link #setTestPathPattern pattern}. */
	@CheckReturnValue
	public static boolean isTestPath(@Nonnull String path) {
		return DEFAULT_TEST_PATH.matcher(path).find();
	}

	@CheckReturnValue
	@Nonnull
	private static MethodKind kindOf(@Nonnull DetailAST method, @Nonnull FileFacts facts) {
		final var modifiers = method.findFirstToken(TokenTypes.MODIFIERS);
		if (hasAnnotation(modifiers, EXEMPT_ANNOTATIONS))
			return MethodKind.EXEMPT;
		// a bare @MethodSource names the test itself, whose own parameters stay checked
		if (hasAnnotation(modifiers, PARAMETERIZED_TEST))
			return MethodKind.PARAMETERIZED_TEST;
		return facts.providers().contains(nameOf(method)) || mayBeUnreadProvider(method, facts)
				? MethodKind.EXEMPT
				: MethodKind.HELPER;
	}

	/**
	 * Whether {@code method} may be the provider a {@code @MethodSource} value the file cannot read
	 * names: it returns a value, as a provider must, and its name ends with that value's
	 * {@linkplain FileFacts#unreadProviderSuffixes suffix}.
	 */
	@CheckReturnValue
	private static boolean mayBeUnreadProvider(@Nonnull DetailAST method, @Nonnull FileFacts facts) {
		if (method.findFirstToken(TokenTypes.TYPE).getFirstChild().getType() == TokenTypes.LITERAL_VOID)
			return false;
		final var name = nameOf(method);
		return facts.unreadProviderSuffixes().stream().anyMatch(name::endsWith);
	}

	/**
	 * The missing annotation the check reports at {@code (line, column)}, a 0-based line and
	 * code-point column: the first token of a method ({@code @CheckReturnValue}), of a parameter or
	 * of a record component, or the name of a method (its return type) or of a field. Null when
	 * nothing is missing there, or no family can be written ({@link #factsOf(DetailAST, String)}).
	 * {@code path} is the file's, whose source root may decide the family.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingAt(@Nonnull DetailAST root, int line, int column, @Nullable String path) {
		var top = root;
		while (top.getParent() != null)
			top = top.getParent();
		final var facts = factsOf(top, path);
		if (facts == null)
			return null;
		for (var declaration : AstQuery.collectMatching(top, ast -> TokenUtil.isOfType(ast, TOKENS))) {
			if (AstQuery.firstLine(declaration) - 1 > line || AstQuery.lastLine(declaration) - 1 < line)
				continue;

			final var name = declaration.findFirstToken(TokenTypes.IDENT);
			switch (declaration.getType()) {
				case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF -> {
					if (declaration.getType() == TokenTypes.METHOD_DEF && startsAt(declaration, line, column))
						return missingCheckReturnValue(declaration, facts);
					if (declaration.getType() == TokenTypes.METHOD_DEF && startsAt(name, line, column))
						return missingReturnNullness(declaration, facts);
					for (var parameter : parametersOf(declaration)) {
						if (startsAt(parameter, line, column))
							return missingNullness(declaration, parameter, facts);
					}
				}
				case TokenTypes.RECORD_COMPONENT_DEF -> {
					if (startsAt(declaration, line, column))
						return missingComponentNullness(declaration, facts);
				}
				default -> {
					if (isField(declaration) && startsAt(name, line, column))
						return missingFieldNullness(declaration, facts);
				}
			}
		}
		return null;
	}

	/**
	 * The {@code @CheckReturnValue} {@code method} is missing, or null when it has one, or need not:
	 * it is not a helper, returns nothing, has no body, an enclosing type carries the annotation, or
	 * its body may have a side effect by {@link AstQuery#isSideEffectFree}'s reading (any call,
	 * constructor, assignment or increment).
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingCheckReturnValue(@Nonnull DetailAST method, @Nonnull FileFacts facts) {
		final var body = method.findFirstToken(TokenTypes.SLIST);
		if (body == null || method.findFirstToken(TokenTypes.TYPE).getFirstChild().getType() == TokenTypes.LITERAL_VOID)
			return null;
		if (kindOf(method, facts) != MethodKind.HELPER
				|| hasAnnotation(method.findFirstToken(TokenTypes.MODIFIERS), CHECK_RETURN_VALUE_NAMES))
			return null;
		if (enclosingTypeHasAnnotation(method, CHECK_RETURN_VALUE_NAMES) || !AstQuery.isSideEffectFree(body))
			return null;
		return new MissingAnnotation(method, true, choose(facts, CHECK_RETURN_VALUE_ROLE));
	}

	/**
	 * The nullness annotation {@code component} is missing, or null when it has one, is primitive or
	 * an enclosing type defaults it to non-null. {@code @Nullable} when the record's body compares it
	 * with {@code null}, else {@code @Nonnull}.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingComponentNullness(@Nonnull DetailAST component, @Nonnull FileFacts facts) {
		final var type = component.findFirstToken(TokenTypes.TYPE);
		if (isPrimitive(component, type)
				|| annotatedOrDefaulted(
						component.findFirstToken(TokenTypes.ANNOTATIONS), type, NONNULL_PARAMETERS_BY_DEFAULT_NAMES
				))
			return null;
		final var body = component.getParent().getParent().findFirstToken(TokenTypes.OBJBLOCK);
		final var nullable = comparedWithNull(body, component.findFirstToken(TokenTypes.IDENT).getText(), true);
		return new MissingAnnotation(component, false, choose(facts, nullable ? NULLABLE_ROLE : NONNULL_ROLE));
	}

	/**
	 * The nullness annotation {@code field} is missing, or null when it has one, is primitive, is
	 * {@code final} with an inline value (implicitly so in an interface or annotation type), or an
	 * enclosing type defaults it to non-null. {@code @Nullable} when its type's body compares it with
	 * {@code null}, assigns it {@code null} or initializes it to {@code null}, else {@code @Nonnull}.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingFieldNullness(@Nonnull DetailAST field, @Nonnull FileFacts facts) {
		final var body = field.getParent();
		final var owner = body.getParent().getType();
		final var modifiers = field.findFirstToken(TokenTypes.MODIFIERS);
		final var isFinal = modifiers.findFirstToken(TokenTypes.FINAL) != null
				|| owner == TokenTypes.INTERFACE_DEF || owner == TokenTypes.ANNOTATION_DEF;
		if (isFinal && field.findFirstToken(TokenTypes.ASSIGN) != null)
			return null;
		final var type = field.findFirstToken(TokenTypes.TYPE);
		if (isPrimitive(field, type) || annotatedOrDefaulted(modifiers, type, NONNULL_BY_DEFAULT_NAMES))
			return null;
		final var nullable = comparedWithNull(body, field.findFirstToken(TokenTypes.IDENT).getText(), true);
		return new MissingAnnotation(field, true, choose(facts, nullable ? NULLABLE_ROLE : NONNULL_ROLE));
	}

	/**
	 * The nullness annotation {@code parameter} of {@code owner}, a method or constructor, is
	 * missing, or null when it has one, is primitive, an enclosing type defaults it to non-null, or
	 * {@code owner} is a method that is not a helper or parameterized test. {@code @Nullable} when
	 * the body compares the parameter with {@code null}, else {@code @Nonnull}.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingNullness(
			@Nonnull DetailAST owner, @Nonnull DetailAST parameter, @Nonnull FileFacts facts
	) {
		final var type = parameter.findFirstToken(TokenTypes.TYPE);
		// a receiver parameter (`Outer this`, `Outer Outer.this`) names no variable: it is the instance itself, never null
		if (parameter.findFirstToken(TokenTypes.IDENT) == null || isPrimitive(parameter, type))
			return null;
		if (owner.getType() == TokenTypes.METHOD_DEF && kindOf(owner, facts) == MethodKind.EXEMPT)
			return null;
		if (annotatedOrDefaulted(
				parameter.findFirstToken(TokenTypes.MODIFIERS), type, NONNULL_PARAMETERS_BY_DEFAULT_NAMES
		))
			return null;
		final var body = owner.findFirstToken(TokenTypes.SLIST);
		final var nullable = body != null
				&& comparedWithNull(body, parameter.findFirstToken(TokenTypes.IDENT).getText(), false);
		return new MissingAnnotation(parameter, false, choose(facts, nullable ? NULLABLE_ROLE : NONNULL_ROLE));
	}

	/**
	 * The nullness annotation the return type of {@code method} is missing, or null when it has one,
	 * returns {@code void} or a primitive, an enclosing type defaults it to non-null, or
	 * {@code method} is not a helper. {@code @Nullable} when the body returns {@code null}, else
	 * {@code @Nonnull}.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingReturnNullness(@Nonnull DetailAST method, @Nonnull FileFacts facts) {
		final var type = method.findFirstToken(TokenTypes.TYPE);
		if (type.getFirstChild().getType() == TokenTypes.LITERAL_VOID || isPrimitive(method, type)
				|| kindOf(method, facts) != MethodKind.HELPER)
			return null;
		if (annotatedOrDefaulted(method.findFirstToken(TokenTypes.MODIFIERS), type, NONNULL_BY_DEFAULT_NAMES))
			return null;
		final var body = method.findFirstToken(TokenTypes.SLIST);
		final var nullable = body != null && returnsNull(method, body);
		return new MissingAnnotation(method, true, choose(facts, nullable ? NULLABLE_ROLE : NONNULL_ROLE));
	}

	@CheckReturnValue
	@Nonnull
	private static String nameOf(@Nonnull DetailAST declaration) {
		return declaration.findFirstToken(TokenTypes.IDENT).getText();
	}

	/** Whether {@code name} or, for a field, {@code this.name} is what {@code operand} reads. */
	@CheckReturnValue
	private static boolean names(@Nonnull DetailAST operand, @Nonnull String name, boolean field) {
		if (operand.getType() == TokenTypes.IDENT)
			return name.equals(operand.getText());
		return field && operand.getType() == TokenTypes.DOT
				&& operand.getFirstChild().getType() == TokenTypes.LITERAL_THIS
				&& name.equals(operand.getLastChild().getText());
	}

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> parametersOf(@Nonnull DetailAST method) {
		final var parameters = method.findFirstToken(TokenTypes.PARAMETERS);
		if (parameters == null)
			return List.of();
		final var defs = new ArrayList<DetailAST>();
		for (var child = parameters.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.PARAMETER_DEF)
				defs.add(child);
		}
		return defs;
	}

	/**
	 * Adds the method names {@code annotation} (a {@code @MethodSource}) names to {@code providers},
	 * and for each value the file cannot read ({@link MethodSourceConstants#valueOf}) the suffix the
	 * name it names ends with to {@code unreadSuffixes}. An empty value names the annotated method
	 * itself, as JUnit reads it. {@code imported} holds the simple names single-type imports bind.
	 */
	private static void readProviders(
			@Nonnull DetailAST annotation,
			@Nonnull Set<String> imported,
			@Nonnull Set<String> providers,
			@Nonnull Set<String> unreadSuffixes
	) {
		final var values = new ArrayList<DetailAST>();
		for (var child = annotation.getFirstChild(); child != null; child = child.getNextSibling()) {
			switch (child.getType()) {
				case TokenTypes.ANNOTATION_ARRAY_INIT, TokenTypes.EXPR -> addValues(child, values);
				case TokenTypes.ANNOTATION_MEMBER_VALUE_PAIR -> addValues(child.getLastChild(), values);
				default -> {
				}
			}
		}

		final var owner = annotation.getParent().getParent();
		final var ownName = owner.getType() == TokenTypes.METHOD_DEF ? nameOf(owner) : null;
		if (values.isEmpty() && ownName != null)
			providers.add(ownName);
		for (var value : values) {
			final var text = MethodSourceConstants.valueOf(value, imported);
			if (text == null) {
				unreadSuffixes.add(MethodSourceConstants.suffixOf(value, imported));
				continue;
			}

			final var reference = text.substring(text.indexOf('#') + 1);
			final var paren = reference.indexOf('(');
			final var name = (paren < 0 ? reference : reference.substring(0, paren)).trim();
			if (!name.isEmpty())
				providers.add(name);
			else if (ownName != null)
				providers.add(ownName);
		}
	}

	/**
	 * Whether {@code method}'s own {@code body} returns {@code null}, directly or as a branch of a
	 * conditional, leaving out the returns of the lambdas and classes nested in it.
	 */
	@CheckReturnValue
	private static boolean returnsNull(@Nonnull DetailAST method, @Nonnull DetailAST body) {
		for (var statement : AstQuery.collectMatching(body, ast -> ast.getType() == TokenTypes.LITERAL_RETURN)) {
			var owner = statement.getParent();
			while (owner.getType() != TokenTypes.METHOD_DEF && owner.getType() != TokenTypes.LAMBDA)
				owner = owner.getParent();
			if (owner == method && yieldsNull(statement.getFirstChild()))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean startsAt(@Nonnull DetailAST ast, int line, int column) {
		return AstQuery.firstLine(ast) - 1 == line && AstQuery.firstColumn(ast) == column;
	}

	@CheckReturnValue
	private static boolean yieldsNull(@Nullable DetailAST expression) {
		final var unwrapped = AstQuery.unwrapParensAndExpr(expression);
		if (unwrapped == null)
			return false;
		if (unwrapped.getType() == TokenTypes.LITERAL_NULL)
			return true;
		if (unwrapped.getType() != TokenTypes.QUESTION)
			return false;
		final var colon = unwrapped.findFirstToken(TokenTypes.COLON);
		return yieldsNull(colon.getPreviousSibling()) || yieldsNull(colon.getNextSibling());
	}

	@Nullable
	private FileFacts facts;
	@Nonnull
	private Pattern testPathPattern = DEFAULT_TEST_PATH;

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		final var path = getFilePath();
		facts = rootAST != null && path != null && testPathPattern.matcher(path).find() ? factsOf(rootAST, path) : null;
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return TOKENS.clone();
	}

	/** Starts a run: the files of a source root may have changed since the last one counted them. */
	@Override
	public void init() {
		SourceRootImports.clearCache();
	}

	private void logAtStart(@Nonnull DetailAST ast, @Nonnull String key, @Nonnull Object... args) {
		log(AstQuery.firstLine(ast), AstQuery.firstColumn(ast), key, args);
	}

	/**
	 * The paths counted as test code, matched anywhere in the file's path. Defaults to a
	 * {@code src/test/} directory, the test source set of a Gradle or Maven layout, when no other
	 * {@code src} directory follows it.
	 */
	public void setTestPathPattern(@Nonnull Pattern testPathPattern) {
		this.testPathPattern = testPathPattern;
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		if (facts == null)
			return;

		final var name = ast.findFirstToken(TokenTypes.IDENT);
		switch (ast.getType()) {
			case TokenTypes.CTOR_DEF -> {
				for (var parameter : parametersOf(ast)) {
					if (missingNullness(ast, parameter, facts) != null)
						logAtStart(parameter, MSG_NULLNESS_CONSTRUCTOR, nameOf(parameter), name.getText());
				}
			}
			case TokenTypes.METHOD_DEF -> {
				for (var parameter : parametersOf(ast)) {
					if (missingNullness(ast, parameter, facts) != null)
						logAtStart(parameter, MSG_NULLNESS, nameOf(parameter), name.getText());
				}
				if (missingCheckReturnValue(ast, facts) != null)
					logAtStart(ast, MSG_CHECK_RETURN_VALUE, name.getText());
				if (missingReturnNullness(ast, facts) != null)
					logAtStart(name, MSG_NULLNESS_RETURN, name.getText());
			}
			case TokenTypes.RECORD_COMPONENT_DEF -> {
				if (missingComponentNullness(ast, facts) != null)
					logAtStart(ast, MSG_NULLNESS_RECORD_COMPONENT, name.getText(), nameOf(ast.getParent().getParent()));
			}
			default -> {
				if (isField(ast) && missingFieldNullness(ast, facts) != null)
					logAtStart(name, MSG_NULLNESS_FIELD, name.getText());
			}
		}
	}
}