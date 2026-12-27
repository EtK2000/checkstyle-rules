package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;
import static java.util.Objects.requireNonNullElseGet;

import com.etk2000.checkstyle.AbstractLineLimitCheck;
import com.etk2000.checkstyle.AnnotationOwnLineCheck;
import com.etk2000.checkstyle.AnnotationSameLineCheck;
import com.etk2000.checkstyle.ArrayTypeStyleCheck;
import com.etk2000.checkstyle.BraceOwnLineCheck;
import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck;
import com.etk2000.checkstyle.ControlFlowBracesCheck;
import com.etk2000.checkstyle.EmptyBodyCheck;
import com.etk2000.checkstyle.EscapedDelimiters;
import com.etk2000.checkstyle.FieldConsolidationCheck;
import com.etk2000.checkstyle.FieldSortingCheck;
import com.etk2000.checkstyle.ImportLine;
import com.etk2000.checkstyle.JavaFiles;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JitInefficiencyCheck;
import com.etk2000.checkstyle.LambdaParameterTypeCheck;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.MultilineCallFormattingCheck;
import com.etk2000.checkstyle.NoArrayTrailingCommaCheck;
import com.etk2000.checkstyle.NoBlankLineBetweenSingleCasesCheck;
import com.etk2000.checkstyle.NoEnumTrailingSemicolonCheck;
import com.etk2000.checkstyle.NoFinalParametersCheck;
import com.etk2000.checkstyle.NoUnnecessaryThisCheck;
import com.etk2000.checkstyle.PreferBulkOperationCheck;
import com.etk2000.checkstyle.PreferCollectionInterfaceCheck;
import com.etk2000.checkstyle.PreferDirectBooleanReturnCheck;
import com.etk2000.checkstyle.PreferDoWhileCheck;
import com.etk2000.checkstyle.PreferExactAssertionCheck;
import com.etk2000.checkstyle.PreferImportCheck;
import com.etk2000.checkstyle.PreferLambdaCheck;
import com.etk2000.checkstyle.PreferLiteralSuffixCheck;
import com.etk2000.checkstyle.PreferMathMethodCheck;
import com.etk2000.checkstyle.PreferPrefixIncrementCheck;
import com.etk2000.checkstyle.PreferSpecificApiCheck;
import com.etk2000.checkstyle.PreferStandardCharsetsCheck;
import com.etk2000.checkstyle.PreferStaticImportCheck;
import com.etk2000.checkstyle.PreferStaticImportConstantCheck;
import com.etk2000.checkstyle.PreferVarCheck;
import com.etk2000.checkstyle.ProjectClasspath;
import com.etk2000.checkstyle.ProjectClasspathFile;
import com.etk2000.checkstyle.ProjectTypes;
import com.etk2000.checkstyle.ProvenTypes;
import com.etk2000.checkstyle.RecordFormattingCheck;
import com.etk2000.checkstyle.RedundantAnnotationSyntaxCheck;
import com.etk2000.checkstyle.RedundantArrayCreationCheck;
import com.etk2000.checkstyle.RedundantCastCheck;
import com.etk2000.checkstyle.RedundantEqualityBranchCheck;
import com.etk2000.checkstyle.RedundantNumericSuffixCheck;
import com.etk2000.checkstyle.SourceComments;
import com.etk2000.checkstyle.TestCodeAnnotationsCheck;
import com.etk2000.checkstyle.gradle.CheckstylePlugin;
import com.etk2000.checkstyle.gradle.FixableCheckNames;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.PackageObjectFactory;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configurable;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.Filter;
import com.puppycrawl.tools.checkstyle.api.FilterSet;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.AvoidNoArgumentSuperConstructorCallCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.ExplicitInitializationCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.NoEnumTrailingCommaCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.OneStatementPerLineCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.UnusedImportsCheck;
import com.puppycrawl.tools.checkstyle.checks.modifier.RedundantModifierCheck;
import com.puppycrawl.tools.checkstyle.checks.sizes.LineLengthCheck;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.workers.WorkAction;
import org.gradle.workers.WorkParameters;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.IntPredicate;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class CheckstyleFixAction implements WorkAction<CheckstyleFixAction.Params> {
	record ApplyFixesResult(
			int fixCount,
			boolean needsAnotherPass,
			@Nonnull Map<String, List<String>> skippedReasons
	) {}

	interface Params extends WorkParameters {
		ConfigurableFileCollection getBootClasspath();

		/** Where the run writes the classpath its Checker's {@link ProjectClasspath} module reads. */
		RegularFileProperty getClasspathFile();

		DirectoryProperty getConfigDirectory();

		Property<Boolean> getDryRun();

		Property<String> getDryRunTaskName();

		Property<Integer> getDryRunTotal();

		Property<String> getJavaRelease();

		Property<String> getMaxLineLength();

		Property<String> getMinSdk();

		ConfigurableFileCollection getModuleClasses();

		ConfigurableFileCollection getModuleSourceRoots();

		ConfigurableFileCollection getProjectClasspath();

		DirectoryProperty getSource();

		ConfigurableFileCollection getTestModuleClasses();

		ConfigurableFileCollection getTestProjectClasspath();

		DirectoryProperty getTestSource();
	}

	// passes a fix run makes, counting the last one that finds nothing left to fix. Every
	// integration case and every topic's cases.in.java settles within 5; one spare pass stops a
	// file that never settles without cutting a slow one short
	static final int MAX_FIX_PASSES = 6;
	private static final List<String> LAST_IMPORT_GROUPS = List.of("java", "javax");
	/**
	 * Checks that inherit a version property's setter from a resolving base but gate nothing on it,
	 * so no config hands it to them ({@link #gatedOn}).
	 */
	static final Map<String, Set<String>> UNGATED_INHERITORS = Map.of(
			CheckstylePlugin.JAVA_RELEASE,
			Set.of(
					PreferBulkOperationCheck.class.getName(),
					PreferCollectionInterfaceCheck.class.getName(),
					PreferLiteralSuffixCheck.class.getName(),
					RedundantArrayCreationCheck.class.getName(),
					RedundantNumericSuffixCheck.class.getName()
			),
			CheckstylePlugin.MIN_SDK,
			Set.of(
					PreferBulkOperationCheck.class.getName(),
					PreferCollectionInterfaceCheck.class.getName(),
					PreferLambdaCheck.class.getName(),
					PreferLiteralSuffixCheck.class.getName(),
					PreferVarCheck.class.getName(),
					RedundantArrayCreationCheck.class.getName(),
					RedundantNumericSuffixCheck.class.getName()
			)
	);
	private static final String ALLOWED_METHODS =
			"findViewById,findViewWithTag,getArgument,getSystemService,requireViewById";
	private static final String BLANK_LINE_AFTER_BREAK_ID = "BlankLineAfterBreak";
	private static final String BLANK_LINE_AFTER_CLASS_BRACE_ID = "NoBlankLineAfterClassBrace";
	private static final String BLANK_LINE_BEFORE_CLOSING_BRACE_ID = "NoBlankLineBeforeClosingBrace";
	private static final String DOUBLE_BLANK_LINES_ID = "NoDoubleBlankLines";
	private static final String IMPORT = "import";
	/** The bundle LineLength reads its message from, as {@code AbstractViolationReporter} names it. */
	private static final String LINE_LENGTH_MESSAGES = LineLengthCheck.class.getPackageName() + ".messages";
	static final String STATIC_IMPORT_PREFIX = "static ";
	private static final String SUPPRESSIONS_FILE = "suppressions.xml";
	private static final String TRAILING_NEWLINE_ID = "NoTrailingNewline";
	private static final String TRAILING_WHITESPACE_ID = "NoTrailingWhitespace";

	static final Map<String, CheckstyleFixer> MODULE_ID_FIXERS = Map.of(
			BLANK_LINE_AFTER_BREAK_ID, new BlankLineAfterBreakFixer(),
			BLANK_LINE_AFTER_CLASS_BRACE_ID, new BlankLineAfterClassBraceFixer(),
			BLANK_LINE_BEFORE_CLOSING_BRACE_ID, new BlankLineBeforeClosingBraceFixer(),
			DOUBLE_BLANK_LINES_ID, new DoubleBlankLineFixer(),
			TRAILING_NEWLINE_ID, new TrailingNewlineFixer(),
			TRAILING_WHITESPACE_ID, new TrailingWhitespaceFixer()
	);
	static final String UNNAMED_FILE = "<unnamed file>";

	static final Map<String, CheckstyleFixer> FIXERS;

	static {
		final var commaFixer = new NoArrayTrailingCommaFixer();
		final var deleteLineFixer = new DeleteLineFixer();
		final var modifierFixer = new RedundantModifierFixer();
		FIXERS = Map.ofEntries(
				Map.entry(AnnotationOwnLineCheck.class.getName(), new AnnotationOwnLineFixer()),
				Map.entry(AnnotationSameLineCheck.class.getName(), new AnnotationSameLineFixer()),
				Map.entry(ArrayTypeStyleCheck.class.getName(), new ArrayTypeStyleFixer()),
				Map.entry(
						AvoidNoArgumentSuperConstructorCallCheck.class.getName(), new AvoidNoArgumentSuperCallFixer()
				),
				Map.entry(BraceOwnLineCheck.class.getName(), new BraceOwnLineFixer()),
				Map.entry(ConstructorAssignmentOrderCheck.class.getName(), new ConstructorAssignmentOrderFixer()),
				Map.entry(ControlFlowBracesCheck.class.getName(), new ControlFlowBracesFixer()),
				Map.entry(EmptyBodyCheck.class.getName(), new EmptyBodyFixer()),
				Map.entry(ExplicitInitializationCheck.class.getName(), new ExplicitInitializationFixer()),
				Map.entry(FieldConsolidationCheck.class.getName(), new FieldConsolidationFixer()),
				Map.entry(FieldSortingCheck.class.getName(), new FieldSortingFixer()),
				Map.entry(FinalLocalVariableCheck.class.getName(), new FinalLocalVariableFixer()),
				Map.entry(JitInefficiencyCheck.class.getName(), new JitInefficiencyFixer()),
				Map.entry(LambdaParameterTypeCheck.class.getName(), new LambdaParameterTypeFixer()),
				Map.entry(MultilineCallFormattingCheck.class.getName(), new MultilineCallFormattingFixer()),
				Map.entry(NoArrayTrailingCommaCheck.class.getName(), commaFixer),
				Map.entry(NoFinalParametersCheck.class.getName(), modifierFixer),
				Map.entry(NoBlankLineBetweenSingleCasesCheck.class.getName(), new NoBlankLineBetweenSingleCasesFixer()),
				Map.entry(NoEnumTrailingCommaCheck.class.getName(), commaFixer),
				Map.entry(NoEnumTrailingSemicolonCheck.class.getName(), new NoEnumTrailingSemicolonFixer()),
				Map.entry(NoUnnecessaryThisCheck.class.getName(), new NoUnnecessaryThisFixer()),
				Map.entry(OneStatementPerLineCheck.class.getName(), new OneStatementPerLineFixer()),
				Map.entry(PreferBulkOperationCheck.class.getName(), new PreferBulkOperationFixer()),
				Map.entry(PreferCollectionInterfaceCheck.class.getName(), new PreferCollectionInterfaceFixer()),
				Map.entry(PreferDirectBooleanReturnCheck.class.getName(), new PreferDirectBooleanReturnFixer()),
				Map.entry(PreferDoWhileCheck.class.getName(), new PreferDoWhileFixer()),
				Map.entry(PreferExactAssertionCheck.class.getName(), new PreferExactAssertionFixer()),
				Map.entry(PreferImportCheck.class.getName(), new PreferImportFixer()),
				Map.entry(PreferLiteralSuffixCheck.class.getName(), new PreferLiteralSuffixFixer()),
				Map.entry(PreferMathMethodCheck.class.getName(), new PreferMathMethodFixer()),
				Map.entry(PreferPrefixIncrementCheck.class.getName(), new PreferPrefixIncrementFixer()),
				Map.entry(PreferSpecificApiCheck.class.getName(), new PreferSpecificApiFixer()),
				Map.entry(PreferStandardCharsetsCheck.class.getName(), new PreferStandardCharsetsFixer()),
				Map.entry(PreferStaticImportCheck.class.getName(), new PreferStaticImportFixer()),
				Map.entry(PreferStaticImportConstantCheck.class.getName(), new PreferStaticImportConstantFixer()),
				Map.entry(PreferVarCheck.class.getName(), new PreferVarFixer()),
				Map.entry(RecordFormattingCheck.class.getName(), new RecordFormattingFixer()),
				Map.entry(RedundantAnnotationSyntaxCheck.class.getName(), new RedundantAnnotationSyntaxFixer()),
				Map.entry(RedundantArrayCreationCheck.class.getName(), new RedundantArrayCreationFixer()),
				Map.entry(RedundantCastCheck.class.getName(), new RedundantCastFixer()),
				Map.entry(RedundantEqualityBranchCheck.class.getName(), new RedundantEqualityBranchFixer()),
				Map.entry(RedundantImportCheck.class.getName(), deleteLineFixer),
				Map.entry(RedundantModifierCheck.class.getName(), modifierFixer),
				Map.entry(RedundantNumericSuffixCheck.class.getName(), new RedundantNumericSuffixFixer()),
				Map.entry(TestCodeAnnotationsCheck.class.getName(), new TestCodeAnnotationsFixer()),
				Map.entry(UnusedImportsCheck.class.getName(), new UnusedImportsFixer()),
				Map.entry(UpperEllCheck.class.getName(), new UpperEllFixer())
		);
	}

	@CheckReturnValue
	@Nonnull
	static ApplyFixesResult applyFixes(
			@Nonnull List<String> lines,
			@Nonnull List<AuditEvent> violations,
			@Nonnull Map<String, CheckstyleFixer> fixers
	) {
		return applyFixes(lines, violations, fixers, Map.of());
	}

	@CheckReturnValue
	@Nonnull
	static ApplyFixesResult applyFixes(
			@Nonnull List<String> lines,
			@Nonnull List<AuditEvent> violations,
			@Nonnull Map<String, CheckstyleFixer> fixers,
			@Nonnull Map<String, CheckstyleFixer> moduleIdFixers
	) {
		return applyFixes(lines, violations, fixers, moduleIdFixers, false);
	}

	/**
	 * Fixes {@code violations} in {@code lines}, or none when {@link #fileSkip} gives a reason to leave
	 * the file alone.
	 */
	@CheckReturnValue
	@Nonnull
	static ApplyFixesResult applyFixes(
			@Nonnull List<String> lines,
			@Nonnull List<AuditEvent> violations,
			@Nonnull Map<String, CheckstyleFixer> fixers,
			@Nonnull Map<String, CheckstyleFixer> moduleIdFixers,
			boolean pinsPositions
	) {
		// a statement split only lays out the code the pass's other fixes leave, and a fix that reads that
		// layout (a collapse keeping its comment above a tail opening a text block) must see it unsplit,
		// so splits come after every other event of the pass
		violations.sort(
				Comparator.comparing((AuditEvent event) ->
						OneStatementPerLineCheck.class.getName().equals(event.getSourceName())
				)
						.thenComparing(Comparator.comparingInt(AuditEvent::getLine).reversed())
						.thenComparing(Comparator.comparingInt(AuditEvent::getColumn).reversed())
		);

		final var fileName = violations.isEmpty() ? null : violations.getFirst().getFileName();
		final var namedFile = requireNonNullElse(fileName, UNNAMED_FILE);
		final var landed = new ArrayList<LandedFix>();
		final var preFixUsedImports = collectUsedImports(lines);
		final var source = List.copyOf(lines);
		final var importsToAdd = new TreeSet<String>();
		final var skippedReasons = new LinkedHashMap<String, List<String>>();
		final var reportedByCheck = new LinkedHashMap<String, Set<Long>>();
		final var gate = new PassGate();
		final var fileSkip = violations.isEmpty() ? null : fileSkip(source, pinsPositions);
		var fixed = 0;
		// a fixer whose edit binds more than the construct it was called for asks whether its check
		// reported the others too, which only the whole event list can answer
		for (var event : violations) {
			final var index = event.getLine() - 1;
			if (index < 0 || index >= source.size())
				continue;
			final var position = FixContext.positionKey(index, eventCharIndex(source.get(index), event));
			reportedByCheck.computeIfAbsent(event.getSourceName(), k -> new HashSet<>()).add(position);
		}
		try {
			if (fileName != null)
				FixContext.setFilePath(fileName);
			FixContext.setLiveBuffer(lines, source);
			for (var event : violations) {
				final var checkName = extractCheckShortName(event);
				final var fixer = resolveFixer(event, fixers, moduleIdFixers);
				if (fixer == null) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_NO_FIXER);
					continue;
				}
				if (event.getSeverityLevel() != SeverityLevel.ERROR) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_SEVERITY);
					continue;
				}
				if (fileSkip != null) {
					trackSkip(skippedReasons, checkName, fileSkip);
					continue;
				}
				if (OneStatementPerLineCheck.class.getName().equals(event.getSourceName())
						&& gate.holdsBackSplit(event.getLine() - 1)
						|| gate.holdsBack(lines, event, checkName, fixer)) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_SUPPRESSED);
					continue;
				}
				final var lineIndex = event.getLine() - 1;
				if (lineIndex < 0 || lineIndex >= lines.size()) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_BOUNDS);
					continue;
				}
				final var charColumn = eventCharIndex(lines.get(lineIndex), event);
				final var eventLine = lines.get(lineIndex);
				FixContext.setViolation(event.getViolation());
				FixContext.setReportedPositions(reportedByCheck.getOrDefault(event.getSourceName(), Set.of()));
				// every applied fix edits lines in place and is counted in fixed, so the count
				// identifies an unchanged buffer
				FixContext.setBufferVersion(fixed);
				final FixAttempt attempt;
				try {
					attempt = requireNonNull(fixer.fix(lines, lineIndex, charColumn), "fix returned null");
				}
				// the fixer only saw that the buffer stopped parsing; the culprit is an earlier fix
				catch (FixBrokeParseError e) {
					throw requireNonNullElse(blameFix(source, landed, namedFile), e);
				}
				// one violation the fixer cannot survive must not abandon the run: files
				// already rewritten stay written, and the rest still get fixed. A
				// VirtualMachineError other than a blown stack is not survivable, so it
				// propagates and leaves the current file untouched rather than writing a
				// half-fixed one.
				catch (RuntimeException | AssertionError | LinkageError | StackOverflowError e) {
					System.err.println(checkName + " fixer failed at " + event.getFileName() + ":" + event.getLine());
					e.printStackTrace();
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_ERROR);
					continue;
				}
				if (attempt instanceof SkipResult(String reason)) {
					trackSkip(skippedReasons, checkName, reason);
					continue;
				}
				final var result = (FixResult) attempt;
				if (result.startLine() < 0 || result.startLine() > lines.size()
						|| result.endLine() >= lines.size()) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_BOUNDS);
					continue;
				}
				// a replacement that is the text it replaces leaves the violation standing, but
				// counting it as a fix flips needsAnotherPass and sends the file round the pass loop
				// until the limit, reporting it as still changing. An import insertion is a change
				// even when the lines match, so a fix carrying one is never a no-op
				if (result.importsToAdd().isEmpty() && replacesNothing(lines, result)) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_NO_CHANGE);
					continue;
				}
				if (gate.holdsBackImports(importsToAdd, result.importsToAdd())) {
					trackSkip(skippedReasons, checkName, SkipMessages.FIX_SUPPRESSED);
					continue;
				}
				splice(lines, result);
				landed.add(new LandedFix(checkName, event.getLine(), result));
				importsToAdd.addAll(result.importsToAdd());
				gate.landed(lineIndex, eventLine, checkName, result);
				++fixed;
			}
		}
		finally {
			FieldConsolidationFixer.clearCache();
			FieldRewriteVerifier.clearCache();
			FixerAst.clearCache();
			FixContext.clearBufferVersion();
			FixContext.clearFilePath();
			FixContext.clearLiveBuffer();
			FixContext.clearReportedPositions();
			FixContext.clearViolation();
			ProvenTypes.clearForRoot();
			RedundantCastCheck.clearCache();
		}

		var needsAnotherPass = gate.deferred();
		final var beforeImports = importsToAdd.isEmpty() ? null : List.copyOf(lines);
		if (!importsToAdd.isEmpty() && insertMissingImports(lines, importsToAdd) > 0)
			needsAnotherPass = true;
		if (fixed > 0) {
			final var parseError = parseBreak(source, lines);
			if (parseError != null) {
				if (beforeImports != null && parseError(beforeImports) == null) {
					throw new FixBrokeParseError(
							"Inserting imports " + importsToAdd + " into " + namedFile + " left it unparseable: "
									+ parseError
					);
				}
				throw requireNonNullElseGet(
						blameFix(source, landed, namedFile),
						() -> new FixBrokeParseError(
								"The fixes in " + namedFile
										+ " left it unparseable, though every prefix of them replays parseable: "
										+ parseError
						)
				);
			}
		}
		if (!needsAnotherPass && fixed > 0 && !preFixUsedImports.isEmpty()) {
			final var postFixImportLines = new HashSet<String>();
			for (var line : lines) {
				final var stripped = line.strip();
				if (stripped.startsWith("import "))
					postFixImportLines.add(stripped);
			}
			final var postFixBody = collectBodyLines(lines);
			for (var entry : preFixUsedImports.entrySet()) {
				if (postFixImportLines.contains(entry.getKey())
						&& !JavaSourceScanner.containsIdentifier(postFixBody, entry.getValue())) {
					needsAnotherPass = true;
					break;
				}
			}
		}

		final var immutableReasons = new LinkedHashMap<String, List<String>>();
		for (var entry : skippedReasons.entrySet())
			immutableReasons.put(entry.getKey(), List.copyOf(entry.getValue()));
		return new ApplyFixesResult(fixed, needsAnotherPass, Map.copyOf(immutableReasons));
	}

	/**
	 * The error naming a fix of {@code landed} that left {@code source}, a parseable buffer, replayed
	 * up to it, unparseable, or null when the whole replay parses. Bisected, so a pass of thousands of
	 * fixes costs a few parses: any fix whose prefix parses and whose own replay does not broke a
	 * parseable buffer, so when a later fix repaired an earlier break and another broke it again,
	 * either breaker is a true answer.
	 */
	@CheckReturnValue
	@Nullable
	private static FixBrokeParseError blameFix(
			@Nonnull List<String> source,
			@Nonnull List<LandedFix> landed,
			@Nonnull String fileName
	) {
		var error = parseError(replay(source, landed, landed.size()));
		if (error == null)
			return null;
		var parses = 0;
		var fails = landed.size();
		while (fails - parses > 1) {
			final var mid = (parses + fails) >>> 1;
			final var midError = parseError(replay(source, landed, mid));
			if (midError == null)
				parses = mid;
			else {
				error = midError;
				fails = mid;
			}
		}
		final var culprit = landed.get(fails - 1);
		return new FixBrokeParseError(
				culprit.checkName() + " fix at " + fileName + ":" + culprit.line() + " left the file unparseable: "
						+ error
		);
	}

	/**
	 * Whether a line spliced in after {@code idx} lands outside every comment and text block. The walk
	 * passes the lines a multi-line comment or text block covers entirely, which carry no code and so
	 * are never an insertion point anyway, then asks whether the first line that does carry code still
	 * begins inside one. When it does, the directive on {@code idx} opened a comment that the next
	 * code line closes and there is no whole line between the two: splicing before that line writes the
	 * import into the comment, and splicing after it writes it past the type declaration.
	 */
	@CheckReturnValue
	private static boolean canAnchorAfter(
			@Nonnull List<String> maskedLines, @Nonnull List<Boolean> masked, int idx
	) {
		var next = idx + 1;
		while (next < maskedLines.size() && masked.get(next) && maskedLines.get(next).isBlank())
			++next;
		return next >= masked.size() || !masked.get(next);
	}

	/** The class of {@code checkName}, a key of {@link #FIXERS}. */
	@CheckReturnValue
	@Nonnull
	private static Class<?> checkClass(@Nonnull String checkName) {
		try {
			return Class.forName(checkName);
		}
		catch (ClassNotFoundException e) {
			throw new IllegalStateException(e);
		}
	}

	/**
	 * The filters {@code checkerConfig} hangs on the Checker itself (a {@code SuppressionFilter}),
	 * configured as the Checker configures them.
	 */
	@CheckReturnValue
	@Nonnull
	static FilterSet checkerFilters(@Nonnull DefaultConfiguration checkerConfig) throws CheckstyleException {
		final var factory = checkerModuleFactory();
		final var filters = new FilterSet();
		for (var child : checkerConfig.getChildren()) {
			if (factory.createModule(child.getName()) instanceof Filter filter) {
				if (filter instanceof Configurable configurable)
					configurable.configure(child);
				filters.addFilter(filter);
			}
		}
		return filters;
	}

	/** Creates the Checker's child modules by name, as the Checker itself does. */
	@CheckReturnValue
	@Nonnull
	private static PackageObjectFactory checkerModuleFactory() {
		return new PackageObjectFactory(
				Checker.class.getPackage().getName(), NoArrayTrailingCommaCheck.class.getClassLoader()
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> collectBodyLines(@Nonnull List<String> lines) {
		final var bodyLines = new ArrayList<String>();
		for (var line : lines) {
			final var trimmed = line.strip();
			if (trimmed.startsWith("import ") || trimmed.startsWith("package "))
				continue;
			bodyLines.add(line);
		}
		return bodyLines;
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, String> collectUsedImports(@Nonnull List<String> lines) {
		final var imports = new LinkedHashMap<String, String>();
		for (var line : lines) {
			final var parsed = ImportLine.parse(line);
			if (parsed == null || parsed.wildcard())
				continue;
			final var fqn = parsed.fqn();
			final var dotIdx = fqn.lastIndexOf('.');
			if (dotIdx < 0)
				continue;
			imports.put(line.strip(), fqn.substring(dotIdx + 1));
		}
		if (imports.isEmpty())
			return Map.of();
		final var bodyLines = collectBodyLines(lines);
		final var usedImports = new LinkedHashMap<String, String>();
		for (var entry : imports.entrySet()) {
			if (JavaSourceScanner.containsIdentifier(bodyLines, entry.getValue()))
				usedImports.put(entry.getKey(), entry.getValue());
		}
		return usedImports;
	}

	/**
	 * Orders two import groups, each named by the first package segment its imports share, the way
	 * this project lays them out: every other group alphabetically, then {@code java}, then
	 * {@code javax}.
	 */
	@CheckReturnValue
	private static int compareImportGroups(@Nonnull String segment, @Nonnull String other) {
		final var byRank = Integer.compare(LAST_IMPORT_GROUPS.indexOf(segment), LAST_IMPORT_GROUPS.indexOf(other));
		return byRank != 0 ? byRank : segment.compareTo(other);
	}

	/**
	 * Clamps {@code dryRunTotal} up to
	 * {@code fixable} so the denominator is never less than the numerator
	 * (a stale {@code dryRunTotal} from an earlier {@code check} run can
	 * legitimately be lower than the current fix count).
	 */
	@CheckReturnValue
	@Nullable
	@VisibleForTesting
	static String computeHint(int fixable, int dryRunTotal, @Nonnull String taskName) {
		return formatHintMessage(fixable, Math.max(dryRunTotal, fixable), taskName);
	}

	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static DefaultConfiguration createCheckerConfig(@Nonnull String minSdk) {
		return createCheckerConfig(minSdk, CheckstylePlugin.UNLIMITED, LineLength.DEFAULT_MAX_LINE_LENGTH, null);
	}

	/**
	 * The Checker the fix pipeline runs: every fixable check, each that measures a line held to
	 * {@code maxLineLength}, each gated on a platform given {@code minSdk} and {@code javaRelease}, with
	 * the user's {@code suppressions.xml} from {@code configDirectory} applied when there is one, as
	 * the bundled config applies it, so a file {@code checkstyle} reports clean is never rewritten.
	 */
	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static DefaultConfiguration createCheckerConfig(
			@Nonnull String minSdk, @Nonnull String javaRelease, int maxLineLength, @Nullable File configDirectory
	) {
		final var treeWalkerConfig = new DefaultConfiguration(TreeWalker.class.getName());
		treeWalkerConfig.addProperty("tabWidth", String.valueOf(LineLength.TAB_WIDTH));
		for (var checkName : FIXERS.keySet()) {
			final var check = checkClass(checkName);
			final var checkConfig = new DefaultConfiguration(checkName);
			if (checkName.equals(FinalLocalVariableCheck.class.getName()))
				checkConfig.addProperty("validateEnhancedForLoopVariable", "false");
			if (AbstractLineLimitCheck.class.isAssignableFrom(check))
				checkConfig.addProperty(LineLength.MAX_LINE_LENGTH_PROPERTY, String.valueOf(maxLineLength));
			if (gatedOn(check, CheckstylePlugin.JAVA_RELEASE))
				checkConfig.addProperty(CheckstylePlugin.JAVA_RELEASE, javaRelease);
			if (gatedOn(check, CheckstylePlugin.MIN_SDK))
				checkConfig.addProperty(CheckstylePlugin.MIN_SDK, minSdk);
			if (checkName.equals(PreferImportCheck.class.getName()))
				checkConfig.addProperty("ignoredAnnotations", PreferImportCheck.DEFAULT_IGNORED_ANNOTATIONS);
			if (checkName.equals(PreferVarCheck.class.getName()))
				checkConfig.addProperty("allowedMethods", ALLOWED_METHODS);
			treeWalkerConfig.addChild(checkConfig);
		}

		final var checkerConfig = new DefaultConfiguration("Checker");
		// the fixers read and write UTF-8, so the reported columns must come from the same decoding
		checkerConfig.addProperty("charset", StandardCharsets.UTF_8.name());
		// the Checker-level regex modules report columns too, at the Checker's own tab width
		checkerConfig.addProperty("tabWidth", String.valueOf(LineLength.TAB_WIDTH));
		if (configDirectory != null) {
			final var suppressionConfig = new DefaultConfiguration("SuppressionFilter");
			suppressionConfig.addProperty("file", new File(configDirectory, SUPPRESSIONS_FILE).getPath());
			suppressionConfig.addProperty("optional", "true");
			checkerConfig.addChild(suppressionConfig);
		}
		checkerConfig.addChild(treeWalkerConfig);

		final var blankAfterBreakConfig = new DefaultConfiguration("RegexpMultiline");
		blankAfterBreakConfig.addProperty("id", BLANK_LINE_AFTER_BREAK_ID);
		blankAfterBreakConfig.addProperty("format", "break\\s*;\\n[^\\S\\n]*(case |default[\\s:])");
		blankAfterBreakConfig.addProperty("message", FixableCheckNames.BLANK_LINE_AFTER_BREAK_MESSAGE);
		checkerConfig.addChild(blankAfterBreakConfig);

		final var blankAfterClassBraceConfig = new DefaultConfiguration("RegexpMultiline");
		blankAfterClassBraceConfig.addProperty("id", BLANK_LINE_AFTER_CLASS_BRACE_ID);
		blankAfterClassBraceConfig.addProperty("format", "(class|interface|enum|record)\\s+\\w[^{]*\\{\\s*\\n\\s*\\n");
		blankAfterClassBraceConfig.addProperty("message", FixableCheckNames.BLANK_LINE_AFTER_CLASS_BRACE_MESSAGE);
		checkerConfig.addChild(blankAfterClassBraceConfig);

		final var blankBeforeCloseBraceConfig = new DefaultConfiguration("RegexpMultiline");
		blankBeforeCloseBraceConfig.addProperty("id", BLANK_LINE_BEFORE_CLOSING_BRACE_ID);
		blankBeforeCloseBraceConfig.addProperty("format", "\\n[^\\S\\n]*\\n[^\\S\\n]*\\}");
		blankBeforeCloseBraceConfig.addProperty("message", FixableCheckNames.BLANK_LINE_BEFORE_CLOSING_BRACE_MESSAGE);
		checkerConfig.addChild(blankBeforeCloseBraceConfig);

		final var doubleBlankConfig = new DefaultConfiguration("RegexpMultiline");
		doubleBlankConfig.addProperty("id", DOUBLE_BLANK_LINES_ID);
		doubleBlankConfig.addProperty("format", "\\n\\s*\\n\\s*\\n");
		doubleBlankConfig.addProperty("message", FixableCheckNames.DOUBLE_BLANK_LINES_MESSAGE);
		checkerConfig.addChild(doubleBlankConfig);

		final var trailingNewlineConfig = new DefaultConfiguration("RegexpMultiline");
		trailingNewlineConfig.addProperty("id", TRAILING_NEWLINE_ID);
		trailingNewlineConfig.addProperty("format", "\\n\\z");
		trailingNewlineConfig.addProperty("message", FixableCheckNames.TRAILING_NEWLINE_MESSAGE);
		checkerConfig.addChild(trailingNewlineConfig);

		final var trailingWsConfig = new DefaultConfiguration("RegexpSingleline");
		trailingWsConfig.addProperty("id", TRAILING_WHITESPACE_ID);
		trailingWsConfig.addProperty("format", "[ \\t]+$");
		trailingWsConfig.addProperty("message", FixableCheckNames.TRAILING_WHITESPACE_MESSAGE);
		checkerConfig.addChild(trailingWsConfig);

		return checkerConfig;
	}

	/**
	 * @return {needsAnotherPass ? 1 : 0, totalFixed, filesNotProcessed}
	 */
	@VisibleForTesting
	static int[] doExecute(
			@Nonnull DefaultConfiguration checkerConfig,
			boolean dryRun,
			@Nonnull List<File> files
	) throws CheckstyleException, IOException {
		return doExecute(
				checkerConfig,
				dryRun,
				files,
				new ArrayList<>(),
				new HashMap<>(),
				new HashSet<>(),
				new HashSet<>(),
				FIXERS,
				MODULE_ID_FIXERS
		);
	}

	/**
	 * Fixes {@code files} with the given fixers and adds to {@code changed} every file this pass
	 * rewrote, to {@code originals} the long lines ({@link #longLines}) of each before its first
	 * rewrite, and to {@code unprocessed} every file it could not process. A file the pass's fixes
	 * would leave unparseable, though it parsed before, fails the run with {@link FixBrokeParseError}
	 * before it is written; files written earlier stay written. A dry run prints the error and leaves
	 * that file out of the count instead.
	 *
	 * <p>Removes from {@code unsettled} every file the pass finds nothing to fix in: one with no error
	 * once all are checked, any other once its turn comes, so the ones a throwing pass never got to
	 * stay in it.
	 *
	 * @return {needsAnotherPass ? 1 : 0, totalFixed, filesNotProcessed}
	 */
	@VisibleForTesting
	static int[] doExecute(
			@Nonnull DefaultConfiguration checkerConfig,
			boolean dryRun,
			@Nonnull List<File> files,
			@Nonnull List<File> changed,
			@Nonnull Map<File, Set<String>> originals,
			@Nonnull Set<File> unprocessed,
			@Nonnull Set<File> unsettled,
			@Nonnull Map<String, CheckstyleFixer> fixers,
			@Nonnull Map<String, CheckstyleFixer> moduleIdFixers
	) throws CheckstyleException, IOException {
		final var checker = new Checker();
		final var filters = checkerFilters(checkerConfig);
		final var listener = new ViolationsByFileListener(filters);
		final var unprocessable = new ArrayList<File>();
		try {
			checker.setModuleClassLoader(NoArrayTrailingCommaCheck.class.getClassLoader());
			checker.configure(withoutFilters(checkerConfig));
			checker.addListener(listener);
			// one file per call, because Checker.process abandons every file after the first it
			// cannot process, and a file that does not parse is exactly that. Such a file reaches
			// the loop below with no violations at all, not even from the line-based modules that
			// need no parse, so it is abandoned whole without anything downstream excluding it
			for (var file : files) {
				try {
					checker.process(List.of(file));
				}
				// Checkstyle rethrows a per-file Exception as a CheckstyleException but a per-file
				// Error as a plain java.lang.Error carrying it, so catching the first alone would
				// still let one check that blows the stack end the whole run. Note the wrapper's own
				// type is Error, so catching StackOverflowError here would never match
				catch (CheckstyleException | Error e) {
					final var cause = e.getCause();
					if (e instanceof Error
							&& !(cause instanceof StackOverflowError || cause instanceof LinkageError
									|| cause instanceof AssertionError))
						throw e;
					unprocessable.add(file);
					System.err.println("Skipping " + file + ": " + innermostMessage(e));
				}
			}
		}
		finally {
			checker.destroy();
		}
		for (var file : files) {
			final var violations = listener.getViolationsByFile().getOrDefault(file.getAbsolutePath(), List.of());
			if (!unprocessable.contains(file)
					&& violations.stream().noneMatch(event -> event.getSeverityLevel() == SeverityLevel.ERROR))
				unsettled.remove(file);
		}
		final var maxLineLength = maxLineLengthOf(checkerConfig);
		final var pinned = SuppressionPositions.read(checkerConfig);

		var needsAnotherPass = false;
		var filesFixed = 0;
		var totalFixed = 0;
		var totalSkipped = 0;
		final var allSkippedReasons = new LinkedHashMap<String, List<String>>();

		for (var entry : listener.getViolationsByFile().entrySet()) {
			final var filePath = Path.of(entry.getKey());
			final var violations = entry.getValue();
			final var totalViolations = violations.size();

			final String source;
			try {
				source = Files.readString(filePath);
			}
			// one unreadable file (not UTF-8, permissions, a dangling symlink) must not
			// abandon the run and leave the files already rewritten without a summary, but it
			// counts as unprocessed so the run cannot end green over it
			catch (IOException e) {
				unprocessable.add(filePath.toFile());
				System.err.println("Skipping " + filePath + ": " + e);
				continue;
			}
			final var lines = splitPreservingTrailingNewline(source);
			final var fileName = entry.getKey();
			FixContext.setMaxLineLength(maxLineLength);
			// an event the check would report there, or one it did report there that a filter matching
			// more than the check and line (a message) dropped
			FixContext.setSuppressed((check, line) ->
					!filters.accept(new AuditEvent(
							checker,
							fileName,
							new Violation(line, 0, null, "", null, SeverityLevel.ERROR, null, check, "")
					))
							|| listener.dropped(fileName, check, line)
			);
			final ApplyFixesResult result;
			try {
				result = applyFixes(lines, violations, fixers, moduleIdFixers, pinned.pinsPositionsIn(fileName));
			}
			// a dry run writes nothing and only counts for a hint, so a fixer bug fails the real run alone
			catch (FixBrokeParseError e) {
				if (!dryRun)
					throw e;
				System.err.println(e.getMessage());
				continue;
			}
			finally {
				FixContext.clearMaxLineLength();
				FixContext.clearSuppressed();
			}

			if (result.fixCount() > 0) {
				if (!dryRun) {
					try {
						writeAtomically(filePath, String.join(dominantLineSeparator(source), lines));
					}
					catch (IOException e) {
						unprocessable.add(filePath.toFile());
						System.err.println("Could not write " + filePath + ": " + e);
						continue;
					}
				}
				changed.add(filePath.toFile());
				originals.computeIfAbsent(
						filePath.toFile(), file -> longLines(splitPreservingTrailingNewline(source), maxLineLength)
				);
				++filesFixed;
				totalFixed += result.fixCount();
			}
			else
				unsettled.remove(filePath.toFile());
			if (result.needsAnotherPass())
				needsAnotherPass = true;
			totalSkipped += totalViolations - result.fixCount();
			for (var skipEntry : result.skippedReasons().entrySet()) {
				allSkippedReasons.computeIfAbsent(
						skipEntry.getKey(), k -> new ArrayList<>()
				).addAll(skipEntry.getValue());
			}
		}

		if (!dryRun && (totalFixed > 0 || totalSkipped > 0)) {
			System.out.println(
					"Fixed " + totalFixed + " violations in " + filesFixed + " files (" + totalSkipped + " skipped)"
			);
			printSkipSummary(allSkippedReasons);
		}
		// a dry run acts on none of this and finalizes a check task that already reported the file,
		// so only the real run summarizes
		if (!dryRun && !unprocessable.isEmpty())
			System.err.println("Could not process: " + unprocessable);
		unprocessed.addAll(unprocessable);
		return new int[]{needsAnotherPass ? 1 : 0, totalFixed, unprocessable.size()};
	}

	/**
	 * The line terminator most of {@code content}'s lines end with, which a rewrite writes every line
	 * with: {@code \r\n}, a lone {@code \r} or {@code \n}. A tie, and a file with no terminator at
	 * all, goes to {@code \n}, then to {@code \r\n} over {@code \r}.
	 */
	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static String dominantLineSeparator(@Nonnull String content) {
		var carriageReturns = 0;
		var crlfs = 0;
		var lineFeeds = 0;
		for (var i = 0; i < content.length(); ++i) {
			final var c = content.charAt(i);
			if (c == '\n')
				++lineFeeds;
			else if (c == '\r') {
				if (i + 1 < content.length() && content.charAt(i + 1) == '\n') {
					++crlfs;
					++i;
				}
				else
					++carriageReturns;
			}
		}
		if (lineFeeds >= crlfs && lineFeeds >= carriageReturns)
			return "\n";
		return crlfs >= carriageReturns ? "\r\n" : "\r";
	}

	/**
	 * The index into {@code line}'s chars of the column {@code event} reports, which checkstyle
	 * counts in code points with tabs expanded.
	 */
	@CheckReturnValue
	static int eventCharIndex(@Nonnull String line, @Nonnull AuditEvent event) {
		final var codePointColumn = tabColumnToCodePointColumn(line, event.getColumn() - 1);
		return LineText.charIndexOfColumn(line, Math.clamp(codePointColumn, 0, line.codePointCount(0, line.length())));
	}

	@CheckReturnValue
	@Nonnull
	static String extractCheckShortName(@Nonnull AuditEvent event) {
		final var moduleId = event.getModuleId();
		if (moduleId != null && !moduleId.isEmpty())
			return moduleId;
		final var source = event.getSourceName();
		if (source != null && !source.isEmpty()) {
			final var dot = source.lastIndexOf('.');
			return dot >= 0 ? source.substring(dot + 1) : source;
		}
		return "unknown";
	}

	/**
	 * Why no fixer may run on the file {@code lines} are, or null when they may. None may when its
	 * {@linkplain EscapedDelimiters#hideCode escaped delimiters hide code}. A fix also joins, splits,
	 * inserts and deletes lines, which would move code into or out of the lines a
	 * {@linkplain SourceComments#holdsLineCount line-counting comment} suppresses checks on, or the
	 * suppressions file pins ({@code pinsPositions}).
	 */
	@CheckReturnValue
	@Nullable
	private static String fileSkip(@Nonnull List<String> lines, boolean pinsPositions) {
		if (EscapedDelimiters.hideCode(lines))
			return SkipMessages.FIX_HIDDEN_CODE;
		if (SourceComments.holdsLineCount(SourceComments.scan(lines)))
			return SkipMessages.FIX_LINE_COUNT_SUPPRESSION;
		return pinsPositions ? SkipMessages.FIX_SUPPRESSIONS_POSITIONS : null;
	}

	/** The leading identifier of {@code name}, a qualified name that may start with whitespace. */
	@CheckReturnValue
	@Nonnull
	private static String firstSegment(@Nonnull String name) {
		final var stripped = name.strip();
		return stripped.substring(0, LineText.identEnd(stripped, 0));
	}

	@CheckReturnValue
	@Nonnull
	public static Set<String> fixableSourceNames() {
		final var names = new HashSet<>(FIXERS.keySet());
		names.addAll(MODULE_ID_FIXERS.keySet());
		return names;
	}

	@CheckReturnValue
	@Nonnull
	public static String fixerAllowedMethods() {
		return ALLOWED_METHODS;
	}

	@CheckReturnValue
	@Nonnull
	public static String fixerIgnoredAnnotations() {
		return PreferImportCheck.DEFAULT_IGNORED_ANNOTATIONS;
	}

	/**
	 * Fixes {@code files} pass after pass, re-checking only the files the last pass rewrote, since a
	 * fix can leave a violation only a fresh check run reports. Returns how many passes ran. A pass
	 * whose fixes settled and that only wrapped long lines is not one of {@code maxPasses}, so the
	 * pass checking the wrapped files still runs.
	 *
	 * <p>A run cut off by {@code maxPasses} or a failure also wraps the long lines of the files that
	 * had settled by then, though no pass checks them again, so the message about the limit names
	 * them too. After a failure those are the files with no error left and the ones the failing pass
	 * found nothing to fix in. A failure of that wrap is added to the one it follows as suppressed.
	 * Nothing is wrapped after the memory ran out ({@link #ranOutOfMemory}), since a write that fails
	 * for want of it can leave a file cut short.
	 *
	 * <p>Throws {@link IOException} at the end when some file could not be processed (Checkstyle
	 * could not check it, its fixes could not read or write it, or its long lines could not be
	 * wrapped), after every other file has been fixed and written. Nothing more is done to such a
	 * file, and the run would otherwise end green over it.
	 */
	@VisibleForTesting
	static int fixUntilSettled(
			@Nonnull DefaultConfiguration checkerConfig,
			@Nonnull List<File> files,
			int maxPasses,
			@Nonnull Map<String, CheckstyleFixer> fixers,
			@Nonnull Map<String, CheckstyleFixer> moduleIdFixers
	) throws CheckstyleException, IOException {
		var limit = maxPasses;
		var passes = 0;
		var pending = files;
		// its keys are the files the run has rewritten, in the order it first did
		final var originals = new LinkedHashMap<File, Set<String>>();
		final var rewrapped = new HashMap<File, Integer>();
		final var unprocessed = new HashSet<File>();
		final var wrapChecked = new HashSet<File>();
		do {
			final var changed = new ArrayList<File>();
			final var unsettled = new HashSet<>(pending);
			var wrapping = false;
			try {
				doExecute(
						checkerConfig,
						false,
						pending,
						changed,
						originals,
						unprocessed,
						unsettled,
						fixers,
						moduleIdFixers
				);
				// the long lines are only wrapped once the fixes settle, so a later fix still shortening
				// one (an annotation moving onto its own line) does not leave it wrapped for nothing. The
				// wrapped files are checked again, since a wrap can owe another fix (braces round a body).
				// The last allowed pass wraps the files settled by then, unchecked if others still change,
				// as another run would take the lines for the user's own
				final var allSettled = changed.isEmpty();
				if (allSettled || passes + 1 >= limit) {
					wrapping = true;
					final var wrapped = rewrapSettled(
							without(originals.keySet(), changed),
							originals,
							rewrapped,
							unprocessed,
							wrapChecked,
							checkerConfig
					);
					if (allSettled && !wrapped.isEmpty())
						++limit;
					changed.addAll(wrapped);
				}
			}
			// every way out of a pass leaves the same files rewritten, not just a broken parse
			catch (CheckstyleException | IOException | RuntimeException | Error e) {
				unsettled.addAll(changed);
				final var settled = without(originals.keySet(), unsettled);
				if (!wrapping && !settled.isEmpty() && !ranOutOfMemory(e)) {
					try {
						rewrapSettled(settled, originals, rewrapped, unprocessed, wrapChecked, checkerConfig);
					}
					catch (CheckstyleException | RuntimeException | Error wrapFailure) {
						suppress(e, wrapFailure);
					}
				}
				printRewrapSummary(rewrapped);
				if (!originals.isEmpty())
					System.err.println("Rewritten before the failure and left on disk: " + originals.keySet());
				throw e;
			}
			pending = changed;
			++passes;
		}
		while (!pending.isEmpty() && passes < limit);
		printRewrapSummary(rewrapped);
		if (!pending.isEmpty()) {
			System.err.println(
					"Stopped after " + passes
							+ " fix passes with files still changing, run the task again to finish them: " + pending
			);
		}
		if (!unprocessed.isEmpty()) {
			if (!originals.isEmpty())
				System.err.println("Rewritten and left on disk: " + originals.keySet());
			throw new IOException(
					"Fixed and wrote every readable file; could not process " + unprocessed.size()
							+ " of them, listed above"
			);
		}
		return passes;
	}

	@CheckReturnValue
	@Nullable
	@VisibleForTesting
	static String formatHintMessage(int fixable, int total, @Nonnull String taskName) {
		if (fixable <= 0)
			return null;
		if (fixable == total)
			return "Run ./gradlew " + taskName + " to auto-fix all " + fixable + " violations.";
		return "Run ./gradlew " + taskName + " to auto-fix " + fixable + " of " + total + " violations.";
	}

	/**
	 * Whether a config hands {@code check} the version property {@code property}: it takes it, by a
	 * setter of its own or inherited, and is not one of the {@link #UNGATED_INHERITORS}.
	 */
	@CheckReturnValue
	static boolean gatedOn(@Nonnull Class<?> check, @Nonnull String property) {
		final var setter = "set" + Character.toUpperCase(property.charAt(0)) + property.substring(1);
		return !UNGATED_INHERITORS.get(property).contains(check.getName())
				&& Stream.of(check.getMethods()).anyMatch(method -> method.getName().equals(setter));
	}

	/**
	 * Where {@link #splitImportLines} cuts {@code line}, masked as {@code maskedLine}: just past each
	 * import's {@code ;} and the {@code ;}s and whitespace after it, for every import the line leads
	 * with, one after the other. The last import is not cut off what follows it when that is blank
	 * once masked and {@code anchorable} says an insertion can go right after the line.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Integer> importCuts(@Nonnull String line, @Nonnull String maskedLine, boolean anchorable) {
		var lastCode = maskedLine.length() - 1;
		while (lastCode >= 0 && Character.isWhitespace(maskedLine.charAt(lastCode)))
			--lastCode;
		final var cuts = new ArrayList<Integer>();
		var from = 0;
		while (true) {
			var start = from;
			while (start <= lastCode && Character.isWhitespace(maskedLine.charAt(start)))
				++start;
			final var semicolon = maskedLine.indexOf(';', start);
			// LineText.startsWithSeparatedWord on the stripped rest, read in place so a packed line
			// is never copied once per import
			if (semicolon < 0 || !maskedLine.startsWith(IMPORT, start) || start + IMPORT.length() > lastCode
					|| !Character.isWhitespace(maskedLine.charAt(start + IMPORT.length())))
				return cuts;
			var splitAt = semicolon + 1;
			while (splitAt < line.length()
					&& (line.charAt(splitAt) == ';' || Character.isWhitespace(line.charAt(splitAt))))
				++splitAt;
			if (splitAt > lastCode && anchorable)
				return cuts;
			cuts.add(splitAt);
			from = splitAt;
		}
	}

	/**
	 * The message of the innermost cause of {@code failure} that has one, falling back to the
	 * failure's own {@code toString}. Checkstyle wraps a parse failure in two layers that each name
	 * the file and neither of which says what is wrong with it; the innermost one carries the line,
	 * the column and the token.
	 */
	@CheckReturnValue
	@Nonnull
	private static String innermostMessage(@Nonnull Throwable failure) {
		var message = failure.getMessage();
		for (var cause = failure.getCause(); cause != null; cause = cause.getCause()) {
			if (cause.getMessage() != null)
				message = cause.getMessage();
		}
		return requireNonNullElseGet(message, failure::toString);
	}

	/**
	 * Splices {@code import fqn;} into the group of the regular imports that share its first
	 * package segment, in sorted position. Otherwise it starts a group of its own ahead of the first
	 * group that sorts after it ({@link #compareImportGroups}), or else below {@code lastImportIdx},
	 * the last import that can anchor one, with a blank line between it and each neighboring group.
	 * Returns the index of the last import once it is in.
	 */
	@CheckReturnValue
	private static int insertIntoGroup(
			@Nonnull List<String> lines,
			@Nonnull List<String> maskedLines,
			@Nonnull List<Boolean> masked,
			int lastImportIdx,
			@Nonnull String fqn
	) {
		final var importLine = "import " + fqn + ";";
		final var segment = firstSegment(fqn);
		var groupStart = -1;
		var groupEnd = -1;
		var laterGroup = -1;
		for (var i = 0; i <= lastImportIdx; ++i) {
			final var line = maskedLines.get(i).strip();
			if (!line.startsWith("import ") || line.startsWith("import static "))
				continue;
			final var order = compareImportGroups(firstSegment(line.substring("import ".length())), segment);
			if (order == 0) {
				if (groupStart < 0)
					groupStart = i;
				groupEnd = i;
			}
			else if (order > 0 && laterGroup < 0)
				laterGroup = i;
		}

		if (groupStart >= 0) {
			var insertIdx = groupEnd + 1;
			for (var i = groupStart; i <= groupEnd; ++i) {
				if (maskedLines.get(i).strip().compareTo(importLine) > 0) {
					insertIdx = i;
					break;
				}
			}
			insertIdx = skipMaskedRun(masked, insertIdx);
			spliceLine(lines, maskedLines, masked, insertIdx, importLine);
			return Math.max(lastImportIdx + 1, insertIdx);
		}

		final var insertIdx = skipMaskedRun(masked, laterGroup < 0 ? lastImportIdx + 1 : laterGroup);
		var importIdx = insertIdx;
		if (laterGroup >= 0)
			spliceLine(lines, maskedLines, masked, insertIdx, "");
		spliceLine(lines, maskedLines, masked, insertIdx, importLine);
		if (insertIdx > 0 && !lines.get(insertIdx - 1).isBlank()) {
			spliceLine(lines, maskedLines, masked, insertIdx, "");
			++importIdx;
		}
		return insertIdx > lastImportIdx ? importIdx : lastImportIdx + (importIdx - insertIdx) + 2;
	}

	/**
	 * Inserts missing import statements into the file lines in sorted position.
	 * Returns the number of imports added; the lines are left untouched when that is zero.
	 */
	static int insertMissingImports(@Nonnull List<String> lines, @Nonnull Set<String> fqns) {
		final var regularToAdd = new TreeSet<String>();
		final var staticToAdd = new TreeSet<String>();
		for (var fqn : fqns) {
			if (fqn.startsWith(STATIC_IMPORT_PREFIX))
				staticToAdd.add(fqn.substring(STATIC_IMPORT_PREFIX.length()));
			else
				regularToAdd.add(fqn);
		}
		for (var declared : ImportLine.declaredIn(lines))
			removeImported(declared.staticImport() ? staticToAdd : regularToAdd, declared);
		var added = 0;
		if (!regularToAdd.isEmpty() || !staticToAdd.isEmpty()) {
			final var moved = new TreeMap<Integer, String>();
			final var movedIdx = splitPackageLine(lines);
			if (movedIdx >= 0)
				moved.put(movedIdx, lines.get(movedIdx));
			splitImportLines(lines, moved);
			added = insertMissingImportsInto(lines, regularToAdd, staticToAdd);
			for (var entry : moved.entrySet())
				separateFromImports(lines, entry.getKey(), entry.getValue());
		}
		return added;
	}

	/**
	 * {@link #insertMissingImports} with {@code regularToAdd} and {@code staticToAdd} holding only the
	 * names the file does not import yet.
	 */
	private static int insertMissingImportsInto(
			@Nonnull List<String> lines,
			@Nonnull Set<String> regularToAdd,
			@Nonnull Set<String> staticToAdd
	) {
		// `masked` marks the lines that BEGIN inside a block comment or text block, which is what
		// decides where a new line may be spliced. `maskedLines` is the same source with every comment
		// and literal blanked, which is what decides whether a line carries a directive at all: a line
		// a multi-line literal covers blanks to nothing and falls out of the scans below on its own,
		// while `*/ import a.B;` keeps the import it really declares
		final var masked = lineStartsMasked(lines);
		final var maskedLines = JavaLineScanner.maskAll(lines);

		var lastImportIdx = -1;
		var lastStaticImportIdx = -1;
		var packageIdx = -1;
		for (var i = 0; i < lines.size(); ++i) {
			final var line = maskedLines.get(i).strip();
			if (startsPackageStatement(line)) {
				packageIdx = statementEnd(maskedLines, i);
				continue;
			}
			if (!LineText.startsWithWord(line, IMPORT))
				continue;

			// an import wrapped across lines may only anchor at its last line: splicing after an earlier
			// one would land the new import between its halves and the file would stop parsing
			final var end = statementEnd(maskedLines, i);
			final var isStatic = LineText.startsWithSeparatedWord(
					String.join(" ", maskedLines.subList(i, end + 1)).strip().substring(IMPORT.length()).strip(),
					"static"
			);
			if (!maskedLines.get(end).strip().endsWith(";") || !canAnchorAfter(maskedLines, masked, end))
				continue;
			if (isStatic)
				lastStaticImportIdx = end;
			else
				lastImportIdx = end;
		}
		// the scans below sort a new import against each existing one by the text of its line, so a
		// wrapped import is read as its whole statement written on its first line, and its other lines
		// are masked like a comment's, which every insertion point skips past
		for (var i = 0; i < maskedLines.size(); ++i) {
			if (!LineText.startsWithWord(maskedLines.get(i).strip(), IMPORT))
				continue;
			final var end = statementEnd(maskedLines, i);
			final var declared = end == i ? null : ImportLine.parse(String.join("\n", maskedLines.subList(i, end + 1)));
			if (declared == null)
				continue;
			maskedLines.set(
					i,
					"import " + (declared.staticImport() ? "static " : "") + declared.fqn()
							+ (declared.wildcard() ? ".*;" : ";")
			);
			for (var j = i + 1; j <= end; ++j) {
				maskedLines.set(j, "");
				masked.set(j, true);
			}
		}

		var addedStatic = 0;

		if (!staticToAdd.isEmpty()) {
			if (lastStaticImportIdx >= 0) {
				for (var fqn : staticToAdd) {
					final var importLine = "import static " + fqn + ";";
					var insertIdx = lastStaticImportIdx + 1;
					for (var i = 0; i <= lastStaticImportIdx; ++i) {
						final var existing = maskedLines.get(i).strip();
						if (existing.startsWith("import static ") && existing.compareTo(importLine) > 0) {
							insertIdx = i;
							break;
						}
					}
					insertIdx = skipMaskedRun(masked, insertIdx);
					spliceLine(lines, maskedLines, masked, insertIdx, importLine);
					lastStaticImportIdx = Math.max(lastStaticImportIdx + 1, insertIdx);
					if (lastImportIdx >= insertIdx)
						++lastImportIdx;
					++addedStatic;
				}
			}
			else {
				var insertIdx = packageIdx + 1;
				if (packageIdx >= 0) {
					insertIdx = skipMaskedRun(masked, insertIdx);
					if (insertIdx >= lines.size() || !lines.get(insertIdx).isEmpty()) {
						spliceLine(lines, maskedLines, masked, insertIdx, "");
						if (lastImportIdx >= insertIdx)
							++lastImportIdx;
					}
					++insertIdx;
				}
				for (var fqn : staticToAdd) {
					spliceLine(lines, maskedLines, masked, insertIdx, "import static " + fqn + ";");
					if (lastImportIdx >= insertIdx)
						++lastImportIdx;
					++insertIdx;
					++addedStatic;
				}
				if (insertIdx >= lines.size() || !lines.get(insertIdx).isEmpty()) {
					spliceLine(lines, maskedLines, masked, insertIdx, "");
					if (lastImportIdx >= insertIdx)
						++lastImportIdx;
				}
			}
		}

		if (regularToAdd.isEmpty())
			return addedStatic;

		// with no regular import to anchor on, the new ones start a group of their own below the last
		// static import
		for (var i = lines.size() - 1; i >= 0 && lastImportIdx < 0; --i) {
			if (maskedLines.get(i).strip().startsWith("import static ") && canAnchorAfter(maskedLines, masked, i))
				lastImportIdx = i;
		}

		if (lastImportIdx >= 0) {
			for (var fqn : regularToAdd)
				lastImportIdx = insertIntoGroup(lines, maskedLines, masked, lastImportIdx, fqn);
		}
		else {
			var insertIdx = 0;
			if (packageIdx >= 0) {
				insertIdx = skipMaskedRun(masked, packageIdx + 1);
				if (insertIdx >= lines.size() || !lines.get(insertIdx).isEmpty())
					spliceLine(lines, maskedLines, masked, insertIdx, "");
				++insertIdx;
			}
			for (var fqn : regularToAdd) {
				spliceLine(lines, maskedLines, masked, insertIdx, "import " + fqn + ";");
				++insertIdx;
			}
			if (insertIdx < lines.size() && !lines.get(insertIdx).isEmpty())
				spliceLine(lines, maskedLines, masked, insertIdx, "");
		}

		return addedStatic + regularToAdd.size();
	}

	/** Per line of {@code lines}, whether it begins inside a block comment or a text block. */
	@CheckReturnValue
	@Nonnull
	private static List<Boolean> lineStartsMasked(@Nonnull List<String> lines) {
		final var masks = FqnResolver.computeLineMasks(lines);
		final var masked = new ArrayList<Boolean>(lines.size());
		for (var i = 0; i < lines.size(); ++i)
			masked.add(masks.inBlockComment()[i] || masks.inTextBlock()[i]);
		return masked;
	}

	/** The lines of {@code lines} over {@code maxLineLength}, the only ones a re-wrap has to know were there before. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> longLines(@Nonnull List<String> lines, int maxLineLength) {
		final var longLines = new HashSet<String>();
		for (var line : lines) {
			if (LineLength.tabExpandedLength(line) > maxLineLength)
				longLines.add(line);
		}
		return longLines;
	}

	/**
	 * The line limit {@link #createCheckerConfig} held the checks of {@code checkerConfig} to, or the
	 * default when no check carries one.
	 */
	@CheckReturnValue
	@VisibleForTesting
	static int maxLineLengthOf(@Nonnull DefaultConfiguration checkerConfig) throws CheckstyleException {
		for (var child : checkerConfig.getChildren()) {
			for (var check : child.getChildren()) {
				if (List.of(check.getPropertyNames()).contains(LineLength.MAX_LINE_LENGTH_PROPERTY))
					return Integer.parseInt(check.getProperty(LineLength.MAX_LINE_LENGTH_PROPERTY));
			}
		}
		return LineLength.DEFAULT_MAX_LINE_LENGTH;
	}

	/**
	 * The first parse error of {@code after} when {@code before} parses and {@code after} does not,
	 * else null.
	 */
	@CheckReturnValue
	@Nullable
	@VisibleForTesting
	static String parseBreak(@Nonnull List<String> before, @Nonnull List<String> after) {
		final var error = parseError(after);
		return error == null || parseError(before) != null ? null : error;
	}

	/**
	 * Null when {@code lines} parse, else the message of the innermost parse error that has one.
	 */
	@CheckReturnValue
	@Nullable
	private static String parseError(@Nonnull List<String> lines) {
		try {
			JavaParser.parse(new FileContents(new FileText(new File("Fixed.java"), lines)));
			return null;
		}
		catch (CheckstyleException | RuntimeException | StackOverflowError | AssertionError e) {
			return innermostMessage(e);
		}
	}

	/** Prints how many lines the run wrapped, {@code rewrapped} holding the count for each file with any. */
	private static void printRewrapSummary(@Nonnull Map<File, Integer> rewrapped) {
		if (!rewrapped.isEmpty()) {
			System.out.println(
					"Rewrapped " + rewrapped.values().stream().mapToInt(Integer::intValue).sum() + " long lines in "
							+ rewrapped.size() + " files"
			);
		}
	}

	private static void printSkipSummary(@Nonnull Map<String, List<String>> allSkippedReasons) {
		if (allSkippedReasons.isEmpty())
			return;

		record ReasonCount(@Nonnull String check, @Nonnull String reason, int count) {}

		final var entries = new ArrayList<ReasonCount>();
		for (var entry : allSkippedReasons.entrySet()) {
			final var reasonCounts = new LinkedHashMap<String, Integer>();
			for (var reason : entry.getValue())
				reasonCounts.merge(reason, 1, Integer::sum);
			for (var rc : reasonCounts.entrySet())
				entries.add(new ReasonCount(entry.getKey(), rc.getKey(), rc.getValue()));
		}

		entries.sort(Comparator.comparingInt(ReasonCount::count).reversed()
				.thenComparing(ReasonCount::check));

		System.out.println("Skipped violations:");
		for (var entry : entries)
			System.out.println("  " + entry.check() + ": " + entry.reason() + " (x" + entry.count() + ")");
	}

	/** Whether {@code failure} is an {@link OutOfMemoryError} or was caused by one, as Checkstyle wraps a check's {@link Error}. */
	@CheckReturnValue
	private static boolean ranOutOfMemory(@Nonnull Throwable failure) {
		for (var cause = failure; cause != null; cause = cause.getCause()) {
			if (cause instanceof OutOfMemoryError)
				return true;
		}
		return false;
	}

	/**
	 * Drops from {@code toAdd} every name {@code declared} already brings into scope, and nothing when
	 * it is null. A wildcard covers what the element it names declares itself, not what a nested class
	 * or a sub-package does, so {@code a.B.*} leaves {@code a.B.C.m} out of scope and matching on the
	 * prefix alone would drop an import the file still needs.
	 */
	private static void removeImported(@Nonnull Set<String> toAdd, @Nullable ImportLine declared) {
		if (declared == null)
			return;
		if (!declared.wildcard()) {
			toAdd.remove(declared.fqn());
			return;
		}
		toAdd.remove(declared.fqn() + ".*");
		final var prefix = declared.fqn() + '.';
		toAdd.removeIf(s -> s.startsWith(prefix) && s.indexOf('.', prefix.length()) < 0);
	}

	/**
	 * Whether applying {@code result} would leave {@code lines} exactly as they are. A result whose
	 * end precedes its start replaces no line at all, so it is a no-op only when it inserts none
	 * either.
	 */
	@CheckReturnValue
	private static boolean replacesNothing(@Nonnull List<String> lines, @Nonnull FixResult result) {
		return result.endLine() < result.startLine()
				? result.replacement().isEmpty()
				: lines.subList(result.startLine(), result.endLine() + 1).equals(result.replacement());
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> replay(@Nonnull List<String> source, @Nonnull List<LandedFix> landed, int count) {
		final var replayed = new ArrayList<>(source);
		for (var i = 0; i < count; ++i)
			splice(replayed, landed.get(i).result());
		return replayed;
	}

	@CheckReturnValue
	@Nullable
	private static CheckstyleFixer resolveFixer(
			@Nonnull AuditEvent event,
			@Nonnull Map<String, CheckstyleFixer> fixers,
			@Nonnull Map<String, CheckstyleFixer> moduleIdFixers
	) {
		final var fixer = fixers.get(event.getSourceName());
		if (fixer != null)
			return fixer;
		final var moduleId = event.getModuleId();
		if (moduleId != null)
			return moduleIdFixers.get(moduleId);
		return null;
	}

	/**
	 * Wraps the long lines the run's fixes left in each of {@code settled} ({@link LongLineWrap}), adds
	 * them to the file's count in {@code rewrapped}, and returns the files it rewrote. A file of
	 * {@code unprocessed} is not tried; one that cannot be read or written is reported and added to it.
	 * Nor is one of {@code wrapChecked}, which every file found with nothing to wrap is added to. Any
	 * other failure on a file is thrown once the rest are wrapped, the first one with the later ones
	 * suppressed, but running out of memory ends the wraps at once.
	 */
	@Nonnull
	private static List<File> rewrapSettled(
			@Nonnull Set<File> settled,
			@Nonnull Map<File, Set<String>> originals,
			@Nonnull Map<File, Integer> rewrapped,
			@Nonnull Set<File> unprocessed,
			@Nonnull Set<File> wrapChecked,
			@Nonnull DefaultConfiguration checkerConfig
	) throws CheckstyleException {
		final var filters = checkerFilters(checkerConfig);
		final var maxLineLength = maxLineLengthOf(checkerConfig);
		final var wrapped = new ArrayList<File>();
		Throwable failure = null;
		FixContext.setMaxLineLength(maxLineLength);
		try {
			for (var file : settled) {
				if (unprocessed.contains(file) || wrapChecked.contains(file))
					continue;
				try {
					final var source = Files.readString(file.toPath());
					final var lines = splitPreservingTrailingNewline(source);
					final var fileName = file.getPath();
					// the event LineLength would report on the line, its message included, so a suppression
					// matching on the message alone keeps the line as the checkstyle task leaves it
					final IntPredicate suppressed = line -> !filters.accept(new AuditEvent(
							file,
							fileName,
							new Violation(
									line,
									0,
									LINE_LENGTH_MESSAGES,
									LineLengthCheck.MSG_KEY,
									new Object[]{maxLineLength, LineLength.tabExpandedLength(lines.get(line - 1))},
									SeverityLevel.WARNING,
									null,
									LineLengthCheck.class,
									null
							)
					));
					final var count = LongLineWrap.rewrapAll(lines, originals.get(file), suppressed, fileName);
					if (count > 0) {
						writeAtomically(file.toPath(), String.join(dominantLineSeparator(source), lines));
						wrapped.add(file);
						rewrapped.merge(file, count, Integer::sum);
					}
					else
						wrapChecked.add(file);
				}
				catch (IOException e) {
					unprocessed.add(file);
					System.err.println("Could not rewrap " + file + ": " + e);
				}
				catch (RuntimeException | Error e) {
					if (ranOutOfMemory(e)) {
						if (failure != null)
							suppress(e, failure);
						throw e;
					}
					if (failure == null)
						failure = e;
					else
						suppress(failure, e);
				}
			}
		}
		finally {
			FixContext.clearMaxLineLength();
		}
		if (failure instanceof Error error)
			throw error;
		if (failure != null)
			throw (RuntimeException) failure;
		return wrapped;
	}

	/**
	 * Puts a blank line between the imports and {@code moved}, the remainder {@link #splitPackageLine}
	 * put at {@code movedIdx}, when the insertion left an import right above it. Insertions only push
	 * it down, and every line they add is an import or blank, so the first line from
	 * {@code movedIdx} equal to it is the one. A remainder that is itself an import joined the block.
	 */
	private static void separateFromImports(@Nonnull List<String> lines, int movedIdx, @Nonnull String moved) {
		if (LineText.startsWithSeparatedWord(moved, IMPORT))
			return;
		var idx = movedIdx;
		while (!lines.get(idx).equals(moved))
			++idx;
		if (LineText.startsWithSeparatedWord(lines.get(idx - 1).strip(), IMPORT))
			lines.add(idx, "");
	}

	@CheckReturnValue
	private static int skipMaskedRun(@Nonnull List<Boolean> masked, int idx) {
		while (idx < masked.size() && masked.get(idx))
			++idx;
		return idx;
	}

	private static void splice(@Nonnull List<String> lines, @Nonnull FixResult result) {
		if (result.endLine() >= result.startLine())
			lines.subList(result.startLine(), result.endLine() + 1).clear();
		lines.addAll(result.startLine(), result.replacement());
	}

	/**
	 * Splices {@code line} into {@code lines} at {@code idx} and into the two mask views beside it, so
	 * all three stay addressable by the same index. The text is code the fix wrote, so it masks to
	 * itself and opens no comment or literal for the lines below it.
	 */
	private static void spliceLine(
			@Nonnull List<String> lines,
			@Nonnull List<String> maskedLines,
			@Nonnull List<Boolean> masked,
			int idx,
			@Nonnull String line
	) {
		lines.add(idx, line);
		maskedLines.add(idx, line);
		masked.add(idx, false);
	}

	/**
	 * Moves what follows an import's {@code ;} on its line onto a line of its own right below it when no
	 * insertion could go right after the import otherwise: the rest of the line is code, or it opens a
	 * block comment or text block that closes on a line holding code. A comment closing on a line of
	 * its own leaves the line after it free, so that import stays whole. Further {@code ;}s right after
	 * the first stay with the import, since a line of its own holding just {@code ;} would be a stray
	 * declaration among the imports. Records each moved line in {@code moved} by its index. A moved
	 * line split again begins with an import of its own, which joins the block, so it is dropped from
	 * {@code moved}: its recorded text is no longer on any line.
	 *
	 * <p>A line is cut at all its imports in one pass, in time linear in the file. Every cut falls
	 * in code, just past an import's {@code ;}, so the lexer state there is the plain one a line
	 * starts in: each piece masks to the same columns of its line's mask, and no line after it
	 * changes.
	 */
	private static void splitImportLines(@Nonnull List<String> lines, @Nonnull Map<Integer, String> moved) {
		final var maskedLines = JavaLineScanner.maskAll(lines);
		final var masked = lineStartsMasked(lines);
		final var split = new ArrayList<String>(lines.size());
		final var kept = new TreeMap<Integer, String>();
		for (var i = 0; i < maskedLines.size(); ++i) {
			final var line = lines.get(i);
			final var cuts = importCuts(line, maskedLines.get(i), canAnchorAfter(maskedLines, masked, i));
			final var recorded = moved.get(i);
			if (cuts.isEmpty()) {
				if (recorded != null)
					kept.put(split.size(), recorded);
				split.add(line);
				continue;
			}
			var from = 0;
			for (var cut : cuts) {
				split.add(line.substring(from, cut).stripTrailing());
				from = cut;
			}
			kept.put(split.size(), line.substring(from));
			split.add(line.substring(from));
		}
		lines.clear();
		lines.addAll(split);
		moved.clear();
		moved.putAll(kept);
	}

	/**
	 * Moves what follows the package statement's {@code ;} on its line onto a line of its own right
	 * below it, leading whitespace dropped, when it carries code or leaves a block comment or text
	 * block open: a top-level declaration starts its own line, and an import can only go on a whole
	 * line after the statement, which a comment closed by a code line leaves none of. A trailing
	 * {@code //} comment or a closed block comment stays. Returns the moved line's index, or -1.
	 */
	private static int splitPackageLine(@Nonnull List<String> lines) {
		final var maskedLines = JavaLineScanner.maskAll(lines);
		for (var i = 0; i < lines.size(); ++i) {
			if (!startsPackageStatement(maskedLines.get(i).strip()))
				continue;
			final var end = statementEnd(maskedLines, i);
			final var semicolon = maskedLines.get(end).indexOf(';');
			if (semicolon < 0)
				return -1;
			final var masks = FqnResolver.computeLineMasks(lines);
			final var leftOpen = end + 1 < lines.size()
					&& (masks.inBlockComment()[end + 1] || masks.inTextBlock()[end + 1]);
			if (!leftOpen && maskedLines.get(end).substring(semicolon + 1).isBlank())
				return -1;
			final var line = lines.get(end);
			lines.set(end, line.substring(0, semicolon + 1));
			lines.add(end + 1, line.substring(semicolon + 1).stripLeading());
			return end + 1;
		}
		return -1;
	}

	/**
	 * Splits {@code content} into lines like {@link Files#readAllLines} (handles
	 * {@code \n}, {@code \r\n}, and {@code \r}; no terminators in the result),
	 * but appends a trailing empty line when {@code content} ends with a line
	 * terminator so an end-of-file newline is represented. Returns a mutable list.
	 */
	@CheckReturnValue
	@Nonnull
	static List<String> splitPreservingTrailingNewline(@Nonnull String content) {
		final var lines = new ArrayList<>(content.lines().toList());
		if (content.endsWith("\n") || content.endsWith("\r"))
			lines.add("");
		return lines;
	}

	/**
	 * Whether the masked {@code line} holds the {@code package} keyword, which starts the package
	 * statement there. A whole word, not a separated one: the keyword may end the line when the
	 * statement is wrapped. Anywhere on the line, not only first: a package-info.java annotates the
	 * package ({@code @Deprecated package p;}), and being reserved the keyword cannot appear in any
	 * other code.
	 */
	@CheckReturnValue
	private static boolean startsPackageStatement(@Nonnull String line) {
		return LineText.indexOfWord(line, "package") >= 0;
	}

	/**
	 * The line ending the statement that starts on {@code start}, the first from it whose masked text
	 * holds a {@code ;}, or the last line when none does. A {@code package} statement may be wrapped,
	 * and an import spliced after its first line lands inside it.
	 */
	@CheckReturnValue
	private static int statementEnd(@Nonnull List<String> maskedLines, int start) {
		var end = start;
		while (end < maskedLines.size() - 1 && maskedLines.get(end).indexOf(';') < 0)
			++end;
		return end;
	}

	/** Adds {@code later} to {@code failure}'s suppressed ones, unless the VM threw one shared error twice, which cannot suppress itself. */
	private static void suppress(@Nonnull Throwable failure, @Nonnull Throwable later) {
		if (later != failure)
			failure.addSuppressed(later);
	}

	/**
	 * Converts a tab-expanded column (as reported by Checkstyle) back to the
	 * code-point column the AST node carries; Checkstyle expands TABs to
	 * {@link LineLength#TAB_WIDTH} when calculating column numbers. The result is
	 * not a char index: it may be compared against an AST position, but must be
	 * converted before it indexes a line.
	 */
	@CheckReturnValue
	static int tabColumnToCodePointColumn(@Nonnull String line, int tabExpandedCol) {
		var visualCol = 0;
		for (var i = 0; i < line.length(); ++i) {
			if (visualCol >= tabExpandedCol)
				return i;
			if (line.charAt(i) == '\t')
				visualCol += LineLength.TAB_WIDTH - (visualCol % LineLength.TAB_WIDTH);
			else
				++visualCol;
		}
		return line.length();
	}

	private static void trackSkip(
			@Nonnull Map<String, List<String>> skippedReasons,
			@Nonnull String checkName,
			@Nonnull String reason
	) {
		skippedReasons.computeIfAbsent(checkName, k -> new ArrayList<>()).add(reason);
	}

	@CheckReturnValue
	@Nonnull
	private static Set<File> without(@Nonnull Set<File> files, @Nonnull Collection<File> removed) {
		final var rest = new LinkedHashSet<>(files);
		removed.forEach(rest::remove);
		return rest;
	}

	/**
	 * {@code checkerConfig} without the children {@link #checkerFilters} builds filters from, for a
	 * Checker whose listener applies those filters itself and so learns which events they drop.
	 */
	@CheckReturnValue
	@Nonnull
	private static DefaultConfiguration withoutFilters(
			@Nonnull DefaultConfiguration checkerConfig
	) throws CheckstyleException {
		final var factory = checkerModuleFactory();
		final var config = new DefaultConfiguration(checkerConfig.getName(), checkerConfig.getThreadModeSettings());
		for (var name : checkerConfig.getPropertyNames())
			config.addProperty(name, checkerConfig.getProperty(name));
		for (var message : checkerConfig.getMessages().entrySet())
			config.addMessage(message.getKey(), message.getValue());
		for (var child : checkerConfig.getChildren()) {
			if (!(factory.createModule(child.getName()) instanceof Filter))
				config.addChild(child);
		}
		return config;
	}

	/**
	 * Replaces the file {@code path} leads to (through any symlinks) with {@code content} in one
	 * step: the text goes to a temporary file beside it, which takes over its POSIX permissions
	 * and is then moved over it, so a write that fails or is interrupted part way leaves the
	 * original untouched. A file its owner cannot write is refused, as a plain write would be.
	 *
	 * <p>The move gives the file a new inode, which keeps only the permissions: an ACL, extended
	 * attributes and the owner, when another user owns it, stay with the old inode. A file with
	 * other hard links is written in place instead, since a new inode would leave them all holding
	 * the old text, and so is one in a directory that takes no new files. Such a write is not
	 * atomic: one interrupted part way leaves the file truncated. A process killed between creating
	 * the temporary file and moving it leaves that file behind, named after the source with a
	 * leading dot and a {@code .tmp} suffix.
	 */
	@VisibleForTesting
	static void writeAtomically(@Nonnull Path path, @Nonnull String content) throws IOException {
		final var target = path.toRealPath();
		if (!Files.isWritable(target))
			throw new AccessDeniedException(target.toString());
		if (target.getFileSystem().supportedFileAttributeViews().contains("unix")
				&& ((Number) Files.getAttribute(target, "unix:nlink")).intValue() > 1) {
			Files.writeString(target, content);
			return;
		}
		final Path temp;
		try {
			temp = Files.createTempFile(target.getParent(), "." + target.getFileName(), ".tmp");
		}
		catch (AccessDeniedException e) {
			Files.writeString(target, content);
			return;
		}
		try {
			Files.writeString(temp, content);
			if (target.getFileSystem().supportedFileAttributeViews().contains("posix"))
				Files.setPosixFilePermissions(temp, Files.getPosixFilePermissions(target));
			Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		}
		finally {
			Files.deleteIfExists(temp);
		}
	}

	/**
	 * Runs over the sources, then over the test sources when set, each against its own classpath,
	 * so a test source reads its own classes ahead of the main ones, as {@code checkstyleTest} does.
	 */
	@Override
	public void execute() {
		final var params = getParameters();
		final var dryRun = params.getDryRun().getOrElse(false).booleanValue();
		try {
			var fixable =
					run(params.getModuleClasses(), params.getProjectClasspath(), params.getSource().get().getAsFile(), dryRun);
			if (params.getTestSource().isPresent()) {
				fixable += run(
						params.getTestModuleClasses(),
						params.getTestProjectClasspath(),
						params.getTestSource().get().getAsFile(),
						dryRun
				);
			}
			if (!dryRun)
				return;

			final var hint = computeHint(
					fixable,
					params.getDryRunTotal().getOrElse(fixable),
					params.getDryRunTaskName().getOrElse("checkstyleFix")
			);
			if (hint != null)
				System.out.println(hint);
		}
		catch (CheckstyleException | IOException e) {
			throw new RuntimeException("Checkstyle fix failed", e);
		}
	}

	/**
	 * Checks the sources under {@code root} against {@code moduleClasses}, then
	 * {@code projectClasspath}, fixing them unless {@code dryRun}, and returns how many violations a
	 * fix run would fix, counted only when {@code dryRun}.
	 */
	@CheckReturnValue
	private int run(
			@Nonnull ConfigurableFileCollection moduleClasses,
			@Nonnull ConfigurableFileCollection projectClasspath,
			@Nonnull File root,
			boolean dryRun
	) throws CheckstyleException, IOException {
		final var params = getParameters();
		final var classpath = new ProjectClasspathFile(
				List.copyOf(params.getBootClasspath().getFiles()),
				List.copyOf(moduleClasses.getFiles()),
				List.copyOf(projectClasspath.getFiles()),
				List.of(root),
				List.copyOf(params.getModuleSourceRoots().getFiles())
		);
		// the fixers run after Checker.process has destroyed its ProjectClasspath module, whose scope
		// nests inside this one and hands the same loader back when it closes
		final var scope = ProjectTypes.enter(classpath);
		try {
			final var classpathFile = params.getClasspathFile().get().getAsFile();
			classpath.write(classpathFile.toPath());
			final var checkerConfig = createCheckerConfig(
					params.getMinSdk().get(),
					params.getJavaRelease().get(),
					LineLength.parseMaxLineLength(params.getMaxLineLength().get()),
					params.getConfigDirectory().isPresent() ? params.getConfigDirectory().get().getAsFile() : null
			);
			final var classpathConfig = new DefaultConfiguration(ProjectClasspath.class.getName());
			classpathConfig.addProperty("file", classpathFile.getAbsolutePath());
			checkerConfig.addChild(classpathConfig);

			final var files = new ArrayList<File>();
			JavaFiles.collect(root.toPath(), files);
			if (dryRun)
				return doExecute(checkerConfig, true, files)[1];
			fixUntilSettled(checkerConfig, files, MAX_FIX_PASSES, FIXERS, MODULE_ID_FIXERS);
			return 0;
		}
		finally {
			scope.close();
		}
	}
}