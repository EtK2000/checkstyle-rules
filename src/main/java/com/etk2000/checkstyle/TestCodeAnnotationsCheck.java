package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.jetbrains.annotations.VisibleForTesting;

/**
 * Enforces the main-code annotation rules on test code: a helper method's non-primitive parameters
 * carry a nullness annotation, and a helper returning a value without side effects carries
 * {@code @CheckReturnValue}. A {@code @ParameterizedTest}'s parameters need the nullness annotation
 * too. Tests, lifecycle methods, overrides and the providers a {@code @MethodSource} names are left
 * alone. Only files whose path matches {@link #setTestPathPattern} are test code.
 */
public class TestCodeAnnotationsCheck extends AbstractAstCheck {
	/**
	 * The annotation a fix writes, as the file can spell it: {@code importToAdd} is null when the
	 * file already imports {@code name}. {@code refusal} is non-null when the file cannot spell it,
	 * and says why.
	 */
	public record AnnotationChoice(@Nonnull String name, @Nullable String importToAdd, @Nullable Refusal refusal) {}

	/**
	 * What the file says about itself before any method is classified: whether every
	 * {@code @MethodSource} value could be read; the single-type imports by simple name in file order,
	 * with the names a family's on-demand import spells; the names two families' on-demand imports
	 * both spell, which no single-type import settles; the methods a {@code @MethodSource} names; the
	 * annotation family a fix writes from; and the one its {@code @CheckReturnValue} comes from, null
	 * when none on the classpath has it.
	 */
	public record FileFacts(
			boolean providersKnown,
			@Nonnull Map<String, String> imports,
			@Nonnull Set<String> ambiguous,
			@Nonnull Set<String> providers,
			@Nonnull String family,
			@Nullable String checkReturnValueFamily
	) {}

	/** Why a file cannot spell the annotation a fix would write. */
	public enum Refusal {
		/** Another type already owns its simple name there, or two on-demand imports both spell it. */
		NAME_TAKEN,
		/** The classpath's {@code org.jetbrains.annotations} predates its {@code CheckReturnValue}, and no fallback loads. */
		UNAVAILABLE
	}

	/**
	 * A missing annotation the check reports: on {@code parameter} when it is non-null (a nullness
	 * annotation), otherwise on {@code method} ({@code @CheckReturnValue}).
	 */
	public record MissingAnnotation(@Nonnull DetailAST method, @Nullable DetailAST parameter, @Nonnull AnnotationChoice annotation) {}

	private enum MethodKind {
		EXEMPT,
		HELPER,
		PARAMETERIZED_TEST
	}

