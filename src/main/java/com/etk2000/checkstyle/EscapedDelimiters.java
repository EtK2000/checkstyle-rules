package com.etk2000.checkstyle;

import com.etk2000.checkstyle.JavaStringLiterals.Unit;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Finds source whose comments and literals start or end elsewhere for javac than for a reader that
 * takes a unicode escape as plain text, as Checkstyle and the fixers do. javac translates the
 * escapes first (JLS 3.3), so one can end a comment or a literal early, or keep one open.
 */
public final class EscapedDelimiters {
	/** The offsets one comment or literal takes up in the source. */
	private record Extent(int start, int end) {}

	private static final String BLOCK_COMMENT_CLOSER = "*/", BLOCK_COMMENT_OPENER = "/*", LINE_COMMENT_OPENER = "//",
			TEXT_BLOCK_DELIMITER = "\"\"\"";

	/**
	 * The index past the comment or literal {@code units} open at {@code from}, or {@code from} when
	 * none opens there. One left open runs to the end.
	 */
	@CheckReturnValue
	private static int endFrom(@Nonnull List<Unit> units, int from) {
		if (startsWith(units, from, LINE_COMMENT_OPENER)) {
			var end = from;
			while (end < units.size() && !isLineTerminator(units.get(end).value()))
				++end;
			return end;
		}
		if (startsWith(units, from, BLOCK_COMMENT_OPENER)) {
			for (var i = from + BLOCK_COMMENT_OPENER.length(); i < units.size(); ++i) {
				if (startsWith(units, i, BLOCK_COMMENT_CLOSER))
					return i + BLOCK_COMMENT_CLOSER.length();
			}
			return units.size();
		}

		final var quote = units.get(from).value();
		if (quote != '"' && quote != '\'')
			return from;
		final var isTextBlock = startsWith(units, from, TEXT_BLOCK_DELIMITER);
		final var delimiter = isTextBlock ? TEXT_BLOCK_DELIMITER : String.valueOf(quote);
		var i = from + delimiter.length();
		while (i < units.size()) {
			if (startsWith(units, i, delimiter))
				return i + delimiter.length();
			final var value = units.get(i).value();
			if (!isTextBlock && isLineTerminator(value))
				return i;
			i += value == '\\' ? 2 : 1;
		}
		return units.size();
	}

	@CheckReturnValue
	@Nonnull
	private static List<Extent> extentsOf(@Nonnull List<Unit> units) {
		final var extents = new ArrayList<Extent>();
		var i = 0;
		while (i < units.size()) {
			final var end = endFrom(units, i);
			if (end == i) {
				++i;
				continue;
			}
			extents.add(new Extent(units.get(i).start(), units.get(end - 1).end()));
			i = end;
		}
		return extents;
	}

	/**
	 * Whether some comment or literal of {@code lines} starts or ends elsewhere once the unicode
	 * escapes are translated. A malformed escape, which javac rejects, answers false.
	 */
	@CheckReturnValue
	public static boolean hideCode(@Nonnull List<String> lines) {
		if (lines.stream().noneMatch(line -> line.contains("\\u")))
			return false;
		final var source = String.join("\n", lines);
		final var translated = JavaStringLiterals.unitsOf(source);
		if (translated == null)
			return false;
		final var written = new ArrayList<Unit>(source.length());
		for (var i = 0; i < source.length(); ++i)
			written.add(new Unit(source.charAt(i), i, i + 1));
		return !extentsOf(translated).equals(extentsOf(written));
	}

	@CheckReturnValue
	private static boolean isLineTerminator(char c) {
		return c == '\n' || c == '\r';
	}

	@CheckReturnValue
	private static boolean startsWith(@Nonnull List<Unit> units, int from, @Nonnull String text) {
		if (from + text.length() > units.size())
			return false;
		for (var i = 0; i < text.length(); ++i) {
			if (units.get(from + i).value() != text.charAt(i))
				return false;
		}
		return true;
	}

	private EscapedDelimiters() {
	}
}