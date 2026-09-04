package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.gradle.fix.FixerAst.ThrowingParser;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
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
	private static final String FIX_CONTEXT_TOPIC = "preferstaticimportconstantfixcontext";
	private static final String TOPIC = "preferstaticimportconstant";

	private final CheckstyleFixer fixer = new PreferStaticImportConstantFixer();

	@TempDir
	Path tempDir;

	@AfterEach
	@BeforeEach
	public void cleanup() {
		FixContext.clearFilePath();
		FixerAst.clearCache();
	}

	@Nonnull
	private List<String> setUpFixContext(
			@Nonnull String targetCase,
			@Nonnull String siblingFileName,
			@Nonnull String siblingCase
	) throws Exception {
		final var siblingLines = TestResources.loadCase(FIX_CONTEXT_TOPIC, siblingCase).inputLines();
		Files.writeString(tempDir.resolve(siblingFileName), String.join("\n", siblingLines));
		final var targetLines = TestResources.loadCase(FIX_CONTEXT_TOPIC, targetCase).inputLines();
		final var file = tempDir.resolve("T.java").toFile();
		Files.writeString(file.toPath(), String.join("\n", targetLines));
		FixContext.setFilePath(file.getAbsolutePath());
		return new ArrayList<>(targetLines);
	}

	@Test
	public void testAnnotationArgContainingBarePrivateWordDoesNotMisidentifyVisibility() throws Exception {
		assertSkipResult(fixer, TOPIC, "annotation_arg_containing_bare_private_word_does_not_misidentify_visibility", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testCinitConflictingTargetFieldReturnsConflictSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "cinit_conflicting_target_field_returns_conflict_skip", "cannot add the static import: the file already statically imports a different constant with the same name");
	}

	@Test
	public void testCinitFixerWithColumnOffIdentIsStale() throws Exception {
		assertSkipResult(fixer, TOPIC, "cinit_fixer_with_column_off_ident_is_stale", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_STALE);
	}

	@Test
	public void testCinitWithNestedSameNameFieldAndNoMatchingCinitReturnsCinitSkip() throws Exception {
		assertSkipResult(
				fixer,
				TOPIC,
				"cinit_with_nested_same_name_field_and_no_matching_cinit_returns_cinit_skip",
				SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT
		);
	}

	@Test
	public void testConflictingStaticImportWithLeadingBomReturnsConflictSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "conflicting_static_import_with_leading_bom_returns_conflict_skip", "cannot add the static import: the file already statically imports a different constant with the same name");
	}

	@Test
	public void testDefaultPackageEmitsSimpleNameOnly() throws Exception {
		final var lines = setUpFixContext("default_package_emits_simple_name_only", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 1, 26));
		assertEquals(1, result.startLine());
		assertEquals(1, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static Foo.X"), result.importsToAdd());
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
		final var lines = setUpFixContext("explicit_import_wins_over_sibling", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 3, 26));
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static other.Foo.X"), result.importsToAdd());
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
	public void testFixerWithColumnOnTypeKeywordIsStale() throws Exception {
		assertSkipResult(fixer, TOPIC, "fixer_with_column_on_type_keyword_is_stale", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_STALE);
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
		final var lines = setUpFixContext("multi_var_alias_qualified_by_same_package_class_in_kept_initializer", "Helper.java", "same_package_helper");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 3, 26));
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertEquals(List.of("\tprivate static final int C = Helper.A + 1;"), result.replacement());
		assertEquals(Set.of("static foo.Foo.A"), result.importsToAdd());
	}

	@Test
	public void testMultiVarAliasQualifiedByUnresolvedClassInKeptInitializerReturnsQualifiedReferenceSkip() throws Exception {
		final var lines = setUpFixContext("multi_var_alias_qualified_by_same_package_class_in_kept_initializer", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(SkipResult.class, fixer.fix(lines, 3, 26));
		assertEquals(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_QUALIFIED_REFERENCE.formatted("A"), result.reason());
	}

	@Test
	public void testMultiVarConflictingTargetAliasReturnsConflictSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_var_conflicting_target_alias_returns_conflict_skip", "cannot add the static import: the file already statically imports a different constant with the same name");
	}

	@Test
	public void testMultiVarFixerWithColumnOffIdentIsStale() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_var_fixer_with_column_off_ident_is_stale", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_STALE);
	}

	@Test
	public void testMultiVarPartialKeepOnBomLineRebuildsAtMemberIndent() throws Exception {
		final var lines = new ArrayList<>(TestResources.loadCase(FIX_CONTEXT_TOPIC, "multi_var_partial_keep_on_bom_line_rebuilds_at_member_indent").inputLines());
		final var header = lines.getFirst().substring(0, lines.getFirst().indexOf('{') + 1);
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 0, 36));
		assertEquals(CheckstyleFixAction.BYTE_ORDER_MARK, header.charAt(0));
		assertEquals(0, result.startLine());
		assertEquals(0, result.endLine());
		assertEquals(List.of(header, "\tprivate static final int y = 1;"), result.replacement());
		assertEquals(Set.of("static java.lang.Integer.MAX_VALUE"), result.importsToAdd());
	}

	@Test
	public void testMultiVarUnresolvableClassReturnsSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_var_unresolvable_class_returns_skip", "cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved");
	}

	@Test
	public void testNoStatementTerminatorAcrossMultipleLinesSkips() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_statement_terminator_across_multiple_lines_skips", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testNoStatementTerminatorSkips() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_statement_terminator_skips", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testPackageLineWithTrailingCommentRecognized() throws Exception {
		final var lines = setUpFixContext("package_line_with_trailing_comment_recognized", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 2, 26));
		assertEquals(2, result.startLine());
		assertEquals(2, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static foo.bar.Foo.X"), result.importsToAdd());
	}

	@Test
	public void testPackageWithInternalWhitespaceIsSanitized() throws Exception {
		final var lines = setUpFixContext("package_with_internal_whitespace_is_sanitized", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 2, 26));
		assertEquals(2, result.startLine());
		assertEquals(2, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static foo.bar.Foo.X"), result.importsToAdd());
	}

	@Test
	public void testParseAliasDotAtEofSkips() throws Exception {
		assertSkipResult(fixer, TOPIC, "parse_alias_dot_at_eof_skips", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testParseAliasEqualsAtEndOfLineSkips() throws Exception {
		assertSkipResult(fixer, TOPIC, "parse_alias_equals_at_end_of_line_skips", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testParseAliasNoEqualsReturnsSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "parse_alias_no_equals_returns_skip", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testRenamedAliasWithUnparseableFileBailsConservatively() throws Exception {
		assertSkipResult(fixer, TOPIC, "renamed_alias_with_unparseable_file_bails_conservatively", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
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
	public void testRhsDotFollowedByLiteralReturnsSkip() throws Exception {
		assertSkipResult(fixer, TOPIC, "rhs_dot_followed_by_literal_returns_skip", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testRhsExcessClosingParensIsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "rhs_excess_closing_parens_is_unparseable", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testRhsMismatchedParensIsUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "rhs_mismatched_parens_is_unparseable", SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_UNPARSEABLE);
	}

	@Test
	public void testSamePackageResolutionUsesSiblingFile() throws Exception {
		final var lines = setUpFixContext("same_package_resolution_uses_sibling_file", "Helper.java", "same_package_helper");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 2, 26));
		assertEquals(2, result.startLine());
		assertEquals(2, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static x.y.Helper.MAX"), result.importsToAdd());
	}

	@Test
	public void testSamePackageResolutionWithLeadingBomUsesSiblingFile() throws Exception {
		final var lines = setUpFixContext("same_package_resolution_with_leading_bom_uses_sibling_file", "Helper.java", "same_package_helper");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 2, 26));
		assertEquals(2, result.startLine());
		assertEquals(2, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static x.y.Helper.MAX"), result.importsToAdd());
	}

	@Test
	public void testSiblingWinsOverWildcard() throws Exception {
		final var lines = setUpFixContext("sibling_wins_over_wildcard", "Foo.java", "sibling_foo");
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 3, 26));
		assertEquals(3, result.startLine());
		assertEquals(3, result.endLine());
		assertTrue(result.replacement().isEmpty());
		assertEquals(Set.of("static x.Foo.X"), result.importsToAdd());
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
}