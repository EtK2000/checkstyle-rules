package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.annotation.Nonnull;

public class AbstractJavaReleaseCheckTest {
	@Test
	public void javaReleaseAtLeastComparesAgainstTheStoredRelease() {
		final var check = new PreferRecordCheck();
		check.setJavaRelease(16);
		assertTrue(check.javaReleaseAtLeast(16));
		assertTrue(check.javaReleaseAtLeast(15));
		assertFalse(check.javaReleaseAtLeast(17));
	}

	@Test
	public void javaReleaseOneIsAccepted() {
		final var check = new PreferRecordCheck();
		assertDoesNotThrow(() -> check.setJavaRelease(1));
	}

	@Test
	public void maxIntJavaReleaseIsAccepted() {
		final var check = new PreferRecordCheck();
		assertDoesNotThrow(() -> check.setJavaRelease(Integer.MAX_VALUE));
	}

	@ParameterizedTest
	@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
	public void nonPositiveJavaReleaseIsRejected(int javaRelease) {
		final var check = new PreferRecordCheck();
		final var thrown = assertThrows(IllegalArgumentException.class, () -> check.setJavaRelease(javaRelease));
		assertEquals("javaRelease must be a positive Java release, got " + javaRelease, thrown.getMessage());
	}

	/** LambdaParameterTypeCheck declares its own setter, its base being the line-limit one. */
	@ParameterizedTest
	@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
	public void nonPositiveJavaReleaseIsRejectedByLambdaParameterType(int javaRelease) {
		final var check = new LambdaParameterTypeCheck();
		final var thrown = assertThrows(IllegalArgumentException.class, () -> check.setJavaRelease(javaRelease));
		assertEquals("javaRelease must be a positive Java release, got " + javaRelease, thrown.getMessage());
		assertDoesNotThrow(() -> check.setJavaRelease(1));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "-1"})
	public void nonPositiveJavaReleaseIsRejectedThroughConfig(@Nonnull String javaRelease) {
		final var thrown = assertThrows(
				IllegalStateException.class,
				() -> BaseCheckTest.runCheck(PreferRecordCheck.class, "cases.in.java", "javaRelease", javaRelease)
		);
		var cause = thrown.getCause();
		while (cause != null && !(cause instanceof IllegalArgumentException))
			cause = cause.getCause();
		assertNotNull(cause, "rejection did not surface as the cause: " + thrown);
		assertTrue(cause.getMessage().contains("javaRelease must be a positive Java release"), cause.getMessage());
	}

	@Test
	public void unsetJavaReleaseOpensEveryGate() {
		assertTrue(new PreferRecordCheck().javaReleaseAtLeast(Integer.MAX_VALUE));
	}
}