package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.etk2000.checkstyle.gradle.CheckstylePluginTest;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.util.Set;

import javax.annotation.Nonnull;

/** What {@link CheckstyleFixTask} hands its worker, read off the parameters it fills. */
@ResourceLock(CheckstylePluginTest.PROJECT_BUILDER)
public class CheckstyleFixTaskTest {
	@Nonnull
	@TempDir
	File projectDir;

	@Nonnull
	private Project project() {
		return ProjectBuilder.builder().withProjectDir(projectDir).build();
	}

	@Test
	public void testPopulateLeavesTheConfigDirectoryUnsetWhenTheTaskHasNone() {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertFalse(params.getConfigDirectory().isPresent());
	}

	@Test
	public void testPopulatePassesAClasspathFileInTheTasksTemporaryDir() {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertEquals(new File(task.getTemporaryDir(), "classpath.txt"), params.getClasspathFile().get().getAsFile());
	}

	@Test
	public void testPopulatePassesProjectClasspath() {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		final var androidJar = new File(projectDir, "android.jar");
		final var lib = new File(projectDir, "lib.jar");
		task.getBootClasspath().from(androidJar);
		task.getProjectClasspath().from(lib);
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertEquals(Set.of(androidJar), params.getBootClasspath().getFiles());
		assertEquals(Set.of(lib), params.getProjectClasspath().getFiles());
	}

	@Test
	public void testPopulatePassesTheConfigDirectoryTheTaskHas() {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		final var configDirectory = new File(projectDir, "config/checkstyle");
		task.getConfigDirectory().set(configDirectory);
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertEquals(configDirectory, params.getConfigDirectory().get().getAsFile());
	}

	/** A task given {@code 1.8} by hand hands the worker 8, the number Checkstyle reads. */
	@CsvSource({"1.8, 8", "17, 17", "2147483647, 2147483647"})
	@ParameterizedTest
	public void testPopulatePassesTheJavaReleaseAsANumber(@Nonnull String release, @Nonnull String expected) {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		task.getJavaRelease().set(release);
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertEquals(expected, params.getJavaRelease().get());
	}

	@Test
	public void testPopulatePassesTheMaxLineLength() {
		final var project = project();
		final var task = project.getTasks().register("fix", CheckstyleFixTask.class).get();
		task.getMaxLineLength().set("100");
		final var params = project.getObjects().newInstance(CheckstyleFixAction.Params.class);
		task.populate(params);
		assertEquals("100", params.getMaxLineLength().get());
	}
}