package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferImportCheck;
import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

/**
 * Direct {@code fix()} tests for {@code PreferImportFixer} paths the
 * {@code StandardCheckTests} pipeline cannot drive.
 */
public class PreferImportFixerTest {
	private static final String TOPIC = "preferimport";

	private final PreferImportFixer fixer = new PreferImportFixer();

	/**
	 * Writes the {@code preferimport} scenario {@code scenario} into {@code dir}, pins that its
	 * {@code Main.java} resolves {@code simpleName} to {@code expectedFqn} as a same-package sibling,
	 * and fixes the one site PreferImportCheck reports there.
	 */
	@Nonnull
	private FixAttempt fixScenario(
			@Nonnull Path dir,
			@Nonnull String scenario,
			@Nonnull String simpleName,
			@Nonnull String expectedFqn
	) throws Exception {
		TestResources.writeScenario(TOPIC, scenario, dir);
		final var mainFile = dir.resolve("Main.java");
		final var lines = FixerTestUtil.readSourceLines(mainFile);
		final var resolution = FqnResolver.resolve(lines, FqnResolver.computeLineMasks(lines).maskedLines(), simpleName, mainFile.toString());
		assertEquals(expectedFqn, resolution.fqn());
		assertEquals(FqnResolver.ResolutionSource.SAME_PACKAGE_SIBLING, resolution.source());
		final var events = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, mainFile.toFile());
		assertEquals(1, events.size());
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		FixContext.setFilePath(mainFile.toString());
		try {
			return fixer.fix(new ArrayList<>(lines), lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	@Test
	public void testDefaultPackageSiblingCollisionSkips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(SkipResult.class, fixScenario(dir, "default_package_sibling_collision", "Sibling", "Sibling"));
		assertEquals(SkipMessages.IMPORT_SKIP_NAME_COLLISION, result.reason());
	}

	@Test
	public void testSamePackageSiblingCollisionSkips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(SkipResult.class, fixScenario(dir, "same_package_sibling_collision", "Sibling", "com.example.Sibling"));
		assertEquals(SkipMessages.IMPORT_SKIP_NAME_COLLISION, result.reason());
	}

	@Test
	public void testSamePackageSiblingOutranksOnDemandStaticImport(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(FixResult.class, fixScenario(dir, "static_import_entry_on_demand", "Entry", "com.example.Entry"));
		assertEquals(List.of("\tEntry field;"), result.replacement());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testSamePackageSiblingOutranksUnreadableOnDemandStaticImport(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(FixResult.class, fixScenario(dir, "static_import_entry_on_demand_unknown", "Entry", "com.example.Entry"));
		assertEquals(List.of("\tEntry field;"), result.replacement());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testSamePackageSiblingSingleStaticImportOfTheNameSkips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(SkipResult.class, fixScenario(dir, "static_import_entry_single", "Entry", "com.example.Entry"));
		assertEquals(SkipMessages.IMPORT_SKIP_STATIC_IMPORT_MEMBER_TYPE, result.reason());
	}

	@Test
	public void testSamePackageSiblingStrips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(FixResult.class, fixScenario(dir, "same_package_sibling", "Sibling", "com.example.Sibling"));
		assertEquals(List.of("\tSibling field;"), result.replacement());
		assertTrue(result.importsToAdd().isEmpty(), "same-package strip must not add an import");
	}

	@Test
	public void testSamePackageSiblingUnreadableSingleStaticImportSkips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(SkipResult.class, fixScenario(dir, "static_import_entry_single_unknown", "Entry", "com.example.Entry"));
		assertEquals(SkipMessages.IMPORT_SKIP_STATIC_IMPORT_MEMBER_TYPE_UNKNOWN, result.reason());
	}

	@Test
	public void testTextBlockMaskResetsAfterClose() throws Exception {
		final var lines = TestResources.readResourceLines("/com/etk2000/checkstyle/inputs/" + TOPIC + "/cases.part-misc.clean.java");
		final var mask = FqnResolver.computeLineMasks(lines).inTextBlock();
		var opener = -1;
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).stripTrailing().endsWith("\"\"\"")) {
				opener = i;
				break;
			}
		}
		assertNotEquals(-1, opener, "text-block opener not found in cases.part-misc.clean.java");
		assertFalse(mask[opener], "text-block opener line begins outside the block");
		assertTrue(mask[opener + 1], "body line begins inside the text block");
		assertTrue(mask[opener + 2], "closing line begins inside the text block");
		assertFalse(mask[opener + 3], "line after the closing triple-quote must not stay masked");
	}
}