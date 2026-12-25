package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class NoBlankLineBetweenSingleCasesFixerTest {
	private final CheckstyleFixer fixer = new NoBlankLineBetweenSingleCasesFixer();

	@Test
	public void testBlankLinesWithWhitespace() {
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(List.of("\t\t\treturn 1;", "\t", "\t\tcase B:"), 2, 0));
	}

	@Test
	public void testBlankOnlyInsideCommentIsStale() {
		final var lines = List.of("\t\t\treturn 1;", "\t\t/* note", "", "\t\tmore */", "\t\tcase B:");
		assertEquals(new SkipResult(SkipMessages.NO_BLANK_CASES_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 4, 0));
	}

	@Test
	public void testBlankOnlyInsideCommentOpenedAboveGapIsStale() {
		final var lines = List.of("\t\t\treturn 1; /* note", "", "\t\tmore */", "\t\tcase B:");
		assertEquals(new SkipResult(SkipMessages.NO_BLANK_CASES_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 3, 0));
	}

	@Test
	public void testGapReachingBufferStartIsRemoved() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("", "\t\tcase B:"), 1, 0));
	}

	@Test
	public void testMixedBlankAndWhitespaceLines() {
		final var lines = List.of("\t\t\treturn 1;", "", "   ", "\t", "\t\tcase B:");
		assertEquals(new FixResult(1, 3, List.of()), fixer.fix(lines, 4, 0));
	}

	@Test
	public void testRemoveMultipleBlankLines() {
		final var lines = List.of("\t\t\treturn 1;", "", "", "", "\t\tcase B:");
		assertEquals(new FixResult(1, 3, List.of()), fixer.fix(lines, 4, 0));
	}

	@Test
	public void testWhitespaceOnlyLinesInsideCommentAreKept() {
		final var lines = List.of("\t\t\treturn 1;", "", "\t\t/* note", "\t\t\t", "   ", "\t\tmore */", "\t\tcase B:");
		assertEquals(
				new FixResult(1, 5, List.of("\t\t/* note", "\t\t\t", "   ", "\t\tmore */")), fixer.fix(lines, 6, 0)
		);
	}
}