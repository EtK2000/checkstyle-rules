package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ast.AstTestSupport.assertSameWithAndWithoutComments;
import static com.etk2000.checkstyle.ast.AstTestSupport.findFirst;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseExprFirstChild;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSource;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSourceWithComments;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import javax.annotation.Nonnull;

public class AstDisplayTest {
	@Nonnull
	private static String castOf(@Nonnull String source) throws Exception {
		return AstDisplay.displayText(requireNonNull(findFirst(parseSource(source), TokenTypes.TYPECAST)));
	}

	private static Stream<Arguments> displayTextBinaryProvider() {
		return Stream.of(
				Arguments.of("&", TokenTypes.BAND),
				Arguments.of("|", TokenTypes.BOR),
				Arguments.of(">>>", TokenTypes.BSR),
				Arguments.of("^", TokenTypes.BXOR),
				Arguments.of("/", TokenTypes.DIV),
				Arguments.of("==", TokenTypes.EQUAL),
				Arguments.of(">=", TokenTypes.GE),
				Arguments.of(">", TokenTypes.GT),
				Arguments.of("&&", TokenTypes.LAND),
				Arguments.of("<=", TokenTypes.LE),
				Arguments.of("||", TokenTypes.LOR),
				Arguments.of("<", TokenTypes.LT),
				Arguments.of("-", TokenTypes.MINUS),
				Arguments.of("%", TokenTypes.MOD),
				Arguments.of("!=", TokenTypes.NOT_EQUAL),
				Arguments.of("+", TokenTypes.PLUS),
				Arguments.of("<<", TokenTypes.SL),
				Arguments.of(">>", TokenTypes.SR),
				Arguments.of("*", TokenTypes.STAR)
		);
	}

	private static Stream<Arguments> displayTextCommentProvider() {
		return Stream.of(
				Arguments.of("class T { Object f(Object a) { return a.b; } }", "a.b"),
				Arguments.of("class T { Object f(Object a) { return a./*c*/b; } }", "a.b"),
				Arguments.of("class T { Object f(Object a) { return a.\n// c\nb; } }", "a.b"),
				Arguments.of("class T { Object f(Object a) { return /*c*/ a.b; } }", "a.b"),
				Arguments.of("class T { int f(int x, int y) { return x + /* c */ y; } }", "x + y"),
				Arguments.of("class T { int f(int x, int y) { return x /* c */ + y; } }", "x + y"),
				Arguments.of("class T { int f(int x, int y) { return x // c\n+ y; } }", "x + y"),
				Arguments.of("class T { int f(int[] arr, int i) { return arr[/*c*/ i]; } }", "arr[i]"),
				Arguments.of("class T { int g(int x) { return g(/*c*/ x); } }", "g(x)"),
				Arguments.of("class T { int g(int x, int y) { return g(x /*c*/, y); } }", "g(x, y)"),
				Arguments.of("class T { Object f(Object obj) { return (String) /*c*/ obj; } }", "(String) obj"),
				Arguments.of("class T { Object f(Object obj) { return (/*c*/ String) obj; } }", "(String) obj"),
				Arguments.of("class T { int f(int a, int b) { return a /*c*/ > b ? a : b; } }", "a > b ? a : b"),
				Arguments.of("class T { int f(int a, int b) { return a > b ? /*c*/ a : b; } }", "a > b ? a : b"),
				Arguments.of("class T { int f(int a, int b) { return a > b ? a : /*c*/ b; } }", "a > b ? a : b"),
				Arguments.of("class T { boolean f(boolean a) { return !/*c*/a; } }", "!a"),
				Arguments.of("class T { int f(int a) { return -/*c*/a; } }", "-a")
		);
	}

	private static Stream<Arguments> displayTextLiteralNewProvider() {
		return Stream.of(
				Arguments.of("class T { Object x = new Foo(); }", "new Foo()"),
				Arguments.of("class T { Object x = new Foo(a); }", "new Foo(a)"),
				Arguments.of("class T { Object x = new Foo(a, b); }", "new Foo(a, b)"),
				Arguments.of("class T { Object x = new pkg.Foo(); }", "new pkg.Foo()"),
				Arguments.of("class T { Object x = new Foo(new Bar()); }", "new Foo(new Bar())"),
				Arguments.of("class T { Object x = new Foo(a + b); }", "new Foo(a + b)")
		);
	}

