package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A project's classpath, refusing a class one of the module's own classes directories
 * ({@code moduleClasses}) holds unless the source it was compiled from, the {@code .java} file of
 * its top-level class in one of {@code sourceRoots}, exists and last changed before it was
 * written: nothing compiles those classes before a checkstyle or fix task runs, so they may be left
 * from an older compile and no longer say what the sources do, and a class whose source is not
 * found (Kotlin, a variant's own source directory, a deleted or renamed file, a second top-level
 * class, a top-level class named with a {@code $}, taken for a nested one) cannot be told fresh. A
 * refused class reads as missing, as one nothing compiled does. A class in a jar or in another
 * directory, another module's classes, is never refused.
 */
final class FreshClassLoader extends URLClassLoader {
	static {
		registerAsParallelCapable();
	}

	/** The path {@code url} names, normalized, or {@code null} when it is not a file URL. */
	@CheckReturnValue
	@Nullable
	private static Path filePath(@Nonnull URL url) {
		return "file".equals(url.getProtocol()) ? Path.of(URI.create(url.toString())).toAbsolutePath().normalize() : null;
	}

	/** The absolute, normalized form of {@code file}, as directories are compared. */
	@CheckReturnValue
	@Nonnull
	private static Path normalized(@Nonnull File file) {
		return file.toPath().toAbsolutePath().normalize();
	}

	/** {@link #newestSource} of each top-level source already looked up, by relative path. */
	@Nonnull
	private final ConcurrentHashMap<String, Optional<FileTime>> newestSources = new ConcurrentHashMap<>();
	@Nonnull
	private final List<Path> moduleClasses;
	/**
	 * The classpath directories inside or around {@link #moduleClasses}, the only ones a class may be
	 * refused from.
	 */
	@Nonnull
	private final List<Path> moduleUrlDirs;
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
		final var dirs = new ArrayList<Path>();
		for (var url : urls) {
			final var dir = filePath(url);
			if (dir != null && this.moduleClasses.stream().anyMatch(module -> dir.startsWith(module) || module.startsWith(dir)))
				dirs.add(dir);
		}
		this.moduleUrlDirs = List.copyOf(dirs);
		this.sourceRoots = sourceRoots;
	}

	@Nonnull
	@Override
	protected Class<?> findClass(@Nonnull String name) throws ClassNotFoundException {
		if (!trusted(name))
			throw new ClassNotFoundException(name + " is a class of the module's own without an older source");
		return super.findClass(name);
	}

	/** Whether one of {@link #moduleUrlDirs} may hold {@code classResource}. */
	@CheckReturnValue
	private boolean inModuleUrlDir(@Nonnull String classResource) {
		try {
			return moduleUrlDirs.stream().anyMatch(dir -> Files.exists(dir.resolve(classResource)));
		}
		catch (InvalidPathException e) {
			return true;
		}
	}

	/**
	 * The newest modification time among the copies of {@code source} the source roots hold, empty
	 * when none holds it or one cannot be read.
	 */
	@CheckReturnValue
	@Nonnull
	private Optional<FileTime> newestSource(@Nonnull String source) {
		try {
			Optional<FileTime> newest = Optional.empty();
			for (var root : sourceRoots) {
				final var file = root.toPath().resolve(source);
				if (!Files.isRegularFile(file))
					continue;
				final var modified = Files.getLastModifiedTime(file);
				if (newest.isEmpty() || modified.compareTo(newest.get()) > 0)
					newest = Optional.of(modified);
			}
			return newest;
		}
		catch (IOException | InvalidPathException e) {
			return Optional.empty();
		}
	}

	/**
	 * Whether the class file {@code name} loads from is in a jar, outside the module's own classes, or
	 * newer than its top-level class's source, which a source root holds: a source last changed in the
	 * same instant may have changed just after the class was written.
	 */
	@CheckReturnValue
	private boolean trusted(@Nonnull String name) {
		if (moduleClasses.isEmpty())
			return true;
		final var resource = name.replace('.', '/');
		final var classResource = resource + JavaFiles.CLASS_SUFFIX;
		if (!inModuleUrlDir(classResource))
			return true;

		final Path classFile;
		try {
			final var url = findResource(classResource);
			classFile = url == null ? null : filePath(url);
		}
		catch (IllegalArgumentException e) {
			return false;
		}
		if (classFile == null || moduleClasses.stream().noneMatch(classFile::startsWith))
			return true;

		final var slash = resource.lastIndexOf('/');
		final var nested = resource.indexOf('$', slash + 1);
		final var source = (nested < 0 ? resource : resource.substring(0, nested)) + JavaFiles.JAVA_SUFFIX;
		final FileTime compiled;
		try {
			compiled = Files.getLastModifiedTime(classFile);
		}
		catch (IOException e) {
			return false;
		}
		return newestSources.computeIfAbsent(source, this::newestSource)
				.filter(newest -> newest.compareTo(compiled) < 0)
				.isPresent();
	}
}