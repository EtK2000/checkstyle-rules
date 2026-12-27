package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiRule;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.work.WorkCounter;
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

/** Only the runtime gate of the collection rules is counted. */
public class PreferSpecificApiCheckScalingTest {
	private static final int LARGEST = 2000, SMALLEST = 250;

	/** The {@code singletonList} calls of the method holding {@code statements}, parsed uncounted. */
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

	private static long workOfTheGate(int size, @Nonnull List<DetailAST> calls) {
		assertEquals(size, calls.size());
		ProvenTypes.clearForRoot();
		final var start = WorkCounter.count();
		for (var call : calls)
			assertTrue(CollectionRewriteSafety.preservesBehavior(ApiRule.COLLECTIONS_FACTORY, call, Set.of()));
		final var work = WorkCounter.count() - start;
		ProvenTypes.clearForRoot();
		return work;
	}

	@Scaling
	@Test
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
				PreferSpecificApiCheckScalingTest::workOfTheGate
		);
	}
}