package com.etk2000.checkstyle.gradle.fix;

import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Shared helper for fixers that delete a range of lines. When the deletion
 * would leave a double blank line (blanks both above the start and below the
 * end), one of the adjacent blanks is dropped with the range so the resulting
 * file collapses cleanly.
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
		if (startLine > 0 && endLine + 1 < lines.size()
				&& lines.get(startLine - 1).isBlank()
				&& lines.get(endLine + 1).isBlank())
			return new FixResult(startLine, endLine + 1, List.of(), importsToAdd);
		return new FixResult(startLine, endLine, List.of(), importsToAdd);
	}

	/**
	 * Whether the empty line at {@code index} can go without taking away the only blank between two
	 * pieces of code: it opens the file, or a blank line sits right above or below it.
	 */
	@CheckReturnValue
	static boolean isDroppableBlank(@Nonnull List<String> lines, int index) {
		return lines.get(index).isEmpty()
				&& (index == 0 || lines.get(index - 1).isBlank()
						|| index + 1 < lines.size() && lines.get(index + 1).isBlank());
	}
}