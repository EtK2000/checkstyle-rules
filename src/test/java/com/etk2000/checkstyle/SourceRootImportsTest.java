package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.work.WorkCounter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Isolated because every Checker that starts a TestCodeAnnotationsCheck clears the cache two tests rely on. */
@Isolated
public class SourceRootImportsTest {
	private static final String ANDROIDX = "androidx.annotation";
	private static final String ANDROIDX_NONNULL = "import androidx.annotation.NonNull;\n";

	/** How many imports of the source root of {@code path} name each known family, by package, those with none left out. */
	@CheckReturnValue
	@Nonnull
	private static Map<String, Integer> countsFor(@Nonnull String path) {
		final var imports = SourceRootImports.of(path);
		final var counts = new HashMap<String, Integer>();
		for (var family : TestCodeAnnotationsCheck.KNOWN_FAMILIES) {
			final var count = imports.count(family);
			if (count > 0)
				counts.put(family.packageName(), count);
		}
		return counts;
	}

	/** {@link SourceRootImports#rootOf} with {@code sourceRoots} installed as the run's source roots. */
	@CheckReturnValue
	@Nullable
	private static Path rootOfInstalled(@Nonnull List<Path> sourceRoots, @Nonnull Path file) {
		try (var scope = ProjectTypes.enter(new ProjectClasspathFile(
				List.of(), List.of(), sourceRoots.stream().map(Path::toFile).toList()
		))) {
			return SourceRootImports.rootOf(file.toString());
		}
	}

	@Nonnull
	private static Path write(@Nonnull Path file, @Nonnull String text) throws Exception {
		Files.createDirectories(file.getParent());
		return Files.writeString(file, text);
	}

	@Test
	public void testCountsAreCachedPerRoot(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(root.resolve("a/One.java"), ANDROIDX_NONNULL);
		final var target = root.resolve("a/Target.java").toString();
		SourceRootImports.clearCache();
		assertEquals(Map.of(ANDROIDX, 1), countsFor(target));

		write(root.resolve("b/Two.java"), "import javax.annotation.Nonnull;\n");
		assertEquals(Map.of(ANDROIDX, 1), countsFor(target));

		SourceRootImports.clearCache();
		assertEquals(Map.of(ANDROIDX, 1, "javax.annotation", 1), countsFor(target));
	}

	@Test
	public void testCountsRoleAndWildcardImportsUnderTheRootOnly(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(
				root.resolve("a/One.java"),
				"package a;\n\n" + ANDROIDX_NONNULL + "import androidx.annotation.Nullable;\n"
		);
		write(root.resolve("b/Two.java"), "import javax.annotation.Nonnull;\n\timport  androidx.annotation.* ;\n");
		write(
				root.resolve("c/Three.java"),
				"import androidx.annotation.MainThread;\nimport static javax.annotation.meta.When.ALWAYS;\nimport javax.annotation.processing.Generated;\n"
		);
		write(root.resolve("Notes.txt"), ANDROIDX_NONNULL);
		write(dir.resolve("src/main/java/C.java"), "import org.jetbrains.annotations.NotNull;\n");
		assertEquals(Map.of(ANDROIDX, 3, "javax.annotation", 1), countsFor(root.resolve("Target.java").toString()));
	}

	@Test
	public void testIdeDefaultsReadAroundTheRoot(@Nonnull @TempDir Path dir) throws Exception {
		write(
				dir.resolve(".idea/misc.xml"),
				"<project><component name=\"NullableNotNullManager\"><option name=\"myDefaultNullable\" value=\"a.Nullable\" />"
						+ "<option name=\"myDefaultNotNull\" value=\"a.NonNull\" /></component></project>"
		);
		write(dir.resolve("src/test/java/One.java"), ANDROIDX_NONNULL);
		assertEquals(
				new IdeNullnessDefaults("a.NonNull", "a.Nullable"),
				SourceRootImports.of(dir.resolve("src/test/java/Two.java").toString()).ide()
		);
	}

	@Scaling
	@Test
	public void testImportBlockScalesLinearlyInCommentedOutBraces(@Nonnull @TempDir Path dir) throws Exception {
		assertScalesLinearly(
				500,
				8000,
				size -> {
					final var root = dir.resolve(size + "/src/test/java");
					write(
							root.resolve("A.java"),
							ANDROIDX_NONNULL + "// public void m() {\n".repeat(size) + "class A {\n}\n"
					);
					return root;
				},
				(size, root) -> {
					SourceRootImports.clearCache();
					final var start = WorkCounter.count();
					assertEquals(Map.of(ANDROIDX + ".NonNull", 1), SourceRootImports.ofRoot(root).imports());
					return WorkCounter.count() - start;
				}
		);
	}

	@Test
	public void testImportsReadAsDeclarations(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(
				root.resolve("A.java"),
				"""
						// import androidx.annotation.NonNull;
						/* import androidx.annotation.NonNull; */
						import javax.annotation.Nonnull; import androidx.annotation.NonNull;
						import androidx.annotation
							.Nullable;
						class A {
							String s = \"""
								import androidx.annotation.CheckResult;
								\""";
						}
						"""
		);
		assertEquals(Map.of(ANDROIDX, 2, "javax.annotation", 1), countsFor(root.resolve("Target.java").toString()));
	}

	@Test
	public void testImportsReadPastACommentedOutClass(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(
				root.resolve("A.java"),
				"""
						// public class Old {
						/* class Older { */
						/*
						 * class Oldest {
						 */
						import androidx.annotation.NonNull;

						class A {
						}
						"""
		);
		assertEquals(Map.of(ANDROIDX, 1), countsFor(root.resolve("Target.java").toString()));
	}

