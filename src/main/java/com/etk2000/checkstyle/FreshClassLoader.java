package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A project's classpath, refusing a class one of the module's own classes directories
 * ({@code moduleClasses}) holds unless the source it was compiled from, the {@code .java} file of
 * its top-level class in one of {@code sourceRoots}, exists and did not change after it was
 * written: nothing compiles those classes before a checkstyle or fix task runs, so they may be left
 * from an older compile and no longer say what the sources do, and a class whose source is not
 * found (Kotlin, a variant's own source directory, a deleted or renamed file, a second top-level
 * class) cannot be told fresh. A refused class reads as missing, as one nothing compiled does. A
 * class in a jar or in another directory, another module's classes, is never refused.
 */
final class FreshClassLoader extends URLClassLoader {
	static {
		registerAsParallelCapable();
	}

	/** The absolute, normalized form of {@code file}, as directories are compared. */
	@CheckReturnValue
	@Nonnull
	private static Path normalized(@Nonnull File file) {
		return file.toPath().toAbsolutePath().normalize();
	}

	@Nonnull
	private final List<Path> moduleClasses;
	@Nonnull
	private final List<File> sourceRoots;

	FreshClassLoader(
			@Nonnull URL[] urls,
			@Nullable ClassLoader parent,
			@Nonnull List<File> moduleClasses,
			@Nonnull List<File> sourceRoots
	) {
		super(urls, parent);
		this.moduleClasses = moduleClasses.stream().map(FreshClassLoader::normalized).toList();
		this.sourceRoots = sourceRoots;
	}

	@Nonnull
	@Override
	protected Class<?> findClass(@Nonnull String name) throws ClassNotFoundException {
		if (!trusted(name))
			throw new ClassNotFoundException(name + " is a class of the module's own without an older source");
		return super.findClass(name);
	}

	/**
	 * Whether the class file {@code name} loads from is in a jar, outside the module's own classes, or
	 * not older than its top-level class's source, which a source root holds.
	 */
	@CheckReturnValue
	private boolean trusted(@Nonnull String name) {
		if (moduleClasses.isEmpty())
			return true;
		final var resource = name.replace('.', '/');
		final var url = findResource(resource + ".class");
		if (url == null || !"file".equals(url.getProtocol()))
			return true;

		final Path classFile;
		try {
			classFile = Path.of(url.toURI()).toAbsolutePath().normalize();
		}
		catch (InvalidPathException | URISyntaxException e) {
			return false;
		}
		if (moduleClasses.stream().noneMatch(classFile::startsWith))
			return true;

		final var slash = resource.lastIndexOf('/');
		final var nested = resource.indexOf('$', slash + 1);
		final var source = (nested < 0 ? resource : resource.substring(0, nested)) + JavaFiles.JAVA_SUFFIX;
		try {
			final var compiled = Files.getLastModifiedTime(classFile);
			var found = false;
			for (var root : sourceRoots) {
				final var file = root.toPath().resolve(source);
				if (!Files.isRegularFile(file))
					continue;
				if (Files.getLastModifiedTime(file).compareTo(compiled) > 0)
					return false;
				found = true;
			}
			return found;
		}
		catch (IOException | InvalidPathException e) {
			return false;
		}
	}
}