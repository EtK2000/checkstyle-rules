package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ControlFlowBracesCheck.DoWhileShape;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.ControlFlowBracesFixer.Terminator;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Direct calls at positions the check never reports: the shape a stale coordinate hands the fixer
 * after an earlier fix in the pass reshaped the statement. Also reported inputs that the fixture lint
 * keeps out of every slice.
 */
public class ControlFlowBracesFixerTest {
	private static final List<String> BRACED_DO = List.of(
			"class T {",
			"\tvoid m(int x) {",
			"\t\tdo",
			"\t\t{",
			"\t\t\t--x;",
			"\t\t}",
			"\t\twhile (x > 0);",
			"\t}",
			"}"
	);
	private static final List<String> UNNECESSARY_BRACES = inMethod("\t\tif (x > 0) {", "\t\t\t--x;", "\t\t}");

	/** A one-line declaration body under each brace-removal route: a braced do, an own-line `{`, a `{` on the keyword line. */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> declarationBodies() {
		return Stream.of(
				inMethod("\t\tdo {", "\t\t\tint y = x;", "\t\t} while (--x > 0);"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\tint y = x;", "\t\t}")
		);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST ifKeyword(@Nonnull List<String> lines) {
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		return requireNonNull(AstQuery.findNodeAt(root, 2, 2, node -> node.getType() == TokenTypes.LITERAL_IF));
	}

	/** {@code body} as the statements of a method, its first line at index 2. */
	@CheckReturnValue
	@Nonnull
	private static List<String> inMethod(@Nonnull String... body) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		lines.add("\tvoid m(int x, int[] a, boolean c) {");
		lines.addAll(List.of(body));
		lines.add("\t}");
		lines.add("}");
		return List.copyOf(lines);
	}

	/** A keyword with no body (an empty statement, or an `else` whose body is the chain's next `if`), its line index and token type. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> keywordsWithoutBody() {
		return Stream.of(
				Arguments.of(inMethod("\t\tdo ;", "\t\twhile (--x > 0);"), 2, TokenTypes.LITERAL_DO),
				Arguments.of(inMethod("\t\tfor (; x > 0; --x);"), 2, TokenTypes.LITERAL_FOR),
				Arguments.of(inMethod("\t\tif (x > 0);"), 2, TokenTypes.LITERAL_IF),
				Arguments.of(inMethod("\t\tif (x > 0)", "\t\t\t--x;", "\t\telse if (x < 0)", "\t\t\t++x;"), 4, TokenTypes.LITERAL_ELSE),
				Arguments.of(inMethod("\t\twhile (--x > 0);"), 2, TokenTypes.LITERAL_WHILE)
		);
	}

	/**
	 * A body whose array initializer opens a `{` on its one line and closes it on the next, which
	 * the masked scan takes for the block's `}`, under each brace-removal route.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> unbalancedBodies() {
		return Stream.of(
				inMethod("\t\tdo {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t} while (--x > 0);"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}")
		);
	}

	private final CheckstyleFixer fixer = new ControlFlowBracesFixer();

	@Nonnull
	@TempDir
	Path tempDir;

	/**
	 * A {@code while} at or above the block's {@code }} cannot come from the parse, and a rewrite
	 * ending on it would cover too few lines and drop the rest of the statement, so it throws
	 * rather than editing.
	 */
	@ParameterizedTest
	@ValueSource(ints = {4, 5})
	public void testBracedBodyWhileNotBelowTheCloseBraceThrows(int whileLine) {
		final var shape = new DoWhileShape(2, whileLine, 2, false);
		assertThrows(
				IllegalStateException.class,
				() -> ControlFlowBracesFixer.fixBracedBody(BRACED_DO, 2, 3, "\t\t", shape, "")
		);
	}

	@Test
	public void testBracedBodyWhileOnTheLineBelowTheCloseBraceFixes() {
		final var shape = new DoWhileShape(2, 6, 2, false);
		assertEquals(
				new FixResult(2, 6, List.of("\t\tdo --x;", "\t\twhile (x > 0);")),
				ControlFlowBracesFixer.fixBracedBody(BRACED_DO, 2, 3, "\t\t", shape, "")
		);
	}

