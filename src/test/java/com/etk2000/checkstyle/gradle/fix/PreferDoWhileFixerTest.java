package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class PreferDoWhileFixerTest {
	private static final String TOPIC = "preferdowhile";

	private final CheckstyleFixer fixer = new PreferDoWhileFixer();

	@Test
	public void testBracedBodyMissingClosingLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "braced_body_missing_closing_line", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testWhileIsLastLine() throws Exception {
		assertSkipResult(fixer, TOPIC, "while_is_last_line", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testWhileLineFormatNotMatched() throws Exception {
		assertSkipResult(fixer, TOPIC, "while_line_format_not_matched", SkipMessages.FIX_UNPARSEABLE);
	}
}