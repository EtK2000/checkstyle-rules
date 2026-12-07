package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class TrailingWhitespaceFixerTest {
	private final CheckstyleFixer fixer = new TrailingWhitespaceFixer();

	@Test
	public void testBlankLineWithSpaces() {
		assertEquals(new FixResult(0, 0, List.of("")), fixer.fix(List.of("   "), 0, 0));
	}

	@Test
	public void testBlankLineWithTab() {
		assertEquals(new FixResult(0, 0, List.of("")), fixer.fix(List.of("\t"), 0, 0));
	}

	@Test
	public void testTrailingSpaces() {
		assertEquals(new FixResult(0, 0, List.of("\tint x = 5;")), fixer.fix(List.of("\tint x = 5;   "), 0, 11));
	}

	@Test
	public void testTrailingTab() {
		assertEquals(new FixResult(0, 0, List.of("\tint x = 5;")), fixer.fix(List.of("\tint x = 5;\t"), 0, 11));
	}
}