package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiRule;
import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiTarget;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.LineLength;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Direct tests for {@link PreferSpecificApiCheck#locateAt}, the seam the fixer dispatches on.
 *
 * <p>Two things are only testable here. The locator deliberately drops the check's refusal gates,
 * so the inputs where it answers while the check stays silent have no violation to drive them
 * through any other layer. And the imaginary {@code EXPR}/{@code ELIST} nodes that borrow a reported position are
 * invisible to a fixture-driven test, because the check never logs on them.
 */
public class PreferSpecificApiLocatorTest {
	private static final List<String> ASSERTION_METHODS =
			List.of("assertEquals", "assertNotEquals", "assertNotSame", "assertSame");
	private static final String FIXTURE = "preferspecificapi/InputLocatorPositions.java";
	private static final String JUNIT5_CORPUS = "preferspecificapi/cases.junit5.in.java";
	private static final String TOPIC = "preferspecificapi";

	/** Every minSdk the topic's {@code ENTRIES} rows register, so every gated rule is reached. */
	private static final String[] MIN_SDKS = {"23", "24", "29", "30", "31", "32", "33", "34", "35"};

	/** The 0-based line of the single statement in the fixture method named {@code method}. */
	@CheckReturnValue
	private static int bodyLineOf(@Nonnull String method) throws Exception {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(parseFixture());
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.METHOD_DEF) {
				final var ident = node.findFirstToken(TokenTypes.IDENT);
				final var body = node.findFirstToken(TokenTypes.SLIST);
				if (ident != null && body != null && method.equals(ident.getText()))
					return body.getFirstChild().getLineNo() - 1;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		throw new IllegalArgumentException("no method named " + method + " in " + FIXTURE);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> caseNamesIn(@Nonnull List<String> files) throws Exception {
		final var caseNames = new ArrayList<String>();
		for (var file : files) {
			caseNames.addAll(
					TestResources.caseNamesIn(
							Files.readAllLines(Path.of(resource(file).toURI()), StandardCharsets.UTF_8)
					)
			);
		}
		return caseNames;
	}

	/** An AST column counts code points, so a char index into a line carrying a supplementary character must be converted. */
	@CheckReturnValue
	private static int codePointColumnOf(@Nonnull String line, int charIndex) {
		return line.codePointCount(0, charIndex);
	}

	/** The char index of {@code needle}, which on a line carrying a supplementary character is not its code-point column. */
	@CheckReturnValue
	private static int columnOf(@Nonnull String line, @Nonnull String needle) {
		final var index = line.indexOf(needle);
		if (index < 0)
			throw new IllegalArgumentException("no [" + needle + "] in [" + line + "]");
		return index;
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> corpusCaseNames() throws Exception {
		final var files = new ArrayList<>(corpusFiles("in"));
		files.add(JUNIT5_CORPUS);
		return caseNamesIn(files);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> corpusFiles(@Nonnull String kind) throws Exception {
		return TestResources.fixtureGroup(TOPIC, "cases", kind).stream().map(name -> TOPIC + "/" + name).toList();
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> fixtureLines() throws Exception {
		return Files.readAllLines(Path.of(resource(FIXTURE).toURI()), StandardCharsets.UTF_8);
	}

	@CheckReturnValue
	@Nullable
	private static ApiTarget locateCall(@Nonnull String method, @Nonnull String called) throws Exception {
		final var line = bodyLineOf(method);
		final var text = fixtureLines().get(line);
		return PreferSpecificApiCheck.locateAt(parseFixture(), line, lparenOf(text, called), Set.of());
	}

	@CheckReturnValue
	@Nullable
	private static ApiTarget locateOperator(@Nonnull String method, @Nonnull String operator) throws Exception {
		final var line = bodyLineOf(method);
		final var text = fixtureLines().get(line);
		return PreferSpecificApiCheck.locateAt(
				parseFixture(), line, codePointColumnOf(text, columnOf(text, operator)), Set.of()
		);
	}

	/**
	 * The column a {@code METHOD_CALL} for {@code called} reports at, which is its <em>opening
	 * paren</em> and not the start of the name.
	 */
	@CheckReturnValue
	private static int lparenOf(@Nonnull String line, @Nonnull String called) {
		return codePointColumnOf(line, columnOf(line, called + "(") + called.length());
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseFixture() throws Exception {
		final var file = new File(resource(FIXTURE).toURI());
		return JavaParser.parseFileText(
				new FileText(file, StandardCharsets.UTF_8.name()), JavaParser.Options.WITHOUT_COMMENTS
		);
	}

	@CheckReturnValue
	@Nonnull
	private static URL resource(@Nonnull String path) {
		return requireNonNull(
				PreferSpecificApiLocatorTest.class.getResource("/com/etk2000/checkstyle/inputs/" + path),
				"Test input file not found: " + path
		);
	}

	/** Counts the assertion calls under {@code root}, adding each one the locator still answers for to {@code answered}. */
	private static int sweepUnreportedAssertions(
			@Nonnull String label, @Nonnull DetailAST root, @Nonnull List<String> answered
	) {
		var calls = 0;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.METHOD_CALL && ASSERTION_METHODS.contains(AstQuery.getMethodName(node))) {
				++calls;
				if (PreferSpecificApiCheck.locateAt(root, node.getLineNo() - 1, node.getColumnNo(), Set.of()) != null)
					answered.add(label + " line " + node.getLineNo());
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return calls;
	}

	/** Mirrors {@code CheckstyleFixAction.tabColumnToCodePointColumn}. */
	@CheckReturnValue
	private static int tabColumnToCodePointColumn(@Nonnull String line, int tabExpandedColumn) {
		var visualColumn = 0;
		for (var i = 0; i < line.length(); ++i) {
			if (visualColumn >= tabExpandedColumn)
				return i;
			if (line.charAt(i) == '\t')
				visualColumn += LineLength.TAB_WIDTH - (visualColumn % LineLength.TAB_WIDTH);
			else
				++visualColumn;
		}
		return line.length();
	}

	@CheckReturnValue
	private static boolean violatesAt(@Nonnull String method, @Nonnull String minSdk) throws Exception {
		final var line = bodyLineOf(method) + 1;
		for (var event : BaseCheckTest.runCheck(PreferSpecificApiCheck.class, FIXTURE, "minSdk", minSdk)) {
			if (event.getLine() == line)
				return true;
		}
		return false;
	}

	@Test
	public void aCommentInsideTheCallDoesNotMoveTheReportedPosition() throws Exception {
		final var target = locateCall("commentInsideChain", "count");
		assertNotNull(target);
		assertEquals(ApiRule.STREAM_COUNT, target.rule());
	}

	/**
	 * {@code ELIST} borrows the {@code ==} column here and, unlike a one-child {@code EXPR}, has
	 * two children, so a classifier reading {@code left}/{@code right} off it would see
	 * {@code EXPR} and {@code COMMA} rather than short-circuiting on a null right operand.
	 */
	@Test
	public void anElistBorrowingTheOperatorColumnDoesNotDisplaceTheComparison() throws Exception {
		final var target = locateOperator("elistBorrowsOperatorColumn", "==");
		assertNotNull(target);
		assertEquals(ApiRule.SIZE_IS_EMPTY, target.rule());
		assertEquals(TokenTypes.EQUAL, target.node().getType());
	}

	@Test
	public void anExprBorrowingTheLparenColumnDoesNotDisplaceTheCall() throws Exception {
		final var target = locateCall("exprBorrowsLparenColumn", "get");
		assertNotNull(target);
		assertEquals(ApiRule.GET_FIRST, target.rule());
		assertEquals(TokenTypes.METHOD_CALL, target.node().getType());
	}

	@Test
	public void anExprBorrowingTheOperatorColumnDoesNotDisplaceTheComparison() throws Exception {
		final var target = locateOperator("exprBorrowsOperatorColumn", "==");
		assertNotNull(target);
		assertEquals(ApiRule.SIZE_IS_EMPTY, target.rule());
		assertEquals(TokenTypes.EQUAL, target.node().getType());
	}

	@Test
	public void aPositionNoNodeStartsAtResolvesToNothing() throws Exception {
		final var line = bodyLineOf("getZero");
		final var text = fixtureLines().get(line);
		final var inside = codePointColumnOf(text, columnOf(text, "al.get") + 1);
		assertNull(PreferSpecificApiCheck.locateAt(parseFixture(), line, inside, Set.of()));
	}

	/**
	 * Any reported position the locator cannot resolve is a fix that silently stops happening.
	 * Each slice runs on its own, with only its own imports: in one file every slice's imports
	 * meet, and one static on-demand import of a class that cannot be read, which may bring in a
	 * field named like a JDK class, would silence every class-receiver rule of the file. The count
	 * leaves the assertion rule out, which {@link #locatorResolvesEveryAssertionTheCheckReports}
	 * counts instead.
	 */
	@Test
	public void everyReportedPositionInTheCorpusResolvesToARule() throws Exception {
		final var seen = EnumSet.noneOf(ApiRule.class);
		final var misses = new ArrayList<String>();
		var located = 0;
		for (var caseName : caseNamesIn(corpusFiles("in"))) {
			final var lines =
					TestResources.translateDirectives(TestResources.loadCaseSlice(TOPIC, caseName).inputLines());
			final var source = String.join("\n", lines);
			final var root = JavaParser.parseFileText(
					new FileText(new File(caseName + ".java"), lines), JavaParser.Options.WITHOUT_COMMENTS
			);
			for (var minSdk : MIN_SDKS) {
				for (var event : BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source, "minSdk", minSdk)) {
					final var text = lines.get(event.getLine() - 1);
					final var target = PreferSpecificApiCheck.locateAt(
							root, event.getLine() - 1, tabColumnToCodePointColumn(text, event.getColumn() - 1), Set.of()
					);
					if (target == null)
						misses.add(caseName + " minSdk " + minSdk + " line " + event.getLine() + ": " + text.strip());
					else {
						seen.add(target.rule());
						if (target.rule() != ApiRule.ASSERT)
							++located;
					}
				}
			}
		}

		assertEquals(List.of(), misses, "reported positions the locator could not resolve");
		assertEquals(
				EnumSet.allOf(ApiRule.class),
				seen,
				"rules the corpus never drives, which would leave a dispatch arm unreachable"
		);
		assertEquals(
				3828,
				located,
				"reported positions of every rule but the assertion one resolved; update when the corpus grows"
		);
	}

	@Test
	public void getSizeMinusOneIsLastAndGetZeroIsFirst() throws Exception {
		final var first = locateCall("getZero", "get");
		final var last = locateCall("getSizeMinusOne", "get");
		assertNotNull(first);
		assertNotNull(last);
		assertEquals(ApiRule.GET_FIRST, first.rule());
		assertEquals(ApiRule.GET_LAST, last.rule());
	}

	@Test
	public void indexOfSingleCharAndItsComparisonAreDistinctRulesOnOneLine() throws Exception {
		final var call = locateCall("indexOfSingleCharComparison", "indexOf");
		final var comparison = locateOperator("indexOfSingleCharComparison", "!=");
		assertNotNull(call);
		assertNotNull(comparison);
		assertEquals(ApiRule.INDEX_OF_CHAR, call.rule());
		assertEquals(ApiRule.INDEX_OF_CONTAINS, comparison.rule());
	}

	/**
	 * The check never visits a field initializer, so this is a position it cannot report. The
	 * locator answering anyway is deliberate and harmless, because nothing dispatches the fixer here.
	 */
	@Test
	public void locatorAnswersOutsideEveryScopeTokenTheCheckVisits() throws Exception {
		final var lines = fixtureLines();
		var line = -1;
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains("fieldInitializer ="))
				line = i;
		}
		assertNotEquals(-1, line, "the fixture must still declare the initialized field");

		final var target = PreferSpecificApiCheck.locateAt(
				parseFixture(), line, lparenOf(lines.get(line), "emptyList"), Set.of()
		);
		assertNotNull(target);
		assertEquals(ApiRule.COLLECTIONS_FACTORY, target.rule());
		for (var event : BaseCheckTest.runCheck(PreferSpecificApiCheck.class, FIXTURE, "minSdk", "35"))
			assertNotEquals(line + 1, event.getLine(), "the check must not report a field initializer");
	}

	@Test
	public void locatorIgnoresTheMinSdkGate() throws Exception {
		final var target = locateCall("getZero", "get");
		assertNotNull(target);
		assertEquals(ApiRule.GET_FIRST, target.rule());
		assertFalse(violatesAt("getZero", "34"), "getFirst is gated off below 35");
		assertTrue(violatesAt("getZero", "35"), "and the gate is what silences it, not the shape");
	}

	@Test
	public void locatorIgnoresTheScopeWideOtherIndicesGate() throws Exception {
		final var target = locateCall("otherIndicesSuppressed", "get");
		assertNotNull(target);
		assertEquals(ApiRule.GET_FIRST, target.rule());
		assertFalse(violatesAt("otherIndicesSuppressed", "35"), "the sibling get(2) suppresses the check");
	}

	/**
	 * Every call in an {@code assert_not_reported_*} slice or in the clean corpus must resolve to
	 * nothing, or a stale buffer would let the fixer apply the very rewrite the check refused.
	 */
	@Test
	public void locatorRefusesEveryAssertionTheCheckLeavesUnreported() throws Exception {
		final var answered = new ArrayList<String>();
		var calls = 0;
		for (var caseName : corpusCaseNames()) {
			if (!caseName.startsWith("assert_not_reported_"))
				continue;
			final var lines =
					TestResources.translateDirectives(TestResources.loadCaseSlice(TOPIC, caseName).inputLines());
			final var root = JavaParser.parseFileText(
					new FileText(new File(caseName + ".java"), lines),
					JavaParser.Options.WITHOUT_COMMENTS
			);
			calls += sweepUnreportedAssertions(caseName, root, answered);
		}
		for (var cleanFile : corpusFiles("clean")) {
			final var clean = JavaParser.parseFileText(
					new FileText(
							new File(cleanFile),
							Files.readAllLines(Path.of(resource(cleanFile).toURI()), StandardCharsets.UTF_8)
					),
					JavaParser.Options.WITHOUT_COMMENTS
			);
			calls += sweepUnreportedAssertions(cleanFile, clean, answered);
		}

		assertEquals(List.of(), answered, "unreported assertions the locator still answers for");
		assertEquals(
				105,
				calls,
				"assertion calls across the not-reported slices and the clean corpus; update when they change"
		);
	}

	/**
	 * Every assertion the check reports in an {@code assert_*} slice must resolve to the assertion
	 * rule. The whole-file corpus cannot carry this: its slices' imports all land in one file, where
	 * a static wildcard of each JUnit class leaves most unqualified assertions without a holder.
	 */
	@Test
	public void locatorResolvesEveryAssertionTheCheckReports() throws Exception {
		final var misses = new ArrayList<String>();
		var located = 0;
		for (var caseName : corpusCaseNames()) {
			if (!caseName.startsWith("assert_") || caseName.startsWith("assert_not_reported_"))
				continue;
			final var lines =
					TestResources.translateDirectives(TestResources.loadCaseSlice(TOPIC, caseName).inputLines());
			final var root = JavaParser.parseFileText(
					new FileText(new File(caseName + ".java"), lines),
					JavaParser.Options.WITHOUT_COMMENTS
			);
			for (var event : BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, String.join("\n", lines))) {
				final var text = lines.get(event.getLine() - 1);
				final var target = PreferSpecificApiCheck.locateAt(
						root, event.getLine() - 1, tabColumnToCodePointColumn(text, event.getColumn() - 1), Set.of()
				);
				if (target == null || target.rule() != ApiRule.ASSERT)
					misses.add(caseName + " line " + event.getLine() + ": " + (target == null ? null : target.rule()));
				else
					++located;
			}
		}

		assertEquals(List.of(), misses, "reported assertions the locator did not resolve to the assertion rule");
		assertEquals(165, located, "reported assertions resolved; update when the slices change");
	}

	@Test
	public void removeSizeMinusOneIsLastAndRemoveZeroIsFirst() throws Exception {
		final var first = locateCall("removeZero", "remove");
		final var last = locateCall("removeSizeMinusOne", "remove");
		assertNotNull(first);
		assertNotNull(last);
		assertEquals(ApiRule.REMOVE_FIRST, first.rule());
		assertEquals(ApiRule.REMOVE_LAST, last.rule());
	}

	@Test
	public void stringFormatSplitsOnArgumentCount() throws Exception {
		final var strip = locateCall("stringFormatOneArgument", "format");
		final var formatted = locateCall("stringFormatTwoArguments", "format");
		assertNotNull(strip);
		assertNotNull(formatted);
		assertEquals(ApiRule.STRING_FORMAT_STRIP, strip.rule());
		assertEquals(ApiRule.STRING_FORMAT_FORMATTED, formatted.rule());
	}

	@Test
	public void stripLengthIsBlankTrimLengthAndPlainLengthAreIsEmpty() throws Exception {
		final var stripped = locateOperator("stripLengthComparison", "==");
		final var trimmed = locateOperator("trimLengthComparison", "==");
		final var plain = locateOperator("plainLengthComparison", "==");
		assertNotNull(stripped);
		assertNotNull(trimmed);
		assertNotNull(plain);
		assertEquals(ApiRule.STRIP_LENGTH_IS_BLANK, stripped.rule());
		assertEquals(ApiRule.SIZE_IS_EMPTY, trimmed.rule());
		assertEquals(ApiRule.SIZE_IS_EMPTY, plain.rule());
	}

	@Test
	public void supplementaryCharacterMakesTheCharIndexMissAndTheCodePointColumnHit() throws Exception {
		final var line = bodyLineOf("supplementaryBeforeGetZero");
		final var text = fixtureLines().get(line);
		final var charIndex = columnOf(text, "get(") + "get".length();
		final var codePointColumn = codePointColumnOf(text, charIndex);
		final var root = parseFixture();

		assertNotEquals(charIndex, codePointColumn, "the fixture line must carry a supplementary character");
		final var hit = PreferSpecificApiCheck.locateAt(root, line, codePointColumn, Set.of());
		assertNotNull(hit);
		assertEquals(ApiRule.GET_FIRST, hit.rule());
		assertNull(PreferSpecificApiCheck.locateAt(root, line, charIndex, Set.of()));
	}

	@Test
	public void trimIsEmptyCarriesNoRule() throws Exception {
		assertNull(locateCall("trimIsEmpty", "isEmpty"));
	}

	@Test
	public void unmodifiableListCollapsesAnAsListAndCopiesAFactory() throws Exception {
		final var collapse = locateCall("unmodifiableOfAsList", "unmodifiableList");
		final var copy = locateCall("unmodifiableOfFactory", "unmodifiableList");
		assertNotNull(collapse);
		assertNotNull(copy);
		assertEquals(ApiRule.UNMODIFIABLE_AS_LIST, collapse.rule());
		assertEquals("List.of", collapse.replacement());
		assertEquals(ApiRule.COLLECTIONS_COPY_OF, copy.rule());
		assertEquals("List.copyOf", copy.replacement());
	}
}