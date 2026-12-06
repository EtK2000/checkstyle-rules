package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class BlankLineAfterBreakFixerTest {
	private static final String TOPIC = "blanklineafterbreak";

	private final CheckstyleFixer fixer = new BlankLineAfterBreakFixer();

	@Test
	public void testAlreadyHasBlankLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "already_has_blank_line", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testInsertBlankAfterSemicolonPastWhitespaceOnlyLines() {
		final var lines = List.of("\t\t\t\tbreak", "\t\t\t\t", "", "\t\t\t\t;", "\t\t\tcase 2:");
		assertEquals(new FixResult(4, 3, List.of("")), fixer.fix(lines, 0, 4));
	}

	@Test
	public void testInsertBlankBeforeDefault() throws Exception {
		// can't migrate: BlankLineAfterBreak is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "insert_blank_before_default");
	}

	@Test
	public void testInsertBlankBelowTextBlock() throws Exception {
		// can't migrate: BlankLineAfterBreak is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "insert_blank_below_text_block");
	}

	@Test
	public void testNoNextLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_next_line", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testSkipBreakInsideTextBlock() throws Exception {
		assertSkipResult(fixer, TOPIC, "skip_break_inside_text_block", SkipMessages.BLANK_LINE_SKIP_TEXT_BLOCK);
	}
}