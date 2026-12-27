package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Installs {@link ProjectTypes}, which every class calling into {@link ReflectionUtil} reads, so it runs alone. */
@Isolated
public class ProjectClasspathTest {
	/** When {@code modulestale}'s {@code Counter} class was written: a whole second, which every file system stores exactly. */
	private static final FileTime STALE_COMPILED = FileTime.fromMillis(1_700_000_000_000L);
	private static final Path MODULE_HOLDER = TestJars.source("module/mod/InputModuleHolder.java");

	@Nonnull
	private static File androidBoot, libJar;
	/** The classes of {@code inputs/projecttypes/module}, {@code modulehomonyms} and {@code modulestale}, as compile tasks write them. */
	@Nonnull
	private static Path homonymClasses, moduleClasses, staleClasses;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void buildJars() throws Exception {
		libJar = TestJars.jar(dir, "bag");
		homonymClasses = TestJars.jar(dir, "modulehomonyms").toPath().resolveSibling("modulehomonyms-classes");
		moduleClasses = TestJars.jar(dir, "module").toPath().resolveSibling("module-classes");
		staleClasses = TestJars.jar(dir, "modulestale").toPath().resolveSibling("modulestale-classes");
		final var counter = staleClasses.resolve("mod/Counter.class");
		Files.setLastModifiedTime(counter, STALE_COMPILED);
		assertEquals(STALE_COMPILED, Files.getLastModifiedTime(counter), "the tie case needs an exact class time");
		androidBoot = TestJars.listing(dir, "android", "java/lang/Object.class", "java/util/List.class");
	}

