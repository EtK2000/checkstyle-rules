package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** The Java source files under a directory, and the suffixes of source and class files. */
public final class JavaFiles {
	public static final String CLASS_SUFFIX = ".class";
	public static final String JAVA_SUFFIX = ".java";

	/**
	 * Adds every regular {@code .java} file under {@code dir} to {@code out}, nothing when it is no
	 * directory. A file or directory that cannot be read is left out.
	 */
	public static void collect(@Nonnull Path dir, @Nonnull List<File> out) {
		if (!Files.isDirectory(dir))
			return;

		final var visitor = new SimpleFileVisitor<Path>() {
			@Nonnull
			@Override
			public FileVisitResult postVisitDirectory(@Nonnull Path directory, @Nullable IOException e) {
				return FileVisitResult.CONTINUE;
			}

			@Nonnull
			@Override
			public FileVisitResult visitFile(@Nonnull Path file, @Nonnull BasicFileAttributes attributes) {
				if (attributes.isRegularFile() && file.toString().endsWith(JAVA_SUFFIX))
					out.add(file.toFile());
				return FileVisitResult.CONTINUE;
			}

			@Nonnull
			@Override
			public FileVisitResult visitFileFailed(@Nonnull Path file, @Nonnull IOException e) {
				return FileVisitResult.CONTINUE;
			}
		};
		try {
			Files.walkFileTree(dir, visitor);
		}
		// declared by walkFileTree, though the visitor answers every failure with CONTINUE
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private JavaFiles() {
	}
}