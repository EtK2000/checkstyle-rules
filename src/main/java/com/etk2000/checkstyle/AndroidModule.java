package com.etk2000.checkstyle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Whether the module a source file belongs to is an Android one, and every class named {@code R} the
 * files of its {@code src/<set>/java} roots import ({@link SourceRootImports#rClasses}). The module is
 * the directory holding the {@code src} directory of the file's {@linkplain SourceRootImports#rootOf
 * source root}. It is an Android one when {@code android.R} loads, as it does from the boot
 * classpath an Android module installs ({@link ProjectTypes}), or when it has a
 * {@code src/main/AndroidManifest.xml}. Read once per module while a classpath is installed.
 */
record AndroidModule(boolean android, @Nonnull Set<String> importedRClasses) {
	private static final AndroidModule NONE = new AndroidModule(false, Set.of());
	private static final String ANDROID_R = "android.R";
	private static final String JAVA = "java";
	private static final String MAIN = "main";
	private static final String MANIFEST = "AndroidManifest.xml";

	/** The module the file at {@code path} belongs to, a non-Android one when it sits in none. */
	@CheckReturnValue
	@Nonnull
	static AndroidModule of(@Nullable String path) {
		final var root = SourceRootImports.rootOf(path);
		final var set = root == null ? null : root.getParent();
		final var src = set == null ? null : set.getParent();
		if (src == null || src.getParent() == null || src.getFileName() == null
				|| !SourceRootImports.SRC.equals(src.getFileName().toString()))
			return NONE;

		final var module = src.getParent();
		final var cache = ProjectTypes.current().androidModules;
		final var cached = cache.get(module);
		if (cached != null)
			return cached;

		final var scanned = scan(src);
		final var raced = cache.putIfAbsent(module, scanned);
		return raced == null ? scanned : raced;
	}

	/**
	 * The module whose {@code src} directory is {@code src}. When it cannot be listed, the roots read
	 * so far are all it imports, which only turns errors into warnings.
	 */
	@CheckReturnValue
	@Nonnull
	private static AndroidModule scan(@Nonnull Path src) {
		if (!ReflectionUtil.isResolvableClass(ANDROID_R) && !Files.isRegularFile(src.resolve(MAIN).resolve(MANIFEST)))
			return NONE;

		final var rClasses = new HashSet<String>();
		try (var sets = Files.list(src)) {
			sets.map(set -> set.resolve(JAVA)).filter(Files::isDirectory).forEach(root ->
					rClasses.addAll(SourceRootImports.ofRoot(root).rClasses())
			);
		}
		catch (IOException | UncheckedIOException ignored) {
		}
		return new AndroidModule(true, Set.copyOf(rClasses));
	}

	/**
	 * Whether a reported class {@code R}, written in a file of this module, has its short name taken
	 * by the app's own {@code R} there, so an import would shadow it: the module is an Android one and
	 * the file writes that {@code R} bare ({@code writesUnimportedR}). The app's {@code R} is the one
	 * the build generates, usually off the classpath.
	 */
	@CheckReturnValue
	boolean appRTakesName(@Nonnull BooleanSupplier writesUnimportedR) {
		return android && writesUnimportedR.getAsBoolean();
	}

	/**
	 * Whether the reported class {@code R} {@code qualifiedName}, written in a file of this module, is
	 * one no file of this Android module imports. Android code keeps such a name qualified so it never
	 * clashes with the app's own {@code R}, so it is a warning rather than an error.
	 */
	@CheckReturnValue
	boolean keepsQualified(@Nonnull String qualifiedName) {
		return android && !importedRClasses.contains(qualifiedName);
	}
}