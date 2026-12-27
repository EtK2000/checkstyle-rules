package com.etk2000.checkstyle;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

abstract class AbstractAstCheck extends AbstractCheck {
	/**
	 * Whether a source file for a type named {@code simpleName} sits next to {@code filePath}, so a
	 * same-package class the checkstyle classpath cannot load may declare that name. False when
	 * there is no path to look beside.
	 */
	@CheckReturnValue
	static boolean siblingSourceFileExists(@Nullable String filePath, @Nonnull String simpleName) {
		// a same-package sibling names a type, whose source file starts uppercase
		// by convention; skip the filesystem probe for lowercase package roots
		if (filePath == null || !JavaNaming.looksLikeType(simpleName))
			return false;
		try {
			final var parent = Path.of(filePath).getParent();
			return parent != null && Files.exists(parent.resolve(simpleName + JavaFiles.JAVA_SUFFIX));
		}
		catch (InvalidPathException | SecurityException ignored) {
			return false;
		}
	}

	private int javaRelease = Integer.MAX_VALUE;

	/**
	 * Stores {@code javaRelease}, the source level the checked project compiles at. Rejects a
	 * non-positive one rather than reading it as a correctly configured old one, which would silently
	 * disable every gated rule.
	 */
	protected final void configureJavaRelease(int javaRelease) {
		if (javaRelease < 1)
			throw new IllegalArgumentException("javaRelease must be a positive Java release, got " + javaRelease);

		this.javaRelease = javaRelease;
	}

	@Nonnull
	@Override
	public int[] getAcceptableTokens() {
		return getDefaultTokens();
	}

	@Nonnull
	@Override
	public int[] getRequiredTokens() {
		return getDefaultTokens();
	}

	/**
	 * Whether the configured Java release ({@link #configureJavaRelease}) is new enough to offer what
	 * release {@code required} added, true for a check never given one.
	 */
	@CheckReturnValue
	protected final boolean javaReleaseAtLeast(int required) {
		return javaRelease >= required;
	}

	/**
	 * Logs a violation at {@code warning} severity in place of the configured
	 * default, restoring the prior severity afterward so a later {@link #log}
	 * from the same tree walk keeps its own (typically error) severity. Lets a
	 * check own its per-violation severity in code rather than relying on
	 * per-module {@code severity} config. A configured {@code ignore} stays
	 * {@code ignore}: the module was silenced, and a warning would raise it.
	 */
	protected void logWarning(@Nonnull DetailAST ast, @Nonnull String msgKey, @Nonnull Object... args) {
		if (getSeverityLevel() == SeverityLevel.IGNORE) {
			log(ast, msgKey, args);
			return;
		}

		final var savedSeverity = getSeverity();
		try {
			setSeverity(SeverityLevel.WARNING.getName());
			log(ast, msgKey, args);
		}
		finally {
			setSeverity(savedSeverity);
		}
	}

	/**
	 * Whether a source file for a type named {@code simpleName} sits next to the checked file, so a
	 * same-package class the checkstyle classpath cannot load may declare that name.
	 */
	@CheckReturnValue
	protected boolean siblingSourceFileExists(@Nonnull String simpleName) {
		return siblingSourceFileExists(getFilePath(), simpleName);
	}
}