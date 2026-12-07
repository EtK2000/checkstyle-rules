package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class AnnotationOwnLineFixerTest {
	private final CheckstyleFixer fixer = new AnnotationOwnLineFixer();

	@Test
	public void testModifierTailWithoutADeclarationDeclines() {
		assertEquals(new SkipResult(SkipMessages.FIX_UNPARSEABLE), fixer.fix(List.of("\t@B final @A"), 0, 0));
	}
}