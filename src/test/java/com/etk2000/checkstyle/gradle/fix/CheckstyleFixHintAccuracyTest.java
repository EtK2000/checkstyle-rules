package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Verifies the hint message ("auto-fix N of M violations") reflects what
 * {@code checkstyleFix} would actually fix.
 *
 * <p>FIX_BOUNDS is not exercised here. Checkstyle
 * bounds-checks events to the file, so {@code lineIndex} out-of-range cannot
 * be reached through {@code doExecute}. Direct {@code applyFixes} unit-style
 * coverage of that branch lives in {@link CheckstyleFixUtilTest}.
 *
 * <p>FIX_NO_FIXER and FIX_SEVERITY are out of scope because the hint
 * denominator is the full violation count, not a speculative fixable count.
 */
public class CheckstyleFixHintAccuracyTest {
	private static Stream<Arguments> pipelineHintScenarios() {
		return Stream.of(
				Arguments.of(
						"mixed_one_fixable_one_skipped",
						1,
						2,
						"Run ./gradlew checkstyleFix to auto-fix 1 of 2 violations."
				),
				Arguments.of(
						"all_fixable_single_violation",
						1,
						1,
						"Run ./gradlew checkstyleFix to auto-fix all 1 violations."
				),
				Arguments.of("no_violations", 0, 0, null),
				Arguments.of(
						"redundant_plus_unused_import_second_suppressed",
						1,
						2,
						"Run ./gradlew checkstyleFix to auto-fix 1 of 2 violations."
				),
				Arguments.of(
						"java_lang_import_opening_the_file_takes_its_blank",
						2,
						2,
						"Run ./gradlew checkstyleFix to auto-fix all 2 violations."
				),
				Arguments.of(
						"mixed_two_fixable_one_skipped",
						2,
						3,
						"Run ./gradlew checkstyleFix to auto-fix 2 of 3 violations."
				),
				Arguments.of(
						"all_fixed_no_skip_reasons",
						2,
						2,
						"Run ./gradlew checkstyleFix to auto-fix all 2 violations."
				)
		);
	}

	private static Stream<Arguments> topicSliceHintScenarios() {
		return Stream.of(
				Arguments.of(
						"preferdirectbooleanreturn",
						"multiline_cond_text_block",
						1,
						2,
						"Run ./gradlew checkstyleFix to auto-fix 1 of 2 violations."
				),
				Arguments.of("preferdirectbooleanreturn", "multiline_cond_text_block_combine", 0, 1, null),
				Arguments.of(
						"preferdirectbooleanreturn",
						"multiline_cond_block_comment_spans",
						2,
						2,
						"Run ./gradlew checkstyleFix to auto-fix all 2 violations."
				),
				Arguments.of("controlflowbraces", "text_block_body_refused", 0, 1, null),
				Arguments.of(
						"prefermathmethod",
						"ternary_multiline_plain",
						1,
						1,
						"Run ./gradlew checkstyleFix to auto-fix all 1 violations."
				),
				Arguments.of("preferexactassertion", "assert_true_equal", 0, 1, null)
		);
	}

	@Nonnull
	@TempDir
	Path tempDir;

	private void assertHint(
			@Nonnull String caseName,
			@Nonnull String source,
			int expectedTotalFixed,
			int expectedTotalViolations,
			@Nullable String expectedHint
	) throws Exception {
		final var file = tempDir.resolve(caseName + ".java").toFile();
		Files.writeString(file.toPath(), source);
		final var config = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		final var result = CheckstyleFixAction.doExecute(config, true, List.of(file));

		assertEquals(expectedTotalFixed, result[1]);

		final var hint = CheckstyleFixAction.formatHintMessage(result[1], expectedTotalViolations, "checkstyleFix");
		if (expectedHint == null)
			assertNull(hint);
		else
			assertEquals(expectedHint, hint);
	}

	@Test
	public void hintCountsAFixedConditionHoldingAUnicodeEscape() throws Exception {
		// split so the source holds no unicode escape of its own
		final var unicodeEscape = "\\" + "u0041";
		final var source = String.join(
				"\n",
				"class T {",
				"\tboolean f(char c) {",
				"\t\tif (c == '" + unicodeEscape + "')",
				"\t\t\treturn true;",
				"\t\treturn false;",
				"\t}",
				"}"
		);
		assertHint(
				"prefer_direct_boolean_return_unicode_escape",
				source,
				1,
				1,
				"Run ./gradlew checkstyleFix to auto-fix all 1 violations."
		);
	}

	@Test
	public void hintCountsOneOfTwoStatementsOnAnIfLine() throws Exception {
		final var source = String.join(
				"\n",
				"class T {",
				"\tboolean f(boolean a) {",
				"\t\tif (a) return true; return false;",
				"\t}",
				"}"
		);
		assertHint(
				"prefer_direct_boolean_return_two_statements_on_if_line",
				source,
				1,
				2,
				"Run ./gradlew checkstyleFix to auto-fix 1 of 2 violations."
		);
	}

	@MethodSource("pipelineHintScenarios")
	@ParameterizedTest(name = "{0}")
	public void hintReflectsActualFixCountOnAPipelineSlice(
			@Nonnull String caseName,
			int expectedTotalFixed,
			int expectedTotalViolations,
			@Nullable String expectedHint
	) throws Exception {
		assertHint(caseName, pipelineSource(caseName), expectedTotalFixed, expectedTotalViolations, expectedHint);
	}

	@MethodSource("topicSliceHintScenarios")
	@ParameterizedTest(name = "{0}/{1}")
	public void hintReflectsActualFixCountOnATopicSlice(
			@Nonnull String topic,
			@Nonnull String caseName,
			int expectedTotalFixed,
			int expectedTotalViolations,
			@Nullable String expectedHint
	) throws Exception {
		final var source = String.join("\n", FixerTestUtil.strippedSlice(topic, caseName));
		assertHint(caseName, source, expectedTotalFixed, expectedTotalViolations, expectedHint);
	}
}