	private static final int CHECK_RETURN_VALUE_ROLE = 2;
	private static final int NONNULL_ROLE = 0;
	private static final int NULLABLE_ROLE = 1;
	/** Each annotation family's role names, by package: nonnull, nullable, check-return-value. */
	private static final Map<String, List<String>> FAMILIES = Map.of(
			"android.support.annotation", List.of("NonNull", "Nullable", "CheckResult"),
			"androidx.annotation", List.of("NonNull", "Nullable", "CheckResult"),
			"javax.annotation", List.of("Nonnull", "Nullable", "CheckReturnValue"),
			"org.jetbrains.annotations", List.of("NotNull", "Nullable", "CheckReturnValue")
	);
	/**
	 * A {@code src/test/} directory that is the file's last {@code src} directory, so a checkout that
	 * itself sits under some {@code src/test/} does not make its main sources test code.
	 */
	private static final Pattern DEFAULT_TEST_PATH = Pattern.compile("[\\\\/]src[\\\\/]test[\\\\/](?!.*[\\\\/]src[\\\\/])");
	private static final Set<String> CHECK_RETURN_VALUE_NAMES = Set.of("CheckResult", "CheckReturnValue");
	private static final Set<String> EXEMPT_ANNOTATIONS = Set.of(
			"After", "AfterAll", "AfterClass", "AfterEach", "AfterGroups", "AfterMethod", "AfterSuite", "AfterTest",
			"Before", "BeforeAll", "BeforeClass", "BeforeEach", "BeforeGroups", "BeforeMethod", "BeforeSuite", "BeforeTest",
			"DataProvider", "Override", "Parameters", "RepeatedTest", "Test", "TestFactory", "TestTemplate"
	);
	private static final Set<String> NONNULL_BY_DEFAULT_NAMES = Set.of("NotNullByDefault", "ParametersAreNonnullByDefault");
	private static final Set<String> NULLNESS_NAMES = Set.of("CheckForNull", "NonNull", "Nonnull", "NotNull", "Nullable");
	private static final Set<String> PARAMETERIZED_TEST = Set.of("ParameterizedTest");
	private static final String DEFAULT_FAMILY = "javax.annotation";
	/** The packages of the JDK's own on-demand imports, none of which declares a type named after a role. */
	private static final String JDK_PACKAGE_PREFIX = "java.";
	private static final String JETBRAINS_FAMILY = "org.jetbrains.annotations";
	private static final String METHOD_SOURCE = "MethodSource";
	private static final String MSG_CHECK_RETURN_VALUE = "test.code.annotations.check.return.value";
	private static final String MSG_NULLNESS = "test.code.annotations.nullness";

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
	 * The {@code @CheckReturnValue} family for a file writing from {@code family}: itself, unless
	 * {@code org.jetbrains.annotations} loads without its {@code CheckReturnValue} (added in version
	 * 25), where {@code javax.annotation} stands in when it loads and nothing does otherwise. A
	 * classpath on which the jetbrains annotations do not load at all says nothing about their
	 * version, so the family stands.
	 */
	@CheckReturnValue
	@Nullable
	private static String checkReturnValueFamily(@Nonnull String family, @Nonnull Predicate<String> loads) {
		if (!JETBRAINS_FAMILY.equals(family) || !loads.test(JETBRAINS_FAMILY + ".NotNull")
				|| loads.test(JETBRAINS_FAMILY + ".CheckReturnValue"))
			return family;
		return loads.test(DEFAULT_FAMILY + ".CheckReturnValue") ? DEFAULT_FAMILY : null;
	}

	/**
	 * The annotation playing {@code role} in the family the file already imports one of, or in
	 * {@code javax.annotation} when it imports none. Refused when the file cannot spell it: another
	 * type owns its simple name there, an import from another package or an on-demand import of
	 * another family spelling it too, or no family on the classpath has a {@code @CheckReturnValue}.
	 */
	@CheckReturnValue
	@Nonnull
	private static AnnotationChoice choose(@Nonnull FileFacts facts, int role) {
		final var family = role == CHECK_RETURN_VALUE_ROLE ? facts.checkReturnValueFamily() : facts.family();
		if (family == null)
			return new AnnotationChoice(FAMILIES.get(facts.family()).get(role), null, Refusal.UNAVAILABLE);
		final var name = FAMILIES.get(family).get(role);
		final var fqcn = family + '.' + name;
		final var imported = facts.imports().get(name);
		if (facts.ambiguous().contains(name) || imported != null && !imported.equals(fqcn))
			return new AnnotationChoice(name, null, Refusal.NAME_TAKEN);
		return new AnnotationChoice(name, imported == null ? fqcn : null, null);
	}

