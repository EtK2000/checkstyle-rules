package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static com.etk2000.checkstyle.gradle.PluginClassLoadersTestKitTest.outcome;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.ANDROID_BUILD;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.ANDROID_JAVA_COMPILE;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.ANDROID_SOURCE;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.JAVA_PLUGIN_MAIN_BAG;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.JAVA_PLUGIN_TEST_SOURCE;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_BUILD;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_COUNTER;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_HOLDER;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.consumer;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.errors;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Consumer builds run again after their module's own classes appear, change or go: a checkstyle
 * task's result, which read whichever classes the last compile left, is reused, as up to date or
 * from the build cache, only while the module holds no class of its own, so a result read without
 * the classes is never replayed once they exist, nor one read with them after they are gone.
 */
public class ModuleClassesReuseTestKitTest {
	private static final Map<String, String> SOURCES = Map.of(
			"src/main/java/demo/Counter.java", MODULE_COUNTER,
			"src/main/java/demo/Holder.java", MODULE_HOLDER
	);
	/** A module whose test sources read a main class through a check, which reports it only once it resolves. */
	private static final Map<String, String> TEST_SOURCES = Map.of(
			"src/main/java/demo/MainBag.java", JAVA_PLUGIN_MAIN_BAG,
			"src/test/java/demo/HolderTest.java", JAVA_PLUGIN_TEST_SOURCE
	);
	private static final String CHECK_MAIN = ":checkstyleMain";
	private static final String CHECK_TEST = ":checkstyleTest";
	private static final String COMPILE_JAVA = ":compileJava";
	private static final String COMPILE_TEST_JAVA = ":compileTestJava";
	private static final String MAIN_CLASSES = "build/classes/java/main";
	/**
	 * A module whose main classes, compiled earlier and moved to {@code stash}, return to the classes
	 * directory as {@code checkstyleMain} runs: after its inputs are read, before the plugin hands it
	 * its classpath, as a compile running beside it in a parallel build writes them.
	 */
	private static final String MID_RUN_BUILD = MODULE_BUILD + """

			tasks.named('checkstyleMain') {
				def stash = file('stash')
				def classes = file('build/classes/java/main')
				doFirst {
					if (stash.exists()) {
						classes.parentFile.mkdirs()
						stash.renameTo(classes)
					}
				}
			}
			""";
	private static final String PREFER_VAR = "PreferVarCheck";
	private static final String PREFER_VAR_ERROR = "5: Local variable must use 'var' instead of an explicit type.";

