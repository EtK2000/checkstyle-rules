package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ast.AstTestSupport.answeredFromIndex;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Cross-checks between {@link BraceOwnLineCheck} and the checks sharing its brace positions.
 */
public class BraceOwnLineCheckTest {
	private static final List<String> CONTROL_FLOW_ELSE_IF_ALLMAN_CASES = List.of(
			"else_if_split_cuddled_comment_header_opens_block_comment",
			"else_if_split_inner_allman"
	);
	private static final List<String> CONTROL_FLOW_FALLBACK_CASES = List.of(
			"brace_on_own_line_do_body_on_brace_line",
			"brace_on_own_line_do_comment_on_brace_line",
			"brace_on_own_line_do_with_comment_on_do_and_body",
			"brace_on_own_line_do_with_comment_on_do_and_brace",
			"brace_on_own_line_if_body_on_brace_line",
			"brace_on_own_line_if_close_brace_after_text_block",
			"brace_on_own_line_if_close_brace_cuddled_after_do_while",
			"brace_on_own_line_if_hidden_code_after_body",
			"brace_on_own_line_if_hidden_code_after_brace",
			"brace_on_own_line_multiline_header_close_brace_cuddled"
	);
	// split so NoInlineJavaSourceTest does not read the marker as inline fixture source
	private static final String VIOLATION_MARKER = "// " + "violation:";

	/**
	 * Asserts {@code release} drops this thread's position-index registration. A control tree is
	 * registered and probed first, so a probe that cannot see a hand-built tree's registration at
	 * all fails here instead of passing the real assertion vacuously.
	 */
	private static void assertReleasesThePositionIndex(@Nonnull Consumer<BraceOwnLineCheck> release) {
		final var control = syntheticLeaf();
		AstQuery.indexPositions(control.getParent());
		assertTrue(answeredFromIndex(control.getParent(), control));
		final var leaf = syntheticLeaf();
		AstQuery.indexPositions(leaf.getParent());
		release.accept(new BraceOwnLineCheck());
		assertFalse(answeredFromIndex(leaf.getParent(), leaf));
	}

	@CheckReturnValue
	@Nonnull
	private static Set<Integer> firedLines(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			@Nonnull String path
	) throws Exception {
		final var lines = new TreeSet<Integer>();
		for (var event : BaseCheckTest.runCheck(checkClass, path))
			lines.add(event.getLine());
		return lines;
	}

