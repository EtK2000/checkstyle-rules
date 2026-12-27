package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.etk2000.checkstyle.ScalingAssertions.SizedInput;
import com.etk2000.checkstyle.work.ClassBody;
import com.etk2000.checkstyle.work.Instrumented;
import com.etk2000.checkstyle.work.PlantedRegressions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.IntToLongFunction;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;

/** The assertion itself, on counts made up here or taken from code instrumented here, so it needs no agent. */
@ResourceLock(Instrumented.LOCK)
public class ScalingAssertionsTest {
	private static void assertScales(int smallest, int largest, @Nonnull IntToLongFunction work) throws Exception {
		assertScalesLinearly(smallest, largest, size -> size, (size, input) -> work.applyAsLong(size));
	}

	@CheckReturnValue
	private static long floorLog2(int size) {
		return Integer.SIZE - 1 - Integer.numberOfLeadingZeros(size);
	}

	@CheckReturnValue
	@Nonnull
	private static String messageOfFailure(int smallest, int largest, @Nonnull IntToLongFunction work) {
		return assertThrows(AssertionFailedError.class, () -> assertScales(smallest, largest, work)).getMessage();
	}

	@CheckReturnValue
	@Nonnull
	private static Arguments passing(@Nonnull String name, int smallest, int largest, @Nonnull IntToLongFunction work) {
		return Arguments.of(name, smallest, largest, work);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> passingProvider() {
		return Stream.of(
				passing("constant", 100, 800, size -> 1000),
				passing("logarithmic", 100, 800, ScalingAssertionsTest::floorLog2),
				passing("linear", 100, 800, size -> 7L * size + 3),
				passing("linearithmic at large sizes", 2048, 8192, size -> size * floorLog2(size)),
				passing("small quadratic term", 100, 800, size -> size + (long) size * size / 10_000),
				passing("quadratic hidden by a large fixed cost", 100, 800, size -> 1_000_000 + (long) size * size),
				passing("decreasing", 100, 200, size -> size == 100 ? 100 : 50)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Arguments planted(
			@Nonnull String method, long small, long large, @Nonnull IntFunction<Object[]> arguments
	) {
		return Arguments.of(method, small, large, arguments);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> plantedRegressionProvider() {
		return Stream.of(
				planted("buildsTheTextEachTime", 45, 153, size -> new Object[] {size}),
				planted("containsBeforeEachAdd", 37, 137, size -> new Object[] {size}),
				planted("cutsTheTextEachTime", 37, 137, size -> new Object[] {size}),
				planted("exponential", 511, 131_071, size -> new Object[] {size}),
				planted("findsTheLastTokenEachTime", 89, 305, size -> new Object[] {size, ClassBody.ofFields(size)}),
				planted("nestedLoop", 73, 273, size -> new Object[] {size}),
				planted("removesFromTheStart", 37, 137, size -> new Object[] {size})
		);
	}

	@Test
	public void testCubicFails() {
		assertEquals(
				"size 200 took 8000000 steps of work after 1000000 at half the size",
				messageOfFailure(100, 800, size -> (long) size * size * size)
		);
	}

	@Test
	public void testFailuresPropagate() {
		final var planned = new IOException("planned");
		final SizedInput<Integer> failingInput = size -> {
			throw planned;
		};
		assertSame(
				planned,
				assertThrows(IOException.class, () -> assertScalesLinearly(100, 200, failingInput, (size, input) -> 1))
		);

		final var failed = new AssertionError("planned");
		final IntToLongFunction failingWork = size -> {
			throw failed;
		};
		assertSame(failed, assertThrows(AssertionError.class, () -> assertScales(100, 200, failingWork)));
	}

	@Test
	public void testGrowingQuadraticTermFailsOnceItShows() {
		assertEquals(
				"size 400 took 5600 steps of work after 2400 at half the size",
				messageOfFailure(100, 800, size -> 10L * size + (long) size * size / 100)
		);
	}

	@Test
	public void testLinearithmicFailsAtSmallSizes() {
		assertEquals(
				"size 256 took 2048 steps of work after 896 at half the size",
				messageOfFailure(128, 1024, size -> size * floorLog2(size))
		);
	}

	@Test
	public void testLinearRemovalPasses() throws Exception {
		final var regressions = Instrumented.of(PlantedRegressions.class);
		final var counts = new ArrayList<Long>();
		assertScalesLinearly(
				8,
				16,
				size -> size,
				(size, input) -> {
					counts.add(regressions.countOf("removesFromTheEnd", size));
					return counts.getLast();
				}
		);
		assertEquals(List.of(9L, 9L, 17L), counts);
	}

	@CsvSource({
			"100, 199",
			"100, 100",
			"100, 50",
			"0, 100",
			"-1, 100",
			"1073741824, 2147483647"
	})
	@ParameterizedTest
	@Timeout(10)
	public void testNothingToCompareFails(int smallest, int largest) {
		final var ran = new ArrayList<Integer>();
		final var message = messageOfFailure(
				smallest,
				largest,
				size -> {
					ran.add(size);
					return size;
				}
		);
		assertEquals(
				"no size to compare: " + smallest + " does not double within " + largest
						+ " ==> expected: <true> but was: <false>",
				message
		);
		assertEquals(List.of(), ran);
	}

	@CsvSource({"0, 0, 100", "0, 5, 100", "5, 0, 200"})
	@ParameterizedTest
	public void testNoWorkFails(long small, long large, int failing) {
		assertEquals(
				"size " + failing + " counted no work: run it through the scalingTest task, whose agent counts it",
				messageOfFailure(100, 200, size -> size == 100 ? small : large)
		);
	}

	@Test
	public void testOneUncountedRunThenOnePerSize() throws Exception {
		final var built = new ArrayList<Integer>();
		final var ran = new ArrayList<Integer>();
		assertScalesLinearly(
				100,
				400,
				size -> {
					built.add(size);
					return size;
				},
				(size, input) -> {
					assertEquals(size, input);
					ran.add(size);
					return ran.size() == 1 ? 1 : size;
				}
		);
		assertEquals(List.of(100, 200, 400), built);
		assertEquals(List.of(100, 100, 200, 400), ran);
	}

	@MethodSource("passingProvider")
	@ParameterizedTest(name = "{0}")
	public void testPasses(@Nonnull String name, int smallest, int largest, @Nonnull IntToLongFunction work) {
		assertDoesNotThrow(() -> assertScales(smallest, largest, work));
	}

	@MethodSource("plantedRegressionProvider")
	@ParameterizedTest(name = "{0}")
	public void testPlantedRegressionFails(
			@Nonnull String method, long small, long large, @Nonnull IntFunction<Object[]> arguments
	) throws Exception {
		final var regressions = Instrumented.of(PlantedRegressions.class);
		final var error = assertThrows(
				AssertionFailedError.class,
				() -> assertScalesLinearly(
						8, 16, arguments::apply, (size, input) -> regressions.countOf(method, input)
				)
		);
		assertEquals(
				"size 16 took " + large + " steps of work after " + small + " at half the size", error.getMessage()
		);
	}

	@Test
	public void testQuadraticFails() {
		assertEquals(
				"size 200 took 40000 steps of work after 10000 at half the size",
				messageOfFailure(100, 800, size -> (long) size * size)
		);
	}

	@CsvSource({"1000, 2199, true", "1000, 2200, false", "1000, 2201, false", "100, 220, false", "25, 55, false"})
	@ParameterizedTest
	public void testRatioBoundary(long small, long large, boolean passes) {
		final IntToLongFunction work = size -> size == 100 ? small : large;
		if (passes)
			assertDoesNotThrow(() -> assertScales(100, 200, work));
		else {
			assertEquals(
					"size 200 took " + large + " steps of work after " + small + " at half the size",
					messageOfFailure(100, 200, work)
			);
		}
	}

	@Test
	public void testSizesStopAtTheLastDoublingWithinTheLargest() throws Exception {
		final var ran = new ArrayList<Integer>();
		assertScales(
				100,
				300,
				size -> {
					ran.add(size);
					return size;
				}
		);
		assertEquals(List.of(100, 100, 200), ran);
	}
}