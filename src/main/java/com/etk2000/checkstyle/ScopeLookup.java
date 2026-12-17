package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * What a {@link VariableScope} lookup found: a binding of the name, none, or no answer because a
 * class the answer depends on cannot be read.
 */
public enum ScopeLookup {
	ABSENT,
	FOUND,
	UNKNOWN;

	/** What looking up either of two names found: FOUND when one binds, UNKNOWN when one may, ABSENT otherwise. */
	@CheckReturnValue
	@Nonnull
	public static ScopeLookup anyOf(@Nonnull ScopeLookup first, @Nonnull ScopeLookup second) {
		if (first == FOUND || second == FOUND)
			return FOUND;
		return first == UNKNOWN || second == UNKNOWN ? UNKNOWN : ABSENT;
	}
}