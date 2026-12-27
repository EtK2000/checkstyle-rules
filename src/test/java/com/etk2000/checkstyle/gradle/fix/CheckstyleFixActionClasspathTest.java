package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineFixed;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ReflectionUtil;
import com.etk2000.checkstyle.TestJars;
import com.etk2000.checkstyle.gradle.CheckstylePlugin;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.Params;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The fix run's own {@link com.etk2000.checkstyle.ProjectTypes}: installed for the run, gone after it
 * however it ends. It swaps what every class calling into {@link ReflectionUtil} reads, so it runs
 * alone, which also covers the {@link ProjectBuilder} it builds.
 */
@Isolated
public class CheckstyleFixActionClasspathTest {
	private static final Path HOLDER = TestJars.source("InputProjectTypesBagHolder.java");
	/** A field line exactly at the default limit once its suffix is fixed, so only a lower one wraps it. */
	private static final String AT_BUDGET = "rewrap_assign_field_at_budget";

	@Nonnull
	private static File libJar, moduleClasses, staleClasses;
	@Nonnull
	@TempDir
	static Path dir;

	@CheckReturnValue
	@Nonnull
	private static CheckstyleFixAction action(@Nonnull Project project, @Nonnull File source) {
		return action(project, source, libJar);
	}

	@CheckReturnValue
	@Nonnull
	private static CheckstyleFixAction action(@Nonnull Project project, @Nonnull File source, @Nonnull File classpath) {
		final var params = project.getObjects().newInstance(Params.class);
		params.getClasspathFile().set(new File(source.getParentFile(), "classpath.txt"));
		params.getJavaRelease().set(String.valueOf(Integer.MAX_VALUE));
		params.getMaxLineLength().set(String.valueOf(LineLength.DEFAULT_MAX_LINE_LENGTH));
		params.getMinSdk().set(String.valueOf(Integer.MAX_VALUE));
		params.getProjectClasspath().from(classpath);
		params.getSource().set(source);
		return new CheckstyleFixAction() {
			@Nonnull
			@Override
			public Params getParameters() {
				return params;
			}
		};
	}

	/** Lookups see this test's classpath again, and no longer the jar the run installed. */
	private static void assertPluginLoaderRestored() {
		assertTrue(ReflectionUtil.isResolvableClass(Test.class.getName()));
		assertFalse(ReflectionUtil.isResolvableClass("lib.Bag"));
	}

	@BeforeAll
	static void buildClasspaths() throws Exception {
		libJar = TestJars.jar(dir, "bag");
		moduleClasses = TestJars.jar(dir, "module").toPath().resolveSibling("module-classes").toFile();
		staleClasses = TestJars.jar(dir, "modulestale").toPath().resolveSibling("modulestale-classes").toFile();
	}

