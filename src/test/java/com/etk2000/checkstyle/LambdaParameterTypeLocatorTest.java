package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.gradle.fix.LineLength.DEFAULT_MAX_LINE_LENGTH;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.LambdaParameterTypeCheck.LambdaParam;
import com.etk2000.checkstyle.LambdaParameterTypeCheck.LambdaParams;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Direct tests for {@link LambdaParameterTypeCheck#paramsAt} and {@link
 * LambdaParameterTypeCheck#collapsible}, the two seams the fixer dispatches on.
 *
 * <p>{@code paramsAt} takes its line 0-based, like every sibling locator. A wrong base is invisible
 * to the topic's slices wherever the off-by-one lands on no lambda at all, so the pair below
 * addresses two lambdas written at the same column on consecutive lines, where a wrong base answers
 * with the other one rather than with nothing.
 */
public class LambdaParameterTypeLocatorTest {
	private static final String FIXTURE = "lambdaparametertype/InputLocatorPositions.java";

	/** An AST column counts code points, so a char index into the line is converted. */
	@CheckReturnValue
	private static int columnOf(@Nonnull String line, @Nonnull String needle) {
		final var index = line.indexOf(needle);
		if (index < 0)
			throw new IllegalArgumentException("no [" + needle + "] in [" + line + "]");
		return line.codePointCount(0, index);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> fixtureLines() throws Exception {
		return Files.readAllLines(Path.of(resource().toURI()), StandardCharsets.UTF_8);
	}

	/**
	 * Whether {@code (alpha,} written after {@code padding} characters folds with its continuation
	 * {@code B beta) -> 0;}, which thirty leading tabs make 133 columns wide but only 43 characters
	 * long. The fold is {@code padding + 19} columns, so 114 lands exactly on the continuation's width.
	 */
	@CheckReturnValue
	private static boolean foldsOverATabIndentedContinuation(int padding) {
		final var lines = List.of("x".repeat(padding) + "(alpha,", "\t".repeat(30) + "B beta) -> 0;");
		final var params = new LambdaParams(
				new TextSpan(new TextPos(0, padding), new TextPos(1, lines.get(1).indexOf(" ->"))),
				List.of(new LambdaParam("alpha", null, false), new LambdaParam("beta", null, false)),
				false
		);
		return LambdaParameterTypeCheck.collapsible(lines, lines, params, DEFAULT_MAX_LINE_LENGTH);
	}

	/**
	 * Whether {@code (A alpha, // c...c} with {@code commentLength} c's, after ten characters, folds with
	 * {@code B beta) -> 0;}. The fold moves the comment to its end: {@code commentLength + 33} columns, so
	 * 87 lands exactly on the limit, while the first line is only {@code commentLength + 23} wide.
	 */
	@CheckReturnValue
	private static boolean foldsWithAMovedComment(int commentLength) {
		final var lines = List.of("x".repeat(10) + "(A alpha, // " + "c".repeat(commentLength), "B beta) -> 0;");
		final var params = new LambdaParams(
				new TextSpan(new TextPos(0, 10), new TextPos(1, lines.get(1).indexOf(" ->"))),
				List.of(new LambdaParam("alpha", null, false), new LambdaParam("beta", null, false)),
				false
		);
		return LambdaParameterTypeCheck.collapsible(
				lines, JavaLineScanner.maskAll(lines), params, DEFAULT_MAX_LINE_LENGTH
		);
	}

	/** The column the {@code LAMBDA} token itself carries on the 0-based {@code line}. */
	@CheckReturnValue
	private static int lambdaColumnOn(@Nonnull DetailAST root, int line) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.LAMBDA && node.getLineNo() == line + 1)
				return node.getColumnNo();
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		throw new IllegalArgumentException("no lambda on line " + line);
	}

	/** The first 0-based line of the fixture carrying {@code needle}. */
	@CheckReturnValue
	private static int lineWith(@Nonnull List<String> lines, @Nonnull String needle) {
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains(needle))
				return i;
		}
		throw new IllegalArgumentException("no [" + needle + "] in " + FIXTURE);
	}

	/**
	 * A one-parameter list named {@code alpha}, spanning {@code text} within the single-line buffer
	 * {@code line}. {@code annotated} picks the emitted form: {@code alpha} when false,
	 * {@code (var alpha)} when true, so one helper drives both a shortening and a widening fold.
	 */
	@CheckReturnValue
	@Nonnull
	private static LambdaParams listOn(@Nonnull String line, @Nonnull String text, boolean annotated) {
		final var start = line.indexOf(text);
		return new LambdaParams(
				new TextSpan(new TextPos(0, start), new TextPos(0, start + text.length())),
				List.of(new LambdaParam("alpha", null, false)),
				annotated
		);
	}

	/** The parameter list reported where {@code needle} begins, on the line {@code onLine} holds. */
	@CheckReturnValue
	@Nullable
	private static LambdaParams locate(@Nonnull String onLine, @Nonnull String needle) throws Exception {
		final var lines = fixtureLines();
		final var line = lineWith(lines, onLine);
		return LambdaParameterTypeCheck.paramsAt(
				parseFixture(), lines, line, columnOf(lines.get(line), needle)
		);
	}

	/** The real mask of {@code lines}, with the 0-based {@code line} replaced by {@code text}. */
	@CheckReturnValue
	@Nonnull
	private static List<String> maskWith(@Nonnull List<String> lines, int line, @Nonnull String text) {
		final var masked = new ArrayList<>(JavaLineScanner.maskAll(lines));
		masked.set(line, text);
		return masked;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseFixture() throws Exception {
		final var file = new File(resource().toURI());
		return JavaParser.parseFileText(
				new FileText(file, StandardCharsets.UTF_8.name()), JavaParser.Options.WITHOUT_COMMENTS
		);
	}

	@CheckReturnValue
	@Nonnull
	private static URL resource() {
		return requireNonNull(
				LambdaParameterTypeLocatorTest.class.getResource("/com/etk2000/checkstyle/inputs/" + FIXTURE),
				"Test input file not found: " + FIXTURE
		);
	}

	/**
	 * A two-parameter list spanning {@code (A alpha, B beta)} on the single-line {@code line}, built
	 * annotated so the rewrite emits {@code (var alpha, var beta)}: four characters wider than the
	 * text it replaces, which is what makes a fold able to cross the budget.
	 */
	@CheckReturnValue
	@Nonnull
	private static LambdaParams varListOn(@Nonnull String line) {
		final var start = line.indexOf("(A alpha");
		return new LambdaParams(
				new TextSpan(new TextPos(0, start), new TextPos(0, line.indexOf(" ->"))),
				List.of(new LambdaParam("alpha", null, false), new LambdaParam("beta", null, false)),
				true
		);
	}

	/**
	 * The widest line of the span is the continuation, and it is tab-indented, so its width is in
	 * expanded columns: a fold matching it exactly is accepted. Measuring the first line instead
	 * (121 columns) refuses, and so does counting the continuation's characters (43).
	 */
	@Test
	public void collapsibleAcceptsAFoldNoWiderThanATabIndentedWidestContinuation() {
		assertTrue(foldsOverATabIndentedContinuation(114));
	}

	@Test
	public void collapsibleAcceptsAFoldThatShortensAnAlreadyLongLine() {
		final var line = "x".repeat(DEFAULT_MAX_LINE_LENGTH) + "(String alpha);";
		final var params = listOn(line, "(String alpha)", false);
		assertTrue(LambdaParameterTypeCheck.collapsible(List.of(line), List.of(line), params, DEFAULT_MAX_LINE_LENGTH));
	}

	/** The boundary partner of the backwards span: the same list read forwards is accepted. */
	@Test
	public void collapsibleAcceptsAForwardSpan() {
		final var line = "f((A alpha, B beta) -> alpha);";
		assertTrue(
				LambdaParameterTypeCheck.collapsible(
						List.of(line), List.of(line), varListOn(line), DEFAULT_MAX_LINE_LENGTH
				)
		);
	}

	/**
	 * On the last line the mask is compared only up to the list's {@code )}, not to the line's end,
	 * so a mask line ending exactly there is enough.
	 */
	@Test
	public void collapsibleAcceptsALastLineMaskEndingAtTheSpanEnd() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String gamma,", "String gamma"));
		final var last = params.listSpan().end().line();
		final var masked = maskWith(lines, last, lines.get(last).substring(0, params.listSpan().end().index()));
		assertTrue(LambdaParameterTypeCheck.collapsible(lines, masked, params, DEFAULT_MAX_LINE_LENGTH));
	}

	/** The tight partner of the short mask list: one entry per line through the span's last is enough. */
	@Test
	public void collapsibleAcceptsAMaskListEndingAtTheLastLine() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String alpha,", "String alpha"));
		final var last = params.listSpan().end().line();
		assertTrue(LambdaParameterTypeCheck.collapsible(
				lines, JavaLineScanner.maskAll(lines).subList(0, last + 1), params, DEFAULT_MAX_LINE_LENGTH
		));
	}

	@Test
	public void collapsibleAcceptsAMultilineFoldWhoseMovedCommentEndsAtTheLimit() {
		assertTrue(foldsWithAMovedComment(87));
	}

	/** The boundary partner of the tab-expansion refusal: one tab less is 114 columns folding to 118. */
	@Test
	public void collapsibleAcceptsATabIndentedFoldWithinTheExpandedLimit() {
		final var line = "\t".repeat(21) + "f((A alpha, B beta) -> alpha);";
		assertTrue(
				LambdaParameterTypeCheck.collapsible(
						List.of(line), List.of(line), varListOn(line), DEFAULT_MAX_LINE_LENGTH
				)
		);
	}

	/** The boundary partner of the two mask refusals below: the real mask is accepted. */
	@Test
	public void collapsibleAcceptsTheRealMask() throws Exception {
		final var lines = fixtureLines();
		final var params = locate("(String alpha,", "String alpha");
		assertNotNull(params);
		assertTrue(
				LambdaParameterTypeCheck.collapsible(
						lines, JavaLineScanner.maskAll(lines), params, DEFAULT_MAX_LINE_LENGTH
				)
		);
	}

	/**
	 * Only the bounds check refuses this one: {@code collapsibleAcceptsAForwardSpan} accepts the same
	 * list read forwards, and a backwards single-line span substrings without throwing, so without
	 * the check the fold would be measured and accepted.
	 */
	@Test
	public void collapsibleRefusesABackwardsSpan() {
		final var line = "f((A alpha, B beta) -> alpha);";
		final var forward = varListOn(line).listSpan();
		final var params = new LambdaParams(
				new TextSpan(forward.end(), forward.start()),
				List.of(new LambdaParam("alpha", null, false), new LambdaParam("beta", null, false)),
				true
		);
		assertFalse(
				LambdaParameterTypeCheck.collapsible(List.of(line), List.of(line), params, DEFAULT_MAX_LINE_LENGTH)
		);
	}

	/** On the first line of a multi-line span the mask is compared to the line's end, not the span's. */
	@Test
	public void collapsibleRefusesAFirstLineMaskOneCharShort() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String alpha,", "String alpha"));
		final var first = params.listSpan().start().line();
		final var masked = maskWith(lines, first, lines.get(first).substring(0, lines.get(first).length() - 1));
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, masked, params, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void collapsibleRefusesAFoldOneColumnWiderThanATabIndentedWidestContinuation() {
		assertFalse(foldsOverATabIndentedContinuation(115));
	}

	@Test
	public void collapsibleRefusesAFoldThatWidensAnAlreadyLongLine() {
		final var line = "x".repeat(DEFAULT_MAX_LINE_LENGTH) + "(alpha);";
		final var params = listOn(line, "(alpha)", true);
		assertFalse(
				LambdaParameterTypeCheck.collapsible(List.of(line), List.of(line), params, DEFAULT_MAX_LINE_LENGTH)
		);
	}

	@Test
	public void collapsibleRefusesALastLineMaskOneCharShortOfTheSpanEnd() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String gamma,", "String gamma"));
		final var last = params.listSpan().end().line();
		final var masked = maskWith(lines, last, lines.get(last).substring(0, params.listSpan().end().index() - 1));
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, masked, params, DEFAULT_MAX_LINE_LENGTH));
	}

	/** An interior line is compared from its first char, not from the column the list opened at. */
	@Test
	public void collapsibleRefusesAMaskDifferingAtTheStartOfAnInteriorLine() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String gamma,", "String gamma"));
		final var interior = params.listSpan().start().line() + 1;
		final var masked = maskWith(lines, interior, " " + lines.get(interior).substring(1));
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, masked, params, DEFAULT_MAX_LINE_LENGTH));
	}

	@Test
	public void collapsibleRefusesAMaskListEndingJustBeforeTheLastLine() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String alpha,", "String alpha"));
		final var last = params.listSpan().end().line();
		assertFalse(LambdaParameterTypeCheck.collapsible(
				lines, JavaLineScanner.maskAll(lines).subList(0, last), params, DEFAULT_MAX_LINE_LENGTH
		));
	}

	@Test
	public void collapsibleRefusesAMultilineFoldWhoseMovedCommentCrossesTheLimit() {
		assertFalse(foldsWithAMovedComment(88));
	}

	/** An interior line is compared through its last char. */
	@Test
	public void collapsibleRefusesAnInteriorLineMaskOneCharShort() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String gamma,", "String gamma"));
		final var interior = params.listSpan().start().line() + 1;
		final var masked =
				maskWith(lines, interior, lines.get(interior).substring(0, lines.get(interior).length() - 1));
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, masked, params, DEFAULT_MAX_LINE_LENGTH));
	}

	/**
	 * {@code collapsible} indexes {@code masked} at positions derived from {@code lines}, so a mask
	 * whose lines are shorter must be refused rather than allowed to throw out of {@code visitToken}
	 * and fail the whole file. {@code JavaLineScanner.maskAll} is length-preserving and both real
	 * callers pass its output, so only a direct call reaches this.
	 */
	@Test
	public void collapsibleRefusesAShortLinedMask() throws Exception {
		final var lines = fixtureLines();
		final var params = locate("(String alpha,", "String alpha");
		assertNotNull(params);
		assertFalse(
				LambdaParameterTypeCheck.collapsible(
						lines, Collections.nCopies(lines.size(), ""), params, DEFAULT_MAX_LINE_LENGTH
				)
		);
	}

	@Test
	public void collapsibleRefusesAShortMaskList() throws Exception {
		final var lines = fixtureLines();
		final var params = locate("(String alpha,", "String alpha");
		assertNotNull(params);
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, List.of(), params, DEFAULT_MAX_LINE_LENGTH));
	}

	/**
	 * The fold is measured in tab-expanded columns, not characters. Twenty-two leading tabs are 22
	 * characters but 88 columns, so this line is a legal 118 columns and folds to 122. A gate
	 * counting characters instead sees 52 folding to 56 and accepts.
	 */
	@Test
	public void collapsibleRefusesATabIndentedFoldPastTheExpandedLimit() {
		final var line = "\t".repeat(22) + "f((A alpha, B beta) -> alpha);";
		assertFalse(
				LambdaParameterTypeCheck.collapsible(
						List.of(line), List.of(line), varListOn(line), DEFAULT_MAX_LINE_LENGTH
				)
		);
	}

	/**
	 * Passing the source as its own mask hides the comment from the mask comparison, so only the
	 * rewrite's refusal to slice {@code y}'s annotation span across it is left to refuse the list.
	 */
	@Test
	public void collapsibleRefusesWhenTheRewriteCannotSlice() throws Exception {
		final var lines = fixtureLines();
		final var params = requireNonNull(locate("(String x, // first", "String x"));
		assertFalse(LambdaParameterTypeCheck.collapsible(lines, lines, params, DEFAULT_MAX_LINE_LENGTH));
	}

	/** The half of the pair a base off by one would hand back for the other line's position. */
	@Test
	public void paramsAtAtTheNextLineFindsTheNextLambda() throws Exception {
		final var params = locate("(int beta)", "int beta");
		assertNotNull(params);
		assertEquals("beta", params.params().getFirst().name());
	}

	@Test
	public void paramsAtBelowTheFirstLambdaFindsNothing() throws Exception {
		final var lines = fixtureLines();
		final var alpha = lineWith(lines, "(int alpha)");
		assertNull(LambdaParameterTypeCheck.paramsAt(
				parseFixture(), lines, alpha - 1, columnOf(lines.get(alpha), "int alpha")
		));
	}

	/** The span still opens on the line the list opens on, not on the line reported. */
	@Test
	public void paramsAtOnAContinuationLine() throws Exception {
		final var lines = fixtureLines();
		final var opening = lineWith(lines, "(String alpha,");
		final var params = locate("String beta)", "String beta");
		assertNotNull(params);
		assertEquals(opening, params.listSpan().start().line());
	}

	@Test
	public void paramsAtOnANestedLambdaUsesTheColumn() throws Exception {
		assertEquals("outer", requireNonNull(locate("(int outer)", "int outer")).params().getFirst().name());
		assertEquals("inner", requireNonNull(locate("(int inner)", "int inner")).params().getFirst().name());
	}

	/** The arm matching the {@code LAMBDA} node itself, which the unnecessary-parens rule reports on. */
	@Test
	public void paramsAtOnTheLambdaTokenItself() throws Exception {
		final var lines = fixtureLines();
		final var root = parseFixture();
		final var line = lineWith(lines, "return (x) -> x;");
		final var params = LambdaParameterTypeCheck.paramsAt(root, lines, line, lambdaColumnOn(root, line));
		assertNotNull(params);
		assertEquals("x", params.params().getFirst().name());
	}

	@Test
	public void paramsAtPastTheLastLambdaFindsNothing() throws Exception {
		final var lines = fixtureLines();
		final var beta = lineWith(lines, "(int beta)");
		assertNull(LambdaParameterTypeCheck.paramsAt(
				parseFixture(), lines, beta + 1, columnOf(lines.get(beta), "int beta")
		));
	}

	/** The half a base off by one would miss, reported on a {@code PARAMETER_DEF}. */
	@Test
	public void paramsAtUsesZeroBasedLines() throws Exception {
		final var params = locate("(int alpha)", "int alpha");
		assertNotNull(params);
		assertEquals("alpha", params.params().getFirst().name());
	}

	@Test
	public void setMaxLineLengthAcceptsOne() {
		assertDoesNotThrow(() -> new LambdaParameterTypeCheck().setMaxLineLength(1));
	}

	@ParameterizedTest
	@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
	public void setMaxLineLengthRejectsANonPositiveValue(int maxLineLength) {
		final var check = new LambdaParameterTypeCheck();
		final var thrown = assertThrows(IllegalArgumentException.class, () -> check.setMaxLineLength(maxLineLength));
		assertEquals("maxLineLength must be positive, got " + maxLineLength, thrown.getMessage());
	}
}