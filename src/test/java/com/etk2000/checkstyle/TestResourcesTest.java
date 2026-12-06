package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

public class TestResourcesTest {
	private static final String PARTS_TOPIC = "markermatcher/parts";

	@TempDir
	Path tempDir;

	@Test
	public void testCaseNamesThrowsForUnknownTopic() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.caseNames("nonexistent_topic_xyz")
		);
		assertTrue(ex.getMessage().contains("nonexistent_topic_xyz"));
	}

	@Test
	public void testCopyScenarioCopiesBytesVerbatim() throws Exception {
		final var source = Files.createDirectory(tempDir.resolve("source"));
		final var bomCrlf = "﻿class A {\r\n}\r\n".getBytes(StandardCharsets.UTF_8);
		final var noNewline = "class B {}".getBytes(StandardCharsets.UTF_8);
		Files.write(source.resolve("A.java"), bomCrlf);
		Files.write(source.resolve("B.java"), noNewline);
		final var written = TestResources.copyScenario(source, tempDir.resolve("target"));
		assertEquals(List.of(tempDir.resolve("target/A.java"), tempDir.resolve("target/B.java")), written);
		assertEquals(-1, Files.mismatch(source.resolve("A.java"), written.get(0)));
		assertEquals(-1, Files.mismatch(source.resolve("B.java"), written.get(1)));
	}

	@Test
	public void testCopyScenarioCopiesNestedAndNonJavaFilesInPathOrder() throws Exception {
		final var source = Files.createDirectory(tempDir.resolve("source"));
		Files.createDirectory(source.resolve("sub"));
		Files.writeString(source.resolve("sub/C.java"), "class C {}");
		Files.writeString(source.resolve("B.txt"), "not java");
		Files.writeString(source.resolve("A.java"), "class A {}");
		final var target = tempDir.resolve("target");
		assertEquals(
				List.of(target.resolve("A.java"), target.resolve("B.txt"), target.resolve("sub/C.java")),
				TestResources.copyScenario(source, target)
		);
		assertEquals("class C {}", Files.readString(target.resolve("sub/C.java")));
	}

	@Test
	public void testCopyScenarioEmptyDirectoryThrows() throws Exception {
		final var source = Files.createDirectory(tempDir.resolve("source"));
		final var ex = assertThrows(IllegalStateException.class, () -> TestResources.copyScenario(source, tempDir.resolve("target")));
		assertTrue(ex.getMessage().contains("holds no files"), ex.getMessage());
	}

	@Test
	public void testCopyScenarioFileSourceThrows() throws Exception {
		final var source = Files.writeString(tempDir.resolve("A.java"), "class A {}");
		final var ex = assertThrows(IllegalStateException.class, () -> TestResources.copyScenario(source, tempDir.resolve("target")));
		assertTrue(ex.getMessage().contains("not a directory"), ex.getMessage());
	}

	@Test
	public void testCopyScenarioRefusesToOverwriteAFile() throws Exception {
		final var source = Files.createDirectory(tempDir.resolve("source"));
		Files.writeString(source.resolve("A.java"), "class A {}");
		final var target = Files.createDirectory(tempDir.resolve("target"));
		Files.writeString(target.resolve("A.java"), "class Old {}");
		assertThrows(FileAlreadyExistsException.class, () -> TestResources.copyScenario(source, target));
		assertEquals("class Old {}", Files.readString(target.resolve("A.java")));
	}

	@Test
	public void testFindOrphanOutputCasesDetectsOrphan() {
		assertEquals(
				List.of("only_in_output"),
				TestResources.findOrphanOutputCases(
						Map.of("shared", List.of()),
						Map.of("shared", List.of(), "only_in_output", List.of())
				)
		);
	}

	@Test
	public void testFindOrphanOutputCasesEmptyWhenInputsCoverOutputs() {
		assertTrue(TestResources.findOrphanOutputCases(
				Map.of("a", List.of(), "b", List.of()),
				Map.of("a", List.of())
		).isEmpty());
	}

	@Test
	public void testFindOrphanOutputCasesReportsAllWhenInputsEmpty() {
		final var orphans = TestResources.findOrphanOutputCases(
				Map.of(),
				Map.of("a", List.of(), "b", List.of())
		);
		assertEquals(2, orphans.size());
		assertTrue(orphans.contains("a"));
		assertTrue(orphans.contains("b"));
	}

	@Test
	public void testFixtureGroupListsTheBaseThenItsPartsInNameOrder() throws Exception {
		for (var name : List.of("cases.part-b.in.java", "cases.in.java", "cases.part-a.in.java"))
			Files.writeString(tempDir.resolve(name), "");
		assertEquals(
				List.of("cases.in.java", "cases.part-a.in.java", "cases.part-b.in.java"),
				TestResources.fixtureGroup(tempDir, "cases", "in")
		);
	}

	@Test
	public void testFixtureGroupOfAKeyListsOnlyThatKeysFiles() throws Exception {
		for (var name : List.of("cases.in.java", "cases.part-a.in.java", "cases.keyed.in.java", "cases.keyed.part-a.in.java", "cases.other.part-a.in.java"))
			Files.writeString(tempDir.resolve(name), "");
		assertEquals(List.of("cases.keyed.in.java", "cases.keyed.part-a.in.java"), TestResources.fixtureGroup(tempDir, "cases.keyed", "in"));
	}

	@Test
	public void testFixtureGroupOfAMissingTopicIsEmpty() throws Exception {
		assertEquals(List.of(), TestResources.fixtureGroup("nonexistent_topic_xyz", "cases", "in"));
	}

	@Test
	public void testFixtureGroupOfAnEmptyDirectoryIsEmpty() throws Exception {
		assertEquals(List.of(), TestResources.fixtureGroup(tempDir, "cases", "in"));
	}

	@Test
	public void testFixtureGroupOfTheSyntheticSplitTopicListsEveryPart() throws Exception {
		assertEquals(List.of("cases.part-alpha.in.java", "cases.part-beta.in.java"), TestResources.fixtureGroup(PARTS_TOPIC, "cases", "in"));
		assertEquals(List.of("cases.part-alpha.clean.java", "cases.part-beta.clean.java"), TestResources.fixtureGroup(PARTS_TOPIC, "cases", "clean"));
		assertEquals(List.of("cases.keyed.part-gamma.in.java"), TestResources.fixtureGroup(PARTS_TOPIC, "cases.keyed", "in"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"cases.keyed.part-a.in.java",
			"cases.minSdk-34.in.java",
			"cases.part-.in.java",
			"cases.part-Upper.in.java",
			"cases.part-a.in.java.bak",
			"cases.part-a.out.java",
			"cases.part-a_b.in.java",
			"cases.partx.in.java",
			"fragments.part-a.in.java"
	})
	public void testFixtureGroupSkipsANameOutsideTheRule(@Nonnull String name) throws Exception {
		Files.writeString(tempDir.resolve(name), "");
		assertEquals(List.of(), TestResources.fixtureGroup(tempDir, "cases", "in"));
	}

	@Test
	public void testFixtureGroupWithoutABaseListsOnlyTheParts() throws Exception {
		for (var name : List.of("cases.in.java", "cases.part-a.clean.java", "cases.part-a.in.java"))
			Files.writeString(tempDir.resolve(name), "");
		assertEquals(List.of("cases.part-a.clean.java"), TestResources.fixtureGroup(tempDir, "cases", "clean"));
	}

	@CsvSource({
			"cases.in.java, '', ''",
			"cases.keyed.in.java, keyed, keyed",
			"cases.keyed.part-a.in.java, keyed.part-a, keyed",
			"cases.minSdk-35.staticimportbindings.in.java, minSdk-35.staticimportbindings, minSdk-35.staticimportbindings",
			"cases.out.java, '', ''",
			"cases.part-.in.java, part-, part-",
			"cases.part-A.in.java, part-A, part-A",
			"cases.part-a.in.java, part-a, ''",
			"cases.part-a.keyed.in.java, part-a.keyed, part-a.keyed",
			"cases.partx.in.java, partx, partx",
			"fragments.in.java, '', ''"
	})
	@ParameterizedTest
	public void testInputMiddleAndVariantSplitThePartFromTheKey(@Nonnull String fileName, @Nonnull String middle, @Nonnull String variant) {
		assertEquals(middle, TestResources.inputMiddle(fileName));
		assertEquals(variant, TestResources.inputVariant(fileName));
	}

	@CsvSource({
			"cases.clean.java, false",
			"cases.in.java, true",
			"cases.keyed.in.java, true",
			"cases.keyed.part-loop.in.java, true",
			"cases.part-loop.clean.java, false",
			"cases.part-loop.in.java, true",
			"cases.part-loop.out.java, false",
			"fragments.in.java, false"
	})
	@ParameterizedTest
	public void testIsViolationFileAcceptsEveryInputAPartIncluded(@Nonnull String fileName, boolean expected) {
		assertEquals(expected, TestResources.isViolationFile(Path.of(fileName)));
	}

	@Test
	public void testLoadCaseSliceKeyedPartReadsItsOwnMinSdkOutput() throws Exception {
		final var gatedOff = TestResources.loadCaseSlice(PARTS_TOPIC, "gamma_objects_is_null", "minSdk-18.keyed");
		assertTrue(gatedOff.fixedLines().stream().anyMatch(line -> line.contains("= Objects.isNull(x);")), gatedOff.fixedLines()::toString);
		final var base = TestResources.loadCaseSlice(PARTS_TOPIC, "gamma_objects_is_null", "keyed");
		assertTrue(base.fixedLines().stream().anyMatch(line -> line.contains("= isNull(x);")), base.fixedLines()::toString);
	}

	@Test
	public void testLoadCaseSlicePartReadsItsOwnMinSdkOutput() throws Exception {
		final var gatedOff = TestResources.loadCaseSlice(PARTS_TOPIC, "beta_predicate_not", "minSdk-32");
		assertTrue(gatedOff.fixedLines().stream().anyMatch(line -> line.contains("filter(Predicate.not(")), gatedOff.fixedLines()::toString);
		final var noVariantFile = TestResources.loadCaseSlice(PARTS_TOPIC, "beta_predicate_not", "minSdk-33");
		assertTrue(noVariantFile.fixedLines().stream().anyMatch(line -> line.contains("filter(not(")), noVariantFile.fixedLines()::toString);
	}

	@Test
	public void testLoadCaseSlicePartWithoutAVariantReadsItsOwnOutput() throws Exception {
		final var slice = TestResources.loadCaseSlice(PARTS_TOPIC, "alpha_objects_require_non_null");
		assertTrue(slice.fixedLines().stream().anyMatch(line -> line.contains("= requireNonNull(x);")), slice.fixedLines()::toString);
	}

	@Test
	public void testLoadCaseSliceVariantEmptyUsesBaseOutput() throws Exception {
		final var slice = TestResources.loadCaseSlice("preferstandardcharsets", "builtin_functions", "");
		assertTrue(
				slice.fixedLines().stream().anyMatch(l -> l.contains("StandardCharsets.UTF_8")),
				"empty variant suffix should resolve to cases.out.java (minSdk>=19 content)"
		);
	}

	@Test
	public void testLoadCaseSliceVariantExistsPrefersVariant() throws Exception {
		final var slice = TestResources.loadCaseSlice("preferstandardcharsets", "builtin_functions", "minSdk-18");
		assertTrue(
				slice.fixedLines().stream().noneMatch(l -> l.contains("StandardCharsets.UTF_8")),
				"minSdk-18 variant (check gated off) should NOT have StandardCharsets.UTF_8"
		);
		assertTrue(
				slice.fixedLines().stream().anyMatch(l -> l.contains("\"UTF-8\"")),
				"minSdk-18 variant should retain raw \"UTF-8\" literals"
		);
	}

	@Test
	public void testLoadCaseSliceVariantMissingFallsBackToBase() throws Exception {
		final var slice = TestResources.loadCaseSlice("preferstandardcharsets", "builtin_functions", "minSdk-99");
		assertTrue(slice.fixedLines().stream().anyMatch(l -> l.contains("StandardCharsets.UTF_8")));
	}

	@Test
	public void testTranslateDirectivesBareFqcnWithTrailingCommentThrows() {
		final var input = List.of("// imports: java.util.List // note", "body");
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(input)
		);
		assertTrue(ex.getMessage().contains("carries a comment"), "unexpected message: " + ex.getMessage());
		assertTrue(
				ex.getMessage().contains("// imports: import java.util.List // note"),
				"message must show the verbatim form to use: " + ex.getMessage()
		);
	}

	@Test
	public void testTranslateDirectivesEmitsCanonicalImportLine() {
		assertEquals(
				List.of("import java.util.List;", "import static foo.Bar.X;", "body"),
				TestResources.translateDirectives(List.of(
						"\t// imports: java.util.List",
						"// imports:   static foo.Bar.X  ",
						"body"
				))
		);
	}

	@Test
	public void testTranslateDirectivesEmptyFqcnNoTrailingSpaceThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(List.of("// imports:"))
		);
		assertTrue(ex.getMessage().contains("empty FQCN"));
	}

	@Test
	public void testTranslateDirectivesEmptyFqcnThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(List.of("// imports: "))
		);
		assertTrue(ex.getMessage().contains("empty FQCN"));
	}

	@Test
	public void testTranslateDirectivesEmptyPackageThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(List.of("// package: "))
		);
		assertTrue(ex.getMessage().contains("empty package name"));
	}

	@Test
	public void testTranslateDirectivesMalformedPackageThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(List.of("// package:x"))
		);
		assertTrue(ex.getMessage().contains("malformed directive"));
	}

	@Test
	public void testTranslateDirectivesMissingSpaceAfterColonThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> TestResources.translateDirectives(List.of("// imports:java.util.List"))
		);
		assertTrue(ex.getMessage().contains("malformed directive"));
	}

	@Test
	public void testTranslateDirectivesPackageDirectiveEmitsPackageLine() {
		assertEquals(
				List.of("package x;", "import foo.Foo;", "body"),
				TestResources.translateDirectives(List.of(
						"\t// package: x",
						"// imports: foo.Foo",
						"body"
				))
		);
	}

	@Test
	public void testTranslateDirectivesVerbatimImportLineWithComment() {
		assertEquals(
				List.of("import foo.Foo; // historical note", "/* legacy */ import foo.Foo;", "body"),
				TestResources.translateDirectives(List.of(
						"// imports: import foo.Foo; // historical note",
						"// imports: /* legacy */ import foo.Foo;",
						"body"
				))
		);
	}

	@Test
	public void testWriteScenarioMissingScenarioThrows() {
		final var ex = assertThrows(IllegalStateException.class, () -> TestResources.writeScenario("nofix", "no_such_scenario", tempDir));
		assertTrue(ex.getMessage().contains("nofix/no_such_scenario"), ex.getMessage());
	}

	@Test
	public void testWriteScenarioWritesTheResourceTree() throws Exception {
		final var written = TestResources.writeScenario("nofix", "collect_java_files_recursive", tempDir);
		assertEquals(List.of(tempDir.resolve("A.java"), tempDir.resolve("sub/B.java")), written);
		assertEquals(List.of("class A {}", "class B {}"), List.of(Files.readString(written.get(0)), Files.readString(written.get(1))));
	}
}