	@CheckReturnValue
	private static boolean comparedWithNull(@Nonnull DetailAST body, @Nonnull String name) {
		for (var comparison : AstQuery.collectMatching(body, ast -> ast.getType() == TokenTypes.EQUAL || ast.getType() == TokenTypes.NOT_EQUAL)) {
			var sawName = false;
			var sawNull = false;
			for (var operand = comparison.getFirstChild(); operand != null; operand = operand.getNextSibling()) {
				final var unwrapped = AstQuery.unwrapParensAndExpr(operand);
				if (unwrapped == null)
					continue;

				sawName |= unwrapped.getType() == TokenTypes.IDENT && name.equals(unwrapped.getText());
				sawNull |= unwrapped.getType() == TokenTypes.LITERAL_NULL;
			}
			if (sawName && sawNull)
				return true;
		}
		return false;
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

	/** What the check and its fixer both read off {@code root} before classifying any method. */
	@CheckReturnValue
	@Nonnull
	public static FileFacts factsOf(@Nonnull DetailAST root) {
		return factsOf(root, ReflectionUtil::isResolvableClass);
	}

	/** {@link #factsOf(DetailAST)}, with {@code loads} saying which classes the classpath holds. */
	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static FileFacts factsOf(@Nonnull DetailAST root, @Nonnull Predicate<String> loads) {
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
			else if (FAMILIES.containsKey(qualifier)) {
				// a family's wildcard import spells all of its role names
				for (var familyName : FAMILIES.get(qualifier)) {
					final var fqcn = qualifier + '.' + familyName;
					final var earlier = imports.putIfAbsent(familyName, fqcn);
					if (earlier != null && !earlier.equals(fqcn))
						ambiguous.add(familyName);
				}
			}
			else
				otherOnDemand |= !qualifier.startsWith(JDK_PACKAGE_PREFIX);
		}
		// a name only an on-demand import spells is ambiguous once another on-demand import may spell it
		// too: two families' imports, or one of a package whose types are unknown here
		for (var entry : imports.entrySet()) {
			if (otherOnDemand && !singleType.contains(entry.getKey()))
				ambiguous.add(entry.getKey());
		}
		ambiguous.removeAll(singleType);

		var family = DEFAULT_FAMILY;
		for (var fqcn : imports.values()) {
			final var dot = fqcn.lastIndexOf('.');
			final var names = FAMILIES.get(fqcn.substring(0, dot));
			if (names != null && names.contains(fqcn.substring(dot + 1))) {
				family = fqcn.substring(0, dot);
				break;
			}
		}

		final var providers = new HashSet<String>();
		var known = true;
		for (var annotation : AstQuery.collectMatching(root, ast -> ast.getType() == TokenTypes.ANNOTATION)) {
			if (METHOD_SOURCE.equals(AstText.annotationName(annotation)))
				known &= readProviders(annotation, providers);
		}
		return new FileFacts(known, imports, ambiguous, providers, family, checkReturnValueFamily(family, loads));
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

	@CheckReturnValue
	private static boolean isPrimitive(@Nonnull DetailAST parameter, @Nonnull DetailAST type) {
		if (parameter.findFirstToken(TokenTypes.ELLIPSIS) != null || type.findFirstToken(TokenTypes.ARRAY_DECLARATOR) != null)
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
		return facts.providers().contains(nameOf(method)) ? MethodKind.EXEMPT : MethodKind.HELPER;
	}

	/**
	 * The missing annotation the check reports at {@code (line, column)}, a 0-based line and
	 * code-point column: the first token of a parameter or of a method. Null when nothing is
	 * missing there.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingAt(@Nonnull DetailAST root, int line, int column) {
		var top = root;
		while (top.getParent() != null)
			top = top.getParent();
		FileFacts facts = null;
		for (var method : AstQuery.collectMatching(top, ast -> ast.getType() == TokenTypes.METHOD_DEF)) {
			if (AstQuery.firstLine(method) - 1 > line || AstQuery.lastLine(method) - 1 < line)
				continue;

			if (facts == null)
				facts = factsOf(top);
			if (!facts.providersKnown())
				return null;
			if (startsAt(method, line, column))
				return missingCheckReturnValue(method, facts);

			for (var parameter : parametersOf(method)) {
				if (startsAt(parameter, line, column))
					return missingNullness(method, parameter, facts);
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
		if (kindOf(method, facts) != MethodKind.HELPER || hasAnnotation(method.findFirstToken(TokenTypes.MODIFIERS), CHECK_RETURN_VALUE_NAMES))
			return null;
		if (enclosingTypeHasAnnotation(method, CHECK_RETURN_VALUE_NAMES) || !AstQuery.isSideEffectFree(body))
			return null;
		return new MissingAnnotation(method, null, choose(facts, CHECK_RETURN_VALUE_ROLE));
	}

	/**
	 * The nullness annotation {@code parameter} of {@code method} is missing, or null when it has
	 * one, is primitive, an enclosing type defaults it to non-null, or {@code method} is not a
	 * helper or parameterized test. {@code @Nullable} when the body compares the parameter with
	 * {@code null}, else {@code @Nonnull}.
	 */
	@CheckReturnValue
	@Nullable
	public static MissingAnnotation missingNullness(@Nonnull DetailAST method, @Nonnull DetailAST parameter, @Nonnull FileFacts facts) {
		final var type = parameter.findFirstToken(TokenTypes.TYPE);
		// a receiver parameter (`Outer this`) is the instance itself, never null
		if (parameter.findFirstToken(TokenTypes.LITERAL_THIS) != null || isPrimitive(parameter, type))
			return null;
		if (kindOf(method, facts) == MethodKind.EXEMPT)
			return null;
		if (hasAnnotation(parameter.findFirstToken(TokenTypes.MODIFIERS), NULLNESS_NAMES) || hasTypeUseNullness(type))
			return null;
		if (enclosingTypeHasAnnotation(method, NONNULL_BY_DEFAULT_NAMES))
			return null;
		final var body = method.findFirstToken(TokenTypes.SLIST);
		final var nullable = body != null && comparedWithNull(body, parameter.findFirstToken(TokenTypes.IDENT).getText());
		return new MissingAnnotation(method, parameter, choose(facts, nullable ? NULLABLE_ROLE : NONNULL_ROLE));
	}

	@CheckReturnValue
	@Nonnull
	private static String nameOf(@Nonnull DetailAST method) {
		return method.findFirstToken(TokenTypes.IDENT).getText();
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
	 * answering false when a value is not a plain string literal, so the file's providers are
	 * unknown. An empty value names the annotated method itself, as JUnit reads it.
	 */
	private static boolean readProviders(@Nonnull DetailAST annotation, @Nonnull Set<String> providers) {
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
			final var literal = value.getType() == TokenTypes.EXPR ? value.getFirstChild() : value;
			if (literal.getType() != TokenTypes.STRING_LITERAL)
				return false;

			final var text = literal.getText().substring(1, literal.getText().length() - 1);
			final var reference = text.substring(text.indexOf('#') + 1);
			final var paren = reference.indexOf('(');
			final var name = (paren < 0 ? reference : reference.substring(0, paren)).trim();
			if (!name.isEmpty())
				providers.add(name);
			else if (ownName != null)
				providers.add(ownName);
		}
		return true;
	}

	@CheckReturnValue
	private static boolean startsAt(@Nonnull DetailAST ast, int line, int column) {
		return AstQuery.firstLine(ast) - 1 == line && AstQuery.firstColumn(ast) == column;
	}

	@Nullable
	private FileFacts facts;
	@Nonnull
	private Pattern testPathPattern = DEFAULT_TEST_PATH;

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		final var path = getFilePath();
		facts = rootAST != null && path != null && testPathPattern.matcher(path).find() ? factsOf(rootAST) : null;
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.METHOD_DEF};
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
		if (facts == null || !facts.providersKnown())
			return;

		final var methodName = nameOf(ast);
		for (var parameter : parametersOf(ast)) {
			if (missingNullness(ast, parameter, facts) != null)
				logAtStart(parameter, MSG_NULLNESS, parameter.findFirstToken(TokenTypes.IDENT).getText(), methodName);
		}
		if (missingCheckReturnValue(ast, facts) != null)
			logAtStart(ast, MSG_CHECK_RETURN_VALUE, methodName);
	}
}