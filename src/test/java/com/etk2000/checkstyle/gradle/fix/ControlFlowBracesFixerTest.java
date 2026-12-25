package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ControlFlowBracesCheck.DoWhileShape;
import com.etk2000.checkstyle.LineText;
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
	private static final List<String> MULTILINE_HEADER_UNNECESSARY_BRACES = inMethod(
			"\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\t--x;", "\t\t}"
	);
	private static final List<String> UNNECESSARY_BRACES = inMethod("\t\tif (x > 0) {", "\t\t\t--x;", "\t\t}");

	/** Bodies with no `;` of their own, or one inside them, that end on the line the next statement starts on. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> bodiesEndingOnTheNextStatementsLine() {
		return Stream.of(
				Arguments.of("throw", "\t\t\tthrow new IllegalStateException(\n\t\t\t\t\t\"a\"\n\t\t\t);"),
				Arguments.of("assert", "\t\t\tassert x\n\t\t\t\t\t> 0;"),
				Arguments.of(
						"try and finally",
						"\t\t\ttry {\n\t\t\t\tfirst();\n\t\t\t}\n\t\t\tfinally {\n\t\t\t\tsecond();\n\t\t\t}"
				),
				Arguments.of("braced for", "\t\t\tfor (var v : a) {\n\t\t\t\tfirst();\n\t\t\t\tsecond();\n\t\t\t}"),
				Arguments.of("labeled for", "\t\t\tlabel: for (var v : a)\n\t\t\t\tfirst();")
		);
	}

	/**
	 * Code sharing the last line of a body that gets braces, with the reported keyword's position, the
	 * lines the fix emits from the keyword's line on, and the method body the whole pipeline ends at.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> codeAfterBody() {
		final var body = "\t\t\tif (c)\n\t\t\t\tfor (var v : a)\n\t\t\t\t\tuse(v);";
		final var braced = "\t\t\tif (c) {\n\t\t\t\tfor (var v : a)\n\t\t\t\t\tuse(v);\n\t\t\t}";
		final var twoCalls = "\n\t\t\tfirst();\n\t\t\tsecond();\n\t\t}";
		final var doBody = "\t\tdo {\n\t\t\tfirst();\n";
		final var switchStart = "\t\tswitch (x) {\n\t\t\tcase 1:\n";
		final var switchEnd = "\n\t\t\t\tfirst();\n\t\t}";
		final var chain = "\t\tif (x > 0)\n\t\t\tfirst();\n\t\telse if (c)";
		final var loop = "\n\t\t\tfor (var v : a)\n\t\t\t\tuse(v);";
		final var spaced =
				"    if (x > 0) {\n        if (c)\n            for (var v : a)\n                use(v); } else {";
		final var spacedBraced =
				"        if (c) {\n            for (var v : a)\n                use(v);\n        }\n    } else {";
		return Stream.of(
				Arguments.of(
						"else of the enclosing block",
						"\t\tif (x > 0) {\n" + body + " } else {" + twoCalls,
						3,
						3,
						braced + "\n\t\t} else {",
						"\t\tif (x > 0) {\n" + braced + "\n\t\t} else {" + twoCalls
				),
				Arguments.of(
						"catch",
						"\t\ttry {\n" + body + " } catch (RuntimeException e) {" + twoCalls,
						3,
						3,
						braced + "\n\t\t} catch (RuntimeException e) {",
						"\t\ttry {\n" + braced + "\n\t\t} catch (RuntimeException e) {" + twoCalls
				),
				Arguments.of(
						"finally",
						"\t\ttry {\n" + body + " } finally {" + twoCalls,
						3,
						3,
						braced + "\n\t\t} finally {",
						"\t\ttry {\n" + braced + "\n\t\t} finally {" + twoCalls
				),
				Arguments.of(
						"while of the enclosing do",
						doBody + body + " } while (more());",
						4,
						3,
						braced + "\n\t\t} while (more());",
						doBody + braced + "\n\t\t} while (more());"
				),
				Arguments.of(
						"statement after the enclosing block",
						"\t\tif (x > 0) {\n" + body + " } done();",
						3,
						3,
						braced + "\n\t\t} done();",
						"\t\tif (x > 0) {\n" + braced + "\n\t\t} done();"
				),
				Arguments.of(
						"next case",
						switchStart + "\t\t\t\tif (c)\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v); default:"
								+ switchEnd,
						4,
						4,
						"\t\t\t\tif (c) {\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v);\n\t\t\t\t}\n\t\t\tdefault:",
						switchStart
								+ "\t\t\t\tif (c) {\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v);\n\t\t\t\t}\n\t\t\tdefault:"
								+ switchEnd
				),
				Arguments.of(
						"two statements",
						chain + loop + " first(); second();",
						4,
						7,
						"\t\telse if (c) {" + loop + "\n\t\t}\n\t\tfirst(); second();",
						chain + " {" + loop + "\n\t\t}\n\t\tfirst();\n\t\tsecond();"
				),
				Arguments.of(
						"else of an if further out",
						"\t\tif (x > 0)\n\t\t\twhile (c)\n\t\t\t\twhile (more())\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v); else {" + twoCalls,
						4,
						4,
						"\t\t\t\twhile (more()) {\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v);\n\t\t\t\t}\n\t\telse {",
						"\t\tif (x > 0) {\n\t\t\twhile (c) {\n\t\t\t\twhile (more()) {\n\t\t\t\t\tfor (var v : a)\n\t\t\t\t\t\tuse(v);\n\t\t\t\t}\n\t\t\t}\n\t\t}\n\t\telse {" + twoCalls
				),
				Arguments.of(
						"else of the enclosing block, space-indented",
						spaced + twoCalls,
						3,
						8,
						spacedBraced,
						"    if (x > 0) {\n" + spacedBraced + twoCalls
				)
		);
	}

	/**
	 * A one-line declaration body under each brace-removal route: a braced do, an own-line `{`, a `{` on the
	 * header's line, the last two also under a header spanning lines.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> declarationBodies() {
		return Stream.of(
				inMethod("\t\tdo {", "\t\t\tint y = x;", "\t\t} while (--x > 0);"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t{", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\tint y = x;", "\t\t}")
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
				Arguments.of(
						inMethod("\t\tif (x > 0)", "\t\t\t--x;", "\t\telse if (x < 0)", "\t\t\t++x;"),
						4,
						TokenTypes.LITERAL_ELSE
				),
				Arguments.of(inMethod("\t\twhile (--x > 0);"), 2, TokenTypes.LITERAL_WHILE)
		);
	}

	/** Braces under a multi-line header that fixing keeps: a comment on the `{` line, a `}` only split off the body. */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> multilineHeadersKeepingTheirBraces() {
		return Stream.of(
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) { /* guard */", "\t\t\t--x;", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t{", "\t\t\tdo --x;", "\t\t\twhile (x > 0); }")
		);
	}

	/** Bodies under a multi-line header that the check no longer reports: one braceless line, a block closing on it. */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> staleMultilineHeaders() {
		return Stream.of(
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t\t--x;"),
				List.of(
						"class T {",
						"\tvoid m(int x, boolean c) {",
						"\t\tif (x > 0",
						"\t\t\t\t&& c) {",
						"\t\t\t--x; } } }"
				),
				List.of(
						"class T {",
						"\tvoid m(int x, boolean c) {",
						"\t\tif (x > 0",
						"\t\t\t\t&& c)",
						"\t\t{",
						"\t\t\t--x; } } }"
				)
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
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t{", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}")
		);
	}

	private final CheckstyleFixer fixer = new ControlFlowBracesFixer();

	@Nonnull
	@TempDir
	Path tempDir;

	@MethodSource("bodiesEndingOnTheNextStatementsLine")
	@ParameterizedTest(name = "{0}")
	public void testBodyEndingOnTheNextStatementsLineEndsAtItsLastToken(@Nonnull String name, @Nonnull String body) {
		final var lines =
				inMethod(("\t\tif (x > 0)\n\t\t\tfirst();\n\t\telse if (c)\n" + body + " done();").split("\n"));
		final var expected = "\t\telse if (c) {\n" + body + "\n\t\t}\n\t\tdone();";
		assertEquals(new FixResult(4, lines.size() - 3, List.of(expected.split("\n"))), fixer.fix(lines, 4, 7));
	}

	@ParameterizedTest
	@ValueSource(ints = {4, 5})
	public void testBracedBodyWhileNotBelowTheCloseBraceThrows(int whileLine) {
		final var shape = new DoWhileShape(2, whileLine, 2, false, false);
		assertThrows(
				IllegalStateException.class,
				() -> ControlFlowBracesFixer.fixBracedBody(BRACED_DO, 2, 3, "\t\t", shape, "")
		);
	}

	@Test
	public void testBracedBodyWhileOnTheLineBelowTheCloseBraceFixes() {
		final var shape = new DoWhileShape(2, 6, 2, false, false);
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
		final var fixed =
				inMethod("\t\tif (c) {", "\t\t\tdo --x;", "\t\t\twhile (x > 0);", "\t\t} else", "\t\t\tx = 1;");
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	/** An `else` block's `}` sharing a line with code fails RightCurly, so it cannot be a slice. */
	@Test
	public void testCloseBraceCuddledAfterDoWhileEndingAnElseBodySplitsOff() throws Exception {
		final var lines = inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse {", "\t\t\tdo --x;", "\t\t\twhile (x > 0); }");
		assertEquals(new FixResult(6, 6, List.of("\t\t\twhile (x > 0);", "\t\t}")), fixer.fix(lines, 4, 2));

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed =
				inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse {", "\t\t\tdo --x;", "\t\t\twhile (x > 0);", "\t\t}");
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	/**
	 * `} else {`, `} catch` and `} finally` after code fail RightCurly, and `first(); second();` or
	 * space indentation in the output fails the fixture lint, so none of them can be a slice.
	 */
	@MethodSource("codeAfterBody")
	@ParameterizedTest(name = "{0}")
	public void testCodeAfterBodyMovesBelowTheAddedBrace(
			@Nonnull String name,
			@Nonnull String body,
			int lineIndex,
			int column,
			@Nonnull String emitted,
			@Nonnull String settled
	) throws Exception {
		final var lines = inMethod(body.split("\n"));
		final var replacement = List.of(emitted.split("\n"));
		// the replacement is two lines longer: the added `}` and the code below it
		assertEquals(
				new FixResult(lineIndex, lineIndex + replacement.size() - 3, replacement),
				fixer.fix(lines, lineIndex, column)
		);

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = String.join("\n", inMethod(settled.split("\n")));
		assertEquals(fixed, FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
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
	public void testElseBindingToAnIfInsideTheBracesUnderAMultilineHeaderIsElseRebind() {
		final var lines = inMethod(
				"\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\tif (c) --x;", "\t\t}", "\t\telse", "\t\t\t++x;"
		);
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

	/** A sibling fix can brace the body before a missing-braces event under the same header runs. */
	@Test
	public void testMissingBracesEventOnATwoStatementBlockIsCloseBrace() {
		final var lines = inMethod("\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\t--x;", "\t\t\tm(c);", "\t\t}");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CLOSE_BRACE), fixer.fix(lines, 2, 2));
	}

	/** Space indentation fails the fixture lint, so it cannot be a slice. */
	@ParameterizedTest
	@ValueSource(strings = {"    ", "\t"})
	public void testMultilineHeaderKeepsSpaceIndent(@Nonnull String indent) {
		final var lines = new ArrayList<>(
				inMethod(indent + "if (x > 0", "        && c)", "        x = x", "                + 1;")
		);
		final var fixed = (FixResult) fixer.fix(lines, 2, LineText.extractIndent(lines.get(2)).length());
		final var replaced = lines.subList(fixed.startLine(), fixed.endLine() + 1);
		replaced.clear();
		replaced.addAll(fixed.replacement());
		assertEquals(
				inMethod(indent + "if (x > 0", "        && c) {", "        x = x", "                + 1;", indent + "}"), lines
		);
	}

	@MethodSource("staleMultilineHeaders")
	@ParameterizedTest
	public void testMultilineHeaderUnreportedBodyIsStale(@Nonnull List<String> lines) {
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	/** `} else {` after code fails RightCurly, so it cannot be a slice. */
	@Test
	public void testOneLinerCodeAfterBodyMovesBelow() throws Exception {
		final var lines = inMethod(
				"\t\tif (x > 0) {", "\t\t\tif (c) return; } else {", "\t\t\tfirst();", "\t\t\tsecond();", "\t\t}"
		);
		assertEquals(
				new FixResult(3, 3, List.of("\t\t\tif (c)", "\t\t\t\treturn;", "\t\t} else {")),
				fixer.fix(lines, 3, 3)
		);

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = inMethod(
				"\t\tif (x > 0) {",
				"\t\t\tif (c)",
				"\t\t\t\treturn;",
				"\t\t} else {",
				"\t\t\tfirst();",
				"\t\t\tsecond();",
				"\t\t}"
		);
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	@Test
	public void testOneLinerOnTheMethodsLineMovesTheCloseBraceToTheMethodsIndent() {
		final var lines = List.of("class T {", "\tvoid m(boolean c) { if (c) m(c); }", "}");
		assertEquals(
				new FixResult(1, 1, List.of("\tvoid m(boolean c) { if (c)", "\t\tm(c);", "\t}")),
				fixer.fix(lines, 1, 21)
		);
	}

	@Test
	public void testSingleLineBracelessBodyIsStale() {
		final var lines = List.of(
				"class T {", "\tint m(int x) {", "\t\tif (x > 0)", "\t\t\treturn x;", "\t\treturn 0;", "\t}", "}"
		);
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 2, 2));
	}

	@Test
	public void testTerminatorAtWhileColumnPastItsLineThrows() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		final var shape = new DoWhileShape(3, 4, 17, false, false);
		assertThrows(IllegalStateException.class, () -> ControlFlowBracesFixer.terminatorAt(lines, shape));
	}

	@Test
	public void testTerminatorAtWhileLineOffTheBufferThrows() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		final var shape = new DoWhileShape(3, lines.size(), 2, false, false);
		assertThrows(IllegalStateException.class, () -> ControlFlowBracesFixer.terminatorAt(lines, shape));
	}

	@Test
	public void testTerminatorAtWhileOnItsLineSplitsIt() {
		final var lines = inMethod("\t\tdo", "\t\t\t--x;", "\t\twhile (x > 0);");
		assertEquals(16, lines.get(4).length());
		assertEquals(
				new Terminator(4, 2, "", "while (x > 0);"),
				ControlFlowBracesFixer.terminatorAt(lines, new DoWhileShape(3, 4, 2, false, false))
		);
		assertEquals(
				new Terminator(4, 16, "\t\twhile (x > 0);", ""),
				ControlFlowBracesFixer.terminatorAt(lines, new DoWhileShape(3, 4, 16, false, false))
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

	@Test
	public void testUnwrapsBracesHeaderEndOffTheBufferIsFalse() {
		final var keyword = ifKeyword(MULTILINE_HEADER_UNNECESSARY_BRACES);
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(MULTILINE_HEADER_UNNECESSARY_BRACES.subList(0, 3), keyword));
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
		final var keyword =
				requireNonNull(AstQuery.findNodeAt(root, lineIndex, 2, node -> node.getType() == tokenType));
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(lines, keyword));
	}

	@MethodSource("multilineHeadersKeepingTheirBraces")
	@ParameterizedTest
	public void testUnwrapsBracesMultilineHeaderKeptBracesIsFalse(@Nonnull List<String> lines) {
		assertFalse(ControlFlowBracesFixer.unwrapsBraces(lines, ifKeyword(lines)));
	}

	@Test
	public void testUnwrapsBracesMultilineHeaderUnwraps() {
		final var keyword = ifKeyword(MULTILINE_HEADER_UNNECESSARY_BRACES);
		assertTrue(ControlFlowBracesFixer.unwrapsBraces(MULTILINE_HEADER_UNNECESSARY_BRACES, keyword));
	}
}