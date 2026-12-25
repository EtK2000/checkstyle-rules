package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.annotation.Nonnull;

public class JavaNumericLiteralsTest {
	private static final int ARABIC_INDIC_DIGIT_ONE = 0x0661;

	@CsvSource({
			"1_0.0_1, 10.01",
			"0x1_0p0, 16.0",
			"1e1_0, 1.0E10"
	})
	@ParameterizedTest
	public void floatingValueDropsUnderscores(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	/** Values javac rejects or rounds still read as {@link Double#parseDouble} gives them. */
	@CsvSource({
			"4.9e-324, 4.9E-324",
			"0x1p-1074, 4.9E-324",
			"1.7976931348623157e308, 1.7976931348623157E308",
			"1.4e-45f, 1.401298464324817E-45",
			"16777217f, 1.6777216E7",
			"16777217F, 1.6777216E7",
			"1.0000000596046447753906250001f, 1.0000001192092896",
			"16777217d, 1.6777217E7",
			"1e-400, 0.0",
			"0x1p-1075, 0.0",
			"1e400, Infinity"
	})
	@ParameterizedTest
	public void floatingValueEdgeMagnitudes(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"-0.0", "-0e5", "-0x0p1", "-0f"})
	public void floatingValueKeepsNegativeZero(@Nonnull String text) {
		assertEquals(Double.valueOf(-0.0), JavaNumericLiterals.floatingValue(text));
	}

