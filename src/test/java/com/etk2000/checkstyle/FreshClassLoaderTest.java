package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class FreshClassLoaderTest {
	/** {@code inputs/projecttypes/nested} compiled, as a classes directory and as a jar. */
	@Nonnull
	private static Path classes, jar;
	@Nonnull
	@TempDir
	static Path dir;

	@BeforeAll
	static void compile() throws IOException {
		jar = TestJars.jar(dir, "nested").toPath();
		classes = jar.resolveSibling("nested-classes");
	}

	/** Whether {@code name} loads from {@code entry} beside {@code sourceRoots}. */
	@CheckReturnValue
	private static boolean loads(@Nonnull String name, @Nonnull Path entry, @Nonnull List<File> sourceRoots)
			throws IOException {
		try (var loader = new FreshClassLoader(
				new URL[] {entry.toUri().toURL()},
				ClassLoader.getPlatformClassLoader(),
				sourceRoots
		)) {
			loader.loadClass(name);
			return true;
		}
		catch (ClassNotFoundException e) {
			return false;
		}
	}

	/** A source root holding {@code Outer.java}, last changed {@code afterCompile} millis after its class was written. */
	@CheckReturnValue
	@Nonnull
	private static File sourceRoot(long afterCompile) throws IOException {
		final var root = Files.createTempDirectory(dir, "sources");
		final var source = Files.createDirectories(root.resolve("mod")).resolve("Outer.java");
		Files.copy(TestJars.source("nested/mod/Outer.java"), source);
		final var compiled = Files.getLastModifiedTime(classes.resolve("mod/Outer.class")).toMillis();
		Files.setLastModifiedTime(source, FileTime.fromMillis(compiled + afterCompile));
		return root.toFile();
	}

	@Test
	public void testLoadsWithoutSourceOrSourceRoots() throws IOException {
		assertTrue(loads("mod.Outer", classes, List.of()));
		assertTrue(loads("mod.Outer", classes, List.of(Files.createTempDirectory(dir, "empty").toFile())));
	}

	@CsvSource({
			"mod.Outer, false, 1, false",
			"mod.Outer$Inner, false, 1000, false",
			"mod.Outer, false, 0, true",
			"mod.Outer$Inner, false, -1000, true",
			"mod.Outer, true, 1000, true",
			"mod.Outer$Inner, true, 1000, true"
	})
	@ParameterizedTest
	public void testRefusesDirectoryClassOlderThanItsTopLevelSource(
			@Nonnull String name, boolean fromJar, long afterCompile, boolean expected
	) throws IOException {
		assertEquals(expected, loads(name, fromJar ? jar : classes, List.of(sourceRoot(afterCompile))));
	}
}