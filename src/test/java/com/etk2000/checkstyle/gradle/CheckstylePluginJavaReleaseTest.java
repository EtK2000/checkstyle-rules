package com.etk2000.checkstyle.gradle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.gradle.api.Action;
import org.gradle.api.JavaVersion;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.jvm.toolchain.JavaCompiler;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** {@link JavaReleases}: the release a source set compiles at, read off the build as Gradle configures it. */
@ResourceLock(CheckstylePluginTest.PROJECT_BUILDER)
public class CheckstylePluginJavaReleaseTest {
	/** {@code android}, down to the {@code compileOptions} AGP's DSL spells the source level in. */
	public record FakeAndroid(@Nullable FakeCompileOptions compileOptions) {
		@CheckReturnValue
		@Nullable
		public FakeCompileOptions getCompileOptions() {
			return compileOptions;
		}
	}

	/** {@code android.compileOptions}, its {@code sourceCompatibility} null when the build sets none. */
	public record FakeCompileOptions(@Nullable JavaVersion sourceCompatibility) {
		@CheckReturnValue
		@Nullable
		public JavaVersion getSourceCompatibility() {
			return sourceCompatibility;
		}
	}

	/** Android modules setting their source level one way or another, with the release each compiles at. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> androidSourceLevels() {
		return Stream.of(
				Arguments.of("source level 11", new FakeAndroid(new FakeCompileOptions(JavaVersion.VERSION_11)), "11"),
				Arguments.of("source level 1.8", new FakeAndroid(new FakeCompileOptions(JavaVersion.VERSION_1_8)), "8"),
				Arguments.of("no source level", new FakeAndroid(new FakeCompileOptions(null)), "8"),
				Arguments.of("no compileOptions", new FakeAndroid(null), "8")
		);
	}

	private static void compileJava(@Nonnull Project project, @Nonnull Action<JavaCompile> configure) {
		project.getTasks().named("compileJava", JavaCompile.class, configure);
	}

	/** Builds passing {@code --release} to javac themselves, with the release each resolves to. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> compilerArgs() {
		final Action<Project> separate = project -> compileJava(
				project,
				task -> task.getOptions().getCompilerArgs().addAll(List.of("-Xlint", "--release", "11"))
		);
		final Action<Project> joined = project -> compileJava(
				project,
				task -> task.getOptions().getCompilerArgs().add("--release=9")
		);
		final Action<Project> overSourceCompatibility = project -> {
			java(project).setSourceCompatibility(JavaVersion.VERSION_17);
			compileJava(project, task -> task.getOptions().getCompilerArgs().addAll(List.of("--release", "11")));
		};
		final Action<JavaCompile> releaseAndArgs = task -> {
			task.getOptions().getRelease().set(17);
			task.getOptions().getCompilerArgs().addAll(List.of("--release", "11"));
		};
		final Action<Project> underOptionsRelease = project -> compileJava(project, releaseAndArgs);
		final Action<Project> withoutValue = project -> {
			java(project).setSourceCompatibility(JavaVersion.VERSION_17);
			compileJava(project, task -> task.getOptions().getCompilerArgs().add("--release"));
		};
		return Stream.of(
				Arguments.of("--release 11", separate, "11"),
				Arguments.of("--release=9", joined, "9"),
				Arguments.of("over sourceCompatibility", overSourceCompatibility, "11"),
				Arguments.of("under options.release", underOptionsRelease, "17"),
				Arguments.of("a trailing --release without a value", withoutValue, "17")
		);
	}

	@CheckReturnValue
	@Nonnull
	private static JavaPluginExtension java(@Nonnull Project project) {
		return project.getExtensions().getByType(JavaPluginExtension.class);
	}

	/** Builds whose settings pick one source of the release over another, with the release each resolves to. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> precedence() {
		final Action<Project> releaseOverToolchain = project -> {
			compileJava(project, task -> task.getOptions().getRelease().set(11));
			java(project).getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(21));
		};
		final Action<Project> releaseOverSourceCompatibility = project -> {
			compileJava(project, task -> task.getOptions().getRelease().set(11));
			java(project).setSourceCompatibility(JavaVersion.VERSION_17);
		};
		final Action<Project> sourceCompatibilityOverToolchain = project -> {
			java(project).setSourceCompatibility(JavaVersion.VERSION_11);
			java(project).getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(21));
		};
		final Action<Project> taskSourceCompatibilityOverExtension = project -> {
			java(project).setSourceCompatibility(JavaVersion.VERSION_17);
			compileJava(project, task -> task.setSourceCompatibility("11"));
		};
		return Stream.of(
				Arguments.of("release over toolchain", releaseOverToolchain, "11"),
				Arguments.of("release over sourceCompatibility", releaseOverSourceCompatibility, "11"),
				Arguments.of("sourceCompatibility over toolchain", sourceCompatibilityOverToolchain, "11"),
				Arguments.of(
						"task sourceCompatibility over the extension's", taskSourceCompatibilityOverExtension, "11"
				)
		);
	}

	/** A compiler whose lookup throws, as a toolchain nothing provides does. */
	@CheckReturnValue
	@Nonnull
	private static Provider<JavaCompiler> unresolvableCompiler(@Nonnull Project project) {
		return project.provider(() -> {
			throw new IllegalStateException("No matching toolchain");
		});
	}

