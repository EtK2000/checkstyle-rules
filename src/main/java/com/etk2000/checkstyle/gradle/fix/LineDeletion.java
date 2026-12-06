package com.etk2000.checkstyle.gradle.fix;

import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Shared helper for fixers that delete a range of lines. When the deletion
 * would leave a double blank line (blanks both above the start and below the
 * end), one of the adjacent blanks is dropped with the range so the resulting
 * file collapses cleanly. A range that is empty or runs off the buffer is a
 * caller bug, so it throws rather than answering.
 */
final class LineDeletion {
	@CheckReturnValue
	@Nonnull
	static FixResult deleteRange(@Nonnull List<String> lines, int startLine, int endLine) {
		return deleteRange(lines, startLine, endLine, Set.of());
	}

	@CheckReturnValue
	@Nonnull
	static FixResult deleteRange(
			@Nonnull List<String> lines,
			int startLine,
			int endLine,
			@Nonnull Set<String> importsToAdd
	) {
		if (startLine < 0 || endLine < startLine || endLine >= lines.size())
			throw new IllegalArgumentException("lines " + startLine + ".." + endLine + " are not a range of a " + lines.size() + "-line buffer");
		if (startLine > 0 && endLine + 1 < lines.size()
				&& lines.get(startLine - 1).isBlank()
				&& lines.get(endLine + 1).isBlank())
			return new FixResult(startLine, endLine + 1, List.of(), importsToAdd);
		return new FixResult(startLine, endLine, List.of(), importsToAdd);
	}
}