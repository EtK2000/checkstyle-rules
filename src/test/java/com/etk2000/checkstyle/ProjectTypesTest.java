package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Swaps the JVM-wide {@link ProjectTypes}, which every class calling into {@link ReflectionUtil} reads, so it runs alone. */
@Isolated
public class ProjectTypesTest {
	private static final String GUAVA_LIST = "com.google.common.collect.ImmutableList";
	/** The system property the static initializer of {@code lib.Init} sets. */
	private static final String INIT_PROPERTY = "com.etk2000.checkstyle.ProjectTypesTest.initRan";
	private static final String NONNULL = Nonnull.class.getName();

	@Nonnull
	private static File androidBoot, androidListing, libJar, otherJar, shadowJar, staleJar;
	/** The classes of {@code inputs/projecttypes/module}, a directory as a compile task writes one. */
	@Nonnull
	private static Path moduleClasses;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void buildJars() throws Exception {
		libJar = TestJars.jar(dir, "lib");
		moduleClasses = TestJars.jar(dir, "module").toPath().resolveSibling("module-classes");
		staleJar = TestJars.jar(dir, "modulestale");
		otherJar = TestJars.jar(dir, "other");
		androidBoot = TestJars.jar(dir, "android");
		androidListing = TestJars.listing(
				dir,
				"android-java",
				"java/lang/Object.class",
				"java/util/List.class",
				"java/util/AndroidOnly.class",
				"java/sql/Connection.class"
		);
		shadowJar = TestJars.jar(dir, "shadow");
	}

	/** What {@link ProjectTypes} logs while {@code body} runs, a {@code LEVEL: message} line each, kept off the console. */
	@CheckReturnValue
	@Nonnull
	private static String loggedDuring(@Nonnull Runnable body) {
		final var logger = Logger.getLogger(ProjectTypes.class.getName());
		final var formatter = new Formatter() {
			@Nonnull
			@Override
			public String format(@Nonnull LogRecord logRecord) {
				return logRecord.getLevel() + ": " + logRecord.getMessage() + "\n";
			}
		};
		final var out = new ByteArrayOutputStream();
		final var handler = new StreamHandler(out, formatter);
		final var useParentHandlers = logger.getUseParentHandlers();
		logger.addHandler(handler);
		logger.setUseParentHandlers(false);
		try {
			body.run();
		}
		finally {
			logger.setUseParentHandlers(useParentHandlers);
			logger.removeHandler(handler);
			handler.close();
		}
		return out.toString(StandardCharsets.UTF_8);
	}

	/**
	 * A {@code .remove(0)} on a chained call's {@code List}, which only reflection reads, and which
	 * the check reports from API 35.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> removeFirstSlice() throws Exception {
		return TestResources.loadCaseSlice("preferspecificapi", "chained_call_resolved_remove_first").inputLines();
	}

	/** Runs {@code body} to completion on a thread of its own, rethrowing what it threw. */
	private static void runOnOtherThread(@Nonnull Runnable body) throws Exception {
		final var thrown = new AtomicReference<Throwable>();
		final var thread = new Thread(body);
		thread.setUncaughtExceptionHandler((t, e) -> thrown.set(e));
		thread.start();
		thread.join();
		if (thrown.get() != null)
			throw new AssertionError(thrown.get());
	}

	private final Deque<ProjectTypesScope> scopes = new ArrayDeque<>();

	/** Enters the classpath on this thread, closed after the test unless the test closes it. */
	@Nonnull
	private ProjectTypesScope install(@Nonnull List<File> bootClasspath, @Nonnull List<File> projectClasspath) {
		final var scope = ProjectTypes.enter(new ProjectClasspathFile(bootClasspath, projectClasspath));
		scopes.push(scope);
		return scope;
	}

	@AfterEach
	void restorePluginLoader() {
		while (!scopes.isEmpty())
			scopes.pop().close();
	}

	@Test
	public void testAndroidBootClassesResolveAndJdkIdentityShared() throws Exception {
		install(List.of(androidBoot, androidListing), List.of(libJar));
		assertTrue(ReflectionUtil.isResolvableClass("android.view.View"));
		assertTrue(ReflectionUtil.isResolvableClass("org.json.JSONObject"));
		assertSame(String.class, Class.forName("java.lang.String", false, ProjectTypes.current().loader));
	}

