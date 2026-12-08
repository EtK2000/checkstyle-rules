package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ReflectionUtil;
import com.etk2000.checkstyle.TestJars;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.Params;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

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

	@Nonnull
	private static File libJar;
	@Nonnull
	@TempDir
	static Path dir;

	@CheckReturnValue
	@Nonnull
	private static CheckstyleFixAction action(@Nonnull Project project, @Nonnull File source) {
		final var params = project.getObjects().newInstance(Params.class);
		params.getClasspathFile().set(new File(source.getParentFile(), "classpath.txt"));
		params.getMinSdk().set(String.valueOf(Integer.MAX_VALUE));
		params.getProjectClasspath().from(libJar);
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
	static void buildJar() throws Exception {
		libJar = TestJars.jar(dir, "bag");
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
}