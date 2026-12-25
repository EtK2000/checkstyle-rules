package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ast.AstTestSupport.answeredFromIndex;
import static com.etk2000.checkstyle.ast.AstTestSupport.assertSameWithAndWithoutComments;
import static com.etk2000.checkstyle.ast.AstTestSupport.findFirst;
import static com.etk2000.checkstyle.ast.AstTestSupport.findMethod;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseExprFirstChild;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSource;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSourceWithComments;
import static com.etk2000.checkstyle.ast.AstTestSupport.root;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AstQueryTest {
	/** What {@link AstQuery#findNodeAt} answered, and every node it offered the predicate, in order. */
	private record Answer(@Nullable DetailAST found, @Nonnull List<DetailAST> offered) {}

	// METHOD_DEF, MODIFIERS, ANNOTATION and AT all sit at the '@' of CROWDED_SOURCE
	private static final int CROWD_SIZE = 4;
	/** Deep enough that a recursive walk overflows any thread stack JUnit runs on. */
	private static final int DEEP_CHAIN = 100_000;
	/** Off column 0, so a walk that never reaches the first operand answers a different column. */
	private static final int DEEP_PLUS_COLUMN = 27;
	private static final String CALL_SOURCE = "class T { void f() { a(); } }";
	private static final String CROWDED_SOURCE = "class T { @A void f() { a(); } }";
	private static final String RICH_SOURCE = String.join(
			"\n",
			"import java.util.List;",
			"import static java.lang.Math.max;",
			"",
			"class T<E extends Comparable<E>> {",
			"\t@Deprecated static final long F = 0x1FL;",
			"\tint a, b = 2;",
			"\tString @A [] arr;",
			"\tint[][] m = new int[0][];",
			"\tint[] init = {1, 2};",
			"\tchar c = '(';",
			"\tfloat g = .5e-3f;",
			"\tString s = \"\"\"",
			"\t\ttext",
			"\t\t\"\"\";",
			"\tstatic { }",
			"\t{ }",
			"\tT() { this(1); }",
			"\tT(int x) { super(); }",
			"\t<T2> T2 gen(@A T<E> this, String... rest) {",
			"\t\tjava.util.List<? super String> l = null;",
			"\t\tObject o = this.<String>gen();",
			"\t\ta().b().c();",
			"\t\tRunnable r = () -> {};",
			"\t\tjava.util.function.Function<String, Integer> fn = String::length;",
			"\t\tvar anon = new Object() { public String toString() { return \"\"; } };",
			"\t\tlabel: for (;;) break label;",
			"\t\tfor (var x : l) o = x;",
			"\t\tdo a++; while (a < 3);",
			"\t\ta = o instanceof String str ? str.length() : -a;",
			"\t\ta += 2; ++a; a--;",
			"\t\tswitch (a) { case 1 -> a += 2; default -> { } }",
			"\t\tint y = switch (o) { case String z when z.isEmpty() -> 0; default -> 1; };",
			"\t\tswitch (a) { case 1: break; }",
			"\t\ttry (var in = new java.io.StringReader(\"\")) { } catch (java.io.IOException | RuntimeException e) { } finally { }",
			"\t\ta = (int) 2L;",
			"\t\tthis.a = 1; super.toString();",
			"\t\tcall(",
			"\t\t\t\tx",
			"\t\t)",
			"\t\t\t\t.chain();",
			"\t\treturn null;",
			"\t}",
			"\tinterface I { }",
			"\tenum En { A, B { } }",
			"\trecord R(int a) implements Comparable<R> { public int compareTo(R o) { return 0; } }",
			"}",
			"class U { }"
	);
	private static final String SUPPLEMENTARY = new String(Character.toChars(0x1F600));
	private static final String TWO_CLASSES_SOURCE = "class A { void g() {} }\nclass B { void h() {} }";

	@Nonnull
	private static Answer answer(
			@Nonnull DetailAST root, int line, int column, @Nonnull Predicate<DetailAST> predicate
	) {
		final var offered = new ArrayList<DetailAST>();
		final Predicate<DetailAST> recording = node -> {
			offered.add(node);
			return predicate.test(node);
		};
		return new Answer(AstQuery.findNodeAt(root, line, column, recording), offered);
	}

	/**
	 * Asserts the index answers {@code (line, column)} as the walk does, offering the predicate the
	 * same nodes in the same order. The predicate comes from a supplier so a stateful one starts
	 * fresh in each mode.
	 */
	@Nonnull
	private static Answer assertIndexAgreesWithWalk(
			@Nonnull DetailAST root, int line, int column, @Nonnull Supplier<Predicate<DetailAST>> predicates
	) {
		AstQuery.clearPositionIndex();
		final var walked = answer(root, line, column, predicates.get());
		AstQuery.indexPositions(top(root));
		final var indexed = answer(root, line, column, predicates.get());
		AstQuery.clearPositionIndex();
		assertSame(walked.found(), indexed.found(), "at " + line + ":" + column);
		assertEquals(walked.offered(), indexed.offered(), "at " + line + ":" + column);
		return walked;
	}

	private static void assertSignedLiteral(@Nonnull String literal, int signToken, boolean zero) throws Exception {
		final var ast = parseSource("class T { void f() { var x = " + literal + "; } }");
		final var sign = findFirst(ast, signToken);
		assertFalse(AstQuery.isZeroLiteral(sign));
		assertEquals(zero, AstQuery.isZeroLiteral(firstNumericLiteral(sign, literal)));
	}

	private static Stream<Arguments> astStructuralEqualsCommentProvider() {
		return Stream.of(
				Arguments.of("i = i + 1; i = i + 1;", true),
				Arguments.of("i = i + 1; i = /*c*/ i + 1;", true),
				Arguments.of("i = /*c*/ i + 1; i = /*d*/ i + 1;", true),
				Arguments.of("i = i + 1; i = i /*c*/ + 1;", true),
				Arguments.of("i = i + 1; i = i + /*c*/ 1;", true),
				Arguments.of("i = i + 1; i = i + 2;", false),
				Arguments.of("i = i + 1; i = /*c*/ i + 2;", false),
				Arguments.of("i = i + 1; i = i + 1 + 1;", false)
		);
	}

	/** The {@code a} in {@link #CALL_SOURCE}'s {@code a()}. */
	@Nonnull
	private static DetailAST callee(@Nonnull DetailAST root) {
		return requireNonNull(findFirst(root, TokenTypes.METHOD_CALL)).getFirstChild();
	}

	private static Stream<Arguments> collectInstanceFieldTypesProvider() {
		return Stream.of(
				Arguments.of("class T { void f() {} }", List.of()),
				Arguments.of("class T { static int x; static String y; }", List.of()),
				Arguments.of("class T { int x, y; }", List.of("int", "int")),
				Arguments.of("class T { String b; int a; }", List.of("String", "int")),
				Arguments.of("class T { static int s; int a; String b; }", List.of("String", "int")),
				Arguments.of("class T { @Deprecated int a; @Deprecated String b; }", List.of("String", "int")),
				Arguments.of("class T { @Deprecated int a; String b; }", List.of("String", "int")),
				Arguments.of("class T { @Deprecated int[] a; @Deprecated String b; }", List.of("String", "int[]"))
		);
	}

	private static Stream<Arguments> collectParameterNamesProvider() {
		return Stream.of(
				Arguments.of("class T { T() {} }", TokenTypes.CTOR_DEF, Set.of()),
				Arguments.of("class T { T(int x) {} }", TokenTypes.CTOR_DEF, Set.of("x")),
				Arguments.of("class T { T(String a, int b) {} }", TokenTypes.CTOR_DEF, Set.of("a", "b")),
				Arguments.of("class T { void f(String a, int b) {} }", TokenTypes.METHOD_DEF, Set.of("a", "b")),
				Arguments.of(
						"class T { T(@Deprecated String a, @Deprecated int b) {} }",
						TokenTypes.CTOR_DEF,
						Set.of("a", "b")
				),
				Arguments.of("class T { T(String... args) {} }", TokenTypes.CTOR_DEF, Set.of("args")),
				Arguments.of("class T { void f(String... args) {} }", TokenTypes.METHOD_DEF, Set.of("args")),
				Arguments.of("class T { void f(int a, String... rest) {} }", TokenTypes.METHOD_DEF, Set.of("a", "rest"))
		);
	}

	private static Stream<Arguments> collectParameterTypesProvider() {
		return Stream.of(
				Arguments.of("class T { T() {} }", TokenTypes.CTOR_DEF, List.of()),
				Arguments.of("class T { T(int x) {} }", TokenTypes.CTOR_DEF, List.of("int")),
				Arguments.of("class T { T(String a, int b) {} }", TokenTypes.CTOR_DEF, List.of("String", "int")),
				Arguments.of("class T { void f(String a, int b) {} }", TokenTypes.METHOD_DEF, List.of("String", "int")),
				Arguments.of(
						"class T { T(@Deprecated String a, @Deprecated int b) {} }",
						TokenTypes.CTOR_DEF,
						List.of("String", "int")
				),
				Arguments.of(
						"class T { T(@Deprecated String a, int b) {} }", TokenTypes.CTOR_DEF, List.of("String", "int")
				),
				Arguments.of(
						"class T { void f(@Deprecated String a, @Deprecated int[] b) {} }",
						TokenTypes.METHOD_DEF,
						List.of("String", "int[]")
				),
				Arguments.of("class T { void f(String[] args) {} }", TokenTypes.METHOD_DEF, List.of("String[]")),
				Arguments.of("class T { void f(String... args) {} }", TokenTypes.METHOD_DEF, List.of("String")),
				Arguments.of(
						"class T { void f(int a, String... rest) {} }", TokenTypes.METHOD_DEF, List.of("String", "int")
				),
				Arguments.of("class T { T(String... args) {} }", TokenTypes.CTOR_DEF, List.of("String")),
				Arguments.of("class T { T(int a, String... rest) {} }", TokenTypes.CTOR_DEF, List.of("String", "int"))
		);
	}

	private static Stream<Arguments> countArgumentsProvider() {
		return Stream.of(
				Arguments.of("class T { void f() { g(); } }", 0),
				Arguments.of("class T { void f(int a) { g(a); } }", 1),
				Arguments.of("class T { void f(int a, int b) { g(a, b); } }", 2),
				Arguments.of("class T { void f(int a, int b, int c) { g(a, b, c); } }", 3),
				Arguments.of("class T { void f(int a, int b) { g(a + b); } }", 1),
				Arguments.of("class T { void f(int x, int y) { g(h(x, y)); } }", 1),
				Arguments.of("class T { void f() { g(() -> 1); } }", 1),
				Arguments.of("class T { void f() { g(() -> 1, () -> 2); } }", 2),
				Arguments.of("class T { void f(int a) { g(() -> 1, a); } }", 2),
				Arguments.of("class T { void f(int a) { g(a, () -> 1); } }", 2),
				Arguments.of("class T { void f(int a, int b) { g(a, () -> 1, b); } }", 3),
				Arguments.of("class T { void f() { g(() -> { return 1; }); } }", 1),
				Arguments.of("class T { void f() { g((String s) -> 1); } }", 1),
				Arguments.of("class T { void f() { g(T::new); } }", 1),
				Arguments.of("class T { void f(int k) { g(switch (k) { default -> 1; }); } }", 1),
				Arguments.of("class T { void f() { g(this::h); } }", 1)
		);
	}

	/**
	 * The dotted chain {@code a.b.b...b}, {@link #DEEP_CHAIN} dots long on one line. Built bottom-up,
	 * since the parser recurses once per dot and would overflow first.
	 */
	@Nonnull
	private static DetailAST deepDotChain() {
		var chain = syntheticNode(TokenTypes.IDENT, "a", 1, 0);
		for (var i = 1; i <= DEEP_CHAIN; ++i) {
			final var dot = syntheticNode(TokenTypes.DOT, ".", 1, 2 * i - 1);
			dot.addChild(chain);
			dot.addChild(syntheticNode(TokenTypes.IDENT, "b", 1, 2 * i));
			chain = dot;
		}
		return chain;
	}

	/**
	 * The sum {@code 0 + 1 + 1 ... + 1}, {@link #DEEP_CHAIN} additions each on a line of its own
	 * below the first operand. Built bottom-up, since the parser recurses once per operator.
	 */
	@Nonnull
	private static DetailAST deepPlusChain() {
		var chain = syntheticNode(TokenTypes.NUM_INT, "0", 1, DEEP_PLUS_COLUMN);
		for (var i = 1; i <= DEEP_CHAIN; ++i) {
			final var plus = syntheticNode(TokenTypes.PLUS, "+", i + 1, 3);
			plus.addChild(chain);
			plus.addChild(syntheticNode(TokenTypes.NUM_INT, "1", i + 1, 5));
			chain = plus;
		}
		return chain;
	}

	private static Stream<Arguments> emptyPositionProvider() {
		return Stream.of(
				Arguments.of(2, 0),
				Arguments.of(1, 0),
				Arguments.of(0, 50),
				Arguments.of(10, 0)
		);
	}

	/**
	 * The node is the first of its type in the source, and so is the statement expected for it. A
	 * node already at the top of a member list is its own statement, as the root is.
	 */
	private static Stream<Arguments> enclosingStatementProvider() {
		return Stream.of(
				Arguments.of("class T { int x = 1; }", TokenTypes.NUM_INT, TokenTypes.VARIABLE_DEF),
				Arguments.of("class T { void m() { use(1); } }", TokenTypes.NUM_INT, TokenTypes.EXPR),
				Arguments.of(
						"class T { void m(boolean c) { if (c) use(1); } }", TokenTypes.NUM_INT, TokenTypes.LITERAL_IF
				),
				Arguments.of("class T { void m(int y) { if (y > 1) { } } }", TokenTypes.NUM_INT, TokenTypes.LITERAL_IF),
				Arguments.of(
						"class T { @Deprecated(since = \"1\") int x; }",
						TokenTypes.STRING_LITERAL,
						TokenTypes.VARIABLE_DEF
				),
				Arguments.of("class T { }", TokenTypes.IDENT, TokenTypes.CLASS_DEF),
				Arguments.of("class T { }", TokenTypes.RCURLY, TokenTypes.RCURLY),
				Arguments.of("class T { }", TokenTypes.COMPILATION_UNIT, TokenTypes.COMPILATION_UNIT)
		);
	}

	private static Stream<Arguments> endsWithDanglingIfProvider() {
		return Stream.of(
				Arguments.of("{ if (c) x(); }", true),
				Arguments.of("{ while (c) if (c) x(); }", true),
				Arguments.of("{ for (int i = 0; i < 3; ++i) if (c) x(); }", true),
				Arguments.of("{ for (;;) if (c) x(); }", true),
				Arguments.of("{ for (var s : list) if (c) x(); }", true),
				Arguments.of("{ one: two: if (c) x(); }", true),
				Arguments.of("{ if (c) x(); else if (c) y(); }", true),
				Arguments.of("{ if (c) x(); else y(); }", false),
				Arguments.of("{ while (c) x(); }", false),
				Arguments.of("{ while (c); }", false),
				Arguments.of("{ for (int i = 0; i < 3; ++i) x(); }", false),
				Arguments.of("{ do x(); while (c); }", false),
				Arguments.of("{ x(); }", false),
				Arguments.of("{ while (c) /*n*/ if (c) x(); }", true),
				Arguments.of("{ for (int i = 0; i < 3; ++i) /*n*/ if (c) x(); }", true),
				Arguments.of("{ one: /*n*/ if (c) x(); }", true),
				Arguments.of("{ if (c) x(); else /*n*/ if (c) y(); }", true)
		);
	}

	@Nonnull
	private static DetailAST firstNumericLiteral(@Nonnull DetailAST node, @Nonnull String literal) {
		for (var type : new int[]{TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG}) {
			final var num = findFirst(node, type);
			if (num != null)
				return num;
		}
		throw new AssertionError("No numeric literal found in: " + literal);
	}

	private static Stream<Arguments> hasSuppressWarningsProvider() {
		return Stream.of(
				Arguments.of("@SuppressWarnings(\"Foo\") class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings(\"Bar\") class T {}", "Foo", false),
				Arguments.of("@SuppressWarnings({\"Foo\"}) class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings({\"Bar\", \"Foo\"}) class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings({\"Foo\", \"Bar\"}) class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings({\"Bar\"}) class T {}", "Foo", false),
				Arguments.of("@SuppressWarnings(value = \"Foo\") class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings(value = \"Bar\") class T {}", "Foo", false),
				Arguments.of("@SuppressWarnings(value = {\"Foo\", \"Bar\"}) class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings(value = {\"Bar\", \"Foo\"}) class T {}", "Foo", true),
				Arguments.of("@SuppressWarnings(value = {\"Bar\"}) class T {}", "Foo", false),
				Arguments.of("@SuppressWarnings(value = {}) class T {}", "Foo", false),
				Arguments.of("@SuppressWarnings({}) class T {}", "Foo", false),
				Arguments.of("@java.lang.SuppressWarnings(\"Foo\") class T {}", "Foo", true),
				Arguments.of("class T {}", "Foo", false),
				Arguments.of("@Deprecated class T {}", "Foo", false)
		);
	}

	private static void indexIf(boolean indexed, @Nonnull DetailAST root) {
		if (indexed)
			AstQuery.indexPositions(root);
	}

	private static Stream<Arguments> isPureExpressionCommentProvider() {
		return Stream.of(
				Arguments.of("class T { Object f(Object o) { return o.b; } }", true),
				Arguments.of("class T { Object f(Object o) { return o./*c*/b; } }", true),
				Arguments.of("class T { Object f(Object o) { return /*c*/ o.b; } }", true),
				Arguments.of("class T { Object f(Object o) { return o.\n// c\nb; } }", true),
				Arguments.of("class T { int f(int[] arr, int i) { return arr[/*c*/ i]; } }", true),
				Arguments.of("class T { int f(int[] arr, int i) { return arr[i /*c*/]; } }", true),
				Arguments.of("class T { int f(int i) { return -/*c*/i; } }", true),
				Arguments.of("class T { Object f(Object o) { return o.b(); } }", false),
				Arguments.of("class T { Object f(Object o) { return /*c*/ o.b(); } }", false),
				Arguments.of("class T { int f(int i) { return i++; } }", false),
				Arguments.of("class T { int f(int i) { return /*c*/ i++; } }", false)
		);
	}

	private static boolean isZeroLiteral(@Nonnull String literal) throws Exception {
		return AstQuery.isZeroLiteral(
				firstNumericLiteral(parseSource("class T { void f() { var x = " + literal + "; } }"), literal)
		);
	}

	/** The nodes at the position most of them share, in pre-order. */
	@Nonnull
	private static List<DetailAST> mostCrowdedPosition(@Nonnull DetailAST root) {
		final var byPosition = new LinkedHashMap<List<Integer>, List<DetailAST>>();
		for (var node : AstQuery.collectMatching(root, candidate -> true)) {
			byPosition.computeIfAbsent(
					List.of(node.getLineNo(), node.getColumnNo()), position -> new ArrayList<>()
			).add(node);
		}
		return Collections.max(byPosition.values(), Comparator.comparingInt(List::size));
	}

	private static Stream<Arguments> positionSweepProvider() {
		return Stream.of(
				Arguments.of(RICH_SOURCE, false),
				Arguments.of(TWO_CLASSES_SOURCE, false),
				Arguments.of("class T {\n\tString s = \"" + SUPPLEMENTARY + SUPPLEMENTARY + "\"; int y;\n}", false),
				Arguments.of("/** d */\nclass C {\n\tint /* b */ x; // t\n}", true),
				Arguments.of("class T {}", false)
		);
	}

	private static Stream<Arguments> rebindsAFollowingElseProvider() {
		return Stream.of(
				Arguments.of("{ x(); }", true),
				Arguments.of("do { x(); } while (c);", true),
				Arguments.of("for (int i = 0; i < 3; ++i) { x(); }", true),
				Arguments.of("while (c) { x(); }", true),
				Arguments.of("lbl: { x(); }", true),
				Arguments.of("switch (1) { default -> { x(); } }", false)
		);
	}

	@Nonnull
	private static DetailAstImpl syntheticNode(int lineNo, int columnNo) {
		final var node = new DetailAstImpl();
		node.setColumnNo(columnNo);
		node.setLineNo(lineNo);
		return node;
	}

	@Nonnull
	private static DetailAstImpl syntheticNode(int type, @Nonnull String text, int lineNo, int columnNo) {
		final var node = syntheticNode(lineNo, columnNo);
		node.setText(text);
		node.setType(type);
		return node;
	}

	@Nonnull
	private static DetailAST top(@Nonnull DetailAST node) {
		var top = node;
		while (top.getParent() != null)
			top = top.getParent();
		return top;
	}

	private static Stream<Arguments> unwrapSingleStatementBlockCommentProvider() {
		return Stream.of(
				Arguments.of("{ x = 1; }", true),
				Arguments.of("{ x = 1; /*after*/ }", true),
				Arguments.of("{ x = 1; // after\n}", true),
				Arguments.of("{ /*before*/ x = 1; }", true),
				Arguments.of("{ /*a*/ x = 1; /*b*/ }", true),
				Arguments.of("{ /*only*/ }", false),
				Arguments.of("{ // only\n}", false),
				Arguments.of("{ }", false),
				Arguments.of("{ x = 1; x = 2; }", false),
				Arguments.of("{ x = 1; /*c*/ x = 2; }", false)
		);
	}

	@AfterEach
	public void clearPositionIndex() {
		AstQuery.clearPositionIndex();
	}

	@Test
	public void testAstStructuralEqualsChildCountMismatch() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = f(a); }");
		final var b = parseExprFirstChild("class T { Object x = f(a, b); }");
		assertFalse(AstQuery.astStructuralEquals(a, b));
	}

	@MethodSource("astStructuralEqualsCommentProvider")
	@ParameterizedTest
	void testAstStructuralEqualsComments(@Nonnull String statements, boolean expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { void m(int i) { " + statements + " } }",
				expected,
				root -> {
					final var slist = requireNonNull(findFirst(root, TokenTypes.SLIST));
					final var firstExpr = requireNonNull(findFirst(slist, TokenTypes.EXPR));
					var secondExpr = firstExpr.getNextSibling();
					while (secondExpr != null && secondExpr.getType() != TokenTypes.EXPR)
						secondExpr = secondExpr.getNextSibling();
					return AstQuery.astStructuralEquals(firstExpr, requireNonNull(secondExpr));
				}
		);
	}

	@Test
	public void testAstStructuralEqualsDeepTree() {
		assertTrue(AstQuery.astStructuralEquals(deepDotChain(), deepDotChain()));
	}

	@Test
	public void testAstStructuralEqualsDottedChain() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = a.b.c.d.e.f.g.h.i.j; }");
		final var b = parseExprFirstChild("class T { Object x = a.b.c.d.e.f.g.h.i.j; }");
		assertTrue(AstQuery.astStructuralEquals(a, b));
	}

	@Test
	public void testAstStructuralEqualsIdentical() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = ++i; }");
		final var b = parseExprFirstChild("class T { Object x = ++i; }");
		assertTrue(AstQuery.astStructuralEquals(a, b));
	}

	@Test
	public void testAstStructuralEqualsSiblingOrder() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = a + b; }");
		final var b = parseExprFirstChild("class T { Object x = b + a; }");
		assertFalse(AstQuery.astStructuralEquals(a, b));
	}

	@Test
	public void testAstStructuralEqualsTextMismatch() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = a; }");
		final var b = parseExprFirstChild("class T { Object x = b; }");
		assertFalse(AstQuery.astStructuralEquals(a, b));
	}

	@Test
	public void testAstStructuralEqualsTypeMismatch() throws Exception {
		final var a = parseExprFirstChild("class T { Object x = ++i; }");
		final var b = parseExprFirstChild("class T { Object x = --i; }");
		assertFalse(AstQuery.astStructuralEquals(a, b));
	}

	@Test
	public void testClearPositionIndexFallsBackToWalk() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var callee = callee(root);
		AstQuery.indexPositions(root);
		assertSame(
				callee, AstQuery.findNodeAt(root, callee.getLineNo() - 1, callee.getColumnNo(), node -> node == callee)
		);
		AstQuery.clearPositionIndex();
		assertFalse(answeredFromIndex(root, callee));
	}

	@Test
	public void testClearPositionIndexWithoutRegistrationIsANoOp() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		AstQuery.clearPositionIndex();
		AstQuery.clearPositionIndex();
		assertSame(
				call,
				AstQuery.findNodeAt(
						root, call.getLineNo() - 1, call.getColumnNo(), node -> node.getType() == TokenTypes.METHOD_CALL
				)
		);
	}

	@Test
	public void testCollectAnnotationsMultiple() throws Exception {
		final var ast = parseSource("class T { void f(@Deprecated @Override String p) {} }");
		final var paramDef = findFirst(ast, TokenTypes.PARAMETER_DEF);
		final var modifiers = paramDef.findFirstToken(TokenTypes.MODIFIERS);
		assertEquals(2, AstQuery.collectAnnotations(modifiers).size());
	}

	@Test
	public void testCollectAnnotationsNone() {
		final var method = findMethod(root(), "emptyBlock");
		final var params = method.findFirstToken(TokenTypes.PARAMETERS);
		assertTrue(AstQuery.collectAnnotations(params).isEmpty());
	}

	@MethodSource("collectInstanceFieldTypesProvider")
	@ParameterizedTest
	void testCollectInstanceFieldTypes(@Nonnull String source, @Nonnull List<String> expected) throws Exception {
		final var ast = parseSource(source);
		final var objBlock = findFirst(ast, TokenTypes.OBJBLOCK);
		assertEquals(expected, AstQuery.collectInstanceFieldTypes(objBlock));
	}

	@Test
	public void testCollectMatchingDeepTree() {
		assertEquals(
				DEEP_CHAIN + 1, AstQuery.collectMatching(deepDotChain(), n -> n.getType() == TokenTypes.IDENT).size()
		);
	}

	@Test
	public void testCollectMatchingNoMatch() throws Exception {
		final var ast = parseSource("class T { void f() { a(); } }");
		assertTrue(AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.LITERAL_TRY).isEmpty());
	}

	@Test
	public void testCollectMatchingPreOrder() throws Exception {
		final var ast = parseSource("class T { void f() { a(); b(c()); } }");
		final var calls = AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL);
		assertEquals(3, calls.size());
		assertEquals("a", calls.get(0).getFirstChild().getText());
		assertEquals("b", calls.get(1).getFirstChild().getText());
		assertEquals("c", calls.get(2).getFirstChild().getText());
	}

	@MethodSource("collectParameterNamesProvider")
	@ParameterizedTest
	void testCollectParameterNames(
			@Nonnull String source, int tokenType, @Nonnull Set<String> expected
	) throws Exception {
		final var ast = parseSource(source);
		final var def = findFirst(ast, tokenType);
		assertEquals(expected, AstQuery.collectParameterNames(def));
	}

	@MethodSource("collectParameterTypesProvider")
	@ParameterizedTest
	void testCollectParameterTypes(
			@Nonnull String source, int tokenType, @Nonnull List<String> expected
	) throws Exception {
		final var ast = parseSource(source);
		final var def = findFirst(ast, tokenType);
		assertEquals(expected, AstQuery.collectParameterTypes(def));
	}

	@Test
	public void testContainsCastToCommentBeforeOperand() throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(Object obj) { return (String) /*c*/ obj; } }",
				true,
				root -> AstQuery.containsCastTo(root, "String", "obj")
		);
	}

	@Test
	public void testContainsCastToCommentBeforeTypeName() throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(Object obj) { return (/*c*/ String) obj; } }",
				true,
				root -> AstQuery.containsCastTo(root, "String", "obj")
		);
	}

	@Test
	public void testContainsCastToCommentDoesNotMakeAWrongExprMatch() throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(Object other) { return (String) /*c*/ other; } }",
				false,
				root -> AstQuery.containsCastTo(root, "String", "obj")
		);
	}

	@Test
	public void testContainsCastToDeepTree() {
		assertFalse(AstQuery.containsCastTo(deepDotChain(), "String", "obj"));
	}

	@Test
	public void testContainsCastToFalse() {
		final var method = findMethod(root(), "emptyBlock");
		assertFalse(AstQuery.containsCastTo(method, "String", "obj"));
	}

	@Test
	public void testContainsCastToTrue() {
		final var method = findMethod(root(), "castAndResolve");
		assertTrue(AstQuery.containsCastTo(method, "String", "obj"));
	}

	@Test
	public void testContainsCastToWrongExpr() {
		final var method = findMethod(root(), "castWrongExpr");
		assertFalse(AstQuery.containsCastTo(method, "String", "obj"));
	}

	@Test
	public void testContainsCastToWrongType() {
		final var method = findMethod(root(), "castWrongType");
		assertFalse(AstQuery.containsCastTo(method, "String", "obj"));
	}

	@MethodSource("countArgumentsProvider")
	@ParameterizedTest
	void testCountArguments(@Nonnull String source, int expected) throws Exception {
		final var elist = findFirst(parseSource(source), TokenTypes.ELIST);
		assertEquals(expected, AstQuery.countArguments(elist));
	}

	@MethodSource("enclosingStatementProvider")
	@ParameterizedTest
	void testEnclosingStatement(@Nonnull String source, int nodeType, int statementType) throws Exception {
		final var root = parseSource(source);
		assertSame(
				findFirst(root, statementType), AstQuery.enclosingStatement(requireNonNull(findFirst(root, nodeType)))
		);
	}

	@MethodSource("endsWithDanglingIfProvider")
	@ParameterizedTest
	void testEndsWithDanglingIf(@Nonnull String body, boolean expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { void m(boolean a, boolean c, int[] list) { if (a) " + body + " } }",
				expected,
				root -> {
					final var block = requireNonNull(
							findFirst(requireNonNull(findFirst(root, TokenTypes.LITERAL_IF)), TokenTypes.SLIST)
					);
					return AstQuery.endsWithDanglingIf(requireNonNull(AstQuery.unwrapSingleStatementBlock(block)));
				}
		);
	}

	@Test
	public void testFindNewClassTypeArgumentsConstructorLevelSkipped() throws Exception {
		final var ast = parseSource("class T { <U> T(U arg) {} void f() { var x = new <String>T(\"a\"); } }");
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		assertNull(AstQuery.findNewClassTypeArguments(literalNew));
	}

	@Test
	public void testFindNewClassTypeArgumentsConstructorLevelWithClassLevel() throws Exception {
		final var ast = parseSource(
				"import java.util.ArrayList;\nclass T { <U> T(U arg) {} void f() { var x = new <String>ArrayList<Object>(\"a\"); } }"
		);
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		final var typeArgs = AstQuery.findNewClassTypeArguments(literalNew);
		assertTrue(typeArgs != null && typeArgs.findFirstToken(TokenTypes.TYPE_ARGUMENT) != null);
		final var typeArg = typeArgs.findFirstToken(TokenTypes.TYPE_ARGUMENT);
		final var ident = typeArg.findFirstToken(TokenTypes.IDENT);
		assertEquals("Object", ident.getText());
	}

	@Test
	public void testFindNewClassTypeArgumentsDiamond() throws Exception {
		final var ast = parseSource("class T { void f() { var x = new java.util.ArrayList<>(); } }");
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		final var typeArgs = AstQuery.findNewClassTypeArguments(literalNew);
		assertTrue(typeArgs == null || typeArgs.findFirstToken(TokenTypes.TYPE_ARGUMENT) == null);
	}

	@Test
	public void testFindNewClassTypeArgumentsNoTypeArgs() throws Exception {
		final var ast = parseSource("class T { void f() { var x = new Object(); } }");
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		assertNull(AstQuery.findNewClassTypeArguments(literalNew));
	}

	@Test
	public void testFindNewClassTypeArgumentsQualifiedName() throws Exception {
		final var ast = parseSource("class T { void f() { var x = new java.util.ArrayList<Object>(); } }");
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		final var typeArgs = AstQuery.findNewClassTypeArguments(literalNew);
		assertTrue(typeArgs != null && typeArgs.findFirstToken(TokenTypes.TYPE_ARGUMENT) != null);
	}

	@Test
	public void testFindNewClassTypeArgumentsSimpleName() throws Exception {
		final var ast =
				parseSource("import java.util.ArrayList;\nclass T { void f() { var x = new ArrayList<Object>(); } }");
		final var literalNew = requireNonNull(findFirst(ast, TokenTypes.LITERAL_NEW));
		final var typeArgs = AstQuery.findNewClassTypeArguments(literalNew);
		assertTrue(typeArgs != null && typeArgs.findFirstToken(TokenTypes.TYPE_ARGUMENT) != null);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtAscendsFromNonRoot(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		final var deepChild = requireNonNull(findFirst(root, TokenTypes.SLIST));
		final var found = AstQuery.findNodeAt(
				deepChild,
				call.getLineNo() - 1,
				call.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_CALL
		);
		assertSame(call, found);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtAscendsThenCrossesToEarlierSibling(boolean indexed) throws Exception {
		final var root = parseSource("class A { void g() {} }\nclass B { void h() {} }");
		indexIf(indexed, root);
		final var methodG = requireNonNull(findMethod(root, "g"));
		final var deepInB = requireNonNull(findFirst(requireNonNull(findMethod(root, "h")), TokenTypes.SLIST));
		final var found = AstQuery.findNodeAt(
				deepInB,
				methodG.getLineNo() - 1,
				methodG.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_DEF
		);
		assertSame(methodG, found);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtAscendsThenCrossesToLaterSibling(boolean indexed) throws Exception {
		final var root = parseSource("class A { void g() {} }\nclass B { void h() {} }");
		indexIf(indexed, root);
		final var methodH = requireNonNull(findMethod(root, "h"));
		final var deepInA = requireNonNull(findFirst(requireNonNull(findMethod(root, "g")), TokenTypes.SLIST));
		final var found = AstQuery.findNodeAt(
				deepInA,
				methodH.getLineNo() - 1,
				methodH.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_DEF
		);
		assertSame(methodH, found);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtColumnOffByOneReturnsNull(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		assertNull(AstQuery.findNodeAt(
				root,
				call.getLineNo() - 1,
				call.getColumnNo() + 1,
				n -> n.getType() == TokenTypes.METHOD_CALL
		));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtCrowdedPositionAllRejected(boolean indexed) throws Exception {
		final var root = parseSource(CROWDED_SOURCE);
		final var crowd = mostCrowdedPosition(root);
		assertEquals(CROWD_SIZE, crowd.size(), "the test needs a position several nodes share");
		indexIf(indexed, root);
		final var answer =
				answer(root, crowd.getFirst().getLineNo() - 1, crowd.getFirst().getColumnNo(), node -> false);
		assertNull(answer.found());
		assertEquals(crowd, answer.offered());
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtCrowdedPositionReturnsShallowest(boolean indexed) throws Exception {
		final var root = parseSource(CROWDED_SOURCE);
		final var crowd = mostCrowdedPosition(root);
		assertEquals(CROWD_SIZE, crowd.size(), "the test needs a position several nodes share");
		indexIf(indexed, root);
		final var answer = answer(root, crowd.getFirst().getLineNo() - 1, crowd.getFirst().getColumnNo(), node -> true);
		assertSame(crowd.getFirst(), answer.found());
		assertEquals(List.of(crowd.getFirst()), answer.offered());
	}

	@CsvSource({"false, 1", "true, 1", "false, -1", "true, -1"})
	@ParameterizedTest
	public void testFindNodeAtCrowdedPositionSelectsANonFirstNode(boolean indexed, int pick) throws Exception {
		final var root = parseSource(CROWDED_SOURCE);
		final var crowd = mostCrowdedPosition(root);
		assertEquals(CROWD_SIZE, crowd.size(), "the test needs a position several nodes share");
		final var k = pick < 0 ? crowd.size() + pick : pick;
		indexIf(indexed, root);
		final var answer = answer(
				root, crowd.getFirst().getLineNo() - 1, crowd.getFirst().getColumnNo(), node -> node == crowd.get(k)
		);
		assertSame(crowd.get(k), answer.found());
		assertEquals(crowd.subList(0, k + 1), answer.offered());
	}

	@Test
	public void testFindNodeAtDeepSyntheticChain() {
		final var top = syntheticNode(1, 0);
		var deepest = top;
		for (var i = 2; i <= 100_000; ++i) {
			final var child = syntheticNode(i, 0);
			deepest.addChild(child);
			deepest = child;
		}
		final var target = deepest;
		assertSame(
				target, assertIndexAgreesWithWalk(top, target.getLineNo() - 1, 0, () -> node -> node == target).found()
		);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtDeepTree(boolean indexed) {
		final var root = deepPlusChain();
		indexIf(indexed, root);
		assertNull(AstQuery.findNodeAt(root, 0, 0, n -> n.getType() == TokenTypes.LITERAL_TRY));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtDisambiguatesByPredicate(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		final var expr = requireNonNull(findFirst(root, TokenTypes.EXPR));
		assertEquals(
				expr.getColumnNo(),
				call.getColumnNo(),
				"EXPR and its METHOD_CALL child must share a column for this test"
		);
		final var found = AstQuery.findNodeAt(
				root,
				call.getLineNo() - 1,
				call.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_CALL
		);
		assertSame(call, found);
	}

	@MethodSource("emptyPositionProvider")
	@ParameterizedTest
	public void testFindNodeAtEmptyPosition(int line, int column) throws Exception {
		final var answer =
				assertIndexAgreesWithWalk(parseSource("class T {\n\n\tint x;\n}"), line, column, () -> node -> true);
		assertNull(answer.found());
		assertEquals(List.of(), answer.offered());
	}

	@MethodSource("positionSweepProvider")
	@ParameterizedTest
	public void testFindNodeAtIndexedAgreesWithWalkEverywhere(
			@Nonnull String source, boolean withComments
	) throws Exception {
		final var root = withComments ? parseSourceWithComments(source) : parseSource(source);
		final var positions = new LinkedHashSet<List<Integer>>();
		var lastLineNo = 0;
		for (var node : AstQuery.collectMatching(root, candidate -> true)) {
			lastLineNo = Math.max(lastLineNo, node.getLineNo());
			for (var offset = -1; offset <= 1; ++offset)
				positions.add(List.of(node.getLineNo() - 1, node.getColumnNo() + offset));
		}
		positions.add(List.of(lastLineNo, 0));
		for (var position : positions) {
			final int line = position.getFirst();
			final int column = position.getLast();
			final var crowd = assertIndexAgreesWithWalk(root, line, column, () -> node -> false).offered();
			assertIndexAgreesWithWalk(root, line, column, () -> node -> true);
			for (var member : crowd)
				assertIndexAgreesWithWalk(root, line, column, () -> node -> node.getType() == member.getType());
			for (var k = 0; k < crowd.size(); ++k) {
				final var acceptedCall = k;
				final Supplier<Predicate<DetailAST>> acceptsOnlyThatCall = () -> {
					final var calls = new int[1];
					return node -> calls[0]++ == acceptedCall;
				};
				assertIndexAgreesWithWalk(root, line, column, acceptsOnlyThatCall);
			}
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtLineOffByOneReturnsNull(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		assertNull(AstQuery.findNodeAt(
				root,
				call.getLineNo(),
				call.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_CALL
		));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtNoMatch(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		assertNull(AstQuery.findNodeAt(
				root,
				call.getLineNo() - 1,
				call.getColumnNo(),
				n -> n.getType() == TokenTypes.LITERAL_TRY
		));
	}

	@CsvSource({
			"-1, 0",
			"0, -1",
			"-2147483648, 0",
			"0, -2147483648",
			"2147483647, 0",
			"0, 2147483647",
			"2147483647, -2147483648"
	})
	@ParameterizedTest
	public void testFindNodeAtOutOfRangeCoordinates(int line, int column) throws Exception {
		assertNull(assertIndexAgreesWithWalk(parseSource(RICH_SOURCE), line, column, () -> node -> true).found());
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtPredicateDropsRegistrationMidLookup(boolean registerAnother) throws Exception {
		final var root = parseSource(CROWDED_SOURCE);
		final var other = parseSource(CROWDED_SOURCE);
		final var crowd = mostCrowdedPosition(root);
		final Predicate<DetailAST> dropsOnFirst = node -> {
			if (node != crowd.getFirst())
				return true;
			if (registerAnother)
				AstQuery.indexPositions(other);
			else
				AstQuery.clearPositionIndex();
			return false;
		};
		final var answer = assertIndexAgreesWithWalk(
				root, crowd.getFirst().getLineNo() - 1, crowd.getFirst().getColumnNo(), () -> dropsOnFirst
		);
		assertSame(crowd.get(1), answer.found());
		assertEquals(crowd.subList(0, 2), answer.offered());
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtPredicateMatchesElsewhereReturnsNull(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var expr = requireNonNull(findFirst(root, TokenTypes.EXPR));
		assertNull(AstQuery.findNodeAt(
				root,
				expr.getLineNo() - 1,
				expr.getColumnNo(),
				n -> n.getType() == TokenTypes.SLIST
		));
	}

	@Test
	public void testFindNodeAtPredicateReentersFindNodeAt() throws Exception {
		final var root = parseSource(CROWDED_SOURCE);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		final var crowd = mostCrowdedPosition(root);
		final Predicate<DetailAST> reentersOnFirst = node -> {
			if (node != crowd.getFirst())
				return true;
			assertSame(
					call,
					AstQuery.findNodeAt(
							root,
							call.getLineNo() - 1,
							call.getColumnNo(),
							inner -> inner.getType() == TokenTypes.METHOD_CALL
					)
			);
			return false;
		};
		final var answer = assertIndexAgreesWithWalk(
				root, crowd.getFirst().getLineNo() - 1, crowd.getFirst().getColumnNo(), () -> reentersOnFirst
		);
		assertSame(crowd.get(1), answer.found());
		assertEquals(crowd.subList(0, 2), answer.offered());
	}

	@Test
	public void testFindNodeAtPredicateThrowOnFirstLookupLeavesAUsableIndex() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		AstQuery.indexPositions(root);
		final Predicate<DetailAST> throwing = node -> {
			throw new IllegalStateException();
		};
		assertThrows(
				IllegalStateException.class,
				() -> AstQuery.findNodeAt(root, call.getLineNo() - 1, call.getColumnNo(), throwing)
		);
		assertTrue(answeredFromIndex(root, callee(root)));
	}

	@Test
	public void testFindNodeAtRegisteredRootBuildsLazily() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var callee = (DetailAstImpl) callee(root);
		final var column = callee.getColumnNo();
		AstQuery.indexPositions(root);
		callee.setLineNo(10_000);
		assertSame(callee, AstQuery.findNodeAt(root, 9_999, column, node -> node == callee));
		callee.setLineNo(20_000);
		assertNull(AstQuery.findNodeAt(root, 19_999, column, node -> node == callee));
	}

	@Test
	public void testFindNodeAtRegisteredRootFromDescendantUsesIndex() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		AstQuery.indexPositions(root);
		assertTrue(answeredFromIndex(requireNonNull(findFirst(root, TokenTypes.SLIST)), callee(root)));
	}

	@Test
	public void testFindNodeAtRegisteredRootUsesIndex() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		AstQuery.indexPositions(root);
		assertTrue(answeredFromIndex(root, callee(root)));
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtReturnsShallowestWhenMultipleMatch(boolean indexed) throws Exception {
		final var root = parseSource("class T { void f() { a(); } }");
		indexIf(indexed, root);
		final var expr = requireNonNull(findFirst(root, TokenTypes.EXPR));
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));
		assertEquals(
				expr.getColumnNo(),
				call.getColumnNo(),
				"EXPR and its METHOD_CALL child must share a column for this test"
		);
		final var found = AstQuery.findNodeAt(
				root,
				expr.getLineNo() - 1,
				expr.getColumnNo(),
				n -> n.getType() == TokenTypes.EXPR || n.getType() == TokenTypes.METHOD_CALL
		);
		assertSame(expr, found);
	}

	@Test
	public void testFindNodeAtSameTextDifferentRootWalks() throws Exception {
		final var registered = parseSource(CALL_SOURCE);
		final var queried = parseSource(CALL_SOURCE);
		final var call = requireNonNull(findFirst(queried, TokenTypes.METHOD_CALL));
		AstQuery.indexPositions(registered);
		assertTrue(answeredFromIndex(registered, callee(registered)));
		assertSame(
				call,
				AstQuery.findNodeAt(
						queried,
						call.getLineNo() - 1,
						call.getColumnNo(),
						node -> node.getType() == TokenTypes.METHOD_CALL
				)
		);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFindNodeAtSecondTopLevelClass(boolean indexed) throws Exception {
		final var root = parseSource("class A { void g() {} }\nclass B { void h() {} }");
		indexIf(indexed, root);
		final var method = requireNonNull(findMethod(root, "h"));
		final var found = AstQuery.findNodeAt(
				root,
				method.getLineNo() - 1,
				method.getColumnNo(),
				n -> n.getType() == TokenTypes.METHOD_DEF
		);
		assertSame(method, found);
	}

	@Test
	public void testFindNodeAtSentinelPositionsAgreeWithWalk() {
		final var top = syntheticNode(1, 0);
		final var columnBeforeStart = syntheticNode(1, -1);
		final var nextLineBeforeStart = syntheticNode(2, -1);
		final var minimal = syntheticNode(Integer.MIN_VALUE, Integer.MIN_VALUE);
		top.addChild(columnBeforeStart);
		top.addChild(nextLineBeforeStart);
		top.addChild(minimal);
		assertSame(columnBeforeStart, assertIndexAgreesWithWalk(top, 0, -1, () -> node -> true).found());
		assertSame(nextLineBeforeStart, assertIndexAgreesWithWalk(top, 1, -1, () -> node -> true).found());
		assertSame(
				minimal,
				assertIndexAgreesWithWalk(top, Integer.MAX_VALUE, Integer.MIN_VALUE, () -> node -> true).found()
		);
		assertNull(assertIndexAgreesWithWalk(top, -1, -1, () -> node -> true).found());
	}

	@Test
	public void testFindNodeAtSupplementaryCharsUseCodePointColumns() throws Exception {
		final var root = parseSource("class T { String s = \"" + SUPPLEMENTARY + SUPPLEMENTARY + "\"; int y; }");
		final var y = AstQuery.collectMatching(
				root, node -> node.getType() == TokenTypes.IDENT && "y".equals(node.getText())
		).getFirst();
		assertSame(y, assertIndexAgreesWithWalk(root, 0, y.getColumnNo(), () -> node -> node == y).found());
		assertNull(assertIndexAgreesWithWalk(root, 0, y.getColumnNo() + 2, () -> node -> node == y).found());
	}

	@Test
	public void testFindNodeAtUnregisteredRootWalks() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		assertFalse(answeredFromIndex(root, callee(root)));
	}

	@Test
	public void testFirstColumnAssignmentExprStartsAtLeftOperand() throws Exception {
		final var ast = parseSource("class T {\n\tvoid f(int x) {\n\t\tx = 5;\n\t}\n}");
		final var assign = requireNonNull(findFirst(ast, TokenTypes.ASSIGN));
		final var expr = assign.getParent();
		assertEquals(
				assign.getColumnNo(), expr.getColumnNo(), "EXPR must sit at the '=' for this test to be meaningful"
		);
		assertEquals(assign.getFirstChild().getColumnNo(), AstQuery.firstColumn(expr));
	}

	@Test
	public void testFirstColumnCommentToTheLeftOfTheDeclaration() throws Exception {
		assertSameWithAndWithoutComments(
				"class T {\n/*c*/\n\tvoid m() {\n\t}\n}",
				1,
				root -> AstQuery.firstColumn(requireNonNull(findFirst(root, TokenTypes.METHOD_DEF)))
		);
	}

	@Test
	public void testFirstColumnDeepTree() {
		assertEquals(DEEP_PLUS_COLUMN, AstQuery.firstColumn(deepPlusChain()));
	}

	@Test
	public void testFirstColumnFirstLineFromDescendant() throws Exception {
		final var ast = parseSource("class T {\n\tvoid f(int x) {\n\t\tx\n\t\t\t\t= 5;\n\t}\n}");
		final var assign = requireNonNull(findFirst(ast, TokenTypes.ASSIGN));
		final var expr = assign.getParent();
		assertEquals(4, expr.getLineNo(), "EXPR must sit on the '=' line for this test to be meaningful");
		assertEquals(2, AstQuery.firstColumn(expr));
	}

	@Test
	public void testFirstColumnIgnoresEarlierColumnsOnLaterLines() throws Exception {
		final var ast = parseSource("class T {\n\tvoid f() {\n\t\tg(\n1\n\t\t);\n\t}\n\tvoid g(int a) {}\n}");
		final var call = requireNonNull(findFirst(ast, TokenTypes.METHOD_CALL));
		assertEquals(2, AstQuery.firstColumn(call));
	}

	@Test
	public void testFirstLineAnnotationOnEarlierLine() throws Exception {
		final var ast = parseSource("class T {\n\t@Deprecated\n\tint x;\n}");
		final var varDef = requireNonNull(findFirst(ast, TokenTypes.VARIABLE_DEF));
		assertEquals(2, AstQuery.firstLine(varDef));
	}

	@Test
	public void testFirstLineAnnotationSameLine() throws Exception {
		final var ast = parseSource("class T {\n\t@Deprecated int x;\n}");
		final var varDef = requireNonNull(findFirst(ast, TokenTypes.VARIABLE_DEF));
		assertEquals(2, AstQuery.firstLine(varDef));
	}

	@Test
	public void testFirstLineBlockCommentBeforeDeclaration() throws Exception {
		assertSameWithAndWithoutComments(
				"class T {\n\t/* leading */\n\tvoid m() {\n\t}\n}",
				3,
				root -> AstQuery.firstLine(requireNonNull(findFirst(root, TokenTypes.METHOD_DEF)))
		);
	}

	@Test
	public void testFirstLineCommentBetweenModifiersAndType() throws Exception {
		assertSameWithAndWithoutComments(
				"class T {\n\tpublic\n\t/*c*/\n\tstatic int x;\n}",
				2,
				root -> AstQuery.firstLine(requireNonNull(findFirst(root, TokenTypes.VARIABLE_DEF)))
		);
	}

	@Test
	public void testFirstLineDeepTree() {
		assertEquals(1, AstQuery.firstLine(deepPlusChain()));
	}

	@Test
	public void testFirstLineGrandchildEarliest() throws Exception {
		final var ast = parseSource("@Deprecated\nclass T {\n\tvoid f() {}\n}");
		final var classDef = requireNonNull(findFirst(ast, TokenTypes.CLASS_DEF));
		assertEquals(1, AstQuery.firstLine(classDef));
	}

	@Test
	public void testFirstLineMultiLineMethodCall() throws Exception {
		final var ast = parseSource(
				"class T {\n\tvoid f() {\n\t\tg(\n\t\t\t1,\n\t\t\t2\n\t\t);\n\t}\n\tvoid g(int a, int b) {}\n}"
		);
		final var methodCall = requireNonNull(findFirst(ast, TokenTypes.METHOD_CALL));
		assertEquals(3, AstQuery.firstLine(methodCall));
	}

	@Test
	public void testFirstLineMultipleStackedAnnotations() throws Exception {
		final var ast = parseSource("class T {\n\t@Deprecated\n\t@SuppressWarnings(\"x\")\n\tint x;\n}");
		final var varDef = requireNonNull(findFirst(ast, TokenTypes.VARIABLE_DEF));
		assertEquals(2, AstQuery.firstLine(varDef));
	}

	@Test
	public void testFirstLineSameLine() throws Exception {
		final var ast = parseSource("class T { int x; }");
		final var varDef = requireNonNull(findFirst(ast, TokenTypes.VARIABLE_DEF));
		assertEquals(1, AstQuery.firstLine(varDef));
	}

	@Test
	public void testFirstLineSingleLeaf() throws Exception {
		final var ast = parseSource("class T { int x; }");
		final var ident = requireNonNull(findFirst(ast, TokenTypes.IDENT));
		assertEquals(ident.getLineNo(), AstQuery.firstLine(ident));
	}

	@Test
	public void testFirstLineSingleLineCommentBeforeDeclaration() throws Exception {
		assertSameWithAndWithoutComments(
				"class T {\n\t// leading\n\tvoid m() {\n\t}\n}",
				3,
				root -> AstQuery.firstLine(requireNonNull(findFirst(root, TokenTypes.METHOD_DEF)))
		);
	}

	@Test
	public void testGetMethodNameBareCall() throws Exception {
		final var ast = parseSource("class T { void foo() {} void f() { foo(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("foo", AstQuery.getMethodName(methodCall));
	}

	@Test
	public void testGetMethodNameDottedCall() throws Exception {
		final var ast = parseSource("class T { void f(String s) { s.trim(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("trim", AstQuery.getMethodName(methodCall));
	}

	@Test
	public void testHasModifierAbsent() throws Exception {
		final var varDef = requireNonNull(findFirst(parseSource("class T { int x; }"), TokenTypes.VARIABLE_DEF));
		assertFalse(AstQuery.hasModifier(varDef, TokenTypes.LITERAL_STATIC));
	}

	@Test
	public void testHasModifierPresent() throws Exception {
		final var varDef = requireNonNull(findFirst(parseSource("class T { static int x; }"), TokenTypes.VARIABLE_DEF));
		assertTrue(AstQuery.hasModifier(varDef, TokenTypes.LITERAL_STATIC));
	}

	@Test
	public void testHasModifierWithoutModifiersChild() throws Exception {
		final var ident = requireNonNull(findFirst(parseSource("class T { int x; }"), TokenTypes.IDENT));
		assertFalse(AstQuery.hasModifier(ident, TokenTypes.LITERAL_STATIC));
	}

	@MethodSource("hasSuppressWarningsProvider")
	@ParameterizedTest
	void testHasSuppressWarnings(@Nonnull String source, @Nonnull String key, boolean expected) throws Exception {
		final var ast = parseSource(source);
		final var classDef = requireNonNull(findFirst(ast, TokenTypes.CLASS_DEF));
		final var modifiers = classDef.findFirstToken(TokenTypes.MODIFIERS);
		assertEquals(expected, AstQuery.hasSuppressWarnings(modifiers, key));
	}

	@Test
	public void testIndexPositionsOnADescendantAnswersLikeTheWalk() throws Exception {
		final var root = parseSource(TWO_CLASSES_SOURCE);
		final var methodG = requireNonNull(findMethod(root, "g"));
		final var methodH = requireNonNull(findMethod(root, "h"));
		AstQuery.indexPositions(methodG);
		assertSame(
				methodH,
				AstQuery.findNodeAt(
						root,
						methodH.getLineNo() - 1,
						methodH.getColumnNo(),
						node -> node.getType() == TokenTypes.METHOD_DEF
				)
		);
		assertFalse(answeredFromIndex(methodG, requireNonNull(findFirst(methodG, TokenTypes.IDENT))));
	}

	@Test
	public void testIndexPositionsReplacesPreviousRegistration() throws Exception {
		final var first = parseSource(CALL_SOURCE);
		final var second = parseSource(CALL_SOURCE);
		AstQuery.indexPositions(first);
		AstQuery.indexPositions(second);
		assertFalse(answeredFromIndex(first, callee(first)));
		assertTrue(answeredFromIndex(second, callee(second)));
	}

	@Test
	public void testIndexPositionsSameRootKeepsTheBuiltIndex() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var callee = (DetailAstImpl) callee(root);
		final var column = callee.getColumnNo();
		AstQuery.indexPositions(root);
		assertSame(callee, AstQuery.findNodeAt(root, callee.getLineNo() - 1, column, node -> node == callee));
		callee.setLineNo(10_000);
		AstQuery.indexPositions(root);
		assertNull(AstQuery.findNodeAt(root, 9_999, column, node -> node == callee));
	}

	@ParameterizedTest
	@ValueSource(ints = {TokenTypes.EQUAL, TokenTypes.NOT_EQUAL, TokenTypes.LE, TokenTypes.GE,
			TokenTypes.METHOD_CALL, TokenTypes.INC, TokenTypes.DEC, TokenTypes.POST_INC, TokenTypes.POST_DEC,
			TokenTypes.LAND, TokenTypes.LITERAL_NEW, TokenTypes.IDENT})
	void testIsAssignmentOperatorFalse(int tokenType) {
		assertFalse(AstQuery.isAssignmentOperator(tokenType));
	}

	@ParameterizedTest
	@ValueSource(ints = {TokenTypes.ASSIGN, TokenTypes.BAND_ASSIGN, TokenTypes.BOR_ASSIGN,
			TokenTypes.BSR_ASSIGN, TokenTypes.BXOR_ASSIGN, TokenTypes.DIV_ASSIGN, TokenTypes.MINUS_ASSIGN,
			TokenTypes.MOD_ASSIGN, TokenTypes.PLUS_ASSIGN, TokenTypes.SL_ASSIGN, TokenTypes.SR_ASSIGN,
			TokenTypes.STAR_ASSIGN})
	void testIsAssignmentOperatorTrue(int tokenType) {
		assertTrue(AstQuery.isAssignmentOperator(tokenType));
	}

	@Test
	public void testIsEmptyBodyBlock() {
		final var method = findMethod(root(), "emptyBlock");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertTrue(AstQuery.isEmptyBody(slist));
	}

	@Test
	public void testIsEmptyBodyCommentOnlyBlockIsNotHardened() throws Exception {
		final var source = "class T { void m(int x) { if (x > 0) { /*only*/ } } }";
		assertTrue(
				AstQuery.isEmptyBody(
						requireNonNull(
								findFirst(findFirst(parseSource(source), TokenTypes.LITERAL_IF), TokenTypes.SLIST)
						)
				)
		);
		assertFalse(
				AstQuery.isEmptyBody(
						requireNonNull(
								findFirst(
										findFirst(parseSourceWithComments(source), TokenTypes.LITERAL_IF),
										TokenTypes.SLIST
								)
						)
				)
		);
	}

	@Test
	public void testIsEmptyBodyDefaultToken() throws Exception {
		final var ast = parseSource("class T { void f() { int x = 1; } }");
		final var varDef = findFirst(ast, TokenTypes.VARIABLE_DEF);
		assertFalse(AstQuery.isEmptyBody(varDef));
	}

	@Test
	public void testIsEmptyBodyNonEmpty() {
		final var method = findMethod(root(), "castAndResolve");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertFalse(AstQuery.isEmptyBody(slist));
	}

	@Test
	public void testIsEmptyBodyStatement() {
		final var method = findMethod(root(), "emptyStatement");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		final var ifNode = slist.findFirstToken(TokenTypes.LITERAL_IF);
		final var rparen = ifNode.findFirstToken(TokenTypes.RPAREN);
		final var body = rparen.getNextSibling();
		assertTrue(AstQuery.isEmptyBody(body));
	}

	@Test
	public void testIsPureDotChainOrIdentBareIdent() throws Exception {
		final var node = parseExprFirstChild("class T { int x; void f() { int a = x; } }");
		assertTrue(AstQuery.isPureDotChainOrIdent(node));
	}

	@Test
	public void testIsPureDotChainOrIdentChainWithComments() throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(Object a) { return a./*c*/b.c; } }",
				true,
				root -> AstQuery.isPureDotChainOrIdent(requireNonNull(findFirst(root, TokenTypes.DOT)))
		);
	}

	@Test
	public void testIsPureDotChainOrIdentClassLiteral() throws Exception {
		final var node = parseExprFirstChild("class T { Object x = String.class; }");
		assertFalse(AstQuery.isPureDotChainOrIdent(node));
	}

	@Test
	public void testIsPureDotChainOrIdentCommentBeforeTheChain() throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(Object a) { return /*c*/ a.b; } }",
				true,
				root -> AstQuery.isPureDotChainOrIdent(requireNonNull(findFirst(root, TokenTypes.DOT)))
		);
	}

	@Test
	public void testIsPureDotChainOrIdentCommentNodeItself() throws Exception {
		final var ast = parseSourceWithComments("class T { Object f(Object a) { return a./*c*/b; } }");
		assertFalse(AstQuery.isPureDotChainOrIdent(requireNonNull(findFirst(ast, TokenTypes.BLOCK_COMMENT_BEGIN))));
	}

	@Test
	public void testIsPureDotChainOrIdentDeepChain() throws Exception {
		final var node = parseExprFirstChild("class T { Object x = a.b.c.d; }");
		assertTrue(AstQuery.isPureDotChainOrIdent(node));
	}

	@Test
	public void testIsPureDotChainOrIdentNonDotNonIdent() throws Exception {
		final var node = parseExprFirstChild("class T { void g() {} void f() { Object a = g(); } }");
		assertFalse(AstQuery.isPureDotChainOrIdent(node));
	}

	@Test
	public void testIsPureDotChainOrIdentSimpleDot() throws Exception {
		final var node = parseExprFirstChild("class T { Object x = a.b; }");
		assertTrue(AstQuery.isPureDotChainOrIdent(node));
	}

	@Test
	public void testIsPureExpressionAssign() throws Exception {
		final var ast = parseSource("class T { void f(int x) { x = 1; } }");
		final var assign = findFirst(ast, TokenTypes.ASSIGN);
		assertFalse(AstQuery.isPureExpression(assign));
	}

	@Test
	public void testIsPureExpressionCharLiteral() throws Exception {
		final var node = parseExprFirstChild("class T { void f() { char a = 'x'; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@MethodSource("isPureExpressionCommentProvider")
	@ParameterizedTest
	void testIsPureExpressionComments(@Nonnull String source, boolean expected) throws Exception {
		assertSameWithAndWithoutComments(
				source,
				expected,
				root -> AstQuery.isPureExpression(
						requireNonNull(findFirst(findFirst(root, TokenTypes.LITERAL_RETURN), TokenTypes.EXPR))
				)
		);
	}

	@Test
	public void testIsPureExpressionDeepTree() {
		assertTrue(AstQuery.isPureExpression(deepDotChain()));
	}

	@Test
	public void testIsPureExpressionDot() throws Exception {
		final var node = parseExprFirstChild("class T { int x; void f() { int a = this.x; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionIdent() throws Exception {
		final var node = parseExprFirstChild("class T { int b; void f() { int a = b; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionIndexOp() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int[] arr) { int a = arr[0]; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionLiteralFalse() throws Exception {
		final var ast = parseSource("class T { void f() { var x = false; } }");
		final var lit = findFirst(ast, TokenTypes.LITERAL_FALSE);
		assertTrue(AstQuery.isPureExpression(lit));
	}

	@Test
	public void testIsPureExpressionLiteralNull() throws Exception {
		final var ast = parseSource("class T { void f() { Object x = null; } }");
		final var lit = findFirst(ast, TokenTypes.LITERAL_NULL);
		assertTrue(AstQuery.isPureExpression(lit));
	}

	@Test
	public void testIsPureExpressionLiteralTrue() throws Exception {
		final var ast = parseSource("class T { void f() { var x = true; } }");
		final var lit = findFirst(ast, TokenTypes.LITERAL_TRUE);
		assertTrue(AstQuery.isPureExpression(lit));
	}

	@Test
	public void testIsPureExpressionMethodCall() throws Exception {
		final var node = parseExprFirstChild("class T { void f() { int a = foo(); } int foo() { return 0; } }");
		assertFalse(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionNewObject() throws Exception {
		final var node = parseExprFirstChild("class T { void f() { Object a = new Object(); } }");
		assertFalse(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionNumDouble() throws Exception {
		final var ast = parseSource("class T { void f() { double x = 1.0d; } }");
		final var num = findFirst(ast, TokenTypes.NUM_DOUBLE);
		assertTrue(AstQuery.isPureExpression(num));
	}

	@Test
	public void testIsPureExpressionNumFloat() throws Exception {
		final var ast = parseSource("class T { void f() { var x = 1.0f; } }");
		final var num = findFirst(ast, TokenTypes.NUM_FLOAT);
		assertTrue(AstQuery.isPureExpression(num));
	}

	@Test
	public void testIsPureExpressionNumInt() throws Exception {
		final var node = parseExprFirstChild("class T { void f() { int a = 42; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionNumLong() throws Exception {
		final var ast = parseSource("class T { void f() { var x = 1L; } }");
		final var num = findFirst(ast, TokenTypes.NUM_LONG);
		assertTrue(AstQuery.isPureExpression(num));
	}

	@Test
	public void testIsPureExpressionPostDecrement() throws Exception {
		final var ast = parseSource("class T { void f(int x) { x--; } }");
		final var postDec = findFirst(ast, TokenTypes.POST_DEC);
		assertFalse(AstQuery.isPureExpression(postDec));
	}

	@Test
	public void testIsPureExpressionPostIncrement() throws Exception {
		final var ast = parseSource("class T { void f(int x) { x++; } }");
		final var postInc = findFirst(ast, TokenTypes.POST_INC);
		assertFalse(AstQuery.isPureExpression(postInc));
	}

	@Test
	public void testIsPureExpressionPreDecrement() throws Exception {
		final var ast = parseSource("class T { void f(int x) { --x; } }");
		final var preDec = findFirst(ast, TokenTypes.DEC);
		assertFalse(AstQuery.isPureExpression(preDec));
	}

	@Test
	public void testIsPureExpressionPreIncrement() throws Exception {
		final var ast = parseSource("class T { void f(int x) { ++x; } }");
		final var preInc = findFirst(ast, TokenTypes.INC);
		assertFalse(AstQuery.isPureExpression(preInc));
	}

	@Test
	public void testIsPureExpressionStringLiteral() throws Exception {
		final var node = parseExprFirstChild("class T { void f() { String a = \"hello\"; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionSuper() throws Exception {
		final var ast = parseSource("class T extends S { void f() { Object a = super.x; } }");
		final var literalSuper = findFirst(ast, TokenTypes.LITERAL_SUPER);
		assertTrue(AstQuery.isPureExpression(literalSuper));
	}

	@Test
	public void testIsPureExpressionThis() throws Exception {
		final var ast = parseSource("class T { void f() { Object a = this; } }");
		final var literalThis = findFirst(ast, TokenTypes.LITERAL_THIS);
		assertTrue(AstQuery.isPureExpression(literalThis));
	}

	@Test
	public void testIsPureExpressionUnaryMinus() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int a) { int b = -a; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsPureExpressionUnaryPlus() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int a) { int b = +a; } }");
		assertTrue(AstQuery.isPureExpression(node));
	}

	@Test
	public void testIsSideEffectFreeDeepTree() {
		assertTrue(AstQuery.isSideEffectFree(deepDotChain()));
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"foo()", "a && foo()", "new boolean[]{foo()}[0]", "new Object() instanceof String", "++i > 0", "i++ > 0", "i-- > 0", "--i > 0", "flag = other", "flag &= other", "flag |= other", "flag ^= other", "(x += 1) > 0", "(x -= 1) > 0", "(x *= 2) > 0", "(x /= 2) > 0", "(x %= 2) > 0", "(x <<= 1) > 0", "(x >>= 1) > 0", "(x >>>= 1) > 0", "arr[i]++ > 0", "(new boolean[size()])[0]", "func(new boolean[]{a})", "(new String[]{s})[0].isEmpty()"}
	)
	void testIsSideEffectFreeFalse(@Nonnull String cond) throws Exception {
		final var ast = parseSource(
				"class T { void f(int i, int x, int n, int[] arr, boolean a, boolean b, boolean c, boolean flag, boolean other, Object obj, String s) { if (" + cond + ") {} } }"
		);
		assertFalse(AstQuery.isSideEffectFree(findFirst(ast, TokenTypes.EXPR)));
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"a", "a && b", "x > 0", "i % x > 0", "arr.length > 0", "(boolean) obj", "!flag", "(a || b) && c", "new boolean[]{a}[0]", "obj instanceof String p", "a ? b : c", "(new int[]{x})[0]++ > 0", "--(new int[]{x})[0] > 0", "++(new int[]{x})[0] > 0", "(new int[]{x})[0]-- > 0", "(new boolean[n])[0]"}
	)
	void testIsSideEffectFreeTrue(@Nonnull String cond) throws Exception {
		final var ast = parseSource(
				"class T { void f(int i, int x, int n, int[] arr, boolean a, boolean b, boolean c, boolean flag, boolean other, Object obj, String s) { if (" + cond + ") {} } }"
		);
		assertTrue(AstQuery.isSideEffectFree(findFirst(ast, TokenTypes.EXPR)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"1", "1L", "1.0", "1.0f", "0x1", "0b1", ".1", "0x1p0", "0x0f", "0x0d", "0x000D", "0x0_F",
			"0x0E_0", "0X0F", "0x0FL", "0_1", "07", "1e-3", "0x1p-1", "0x0.8p0", "4.9e-324", "1.4e-45f", "0x1p-1074",
			"2147483648", "0B1", "0b1L", "1f", "1.f", "1.F", "1.0d", "1.0D", "1.", ".1f", "1.0e+0", "1.0e-0"})
	void testIsZeroLiteralFalse(@Nonnull String literal) throws Exception {
		assertFalse(isZeroLiteral(literal));
	}

	@ParameterizedTest
	@ValueSource(strings = {"-0x0F", "-0x0D", "-0x0E0", "-0x0E0L", "-1e5", "-2147483648", "-9223372036854775808L"})
	void testIsZeroLiteralNegativeNonZero(@Nonnull String literal) throws Exception {
		assertSignedLiteral(literal, TokenTypes.UNARY_MINUS, false);
	}

	@ParameterizedTest
	@ValueSource(strings = {"-0", "-0L", "-0.0", "-0.0f", "-0f", "-0.0d", "-0.", "-.0", "-0x0",
			"-0X0", "-0x0L", "-0b0", "-0B0", "-0b0L", "-0_0", "-0.0e0", "-0.0e+0", "-0.0e-0", "-0e5", "-0x0p1", "-00",
			"-0.f"})
	void testIsZeroLiteralNegativeZero(@Nonnull String literal) throws Exception {
		assertSignedLiteral(literal, TokenTypes.UNARY_MINUS, true);
	}

	@Test
	public void testIsZeroLiteralNonNumericToken() throws Exception {
		final var ast = parseSource("class T { void f() { var x = true; } }");
		final var literalTrue = findFirst(ast, TokenTypes.LITERAL_TRUE);
		assertFalse(AstQuery.isZeroLiteral(literalTrue));
	}

	@ParameterizedTest
	@ValueSource(strings = {"+0", "+0x0", "+0.0f"})
	void testIsZeroLiteralPositiveSignZero(@Nonnull String literal) throws Exception {
		assertSignedLiteral(literal, TokenTypes.UNARY_PLUS, true);
	}

	@CsvSource({
			"0F, 0x0F",
			"0D, 0x0D",
			"0E0, 0x0E0",
			"0E0F, 0x0E0F",
			"0b0, 0x0b0",
			"0x00L, 0x0E0L",
			"0x0p0F, 0x00F",
			"0x0p00, 0x0e00",
			"0e5, 1e5",
			"0x0p1, 0x1p1",
			"0.0e1, 0.1e1",
			"0x0P5D, 0x1P5D",
			"00, 01",
			"00L, 01L",
			"0x0l, 0x1l"
	})
	@ParameterizedTest
	void testIsZeroLiteralRadixBoundary(@Nonnull String zero, @Nonnull String nonZero) throws Exception {
		assertTrue(isZeroLiteral(zero));
		assertFalse(isZeroLiteral(nonZero));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "0L", "0.0", "0.0f", "0f", "0.0d", "0.", ".0", "0x0", "0X0",
			"0x0L", "0b0", "0B0", "0b0L", "0_0", "0.0e0", "0.0e+0", "0.0e-0", "0.0E0", "0x0p0",
			"0X0P0", "0x0.0p0f", "0.0E1", "0e5f", "0x0p5F", "0.0e-5", "0.e5", "0E0D", "0x00", "0_0L", "0x0_0", "0d",
			"00f", "0x0p-0", "0x0.0p0d", "0l", "0b0l", "0X0L", "0x0000000000000000000", "0.f", "0.F", "0.0F", ".0f",
			".0F", "0.0D", "0.D", ".0D"})
	void testIsZeroLiteralTrue(@Nonnull String literal) throws Exception {
		assertTrue(isZeroLiteral(literal));
	}

	@Test
	public void testLastLineDeepTree() {
		assertEquals(DEEP_CHAIN + 1, AstQuery.lastLine(deepPlusChain()));
	}

	@Test
	public void testLastLineIsUnaffectedByComments() throws Exception {
		assertSameWithAndWithoutComments(
				"class T {\n\tvoid m() {\n\t\t/*c*/\n\t}\n}",
				4,
				root -> AstQuery.lastLine(requireNonNull(findFirst(root, TokenTypes.METHOD_DEF)))
		);
	}

	@Test
	public void testLastLineMultiLine() {
		final var method = findMethod(root(), "multiLine");
		assertEquals(42, AstQuery.lastLine(method));
	}

	@Test
	public void testLastLineMultiLineAnnotation() throws Exception {
		final var ast = parseSource("class T {\n\t@SuppressWarnings(\n\t\t\t\"x\"\n\t)\n\tint y;\n}");
		final var annotation = requireNonNull(findFirst(ast, TokenTypes.ANNOTATION));
		assertEquals(4, AstQuery.lastLine(annotation));
	}

	@Test
	public void testLastLineMultiLineMethodCall() throws Exception {
		final var ast = parseSource(
				"class T {\n\tvoid f() {\n\t\tg(\n\t\t\t1,\n\t\t\t2\n\t\t);\n\t}\n\tvoid g(int a, int b) {}\n}"
		);
		final var methodCall = requireNonNull(findFirst(ast, TokenTypes.METHOD_CALL));
		assertEquals(6, AstQuery.lastLine(methodCall));
	}

	@Test
	public void testLastLineNestedClass() throws Exception {
		final var ast = parseSource("class T {\n\tclass U {\n\t\tint a;\n\t\tint b;\n\t}\n}");
		final var outer = requireNonNull(findFirst(ast, TokenTypes.CLASS_DEF));
		assertEquals(6, AstQuery.lastLine(outer));
	}

	@Test
	public void testLastLineSameLineTie() throws Exception {
		final var ast = parseSource("class T { void f() { int x; } }");
		final var method = requireNonNull(findFirst(ast, TokenTypes.METHOD_DEF));
		assertEquals(1, AstQuery.lastLine(method));
	}

	@Test
	public void testLastLineSingleLine() {
		final var method = findMethod(root(), "emptyBlock");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		final var rcurly = slist.findFirstToken(TokenTypes.RCURLY);
		assertEquals(rcurly.getLineNo(), AstQuery.lastLine(slist));
	}

	@Test
	public void testNodePositionIndexBuiltFromALeaf() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var callee = callee(root);
		final var arguments = requireNonNull(callee.getNextSibling());
		final var index = new NodePositionIndex(callee);
		assertSame(callee, index.find(callee.getLineNo() - 1, callee.getColumnNo(), node -> true));
		assertNull(index.find(arguments.getLineNo() - 1, arguments.getColumnNo(), node -> true));
	}

	@Test
	public void testNodePositionIndexBuiltFromSubtreeExcludesSiblingsAndAncestors() throws Exception {
		final var root = parseSource("class A { void g() {} void h() {} }");
		final var classA = requireNonNull(findFirst(root, TokenTypes.CLASS_DEF));
		final var methodG = requireNonNull(findMethod(root, "g"));
		final var methodH = requireNonNull(findMethod(root, "h"));
		final var bodyOfG = requireNonNull(methodG.findFirstToken(TokenTypes.SLIST));
		final var index = new NodePositionIndex(methodG);
		assertNull(index.find(methodH.getLineNo() - 1, methodH.getColumnNo(), node -> true));
		assertNull(index.find(classA.getLineNo() - 1, classA.getColumnNo(), node -> true));
		assertSame(
				bodyOfG,
				index.find(bodyOfG.getLineNo() - 1, bodyOfG.getColumnNo(), node -> node.getType() == TokenTypes.SLIST)
		);
	}

	@Test
	public void testPositionIndexIsThreadConfined() throws Exception {
		final var root = parseSource(CALL_SOURCE);
		final var other = parseSource(CALL_SOURCE);
		final var callee = (DetailAstImpl) callee(root);
		final var column = callee.getColumnNo();
		AstQuery.indexPositions(root);
		assertSame(callee, AstQuery.findNodeAt(root, callee.getLineNo() - 1, column, node -> node == callee));
		callee.setLineNo(10_000);
		final var seenByOther = new AtomicReference<DetailAST>();
		final var thread = new Thread(() -> {
			seenByOther.set(AstQuery.findNodeAt(root, 9_999, column, node -> node == callee));
			AstQuery.clearPositionIndex();
			AstQuery.indexPositions(other);
		});
		thread.start();
		thread.join();
		assertSame(callee, seenByOther.get());
		assertNull(AstQuery.findNodeAt(root, 9_999, column, node -> node == callee));
	}

	@MethodSource("rebindsAFollowingElseProvider")
	@ParameterizedTest
	void testRebindsAFollowingElse(@Nonnull String statement, boolean expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { void m(boolean a, boolean c) { if (a) " + statement + " else y(); } }",
				expected,
				root -> AstQuery.rebindsAFollowingElse(requireNonNull(
						findFirst(requireNonNull(findFirst(root, TokenTypes.LITERAL_IF)), TokenTypes.SLIST)
				))
		);
	}

	@Test
	public void testRebindsAFollowingElseAtRootReturnsFalse() throws Exception {
		final var root = parseSource("class T { void m(boolean a) { if (a) x(); else y(); } }");
		assertNull(root.getParent(), "the parsed root must have no parent for this test to be meaningful");
		assertFalse(AstQuery.rebindsAFollowingElse(root));
	}

	@Test
	public void testSingleExpressionStatementBody() throws Exception {
		final var exprBody = findFirst(parseSource("class C { Runnable r = () -> { foo(); }; }"), TokenTypes.SLIST);
		assertEquals(TokenTypes.EXPR, AstQuery.singleExpressionStatementBody(exprBody).getType());
		final var returnBody = findFirst(parseSource("class C { Runnable r = () -> { return; }; }"), TokenTypes.SLIST);
		assertNull(AstQuery.singleExpressionStatementBody(returnBody));
		final var multiBody = findFirst(parseSource("class C { Runnable r = () -> { a(); b(); }; }"), TokenTypes.SLIST);
		assertNull(AstQuery.singleExpressionStatementBody(multiBody));
	}

	@MethodSource("unwrapSingleStatementBlockCommentProvider")
	@ParameterizedTest
	void testSingleExpressionStatementBodyComments(@Nonnull String body, boolean unwrappable) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { void m(int x) { if (x > 0) " + body + " } }",
				unwrappable ? "x1" : null,
				root -> {
					final var single = AstQuery.singleExpressionStatementBody(
							requireNonNull(
									findFirst(requireNonNull(findFirst(root, TokenTypes.LITERAL_IF)), TokenTypes.SLIST)
							)
					);
					return single == null ? null : AstDisplay.displayText(single);
				}
		);
	}

	@Test
	public void testTypeParameterCountFromDirectClassDef() throws Exception {
		final var generic = requireNonNull(findFirst(parseSource("class T<A, B> {}"), TokenTypes.CLASS_DEF));
		assertEquals(2, AstQuery.typeParameterCount(generic));
		final var plain = requireNonNull(findFirst(parseSource("class T {}"), TokenTypes.CLASS_DEF));
		assertEquals(0, AstQuery.typeParameterCount(plain));
	}

	@Test
	public void testUnwrapParensAndExprExprWrapper() throws Exception {
		final var assign = findFirst(parseSource("class T { Object x = a; }"), TokenTypes.ASSIGN);
		final var unwrapped = AstQuery.unwrapParensAndExpr(requireNonNull(assign).getFirstChild());
		assertEquals(TokenTypes.IDENT, requireNonNull(unwrapped).getType());
		assertEquals("a", unwrapped.getText());
	}

	@Test
	public void testUnwrapParensAndExprFromEndNestedParens() throws Exception {
		final var land = findFirst(
				parseSource("class T { boolean f(boolean a, boolean b) { return a && (((b))); } }"), TokenTypes.LAND
		);
		final var unwrapped = AstQuery.unwrapParensAndExprFromEnd(requireNonNull(land).getLastChild());
		assertEquals(TokenTypes.IDENT, requireNonNull(unwrapped).getType());
		assertEquals("b", unwrapped.getText());
	}

	@Test
	public void testUnwrapParensAndExprFromEndNonWrapper() throws Exception {
		final var operand = requireNonNull(
				findFirst(
						parseSource("class T { boolean f(boolean a, boolean b) { return a && b; } }"), TokenTypes.LAND
				)
		).getLastChild();
		assertSame(operand, AstQuery.unwrapParensAndExprFromEnd(operand));
	}

	@Test
	public void testUnwrapParensAndExprFromEndNull() {
		assertNull(AstQuery.unwrapParensAndExprFromEnd(null));
	}

	@Test
	public void testUnwrapParensAndExprFromEndParenOperand() throws Exception {
		final var land = findFirst(
				parseSource("class T { boolean f(boolean a, boolean b) { return a && (b); } }"), TokenTypes.LAND
		);
		final var unwrapped = AstQuery.unwrapParensAndExprFromEnd(requireNonNull(land).getLastChild());
		assertEquals(TokenTypes.IDENT, requireNonNull(unwrapped).getType());
		assertEquals("b", unwrapped.getText());
	}

	@Test
	public void testUnwrapParensAndExprNestedParens() throws Exception {
		final var assign = findFirst(parseSource("class T { Object x = (((a))); }"), TokenTypes.ASSIGN);
		final var unwrapped = AstQuery.unwrapParensAndExpr(requireNonNull(assign).getFirstChild());
		assertEquals(TokenTypes.IDENT, requireNonNull(unwrapped).getType());
		assertEquals("a", unwrapped.getText());
	}

	@Test
	public void testUnwrapParensAndExprNonWrapper() throws Exception {
		final var ident = findFirst(parseSource("class T { Object x = a; }"), TokenTypes.IDENT);
		assertEquals(ident, AstQuery.unwrapParensAndExpr(ident));
	}

	@Test
	public void testUnwrapParensAndExprNull() {
		assertNull(AstQuery.unwrapParensAndExpr(null));
	}

	@Test
	public void testUnwrapParensAndExprParen() throws Exception {
		final var assign = findFirst(parseSource("class T { Object x = (a); }"), TokenTypes.ASSIGN);
		final var unwrapped = AstQuery.unwrapParensAndExpr(requireNonNull(assign).getFirstChild());
		assertEquals(TokenTypes.IDENT, requireNonNull(unwrapped).getType());
		assertEquals("a", unwrapped.getText());
	}

	@MethodSource("unwrapSingleStatementBlockCommentProvider")
	@ParameterizedTest
	void testUnwrapSingleStatementBlockComments(@Nonnull String body, boolean unwrappable) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { void m(int x) { if (x > 0) " + body + " } }",
				unwrappable ? TokenTypes.EXPR : null,
				root -> {
					final var single = AstQuery.unwrapSingleStatementBlock(
							requireNonNull(
									findFirst(requireNonNull(findFirst(root, TokenTypes.LITERAL_IF)), TokenTypes.SLIST)
							)
					);
					return single == null ? null : single.getType();
				}
		);
	}

	@Test
	public void testUnwrapSingleStatementBlockEmpty() throws Exception {
		final var ast = parseSource("class T { void f() {} }");
		final var slist = findMethod(ast, "f").findFirstToken(TokenTypes.SLIST);
		assertNull(AstQuery.unwrapSingleStatementBlock(slist));
	}

	@Test
	public void testUnwrapSingleStatementBlockMultiStatement() throws Exception {
		final var ast = parseSource("class T { void g() {} void f() { g(); g(); } }");
		final var slist = findMethod(ast, "f").findFirstToken(TokenTypes.SLIST);
		assertNull(AstQuery.unwrapSingleStatementBlock(slist));
	}

	@Test
	public void testUnwrapSingleStatementBlockNonSlist() throws Exception {
		final var ast = parseSource("class T { void g() {} void f() { g(); } }");
		final var expr = findFirst(findMethod(ast, "f"), TokenTypes.EXPR);
		assertEquals(expr, AstQuery.unwrapSingleStatementBlock(expr));
	}

	@Test
	public void testUnwrapSingleStatementBlockSingleStatement() throws Exception {
		final var ast = parseSource("class T { void g() {} void f() { g(); } }");
		final var slist = findMethod(ast, "f").findFirstToken(TokenTypes.SLIST);
		final var unwrapped = AstQuery.unwrapSingleStatementBlock(slist);
		assertEquals(TokenTypes.EXPR, requireNonNull(unwrapped).getType());
	}
}