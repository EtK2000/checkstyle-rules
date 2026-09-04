package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** One {@link DocLint} finding: the 1-based line it sits on, the rule's id and what is wrong. */
record DocProblem(int line, @Nonnull String rule, @Nonnull String message) {
	@CheckReturnValue
	@Nonnull
	@Override
	public String toString() {
		return line + " [" + rule + "] " + message;
	}
}