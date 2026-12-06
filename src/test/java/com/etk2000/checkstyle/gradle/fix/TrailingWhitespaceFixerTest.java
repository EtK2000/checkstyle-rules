package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class TrailingWhitespaceFixerTest {
	private static final String TOPIC = "trailingwhitespace";

	private final CheckstyleFixer fixer = new TrailingWhitespaceFixer();

	@Test
	public void testBlankLineWithSpaces() throws Exception {
		// can't migrate: backing check is RegexpSingleline (AbstractFileSetCheck), not an AbstractCheck, assertCaseFix requires Class<? extends AbstractCheck>
		assertSimpleFix(fixer, TOPIC, "blank_line_with_spaces");
	}

	@Test
	public void testBlankLineWithTab() throws Exception {
		// can't migrate: backing check is RegexpSingleline (AbstractFileSetCheck), not an AbstractCheck, assertCaseFix requires Class<? extends AbstractCheck>
		assertSimpleFix(fixer, TOPIC, "blank_line_with_tab");
	}

	@Test
	public void testLineIndexOffTheBufferIsBounds() {
		final var lines = List.of("int x = 5; ");
		for (var lineIndex : new int[]{-1, lines.size()})
			assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), fixer.fix(lines, lineIndex, 0), "lineIndex " + lineIndex);
	}

	/** The one line is both index 0 and the last index. */
	@Test
	public void testLineIndexOnTheBufferIsInRange() {
		assertEquals(new FixResult(0, 0, List.of("int x = 5;")), fixer.fix(List.of("int x = 5; "), 0, 0));
	}

	@Test
	public void testNoTrailingWhitespace() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_trailing_whitespace", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testTrailingSpaces() throws Exception {
		// can't migrate: backing check is RegexpSingleline (AbstractFileSetCheck), not an AbstractCheck, assertCaseFix requires Class<? extends AbstractCheck>
		assertSimpleFix(fixer, TOPIC, "trailing_spaces");
	}

	@Test
	public void testTrailingTab() throws Exception {
		// can't migrate: backing check is RegexpSingleline (AbstractFileSetCheck), not an AbstractCheck, assertCaseFix requires Class<? extends AbstractCheck>
		assertSimpleFix(fixer, TOPIC, "trailing_tab");
	}
}