package com.etk2000.checkstyle;

/**
 * Base for checks that suggest a language feature or API missing below some Java release. Makes
 * {@code javaRelease}, the source level the checked project compiles at, a config property, so the
 * gated checks share one declaration.
 */
abstract class AbstractJavaReleaseCheck extends AbstractAstCheck {
	/** Called by Checkstyle via reflection when {@code javaRelease} is set in the config. */
	public final void setJavaRelease(int javaRelease) {
		configureJavaRelease(javaRelease);
	}
}