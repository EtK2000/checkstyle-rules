package com.etk2000.checkstyle.gradle;

import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.APP_BUILD;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.ISOLATED_PROJECTS;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.LIB_BUILD;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.build;
import static com.etk2000.checkstyle.gradle.ConsumerMinSdkTestKitTest.multiModule;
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
 * Real builds compiling a library at Java 17: the checks and fixes offer nothing newer, alone, beside
 * an Android consumer's minSdk, under Isolated Projects and across configuration-cache reuse.
 */
public class JavaReleaseTestKitTest {
	/** {@code String.format}, which {@code formatted} replaces from Java 15 and API 34. */
	private static final String FORMATTER = """
			package demo;

			class Formatter {
				static String greet(String name, int age) {
					return String.format("Hello %s, age %d", name, age);
				}
			}""";
	private static final String FORMATTER_PATH = "src/main/java/demo/Formatter.java";
	private static final String RELEASE_17 = "java {\n\tsourceCompatibility = JavaVersion.VERSION_17\n}\n";

	private static boolean ipReport, lateReleaseReport, reuseReport;
	@Nonnull
	private static BuildResult reuse;
	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static String soloFixed, tsdfFixed;

	@BeforeAll
	static void buildAtJava17() throws Exception {
		final var ip = multiModule(dir, "ip", 21, RELEASE_17);
		build(ip, ":core:checkstyleMain", ISOLATED_PROJECTS);
		ipReport = reportsRemoveFirst(ip, "core");

		final var cache = multiModule(dir, "cache", 35, RELEASE_17);
		build(cache, ":core:checkstyleMain", "--configuration-cache");
		reuse = build(cache, ":core:checkstyleMain", "--configuration-cache", "--rerun-tasks");
		reuseReport = reportsRemoveFirst(cache, "core");
		final var lateRelease = multiModule(
				dir, "late-release", 35, "tasks.withType(JavaCompile).configureEach {\n\toptions.release = 17\n}\n"
		);
		build(lateRelease, ":core:checkstyleMain", "--configuration-cache");
		lateReleaseReport = reportsRemoveFirst(lateRelease, "core");

		final var dexmith = write(
				dir.resolve("dexmith"),
				Map.of(
						"settings.gradle", "include 'app', 'core', 'solo', 'tsdf'\nrootProject.name = 'dexmith'\n",
						"app/build.gradle", APP_BUILD.formatted(21),
						"core/build.gradle", LIB_BUILD + "dependencies {\n\timplementation project(':tsdf')\n}\n",
						"solo/build.gradle", LIB_BUILD + RELEASE_17,
						"solo/" + FORMATTER_PATH, FORMATTER,
						"tsdf/build.gradle", LIB_BUILD + RELEASE_17,
						"tsdf/" + FORMATTER_PATH, FORMATTER
				)
		);
		build(dexmith, ":solo:checkstyleFix", ":tsdf:checkstyleFix");
		soloFixed = Files.readString(dexmith.resolve("solo/" + FORMATTER_PATH));
		tsdfFixed = Files.readString(dexmith.resolve("tsdf/" + FORMATTER_PATH));
	}

	@Test
	public void testIsolatedProjectsStillAppliesTheJavaRelease() {
		assertFalse(ipReport);
	}

	/** A release set on the compile task by a lazy rule is read once the task is realized. */
	@Test
	public void testJavaReleaseFromALazyRuleUnderTheConfigurationCache() {
		assertFalse(lateReleaseReport);
	}

	@Test
	public void testJavaReleaseSurvivesConfigurationCacheReuse() {
		assertTrue(reuse.getOutput().contains("Reusing configuration cache."), reuse.getOutput());
		assertFalse(reuseReport);
	}

	/** {@code tsdf} sits under {@code core}, which an app at minSdk 21 depends on; {@code solo} under nothing. */
	@Test
	public void testTransitiveConsumerMinSdkGatesTheFixAtJava17() {
		assertEquals(FORMATTER, tsdfFixed);
		assertEquals(
				FORMATTER.replace("String.format(\"Hello %s, age %d\", ", "\"Hello %s, age %d\".formatted("), soloFixed
		);
	}
}