	@Test
	public void testBraceOnOwnLineCloseBraceEndsTheBodyLineIsStale() {
		final var lines = List.of("class T {", "\tvoid m(int x) {", "\t\tif (x > 0)", "\t\t{", "\t\t\t--x; } } }");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	/** The input's `} else` after `while (...);` fails RightCurly, so it cannot be a slice. */
	@Test
	public void testCloseBraceCuddledAfterDoWhileAheadOfElseSplitsOffWithTheElse() throws Exception {
		final var lines = inMethod("\t\tif (c) {", "\t\t\tdo --x;", "\t\t\twhile (x > 0); } else", "\t\t\tx = 1;");
		assertEquals(new FixResult(4, 4, List.of("\t\t\twhile (x > 0);", "\t\t} else")), fixer.fix(lines, 2, 2));

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = inMethod("\t\tif (c) {", "\t\t\tdo --x;", "\t\t\twhile (x > 0);", "\t\t} else", "\t\t\tx = 1;");
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	/** An `else` block's `}` sharing a line with code fails RightCurly, so it cannot be a slice. */
	@Test
	public void testCloseBraceCuddledAfterDoWhileEndingAnElseBodySplitsOff() throws Exception {
		final var lines = inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse {", "\t\t\tdo --x;", "\t\t\twhile (x > 0); }");
		assertEquals(new FixResult(6, 6, List.of("\t\t\twhile (x > 0);", "\t\t}")), fixer.fix(lines, 4, 2));

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse {", "\t\t\tdo --x;", "\t\t\twhile (x > 0);", "\t\t}");
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	@Test
	public void testColumnZeroOnAnUnindentedKeywordFixes() {
		assertEquals(
				new FixResult(2, 3, List.of("do --x;", "while (x > 0);")),
				fixer.fix(inMethod("do --x;", "while (x > 0);"), 2, 0)
		);
		assertEquals(new FixResult(2, 2, List.of("if (c)", "\tm(c);")), fixer.fix(inMethod("if (c) m(c);"), 2, 0));
	}

	@Test
	public void testCommentOnlyBracedDoBodyIsCommentOnly() {
		final var lines = inMethod("\t\tdo {", "\t\t\t// note", "\t\t} while (--x > 0);");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_COMMENT_ONLY), fixer.fix(lines, 2, 2));
	}

	@MethodSource("declarationBodies")
	@ParameterizedTest
	public void testDeclarationBodyIsDeclarationBody(@Nonnull List<String> lines) {
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_DECLARATION_BODY), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testElseBindingToAnIfInsideTheBracesIsElseRebind() {
		final var lines = inMethod("\t\tif (x > 0) {", "\t\t\tif (c) --x;", "\t\t}", "\t\telse", "\t\t\t++x;");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_ELSE_REBIND), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testElseBindingToTheOuterIfUnwraps() {
		final var lines = inMethod("\t\tif (x > 0) {", "\t\t\t--x;", "\t\t}", "\t\telse", "\t\t\t++x;");
		assertEquals(new FixResult(2, 4, List.of("\t\tif (x > 0)", "\t\t\t--x;")), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testEmptyBracedDoBodyIsEmptyBody() {
		final var lines = inMethod("\t\tdo {", "\t\t} while (--x > 0);");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_EMPTY_BODY), fixer.fix(lines, 2, 2));
	}

	/** An empty statement is no body to the check, so a {@code do;} is never reported. */
	@Test
	public void testEmptyDoBodyIsStale() {
		final var lines = List.of("class T {", "\tvoid m(int x) {", "\t\tdo;", "\t\twhile (--x > 0);", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	/** What a missing-braces event finds once an earlier fix in the pass joined its body onto one line. */
	@Test
	public void testSingleLineBracelessBodyIsStale() {
		final var lines = List.of("class T {", "\tint m(int x) {", "\t\tif (x > 0)", "\t\t\treturn x;", "\t\treturn 0;", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testTerminatorAtWhileColumnPastItsLineThrows() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		final var shape = new DoWhileShape(3, 4, 17, false);
		assertThrows(IllegalStateException.class, () -> ControlFlowBracesFixer.terminatorAt(lines, shape));
	}

	@Test
	public void testTerminatorAtWhileLineOffTheBufferThrows() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		final var shape = new DoWhileShape(3, lines.size(), 2, false);
		assertThrows(IllegalStateException.class, () -> ControlFlowBracesFixer.terminatorAt(lines, shape));
	}

	@Test
	public void testTerminatorAtWhileOnItsLineSplitsIt() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		assertEquals(16, lines.get(4).length());
		assertEquals(
				new Terminator(4, 2, "", "while (x > 0);"),
				ControlFlowBracesFixer.terminatorAt(lines, new DoWhileShape(3, 4, 2, false))
		);
		assertEquals(
				new Terminator(4, 16, "\t\twhile (x > 0);", ""),
				ControlFlowBracesFixer.terminatorAt(lines, new DoWhileShape(3, 4, 16, false))
		);
	}

	@MethodSource("unbalancedBodies")
	@ParameterizedTest
	public void testUnbalancedBodyIsCloseBrace(@Nonnull List<String> lines) {
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testUnnecessaryBracesCloseBraceEndsTheBodyLineIsStale() {
		final var lines = List.of("class T {", "\tvoid m(int x) {", "\t\tif (x > 0) {", "\t\t\t--x; } } }");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	/** BraceOwnLineCheck asks outside the pipeline's firewall, so a keyword the lines do not hold answers false. */
	@Test
	public void testUnwrapsBracesKeywordColumnPastItsLineIsFalse() {
		final var keyword = ifKeyword(UNNECESSARY_BRACES);
		final var lines = new ArrayList<>(UNNECESSARY_BRACES);
		lines.set(2, "\t");
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(lines, keyword));
	}

	@Test
	public void testUnwrapsBracesKeywordLineOffTheBufferIsFalse() {
		final var keyword = ifKeyword(UNNECESSARY_BRACES);
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(UNNECESSARY_BRACES.subList(0, 2), keyword));
	}

	@Test
	public void testUnwrapsBracesKeywordOnItsLineUnwraps() {
		assertTrue(ControlFlowBracesFixer.unwrapsBraces(UNNECESSARY_BRACES, ifKeyword(UNNECESSARY_BRACES)));
	}

	@MethodSource("keywordsWithoutBody")
	@ParameterizedTest
	public void testUnwrapsBracesKeywordWithoutBodyIsFalse(@Nonnull List<String> lines, int lineIndex, int tokenType) {
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		final var keyword = requireNonNull(AstQuery.findNodeAt(root, lineIndex, 2, node -> node.getType() == tokenType));
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(lines, keyword));
	}
}