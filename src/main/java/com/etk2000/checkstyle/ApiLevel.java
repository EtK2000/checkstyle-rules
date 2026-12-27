package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Where an API a check suggests first exists: the Android API level, and the Java release
 * ({@code javac --release}) it was added in.
 */
record ApiLevel(int minSdk, int javaRelease) {
	/** The level where both this API and {@code other} exist: the later of each component. */
	@CheckReturnValue
	@Nonnull
	ApiLevel max(@Nonnull ApiLevel other) {
		return new ApiLevel(Math.max(minSdk, other.minSdk), Math.max(javaRelease, other.javaRelease));
	}
}