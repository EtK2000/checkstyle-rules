package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.work.WorkCounter;

import org.junit.jupiter.api.Test;

public class JavaNumericLiteralsScalingTest {
	/** The lexer bounds no literal's length, and {@link java.math.BigInteger} parses in quadratic time. */
	@Scaling
	@Test
	public void integralValueOnALongLiteralScalesLinearly() throws Exception {
		assertScalesLinearly(
				500,
				4000,
				"1"::repeat,
				(size, digits) -> {
					final var start = WorkCounter.count();
					assertNull(JavaNumericLiterals.integralValue(digits));
					return WorkCounter.count() - start;
				}
		);
	}
}