package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class PreferDoWhileFixerTest {
	private final CheckstyleFixer fixer = new PreferDoWhileFixer();

	/**
	 * The fix of {@code x = a + b;} and a loop repeating it across two lines, every line indented
	 * {@code step} spaces per level and the continuation {@code continuation} spaces past the body's
	 * first line. Inline because NoSpaceIndent bars a space-indented line from every slice.
	 */
	@CheckReturnValue
	@Nonnull
	private FixAttempt fixSpaceIndented(int step, int continuation) {
		final var indent = " ".repeat(step);
		final var lines = List.of(
				"class C {",
				indent + "void m(int x, int a, int b, int i) {",
				indent.repeat(2) + "x = a + b;",
				indent.repeat(2) + "while (i < 10)",
				indent.repeat(3) + "x = a",
				indent.repeat(3) + " ".repeat(continuation) + "+ b;",
				indent + "}",
				"}"
		);
		return fixer.fix(lines, 3, lines.get(3).indexOf("while"));
	}

	@Test
	public void testBlockCommentKeepsItsSpacesPastAnUnevenShift() {
		final var lines = List.of(
				"class C {",
				"  void m(StringBuilder sb, String text, int i) {",
				"    sb.insert(0, text);",
				"    while (i < 10)",
				"      sb.insert(",
				"          /*",
				"           * position",
				"           */",
				"          0,",
				"          text",
				"      );",
				"  }",
				"}"
		);
		assertEquals(
				new FixResult(
						2,
						10,
						List.of(
								"\t\tdo {",
								"\t\t\tsb.insert(",
								"\t\t\t\t/*",
								"\t\t\t\t * position",
								"\t\t\t\t */",
								"\t\t\t\t0,",
								"\t\t\t\ttext",
								"\t\t\t);",
								"\t\t} while (i < 10);"
						)
				),
				fixer.fix(lines, 3, lines.get(3).indexOf("while"))
		);
	}

	@Test
	public void testFourSpaceIndentedBodyKeepsItsLinesInTabs() {
		assertEquals(
				new FixResult(2, 5, List.of("\t\tdo {", "\t\t\tx = a", "\t\t\t\t+ b;", "\t\t} while (i < 10);")),
				fixSpaceIndented(4, 4)
		);
	}

	@Test
	public void testSpacesPastAWholeTabRoundDown() {
		assertEquals(
				new FixResult(2, 5, List.of("\t\tdo {", "\t\t\tx = a", "\t\t\t\t+ b;", "\t\t} while (i < 10);")),
				fixSpaceIndented(4, 7)
		);
	}

	@Test
	public void testTwoSpaceIndentedBodyShiftsToTabs() {
		assertEquals(
				new FixResult(2, 5, List.of("\t\tdo {", "\t\t\tx = a", "\t\t\t\t+ b;", "\t\t} while (i < 10);")),
				fixSpaceIndented(2, 4)
		);
	}

	@Test
	public void testWhitespaceOnlyBodyLineIsEmptied() {
		final var lines = List.of(
				"class C {",
				"\tvoid m(StringBuilder sb, String text, int i) {",
				"\t\tsb.insert(0, text);",
				"\t\twhile (i < 10)",
				"\t\t\tsb.insert(",
				"\t\t\t\t\t0,",
				"\t\t\t",
				"\t\t\t\t\ttext",
				"\t\t\t);",
				"\t}",
				"}"
		);
		assertEquals(
				new FixResult(
						2,
						8,
						List.of(
								"\t\tdo {",
								"\t\t\tsb.insert(",
								"\t\t\t\t\t0,",
								"",
								"\t\t\t\t\ttext",
								"\t\t\t);",
								"\t\t} while (i < 10);"
						)
				),
				fixer.fix(lines, 3, lines.get(3).indexOf("while"))
		);
	}
}