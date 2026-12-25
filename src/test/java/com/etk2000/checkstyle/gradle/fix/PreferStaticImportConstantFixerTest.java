package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferStaticImportConstantCheck;
import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.gradle.fix.FixerAst.ThrowingParser;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

public class PreferStaticImportConstantFixerTest {
	private static final String TOPIC = "preferstaticimportconstant";

	private final CheckstyleFixer fixer = new PreferStaticImportConstantFixer();

	@Nonnull
	@TempDir
	Path tempDir;

	private void assertImportOnlyFix(@Nonnull String scenario, @Nonnull String expectedImport) throws Exception {
		final var lines = writeScenario(scenario);
		final var event = reportedEvent();
		final var result = assertInstanceOf(FixResult.class, fixAt(lines, event));
		assertEquals(event.getLine() - 1, result.startLine());
		assertEquals(event.getLine() - 1, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of(expectedImport), result.importsToAdd());
	}

	@AfterEach
	@BeforeEach
	public void cleanup() {
		FixContext.clearFilePath();
		FixerAst.clearCache();
	}

	@Nonnull
	private FixAttempt fixAt(@Nonnull List<String> lines, @Nonnull AuditEvent event) {
		final var lineIndex = event.getLine() - 1;
		return fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
	}

	/** The one site PreferStaticImportConstantCheck reports in the {@code T.java} {@link #writeScenario} wrote. */
	@Nonnull
	private AuditEvent reportedEvent() throws Exception {
		final var events = BaseCheckTest.runCheckOnDiskFile(
				PreferStaticImportConstantCheck.class, tempDir.resolve("T.java").toFile()
		);
		assertEquals(1, events.size());
		return events.getFirst();
	}

	@Test
	public void testDefaultPackageEmitsSimpleNameOnly() throws Exception {
		assertImportOnlyFix("default_package_emits_simple_name_only", "static Foo.X");
	}

	@Test
	public void testDropAllBlankReplacementOnAllBlankListReturnsEmptyList() {
		assertEquals(List.of(), PreferStaticImportConstantFixer.dropAllBlankReplacement(List.of("", "   ", "\t")));
	}

	@Test
	public void testDropAllBlankReplacementOnEmptyListReturnsEmptyList() {
		assertEquals(List.of(), PreferStaticImportConstantFixer.dropAllBlankReplacement(List.of()));
	}

	@Test
	public void testDropAllBlankReplacementOnNonBlankListReturnsInput() {
		final var input = List.of("", "code();", "");
		assertEquals(input, PreferStaticImportConstantFixer.dropAllBlankReplacement(input));
	}

	@Test
	public void testExplicitImportWinsOverSibling() throws Exception {
		assertImportOnlyFix("explicit_import_wins_over_sibling", "static other.Foo.X");
	}

	@Test
	public void testFinalizeBodyFixWithDetachedFieldDefReturnsDefaultResult() {
		final var fieldDef = new DetailAstImpl();
		fieldDef.setType(TokenTypes.VARIABLE_DEF);
		final var objBlock = new DetailAstImpl();
		objBlock.setType(TokenTypes.OBJBLOCK);
		objBlock.addChild(fieldDef);
		final var baseReplacement = List.of("// orphan");
		final var importsToAdd = Set.of("static foo.Foo.X");
		final var result = PreferStaticImportConstantFixer.finalizeBodyFix(
				List.of("// orphan"),
				fieldDef,
				null,
				0,
				0,
				baseReplacement,
				importsToAdd
		);
		assertEquals(0, result.startLine());
		assertEquals(0, result.endLine());
		assertEquals(baseReplacement, result.replacement());
		assertEquals(importsToAdd, result.importsToAdd());
	}

