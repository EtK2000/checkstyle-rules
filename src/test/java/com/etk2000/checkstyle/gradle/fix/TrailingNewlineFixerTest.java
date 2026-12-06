package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;

import org.junit.jupiter.api.Test;

public class TrailingNewlineFixerTest {
	private static final String TOPIC = "trailingnewline";

	private final CheckstyleFixer fixer = new TrailingNewlineFixer();

	@Test
	public void testAllBlankLines() throws Exception {
		assertSimpleFix(fixer, TOPIC, "all_blank_lines");
	}

	@Test
	public void testDeleteMultipleTrailingEmptyLines() throws Exception {
		assertSimpleFix(fixer, TOPIC, "delete_multiple_trailing_empty_lines");
	}

	@Test
	public void testDeleteSingleTrailingEmptyLine() throws Exception {
		assertSimpleFix(fixer, TOPIC, "delete_single_trailing_empty_line");
	}

	@Test
	public void testDeleteTrailingWhitespaceOnlyLine() throws Exception {
		assertSimpleFix(fixer, TOPIC, "delete_trailing_whitespace_only_line");
	}
}