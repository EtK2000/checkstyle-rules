package com.etk2000.checkstyle.work;

import java.util.List;
import java.util.function.IntUnaryOperator;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** One method per language construct, for {@link WorkCounterTest} to run instrumented. */
final class CountedCode {
	private static class Base {
	}

	private static final class Bridged implements Comparable<Bridged> {
		@CheckReturnValue
		@Override
		public int compareTo(@Nonnull Bridged other) {
			return 0;
		}
	}

	private interface Defaulted {
		@CheckReturnValue
		default int one() {
			return 1;
		}
	}

	private static final class DefaultedImpl implements Defaulted {
	}

	private static final class Delegating {
		private Delegating() {
			this(1);
		}

		private Delegating(int value) {
		}
	}

	private static final class Derived extends Base {
	}

	private static final class LoopInInitializer {
		private int sum;

		{
			for (var i = 0; i < 4; ++i)
				sum += i;
		}
	}

	private static final class LoopInStaticInitializer {
		private static final int[] TABLE = new int[3];

		static {
			for (var i = 0; i < 3; ++i)
				TABLE[i] = i;
		}
	}

	private enum Shade {
		DARK,
		LIGHT
	}

	private abstract static class Shape {
		@CheckReturnValue
		abstract int sides();
	}

	private static final class Triangle extends Shape {
		@CheckReturnValue
		@Override
		int sides() {
			return 3;
		}
	}

	private record Point(int x) {}

	private static final Object LOCK = new Object();

	static native void bodiless();

	@CheckReturnValue
	static int bridgeMethod(@Nonnull Bridged bridged) {
		final Comparable<Bridged> comparable = bridged;
		return comparable.compareTo(bridged);
	}

	@CheckReturnValue
	static int caughtException() {
		try {
			fail();
		}
		catch (IllegalStateException e) {
			return 1;
		}
		return 0;
	}

	@CheckReturnValue
	static int defaultMethod(@Nonnull Object defaulted) {
		return ((Defaulted) defaulted).one();
	}

	@CheckReturnValue
	@Nonnull
	static Object delegatingConstructor() {
		return new Delegating();
	}

	static void doWhile(int n) {
		var left = n;
		do --left;
		while (left > 0);
	}

	@CheckReturnValue
	static int enumSwitch(boolean dark) {
		return switch (dark ? Shade.DARK : Shade.LIGHT) {
			case DARK -> 1;
			case LIGHT -> 2;
		};
	}

	private static void fail() {
		throw new IllegalStateException("planned");
	}

	private static void failWhilePositive(int n) {
		if (n > 0)
			throw new IllegalStateException("planned");
	}

	static void forEachArray(@Nonnull int[] values) {
		var sum = 0;
		for (var value : values)
			sum += value;
	}

	static void forEachIterable(@Nonnull List<Integer> values) {
		var sum = 0;
		for (var value : values)
			sum += value;
	}

	@CheckReturnValue
	static int forInWhile(int n, int m) {
		var left = n;
		var sum = 0;
		while (left-- > 0) {
			for (var j = 0; j < m; ++j)
				++sum;
		}
		return sum;
	}

	static void forLoop(int n) {
		var sum = 0;
		for (var i = 0; i < n; ++i)
			sum += i;
	}

	@CheckReturnValue
	@Nonnull
	static Object implicitConstructor() {
		return new Base();
	}

	static void infiniteForWithReturn(int n) {
		var left = n;
		for (; ; ) {
			if (left-- == 0)
				return;
		}
	}

	@CheckReturnValue
	@Nonnull
	static Object instanceInitializerLoop() {
		return new LoopInInitializer();
	}

	@CheckReturnValue
	static int intSwitch(int key) {
		return switch (key) {
			case 1 -> 10;
			case 2 -> 20;
			default -> 0;
		};
	}

	@CheckReturnValue
	static int labeledBreak() {
		var sum = 0;
		outer:
		for (var i = 0; i < 3; ++i) {
			for (var j = 0; j < 4; ++j) {
				if (j == 1)
					break outer;
				++sum;
			}
		}
		return sum;
	}

