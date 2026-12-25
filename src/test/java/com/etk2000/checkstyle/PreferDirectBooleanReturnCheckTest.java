package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Cross-check sweeps for {@code PreferDirectBooleanReturnCheck}: the topics that write the same
 * {@code if}-with-boolean-return shapes this check collapses, in both directions.
 */
public class PreferDirectBooleanReturnCheckTest {
	@Test
	public void testBraceOwnLineResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferDirectBooleanReturnCheck.class,
				"braceownline/cases.part-fallback.in.java",
				"braceownline/cases.part-header.in.java",
				"braceownline/cases.part-misc1.clean.java",
				"braceownline/cases.part-misc1.in.java",
				"braceownline/cases.part-misc2.in.java"
		);
	}

	@Test
	public void testControlFlowBracesResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferDirectBooleanReturnCheck.class,
				"controlflowbraces/cases.part-comment.in.java",
				"controlflowbraces/cases.part-comment.out.java",
				"controlflowbraces/cases.part-dowhile.in.java",
				"controlflowbraces/cases.part-else.in.java",
				"controlflowbraces/cases.part-header.in.java",
				"controlflowbraces/cases.part-header.out.java",
				"controlflowbraces/cases.part-hidden.in.java",
				"controlflowbraces/cases.part-misc.clean.java",
				"controlflowbraces/cases.part-misc.in.java",
				"controlflowbraces/cases.part-missing.in.java",
				"controlflowbraces/cases.part-oneliner.in.java",
				"controlflowbraces/cases.part-unnecessary.in.java",
				"controlflowbraces/cases.part-while.in.java"
		);
	}

	@Test
	public void testEmptyBodyResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferDirectBooleanReturnCheck.class,
				"emptybody/cases.clean.java",
				"emptybody/cases.in.java"
		);
	}

	@ParameterizedTest
	@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
	public void testNonPositiveMaxLineLengthIsRejected(int maxLineLength) {
		final var check = new PreferDirectBooleanReturnCheck();
		final var thrown = assertThrows(IllegalArgumentException.class, () -> check.setMaxLineLength(maxLineLength));
		assertEquals("maxLineLength must be positive, got " + maxLineLength, thrown.getMessage());
	}

	@Test
	public void testOneMaxLineLengthIsAccepted() {
		assertDoesNotThrow(() -> new PreferDirectBooleanReturnCheck().setMaxLineLength(1));
	}

	@Test
	public void testPreferDoWhileResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferDirectBooleanReturnCheck.class,
				"preferdowhile/cases.clean.java",
				"preferdowhile/cases.in.java",
				"preferdowhile/cases.part-layout.in.java",
				"preferdowhile/cases.part-shapes.in.java"
		);
	}

	@Test
	public void testPreferLambdaResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(PreferDirectBooleanReturnCheck.class, "preferlambda/cases.clean.java");
	}

	@Test
	public void testRedundantEqualityBranchCheckDoesNotFireOnDirectBooleanReturnResources() throws Exception {
		BaseCheckTest.assertNoViolations(
				RedundantEqualityBranchCheck.class,
				"preferdirectbooleanreturn/cases.part-combine.in.java",
				"preferdirectbooleanreturn/cases.part-masked.in.java",
				"preferdirectbooleanreturn/cases.part-misc.clean.java",
				"preferdirectbooleanreturn/cases.part-misc.in.java",
				"preferdirectbooleanreturn/cases.part-multiline.in.java",
				"preferdirectbooleanreturn/cases.part-opposite.in.java",
				"preferdirectbooleanreturn/cases.part-same1.in.java",
				"preferdirectbooleanreturn/cases.part-same2.in.java"
		);
	}

	@Test
	public void testRedundantEqualityBranchResourcesAreNotCollapsible() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferDirectBooleanReturnCheck.class,
				"redundantequalitybranch/cases.clean.java",
				"redundantequalitybranch/cases.in.java"
		);
	}
}