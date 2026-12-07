package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class NoArrayTrailingCommaFixerTest {
	private final CheckstyleFixer fixer = new NoArrayTrailingCommaFixer();

	@Test
	public void testRemoveTrailingCommaWithTrailingWhitespace() {
		assertEquals(new FixResult(0, 0, List.of("\t1")), fixer.fix(List.of("\t1,  "), 0, 2));
	}
}