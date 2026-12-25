package com.etk2000.checkstyle;

import com.etk2000.checkstyle.gradle.fix.LineLength;

import javax.annotation.CheckReturnValue;

/**
 * Base for checks that only report what fits, or is laid out for, the configured line limit.
 */
public abstract class AbstractLineLimitCheck extends AbstractAstCheck {
	private int maxLineLength = LineLength.DEFAULT_MAX_LINE_LENGTH;

	@CheckReturnValue
	protected final int maxLineLength() {
		return maxLineLength;
	}

	/** Called by Checkstyle via reflection when {@code maxLineLength} is set in the config. */
	public final void setMaxLineLength(int maxLineLength) {
		if (maxLineLength < 1)
			throw new IllegalArgumentException("maxLineLength must be positive, got " + maxLineLength);

		this.maxLineLength = maxLineLength;
	}
}