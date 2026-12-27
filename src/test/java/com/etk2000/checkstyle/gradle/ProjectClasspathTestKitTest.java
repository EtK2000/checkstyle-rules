package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.REMOVER;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.REMOVER_PATH;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestJars;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.BuildTask;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Real consumer builds applying the plugin, one Java-like and one Android-like (fake
 * {@code androidComponents} and variant configurations, no AGP): the checkstyle task and the fix
 * task each resolve types from the consumer's own classpath, so they agree on every type, whether
 * the consumer's jars hold it, Checkstyle's or Gradle's do, or only a JDK package Android lacks.
 */
public class ProjectClasspathTestKitTest {
	/**
	 * How long before a consumer's build the sources it is written with last changed, so a file system
	 * storing times to the second never gives a source and the class compiled from it one time.
	 */
	private static final long SOURCE_AGE_SECONDS = 10;
	/** The lib jar, the Android-only jar and the Android boot classpath's two jars, filled in by {@code formatted}. */
	static final String ANDROID_BUILD = """
			import org.gradle.api.artifacts.transform.*

			plugins {
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			abstract class AsClassesJar implements TransformAction<TransformParameters.None> {
				@InputArtifact
				abstract Provider<FileSystemLocation> getInputArtifact()

				void transform(TransformOutputs outputs) {
					outputs.file(inputArtifact.get().asFile)
				}
			}

			class FakeSdkComponents {
				Provider<List<RegularFile>> bootClasspath
			}

			class FakeAndroidComponents {
				FakeSdkComponents sdkComponents
			}

			def artifactType = Attribute.of('artifactType', String)
			dependencies.registerTransform(AsClassesJar) {
				from.attribute(artifactType, 'jar')
				to.attribute(artifactType, 'android-classes-jar')
			}
			configurations {
				debugCompileClasspath { canBeConsumed = false }
				debugUnitTestCompileClasspath { canBeConsumed = false }
			}
			dependencies {
				debugCompileClasspath files('%s')
			}
			def boot = ['%s', '%s'].collect { objects.fileProperty().fileValue(new File(it)).get() }
			extensions.add('androidComponents', new FakeAndroidComponents(sdkComponents: new FakeSdkComponents(bootClasspath: provider { boot })))
			checkstyle {
				ignoreFailures = true
			}
			""";
	/** The variant's Java compile task, writing its classes where AGP's does. */
	static final String ANDROID_JAVA_COMPILE = """

			abstract class FakeJavaCompile extends DefaultTask {
				@OutputDirectory
				abstract DirectoryProperty getDestinationDirectory()

				@TaskAction
				void compile() {
				}
			}

			tasks.register('compileDebugJavaWithJavac', FakeJavaCompile) {
				destinationDirectory = layout.buildDirectory.dir('intermediates/javac/debug/classes')
			}
			""";
	/** AGP's shape: the variant's Java compile task depends on {@code preBuild}, which a build may make depend on a checkstyle task. */
	private static final String ANDROID_PRE_BUILD = ANDROID_JAVA_COMPILE + """
			tasks.register('preBuild') {
				dependsOn 'checkstyleMain'
			}
			tasks.named('compileDebugJavaWithJavac') {
				dependsOn 'preBuild'
			}
			""";
	static final String ANDROID_SOURCE = """
			package demo;

			import android.view.FakeList;
			import javax.management.AttributeList;
			import lib.Bag;

			class Holder {
				Holder(Bag bag, FakeList fake, AttributeList attributes) {}
			}
			""";
	private static final String JAVA_BUILD = """
			plugins {
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			configurations {
				compileClasspath { canBeConsumed = false }
			}
			dependencies {
				compileClasspath files('%s')
			}
			checkstyle {
				ignoreFailures = true
			}
			tasks.named('checkstyleMain') {
				configProperties = [consumer: 'top-level']
			}
			""";
	/** A consumer applying the {@code java} plugin first, whose own checkstyle task sets a property the extension sets too. */
	private static final String JAVA_PLUGIN_BUILD = """
			plugins {
				id 'java'
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			checkstyle {
				ignoreFailures = true
			}
			tasks.named('checkstyleMain') {
				configProperties = [minSdk: '34']
			}
			""";
	/** {@link #JAVA_PLUGIN_BUILD} applying the {@code java} plugin after this one. */
	private static final String JAVA_PLUGIN_AFTER_BUILD = JAVA_PLUGIN_BUILD.replace(
			"\tid 'java'\n\tid 'com.etk2000.checkstyle'\n",
			"\tid 'com.etk2000.checkstyle'\n\tid 'java'\n"
	);
	static final String JAVA_PLUGIN_MAIN_BAG = """
			package demo;

			import java.util.ArrayList;

			public class MainBag extends ArrayList<String> {
			}
			""";
	static final String JAVA_PLUGIN_TEST_SOURCE = """
			package demo;

			class HolderTest {
				HolderTest(MainBag bag) {}
			}
			""";
	private static final String JAVA_SOURCE = """
			package demo;

			import com.google.common.collect.HashMultiset;
			import kotlin.collections.ArrayDeque;
			import lib.Bag;

			class Holder {
				Holder(Bag bag, HashMultiset<String> multiset, ArrayDeque<String> deque) {}
			}
			""";
	/** A {@code java} module whose checks read only its own classes, which no dependency carries. */
	static final String MODULE_BUILD = """
			plugins {
				id 'java'
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			checkstyle {
				ignoreFailures = true
			}
			""";
	static final String MODULE_COUNTER = """
			package demo;

			public class Counter {
				public int count() {
					return 1;
				}
			}
			""";
	static final String MODULE_HOLDER = """
			package demo;

			class Holder {
				int total(Counter counter) {
					final int count = counter.count();
					return count;
				}
			}
			""";

