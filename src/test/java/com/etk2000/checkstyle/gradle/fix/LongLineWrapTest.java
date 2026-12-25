package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.etk2000.checkstyle.TestResources;
import com.etk2000.checkstyle.gradle.fix.LongLineWrap.Rewrap;
import com.etk2000.checkstyle.gradle.fix.LongLineWrap.Round;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The shapes of {@link LongLineWrap} no slice can hold, and its idempotence on the slices whose
 * settled output it wrapped. {@code rewrap} does not weigh the line against the limit, so most rows
 * are short.
 */
public class LongLineWrapTest {
	private static final Pattern CSV_SEPARATOR = Pattern.compile(", ");
	private static final String LONG_COMMENT = "// " + "x".repeat(120);
	/** A backslash and {@code u}, kept apart so the source holds no Unicode escape. */
	private static final String UNICODE_ESCAPE = "\\" + "u";
	private static final String ESCAPED_APOSTROPHE = UNICODE_ESCAPE + "0027";
	private static final String ESCAPED_BACKSLASH = UNICODE_ESCAPE + "005C";

	@CheckReturnValue
	@Nonnull
	private static List<String> indented(@Nonnull String indent, @Nonnull String statement) {
		return List.of("class T {", "    long m() {", indent + statement, "    }", "}");
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> inMethod(@Nonnull String... body) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		lines.add("\tvoid m() {");
		lines.addAll(List.of(body));
		lines.add("\t}");
		lines.add("}");
		return lines;
	}

	@CheckReturnValue
	@Nullable
	private static Rewrap rewrap(@Nonnull List<String> lines, int lineIndex) {
		assertNotNull(FixerAst.withAstUncached(lines, root -> root), "the row does not parse");
		return FixerAst.withAstUncached(lines, root -> LongLineWrap.rewrap(Round.of(lines, root), lineIndex));
	}

	private static Stream<Arguments> rewrapAllLeavesAnEscapedDelimiterLineAloneProvider() {
		final var tail = " + name + " + "b".repeat(110);
		return Stream.of(
				Arguments.of("expression lambda", "\t\tnames.forEach(name -> System.out.println(\"can" + ESCAPED_APOSTROPHE + "t\"" + tail + "));"),
				Arguments.of("block lambda", "\t\tnames.forEach(name -> { System.out.println(\"can" + ESCAPED_APOSTROPHE + "t\"" + tail + "); });"),
				Arguments.of("chained constructor", "\t\tuse(new Holder().put(\"can" + ESCAPED_APOSTROPHE + "t\", " + "b".repeat(110) + "));")
		);
	}

	/**
	 * Every slice whose pipeline output went through the re-wrap: each case of the
	 * {@code cases.part-rewrap*} pipeline files, and each slice
	 * {@link CheckstyleFixIntegrationTest#testFixUntilSettledFixesPastTheLimit} settles.
	 */
	private static Stream<Arguments> rewrapAllLeavesSettledOutputAloneProvider() throws Exception {
		final var arguments = new ArrayList<Arguments>();
		for (var part : List.of("", "2", "3", "4")) {
			final var file = "/com/etk2000/checkstyle/inputs/" + PIPELINE_TOPIC + "/cases.part-rewrap" + part + ".in.java";
			for (var caseName : TestResources.caseNamesIn(TestResources.readResourceLines(file)))
				arguments.add(Arguments.of(PIPELINE_TOPIC, caseName));
		}
		final var pastTheLimit = CheckstyleFixIntegrationTest.class
				.getDeclaredMethod("testFixUntilSettledFixesPastTheLimit", String.class, String.class, int.class)
				.getAnnotation(CsvSource.class);
		for (var row : pastTheLimit.value()) {
			final var columns = CSV_SEPARATOR.split(row);
			arguments.add(Arguments.of(columns[0], columns[1]));
		}
		return arguments.stream();
	}

	/**
	 * {@code return x R y I z R w;} for every pair of one operator per precedence level, lowest first,
	 * and {@code return x R (y I z) R w;} for every I looser than R: only the loosest level breaks.
	 */
	private static Stream<Arguments> rewrapBreaksAtTheRootLevelOnlyProvider() {
		final var operators = List.of("||", "&&", "|", "^", "&", "==", "<", "<<", "+", "*");
		final var x = "x".repeat(50);
		final var y = "y".repeat(8);
		final var z = "z".repeat(8);
		final var w = "w".repeat(60);
		final var arguments = new ArrayList<Arguments>();
		for (var r = 0; r < operators.size(); ++r) {
			final var root = operators.get(r);
			for (var i = 0; i < operators.size(); ++i) {
				final var inner = operators.get(i);
				final var statement = "return " + x + " " + root + " " + y + " " + inner + " " + z + " " + root + " " + w + ";";
				final var expected = i >= r
						? List.of("\t\treturn " + x + " " + root + " " + y + " " + inner + " " + z, "\t\t\t\t" + root + " " + w + ";")
						: List.of("\t\treturn " + x + " " + root + " " + y, "\t\t\t\t" + inner + " " + z + " " + root + " " + w + ";");
				arguments.add(Arguments.of(root + " around " + inner, statement, expected));
				if (i < r) {
					final var parenthesized = "return " + x + " " + root + " (" + y + " " + inner + " " + z + ") " + root + " " + w + ";";
					final var kept = List.of("\t\treturn " + x + " " + root + " (" + y + " " + inner + " " + z + ")", "\t\t\t\t" + root + " " + w + ";");
					arguments.add(Arguments.of(root + " around (" + inner + ")", parenthesized, kept));
				}
			}
		}
		return arguments.stream();
	}

