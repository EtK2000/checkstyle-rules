package com.etk2000.checkstyle.gradle;

import static java.util.stream.Collectors.toSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ProjectClasspathFile;
import com.etk2000.checkstyle.gradle.CheckstylePlugin.UnreadableConsumersWarning;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixTask;

import org.gradle.api.Action;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.JavaVersion;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.artifacts.transform.InputArtifact;
import org.gradle.api.artifacts.transform.TransformAction;
import org.gradle.api.artifacts.transform.TransformOutputs;
import org.gradle.api.artifacts.transform.TransformParameters.None;
import org.gradle.api.artifacts.FileCollectionDependency;
import org.gradle.api.attributes.Attribute;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.FileSystemLocation;
import org.gradle.api.file.RegularFile;
import org.gradle.api.internal.project.ProjectInternal;
import org.gradle.api.plugins.quality.Checkstyle;
import org.gradle.api.plugins.quality.CheckstyleExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Which classpath each source set's checkstyle and fix tasks resolve types from, Java and Android alike. */
@ResourceLock(CheckstylePluginTest.PROJECT_BUILDER)
public class ProjectClasspathsTest {
	/** What AGP turns a dependency's jar into for compiling; here the jar itself. */
	public abstract static class AsClassesJar implements TransformAction<None> {
		@InputArtifact
		@Nonnull
		public abstract Provider<FileSystemLocation> getInputArtifact();

		@Override
		public void transform(@Nonnull TransformOutputs outputs) {
			outputs.file(getInputArtifact().get().getAsFile());
		}
	}

	/** {@code android}, as AGP's DSL spells {@code compileSdk}. */
	public record FakeAndroid(@Nonnull Integer compileSdk) {
		@CheckReturnValue
		@Nonnull
		public Integer getCompileSdk() {
			return compileSdk;
		}
	}

	/** {@code androidComponents}, down to its {@code sdkComponents}. */
	public record FakeAndroidComponents(@Nullable Object sdkComponents) {
		@CheckReturnValue
		@Nullable
		public Object getSdkComponents() {
			return sdkComponents;
		}
	}

	/** Kotlin's compile task, down to the directory it compiles into. */
	public abstract static class FakeKotlinCompile extends DefaultTask {
		@Nonnull
		@OutputDirectory
		public abstract DirectoryProperty getDestinationDirectory();
	}

	/** {@code sdkComponents}, with the boot classpath AGP resolves from the SDK. */
	public record FakeSdkComponents(@Nonnull Provider<?> bootClasspath) {
		@CheckReturnValue
		@Nonnull
		public Provider<?> getBootClasspath() {
			return bootClasspath;
		}
	}

	private static final Attribute<String> ARTIFACT_TYPE = Attribute.of("artifactType", String.class);

	@CheckReturnValue
	@Nonnull
	private static Project androidProject(@Nonnull Project project, @Nonnull Object components) {
		project.getDependencies().registerTransform(
				AsClassesJar.class,
				spec -> {
					spec.getFrom().attribute(ARTIFACT_TYPE, "jar");
					spec.getTo().attribute(ARTIFACT_TYPE, "android-classes-jar");
				}
		);
		for (var name : List.of("debugCompileClasspath", "debugUnitTestCompileClasspath", "releaseCompileClasspath"))
			project.getConfigurations().create(name, configuration -> configuration.setCanBeConsumed(false));
		project.getExtensions().add("androidComponents", components);
		return project;
	}

	private static void assertFixTasksGet(
			@Nonnull Project project, @Nonnull String maxLineLength, @Nonnull String minSdk
	) {
		for (var task : project.getTasks().withType(CheckstyleFixTask.class)) {
			assertEquals(maxLineLength, task.getMaxLineLength().get(), task.getName());
			assertEquals(minSdk, task.getMinSdk().get(), task.getName());
		}
	}

	@CheckReturnValue
	@Nonnull
	private static Set<String> buildDependencyNames(@Nonnull FileCollection files) {
		return files.getBuildDependencies().getDependencies(null).stream().map(Task::getName).collect(toSet());
	}

	@CheckReturnValue
	@Nonnull
	private static Set<Task> checkstyleDependenciesOfCheck(@Nonnull Project project) {
		return Set.copyOf(project.getTasks().getByName("check").getTaskDependencies().getDependencies(null).stream()
				.filter(Checkstyle.class::isInstance)
				.toList());
	}

	@CheckReturnValue
	@Nonnull
	private static List<File> classesOf(@Nonnull Project project, @Nonnull String sourceSet) {
		return List.copyOf(project.getExtensions().getByType(SourceSetContainer.class).getByName(
				sourceSet
		).getOutput().getClassesDirs().getFiles());
	}

	/**
	 * The classpath file {@code task} hands Checkstyle once its actions before the check have run, as it
	 * reads back, with a class in every {@code java} source set's classes directories, so the module's
	 * own classes are handed.
	 */
	@CheckReturnValue
	@Nonnull
	private static ProjectClasspathFile classpathFileOf(@Nonnull Checkstyle task) throws Exception {
		final var sourceSets = task.getProject().getExtensions().findByType(SourceSetContainer.class);
		if (sourceSets != null) {
			for (var sourceSet : sourceSets) {
				for (var directory : sourceSet.getOutput().getClassesDirs()) {
					Files.createDirectories(directory.toPath());
					Files.writeString(directory.toPath().resolve("Stub.class"), "");
				}
			}
		}
		return unbuiltClasspathFileOf(task);
	}

