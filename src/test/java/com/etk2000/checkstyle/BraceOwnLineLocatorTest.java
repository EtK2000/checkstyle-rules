package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BraceOwnLineCheck.BraceSite;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Direct tests for {@link BraceOwnLineCheck#siteAt}, the seam {@code BraceOwnLineFixer} dispatches
 * on: which header line the brace joins, which token the site reports at, and which positions hold
 * no site at all.
 */
public class BraceOwnLineLocatorTest {
	private static final String TOPIC = "braceownline";

	/** The first 0-based line of {@code caseName}'s slice carrying {@code needle}. */
	@CheckReturnValue
	private static int lineWith(@Nonnull String caseName, @Nonnull String needle) throws Exception {
		final var lines = sliceLines(caseName);
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains(needle))
				return i;
		}
		throw new IllegalArgumentException("no [" + needle + "] in " + TOPIC + "/" + caseName);
	}

	/**
	 * The site reported where {@code columnNeedle} begins on the first line of {@code caseName}'s
	 * slice carrying {@code lineNeedle}.
	 */
	@CheckReturnValue
	@Nullable
	private static BraceSite locate(
			@Nonnull String caseName, @Nonnull String lineNeedle, @Nonnull String columnNeedle
	) throws Exception {
		final var lines = sliceLines(caseName);
		final var line = lineWith(caseName, lineNeedle);
		final var text = lines.get(line);
		final var root = JavaParser.parseFileText(
				new FileText(new File(caseName + ".java"), lines), JavaParser.Options.WITHOUT_COMMENTS
		);
		return BraceOwnLineCheck.siteAt(root, line, text.codePointCount(0, text.indexOf(columnNeedle)));
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> sliceLines(@Nonnull String caseName) throws Exception {
		return TestResources.translateDirectives(TestResources.loadCaseSlice(TOPIC, caseName).inputLines());
	}

	@Test
	public void testHeaderEndOfMultiLineControlHeaderIsCloseParenLine() throws Exception {
		final var site = requireNonNull(locate("multiline_header", "if (a", "if"));
		assertEquals(TokenTypes.LITERAL_IF, site.report().getType());
		assertEquals(lineWith("multiline_header", "&& b)") + 1, site.headerEndLine());
		assertEquals(lineWith("multiline_header", "&& b)") + 2, site.brace().getLineNo());
		assertTrue(site.ownLine());
	}

	@Test
	public void testHeaderEndOfThrowsClauseIsThrowsLine() throws Exception {
		final var site = requireNonNull(locate("method_throws_next_line", "void read()", "read"));
		assertEquals(TokenTypes.IDENT, site.report().getType());
		assertEquals(TokenTypes.METHOD_DEF, site.owner().getType());
		assertEquals(lineWith("method_throws_next_line", "throws IOException") + 1, site.headerEndLine());
	}

	@Test
	public void testInstanceInitializerIsNotASite() throws Exception {
		assertNull(locate("instance_initializer_not_reported", "\t{", "{"));
	}

	@Test
	public void testLambdaReportsAtArrow() throws Exception {
		final var site = requireNonNull(locate("lambda_block", "final Runnable r", "->"));
		assertEquals(TokenTypes.LAMBDA, site.report().getType());
		assertEquals(lineWith("lambda_block", "final Runnable r") + 1, site.headerEndLine());
	}

	@Test
	public void testNonReportTokenOfASiteIsNotASite() throws Exception {
		assertNull(locate("multiline_header", "if (a", "("));
	}

	@Test
	public void testRecordIsNotASite() throws Exception {
		assertNull(locate("compact_constructor", "record R", "R("));
	}
}