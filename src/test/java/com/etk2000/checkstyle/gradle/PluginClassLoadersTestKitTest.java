package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.LIB_BUILD;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.multiModule;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.occurrences;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.pluginClasspath;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.reportsRemoveFirst;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestJars;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Builds where modules load the plugin through class loaders of their own, as one declaring its
 * version in each module's {@code plugins} block and none in the root's does once the modules'
 * script classpaths differ, and builds holding a service of another type under a name the plugin
 * shares its services by: the plugin never casts a service another class loader's copy, or another
 * plugin, registered. The plugin resolves from a local Maven repository, since TestKit's injected
 * classpath loads it once for the whole build.
 */
public class PluginClassLoadersTestKitTest {
	private static final Pattern LOADER_LINE = Pattern.compile("plugin-loader (:\\w+) (\\d+)");
	private static final String CORE_CHECK = ":core:checkstyleMain";
	/** A module script line printing the identity of the class loader its plugin classes come from. */
	private static final String LOADER_PRINT = "\nprintln \"plugin-loader ${path} "
			+ "${System.identityHashCode(com.etk2000.checkstyle.gradle.CheckstylePlugin.classLoader)}\"\n";
	private static final String POM = """
			<project xmlns="http://maven.apache.org/POM/4.0.0">
				<modelVersion>4.0.0</modelVersion>
				<groupId>%s</groupId>
				<artifactId>%s</artifactId>
				<version>%s</version>
				<packaging>%s</packaging>
				<dependencies>%s</dependencies>
			</project>
			""";
	private static final String TOOL_CHECK = ":tool:checkstyleMain";
	private static final String VERSION = "0.0.0-loaders";
	/** {@link ConsumerMinSdkTestKitTest#LIB_BUILD} requesting the plugin's version itself, printing its loader. */
	private static final String VERSIONED_LIB_BUILD = LIB_BUILD.replace(
			"id 'com.etk2000.checkstyle'", "id 'com.etk2000.checkstyle' version '" + VERSION + "'"
	) + LOADER_PRINT;

	@Nonnull
	private static BuildResult cacheReuse, cacheStore, codRun, impostorGraph, impostorWarning, separate, shared;
	@Nonnull
	private static Path cache, cod, foreignGraph, foreignWarning, separateProject, sharedProject;
	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static String repository;

	@BeforeAll
	static void buildConsumers() throws Exception {
		repository = writeRepository().toString().replace('\\', '/');
		final var unversioned = LIB_BUILD + LOADER_PRINT;
		// Gradle shares one loader between scripts asking for the same classpath, so tool asks for one more jar
		final var extraJar = TestJars.listing(dir, "extra", "extra/marker.txt").getPath().replace('\\', '/');
		final var toolBuild =
				"buildscript {\n\tdependencies {\n\t\tclasspath files('" + extraJar + "')\n\t}\n}\n\n" + VERSIONED_LIB_BUILD;

		sharedProject = consumer("shared", unversioned, unversioned);
		Files.writeString(
				sharedProject.resolve("build.gradle"),
				"plugins {\n\tid 'com.etk2000.checkstyle' version '" + VERSION + "' apply false\n}\n"
		);
		shared = run(GradleRunner.create(), sharedProject, CORE_CHECK, TOOL_CHECK);

		separateProject = consumer("separate", VERSIONED_LIB_BUILD, toolBuild);
		separate = run(GradleRunner.create(), separateProject, CORE_CHECK, TOOL_CHECK);

		cod = consumer("cod", VERSIONED_LIB_BUILD, toolBuild);
		codRun = run(GradleRunner.create(), cod, CORE_CHECK, TOOL_CHECK, "--configure-on-demand");

		cache = consumer("cache", VERSIONED_LIB_BUILD, toolBuild);
		cacheStore = run(GradleRunner.create(), cache, CORE_CHECK, TOOL_CHECK, "--configuration-cache");
		cacheReuse =
				run(GradleRunner.create(), cache, CORE_CHECK, TOOL_CHECK, "--configuration-cache", "--rerun-tasks");

		foreignGraph = impostor("foreign-graph", CheckstylePlugin.ConsumerGraph.class);
		impostorGraph = run(injected(), foreignGraph, CORE_CHECK, TOOL_CHECK);
		foreignWarning = impostor("foreign-warning", CheckstylePlugin.UnreadableConsumersWarning.class);
		impostorWarning = run(injected(), foreignWarning, CORE_CHECK, TOOL_CHECK, "--configure-on-demand");
	}

