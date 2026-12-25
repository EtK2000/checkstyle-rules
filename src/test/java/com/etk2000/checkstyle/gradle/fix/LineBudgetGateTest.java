package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.etk2000.checkstyle.PreferBulkOperationCheck;
import com.etk2000.checkstyle.PreferDoWhileCheck;
import com.etk2000.checkstyle.PreferLiteralSuffixCheck;
import com.etk2000.checkstyle.PreferMathMethodCheck;
import com.etk2000.checkstyle.PreferStaticImportCheck;
import com.etk2000.checkstyle.RedundantAnnotationSyntaxCheck;
import com.etk2000.checkstyle.RedundantArrayCreationCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The fixers that fold or widen a line, at a limit below the default: each still fixes, whether the
 * line it writes ends up under the limit, past it but narrower than the line it replaces, or past it
 * and wider. The one exception is an explicit-value annotation, which keeps its lines rather than
 * fold them into one past the limit.
 */
public class LineBudgetGateTest {
	private static final int LIMIT = 80;
	private static final String[] MIN_SDK = {"minSdk", "35"};

	/**
	 * Asserts that every violation the check reports in {@code lines} is fixed at {@link #LIMIT} exactly as
	 * it is at the default limit, and that {@code lines} hold one at least.
	 */
	private static void assertFixedAsAtTheDefault(
			@Nonnull Class<? extends AbstractCheck> check,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull List<String> lines,
			@Nonnull String... properties
	) throws Exception {
		final var events = new TreeWalkerCheck(check).runInline(String.join("\n", lines), properties);
		assertFalse(events.isEmpty());
		for (var event : events) {
			final var atTheDefault = assertInstanceOf(
					FixResult.class,
					fixAt(LineLength.DEFAULT_MAX_LINE_LENGTH, fixer, lines, event)
			);
			assertEquals(atTheDefault, fixAt(LIMIT, fixer, lines, event));
		}
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixAt(
			int limit,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull List<String> lines,
			@Nonnull AuditEvent event
	) {
		final var lineIndex = event.getLine() - 1;
		FixContext.setMaxLineLength(limit);
		FixContext.setViolation(event.getViolation());
		try {
			return fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
		}
		finally {
			FixContext.clearViolation();
		}
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixAtTheLimit(
			@Nonnull Class<? extends AbstractCheck> check,
			@Nonnull CheckstyleFixer fixer,
			@Nonnull List<String> lines,
			@Nonnull String... properties
	) throws Exception {
		final var events = new TreeWalkerCheck(check).runInline(String.join("\n", lines), properties);
		assertEquals(1, events.size(), events.toString());
		return fixAt(LIMIT, fixer, lines, events.getFirst());
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> fixed(@Nonnull List<String> lines, @Nonnull FixAttempt attempt) {
		final var fix = assertInstanceOf(FixResult.class, attempt);
		final var applied = new ArrayList<>(lines);
		FixerTestUtil.applyFixResult(applied, fix);
		return applied;
	}

	@CheckReturnValue
	private static int widest(@Nonnull List<String> lines) {
		return lines.stream().mapToInt(LineLength::tabExpandedLength).max().orElse(0);
	}

	/** The widest of {@code lines} from the first one containing {@code first} through the next one containing {@code last}. */
	@CheckReturnValue
	private static int widestBetween(@Nonnull List<String> lines, @Nonnull String first, @Nonnull String last) {
		var from = 0;
		while (!lines.get(from).contains(first))
			++from;
		var to = from;
		while (!lines.get(to).contains(last))
			++to;
		return widest(lines.subList(from, to + 1));
	}

	@AfterEach
	public void cleanup() {
		FixContext.clearMaxLineLength();
	}

	@Test
	public void preferBulkOperationFixesPastTheLimit() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice("preferbulkoperation", "array_copy_fold_at_line_budget"));
		assertFixedAsAtTheDefault(PreferBulkOperationCheck.class, new PreferBulkOperationFixer(), lines);
		assertEquals(
				120,
				widest(TestResources.loadCaseSlice(
						"preferbulkoperation", "array_copy_fold_at_line_budget"
				).fixedLines())
		);
	}

	@Test
	public void preferDoWhileFixesPastTheLimit() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice("preferdowhile", "emitted_body_line_at_line_budget"));
		assertFixedAsAtTheDefault(PreferDoWhileCheck.class, new PreferDoWhileFixer(), lines);
		assertEquals(
				120,
				widest(TestResources.loadCaseSlice("preferdowhile", "emitted_body_line_at_line_budget").fixedLines())
		);
	}

	@Test
	public void preferLiteralSuffixFixesAFoldItWidens() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice("preferliteralsuffix", "folded_line_exactly_at_budget"));
		assertFixedAsAtTheDefault(PreferLiteralSuffixCheck.class, new PreferLiteralSuffixFixer(), lines);
		assertEquals(94, widestBetween(lines, "return (long)", "* 100;"));
		assertEquals(
				120,
				widest(TestResources.loadCaseSlice("preferliteralsuffix", "folded_line_exactly_at_budget").fixedLines())
		);
	}

	@Test
	public void preferLiteralSuffixFixesALineItShortens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("preferliteralsuffix", "cast_rewrite_narrower_than_its_line")
		);
		final var attempt = fixAtTheLimit(PreferLiteralSuffixCheck.class, new PreferLiteralSuffixFixer(), lines);
		final var expected =
				TestResources.loadCaseSlice("preferliteralsuffix", "cast_rewrite_narrower_than_its_line").fixedLines();
		assertEquals(expected, fixed(lines, attempt));
		assertEquals(93, widest(expected));
	}

	@Test
	public void preferMathMethodFixesAnIfItShortens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice(
						"prefermathmethod", "if_abs_fold_narrower_than_its_padded_condition", MIN_SDK
				)
		);
		final var attempt = fixAtTheLimit(PreferMathMethodCheck.class, new PreferMathMethodFixer(), lines, MIN_SDK);
		final var expected = TestResources.loadCaseSlice(
				"prefermathmethod", "if_abs_fold_narrower_than_its_padded_condition"
		).fixedLines();
		assertEquals(expected, fixed(lines, attempt));
		assertEquals(86, widest(expected));
	}

	@Test
	public void preferMathMethodFixesAnIfItWidens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("prefermathmethod", "if_abs_fold_wider_than_every_line", MIN_SDK)
		);
		assertFixedAsAtTheDefault(PreferMathMethodCheck.class, new PreferMathMethodFixer(), lines, MIN_SDK);
		assertEquals(81, widestBetween(lines, "if (", "return a"));
		assertEquals(
				86,
				widest(TestResources.loadCaseSlice(
						"prefermathmethod", "if_abs_fold_wider_than_every_line"
				).fixedLines())
		);
	}

	@Test
	public void preferMathMethodFixesATernaryFoldPastTheLimit() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("prefermathmethod", "ternary_fold_wider_than_every_spanned_line")
		);
		assertFixedAsAtTheDefault(PreferMathMethodCheck.class, new PreferMathMethodFixer(), lines);
		assertEquals(76, widestBetween(lines, "return ", ": beta)"));
		assertEquals(
				105,
				widest(TestResources.loadCaseSlice(
						"prefermathmethod", "ternary_fold_wider_than_every_spanned_line"
				).fixedLines())
		);
	}

	@Test
	public void preferStaticImportFixesPastTheLimit() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("preferstaticimport", "comments_grow_single_line_to_budget")
		);
		assertFixedAsAtTheDefault(
				PreferStaticImportCheck.class, new PreferStaticImportFixer(), lines, "minSdk", "2147483647"
		);
		assertEquals(
				120,
				widest(TestResources.loadCaseSlice(
						"preferstaticimport", "comments_grow_single_line_to_budget"
				).fixedLines())
		);
	}

	@Test
	public void redundantAnnotationSyntaxFixesAnEmptyParensFoldPastTheLimit() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("redundantannotationsyntax", "empty_parens_fold_wider_than_every_line")
		);
		assertFixedAsAtTheDefault(RedundantAnnotationSyntaxCheck.class, new RedundantAnnotationSyntaxFixer(), lines);
		assertEquals(78, widestBetween(lines, "@B(", ") int field;"));
		assertEquals(
				88,
				widest(TestResources.loadCaseSlice(
						"redundantannotationsyntax", "empty_parens_fold_wider_than_every_line"
				).fixedLines())
		);
	}

	@Test
	public void redundantAnnotationSyntaxFoldsAnAnnotationItShortens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("redundantannotationsyntax", "multi_line_explicit_value_padded_equals")
		);
		final var attempt =
				fixAtTheLimit(RedundantAnnotationSyntaxCheck.class, new RedundantAnnotationSyntaxFixer(), lines);
		final var expected = TestResources.loadCaseSlice(
				"redundantannotationsyntax", "multi_line_explicit_value_padded_equals"
		).fixedLines();
		assertEquals(expected, fixed(lines, attempt));
		assertEquals(88, widest(expected));
	}

	@Test
	public void redundantAnnotationSyntaxKeepsTheLinesOfAFoldItWidens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("redundantannotationsyntax", "multi_line_explicit_value_width_at_limit")
		);
		final var attempt =
				fixAtTheLimit(RedundantAnnotationSyntaxCheck.class, new RedundantAnnotationSyntaxFixer(), lines);
		final var expected = new ArrayList<String>();
		for (var line : lines)
			expected.add(line.replace("value = ", ""));
		assertEquals(expected, fixed(lines, attempt));
	}

	@Test
	public void redundantAnnotationSyntaxKeepsTheLinesOfASplitFoldItWidens() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice(
						"redundantannotationsyntax", "multi_line_explicit_value_key_and_value_split_collapse_widens"
				)
		);
		final var attempt =
				fixAtTheLimit(RedundantAnnotationSyntaxCheck.class, new RedundantAnnotationSyntaxFixer(), lines);
		final var expected = new ArrayList<String>();
		for (var line : lines)
			expected.add(line.replace("(value =", "("));
		assertEquals(expected, fixed(lines, attempt));
		assertFixedAsAtTheDefault(RedundantAnnotationSyntaxCheck.class, new RedundantAnnotationSyntaxFixer(), lines);
	}

	@Test
	public void redundantArrayCreationFixesAnEmptyInitializerPastTheLimit() throws Exception {
		final var lines = new ArrayList<>(
				FixerTestUtil.strippedSlice("redundantarraycreation", "empty_array_fold_at_line_budget")
		);
		assertFixedAsAtTheDefault(RedundantArrayCreationCheck.class, new RedundantArrayCreationFixer(), lines);
	}

	@Test
	public void redundantArrayCreationFixesPastTheLimit() throws Exception {
		final var lines =
				new ArrayList<>(FixerTestUtil.strippedSlice("redundantarraycreation", "multiline_fold_at_line_budget"));
		assertFixedAsAtTheDefault(RedundantArrayCreationCheck.class, new RedundantArrayCreationFixer(), lines);
		assertEquals(
				120,
				widest(TestResources.loadCaseSlice(
						"redundantarraycreation", "multiline_fold_at_line_budget"
				).fixedLines())
		);
	}
}