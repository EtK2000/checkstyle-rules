package com.etk2000.checkstyle.gradle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Real multi-module builds where an Android-like module (a fake {@code android} extension, no AGP)
 * depends on plain libraries: each library is checked and fixed at the lowest minSdk of the Android
 * modules reaching it, and a build that cannot read those modules says so once.
 */
public class ConsumerMinSdkTestKitTest {
	/** An Android-like module at minSdk {@code %d}, depending on {@code :core} in its main code. */
	static final String APP_BUILD = """
			class FakeDefaultConfig {
				Integer minSdk
			}

			class FakeAndroid {
				FakeDefaultConfig defaultConfig
			}

			extensions.add('android', new FakeAndroid(defaultConfig: new FakeDefaultConfig(minSdk: %d)))
			configurations {
				implementation
			}
			dependencies {
				implementation project(':core')
			}
			""";
	static final String ISOLATED_PROJECTS = "-Dorg.gradle.unsafe.isolated-projects=true";
	/** A plain library applying the plugin, reporting every violation without failing. */
	static final String LIB_BUILD = """
			plugins {
				id 'java'
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			checkstyle {
				ignoreFailures = true
			}
			""";
	private static final String MANIFEST = "<manifest><uses-sdk android:minSdkVersion=\"%d\"/></manifest>";
	/** A module whose only minSdk is its manifest's, depending on {@code :core} in its main code. */
	private static final String MANIFEST_APP_BUILD = """
			configurations {
				implementation
			}
			dependencies {
				implementation project(':core')
			}
			""";
	private static final String MANIFEST_PATH = "src/main/AndroidManifest.xml";
	/** {@code .remove(0)} on a {@code List}, which the check reports from API 35 and Java 21 only. */
	static final String REMOVER = """
			package demo;

			import java.util.List;

			class Remover {
				static void drop(List<String> list) {
					list.remove(0);
				}
			}
			""";
	static final String REMOVER_PATH = "src/main/java/demo/Remover.java";
	private static final String SETTINGS = "include 'app', 'core', 'tool'\n";

	private static boolean codExplicitReport, codReport, coreReport, coreReportRaised, coreReportReuse, explicitReport,
			explicitReportReuse, ipReport, lateMapReport, lateMinSdkReport, manifestReport, manifestReportRaised,
			toolReport;
	@Nonnull
	private static BuildResult cacheReuse, codExplicit, codRun, consumerRaised, explicitReuse, ipRun, manifestRaised,
			plainRun;
	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static String coreFixed, toolFixed;

	@CheckReturnValue
	@Nonnull
	static BuildResult build(@Nonnull Path project, @Nonnull String... arguments) {
		return GradleRunner.create()
				.withProjectDir(project.toFile())
				.withPluginClasspath(pluginClasspath())
				.withArguments(arguments)
				.forwardOutput()
				.build();
	}

