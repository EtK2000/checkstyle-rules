package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class BlankLineAfterBreakFixerTest {
	private final CheckstyleFixer fixer = new BlankLineAfterBreakFixer();

	@Test
	public void testInsertBlankAfterSemicolonPastWhitespaceOnlyLines() {
		final var lines = List.of("\t\t\t\tbreak", "\t\t\t\t", "", "\t\t\t\t;", "\t\t\tcase 2:");
		assertEquals(new FixResult(4, 3, List.of("")), fixer.fix(lines, 0, 4));
	}

	@Test
	public void testSkipBreakInsideTextBlock() {
		final var lines =
				List.of("class T {", "\tString code = \"\"\"", "\t\t\tbreak;", "\t\t\tcase 2:", "\t\t\"\"\";", "}");
		assertEquals(new SkipResult(SkipMessages.BLANK_LINE_SKIP_TEXT_BLOCK), fixer.fix(lines, 2, 0));
	}
}