	@Test
	public void testInstalledSourceRootWins(@Nonnull @TempDir Path dir) {
		final var custom = dir.resolve("custom");
		assertEquals(custom, rootOfInstalled(List.of(custom), custom.resolve("a/A.java")));
	}

	@Test
	public void testMissingRootDirectoryCountsNothing(@Nonnull @TempDir Path dir) {
		assertEquals(Map.of(), countsFor(dir.resolve("src/test/java/A.java").toString()));
	}

	@Test
	public void testNestedInstalledRootsTakeTheDeepest(@Nonnull @TempDir Path dir) {
		final var generated = dir.resolve("src/gen");
		assertEquals(generated, rootOfInstalled(List.of(dir.resolve("src"), generated), generated.resolve("A.java")));
	}

	@Test
	public void testNonUtf8SiblingStillCounts(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		final var bytes = new ByteArrayOutputStream();
		bytes.writeBytes("// caf".getBytes(StandardCharsets.US_ASCII));
		bytes.write(0xFF);
		bytes.writeBytes(("\n" + ANDROIDX_NONNULL).getBytes(StandardCharsets.US_ASCII));
		Files.createDirectories(root);
		Files.write(root.resolve("One.java"), bytes.toByteArray());
		assertEquals(Map.of(ANDROIDX, 1), countsFor(root.resolve("Target.java").toString()));
	}

	@Test
	public void testOutsideASourceRootCountsNothing(@Nonnull @TempDir Path dir) throws Exception {
		write(dir.resolve("other/One.java"), ANDROIDX_NONNULL);
		assertEquals(Map.of(), countsFor(dir.resolve("other/Target.java").toString()));
	}

	@Test
	public void testOutsideInstalledRootsFallsBackToThePath(@Nonnull @TempDir Path dir) {
		final var root = dir.resolve("src/test/java");
		assertEquals(root, rootOfInstalled(List.of(dir.resolve("custom")), root.resolve("A.java")));
	}

	@Test
	public void testRecordsRoleNamesOfAnyPackageAndEveryOnDemandImport(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(
				root.resolve("a/One.java"),
				"import com.example.nullness.NonNull;\nimport com.example.nullness.Nullable;\nimport lombok.NonNull;\n"
		);
		write(
				root.resolve("b/Two.java"),
				"import com.example.nullness.NonNull;\nimport org.other.*;\nimport static org.other.Holder.*;\nimport com.example.nullness.Holder;\n"
		);
		assertEquals(
				new SourceRootImports(
						Map.of(
								"com.example.nullness.NonNull",
								2,
								"com.example.nullness.Nullable",
								1,
								"lombok.NonNull",
								1,
								"org.other.*",
								1
						),
						null,
						Set.of()
				),
				SourceRootImports.of(root.resolve("Target.java").toString())
		);
	}

	@CsvSource({
			"/p/src/test/java/A.java, /p/src/test/java",
			"/p/src/test/java/com/x/A.java, /p/src/test/java",
			"/p/src/main/kotlin/a/B.java, /p/src/main/kotlin",
			"/h/src/test/app/src/test/java/a/A.java, /h/src/test/app/src/test/java",
			"/p/src/A.java, ",
			"/p/src/test/A.java, ",
			"/p/A.java, ",
			"/p/mysrc/test/java/A.java, "
	})
	@ParameterizedTest
	public void testRootOf(@Nonnull String path, @Nullable String expected) {
		assertEquals(expected == null ? null : Path.of(expected), SourceRootImports.rootOf(path));
	}

	@Test
	public void testRootOfNoPath() {
		assertNull(SourceRootImports.rootOf(null));
	}

	@Test
	public void testRootOfPathWithNul() {
		assertNull(SourceRootImports.rootOf("/p/src/test/java/a\0b/A.java"));
	}

	@Test
	public void testUnreadableSiblingIsSkipped(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(root.resolve("One.java"), ANDROIDX_NONNULL);
		Files.setPosixFilePermissions(
				write(root.resolve("Two.java"), ANDROIDX_NONNULL), PosixFilePermissions.fromString("---------")
		);
		assertEquals(Map.of(ANDROIDX, 1), countsFor(root.resolve("Target.java").toString()));
	}

	@Test
	public void testUnreadableSubdirectoryIsSkipped(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(root.resolve("One.java"), ANDROIDX_NONNULL);
		write(root.resolve("hidden/Two.java"), ANDROIDX_NONNULL);
		Files.setPosixFilePermissions(root.resolve("hidden"), PosixFilePermissions.fromString("---------"));
		try {
			assertEquals(Map.of(ANDROIDX, 1), countsFor(root.resolve("Target.java").toString()));
		}
		// @TempDir cannot delete what it cannot list
		finally {
			Files.setPosixFilePermissions(root.resolve("hidden"), PosixFilePermissions.fromString("rwx------"));
		}
	}

	@Test
	public void testUnterminatedBlockCommentRunsToTheEnd(@Nonnull @TempDir Path dir) throws Exception {
		final var root = dir.resolve("src/test/java");
		write(root.resolve("A.java"), ANDROIDX_NONNULL + "/* class A {\nimport javax.annotation.Nonnull;\n");
		assertEquals(Map.of(ANDROIDX, 1), countsFor(root.resolve("Target.java").toString()));
	}
}