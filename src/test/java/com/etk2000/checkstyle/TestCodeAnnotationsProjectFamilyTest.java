package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.gradle.fix.FullPipelineRunner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The family a file importing none is fixed with, through the project loader a Gradle task installs:
 * the one its source root imports most among those that load there. Isolated because the installed
 * loader is the whole JVM's.
 */
@Isolated
public class TestCodeAnnotationsProjectFamilyTest {
	private static final String MIN_SDK = String.valueOf(Integer.MAX_VALUE);
	private static final String PIPELINE = "InputTestCodeAnnotationsPipeline.java";
	private static final String RESOURCES = "/com/etk2000/checkstyle/inputs/testcodeannotations/";
	private static final String USE = "package a;\n\nclass Use {\n\tvoid use(String s) {}\n}";

	@Nonnull
	private static File androidxJar, classNullableJar, javaxJar, jspecifyJar;
	@Nonnull
	@TempDir
	static Path jars;

	/** The pipeline input fixed in the androidx family, whose import group sorts ahead of {@code java.util}. */
	@CheckReturnValue
	@Nonnull
	private static String androidxFixed() throws Exception {
		return javaxFixed()
				.replace(
						"import java.util.List;\n\nimport javax.annotation.CheckReturnValue;\nimport javax.annotation.Nonnull;\nimport javax.annotation.Nullable;",
						"import androidx.annotation.CheckResult;\nimport androidx.annotation.NonNull;\nimport androidx.annotation.Nullable;\n\nimport java.util.List;"
				)
				.replace("@CheckReturnValue", "@CheckResult")
				.replace("@Nonnull", "@NonNull");
	}

	@BeforeAll
	static void buildJars() throws Exception {
		androidxJar = TestJars.jar(jars, "androidx");
		classNullableJar = TestJars.jar(jars, "classnullable");
		javaxJar = TestJars.jar(jars, "lib");
		jspecifyJar = TestJars.jar(jars, "jspecify");
	}

	@Nonnull
	private static File copy(@Nonnull Path dir) throws Exception {
		Files.createDirectories(dir);
		final var target = dir.resolve(PIPELINE);
		Files.copy(
				Path.of(TestCodeAnnotationsProjectFamilyTest.class.getResource(RESOURCES + PIPELINE).toURI()), target
		);
		return target.toFile();
	}

	@CheckReturnValue
	@Nonnull
	private static String javaxFixed() throws Exception {
		return Files.readString(
				Path.of(
						TestCodeAnnotationsProjectFamilyTest.class.getResource(
								RESOURCES + "InputTestCodeAnnotationsPipelineFixed.java"
						).toURI()
				)
		);
	}

	private static void writeImports(@Nonnull Path file, @Nonnull String imports) throws Exception {
		Files.createDirectories(file.getParent());
		Files.writeString(file, imports);
	}

	@Nullable
	private ProjectTypesScope scope;

	/** Enters {@code jars} as the project classpath, with no boot classpath. */
	private void install(@Nonnull File... jars) {
		scope = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(jars)));
	}

	@AfterEach
	void restorePluginLoader() {
		if (scope != null)
			scope.close();
	}

	@Test
	public void testBothLoadingAndNoneUsedFixesWithAndroidx(@Nonnull @TempDir Path dir) throws Exception {
		install(androidxJar, javaxJar);
		assertEquals(
				androidxFixed(), FullPipelineRunner.runFixToFixedPoint(copy(dir.resolve("src/test/java")), MIN_SDK)
		);
	}

	@Test
	public void testBothLoadingFixesWithTheFamilyTheRootUsesMost(@Nonnull @TempDir Path dir) throws Exception {
		install(androidxJar, javaxJar);
		writeImports(dir.resolve("src/test/java/a/One.java"), "import javax.annotation.Nonnull;\n");
		writeImports(dir.resolve("src/test/java/b/Two.java"), "import javax.annotation.Nullable;\n");
		assertEquals(javaxFixed(), FullPipelineRunner.runFixToFixedPoint(copy(dir.resolve("src/test/java")), MIN_SDK));
	}

	/** The root imports a {@code NonNull} whose package's {@code Nullable} loads, but as a class, so that package is no family. */
	@Test
	public void testDiscoveredPackageWithAClassNullableIsIgnored(@Nonnull @TempDir Path dir) throws Exception {
		install(androidxJar, classNullableJar);
		writeImports(
				dir.resolve("src/test/java/b/Other.java"),
				"import com.example.nullness.NonNull;\nimport com.example.nullness.Nullable;\n"
		);
		final var file = dir.resolve("src/test/java/a/Use.java");
		writeImports(file, USE);
		assertEquals(
				"package a;\n\nimport androidx.annotation.NonNull;\n\nclass Use {\n\tvoid use(@NonNull String s) {}\n}",
				FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK)
		);
	}

	@Test
	public void testJspecifyFixesWithJspecify(@Nonnull @TempDir Path dir) throws Exception {
		install(jspecifyJar);
		final var file = dir.resolve("src/test/java/a/Use.java");
		writeImports(file, USE);
		assertEquals(
				"package a;\n\nimport org.jspecify.annotations.NonNull;\n\nclass Use {\n\tvoid use(@NonNull String s) {}\n}",
				FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK)
		);
	}

	/** No family loads, so neither the check nor the fix touches the file, though its source root uses javax. */
	@Test
	public void testNoFamilyLoadingReportsAndFixesNothing(@Nonnull @TempDir Path dir) throws Exception {
		install(TestJars.listing(dir, "empty"));
		writeImports(dir.resolve("src/test/java/a/One.java"), "import javax.annotation.Nonnull;\n");
		final var file = copy(dir.resolve("src/test/java"));
		final var original = Files.readString(file.toPath());
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, file));
		assertEquals(original, FullPipelineRunner.runFixToFixedPoint(file, MIN_SDK));
	}

	@Test
	public void testOnlyAndroidxLoadingFixesWithAndroidx(@Nonnull @TempDir Path dir) throws Exception {
		install(androidxJar);
		final var file = copy(dir.resolve("src/test/java"));
		assertEquals(12, BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, file).size());
		assertEquals(androidxFixed(), FullPipelineRunner.runFixToFixedPoint(file, MIN_SDK));
	}

	/** {@code src/test/} is test code, but no source root holds a file right in it, so what sits beside it is not counted. */
	@Test
	public void testOutsideASourceRootFixesWithTheOrder(@Nonnull @TempDir Path dir) throws Exception {
		install(androidxJar, javaxJar);
		writeImports(dir.resolve("src/test/One.java"), "import javax.annotation.Nonnull;\n");
		assertEquals(androidxFixed(), FullPipelineRunner.runFixToFixedPoint(copy(dir.resolve("src/test")), MIN_SDK));
	}
}