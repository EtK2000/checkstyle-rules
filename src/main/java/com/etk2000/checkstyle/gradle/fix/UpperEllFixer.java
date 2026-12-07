package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.LineText;

import java.util.List;

import javax.annotation.Nonnull;

class UpperEllFixer implements CheckstyleFixer {
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int start) {
		final var line = lines.get(lineIndex);
		if (start == line.length())
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);

		final var end = LineText.literalTokenEnd(line, start);
		final var suffixPos = end - 1;
		final var fixed = line.substring(0, suffixPos) + 'L' + line.substring(end);
		return new FixResult(lineIndex, lineIndex, List.of(fixed));
	}
}