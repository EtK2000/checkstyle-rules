package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class NoBlankLineBetweenSingleCasesCheckTest {
	@CheckReturnValue
	@Nonnull
	private static String switchWithGap(@Nonnull String... gap) {
		final var lines = new ArrayList<>(List.of(
				"class T {",
				"\tint method(int x) {",
				"\t\tswitch (x) {",
				"\t\t\tcase 1:",
				"\t\t\t\treturn 1;"
		));
		lines.addAll(List.of(gap));
		lines.addAll(List.of(
				"\t\t\tcase 2:",
				"\t\t\t\treturn 2;",
				"\t\t\tdefault:",
				"\t\t\t\treturn 0;",
				"\t\t}",
				"\t}",
				"}"
		));
		return String.join("\n", lines);
	}

	@Test
	public void testWhitespaceOnlyLineOutsideBlockCommentIsReported() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				NoBlankLineBetweenSingleCasesCheck.class,
				switchWithGap("\t\t\t", "\t\t\t/* note", "\t\t\t", "   ", "\t\t\tmore */")
		);
		assertEquals(1, events.size());
		assertEquals(11, events.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Remove the blank line between single-line switch cases.", events.getFirst().getMessage());
	}

	@Test
	public void testWhitespaceOnlyLinesInsideBlockCommentAreNotBlankLines() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				NoBlankLineBetweenSingleCasesCheck.class,
				switchWithGap("\t\t\t/* note", "\t\t\t", "   ", "\t\t\tmore */")
		);
		assertEquals(List.of(), events);
	}
}