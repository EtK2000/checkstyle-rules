package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Flags qualified static method calls that read better as a static import.
 *
 * <p>Targets a small, hard-coded set of well-known utility methods:</p>
 * <ul>
 *   <li>{@code Predicate.not(...)} (Java 11+, API 33+)</li>
 *   <li>{@code Objects.requireNonNull/isNull/nonNull/...} (API 19+ or 30+)</li>
 *   <li>All static {@code Collectors} methods except {@code toList} and
 *       {@code toUnmodifiableList} ({@link PreferSpecificApiCheck} rewrites
 *       {@code toUnmodifiableList} to {@code stream.toList()} at API 34+).
 *       API 24+.</li>
 * </ul>
 *
 * <p>The check is conservative:</p>
 * <ul>
 *   <li>Only flags calls written as {@code SimpleClass.method(...)}; not
 *       fully-qualified calls (covered by {@link PreferImportCheck}).</li>
 *   <li>Flags when the candidate class is reachable via an explicit
 *       {@code import} or a wildcard import of the candidate's package,
 *       and skips when a type in scope at the call (declared in the file
 *       or a member type it inherits) shadows that import. For the
 *       wildcard case, also skips when a class with the same simple name
 *       is declared anywhere in the same file, in the same directory
 *       (sibling {@code .java} file), or via another explicit
 *       {@code import}.</li>
 *   <li>Skips the call when a local method or a conflicting static import
 *       would shadow the bare name.</li>
 *   <li>Only flags when the same {@code <Class>.<method>} appears at least
 *       {@link #setMinOccurrences minOccurrences} times in the file
 *       (default {@code 2}).</li>
 *   <li>Per-method {@code minSdk} and {@code javaRelease} gating skips methods
 *       unavailable on the target Android API level or Java release.</li>
 * </ul>
 *
 * <p>Known limitations (fall through to the loud compile-error fallback on
 * the rewritten call):</p>
 * <ul>
 *   <li>Cross source-root same-package shadows (e.g. a class in
 *       {@code src/main/java/com/myapp/Predicate.java} visible from
 *       {@code src/test/java/com/myapp/Foo.java}) are not detected.</li>
 *   <li>Same-package classes contributed by a dependency JAR (split
 *       packages) are not detected.</li>
 * </ul>
 */
public class PreferStaticImportCheck extends AbstractMinSdkCheck {
	/**
	 * A candidate call written as {@code SimpleClass.method(...)}: the receiver naming the class, the
	 * method name it qualifies, and the two names a static import of that method is built from.
	 */
	public record StaticCallTarget(
			@Nonnull DetailAST receiver,
			@Nonnull DetailAST methodIdent,
			@Nonnull String fqcn,
			@Nonnull String simpleMethod
	) {}

	private static final int DEFAULT_MIN_OCCURRENCES = 2;
	private static final ApiLevel API_COLLECTORS = new ApiLevel(24, 8);
	private static final ApiLevel API_COLLECTORS_FILTERING = new ApiLevel(33, 9);
	private static final ApiLevel API_COLLECTORS_TEEING = new ApiLevel(35, 12);
	private static final ApiLevel API_COLLECTORS_UNMODIFIABLE = new ApiLevel(33, 10);
	private static final ApiLevel API_OBJECTS = new ApiLevel(19, 7);
	private static final ApiLevel API_OBJECTS_ELSE = new ApiLevel(30, 9);
	private static final ApiLevel API_OBJECTS_PREDICATES = new ApiLevel(24, 8);
	private static final ApiLevel API_PREDICATE_NOT = new ApiLevel(33, 11);
	private static final Map<String, Map<String, ApiLevel>> CANDIDATES_BY_FQCN = buildCandidates();
	private static final Map<String, Set<String>> CANDIDATE_OWNERS_BY_METHOD = buildOwnersByMethod(CANDIDATES_BY_FQCN);
	/**
	 * The candidate classes keyed by simple name, so {@code PreferStaticImportFixer} resolves the
	 * static import it emits from the same table the check fires on.
	 */
	public static final Map<String, String> SIMPLE_TO_FQCN = buildSimpleToFqcn(CANDIDATES_BY_FQCN);
	private static final String MSG_KEY = "prefer.static.import";

	@CheckReturnValue
	@Nonnull
	private static Map<String, Map<String, ApiLevel>> buildCandidates() {
		final var map = new HashMap<String, Map<String, ApiLevel>>();

		map.put("java.util.function.Predicate", Map.of("not", API_PREDICATE_NOT));

		final var objects = new HashMap<String, ApiLevel>();
		objects.put("isNull", API_OBJECTS_PREDICATES);
		objects.put("nonNull", API_OBJECTS_PREDICATES);
		objects.put("requireNonNull", API_OBJECTS);
		objects.put("requireNonNullElse", API_OBJECTS_ELSE);
		objects.put("requireNonNullElseGet", API_OBJECTS_ELSE);
		map.put("java.util.Objects", Map.copyOf(objects));

		final var collectors = new HashMap<String, ApiLevel>();
		for (var method : Collectors.class.getDeclaredMethods()) {
			if (!Modifier.isStatic(method.getModifiers()))
				continue;
			if (!Modifier.isPublic(method.getModifiers()))
				continue;
			final var name = method.getName();
			if ("toList".equals(name) || "toUnmodifiableList".equals(name))
				continue;
			collectors.putIfAbsent(name, API_COLLECTORS);
		}
		collectors.put("filtering", API_COLLECTORS_FILTERING);
		collectors.put("flatMapping", API_COLLECTORS_FILTERING);
		collectors.put("teeing", API_COLLECTORS_TEEING);
		collectors.put("toUnmodifiableMap", API_COLLECTORS_UNMODIFIABLE);
		collectors.put("toUnmodifiableSet", API_COLLECTORS_UNMODIFIABLE);
		map.put("java.util.stream.Collectors", Map.copyOf(collectors));

		return Map.copyOf(map);
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, Set<String>> buildOwnersByMethod(
			@Nonnull Map<String, Map<String, ApiLevel>> candidates
	) {
		final var map = new HashMap<String, Set<String>>();
		for (var entry : candidates.entrySet()) {
			for (var method : entry.getValue().keySet())
				map.computeIfAbsent(method, k -> new HashSet<>()).add(entry.getKey());
		}
		final var copy = new HashMap<String, Set<String>>();
		for (var entry : map.entrySet())
			copy.put(entry.getKey(), Set.copyOf(entry.getValue()));
		return Map.copyOf(copy);
	}

	/** Package-private rather than private so a test can hand it a colliding table of its own. */
	@CheckReturnValue
	@Nonnull
	static Map<String, String> buildSimpleToFqcn(@Nonnull Map<String, ? extends Map<String, ?>> candidates) {
		final var map = new HashMap<String, String>();
		for (var fqcn : candidates.keySet()) {
			// the surviving entry would be whichever the hash order put last: the check would go quiet
			// on the loser's methods and the fixer would emit an import for the wrong class
			final var clash = map.put(AstText.simpleName(fqcn), fqcn);
			if (clash != null)
				throw new IllegalStateException("candidate classes share a simple name: " + clash + " and " + fqcn);
		}
		return Map.copyOf(map);
	}

	/**
	 * The candidate call whose receiver stands at {@code (line, column)}, or null when nothing there
	 * is one. {@code line} is 0-based and {@code column} is a 0-based code-point column.
	 */
	@CheckReturnValue
	@Nullable
	public static StaticCallTarget staticCallAt(@Nonnull DetailAST root, int line, int column) {
		final var receiver = AstQuery.findNodeAt(root, line, column, ast -> ast.getType() == TokenTypes.IDENT);
		return receiver == null ? null : targetFor(receiver);
	}

	/**
	 * The call {@code receiver} opens, or null when it opens none the check knows: the receiver must
	 * be the whole left side of the {@code .}, and that {@code .} the whole callee, which is what
	 * tells {@code Objects.isNull(x)} from {@code java.util.Objects.isNull(x)} (owned by
	 * {@link PreferImportCheck}) and from {@code Objects.class.getSimpleName()}.
	 */
	@CheckReturnValue
	@Nullable
	private static StaticCallTarget targetFor(@Nonnull DetailAST receiver) {
		if (receiver.getType() != TokenTypes.IDENT)
			return null;

		final var dot = receiver.getParent();
		if (dot == null || dot.getType() != TokenTypes.DOT || dot.getFirstChild() != receiver)
			return null;

		final var call = dot.getParent();
		if (call == null || call.getType() != TokenTypes.METHOD_CALL || call.getFirstChild() != dot)
			return null;

		// a type witness puts TYPE_ARGUMENTS here. An unqualified invocation has nowhere to write one
		// (JLS 15.12), so `Collectors.<K, V>toMap(...)` has no static-import form at all and is left
		// alone rather than rewritten into something that does not compile
		final var methodIdent = receiver.getNextSibling();
		if (methodIdent == null || methodIdent.getType() != TokenTypes.IDENT)
			return null;

		final var fqcn = SIMPLE_TO_FQCN.get(receiver.getText());
		if (fqcn == null)
			return null;

		final var simpleMethod = methodIdent.getText();
		return CANDIDATES_BY_FQCN.get(fqcn).containsKey(simpleMethod)
				? new StaticCallTarget(receiver, methodIdent, fqcn, simpleMethod)
				: null;
	}

	private final Map<String, List<DetailAST>> occurrences = new HashMap<>();
	private final Set<String> conflictedMethods = new HashSet<>();
	private final Set<String> imports = new HashSet<>(), shadowedClasses = new HashSet<>();

	private int minOccurrences = DEFAULT_MIN_OCCURRENCES;

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		conflictedMethods.clear();
		imports.clear();
		occurrences.clear();
		shadowedClasses.clear();

		// a comments-only or empty file has no compilation unit, so checkstyle passes a
		// null root; the guard sits after the clears so finishTree sees the cleared state
		if (rootAST == null)
			return;

		collectImports(rootAST);
		collectConflictsFromImports();
		collectExplicitImportShadows();
		walkForLocalShadows(rootAST);
		probeFilesystemForShadows();
	}

	private void collectConflictsFromImports() {
		for (var imp : imports) {
			final var staticMarker = "static ";
			if (imp.startsWith(staticMarker)) {
				final var fqn = imp.substring(staticMarker.length());

				if (fqn.endsWith(".*")) {
					final var owner = fqn.substring(0, fqn.length() - 2);
					if (!CANDIDATES_BY_FQCN.containsKey(owner))
						conflictedMethods.addAll(CANDIDATE_OWNERS_BY_METHOD.keySet());
					continue;
				}

				final var lastDot = fqn.lastIndexOf('.');
				if (lastDot < 0)
					continue;
				final var owner = fqn.substring(0, lastDot);
				final var simpleMethod = fqn.substring(lastDot + 1);
				final var validOwners = CANDIDATE_OWNERS_BY_METHOD.get(simpleMethod);
				if (validOwners != null && !validOwners.contains(owner))
					conflictedMethods.add(simpleMethod);
			}
			else {
				final var simple = AstText.simpleName(imp);
				if (CANDIDATE_OWNERS_BY_METHOD.containsKey(simple))
					conflictedMethods.add(simple);
			}
		}
	}

	private void collectExplicitImportShadows() {
		for (var imp : imports) {
			if (imp.startsWith("static ") || imp.endsWith(".*"))
				continue;
			final var simple = AstText.simpleName(imp);
			final var candidateFqcn = SIMPLE_TO_FQCN.get(simple);
			if (candidateFqcn != null && !imp.equals(candidateFqcn))
				shadowedClasses.add(simple);
		}
	}

	void collectImports(@Nonnull DetailAST root) {
		for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
			switch (child.getType()) {
				case TokenTypes.IMPORT -> imports.add(FullIdent.createFullIdentBelow(child).getText());

				case TokenTypes.STATIC_IMPORT -> {
					// STATIC_IMPORT children: LITERAL_STATIC, then the DOT/IDENT path, then SEMI.
					final var first = child.getFirstChild();
					if (first == null)
						continue;
					final var pathNode = first.getNextSibling();
					if (pathNode == null)
						continue;
					imports.add("static " + FullIdent.createFullIdent(pathNode).getText());
				}
			}
		}
	}

	@Override
	public void finishTree(@Nullable DetailAST rootAST) {
		for (var entry : occurrences.entrySet()) {
			final var asts = entry.getValue();
			if (asts.size() < minOccurrences)
				continue;
			final var key = entry.getKey();
			final var dot = key.indexOf('.');
			final var simpleClass = key.substring(0, dot);
			final var simpleMethod = key.substring(dot + 1);
			for (var ast : asts)
				log(ast, MSG_KEY, simpleClass, simpleMethod);
		}

		// the nodes held here reach their parents, so an index left populated pins the
		// finished file's whole AST until the next beginTree, as does the resolver shadowedAt built
		occurrences.clear();
		ProvenTypes.clearForRoot();
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.METHOD_CALL};
	}

	private void probeFilesystemForShadows() {
		for (var simple : SIMPLE_TO_FQCN.keySet()) {
			if (!shadowedClasses.contains(simple) && siblingSourceFileExists(simple))
				shadowedClasses.add(simple);
		}
	}

	/**
	 * Sets the minimum number of times a {@code Class.method} must appear in
	 * the file before it is flagged. Default is {@value #DEFAULT_MIN_OCCURRENCES}.
	 * Set to {@code 1} to flag every qualified call.
	 * <p>Called by Checkstyle via reflection when {@code minOccurrences} is
	 * set in the config.</p>
	 */
	@SuppressWarnings("unused")
	public void setMinOccurrences(int minOccurrences) {
		if (minOccurrences < 1)
			throw new IllegalArgumentException("minOccurrences must be positive, got " + minOccurrences);

		this.minOccurrences = minOccurrences;
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		final var dot = ast.getFirstChild();
		if (dot == null)
			return;

		final var receiver = dot.getFirstChild();
		if (receiver == null)
			return;

		final var target = targetFor(receiver);
		if (target == null)
			return;

		final var fqcn = target.fqcn();
		final var simpleClass = receiver.getText();
		final var simpleMethod = target.simpleMethod();
		if (!available(CANDIDATES_BY_FQCN.get(fqcn).get(simpleMethod)))
			return;

		if (!imports.contains(fqcn)) {
			final var pkgWildcard = fqcn.substring(0, fqcn.lastIndexOf('.')) + ".*";
			if (!imports.contains(pkgWildcard))
				return;
			if (shadowedClasses.contains(simpleClass))
				return;
		}

		if (ProvenTypes.shadowedAt(ast, simpleClass))
			return;

		// the receiver must not be a local/field/parameter shadowing the class name. variableIsBound
		// reaches patterns only from a governing `if` or the left operand of an `&&`, so the loose
		// probe is asked too: a pattern bound by a negated-instanceof early return, a `while` or a
		// ternary shadows the name just as completely
		if (AstResolve.variableIsBound(ast, simpleClass) || AstResolve.patternVariableIsBound(ast, simpleClass))
			return;

		if (conflictedMethods.contains(simpleMethod))
			return;

		// the bare call the fix writes binds in the innermost class with a method of the name, so
		// one an enclosing class inherits, or may inherit from a hierarchy that cannot be read,
		// would capture it (JLS 15.12.1)
		if (ProvenTypes.forFileOf(ast).enclosingClassMayDeclare(ast, simpleMethod))
			return;

		occurrences.computeIfAbsent(simpleClass + "." + simpleMethod, k -> new ArrayList<>()).add(receiver);
	}

	private void walkForLocalShadows(@Nonnull DetailAST root) {
		// iterative: a generated file can nest an expression deeply enough to overflow the stack,
		// and the Error would abort the run rather than one file
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(root);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			switch (node.getType()) {
				case TokenTypes.ANNOTATION_DEF, TokenTypes.CLASS_DEF,
				     TokenTypes.ENUM_DEF, TokenTypes.INTERFACE_DEF, TokenTypes.RECORD_DEF -> {
					final var ident = node.findFirstToken(TokenTypes.IDENT);
					if (ident != null && SIMPLE_TO_FQCN.containsKey(ident.getText()))
						shadowedClasses.add(ident.getText());
				}
				case TokenTypes.METHOD_DEF -> {
					final var ident = node.findFirstToken(TokenTypes.IDENT);
					if (ident != null && CANDIDATE_OWNERS_BY_METHOD.containsKey(ident.getText()))
						conflictedMethods.add(ident.getText());
				}
			}

			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				pending.push(child);
		}
	}
}