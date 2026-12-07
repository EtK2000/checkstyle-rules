package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class PreferExactAssertionFixerTest {
	private final CheckstyleFixer fixer = new PreferExactAssertionFixer();

	@Test
	public void lineIndexOffTheBufferSkipsWithBounds() {
		final var lines = List.of("x");
		final var bounds = new SkipResult(SkipMessages.FIX_BOUNDS);
		assertEquals(bounds, fixer.fix(lines, lines.size(), 0));
		assertEquals(bounds, fixer.fix(lines, 7, 0));
		assertEquals(bounds, fixer.fix(lines, -1, 0));
	}
}