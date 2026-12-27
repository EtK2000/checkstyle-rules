package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.ProvenTypes;
import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.FutureTask;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

public class AstResolveScalingTest {
	/** How {@link #parenthesizedChain} nests its operands. */
	private enum ChainShape {
		LEFT_NESTED_AND,
		RIGHT_NESTED_AND,
		RIGHT_NESTED_OR
	}

	private static final int CHAIN_LARGEST = 256, CHAIN_SMALLEST = 16, DEADLINE_LINKS = 4096, LARGEST = 4096, LOOP_LARGEST = 2048,
			LOOP_SMALLEST = 256, SMALLEST = 512;
	/** The parser recurses once per level of nesting, which a thread's default stack holds only to about 512 loops. */
	private static final long PARSE_STACK_BYTES = 128L * 1024 * 1024;

	@Nonnull
	private static DetailAST argumentOf(@Nonnull DetailAST call) {
		return requireNonNull(call.findFirstToken(TokenTypes.ELIST).getFirstChild().getFirstChild());
	}

	/** A method whose parameter {@code a0} is a {@code List}, then {@code links} locals each a {@code var} copy of the one before. */
	@Nonnull
	private static DetailAST chain(int links) throws Exception {
		final var source = new StringBuilder("class P {\nvoid m(java.util.List<String> a0) {\n");
		for (var i = 1; i <= links; ++i)
			source.append("var a").append(i).append(" = a").append(i - 1).append(";\n");
		source.append("probe(a").append(links).append(");\n}\nstatic void probe(Object o) {}\n}\n");
		return parse(source.toString());
	}

	/** A method whose early return introduces the pattern {@code s}, then {@code reads} statements each passing it on. */
	@Nonnull
	private static DetailAST earlyReturnThenReads(int reads) throws Exception {
		return parse(
				"class P {\nvoid m(Object o) {\nif (!(o instanceof String s))\nreturn;\n" + "z(s);\n".repeat(reads)
						+ "}\nstatic void z(Object o) {}\n}\n"
		);
	}

	/** The name the last call in {@code root}, by line, passes. */
	@Nonnull
	private static DetailAST lastRead(@Nonnull DetailAST root) {
		return argumentOf(methodCalls(root).stream().max(Comparator.comparingInt(DetailAST::getLineNo)).orElseThrow());
	}

