package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.NoUnnecessaryThisCheck;
import com.etk2000.checkstyle.PreferStaticImportCheck;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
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
	private static final CheckModule PARTS_MODULE = new TreeWalkerCheck(PreferStaticImportCheck.class);
	private static final Map<String, String> PARTS_PROPERTIES = Map.of("minOccurrences", "1");
	private static final String DEAD_MULTI_FIX = "markermatcher/cases.in.java > multi_fix_dead_directive, slice line 1: // multi-fix-expected";
	private static final String ONE_LINE_MULTI_FIX = "markermatcher/cases.in.java > multi_fix_one_line, slice line 1: // multi-fix-expected";
	private static final String PARTS_TOPIC = "markermatcher/parts";
	private static final String SKIP_REASON = "markermatcher/cases.in.java > multi_fix_skip, slice line 1: // skip-reason: "
			+ SkipMessages.NO_UNNECESSARY_THIS_SKIP_UNSLICEABLE;
	private static final String TOPIC = "markermatcher";

	/**
	 * Runs every sub-test {@code nodes} holds, and returns their names keyed by the name of the node holding them: a
	 * container's children, or a bare test as its own one child.
	 */
	@CheckReturnValue
	@Nonnull
	private static Map<String, List<String>> runAll(@Nonnull Stream<DynamicNode> nodes) throws Throwable {
		final var names = new LinkedHashMap<String, List<String>>();
		for (var node : nodes.toList()) {
			final var tests = switch (node) {
				case DynamicContainer container -> container.getChildren().map(DynamicTest.class::cast).toList();
				case DynamicTest test -> List.of(test);
				default -> throw new IllegalStateException("unexpected node: " + node);
			};
			for (var test : tests)
				test.getExecutable().execute();
			names.put(node.getDisplayName(), tests.stream().map(DynamicTest::getDisplayName).toList());
		}
		return names;
	}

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
	public void testCasesForAKeyedPartRunsItsSlices() throws Throwable {
		assertEquals(
				Map.of("gamma_objects_is_null", List.of("violations", "fix", "fix-supplementary")),
				runAll(StandardFixerCases.casesFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC, "keyed"))
		);
	}

	@Test
	public void testCasesForASplitTopicRunsEverySliceOfEveryPart() throws Throwable {
		assertEquals(
				List.of("alpha_objects_require_non_null", "beta_predicate_not"),
				List.copyOf(runAll(StandardFixerCases.casesFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC)).keySet())
		);
	}

	@Test
	public void testCleanForAKeyWithoutCleanFilesIsEmpty() throws Throwable {
		assertEquals(Map.of(), runAll(StandardFixerCases.cleanFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC, "keyed")));
	}

	@Test
	public void testCleanForASplitTopicRunsOneCleanSubTestOverEveryPart() throws Throwable {
		assertEquals(
				Map.of("clean", List.of("clean")),
				runAll(StandardFixerCases.cleanFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC, ""))
		);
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

	@CsvSource({
			"markermatcher, '', '', clean, cases.clean.java",
			"markermatcher, '', '', in, cases.in.java",
			"markermatcher/parts, '', '', clean, cases.part-alpha.clean.java cases.part-beta.clean.java",
			"markermatcher/parts, '', keyed, in, cases.keyed.part-gamma.in.java",
			"markermatcher/parts, minOccurrences-1, '', in, cases.part-alpha.in.java cases.part-beta.in.java",
			"markermatcher/parts, minOccurrences-1, keyed, clean, ''",
			"markermatcher/parts, minOccurrences-1, keyed, in, cases.keyed.part-gamma.in.java",
			"markermatcher/parts, minOccurrences-1, nokey, in, ''",
			"preferstaticimport, minOccurrences-1, '', in, cases.minOccurrences-1.in.java",
			"preferstaticimport, minSdk-18, objects, in, cases.objects.in.java"
	})
	@ParameterizedTest
	public void testFixtureFilesResolveTheVariantKeyOrBaseWithItsParts(
			@Nonnull String topic,
			@Nonnull String propSuffix,
			@Nonnull String fixtureKey,
			@Nonnull String kind,
			@Nonnull String expected
	) {
		assertEquals(
				expected.isEmpty() ? List.of() : List.of(expected.split(" ")),
				StandardFixerCases.fixtureFiles(topic, propSuffix, fixtureKey, kind)
		);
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