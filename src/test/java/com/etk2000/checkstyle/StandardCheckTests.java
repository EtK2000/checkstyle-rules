package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;

import com.etk2000.checkstyle.gradle.fix.CheckModule;
import com.etk2000.checkstyle.gradle.fix.PropertiesUtil;
import com.etk2000.checkstyle.gradle.fix.RegexRule;
import com.etk2000.checkstyle.gradle.fix.StandardFixerCases;
import com.etk2000.checkstyle.gradle.fix.TreeWalkerCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.AvoidNoArgumentSuperConstructorCallCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.ExplicitInitializationCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.OneStatementPerLineCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.UnusedImportsCheck;
import com.puppycrawl.tools.checkstyle.checks.modifier.RedundantModifierCheck;

import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Parameterized fixture for checks that follow the standard test pattern:
 * a {@code cases.clean.java} that must produce zero violations and a
 * {@code cases.in.java} whose {@code // violation:} markers must match the
 * actual check output 1:1, with all violation-bearing content wrapped in
 * {@code // === case: NAME ===} slices. Entries flagged with
 * {@code hasFixer} additionally run a per-case fixer test, sourced via
 * {@link StandardFixerCases#casesFor}.
 *
 * <p>Add a check by appending an entry to {@link #ENTRIES}: a TreeWalker check
 * by its class, or one of the fix pipeline's regex rules as a {@link RegexRule}
 * keyed by its module id. Each entry expands to dynamic tests:
 * <ul>
 *   <li>{@code <topic> > clean} - runs the check against
 *       {@code cases.clean.java} and every {@code cases.part-<concern>.clean.java},
 *       and asserts no violations
 *   <li>{@code <topic> > <slice-name> > violations} - one per slice, runs
 *       the check against the slice content alone, the same input the fix
 *       sub-tests run it on, so a message naming a line number reads the same
 *       in both, and asserts the slice's {@code // violation:} markers match 1:1
 *   <li>{@code <topic> > <slice-name> > fix} (one violation-bearing line) or
 *       {@code fix-multi} (several) - emitted when {@code hasFixer} is set;
 *       applies the fixer and compares against the {@code cases.out.java}
 *       slice
 * </ul>
 *
 * <p>Checks that need additional test methods beyond these stay as their
 * own dedicated {@code XxxCheckTest} class.
 */
public class StandardCheckTests {
	private record Entry(
			@Nonnull CheckModule module,
			boolean hasFixer,
			@Nonnull Map<String, String> properties,
			@Nonnull List<String> fixtureKeys
	) {
		Entry(@Nonnull Class<? extends AbstractCheck> checkClass) {
			this(checkClass, false, Map.of(), List.of());
		}

		Entry(@Nonnull CheckModule module, boolean hasFixer) {
			this(module, hasFixer, Map.of(), List.of());
		}

		Entry(@Nonnull Class<? extends AbstractCheck> checkClass, boolean hasFixer) {
			this(checkClass, hasFixer, Map.of(), List.of());
		}

		Entry(@Nonnull Class<? extends AbstractCheck> checkClass, boolean hasFixer, @Nonnull List<String> fixtureKeys) {
			this(checkClass, hasFixer, Map.of(), fixtureKeys);
		}

		Entry(
				@Nonnull Class<? extends AbstractCheck> checkClass,
				boolean hasFixer,
				@Nonnull Map<String, String> properties
		) {
			this(checkClass, hasFixer, properties, List.of());
		}

		Entry(
				@Nonnull Class<? extends AbstractCheck> checkClass,
				boolean hasFixer,
				@Nonnull Map<String, String> properties,
				@Nonnull List<String> fixtureKeys
		) {
			this(new TreeWalkerCheck(checkClass), hasFixer, properties, fixtureKeys);
		}

		@CheckReturnValue
		@Nonnull
		String topic() {
			return module.topic();
		}
	}

	/** The PreferStaticImport fixtures whose cases are gated on a Java release. */
	private static final List<String> JAVA_GATED_STATIC_IMPORT_KEYS =
			List.of("chained", "collectors", "objects", "predicate", "wildcard");
	private static final List<Entry> ENTRIES = List.of(
			new Entry(AnnotationOwnLineCheck.class, true),
			new Entry(AnnotationSameLineCheck.class, true),
			new Entry(ArrayTypeStyleCheck.class, true),
			new Entry(AvoidNoArgumentSuperConstructorCallCheck.class, true),
			new Entry(new RegexRule("BlankLineAfterBreak", "blanklineafterbreak"), true),
			new Entry(BraceOwnLineCheck.class, true),
			new Entry(ClassStructureOrderCheck.class),
			new Entry(ConstructorAssignmentOrderCheck.class, true),
			new Entry(ControlFlowBracesCheck.class, true),
			new Entry(EmptyBodyCheck.class, true),
			new Entry(EmptySwitchCheck.class),
			new Entry(ExplicitInitializationCheck.class, true),
			new Entry(FieldConsolidationCheck.class, true),
			new Entry(FieldSortingCheck.class, true),
			new Entry(FinalLocalVariableCheck.class, true),
			new Entry(InfiniteEmptyLoopCheck.class),
			new Entry(InstanceofBeforeCastCheck.class),
			new Entry(JitInefficiencyCheck.class, false, Map.of("javaRelease", "14", "minSdk", "2147483647")),
			new Entry(JitInefficiencyCheck.class, false, Map.of("javaRelease", "15", "minSdk", "2147483647")),
			new Entry(JitInefficiencyCheck.class, true, Map.of("minSdk", "34")),
			new Entry(JitInefficiencyCheck.class, true, Map.of("minSdk", "35"), List.of("staticimportbindings")),
			new Entry(LambdaParameterTypeCheck.class, false, Map.of("javaRelease", "10", "maxLineLength", "120")),
			new Entry(LambdaParameterTypeCheck.class, false, Map.of("javaRelease", "11", "maxLineLength", "120")),
			// one under the default: a slice measured at exactly 120 stops reporting, so its markers carry [maxLineLength>=120]
			new Entry(LambdaParameterTypeCheck.class, true, Map.of("maxLineLength", "119")),
			new Entry(LambdaParameterTypeCheck.class, true, Map.of("maxLineLength", "120")),
			new Entry(MethodAlphabeticalOrderCheck.class),
			new Entry(MultilineCallFormattingCheck.class, true, Map.of("maxLineLength", "119")),
			new Entry(MultilineCallFormattingCheck.class, true, Map.of("maxLineLength", "120")),
			new Entry(NoArrayTrailingCommaCheck.class, true),
			new Entry(new RegexRule("NoBlankLineAfterClassBrace", "blanklineafterclassbrace"), true),
			new Entry(new RegexRule("NoBlankLineBeforeClosingBrace", "blanklinebeforeclosingbrace"), true),
			new Entry(NoBlankLineBetweenSingleCasesCheck.class, true),
			new Entry(NoCaseBracesCheck.class),
			new Entry(new RegexRule("NoDoubleBlankLines", "doubleblankline"), true),
			new Entry(NoEnumTrailingSemicolonCheck.class, true),
			new Entry(NoFinalParametersCheck.class, true),
			new Entry(new RegexRule("NoTrailingNewline", "trailingnewline"), true),
			new Entry(new RegexRule("NoTrailingWhitespace", "trailingwhitespace"), true),
			new Entry(NoUnnecessaryThisCheck.class, true),
			new Entry(OneStatementPerLineCheck.class, true),
			new Entry(OverloadMethodOrderCheck.class),
			new Entry(PreferBulkOperationCheck.class, true),
			new Entry(PreferCollectionInterfaceCheck.class, true, List.of("staticimportbindings")),
			new Entry(PreferDirectBooleanReturnCheck.class, true, Map.of("maxLineLength", "119")),
			new Entry(PreferDirectBooleanReturnCheck.class, true, Map.of("maxLineLength", "120")),
			new Entry(PreferDoWhileCheck.class, true),
			new Entry(PreferExactAssertionCheck.class, true, Map.of("maxLineLength", "119")),
			new Entry(
					PreferExactAssertionCheck.class,
					true,
					Map.of("maxLineLength", "120"),
					List.of(
							"bothframeworks",
							"commentimports",
							"junit4",
							"junit4wildcard",
							"junit5",
							"junit5wildcard",
							"lookalikeexact",
							"lookalikefqn",
							"lookalikej4",
							"lookalikej5",
							"lookalikewildcard",
							"mixedimports",
							"nonstaticj4withj5static",
							"nostaticimport",
							"typewildcard",
							"unknownreceiver",
							"wrapfqn",
							"wrapsemi",
							"wrapstatic"
					)
			),
			new Entry(PreferImportCheck.class, true),
			new Entry(PreferImportCheck.class, true, Map.of("ignoredAnnotations", "")),
			new Entry(PreferImportCheck.class, true, Map.of("ignoredAnnotations", "com.example.Alias")),
			new Entry(PreferLambdaCheck.class),
			new Entry(PreferLambdaCheck.class, false, Map.of("javaRelease", "7")),
			new Entry(PreferLambdaCheck.class, false, Map.of("javaRelease", "8")),
			new Entry(PreferLiteralSuffixCheck.class, true),
			new Entry(PreferMathMethodCheck.class, false, Map.of("javaRelease", "20", "minSdk", "2147483647")),
			new Entry(PreferMathMethodCheck.class, false, Map.of("javaRelease", "21", "minSdk", "2147483647")),
			new Entry(PreferMathMethodCheck.class, true, Map.of("minSdk", "34")),
			new Entry(PreferMathMethodCheck.class, true, Map.of("minSdk", "35")),
			new Entry(PreferPatternMatchingInstanceofCheck.class),
			new Entry(PreferPatternMatchingInstanceofCheck.class, false, Map.of("javaRelease", "15")),
			new Entry(PreferPatternMatchingInstanceofCheck.class, false, Map.of("javaRelease", "16")),
			new Entry(PreferPrefixIncrementCheck.class, true),
			new Entry(PreferRecordCheck.class),
			new Entry(PreferRecordCheck.class, false, Map.of("javaRelease", "15")),
			new Entry(PreferRecordCheck.class, false, Map.of("javaRelease", "16")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "10", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "11", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "14", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "14", "minSdk", "34")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "15", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "15", "minSdk", "33")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "15", "minSdk", "34")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "16", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "17", "minSdk", "21")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "17", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "20", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "21", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "21", "minSdk", "35")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "7", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "8", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("javaRelease", "9", "minSdk", "2147483647")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "23")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "24")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "29")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "30")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "31")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "32")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "33")),
			new Entry(PreferSpecificApiCheck.class, false, Map.of("minSdk", "34")),
			new Entry(
					PreferSpecificApiCheck.class,
					true,
					Map.of("minSdk", "35"),
					List.of("importshadows", "junit5", "staticimportbindings")
			),
			new Entry(PreferStandardCharsetsCheck.class, false, Map.of("javaRelease", "10", "minSdk", "2147483647")),
			new Entry(PreferStandardCharsetsCheck.class, false, Map.of("javaRelease", "11", "minSdk", "2147483647")),
			new Entry(PreferStandardCharsetsCheck.class, false, Map.of("javaRelease", "6", "minSdk", "2147483647")),
			new Entry(PreferStandardCharsetsCheck.class, false, Map.of("javaRelease", "7", "minSdk", "2147483647")),
			new Entry(PreferStandardCharsetsCheck.class, false, Map.of("javaRelease", "9", "minSdk", "2147483647")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "18"), List.of("staticimportbindings")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "19"), List.of("staticimportbindings")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "32")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "33")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "34")),
			new Entry(PreferStandardCharsetsCheck.class, true, Map.of("minSdk", "35"), List.of("staticimportbindings")),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "10", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "11", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "12", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(PreferStaticImportCheck.class, false, Map.of("javaRelease", "12", "minSdk", "32"), List.of("collectors")),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "6", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "7", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "8", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(PreferStaticImportCheck.class, false, Map.of("javaRelease", "8", "minSdk", "23"), List.of("objects")),
			new Entry(
					PreferStaticImportCheck.class,
					false,
					Map.of("javaRelease", "9", "minSdk", "2147483647"),
					JAVA_GATED_STATIC_IMPORT_KEYS
			),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minOccurrences", "1")),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minSdk", "18"), List.of("objects")),
			// exactly at API_OBJECTS
			new Entry(PreferStaticImportCheck.class, false, Map.of("minSdk", "19"), List.of("objects")),
			new Entry(
					PreferStaticImportCheck.class,
					true,
					Map.of("minSdk", "2147483647"),
					List.of(
							"chained",
							"collectors",
							"conflicts",
							"explicitshadow",
							"importconflict",
							"nestedtypeshadows",
							"objects",
							"predicate",
							"samefileshadow",
							"spans",
							"wildcard"
					)
			),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minSdk", "23"), List.of("collectors")),
			// exactly at API_COLLECTORS and API_OBJECTS_PREDICATES
			new Entry(PreferStaticImportCheck.class, false, Map.of("minSdk", "24"), List.of("collectors", "objects")),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minSdk", "29"), List.of("objects")),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minSdk", "30"), List.of("objects")),
			new Entry(PreferStaticImportCheck.class, true, Map.of("minSdk", "32"), List.of("predicate")),
			// exactly at API_COLLECTORS_FILTERING, API_COLLECTORS_UNMODIFIABLE and API_PREDICATE_NOT
			new Entry(PreferStaticImportCheck.class, false, Map.of("minSdk", "33"), List.of("collectors", "predicate")),
			new Entry(PreferStaticImportCheck.class, false, Map.of("minSdk", "34"), List.of("collectors")),
			// exactly at API_COLLECTORS_TEEING
			new Entry(PreferStaticImportCheck.class, false, Map.of("minSdk", "35"), List.of("collectors")),
			new Entry(PreferStaticImportConstantCheck.class, true),
			new Entry(PreferVarCheck.class, true, List.of("staticimportbindings")),
			new Entry(PreferVarCheck.class, false, Map.of("allowedMethods", "genericMethod")),
			new Entry(PreferVarCheck.class, false, Map.of("javaRelease", "10")),
			new Entry(PreferVarCheck.class, false, Map.of("javaRelease", "9")),
			new Entry(RecordFormattingCheck.class, true),
			new Entry(RedundantAnnotationSyntaxCheck.class, true),
			new Entry(RedundantArrayCreationCheck.class, true),
			new Entry(RedundantCastCheck.class, true),
			new Entry(RedundantEqualityBranchCheck.class, true),
			new Entry(RedundantImportCheck.class, true),
			new Entry(RedundantModifierCheck.class, true),
			new Entry(RedundantNumericSuffixCheck.class, true),
			new Entry(SwitchCaseOrderCheck.class),
			// fixture paths are not under src/test/, so every .java path stands in for test code
			new Entry(TestCodeAnnotationsCheck.class, true, Map.of("testPathPattern", "java")),
			new Entry(ThreadAnnotationCheck.class),
			new Entry(UnusedImportsCheck.class, true),
			new Entry(UpperEllCheck.class, true)
	);
	private static final Path INPUTS_ROOT = Path.of("src/test/resources/com/etk2000/checkstyle/inputs");

	// Topics with cases.*.java fixtures that intentionally have no ENTRIES row:
	// `regex` bundles several RegexpSingleline/RegexpMultiline rules (AbstractFileSetCheck,
	// not AbstractCheck; keyed by format + module id, not one class per topic),
	// `markermatcher` is a negative fixture for the marker-matching harness itself,
	// `pipeline` holds the cross-check and mechanics cases the CheckstyleFix* tests run whole.
	private static final Set<String> NON_CHECK_CASES_TOPICS = Set.of("markermatcher", "pipeline", "regex");

	@CheckReturnValue
	@Nonnull
	private static String containerLabel(@Nonnull Entry e, @Nonnull String fixtureKey) {
		final var variant = PropertiesUtil.variantSuffix(e.properties());
		final var base = variant.isEmpty() ? e.module().name() : e.module().name() + "." + variant;
		return fixtureKey.isEmpty() ? base : base + "." + fixtureKey;
	}

	@CheckReturnValue
	@Nonnull
	private static String fileVariant(@Nonnull Map<String, String> properties, @Nonnull String fixtureKey) {
		return fileVariant(PropertiesUtil.variantSuffix(properties), fixtureKey);
	}

	@CheckReturnValue
	@Nonnull
	private static String fileVariant(@Nonnull String propSuffix, @Nonnull String fixtureKey) {
		if (propSuffix.isEmpty())
			return fixtureKey;
		if (fixtureKey.isEmpty())
			return propSuffix;
		return propSuffix + "." + fixtureKey;
	}

	/** Whether a file makes its directory a cases topic: any {@code cases.*.java}, a {@code part-<concern>} one included. */
	@CheckReturnValue
	private static boolean isCasesFixture(@Nonnull String fileName) {
		return fileName.startsWith("cases.") && fileName.endsWith(".java");
	}

	@CheckReturnValue
	@Nonnull
	private static URI testSourceUri(@Nonnull Entry e, @Nonnull String fixtureKey) {
		final var fileVariant = fileVariant(e.properties(), fixtureKey);
		final var source = switch (e.module()) {
			case RegexRule rule -> RegexRule.class.getName() + "_" + rule.id();
			case TreeWalkerCheck check -> check.checkClass().getName();
		};
		final var fqcn =
				fileVariant.isEmpty() ? source : source + "_" + fileVariant.replace('-', '_').replace('.', '_');
		return URI.create("class:" + fqcn);
	}

	@CheckReturnValue
	@Nonnull
	private static DynamicNode toContainer(@Nonnull Entry e, @Nonnull String fixtureKey) {
		return dynamicContainer(
				containerLabel(e, fixtureKey),
				testSourceUri(e, fixtureKey),
				Stream.concat(
						StandardFixerCases.cleanFor(e.module(), e.hasFixer(), e.properties(), e.topic(), fixtureKey),
						StandardFixerCases.casesFor(e.module(), e.hasFixer(), e.properties(), e.topic(), fixtureKey)
				)
		);
	}

	/**
	 * Asserts {@link #ENTRIES} is the single registry for check topics: every
	 * topic directory holding {@code cases.*.java} fixtures must either have an
	 * {@code ENTRIES} row or be declared in {@link #NON_CHECK_CASES_TOPICS}. A
	 * new topic added to disk without registering it fails here, as does a
	 * stale or redundant whitelist entry.
	 */
	@Test
	public void everyCasesTopicIsRegistered() throws IOException {
		final var registered = new TreeSet<String>();
		ENTRIES.forEach(e -> registered.add(e.topic()));
		final var onDisk = new TreeSet<String>();
		try (var topics = Files.newDirectoryStream(INPUTS_ROOT, Files::isDirectory)) {
			for (var topicDir : topics) {
				try (var files = Files.list(topicDir)) {
					if (files.map(p -> p.getFileName().toString()).anyMatch(StandardCheckTests::isCasesFixture))
						onDisk.add(topicDir.getFileName().toString());
				}
			}
		}
		final var issues = new ArrayList<String>();
		for (var topic : onDisk) {
			if (!registered.contains(topic) && !NON_CHECK_CASES_TOPICS.contains(topic)) {
				issues.add(
						"topic '" + topic
								+ "' has cases.*.java but no ENTRIES row; register it or add to NON_CHECK_CASES_TOPICS"
				);
			}
		}
		for (var allowed : NON_CHECK_CASES_TOPICS) {
			if (!onDisk.contains(allowed)) {
				issues.add(
						"NON_CHECK_CASES_TOPICS lists '" + allowed
								+ "' but no such topic has cases.*.java; remove the stale entry"
				);
			}
			if (registered.contains(allowed)) {
				issues.add(
						"topic '" + allowed
								+ "' is both an ENTRIES row and in NON_CHECK_CASES_TOPICS; drop the allowlist entry"
				);
			}
		}
		if (!issues.isEmpty())
			fail("cases topic registry drift:\n  " + String.join("\n  ", issues));
	}

	/**
	 * Every sub-test pairs an expected-output slice with the input slice of the same name, so one whose
	 * name no {@code .in} file of its topic declares states an expectation nothing checks.
	 */
	@Test
	public void expectedSlicesHaveAnInputCase() throws IOException {
		final var orphans = new ArrayList<String>();
		try (var topics = Files.newDirectoryStream(INPUTS_ROOT, Files::isDirectory)) {
			for (var topicDir : topics) {
				final var expectedFiles = new ArrayList<Path>();
				final var inputCases = new TreeSet<String>();
				try (var files = Files.list(topicDir)) {
					for (var file : files.filter(p -> isCasesFixture(p.getFileName().toString())).sorted().toList()) {
						final var segments = List.of(file.getFileName().toString().split("\\."));
						if (segments.contains("in"))
							inputCases.addAll(TestResources.caseNamesIn(Files.readAllLines(file)));
						else if (segments.contains("fixed") || segments.contains("out"))
							expectedFiles.add(file);
					}
				}
				for (var file : expectedFiles) {
					for (var name : TestResources.caseNamesIn(Files.readAllLines(file))) {
						if (!inputCases.contains(name))
							orphans.add(topicDir.getFileName() + "/" + file.getFileName() + ": " + name);
					}
				}
			}
		}
		assertEquals(List.of(), orphans, "expected-output slices with no input case of the same name");
	}

	/**
	 * The fix task leaves a slice that is warning-only in every run unchanged, so no sub-test compares
	 * against its Fixed slice: one that differs from the input states an expectation nothing checks.
	 */
	@Test
	public void fixedSlicesAreReadBySomeSubTest() {
		final var runs = new ArrayList<Map<String, Boolean>>();
		for (var e : ENTRIES) {
			runs.add(StandardFixerCases.fixedSliceUses(e.hasFixer(), e.properties(), e.topic(), ""));
			for (var fixtureKey : e.fixtureKeys())
				runs.add(StandardFixerCases.fixedSliceUses(e.hasFixer(), e.properties(), e.topic(), fixtureKey));
		}
		final var dead = StandardFixerCases.deadDirectives(runs.stream());
		if (!dead.isEmpty())
			fail("\nthe Fixed slice(s) below differ from a warning-only input no sub-test fixes:\n  " + String.join("\n  ", dead));
	}

	@CsvSource({
			"cases.clean.java, true",
			"cases.in.java, true",
			"cases.keyed.part-loop.in.java, true",
			"cases.out.fieldsorting.events, false",
			"cases.part-loop.clean.java, true",
			"cases.part-loop.in.java, true",
			"cases.part-loop.out.minSdk-34.java, true",
			"fragments.in.java, false",
			"InputLocatorPositions.java, false"
	})
	@ParameterizedTest
	public void isCasesFixtureAcceptsEveryCasesFileAPartIncluded(@Nonnull String fileName, boolean expected) {
		assertEquals(expected, isCasesFixture(fileName));
	}

	/**
	 * A {@code // multi-fix-expected} is read only by a one-line slice's {@code fix} sub-test, and a
	 * {@code // skip-reason:} only by a {@code fix-skip} or {@code fix-multi-skip} one, so either directive
	 * elsewhere documents a check nothing makes.
	 */
	@Test
	public void sliceDirectivesAreReadBySomeSubTest() {
		final var runs = new ArrayList<Map<String, Boolean>>();
		for (var e : ENTRIES) {
			runs.add(StandardFixerCases.directiveUses(e.hasFixer(), e.properties(), e.topic(), ""));
			for (var fixtureKey : e.fixtureKeys())
				runs.add(StandardFixerCases.directiveUses(e.hasFixer(), e.properties(), e.topic(), fixtureKey));
		}
		final var dead = StandardFixerCases.deadDirectives(runs.stream());
		if (!dead.isEmpty())
			fail("\nno sub-test reads the directive(s) below. Remove them, or reshape the slice so its sub-test reads them:\n  " + String.join("\n  ", dead));
	}

	@Test
	public void testEntriesAreSortedAlphabetically() {
		final var labels = ENTRIES.stream().map(e -> containerLabel(e, "")).toList();
		final var issues = new ArrayList<String>();
		for (var i = 1; i < labels.size(); ++i) {
			final var prev = labels.get(i - 1);
			final var curr = labels.get(i);
			if (prev.compareTo(curr) >= 0)
				issues.add("'" + curr + "' must come strictly before '" + prev + "'");
		}
		for (var e : ENTRIES) {
			final var keys = e.fixtureKeys();
			for (var i = 1; i < keys.size(); ++i) {
				if (keys.get(i - 1).compareTo(keys.get(i)) >= 0) {
					issues.add(
							"Entry '" + containerLabel(e, "") + "' fixtureKeys not sorted: '" + keys.get(i)
									+ "' after '" + keys.get(i - 1) + "'"
					);
				}
			}
		}
		if (!issues.isEmpty())
			fail("ENTRIES must be sorted alphabetically by container label: " + String.join("; ", issues));
	}

	@Execution(ExecutionMode.CONCURRENT)
	@TestFactory
	public Stream<DynamicNode> tests() {
		return ENTRIES.stream().flatMap(e -> {
			final var defaults = Stream.of(toContainer(e, ""));
			if (e.fixtureKeys().isEmpty())
				return defaults;
			return Stream.concat(defaults, e.fixtureKeys().stream().map(k -> toContainer(e, k)));
		});
	}
}