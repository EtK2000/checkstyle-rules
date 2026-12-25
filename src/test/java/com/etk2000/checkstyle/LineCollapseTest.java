package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.gradle.fix.LineLength.DEFAULT_MAX_LINE_LENGTH;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Direct tests for {@link LineCollapse}, whose line array is a caller-supplied parameter: the bounds
 * guards and the tight-versus-loose join divergence are not reachable from the AST-derived spans the
 * check and the move planners pass.
 */
public class LineCollapseTest {
	private static final String[] LINES = {"alpha", "beta", "gamma", "delta"};

	@Test
	public void fitsOnOneLineAcceptsToLineAtEnd() {
		assertTrue(LineCollapse.fitsOnOneLine(LINES, 1, LINES.length, DEFAULT_MAX_LINE_LENGTH));
	}

	/**
	 * The joiners emit the raw lines, comments included, so a comment has to count against the limit
	 * here.
	 */
	@Test
	public void fitsOnOneLineCountsCommentWidth() {
		final var head = "alpha";
		final var code = "x".repeat(DEFAULT_MAX_LINE_LENGTH - head.length() - 1);
		assertTrue(LineCollapse.fitsOnOneLine(new String[]{head, code}, 1, 2, DEFAULT_MAX_LINE_LENGTH));
		assertFalse(LineCollapse.fitsOnOneLine(
				new String[]{head, code + " // and now it is too wide"}, 1, 2, DEFAULT_MAX_LINE_LENGTH
		));
	}

	/** {@code alpha} and {@code beta} join to {@code "alpha beta"}, ten columns, loose or tight. */
	@Test
	public void fitsOnOneLineHonoursTheGivenLimit() {
		final String[] lines = {"alpha", "beta"};
		assertTrue(LineCollapse.fitsOnOneLine(lines, 1, 2, 10));
		assertFalse(LineCollapse.fitsOnOneLine(lines, 1, 2, 9));
		assertTrue(LineCollapse.fitsOnOneLine(lines, 1, 2, true, 10));
		assertFalse(LineCollapse.fitsOnOneLine(lines, 1, 2, true, 9));
	}

	@Test
	public void fitsOnOneLineRejectsFromLineAfterToLine() {
		assertFalse(LineCollapse.fitsOnOneLine(LINES, 3, 2, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void fitsOnOneLineRejectsFromLineBelowOne() {
		assertFalse(LineCollapse.fitsOnOneLine(LINES, 0, 2, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void fitsOnOneLineRejectsToLinePastEnd() {
		assertFalse(LineCollapse.fitsOnOneLine(LINES, 1, LINES.length + 1, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void fitsOnOneLineSingleLineSpanFits() {
		assertTrue(LineCollapse.fitsOnOneLine(LINES, 1, 1, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void tightModeSkipsBlankLineLooseModeSpendsColumns() {
		// sized to exactly the line limit under the tight join, so one column over under the loose one
		final var head = "alpha";
		final var pad = "x".repeat(DEFAULT_MAX_LINE_LENGTH - head.length() - 1);
		final String[] lines = {head, "", pad};
		assertTrue(LineCollapse.fitsOnOneLine(lines, 1, 3, true, DEFAULT_MAX_LINE_LENGTH));
		assertFalse(LineCollapse.fitsOnOneLine(lines, 1, 3, DEFAULT_MAX_LINE_LENGTH));
	}
}