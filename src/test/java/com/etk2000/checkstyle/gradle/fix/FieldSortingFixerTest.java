package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

public class FieldSortingFixerTest {
	private static final String TOPIC = "fieldsorting";

	private final CheckstyleFixer fixer = new FieldSortingFixer();

	@Test
	public void testByteOrderMarkBufferFixedLikePlain() {
		final var body = List.of("\tint zeta;", "\tint alpha;", "}");
		final var plain = new ArrayList<>(List.of("class T {"));
		plain.addAll(body);
		final var marked = new ArrayList<>(List.of((char) 0xFEFF + "class T {"));
		marked.addAll(body);
		assertEquals(new FixResult(1, 2, List.of("\tint alpha, zeta;")), fixer.fix(plain, 2, 1));
		assertEquals(new FixResult(1, 2, List.of("\tint alpha, zeta;")), fixer.fix(marked, 2, 1));
	}

	@Test
	public void testByteOrderMarkKeptOnARewriteOfTheFirstLine() {
		final var body = List.of("\tBETA, ALPHA", "}");
		final var plain = new ArrayList<>(List.of("enum E {"));
		plain.addAll(body);
		final var marked = new ArrayList<>(List.of((char) 0xFEFF + "enum E {"));
		marked.addAll(body);
		assertEquals(new FixResult(0, 1, List.of("enum E {", "\tBETA,", "\tALPHA")), fixer.fix(plain, 1, 7));
		assertEquals(new FixResult(0, 1, List.of((char) 0xFEFF + "enum E {", "\tBETA,", "\tALPHA")), fixer.fix(marked, 1, 7));
	}

	@Test
	public void testByteOrderMarkLineColumnCountsWithoutTheMark() {
		final var skip = new SkipResult(SkipMessages.FIELD_SORTING_SKIP_SHARED_LINE);
		assertEquals(skip, fixer.fix(List.of("class T { int zeta;", "\tint alpha;", "}"), 0, 10));
		assertEquals(skip, fixer.fix(List.of((char) 0xFEFF + "class T { int zeta;", "\tint alpha;", "}"), 0, 11));
	}

	/** Column 0 is the mark itself, which carries no code, so it reads as the plain line's first column. */
	@Test
	public void testByteOrderMarkLineColumnZeroIsTheLineStart() {
		final var noTarget = new SkipResult(SkipMessages.FIX_NO_TARGET);
		assertEquals(noTarget, fixer.fix(List.of("class T { int zeta;", "\tint alpha;", "}"), 0, 0));
		assertEquals(noTarget, fixer.fix(List.of((char) 0xFEFF + "class T { int zeta;", "\tint alpha;", "}"), 0, 0));
	}

	/** Only constants sharing a line are an error; each on its own line is an order warning, which is never auto-fixed. */
	@Test
	public void testEnumConstantsOnTheirOwnLinesIsNoTarget() {
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(List.of("enum E {", "\tBETA,", "\tALPHA", "}"), 2, 1));
	}

	@Test
	public void testFieldUnparseableBuffer() throws Exception {
		assertSkipResult(fixer, TOPIC, "field_unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testInterfaceExplicitStaticFieldSortsWithImplicitOnes() {
		final var lines = List.of("interface I {", "\tstatic int ZETA = 2;", "\tint ALPHA = 1;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint ALPHA = 1;", "\tstatic int ZETA = 2;")), fixer.fix(lines, 2, 1));
	}

	@CsvSource(delimiter = '|', quoteCharacter = '#', value = {
			"B(1, 2)|-1",
			"B(1, 2),|7",
			"),|1",
			"ALPHA;|5",
			"INSTANCE { x, y }|-1",
			"B(\"x, y\"),|9",
			"ALPHA, // x, y|5",
			"A /* , */;|9",
			"A, /*|1",
			"B(','),|6",
			"A = \"\\\"\", B;|11",
			"A = '\\'', B;|11",
			"}, x;|4",
			"A \",\"|-1",
			"A ','|-1",
			"A /* , */|-1"
	})
	@ParameterizedTest
	public void testLastTerminalSepIndex(@Nonnull String input, int expected) {
		assertEquals(expected, FieldSortingFixer.lastTerminalSepIndex(input));
	}

	/** A stale position, as when an earlier fix in the pass sorted the names: the rebuild reproduces the source. */
	@Test
	public void testNamesAlreadyInOrderIsNoTarget() {
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(List.of("class T {", "\tint alpha, beta;", "}"), 1, 1));
	}

	@Test
	public void testSingleNameFieldIsNoTarget() {
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(List.of("class T {", "\tint alpha;", "}"), 1, 1));
	}

	/** A stale position, as when an earlier fix in the pass sorted the group: the rebuild reproduces the source. */
	@Test
	public void testSortedGroupIsNoTarget() {
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(List.of("class T {", "\tint alpha;", "\tString beta;", "}"), 2, 1));
	}

	@Test
	public void testStripCommentsAndStringsBlockComment() {
		assertEquals("     ", JavaLineScanner.stripCommentsAndStrings("/*x*/", LexerState.NONE));
	}

	@Test
	public void testStripCommentsAndStringsIncomingBlockCommentState() {
		assertEquals("     end", JavaLineScanner.stripCommentsAndStrings("abc*/end", new LexerState(true, false)));
	}

	@Test
	public void testStripCommentsAndStringsIncomingTextBlockState() {
		assertEquals("      end", JavaLineScanner.stripCommentsAndStrings("abc\"\"\"end", new LexerState(false, true)));
	}

	@Test
	public void testStripCommentsAndStringsLineComment() {
		assertEquals("a   ", JavaLineScanner.stripCommentsAndStrings("a//x", LexerState.NONE));
	}

	@Test
	public void testStripCommentsAndStringsStringLiteral() {
		assertEquals("\"   \"", JavaLineScanner.stripCommentsAndStrings("\"abc\"", LexerState.NONE));
	}
}