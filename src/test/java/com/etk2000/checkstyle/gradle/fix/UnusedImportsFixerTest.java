package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;

import java.util.List;

public class UnusedImportsFixerTest {
	private static final String FIX_CONTEXT_TOPIC = "unusedimportsfixcontext";
	private static final String INPUTS = "/com/etk2000/checkstyle/inputs/unusedimports/";
	private static final String TOPIC = "unusedimports";

	private final UnusedImportsFixer fixer = new UnusedImportsFixer();

	@Test
	public void testDeletesEmptyLineFromCascade() throws Exception {
		assertSimpleFix(fixer, FIX_CONTEXT_TOPIC, "deletes_empty_line_from_cascade");
	}

	@Test
	public void testDeletesIdentifierContainingSimpleNameAsPrefix() throws Exception {
		assertSimpleFix(fixer, FIX_CONTEXT_TOPIC, "deletes_identifier_containing_simple_name_as_prefix");
	}

	@Test
	public void testDeletesIdentifierContainingSimpleNameAsSuffix() throws Exception {
		assertSimpleFix(fixer, FIX_CONTEXT_TOPIC, "deletes_identifier_containing_simple_name_as_suffix");
	}

	@Test
	public void testDeletesImportWithBlockCommentInFqn() throws Exception {
		assertSimpleFix(fixer, FIX_CONTEXT_TOPIC, "deletes_import_with_block_comment_in_fqn");
	}

	@Test
	public void testDeletesImportWithTrailingLineComment() throws Exception {
		assertSimpleFix(fixer, FIX_CONTEXT_TOPIC, "deletes_import_with_trailing_line_comment");
	}

	@Test
	public void testDeletesSiblingImportLineContainingSimpleName() throws Exception {
		assertSimpleFix(fixer, TOPIC, "deletes_sibling_import_line_containing_simple_name");
	}

	@Test
	public void testImportBelowHeaderCommentKeepsBlankLine() throws Exception {
		final var lines = TestResources.readResourceLines(INPUTS + "InputUnusedImportsBelowHeaderComment.java");
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(lines, 1, 0));
	}

	@Test
	public void testImportOpeningTheFileTakesBlankLineBelow() throws Exception {
		final var lines = TestResources.readResourceLines(INPUTS + "InputUnusedImportsOpeningTheFile.java");
		assertEquals(new FixResult(0, 1, List.of()), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testLineIndexOffTheBufferIsBounds() {
		final var lines = List.of("import a.B;", "", "class T {}");
		for (var lineIndex : new int[]{-1, lines.size()})
			assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), fixer.fix(lines, lineIndex, 0), "lineIndex " + lineIndex);
	}

	@Test
	public void testLineIndexOnTheBufferIsInRange() {
		final var lines = List.of("import a.B;", "", "class T {}");
		assertEquals(new FixResult(0, 1, List.of()), fixer.fix(lines, 0, 0));
		assertEquals(new SkipResult(SkipMessages.UNUSED_IMPORTS_MALFORMED), fixer.fix(lines, lines.size() - 1, 0));
	}

	/** An import opening a one-line buffer has no line below to take with it. */
	@Test
	public void testOneLineBufferDeletesOnlyTheImport() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("import a.B;"), 0, 0));
	}

	@Test
	public void testSkipsBlankWhitespaceLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "skips_blank_whitespace_line", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsCommentOnlyLine() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_comment_only_line", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsImportNoDot() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_import_no_dot", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsImportTrailingDot() throws Exception {
		assertSkipResult(fixer, TOPIC, "skips_import_trailing_dot", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsImportWithCommentNowUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_import_with_comment_now_used", SkipMessages.UNUSED_IMPORTS_NOW_USED);
	}

	@Test
	public void testSkipsImportWithUnterminatedBlockComment() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_import_with_unterminated_block_comment", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsMalformedImportLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "skips_malformed_import_line", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsMultiStatementImportLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "skips_multi_statement_import_line", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsStaticImportNoDot() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_static_import_no_dot", SkipMessages.UNUSED_IMPORTS_MALFORMED);
	}

	@Test
	public void testSkipsStaticWildcardImportStillUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_static_wildcard_import_still_used", SkipMessages.UNUSED_IMPORTS_WILDCARD);
	}

	@Test
	public void testSkipsTabAroundDotInFqn() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_tab_around_dot_in_fqn", SkipMessages.UNUSED_IMPORTS_NOW_USED);
	}

	@Test
	public void testSkipsWhenJavaLangSubpackageSimpleNameNowUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_when_java_lang_subpackage_simple_name_now_used", SkipMessages.UNUSED_IMPORTS_NOW_USED);
	}

	@Test
	public void testSkipsWhenSimpleNameNowUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_when_simple_name_now_used", SkipMessages.UNUSED_IMPORTS_NOW_USED);
	}

	@Test
	public void testSkipsWhitespaceAroundDotInFqn() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_whitespace_around_dot_in_fqn", SkipMessages.UNUSED_IMPORTS_NOW_USED);
	}

	@Test
	public void testSkipsWildcardImportStillUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_wildcard_import_still_used", SkipMessages.UNUSED_IMPORTS_WILDCARD);
	}

	@Test
	public void testSkipsWildcardImportUnused() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_wildcard_import_unused", SkipMessages.UNUSED_IMPORTS_WILDCARD);
	}

	@Test
	public void testSkipsWildcardImportWithCommentStillUsed() throws Exception {
		assertSkipResult(fixer, FIX_CONTEXT_TOPIC, "skips_wildcard_import_with_comment_still_used", SkipMessages.UNUSED_IMPORTS_WILDCARD);
	}
}