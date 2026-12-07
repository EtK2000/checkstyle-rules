package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.LineText;

import java.util.List;

import javax.annotation.Nonnull;

class RedundantModifierFixer implements CheckstyleFixer {
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int start) {
		final var line = lines.get(lineIndex);
		if (start == line.length())
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);

		var end = LineText.identEnd(line, start);
		while (end < line.length() && (line.charAt(end) == ' ' || line.charAt(end) == '\t'))
			++end;

		final var fixed = line.substring(0, start) + line.substring(end);
		if (fixed.isBlank())
			return new FixResult(lineIndex, lineIndex, List.of());
		return new FixResult(lineIndex, lineIndex, List.of(fixed));
	}
}