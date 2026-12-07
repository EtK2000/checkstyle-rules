package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class BlankLineBeforeClosingBraceFixerTest {
	private final CheckstyleFixer fixer = new BlankLineBeforeClosingBraceFixer();

	/** Three blank lines are reported on the second, so the run extends both up and down from it. */
	@Test
	public void testDeleteWhenLineIndexIsBlankTriple() {
		final var lines = List.of("class T {", "\tint x;", "", "", "", "}");
		assertEquals(new FixResult(2, 4, List.of()), fixer.fix(lines, 3, 0));
	}

	@Test
	public void testDeleteWhitespaceOnlyBeforeCloseBrace() {
		final var lines = List.of("class T {", "\tint x;", "\t", "}");
		assertEquals(new FixResult(2, 2, List.of()), fixer.fix(lines, 1, 0));
	}
}