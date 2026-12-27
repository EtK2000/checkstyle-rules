package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ast.AstTestSupport.findFirst;
import static com.etk2000.checkstyle.ast.AstTestSupport.findMethod;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSource;
import static com.etk2000.checkstyle.ast.AstTestSupport.probeArguments;
import static com.etk2000.checkstyle.ast.AstTestSupport.root;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ProvenTypes;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AstResolveTest {
	@Nonnull
	private static String allLookups(@Nonnull DetailAST from, @Nonnull String name) {
		return typeAndDeclarator(from, name) + ' ' + AstResolve.variableIsBound(from, name) + ' '
				+ AstResolve.variableIsDeclaredInScope(from, name) + ' '
				+ nameAndLine(AstResolve.variableTypeSite(from, name)) + ' '
				+ AstResolve.variableTypeArgumentName(from, name, 0);
	}

	/**
	 * What {@code lookup} answers for the name each {@code probe} call in {@code root} is passed, in source
	 * order, the calls asked last to first with {@code reversed}.
	 */
	@Nonnull
	private static List<String> atEachProbe(
			@Nonnull DetailAST root, boolean reversed, @Nonnull BiFunction<DetailAST, String, String> lookup
	) {
		final var arguments = probeArguments(root);
		final var answers = new String[arguments.size()];
		for (var asked = 0; asked < arguments.size(); ++asked) {
			final var index = reversed ? arguments.size() - 1 - asked : asked;
			final var read = arguments.get(index);
			answers[index] = lookup.apply(read, requireNonNull(findFirst(read, TokenTypes.IDENT)).getText());
		}
		return List.of(answers);
	}

	/** A call of {@code methodName} in {@code source}, qualified or not, searched for from the end of the file. */
	@Nonnull
	private static DetailAST callOf(@Nonnull String source, @Nonnull String methodName) throws Exception {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(requireNonNull(parseSource(source)));
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var callee = node.getType() == TokenTypes.METHOD_CALL ? node.getFirstChild() : null;
			final var name = callee != null && callee.getType() == TokenTypes.DOT ? callee.getLastChild() : callee;
			if (name != null && methodName.equals(name.getText()))
				return node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		throw new IllegalArgumentException("no call to " + methodName + " in: " + source);
	}

	private static Stream<Arguments> enumConstantTypeProvider() {
		return Stream.of(
				Arguments.of("enum method", "enum E { A; void f() { probe(A); } }", "E"),
				Arguments.of("static enum method", "enum E { A; static void f() { probe(A); } }", "E"),
				Arguments.of(
						"nested class of the enum", "enum E { A; static class N { void f() { probe(A); } } }", "E"
				),
				Arguments.of(
						"constant body reading another constant", "enum E { B { void f() { probe(A); } }, A; }", "E"
				),
				Arguments.of("argument of a later constant", "enum E { A(null), B(probe(A)); E(Object o) {} }", "E"),
				Arguments.of("static field initializer", "enum E { A; static Object o = probe(A); }", "E"),
				Arguments.of("local enum", "void m() { enum L { A; void f() { probe(A); } } }", "L"),
				Arguments.of("lambda in the enum", "enum E { A; Runnable r() { return () -> probe(A); } }", "E"),
				Arguments.of(
						"anonymous class in the enum",
						"enum E { A; Object f() { return new Object() { Object g() { return probe(A); } }; } }",
						"E"
				),
				Arguments.of(
						"nested enum gives its simple name",
						"static class O { enum Inner { A; void f() { probe(A); } } }",
						"Inner"
				),
				Arguments.of(
						"constant hides an outer field of its name",
						"String A; enum E { A; void f() { probe(A); } }",
						"E"
				)
		);
	}

	private static Stream<Arguments> expressionTypeNameProvider() {
		return Stream.of(
				Arguments.of("parameter", "void m(List<String> s) { probe(s); }", "List"),
				Arguments.of(
						"field of a same-file type named by an unbound qualifier",
						"static class Circle { static char[] r; } void m() { probe(Circle.r); }",
						"char[]"
				),
				Arguments.of(
						"typeless var local obscures a same-file type of its name",
						"record Circle(char[] r) {} static class Shape { int r; } void m(java.util.function.Supplier<Shape> s) { final var Circle = s.get(); probe(Circle.r); }",
						null
				),
				Arguments.of(
						"naked lambda parameter obscures a same-file type of its name",
						"record Circle(char[] r) {} static class Shape { int r; } void m(List<Shape> l) { l.forEach(Circle -> probe(Circle.r)); }",
						null
				),
				Arguments.of("local with explicit type", "void m() { final List<String> s = null; probe(s); }", "List"),
				Arguments.of(
						"local inferred from diamond",
						"void m() { final var s = new ArrayList<String>(); probe(s); }",
						"ArrayList"
				),
				Arguments.of("object array parameter", "void m(String[] s) { probe(s); }", "String[]"),
				Arguments.of("primitive array parameter", "void m(int[] s) { probe(s); }", "int[]"),
				Arguments.of("two-dimensional array parameter", "void m(String[][] s) { probe(s); }", "String[][]"),
				Arguments.of("C-style array parameter", "void m(String s[]) { probe(s); }", "String[]"),
				Arguments.of("varargs parameter keeps its array-ness", "void m(String... s) { probe(s); }", "String[]"),
				Arguments.of("primitive varargs parameter", "void m(char... s) { probe(s); }", "char[]"),
				Arguments.of("varargs of an array type", "void m(String[]... s) { probe(s); }", "String[][]"),
				Arguments.of("array access strips one dimension", "void m(char[][] g) { probe(g[0]); }", "char[]"),
				Arguments.of("array access to a scalar", "void m(char[][] g) { probe(g[0][0]); }", "char"),
				Arguments.of("array access on a reference array", "void m(String[] s) { probe(s[0]); }", "String"),
				Arguments.of("array access with nothing left to strip", "void m(String s) { probe(s[0]); }", null),
				Arguments.of(
						"for-each var over an array", "void m(char[][] g) { for (var r : g) probe(r); }", "char[]"
				),
				Arguments.of(
						"for-each var over a collection", "void m(List<String> l) { for (var e : l) probe(e); }", null
				),
				Arguments.of(
						"for-each explicit type over an array",
						"void m(char[][] g) { for (char[] r : g) probe(r); }",
						"char[]"
				),
				Arguments.of(
						"a binding declared in a for-init",
						"void m() { for (char[] row = null; row != null; row = null) probe(row); }",
						"char[]"
				),
				Arguments.of("pattern variable", "void m(Object o) { if (o instanceof char[] a) probe(a); }", "char[]"),
				Arguments.of(
						"pattern variable of a reference type",
						"void m(Object o) { if (o instanceof String a) probe(a); }",
						"String"
				),
				Arguments.of(
						"a governing pattern outranks a shadowed field",
						"char[] chars; void m(Object o) { if (o instanceof String chars) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a negated pattern does not govern the then-branch",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern does not govern the else-branch",
						"char[] chars; void m(Object o) { if (o instanceof String chars) z(); else probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern governs the right operand of &&",
						"char[] chars; void m(Object o) { if (o instanceof String chars && probe(chars)) z(); }",
						"String"
				),
				Arguments.of(
						"a pattern does not govern the left operand of &&",
						"char[] chars; void m(Object o) { if (probe(chars) && o instanceof String chars) z(); }",
						"char[]"
				),
				Arguments.of(
						"a pattern in the left operand of && governs the branch",
						"char[] chars; void m(Object o) { if (z() && o instanceof String chars) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a parenthesized left operand of && governs the branch",
						"char[] chars; void m(Object o) { if ((o instanceof String chars) && z()) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a parenthesized right operand of && governs the branch",
						"char[] chars; void m(Object o) { if ((z()) && (o instanceof String chars)) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a parenthesized operand of || governs what follows its early return",
						"char[] chars; void m(Object o) { if (z() || (!(o instanceof String chars))) return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a single & does not carry the match into the branch",
						"char[] chars; void m(Object o) { if (o instanceof String chars & z()) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern is not read through an anonymous class body",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { void g() { probe(chars); } }; }",
						null
				),
				Arguments.of(
						"a field of the anonymous class body hides the pattern",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { int[] chars; void g() { probe(chars); } }; }",
						"int[]"
				),
				Arguments.of(
						"a local of the anonymous class body hides the pattern",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { void g() { int[] chars = null; probe(chars); } }; }",
						"int[]"
				),
				Arguments.of(
						"a pattern is not read through a local class body",
						"char[] chars; void m(Object o) { if (o instanceof String chars) { class L { void g() { probe(chars); } } } }",
						null
				),
				Arguments.of(
						"a pattern is read in a lambda body",
						"char[] chars; void m(Object o) { if (o instanceof String chars) { Runnable r = () -> probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a pattern after an early return",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern after an early throw",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) throw new IllegalStateException(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern after a continue",
						"char[] chars; void m(List<Object> l) { for (var o : l) { if (!(o instanceof String chars)) continue; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a pattern after a break",
						"char[] chars; void m(List<Object> l) { for (var o : l) { if (!(o instanceof String chars)) break; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a pattern after a yield",
						"char[] chars; int m(Object o) { return switch (1) { default -> { if (!(o instanceof String chars)) yield 0; probe(chars); yield 1; } }; }",
						"String"
				),
				Arguments.of(
						"a pattern after a block ending in a return",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) { z(); return; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern after an if-else whose branches both return",
						"char[] chars; void m(Object o, boolean b) { if (!(o instanceof String chars)) { if (b) return; else throw new IllegalStateException(); } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a then-branch that can complete normally introduces nothing",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"an empty then-block introduces nothing",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) {} probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a then-block ending in an if without else introduces nothing",
						"char[] chars; void m(Object o, boolean b) { if (!(o instanceof String chars)) { if (b) return; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"an early return beside an else",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) return; else z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"an else that returns introduces the pattern when true",
						"char[] chars; void m(Object o) { if (o instanceof String chars) z(); else return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern does not reach past its block",
						"char[] chars; void m(Object o) { { if (!(o instanceof String chars)) return; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern does not reach statements before it",
						"char[] chars; void m(Object o) { probe(chars); if (!(o instanceof String chars)) return; }",
						"char[]"
				),
				Arguments.of(
						"a negated pattern governs the else-branch",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) z(); else probe(chars); }",
						"String"
				),
				Arguments.of(
						"a negated pattern governs the right operand of ||",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars) || probe(chars)) z(); }",
						"String"
				),
				Arguments.of(
						"a pattern does not govern the right operand of ||",
						"char[] chars; void m(Object o) { if (o instanceof String chars || probe(chars)) z(); }",
						"char[]"
				),
				Arguments.of(
						"a negated || governs the branch",
						"char[] chars; void m(Object o) { if (!(!(o instanceof String chars) || z())) probe(chars); }",
						"String"
				),
				Arguments.of(
						"an || that returns introduces its operands when false",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars) || z()) return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"an && that returns introduces nothing",
						"char[] chars; void m(Object o) { if (o instanceof String chars && z()) return; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a double negation governs the branch",
						"char[] chars; void m(Object o) { if (!!(o instanceof String chars)) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern governs the first arm of ?:",
						"char[] chars; void m(Object o) { Object x = o instanceof String chars ? probe(chars) : null; }",
						"String"
				),
				Arguments.of(
						"a negated pattern governs the second arm of ?:",
						"char[] chars; void m(Object o) { Object x = !(o instanceof String chars) ? null : probe(chars); }",
						"String"
				),
				Arguments.of(
						"a pattern does not govern the second arm of ?:",
						"char[] chars; void m(Object o) { Object x = o instanceof String chars ? null : probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern governs a while body",
						"char[] chars; void m(Object o) { while (o instanceof String chars) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a case pattern governs its rule",
						"char[] chars; void m(Object o) { switch (o) { case String chars -> probe(chars); default -> z(); } }",
						"String"
				),
				Arguments.of(
						"a case pattern governs its guard",
						"char[] chars; void m(Object o) { switch (o) { case String chars when probe(chars) -> z(); default -> z(); } }",
						"String"
				),
				Arguments.of(
						"a guard pattern governs the rule",
						"char[] chars; void m(Object o) { switch (o) { case Object x when x instanceof String chars -> probe(chars); default -> z(); } }",
						"String"
				),
				Arguments.of(
						"a case pattern governs its statement group",
						"char[] chars; void m(Object o) { switch (o) { case String chars: probe(chars); break; default: break; } }",
						"String"
				),
				Arguments.of(
						"a case pattern does not govern another rule",
						"char[] chars; void m(Object o) { switch (o) { case String chars -> z(); default -> probe(chars); } }",
						"char[]"
				),
				Arguments.of(
						"a record pattern component",
						"char[] chars; record P(Object v) {} void m(Object o) { if (o instanceof P(String chars)) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a nested record pattern component",
						"char[] chars; record P(Object v) {} void m(Object o) { if (o instanceof P(P(String chars))) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a var record component binds a type not written",
						"char[] chars; record P(Object v) {} void m(Object o) { if (o instanceof P(var chars)) probe(chars); }",
						null
				),
				Arguments.of(
						"a record pattern in a case label",
						"char[] chars; record P(Object v) {} void m(Object o) { switch (o) { case P(String chars) -> probe(chars); default -> z(); } }",
						"String"
				),
				Arguments.of(
						"a pattern governs a parenthesized right operand of &&",
						"char[] chars; void m(Object o) { if (o instanceof String chars && (probe(chars))) z(); }",
						"String"
				),
				Arguments.of(
						"an || whose left operand matches governs nothing in the branch",
						"char[] chars; void m(Object o) { if (o instanceof String chars || z()) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern does not govern the left operand of ||",
						"char[] chars; void m(Object o) { if (probe(chars) || !(o instanceof String chars)) z(); }",
						"char[]"
				),
				Arguments.of(
						"a pattern does not govern the left operand of a while condition",
						"char[] chars; void m(Object o) { while (probe(chars) && o instanceof String chars) z(); }",
						"char[]"
				),
				Arguments.of(
						"a negated while condition does not govern the body",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern does not govern the left operand of a ?: condition",
						"char[] chars; void m(Object o) { Object x = probe(chars) && o instanceof String chars ? null : null; }",
						"char[]"
				),
				Arguments.of(
						"a parenthesized ?: condition governs the first arm",
						"char[] chars; void m(Object o) { Object x = (o instanceof String chars) ? probe(chars) : null; }",
						"String"
				),
				Arguments.of(
						"a case pattern does not govern another statement group",
						"char[] chars; void m(Object o) { switch (o) { case String chars: z(); break; default: probe(chars); } }",
						"char[]"
				),
				Arguments.of(
						"an early return reaches past a later statement",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) return; z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"an early return reaches past a later if",
						"char[] chars; void m(Object o, boolean b) { if (!(o instanceof String chars)) return; if (b) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a then-block ending in an if-else that can complete normally introduces nothing",
						"char[] chars; void m(Object o, boolean b) { if (!(o instanceof String chars)) { if (b) return; else z(); } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a pattern beside no field is not read through an anonymous class body",
						"void m(Object o) { if (o instanceof String chars) new Object() { void g() { probe(chars); } }; }",
						null
				),
				Arguments.of(
						"a completed if does not reach an anonymous class body after it",
						"char[] chars; void m(Object o) { if (o instanceof String chars) z(); new Object() { void g() { probe(chars); } }; }",
						"char[]"
				),
				Arguments.of(
						"a field of an outer anonymous body hides the pattern from a nested one",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { int[] chars; void g() { new Object() { void h() { probe(chars); } }; } }; }",
						"int[]"
				),
				Arguments.of(
						"a field of a nested anonymous body hides the pattern",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { void g() { new Object() { int[] chars; void h() { probe(chars); } }; } }; }",
						"int[]"
				),
				Arguments.of(
						"a naked lambda parameter in an anonymous body leaves the name unknown",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { void g() { java.util.function.Consumer<int[]> c = chars -> probe(chars); } }; }",
						null
				),
				Arguments.of(
						"a guard does not govern its own left operand",
						"char[] chars; void m(Object o) { switch (o) { case Object x when probe(chars) && x instanceof String chars -> z(); default -> z(); } }",
						"char[]"
				),
				Arguments.of(
						"a for condition governs the body",
						"char[] chars; void m(Object o) { for (; o instanceof String chars; ) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a for condition governs the update",
						"char[] chars; void m(Object o) { for (; o instanceof String chars; probe(chars)) z(); }",
						"String"
				),
				Arguments.of(
						"a for condition does not govern the init",
						"char[] chars; void m(Object o) { for (probe(chars); o instanceof String chars; ) z(); }",
						"char[]"
				),
				Arguments.of(
						"a for condition does not govern its own left operand",
						"char[] chars; void m(Object o) { for (; probe(chars) && o instanceof String chars; ) z(); }",
						"char[]"
				),
				Arguments.of(
						"a negated for condition does not govern the body",
						"char[] chars; void m(Object o) { for (; !(o instanceof String chars); ) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for introduces its condition when false after it",
						"char[] chars; void m(Object o) { for (; !(o instanceof String chars); ) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a for that may break introduces nothing",
						"char[] chars; void m(Object o) { for (; !(o instanceof String chars); ) { if (z()) break; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for condition true introduces nothing after it",
						"char[] chars; void m(Object o) { for (; o instanceof String chars; ) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for without a condition introduces nothing",
						"char[] chars; void m(Object o) { for (;;) { if (o instanceof String chars) break; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for-each introduces nothing",
						"char[] chars; void m(Object o, List<Object> l) { for (var e : l) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a while introduces its condition when false after it",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a while that may break introduces nothing",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { if (z()) break; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a break of a nested loop does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { for (int i = 0; i < 1; ++i) break; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break of a loop that is the whole body does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) for (;;) break; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break of a nested switch does not leave the while",
						"char[] chars; void m(Object o, int k) { while (!(o instanceof String chars)) { switch (k) { case 1: break; default: z(); } } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break of a nested while does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { while (z()) break; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break of a nested do does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { do { break; } while (z()); } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break in a lambda does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { Runnable r = () -> { for (;;) break; }; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break in a lambda does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { Runnable r = () -> { inner: { break inner; } }; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break in an anonymous class body does not leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { new Object() { void g() { inner: { break inner; } } }; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a while condition true introduces nothing after it",
						"char[] chars; void m(Object o) { while (o instanceof String chars) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a while condition || introduces its operands when false",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars) || z()) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a while condition && introduces nothing when false",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars) && z()) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a while does not reach past its block",
						"char[] chars; void m(Object o) { { while (!(o instanceof String chars)) z(); } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled while introduces its condition when false",
						"char[] chars; void m(Object o) { label: while (!(o instanceof String chars)) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break leaves the labeled while",
						"char[] chars; void m(Object o) { label: while (!(o instanceof String chars)) { break label; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled break in a nested loop may leave the while",
						"char[] chars; void m(Object o) { label: while (!(o instanceof String chars)) { for (;;) break label; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled if introduces what the if does",
						"char[] chars; int m(Object o) { label: if (!(o instanceof String chars)) return 0; probe(chars); return 1; }",
						"String"
				),
				Arguments.of(
						"a labeled if its then-branch breaks out of introduces nothing",
						"char[] chars; void m(Object o) { label: if (!(o instanceof String chars)) break label; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a while with a constant condition introduces nothing",
						"char[] chars; void m(Object o) { while (true) { if (o instanceof String chars) break; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a do condition does not govern the body",
						"char[] chars; void m(Object o) { do { probe(chars); } while (o instanceof String chars); }",
						"char[]"
				),
				Arguments.of(
						"a negated do condition does not govern a braceless body",
						"char[] chars; void m(Object o) { do probe(chars); while (!(o instanceof String chars)); }",
						"char[]"
				),
				Arguments.of(
						"a do introduces its condition when false after it",
						"char[] chars; void m(Object o) { do z(); while (!(o instanceof String chars)); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a do that may break introduces nothing",
						"char[] chars; void m(Object o) { do { if (z()) break; } while (!(o instanceof String chars)); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a do condition true introduces nothing after it",
						"char[] chars; void m(Object o) { do z(); while (o instanceof String chars); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a continue does not leave the do",
						"char[] chars; void m(Object o) { do { z(); continue; } while (!(o instanceof String chars)); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break that is the whole while body leaves it",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) break; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a break that is the whole for body leaves it",
						"char[] chars; void m(Object o) { for (; !(o instanceof String chars); ) break; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a break that is the whole do body leaves it",
						"char[] chars; void m(Object o) { do break; while (!(o instanceof String chars)); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a break under a braceless if may leave the while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) if (z()) break; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled for introduces its condition when false",
						"char[] chars; void m(Object o) { label: for (; !(o instanceof String chars); ) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break leaves the labeled for",
						"char[] chars; void m(Object o) { label: for (; !(o instanceof String chars); ) { break label; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled do introduces its condition when false",
						"char[] chars; void m(Object o) { label: do z(); while (!(o instanceof String chars)); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break leaves the labeled do",
						"char[] chars; void m(Object o) { label: do { break label; } while (!(o instanceof String chars)); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a doubly labeled while introduces its condition when false",
						"char[] chars; void m(Object o) { outer: inner: while (!(o instanceof String chars)) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled block that is the whole while body does not leave it",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) inner: { break inner; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break of a loop inside the while does not leave it",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { inner: for (;;) break inner; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled break through an inner label leaves the while",
						"char[] chars; void m(Object o) { outer: while (!(o instanceof String chars)) { inner: { break outer; } } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled continue does not leave the while",
						"char[] chars; void m(Object o) { outer: while (!(o instanceof String chars)) { for (;;) continue outer; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a doubly labeled if introduces what the if does",
						"char[] chars; int m(Object o) { outer: inner: if (!(o instanceof String chars)) return 0; probe(chars); return 1; }",
						"String"
				),
				Arguments.of(
						"a doubly labeled if its then-branch breaks the outer label of introduces nothing",
						"char[] chars; void m(Object o) { outer: inner: if (!(o instanceof String chars)) break outer; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a doubly labeled if its then-branch breaks the inner label of introduces nothing",
						"char[] chars; void m(Object o) { outer: inner: if (!(o instanceof String chars)) break inner; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled if breaking an enclosing loop's label introduces its pattern",
						"char[] chars; void m(Object o) { outer: for (;;) { label: if (!(o instanceof String chars)) break outer; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a labeled if whose then-block breaks only an inner block introduces its pattern",
						"char[] chars; void m(Object o) { label: if (!(o instanceof String chars)) { inner: { break inner; } return; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled if whose else returns introduces its pattern when true",
						"char[] chars; void m(Object o) { label: if (o instanceof String chars) z(); else return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a labeled if whose else breaks its label introduces nothing",
						"char[] chars; void m(Object o) { label: if (o instanceof String chars) z(); else break label; probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled if with an unlabeled break introduces its pattern",
						"char[] chars; void m(List<Object> l) { for (var o : l) { label: if (!(o instanceof String chars)) break; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a then-branch labeled block that returns introduces the pattern",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) block: { return; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a then-branch labeled block its own label breaks introduces nothing",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) block: { if (z()) break block; return; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a then-branch labeled block breaking only an inner block introduces the pattern",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) block: { inner: { break inner; } return; } probe(chars); }",
						"String"
				),
				Arguments.of(
						"a local of a labeled block",
						"char[] chars; void m() { label: { String chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local read inside a labeled block",
						"char[] chars; void m() { String chars = \"\"; label: { probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local of a labeled block does not reach past it",
						"char[] chars; void m() { label: { String chars = \"\"; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for-init local of a labeled for",
						"char[] chars; void m() { label: for (String chars = \"\"; ; ) probe(chars); }",
						"String"
				),
				Arguments.of(
						"a local of an earlier statement group of a labeled switch",
						"char[] chars; void m(int k) { label: switch (k) { case 1: String chars; break label; case 2: chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a label named like a local does not hide it",
						"char[] chars; void m() { String chars = \"\"; chars: for (;;) { probe(chars); break chars; } }",
						"String"
				),
				Arguments.of(
						"a label named like a field does not hide it",
						"char[] chars; void m() { chars: { probe(chars); } }",
						"char[]"
				),
				Arguments.of(
						"a label named like the pattern introduces the pattern",
						"char[] chars; void m(Object o) { chars: while (!(o instanceof String chars)) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a break of a label named like the pattern leaves the while",
						"char[] chars; void m(Object o) { chars: while (!(o instanceof String chars)) { break chars; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a local after a labeled statement",
						"char[] chars; void m() { label: z(); String chars = \"\"; probe(chars); }",
						"String"
				),
				Arguments.of(
						"a while with an empty body introduces its condition when false",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)); probe(chars); }",
						"String"
				),
				Arguments.of(
						"a for-each iterable's pattern does not govern the body",
						"char[] chars; void m(Object o) { for (var e : o instanceof List<?> chars ? chars : List.of()) probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a for-each iterable's pattern is not introduced after the loop",
						"char[] chars; void m(Object o) { for (var e : !(o instanceof List<?> chars) ? List.of() : chars) z(); probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a local of an earlier statement group is in scope in a later one",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; break; case 2: chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local of an earlier statement group is in scope under default",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; break; default: chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local two statement groups back is in scope",
						"char[] chars; void m(int k) { switch (k) { case 1: z(); break; case 2: String chars; break; default: chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local of an earlier statement group falls through",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; case 2: chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a local of an earlier statement group reaches a nested switch",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; break; case 2: chars = \"\"; switch (k) { case 3: probe(chars); } } }",
						"String"
				),
				Arguments.of(
						"a local of an earlier statement group reaches a block of a later one",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; break; case 2: { chars = \"\"; probe(chars); } } }",
						"String"
				),
				Arguments.of(
						"a local of the same statement group after a fall-through label",
						"char[] chars; void m(int k) { switch (k) { case 1: z(); case 2: String chars = \"\"; probe(chars); } }",
						"String"
				),
				Arguments.of(
						"a block local of an earlier statement group is out of scope",
						"char[] chars; void m(int k) { switch (k) { case 1: { String chars; } break; case 2: probe(chars); } }",
						"char[]"
				),
				Arguments.of(
						"a local of a later statement group is out of scope",
						"char[] chars; void m(int k) { switch (k) { case 2: probe(chars); break; case 1: String chars; } }",
						"char[]"
				),
				Arguments.of(
						"a local of a switch rule is out of scope in another rule",
						"char[] chars; void m(int k) { switch (k) { case 1 -> { String chars; } default -> probe(chars); } }",
						"char[]"
				),
				Arguments.of(
						"a local of a statement group does not reach past the switch",
						"char[] chars; void m(int k) { switch (k) { case 1: String chars; break; default: break; } probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"a labeled break of a block inside the while does not leave it",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) { inner: { break inner; } } probe(chars); }",
						"String"
				),
				Arguments.of(
						"var inferred from a call",
						"void m(String n) { final var c = n.toCharArray(); probe(c); }",
						"[C"
				),
				Arguments.of(
						"var inferred from an array access",
						"void m(char[][] g) { final var r = g[0]; probe(r); }",
						"char[]"
				),
				Arguments.of("var with no initializer", "void m() { var s; probe(s); }", null),
				Arguments.of("non-collection parameter", "void m(Iterable<String> s) { probe(s); }", "Iterable"),
				Arguments.of("unresolvable type", "void m(Mystery s) { probe(s); }", "Mystery"),
				Arguments.of(
						"catch parameter",
						"void m() { try { z(); } catch (RuntimeException e) { probe(e); } }",
						"RuntimeException"
				),
				Arguments.of("raw cast", "void m(Object o) { probe((List) o); }", "List"),
				Arguments.of("generic cast", "void m(Object o) { probe((List<String>) o); }", "List"),
				Arguments.of("parenthesized", "void m(List<String> s) { probe((s)); }", "List"),
				Arguments.of("doubly parenthesized", "void m(List<String> s) { probe(((s))); }", "List"),
				Arguments.of(
						"ternary with matching branches",
						"void m(boolean c, List<String> a, List<String> b) { probe(c ? a : b); }",
						"List"
				),
				Arguments.of(
						"ternary with divergent branches",
						"void m(boolean c, List<String> a, Iterable<String> b) { probe(c ? a : b); }",
						null
				),
				Arguments.of(
						"nested ternary",
						"void m(boolean c, List<String> a, List<String> b, List<String> d) { probe(c ? (c ? a : b) : d); }",
						"List"
				),
				Arguments.of(
						"ternary nested in the false branch",
						"void m(boolean c, List<String> a, List<String> b, List<String> d) { probe(c ? a : (c ? b : d)); }",
						"List"
				),
				Arguments.of(
						"ternary with a parenthesized true branch",
						"void m(boolean c, List<String> a, List<String> b) { probe(c ? (a) : b); }",
						"List"
				),
				Arguments.of(
						"ternary with a parenthesized false branch",
						"void m(boolean c, List<String> a, List<String> b) { probe(c ? a : (b)); }",
						"List"
				),
				Arguments.of(
						"ternary with a parenthesized condition",
						"void m(int n, List<String> a, List<String> b) { probe((n > 0) ? a : b); }",
						"List"
				),
				Arguments.of(
						"call on a resolvable receiver",
						"void m(Map<String, String> x) { probe(x.values()); }",
						"java.util.Collection"
				),
				Arguments.of(
						"chained call",
						"void m(List<String> s) { probe(s.subList(0, 1).subList(0, 1)); }",
						"java.util.List"
				),
				Arguments.of(
						"call returning an array", "void m(String s) { probe(s.split(\",\")); }", "[Ljava.lang.String;"
				),
				Arguments.of(
						"bare same-file call", "List<String> mk() { return null; } void m() { probe(mk()); }", "List"
				),
				Arguments.of("bare same-file call with no such method", "void m() { probe(nope(1)); }", null),
				Arguments.of("fully qualified static call", "void m() { probe(java.time.DayOfWeek.values()); }", null),
				Arguments.of(
						"record accessor by its bare name",
						"record R(char[] data) { void g() { probe(data()); } }",
						"char[]"
				),
				Arguments.of(
						"record accessor through this",
						"record R(char[] data) { void g() { probe(this.data()); } }",
						"char[]"
				),
				Arguments.of(
						"record accessor at a non-zero arity",
						"record R(char[] data) { void g() { probe(data(1)); } }",
						null
				),
				Arguments.of(
						"an explicit accessor outranks the component",
						"record R(char[] data) { String data() { return null; } void g() { probe(data()); } }",
						"String"
				),
				Arguments.of(
						"a varargs component is not re-dimensioned",
						"record R(char... cs) { void g() { probe(cs); } }",
						"char[]"
				),
				Arguments.of(
						"a varargs component read through this",
						"record R(char... cs) { void g() { probe(this.cs); } }",
						"char[]"
				),
				Arguments.of(
						"a varargs component read by its accessor",
						"record R(char... cs) { void g() { probe(cs()); } }",
						"char[]"
				),
				Arguments.of(
						"a varargs component keeps its own declared dimension",
						"record R(char[]... rows) { void g() { probe(rows); } }",
						"char[][]"
				),
				Arguments.of(
						"a varargs component's own dimension through this",
						"record R(char[]... rows) { void g() { probe(this.rows); } }",
						"char[][]"
				),
				Arguments.of(
						"a varargs component's own dimension by accessor",
						"record R(char[]... rows) { void g() { probe(rows()); } }",
						"char[][]"
				),
				Arguments.of(
						"an element of an array-typed varargs component",
						"record R(char[]... rows) { void g() { probe(rows[0]); } }",
						"char[]"
				),
				Arguments.of(
						"a varargs parameter keeps its own declared dimension",
						"void m(char[]... rows) { probe(rows); }",
						"char[][]"
				),
				Arguments.of(
						"a varargs component with a qualified element",
						"record R(java.util.List... xs) { void g() { probe(xs); } }",
						"java.util.List[]"
				),
				Arguments.of(
						"a varargs component with a nested-type element",
						"static class Outer { static class Inner {} } record R(Outer.Inner... xs) { void g() { probe(xs); } }",
						"Outer.Inner[]"
				),
				Arguments.of(
						"a varargs component with a generic element",
						"record R(java.util.List<String>... xs) { void g() { probe(xs); } }",
						"java.util.List[]"
				),
				Arguments.of(
						"a varargs component with a type-variable element",
						"record R<E>(E... xs) { void g() { probe(xs); } }",
						"E[]"
				),
				Arguments.of(
						"an element of a type-variable varargs component",
						"record R<E>(E... xs) { void g() { probe(xs[0]); } }",
						"E"
				),
				Arguments.of(
						"an annotated dimension on a varargs component",
						"@interface A {} record R(char @A []... rows) { void g() { probe(rows); } }",
						"char[][]"
				),
				Arguments.of(
						"an annotated dimension on an array parameter",
						"@interface A {} void m(char @A [] cs) { probe(cs); }",
						"char[]"
				),
				Arguments.of("a scalar primitive parameter names no type", "void m(char c) { probe(c); }", null),
				Arguments.of(
						"a record component through a typed receiver",
						"record R(char[] data) {} void m(R r) { probe(r.data()); }",
						"char[]"
				),
				Arguments.of(
						"a method the anonymous body itself declares",
						"char[] pick() { return null; } Object g() { return new Object() { void h() { probe(pick()); } }; }",
						"char[]"
				),
				Arguments.of(
						"a method the anonymous body inherits",
						"static class Base { String pick() { return null; } } char[] pick() { return null; } Object g() { return new Base() { void h() { probe(this.pick()); } }; }",
						"String"
				),
				Arguments.of(
						"an anonymous body with no such method falls through",
						"static class Base {} char[] pick() { return null; } Object g() { return new Base() { void h() { probe(pick()); } }; }",
						"char[]"
				),
				Arguments.of(
						"super from a plain same-file subclass",
						"static class Base { char[] pick() { return null; } } static class Sub extends Base { void h() { probe(super.pick()); } }",
						"char[]"
				),
				Arguments.of(
						"a method an enum constant body itself declares",
						"enum E { A { char[] pick() { return null; } void h() { probe(pick()); } }; String pick() { return null; } }",
						"char[]"
				),
				Arguments.of(
						"super in an enum constant body",
						"enum E { A { void h() { probe(super.pick()); } }; char[] pick() { return null; } }",
						"char[]"
				),
				Arguments.of(
						"a method inherited two links up",
						"static class Top { char[] pick() { return null; } } static class Mid extends Top {} static class Sub extends Mid { void h() { probe(pick()); } }",
						"char[]"
				),
				Arguments.of(
						"a method inherited through implements",
						"interface Face { char[] pick(); } abstract static class Sub implements Face { void h() { probe(pick()); } }",
						"char[]"
				),
				Arguments.of(
						"an interface constant inherited through implements",
						"interface Face { char[] CHARS = null; } static class Sub implements Face { void h() { probe(CHARS); } }",
						"char[]"
				),
				Arguments.of(
						"a method on the second name of one clause",
						"interface A {} interface B { char[] pick(); } abstract static class Sub implements A, B { void h() { probe(pick()); } }",
						"char[]"
				),
				Arguments.of(
						"a field inherited through the second of two clauses",
						"static class Base {} interface Face { char[] CHARS = null; } abstract static class Sub extends Base implements Face { void h() { probe(CHARS); } }",
						"char[]"
				),
				Arguments.of(
						"a constant inherited from a same-file annotation type",
						"@interface Ann { char[] CHARS = {}; } abstract static class Sub implements Ann { void h() { probe(CHARS); } }",
						"char[]"
				),
				Arguments.of(
						"a supertype that is a member type inherited from an interface",
						"interface Face { class Deep { char[] chars; } } static class Holder implements Face { static class Inner extends Deep { void h() { probe(chars); } } }",
						"char[]"
				),
				Arguments.of(
						"a method lookup through an inheritance cycle terminates",
						"static class A extends B { void h() { probe(pick()); } } static class B extends A {}",
						null
				),
				Arguments.of(
						"a field lookup through an inheritance cycle terminates",
						"static class A extends B { void h() { probe(chars); } } static class B extends A {}",
						null
				),
				Arguments.of(
						"a for-each whose iterable the loop variable shadows terminates",
						"char[][] items; void m() { for (var items : items) probe(items); }",
						"char[]"
				),
				Arguments.of(
						"Outer.this on a call is not resolved",
						"char[] pick() { return null; } class Inner { void h() { probe(T.this.pick()); } }",
						null
				),
				Arguments.of(
						"Outer.this on a field is resolved",
						"char[] chars = null; class Inner { void h() { probe(T.this.chars); } }",
						"char[]"
				),
				Arguments.of(
						"a record's static field is no accessor of a bare call",
						"static char[] pick() { return null; } record R(int a) { static String pick; void g() { probe(pick()); } }",
						"char[]"
				),
				Arguments.of(
						"a record's static field is no accessor through a typed receiver",
						"record R(int a) { static String pick; char[] pick() { return null; } } void m(R r) { probe(r.pick()); }",
						null
				),
				Arguments.of(
						"field of a local class named by its type is not resolved",
						"void m() { class Box { static String items; } probe(Box.items); }",
						null
				),
				Arguments.of(
						"field of an inherited member type named by its type is not resolved",
						"static class Base { static class Deep { static char[] items; } } static class Sub extends Base { void m() { probe(Deep.items); } }",
						null
				),
				Arguments.of("literal", "void m() { probe(1); }", null)
		);
	}

	@Nullable
	private static DetailAST findProbeCall(@Nonnull DetailAST node) {
		if (node.getType() == TokenTypes.METHOD_CALL) {
			final var callee = node.getFirstChild();
			if (callee != null && callee.getType() == TokenTypes.IDENT && "probe".equals(callee.getText()))
				return node;
		}
		for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var found = findProbeCall(child);
			if (found != null)
				return found;
		}
		return null;
	}

	@Nonnull
	private static String nameAndLine(@Nullable DetailAST declarator) {
		if (declarator == null)
			return "none";

		final var name = declarator.findFirstToken(TokenTypes.IDENT);
		return name.getText() + '@' + name.getLineNo();
	}

	private static Stream<Arguments> obscuringReceiverProvider() {
		return Stream.of(
				Arguments.of(
						"parameter",
						"class T { void f(java.awt.Container List) { List.remove(0); } }",
						"remove",
						"java.awt.Container"
				),
				Arguments.of(
						"local",
						"class T { void f() { java.awt.Container List = null; List.remove(0); } }",
						"remove",
						"java.awt.Container"
				),
				Arguments.of(
						"field",
						"class T { java.awt.Container List; void f() { List.remove(0); } }",
						"remove",
						"java.awt.Container"
				),
				Arguments.of(
						"for-each variable",
						"class T { void f(java.awt.Container[] cs) { for (java.awt.Container List : cs) List.remove(0); } }",
						"remove",
						"java.awt.Container"
				),
				Arguments.of(
						"catch parameter",
						"class T { void f() { try { g(); } catch (RuntimeException List) { List.toString(); } } void g() {} }",
						"toString",
						"RuntimeException"
				),
				Arguments.of(
						"try-with-resources resource",
						"class T { void f() throws Exception { try (java.io.InputStream List = null) { List.read(); } } }",
						"read",
						"java.io.InputStream"
				),
				Arguments.of(
						"typed lambda parameter",
						"class T { void f(java.util.List<java.util.ArrayList<String>> l) { l.forEach((java.util.ArrayList List) -> List.size()); } }",
						"size",
						"java.util.ArrayList"
				),
				Arguments.of(
						"var local",
						"class T { void f() { var List = new StringBuilder(); List.length(); } }",
						"length",
						"StringBuilder"
				),
				Arguments.of(
						"instanceof pattern variable in scope",
						"class T { void f(Object o) { if (o instanceof java.awt.Container List) List.remove(0); } }",
						"remove",
						"java.awt.Container"
				),
				Arguments.of(
						"instanceof pattern variable that may bind across a class body",
						"class T { void f(Object o) { if (o instanceof java.awt.Container List) new Object() { void g() { List.remove(0); } }; } }",
						"remove",
						null
				),
				Arguments.of(
						"naked lambda parameter, type unspellable from here",
						"class T { void f(java.util.List<String> l) { l.forEach(List -> List.toString()); } }",
						"toString",
						null
				),
				Arguments.of(
						"enum constant in its enum",
						"class T { enum E { List; int remove(int i) { return i; } void f() { List.remove(0); } } }",
						"remove",
						"E"
				),
				Arguments.of(
						"nothing binds the name, so it is a type after all",
						"class T { void f() { Foo.bar(); } }",
						"bar",
						"Foo"
				),
				Arguments.of(
						"genuine static call",
						"class T { void f() { String.valueOf(0); } }",
						"valueOf",
						"String"
				),
				Arguments.of(
						"lowercase receiver",
						"class T { void f(java.util.List list) { list.size(); } }",
						"size",
						"java.util.List"
				),
				Arguments.of(
						"binder written below the use is not in scope there",
						"class T { void f() { List.remove(0); java.awt.Container List = null; } }",
						"remove",
						"List"
				)
		);
	}

	/**
	 * For each read {@code z} is passed in {@code source}, in source order, the read's name and the
	 * token and name of the pattern {@link AstResolve#patternVariableInScope} finds for it, the reads
	 * asked last to first with {@code reversed}.
	 */
	@Nonnull
	private static List<String> patternsInScopeAtEachRead(@Nonnull String source, boolean reversed) throws Exception {
		ProvenTypes.clearForRoot();
		final var reads = new ArrayList<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		pending.push(parseSource(source));
		while (!pending.isEmpty()) {
			final var node = pending.pop();
			if (node.getType() == TokenTypes.METHOD_CALL && "z".equals(node.getFirstChild().getText()))
				reads.add(node.findFirstToken(TokenTypes.ELIST).getFirstChild().getFirstChild());
			for (var child = node.getLastChild(); child != null; child = child.getPreviousSibling())
				pending.push(child);
		}

		final var answers = new String[reads.size()];
		for (var asked = 0; asked < reads.size(); ++asked) {
			final var index = reversed ? reads.size() - 1 - asked : asked;
			final var read = reads.get(index);
			final var pattern = AstResolve.patternVariableInScope(read, read.getText());
			answers[index] = read.getText() + ": "
					+ (pattern == null ? null : TokenUtil.getTokenName(pattern.getType()) + " " + pattern.findFirstToken(TokenTypes.IDENT).getText());
		}
		return List.of(answers);
	}

	private static Stream<Arguments> patternVariableIsBoundProvider() {
		final var probe = " static void probe(Object o) {}";
		return Stream.of(
				Arguments.of(
						"pattern governing the call",
						"class T { void m(Object o) { if (o instanceof String s) probe(s); }" + probe + " }",
						true
				),
				Arguments.of(
						"pattern of another name",
						"class T { void m(Object o) { if (o instanceof String t) probe(t); }" + probe + " }",
						false
				),
				Arguments.of("no pattern", "class T { void m(Object s) { probe(s); }" + probe + " }", false),
				Arguments.of(
						"pattern declared after the call",
						"class T { void m(Object o) { probe(o); if (o instanceof String s) z(s); }" + probe
								+ " static void z(String s) {} }",
						true
				),
				Arguments.of(
						"pattern in another method",
						"class T { void a(Object o) { if (o instanceof String s) z(s); } void m() { probe(null); }"
								+ probe + " static void z(String s) {} }",
						true
				),
				Arguments.of(
						"pattern in another top-level class",
						"class U { boolean a(Object o) { return o instanceof String s && s.isEmpty(); } } class T { void m() { probe(null); }" + probe + " }",
						true
				),
				Arguments.of(
						"record pattern component",
						"class T { record P(Object x) {} void m(Object o) { if (o instanceof P(String s)) probe(s); }"
								+ probe + " }",
						true
				),
				Arguments.of(
						"switch case pattern",
						"class T { void m(Object o) { switch (o) { case String s -> probe(s); default -> probe(o); } }"
								+ probe + " }",
						true
				)
		);
	}

	private static Stream<Arguments> primitiveArrayDeclarationProvider() {
		return Stream.of(
				Arguments.of("boolean"),
				Arguments.of("byte"),
				Arguments.of("char"),
				Arguments.of("double"),
				Arguments.of("float"),
				Arguments.of("int"),
				Arguments.of("long"),
				Arguments.of("short")
		);
	}

	private static Stream<Arguments> primitiveArrayInitializerProvider() {
		return Stream.of(
				Arguments.of("boolean", "new boolean[]{true}"),
				Arguments.of("byte", "new byte[]{1}"),
				Arguments.of("char", "new char[]{'a'}"),
				Arguments.of("double", "new double[]{1.0}"),
				Arguments.of("float", "new float[]{1.0f}"),
				Arguments.of("int", "new int[]{1}"),
				Arguments.of("long", "new long[]{1L}"),
				Arguments.of("short", "new short[]{1}")
		);
	}

	private static Stream<Arguments> primitiveArrayProvider() {
		return Stream.of(
				Arguments.of("boolean", "new boolean[10]"),
				Arguments.of("byte", "new byte[10]"),
				Arguments.of("char", "new char[10]"),
				Arguments.of("double", "new double[10]"),
				Arguments.of("float", "new float[10]"),
				Arguments.of("int", "new int[10]"),
				Arguments.of("long", "new long[10]"),
				Arguments.of("short", "new short[10]")
		);
	}

	private static Stream<Arguments> primitiveExplicitTypeProvider() {
		return Stream.of(
				Arguments.of("boolean x = false"),
				Arguments.of("byte x = 0"),
				Arguments.of("char x = 0"),
				Arguments.of("double x = 0"),
				Arguments.of("float x = 0"),
				Arguments.of("int x = 0"),
				Arguments.of("long x = 0"),
				Arguments.of("short x = 0")
		);
	}

	/** The {@code EXPR} passed to the first {@code probe} call in {@code root}. */
	@Nonnull
	private static DetailAST probeArgument(@Nonnull DetailAST root) {
		final var arguments = requireNonNull(requireNonNull(findProbeCall(root)).findFirstToken(TokenTypes.ELIST));
		return requireNonNull(arguments.getFirstChild());
	}

	@Nonnull
	private static DetailAST probingClass(@Nonnull String classBody) throws Exception {
		return parseSource("class T { static Object probe(Object o) { return o; } static void z() {}\n" + classBody + "\n}");
	}

	@Nonnull
	private static Arguments readOrder(
			@Nonnull String description, @Nonnull String classBody, @Nonnull String... expected
	) {
		return Arguments.of(description, classBody, List.of(expected));
	}

	/** Each body starts on line 2. */
	private static Stream<Arguments> readOrderProvider() {
		return Stream.of(
				readOrder(
						"before and after the local, by line",
						"char[] items;\nvoid m() { probe(items);\nString items = null;\nprobe(items); }",
						"char[] items@2",
						"String items@4"
				),
				readOrder(
						"before and after the local, by column",
						"char[] items;\nvoid m() { probe(items); String items = null; probe(items); }",
						"char[] items@2",
						"String items@3"
				),
				readOrder(
						"sibling blocks and between them",
						"char[] items;\nvoid m() { {\nString items = null; probe(items); }\nprobe(items);\n{ int[] items = null; probe(items); } }",
						"String items@4",
						"char[] items@2",
						"int[] items@6"
				),
				readOrder(
						"methods, one parameter hiding the field",
						"long[] items;\nvoid a(String items) { probe(items); }\nvoid b(char[] items) { probe(items); }\n"
								+ "void c() { int[] items = null; probe(items); }\nvoid d() { probe(items); }",
						"String items@3",
						"char[] items@4",
						"int[] items@5",
						"long[] items@2"
				),
				readOrder(
						"nested classes and the outer one",
						"static class A { String items; void m() { probe(items); } }\n"
								+ "static class B { char[] items; void m() { probe(items); } }\nint[] items; void m() { probe(items); }",
						"String items@2",
						"char[] items@3",
						"int[] items@4"
				),
				readOrder(
						"field above and below",
						"void a() { probe(items); }\nchar[] items;\nvoid b() { probe(items); }",
						"char[] items@3",
						"char[] items@3"
				),
				readOrder(
						"anonymous bodies under a parameter",
						"void m(char[] items) { new Object() { void g() {\nString items = null; probe(items); } };\nprobe(items);\n"
								+ "new Object() { int[] items; void g() { probe(items); } }; }",
						"String items@3",
						"char[] items@2",
						"int[] items@5"
				),
				readOrder(
						"local classes, one with a field of its own",
						"void m() { String items = null;\nclass L { void h() { probe(items); } }\n"
								+ "class K { char[] items; void h() { probe(items); } }\nprobe(items); }",
						"String items@2",
						"char[] items@4",
						"String items@2"
				),
				readOrder(
						"nested blocks and a lambda around the local",
						"char[] items;\nvoid m() { { probe(items); }\nString items = null;\n{ { probe(items); } Runnable r = () -> probe(items); } }",
						"char[] items@2",
						"String items@4",
						"String items@4"
				),
				readOrder(
						"naked, typed and var lambda parameters, then a local",
						"char[] items;\nvoid m(java.util.List<String> l) {\nl.forEach(items -> probe(items));\n"
								+ "l.forEach((String items) -> probe(items));\nl.forEach((var items) -> probe(items));\n"
								+ "Object items = null; probe(items); }",
						"null none",
						"String items@5",
						"null items@6",
						"Object items@7"
				),
				readOrder(
						"implicit lambda parameters",
						"String items;\nvoid m(java.util.Map<String, String> l) { l.forEach((items, v) -> probe(items)); }",
						"null items@3"
				),
				readOrder(
						"sibling loops",
						"char[] items;\nvoid m(String[] xs, int[][] ys) { for (String items : xs) probe(items);\n"
								+ "for (int[] items : ys) probe(items);\nfor (Object items = null; items == null; ) probe(items);\nprobe(items); }",
						"String items@3",
						"int[] items@4",
						"Object items@5",
						"char[] items@2"
				),
				readOrder(
						"try local, catches, finally",
						"char[] items;\nvoid m() { try { String items = null; probe(items); }\n"
								+ "catch (IllegalStateException items) { probe(items); }\ncatch (RuntimeException items) { probe(items); }\n"
								+ "finally { probe(items); }\nprobe(items); }",
						"String items@3",
						"IllegalStateException items@4",
						"RuntimeException items@5",
						"char[] items@2",
						"char[] items@2"
				),
				readOrder(
						"resources, catch, finally",
						"char[] items;\nvoid m() throws Exception { try (java.io.InputStream items = null) { probe(items); }\n"
								+ "catch (java.io.IOException e) { probe(items); }\nfinally { probe(items); }\n"
								+ "try (java.io.Reader items = null) { probe(items); } }",
						"java.io.InputStream items@3",
						"char[] items@2",
						"char[] items@2",
						"java.io.Reader items@6"
				),
				readOrder(
						"resource naming an existing local",
						"void m() throws Exception { java.io.Reader items = null;\ntry (items) { probe(items); }\n"
								+ "try (items; java.io.Reader b = null) { probe(items); probe(b); } }",
						"java.io.Reader items@2",
						"java.io.Reader items@2",
						"java.io.Reader b@4"
				),
				readOrder(
						"case groups before, in and after the declaring one",
						"char[] items;\nvoid m(int k) { switch (k) {\ncase 1: probe(items); break;\n"
								+ "case 2: String items = null; probe(items); break;\ncase 3: items = null; probe(items); break;\n"
								+ "default: items = null; probe(items); }\nprobe(items); }",
						"char[] items@2",
						"String items@5",
						"String items@5",
						"String items@5",
						"char[] items@2"
				),
				readOrder(
						"case groups before an empty last one",
						"char[] items;\nvoid m(int k) { switch (k) {\ncase 1: probe(items); break;\n"
								+ "case 2: String items = null; probe(items); break;\ndefault: } }",
						"char[] items@2",
						"String items@5"
				),
				readOrder(
						"local of a switch nested in an earlier group",
						"char[] items;\nvoid m(int k) { switch (k) {\n"
								+ "case 1: switch (k) { case 5: String items = null; probe(items); } break;\ncase 2: probe(items); } }",
						"String items@4",
						"char[] items@2"
				),
				readOrder(
						"switch rules",
						"char[] items;\nvoid m(int k) { switch (k) {\ncase 1 -> { String items = null; probe(items); }\n"
								+ "case 2 -> { int[] items = null; probe(items); }\ndefault -> probe(items); } }",
						"String items@4",
						"int[] items@5",
						"char[] items@2"
				),
				readOrder(
						"multi-declarators with C-style arrays",
						"Object first, items[];\nvoid m() { probe(items); probe(first);\n"
								+ "String first[] = null, items = null; probe(items); probe(first); }",
						"Object[] items@2",
						"Object first@2",
						"String items@4",
						"String[] first@4"
				),
				readOrder(
						"declarator reading itself",
						"char[] items;\nvoid m() { Object first = probe(items),\nitems = probe(items = null); probe(items); }",
						"char[] items@2",
						"Object items@4",
						"Object items@4"
				),
				readOrder(
						"two names interleaved",
						"char[] a;\nlong[] b;\nvoid m() { probe(a); probe(b);\nString a = null; probe(a); probe(b);\n"
								+ "int[] b = null; probe(a); probe(b); }",
						"char[] a@2",
						"long[] b@3",
						"String a@5",
						"long[] b@3",
						"String a@5",
						"int[] b@6"
				),
				readOrder(
						"static and instance initializers",
						"static char[] items;\nstatic { probe(items); String items = null; probe(items); }\n"
								+ "{ int[] items = null; probe(items); }\n{ probe(items); }",
						"char[] items@2",
						"String items@3",
						"int[] items@4",
						"char[] items@2"
				),
				readOrder(
						"record component, constructors and methods",
						"record R(char[] items) {\nR { probe(items); }\nR(String items) { this(items.toCharArray()); probe(items); }\n"
								+ "void g() { probe(items); }\nvoid h() { int[] items = null; probe(items); } }",
						"char[] items@2",
						"String items@4",
						"char[] items@2",
						"int[] items@6"
				),
				readOrder(
						"enum constants, a constant's body, a local hiding one",
						"enum E { A { void f() { probe(A); probe(items); } },\nB;\nchar[] items;\n"
								+ "void f() { probe(B); String A = null; probe(A); } }",
						"E A@2",
						"char[] items@4",
						"E B@3",
						"String A@5"
				),
				readOrder(
						"fields of two supertypes, one declared again",
						"static class B1 { String items; }\nstatic class B2 { char[] items; }\n"
								+ "static class S1 extends B1 { void m() { probe(items); } }\n"
								+ "static class S2 extends B2 { void m() { probe(items); } }\n"
								+ "static class S3 extends B1 { int[] items; void m() { probe(items); } }",
						"String items@2",
						"char[] items@3",
						"int[] items@6"
				),
				readOrder(
						"supertype named like a later local class, inside that class, and after it",
						"static class Base { char[] items; }\nvoid m() { new Base() { void g() { probe(items); } };\n"
								+ "class Base { String items; void h() { new Base() { void g() { probe(items); } }; } }\n"
								+ "new Base() { void g() { probe(items); } }; }",
						"char[] items@2",
						"String items@4",
						"String items@4"
				),
				readOrder(
						"supertype named like a local class, before and after it on one line",
						"static class Base { char[] items; }\nvoid m() { new Base() { void g() { probe(items); } }; "
								+ "class Base { String items; } new Base() { void g() { probe(items); } }; }",
						"char[] items@2",
						"String items@3"
				),
				readOrder(
						"local classes of a closed block and of an earlier case group",
						"static class Base { char[] items; }\nvoid m(int k) { { class Base { String items; } }\n"
								+ "new Base() { void g() { probe(items); } };\n"
								+ "switch (k) { case 1: class Base { int[] items; } break;\n"
								+ "case 2: new Base() { void g() { probe(items); } }; } }",
						"char[] items@2",
						"char[] items@2"
				),
				readOrder(
						"supertypes of one name at two levels, plain and qualified",
						"static class Base { String items; }\n"
								+ "static class A { static class Base { char[] items; } static class Mid extends Base {}\n"
								+ "static class S extends Base { void m() { probe(items); } } }\n"
								+ "static class S extends Base { void m() { probe(items); } }\n"
								+ "static class Q extends A.Mid { void m() { probe(items); } }\n"
								+ "static class D extends A.Base { void m() { probe(items); } }",
						"char[] items@3",
						"String items@2",
						"char[] items@3",
						"char[] items@3"
				),
				readOrder(
						"supertype declared below its use, named like one further out",
						"static class Base { String items; }\nstatic class A {\n"
								+ "static class S extends Base { void m() { probe(items); } }\n"
								+ "static class Base { char[] items; } }",
						"char[] items@5"
				),
				readOrder(
						"member types of one name inherited by two enclosing classes",
						"static class A { static class Deep { String items; } }\n"
								+ "static class B { static class Deep { char[] items; } }\nstatic class Mid extends B {}\n"
								+ "static class Out extends A { static class In extends Mid {\n"
								+ "static class U extends Deep { void m() { probe(items); } } }\n"
								+ "static class V extends Deep { void m() { probe(items); } } }",
						"char[] items@3",
						"String items@2"
				),
				readOrder(
						"field hidden by the nearer supertype, and one two links up",
						"static class Top { String items; char[] other; }\nstatic class Mid extends Top { int items; }\n"
								+ "static class Sub extends Mid { void m() { probe(items); probe(other); } }",
						"null items@3",
						"char[] other@2"
				),
				readOrder(
						"annotation type hiding an outer type, and declaring types of its own",
						"interface Base { String items = null; }\nstatic class Holder { @interface Base { char[] items = {}; }\n"
								+ "abstract static class Sub implements Base { void m() { probe(items); } } }\n"
								+ "@interface Ann { class Deep { int[] items; }\n"
								+ "class Use extends Deep { void m() { probe(items); } } }",
						"char[] items@3",
						"int[] items@5"
				),
				// the pattern gives the type, and is no declarator
				readOrder(
						"pattern, field and later local",
						"long[] items;\nvoid m(Object o) { if (o instanceof String items) probe(items);\nchar[] items = null; probe(items); }",
						"String items@2",
						"char[] items@4"
				)
		);
	}

	@Nullable
	private static String receiverTypeIn(@Nonnull String source, @Nonnull String methodName) throws Exception {
		return AstResolve.getReceiverTypeName(callOf(source, methodName));
	}

	private static Stream<Arguments> receiverTypeSiteProvider() {
		final var plainField = "com.etk2000.checkstyle.testhelpers.ClasspathPlainField";
		return Stream.of(
				Arguments.of(
						"bare call",
						"class T {\n\tvoid other() {\n\t}\n\n\tvoid m() {\n\t\tother();\n\t}\n}",
						"other",
						"METHOD_CALL@6"
				),
				Arguments.of(
						"chained call",
						"class T {\n\tString s;\n\n\tvoid m() {\n\t\ts.trim().length();\n\t}\n}",
						"length",
						"METHOD_CALL@5"
				),
				Arguments.of(
						"type named at the call",
						"class T {\n\tvoid m() {\n\t\tString.valueOf(1);\n\t}\n}",
						"valueOf",
						"METHOD_CALL@3"
				),
				Arguments.of(
						"super receiver",
						"class T {\n\tvoid m() {\n\t\tsuper.toString();\n\t}\n}",
						"toString",
						"METHOD_CALL@3"
				),
				Arguments.of(
						"parameter",
						"class T {\n\tvoid m(\n\t\t\tString s\n\t) {\n\t\ts.length();\n\t}\n}",
						"length",
						"PARAMETER_DEF@3"
				),
				Arguments.of(
						"primitive varargs parameter",
						"class T {\n\tvoid m(\n\t\t\tchar... cs\n\t) {\n\t\tcs.clone();\n\t}\n}",
						"clone",
						"PARAMETER_DEF@3"
				),
				Arguments.of(
						"local",
						"class T {\n\tvoid m() {\n\t\tfinal String s = \"\";\n\t\ts.length();\n\t}\n}",
						"length",
						"VARIABLE_DEF@3"
				),
				Arguments.of(
						"var copy reads back to its source",
						"class T {\n\tvoid m() {\n\t\tfinal String s = \"\";\n\t\tfinal var copy = s;\n\t\tcopy.length();\n\t}\n}",
						"length",
						"VARIABLE_DEF@3"
				),
				Arguments.of(
						"var whose type is not read",
						"class T {\n\tvoid m(String csv) {\n\t\tfinal var parts = csv.split(\",\");\n\t\tparts.clone();\n\t}\n}",
						"clone",
						"METHOD_CALL@4"
				),
				Arguments.of(
						"field inherited from outside the file",
						"class T extends " + plainField + " {\n\tvoid m() {\n\t\tplain.length();\n\t}\n}",
						"length",
						"METHOD_CALL@3"
				),
				Arguments.of(
						"this field beside a shadowing parameter",
						"class T {\n\tString text;\n\n\tvoid m(Object text) {\n\t\tthis.text.length();\n\t}\n}",
						"length",
						"VARIABLE_DEF@2"
				),
				Arguments.of(
						"record component",
						"record R(\n\t\tString text\n) {\n\tint m() {\n\t\treturn text.length();\n\t}\n}",
						"length",
						"RECORD_COMPONENT_DEF@2"
				),
				Arguments.of(
						"this record component",
						"record R(\n\t\tString text\n) {\n\tint m() {\n\t\treturn this.text.length();\n\t}\n}",
						"length",
						"RECORD_COMPONENT_DEF@2"
				),
				Arguments.of(
						"record component read in the compact constructor",
						"record R(\n\t\tString text\n) {\n\tR {\n\t\ttext.length();\n\t}\n}",
						"length",
						"RECORD_COMPONENT_DEF@2"
				),
				Arguments.of(
						"this field inherited from outside the file",
						"class T extends " + plainField + " {\n\tvoid m() {\n\t\tthis.plain.length();\n\t}\n}",
						"length",
						"METHOD_CALL@3"
				),
				Arguments.of(
						"field of an enclosing instance",
						"class T {\n\tString text;\n\n\tclass Inner {\n\t\tvoid m() {\n\t\t\tT.this.text.length();\n\t\t}\n\t}\n}",
						"length",
						"METHOD_CALL@6"
				),
				Arguments.of(
						"field of another variable",
						"class T {\n\tString text;\n\n\tvoid m(T other) {\n\t\tother.text.length();\n\t}\n}",
						"length",
						"METHOD_CALL@5"
				)
		);
	}

	/**
	 * A scalar primitive field answers null, as it does anywhere else, since no primitive type name
	 * is given (see {@code primitiveExplicitTypeProvider}).
	 */
	private static Stream<Arguments> resolveVariableTypeAnnotationArgumentProvider() {
		return Stream.of(
				Arguments.of(
						"on a method",
						"class T { @interface A { String value(); } static final String s = \"a\"; @A(s) void m() {} }",
						"String"
				),
				Arguments.of(
						"on a local",
						"class T { @interface A { String value(); } static final String s = \"a\"; void m() { @A(s) String t = null; } }",
						"String"
				),
				Arguments.of(
						"on a guarded case pattern of the name",
						"class T { @interface A { String value(); } static final String s = \"a\"; void m(Object o) { switch (o) { case @A(s) String s when s.isEmpty() -> {} default -> {} } } }",
						"String"
				),
				Arguments.of(
						"an int constant on a method",
						"class T { @interface A { int value(); } static final int s = 1; @A(s) void m() {} }",
						null
				)
		);
	}

	private static Stream<Arguments> resolveVariableTypePatternProvider() {
		return Stream.of(
				Arguments.of(
						"governing the right operand of &&",
						"char[] chars; void m(Object o) { if (o instanceof String chars && probe(chars) != null) z(); }",
						"String"
				),
				Arguments.of(
						"after an early return",
						"char[] chars; void m(Object o) { if (!(o instanceof String chars)) return; probe(chars); }",
						"String"
				),
				Arguments.of(
						"after a while",
						"char[] chars; void m(Object o) { while (!(o instanceof String chars)) z(); probe(chars); }",
						"String"
				),
				Arguments.of(
						"beside no field", "void m(Object o) { if (o instanceof String chars) probe(chars); }", "String"
				),
				Arguments.of(
						"in the else, out of scope",
						"char[] chars; void m(Object o) { if (o instanceof String chars) z(); else probe(chars); }",
						"char[]"
				),
				Arguments.of(
						"across an anonymous class body",
						"char[] chars; void m(Object o) { if (o instanceof String chars) new Object() { void g() { probe(chars); } }; }",
						null
				),
				Arguments.of(
						"a var record component",
						"char[] chars; record P(Object v) {} void m(Object o) { if (o instanceof P(var chars)) probe(chars); }",
						null
				)
		);
	}

	private static Stream<Arguments> resolveVariableTypeVarargsProvider() {
		return Stream.of(
				Arguments.of("varargs parameter", "void m(String... s) { probe(s); }", "String[]"),
				Arguments.of("varargs of an array type", "void m(String[]... s) { probe(s); }", "String[][]"),
				Arguments.of("primitive varargs parameter", "void m(char... s) { probe(s); }", "char[]"),
				Arguments.of("varargs of a primitive array type", "void m(char[]... s) { probe(s); }", "char[][]"),
				Arguments.of(
						"varargs of a qualified generic element",
						"void m(java.util.List<String>... s) { probe(s); }",
						"java.util.List[]"
				),
				Arguments.of("array parameter", "void m(String[] s) { probe(s); }", "String[]"),
				Arguments.of("C-style array parameter", "void m(String s[]) { probe(s); }", "String[]"),
				Arguments.of("scalar parameter", "void m(String s) { probe(s); }", "String"),
				Arguments.of(
						"varargs record component is not re-dimensioned",
						"record R(String... s) { void g() { probe(s); } }",
						"String[]"
				),
				Arguments.of(
						"varargs record component in the compact constructor",
						"record R(String... s) { R { probe(s); } }",
						"String[]"
				),
				Arguments.of(
						"primitive varargs record component", "record R(char... s) { void g() { probe(s); } }", "char[]"
				),
				Arguments.of(
						"varargs record component of a primitive array type",
						"record R(char[]... s) { void g() { probe(s); } }",
						"char[][]"
				),
				Arguments.of(
						"var copy of a varargs parameter",
						"void m(String... parts) { final var s = parts; probe(s); }",
						"String[]"
				),
				Arguments.of(
						"var copy of a varargs record component",
						"record R(String... parts) { void g() { final var s = parts; probe(s); } }",
						"String[]"
				)
		);
	}

	private static Stream<Arguments> sameFileFieldDeclaratorProvider() {
		final var outer =
				"class T {\n\tString text;\n\n\tstatic class Holder {\n\t\tString text;\n\t}\n\n\tvoid m() {\n\t}\n}";
		return Stream.of(
				Arguments.of("enclosing body", outer, null, "text", "VARIABLE_DEF@2"),
				Arguments.of("named class", outer, "Holder", "text", "VARIABLE_DEF@5"),
				Arguments.of("qualified class", outer, "T.Holder", "text", "VARIABLE_DEF@5"),
				Arguments.of("class the file does not declare", outer, "Missing", "text", null),
				Arguments.of("field the class does not declare", outer, "Holder", "other", null),
				Arguments.of(
						"record component",
						"record R(\n\t\tString text\n) {\n\tvoid m() {\n\t}\n}",
						null,
						"text",
						"RECORD_COMPONENT_DEF@2"
				),
				Arguments.of(
						"named record",
						"class T {\n\trecord R(\n\t\t\tString text\n\t) {\n\t}\n\n\tvoid m() {\n\t}\n}",
						"R",
						"text",
						"RECORD_COMPONENT_DEF@3"
				),
				Arguments.of(
						"field inherited from a same-file supertype",
						"class T {\n\tstatic class Base {\n\t\tString text;\n\t}\n\n\tstatic class Sub extends Base {\n\t\tvoid m() {\n\t\t}\n\t}\n}",
						null,
						"text",
						"VARIABLE_DEF@3"
				)
		);
	}

	private static Stream<Arguments> scopeStartProvider() {
		return Stream.of(
				Arguments.of(
						"local declared after the use",
						"char[] items; void m() { probe(items); String items = null; }",
						"char[]"
				),
				Arguments.of(
						"local declared before the use",
						"char[] items; void m() { String items = null; probe(items); }",
						"String"
				),
				Arguments.of(
						"local declared on a later line",
						"char[] items; void m() { probe(items);\nString items = null; }",
						"char[]"
				),
				Arguments.of(
						"declaration split across lines",
						"char[] items; void m() { probe(items);\nString\nitems = null; }",
						"char[]"
				),
				Arguments.of(
						"use inside the declarator's own initializer",
						"char[] items; void m() { Object items = probe(items); }",
						"Object"
				),
				Arguments.of(
						"nested block before the outer local",
						"char[] items; void m() { { probe(items); } String items = null; }",
						"char[]"
				),
				Arguments.of(
						"nested block after the outer local",
						"char[] items; void m() { String items = null; { probe(items); } }",
						"String"
				),
				Arguments.of(
						"later name in a multi-declarator",
						"char[] items; void m() { Object a = probe(items), items = null; }",
						"char[]"
				),
				Arguments.of(
						"earlier name in a multi-declarator",
						"char[] items; void m() { Object items = null, b = probe(items); }",
						"Object"
				),
				Arguments.of(
						"later name in a for-init",
						"char[] items; void m() { for (Object a = probe(items), items = null; a == null; ) z(); }",
						"char[]"
				),
				Arguments.of(
						"for-init binding the loop body",
						"char[] items; void m() { for (String items = null; items == null; ) probe(items); }",
						"String"
				),
				Arguments.of(
						"for-each binding the loop body",
						"char[] items; void m(String[] xs) { for (String items : xs) probe(items); }",
						"String"
				),
				Arguments.of(
						"for-each iterable before its own variable",
						"char[][] items; void m() { for (char[] items : (char[][]) probe(items)) z(); }",
						"char[][]"
				),
				Arguments.of(
						"for-each iterable lambda before its own variable",
						"char[][] items; void m() { for (char[] items : supply(() -> probe(items))) z(); }",
						"char[][]"
				),
				Arguments.of(
						"inner for-each iterable reading the outer variable",
						"void m(char[][][] xs) { for (char[][] items : xs) for (char[] row : (char[][]) probe(items)) z(); }",
						"char[][]"
				),
				Arguments.of(
						"annotated local declared after the use",
						"char[] items; void m() { probe(items); @Deprecated String items = null; }",
						"char[]"
				),
				Arguments.of(
						"C-style array local declared after the use",
						"char[] items; void m() { probe(items); String items[] = null; }",
						"char[]"
				),
				Arguments.of(
						"local class body reading the field",
						"char[] items; void m() { class L { void h() { probe(items); } } String items = null; }",
						"char[]"
				),
				Arguments.of(
						"local read from a lambda below it",
						"void m() { String items = null; Runnable r = () -> probe(items); }",
						"String"
				),
				Arguments.of("field used above its declaration", "void m() { probe(items); } char[] items;", "char[]"),
				Arguments.of(
						"field used from an inner class above its declaration",
						"class Inner { void h() { probe(items); } } char[] items;",
						"char[]"
				),
				Arguments.of(
						"field used from an anonymous body above its declaration",
						"Object g() { return new Object() { void h() { probe(items); } }; } char[] items;",
						"char[]"
				),
				Arguments.of("parameter binding the whole body", "void m(char[] items) { probe(items); }", "char[]"),
				Arguments.of(
						"parameter after a receiver parameter", "void m(T this, char[] items) { probe(items); }", "char[]"
				),
				Arguments.of(
						"catch parameter binding the whole block",
						"void m() { try { z(); } catch (RuntimeException items) { probe(items); } }",
						"RuntimeException"
				),
				Arguments.of(
						"lambda parameter binding the whole body",
						"void m(java.util.List<char[]> l) { l.forEach((char[] items) -> probe(items)); }",
						"char[]"
				),
				Arguments.of(
						"resource binding the whole try block",
						"void m() throws Exception { try (java.io.InputStream items = null) { probe(items); } }",
						"java.io.InputStream"
				),
				Arguments.of(
						"later resource in an earlier one's initializer",
						"char[] items; void m() throws Exception { try (java.io.InputStream a = (java.io.InputStream) probe(items); java.io.InputStream items = null) { z(); } }",
						"char[]"
				),
				Arguments.of(
						"last resource in the middle one's initializer",
						"char[] items; void m() throws Exception { try (java.io.InputStream a = null; java.io.InputStream b = (java.io.InputStream) probe(items); java.io.InputStream items = null) { z(); } }",
						"char[]"
				),
				Arguments.of(
						"earlier resource in a later one's initializer",
						"char[] items; void m() throws Exception { try (java.io.InputStream items = null; java.io.InputStream b = (java.io.InputStream) probe(items)) { z(); } }",
						"java.io.InputStream"
				),
				Arguments.of(
						"try-with-resources naming an existing variable",
						"char[] items; void m() throws Exception { try (items) { probe(items); } }",
						"char[]"
				),
				Arguments.of(
						"nothing above the later local binds the name",
						"void m() { probe(items); String items = null; }",
						null
				)
		);
	}

	@Nullable
	private static String siteOf(@Nullable DetailAST site) {
		return site == null ? null : TokenUtil.getTokenName(site.getType()) + '@' + site.getLineNo();
	}

	private static Stream<Arguments> staticImportedEnumConstantProvider() {
		final var bindings = "com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings";
		final var classNamedConstant = "com.etk2000.checkstyle.testhelpers.ClasspathClassNamedConstantEnum";
		final var enumE = "enum E { a, B; int get(int i) { return i; } }";
		final var genericInnerMembers = "com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers";
		final var jdkNamedMembers = "com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers";
		final var privateCollectorsField = "com.etk2000.checkstyle.testhelpers.ClasspathPrivateCollectorsField";
		final var scopeMiddle = "com.etk2000.checkstyle.testhelpers.ClasspathScopeMiddle";
		final var typeNamedFields = "com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields";
		return Stream.of(
				Arguments.of(
						"single import, lowercase",
						"package p; import static p.T.E.a; class T { " + enumE + " int f() { return a.get(0); } }",
						"T.E"
				),
				Arguments.of(
						"single import, uppercase",
						"package p; import static p.T.E.B; class T { " + enumE + " int f() { return B.get(0); } }",
						"T.E"
				),
				Arguments.of(
						"on-demand import",
						"package p; import static p.T.E.*; class T { " + enumE + " int f() { return a.get(0); } }",
						"T.E"
				),
				Arguments.of(
						"enum of another top-level class",
						"package p; import static p.O.E.a; class O { " + enumE
								+ " } class T { int f() { return a.get(0); } }",
						"O.E"
				),
				Arguments.of(
						"unreadable supertype is not read",
						"package p; import static p.T.E.a; class T extends com.nonexistent.Base { " + enumE
								+ " int f() { return a.get(0); } }",
						"T.E"
				),
				Arguments.of(
						"single import of a non-enum shadows the on-demand one",
						"package p; import static p.T.F.a; import static p.T.E.*; class T { " + enumE
								+ " static class F { static java.util.List<String> a; } Object f() { return a.get(0); } }",
						null
				),
				Arguments.of(
						"local shadows the import",
						"package p; import static p.T.E.a; class T { " + enumE
								+ " int f() { String a = \"\"; return a.length(); } }",
						"String"
				),
				Arguments.of(
						"field shadows the import",
						"package p; import static p.T.E.a; class T { " + enumE
								+ " String a; int f() { return a.length(); } }",
						"String"
				),
				Arguments.of(
						"naked lambda parameter shadows the import",
						"package p; import static p.T.E.a; class T { " + enumE
								+ " java.util.function.ToIntFunction<String> f = a -> a.length(); }",
						null
				),
				Arguments.of(
						"classpath enum constant",
						"package p; import static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain; class T { int f() { return plain.indexOf(\"x\"); } }",
						"com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum"
				),
				Arguments.of(
						"classpath on-demand import",
						"package p; import static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.*; class T { int f() { return plain.indexOf(\"x\"); } }",
						"com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum"
				),
				Arguments.of(
						"nested classpath enum gives its binary name",
						"package p; import static java.lang.Thread.State.NEW; class T { int f() { return NEW.ordinal(); } }",
						"java.lang.Thread$State"
				),
				Arguments.of(
						"classpath static field that is not an enum constant",
						"package p; import static java.lang.System.out; class T { void f() { out.println(); } }",
						null
				),
				Arguments.of(
						"classpath class that does not load",
						"package p; import static com.nonexistent.E.a; class T { Object f() { return a.get(0); } }",
						null
				),
				Arguments.of(
						"later on-demand owner declares the constant",
						"package p; import static java.lang.Math.*; import static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.*; "
								+ "class T { int f() { return plain.indexOf(\"x\"); } }",
						"com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum"
				),
				Arguments.of(
						"class-named constant beside an outside supertype",
						"package p; import static " + classNamedConstant + ".String; "
								+ "class T implements Cloneable { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"class-named constant without an outside supertype",
						"package p; import static " + classNamedConstant + ".String; "
								+ "class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						classNamedConstant
				),
				Arguments.of(
						"class-named receiver beside an outside supertype without a static import",
						"package p; class T implements Cloneable { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						"String"
				),
				Arguments.of(
						"on-demand owner of the class-named constant beside an outside supertype",
						"package p; import static " + classNamedConstant + ".*; "
								+ "class T implements Cloneable { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"on-demand owner without the constant beside an outside supertype",
						"package p; import static java.lang.Math.*; "
								+ "class T implements Cloneable { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						"String"
				),
				Arguments.of(
						"class-named single import whose owner does not load",
						"package p; import static com.nonexistent.E.String; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"class-named on-demand import whose owner does not load",
						"package p; import static com.nonexistent.E.*; class T implements Cloneable { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						"String"
				),
				Arguments.of(
						"single import of a method only",
						"package p; import static " + bindings
								+ ".Paths; import java.nio.file.Paths; class T { Object f() { return Paths.get(\"a\"); } }",
						"Paths"
				),
				Arguments.of(
						"single import of a private field and a public method",
						"package p; import static " + typeNamedFields
								+ ".Collectors; import java.util.stream.Collectors; class T { Object f() { return Collectors.toList(); } }",
						"Collectors"
				),
				Arguments.of(
						"single import of a field named otherwise",
						"package p; import static " + typeNamedFields
								+ ".Arrays; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						"String"
				),
				Arguments.of(
						"single import of a field of a same-file class",
						"package p; import static p.T.H.String; class T { static class H { static final Object String = null; } Object f() { return String.toString(); } }",
						null
				),
				Arguments.of(
						"on-demand import of a class whose field of the name is private",
						"package p; import static " + privateCollectorsField + ".*; import java.util.stream.Collectors; "
								+ "class T { Object f() { return Collectors.toList(); } }",
						"Collectors"
				),
				Arguments.of(
						"single-type import beats an on-demand static member type",
						"package p; import static " + jdkNamedMembers
								+ ".ObjectsHolder.*; import java.util.Objects; class T { boolean f(Object o) { return Objects.isNull(o); } }",
						"Objects"
				),
				Arguments.of(
						"single import of a classpath field named like the type",
						"package p; import static " + typeNamedFields
								+ ".String; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"single import of an inherited classpath field",
						"package p; import static " + scopeMiddle
								+ ".Boolean; class T { Object f() { return Boolean.toString(); } }",
						null
				),
				Arguments.of(
						"single import of a classpath static member type",
						"package p; import static " + jdkNamedMembers
								+ ".StringHolder.String; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"on-demand import of a classpath class with a field named like the type",
						"package p; import static " + typeNamedFields
								+ ".*; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"single import of a binding field after one of a private field",
						"package p; import static " + typeNamedFields + ".Collectors; import static " + bindings
								+ ".Collectors; class T { Object f() { return Collectors.toString(); } }",
						null
				),
				Arguments.of(
						"single import of a binding field before one of a private field",
						"package p; import static " + bindings + ".Collectors; import static " + typeNamedFields
								+ ".Collectors; class T { Object f() { return Collectors.toString(); } }",
						null
				),
				Arguments.of(
						"on-demand import of a classpath class inheriting the field",
						"package p; import static " + scopeMiddle
								+ ".*; class T { Object f() { return Boolean.toString(); } }",
						null
				),
				Arguments.of(
						"single import of a method only leaves an on-demand field in scope",
						"package p; import static " + typeNamedFields + ".Collectors; import static " + bindings + ".*; import java.util.stream.Collectors; "
								+ "class T { Object f() { return Collectors.toString(); } }",
						null
				),
				Arguments.of(
						"on-demand owner with the field after one whose field of the name is private",
						"package p; import static " + privateCollectorsField + ".*; import static " + typeNamedFields + ".*; "
								+ "class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"on-demand import does not bring in an instance field",
						"package p; import static " + genericInnerMembers
								+ ".ArraysInner.*; import java.util.Arrays; class T { Object f() { return Arrays.asList(\"a\"); } }",
						"Arrays"
				),
				Arguments.of(
						"on-demand owner with the field before one without a field of the name",
						"package p; import static " + typeNamedFields + ".*; import static " + privateCollectorsField + ".*; "
								+ "class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }",
						null
				),
				Arguments.of(
						"on-demand import of a classpath static member type",
						"package p; import static " + jdkNamedMembers
								+ ".ObjectsHolder.*; class T { boolean f(Object o) { return Objects.isNull(o); } }",
						null
				)
		);
	}

	@Nonnull
	private static String typeAndDeclarator(@Nonnull DetailAST from, @Nonnull String name) {
		return AstResolve.resolveVariableType(from, name) + ' '
				+ nameAndLine(AstResolve.variableDeclarator(from, name));
	}

	@Nullable
	private static String typeAtProbe(@Nonnull String classBody, @Nonnull String varName) throws Exception {
		return AstResolve.resolveVariableType(probeArgument(probingClass(classBody)), varName);
	}

	@Nullable
	private static String typeOfProbeArgument(@Nonnull String classBody) throws Exception {
		final var root = parseSource(
				"import java.util.ArrayList; import java.util.List; import java.util.Map;\n"
						+ "class T { static boolean probe(Object o) { return true; } static boolean z() { return true; } " + classBody + " }"
		);
		return AstResolve.expressionTypeName(
				probeArgument(root),
				null,
				Set.of("java.util.ArrayList", "java.util.List", "java.util.Map")
		);
	}

	private static int typeParameterCountOf(@Nonnull DetailAST scope, @Nonnull String className) {
		return AstQuery.typeParameterCount(
				requireNonNull(AstResolve.sameFileClassDef(scope, className), "no such type: " + className)
		);
	}

	private static Stream<Arguments> varAliasProvider() {
		return Stream.of(
				Arguments.of(
						"enum constant", "enum E { LIGHT; void m() { final var copy = LIGHT; probe(copy); } }", "E"
				),
				Arguments.of(
						"parameter",
						"void m(java.util.List<String> names) { final var copy = names; probe(copy); }",
						"java.util.List"
				),
				Arguments.of(
						"chain of copies",
						"void m(java.util.List<String> names) { var a = names; final var copy = a; probe(copy); }",
						"java.util.List"
				),
				Arguments.of(
						"varargs parameter keeps its array",
						"void m(String... parts) { final var copy = parts; probe(copy); }",
						"String[]"
				),
				Arguments.of(
						"primitive varargs parameter",
						"void m(char... cs) { final var copy = cs; probe(copy); }",
						"char[]"
				),
				Arguments.of(
						"C-style array parameter",
						"void m(String parts[]) { final var copy = parts; probe(copy); }",
						"String[]"
				),
				Arguments.of(
						"name read where the initializer is, not where the copy is read",
						"char[] items; void m() { final var copy = items; String items = null; probe(copy); }",
						"char[]"
				),
				Arguments.of(
						"resource copy",
						"void m(java.io.InputStream in) throws Exception { try (var copy = in) { probe(copy); } }",
						"java.io.InputStream"
				),
				Arguments.of("primitive", "void m(int n) { final var copy = n; probe(copy); }", null),
				Arguments.of(
						"naked lambda parameter",
						"void m(java.util.List<String> l) { l.forEach(s -> { final var copy = s; probe(copy); }); }",
						null
				),
				Arguments.of(
						"instanceof pattern",
						"void m(Object o) { if (o instanceof String s) { final var copy = s; probe(copy); } }",
						"String"
				),
				Arguments.of(
						"copy in an anonymous class body of a pattern beside a field",
						"char[] s; void m(Object o) { if (o instanceof String s) new Object() { void g() { final var copy = s; probe(copy); } }; }",
						null
				),
				Arguments.of(
						"copy of a pattern after an early return",
						"char[] s; void m(Object o) { if (!(o instanceof String s)) return; final var copy = s; probe(copy); }",
						"String"
				),
				Arguments.of(
						"for-each var is not a copy",
						"void m(String[] parts) { for (var copy : parts) probe(copy); }",
						null
				),
				Arguments.of(
						"a declarator reading itself, which javac rejects, answers nothing",
						"void m() { var copy = copy; probe(copy); }",
						null
				)
		);
	}

	private static Stream<Arguments> variableTypeSiteProvider() {
		return Stream.of(
				Arguments.of("typed parameter", "\tvoid m(String text) {\n\t\tprobe(text);\n\t}", "PARAMETER_DEF@5"),
				Arguments.of(
						"var copy",
						"\tvoid m(String text) {\n\t\tfinal var copy = text;\n\t\tprobe(copy);\n\t}",
						"PARAMETER_DEF@5"
				),
				Arguments.of(
						"chain of copies",
						"\tvoid m(String text) {\n\t\tfinal var first = text;\n\t\tfinal var copy = first;\n\t\tprobe(copy);\n\t}",
						"PARAMETER_DEF@5"
				),
				Arguments.of(
						"copy of a primitive varargs parameter",
						"\tvoid m(char... cs) {\n\t\tfinal var copy = cs;\n\t\tprobe(copy);\n\t}",
						"PARAMETER_DEF@5"
				),
				Arguments.of(
						"name read where the initializer is, not where the copy is read",
						"\tchar[] items;\n\n\tvoid m() {\n\t\tfinal var copy = items;\n\t\tString items = null;\n\t\tprobe(copy);\n\t}",
						"VARIABLE_DEF@5"
				),
				Arguments.of(
						"resource copy",
						"\tvoid m(java.io.InputStream in) throws Exception {\n\t\ttry (var copy = in) {\n\t\t\tprobe(copy);\n\t\t}\n\t}",
						"PARAMETER_DEF@5"
				),
				Arguments.of(
						"copy of a pattern",
						"\tvoid m(Object value) {\n\t\tif (value instanceof String text) {\n\t\t\tfinal var copy = text;\n\t\t\tprobe(copy);\n\t\t}\n\t}",
						"PATTERN_VARIABLE_DEF@6"
				),
				Arguments.of(
						"copy of a naked lambda parameter",
						"\tvoid m(java.util.List<String> items) {\n\t\titems.forEach(item -> {\n\t\t\tfinal var copy = item;\n\t\t\tprobe(copy);\n\t\t});\n\t}",
						null
				),
				Arguments.of(
						"copy in an anonymous class body of a pattern beside a field",
						"\tString text;\n\n\tvoid m(Object value) {\n\t\tif (value instanceof String text)\n\t\t\tnew Object() {\n\t\t\t\tvoid g() {\n\t\t\t\t\tfinal var copy = text;\n\t\t\t\t\tprobe(copy);\n\t\t\t\t}\n\t\t\t};\n\t}",
						null
				),
				Arguments.of(
						"direct read of a pattern beside a field",
						"\tString[] text;\n\n\tvoid m(Object value) {\n\t\tif (value instanceof String text)\n\t\t\tprobe(text);\n\t}",
						"PATTERN_VARIABLE_DEF@8"
				),
				Arguments.of(
						"direct read across a class body of a pattern beside a field",
						"\tString[] text;\n\n\tvoid m(Object value) {\n\t\tif (value instanceof String text)\n\t\t\tnew Object() {\n\t\t\t\tvoid g() {\n\t\t\t\t\tprobe(text);\n\t\t\t\t}\n\t\t\t};\n\t}",
						null
				),
				Arguments.of(
						"for-each var is not a copy",
						"\tvoid m(String[] parts) {\n\t\tfor (var copy : parts)\n\t\t\tprobe(copy);\n\t}",
						"VARIABLE_DEF@6"
				),
				Arguments.of("field inherited from outside the file", "\tvoid m() {\n\t\tprobe(plain);\n\t}", null),
				Arguments.of(
						"copy of a field inherited from outside the file",
						"\tvoid m() {\n\t\tfinal var copy = plain;\n\t\tprobe(copy);\n\t}",
						null
				),
				Arguments.of(
						"a declarator reading itself, which javac rejects, answers nothing",
						"\tvoid m() {\n\t\tvar copy = copy;\n\t\tprobe(copy);\n\t}",
						null
				)
		);
	}

	@MethodSource("expressionTypeNameProvider")
	@ParameterizedTest(name = "{0}")
	public void testExpressionTypeName(
			@Nonnull String description,
			@Nonnull String classBody,
			@Nullable String expected
	) throws Exception {
		assertEquals(expected, typeOfProbeArgument(classBody));
	}

	@Test
	public void testExpressionTypeNameFieldShapes() throws Exception {
		assertEquals("List", typeOfProbeArgument("List<String> f; void m() { probe(f); }"));
		assertEquals("List", typeOfProbeArgument("List<String> f; void m() { probe(this.f); }"));
		assertEquals("String[]", typeOfProbeArgument("static String[] A; void m() { probe(T.A); }"));
		assertNull(typeOfProbeArgument("void m(String s) { probe(s.CASE_INSENSITIVE_ORDER); }"));
	}

	@Test
	public void testExpressionTypeNameSameFileTypesAreRefused() throws Exception {
		assertNull(
				typeOfProbeArgument("enum E { A } void m() { probe(E.values()); }"),
				"a same-file enum's values() names a type the classpath cannot confirm"
		);
		assertEquals(
				"Bag",
				typeOfProbeArgument("static class Bag {} void m(Bag b) { probe(b); }"),
				"the name still resolves; refusing it is the caller's job"
		);
	}

	@Test
	public void testFieldOfANamedTypeReadsTheNearestDeclaration() throws Exception {
		final var body = "static class Box { static char[] items; }\n"
				+ "static class A { static class Box { static String items; } void m() { probe(Box.items); } }\n"
				+ "void m() { probe(Box.items); }";
		for (var reversed : List.of(false, true)) {
			assertEquals(
					List.of("String", "char[]"),
					atEachProbe(
							probingClass(body),
							reversed,
							(from, name) -> String.valueOf(AstResolve.expressionTypeName(from, null, Set.of()))
					)
			);
		}
	}

	@Test
	public void testGetReceiverTypeNameBareCall() throws Exception {
		final var ast = parseSource("class T { void foo() {} void f() { foo(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameChainedCall() throws Exception {
		final var ast = parseSource("class T { String foo() { return \"\"; } void f() { foo().trim(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameFieldReceiver() throws Exception {
		final var ast = parseSource("class T { String str = \"hello\"; void f() { str.length(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("String", AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameFullyQualifiedStatic() throws Exception {
		final var ast = parseSource("class T { void f() { java.lang.Math.max(1, 2); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameLocalVariable() throws Exception {
		final var ast = parseSource("class T { void f() { String str = \"hello\"; str.length(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("String", AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameNewExpressionReceiver() throws Exception {
		final var ast = parseSource("class T { void f() { new String(\"x\").trim(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@MethodSource("obscuringReceiverProvider")
	@ParameterizedTest(name = "{0}")
	public void testGetReceiverTypeNameObscuredByBinder(
			@Nonnull String description,
			@Nonnull String source,
			@Nonnull String methodName,
			@Nullable String expected
	) throws Exception {
		assertEquals(expected, receiverTypeIn(source, methodName));
	}

	@Test
	public void testGetReceiverTypeNameStaticCall() throws Exception {
		final var ast = parseSource("class T { void f() { String.valueOf(0); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("String", AstResolve.getReceiverTypeName(methodCall));
	}

	@MethodSource("staticImportedEnumConstantProvider")
	@ParameterizedTest(name = "{0}")
	public void testGetReceiverTypeNameStaticImportedEnumConstant(
			@Nonnull String description,
			@Nonnull String source,
			@Nullable String expected
	) throws Exception {
		assertEquals(expected, AstResolve.getReceiverTypeName(findFirst(parseSource(source), TokenTypes.METHOD_CALL)));
	}

	@Test
	public void testGetReceiverTypeNameStaticImportScopeIsPerFile() throws Exception {
		final var binding = findFirst(
				parseSource(
						"package p; import static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.String; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }"
				),
				TokenTypes.METHOD_CALL
		);
		final var plain = findFirst(
				parseSource(
						"package p; class T { Object f() { return String.format(\"%s\", new Object[] {\"x\"}); } }"
				),
				TokenTypes.METHOD_CALL
		);
		assertNull(AstResolve.getReceiverTypeName(binding));
		assertEquals("String", AstResolve.getReceiverTypeName(plain));
		assertNull(AstResolve.getReceiverTypeName(binding));
	}

	@Test
	public void testGetReceiverTypeNameSuperCall() throws Exception {
		final var ast = parseSource("class T { void f() { super.toString(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameThisCall() throws Exception {
		final var ast = parseSource("class T { void foo() {} void f() { this.foo(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameThisQualifiedIgnoresShadowingLocal() throws Exception {
		assertEquals(
				"char[]",
				receiverTypeIn(
						"class T { char[] items; void m() { String items = null; this.items.toString(); } }", "toString"
				)
		);
	}

	@Test
	public void testGetReceiverTypeNameUnknownVariable() throws Exception {
		final var ast = parseSource("class T { void f() { unknown.foo(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameUppercaseVariable() throws Exception {
		final var ast = parseSource("class T { void f() { Object Foo = new Object(); Foo.toString(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("Object", AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameVariable() throws Exception {
		final var ast = parseSource("import java.util.List; class T { void f(List list) { list.size(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("List", AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameVarReceiver() throws Exception {
		final var ast = parseSource("class T { void f() { var sb = new StringBuilder(); sb.append(\"x\"); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("StringBuilder", AstResolve.getReceiverTypeName(methodCall));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsBareCall() throws Exception {
		final var ast = parseSource("class T { void foo() {} void f() { foo(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsBareInnerCall() throws Exception {
		final var ast =
				parseSource("class T { Object requireView() { return null; } void f() { requireView().toString(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsChainMethodNotFound() throws Exception {
		final var ast = parseSource("class T { void f() { String str = \"hello\"; str.fakeMethod().other(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsChainResolved() throws Exception {
		final var ast = parseSource("class T { void f() { String str = \"hello\"; var x = str.trim().length(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("java.lang.String", AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsChainUsesImports() throws Exception {
		final var ast = parseSource("class T { void f() { ArrayList list = null; list.stream().count(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals(
				"java.util.stream.Stream",
				AstResolve.getReceiverTypeName(methodCall, null, Set.of("java.util.ArrayList"))
		);
	}

	@Test
	public void testGetReceiverTypeNameWithImportsDeepChain() throws Exception {
		final var ast = parseSource(
				"class T { void f() { String str = \"hello\"; var x = str.trim().substring(0).length(); } }"
		);
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("java.lang.String", AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsDelegatesToSimple() throws Exception {
		final var ast = parseSource("class T { void f() { String.valueOf(0); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("String", AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsNonMethodReceiver() throws Exception {
		final var ast = parseSource("class T { void f(Object[] arr) { arr[0].toString(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsPackageResolution() throws Exception {
		final var ast = parseSource("class T { void f() { ArrayList list = null; list.iterator().next(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertEquals("java.util.Iterator", AstResolve.getReceiverTypeName(methodCall, "java.util", Set.of()));
	}

	@Test
	public void testGetReceiverTypeNameWithImportsUnresolvableType() throws Exception {
		final var ast = parseSource("class T { void f() { Xyz custom = null; custom.method().other(); } }");
		final var methodCall = findFirst(ast, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.getReceiverTypeName(methodCall, null, Set.of()));
	}

	@Test
	public void testInheritedFieldOfASupertypeThatIsNotResolved() throws Exception {
		final var bodies = List.of(
				"static class Base { static class Deep { char[] items; } }\n"
						+ "Object g() { return new Base() { class Use extends Deep { void m() { probe(items); } } }; }",
				"interface Face { class Mid { static class Deep { char[] items; } } }\n"
						+ "static class Holder implements Face { static class Sub extends Mid {\n"
						+ "static class Use extends Deep { void m() { probe(items); } } } }",
				"static class Base { static class Deep { char[] items; } }\nstatic class Sub extends Base {}\n"
						+ "static class Use extends Sub.Deep { void m() { probe(items); } }"
		);
		for (var body : bodies) {
			assertEquals(
					"null none false false none null", allLookups(probeArguments(probingClass(body)).getFirst(), "items")
			);
		}
	}

	@Test
	public void testNakedLambdaParameterHidesAFieldInEveryLookup() throws Exception {
		final var root = probingClass(
				"Class<String> items;\nvoid m(java.util.List<String> l) { l.forEach(items -> probe(items)); }"
		);
		assertEquals("null none true true none null", allLookups(probeArguments(root).getFirst(), "items"));
	}

	/**
	 * A name read in an annotation of a guarded {@code case} pattern sits outside the pattern's
	 * scope, which only the guard and the case body open (JLS 6.3.4), so it reads the {@code int}
	 * field there (javac takes it as the annotation's constant value).
	 */
	@Test
	public void testPatternVariableInScopeAtAnAnnotationOfAGuardedCasePattern() throws Exception {
		final var ast = parseSource(
				"class T { @interface A { int value(); } static final int s = 1; void m(Object o) { switch (o) { case @A(s) String s when s.isEmpty() -> {} default -> {} } } }"
		);
		final var annotationRead = requireNonNull(
				requireNonNull(findFirst(ast, TokenTypes.ANNOTATION)).findFirstToken(TokenTypes.EXPR)
		).getFirstChild();
		final var guardRead = requireNonNull(findFirst(ast, TokenTypes.METHOD_CALL)).getFirstChild().getFirstChild();
		assertNull(AstResolve.patternVariableInScope(requireNonNull(annotationRead), "s"));
		assertEquals(
				TokenTypes.VARIABLE_DEF,
				requireNonNull(AstResolve.variableTypeSite(requireNonNull(annotationRead), "s")).getType()
		);
		assertEquals(
				TokenTypes.PATTERN_VARIABLE_DEF,
				requireNonNull(AstResolve.patternVariableInScope(guardRead, "s")).getType()
		);
	}

	@Test
	public void testPatternVariableInScopeIsIndependentOfReadOrderAndName() throws Exception {
		final var source = "class T { char[] s; char[] t; void m(Object o, Object p) { z(s); z(t); if (!(o instanceof String s)) return; z(s); z(t); "
				+ "if (!(p instanceof String t)) return; z(s); z(t); } static void z(Object o) {} }";
		final var expected = List.of(
				"s: null",
				"t: null",
				"s: PATTERN_VARIABLE_DEF s",
				"t: null",
				"s: PATTERN_VARIABLE_DEF s",
				"t: PATTERN_VARIABLE_DEF t"
		);
		assertEquals(expected, patternsInScopeAtEachRead(source, true));
		assertEquals(expected, patternsInScopeAtEachRead(source, false));
	}

	@MethodSource("patternVariableIsBoundProvider")
	@ParameterizedTest(name = "{0}")
	public void testPatternVariableIsBound(
			@Nonnull String description, @Nonnull String source, boolean expected
	) throws Exception {
		assertEquals(
				expected, AstResolve.patternVariableIsBound(requireNonNull(findProbeCall(parseSource(source))), "s")
		);
	}

	@Test
	public void testPatternVariableIsBoundAtTheRoot() throws Exception {
		assertFalse(
				AstResolve.patternVariableIsBound(
						parseSource(
								"class T { void m(Object o) { if (o instanceof String s) z(s); } static void z(String s) {} }"
						),
						"s"
				)
		);
	}

	@Test
	public void testPatternVariableIsBoundPerFile() throws Exception {
		final var withPattern = parseSource(
				"class T { void m(Object o) { if (o instanceof String s) probe(s); } static void probe(Object o) {} }"
		);
		final var without = parseSource("class T { void m(Object s) { probe(s); } static void probe(Object o) {} }");
		assertTrue(AstResolve.patternVariableIsBound(requireNonNull(findProbeCall(withPattern)), "s"));
		assertFalse(AstResolve.patternVariableIsBound(requireNonNull(findProbeCall(without)), "s"));
		assertTrue(AstResolve.patternVariableIsBound(requireNonNull(findProbeCall(withPattern)), "s"));
	}

	@MethodSource("receiverTypeSiteProvider")
	@ParameterizedTest(name = "{0}")
	public void testReceiverTypeSite(
			@Nonnull String description,
			@Nonnull String source,
			@Nonnull String methodName,
			@Nonnull String expected
	) throws Exception {
		assertEquals(expected, siteOf(AstResolve.receiverTypeSite(callOf(source, methodName))));
	}

	@MethodSource("resolveVariableTypeAnnotationArgumentProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypeAnnotationArgument(
			@Nonnull String description, @Nonnull String source, @Nullable String expected
	) throws Exception {
		final var read = requireNonNull(
				requireNonNull(findFirst(parseSource(source), TokenTypes.ANNOTATION)).findFirstToken(TokenTypes.EXPR)
		).getFirstChild();
		assertEquals(expected, AstResolve.resolveVariableType(requireNonNull(read), "s"));
	}

	@Test
	public void testResolveVariableTypeConstructorParameter() {
		final var objBlock = findFirst(root(), TokenTypes.OBJBLOCK);
		final var ctor = findFirst(objBlock, TokenTypes.CTOR_DEF);
		final var slist = ctor.findFirstToken(TokenTypes.SLIST);
		assertEquals("String", AstResolve.resolveVariableType(slist, "ctorParam"));
	}

	@MethodSource("enumConstantTypeProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypeEnumConstant(
			@Nonnull String location, @Nonnull String classBody, @Nonnull String expected
	) throws Exception {
		assertEquals(expected, typeAtProbe(classBody, "A"));
	}

	@Test
	public void testResolveVariableTypeExplicitDeepQualifiedArray() throws Exception {
		final var ast = parseSource(
				"class T { void f() { java.util.concurrent.atomic.AtomicInteger[] x = null; x.toString(); } }"
		);
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals(
				"java.util.concurrent.atomic.AtomicInteger[]", AstResolve.resolveVariableType(slist.getLastChild(), "x")
		);
	}

	@Test
	public void testResolveVariableTypeExplicitGenericArray() throws Exception {
		final var ast = parseSource("class T { void f() { java.util.List<String>[] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.List[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitGenericMultiDimArray() throws Exception {
		final var ast = parseSource("class T { void f() { java.util.List<String>[][] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.List[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitMultiDimArray() throws Exception {
		final var ast = parseSource("class T { void f() { String[][] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("String[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("primitiveArrayDeclarationProvider")
	@ParameterizedTest
	void testResolveVariableTypeExplicitPrimitiveArrayTypes(@Nonnull String type) throws Exception {
		final var ast = parseSource("class T { void f() { " + type + "[] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals(type + "[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitPrimitiveMultiDimArray() throws Exception {
		final var ast = parseSource("class T { void f() { int[][] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("int[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitQualifiedArray() throws Exception {
		final var ast = parseSource("class T { void f() { java.util.List[] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.List[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitQualifiedMultiDimArray() throws Exception {
		final var ast = parseSource("class T { void f() { java.util.List[][] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.List[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitQualifiedStringArray() throws Exception {
		final var ast = parseSource("class T { void f() { java.lang.String[] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitStringArray() throws Exception {
		final var ast = parseSource("class T { void f() { String[] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeExplicitTripleDimArray() throws Exception {
		final var ast = parseSource("class T { void f() { String[][][] x = null; x.toString(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("String[][][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeField() {
		final var method = findMethod(root(), "emptyBlock");
		assertEquals("java.util.List", AstResolve.resolveVariableType(method, "qualifiedField"));
	}

	@Test
	public void testResolveVariableTypeImplicitLambdaParametersBindWithoutType() throws Exception {
		final var ast = parseSource(
				"class T { String a = \"\"; void f(java.util.Map<String, String> m) { m.forEach((a, b) -> a.length()); } }"
		);
		final var lambda = findFirst(ast, TokenTypes.LAMBDA);
		assertNull(AstResolve.resolveVariableType(lambda.getLastChild(), "a"));
	}

	@Test
	public void testResolveVariableTypeLocalVariable() {
		final var method = findMethod(root(), "castAndResolve");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		final var exprNode = slist.getFirstChild().getNextSibling();
		assertEquals("String", AstResolve.resolveVariableType(exprNode, "s"));
	}

	@Test
	public void testResolveVariableTypeNakedLambdaParameterBindsWithoutType() throws Exception {
		final var ast = parseSource(
				"class T { String item = \"\"; void f(java.util.List<java.nio.file.Path> ps) { ps.forEach(item -> item.toString()); } }"
		);
		final var lambda = findFirst(ast, TokenTypes.LAMBDA);
		assertNull(AstResolve.resolveVariableType(lambda.getLastChild(), "item"));
	}

	@Test
	public void testResolveVariableTypeParameter() {
		final var method = findMethod(root(), "castAndResolve");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("Object", AstResolve.resolveVariableType(slist, "obj"));
	}

	@MethodSource("resolveVariableTypePatternProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypePattern(
			@Nonnull String description, @Nonnull String classBody, @Nullable String expected
	) throws Exception {
		assertEquals(expected, typeAtProbe(classBody, "chars"));
	}

	@Test
	public void testResolveVariableTypePrimitive() {
		final var method = findMethod(root(), "primitiveLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("primitiveExplicitTypeProvider")
	@ParameterizedTest
	void testResolveVariableTypePrimitiveTypes(@Nonnull String declaration) throws Exception {
		final var ast = parseSource("class T { void f() { " + declaration + "; } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeResourceExistingVariableReference() throws Exception {
		final var ast =
				parseSource("class T { java.io.InputStream s; void f() throws Exception { try (s) { s.read(); } } }");
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.InputStream", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeResourceInTryBody() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (java.io.ByteArrayInputStream s = null) { s.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.ByteArrayInputStream", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeResourceNotVisibleFromCatch() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (java.io.ByteArrayInputStream s = null) { s.read(); } catch (Exception e) { s.length(); } } }"
		);
		final var caught = findFirst(ast, TokenTypes.LITERAL_CATCH).findFirstToken(TokenTypes.SLIST);
		assertEquals("String", AstResolve.resolveVariableType(caught, "s"));
	}

	@Test
	public void testResolveVariableTypeResourceNotVisibleFromFinally() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (java.io.ByteArrayInputStream s = null) { s.read(); } finally { s.length(); } } }"
		);
		final var last = findFirst(ast, TokenTypes.LITERAL_FINALLY).findFirstToken(TokenTypes.SLIST);
		assertEquals("String", AstResolve.resolveVariableType(last, "s"));
	}

	@Test
	public void testResolveVariableTypeResourceSecondInList() throws Exception {
		final var ast = parseSource(
				"class T { void f() throws Exception { try (java.io.ByteArrayInputStream a = null; java.io.CharArrayReader b = null) { a.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.CharArrayReader", AstResolve.resolveVariableType(body, "b"));
	}

	@Test
	public void testResolveVariableTypeResourceVisibleFromLaterResource() throws Exception {
		final var ast = parseSource(
				"class T { String a = \"\"; void f() throws Exception { try (var a = new java.io.ByteArrayInputStream(new byte[0]); var b = a) { } } }"
		);
		final var second = findFirst(ast, TokenTypes.RESOURCES).getLastChild();
		assertEquals("java.io.ByteArrayInputStream", AstResolve.resolveVariableType(second, "a"));
	}

	@Test
	public void testResolveVariableTypeResourceVisibleFromNestedTryBody() throws Exception {
		final var ast = parseSource(
				"class T { String a = \"\"; void f() throws Exception { try (var a = new java.io.ByteArrayInputStream(new byte[0])) { try (var b = new java.io.CharArrayReader(new char[0])) { a.read(); } } } }"
		);
		final var inner = findFirst(
				findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST), TokenTypes.LITERAL_TRY
		);
		assertEquals(
				"java.io.ByteArrayInputStream",
				AstResolve.resolveVariableType(inner.findFirstToken(TokenTypes.SLIST), "a")
		);
	}

	@MethodSource("scopeStartProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypeScopeStartsAtDeclarator(
			@Nonnull String description,
			@Nonnull String classBody,
			@Nullable String expected
	) throws Exception {
		assertEquals(expected, typeAtProbe(classBody, "items"));
	}

	@Test
	public void testResolveVariableTypeUninitializedPrimitiveBindsWithoutType() throws Exception {
		final var ast = parseSource("class T { String x = \"\"; void f() { int x; x = 1; } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeUnknown() {
		final var method = findMethod(root(), "castAndResolve");
		assertNull(AstResolve.resolveVariableType(method, "nonexistent"));
	}

	@Test
	public void testResolveVariableTypeVar() {
		final var method = findMethod(root(), "varLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("varAliasProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypeVarAliasOfAName(
			@Nonnull String description, @Nonnull String classBody, @Nullable String expected
	) throws Exception {
		assertEquals(expected, typeAtProbe(classBody, "copy"));
	}

	@Test
	public void testResolveVariableTypeVarAnonymousClass() {
		final var method = findMethod(root(), "varAnonymousClassLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("Thread", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("resolveVariableTypeVarargsProvider")
	@ParameterizedTest(name = "{0}")
	public void testResolveVariableTypeVarargs(
			@Nonnull String description, @Nonnull String classBody, @Nonnull String expected
	) throws Exception {
		assertEquals(expected, typeAtProbe(classBody, "s"));
	}

	@Test
	public void testResolveVariableTypeVarCharLiteral() {
		final var method = findMethod(root(), "varCharLiteralLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarForEachBindsWithoutType() throws Exception {
		final var ast = parseSource(
				"class T { String name = \"\"; void f(java.util.List<java.nio.file.Path> ps) { for (var name : ps) name.toString(); } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_FOR).getLastChild();
		assertNull(AstResolve.resolveVariableType(body, "name"));
	}

	@Test
	public void testResolveVariableTypeVarGenericAnonymousClass() {
		final var method = findMethod(root(), "varGenericAnonymousClassLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("ArrayList", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarLambdaParameter() {
		final var method = findMethod(root(), "varLambdaParameterLocal");
		final var methodCall = findFirst(method, TokenTypes.METHOD_CALL);
		assertNull(AstResolve.resolveVariableType(methodCall, "s"));
	}

	@Test
	public void testResolveVariableTypeVarLocalUninferableBindsWithoutType() throws Exception {
		final var ast = parseSource(
				"class T { String v = \"\"; void f(java.util.List<java.nio.file.Path> ps) { var v = ps.get(0); v.toString(); } }"
		);
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "v"));
	}

	@Test
	public void testResolveVariableTypeVarMethodCallDottedReceiver() {
		final var method = findMethod(root(), "varMethodCallInitDottedReceiver");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarMethodCallInit() {
		final var method = findMethod(root(), "varMethodCallInitLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("Object", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarMethodCallOverloadAmbiguous() {
		final var method = findMethod(root(), "varMethodCallOverloadAmbiguousLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarMethodCallOverloadZeroArg() {
		final var method = findMethod(root(), "varMethodCallOverloadZeroArgLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewArray() {
		final var method = findMethod(root(), "varNewArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewArrayInitializer() {
		final var method = findMethod(root(), "varNewArrayInitializerLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewArrayInitializerRef() {
		final var method = findMethod(root(), "varNewArrayInitializerRefLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewBothAnnotatedArray() {
		final var method = findMethod(root(), "varNewBothAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewConstructorTypeArgs() throws Exception {
		final var ast = parseSource("class T { <U> T(U arg) {} void f() { var x = new <String>T(\"a\"); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("T", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewConstructorTypeArgsBothLevels() throws Exception {
		final var ast = parseSource(
				"import java.util.ArrayList;\nclass T { void f() { var x = new <String>ArrayList<Object>(); } }"
		);
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("ArrayList", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewConstructorTypeArgsQualified() throws Exception {
		final var ast = parseSource("class T { void f() { var x = new <String>java.util.ArrayList<>(); } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.ArrayList", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewDeeplyQualified() {
		final var method = findMethod(root(), "varNewDeeplyQualifiedLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals(
				"java.util.concurrent.atomic.AtomicInteger", AstResolve.resolveVariableType(slist.getLastChild(), "x")
		);
	}

	@Test
	public void testResolveVariableTypeVarNewDimAnnotatedArray() {
		final var method = findMethod(root(), "varNewDimAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewDimAnnotatedMultiDimArray() {
		final var method = findMethod(root(), "varNewDimAnnotatedMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewGeneric() {
		final var method = findMethod(root(), "varNewGenericLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.HashMap", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewMultiDimArray() {
		final var method = findMethod(root(), "varNewMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("primitiveArrayInitializerProvider")
	@ParameterizedTest
	void testResolveVariableTypeVarNewPrimitiveArrayInitializerTypes(
			@Nonnull String type, @Nonnull String expr
	) throws Exception {
		final var ast = parseSource("class T { void f() { var x = " + expr + "; } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals(type + "[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@MethodSource("primitiveArrayProvider")
	@ParameterizedTest
	void testResolveVariableTypeVarNewPrimitiveArrayTypes(@Nonnull String type, @Nonnull String expr) throws Exception {
		final var ast = parseSource("class T { void f() { var x = " + expr + "; } }");
		final var slist = findFirst(ast, TokenTypes.METHOD_DEF).findFirstToken(TokenTypes.SLIST);
		assertEquals(type + "[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveBothAnnotatedArray() {
		final var method = findMethod(root(), "varNewPrimitiveBothAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveDimAnnotatedArray() {
		final var method = findMethod(root(), "varNewPrimitiveDimAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveDimAnnotatedMultiDimArray() {
		final var method = findMethod(root(), "varNewPrimitiveDimAnnotatedMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveMultiDimArray() {
		final var method = findMethod(root(), "varNewPrimitiveMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveMultiDimArrayInitializer() {
		final var method = findMethod(root(), "varNewPrimitiveMultiDimArrayInitializerLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveSizedArray() {
		final var method = findMethod(root(), "varNewPrimitiveSizedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewPrimitiveTypeAnnotatedArray() {
		final var method = findMethod(root(), "varNewPrimitiveTypeAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("int[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualified() {
		final var method = findMethod(root(), "varNewQualifiedLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.Object", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedAnonymousClass() {
		final var method = findMethod(root(), "varNewQualifiedAnonymousClassLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.Thread", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedArray() {
		final var method = findMethod(root(), "varNewQualifiedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedArrayInitializer() {
		final var method = findMethod(root(), "varNewQualifiedArrayInitializerLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedDiamond() {
		final var method = findMethod(root(), "varNewQualifiedDiamondLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.HashMap", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedDimAnnotatedArray() {
		final var method = findMethod(root(), "varNewQualifiedDimAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedDimAnnotatedMultiDimArray() {
		final var method = findMethod(root(), "varNewQualifiedDimAnnotatedMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedGenericAnonymousClass() {
		final var method = findMethod(root(), "varNewQualifiedGenericAnonymousClassLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.ArrayList", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedInnerClass() {
		final var method = findMethod(root(), "varNewQualifiedInnerClassLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.util.AbstractMap.SimpleEntry", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedMultiDimArray() {
		final var method = findMethod(root(), "varNewQualifiedMultiDimArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[][]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewQualifiedTypeAnnotatedArray() {
		final var method = findMethod(root(), "varNewQualifiedTypeAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("java.lang.String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewSimple() {
		final var method = findMethod(root(), "varNewLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("StringBuilder", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNewTypeAnnotatedArray() {
		final var method = findMethod(root(), "varNewTypeAnnotatedArrayLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertEquals("String[]", AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarNullLiteral() {
		final var method = findMethod(root(), "varNullLiteralLocal");
		final var slist = method.findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(slist.getLastChild(), "x"));
	}

	@Test
	public void testResolveVariableTypeVarResourceBindsWithoutType() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (var s = java.nio.file.Files.newInputStream(null)) { s.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertNull(AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeVarResourceFinalModifier() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (final var s = new java.io.ByteArrayInputStream(new byte[0])) { s.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.ByteArrayInputStream", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeVarResourceIdentInitializer() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f(AutoCloseable c) throws Exception { try (var s = c) { s.close(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("AutoCloseable", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeVarResourceNewQualified() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; void f() throws Exception { try (var s = new java.io.ByteArrayInputStream(new byte[0])) { s.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.ByteArrayInputStream", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testResolveVariableTypeVarResourceSameFileMethodCall() throws Exception {
		final var ast = parseSource(
				"class T { String s = \"\"; java.io.ByteArrayInputStream mk() { return null; } void f() throws Exception { try (var s = mk()) { s.read(); } } }"
		);
		final var body = findFirst(ast, TokenTypes.LITERAL_TRY).findFirstToken(TokenTypes.SLIST);
		assertEquals("java.io.ByteArrayInputStream", AstResolve.resolveVariableType(body, "s"));
	}

	@Test
	public void testSameFileClassDefAndTypeParameterCount() throws Exception {
		final var source = "class T { static class Box<V> {} enum Kind { A } interface Face"
				+ " { class Deep<Y> {} } record Rec<A, B>() {} static class Holder { static class Mid"
				+ " { static class Leaf<X> {} } static class Plain {} } @interface Ann {}"
				+ " void m() { Object x; } }";
		final var ast = parseSource(source);
		final var scope = requireNonNull(findFirst(ast, TokenTypes.VARIABLE_DEF), "no declaration");

		assertEquals(1, typeParameterCountOf(scope, "Box"));
		assertEquals(0, typeParameterCountOf(scope, "Kind"));
		assertEquals(2, typeParameterCountOf(scope, "Rec"));
		assertEquals(1, typeParameterCountOf(scope, "Face.Deep"));
		assertEquals(0, typeParameterCountOf(scope, "Holder.Plain"));
		assertEquals(1, typeParameterCountOf(scope, "Holder.Mid.Leaf"));

		assertNull(AstResolve.sameFileClassDef(scope, "Absent"));
		assertNull(AstResolve.sameFileClassDef(scope, "Holder.Missing"));
		assertNull(AstResolve.sameFileClassDef(scope, "Holder.Mid.Missing"));
		assertNull(AstResolve.sameFileClassDef(scope, "."));
		assertNull(AstResolve.sameFileClassDef(scope, "Ann"));
		assertSame(AstResolve.sameFileClassDef(scope, "Box"), AstResolve.sameFileClassDef(scope, "Box"));
	}

	@MethodSource("sameFileFieldDeclaratorProvider")
	@ParameterizedTest(name = "{0}")
	public void testSameFileFieldDeclarator(
			@Nonnull String description,
			@Nonnull String source,
			@Nullable String className,
			@Nonnull String fieldName,
			@Nullable String expected
	) throws Exception {
		final var scope = requireNonNull(
				findFirst(requireNonNull(findMethod(requireNonNull(parseSource(source)), "m")), TokenTypes.SLIST)
		);
		assertEquals(expected, siteOf(AstResolve.sameFileFieldDeclarator(scope, className, fieldName)));
	}

	@Test
	public void testVarCopiesReadTheNameWhereTheyAreWritten() throws Exception {
		final var body = "char[] items;\nvoid m() { var a = items;\nString items = null;\nvar b = items; probe(a); probe(b); }";
		final BiFunction<DetailAST, String, String> typeAndSite = (from, name) ->
				AstResolve.resolveVariableType(from, name) + ' ' + nameAndLine(AstResolve.variableTypeSite(from, name));
		for (var reversed : List.of(false, true)) {
			assertEquals(
					List.of("char[] items@2", "String items@4"), atEachProbe(probingClass(body), reversed, typeAndSite)
			);
		}
	}

	@MethodSource("readOrderProvider")
	@ParameterizedTest(name = "{0}")
	public void testVariableBindingIsIndependentOfReadOrder(
			@Nonnull String description, @Nonnull String classBody, @Nonnull List<String> expected
	) throws Exception {
		for (var reversed : List.of(false, true)) {
			final var root = probingClass(classBody);
			assertEquals(expected, atEachProbe(root, reversed, AstResolveTest::typeAndDeclarator));
			for (var read : probeArguments(root))
				assertTrue(AstResolve.variableIsBound(read, requireNonNull(findFirst(read, TokenTypes.IDENT)).getText()));
		}
	}

	@Test
	public void testVariableBindingIsPerFile() throws Exception {
		final var local = probeArguments(probingClass("void m() { String items = null; probe(items); }")).getFirst();
		final var parameter = probeArguments(probingClass("void m(char[] items) { probe(items); }")).getFirst();
		final var unbound = probeArguments(probingClass("void m() { probe(items); }")).getFirst();
		assertEquals("String items@2", typeAndDeclarator(local, "items"));
		assertEquals("char[] items@2", typeAndDeclarator(parameter, "items"));
		assertEquals("null none", typeAndDeclarator(unbound, "items"));
		assertFalse(AstResolve.variableIsBound(unbound, "items"));
		assertEquals("String items@2", typeAndDeclarator(local, "items"));
	}

	@Test
	public void testVariableDeclaratorComesFromTheAskedTree() throws Exception {
		final var body = "void m() { String items = null; probe(items); }";
		final var first = probingClass(body);
		final var second = probingClass(body);
		for (var root : List.of(first, second, first)) {
			assertSame(
					findFirst(root, TokenTypes.VARIABLE_DEF),
					AstResolve.variableDeclarator(probeArguments(root).getFirst(), "items")
			);
		}
	}

	@Test
	public void testVariableDeclaratorFromEachOriginNode() throws Exception {
		final var withLocal = probingClass("char[] items;\nvoid m() { String items = null; }");
		final var local =
				requireNonNull(findFirst(requireNonNull(findMethod(withLocal, "m")), TokenTypes.VARIABLE_DEF));
		final var fromLocal = new ArrayList<String>();
		for (var part = local.getFirstChild(); part != null; part = part.getNextSibling()) {
			fromLocal.add(
					TokenUtil.getTokenName(part.getType()) + ' ' + nameAndLine(AstResolve.variableDeclarator(part, "items"))
			);
		}
		assertEquals(List.of("MODIFIERS items@2", "TYPE items@2", "IDENT items@3", "ASSIGN items@3"), fromLocal);
		assertEquals("items@2", nameAndLine(AstResolve.variableDeclarator(local, "items")));
		assertEquals("items@3", nameAndLine(AstResolve.variableDeclarator(local.getNextSibling(), "items")));
		assertEquals("items@2", nameAndLine(AstResolve.variableDeclarator(local.getParent(), "items")));
		assertEquals("items@3", nameAndLine(AstResolve.variableDeclarator(local.getParent().getLastChild(), "items")));

		final var method = requireNonNull(findMethod(probingClass("char[] items;\nvoid m(String items) { }"), "m"));
		assertEquals("items@2", nameAndLine(AstResolve.variableDeclarator(method, "items")));
		for (var part : List.of(TokenTypes.PARAMETERS, TokenTypes.SLIST)) {
			assertEquals(
					"items@3", nameAndLine(AstResolve.variableDeclarator(method.findFirstToken(part), "items"))
			);
		}
	}

	@Test
	public void testVariableIsBound() throws Exception {
		final var pattern =
				parseSource("class T { void m(Object o) { if (o instanceof String[] arr) { arr.toString(); } } }");
		final var ifNode = requireNonNull(findFirst(pattern, TokenTypes.LITERAL_IF));
		final var governed = requireNonNull(findFirst(requireNonNull(ifNode.getLastChild()), TokenTypes.IDENT));
		assertTrue(AstResolve.variableIsBound(governed, "arr"));
		assertTrue(AstResolve.variableIsDeclaredInScope(governed, "arr"));
		assertEquals("String[]", AstResolve.resolveVariableType(governed, "arr"));

		final var methodBody = requireNonNull(findFirst(pattern, TokenTypes.SLIST));
		assertFalse(AstResolve.variableIsBound(methodBody, "arr"));
		assertFalse(AstResolve.variableIsDeclaredInScope(methodBody, "arr"));

		final var inferred =
				parseSource("class T { void m(String csv) { final var parts = csv.split(\",\"); probe(parts); } }");
		final var inferredScope = requireNonNull(findFirst(inferred, TokenTypes.SLIST));
		DetailAST lastStatement = null;
		for (var child = inferredScope.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.EXPR)
				lastStatement = child;
		}
		final var useSite = requireNonNull(findFirst(requireNonNull(lastStatement), TokenTypes.IDENT));
		assertTrue(AstResolve.variableIsBound(useSite, "parts"));
		assertNull(
				AstResolve.resolveVariableType(useSite, "parts"),
				"a var whose initializer spells no readable type is still bound"
		);
		assertFalse(AstResolve.variableIsBound(useSite, "nosuch"));
	}

	@Test
	public void testVariableIsBoundLocalDeclaredAfterUse() throws Exception {
		final var ast = parseSource(
				"class T { static void probe(Object o) {} void m() { probe(items); String items = null; } }"
		);
		assertFalse(AstResolve.variableIsBound(probeArgument(ast), "items"));
	}

	@Test
	public void testVariableIsBoundThroughAClassBody() throws Exception {
		final var ast = parseSource(
				"class T { static void probe(Object o) {} void m(Object o) { if (o instanceof String s) new Object() { void g() { probe(s); } }; } }"
		);
		final var useSite = probeArgument(ast);
		assertNull(AstResolve.patternVariableInScope(useSite, "s"));
		assertTrue(AstResolve.variableIsBound(useSite, "s"));
		assertTrue(AstResolve.variableIsDeclaredInScope(useSite, "s"));
		assertFalse(AstResolve.variableIsBound(useSite, "t"));
	}

	@Test
	public void testVariableIsDeclaredInScopeOfAnInheritedField() throws Exception {
		final var expectedByBody = Map.of(
				"static class Base { char[] items; }\nstatic class Sub extends Base { void m() { probe(items); } }",
				"char[] items@2 true false items@2 null",
				"String items;\nstatic class Base { char[] items; }\nclass Sub extends Base { void m() { probe(items); } }",
				"char[] items@3 true true items@3 null",
				"static class Base { char[] items; }\nvoid m() { String items = null;\nnew Base() { void g() { probe(items); } }; }",
				"char[] items@2 true true items@2 null",
				"enum E { A { void f() { probe(items); } };\nchar[] items; void f() {} }",
				"char[] items@3 true true items@3 null"
		);
		for (var entry : expectedByBody.entrySet()) {
			final var expected = entry.getValue();
			final var declared = expected.contains("true true");
			final var read = probeArguments(probingClass(entry.getKey())).getFirst();
			assertEquals(declared, AstResolve.variableIsDeclaredInScope(read, "items"));
			assertEquals(expected, allLookups(read, "items"));
			assertEquals(declared, AstResolve.variableIsDeclaredInScope(read, "items"));
		}
	}

	@Test
	public void testVariableLookupsAtADetachedNode() throws Exception {
		final var reads = probeArguments(
				probingClass("char[] items;\nvoid m() { probe(items); String items = null; probe(items); }")
		);
		final var detached = new DetailAstImpl();
		detached.initialize(TokenTypes.IDENT, "items");
		assertEquals("char[] items@2", typeAndDeclarator(reads.getFirst(), "items"));
		assertEquals("null none false false none null", allLookups(detached, "items"));
		assertEquals("String items@3", typeAndDeclarator(reads.getLast(), "items"));
	}

	@Test
	public void testVariableLookupsAtTheRoot() throws Exception {
		final var root = probingClass("String items;");
		assertEquals("null none false false none null", allLookups(root, "items"));
		assertEquals("null none false false none null", allLookups(root.getFirstChild(), "items"));
	}

	@Test
	public void testVariableTypeArgumentName() throws Exception {
		final var root = requireNonNull(parseSource(
				"import java.util.List; import java.util.Map;\n"
						+ "class T { void m(Map<String, List<String>> src) { src.size(); } }"
		));
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));

		assertEquals("String", AstResolve.variableTypeArgumentName(call, "src", 0));
		assertEquals("List", AstResolve.variableTypeArgumentName(call, "src", 1));
		assertNull(AstResolve.variableTypeArgumentName(call, "src", 2));
		assertNull(AstResolve.variableTypeArgumentName(call, "nosuch", 0));
	}

	@Test
	public void testVariableTypeArgumentNameInSiblingBlocks() throws Exception {
		final var body =
				"void m() { { Class<String> items = null; probe(items); }\n{ Class<Integer> items = null; probe(items); } }";
		for (var reversed : List.of(false, true)) {
			assertEquals(
					List.of("String", "Integer"),
					atEachProbe(
							probingClass(body), reversed, (from, name) -> AstResolve.variableTypeArgumentName(from, name, 0)
					)
			);
		}
	}

	@Test
	public void testVariableTypeArgumentNameWithoutArguments() throws Exception {
		final var root = requireNonNull(parseSource(
				"import java.util.Map;\nclass T { void m(Map src) { src.size(); } }"
		));
		final var call = requireNonNull(findFirst(root, TokenTypes.METHOD_CALL));

		assertNull(AstResolve.variableTypeArgumentName(call, "src", 0));
	}

	@MethodSource("variableTypeSiteProvider")
	@ParameterizedTest(name = "{0}")
	public void testVariableTypeSite(
			@Nonnull String description, @Nonnull String body, @Nullable String expected
	) throws Exception {
		final var root = requireNonNull(parseSource(
				"class T extends com.etk2000.checkstyle.testhelpers.ClasspathPlainField {\n\tstatic void probe(Object o) {\n\t}\n\n" + body + "\n}"
		));
		final var argument = probeArgument(root);
		final var use = argument.getType() == TokenTypes.EXPR ? requireNonNull(argument.getFirstChild()) : argument;
		assertEquals(expected, siteOf(AstResolve.variableTypeSite(use, use.getText())));
	}
}