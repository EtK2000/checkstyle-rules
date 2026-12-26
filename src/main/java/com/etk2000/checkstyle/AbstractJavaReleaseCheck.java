package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;

/**
 * Base for checks that suggest a language feature or API missing below some Java release. Owns the
 * {@code javaRelease} property, the source level the checked project compiles at, so the gated checks
 * share one declaration.
 */
abstract class AbstractJavaReleaseCheck extends AbstractAstCheck {
	/**
	 * {@code javaRelease}, rejected when not positive rather than read as a correctly configured old
	 * one, which would silently disable every gated rule.
	 */
	@CheckReturnValue
	static int positiveJavaRelease(int javaRelease) {
		if (javaRelease < 1)
			throw new IllegalArgumentException("javaRelease must be a positive Java release, got " + javaRelease);

		return javaRelease;
	}

	private int javaRelease = Integer.MAX_VALUE;

	/** Whether the configured Java release is new enough to offer what release {@code required} added. */
	@CheckReturnValue
	protected final boolean javaReleaseAtLeast(int required) {
		return javaRelease >= required;
	}

	/** Called by Checkstyle via reflection when {@code javaRelease} is set in the config. */
	public final void setJavaRelease(int javaRelease) {
		this.javaRelease = positiveJavaRelease(javaRelease);
	}
}