	@Nonnull
	private static BuildResult androidCycle, byNameReuse, byNameRun, cacheReuse, checkstyleCycle, javaPluginAfterReuse, lateMapFix, lateMapReuse, moduleCheck, moduleCycle,
			moduleFix, moduleUncompiled, multiModuleCacheReuse, relocated, relocatedAgain, sdkInstalled, sdkInstalledReuse, sdkMissing, sdkMissingAgain;
	@Nonnull
	private static List<String> androidReport, cacheReuseReport, javaPluginAfterMainReport, javaPluginAfterTestReport, javaPluginMainReport,
			javaPluginTestRemoveReport, javaPluginTestReport, javaReport, lateMapReport, moduleReport, moduleUncompiledReport,
			sdkInstalledReport, sdkInstalledReuseReport, sdkMissingReport;
	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static String androidFixed, javaFixed, moduleFixed;

	@BeforeAll
	static void buildConsumers() throws Exception {
		final var lib = TestJars.jar(dir, "bag");
		final var androidJar = TestJars.jar(dir, "fakelist");
		final var androidJava = TestJars.listing(
				dir, "android-java", "java/lang/Object.class", "java/util/ArrayList.class", "java/io/Serializable.class"
		);

		final var java = consumer("java", JAVA_BUILD.formatted(lib.getPath()), JAVA_SOURCE);
		build(java, "checkstyleMain", "--configuration-cache");
		javaReport = report(java);
		cacheReuse = build(java, "checkstyleMain", "--configuration-cache", "--rerun-tasks");
		cacheReuseReport = report(java);
		build(java, "checkstyleFix");
		javaFixed = Files.readString(java.resolve("src/main/java/demo/Holder.java"));

		final var lateMap = consumer(
				"late-map",
				JAVA_BUILD.formatted(lib.getPath())
						+ "afterEvaluate {\n\tcheckstyle.configProperties = [custom: 'x']\n}\n",
				JAVA_SOURCE
		);
		build(lateMap, "checkstyleMain", "--configuration-cache");
		lateMapReuse = build(lateMap, "checkstyleMain", "--configuration-cache", "--rerun-tasks");
		lateMapReport = report(lateMap);
		lateMapFix = build(lateMap, "checkstyleFix");

		final var androidBuild = ANDROID_BUILD.formatted(lib.getPath(), androidJar.getPath(), androidJava.getPath());
		final var android = consumer("android", androidBuild, ANDROID_SOURCE);
		build(android, "checkstyleMain");
		androidReport = report(android);
		build(android, "checkstyleFix");
		androidFixed = Files.readString(android.resolve("src/main/java/demo/Holder.java"));
		androidCycle = build(
				consumer("android-cycle", androidBuild + ANDROID_PRE_BUILD, ANDROID_SOURCE),
				"compileDebugJavaWithJavac"
		);

		final var javaPlugin = consumer(
				"java-plugin",
				"",
				JAVA_PLUGIN_BUILD,
				Map.of(
						"src/main/java/demo/MainBag.java", JAVA_PLUGIN_MAIN_BAG,
						REMOVER_PATH, REMOVER,
						"src/test/java/demo/HolderTest.java", JAVA_PLUGIN_TEST_SOURCE,
						"src/test/java/demo/test/Remover.java", REMOVER.replace("package demo;", "package demo.test;")
				)
		);
		build(javaPlugin, "classes");
		build(javaPlugin, "checkstyleMain", "checkstyleTest");
		javaPluginMainReport = errors(javaPlugin, "main", "PreferSpecificApiCheck");
		javaPluginTestRemoveReport = errors(javaPlugin, "test", "PreferSpecificApiCheck");
		javaPluginTestReport = errors(javaPlugin, "test", "PreferCollectionInterfaceCheck");

		final var javaPluginAfter = consumer(
				"java-plugin-after",
				"",
				JAVA_PLUGIN_AFTER_BUILD,
				Map.of(
						"src/main/java/demo/MainBag.java", JAVA_PLUGIN_MAIN_BAG,
						REMOVER_PATH, REMOVER,
						"src/test/java/demo/HolderTest.java", JAVA_PLUGIN_TEST_SOURCE,
						"src/test/java/demo/test/Remover.java", REMOVER.replace("package demo;", "package demo.test;")
				)
		);
		build(javaPluginAfter, "classes");
		build(javaPluginAfter, "checkstyleMain", "checkstyleTest", "--configuration-cache");
		javaPluginAfterMainReport = errors(javaPluginAfter, "main", "PreferSpecificApiCheck");
		javaPluginAfterTestReport = errors(javaPluginAfter, "test", "PreferCollectionInterfaceCheck");
		javaPluginAfterReuse =
				build(javaPluginAfter, "checkstyleMain", "checkstyleTest", "--configuration-cache", "--rerun-tasks");

		final var moduleSources = Map.of(
				"src/main/java/demo/Counter.java", MODULE_COUNTER,
				"src/main/java/demo/Holder.java", MODULE_HOLDER
		);
		final var module = consumer("module", "", MODULE_BUILD, moduleSources);
		build(module, "compileJava");
		moduleCheck = build(module, "checkstyleMain");
		moduleReport = errors(module, "main", "PreferVarCheck");
		moduleFix = build(module, "checkstyleFix");
		moduleFixed = Files.readString(module.resolve("src/main/java/demo/Holder.java"));
		final var uncompiled = consumer("module-uncompiled", "", MODULE_BUILD, moduleSources);
		moduleUncompiled = build(uncompiled, "checkstyleMain", "-x", "compileJava");
		moduleUncompiledReport = errors(uncompiled, "main", "PreferVarCheck");
		moduleCycle = build(
				consumer(
						"module-cycle",
						"",
						MODULE_BUILD + "\ntasks.named('compileJava') {\n\tdependsOn 'checkstyleFix'\n}\n",
						moduleSources
				),
				"compileJava"
		);
		checkstyleCycle = build(
				consumer(
						"checkstyle-cycle",
						"",
						MODULE_BUILD + "\ntasks.named('compileJava') {\n\tdependsOn 'checkstyleMain'\n}\n",
						moduleSources
				),
				"compileJava"
		);

		final var byName = consumer(
				"by-name",
				JAVA_BUILD.formatted(lib.getPath())
						+ "tasks.register('lint') {\n\tdependsOn 'checkstyleMain', 'checkstyleTest'\n}\n",
				JAVA_SOURCE
		);
		byNameRun = build(byName, "lint", "--configuration-cache");
		byNameReuse = build(byName, "lint", "--configuration-cache", "--rerun-tasks");

		// AGP's boot classpath query throws until the SDK platform is installed, which sdk-ready stands for
		final var sdkLater = consumer(
				"android-sdk-later",
				"buildCache {\n\tlocal {\n\t\tdirectory = file('"
						+ dir.resolve("sdk-later-cache").toString().replace('\\', '/') + "')\n\t}\n}\n",
				ANDROID_BUILD.formatted(lib.getPath(), androidJar.getPath(), androidJava.getPath())
						.replace(
								"provider { boot }",
								"provider { if (!file('sdk-ready').exists()) throw new IllegalStateException('android-36 is not installed'); boot }"
						),
				Map.of("src/main/java/demo/Holder.java", ANDROID_SOURCE)
		);
		final String[] cachedRun = {"checkstyleMain", "--build-cache", "--configuration-cache"};
		sdkMissing = build(sdkLater, cachedRun);
		sdkMissingReport = report(sdkLater);
		sdkMissingAgain = build(sdkLater, cachedRun);
		Files.writeString(sdkLater.resolve("sdk-ready"), "");
		sdkInstalled = build(sdkLater, cachedRun);
		sdkInstalledReport = report(sdkLater);
		sdkInstalledReuse =
				build(sdkLater, "checkstyleMain", "--build-cache", "--configuration-cache", "--rerun-tasks");
		sdkInstalledReuseReport = report(sdkLater);

		final var multiModule = consumer(
				"multi-module",
				"include 'app', 'lib'\n",
				"",
				Map.of(
						"app/build.gradle", JAVA_BUILD.formatted(lib.getPath()),
						"app/src/main/java/demo/Holder.java", JAVA_SOURCE,
						"lib/build.gradle", JAVA_BUILD.formatted(lib.getPath()),
						"lib/src/main/java/demo/Holder.java", JAVA_SOURCE
				)
		);
		build(multiModule, "checkstyleMain", "--configuration-cache");
		multiModuleCacheReuse = build(multiModule, "checkstyleMain", "--configuration-cache", "--rerun-tasks");

		// the same consumer checked out in two places, sharing one build cache
		final var cache = "buildCache {\n\tlocal {\n\t\tdirectory = file('"
				+ dir.resolve("build-cache").toString().replace('\\', '/') + "')\n\t}\n}\n";
		final var sources = Map.of("src/main/java/demo/Holder.java", JAVA_SOURCE);
		build(
				consumer("checkout-one", cache, JAVA_BUILD.formatted(lib.getPath()), sources),
				"checkstyleMain",
				"--build-cache"
		);
		final var checkoutTwo = consumer("checkout-two", cache, JAVA_BUILD.formatted(lib.getPath()), sources);
		relocated = build(checkoutTwo, "checkstyleMain", "--build-cache");
		relocatedAgain = build(checkoutTwo, "checkstyleMain", "--build-cache");
	}