	@CsvSource({
			"1e3, 1000.0",
			"1E3, 1000.0",
			"1e+3, 1000.0",
			"1e-3, 0.001",
			"1.5, 1.5",
			"9.5, 9.5",
			"-1.5, -1.5",
			"0.0, 0.0",
			"0., 0.0",
			".0, 0.0"
	})
	@ParameterizedTest
	public void floatingValueReadsDecimal(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	@CsvSource({
			"0x1p3, 8.0",
			"0x1P3, 8.0",
			"0X1p3, 8.0",
			"0x1.8p1, 3.0",
			"0x.8p1, 1.0",
			"0xFp0, 15.0",
			"0x1.Fp-2, 0.484375",
			"0xEp0, 14.0",
			"0xDp0d, 13.0",
			"0xFp0F, 15.0"
	})
	@ParameterizedTest
	public void floatingValueReadsHexFloat(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	@CsvSource({
			"10, 10.0",
			"010, 10.0",
			"2147483648, 2.147483648E9"
	})
	@ParameterizedTest
	public void floatingValueReadsIntegralSpellings(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	@CsvSource({
			"1f, 1.0",
			"1F, 1.0",
			"1d, 1.0",
			"1D, 1.0",
			"1.5f, 1.5",
			"0x1p3f, 8.0",
			"0x1p3d, 8.0",
			"010d, 10.0",
			"010f, 10.0"
	})
	@ParameterizedTest
	public void floatingValueReadsSuffixes(@Nonnull String text, double expected) {
		assertEquals(Double.valueOf(expected), JavaNumericLiterals.floatingValue(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0e5", "0.0e1", "0.0E1", "0e5f", "0E0D", "0x0p1", "0x0P5D", "0x0p-0", "0x0.0p0d", "0.e5"})
	public void floatingValueReadsZeroMantissaWithExponentAsZero(@Nonnull String text) {
		assertEquals(Double.valueOf(0.0), JavaNumericLiterals.floatingValue(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0x10", "0b1", "1L", "0xFFL"})
	public void floatingValueRefusesIntegralOnlySpellings(@Nonnull String text) {
		assertNull(JavaNumericLiterals.floatingValue(text));
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"", "-", ".", "e5", "1e", "1e+", "0x1", "0x1.0", "1ff", "abc", "--1", "1abc", "0b2", "_", "1-"}
	)
	public void floatingValueRefusesMalformedText(@Nonnull String text) {
		assertNull(JavaNumericLiterals.floatingValue(text));
	}

	@Test
	public void floatingValueRefusesNonAsciiDigits() {
		assertNull(JavaNumericLiterals.floatingValue("1" + (char) ARABIC_INDIC_DIGIT_ONE));
	}

	@ParameterizedTest
	@ValueSource(strings = {"NaN", "Infinity", "-Infinity", "+1", " 1", "1 ", "1\t"})
	public void floatingValueRefusesNonLiteralWords(@Nonnull String text) {
		assertNull(JavaNumericLiterals.floatingValue(text));
	}

	@Test
	public void integralValueCountsOnlySignificantDigitsForWidth() {
		assertEquals(Long.valueOf(1), JavaNumericLiterals.integralValue("0b" + "0".repeat(100) + "1"));
		assertEquals(Long.valueOf(15), JavaNumericLiterals.integralValue("0x" + "0".repeat(100) + "F"));
		assertEquals(Long.valueOf(7), JavaNumericLiterals.integralValue("0" + "0".repeat(100) + "7"));
		assertEquals(Long.valueOf(-1), JavaNumericLiterals.integralValue("0b" + "1".repeat(64) + "L"));
		assertNull(JavaNumericLiterals.integralValue("0b1" + "0".repeat(64) + "L"));
		assertNull(JavaNumericLiterals.integralValue("1".repeat(100_000)));
	}

	@CsvSource({
			"1_000, 1000",
			"1__0, 10",
			"0_7, 7",
			"0xF_F, 255",
			"0x8000_0000, -2147483648",
			"0b1111_1111, 255",
			"017_777_777_777L, 2147483647",
			"0x_1, 1",
			"1_L, 1"
	})
	@ParameterizedTest
	public void integralValueDropsUnderscores(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"0x00000000FFFFFFFF, -1",
			"0x0000000000000000000, 0",
			"0b0000000000000000000000000000000000000000, 0",
			"0000000000000037777777777, -1",
			"0x00000000000000000FFFFFFFFFFFFFFFFL, -1"
	})
	@ParameterizedTest
	public void integralValueIgnoresLeadingZerosForWidth(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"-0x80000000, -2147483648",
			"-020000000000, -2147483648",
			"-0b10000000000000000000000000000000, -2147483648",
			"-0xFFFFFFFF, 1",
			"-037777777777, 1",
			"-0b11111111111111111111111111111111, 1",
			"-0x0F, -15",
			"-0x8000000000000000L, -9223372036854775808",
			"-0xFFFFFFFFFFFFFFFFL, 1"
	})
	@ParameterizedTest
	public void integralValueNegatesAfterWrapping(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"0b0, 0",
			"0B0, 0",
			"0b1, 1",
			"0B101, 5",
			"0b1111111111111111111111111111111, 2147483647",
			"0b10000000000000000000000000000000, -2147483648",
			"0b11111111111111111111111111111111, -1"
	})
	@ParameterizedTest
	public void integralValueReadsBinary(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"0, 0",
			"1, 1",
			"10, 10",
			"2147483647, 2147483647",
			"-1, -1",
			"-0, 0",
			"-2147483647, -2147483647",
			"-2147483648, -2147483648"
	})
	@ParameterizedTest
	public void integralValueReadsDecimal(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"0x0, 0",
			"0X0, 0",
			"0x00, 0",
			"0x0F, 15",
			"0x0f, 15",
			"0x0D, 13",
			"0x0E0, 224",
			"0xA, 10",
			"0xFF, 255",
			"0x7FFFFFFF, 2147483647",
			"0x80000000, -2147483648",
			"0xFFFFFFFF, -1",
			"0XFFFFFFFF, -1"
	})
	@ParameterizedTest
	public void integralValueReadsHex(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"0L, 0",
			"0l, 0",
			"00L, 0",
			"0x0L, 0",
			"0b0L, 0",
			"2147483647L, 2147483647",
			"2147483648L, 2147483648",
			"9223372036854775807L, 9223372036854775807",
			"-9223372036854775808L, -9223372036854775808",
			"037777777777L, 4294967295",
			"020000000000L, 2147483648",
			"0777777777777777777777L, 9223372036854775807",
			"01000000000000000000000L, -9223372036854775808",
			"01777777777777777777777L, -1",
			"0xFFFFFFFFL, 4294967295",
			"0x80000000L, 2147483648",
			"0x100000000L, 4294967296",
			"0x0FL, 15",
			"0xFL, 15",
			"0xFFl, 255",
			"0x7FFFFFFFFFFFFFFFL, 9223372036854775807",
			"0x8000000000000000L, -9223372036854775808",
			"0xFFFFFFFFFFFFFFFFL, -1",
			"0b111111111111111111111111111111111111111111111111111111111111111L, 9223372036854775807",
			"0b1000000000000000000000000000000000000000000000000000000000000000L, -9223372036854775808",
			"0b1111111111111111111111111111111111111111111111111111111111111111L, -1"
	})
	@ParameterizedTest
	public void integralValueReadsLong(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@CsvSource({
			"00, 0",
			"07, 7",
			"010, 8",
			"017777777777, 2147483647",
			"020000000000, -2147483648",
			"037777777777, -1",
			"-010, -8"
	})
	@ParameterizedTest
	public void integralValueReadsOctal(@Nonnull String text, long expected) {
		assertEquals(Long.valueOf(expected), JavaNumericLiterals.integralValue(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"08", "09", "0_8", "08L", "0b2", "0xG", "0x1G", "0b12"})
	public void integralValueRefusesBadDigits(@Nonnull String text) {
		assertNull(JavaNumericLiterals.integralValue(text));
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"0.0", "0.", ".0", "1e3", "0e5", "1f", "1F", "1d", "1D", "0f", "0d", "00f", "010d", "1.5", "0x1p3", "0x0p0"}
	)
	public void integralValueRefusesFloatingSpellings(@Nonnull String text) {
		assertNull(JavaNumericLiterals.integralValue(text));
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"", "-", "--1", "+1", "- 1", " 1", "1 ", "0x", "0X", "0b", "0B", "L", "0xL", "-L", "1LL", "abc", "1abc", "1-", "_"}
	)
	public void integralValueRefusesMalformedText(@Nonnull String text) {
		assertNull(JavaNumericLiterals.integralValue(text));
	}

	@Test
	public void integralValueRefusesNonAsciiDigits() {
		assertNull(JavaNumericLiterals.integralValue("1" + (char) ARABIC_INDIC_DIGIT_ONE));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"2147483648",
			"-2147483649",
			"0x100000000",
			"0x1FFFFFFFF",
			"040000000000",
			"0b100000000000000000000000000000000",
			"9223372036854775808L",
			"-9223372036854775809L",
			"0x10000000000000000L",
			"02000000000000000000000L",
			"0b10000000000000000000000000000000000000000000000000000000000000000L"
	})
	public void integralValueRefusesOutOfRange(@Nonnull String text) {
		assertNull(JavaNumericLiterals.integralValue(text));
	}
}