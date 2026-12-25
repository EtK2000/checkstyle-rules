package com.etk2000.checkstyle;

import java.math.BigInteger;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Reads the value of a numeric literal's text the way javac does.
 */
public final class JavaNumericLiterals {
	private static final int ASCII_LIMIT = 0x80;
	private static final int BINARY = 2;
	private static final int DECIMAL = 10;
	private static final int HEX = 16;
	private static final int INT_BITS = 32;
	private static final int LONG_BITS = 64;
	private static final int OCTAL = 8;

	/**
	 * The value of the floating-point literal {@code text}, optionally behind one {@code -}, or null
	 * when it is not one. An {@code f} or {@code F} literal is read as a {@code float}, so
	 * {@code 16777217f} is 16777216.
	 */
	@CheckReturnValue
	@Nullable
	public static Double floatingValue(@Nonnull String text) {
		final var unsigned = text.startsWith("-") ? text.substring(1) : text;
		if (unsigned.isEmpty() || !isAsciiDigit(unsigned.charAt(0)) && unsigned.charAt(0) != '.')
			return null;
		// parseDouble trims whitespace, which no literal holds
		if (text.chars().anyMatch(c -> c <= ' '))
			return null;
		final var last = text.charAt(text.length() - 1);
		final var normalised = text.replace("_", "");
		try {
			// a float read through double rounds twice, which can land on the other neighbour
			return last == 'F' || last == 'f' ? Float.parseFloat(normalised) : Double.parseDouble(normalised);
		}
		catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * The value of the {@code int} or {@code long} literal {@code text}, optionally behind one
	 * {@code -}, or null when it is not one. A hex, octal or binary literal may fill its type's
	 * bits and is then signed, while a decimal one stops at the type's maximum, or one past it
	 * behind a {@code -} ({@code 2147483648} only compiles as {@code -2147483648}).
	 */
	@CheckReturnValue
	@Nullable
	public static Long integralValue(@Nonnull String text) {
		final var negated = text.startsWith("-");
		var digits = (negated ? text.substring(1) : text).replace("_", "");
		final var isLong = digits.endsWith("L") || digits.endsWith("l");
		if (isLong)
			digits = digits.substring(0, digits.length() - 1);

		final int radix;
		if (digits.length() > 2 && digits.charAt(0) == '0' && (digits.charAt(1) == 'X' || digits.charAt(1) == 'x')) {
			radix = HEX;
			digits = digits.substring(2);
		}
		else if (digits.length() > 2 && digits.charAt(0) == '0'
				&& (digits.charAt(1) == 'B' || digits.charAt(1) == 'b')) {
			radix = BINARY;
			digits = digits.substring(2);
		}
		else if (digits.length() > 1 && digits.charAt(0) == '0') {
			radix = OCTAL;
			digits = digits.substring(1);
		}
		else
			radix = DECIMAL;
		if (digits.isEmpty() || digits.chars().anyMatch(c -> c >= ASCII_LIMIT || Character.digit(c, radix) < 0))
			return null;
		var leadingZeros = 0;
		while (leadingZeros < digits.length() && digits.charAt(leadingZeros) == '0')
			++leadingZeros;
		// no radix fits more significant digits than bits in a long, and BigInteger parses in quadratic time
		if (digits.length() - leadingZeros > LONG_BITS)
			return null;

		final var magnitude = new BigInteger(digits, radix);
		final var bits = isLong ? LONG_BITS : INT_BITS;
		if (radix == DECIMAL) {
			final var compared = magnitude.compareTo(BigInteger.ONE.shiftLeft(bits - 1));
			if (compared > 0 || compared == 0 && !negated)
				return null;
			return (negated ? magnitude.negate() : magnitude).longValue();
		}
		if (magnitude.bitLength() > bits)
			return null;
		final var value = magnitude.longValue();
		if (isLong)
			return negated ? -value : value;
		return (long) (negated ? -(int) value : (int) value);
	}

	@CheckReturnValue
	private static boolean isAsciiDigit(char c) {
		return c >= '0' && c <= '9';
	}

	private JavaNumericLiterals() {
	}
}