package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The code a {@link ReflectionUtil} member lookup answers for: the package it sits in, {@code ""}
 * for the default package, when {@code known}, or {@link #UNKNOWN} when that cannot be told.
 */
record Caller(@Nonnull String packageName, boolean known) {
	static final Caller UNKNOWN = new Caller("", false);

	/** A caller in {@code packageName}, null for the default package. */
	@CheckReturnValue
	@Nonnull
	static Caller in(@Nullable String packageName) {
		return new Caller(packageName == null ? "" : packageName, true);
	}

	/** Whether this caller is known to sit in the package of {@code owner}. */
	@CheckReturnValue
	boolean inPackageOf(@Nonnull Class<?> owner) {
		return known && owner.getPackageName().equals(packageName);
	}
}