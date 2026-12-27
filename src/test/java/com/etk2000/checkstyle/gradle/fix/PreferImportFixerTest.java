package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.PreferImportCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

/**
 * Direct {@code fix()} tests for {@code PreferImportFixer} paths the
 * {@code StandardCheckTests} pipeline cannot drive.
 */
public class PreferImportFixerTest {
	private static final String TOPIC = "preferimport";

	/** {@code attempt} replaces lines {@code startLine}-{@code endLine} with {@code replacement} alone and asks for {@code imports}. */
	private static void assertFixResult(
			@Nonnull FixAttempt attempt,
			@Nonnull String replacement,
			int startLine,
			int endLine,
			@Nonnull Set<String> imports
	) {
		final var result = assertInstanceOf(FixResult.class, attempt);
		assertEquals(List.of(replacement), result.replacement());
		assertEquals(startLine, result.startLine());
		assertEquals(endLine, result.endLine());
		assertEquals(imports, result.importsToAdd());
	}

	/** Applies {@code attempt} to {@code lines}, as the pass splices a fix in. */
	private static void splice(@Nonnull List<String> lines, @Nonnull FixAttempt attempt) {
		final var result = assertInstanceOf(FixResult.class, attempt);
		final var span = lines.subList(result.startLine(), result.endLine() + 1);
		span.clear();
		span.addAll(result.replacement());
	}

	private final PreferImportFixer fixer = new PreferImportFixer();

	/** The one site of {@code scenario}, on line 7 beside its own import written across lines 3-4, strips to {@code replacement}, the import already there. */
	private void assertWrappedImportStrips(
			@Nonnull Path dir, @Nonnull String scenario, @Nonnull String replacement
	) throws Exception {
		TestResources.writeScenario(TOPIC, scenario, dir);
		assertFixResult(fixFile(dir.resolve("Main.java")), replacement, 6, 6, Set.of());
	}

