package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;

public class BlankLineAfterClassBraceFixerTest {
	private static final String TOPIC = "blanklineafterclassbrace";

	private final CheckstyleFixer fixer = new BlankLineAfterClassBraceFixer();

	@Test
	public void testDeleteBlankAfterBraceBelowTextBlock() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "delete_blank_after_brace_below_text_block");
	}

	@Test
	public void testDeleteMixedWhitespaceBlanks() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "delete_mixed_whitespace_blanks");
	}

	@Test
	public void testDeleteMultipleBlanksAfterClassBrace() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "delete_multiple_blanks_after_class_brace");
	}

	@Test
	public void testDeleteSingleBlankAfterClassBrace() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "delete_single_blank_after_class_brace");
	}

	@Test
	public void testDeleteWhitespaceOnlyBlank() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "delete_whitespace_only_blank");
	}

	@Test
	public void testEnumKeyword() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "enum_keyword");
	}

	@Test
	public void testInterfaceKeyword() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "interface_keyword");
	}

	@Test
	public void testLineIndexOffTheBufferIsBounds() {
		final var lines = List.of("class T {", "", "\tint x;");
		for (var lineIndex : new int[]{-1, lines.size()})
			assertEquals(new SkipResult(SkipMessages.FIX_BOUNDS), fixer.fix(lines, lineIndex, 0), "lineIndex " + lineIndex);
	}

	@Test
	public void testLineIndexOnTheBufferIsInRange() {
		final var lines = List.of("class T {", "", "\tint x;");
		assertEquals(new FixResult(1, 1, List.of()), fixer.fix(lines, 0, 0));
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lines.size() - 1, 0));
	}

	@Test
	public void testMultiLineDeclaration() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "multi_line_declaration");
	}

	@Test
	public void testNoBlankAfterBrace() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_blank_after_brace", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testNoBraceFound() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_brace_found", SkipMessages.FIX_NO_TARGET);
	}

	@Test
	public void testRecordKeyword() throws Exception {
		// can't migrate: NoBlankLineAfterClassBrace is a RegexpMultiline check, no AbstractCheck class for assertCaseFix
		assertSimpleFix(fixer, TOPIC, "record_keyword");
	}

	@Test
	public void testSkipBraceInsideTextBlock() throws Exception {
		assertSkipResult(fixer, TOPIC, "skip_brace_inside_text_block", SkipMessages.BLANK_LINE_SKIP_TEXT_BLOCK);
	}
}