	@CheckReturnValue
	@Nonnull
	private static Path consumer(
			@Nonnull String name, @Nonnull String buildScript, @Nonnull String source
	) throws Exception {
		return consumer(name, "", buildScript, Map.of("src/main/java/demo/Holder.java", source));
	}

	/** {@link #consumer(Path, String, String, String, Map)} under this class's directory. */
	@CheckReturnValue
	@Nonnull
	private static Path consumer(
			@Nonnull String name,
			@Nonnull String settings,
			@Nonnull String buildScript,
			@Nonnull Map<String, String> sources
	) throws Exception {
		return consumer(dir, name, settings, buildScript, sources);
	}

	/**
	 * A consumer named {@code name} under {@code parent}, its settings script also holding
	 * {@code settings}, with each source at its relative path, last changed
	 * {@link #SOURCE_AGE_SECONDS} ago.
	 */
	@CheckReturnValue
	@Nonnull
	static Path consumer(
			@Nonnull Path parent,
			@Nonnull String name,
			@Nonnull String settings,
			@Nonnull String buildScript,
			@Nonnull Map<String, String> sources
	) throws Exception {
		final var project = Files.createDirectories(parent.resolve(name));
		Files.writeString(project.resolve("settings.gradle"), settings + "rootProject.name = '" + name + "'\n");
		Files.writeString(project.resolve("build.gradle"), buildScript);
		write(project, sources);
		final var written = FileTime.from(Instant.now().minusSeconds(SOURCE_AGE_SECONDS));
		for (var source : sources.keySet())
			Files.setLastModifiedTime(project.resolve(source), written);
		return project;
	}