	@Test
	public void testActionClosesClasspathOnFailure() throws Exception {
		final var configDirectory = Files.createDirectories(dir.resolve("failing/config"));
		Files.writeString(configDirectory.resolve("suppressions.xml"), "<not xml");
		final var source = Files.createDirectories(dir.resolve("failing/src"));
		Files.copy(HOLDER, source.resolve(HOLDER.getFileName()));
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("failing").toFile()).build();
		final var action = action(project, source.toFile());
		action.getParameters().getConfigDirectory().set(configDirectory.toFile());
		assertThrows(RuntimeException.class, action::execute);
		assertPluginLoaderRestored();
	}

	/**
	 * The module's own classes type the locals through a receiver another of its files declares and
	 * through {@code mod.Math}, which a sibling file takes from {@code java.lang.Math}.
	 */
	@Test
	public void testActionFixesPrimitiveLocalsFromModuleClasses() throws Exception {
		final var module = TestJars.source("module/mod");
		final var source = Files.createDirectories(dir.resolve("module/src/mod"));
		try (var files = Files.list(module)) {
			for (var file : files.toList())
				Files.copy(file, source.resolve(file.getFileName()));
		}
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("module").toFile()).build();
		action(project, source.getParent().toFile(), moduleClasses).execute();
		assertEquals(
				Files.readString(module.resolve("InputModuleHolder.java"))
						.replace("final int damage", "final var damage")
						.replace("final int absolute", "final var absolute")
						.replace("final int thrown", "final var thrown"),
				Files.readString(source.resolve("InputModuleHolder.java"))
		);
		assertPluginLoaderRestored();
	}

	@Test
	public void testActionInstallsAndClosesClasspath() throws Exception {
		final var source = Files.createDirectories(dir.resolve("fixing/src"));
		final var file = Files.copy(HOLDER, source.resolve(HOLDER.getFileName()));
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("fixing").toFile()).build();
		action(project, source.toFile()).execute();
		assertEquals(
				Files.readString(HOLDER).replace("lib.Bag", "java.util.List").replace("(Bag items)", "(List items)"),
				Files.readString(file)
		);
		assertPluginLoaderRestored();
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "abc"})
	public void testActionRejectsAnInvalidMaxLineLength(@Nonnull String maxLineLength) throws Exception {
		final var source = Files.createDirectories(dir.resolve("invalid-" + maxLineLength + "/src"));
		final var file = Files.writeString(source.resolve("T.java"), pipelineSource(AT_BUDGET));
		final var project =
				ProjectBuilder.builder().withProjectDir(dir.resolve("invalid-" + maxLineLength).toFile()).build();
		final var action = action(project, source.toFile());
		action.getParameters().getMaxLineLength().set(maxLineLength);
		final var thrown = assertThrows(IllegalArgumentException.class, action::execute);
		assertEquals("maxLineLength must be a positive integer, got " + maxLineLength, thrown.getMessage());
		assertEquals(pipelineSource(AT_BUDGET), Files.readString(file));
		assertPluginLoaderRestored();
	}

	/**
	 * The test sources resolve against the test classes, here a {@code Counter} whose {@code small()}
	 * returns {@code int}, ahead of the main ones, whose {@code small()} returns {@code short}, and
	 * never against the main sources' classpath, which lacks them. Both sets of classes were compiled
	 * after the sources the module source roots hold, so they are read.
	 */
	@Test
	public void testActionResolvesTestSourcesAgainstTheTestClasses() throws Exception {
		final var main = Files.createDirectories(dir.resolve("split/src/main/java"));
		final var test = Files.createDirectories(dir.resolve("split/src/test/java/mod"));
		final var holder = TestJars.source("module/mod/InputModuleHolder.java");
		final var file = Files.copy(holder, test.resolve(holder.getFileName()));
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("split").toFile()).build();
		final var action = action(project, main.toFile(), moduleClasses);
		action.getParameters().getModuleSourceRoots().from(
				TestJars.source("modulestale").toAbsolutePath(), TestJars.source("module").toAbsolutePath()
		);
		action.getParameters().getTestModuleClasses().from(staleClasses, moduleClasses);
		action.getParameters().getTestSource().set(test.getParent().toFile());
		action.execute();
		assertEquals(
				Files.readString(holder)
						.replace("final int damage", "final var damage")
						.replace("final int narrow", "final var narrow")
						.replace("final int absolute", "final var absolute")
						.replace("final int thrown", "final var thrown"),
				Files.readString(file)
		);
		assertPluginLoaderRestored();
	}

	/** The Checker throws on the file that does not parse, before destroying the module whose scope it entered. */
	@Test
	public void testActionRestoresLoaderAfterAnUnparseableFile() throws Exception {
		final var source = Files.createDirectories(dir.resolve("unparseable/src"));
		final var file = Files.copy(HOLDER, source.resolve(HOLDER.getFileName()));
		Files.writeString(source.resolve("ZBroken.java"), "}");
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("unparseable").toFile()).build();
		assertThrows(RuntimeException.class, action(project, source.toFile())::execute);
		assertEquals(
				Files.readString(HOLDER).replace("lib.Bag", "java.util.List").replace("(Bag items)", "(List items)"),
				Files.readString(file)
		);
		assertPluginLoaderRestored();
	}

	@Test
	public void testActionWrapsAtTheConfiguredMaxLineLength() throws Exception {
		final var reference = Files.writeString(
				Files.createDirectories(dir.resolve("reference")).resolve("T.java"), pipelineSource(AT_BUDGET)
		).toFile();
		CheckstyleFixAction.fixUntilSettled(
				CheckstyleFixAction.createCheckerConfig(CheckstylePlugin.UNLIMITED, CheckstylePlugin.UNLIMITED, 100, null),
				List.of(reference),
				CheckstyleFixAction.MAX_FIX_PASSES,
				CheckstyleFixAction.FIXERS,
				CheckstyleFixAction.MODULE_ID_FIXERS
		);
		final var source = Files.createDirectories(dir.resolve("limited/src"));
		final var file = Files.writeString(source.resolve("T.java"), pipelineSource(AT_BUDGET));
		final var project = ProjectBuilder.builder().withProjectDir(dir.resolve("limited").toFile()).build();
		final var action = action(project, source.toFile());
		action.getParameters().getMaxLineLength().set("100");
		action.execute();
		final var fixed = Files.readString(file);
		assertEquals(Files.readString(reference.toPath()), fixed);
		assertNotEquals(pipelineFixed(AT_BUDGET), fixed);
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, LineLength.max());
	}
}