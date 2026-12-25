package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AstSpanTest {
	private static final String FIXTURE = "astspan/InputAstSpan.java";

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> dottedNameSpanRows() {
		final var annotatedName = List.of("class T { java.util.@A List f; }");
		final var dotName = List.of("class T { java.util.List<String> f; }");
		final var wrappedName = List.of("class T { java.util.", "List f; }");
		return Stream.of(
				Arguments.of(
						"annotation on the last segment",
						annotatedName,
						annotatedName,
						new TextSpan(new TextPos(0, 10), new TextPos(0, 27))
				),
				Arguments.of("dot name", dotName, dotName, new TextSpan(new TextPos(0, 10), new TextPos(0, 24))),
				Arguments.of(
						"end at its line's end",
						dotName,
						List.of("class T { java.util.List"),
						new TextSpan(new TextPos(0, 10), new TextPos(0, 24))
				),
				Arguments.of("end line past the buffer", wrappedName, wrappedName.subList(0, 1), null),
				Arguments.of("end past its line's end", dotName, List.of("class T { java.util.Li"), null),
				Arguments.of(
						"ends on different lines",
						wrappedName,
						wrappedName,
						new TextSpan(new TextPos(0, 10), new TextPos(1, 4))
				),
				Arguments.of(
						"identifier name",
						List.of("class T { List f; }"),
						List.of("class T { List f; }"),
						new TextSpan(new TextPos(0, 10), new TextPos(0, 14))
				),
				Arguments.of("start column past its line's end", wrappedName, List.of("", "List f; }"), null),
				Arguments.of("start line past the buffer", dotName, List.of(), null),
				Arguments.of(
						"supplementary character before the name",
						List.of("class T { /*\uD840\uDC00*/ java.util.List f; }"),
						List.of("class T { /*\uD840\uDC00*/ java.util.List f; }"),
						new TextSpan(new TextPos(0, 17), new TextPos(0, 31))
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST fieldTypeName(@Nonnull List<String> source) throws Exception {
		final var root = JavaParser.parse(new FileContents(new FileText(new File("T.java"), source)));
		return requireNonNull(requireNonNull(firstOfType(root, TokenTypes.TYPE)).getFirstChild());
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST firstOfType(@Nonnull DetailAST from, int type) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(from);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == type)
				return node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	private static URL fixtureUrl() {
		return requireNonNull(
				AstSpanTest.class.getResource("/com/etk2000/checkstyle/inputs/" + FIXTURE),
				"Test input file not found: " + FIXTURE
		);
	}

	/** The body of the fixture method named {@code name}, so no test hard-codes a fixture line. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST methodBody(@Nonnull String name) throws Exception {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(parseFixture());
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.METHOD_DEF) {
				final var ident = node.findFirstToken(TokenTypes.IDENT);
				if (ident != null && name.equals(ident.getText()))
					return node;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		throw new AssertionError("fixture has no method named " + name);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseFixture() throws Exception {
		return JavaParser.parseFile(new File(fixtureUrl().toURI()), JavaParser.Options.WITHOUT_COMMENTS);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> sourceLines() throws Exception {
		return Files.readAllLines(new File(fixtureUrl().toURI()).toPath(), StandardCharsets.UTF_8);
	}

	@MethodSource("dottedNameSpanRows")
	@ParameterizedTest(name = "{0}")
	public void dottedNameSpan(
			@Nonnull String description,
			@Nonnull List<String> source,
			@Nonnull List<String> buffer,
			@Nullable TextSpan expected
	) throws Exception {
		assertEquals(expected, AstSpan.nameSpan(buffer, fieldTypeName(source)));
	}

	@Test
	public void extendedOverACommentAbsorbsItIntoTheSpan() {
		final var lines = List.of("return flag; // why");
		assertEquals(
				new TextPos(0, 19),
				AstSpan.extendedOverTrailingComment(lines, new TextPos(0, 0), new TextPos(0, 12)).end()
		);
	}

	/** Widening here would cut the comment in half and leave its continuation line as code. */
	@Test
	public void extendedOverAnOpenBlockCommentIsRefused() {
		final var lines = List.of("return flag; /* why", "continues */");
		final var end = new TextPos(0, 12);
		assertEquals(end, AstSpan.extendedOverTrailingComment(lines, new TextPos(0, 0), end).end());
	}

	@Test
	public void extendedOverCodeIsUnchanged() {
		final var lines = List.of("return flag; next();");
		final var end = new TextPos(0, 12);
		assertEquals(end, AstSpan.extendedOverTrailingComment(lines, new TextPos(0, 0), end).end());
	}

	@Test
	public void extendedOverTrailingWhitespaceReachesTheLineEnd() {
		final var lines = List.of("return flag;  ");
		assertEquals(
				new TextPos(0, 14),
				AstSpan.extendedOverTrailingComment(lines, new TextPos(0, 0), new TextPos(0, 12)).end()
		);
	}

	@Test
	public void sliceNodeJoinsMultiLineOperand() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("multiLineCall"), TokenTypes.METHOD_CALL));
		assertEquals(
				"destinationCollectionWithALongName.addAll(sourceCollectionWithALongName)",
				AstSpan.sliceNode(sourceLines(), call)
		);
	}

	@Test
	public void sliceNodeKeepsAnIdentifierSpelledLikeItsOwnTokenName() throws Exception {
		final var body = methodBody("identifierSpelledLikeItsOwnTokenName");
		final var dot = requireNonNull(firstOfType(body, TokenTypes.DOT));
		assertEquals("Names.IDENT", AstSpan.sliceNode(sourceLines(), dot));
	}

	@Test
	public void sliceNodeOnExprWrapperKeepsAnIdentifierPrefixedByTheWrapperTokenName() throws Exception {
		final var wrapper = requireNonNull(firstOfType(methodBody("expression"), TokenTypes.EXPR));
		assertEquals("EXPR", wrapper.getText());
		assertEquals("EXPRESSION", AstSpan.sliceNode(sourceLines(), wrapper));
	}

	@Test
	public void sliceNodeOnExprWrapperYieldsTheWholeIdentifier() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		final var elist = requireNonNull(call.findFirstToken(TokenTypes.ELIST));
		final var wrapper = requireNonNull(elist.getFirstChild());
		assertEquals("EXPR", wrapper.getText());
		assertEquals("source", AstSpan.sliceNode(sourceLines(), wrapper));
	}

	@Test
	public void sliceSpanAllBlankMultiLineIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab", "  ", "cd"), new TextPos(0, 2), new TextPos(2, 0)));
	}

	@Test
	public void sliceSpanBackwardsColumnsSameLineIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("abcdef"), new TextPos(0, 5), new TextPos(0, 2)));
	}

	@Test
	public void sliceSpanBackwardsLinesIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab", "cd"), new TextPos(1, 0), new TextPos(0, 0)));
	}

	@Test
	public void sliceSpanIndexAtLineLengthIsAccepted() {
		assertEquals("abc", AstSpan.sliceSpan(List.of("abc"), new TextPos(0, 0), new TextPos(0, 3)));
	}

	@Test
	public void sliceSpanIndexPastLineLengthIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("abc"), new TextPos(0, 0), new TextPos(0, 4)));
	}

	@Test
	public void sliceSpanJoinsAsThePredicateSays() {
		final var lines = List.of("a +", "b", "c");
		assertEquals("a +bc", AstSpan.sliceSpan(lines, new TextPos(0, 0), new TextPos(2, 1), (joined, next) -> true));
		assertEquals(
				"a + b c", AstSpan.sliceSpan(lines, new TextPos(0, 0), new TextPos(2, 1), (joined, next) -> false)
		);
		assertEquals(
				"a + bc",
				AstSpan.sliceSpan(lines, new TextPos(0, 0), new TextPos(2, 1), (joined, next) -> "c".equals(next))
		);
	}

	@Test
	public void sliceSpanJoinsLooseAcrossLines() {
		assertEquals("a + b", AstSpan.sliceSpan(List.of("a +", "b"), new TextPos(0, 0), new TextPos(1, 1)));
	}

	@Test
	public void sliceSpanJoinsTightAcrossLines() {
		assertEquals(
				"list.addAll(src);",
				AstSpan.sliceSpan(List.of("list.addAll(", "src", ");"), new TextPos(0, 0), new TextPos(2, 2))
		);
	}

	/**
	 * The loop tests the carried state at the top of each iteration, so the state the final region
	 * leaves open is computed and discarded. No parse can produce this span (a text block's rightmost
	 * node is its closing delimiter), so the row documents the discard rather than asserting a fix.
	 */
	@Test
	public void sliceSpanLastLineOpeningTextBlockIsNotRefused() {
		assertEquals(
				"a + b \"\"\"",
				AstSpan.sliceSpan(List.of("a +", "b \"\"\""), new TextPos(0, 0), new TextPos(1, 5))
		);
	}

	@Test
	public void sliceSpanLinePastBufferIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab"), new TextPos(0, 0), new TextPos(1, 0)));
	}

	/** Isolatable only across lines: a same-line negative end is swallowed by the backwards guard. */
	@Test
	public void sliceSpanNegativeEndIndexIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab", "cd"), new TextPos(0, 0), new TextPos(1, -1)));
	}

	@Test
	public void sliceSpanNegativeLineIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab"), new TextPos(-1, 0), new TextPos(0, 2)));
	}

	@Test
	public void sliceSpanNegativeStartIndexIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("abc"), new TextPos(0, -1), new TextPos(0, 2)));
	}

	@Test
	public void sliceSpanNullEndIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab"), new TextPos(0, 0), null));
	}

	@Test
	public void sliceSpanNullStartIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("ab"), null, new TextPos(0, 2)));
	}

	@Test
	public void sliceSpanRefusesCommentInRegion() {
		assertNull(AstSpan.sliceSpan(List.of("f(a, // note", "b)"), new TextPos(0, 0), new TextPos(1, 2)));
	}

	@Test
	public void sliceSpanRefusesLineBeginningInTextBlock() {
		assertNull(AstSpan.sliceSpan(List.of("s = \"\"\"", "txt", "\"\"\";"), new TextPos(0, 0), new TextPos(2, 4)));
	}

	@Test
	public void sliceSpanSingleLineIsVerbatim() {
		assertEquals(
				"list.addAll(src)",
				AstSpan.sliceSpan(List.of("\tlist.addAll(src);"), new TextPos(0, 1), new TextPos(0, 17))
		);
	}

	/**
	 * The start index has its own bound: {@link #sliceSpanIndexAtLineLengthIsAccepted} and its
	 * past-end partner pin the END index only, and a start past its own line's length survives every
	 * earlier guard when the span is multi-line.
	 */
	@Test
	public void sliceSpanStartIndexPastLineLengthIsNull() {
		assertNull(AstSpan.sliceSpan(List.of("abc", "de"), new TextPos(0, 4), new TextPos(1, 2)));
	}

	@Test
	public void sliceSpanZeroWidthSingleLineIsEmptyString() {
		assertEquals("", AstSpan.sliceSpan(List.of("abcdef"), new TextPos(0, 3), new TextPos(0, 3)));
	}

	@Test
	public void spanEndNullForImaginaryNode() throws Exception {
		final var elist = requireNonNull(firstOfType(methodBody("noArgCall"), TokenTypes.ELIST));
		assertEquals("ELIST", elist.getText());
		assertNull(AstSpan.spanEnd(sourceLines(), elist));
	}

	@Test
	public void spanEndNullForMultiLineToken() throws Exception {
		final var content = requireNonNull(firstOfType(methodBody("textBlock"), TokenTypes.TEXT_BLOCK_CONTENT));
		assertNull(AstSpan.spanEnd(sourceLines(), content));
	}

	@Test
	public void spanEndNullWhenColumnPastLineEnd() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		final var truncated = new ArrayList<>(sourceLines());
		truncated.set(call.getLineNo() - 1, "");
		assertNull(AstSpan.spanEnd(truncated, call));
	}

	@Test
	public void spanEndNullWhenNodeLineBeyondBuffer() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		assertNull(AstSpan.spanEnd(sourceLines().subList(0, 1), call));
	}

	@Test
	public void spanEndPastLastTokenOnItsLine() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		assertEquals(new TextPos(call.getLineNo() - 1, 28), AstSpan.spanEnd(sourceLines(), call));
	}

	@Test
	public void spanEndSkipsTheImaginaryExprWrapper() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		final var wrapper = requireNonNull(requireNonNull(call.findFirstToken(TokenTypes.ELIST)).getFirstChild());
		assertEquals(new TextPos(call.getLineNo() - 1, 27), AstSpan.spanEnd(sourceLines(), wrapper));
	}

	@Test
	public void spanStartConvertsColumnPastSupplementaryChar() throws Exception {
		final var body = methodBody("supplementaryBeforeOperand");
		final var plus = requireNonNull(firstOfType(body, TokenTypes.PLUS));
		final var marker = requireNonNull(plus.findFirstToken(TokenTypes.IDENT));
		assertEquals("marker", marker.getText());
		final var start = requireNonNull(AstSpan.spanStart(sourceLines(), marker));
		assertEquals(new TextPos(marker.getLineNo() - 1, 25), start);
		assertNotEquals(marker.getColumnNo(), start.index(), "fixture lost its supplementary character");
	}

	@Test
	public void spanStartFindsLeftmostDescendant() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		assertEquals(new TextPos(call.getLineNo() - 1, 2), AstSpan.spanStart(sourceLines(), call));
	}

	@Test
	public void spanStartNullWhenColumnPastLineEnd() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		final var truncated = new ArrayList<>(sourceLines());
		truncated.set(call.getLineNo() - 1, "");
		assertNull(AstSpan.spanStart(truncated, call));
	}

	@Test
	public void spanStartNullWhenNodeLineBeyondBuffer() throws Exception {
		final var call = requireNonNull(firstOfType(methodBody("singleLineCall"), TokenTypes.METHOD_CALL));
		assertNull(AstSpan.spanStart(sourceLines().subList(0, 1), call));
	}
}