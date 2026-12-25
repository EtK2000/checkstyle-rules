package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ReflectionUtil.UNKNOWN_TYPE_KEY;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Direct-AST tests for {@link ProvenTypes#keyOf}, which answers an exact type key a consumer may
 * gate a rewrite on. A consumer collapses {@code int}, {@code java.lang.Integer}, an unknown key and
 * a missing one into the same observable silence, so these assert the key itself.
 */
public class ProvenTypesTest {
	/**
	 * Numeric operators: binary numeric promotion (JLS 5.6.2) over the operands, a box unboxed first,
	 * unary promotion for a sign, {@code ~} and a shift's left operand (JLS 15.19), and string
	 * concatenation where either side of {@code +} is a {@code String} (JLS 15.18.1).
	 */
	@Nonnull
	private static Stream<Arguments> arithmeticOperatorKeyProvider() {
		return Stream.of(
				Arguments.of("int", "class P { Object m(char c, char d) { return c + d; } }"),
				Arguments.of("int", "class P { Object m(byte a, short b) { return a * b; } }"),
				Arguments.of("long", "class P { Object m(long l, int i) { return l * i; } }"),
				Arguments.of("long", "class P { Object m(int i, long l) { return i - l; } }"),
				Arguments.of("float", "class P { Object m(float f, int i) { return f / i; } }"),
				Arguments.of("float", "class P { Object m(float f, long l) { return f % l; } }"),
				Arguments.of("double", "class P { Object m(double d, float f) { return d % f; } }"),
				Arguments.of("double", "class P { Object m(int i) { return i + 1.0; } }"),
				Arguments.of("int", "class P { Object m(Integer boxed) { return boxed + 1; } }"),
				Arguments.of("double", "class P { Object m(Double boxed, Integer other) { return boxed * other; } }"),
				Arguments.of("int", "class P { Object m(Character boxed) { return -boxed; } }"),
				Arguments.of("java.lang.String", "class P { Object m(String s) { return s + 1; } }"),
				Arguments.of("java.lang.String", "class P { Object m(String s) { return 1 + s; } }"),
				Arguments.of("java.lang.String", "class P { Object m(String s, Object o) { return o + s; } }"),
				Arguments.of(null, "class P { Object m(Object o) { return o + 1; } }"),
				Arguments.of(null, "class P { Object m(String s) { return s - 1; } }"),
				Arguments.of(null, "class P { Object m(boolean p) { return p + 1; } }"),
				Arguments.of(null, "class P { Object m() { return unknown() + 1; } }"),
				Arguments.of("long", "class P { Object m(long l, int i) { return l >> i; } }"),
				Arguments.of("int", "class P { Object m(int i, long l) { return i << l; } }"),
				Arguments.of("int", "class P { Object m(char c) { return c >>> 1; } }"),
				Arguments.of("long", "class P { Object m(long l, int i) { return l & i; } }"),
				Arguments.of("int", "class P { Object m(byte a, char c) { return a ^ c; } }"),
				Arguments.of("int", "class P { Object m(byte b) { return -b; } }"),
				Arguments.of("int", "class P { Object m(short s) { return +s; } }"),
				Arguments.of("long", "class P { Object m(long l) { return ~l; } }"),
				Arguments.of("double", "class P { Object m(double d) { return -d; } }"),
				Arguments.of("int", "class P { Object m(int y) { final var b = (y + 1); return b; } }"),
				Arguments.of("long", "class P { Object m(long y) { final var b = y + 1; return b; } }")
		);
	}

	/**
	 * Reads {@code reads} in order through one instance, so each may hit what an earlier one cached,
	 * and asserts every answer is the one a fresh instance gives.
	 */
	private static void assertCachedAgreesWithFresh(@Nonnull DetailAST root, @Nonnull List<DetailAST> reads) {
		final var shared = ProvenTypes.freshForRoot(root);
		for (var read : reads) {
			assertEquals(
					ProvenTypes.freshForRoot(root).keyOf(read),
					shared.keyOf(read),
					read.getText() + " on line " + read.getLineNo()
			);
		}
	}

	/**
	 * A method whose parameter {@code b0} is {@code boolean}, then {@code links} locals each reading
	 * the one before it through {@code link}, where {@code %s} stands for that one, and a return of
	 * the last.
	 */
	@CheckReturnValue
	@Nonnull
	private static String booleanChain(int links, @Nonnull String link) {
		final var source = new StringBuilder("class P { boolean m(boolean b0, int k) {\n");
		for (var i = 1; i <= links; ++i) {
			source.append("final var b").append(i).append(" = ").append(
					link.replace("%s", "b" + (i - 1))
			).append(";\n");
		}
		return source.append("return b").append(links).append(";\n} }").toString();
	}

	/**
	 * Operators whose result is {@code boolean} by the JLS, each beside the nearest expression that is
	 * not, and the {@code ?:} and switch arms rules for {@code boolean} beside {@code Boolean}.
	 */
	@Nonnull
	private static Stream<Arguments> booleanOperatorKeyProvider() {
		return Stream.of(
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a == b; } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return a + b; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a != b; } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return a - b; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a < b; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a > b; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a <= b; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return a >= b; } }"),
				Arguments.of("int", "class P { int m(int a) { return a << 1; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean flag) { return !flag; } }"),
				Arguments.of("int", "class P { int m(int a) { return ~a; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, boolean q) { return p && q; } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return a & b; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, boolean q) { return p || q; } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return a | b; } }"),
				Arguments.of("boolean", "class P { boolean m(Object o) { return o instanceof String; } }"),
				Arguments.of("java.lang.String", "class P { String m(Object o) { return (String) o; } }"),
				Arguments.of("boolean", "class P { boolean m(Object o) { return o instanceof String s; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, boolean q) { return p & q; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, Boolean boxed) { return p & boxed; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, Boolean boxed) { return boxed ^ p; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, Boolean boxed) { return (p) & boxed; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, Boolean boxed) { return p & (boxed); } }"),
				Arguments.of("boolean", "class P { boolean m() { return Boolean.TRUE | Boolean.FALSE; } }"),
				Arguments.of(
						null,
						"import java.util.Objects; class P { boolean m(boolean p, Boolean boxed) { return (p) & Objects.requireNonNull(boxed); } }"
				),
				Arguments.of("int", "class P { int m(Integer boxed, int a) { return boxed & a; } }"),
				Arguments.of("boolean", "class P { boolean m(boolean p, boolean q) { return p | q; } }"),
				Arguments.of(
						"boolean", "class P { boolean m(Boolean boxed, Boolean other) { return boxed | other; } }"
				),
				Arguments.of("boolean", "class P { boolean m(boolean p, boolean q) { return p ^ q; } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return a ^ b; } }"),
				Arguments.of(
						null,
						"import java.util.Objects; class P { boolean m(boolean p, Boolean boxed) { return p ^ Objects.requireNonNull(boxed); } }"
				),
				Arguments.of("boolean", "class P { boolean m() { return true; } }"),
				Arguments.of("boolean", "class P { boolean m() { return false; } }"),
				Arguments.of("java.lang.Boolean", "class P { Boolean m() { return Boolean.TRUE; } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return (a == b); } }"),
				Arguments.of("int", "class P { int m(int a, int b) { return ((a + b)); } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { return !(a == b); } }"),
				Arguments.of("boolean", "class P { boolean m(int a, int b) { final var s = a == b; return s; } }"),
				Arguments.of(
						"java.lang.Boolean",
						"class P { Boolean m(int a, int b) { final Boolean s = a == b; return s; } }"
				),
				Arguments.of(
						"boolean",
						"class P { boolean m(boolean pick, boolean flag, Boolean boxed) { return pick ? flag : boxed; } }"
				),
				Arguments.of(
						"java.lang.Boolean",
						"class P { Boolean m(boolean pick, Boolean boxed, Boolean other) { return pick ? boxed : other; } }"
				),
				Arguments.of(
						"boolean", "class P { boolean m(boolean pick, int a, int b) { return pick ? a < b : a > b; } }"
				),
				Arguments.of(null, "class P { Object m(boolean pick, boolean flag) { return pick ? flag : 1; } }"),
				Arguments.of(null, "class P { Boolean m(boolean pick, boolean flag) { return pick ? flag : null; } }"),
				Arguments.of(
						"boolean",
						"class P { boolean m(boolean pick, boolean flag, Boolean boxed, Boolean other) { return pick ? flag : pick ? boxed : other; } }"
				),
				Arguments.of(
						"boolean",
						"class P { boolean m(boolean pick, boolean flag, int k, Boolean boxed, Boolean other) { return pick ? flag : switch (k) { case 1 -> boxed; default -> other; }; } }"
				),
				Arguments.of(
						"boolean",
						"class P { boolean m(int k, int a, int b) { return switch (k) { case 1 -> a < b; default -> a > b; }; } }"
				),
				Arguments.of(
						null,
						"class P { Boolean m(int k, boolean flag, Boolean boxed) { return switch (k) { case 1 -> flag; default -> boxed; }; } }"
				),
				Arguments.of(
						"java.lang.String",
						"class P { String m(boolean pick, boolean flag, Boolean boxed) { return String.valueOf(pick ? flag : boxed); } }"
				),
				Arguments.of(
						null,
						"import java.util.Objects; class P { String m(boolean pick, boolean flag, Boolean boxed) { return String.valueOf(pick ? flag : Objects.requireNonNull(boxed)); } }"
				)
		);
	}

	/**
	 * A catch parameter read in its block: one caught type is the parameter's, while a multi-catch
	 * parameter is of the least upper bound of its alternatives (JLS 14.20), which is a class only
	 * where the alternatives share no supertype that their nearest common superclass lacks.
	 */
	@Nonnull
	private static Stream<Arguments> catchParameterKeyProvider() {
		return Stream.of(
				Arguments.of("java.lang.IllegalStateException", """
						class P { Object m() { try { return null; } catch (IllegalStateException e) { return e; } } }
						"""),
				Arguments.of("java.lang.RuntimeException", """
						class P { Object m() { try { return null; } catch (IllegalStateException | IllegalArgumentException e) { return e; } } }
						"""),
				Arguments.of("java.lang.RuntimeException", """
						class P { Object m() { try { return null; } catch (IllegalStateException | IllegalArgumentException | ArithmeticException e) { return e; } } }
						"""),
				Arguments.of("java.lang.Exception", """
						class P { Object m() { try { return null; } catch (java.io.IOException | java.sql.SQLException e) { return e; } } }
						"""),
				Arguments.of(null, """
						import com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureA;
						import com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureB;
						class P { Object m() { try { return null; } catch (ClasspathMarkedFailureA | ClasspathMarkedFailureB e) { return e; } } }
						"""),
				Arguments.of(null, """
						class P {
							static class Mine extends RuntimeException {}
							Object m() { try { return null; } catch (Mine | IllegalStateException e) { return e; } }
						}
						"""),
				Arguments.of(null, """
						class P { Object m() { try { return null; } catch (com.nonexistent.Gone | IllegalStateException e) { return e; } } }
						"""),
				Arguments.of("java.lang.RuntimeException", """
						class P { Object m() { try { return null; } catch (final IllegalStateException | IllegalArgumentException e) { return e; } } }
						"""),
				Arguments.of("java.lang.RuntimeException", """
						class P {
							Object m() {
								try { return null; }
								catch (IllegalStateException | IllegalArgumentException e) {
									try { return null; } catch (RuntimeException inner) { return e; }
								}
							}
						}
						""")
		);
	}

	/**
	 * A bare name no declaration of the file binds: a field a body around it inherits from a
	 * classpath supertype, the innermost first, or a static field the static imports bring in, a
	 * single import ahead of an on-demand one (JLS 6.4.1).
	 */
	@Nonnull
	private static Stream<Arguments> classpathFieldKeyProvider() {
		return Stream.of(
				Arguments.of(
						"int", "import static java.lang.Integer.MAX_VALUE; class P { Object m() { return MAX_VALUE; } }"
				),
				Arguments.of("short", "import static java.lang.Short.*; class P { Object m() { return MIN_VALUE; } }"),
				Arguments.of(
						"int",
						"import static java.lang.Integer.MAX_VALUE; import static java.lang.Long.*; class P { Object m() { return MAX_VALUE; } }"
				),
				Arguments.of(
						"java.io.PrintStream",
						"import static java.lang.System.out; class P { Object m() { return out; } }"
				),
				Arguments.of("int", "class P extends java.awt.Point { Object m() { return y; } }"),
				Arguments.of("int", "class P extends java.awt.Point { class Q { Object m() { return y; } } }"),
				Arguments.of(
						"double",
						"class P extends java.awt.Point { class Q extends java.awt.geom.Point2D.Double { Object m() { return y; } } }"
				),
				Arguments.of("int", "class P extends java.io.ByteArrayOutputStream { Object m() { return count; } }"),
				Arguments.of(null, "class P extends java.lang.Number { Object m() { return serialVersionUID; } }"),
				Arguments.of(null, "class P extends com.nonexistent.Base { Object m() { return y; } }"),
				Arguments.of(
						null, "import static com.nonexistent.Gone.*; class P { Object m() { return MAX_VALUE; } }"
				),
				Arguments.of(null, "class P { Object m() { return MAX_VALUE; } }")
		);
	}

	@Nonnull
	private static Stream<Arguments> enclosingClassHolderProvider() {
		final var assertions = "org.junit.jupiter.api.Assertions";
		final var call = "void m() { assertTrue(true); }";
		return Stream.of(
				Arguments.of(assertions, "class T extends " + assertions + " { " + call + " }"),
				Arguments.of(
						assertions, "class Base extends " + assertions + " {} class T extends Base { " + call + " }"
				),
				Arguments.of(
						assertions,
						"class T extends com.etk2000.checkstyle.testhelpers.ClasspathAssertionsChild { " + call + " }"
				),
				Arguments.of(assertions, "class Outer extends " + assertions + " { static class T { " + call + " } }"),
				Arguments.of(
						assertions,
						"class Outer extends " + assertions + " { static class T extends com.nonexistent.Base { " + call
								+ " } }"
				),
				Arguments.of(null, "class T { " + call + " }"),
				Arguments.of(null, "class T extends com.nonexistent.Base { " + call + " }"),
				Arguments.of(
						null,
						"class Mid extends " + assertions
								+ " { static void assertTrue(boolean c) {} } class T extends Mid { " + call + " }"
				),
				Arguments.of(
						null,
						"class T extends com.etk2000.checkstyle.testhelpers.ClasspathAssertionsHidingChild { " + call
								+ " }"
				),
				Arguments.of(
						null,
						"class Outer extends " + assertions
								+ " { static class T { static void assertTrue(boolean c) {} " + call + " } }"
				),
				Arguments.of(
						null,
						"class T extends com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers { " + call + " }"
				)
		);
	}

	/**
	 * A bare call of {@code methodName} inside a class extending an inner class of a generic class,
	 * written with arguments on its qualifier, raw, or simply through a subclass of the generic class,
	 * which has no key and is read at its erased class, beside one nothing resolves.
	 */
	@Nonnull
	private static Stream<Arguments> enclosingClassMayDeclareProvider() {
		final var outer = "static class Outer<T> { class Inner { %s } } ";
		final var sub =
				"static class Sub extends %s { Sub(%s o) { o.super(); } static void probe(Object x) {} void m() { probe(0); } } ";
		final var parameterized = sub.formatted("Outer<Object>.Inner", "Outer<Object>");
		final var classpath = "com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter";
		return Stream.of(
				Arguments.of(false, "isNull", "class P { " + outer.formatted("") + parameterized + "}"),
				Arguments.of(
						true, "isNull", "class P { " + outer.formatted("void isNull(Object o) {}") + parameterized + "}"
				),
				Arguments.of(
						false,
						"isNull",
						"class P { " + outer.formatted("") + sub.formatted("Outer.Inner", "Outer<?>") + "}"
				),
				Arguments.of(
						false,
						"isNull",
						"class P { static class Host extends Outer<Object> { class Sub extends Inner { static void probe(Object x) {} void m() { probe(0); } } } "
								+ outer.formatted("") + "}"
				),
				Arguments.of(
						true,
						"isNull",
						"class P { static class Host extends Outer<Object> { class Sub extends Inner { static void probe(Object x) {} void m() { probe(0); } } } "
								+ outer.formatted("void isNull(Object o) {}") + "}"
				),
				Arguments.of(
						false,
						"isNull",
						"class P { static class Host extends Outer<Object> { Object make() { return new Inner() { static void probe(Object x) {} void m() { probe(0); } }; } } "
								+ outer.formatted("") + "}"
				),
				Arguments.of(
						true,
						"isNull",
						"class P { static class Host extends Outer<Object> { Object make() { return new Inner() { static void probe(Object x) {} void m() { probe(0); } }; } } "
								+ outer.formatted("void isNull(Object o) {}") + "}"
				),
				Arguments.of(
						false,
						"isNull",
						"class P { static class Base<T> {} static class Sub extends Base<Missing> { static void probe(Object x) {} void m() { probe(0); } } }"
				),
				Arguments.of(
						true,
						"isNull",
						"class P { static class Base<T> { void isNull(Object o) {} } static class Sub extends Base<Missing> { static void probe(Object x) {} void m() { probe(0); } } }"
				),
				Arguments.of(
						true,
						"isNull",
						"class P { "
								+ sub.formatted("com.nonexistent.Outer<Object>.Inner", "com.nonexistent.Outer<Object>")
								+ "}"
				),
				Arguments.of(
						true,
						"value",
						"class P { " + sub.formatted(classpath + "<Object>.Inner", classpath + "<Object>") + "}"
				),
				Arguments.of(
						false,
						"isNull",
						"class P { " + sub.formatted(classpath + "<Object>.Inner", classpath + "<Object>") + "}"
				),
				Arguments.of(
						true,
						"isNull",
						"class P { static class Outer<T> { class Inner extends com.nonexistent.Base {} } "
								+ parameterized + "}"
				)
		);
	}

	/** An enum constant read bare, from a constant body or qualified, is its enum's body key; a field it hides is not read. */
	@Nonnull
	private static Stream<Arguments> enumConstantKeyProvider() {
		return Stream.of(
				Arguments.of("#1:32", "class O { String A = \"\"; enum E { A; Object m() { return A; } } }"),
				Arguments.of("#1:7", "enum E { B { Object m() { return A; } }, A; }"),
				Arguments.of("#1:17", "class P { enum E { A } Object m() { return E.A; } }"),
				Arguments.of("#1:28", "class P { void m() { enum L { A; Object n() { return A; } } } }"),
				Arguments.of("java.lang.String", "class P { String A = \"\"; Object m() { return A; } }"),
				Arguments.of(
						"#1:51", "package p; import static p.T.E.a; class T { enum E { a } Object m() { return a; } }"
				),
				Arguments.of(
						"#1:51", "package p; import static p.T.E.*; class T { enum E { a } Object m() { return a; } }"
				),
				Arguments.of(
						"#1:51",
						"package p; import static p.O.E.a; class O { enum E { a } } class T { Object m() { return a; } }"
				),
				Arguments.of(
						"java.lang.String",
						"package p; import static p.T.E.a; class T { enum E { a } Object m() { String a = \"\"; return a; } }"
				),
				Arguments.of(
						null,
						"package p; import static p.T.E.a; class T extends com.nonexistent.Base { enum E { a } Object m() { return a; } }"
				),
				Arguments.of(
						"java.lang.Thread$State",
						"package p; import static java.lang.Thread.State.NEW; class T { Object m() { return NEW; } }"
				),
				Arguments.of(
						"java.lang.String",
						"package p; import static p.T.E.a; class T { enum E { a } Object m() { return a.name(); } }"
				),
				Arguments.of(
						null,
						"package p; import static p.T.E.a; class T extends com.nonexistent.Base { enum E { a } Object m() { return a.name(); } }"
				)
		);
	}

	/**
	 * A call bound in a class extending an inner class of a generic class with arguments on its
	 * qualifier, or written raw, which has no key and is read at the erased class: a method's own
	 * written type is proven, a type variable of the generic class or of the inner one is not,
	 * whatever argument is written for it. Through the raw one an instance method reads as its
	 * erasure (JLS 4.8): a type argument it writes is dropped, and a classpath type variable reads as
	 * its erased bound. A supertype whose type argument names a type the file cannot read
	 * ({@code Base<Missing>}) is not raw: its members keep the arguments they write, and its type
	 * variables are unknown.
	 */
	@Nonnull
	private static Stream<Arguments> erasedSupertypeCallKeyProvider() {
		final var classpath = "com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter";
		final var members = "com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers";
		return Stream.of(
				Arguments.of(
						"java.lang.String",
						"class P { static class Outer<T> { class Inner { String name() { return \"n\"; } } } "
								+ "static class Sub extends Outer<Object>.Inner { Sub(Outer<Object> o) { o.super(); } Object m() { return name(); } } }"
				),
				Arguments.of(
						"java.lang.String",
						"class P { static class Outer<T> { class Inner { String name() { return \"n\"; } } } "
								+ "static class Sub extends Outer.Inner { Sub(Outer<?> o) { o.super(); } Object m() { return name(); } } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"class P { static class Outer<T> { class Inner { T value() { return null; } } } "
								+ "static class Sub extends Outer<String>.Inner { Sub(Outer<String> o) { o.super(); } Object m() { return value(); } } }"
				),
				Arguments.of(
						"java.lang.Integer",
						"class P { static class Outer<T> { class Inner<U> { U value() { return null; } } } "
								+ "static class Sub extends Outer<String>.Inner<Integer> { Sub(Outer<String> o) { o.super(); } Object m() { return value(); } } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"class P extends " + classpath + "<String>.Inner { P(" + classpath
								+ "<String> o) { o.super(); } Object m() { return value(); } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"class P extends " + members + "<Object>.Box<String> { P(" + members
								+ "<Object> o) { o.super(); } Object m() { return get(); } }"
				),
				Arguments.of(
						"java.lang.Object",
						"class P extends " + classpath + ".Inner { P(" + classpath
								+ "<String> o) { o.super(); } Object m() { return value(); } }"
				),
				Arguments.of(
						"java.util.List",
						"class P extends " + classpath + ".Inner { P(" + classpath
								+ "<String> o) { o.super(); } Object m() { return names(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"class P extends " + classpath + "<String>.Inner { P(" + classpath
								+ "<String> o) { o.super(); } Object m() { return names(); } }"
				),
				Arguments.of(
						"java.util.List",
						"import java.util.List; class P { static class Outer<T> { class Inner { List<String> names() { return null; } } } "
								+ "static class Sub extends Outer.Inner { Sub(Outer<?> o) { o.super(); } Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { static class Outer<T> { class Inner { List<String> names() { return null; } } } "
								+ "static class Sub extends Outer<String>.Inner { Sub(Outer<String> o) { o.super(); } Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.lang.String",
						"class P { static class Base<T> { String name() { return \"n\"; } } static class Sub extends Base<Missing> { Object m() { return name(); } } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"class P { static class Base<T> { T value() { return null; } } static class Sub extends Base<Missing> { Object m() { return value(); } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { static class Base<T> { List<String> names() { return null; } } "
								+ "static class Sub extends Base<Missing> { Object m() { return names(); } } }"
				),
				Arguments.of("int", "class P extends java.util.ArrayList<Missing> { Object m() { return size(); } }"),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"class P extends java.util.ArrayList<Missing> { Object m() { return get(0); } }"
				)
		);
	}

	/** The first read of {@code b0} through {@code b<links>} in a {@link #booleanChain}, in that order. */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> firstChainReads(@Nonnull DetailAST root, int links) {
		final var reads = new ArrayList<DetailAST>();
		for (var i = 0; i <= links; ++i)
			reads.add(reads(root, "b" + i).getFirst());
		return reads;
	}

	/**
	 * A for-each {@code var} variable, returned from the loop body, reads the element type the
	 * iterable proves (JLS 14.14.2): an array's component, or the argument {@code Iterable} takes
	 * among the iterable's supertypes, same-file and classpath, whatever its {@code iterator()}
	 * declares. A raw iterable, or one reaching {@code Iterable} through a raw supertype, gives
	 * nothing, and a wildcard argument an unknown key.
	 */
	@Nonnull
	private static Stream<Arguments> forEachVarKeyProvider() {
		final var head = "import java.util.*; class P { Object m(";
		final var tail = ") { for (var row : rows) return row; throw new IllegalStateException(); } }";
		final var sameFile =
				"import java.util.*; class P { %s Object m(Rows rows) { for (var row : rows) return row; throw new IllegalStateException(); } }";
		return Stream.of(
				Arguments.of(
						null,
						sameFile.formatted(
								"static class Rows implements Iterable { public Iterator<String> iterator() { return null; } }"
						)
				),
				Arguments.of(
						"java.lang.String",
						sameFile.formatted(
								"static class Rows implements Iterable<String> { public Iterator<String> iterator() { return null; } }"
						)
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						sameFile.formatted(
								"static class Rows implements Iterable<List<String>> { public Iterator<List<String>> iterator() { return null; } }"
						)
				),
				Arguments.of(
						"java.lang.String",
						sameFile.formatted(
								"static class Rows implements Iterable<String> { public ListIterator<String> iterator() { return null; } }"
						)
				),
				Arguments.of("java.lang.String", sameFile.formatted("static class Rows extends ArrayList<String> {}")),
				Arguments.of(null, sameFile.formatted("static class Rows extends ArrayList {}")),
				Arguments.of(
						"java.lang.String",
						sameFile.formatted(
								"interface Seq extends Iterable<String> {} abstract static class Rows implements Seq {}"
						)
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						sameFile.formatted(
								"interface Seq<E> extends Iterable<List<E>> {} abstract static class Rows implements Seq<String> {}"
						)
				),
				Arguments.of(
						"java.lang.String",
						sameFile.formatted(
								"abstract static class Rows extends com.nonexistent.Base implements Iterable<String> {}"
						)
				),
				Arguments.of(null, sameFile.formatted("abstract static class Rows extends com.nonexistent.Base {}")),
				Arguments.of(
						"java.lang.String",
						"import java.util.*; class P { static class Rows<T> implements Iterable<T> { public Iterator<T> iterator() { return null; } } Object m(Rows<String> rows) { for (var row : rows) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						null,
						"import java.util.*; class P { static class Rows<T> implements Iterable<T> { public Iterator<T> iterator() { return null; } } Object m(Rows rows) { for (var row : rows) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.lang.String",
						"import java.util.*; class P { <T extends List<String>> Object m(T rows) { for (var row : rows) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						null,
						"import java.util.*; class P { <T extends List<String> & RandomAccess> Object m(T rows) { for (var row : rows) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.lang.String",
						"import java.util.*; class P { <U extends List<String>, T extends U> Object m(T rows) { for (var row : rows) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of("java.nio.file.Path", head + "java.nio.file.Path rows" + tail),
				Arguments.of(null, head + "java.beans.beancontext.BeanContextSupport rows" + tail),
				Arguments.of("java.util.List<java.lang.String>", head + "List<List<String>> rows" + tail),
				Arguments.of(
						"java.util.Map<java.lang.Integer,java.lang.String>",
						head + "List<Map<Integer, String>> rows" + tail
				),
				Arguments.of("java.lang.String", head + "String[] rows" + tail),
				Arguments.of("java.util.List<java.lang.String>", head + "List<String>[] rows" + tail),
				Arguments.of(UNKNOWN_TYPE_KEY, head + "List<? extends List<String>> rows" + tail),
				Arguments.of(UNKNOWN_TYPE_KEY, head + "List<?> rows" + tail),
				Arguments.of(null, head + "@SuppressWarnings(\"rawtypes\") List rows" + tail),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.*; class P { Object m(Map<String, List<String>> byName) { for (var row : byName.values()) return row; throw new IllegalStateException(); } }"
				),
				Arguments.of("java.lang.String", head + "Set<String> rows" + tail),
				Arguments.of(null, head + "Mystery rows" + tail)
		);
	}

	/** The key of the last lambda or method reference in {@code source}, which is its target type. */
	@CheckReturnValue
	@Nullable
	private static String functionalKey(@Nonnull String source) throws Exception {
		final var root = parseSource(source);
		final var functional = requireNonNull(lastFunctionalExpression(root), "no lambda or method reference");
		return ProvenTypes.forRoot(root).keyOf(functional);
	}

	/**
	 * The JDK class a check reads the simple name {@code name} as ({@link ProvenTypes#namesImportedJdkType}):
	 * {@code Date} the {@code java.util} one, never {@code java.sql.Date}, and a name no JDK class
	 * the rows ask about has ({@code Assert}) the {@code java.lang} one it would have to be, which no
	 * import supplies.
	 */
	@CheckReturnValue
	@Nonnull
	private static String jdkFqcn(@Nonnull String name) {
		return switch (name) {
			case "Arrays", "Collections", "Date" -> "java.util." + name;
			case "Collectors" -> "java.util.stream.Collectors";
			default -> "java.lang." + name;
		};
	}

	@Nonnull
	private static Stream<Arguments> lambdaKeyProvider() {
		return Stream.of(
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator o = q -> q; } }
						"""),
				Arguments.of("java.lang.Runnable", """
						class P { void m() { Runnable r = P::go; } static void go() { } }
						"""),
				Arguments.of("java.lang.Runnable", """
						class P { void m() { Runnable[] r = {P::go}; } static void go() { } }
						"""),
				Arguments.of("java.lang.Runnable", """
						class P { Runnable m() { return P::go; } static void go() { } }
						"""),
				Arguments.of("java.util.function.UnaryOperator<java.lang.String>", """
						import java.util.List;
						class P { void m(List<String> names) { names.replaceAll(String::trim); } }
						"""),
				Arguments.of("java.lang.Runnable", """
						class P { void m() { Runnable r = () -> { }; } }
						"""),
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { Object o = (IntUnaryOperator) (q -> q); } }
						"""),
				Arguments.of(null, """
						import java.io.Serializable;
						import java.util.Comparator;
						class P { void m() { Object o = (Comparator<String> & Serializable) (a, b) -> 0; } }
						"""),
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { IntUnaryOperator m() { return q -> q; } }
						"""),
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { void m(boolean flag) { IntUnaryOperator o = flag ? q -> q : q -> 0; } }
						"""),
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator[] o = {q -> q}; } }
						"""),
				Arguments.of("java.util.function.IntUnaryOperator", """
						import java.util.function.IntUnaryOperator;
						class P { void m(IntUnaryOperator o) { o = q -> q; } }
						"""),
				Arguments.of("java.util.function.UnaryOperator<java.lang.String>", """
						import java.util.List;
						class P { void m(List<String> names) { names.replaceAll(name -> name); } }
						"""),
				Arguments.of("java.util.function.Predicate<*>", """
						import java.util.List;
						class P { void m(List<String> names) { names.removeIf(name -> true); } }
						"""),
				Arguments.of(null, """
						class P { void m() { Object o = q -> q; } }
						"""),
				Arguments.of(null, """
						class P { void m() { int i = q -> q; } }
						"""),
				Arguments.of(null, """
						class P { <T> void m(T t) { t = q -> q; } }
						"""),
				Arguments.of(null, """
						class Fn { int apply(int v) { return v; } }
						class P { void m() { Fn f = q -> q; } }
						"""),
				Arguments.of(null, """
						interface Empty { }
						class P { void m() { Empty e = q -> q; } }
						"""),
				Arguments.of(null, """
						interface Defaulted { default int apply(int v) { return v; } }
						class P { void m() { Defaulted d = q -> q; } }
						"""),
				Arguments.of(null, """
						interface Restated { boolean equals(Object o); int apply(int v); }
						class P { void m() { Restated r = q -> q; } }
						"""),
				Arguments.of(null, """
						class P { void m() { unknown(q -> q); } }
						"""),
				Arguments.of(null, """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator[] o = new IntUnaryOperator[]{q -> q}; } }
						"""),
				Arguments.of(null, """
						class P { void m() { Runnable[] r = () -> { }; } }
						"""),
				Arguments.of(null, """
						class P { void m(int k) { Runnable r = switch (k) { case 1 -> () -> { }; default -> () -> { }; }; } }
						"""),
				Arguments.of(null, """
						class P { void m() { Thread t = new Thread(() -> { }); } }
						"""),
				Arguments.of(null, """
						interface Wide { Object m(); }
						interface Narrow { String m(); }
						interface Both extends Wide, Narrow { }
						class P { void m() { Both b = () -> ""; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond;
						class P { void m() { ClasspathObjectStringDiamond d = () -> ""; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond;
						class P { void m() { ClasspathObjectStringDiamond d = P::go; } static String go() { return ""; } }
						"""),
				Arguments.of(null, """
						interface Wide { Object m(); }
						interface Narrow { String m(); }
						interface Both extends Wide, Narrow { }
						class P { void m() { Both b = P::go; } static String go() { return ""; } }
						"""),
				Arguments.of(null, """
						import com.etk2000.checkstyle.testhelpers.ClasspathUseSiteSubstitutedDiamond;
						class P { void m() { ClasspathUseSiteSubstitutedDiamond<String> k = value -> { }; } }
						"""),
				Arguments.of(null, """
						import com.etk2000.checkstyle.testhelpers.ClasspathBoundedSinksDiamond;
						class P { void m() { ClasspathBoundedSinksDiamond<Integer, Integer> s = value -> { }; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathParamSubstitutedDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathParamSubstitutedDiamond;
						class P { void m() { ClasspathParamSubstitutedDiamond d = value -> { }; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond;
						class P { void m() { ClasspathSharedBoxDiamond s = () -> ""; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond<*>", """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond;
						class P { void m() { ClasspathSharedBoxDiamond<?> s = () -> ""; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond<java.lang.String>", """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond;
						class P { void m() { ClasspathSharedBoxDiamond<String> s = () -> ""; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond;
						class P { void m() { ClasspathListArrayDiamond d = () -> null; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond;
						class P { void m() { ClasspathRawListArrayDiamond d = () -> null; } }
						"""),
				Arguments.of("com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond", """
						import com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond;
						class P { void m() { ClasspathWildcardListDiamond d = () -> null; } }
						""")
		);
	}

	@Nonnull
	private static Stream<Arguments> lambdaParameterKeyProvider() {
		return Stream.of(
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator o = q -> { return q; }; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntBinaryOperator;
						class P { void m() { IntBinaryOperator o = (a, b) -> { return a; }; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntBinaryOperator;
						class P { void m() { IntBinaryOperator o = (a, b) -> { return b; }; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntBinaryOperator;
						class P { void m() { IntBinaryOperator o = (int a, int b) -> { return a; }; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntBinaryOperator;
						class P { void m() { IntBinaryOperator o = (var a, var b) -> { return a; }; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator[] o = {q -> { return q; }}; } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator[][] o = {{q -> { return q; }}}; } }
						"""),
				// the method reference gives the false arm no return of its own, so the read below is the
				// true arm's parameter rather than whichever arm comes last
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { static int zero(int v) { return 0; } void m(boolean flag) { IntUnaryOperator o = flag ? q -> { return q; } : P::zero; } }
						"""),
				Arguments.of("java.lang.String", """
						import java.util.Comparator;
						class P { void m() { Comparator<String> c = (a, b) -> { return a; }; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						import java.util.Comparator;
						class P { void m() { Comparator c = (a, b) -> { return a; }; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						import java.util.Comparator;
						class P { void m() { Comparator<? super String> c = (a, b) -> { return a; }; } }
						"""),
				Arguments.of("long", """
						interface Op { int apply(long v); }
						class P { void m() { Op o = q -> { return q; }; } }
						"""),
				Arguments.of("java.lang.String", """
						interface Op<T> { T apply(T v); }
						class P { void m() { Op<String> o = q -> { return q; }; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						interface Op<T> { T apply(T v); }
						class P { void m() { Op<?> o = q -> { return q; }; } }
						"""),
				Arguments.of("int", """
						interface Op { int apply(int v); }
						class P { void m() { run(q -> { return q; }); } void run(Op... ops) { } }
						"""),
				Arguments.of(null, """
						class P { void m() { run(q -> { return q; }); } void run(Unknown... ops) { } }
						"""),
				Arguments.of(null, """
						interface A { int a(int v); }
						interface B { int b(long v); }
						class P { void m() { run(q -> { return q; }); } void run(A a) { } void run(B b) { } }
						"""),
				Arguments.of("java.lang.Integer", """
						import java.util.function.Function;
						class P { void m() { Function<String, Function<Integer, Integer>> f = s -> t -> { return t; }; } }
						"""),
				Arguments.of("java.lang.String", """
						import java.util.function.Function;
						class P { void m() { Function<String, Function<Integer, String>> f = s -> t -> { return s; }; } }
						"""),
				Arguments.of("java.lang.String", """
						import java.util.List;
						class P { void m(List<String> names) { names.replaceAll(name -> { return name; }); } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						import java.util.stream.Stream;
						class P { void m(Stream<String> items) { items.map(v -> { return v; }); } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { void m() { Object o = (IntUnaryOperator) (q -> { return q; }); } }
						"""),
				Arguments.of("int", """
						import java.util.function.IntUnaryOperator;
						class P { IntUnaryOperator m() { return q -> { return q; }; } }
						"""),
				Arguments.of(null, """
						interface Two { int apply(long v); int other(long v); }
						class P { void m() { Two o = q -> { return q; }; } }
						"""),
				Arguments.of(null, """
						interface Base { int apply(long v); }
						interface Derived extends Base { }
						class P { void m() { Derived o = q -> { return q; }; } }
						"""),
				Arguments.of(null, """
						import java.util.function.IntUnaryOperator;
						class P { void m() { IntUnaryOperator o = (a, b) -> { return b; }; } }
						"""),
				Arguments.of(null, """
						class P { void m() { Object o = q -> { return q; }; } }
						"""),
				Arguments.of("java.lang.String[]", """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedVarargsBoxDiamond;
						class P { void m() { ClasspathSharedVarargsBoxDiamond d = parts -> { return parts; }; } }
						"""),
				Arguments.of("java.lang.String[]", """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedVarargsBoxDiamond;
						class P { void m() { ClasspathSharedVarargsBoxDiamond<Object> d = parts -> { return parts; }; } }
						""")
		);
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST lastFunctionalExpression(@Nonnull DetailAST node) {
		DetailAST found = null;
		for (var n = node; n != null; n = n.getNextSibling()) {
			if (n.getType() == TokenTypes.LAMBDA || n.getType() == TokenTypes.METHOD_REF)
				found = n;

			final var deeper = n.getFirstChild() == null ? null : lastFunctionalExpression(n.getFirstChild());
			if (deeper != null)
				found = deeper;
		}
		return found;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST lastReturnExpression(@Nonnull DetailAST node) {
		DetailAST found = null;
		for (var n = node; n != null; n = n.getNextSibling()) {
			if (n.getType() == TokenTypes.LITERAL_RETURN) {
				final var expr = n.findFirstToken(TokenTypes.EXPR);
				if (expr != null && expr.getFirstChild() != null)
					found = expr.getFirstChild();
			}
			final var deeper = n.getFirstChild() == null ? null : lastReturnExpression(n.getFirstChild());
			if (deeper != null)
				found = deeper;
		}
		return found;
	}

	/**
	 * A pattern {@code v} of each member kind that may still bind the last read of {@code v} past
	 * its modelled scope, beside a read in another member and a pattern in a nested type's member. An
	 * enum constant's argument pattern is taken to reach the constant's body, where javac binds the
	 * field instead (a false negative on purpose), while a body method's pattern does not reach a
	 * sibling body method. Every source compiles.
	 */
	@Nonnull
	private static Stream<Arguments> mayBindPatternProvider() {
		return Stream.of(
				Arguments.of(
						true,
						"import java.util.*; class P { List<String> v; P(Object o) { if (o instanceof Map<?, ?> v) {} v.get(0); } }"
				),
				Arguments.of(
						true,
						"import java.util.*; record P(Object o) { static List<String> v; P { if (o instanceof Map<?, ?> v) {} v.get(0); } }"
				),
				Arguments.of(
						true,
						"import java.util.*; class P { List<String> v; { Object o = null; if (o instanceof Map<?, ?> v) {} v.get(0); } }"
				),
				Arguments.of(
						true,
						"import java.util.*; class P { static List<String> v; static { Object o = null; if (o instanceof Map<?, ?> v) {} v.get(0); } }"
				),
				Arguments.of(
						true,
						"import java.util.*; class P { static Object o; static List<String> v; Object w = o instanceof Map<?, ?> v ? v : null; }"
				),
				Arguments.of(
						true,
						"enum E { A(of() instanceof String v ? v : \"\"); static Object of() { return null; } E(Object f) {} }"
				),
				Arguments.of(
						true,
						"enum E { A { void f(Object o) { if (o instanceof String v) {} v.length(); } }; static String v = \"\"; }"
				),
				Arguments.of(
						false,
						"import java.util.*; class P { List<String> v; P(Object o) { if (o instanceof Map<?, ?> v) {} } void m() { v.get(0); } }"
				),
				Arguments.of(
						false,
						"class P { static String v; static class N { void h(Object o) { if (o instanceof String v) {} } void g() { v.length(); } } }"
				),
				Arguments.of(
						false,
						"class P { static String v; enum N { A; void h(Object o) { if (o instanceof String v) {} } void g() { v.length(); } } }"
				),
				Arguments.of(
						false,
						"class P { static String v; interface N { default void h(Object o) { if (o instanceof String v) {} } default void g() { v.length(); } } }"
				),
				Arguments.of(
						false,
						"class P { static String v; record N() { void h(Object o) { if (o instanceof String v) {} } void g() { v.length(); } } }"
				),
				Arguments.of(
						false,
						"class P { static String v; @interface N { class Q { void h(Object o) { if (o instanceof String v) {} } } class Q2 { void g() { v.length(); } } } }"
				),
				Arguments.of(
						true,
						"enum E { A(of() instanceof String v ? v : \"\") { void g() { v.length(); } }; static String v = \"\"; static Object of() { return null; } E(Object f) {} }"
				),
				Arguments.of(
						false,
						"enum E { A { void f(Object o) { if (o instanceof String v) {} } void g() { v.length(); } }; static String v = \"\"; }"
				)
		);
	}

	@CheckReturnValue
	private static boolean namesImportedTypeAtCall(@Nonnull ProvenTypes types, @Nonnull DetailAST root) {
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		return types.namesImportedType(call.getFirstChild().getFirstChild(), call);
	}

	/**
	 * A class's simple name written before the last call, beside a static import or supertype that
	 * may bring in a field or member type of that name, or a type import that may bring in another
	 * class of it, with the answers of {@link ProvenTypes#namesImportedType} and then
	 * {@link ProvenTypes#namesImportedJdkType}. Only the latter takes a class it cannot read to bring
	 * in no such field or member type, and only through an on-demand import or a supertype: a single
	 * import of the name says the name is a member there. Only the latter needs the class the type
	 * imports and {@code java.lang} bring in to be the JDK one asked for ({@link #jdkFqcn}), so a name
	 * no import supplies is none, and neither is another package's class of the name, a JDK one
	 * included.
	 */
	@Nonnull
	private static Stream<Arguments> namesImportedTypeStaticImportsProvider() {
		final var asList = "class P { List<String> m() { return Arrays.asList(\"a\", \"b\"); } }";
		final var assertNull = "class P { void m(Object v) { Assert.assertEquals(null, v); } }";
		final var fields = "com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields";
		final var format = "class P { Object m(Object v) { return String.format(\"a %s\", v); } }";
		final var helpers = "com.etk2000.checkstyle.testhelpers.";
		final var holders = helpers + "ClasspathJdkNamedMembers.";
		final var jdkImports = "import java.util.Arrays; import java.util.List; ";
		final var lists = "List<CharSequence> m() { return Arrays.asList(\"a\", \"b\"); } }";
		final var outer = "static class Outer<T> { class Inner%s {} } ";
		final var single = "class P { Object m() { return Arrays.asList(\"a\"); } }";
		final var sub = "static class Sub extends Outer<Object>.Inner { Sub(Outer<Object> o) { o.super(); } "
				+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } } ";
		return Stream.of(
				Arguments.of(true, true, jdkImports + "class P { " + outer.formatted("") + sub + "}"),
				Arguments.of(
						false,
						false,
						jdkImports + "class P extends " + helpers + "ClasspathGenericInnerMembers<Object>.ArraysInner { P(" + helpers
								+ "ClasspathGenericInnerMembers<Object> o) { o.super(); } List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						true,
						true,
						jdkImports + "class P extends " + helpers + "ClasspathGenericOuter<Object>.Inner { P(" + helpers
								+ "ClasspathGenericOuter<Object> o) { o.super(); } List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						false,
						true,
						jdkImports + "class P extends com.nonexistent.Outer<Object>.Inner { P(com.nonexistent.Outer<Object> o) { o.super(); } "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						false, false, jdkImports + "class P { " + outer.formatted(" extends " + fields) + sub + "}"
				),
				Arguments.of(
						false,
						true,
						jdkImports
								+ "class P extends Missing { List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						true,
						true,
						"import static " + helpers + "ClasspathGenericInnerMembers.ArraysInner.*; " + jdkImports
								+ asList
				),
				Arguments.of(
						true,
						false,
						"import " + holders + "ArraysHolder.Arrays; import java.util.List; class P { " + lists
				),
				Arguments.of(true, false, "import com.nonexistent.Arrays; " + single),
				Arguments.of(true, false, "import javax.nonexistent.Arrays; " + single),
				Arguments.of(
						true,
						false,
						"import java.sql.Date; class P { Object m() { return Date.valueOf(\"2020-01-01\"); } }"
				),
				Arguments.of(
						true,
						true,
						"import java.util.Date; class P { Object m() { return Date.parse(\"2020-01-01\"); } }"
				),
				Arguments.of(true, true, "import java.util.Arrays; " + single),
				Arguments.of(true, true, "import java.util.*; " + single),
				Arguments.of(
						false,
						false,
						"import static " + holders + "ArraysHolder.Arrays; import java.util.List; class P { " + lists
				),
				Arguments.of(
						true,
						true,
						"import static " + holders + "CollectionsHolder.Collections; " + jdkImports
								+ "class P { Object holder() { return new Collections(); } List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(true, true, "import java.lang.String; " + format),
				Arguments.of(true, false, "import " + holders + "StringHolder.String; " + format),
				Arguments.of(
						true,
						false,
						"import com.nonexistent.Collectors; class P { Object m() { return Collectors.toList(); } }"
				),
				Arguments.of(
						true,
						true,
						"import java.util.stream.Collectors; class P { Object m() { return Collectors.toList(); } }"
				),
				Arguments.of(
						false,
						false,
						"import static " + holders + "ArraysHolder.*; import java.util.List; class P { " + lists
				),
				Arguments.of(
						true, false, "import " + holders + "ArraysHolder.*; import java.util.List; class P { " + lists
				),
				Arguments.of(true, false, "import com.nonexistent.*; import java.util.List; " + single),
				Arguments.of(true, true, "import com.nonexistent.*; import java.util.*; " + single),
				Arguments.of(false, false, "import static com.nonexistent.Holder.*; import java.util.*; " + single),
				Arguments.of(true, true, "import " + helpers + "*; import java.util.*; " + single),
				Arguments.of(
						true, true, "import static " + holders + "ArraysHolder.*; import java.util.Arrays; " + single
				),
				Arguments.of(true, true, "import " + holders + "ArraysHolder.*; import java.util.Arrays; " + single),
				Arguments.of(true, false, single),
				Arguments.of(true, true, format),
				Arguments.of(true, false, "class P { Object m() { return Collectors.toList(); } }"),
				Arguments.of(
						true, true, "import java.util.stream.*; class P { Object m() { return Collectors.toList(); } }"
				),
				Arguments.of(
						false,
						false,
						"import org.junit.*; import static " + helpers + "ClasspathAssertMemberType.Assert; "
								+ assertNull
				),
				Arguments.of(
						true,
						false,
						"import org.junit.Assert; import static " + helpers + "ClasspathAssertMemberType.*; "
								+ assertNull
				),
				Arguments.of(
						true,
						false,
						"import " + helpers + "ClasspathAssertMemberType.*; import org.junit.Assert; " + assertNull
				),
				Arguments.of(
						false,
						false,
						"import static " + fields + ".Arrays; import java.util.Arrays; import java.util.List; " + asList
				),
				Arguments.of(
						true,
						true,
						"import static " + fields + ".Collections; import java.util.Arrays; import java.util.List; "
								+ "class P { Object holder() { return Collections; } List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						true,
						true,
						"import static " + fields + ".Collectors; import java.util.stream.Collectors; "
								+ "class P { Object m() { System.out.println(Collectors()); return Collectors.toList(); } }"
				),
				Arguments.of(
						false,
						false,
						"import static com.nonexistent.Holder.Arrays; import java.util.Arrays; import java.util.List; "
								+ asList
				),
				Arguments.of(
						false,
						false,
						"import static " + fields + ".*; import java.util.Arrays; import java.util.List; " + asList
				),
				Arguments.of(
						true,
						true,
						"import static " + fields
								+ ".*; import java.util.stream.Collectors; class P { Object m() { return Collectors.toList(); } }"
				),
				Arguments.of(
						true,
						true,
						"import static com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants.*; import java.util.Arrays; import java.util.List; " + asList
				),
				Arguments.of(
						false,
						false,
						"import static com.nonexistent.Holder.*; import java.util.Arrays; import java.util.List; "
								+ asList
				),
				Arguments.of(
						false,
						false,
						"package p; import static p.P.Holder.*; import java.util.Arrays; import java.util.List; class P { "
								+ "static class Holder { static final Lister Arrays = new Lister(); } "
								+ "static class Lister { List<String> asList(String... items) { return null; } } "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						true,
						true,
						"package p; import static p.P.Holder.*; import java.util.Arrays; import java.util.List; class P { "
								+ "static class Holder { static final Lister Items = new Lister(); } "
								+ "static class Lister { List<String> asList(String... items) { return null; } } "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						false,
						true,
						"import java.util.Arrays; import java.util.List; class P extends com.nonexistent.Base { "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						true,
						true,
						"import java.util.Arrays; import java.util.List; class P extends com.etk2000.checkstyle.testhelpers.ClasspathPlainField { "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				),
				Arguments.of(
						false,
						false,
						"import java.util.Arrays; import java.util.List; class P extends " + fields + " { "
								+ "List<String> m() { return Arrays.asList(\"a\", \"b\"); } }"
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> nodes(@Nonnull DetailAST root, int type) {
		final var found = new ArrayList<DetailAST>();
		for (var n = root; n != null; n = n.getNextSibling()) {
			if (n.getType() == type)
				found.add(n);
			if (n.getFirstChild() != null)
				found.addAll(nodes(n.getFirstChild(), type));
		}
		return found;
	}

	/**
	 * A call qualified by a name that is both a type the imports bring in and a field a static
	 * import may bring in, which obscures the type (JLS 6.4.2): the field's {@code hash} returns
	 * {@code Integer} where {@code java.util.Objects.hash} returns {@code int}. A static import of a
	 * method of the name brings in no variable, so the type stays.
	 */
	@Nonnull
	private static Stream<Arguments> obscuringStaticImportKeyProvider() {
		final var bindings = "com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings";
		final var hash = "class P { Object m() { return Objects.hash(new Object[] {\"a\"}); } }";
		return Stream.of(
				Arguments.of("int", "import java.util.Objects; " + hash),
				Arguments.of(null, "import static " + bindings + ".Objects; import java.util.Objects; " + hash),
				Arguments.of(null, "import static " + bindings + ".*; import java.util.Objects; " + hash),
				Arguments.of(
						"java.nio.charset.Charset",
						"import static " + bindings
								+ ".Charset; import java.nio.charset.Charset; class P { Object m() { return Charset.defaultCharset(); } }"
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseSource(@Nonnull String source) throws Exception {
		final var sourceFile = File.createTempFile("proven", ".java");
		try {
			Files.writeString(sourceFile.toPath(), source);
			return JavaParser.parseFileText(
					new FileText(sourceFile, StandardCharsets.UTF_8.name()), Options.WITHOUT_COMMENTS
			);
		}
		finally {
			sourceFile.delete();
		}
	}

	/**
	 * A member of a generic class read through a raw type, as a receiver, a supertype, an anonymous
	 * class's {@code new} or a lambda's target, beside the same read through a parameterised or
	 * wildcard one. An instance member of a raw type, a generic method's included, reads as its
	 * erasure (JLS 4.8, 9.9), a type variable's unknown, while a static one never is; a class that is
	 * neither generic nor an inner class of one keeps its members as written even above a raw type.
	 * An inner class of a generic class that the file cannot tell is raw proves only a type without
	 * arguments, and nothing for a member its classpath supertype types with a type variable: read
	 * through a raw {@code Outer}, {@code get(0)} of {@code Inner extends ArrayList<String>} is an
	 * {@code Object}.
	 */
	@Nonnull
	private static Stream<Arguments> rawMemberKeyProvider() {
		final var base = "import java.util.List; import java.util.function.Function; class P { static class Base<T> { "
				+ "List<String> names() { return null; } List<String> field; T item; static List<String> statics() { return null; } "
				+ "static List<String> CONSTANT; <U> List<String> wrap(U u) { return null; } T value() { return null; } "
				+ "String name() { return \"\"; } void run(Function<String, Object> f) {} } ";
		final var outer = "import java.util.List; class P { static class Outer<T> { class Inner { List<String> names() { return null; } "
				+ "String name() { return \"\"; } } } ";
		final var erasureSam = "com.etk2000.checkstyle.testhelpers.ClasspathRawErasureSam";
		final var classpathList =
				"class P { static class Outer<T> { class Inner extends java.util.ArrayList<String> {} } ";
		final var classpathField =
				"class P { static class Outer<T> { class Inner extends com.etk2000.checkstyle.ReflectionUtilTest.ListFieldBox<String> {} } ";
		final var classpathValueField =
				"class P { static class Outer<T> { class Inner extends com.etk2000.checkstyle.testhelpers.ClasspathValueField<String> {} } ";
		final var genericOuter = "class P { static class G<U> extends com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String>.Inner { "
				+ "G(com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String> o) { o.super(); } } ";
		final var innerFields =
				"import java.util.List; class P { static class Outer<T> { class Inner { List<String> items; String label; } } ";
		final var nestedArguments = "import java.util.List; import java.util.Map; class P { static class Base<T> { "
				+ "Map<List<String>, String> pairs() { return null; } List<String>[] lists() { return null; } } ";
		final var raw =
				"static class Sub extends Outer.Inner { Sub(Outer<?> o) { o.super(); } Object m() { return %s; } } }";
		final var typed =
				"static class Sub extends Outer<String>.Inner { Sub(Outer<String> o) { o.super(); } Object m() { return %s; } } }";
		final var inherited =
				"static class Host extends Outer<Object> { class Sub extends Inner { Object m() { return %s; } } } }";
		return Stream.of(
				Arguments.of("java.util.List", base + "Object m(Base b) { return b.names(); } }"),
				Arguments.of(
						"java.util.List<java.lang.String>", base + "Object m(Base<Integer> b) { return b.names(); } }"
				),
				Arguments.of("java.util.List<java.lang.String>", base + "Object m(Base<?> b) { return b.names(); } }"),
				Arguments.of("java.util.List<java.lang.String>", base + "Object m() { return Base.statics(); } }"),
				Arguments.of("java.util.List<java.lang.String>", base + "Object m(Base b) { return b.statics(); } }"),
				Arguments.of("java.util.List", base + "Object m(Base b) { return b.wrap(1); } }"),
				Arguments.of(
						"java.util.List<java.lang.String>", base + "Object m(Base<Integer> b) { return b.wrap(1); } }"
				),
				Arguments.of("java.util.List", base + "Object m(Base b) { return b.field; } }"),
				Arguments.of(
						"java.util.List<java.lang.String>", base + "Object m(Base<Integer> b) { return b.field; } }"
				),
				Arguments.of("java.util.List<java.lang.String>", base + "Object m(Base b) { return b.CONSTANT; } }"),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { interface I<T> { List<String> NAMES = null; } Object m(I i) { return i.NAMES; } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { interface I<T> { List<String> NAMES = null; } static class X implements I { Object m() { return NAMES; } } }"
				),
				Arguments.of(UNKNOWN_TYPE_KEY, base + "Object m(Base b) { return b.value(); } }"),
				Arguments.of("java.lang.Integer", base + "Object m(Base<Integer> b) { return b.value(); } }"),
				Arguments.of("java.lang.String", base + "Object m(Base b) { return b.name(); } }"),
				Arguments.of(
						"java.util.List", base + "static class Sub extends Base { Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						base + "static class Sub extends Base<Integer> { Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.util.List", base + "static class Sub extends Base { Object m() { return field; } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						base + "static class Sub extends Base<Integer> { Object m() { return field; } } }"
				),
				Arguments.of(
						"java.util.List", base + "static class Sub extends Base { Object m() { return this.field; } } }"
				),
				Arguments.of(
						"java.lang.String",
						base + "static class Sub extends Base<String> { Object m() { return item; } } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY, base + "static class Sub extends Base { Object m() { return item; } } }"
				),
				Arguments.of(
						"java.util.List",
						base + "static class Sub extends Base { Object m() { return super.names(); } } }"
				),
				Arguments.of(
						"java.util.List",
						base + "static class Sub extends Base { Object m() { return super.field; } } }"
				),
				Arguments.of(
						"java.util.List",
						base + "static class Sub extends Base {} Object m(Sub s) { return s.names(); } }"
				),
				Arguments.of(
						"java.util.List",
						base + "static class Mid<T> extends Base<T> {} static class Sub extends Mid { Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						base + "static class Mid<T> extends Base<T> {} static class Sub extends Mid<Integer> { Object m() { return names(); } } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { static class Plain { List<String> names() { return null; } } static class G<T> extends Plain {} "
								+ "Object m(G g) { return g.names(); } }"
				),
				Arguments.of(
						"java.util.List",
						outer + "static class G<U> extends Outer<String>.Inner { G(Outer<String> o) { o.super(); } } Object m(G g) { return g.names(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						outer + "static class G<U> extends Outer<String>.Inner { G(Outer<String> o) { o.super(); } } Object m(G<Integer> g) { return g.names(); } }"
				),
				Arguments.of(
						"java.util.List",
						base + "Object make() { return new Base() { Object m() { return names(); } }; } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						base + "Object make() { return new Base<Integer>() { Object m() { return names(); } }; } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						outer + "static class Host extends Outer<Object> { Object make() { return new Inner() { Object m() { return names(); } }; } } }"
				),
				Arguments.of(
						"java.lang.String",
						outer + "static class Host extends Outer<Object> { Object make() { return new Inner() { Object m() { return name(); } }; } } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						outer + "static class Host extends Outer<Object> { class Sub extends Inner { Object m() { return names(); } } } }"
				),
				Arguments.of(
						"java.util.List",
						"import java.util.List; class P { record R<T>(List<String> xs) {} Object m(R r) { return r.xs(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record R<T>(List<String> xs) {} Object m(R<Integer> r) { return r.xs(); } }"
				),
				Arguments.of(UNKNOWN_TYPE_KEY, base + "void m(Base b) { b.run(x -> { return x; }); } }"),
				Arguments.of("java.lang.String", base + "void m(Base<Integer> b) { b.run(x -> { return x; }); } }"),
				Arguments.of(
						"java.util.List",
						"import java.util.List; interface Fn<T> { Object take(List<String> l, T t); } class P { void m() { Fn f = (l, t) -> { return l; }; } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; interface Fn<T> { Object take(List<String> l, T t); } class P { void m() { Fn<Integer> f = (l, t) -> { return l; }; } }"
				),
				Arguments.of(
						"java.util.List", "class P { void m() { " + erasureSam + " f = (l, t) -> { return l; }; } }"
				),
				Arguments.of(
						UNKNOWN_TYPE_KEY, "class P { void m() { " + erasureSam + " f = (l, t) -> { return t; }; } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"class P { void m() { " + erasureSam + "<Integer> f = (l, t) -> { return l; }; } }"
				),
				Arguments.of("java.util.List", classpathList + raw.formatted("subList(0, 1)")),
				Arguments.of("java.util.List<java.lang.String>", classpathList + typed.formatted("subList(0, 1)")),
				Arguments.of(UNKNOWN_TYPE_KEY, classpathList + inherited.formatted("subList(0, 1)")),
				Arguments.of(UNKNOWN_TYPE_KEY, classpathList + inherited.formatted("get(0)")),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						classpathList + inherited.replace("Outer<Object>", "Outer").formatted("get(0)")
				),
				Arguments.of("java.util.List", classpathField + raw.formatted("this.items")),
				Arguments.of("java.util.List<java.lang.String>", classpathField + typed.formatted("this.items")),
				Arguments.of(UNKNOWN_TYPE_KEY, classpathField + inherited.formatted("this.items")),
				Arguments.of(UNKNOWN_TYPE_KEY, classpathValueField + inherited.formatted("this.value")),
				Arguments.of(
						"java.util.Set<java.lang.String>",
						"class P { static class G<T> extends java.util.Properties {} Object m(G g) { return g.stringPropertyNames(); } }"
				),
				Arguments.of(
						"java.util.List",
						"import java.util.List; class P { static class Base<T> { List<String> names() { return null; } } static class Outer<T> { class Inner extends Base {} } "
								+ "static class Host extends Outer<Object> { class Sub extends Inner { Object m() { return names(); } } } }"
				),
				Arguments.of(
						"java.util.List",
						"class P { static class Outer<T> { class Inner extends java.util.ArrayList {} } "
								+ inherited.formatted("subList(0, 1)")
				),
				Arguments.of(UNKNOWN_TYPE_KEY, innerFields + inherited.formatted("items")),
				Arguments.of("java.lang.String", innerFields + inherited.formatted("label")),
				Arguments.of("java.util.List", genericOuter + "Object m(G g) { return g.names(); } }"),
				Arguments.of(
						"java.util.List<java.lang.String>",
						genericOuter + "Object m(G<Integer> g) { return g.names(); } }"
				),
				Arguments.of("java.util.Map", nestedArguments + "Object m(Base b) { return b.pairs(); } }"),
				Arguments.of("java.util.List[]", nestedArguments + "Object m(Base b) { return b.lists(); } }")
		);
	}

	/** Every {@code IDENT} named {@code name} under {@code root} that is not the name a parameter or variable declares, in source order. */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> reads(@Nonnull DetailAST root, @Nonnull String name) {
		final var found = new ArrayList<DetailAST>();
		for (var n = root; n != null; n = n.getNextSibling()) {
			final var parent = n.getParent();
			if (n.getType() == TokenTypes.IDENT
					&& name.equals(n.getText())
					&& parent.getType() != TokenTypes.PARAMETER_DEF
					&& parent.getType() != TokenTypes.VARIABLE_DEF)
				found.add(n);
			if (n.getFirstChild() != null)
				found.addAll(reads(n.getFirstChild(), name));
		}
		return found;
	}

	/**
	 * A record component read in its record's body, typed by a name the record's own member type
	 * takes in its header (JLS 6.3), even ahead of a type parameter of the name, beside one nothing
	 * takes, a type parameter alone, and an interface that cannot be read.
	 */
	@Nonnull
	private static Stream<Arguments> recordComponentReadKeyProvider() {
		return Stream.of(
				Arguments.of("#1:44", "record P(String text) { static class String {} Object m() { return text; } }"),
				Arguments.of("java.lang.String", "record P(String text) { Object m() { return text; } }"),
				Arguments.of(
						UNKNOWN_TYPE_KEY,
						"record P(String text) implements com.nonexistent.Named { Object m() { return text; } }"
				),
				Arguments.of(
						"#1:52", "record P<String>(String text) { static class String {} Object m() { return text; } }"
				),
				Arguments.of("'1:9", "record P<String>(String text) { Object m() { return text; } }")
		);
	}

	/**
	 * A type name asked at a record's header, where the record's declared and inherited member types
	 * are in scope (JLS 6.3), beside the member scopes that do not reach it, and at the implements
	 * clause and a type parameter's bound, which are no part of the header (JLS 8.10).
	 */
	@Nonnull
	private static Stream<Arguments> recordHeaderShadowProvider() {
		final var component = TokenTypes.RECORD_COMPONENT_DEF;
		return Stream.of(
				Arguments.of(true, "String", component, "record P(String probe) { static class String {} }"),
				Arguments.of(false, "String", component, "record P(String probe) { static class Text {} }"),
				Arguments.of(
						false,
						"String",
						component,
						"record P(String probe) { static class Holder { static class String {} } }"
				),
				Arguments.of(false, "String", component, "record P(String probe) { void m() { class String {} } }"),
				Arguments.of(
						true,
						"String",
						component,
						"interface Named { class String {} } record P(String probe) implements Named {}"
				),
				Arguments.of(
						false, "String", component, "interface Named {} record P(String probe) implements Named {}"
				),
				Arguments.of(
						true,
						"String",
						component,
						"interface Named { class String {} } interface Other extends Named {} record P(String probe) implements Other {}"
				),
				Arguments.of(
						true,
						"String",
						component,
						"record P(String probe) implements com.etk2000.checkstyle.testhelpers.ClasspathStringMemberInterface {}"
				),
				Arguments.of(false, "String", component, "record P(String probe) implements com.nonexistent.Named {}"),
				Arguments.of(
						true, "String", component, "record P(String probe) { void m() {} static class String {} }"
				),
				Arguments.of(true, "String", component, "record P<String>(String probe) {}"),
				Arguments.of(true, "String", component, "class O { static class String {} record P(String probe) {} }"),
				Arguments.of(
						true,
						"String",
						component,
						"record O(int x) { static class String {} record P(String probe) {} }"
				),
				Arguments.of(
						false,
						"java.lang.String",
						component,
						"record P(java.lang.String probe) { static class String {} }"
				),
				Arguments.of(true, "String", component, "record P(String probe) { enum String { A } }"),
				Arguments.of(
						false,
						"String",
						TokenTypes.IMPLEMENTS_CLAUSE,
						"record P(int x) implements Comparable<String> { static class String {} public int compareTo(java.lang.String o) { return 0; } }"
				),
				Arguments.of(
						false,
						"String",
						TokenTypes.TYPE_UPPER_BOUNDS,
						"record P<T extends String>(T probe) { static class String {} }"
				)
		);
	}

	/**
	 * A record pattern's {@code var} component reads the type its record declares the component with,
	 * through the arguments the pattern writes, beside a component that writes its type. A record this
	 * file does not declare, or a generic one whose pattern writes no arguments, gives nothing.
	 */
	@Nonnull
	private static Stream<Arguments> recordPatternComponentKeyProvider() {
		return Stream.of(
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record Box(List<String> m) {} Object f(Object o) { if (o instanceof Box(var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"package p; import java.util.List; class P { record Box(List<String> m) {} Object f(Object o) { if (o instanceof Box(var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record Box<T>(List<T> m) {} Object f(Box<String> o) { if (o instanceof Box<String>(var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						null,
						"import java.util.List; class P { record Box<T>(List<T> m) {} Object f(Box<String> o) { if (o instanceof Box(var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<" + UNKNOWN_TYPE_KEY + ">",
						"import java.util.List; class P { record Box<T>(List<T> m) {} Object f(Box<? extends CharSequence> o) { if (o instanceof Box<? extends CharSequence>(var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record In(List<String> m) {} record Box(In in) {} Object f(Object o) { if (o instanceof Box(In(var m))) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record Box(int n, List<String> m) {} Object f(Object o) { if (o instanceof Box(var n, var m)) return m; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"int",
						"import java.util.List; class P { record Box(int n, List<String> m) {} Object f(Object o) { if (o instanceof Box(var n, var m)) return n; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.lang.String[]",
						"class P { record V(String... xs) {} Object f(Object o) { if (o instanceof V(var xs)) return xs; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"import java.util.List; class P { record Box(List<String> m) {} Object f(Object o) { switch (o) { case Box(var m) -> { return m; } default -> throw new IllegalStateException(); } } }"
				),
				Arguments.of(
						null,
						"import jdk.net.UnixDomainPrincipal; class P { Object f(Object o) { if (o instanceof UnixDomainPrincipal(var user, var group)) return user; throw new IllegalStateException(); } }"
				),
				Arguments.of(
						"java.util.List<java.lang.String>",
						"package p; import java.util.List; class P { record Box(List<String> m) {} Object f(Object o) { if (o instanceof Box(List<String> m)) return m; throw new IllegalStateException(); } }"
				)
		);
	}

	/** The key of the expression the last {@code return} in {@code source} hands back. */
	@CheckReturnValue
	@Nullable
	private static String returnedKey(@Nonnull String source) throws Exception {
		final var root = parseSource(source);
		final var returned = requireNonNull(lastReturnExpression(root), "no return expression");
		return ProvenTypes.forRoot(root).keyOf(returned);
	}

	/** The type the body holding the last {@code return} in {@code source} gives it. */
	@CheckReturnValue
	@Nullable
	private static String returnScopeKey(@Nonnull String source) throws Exception {
		final var root = parseSource(source);
		final var returned = nodes(root, TokenTypes.LITERAL_RETURN).getLast();
		return ProvenTypes.forRoot(root).returnedTypeKey(returned);
	}

	/**
	 * The type a {@code return}'s own body gives it: none from a constructor, initializer or compact
	 * constructor (these do not compile, but each parses), and a method's or a lambda's result type,
	 * read from its functional interface on the classpath or in the file.
	 */
	@Nonnull
	private static Stream<Arguments> returnScopeKeyProvider() {
		return Stream.of(
				Arguments.of(null, """
						class P { P() { return 1L; } }
						"""),
				Arguments.of(null, """
						class P { long m() { class C { C() { return 1L; } } } }
						"""),
				Arguments.of(null, """
						class P { static { return 1L; } }
						"""),
				Arguments.of(null, """
						class P { { return 1L; } }
						"""),
				Arguments.of(null, """
						record R(long v) { R { return 1L; } }
						"""),
				Arguments.of("long", """
						class P { long m() { return 1L; } }
						"""),
				Arguments.of("long", """
						import java.util.function.LongSupplier;
						class P { void m() { LongSupplier s = () -> { return 1L; }; } }
						"""),
				Arguments.of("java.lang.String", """
						import com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond;
						class P { void m() { ClasspathObjectStringDiamond d = () -> { return ""; }; } }
						"""),
				Arguments.of(null, """
						import com.etk2000.checkstyle.ReflectionUtilTest.BoundedBoxNumberDiamond;
						abstract class Local extends Number { }
						class P { void m() { BoundedBoxNumberDiamond<Local> d = () -> { return null; }; } }
						"""),
				Arguments.of("#2:36", """
						import com.etk2000.checkstyle.ReflectionUtilTest.NumberBoxNumberDiamond;
						abstract class Local extends Number { }
						class P { void m() { NumberBoxNumberDiamond<Local> d = () -> { return null; }; } }
						"""),
				Arguments.of(null, """
						interface Wide { Object m(); }
						interface Narrow { String m(); }
						interface Both extends Wide, Narrow { }
						class P { void m() { Both b = () -> { return ""; }; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						import com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond;
						class P { void m() { ClasspathSharedBoxDiamond s = () -> { return ""; }; } }
						"""),
				Arguments.of("java.util.List<java.lang.String>[]", """
						import com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond;
						class P { void m() { ClasspathListArrayDiamond d = () -> { return null; }; } }
						"""),
				Arguments.of("java.util.List<java.lang.String>[]", """
						import com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond;
						class P { void m() { ClasspathRawListArrayDiamond d = () -> { return null; }; } }
						"""),
				Arguments.of("java.util.List<java.lang.Integer>", """
						import com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond;
						class P { void m() { ClasspathWildcardListDiamond d = () -> { return null; }; } }
						"""),
				Arguments.of(null, """
						import com.etk2000.checkstyle.testhelpers.ClasspathUseSiteSubstitutedDiamond;
						class P { void m() { ClasspathUseSiteSubstitutedDiamond<String> k = value -> { return; }; } }
						""")
		);
	}

	/**
	 * A type name asked at the {@code probe(0)} call, beside each kind of declaration that does or does
	 * not take its leading simple name there. A supertype that cannot be read passes no member type
	 * down, and a type declared in the class itself still takes the name beside one.
	 */
	@Nonnull
	private static Stream<Arguments> shadowedAtProvider() {
		final var probe = "static void probe(Object o) {} ";
		final var call = "void m() { probe(0); } ";
		final var helpers = "com.etk2000.checkstyle.testhelpers.";
		final var nested = "static class String {}";
		final var outer = "static class Outer<T> { class Inner { %s } } ";
		final var sub = "static class Sub extends %s { Sub(%s o) { o.super(); } " + probe + call + "} ";
		final var parameterized = sub.formatted("Outer<Object>.Inner", "Outer<Object>");
		return Stream.of(
				Arguments.of(true, "String", "class P { " + outer.formatted(nested) + parameterized + "}"),
				Arguments.of(
						true,
						"String",
						"class P { " + outer.formatted(nested) + sub.formatted("Outer.Inner", "Outer<?>") + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Host extends Outer<Object> { class Sub extends Inner { " + probe + call
								+ "} } " + outer.formatted(nested) + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Host extends Outer<Object> { Object make() { return new Inner() { " + call + "}; } " + probe + "} "
								+ outer.formatted(nested) + "}"
				),
				Arguments.of(
						false,
						"String",
						"class P { static class Host extends Outer<Object> { Object make() { return new Inner() { " + call + "}; } " + probe + "} "
								+ outer.formatted("static class Text {}") + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Base<T> { " + nested + " } static class Sub extends Base<Missing> { "
								+ probe + call + "} }"
				),
				Arguments.of(
						false, "String", "class P { " + outer.formatted("static class Text {}") + parameterized + "}"
				),
				Arguments.of(
						false,
						"String",
						"class P { static class Outer<T> { " + nested + " class Inner {} } " + parameterized + "}"
				),
				Arguments.of(
						false,
						"String",
						"class P extends com.nonexistent.Outer<Object>.Inner { P(com.nonexistent.Outer<Object> o) { o.super(); } " + probe + call + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Outer<A> { class Mid<B> { class Inner { " + nested + " } } } "
								+ sub.formatted("Outer<Object>.Mid<Object>.Inner", "Outer<Object>.Mid<Object>") + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Outer { static class Mid<B> { class Inner { " + nested + " } } } "
								+ sub.formatted("Outer.Mid<Object>.Inner", "Outer.Mid<Object>") + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P extends " + helpers + "ClasspathGenericInnerMembers<Object>.StringInner { P(" + helpers
								+ "ClasspathGenericInnerMembers<Object> o) { o.super(); } " + probe + call + "}"
				),
				Arguments.of(
						false,
						"String",
						"class P extends " + helpers + "ClasspathGenericOuter<Object>.Inner { P(" + helpers + "ClasspathGenericOuter<Object> o) { o.super(); } "
								+ probe + call + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Outer<T> { class Inner { " + nested + " } class Sub extends Inner { "
								+ probe + call + "} } }"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Outer<T> { class Inner extends Base {} } static class Base { " + nested
								+ " } " + parameterized + "}"
				),
				Arguments.of(
						false,
						"String",
						"class P { static class Outer<T> { class Inner extends com.nonexistent.Base {} } "
								+ parameterized + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P { static class Outer<T> { class Inner<U> { " + nested + " } } "
								+ sub.formatted("Outer<Object>.Inner<Integer>", "Outer<Object>") + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P extends " + helpers + "ClasspathAmbiguousString { " + probe + call + "}"
				),
				Arguments.of(true, "String", "class P { static class String {} " + probe + call + "}"),
				Arguments.of(true, "String", "class P { " + probe + "static class String { " + call + "} }"),
				Arguments.of(true, "String", "class P { " + probe + call + "} class String {}"),
				Arguments.of(true, "String", "class P<String> { " + probe + call + "}"),
				Arguments.of(true, "String", "class P { " + probe + "<String> void m() { probe(0); } }"),
				Arguments.of(true, "String", "class P { " + probe + "void m() { class String {} probe(0); } }"),
				Arguments.of(
						true, "String", "class P { " + probe + "void m() { class String {} if (true) { probe(0); } } }"
				),
				Arguments.of(true, "String", "class P { " + probe + "void m() { record String() {} probe(0); } }"),
				Arguments.of(true, "String", "class P { " + probe + "void m() { interface String {} probe(0); } }"),
				Arguments.of(true, "String", "class P { " + probe + "void m() { enum String { A } probe(0); } }"),
				Arguments.of(true, "String", "class P { interface String {} " + probe + call + "}"),
				Arguments.of(true, "String", "class P { enum String { A } " + probe + call + "}"),
				Arguments.of(true, "String", "class P { record String() {} " + probe + call + "}"),
				Arguments.of(true, "String", "class P { @interface String {} " + probe + call + "}"),
				Arguments.of(
						true,
						"String",
						"class P { " + probe + "Object make() { return new Object() { class String {} " + call
								+ "}; } }"
				),
				Arguments.of(true, "String", "class P { " + probe + "enum E { A { class String {} " + call + "} } }"),
				Arguments.of(
						true,
						"String",
						"class P { " + probe
								+ "static class Base { static class String {} } static class Sub extends Base { " + call
								+ "} }"
				),
				Arguments.of(true, "List<String>", "class P { static class List<E> {} " + probe + call + "}"),
				Arguments.of(true, "String[]", "class P { static class String {} " + probe + call + "}"),
				Arguments.of(
						true,
						"Outer.Inner",
						"class P { static class Outer { static class Inner {} } " + probe + call + "}"
				),
				Arguments.of(
						true,
						"String",
						"package com.etk2000.checkstyle.testhelpers; class P extends ClasspathPackagePrivateString { "
								+ probe + call + "}"
				),
				Arguments.of(
						true, "Runnable", "class P extends " + helpers + "ClasspathMemberTypes { " + probe + call + "}"
				),
				Arguments.of(
						true, "Integer", "class P extends " + helpers + "ClasspathMemberTypes { " + probe + call + "}"
				),
				Arguments.of(
						true, "Short", "class P extends " + helpers + "ClasspathMemberTypes { " + probe + call + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P extends " + helpers + "ClasspathJdkNamedMembers.StringHolder { " + probe + call + "}"
				),
				Arguments.of(
						true,
						"String",
						"class P extends com.nonexistent.Base { static class String {} " + probe + call + "}"
				),
				Arguments.of(false, "java.lang.String", "class P { static class String {} " + probe + call + "}"),
				Arguments.of(false, "String", "class P { " + probe + "void m() { probe(0); class String {} } }"),
				Arguments.of(false, "String", "class P { " + probe + "void a() { class String {} } " + call + "}"),
				Arguments.of(
						false,
						"String",
						"class P { " + probe + "static class Sibling { static class String {} } static class User { "
								+ call + "} }"
				),
				Arguments.of(false, "String", "class P { static class Text {} " + probe + call + "}"),
				Arguments.of(false, "String", "enum P { String; " + probe + call + "}"),
				Arguments.of(false, "String", "class P { enum E { String } " + probe + call + "}"),
				Arguments.of(
						false,
						"String",
						"package p; class P extends " + helpers + "ClasspathPackagePrivateString { " + probe + call
								+ "}"
				),
				Arguments.of(
						false,
						"Character",
						"class P extends " + helpers + "ClasspathMemberTypes { " + probe + call + "}"
				),
				Arguments.of(
						false, "Byte", "class P extends " + helpers + "ClasspathMemberTypes { " + probe + call + "}"
				),
				Arguments.of(
						false, "String", "class P extends " + helpers + "ClasspathPlainField { " + probe + call + "}"
				),
				Arguments.of(false, "String", "class P extends com.nonexistent.Base { " + probe + call + "}"),
				Arguments.of(
						false, "String", "import com.nonexistent.Base; class P extends Base { " + probe + call + "}"
				),
				Arguments.of(false, "String", "class P extends Missing { " + probe + call + "}"),
				Arguments.of(false, "String", "class P implements com.nonexistent.Api { " + probe + call + "}"),
				Arguments.of(
						false,
						"String",
						"interface P extends com.nonexistent.Api { " + probe + "default void m() { probe(0); } }"
				),
				Arguments.of(false, "String", "enum P implements com.nonexistent.Api { A; " + probe + call + "}"),
				Arguments.of(
						false, "String", "enum P implements com.nonexistent.Api { A { " + call + "}; " + probe + "}"
				),
				Arguments.of(false, "String", "record P() implements com.nonexistent.Api { " + probe + call + "}"),
				Arguments.of(false, "String", "class P extends com.nonexistent.Base<String> { " + probe + call + "}"),
				Arguments.of(
						false,
						"String",
						"class P extends com.nonexistent.Base { " + probe + "class Inner { " + call + "} }"
				),
				Arguments.of(
						false,
						"String",
						"class P extends com.nonexistent.Base { " + probe + "Object make() { return new Object() { "
								+ call + "}; } }"
				),
				Arguments.of(
						false,
						"String",
						"class P { " + probe + "Object make() { return new com.nonexistent.Base() { " + call + "}; } }"
				),
				Arguments.of(
						true,
						"String",
						"import static " + helpers + "ClasspathJdkNamedMembers.StringHolder.String; class P { " + probe
								+ call + "}"
				),
				Arguments.of(
						true,
						"String",
						"import static " + helpers + "ClasspathJdkNamedMembers.StringHolder.*; class P { " + probe
								+ call + "}"
				),
				Arguments.of(
						false,
						"String",
						"import java.lang.String; import static " + helpers
								+ "ClasspathJdkNamedMembers.StringHolder.*; class P { " + probe + call + "}"
				),
				Arguments.of(
						true, "String", "import static com.nonexistent.Holder.String; class P { " + probe + call + "}"
				),
				Arguments.of(
						false, "String", "import static com.nonexistent.Holder.*; class P { " + probe + call + "}"
				),
				Arguments.of(
						false,
						"Paths",
						"import static " + helpers + "ClasspathStaticImportBindings.Paths; class P { " + probe + call
								+ "}"
				),
				Arguments.of(
						false,
						"String",
						"class P { " + probe
								+ "static class Mid extends com.nonexistent.Base {} static class Leaf extends Mid { "
								+ call + "} }"
				)
		);
	}

	/**
	 * A bare call that a single static import and an on-demand one both reach, as javac binds it: the
	 * single import hides every on-demand method of the name, of any arity, once it brings in a
	 * static method the file can access. It hides nothing when it brings in only a field, a member
	 * type, an instance method, an interface's static method through a class implementing it, or a
	 * package-private or protected method of another package. A class that does not load proves
	 * nothing, unless a single import that does load hides it.
	 */
	@Nonnull
	private static Stream<Arguments> staticImportCallKeyProvider() {
		final var helper = "import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportOverloads.";
		final var onDemand = helper + "OnDemand.*; ";
		final var samePackage = "package com.etk2000.checkstyle.testhelpers; ";
		return Stream.of(
				Arguments.of(
						"int",
						helper + "Single.sameParam; " + onDemand + "class P { Object m() { return sameParam(\"x\"); } }"
				),
				Arguments.of(
						"int",
						helper + "Single.otherParam; " + onDemand + "class P { Object m() { return otherParam(1); } }"
				),
				Arguments.of(
						"int",
						helper + "Single.otherArity; " + onDemand
								+ "class P { Object m() { return otherArity(1, 2); } }"
				),
				Arguments.of(
						"int",
						helper + "Single.generic; " + onDemand + "class P { Object m() { return generic(\"x\"); } }"
				),
				Arguments.of(
						"int", helper + "Single.varargs; " + onDemand + "class P { Object m() { return varargs(1); } }"
				),
				Arguments.of(
						"java.lang.String",
						helper + "Single.fieldOnly; " + onDemand + "class P { Object m() { return fieldOnly(\"x\"); } }"
				),
				Arguments.of(
						"java.lang.String",
						helper + "Single.Holder; " + onDemand + "class P { Object m() { return Holder(\"x\"); } }"
				),
				Arguments.of(
						"java.lang.String",
						helper + "Single.instanceOnly; " + onDemand
								+ "class P { Object m() { return instanceOnly(\"x\"); } }"
				),
				Arguments.of(
						"int",
						samePackage + helper + "Single.hidden; " + onDemand
								+ "class P { Object m() { return hidden(\"x\"); } }"
				),
				Arguments.of(
						"java.lang.String",
						helper + "Single.prot; " + onDemand + "class P { Object m() { return prot(\"x\"); } }"
				),
				Arguments.of(
						"int",
						samePackage + helper + "Single.prot; " + onDemand
								+ "class P { Object m() { return prot(\"x\"); } }"
				),
				Arguments.of(
						"int",
						helper + "Single.inherited; " + onDemand + "class P { Object m() { return inherited(1); } }"
				),
				Arguments.of(
						"java.lang.StringBuilder",
						samePackage + helper + "Single.pkgInherited; " + onDemand
								+ "class P { Object m() { return pkgInherited(\"x\"); } }"
				),
				Arguments.of(
						"java.lang.String",
						helper + "Single.viaInterface; " + onDemand
								+ "class P { Object m() { return viaInterface(\"x\"); } }"
				),
				Arguments.of(
						"int",
						helper + "Statics.viaInterface; " + onDemand
								+ "class P { Object m() { return viaInterface(1); } }"
				),
				Arguments.of(
						null,
						"import static com.nonexistent.Holder.sameParam; " + onDemand
								+ "class P { Object m() { return sameParam(\"x\"); } }"
				),
				Arguments.of(
						"int",
						helper + "Single.sameParam; import static com.nonexistent.Holder.*; class P { Object m() { return sameParam(\"x\"); } }"
				),
				Arguments.of(
						null,
						helper + "Single.fieldOnly; import static com.nonexistent.Holder.*; class P { Object m() { return fieldOnly(\"x\"); } }"
				),
				Arguments.of("java.lang.String", onDemand + "class P { Object m() { return sameParam(\"x\"); } }")
		);
	}

	@Nonnull
	private static Stream<Arguments> superFieldKeyProvider() {
		return Stream.of(
				Arguments.of("int", """
						class Base { int x; }
						class P extends Base { int m() { return super.x; } }
						"""),
				Arguments.of("long", """
						class Base { long x; }
						class P extends Base { long m() { return super.x; } }
						"""),
				Arguments.of("int", """
						class Base { int x; }
						class P extends Base { int x; int m() { return super.x; } }
						"""),
				Arguments.of("int", """
						class Base { int x; }
						class P extends Base { class Inner { int m() { return P.super.x; } } }
						"""),
				Arguments.of(null, """
						class Base { String x = ""; }
						class Middle extends Base { Unresolvable x; }
						class P extends Middle { Object m() { return super.x; } }
						"""),
				Arguments.of(null, """
						class Base { String x = ""; }
						class Middle extends Base { Unresolvable y, x; }
						class P extends Middle { Object m() { return super.x; } }
						"""),
				Arguments.of(null, """
						class Base { String x = ""; }
						class Middle extends Base { Unresolvable x; }
						class P extends Middle { class Inner { Object m() { return P.super.x; } } }
						"""),
				Arguments.of("java.lang.String", """
						class Base { String x = ""; }
						class Middle extends Base {}
						class P extends Middle { Object m() { return super.x; } }
						"""),
				Arguments.of("java.lang.String", """
						class Base<T> { T v; }
						class P extends Base<String> { String m() { return super.v; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						class Base<T> { T v; }
						class P extends Base { Object m() { return super.v; } }
						"""),
				Arguments.of(UNKNOWN_TYPE_KEY, """
						class P extends com.nonexistent.Base { int m() { return super.x; } }
						"""),
				Arguments.of("int", """
						class Top { int x; }
						class Mid extends Top { }
						class P extends Mid { int m() { return super.x; } }
						"""),
				Arguments.of("long", """
						class Top { int x; }
						class Mid extends Top { long x; }
						class P extends Mid { long m() { return super.x; } }
						"""),
				Arguments.of("int", """
						import java.awt.Point;
						class P extends Point { int m() { return super.x; } }
						"""),
				Arguments.of("int[]", """
						class Base { int[] a; }
						class P extends Base { int[] m() { return super.a; } }
						"""),
				Arguments.of("java.util.List<java.lang.String>", """
						import java.util.List;
						class Base { List<String> items; }
						class P extends Base { List<String> m() { return super.items; } }
						"""),
				Arguments.of("int", """
						class Base { int x; }
						class P { Object m() { return new Base() { int f() { return super.x; } }; } }
						"""),
				Arguments.of("int", """
						class Base { int x; }
						class P { void m() { class L extends Base { int f() { return super.x; } } } }
						"""),
				Arguments.of("int", """
						enum E { A { int f() { return super.x; } }; int x; }
						"""),
				Arguments.of(null, """
						class Base { int x; }
						class P extends Base { int m() { return super.nope; } }
						"""),
				Arguments.of("int", """
						class P {
							static class Outer<T> { class Inner { int x; } }
							static class Sub extends Outer<Object>.Inner { Sub(Outer<Object> o) { o.super(); } int m() { return super.x; } }
						}
						"""),
				Arguments.of("java.util.List", """
						import java.util.List;
						class P {
							static class Outer<T> { class Inner { List<String> x; } }
							static class Sub extends Outer.Inner { Sub(Outer<?> o) { o.super(); } Object m() { return super.x; } }
						}
						""")
		);
	}

	@MethodSource("arithmeticOperatorKeyProvider")
	@ParameterizedTest
	public void testArithmeticOperatorKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("booleanOperatorKeyProvider")
	@ParameterizedTest
	public void testBooleanOperatorKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("catchParameterKeyProvider")
	@ParameterizedTest
	public void testCatchParameterKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("classpathFieldKeyProvider")
	@ParameterizedTest
	public void testClasspathFieldKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@CsvSource(delimiter = '|', value = {
			"true | class T { static void assertTrue(boolean c) {} void m() { assertTrue(true); } }",
			"true | class Outer { static void assertTrue(boolean c) {} static class T extends com.nonexistent.Base { void m() { assertTrue(true); } } }",
			"true | class T extends org.junit.jupiter.api.Assertions { void m() { assertTrue(true); } }",
			"false | class T extends com.nonexistent.Base { void m() { assertTrue(true); } }",
			"false | class T { class S { void assertTrue() {} } void m() { assertTrue(true); } }"
	})
	@ParameterizedTest
	public void testEnclosingClassDeclares(boolean expected, @Nonnull String source) throws Exception {
		final var root = parseSource(source);
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		assertEquals(expected, ProvenTypes.freshForRoot(root).enclosingClassDeclares(call, "assertTrue"));
	}

	@MethodSource("enclosingClassHolderProvider")
	@ParameterizedTest
	public void testEnclosingClassHolder(@Nullable String expected, @Nonnull String source) throws Exception {
		final var root = parseSource(source);
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		final var holders = Set.of(PreferExactAssertionCheck.ASSERT_FQCN, PreferExactAssertionCheck.ASSERTIONS_FQCN);
		assertEquals(expected, ProvenTypes.freshForRoot(root).enclosingClassHolder(call, "assertTrue", holders));
	}

	@MethodSource("enclosingClassMayDeclareProvider")
	@ParameterizedTest
	public void testEnclosingClassMayDeclare(
			boolean expected, @Nonnull String methodName, @Nonnull String source
	) throws Exception {
		final var root = parseSource(source);
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		assertEquals(expected, ProvenTypes.freshForRoot(root).enclosingClassMayDeclare(call, methodName));
	}

	@MethodSource("erasedSupertypeCallKeyProvider")
	@ParameterizedTest
	public void testErasedSupertypeCallKey(@Nonnull String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("forEachVarKeyProvider")
	@ParameterizedTest
	public void testForEachVarKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@Test
	public void testForRootBesideKeepsOneResolverPerSiblingTypes() throws Exception {
		final var root =
				parseSource("import java.util.concurrent.*; class P { Object m() { return TimeUnit.SECONDS; } }");
		final var returned = requireNonNull(lastReturnExpression(root), "no return expression");
		final var shadowed = ProvenTypes.forRootBeside(root, Set.of("TimeUnit"));
		assertSame(shadowed, ProvenTypes.forRootBeside(root, Set.of("TimeUnit")));
		assertNull(shadowed.keyOf(returned));

		final var other = ProvenTypes.forRootBeside(root, Set.of("Integer"));
		assertNotSame(shadowed, other);
		assertEquals("java.util.concurrent.TimeUnit", other.keyOf(returned));
		assertSame(ProvenTypes.forRoot(root), ProvenTypes.forRootBeside(root, Set.of()));

		ProvenTypes.clearForRoot();
		assertNotSame(other, ProvenTypes.forRootBeside(root, Set.of("Integer")));
	}

	@CsvSource(delimiter = '|', value = {
			"true | import java.util.Arrays; class P {}",
			"false | import java.util.*; class P {}",
			"false | import static p.Q.Arrays; class P {}",
			"false | import java.util.List; class P {}"
	})
	@ParameterizedTest
	public void testImportsSingleType(boolean expected, @Nonnull String source) throws Exception {
		final var root = parseSource(source);
		assertEquals(expected, ProvenTypes.freshForRoot(root).importsSingleType(root, "Arrays"));
	}

	@Test
	public void testKeyOfDepthCutBoundary() throws Exception {
		final var root = parseSource(booleanChain(ProvenTypes.MAX_DEPTH, "%s"));
		final var reads = firstChainReads(root, ProvenTypes.MAX_DEPTH);
		assertEquals("boolean", ProvenTypes.freshForRoot(root).keyOf(reads.get(ProvenTypes.MAX_DEPTH - 1)));
		assertNull(ProvenTypes.freshForRoot(root).keyOf(reads.get(ProvenTypes.MAX_DEPTH)));
	}

	@Test
	public void testKeyOfDepthCutIsNotCachedForAShallowerNode() throws Exception {
		final var root = parseSource(booleanChain(ProvenTypes.MAX_DEPTH + 10, "%s"));
		final var reads = firstChainReads(root, ProvenTypes.MAX_DEPTH + 10);
		final var types = ProvenTypes.forRoot(root);
		assertNull(types.keyOf(reads.getLast()));
		assertEquals("boolean", types.keyOf(reads.get(10)));
	}

	@MethodSource("enumConstantKeyProvider")
	@ParameterizedTest
	public void testKeyOfEnumConstant(@Nonnull String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	/**
	 * A supertype that cannot be read, a class that does not load or a name nothing resolves, is taken
	 * to pass no member type down only where a check asks whether a JDK name is shadowed. Resolving a
	 * written type still takes it to pass down anything.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"com.nonexistent.Base", "Missing"})
	public void testKeyOfInsideAnUnreadableSupertype(@Nonnull String supertype) throws Exception {
		assertEquals(
				UNKNOWN_TYPE_KEY, returnedKey("class P extends " + supertype + " { String m(String s) { return s; } }")
		);
	}

	@Test
	public void testKeyOfIsOrderIndependentAcrossTheDepthCut() throws Exception {
		final var root = parseSource(booleanChain(ProvenTypes.MAX_DEPTH + 10, "%s"));
		final var reads = firstChainReads(root, ProvenTypes.MAX_DEPTH + 10);
		assertCachedAgreesWithFresh(root, reads);
		assertCachedAgreesWithFresh(root, reads.reversed());
	}

	@Test
	public void testKeyOfKeyLengthCapBoundary() throws Exception {
		final var depth = (ProvenTypes.MAX_KEY_LENGTH - "java.lang.String".length()) / "java.util.List<>".length();
		final var fits = "java.util.List<".repeat(depth) + "java.lang.String" + ">".repeat(depth);
		final var over = "java.util.List<".repeat(depth) + "java.lang.Integer" + ">".repeat(depth);
		assertEquals(ProvenTypes.MAX_KEY_LENGTH, fits.length());
		assertEquals(ProvenTypes.MAX_KEY_LENGTH + 1, over.length());
		assertEquals(fits, returnedKey("class P { Object m(" + fits + " x) { return x; } }"));
		assertEquals(UNKNOWN_TYPE_KEY, returnedKey("class P { Object m(" + over + " x) { return x; } }"));
		assertEquals(fits, returnedKey("class P { Object m(" + fits + " x) { var a = x; var b = a; return b; } }"));
		assertEquals(
				UNKNOWN_TYPE_KEY,
				returnedKey("class P { Object m(" + over + " x) { var a = x; var b = a; return b; } }")
		);
	}

	@Test
	public void testKeyOfReadsASharedOperandTwice() throws Exception {
		final var root = parseSource(booleanChain(2, "%s & %s"));
		final var reads = firstChainReads(root, 2);
		assertEquals(
				List.of("boolean", "boolean", "boolean"), reads.stream().map(ProvenTypes.forRoot(root)::keyOf).toList()
		);
		assertCachedAgreesWithFresh(root, reads);
		assertCachedAgreesWithFresh(root, reads.reversed());
	}

	@Test
	public void testKeyOfRereadsAnUnprovenAnswerTheSame() throws Exception {
		final var root = parseSource(
				"import java.util.Objects; class P { boolean m(Boolean boxed) { return Objects.requireNonNull(boxed); } }"
		);
		final var types = ProvenTypes.forRoot(root);
		final var returned = requireNonNull(lastReturnExpression(root), "no return expression");
		assertEquals(UNKNOWN_TYPE_KEY, types.keyOf(returned));
		assertEquals(UNKNOWN_TYPE_KEY, types.keyOf(returned));
	}

	@Test
	public void testKeyOfSelfReferenceIsNotCachedAcrossContexts() throws Exception {
		final var root = parseSource("""
				import java.util.List;
				class P {
					List<String> items;
					void m() {
						for (var items : items)
							items.length();
					}
				}
				""");
		final var reads = reads(root, "items");
		assertEquals(2, reads.size());
		assertCachedAgreesWithFresh(root, reads);
		assertCachedAgreesWithFresh(root, reads.reversed());
	}

	@MethodSource("lambdaKeyProvider")
	@ParameterizedTest
	public void testLambdaKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, functionalKey(source));
	}

	@MethodSource("lambdaParameterKeyProvider")
	@ParameterizedTest
	public void testLambdaParameterKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	/**
	 * {@link VariableScope#lookupVariable} at the last method call for a name a single static import
	 * brings in: a method alone is no variable, while a field or a member type keeps the name from the
	 * type imports. A class that cannot be read is unknown, unless a local, a parameter, a field or
	 * another import of the name binds it. Each import of the name is weighed, in either order.
	 * Of a class this file declares, only a static field or enum constant it may import counts, single
	 * or on demand: not an instance field, nor a private one, nor one a supertype keeps private.
	 */
	@CsvSource(delimiter = '|', value = {
			"ABSENT | Charset | package p; import static p.P.Holder.Charset; import java.nio.charset.Charset; class P { static class Holder { final Object Charset = null; static Object Charset() { return null; } } Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | package p; import static p.P.Holder.Charset; import java.nio.charset.Charset; class P { static class Holder { private static final Object Charset = null; static Object Charset() { return null; } } Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | package p; import static p.P.Holder.Charset; import java.nio.charset.Charset; class P { static class Base { private static final Object Charset = null; } static class Holder extends Base { static Object Charset() { return null; } } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | package p; import static p.P.Holder.Charset; class P { static class Base { static final Object Charset = null; } static class Holder extends Base { static Object Charset() { return null; } } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | package p; import static p.P.Holder.Charset; class P { interface Holder { Object Charset = null; } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | package p; import static p.P.Holder.Charset; class P { enum Holder { Charset } Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | package p; import static p.P.Holder.*; import java.nio.charset.Charset; class P { static class Holder { final Object Charset = null; } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | package p; import static p.P.Holder.*; class P { static class Holder { static final Object Charset = null; } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset; class P { Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset; import java.nio.charset.Charset; class P { Object m() { return Charset.forName(null); } }",
			"FOUND | Arrays | import static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays; class P { Object m() { return Arrays.asList(); } }",
			"UNKNOWN | Charset | import static com.nonexistent.Holder.Charset; class P { Object m() { return Charset.forName(null); } }",
			"UNKNOWN | Charset | import static com.nonexistent.Holder.Charset; import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset; class P { Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.nonexistent.Holder.Charset; class P { Object m() { final Object Charset = null; return Charset.forName(null); } }",
			"FOUND | Charset | import static com.nonexistent.Holder.Charset; class P { Object m(Object Charset) { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.nonexistent.Holder.Charset; class P { Object Charset; Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.nonexistent.Holder.Charset; import static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset; class P { Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset; import static com.nonexistent.Holder.Charset; class P { Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | package p; import static p.P.Holder.Charset; import java.nio.charset.Charset; class P { static class Holder { static Object Charset() { return null; } } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | package p; import static p.P.Holder.Charset; class P { static class Holder { static final Object Charset = null; } Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset; import static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset; class P { Object m() { return Charset.forName(null); } }",
			"FOUND | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset; import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset; class P { Object m() { return Charset.forName(null); } }",
			"ABSENT | Charset | import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset; import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.List; import java.nio.charset.Charset; class P { Object m() { return Charset.forName(null); } }"
	})
	@ParameterizedTest
	public void testLookupVariableSingleStaticImport(
			@Nonnull ScopeLookup expected, @Nonnull String name, @Nonnull String source
	) throws Exception {
		final var root = parseSource(source);
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		assertEquals(expected, ProvenTypes.staticImportScope(root).lookupVariable(call, name));
	}

	@MethodSource("mayBindPatternProvider")
	@ParameterizedTest
	public void testMayBindPattern(boolean expected, @Nonnull String source) throws Exception {
		final var root = parseSource(source);
		assertEquals(expected, ProvenTypes.forRoot(root).mayBindPattern(reads(root, "v").getLast(), "v"));
	}

	/**
	 * One instance reads every file a check visits, so the names it indexes as declared must be the
	 * file's own: a file declaring no {@code Assert} must not answer for one whose parameter obscures it.
	 */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testNamesImportedTypeIsPerRootAcrossOneInstance(boolean obscuringFirst) throws Exception {
		final var plain = parseSource("""
				import org.junit.Assert;
				class P {
					void m(Object value) {
						Assert.assertNull(value);
					}
				}
				""");
		final var obscuring = parseSource("""
				import org.junit.Assert;
				class Q {
					static class Helper {
						void assertNull(Object value) {
						}
					}
					void m(Helper Assert, Object value) {
						Assert.assertNull(value);
					}
				}
				""");
		final var types = new ProvenTypes(name -> null, null);
		if (obscuringFirst)
			assertFalse(namesImportedTypeAtCall(types, obscuring));
		assertTrue(namesImportedTypeAtCall(types, plain));
		assertFalse(namesImportedTypeAtCall(types, obscuring));
	}

	@MethodSource("namesImportedTypeStaticImportsProvider")
	@ParameterizedTest
	public void testNamesImportedTypeStaticImports(
			boolean expected, boolean expectedForJdk, @Nonnull String source
	) throws Exception {
		final var root = parseSource(source);
		final var call = nodes(root, TokenTypes.METHOD_CALL).getLast();
		final var qualifier = call.getFirstChild().getFirstChild();
		assertEquals(expected, ProvenTypes.freshForRoot(root).namesImportedType(qualifier, call));
		assertEquals(
				expectedForJdk,
				ProvenTypes.freshForRoot(root).namesImportedJdkType(qualifier, call, jdkFqcn(qualifier.getText()))
		);
	}

	@Test
	public void testNamesUnderListsOneScopeInDocumentOrder() throws Exception {
		final var root = parseSource(
				"class P {\n\tvoid m(int a) {\n\t\tint b = a;\n\t\ta = b + a;\n\t}\n\n\tvoid n(int a) {\n\t}\n}"
		);
		final var body = nodes(root, TokenTypes.SLIST).getFirst();
		final var types = ProvenTypes.freshForRoot(root);
		final var names = types.namesUnder(body, "a");
		assertEquals(
				List.of("3:10", "4:2", "4:10"),
				names.stream().map(name -> name.getLineNo() + ":" + name.getColumnNo()).toList()
		);
		assertSame(names, types.namesUnder(body, "a"));
		assertEquals(List.of(), types.namesUnder(body, "c"));
	}

	@MethodSource("obscuringStaticImportKeyProvider")
	@ParameterizedTest
	public void testObscuringStaticImportKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("rawMemberKeyProvider")
	@ParameterizedTest
	public void testRawMemberKey(@Nonnull String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@Test
	public void testReassignedAsksOncePerDeclarator() throws Exception {
		final var root = parseSource("class P {\n\tvoid m() {\n\t\tfinal var a = 1;\n\t\tfinal var b = 2;\n\t}\n}");
		final var declarators = nodes(root, TokenTypes.VARIABLE_DEF);
		final var types = ProvenTypes.freshForRoot(root);
		final var asked = new ArrayList<DetailAST>();
		for (var round = 0; round < 2; ++round) {
			for (var declarator : declarators)
				assertTrue(types.reassigned(declarator, asked::add));
		}
		assertEquals(declarators, asked);
	}

	@MethodSource("recordComponentReadKeyProvider")
	@ParameterizedTest
	public void testRecordComponentReadKey(@Nonnull String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("recordPatternComponentKeyProvider")
	@ParameterizedTest
	public void testRecordPatternComponentKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("returnScopeKeyProvider")
	@ParameterizedTest
	public void testReturnScopeKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnScopeKey(source));
	}

	@MethodSource("shadowedAtProvider")
	@ParameterizedTest
	public void testShadowedAt(boolean expected, @Nonnull String typeName, @Nonnull String source) throws Exception {
		assertEquals(
				expected, ProvenTypes.shadowedAt(nodes(parseSource(source), TokenTypes.METHOD_CALL).getLast(), typeName)
		);
	}

	/** The site is the last node of {@code siteType}: the last record component, or the one implements clause or bound. */
	@MethodSource("recordHeaderShadowProvider")
	@ParameterizedTest
	public void testShadowedAtRecordHeader(
			boolean expected, @Nonnull String typeName, int siteType, @Nonnull String source
	) throws Exception {
		assertEquals(expected, ProvenTypes.shadowedAt(nodes(parseSource(source), siteType).getLast(), typeName));
	}

	/**
	 * One body's supertypes are read once and kept, so the answer for the second name asked there must
	 * not be the first name's, whichever is asked first.
	 */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testShadowedAtTwoNamesAgreeWithFresh(boolean stringFirst) throws Exception {
		final var root = parseSource("""
				class P {
					static class Base {
						static class String {
						}
					}
					static class Sub extends Base {
						Object m(int x) {
							final var out = new StringBuilder();
							out.append("a" + x);
							return "" + x;
						}
					}
				}
				""");
		final var site = requireNonNull(lastReturnExpression(root), "no return expression");
		final var names = stringFirst ? List.of("String", "StringBuilder") : List.of("StringBuilder", "String");
		final var fresh =
				names.stream().map(name -> ProvenTypes.freshForRoot(root).shadowsImportedTypeName(name, site)).toList();
		assertEquals(stringFirst ? List.of(true, false) : List.of(false, true), fresh);
		ProvenTypes.clearForRoot();
		assertEquals(fresh, names.stream().map(name -> ProvenTypes.shadowedAt(site, name)).toList());
	}

	@MethodSource("staticImportCallKeyProvider")
	@ParameterizedTest
	public void testStaticImportCallKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@MethodSource("superFieldKeyProvider")
	@ParameterizedTest
	public void testSuperFieldKey(@Nullable String expected, @Nonnull String source) throws Exception {
		assertEquals(expected, returnedKey(source));
	}

	@Test
	public void testSuperMethodCallStillProven() throws Exception {
		final var source = """
				class P extends Thread { String m() { return super.getName(); } }
				""";
		assertEquals("java.lang.String", returnedKey(source));
	}
}