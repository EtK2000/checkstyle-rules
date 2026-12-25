package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * The check visits a file whose non-String operands each read the end of a {@code var} copy chain
 * in time linear in the operands. Each operand sits in a method of its own: a name read far below
 * its declaration in one block is found by walking back over the statements between them, which
 * this test does not measure.
 */
@Isolated
public class JitInefficiencyCheckScalingTest {
	private static final int CHAIN_LINKS = 8, LARGEST = 2048, SMALLEST = 256;
	/** ScalingAssertions stops after a minute, but only between runs. */
	private static final long SCALING_TIMEOUT_SECONDS = 120;

	/**
	 * {@code operands} methods whose {@code int} parameter is copied through {@link #CHAIN_LINKS}
	 * {@code var} locals, then added to as {@code a = a + 1} and as {@code a += 1}. Paired with the
	 * nodes the check visits, in visiting order.
	 */
	@Nonnull
	private static Entry<DetailAST, List<DetailAST>> operandsReadingAChain(int operands) throws Exception {
		final var last = "a" + CHAIN_LINKS;
		final var source = new StringBuilder("class P {\n");
		for (var method = 0; method < operands; ++method) {
			source.append("void m").append(method).append("(int a0) {\n");
			for (var i = 1; i <= CHAIN_LINKS; ++i)
				source.append("var a").append(i).append(" = a").append(i - 1).append(";\n");
			source.append(last).append(" = ").append(last).append(" + 1;\n").append(last).append(" += 1;\n}\n");
		}
		source.append("}\n");
		final var root = JavaParser.parseFileText(
				new FileText(new File("P.java"), List.of(source.toString().split("\n"))), Options.WITHOUT_COMMENTS
		);
		return Map.entry(root, visited(root, new JitInefficiencyCheck().getDefaultTokens()));
	}

	/** The nodes of {@code root} whose type is one of {@code tokens}, in document order. */
	@Nonnull
	private static List<DetailAST> visited(@Nonnull DetailAST root, @Nonnull int[] tokens) {
		final var types = Arrays.stream(tokens).boxed().collect(Collectors.toSet());
		final var nodes = new ArrayList<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(root);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			if (types.contains(node.getType()))
				nodes.add(node);
			if (node.getNextSibling() != null)
				pending.push(node.getNextSibling());
			if (node.getFirstChild() != null)
				pending.push(node.getFirstChild());
		}
		return nodes;
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testOperandsReadingACopyChainScaleLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				JitInefficiencyCheckScalingTest::operandsReadingAChain,
				(size, input) -> {
					final var check = new JitInefficiencyCheck();
					final var start = System.nanoTime();
					check.beginTree(input.getKey());
					for (var node : input.getValue())
						check.visitToken(node);
					check.finishTree(input.getKey());
					return System.nanoTime() - start;
				}
		);
	}
}