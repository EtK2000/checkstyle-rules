package com.etk2000.checkstyle.gradle.fix;

import java.util.List;

import javax.annotation.Nonnull;

interface CheckstyleFixer {
	/**
	 * Returns the fix for the violation at {@code (lineIndex, column)}, or a
	 * {@link SkipResult} with a non-null reason when the fix cannot be applied.
	 * {@code column} is an index into the line's chars, converted once by the pipeline
	 * ({@link CheckstyleFixAction#eventCharIndex}), so it indexes the line directly; a fixer
	 * matching it against an AST position, which counts code points, converts it back with
	 * {@code LineText.columnOfCharIndex}.
	 * Must never return {@code null}; every can't-fix branch must produce a
	 * {@code SkipResult} so {@code // skip-reason:} directives in test slices
	 * can verify the exact reason text.
	 *
	 * <p>May throw. A classifier that fails is a bug rather than a refusal, and {@link FixerAst}
	 * lets such a throw travel instead of degrading it to a skip that reads like "nothing at that
	 * position". A driver must report such a throw as {@link SkipMessages#FIX_ERROR} instead of
	 * letting it end the run, and must let {@link FixBrokeParseError} through.
	 */
	@Nonnull
	FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column);
}