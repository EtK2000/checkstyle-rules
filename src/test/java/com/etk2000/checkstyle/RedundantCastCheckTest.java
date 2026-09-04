package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.annotation.Nonnull;

/** Direct tests for {@link RedundantCastCheck#isWideningPrimitive}. */
public class RedundantCastCheckTest {
	/**
	 * Pairs no widening primitive conversion joins: {@code byte} and {@code short} to {@code char}
	 * and {@code char} to {@code short} change signedness, every narrowing direction, a type to
	 * itself, and {@code boolean}, which converts to no numeric type.
	 */
	@CsvSource({
			"boolean, int",
			"byte, char",
			"char, short",
			"double, float",
			"float, long",
			"int, int",
			"long, int",
			"short, char"
	})
	@ParameterizedTest
	public void nonWideningPairsAreRefused(@Nonnull String fromType, @Nonnull String toType) {
		assertFalse(RedundantCastCheck.isWideningPrimitive(fromType, toType));
	}

	/** Every widening primitive conversion JLS 5.1.2 lists. */
	@CsvSource({
			"byte, double",
			"byte, float",
			"byte, int",
			"byte, long",
			"byte, short",
			"char, double",
			"char, float",
			"char, int",
			"char, long",
			"float, double",
			"int, double",
			"int, float",
			"int, long",
			"long, double",
			"long, float",
			"short, double",
			"short, float",
			"short, int",
			"short, long"
	})
	@ParameterizedTest
	public void wideningPairsAreAccepted(@Nonnull String fromType, @Nonnull String toType) {
		assertTrue(RedundantCastCheck.isWideningPrimitive(fromType, toType));
	}
}