	@BeforeAll
	static void buildConsumers() throws Exception {
		final var multi = multiModule("multi", 21, "");
		plainRun = build(multi, ":core:checkstyleMain", ":tool:checkstyleMain", "--configuration-cache");
		coreReport = reportsRemoveFirst(multi, "core");
		toolReport = reportsRemoveFirst(multi, "tool");
		cacheReuse = build(
				multi, ":core:checkstyleMain", ":tool:checkstyleMain", "--configuration-cache", "--rerun-tasks"
		);
		coreReportReuse = reportsRemoveFirst(multi, "core");
		Files.writeString(multi.resolve("app/build.gradle"), APP_BUILD.formatted(35));
		consumerRaised = build(multi, ":core:checkstyleMain", "--configuration-cache");
		coreReportRaised = reportsRemoveFirst(multi, "core");
		Files.writeString(multi.resolve("app/build.gradle"), APP_BUILD.formatted(21));
		build(multi, ":core:checkstyleFix", ":tool:checkstyleFix");
		coreFixed = Files.readString(multi.resolve("core/" + REMOVER_PATH));
		toolFixed = Files.readString(multi.resolve("tool/" + REMOVER_PATH));

		final var explicit = multiModule(
				"explicit", 21, "tasks.named('checkstyleMain') {\n\tconfigProperties = [minSdk: '35']\n}\n"
		);
		build(explicit, ":core:checkstyleMain", "--configuration-cache");
		explicitReport = reportsRemoveFirst(explicit, "core");
		explicitReuse = build(explicit, ":core:checkstyleMain", "--configuration-cache", "--rerun-tasks");
		explicitReportReuse = reportsRemoveFirst(explicit, "core");

		final var manifest = write(
				dir.resolve("manifest"),
				Map.of(
						"settings.gradle", "include 'app', 'core'\nrootProject.name = 'manifest'\n",
						"app/build.gradle", MANIFEST_APP_BUILD,
						"app/" + MANIFEST_PATH, MANIFEST.formatted(21),
						"core/build.gradle", LIB_BUILD,
						"core/" + REMOVER_PATH, REMOVER
				)
		);
		// file system watching can report the manifest edit after the next build already started
		build(manifest, ":core:checkstyleMain", "--configuration-cache", "--no-watch-fs");
		manifestReport = reportsRemoveFirst(manifest, "core");
		Files.writeString(manifest.resolve("app/" + MANIFEST_PATH), MANIFEST.formatted(35));
		manifestRaised = build(manifest, ":core:checkstyleMain", "--configuration-cache", "--no-watch-fs");
		manifestReportRaised = reportsRemoveFirst(manifest, "core");

		final var lateMinSdk = multiModule(
				"late-minsdk", 21, "afterEvaluate {\n\tcheckstyle.configProperties.minSdk = '35'\n}\n"
		);
		build(lateMinSdk, ":core:checkstyleMain");
		lateMinSdkReport = reportsRemoveFirst(lateMinSdk, "core");
		final var lateMap =
				multiModule("late-map", 21, "afterEvaluate {\n\tcheckstyle.configProperties = [foo: 'x']\n}\n");
		build(lateMap, ":core:checkstyleMain");
		lateMapReport = reportsRemoveFirst(lateMap, "core");

		final var cod = multiModule("cod", 21, "");
		codRun = build(cod, ":core:checkstyleMain", ":tool:checkstyleMain", "--configure-on-demand");
		codReport = reportsRemoveFirst(cod, "core");
		final var codExplicitProject =
				multiModule("cod-explicit", 21, "afterEvaluate {\n\tcheckstyle.configProperties.minSdk = '21'\n}\n");
		codExplicit = build(codExplicitProject, ":core:checkstyleMain", "--configure-on-demand");
		codExplicitReport = reportsRemoveFirst(codExplicitProject, "core");
		final var ip = multiModule("ip", 21, "");
		ipRun = build(ip, ":core:checkstyleMain", ISOLATED_PROJECTS);
		ipReport = reportsRemoveFirst(ip, "core");
	}

	@CheckReturnValue
	@Nonnull
	private static Path multiModule(@Nonnull String name, int appMinSdk, @Nonnull String coreExtra) throws Exception {
		return multiModule(dir, name, appMinSdk, coreExtra);
	}

	/**
	 * {@link #SETTINGS}' modules under {@code parent}: {@code app} at {@code appMinSdk} on {@code core},
	 * and {@code tool} nothing depends on.
	 */
	@CheckReturnValue
	@Nonnull
	static Path multiModule(
			@Nonnull Path parent, @Nonnull String name, int appMinSdk, @Nonnull String coreExtra
	) throws Exception {
		return write(
				parent.resolve(name),
				Map.of(
						"settings.gradle", SETTINGS + "rootProject.name = '" + name + "'\n",
						"app/build.gradle", APP_BUILD.formatted(appMinSdk),
						"core/build.gradle", LIB_BUILD + coreExtra,
						"core/" + REMOVER_PATH, REMOVER,
						"tool/build.gradle", LIB_BUILD,
						"tool/" + REMOVER_PATH, REMOVER
				)
		);
	}

	/** How many times {@code output} holds {@link CheckstylePlugin#CONSUMER_MIN_SDK_UNREADABLE}. */
	@CheckReturnValue
	static int occurrences(@Nonnull String output) {
		return output.split(Pattern.quote(CheckstylePlugin.CONSUMER_MIN_SDK_UNREADABLE), -1).length - 1;
	}

