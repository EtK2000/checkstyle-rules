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
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.TestResources.CaseSlice;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;

import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;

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
	private static final String CASE_MARKER_PREFIX = "// === case:";
	private static final String IMPORT_PREFIX = "import ";
	private static final String INPUTS_BASE = "/com/etk2000/checkstyle/inputs/";
	private static final String MULTI_FIX_DIRECTIVE_STEM = "// multi-fix";
	private static final String PACKAGE_PREFIX = "package ";
	private static final String SKIP_REASON_PREFIX = "// skip-reason: ";
	private static final String SKIP_REASON_STEM = "// skip-reason";

	/**
	 * Asserts that running only {@code checkClass}'s own fixer over its
	 * {@code cleanFileName} leaves the content unchanged. Clean fixtures are clean
	 * for the check/fixer they exercise (not the whole pipeline), so the check
	 * reports nothing and its fixer must be a no-op. This is what lets parsable,
	 * check-silent inputs live in {@code cases.clean.java} instead of
	 * {@code fragments.in.java} and still have their fixer's no-op behaviour
	 * verified. Topics without a registered fixer or clean file are skipped.
	 */
	public static void assertCleanFixerFixedPoint(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String cleanFileName
	) throws Exception {
		final var fixer = CheckstyleFixAction.FIXERS.get(checkClass.getName());
		if (fixer == null)
			return;
		final var url = StandardFixerCases.class.getResource(INPUTS_BASE + topic + "/" + cleanFileName);
		if (url == null)
			return;
		final var original = Files.readString(Path.of(url.toURI()));
		final var propertyArgs = PropertiesUtil.propertiesAsArray(properties);
		final var fixers = Map.of(checkClass.getName(), fixer);
		final var lines = new ArrayList<>(List.of(original.split("\n", -1)));
		for (var pass = 0; pass < MAX_CLEAN_FIXER_PASSES; ++pass) {
			final var violations = BaseCheckTest.runCheckInline(checkClass, String.join("\n", lines), propertyArgs);
			final var result = CheckstyleFixAction.applyFixes(lines, violations, fixers);
			if (result.fixCount() == 0 && !result.needsAnotherPass())
				break;
		}
		assertEquals(
				original,
				String.join("\n", lines),
				checkClass.getSimpleName() + "'s fixer modified its clean fixture " + topic + "/" + cleanFileName + " (not a fixed point)"
		);
	}

	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			boolean hasFixer
	) {
		return casesFor(checkClass, hasFixer, Map.of());
	}

	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			boolean hasFixer,
			@Nonnull Map<String, String> properties
	) {
		return casesFor(checkClass, hasFixer, properties, BaseCheckTest.deriveTopic(checkClass));
	}

	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic
	) {
		return casesFor(checkClass, hasFixer, properties, topic, "");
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
	 * are all gated off gets {@code imports-unchanged}.
	 */
	@CheckReturnValue
	@Nonnull
	public static Stream<DynamicNode> casesFor(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull String topic,
			@Nonnull String fixtureKey
	) {
		final CheckstyleFixer fixer;
		if (hasFixer) {
			fixer = CheckstyleFixAction.FIXERS.get(checkClass.getName());
			if (fixer == null) {
				throw new IllegalStateException(
						"No fixer registered in CheckstyleFixAction.FIXERS for: " + checkClass.getName()
				);
			}
		}
		else
			fixer = null;
		final var propSuffix = PropertiesUtil.variantSuffix(properties);
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		final var inputFileName = resolveInputFileName(topic, propSuffix, fixtureKey);
		if (inputFileName == null)
			return Stream.empty();
		final var filePrefix = readFilePackageAndImports(topic, inputFileName);
		final var propertyArgs = PropertiesUtil.propertiesAsArray(properties);
		final var nodes = new ArrayList<DynamicNode>();
		for (var name : readCaseNames(topic, inputFileName)) {
			final var slice = loadSlice(topic, name, variantSuffix);
			final var sliceLines = slice.inputLines();
			// A slice carrying its own `// package:` directive supplies a package line in
			// its input body; prepending the file-level package too would produce a second
			// `package` declaration and fail to parse. Drop the file-level package for those
			// slices (file-level imports, if any, are still prepended).
			final var sliceDeclaresPackage = sliceLines.stream().anyMatch(l -> l.strip().startsWith(PACKAGE_PREFIX));
			final var effectivePrefix = sliceDeclaresPackage
					? filePrefix.stream().filter(l -> !l.strip().startsWith(PACKAGE_PREFIX)).toList()
					: filePrefix;
			final var contentForViolations = new ArrayList<String>(effectivePrefix.size() + sliceLines.size());
			contentForViolations.addAll(effectivePrefix);
			contentForViolations.addAll(sliceLines);
			final var perCase = new ArrayList<DynamicNode>();
			final var skipReason = findSkipReason(sliceLines);
			DynamicTest supplementary = null;
			perCase.add(dynamicTest(
					skipReason == null ? "violations" : "violations (skipped: " + skipReason + ")",
					() -> BaseCheckTest.assertCheckMatchesMarkers(checkClass, contentForViolations, topic + "/" + name, propertyArgs)
			));
			switch (FixRoute.of(hasFixer, countLinesWithGatedInMarkers(sliceLines, properties), skipReason != null)) {
				case FIX -> {
					perCase.add(dynamicTest(
							"fix",
							() -> assertCaseFix(checkClass, fixer, topic, name, properties)
					));
					supplementary = dynamicTest(
							"fix-supplementary",
							() -> assertCaseFixSupplementary(checkClass, fixer, topic, name, properties)
					);
				}
				case FIX_MULTI -> {
					perCase.add(dynamicTest(
							"fix-multi",
							() -> assertCaseFixMultiViolation(checkClass, fixer, topic, name, properties)
					));
					supplementary = dynamicTest(
							"fix-multi-supplementary",
							() -> assertCaseFixSupplementary(checkClass, fixer, topic, name, properties)
					);
				}
				case FIX_MULTI_SKIP -> {
					perCase.add(dynamicTest(
							"fix-multi-skip",
							() -> assertCaseFixMultiViolationSkip(checkClass, fixer, topic, name, properties, skipReason)
					));
					supplementary = dynamicTest(
							"fix-multi-skip-supplementary",
							() -> assertCaseSkipSupplementary(checkClass, fixer, topic, name, properties, skipReason)
					);
				}
				case FIX_SKIP -> {
					perCase.add(dynamicTest(
							"fix-skip",
							() -> assertCaseSkip(checkClass, fixer, topic, name, sliceLines, skipReason, propertyArgs)
					));
					supplementary = dynamicTest(
							"fix-skip-supplementary",
							() -> assertCaseSkipSupplementary(checkClass, fixer, topic, name, properties, skipReason)
					);
				}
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
			final var supplementaryCase = Stream.ofNullable(supplementary).filter(test -> supplementaryApplies(checkClass, topic, name, properties));
			nodes.add(dynamicContainer(name, Stream.concat(perCase.stream(), supplementaryCase)));
		}
		return nodes.stream();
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

	@CheckReturnValue
	private static int countLinesWithGatedInMarkers(@Nonnull List<String> lines, @Nonnull Map<String, String> properties) {
		final var seenLines = new HashSet<Integer>();
		final var parsed = BaseCheckTest.parseViolationMarkers(lines, properties);
		for (var v : parsed)
			seenLines.add(v.line());
		return seenLines.size();
	}

	/**
	 * The directive lines no run reads, given each run's {@link #directiveUses}. A minSdk variant can give a
	 * slice another sub-test, so a line one run ignores is dead only when every other run ignores it too.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> deadDirectives(@Nonnull Stream<Map<String, Boolean>> runs) {
		final var readByAnyRun = new TreeMap<String, Boolean>();
		runs.forEach(uses -> uses.forEach((directive, read) -> readByAnyRun.merge(directive, read, Boolean::logicalOr)));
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
		final var inputFileName = resolveInputFileName(topic, propSuffix, fixtureKey);
		if (inputFileName == null)
			return Map.of();
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		final var uses = new LinkedHashMap<String, Boolean>();
		for (var name : readCaseNames(topic, inputFileName)) {
			final var sliceLines = loadSlice(topic, name, variantSuffix).inputLines();
			final var skipReason = findSkipReason(sliceLines);
			final var route = FixRoute.of(hasFixer, countLinesWithGatedInMarkers(sliceLines, properties), skipReason != null);
			var multiFixRead = false;
			var skipReasonRead = false;
			for (var i = 0; i < sliceLines.size(); ++i) {
				final var trimmed = sliceLines.get(i).trim();
				final boolean read;
				if (trimmed.startsWith(MULTI_FIX_DIRECTIVE_STEM)) {
					read = !multiFixRead && trimmed.startsWith(FixerTestUtil.MULTI_FIX_DIRECTIVE) && route.readsMultiFixDirective();
					multiFixRead |= read;
				}
				else if (trimmed.startsWith(SKIP_REASON_STEM)) {
					read = !skipReasonRead && trimmed.startsWith(SKIP_REASON_PREFIX) && route.readsSkipReason();
					skipReasonRead |= read;
				}
				else
					continue;
				uses.put(topic + "/" + inputFileName + " > " + name + ", slice line " + (i + 1) + ": " + trimmed, read);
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

	@CheckReturnValue
	@Nonnull
	private static List<String> readFilePackageAndImports(@Nonnull String topic, @Nonnull String inputFileName) {
		final var resourcePath = INPUTS_BASE + topic + "/" + inputFileName;
		if (StandardFixerCases.class.getResource(resourcePath) == null)
			return List.of();
		try {
			final var prefix = new ArrayList<String>();
			for (var line : TestResources.readResourceLines(resourcePath)) {
				final var trimmed = line.trim();
				if (trimmed.startsWith(CASE_MARKER_PREFIX))
					break;
				if (trimmed.startsWith(PACKAGE_PREFIX) || trimmed.startsWith(IMPORT_PREFIX))
					prefix.add(line);
			}
			return List.copyOf(prefix);
		}
		catch (URISyntaxException e) {
			throw new IllegalStateException("Failed to read file prefix for topic: " + topic, e);
		}
	}

	@CheckReturnValue
	@Nullable
	private static String resolveInputFileName(@Nonnull String topic, @Nonnull String propSuffix, @Nonnull String fixtureKey) {
		final var variantSuffix = combineSuffix(propSuffix, fixtureKey);
		if (!variantSuffix.isEmpty()) {
			final var variantName = "cases." + variantSuffix + ".in.java";
			if (StandardFixerCases.class.getResource(INPUTS_BASE + topic + "/" + variantName) != null)
				return variantName;
		}
		if (!fixtureKey.isEmpty()) {
			if (!propSuffix.isEmpty()) {
				final var fixtureName = "cases." + fixtureKey + ".in.java";
				if (StandardFixerCases.class.getResource(INPUTS_BASE + topic + "/" + fixtureName) != null)
					return fixtureName;
			}
			return null;
		}
		return "cases.in.java";
	}

	private StandardFixerCases() {
	}
}