	/** Each error of {@code check} (its simple name) in the {@code report} report, as {@code line: message}. */
	@CheckReturnValue
	@Nonnull
	static List<String> errors(
			@Nonnull Path project, @Nonnull String report, @Nonnull String check
	) throws Exception {
		final var errors = new ArrayList<String>();
		final var pattern = Pattern.compile(
				"<error line=\"(\\d+)\"[^>]*message=\"([^\"]+)\" source=\"com\\.etk2000\\.checkstyle\\." + check
						+ "\"/>"
		);
		final var matcher =
				pattern.matcher(Files.readString(project.resolve("build/reports/checkstyle/" + report + ".xml")));
		while (matcher.find())
			errors.add(matcher.group(1) + ": " + matcher.group(2).replace("&apos;", "'"));
		return errors;
	}

	/** Each PreferCollectionInterface error of the main report, as {@code line: message}. */
	@CheckReturnValue
	@Nonnull
	private static List<String> report(@Nonnull Path project) throws Exception {
		return errors(project, "main", "PreferCollectionInterfaceCheck");
	}

	@Test
	public void testAndroidLikeCheckAndFixAgree() {
		assertEquals(List.of("8: Use 'List' instead of 'Bag'.", "8: Use 'List' instead of 'FakeList'."), androidReport);
		assertTrue(androidFixed.contains("Holder(List bag, List fake, AttributeList attributes) {}"), androidFixed);
	}

