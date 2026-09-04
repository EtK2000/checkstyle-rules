package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class AnnotationOwnLineFixerTest {
	private static final String TOPIC = "annotationownline";

	private final CheckstyleFixer fixer = new AnnotationOwnLineFixer();

	@Test
	public void testModifierTailWithoutADeclarationDeclines() {
		assertEquals(new SkipResult(SkipMessages.FIX_UNPARSEABLE), fixer.fix(List.of("\t@B final @A"), 0, 0));
	}

	@Test
	public void testUnparseableBuffer() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}
}