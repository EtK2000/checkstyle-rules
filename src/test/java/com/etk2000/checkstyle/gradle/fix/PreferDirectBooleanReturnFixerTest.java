package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class PreferDirectBooleanReturnFixerTest {
	private static final String TOPIC = "preferdirectbooleanreturn";

	private final CheckstyleFixer fixer = new PreferDirectBooleanReturnFixer();

	@Test
	public void testBracedBodyTruncated() throws Exception {
		assertSkipResult(fixer, TOPIC, "braced_body_truncated", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testBracedElseTruncated() throws Exception {
		assertSkipResult(fixer, TOPIC, "braced_else_truncated", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testEmptyConditionSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "empty_condition_skipped", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testIfWithoutOpenParen() throws Exception {
		assertSkipResult(fixer, TOPIC, "if_without_open_paren", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testMultilineCloseParenNeverFound() throws Exception {
		assertSkipResult(fixer, TOPIC, "multiline_close_paren_never_found", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testMultilineUnicodeEscapeInCondSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "multiline_unicode_escape_in_cond_skipped", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testMultilineUnterminatedBlockCommentSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "multiline_unterminated_block_comment_skipped", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testNextLineBodyNoBodyLineSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "next_line_body_no_body_line_skipped", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testUnicodeEscapeInCondSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "unicode_escape_in_cond_skipped", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testUnterminatedBlockCommentInCondSkipped() throws Exception {
		assertSkipResult(fixer, TOPIC, "unterminated_block_comment_in_cond_skipped", SkipMessages.FIX_UNPARSEABLE);
	}
}