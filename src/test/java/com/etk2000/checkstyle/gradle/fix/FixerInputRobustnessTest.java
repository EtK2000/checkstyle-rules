package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Generic robustness guard for every column-anchored fixer in
 * {@link CheckstyleFixAction#FIXERS}: an invalid column (negative, or at/past the
 * end of the target line) can never correspond to a real check-reported violation,
 * so no fixer may return a {@link FixResult} or throw when driven there. This is
 * the fixer-agnostic replacement for the per-topic {@code negative_column} /
 * {@code column_beyond_line} fixture fragments: a fixer's positional guard is
 * verified here once rather than by a bespoke fragment in every topic.
 */
public class FixerInputRobustnessTest {
	// Fixers that operate on the whole target line rather than locating a construct
	// at the column, so an out-of-range column is not meaningful to them. TODO: confirm
	// these are intentionally column-independent, not silently ignoring a bad column.
	private static final Set<String> COLUMN_INDEPENDENT = Set.of(
			RedundantImportCheck.class.getName()
	);
	/**
	 * Fixers that index their target line before testing that it exists, so a {@code lineIndex}
	 * naming no line throws out of {@code fix} instead of refusing. {@code applyFixes} rejects such
	 * an event before any fixer sees it, so this is unreachable in production and the list is a
	 * backlog rather than a defect report: a fixer whose prologue is {@code FixerAst.locate} is
	 * guarded by that seam and is absent here. What is left reads its line before reaching a parse,
	 * whether or not it takes one at all, so the list shrinks as each of those moves onto the seam.
	 */
	private static final Set<String> UNGUARDED_LINE_INDEX = Set.of(
			"com.etk2000.checkstyle.ArrayTypeStyleCheck",
			"com.etk2000.checkstyle.ControlFlowBracesCheck",
			"com.etk2000.checkstyle.MultilineCallFormattingCheck",
			"com.etk2000.checkstyle.NoArrayTrailingCommaCheck",
			"com.etk2000.checkstyle.NoEnumTrailingSemicolonCheck",
			"com.etk2000.checkstyle.NoFinalParametersCheck",
			"com.etk2000.checkstyle.PreferCollectionInterfaceCheck",
			"com.etk2000.checkstyle.PreferImportCheck",
			"com.etk2000.checkstyle.PreferMathMethodCheck",
			"com.etk2000.checkstyle.PreferStandardCharsetsCheck",
			"com.etk2000.checkstyle.PreferStaticImportConstantCheck",
			"com.etk2000.checkstyle.PreferVarCheck",
			"com.etk2000.checkstyle.RecordFormattingCheck",
			"com.puppycrawl.tools.checkstyle.checks.UpperEllCheck",
			"com.puppycrawl.tools.checkstyle.checks.coding.ExplicitInitializationCheck",
			"com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck",
			"com.puppycrawl.tools.checkstyle.checks.coding.NoEnumTrailingCommaCheck",
			"com.puppycrawl.tools.checkstyle.checks.imports.UnusedImportsCheck",
			"com.puppycrawl.tools.checkstyle.checks.modifier.RedundantModifierCheck"
	);
	private static final String PROBE_LINE = "a benign robustness probe line";

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> columnAnchoredFixers() {
		return CheckstyleFixAction.FIXERS.entrySet().stream()
				.filter(e -> !COLUMN_INDEPENDENT.contains(e.getKey()))
				.map(e -> Arguments.of(e.getKey(), e.getValue()));
	}