	private static Stream<Arguments> rewrapIndentsWithTabsProvider() {
		final var spaces = " ".repeat(8);
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		return Stream.of(
				Arguments.of(
						"declarators, spaces",
						indented(spaces, "long " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2;"),
						List.of("\t\tlong " + "a".repeat(60) + " = 1,", "\t\t\t\t" + "b".repeat(60) + " = 2;")
				),
				Arguments.of("assignment, spaces", indented(spaces, "accumulatedTotal = first;"), List.of("\t\taccumulatedTotal =", "\t\t\t\tfirst;")),
				Arguments.of("assignment, a tab then spaces", indented("\t    ", "accumulatedTotal = first;"), List.of("\t\taccumulatedTotal =", "\t\t\t\tfirst;")),
				Arguments.of("arguments, spaces", indented(spaces, "accumulate(first, second);"), List.of("\t\taccumulate(", "\t\t\t\tfirst, second", "\t\t);")),
				Arguments.of("arguments, spaces around a tab", indented("  \t  ", "accumulate(first, second);"), List.of("\taccumulate(", "\t\t\tfirst, second", "\t);")),
				Arguments.of("lambda argument, spaces", indented(spaces, "use(x -> transform(first, second));"), List.of("\t\tuse(x ->", "\t\t\t\ttransform(first, second)", "\t\t);")),
				Arguments.of("returned conjunction, a tab then spaces", indented("\t    ", "return " + x + " && " + y + ";"), List.of("\t\treturn " + x, "\t\t\t\t&& " + y + ";")),
				Arguments.of("returned sum, spaces", indented(spaces, "return " + x + " + " + y + ";"), List.of("\t\treturn " + x, "\t\t\t\t+ " + y + ";")),
				Arguments.of("returned ternary, spaces", indented(spaces, "return flag ? first : second;"), List.of("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: second;")),
				Arguments.of("sole ternary argument, spaces", indented(spaces, "use(flag ? first : second);"), List.of("\t\tuse(flag", "\t\t\t\t? first", "\t\t\t\t: second", "\t\t);"))
		);
	}

	private static Stream<Arguments> rewrapMovesProvider() {
		final var textBlockEnd = " ".repeat(12) + "\"\"\"); ";
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		return Stream.of(
				Arguments.of(
						"condition one column shorter once broken",
						inMethod("\t\tif (abcd && " + "x".repeat(120) + ")", "\t\t\tuse();"),
						2,
						2,
						List.of("\t\tif (abcd", "\t\t\t\t&& " + "x".repeat(120) + ")")
				),
				Arguments.of(
						"do-while condition on its body's closing brace line",
						inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (!cancelled && " + x + " && " + y + ");"),
						4,
						4,
						List.of("\t\t} while (!cancelled && " + x, "\t\t\t\t&& " + y + ");")
				),
				Arguments.of(
						"do-while condition whose closing brace line fits the limit once broken",
						inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (" + "a".repeat(103) + " && b);"),
						4,
						4,
						List.of("\t\t} while (" + "a".repeat(103), "\t\t\t\t&& b);")
				),
				Arguments.of(
						"type bound's & in a header splitting its parameters",
						List.of("class T {", "\t<T extends Number & Comparable<T>> long m(long " + x + ", long " + y + ") {", "\t\treturn 1;", "\t}", "}"),
						1,
						1,
						List.of("\t<T extends Number & Comparable<T>> long m(", "\t\t\tlong " + x + ",", "\t\t\tlong " + y, "\t) {")
				),
				Arguments.of(
						"ternary condition ending the line in a declaration",
						inMethod("\t\tfinal long total = " + x + " > " + y, "\t\t\t\t? 1", "\t\t\t\t: 2;"),
						2,
						2,
						List.of("\t\tfinal long total = " + x, "\t\t\t\t> " + y)
				),
				Arguments.of(
						"ternary condition ending the line in an assignment statement",
						inMethod("\t\ttotal = " + x + " > " + y, "\t\t\t\t? 1", "\t\t\t\t: 2;"),
						2,
						2,
						List.of("\t\ttotal = " + x, "\t\t\t\t> " + y)
				),
				Arguments.of(
						"operator in a class body opened on the line, which gives way to the = break",
						inMethod("\t\tuse(", "\t\t\t\tnew Holder() { long count = " + x + " + " + y + ";", "\t\t\t\t}", "\t\t);"),
						3,
						3,
						List.of("\t\t\t\tnew Holder() { long count =", "\t\t\t\t\t\t" + x + " + " + y + ";")
				),
				Arguments.of(
						"ternary condition ending the line in an argument",
						inMethod("\t\tuse(", "\t\t\t\tfirst,", "\t\t\t\t" + x + " > " + y, "\t\t\t\t\t\t? 1", "\t\t\t\t\t\t: 2", "\t\t);"),
						4,
						4,
						List.of("\t\t\t\t" + x, "\t\t\t\t\t\t> " + y)
				),
				Arguments.of(
						"ternary condition ending the line in an annotation's value",
						List.of("class T {", "\t@Maxima(", "\t\t\t" + x + " > " + y, "\t\t\t\t\t? 1", "\t\t\t\t\t: 2", "\t)", "\tlong value;", "}"),
						2,
						2,
						List.of("\t\t\t" + x, "\t\t\t\t\t> " + y)
				),
				Arguments.of(
						"ternary condition ending the line in an if condition",
						inMethod("\t\tif (" + x + " > " + y, "\t\t\t\t? first : second)", "\t\t\tuse();"),
						2,
						2,
						List.of("\t\tif (" + x, "\t\t\t\t> " + y)
				),
				Arguments.of(
						"false branch led by its colon",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " + " + y + ";"),
						4,
						4,
						List.of("\t\t\t\t: " + x, "\t\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"true branch led by its question mark",
						inMethod("\t\treturn flag", "\t\t\t\t? " + x + " + " + y, "\t\t\t\t: second;"),
						3,
						3,
						List.of("\t\t\t\t? " + x, "\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"false branch of a ternary nested in a false branch",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: other", "\t\t\t\t\t\t? second", "\t\t\t\t\t\t: " + x + " + " + y + ";"),
						6,
						6,
						List.of("\t\t\t\t\t\t: " + x, "\t\t\t\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"true branch of a ternary nested in a false branch",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: other", "\t\t\t\t\t\t? " + x + " + " + y, "\t\t\t\t\t\t: second;"),
						5,
						5,
						List.of("\t\t\t\t\t\t? " + x, "\t\t\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"false branch of a ternary nested in a true branch whose : is on a later line",
						inMethod("\t\treturn flag", "\t\t\t\t? other", "\t\t\t\t\t\t? first", "\t\t\t\t\t\t: " + x + " + " + y, "\t\t\t\t: second;"),
						5,
						5,
						List.of("\t\t\t\t\t\t: " + x, "\t\t\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"false branch of a sole ternary argument",
						inMethod("\t\tuse(flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " + " + y, "\t\t);"),
						4,
						4,
						List.of("\t\t\t\t: " + x, "\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"true branch of a sole ternary argument",
						inMethod("\t\tuse(flag", "\t\t\t\t? " + x + " + " + y, "\t\t\t\t: second", "\t\t);"),
						3,
						3,
						List.of("\t\t\t\t? " + x, "\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"operand line of an argument alone on its lines",
						inMethod("\t\tuse(", "\t\t\t\tfirst", "\t\t\t\t\t\t+ " + x + " * " + y, "\t\t);"),
						4,
						4,
						List.of("\t\t\t\t\t\t+ " + x, "\t\t\t\t\t\t\t\t* " + y)
				),
				Arguments.of(
						"first line exactly at the limit",
						indented("\t\t", "return " + "a".repeat(105) + " + b;"),
						2,
						2,
						List.of("\t\treturn " + "a".repeat(105), "\t\t\t\t+ b;")
				),
				Arguments.of(
						"chain mixing the operators of one level",
						inMethod("\t\treturn " + x + " - " + y + " + " + "w".repeat(8) + ";"),
						2,
						2,
						List.of("\t\treturn " + x, "\t\t\t\t- " + y + " + " + "w".repeat(8) + ";")
				),
				Arguments.of(
						"third field declarator continuing a declaration list",
						List.of("class T {", "\tlong first = 1,", "\t\t\tsecond = 2,", "\t\t\tthird = " + x + " + " + y + ";", "}"),
						3,
						3,
						List.of("\t\t\tthird = " + x, "\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"false branch led by its colon in an annotation's value",
						List.of("class T {", "\t@Maxima(", "\t\t\tflag", "\t\t\t\t\t? first", "\t\t\t\t\t: " + x + " + " + y, "\t)", "\tlong value;", "}"),
						4,
						4,
						List.of("\t\t\t\t\t: " + x, "\t\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"expression lambda body of a declarator",
						inMethod("\t\tfinal LongSupplier total = () -> " + x + " + " + y + ";"),
						2,
						2,
						List.of("\t\tfinal LongSupplier total = () -> " + x, "\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"argument of a new alone on its line",
						inMethod("\t\tuse(new Holder(", "\t\t\t\t" + x + " + " + y, "\t\t));"),
						3,
						3,
						List.of("\t\t\t\t" + x, "\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"argument of a super(...) alone on its line",
						List.of("class T extends Base {", "\tT() {", "\t\tsuper(", "\t\t\t\t" + x + " + " + y, "\t\t);", "\t}", "}"),
						3,
						3,
						List.of("\t\t\t\t" + x, "\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"operator after a Unicode escape that spells no delimiter",
						inMethod("\t\treturn \"" + UNICODE_ESCAPE + "0041\" + " + x + " + " + y + ";"),
						2,
						2,
						List.of("\t\treturn \"" + UNICODE_ESCAPE + "0041\" + " + x, "\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"field declarator continuing a declaration list",
						List.of("class T {", "\tlong first = 1,", "\t\t\tsecond = " + x + " + " + y + ";", "}"),
						2,
						2,
						List.of("\t\t\tsecond = " + x, "\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"declarator a comma ends",
						inMethod("\t\tfinal long first = 1,", "\t\t\t\tsecond = " + x + " + " + y + ",", "\t\t\t\tthird = 2;"),
						3,
						3,
						List.of("\t\t\t\tsecond = " + x, "\t\t\t\t\t\t+ " + y + ",")
				),
				Arguments.of(
						"operand line whose own level goes on on the next line",
						inMethod("\t\treturn first", "\t\t\t\t|| " + x + " && " + y, "\t\t\t\t|| last;"),
						3,
						3,
						List.of("\t\t\t\t|| " + x, "\t\t\t\t\t\t&& " + y)
				),
				Arguments.of(
						"operand line of a false branch led by its colon",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: other", "\t\t\t\t\t\t+ " + x + " * " + y + ";"),
						5,
						5,
						List.of("\t\t\t\t\t\t+ " + x, "\t\t\t\t\t\t\t\t* " + y + ";")
				),
				Arguments.of(
						"operand line of an if condition whose own level goes on on the next line",
						inMethod("\t\tif (first", "\t\t\t\t|| " + x + " && " + y, "\t\t\t\t|| last)", "\t\t\tuse();"),
						3,
						3,
						List.of("\t\t\t\t|| " + x, "\t\t\t\t\t\t&& " + y)
				),
				Arguments.of(
						"operand line of an annotation value alone on its lines",
						List.of("class T {", "\t@Maxima(", "\t\t\tfirst", "\t\t\t\t\t+ " + x + " * " + y, "\t)", "\tlong value;", "}"),
						3,
						3,
						List.of("\t\t\t\t\t+ " + x, "\t\t\t\t\t\t\t* " + y)
				),
				Arguments.of(
						"operand line of a declarator's value",
						inMethod("\t\tfinal long total = first", "\t\t\t\t+ " + x + " * " + y + ";"),
						3,
						3,
						List.of("\t\t\t\t+ " + x, "\t\t\t\t\t\t* " + y + ";")
				),
				Arguments.of(
						"operand line of an assignment statement",
						inMethod("\t\ttotal = first", "\t\t\t\t+ " + x + " * " + y + ";"),
						3,
						3,
						List.of("\t\t\t\t+ " + x, "\t\t\t\t\t\t* " + y + ";")
				),
				Arguments.of(
						"operand line of a sole expression lambda's body",
						inMethod("\t\tuse(x ->", "\t\t\t\tfirst", "\t\t\t\t\t\t+ " + x + " * " + y, "\t\t);"),
						4,
						4,
						List.of("\t\t\t\t\t\t+ " + x, "\t\t\t\t\t\t\t\t* " + y)
				),
				Arguments.of(
						"condition of a ternary nested in a false branch led by its colon",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " > " + y, "\t\t\t\t\t\t? 1", "\t\t\t\t\t\t: 2;"),
						4,
						4,
						List.of("\t\t\t\t: " + x, "\t\t\t\t\t\t> " + y)
				),
				Arguments.of(
						"operand line of a parenthesized ternary condition",
						inMethod("\t\tfinal var v = (alpha", "\t\t\t\t|| " + x + " && " + y + ")", "\t\t\t\t? one : two;"),
						3,
						3,
						List.of("\t\t\t\t|| " + x, "\t\t\t\t\t\t&& " + y + ")")
				),
				Arguments.of(
						"operand line of a parenthesized false branch led by its colon",
						inMethod("\t\treturn flag", "\t\t\t\t? one", "\t\t\t\t: (alpha", "\t\t\t\t\t\t|| " + x + " && " + y + ");"),
						5,
						5,
						List.of("\t\t\t\t\t\t|| " + x, "\t\t\t\t\t\t\t\t&& " + y + ");")
				),
				Arguments.of("a block comment ending the line before an argument", inMethod("\t\tuse(a, /* n= */", "\t\t\t\t5);"), 2, 2, List.of("\t\t/* n= */", "\t\tuse(a,")),
				Arguments.of("a block comment sharing its line with code above the statement", inMethod("\t\t/* a */ use(1);", "\t\tlong x = 1; // note"), 3, 3, List.of("\t\t// note", "\t\tlong x = 1;")),
				Arguments.of(
						"whitespace after a declaration list's semicolon",
						inMethod("\t\tlong " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2; "),
						2,
						2,
						List.of("\t\tlong " + "a".repeat(60) + " = 1,", "\t\t\t\t" + "b".repeat(60) + " = 2;")
				),
				Arguments.of(
						"a list on a file's first line, with no package before it",
						List.of("record R(long first, long second) {}"),
						0,
						0,
						List.of("record R(", "\t\tlong first,", "\t\tlong second", ") {}")
				),
				Arguments.of(
						"assignment after a text block's end, whose whitespace stays",
						inMethod("\t\tuse(\"\"\"", " ".repeat(12) + "text", textBlockEnd + "accumulatedTotal = first;"),
						4,
						4,
						List.of(textBlockEnd + "accumulatedTotal =", "\t\t\t\tfirst;")
				),
				Arguments.of(
						"declarators after a text block's end, whose whitespace stays",
						inMethod("\t\tuse(\"\"\"", " ".repeat(12) + "text", textBlockEnd + "long " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2;"),
						4,
						4,
						List.of(textBlockEnd + "long " + "a".repeat(60) + " = 1,", "\t\t\t\t" + "b".repeat(60) + " = 2;")
				),
				Arguments.of("call closing the method body", List.of("class T {", "\tvoid m() {", "\t\taccumulate(first, second); }", "}"), 2, 2, List.of("\t\taccumulate(", "\t\t\t\tfirst, second", "\t\t); }")),
				Arguments.of(
						"argument line sharing an outer list's item past the innermost spread list",
						inMethod("\t\tuse(", "\t\t\t\twrap(", "\t\t\t\t\t\ttransform(first, second)), third", "\t\t);"),
						4,
						4,
						List.of("\t\t\t\t\t\ttransform(", "\t\t\t\t\t\t\t\tfirst, second", "\t\t\t\t\t\t)), third")
				),
				Arguments.of(
						"two statements in a sole block lambda",
						inMethod("\t\tuse(() -> { accumulate(first); accumulate(second); });"),
						2,
						2,
						List.of("\t\tuse(() -> {", "\t\t\taccumulate(first);", "\t\t\taccumulate(second);", "\t\t});")
				),
				Arguments.of(
						"declaration list and a statement in a sole block lambda",
						inMethod("\t\tuse(() -> { int lo = 0, hi = size(); search(lo, hi); });"),
						2,
						2,
						List.of("\t\tuse(() -> {", "\t\t\tint lo = 0, hi = size();", "\t\t\tsearch(lo, hi);", "\t\t});")
				),
				Arguments.of(
						"declaration list in a sole block lambda",
						inMethod("\t\tuse(() -> { int lo = 0, hi = size(); });"),
						2,
						2,
						List.of("\t\tuse(() -> {", "\t\t\tint lo = 0, hi = size();", "\t\t});")
				),
				Arguments.of(
						"declaration list without initializers in a sole block lambda",
						inMethod("\t\tuse(() -> { int lo, hi; });"),
						2,
						2,
						List.of("\t\tuse(() -> {", "\t\t\tint lo, hi;", "\t\t});")
				),
				Arguments.of(
						"declaration list in a postDelayed block lambda",
						inMethod("\t\thandler.postDelayed(() -> { int lo = 0, hi = size(); }, 100);"),
						2,
						2,
						List.of("\t\thandler.postDelayed(() -> {", "\t\t\tint lo = 0, hi = size();", "\t\t}, 100);")
				),
				Arguments.of(
						"declaration list without initializers in a postDelayed block lambda",
						inMethod("\t\thandler.postDelayed(() -> { int lo, hi; }, 100);"),
						2,
						2,
						List.of("\t\thandler.postDelayed(() -> {", "\t\t\tint lo, hi;", "\t\t}, 100);")
				),
				Arguments.of("stray semicolon in a block lambda", inMethod("\t\tuse(() -> { run(first);; });"), 2, 2, List.of("\t\tuse(() -> {", "\t\t\trun(first);", "\t\t\t;", "\t\t});")),
				Arguments.of("whitespace after an assignment statement's semicolon", inMethod("\t\taccumulatedTotal = 1; "), 2, 2, List.of("\t\taccumulatedTotal =", "\t\t\t\t1;")),
				Arguments.of("whitespace after the semicolon", List.of("class T {", "\tlong a = 1; ", "}"), 1, 1, List.of("\tlong a =", "\t\t\t1;")),
				Arguments.of(
						"sole ternary argument of a call in a for header",
						inMethod("\t\tfor (i = next(flag ? first : second); i < n; ++i)", "\t\t\tuse(i);"),
						2,
						2,
						List.of("\t\tfor (i = next(flag", "\t\t\t\t? first", "\t\t\t\t: second", "\t\t); i < n; ++i)")
				),
				Arguments.of(
						"call in a returned ternary's condition that goes on past it",
						inMethod("\t\treturn check(first, second) == null ? a : b;"),
						2,
						2,
						List.of("\t\treturn check(", "\t\t\t\tfirst, second", "\t\t) == null ? a : b;")
				),
				Arguments.of(
						"sole ternary argument of a call on a line of a list opened on an earlier line",
						inMethod("\t\tuse(", "\t\t\t\tfirst,", "\t\t\t\tlog(flag ? a : b)", "\t\t);"),
						4,
						4,
						List.of("\t\t\t\tlog(flag", "\t\t\t\t\t\t? a", "\t\t\t\t\t\t: b", "\t\t\t\t)")
				),
				Arguments.of("single-value annotation one column shorter once split", List.of("class T {", "\t@Maxima(first + second)", "\tlong value;", "}"), 1, 1, List.of("\t@Maxima(", "\t\t\tfirst + second", "\t)")),
				Arguments.of(
						"returned ternary spelling a delimiter as a Unicode escape",
						inMethod("\t\treturn flag ? \"a" + ESCAPED_BACKSLASH + "n\" : second;"),
						2,
						2,
						List.of("\t\treturn flag", "\t\t\t\t? \"a" + ESCAPED_BACKSLASH + "n\"", "\t\t\t\t: second;")
				)
		);
	}

	private static Stream<Arguments> rewrapRefusesProvider() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		return Stream.of(
				Arguments.of("condition no shorter once broken", inMethod("\t\tif (abc && " + "x".repeat(120) + ")", "\t\t\tuse();"), 2),
				Arguments.of(
						"multi-catch type union",
						inMethod("\t\ttry {", "\t\t\tuse();", "\t\t}", "\t\tcatch (First" + x + "Exception | Second" + y + "Exception exception) {", "\t\t}"),
						5
				),
				Arguments.of("operator in a block opened on the line", inMethod("\t\tuse(() -> { return " + x + " + " + y + ";", "\t\t});"), 2),
				Arguments.of("sum spelling a delimiter as a Unicode escape", inMethod("\t\treturn \"can" + ESCAPED_APOSTROPHE + "t\" + " + x + " + " + y + ";"), 2),
				Arguments.of("operator expression continuing on the next line", inMethod("\t\ttotal = " + x + " + " + y, "\t\t\t\t+ last;"), 2),
				Arguments.of("operator expression after another statement", inMethod("\t\tuse(first); return " + x + " + " + y + ";"), 2),
				Arguments.of("sum that fits once respaced", inMethod("\t\treturn " + "a".repeat(50) + " ".repeat(30) + "+ " + "b".repeat(50) + ";"), 2),
				Arguments.of("operand of a parenthesized root", inMethod("\t\treturn (" + x + " || " + "y".repeat(30) + " && " + "z".repeat(30) + ");"), 2),
				Arguments.of("operand line whose own level goes on on the line", inMethod("\t\treturn first", "\t\t\t\t|| " + x + " && " + y + " || last;"), 3),
				Arguments.of("argument the list's ) follows on the line", inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y + ");"), 3),
				Arguments.of("argument another item follows on the line", inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y + ", second", "\t\t);"), 3),
				Arguments.of(
						"argument whose last operand is a text block going on past the line",
						inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y + " + \"\"\"", "\t\t\t\ttext", "\t\t\t\t\"\"\"", "\t\t);"),
						3
				),
				Arguments.of("first line one over the limit", indented("\t\t", "return " + "a".repeat(106) + " + b;"), 2),
				Arguments.of(
						"false branch of a ternary nested in a true branch whose : is on the line",
						inMethod("\t\treturn flag", "\t\t\t\t? other", "\t\t\t\t\t\t? first", "\t\t\t\t\t\t: " + x + " + " + y + " : second;"),
						5
				),
				Arguments.of("operand line in a for header", inMethod("\t\tfor (long i = 1; i < first", "\t\t\t\t+ " + x + " * " + y + "; ++i)", "\t\t\tuse(i);"), 3),
				Arguments.of("operand line in an assert", inMethod("\t\tassert first", "\t\t\t\t|| " + x + " && " + y + " : \"message\";"), 3),
				Arguments.of("operand line of an argument starting after the list's (", inMethod("\t\tuse(first", "\t\t\t\t+ " + x + " * " + y, "\t\t);"), 3),
				Arguments.of(
						"operand line of an argument another item follows on the line",
						inMethod("\t\tuse(", "\t\t\t\tfirst", "\t\t\t\t\t\t+ " + x + " * " + y + ", second", "\t\t);"),
						4
				),
				Arguments.of(
						"operand line of an argument whose first line a block comment's end leads",
						inMethod("\t\tuse(", "\t\t\t\t/* a", "\t\t\t\t*/ first", "\t\t\t\t\t\t+ " + x + " * " + y, "\t\t);"),
						5
				),
				Arguments.of("operand line of a true branch whose : follows on the line", inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t\t\t+ " + x + " * " + y + " : second;"), 4),
				Arguments.of(
						"operand line of an annotation value the annotation's ) follows on the line",
						List.of("class T {", "\t@Maxima(", "\t\t\tfirst", "\t\t\t\t\t+ " + x + " * " + y + ")", "\tlong value;", "}"),
						3
				),
				Arguments.of("operand line of a returned assignment", inMethod("\t\treturn total = first", "\t\t\t\t+ " + x + " * " + y + ";"), 3),
				Arguments.of("true branch of a returned assignment", inMethod("\t\treturn total = flag", "\t\t\t\t? " + x + " + " + y, "\t\t\t\t: second;"), 3),
				Arguments.of("false branch of a returned assignment", inMethod("\t\treturn total = flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " + " + y + ";"), 4),
				Arguments.of(
						"true branch of a declarator in a for header",
						inMethod("\t\tfor (long i = flag", "\t\t\t\t? " + x + " + " + y, "\t\t\t\t: second; i < n; ++i)", "\t\t\tuse(i);"),
						3
				),
				Arguments.of(
						"false branch of a declarator in a for header",
						inMethod("\t\tfor (long i = flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " + " + y + "; i < n; ++i)", "\t\t\tuse(i);"),
						4
				),
				Arguments.of("assignment as an expression lambda's body", inMethod("\t\tuse(", "\t\t\t\tx -> total = " + x + " + " + y, "\t\t);"), 3),
				Arguments.of(
						"operand line whose looser operator two levels up goes on on the line",
						inMethod("\t\treturn first", "\t\t\t\t+ " + "b".repeat(50) + " * " + "c".repeat(50) + " && flag;"),
						3
				),
				Arguments.of(
						"operand line whose parenthesized sum a product goes on past",
						inMethod("\t\treturn (a", "\t\t\t\t+ " + "b".repeat(50) + " * " + "c".repeat(50) + ") * d;"),
						3
				),
				Arguments.of(
						"condition of a sole ternary argument on a line of its own",
						inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y, "\t\t\t\t\t\t? first", "\t\t\t\t\t\t: second", "\t\t);"),
						3
				),
				Arguments.of(
						"annotation value the annotation's ) follows on the line",
						List.of("class T {", "\t@Maxima(", "\t\t\t" + x + " + " + y + ")", "\tlong value;", "}"),
						2
				),
				Arguments.of("binary for-update item, which javac rejects", inMethod("\t\tfor (;;", "\t\t\t\t" + x + " + " + y + ")", "\t\t\tuse();"), 3),
				Arguments.of("declarator a later name follows on the line", inMethod("\t\tlong a = " + x + " + " + y + ", b", "\t\t\t\t= 1;"), 2),
				Arguments.of("assert condition", inMethod("\t\tassert " + x + " + " + y + " > 0 : \"message\";"), 2),
				Arguments.of("declarator in a for header",inMethod("\t\tfor (long i = " + x + " + " + y + "; i < n; ++i)", "\t\t\tuse(i);"), 2),
				Arguments.of("assignment statement closing the block", List.of("class T {", "\tvoid m() {", "\t\ttotal = " + x + " + " + y + "; }", "}"), 2),
				Arguments.of("return closing the block", List.of("class T {", "\tlong m() {", "\t\treturn " + x + " + " + y + "; }", "}"), 2),
				Arguments.of("declaration closing the block", List.of("class T {", "\tvoid m() {", "\t\tfinal long a = " + x + " + " + y + "; }", "}"), 2),
				Arguments.of("condition closed on a later line", inMethod("\t\tif (" + x + " && " + y, "\t\t)", "\t\t\tuse();"), 2),
				Arguments.of("false branch after its colon on the line", inMethod("\t\treturn flag", "\t\t\t\t? first : " + x + " + " + y + ";"), 3),
				Arguments.of("true branch after the condition on the line", inMethod("\t\treturn flag ? " + x + " + " + y, "\t\t\t\t: second;"), 2),
				Arguments.of("true branch whose : is on the line", inMethod("\t\treturn flag", "\t\t\t\t? " + x + " + " + y + " : second;"), 3),
				Arguments.of("annotation followed by its declaration", List.of("class T {", "\t@Max(value = first, other = second) long value;", "}"), 1),
				Arguments.of(
						"annotation of a parameter sharing its line with another",
						List.of("class T {", "\tvoid m(", "\t\t\tlong first, @Max(value = first, other = second) long second", "\t) {", "\t}", "}"),
						2
				),
				Arguments.of(
						"ternary in the annotation of a parameter sharing its line with another",
						List.of("class T {", "\tvoid m(", "\t\t\tlong first, @Max(flag ? first : second) long second", "\t) {", "\t}", "}"),
						2
				),
				Arguments.of("argument spelling a delimiter as a Unicode escape", inMethod("\t\tuse(\"a" + ESCAPED_BACKSLASH + "n\", second);"), 2),
				Arguments.of("ternary branch spelling a delimiter as a Unicode escape", inMethod("\t\tuse(flag ? \"a" + ESCAPED_BACKSLASH + "n\" : second);"), 2),
				Arguments.of("sole ternary argument of a call closed on a later line", inMethod("\t\tuse(flag ? first : second", "\t\t);"), 2),
				Arguments.of("ternary in a class body opened on the line", inMethod("\t\tuse(", "\t\t\t\tnew Holder() { int count = flag ? first : second; }", "\t\t);"), 3),
				Arguments.of("sole ternary argument whose ? line is no shorter", inMethod("\t\ta(f?" + x + ":b);"), 2),
				Arguments.of("assigned ternary whose ? line is no shorter", inMethod("\t\tx=f?" + x + ":b;"), 2),
				Arguments.of("sole ternary argument of a call that is not the last argument around it", inMethod("\t\ta(log(flag ? first : second), b);"), 2),
				Arguments.of("sole ternary argument of a call in an expression lambda argument", inMethod("\t\tuse(", "\t\t\t\ta(x -> log(flag ? first : second))", "\t\t);"), 3),
				Arguments.of("statement after a text block", inMethod("\t\tString s = \"\"\"", "\t\t\ttext", "\t\t\t\"\"\"; long x = 1", "\t\t\t\t+ b; // note"), 5),
				Arguments.of("statement after another statement", inMethod("\t\tint z = 1; long x = 1", "\t\t\t\t+ b; // note"), 3),
				Arguments.of("call after another statement", inMethod("\t\tint z = 1; use(first, second);"), 2),
				Arguments.of("call on a text block's content line", inMethod("\t\tString s = \"\"\"", "\t\t\tuse(first, second)", "\t\t\t\"\"\";"), 3),
				Arguments.of("empty argument list", inMethod("\t\tconsumeEverythingAccumulatedSoFar();"), 2),
				Arguments.of("annotation's empty parentheses", List.of("class T {", "\t@Max() long value;", "}"), 1),
				Arguments.of("single-value annotation no shorter once split", List.of("class T {", "\t@Maxim(first + second)", "\tlong value;", "}"), 1),
				Arguments.of("call in a class body opened on the line", inMethod("\t\tuse(", "\t\t\t\tnew Holder() { int count = go(second, third); }", "\t\t);"), 3),
				Arguments.of("delay of a postDelayed", inMethod("\t\thandler.postDelayed(new Runnable() { public void run() { go(); } }, delay(first, second));"), 2),
				Arguments.of("empty block lambda", inMethod("\t\tuse(() -> {});"), 2),
				Arguments.of("sole ternary argument of a call opened on an earlier line", inMethod("\t\tuse(", "\t\t\t\tflag ? first : second", "\t\t);"), 3),
				Arguments.of("ternary whose condition starts on an earlier line", inMethod("\t\treturn first", "\t\t\t\t\t&& second ? third : fourth;"), 3),
				Arguments.of("returned ternary whose : is on a later line", inMethod("\t\treturn flag ? first", "\t\t\t\t: second;"), 2),
				Arguments.of("last argument whose own split is no shorter after a multi-argument call", inMethod("\t\tab(c, transform(first, second));"), 2),
				Arguments.of("lambda parameters", inMethod("\t\treturn (first, second) -> first;"), 2),
				Arguments.of(
						"record pattern components",
						List.of("class T {", "\tvoid m(Object o) {", "\t\tif (o instanceof Point(var x, var y))", "\t\t\treturn;", "\t}", "}"),
						2
				),
				Arguments.of("do-while condition whose closing brace line is one over the limit once broken", inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (" + "a".repeat(104) + " && b);"), 4),
				Arguments.of("do-while condition another statement follows on the line", inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (" + x + " && " + y + "); run();"), 4),
				Arguments.of("call in a do-while condition on its body's closing brace line", inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (check(" + x + ", " + y + "));"), 4),
				Arguments.of("if condition on a line led by a closing brace", inMethod("\t\tif (flag) {", "\t\t\trun();", "\t\t} else if (" + x + " && " + y + ")", "\t\t\trun();"), 4),
				Arguments.of("line led by a closing brace", inMethod("\t\tuse(() -> {", "\t\t\trun();", "\t\t}, 1 + b); // note"), 4),
				Arguments.of("argument line led by a text block's end", inMethod("\t\tuse(", "\t\t\t\t\"\"\"", "\t\t\t\ttext", "\t\t\t\t\"\"\", b); // note"), 5),
				Arguments.of("line holding no code but the end of a block comment", List.of("class T {", "\t/* a", "\tb */ // note", "\tlong s;", "}"), 2),
				Arguments.of("code after the semicolon", inMethod("\t\tx = 1; use(y);"), 2),
				Arguments.of("code after a declaration's semicolon", inMethod("\t\tlong a = 1; use(a);"), 2),
				Arguments.of("code after a declaration list's semicolon", inMethod("\t\tlong " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2; use(a);"), 2),
				Arguments.of("names after a comma leading the next line", List.of("class T {", "\tint a", "\t\t\t, b, c;", "}"), 1),
				Arguments.of("declaration that fits once respaced", List.of("class T {", "\tlong a = 1" + " ".repeat(120) + ", b = 2;", "}"), 1)
		);
	}

	@Test
	public void rewrapAllBreaksAnOperandLineAboveAMovedComment() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var z = "z".repeat(50);
		final var note = "// " + "n".repeat(49);
		final var lines = new ArrayList<>(inMethod("\t\tuse(", "\t\t\t\tfirst", "\t\t\t\t\t\t+ " + x + " * " + y, "\t\t\t\t\t\t+ " + z + ", " + note, "\t\t\t\tsecond", "\t\t);"));
		assertEquals(2, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod(
						"\t\tuse(",
						"\t\t\t\tfirst",
						"\t\t\t\t\t\t+ " + x,
						"\t\t\t\t\t\t\t\t* " + y,
						"\t\t\t\t\t\t" + note,
						"\t\t\t\t\t\t+ " + z + ",",
						"\t\t\t\tsecond",
						"\t\t);"
				),
				lines
		);
	}

	@Test
	public void rewrapAllBreaksStackedOperandLinesInOneRound() {
		final var a1 = "p".repeat(60);
		final var a2 = "q".repeat(60);
		final var b1 = "r".repeat(100);
		final var lines = new ArrayList<>(inMethod("\t\treturn 3000000000L > first || " + a1 + " && " + a2 + " || " + b1 + " && bb || done;"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod(
						"\t\treturn 3000000000L > first",
						"\t\t\t\t|| " + a1,
						"\t\t\t\t\t\t&& " + a2,
						"\t\t\t\t|| " + b1,
						"\t\t\t\t\t\t&& bb",
						"\t\t\t\t|| done;"
				),
				lines
		);
	}

	@Test
	public void rewrapAllCountsALambdaBodyResplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\tuse(x -> transform(" + x + ", " + y + "));"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(inMethod("\t\tuse(x ->", "\t\t\t\ttransform(", "\t\t\t\t\t\t" + x + ",", "\t\t\t\t\t\t" + y, "\t\t\t\t)", "\t\t);"), lines);
	}

	@Test
	public void rewrapAllCountsAnAssignmentBreakThenOperatorBreakOnce() {
		final var x = "x".repeat(100);
		final var y = "y".repeat(60);
		final var z = "z".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\taccumulated = " + x + " + " + y + " + " + z + ";"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(inMethod("\t\taccumulated =", "\t\t\t\t" + x, "\t\t\t\t\t\t+ " + y, "\t\t\t\t\t\t+ " + z + ";"), lines);
	}

	@Test
	public void rewrapAllCountsANestedSplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var z = "z".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\tuse(inner(" + x + ", " + y + "), " + z + ");"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\tuse(", "\t\t\t\tinner(", "\t\t\t\t\t\t" + x + ",", "\t\t\t\t\t\t" + y, "\t\t\t\t),", "\t\t\t\t" + z, "\t\t);"),
				lines
		);
	}

	@Test
	public void rewrapAllCountsAnOperatorBreakThenOperandSplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\treturn first + use(" + x + ", " + y + ") + last;"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\treturn first", "\t\t\t\t+ use(", "\t\t\t\t\t\t" + x + ",", "\t\t\t\t\t\t" + y, "\t\t\t\t)", "\t\t\t\t+ last;"),
				lines
		);
	}

	@Test
	public void rewrapAllCountsATernaryThenBranchSplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\treturn flag ? transform(" + x + ", " + y + ") : second;"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\treturn flag", "\t\t\t\t? transform(", "\t\t\t\t\t\t" + x + ",", "\t\t\t\t\t\t" + y, "\t\t\t\t)", "\t\t\t\t: second;"),
				lines
		);
	}

	@Test
	public void rewrapAllCountsATernaryThenFalseBranchSplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\treturn flag ? first : transform(" + x + ", " + y + ");"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: transform(", "\t\t\t\t\t\t" + x + ",", "\t\t\t\t\t\t" + y, "\t\t\t\t);"),
				lines
		);
	}

	@MethodSource("rewrapAllLeavesAnEscapedDelimiterLineAloneProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapAllLeavesAnEscapedDelimiterLineAlone(@Nonnull String name, @Nonnull String line) {
		final var input = inMethod(line);
		final var lines = new ArrayList<>(input);
		assertEquals(0, LongLineWrap.rewrapAll(lines, Set.of(), lineNo -> false, "T.java"));
		assertEquals(input, lines);
	}

	@Test
	public void rewrapAllLeavesAnUnparseableBufferAlone() {
		final var input = List.of("class T {(", "\tlong a = 1; " + LONG_COMMENT, "}");
		final var lines = new ArrayList<>(input);
		assertEquals(0, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(input, lines);
	}

	@Test
	public void rewrapAllLeavesOperatorBrokenLinesAlone() {
		final var input = inMethod(
				"\t\ttotal = first",
				"\t\t\t\t+ " + "x".repeat(110) + ";",
				"\t\treturn " + "y".repeat(60),
				"\t\t\t\t|| " + "z".repeat(60),
				"\t\t\t\t\t\t&& " + "w".repeat(60) + ";"
		);
		final var lines = new ArrayList<>(input);
		assertEquals(0, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(input, lines);
	}

	@MethodSource("rewrapAllLeavesSettledOutputAloneProvider")
	@ParameterizedTest(name = "{0}, {1}")
	public void rewrapAllLeavesSettledOutputAlone(@Nonnull String topic, @Nonnull String caseName) throws Exception {
		final var settled = FixerTestUtil.pipelineFixedLines(topic, caseName);
		final var lines = new ArrayList<>(settled);
		final var originals = new HashSet<>(FixerTestUtil.strippedSlice(topic, caseName));
		assertEquals(0, LongLineWrap.rewrapAll(lines, originals, line -> false, caseName + ".java"));
		assertEquals(settled, lines);
	}

	@Test
	public void rewrapAllThrowsWhenARoundLeavesTheBufferUnparseable() {
		final var lines = new ArrayList<>(List.of("class T {", "\tlong a = 1; " + LONG_COMMENT, "}"));
		// the predicate runs mid-round, standing in for a step that broke the text above the line
		final var error = assertThrows(
				FixBrokeParseError.class,
				() -> LongLineWrap.rewrapAll(lines, Set.of(), line -> lines.set(0, "class T {(") == null, "T.java")
		);
		assertEquals("Wrapping the long lines of T.java left it unparseable", error.getMessage());
	}

	@MethodSource("rewrapBreaksAtTheRootLevelOnlyProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapBreaksAtTheRootLevelOnly(@Nonnull String name, @Nonnull String statement, @Nonnull List<String> replacement) {
		assertEquals(new Rewrap(2, 2, replacement), rewrap(indented("\t\t", statement), 2));
	}

	@MethodSource("rewrapIndentsWithTabsProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapIndentsWithTabs(@Nonnull String name, @Nonnull List<String> lines, @Nonnull List<String> replacement) {
		assertEquals(new Rewrap(2, 2, replacement), rewrap(lines, 2));
	}

	@MethodSource("rewrapMovesProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapMoves(@Nonnull String name, @Nonnull List<String> lines, int lineIndex, int startLine, @Nonnull List<String> replacement) {
		assertEquals(new Rewrap(startLine, lineIndex, replacement), rewrap(lines, lineIndex));
	}

	@MethodSource("rewrapRefusesProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapRefuses(@Nonnull String name, @Nonnull List<String> lines, int lineIndex) {
		assertNull(rewrap(lines, lineIndex));
	}
}