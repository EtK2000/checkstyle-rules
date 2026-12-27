package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import javax.annotation.Nonnull;

/** Asserts that the code under measure does work linear in the size of its input. */
public final class ScalingAssertions {
	/** One run of the code under measure on the {@code input} of {@code size}, returning the work it took. */
	@FunctionalInterface
	public interface CountedRun<T> {
		long work(int size, @Nonnull T input) throws Exception;
	}

	/** Builds the input of {@code size}, once per size and outside the measure. */
	@FunctionalInterface
	public interface SizedInput<T> {
		@Nonnull
		T of(int size) throws Exception;
	}

	/** The most a size may grow the work of half that size by, in tenths. A quadratic walk takes 40. */
	private static final int LIMIT_TENTHS = 22;

	/**
	 * Counts the work of {@code run} once at each size, doubling from {@code smallest} up to
	 * {@code largest}: each may take less than 2.2 times the work of the one before. A run at
	 * {@code smallest} comes first, uncounted, so that no count includes initializing a class. It leaves
	 * the caches of the code under measure filled, so {@code run} drops those it would otherwise hit.
	 */
	public static <T> void assertScalesLinearly(
			int smallest, int largest, @Nonnull SizedInput<T> inputs, @Nonnull CountedRun<T> run
	) throws Exception {
		assertTrue(
				smallest > 0 && smallest <= largest / 2,
				() -> "no size to compare: " + smallest + " does not double within " + largest
		);

		var input = inputs.of(smallest);
		run.work(smallest, input);
		var previous = 0L;
		for (var size = smallest; ; size *= 2) {
			final var work = run.work(size, input);
			if (work <= 0)
				fail("size " + size + " counted no work: run it through the scalingTest task, whose agent counts it");
			if (size > smallest && work * 10 >= previous * LIMIT_TENTHS)
				fail("size " + size + " took " + work + " steps of work after " + previous + " at half the size");
			if (size > largest / 2)
				return;
			previous = work;
			input = inputs.of(size * 2);
		}
	}

	private ScalingAssertions() {
	}
}