	/**
	 * {@link #firedLines} with each case of {@code path} checked alone, its lines keeping their
	 * numbers, as a case whose escapes hide code changes what is reported anywhere in its file.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<Integer> firedLinesPerCase(
			@Nonnull Class<? extends AbstractCheck> checkClass,
			@Nonnull String path
	) throws Exception {
		final var lines = resourceLines(path);
		final var fired = new TreeSet<Integer>();
		for (var name : TestResources.caseNamesIn(lines)) {
			final var start = lines.indexOf("// === case: " + name + " ===");
			final var end = start + lines.subList(start, lines.size()).indexOf("// === end ===");
			final var content = "\n".repeat(start) + String.join("\n", lines.subList(start, end));
			for (var event : BaseCheckTest.runCheckInline(checkClass, content))
				fired.add(event.getLine());
		}
		return fired;
	}

	@CheckReturnValue
	@Nonnull
	private static String[] fixturesOf(@Nonnull String... topics) throws Exception {
		final var fixtures = new ArrayList<String>();
		for (var topic : topics)
			fixtures.addAll(TestResources.topicFixtures(topic));
		return fixtures.toArray(String[]::new);
	}

	/**
	 * The 1-based line of the first violation marker in each named case of {@code path}.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<Integer> markerLines(@Nonnull String path, @Nonnull List<String> caseNames) throws Exception {
		final var lines = resourceLines(path);
		final var markers = new TreeSet<Integer>();
		for (var name : caseNames) {
			var i = lines.indexOf("// === case: " + name + " ===");
			if (i < 0)
				throw new IllegalArgumentException("no case " + name + " in " + path);
			while (!lines.get(i).contains(VIOLATION_MARKER))
				++i;
			markers.add(i + 1);
		}
		return markers;
	}

	/**
	 * The 1-based line of each header inside the named method of {@code path} that an own-line brace
	 * follows, past any comment lines between the two.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<Integer> ownLineBraceHeaders(@Nonnull String path, @Nonnull String method) throws Exception {
		final var lines = resourceLines(path);
		final var headers = new TreeSet<Integer>();
		var i = 0;
		while (!lines.get(i).contains(" " + method + "("))
			++i;
		for (++i; !lines.get(i).equals("\t}"); ++i) {
			if (!lines.get(i + 1).strip().startsWith("{"))
				continue;
			var header = i;
			while (lines.get(header).strip().startsWith("//"))
				--header;
			headers.add(header + 1);
		}
		return headers;
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> resourceLines(@Nonnull String path) throws Exception {
		final var url =
				requireNonNull(BraceOwnLineCheckTest.class.getResource("/com/etk2000/checkstyle/inputs/" + path));
		return Files.readAllLines(Path.of(url.toURI()));
	}

	@Nonnull
	private static DetailAstImpl syntheticLeaf() {
		final var top = new DetailAstImpl();
		top.setColumnNo(0);
		top.setLineNo(1);
		final var leaf = new DetailAstImpl();
		leaf.setColumnNo(5);
		leaf.setLineNo(1);
		top.addChild(leaf);
		return leaf;
	}

	@Test
	public void testBeginTreeDropsABufferFinishTreeNeverCleared() throws Exception {
		final var check = new BraceOwnLineCheck();
		final var lines = BraceOwnLineCheck.class.getDeclaredField("lines");
		lines.setAccessible(true);
		lines.set(check, List.of("left over from the previous file"));
		check.beginTree(new DetailAstImpl());
		assertNull(lines.get(check));
	}

	@Test
	public void testBeginTreeDropsAPositionIndexFinishTreeNeverReleased() {
		assertReleasesThePositionIndex(check -> check.beginTree(new DetailAstImpl()));
	}

	@Test
	public void testBraceOwnLineFiresOnlyOnControlFlowBracesAllmanCleanSnippets() throws Exception {
		final var path = "controlflowbraces/cases.part-misc.clean.java";
		final var expected = new TreeSet<Integer>();
		expected.addAll(ownLineBraceHeaders(path, "blockWithStatementOnBraceLine"));
		expected.addAll(ownLineBraceHeaders(path, "bracedBodyWithOwnMultiLineBraces"));
		expected.addAll(ownLineBraceHeaders(path, "bracedDeclarationBody"));
		assertEquals(3, expected.size());
		assertEquals(expected, firedLines(BraceOwnLineCheck.class, path));
	}

	/**
	 * The two else-if slices whose inner {@code if} has an own-line brace, reported at that {@code if},
	 * the line after the {@code else} the slice's marker is on.
	 */
	@Test
	public void testBraceOwnLineFiresOnlyOnControlFlowBracesElseIfAllmanSlices() throws Exception {
		final var path = "controlflowbraces/cases.part-else.in.java";
		final var expected = new TreeSet<Integer>();
		for (var elseLine : markerLines(path, CONTROL_FLOW_ELSE_IF_ALLMAN_CASES))
			expected.add(elseLine + 1);
		assertEquals(expected, firedLines(BraceOwnLineCheck.class, path));
	}

	@Test
	public void testBraceOwnLineFiresOnlyOnControlFlowBracesFallbackSlices() throws Exception {
		final var path = "controlflowbraces/cases.part-misc.in.java";
		assertEquals(markerLines(path, CONTROL_FLOW_FALLBACK_CASES), firedLinesPerCase(BraceOwnLineCheck.class, path));
	}

	@Test
	public void testBraceOwnLineResourcesProduceNoMultilineCallFormatting() throws Exception {
		BaseCheckTest.assertNoViolations(MultilineCallFormattingCheck.class, fixturesOf("braceownline"));
	}

	@Test
	public void testBraceOwnLineResourcesProduceNoNoCaseBraces() throws Exception {
		BaseCheckTest.assertNoViolations(NoCaseBracesCheck.class, fixturesOf("braceownline"));
	}

	@Test
	public void testBraceOwnLineResourcesProduceNoRecordFormatting() throws Exception {
		BaseCheckTest.assertNoViolations(RecordFormattingCheck.class, fixturesOf("braceownline"));
	}

	@Test
	public void testControlFlowBracesFiresOnlyOnBraceOwnLineFallbackSlices() throws Exception {
		final var path = "braceownline/cases.part-fallback.in.java";
		final var fallbackCases = resourceLines(path).stream()
				.filter(line -> line.startsWith("// === case: fallback_"))
				.map(line -> line.substring("// === case: ".length(), line.length() - " ===".length()))
				.toList();
		assertEquals(22, fallbackCases.size());
		// ControlFlowBraces stays quiet on a block whose unwrap would hand a following else to an if inside it,
		// and reports the outer if of nested_if_on_header_line, whose body spans lines
		final var unwrapReported = Stream.concat(
				fallbackCases.stream().filter(name -> !"fallback_else_rebind".equals(name)),
				Stream.of("nested_if_on_header_line")
		).toList();
		assertEquals(markerLines(path, unwrapReported), firedLines(ControlFlowBracesCheck.class, path));
		BaseCheckTest.assertNoViolations(
				ControlFlowBracesCheck.class,
				"braceownline/cases.part-header.in.java",
				"braceownline/cases.part-misc1.in.java",
				"braceownline/cases.part-misc2.in.java"
		);
	}

