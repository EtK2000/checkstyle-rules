package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * The only inputs this fixer still needs as fragments: buffers that do not parse as a compilation
 * unit. That is the one path a slice cannot drive, because the check never reports inside a file
 * that does not parse.
 */
public class PreferExactAssertionFixerTest {
	private static final String TOPIC = "preferexactassertion";

	private final CheckstyleFixer fixer = new PreferExactAssertionFixer();

	@Test
	public void lineIndexOffTheBufferSkipsWithBounds() {
		final var lines = List.of("x");
		final var bounds = new SkipResult(SkipMessages.FIX_BOUNDS);
		assertEquals(bounds, fixer.fix(lines, lines.size(), 0));
		assertEquals(bounds, fixer.fix(lines, 7, 0));
		assertEquals(bounds, fixer.fix(lines, -1, 0));
	}

	@Test
	public void methodAtFileStartWithLeadingDotUnparseable() throws Exception {
		assertSkipResult(
				fixer, TOPIC, "method_at_file_start_with_leading_dot_unparseable", SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void multiLineCallNoCloseParenUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_line_call_no_close_paren_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void multiLineCallNoSemicolonUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_line_call_no_semicolon_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void negationEmptyInnerUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "negation_empty_inner_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void negationNotEqualMalformedUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "negation_not_equal_malformed_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void unicodeEscapeInStringArgUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "unicode_escape_in_string_arg_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void unicodeEscapeOutsideLiteralUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "unicode_escape_outside_literal_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void walkbackLineWithUnicodeEscapeUnparseable() throws Exception {
		assertSkipResult(fixer, TOPIC, "walkback_line_with_unicode_escape_unparseable", SkipMessages.FIX_UNPARSEABLE);
	}
}