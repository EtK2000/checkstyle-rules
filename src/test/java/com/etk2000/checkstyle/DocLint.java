package com.etk2000.checkstyle;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The mechanical rules of the {@code writing-docs} skill, one static method per rule so each can be
 * tested alone. Paths are repo-relative, and a doc's text has its lines split on {@code \n}.
 */
final class DocLint {
	static final char EMDASH = 0x2014;
	static final int MAX_LINE_LENGTH = 110;
	static final String FALSE_NEGATIVES = "'Known limitation:' paragraphs, "
			+ "or '## Not flagged by check (false negatives)' for a table";
	private static final Map<String, String> BANNED_HEADINGS = Map.ofEntries(
			Map.entry("Fixer-side skips", "'## Not supported'"),
			Map.entry("Known limitations", FALSE_NEGATIVES),
			Map.entry("Missed by check", FALSE_NEGATIVES),
			Map.entry("Patterns deliberately not flagged", "'## Not flagged by check (<qualifier>)'"),
			Map.entry("Reported but not fixed", "'## Not supported'")
	);
	private static final Path AUTO_FIX_INDEX = Path.of("docs", "auto-fix-coverage.md");
	private static final Path COVERAGE_DIR = Path.of("docs", "coverage");
	private static final Path GAPS_DIR = Path.of("docs", "gaps");
	private static final Path README = Path.of("README.md");
	private static final Path TODO_DIR = Path.of("docs", "todo");
	private static final Pattern LINK = Pattern.compile("!?\\[[^\\]]*\\]\\(([^)\\s]*)(?:\\s+\"[^\"]*\")?\\)");
	private static final Pattern NOT_A_FIX =
			Pattern.compile("n/a|(?:No|Skipped|Deferred|Not reported|Not flagged)(?:(?:[,:;]| \\().*)?");
	private static final Pattern NOT_FLAGGED = Pattern.compile("## Not flagged by check \\(.*\\S.*\\)");
	private static final Pattern NOT_SUPPORTED = Pattern.compile("## Not supported(?: \\(.*\\S.*\\))?");
	private static final Pattern REFERENCE_DEFINITION = Pattern.compile("^ {0,3}\\[[^\\]]+\\]:\\s*(\\S+)");
	private static final Pattern SCHEME = Pattern.compile("^[A-Za-z][A-Za-z0-9+.-]*:");
	private static final Pattern TITLE = Pattern.compile("# [A-Z][A-Za-z0-9]*(?:Check|Fixer) (?:auto-fix )?coverage");
	private static final Pattern TOPIC_LIST = Pattern.compile("[a-z0-9]+(?:, [a-z0-9]+)*,?");
	static final String COVERAGE_HEADING = "## Per-check coverage";
	static final String FOOTER = "Part of [auto-fix coverage](../auto-fix-coverage.md).";
	static final String NOT_FLAGGED_MESSAGE = "must be '## Not flagged by check (<qualifier>)'";
	static final String NOT_SUPPORTED_MESSAGE = "must be '## Not supported' or '## Not supported (<qualifier>)'";
	static final String SUPPORTED_HEADING = "## Supported (auto-fixable)";
	static final String SUPPORTED_MESSAGE = "must be '" + SUPPORTED_HEADING + "'";
	static final String SUPPORTED_OUTCOME_MESSAGE = "row under '## Supported' is not a fix (n/a, No, Skipped, Deferred, Not reported, "
			+ "Not flagged); move it to '## Not supported' or '## Not flagged by check (...)'";
	static final String TABLE_HEADING_MESSAGE = "table before the first '## ' heading";
	static final String TITLE_MESSAGE = "first line must be '# <Name>Check auto-fix coverage', or Fixer for a shared fixer, "
			+ "or '# <Name>Check coverage' for a check with no fixer";

	/** Every occurrence of a TokenTypes constant name not reached through a {@code .}, so {@code Class.IDENT} passes. */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> astTokens(@Nonnull List<String> lines, @Nonnull Pattern tokenNames) {
		return matches(lines, tokenNames, "ast-token", "AST token name: ");
	}

	@CheckReturnValue
	private static int closingTicks(@Nonnull String line, int from, int count) {
		var i = from;
		while (i < line.length()) {
			if (line.charAt(i) != '`') {
				++i;
				continue;
			}
			final var start = i;
			while (i < line.length() && line.charAt(i) == '`')
				++i;
			if (i - start == count)
				return start;
		}
		return -1;
	}