	private static Stream<Arguments> displayTextMethodCallProvider() {
		return Stream.of(
				Arguments.of("class T { Object x = foo(); }", "foo()"),
				Arguments.of("class T { Object x = foo(a); }", "foo(a)"),
				Arguments.of("class T { Object x = foo( a ,b ); }", "foo(a, b)"),
				Arguments.of("class T { Object x = foo(a, b, c); }", "foo(a, b, c)"),
				Arguments.of("class T { Object x = getList(a, b); }", "getList(a, b)"),
				Arguments.of("class T { Object x = Math.min(a, b); }", "Math.min(a, b)"),
				Arguments.of("class T { Object x = map.values(); }", "map.values()"),
				Arguments.of("class T { Object x = this.foo(); }", "this.foo()"),
				Arguments.of("class T { Object x = super.toString(); }", "super.toString()"),
				Arguments.of("class T { Object x = a.b().c(); }", "a.b().c()"),
				Arguments.of("class T { Object x = arr[0].toString(); }", "arr[0].toString()"),
				Arguments.of("class T { Object x = f(g(x)); }", "f(g(x))"),
				Arguments.of("class T { Object x = Math.min(hi, foo(a, b)); }", "Math.min(hi, foo(a, b))"),
				Arguments.of("class T { Object x = a + foo(b); }", "a + foo(b)"),
				Arguments.of("class T { Object x = arr[foo(i)]; }", "arr[foo(i)]"),
				Arguments.of("class T { Object x = !foo(); }", "!foo()"),
				Arguments.of("class T { Object x = foo(\"a\", \"b\"); }", "foo(\"a\", \"b\")"),
				Arguments.of("class T { Object x = foo(1, 2); }", "foo(1, 2)"),
				Arguments.of("class T { Object x = foo(a + b); }", "foo(a + b)"),
				Arguments.of("class T { Object x = foo(a, b + c); }", "foo(a, b + c)"),
				Arguments.of("class T { Object x = f(g()); }", "f(g())")
		);
	}

	private static Stream<Arguments> displayTextParenProvider() {
		return Stream.of(
				Arguments.of("(i) > j", "(i) > j"),
				Arguments.of("i > (j)", "i > (j)"),
				Arguments.of("(i) > (j)", "(i) > (j)"),
				Arguments.of("i > ((j))", "i > ((j))"),
				Arguments.of("((i)) > ((j))", "((i)) > ((j))"),
				Arguments.of("arr[((i))]", "arr[((i))]"),
				Arguments.of("((o)).toString()", "((o)).toString()"),
				Arguments.of("((i > j)) ? ((a)) : ((b))", "((i > j)) ? ((a)) : ((b))"),
				Arguments.of("(i) & (j)", "(i) & (j)"),
				Arguments.of("(i) | (j)", "(i) | (j)"),
				Arguments.of("(i) >>> (j)", "(i) >>> (j)"),
				Arguments.of("(i) ^ (j)", "(i) ^ (j)"),
				Arguments.of("(i) / (j)", "(i) / (j)"),
				Arguments.of("(i) == (j)", "(i) == (j)"),
				Arguments.of("(i) >= (j)", "(i) >= (j)"),
				Arguments.of("(p) && (p)", "(p) && (p)"),
				Arguments.of("(i) <= (j)", "(i) <= (j)"),
				Arguments.of("(p) || (p)", "(p) || (p)"),
				Arguments.of("(i) < (j)", "(i) < (j)"),
				Arguments.of("(i) - (j)", "(i) - (j)"),
				Arguments.of("(i) % (j)", "(i) % (j)"),
				Arguments.of("(i) != (j)", "(i) != (j)"),
				Arguments.of("(i) + (j)", "(i) + (j)"),
				Arguments.of("(i) << (j)", "(i) << (j)"),
				Arguments.of("(i) >> (j)", "(i) >> (j)"),
				Arguments.of("((i)) > j", "((i)) > j"),
				Arguments.of("(i + j) * i", "(i + j) * i"),
				Arguments.of("i * (i + j)", "i * (i + j)"),
				Arguments.of("!(p)", "!(p)"),
				Arguments.of("!((p))", "!((p))"),
				Arguments.of("~(i)", "~(i)"),
				Arguments.of("-(i)", "-(i)"),
				Arguments.of("-((i))", "-((i))"),
				Arguments.of("+(i)", "+(i)"),
				Arguments.of("(arr).length", "(arr).length"),
				Arguments.of("((arr)).length", "((arr)).length"),
				Arguments.of("(arr)[i]", "(arr)[i]"),
				Arguments.of("arr[(i)]", "arr[(i)]"),
				Arguments.of("(arr)[(i)]", "(arr)[(i)]"),
				Arguments.of("((arr))[i]", "((arr))[i]"),
				Arguments.of("(o).toString()", "(o).toString()"),
				Arguments.of("String.valueOf((i))", "String.valueOf((i))"),
				Arguments.of("(String) (o)", "(String) (o)"),
				Arguments.of("(String) ((o))", "(String) ((o))"),
				Arguments.of("(i > j) ? a : b", "(i > j) ? a : b"),
				Arguments.of("i > j ? (a) : b", "i > j ? (a) : b"),
				Arguments.of("i > j ? a : (b)", "i > j ? a : (b)"),
				Arguments.of("(i > j) ? (a) : (b)", "(i > j) ? (a) : (b)"),
				Arguments.of("(i + j)", "(i + j)"),
				Arguments.of("((i + j))", "((i + j))"),
				Arguments.of("i > j", "i > j"),
				Arguments.of("arr[i]", "arr[i]"),
				Arguments.of("String.valueOf(i)", "String.valueOf(i)"),
				Arguments.of("(String) o", "(String) o")
		);
	}

