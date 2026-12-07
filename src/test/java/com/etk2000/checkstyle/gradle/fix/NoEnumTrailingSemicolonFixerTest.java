package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class NoEnumTrailingSemicolonFixerTest {
	private final CheckstyleFixer fixer = new NoEnumTrailingSemicolonFixer();

	@Test
	public void testRemoveSemicolonWithTrailingWhitespace() {
		assertEquals(new FixResult(0, 0, List.of("\tX")), fixer.fix(List.of("\tX;  "), 0, 2));
	}
}