package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class DoubleBlankLineFixerTest {
	private final CheckstyleFixer fixer = new DoubleBlankLineFixer();

	@Test
	public void testWhitespaceOnlyLinesCollapsed() {
		final var lines = List.of("class T {", "\tint x;", "\t", "   ", "\tint y;", "}");
		assertEquals(new FixResult(3, 3, List.of()), fixer.fix(lines, 1, 0));
	}
}