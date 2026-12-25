package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

public class FieldSortingFixerTest {
	private final CheckstyleFixer fixer = new FieldSortingFixer();

	@Nonnull
	@TempDir
	Path tempDir;

	/** Only constants sharing a line are an error; each on its own line is an order warning, which is never auto-fixed. */
	@Test
	public void testEnumConstantsOnTheirOwnLinesIsNoTarget() {
		assertEquals(
				new SkipResult(SkipMessages.FIX_NO_TARGET),
				fixer.fix(List.of("enum E {", "\tBETA,", "\tALPHA", "}"), 2, 1)
		);
	}

	@Test
	public void testInterfaceExplicitStaticFieldSortsWithImplicitOnes() {
		final var lines = List.of("interface I {", "\tstatic int ZETA = 2;", "\tint ALPHA = 1;", "}");
		assertEquals(
				new FixResult(1, 2, List.of("\tint ALPHA = 1;", "\tstatic int ZETA = 2;")), fixer.fix(lines, 2, 1)
		);
	}

	/** No blank line sets the static block apart, which EmptyLineSeparator rejects in a slice. */
	@Test
	public void testInterleavedAcrossStaticInitializerWithoutBlankLinesMoves() throws Exception {
		final var lines = List.of(
				"class T {",
				"\tstatic int zeta;",
				"\tstatic {",
				"\t\tSystem.out.println(\"init\");",
				"\t}",
				"\tstatic int alpha;",
				"}"
		);
		final var block = List.of("\tstatic {", "\t\tSystem.out.println(\"init\");", "\t}");
		final var sorted = new ArrayList<>(List.of("\tstatic int alpha;", "\tstatic int zeta;"));
		sorted.addAll(block);
		assertEquals(new FixResult(1, 5, sorted), fixer.fix(lines, 5, 1));

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var merged = new ArrayList<>(List.of("class T {", "\tstatic int alpha, zeta;"));
		merged.addAll(block);
		merged.add("}");
		assertEquals(String.join("\n", merged), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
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
		assertEquals(
				new SkipResult(SkipMessages.FIX_NO_TARGET),
				fixer.fix(List.of("class T {", "\tint alpha, beta;", "}"), 1, 1)
		);
	}

	@Test
	public void testSingleNameFieldIsNoTarget() {
		assertEquals(
				new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(List.of("class T {", "\tint alpha;", "}"), 1, 1)
		);
	}

	/** A stale position, as when an earlier fix in the pass sorted the group: the rebuild reproduces the source. */
	@Test
	public void testSortedGroupIsNoTarget() {
		assertEquals(
				new SkipResult(SkipMessages.FIX_NO_TARGET),
				fixer.fix(List.of("class T {", "\tint alpha;", "\tString beta;", "}"), 2, 1)
		);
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