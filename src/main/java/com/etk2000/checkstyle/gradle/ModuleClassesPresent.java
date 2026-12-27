package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.JavaFiles.CLASS_SUFFIX;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.provider.ValueSource;
import org.gradle.api.provider.ValueSourceParameters;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Whether the module's own classes directories ({@link Params#getDirectories()}) hold a class, read
 * when a task's inputs are, as it runs, never while the build is configured.
 */
public abstract class ModuleClassesPresent implements ValueSource<Boolean, ModuleClassesPresent.Params> {
	public interface Params extends ValueSourceParameters {
		ConfigurableFileCollection getDirectories();
	}

	/**
	 * Whether one of {@code directories} holds a regular {@code .class} file at any depth: empty
	 * package directories and other files, such as a Kotlin module file, are no class. One that cannot
	 * be read counts as holding one, so a result read from it is never reused.
	 */
	@CheckReturnValue
	static boolean anyClass(@Nonnull Iterable<File> directories) {
		for (var directory : directories) {
			if (!directory.isDirectory())
				continue;
			try (var files = Files.walk(directory.toPath())) {
				if (files.anyMatch(file -> file.toString().endsWith(CLASS_SUFFIX) && Files.isRegularFile(file)))
					return true;
			}
			catch (IOException | UncheckedIOException e) {
				return true;
			}
		}
		return false;
	}

	@Nonnull
	@Override
	public Boolean obtain() {
		return anyClass(getParameters().getDirectories());
	}
}