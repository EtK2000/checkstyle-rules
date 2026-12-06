package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.NoUnnecessaryThisCheck;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class StandardFixerCasesTest {
	private static final String DEAD_MULTI_FIX = "markermatcher/cases.in.java > multi_fix_dead_directive, slice line 1: // multi-fix-expected";
	private static final String ONE_LINE_MULTI_FIX = "markermatcher/cases.in.java > multi_fix_one_line, slice line 1: // multi-fix-expected";
	private static final String SKIP_REASON = "markermatcher/cases.in.java > multi_fix_skip, slice line 1: // skip-reason: "
			+ SkipMessages.NO_UNNECESSARY_THIS_SKIP_UNSLICEABLE;
	private static final String TOPIC = "markermatcher";

	/** The sub-tests {@link StandardFixerCases#casesFor} emits for {@code topic}'s slice {@code caseName}, by name. */
	@CheckReturnValue
	@Nonnull
	private static Map<String, Executable> subTestsOf(@Nonnull String topic, @Nonnull String caseName) {
		final var container = StandardFixerCases.casesFor(new TreeWalkerCheck(NoUnnecessaryThisCheck.class), true, Map.of(), topic)
				.map(DynamicContainer.class::cast)
				.filter(node -> node.getDisplayName().equals(caseName))
				.findFirst()
				.orElseThrow();
		final var subTests = new LinkedHashMap<String, Executable>();
		container.getChildren().map(DynamicTest.class::cast).forEach(test -> subTests.put(test.getDisplayName(), test.getExecutable()));
		return subTests;
	}

	@Test
	public void testDeadDirectivesListEveryDirectiveOfAFixerlessTopic() {
		assertEquals(
				List.of(DEAD_MULTI_FIX, ONE_LINE_MULTI_FIX, SKIP_REASON),
				StandardFixerCases.deadDirectives(Stream.of(StandardFixerCases.directiveUses(false, Map.of(), TOPIC, "")))
		);
	}

	@Test
	public void testDeadDirectivesListOnlyTheDirectiveNoSubTestReads() {
		assertEquals(
				List.of(DEAD_MULTI_FIX),
				StandardFixerCases.deadDirectives(Stream.of(StandardFixerCases.directiveUses(true, Map.of(), TOPIC, "")))
		);
	}

	@Test
	public void testDeadDirectivesSkipADirectiveAnotherRunReads() {
		assertEquals(
				List.of(DEAD_MULTI_FIX),
				StandardFixerCases.deadDirectives(Stream.of(
						StandardFixerCases.directiveUses(false, Map.of(), TOPIC, ""),
						StandardFixerCases.directiveUses(true, Map.of(), TOPIC, "")
				))
		);
	}

	@CsvSource({
			"false, 0, false, NONE",
			"false, 1, true, NONE",
			"false, 2, false, NONE",
			"true, 0, false, IMPORTS_UNCHANGED",
			"true, 0, true, IMPORTS_UNCHANGED",
			"true, 1, false, FIX",
			"true, 1, true, FIX_SKIP",
			"true, 2, false, FIX_MULTI",
			"true, 2, true, FIX_MULTI_SKIP"
	})
	@ParameterizedTest
	public void testFixRouteFollowsFixerViolationLinesAndSkipReason(
			boolean hasFixer,
			int violationLines,
			boolean hasSkipReason,
			@Nonnull FixRoute expected
	) {
		assertEquals(expected, FixRoute.of(hasFixer, violationLines, hasSkipReason));
	}

	@CsvSource({
			"FIX, true, false",
			"FIX_MULTI, false, false",
			"FIX_MULTI_SKIP, false, true",
			"FIX_SKIP, false, true",
			"IMPORTS_UNCHANGED, false, false",
			"NONE, false, false"
	})
	@ParameterizedTest
	public void testFixRouteReadsOnlyTheDirectivesItsSubTestUses(
			@Nonnull FixRoute route,
			boolean readsMultiFix,
			boolean readsSkipReason
	) {
		assertEquals(readsMultiFix, route.readsMultiFixDirective());
		assertEquals(readsSkipReason, route.readsSkipReason());
	}

	@Test
	public void testMultiFixDirectiveOnAMultiViolationSliceAddsNoSecondFixSubTest() throws Throwable {
		final var subTests = subTestsOf(TOPIC, "multi_fix_dead_directive");
		assertEquals(List.of("violations", "fix-multi", "fix-multi-supplementary"), List.copyOf(subTests.keySet()));
		subTests.get("fix-multi").execute();
	}

	@Test
	public void testMultiViolationSkipSliceWithoutTheDirectiveAssertsEverySiteSkips() throws Throwable {
		final var subTests = subTestsOf(TOPIC, "multi_fix_skip");
		assertEquals(
				List.of("violations (skipped: " + SkipMessages.NO_UNNECESSARY_THIS_SKIP_UNSLICEABLE + ")", "fix-multi-skip", "fix-multi-skip-supplementary"),
				List.copyOf(subTests.keySet())
		);
		subTests.get("fix-multi-skip").execute();
	}

	@Test
	public void testMultiViolationSliceWithAnUpToDateOutPassesItsFixSubTest() throws Throwable {
		subTestsOf(TOPIC, "multi_fix_up_to_date_out").get("fix-multi").execute();
	}

	@Test
	public void testMultiViolationSliceWithAStaleOutFailsItsFixSubTest() {
		final var fix = subTestsOf(TOPIC, "multi_fix_stale_out").get("fix-multi");
		final var error = assertThrows(AssertionFailedError.class, fix::execute);
		assertTrue(error.getMessage().startsWith("Case 'markermatcher/multi_fix_stale_out' output mismatch"), error.getMessage());
	}

	@Test
	public void testRegexRuleSliceGetsItsViolationsAndFixSubTests() throws Throwable {
		final var container = StandardFixerCases.casesFor(new RegexRule("NoTrailingNewline", "trailingnewline"), true, Map.of(), "trailingnewline")
				.map(DynamicContainer.class::cast)
				.filter(node -> node.getDisplayName().equals("delete_single_trailing_empty_line"))
				.findFirst()
				.orElseThrow();
		final var subTests = container.getChildren().map(DynamicTest.class::cast).toList();
		assertEquals(List.of("violations", "fix"), subTests.stream().map(DynamicTest::getDisplayName).toList());
		for (var subTest : subTests)
			subTest.getExecutable().execute();
	}

	@Test
	public void testRegexRuleWithoutAFixerIsRejected() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> StandardFixerCases.casesFor(new RegexRule("NoSpaceIndent", "regex"), true, Map.of(), "regex")
		);
		assertTrue(ex.getMessage().contains("No fixer registered"), ex.getMessage());
	}
}