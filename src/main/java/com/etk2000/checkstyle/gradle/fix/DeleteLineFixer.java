package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.ImportLine;
import com.etk2000.checkstyle.JavaLineScanner;

import java.util.List;

import javax.annotation.Nonnull;

/**
 * Fixer for {@code RedundantImportCheck}. Removes the import statement at the violation. A line
 * holding nothing else, or only a comment that opens and closes on it, is deleted whole; anything
 * else sharing the line (another import, the {@code package} statement, the end or start of a block
 * comment spanning lines) stays where it is. An import that does not end on its own line is refused.
 *
 * <p>Implements {@link LineDeleter} so a same-line cross-fixer delete cascade can sweep the residual
 * blank line via the {@code suppressedLine} pass-through, which arrives here as an empty line, and
 * only when {@link LineDeletion#isDroppableBlank} allows it.
 */
class DeleteLineFixer implements CheckstyleFixer, LineDeleter {
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var rawLine = lines.get(lineIndex);
		if (rawLine.isEmpty())
			return LineDeletion.deleteRange(lines, lineIndex, lineIndex);

		final var entryState = FixerAst.entryState(lines, lineIndex);
		final var masked = JavaLineScanner.stripCommentsAndStrings(rawLine, entryState);
		final var start = masked.lastIndexOf(';', column - 1) + 1;
		final var end = masked.indexOf(';', start);
		if (end < 0 || ImportLine.parse(masked.substring(start, end + 1)) == null)
			return new SkipResult(SkipMessages.REDUNDANT_IMPORT_SKIP_MALFORMED);

		final var keyword = masked.indexOf("import", start);
		final var before = rawLine.substring(0, keyword);
		final var after = rawLine.substring(end + 1);
		// a comment that opens and closes on this line annotates the import and goes with it, but one
		// that runs on from or into another line has its other half there
		if ((masked.substring(0, keyword) + masked.substring(end + 1)).isBlank()
				&& !entryState.inMultilineLiteral()
				&& !JavaLineScanner.stateAfter(rawLine, entryState).inMultilineLiteral())
			return LineDeletion.deleteRange(lines, lineIndex, lineIndex);

		final String kept;
		if (before.isBlank())
			kept = before + after.stripLeading();
		else if (after.isBlank())
			kept = before.stripTrailing();
		else
			kept = before.stripTrailing() + " " + after.stripLeading();
		return new FixResult(lineIndex, lineIndex, List.of(kept));
	}
}