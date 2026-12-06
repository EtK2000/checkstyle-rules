package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

/**
 * Direct fixer calls on buffers no lint-clean slice can hold: an annotation sharing the method's
 * line, which AnnotationOwnLine rejects, and a {@code final} parameter, which NoFinalParameters
 * rejects.
 */
public class TestCodeAnnotationsFixerTest {
	private final CheckstyleFixer fixer = new TestCodeAnnotationsFixer();

	@Test
	public void testAnnotationAheadOnTheMethodLineRefusesPlacement() {
		final var lines = List.of("class A {", "\t@AnyThread String text() {", "\t\treturn \"a\";", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.TEST_CODE_ANNOTATIONS_SKIP_PLACEMENT), fixer.fix(lines, 1, 1));
	}

	@Test
	public void testAnnotationOnItsOwnLineAboveTheMethodLeavesRoomBelowIt() {
		final var lines = List.of("class A {", "\t@AnyThread", "\tString text() {", "\t\treturn \"a\";", "\t}", "}");
		assertEquals(
				new FixResult(2, 2, List.of("\t@CheckReturnValue", "\tString text() {"), Set.of("javax.annotation.CheckReturnValue")),
				fixer.fix(lines, 1, 1)
		);
	}

	@Test
	public void testFinalParameterGetsTheAnnotationAheadOfFinal() {
		final var lines = List.of("class A {", "\tvoid use(final String s) {}", "}");
		assertEquals(
				new FixResult(1, 1, List.of("\tvoid use(@Nonnull final String s) {}"), Set.of("javax.annotation.Nonnull")),
				fixer.fix(lines, 1, 10)
		);
	}
}