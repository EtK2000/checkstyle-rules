package com.etk2000.checkstyle.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.FutureTask;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ResourceLock(Instrumented.LOCK)
public class WorkCounterTest {
	/** What a call did: its result or exception, and its first argument after it, which it may have changed. */
	private record Outcome(@Nullable Object result, @Nullable Throwable thrown, @Nullable Object receiver) {}

	private static final Pattern LETTER_C = Pattern.compile("[c]"), LETTER_Z = Pattern.compile("[z]");
	@Nonnull
	private static final Instrumented CHARGED, CODE, UNCHARGED;

	static {
		try {
			CHARGED = Instrumented.of(ChargedCalls.class);
			CODE = Instrumented.of(CountedCode.class);
			UNCHARGED = Instrumented.of(UnchargedCalls.class);
		}
		catch (ClassNotFoundException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	@CheckReturnValue
	@Nonnull
	private static Object[] args(@Nonnull Object... arguments) {
		return arguments;
	}

	@CheckReturnValue
	@Nonnull
	private static Arguments charged(@Nonnull String method, long charge, @Nonnull Supplier<Object[]> arguments) {
		return Arguments.of(method, charge, arguments);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> chargedCallProvider() {
		final var body = ClassBody.ofFields(2);
		final var leaf = body.getFirstChild();
		return Stream.of(
				charged("contains", 2, () -> args("abcabc", "ca")),
				charged("contains", 6, () -> args("abcabc", "zz")),
				charged("contains", 0, () -> args("abcabc", "")),
				charged("contains", 2, () -> args("abcabc", new StringBuilder("ca"))),
				charged("contains", 0, () -> args("abcabc", null)),
				charged("contains", 0, () -> args(null, "a")),
				charged("indexOfChar", 2, () -> args("abcabc", (int) 'c')),
				charged("indexOfChar", 0, () -> args("abcabc", (int) 'a')),
				charged("indexOfChar", 6, () -> args("abcabc", (int) 'z')),
				charged("indexOfChar", 0, () -> args("", (int) 'a')),
				charged("indexOfCharFrom", 2, () -> args("abcabc", (int) 'a', 1)),
				charged("indexOfCharFrom", 5, () -> args("abcabc", (int) 'z', 1)),
				charged("indexOfCharFrom", 0, () -> args("abcabc", (int) 'a', -5)),
				charged("indexOfCharFrom", 0, () -> args("abcabc", (int) 'a', 10)),
				charged("indexOfText", 2, () -> args("abcabc", "ca")),
				charged("indexOfText", 6, () -> args("abcabc", "zz")),
				charged("indexOfText", 0, () -> args("abcabc", "")),
				charged("indexOfText", 0, () -> args("abcabc", null)),
				charged("indexOfTextFrom", 2, () -> args("abcabc", "ab", 1)),
				charged("indexOfTextFrom", 2, () -> args("abcabc", "ab", 4)),
				charged("indexOfTextFrom", 0, () -> args("abcabc", "", 10)),
				charged("indexOfTextFrom", 0, () -> args("abcabc", "ab", -1)),
				charged("lastIndexOfChar", 2, () -> args("abcabc", (int) 'a')),
				charged("lastIndexOfChar", 0, () -> args("abcabc", (int) 'c')),
				charged("lastIndexOfChar", 6, () -> args("abcabc", (int) 'z')),
				charged("lastIndexOfChar", 0, () -> args("", (int) 'a')),
				charged("lastIndexOfCharFrom", 2, () -> args("abcabc", (int) 'a', 2)),
				charged("lastIndexOfCharFrom", 3, () -> args("abcabc", (int) 'z', 2)),
				charged("lastIndexOfCharFrom", 0, () -> args("abcabc", (int) 'c', 10)),
				charged("lastIndexOfCharFrom", 0, () -> args("abcabc", (int) 'a', -5)),
				charged("codePointCount", 0, () -> args("abcabc", 0, 6)),
				charged("codePointCount", 0, () -> args("abc" + (char) 0xFF, 0, 4)),
				charged("codePointCount", 4, () -> args("abc" + (char) 0x100, 0, 4)),
				charged("codePointCount", 2, () -> args("abc" + (char) 0x100, 1, 3)),
				charged("codePointCount", 0, () -> args("abcabc", 3, 1)),
				charged("offsetByCodePoints", 4, () -> args("abcabc", 0, 4)),
				charged("offsetByCodePoints", 2, () -> args("abcabc", 4, -2)),
				charged("offsetByCodePoints", 2, () -> args(Character.toString(0x1D465) + "a", 0, 1)),
				charged("offsetByCodePoints", 0, () -> args("abcabc", 0, 7)),
				charged("newBigInteger", 16, () -> args("1234", 10)),
				charged("newBigInteger", 4, () -> args("zz", 10)),
				charged("newBigInteger", 0, () -> args("", 10)),
				charged("newBigInteger", 0, () -> args(null, 10)),
				charged("find", 6, () -> args(LETTER_Z, "abcabc")),
				charged("find", 3, () -> args(LETTER_C, "abcabc")),
				charged("find", 0, () -> args(LETTER_Z, "")),
				charged("find", 0, () -> args(LETTER_Z, null)),
				charged("groupOf", 3, () -> args(LETTER_C, "abcabc")),
				charged("substringFrom", 4, () -> args("abcabc", 2)),
				charged("substringFrom", 0, () -> args("abcabc", 6)),
				charged("substringFrom", 0, () -> args("abcabc", 0)),
				charged("substringFrom", 0, () -> args("abcabc", -1)),
				charged("substringFrom", 0, () -> args("abcabc", 7)),
				charged("substring", 2, () -> args("abcabc", 1, 3)),
				charged("substring", 0, () -> args("abcabc", 3, 3)),
				charged("substring", 0, () -> args("abcabc", 0, 6)),
				charged("substring", 0, () -> args("abcabc", 3, 1)),
				charged("substring", 0, () -> args("abcabc", 0, 7)),
				charged("strip", 5, () -> args("  ab ")),
				charged("strip", 0, () -> args("ab")),
				charged("strip", 3, () -> args("   ")),
				charged("strip", 0, () -> args("")),
				charged("strip", 2, () -> args((char) 0x2003 + "a")),
				charged("trim", 5, () -> args("  ab ")),
				charged("trim", 0, () -> args("ab")),
				charged("trim", 3, () -> args("   ")),
				charged("trim", 0, () -> args("")),
				charged("trim", 0, () -> args((char) 0x2003 + "a")),
				charged("isBlank", 3, () -> args("   ")),
				charged("isBlank", 1, () -> args(" ab")),
				charged("isBlank", 0, () -> args("")),
				charged("builderToString", 3, () -> args(new StringBuilder("abc"))),
				charged("builderToString", 0, () -> args(new StringBuilder())),
				charged("copyOf", 3, () -> args(new ArrayList<>(List.of("a", "b", "c")))),
				charged("copyOf", 0, () -> args(new ArrayList<>())),
				charged("copyOf", 0, () -> args(List.of("a", "b", "c"))),
				charged("copyOf", 0, () -> args((Object) null)),
				charged("copyOf", 0, () -> args(new ArrayList<>(Arrays.asList("a", null)))),
				charged("listContains", 0, () -> args(List.of("a"), null)),
				charged("listAdd", 0, () -> args(List.of("a"), 0, "x")),
				charged("listAddFirst", 0, () -> args(List.of("a"), "x")),
				charged("listRemove", 0, () -> args(List.of("a"), 0)),
				charged("listRemoveFirst", 0, () -> args(List.of("a"))),
				charged("findFirstToken", 1, () -> args(body, TokenTypes.LCURLY)),
				charged("findFirstToken", 4, () -> args(body, TokenTypes.RCURLY)),
				charged("findFirstToken", 4, () -> args(body, TokenTypes.METHOD_DEF)),
				charged("findFirstToken", 0, () -> args(leaf, TokenTypes.METHOD_DEF)),
				charged("getLastChild", 4, () -> args(body)),
				charged("getLastChild", 0, () -> args(leaf)),
				charged("getChildCount", 4, () -> args(body, TokenTypes.VARIABLE_DEF)),
				charged("getChildCount", 4, () -> args(body, TokenTypes.METHOD_DEF)),
				charged("getChildCount", 0, () -> args(leaf, TokenTypes.METHOD_DEF))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> chargedListCallProvider() {
		return Stream.of("list", "arrayList").flatMap(receiver ->
				Stream.of(
						charged(receiver + "Contains", 1, () -> args(letters("a", "b", "c", "a"), "b")),
						charged(receiver + "Contains", 4, () -> args(letters("a", "b", "c", "a"), "z")),
						charged(receiver + "Contains", 4, () -> args(letters("a", "b", "c", "a"), null)),
						charged(receiver + "Contains", 0, () -> args(letters(), "z")),
						charged(receiver + "IndexOf", 1, () -> args(letters("a", "b", "c", "a"), "b")),
						charged(receiver + "IndexOf", 4, () -> args(letters("a", "b", "c", "a"), "z")),
						charged(receiver + "Add", 4, () -> args(letters("a", "b", "c", "d"), 0, "x")),
						charged(receiver + "Add", 0, () -> args(letters("a", "b", "c", "d"), 4, "x")),
						charged(receiver + "Add", 0, () -> args(letters("a", "b", "c", "d"), 5, "x")),
						charged(receiver + "AddFirst", 4, () -> args(letters("a", "b", "c", "d"), "x")),
						charged(receiver + "AddFirst", 0, () -> args(letters(), "x")),
						charged(receiver + "Remove", 3, () -> args(letters("a", "b", "c", "d"), 0)),
						charged(receiver + "Remove", 0, () -> args(letters("a", "b", "c", "d"), 3)),
						charged(receiver + "Remove", 0, () -> args(letters("a", "b", "c", "d"), 4)),
						charged(receiver + "Remove", 0, () -> args(letters("a", "b", "c", "d"), -1)),
						charged(receiver + "RemoveFirst", 3, () -> args(letters("a", "b", "c", "d"))),
						charged(receiver + "RemoveFirst", 0, () -> args(letters()))
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> constructProvider() {
		final var three = List.of(1, 2, 3);
		return Stream.of(
				Arguments.of("straightLine", args(1), 1),
				Arguments.of("whileLoop", args(0), 1),
				Arguments.of("whileLoop", args(1), 2),
				Arguments.of("whileLoop", args(5), 6),
				Arguments.of("forLoop", args(0), 1),
				Arguments.of("forLoop", args(5), 6),
				Arguments.of("forEachArray", args((Object) new int[] {3, 4, 5}), 4),
				Arguments.of("forEachArray", args((Object) new int[0]), 1),
				Arguments.of("forEachIterable", args(three), 4),
				Arguments.of("doWhile", args(1), 2),
				Arguments.of("doWhile", args(5), 6),
				Arguments.of("nestedFor", args(), 16),
				Arguments.of("forInWhile", args(3, 4), 16),
				Arguments.of("labeledContinue", args(), 7),
				Arguments.of("labeledBreak", args(), 2),
				Arguments.of("infiniteForWithReturn", args(3), 5),
				Arguments.of("recursion", args(5), 6),
				Arguments.of("lambdaBody", args(1), 2),
				Arguments.of("uncalledLambda", args(), 1),
				Arguments.of("lambdaPerElement", args(three), 4),
				Arguments.of("methodReferenceToOwnMethod", args(three), 4),
				Arguments.of("implicitConstructor", args(), 2),
				Arguments.of("delegatingConstructor", args(), 3),
				Arguments.of("superConstructor", args(), 3),
				Arguments.of("instanceInitializerLoop", args(), 6),
				Arguments.of("intSwitch", args(1), 1),
				Arguments.of("intSwitch", args(2), 1),
				Arguments.of("intSwitch", args(9), 1),
				Arguments.of("stringSwitch", args("a"), 1),
				Arguments.of("stringSwitch", args("b"), 1),
				Arguments.of("stringSwitch", args("z"), 1),
				Arguments.of("patternSwitch", args("abcd"), 1),
				Arguments.of("patternSwitch", args("ab"), 2),
				Arguments.of("tryFinally", args(false), 3),
				Arguments.of("caughtException", args(), 2),
				Arguments.of("retryLoop", args(2), 8),
				Arguments.of("synchronizedBlock", args(), 1),
				Arguments.of("newPoint", args(), 2)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<Object> letters(@Nonnull Object... letters) {
		return new ArrayList<>(List.of(letters));
	}

	@CheckReturnValue
	@Nonnull
	private static Outcome outcomeOf(@Nonnull Class<?> type, @Nonnull String method, @Nonnull Object[] arguments) {
		try {
			return new Outcome(Instrumented.callIn(type, method, arguments), null, arguments[0]);
		}
		catch (Throwable e) {
			return new Outcome(null, e, arguments[0]);
		}
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> unchargedCallProvider() {
		final var body = ClassBody.ofFields(2);
		return Stream.of(
				Arguments.of("addLast", args(letters("a", "b"))),
				Arguments.of("builderIndexOf", args(new StringBuilder("abc"))),
				Arguments.of("builderSubstring", args(new StringBuilder("abc"))),
				Arguments.of("childCount", args(body)),
				Arguments.of("collectionContains", args(letters("a", "b"))),
				Arguments.of("dequeContains", args(new ArrayDeque<>(letters("a", "b")))),
				Arguments.of("indexOfInRange", args("abcabc")),
				Arguments.of("linkedListContains", args(new LinkedList<>(letters("a", "b")))),
				Arguments.of("methodReference", args(" a ")),
				Arguments.of("nextSibling", args(body)),
				Arguments.of("objectToString", args(new StringBuilder("abc"))),
				Arguments.of("parse", args(new FileText(new File("T.java"), List.of(";;")))),
				Arguments.of("removeElement", args(letters("a", "b"))),
				Arguments.of("setContains", args(Set.of("a", "b")))
		);
	}

	@MethodSource({"chargedCallProvider", "chargedListCallProvider"})
	@ParameterizedTest(name = "{0} {1}")
	public void testChargedCall(@Nonnull String method, long charge, @Nonnull Supplier<Object[]> arguments) {
		final var plain = outcomeOf(ChargedCalls.class, method, arguments.get());
		final var start = WorkCounter.count();
		final var counted = outcomeOf(CHARGED.type(), method, arguments.get());
		assertEquals(1 + charge, WorkCounter.count() - start);
		assertEquals(plain.result(), counted.result());
		if (counted.receiver() instanceof List<?>)
			assertEquals(plain.receiver(), counted.receiver());
		if (plain.thrown() == null)
			assertNull(counted.thrown());
		else {
			assertSame(plain.thrown().getClass(), counted.thrown().getClass());
			// the JVM words a null receiver's message after the expression that was null
			if (!(plain.thrown() instanceof NullPointerException))
				assertEquals(plain.thrown().getMessage(), counted.thrown().getMessage());
		}
	}

	@MethodSource("constructProvider")
	@ParameterizedTest(name = "{0} {2}")
	public void testConstruct(@Nonnull String method, @Nonnull Object[] arguments, long expected) throws Exception {
		assertEquals(expected, CODE.countOf(method, arguments));
	}

	@Test
	public void testConstructOnAnInstance() throws Exception {
		assertEquals(3, CODE.countOf("bridgeMethod", CODE.call("newBridged")));
		assertEquals(2, CODE.countOf("defaultMethod", CODE.call("newDefaulted")));
		assertEquals(2, CODE.countOf("overriddenAbstractMethod", CODE.call("newTriangle")));
		final var point = CODE.call("newPoint");
		assertEquals(2, CODE.countOf("recordAccessor", point));
		assertEquals(2, CODE.countOf("recordEquals", point));
	}

	@Test
	public void testCountFailsOnceAClassCouldNotBeInstrumented() {
		WorkCounter.failWith("planned");
		try {
			final var error = assertThrows(IllegalStateException.class, WorkCounter::count);
			assertEquals("planned", error.getMessage());
		}
		finally {
			WorkCounter.failWith(null);
		}
	}

	@Test
	public void testCountsOffTheMainThread() throws Exception {
		final var counted = new FutureTask<>(() -> CODE.countOf("whileLoop", 5));
		new Thread(counted).start();
		assertEquals(6, counted.get());
	}

	@Test
	public void testEnumSwitch() throws Exception {
		// the first run also initializes the enum and the switch's table
		CODE.call("enumSwitch", true);
		assertEquals(1, CODE.countOf("enumSwitch", true));
		assertEquals(1, CODE.countOf("enumSwitch", false));
	}

	@Test
	public void testExceptionPropagates() throws Exception {
		var start = WorkCounter.count();
		assertThrows(IllegalStateException.class, () -> CODE.call("tryFinally", true));
		assertEquals(3, WorkCounter.count() - start);

		start = WorkCounter.count();
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> CODE.call("loopEndedByException", new int[3]));
		assertEquals(4, WorkCounter.count() - start);
	}

	@Test
	public void testLoopWithOperandsOnTheStack() throws Exception {
		assertEquals(5L, CODE.call("loopWithOperandsOnTheStack", 4));
		assertEquals(5, CODE.countOf("loopWithOperandsOnTheStack", 4));
	}

	@Test
	public void testOtherThreadsWorkIsCounted() throws Exception {
		final var start = WorkCounter.count();
		final var other = new Thread(() -> {
			try {
				CODE.call("whileLoop", 5);
			}
			catch (Exception e) {
				throw new AssertionError(e);
			}
		});
		other.start();
		other.join();
		assertEquals(6, WorkCounter.count() - start);
	}

	@Test
	public void testQuadraticWorkTheCounterMisses() throws Exception {
		for (var size : List.of(8, 16)) {
			assertEquals(1 + 2 * size, UNCHARGED.countOf("concatenationInALoop", size));
			assertEquals(1 + size, UNCHARGED.countOf("replaceInALoop", "a".repeat(size)));
		}
	}

	@Test
	public void testRepeatedRunCountsTheSame() throws Exception {
		assertEquals(CODE.countOf("forInWhile", 7, 9), CODE.countOf("forInWhile", 7, 9));
	}

	@Test
	public void testSameNameOnAProjectClassCountsOnlyItsEntry() throws Exception {
		assertEquals(2, UNCHARGED.countOf("sameNameElsewhere", UNCHARGED.call("newSearcher")));
		assertEquals(2, UNCHARGED.countOf("superCall", UNCHARGED.call("newNames")));
	}

	@Test
	public void testStaticInitializerCountsOnce() throws Exception {
		final var fresh = Instrumented.of(CountedCode.class);
		assertEquals(5, fresh.countOf("staticInitializer"));
		assertEquals(1, fresh.countOf("staticInitializer"));
	}

	@Test
	public void testUnchangedTextIsTheSameInstance() throws Exception {
		final var text = "abcabc";
		assertSame(text, CHARGED.call("strip", text));
		assertSame(text, CHARGED.call("substring", text, 0, 6));
		assertSame(text, CHARGED.call("substringFrom", text, 0));
		assertSame(text, CHARGED.call("trim", text));
		assertNotSame(text, CHARGED.call("substringFrom", text, 1));
	}

	@MethodSource("unchargedCallProvider")
	@ParameterizedTest(name = "{0}")
	public void testUnchargedCall(@Nonnull String method, @Nonnull Object[] arguments) throws Exception {
		assertEquals(1, UNCHARGED.countOf(method, arguments));
	}
}