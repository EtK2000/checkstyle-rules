package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck;
import com.etk2000.checkstyle.ControlFlowBracesCheck;
import com.etk2000.checkstyle.EmptyBodyCheck;
import com.etk2000.checkstyle.FieldSortingCheck;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.PreferBulkOperationCheck;
import com.etk2000.checkstyle.PreferMathMethodCheck;
import com.etk2000.checkstyle.PreferStandardCharsetsCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.Nonnull;

public class FixerTestUtilTest {
	/**
	 * Records what {@link FixContext#getViolationKey()} answers inside each
	 * {@code fix()} call, then delegates. The key is read rather than asserted
	 * in place so the surrounding {@code assertCase*} helper still runs its own
	 * output assertions: a decorator that short-circuited would prove the key is
	 * set but not that the fixer it is set for still behaves.
	 */
	private static final class KeyRecordingFixer implements CheckstyleFixer {
		private final List<String> keys = new ArrayList<>();
		@Nonnull
		private final CheckstyleFixer delegate;

		KeyRecordingFixer(@Nonnull CheckstyleFixer delegate) {
			this.delegate = delegate;
		}

		@Nonnull
		@Override
		public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
			keys.add(String.valueOf(FixContext.getViolationKey()));
			return delegate.fix(lines, lineIndex, column);
		}
	}

	/**
	 * Runs {@link FixerTestUtil#assertCaseFixSupplementary} on the slice twice: with {@code fixer}, which
	 * must pass, and with it {@linkplain #convertingTwice converting twice}, which must fail with a
	 * message starting with {@code failure}.
	 */
	private static void assertSupplementaryCatchesADoubleConversion(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull String topic,
			@Nonnull String caseName,
			@Nonnull String failure
	) throws Exception {
		FixerTestUtil.assertCaseFixSupplementary(new TreeWalkerCheck(checkClass), fixer, topic, caseName, Map.of());
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> FixerTestUtil.assertCaseFixSupplementary(new TreeWalkerCheck(checkClass), convertingTwice(fixer), topic, caseName, Map.of())
		);
		assertTrue(error.getMessage().startsWith("Case '" + topic + "/" + caseName + "': " + failure), error.getMessage());
	}

	/**
	 * Hands {@code delegate} the code-point column of the char index it receives, converting once more
	 * a column the pipeline already converted, so it reads a line holding a supplementary character
	 * ahead of the column at the wrong spot.
	 */
	@Nonnull
	private static CheckstyleFixer convertingTwice(@Nonnull CheckstyleFixer delegate) {
		return (lines, lineIndex, column) -> delegate.fix(lines, lineIndex, LineText.columnOfCharIndex(lines.get(lineIndex), column));
	}

	@Test
	public void testAssertAdditiveImportsAcceptsAdditiveDiff() {
		FixerTestUtil.assertAdditiveImports(
				"topic",
				"case",
				Set.of("a.b.C"),
				Set.of("a.b.C", "a.b.D")
		);
	}

	@Test
	public void testAssertAdditiveImportsRejectsRemovedImport() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.assertAdditiveImports(
						"topic",
						"case",
						Set.of("a.b.C", "a.b.Removed"),
						Set.of("a.b.C")
				)
		);
		assertTrue(ex.getMessage().contains("additive diffs only"));
		assertTrue(ex.getMessage().contains("a.b.Removed"));
		assertTrue(ex.getMessage().contains("topic/case"));
	}

	@Test
	public void testAssertCaseFixExposesViolationKeyToFixer() throws Exception {
		final var fixer = new KeyRecordingFixer(new PreferMathMethodFixer());
		FixerTestUtil.assertCaseFix(
				new TreeWalkerCheck(PreferMathMethodCheck.class),
				fixer,
				"prefermathmethod",
				"if_abs_decl_array_target"
		);
		assertEquals(List.of("prefer.math.method.if"), fixer.keys);
	}

	@Test
	public void testAssertCaseFixMultiFixDirectiveSweepsAgainOverTheViolationAFixExposes() throws Exception {
		final var fixer = new KeyRecordingFixer(new ControlFlowBracesFixer());
		FixerTestUtil.assertCaseFix(
				new TreeWalkerCheck(ControlFlowBracesCheck.class),
				fixer,
				"controlflowbraces",
				"unnecessary_braces_else_rebind_through_while"
		);
		assertEquals(List.of("control.flow.missing.braces", "control.flow.unnecessary.braces"), fixer.keys);
	}

	@Test
	public void testAssertCaseFixMultiViolationExposesEachViolationKey() throws Exception {
		final var fixer = new KeyRecordingFixer(new EmptyBodyFixer());
		FixerTestUtil.assertCaseFixMultiViolation(new TreeWalkerCheck(EmptyBodyCheck.class),fixer, "emptybody", "body");
		assertEquals(
				List.of(
						"empty.if",
						"empty.if",
						"empty.if",
						"empty.if",
						"empty.else",
						"empty.else",
						"empty.if",
						"empty.if",
						"empty.if",
						"empty.else"
				),
				fixer.keys
		);
	}

	@Test
	public void testAssertCaseFixMultiViolationFailsOnANullFix() {
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> FixerTestUtil.assertCaseFixMultiViolation(new TreeWalkerCheck(EmptyBodyCheck.class),(lines, lineIndex, column) -> null, "emptybody", "body")
		);
		assertTrue(error.getMessage().startsWith("fix returned null at line index "), error.getMessage());
	}

	@Test
	public void testAssertCaseFixMultiViolationPlacesAddedImportsBelowADirectiveAboveTheImports() throws Exception {
		// the directive is read by the minSdk-19 and -32 runs, where this slice has one violation line
		final var topic = "preferstandardcharsets";
		final var caseName = "charset_api_gated_qualified_and_type_argument_calls";
		final var slice = TestResources.loadCaseSlice(topic, caseName);
		final var inputLines = slice.inputLines();
		final var directiveIndex = inputLines.indexOf("// multi-fix-expected");
		final var firstImportIndex = inputLines.indexOf("import java.io.ByteArrayInputStream;");
		assertTrue(
				directiveIndex >= 0 && directiveIndex < firstImportIndex,
				"the slice must carry the directive above its first import, at " + directiveIndex + " vs " + firstImportIndex
		);
		final var addedImports = new TreeSet<>(FixerTestUtil.collectImportFqcns(slice.fixedLines()));
		addedImports.removeAll(FixerTestUtil.collectImportFqcns(inputLines));
		assertFalse(addedImports.isEmpty(), "the slice must add an import, or the splice this pins never runs");
		FixerTestUtil.assertCaseFixMultiViolation(new TreeWalkerCheck(PreferStandardCharsetsCheck.class),new PreferStandardCharsetsFixer(), topic, caseName, Map.of("minSdk", "34"));
	}

	@Test
	public void testAssertCaseFixMultiViolationSkipExposesViolationKey() throws Exception {
		final var fixer = new KeyRecordingFixer(new ConstructorAssignmentOrderFixer());
		FixerTestUtil.assertCaseFixMultiViolationSkip(
				new TreeWalkerCheck(ConstructorAssignmentOrderCheck.class),
				fixer,
				"constructorassignmentorder",
				"dependency_cycle",
				Map.of(),
				SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_CYCLE
		);
		assertEquals(List.of("constructor.assign.order", "constructor.assign.order"), fixer.keys);
	}

	@Test
	public void testAssertCaseFixSupplementaryCatchesADoubleConversionAheadOfTheColumn() throws Exception {
		assertSupplementaryCatchesADoubleConversion(
				ConstructorAssignmentOrderCheck.class,
				new ConstructorAssignmentOrderFixer(),
				"constructorassignmentorder",
				"alphabetical_simple",
				"supplementary characters ahead of the column changed the fix"
		);
	}

	@Test
	public void testAssertCaseFixSupplementaryCatchesADoubleConversionAtTheFirstSpotThatKeepsTheComment() throws Exception {
		assertSupplementaryCatchesADoubleConversion(
				PreferBulkOperationCheck.class,
				new PreferBulkOperationFixer(),
				"preferbulkoperation",
				"for_each_method_ref_put_multi_line_receiver",
				"supplementary characters at CommentSpot[at=12, beforeCode=true] changed the fix"
		);
	}

	@Test
	public void testAssertCaseFixSupplementaryCatchesADoubleConversionAtTheFirstSpotThatParses() throws Exception {
		assertSupplementaryCatchesADoubleConversion(
				EmptyBodyCheck.class,
				new EmptyBodyFixer(),
				"emptybody",
				"else_if_chain_tail_removed",
				"supplementary characters at CommentSpot[at=7, beforeCode=true] changed a skip"
		);
	}

	@Test
	public void testAssertCaseSkipExposesViolationKey() throws Exception {
		final var fixer = new KeyRecordingFixer(new EmptyBodyFixer());
		final var caseName = "if_braced_with_block_comment_inside_returns_skip";
		final var slice = TestResources.loadCaseSlice("emptybody", caseName);
		FixerTestUtil.assertCaseSkip(
				new TreeWalkerCheck(EmptyBodyCheck.class),
				fixer,
				"emptybody",
				caseName,
				slice.inputLines(),
				SkipMessages.EMPTY_SKIP_COMMENT_IN_SPAN
		);
		assertEquals(List.of("empty.if"), fixer.keys);
	}

	@Test
	public void testAssertCaseSkipFailsOnANullFix() throws Exception {
		final var caseName = "if_braced_with_block_comment_inside_returns_skip";
		final var slice = TestResources.loadCaseSlice("emptybody", caseName);
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> FixerTestUtil.assertCaseSkip(
						new TreeWalkerCheck(EmptyBodyCheck.class),
						(lines, lineIndex, column) -> null,
						"emptybody",
						caseName,
						slice.inputLines(),
						SkipMessages.EMPTY_SKIP_COMMENT_IN_SPAN
				)
		);
		assertTrue(error.getMessage().startsWith("fix returned null at line index "), error.getMessage());
	}

	@Test
	public void testAssertFixedPointFailsOnAResidualError() {
		final var lines = TestResources.loadCase("integration", "upper_ell").inputLines();
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> FixerTestUtil.assertFixedPoint(new TreeWalkerCheck(UpperEllCheck.class),lines, "integration", "upper_ell")
		);
		assertTrue(
				error.getMessage().startsWith("Case 'integration/upper_ell': fixed content is not a fixed point (1 residual errors from UpperEllCheck: ["),
				error.getMessage()
		);
	}

	@Test
	public void testAssertFixedPointPassesOnAResidualWarning() throws Exception {
		final var lines = TestResources.loadCase("integration", "field_sorting_enum_reorder").inputLines();
		assertEquals(
				List.of(SeverityLevel.WARNING),
				BaseCheckTest.runCheckInline(FieldSortingCheck.class, String.join("\n", lines)).stream().map(AuditEvent::getSeverityLevel).toList()
		);
		FixerTestUtil.assertFixedPoint(new TreeWalkerCheck(FieldSortingCheck.class),lines, "integration", "field_sorting_enum_reorder");
	}

	@Test
	public void testCollectImportFqcnsAcceptsAnImportBehindThePackage() {
		assertEquals(Set.of("a.B"), FixerTestUtil.collectImportFqcns(List.of("package x; import a.B;")));
	}

	@Test
	public void testCollectImportFqcnsAcceptsStaticImport() {
		assertEquals(
				Set.of("static foo.Bar.X"),
				FixerTestUtil.collectImportFqcns(List.of("import static foo.Bar.X;"))
		);
	}

	@Test
	public void testCollectImportFqcnsAcceptsTwoImportsOnALine() {
		assertEquals(Set.of("a.B", "c.D"), FixerTestUtil.collectImportFqcns(List.of("import a.B; import c.D;")));
	}

	@Test
	public void testCollectImportFqcnsAcceptsWildcard() {
		assertEquals(
				Set.of("java.util.*"),
				FixerTestUtil.collectImportFqcns(List.of("import java.util.*;"))
		);
	}

	@Test
	public void testCollectImportFqcnsEmptyFqcnAfterAnotherImportThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.collectImportFqcns(List.of("import a.B; import ;"))
		);
		assertTrue(ex.getMessage().contains("empty FQCN"));
	}

	@Test
	public void testCollectImportFqcnsEmptyFqcnThrows() {
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.collectImportFqcns(List.of("import ;"))
		);
		assertTrue(ex.getMessage().contains("empty FQCN"));
	}

	@Test
	public void testCollectImportFqcnsIgnoresAnImportWithATrailingLineComment() {
		assertEquals(Set.of(), FixerTestUtil.collectImportFqcns(List.of("import a.B; // violation: x")));
	}

	@Test
	public void testCollectImportFqcnsIgnoresAnUnterminatedSecondImport() {
		assertEquals(Set.of(), FixerTestUtil.collectImportFqcns(List.of("import a.B; import c.D")));
	}

	@Test
	public void testCollectImportFqcnsIgnoresImportWithoutSemicolon() {
		assertEquals(Set.of(), FixerTestUtil.collectImportFqcns(List.of("import a.b.C")));
	}

	@Test
	public void testCollectImportFqcnsIgnoresNonImportLines() {
		assertEquals(
				Set.of("a.b.C"),
				FixerTestUtil.collectImportFqcns(List.of(
						"package x;",
						"// comment with import in it",
						"import a.b.C;",
						"class Foo {}"
				))
		);
	}

	@Test
	public void testFragmentCallersExposeNoViolationKey() throws Exception {
		final var fixing = new KeyRecordingFixer(new NoArrayTrailingCommaFixer());
		final var skipping = new KeyRecordingFixer(new ArrayTypeStyleFixer());
		FixerTestUtil.assertSimpleFix(fixing, "noarraytrailingcomma", "remove_trailing_comma_with_trailing_whitespace");
		FixerTestUtil.assertSkipResult(
				skipping,
				"arraytypestyle",
				"catch_keyword_not_treated_as_param_list",
				SkipMessages.ARRAY_TYPE_STYLE_SKIP_MULTI_VARIABLE
		);
		assertEquals(List.of("null"), fixing.keys);
		assertEquals(List.of("null"), skipping.keys);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsBodyLocatedImportThrows() {
		final var lines = new ArrayList<>(List.of("class X {}"));
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.insertAddedImportsAtFixedPositions(
						lines,
						List.of("class X {}", "import a.b.C;"),
						Set.of()
				)
		);
		assertTrue(ex.getMessage().contains("below body content"));
		assertTrue(ex.getMessage().contains("top of the slice"));
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsHandlesParenInStringInsideMultiLineAnnotation() {
		final var lines = new ArrayList<>(List.of(
				"@SuppressWarnings(",
				"\t\"(stray open paren in string\"",
				")",
				"package x;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"@SuppressWarnings(",
						"\t\"(stray open paren in string\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"@SuppressWarnings(",
						"\t\"(stray open paren in string\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsInsertsAtEndBoundary() {
		final var lines = new ArrayList<>(List.of("package x;"));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of("package x;", "import a.b.New;"),
				Set.of()
		);
		assertEquals(List.of("package x;", "import a.b.New;"), lines);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsInsertsAtFixedIndex() {
		final var lines = new ArrayList<>(List.of(
				"import a.b.Existing;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"import a.b.Existing;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of("a.b.Existing")
		);
		assertEquals(
				List.of("import a.b.Existing;", "import a.b.New;", "class X {}"),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsPastEndOfLinesThrows() {
		final var lines = new ArrayList<>(List.of("x"));
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.insertAddedImportsAtFixedPositions(
						lines,
						List.of("// h", "// h", "// h", "import a.b.C;"),
						Set.of()
				)
		);
		assertTrue(ex.getMessage().contains("past the end of post-fix lines"));
		assertTrue(ex.getMessage().contains("size=1"));
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsAtSymbolInsideBlockCommentAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"/*",
				"@Override // commented-out annotation",
				"*/",
				"package x;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"/*",
						"@Override // commented-out annotation",
						"*/",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"/*",
						"@Override // commented-out annotation",
						"*/",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsBlankLineAsHeader() {
		final var lines = new ArrayList<>(List.of("package x;", "", "class X {}"));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of("package x;", "", "import a.b.New;", "class X {}"),
				Set.of()
		);
		assertEquals(
				List.of("package x;", "", "import a.b.New;", "class X {}"),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsHeaderLinesAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"package x;",
				"// line comment",
				"/**",
				" * Javadoc",
				" */",
				"@Annotation",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"package x;",
						"// line comment",
						"/**",
						" * Javadoc",
						" */",
						"@Annotation",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"package x;",
						"// line comment",
						"/**",
						" * Javadoc",
						" */",
						"@Annotation",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsImportInsideBlockCommentAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"package x;",
				"/*",
				"import a.b.Commented;",
				"*/",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"package x;",
						"/*",
						"import a.b.Commented;",
						"*/",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"package x;",
						"/*",
						"import a.b.Commented;",
						"*/",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsImportInsideMultiLineAnnotationAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"@SuppressWarnings(",
				"\t\"import a.b.Decoy; (looks like an import but is a string arg)\"",
				")",
				"package x;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"@SuppressWarnings(",
						"\t\"import a.b.Decoy; (looks like an import but is a string arg)\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"@SuppressWarnings(",
						"\t\"import a.b.Decoy; (looks like an import but is a string arg)\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsImportShapedLineInsideMultiLineAnnotationAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"@SuppressWarnings({",
				"import a.b.Decoy;",
				"})",
				"package x;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"@SuppressWarnings({",
						"import a.b.Decoy;",
						"})",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"@SuppressWarnings({",
						"import a.b.Decoy;",
						"})",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsTreatsMultiLineAnnotationAsHeader() {
		final var lines = new ArrayList<>(List.of(
				"@SuppressWarnings(",
				"\t\"unchecked\"",
				")",
				"package x;",
				"class X {}"
		));
		FixerTestUtil.insertAddedImportsAtFixedPositions(
				lines,
				List.of(
						"@SuppressWarnings(",
						"\t\"unchecked\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				Set.of()
		);
		assertEquals(
				List.of(
						"@SuppressWarnings(",
						"\t\"unchecked\"",
						")",
						"package x;",
						"import a.b.New;",
						"class X {}"
				),
				lines
		);
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsUnclosedAnnotationAndBlockCommentCombinedMessage() {
		final var lines = new ArrayList<>(List.of("@Foo(/* unterminated"));
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.insertAddedImportsAtFixedPositions(
						lines,
						List.of("@Foo(/* unterminated"),
						Set.of()
				)
		);
		assertTrue(ex.getMessage().contains("unclosed block comment, unclosed annotation (annotationDepth=1)"));
		assertTrue(ex.getMessage().contains("in fixed slice (at end of slice)."));
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsUnclosedAnnotationThrows() {
		final var lines = new ArrayList<>(List.of("@SuppressWarnings(", "class X {}"));
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.insertAddedImportsAtFixedPositions(
						lines,
						List.of("@SuppressWarnings(", "class X {}"),
						Set.of()
				)
		);
		assertTrue(ex.getMessage().contains("unclosed annotation"));
		assertTrue(ex.getMessage().contains("annotationDepth=1"));
		assertTrue(ex.getMessage().contains("in fixed slice (at end of slice)."));
	}

	@Test
	public void testInsertAddedImportsAtFixedPositionsUnclosedBlockCommentThrows() {
		final var lines = new ArrayList<>(List.of("package x;", "/* unclosed comment with no terminator"));
		final var ex = assertThrows(
				IllegalStateException.class,
				() -> FixerTestUtil.insertAddedImportsAtFixedPositions(
						lines,
						List.of("package x;", "/* unclosed comment with no terminator"),
						Set.of()
				)
		);
		assertTrue(ex.getMessage().contains("unclosed block comment"));
		assertTrue(ex.getMessage().contains("in fixed slice (at end of slice)."));
	}

	@Test
	public void testScanAnnotationLineBareSlashIsNotCommentStart() {
		final var scan = FixerTestUtil.scanAnnotationLine("@A(4/2)", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineBlockCommentTrailingStar() {
		final var scan = FixerTestUtil.scanAnnotationLine(" * comment *", 0, true);
		assertEquals(0, scan.depth());
		assertTrue(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineBlockCommentWithStarNotFollowedBySlash() {
		final var scan = FixerTestUtil.scanAnnotationLine("@A(/* * x */)", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineClampsCloseParenAtZeroDepth() {
		final var scan = FixerTestUtil.scanAnnotationLine("@A())", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineIncrementsOnContinuationOpen() {
		final var scan = FixerTestUtil.scanAnnotationLine("nested(", 1, false);
		assertEquals(2, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSingleLineAnnotationReturnsZeroDepth() {
		final var scan = FixerTestUtil.scanAnnotationLine("@SuppressWarnings(\"x\")", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsEscapedApostropheInsideCharLiteral() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo('\\'')", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsEscapedQuoteInsideString() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo(\"\\\")\")", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsParenInsideBlockComment() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo(/* ) */)", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsParenInsideCharLiteral() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo('(')", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsParenInsideLineComment() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo( // close )", 0, false);
		assertEquals(1, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineSkipsParenInsideString() {
		final var scan = FixerTestUtil.scanAnnotationLine("@Foo(\"(\")", 0, false);
		assertEquals(0, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineTracksBlockCommentAcrossLines() {
		final var first = FixerTestUtil.scanAnnotationLine("@Foo(/* open", 0, false);
		assertEquals(1, first.depth());
		assertTrue(first.inBlockComment());
		final var second = FixerTestUtil.scanAnnotationLine("closed */)", first.depth(), first.inBlockComment());
		assertEquals(0, second.depth());
		assertFalse(second.inBlockComment());
	}

	@Test
	public void testScanAnnotationLineTrailingSlashHasNoLookahead() {
		final var scan = FixerTestUtil.scanAnnotationLine("@A(x/", 0, false);
		assertEquals(1, scan.depth());
		assertFalse(scan.inBlockComment());
	}

	@Test
	public void testViolationKeyDoesNotLeakAfterInvocation() throws Exception {
		FixerTestUtil.assertCaseFix(
				new TreeWalkerCheck(PreferMathMethodCheck.class),
				new PreferMathMethodFixer(),
				"prefermathmethod",
				"if_abs_decl_array_target"
		);
		assertNull(FixContext.getViolationKey());
		assertNull(FixContext.getViolationMessage());
	}

	@Test
	public void testWildcardSubsumptionHintMismatchWithoutWildcardReturnsEmpty() {
		assertEquals(
				"",
				FixerTestUtil.wildcardSubsumptionHint(
						Set.of(),
						Set.of("a.b.C"),
						Set.of("a.b.Other")
				)
		);
	}

	@Test
	public void testWildcardSubsumptionHintMultipleUnexpectedActualsAppendsAllHints() {
		final var hint = FixerTestUtil.wildcardSubsumptionHint(
				Set.of(),
				Set.of("java.util.List", "java.util.Map"),
				Set.of("java.util.*")
		);
		assertTrue(hint.contains("java.util.List"));
		assertTrue(hint.contains("java.util.Map"));
		assertTrue(hint.contains("java.util.*"));
	}

	@Test
	public void testWildcardSubsumptionHintMultipleWildcardsBreaksOnFirstMatch() {
		final var hint = FixerTestUtil.wildcardSubsumptionHint(
				Set.of(),
				Set.of("java.util.List"),
				Set.of("java.*", "java.util.*")
		);
		assertTrue(hint.contains("wildcard 'java.*'") ^ hint.contains("wildcard 'java.util.*'"));
		assertTrue(hint.contains("java.util.List"));
		final var firstHint = hint.indexOf("Hint:");
		assertEquals(firstHint, hint.lastIndexOf("Hint:"));
	}

	@Test
	public void testWildcardSubsumptionHintNoMismatchReturnsEmpty() {
		assertEquals(
				"",
				FixerTestUtil.wildcardSubsumptionHint(
						Set.of("a.b.C"),
						Set.of("a.b.C"),
						Set.of("java.util.*")
				)
		);
	}

	@Test
	public void testWildcardSubsumptionHintWildcardEqualsActualReturnsEmpty() {
		assertEquals(
				"",
				FixerTestUtil.wildcardSubsumptionHint(
						Set.of(),
						Set.of("java.util.*"),
						Set.of("java.util.*")
				)
		);
	}

	@Test
	public void testWildcardSubsumptionHintWildcardMismatchPrefixNotMatchReturnsEmpty() {
		assertEquals(
				"",
				FixerTestUtil.wildcardSubsumptionHint(
						Set.of(),
						Set.of("a.b.C"),
						Set.of("x.y.*")
				)
		);
	}

	@Test
	public void testWildcardSubsumptionHintWildcardSubsumesActualAppendsHint() {
		final var hint = FixerTestUtil.wildcardSubsumptionHint(
				Set.of(),
				Set.of("java.util.List"),
				Set.of("java.util.*")
		);
		assertTrue(hint.contains("subsumed by wildcard 'java.util.*'"));
		assertTrue(hint.contains("java.util.List"));
	}
}