	/** Fixes the one event the check reports in {@code file}, with {@code file} as the file being fixed. */
	@Nonnull
	private FixAttempt fixFile(@Nonnull Path file) throws Exception {
		final var lines = FixerTestUtil.readSourceLines(file);
		final var events = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, file.toFile());
		assertEquals(1, events.size());
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		FixContext.setFilePath(file.toString());
		try {
			return fixer.fix(
					new ArrayList<>(lines), lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event)
			);
		}
		finally {
			FixContext.clearFilePath();
		}
	}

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
		final var resolution = FqnResolver.resolve(
				lines, FqnResolver.computeLineMasks(lines).maskedLines(), simpleName, mainFile.toString()
		);
		assertEquals(expectedFqn, resolution.fqn());
		assertEquals(FqnResolver.ResolutionSource.SAME_PACKAGE_SIBLING, resolution.source());
		return fixFile(mainFile);
	}

	/** Fixes the {@code eventIndex}-th event, in line then column order, the check reports on {@code lines}. */
	@Nonnull
	private FixAttempt fixSliceEvent(@Nonnull List<String> lines, int eventIndex) throws Exception {
		final var events =
				new ArrayList<>(BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines)));
		events.sort(Comparator.comparingInt(AuditEvent::getLine).thenComparingInt(AuditEvent::getColumn));
		final var event = events.get(eventIndex);
		final var lineIndex = event.getLine() - 1;
		return fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
	}

	@Test
	public void testAndroidRErrorAddsImport(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "android_r_imported_elsewhere", dir);
		assertFixResult(
				fixFile(dir.resolve("src/main/java/com/example/Foo.java")), "\tR r;", 3, 3, Set.of("android.R")
		);
	}

	@Test
	public void testCheckedFileNamedAfterImportedTypeStrips(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "checked_file_named_after_type_imported", dir);
		final var result = assertInstanceOf(FixResult.class, fixFile(dir.resolve("Stack.java")));
		assertEquals(List.of("\tStack<String> stack;"), result.replacement());
		assertEquals(6, result.startLine());
		assertEquals(6, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	/** The checked file {@code Thread.java} declares no {@code Thread}, so {@code java.lang.Thread} still binds the short name. */
	@Test
	public void testCheckedFileNamedAfterJavaLangTypeStrips(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "checked_file_named_after_java_lang_type", dir);
		final var result = assertInstanceOf(FixResult.class, fixFile(dir.resolve("Thread.java")));
		assertEquals(List.of("\tThread thread;"), result.replacement());
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	/** The checked file {@code Stack.java} declares no {@code Stack}, so its own name proves no same-package type the name collides with, and the import is added. */
	@Test
	public void testCheckedFileNamedAfterTypeAddsImport(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "checked_file_named_after_type", dir);
		final var result = assertInstanceOf(FixResult.class, fixFile(dir.resolve("Stack.java")));
		assertEquals(List.of("\tStack<String> stack;"), result.replacement());
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertEquals(Set.of("java.util.Stack"), result.importsToAdd());
	}

	@Test
	public void testDefaultPackageAddsImport(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "default_package_add_import", dir);
		assertFixResult(fixFile(dir.resolve("Main.java")), "\tList<String> names;", 1, 1, Set.of("java.util.List"));
	}

	/** The type-use annotation leading the declaration fails AnnotationOwnLine in a slice's output, so the name ends on the annotation's line only here. */
	@Test
	public void testDocCommentBeforeSameLineAnnotationGoesAfterName() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice(
						TOPIC, "comment_inside_javadoc_annotated_last_segment_moves_after_name_strips"
				)
		);
		final var nameLine = lines.indexOf("\tcom.foo./** doc */@Ann");
		assertNotEquals(
				-1,
				nameLine,
				"comment_inside_javadoc_annotated_last_segment_moves_after_name_strips lost its split name"
		);
		lines.set(nameLine, lines.get(nameLine) + " Outer field;");
		lines.remove(nameLine + 1);
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines));
		assertEquals(1, events.size());
		assertEquals(nameLine + 1, events.getFirst().getLine());
		final var result = assertInstanceOf(
				FixResult.class,
				fixer.fix(lines, nameLine, CheckstyleFixAction.eventCharIndex(lines.get(nameLine), events.getFirst()))
		);
		assertEquals(List.of("\t@Ann Outer /** doc */ field;"), result.replacement());
		assertEquals(nameLine, result.startLine());
		assertEquals(nameLine, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testExpressionSiteAddsImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_static_call"));
		assertFixResult(fixSliceEvent(lines, 0), "\tObject now = Instant.now();", 1, 1, Set.of("java.time.Instant"));
	}

	@Test
	public void testFoldedNameAddsImport() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "trailing_dot_wrap_outer_only_import_adds_import"));
		assertFixResult(fixSliceEvent(lines, 0), "\tEntry<String, String> entry;", 2, 3, Set.of("java.util.Map.Entry"));
	}

	@Test
	public void testFoldJoinedLineOverBudgetStillJoins() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "fold_joined_line_exactly_at_budget_strips"));
		final var declarator = "a".repeat(47);
		final var nameLine = lines.indexOf("\tObject " + declarator + " = java.util.");
		assertNotEquals(-1, nameLine, "fold_joined_line_exactly_at_budget_strips lost its split name");
		lines.set(nameLine, lines.get(nameLine).replace(declarator, declarator + 'a'));
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines));
		assertEquals(1, events.size());
		assertEquals(nameLine + 1, events.getFirst().getLine());
		final var result = assertInstanceOf(
				FixResult.class,
				fixer.fix(lines, nameLine, CheckstyleFixAction.eventCharIndex(lines.get(nameLine), events.getFirst()))
		);
		final var joined = "\tObject " + declarator + "a = List.of(\"" + "b".repeat(47) + "\");";
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH + 1, LineLength.tabExpandedLength(joined));
		assertEquals(List.of(joined), result.replacement());
		assertEquals(nameLine, result.startLine());
		assertEquals(nameLine + 1, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testIgnoredLiteralDoesNotBlockPlainSite() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_ignored_literal_beside_plain_site"));
		assertFixResult(fixSliceEvent(lines, 0), "\tList<String> names;", 3, 3, Set.of("java.util.List"));
	}

	/** A bare {@code State} a supertype's member type binds where it is written keeps that binding beside the import. */
	@Test
	public void testInheritedBareUseDoesNotBlock() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_inherited_bare_use_elsewhere"));
		assertFixResult(fixSliceEvent(lines, 0), "\tState state;", 6, 6, Set.of("com.foo.State"));
	}

	/** The site binds itself through a member type its class inherits, which outranks the import of another {@code State}, so no import goes in beside that one. */
	@Test
	public void testInheritedItselfBesideOtherImportAddsNoImport() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice(TOPIC, "inherited_member_type_itself_beside_other_import_strips")
		);
		assertFixResult(fixSliceEvent(lines, 0), "\t\tState state;", 3, 3, Set.of());
	}

	/** A body spanning lines needs braces in a slice (ControlFlowBraces), so the braceless body is built here. */
	@Test
	public void testLineCommentAboveBracelessBodyGoesAboveItsHeader() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice(TOPIC, "split_name_line_comment_text_block_suffix_wrapped_statement_strips")
		);
		final var headerLine = lines.stream().map(String::strip).toList().indexOf("final Object text =");
		assertNotEquals(
				-1,
				headerLine,
				"split_name_line_comment_text_block_suffix_wrapped_statement_strips lost its declaration"
		);
		final var nameLine = headerLine + 1;
		final var indent = LineText.extractIndent(lines.get(headerLine));
		lines.set(headerLine, indent + "if (flag)");
		lines.set(nameLine, indent + '\t' + "text = " + lines.get(nameLine).strip());
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines));
		assertEquals(1, events.size());
		assertEquals(nameLine + 1, events.getFirst().getLine());
		final var result = assertInstanceOf(
				FixResult.class,
				fixer.fix(lines, nameLine, CheckstyleFixAction.eventCharIndex(lines.get(nameLine), events.getFirst()))
		);
		assertEquals(
				List.of(indent + "// owner", indent + "if (flag)", indent + '\t' + "text = List.of(\"\"\""),
				result.replacement()
		);
		assertEquals(headerLine, result.startLine());
		assertEquals(nameLine + 1, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	/** A statement starting on a text block's closing line fails OneStatementPerLine in a slice, so it is built here. */
	@Test
	public void testLineCommentAboveStatementOnTextBlockCloseGoesAboveTheTextBlock() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "split_name_line_comment_text_block_suffix_strips"));
		final var leadLine = lines.indexOf("\tObject text = java.util. // owner");
		assertNotEquals(-1, leadLine, "split_name_line_comment_text_block_suffix_strips lost its split name");
		final var nameLine = leadLine + 2;
		final var indent = LineText.extractIndent(lines.get(leadLine));
		final var continuation = LineText.extractIndent(lines.get(leadLine + 1));
		lines.set(leadLine, continuation + "\"\"\"; " + lines.get(leadLine).strip());
		lines.addAll(leadLine, List.of(indent + "String lead = \"\"\"", continuation + 'a'));
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines));
		assertEquals(1, events.size());
		assertEquals(nameLine + 1, events.getFirst().getLine());
		final var result = assertInstanceOf(
				FixResult.class,
				fixer.fix(lines, nameLine, CheckstyleFixAction.eventCharIndex(lines.get(nameLine), events.getFirst()))
		);
		assertEquals(
				List.of(
						indent + "// owner",
						indent + "String lead = \"\"\"",
						continuation + 'a',
						continuation + "\"\"\"; Object text = List.of(\"\"\""
				),
				result.replacement()
		);
		assertEquals(leadLine, result.startLine());
		assertEquals(nameLine + 1, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@CsvSource({
			"0, UncheckedIOException | java.util.ConcurrentModificationException, java.io.UncheckedIOException",
			"1, java.io.UncheckedIOException | ConcurrentModificationException, java.util.ConcurrentModificationException"
	})
	@ParameterizedTest
	public void testMultiCatchAlternativeAddsOnlyItsImport(
			int eventIndex, @Nonnull String alternatives, @Nonnull String addedImport
	) throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_multi_catch"));
		assertFixResult(
				fixSliceEvent(lines, eventIndex), "\t\tcatch (" + alternatives + " e) {", 5, 5, Set.of(addedImport)
		);
	}

	@Test
	public void testNestedNameAddsNestedImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_nested_plain"));
		assertFixResult(fixSliceEvent(lines, 0), "\tEntry<String, String> entry;", 1, 1, Set.of("java.util.Map.Entry"));
	}

	@Test
	public void testNoSiteAtColumnHasNoTarget() throws Exception {
		final var lines = TestResources.loadCaseSlice(TOPIC, "wildcard_only").inputLines();
		var fieldLine = -1;
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains("field;")) {
				fieldLine = i;
				break;
			}
		}
		assertNotEquals(-1, fieldLine, "wildcard_only lost its field");
		final var result =
				assertInstanceOf(SkipResult.class, fixer.fix(lines, fieldLine, lines.get(fieldLine).indexOf("field")));
		assertEquals(SkipMessages.FIX_NO_TARGET, result.reason());
	}

	@Test
	public void testPackageInfoAnnotationAddsImportBelowPackage(@TempDir Path dir) throws Exception {
		TestResources.writeScenario(TOPIC, "package_info_annotation", dir);
		final var file = dir.resolve("package-info.java");
		final var result = assertInstanceOf(FixResult.class, fixFile(file));
		assertEquals(List.of("@ParametersAreNonnullByDefault"), result.replacement());
		assertEquals(1, result.startLine());
		assertEquals(1, result.endLine());
		assertEquals(Set.of("javax.annotation.ParametersAreNonnullByDefault"), result.importsToAdd());
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file));
		lines.set(1, result.replacement().getFirst());
		assertEquals(1, CheckstyleFixAction.insertMissingImports(lines, result.importsToAdd()));
		assertEquals(
				List.of(
						"/** Docs. */",
						"@ParametersAreNonnullByDefault",
						"package com.example;",
						"",
						"import javax.annotation.ParametersAreNonnullByDefault;"
				),
				lines
		);
	}

	/** The owner's import resolves the name before the annotation on the owner's segment refuses it. */
	@Test
	public void testQualifierAnnotationReachedAfterResolution() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "annotated_middle_segment_owner_imported_fqn_skip"));
		assertEquals(new SkipResult(SkipMessages.IMPORT_SKIP_QUALIFIER_ANNOTATION), fixSliceEvent(lines, 0));
	}

	@Test
	public void testSamePackageSiblingOutranksOnDemandStaticImport(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(
				FixResult.class, fixScenario(dir, "static_import_entry_on_demand", "Entry", "com.example.Entry")
		);
		assertEquals(List.of("\tEntry field;"), result.replacement());
		assertEquals(5, result.startLine());
		assertEquals(5, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testSamePackageSiblingOutranksUnreadableOnDemandStaticImport(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(
				FixResult.class, fixScenario(dir, "static_import_entry_on_demand_unknown", "Entry", "com.example.Entry")
		);
		assertEquals(List.of("\tEntry field;"), result.replacement());
		assertEquals(5, result.startLine());
		assertEquals(5, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testSamePackageSiblingStrips(@TempDir Path dir) throws Exception {
		final var result = assertInstanceOf(
				FixResult.class, fixScenario(dir, "same_package_sibling", "Sibling", "com.example.Sibling")
		);
		assertEquals(List.of("\tSibling field;"), result.replacement());
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testSamePackageUnloadableStripsWithoutImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_e4_same_package_unloadable"));
		assertFixResult(fixSliceEvent(lines, 0), "\tUnknown thing;", 2, 2, Set.of());
	}

	/** The pass fixes bottom-up against one event list, so the second site sees the first already shortened and asks for the same import. */
	@Test
	public void testSecondSiteOfSameFqnInSamePassAddsSameImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_same_fqn_two_declarations"));
		final var events =
				new ArrayList<>(BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines)));
		assertEquals(2, events.size());
		events.sort(Comparator.comparingInt(AuditEvent::getLine));
		final var second = fixer.fix(lines, 3, CheckstyleFixAction.eventCharIndex(lines.get(3), events.getLast()));
		assertFixResult(second, "\tvoid accept(List<String> second) {}", 3, 3, Set.of("java.util.List"));
		splice(lines, second);
		assertFixResult(
				fixer.fix(lines, 1, CheckstyleFixAction.eventCharIndex(lines.get(1), events.getFirst())),
				"\tList<String> first;",
				1,
				1,
				Set.of("java.util.List")
		);
	}

	/**
	 * A sibling source named like no type ({@code _Widget.java}, {@code widget.java}) is no same-package
	 * type to the check, so the name is reported, and the fix must add the import rather than leave the
	 * short name to that sibling.
	 */
	@CsvSource({
			"underscore_sibling, _Widget",
			"lowercase_sibling, widget"
	})
	@ParameterizedTest
	public void testSiblingNamedLikeNoTypeAddsImport(
			@Nonnull String scenario, @Nonnull String simpleName, @Nonnull @TempDir Path dir
	) throws Exception {
		TestResources.writeScenario(TOPIC, scenario, dir);
		assertFixResult(
				fixFile(dir.resolve("Main.java")),
				"\t" + simpleName + " widget;",
				3,
				3,
				Set.of("com.other." + simpleName)
		);
	}

	@Test
	public void testTextBlockMaskResetsAfterClose() throws Exception {
		final var lines = TestResources.readResourceLines(
				"/com/etk2000/checkstyle/inputs/" + TOPIC + "/cases.part-misc.clean.java"
		);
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

	/** Trailing whitespace inside a name written across lines, which NoTrailingWhitespace keeps out of every slice, goes with the fold. */
	@Test
	public void testTrailingWhitespaceInsideSplitNameIsDropped() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "line_break_after_dot_nested_import_strips"));
		var nameLine = -1;
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).endsWith("java.util.Map.")) {
				nameLine = i;
				break;
			}
		}
		assertNotEquals(-1, nameLine, "line_break_after_dot_nested_import_strips lost its split name");
		final var column = lines.get(nameLine).lastIndexOf('.');
		lines.set(nameLine, lines.get(nameLine) + " \t ");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, nameLine, column));
		assertEquals(List.of("\tEntry<String, String> entry;"), result.replacement());
		assertEquals(nameLine, result.startLine());
		assertEquals(nameLine + 1, result.endLine());
		assertTrue(result.importsToAdd().isEmpty());
	}

	@Test
	public void testTwoFqnsEachAddTheirImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_two_fqns"));
		final var events =
				new ArrayList<>(BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines)));
		assertEquals(2, events.size());
		events.sort(Comparator.comparingInt(AuditEvent::getLine));
		final var tags = fixer.fix(lines, 2, CheckstyleFixAction.eventCharIndex(lines.get(2), events.getLast()));
		assertFixResult(tags, "\tSet<String> tags;", 2, 2, Set.of("java.util.Set"));
		splice(lines, tags);
		assertFixResult(
				fixer.fix(lines, 1, CheckstyleFixAction.eventCharIndex(lines.get(1), events.getFirst())),
				"\tList<String> names;",
				1,
				1,
				Set.of("java.util.List")
		);
	}

	/**
	 * A typed lambda parameter, which LambdaParameterType keeps out of every slice, is a site like any
	 * declared type: with no other {@code List} in the file its name gets an import, while a bare
	 * {@code List} parameter that {@code java.awt.*} provably names keeps the check silent.
	 */
	@Test
	public void testTypedLambdaParameterSiteAddsImport() throws Exception {
		final var lines = new ArrayList<>(List.of(
				"import java.util.function.Function;",
				"",
				"class Main {",
				"\tFunction<java.util.List<String>, Integer> size = (java.util.List<String> list) -> list.size();",
				"}"
		));
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines));
		assertEquals(2, events.size());
		final var lambdaSite =
				events.getFirst().getColumn() > events.getLast().getColumn() ? events.getFirst() : events.getLast();
		final var result = assertInstanceOf(
				FixResult.class, fixer.fix(lines, 3, CheckstyleFixAction.eventCharIndex(lines.get(3), lambdaSite))
		);
		assertEquals(
				List.of("\tFunction<java.util.List<String>, Integer> size = (List<String> list) -> list.size();"),
				result.replacement()
		);
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertEquals(Set.of("java.util.List"), result.importsToAdd());
		final var bareUse = String.join(
				"\n",
				"import java.awt.*;",
				"import java.util.function.Function;",
				"",
				"class Main {",
				"\tFunction<List, Integer> count = (List list) -> list.getItemCount();",
				"\tFunction<java.util.List<String>, Integer> size = (java.util.List<String> list) -> list.size();",
				"}"
		);
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferImportCheck.class, bareUse));
	}

	@Test
	public void testUnboundNameAddsItsImport() throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.strippedSlice(TOPIC, "add_import_loadable_field"));
		assertFixResult(fixSliceEvent(lines, 0), "\tList<String> names;", 1, 1, Set.of("java.util.List"));
	}

	@Test
	public void testWrappedImportBeatsDependencyStrips(@TempDir Path dir) throws Exception {
		assertWrappedImportStrips(dir, "wrapped_import_dependency", "\tClasspathScopeOuter outer;");
	}

	@Test
	public void testWrappedImportBeatsSiblingStrips(@TempDir Path dir) throws Exception {
		assertWrappedImportStrips(dir, "wrapped_import_sibling", "\tWidget widget;");
	}

	/** The parameter {@code com.bar.Thread other} reads as another type through the import, so it is not reported. */
	@Test
	public void testWrappedImportOfTheNameStrips(@TempDir Path dir) throws Exception {
		assertWrappedImportStrips(dir, "wrapped_import_java_lang_name", "\tThread worker;");
	}
}