package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class RedundantAnnotationSyntaxFixerTest {
	private static final String TOPIC = "redundantannotationsyntax";

	private final CheckstyleFixer fixer = new RedundantAnnotationSyntaxFixer();

	@Test
	public void testUnparseableBuffer() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}
}