package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiRule;
import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * Only the runtime gate of the collection rules is timed: Checkstyle's parser adds each statement of a
 * block by walking the ones before it, which no check can change. Many reads of one local declared
 * far above them are not measured: the resolver finds each read's declaration by walking back over
 * the statements between them.
 */
@Isolated
public class PreferSpecificApiCheckScalingTest {
	private static final int LARGEST = 2000, SMALLEST = 250;
	/** ScalingAssertions stops after a minute, but only between runs. */
	private static final long SCALING_TIMEOUT_SECONDS = 120;

	/** The {@code singletonList} calls of the method holding {@code statements}, parsed untimed. */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> callsIn(@Nonnull StringBuilder statements) throws Exception {
		final var source = "import java.util.Collections;\n\nclass P {\n\tint m() {\n\t\tvar total = 0;\n" + statements
				+ "\t\treturn total;\n\t}\n}";
		final var root = JavaParser.parseFileText(
				new FileText(new File("P.java"), List.of(source.split("\n"))), Options.WITHOUT_COMMENTS
		);
		return AstQuery.collectMatching(
				root,
				node -> node.getType() == TokenTypes.METHOD_CALL && "singletonList".equals(AstQuery.getMethodName(node))
		);
	}

	private static long timeTheGate(int size, @Nonnull List<DetailAST> calls) {
		assertEquals(size, calls.size());
		final var start = System.nanoTime();
		ProvenTypes.clearForRoot();
		for (var call : calls)
			assertTrue(CollectionRewriteSafety.preservesBehavior(ApiRule.COLLECTIONS_FACTORY, call, Set.of()));
		final var nanos = System.nanoTime() - start;
		ProvenTypes.clearForRoot();
		return nanos;
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void localsEachReadOnceScaleLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> {
					final var statements = new StringBuilder();
					for (var i = 0; i < size; ++i) {
						statements.append("\t\tfinal var v").append(i).append(" = Collections.singletonList(\"x\");\n");
						statements.append("\t\ttotal += v").append(i).append(".size();\n");
					}
					return callsIn(statements);
				},
				PreferSpecificApiCheckScalingTest::timeTheGate
		);
	}
}