package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.RecordFormattingCheck.RecordHeader;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.FileText;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The header locator the fixer shares, at positions the check logs and at ones it never does, plus
 * a structural tripwire for the comment-node opt-in. The slices in {@code inputs/recordformatting/}
 * already fail if the check opts out, but they report it as a pile of marker mismatches spread over
 * the violation and clean files; {@link #testRequiresCommentNodes} names the cause directly.
 */
public class RecordFormattingCheckTest {
	private static final List<String> NESTED = List.of(
			"class T {",
			"\trecord Outer(int a,",
			"\t\t\tint b) {",
			"\t\trecord Inner(int c,",
			"\t\t\t\tint d) {}",
			"\t\tvoid m() { }",
			"\t}",
			"}"
	);

	@CheckReturnValue
	@Nullable
	private static RecordHeader headerAt(@Nonnull List<String> lines, int line, int column) throws Exception {
		return RecordFormattingCheck.headerAt(
				JavaParser.parseFileText(
						new FileText(new File("Input.java"), lines), JavaParser.Options.WITHOUT_COMMENTS
				),
				line,
				column
		);
	}

	@Test
	public void testHeaderAtAcceptsComponentNamedRecord() throws Exception {
		final var header = assertInstanceOf(
				RecordHeader.class, headerAt(List.of("class T {", "\trecord R(int a, int record) {}", "}"), 1, 17)
		);
		assertEquals(2, header.components().size());
	}

	@Test
	public void testHeaderAtFindsInnerRecordForInnerComponent() throws Exception {
		assertEquals(4, assertInstanceOf(RecordHeader.class, headerAt(NESTED, 4, 4)).keyword().getLineNo());
	}

	@Test
	public void testHeaderAtFindsOuterRecordForOuterComponent() throws Exception {
		assertEquals(2, assertInstanceOf(RecordHeader.class, headerAt(NESTED, 2, 3)).keyword().getLineNo());
	}

	@Test
	public void testHeaderAtFindsRecordForItsBodyClosingBrace() throws Exception {
		assertEquals(4, assertInstanceOf(RecordHeader.class, headerAt(NESTED, 4, 12)).keyword().getLineNo());
	}

	@Test
	public void testHeaderAtReturnsNullForClassBodyClosingBrace() throws Exception {
		assertNull(headerAt(NESTED, 7, 0));
	}

	@Test
	public void testHeaderAtReturnsNullForMethodBodyClosingBrace() throws Exception {
		assertNull(headerAt(NESTED, 5, 13));
	}

	@Test
	public void testHeaderAtReturnsNullOnRecordKeyword() throws Exception {
		assertNull(headerAt(NESTED, 1, 1));
	}

	@Test
	public void testRequiresCommentNodes() {
		assertTrue(new RecordFormattingCheck().isCommentNodesRequired());
	}
}