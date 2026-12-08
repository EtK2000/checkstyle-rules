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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Installs {@link ProjectTypes}, which every class calling into {@link ReflectionUtil} reads, so it runs alone. */
@Isolated
public class ProjectClasspathTest {
	@Nonnull
	private static File androidBoot, libJar;
	@Nonnull
	@TempDir
	static Path dir;

	@CheckReturnValue
	@Nonnull
	private static ProjectClasspath begin(@Nonnull String file) {
		final var module = new ProjectClasspath();
		module.setFile(file);
		module.beginProcessing(StandardCharsets.UTF_8.name());
		return module;
	}

	@BeforeAll
	static void buildJars() throws Exception {
		libJar = TestJars.jar(dir, "bag");
		androidBoot = TestJars.listing(dir, "android", "java/lang/Object.class", "java/util/List.class");
	}

	@CheckReturnValue
	@Nonnull
	private static List<AuditEvent> runChecker(@Nonnull String classpathFile) throws Exception {
		final var classpath = new DefaultConfiguration(ProjectClasspath.class.getName());
		classpath.addProperty("file", classpathFile);
		final var treeWalker = new DefaultConfiguration(TreeWalker.class.getName());
		treeWalker.addChild(new DefaultConfiguration(PreferCollectionInterfaceCheck.class.getName()));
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
			checker.process(List.of(TestJars.source("InputProjectTypesBagHolder.java").toFile()));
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

	@AfterEach
	void restorePluginLoader() {
		ProjectTypes.uninstall();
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
		ProjectTypes.install(new ProjectClasspathFile(List.of(), List.of(libJar)));
		begin("").destroy();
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