	/** What a checkstyle or fix task of {@code sourceSet} resolves types from: the module's own classes, then its dependencies. */
	@CheckReturnValue
	@Nonnull
	private static FileCollection classpathOf(@Nonnull Project project, @Nonnull String sourceSet) {
		return project.files(
				ProjectClasspaths.unbuiltClassesOf(project, sourceSet), ProjectClasspaths.dependenciesOf(project, sourceSet)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Set<String> dependencyNames(@Nonnull Task task) {
		return task.getTaskDependencies().getDependencies(task).stream().map(Task::getName).collect(toSet());
	}

	/** Maps a Kotlin DSL {@code configProperties = mapOf(...)} can hand the extension, with the limit each leaves. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> immutableConfigProperties() {
		return Stream.of(
				Arguments.of(Map.of(), "120"),
				Arguments.of(Map.of("maxLineLength", 100), 100),
				// what Kotlin's one-pair mapOf returns: this exact immutable type, not the Map.of one
				Arguments.of(Collections.singletonMap("maxLineLength", 100), 100)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Object> lateMapsHoldingAMinSdk() {
		return Stream.of(19, "19");
	}

	/** Maps a script can put in the extension late, none holding a {@code minSdk}, with the limit each leaves. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lateMapsWithoutAMinSdk() {
		final var nullMinSdk = new HashMap<String, Object>();
		nullMinSdk.put("minSdk", null);
		return Stream.of(
				Arguments.of(null, "120"),
				Arguments.of(nullMinSdk, "120"),
				Arguments.of(new HashMap<>(Map.of("custom", "x")), "120"),
				Arguments.of(Map.of(), "120"),
				Arguments.of(Collections.singletonMap("custom", "x"), "120"),
				Arguments.of(Map.of("maxLineLength", 100), "100")
		);
	}

	/** Spellings of release 8 a build script may hand {@code javaRelease}. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Object> oneDotEights() {
		return Stream.of(JavaVersion.VERSION_1_8, "1.8");
	}

	@CheckReturnValue
	@Nonnull
	private static String overrideMessage(@Nonnull String taskMax, @Nonnull String extensionMax) {
		return "Task checkstyleMain sets maxLineLength to " + taskMax + " in its own configProperties, but the checkstyle extension sets it to "
				+ extensionMax + ": maxLineLength is set once, on the checkstyle extension";
	}

	/** The config properties {@code task} hands Checkstyle once its actions before the check have run. */
	@Nonnull
	private static Map<String, Object> runtimeProperties(@Nonnull Checkstyle task) {
		task.getActions().getFirst().execute(task);
		return task.getConfigProperties();
	}

	/** Spellings of the limit 100 an extension holding {@code 100} accepts on a task. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Object> sameMaxLineLengths() {
		return Stream.of(100, "100");
	}

	/** The classpath file {@code task} hands Checkstyle once its actions before the check have run, as it reads back. */
	@CheckReturnValue
	@Nonnull
	private static ProjectClasspathFile unbuiltClasspathFileOf(@Nonnull Checkstyle task) throws Exception {
		return ProjectClasspathFile.read(
				Path.of((String) runtimeProperties(task).get(CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY))
		);
	}

	@Nonnull
	@TempDir
	Path dir;

	/**
	 * Registers {@code name} as a task of {@code type} compiling into a directory of its name, which
	 * it returns.
	 */
	@Nonnull
	private File compileTask(@Nonnull Project project, @Nonnull String name, @Nonnull Class<? extends Task> type) {
		final var classes = dir.resolve(name).toFile();
		project.getTasks().register(name, type).configure(task -> {
			if (task instanceof JavaCompile compile)
				compile.getDestinationDirectory().set(classes);
			else
				((FakeKotlinCompile) task).getDestinationDirectory().set(classes);
		});
		return classes;
	}

	@CheckReturnValue
	@Nonnull
	private File jar(@Nonnull String name) throws Exception {
		return Files.writeString(dir.resolve(name + ".jar"), "").toFile();
	}

	/** A module applying the {@code java} plugin and then this one, with {@code configure} run before it is evaluated. */
	@CheckReturnValue
	@Nonnull
	private Project javaPluginProject(@Nonnull Action<Project> configure) throws Exception {
		return javaPluginProject("java", configure);
	}

	/** {@link #javaPluginProject(Action)} applying {@code plugin}, which brings the {@code java} one. */
	@CheckReturnValue
	@Nonnull
	private Project javaPluginProject(@Nonnull String plugin, @Nonnull Action<Project> configure) throws Exception {
		final var project = project("javaplugin");
		project.getPluginManager().apply(plugin);
		new CheckstylePlugin().apply(project);
		configure.execute(project);
		((ProjectInternal) project).evaluate();
		return project;
	}

	/** A Java-like module: its classpath configurations without the {@code java} plugin, as before any source set exists. */
	@CheckReturnValue
	@Nonnull
	private Project javaProject() throws Exception {
		return javaProject(project -> {
		});
	}

	/** {@link #javaProject()}, with {@code configure} run after the plugin is applied and before the module is evaluated. */
	@CheckReturnValue
	@Nonnull
	private Project javaProject(@Nonnull Action<Project> configure) throws Exception {
		final var project = project("java");
		project.getConfigurations().create("compileClasspath");
		project.getConfigurations().create("testCompileClasspath");
		project.getDependencies().add("compileClasspath", project.files(jar("lib"), jar("other")));
		project.getDependencies().add("testCompileClasspath", project.files(jar("testlib")));
		new CheckstylePlugin().apply(project);
		configure.execute(project);
		((ProjectInternal) project).evaluate();
		return project;
	}

	/** {@link #javaProject(Action)} with a manifest setting {@code minSdk} 21, which no default could be. */
	@CheckReturnValue
	@Nonnull
	private Project manifestProject(@Nonnull Action<Project> configure) throws Exception {
		final var manifest = dir.resolve("java/src/main/AndroidManifest.xml");
		Files.createDirectories(manifest.getParent());
		Files.writeString(manifest, "<manifest><uses-sdk android:minSdkVersion=\"21\"/></manifest>");
		return javaProject(configure);
	}

	@CheckReturnValue
	@Nonnull
	private Project manifestProjectReplacingTheMapLate(@Nullable Map<String, Object> late) throws Exception {
		return manifestProjectReplacingTheMapLate(
				late,
				project -> {
				}
		);
	}

	/** {@link #manifestProject} whose script replaces the extension's map in its own {@code afterEvaluate}, after this plugin's has run. */
	@CheckReturnValue
	@Nonnull
	private Project manifestProjectReplacingTheMapLate(
			@Nullable Map<String, Object> late, @Nonnull Action<Project> configure
	) throws Exception {
		return manifestProject(project -> {
			project.afterEvaluate(evaluated ->
					evaluated.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(late)
			);
			configure.execute(project);
		});
	}

	@CheckReturnValue
	@Nonnull
	private Project project(@Nonnull String name) throws Exception {
		return ProjectBuilder.builder().withProjectDir(Files.createDirectories(dir.resolve(name)).toFile()).build();
	}

	@Test
	public void testAndroidBootClasspathFromSdkComponents() throws Exception {
		final var project = project("app");
		final var androidJar = jar("android");
		final var stubs = jar("core-lambda-stubs");
		final var boot = List.<RegularFile>of(() -> androidJar, () -> stubs);
		androidProject(project, new FakeAndroidComponents(new FakeSdkComponents(project.provider(() -> boot))));
		assertEquals(new BootClasspath(List.of(androidJar, stubs), false), ProjectClasspaths.bootClasspath(project));
	}

	@Test
	public void testAndroidBootClasspathTakesPlainFiles() throws Exception {
		final var project = project("app");
		final var androidJar = jar("android");
		androidProject(
				project, new FakeAndroidComponents(new FakeSdkComponents(project.provider(() -> List.of(androidJar))))
		);
		assertEquals(new BootClasspath(List.of(androidJar), false), ProjectClasspaths.bootClasspath(project));
	}

	/** AGP answering with no entries is an answer, so the result stands. */
	@Test
	public void testAndroidBootEmptyListIsAvailable() throws Exception {
		final var project = project("app");
		androidProject(project, new FakeAndroidComponents(new FakeSdkComponents(project.provider(List::of))));
		assertEquals(BootClasspath.NONE, ProjectClasspaths.bootClasspath(project));
	}

	/** AGP throws offline with the compileSdk platform missing, or with no SDK at all. */
	@Test
	public void testAndroidBootLookupThrowingIsUnavailable() throws Exception {
		final var project = project("app");
		final Provider<List<File>> missingPlatform = project.provider(() -> {
			throw new IllegalStateException("Failed to find target with hash string 'android-36'");
		});
		androidProject(project, new FakeAndroidComponents(new FakeSdkComponents(missingPlatform)));
		assertEquals(new BootClasspath(List.of(), true), ProjectClasspaths.bootClasspath(project));
	}

	@Test
	public void testAndroidBootWithoutSdkComponentsIsEmpty() throws Exception {
		final var project = project("app");
		project.getExtensions().add("androidComponents", new FakeAndroid(1));
		project.getExtensions().add("android", new FakeAndroid(36));
		assertEquals(BootClasspath.NONE, ProjectClasspaths.bootClasspath(project));
	}

	@Test
	public void testAndroidDefaultsToDebugVariant() throws Exception {
		final var project = androidProject(project("app"), new FakeAndroidComponents(null));
		final var main = jar("main-dep");
		final var unitTest = jar("unit-test-dep");
		project.getDependencies().add("debugCompileClasspath", project.files(main));
		project.getDependencies().add("debugUnitTestCompileClasspath", project.files(unitTest));
		project.getDependencies().add("releaseCompileClasspath", project.files(jar("release-dep")));
		assertEquals(Set.of(main), classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME).getFiles());
		assertEquals(Set.of(unitTest), classpathOf(project, SourceSet.TEST_SOURCE_SET_NAME).getFiles());
	}

	@Test
	public void testAndroidFiltersOwnProjectArtifactAndKeepsOtherProjects() throws Exception {
		final var root = project("root");
		final var app = ProjectBuilder.builder().withName("app").withParent(root).withProjectDir(
				Files.createDirectories(dir.resolve("root/app")).toFile()
		).build();
		final var lib = ProjectBuilder.builder().withName("lib").withParent(root).withProjectDir(
				Files.createDirectories(dir.resolve("root/lib")).toFile()
		).build();
		final var appClasses = jar("app-classes");
		final var libClasses = jar("lib-classes");
		for (var entry : Map.of(app, appClasses, lib, libClasses).entrySet()) {
			final var exported = entry.getKey().getConfigurations().create(
					"default", configuration -> configuration.setCanBeResolved(false)
			);
			entry.getKey().getArtifacts().add(exported.getName(), entry.getValue());
		}
		androidProject(app, new FakeAndroidComponents(null));
		app.getDependencies().add(
				"debugUnitTestCompileClasspath", app.getDependencies().project(Map.of("path", ":app"))
		);
		app.getDependencies().add(
				"debugUnitTestCompileClasspath", app.getDependencies().project(Map.of("path", ":lib"))
		);
		assertEquals(Set.of(libClasses), classpathOf(app, SourceSet.TEST_SOURCE_SET_NAME).getFiles());
	}

	@ParameterizedTest
	@ValueSource(strings = {"Debug", "Release"})
	public void testAndroidMainClasspathHoldsVariantClasses(@Nonnull String variant) throws Exception {
		final var project = androidProject(project("app"), new FakeAndroidComponents(null));
		if ("Release".equals(variant))
			project.getExtensions().getExtraProperties().set(ProjectClasspaths.VARIANT_PROPERTY, "release");
		final var dependency = jar("main-dep");
		project.getDependencies().add(variant.toLowerCase(Locale.ROOT) + "CompileClasspath", project.files(dependency));
		final var classes = new HashMap<String, File>();
		for (var name : List.of("Debug", "Release")) {
			classes.put(name + "Java", compileTask(project, "compile" + name + "JavaWithJavac", JavaCompile.class));
			classes.put(name + "Kotlin", compileTask(project, "compile" + name + "Kotlin", FakeKotlinCompile.class));
		}
		final var main = classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME);
		assertEquals(
				List.of(classes.get(variant + "Java"), classes.get(variant + "Kotlin"), dependency),
				List.copyOf(main.getFiles())
		);
		assertEquals(Set.of(), buildDependencyNames(main));
		final var unbuilt = ProjectClasspaths.unbuiltClassesOf(project, SourceSet.MAIN_SOURCE_SET_NAME);
		assertEquals(List.of(classes.get(variant + "Java"), classes.get(variant + "Kotlin")), List.copyOf(unbuilt.getFiles()));
		assertEquals(Set.of(), buildDependencyNames(unbuilt));
		final var dependencies = ProjectClasspaths.dependenciesOf(project, SourceSet.MAIN_SOURCE_SET_NAME);
		assertEquals(List.of(dependency), List.copyOf(dependencies.getFiles()));
		assertEquals(Set.of(), buildDependencyNames(dependencies));
	}

