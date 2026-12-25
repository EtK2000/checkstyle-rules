package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;

import javax.annotation.Nonnull;

public class FullPipelineRunnerTest {
	@Nonnull
	@TempDir
	Path tempDir;

	/**
	 * A pass that fixes nothing still counts, as in {@link CheckstyleFixAction#fixUntilSettled}. A
	 * run cut short by {@code maxPasses} measures what is left to fix; a settled run has nothing left.
	 * A pass that only wraps long lines is not one of {@code maxPasses}, so the braces the wrap owes
	 * still land, and the run has settled only when a pass found nothing before the last one it
	 * allows, that pass included: the braceless body cut off at 2 ran past 2 passes without settling.
	 */
	@CsvSource({
			"all_fixed_no_skip_reasons, 1, 1, 0, 0, false",
			"all_fixed_no_skip_reasons, 2, 2, 0, 0, false",
			"all_fixed_no_skip_reasons, 6, 2, 0, 0, true",
			"explicit_initialization_stale_event_inside_field_sorting_span, 1, 1, 0, 1, false",
			"explicit_initialization_stale_event_inside_field_sorting_span, 6, 3, 0, 0, true",
			"no_violations, 6, 1, 0, 0, true",
			"rewrap_assign_braceless_body, 2, 3, 1, 0, false",
			"rewrap_assign_braceless_body, 3, 4, 1, 0, false",
			"rewrap_assign_braceless_body, 4, 4, 1, 0, true"
	})
	@ParameterizedTest
	void runUntilSettledCountsPassesAndResidual(
			@Nonnull String caseName,
			int maxPasses,
			int expectedPasses,
			int expectedRewrapPasses,
			int expectedResidual,
			boolean settled
	) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), FullPipelineRunner.pipelineSource(caseName));
		final var run = FullPipelineRunner.runUntilSettled(file, MIN_SDK, maxPasses);
		assertAll(
				() -> assertEquals(expectedPasses, run.passes(), "passes"),
				() -> assertEquals(expectedRewrapPasses, run.rewrapPasses(), "rewrapPasses"),
				() -> assertEquals(expectedResidual, run.residualFixCount(), "residualFixCount"),
				() -> assertEquals(settled, run.settledBeforeLastPass(maxPasses), "settledBeforeLastPass")
		);
	}

	@Test
	public void stripViolationCommentsLineWithoutMarkerUnchanged() {
		assertEquals("class T {}", FullPipelineRunner.stripViolationComments("class T {}"));
	}

	@Test
	public void stripViolationCommentsMarkerAtLineStartFullyStrips() {
		assertEquals("", FullPipelineRunner.stripViolationComments("\t\t// violation: msg"));
	}

	@Test
	public void stripViolationCommentsMixedLinesStripsOnlyMarkerLines() {
		final var input = "class T {\n\tint x; // violation: msg\n\tint y;\n}";
		final var expected = "class T {\n\tint x;\n\tint y;\n}";
		assertEquals(expected, FullPipelineRunner.stripViolationComments(input));
	}

	@Test
	public void stripViolationCommentsMultipleMarkersOnOneLineStripsAll() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x; // violation: a // violation: b"));
	}

	@Test
	public void stripViolationCommentsOpenerMarker() {
		assertEquals("\t\t\"\"\";", FullPipelineRunner.stripViolationComments("\t\t\"\"\"; // violation@opener: msg"));
	}

	@Test
	public void stripViolationCommentsPlainMarker() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x; // violation: msg"));
	}

	@Test
	public void stripViolationCommentsPredicateMarker() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x; // violation [minSdk>=35]: msg"));
	}

	@Test
	public void stripViolationCommentsTrailingWhitespaceBeforeMarkerRemoved() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x;   \t// violation: msg"));
	}

	@Test
	public void stripViolationCommentsWarningQualifier() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x; // violation (warning): msg"));
	}

	@Test
	public void stripViolationCommentsWarningWithPredicate() {
		assertEquals("x;", FullPipelineRunner.stripViolationComments("x; // violation (warning) [minSdk>=35]: msg"));
	}
}