	@Nonnull
	@TempDir
	Path dir;

	@CheckReturnValue
	@Nonnull
	private Project javaProject(@Nonnull Action<Project> configure) throws Exception {
		final var project = ProjectBuilder.builder()
				.withProjectDir(Files.createDirectories(dir.resolve("lib")).toFile())
				.build();
		project.getPluginManager().apply("java");
		configure.execute(project);
		return project;
	}

	/**
	 * An Android module compiles at {@code android.compileOptions.sourceCompatibility}, AGP's 8 when
	 * unset, whatever its {@code JavaCompile} tasks say.
	 */
	@MethodSource("androidSourceLevels")
	@ParameterizedTest(name = "{0}")
	public void testAndroidReadsCompileOptions(
			@Nonnull String name, @Nonnull FakeAndroid android, @Nonnull String expected
	) throws Exception {
		final var project = javaProject(p -> {
			p.getExtensions().add("android", android);
			compileJava(p, task -> task.getOptions().getRelease().set(21));
		});
		assertEquals(expected, JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
		assertEquals(expected, JavaReleases.of(project, SourceSet.TEST_SOURCE_SET_NAME));
	}

	@MethodSource("compilerArgs")
	@ParameterizedTest(name = "{0}")
	public void testFromCompilerArgs(
			@Nonnull String name, @Nonnull Action<Project> configure, @Nonnull String expected
	) throws Exception {
		assertEquals(expected, JavaReleases.of(javaProject(configure), SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testFromOptionsRelease() throws Exception {
		final var project = javaProject(p -> compileJava(p, task -> task.getOptions().getRelease().set(11)));
		assertEquals("11", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testFromSourceCompatibilityIgnoringTargetCompatibility() throws Exception {
		final var project = javaProject(p -> {
			java(p).setSourceCompatibility(JavaVersion.VERSION_11);
			java(p).setTargetCompatibility(JavaVersion.VERSION_17);
		});
		assertEquals("11", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testFromToolchain() throws Exception {
		final var project =
				javaProject(p -> java(p).getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(17)));
		assertEquals("17", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	/** A toolchain that cannot be resolved still names its language version. */
	@Test
	public void testFromToolchainWhenTheCompilerCannotBeResolved() throws Exception {
		final var project = javaProject(p -> {
			java(p).getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(17));
			compileJava(p, task -> task.getJavaCompiler().set(unresolvableCompiler(p)));
		});
		assertEquals("17", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testLegacyOneDotEightReadsAsEight() throws Exception {
		final var project = javaProject(p -> compileJava(p, task -> task.setSourceCompatibility("1.8")));
		assertEquals("8", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testLowerPicksTheLowerRelease() {
		assertEquals("17", JavaReleases.lower("17", "21"));
		assertEquals("17", JavaReleases.lower("21", "17"));
		assertEquals("17", JavaReleases.lower("17", "17"));
		assertEquals("17", JavaReleases.lower(CheckstylePlugin.UNLIMITED, "17"));
	}

	@Test
	public void testMissingSourceSetIsUnlimited() throws Exception {
		final var project = javaProject(p -> compileJava(p, task -> task.getOptions().getRelease().set(11)));
		assertEquals(CheckstylePlugin.UNLIMITED, JavaReleases.of(project, "integration"));
	}

	/** Neither release nor source level set, the task compiles at the JDK running the build. */
	@Test
	public void testNothingConfiguredIsTheRunningJdk() throws Exception {
		final var project = javaProject(p -> {
		});
		assertEquals(JavaVersion.current().getMajorVersion(), JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@MethodSource("precedence")
	@ParameterizedTest(name = "{0}")
	public void testPrecedence(
			@Nonnull String name, @Nonnull Action<Project> configure, @Nonnull String expected
	) throws Exception {
		assertEquals(expected, JavaReleases.of(javaProject(configure), SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testTestSourceSetHasItsOwnRelease() throws Exception {
		final var project = javaProject(p -> {
			compileJava(p, task -> task.getOptions().getRelease().set(17));
			p.getTasks().named("compileTestJava", JavaCompile.class, task -> task.getOptions().getRelease().set(21));
		});
		assertEquals("17", JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
		assertEquals("21", JavaReleases.of(project, SourceSet.TEST_SOURCE_SET_NAME));
	}

	@Test
	public void testUnresolvableCompilerWithoutAToolchainIsUnlimited() throws Exception {
		final var project =
				javaProject(p -> compileJava(p, task -> task.getJavaCompiler().set(unresolvableCompiler(p))));
		assertEquals(CheckstylePlugin.UNLIMITED, JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}

	@Test
	public void testWithoutJavaPluginIsUnlimited() throws Exception {
		final var project = ProjectBuilder.builder()
				.withProjectDir(Files.createDirectories(dir.resolve("bare")).toFile())
				.build();
		assertEquals(CheckstylePlugin.UNLIMITED, JavaReleases.of(project, SourceSet.MAIN_SOURCE_SET_NAME));
	}
}