	/**
	 * The comma-separated topic list under the index's {@code ## Per-check coverage} heading against
	 * {@code topics}, the base names of the coverage docs: one missing from the list, one listed with no
	 * doc, and one listed twice are reported.
	 */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> coverageIndex(@Nonnull List<String> indexLines, @Nonnull Set<String> topics) {
		var heading = -1;
		for (var i = 0; i < indexLines.size() && heading < 0; ++i) {
			if (indexLines.get(i).startsWith(COVERAGE_HEADING))
				heading = i;
		}
		if (heading < 0)
			return List.of(new DocProblem(1, "coverage-index", "no '" + COVERAGE_HEADING + "' section"));
		final var problems = new ArrayList<DocProblem>();
		final var listed = new HashSet<String>();
		for (var i = heading + 1; i < indexLines.size() && !indexLines.get(i).startsWith("## "); ++i) {
			if (!TOPIC_LIST.matcher(indexLines.get(i)).matches())
				continue;
			for (var topic : indexLines.get(i).split(",")) {
				final var name = topic.strip();
				if (name.isEmpty())
					continue;
				if (!listed.add(name))
					problems.add(new DocProblem(i + 1, "coverage-index", "listed twice: " + name));
				else if (!topics.contains(name)) {
					problems.add(new DocProblem(
							i + 1, "coverage-index", "no docs/coverage/" + name + ".md for listed topic: " + name
					));
				}
			}
		}
		for (var topic : new TreeSet<>(topics)) {
			if (!listed.contains(topic)) {
				problems.add(new DocProblem(
						heading + 1, "coverage-index", "docs/coverage/" + topic + ".md is not listed"
				));
			}
		}
		return problems;
	}