	@Test
	public void testControlFlowBracesFiresOnlyOnBraceOwnLineUnwrapWinsCleanMethods() throws Exception {
		final var path = "braceownline/cases.part-misc1.clean.java";
		final var expected = new TreeSet<Integer>();
		expected.addAll(ownLineBraceHeaders(path, "singleStatementCommentBeforeBraceUnwrapWins"));
		expected.addAll(ownLineBraceHeaders(path, "singleStatementCommentOnBraceLineUnwrapWins"));
		expected.addAll(ownLineBraceHeaders(path, "singleStatementDoUnwrapWins"));
		expected.addAll(ownLineBraceHeaders(path, "singleStatementHarmlessEscapeUnwrapWins"));
		final var lines = resourceLines(path);
		// a `{` behind a comment on its line is not one ownLineBraceHeaders finds
		var commentedBrace = 0;
		while (!lines.get(commentedBrace).contains("/* note */"))
			++commentedBrace;
		expected.add(commentedBrace);
		// reported at the `if`, the line after the declaration, not where its header ends
		var declaration = 0;
		while (!lines.get(declaration).contains(" singleStatementMultilineHeaderUnwrapWins("))
			++declaration;
		expected.add(declaration + 2);
		expected.addAll(ownLineBraceHeaders(path, "singleStatementUnwrapWins"));
		assertEquals(expected, firedLines(ControlFlowBracesCheck.class, path));
	}

	@Test
	public void testControlFlowBracesMultilineHeaderResourcesProduceNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(
				BraceOwnLineCheck.class,
				"controlflowbraces/cases.part-comment.in.java",
				"controlflowbraces/cases.part-comment.out.java",
				"controlflowbraces/cases.part-header.in.java",
				"controlflowbraces/cases.part-header.out.java"
		);
	}

	@Test
	public void testEmptyBodyAndEmptySwitchResourcesProduceNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(BraceOwnLineCheck.class, fixturesOf("emptybody", "emptyswitch"));
	}

	@Test
	public void testFinishTreeReleasesThePositionIndex() {
		assertReleasesThePositionIndex(check -> check.finishTree(new DetailAstImpl()));
	}

	/**
	 * The shorter file goes first, so a buffer kept past it would be indexed beyond its end at the
	 * second file's first unwrap site.
	 */
	@Test
	public void testLinesDoNotLeakBetweenFiles() throws Exception {
		final var expected = BaseCheckTest.runCheck(
				BraceOwnLineCheck.class, "braceownline/cases.part-misc1.clean.java"
		).size()
				+ BaseCheckTest.runCheck(BraceOwnLineCheck.class, "braceownline/cases.part-misc1.in.java").size();
		final var events = BaseCheckTest.runCheckOnFiles(
				BraceOwnLineCheck.class,
				"braceownline/cases.part-misc1.clean.java",
				"braceownline/cases.part-misc1.in.java"
		);
		assertEquals(expected, events.size());
	}

	@Test
	public void testMultilineCallFormattingResourcesProduceNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(BraceOwnLineCheck.class, fixturesOf("multilinecallformatting"));
	}

	@Test
	public void testNoCaseBracesResourcesProduceNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(BraceOwnLineCheck.class, fixturesOf("nocasebraces"));
	}

	@Test
	public void testNoHeaderBraceCorpusProducesNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(
				BraceOwnLineCheck.class,
				fixturesOf(
						"constructorassignmentorder",
						"fieldconsolidation",
						"jitinefficiency",
						"noenumtrailingsemicolon",
						"nounnecessarythis",
						"preferdowhile",
						"preferimport",
						"preferprefixincrement",
						"preferrecord",
						"preferspecificapi",
						"redundantarraycreation",
						"redundantnumericsuffix"
				)
		);
	}

	@Test
	public void testRecordFormattingResourcesProduceNoBraceOwnLine() throws Exception {
		BaseCheckTest.assertNoViolations(BraceOwnLineCheck.class, fixturesOf("recordformatting"));
	}
}