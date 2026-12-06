package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated
public class JavaNumericLiteralsScalingTest {
	/** The lexer bounds no literal's length, and {@link java.math.BigInteger} parses in quadratic time. */
	@Test
	public void integralValueOnALongLiteralScalesLinearly() throws Exception {
		assertScalesLinearly(
				500,
				4000,
				"1"::repeat,
				(size, digits) -> {
					final var start = System.nanoTime();
					assertNull(JavaNumericLiterals.integralValue(digits));
					return System.nanoTime() - start;
				}
		);
	}
}