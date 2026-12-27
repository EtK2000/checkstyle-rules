package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.Nonnull;

public class ProjectClasspathFileTest {
	@Nonnull
	@TempDir
	Path dir;

	@Test
	public void testEmptyFileReadsAsEmptyClasspath() throws Exception {
		final var file = Files.writeString(dir.resolve("classpath.txt"), "");
		assertEquals(new ProjectClasspathFile(List.of(), List.of()), ProjectClasspathFile.read(file));
	}

	@Test
	public void testFormatListsBootBeforeProject() {
		final var classpath = new ProjectClasspathFile(
				List.of(new File("/sdk/android.jar")), List.of(new File("/a.jar"), new File("/b dir"))
		);
		assertEquals("boot\t/sdk/android.jar\nproject\t/a.jar\nproject\t/b dir\n", classpath.format());
	}

	@Test
	public void testMalformedLineIgnored() throws Exception {
		final var file = Files.writeString(
				dir.resolve("classpath.txt"), "junk\nproject\t/a.jar\nlibrary\t/b.jar\n\nboot\t/sdk/android.jar"
		);
		assertEquals(
				new ProjectClasspathFile(List.of(new File("/sdk/android.jar")), List.of(new File("/a.jar"))),
				ProjectClasspathFile.read(file)
		);
	}

	@Test
	public void testModuleClassesFollowTheBootClasspath() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(new File("/sdk/android.jar")),
				List.of(new File("/p/build/classes/java/test"), new File("/p/build/classes/java/main")),
				List.of(new File("/a.jar")),
				List.of(new File("/p/src/test/java")),
				List.of(new File("/p/src/test/java"), new File("/p/src/main/java"))
		);
		final var file = dir.resolve("out/classpath.txt");
		classpath.write(file);
		assertEquals(
				"boot\t/sdk/android.jar\nclasses\t/p/build/classes/java/test\nclasses\t/p/build/classes/java/main\n"
						+ "project\t/a.jar\nsource\t/p/src/test/java\nmodule\t/p/src/test/java\nmodule\t/p/src/main/java\n",
				Files.readString(file)
		);
		assertEquals(classpath, ProjectClasspathFile.read(file));
	}

	@Test
	public void testModuleSourceRootsFollowTheSourceRoots() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(),
				List.of(),
				List.of(new File("/p/classes")),
				List.of(new File("/p/src/test/java")),
				List.of(new File("/p/src/test/java"), new File("/p/src/main/java"))
		);
		final var file = dir.resolve("out/classpath.txt");
		classpath.write(file);
		assertEquals(
				"project\t/p/classes\nsource\t/p/src/test/java\nmodule\t/p/src/test/java\nmodule\t/p/src/main/java\n",
				Files.readString(file)
		);
		assertEquals(classpath, ProjectClasspathFile.read(file));
	}

	@Test
	public void testPathKeepsTabsAfterTheFirst() throws Exception {
		final var file = Files.writeString(dir.resolve("classpath.txt"), "project\t/odd\tname.jar\n");
		assertEquals(
				new ProjectClasspathFile(List.of(), List.of(new File("/odd\tname.jar"))),
				ProjectClasspathFile.read(file)
		);
	}

	@Test
	public void testReadsWhatFormatWrites() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(new File("/sdk/android.jar")), List.of(new File("/a.jar"), new File("/b dir"))
		);
		final var file = Files.writeString(dir.resolve("classpath.txt"), classpath.format());
		assertEquals(classpath, ProjectClasspathFile.read(file));
	}

	@Test
	public void testSourceRootsFollowTheClasspath() throws Exception {
		final var classpath = new ProjectClasspathFile(
				List.of(), List.of(new File("/a.jar")), List.of(new File("/p/custom"), new File("/p/src/test/java"))
		);
		final var file = dir.resolve("out/classpath.txt");
		classpath.write(file);
		assertEquals("project\t/a.jar\nsource\t/p/custom\nsource\t/p/src/test/java\n", Files.readString(file));
		assertEquals(classpath, ProjectClasspathFile.read(file));
	}
}