package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class UpperEllFixerTest {
	private final CheckstyleFixer fixer = new UpperEllFixer();

	@Test
	public void testLiteralAtLineStartIsFixed() {
		assertEquals(new FixResult(0, 0, List.of("3000000000L;")), fixer.fix(List.of("3000000000l;"), 0, 0));
	}

	@Test
	public void testSupplementaryIdentifierEndingInDigitLIsStale() {
		final var line = "long " + Character.toString(0x1D400) + "1l = 3000000000l;";
		assertEquals(new SkipResult(SkipMessages.UPPER_ELL_SKIP_CONSTRUCT_CHANGED), fixer.fix(List.of(line), 0, 7));
	}
}