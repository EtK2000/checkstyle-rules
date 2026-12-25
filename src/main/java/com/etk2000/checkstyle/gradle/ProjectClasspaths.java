package com.etk2000.checkstyle.gradle;

import org.gradle.api.Project;
import org.gradle.api.artifacts.component.ProjectComponentIdentifier;
import org.gradle.api.attributes.Attribute;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.RegularFile;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.SourceSetContainer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The classpaths a module's source sets compile against, which the checks resolve types from. A
 * Java module's source set's own compile classpath, which for its tests holds the main classes;
 * without the {@code java} plugin, its {@code compileClasspath} or {@code <name>CompileClasspath}
 * configuration. An Android module's {@code <variant>CompileClasspath} and
 * {@code <variant>UnitTestCompileClasspath}, read as their classes jars without the module's own
 * (AGP's copy of those, made for unit tests, is not rebuilt with them), the tests also reading the
 * classes the variant's Java and Kotlin compile tasks write, plus AGP's boot classpath
 * ({@link #bootClasspath}). The variant is {@value #DEFAULT_VARIANT} unless the {@value #VARIANT_PROPERTY} project
 * property names another. Nothing here needs AGP on the plugin's classpath: its extensions and
 * tasks are read reflectively and its configurations by name.
 */
final class ProjectClasspaths {
	private static final Attribute<String> ARTIFACT_TYPE = Attribute.of("artifactType", String.class);
	/** The tasks compiling a variant's own classes, around its capitalized name. */
	private static final List<String> COMPILE_TASK_FORMATS = List.of("compile%sJavaWithJavac", "compile%sKotlin");
	private static final String CLASSES_JAR = "android-classes-jar";
	static final String DEFAULT_VARIANT = "debug";
	static final String VARIANT_PROPERTY = "etk2000.checkstyle.variant";

	/**
	 * The module's boot classpath: what AGP's {@code androidComponents.sdkComponents.bootClasspath}
	 * holds, empty for a module without it. AGP's lookup throws when the SDK or the compileSdk
	 * platform is missing (offline, say); the boot classpath is then empty and
	 * {@linkplain BootClasspath#unavailable unavailable}, with one warning, so Android types go
	 * unresolved and the checks needing them stay quiet.
	 */
	@CheckReturnValue
	@Nonnull
	static BootClasspath bootClasspath(@Nonnull Project project) {
		final var components = project.getExtensions().findByName("androidComponents");
		final var sdkComponents = components == null ? null : getter(components, "getSdkComponents");
		if (sdkComponents == null || !(getter(sdkComponents, "getBootClasspath") instanceof Provider<?> provider))
			return BootClasspath.NONE;

		final Object entries;
		try {
			entries = provider.getOrNull();
		}
		catch (RuntimeException e) {
			project.getLogger().warn(
					"The Android SDK of {} gave no boot classpath, so its checks resolve no Android type: {}",
					project,
					e.toString()
			);
			return new BootClasspath(List.of(), true);
		}
		if (!(entries instanceof List<?> list))
			return BootClasspath.NONE;
		final var files = new ArrayList<File>();
		for (var entry : list) {
			if (entry instanceof RegularFile file)
				files.add(file.getAsFile());
			else if (entry instanceof File file)
				files.add(file);
		}
		return new BootClasspath(files, false);
	}

	/** {@code name} with its first letter upper-cased, as Gradle builds a task name around a source set's or variant's. */
	@CheckReturnValue
	@Nonnull
	private static String capitalize(@Nonnull String name) {
		return name.isEmpty() ? name : Character.toUpperCase(name.charAt(0)) + name.substring(1);
	}

	/**
	 * What the public no-argument {@code name} of {@code target} returns, or null when it has none
	 * or it fails: an AGP this plugin does not know.
	 */
	@CheckReturnValue
	@Nullable
	static Object getter(@Nonnull Object target, @Nonnull String name) {
		try {
			return target.getClass().getMethod(name).invoke(target);
		}
		catch (ReflectiveOperationException e) {
			return null;
		}
	}

	@CheckReturnValue
	private static boolean isAndroid(@Nonnull Project project) {
		return project.getExtensions().findByName("androidComponents") != null
				|| project.getExtensions().findByName("android") != null;
	}

	/**
	 * What the sources of {@code sourceSet} compile against, resolved when the files are asked for,
	 * and built by the tasks building them. Empty for a name an Android module has no source set of.
	 */
	@CheckReturnValue
	@Nonnull
	static FileCollection of(@Nonnull Project project, @Nonnull String sourceSet) {
		return project.files((Callable<Object>) () -> resolve(project, sourceSet));
	}

	/**
	 * The directories the compile tasks of {@code variant} write its classes to, as providers
	 * carrying the tasks that build them. A task the module lacks, or one without a
	 * {@code destinationDirectory}, is left out.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Provider<?>> ownClasses(@Nonnull Project project, @Nonnull String variant) {
		final var capitalized = capitalize(variant);
		final var classes = new ArrayList<Provider<?>>();
		for (var format : COMPILE_TASK_FORMATS) {
			final var task = project.getTasks().findByName(format.formatted(capitalized));
			if (task != null && getter(task, "getDestinationDirectory") instanceof Provider<?> directory)
				classes.add(directory);
		}
		return classes;
	}

	@CheckReturnValue
	@Nonnull
	private static Object resolve(@Nonnull Project project, @Nonnull String sourceSet) {
		final var sourceSets = project.getExtensions().findByType(SourceSetContainer.class);
		final var javaSourceSet = sourceSets == null ? null : sourceSets.findByName(sourceSet);
		if (javaSourceSet != null)
			return javaSourceSet.getCompileClasspath();

		final var main = SourceSet.MAIN_SOURCE_SET_NAME.equals(sourceSet);
		final var test = SourceSet.TEST_SOURCE_SET_NAME.equals(sourceSet);
		final var android = isAndroid(project);
		if (android && !main && !test)
			return List.of();
		final var property = project.findProperty(VARIANT_PROPERTY);
		final var variant = property == null ? DEFAULT_VARIANT : property.toString();
		final String owner;
		if (android)
			owner = main ? variant : variant + "UnitTest";
		else
			owner = main ? "" : sourceSet;
		// Gradle names a configuration after its owner, which the main source set's leaves out
		final var configuration = project.getConfigurations().findByName(owner.isEmpty()
				? "compileClasspath"
				: owner + "CompileClasspath"
		);
		if (!android)
			return configuration == null ? List.of() : configuration;
		final var classpath = new ArrayList<>();
		if (configuration != null) {
			final var buildTreePath = project.getBuildTreePath();
			classpath.add(configuration.getIncoming().artifactView(view -> {
				view.attributes(attributes -> attributes.attribute(ARTIFACT_TYPE, CLASSES_JAR));
				view.componentFilter(id ->
						!(id instanceof ProjectComponentIdentifier component
								&& component.getBuildTreePath().equals(buildTreePath))
				);
			}).getFiles());
		}
		if (test)
			classpath.addAll(ownClasses(project, variant));
		return classpath;
	}

	/**
	 * The directories the sources of {@code sourceSet} sit in: a {@code java} source set's own, else
	 * {@code src/<sourceSet>/java}.
	 */
	@CheckReturnValue
	@Nonnull
	static FileCollection sourceRoots(@Nonnull Project project, @Nonnull String sourceSet) {
		return project.files((Callable<Object>) () -> {
			final var sourceSets = project.getExtensions().findByType(SourceSetContainer.class);
			final var javaSourceSet = sourceSets == null ? null : sourceSets.findByName(sourceSet);
			return javaSourceSet == null
					? "src/" + sourceSet + "/java"
					: javaSourceSet.getAllJava().getSourceDirectories();
		});
	}

	private ProjectClasspaths() {
	}
}