package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ControlFlowBracesCheckTierTest {
	@Nonnull
	private static DetailAST findDoBody(@Nonnull String doWhileCode) throws Exception {
		return findKeyword(doWhileCode, TokenTypes.LITERAL_DO).getFirstChild();
	}

	@Nullable
	private static DetailAST findFirst(@Nonnull DetailAST root, int tokenType) {
		for (var node = root; node != null; node = node.getNextSibling()) {
			if (node.getType() == tokenType)
				return node;
			final var child = findFirst(node.getFirstChild(), tokenType);
			if (child != null)
				return child;
		}
		return null;
	}

	@Nonnull
	private static DetailAST findKeyword(@Nonnull String code, int tokenType) throws Exception {
		final var tmp = File.createTempFile("tier", ".java");
		tmp.deleteOnExit();
		Files.writeString(tmp.toPath(), wrap(code));
		final var ast = JavaParser.parse(new FileContents(new FileText(tmp, StandardCharsets.UTF_8.name())));
		final var keyword = findFirst(ast, tokenType);
		if (keyword == null)
			throw new AssertionError("No token " + tokenType + " found in: " + code);
		return keyword;
	}

	private static Stream<Arguments> tierProvider() {
		return Stream.of(
				Arguments.of("do --x; while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x--; while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x++; while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do --x; while (x > 0 && x < 100);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do --x; while (x > 0 || x < 100);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do System.out.println(x); while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = System.out.hashCode(); while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = a.b.c; while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do a.b.c(); while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = a.b(); while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = f(g(y)); while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = -y; while (x > 0);", ControlFlowBracesCheck.TIER_2),
				Arguments.of("do x = a.b().c(); while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = -y - 1; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x + y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x - y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x * y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x / y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x % y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x & y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x | y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x ^ y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x << y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x >> y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = x >>> y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				// bare comparison RHS: the ternary rows below cannot discriminate these arms,
				// because QUESTION is in the same subtree and matches on its own
				Arguments.of("do x = a == b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a != b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a < b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a > b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a <= b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a >= b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a && b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a || b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a == b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a < b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a > b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a <= b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a >= b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a != b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a && b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x = a || b ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				// bare condition: every other ternary row carries a comparison, which matches instead
				Arguments.of("do x = a ? 1 : 2; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x += 5 * y; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x -= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x *= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x /= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x %= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x &= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x |= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x ^= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x <<= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x >>= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do x >>>= a + b; while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do new Object(); while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do a.b().c.d(); while (x > 0);", ControlFlowBracesCheck.TIER_3),
				Arguments.of("do this.helper().chain(); while (x > 0);", ControlFlowBracesCheck.TIER_3)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static String wrap(@Nonnull String code) {
		return "class T { void f(int x, int y) { " + code + " } }";
	}

	@Test
	public void testAssignNewExprRhsIsTier3() throws Exception {
		final var source = "class T { void f(int x, Object o) { do o = new Object(); while (x > 0); } }";
		final var tmp = File.createTempFile("tier", ".java");
		tmp.deleteOnExit();
		Files.writeString(tmp.toPath(), source);
		final var ast = JavaParser.parse(new FileContents(new FileText(tmp, StandardCharsets.UTF_8.name())));
		final var doAst = findFirst(ast, TokenTypes.LITERAL_DO);
		assertEquals(ControlFlowBracesCheck.TIER_3, ControlFlowBracesCheck.determineTier(doAst.getFirstChild()));
	}

	@Test
	public void testBodyOfBlockBodyReportsBracePosition() throws Exception {
		final var body = "if (x > 0) { --x; }";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertTrue(found.block());
		assertEquals(ifAst.getLineNo() - 1, found.line());
		assertEquals(wrap(body).indexOf('{', wrap(body).indexOf("if (")), found.column());
		assertEquals(ifAst.getLineNo() - 1, found.headerLine());
	}

	@Test
	public void testBodyOfBracedInnerBodyReportsTrailingStatement() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\twhile (y > 0) { --y; } ++x;", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertEquals("\t\twhile (y > 0) { --y; } ".length(), found.endColumn());
		assertEquals(ifAst.getLineNo(), found.lastLine());
	}

	@Test
	public void testBodyOfBracelessBodyReportsStatementEnd() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\t--x;", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertEquals("\t\t--x;".indexOf(';') + 1, found.endColumn());
		assertEquals(ifAst.getLineNo(), found.lastLine());
	}

	@Test
	public void testBodyOfBracelessBodyReportsStatementStart() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\t--x;", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertFalse(found.block());
		assertEquals(ifAst.getLineNo(), found.line());
		assertEquals(2, found.column());
		assertEquals(ifAst.getLineNo() - 1, found.headerLine());
	}

	@Test
	public void testBodyOfDoKeywordReturnsNull() throws Exception {
		final var doAst = findKeyword("do --x; while (x > 0);", TokenTypes.LITERAL_DO);
		assertNull(ControlFlowBracesCheck.bodyOf(doAst));
	}

	@Test
	public void testBodyOfElseIfReturnsNull() throws Exception {
		final var elseAst = findKeyword(
				"if (x > 0)\n\t\t--x;\n\telse if (y > 0\n\t\t\t\t&& x < 0)\n\t\t++x;", TokenTypes.LITERAL_ELSE
		);
		assertNull(ControlFlowBracesCheck.bodyOf(elseAst));
	}

	@Test
	public void testBodyOfElseReportsKeywordLineAsHeader() throws Exception {
		final var elseAst = findKeyword("if (x > 0)\n\t\t--x;\n\telse { ++x; }", TokenTypes.LITERAL_ELSE);
		final var found = ControlFlowBracesCheck.bodyOf(elseAst);
		assertNotNull(found);
		assertTrue(found.block());
		assertEquals(elseAst.getLineNo() - 1, found.line());
		assertEquals(elseAst.getLineNo() - 1, found.headerLine());
	}

	@Test
	public void testBodyOfEmptyStatementReturnsNull() throws Exception {
		final var ifAst = findKeyword("if (x > 0) ;", TokenTypes.LITERAL_IF);
		assertNull(ControlFlowBracesCheck.bodyOf(ifAst));
	}

	@Test
	public void testBodyOfMultiLineHeaderReportsCloseParenLine() throws Exception {
		final var ifAst = findKeyword("if (x > 0\n\t\t\t\t&& y > 0) { --x; }", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertEquals(ifAst.getLineNo(), found.headerLine());
	}

	@Test
	public void testBodyOfNestedControlBodyReportsNoEnd() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\tif (y > 0)\n\t\t\t--x;\n", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertEquals(-1, found.endColumn());
		assertEquals(ifAst.getLineNo() + 1, found.lastLine());
	}

	@Test
	public void testBodyOfNestedControlBodyStopsAtEnclosingCloseBrace() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\tif (y > 0)\n\t\t\t--x;", TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.bodyOf(ifAst);
		assertNotNull(found);
		assertEquals("\t\t\t--x; ".length(), found.endColumn());
		assertEquals(ifAst.getLineNo() + 1, found.lastLine());
	}

	@Test
	public void testIsElseIfSplitLabeledBodyReturnsFalse() throws Exception {
		final var elseAst =
				findKeyword("if (x > 0)\n\t\t--x;\n\telse\n\t\tlabel: if (y > 0)\n\t\t\t++x;", TokenTypes.LITERAL_ELSE);
		assertFalse(ControlFlowBracesCheck.isElseIfSplit(elseAst));
	}

	@Test
	public void testIsElseIfSplitNextLineReturnsTrue() throws Exception {
		final var elseAst =
				findKeyword("if (x > 0)\n\t\t--x;\n\telse\n\t\tif (y > 0)\n\t\t\t++x;", TokenTypes.LITERAL_ELSE);
		assertTrue(ControlFlowBracesCheck.isElseIfSplit(elseAst));
	}

	@Test
	public void testIsElseIfSplitSameLineReturnsFalse() throws Exception {
		final var elseAst = findKeyword("if (x > 0)\n\t\t--x;\n\telse if (y > 0)\n\t\t++x;", TokenTypes.LITERAL_ELSE);
		assertFalse(ControlFlowBracesCheck.isElseIfSplit(elseAst));
	}

	@ParameterizedTest
	@ValueSource(strings = {"do x.a().b(); while (x > 0);", "do new Object(); while (x > 0);"})
	void testIsSimpleFalse(@Nonnull String doWhileCode) throws Exception {
		assertFalse(ControlFlowBracesCheck.isSimpleExpression(findDoBody(doWhileCode)));
	}

	@Test
	public void testIsSimpleNonExprReturnsFalse() throws Exception {
		final var source = "class T { void f(int x) { do { --x; } while (x > 0); } }";
		final var tmp = File.createTempFile("tier", ".java");
		tmp.deleteOnExit();
		Files.writeString(tmp.toPath(), source);
		final var ast = JavaParser.parse(new FileContents(new FileText(tmp, StandardCharsets.UTF_8.name())));
		final var doAst = findFirst(ast, TokenTypes.LITERAL_DO);
		assertFalse(ControlFlowBracesCheck.isSimpleExpression(doAst.getFirstChild()));
	}

	@ParameterizedTest
	@ValueSource(strings = {"do x = 0; while (x > 0);", "do x &= 1; while (x > 0);",
			"do x |= 1; while (x > 0);", "do x >>>= 1; while (x > 0);",
			"do x ^= 1; while (x > 0);", "do x /= 2; while (x > 0);",
			"do x -= 1; while (x > 0);", "do x %= 3; while (x > 0);",
			"do x += 5; while (x > 0);", "do x <<= 1; while (x > 0);",
			"do x >>= 1; while (x > 0);", "do x *= 2; while (x > 0);",
			"do --x; while (x > 0);", "do ++x; while (x > 0);",
			"do f(x, y); while (x > 0);", "do System.out.println(x); while (x > 0);",
			"do x--; while (x > 0);", "do x++; while (x > 0);"})
	void testIsSimpleTrue(@Nonnull String doWhileCode) throws Exception {
		assertTrue(ControlFlowBracesCheck.isSimpleExpression(findDoBody(doWhileCode)));
	}

	@Test
	public void testOneLinerBodyOfBodyOnNextLineReturnsNull() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\t--x;", TokenTypes.LITERAL_IF);
		assertNull(ControlFlowBracesCheck.oneLinerBodyOf(ifAst));
	}

	@Test
	public void testOneLinerBodyOfBracedBodyReturnsNull() throws Exception {
		final var ifAst = findKeyword("if (x > 0) { --x; }", TokenTypes.LITERAL_IF);
		assertNull(ControlFlowBracesCheck.oneLinerBodyOf(ifAst));
	}

	@Test
	public void testOneLinerBodyOfDoKeywordReturnsNull() throws Exception {
		final var doAst = findKeyword("do --x; while (x > 0);", TokenTypes.LITERAL_DO);
		assertNull(ControlFlowBracesCheck.oneLinerBodyOf(doAst));
	}

	@Test
	public void testOneLinerBodyOfElseIfChainReturnsNull() throws Exception {
		final var elseAst = findKeyword("if (x > 0) --x; else if (y > 0) --y;", TokenTypes.LITERAL_ELSE);
		assertNull(ControlFlowBracesCheck.oneLinerBodyOf(elseAst));
	}

	@Test
	public void testOneLinerBodyOfElseOnNextLineReportsBodyEnd() throws Exception {
		final var body = "if (x > 0) --x;\n\t\telse\n\t\t\t++x;";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var source = wrap(body);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(ifAst);
		assertNotNull(found);
		assertEquals(source.indexOf("--x"), found.column());
		assertEquals(source.indexOf(';') + 1, found.endColumn());
		assertEquals(ifAst.getLineNo() - 1, found.lastLine());
	}

	@Test
	public void testOneLinerBodyOfElseWithStatementBodyReportsBody() throws Exception {
		final var body = "if (x > 0) --x; else ++x;";
		final var elseAst = findKeyword(body, TokenTypes.LITERAL_ELSE);
		final var source = wrap(body);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(elseAst);
		assertNotNull(found);
		assertEquals(source.indexOf("++x"), found.column());
		assertEquals(source.lastIndexOf(';') + 1, found.endColumn());
		assertEquals(elseAst.getLineNo() - 1, found.lastLine());
	}

	@Test
	public void testOneLinerBodyOfEmptyStatementReturnsNull() throws Exception {
		final var ifAst = findKeyword("if (x > 0) ;", TokenTypes.LITERAL_IF);
		assertNull(ControlFlowBracesCheck.oneLinerBodyOf(ifAst));
	}

	@Test
	public void testOneLinerBodyOfNestedControlBodyReportsNoEndColumn() throws Exception {
		final var body = "if (x > 0) if (y > 0) --x;\n";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(ifAst);
		assertNotNull(found);
		assertEquals(wrap(body).indexOf("if (y"), found.column());
		assertEquals(-1, found.endColumn());
		assertEquals(ifAst.getLineNo() - 1, found.lastLine());
	}

	@Test
	public void testOneLinerBodyOfNestedControlBodyStopsAtEnclosingCloseBrace() throws Exception {
		final var body = "if (x > 0) if (y > 0) --x;";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(ifAst);
		assertNotNull(found);
		assertEquals(wrap(body).indexOf('}'), found.endColumn());
		assertEquals(ifAst.getLineNo() - 1, found.lastLine());
	}

	@Test
	public void testOneLinerBodyOfReportsBodyEnd() throws Exception {
		final var body = "if (x > 0) --x; else ++x;";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var source = wrap(body);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(ifAst);
		assertNotNull(found);
		assertEquals(source.indexOf("--x"), found.column());
		assertEquals(source.indexOf(';') + 1, found.endColumn());
		assertEquals(ifAst.getLineNo() - 1, found.lastLine());
	}

	@Test
	public void testOneLinerBodyOfSemicolonOnNextLineExtendsLastLine() throws Exception {
		final var body = "if (x > 0) f(x)\n\t\t\t\t;";
		final var ifAst = findKeyword(body, TokenTypes.LITERAL_IF);
		final var found = ControlFlowBracesCheck.oneLinerBodyOf(ifAst);
		assertNotNull(found);
		assertEquals(wrap(body).indexOf("f(x)"), found.column());
		assertEquals("\t\t\t\t;".indexOf(';') + 1, found.endColumn());
		assertEquals(ifAst.getLineNo(), found.lastLine());
	}

	@Test
	public void testShapeAtAdvancesAcrossTopLevelSiblings() throws Exception {
		final var source = "class A { }\nclass B { void f(int x) { do --x; while (x > 0); } }";
		final var tmp = File.createTempFile("tier", ".java");
		tmp.deleteOnExit();
		Files.writeString(tmp.toPath(), source);
		final var root = JavaParser.parse(new FileContents(new FileText(tmp, StandardCharsets.UTF_8.name())));
		final var doAst = findFirst(root, TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(root, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(ControlFlowBracesCheck.TIER_2, shape.tier());
	}

	@Test
	public void testShapeAtLocatesBracedBody() throws Exception {
		final var doAst = findKeyword("do { x = a.b().c(); } while (x > 0);", TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(ControlFlowBracesCheck.TIER_3, shape.tier());
	}

	@Test
	public void testShapeAtLocatesExprBody() throws Exception {
		final var doAst = findKeyword("do --x; while (x > 0);", TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(ControlFlowBracesCheck.TIER_2, shape.tier());
	}

	/**
	 * The nested statement's own {@code while} comes first, so a terminator rule
	 * that took the nearest one would close the outer statement at it.
	 */
	@Test
	public void testShapeAtNestedDoWhileReportsOuterTerminator() throws Exception {
		final var body = "do do --x; while (y > 0); while (x > 0);";
		final var doAst = findKeyword(body, TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(doAst.getLineNo() - 1, shape.whileLine());
		assertEquals(wrap(body).lastIndexOf("while"), shape.whileColumn());
		assertTrue(shape.whileOnBodyLine());
	}

	@Test
	public void testShapeAtReportsTerminatorCuddledOntoBody() throws Exception {
		final var body = "do\n\t\t\t--x; while (x > 0);";
		final var doAst = findKeyword(body, TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(doAst.getLineNo(), shape.whileLine());
		assertEquals("\t\t\t--x; ".length(), shape.whileColumn());
		assertTrue(shape.whileOnBodyLine());
	}

	@Test
	public void testShapeAtReportsTerminatorOnOwnLine() throws Exception {
		final var body = "do\n\t\t\t--x;\n\t\twhile (x > 0);";
		final var doAst = findKeyword(body, TokenTypes.LITERAL_DO);
		final var shape = ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo());
		assertNotNull(shape);
		assertEquals(doAst.getLineNo() + 1, shape.whileLine());
		assertEquals(2, shape.whileColumn());
		assertFalse(shape.whileOnBodyLine());
	}

	@Test
	public void testShapeAtReturnsNullWhenColumnMisses() throws Exception {
		final var doAst = findKeyword("do --x; while (x > 0);", TokenTypes.LITERAL_DO);
		assertNull(ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() - 1, doAst.getColumnNo() + 99));
	}

	@Test
	public void testShapeAtReturnsNullWhenLineMisses() throws Exception {
		final var doAst = findKeyword("do --x; while (x > 0);", TokenTypes.LITERAL_DO);
		assertNull(ControlFlowBracesCheck.shapeAt(doAst, doAst.getLineNo() + 5, doAst.getColumnNo()));
	}

	@MethodSource("tierProvider")
	@ParameterizedTest
	void testTierClassification(@Nonnull String doWhileCode, int expectedTier) throws Exception {
		assertEquals(expectedTier, ControlFlowBracesCheck.determineTier(findDoBody(doWhileCode)));
	}

	@Test
	public void testUnwrapRebindsElseBracelessBodyReturnsFalse() throws Exception {
		final var ifAst = findKeyword("if (x > 0)\n\t\t--y;\n\telse\n\t\t--x;", TokenTypes.LITERAL_IF);
		assertFalse(ControlFlowBracesCheck.unwrapRebindsElse(ifAst));
	}

	@Test
	public void testUnwrapRebindsElseDanglingIfWithEnclosingElse() throws Exception {
		final var ifAst = findKeyword("if (x > 0) { if (y > 0); } else --x;", TokenTypes.LITERAL_IF);
		assertTrue(ControlFlowBracesCheck.unwrapRebindsElse(ifAst));
	}

	@Test
	public void testUnwrapRebindsElseMultiStatementBlockReturnsFalse() throws Exception {
		final var ifAst = findKeyword("if (x > 0) { if (y > 0); --y; } else --x;", TokenTypes.LITERAL_IF);
		assertFalse(ControlFlowBracesCheck.unwrapRebindsElse(ifAst));
	}
}