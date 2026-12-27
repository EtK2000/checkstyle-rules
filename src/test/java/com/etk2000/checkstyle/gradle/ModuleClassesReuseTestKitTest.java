package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static com.etk2000.checkstyle.gradle.PluginClassLoadersTestKitTest.outcome;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_BUILD;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_COUNTER;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.MODULE_HOLDER;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.consumer;
import static com.etk2000.checkstyle.gradle.ProjectClasspathTestKitTest.errors;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gradle.testkit.runner.BuildResult;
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
	static final Map<String, String> SOURCES = Map.of(
			"src/main/java/demo/Counter.java", MODULE_COUNTER,
			"src/main/java/demo/Holder.java", MODULE_HOLDER
	);
	static final String CHECK_MAIN = ":checkstyleMain";
	static final String MAIN_CLASSES = "build/classes/java/main";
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
	private static BuildResult cacheLoadCompiled, cacheLoadUncompiled, cacheStoreCompiled, cacheStoreUncompiled,
			ccCompiledReuse, ccReuseAfterCompile, deleted, empty, emptyFromCache, emptyPackages, inPlaceCompiled,
			inPlaceCompiledAgain, inPlaceUncompiled, midRun, midRunAfter, midRunCacheLoad, nonClassFile,
			sameBuildCompile, stale;
	@Nonnull
	private static List<String> cacheLoadCompiledReport, cacheLoadUncompiledReport, cacheStoreUncompiledReport,
			ccReuseAfterCompileReport, deletedReport, emptyFromCacheReport, inPlaceCompiledReport, midRunAfterReport,
			midRunCacheLoadReport, midRunReport, sameBuildCompileReport, staleReport;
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
	static BuildResult check(@Nonnull Path project, @Nonnull String... arguments) {
		final var withTask = new ArrayList<>(List.of("checkstyleMain", "--no-watch-fs"));
		withTask.addAll(List.of(arguments));
		return build(project, withTask.toArray(String[]::new));
	}

	static void deleteRecursively(@Nonnull Path root) throws Exception {
		try (var files = Files.walk(root)) {
			for (var file : files.sorted(Comparator.reverseOrder()).toList())
				Files.delete(file);
		}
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
}