package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import javax.annotation.Nonnull;

public class PreferLiteralSuffixCheckTest {
	/**
	 * A single-type import names the JDK interface outright (JLS 7.5.1), so the sibling
	 * {@code List.java} does not take the name and the cast of its {@code int} size is reported.
	 */
	@Test
	public void explicitImportBeatsSiblingHomonym() throws Exception {
		assertEquals(
				List.of("11:error:Use 'L' suffix on '100' instead of a cast."),
				BaseCheckTest.runCheck(
						PreferLiteralSuffixCheck.class,
						"preferliteralsuffix/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java"
				).stream()
						.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
						.toList()
		);
	}

	@Test
	public void hasNegativeIntValueWhenWidened_decimalNeverFlagged() {
		assertFalse(PreferLiteralSuffixCheck.hasNegativeIntValueWhenWidened("4294967295"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"0x80000000",
			"0X80000000",
			"0xFFFFFFFF",
			"0XFFFFFFFF",
			"0x80_00_00_00",
			"0b10000000_00000000_00000000_00000000",
			"0B10000000_00000000_00000000_00000000",
			"0b11111111111111111111111111111111",
			"037777777777",
			"020000000000",
			"037_777_777_777"
	})
	public void hasNegativeIntValueWhenWidened_highBitSet_returnsTrue(@Nonnull String literal) {
		assertTrue(PreferLiteralSuffixCheck.hasNegativeIntValueWhenWidened(literal));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"0x",
			"0X",
			"0b",
			"0B",
			"0xZZ",
			"0bZ",
			"0xFFFFFFFFFF",
			"0b1111111111111111111111111111111111111111",
			"040000000000",
			"0x100000000",
			"08",
			"0b2"
	})
	public void hasNegativeIntValueWhenWidened_malformedOrOversized_returnsFalse(@Nonnull String literal) {
		assertFalse(PreferLiteralSuffixCheck.hasNegativeIntValueWhenWidened(literal));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"100",
			"0",
			"2147483647",
			"0xFF",
			"0x7FFFFFFF",
			"0X7FFFFFFF",
			"0b1010",
			"0B1010",
			"017777777777",
			"07",
			"00",
			"2147483648"
	})
	public void hasNegativeIntValueWhenWidened_positiveAndDecimal_returnsFalse(@Nonnull String literal) {
		assertFalse(PreferLiteralSuffixCheck.hasNegativeIntValueWhenWidened(literal));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "_", "00", "0_0", "010", "0xFF", "0XFF", "0b1010", "0B1010", "1a", "1 0"})
	public void isPlainDecimal_notPlainDecimal_returnsFalse(@Nonnull String literal) {
		assertFalse(PreferLiteralSuffixCheck.isPlainDecimal(literal));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "1", "100", "1_000", "2147483647"})
	public void isPlainDecimal_plainDecimal_returnsTrue(@Nonnull String literal) {
		assertTrue(PreferLiteralSuffixCheck.isPlainDecimal(literal));
	}

	/**
	 * The sibling {@code List.java} takes the name ahead of {@code java.util.*} (JLS 6.4.1), and its
	 * {@code size()} is a {@code double} the cast truncates, so the cast is not a widening one.
	 */
	@Test
	public void siblingHomonymTakesTheReceiverType() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(
						PreferLiteralSuffixCheck.class, "preferliteralsuffix/siblinghomonym/cases.clean.java"
				)
		);
	}
}