	private static Stream<Arguments> displayTextPrefixUnaryProvider() {
		return Stream.of(
				Arguments.of("~", TokenTypes.BNOT),
				Arguments.of("!", TokenTypes.LNOT)
		);
	}

	/**
	 * The render reaches a file as code through the collapse hint, so this is a correctness row
	 * rather than a formatting one.
	 */
	private static Stream<Arguments> displayTextTypeDistinctProvider() {
		return Stream.of(
				Arguments.of("a.BC", "aB.C"),
				Arguments.of("Comparable<Integer>", "Comparable<? extends Number>"),
				Arguments.of("int[]", "int[][]"),
				Arguments.of("List<? extends Number>", "List<? super Number>"),
				Arguments.of("List<@A String>", "List<String>"),
				Arguments.of("List<String>", "List<Integer>")
		);
	}

	private static Stream<Arguments> displayTextTypeProvider() {
		return Stream.of(
				Arguments.of("Comparable<Comparable<? super Integer>> f", "Comparable<Comparable<? super Integer>>"),
				Arguments.of("int @A [] @B [] f", "int @A [] @B []"),
				Arguments.of("int f", "int"),
				Arguments.of("int f[]", "int[]"),
				Arguments.of("int[] f", "int[]"),
				Arguments.of("int[] f[]", "int[][]"),
				Arguments.of("java.lang.@A String f", "java.lang.@A String"),
				Arguments.of("java.util.List f", "java.util.List"),
				Arguments.of("java.util.List<String> f", "java.util.List<String>"),
				Arguments.of("List< ? > f", "List<?>"),
				Arguments.of("List<? extends @A Number> f", "List<? extends @A Number>"),
				Arguments.of("List<? extends Number> f", "List<? extends Number>"),
				Arguments.of("List<? super @A Number> f", "List<? super @A Number>"),
				Arguments.of("List<? super a.B> f", "List<? super a.B>"),
				Arguments.of("List<@A ?> f", "List<@A ?>"),
				Arguments.of("List<@A String> f", "List<@A String>"),
				Arguments.of("List<@A(1) String> f", "List<@A(value=1) String>"),
				Arguments.of("List<@A(value = 1) String> f", "List<@A(value=1) String>"),
				Arguments.of("List<@a.B String> f", "List<@a.B String>"),
				Arguments.of("List<String> f", "List<String>"),
				Arguments.of("List<String>[] f", "List<String>[]"),
				Arguments.of("Map<String, List<int[]>> f", "Map<String, List<int[]>>"),
				Arguments.of("Map<String,Integer> f", "Map<String, Integer>"),
				Arguments.of("Outer . /*c*/ Inner f", "Outer.Inner"),
				Arguments.of("Outer.@A @B Inner f", "Outer.@A @B Inner"),
				Arguments.of("Outer<String>.Inner<Integer> f", "Outer<String>.Inner<Integer>"),
				Arguments.of("String @A [] f", "String @A []"),
				Arguments.of("String f", "String")
		);
	}

