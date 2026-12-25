package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.puppycrawl.tools.checkstyle.checks.coding.OneStatementPerLineCheck;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class OneStatementPerLineFixerTest {
	private final CheckstyleFixer fixer = new OneStatementPerLineFixer();

	/** Asserts the check reports {@code lines} exactly once and fixes that one report. */
	@CheckReturnValue
	@Nonnull
	private FixAttempt fixOnlyReport(@Nonnull List<String> lines) throws Exception {
		final var events = BaseCheckTest.runCheckInline(OneStatementPerLineCheck.class, String.join("\n", lines));
		assertEquals(1, events.size(), "the check must report exactly once");
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		return fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
	}

	@Test
	public void testColumnOffASemicolonIsNoTarget() {
		final var lines = List.of("class T {", "\tvoid m() {", "\t\ta(); b();", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testGnuBraceBlockKeepsItsIndentOffset() throws Exception {
		final var lines =
				List.of("class T {", "\tvoid m(boolean flag) {", "\t\tif (flag)", "\t\t\t{ a(); b(); }", "\t}", "}");
		assertEquals(
				new FixResult(3, 3, List.of("\t\t\t{", "\t\t\t\ta();", "\t\t\t\tb();", "\t\t\t}")), fixOnlyReport(lines)
		);
	}

	@Test
	public void testImportsOnOneLineSplit() throws Exception {
		final var lines = List.of("import java.util.List; import java.util.Map;", "", "class T {", "}");
		assertEquals(
				new FixResult(0, 0, List.of("import java.util.List;", "import java.util.Map;")), fixOnlyReport(lines)
		);
	}

	@Test
	public void testInterfaceMethodsSplit() throws Exception {
		final var lines = List.of("interface T {", "\tvoid a(); void b();", "}");
		assertEquals(new FixResult(1, 1, List.of("\tvoid a();", "\tvoid b();")), fixOnlyReport(lines));
	}

	@Test
	public void testPostfixIncrementSplit() throws Exception {
		final var lines = List.of("class T {", "\tvoid m(int x) {", "\t\ta(); x++;", "\t}", "}");
		assertEquals(new FixResult(2, 2, List.of("\t\ta();", "\t\tx++;")), fixOnlyReport(lines));
	}

	@Test
	public void testSpaceIndentGetsCanonicalTabs() throws Exception {
		final var lines = List.of("class T {", "    void m() {", "        a(); b();", "    }", "}");
		assertEquals(new FixResult(2, 2, List.of("        a();", "\t\tb();")), fixOnlyReport(lines));
	}

	@Test
	public void testStaleEventOnSplitLineIsNoTarget() {
		final var lines = List.of("class T {", "\tvoid m() {", "\t\ta();", "\t\tb();", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, 3, 5));
	}

	@Test
	public void testTryBlockClosingOnStatementLineSplitsBeforeBraceAndCatch() throws Exception {
		final var lines = List.of(
				"class T {",
				"\tvoid m() {",
				"\t\ttry {",
				"\t\t\ta(); } catch (RuntimeException e) { b(e); }",
				"\t}",
				"}"
		);
		assertEquals(
				new FixResult(3, 3, List.of("\t\t\ta();", "\t\t}", "\t\tcatch (RuntimeException e) { b(e); }")),
				fixOnlyReport(lines)
		);
	}

	@Test
	public void testTryCatchOnOneLineSplitsBeforeCatch() throws Exception {
		final var lines = List.of(
				"class T {", "\tvoid m() {", "\t\ttry { a(); } catch (RuntimeException e) { b(e); }", "\t}", "}"
		);
		assertEquals(
				new FixResult(2, 2, List.of("\t\ttry { a(); }", "\t\tcatch (RuntimeException e) { b(e); }")),
				fixOnlyReport(lines)
		);
	}
}