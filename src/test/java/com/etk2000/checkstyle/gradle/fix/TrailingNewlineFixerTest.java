package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class TrailingNewlineFixerTest {
	private final CheckstyleFixer fixer = new TrailingNewlineFixer();

	/** A file of nothing but newlines ({@code "\n\n"}) is reported on its second line. */
	@Test
	public void testAllBlankLines() {
		assertEquals(new FixResult(0, 2, List.of()), fixer.fix(List.of("", "", ""), 1, 0));
	}

	@Test
	public void testDeleteTrailingWhitespaceOnlyLine() {
		assertEquals(new FixResult(1, 2, List.of()), fixer.fix(List.of("class T {}", "\t", ""), 1, 0));
	}

	/** A reported file always ends in a blank line, so a buffer without one is a stale event. */
	@Test
	public void testNoTrailingBlankLineIsNoTarget() {
		for (var lines : List.of(List.<String>of(), List.of("a"), List.of("", "a")))
			assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, 0, 0), lines.toString());
	}
}