	@Nonnull
	private static List<DetailAST> methodCalls(@Nonnull DetailAST root) {
		final var calls = new ArrayList<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(root);
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			if (node.getType() == TokenTypes.METHOD_CALL)
				calls.add(node);
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				pending.push(child);
		}
		return calls;
	}

	/** A class declaring {@code String outer()}, then {@code depth} classes nested in it, the innermost making a call. */
	@Nonnull
	private static DetailAST nestedClasses(int depth) throws Exception {
		return parse(
				"class P {\nString outer() {\nreturn null;\n}\n" + "class C {\n".repeat(depth)
						+ "void m(Object o) {\nz(o);\n}\n" + "}\n".repeat(depth + 1)
		);
	}

	/** A method whose pattern binds {@code s} for one call, then {@code depth} nested {@code while} loops, the innermost reading it. */
	@Nonnull
	private static DetailAST nestedLoops(int depth) throws Exception {
		final var source = "class P {\nvoid m(Object o, boolean flag) {\nif (o instanceof String s)\nz(s);\n"
				+ "while (flag) {\n".repeat(depth) + "z(s);\n"
				+ "}\n".repeat(depth) + "}\nstatic void z(Object o) {}\n}\n";
		final var parsed = new FutureTask<>(() -> parse(source));
		new Thread(null, parsed, "parse", PARSE_STACK_BYTES).start();
		return parsed.get();
	}

	/**
	 * A method whose pattern binds {@code s} for one call, then an {@code if} on a chain of {@code operands}
	 * parenthesized operands, reading {@code s} in the then-branch of an {@code &&} chain and after the
	 * {@code return} of an {@code ||} one.
	 */
	@Nonnull
	private static DetailAST parenthesizedChain(@Nonnull ChainShape shape, int operands) throws Exception {
		var condition = shape == ChainShape.LEFT_NESTED_AND ? "(a)" : "a";
		for (var i = 1; i < operands; ++i) {
			condition = switch (shape) {
				case LEFT_NESTED_AND -> "(" + condition + ") && (a)";
				case RIGHT_NESTED_AND -> "a && (" + condition + ")";
				case RIGHT_NESTED_OR -> "a || (" + condition + ")";
			};
		}
		final var guarded = shape == ChainShape.RIGHT_NESTED_OR ? "return;\nz(s);\n" : "z(s);\n";
		return parse(
				"class P {\nvoid m(Object o, boolean a) {\nif (o instanceof String s)\nz(s);\nif (" + condition + ")\n"
						+ guarded + "}\nstatic void z(Object o) {}\n}\n"
		);
	}

	@Nonnull
	private static DetailAST parse(@Nonnull String source) throws Exception {
		return JavaParser.parseFileText(
				new FileText(new File("P.java"), List.of(source.split("\n"))), Options.WITHOUT_COMMENTS
		);
	}

	/** A method whose pattern binds {@code s} for one call, followed by {@code calls} more calls. */
	@Nonnull
	private static DetailAST patternThenCalls(int calls) throws Exception {
		return parse(
				"class P {\nvoid m(Object o) {\nif (o instanceof String s)\nz(s);\n" + "z(o);\n".repeat(calls)
						+ "}\nstatic void z(Object o) {}\n}\n"
		);
	}

	/**
	 * A method whose parameter {@code v0} is a {@code String}, then {@code links} locals each a
	 * {@code var} choosing the one before on both sides of a ternary.
	 */
	@Nonnull
	private static DetailAST ternaryChain(int links) throws Exception {
		final var source = new StringBuilder("class P {\nvoid m(String v0, boolean c) {\n");
		for (var i = 1; i <= links; ++i) {
			source.append("var v").append(i).append(
					" = c ? v"
			).append(i - 1).append(" : v").append(i - 1).append(";\n");
		}
		source.append("probe(v").append(links).append(");\n}\nstatic void probe(Object o) {}\n}\n");
		return parse(source.toString());
	}

	private static long workToFindNoPattern(int size, @Nonnull DetailAST read) {
		ProvenTypes.clearForRoot();
		final var start = WorkCounter.count();
		final var pattern = AstResolve.patternVariableInScope(read, "s");
		final var work = WorkCounter.count() - start;
		assertNull(pattern);
		return work;
	}

	@CsvSource({"outer, String", "missing, "})
	@ParameterizedTest
	@Scaling
	public void testMethodReturnTypeFromTheInnermostOfNestedClassesScalesLinearly(
			@Nonnull String method, @Nullable String expected
	) throws Exception {
		assertScalesLinearly(
				CHAIN_SMALLEST,
				CHAIN_LARGEST,
				size -> lastRead(nestedClasses(size)),
				(size, last) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var type = AstResolve.resolveSameFileMethodReturnType(last, method, 0);
					final var work = WorkCounter.count() - start;
					assertEquals(expected, type);
					return work;
				}
		);
	}

	@Scaling
	@Test
	public void testPatternVariableInScopeAtEveryReadOfABlockScalesLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> methodCalls(earlyReturnThenReads(size)).stream().map(
						AstResolveScalingTest::argumentOf
				).toList(),
				(size, reads) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					var inScope = 0;
					for (var read : reads) {
						if (AstResolve.patternVariableInScope(read, "s") != null)
							++inScope;
					}
					final var work = WorkCounter.count() - start;
					assertEquals(size, inScope);
					return work;
				}
		);
	}

	@Scaling
	@Test
	public void testPatternVariableInScopeAtTheInnermostOfNestedLoopsScalesLinearly() throws Exception {
		assertScalesLinearly(
				LOOP_SMALLEST,
				LOOP_LARGEST,
				size -> lastRead(nestedLoops(size)),
				AstResolveScalingTest::workToFindNoPattern
		);
	}

	@EnumSource(ChainShape.class)
	@ParameterizedTest
	@Scaling
	public void testPatternVariableInScopePastAParenthesizedChainScalesLinearly(
			@Nonnull ChainShape shape
	) throws Exception {
		assertScalesLinearly(
				CHAIN_SMALLEST,
				CHAIN_LARGEST,
				size -> lastRead(parenthesizedChain(shape, size)),
				AstResolveScalingTest::workToFindNoPattern
		);
	}

	@Scaling
	@Test
	public void testPatternVariableIsBoundAtEveryCallScalesLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> methodCalls(patternThenCalls(size)),
				(size, calls) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					var bound = 0;
					for (var call : calls) {
						if (AstResolve.patternVariableIsBound(call, "s"))
							++bound;
					}
					final var work = WorkCounter.count() - start;
					assertEquals(size + 1, bound);
					return work;
				}
		);
	}

	/**
	 * Each link is two reads deep (the name, then the ternary initializing it), so 127 links stay
	 * under the depth cap and 128 reach it; 4096 overflowed the stack before there was a cap.
	 */
	@CsvSource({"127, String", "128, ", "4096, "})
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testTernaryChainResolvesUpToTheDepthCap(int links, @Nullable String expected) throws Exception {
		assertEquals(expected, AstResolve.expressionTypeName(lastRead(ternaryChain(links)), null, Set.of()));
	}

	@Scaling
	@Test
	public void testUndeclaredTypeFromTheInnermostOfNestedClassesScalesLinearly() throws Exception {
		assertScalesLinearly(
				CHAIN_SMALLEST,
				CHAIN_LARGEST,
				size -> lastRead(nestedClasses(size)),
				(size, last) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var body = AstResolve.sameFileTypeBody(last, "Thread");
					final var work = WorkCounter.count() - start;
					assertNull(body);
					return work;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testVarAliasChainOnADeepChainFinishes() throws Exception {
		final var last = lastRead(chain(DEADLINE_LINKS));
		assertEquals("java.util.List", AstResolve.resolveVariableType(last, last.getText()));
	}

	@Scaling
	@Test
	public void testVarAliasChainScalesLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> lastRead(chain(size)),
				(size, last) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var type = AstResolve.resolveVariableType(last, last.getText());
					final var work = WorkCounter.count() - start;
					assertEquals("java.util.List", type);
					return work;
				}
		);
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testVariableTypeSiteOnADeepChainFinishes() throws Exception {
		final var last = lastRead(chain(DEADLINE_LINKS));
		assertEquals(
				TokenTypes.PARAMETER_DEF, requireNonNull(AstResolve.variableTypeSite(last, last.getText())).getType()
		);
	}

	@Scaling
	@Test
	public void testVariableTypeSiteScalesLinearly() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> lastRead(chain(size)),
				(size, last) -> {
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var site = AstResolve.variableTypeSite(last, last.getText());
					final var work = WorkCounter.count() - start;
					assertEquals(TokenTypes.PARAMETER_DEF, requireNonNull(site).getType());
					return work;
				}
		);
	}
}