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
 * A project's classpath, refusing a class a directory of it holds when the source it was compiled
 * from, the {@code .java} file of its top-level class in one of {@code sourceRoots}, changed after
 * it was written: classes left from an older compile ({@code -x compileJava}, or a fix task, which
 * never compiles) may no longer say what the sources do, so the class reads as missing, as one
 * nothing compiled does. A class in a jar is never refused.
 */
final class FreshClassLoader extends URLClassLoader {
	@Nonnull
	private final List<File> sourceRoots;

	FreshClassLoader(@Nonnull URL[] urls, @Nullable ClassLoader parent, @Nonnull List<File> sourceRoots) {
		super(urls, parent);
		this.sourceRoots = sourceRoots;
	}

	@Nonnull
	@Override
	protected Class<?> findClass(@Nonnull String name) throws ClassNotFoundException {
		if (stale(name))
			throw new ClassNotFoundException(name + " was compiled before its source last changed");
		return super.findClass(name);
	}

	/** Whether the class file {@code name} loads from is a directory's, older than its top-level class's source. */
	@CheckReturnValue
	private boolean stale(@Nonnull String name) {
		if (sourceRoots.isEmpty())
			return false;
		final var resource = name.replace('.', '/');
		final var url = findResource(resource + ".class");
		if (url == null || !"file".equals(url.getProtocol()))
			return false;

		final var slash = resource.lastIndexOf('/');
		final var nested = resource.indexOf('$', slash + 1);
		final var source = (nested < 0 ? resource : resource.substring(0, nested)) + ".java";
		try {
			final var compiled = Files.getLastModifiedTime(Path.of(url.toURI()));
			for (var root : sourceRoots) {
				final var file = root.toPath().resolve(source);
				if (Files.isRegularFile(file) && Files.getLastModifiedTime(file).compareTo(compiled) > 0)
					return true;
			}
			return false;
		}
		catch (IOException | InvalidPathException | URISyntaxException e) {
			return false;
		}
	}
}