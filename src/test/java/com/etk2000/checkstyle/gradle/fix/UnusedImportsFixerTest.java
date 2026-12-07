package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;

import java.util.List;

public class UnusedImportsFixerTest {
	private static final String INPUTS = "/com/etk2000/checkstyle/inputs/unusedimports/";

	private final UnusedImportsFixer fixer = new UnusedImportsFixer();

	@Test
	public void testImportBelowHeaderCommentKeepsBlankLine() throws Exception {
		final var lines = TestResources.readResourceLines(INPUTS + "InputUnusedImportsBelowHeaderComment.java");
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(lines, 1, 0));
	}

	@Test
	public void testImportOpeningTheFileTakesBlankLineBelow() throws Exception {
		final var lines = TestResources.readResourceLines(INPUTS + "InputUnusedImportsOpeningTheFile.java");
		assertEquals(new FixResult(0, 1, List.of()), fixer.fix(lines, 0, 0));
	}

	/** An import opening a one-line buffer has no line below to take with it. */
	@Test
	public void testOneLineBufferDeletesOnlyTheImport() {
		assertEquals(new FixResult(0, 0, List.of()), fixer.fix(List.of("import a.B;"), 0, 0));
	}

	@Test
	public void testWrappedImportSkipsAsMalformed() throws Exception {
		final var lines = TestResources.readResourceLines(INPUTS + "InputUnusedImportsWrappedImport.java");
		assertEquals(new SkipResult(SkipMessages.UNUSED_IMPORTS_MALFORMED), fixer.fix(lines, 2, 7));
	}
}