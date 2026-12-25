package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import java.util.Arrays;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Which events of one fix pass still reach their fixer, and which are held back to the next pass
 * because an earlier fix in the pass changed the text they report. The pass hands every event to
 * {@link #holdsBack} in falling line then column order, and every fix it applies to {@link #landed}.
 * Statement splits follow all of those, again in falling order, each asking {@link #holdsBackSplit}
 * first.
 *
 * <p>Each applied fix records the original lines it rewrote or shifted, from its start down to the
 * line above its own event's: a later event there points into text that is no longer what it
 * reported. A fix that keeps the line count rewrites only its own range, while one that changes it
 * moves every line below that range too. Events run bottom-up and a fix only moves lines from its
 * own start on, so a line above every recorded span still means what it did. The fix's own line
 * ({@code staleLine}) has changed once a fix reaches it, and its later events (in falling column
 * order) are put off: another check's event may hang on text past its column (the initializer a
 * cast removal changed), and a rewrite spanning lines may land a different declaration there. Only
 * while every fix on the line was the same check ({@code openCheck}) editing just that line in place
 * does that check's next event stay open, if it points ahead of {@code staleFrom}, the first char
 * any of those fixes changed: a check's events on one line are separate constructs.
 */
final class PassGate {
	@CheckReturnValue
	private static int commonPrefixLength(@Nonnull String a, @Nonnull String b) {
		final var mismatch = Arrays.mismatch(a.toCharArray(), b.toCharArray());
		return mismatch < 0 ? a.length() : mismatch;
	}

	/** True when {@code line} falls in one of {@code spans}, each a first line mapped to its last. */
	@CheckReturnValue
	private static boolean insideAny(@Nonnull NavigableMap<Integer, Integer> spans, int line) {
		for (var end : spans.headMap(line, true).values()) {
			if (end >= line)
				return true;
		}
		return false;
	}

	private final TreeMap<Integer, Integer> replaced = new TreeMap<>(), rewritten = new TreeMap<>();
	private boolean deferred, passedThrough;
	private int firstShifted = Integer.MAX_VALUE, staleFrom, staleLine = -1, suppressedLine = -1;
	@Nullable
	private String openCheck;

	/** Whether an event was held back, so the text changed under it needs another pass. */
	@CheckReturnValue
	boolean deferred() {
		return deferred;
	}

	/** Whether {@code event}, which {@code checkName} reported and {@code fixer} would fix, waits for the next pass. */
	@CheckReturnValue
	boolean holdsBack(
			@Nonnull List<String> lines,
			@Nonnull AuditEvent event,
			@Nonnull String checkName,
			@Nonnull CheckstyleFixer fixer
	) {
		final var lineIndex = event.getLine() - 1;
		if (lineIndex == suppressedLine) {
			// after a prior delete, a blank line may shift into this position
			// (RedundantImport + UnusedImports double-fire: the first removes the
			// import, the second the leftover blank when it opens the file or doubles another)
			if (!passedThrough && lineIndex >= 0 && lineIndex < lines.size()
					&& LineDeletion.isDroppableBlank(lines, lineIndex)
					&& fixer instanceof LineDeleter)
				passedThrough = true;
			else {
				deferred = true;
				return true;
			}
		}
		else
			passedThrough = false;
		if (staleLine >= 0 && lineIndex == staleLine
				&& (!checkName.equals(openCheck)
						|| CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event) >= staleFrom)
				|| insideAny(rewritten, lineIndex)) {
			deferred = true;
			return true;
		}
		// whether an import is unused was judged on the text before this pass, and an event
		// put off to the next one may be what starts using it (PreferImport stripping a
		// qualified name back to the import's simple name)
		return deferred && fixer instanceof UnusedImportsFixer;
	}

	/**
	 * Whether a fix asking for {@code imports} waits for the next pass because an import the pass already
	 * queued ({@code passImports}) gives one of their simple names to another type: both imports
	 * together would not compile, and the next pass judges the fix against the one that landed.
	 */
	@CheckReturnValue
	boolean holdsBackImports(@Nonnull Set<String> passImports, @Nonnull Set<String> imports) {
		for (var fqn : imports) {
			if (fqn.startsWith(CheckstyleFixAction.STATIC_IMPORT_PREFIX))
				continue;
			final var simpleName = AstText.simpleName(fqn);
			for (var queued : passImports) {
				if (!queued.startsWith(CheckstyleFixAction.STATIC_IMPORT_PREFIX) && !queued.equals(fqn)
						&& AstText.simpleName(queued).equals(simpleName)) {
					deferred = true;
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Whether a statement split reported on line {@code lineIndex}, which the pass hands over after
	 * every other event and so out of falling line order, waits for the next pass: a fix in the pass
	 * rewrote that line in place, or changed the line count at or above it.
	 */
	@CheckReturnValue
	boolean holdsBackSplit(int lineIndex) {
		if (lineIndex < firstShifted && !insideAny(replaced, lineIndex))
			return false;
		deferred = true;
		return true;
	}

	/** Records {@code result}, applied for {@code checkName}'s event on line {@code lineIndex}, which read {@code eventLine} before it. */
	void landed(int lineIndex, @Nonnull String eventLine, @Nonnull String checkName, @Nonnull FixResult result) {
		final var keepsLineCount = result.replacement().size() == result.endLine() - result.startLine() + 1;
		if (keepsLineCount)
			replaced.merge(result.startLine(), result.endLine(), Math::max);
		else
			firstShifted = Math.min(firstShifted, result.startLine());
		final var rewrittenEnd = keepsLineCount ? Math.min(result.endLine(), lineIndex - 1) : lineIndex - 1;
		if (rewrittenEnd >= result.startLine())
			rewritten.merge(result.startLine(), rewrittenEnd, Math::max);
		// suppress the next violation whose lineIndex falls past the replacement range
		// after an actual deletion, since that line belongs to content that shifted up
		suppressedLine = result.endLine() >= result.startLine()
				&& lineIndex >= result.startLine() + result.replacement().size()
				? lineIndex : -1;
		if (suppressedLine == lineIndex)
			staleLine = -1;
		else if (result.startLine() <= lineIndex) {
			final var inPlace = result.startLine() == lineIndex && result.endLine() == lineIndex
					&& result.replacement().size() == 1;
			// a later fix on the line only ever comes from openCheck at a column ahead of
			// staleFrom, and the events after it are further left still, so its own change
			// point is the only one they can reach
			staleFrom = inPlace ? commonPrefixLength(eventLine, result.replacement().getFirst()) : 0;
			if (staleLine != lineIndex) {
				staleLine = lineIndex;
				openCheck = inPlace ? checkName : null;
			}
			else if (!inPlace)
				openCheck = null;
		}
	}
}