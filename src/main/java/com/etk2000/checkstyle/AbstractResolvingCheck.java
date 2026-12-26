package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstResolve;
import com.puppycrawl.tools.checkstyle.api.DetailAST;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Base for checks that resolve simple type names against the file's imports and
 * package declaration.
 *
 * <p>The scope is read off the compilation unit's own children, so it is complete
 * before the first token arrives and stays independent of which tokens a subclass
 * registers and of the order they are visited in.
 */
abstract class AbstractResolvingCheck extends AbstractMinSdkCheck {
	/**
	 * The fully qualified name the simple or qualified type name {@code name} refers to in a file
	 * with {@code packageName} and {@code imports} ({@link ReflectionUtil#resolveClassName}), or null
	 * when it resolves to nothing. Also null where a source file beside the file declares the simple
	 * name, or a qualified name's first segment ({@code declaredBeside}), and no single-type import
	 * names it, unless the simple name resolved to that class of the file's own package: it takes the
	 * name ahead of every on-demand import and {@code java.lang} (JLS 6.4.1, 7.5.2), and loads only
	 * when the classpath holds the module's compiled classes.
	 */
	@CheckReturnValue
	@Nullable
	static String resolveBeside(
			@Nonnull String name,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nonnull Predicate<String> declaredBeside
	) {
		final var fqcn = ReflectionUtil.resolveClassName(name, packageName, imports);
		final var dot = name.indexOf('.');
		final var head = dot < 0 ? name : name.substring(0, dot);
		if (fqcn == null || !declaredBeside.test(head) || fqcn.equals(packageName + '.' + name))
			return fqcn;

		for (var imported : imports) {
			if (imported.endsWith('.' + head))
				return fqcn;
		}
		return null;
	}

	/**
	 * {@link #resolveBeside(String, String, Set, Predicate)} for a file at {@code filePath}, beside
	 * which a source file declares the name it is named after ({@link #siblingSourceFileExists}).
	 */
	@CheckReturnValue
	@Nullable
	static String resolveBeside(
			@Nonnull String name,
			@Nullable String packageName,
			@Nonnull Set<String> imports,
			@Nullable String filePath
	) {
		return resolveBeside(name, packageName, imports, head -> siblingSourceFileExists(filePath, head));
	}

	private final Map<String, String> resolved = new HashMap<>();
	private final Set<String> imports = new HashSet<>();

	private String filePath, packageName;

	/**
	 * Per-file setup hook, called once the resolution scope is populated, so
	 * {@link #resolve} and {@link #receiverTypeName} already answer here.
	 *
	 * @param rootAST null for a file with no compilation unit, i.e. one that is
	 *                empty or holds nothing but comments
	 */
	protected void beginFile(@Nullable DetailAST rootAST) {
	}

	@Override
	public final void beginTree(@Nullable DetailAST rootAST) {
		ProvenTypes.clearForRoot();
		// a bare instance, run on a tree with no file behind it, has no contents to name a path
		filePath = getFileContents() == null ? null : getFilePath();
		imports.clear();
		packageName = rootAST == null ? null : ProvenTypes.readScope(rootAST, imports);
		resolved.clear();
		beginFile(rootAST);
	}

	/** The path of the file under check, or null when the tree has no file behind it. */
	@CheckReturnValue
	@Nullable
	protected final String filePath() {
		return filePath;
	}

	/**
	 * Per-file teardown hook, called while the resolution scope is still populated
	 * so a subclass can resolve names while emitting whatever it deferred.
	 */
	protected void finishFile(@Nullable DetailAST rootAST) {
	}

	@Override
	public final void finishTree(@Nullable DetailAST rootAST) {
		finishFile(rootAST);
		ProvenTypes.clearForRoot();
		filePath = null;
		imports.clear();
		packageName = null;
		resolved.clear();
	}

	/** This file's package, or null for the default package. */
	@CheckReturnValue
	@Nullable
	protected final String packageName() {
		return packageName;
	}

	/**
	 * The fully qualified name of {@code methodCall}'s receiver type resolved
	 * through this file's scope, or null when it cannot be determined. A chain's
	 * links are read through {@link #resolve}.
	 */
	@CheckReturnValue
	@Nullable
	protected final String receiverTypeName(@Nonnull DetailAST methodCall) {
		return AstResolve.getReceiverTypeName(methodCall, this::resolve);
	}

	/**
	 * The fully qualified name {@code simpleName} refers to in this file, or null
	 * when it resolves to nothing ({@link #resolveBeside}). Memoized for the file,
	 * including the misses: every type variable in a signature reaches this and
	 * resolves to nothing.
	 */
	@CheckReturnValue
	@Nullable
	protected final String resolve(@Nonnull String simpleName) {
		if (resolved.containsKey(simpleName))
			return resolved.get(simpleName);

		final var fqcn = resolveBeside(simpleName, packageName, imports, filePath);
		resolved.put(simpleName, fqcn);
		return fqcn;
	}

	/**
	 * {@link #resolve} for a name written at {@code site}, or null when a type in scope there takes
	 * its first segment ahead of the imports (JLS 6.4.1, {@link ProvenTypes#shadowedAt}), which this
	 * check cannot read, so it answers as a name resolving to nothing.
	 */
	@CheckReturnValue
	@Nullable
	protected final String resolveAt(@Nonnull DetailAST site, @Nonnull String name) {
		return ProvenTypes.shadowedAt(site, name) ? null : resolve(name);
	}

	protected abstract void visitScopedToken(@Nonnull DetailAST ast);

	@Override
	public final void visitToken(@Nonnull DetailAST ast) {
		visitScopedToken(ast);
	}
}