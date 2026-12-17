package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.annotation.Nonnull;

public class ScopeLookupTest {
	@CsvSource({
			"ABSENT, ABSENT, ABSENT",
			"ABSENT, FOUND, FOUND",
			"ABSENT, UNKNOWN, UNKNOWN",
			"FOUND, ABSENT, FOUND",
			"FOUND, FOUND, FOUND",
			"FOUND, UNKNOWN, FOUND",
			"UNKNOWN, ABSENT, UNKNOWN",
			"UNKNOWN, FOUND, FOUND",
			"UNKNOWN, UNKNOWN, UNKNOWN"
	})
	@ParameterizedTest
	public void anyOf(@Nonnull ScopeLookup first, @Nonnull ScopeLookup second, @Nonnull ScopeLookup expected) {
		assertEquals(expected, ScopeLookup.anyOf(first, second));
	}
}