	@Nonnull
	private static BuildResult android, androidCompiled, cacheLoadCompiled, cacheLoadUncompiled, cacheStoreCompiled,
			cacheStoreUncompiled, ccCompiledReuse, ccReuseAfterCompile, custom, customCompiled, deleted, empty,
			emptyFromCache, emptyPackages, fixCompiled, fixUncompiled, inPlaceCompiled, inPlaceCompiledAgain,
			inPlaceUncompiled, midRun, midRunAfter, midRunCacheLoad, nonClassFile, orderAndroid, orderCustom,
			orderMain, orderMainAlone, orderMainTestCompile, orderTest, orderTestAlone, sameBuildCompile, stale,
			testBoth, testMain, testNone, testOnly;
	@Nonnull
	private static List<String> cacheLoadCompiledReport, cacheLoadUncompiledReport, cacheStoreUncompiledReport,
			ccReuseAfterCompileReport, deletedReport, emptyFromCacheReport, inPlaceCompiledReport, midRunAfterReport,
			midRunCacheLoadReport, midRunReport, sameBuildCompileReport, staleReport, testMainReport;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void buildConsumers() throws Exception {
		final var inPlace = consumer(dir, "in-place", "", MODULE_BUILD, SOURCES);
		check(inPlace);
		inPlaceUncompiled = check(inPlace);
		build(inPlace, "compileJava", "--no-watch-fs");
		inPlaceCompiled = check(inPlace);
		inPlaceCompiledReport = errors(inPlace, "main", PREFER_VAR);
		inPlaceCompiledAgain = check(inPlace);
		deleteRecursively(inPlace.resolve("build/classes"));
		deleted = check(inPlace);
		deletedReport = errors(inPlace, "main", PREFER_VAR);

		final var emptyDir = consumer(dir, "empty-dir", cache("empty-cache"), MODULE_BUILD, SOURCES);
		Files.createDirectories(emptyDir.resolve(MAIN_CLASSES));
		check(emptyDir, "--build-cache");
		empty = check(emptyDir, "--build-cache");
		deleteRecursively(emptyDir.resolve("build/reports/checkstyle"));
		emptyFromCache = check(emptyDir, "--build-cache");
		emptyFromCacheReport = errors(emptyDir, "main", PREFER_VAR);

		final var loadCache = cache("load-cache");
		check(consumer(dir, "load-one", loadCache, MODULE_BUILD, SOURCES), "--build-cache");
		final var loadTwo = consumer(dir, "load-two", loadCache, MODULE_BUILD, SOURCES);
		cacheLoadUncompiled = check(loadTwo, "--build-cache");
		cacheLoadUncompiledReport = errors(loadTwo, "main", PREFER_VAR);
		final var loadThree = consumer(dir, "load-three", loadCache, MODULE_BUILD, SOURCES);
		build(loadThree, "compileJava", "--no-watch-fs");
		cacheLoadCompiled = check(loadThree, "--build-cache");
		cacheLoadCompiledReport = errors(loadThree, "main", PREFER_VAR);

		final var storeCache = cache("store-cache");
		final var storeOne = consumer(dir, "store-one", storeCache, MODULE_BUILD, SOURCES);
		build(storeOne, "compileJava", "--no-watch-fs");
		cacheStoreCompiled = check(storeOne, "--build-cache", "--info");
		final var storeTwo = consumer(dir, "store-two", storeCache, MODULE_BUILD, SOURCES);
		cacheStoreUncompiled = check(storeTwo, "--build-cache");
		cacheStoreUncompiledReport = errors(storeTwo, "main", PREFER_VAR);

		final var staleProject = consumer(dir, "stale", "", MODULE_BUILD, SOURCES);
		build(staleProject, "compileJava", "--no-watch-fs");
		final var compiled = Files.getLastModifiedTime(staleProject.resolve(MAIN_CLASSES + "/demo/Counter.class"));
		for (var source : SOURCES.keySet())
			Files.setLastModifiedTime(staleProject.resolve(source), FileTime.fromMillis(compiled.toMillis() + 10_000));
		check(staleProject);
		stale = check(staleProject);
		staleReport = errors(staleProject, "main", PREFER_VAR);

		final var noClasses = consumer(dir, "no-classes", "", MODULE_BUILD, SOURCES);
		Files.createDirectories(noClasses.resolve(MAIN_CLASSES + "/demo"));
		check(noClasses);
		emptyPackages = check(noClasses);
		write(noClasses, Map.of(MAIN_CLASSES + "/META-INF/demo.kotlin_module", "x"));
		nonClassFile = check(noClasses);

		final var ccStore = consumer(dir, "cc-store", "", MODULE_BUILD, SOURCES);
		check(ccStore, "--configuration-cache");
		build(ccStore, "compileJava", "--no-watch-fs");
		ccReuseAfterCompile = check(ccStore, "--configuration-cache");
		ccReuseAfterCompileReport = errors(ccStore, "main", PREFER_VAR);
		final var ccCompiled = consumer(dir, "cc-compiled", "", MODULE_BUILD, SOURCES);
		build(ccCompiled, "compileJava", "--no-watch-fs");
		check(ccCompiled, "--configuration-cache");
		ccCompiledReuse = check(ccCompiled, "--configuration-cache");

		final var sameBuild = consumer(
				dir,
				"same-build",
				"",
				MODULE_BUILD + "\ntasks.named('checkstyleMain') {\n\tmustRunAfter 'compileJava'\n}\n",
				SOURCES
		);
		check(sameBuild);
		sameBuildCompile = build(sameBuild, "compileJava", "checkstyleMain", "--no-watch-fs");
		sameBuildCompileReport = errors(sameBuild, "main", PREFER_VAR);

		final var midRunCache = cache("mid-run-cache");
		final var midRunProject = consumer(dir, "mid-run", midRunCache, MID_RUN_BUILD, SOURCES);
		build(midRunProject, "compileJava", "--no-watch-fs");
		Files.move(midRunProject.resolve(MAIN_CLASSES), midRunProject.resolve("stash"));
		midRun = check(midRunProject, "--build-cache");
		midRunReport = errors(midRunProject, "main", PREFER_VAR);
		midRunAfter = check(midRunProject, "--build-cache");
		midRunAfterReport = errors(midRunProject, "main", PREFER_VAR);
		final var midRunLoad = consumer(dir, "mid-run-load", midRunCache, MID_RUN_BUILD, SOURCES);
		midRunCacheLoad = check(midRunLoad, "--build-cache");
		midRunCacheLoadReport = errors(midRunLoad, "main", PREFER_VAR);

		orderMain = build(consumer(dir, "order-main", "", MODULE_BUILD, SOURCES), "checkstyleMain", "compileJava");
		orderMainAlone = build(consumer(dir, "order-main-alone", "", MODULE_BUILD, SOURCES), "checkstyleMain");
		orderMainTestCompile = build(
				consumer(dir, "order-main-test-compile", "", MODULE_BUILD, TEST_SOURCES),
				"checkstyleMain",
				"compileTestJava"
		);
		orderTest = build(
				consumer(dir, "order-test", "", MODULE_BUILD, TEST_SOURCES),
				"checkstyleTest",
				"compileTestJava"
		);
		orderTestAlone = build(consumer(dir, "order-test-alone", "", MODULE_BUILD, TEST_SOURCES), "checkstyleTest");

		testNone = checkBoth(consumer(dir, "test-none", "", MODULE_BUILD, TEST_SOURCES));
		final var mainOnly = consumer(dir, "test-main", "", MODULE_BUILD, TEST_SOURCES);
		build(mainOnly, "compileJava", "--no-watch-fs");
		testMain = checkBoth(mainOnly);
		testMainReport = errors(mainOnly, "test", "PreferCollectionInterfaceCheck");
		final var testClasses = consumer(dir, "test-classes", "", MODULE_BUILD, TEST_SOURCES);
		build(testClasses, "compileTestJava", "--no-watch-fs");
		testBoth = checkBoth(testClasses);
		deleteRecursively(testClasses.resolve(MAIN_CLASSES));
		testOnly = checkBoth(testClasses);

		final var customProject = consumer(
				dir,
				"custom",
				"",
				MODULE_BUILD + """

						tasks.register('checkstyleCustom', Checkstyle) {
							source 'src/main/java'
							include '**/*.java'
							classpath = files()
						}
						""",
				SOURCES
		);
		build(customProject, "checkstyleCustom", "--no-watch-fs");
		custom = build(customProject, "checkstyleCustom", "--no-watch-fs");
		build(customProject, "compileJava", "--no-watch-fs");
		customCompiled = build(customProject, "checkstyleCustom", "--no-watch-fs");
		orderCustom = build(customProject, "checkstyleCustom", "compileJava", "--no-watch-fs", "--rerun-tasks");

		final var androidProject = consumer(
				dir,
				"android",
				"",
				ANDROID_BUILD.formatted(
						TestJars.jar(dir, "bag").getPath(),
						TestJars.jar(dir, "fakelist").getPath(),
						TestJars.listing(dir, "android-java", "java/lang/Object.class", "java/util/ArrayList.class").getPath()
				) + ANDROID_JAVA_COMPILE,
				Map.of("src/main/java/demo/Holder.java", ANDROID_SOURCE)
		);
		check(androidProject);
		android = check(androidProject);
		write(androidProject, Map.of("build/intermediates/javac/debug/classes/demo/Stub.class", "not a class"));
		androidCompiled = check(androidProject);
		orderAndroid = build(androidProject, "checkstyleMain", "compileDebugJavaWithJavac", "--no-watch-fs");

		final var fix = consumer(
				dir,
				"fix",
				"",
				MODULE_BUILD,
				Map.of(
						"src/main/java/demo/Counter.java", MODULE_COUNTER,
						"src/main/java/demo/Holder.java", MODULE_HOLDER,
						"src/test/java/demo/CounterTest.java",
						"package demo;\n\nclass CounterTest {\n\tint count(Counter counter) {\n\t\treturn counter.count();\n\t}\n}\n"
				)
		);
		build(fix, "checkstyleFix", "checkstyleFixTest", "--no-watch-fs");
		fixUncompiled = build(fix, "checkstyleFix", "checkstyleFixTest", "--no-watch-fs");
		build(fix, "compileTestJava", "--no-watch-fs");
		build(fix, "checkstyleFix", "checkstyleFixTest", "--no-watch-fs");
		fixCompiled = build(fix, "checkstyleFix", "checkstyleFixTest", "--no-watch-fs");
	}