	@Test
	public void testAndroidParentHidesUnlistedJdkPackages() {
		install(List.of(androidBoot, androidListing), List.of(libJar));
		assertFalse(ReflectionUtil.isResolvableClass("java.awt.Point"));
		assertFalse(ReflectionUtil.isResolvableClass("java.lang.management.ManagementFactory"));
		assertFalse(ReflectionUtil.isResolvableClass("javax.swing.JButton"));
		assertFalse(ReflectionUtil.isResolvableClass("jdk.internal.misc.Unsafe"));
	}

	@Test
	public void testAndroidParentPassesListedJavaPackages() {
		install(List.of(androidBoot, androidListing), List.of(libJar));
		assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
		assertTrue(ReflectionUtil.isResolvableClass("java.sql.Connection"));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	@Test
	public void testAndroidParentPassesPackageOnceListed() throws Exception {
		final var awtListing = TestJars.listing(dir, "android-awt", "java/lang/Object.class", "java/awt/Point.class");
		install(List.of(androidBoot, awtListing), List.of());
		assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
	}

	@Test
	public void testAnnotationClassesDifferAcrossLoaders() throws Exception {
		install(List.of(), List.of(libJar));
		final var projectNonnull = Class.forName(NONNULL, false, ProjectTypes.current().loader);
		assertNotSame(Nonnull.class, projectNonnull);
		assertEquals(NONNULL, projectNonnull.getName());
	}

	@Test
	public void testBootClasspathPrecedesProjectJars() {
		install(List.of(androidBoot, androidListing), List.of(shadowJar));
		assertTrue(ReflectionUtil.hasMethod("android.view.View", "bootOnly"));
		assertFalse(ReflectionUtil.hasMethod("android.view.View", "projectOnly"));
	}

	/** A run whose boot jar was missing leaves no answer behind for a later run once the jar is there. */
	@Test
	public void testBootJarInstalledLaterIsRead() throws Exception {
		final var later = dir.resolve("later/android.jar");
		final var boot = List.of(later.toFile(), androidListing);
		final var missing = install(boot, List.of());
		assertFalse(ReflectionUtil.isResolvableClass("android.view.View"));
		missing.close();
		Files.createDirectories(later.getParent());
		Files.copy(androidBoot.toPath(), later);
		install(boot, List.of());
		assertTrue(ReflectionUtil.isResolvableClass("android.view.View"));
	}

	/** A scope belongs to the thread that entered it, so another thread closing it would hand that thread's loader back to the wrong one. */
	@Test
	public void testCloseOnAnotherThreadThrows() {
		final var scope = install(List.of(), List.of(libJar));
		final var thrown = assertThrows(AssertionError.class, () -> runOnOtherThread(scope::close));
		assertEquals(IllegalStateException.class, thrown.getCause().getClass());
		assertSame(scope.types, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	@Test
	public void testCloseRestoresFallbackAndReleasesJars() {
		final var scope = install(List.of(), List.of(libJar));
		final var loader = (URLClassLoader) ProjectTypes.current().loader;
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		scope.close();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertNull(loader.getResource("lib/Thing.class"));
	}

	/** A second close must not release the loader again, which would close one another scope still shares. */
	@Test
	public void testCloseTwiceIsNoOp() {
		final var outer = install(List.of(), List.of(libJar));
		final var inner = install(List.of(), List.of(libJar));
		inner.close();
		inner.close();
		assertSame(outer.types, ProjectTypes.current());
		assertNotNull(((URLClassLoader) outer.types.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testDirectoryEntryResolves() {
		install(List.of(), List.of(dir.resolve("other-classes").toFile()));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Other"));
	}

	@Test
	public void testDirectoryRecompiledBetweenScopesIsReread() throws Exception {
		final var recompiled = Files.createDirectories(dir.resolve("recompiled-classes/mod"));
		final var counter = recompiled.resolve("Counter.class");
		Files.copy(moduleClasses.resolve("mod/Counter.class"), counter);
		final var classpath = List.of(recompiled.getParent().toFile());
		final var first = install(List.of(), classpath);
		assertEquals("short", ReflectionUtil.getMethodReturnTypeName("mod.Counter", "small", 0));
		first.close();
		Files.copy(
				dir.resolve("modulestale-classes/mod/Counter.class"), counter, StandardCopyOption.REPLACE_EXISTING
		);
		install(List.of(), classpath);
		assertEquals("int", ReflectionUtil.getMethodReturnTypeName("mod.Counter", "small", 0));
	}

	@Test
	public void testEarlierDirectoryWinsOverJarCopy() {
		install(List.of(), List.of(moduleClasses.toFile(), staleJar));
		assertEquals("short", ReflectionUtil.getMethodReturnTypeName("mod.Counter", "small", 0));
	}

	@Test
	public void testFallsBackToPluginLoaderWhenNothingInstalled() {
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertTrue(ReflectionUtil.isResolvableClass("com.etk2000.checkstyle.testhelpers.ClasspathForName"));
		assertTrue(ReflectionUtil.isResolvableClass(NONNULL));
		assertFalse(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	@Test
	public void testInnerCloseRestoresOuter() {
		final var outer = install(List.of(), List.of(libJar));
		install(List.of(), List.of(otherJar)).close();
		assertSame(outer.types, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertFalse(ReflectionUtil.isResolvableClass("lib.Other"));
	}

	@Test
	public void testInstalledLoaderSeesOnlyProjectJars() {
		install(List.of(), List.of(otherJar));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Other"));
		assertFalse(ReflectionUtil.isResolvableClass(NONNULL));
		assertFalse(ReflectionUtil.isResolvableClass("javax.annotation.CheckReturnValue"));
		assertFalse(ReflectionUtil.isResolvableClass("com.puppycrawl.tools.checkstyle.api.AbstractCheck"));
		assertFalse(ReflectionUtil.isResolvableClass("com.etk2000.checkstyle.testhelpers.ClasspathForName"));
		assertFalse(ReflectionUtil.isResolvableClass("org.junit.jupiter.api.Test"));
		assertFalse(ReflectionUtil.isResolvableClass("org.gradle.api.Project"));
		assertFalse(ReflectionUtil.isResolvableClass("kotlin.Unit"));
		assertFalse(ReflectionUtil.isResolvableClass(GUAVA_LIST));
	}

	@Test
	public void testJavaProjectKeepsFullPlatform() {
		install(List.of(), List.of(libJar));
		assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
		assertTrue(ReflectionUtil.isResolvableClass("java.sql.Connection"));
		assertTrue(ReflectionUtil.isResolvableClass("java.lang.management.ManagementFactory"));
	}

	@Test
	public void testJavaProjectKeepsJdkInternals() {
		install(List.of(), List.of(libJar));
		assertTrue(ReflectionUtil.isResolvableClass("jdk.internal.misc.Unsafe"));
	}

	@Test
	public void testLookupsNeverRunStaticInit() {
		install(List.of(), List.of(libJar));
		assertTrue(ReflectionUtil.hasMethod("lib.Init", "value"));
		assertEquals("int", ReflectionUtil.fieldTypeName("lib.Init", "count", "lib"));
		assertNull(System.getProperty(INIT_PROPERTY));
	}

	@Test
	public void testMissingDirectoryEntryIgnored() {
		install(List.of(), List.of(dir.resolve("absent-classes").toFile(), libJar));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	@Test
	public void testMissingEntryIgnored() {
		install(List.of(), List.of(dir.resolve("absent.jar").toFile(), libJar));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	/** The inner scope sees only its own classpath, while the outer one's loader stays open for when it closes. */
	@Test
	public void testNewKeySwapsLoaderAndClearsCache() {
		install(List.of(), List.of(libJar));
		final var first = ProjectTypes.current();
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		install(List.of(), List.of(otherJar));
		assertNotSame(first, ProjectTypes.current());
		assertFalse(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Other"));
		assertNotNull(((URLClassLoader) first.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testOneReadableBootEntryKeepsSdkFilter() {
		final var logged = loggedDuring(() ->
				install(List.of(dir.resolve("absent-boot.jar").toFile(), androidListing), List.of())
		);
		assertFalse(ReflectionUtil.isResolvableClass("java.awt.Point"));
		assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
		assertEquals("", logged);
	}

	@Test
	public void testOtherThreadsRunKeepsThisThreadsLoader() throws Exception {
		install(List.of(), List.of(libJar));
		final var mine = ProjectTypes.current();
		runOnOtherThread(() -> ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(otherJar))).close());
		assertSame(mine, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertNotNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
	}

	/** A Checker that threw before destroying its {@link ProjectClasspath} leaves its scope open inside the run's own. */
	@Test
	public void testOuterCloseReleasesSharedInnerLeftOpen() {
		final var outer = install(List.of(), List.of(libJar));
		install(List.of(), List.of(libJar));
		outer.close();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertNull(((URLClassLoader) outer.types.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testOuterCloseUnwindsInnerLeftOpen() {
		final var outer = install(List.of(), List.of(libJar));
		final var inner = install(List.of(), List.of(otherJar));
		outer.close();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertNull(((URLClassLoader) inner.types.loader).getResource("lib/Other.class"));
		assertNull(((URLClassLoader) outer.types.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testProhibitedPackageInBootJarReadsAsAbsent() {
		install(List.of(androidBoot, androidListing), List.of());
		assertFalse(ReflectionUtil.isResolvableClass("java.util.AndroidOnly"));
	}

	@Test
	public void testProjectCopyWinsOverPluginCopy() {
		assertFalse(ReflectionUtil.hasMethod(GUAVA_LIST, "projectOnly"));
		install(List.of(), List.of(libJar));
		assertTrue(ReflectionUtil.hasMethod(GUAVA_LIST, "projectOnly"));
	}

	@Test
	public void testProjectTypeAssignableToJdkInterfaces() {
		install(List.of(), List.of(libJar));
		assertEquals("List", ReflectionUtil.findCollectionInterface("lib.Thing"));
	}

	@Test
	public void testSameKeyOnTwoThreadsSharesOneLoaderUntilBothClose() throws Exception {
		final var scope = install(List.of(), List.of(libJar));
		final var mine = ProjectTypes.current();
		final var theirs = new AtomicReference<ProjectTypes>();
		runOnOtherThread(() -> {
			try (var theirScope = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(libJar)))) {
				theirs.set(ProjectTypes.current());
			}
		});
		assertSame(mine, theirs.get());
		assertNotNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
		scope.close();
		assertNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testSameKeyReusesLoaderAndCache() {
		install(List.of(), List.of(libJar));
		final var first = ProjectTypes.current();
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		final var calls = ReflectionUtil.classForNameCallCount.get();
		final var inner = install(List.of(), List.of(libJar));
		assertSame(first, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertEquals(calls, ReflectionUtil.classForNameCallCount.get());
		inner.close();
		assertSame(first, ProjectTypes.current());
		assertNotNull(((URLClassLoader) first.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testSdkFilterLeavesMinSdkGatingInPlaceAtMinSdk() throws Exception {
		install(List.of(androidBoot, androidListing), List.of());
		final var lines = removeFirstSlice();
		final var events =
				BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, String.join("\n", lines), "minSdk", "35");
		assertEquals(1, events.size());
		assertTrue(lines.get(events.getFirst().getLine() - 1).contains(".remove(0)"));
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Use '.removeFirst()' instead of '.remove(0)'.", events.getFirst().getMessage());
	}

	@Test
	public void testSdkFilterLeavesMinSdkGatingInPlaceBelowMinSdk() throws Exception {
		install(List.of(androidBoot, androidListing), List.of());
		assertEquals(
				List.of(),
				BaseCheckTest.runCheckInline(
						PreferSpecificApiCheck.class, String.join("\n", removeFirstSlice()), "minSdk", "34"
				)
		);
	}

	@Test
	public void testThreadWithoutInstallSeesPluginLoader() throws Exception {
		install(List.of(), List.of(libJar));
		final var seen = new AtomicReference<ClassLoader>();
		runOnOtherThread(() -> seen.set(ProjectTypes.current().loader));
		assertSame(ReflectionUtil.class.getClassLoader(), seen.get());
	}

	@Test
	public void testThrowingStaticInitNeverRuns() {
		install(List.of(), List.of(moduleClasses.toFile()));
		for (var lookup = 0; lookup < 2; ++lookup) {
			assertTrue(ReflectionUtil.hasMethod("mod.Throwing", "value"));
			assertEquals("int", ReflectionUtil.getMethodReturnTypeName("mod.Throwing", "value", 0));
			assertEquals("int", ReflectionUtil.fieldTypeName("mod.Throwing", "VALUE", "mod"));
		}
	}

	@Test
	public void testUnreadableBootClasspathFallsBackToPlatformAndWarnsOnce() {
		final var boot = List.of(dir.resolve("absent-android.jar").toFile());
		final var logged = loggedDuring(() -> {
			install(boot, List.of(libJar));
			assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
			assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
			scopes.pop().close();
			install(boot, List.of(otherJar));
		});
		assertEquals(
				"WARNING: No boot classpath entry of this Android project can be read, so its classes resolve against the whole JDK: " + boot + "\n",
				logged
		);
	}
}