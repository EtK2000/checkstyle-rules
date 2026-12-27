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
	private static final String ESCAPED_COMMENT_END = UNICODE_ESCAPE + "002a" + UNICODE_ESCAPE + "002f";
	private static final String ESCAPED_LINE_FEED = UNICODE_ESCAPE + "000a";

	@CheckReturnValue
	@Nonnull
	private static List<String> atIndent(@Nonnull String indent, @Nonnull String text) {
		return text.lines().map(line -> indent + line).toList();
	}

	/** A file whose method body is {@code text}, its first line at index 2. */
	@CheckReturnValue
	@Nonnull
	private static List<String> body(@Nonnull String text) {
		return inMethod(atIndent("\t\t", text).toArray(String[]::new));
	}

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

	/** A file whose class body is {@code text}, its first line at index 1. */
	@CheckReturnValue
	@Nonnull
	private static List<String> member(@Nonnull String text) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		lines.addAll(atIndent("\t", text));
		lines.add("}");
		return lines;
	}

	@CheckReturnValue
	@Nullable
	private static Rewrap rewrap(@Nonnull List<String> lines, int lineIndex) {
		assertNotNull(FixerAst.withAstUncached(lines, root -> root), "the row does not parse");
		return FixerAst.withAstUncached(lines, root -> LongLineWrap.rewrap(Round.of(lines, root), lineIndex));
	}

	/** Every step of a long line whose groups break more than once, or split a call after. */
	private static Stream<Arguments> rewrapAllBreaksInsideGroupsProvider() {
		final var w = "w".repeat(40);
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var z = "z".repeat(60);
		return Stream.of(
				Arguments.of(
						"ternary, then the group of its condition",
						"return (" + x + " || " + y + ") ? first : second;",
						"return (" + x + "\n\t\t|| " + y + ")\n\t\t? first\n\t\t: second;"
				),
				Arguments.of(
						"ternary, then the group of its condition, then the call in it",
						"return (first || check(" + x + ", " + y + ")) ? a : b;",
						"return (first\n\t\t|| check(\n\t\t\t\t" + x + ",\n\t\t\t\t" + y + "\n\t\t))\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"group, then the call of its last operand",
						"if (!(flag && check(" + x + ", " + y + ")))\n\tuse();",
						"if (!(flag\n\t\t&& check(\n\t\t\t\t" + x + ",\n\t\t\t\t" + y + "\n\t\t)))\n\tuse();"
				),
				Arguments.of(
						"operator, group, group in it",
						"return " + w + " && (" + "x".repeat(50) + " || (" + y + " && " + z + "));",
						"return " + w + "\n\t\t&& (" + "x".repeat(50) + "\n\t\t\t\t|| (" + y + "\n\t\t\t\t\t\t&& " + z
								+ "));"
				),
				Arguments.of(
						"group, then its tighter operand",
						"if (!(" + x + " || " + y + " && " + z + "))\n\tuse();",
						"if (!(" + x + "\n\t\t|| " + y + "\n\t\t\t\t&& " + z + "))\n\tuse();"
				),
				Arguments.of(
						"group, then the compared call of its last operand",
						"if (!(first && check(" + x + ", " + "y".repeat(30) + ") < 0))\n\tuse();",
						"if (!(first\n\t\t&& check(\n\t\t\t\t" + x + ", " + "y".repeat(30) + "\n\t\t) < 0))\n\tuse();"
				)
		);
	}

	private static Stream<Arguments> rewrapAllLeavesAnEscapedDelimiterLineAloneProvider() {
		final var tail = " + name + " + "b".repeat(110);
		return Stream.of(
				Arguments.of(
						"expression lambda",
						"\t\tnames.forEach(name -> System.out.println(\"can" + ESCAPED_APOSTROPHE + "t\"" + tail + "));"
				),
				Arguments.of(
						"block lambda",
						"\t\tnames.forEach(name -> { System.out.println(\"can" + ESCAPED_APOSTROPHE + "t\"" + tail
								+ "); });"
				),
				Arguments.of(
						"chained constructor",
						"\t\tuse(new Holder().put(\"can" + ESCAPED_APOSTROPHE + "t\", " + "b".repeat(110) + "));"
				)
		);
	}

	/**
	 * Every slice whose pipeline output went through the re-wrap: each case of the
	 * {@code cases.part-rewrap*} pipeline files, and each slice
	 * {@link CheckstyleFixIntegrationTest#testFixUntilSettledFixesPastTheLimit} settles.
	 */
	private static Stream<Arguments> rewrapAllLeavesSettledOutputAloneProvider() throws Exception {
		final var arguments = new ArrayList<Arguments>();
		for (var part : List.of("", "2", "3", "4", "5")) {
			final var file = "/com/etk2000/checkstyle/inputs/" + PIPELINE_TOPIC + "/cases.part-rewrap" + part
					+ ".in.java";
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

	/** One step on a line of a switch expression's arm, given from its label on. */
	private static Stream<Arguments> rewrapArrowBodyProvider() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		return Stream.of(
				Arguments.of(
						"conjunction",
						"case 1 -> " + x + " && !check(" + y + ");",
						0,
						"case 1 -> " + x + "\n\t\t&& !check(" + y + ");"
				),
				Arguments.of(
						"disjunction", "case 1 -> " + x + " || " + y + ";", 0, "case 1 -> " + x + "\n\t\t|| " + y + ";"
				),
				Arguments.of("sum", "case 1 -> " + x + " + " + y + ";", 0, "case 1 -> " + x + "\n\t\t+ " + y + ";"),
				Arguments.of(
						"default", "default -> " + x + " + " + y + ";", 0, "default -> " + x + "\n\t\t+ " + y + ";"
				),
				Arguments.of(
						"several labels",
						"case 1, 2 -> " + x + " + " + y + ";",
						0,
						"case 1, 2 -> " + x + "\n\t\t+ " + y + ";"
				),
				Arguments.of(
						"after a guard",
						"case Long n when first && second -> " + x + " + " + y + ";",
						0,
						"case Long n when first && second -> " + x + "\n\t\t+ " + y + ";"
				),
				Arguments.of(
						"on the guard's operand line",
						"case Long n when first\n\t\t&& second -> " + x + " + " + y + ";",
						1,
						"\t\t&& second -> " + x + "\n\t\t\t\t+ " + y + ";"
				),
				Arguments.of(
						"guard first",
						"case Long n when " + x + " && " + y + " -> first + second;",
						0,
						"case Long n when " + x + "\n\t\t&& " + y + " -> first + second;"
				),
				Arguments.of(
						"body on a line of its own",
						"case 1 ->\n\t\t" + x + " + " + y + ";",
						1,
						"\t\t" + x + "\n\t\t\t\t+ " + y + ";"
				),
				Arguments.of(
						"conjunction going on",
						"case 1 -> " + x + " && " + y + "\n\t\t&& last;",
						0,
						"case 1 -> " + x + "\n\t\t&& " + y
				),
				Arguments.of(
						"line of a conjunction led by its operator",
						"case 1 -> first\n\t\t&& " + x + " && " + y + ";",
						1,
						"\t\t&& " + x + "\n\t\t&& " + y + ";"
				),
				Arguments.of(
						"operand line of a sum",
						"case 1 -> first\n\t\t+ " + x + " * " + y + ";",
						1,
						"\t\t+ " + x + "\n\t\t\t\t* " + y + ";"
				),
				Arguments.of(
						"ternary branch",
						"case 1 -> flag\n\t\t? " + x + " + " + y + "\n\t\t: last;",
						1,
						"\t\t? " + x + "\n\t\t\t\t+ " + y
				),
				Arguments.of(
						"first line at the limit",
						"case 1 -> " + "a".repeat(98) + " + b;",
						0,
						"case 1 -> " + "a".repeat(98) + "\n\t\t+ b;"
				),
				Arguments.of(
						"comparison tail of 20 columns",
						"case 1 -> check(" + x + ", " + "y".repeat(25) + ") != " + "w".repeat(17) + ";",
						0,
						"case 1 -> check(\n\t\t" + x + ", " + "y".repeat(25) + "\n) != " + "w".repeat(17) + ";"
				),
				Arguments.of(
						"comparison tail of 21 columns",
						"case 1 -> check(" + x + ", " + "y".repeat(25) + ") != " + "w".repeat(18) + ";",
						0,
						"case 1 -> check(" + x + ", " + "y".repeat(25) + ")\n\t\t!= " + "w".repeat(18) + ";"
				),
				Arguments.of(
						"call",
						"case 1 -> check(" + x + ", " + "y".repeat(35) + ");",
						0,
						"case 1 -> check(\n\t\t" + x + ", " + "y".repeat(35) + "\n);"
				),
				Arguments.of(
						"group in a switch in the guard",
						"case String text when switch (n) { case 1 -> !(enabled && known); default -> last; } -> use("
								+ "x".repeat(50) + ", second);",
						0,
						"case String text when switch (n) { case 1 -> !(enabled\n\t\t&& known); default -> last; } -> use("
								+ "x".repeat(50) + ", second);"
				),
				Arguments.of(
						"group in a guard and one in a switch inside it",
						"case String text when !(switch (n) { case 1 -> !(a && b); default -> c; } && known) -> use("
								+ "x".repeat(45) + ", second);",
						0,
						"case String text when !(switch (n) { case 1 -> !(a\n\t\t&& b); default -> c; } && known) -> use("
								+ "x".repeat(45) + ", second);"
				),
				Arguments.of(
						"guard group of a switch in the body",
						"case 1 -> switch (n) { case String text when !(enabled && known) -> use(" + "x".repeat(50)
								+ ", second); default -> last; };",
						0,
						"case 1 -> switch (n) { case String text when !(enabled && known) -> use(\n\t\t" + "x".repeat(50)
								+ ", second\n); default -> last; };"
				),
				Arguments.of(
						"plain guard of a switch in the body",
						"case 1 -> switch (n) { case String text when enabled && known -> use(" + "x".repeat(50)
								+ ", second); default -> last; };",
						0,
						"case 1 -> switch (n) { case String text when enabled && known -> use(\n\t\t" + "x".repeat(50)
								+ ", second\n); default -> last; };"
				),
				Arguments.of(
						"groups of two rules on one line",
						"case Long n when !(a && b) -> !(c && d); case String s when !(enabled && known) -> !(first && "
								+ x + ");",
						0,
						"case Long n when !(a && b) -> !(c && d); case String s when !(enabled && known) -> !(first\n\t\t&& "
								+ x + ");"
				),
				Arguments.of(
						"operator in a rule of a switch in the guard",
						"case String text when switch (n) {\n\tcase 1 -> enabled && check(" + "x".repeat(70)
								+ ", second);\n\tdefault -> last;\n} -> first;",
						1,
						"\tcase 1 -> enabled\n\t\t\t&& check(" + "x".repeat(70) + ", second);"
				),
				Arguments.of(
						"operator before a switch in a guard's block lambda",
						"case String text when matches(name -> {\n\treturn enabled && switch (k) { default -> check("
								+ "x".repeat(45) + ", second); };\n}) -> first;",
						1,
						"\treturn enabled\n\t\t\t&& switch (k) { default -> check(" + "x".repeat(45) + ", second); };"
				),
				Arguments.of(
						"operator before a switch in a guard's anonymous class",
						"case String text when matches(new Filter() {\n\tfinal boolean strict = enabled && switch (k) { "
								+ "default -> check(" + "x".repeat(35) + ", second); };\n}) -> first;",
						1,
						"\tfinal boolean strict = enabled\n\t\t\t&& switch (k) { default -> check(" + "x".repeat(35)
								+ ", second); };"
				),
				Arguments.of(
						"calls in a guard's expression lambda",
						"case String text when enabled && names.stream().anyMatch(name -> check(" + "x".repeat(40)
								+ ", name)) -> first;",
						0,
						"case String text when enabled\n\t\t&& names.stream().anyMatch(name -> check(" + "x".repeat(40)
								+ ", name)) -> first;"
				)
		);
	}

	/**
	 * A value breaks after its {@code =} when the line below or its first operand there then fits, or
	 * when nothing else shortens the line, and is split where it stands otherwise.
	 */
	private static Stream<Arguments> rewrapAssignedValueProvider() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var perLine = "(\n\t\t" + x + ",\n\t\t" + y + "\n);";
		return Stream.of(
				Arguments.of(
						"call one over the limit below the =",
						"final var calls = collect(" + x + ", " + "y".repeat(33) + ");",
						"final var calls = collect(\n\t\t" + x + ", " + "y".repeat(33) + "\n);"
				),
				Arguments.of(
						"call at the limit below the =",
						"final var calls = collect(" + x + ", " + "y".repeat(32) + ");",
						"final var calls =\n\t\tcollect(" + x + ", " + "y".repeat(32) + ");"
				),
				Arguments.of(
						"call whose arguments do not fit one line",
						"final var calls = collect(" + x + ", " + y + ");",
						"final var calls = collect" + perLine
				),
				Arguments.of(
						"compound assignment", "total += collect(" + x + ", " + y + ");", "total += collect" + perLine
				),
				Arguments.of(
						"last call of a chain",
						"final var built = builder.withFirst(a).withSecond(" + x + ", " + y + ");",
						"final var built = builder.withFirst(a).withSecond" + perLine
				),
				Arguments.of(
						"new",
						"final var holder = new Holder(" + x + ", " + y + ");",
						"final var holder = new Holder" + perLine
				),
				Arguments.of(
						"List.of",
						"final var names = List.of(" + x + ", " + y + ");",
						"final var names = List.of" + perLine
				),
				Arguments.of(
						"cast call",
						"final var total = (long) transform(" + x + ", " + y + ");",
						"final var total = (long) transform" + perLine
				),
				Arguments.of(
						"chained assignment",
						"first = second = collect(" + x + ", " + y + ");",
						"first = second = collect" + perLine
				),
				Arguments.of(
						"assignment of three names whose first operand only fits below the first =",
						"accumulated = second = third = transform(" + x + ", " + "y".repeat(12) + ") + last;",
						"accumulated =\n\t\tsecond = third = transform(" + x + ", " + "y".repeat(12) + ") + last;"
				),
				Arguments.of(
						"expression lambda argument",
						"final var u = use(v -> transform(" + x + ", " + y + "));",
						"final var u = use(v ->\n\t\ttransform(" + x + ", " + y + ")\n);"
				),
				Arguments.of(
						"expression lambda",
						"final Supplier<String> s = () -> transform(" + x + ", " + y + ");",
						"final Supplier<String> s = () -> transform" + perLine
				),
				Arguments.of(
						"computeIfAbsent block lambda",
						"final var v = map.computeIfAbsent(key, k -> { return transform(" + x + ", " + y + "); });",
						"final var v = map.computeIfAbsent(key, k -> {\n\treturn transform(" + x + ", " + y + ");\n});"
				),
				Arguments.of(
						"sole ternary argument",
						"final var v = use(flag ? " + x + " : " + y + ");",
						"final var v = use(flag\n\t\t? " + x + "\n\t\t: " + y + "\n);"
				),
				Arguments.of(
						"ternary",
						"final long v = flag ? " + x + " : " + y + ";",
						"final long v = flag\n\t\t? " + x + "\n\t\t: " + y + ";"
				),
				Arguments.of(
						"sum", "final var v = " + x + " + " + y + ";", "final var v = " + x + "\n\t\t+ " + y + ";"
				),
				Arguments.of(
						"sum whose first operand only fits below the =",
						"accumulated = transform(" + "a".repeat(50) + ", " + "b".repeat(40) + ") + " + "l".repeat(20)
								+ ";",
						"accumulated =\n\t\ttransform(" + "a".repeat(50) + ", " + "b".repeat(40) + ") + "
								+ "l".repeat(20) + ";"
				),
				Arguments.of(
						"sum whose first operand is at the limit below the =, with whitespace after the semicolon",
						"accumulated = " + "a".repeat(104) + " + " + x + ";  ",
						"accumulated =\n\t\t" + "a".repeat(104) + " + " + x + ";"
				),
				Arguments.of(
						"sum whose first operand, a call, is one over the limit below the =",
						"accumulated = transform(" + "a".repeat(94) + ") + " + y + ";",
						"accumulated = transform(\n\t\t" + "a".repeat(94) + "\n) + " + y + ";"
				),
				Arguments.of(
						"name nothing else shortens",
						"final var name = " + "b".repeat(120) + ";",
						"final var name =\n\t\t" + "b".repeat(120) + ";"
				),
				Arguments.of(
						"array initializer",
						"final int[] v = {" + x + ", " + y + "};",
						"final int[] v =\n\t\t{" + x + ", " + y + "};"
				),
				Arguments.of(
						"block lambda",
						"final Runnable r = () -> { use(" + x + ", " + y + "); };",
						"final Runnable r =\n\t\t() -> { use(" + x + ", " + y + "); };"
				),
				Arguments.of(
						"call whose first line is at the limit",
						"final var " + "r".repeat(44) + " = " + "s".repeat(44) + ".transform(" + x + ");",
						"final var " + "r".repeat(44) + " = " + "s".repeat(44) + ".transform(\n\t\t" + x + "\n);"
				),
				Arguments.of(
						"call whose first line is one over the limit",
						"final var " + "r".repeat(45) + " = " + "s".repeat(44) + ".transform(" + x + ");",
						"final var " + "r".repeat(45) + " =\n\t\t" + "s".repeat(44) + ".transform(" + x + ");"
				),
				Arguments.of(
						"ternary whose first line is at the limit",
						"final long " + "r".repeat(49) + " = " + "s".repeat(49) + " ? " + x + " : " + y + ";",
						"final long " + "r".repeat(49) + " = " + "s".repeat(49) + "\n\t\t? " + x + "\n\t\t: " + y + ";"
				),
				Arguments.of(
						"ternary whose first line is one over the limit",
						"final long " + "r".repeat(50) + " = " + "s".repeat(49) + " ? " + x + " : " + y + ";",
						"final long " + "r".repeat(50) + " =\n\t\t" + "s".repeat(49) + " ? " + x + " : " + y + ";"
				)
		);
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
				final var statement = "return " + x + " " + root + " " + y + " " + inner + " " + z + " " + root + " "
						+ w + ";";
				final var expected = i >= r
						? List.of(
								"\t\treturn " + x + " " + root + " " + y + " " + inner + " " + z,
								"\t\t\t\t" + root + " " + w + ";"
						)
						: List.of(
								"\t\treturn " + x + " " + root + " " + y,
								"\t\t\t\t" + inner + " " + z + " " + root + " " + w + ";"
						);
				arguments.add(Arguments.of(root + " around " + inner, statement, expected));
				if (i < r) {
					final var parenthesized = "return " + x + " " + root + " (" + y + " " + inner + " " + z + ") "
							+ root + " " + w + ";";
					final var kept = List.of(
							"\t\treturn " + x + " " + root + " (" + y + " " + inner + " " + z + ")",
							"\t\t\t\t" + root + " " + w + ";"
					);
					arguments.add(Arguments.of(root + " around (" + inner + ")", parenthesized, kept));
				}
			}
		}
		return arguments.stream();
	}

	/**
	 * A chain's last call whose arguments are 20 columns wide or less gives way to the call with the
	 * widest arguments, the last of equally wide ones.
	 */
	private static Stream<Arguments> rewrapChainProvider() {
		final var first = "a".repeat(12) + ", " + "b".repeat(12);
		return Stream.of(
				Arguments.of(
						"last call's argument of 20 columns",
						"return strip(" + first + ").indexOf(" + "z".repeat(20) + ");",
						"return strip(\n\t\t" + first + "\n).indexOf(" + "z".repeat(20) + ");"
				),
				Arguments.of(
						"last call's argument of 21 columns",
						"return strip(" + first + ").indexOf(" + "z".repeat(21) + ");",
						"return strip(" + first + ").indexOf(\n\t\t" + "z".repeat(21) + "\n);"
				),
				Arguments.of(
						"last call's two arguments of 20 columns",
						"return strip(" + first + ").indexOf(" + "z".repeat(9) + ", " + "w".repeat(9) + ");",
						"return strip(\n\t\t" + first + "\n).indexOf(" + "z".repeat(9) + ", " + "w".repeat(9) + ");"
				),
				Arguments.of(
						"earlier call among tiny ones",
						"return strip(" + first + ").after(1).before(2);",
						"return strip(\n\t\t" + first + "\n).after(1).before(2);"
				),
				Arguments.of(
						"last of two earlier calls that are not tiny",
						"return strip(" + first + ").after(" + first + ").before(2);",
						"return strip(" + first + ").after(\n\t\t" + first + "\n).before(2);"
				),
				Arguments.of(
						"widest of two earlier calls",
						"return strip(" + first + ").after(" + "z".repeat(25) + ").before(2);",
						"return strip(\n\t\t" + first + "\n).after(" + "z".repeat(25) + ").before(2);"
				),
				Arguments.of(
						"only tiny calls, the last one's arguments the widest",
						"return holder.withFirst(first).withSecond(second);",
						"return holder.withFirst(first).withSecond(\n\t\tsecond\n);"
				),
				Arguments.of(
						"only tiny calls, the last one's arguments one narrower",
						"return holder.withFirst(second).withSecond(first);",
						"return holder.withFirst(\n\t\tsecond\n).withSecond(first);"
				),
				Arguments.of(
						"only tiny calls, equally wide",
						"return holder.withFirst(first).withSecond(other);",
						"return holder.withFirst(first).withSecond(\n\t\tother\n);"
				),
				Arguments.of(
						"tiny calls, one inside another's arguments",
						"return strip(clean(field, mask)).indexOf('=') < 0;",
						"return strip(\n\t\tclean(field, mask)\n).indexOf('=') < 0;"
				),
				Arguments.of(
						"calls around a field and a call without arguments",
						"return strip(" + first + ").size().field.before(2);",
						"return strip(\n\t\t" + first + "\n).size().field.before(2);"
				),
				Arguments.of(
						"earlier call with a sole ternary argument, which no list split takes",
						"strip(flag ? first : second).before(2);",
						"strip(flag ? first : second).before(\n\t\t2\n);"
				),
				Arguments.of(
						"array before a tiny call",
						"return new int[] {first, second, third, fourth}.equals(fifth);",
						"return new int[] {first, second, third, fourth}.equals(\n\t\tfifth\n);"
				),
				Arguments.of(
						"new before a tiny call",
						"return new Holder(" + first + ").after(1);",
						"return new Holder(\n\t\t" + first + "\n).after(1);"
				),
				Arguments.of(
						"tiny call that is no chain",
						"if (check(" + first + ") && check(second))\n\tuse();",
						"if (check(" + first + ") && check(\n\t\tsecond\n))"
				)
		);
	}

	private static Stream<Arguments> rewrapCommentMovesProvider() {
		final var tabs = "\t\t";
		return Stream.of(
				Arguments.of(
						"empty while, opening line",
						body("while (next()) { // why\n}"),
						2,
						2,
						atIndent(tabs, "// why\nwhile (next()) {")
				),
				Arguments.of(
						"empty for, opening line",
						body("for (; next(); ) { // why\n}"),
						2,
						2,
						atIndent(tabs, "// why\nfor (; next(); ) {")
				),
				Arguments.of(
						"empty do, opening line",
						body("do { // why\n} while (next());"),
						2,
						2,
						atIndent(tabs, "// why\ndo {")
				),
				Arguments.of(
						"while header over a bare ;",
						body("while (next()) // why\n\t;"),
						2,
						2,
						atIndent(tabs, "// why\nwhile (next())")
				),
				Arguments.of(
						"empty finally",
						body("try {\n\tuse(1);\n}\nfinally { // why\n}"),
						5,
						5,
						atIndent(tabs, "// why\nfinally {")
				),
				Arguments.of(
						"empty catch, header line",
						body("try {\n\tuse(1);\n}\ncatch (E e) // why\n{\n}"),
						5,
						5,
						atIndent(tabs, "// why\ncatch (E e)")
				),
				Arguments.of(
						"while with a body",
						body("while (next()) { // why\n\tuse(1);\n\tuse(2);\n}"),
						2,
						2,
						atIndent(tabs, "// why\nwhile (next()) {")
				),
				Arguments.of(
						"static initializer with a body",
						member("static { // why\n\tuse(1);\n}"),
						1,
						1,
						atIndent("\t", "// why\nstatic {")
				),
				Arguments.of(
						"empty if another comment keeps",
						body("if (flag) { // why\n\t// other\n}"),
						2,
						2,
						atIndent(tabs, "// why\nif (flag) {")
				),
				Arguments.of(
						"if header over a ; with its own comment",
						body("if (flag) // why\n\t; // reason"),
						2,
						2,
						atIndent(tabs, "// why\nif (flag)")
				),
				Arguments.of(
						"after an empty if", body("if (flag) {} // why"), 2, 2, atIndent(tabs, "// why\nif (flag) {}")
				),
				Arguments.of(
						"ahead of an empty if another statement leads",
						body("use(1); /* why */ if (flag) {\n}"),
						2,
						2,
						atIndent(tabs, "/* why */\nuse(1); if (flag) {")
				),
				Arguments.of(
						"empty if with an else",
						body("if (flag) { // why\n}\nelse\n\tuse(1);"),
						2,
						2,
						atIndent(tabs, "// why\nif (flag) {")
				),
				Arguments.of(
						"empty if whose else ; has its own comment",
						body("if (flag) { // why\n}\nelse\n\t; // reason"),
						2,
						2,
						atIndent(tabs, "// why\nif (flag) {")
				),
				Arguments.of(
						"empty if with an empty else if with an else",
						body("if (a) { // why\n}\nelse if (b) {\n}\nelse\n\tuse(1);"),
						2,
						2,
						atIndent(tabs, "// why\nif (a) {")
				),
				Arguments.of(
						"empty else if with an else",
						body("if (a)\n\tuse(1);\nelse if (b) { // why\n}\nelse\n\tuse(2);"),
						4,
						4,
						atIndent(tabs, "// why\nelse if (b) {")
				),
				Arguments.of(
						"else line above an empty if with an else",
						body("if (a)\n\tuse(1);\nelse // why\n\tif (b) {\n\t}\n\telse\n\t\tuse(2);"),
						4,
						4,
						atIndent(tabs, "// why\nelse")
				),
				Arguments.of(
						"else line above an if ; with its own comment",
						body("if (a)\n\tuse(1);\nelse // why\n\tif (b)\n\t\t; // reason"),
						4,
						4,
						atIndent(tabs, "// why\nelse")
				),
				Arguments.of(
						"stray ; after a statement", body("use(1);; // why"), 2, 2, atIndent(tabs, "// why\nuse(1);;")
				),
				Arguments.of(
						"labeled empty statement", body("label: ; // why"), 2, 2, atIndent(tabs, "// why\nlabel: ;")
				),
				Arguments.of(
						"empty switch", body("switch (k) { // why\n}"), 2, 2, atIndent(tabs, "// why\nswitch (k) {")
				),
				Arguments.of(
						"empty lambda body",
						body("run = () -> { // why\n};"),
						2,
						2,
						atIndent(tabs, "// why\nrun = () -> {")
				),
				Arguments.of(
						"empty method", member("void n() { // why\n}"), 1, 1, atIndent("\t", "// why\nvoid n() {")
				),
				Arguments.of(
						"argument line inside an empty if",
						body("if (check(\n\t\tfirst, // why\n\t\tsecond\n)) {\n}"),
						3,
						3,
						atIndent(tabs + tabs, "// why\nfirst,")
				),
				Arguments.of(
						"else",
						body("if (a)\n\tuse(1);\nelse { // why\n\tuse(2);\n\tuse(3);\n}"),
						4,
						4,
						atIndent(tabs, "// why\nelse {")
				),
				Arguments.of(
						"else without braces",
						body("if (a)\n\tuse(1);\nelse // why\n\tuse(2);"),
						4,
						4,
						atIndent(tabs, "// why\nelse")
				),
				Arguments.of(
						"else with its body on the line",
						body("if (a)\n\tuse(1);\nelse use(2); // why"),
						4,
						4,
						atIndent(tabs, "// why\nelse use(2);")
				),
				Arguments.of(
						"statement in a braced else",
						body("if (a)\n\tuse(1);\nelse {\n\tuse(2); // why\n\tuse(3);\n}"),
						5,
						5,
						atIndent(tabs + "\t", "// why\nuse(2);")
				),
				Arguments.of(
						"else body without braces",
						body("if (a)\n\tuse(1);\nelse\n\tuse(2); // why"),
						5,
						4,
						atIndent(tabs, "// why\nelse\n\tuse(2);")
				),
				Arguments.of(
						"else if body without braces",
						body("if (a)\n\tuse(1);\nelse if (b)\n\tuse(2); // why"),
						5,
						4,
						atIndent(tabs, "// why\nelse if (b)\n\tuse(2);")
				),
				Arguments.of(
						"if body without braces",
						body("if (a)\n\tuse(1); // why\nelse\n\tuse(2);"),
						3,
						2,
						atIndent(tabs, "// why\nif (a)\n\tuse(1);")
				),
				Arguments.of(
						"body of the else of an if nested in an else",
						body("if (a)\n\tuse(1);\nelse\n\tif (b)\n\t\tuse(2);\n\telse\n\t\tuse(3); // why"),
						8,
						7,
						atIndent(tabs + "\t", "// why\nelse\n\tuse(3);")
				),
				Arguments.of(
						"body of an if nested in an else",
						body("if (a)\n\tuse(1);\nelse\n\tif (b)\n\t\tuse(2); // why"),
						6,
						4,
						atIndent(tabs, "// why\nelse\n\tif (b)\n\t\tuse(2);")
				),
				Arguments.of(
						"else of a nested if",
						body("if (a) {\n\tif (b)\n\t\tuse(1);\n\telse // why\n\t\tuse(2);\n}"),
						5,
						5,
						atIndent(tabs + "\t", "// why\nelse")
				),
				Arguments.of(
						"else of a nested if without braces",
						body("if (a)\n\tif (b)\n\t\tuse(1);\n\telse // why\n\t\tuse(2);"),
						5,
						5,
						atIndent(tabs + "\t", "// why\nelse")
				),
				Arguments.of(
						"else if condition's second line",
						body("if (a)\n\tuse(1);\nelse if (b\n\t\t&& c) // why\n\tuse(2);"),
						5,
						4,
						atIndent(tabs, "// why\nelse if (b\n\t\t&& c)")
				),
				Arguments.of(
						"multi-catch's second line",
						body("try {\n\tuse(1);\n}\ncatch (A\n\t\t| B e) { // why\n\tuse(2);\n}"),
						6,
						5,
						atIndent(tabs, "// why\ncatch (A\n\t\t| B e) {")
				),
				Arguments.of(
						"finally",
						body("try {\n\tuse(1);\n}\nfinally { // why\n\tuse(2);\n}"),
						5,
						5,
						atIndent(tabs, "// why\nfinally {")
				),
				Arguments.of(
						"catch below comments of its own",
						body("try {\n\tuse(1);\n}\n// one\n/* two */\ncatch (E e) { // why\n\tuse(2);\n}"),
						7,
						5,
						atIndent(tabs, "// why\n// one\n/* two */\ncatch (E e) {")
				),
				Arguments.of(
						"else below a comment trailing the brace",
						body("if (a) {\n\tuse(1);\n\tuse(2);\n} // done\nelse // why\n\tuse(3);"),
						6,
						6,
						atIndent(tabs, "// why\nelse")
				),
				Arguments.of(
						"else below a comment and a blank line",
						body("if (a)\n\tuse(1);\n// one\n\nelse // why\n\tuse(2);"),
						6,
						6,
						atIndent(tabs, "// why\nelse")
				),
				Arguments.of(
						"else with a block comment",
						body("if (a)\n\tuse(1);\nelse /* why */\n\tuse(2);"),
						4,
						4,
						atIndent(tabs, "/* why */\nelse")
				),
				Arguments.of(
						"else in a case group",
						body("switch (k) {\n\tcase 1:\n\t\tif (a)\n\t\t\tuse(1);\n\t\telse // why\n\t\t\tuse(2);\n}"),
						6,
						6,
						atIndent(tabs + tabs, "// why\nelse")
				),
				Arguments.of(
						"else in a switch rule's block",
						body("switch (k) {\n\tdefault -> {\n\t\tif (a)\n\t\t\tuse(1);\n\t\telse // why\n\t\t\tuse(2);\n\t}\n}"),
						6,
						6,
						atIndent(tabs + tabs, "// why\nelse")
				),
				Arguments.of(
						"else in a lambda body",
						body("run(() -> {\n\tif (a)\n\t\tuse(1);\n\telse // why\n\t\tuse(2);\n});"),
						5,
						5,
						atIndent(tabs + "\t", "// why\nelse")
				),
				Arguments.of(
						"argument line in an else if",
						body("if (a)\n\tuse(1);\nelse if (check(\n\t\tb, // why\n\t\tc\n))\n\tuse(2);"),
						5,
						5,
						atIndent(tabs + tabs, "// why\nb,")
				),
				Arguments.of(
						"else indented with spaces",
						inMethod(
								atIndent(
										" ".repeat(8), "if (a)\n    use(1);\nelse // why\n    use(2);"
								).toArray(String[]::new)
						),
						4,
						4,
						atIndent(" ".repeat(8), "// why\nelse")
				),
				Arguments.of(
						"if with an else",
						body("if (a) // why\n\tuse(1);\nelse\n\tuse(2);"),
						2,
						2,
						atIndent(tabs, "// why\nif (a)")
				),
				Arguments.of(
						"escaped plain character",
						body("total = first; // why " + UNICODE_ESCAPE + "0041"),
						2,
						2,
						atIndent(tabs, "// why " + UNICODE_ESCAPE + "0041\ntotal = first;")
				),
				Arguments.of(
						"escaped plain character in the code",
						body("name = \"" + UNICODE_ESCAPE + "0041\"; // why"),
						2,
						2,
						atIndent(tabs, "// why\nname = \"" + UNICODE_ESCAPE + "0041\";")
				),
				Arguments.of(
						"escaped plain character in a block comment",
						body("total = first; /* why " + UNICODE_ESCAPE + "0041 */"),
						2,
						2,
						atIndent(tabs, "/* why " + UNICODE_ESCAPE + "0041 */\ntotal = first;")
				),
				Arguments.of(
						"escaped slash right after the opener",
						body("total = first; /*" + UNICODE_ESCAPE + "002f why */"),
						2,
						2,
						atIndent(tabs, "/*" + UNICODE_ESCAPE + "002f why */\ntotal = first;")
				),
				Arguments.of(
						"escaped */ in a line comment",
						body("total = first; // why " + ESCAPED_COMMENT_END),
						2,
						2,
						atIndent(tabs, "// why " + ESCAPED_COMMENT_END + "\ntotal = first;")
				),
				Arguments.of(
						"escape spelled after an escaped backslash",
						body("total = first; // why \\" + ESCAPED_LINE_FEED),
						2,
						2,
						atIndent(tabs, "// why \\" + ESCAPED_LINE_FEED + "\ntotal = first;")
				),
				Arguments.of(
						"u000a after a backslash an escape made",
						body("total = first; // why " + ESCAPED_BACKSLASH + "u000a"),
						2,
						2,
						atIndent(tabs, "// why " + ESCAPED_BACKSLASH + "u000a\ntotal = first;")
				),
				Arguments.of(
						"escape in a comment of another line",
						body("total = first // a " + UNICODE_ESCAPE + "0041\n\t\t+ second; // why"),
						3,
						2,
						atIndent(tabs, "// why\ntotal = first // a " + UNICODE_ESCAPE + "0041\n\t\t+ second;")
				)
		);
	}

	private static Stream<Arguments> rewrapCommentStaysProvider() {
		return Stream.of(
				Arguments.of("if ;", body("if (flag); // why"), 2),
				Arguments.of("if, ; on its own line", body("if (flag)\n\t; // why"), 3),
				Arguments.of("if header over a bare ;", body("if (flag) // why\n\t;"), 2),
				Arguments.of("else ;", body("if (flag)\n\tuse(1);\nelse\n\t; // why"), 5),
				Arguments.of("else header over a bare ;", body("if (flag)\n\tuse(1);\nelse // why\n\t;"), 4),
				Arguments.of("else if ;", body("if (flag)\n\tuse(1);\nelse if (other)\n\t; // why"), 5),
				Arguments.of("while ;", body("while (next())\n\t; // why"), 3),
				Arguments.of("for ;", body("for (; next(); )\n\t; // why"), 3),
				Arguments.of("for-each ;", body("for (var s : list)\n\t; // why"), 3),
				Arguments.of("do ;", body("do; // why\nwhile (next());"), 2),
				Arguments.of("if ; with a block comment", body("if (flag); /* why */"), 2),
				Arguments.of("empty if, opening line", body("if (flag) { // why\n}"), 2),
				Arguments.of("empty if, header line", body("if (flag) // why\n{\n}"), 2),
				Arguments.of("empty if, brace line", body("if (flag)\n{ // why\n}"), 3),
				Arguments.of("empty if, condition's second line", body("if (flag\n\t\t&& other) { // why\n}"), 3),
				Arguments.of("empty if on one line", body("if (flag) { /* why */ }"), 2),
				Arguments.of("empty if, closing brace line", body("if (flag) {\n} // why"), 3),
				Arguments.of("ahead of an empty if", body("/* why */ if (flag) {\n}"), 2),
				Arguments.of(
						"empty else if, opening line", body("if (flag)\n\tuse(1);\nelse if (other) { // why\n}"), 4
				),
				Arguments.of(
						"empty else if, header line", body("if (flag)\n\tuse(1);\nelse if (other) // why\n{\n}"), 4
				),
				Arguments.of(
						"empty else if, between else and if",
						body("if (flag)\n\tuse(1);\nelse /* why */ if (other) {\n}"),
						4
				),
				Arguments.of(
						"else line above an empty if", body("if (flag)\n\tuse(1);\nelse // why\n\tif (other) {\n\t}"), 4
				),
				Arguments.of(
						"else line above an if ;", body("if (flag)\n\tuse(1);\nelse // why\n\tif (other)\n\t\t;"), 4
				),
				Arguments.of(
						"ahead of an else above an empty if",
						body("if (flag)\n\tuse(1);\n/* why */ else\n\tif (other) {\n\t}"),
						4
				),
				Arguments.of(
						"else line above an empty if with an empty else",
						body("if (flag)\n\tuse(1);\nelse // why\n\tif (other) {\n\t}\n\telse {\n\t}"),
						4
				),
				Arguments.of("empty else, opening line", body("if (flag)\n\tuse(1);\nelse { // why\n}"), 4),
				Arguments.of("empty else, header line", body("if (flag)\n\tuse(1);\nelse // why\n{\n}"), 4),
				Arguments.of("empty static initializer, opening line", member("static { // why\n}"), 1),
				Arguments.of("empty static initializer, header line", member("static // why\n{\n}"), 1),
				Arguments.of("empty instance initializer", member("{ // why\n}"), 1),
				Arguments.of("empty if with an empty else", body("if (flag) { // why\n}\nelse {\n}"), 2),
				Arguments.of("empty if with an empty else if", body("if (flag) { // why\n}\nelse if (other) {\n}"), 2),
				Arguments.of(
						"empty if with an empty else if and an empty else",
						body("if (flag) { // why\n}\nelse if (other) {\n}\nelse {\n}"),
						2
				),
				Arguments.of("empty if whose condition may call", body("if (flag && next()) { // why\n}"), 2),
				Arguments.of("else after its brace", body("if (a) {\n\tuse(1);\n} else { // why\n\tuse(2);\n}"), 4),
				Arguments.of(
						"condition's second line of an else if after its brace",
						body("if (a) {\n\tuse(1);\n} else if (b\n\t\t&& c) { // why\n\tuse(2);\n}"),
						5
				),
				Arguments.of(
						"catch after its brace", body("try {\n\tuse(1);\n} catch (E e) { // why\n\tuse(2);\n}"), 4
				),
				Arguments.of(
						"else with a trailing doc comment", body("if (a)\n\tuse(1);\nelse /** why */\n\tuse(2);"), 4
				),
				Arguments.of(
						"else after the end of a block comment",
						body("if (a)\n\tuse(1);\n/* open\n*/ else // why\n\tuse(2);"),
						5
				),
				Arguments.of(
						"escaped line feed", body("total = first; // why " + ESCAPED_LINE_FEED + " use(third);"), 2
				),
				Arguments.of(
						"escaped carriage return",
						body("total = first; // why " + UNICODE_ESCAPE + "000d use(third);"),
						2
				),
				Arguments.of(
						"escaped line feed, repeated u",
						body("total = first; // why " + UNICODE_ESCAPE + "uu000A use(third);"),
						2
				),
				Arguments.of(
						"escaped line feed after an escaped backslash",
						body("total = first; // why \\\\" + ESCAPED_LINE_FEED + " use(third);"),
						2
				),
				Arguments.of(
						"escaped line feed in a block comment",
						body("total = first; /* why " + ESCAPED_LINE_FEED + " more */"),
						2
				),
				Arguments.of("escaped quote", body("total = first; // why " + UNICODE_ESCAPE + "0022"), 2),
				Arguments.of(
						"escaped */ hiding code",
						body("total = first; /* why " + ESCAPED_COMMENT_END + " use(third); /* c */"),
						2
				),
				Arguments.of(
						"*/ with only its slash escaped",
						body("total = first; /* why *" + UNICODE_ESCAPE + "002f use(third); /* c */"),
						2
				),
				Arguments.of(
						"escaped backslash that keeps a string open",
						body("name = \"" + ESCAPED_BACKSLASH + "\"; // why\";"),
						2
				),
				Arguments.of("malformed escape", body("total = first; // why " + UNICODE_ESCAPE + "00g0"), 2),
				Arguments.of("truncated escape", body("total = first; // why " + UNICODE_ESCAPE + "00"), 2),
				Arguments.of(
						"escaped line feed in the second comment",
						body("total = first; /* a */ // why " + ESCAPED_LINE_FEED + " use(third);"),
						2
				)
		);
	}

	/**
	 * A comparison and its right operand of 20 columns or less never end up alone on a line, whatever
	 * holds them.
	 */
	private static Stream<Arguments> rewrapComparisonTailProvider() {
		final var x = "x".repeat(60);
		final var arguments = new ArrayList<Arguments>();
		for (var tail : List.of("< 0", "> 0", "<= 0", ">= 0", "== null", "!= null", "instanceof Foo")) {
			final var y = "y".repeat(37);
			arguments.add(
					Arguments.of(
							"if ... " + tail,
							"if (check(" + x + ", " + y + ") " + tail + ")\n\tuse();",
							"if (check(\n\t\t" + x + ", " + y + "\n) " + tail + ")"
					)
			);
		}
		final var y = "y".repeat(36);
		arguments.addAll(List.of(
				Arguments.of(
						"return",
						"return check(" + x + ", " + y + ") == null;",
						"return check(\n\t\t" + x + ", " + y + "\n) == null;"
				),
				Arguments.of(
						"while",
						"while (check(" + x + ", " + y + ") > 0)\n\tuse();",
						"while (check(\n\t\t" + x + ", " + y + "\n) > 0)"
				),
				Arguments.of(
						"negated group in the tail",
						"if (check(" + x + ", " + "y".repeat(20) + ") != !(first || last))\n\tuse();",
						"if (check(\n\t\t" + x + ", " + "y".repeat(20) + "\n) != !(first || last))"
				),
				Arguments.of(
						"operand of 19 columns, 21 with its operator",
						"if (" + "x".repeat(100) + " < " + "z".repeat(19) + ")\n\tuse();",
						"if (" + "x".repeat(100) + "\n\t\t< " + "z".repeat(19) + ")"
				),
				Arguments.of(
						"call operand of 20 columns with its operator",
						"if (" + "x".repeat(100) + " < " + "z".repeat(15) + "(a))\n\tuse();",
						"if (" + "x".repeat(100) + " < " + "z".repeat(15) + "(\n\t\ta\n))"
				),
				Arguments.of(
						"call operand of 21 columns with its operator",
						"if (" + "x".repeat(100) + " < " + "z".repeat(16) + "(a))\n\tuse();",
						"if (" + "x".repeat(100) + "\n\t\t< " + "z".repeat(16) + "(a))"
				),
				Arguments.of(
						"parenthesized operand of 21 columns with its operator",
						"if (" + "x".repeat(100) + " < (" + "z".repeat(13) + " + 1))\n\tuse();",
						"if (" + "x".repeat(100) + "\n\t\t< (" + "z".repeat(13) + " + 1))"
				),
				Arguments.of(
						"two comparisons sharing the last line",
						"return " + "x".repeat(105) + " == " + "y".repeat(10) + " != " + "z".repeat(10) + ";",
						"return " + "x".repeat(105) + "\n\t\t== " + "y".repeat(10) + " != " + "z".repeat(10) + ";"
				),
				Arguments.of(
						"short sum tail",
						"return " + "a".repeat(105) + " + 1;",
						"return " + "a".repeat(105) + "\n\t\t+ 1;"
				),
				Arguments.of(
						"short conjunction tail",
						"if (" + "a".repeat(108) + " && b)\n\tuse();",
						"if (" + "a".repeat(108) + "\n\t\t&& b)"
				),
				Arguments.of(
						"comparison with its long operand on the right",
						"if (limits < " + "x".repeat(100) + ")\n\tuse();",
						"if (limits\n\t\t< " + "x".repeat(100) + ")"
				),
				Arguments.of(
						"assigned comparison that fits below the =",
						"final var has = check(" + x + ", " + "y".repeat(27) + ") < 0;",
						"final var has =\n\t\tcheck(" + x + ", " + "y".repeat(27) + ") < 0;"
				),
				Arguments.of(
						"assigned comparison whose tail alone does not fit below the =",
						"final var has = check(" + x + ", " + "y".repeat(33) + ") < 0;",
						"final var has = check(\n\t\t" + x + ", " + "y".repeat(33) + "\n) < 0;"
				),
				Arguments.of(
						"assigned comparison that does not fit below the =",
						"final var has = check(" + x + ", " + "y".repeat(60) + ") < 0;",
						"final var has = check(\n\t\t" + x + ",\n\t\t" + "y".repeat(60) + "\n) < 0;"
				)
		));
		return arguments.stream();
	}

	/** One step on a line holding only a part of a {@code &&} or {@code ||} expression. */
	private static Stream<Arguments> rewrapContinuedConditionProvider() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		return Stream.of(
				Arguments.of(
						"if",
						"if (first || " + x + " || " + y + "\n\t\t|| last)\n\tuse();",
						0,
						"if (first || " + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"while",
						"while (first && " + x + " && " + y + "\n\t\t&& last)\n\tuse();",
						0,
						"while (first && " + x + "\n\t\t&& " + y
				),
				Arguments.of(
						"return",
						"return first || " + x + " || " + y + "\n\t\t|| last;",
						0,
						"return first || " + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"assignment",
						"flag = first || " + x + " || " + y + "\n\t\t|| last;",
						0,
						"flag = first || " + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"declarator",
						"final var flag = first || " + x + " || " + y + "\n\t\t|| last;",
						0,
						"final var flag = first || " + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"argument on lines of its own",
						"use(\n\t\t" + x + " && " + y + "\n\t\t\t\t&& last\n);",
						1,
						"\t\t" + x + "\n\t\t\t\t&& " + y
				),
				Arguments.of(
						"line led by the operator, going on",
						"if (first\n\t\t|| " + x + " || " + y + "\n\t\t|| last)\n\tuse();",
						1,
						"\t\t|| " + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"line led by the operator, ending the condition",
						"if (first\n\t\t|| " + x + " || " + y + ")\n\tuse();",
						1,
						"\t\t|| " + x + "\n\t\t|| " + y + ")"
				),
				Arguments.of(
						"line led by the operator, indented with spaces",
						"if (first\n        || " + x + " || " + y + ")\n\tuse();",
						1,
						"\t\t|| " + x + "\n\t\t|| " + y + ")"
				),
				Arguments.of(
						"tighter operator than the one going on",
						"if (" + x + " && " + y + "\n\t\t|| last)\n\tuse();",
						0,
						"if (" + x + "\n\t\t&& " + y
				),
				Arguments.of(
						"operand of the leading operator going on",
						"if (first\n\t\t|| " + x + " && " + y + "\n\t\t\t\t&& last)\n\tuse();",
						1,
						"\t\t|| " + x + "\n\t\t\t\t&& " + y
				),
				Arguments.of(
						"loosest operator, its operand going on at a tighter one",
						"if (" + x + " || " + y + " && a\n\t\t&& last)\n\tuse();",
						0,
						"if (" + x + "\n\t\t|| " + y + " && a"
				),
				Arguments.of(
						"loosest operator, its operand going on at a comparison",
						"if (" + x + " || " + y + "\n\t\t== last)\n\tuse();",
						0,
						"if (" + x + "\n\t\t|| " + y
				),
				Arguments.of(
						"first line at the limit",
						"if (" + "a".repeat(103) + " || b || c\n\t\t|| last)\n\tuse();",
						0,
						"if (" + "a".repeat(103) + " || b\n\t\t|| c"
				),
				Arguments.of(
						"first line one over the limit with its last operand",
						"if (" + "a".repeat(104) + " || b || c\n\t\t|| last)\n\tuse();",
						0,
						"if (" + "a".repeat(104) + "\n\t\t|| b || c"
				),
				Arguments.of(
						"only operand at the limit",
						"if (" + "a".repeat(108) + " || b\n\t\t|| last)\n\tuse();",
						0,
						"if (" + "a".repeat(108) + "\n\t\t|| b"
				),
				Arguments.of(
						"call split when the first operand is one over the limit",
						"if (" + "a".repeat(109) + " || check(b)\n\t\t|| last)\n\tuse();",
						0,
						"if (" + "a".repeat(109) + " || check(\n\t\tb\n)"
				)
		);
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
				Arguments.of(
						"assignment, spaces",
						indented(spaces, "accumulatedTotal = first;"),
						List.of("\t\taccumulatedTotal =", "\t\t\t\tfirst;")
				),
				Arguments.of(
						"assignment, a tab then spaces",
						indented("\t    ", "accumulatedTotal = first;"),
						List.of("\t\taccumulatedTotal =", "\t\t\t\tfirst;")
				),
				Arguments.of(
						"arguments, spaces",
						indented(spaces, "accumulate(first, second);"),
						List.of("\t\taccumulate(", "\t\t\t\tfirst, second", "\t\t);")
				),
				Arguments.of(
						"arguments, spaces around a tab",
						indented("  \t  ", "accumulate(first, second);"),
						List.of("\taccumulate(", "\t\t\tfirst, second", "\t);")
				),
				Arguments.of(
						"assigned call split where it stands, spaces",
						indented(spaces, "total = collect(" + x + ", " + y + ");"),
						List.of("\t\ttotal = collect(", "\t\t\t\t" + x + ",", "\t\t\t\t" + y, "\t\t);")
				),
				Arguments.of(
						"lambda argument, spaces",
						indented(spaces, "use(x -> transform(first, second));"),
						List.of("\t\tuse(x ->", "\t\t\t\ttransform(first, second)", "\t\t);")
				),
				Arguments.of(
						"returned conjunction, a tab then spaces",
						indented("\t    ", "return " + x + " && " + y + ";"),
						List.of("\t\treturn " + x, "\t\t\t\t&& " + y + ";")
				),
				Arguments.of(
						"returned group, a tab then spaces",
						indented("\t    ", "return !(" + x + " && " + y + ");"),
						List.of("\t\treturn !(" + x, "\t\t\t\t&& " + y + ");")
				),
				Arguments.of(
						"returned group, spaces",
						indented(spaces, "return !(" + x + " && " + y + ");"),
						List.of("\t\treturn !(" + x, "\t\t\t\t&& " + y + ");")
				),
				Arguments.of(
						"returned sum, spaces",
						indented(spaces, "return " + x + " + " + y + ";"),
						List.of("\t\treturn " + x, "\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"returned ternary, spaces",
						indented(spaces, "return flag ? first : second;"),
						List.of("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t: second;")
				),
				Arguments.of(
						"sole ternary argument, spaces",
						indented(spaces, "use(flag ? first : second);"),
						List.of("\t\tuse(flag", "\t\t\t\t? first", "\t\t\t\t: second", "\t\t);")
				)
		);
	}

	/** One step on a line whose parentheses group operands of {@code &&} or {@code ||}. */
	private static Stream<Arguments> rewrapInnerLogicalProvider() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var negated = "!(" + x + " && " + y + ")";
		final var broken = "!(" + x + "\n\t\t&& " + y + ")";
		return Stream.of(
				Arguments.of("if", "if (" + negated + ")\n\tuse();", "if (" + broken + ")"),
				Arguments.of("while", "while (" + negated + ")\n\tuse();", "while (" + broken + ")"),
				Arguments.of("return", "return " + negated + ";", "return " + broken + ";"),
				Arguments.of("assert", "assert " + negated + ";", "assert " + broken + ";"),
				Arguments.of("declarator", "final boolean ok = " + negated + ";", "final boolean ok = " + broken + ";"),
				Arguments.of(
						"declarator that fits below the =",
						"final boolean ok = !(" + "x".repeat(50) + " && " + "y".repeat(45) + ");",
						"final boolean ok =\n\t\t!(" + "x".repeat(50) + " && " + "y".repeat(45) + ");"
				),
				Arguments.of(
						"condition of a ternary on later lines",
						"return !(" + x + " || " + y + ")\n\t\t? first\n\t\t: second;",
						"return !(" + x + "\n\t\t|| " + y + ")"
				),
				Arguments.of(
						"outer group before the one in it",
						"if (!(first && (" + x + " || " + y + ")))\n\tuse();",
						"if (!(first\n\t\t&& (" + x + " || " + y + ")))"
				),
				Arguments.of(
						"inner group when the outer one's first line does not fit",
						"if (((" + "x".repeat(100) + " || " + "y".repeat(20) + ") && z))\n\tuse();",
						"if (((" + "x".repeat(100) + "\n\t\t|| " + "y".repeat(20) + ") && z))"
				),
				Arguments.of(
						"loosest level of a group",
						"if (!(" + x + " || " + "y".repeat(40) + " && " + "z".repeat(40) + "))\n\tuse();",
						"if (!(" + x + "\n\t\t|| " + "y".repeat(40) + " && " + "z".repeat(40) + "))"
				),
				Arguments.of(
						"last of two groups side by side",
						"return ((" + "w".repeat(40) + " && " + "x".repeat(10) + ") == (" + "y".repeat(40) + " && "
								+ "z".repeat(20) + "));",
						"return ((" + "w".repeat(40) + " && " + "x".repeat(10) + ") == (" + "y".repeat(40) + "\n\t\t&& "
								+ "z".repeat(20) + "));"
				),
				Arguments.of(
						"first of two groups side by side when the last one's first line does not fit",
						"return ((" + "w".repeat(40) + " && " + "x".repeat(20) + ") == (" + "y".repeat(40) + " && "
								+ "z".repeat(20) + "));",
						"return ((" + "w".repeat(40) + "\n\t\t&& " + "x".repeat(20) + ") == (" + "y".repeat(40) + " && "
								+ "z".repeat(20) + "));"
				),
				Arguments.of(
						"as many operands as fit",
						"if (!(" + "x".repeat(40) + " && " + "y".repeat(40) + " && " + "z".repeat(40) + "))\n\tuse();",
						"if (!(" + "x".repeat(40) + " && " + "y".repeat(40) + "\n\t\t&& " + "z".repeat(40) + "))"
				),
				Arguments.of(
						"first line at the limit",
						"if (!(" + "a".repeat(106) + " && b))\n\tuse();",
						"if (!(" + "a".repeat(106) + "\n\t\t&& b))"
				),
				Arguments.of(
						"one column shorter once broken",
						"if (!(ab && " + "x".repeat(110) + "))\n\tuse();",
						"if (!(ab\n\t\t&& " + "x".repeat(110) + "))"
				),
				Arguments.of(
						"last line at the limit",
						"if (!(flag && " + "x".repeat(99) + "))\n\tuse();",
						"if (!(flag\n\t\t&& " + "x".repeat(99) + "))"
				),
				Arguments.of(
						"last line one over the limit by its closing parentheses alone",
						"if (!(flag && " + "x".repeat(100) + "))\n\tuse();",
						"if (!(flag\n\t\t&& " + "x".repeat(100) + "))"
				),
				Arguments.of(
						"call to split in the last operand, ahead of a tail over the limit",
						"throw !(flag && check(" + x + ", " + "y".repeat(30) + ")) ? first : second;",
						"throw !(flag\n\t\t&& check(" + x + ", " + "y".repeat(30) + ")) ? first : second;"
				),
				Arguments.of(
						"call to split in the first operand, ahead of a tail over the limit",
						"throw !(check(" + x + ", " + "y".repeat(30) + ") && known) ? " + "z".repeat(90) + " : second;",
						"throw !(check(\n\t\t" + x + ", " + "y".repeat(30) + "\n) && known) ? " + "z".repeat(90)
								+ " : second;"
				),
				Arguments.of(
						"call with an argument of 20 columns in the last operand, ahead of a tail over the limit",
						"throw !(flag && check(" + "z".repeat(20) + ")) ? " + x + " : " + y + ";",
						"throw !(flag && check(\n\t\t" + "z".repeat(20) + "\n)) ? " + x + " : " + y + ";"
				),
				Arguments.of(
						"call with an argument of 21 columns in the last operand, ahead of a tail over the limit",
						"throw !(flag && check(" + "z".repeat(21) + ")) ? " + x + " : " + y + ";",
						"throw !(flag\n\t\t&& check(" + "z".repeat(21) + ")) ? " + x + " : " + y + ";"
				),
				Arguments.of(
						"last operand over the limit without the tail",
						"throw !(flag && " + "x".repeat(115) + ") ? first : second;",
						"throw !(flag\n\t\t&& " + "x".repeat(115) + ") ? first : second;"
				),
				Arguments.of(
						"last line one over the limit by its opening brace",
						"if (!(flag && " + "x".repeat(98) + ")) {\n\tuse();\n\trun();\n}",
						"if (!(flag\n\t\t&& " + "x".repeat(98) + ")) {"
				),
				Arguments.of(
						"group in the left operand of a short comparison",
						"if ((" + x + " && " + y + ") == last)\n\tuse();",
						"if ((" + x + "\n\t\t&& " + y + ") == last)"
				),
				Arguments.of(
						"group in a comparison of 21 columns",
						"if (!(check(" + x + ", " + "y".repeat(20) + ") != (second || others)))\n\tuse();",
						"if (!(check(" + x + ", " + "y".repeat(20) + ") != (second\n\t\t|| others)))"
				),
				Arguments.of(
						"group in a relational comparison of 20 columns",
						"if (check(" + x + ", " + "y".repeat(25) + ") > ((a && b) ? 1 : 2))\n\tuse();",
						"if (check(\n\t\t" + x + ", " + "y".repeat(25) + "\n) > ((a && b) ? 1 : 2))"
				),
				Arguments.of(
						"group in an argument, which the list split moves first",
						"accumulate(" + negated + ", z);",
						"accumulate(\n\t\t" + negated + ",\n\t\tz\n);"
				),
				Arguments.of(
						"bare operator before the groups of arithmetic beside it",
						"return x1 * (" + "a".repeat(40) + " + b) + x2 * (" + "c".repeat(40) + " + d);",
						"return x1 * (" + "a".repeat(40) + " + b)\n\t\t+ x2 * (" + "c".repeat(40) + " + d);"
				),
				Arguments.of(
						"call in a group of a sum",
						"return (first + check(" + x + ", " + y + "));",
						"return (first + check(\n\t\t" + x + ",\n\t\t" + y + "\n));"
				),
				Arguments.of(
						"outermost operator before a group",
						"return " + "w".repeat(40) + " && (" + "x".repeat(50) + " || " + y + ");",
						"return " + "w".repeat(40) + "\n\t\t&& (" + "x".repeat(50) + " || " + y + ");"
				),
				Arguments.of(
						"group in a ternary's branch, which the ternary goes before",
						"return flag ? (" + x + " || " + y + ") : second;",
						"return flag\n\t\t? (" + x + " || " + y + ")\n\t\t: second;"
				)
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
						"call after a colon label whose guard is a group",
						inMethod(
								"\t\tswitch (k) {",
								"\t\t\tcase String text when (enabled && known): use(" + x + ", second);",
								"\t\t}"
						),
						3,
						3,
						List.of(
								"\t\t\tcase String text when (enabled && known): use(",
								"\t\t\t\t\t" + x + ", second",
								"\t\t\t);"
						)
				),
				Arguments.of(
						"call after a colon label with a plain guard",
						inMethod(
								"\t\tswitch (k) {",
								"\t\t\tcase String text when enabled && known: use(" + x + ", second);",
								"\t\t\tdefault:",
								"\t\t}"
						),
						3,
						3,
						List.of(
								"\t\t\tcase String text when enabled && known: use(",
								"\t\t\t\t\t" + x + ", second",
								"\t\t\t);"
						)
				),
				Arguments.of(
						"operator after a colon label with a guard",
						inMethod(
								"\t\tswitch (k) {",
								"\t\t\tcase Long n when first && second: total = " + x + " + " + "y".repeat(40) + ";",
								"\t\t\tdefault:",
								"\t\t}"
						),
						3,
						3,
						List.of(
								"\t\t\tcase Long n when first && second: total = " + x,
								"\t\t\t\t\t+ " + "y".repeat(40) + ";"
						)
				),
				Arguments.of(
						"group after a colon label with a guard group",
						inMethod(
								"\t\tswitch (k) {",
								"\t\t\tcase Long n when !(a && b): assert !(first && " + "x".repeat(70) + ");",
								"\t\t\tdefault:",
								"\t\t}"
						),
						3,
						3,
						List.of(
								"\t\t\tcase Long n when !(a && b): assert !(first",
								"\t\t\t\t\t&& " + "x".repeat(70) + ");"
						)
				),
				Arguments.of(
						"call around a switch with a guard",
						inMethod(
								"\t\ttransform(switch (obj) { case String text when enabled && known -> first; default -> last; }, "
										+ "x".repeat(18) + ");"
						),
						2,
						2,
						List.of(
								"\t\ttransform(",
								"\t\t\t\tswitch (obj) { case String text when enabled && known -> first; default -> last; }, "
										+ "x".repeat(18),
								"\t\t);"
						)
				),
				Arguments.of(
						"group in a rule's body before the one in its guard",
						inMethod(
								"\t\treturn switch (k) {",
								"\t\t\tcase String text when !(enabled && known) -> !(first && " + x + ");",
								"\t\t\tdefault -> last;",
								"\t\t};"
						),
						3,
						3,
						List.of(
								"\t\t\tcase String text when !(enabled && known) -> !(first",
								"\t\t\t\t\t&& " + x + ");"
						)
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
						List.of(
								"class T {",
								"\t<T extends Number & Comparable<T>> long m(long " + x + ", long " + y + ") {",
								"\t\treturn 1;",
								"\t}",
								"}"
						),
						1,
						1,
						List.of(
								"\t<T extends Number & Comparable<T>> long m(",
								"\t\t\tlong " + x + ",",
								"\t\t\tlong " + y,
								"\t) {"
						)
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
						inMethod(
								"\t\tuse(",
								"\t\t\t\tnew Holder() { long count = " + x + " + " + y + ";",
								"\t\t\t\t}",
								"\t\t);"
						),
						3,
						3,
						List.of("\t\t\t\tnew Holder() { long count =", "\t\t\t\t\t\t" + x + " + " + y + ";")
				),
				Arguments.of(
						"ternary condition ending the line in an argument",
						inMethod(
								"\t\tuse(",
								"\t\t\t\tfirst,",
								"\t\t\t\t" + x + " > " + y,
								"\t\t\t\t\t\t? 1",
								"\t\t\t\t\t\t: 2",
								"\t\t);"
						),
						4,
						4,
						List.of("\t\t\t\t" + x, "\t\t\t\t\t\t> " + y)
				),
				Arguments.of(
						"ternary condition ending the line in an annotation's value",
						List.of(
								"class T {",
								"\t@Maxima(",
								"\t\t\t" + x + " > " + y,
								"\t\t\t\t\t? 1",
								"\t\t\t\t\t: 2",
								"\t)",
								"\tlong value;",
								"}"
						),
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
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? first",
								"\t\t\t\t: other",
								"\t\t\t\t\t\t? second",
								"\t\t\t\t\t\t: " + x + " + " + y + ";"
						),
						6,
						6,
						List.of("\t\t\t\t\t\t: " + x, "\t\t\t\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"true branch of a ternary nested in a false branch",
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? first",
								"\t\t\t\t: other",
								"\t\t\t\t\t\t? " + x + " + " + y,
								"\t\t\t\t\t\t: second;"
						),
						5,
						5,
						List.of("\t\t\t\t\t\t? " + x, "\t\t\t\t\t\t\t\t+ " + y)
				),
				Arguments.of(
						"false branch of a ternary nested in a true branch whose : is on a later line",
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? other",
								"\t\t\t\t\t\t? first",
								"\t\t\t\t\t\t: " + x + " + " + y,
								"\t\t\t\t: second;"
						),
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
						List.of(
								"class T {",
								"\tlong first = 1,",
								"\t\t\tsecond = 2,",
								"\t\t\tthird = " + x + " + " + y + ";",
								"}"
						),
						3,
						3,
						List.of("\t\t\tthird = " + x, "\t\t\t\t\t+ " + y + ";")
				),
				Arguments.of(
						"false branch led by its colon in an annotation's value",
						List.of(
								"class T {",
								"\t@Maxima(",
								"\t\t\tflag",
								"\t\t\t\t\t? first",
								"\t\t\t\t\t: " + x + " + " + y,
								"\t)",
								"\tlong value;",
								"}"
						),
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
						List.of(
								"class T extends Base {",
								"\tT() {",
								"\t\tsuper(",
								"\t\t\t\t" + x + " + " + y,
								"\t\t);",
								"\t}",
								"}"
						),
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
						inMethod(
								"\t\tfinal long first = 1,",
								"\t\t\t\tsecond = " + x + " + " + y + ",",
								"\t\t\t\tthird = 2;"
						),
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
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? first",
								"\t\t\t\t: other",
								"\t\t\t\t\t\t+ " + x + " * " + y + ";"
						),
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
						List.of(
								"class T {",
								"\t@Maxima(",
								"\t\t\tfirst",
								"\t\t\t\t\t+ " + x + " * " + y,
								"\t)",
								"\tlong value;",
								"}"
						),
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
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? first",
								"\t\t\t\t: " + x + " > " + y,
								"\t\t\t\t\t\t? 1",
								"\t\t\t\t\t\t: 2;"
						),
						4,
						4,
						List.of("\t\t\t\t: " + x, "\t\t\t\t\t\t> " + y)
				),
				Arguments.of(
						"operand line of a parenthesized ternary condition",
						inMethod(
								"\t\tfinal var v = (alpha", "\t\t\t\t|| " + x + " && " + y + ")", "\t\t\t\t? one : two;"
						),
						3,
						3,
						List.of("\t\t\t\t|| " + x, "\t\t\t\t\t\t&& " + y + ")")
				),
				Arguments.of(
						"operand line of a parenthesized false branch led by its colon",
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? one",
								"\t\t\t\t: (alpha",
								"\t\t\t\t\t\t|| " + x + " && " + y + ");"
						),
						5,
						5,
						List.of("\t\t\t\t\t\t|| " + x, "\t\t\t\t\t\t\t\t&& " + y + ");")
				),
				Arguments.of(
						"a block comment ending the line before an argument",
						inMethod("\t\tuse(a, /* n= */", "\t\t\t\t5);"),
						2,
						2,
						List.of("\t\t/* n= */", "\t\tuse(a,")
				),
				Arguments.of(
						"a block comment sharing its line with code above the statement",
						inMethod("\t\t/* a */ use(1);", "\t\tlong x = 1; // note"),
						3,
						3,
						List.of("\t\t// note", "\t\tlong x = 1;")
				),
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
						inMethod(
								"\t\tuse(\"\"\"",
								" ".repeat(12) + "text",
								textBlockEnd + "long " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2;"
						),
						4,
						4,
						List.of(
								textBlockEnd + "long " + "a".repeat(60) + " = 1,", "\t\t\t\t" + "b".repeat(60) + " = 2;"
						)
				),
				Arguments.of(
						"call closing the method body",
						List.of("class T {", "\tvoid m() {", "\t\taccumulate(first, second); }", "}"),
						2,
						2,
						List.of("\t\taccumulate(", "\t\t\t\tfirst, second", "\t\t); }")
				),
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
				Arguments.of(
						"stray semicolon in a block lambda",
						inMethod("\t\tuse(() -> { run(first);; });"),
						2,
						2,
						List.of("\t\tuse(() -> {", "\t\t\trun(first);", "\t\t\t;", "\t\t});")
				),
				Arguments.of(
						"whitespace after an assignment statement's semicolon",
						inMethod("\t\taccumulatedTotal = 1; "),
						2,
						2,
						List.of("\t\taccumulatedTotal =", "\t\t\t\t1;")
				),
				Arguments.of(
						"whitespace after the semicolon",
						List.of("class T {", "\tlong a = 1; ", "}"),
						1,
						1,
						List.of("\tlong a =", "\t\t\t1;")
				),
				Arguments.of(
						"sole ternary argument of a call in a for header",
						inMethod("\t\tfor (i = next(flag ? first : second); i < n; ++i)", "\t\t\tuse(i);"),
						2,
						2,
						List.of("\t\tfor (i = next(flag", "\t\t\t\t? first", "\t\t\t\t: second", "\t\t); i < n; ++i)")
				),
				Arguments.of(
						"sole ternary argument of a call inside another in a for header",
						inMethod("\t\tfor (i = use(next(flag ? first : second)); i < n; ++i)", "\t\t\tuse(i);"),
						2,
						2,
						List.of(
								"\t\tfor (i = use(next(flag",
								"\t\t\t\t? first",
								"\t\t\t\t: second",
								"\t\t)); i < n; ++i)"
						)
				),
				Arguments.of(
						"group on a line led by its operator",
						body("return allowed != null\n\t\t&& (kind == Kind.MAP || !\"get\".equals(method) || !catchesApart(" + x + "));"),
						3,
						3,
						atIndent(
								"\t\t\t\t",
								"&& (kind == Kind.MAP || !\"get\".equals(method)\n\t\t|| !catchesApart(" + x + "));"
						)
				),
				Arguments.of(
						"group of a do-while condition on its body's closing brace line",
						body("do {\n\trun();\n} while (!(" + x + " && " + y + "));"),
						4,
						4,
						atIndent("\t\t", "} while (!(" + x + "\n\t\t&& " + y + "));")
				),
				Arguments.of(
						"group in an argument alone on its line",
						body("use(\n\t\t!(" + x + " && " + y + "),\n\t\tz\n);"),
						3,
						3,
						atIndent("\t\t\t\t", "!(" + x + "\n\t\t&& " + y + "),")
				),
				Arguments.of(
						"tiny call of a chain begun on an earlier line",
						body("return strip(\n\t\t" + x + "\n).before(second);"),
						4,
						4,
						atIndent("\t\t", ").before(\n\t\tsecond\n);")
				),
				Arguments.of(
						"group before a call's (",
						body("return (" + x + " || " + y + ").equals(first);"),
						2,
						2,
						atIndent("\t\t", "return (" + x + "\n\t\t|| " + y + ").equals(first);")
				),
				Arguments.of(
						"group in an enum constant's body",
						List.of(
								"enum T {",
								"\tA {",
								"\t\tboolean m() {",
								"\t\t\treturn !(" + x + " && " + y + ");",
								"\t\t}",
								"\t}",
								"}"
						),
						3,
						3,
						atIndent("\t\t\t", "return !(" + x + "\n\t\t&& " + y + ");")
				),
				Arguments.of(
						"operand line of a group",
						body("if (!(first\n\t\t|| " + x + " && " + y + "))\n\tuse();"),
						3,
						3,
						atIndent("\t\t\t\t", "|| " + x + "\n\t\t&& " + y + "))")
				),
				Arguments.of(
						"group in a statement of a block lambda in a for header",
						body("for (var v : collect(() -> {\n\treturn !(" + x + " && " + y + ");\n}))\n\tuse(v);"),
						3,
						3,
						atIndent("\t\t\t", "return !(" + x + "\n\t\t&& " + y + ");")
				),
				Arguments.of(
						"call a field is assigned",
						member("private final List<String> names = collect(" + x + ", " + y + ");"),
						1,
						1,
						atIndent("\t", "private final List<String> names = collect(\n\t\t" + x + ",\n\t\t" + y + "\n);")
				),
				Arguments.of(
						"call in the body on a for header's line",
						inMethod("\t\tfor (var v : values) use(first, second);"),
						2,
						2,
						List.of("\t\tfor (var v : values) use(", "\t\t\t\tfirst, second", "\t\t);")
				),
				Arguments.of(
						"statement of a block lambda in a for header",
						inMethod(
								"\t\tfor (var v : collect(() -> {",
								"\t\t\taccumulate(first, second);",
								"\t\t}))",
								"\t\t\tuse(v);"
						),
						3,
						3,
						List.of("\t\t\taccumulate(", "\t\t\t\t\tfirst, second", "\t\t\t);")
				),
				Arguments.of(
						"field of an anonymous class in a for header",
						body("for (var h = new Holder() {\n\tint count = go(" + x + ", " + y + ");\n}; h.next(); )\n\tuse(h);"),
						3,
						3,
						atIndent("\t\t\t", "int count = go(\n\t\t" + x + ",\n\t\t" + y + "\n);")
				),
				Arguments.of(
						"call in a returned ternary's condition that goes on past it",
						inMethod("\t\treturn check(first, second, others) == null ? a : b;"),
						2,
						2,
						List.of("\t\treturn check(", "\t\t\t\tfirst, second, others", "\t\t) == null ? a : b;")
				),
				Arguments.of(
						"returned ternary whose condition goes on past a call with short arguments",
						inMethod("\t\treturn check(first, second) == null ? a : b;"),
						2,
						2,
						List.of("\t\treturn check(first, second) == null", "\t\t\t\t? a", "\t\t\t\t: b;")
				),
				Arguments.of(
						"ternary nested in a false branch, its condition a call with a short argument",
						body("return flag\n\t\t? a\n\t\t: check(first) ? b : c;"),
						4,
						4,
						List.of("\t\t\t\t: check(first)", "\t\t\t\t\t\t? b", "\t\t\t\t\t\t: c;")
				),
				Arguments.of(
						"sole ternary argument whose condition is a call with a short argument, after a call with wide ones",
						body("strip(" + x + ").use(check(first) == null ? a : b);"),
						2,
						2,
						List.of("\t\tstrip(", "\t\t\t\t" + x, "\t\t).use(check(first) == null ? a : b);")
				),
				Arguments.of(
						"sole ternary argument of a call on a line of a list opened on an earlier line",
						inMethod("\t\tuse(", "\t\t\t\tfirst,", "\t\t\t\tlog(flag ? a : b)", "\t\t);"),
						4,
						4,
						List.of("\t\t\t\tlog(flag", "\t\t\t\t\t\t? a", "\t\t\t\t\t\t: b", "\t\t\t\t)")
				),
				Arguments.of(
						"single-value annotation one column shorter once split",
						List.of("class T {", "\t@Maxima(first + second)", "\tlong value;", "}"),
						1,
						1,
						List.of("\t@Maxima(", "\t\t\tfirst + second", "\t)")
				),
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
				Arguments.of(
						"condition no shorter once broken",
						inMethod("\t\tif (abc && " + "x".repeat(120) + ")", "\t\t\tuse();"),
						2
				),
				Arguments.of(
						"group ahead of a ternary's long branches",
						body("throw !(enabled && known) ? " + x + " : " + y + ";"),
						2
				),
				Arguments.of(
						"group in a group ahead of a ternary's long branches",
						body("throw !(enabled && (known || ready)) ? " + x + " : " + y + ";"),
						2
				),
				Arguments.of(
						"group in a short comparison tail of a do-while",
						inMethod(
								"\t\tdo {",
								"\t\t\trun();",
								"\t\t} while (check(" + x + ", " + "y".repeat(20) + ") != (first || second));"
						),
						4
				),
				Arguments.of(
						"multi-catch type union",
						inMethod(
								"\t\ttry {",
								"\t\t\tuse();",
								"\t\t}",
								"\t\tcatch (First" + x + "Exception | Second" + y + "Exception exception) {",
								"\t\t}"
						),
						5
				),
				Arguments.of(
						"operator in a block opened on the line",
						inMethod("\t\tuse(() -> { return " + x + " + " + y + ";", "\t\t});"),
						2
				),
				Arguments.of(
						"conjunction going on in a block opened on the line",
						body("use(() -> { return " + x + " && " + y + "\n\t\t&& last;\n});"),
						2
				),
				Arguments.of(
						"group in a try resource", body("try (var r = !(" + x + " && " + y + ")) {\n\tuse(r);\n}"), 2
				),
				Arguments.of(
						"sum spelling a delimiter as a Unicode escape",
						inMethod("\t\treturn \"can" + ESCAPED_APOSTROPHE + "t\" + " + x + " + " + y + ";"),
						2
				),
				Arguments.of(
						"operator expression continuing on the next line",
						inMethod("\t\ttotal = " + x + " + " + y, "\t\t\t\t+ last;"),
						2
				),
				Arguments.of(
						"arrow body whose first line is one over the limit",
						body("return switch (k) {\n\tcase 1 -> " + "a".repeat(99) + " + b;\n\tdefault -> last;\n};"),
						3
				),
				Arguments.of(
						"arrow body in parentheses",
						body("return switch (k) {\n\tcase 1 -> (" + x + " + " + y + ");\n\tdefault -> last;\n};"),
						3
				),
				Arguments.of(
						"arrow body sum going on on the next line",
						body("return switch (k) {\n\tcase 1 -> " + x + " + " + y + "\n\t\t\t+ last;\n\tdefault -> last;\n};"),
						3
				),
				Arguments.of(
						"condition line ending in its operator",
						body("if (" + x + " && " + y + " &&\n\t\tlast)\n\tuse();"),
						2
				),
				Arguments.of(
						"condition line whose last operand ends in an operator",
						body("if (" + x + " || " + y + " &&\n\t\tlast)\n\tuse();"),
						2
				),
				Arguments.of(
						"condition line after one ending in the operator",
						body("if (first ||\n\t\t" + x + " || " + y + ")\n\tuse();"),
						3
				),
				Arguments.of(
						"condition line whose last operand is a call going on",
						body("if (" + x + " || check(" + y + ",\n\t\tlast))\n\tuse();"),
						2
				),
				Arguments.of(
						"condition line whose last operand is a group going on",
						body("if (" + x + " && (" + y + "\n\t\t|| last))\n\tuse();"),
						2
				),
				Arguments.of(
						"condition line whose last operand starts with a group going on",
						body("if (" + x + " || (" + y + "\n\t\t|| other) && last)\n\tuse();"),
						2
				),
				Arguments.of(
						"comparison going on on the next line",
						body("if (" + x + " + " + y + "\n\t\t< last)\n\tuse();"),
						2
				),
				Arguments.of(
						"conjunction going on in a for header",
						body("for (; " + x + " && " + y + "\n\t\t&& last; )\n\tuse(1);"),
						2
				),
				Arguments.of(
						"conjunction going on in an assert", body("assert " + x + " && " + y + "\n\t\t&& last;"), 2
				),
				Arguments.of(
						"conjunction going on after the list's (", body("use(" + x + " && " + y + "\n\t\t&& last);"), 2
				),
				Arguments.of(
						"operator expression after another statement",
						inMethod("\t\tuse(first); return " + x + " + " + y + ";"),
						2
				),
				Arguments.of(
						"sum that fits once respaced",
						inMethod("\t\treturn " + "a".repeat(50) + " ".repeat(30) + "+ " + "b".repeat(50) + ";"),
						2
				),
				Arguments.of(
						"operand of a parenthesized root",
						inMethod("\t\treturn (" + x + " + " + "y".repeat(30) + " * " + "z".repeat(30) + ");"),
						2
				),
				Arguments.of("sum in a group", body("return (" + x + " + " + y + ");"), 2),
				Arguments.of("comparison in a group", body("return (" + x + " == " + y + ");"), 2),
				Arguments.of(
						"group whose first line is one over the limit",
						body("if (!(" + "a".repeat(107) + " && b))\n\tuse();"),
						2
				),
				Arguments.of("group no shorter once broken", body("if (!(a && " + "x".repeat(110) + "))\n\tuse();"), 2),
				Arguments.of(
						"group spelling a delimiter as a Unicode escape",
						body("if (!(" + x + " && " + y + " && c == '" + UNICODE_ESCAPE + "0022'))\n\tuse();"),
						2
				),
				Arguments.of(
						"group in an argument sharing its line with another",
						body("use(\n\t\t!(" + x + " && " + y + "), z\n);"),
						3
				),
				Arguments.of(
						"group in an argument the list's ) follows on the line",
						body("use(\n\t\t!(" + x + " && " + y + "));"),
						3
				),
				Arguments.of("group in a for condition", body("for (; !(" + x + " && " + y + "); )\n\tuse(1);"), 2),
				Arguments.of(
						"group in an annotation sharing its line",
						List.of("class T {", "\t@Max((" + x + " && " + y + ")) long value;", "}"),
						1
				),
				Arguments.of(
						"group that goes on on the next line",
						body("if (!(" + x + " && " + y + "\n\t\t&& z))\n\tuse();"),
						2
				),
				Arguments.of(
						"operand line of a group whose own level goes on on the line",
						body("if (!(first\n\t\t|| " + x + " && " + y + " || last))\n\tuse();"),
						3
				),
				Arguments.of(
						"operand line of a sum's group", body("return (first\n\t\t+ " + x + " * " + y + ") * last;"), 3
				),
				Arguments.of(
						"comparison and call in a for header's group",
						body("for (; flag && (first || check(second, third)); )\n\tuse(1);"),
						2
				),
				Arguments.of(
						"operand line whose own level goes on on the line",
						inMethod("\t\treturn first", "\t\t\t\t|| " + x + " && " + y + " || last;"),
						3
				),
				Arguments.of(
						"argument the list's ) follows on the line",
						inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y + ");"),
						3
				),
				Arguments.of(
						"argument another item follows on the line",
						inMethod("\t\tuse(", "\t\t\t\t" + x + " + " + y + ", second", "\t\t);"),
						3
				),
				Arguments.of(
						"argument whose last operand is a text block going on past the line",
						inMethod(
								"\t\tuse(",
								"\t\t\t\t" + x + " + " + y + " + \"\"\"",
								"\t\t\t\ttext",
								"\t\t\t\t\"\"\"",
								"\t\t);"
						),
						3
				),
				Arguments.of(
						"first line one over the limit", indented("\t\t", "return " + "a".repeat(106) + " + b;"), 2
				),
				Arguments.of(
						"false branch of a ternary nested in a true branch whose : is on the line",
						inMethod(
								"\t\treturn flag",
								"\t\t\t\t? other",
								"\t\t\t\t\t\t? first",
								"\t\t\t\t\t\t: " + x + " + " + y + " : second;"
						),
						5
				),
				Arguments.of(
						"operand line in a for header",
						inMethod(
								"\t\tfor (long i = 1; i < first",
								"\t\t\t\t+ " + x + " * " + y + "; ++i)",
								"\t\t\tuse(i);"
						),
						3
				),
				Arguments.of(
						"operand line in an assert",
						inMethod("\t\tassert first", "\t\t\t\t|| " + x + " && " + y + " : \"message\";"),
						3
				),
				Arguments.of(
						"operand line of an argument starting after the list's (",
						inMethod("\t\tuse(first", "\t\t\t\t+ " + x + " * " + y, "\t\t);"),
						3
				),
				Arguments.of(
						"operand line of an argument another item follows on the line",
						inMethod("\t\tuse(", "\t\t\t\tfirst", "\t\t\t\t\t\t+ " + x + " * " + y + ", second", "\t\t);"),
						4
				),
				Arguments.of(
						"operand line of an argument whose first line a block comment's end leads",
						inMethod(
								"\t\tuse(",
								"\t\t\t\t/* a",
								"\t\t\t\t*/ first",
								"\t\t\t\t\t\t+ " + x + " * " + y,
								"\t\t);"
						),
						5
				),
				Arguments.of(
						"operand line of a true branch whose : follows on the line",
						inMethod("\t\treturn flag", "\t\t\t\t? first", "\t\t\t\t\t\t+ " + x + " * " + y + " : second;"),
						4
				),
				Arguments.of(
						"operand line of an annotation value the annotation's ) follows on the line",
						List.of(
								"class T {",
								"\t@Maxima(",
								"\t\t\tfirst",
								"\t\t\t\t\t+ " + x + " * " + y + ")",
								"\tlong value;",
								"}"
						),
						3
				),
				Arguments.of(
						"operand line of a returned assignment",
						inMethod("\t\treturn total = first", "\t\t\t\t+ " + x + " * " + y + ";"),
						3
				),
				Arguments.of(
						"true branch of a returned assignment",
						inMethod("\t\treturn total = flag", "\t\t\t\t? " + x + " + " + y, "\t\t\t\t: second;"),
						3
				),
				Arguments.of(
						"false branch of a returned assignment",
						inMethod("\t\treturn total = flag", "\t\t\t\t? first", "\t\t\t\t: " + x + " + " + y + ";"),
						4
				),
				Arguments.of(
						"true branch of a declarator in a for header",
						inMethod(
								"\t\tfor (long i = flag",
								"\t\t\t\t? " + x + " + " + y,
								"\t\t\t\t: second; i < n; ++i)",
								"\t\t\tuse(i);"
						),
						3
				),
				Arguments.of(
						"false branch of a declarator in a for header",
						inMethod(
								"\t\tfor (long i = flag",
								"\t\t\t\t? first",
								"\t\t\t\t: " + x + " + " + y + "; i < n; ++i)",
								"\t\t\tuse(i);"
						),
						4
				),
				Arguments.of(
						"assignment as an expression lambda's body",
						inMethod("\t\tuse(", "\t\t\t\tx -> total = " + x + " + " + y, "\t\t);"),
						3
				),
				Arguments.of(
						"operand line whose looser operator two levels up goes on on the line",
						inMethod(
								"\t\treturn first", "\t\t\t\t+ " + "b".repeat(50) + " * " + "c".repeat(50) + " && flag;"
						),
						3
				),
				Arguments.of(
						"operand line whose parenthesized sum a product goes on past",
						inMethod("\t\treturn (a", "\t\t\t\t+ " + "b".repeat(50) + " * " + "c".repeat(50) + ") * d;"),
						3
				),
				Arguments.of(
						"condition of a sole ternary argument on a line of its own",
						inMethod(
								"\t\tuse(",
								"\t\t\t\t" + x + " + " + y,
								"\t\t\t\t\t\t? first",
								"\t\t\t\t\t\t: second",
								"\t\t);"
						),
						3
				),
				Arguments.of(
						"annotation value the annotation's ) follows on the line",
						List.of("class T {", "\t@Maxima(", "\t\t\t" + x + " + " + y + ")", "\tlong value;", "}"),
						2
				),
				Arguments.of(
						"binary for-update item, which javac rejects",
						inMethod("\t\tfor (;;", "\t\t\t\t" + x + " + " + y + ")", "\t\t\tuse();"),
						3
				),
				Arguments.of(
						"declarator a later name follows on the line",
						inMethod("\t\tlong a = " + x + " + " + y + ", b", "\t\t\t\t= 1;"),
						2
				),
				Arguments.of("assert condition", inMethod("\t\tassert " + x + " + " + y + " > 0 : \"message\";"), 2),
				Arguments.of(
						"declarator in a for header",
						inMethod("\t\tfor (long i = " + x + " + " + y + "; i < n; ++i)", "\t\t\tuse(i);"),
						2
				),
				Arguments.of(
						"assignment statement closing the block",
						List.of("class T {", "\tvoid m() {", "\t\ttotal = " + x + " + " + y + "; }", "}"),
						2
				),
				Arguments.of(
						"return closing the block",
						List.of("class T {", "\tlong m() {", "\t\treturn " + x + " + " + y + "; }", "}"),
						2
				),
				Arguments.of(
						"declaration closing the block",
						List.of("class T {", "\tvoid m() {", "\t\tfinal long a = " + x + " + " + y + "; }", "}"),
						2
				),
				Arguments.of(
						"condition closed on a later line",
						inMethod("\t\tif (" + x + " && " + y, "\t\t)", "\t\t\tuse();"),
						2
				),
				Arguments.of(
						"false branch after its colon on the line",
						inMethod("\t\treturn flag", "\t\t\t\t? first : " + x + " + " + y + ";"),
						3
				),
				Arguments.of(
						"true branch after the condition on the line",
						inMethod("\t\treturn flag ? " + x + " + " + y, "\t\t\t\t: second;"),
						2
				),
				Arguments.of(
						"true branch whose : is on the line",
						inMethod("\t\treturn flag", "\t\t\t\t? " + x + " + " + y + " : second;"),
						3
				),
				Arguments.of(
						"annotation followed by its declaration",
						List.of("class T {", "\t@Max(value = first, other = second) long value;", "}"),
						1
				),
				Arguments.of(
						"annotation of a parameter sharing its line with another",
						List.of(
								"class T {",
								"\tvoid m(",
								"\t\t\tlong first, @Max(value = first, other = second) long second",
								"\t) {",
								"\t}",
								"}"
						),
						2
				),
				Arguments.of(
						"ternary in the annotation of a parameter sharing its line with another",
						List.of(
								"class T {",
								"\tvoid m(",
								"\t\t\tlong first, @Max(flag ? first : second) long second",
								"\t) {",
								"\t}",
								"}"
						),
						2
				),
				Arguments.of(
						"argument spelling a delimiter as a Unicode escape",
						inMethod("\t\tuse(\"a" + ESCAPED_BACKSLASH + "n\", second);"),
						2
				),
				Arguments.of(
						"ternary branch spelling a delimiter as a Unicode escape",
						inMethod("\t\tuse(flag ? \"a" + ESCAPED_BACKSLASH + "n\" : second);"),
						2
				),
				Arguments.of(
						"sole ternary argument of a call closed on a later line",
						inMethod("\t\tuse(flag ? first : second", "\t\t);"),
						2
				),
				Arguments.of(
						"ternary in a class body opened on the line",
						inMethod("\t\tuse(", "\t\t\t\tnew Holder() { int count = flag ? first : second; }", "\t\t);"),
						3
				),
				Arguments.of("sole ternary argument whose ? line is no shorter", inMethod("\t\ta(f?" + x + ":b);"), 2),
				Arguments.of("assigned ternary whose ? line is no shorter", inMethod("\t\tx=f?" + x + ":b;"), 2),
				Arguments.of(
						"sole ternary argument of a call that is not the last argument around it",
						inMethod("\t\ta(log(flag ? first : second), b);"),
						2
				),
				Arguments.of(
						"sole ternary argument of a call in an expression lambda argument",
						inMethod("\t\tuse(", "\t\t\t\ta(x -> log(flag ? first : second))", "\t\t);"),
						3
				),
				Arguments.of(
						"statement after a text block",
						inMethod(
								"\t\tString s = \"\"\"",
								"\t\t\ttext",
								"\t\t\t\"\"\"; long x = 1",
								"\t\t\t\t+ b; // note"
						),
						5
				),
				Arguments.of(
						"statement after another statement",
						inMethod("\t\tint z = 1; long x = 1", "\t\t\t\t+ b; // note"),
						3
				),
				Arguments.of("call after another statement", inMethod("\t\tint z = 1; use(first, second);"), 2),
				Arguments.of(
						"call on a text block's content line",
						inMethod("\t\tString s = \"\"\"", "\t\t\tuse(first, second)", "\t\t\t\"\"\";"),
						3
				),
				Arguments.of("empty argument list", inMethod("\t\tconsumeEverythingAccumulatedSoFar();"), 2),
				Arguments.of(
						"call compared in a for condition", body("for (; check(first, second) < 0; )\n\tuse(1);"), 2
				),
				Arguments.of(
						"comparison of a do-while whose tail is short",
						inMethod(
								"\t\tdo {",
								"\t\t\trun();",
								"\t\t} while (check(" + x + ", " + "y".repeat(34) + ") > 0);"
						),
						4
				),
				Arguments.of("comparison whose tail is short", body("if (" + "x".repeat(106) + " < 0)\n\tuse();"), 2),
				Arguments.of(
						"instanceof with a short pattern",
						body("if (" + "x".repeat(98) + " instanceof Foo foo)\n\tuse(foo);"),
						2
				),
				Arguments.of(
						"comparison operand of 18 columns, 20 with its operator",
						body("if (" + "x".repeat(100) + " < " + "z".repeat(18) + ")\n\tuse();"),
						2
				),
				Arguments.of(
						"parenthesized operand of 20 columns with its operator",
						body("if (" + "x".repeat(100) + " < (" + "z".repeat(12) + " + 1))\n\tuse();"),
						2
				),
				Arguments.of(
						"sum compared with a short tail",
						body("if (" + x + " + " + "y".repeat(45) + " > 0)\n\tuse();"),
						2
				),
				Arguments.of(
						"call in a for initializer",
						body("for (var i = start(first, second); i < n; ++i)\n\tuse(i);"),
						2
				),
				Arguments.of(
						"call in a for condition", body("for (var i = 0; check(first, second); ++i)\n\tuse(i);"), 2
				),
				Arguments.of(
						"call in a for update",
						body("for (var c = first(node); c != null; c = AstText.nextRealSibling(child)) {\n\tuse(c);\n}"),
						2
				),
				Arguments.of(
						"call a for-each goes over", body("for (var value : collect(first, second))\n\tuse(value);"), 2
				),
				Arguments.of(
						"new a for-each goes over", body("for (var value : new Range(first, second))\n\tuse(value);"), 2
				),
				Arguments.of(
						"expression lambda argument in a for header",
						body("for (var value : collect(x -> transform(x)))\n\tuse(value);"),
						2
				),
				Arguments.of(
						"call on a for header's second line",
						body("for (var c = first(node); c != null;\n\t\tc = AstText.nextRealSibling(child)) {\n\tuse(c);\n}"),
						3
				),
				Arguments.of(
						"argument line in a for header",
						body("for (var v : collect(\n\t\ttransform(first, second)\n)) {\n\tuse(v);\n}"),
						3
				),
				Arguments.of(
						"call in a block after a for header on its line",
						body("for (var v : values) { use(first, second); }"),
						2
				),
				Arguments.of("annotation's empty parentheses", List.of("class T {", "\t@Max() long value;", "}"), 1),
				Arguments.of(
						"single-value annotation no shorter once split",
						List.of("class T {", "\t@Maxim(first + second)", "\tlong value;", "}"),
						1
				),
				Arguments.of(
						"call in a class body opened on the line",
						inMethod("\t\tuse(", "\t\t\t\tnew Holder() { int count = go(second, third); }", "\t\t);"),
						3
				),
				Arguments.of(
						"delay of a postDelayed",
						inMethod(
								"\t\thandler.postDelayed(new Runnable() { public void run() { go(); } }, delay(first, second));"
						),
						2
				),
				Arguments.of("empty block lambda", inMethod("\t\tuse(() -> {});"), 2),
				Arguments.of(
						"sole ternary argument of a call opened on an earlier line",
						inMethod("\t\tuse(", "\t\t\t\tflag ? first : second", "\t\t);"),
						3
				),
				Arguments.of(
						"ternary whose condition starts on an earlier line",
						inMethod("\t\treturn first", "\t\t\t\t\t&& second ? third : fourth;"),
						3
				),
				Arguments.of(
						"returned ternary whose : is on a later line",
						inMethod("\t\treturn flag ? first", "\t\t\t\t: second;"),
						2
				),
				Arguments.of(
						"last argument whose own split is no shorter after a multi-argument call",
						inMethod("\t\tab(c, transform(first, second));"),
						2
				),
				Arguments.of("lambda parameters", inMethod("\t\treturn (first, second) -> first;"), 2),
				Arguments.of(
						"record pattern components",
						List.of(
								"class T {",
								"\tvoid m(Object o) {",
								"\t\tif (o instanceof Point(var x, var y))",
								"\t\t\treturn;",
								"\t}",
								"}"
						),
						2
				),
				Arguments.of(
						"do-while condition whose closing brace line is one over the limit once broken",
						inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (" + "a".repeat(104) + " && b);"),
						4
				),
				Arguments.of(
						"do-while condition another statement follows on the line",
						inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (" + x + " && " + y + "); run();"),
						4
				),
				Arguments.of(
						"call in a do-while condition on its body's closing brace line",
						inMethod("\t\tdo {", "\t\t\trun();", "\t\t} while (check(" + x + ", " + y + "));"),
						4
				),
				Arguments.of(
						"if condition on a line led by a closing brace",
						inMethod(
								"\t\tif (flag) {",
								"\t\t\trun();",
								"\t\t} else if (" + x + " && " + y + ")",
								"\t\t\trun();"
						),
						4
				),
				Arguments.of(
						"line led by a closing brace",
						inMethod("\t\tuse(() -> {", "\t\t\trun();", "\t\t}, 1 + b); // note"),
						4
				),
				Arguments.of(
						"argument line led by a text block's end",
						inMethod("\t\tuse(", "\t\t\t\t\"\"\"", "\t\t\t\ttext", "\t\t\t\t\"\"\", b); // note"),
						5
				),
				Arguments.of(
						"line holding no code but the end of a block comment",
						List.of("class T {", "\t/* a", "\tb */ // note", "\tlong s;", "}"),
						2
				),
				Arguments.of("code after the semicolon", inMethod("\t\tx = 1; use(y);"), 2),
				Arguments.of("code after a declaration's semicolon", inMethod("\t\tlong a = 1; use(a);"), 2),
				Arguments.of(
						"code after a declaration list's semicolon",
						inMethod("\t\tlong " + "a".repeat(60) + " = 1, " + "b".repeat(60) + " = 2; use(a);"),
						2
				),
				Arguments.of(
						"names after a comma leading the next line",
						List.of("class T {", "\tint a", "\t\t\t, b, c;", "}"),
						1
				),
				Arguments.of(
						"declaration that fits once respaced",
						List.of("class T {", "\tlong a = 1" + " ".repeat(120) + ", b = 2;", "}"),
						1
				)
		);
	}

	private static Stream<Arguments> rewrapTernaryConditionProvider() {
		final var x = "x".repeat(60);
		final var call = "check(" + x + ", " + "y".repeat(28) + ")";
		final var wide = "x".repeat(21);
		return Stream.of(
				Arguments.of(
						"group",
						"return (first || " + call + ") ? a : b;",
						"return (first || " + call + ")\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"no parentheses",
						"return first && " + call + " ? a : b;",
						"return first && " + call + "\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"negated group",
						"return !(first || " + call + ") ? a : b;",
						"return !(first || " + call + ")\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"assigned",
						"v = (first || " + call + ") ? a : b;",
						"v = (first || " + call + ")\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"call",
						"return " + call + " ? a : b;",
						"return check(\n\t\t" + x + ", " + "y".repeat(28) + "\n) ? a : b;"
				),
				Arguments.of(
						"call with an argument of 20 columns",
						"return check(" + "x".repeat(20) + ") == null ? a : b;",
						"return check(" + "x".repeat(20) + ") == null\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"call with an argument of 21 columns",
						"return check(" + "x".repeat(21) + ") == null ? a : b;",
						"return check(\n\t\t" + "x".repeat(21) + "\n) == null ? a : b;"
				),
				Arguments.of(
						"negated call with short arguments",
						"return !check(first, second) ? a : b;",
						"return !check(first, second)\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"assigned, call with a short argument",
						"v = check(first) == null ? a : b;",
						"v = check(first) == null\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"declarator, call with a short argument",
						"final var v = check(first) == other ? " + x + " : " + x + ";",
						"final var v = check(first) == other\n\t\t? " + x + "\n\t\t: " + x + ";"
				),
				Arguments.of(
						"new with a short argument",
						"return new Holder(first).empty ? a : b;",
						"return new Holder(first).empty\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"calls with short arguments, one in the other",
						"return check(strip(first)) == null ? a : b;",
						"return check(strip(first)) == null\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"chain of calls with short arguments",
						"return strip(first).check(second) ? a : b;",
						"return strip(first).check(second)\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"short call after one with wide arguments",
						"return check(" + "x".repeat(21) + ") == strip(first) ? a : b;",
						"return check(" + "x".repeat(21) + ") == strip(first)\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"call with wide arguments after a short one",
						"return strip(first) == check(" + "x".repeat(21) + ") ? a : b;",
						"return strip(first) == check(\n\t\t" + "x".repeat(21) + "\n) ? a : b;"
				),
				Arguments.of(
						"chain whose last call alone has short arguments",
						"return check(" + "x".repeat(21) + ").strip(first) ? a : b;",
						"return check(\n\t\t" + "x".repeat(21) + "\n).strip(first) ? a : b;"
				),
				Arguments.of(
						"call with short arguments before one without any",
						"return check(first).isEmpty() ? a : b;",
						"return check(first).isEmpty()\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"negated call",
						"return !" + call + " ? a : b;",
						"return !check(\n\t\t" + x + ", " + "y".repeat(28) + "\n) ? a : b;"
				),
				Arguments.of(
						"call with a conjunction for its argument",
						"return check(first && second && last) ? a : b;",
						"return check(\n\t\tfirst && second && last\n) ? a : b;"
				),
				Arguments.of(
						"call with a short conjunction for its argument",
						"return check(first && second) ? a : b;",
						"return check(first && second)\n\t\t? a\n\t\t: b;"
				),
				Arguments.of(
						"conjunction in a branch only",
						"return check(first, second, others) ? a && b : c;",
						"return check(\n\t\tfirst, second, others\n) ? a && b : c;"
				),
				Arguments.of(
						"conjunction in a branch, call with short arguments",
						"return check(first, second) ? a && b : c;",
						"return check(first, second)\n\t\t? a && b\n\t\t: c;"
				),
				Arguments.of(
						"sole argument, conjunction before a call",
						"use(flag && check(first, second, others) ? a : b);",
						"use(flag && check(first, second, others)\n\t\t? a\n\t\t: b\n);"
				),
				Arguments.of(
						"sole argument, chain whose last call has short arguments",
						"take(check(" + wide + ").strip(first) ? a : b);",
						"take(check(" + wide + ").strip(first)\n\t\t? a\n\t\t: b\n);"
				),
				Arguments.of(
						"argument after this, chain whose last call has short arguments",
						"take(this, check(" + wide + ").strip(first) ? a : b);",
						"take(this, check(" + wide + ").strip(first)\n\t\t? a\n\t\t: b\n);"
				),
				Arguments.of(
						"argument of new, chain whose last call has short arguments",
						"new Holder(check(" + wide + ").strip(first) ? a : b);",
						"new Holder(check(" + wide + ").strip(first)\n\t\t? a\n\t\t: b\n);"
				),
				Arguments.of(
						"sole argument, chain whose widest call is in the middle",
						"take(check(a).trim(" + wide + ").strip(first) ? a : b);",
						"take(check(a).trim(" + wide + ").strip(first)\n\t\t? a\n\t\t: b\n);"
				),
				Arguments.of(
						"sole argument, chain of calls with short arguments",
						"take(pick(first, second).strip(x) ? " + x + " : b);",
						"take(pick(first, second).strip(x)\n\t\t? " + x + "\n\t\t: b\n);"
				),
				Arguments.of(
						"sole argument, chain whose last call has wide arguments",
						"take(check(a).strip(" + wide + ") ? a : b);",
						"take(check(a).strip(\n\t\t" + wide + "\n) ? a : b);"
				),
				Arguments.of(
						"sole argument, negated chain",
						"take(!check(" + wide + ").strip(first) ? a : b);",
						"take(!check(\n\t\t" + wide + "\n).strip(first) ? a : b);"
				),
				Arguments.of(
						"sole argument, chain in parentheses",
						"take((check(" + wide + ").strip(first)) ? a : b);",
						"take((check(\n\t\t" + wide + "\n).strip(first)) ? a : b);"
				),
				Arguments.of(
						"sole argument, conjunction with a call with a short argument, after a call with wide ones",
						"strip(" + x + ").use(flag && check(first) ? a : b);",
						"strip(\n\t\t" + x + "\n).use(flag && check(first) ? a : b);"
				),
				Arguments.of(
						"sole argument, conjunction with a call with a short argument, no other call",
						"use(flag && check(first) ? " + x + " : b);",
						"use(flag && check(first)\n\t\t? " + x + "\n\t\t: b\n);"
				),
				Arguments.of(
						"sole argument, conjunction, before a call with wide arguments",
						"use(flag && known ? a : b).strip(" + x + ", " + "y".repeat(28) + ");",
						"use(flag && known ? a : b).strip(\n\t\t" + x + ", " + "y".repeat(28) + "\n);"
				)
		);
	}

	@Test
	public void rewrapAllBreaksAnOperandLineAboveAMovedComment() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var z = "z".repeat(50);
		final var note = "// " + "n".repeat(49);
		final var lines = new ArrayList<>(
				inMethod(
						"\t\tuse(",
						"\t\t\t\tfirst",
						"\t\t\t\t\t\t+ " + x + " * " + y,
						"\t\t\t\t\t\t+ " + z + ", " + note,
						"\t\t\t\tsecond",
						"\t\t);"
				)
		);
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

	@MethodSource("rewrapAllBreaksInsideGroupsProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapAllBreaksInsideGroups(@Nonnull String name, @Nonnull String statement, @Nonnull String expected) {
		final var lines = new ArrayList<>(body(statement));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(body(expected), lines);
		assertEquals(0, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(body(expected), lines);
	}

	@Test
	public void rewrapAllBreaksStackedOperandLinesInOneRound() {
		final var a1 = "p".repeat(60);
		final var a2 = "q".repeat(60);
		final var b1 = "r".repeat(100);
		final var lines = new ArrayList<>(
				inMethod("\t\treturn 3000000000L > first || " + a1 + " && " + a2 + " || " + b1 + " && bb || done;")
		);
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
		assertEquals(
				inMethod(
						"\t\tuse(x ->",
						"\t\t\t\ttransform(",
						"\t\t\t\t\t\t" + x + ",",
						"\t\t\t\t\t\t" + y,
						"\t\t\t\t)",
						"\t\t);"
				),
				lines
		);
	}

	@Test
	public void rewrapAllCountsAnAssignmentBreakThenOperatorBreakOnce() {
		final var x = "x".repeat(100);
		final var y = "y".repeat(60);
		final var z = "z".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\taccumulated = " + x + " + " + y + " + " + z + ";"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\taccumulated =", "\t\t\t\t" + x, "\t\t\t\t\t\t+ " + y, "\t\t\t\t\t\t+ " + z + ";"), lines
		);
	}

	@Test
	public void rewrapAllCountsANestedSplitOnce() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(60);
		final var z = "z".repeat(60);
		final var lines = new ArrayList<>(inMethod("\t\tuse(inner(" + x + ", " + y + "), " + z + ");"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod(
						"\t\tuse(",
						"\t\t\t\tinner(",
						"\t\t\t\t\t\t" + x + ",",
						"\t\t\t\t\t\t" + y,
						"\t\t\t\t),",
						"\t\t\t\t" + z,
						"\t\t);"
				),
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
				inMethod(
						"\t\treturn first",
						"\t\t\t\t+ use(",
						"\t\t\t\t\t\t" + x + ",",
						"\t\t\t\t\t\t" + y,
						"\t\t\t\t)",
						"\t\t\t\t+ last;"
				),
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
				inMethod(
						"\t\treturn flag",
						"\t\t\t\t? transform(",
						"\t\t\t\t\t\t" + x + ",",
						"\t\t\t\t\t\t" + y,
						"\t\t\t\t)",
						"\t\t\t\t: second;"
				),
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
				inMethod(
						"\t\treturn flag",
						"\t\t\t\t? first",
						"\t\t\t\t: transform(",
						"\t\t\t\t\t\t" + x + ",",
						"\t\t\t\t\t\t" + y,
						"\t\t\t\t);"
				),
				lines
		);
	}

	/** Each comment of the empty {@code if} is all that keeps it once the other has moved, so neither may. */
	@Test
	public void rewrapAllKeepsBothCommentsOfAnEmptyIf() {
		final var input = body("if (flag) " + LONG_COMMENT + "\n{ " + LONG_COMMENT + "\n}");
		final var lines = new ArrayList<>(input);
		assertEquals(0, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(input, lines);
	}

	@Test
	public void rewrapAllKeepsSourceOrderOfTwoCommentsInOneElseIfHeader() {
		final var second = "// " + "y".repeat(120);
		final var lines = new ArrayList<>(
				body("if (a)\n\tuse(1);\nelse if (b " + LONG_COMMENT + "\n\t\t&& c) " + second + "\n\tuse(2);")
		);
		assertEquals(2, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				body("if (a)\n\tuse(1);\n" + LONG_COMMENT + "\n" + second + "\nelse if (b\n\t\t&& c)\n\tuse(2);"), lines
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
	public void rewrapAllSplitsTheCallOfAShortComparisonOperand() {
		final var x = "x".repeat(60);
		final var y = "y".repeat(30);
		final var lines = new ArrayList<>(inMethod("\t\treturn first && check(" + x + ", " + y + ") < 0;"));
		assertEquals(1, LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java"));
		assertEquals(
				inMethod("\t\treturn first", "\t\t\t\t&& check(", "\t\t\t\t\t\t" + x + ", " + y, "\t\t\t\t) < 0;"),
				lines
		);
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

	@MethodSource("rewrapArrowBodyProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapArrowBody(@Nonnull String name, @Nonnull String arm, int offset, @Nonnull String replacement) {
		final var other = arm.startsWith("default") ? "case 9 -> last;" : "default -> last;";
		final var lines =
				body("return switch (k) {\n" + String.join("\n", atIndent("\t", arm)) + "\n\t" + other + "\n};");
		assertEquals(new Rewrap(3 + offset, 3 + offset, atIndent("\t\t\t", replacement)), rewrap(lines, 3 + offset));
	}

	@MethodSource("rewrapAssignedValueProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapAssignedValue(@Nonnull String name, @Nonnull String statement, @Nonnull String replacement) {
		assertEquals(new Rewrap(2, 2, atIndent("\t\t", replacement)), rewrap(body(statement), 2));
	}

	@MethodSource("rewrapBreaksAtTheRootLevelOnlyProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapBreaksAtTheRootLevelOnly(
			@Nonnull String name, @Nonnull String statement, @Nonnull List<String> replacement
	) {
		assertEquals(new Rewrap(2, 2, replacement), rewrap(indented("\t\t", statement), 2));
	}

	@MethodSource("rewrapChainProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapChain(@Nonnull String name, @Nonnull String statement, @Nonnull String replacement) {
		assertEquals(new Rewrap(2, 2, atIndent("\t\t", replacement)), rewrap(body(statement), 2));
	}

	@MethodSource("rewrapCommentMovesProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapCommentMoves(
			@Nonnull String name,
			@Nonnull List<String> lines,
			int lineIndex,
			int startLine,
			@Nonnull List<String> replacement
	) {
		assertEquals(new Rewrap(startLine, lineIndex, replacement), rewrap(lines, lineIndex));
	}

	@MethodSource("rewrapCommentStaysProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapCommentStays(@Nonnull String name, @Nonnull List<String> lines, int lineIndex) {
		assertNull(rewrap(lines, lineIndex));
	}

	@MethodSource("rewrapComparisonTailProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapComparisonTail(@Nonnull String name, @Nonnull String statement, @Nonnull String replacement) {
		assertEquals(new Rewrap(2, 2, atIndent("\t\t", replacement)), rewrap(body(statement), 2));
	}

	@MethodSource("rewrapContinuedConditionProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapContinuedCondition(
			@Nonnull String name, @Nonnull String statement, int offset, @Nonnull String replacement
	) {
		assertEquals(
				new Rewrap(2 + offset, 2 + offset, atIndent("\t\t", replacement)), rewrap(body(statement), 2 + offset)
		);
	}

	@MethodSource("rewrapIndentsWithTabsProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapIndentsWithTabs(
			@Nonnull String name, @Nonnull List<String> lines, @Nonnull List<String> replacement
	) {
		assertEquals(new Rewrap(2, 2, replacement), rewrap(lines, 2));
	}

	@MethodSource("rewrapInnerLogicalProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapInnerLogical(@Nonnull String name, @Nonnull String statement, @Nonnull String replacement) {
		assertEquals(new Rewrap(2, 2, atIndent("\t\t", replacement)), rewrap(body(statement), 2));
	}

	@MethodSource("rewrapMovesProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapMoves(
			@Nonnull String name,
			@Nonnull List<String> lines,
			int lineIndex,
			int startLine,
			@Nonnull List<String> replacement
	) {
		assertEquals(new Rewrap(startLine, lineIndex, replacement), rewrap(lines, lineIndex));
	}

	@MethodSource("rewrapRefusesProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapRefuses(@Nonnull String name, @Nonnull List<String> lines, int lineIndex) {
		assertNull(rewrap(lines, lineIndex));
	}

	@MethodSource("rewrapTernaryConditionProvider")
	@ParameterizedTest(name = "{0}")
	public void rewrapTernaryCondition(@Nonnull String name, @Nonnull String statement, @Nonnull String replacement) {
		assertEquals(new Rewrap(2, 2, atIndent("\t\t", replacement)), rewrap(body(statement), 2));
	}
}