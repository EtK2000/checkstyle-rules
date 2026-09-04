package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class NoUnnecessaryThisFixerTest {
	private static final String TOPIC = "nounnecessarythis";

	private final CheckstyleFixer fixer = new NoUnnecessaryThisFixer();

	@Test
	public void testStaleColumnAfterSiblingEdit() throws Exception {
		assertSkipResult(fixer, TOPIC, "stale_column_after_sibling_edit", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testUnparseableBuffer() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}
}