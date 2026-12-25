package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseFixMultiViolation;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseFixMultiViolationSkip;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseFixSupplementary;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseSkip;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertCaseSkipSupplementary;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.collectImportFqcns;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.supplementaryApplies;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;
import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.BaseCheckTest.ExpectedViolation;
import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.TestResources.CaseSlice;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.function.Executable;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class StandardFixerCases {
	// passes the single-fixer clean fixed-point loop makes; separate from the task's own cap
	private static final int MAX_CLEAN_FIXER_PASSES = 10;
	private static final String INPUTS_BASE = "/com/etk2000/checkstyle/inputs/";
	private static final String MULTI_FIX_DIRECTIVE_STEM = "// multi-fix";
	private static final String SKIP_REASON_PREFIX = "// skip-reason: ";
	private static final String SKIP_REASON_STEM = "// skip-reason";

	/** Production's {@link CheckstyleFixAction#applyFixes} with only {@code module}'s {@code fixer} registered. */
	@Nonnull
	private static ApplyFixesResult applyOwnFixer(
			@Nonnull CheckModule module,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull List<String> lines,
			@Nonnull List<AuditEvent> violations
	) {
		return switch (module) {
			case RegexRule rule -> CheckstyleFixAction.applyFixes(
					lines, violations, Map.of(), Map.of(rule.id(), fixer)
			);
			case TreeWalkerCheck check -> CheckstyleFixAction.applyFixes(
					lines, violations, Map.of(check.checkClass().getName(), fixer)
			);
		};
	}

	private static void assertClean(
			@Nonnull CheckModule module,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String cleanFileName
	) throws Exception {
		final var url = StandardFixerCases.class.getResource(INPUTS_BASE + topic + "/" + cleanFileName);
		requireNonNull(url, "Test input file not found: " + topic + "/" + cleanFileName);
		final var violations = module.run(new File(url.toURI()), PropertiesUtil.propertiesAsArray(properties));
		final var reported = violations.stream().map(v -> v.getLine() + ": " + v.getMessage()).toList();
		assertTrue(violations.isEmpty(), "unexpected violations in " + cleanFileName + ": " + reported);
		if (hasFixer)
			assertCleanFixerFixedPoint(module, properties, topic, cleanFileName);
	}

	/**
	 * Asserts that running only {@code module}'s own fixer over its
	 * {@code cleanFileName} leaves the content unchanged. Clean fixtures are clean
	 * for the check/fixer they exercise (not the whole pipeline), so the check
	 * reports nothing and its fixer must be a no-op. Topics without a registered
	 * fixer or clean file are skipped.
	 */
	public static void assertCleanFixerFixedPoint(
			@Nonnull CheckModule module,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String cleanFileName
	) throws Exception {
		final var fixer = fixerOf(module);
		if (fixer == null)
			return;
		final var url = StandardFixerCases.class.getResource(INPUTS_BASE + topic + "/" + cleanFileName);
		if (url == null)
			return;
		final var original = Files.readString(Path.of(url.toURI()));
		final var propertyArgs = PropertiesUtil.propertiesAsArray(properties);
		final var lines = new ArrayList<>(List.of(original.split("\n", -1)));
		for (var pass = 0; pass < MAX_CLEAN_FIXER_PASSES; ++pass) {
			final var result =
					applyOwnFixer(module, fixer, lines, module.runInline(String.join("\n", lines), propertyArgs));
			if (result.fixCount() == 0 && !result.needsAnotherPass())
				break;
		}
		assertEquals(
				original,
				String.join("\n", lines),
				module.name() + "'s fixer modified its clean fixture " + topic + "/" + cleanFileName
						+ " (not a fixed point)"
		);
	}

	/** Asserts the fix task, which only fixes errors, leaves a slice whose violations are all warnings unchanged. */
	static void assertWarningsOnlyUnchanged(
			@Nonnull CheckModule module,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull String[] propertyArgs,
			@Nonnull List<String> sliceLines,
			@Nonnull String context
	) throws Exception {
		final var input = FullPipelineRunner.stripViolationComments(String.join("\n", sliceLines));
		final var lines = new ArrayList<>(List.of(input.split("\n", -1)));
		applyOwnFixer(module, fixer, lines, module.runInline(input, propertyArgs));
		assertEquals(
				input,
				String.join("\n", lines),
				"Case '" + context + "': every violation is a warning, so the fix task must leave it unchanged"
		);
	}

	/**
	 * {@code body}, run with {@link FixContext}'s line limit set to the row's {@code maxLineLength} and cleared after,
	 * so a fixer runs at the limit its check was configured with; {@code body} itself when the row sets none.
	 */
	@CheckReturnValue
	@Nonnull
	static Executable atLineLimitOf(@Nonnull Map<String, String> properties, @Nonnull Executable body) {
		final var maxLineLength = properties.get(LineLength.MAX_LINE_LENGTH_PROPERTY);
		if (maxLineLength == null)
			return body;
		return () -> {
			FixContext.setMaxLineLength(LineLength.parseMaxLineLength(maxLineLength));
			try {
				body.execute();
			}
			finally {
				FixContext.clearMaxLineLength();
			}
		};
	}

	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull CheckModule module,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic
	) {
		return casesFor(module, hasFixer, properties, topic, "");
	}

	/**
	 * One container per slice: {@code violations}, then, for a topic with a fixer, a sub-test picked by
	 * the slice's count of violation-bearing lines. One line gets {@code fix}, where a
	 * {@code // multi-fix-expected} directive has the fixer sweep again over a violation its fix
	 * exposes (a cascade). More lines get {@code fix-multi}, which always sweeps every error bottom-up
	 * until a sweep fixes nothing and compares the result with the Fixed slice, so the directive changes
	 * nothing there. Under a {@code // skip-reason:} these become {@code fix-skip}, where the site must
	 * refuse with that reason, and {@code fix-multi-skip}, which sweeps and compares the same way but
	 * then needs every error left to be refused, one of them with that reason. A slice whose markers
	 * are all gated off gets {@code imports-unchanged}, and one whose markers are all warnings gets
	 * {@code fix-warnings-only}, skip reason or not, where the fix task must leave the input unchanged.
	 * Every sub-test runs {@linkplain #atLineLimitOf at the row's line limit}.
	 */
	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull CheckModule module,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String fixtureKey
	) {
		final CheckstyleFixer fixer;
		if (hasFixer) {
			fixer = fixerOf(module);
			if (fixer == null)
				throw new IllegalStateException("No fixer registered in CheckstyleFixAction for: " + module.name());
		}
		else
			fixer = null;
		final var propSuffix = PropertiesUtil.variantSuffix(properties);
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		final var caseNames = fixtureFiles(topic, propSuffix, fixtureKey, "in").stream()
				.flatMap(inputFileName -> readCaseNames(topic, inputFileName).stream())
				.toList();
		final var propertyArgs = PropertiesUtil.propertiesAsArray(properties);
		final var nodes = new ArrayList<DynamicNode>();
		for (var name : caseNames) {
			final var slice = loadSlice(topic, name, variantSuffix);
			final var sliceLines = slice.inputLines();
			final var perCase = new ArrayList<DynamicTest>();
			final var skipReason = findSkipReason(sliceLines);
			DynamicTest supplementary = null;
			perCase.add(dynamicTest(
					skipReason == null ? "violations" : "violations (skipped: " + skipReason + ")",
					() -> BaseCheckTest.assertCheckMatchesMarkers(module, sliceLines, topic + "/" + name, propertyArgs)
			));
			switch (routeOf(hasFixer, sliceLines, properties, skipReason != null)) {
				case FIX -> {
					perCase.add(dynamicTest(
							"fix",
							() -> assertCaseFix(module, fixer, topic, name, properties)
					));
					supplementary = dynamicTest(
							"fix-supplementary",
							() -> assertCaseFixSupplementary(module, fixer, topic, name, properties)
					);
				}
				case FIX_MULTI -> {
					perCase.add(dynamicTest(
							"fix-multi",
							() -> assertCaseFixMultiViolation(module, fixer, topic, name, properties)
					));
					supplementary = dynamicTest(
							"fix-multi-supplementary",
							() -> assertCaseFixSupplementary(module, fixer, topic, name, properties)
					);
				}
				case FIX_MULTI_SKIP -> {
					perCase.add(dynamicTest(
							"fix-multi-skip",
							() -> assertCaseFixMultiViolationSkip(module, fixer, topic, name, properties, skipReason)
					));
					supplementary = dynamicTest(
							"fix-multi-skip-supplementary",
							() -> assertCaseSkipSupplementary(module, fixer, topic, name, properties, skipReason)
					);
				}
				case FIX_SKIP -> {
					perCase.add(dynamicTest(
							"fix-skip",
							() -> assertCaseSkip(module, fixer, topic, name, sliceLines, skipReason, propertyArgs)
					));
					supplementary = dynamicTest(
							"fix-skip-supplementary",
							() -> assertCaseSkipSupplementary(module, fixer, topic, name, properties, skipReason)
					);
				}
				case FIX_WARNINGS_ONLY -> perCase.add(dynamicTest(
						"fix-warnings-only",
						() -> assertWarningsOnlyUnchanged(module, fixer, propertyArgs, sliceLines, topic + "/" + name)
				));
				case IMPORTS_UNCHANGED -> perCase.add(dynamicTest(
						"imports-unchanged",
						() -> assertEquals(
								collectImportFqcns(slice.inputLines()),
								collectImportFqcns(slice.fixedLines()),
								"Case '" + topic + "/" + name + "': check gated off under " + properties
										+ ", but Fixed slice's imports differ from Violation slice"
						)
				));
			}
			// text ahead of a violation reported at its line's first non-blank char cannot make its
			// code-point and char columns differ, so the supplementary sub-tests need one past it.
			// Finding that runs the check, so the filter stays lazy and runs on the container's own
			// worker: evaluated here, every slice's run would land on the one thread walking the factory
			final var supplementaryCase = Stream.ofNullable(supplementary).filter(test ->
					supplementaryApplies(module, topic, name, properties)
			);
			final var subTests = Stream.concat(perCase.stream(), supplementaryCase)
					.map(test -> dynamicTest(test.getDisplayName(), atLineLimitOf(properties, test.getExecutable())));
			nodes.add(dynamicContainer(name, subTests));
		}
		return nodes.stream();
	}

	/**
	 * The {@code clean} sub-test, or nothing when the run has no clean file: the module reports nothing on any of
	 * the run's clean files (the base and its parts), and a topic with a fixer leaves each one unchanged.
	 */
	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> cleanFor(
			@Nonnull CheckModule module,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String fixtureKey
	) {
		final var cleanFileNames = fixtureFiles(topic, PropertiesUtil.variantSuffix(properties), fixtureKey, "clean");
		if (cleanFileNames.isEmpty())
			return Stream.empty();
		final Executable clean = () -> {
			for (var cleanFileName : cleanFileNames)
				assertClean(module, hasFixer, properties, topic, cleanFileName);
		};
		return Stream.of(dynamicTest("clean", atLineLimitOf(properties, clean)));
	}

	@CheckReturnValue
	@Nonnull
	private static String combineSuffix(@Nonnull String propSuffix, @Nonnull String fixtureKey) {
		if (propSuffix.isEmpty())
			return fixtureKey;
		if (fixtureKey.isEmpty())
			return propSuffix;
		return propSuffix + "." + fixtureKey;
	}

	/**
	 * The directive lines no run reads, given each run's {@link #directiveUses}. A minSdk variant can give a
	 * slice another sub-test, so a line one run ignores is dead only when every other run ignores it too.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> deadDirectives(@Nonnull Stream<Map<String, Boolean>> runs) {
		final var readByAnyRun = new TreeMap<String, Boolean>();
		runs.forEach(uses ->
				uses.forEach((directive, read) -> readByAnyRun.merge(directive, read, Boolean::logicalOr))
		);
		return readByAnyRun.entrySet().stream().filter(entry -> !entry.getValue()).map(Map.Entry::getKey).toList();
	}

	/**
	 * Every {@code // multi-fix-expected} and {@code // skip-reason} line in the slices {@link #casesFor} runs
	 * for these arguments, mapped to whether the sub-test it gives that slice reads the line. Only the first
	 * well-formed line of each directive is ever read, so a repeated or misspelled one is never read.
	 */
	@CheckReturnValue
	@Nonnull
	public static Map<String, Boolean> directiveUses(
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String fixtureKey
	) {
		final var propSuffix = PropertiesUtil.variantSuffix(properties);
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		final var uses = new LinkedHashMap<String, Boolean>();
		for (var inputFileName : fixtureFiles(topic, propSuffix, fixtureKey, "in")) {
			for (var name : readCaseNames(topic, inputFileName)) {
				final var sliceLines = loadSlice(topic, name, variantSuffix).inputLines();
				final var skipReason = findSkipReason(sliceLines);
				final var route = routeOf(hasFixer, sliceLines, properties, skipReason != null);
				var multiFixRead = false;
				var skipReasonRead = false;
				for (var i = 0; i < sliceLines.size(); ++i) {
					final var trimmed = sliceLines.get(i).trim();
					final boolean read;
					if (trimmed.startsWith(MULTI_FIX_DIRECTIVE_STEM)) {
						read = !multiFixRead && trimmed.startsWith(FixerTestUtil.MULTI_FIX_DIRECTIVE)
								&& route.readsMultiFixDirective();
						multiFixRead |= read;
					}
					else if (trimmed.startsWith(SKIP_REASON_STEM)) {
						read = !skipReasonRead && trimmed.startsWith(SKIP_REASON_PREFIX) && route.readsSkipReason();
						skipReasonRead |= read;
					}
					else
						continue;
					uses.put(
							topic + "/" + inputFileName + " > " + name + ", slice line " + (i + 1) + ": " + trimmed,
							read
					);
				}
			}
		}
		return uses;
	}

	@CheckReturnValue
	@Nullable
	private static String findSkipReason(@Nonnull List<String> sliceLines) {
		for (var line : sliceLines) {
			final var trimmed = line.trim();
			if (trimmed.startsWith(SKIP_REASON_PREFIX))
				return trimmed.substring(SKIP_REASON_PREFIX.length()).trim();
		}
		return null;
	}

	/**
	 * The Fixed slice of every slice {@link #casesFor} runs for these arguments, keyed by the file it is read from,
	 * mapped to whether it holds: its route keeps it an expectation, or it equals the input a {@code fix-warnings-only}
	 * sub-test leaves unchanged. Feed the runs to {@link #deadDirectives} to find the Fixed slices no run holds to.
	 */
	@CheckReturnValue
	@Nonnull
	public static Map<String, Boolean> fixedSliceUses(
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String fixtureKey
	) {
		final var propSuffix = PropertiesUtil.variantSuffix(properties);
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		final var uses = new LinkedHashMap<String, Boolean>();
		for (var inputFileName : fixtureFiles(topic, propSuffix, fixtureKey, "in")) {
			final String fixedFileName;
			try {
				fixedFileName = TestResources.fixedFileName(topic, inputFileName, variantSuffix);
			}
			catch (URISyntaxException e) {
				throw new IllegalStateException(
						"Failed to resolve the Fixed file of " + topic + "/" + inputFileName, e
				);
			}
			for (var name : readCaseNames(topic, inputFileName)) {
				final var slice = loadSlice(topic, name, variantSuffix);
				final var sliceLines = slice.inputLines();
				final var route = routeOf(hasFixer, sliceLines, properties, findSkipReason(sliceLines) != null);
				final var strippedInput = FullPipelineRunner.stripViolationComments(String.join("\n", sliceLines));
				uses.put(
						topic + "/" + fixedFileName + " > " + name,
						route.readsFixedSlice() || String.join("\n", slice.fixedLines()).equals(strippedInput)
				);
			}
		}
		return uses;
	}

	@CheckReturnValue
	@Nullable
	private static CheckstyleFixer fixerOf(@Nonnull CheckModule module) {
		return switch (module) {
			case RegexRule rule -> CheckstyleFixAction.MODULE_ID_FIXERS.get(rule.id());
			case TreeWalkerCheck check -> CheckstyleFixAction.FIXERS.get(check.checkClass().getName());
		};
	}

	/**
	 * The {@code kind} ({@code in} or {@code clean}) files a run with these properties and fixture key reads: the
	 * property variant's own files when it has any, else the fixture key's, each one a base file plus its
	 * {@code part-<concern>} siblings. A fixture key without files of its own reads nothing. A run without a key
	 * always reads the base, so a missing base file still fails the sub-test that needs it.
	 */
	@CheckReturnValue
	@Nonnull
	static List<String> fixtureFiles(
			@Nonnull String topic, @Nonnull String propSuffix, @Nonnull String fixtureKey, @Nonnull String kind
	) {
		try {
			final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
			if (!variantSuffix.isEmpty()) {
				final var variantFiles = TestResources.fixtureGroup(topic, "cases." + variantSuffix, kind);
				if (!variantFiles.isEmpty())
					return variantFiles;
			}
			if (!fixtureKey.isEmpty()) {
				return propSuffix.isEmpty()
						? List.of()
						: TestResources.fixtureGroup(topic, "cases." + fixtureKey, kind);
			}
			final var baseFiles = TestResources.fixtureGroup(topic, "cases", kind);
			return baseFiles.isEmpty() ? List.of("cases." + kind + ".java") : baseFiles;
		}
		catch (IOException | URISyntaxException e) {
			throw new IllegalStateException("Failed to list the " + kind + " fixtures of topic: " + topic, e);
		}
	}

	@CheckReturnValue
	@Nonnull
	private static CaseSlice loadSlice(@Nonnull String topic, @Nonnull String caseName, @Nonnull String variantSuffix) {
		try {
			return TestResources.loadCaseSlice(topic, caseName, variantSuffix);
		}
		catch (IOException | URISyntaxException e) {
			throw new IllegalStateException("Failed to load case slice '" + topic + "/" + caseName + "'", e);
		}
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> readCaseNames(@Nonnull String topic, @Nonnull String inputFileName) {
		final var resourcePath = INPUTS_BASE + topic + "/" + inputFileName;
		if (StandardFixerCases.class.getResource(resourcePath) == null)
			return List.of();
		try {
			return TestResources.caseNamesIn(TestResources.readResourceLines(resourcePath));
		}
		catch (URISyntaxException e) {
			throw new IllegalStateException("Failed to read case names for topic: " + topic, e);
		}
	}

	/** The route for a slice, from its markers that apply under {@code properties}. */
	@CheckReturnValue
	@Nonnull
	private static FixRoute routeOf(
			boolean hasFixer,
			@Nonnull List<String> sliceLines,
			@Nonnull Map<String, String> properties,
			boolean hasSkipReason
	) {
		final var markers = BaseCheckTest.parseViolationMarkers(sliceLines, properties);
		final var markerLines = new HashSet<Integer>();
		for (var marker : markers)
			markerLines.add(marker.line());
		return FixRoute.of(hasFixer, markerLines.size(), warningsOnly(markers), hasSkipReason);
	}

	@CheckReturnValue
	static boolean warningsOnly(@Nonnull List<ExpectedViolation> markers) {
		return !markers.isEmpty() && markers.stream().allMatch(marker -> marker.severity() == SeverityLevel.WARNING);
	}

	private StandardFixerCases() {
	}
}