	@Test
	public void testFindFieldDefForInlineReturnsNullWhenColumnNotOnIdentifierStart() {
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				List.of(" X"),
				0,
				0,
				FixerAst.DEFAULT_PARSER
		));
	}

	@Test
	public void testFindFieldDefForInlineReturnsNullWhenNoVariableDefAtLocation() throws Exception {
		final var lines = TestResources.loadCaseSlice(TOPIC, "int_alias").inputLines();
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				lines,
				0,
				0,
				FixerAst.DEFAULT_PARSER
		));
	}

	@Test
	public void testFindFieldDefForInlineSharesTheProductionCacheEntry() throws Exception {
		final var lines = TestResources.loadCaseSlice(TOPIC, "int_alias").inputLines();
		final var seed = FixerAst.parseOrNull(lines);
		PreferStaticImportConstantFixer.findFieldDefForInlineUsing(lines, 0, 0, FixerAst.DEFAULT_PARSER);
		assertSame(seed, FixerAst.parseOrNull(lines));
	}

	@Test
	public void testFindFieldDefForInlineUsingBailsOnAssertionErrorFromParser() {
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				List.of("X"),
				0,
				0,
				ls -> {
					throw new AssertionError("parser bug");
				}
		));
	}

	@Test
	public void testFindFieldDefForInlineUsingBailsOnCheckstyleExceptionFromParser() {
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				List.of("X"),
				0,
				0,
				ls -> {
					throw new CheckstyleException("bad input");
				}
		));
	}

	@Test
	public void testFindFieldDefForInlineUsingBailsOnRuntimeExceptionFromParser() {
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				List.of("X"),
				0,
				0,
				ls -> {
					throw new IllegalStateException("parser internal NPE");
				}
		));
	}

	@Test
	public void testFindFieldDefForInlineUsingBailsOnStackOverflowErrorFromParser() {
		assertNull(PreferStaticImportConstantFixer.findFieldDefForInlineUsing(
				List.of("X"),
				0,
				0,
				ls -> {
					throw new StackOverflowError("deep recursion");
				}
		));
	}

	@Test
	public void testFindFieldDefForInlineUsingServesTheSecondCallFromTheCache() throws Exception {
		final var lines = TestResources.loadCaseSlice(TOPIC, "int_alias").inputLines();
		final var parses = new int[1];
		final ThrowingParser counting = ls -> {
			++parses[0];
			return PreferStaticImportConstantFixer.parseLinesToAst(ls);
		};
		PreferStaticImportConstantFixer.findFieldDefForInlineUsing(lines, 0, 0, counting);
		PreferStaticImportConstantFixer.findFieldDefForInlineUsing(lines, 0, 0, counting);
		assertEquals(1, parses[0]);
	}

	@Test
	public void testFindShadowKindBailsOnAssertionErrorFromParser() {
		final var result = PreferStaticImportConstantFixer.findShadowKindUsing(
				List.of(),
				"X",
				Set.of(),
				ls -> {
					throw new AssertionError("parser bug");
				}
		);
		assertEquals("potential shadow (file does not parse cleanly)", result);
	}

	@Test
	public void testFindShadowKindBailsOnCheckstyleExceptionFromParser() {
		final var result = PreferStaticImportConstantFixer.findShadowKindUsing(
				List.of(),
				"X",
				Set.of(),
				ls -> {
					throw new CheckstyleException("bad input");
				}
		);
		assertEquals("potential shadow (file does not parse cleanly)", result);
	}

	@Test
	public void testFindShadowKindBailsOnRuntimeExceptionFromParser() {
		final var result = PreferStaticImportConstantFixer.findShadowKindUsing(
				List.of(),
				"X",
				Set.of(),
				ls -> {
					throw new IllegalStateException("parser internal NPE");
				}
		);
		assertEquals("potential shadow (file does not parse cleanly)", result);
	}

	@Test
	public void testFindShadowKindBailsOnStackOverflowErrorFromParser() {
		final var result = PreferStaticImportConstantFixer.findShadowKindUsing(
				List.of(),
				"X",
				Set.of(),
				ls -> {
					throw new StackOverflowError("deep recursion");
				}
		);
		assertEquals("potential shadow (file does not parse cleanly)", result);
	}

	@Test
	public void testFindShadowKindUsingServesTheConservativeAnswerFromACachedFailure() {
		final List<String> lines = List.of();
		final var parses = new int[1];
		final ThrowingParser counting = ls -> {
			++parses[0];
			throw new CheckstyleException("bad input");
		};
		assertEquals(
				"potential shadow (file does not parse cleanly)",
				PreferStaticImportConstantFixer.findShadowKindUsing(lines, "X", Set.of(), counting)
		);
		assertEquals(
				"potential shadow (file does not parse cleanly)",
				PreferStaticImportConstantFixer.findShadowKindUsing(lines, "X", Set.of(), counting)
		);
		assertEquals(1, parses[0]);
	}

	@Test
	public void testFindShadowKindUsingSharesTheProductionCacheEntry() throws Exception {
		final var lines = TestResources.loadCaseSlice(TOPIC, "int_alias").inputLines();
		final var seed = FixerAst.parseOrNull(lines);
		PreferStaticImportConstantFixer.findShadowKindUsing(lines, "X", Set.of(), FixerAst.DEFAULT_PARSER);
		assertSame(seed, FixerAst.parseOrNull(lines));
	}

	@Test
	public void testHasCommentMarkerBlockCommentClosingAtEndBeforeRangeReturnsFalse() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("a /*x*/", 5, 7));
	}

	@Test
	public void testHasCommentMarkerDetectsBlockCommentAtUpperBoundMinusOne() {
		assertTrue(PreferStaticImportConstantFixer.hasCommentMarker("ab/*x*/", 0, 3));
	}

	@Test
	public void testHasCommentMarkerDetectsLineCommentAtUpperBoundMinusOne() {
		assertTrue(PreferStaticImportConstantFixer.hasCommentMarker("ab//", 0, 3));
	}

	@Test
	public void testHasCommentMarkerIgnoresBlockCommentAtUpperBound() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("ab/*x*/", 0, 2));
	}

	@Test
	public void testHasCommentMarkerIgnoresLineCommentAtUpperBound() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("ab//", 0, 2));
	}

	@Test
	public void testHasCommentMarkerLineCommentBeforeRangeReturnsFalse() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("a // /*y*/", 5, 9));
	}

	@Test
	public void testHasCommentMarkerSkipsBlockCommentBeforeRangeAndFindsInRangeMarker() {
		assertTrue(PreferStaticImportConstantFixer.hasCommentMarker("/*x*/ ab //", 6, 11));
	}

	@Test
	public void testHasCommentMarkerSkipsBlockCommentBeforeRangeWithNoInRangeMarkerReturnsFalse() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("/*x*/ ab", 6, 8));
	}

	@Test
	public void testHasCommentMarkerUnterminatedBlockCommentBeforeRangeReturnsFalse() {
		assertFalse(PreferStaticImportConstantFixer.hasCommentMarker("/*x ab", 4, 6));
	}

	@Test
	public void testMultiVarAliasQualifiedBySamePackageSiblingClassInKeptInitializerIsAutoFixed() throws Exception {
		final var lines = writeScenario("multi_var_alias_qualified_by_same_package_class_in_kept_initializer");
		final var event = reportedEvent();
		final var result = assertInstanceOf(FixResult.class, fixAt(lines, event));
		assertEquals(event.getLine() - 1, result.startLine());
		assertEquals(event.getLine() - 1, result.endLine());
		assertEquals(List.of("\tprivate static final int C = Helper.A + 1;"), result.replacement());
		assertEquals(Set.of("static foo.Foo.A"), result.importsToAdd());
	}

	@Test
	public void testMultiVarAliasQualifiedByUnresolvedClassInKeptInitializerReturnsQualifiedReferenceSkip() throws Exception {
		final var lines = writeScenario("multi_var_alias_qualified_by_same_package_class_in_kept_initializer");
		Files.delete(tempDir.resolve("Helper.java"));
		final var result = assertInstanceOf(SkipResult.class, fixAt(lines, reportedEvent()));
		assertEquals(
				SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_QUALIFIED_REFERENCE.formatted("A"), result.reason()
		);
	}

	@Test
	public void testPackageLineWithTrailingCommentRecognized() throws Exception {
		assertImportOnlyFix("package_line_with_trailing_comment_recognized", "static foo.bar.Foo.X");
	}

	@Test
	public void testPackageWithInternalWhitespaceIsSanitized() throws Exception {
		assertImportOnlyFix("package_with_internal_whitespace_is_sanitized", "static foo.bar.Foo.X");
	}

	@Test
	public void testRewriteOutsideLiteralsPropagatesTextBlockStateAcrossLines() {
		final var modified = PreferStaticImportConstantFixer.rewriteOutsideLiterals(
				List.of(
						"String s = \"\"\"",
						"Bar.FOO",
						"\"\"\";",
						"int x = Bar.FOO;"
				),
				-1,
				-1,
				List.of("Bar.FOO"),
				"FOO",
				Set.of()
		);
		assertFalse(modified.containsKey(1));
		assertEquals("int x = FOO;", modified.get(3));
	}

	@Test
	public void testSamePackageResolutionUsesSiblingFile() throws Exception {
		assertImportOnlyFix("same_package_resolution_uses_sibling_file", "static x.y.Helper.MAX");
	}

	@Test
	public void testSiblingWinsOverWildcard() throws Exception {
		assertImportOnlyFix("sibling_wins_over_wildcard", "static x.Foo.X");
	}

	@Test
	public void testStaticBlockHasCommentsHandlesNegativeEndColPlusOne() {
		assertTrue(PreferStaticImportConstantFixer.staticBlockHasComments(
				List.of("nonblank"),
				0,
				0,
				0,
				-2,
				-1,
				0,
				0
		));
	}

	@Test
	public void testStaticBlockHasCommentsHandlesNegativeStartCol() {
		assertFalse(PreferStaticImportConstantFixer.staticBlockHasComments(
				List.of(""),
				0,
				0,
				-1,
				-1,
				-1,
				0,
				0
		));
	}

	/** Writes the scenario into the temp dir and points the fix context at its {@code T.java}, whose lines it returns. */
	@Nonnull
	private List<String> writeScenario(@Nonnull String scenario) throws Exception {
		TestResources.writeScenario(TOPIC, scenario, tempDir);
		final var file = tempDir.resolve("T.java");
		FixContext.setFilePath(file.toAbsolutePath().toString());
		return new ArrayList<>(FixerTestUtil.readSourceLines(file));
	}
}