package com.etk2000.checkstyle.gradle.fix;

import java.util.List;

import javax.annotation.Nonnull;

class TrailingWhitespaceFixer implements CheckstyleFixer {
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		if (lineIndex < 0 || lineIndex >= lines.size())
			return new SkipResult(SkipMessages.FIX_BOUNDS);

		final var line = lines.get(lineIndex);
		final var stripped = line.stripTrailing();
		if (stripped.equals(line))
			return new SkipResult(SkipMessages.FIX_NO_TARGET);
		return new FixResult(lineIndex, lineIndex, List.of(stripped));
	}
}