	/** A compile task without a {@code destinationDirectory}, an AGP or Kotlin plugin this one does not know, writes no classes it reads. */
	@Test
	public void testAndroidMainClasspathSkipsACompileTaskWithoutADestination() throws Exception {
		final var project = androidProject(project("app"), new FakeAndroidComponents(null));
		final var dependency = jar("main-dep");
		project.getDependencies().add("debugCompileClasspath", project.files(dependency));
		final var javaClasses = compileTask(project, "compileDebugJavaWithJavac", JavaCompile.class);
		project.getTasks().register("compileDebugKotlin", DefaultTask.class);
		assertEquals(
				List.of(javaClasses, dependency),
				List.copyOf(classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME).getFiles())
		);
	}

	@Test
	public void testAndroidMissingVariantYieldsEmptyClasspath() throws Exception {
		final var project = project("app");
		project.getExtensions().getExtraProperties().set(ProjectClasspaths.VARIANT_PROPERTY, "staging");
		androidProject(project, new FakeAndroidComponents(null));
		project.getDependencies().add("debugCompileClasspath", project.files(jar("main-dep")));
		assertEquals(Set.of(), classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME).getFiles());
	}

	@Test
	public void testAndroidReleaseVariantClasses() throws Exception {
		final var project = androidProject(project("app"), new FakeAndroidComponents(null));
		project.getExtensions().getExtraProperties().set(ProjectClasspaths.VARIANT_PROPERTY, "release");
		project.getConfigurations().create(
				"releaseUnitTestCompileClasspath", configuration -> configuration.setCanBeConsumed(false)
		);
		compileTask(project, "compileDebugJavaWithJavac", JavaCompile.class);
		final var releaseClasses = compileTask(project, "compileReleaseJavaWithJavac", JavaCompile.class);
		assertEquals(Set.of(releaseClasses), classpathOf(project, SourceSet.TEST_SOURCE_SET_NAME).getFiles());
	}

	@Test
	public void testAndroidTestClasspathHoldsVariantClasses() throws Exception {
		final var project = androidProject(project("app"), new FakeAndroidComponents(null));
		final var unitTest = jar("unit-test-dep");
		project.getDependencies().add("debugUnitTestCompileClasspath", project.files(unitTest));
		final var javaClasses = compileTask(project, "compileDebugJavaWithJavac", JavaCompile.class);
		final var kotlinClasses = compileTask(project, "compileDebugKotlin", FakeKotlinCompile.class);
		final var unitTestJavaClasses = compileTask(project, "compileDebugUnitTestJavaWithJavac", JavaCompile.class);
		final var unitTestKotlinClasses = compileTask(project, "compileDebugUnitTestKotlin", FakeKotlinCompile.class);
		final var test = classpathOf(project, SourceSet.TEST_SOURCE_SET_NAME);
		assertEquals(
				List.of(unitTestJavaClasses, unitTestKotlinClasses, javaClasses, kotlinClasses, unitTest),
				List.copyOf(test.getFiles())
		);
		assertEquals(Set.of(), buildDependencyNames(test));
		assertEquals(
				List.of(javaClasses, kotlinClasses),
				List.copyOf(classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME).getFiles())
		);
	}

	@Test
	public void testAndroidVariantOverride() throws Exception {
		final var project = project("app");
		project.getExtensions().getExtraProperties().set(ProjectClasspaths.VARIANT_PROPERTY, "release");
		androidProject(project, new FakeAndroidComponents(null));
		final var release = jar("release-dep");
		project.getDependencies().add("debugCompileClasspath", project.files(jar("main-dep")));
		project.getDependencies().add("releaseCompileClasspath", project.files(release));
		assertEquals(Set.of(release), classpathOf(project, SourceSet.MAIN_SOURCE_SET_NAME).getFiles());
	}

	@Test
	public void testAndroidWithoutComponentsHasNoBootClasspath() throws Exception {
		final var project = project("app");
		project.getExtensions().add("android", new FakeAndroid(36));
		assertEquals(BootClasspath.NONE, ProjectClasspaths.bootClasspath(project));
	}

	@Test
	public void testCheckstyleMainGetsMainClasspathFile() throws Exception {
		final var project = javaProject();
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		final var properties = runtimeProperties(task);
		assertEquals(
				HandProjectClasspath.fileOf(task).getAbsolutePath(),
				properties.get(CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY)
		);
		assertEquals(String.valueOf(Integer.MAX_VALUE), properties.get("minSdk"));
		assertEquals(
				new ProjectClasspathFile(
						List.of(),
						List.of(),
						List.of(dir.resolve("lib.jar").toFile(), dir.resolve("other.jar").toFile()),
						List.of(project.file("src/main/java")),
						List.of(project.file("src/main/java"))
				),
				ProjectClasspathFile.read(HandProjectClasspath.fileOf(task).toPath())
		);
	}

	@Test
	public void testCheckstyleTestGetsTestClasspathFile() throws Exception {
		final var project = javaProject();
		final var task = project.getTasks().named("checkstyleTest", Checkstyle.class).get();
		assertEquals(
				HandProjectClasspath.fileOf(task).getAbsolutePath(),
				runtimeProperties(task).get(CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY)
		);
		final var classpath = ProjectClasspathFile.read(HandProjectClasspath.fileOf(task).toPath());
		assertEquals(List.of(project.file("src/test/java")), classpath.sourceRoots());
		assertEquals(
				List.of(project.file("src/test/java"), project.file("src/main/java")),
				classpath.moduleSourceRoots()
		);
	}

	/** The classpath file's absolute path stays out of the inputs the build cache keys on, so a moved checkout still hits it. */
	@Test
	public void testConfigTimePropertiesHoldNoPath() throws Exception {
		final var project = javaProject();
		assertEquals(
				Map.of("maxLineLength", "120", "minSdk", String.valueOf(Integer.MAX_VALUE)),
				project.getTasks().named("checkstyleMain", Checkstyle.class).get().getConfigProperties()
		);
	}

	@Test
	public void testConsumerCheckstyleTaskGetsMainClasspathFile() throws Exception {
		final var project = javaProject(p -> p.getTasks().register("checkstyleExtra", Checkstyle.class));
		assertEquals(
				List.of(dir.resolve("lib.jar").toFile(), dir.resolve("other.jar").toFile()),
				classpathFileOf(project.getTasks().named("checkstyleExtra", Checkstyle.class).get()).projectClasspath()
		);
	}

	@Test
	public void testConsumerTaskPropertyKept() throws Exception {
		final var project = javaProject(p ->
				p.getTasks().named(
						"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("custom", "x"))
				)
		);
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				Map.of(
						"custom", "x",
						"javaRelease", String.valueOf(Integer.MAX_VALUE),
						"maxLineLength", "120",
						"minSdk", String.valueOf(Integer.MAX_VALUE),
						CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, HandProjectClasspath.fileOf(task).getAbsolutePath()
				),
				runtimeProperties(task)
		);
	}

	@Test
	public void testFixTasksFallBackToTheDefaultMaxLineLengthWhenTheMapLosesIt() throws Exception {
		final var project = javaProject();
		project.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(new HashMap<>(Map.of(
				"custom", "x"
		)));
		final var fix = project.getTasks().named("checkstyleFix", CheckstyleFixTask.class).get();
		assertEquals("120", fix.getMaxLineLength().get());
		assertEquals(String.valueOf(Integer.MAX_VALUE), fix.getMinSdk().get());
	}

	@Test
	public void testFixTasksGetMatchingProjectClasspath() throws Exception {
		final var project = javaProject();
		final var tasks = project.getTasks().withType(CheckstyleFixTask.class);
		assertEquals(
				Set.of(dir.resolve("lib.jar").toFile(), dir.resolve("other.jar").toFile()),
				tasks.getByName("checkstyleFix").getProjectClasspath().getFiles()
		);
		assertEquals(
				Set.of(dir.resolve("testlib.jar").toFile()),
				tasks.getByName("checkstyleFixTest").getProjectClasspath().getFiles()
		);
		assertEquals(
				Set.of(dir.resolve("lib.jar").toFile(), dir.resolve("other.jar").toFile()),
				tasks.getByName("checkstyleFixHint").getProjectClasspath().getFiles()
		);
		assertEquals(
				Set.of(dir.resolve("testlib.jar").toFile()),
				tasks.getByName("checkstyleFixHint").getTestProjectClasspath().getFiles()
		);
		assertEquals(Set.of(), tasks.getByName("checkstyleFix").getBootClasspath().getFiles());
	}

	@Test
	public void testFixTasksGetTheDefaultMaxLineLength() throws Exception {
		final var project = javaProject();
		for (var task : project.getTasks().withType(CheckstyleFixTask.class))
			assertEquals("120", task.getMaxLineLength().get(), task.getName());
	}

	@Test
	public void testFixTasksGetTheUsersMaxLineLength() throws Exception {
		final var project = javaProject(p ->
				p.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(new HashMap<>(Map.of(
						"maxLineLength", 100
				)))
		);
		for (var task : project.getTasks().withType(CheckstyleFixTask.class))
			assertEquals("100", task.getMaxLineLength().get(), task.getName());
		assertEquals(
				100,
				project.getTasks().named(
						"checkstyleMain", Checkstyle.class
				).get().getConfigProperties().get("maxLineLength")
		);
	}

	/**
	 * Each fix task runs at the values of the checkstyle task it mirrors, a task's own over the
	 * extension's: the hint task at the lower of both, a fix task the build registers at
	 * {@code checkstyleMain}'s.
	 */
	@Test
	public void testFixTasksMirrorTheirCheckstyleTasks() throws Exception {
		final var project = javaProject(p -> {
			p.getExtensions().getByType(CheckstyleExtension.class).getConfigProperties().put("javaRelease", "21");
			p.getTasks().named(
					"checkstyleMain",
					Checkstyle.class,
					task -> task.setConfigProperties(Map.of("javaRelease", "17", "minSdk", "30"))
			);
			p.getTasks().named(
					"checkstyleTest", Checkstyle.class, task -> task.setConfigProperties(Map.of("minSdk", "26"))
			);
			p.getTasks().register("checkstyleFixExtra", CheckstyleFixTask.class);
		});
		final var tasks = project.getTasks().withType(CheckstyleFixTask.class);
		for (var name : List.of("checkstyleFix", "checkstyleFixExtra")) {
			assertEquals("17", tasks.getByName(name).getJavaRelease().get(), name);
			assertEquals("30", tasks.getByName(name).getMinSdk().get(), name);
		}
		assertEquals("21", tasks.getByName("checkstyleFixTest").getJavaRelease().get());
		assertEquals("26", tasks.getByName("checkstyleFixTest").getMinSdk().get());
		assertEquals("17", tasks.getByName("checkstyleFixHint").getJavaRelease().get());
		assertEquals("26", tasks.getByName("checkstyleFixHint").getMinSdk().get());
	}

	@Test
	public void testHandProjectClasspathGivesTheExtensionMapToATaskWithoutOwnProperties() throws Exception {
		final var project = project("bare");
		final var task = project.getTasks().register("checkstyleBare", Checkstyle.class).get();
		task.setConfigProperties(null);
		assertNull(task.getConfigProperties());
		new HandProjectClasspath(
				project.files(),
				project.provider(() -> Map.of("maxLineLength", "120")),
				project.provider(() -> "17"),
				project.files(),
				project.provider(() -> false),
				project.files(),
				project.files(),
				project.files(),
				CheckstylePlugin.sharedService(project.getGradle(), UnreadableConsumersWarning.class),
				project.provider(() -> false)
		).execute(task);
		assertEquals(
				Map.of(
						"javaRelease",
						"17",
						"maxLineLength",
						"120",
						CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY,
						HandProjectClasspath.fileOf(task).getAbsolutePath()
				),
				task.getConfigProperties()
		);
	}

	@MethodSource("immutableConfigProperties")
	@ParameterizedTest
	public void testImmutableExtensionMapGetsTheDefaultsFilledIn(
			@Nonnull Map<String, Object> configProperties, @Nonnull Object maxLineLength
	) throws Exception {
		final var project = javaProject(p ->
				p.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(configProperties)
		);
		for (var task : project.getTasks().withType(CheckstyleFixTask.class)) {
			assertEquals(String.valueOf(maxLineLength), task.getMaxLineLength().get(), task.getName());
			assertEquals(String.valueOf(Integer.MAX_VALUE), task.getMinSdk().get(), task.getName());
		}
		assertEquals(
				Map.of("maxLineLength", maxLineLength, "minSdk", String.valueOf(Integer.MAX_VALUE)),
				project.getTasks().named("checkstyleMain", Checkstyle.class).get().getConfigProperties()
		);
	}

	@Test
	public void testInvalidMaxLineLengthFailsEvaluation() {
		Throwable thrown = assertThrows(
				RuntimeException.class,
				() -> javaProject(p ->
						p.getExtensions().getByType(
								CheckstyleExtension.class
						).getConfigProperties().put("maxLineLength", "0")
				)
		);
		while (thrown.getCause() != null)
			thrown = thrown.getCause();
		assertEquals("maxLineLength must be a positive integer, got 0", thrown.getMessage());
	}

	/** A file the script adds to a source set's compile classpath, which no configuration holds, is read by both kinds of task. */
	@Test
	public void testJavaCompileClasspathAdditionReachesCheckAndFixTasks() throws Exception {
		final var extra = jar("extra");
		final var project = javaPluginProject(p -> {
			final var main =
					p.getExtensions().getByType(SourceSetContainer.class).getByName(SourceSet.MAIN_SOURCE_SET_NAME);
			main.setCompileClasspath(main.getCompileClasspath().plus(p.files(extra)));
		});
		assertEquals(
				List.of(extra),
				classpathFileOf(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).projectClasspath()
		);
		final var fix = project.getTasks().named("checkstyleFix", CheckstyleFixTask.class).get();
		assertEquals(List.of(extra), List.copyOf(fix.getProjectClasspath().getFiles()));
		assertEquals(Set.of(), dependencyNames(fix));
	}

	@Test
	public void testJavaCustomTaskFallsBackToMain() throws Exception {
		final var project = javaPluginProject(p -> p.getTasks().register("checkstyleExtra", Checkstyle.class));
		assertEquals(
				List.of(project.file("src/main/java")),
				classpathFileOf(project.getTasks().named("checkstyleExtra", Checkstyle.class).get()).sourceRoots()
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {"application", "java", "java-library"})
	public void testJavaMainClasspathHoldsMainOutput(@Nonnull String plugin) throws Exception {
		final var lib = jar("main-lib");
		final var project = javaPluginProject(
				plugin,
				p -> {
					p.getDependencies().add("implementation", p.files(lib));
					p.getTasks().register("checkstyleExtra", Checkstyle.class);
				}
		);
		for (var name : List.of("checkstyleExtra", "checkstyleMain")) {
			final var task = project.getTasks().named(name, Checkstyle.class).get();
			final var classpath = classpathFileOf(task);
			assertEquals(classesOf(project, SourceSet.MAIN_SOURCE_SET_NAME), classpath.moduleClasses(), name);
			assertEquals(List.of(lib), classpath.projectClasspath(), name);
			assertEquals(Set.of("extractCheckstyleConfig"), dependencyNames(task), name);
		}
		final var fix = project.getTasks().named("checkstyleFix", CheckstyleFixTask.class).get();
		assertEquals(classesOf(project, SourceSet.MAIN_SOURCE_SET_NAME), List.copyOf(fix.getModuleClasses().getFiles()));
		assertEquals(List.of(lib), List.copyOf(fix.getProjectClasspath().getFiles()));
		assertFalse(dependencyNames(fix).contains("compileJava"), dependencyNames(fix).toString());
	}

	/** Classes directories holding no class are not handed, as the task's inputs read the module as holding none. */
	@Test
	public void testJavaMainClasspathHoldsNoClassesWhileNoneExist() throws Exception {
		final var project = javaPluginProject(p -> {
		});
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(List.of(), unbuiltClasspathFileOf(task).moduleClasses());
	}

	/** Another module's classes are built before the checkstyle task reads them, as only the module's own are not. */
	@Test
	public void testJavaModuleDependencyKeepsItsBuildDependency() throws Exception {
		final var root = project("multi");
		final var lib = ProjectBuilder.builder().withName("lib").withParent(root).withProjectDir(
				Files.createDirectories(dir.resolve("multi/lib")).toFile()
		).build();
		lib.getPluginManager().apply("java-library");
		final var app = ProjectBuilder.builder().withName("app").withParent(root).withProjectDir(
				Files.createDirectories(dir.resolve("multi/app")).toFile()
		).build();
		app.getPluginManager().apply("java");
		new CheckstylePlugin().apply(app);
		app.getDependencies().add("implementation", app.getDependencies().project(Map.of("path", ":lib")));
		((ProjectInternal) app).evaluate();
		final var checkstyleMain = app.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				Set.of(":app:extractCheckstyleConfig", ":lib:compileJava"),
				checkstyleMain.getTaskDependencies().getDependencies(checkstyleMain).stream().map(Task::getPath).collect(
						toSet()
				)
		);
	}

	/**
	 * Whichever comes first, the {@code java} plugin's source set tasks are the checkstyle tasks, and
	 * {@code check} runs them, the source set's compile classpath and its source roots read.
	 */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testJavaPluginAppliedInEitherOrderOwnsTheCheckstyleTasks(boolean javaFirst) throws Exception {
		final var project = project(javaFirst ? "javafirst" : "javalate");
		if (javaFirst)
			project.getPluginManager().apply("java");
		new CheckstylePlugin().apply(project);
		if (!javaFirst)
			project.getPluginManager().apply("java");
		((ProjectInternal) project).evaluate();
		final var sourceSets = project.getExtensions().getByType(SourceSetContainer.class);
		final var checkstyleMain = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		final var checkstyleTest = project.getTasks().named("checkstyleTest", Checkstyle.class).get();
		assertEquals(
				sourceSets.getByName(SourceSet.MAIN_SOURCE_SET_NAME).getJava().getSourceDirectories().getFiles(),
				Set.copyOf(classpathFileOf(checkstyleMain).sourceRoots())
		);
		assertEquals(
				sourceSets.getByName(SourceSet.TEST_SOURCE_SET_NAME).getJava().getSourceDirectories().getFiles(),
				Set.copyOf(classpathFileOf(checkstyleTest).sourceRoots())
		);
		assertEquals(Set.of("extractCheckstyleConfig"), dependencyNames(checkstyleMain));
		assertEquals(Set.of("extractCheckstyleConfig"), dependencyNames(checkstyleTest));
		assertEquals(Set.of(checkstyleMain, checkstyleTest), checkstyleDependenciesOfCheck(project));
	}

	/** Gradle spells release 8 {@code 1.8}, which Checkstyle cannot read as a number. */
	@MethodSource("oneDotEights")
	@ParameterizedTest
	public void testJavaReleaseExplicitOneDotEightReadsAsEight(@Nonnull Object release) throws Exception {
		final var project = javaPluginProject(p -> {
			p.getExtensions().getByType(CheckstyleExtension.class).getConfigProperties().put("javaRelease", release);
			p.getTasks().named(
					"checkstyleTest", Checkstyle.class, task -> task.setConfigProperties(Map.of("javaRelease", release))
			);
		});
		assertEquals(
				"8",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("javaRelease")
		);
		assertEquals(
				"8",
				runtimeProperties(project.getTasks().named("checkstyleTest", Checkstyle.class).get()).get("javaRelease")
		);
		// reading a fix task's release realizes the checkstyle task it mirrors, which adds to the container
		for (var task : List.copyOf(project.getTasks().withType(CheckstyleFixTask.class)))
			assertEquals("8", task.getJavaRelease().get(), task.getName());
	}

	@Test
	public void testJavaReleaseExplicitOnTheExtensionWins() throws Exception {
		final var project = javaPluginProject(p -> {
			p.getExtensions().getByType(CheckstyleExtension.class).getConfigProperties().put("javaRelease", "8");
			p.getTasks().named("compileJava", JavaCompile.class, task -> task.getOptions().getRelease().set(11));
		});
		assertEquals(
				"8",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("javaRelease")
		);
		for (var task : List.copyOf(project.getTasks().withType(CheckstyleFixTask.class)))
			assertEquals("8", task.getJavaRelease().get(), task.getName());
	}

	@Test
	public void testJavaReleaseExplicitOnTheTaskWins() throws Exception {
		final var project = javaPluginProject(p -> {
			p.getTasks().named("compileJava", JavaCompile.class, task -> task.getOptions().getRelease().set(11));
			p.getTasks().named(
					"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("javaRelease", "9"))
			);
		});
		assertEquals(
				"9",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("javaRelease")
		);
	}

	@Test
	public void testJavaReleasePerSourceSetReachesCheckAndFixTasks() throws Exception {
		final var project = javaPluginProject(p -> {
			p.getTasks().named("compileJava", JavaCompile.class, task -> task.getOptions().getRelease().set(17));
			p.getTasks().named("compileTestJava", JavaCompile.class, task -> task.getOptions().getRelease().set(11));
		});
		final var main = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		final var test = project.getTasks().named("checkstyleTest", Checkstyle.class).get();
		assertEquals("17", runtimeProperties(main).get("javaRelease"));
		assertEquals("11", runtimeProperties(test).get("javaRelease"));
		assertEquals("17", main.getInputs().getProperties().get("javaRelease"));
		assertEquals("11", test.getInputs().getProperties().get("javaRelease"));
		final var fixes = project.getTasks().withType(CheckstyleFixTask.class);
		assertEquals("17", fixes.getByName("checkstyleFix").getJavaRelease().get());
		assertEquals("11", fixes.getByName("checkstyleFixTest").getJavaRelease().get());
		assertEquals("11", fixes.getByName("checkstyleFixHint").getJavaRelease().get());
	}

	/** A source set's own source directories, a custom one included, are the roots its checkstyle task lists. */
	@Test
	public void testJavaSourceSetCustomSrcDirIsListed() throws Exception {
		final var project = javaPluginProject(p ->
				p.getExtensions().getByType(SourceSetContainer.class).getByName(
						SourceSet.TEST_SOURCE_SET_NAME
				).getJava().srcDir("src/custom")
		);
		assertEquals(
				List.of(project.file("src/test/java"), project.file("src/custom")),
				classpathFileOf(project.getTasks().named("checkstyleTest", Checkstyle.class).get()).sourceRoots()
		);
	}

	@Test
	public void testJavaSourceSetTaskGetsItsOwnClasspath() throws Exception {
		final var integrationJar = jar("integration-lib");
		final var project = javaPluginProject(p -> {
			p.getExtensions().getByType(SourceSetContainer.class).create("integration");
			p.getDependencies().add("integrationImplementation", p.files(integrationJar));
		});
		final var classpath =
				classpathFileOf(project.getTasks().named("checkstyleIntegration", Checkstyle.class).get());
		assertEquals(classesOf(project, "integration"), classpath.moduleClasses());
		assertEquals(List.of(integrationJar), classpath.projectClasspath());
	}

	@Test
	public void testJavaTestClasspathHoldsMainOutput() throws Exception {
		final var project = javaPluginProject(p -> {
		});
		final var main =
				project.getExtensions().getByType(SourceSetContainer.class).getByName(SourceSet.MAIN_SOURCE_SET_NAME);
		final var task = project.getTasks().named("checkstyleTest", Checkstyle.class).get();
		final var classpath = classpathFileOf(task).moduleClasses();
		assertTrue(classpath.containsAll(main.getOutput().getClassesDirs().getFiles()), classpath.toString());
		assertEquals(Set.of("extractCheckstyleConfig"), dependencyNames(task));
		final var fixTest = project.getTasks().named("checkstyleFixTest", CheckstyleFixTask.class).get();
		assertTrue(fixTest.getModuleClasses().getFiles().containsAll(main.getOutput().getClassesDirs().getFiles()));
	}

	@Test
	public void testJavaTestClasspathHoldsTestOutput() throws Exception {
		final var project = javaPluginProject(p -> {
		});
		final var testClasses = new ArrayList<>(classesOf(project, SourceSet.TEST_SOURCE_SET_NAME));
		testClasses.addAll(classesOf(project, SourceSet.MAIN_SOURCE_SET_NAME));
		final var checkstyleTest = project.getTasks().named("checkstyleTest", Checkstyle.class).get();
		final var classpath = classpathFileOf(checkstyleTest);
		assertEquals(testClasses, classpath.moduleClasses());
		// the main resources, built by processResources, stay out with the main classes
		assertEquals(List.of(), classpath.projectClasspath());
		assertEquals(Set.of("extractCheckstyleConfig"), dependencyNames(checkstyleTest));
		final var fixTest = project.getTasks().named("checkstyleFixTest", CheckstyleFixTask.class).get();
		assertEquals(testClasses, List.copyOf(fixTest.getModuleClasses().getFiles()));
		assertEquals(Set.of(), fixTest.getProjectClasspath().getFiles());
		assertEquals(Set.of(), dependencyNames(fixTest));
		final var hint = project.getTasks().named("checkstyleFixHint", CheckstyleFixTask.class).get();
		assertEquals(classesOf(project, SourceSet.MAIN_SOURCE_SET_NAME), List.copyOf(hint.getModuleClasses().getFiles()));
		assertEquals(testClasses, List.copyOf(hint.getTestModuleClasses().getFiles()));
		assertEquals(Set.of(), dependencyNames(hint));
	}

	@Test
	public void testLateFallbackReachesEveryCheckstyleTask() throws Exception {
		final var project = manifestProjectReplacingTheMapLate(
				Map.of("custom", "x"), p -> p.getTasks().register("checkstyleExtra", Checkstyle.class)
		);
		for (var name : List.of("checkstyleExtra", "checkstyleMain", "checkstyleTest")) {
			assertEquals(
					"21", runtimeProperties(project.getTasks().named(name, Checkstyle.class).get()).get("minSdk"), name
			);
		}
	}

	@MethodSource("lateMapsHoldingAMinSdk")
	@ParameterizedTest
	public void testLateMapMinSdkWins(@Nonnull Object minSdk) throws Exception {
		final var project = manifestProjectReplacingTheMapLate(Map.of("minSdk", minSdk));
		assertFixTasksGet(project, "120", "19");
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals("19", task.getInputs().getProperties().get("minSdk"));
		assertEquals(minSdk, runtimeProperties(task).get("minSdk"));
	}

	@MethodSource("lateMapsWithoutAMinSdk")
	@ParameterizedTest
	public void testLateMapWithoutMinSdkFallsBack(
			@Nullable Map<String, Object> late, @Nonnull String maxLineLength
	) throws Exception {
		final var before = late == null ? null : new HashMap<>(late);
		final var project = manifestProjectReplacingTheMapLate(late);
		assertFixTasksGet(project, maxLineLength, "21");
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		final var expected = late == null ? new HashMap<String, Object>() : new HashMap<>(late);
		expected.put("javaRelease", String.valueOf(Integer.MAX_VALUE));
		expected.put("minSdk", "21");
		expected.put(
				CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, HandProjectClasspath.fileOf(task).getAbsolutePath()
		);
		assertEquals(expected, runtimeProperties(task));
		assertEquals(before, late);
	}

	/** The late map holds no {@code minSdk} to key the task on, so the resolved one is an input of its own. */
	@Test
	public void testLateMapWithoutMinSdkKeepsItAnInput() throws Exception {
		final var project = manifestProjectReplacingTheMapLate(Map.of("custom", "x"));
		assertEquals(
				"21",
				project.getTasks().named(
						"checkstyleMain", Checkstyle.class
				).get().getInputs().getProperties().get("minSdk")
		);
	}

	@Test
	public void testLateNullMapWithTaskMaxLineLengthReportsTheOverride() throws Exception {
		final var project = manifestProjectReplacingTheMapLate(null);
		final var thrown = assertThrows(
				GradleException.class,
				() -> {
					final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
					task.setConfigProperties(Map.of("maxLineLength", "100"));
					runtimeProperties(task);
				}
		);
		assertEquals(overrideMessage("100", "120"), thrown.getMessage());
	}

	@Test
	public void testLaterExtensionChangeKept() throws Exception {
		final var project = javaProject(p ->
				p.afterEvaluate(evaluated ->
						evaluated.getExtensions().getByType(
								CheckstyleExtension.class
						).getConfigProperties().put("late", "y")
				)
		);
		assertEquals(
				"y", runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("late")
		);
	}

	@Test
	public void testLaterExtensionMapReplacementReachesATaskWithItsOwnMap() throws Exception {
		final var project = javaProject(p ->
				p.getTasks().named(
						"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("custom", "x"))
				)
		);
		project.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(new HashMap<>(Map.of(
				"late", "y"
		)));
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				Map.of(
						"custom", "x",
						"javaRelease", String.valueOf(Integer.MAX_VALUE),
						"late", "y",
						"minSdk", String.valueOf(Integer.MAX_VALUE),
						CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, HandProjectClasspath.fileOf(task).getAbsolutePath()
				),
				runtimeProperties(task)
		);
	}

	/**
	 * Looked up before the {@code java} plugin is applied, {@code checkstyleMain} is this plugin's own,
	 * which the {@code java} plugin's checkstyle plugin would then register again, and Gradle cannot
	 * unregister a task, so the build fails saying to apply {@code java} first.
	 */
	@Test
	public void testLookupBeforeTheJavaPluginFailsSayingToApplyItFirst() throws Exception {
		final var project = project("javalookedup");
		new CheckstylePlugin().apply(project);
		project.getTasks().named("checkstyleMain");
		Throwable thrown = assertThrows(RuntimeException.class, () -> project.getPluginManager().apply("java"));
		while (thrown.getCause() != null)
			thrown = thrown.getCause();
		assertEquals(
				"Apply the java plugin before looking up checkstyleMain: the lookup came first, so com.etk2000.checkstyle registered its own for a module without it",
				thrown.getMessage()
		);
	}

	@Test
	public void testMainClasspathExcludesTestOnlyJars() throws Exception {
		final var project = javaProject();
		assertEquals(
				List.of(dir.resolve("lib.jar").toFile(), dir.resolve("other.jar").toFile()),
				classpathFileOf(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).projectClasspath()
		);
	}

	@Test
	public void testMapNotReplacedKeepsResolvedMinSdk() throws Exception {
		final var project = manifestProject(p -> {
		});
		assertFixTasksGet(project, "120", "21");
		assertEquals(
				"21",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("minSdk")
		);
	}

	/**
	 * Without the {@code java} plugin (an Android module, whose {@code base} plugin brings
	 * {@code check}), a lookup before the module is evaluated already finds this plugin's own tasks,
	 * which {@code check} runs.
	 */
	@Test
	public void testNoJavaCheckRunsThePluginsOwnTasks() throws Exception {
		final var project = project("nojava");
		project.getPluginManager().apply("base");
		new CheckstylePlugin().apply(project);
		final var checkstyleMain = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		((ProjectInternal) project).evaluate();
		final var checkstyleTest = project.getTasks().getByName("checkstyleTest");
		assertEquals(Set.of(), checkstyleMain.getClasspath().getFiles());
		assertEquals(Set.of(checkstyleMain, checkstyleTest), checkstyleDependenciesOfCheck(project));
	}

	@Test
	public void testNoJavaNoAndroidYieldsEmptyClasspath() throws Exception {
		final var project = project("bare");
		new CheckstylePlugin().apply(project);
		((ProjectInternal) project).evaluate();
		final var classpath = classpathFileOf(project.getTasks().named("checkstyleMain", Checkstyle.class).get());
		assertEquals(List.of(), classpath.projectClasspath());
		assertEquals(List.of(), classpath.bootClasspath());
	}

	@Test
	public void testNullExtensionMapGetsTheDefaultsFilledIn() throws Exception {
		final var project =
				javaProject(p -> p.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(null));
		for (var task : project.getTasks().withType(CheckstyleFixTask.class))
			assertEquals("120", task.getMaxLineLength().get(), task.getName());
		assertEquals(
				Map.of("maxLineLength", "120", "minSdk", String.valueOf(Integer.MAX_VALUE)),
				project.getTasks().named("checkstyleMain", Checkstyle.class).get().getConfigProperties()
		);
	}

	@Test
	public void testProjectJarsStayOutOfCheckstyleConfiguration() throws Exception {
		final var project = javaProject();
		for (var dependency : project.getConfigurations().getByName("checkstyle").getDependencies()) {
			if (dependency instanceof FileCollectionDependency files) {
				assertTrue(
						files.getFiles().getFiles().stream().noneMatch(file -> file.getName().endsWith("lib.jar")),
						files.getFiles().getFiles().toString()
				);
			}
		}
	}

	@Test
	public void testScriptBodyMinSdkWins() throws Exception {
		final var project = manifestProject(p ->
				p.getExtensions().getByType(CheckstyleExtension.class).getConfigProperties().put("minSdk", "19")
		);
		assertFixTasksGet(project, "120", "19");
		assertEquals(
				"19",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("minSdk")
		);
	}

	@MethodSource("sameMaxLineLengths")
	@ParameterizedTest
	public void testTaskCopyingTheExtensionMapPasses(@Nonnull Object maxLineLength) throws Exception {
		final var project = javaProject(p -> {
			final var extension = p.getExtensions().getByType(CheckstyleExtension.class);
			extension.setConfigProperties(new HashMap<>(Map.of("maxLineLength", 100)));
			final var copied = new HashMap<>(extension.getConfigProperties());
			copied.put("extra", "x");
			copied.put("maxLineLength", maxLineLength);
			p.getTasks().named("checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(copied));
		});
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				Map.of(
						"extra", "x",
						"javaRelease", String.valueOf(Integer.MAX_VALUE),
						"maxLineLength", maxLineLength,
						"minSdk", String.valueOf(Integer.MAX_VALUE),
						CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, HandProjectClasspath.fileOf(task).getAbsolutePath()
				),
				runtimeProperties(task)
		);
	}

	@Test
	public void testTaskMapWithoutMinSdkGetsTheLateFallback() throws Exception {
		final var project = manifestProjectReplacingTheMapLate(
				Map.of("custom", "x"),
				p -> p.getTasks().named(
						"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("own", "y"))
				)
		);
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				Map.of(
						"custom", "x",
						"javaRelease", String.valueOf(Integer.MAX_VALUE),
						"minSdk", "21",
						"own", "y",
						CheckstylePlugin.PROJECT_CLASSPATH_FILE_PROPERTY, HandProjectClasspath.fileOf(task).getAbsolutePath()
				),
				runtimeProperties(task)
		);
	}

	@CsvSource({"120, true", "100, false"})
	@ParameterizedTest
	public void testTaskMaxLineLengthIsHeldToTheDefaultWhenTheExtensionMapLosesIt(
			@Nonnull String maxLineLength, boolean passes
	) throws Exception {
		final var project = javaProject();
		project.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(new HashMap<>(Map.of(
				"custom", "x"
		)));
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		task.setConfigProperties(Map.of("maxLineLength", maxLineLength));
		if (passes)
			assertEquals(maxLineLength, runtimeProperties(task).get("maxLineLength"));
		else {
			assertEquals(
					overrideMessage(maxLineLength, "120"),
					assertThrows(GradleException.class, () -> runtimeProperties(task)).getMessage()
			);
		}
	}

	@CsvSource({"100, 120, ", "101, 100, 100"})
	@ParameterizedTest
	public void testTaskMaxLineLengthOverrideFails(
			@Nonnull String taskMax, @Nonnull String extensionMax, @Nullable Integer configured
	) {
		Throwable thrown = assertThrows(
				RuntimeException.class,
				() -> javaProject(p -> {
					if (configured != null) {
						p.getExtensions().getByType(CheckstyleExtension.class).setConfigProperties(new HashMap<>(Map.of(
								"maxLineLength", configured
						)));
					}
					p.getTasks().named(
							"checkstyleMain",
							Checkstyle.class,
							task -> task.setConfigProperties(Map.of("maxLineLength", taskMax))
					);
				})
		);
		while (thrown.getCause() != null)
			thrown = thrown.getCause();
		assertEquals(overrideMessage(taskMax, extensionMax), thrown.getMessage());
	}

	@Test
	public void testTaskMaxLineLengthOverrideInAfterEvaluateFailsAtExecution() throws Exception {
		final var project = javaProject(p ->
				p.afterEvaluate(evaluated ->
						evaluated.getTasks().named("checkstyleMain", Checkstyle.class).get().setConfigProperties(Map.of(
								"maxLineLength", "100"
						))
				)
		);
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		assertEquals(
				overrideMessage("100", "120"),
				assertThrows(GradleException.class, () -> runtimeProperties(task)).getMessage()
		);
		assertFalse(HandProjectClasspath.fileOf(task).exists());
	}

	@Test
	public void testTaskMinSdkBeatsTheLateFallback() throws Exception {
		final var project = manifestProjectReplacingTheMapLate(
				Map.of("custom", "x"),
				p -> p.getTasks().named(
						"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("minSdk", "34"))
				)
		);
		final var tasks = project.getTasks().withType(CheckstyleFixTask.class);
		assertEquals("34", tasks.getByName("checkstyleFix").getMinSdk().get());
		assertEquals("21", tasks.getByName("checkstyleFixTest").getMinSdk().get());
		assertEquals("21", tasks.getByName("checkstyleFixHint").getMinSdk().get());
		assertEquals(
				"34",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("minSdk")
		);
	}

	@Test
	public void testTaskMinSdkOverridesExtension() throws Exception {
		final var project = javaProject(p ->
				p.getTasks().named(
						"checkstyleMain", Checkstyle.class, task -> task.setConfigProperties(Map.of("minSdk", "21"))
				)
		);
		assertEquals(
				"21",
				runtimeProperties(project.getTasks().named("checkstyleMain", Checkstyle.class).get()).get("minSdk")
		);
	}

	@Test
	public void testTestClasspathListsTestJars() throws Exception {
		final var project = javaProject();
		assertEquals(
				List.of(dir.resolve("testlib.jar").toFile()),
				classpathFileOf(project.getTasks().named("checkstyleTest", Checkstyle.class).get()).projectClasspath()
		);
	}

	@Test
	public void testWritesProjectLinesInOrder() throws Exception {
		final var project = javaProject();
		final var task = project.getTasks().named("checkstyleMain", Checkstyle.class).get();
		runtimeProperties(task);
		assertEquals(
				"project\t" + dir.resolve("lib.jar").toFile().getAbsolutePath() + "\nproject\t" + dir.resolve(
						"other.jar"
				).toFile().getAbsolutePath()
						+ "\nsource\t" + project.file("src/main/java").getAbsolutePath()
						+ "\nmodule\t" + project.file("src/main/java").getAbsolutePath() + "\n",
				Files.readString(HandProjectClasspath.fileOf(task).toPath())
		);
	}
}