	@Nonnull
	private static FixAttempt invoke(@Nonnull CheckstyleFixer fixer, @Nonnull List<String> lines, int lineIndex, int column) throws IOException {
		final var tempFile = File.createTempFile("robustness", ".java");
		try {
			FixContext.setFilePath(tempFile.toString());
			try {
				return fixer.fix(lines, lineIndex, column);
			}
			finally {
				FixContext.clearFilePath();
			}
		}
		finally {
			tempFile.delete();
		}
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lineIndexGuardedFixers() {
		return CheckstyleFixAction.FIXERS.entrySet().stream()
				.filter(e -> !UNGUARDED_LINE_INDEX.contains(e.getKey()))
				.map(e -> Arguments.of(e.getKey(), e.getValue()));
	}

	/**
	 * The fixers whose prologue is {@code FixerAst.locate}, so a position that parses and holds
	 * nothing their check recognizes answers {@link SkipMessages#FIX_NO_TARGET} rather than a parse
	 * or bounds reason. Listed rather than derived from {@code FIXERS}, because the other kinds
	 * answer their own stale reasons at the same position.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<CheckstyleFixer> noTargetGuardedFixers() {
		return Stream.of(
				new AnnotationOwnLineFixer(),
				new AnnotationSameLineFixer(),
				new ConstructorAssignmentOrderFixer(),
				new JitInefficiencyFixer(),
				new LambdaParameterTypeFixer(),
				new NoUnnecessaryThisFixer(),
				new PreferBulkOperationFixer(),
				new PreferDirectBooleanReturnFixer(),
				new PreferDoWhileFixer(),
				new PreferExactAssertionFixer(),
				new PreferLiteralSuffixFixer(),
				new PreferPrefixIncrementFixer(),
				new PreferStaticImportFixer(),
				new RedundantAnnotationSyntaxFixer(),
				new RedundantArrayCreationFixer(),
				new RedundantCastFixer(),
				new RedundantEqualityBranchFixer(),
				new RedundantNumericSuffixFixer()
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<CheckstyleFixer> positionBoundsGuardedFixers() {
		return Stream.of(
				new ArrayTypeStyleFixer(),
				new ExplicitInitializationFixer(),
				new NoArrayTrailingCommaFixer(),
				new NoEnumTrailingSemicolonFixer(),
				new PreferCollectionInterfaceFixer(),
				new PreferStaticImportConstantFixer(),
				new RecordFormattingFixer(),
				new RedundantModifierFixer(),
				new UpperEllFixer()
		);
	}

	@Test
	public void arrayTypeStyleOutOfRangeColumnOnAParseableBufferSkipsWithPositionBounds() throws IOException {
		final var lines = List.of("class Robustness", "{", "\tint field[];", "}");
		final var line = lines.get(2);
		for (var column : new int[]{-1, line.length(), line.length() + 1}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
					invoke(new ArrayTypeStyleFixer(), new ArrayList<>(lines), 2, column),
					"column " + column
			);
		}
	}

	@Test
	public void collectionInterfaceNonIdentifierColumnIsStale() throws IOException {
		// the shared probe drives only out-of-range columns, which bail at the bounds guard; the
		// identifier guard is reachable only from a stale column landing inside the line
		final var lines = List.of("\tvoid f(List<String> items) {}");
		for (var column : new int[]{0, 5, 7, 12, 19}) {
			assertEquals(
					new SkipResult(SkipMessages.COLLECTION_INTERFACE_STALE),
					invoke(new PreferCollectionInterfaceFixer(), new ArrayList<>(lines), 0, column),
					"column " + column
			);
		}
	}

	@Test
	public void collectionInterfaceOutOfRangeColumnOnAParseableBufferSkipsWithPositionBounds() throws IOException {
		// a parseable buffer reaches the record-pair and type-identifier checks, which the bounds
		// guard must come ahead of
		final var lines = List.of("class Robustness", "{", "\tvoid f(java.util.ArrayList<String> items) {}", "}");
		final var line = lines.get(2);
		for (var column : new int[]{-1, line.length(), line.length() + 1}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
					invoke(new PreferCollectionInterfaceFixer(), new ArrayList<>(lines), 2, column),
					"column " + column
			);
		}
	}

	@Test
	public void collectionInterfaceOutOfRangeColumnSkipsWithPositionBounds() throws IOException {
		// the shared probe line holds no type; this one does, so the bounds guard is shown to come
		// ahead of the identifier scan that would otherwise answer for it
		final var line = "\tvoid f(List<String> items) {}";
		for (var column : new int[]{-1, -100, line.length(), line.length() + 1, 10_000}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
					invoke(new PreferCollectionInterfaceFixer(), new ArrayList<>(List.of(line)), 0, column),
					"column " + column
			);
		}
	}

	@MethodSource("lineIndexGuardedFixers")
	@ParameterizedTest
	public void emptyBufferNeverProducesFixOrThrows(@Nonnull String checkName, @Nonnull CheckstyleFixer fixer) throws IOException {
		final var result = invoke(fixer, new ArrayList<>(), 0, 0);
		assertFalse(FixResult.class.isInstance(result), checkName + " produced a FixResult over an empty buffer");
	}

	@Test
	public void fieldConsolidationColumnAtOrPastLineEndFindsTheLinesDeclarator() throws IOException {
		// the shared probe drives lineIndex 0, which holds no field here, so it never reaches the
		// column handling; a parseable class with a run is needed. A column at or just past the
		// end of the line (FieldConsolidationFixerTest covers the negative and far-out ones) still
		// resolves to the line's only declarator
		final var lines = List.of("class Robustness", "{", "\tint alpha;", "\tint beta;", "}");
		for (var column : new int[]{10, 11})
			assertEquals(new FixResult(2, 3, List.of("\tint alpha, beta;")), invoke(new FieldConsolidationFixer(), new ArrayList<>(lines), 3, column));
	}

	@Test
	public void fieldSortingNoMemberAtPositionProducesNoFix() throws IOException {
		final var result = invoke(new FieldSortingFixer(), new ArrayList<>(List.of("class Robustness", "{", "}")), 0, 0);
		assertNull(result);
	}

	@Test
	public void fieldSortingSingleConstantEnumProducesNoFix() throws IOException {
		// a stale coordinate landing on the sole constant of a one-constant enum: the
		// check can never report an ordering violation there, so the rebuild's
		// fewer-than-two-constants guard is only reachable this way
		final var result = invoke(
				new FieldSortingFixer(), new ArrayList<>(List.of("enum Robustness", "{", "\tONLY", "}")), 2, 1
		);
		assertNull(result);
	}

	@MethodSource("columnAnchoredFixers")
	@ParameterizedTest
	public void invalidColumnNeverProducesFix(@Nonnull String checkName, @Nonnull CheckstyleFixer fixer) throws IOException {
		for (var column : new int[]{-1, -100, PROBE_LINE.length(), PROBE_LINE.length() + 1, 10_000}) {
			final var result = invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, column);
			assertFalse(
					FixResult.class.isInstance(result),
					checkName + " produced a FixResult at invalid column " + column
			);
		}
	}

	@MethodSource("lineIndexGuardedFixers")
	@ParameterizedTest
	public void invalidLineIndexNeverProducesFixOrThrows(@Nonnull String checkName, @Nonnull CheckstyleFixer fixer) throws IOException {
		for (var lineIndex : new int[]{-1, -100, Integer.MIN_VALUE, 1, 2, 10_000}) {
			final var result = invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), lineIndex, 0);
			assertFalse(
					FixResult.class.isInstance(result),
					checkName + " produced a FixResult at invalid lineIndex " + lineIndex
			);
		}
	}

	/**
	 * A line index naming no line is the pipeline's own refusal, so a fixer reaching it through
	 * {@code noTarget} must answer that reason rather than one of its own. The broad sweep over the
	 * same input pins only that none of them fixes.
	 */
	@MethodSource("noTargetGuardedFixers")
	@ParameterizedTest
	public void noTargetGuardedFixersAnswerBoundsAtALineIndexOffTheBuffer(@Nonnull CheckstyleFixer fixer) throws IOException {
		for (var lineIndex : new int[]{-1, -100, Integer.MIN_VALUE, 1, 2, 10_000}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_BOUNDS),
					invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), lineIndex, 0),
					"lineIndex " + lineIndex
			);
		}
	}

	@MethodSource("noTargetGuardedFixers")
	@ParameterizedTest
	public void noTargetGuardedFixersAnswerBoundsOverAnEmptyBuffer(@Nonnull CheckstyleFixer fixer) throws IOException {
		assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), invoke(fixer, new ArrayList<>(), 0, 0));
	}

	/**
	 * The documented Kind A divergence, driven through the fixers rather than through {@code noTarget}
	 * alone: a negative column is a bounds error, because clamping it would ask the locator about
	 * whatever sits at column 0, while a column past the line's end still names which violation this
	 * is, so it answers for the buffer instead. A fixer that guards the column itself ahead of its
	 * locator answers {@link SkipMessages#FIX_POSITION_BOUNDS} to the past-end columns and fails here,
	 * which is the regression that turns {@code AnnotationOwnLineCheck}'s blank-line fixes into skips.
	 */
	@MethodSource("noTargetGuardedFixers")
	@ParameterizedTest
	public void noTargetGuardedFixersSplitTheColumnBySign(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var lines = List.of("class Robustness", "{", "\tint unrelated;", "}");
		for (var column : new int[]{-1, -100, Integer.MIN_VALUE}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
					invoke(fixer, new ArrayList<>(lines), 1, column),
					"column " + column
			);
		}
		assertEquals(1, lines.get(1).length(), "the probe's brace line moved, so these columns no longer straddle its end");
		for (var column : new int[]{1, 2, 10_000}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_NO_TARGET),
					invoke(fixer, new ArrayList<>(lines), 1, column),
					"column " + column
			);
		}
		// PROBE_LINE is not a compilation unit, so the same past-end column answers for the parse
		for (var column : new int[]{PROBE_LINE.length(), PROBE_LINE.length() + 1, 10_000}) {
			assertEquals(
					new SkipResult(SkipMessages.FIX_UNPARSEABLE),
					invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, column),
					"column " + column
			);
		}
	}

	/**
	 * The one cause the per-fixer fixtures barely drive: a buffer that parses, at a position the
	 * fixer's own locator recognizes nothing at. {@code FixerAstTest} pins that {@code noTarget}
	 * answers this wherever {@code locate} would have reached the locator, but nothing else pins that
	 * a fixer consults it at all, or hands it the position it handed {@code locate}.
	 */
	@MethodSource("noTargetGuardedFixers")
	@ParameterizedTest
	public void noTargetOnAParseableBufferWithNothingAtThePosition(@Nonnull CheckstyleFixer fixer) throws IOException {
		// the `{` of a class whose only member is an unrelated field: no annotation group, cast,
		// lambda, suffixed literal, assertion, loop, `this` qualifier or if-else starts there
		final var lines = List.of("class Robustness", "{", "\tint unrelated;", "}");
		assertEquals(
				new SkipResult(SkipMessages.FIX_NO_TARGET),
				invoke(fixer, new ArrayList<>(lines), 1, 0)
		);
	}

	/**
	 * A column at the line's end is the one out-of-range position the pipeline can hand a fixer:
	 * {@code eventCharIndex} clamps into {@code [0, codePointCount]}, so an empty line or a line a
	 * sibling fix shortened arrives there. The first and last chars are the boundary partners that
	 * must get past the guard.
	 */
	@MethodSource("positionBoundsGuardedFixers")
	@ParameterizedTest
	public void outOfRangeColumnSkipsWithPositionBounds(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var bounds = new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		for (var column : new int[]{-1, -100, PROBE_LINE.length(), PROBE_LINE.length() + 1, 10_000})
			assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, column), "column " + column);
		assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of("")), 0, 0));
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, 0));
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, PROBE_LINE.length() - 1));
	}

	/**
	 * The reported call is the bare one inside the local class, but a qualified call shares its
	 * line. Before the AST migration the fixer searched the whole line for {@code super();} and
	 * took the first match, deleting the qualified call's own {@code super()} and leaving
	 * {@code o.} behind, which does not parse and costs the file every fix in the pass.
	 */
	@Test
	public void superCallQualifiedSiblingOnTheSameLineKeepsTheQualifiedCall() throws IOException {
		final var line = "\tSub(Outer o) { o.super(); class L extends B { L() { super(); } } }";
		final var lines = List.of(
				"class Outer",
				"{",
				"\tclass Inner",
				"\t{",
				"\t}",
				"}",
				"class B",
				"{",
				"}",
				"class Sub extends Outer.Inner",
				"{",
				line,
				"}"
		);
		assertEquals(
				new FixResult(11, 11, List.of("\tSub(Outer o) { o.super(); class L extends B { L() { } } }")),
				invoke(new AvoidNoArgumentSuperCallFixer(), new ArrayList<>(lines), 11, line.indexOf("super", 30))
		);
	}

	/**
	 * A qualified superclass constructor invocation supplies the enclosing instance an inner
	 * class's constructor needs, so it is required rather than redundant and the check never
	 * reports one. A stale coordinate can still land the fixer on it, and deleting it would not
	 * compile.
	 */
	@Test
	public void superCallQualifiedSuperIsStale() throws IOException {
		final var lines = List.of(
				"class Outer",
				"{",
				"\tclass Inner",
				"\t{",
				"\t}",
				"}",
				"class Sub extends Outer.Inner",
				"{",
				"\tSub(Outer outer)",
				"\t{",
				"\t\touter.super();",
				"\t}",
				"}"
		);
		assertEquals(
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_STALE),
				invoke(new AvoidNoArgumentSuperCallFixer(), new ArrayList<>(lines), 10, 8)
		);
	}

	@Test
	public void superCallThisDelegationIsStale() throws IOException {
		final var lines = List.of(
				"class T",
				"{",
				"\tT()",
				"\t{",
				"\t}",
				"",
				"\tT(int x)",
				"\t{",
				"\t\tthis();",
				"\t}",
				"}"
		);
		assertEquals(
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_STALE),
				invoke(new AvoidNoArgumentSuperCallFixer(), new ArrayList<>(lines), 8, 2)
		);
	}

	@Test
	public void superCallWithArgumentsIsStale() throws IOException {
		final var lines = List.of(
				"class Base",
				"{",
				"\tBase(int x)",
				"\t{",
				"\t}",
				"}",
				"class Sub extends Base",
				"{",
				"\tSub()",
				"\t{",
				"\t\tsuper(1);",
				"\t}",
				"}"
		);
		assertEquals(
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_STALE),
				invoke(new AvoidNoArgumentSuperCallFixer(), new ArrayList<>(lines), 10, 2)
		);
	}

	/**
	 * Each guard counts chars, not code points: on a line holding supplementary characters the
	 * chars past the code point count are still on the line and must get through.
	 */
	@MethodSource("positionBoundsGuardedFixers")
	@ParameterizedTest
	public void supplementaryLineColumnPastCodePointCountIsInRange(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var line = "a benign " + Character.toString(0x1D400) + Character.toString(0x1D401) + " probe";
		final var bounds = new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.codePointCount(0, line.length())));
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.length() - 1));
		assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.length()));
	}
}