	/** The checkstyle task builds none of the module's own classes, so a variant's compile task can depend on it through {@code preBuild}. */
	@Test
	public void testAndroidLikeCheckstyleRunsBeforeTheCompileTaskDependingOnIt() {
		final var ran = List.of(":checkstyleMain", ":preBuild", ":compileDebugJavaWithJavac");
		assertEquals(
				ran,
				androidCycle.getTasks().stream().map(BuildTask::getPath).filter(ran::contains).toList(),
				androidCycle.getOutput()
		);
	}

	/** A module without the {@code java} plugin names the plugin's own tasks in {@code dependsOn}, which never consults a task rule. */
	@Test
	public void testByNameReferencesFindThePluginsOwnTasks() {
		assertEquals(TaskOutcome.SUCCESS, byNameRun.task(":checkstyleMain").getOutcome(), byNameRun.getOutput());
		assertEquals(TaskOutcome.SKIPPED, byNameRun.task(":checkstyleTest").getOutcome(), byNameRun.getOutput());
		assertTrue(byNameReuse.getOutput().contains("Reusing configuration cache."), byNameReuse.getOutput());
		assertEquals(TaskOutcome.SUCCESS, byNameReuse.task(":checkstyleMain").getOutcome(), byNameReuse.getOutput());
	}

	@Test
	public void testCheckAndFixAgreeOnCheckstyleOnlyType() {
		assertTrue(javaReport.stream().noneMatch(error -> error.contains("HashMultiset")), javaReport.toString());
		assertTrue(javaFixed.contains("HashMultiset<String> multiset"), javaFixed);
	}

