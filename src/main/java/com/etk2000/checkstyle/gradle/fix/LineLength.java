package com.etk2000.checkstyle.gradle.fix;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Shared project-wide tab width and line-length budget. {@link #TAB_WIDTH} is the
 * single source of truth for tab-expansion in this project.
 */
public final class LineLength {
	public static final int DEFAULT_MAX_LINE_LENGTH = 120;
	public static final int TAB_WIDTH = 4;
	private static final Pattern POSITIVE_INT = Pattern.compile("[1-9]\\d*");
	/** The config property, and the property of each check that measures a line, the limit is set through. */
	public static final String MAX_LINE_LENGTH_PROPERTY = "maxLineLength";

	/** The line limit the current fix run was configured with, {@link #DEFAULT_MAX_LINE_LENGTH} outside one. */
	@CheckReturnValue
	public static int max() {
		return FixContext.getMaxLineLength();
	}

	/**
	 * {@code text} as a line limit: a positive integer written in plain decimal digits, without a
	 * sign or a leading zero, no greater than {@link Integer#MAX_VALUE}.
	 *
	 * @throws IllegalArgumentException when {@code text} is anything else
	 */
	@CheckReturnValue
	public static int parseMaxLineLength(@Nonnull String text) {
		if (POSITIVE_INT.matcher(text).matches()) {
			try {
				return Integer.parseInt(text);
			}
			catch (NumberFormatException ignored) {
			}
		}
		throw new IllegalArgumentException(MAX_LINE_LENGTH_PROPERTY + " must be a positive integer, got " + text);
	}

	/** The width of {@code line} with tabs expanded, counting a supplementary character as one column. */
	@CheckReturnValue
	public static int tabExpandedLength(@Nonnull String line) {
		var len = 0;
		for (var i = 0; i < line.length(); i += Character.charCount(line.codePointAt(i))) {
			if (line.charAt(i) == '\t')
				len += TAB_WIDTH - (len % TAB_WIDTH);
			else
				++len;
		}
		return len;
	}

	/**
	 * Renders a comma-separated declarator list as one line ({@code prefix +
	 * names joined by ", " + suffix}) when it fits within the configured line limit,
	 * otherwise wraps overflowing names onto continuation lines indented by
	 * {@code contIndent} (each non-final wrapped line ends in a comma).
	 */
	@CheckReturnValue
	@Nonnull
	static List<String> wrapFieldList(
			@Nonnull String prefix, @Nonnull List<String> names, @Nonnull String suffix, @Nonnull String contIndent
	) {
		final var wrapped = new ArrayList<String>();
		var line = new StringBuilder(prefix);
		for (var i = 0; i < names.size(); ++i) {
			final var name = names.get(i);
			final var isLast = i == names.size() - 1;
			if (i == 0)
				line.append(name);
			else {
				final var withName = line + ", " + name;
				if (tabExpandedLength(withName + (isLast ? suffix : ",")) > max()) {
					wrapped.add(line + ",");
					line = new StringBuilder(contIndent + name);
				}
				else
					line = new StringBuilder(withName);
			}
			if (isLast)
				wrapped.add(line + suffix);
		}
		return wrapped;
	}
}