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
	public void insideLeavesOutABlockCommentAKeptRegionSpansAcrossLines() {
		final var lines = List.of("\tf(/* a", "\t // b */ x);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		final var kept = new TextSpan(new TextPos(0, 3), new TextPos(1, lines.get(1).indexOf("*/") + 2));
		assertEquals(List.of(), SpanComments.inside(lines, span, List.of(kept)));
	}

	/** The kept block comment's second line starts with {@code //}, which is its text, not a line comment. */
	@Test
	public void insideLeavesOutAnUnindentedLineOfABlockCommentAKeptRegionSpans() {
		final var lines = List.of("\tf(/* a", "// b */ x);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		final var kept = new TextSpan(new TextPos(0, 3), new TextPos(1, lines.get(1).indexOf("*/") + 2));
		assertEquals(List.of(), SpanComments.inside(lines, span, List.of(kept)));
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
	public void insideListsEachLineOfABlockCommentSpanningThreeLines() {
		final var lines = List.of("\tf(x /* a", "\t middle", "\t b */);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(2, lines.get(2).length()));
		assertEquals(List.of("/* a", "\t middle", "\t b */"), SpanComments.inside(lines, span, List.of()));
	}

	@Test
	public void insideOnOneLineIgnoresACommentMarkerInAStringLiteral() {
		final var line = "\tf(\"/* x */\", y); // z";
		assertEquals(List.of("// z"), SpanComments.insideOnOneLine(List.of(line), spanOf(line, "f(", "")));
	}

	@Test
	public void insideOnOneLineJoinsABlockCommentWrittenAcrossLines() {
		final var lines = List.of("\tf(x /* first", "", "\t second */y);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(2, lines.get(2).length()));
		assertEquals(List.of("/* first second */"), SpanComments.insideOnOneLine(lines, span));
	}

	@Test
	public void insideOnOneLineKeepsALineCommentMarkerInsideABlockCommentAsItsText() {
		final var lines = List.of("\tf(x /* a", "\t // b */y);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertEquals(List.of("/* a // b */"), SpanComments.insideOnOneLine(lines, span));
	}

	@Test
	public void insideOnOneLineListsEveryCommentInSourceOrder() {
		final var lines = List.of("\tf(x /* a", "\t b */, /* c */ y, // d", "\t z);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(2, lines.get(2).length()));
		assertEquals(List.of("/* a b */", "/* c */", "// d"), SpanComments.insideOnOneLine(lines, span));
	}

	@Test
	public void insideOnOneLineSkipsAWhitespaceOnlyLineInsideABlockComment() {
		final var lines = List.of("\tf(x /* first", "\t ", "\t second */y);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(2, lines.get(2).length()));
		assertEquals(List.of("/* first second */"), SpanComments.insideOnOneLine(lines, span));
	}

	@Test
	public void mergeDropsCommentsWithoutContent() {
		assertEquals("", SpanComments.merge(List.of("/**/", "//", "/***/")));
	}

	@Test
	public void mergeKeepsALineCommentMarkerOnALaterLineOfABlockCommentAsText() {
		assertEquals("// advance // until done", SpanComments.merge(List.of("/* advance", "\t // until done */")));
	}

	@Test
	public void mergeOfNoCommentsIsEmpty() {
		assertEquals("", SpanComments.merge(List.of()));
	}

	@Test
	public void mergeStripsTheDelimitersOfEachLineOfABlockComment() {
		assertEquals("// a middle b", SpanComments.merge(List.of("/* a", "\t * middle", "\t b */")));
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

	@Test
	public void relocateRefusesARegionMarker() {
		final var lines = List.of("\tf(x, // region Tuning", "\ty);");
		final var span = new TextSpan(new TextPos(0, 1), new TextPos(1, lines.get(1).length()));
		assertNull(SpanComments.relocate(lines, span, List.of()));
	}
}