	@Test
	public void testCheckAndFixAgreeOnGradleOnlyType() {
		assertTrue(javaReport.stream().noneMatch(error -> error.contains("ArrayDeque")), javaReport.toString());
		assertTrue(javaFixed.contains("ArrayDeque<String> deque"), javaFixed);
	}

	@Test
	public void testCheckAndFixAgreeOnProjectJarType() {
		assertEquals(List.of("8: Use 'List' instead of 'Bag'."), javaReport);
		assertTrue(javaFixed.contains("Holder(List bag, "), javaFixed);
	}

	/** A checkstyle task builds nothing of the module's own, so a build making the compile task depend on it has no cycle. */
	@Test
	public void testCheckstyleRunsBeforeTheCompileTaskDependingOnIt() {
		final var ran = List.of(":checkstyleMain", ":compileJava");
		assertEquals(
				ran,
				checkstyleCycle.getTasks().stream().map(BuildTask::getPath).filter(ran::contains).toList(),
				checkstyleCycle.getOutput()
		);
		assertEquals(TaskOutcome.SUCCESS, checkstyleCycle.task(":compileJava").getOutcome(), checkstyleCycle.getOutput());
	}

	@Test
	public void testCheckstyleWithoutCompiledOutputIsQuiet() {
		assertEquals(
				TaskOutcome.SUCCESS, moduleUncompiled.task(":checkstyleMain").getOutcome(), moduleUncompiled.getOutput()
		);
		assertNull(moduleUncompiled.task(":compileJava"), moduleUncompiled.getOutput());
		assertEquals(List.of(), moduleUncompiledReport);
	}

	@Test
	public void testConfigurationCacheReuse() {
		assertTrue(cacheReuse.getOutput().contains("Reusing configuration cache."), cacheReuse.getOutput());
		assertEquals(javaReport, cacheReuseReport);
	}

	/** The task's own {@code minSdk} 34 reaches the check, which reports the same call at the extension's level. */
	@Test
	public void testConsumerTaskPropertyReachesTheCheck() {
		assertEquals(List.of(), javaPluginMainReport);
		assertEquals(List.of("7: Use '.removeFirst()' instead of '.remove(0)'."), javaPluginTestRemoveReport);
	}

	/** A fix task builds nothing, so a build making the compile task depend on it has no cycle. */
	@Test
	public void testFixTaskRunsBeforeTheCompileTaskDependingOnIt() {
		final var ran = List.of(":checkstyleFix", ":compileJava");
		assertEquals(
				ran,
				moduleCycle.getTasks().stream().map(BuildTask::getPath).filter(ran::contains).toList(),
				moduleCycle.getOutput()
		);
		assertEquals(TaskOutcome.SUCCESS, moduleCycle.task(":compileJava").getOutcome(), moduleCycle.getOutput());
	}

	/** The classes an earlier build compiled, after the sources last changed, are read, though neither task compiles them. */
	@Test
	public void testJavaMainSourcesResolveMainClasses() {
		assertNull(moduleCheck.task(":compileJava"), moduleCheck.getOutput());
		assertEquals(List.of("5: Local variable must use 'var' instead of an explicit type."), moduleReport);
		assertNull(moduleFix.task(":compileJava"), moduleFix.getOutput());
		assertTrue(moduleFixed.contains("\t\tfinal var count = counter.count();\n"), moduleFixed);
	}

	/** Applied after this plugin, the {@code java} plugin's tasks are the checkstyle tasks, the top-level {@code tasks.named} configuring its own. */
	@Test
	public void testJavaPluginAppliedAfterwardsOwnsTheCheckstyleTasks() {
		assertTrue(
				JAVA_PLUGIN_AFTER_BUILD.startsWith("plugins {\n\tid 'com.etk2000.checkstyle'\n\tid 'java'\n}"),
				JAVA_PLUGIN_AFTER_BUILD
		);
		assertEquals(List.of(), javaPluginAfterMainReport);
		assertEquals(List.of("4: Use 'List' instead of 'MainBag'."), javaPluginAfterTestReport);
		assertTrue(
				javaPluginAfterReuse.getOutput().contains("Reusing configuration cache."),
				javaPluginAfterReuse.getOutput()
		);
		assertEquals(
				TaskOutcome.SUCCESS,
				javaPluginAfterReuse.task(":checkstyleTest").getOutcome(),
				javaPluginAfterReuse.getOutput()
		);
	}

