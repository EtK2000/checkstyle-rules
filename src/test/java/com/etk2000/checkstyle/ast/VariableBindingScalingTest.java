package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSource;
import static com.etk2000.checkstyle.ast.AstTestSupport.probeArguments;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.ProvenTypes;
import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.BiFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class VariableBindingScalingTest {
	private static final int LARGEST = 1024, SMALLEST = 128, UNBOUND = 0;
	/** Four lines, so a body starts on line 5. */
	private static final String PRELUDE = """
			class P {
			static void probe(Object o) {}
			static void z() {}
			static void run(Runnable r) {}
			""";

	/**
	 * Asserts that asking {@code lookup} for the name each {@code probe} call of {@code body} passes takes
	 * linear work and answers {@code expected} for the size and the call's index in source order.
	 */
	private static <T> void assertLookupsScaleLinearly(
			boolean reversed,
			@Nonnull IntFunction<String> body,
			@Nonnull BiFunction<DetailAST, String, T> lookup,
			@Nonnull BiFunction<Integer, Integer, T> expected
	) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> {
					final var reads = probeArguments(parseSource(PRELUDE + body.apply(size) + "\n}\n"));
					if (reversed)
						Collections.reverse(reads);
					return reads;
				},
				(size, reads) -> {
					ProvenTypes.clearForRoot();
					final var answers = new Object[size];
					final var start = WorkCounter.count();
					for (var i = 0; i < size; ++i)
						answers[i] = lookup.apply(reads.get(i), reads.get(i).getText());
					final var work = WorkCounter.count() - start;
					assertEquals(size, reads.size());
					assertEquals(
							IntStream.range(0, size)
									.mapToObj(i -> expected.apply(size, reversed ? size - 1 - i : i)).toList(),
							Arrays.asList(answers)
					);
					return work;
				}
		);
	}

	@CheckReturnValue
	@Nonnull
	private static String each(int n, @Nonnull IntFunction<String> text) {
		return IntStream.range(0, n).mapToObj(text).collect(Collectors.joining());
	}

	@CheckReturnValue
	private static int lineOfDeclarator(@Nonnull DetailAST from, @Nonnull String name) {
		final var declarator = AstResolve.variableDeclarator(from, name);
		return declarator == null ? UNBOUND : declarator.findFirstToken(TokenTypes.IDENT).getLineNo();
	}

	@CheckReturnValue
	private static int lineOfTypeSite(@Nonnull DetailAST from, @Nonnull String name) {
		final var site = AstResolve.variableTypeSite(from, name);
		return site == null ? UNBOUND : site.findFirstToken(TokenTypes.IDENT).getLineNo();
	}

	@CheckReturnValue
	@Nonnull
	private static BiFunction<DetailAST, String, Object> lookup(@Nonnull BiFunction<DetailAST, String, Object> lookup) {
		return lookup;
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lookupProvider() {
		return Stream.of(
				Arguments.of("resolveVariableType", lookup(AstResolve::resolveVariableType), "Class", null),
				Arguments.of("variableIsBound", lookup(AstResolve::variableIsBound), true, false),
				Arguments.of("variableIsDeclaredInScope", lookup(AstResolve::variableIsDeclaredInScope), true, false),
				Arguments.of(
						"variableTypeArgumentName",
						lookup((from, name) -> AstResolve.variableTypeArgumentName(from, name, 0)),
						"String",
						null
				),
				Arguments.of("variableTypeSite", lookup(VariableBindingScalingTest::lineOfTypeSite), 6, UNBOUND)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static String reads(int n) {
		return "probe(x);\n".repeat(n);
	}

	@CheckReturnValue
	@Nonnull
	private static Arguments shape(
			@Nonnull String description, @Nonnull IntFunction<String> body, @Nonnull IntBinaryOperator line
	) {
		return Arguments.of(description, false, body, line);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> shapeProvider() {
		final IntFunction<String> nowhere = n -> "void m() {\n" + reads(n) + "}";
		final IntFunction<String> firstInTheBlock = n -> "void m() {\nObject x = null;\n" + reads(n) + "}";
		return Stream.of(
				shape("nowhere", nowhere, (n, i) -> UNBOUND),
				Arguments.of("nowhere, last read first", true, nowhere, (IntBinaryOperator) (n, i) -> UNBOUND),
				shape("first in the block", firstInTheBlock, (n, i) -> 6),
				Arguments.of(
						"first in the block, last read first",
						true,
						firstInTheBlock,
						(IntBinaryOperator) (n, i) -> 6
				),
				shape("parameter", n -> "void m(Object x) {\n" + reads(n) + "}", (n, i) -> 5),
				shape("field", n -> "Object x;\nvoid m() {\n" + reads(n) + "}", (n, i) -> 5),
				shape(
						"last of n fields",
						n -> each(n, i -> "Object f" + i + ";\n") + "void m() {\n"
								+ ("probe(f" + (n - 1) + ");\n").repeat(n) + "}",
						(n, i) -> 4 + n
				),
				shape(
						"each of n fields",
						n -> each(n, i -> "Object f" + i + ";\n") + "void m() {\n"
								+ each(n, i -> "probe(f" + i + ");\n") + "}",
						(n, i) -> 5 + i
				),
				shape(
						"each of n enum constants",
						n -> "enum E {\n" + each(n, i -> "C" + i + ",\n") + ";\nvoid m() {\n"
								+ each(n, i -> "probe(C" + i + ");\n") + "}\n}",
						(n, i) -> 6 + i
				),
				shape(
						"each of n record components",
						n -> "record R(\n" + each(n, i -> "Object c" + i + (i < n - 1 ? ",\n" : "\n"))
								+ ") {\nvoid m() {\n" + each(n, i -> "probe(c" + i + ");\n") + "}\n}",
						(n, i) -> 6 + i
				),
				shape(
						"inherited field",
						n -> "static class Base {\nObject x;\n}\nstatic class Sub extends Base {\nvoid m() {\n"
								+ reads(n) + "}\n}",
						(n, i) -> 6
				),
				shape(
						"last of n inherited fields",
						n -> "static class Base {\n" + each(n, i -> "Object f" + i + ";\n")
								+ "}\nstatic class Sub extends Base {\nvoid m() {\n"
								+ ("probe(f" + (n - 1) + ");\n").repeat(n) + "}\n}",
						(n, i) -> 5 + n
				),
				shape(
						"only in an unrelated method",
						n -> "void other() {\nObject x = null;\n}\nvoid m() {\n" + reads(n) + "}",
						(n, i) -> UNBOUND
				),
				shape(
						"outer local of n nested blocks",
						n -> "void m() {\nObject x = null;\n" + "{\nprobe(x);\n}\n".repeat(n) + "}",
						(n, i) -> 6
				),
				shape(
						"outer local of n lambdas",
						n -> "void m() {\nObject x = null;\n" + "run(() -> probe(x));\n".repeat(n) + "}",
						(n, i) -> 6
				),
				shape(
						"outer local of a long block after n statements",
						n -> "void m() {\nObject x = null;\n" + "z();\n".repeat(n) + "{\n" + reads(n) + "}\n}",
						(n, i) -> 6
				),
				shape(
						"first of n case groups",
						n -> "void m(int k) {\nswitch (k) {\ncase 0:\nObject x = null;\nbreak;\n"
								+ each(n, i -> "case " + (i + 1) + ":\nx = null;\nprobe(x);\nbreak;\n") + "}\n}",
						(n, i) -> 8
				),
				shape(
						"none of n case groups",
						n -> "void m(int k) {\nswitch (k) {\n"
								+ each(n, i -> "case " + i + ":\nprobe(x);\nbreak;\n") + "}\n}",
						(n, i) -> UNBOUND
				),
				shape(
						"last of n statements in the first case group",
						n -> "void m(int k) {\nswitch (k) {\ncase 0:\n" + "z();\n".repeat(n)
								+ "Object x = null;\nbreak;\n"
								+ each(n, i -> "case " + (i + 1) + ":\nx = null;\nprobe(x);\nbreak;\n") + "}\n}",
						(n, i) -> 8 + n
				),
				shape(
						"n locals, each read at the end",
						n -> "void m() {\n" + each(n, i -> "Object v" + i + " = null;\n")
								+ each(n, i -> "probe(v" + i + ");\n") + "}",
						(n, i) -> 6 + i
				),
				shape(
						"n names declared nowhere",
						n -> "void m() {\n" + each(n, i -> "probe(u" + i + ");\n") + "}",
						(n, i) -> UNBOUND
				),
				shape(
						"nowhere, from n methods",
						n -> each(n, i -> "void m" + i + "() {\nprobe(x);\n}\n"),
						(n, i) -> UNBOUND
				),
				shape(
						"field below n methods",
						n -> each(n, i -> "void m" + i + "() {\nprobe(x);\n}\n") + "Object x;",
						(n, i) -> 5 + 3 * n
				),
				shape(
						"field, after n blocks declaring the name",
						n -> "Object x;\nvoid m() {\n" + "{\nObject x = null;\n}\n".repeat(n) + reads(n) + "}",
						(n, i) -> 5
				),
				shape(
						"n blocks each declaring and reading it",
						n -> "void m() {\n" + "{\nObject x = null;\nprobe(x);\n}\n".repeat(n) + "}",
						(n, i) -> 7 + 4 * i
				),
				shape(
						"nowhere, from n methods under a supertype outside the file",
						n -> "static class Sub extends Thread {\n"
								+ each(n, i -> "void m" + i + "() {\nprobe(x);\n}\n") + "}",
						(n, i) -> UNBOUND
				),
				shape(
						"field of a local class, from n anonymous classes in one block",
						n -> "void m() {\nclass Base {\nObject x;\n}\n{\n"
								+ "new Base() {\nvoid g() {\nprobe(x);\n}\n};\n".repeat(n) + "}\n}",
						(n, i) -> 7
				),
				shape(
						"outer local of n anonymous classes, in a class inheriting n fields",
						n -> "static class Base {\n" + each(n, i -> "Object f" + i + ";\n")
								+ "}\nstatic class Sub extends Base {\nvoid m() {\nObject x = null;\n"
								+ "new Thread() {\nvoid g() {\nprobe(x);\n}\n};\n".repeat(n) + "}\n}",
						(n, i) -> 9 + n
				),
				shape(
						"outer local of n anonymous classes",
						n -> "void m() {\nObject x = null;\n"
								+ "new Thread() {\nvoid g() {\nprobe(x);\n}\n};\n".repeat(n) + "}",
						(n, i) -> 6
				)
		);
	}

	@MethodSource("lookupProvider")
	@ParameterizedTest(name = "{0}")
	@Scaling
	public void testEachLookupAtEveryReadScalesLinearly(
			@Nonnull String description,
			@Nonnull BiFunction<DetailAST, String, Object> lookup,
			@Nonnull Object bound,
			@Nullable Object unbound
	) throws Exception {
		assertLookupsScaleLinearly(
				false, n -> "void m() {\nClass<String> x = null;\n" + reads(n) + "}", lookup, (n, i) -> bound
		);
		assertLookupsScaleLinearly(false, n -> "void m() {\n" + reads(n) + "}", lookup, (n, i) -> unbound);
	}

	@ParameterizedTest
	@Scaling
	@ValueSource(booleans = {false, true})
	public void testVarCopiesOfOneLocalScaleLinearly(boolean site) throws Exception {
		assertLookupsScaleLinearly(
				false,
				n -> "void m() {\nObject x = null;\n" + each(n, i -> "var c" + i + " = x;\n")
						+ each(n, i -> "probe(c" + i + ");\n") + "}",
				site
						? lookup(VariableBindingScalingTest::lineOfTypeSite)
						: lookup(AstResolve::resolveVariableType),
				(n, i) -> site ? 6 : "Object"
		);
	}

	@MethodSource("shapeProvider")
	@ParameterizedTest(name = "{0}")
	@Scaling
	public void testVariableDeclaratorAtEveryReadScalesLinearly(
			@Nonnull String description,
			boolean reversed,
			@Nonnull IntFunction<String> body,
			@Nonnull IntBinaryOperator line
	) throws Exception {
		assertLookupsScaleLinearly(
				reversed, body, VariableBindingScalingTest::lineOfDeclarator, line::applyAsInt
		);
	}
}