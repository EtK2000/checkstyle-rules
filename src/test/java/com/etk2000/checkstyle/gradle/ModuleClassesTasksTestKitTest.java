package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static com.etk2000.checkstyle.gradle.ModuleClassesReuseTestKitTest.CHECK_MAIN;
import static com.etk2000.checkstyle.gradle.ModuleClassesReuseTestKitTest.MAIN_CLASSES;
import static com.etk2000.checkstyle.gradle.ModuleClassesReuseTestKitTest.SOURCES;
import static com.etk2000.checkstyle.gradle.ModuleClassesReuseTestKitTest.check;
import static com.etk2000.checkstyle.gradle.ModuleClassesReuseTestKitTest.deleteRecursively;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestJars;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.BuildTask;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The tasks beside a Java module's {@code checkstyleMain}, whose reuse {@link ModuleClassesReuseTestKitTest}
 * covers: {@code checkstyleTest}, a custom checkstyle task and an Android-like module's reuse a result
 * only while the classes they read are not compiled, the fix tasks run every time, and each checkstyle
 * task runs after the compiles whose classes it reads, without starting one.
 */
public class ModuleClassesTasksTestKitTest {
	/** A module whose test sources read a main class through a check, which reports it only once it resolves. */
	private static final Map<String, String> TEST_SOURCES = Map.of(
			"src/main/java/demo/MainBag.java", JAVA_PLUGIN_MAIN_BAG,
			"src/test/java/demo/HolderTest.java", JAVA_PLUGIN_TEST_SOURCE
	);
	private static final String CHECK_TEST = ":checkstyleTest";
	private static final String COMPILE_JAVA = ":compileJava";
	private static final String COMPILE_TEST_JAVA = ":compileTestJava";

	@Nonnull
	private static BuildResult android, androidCompiled, custom, customCompiled, fixCompiled, fixUncompiled,
			orderAndroid, orderCustom, orderMain, orderMainAlone, orderMainTestCompile, orderTest, orderTestAlone,
			testBoth, testMain, testNone, testOnly;
	@Nonnull
	private static List<String> testMainReport;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void buildConsumers() throws Exception {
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

	/** {@code checkstyleMain checkstyleTest} run twice on {@code project}, the second run's result. */
	@CheckReturnValue
	@Nonnull
	private static BuildResult checkBoth(@Nonnull Path project) {
		build(project, "checkstyleMain", "checkstyleTest", "--no-watch-fs");
		return build(project, "checkstyleMain", "checkstyleTest", "--no-watch-fs");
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
	public void testUncompiledTestSourcesAreUpToDate() {
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(testNone, CHECK_MAIN), testNone.getOutput());
		assertEquals(TaskOutcome.UP_TO_DATE, outcome(testNone, CHECK_TEST), testNone.getOutput());
	}
}