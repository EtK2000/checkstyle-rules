package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class BlankLineAfterClassBraceFixerTest {
	private final CheckstyleFixer fixer = new BlankLineAfterClassBraceFixer();

	@Test
	public void testDeleteMixedWhitespaceBlanks() {
		final var lines = List.of("class T {", "", "\t", "  ", "\tint x;", "}");
		assertEquals(new FixResult(1, 3, List.of()), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testDeleteMultipleBlanksAfterClassBrace() {
		final var lines = List.of("class T {", "", "", "\tint x;", "}");
		assertEquals(new FixResult(1, 2, List.of()), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testDeleteWhitespaceOnlyBlank() {
		final var lines = List.of("class T {", "\t", "\tint x;", "}");
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testMultiLineDeclaration() {
		final var lines = List.of("class T", "\t\textends Thread {", "", "\tint x;", "}");
		assertEquals(new FixResult(2, 2, List.of()), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testSkipBraceInsideTextBlock() {
		final var lines =
				List.of("class T {", "\tString json = \"\"\"", "\t\tclass X {", "", "\t\t}", "\t\t\"\"\";", "}");
		assertEquals(new SkipResult(SkipMessages.BLANK_LINE_SKIP_TEXT_BLOCK), fixer.fix(lines, 2, 0));
	}
}