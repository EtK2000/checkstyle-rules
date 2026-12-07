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
	 */
	@CsvSource({
			"all_fixed_no_skip_reasons, 1, 1, 0",
			"all_fixed_no_skip_reasons, 2, 2, 0",
			"all_fixed_no_skip_reasons, 6, 2, 0",
			"explicit_initialization_stale_event_inside_field_sorting_span, 1, 1, 1",
			"explicit_initialization_stale_event_inside_field_sorting_span, 6, 3, 0",
			"no_violations, 6, 1, 0"
	})
	@ParameterizedTest
	void runUntilSettledCountsPassesAndResidual(@Nonnull String caseName, int maxPasses, int expectedPasses, int expectedResidual) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), FullPipelineRunner.pipelineSource(caseName));
		final var run = FullPipelineRunner.runUntilSettled(file, MIN_SDK, maxPasses);
		assertAll(
				() -> assertEquals(expectedPasses, run.passes(), "passes"),
				() -> assertEquals(expectedResidual, run.residualFixCount(), "residualFixCount")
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