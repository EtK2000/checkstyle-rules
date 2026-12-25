package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstText;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * What the files of a source root import that can name a nullness family: how many imports name
 * each fully qualified role name ({@link TestCodeAnnotationsCheck#ROLE_NAMES}), and how many name
 * each package on demand, keyed as {@code package.*}; with the IDE's nullness defaults for the
 * project around the root, null when it sets none; and every class named {@code R} a non-static import
 * names ({@link #rClassOf}). Read from each file's import declarations alone, once per root while a
 * classpath is installed ({@link ProjectTypes}), or until {@link #clearCache} when none is.
 */
record SourceRootImports(
		@Nonnull Map<String, Integer> imports,
		@Nullable IdeNullnessDefaults ide,
		@Nonnull Set<String> rClasses
) {
	static final SourceRootImports NONE = new SourceRootImports(Map.of(), null, Set.of());
	private static final String ON_DEMAND = ".*";
	static final String R = "R";
	static final String SRC = "src";

	/** Drops what was read of each root, and of each module ({@link AndroidModule}), which is read from its roots. */
	static void clearCache() {
		final var types = ProjectTypes.current();
		types.androidModules.clear();
		types.sourceRootImports.clear();
	}

	/**
	 * The lines of {@code file} up to the one where its first type declaration opens its body, which
	 * end its imports. Latin-1 decodes any byte, so a file in another encoding still reads.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> importBlock(@Nonnull Path file) throws IOException {
		final var lines = new ArrayList<String>();
		try (var reader = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
			var state = JavaLineScanner.LexerState.NONE;
			for (var line = reader.readLine(); line != null; line = reader.readLine()) {
				lines.add(line);
				if (line.indexOf('{') >= 0 && JavaLineScanner.stripCommentsAndStrings(line, state).indexOf('{') >= 0)
					break;
				state = JavaLineScanner.stateAfter(line, state);
			}
		}
		return lines;
	}

	/**
	 * What the files of {@code path}'s {@linkplain #rootOf source root} import, {@link #NONE} when the
	 * file is outside any source root. A file or directory that cannot be read is left out.
	 */
	@CheckReturnValue
	@Nonnull
	static SourceRootImports of(@Nullable String path) {
		final var root = rootOf(path);
		return root == null ? NONE : ofRoot(root);
	}

	/** What the files of the source root {@code root} import. */
	@CheckReturnValue
	@Nonnull
	static SourceRootImports ofRoot(@Nonnull Path root) {
		final var cache = ProjectTypes.current().sourceRootImports;
		final var cached = cache.get(root);
		if (cached != null)
			return cached;

		final var scanned = scan(root);
		final var raced = cache.putIfAbsent(root, scanned);
		return raced == null ? scanned : raced;
	}

	/**
	 * The class named {@code R} the import of {@code name} names, itself or one of its members:
	 * {@code android.R} for {@code android.R}, {@code android.R.id} and {@code android.R.id.content}.
	 * Null when no segment after the first is {@code R}.
	 */
	@CheckReturnValue
	@Nullable
	static String rClassOf(@Nonnull String name) {
		for (var dot = name.indexOf('.'); dot >= 0; dot = name.indexOf('.', dot + 1)) {
			final var end = name.indexOf('.', dot + 1);
			if (R.equals(end < 0 ? name.substring(dot + 1) : name.substring(dot + 1, end)))
				return end < 0 ? name : name.substring(0, end);
		}
		return null;
	}

	/**
	 * The source root of the file at {@code path}: the deepest of the installed classpath's
	 * {@linkplain ProjectClasspathFile#sourceRoots source roots} holding it, else its nearest
	 * directory two below a {@code src} directory, as {@code src/test/java} is. Null when there is
	 * none, or the path is not one.
	 */
	@CheckReturnValue
	@Nullable
	static Path rootOf(@Nullable String path) {
		if (path == null)
			return null;
		final Path file;
		try {
			file = Path.of(path).toAbsolutePath().normalize();
		}
		catch (InvalidPathException e) {
			return null;
		}
		Path installed = null;
		for (var root : ProjectTypes.current().classpath.sourceRoots()) {
			final var rootPath = root.toPath().toAbsolutePath().normalize();
			if (file.startsWith(rootPath) && (installed == null || rootPath.getNameCount() > installed.getNameCount()))
				installed = rootPath;
		}
		if (installed != null)
			return installed;

		for (var dir = file.getParent(); dir != null && dir.getParent() != null; dir = dir.getParent()) {
			final var src = dir.getParent().getParent();
			if (src != null && src.getFileName() != null && SRC.equals(src.getFileName().toString()))
				return dir;
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	private static SourceRootImports scan(@Nonnull Path root) {
		final var files = new ArrayList<File>();
		JavaFiles.collect(root, files);
		final var imports = new HashMap<String, Integer>();
		final var rClasses = new HashSet<String>();
		for (var file : files) {
			final List<String> lines;
			try {
				lines = importBlock(file.toPath());
			}
			catch (IOException e) {
				continue;
			}
			for (var declared : ImportLine.declaredIn(lines)) {
				if (declared.staticImport())
					continue;

				final var name = declared.fqn();
				final var rClass = rClassOf(name);
				if (rClass != null)
					rClasses.add(rClass);
				if (declared.wildcard())
					imports.merge(name + ON_DEMAND, 1, Integer::sum);
				else if (name.indexOf('.') > 0
						&& TestCodeAnnotationsCheck.ROLE_NAMES.contains(AstText.simpleName(name)))
					imports.merge(name, 1, Integer::sum);
			}
		}
		return new SourceRootImports(Map.copyOf(imports), IdeNullnessDefaults.find(root), Set.copyOf(rClasses));
	}

	/** How many imports name an annotation of {@code family}, or a package holding one on demand. */
	@CheckReturnValue
	int count(@Nonnull NullnessFamily family) {
		var count = 0;
		final var packages = new HashSet<String>();
		for (var role : family.roles()) {
			final var pkg = NullnessFamily.packageOf(role);
			count += imports.getOrDefault(role, 0);
			if (packages.add(pkg))
				count += imports.getOrDefault(pkg + ON_DEMAND, 0);
		}
		return count;
	}

	/** Every package an import names, in order. */
	@CheckReturnValue
	@Nonnull
	Set<String> packages() {
		final var packages = new TreeSet<String>();
		for (var name : imports.keySet()) {
			packages.add(name.endsWith(ON_DEMAND)
					? name.substring(0, name.length() - ON_DEMAND.length())
					: NullnessFamily.packageOf(name)
			);
		}
		return packages;
	}
}