	private static Stream<Arguments> displayTextUnaryFusionProvider() {
		return Stream.of(
				Arguments.of("- -i", "- -i"),
				Arguments.of("- - -i", "- - -i"),
				Arguments.of("+ +i", "+ +i"),
				Arguments.of("- --i", "- --i"),
				Arguments.of("+ ++i", "+ ++i"),
				Arguments.of("- +i", "-+i"),
				Arguments.of("+ -i", "+-i"),
				Arguments.of("-(-i)", "-(-i)"),
				Arguments.of("+(+i)", "+(+i)"),
				Arguments.of("-(--i)", "-(--i)"),
				Arguments.of("+(++i)", "+(++i)"),
				Arguments.of("-i", "-i"),
				Arguments.of("+i", "+i")
		);
	}

	@Nonnull
	private static String fieldTypeOf(@Nonnull String field) throws Exception {
		return AstDisplay.displayText(
				requireNonNull(findFirst(parseSource("class T { " + field + "; }"), TokenTypes.TYPE))
		);
	}

	@Nonnull
	private static DetailAST groupingParenOf(@Nonnull DetailAST root) {
		return requireNonNull(findFirst(findFirst(root, TokenTypes.LITERAL_RETURN), TokenTypes.LPAREN));
	}

	private static Stream<Arguments> parameterTypeTextProvider() {
		return Stream.of(
				Arguments.of("@A String s", "String"),
				Arguments.of("boolean b", "boolean"),
				Arguments.of("int a[]", "int[]"),
				Arguments.of("int a []", "int[]"),
				Arguments.of("int @A [] @B [] m", "int[][]"),
				Arguments.of("int[] a[]", "int[][]"),
				Arguments.of("java.util.List<String>[] l", "java.util.List<String>[]"),
				Arguments.of("java.util.Map.@A Entry e", "java.util.Map.Entry"),
				Arguments.of("java.util.Map.Entry<String, Integer> e", "java.util.Map.Entry<String, Integer>"),
				Arguments.of("List< ? >  l", "List<?>"),
				Arguments.of("List<? extends @A Number> l", "List<? extends Number>"),
				Arguments.of("List<? extends Number> l", "List<? extends Number>"),
				Arguments.of("List<? super @A Number> l", "List<? super Number>"),
				Arguments.of("List<? super a.B> l", "List<? super a.B>"),
				Arguments.of("List<@A ?> l", "List<?>"),
				Arguments.of("List<@A String> l", "List<String>"),
				Arguments.of("List<String> l[]", "List<String>[]"),
				Arguments.of("List<String>[] l", "List<String>[]"),
				Arguments.of("Map<String, List<int[]>> m", "Map<String, List<int[]>>"),
				Arguments.of("Map<String,Integer> m", "Map<String, Integer>"),
				Arguments.of("Map</*c*/String, // d\nInteger> m", "Map<String, Integer>"),
				Arguments.of("Outer . Inner o", "Outer.Inner"),
				Arguments.of("Outer./*c*/Inner o", "Outer.Inner"),
				Arguments.of("Outer.@A @B Inner o", "Outer.Inner"),
				Arguments.of("Outer.@A Inner o", "Outer.Inner"),
				Arguments.of("Outer.@A Mid.@B Leaf o", "Outer.Mid.Leaf"),
				Arguments.of("Outer.@A(name = \"v\") Inner o", "Outer.Inner"),
				Arguments.of("Outer.Inner @A [] i", "Outer.Inner[]"),
				Arguments.of("Outer<a.B>.Inner o", "Outer<a.B>.Inner"),
				Arguments.of("Outer<String>.Inner<Integer> o", "Outer<String>.Inner<Integer>"),
				Arguments.of("String @A ... parts", "String..."),
				Arguments.of("String... parts", "String..."),
				Arguments.of("String[]... parts", "String[]..."),
				Arguments.of("var v", "var"),
				Arguments.of("x, y", "")
		);
	}

