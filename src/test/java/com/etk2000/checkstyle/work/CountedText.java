package com.etk2000.checkstyle.work;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * {@code text} as a regex reads it, each character read adding one to {@link WorkCounter#count}, so the
 * characters a pattern backtracks over count again.
 */
record CountedText(@Nonnull CharSequence text) implements CharSequence {
	@CheckReturnValue
	@Override
	public char charAt(int index) {
		++WorkCounter.count;
		return text.charAt(index);
	}

	@CheckReturnValue
	@Override
	public int length() {
		return text.length();
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public CharSequence subSequence(int start, int end) {
		return text.subSequence(start, end);
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public String toString() {
		return text.toString();
	}
}