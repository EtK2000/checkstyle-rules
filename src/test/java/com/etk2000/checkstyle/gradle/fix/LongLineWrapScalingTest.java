package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.gradle.fix.LongLineWrap.Round;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.api.parallel.Isolated;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

/**
 * The fields come in nested classes of {@link #GROUP}, since Checkstyle's own parse grows
 * quadratically in one long list of members.
 */
@Isolated
public class LongLineWrapScalingTest {
	private static final int DEPTH_LARGEST = 512, DEPTH_SMALLEST = 32, GROUP = 32, LARGEST = 2048, SMALLEST = 128;
	/** ScalingAssertions stops after a minute, but only between runs. */
	private static final long SCALING_TIMEOUT_SECONDS = 120;
	private static final String TERNARY_CALL = "f(a && g(b) ? c : d)";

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

	/**
	 * A condition of {@code size} parenthesized groups, each the last operand of the one around it,
	 * parsed once: {@code if (!(value && (value && … (value && b)…)))}.
	 */
	@Nonnull
	private static Round nestedGroups(int size) {
		final var lines = List.of(
				"class T {",
				"\tvoid m() {",
				"\t\tif (!" + "(value && ".repeat(size) + "b" + ")".repeat(size) + ")",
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
	 * {@code use(h(f(a && g(b) ? c : d), …), …);}. Splitting one list takes time quadratic in its items.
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

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testCommentMovesInLinearTime() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::commented,
				(size, input) -> {
					final var lines = new ArrayList<>(input);
					final var start = System.nanoTime();
					final var rewrapped = LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java");
					final var elapsed = System.nanoTime() - start;
					assertEquals(size, rewrapped);
					assertEquals(2 * size + 2 * size / GROUP + 2, lines.size());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testConstantSumOfCallsBreaksInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				size -> constantSum(size, "f(a + b)"),
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(constantSumBroken(size, "f(a + b)", 8, 9), rewrap.replacement());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testConstantSumOfProductsBreaksInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				size -> constantSum(size, "a * b"),
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(constantSumBroken(size, "a * b", 11, 13), rewrap.replacement());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testDeeplyNestedCallsSplitInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::deep,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(
							List.of(
									"\t\tx = f(f(",
									"\t\t\t\t" + "f(".repeat(size - 2) + "\"'\"" + ")".repeat(size - 2),
									"\t\t));"
							),
							rewrap.replacement()
					);
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testEmptyElseIfChainCommentMovesInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::emptyElseIfChain,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2 * size + 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(List.of("\t\t// why", "\t\telse if (x) {"), rewrap.replacement());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testLogicalChainInAGroupBreaksInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::wideGroup,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					final var expected = new ArrayList<String>();
					expected.add("\t\tif (!(value" + " && value".repeat(11));
					for (var remaining = size - 12; remaining > 0; remaining -= 11) {
						expected.add(
								"\t\t\t\t&& value" + " && value".repeat(Math.min(remaining, 11) - 1)
										+ (remaining > 11 ? "" : "))")
						);
					}
					assertEquals(expected, rewrap.replacement());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testLongCallChainSplitsInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::callChain,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(
							List.of("\t\tf(a)" + ".f(a)".repeat(size - 2) + ".f(", "\t\t\t\ta", "\t\t);"),
							rewrap.replacement()
					);
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testNestedCallSplitsInLinearTime() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::nested,
				(size, input) -> {
					final var lines = new ArrayList<>(input);
					final var start = System.nanoTime();
					final var rewrapped = LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java");
					final var elapsed = System.nanoTime() - start;
					assertEquals(size, rewrapped);
					assertEquals(7 * size + 2 * size / GROUP + 2, lines.size());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testNestedLogicalGroupsBreakInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::nestedGroups,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(
							List.of(
									"\t\tif (!(value",
									"\t\t\t\t&& " + "(value && ".repeat(size - 1) + "b" + ")".repeat(size) + ")"
							),
							rewrap.replacement()
					);
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testOperatorBreaksInLinearTime() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::sums,
				(size, input) -> {
					final var lines = new ArrayList<>(input);
					final var start = System.nanoTime();
					final var rewrapped = LongLineWrap.rewrapAll(lines, Set.of(), line -> false, "T.java");
					final var elapsed = System.nanoTime() - start;
					assertEquals(size, rewrapped);
					assertEquals(3 * size + 2 * size / GROUP + 2, lines.size());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testOperatorChainBreaksInLinearTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::operatorChain,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					final var expected = new ArrayList<String>();
					expected.add("\t\tx = value" + " + value".repeat(12));
					for (var remaining = size - 13; remaining > 0; remaining -= 13) {
						expected.add(
								"\t\t\t\t+ value" + " + value".repeat(Math.min(remaining, 13) - 1)
										+ (remaining > 13 ? "" : ";")
						);
					}
					assertEquals(expected, rewrap.replacement());
					return elapsed;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testTernaryArgumentsSplitInLinearTime() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				LongLineWrapScalingTest::ternaryArguments,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					final var group = String.join(", ", Collections.nCopies(GROUP, TERNARY_CALL));
					final var expected = new ArrayList<String>();
					expected.add("\t\tuse(");
					for (var i = 1; i <= size / GROUP; ++i)
						expected.add("\t\t\t\th(" + group + ")" + (i < size / GROUP ? "," : ""));
					expected.add("\t\t);");
					assertEquals(expected, rewrap.replacement());
					return elapsed;
				}
		);
	}

	/**
	 * Each call's exclusion check walks up to the statement, so the bound is quadratic: the time over
	 * the depth is held to growing linearly.
	 */
	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testTernaryConditionChainWrapsInQuadraticTime() throws Exception {
		assertScalesLinearly(
				DEPTH_SMALLEST,
				DEPTH_LARGEST,
				LongLineWrapScalingTest::ternaryChain,
				(size, round) -> {
					final var start = System.nanoTime();
					final var rewrap = LongLineWrap.rewrap(round, 2);
					final var elapsed = System.nanoTime() - start;
					assertEquals(
							List.of(
									"\t\tx = " + "f(".repeat(size) + "z",
									"\t\t\t\t? a",
									"\t\t\t\t: b",
									"\t\t)" + " ? a : b)".repeat(size - 1) + ";"
							),
							rewrap.replacement()
					);
					return elapsed / size;
				}
		);
	}
}