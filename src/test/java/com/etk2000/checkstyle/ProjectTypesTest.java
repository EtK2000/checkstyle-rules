package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
	private static File androidBoot, androidListing, libJar, otherJar, shadowJar;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void buildJars() throws Exception {
		libJar = TestJars.jar(dir, "lib");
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

	private static void install(@Nonnull List<File> bootClasspath, @Nonnull List<File> projectClasspath) {
		ProjectTypes.install(new ProjectClasspathFile(bootClasspath, projectClasspath));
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

	@AfterEach
	void restorePluginLoader() {
		ProjectTypes.uninstall();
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
		install(boot, List.of());
		assertFalse(ReflectionUtil.isResolvableClass("android.view.View"));
		ProjectTypes.uninstall();
		Files.createDirectories(later.getParent());
		Files.copy(androidBoot.toPath(), later);
		install(boot, List.of());
		assertTrue(ReflectionUtil.isResolvableClass("android.view.View"));
	}

	@Test
	public void testCloseRestoresFallbackAndReleasesJars() {
		install(List.of(), List.of(libJar));
		final var loader = (URLClassLoader) ProjectTypes.current().loader;
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		ProjectTypes.uninstall();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertNull(loader.getResource("lib/Thing.class"));
	}

	@Test
	public void testCloseWithoutInstallIsNoOp() {
		ProjectTypes.uninstall();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
	}

	@Test
	public void testDirectoryEntryResolves() {
		install(List.of(), List.of(dir.resolve("other-classes").toFile()));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Other"));
	}

	@Test
	public void testFallsBackToPluginLoaderWhenNothingInstalled() {
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertTrue(ReflectionUtil.isResolvableClass("com.etk2000.checkstyle.testhelpers.ClasspathForName"));
		assertTrue(ReflectionUtil.isResolvableClass(NONNULL));
		assertFalse(ReflectionUtil.isResolvableClass("lib.Thing"));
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
	public void testMissingEntryIgnored() {
		install(List.of(), List.of(dir.resolve("absent.jar").toFile(), libJar));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
	}

	@Test
	public void testNewKeySwapsLoaderAndClearsCache() {
		install(List.of(), List.of(libJar));
		final var first = ProjectTypes.current();
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		install(List.of(), List.of(otherJar));
		assertNotSame(first, ProjectTypes.current());
		assertFalse(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Other"));
		assertNull(((URLClassLoader) first.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testOneReadableBootEntryKeepsSdkFilter() {
		final var logged = loggedDuring(() -> install(List.of(dir.resolve("absent-boot.jar").toFile(), androidListing), List.of()));
		assertFalse(ReflectionUtil.isResolvableClass("java.awt.Point"));
		assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
		assertEquals("", logged);
	}

	@Test
	public void testOtherThreadsRunKeepsThisThreadsLoader() throws Exception {
		install(List.of(), List.of(libJar));
		final var mine = ProjectTypes.current();
		runOnOtherThread(() -> {
			install(List.of(), List.of(otherJar));
			ProjectTypes.uninstall();
		});
		assertSame(mine, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertNotNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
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
	public void testSameKeyOnTwoThreadsSharesOneLoaderUntilBothUninstall() throws Exception {
		install(List.of(), List.of(libJar));
		final var mine = ProjectTypes.current();
		final var theirs = new AtomicReference<ProjectTypes>();
		runOnOtherThread(() -> {
			install(List.of(), List.of(libJar));
			theirs.set(ProjectTypes.current());
			ProjectTypes.uninstall();
		});
		assertSame(mine, theirs.get());
		assertNotNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
		ProjectTypes.uninstall();
		assertNull(((URLClassLoader) mine.loader).getResource("lib/Thing.class"));
	}

	@Test
	public void testSameKeyReusesLoaderAndCache() {
		install(List.of(), List.of(libJar));
		final var first = ProjectTypes.current();
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		final var calls = ReflectionUtil.classForNameCallCount.get();
		install(List.of(), List.of(libJar));
		assertSame(first, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Thing"));
		assertEquals(calls, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testSdkFilterLeavesMinSdkGatingInPlaceAtMinSdk() throws Exception {
		install(List.of(androidBoot, androidListing), List.of());
		final var lines = removeFirstSlice();
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, String.join("\n", lines), "minSdk", "35");
		assertEquals(1, events.size());
		assertTrue(lines.get(events.getFirst().getLine() - 1).contains(".remove(0)"));
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Use '.removeFirst()' instead of '.remove(0)'.", events.getFirst().getMessage());
	}

	@Test
	public void testSdkFilterLeavesMinSdkGatingInPlaceBelowMinSdk() throws Exception {
		install(List.of(androidBoot, androidListing), List.of());
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, String.join("\n", removeFirstSlice()), "minSdk", "34"));
	}

	@Test
	public void testThreadWithoutInstallSeesPluginLoader() throws Exception {
		install(List.of(), List.of(libJar));
		final var seen = new AtomicReference<ClassLoader>();
		runOnOtherThread(() -> seen.set(ProjectTypes.current().loader));
		assertSame(ReflectionUtil.class.getClassLoader(), seen.get());
	}

	@Test
	public void testUnreadableBootClasspathFallsBackToPlatformAndWarnsOnce() {
		final var boot = List.of(dir.resolve("absent-android.jar").toFile());
		final var logged = loggedDuring(() -> {
			install(boot, List.of(libJar));
			assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
			assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
			ProjectTypes.uninstall();
			install(boot, List.of(otherJar));
		});
		assertEquals(
				"WARNING: No boot classpath entry of this Android project can be read, so its classes resolve against the whole JDK: " + boot + "\n",
				logged
		);
	}
}