	@Test
	public void testDisplayTextAnnotatedCastType() throws Exception {
		assertEquals("(@A String) o", castOf("class T { Object f(Object o) { return (@A String) o; } }"));
		assertEquals("(@A @B String) o", castOf("class T { Object f(Object o) { return (@A @B String) o; } }"));
		assertEquals("(@A(\"x\") String) o", castOf("class T { Object f(Object o) { return (@A(\"x\") String) o; } }"));
	}

	@MethodSource("displayTextBinaryProvider")
	@ParameterizedTest
	void testDisplayTextBinary(@Nonnull String op, int tokenType) throws Exception {
		final var ast = parseSource("class T { void f(int a, int b) { var x = a " + op + " b; } }");
		final var node = findFirst(ast, tokenType);
		assertEquals("a " + op + " b", AstDisplay.displayText(node));
	}

	/**
	 * Cast-type spellings this renderer still gets wrong, pinned so the defects are visible rather
	 * than discovered again. All are message-only: a cast cannot reach emitted code, because the
	 * collapse hint's grammar is restricted by {@code AstQuery.isPureExpression}, which rejects
	 * {@code TYPECAST}, and the collapse target is sliced from source rather than rendered.
	 */
	@Test
	public void testDisplayTextCastTypeKnownGaps() throws Exception {
		// exprText drops ARRAY_DECLARATOR's own `[`, leaving the `]` behind
		assertEquals("(String]) o", castOf("class T { Object f(Object o) { return (String[]) o; } }"));
		// a DOT's `.` is never a leaf, so a qualified type name runs together
		assertEquals(
				"(javautilList<String>) o",
				castOf("class T { Object f(Object o) { return (java.util.List<String>) o; } }")
		);
		// castTypeText spaces only the TYPE's own annotations, not one nested in a type argument
		assertEquals(
				"(javautilList<@AString>) o",
				castOf("class T { Object f(Object o) { return (java.util.List<@A String>) o; } }")
		);
		// only the first TYPE is read, so the remaining bounds of an intersection cast are dropped
		assertEquals("(A) o", castOf("class T { Object f(Object o) { return (A & B) o; } }"));
	}

	@Test
	public void testDisplayTextChildlessNumericLeaf() throws Exception {
		final var ast = parseSource("class T { void f() { var x = 42; } }");
		final var num = findFirst(ast, TokenTypes.NUM_INT);
		assertEquals("42", AstDisplay.displayText(num));
	}

	@Test
	public void testDisplayTextCommentNodeAlone() throws Exception {
		final var ast = parseSourceWithComments("class T { Object f(Object a) { return a./*c*/b; } }");
		assertEquals("", AstDisplay.displayText(requireNonNull(findFirst(ast, TokenTypes.BLOCK_COMMENT_BEGIN))));
	}

	@MethodSource("displayTextCommentProvider")
	@ParameterizedTest
	void testDisplayTextCommentPositions(@Nonnull String source, @Nonnull String expected) throws Exception {
		assertSameWithAndWithoutComments(
				source,
				expected,
				root -> AstDisplay.displayText(
						requireNonNull(findFirst(findFirst(root, TokenTypes.LITERAL_RETURN), TokenTypes.EXPR))
				)
		);
	}