	@CheckReturnValue
	static int labeledContinue() {
		var sum = 0;
		outer:
		for (var i = 0; i < 3; ++i) {
			for (var j = 0; j < 4; ++j) {
				if (j == 1)
					continue outer;
				++sum;
			}
		}
		return sum;
	}

	@CheckReturnValue
	static int lambdaBody(int n) {
		final IntUnaryOperator increment = value -> value + 1;
		return increment.applyAsInt(n);
	}

	static void lambdaPerElement(@Nonnull List<Integer> values) {
		values.forEach(value -> {
		});
	}

	static void loopEndedByException(@Nonnull int[] values) {
		for (var i = 0; ; ++i)
			values[i] = 0;
	}

	@CheckReturnValue
	static long loopWithOperandsOnTheStack(int n) {
		return 1L + switch (n) {
			default -> {
				var sum = 0;
				for (var i = 0; i < n; ++i)
					++sum;
				yield sum;
			}
		};
	}

	static void methodReferenceToOwnMethod(@Nonnull List<Integer> values) {
		values.forEach(CountedCode::nothing);
	}

	@CheckReturnValue
	static int nestedFor() {
		var sum = 0;
		for (var i = 0; i < 3; ++i) {
			for (var j = 0; j < 4; ++j)
				++sum;
		}
		return sum;
	}

	@CheckReturnValue
	@Nonnull
	static Object newBridged() {
		return new Bridged();
	}

	@CheckReturnValue
	@Nonnull
	static Object newDefaulted() {
		return new DefaultedImpl();
	}

	@CheckReturnValue
	@Nonnull
	static Object newPoint() {
		return new Point(1);
	}

	@CheckReturnValue
	@Nonnull
	static Object newTriangle() {
		return new Triangle();
	}

	private static void nothing(int value) {
	}

	@CheckReturnValue
	static int overriddenAbstractMethod(@Nonnull Object triangle) {
		return ((Shape) triangle).sides();
	}

	@CheckReturnValue
	static int patternSwitch(@Nonnull Object value) {
		return switch (value) {
			case String text when text.length() > 3 -> 1;
			case String ignored -> 2;
			default -> 3;
		};
	}

	@CheckReturnValue
	static int recordAccessor(@Nonnull Object point) {
		return ((Point) point).x();
	}

	@CheckReturnValue
	static boolean recordEquals(@Nonnull Object point) {
		return point.equals(point);
	}

	@CheckReturnValue
	static int recursion(int n) {
		return n == 0 ? 0 : recursion(n - 1);
	}

	static void retryLoop(int n) {
		var left = n;
		while (true) {
			try {
				failWhilePositive(left--);
				return;
			}
			catch (IllegalStateException e) {
				nothing(left);
			}
		}
	}

	@CheckReturnValue
	static int staticInitializer() {
		return LoopInStaticInitializer.TABLE.length;
	}

	@CheckReturnValue
	static int straightLine(int value) {
		return value + 1;
	}

	@CheckReturnValue
	static int stringSwitch(@Nonnull String key) {
		return switch (key) {
			case "a" -> 10;
			case "b" -> 20;
			default -> 0;
		};
	}

	@CheckReturnValue
	@Nonnull
	static Object superConstructor() {
		return new Derived();
	}

	static void synchronizedBlock() {
		synchronized (LOCK) {
			LOCK.notifyAll();
		}
	}

	static void tryFinally(boolean failing) {
		try {
			failWhilePositive(failing ? 1 : 0);
		}
		finally {
			nothing(0);
		}
	}

	@CheckReturnValue
	@Nonnull
	static Object uncalledLambda() {
		final IntUnaryOperator increment = value -> value + 1;
		return increment;
	}

	static void whileLoop(int n) {
		var left = n;
		while (left > 0)
			--left;
	}

	private CountedCode() {
	}
}