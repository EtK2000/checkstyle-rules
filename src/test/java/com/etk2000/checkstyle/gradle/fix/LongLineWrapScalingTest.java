package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.gradle.fix.LongLineWrap.Round;
import com.etk2000.checkstyle.work.WorkCounter;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;

import javax.annotation.Nonnull;

/**
 * The fields come in nested classes of {@link #GROUP}, since Checkstyle's own parse grows
 * quadratically in one long list of members.
 */
public class LongLineWrapScalingTest {
	/** Where {@link #deep} starts: at {@link #DEPTH_SMALLEST} its statement still fits on one line. */
	private static final int DEEP_SMALLEST = 64;
	private static final int DEPTH_LARGEST = 512, DEPTH_SMALLEST = 32, GROUP = 32, LARGEST = 2048, SMALLEST = 128;
	private static final String TERNARY_CALL = "f(a && g(b) ? c : d)";

	private static void assertRuleBreaksInLinearWork(
			@Nonnull IntFunction<String> rule, @Nonnull IntFunction<List<String>> expected
	) throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				size -> {
					final var lines = List.of(
							"class T {",
							"\tint m(Object o) {",
							"\t\treturn switch (o) {",
							"\t\t\t" + rule.apply(size),
							"\t\t\tdefault -> last;",
							"\t\t};",
							"\t}",
							"}"
					);
					return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
				},
				(size, round) -> workOfRewrap(round, 3, expected.apply(size))
		);
	}

	/**
	 * A chain of {@code size} calls with one short argument each, parsed once:
	 * {@code f(a).f(a)….f(a);}.
	 */
	@Nonnull
	private static Round callChain(int size) {
		final var lines = List.of("class T {", "\tvoid m() {", "\t\tf(a)" + ".f(a)".repeat(size - 1) + ";", "\t}", "}");
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	@Nonnull
	private static List<String> commented(int size) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		for (var i = 0; i < size; ++i) {
			if (i % GROUP == 0)
				lines.add("\tclass G" + i + " {");
			lines.add("\t\tlong a" + i + " = 1; // " + "x".repeat(120));
			if (i % GROUP == GROUP - 1)
				lines.add("\t}");
		}
		lines.add("}");
		return lines;
	}

	/**
	 * A constant summing {@code size} copies of {@code term}, parsed once:
	 * {@code static final long X = term + … + term;}.
	 */
	@Nonnull
	private static Round constantSum(int size, @Nonnull String term) {
		final var lines = List.of(
				"class T {",
				"\tclass G {",
				"\t\tstatic final long X = " + (term + " + ").repeat(size - 1) + term + ";",
				"\t}",
				"}"
		);
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * The lines the constant of {@link #constantSum} breaks into: {@code first} of the terms on the
	 * first line, then {@code perLine} on each line after it.
	 */
	@Nonnull
	private static List<String> constantSumBroken(int size, @Nonnull String term, int first, int perLine) {
		final var expected = new ArrayList<String>();
		expected.add("\t\tstatic final long X = " + term + (" + " + term).repeat(first - 1));
		for (var remaining = size - first; remaining > 0; remaining -= perLine) {
			expected.add(
					"\t\t\t\t+ " + term + (" + " + term).repeat(Math.min(remaining, perLine) - 1)
							+ (remaining > perLine ? "" : ";")
			);
		}
		return expected;
	}

	/**
	 * A statement holding {@code size} calls, each the sole argument of the one before it, parsed
	 * once, since Checkstyle's own parse grows faster than linearly in the depth:
	 * {@code x = f(f(…f("'")…));}.
	 */
	@Nonnull
	private static Round deep(int size) {
		final var lines = List.of(
				"class T {",
				"\tvoid m() {",
				"\t\tx = " + "f(".repeat(size) + "\"'\"" + ")".repeat(size) + ";",
				"\t}",
				"}"
		);
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * A chain of {@code size} empty {@code else if}s before an {@code else} with a body, so none of them
	 * goes, parsed once. The last one's line, at index {@code 2 * size + 2}, carries a comment.
	 */
	@Nonnull
	private static Round emptyElseIfChain(int size) {
		final var lines = new ArrayList<>(List.of("class T {", "\tvoid m(boolean x) {", "\t\tif (x) {", "\t\t}"));
		for (var i = 0; i < size; ++i) {
			lines.add("\t\telse if (x) {" + (i == size - 1 ? " // why" : ""));
			lines.add("\t\t}");
		}
		lines.addAll(List.of("\t\telse", "\t\t\tuse(1);", "\t}", "}"));
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * Fields whose initializer is a call holding another, each argument too long to share a line
	 * with the others: both calls split where they stand, one argument per line, seven lines in all.
	 */
	@Nonnull
	private static List<String> nested(int size) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		for (var i = 0; i < size; ++i) {
			if (i % GROUP == 0)
				lines.add("\tclass G" + i + " {");
			lines.add(
					"\t\tObject a" + i + " = outer(inner(" + "x".repeat(60) + ", " + "y".repeat(60) + "), "
							+ "z".repeat(60) + ");"
			);
			if (i % GROUP == GROUP - 1)
				lines.add("\t}");
		}
		lines.add("}");
		return lines;
	}

	@Nonnull
	private static String nestedCalls(int size) {
		return "f(".repeat(size) + "x" + ")".repeat(size);
	}

	@Nonnull
	private static String nestedGroup(int size) {
		return "(value && ".repeat(size) + "b" + ")".repeat(size);
	}

	@Nonnull
	private static Round nestedGroups(int size) {
		final var lines = List.of(
				"class T {",
				"\tvoid m() {",
				"\t\tif (!" + nestedGroup(size) + ")",
				"\t\t\tuse();",
				"\t}",
				"}"
		);
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * A statement assigning the sum of {@code size} operands, parsed once, since Checkstyle's own parse
	 * grows faster than linearly in the depth of its left-nested tree: {@code x = value + … + value;}.
	 */
	@Nonnull
	private static Round operatorChain(int size) {
		final var lines =
				List.of("class T {", "\tvoid m() {", "\t\tx = value" + " + value".repeat(size - 1) + ";", "\t}", "}");
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	@Nonnull
	private static List<String> sums(int size) {
		final var lines = new ArrayList<String>();
		lines.add("class T {");
		for (var i = 0; i < size; ++i) {
			if (i % GROUP == 0)
				lines.add("\tclass G" + i + " {");
			lines.add(
					"\t\tlong a" + i + " = " + "x".repeat(60) + " + " + "y".repeat(60) + " + " + "z".repeat(60) + ";"
			);
			if (i % GROUP == GROUP - 1)
				lines.add("\t}");
		}
		lines.add("}");
		return lines;
	}

	/**
	 * A statement holding {@code size} calls whose sole argument is a ternary with a call in its
	 * {@code &&} condition, {@link #GROUP} to a list, parsed once:
	 * {@code use(h(f(a && g(b) ? c : d), …), …);}. Splitting one list takes work quadratic in its items.
	 */
	@Nonnull
	private static Round ternaryArguments(int size) {
		final var group = "h(" + String.join(", ", Collections.nCopies(GROUP, TERNARY_CALL)) + ")";
		final var groups = String.join(", ", Collections.nCopies(size / GROUP, group));
		final var lines = List.of("class T {", "\tvoid m() {", "\t\tuse(" + groups + ");", "\t}", "}");
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * A statement holding {@code size} calls, each with a ternary for its sole argument whose
	 * condition is the next call, parsed once: {@code x = f(f(…f(z ? a : b)… ? a : b) ? a : b);}.
	 */
	@Nonnull
	private static Round ternaryChain(int size) {
		final var calls = "f(".repeat(size) + "z ? a : b)" + " ? a : b)".repeat(size - 1);
		final var lines = List.of("class T {", "\tvoid m() {", "\t\tx = " + calls + ";", "\t}", "}");
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	/**
	 * A condition whose one group holds {@code size} operands, parsed once:
	 * {@code if (!(value && … && value))}.
	 */
	@Nonnull
	private static Round wideGroup(int size) {
		final var lines = List.of(
				"class T {",
				"\tvoid m() {",
				"\t\tif (!(value" + " && value".repeat(size - 1) + "))",
				"\t\t\tuse();",
				"\t}",
				"}"
		);
		return FixerAst.withAstUncached(lines, root -> Round.of(lines, root));
	}

	private static long workOfRewrap(@Nonnull Round round, int lineIndex, @Nonnull List<String> expected) {
		final var start = WorkCounter.count();
		final var rewrap = LongLineWrap.rewrap(round, lineIndex);
		final var work = WorkCounter.count() - start;
		assertEquals(expected, rewrap.replacement());
		return work;
	}

	private static long workOfRewrapAll(@Nonnull List<String> input, int expectedRewraps, int expectedLines) {
		final var lines = new ArrayList<>(input);
		final var start = WorkCounter.count();
		final var rewrapped = LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java");
		final var work = WorkCounter.count() - start;
		assertEquals(expectedRewraps, rewrapped);
		assertEquals(expectedLines, lines.size());
		return work;
	}

	@Scaling
	@Test
	public void testCommentMovesInLinearWork() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::commented,
				(size, input) -> workOfRewrapAll(input, size, 2 * size + 2 * size / GROUP + 2)
		);
	}

	@Scaling
	@Test
	public void testConstantSumOfCallsBreaksInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				size -> constantSum(size, "f(a + b)"),
				(size, round) -> workOfRewrap(round, 2, constantSumBroken(size, "f(a + b)", 8, 9))
		);
	}

	@Scaling
	@Test
	public void testConstantSumOfProductsBreaksInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				size -> constantSum(size, "a * b"),
				(size, round) -> workOfRewrap(round, 2, constantSumBroken(size, "a * b", 11, 13))
		);
	}

	@Scaling
	@Test
	public void testDeeplyNestedCallsSplitInLinearWork() throws Exception {
		assertScalesLinearly(
				DEEP_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::deep,
				(size, round) -> workOfRewrap(
						round,
						2,
						List.of(
								"\t\tx = f(f(",
								"\t\t\t\t" + "f(".repeat(size - 2) + "\"'\"" + ")".repeat(size - 2),
								"\t\t));"
						)
				)
		);
	}

	@Scaling
	@Test
	public void testEmptyElseIfChainCommentMovesInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::emptyElseIfChain,
				(size, round) -> workOfRewrap(round, 2 * size + 2, List.of("\t\t// why", "\t\telse if (x) {"))
		);
	}

	@Scaling
	@Test
	public void testLogicalChainInAGroupBreaksInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::wideGroup,
				(size, round) -> {
					final var expected = new ArrayList<String>();
					expected.add("\t\tif (!(value" + " && value".repeat(11));
					for (var remaining = size - 12; remaining > 0; remaining -= 11) {
						expected.add(
								"\t\t\t\t&& value" + " && value".repeat(Math.min(remaining, 11) - 1)
										+ (remaining > 11 ? "" : "))")
						);
					}
					return workOfRewrap(round, 2, expected);
				}
		);
	}

	@Scaling
	@Test
	public void testLongCallChainSplitsInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::callChain,
				(size, round) -> workOfRewrap(
						round, 2, List.of("\t\tf(a)" + ".f(a)".repeat(size - 2) + ".f(", "\t\t\t\ta", "\t\t);")
				)
		);
	}

	@Scaling
	@Test
	public void testNestedCallsAfterAGuardSplitInLinearWork() throws Exception {
		assertRuleBreaksInLinearWork(
				size -> "case Long n when first && second -> " + nestedCalls(size) + ";",
				size -> List.of(
						"\t\t\tcase Long n when first && second -> f(", "\t\t\t\t\t" + nestedCalls(size - 1), "\t\t\t);"
				)
		);
	}

	@Scaling
	@Test
	public void testNestedCallsInAGuardBreakInLinearWork() throws Exception {
		assertRuleBreaksInLinearWork(
				size -> "case Long n when first && " + nestedCalls(size) + " -> last;",
				size -> List.of("\t\t\tcase Long n when first", "\t\t\t\t\t&& " + nestedCalls(size) + " -> last;")
		);
	}

	@Scaling
	@Test
	public void testNestedCallSplitsInLinearWork() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::nested,
				(size, input) -> workOfRewrapAll(input, size, 7 * size + 2 * size / GROUP + 2)
		);
	}

	@Scaling
	@Test
	public void testNestedGroupsAfterAGuardBreakInLinearWork() throws Exception {
		assertRuleBreaksInLinearWork(
				size -> "case Long n when !(a && b) -> !" + nestedGroup(size) + ";",
				size -> List.of(
						"\t\t\tcase Long n when !(a && b) -> !(value", "\t\t\t\t\t&& " + nestedGroup(size - 1) + ");"
				)
		);
	}

	@Scaling
	@Test
	public void testNestedGuardGroupsBreakInLinearWork() throws Exception {
		assertRuleBreaksInLinearWork(
				size -> "case Long n when !" + nestedGroup(size) + " -> first;",
				size -> List.of(
						"\t\t\tcase Long n when !(value", "\t\t\t\t\t&& " + nestedGroup(size - 1) + ") -> first;"
				)
		);
	}

	@Scaling
	@Test
	public void testNestedLogicalGroupsBreakInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::nestedGroups,
				(size, round) -> workOfRewrap(
						round, 2, List.of("\t\tif (!(value", "\t\t\t\t&& " + nestedGroup(size - 1) + "))")
				)
		);
	}

	@Scaling
	@Test
	public void testOperatorBreaksInLinearWork() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::sums,
				(size, input) -> workOfRewrapAll(input, size, 3 * size + 2 * size / GROUP + 2)
		);
	}

	@Scaling
	@Test
	public void testOperatorChainBreaksInLinearWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::operatorChain,
				(size, round) -> {
					final var expected = new ArrayList<String>();
					expected.add("\t\tx = value" + " + value".repeat(12));
					for (var remaining = size - 13; remaining > 0; remaining -= 13) {
						expected.add(
								"\t\t\t\t+ value" + " + value".repeat(Math.min(remaining, 13) - 1)
										+ (remaining > 13 ? "" : ";")
						);
					}
					return workOfRewrap(round, 2, expected);
				}
		);
	}

	@Scaling
	@Test
	public void testOperatorChainInAGuardBreaksInLinearWork() throws Exception {
		assertRuleBreaksInLinearWork(
				size -> "case Long n when value" + " && value".repeat(size - 1) + " -> first;",
				size -> {
					final var expected = new ArrayList<String>();
					expected.add("\t\t\tcase Long n when value" + " && value".repeat(9));
					var remaining = size - 10;
					while (remaining > 10) {
						// eleven leave no room for the arrow and the body
						final var operands = remaining == 11 ? 10 : 11;
						expected.add("\t\t\t\t\t&& value" + " && value".repeat(operands - 1));
						remaining -= operands;
					}
					expected.add("\t\t\t\t\t&& value" + " && value".repeat(remaining - 1) + " -> first;");
					return expected;
				}
		);
	}

	@Scaling
	@Test
	public void testTernaryArgumentsSplitInLinearWork() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::ternaryArguments,
				(size, round) -> {
					final var group = String.join(", ", Collections.nCopies(GROUP, TERNARY_CALL));
					final var expected = new ArrayList<String>();
					expected.add("\t\tuse(");
					for (var i = 1; i <= size / GROUP; ++i)
						expected.add("\t\t\t\th(" + group + ")" + (i < size / GROUP ? "," : ""));
					expected.add("\t\t);");
					return workOfRewrap(round, 2, expected);
				}
		);
	}

	/**
	 * Each call's exclusion check walks up to the statement, so the bound is quadratic: the work over
	 * the depth is held to growing linearly.
	 */
	@Scaling
	@Test
	public void testTernaryConditionChainWrapsInQuadraticWork() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::ternaryChain,
				(size, round) -> workOfRewrap(
						round,
						2,
						List.of(
								"\t\tx = " + "f(".repeat(size) + "z",
								"\t\t\t\t? a",
								"\t\t\t\t: b",
								"\t\t)" + " ? a : b)".repeat(size - 1) + ";"
						)
				) / size
		);
	}
}