	/** {@link ConsumerMinSdkTestKitTest#multiModule} named {@code name}, its libraries' scripts {@code coreBuild} and {@code toolBuild}, resolving plugins from the repository. */
	@CheckReturnValue
	@Nonnull
	private static Path consumer(
			@Nonnull String name, @Nonnull String coreBuild, @Nonnull String toolBuild
	) throws Exception {
		final var project = multiModule(dir, name, 21, "");
		return write(
				project,
				Map.of(
						"core/build.gradle", coreBuild,
						"settings.gradle", "pluginManagement {\n\trepositories {\n\t\tmaven {\n\t\t\turl = uri('"
								+ repository + "')\n\t\t}\n\t}\n}\n"
								+ Files.readString(project.resolve("settings.gradle")),
						"tool/build.gradle", toolBuild
				)
		);
	}

	/** {@link ConsumerMinSdkTestKitTest#multiModule} named {@code name}, its root script registering a service of another type under the name of {@code service}. */
	@CheckReturnValue
	@Nonnull
	private static Path impostor(@Nonnull String name, @Nonnull Class<?> service) throws Exception {
		return write(
				multiModule(dir, name, 21, ""),
				Map.of(
						"build.gradle", """
								import org.gradle.api.services.BuildService
								import org.gradle.api.services.BuildServiceParameters

								abstract class Impostor implements BuildService<BuildServiceParameters.None> {
								}

								gradle.sharedServices.registerIfAbsent('%s', Impostor) {}
								""".formatted(service.getName())
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static GradleRunner injected() {
		return GradleRunner.create().withPluginClasspath(pluginClasspath());
	}

	/** The identity of the class loader each module's plugin classes come from, by module path. */
	@CheckReturnValue
	@Nonnull
	private static Map<String, String> loaders(@Nonnull BuildResult result) {
		final var loaders = new HashMap<String, String>();
		final var matcher = LOADER_LINE.matcher(result.getOutput());
		while (matcher.find())
			loaders.put(matcher.group(1), matcher.group(2));
		assertEquals(2, loaders.size(), result.getOutput());
		return loaders;
	}

	/** What became of {@code task} in {@code result}, null when it never ran, as when the build failed first. */
	@CheckReturnValue
	@Nullable
	static TaskOutcome outcome(@Nonnull BuildResult result, @Nonnull String task) {
		final var ran = result.task(task);
		return ran == null ? null : ran.getOutcome();
	}

	@CheckReturnValue
	@Nonnull
	private static String pom(
			@Nonnull String group, @Nonnull String artifact, @Nonnull String packaging, @Nonnull String dependencies
	) {
		return POM.formatted(group, artifact, VERSION, packaging, dependencies);
	}

	/** {@code project} built by {@code runner} with {@code arguments}, whether the build succeeds or not. */
	@CheckReturnValue
	@Nonnull
	private static BuildResult run(@Nonnull GradleRunner runner, @Nonnull Path project, @Nonnull String... arguments) {
		return runner.withProjectDir(project.toFile()).withArguments(arguments).forwardOutput().run();
	}

	/** A Maven repository holding the plugin jar, its marker and the annotations it depends on. */
	@CheckReturnValue
	@Nonnull
	private static Path writeRepository() throws Exception {
		final var repo = dir.resolve("repo");
		final var jsr305 = "com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2";
		final var plugin = "com/etk2000/checkstyle-rules/" + VERSION + "/checkstyle-rules-" + VERSION;
		final var marker = "com/etk2000/checkstyle/com.etk2000.checkstyle.gradle.plugin/" + VERSION
				+ "/com.etk2000.checkstyle.gradle.plugin-" + VERSION;
		write(
				repo,
				Map.of(
						jsr305 + ".pom", POM.formatted("com.google.code.findbugs", "jsr305", "3.0.2", "jar", ""),
						marker + ".pom", pom(
								"com.etk2000.checkstyle",
								"com.etk2000.checkstyle.gradle.plugin",
								"pom",
								"<dependency><groupId>com.etk2000</groupId><artifactId>checkstyle-rules</artifactId><version>"
										+ VERSION + "</version></dependency>"
						),
						plugin + ".pom", pom(
								"com.etk2000",
								"checkstyle-rules",
								"jar",
								"<dependency><groupId>com.google.code.findbugs</groupId><artifactId>jsr305</artifactId>"
										+ "<version>3.0.2</version></dependency>"
						)
				)
		);
		final var classpath = pluginClasspath();
		Files.copy(classpath.getFirst().toPath(), repo.resolve(plugin + ".jar"));
		Files.copy(classpath.getLast().toPath(), repo.resolve(jsr305 + ".jar"));
		return repo;
	}

	@Test
	public void testForeignConsumerGraphRegistrationIsNotCast() throws Exception {
		assertEquals(TaskOutcome.SUCCESS, outcome(impostorGraph, CORE_CHECK), impostorGraph.getOutput());
		assertFalse(reportsRemoveFirst(foreignGraph, "core"));
		assertTrue(reportsRemoveFirst(foreignGraph, "tool"));
	}

	@Test
	public void testForeignWarningRegistrationIsNotCast() throws Exception {
		assertEquals(TaskOutcome.SUCCESS, outcome(impostorWarning, CORE_CHECK), impostorWarning.getOutput());
		assertEquals(1, occurrences(impostorWarning.getOutput()), impostorWarning.getOutput());
		assertTrue(reportsRemoveFirst(foreignWarning, "core"));
	}

	/** The control: a version declared once, in the root's {@code plugins} block, loads the plugin once for every module. */
	@Test
	public void testRootDeclaredPluginSharesOneLoader() throws Exception {
		final var loaders = loaders(shared);
		assertEquals(loaders.get(":core"), loaders.get(":tool"), "the modules did not share the plugin's loader");
		assertEquals(TaskOutcome.SUCCESS, outcome(shared, CORE_CHECK), shared.getOutput());
		assertFalse(reportsRemoveFirst(sharedProject, "core"));
		assertTrue(reportsRemoveFirst(sharedProject, "tool"));
	}

	@Test
	public void testSubprojectLoadersReuseTheConfigurationCache() throws Exception {
		final var loaders = loaders(cacheStore);
		assertNotEquals(loaders.get(":core"), loaders.get(":tool"), "the modules shared one plugin loader");
		assertTrue(cacheReuse.getOutput().contains("Reusing configuration cache."), cacheReuse.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(cacheReuse, CORE_CHECK), cacheReuse.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(cacheReuse, TOOL_CHECK), cacheReuse.getOutput());
		assertFalse(reportsRemoveFirst(cache, "core"));
	}

	/** Each class loader's warning service warns once, so two modules loading the plugin apart warn twice. */
	@Test
	public void testSubprojectLoadersWarnWithoutConsumers() throws Exception {
		final var loaders = loaders(codRun);
		assertNotEquals(loaders.get(":core"), loaders.get(":tool"), "the modules shared one plugin loader");
		assertEquals(TaskOutcome.SUCCESS, outcome(codRun, CORE_CHECK), codRun.getOutput());
		assertEquals(2, occurrences(codRun.getOutput()), codRun.getOutput());
		assertTrue(reportsRemoveFirst(cod, "core"));
		assertTrue(reportsRemoveFirst(cod, "tool"));
	}

	@Test
	public void testSubprojectsLoadingThePluginSeparatelyBuild() throws Exception {
		final var loaders = loaders(separate);
		assertNotEquals(loaders.get(":core"), loaders.get(":tool"), "the modules shared one plugin loader");
		assertEquals(TaskOutcome.SUCCESS, outcome(separate, CORE_CHECK), separate.getOutput());
		assertFalse(reportsRemoveFirst(separateProject, "core"));
		assertTrue(reportsRemoveFirst(separateProject, "tool"));
	}
}