	/** Settings giving a build the local build cache {@code name}, which consumers given the same name share. */
	@CheckReturnValue
	@Nonnull
	private static String cache(@Nonnull String name) {
		return "buildCache {\n\tlocal {\n\t\tdirectory = file('" + dir.resolve(name).toString().replace('\\', '/')
				+ "')\n\t}\n}\n";
	}

	/** {@code checkstyleMain} run on {@code project} with {@code arguments}, file system watching off since the tests change files behind Gradle. */
	@CheckReturnValue
	@Nonnull
	private static BuildResult check(@Nonnull Path project, @Nonnull String... arguments) {
		final var withTask = new ArrayList<>(List.of("checkstyleMain", "--no-watch-fs"));
		withTask.addAll(List.of(arguments));
		return build(project, withTask.toArray(String[]::new));
	}

	/** {@code checkstyleMain checkstyleTest} run twice on {@code project}, the second run's result. */
	@CheckReturnValue
	@Nonnull
	private static BuildResult checkBoth(@Nonnull Path project) {
		build(project, "checkstyleMain", "checkstyleTest", "--no-watch-fs");
		return build(project, "checkstyleMain", "checkstyleTest", "--no-watch-fs");
	}

	private static void deleteRecursively(@Nonnull Path root) throws Exception {
		try (var files = Files.walk(root)) {
			for (var file : files.sorted(Comparator.reverseOrder()).toList())
				Files.delete(file);
		}
	}

