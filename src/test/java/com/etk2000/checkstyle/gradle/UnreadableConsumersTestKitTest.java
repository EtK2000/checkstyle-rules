package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.ISOLATED_PROJECTS;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.LIB_BUILD;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.REMOVER;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.REMOVER_PATH;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.multiModule;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.occurrences;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.reportsRemoveFirst;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.write;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gradle.testkit.runner.BuildResult;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import javax.annotation.Nonnull;

/**
 * Builds where the plugin cannot read which Android modules depend on a library: Isolated Projects,
 * configure-on-demand leaving a module unconfigured, and a build included in another. A module with
 * a limit of its own keeps it quietly, and a task running without one warns once.
 */
public class UnreadableConsumersTestKitTest {
	/** An Android-like module applying the plugin, at minSdk 21 and source level 21. */
	private static final String ANDROID_APP_BUILD = """
			plugins {
				id 'com.etk2000.checkstyle'
			}

			repositories {
				mavenCentral()
			}

			class FakeCompileOptions {
				JavaVersion sourceCompatibility
			}

			class FakeDefaultConfig {
				Integer minSdk
			}

			class FakeAndroid {
				FakeCompileOptions compileOptions
				FakeDefaultConfig defaultConfig
			}

			extensions.add('android', new FakeAndroid(
					compileOptions: new FakeCompileOptions(sourceCompatibility: JavaVersion.VERSION_21),
					defaultConfig: new FakeDefaultConfig(minSdk: 21)
			))
			checkstyle {
				ignoreFailures = true
			}
			""";
	private static final String TASK_MIN_SDK = """
			tasks.named('checkstyleMain') {
				configProperties = [minSdk: '26']
			}
			""";

	private static boolean androidReport, codAllReport, codTaskReport, compositeReport, ipTaskReport;
	@Nonnull
	private static BuildResult androidRun, codAll, codFix, codTask, composite, ipTask;
	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static String codFixed;

	@BeforeAll
	static void buildUnreadable() throws Exception {
		final var android = write(
				dir.resolve("android"),
				Map.of(
						"settings.gradle", "include 'app', 'core'\nrootProject.name = 'android'\n",
						"app/build.gradle", ANDROID_APP_BUILD,
						"app/" + REMOVER_PATH, REMOVER,
						"core/build.gradle", LIB_BUILD
				)
		);
		androidRun = build(android, ":app:checkstyleMain", "--configure-on-demand");
		androidReport = reportsRemoveFirst(android, "app");

		final var ipTaskProject = multiModule(dir, "ip-task", 21, TASK_MIN_SDK);
		ipTask = build(ipTaskProject, ":core:checkstyleMain", ISOLATED_PROJECTS);
		ipTaskReport = reportsRemoveFirst(ipTaskProject, "core");
		final var codTaskProject = multiModule(dir, "cod-task", 21, TASK_MIN_SDK);
		codTask = build(codTaskProject, ":core:checkstyleMain", "--configure-on-demand");
		codTaskReport = reportsRemoveFirst(codTaskProject, "core");

		final var codFixProject = multiModule(dir, "cod-fix", 21, "");
		codFix = build(codFixProject, ":core:checkstyleFix", "--configure-on-demand");
		codFixed = Files.readString(codFixProject.resolve("core/" + REMOVER_PATH));
		final var codAllProject = multiModule(dir, "cod-all", 21, "");
		codAll = build(codAllProject, ":core:checkstyleMain", ":app:help", ":tool:help", "--configure-on-demand");
		codAllReport = reportsRemoveFirst(codAllProject, "core");

		final var compositeProject = write(
				dir.resolve("composite"),
				Map.of(
						"settings.gradle", "rootProject.name = 'composite'\nincludeBuild 'lib'\n",
						"lib/settings.gradle", "rootProject.name = 'lib'\ninclude 'core'\n",
						"lib/core/build.gradle", LIB_BUILD,
						"lib/core/" + REMOVER_PATH, REMOVER
				)
		);
		composite = build(compositeProject, ":lib:core:checkstyleMain");
		compositeReport = reportsRemoveFirst(compositeProject.resolve("lib"), "core");
	}

	@Test
	public void testAndroidModuleKeepsItsOwnMinSdkQuietly() {
		assertEquals(0, occurrences(androidRun.getOutput()), androidRun.getOutput());
		assertFalse(androidReport);
	}

	/** Once every module is configured, configure-on-demand hides nothing. */
	@Test
	public void testConfigureOnDemandConfiguringEveryModuleReadsTheConsumers() {
		assertEquals(0, occurrences(codAll.getOutput()), codAll.getOutput());
		assertFalse(codAllReport);
	}

	@Test
	public void testConfigureOnDemandFixWarnsOnceAndFixesWithoutALimit() {
		assertEquals(1, occurrences(codFix.getOutput()), codFix.getOutput());
		assertEquals(REMOVER.stripTrailing().replace("list.remove(0)", "list.removeFirst()"), codFixed);
	}

	@Test
	public void testConfigureOnDemandTaskMinSdkStaysQuiet() {
		assertEquals(0, occurrences(codTask.getOutput()), codTask.getOutput());
		assertFalse(codTaskReport);
	}

	@Test
	public void testIncludedBuildWarnsOnceAndChecksWithoutALimit() {
		assertEquals(1, occurrences(composite.getOutput()), composite.getOutput());
		assertTrue(compositeReport);
	}

	@Test
	public void testIsolatedProjectsTaskMinSdkStaysQuiet() {
		assertEquals(0, occurrences(ipTask.getOutput()), ipTask.getOutput());
		assertFalse(ipTaskReport);
	}
}