package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class RedundantNumericSuffixFixerTest {
	private static final String TOPIC = "redundantnumericsuffix";

	private final CheckstyleFixer fixer = new RedundantNumericSuffixFixer();

	@Test
	public void testUnparseableBufferProducesNoFix() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}
}