package com.etk2000.checkstyle.gradle.fix;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** The fixer sub-test {@link StandardFixerCases#casesFor} gives a slice after its {@code violations} one. */
enum FixRoute {
	FIX,
	FIX_MULTI,
	FIX_MULTI_SKIP,
	FIX_SKIP,
	IMPORTS_UNCHANGED,
	NONE;

	@CheckReturnValue
	@Nonnull
	static FixRoute of(boolean hasFixer, int violationLines, boolean hasSkipReason) {
		if (!hasFixer)
			return NONE;
		if (violationLines == 0)
			return IMPORTS_UNCHANGED;
		if (violationLines == 1)
			return hasSkipReason ? FIX_SKIP : FIX;
		return hasSkipReason ? FIX_MULTI_SKIP : FIX_MULTI;
	}

	/** Only a one-line slice reads {@code // multi-fix-expected}: a multi-line one is always swept to a fixed point. */
	@CheckReturnValue
	boolean readsMultiFixDirective() {
		return this == FIX;
	}

	@CheckReturnValue
	boolean readsSkipReason() {
		return this == FIX_MULTI_SKIP || this == FIX_SKIP;
	}
}