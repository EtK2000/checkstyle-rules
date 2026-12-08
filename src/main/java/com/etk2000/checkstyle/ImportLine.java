package com.etk2000.checkstyle;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Parsed form of a single Java {@code import} statement: the imported name
 * ({@link #fqn}, with any trailing {@code .*} removed), whether it is a
 * {@code static} import, and whether it was a {@code .*} wildcard.
 *
 * <p>{@link #parse} operates on a line that has ALREADY been stripped of
 * comments. Each fixer strips with its own comment-awareness (single-line
 * {@code LambdaCallParser.stripComment} vs. text-block-aware
 * {@code FqnResolver.stripCommentsForClassification}), so the shared parser
 * stays out of that decision. It accepts any single {@code import}/{@code import
 * static} statement terminated by {@code ;}, tolerating the whitespace the JLS
 * permits inside a qualified name ({@code import java . util . List ;}) by
 * collapsing it, and non-ASCII identifiers. A missing {@code ;}, an internal
 * {@code ;}, trailing tokens after the {@code ;}, or an empty name yields
 * {@code null}. Segment-level validity is left to callers (they split on the
 * last {@code .} and guard degenerate names themselves).
 *
 * <p>The name group is anchored to start and end with a character that is
 * neither whitespace nor {@code ;} ({@code [^;\s](?:[^;]*[^;\s])?}) so the
 * trailing {@code \s*;} owns the whitespace unambiguously and a doubled
 * {@code ;;} cannot end the name; a lazy {@code [^;]+?} there would backtrack
 * quadratically on an {@code import} line that is all whitespace with no
 * {@code ;} (reachable, since some callers parse every line of a file).
 */
public record ImportLine(@Nonnull String fqn, boolean staticImport, boolean wildcard) {
	private static final Pattern IMPORT_PATTERN = Pattern.compile(
			"^\\s*import\\s+(static\\s+)?([^;\\s](?:[^;]*[^;\\s])?)\\s*;\\s*$"
	);
	private static final Pattern WHITESPACE = Pattern.compile("\\s+");
	private static final String IMPORT = "import";

	/**
	 * Every import {@code lines} declare, read a statement at a time rather than a line at a time, so an
	 * import sharing its line with another statement ({@code package p; import a.B;},
	 * {@code import a.B; import a.C;}, {@code import a.B;;}) or wrapped across lines counts too, and
	 * one in a comment or string does not. The imports end where the first type declaration opens its
	 * body, so {@code lines} may stop anywhere past that.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<ImportLine> declaredIn(@Nonnull List<String> lines) {
		final var declared = new ArrayList<ImportLine>();
		for (var statement : String.join("\n", JavaLineScanner.maskAll(lines)).split(";")) {
			final var stripped = statement.strip();
			if (stripped.indexOf('{') >= 0)
				break;
			if (!LineText.startsWithSeparatedWord(stripped, IMPORT))
				continue;
			final var parsed = parse(stripped + ";");
			if (parsed != null)
				declared.add(parsed);
		}
		return declared;
	}

	@CheckReturnValue
	@Nullable
	public static ImportLine parse(@Nonnull String strippedLine) {
		final var matcher = IMPORT_PATTERN.matcher(strippedLine);
		if (!matcher.matches())
			return null;
		final var staticImport = matcher.group(1) != null;
		var fqn = WHITESPACE.matcher(matcher.group(2)).replaceAll("");
		final var wildcard = fqn.endsWith(".*");
		if (wildcard)
			fqn = fqn.substring(0, fqn.length() - 2);
		return new ImportLine(fqn, staticImport, wildcard);
	}
}