	@Test
	public void testJavaTestSourcesResolveMainClasses() {
		assertEquals(List.of("4: Use 'List' instead of 'MainBag'."), javaPluginTestReport);
	}

	/** A script replacing the extension's map in its own {@code afterEvaluate} drops {@code minSdk}, which the bundled config has no default for. */
	@Test
	public void testLateMapKeepsMinSdkAcrossConfigurationCacheReuse() {
		assertTrue(lateMapReuse.getOutput().contains("Reusing configuration cache."), lateMapReuse.getOutput());
		assertEquals(javaReport, lateMapReport);
		assertEquals(TaskOutcome.SUCCESS, lateMapFix.task(":checkstyleFix").getOutcome(), lateMapFix.getOutput());
	}

	/** Each module's checkstyle task is restored from the configuration cache and runs, its classpath handed over again. */
	@Test
	public void testMultiModuleConfigurationCacheReuse() {
		assertTrue(
				multiModuleCacheReuse.getOutput().contains("Reusing configuration cache."),
				multiModuleCacheReuse.getOutput()
		);
		assertEquals(TaskOutcome.SUCCESS, multiModuleCacheReuse.task(":app:checkstyleMain").getOutcome());
		assertEquals(TaskOutcome.SUCCESS, multiModuleCacheReuse.task(":lib:checkstyleMain").getOutcome());
	}

	@Test
	public void testRelocatedCheckoutHitsTheBuildCache() {
		assertEquals(TaskOutcome.FROM_CACHE, relocated.task(":checkstyleMain").getOutcome(), relocated.getOutput());
	}

	/** A module without the {@code java} plugin has no classes of its own to read, so nothing keeps its result from being reused. */
	@Test
	public void testRelocatedCheckoutIsUpToDateOnRerun() {
		assertEquals(
				TaskOutcome.UP_TO_DATE, relocatedAgain.task(":checkstyleMain").getOutcome(), relocatedAgain.getOutput()
		);
	}

	/** Once the SDK is installed, the check runs again, stores the configuration cache and reuses it, resolving Android types. */
	@Test
	public void testSdkInstalledLaterRerunsAndResolvesAndroidTypes() {
		assertEquals(TaskOutcome.SUCCESS, sdkInstalled.task(":checkstyleMain").getOutcome());
		assertEquals(
				List.of("8: Use 'List' instead of 'Bag'.", "8: Use 'List' instead of 'FakeList'."), sdkInstalledReport
		);
		assertTrue(
				sdkInstalledReuse.getOutput().contains("Reusing configuration cache."), sdkInstalledReuse.getOutput()
		);
		assertEquals(sdkInstalledReport, sdkInstalledReuseReport);
	}

	/**
	 * With AGP's query throwing, the check runs without Android types after one warning, and its result
	 * is neither cached, taken as up to date nor stored in the configuration cache, so a second run
	 * with the same inputs runs it again.
	 */
	@Test
	public void testSdkMissingRunIsNeverReused() {
		assertEquals(1, sdkMissing.getOutput().split("gave no boot classpath", -1).length - 1, sdkMissing.getOutput());
		// without the boot classpath the whole JDK stays visible, javax.management included
		assertEquals(
				List.of("8: Use 'List' instead of 'Bag'.", "8: Use 'List' instead of 'AttributeList'."),
				sdkMissingReport
		);
		assertEquals(TaskOutcome.SUCCESS, sdkMissingAgain.task(":checkstyleMain").getOutcome());
		assertFalse(sdkMissingAgain.getOutput().contains("Reusing configuration cache."), sdkMissingAgain.getOutput());
	}
}