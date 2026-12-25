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
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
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
		final var commented = braced.replace("use(v);", "use(v); /* a\n\t\t\t\t\t\t\tb */");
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
						"else of the enclosing block, behind a comment spanning lines",
						"\t\tif (x > 0) {\n" + body + " /* a\n\t\t\t\t\t\t\tb */ } else {" + twoCalls,
						3,
						3,
						commented + "\n\t\t} else {",
						"\t\tif (x > 0) {\n" + commented + "\n\t\t} else {" + twoCalls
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

	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> commentsBesideABrace() {
		return Stream.of(
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) { /* guard */", "\t\t\t--x;", "\t\t}"),
				inMethod("\t\tif (x > 0)", "\t\t{ /* g */", "\t\t\t--x;", "\t\t}"),
				inMethod("\t\tif (x > 0)", "\t\t{ // g", "\t\t\t--x;", "\t\t}"),
				inMethod("\t\tif (x > 0)", "\t\t/* n */ {", "\t\t\t--x;", "\t\t}"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\t--x;", "\t\t/* d */ }")
		);
	}

	/** A method body, the body the whole pipeline ends at, and the errors left there. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> commentsNearEmptyStatementsAndDirectives() {
		final var empty = "if (c && next(x));";
		final var emptyIf = List.of("Remove the empty if body (preserve any side effects in the condition).");
		final var bracesAndEmptyIf = List.of(
				"Remove the unnecessary braces from the single-line control flow body.", emptyIf.getFirst()
		);
		final var cuddled = "\t\tif (x > 5) {\n\t\t\tfirst();\n\t\t\tsecond();\n\t\t} else";
		final var split = "'else' whose body is an 'if' on the next line must be written as 'else if'.";
		final var uses = "\n\t\t\tuse(1);\n\t\t\tuse(2);\n\t\t}";
		return Stream.of(
				Arguments.of(
						"comment ahead of a cuddled else's own-line brace",
						cuddled + "\n\t\t/* n */ {\n\t\t\t" + empty + "\n\t\t}",
						cuddled + " {\n\t\t\t/* n */\n\t\t\t" + empty + "\n\t\t}",
						emptyIf
				),
				Arguments.of(
						"comment line ahead of a cuddled else's own-line brace",
						cuddled + "\n\t\t\t// n\n\t\t{\n\t\t\t" + empty + "\n\t\t}",
						cuddled + " {\n\t\t\t// n\n\t\t\t" + empty + "\n\t\t}",
						emptyIf
				),
				Arguments.of(
						"comment between a cuddled else and its brace",
						cuddled + " /* n */ {\n\t\t\t" + empty + "\n\t\t}",
						cuddled + " /* n */ {\n\t\t\t" + empty + "\n\t\t}",
						bracesAndEmptyIf
				),
				Arguments.of(
						"comment behind a cuddled else's own-line brace",
						cuddled + "\n\t\t{ /* a */\n\t\t\t" + empty + "\n\t\t}",
						cuddled + " { /* a */\n\t\t\t" + empty + "\n\t\t}",
						bracesAndEmptyIf
				),
				Arguments.of(
						"else behind a statement on its line",
						"\t\tif (x > 5)\n\t\t\telsewhere(); else { // note\n\t\t\t" + empty + "\n\t\t}",
						"\t\tif (x > 5)\n\t\t\telsewhere(); else { // note\n\t\t\t" + empty + "\n\t\t}",
						bracesAndEmptyIf
				),
				Arguments.of(
						"comment spanning lines between an else and its brace",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse /* a\n\t\t\t\tb */ {\n\t\t\tif (c) { --x; }\n\t\t}",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse { /* a\n\t\t\t\tb */\n\t\t\tif (c) { --x; }\n\t\t}",
						List.of()
				),
				Arguments.of(
						"comment spanning lines between a cuddled else and its brace",
						cuddled + "\n\t\t/* a\n\t\t\t\tb */ {\n\t\t\tif (c) { use(2); }\n\t\t}",
						cuddled + " {\n\t\t\t/* a\n\t\t\t\t\tb */\n\t\t\tif (c) { use(2); }\n\t\t}",
						List.of()
				),
				Arguments.of(
						"comment spanning lines above a plain else body",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse /* a\n\t\t\t\tb */ {\n\t\t\tuse(2);\n\t\t}",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse /* a\n\t\t\t\tb */\n\t\t\tuse(2);",
						List.of()
				),
				Arguments.of(
						"comment marking an empty else ahead of it",
						"\t\tif (c) {\n\t\t\tuse(1);\n\t\t/* nothing to do */ } else;",
						"\t\tif (c)\n\t\t\tuse(1);\n\t\t/* nothing to do */ else;",
						List.of()
				),
				Arguments.of(
						"directive ahead of a do-while's while",
						"\t\tdo {\n\t\t\t--x;\n\t\t/* NOSONAR */ } while (next(x));",
						"\t\tdo --x;\n\t\t/* NOSONAR */ while (next(x));",
						List.of()
				),
				Arguments.of(
						"directive and comment around a do-while's close brace",
						"\t\tdo {\n\t\t\t--x;\n\t\t/* NOSONAR */ } /* b */ while (next(x));",
						"\t\tdo --x;\n\t\t/* NOSONAR */ /* b */ while (next(x));",
						List.of()
				),
				Arguments.of(
						"plain comment ahead of an else",
						"\t\tif (c) {\n\t\t\tuse(1);\n\t\t/* d */ } else use(x);",
						"\t\tif (c)\n\t\t\tuse(1);\n\t\t\t/* d */\n\t\telse\n\t\t\tuse(x);",
						List.of()
				),
				Arguments.of(
						"brace comment under an else behind an empty if",
						"\t\tif (c && next(x)); else\n\t\t{ // note\n\t\t\tuse(1);\n\t\t}",
						"\t\tif (c && next(x)); else\n\t\t\t// note\n\t\t\tuse(1);",
						emptyIf
				),
				Arguments.of(
						"brace comment of two statements under an else behind an empty if",
						"\t\tif (c && next(x)); else\n\t\t{ // note" + uses,
						"\t\tif (c && next(x)); else {\n\t\t\t// note" + uses,
						emptyIf
				),
				Arguments.of(
						"brace comment under an else behind a statement",
						"\t\tif (c) use(1); else\n\t\t{ // note\n\t\t\tuse(2);\n\t\t}",
						"\t\tif (c)\n\t\t\tuse(1);\n\t\telse // note\n\t\t\tuse(2);",
						List.of()
				),
				Arguments.of(
						"else-if merge ahead of an empty if",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse // note\n\t\t\tif (c) { use(2); } " + empty,
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\t// note\n\t\telse if (c) { use(2); } " + empty,
						emptyIf
				),
				Arguments.of(
						"cuddled else-if merge ahead of an empty if",
						cuddled + " // note\n\t\t\tif (c) { use(2); } " + empty,
						cuddled + " if (c) { use(2); } // note\n\t\t" + empty,
						emptyIf
				),
				Arguments.of(
						"cuddled else-if merge ahead of an empty if, header spanning lines",
						cuddled + " // note\n\t\t\tif (c\n\t\t\t\t\t&& x > 1) { use(2); } " + empty,
						cuddled + " if (c\n\t\t\t\t&& x > 1) { use(2); } // note\n\t\t" + empty,
						emptyIf
				),
				Arguments.of(
						"else-if merge behind an empty if",
						"\t\tif (c && next(x)); else\n\t\t\t/* note */ if (c)\n\t\t\t\tuse(2);",
						"\t\tif (c && next(x)); else\n\t\t\t/* note */ if (c)\n\t\t\t\tuse(2);",
						List.of(emptyIf.getFirst(), split)
				),
				Arguments.of(
						"else-if merge ahead of a statement",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse // note\n\t\t\tif (c) { use(2); } use(3);",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse if (c) { use(2); }\n\t\tuse(3); // note",
						List.of()
				),
				Arguments.of(
						"directive on an own-line brace",
						"\t\tif (next(x))\n\t\t{ // NOSONAR" + uses,
						"\t\tif (next(x)) {\n\t\t\t// NOSONAR" + uses,
						List.of()
				),
				Arguments.of(
						"directive in a one-line block",
						"\t\tif (next(x))\n\t\t{ /* NOSONAR */ use(1); use(2); }",
						"\t\tif (next(x)) {\n\t\t\t/* NOSONAR */ use(1);\n\t\t\tuse(2);\n\t\t}",
						List.of()
				),
				Arguments.of(
						"plain comment on an own-line brace",
						"\t\tif (next(x))\n\t\t{ // note" + uses,
						"\t\tif (next(x)) { // note" + uses,
						List.of()
				),
				Arguments.of(
						"comment beside a later empty if, ahead of an else-if merge",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse\n\t\t\t/* note */ if (c) { use(2); } " + empty,
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse if (c) { use(2); } " + empty + " /* note */",
						List.of()
				),
				Arguments.of(
						"comment beside a later empty if, ahead of a cuddled else-if merge",
						cuddled + "\n\t\t\t/* note */ if (c) { use(2); } " + empty,
						cuddled + " if (c) { use(2); } " + empty + " /* note */",
						List.of()
				),
				Arguments.of(
						"comment off the line of a cuddled else's empty if",
						cuddled + " // note\n\t\t\t" + empty,
						cuddled + " // note\n\t\t\t" + empty,
						List.of(split, emptyIf.getFirst())
				),
				Arguments.of(
						"comment joining a cuddled else's empty if that has one",
						cuddled + " // note\n\t\t\t" + empty + " // why",
						cuddled + " " + empty + " // why // note",
						List.of()
				),
				Arguments.of(
						"brace behind an empty loop of a commented cuddled else",
						cuddled + " { // drain\n\t\t\tif (c)\n\t\t\t\twhile (next(x)); }",
						cuddled + " { // drain\n\t\t\tif (c)\n\t\t\t\twhile (next(x));\n\t\t}",
						List.of()
				),
				Arguments.of(
						"brace behind the body of a cuddled else, comment spanning lines",
						cuddled + " { /* a\n\t\t\t\tb */ if (c)\n\t\t\t\tuse(1); }",
						cuddled + " { /* a\n\t\t\t\tb */ if (c)\n\t\t\t\tuse(1);\n\t\t}",
						List.of()
				),
				Arguments.of(
						"brace behind the body of a cuddled else, directive",
						cuddled + " { // NOSONAR\n\t\t\tif (c)\n\t\t\t\tuse(1); }",
						cuddled + " { // NOSONAR\n\t\t\tif (c)\n\t\t\t\tuse(1);\n\t\t}",
						List.of()
				),
				Arguments.of(
						"directive on a cuddled else's own-line brace",
						cuddled + "\n\t\t{ // NOSONAR\n\t\t\tif (next(x)) { use(2); }\n\t\t}",
						cuddled + " {\n\t\t\t// NOSONAR\n\t\t\tif (next(x)) { use(2); }\n\t\t}",
						List.of()
				),
				Arguments.of(
						"directive between a cuddled else and its own-line brace",
						cuddled + " // NOSONAR\n\t\t{\n\t\t\tif (next(x)) { use(2); }\n\t\t}",
						cuddled + " {\n\t\t\t// NOSONAR\n\t\t\tif (next(x)) { use(2); }\n\t\t}",
						List.of()
				),
				Arguments.of(
						"directive on a split else",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse // NOSONAR\n\t\t\tif (next(x))\n\t\t\t\tuse(2);",
						"\t\tif (x > 5)\n\t\t\tfirst();\n\t\t// NOSONAR\n\t\telse if (next(x))\n\t\t\tuse(2);",
						List.of()
				),
				Arguments.of(
						"directive on a cuddled split else",
						cuddled + " // NOSONAR\n\t\t\tif (next(x))\n\t\t\t\tuse(2);",
						cuddled + " // NOSONAR\n\t\t\tif (next(x))\n\t\t\t\tuse(2);",
						List.of(split)
				),
				Arguments.of(
						"directive between a cuddled else and its if",
						cuddled + "\n\t\t\t// region tuning\n\t\t\tif (next(x))\n\t\t\t\tuse(2);",
						cuddled + "\n\t\t\t// region tuning\n\t\t\tif (next(x))\n\t\t\t\tuse(2);",
						List.of(split)
				),
				Arguments.of(
						"directive on a cuddled else's if",
						cuddled + "\n\t\t\t/* NOSONAR */ if (next(x))\n\t\t\t\tuse(2);",
						cuddled + " if (next(x)) /* NOSONAR */\n\t\t\tuse(2);",
						List.of()
				),
				Arguments.of(
						"directive on a cuddled else's brace, ahead of an empty if",
						cuddled + " { // NOSONAR\n\t\t\t" + empty + "\n\t\t}",
						cuddled + " {\n\t\t\t// NOSONAR\n\t\t\t" + empty + "\n\t\t}",
						emptyIf
				),
				Arguments.of(
						"comment on a cuddled else whose if has its ; below",
						cuddled + " // note\n\t\t\tif (next(x))\n\t\t\t\t; // why",
						cuddled + " if (next(x)) // note\n\t\t\t; // why",
						List.of()
				),
				Arguments.of(
						"comment ahead of a cuddled else's if whose ; is on a later line",
						cuddled + "\n\t\t\t/* note */ if (c\n\t\t\t\t\t&& next(x));",
						cuddled + "\n\t\t\t/* note */ if (c\n\t\t\t\t\t&& next(x));",
						List.of(split, emptyIf.getFirst())
				),
				Arguments.of(
						"text block opened behind the last body of an else-if merge",
						"\t\tString s;\n\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse\n\t\t\tif (c)\n\t\t\t\tuse(2); "
								+ "s = \"\"\"\n\t\t\t\t\t\ta\n\t\t\t\tb\n\t\t\"\"\"\n\t\t+ x;",
						"\t\tfinal String s;\n\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse if (c)\n\t\t\tuse(2);\n"
								+ "\t\ts = \"\"\"\n\t\t\t\t\t\ta\n\t\t\t\tb\n\t\t\"\"\"\n\t\t+ x;",
						List.of()
				),
				Arguments.of(
						"comment ahead of an inner else, below a brace split off a text block",
						"\t\tString s;\n\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse\n\t\t\tif (c) {\n\t\t\t\tuse(2);\n"
								+ "\t\t\t\ts = \"\"\"\n\t\t\t\t\t\ta\n\t\t\t\t\t\t\"\"\"; }\n\t\t\t\t// c\n"
								+ "\t\t\telse\n\t\t\t\tsecond();",
						"\t\tfinal String s;\n\t\tif (x > 5)\n\t\t\tfirst();\n\t\telse if (c) {\n\t\t\tuse(2);\n"
								+ "\t\t\ts = \"\"\"\n\t\t\t\t\t\ta\n\t\t\t\t\t\t\"\"\";\n\t\t}\n\t\t// c\n"
								+ "\t\telse\n\t\t\tsecond();",
						List.of()
				),
				Arguments.of(
						"code behind an inner close brace",
						"\t\tfor (var v : a)\n\t\t\tif (v > 0) {\n\t\t\t\tuse(v);\n\t\t\t} first();",
						"\t\tfor (var v : a) {\n\t\t\tif (v > 0)\n\t\t\t\tuse(v);\n\t\t}\n\t\tfirst();",
						List.of()
				),
				Arguments.of(
						"directive and code around an inner close brace",
						"\t\tfor (var v : a)\n\t\t\tif (v > 0) {\n\t\t\t\tuse(v);\n\t\t\t/* NOSONAR */ } first();",
						"\t\tfor (var v : a) {\n\t\t\tif (v > 0)\n\t\t\t\tuse(v);\n\t\t}\n\t\t/* NOSONAR */ first();",
						List.of()
				)
		);
	}

	/**
	 * A one-line declaration body under each brace-removal route: a braced do, an own-line `{`, a `{` on the
	 * header's line, the last two also under a header spanning lines and behind a comment opened on the `{` line.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> declarationBodies() {
		return Stream.of(
				inMethod("\t\tdo {", "\t\t\tint y = x;", "\t\t} while (--x > 0);"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t{", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) {", "\t\t\tint y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0)", "\t\t{ /* a", "\t\t\t\tb */ int y = x;", "\t\t}"),
				inMethod("\t\tif (x > 0) { /* a", "\t\t\t\tb */ int y = x;", "\t\t}")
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

	/** Braces under a multi-line header that fixing keeps: code on the `{` line, a `}` only split off the body. */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> multilineHeadersKeepingTheirBraces() {
		return Stream.of(
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c) { --x;", "\t\t}"),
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
	 * A body whose array initializer opens a `{` on its one line and closes it on the next, under each
	 * brace-removal route.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<List<String>> unbalancedBodies() {
		return Stream.of(
				inMethod("\t\tdo {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t} while (--x > 0);"),
				inMethod("\t\tif (x > 0)", "\t\t{", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0", "\t\t\t\t&& c)", "\t\t{", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\ta = new int[] {", "\t\t\t};", "\t\t}"),
				inMethod("\t\tif (x > 0) {", "\t\t\ta = new int[] {", "\t\t\t}; }"),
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

	/** Space indentation fails the fixture lint, so it cannot be a slice. */
	@Test
	public void testCloseBraceCommentInASpaceIndentedLoopStaysInside() throws Exception {
		final var file = tempDir.resolve("T.java");
		final var lines =
				inMethod("    for (var v : a)", "        if (v > 0) {", "            use(v);", "        /* d */ }");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = inMethod(
				"    for (var v : a) {",
				"        if (v > 0)",
				"            use(v);",
				"        \t/* d */",
				"    }"
		);
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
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

	/** An `else` block's `}` behind a comment fails RightCurly, so it cannot be a slice. */
	@Test
	public void testCommentBeforeTheCloseBraceOfAnElseBodyMovesBelowTheBody() throws Exception {
		final var lines = inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse {", "\t\t\t--x;", "\t\t/* d */ }");
		assertEquals(
				new FixResult(4, 6, List.of("\t\telse", "\t\t\t--x;", "\t\t\t/* d */")), fixer.fix(lines, 4, 2)
		);

		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", lines));
		final var fixed = inMethod("\t\tif (c)", "\t\t\t++x;", "\t\telse", "\t\t\t--x;", "\t\t\t/* d */");
		assertEquals(String.join("\n", fixed), FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));
	}

	/**
	 * An empty body fails EmptyBody, code beside a `}` fails RightCurly and two statements on a line fail
	 * OneStatementPerLine, so none of these can be a slice.
	 */
	@MethodSource("commentsNearEmptyStatementsAndDirectives")
	@ParameterizedTest(name = "{0}")
	public void testCommentNeverHidesAnEmptyStatementOrMovesADirective(
			@Nonnull String name, @Nonnull String body, @Nonnull String settled, @Nonnull List<String> remaining
	) throws Exception {
		final var file = tempDir.resolve("T.java");
		Files.writeString(file, String.join("\n", inMethod(body.split("\n"))));
		final var fixed = String.join("\n", inMethod(settled.split("\n")));
		assertEquals(fixed, FullPipelineRunner.runFixToFixedPoint(file.toFile(), MIN_SDK));

		final var errors = FullPipelineRunner.runChecks(file.toFile(), MIN_SDK).stream()
				.filter(event -> event.getSeverityLevel() == SeverityLevel.ERROR)
				.map(AuditEvent::getMessage)
				.toList();
		assertEquals(remaining, errors);
		final var secondRun = FullPipelineRunner.runUntilSettled(
				file.toFile(), MIN_SDK, CheckstyleFixAction.MAX_FIX_PASSES
		);
		assertEquals(fixed, secondRun.content());
		assertEquals(1, secondRun.passes());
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

	/** An `if` with an empty body ahead of an `else` fails EmptyBody, so it cannot be a slice. */
	@Test
	public void testElseIfMergeBehindAnEmptyIfIsEmptyStatement() {
		final var lines = inMethod("\t\tif (c && m(x)); else", "\t\t\t/* note */ if (c)", "\t\t\t\t--x;");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_EMPTY_STATEMENT), fixer.fix(lines, 2, 18));
	}

	/** An `if` with an empty body fails EmptyBody, so it cannot be a slice. */
	@Test
	public void testElseIfMergeOfACuddledElseCommentedOffTheEmptyIfIsEmptyStatement() {
		final var lines =
				inMethod("\t\tif (c) {", "\t\t\t--x;", "\t\t\t++x;", "\t\t} else // note", "\t\t\tif (c && m(x));");
		assertEquals(new SkipResult(SkipMessages.CONTROL_FLOW_SKIP_EMPTY_STATEMENT), fixer.fix(lines, 5, 4));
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

	/** A stray `;` fails EmptyBody in the fixture lint, so it cannot be a slice. */
	@Test
	public void testMissingBracesStraySemicolonAheadOfAnOpenCommentStaysInside() {
		final var lines = inMethod("\t\tif (c)", "\t\t\tx = x", "\t\t\t\t\t+ 1;; /* a", "\t\t\t\t\t\tb */");
		assertEquals(
				new FixResult(
						2,
						5,
						List.of("\t\tif (c) {", "\t\t\tx = x", "\t\t\t\t\t+ 1;; /* a", "\t\t\t\t\t\tb */", "\t\t}")
				),
				fixer.fix(lines, 2, 2)
		);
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

	@MethodSource("commentsBesideABrace")
	@ParameterizedTest
	public void testUnwrapsBracesCommentBesideABraceUnwraps(@Nonnull List<String> lines) {
		assertTrue(ControlFlowBracesFixer.unwrapsBraces(lines, ifKeyword(lines)));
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