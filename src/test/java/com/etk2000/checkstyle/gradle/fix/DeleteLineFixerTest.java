package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

public class DeleteLineFixerTest {
	private static final String TOPIC = "deleteline";

	private final CheckstyleFixer fixer = new DeleteLineFixer();

	@Test
	public void testBlockCommentClosingAheadOfTheImportKeepsTheCloser() {
		final var lines = List.of("/* note", "*/ import java.lang.String;", "class T {}");
		assertEquals(new FixResult(1, 1, List.of("*/")), fixer.fix(lines, 1, 3));
	}

	@Test
	public void testBlockCommentOpeningAfterTheImportKeepsTheOpener() {
		final var lines = List.of("import java.lang.String; /* start", "end */", "class T {}");
		assertEquals(new FixResult(0, 0, List.of("/* start")), fixer.fix(lines, 0, 0));
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 11})
	public void testColumnOffTheLineIsPositionBounds(int column) {
		final var lines = List.of("import a.B;", "class T {}");
		assertEquals(11, lines.getFirst().length());
		assertEquals(new SkipResult(SkipMessages.FIX_POSITION_BOUNDS), fixer.fix(lines, 0, column));
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 10})
	public void testColumnOnTheLineIsInRange(int column) {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("import a.B;", "class T {}"), 0, column));
	}

	@Test
	public void testDeleteFirstLine() throws Exception {
		// can't migrate: fixer-internal line-deletion probe; DeleteLineFixer is shared by RegexpMultiline/RegexpSingleline (AbstractFileSetCheck) and UnusedImports/RedundantImport, no single AbstractCheck class drives this case
		assertSimpleFix(fixer, TOPIC, "delete_first_line");
	}

	@Test
	public void testDeleteFirstLineBlankBelow() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with synthetic non-parseable input (`import A;` is not a resolvable import)
		assertSimpleFix(fixer, TOPIC, "delete_first_line_blank_below");
	}

	@Test
	public void testDeleteImportBlankAboveOnly() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with synthetic non-parseable input (`import A;` is not a resolvable import)
		assertSimpleFix(fixer, TOPIC, "delete_import_blank_above_only");
	}

	@Test
	public void testDeleteImportBlankBelowOnly() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with synthetic non-parseable input (`import A;` is not a resolvable import)
		assertSimpleFix(fixer, TOPIC, "delete_import_blank_below_only");
	}

	@Test
	public void testDeleteLastLine() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with invalid Java (import after class declaration)
		assertSimpleFix(fixer, TOPIC, "delete_last_line");
	}

	@Test
	public void testDeleteLastLineBlankAbove() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with synthetic non-parseable input (`import A;` is not a resolvable import)
		assertSimpleFix(fixer, TOPIC, "delete_last_line_blank_above");
	}

	@Test
	public void testDeleteMiddleLine() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with non-Java content around the import (`line1\nimport B;\nline3`)
		assertSimpleFix(fixer, TOPIC, "delete_middle_line");
	}

	@Test
	public void testDeleteOrphanedImportBlankAboveAndBelow() throws Exception {
		// can't migrate: fixer-internal line-deletion probe with synthetic non-parseable input (`import A;` is not a resolvable import)
		assertSimpleFix(fixer, TOPIC, "delete_orphaned_import_blank_above_and_below");
	}

	@Test
	public void testDuplicateOnTheSameLineDeletesOnlyTheReportedImport() {
		final var lines = List.of("import java.util.List; import java.util.List;", "class T {}");
		assertEquals(new FixResult(0, 0, List.of("import java.util.List;")), fixer.fix(lines, 0, 23));
	}

	/** The cascade's pass-through hands over the blank line a same-line delete left, at that event's column. */
	@Test
	public void testEmptyLineIsDeletedWhateverTheColumn() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("", "class T {}"), 0, 5));
	}

	@Test
	public void testImportInsideABlockCommentIsMalformed() {
		final var lines = List.of("/*", "import a.B;", "*/", "class T {}");
		assertEquals(new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED), fixer.fix(lines, 1, 0));
	}

	@Test
	public void testImportSharingThePackageLineKeepsThePackage() {
		final var lines = List.of("package com.x; import com.x.Foo;", "class T {}");
		assertEquals(new FixResult(0, 0, List.of("package com.x;")), fixer.fix(lines, 0, 15));
	}

	@Test
	public void testLineIndexOffTheBufferIsBounds() {
		final var lines = List.of("import a.B;", "import c.D;");
		for (var lineIndex : new int[]{-1, lines.size()})
			assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), fixer.fix(lines, lineIndex, 0), "lineIndex " + lineIndex);
	}

	@Test
	public void testLineIndexOnTheBufferIsInRange() {
		final var lines = List.of("import a.B;", "import c.D;");
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(lines, 0, 0));
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(lines, 1, 0));
	}

	@Test
	public void testNonImportLineIsMalformed() {
		assertEquals(new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED), fixer.fix(List.of("line1", "line2", "line3"), 1, 0));
	}

	@Test
	public void testTrailingLineCommentGoesWithTheImport() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("import java.lang.String; // note", "class T {}"), 0, 0));
	}

	@Test
	public void testTwoImportsOnALineDeleteOnlyTheReportedOne() {
		final var lines = List.of("import java.util.List; import java.lang.String;", "class T {}");
		assertEquals(new FixResult(0, 0, List.of("import java.util.List;")), fixer.fix(lines, 0, 23));
		assertEquals(new FixResult(0, 0, List.of("import java.lang.String;")), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testWrappedImportIsMalformed() {
		final var lines = List.of("import java.lang", "\t\t.String;", "class T {}");
		assertEquals(new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED), fixer.fix(lines, 0, 0));
	}
}