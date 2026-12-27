package com.etk2000.checkstyle.gradle;

import com.etk2000.checkstyle.ProjectClasspathFile;
import com.etk2000.checkstyle.gradle.CheckstylePlugin.UnreadableConsumersWarning;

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
 * {@code bootClasspath}, {@code moduleClasses}, {@code projectClasspath}, {@code sourceRoots} and
 * {@code moduleSourceRoots} to a file in the task's temporary directory, and passes its path in the
 * config properties, the extension's as they stand then with the task's own over them. Set this
 * late, a property the consumer gives the task or adds to the extension after the plugin is applied
 * is kept, and the file's absolute path stays out of the inputs the build cache keys on, since those
 * are read before any action runs; the classpath without {@code moduleClasses} is an input of its
 * own ({@link CheckstylePlugin}), while the module's own classes, which no compile task builds
 * first, are read as they stand, and only when {@code moduleClassesPresent}, the value the task's
 * inputs and reuse rules read, holds: classes a compile writes once those are read stay unread, so a
 * result reused while the module has none never read any. {@code extensionProperties} reads
 * whichever map the extension holds when the task runs, since the plugin replaces the map once the
 * module is evaluated and a script may replace it again, the {@code minSdk} the plugin resolved
 * filled in when that map holds none, and {@code javaRelease}, the release of the source set the
 * task checks, filled in when neither map holds one. A task left without an Android API limit has
 * {@code warning} log once {@code warnWithoutMinSdk} is set.
 */
record HandProjectClasspath(
		@Nonnull FileCollection bootClasspath,
		@Nonnull Provider<Map<String, Object>> extensionProperties,
		@Nonnull Provider<String> javaRelease,
		@Nonnull FileCollection moduleClasses,
		@Nonnull Provider<Boolean> moduleClassesPresent,
		@Nonnull FileCollection projectClasspath,
		@Nonnull FileCollection sourceRoots,
		@Nonnull FileCollection moduleSourceRoots,
		@Nonnull Provider<UnreadableConsumersWarning> warning,
		@Nonnull Provider<Boolean> warnWithoutMinSdk
) implements Action<Task> {
	private static final String FILE_NAME = "classpath.txt";

	/** Where {@code task} has its classpath file written. */
	@CheckReturnValue
	@Nonnull
	static File fileOf(@Nonnull Task task) {
		return new File(task.getTemporaryDir(), FILE_NAME);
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
					moduleClassesPresent.get() ? List.copyOf(moduleClasses.getFiles()) : List.of(),
					List.copyOf(projectClasspath.getFiles()),
					List.copyOf(sourceRoots.getFiles()),
					List.copyOf(moduleSourceRoots.getFiles())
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
		final var release = properties.get(CheckstylePlugin.JAVA_RELEASE);
		properties.put(
				CheckstylePlugin.JAVA_RELEASE, release == null ? javaRelease.get() : JavaReleases.normalize(release)
		);
		properties.put(CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, file.getAbsolutePath());
		checkstyle.setConfigProperties(properties);
		UnreadableConsumersWarning.warnIfUnlimited(
				warning, warnWithoutMinSdk, properties.get(CheckstylePlugin.MIN_SDK)
		);
	}
}