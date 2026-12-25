package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest.ExpectedViolation;
import com.etk2000.checkstyle.JitInefficiencyCheck;
import com.etk2000.checkstyle.NoUnnecessaryThisCheck;
import com.etk2000.checkstyle.PreferStaticImportCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class StandardFixerCasesTest {
	private static final CheckModule JIT_MODULE = new TreeWalkerCheck(JitInefficiencyCheck.class);
	private static final CheckModule PARTS_MODULE = new TreeWalkerCheck(PreferStaticImportCheck.class);
	private static final Map<String, String> JIT_ERRORS = Map.of("minSdk", "35");
	private static final Map<String, String> JIT_WARNINGS = Map.of("minSdk", "34");
	private static final Map<String, String> PARTS_PROPERTIES = Map.of("minOccurrences", "1");
	private static final String DEAD_MULTI_FIX =
			"markermatcher/cases.in.java > multi_fix_dead_directive, slice line 1: // multi-fix-expected";
	private static final String JIT_SKIP_CASE = "string_concat_mid_loop_read_is_empty_on_field_bails";
	private static final String JIT_SKIP_FIXED = "jitinefficiency/cases.part-string2.out.java > " + JIT_SKIP_CASE;
	private static final String JIT_SKIP_REASON = SkipMessages.get("jit.string.concat.in.loop.skip");
	private static final String JIT_SKIP_REASON_DIRECTIVE = "jitinefficiency/cases.part-string2.in.java > "
			+ JIT_SKIP_CASE + ", slice line 1: // skip-reason: " + JIT_SKIP_REASON;
	private static final String JIT_TOPIC = "jitinefficiency";
	private static final String JIT_WARNING_CASE = "string_concat_mid_loop_read_is_empty";
	private static final String JIT_WARNING_FIXED = "jitinefficiency/cases.part-string2.out.java > " + JIT_WARNING_CASE;
	private static final String ONE_LINE_MULTI_FIX =
			"markermatcher/cases.in.java > multi_fix_one_line, slice line 1: // multi-fix-expected";
	private static final String PARTS_TOPIC = "markermatcher/parts";
	private static final String SEVERITY_TOPIC = "markermatcher/severity";
	private static final String SKIP_REASON = "markermatcher/cases.in.java > multi_fix_skip, slice line 1: // skip-reason: "
			+ SkipMessages.NO_UNNECESSARY_THIS_SKIP_UNSLICEABLE;
	private static final String TOPIC = "markermatcher";
	private static final String WARNING_ONLY_MULTI_FIX = SEVERITY_TOPIC
			+ "/cases.in.java > warning_only_multi_fix, slice line 1: // multi-fix-expected";

	@CheckReturnValue
	@Nonnull
	private static Stream<Map<String, String>> propertiesWithoutALimit() {
		return Stream.of(Map.of(), Map.of("minSdk", "21"));
	}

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
		return subTestsOf(new TreeWalkerCheck(NoUnnecessaryThisCheck.class), Map.of(), topic, caseName);
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, Executable> subTestsOf(
			@Nonnull CheckModule module,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String caseName
	) {
		final var container = StandardFixerCases.casesFor(module, true, properties, topic)
				.map(DynamicContainer.class::cast)
				.filter(node -> node.getDisplayName().equals(caseName))
				.findFirst()
				.orElseThrow();
		final var subTests = new LinkedHashMap<String, Executable>();
		container.getChildren().map(DynamicTest.class::cast).forEach(test ->
				subTests.put(test.getDisplayName(), test.getExecutable())
		);
		return subTests;
	}

	@Test
	public void testAtLineLimitOfClearsTheLimitWhenTheBodyThrows() {
		final var thrown = new IllegalStateException("body failed");
		final Executable body = () -> {
			throw thrown;
		};
		assertSame(
				thrown,
				assertThrows(
						IllegalStateException.class,
						StandardFixerCases.atLineLimitOf(Map.of("maxLineLength", "119"), body)
				)
		);
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, FixContext.getMaxLineLength());
	}

	@MethodSource("propertiesWithoutALimit")
	@ParameterizedTest
	public void testAtLineLimitOfRunsTheBodyAtTheDefaultWithoutALimit(
			@Nonnull Map<String, String> properties
	) throws Throwable {
		final var seen = new AtomicInteger();
		StandardFixerCases.atLineLimitOf(properties, () -> seen.set(FixContext.getMaxLineLength())).execute();
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, seen.get());
	}

	@CsvSource({"119", "120"})
	@ParameterizedTest
	public void testAtLineLimitOfRunsTheBodyAtTheRowsLimitAndClearsIt(int maxLineLength) throws Throwable {
		final var seen = new AtomicInteger();
		StandardFixerCases.atLineLimitOf(
				Map.of("maxLineLength", String.valueOf(maxLineLength), "minSdk", "21"),
				() -> seen.set(FixContext.getMaxLineLength())
		).execute();
		assertEquals(maxLineLength, seen.get());
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, FixContext.getMaxLineLength());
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
				List.copyOf(
						runAll(StandardFixerCases.casesFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC)).keySet()
				)
		);
	}

	@Test
	public void testCleanFixerFixedPointFailsWhenARegexRuleFixerModifiesTheCleanFile() {
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> StandardFixerCases.assertCleanFixerFixedPoint(
						new RegexRule("NoDoubleBlankLines", "doubleblankline"),
						Map.of(),
						"doubleblankline",
						"cases.in.java"
				)
		);
		assertTrue(
				error.getMessage().startsWith(
						"NoDoubleBlankLines's fixer modified its clean fixture doubleblankline/cases.in.java (not a fixed point)"
				),
				error.getMessage()
		);
	}

	@Test
	public void testCleanFixerFixedPointFailsWhenTheFixerModifiesTheCleanFile() {
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> StandardFixerCases.assertCleanFixerFixedPoint(
						new TreeWalkerCheck(NoUnnecessaryThisCheck.class), Map.of(), TOPIC, "cases.in.java"
				)
		);
		assertTrue(
				error.getMessage().startsWith(
						"NoUnnecessaryThisCheck's fixer modified its clean fixture markermatcher/cases.in.java (not a fixed point)"
				),
				error.getMessage()
		);
	}

	@Test
	public void testCleanForAKeyWithoutCleanFilesIsEmpty() throws Throwable {
		assertEquals(
				Map.of(),
				runAll(StandardFixerCases.cleanFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC, "keyed"))
		);
	}

	@Test
	public void testCleanForARegexRuleRunsItsFixerOverTheCleanFile() throws Throwable {
		assertEquals(
				Map.of("clean", List.of("clean")),
				runAll(StandardFixerCases.cleanFor(
						new RegexRule("NoDoubleBlankLines", "doubleblankline"), true, Map.of(), "doubleblankline", ""
				))
		);
	}

	@Test
	public void testCleanForASplitTopicRunsOneCleanSubTestOverEveryPart() throws Throwable {
		assertEquals(
				Map.of("clean", List.of("clean")),
				runAll(StandardFixerCases.cleanFor(PARTS_MODULE, true, PARTS_PROPERTIES, PARTS_TOPIC, ""))
		);
	}

	@Test
	public void testDeadDirectivesListAMultiFixOnAWarningOnlySlice() {
		final var uses = StandardFixerCases.directiveUses(true, Map.of(), SEVERITY_TOPIC, "");
		assertEquals(Map.of(WARNING_ONLY_MULTI_FIX, false), uses);
		assertEquals(List.of(WARNING_ONLY_MULTI_FIX), StandardFixerCases.deadDirectives(Stream.of(uses)));
	}

	@Test
	public void testDeadDirectivesListEveryDirectiveOfAFixerlessTopic() {
		assertEquals(
				List.of(DEAD_MULTI_FIX, ONE_LINE_MULTI_FIX, SKIP_REASON),
				StandardFixerCases.deadDirectives(
						Stream.of(StandardFixerCases.directiveUses(false, Map.of(), TOPIC, ""))
				)
		);
	}

	@Test
	public void testDeadDirectivesListOnlyTheDirectiveNoSubTestReads() {
		assertEquals(
				List.of(DEAD_MULTI_FIX),
				StandardFixerCases.deadDirectives(
						Stream.of(StandardFixerCases.directiveUses(true, Map.of(), TOPIC, ""))
				)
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

	@Test
	public void testDeadDirectivesSkipASkipReasonOnlyTheErrorRunReads() {
		final var warningRun = StandardFixerCases.directiveUses(true, JIT_WARNINGS, JIT_TOPIC, "");
		final var errorRun = StandardFixerCases.directiveUses(true, JIT_ERRORS, JIT_TOPIC, "");
		assertEquals(Boolean.FALSE, warningRun.get(JIT_SKIP_REASON_DIRECTIVE));
		assertEquals(Boolean.TRUE, errorRun.get(JIT_SKIP_REASON_DIRECTIVE));
		assertFalse(
				StandardFixerCases.deadDirectives(Stream.of(warningRun, errorRun)).contains(JIT_SKIP_REASON_DIRECTIVE)
		);
	}

	@Test
	public void testErrorSliceStillExpectsTheFix() throws Throwable {
		final var subTests = subTestsOf(JIT_MODULE, JIT_ERRORS, JIT_TOPIC, JIT_WARNING_CASE);
		assertEquals(List.of("violations", "fix", "fix-supplementary"), List.copyOf(subTests.keySet()));
		for (var subTest : subTests.values())
			subTest.execute();
	}

	@Test
	public void testFixedSliceUsesFlagOnlyAWarningOnlyFixedSliceThatDiffersFromItsInput() {
		final var warningRun = StandardFixerCases.fixedSliceUses(true, JIT_WARNINGS, JIT_TOPIC, "");
		final var errorRun = StandardFixerCases.fixedSliceUses(true, JIT_ERRORS, JIT_TOPIC, "");
		assertEquals(Boolean.FALSE, warningRun.get(JIT_WARNING_FIXED));
		assertEquals(Boolean.TRUE, warningRun.get(JIT_SKIP_FIXED));
		assertEquals(Boolean.TRUE, errorRun.get(JIT_WARNING_FIXED));
		assertTrue(StandardFixerCases.deadDirectives(Stream.of(warningRun)).contains(JIT_WARNING_FIXED));
		assertFalse(StandardFixerCases.deadDirectives(Stream.of(warningRun, errorRun)).contains(JIT_WARNING_FIXED));
	}

	@CsvSource({
			"false, 0, false, false, NONE",
			"false, 1, false, true, NONE",
			"false, 1, true, false, NONE",
			"false, 2, false, false, NONE",
			"true, 0, false, false, IMPORTS_UNCHANGED",
			"true, 0, false, true, IMPORTS_UNCHANGED",
			"true, 1, false, false, FIX",
			"true, 1, false, true, FIX_SKIP",
			"true, 1, true, false, FIX_WARNINGS_ONLY",
			"true, 1, true, true, FIX_WARNINGS_ONLY",
			"true, 2, false, false, FIX_MULTI",
			"true, 2, false, true, FIX_MULTI_SKIP",
			"true, 2, true, false, FIX_WARNINGS_ONLY",
			"true, 2, true, true, FIX_WARNINGS_ONLY"
	})
	@ParameterizedTest
	public void testFixRouteFollowsFixerViolationLinesWarningsAndSkipReason(
			boolean hasFixer,
			int violationLines,
			boolean warningsOnly,
			boolean hasSkipReason,
			@Nonnull FixRoute expected
	) {
		assertEquals(expected, FixRoute.of(hasFixer, violationLines, warningsOnly, hasSkipReason));
	}

	@CsvSource({
			"FIX, true, false",
			"FIX_MULTI, false, false",
			"FIX_MULTI_SKIP, false, true",
			"FIX_SKIP, false, true",
			"FIX_WARNINGS_ONLY, false, false",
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
			"FIX, true",
			"FIX_MULTI, true",
			"FIX_MULTI_SKIP, true",
			"FIX_SKIP, true",
			"FIX_WARNINGS_ONLY, false",
			"IMPORTS_UNCHANGED, true",
			"NONE, true"
	})
	@ParameterizedTest
	public void testFixRouteReadsTheFixedSliceUnlessWarningsOnly(@Nonnull FixRoute route, boolean expected) {
		assertEquals(expected, route.readsFixedSlice());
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
	public void testMixedSeveritySliceKeepsTheFixMultiRoute() {
		assertEquals(
				List.of("violations", "fix-multi"),
				List.copyOf(
						subTestsOf(
								new TreeWalkerCheck(NoUnnecessaryThisCheck.class),
								Map.of(),
								SEVERITY_TOPIC,
								"mixed_severity"
						).keySet()
				)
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
				List.of(
						"violations (skipped: " + SkipMessages.NO_UNNECESSARY_THIS_SKIP_UNSLICEABLE + ")",
						"fix-multi-skip",
						"fix-multi-skip-supplementary"
				),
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
		assertTrue(
				error.getMessage().startsWith("Case 'markermatcher/multi_fix_stale_out' output mismatch"),
				error.getMessage()
		);
	}

	@Test
	public void testRegexRuleSliceGetsItsViolationsAndFixSubTests() throws Throwable {
		final var container = StandardFixerCases.casesFor(
				new RegexRule("NoTrailingNewline", "trailingnewline"), true, Map.of(), "trailingnewline"
		)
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

	@Test
	public void testWarningOnlySkipSliceExpectsTheInputUnchanged() throws Throwable {
		final var subTests = subTestsOf(JIT_MODULE, JIT_WARNINGS, JIT_TOPIC, JIT_SKIP_CASE);
		assertEquals(
				List.of("violations (skipped: " + JIT_SKIP_REASON + ")", "fix-warnings-only"),
				List.copyOf(subTests.keySet())
		);
		for (var subTest : subTests.values())
			subTest.execute();
	}

	@Test
	public void testWarningOnlySliceExpectsTheInputUnchanged() throws Throwable {
		final var subTests = subTestsOf(JIT_MODULE, JIT_WARNINGS, JIT_TOPIC, JIT_WARNING_CASE);
		assertEquals(List.of("violations", "fix-warnings-only"), List.copyOf(subTests.keySet()));
		for (var subTest : subTests.values())
			subTest.execute();
	}

	@CsvSource({
			"'', false",
			"ERROR, false",
			"ERROR WARNING, false",
			"WARNING, true",
			"WARNING ERROR, false",
			"WARNING WARNING, true"
	})
	@ParameterizedTest
	public void testWarningsOnlyNeedsEveryMarkerToBeAWarning(@Nonnull String severities, boolean expected) {
		final var markers = severities.isEmpty()
				? List.<ExpectedViolation>of()
				: Stream.of(severities.split(" ")).map(severity ->
						new ExpectedViolation(1, SeverityLevel.valueOf(severity), "m")
				).toList();
		assertEquals(expected, StandardFixerCases.warningsOnly(markers));
	}

	@Test
	public void testWarningsOnlyUnchangedFailsWhenTheFixerRewritesAnError() throws Exception {
		final var module = new TreeWalkerCheck(NoUnnecessaryThisCheck.class);
		final var sliceLines = TestResources.loadCaseSlice(TOPIC, "multi_fix_one_line").inputLines();
		final var fixer = CheckstyleFixAction.FIXERS.get(NoUnnecessaryThisCheck.class.getName());
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> StandardFixerCases.assertWarningsOnlyUnchanged(
						module, fixer, new String[0], sliceLines, "markermatcher/multi_fix_one_line"
				)
		);
		assertTrue(
				error.getMessage().startsWith(
						"Case 'markermatcher/multi_fix_one_line': every violation is a warning, so the fix task must leave it unchanged"
				),
				error.getMessage()
		);
	}
}