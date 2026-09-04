package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

/**
 * The positions no located cast can be classified at. All four buffers are bare statements that do
 * not parse as a compilation unit, so the AST prologue refuses before any of the shapes their names
 * describe is reached; they pin that one refusal rather than four.
 */
public class PreferLiteralSuffixFixerTest {
	private static final String TOPIC = "preferliteralsuffix";

	private final CheckstyleFixer fixer = new PreferLiteralSuffixFixer();

	@Test
	public void testColumnNotOpenParen() throws Exception {
		assertSkipResult(fixer, TOPIC, "column_not_open_paren", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testForwardSubjectAtEol() throws Exception {
		assertSkipResult(fixer, TOPIC, "forward_subject_at_eol", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testMalformedCastNoExpression() throws Exception {
		assertSkipResult(fixer, TOPIC, "malformed_cast_no_expression", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testStaleColumnAfterSiblingFix() throws Exception {
		assertSkipResult(fixer, TOPIC, "stale_column_after_sibling_fix", SkipMessages.FIX_UNPARSEABLE);
	}
}