	/** Whether {@code result} ran {@code first}, then {@code second}, both taking part in it. */
	@CheckReturnValue
	private static boolean ranBefore(@Nonnull BuildResult result, @Nonnull String first, @Nonnull String second) {
		final var paths = result.getTasks().stream().map(BuildTask::getPath).toList();
		final var firstIndex = paths.indexOf(first);
		return firstIndex >= 0 && firstIndex < paths.indexOf(second);
	}

	@Test
	public void testAndroidLikeRerunsWithVariantClasses() {
		assertEquals(TaskOutcome.SUCCESS, outcome(androidCompiled, CHECK_MAIN), androidCompiled.getOutput());
	}

	@Test
	public void testAndroidLikeUncompiledIsUpToDate() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(android, CHECK_MAIN), android.getOutput());
	}

	@Test
	public void testAndroidLikeVariantCompileRunsFirst() {
		assertTrue(ranBefore(orderAndroid, ":compileDebugJavaWithJavac", CHECK_MAIN), orderAndroid.getOutput());
	}

	@Test
	public void testCheckstyleMainAloneRunsNoCompile() {
		assertEquals(TaskOutcome.SUCCESS, outcome(orderMainAlone, CHECK_MAIN), orderMainAlone.getOutput());
		assertNull(outcome(orderMainAlone, COMPILE_JAVA), orderMainAlone.getOutput());
	}

	@Test
	public void testCheckstyleMainIgnoresTestClasses() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(testOnly, CHECK_MAIN), testOnly.getOutput());
	}

	@Test
	public void testCheckstyleMainRunsAfterMainCompileOnly() {
		assertTrue(ranBefore(orderMain, COMPILE_JAVA, CHECK_MAIN), orderMain.getOutput());
		assertTrue(ranBefore(orderMainTestCompile, COMPILE_JAVA, CHECK_MAIN), orderMainTestCompile.getOutput());
		assertTrue(ranBefore(orderMainTestCompile, CHECK_MAIN, COMPILE_TEST_JAVA), orderMainTestCompile.getOutput());
	}

	@Test
	public void testCheckstyleTestAloneRunsNoCompile() {
		assertEquals(TaskOutcome.SUCCESS, outcome(orderTestAlone, CHECK_TEST), orderTestAlone.getOutput());
		assertNull(outcome(orderTestAlone, COMPILE_JAVA), orderTestAlone.getOutput());
		assertNull(outcome(orderTestAlone, COMPILE_TEST_JAVA), orderTestAlone.getOutput());
	}

	@Test
	public void testCheckstyleTestRerunsWithBothClassDirs() {
		assertEquals(TaskOutcome.SUCCESS, outcome(testBoth, CHECK_TEST), testBoth.getOutput());
	}

	@Test
	public void testCheckstyleTestRerunsWithOnlyMainClasses() {
		assertEquals(TaskOutcome.SUCCESS, outcome(testMain, CHECK_TEST), testMain.getOutput());
		assertEquals(List.of("4: Use 'List' instead of 'MainBag'."), testMainReport);
		assertEquals(TaskOutcome.SUCCESS, outcome(testMain, CHECK_MAIN), testMain.getOutput());
	}

	@Test
	public void testCheckstyleTestRerunsWithOnlyTestClasses() {
		assertEquals(TaskOutcome.SUCCESS, outcome(testOnly, CHECK_TEST), testOnly.getOutput());
	}

	/** The classes another task compiled earlier in the same build are seen, so nothing is decided before the task runs. */
	@Test
	public void testCheckstyleTestRunsAfterBothCompiles() {
		assertTrue(ranBefore(orderTest, COMPILE_JAVA, CHECK_TEST), orderTest.getOutput());
		assertTrue(ranBefore(orderTest, COMPILE_TEST_JAVA, CHECK_TEST), orderTest.getOutput());
	}

	/** Classes appearing once the task's inputs are read stay unread, so the result matches its cache key. */
	@Test
	public void testClassesAppearingMidRunAreNotRead() {
		assertEquals(TaskOutcome.SUCCESS, outcome(midRun, CHECK_MAIN), midRun.getOutput());
		assertEquals(List.of(), midRunReport);
		assertEquals(TaskOutcome.FROM_CACHE, outcome(midRunCacheLoad, CHECK_MAIN), midRunCacheLoad.getOutput());
		assertEquals(List.of(), midRunCacheLoadReport);
		assertEquals(TaskOutcome.SUCCESS, outcome(midRunAfter, CHECK_MAIN), midRunAfter.getOutput());
		assertEquals(List.of(PREFER_VAR_ERROR), midRunAfterReport);
	}

	@Test
	public void testClassesCompiledEarlierInTheSameBuildSkipReuse() {
		assertEquals(TaskOutcome.SUCCESS, outcome(sameBuildCompile, CHECK_MAIN), sameBuildCompile.getOutput());
		assertEquals(List.of(PREFER_VAR_ERROR), sameBuildCompileReport);
	}

	@Test
	public void testCompiledCheckoutSkipsAnUncompiledResultInCache() {
		assertEquals(TaskOutcome.SUCCESS, outcome(cacheLoadCompiled, CHECK_MAIN), cacheLoadCompiled.getOutput());
		assertEquals(List.of(PREFER_VAR_ERROR), cacheLoadCompiledReport);
	}

	@Test
	public void testCompiledModuleIsNeverUpToDate() {
		assertEquals(TaskOutcome.SUCCESS, outcome(inPlaceCompiledAgain, CHECK_MAIN), inPlaceCompiledAgain.getOutput());
	}

	@Test
	public void testCompiledModuleKeepsTheConfigurationCache() {
		assertTrue(ccCompiledReuse.getOutput().contains("Reusing configuration cache."), ccCompiledReuse.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(ccCompiledReuse, CHECK_MAIN), ccCompiledReuse.getOutput());
	}

	@Test
	public void testCompiledModuleRerunsAfterAnUncompiledRun() {
		assertEquals(TaskOutcome.SUCCESS, outcome(inPlaceCompiled, CHECK_MAIN), inPlaceCompiled.getOutput());
		assertEquals(List.of(PREFER_VAR_ERROR), inPlaceCompiledReport);
	}

	@Test
	public void testCompiledResultIsNeverStoredInCache() {
		assertEquals(TaskOutcome.SUCCESS, outcome(cacheStoreUncompiled, CHECK_MAIN), cacheStoreUncompiled.getOutput());
		assertEquals(List.of(), cacheStoreUncompiledReport);
		assertEquals(TaskOutcome.SUCCESS, outcome(cacheStoreCompiled, CHECK_MAIN), cacheStoreCompiled.getOutput());
		assertFalse(
				cacheStoreCompiled.getOutput().contains("Stored cache entry for task '" + CHECK_MAIN + "'"),
				cacheStoreCompiled.getOutput()
		);
	}

	@Test
	public void testConfigurationCacheReuseSeesClassesCompiledSinceStore() {
		assertTrue(
				ccReuseAfterCompile.getOutput().contains("Reusing configuration cache."), ccReuseAfterCompile.getOutput()
		);
		assertEquals(TaskOutcome.SUCCESS, outcome(ccReuseAfterCompile, CHECK_MAIN), ccReuseAfterCompile.getOutput());
		assertEquals(List.of(PREFER_VAR_ERROR), ccReuseAfterCompileReport);
	}

	@Test
	public void testCustomCheckstyleTaskRerunsOnceCompiled() {
		assertEquals(TaskOutcome.SUCCESS, outcome(customCompiled, ":checkstyleCustom"), customCompiled.getOutput());
	}

	@Test
	public void testCustomCheckstyleTaskRunsAfterCompile() {
		assertTrue(ranBefore(orderCustom, COMPILE_JAVA, ":checkstyleCustom"), orderCustom.getOutput());
	}

	@Test
	public void testCustomCheckstyleTaskUncompiledIsUpToDate() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(custom, ":checkstyleCustom"), custom.getOutput());
	}

	/** A result read with classes since deleted is not replayed: whether the module holds any class is an input. */
	@Test
	public void testDeletedClassesRerunAfterACompiledRun() {
		assertEquals(TaskOutcome.SUCCESS, outcome(deleted, CHECK_MAIN), deleted.getOutput());
		assertEquals(List.of(), deletedReport);
	}

	@Test
	public void testEmptyClassesDirIsUpToDateOnRerun() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(empty, CHECK_MAIN), empty.getOutput());
	}

	@Test
	public void testEmptyClassesDirLoadsFromCache() {
		assertEquals(TaskOutcome.FROM_CACHE, outcome(emptyFromCache, CHECK_MAIN), emptyFromCache.getOutput());
		assertEquals(List.of(), emptyFromCacheReport);
	}

	/** Package directories an incremental compile left without a class in them hold no class either. */
	@Test
	public void testEmptyPackageDirsOnly() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(emptyPackages, CHECK_MAIN), emptyPackages.getOutput());
	}

	@Test
	public void testFixHintRunsEveryTime() {
		assertEquals(TaskOutcome.SUCCESS, outcome(inPlaceUncompiled, ":checkstyleFixHint"), inPlaceUncompiled.getOutput());
		assertEquals(
				TaskOutcome.SUCCESS, outcome(inPlaceCompiledAgain, ":checkstyleFixHint"), inPlaceCompiledAgain.getOutput()
		);
	}

	@Test
	public void testFixTasksRunEveryTimeCompiled() {
		assertEquals(TaskOutcome.SUCCESS, outcome(fixCompiled, ":checkstyleFix"), fixCompiled.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(fixCompiled, ":checkstyleFixTest"), fixCompiled.getOutput());
	}

	@Test
	public void testFixTasksRunEveryTimeUncompiled() {
		assertEquals(TaskOutcome.SUCCESS, outcome(fixUncompiled, ":checkstyleFix"), fixUncompiled.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(fixUncompiled, ":checkstyleFixTest"), fixUncompiled.getOutput());
	}

	@Test
	public void testNonClassFileOnlyClassesDir() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(nonClassFile, CHECK_MAIN), nonClassFile.getOutput());
	}

	@Test
	public void testStaleClassesStillSkipReuse() {
		assertEquals(TaskOutcome.SUCCESS, outcome(stale, CHECK_MAIN), stale.getOutput());
		assertEquals(List.of(), staleReport);
	}

	@Test
	public void testUncompiledCheckoutLoadsAnUncompiledResultFromCache() {
		assertEquals(TaskOutcome.FROM_CACHE, outcome(cacheLoadUncompiled, CHECK_MAIN), cacheLoadUncompiled.getOutput());
		assertEquals(List.of(), cacheLoadUncompiledReport);
	}

	@Test
	public void testUncompiledModuleIsUpToDateOnRerun() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(inPlaceUncompiled, CHECK_MAIN), inPlaceUncompiled.getOutput());
	}

	@Test
	public void testUncompiledTestSourcesAreUpToDate() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(testNone, CHECK_MAIN), testNone.getOutput());
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(testNone, CHECK_TEST), testNone.getOutput());
	}
}