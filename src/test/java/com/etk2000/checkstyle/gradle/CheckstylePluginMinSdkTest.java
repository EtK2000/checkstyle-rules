package com.etk2000.checkstyle.gradle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gradle.api.Project;
import org.gradle.api.artifacts.ProjectDependency;
import org.gradle.testfixtures.ProjectBuilder;
import org.gradle.util.GradleVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@ResourceLock(CheckstylePluginTest.PROJECT_BUILDER)
public class CheckstylePluginMinSdkTest {
	/** {@code android}, down to the {@code defaultConfig} AGP's DSL spells {@code minSdk} in. */
	public record FakeAndroid(@Nonnull FakeDefaultConfig defaultConfig) {
		@CheckReturnValue
		@Nonnull
		public FakeDefaultConfig getDefaultConfig() {
			return defaultConfig;
		}
	}

	/** {@code android.defaultConfig}, its {@code minSdk} null when the build sets none. */
	public record FakeDefaultConfig(@Nullable Integer minSdk) {
		@CheckReturnValue
		@Nullable
		public Integer getMinSdk() {
			return minSdk;
		}
	}

	/** {@code android} with product flavors, each spelling its own {@code minSdk} as the default config does. */
	public record FakeFlavoredAndroid(
			@Nonnull FakeDefaultConfig defaultConfig,
			@Nonnull List<FakeDefaultConfig> productFlavors
	) {
		@CheckReturnValue
		@Nonnull
		public FakeDefaultConfig getDefaultConfig() {
			return defaultConfig;
		}

		@CheckReturnValue
		@Nonnull
		public List<FakeDefaultConfig> getProductFlavors() {
			return productFlavors;
		}
	}

	/** {@link ConsumerMinSdk#lowest} for {@code target}, over the graph of its whole build. */
	@CheckReturnValue
	@Nullable
	private static String lowest(@Nonnull Project target) {
		final var graph = ConsumerMinSdk.read(target.getRootProject());
		assertNotNull(graph);
		return graph.lowest(target);
	}

	/** Declarations that put a module on another's main code, so its consumer's minSdk carries over. */
	@CheckReturnValue
	@Nonnull
	private static Stream<String> mainConfigurations() {
		return Stream.of(
				"api",
				"compileOnly",
				"compileOnlyApi",
				"debugImplementation",
				"implementation",
				"releaseApi",
				"runtimeOnly",
				"testingImplementation",
				"testnetImplementation"
		);
	}

	/** Declarations that never put a module on another's main code. */
	@CheckReturnValue
	@Nonnull
	private static Stream<String> otherConfigurations() {
		return Stream.of(
				"androidTestImplementation",
				"annotationProcessor",
				"debugCompileClasspath",
				"implementationx",
				"kapt",
				"testDebugImplementation",
				"testFixturesApi",
				"testImplementation"
		);
	}

	@Nonnull
	@TempDir
	Path tempDir;

	/** {@code project} as an Android module with {@code minSdk} in its {@code android.defaultConfig}. */
	@Nonnull
	private Project android(@Nonnull Project project, @Nullable Integer minSdk) {
		project.getExtensions().add("android", new FakeAndroid(new FakeDefaultConfig(minSdk)));
		return project;
	}

	/** Declares, in {@code from}'s {@code configuration}, a dependency on the module at {@code path}. */
	private void depends(@Nonnull Project from, @Nonnull String configuration, @Nonnull String path) {
		from.getConfigurations().maybeCreate(configuration);
		from.getDependencies().add(configuration, from.getDependencies().project(Map.of("path", path)));
	}

	/** {@code module}'s manifest declaring {@code minSdkVersion}, with no {@code android} extension. */
	private void manifest(@Nonnull Project module, @Nonnull String minSdkVersion) throws Exception {
		final var manifest = module.getProjectDir().toPath().resolve("src/main/AndroidManifest.xml");
		Files.createDirectories(manifest.getParent());
		Files.writeString(
				manifest, "<manifest><uses-sdk android:minSdkVersion=\"" + minSdkVersion + "\"/></manifest>"
		);
	}

	@Nonnull
	private Project module(@Nonnull Project root, @Nonnull String name) throws Exception {
		return ProjectBuilder.builder().withName(name).withParent(root).withProjectDir(
				Files.createDirectories(tempDir.resolve("root/" + name)).toFile()
		).build();
	}