	/**
	 * A source root holding the source of {@code modulestale}'s {@code Counter}, which says
	 * {@code short small()} where the class says {@code int small()}, last changed
	 * {@code afterCompile} millis after the class was written.
	 */
	@CheckReturnValue
	@Nonnull
	private static File counterSourceRoot(long afterCompile) throws Exception {
		return TestJars.sourceRoot(
				dir,
				"module/mod/Counter.java",
				"mod/Counter.java",
				staleClasses.resolve("mod/Counter.class"),
				afterCompile
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> describe(@Nonnull List<AuditEvent> events) {
		return events.stream().map(event ->
				event.getLine() + " " + event.getSeverityLevel() + " " + event.getMessage()
		).toList();
	}

	@CheckReturnValue
	@Nonnull
	private static List<AuditEvent> runChecker(@Nonnull String classpathFile) throws Exception {
		return runChecker(
				classpathFile,
				PreferCollectionInterfaceCheck.class,
				TestJars.source("InputProjectTypesBagHolder.java")
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<AuditEvent> runChecker(
			@Nonnull String classpathFile, @Nonnull Class<?> check, @Nonnull Path source
	) throws Exception {
		final var classpath = new DefaultConfiguration(ProjectClasspath.class.getName());
		classpath.addProperty("file", classpathFile);
		final var treeWalker = new DefaultConfiguration(TreeWalker.class.getName());
		treeWalker.addChild(new DefaultConfiguration(check.getName()));
		final var config = new DefaultConfiguration("Checker");
		config.addChild(classpath);
		config.addChild(treeWalker);

		final var events = new ArrayList<AuditEvent>();
		final var checker = new Checker();
		checker.setModuleClassLoader(Checker.class.getClassLoader());
		checker.configure(config);
		checker.addListener(new AuditListener() {
			@Override
			public void addError(@Nonnull AuditEvent event) {
				events.add(event);
			}

			@Override
			public void addException(@Nonnull AuditEvent event, @Nonnull Throwable throwable) {
				throw new AssertionError(throwable);
			}

			@Override
			public void auditFinished(@Nonnull AuditEvent event) {
			}

			@Override
			public void auditStarted(@Nonnull AuditEvent event) {
			}

			@Override
			public void fileFinished(@Nonnull AuditEvent event) {
			}

			@Override
			public void fileStarted(@Nonnull AuditEvent event) {
			}
		});
		try {
			checker.process(List.of(source.toFile()));
		}
		finally {
			checker.destroy();
		}
		return events;
	}

	@CheckReturnValue
	@Nonnull
	private static String write(@Nonnull ProjectClasspathFile classpath) throws Exception {
		return Files.writeString(Files.createTempFile(dir, "classpath", ".txt"), classpath.format()).toString();
	}

	/** The modules this test began, destroyed after it unless the test destroys them. */
	private final Deque<ProjectClasspath> modules = new ArrayDeque<>();

	/** What this test entered itself, around the modules it begins. */
	@Nullable
	private ProjectTypesScope outer;

	@Nonnull
	private ProjectClasspath begin(@Nonnull String file) {
		final var module = new ProjectClasspath();
		module.setFile(file);
		module.beginProcessing(StandardCharsets.UTF_8.name());
		modules.push(module);
		return module;
	}

	@AfterEach
	void restorePluginLoader() {
		while (!modules.isEmpty())
			modules.pop().destroy();
		if (outer != null)
			outer.close();
	}

	/** Checker.process skips destroy when a file throws, then begins the same module again for the next file. */
	@Test
	public void testBeginAgainClosesTheStaleScope() throws Exception {
		outer = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(libJar)));
		final var module = begin(write(new ProjectClasspathFile(List.of(androidBoot), List.of())));
		module.beginProcessing(StandardCharsets.UTF_8.name());
		module.destroy();
		assertSame(outer.types, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
	}

	@Test
	public void testBlankPropertyKeepsFallback() {
		final var module = begin("");
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		module.destroy();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
	}

	@Test
	public void testBootLineSelectsAndroidParent() throws Exception {
		begin(write(new ProjectClasspathFile(List.of(androidBoot), List.of(libJar))));
		assertTrue(ReflectionUtil.isResolvableClass("java.util.List"));
		assertFalse(ReflectionUtil.isResolvableClass("java.awt.Point"));
	}

	/** A source last changed in the instant its class was written may have changed after, so the class reads as missing. */
	@Test
	public void testCheckerIgnoresOwnClassAsOldAsItsSource() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(), List.of(staleClasses.toFile()), List.of(), List.of(), List.of(counterSourceRoot(0))
		);
		assertEquals(List.of(), describe(runChecker(write(classpath), PreferVarCheck.class, MODULE_HOLDER)));
	}

	/**
	 * A module class compiled before its source last changed ({@code -x compileJava}, or a fix task,
	 * which never compiles) reads as missing, so the calls on it prove nothing and stay silent.
	 */
	@Test
	public void testCheckerIgnoresOwnClassOlderThanItsSource() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(), List.of(staleClasses.toFile()), List.of(), List.of(), List.of(counterSourceRoot(10_000L))
		);
		assertEquals(List.of(), describe(runChecker(write(classpath), PreferVarCheck.class, MODULE_HOLDER)));
	}

	@Test
	public void testCheckerReadsOwnClassJustNewerThanItsSource() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(), List.of(staleClasses.toFile()), List.of(), List.of(), List.of(counterSourceRoot(-1L))
		);
		assertEquals(
				List.of(
						"5 error Local variable must use 'var' instead of an explicit type.",
						"6 error Local variable must use 'var' instead of an explicit type."
				),
				describe(runChecker(write(classpath), PreferVarCheck.class, MODULE_HOLDER))
		);
	}

	@Test
	public void testCheckerReadsOwnClassNewerThanItsSource() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(), List.of(staleClasses.toFile()), List.of(), List.of(), List.of(counterSourceRoot(-10_000L))
		);
		assertEquals(
				List.of(
						"5 error Local variable must use 'var' instead of an explicit type.",
						"6 error Local variable must use 'var' instead of an explicit type."
				),
				describe(runChecker(write(classpath), PreferVarCheck.class, MODULE_HOLDER))
		);
	}

	/**
	 * A class a sibling source file declares, which takes its simple name from the JDK class of that
	 * name (JLS 6.4.1), is read from the module's classes once they hold it ({@code withClasses}),
	 * and leaves the call unproven, so never fixed, while they do not ({@code withoutClasses}, empty
	 * for no report).
	 */
	@CsvSource(delimiter = '|', value = {
			"PreferBulkOperationCheck | bulk/InputBulkHolder.java | 7 warning Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first. | ''",
			"PreferLiteralSuffixCheck | literal/InputLiteralHolder.java | 5 error Use 'L' suffix on '100' instead of a cast. | ''",
			"PreferStandardCharsetsCheck | charsets/InputCharsetsHolder.java | 5 error Use 'StandardCharsets.UTF_8' instead of \"UTF-8\". | 5 warning Consider 'StandardCharsets.UTF_8' instead of the charset name \"UTF-8\" where a 'Charset' overload accepts it.",
			"RedundantArrayCreationCheck | array/InputArrayHolder.java | 5 error Remove the redundant array creation for the varargs parameter of 'get'. | ''",
			"RedundantNumericSuffixCheck | numeric/InputNumericHolder.java | 5 error Remove the redundant 'L' suffix. | ''"
	})
	@ParameterizedTest
	public void testCheckerReadsSiblingHomonymFromModuleClasses(
			@Nonnull String check, @Nonnull String holder, @Nonnull String withClasses, @Nonnull String withoutClasses
	) throws Exception {
		final var checkClass = Class.forName(ProjectClasspathTest.class.getPackageName() + '.' + check);
		final var source = TestJars.source("modulehomonyms/" + holder);
		assertEquals(
				List.of(withClasses),
				describe(runChecker(
						write(new ProjectClasspathFile(List.of(), List.of(homonymClasses.toFile()))), checkClass, source
				))
		);
		assertEquals(
				withoutClasses.isEmpty() ? List.of() : List.of(withoutClasses),
				describe(runChecker(write(new ProjectClasspathFile(List.of(), List.of())), checkClass, source))
		);
	}

	/**
	 * Types declared in other files of the module, the holder's own package included, resolve from
	 * its classes directory; a class whose static initializer throws among them, which the lookups
	 * never run.
	 */
	@Test
	public void testCheckerResolvesModuleClassFromOutputDir() throws Exception {
		final var events = runChecker(
				write(new ProjectClasspathFile(List.of(), List.of(moduleClasses.toFile()))),
				PreferVarCheck.class,
				MODULE_HOLDER
		);
		assertEquals(
				List.of(
						"5 error Local variable must use 'var' instead of an explicit type.",
						"6 warning Local variable should use 'var' instead of an explicit type.",
						"7 error Local variable must use 'var' instead of an explicit type.",
						"8 warning Local variable should use 'var' instead of an explicit type.",
						"9 error Local variable must use 'var' instead of an explicit type."
				),
				describe(events)
		);
		assertEquals(
				List.of(),
				runChecker(write(new ProjectClasspathFile(List.of(), List.of())), PreferVarCheck.class, MODULE_HOLDER)
		);
	}

	@Test
	public void testCheckerRunResolvesThroughInstalledClasspath() throws Exception {
		final var events = runChecker(write(new ProjectClasspathFile(List.of(), List.of(libJar))));
		assertEquals(1, events.size());
		assertEquals(6, events.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Use 'List' instead of 'Bag'.", events.getFirst().getMessage());
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
	}

	@Test
	public void testCheckerRunWithoutClasspath() throws Exception {
		assertEquals(List.of(), runChecker(""));
	}

	@Test
	public void testDestroyClosesLoader() throws Exception {
		final var module = begin(write(new ProjectClasspathFile(List.of(), List.of(libJar))));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Bag"));
		module.destroy();
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
		assertFalse(ReflectionUtil.isResolvableClass("lib.Bag"));
	}

	@Test
	public void testDestroyLeavesAnotherInstallAlone() throws Exception {
		outer = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(libJar)));
		begin("").destroy();
		assertTrue(ReflectionUtil.isResolvableClass("lib.Bag"));
	}

	@Test
	public void testDestroyRestoresTheOuterInstall() throws Exception {
		outer = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(libJar)));
		begin(write(new ProjectClasspathFile(List.of(androidBoot), List.of()))).destroy();
		assertSame(outer.types, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Bag"));
		assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
	}

	/** The fix run's case: its Checker's module enters the very classpath the run entered around it. */
	@Test
	public void testDestroyRestoresTheOuterInstallOfTheSameClasspath() throws Exception {
		final var classpath = new ProjectClasspathFile(List.of(), List.of(libJar));
		outer = ProjectTypes.enter(classpath);
		begin(write(classpath)).destroy();
		assertSame(outer.types, ProjectTypes.current());
		assertTrue(ReflectionUtil.isResolvableClass("lib.Bag"));
	}

	@Test
	public void testEmptyFileInstallsEmptyClasspath() throws Exception {
		begin(write(new ProjectClasspathFile(List.of(), List.of())));
		assertFalse(ReflectionUtil.isResolvableClass("lib.Bag"));
		assertFalse(ReflectionUtil.isResolvableClass("javax.annotation.Nonnull"));
		assertTrue(ReflectionUtil.isResolvableClass("java.awt.Point"));
	}

	@Test
	public void testFileInstallsProjectJars() throws Exception {
		begin(write(new ProjectClasspathFile(List.of(), List.of(libJar))));
		assertTrue(ReflectionUtil.isResolvableClass("lib.Bag"));
	}

	@Test
	public void testMissingFileKeepsFallback() {
		begin(dir.resolve("absent.txt").toString());
		assertSame(ReflectionUtil.class.getClassLoader(), ProjectTypes.current().loader);
	}
}