package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.tools.ToolProvider;

/**
 * Jars of classes compiled on the fly from {@code inputs/projecttypes}, for tests that need a
 * classpath this JVM does not have. Each directory there is one jar's sources, laid out by package.
 */
public final class TestJars {
	private static final Path SOURCES =
			Path.of("src", "test", "resources", "com", "etk2000", "checkstyle", "inputs", "projecttypes");

	/** {@link #jar(Path, String, List)} keeping every class. */
	@CheckReturnValue
	@Nonnull
	public static File jar(@Nonnull Path dir, @Nonnull String name) throws IOException {
		return jar(dir, name, List.of(""));
	}

	/**
	 * Compiles the sources of {@code name} and jars the classes whose paths start with one of
	 * {@code packages}, so a type the sources compile against can be left out to go missing at run
	 * time.
	 */
	@CheckReturnValue
	@Nonnull
	public static File jar(@Nonnull Path dir, @Nonnull String name, @Nonnull List<String> packages) throws IOException {
		final var classDir = Files.createDirectories(dir.resolve(name + "-classes"));
		final var arguments = new ArrayList<>(List.of("-d", classDir.toString(), "-proc:none"));
		try (var sources = Files.walk(SOURCES.resolve(name))) {
			sources.filter(file -> file.toString().endsWith(".java")).sorted().forEach(file ->
					arguments.add(file.toString())
			);
		}
		assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, arguments.toArray(String[]::new)));

		final var jar = dir.resolve(name + ".jar");
		try (var out = new JarOutputStream(Files.newOutputStream(jar)); var classes = Files.walk(classDir)) {
			for (var classFile : classes.filter(Files::isRegularFile).sorted().toList()) {
				final var entry = classDir.relativize(classFile).toString().replace(File.separatorChar, '/');
				if (packages.stream().noneMatch(entry::startsWith))
					continue;

				out.putNextEntry(new JarEntry(entry));
				out.write(Files.readAllBytes(classFile));
				out.closeEntry();
			}
		}
		return jar.toFile();
	}

	/**
	 * A jar holding an empty entry per name: enough to list a package, or to fail at define time in
	 * one only the JDK may define, but never a class that loads.
	 */
	@CheckReturnValue
	@Nonnull
	public static File listing(@Nonnull Path dir, @Nonnull String name, @Nonnull String... entries) throws IOException {
		final var jar = dir.resolve(name + ".jar");
		try (var out = new JarOutputStream(Files.newOutputStream(jar))) {
			for (var entry : entries) {
				out.putNextEntry(new JarEntry(entry));
				out.closeEntry();
			}
		}
		return jar.toFile();
	}

	/** The source file {@code inputs/projecttypes/<name>}. */
	@CheckReturnValue
	@Nonnull
	public static Path source(@Nonnull String name) {
		return SOURCES.resolve(name);
	}

	/**
	 * A new source root under {@code dir} holding the source file {@code name} at {@code path}, last
	 * changed {@code afterCompile} millis after {@code compiled} was written.
	 */
	@CheckReturnValue
	@Nonnull
	static File sourceRoot(
			@Nonnull Path dir, @Nonnull String name, @Nonnull String path, @Nonnull Path compiled, long afterCompile
	) throws IOException {
		final var root = Files.createTempDirectory(dir, "sources");
		final var source = root.resolve(path);
		Files.createDirectories(source.getParent());
		Files.copy(source(name), source);
		final var compiledAt = Files.getLastModifiedTime(compiled).toMillis();
		Files.setLastModifiedTime(source, FileTime.fromMillis(compiledAt + afterCompile));
		return root.toFile();
	}

	private TestJars() {
	}
}