	@Nonnull
	private Project root() throws Exception {
		return ProjectBuilder.builder().withProjectDir(Files.createDirectories(tempDir.resolve("root")).toFile())
				.build();
	}

	@Test
	public void testDerivedMinSdkAndroidLibraryTakesLowerConsumer() throws Exception {
		final var root = root();
		final var ui = android(module(root, "ui"), 24);
		depends(android(module(root, "app"), 21), "implementation", ":ui");
		assertEquals("21", lowest(ui));
	}

	@MethodSource("mainConfigurations")
	@ParameterizedTest
	public void testDerivedMinSdkByMainConfiguration(@Nonnull String configuration) throws Exception {
		final var root = root();
		final var core = module(root, "core");
		depends(android(module(root, "app"), 21), configuration, ":core");
		assertEquals("21", lowest(core));
	}

	@MethodSource("otherConfigurations")
	@ParameterizedTest
	public void testDerivedMinSdkByOtherConfiguration(@Nonnull String configuration) throws Exception {
		final var root = root();
		final var core = module(root, "core");
		depends(android(module(root, "app"), 21), configuration, ":core");
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(core));
	}

	@Test
	public void testDerivedMinSdkConsumerReachesOnlyItsLib() throws Exception {
		final var root = root();
		final var watchlib = module(root, "watchlib");
		module(root, "core");
		depends(android(module(root, "wear"), 26), "implementation", ":watchlib");
		depends(android(module(root, "app"), 21), "implementation", ":core");
		assertEquals("26", lowest(watchlib));
	}

	/** AGP defaults a missing minSdk to 1, which nothing here can tell from a module that never set one. */
	@Test
	public void testDerivedMinSdkConsumerWithoutMinSdkContributesNothing() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		depends(android(module(root, "app"), null), "implementation", ":core");
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(core));
	}

	@Test
	public void testDerivedMinSdkCycleTerminates() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var util = module(root, "util");
		depends(core, "implementation", ":util");
		depends(util, "implementation", ":core");
		depends(util, "testImplementation", ":core");
		depends(android(module(root, "app"), 21), "implementation", ":core");
		assertEquals("21", lowest(core));
		assertEquals("21", lowest(util));
	}

	@Test
	public void testDerivedMinSdkDiamond() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var util = module(root, "util");
		final var app = android(module(root, "app"), 21);
		depends(app, "implementation", ":core");
		depends(app, "implementation", ":util");
		depends(core, "implementation", ":util");
		assertEquals("21", lowest(util));
	}

	@Test
	public void testDerivedMinSdkFileAndModuleDependenciesIgnored() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var app = android(module(root, "app"), 21);
		app.getConfigurations().create("implementation");
		app.getDependencies().add("implementation", app.files("core.jar"));
		app.getDependencies().add("implementation", "com.example:core:1.0");
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(core));
	}

	@Test
	public void testDerivedMinSdkLowestConsumerVisitedLast() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		depends(android(module(root, "app"), 26), "implementation", ":core");
		depends(android(module(root, "zapp"), 21), "implementation", ":core");
		assertEquals("21", lowest(core));
	}

	@Test
	public void testDerivedMinSdkLowestOfTwoConsumers() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		depends(android(module(root, "app"), 21), "implementation", ":core");
		depends(android(module(root, "wear"), 26), "implementation", ":core");
		assertEquals("21", lowest(core));
	}

	@Test
	public void testDerivedMinSdkManifestOnlyConsumer() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var app = module(root, "app");
		manifest(app, "23");
		depends(app, "implementation", ":core");
		assertEquals("23", lowest(core));
	}

	@Test
	public void testDerivedMinSdkNoAndroidConsumerIsUnlimited() throws Exception {
		final var root = root();
		final var tool = module(root, "tool");
		module(root, "core");
		depends(android(module(root, "app"), 21), "implementation", ":core");
		depends(module(root, "cli"), "implementation", ":tool");
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(tool));
	}

	@Test
	public void testDerivedMinSdkOverflowingManifestMinSdkContributesNothing() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var app = module(root, "app");
		manifest(app, "99999999999");
		depends(app, "implementation", ":core");
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(core));
	}

	@Test
	public void testDerivedMinSdkOwnLowerKept() throws Exception {
		final var root = root();
		final var ui = android(module(root, "ui"), 19);
		depends(android(module(root, "app"), 21), "implementation", ":ui");
		assertEquals("19", lowest(ui));
	}

	@Test
	public void testDerivedMinSdkPlatformDependencyIgnored() throws Exception {
		final var root = root();
		final var bom = module(root, "bom");
		final var app = android(module(root, "app"), 21);
		app.getConfigurations().create("implementation");
		app.getDependencies().add(
				"implementation", app.getDependencies().platform(app.getDependencies().project(Map.of("path", ":bom")))
		);
		app.getDependencies().add(
				"implementation",
				app.getDependencies().enforcedPlatform(app.getDependencies().project(Map.of("path", ":bom")))
		);
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(bom));
	}

	/** A rule can turn {@code demo:core} into {@code :core}, which no declaration shows. */
	@Test
	public void testDerivedMinSdkSubstitutionRuleIsUnreadable() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var app = android(module(root, "app"), 21);
		final var substitutions = app.getConfigurations().create("implementation").getResolutionStrategy()
				.getDependencySubstitution();
		substitutions.substitute(substitutions.module("demo:core")).using(substitutions.project(":core"));
		app.getDependencies().add("implementation", "demo:core:1.0");
		assertNull(lowest(core));
	}

	@Test
	public void testDerivedMinSdkSubstitutionRuleWithoutAMinSdkToPassOnIsReadable() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var cli = module(root, "cli");
		final var substitutions = cli.getConfigurations().create("implementation").getResolutionStrategy()
				.getDependencySubstitution();
		substitutions.substitute(substitutions.module("demo:core")).using(substitutions.project(":core"));
		assertEquals(CheckstylePlugin.UNLIMITED, lowest(core));
	}

	@Test
	public void testDerivedMinSdkTargetedConfigurationCounts() throws Exception {
		final var root = root();
		final var core = module(root, "core");
		final var app = android(module(root, "app"), 21);
		app.getConfigurations().create("implementation");
		app.getDependencies().add(
				"implementation", app.getDependencies().project(Map.of("path", ":core", "configuration", "x"))
		);
		assertEquals("21", lowest(core));
	}

	@Test
	public void testDerivedMinSdkTransitive() throws Exception {
		final var root = root();
		final var tsdf = module(root, "tsdf");
		depends(module(root, "core"), "implementation", ":tsdf");
		depends(android(module(root, "app"), 21), "implementation", ":core");
		assertEquals("21", lowest(tsdf));
	}

	@MethodSource("mainConfigurations")
	@ParameterizedTest
	public void testIsMainConfiguration(@Nonnull String configuration) {
		assertTrue(ConsumerMinSdk.isMainConfiguration(configuration));
	}

	@MethodSource("otherConfigurations")
	@ParameterizedTest
	public void testIsNotMainConfiguration(@Nonnull String configuration) {
		assertFalse(ConsumerMinSdk.isMainConfiguration(configuration));
	}

	@ParameterizedTest
	@ValueSource(strings = {"8.5-rc-1", "8.5", "9.6.0"})
	public void testIsolatedProjectsReadFromGradle85(@Nonnull String gradleVersion) throws Exception {
		assertEquals(false, CheckstylePlugin.isolatedProjectsActive(root(), GradleVersion.version(gradleVersion)));
	}

	/**
	 * A Gradle before 8.5 lacks {@code BuildFeatures}, so instantiating the type reading it throws a
	 * {@code ClassGenerationException}; the build features are never asked for, and read as unreadable.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"7.6.4", "8.4", "8.4.2"})
	public void testIsolatedProjectsUnreadableBeforeGradle85(@Nonnull String gradleVersion) throws Exception {
		assertNull(CheckstylePlugin.isolatedProjectsActive(root(), GradleVersion.version(gradleVersion)));
	}

	@Test
	public void testManifestMinSdkParsed() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project")).toFile();
		final var manifestDir = new File(projectDir, "src/main");
		manifestDir.mkdirs();

		Files.writeString(
				new File(manifestDir, "AndroidManifest.xml").toPath(),
				"<manifest><uses-sdk android:minSdkVersion=\"28\" /></manifest>"
		);

		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertEquals("28", CheckstylePlugin.readMinSdkFromManifest(project));
	}

	@Test
	public void testManifestMinSdkWithSpaces() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project2")).toFile();
		final var manifestDir = new File(projectDir, "src/main");
		manifestDir.mkdirs();

		Files.writeString(
				new File(manifestDir, "AndroidManifest.xml").toPath(),
				"<manifest>\n\t<uses-sdk android:minSdkVersion = \"34\" />\n</manifest>"
		);

		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertEquals("34", CheckstylePlugin.readMinSdkFromManifest(project));
	}

	@Test
	public void testManifestWithoutMinSdkReturnsNull() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project4")).toFile();
		final var manifestDir = new File(projectDir, "src/main");
		manifestDir.mkdirs();

		Files.writeString(
				new File(manifestDir, "AndroidManifest.xml").toPath(),
				"<manifest><application /></manifest>"
		);

		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertNull(CheckstylePlugin.readMinSdkFromManifest(project));
	}

	@Test
	public void testNoManifestReturnsNull() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project3")).toFile();
		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertNull(CheckstylePlugin.readMinSdkFromManifest(project));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testOrUnreadableAnswersAsAsked(boolean unreadable) {
		assertEquals(unreadable, CheckstylePlugin.orUnreadable(() -> unreadable));
	}

	/** A Gradle before 8.5 has no {@code BuildFeatures}, so a lookup of it throws. */
	@Test
	public void testOrUnreadableOnAGradleWithoutAnApi() {
		assertNull(CheckstylePlugin.orUnreadable(() -> {
			throw new NoClassDefFoundError("org/gradle/api/configuration/BuildFeatures");
		}));
		assertNull(CheckstylePlugin.orUnreadable(() -> {
			throw new NoSuchMethodError("getIsolatedProjects");
		}));
	}

	/** A Gradle before 8.11 has no {@code ProjectDependency.getPath}, so a call to it throws. */
	@Test
	public void testReadOnAGradleWithoutAnApiIsUnreadable() throws Exception {
		final var root = root();
		final var app = android(module(root, "app"), 21);
		app.getConfigurations().create("implementation");
		app.getDependencies().add(
				"implementation",
				Proxy.newProxyInstance(
						ProjectDependency.class.getClassLoader(),
						new Class<?>[]{ProjectDependency.class},
						(proxy, method, arguments) -> switch (method.getName()) {
							case "equals" -> proxy == arguments[0];
							case "hashCode" -> System.identityHashCode(proxy);
							case "toString" -> "old Gradle dependency";
							default -> throw new NoSuchMethodError(method.getName());
						}
				)
		);
		assertNull(ConsumerMinSdk.read(root));
	}

	@Test
	public void testResolveMinSdkDefaultsToMaxForNonAndroid() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project6")).toFile();
		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertEquals(String.valueOf(Integer.MAX_VALUE), CheckstylePlugin.resolveMinSdk(project));
	}

	@Test
	public void testResolveMinSdkFallsBackToManifest() throws Exception {
		final var projectDir = Files.createDirectory(tempDir.resolve("project5")).toFile();
		final var manifestDir = new File(projectDir, "src/main");
		manifestDir.mkdirs();

		Files.writeString(
				new File(manifestDir, "AndroidManifest.xml").toPath(),
				"<manifest><uses-sdk android:minSdkVersion=\"21\" /></manifest>"
		);

		final var project = ProjectBuilder.builder().withProjectDir(projectDir).build();
		assertEquals("21", CheckstylePlugin.resolveMinSdk(project));
	}

	/** A flavor's code runs at the flavor's minSdk, so the module's is the lowest of its flavors and default config. */
	@Test
	public void testResolveMinSdkTakesTheLowestFlavor() throws Exception {
		final var root = root();
		final var flavored = module(root, "flavored");
		final var flavors =
				Arrays.asList(new FakeDefaultConfig(30), new FakeDefaultConfig(null), new FakeDefaultConfig(24));
		flavored.getExtensions().add("android", new FakeFlavoredAndroid(new FakeDefaultConfig(26), flavors));
		final var higherFlavor = module(root, "higherflavor");
		higherFlavor.getExtensions().add(
				"android", new FakeFlavoredAndroid(new FakeDefaultConfig(21), List.of(new FakeDefaultConfig(26)))
		);
		final var flavorOnly = module(root, "flavoronly");
		flavorOnly.getExtensions().add(
				"android", new FakeFlavoredAndroid(new FakeDefaultConfig(null), List.of(new FakeDefaultConfig(23)))
		);
		assertEquals("24", CheckstylePlugin.resolveMinSdk(flavored));
		assertEquals("21", CheckstylePlugin.resolveMinSdk(higherFlavor));
		assertEquals("23", CheckstylePlugin.resolveMinSdk(flavorOnly));
	}
}