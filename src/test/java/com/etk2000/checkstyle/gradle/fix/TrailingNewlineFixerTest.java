package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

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

	/** A reported file always ends in a blank line, so a buffer without one is a stale event. */
	@Test
	public void testNoTrailingBlankLineIsNoTarget() {
		for (var lines : List.of(List.<String>of(), List.of("a"), List.of("", "a")))
			assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, 0, 0), lines.toString());
	}
}