	@Test
	public void testDisplayTextCompoundFallback() throws Exception {
		final var node = parseExprFirstChild("class T { int y; int x = switch (y) { default -> 1; }; }");
		assertEquals(
				TokenTypes.LITERAL_SWITCH,
				node.getType(),
				"expected a compound node no arm formats for this test to be meaningful"
		);
		assertEquals(AstText.exprText(node), AstDisplay.displayText(node));
		assertEquals("(y){default->1;}", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextCompoundFallbackInstanceOf() throws Exception {
		final var node = parseExprFirstChild("class T { Object o; boolean x = o instanceof String; }");
		assertEquals(
				TokenTypes.LITERAL_INSTANCEOF,
				node.getType(),
				"expected a non-switch compound node for this test to be meaningful"
		);
		assertEquals(AstText.exprText(node), AstDisplay.displayText(node));
		assertEquals("oString", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextCompoundFallbackLambda() throws Exception {
		final var node = parseExprFirstChild("class T { Runnable x = () -> {}; }");
		assertEquals(
				TokenTypes.LAMBDA, node.getType(), "expected a non-switch compound node for this test to be meaningful"
		);
		assertEquals(AstText.exprText(node), AstDisplay.displayText(node));
		assertEquals("(PARAMETERS)}", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextCompoundFallbackMethodRef() throws Exception {
		final var node = parseExprFirstChild("class T { Object x = String::valueOf; }");
		assertEquals(
				TokenTypes.METHOD_REF,
				node.getType(),
				"expected a non-switch compound node for this test to be meaningful"
		);
		assertEquals(AstText.exprText(node), AstDisplay.displayText(node));
		assertEquals("StringvalueOf", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextDec() throws Exception {
		final var ast = parseSource("class T { void f(int a) { --a; } }");
		final var dec = findFirst(ast, TokenTypes.DEC);
		assertEquals("--a", AstDisplay.displayText(dec));
	}

	@Test
	public void testDisplayTextDot() throws Exception {
		final var node = parseExprFirstChild("class T { int x; void f() { int a = this.x; } }");
		assertEquals("this.x", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextImportWildcardDot() throws Exception {
		final var ast = parseSource("import java.util.*;\nclass T {}");
		final var dot = findFirst(findFirst(ast, TokenTypes.IMPORT), TokenTypes.DOT);
		assertEquals("java.util.*", AstDisplay.displayText(dot));
	}

	@Test
	public void testDisplayTextImportWildcardStar() throws Exception {
		final var ast = parseSource("import java.util.*;\nclass T {}");
		assertEquals("*", AstDisplay.displayText(findFirst(ast, TokenTypes.STAR)));
	}

	@Test
	public void testDisplayTextInc() throws Exception {
		final var ast = parseSource("class T { void f(int a) { ++a; } }");
		final var inc = findFirst(ast, TokenTypes.INC);
		assertEquals("++a", AstDisplay.displayText(inc));
	}

	@Test
	public void testDisplayTextIndexOp() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int[] arr) { int a = arr[0]; } }");
		assertEquals("arr[0]", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextIndexOpNested() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int[][] arr) { int a = arr[0][1]; } }");
		assertEquals("arr[0][1]", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextIndexOpNestedInside() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int[] arr, int[] idx) { int a = arr[idx[0]]; } }");
		assertEquals("arr[idx[0]]", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextIndexOpWithDot() throws Exception {
		final var node = parseExprFirstChild("class T { int[] x; void f() { int a = this.x[0]; } }");
		assertEquals("this.x[0]", AstDisplay.displayText(node));
	}

	@MethodSource("displayTextLiteralNewProvider")
	@ParameterizedTest
	void testDisplayTextLiteralNew(@Nonnull String source, @Nonnull String expected) throws Exception {
		assertEquals(expected, AstDisplay.displayText(parseExprFirstChild(source)));
	}

	/**
	 * Object and array creations this renderer still gets wrong, pinned like
	 * {@link #testDisplayTextCastTypeKnownGaps}. Message-only for the same reason: a {@code new} is
	 * no pure expression, so it never becomes a collapse hint, and a target is sliced, not rendered.
	 */
	@Test
	public void testDisplayTextLiteralNewKnownGaps() throws Exception {
		// an array creation falls back to exprText, which drops `new` and ARRAY_DECLARATOR's own `[`
		assertEquals("int2]", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new int[2]; }")));
		assertEquals("Foo2]", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new Foo[2]; }")));
		assertEquals(
				"int]1,2}", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new int[]{1, 2}; }"))
		);
		// the class name is read bare, so its type arguments and an anonymous body are dropped
		assertEquals(
				"new Foo(a)", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new Foo<String>(a); }"))
		);
		assertEquals("new Foo(a)", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new Foo<>(a); }")));
		assertEquals(
				"new Foo(a)", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new Foo(a) {}; }"))
		);
		// a lambda argument is a direct ELIST child, not an EXPR, so the argument walk skips it
		assertEquals(
				"new Foo()", AstDisplay.displayText(parseExprFirstChild("class T { Object x = new Foo(y -> y); }"))
		);
	}

	@MethodSource("displayTextMethodCallProvider")
	@ParameterizedTest
	void testDisplayTextMethodCall(@Nonnull String source, @Nonnull String expected) throws Exception {
		assertEquals(expected, AstDisplay.displayText(parseExprFirstChild(source)));
	}

	/** Calls this renderer still gets wrong, pinned like {@link #testDisplayTextCastTypeKnownGaps}. */
	@Test
	public void testDisplayTextMethodCallKnownGaps() throws Exception {
		// a lambda argument is a direct ELIST child, not an EXPR, so the argument walk skips it
		assertEquals("foo()", AstDisplay.displayText(parseExprFirstChild("class T { Object x = foo(y -> y); }")));
		assertEquals("foo(a)", AstDisplay.displayText(parseExprFirstChild("class T { Object x = foo(a, y -> y); }")));
		// explicit type arguments make the DOT's operands three, and its arm reads only the first two,
		// so the type arguments stand where the method name belongs
		assertEquals(
				"this.<String>()",
				AstDisplay.displayText(parseExprFirstChild("class T { Object x = this.<String>foo(); }"))
		);
		assertEquals(
				"Outer.<String>(a)",
				AstDisplay.displayText(parseExprFirstChild("class T { Object x = Outer.<String>foo(a); }"))
		);
	}

	/**
	 * Both current callers reject the shape before rendering it, so this pins the contract for the
	 * next one.
	 */
	@Test
	public void testDisplayTextParenLeaf() throws Exception {
		// scoped to the return, since the method's own parameter-list `(` comes first in the tree
		final var single = parseSource("class T { Object f(int i, int j) { return (i) > j; } }");
		assertEquals("(i)", AstDisplay.displayText(groupingParenOf(single)));

		final var nested = parseSource("class T { Object f(int i, int j) { return ((i)) > j; } }");
		assertEquals("((i))", AstDisplay.displayText(groupingParenOf(nested)));
	}

	@MethodSource("displayTextParenProvider")
	@ParameterizedTest
	void testDisplayTextParenPositions(@Nonnull String expression, @Nonnull String expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f(int i, int j, boolean p, Object o, int[] arr, Object a, Object b) { return "
						+ expression + "; } }",
				expected,
				root -> AstDisplay.displayText(
						requireNonNull(findFirst(findFirst(root, TokenTypes.LITERAL_RETURN), TokenTypes.EXPR))
				)
		);
	}

	@Test
	public void testDisplayTextPostDec() throws Exception {
		final var ast = parseSource("class T { void f(int a) { a--; } }");
		final var postDec = findFirst(ast, TokenTypes.POST_DEC);
		assertEquals("a--", AstDisplay.displayText(postDec));
	}

	@Test
	public void testDisplayTextPostInc() throws Exception {
		final var ast = parseSource("class T { void f(int a) { a++; } }");
		final var postInc = findFirst(ast, TokenTypes.POST_INC);
		assertEquals("a++", AstDisplay.displayText(postInc));
	}

	@MethodSource("displayTextPrefixUnaryProvider")
	@ParameterizedTest
	void testDisplayTextPrefixUnary(@Nonnull String op, int tokenType) throws Exception {
		final var ast = parseSource("class T { void f(int a) { var x = " + op + "a; } }");
		final var node = findFirst(ast, tokenType);
		assertEquals(op + "a", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextQuestion() throws Exception {
		final var ast = parseSource("class T { int f(boolean c, int a, int b) { return c ? a : b; } }");
		final var node = findFirst(ast, TokenTypes.QUESTION);
		assertEquals("c ? a : b", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextQuestionNested() throws Exception {
		final var ast = parseSource(
				"class T { int f(boolean c, boolean d, int a, int b, int e) { return c ? a : d ? b : e; } }"
		);
		final var node = findFirst(ast, TokenTypes.QUESTION);
		assertEquals("c ? a : d ? b : e", AstDisplay.displayText(node));
	}

	@MethodSource("displayTextTypeProvider")
	@ParameterizedTest
	void testDisplayTextType(@Nonnull String field, @Nonnull String expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { " + field + "; }",
				expected,
				root -> AstDisplay.displayText(requireNonNull(findFirst(root, TokenTypes.TYPE)))
		);
	}

	@Test
	public void testDisplayTextTypeAnnotationPastDepthCap() throws Exception {
		final var written = new StringBuilder("@A");
		final var identity = new StringBuilder("@A");
		for (var i = 1; i < AstText.MAX_ANNOTATION_DEPTH; ++i) {
			written.insert(0, "@A(").append(')');
			identity.insert(0, "@A(value=").append(')');
		}
		assertEquals("List<" + identity + " String>", fieldTypeOf("List<" + written + " String> f"));

		written.insert(0, "@A(").append(')');
		assertEquals("List<" + written + " String>", fieldTypeOf("List<" + written + " String> f"));
	}

	@Test
	public void testDisplayTextTypecast() throws Exception {
		final var ast = parseSource("class T { void f(Object o) { var x = (String) o; } }");
		final var node = findFirst(ast, TokenTypes.TYPECAST);
		assertNull(
				requireNonNull(findFirst(node, TokenTypes.TYPE)).findFirstToken(TokenTypes.ANNOTATIONS),
				"an unannotated cast type has no ANNOTATIONS node at all"
		);
		assertEquals("(String) o", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextTypecastGeneric() throws Exception {
		final var ast =
				parseSource("import java.util.List; class T { void f(Object o) { var x = (List<String>) o; } }");
		final var node = findFirst(ast, TokenTypes.TYPECAST);
		assertEquals("(List<String>) o", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextTypecastNested() throws Exception {
		final var ast = parseSource("class T { void f(int x) { var y = (long) (int) x; } }");
		final var node = findFirst(ast, TokenTypes.TYPECAST);
		assertEquals("(long) (int) x", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextTypecastParenthesizedOperand() throws Exception {
		final var ast = parseSource("class T { void f(Object o) { var x = (String) (o); } }");
		final var node = findFirst(ast, TokenTypes.TYPECAST);
		assertEquals("(String) (o)", AstDisplay.displayText(node));
	}

	@MethodSource("displayTextTypeDistinctProvider")
	@ParameterizedTest
	void testDisplayTextTypeDistinct(@Nonnull String type, @Nonnull String other) throws Exception {
		assertNotEquals(fieldTypeOf(type + " f"), fieldTypeOf(other + " f"));
	}

	@MethodSource("displayTextUnaryFusionProvider")
	@ParameterizedTest
	void testDisplayTextUnaryFusion(@Nonnull String expression, @Nonnull String expected) throws Exception {
		final var ast = parseSource("class T { int f(int i) { return " + expression + "; } }");
		assertEquals(
				expected,
				AstDisplay.displayText(
						requireNonNull(findFirst(findFirst(ast, TokenTypes.LITERAL_RETURN), TokenTypes.EXPR))
				)
		);
	}

	@Test
	public void testDisplayTextUnaryMinus() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int a) { int b = -a; } }");
		assertEquals("-a", AstDisplay.displayText(node));
	}

	@Test
	public void testDisplayTextUnaryPlus() throws Exception {
		final var node = parseExprFirstChild("class T { void f(int a) { int b = +a; } }");
		assertEquals("+a", AstDisplay.displayText(node));
	}

	@MethodSource("parameterTypeTextProvider")
	@ParameterizedTest
	void testParameterTypeText(@Nonnull String params, @Nonnull String expected) throws Exception {
		assertSameWithAndWithoutComments(
				"class T { Object f = (" + params + ") -> 0; }",
				expected,
				root -> AstDisplay.parameterTypeText(requireNonNull(findFirst(root, TokenTypes.PARAMETER_DEF)))
		);
	}
}