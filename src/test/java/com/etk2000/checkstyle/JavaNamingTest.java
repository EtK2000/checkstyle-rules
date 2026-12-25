package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.annotation.Nonnull;

public class JavaNamingTest {
	@CsvSource({
			"a, true, false",
			"A, false, true",
			"com, true, false",
			"Com, false, true",
			"_x, false, false",
			"$X, false, false",
			"1a, false, false",
			"'', false, false",
			"é, true, false",
			"É, false, true"
	})
	@ParameterizedTest
	public void looksLikePackageAndTypeOfFirstChar(
			@Nonnull String segment, boolean expectedPackage, boolean expectedType
	) {
		assertEquals(expectedPackage, JavaNaming.looksLikePackage(segment));
		assertEquals(expectedType, JavaNaming.looksLikeType(segment));
	}

	@CsvSource({
			"a.B, 2, true",
			"a.b, 2, false",
			"A.b, 0, true",
			"a., 2, false",
			"a..B, 2, false"
	})
	@ParameterizedTest
	public void looksLikeTypeAtSegmentStart(@Nonnull String name, int segmentStart, boolean expected) {
		assertEquals(expected, JavaNaming.looksLikeType(name, segmentStart));
	}
}