	/** The plugin jar and the annotations its classes carry, as a TestKit build injects them. */
	@CheckReturnValue
	@Nonnull
	static List<File> pluginClasspath() {
		return List.of(
				new File(System.getProperty("pluginJar")),
				new File(Nonnull.class.getProtectionDomain().getCodeSource().getLocation().getPath())
		);
	}

	/** Whether {@code module}'s main report suggests {@code removeFirst()}, which needs API 35. */
	@CheckReturnValue
	static boolean reportsRemoveFirst(@Nonnull Path project, @Nonnull String module) throws Exception {
		return Files.readString(project.resolve(module + "/build/reports/checkstyle/main.xml")).contains("removeFirst");
	}

	/** {@code project} holding {@code files}, each a path relative to it mapped to its content. */
	@CheckReturnValue
	@Nonnull
	static Path write(@Nonnull Path project, @Nonnull Map<String, String> files) throws Exception {
		for (var file : files.entrySet()) {
			final var path = project.resolve(file.getKey());
			Files.createDirectories(path.getParent());
			Files.writeString(path, file.getValue());
		}
		return project;
	}

	@Test
	public void testConfigurationCacheReuseKeepsTheDerivedMinSdk() {
		assertTrue(cacheReuse.getOutput().contains("Reusing configuration cache."), cacheReuse.getOutput());
		assertFalse(coreReportReuse);
	}

	@Test
	public void testConfigureOnDemandWarnsOnceAndChecksWithoutALimit() {
		assertEquals(1, occurrences(codRun.getOutput()), codRun.getOutput());
		assertTrue(codReport);
	}

	@Test
	public void testConfigureOnDemandWithAnExplicitMinSdkStaysQuiet() {
		assertEquals(0, occurrences(codExplicit.getOutput()), codExplicit.getOutput());
		assertFalse(codExplicitReport);
	}

	@Test
	public void testConsumerMinSdkChangeRerunsTheLibrary() {
		assertEquals(
				TaskOutcome.SUCCESS,
				consumerRaised.task(":core:checkstyleMain").getOutcome(),
				consumerRaised.getOutput()
		);
		assertTrue(coreReportRaised);
		assertFalse(consumerRaised.getOutput().contains("Reusing configuration cache."), consumerRaised.getOutput());
	}

	@Test
	public void testDerivedMinSdkGatesTheCheck() {
		assertFalse(coreReport);
		assertTrue(toolReport);
	}

	@Test
	public void testDerivedMinSdkGatesTheFix() {
		assertEquals(REMOVER.stripTrailing(), coreFixed);
		assertEquals(REMOVER.stripTrailing().replace("list.remove(0)", "list.removeFirst()"), toolFixed);
	}

	@Test
	public void testExplicitTaskMinSdkReplacesTheDerivedOne() {
		assertTrue(explicitReport);
	}

	@Test
	public void testExplicitTaskMinSdkSurvivesConfigurationCacheReuse() {
		assertTrue(explicitReuse.getOutput().contains("Reusing configuration cache."), explicitReuse.getOutput());
		assertTrue(explicitReportReuse);
	}

	@Test
	public void testIsolatedProjectsWarnsOnceAndChecksWithoutALimit() {
		assertEquals(1, occurrences(ipRun.getOutput()), ipRun.getOutput());
		assertTrue(ipReport);
	}

	/** A script replacing the plugin's map with one holding no minSdk gets the derived one filled in. */
	@Test
	public void testLateMapWithoutMinSdkKeepsTheDerivedOne() {
		assertFalse(lateMapReport);
	}

	/** A minSdk a script sets in the plugin's map after the plugin filled it in is an explicit one. */
	@Test
	public void testLateScriptMinSdkReplacesTheDerivedOne() {
		assertTrue(lateMinSdkReport);
	}

	@Test
	public void testManifestMinSdkChangeInvalidatesTheConfigurationCache() {
		assertFalse(manifestReport);
		assertFalse(manifestRaised.getOutput().contains("Reusing configuration cache."), manifestRaised.getOutput());
		assertTrue(manifestReportRaised);
	}

	@Test
	public void testNeitherModeLogsNoWarning() {
		assertEquals(0, occurrences(plainRun.getOutput()), plainRun.getOutput());
	}
}