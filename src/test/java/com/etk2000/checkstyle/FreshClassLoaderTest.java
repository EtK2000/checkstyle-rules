package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class FreshClassLoaderTest {
	/** When every class file of {@link #classes} was written: a whole second, which every file system stores exactly. */
	private static final FileTime COMPILED = FileTime.fromMillis(1_700_000_000_000L);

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
		try (var files = Files.walk(classes)) {
			for (var classFile : files.filter(Files::isRegularFile).toList()) {
				Files.setLastModifiedTime(classFile, COMPILED);
				assertEquals(COMPILED, Files.getLastModifiedTime(classFile), "the tie rows need an exact class time");
			}
		}
	}

	/** A copy of {@link #classes} in a new directory. */
	@CheckReturnValue
	@Nonnull
	private static Path copyOfClasses() throws IOException {
		final var copy = Files.createTempDirectory(dir, "classes");
		try (var files = Files.walk(classes)) {
			for (var file : files.toList())
				Files.copy(file, copy.resolve(classes.relativize(file).toString()), StandardCopyOption.REPLACE_EXISTING);
		}
		return copy;
	}

	/** Whether {@code name} loads from {@code entry} beside {@code sourceRoots}, with {@code entry} the module's own classes. */
	@CheckReturnValue
	private static boolean loads(@Nonnull String name, @Nonnull Path entry, @Nonnull List<File> sourceRoots)
			throws IOException {
		return loads(name, entry, List.of(entry.toFile()), sourceRoots);
	}

	/** Whether {@code name} loads from {@code entry} beside {@code sourceRoots}, the module's own classes in {@code moduleClasses}. */
	@CheckReturnValue
	private static boolean loads(
			@Nonnull String name, @Nonnull Path entry, @Nonnull List<File> moduleClasses, @Nonnull List<File> sourceRoots
	) throws IOException {
		try (var loader = new FreshClassLoader(
				new URL[] {entry.toUri().toURL()},
				ClassLoader.getPlatformClassLoader(),
				moduleClasses,
				sourceRoots
		)) {
			loader.loadClass(name);
			return true;
		}
		catch (ClassNotFoundException e) {
			return false;
		}
	}

	/** Whether each of {@code names} loads, in order, from one loader over {@code entry}, the module's own classes. */
	@CheckReturnValue
	@Nonnull
	private static List<Boolean> loadsEach(
			@Nonnull Path entry, @Nonnull List<File> sourceRoots, @Nonnull String... names
	) throws IOException {
		final var loaded = new ArrayList<Boolean>();
		try (var loader = new FreshClassLoader(
				new URL[] {entry.toUri().toURL()},
				ClassLoader.getPlatformClassLoader(),
				List.of(entry.toFile()),
				sourceRoots
		)) {
			for (var name : names) {
				try {
					loader.loadClass(name);
					loaded.add(true);
				}
				catch (ClassNotFoundException e) {
					loaded.add(false);
				}
			}
		}
		return loaded;
	}

	/** A source root holding {@code Outer.java}, last changed {@code afterCompile} millis after its class was written. */
	@CheckReturnValue
	@Nonnull
	private static File sourceRoot(long afterCompile) throws IOException {
		return sourceRoot("Outer.java", afterCompile);
	}

	/** A source root holding {@code Outer.java} as {@code fileName}, last changed {@code afterCompile} millis after its class was written. */
	@CheckReturnValue
	@Nonnull
	private static File sourceRoot(@Nonnull String fileName, long afterCompile) throws IOException {
		return TestJars.sourceRoot(
				dir,
				"nested/mod/Outer.java",
				"mod/" + fileName,
				classes.resolve("mod/Outer.class"),
				afterCompile
		);
	}

	@Test
	public void testLoadsJarClassWithoutSource() throws IOException {
		assertTrue(loads("mod.Outer", jar, List.of()));
	}

	/** A directory of the classpath that is not the module's own, another module's classes, is read whatever its sources. */
	@Test
	public void testLoadsSiblingDirectoryClassWithoutSource() throws IOException {
		assertTrue(loads("mod.Outer", classes, List.of(), List.of()));
		assertTrue(loads("mod.Outer", classes, List.of(), List.of(Files.createTempDirectory(dir, "empty").toFile())));
	}

	/** Each nested class is judged by its own class file's time, though the source time is looked up once per loader. */
	@Test
	public void testNestedClassJudgedByItsOwnClassFile() throws IOException {
		final var copy = copyOfClasses();
		Files.setLastModifiedTime(copy.resolve("mod/Outer.class"), COMPILED);
		Files.setLastModifiedTime(copy.resolve("mod/Outer$Inner.class"), FileTime.fromMillis(COMPILED.toMillis() + 1000));
		final var sourceRoots = List.of(
				TestJars.sourceRoot(dir, "nested/mod/Outer.java", "mod/Outer.java", copy.resolve("mod/Outer.class"), 0)
		);
		assertEquals(List.of(false, true), loadsEach(copy, sourceRoots, "mod.Outer", "mod.Outer$Inner"));
		assertEquals(List.of(true, false), loadsEach(copy, sourceRoots, "mod.Outer$Inner", "mod.Outer"));
	}

	/** {@code x} is a source root without the source, every other entry one holding it that many millis after compiling. */
	@CsvSource({
			"-1000;0, false",
			"0;-1000, false",
			"-1000;0;-1000, false",
			"0;0, false",
			"-1000;1000, false",
			"1000;-1000, false",
			"-1;-1000, true",
			"-1000;-2000, true",
			"x;-1, true",
			"-1;x, true",
			"x;0, false"
	})
	@ParameterizedTest
	public void testNewestOfSeveralSourceRootsDecides(@Nonnull String roots, boolean expected) throws IOException {
		final var sourceRoots = new ArrayList<File>();
		for (var root : roots.split(";")) {
			sourceRoots.add("x".equals(root)
					? Files.createTempDirectory(dir, "empty").toFile()
					: sourceRoot(Long.parseLong(root))
			);
		}
		assertEquals(expected, loads("mod.Outer", classes, sourceRoots));
	}

	@CsvSource({
			"mod.Outer, false, 1, false",
			"mod.Outer$Inner, false, 1000, false",
			"mod.Outer, false, 0, false",
			"mod.Outer$Inner, false, -1000, true",
			"mod.Outer, true, 1000, true",
			"mod.Outer$Inner, true, 1000, true",
			"mod.Outer, false, -1, true",
			"mod.Outer$Inner, false, 0, false",
			"mod.Outer$Inner, false, -1, true",
			"mod.Outer$Inner, false, 1, false",
			"mod.Outer$Inner$Deep, false, 0, false",
			"mod.Outer$Inner$Deep, false, -1, true",
			"mod.Outer$1, false, 0, false",
			"mod.Outer$1, false, -1, true",
			"mod.Outer$1Local, false, 0, false",
			"mod.Outer$1Local, false, -1, true"
	})
	@ParameterizedTest
	public void testRefusesDirectoryClassNotNewerThanItsTopLevelSource(
			@Nonnull String name, boolean fromJar, long afterCompile, boolean expected
	) throws IOException {
		assertEquals(expected, loads(name, fromJar ? jar : classes, List.of(sourceRoot(afterCompile))));
	}

	@Test
	public void testRefusesModuleClassWithOnlyAKotlinSource() throws IOException {
		assertFalse(loads("mod.Outer", classes, List.of(sourceRoot("Outer.kt", -1000))));
	}

	@Test
	public void testRefusesModuleClassWithoutItsSource() throws IOException {
		assertFalse(loads("mod.Outer", classes, List.of()));
		assertFalse(loads("mod.Outer", classes, List.of(Files.createTempDirectory(dir, "empty").toFile())));
		assertFalse(loads("mod.Outer$Inner", classes, List.of(Files.createTempDirectory(dir, "empty").toFile())));
	}

	/** A top-level class named with a {@code $} is taken for a nested class of the name before it, so its own source is never found. */
	@Test
	public void testRefusesTopLevelClassWithADollarInItsName() throws IOException {
		final var sourceRoot = TestJars.sourceRoot(
				dir, "nested/mod/Odd$Name.java", "mod/Odd$Name.java", classes.resolve("mod/Odd$Name.class"), -1000
		);
		assertTrue(loads("mod.Odd$Name", jar, List.of(sourceRoot)));
		assertFalse(loads("mod.Odd$Name", classes, List.of(sourceRoot)));
	}

	/** A source time a microsecond off the class's decides, as the file system stores it or truncates it to a tie. */
	@CsvSource({"1000, false", "-1000, true"})
	@ParameterizedTest
	public void testSubMillisecondSourceOffsetDecides(long nanosAfterCompile, boolean expected) throws IOException {
		final var sourceRoot = sourceRoot(0);
		Files.setLastModifiedTime(
				sourceRoot.toPath().resolve("mod/Outer.java"),
				FileTime.from(COMPILED.toInstant().plusNanos(nanosAfterCompile))
		);
		assertEquals(expected, loads("mod.Outer", classes, List.of(sourceRoot)));
	}
}