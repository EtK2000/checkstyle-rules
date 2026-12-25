package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

public class DeleteLineFixerTest {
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
	@ValueSource(ints = {0, 10})
	public void testColumnOnTheLineIsInRange(int column) {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("import a.B;", "class T {}"), 0, column));
	}

	/** The cascade's pass-through hands over the blank line a same-line delete left, at that event's column. */
	@Test
	public void testEmptyLineIsDeletedWhateverTheColumn() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("", "class T {}"), 0, 5));
	}

	@Test
	public void testImportEndingAFileBelowABlankLineKeepsTheBlank() {
		final var lines = List.of("package x;", "", "import java.lang.String;");
		assertEquals(new FixResult(2, 2, List.of()), fixer.fix(lines, 2, 0));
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
	public void testNonImportLineIsMalformed() {
		assertEquals(
				new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED),
				fixer.fix(List.of("line1", "line2", "line3"), 1, 0)
		);
	}

	/** The check reports only the java.lang import; column 0 points at the other one. */
	@Test
	public void testTwoImportsOnALineAtTheFirstDeletesOnlyTheFirst() {
		final var lines = List.of("import java.util.List; import java.lang.String;", "class T {}");
		assertEquals(new FixResult(0, 0, List.of("import java.lang.String;")), fixer.fix(lines, 0, 0));
	}

	@Test
	public void testWrappedImportIsMalformed() {
		final var lines = List.of("import java.lang", "\t\t.String;", "class T {}");
		assertEquals(new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED), fixer.fix(lines, 0, 0));
	}
}