package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.TestResources.copyDirectory;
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
	private static final String COMPILED = "compiled";
	static final String MAIN_CLASSES = "build/classes/java/main";
	/**
	 * A module whose main classes, compiled earlier and held in {@code stash}, move to the classes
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
			ccReuseAfterCompile, deleted, empty, emptyFromCache, emptyPackages, inPlaceCompiled,
			inPlaceCompiledAgain, inPlaceUncompiled, midRun, midRunAfter, midRunCacheLoad, nonClassFile,
			sameBuildCompile, stale;
	@Nonnull
	private static List<String> cacheLoadCompiledReport, cacheLoadUncompiledReport, cacheStoreUncompiledReport,
			ccReuseAfterCompileReport, deletedReport, emptyFromCacheReport, inPlaceCompiledReport, midRunAfterReport,
			midRunCacheLoadReport, midRunReport, sameBuildCompileReport, staleReport;
	@Nonnull
	@TempDir
	static Path dir;

	/** Leaves {@code project} as compiled, without the nested build a compile takes. */
	private static void addClasses(@Nonnull Path project) throws Exception {
		copyDirectory(dir.resolve(COMPILED), project.resolve(MAIN_CLASSES));
	}

	@BeforeAll
	static void buildConsumers() throws Exception {
		final var inPlace = consumer(dir, "in-place", "", MODULE_BUILD, SOURCES);
		check(inPlace);
		inPlaceUncompiled = check(inPlace);
		build(inPlace, "compileJava", "--no-watch-fs");
		inPlaceCompiled = check(inPlace);
		inPlaceCompiledReport = errors(inPlace, "main", PREFER_VAR);
		inPlaceCompiledAgain = check(inPlace);
		copyDirectory(inPlace.resolve(MAIN_CLASSES), dir.resolve(COMPILED));
		deleteRecursively(inPlace.resolve("build/classes"));
		deleted = check(inPlace);
		deletedReport = errors(inPlace, "main", PREFER_VAR);

		// the compiled module runs first, on an empty cache, and the uncompiled one then stores what the rest load
		final var sharedCache = cache("shared-cache");
		final var storeCompiled = consumer(dir, "store-compiled", sharedCache, MODULE_BUILD, SOURCES);
		addClasses(storeCompiled);
		cacheStoreCompiled = check(storeCompiled, "--build-cache", "--info");
		final var storeUncompiled = consumer(dir, "store-uncompiled", sharedCache, MODULE_BUILD, SOURCES);
		cacheStoreUncompiled = check(storeUncompiled, "--build-cache");
		cacheStoreUncompiledReport = errors(storeUncompiled, "main", PREFER_VAR);
		final var loadUncompiled = consumer(dir, "load-uncompiled", sharedCache, MODULE_BUILD, SOURCES);
		cacheLoadUncompiled = check(loadUncompiled, "--build-cache");
		cacheLoadUncompiledReport = errors(loadUncompiled, "main", PREFER_VAR);
		final var loadCompiled = consumer(dir, "load-compiled", sharedCache, MODULE_BUILD, SOURCES);
		addClasses(loadCompiled);
		cacheLoadCompiled = check(loadCompiled, "--build-cache");
		cacheLoadCompiledReport = errors(loadCompiled, "main", PREFER_VAR);
		final var emptyDir = consumer(dir, "empty-dir", sharedCache, MODULE_BUILD, SOURCES);
		Files.createDirectories(emptyDir.resolve(MAIN_CLASSES));
		emptyFromCache = check(emptyDir, "--build-cache");
		emptyFromCacheReport = errors(emptyDir, "main", PREFER_VAR);
		empty = check(emptyDir);
		Files.createDirectories(emptyDir.resolve(MAIN_CLASSES + "/demo"));
		emptyPackages = check(emptyDir);
		write(emptyDir, Map.of(MAIN_CLASSES + "/META-INF/demo.kotlin_module", "x"));
		nonClassFile = check(emptyDir);

		final var staleProject = consumer(dir, "stale", "", MODULE_BUILD, SOURCES);
		addClasses(staleProject);
		final var compiled = Files.getLastModifiedTime(staleProject.resolve(MAIN_CLASSES + "/demo/Counter.class"));
		for (var source : SOURCES.keySet())
			Files.setLastModifiedTime(staleProject.resolve(source), FileTime.fromMillis(compiled.toMillis() + 10_000));
		check(staleProject, "--configuration-cache");
		stale = check(staleProject, "--configuration-cache");
		staleReport = errors(staleProject, "main", PREFER_VAR);

		final var ccStore = consumer(dir, "cc-store", "", MODULE_BUILD, SOURCES);
		check(ccStore, "--configuration-cache");
		addClasses(ccStore);
		ccReuseAfterCompile = check(ccStore, "--configuration-cache");
		ccReuseAfterCompileReport = errors(ccStore, "main", PREFER_VAR);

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
		copyDirectory(dir.resolve(COMPILED), midRunProject.resolve("stash"));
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
		assertTrue(stale.getOutput().contains("Reusing configuration cache."), stale.getOutput());
		assertEquals(TaskOutcome.SUCCESS, outcome(stale, CHECK_MAIN), stale.getOutput());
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