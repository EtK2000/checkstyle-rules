package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The positional seams fixers share, driven across the fixers that use them: the
 * {@code FixerAst.locate} prologue's {@link SkipMessages#FIX_NO_TARGET} and the column guards'
 * {@link SkipMessages#FIX_POSITION_BOUNDS}, plus the stale-position refusals a fixer's own tests
 * do not reach.
 */
public class FixerInputRobustnessTest {
	private static final String PROBE_LINE = "a benign robustness probe line";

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
				new FieldSortingFixer(),
				new JitInefficiencyFixer(),
				new LambdaParameterTypeFixer(),
				new NoUnnecessaryThisFixer(),
				new OneStatementPerLineFixer(),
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

	/**
	 * The {@linkplain #positionBoundsGuardedFixers position-bounds-guarded fixers} that answer for any
	 * column of the probe line. The others need the parse every reported position has, which the
	 * one-line probe does not give them.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<CheckstyleFixer> positionBoundsTextFixers() {
		return Stream.of(
				new ArrayTypeStyleFixer(),
				new NoArrayTrailingCommaFixer(),
				new NoEnumTrailingSemicolonFixer(),
				new RecordFormattingFixer(),
				new RedundantModifierFixer(),
				new UpperEllFixer()
		);
	}

	@Test
	public void arrayTypeStyleColumnAtLineEndOnAParseableBufferSkipsWithPositionBounds() throws IOException {
		final var lines = List.of("class Robustness", "{", "\tint field[];", "}");
		assertEquals(
				new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
				invoke(new ArrayTypeStyleFixer(), new ArrayList<>(lines), 2, lines.get(2).length())
		);
	}

	@Test
	public void collectionInterfaceColumnAtLineEndOnAParseableBufferSkipsWithPositionBounds() throws IOException {
		// a parseable buffer reaches the record-pair locator, which the bounds guard must come ahead of
		final var lines = List.of("class Robustness", "{", "\tvoid f(java.util.ArrayList<String> items) {}", "}");
		assertEquals(
				new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
				invoke(new PreferCollectionInterfaceFixer(), new ArrayList<>(lines), 2, lines.get(2).length())
		);
	}

	@Test
	public void collectionInterfaceColumnAtLineEndSkipsWithPositionBounds() throws IOException {
		// the shared probe line holds no type; this one does, so the bounds guard is shown to come
		// ahead of everything that would otherwise answer for it
		final var line = "\tvoid f(List<String> items) {}";
		assertEquals(
				new SkipResult(SkipMessages.FIX_POSITION_BOUNDS),
				invoke(new PreferCollectionInterfaceFixer(), new ArrayList<>(List.of(line)), 0, line.length())
		);
	}

	/**
	 * A column at the line's end is the one out-of-range position the pipeline can hand a fixer:
	 * {@code eventCharIndex} clamps into {@code [0, codePointCount]}, so an empty line arrives there.
	 */
	@MethodSource("positionBoundsGuardedFixers")
	@ParameterizedTest
	public void columnAtLineEndSkipsWithPositionBounds(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var bounds = new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, PROBE_LINE.length()));
		assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of("")), 0, 0));
	}

	/** The first and last chars are the boundary partners of {@link #columnAtLineEndSkipsWithPositionBounds}. */
	@MethodSource("positionBoundsTextFixers")
	@ParameterizedTest
	public void columnInsideTheLineGetsPastPositionBounds(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var bounds = new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, 0));
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(PROBE_LINE)), 0, PROBE_LINE.length() - 1));
	}

	@Test
	public void fieldConsolidationColumnAtLineEndFindsTheLinesDeclarator() throws IOException {
		// the shared probe drives lineIndex 0, which holds no field here, so it never reaches the
		// column handling; a parseable class with a run is needed. A column at the end of the line
		// still resolves to the line's only declarator
		final var lines = List.of("class Robustness", "{", "\tint alpha;", "\tint beta;", "}");
		assertEquals(new FixResult(2, 3, List.of("\tint alpha, beta;")), invoke(new FieldConsolidationFixer(), new ArrayList<>(lines), 3, lines.get(3).length()));
	}

	@Test
	public void fieldSortingNoMemberAtPositionIsNoTarget() throws IOException {
		final var result = invoke(new FieldSortingFixer(), new ArrayList<>(List.of("class Robustness", "{", "}")), 0, 0);
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), result);
	}

	@Test
	public void fieldSortingSingleConstantEnumIsNoTarget() throws IOException {
		// a stale coordinate landing on the sole constant of a one-constant enum: the
		// check can never report an ordering violation there, so the rebuild's
		// fewer-than-two-constants guard is only reachable this way
		final var result = invoke(
				new FieldSortingFixer(), new ArrayList<>(List.of("enum Robustness", "{", "\tONLY", "}")), 2, 1
		);
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), result);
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
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_CONSTRUCT_CHANGED),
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
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_CONSTRUCT_CHANGED),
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
				new SkipResult(SkipMessages.AVOID_SUPER_SKIP_CONSTRUCT_CHANGED),
				invoke(new AvoidNoArgumentSuperCallFixer(), new ArrayList<>(lines), 10, 2)
		);
	}

	/**
	 * Each guard counts chars, not code points: on a line holding supplementary characters the
	 * chars past the code point count are still on the line and must get through.
	 */
	@MethodSource("positionBoundsTextFixers")
	@ParameterizedTest
	public void supplementaryLineColumnPastCodePointCountIsInRange(@Nonnull CheckstyleFixer fixer) throws IOException {
		final var line = "a benign " + Character.toString(0x1D400) + Character.toString(0x1D401) + " probe";
		final var bounds = new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.codePointCount(0, line.length())));
		assertNotEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.length() - 1));
		assertEquals(bounds, invoke(fixer, new ArrayList<>(List.of(line)), 0, line.length()));
	}
}