	@CheckReturnValue
	@Nonnull
	static List<DocProblem> emdashes(@Nonnull List<String> lines) {
		final var problems = new ArrayList<DocProblem>();
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			for (var at = line.indexOf(EMDASH); at >= 0; at = line.indexOf(EMDASH, at + 1))
				problems.add(new DocProblem(i + 1, "emdash", "emdash at column " + (at + 1)));
		}
		return problems;
	}

	/** An empty file, a CR anywhere, and a trailing newline; the first CR alone is reported. */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> endOfFile(@Nonnull String text) {
		if (text.isEmpty())
			return List.of(new DocProblem(1, "empty-file", "file is empty"));
		final var problems = new ArrayList<DocProblem>();
		final var cr = text.indexOf('\r');
		if (cr >= 0)
			problems.add(new DocProblem(lineOf(text, cr), "line-ending", "CR line ending; use LF"));
		if (text.endsWith("\n")) {
			problems.add(new DocProblem(
					lineOf(text, text.length() - 1), "trailing-newline", "file ends with a newline"
			));
		}
		return problems;
	}

	/** Which lines are a fence marker or sit inside a fenced block; any line starting with ``` or ~~~ toggles. */
	@CheckReturnValue
	@Nonnull
	private static boolean[] fencedLines(@Nonnull List<String> lines) {
		final var fenced = new boolean[lines.size()];
		var inside = false;
		for (var i = 0; i < lines.size(); ++i) {
			final var trimmed = lines.get(i).strip();
			final var marker = trimmed.startsWith("```") || trimmed.startsWith("~~~");
			if (marker)
				inside = !inside;
			fenced[i] = marker || inside;
		}
		return fenced;
	}

	@CheckReturnValue
	@Nonnull
	static List<DocProblem> fixtureNames(@Nonnull List<String> lines, @Nonnull Pattern fixtureNames) {
		return matches(lines, fixtureNames, "fixture-name", "test-fixture type name: ");
	}

	@CheckReturnValue
	@Nonnull
	static List<DocProblem> footer(@Nonnull List<String> lines) {
		if (!lines.isEmpty() && FOOTER.equals(lines.getLast()))
			return List.of();
		return List.of(new DocProblem(Math.max(lines.size(), 1), "footer", "last line must be: " + FOOTER));
	}

	/** The family text of a {@code ## } heading, lowercased and with the spaces after {@code ##} dropped. */
	@CheckReturnValue
	@Nonnull
	private static String headingText(@Nonnull String heading) {
		return heading.substring("## ".length()).stripLeading().toLowerCase(Locale.ROOT);
	}

	/** A planning or audit doc, which is never a description of current behavior. */
	@CheckReturnValue
	static boolean isPlanningDoc(@Nonnull Path path) {
		final var fileName = path.getFileName();
		return path.startsWith(TODO_DIR) || path.startsWith(GAPS_DIR)
				|| fileName != null && fileName.toString().startsWith("TODO-");
	}

	/** Whether {@code path} is tracked, a directory counting when any tracked file sits under it. */
	@CheckReturnValue
	private static boolean isTracked(@Nonnull Path path, @Nonnull Set<Path> tracked) {
		if (tracked.contains(path))
			return true;
		for (var file : tracked) {
			if (file.startsWith(path))
				return true;
		}
		return false;
	}

	/** Each line outside a fenced block and outside a table that is longer than {@link #MAX_LINE_LENGTH} code points. */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> lineLength(@Nonnull List<String> lines) {
		final var fenced = fencedLines(lines);
		final var problems = new ArrayList<DocProblem>();
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			if (fenced[i] || line.startsWith("|"))
				continue;
			final var body = line.endsWith("\r") ? line.substring(0, line.length() - 1) : line;
			final var length = body.codePointCount(0, body.length());
			if (length > MAX_LINE_LENGTH) {
				problems.add(new DocProblem(
						i + 1, "line-length", "line is " + length + " code points, over " + MAX_LINE_LENGTH
				));
			}
		}
		return problems;
	}

	@CheckReturnValue
	private static int lineOf(@Nonnull String text, int offset) {
		var line = 1;
		for (var i = 0; i < offset; ++i) {
			if (text.charAt(i) == '\n')
				++line;
		}
		return line;
	}

	/** The rule a link target breaks, or null when it is fine or not a relative file link. */
	@CheckReturnValue
	@Nullable
	private static String linkProblem(@Nonnull Path dir, @Nonnull String target, @Nonnull Set<Path> tracked) {
		final var hash = target.indexOf('#');
		final var file = hash < 0 ? target : target.substring(0, hash);
		if (file.isEmpty() || SCHEME.matcher(file).find())
			return null;
		final Path resolved;
		try {
			resolved = dir.resolve(file).normalize();
		}
		catch (InvalidPathException e) {
			return "broken-link";
		}
		if (isPlanningDoc(resolved))
			return "planning-link";
		if (!Files.exists(resolved))
			return "broken-link";
		return isTracked(resolved, tracked) ? null : "untracked-link";
	}

	/**
	 * Each relative link outside code, inline or reference-style: one into a planning doc, one to a
	 * missing file, and one to a file git does not track are reported. URLs and same-page anchors are
	 * skipped.
	 */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> links(@Nonnull Path doc, @Nonnull List<String> lines, @Nonnull Set<Path> tracked) {
		final var problems = new ArrayList<DocProblem>();
		final var dir = doc.getParent() == null ? Path.of("") : doc.getParent();
		final var fenced = fencedLines(lines);
		for (var i = 0; i < lines.size(); ++i) {
			if (fenced[i])
				continue;
			final var prose = stripCodeSpans(lines.get(i));
			final var targets = new ArrayList<String>();
			final var link = LINK.matcher(prose);
			while (link.find())
				targets.add(link.group(1));
			final var definition = REFERENCE_DEFINITION.matcher(prose);
			if (definition.find())
				targets.add(definition.group(1));
			for (var target : targets) {
				final var problem = linkProblem(dir, target, tracked);
				if (problem != null)
					problems.add(new DocProblem(i + 1, problem, problem.replace('-', ' ') + ": " + target));
			}
		}
		return problems;
	}

	/** Every rule that applies to {@code doc}, by where it sits. */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> lint(
			@Nonnull Path doc,
			@Nonnull String text,
			@Nonnull Set<Path> tracked,
			@Nonnull Pattern tokenNames,
			@Nonnull Pattern fixtureNames
	) {
		final var problems = new ArrayList<>(endOfFile(text));
		final var lines = splitLines(text);
		final var coverage = doc.startsWith(COVERAGE_DIR);
		problems.addAll(emdashes(lines));
		problems.addAll(lineLength(lines));
		problems.addAll(links(doc, lines, tracked));
		if (coverage) {
			problems.addAll(footer(lines));
			problems.addAll(sectionHeadings(lines));
			problems.addAll(supportedOutcome(lines));
			problems.addAll(tableHeading(lines));
			problems.addAll(title(lines));
		}
		if (coverage || doc.equals(AUTO_FIX_INDEX))
			problems.addAll(astTokens(lines, tokenNames));
		if (coverage || doc.equals(AUTO_FIX_INDEX) || doc.equals(README))
			problems.addAll(fixtureNames(lines, fixtureNames));
		return problems;
	}

	@CheckReturnValue
	@Nonnull
	private static List<DocProblem> matches(
			@Nonnull List<String> lines, @Nonnull Pattern pattern, @Nonnull String rule, @Nonnull String prefix
	) {
		final var problems = new ArrayList<DocProblem>();
		for (var i = 0; i < lines.size(); ++i) {
			final var matcher = pattern.matcher(lines.get(i));
			while (matcher.find())
				problems.add(new DocProblem(i + 1, rule, prefix + matcher.group()));
		}
		return problems;
	}

	/** What is wrong with a {@code ## } heading, or null when it is no standard section's or matches its exact form. */
	@CheckReturnValue
	@Nullable
	private static String sectionHeadingMessage(@Nonnull String heading) {
		final var text = headingText(heading);
		for (var banned : BANNED_HEADINGS.entrySet()) {
			if (text.startsWith(banned.getKey().toLowerCase(Locale.ROOT)))
				return "'## " + banned.getKey() + "' is not a coverage heading; use " + banned.getValue();
		}
		if (text.startsWith("supported"))
			return SUPPORTED_HEADING.equals(heading) ? null : SUPPORTED_MESSAGE;
		if (text.startsWith("not supported"))
			return NOT_SUPPORTED.matcher(heading).matches() ? null : NOT_SUPPORTED_MESSAGE;
		if (text.startsWith("not flagged"))
			return NOT_FLAGGED.matcher(heading).matches() ? null : NOT_FLAGGED_MESSAGE;
		return null;
	}

	/**
	 * Each {@code ## } heading outside a fenced block that is a banned synonym, or that opens like a
	 * standard coverage section (Supported, Not supported, Not flagged, in any case) without matching
	 * its exact form.
	 */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> sectionHeadings(@Nonnull List<String> lines) {
		final var fenced = fencedLines(lines);
		final var problems = new ArrayList<DocProblem>();
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			if (fenced[i] || !line.startsWith("## "))
				continue;
			final var message = sectionHeadingMessage(line);
			if (message != null)
				problems.add(new DocProblem(i + 1, "section-heading", message));
		}
		return problems;
	}

	/** The cells of a table row, split on each {@code |} that a backslash does not escape. */
	@CheckReturnValue
	@Nonnull
	private static List<String> splitCells(@Nonnull String row) {
		final var cells = new ArrayList<String>();
		final var cell = new StringBuilder();
		for (var i = 0; i < row.length(); ++i) {
			final var c = row.charAt(i);
			if (c == '\\' && i + 1 < row.length() && row.charAt(i + 1) == '|') {
				cell.append("\\|");
				++i;
			}
			else if (c == '|') {
				cells.add(cell.toString());
				cell.setLength(0);
			}
			else
				cell.append(c);
		}
		cells.add(cell.toString());
		return cells;
	}

	/** The lines of {@code text}, a single trailing newline dropped so it is reported once, by {@link #endOfFile}. */
	@CheckReturnValue
	@Nonnull
	static List<String> splitLines(@Nonnull String text) {
		final var body = text.endsWith("\n") ? text.substring(0, text.length() - 1) : text;
		return List.of(body.split("\n", -1));
	}

	/** {@code line} with each closed code span blanked to a space; an unclosed run of backticks is literal text. */
	@CheckReturnValue
	@Nonnull
	static String stripCodeSpans(@Nonnull String line) {
		final var out = new StringBuilder();
		var i = 0;
		while (i < line.length()) {
			if (line.charAt(i) != '`') {
				out.append(line.charAt(i));
				++i;
				continue;
			}
			var end = i;
			while (end < line.length() && line.charAt(end) == '`')
				++end;
			final var close = closingTicks(line, end, end - i);
			if (close < 0) {
				out.append(line, i, end);
				i = end;
				continue;
			}
			out.append(' ');
			i = close + end - i;
		}
		return out.toString();
	}

	/**
	 * Each table body row under a {@code ## Supported} heading with a cell saying the pattern is not
	 * fixed. A table's first line is its header and its second the separator, so neither is a body row.
	 */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> supportedOutcome(@Nonnull List<String> lines) {
		final var fenced = fencedLines(lines);
		final var problems = new ArrayList<DocProblem>();
		var supported = false;
		var tableRow = 0;
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			if (fenced[i] || !line.startsWith("|")) {
				if (!fenced[i] && line.startsWith("## "))
					supported = headingText(line).startsWith("supported");
				tableRow = 0;
				continue;
			}
			++tableRow;
			if (supported && tableRow > 2
					&& splitCells(line).stream().anyMatch(cell -> NOT_A_FIX.matcher(cell.strip()).matches()))
				problems.add(new DocProblem(i + 1, "supported-outcome", SUPPORTED_OUTCOME_MESSAGE));
		}
		return problems;
	}

	/** Each table before the doc's first {@code ## } heading, reported at the table's first line. */
	@CheckReturnValue
	@Nonnull
	static List<DocProblem> tableHeading(@Nonnull List<String> lines) {
		final var fenced = fencedLines(lines);
		final var problems = new ArrayList<DocProblem>();
		var inTable = false;
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			if (!fenced[i] && line.startsWith("## "))
				break;
			final var row = !fenced[i] && line.startsWith("|");
			if (row && !inTable)
				problems.add(new DocProblem(i + 1, "table-heading", TABLE_HEADING_MESSAGE));
			inTable = row;
		}
		return problems;
	}

	@CheckReturnValue
	@Nonnull
	static List<DocProblem> title(@Nonnull List<String> lines) {
		if (!lines.isEmpty() && TITLE.matcher(lines.getFirst()).matches())
			return List.of();
		return List.of(new DocProblem(1, "title", TITLE_MESSAGE));
	}

	private DocLint() {
	}
}