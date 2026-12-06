package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class DoubleBlankLineFixerTest {
	private static final String TOPIC = "doubleblankline";

	private final CheckstyleFixer fixer = new DoubleBlankLineFixer();

	@Test
	public void testCollapseBlankInsideBlockComment() throws Exception {
		// can't migrate: NoDoubleBlankLines is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "collapse_blank_inside_block_comment");
	}

	@Test
	public void testCollapseDoubleBlankToSingle() throws Exception {
		// can't migrate: NoDoubleBlankLines is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "collapse_double_blank_to_single");
	}

	@Test
	public void testCollapseTripleBlankToSingle() throws Exception {
		// can't migrate: NoDoubleBlankLines is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "collapse_triple_blank_to_single");
	}

	@Test
	public void testLastLineNoBlankAfter() throws Exception {
		assertSkipResult(fixer, TOPIC, "last_line_no_blank_after", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testLineIndexOffTheBufferIsBounds() {
		final var lines = List.of("int x;", "", "", "int y;");
		for (var lineIndex : new int[]{-1, lines.size()})
			assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), fixer.fix(lines, lineIndex, 0), "lineIndex " + lineIndex);
	}

	@Test
	public void testLineIndexOnTheBufferIsInRange() {
		final var lines = List.of("int x;", "", "", "int y;");
		assertEquals(new FixResult(2, 2, List.of()), fixer.fix(lines, 0, 0));
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lines.size() - 1, 0));
	}

	@Test
	public void testNextLineNotBlank() throws Exception {
		assertSkipResult(fixer, TOPIC, "next_line_not_blank", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testSingleBlankNotFixed() throws Exception {
		assertSkipResult(fixer, TOPIC, "single_blank_not_fixed", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testSkipBlankInsideTextBlock() throws Exception {
		assertSkipResult(fixer, TOPIC, "skip_blank_inside_text_block", SkipMessages.BLANK_LINE_SKIP_TEXT_BLOCK);
	}

	@Test
	public void testWhitespaceOnlyLinesCollapsed() throws Exception {
		// can't migrate: NoDoubleBlankLines is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "whitespace_only_lines_collapsed");
	}
}