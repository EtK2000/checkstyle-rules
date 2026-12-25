package com.etk2000.checkstyle.gradle;

import com.etk2000.checkstyle.ProjectClasspathFile;

import org.gradle.api.Action;
import org.gradle.api.Task;
import org.gradle.api.file.FileCollection;
import org.gradle.api.plugins.quality.Checkstyle;
import org.gradle.api.provider.Provider;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Hands a checkstyle task its {@link ProjectClasspathFile}, as the run starts: writes
 * {@code bootClasspath}, {@code projectClasspath} and {@code sourceRoots} to a file in the task's
 * temporary directory, and passes its path in the config properties, the extension's as they stand
 * then with the task's own over them. Set this late, a property the consumer gives the task or adds
 * to the extension after the plugin is applied is kept, and the file's absolute path stays out of
 * the inputs the build cache keys on, since those are read before any action runs; the classpath
 * itself is an input of its own ({@link CheckstylePlugin}). {@code extensionProperties} reads
 * whichever map the extension holds when the task runs, since the plugin replaces the map once the
 * module is evaluated and a script may replace it again, the {@code minSdk} the plugin resolved
 * filled in when that map holds none. A class rather than a record, since the configuration cache
 * restores a record through its constructor, which it cannot reach here, and any other object field
 * by field.
 */
final class HandProjectClasspath implements Action<Task> {
	private static final String FILE_NAME = "classpath.txt";

	/** Where {@code task} has its classpath file written. */
	@CheckReturnValue
	@Nonnull
	static File fileOf(@Nonnull Task task) {
		return new File(task.getTemporaryDir(), FILE_NAME);
	}

	@Nonnull
	private final FileCollection bootClasspath, projectClasspath, sourceRoots;
	@Nonnull
	private final Provider<Map<String, Object>> extensionProperties;

	HandProjectClasspath(
			@Nonnull Provider<Map<String, Object>> extensionProperties,
			@Nonnull FileCollection bootClasspath,
			@Nonnull FileCollection projectClasspath,
			@Nonnull FileCollection sourceRoots
	) {
		this.bootClasspath = bootClasspath;
		this.extensionProperties = extensionProperties;
		this.projectClasspath = projectClasspath;
		this.sourceRoots = sourceRoots;
	}

	@Override
	public void execute(@Nonnull Task task) {
		final var checkstyle = (Checkstyle) task;
		final var extension = extensionProperties.get();
		// a task configured after the plugin's own check ran, in the script's afterEvaluate, is only seen here
		CheckstylePlugin.failOnTaskMaxLineLength(checkstyle, extension);

		final var file = fileOf(task);
		try {
			new ProjectClasspathFile(
					List.copyOf(bootClasspath.getFiles()),
					List.copyOf(projectClasspath.getFiles()),
					List.copyOf(sourceRoots.getFiles())
			).write(file.toPath());
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		final var properties = new HashMap<>(extension);
		final var own = checkstyle.getConfigProperties();
		if (own != null)
			properties.putAll(own);
		// a task without properties of its own reads the extension's map as the script left it, a null minSdk included
		final var minSdk = extension.get(CheckstylePlugin.MIN_SDK);
		if (minSdk != null)
			properties.putIfAbsent(CheckstylePlugin.MIN_SDK, minSdk);
		properties.put(CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, file.getAbsolutePath());
		checkstyle.setConfigProperties(properties);
	}
}