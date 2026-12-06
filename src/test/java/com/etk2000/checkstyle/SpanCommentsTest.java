package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class SpanCommentsTest {
	private static final String ESCAPED_LINE_BREAK = "\\" + "u000A";

	/** The one-line span of {@code line} from {@code from} to its end, or to the end of {@code to} when that is not empty. */
	@CheckReturnValue
	@Nonnull
	private static TextSpan spanOf(@Nonnull String line, @Nonnull String from, @Nonnull String to) {
		final var end = to.isEmpty() ? line.length() : line.indexOf(to) + to.length();
		return new TextSpan(new TextPos(0, line.indexOf(from)), new TextPos(0, end));
	}

	@Test
	public void insideIgnoresACommentMarkerInAStringLiteral() {
		final var line = "\tf(\"/* x */\", y); // z";
		assertEquals(List.of("// z"), SpanComments.inside(List.of(line), spanOf(line, "f(", ""), List.of()));
	}

	@Test
	public void insideListsABlockCommentCarriedAcrossLinesOncePerLine() {
		final var lines = List.of("\tf(x /* a", "\t b */);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertEquals(List.of("/* a", "\t b */"), SpanComments.inside(lines, span, List.of()));
	}

	@Test
	public void insideListsALineCommentFromAKeptRegionButNotABlockComment() {
		final var line = "\tf(/* a */ x, // b";
		final var kept = spanOf(line, "/* a */", "");
		assertEquals(List.of("// b"), SpanComments.inside(List.of(line), spanOf(line, "f(", ""), List.of(kept)));
	}

	@Test
	public void mergeDropsCommentsWithoutContent() {
		assertEquals("", SpanComments.merge(List.of("/**/", "//", "/***/")));
	}

	@Test
	public void mergeOfNoCommentsIsEmpty() {
		assertEquals("", SpanComments.merge(List.of()));
	}

	@Test
	public void mergeStripsTheStarsOfADocComment() {
		assertEquals("// doc more", SpanComments.merge(List.of("/** doc */", "/* more */")));
	}

	@Test
	public void relocateKeepsALoneBlockDirectiveEndingTheLine() {
		final var line = "\tf(x); /* NOSONAR */";
		assertEquals("// NOSONAR", SpanComments.relocate(List.of(line), spanOf(line, "f(", ""), List.of()));
	}

	/** The rewrite keeps the last line's code as written, so the directive still trails exactly that code. */
	@Test
	public void relocateKeepsALoneDirectiveEndingAMultiLineSpanWhoseLastLineStays() {
		final var lines = List.of("\tf(x,", "\ty); // NOSONAR");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertEquals("// NOSONAR", SpanComments.relocate(lines, span, List.of(), "g(x,\ny);"));
	}

	@Test
	public void relocateKeepsALoneLineDirectiveEndingTheLine() {
		final var line = "\tf(x); // NOSONAR";
		assertEquals("// NOSONAR", SpanComments.relocate(List.of(line), spanOf(line, "f(", ""), List.of()));
	}

	@Test
	public void relocateKeepsALoneRangeDirectiveEndingAMultiLineSpanWhoseLastLineStays() {
		final var lines = List.of("\tf(x,", "\ty); // CHECKSTYLE:OFF");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertEquals("// CHECKSTYLE:OFF", SpanComments.relocate(lines, span, List.of(), "g(x,\ny);"));
	}

	@Test
	public void relocateMergesPlainComments() {
		final var lines = List.of("\tf(x, /* a */", "\ty); // b");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertEquals("// a b", SpanComments.relocate(lines, span, List.of()));
	}

	@Test
	public void relocateRefusesADirectiveAheadOfCode() {
		final var line = "\tf(/* NOSONAR */ x);";
		assertNull(SpanComments.relocate(List.of(line), spanOf(line, "f(", ""), List.of()));
	}

	@Test
	public void relocateRefusesADirectiveBesideAnotherComment() {
		final var line = "\tf(x); /* why */ // NOSONAR";
		assertNull(SpanComments.relocate(List.of(line), spanOf(line, "f(", ""), List.of()));
	}

	@Test
	public void relocateRefusesADirectiveBesideAnotherCommentOnAMultiLineSpan() {
		final var lines = List.of("\tf(x, /* why */", "\ty); // NOSONAR");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertNull(SpanComments.relocate(lines, span, List.of(), "g(x,\ny);"));
	}

	/** The span ends at the comment, but code past it stays on the line, after the trailing comment's place. */
	@Test
	public void relocateRefusesADirectiveEndingTheSpanBeforeCode() {
		final var line = "\tf(x /* NOSONAR */); g();";
		assertNull(SpanComments.relocate(List.of(line), spanOf(line, "f(", "*/"), List.of()));
	}

	@Test
	public void relocateRefusesALoneDirectiveEndingAMultiLineSpan() {
		final var lines = List.of("\tf(x,", "\ty); // NOSONAR");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertNull(SpanComments.relocate(lines, span, List.of()));
	}

	/** Folded onto one line, the directive would cover {@code x} as well, which it was not written beside. */
	@Test
	public void relocateRefusesALoneDirectiveEndingAMultiLineSpanTheRewriteFolds() {
		final var lines = List.of("\tf(x,", "\ty); // NOSONAR");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertNull(SpanComments.relocate(lines, span, List.of(), "g(x, y);"));
	}

	/** Merged into a line comment, the escape would end it and turn {@code b} into code. */
	@Test
	public void relocateRefusesALoneEscapedLineBreakEndingTheLine() {
		final var line = "\tf(x); /* a " + ESCAPED_LINE_BREAK + " b */";
		assertNull(SpanComments.relocate(List.of(line), spanOf(line, "f(", ""), List.of()));
	}
}