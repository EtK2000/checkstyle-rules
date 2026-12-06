package com.etk2000.checkstyle.gradle.fix;

import java.util.List;

import javax.annotation.Nonnull;

/**
 * Fixes a trailing newline at end of file by deleting the trailing blank
 * line(s). The file is read via
 * {@link CheckstyleFixAction#splitPreservingTrailingNewline}, which represents
 * an end-of-file newline as a trailing blank line, so a lone trailing newline
 * is deleted the same way as multiple trailing blank lines, and a reported
 * file always ends with at least one. A buffer that ends in code has nothing to delete, so its
 * event is refused rather than answered with an empty edit.
 */
class TrailingNewlineFixer implements CheckstyleFixer {
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		var lastBlank = lines.size();
		while (lastBlank > 0 && lines.get(lastBlank - 1).isBlank())
			--lastBlank;
		if (lastBlank == lines.size())
			return new SkipResult(SkipMessages.FIX_NO_TARGET);
		return new FixResult(lastBlank, lines.size() - 1, List.of());
	}
}