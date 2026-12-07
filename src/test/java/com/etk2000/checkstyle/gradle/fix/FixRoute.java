package com.etk2000.checkstyle.gradle.fix;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** The fixer sub-test {@link StandardFixerCases#casesFor} gives a slice after its {@code violations} one. */
enum FixRoute {
	FIX,
	FIX_MULTI,
	FIX_MULTI_SKIP,
	FIX_SKIP,
	FIX_WARNINGS_ONLY,
	IMPORTS_UNCHANGED,
	NONE;

	/**
	 * A slice whose markers are all warnings gets {@link #FIX_WARNINGS_ONLY} whatever its skip reason, since the
	 * fix task only fixes errors.
	 */
	@CheckReturnValue
	@Nonnull
	static FixRoute of(boolean hasFixer, int violationLines, boolean warningsOnly, boolean hasSkipReason) {
		if (!hasFixer)
			return NONE;
		if (violationLines == 0)
			return IMPORTS_UNCHANGED;
		if (warningsOnly)
			return FIX_WARNINGS_ONLY;
		if (violationLines == 1)
			return hasSkipReason ? FIX_SKIP : FIX;
		return hasSkipReason ? FIX_MULTI_SKIP : FIX_MULTI;
	}

	/**
	 * Whether the slice's Fixed slice stays an expectation under this route. Only {@code fix-warnings-only} drops
	 * it: the other fix sub-tests compare against it, and {@code FullPipelineRegressionTest} does for a refused
	 * slice or a fixerless topic, but treats a slice with no error as a no-op.
	 */
	@CheckReturnValue
	boolean readsFixedSlice() {
		return this != FIX_WARNINGS_ONLY;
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