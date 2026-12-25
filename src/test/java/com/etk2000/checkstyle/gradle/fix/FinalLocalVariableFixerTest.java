package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class FinalLocalVariableFixerTest {
	private static final int STATEMENT_LINE = 4;

	/**
	 * {@code statement} as the only statement of a method, in a buffer that parses. The shapes here
	 * are multi-statement lines that no lint-clean slice can carry, not unparseable ones.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> body(@Nonnull String statement) {
		return List.of("class T", "{", "\tvoid m()", "\t{", statement, "\t}", "}");
	}

	private final CheckstyleFixer fixer = new FinalLocalVariableFixer();

	@Test
	public void testAlreadyFinalDeclPrecededByStatementSkips() {
		final var line = "\t\tx = 1; final int y = 0;";
		final var result = assertInstanceOf(SkipResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(SkipMessages.FINAL_LOCAL_ALREADY_FINAL, result.reason());
	}

	@Test
	public void testBlankLineOutOfBoundsColumn() {
		assertEquals(
				SkipMessages.FINAL_LOCAL_SKIP_CONSTRUCT_CHANGED,
				assertInstanceOf(SkipResult.class, fixer.fix(body(""), STATEMENT_LINE, 5)).reason()
		);
	}

	@Test
	public void testBoundaryCharInBlockCommentNotTreatedAsBoundary() {
		final var line = "\t\t/* } */ foo(); int y = 0;";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\t/* } */ foo(); final int y = 0;"), result.replacement());
	}

	@Test
	public void testDeclAfterCloseBraceOnSameLineInsertsFinalBeforeType() {
		final var line = "\t\tif (b) {} int y = 0;";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\tif (b) {} final int y = 0;"), result.replacement());
	}

	@Test
	public void testDeclAfterOpenBraceOnSameLineInsertsFinalBeforeType() {
		final var line = "\t\tif (b) { int y = 0; }";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\tif (b) { final int y = 0; }"), result.replacement());
	}

	@Test
	public void testDeclPrecededByStatementOnSameLineInsertsFinalBeforeType() {
		final var line = "\t\tx = 1; int y = 0;";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\tx = 1; final int y = 0;"), result.replacement());
	}

	@Test
	public void testInvalidColumnOnNonBlankLineSkips() {
		final var line = "\t\tint y = 0;";
		assertEquals(
				SkipMessages.FINAL_LOCAL_SKIP_CONSTRUCT_CHANGED,
				assertInstanceOf(SkipResult.class, fixer.fix(body(line), STATEMENT_LINE, -1)).reason()
		);
		assertEquals(
				SkipMessages.FINAL_LOCAL_SKIP_CONSTRUCT_CHANGED,
				assertInstanceOf(SkipResult.class, fixer.fix(body(line), STATEMENT_LINE, line.length() + 5)).reason()
		);
	}

	@Test
	public void testLineStartDeclInsertsFinalAfterIndent() {
		final var line = "\t\tint y = 0;";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\tfinal int y = 0;"), result.replacement());
	}

	@Test
	public void testMultilineTypeAnchorsOnTheTypesFirstLine() {
		final var lines = List.of(
				"class T",
				"{",
				"\tvoid m()",
				"\t{",
				"\t\tjava.util.Map<String,",
				"\t\t\t\tjava.util.List<Integer>> value = null;",
				"\t}",
				"}"
		);
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 5, lines.get(5).indexOf("value")));
		assertEquals(4, result.startLine());
		assertEquals(4, result.endLine());
		assertEquals(List.of("\t\tfinal java.util.Map<String,"), result.replacement());
	}

	@Test
	public void testSemicolonInStringLiteralNotTreatedAsBoundary() {
		final var line = "\t\tString s = \";\"; int y = 0;";
		final var result = assertInstanceOf(FixResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf('y')));
		assertEquals(List.of("\t\tString s = \";\"; final int y = 0;"), result.replacement());
	}

	@Test
	public void testSpaceIndentation() {
		final var lines = List.of(
				"class T",
				"{",
				"    void m()",
				"    {",
				"        int y = 0;",
				"    }",
				"}"
		);
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 4, lines.get(4).indexOf('y')));
		assertEquals(List.of("        final int y = 0;"), result.replacement());
	}

	@Test
	public void testSplitFixResultTargetsTypeLine() {
		final var lines = List.of(
				"class T",
				"{",
				"\tvoid m()",
				"\t{",
				"\t\tint",
				"\t\t\t\ty = 0;",
				"\t}",
				"}"
		);
		final var result = assertInstanceOf(FixResult.class, fixer.fix(lines, 5, lines.get(5).indexOf('y')));
		assertEquals(4, result.startLine());
		assertEquals(4, result.endLine());
		assertEquals(List.of("\t\tfinal int"), result.replacement());
	}

	/**
	 * A sibling fixer can collapse the reported line into a construct that cannot take a
	 * {@code final} prefix (PreferMathMethod folding a declaration, a branched assign and a
	 * trailing return into one {@code return Math.max(...);}).
	 */
	@Test
	public void testStalePositionAfterSiblingCollapseSkips() {
		final var line = "\t\treturn Math.max(a, b);";
		final var result =
				assertInstanceOf(SkipResult.class, fixer.fix(body(line), STATEMENT_LINE, line.indexOf("max")));
		assertEquals(SkipMessages.FINAL_LOCAL_SKIP_CONSTRUCT_CHANGED, result.reason());
	}

	@Test
	public void testUnparseableBufferSkips() {
		final var result = assertInstanceOf(SkipResult.class, fixer.fix(List.of("\t\tr = x;"), 0, 2));
		assertEquals(SkipMessages.FINAL_LOCAL_SKIP_UNPARSEABLE, result.reason());
	}
}