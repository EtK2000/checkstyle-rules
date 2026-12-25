package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.DocComments;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The comments of a file as its lines spell them, and which of them are tool directives.
 */
public final class SourceComments {
	/**
	 * One comment of a buffer, delimiters included, from its {@link DocComments#position start}
	 * to just past its end.
	 */
	public record Comment(long start, long end, @Nonnull String text) {}

	private static final List<String> COLUMN_DIRECTIVES =
			List.of("CHECKSTYLE.OFF", "CHECKSTYLE.ON", "CHECKSTYLE:OFF", "CHECKSTYLE:ON");
	private static final List<String> DIRECTIVES = List.of(
			"$NON-NLS-",
			"@formatter:",
			"CHECKSTYLE",
			"NOLINT",
			"NOPMD",
			"NOSONAR",
			"gitleaks:allow",
			"language=",
			"lgtm[",
			"noinspection",
			"spotless:"
	);
	private static final List<String> RANGE_DIRECTIVES = List.of(
			"@formatter:off",
			"@formatter:on",
			"CHECKSTYLE.OFF",
			"CHECKSTYLE.ON",
			"CHECKSTYLE:OFF",
			"CHECKSTYLE:ON",
			"spotless:off",
			"spotless:on"
	);
	private static final List<String> REGION_MARKERS =
			List.of("#endregion", "#region", "</editor-fold>", "<editor-fold", "endregion", "region");
	private static final Pattern DIRECTIVE_WORDS = Pattern.compile("(?i)falls?[ -]?thr(?:u|ough)|\\bnosem(?:grep)?\\b");
	private static final Pattern LINE_COUNT = Pattern.compile("\\b(?i:next|for)\\s+[+-]?\\d+\\s+(?i:lines?)\\b");
	private static final String LINE_COUNT_MARKER = "CHECKSTYLE";
	private static final String STATEMENT_DIRECTIVE = "noinspection";

	/**
	 * {@code comment}'s text without its delimiters, the extra stars of a {@code /**} opener, or
	 * the whitespace around it.
	 */
	@CheckReturnValue
	@Nonnull
	public static String body(@Nonnull String comment) {
		if (comment.startsWith("//"))
			return comment.substring(2).strip();
		// a block comment listed line by line can hold a line shorter than its delimiters
		var start = Math.min(2, comment.length());
		final var end = Math.max(start, comment.length() - 2);
		while (start < end && comment.charAt(start) == '*')
			++start;
		return comment.substring(start, end).strip();
	}

	/** The index of the first of {@code comments}, in source order, that starts at or past {@code position}. */
	@CheckReturnValue
	public static int commentsFrom(@Nonnull List<Comment> comments, long position) {
		var low = 0;
		var high = comments.size();
		while (low < high) {
			final var mid = (low + high) >>> 1;
			if (comments.get(mid).start() < position)
				low = mid + 1;
			else
				high = mid;
		}
		return low;
	}

	/**
	 * True when {@code comment} is a Checkstyle suppression comment counting lines:
	 * {@code CHECKSTYLE} followed by {@code NEXT} or {@code FOR}, the count, optionally signed, and
	 * {@code LINE} or {@code LINES}, the words in any case
	 * ({@code // CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES}, {@code // CHECKSTYLE SUPPRESS X FOR -1 LINES}).
	 */
	@CheckReturnValue
	private static boolean countsLines(@Nonnull String comment) {
		final var marker = comment.indexOf(LINE_COUNT_MARKER);
		return marker >= 0 && LINE_COUNT.matcher(comment).find(marker + LINE_COUNT_MARKER.length());
	}

	/** True when one of {@code comments} {@linkplain #countsLines counts lines}, whatever the count. */
	@CheckReturnValue
	public static boolean holdsLineCount(@Nonnull List<Comment> comments) {
		for (var comment : comments) {
			if (countsLines(comment.text()))
				return true;
		}
		return false;
	}

	/** Whether {@code comment} is a directive by {@link #isDirective} or {@link #isRangeDirective}. */
	@CheckReturnValue
	public static boolean isAnyDirective(@Nonnull String comment) {
		return isDirective(comment) || isRangeDirective(comment);
	}

	/** True when the source from {@code from} up to {@code to} is whitespace. */
	@CheckReturnValue
	public static boolean isBlank(@Nonnull LineColumns lines, long from, long to) {
		final var fromLine = DocComments.line(from);
		final var toLine = DocComments.line(to);
		for (var l = fromLine; l <= toLine && to > from; ++l) {
			final var source = lines.lines().get(l - 1);
			final var end = l == toLine ? lines.charIndex(l, (int) to) : source.length();
			for (var i = l == fromLine ? lines.charIndex(l, (int) from) : 0; i < end; ++i) {
				if (!Character.isWhitespace(source.charAt(i)))
					return false;
			}
		}
		return true;
	}

	/**
	 * Whether {@code comment} holds a tag Checkstyle's {@code SuppressionCommentFilter} places by line
	 * and column ({@code CHECKSTYLE:OFF}, {@code CHECKSTYLE:ON}, also spelled with a {@code .}), so
	 * that it covers a violation after it on its own line only; moving it along that line changes what
	 * it covers.
	 */
	@CheckReturnValue
	public static boolean isColumnDirective(@Nonnull String comment) {
		for (var directive : COLUMN_DIRECTIVES) {
			if (comment.contains(directive))
				return true;
		}
		return false;
	}

	/**
	 * True when {@code comment} is a tool directive ({@code // NOSONAR}, {@code //$NON-NLS-1$}, a
	 * Checkstyle suppression comment such as {@code // CHECKSTYLE IGNORE X FOR NEXT 1 LINES},
	 * {@code // noinspection}, {@code // language=SQL}, a formatter switch, a linter or secret
	 * scanner's {@code // NOLINT}, {@code // lgtm[...]} or {@code // gitleaks:allow}), anywhere in its
	 * text, case-sensitively. A fall-through marker ({@code // fall through}, {@code // fallthru},
	 * {@code // Falls-through}, {@code //$FALL-THROUGH$}) and Semgrep's {@code nosem} or
	 * {@code nosemgrep} as a word count in any case.
	 */
	@CheckReturnValue
	public static boolean isDirective(@Nonnull String comment) {
		for (var marker : DIRECTIVES) {
			if (comment.contains(marker))
				return true;
		}
		return DIRECTIVE_WORDS.matcher(comment).find();
	}

	/**
	 * True when {@code comment} switches a tool off or on for the lines after it: it holds one of
	 * {@link #RANGE_DIRECTIVES}, or opens or closes a folding region, its text starting with one of
	 * {@link #REGION_MARKERS}, a word marker as a word of its own ({@code //region Tuning},
	 * {@code // endregion}, {@code //#region}, {@code // <editor-fold desc="x">}). A Checkstyle
	 * suppression comment counting lines ({@link #holdsLineCount}) is not one.
	 */
	@CheckReturnValue
	public static boolean isRangeDirective(@Nonnull String comment) {
		for (var directive : RANGE_DIRECTIVES) {
			if (comment.contains(directive))
				return true;
		}
		final var body = body(comment);
		for (var marker : REGION_MARKERS) {
			if (body.startsWith(marker)
					&& (marker.startsWith("<") || body.length() == marker.length()
							|| Character.isWhitespace(body.charAt(marker.length()))))
				return true;
		}
		return false;
	}

	/**
	 * True when {@code comment} is a directive acting on the declaration or statement after it
	 * wherever it sits ahead of it, a line comment whose text starts with {@code noinspection}: a
	 * subset of what {@link #isDirective} matches.
	 */
	@CheckReturnValue
	public static boolean isStatementDirective(@Nonnull String comment) {
		return comment.startsWith("//") && comment.substring(2).stripLeading().startsWith(STATEMENT_DIRECTIVE);
	}

	/**
	 * The comments of {@code lines} ({@code comments}, in source order) that lead the declaration
	 * {@code declarator} opens as tool directives: a {@linkplain #isStatementDirective directive
	 * acting on the next declaration} ({@code //noinspection}) anywhere ahead of its first name, and
	 * a {@linkplain #isDirective tool directive} on a line of its own ({@code // language=SQL},
	 * {@code // CHECKSTYLE IGNORE X FOR NEXT 1 LINES}) above that name's line, or starting on one
	 * and spanning lines, closing on that name's line at the latest. Ahead of the
	 * declaration's first token that means among the comments right above it, with nothing but
	 * whitespace, blank lines included, and other comments between, the line above's trailing
	 * comment among them; after it, among its annotations or between them and its type. Any other
	 * tool directive sharing the name's line acts on that line rather than on the declaration.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<Comment> leadingDirectives(
			@Nonnull LineColumns lines, @Nonnull List<Comment> comments, @Nonnull DetailAST declarator
	) {
		final var directives = new ArrayList<Comment>();
		final var start = DocComments.firstToken(declarator);
		final var name = declarator.findFirstToken(TokenTypes.IDENT);
		final var from = commentsFrom(comments, start);
		var to = start;
		for (var i = from - 1; i >= 0; --i) {
			final var comment = comments.get(i);
			if (!isBlank(lines, comment.end(), to))
				break;
			if (leads(lines, comment, name.getLineNo()))
				directives.addFirst(comment);
			to = comment.start();
		}
		final var namePosition = DocComments.position(name);
		for (var i = from; i < comments.size() && comments.get(i).start() < namePosition; ++i) {
			if (leads(lines, comments.get(i), name.getLineNo()))
				directives.add(comments.get(i));
		}
		return directives;
	}

	/**
	 * True when {@code comment} leads the declaration whose name is on {@code nameLine}: a statement
	 * directive anywhere ahead of it, or a tool directive starting above that line with nothing ahead
	 * of it on its first line, and nothing after it on its last unless it spans lines.
	 */
	@CheckReturnValue
	private static boolean leads(@Nonnull LineColumns lines, @Nonnull Comment comment, int nameLine) {
		if (isStatementDirective(comment.text()))
			return true;
		final var startLine = DocComments.line(comment.start());
		final var endLine = DocComments.line(comment.end());
		final var lastLine = lines.lines().get(endLine - 1);
		return startLine < nameLine
				&& isBlank(lines, DocComments.position(startLine, 0), comment.start())
				&& (endLine > startLine
						|| isBlank(
								lines,
								comment.end(),
								DocComments.position(endLine, lastLine.codePointCount(0, lastLine.length()))
						))
				&& isDirective(comment.text());
	}

	/**
	 * True when a {@linkplain #isRangeDirective range directive} of {@code comments} (in source
	 * order) sits, wholly or in part, on a line from {@code fromLine} to {@code toLine} (1-based,
	 * inclusive).
	 */
	@CheckReturnValue
	public static boolean rangeDirectiveOn(@Nonnull List<Comment> comments, int fromLine, int toLine) {
		// comments never overlap, so only the one right before the first starting on fromLine can reach into it
		for (var i = Math.max(0, commentsFrom(comments, DocComments.position(fromLine, 0)) - 1); i < comments.size(); ++i) {
			final var comment = comments.get(i);
			if (DocComments.line(comment.start()) > toLine)
				break;
			if (DocComments.line(comment.end()) >= fromLine && isRangeDirective(comment.text()))
				return true;
		}
		return false;
	}

	/** Lexes every comment out of {@code lines}, in source order. */
	@CheckReturnValue
	@Nonnull
	public static List<Comment> scan(@Nonnull List<String> lines) {
		final var comments = new ArrayList<Comment>();
		StringBuilder block = null;
		var blockStart = 0L;
		var inTextBlock = false;
		for (var lineIndex = 0; lineIndex < lines.size(); ++lineIndex) {
			final var line = lines.get(lineIndex);
			if (block != null)
				block.append('\n');
			var i = 0;
			while (i < line.length()) {
				if (block != null) {
					if (line.startsWith("*/", i)) {
						block.append("*/");
						i += 2;
						comments.add(new Comment(
								blockStart,
								DocComments.position(lineIndex + 1, line.codePointCount(0, i)),
								block.toString()
						));
						block = null;
					}
					else
						block.append(line.charAt(i++));
				}
				else if (inTextBlock) {
					if (line.startsWith("\"\"\"", i)) {
						inTextBlock = false;
						i += 3;
					}
					else
						i += line.charAt(i) == '\\' ? 2 : 1;
				}
				else if (line.startsWith("//", i)) {
					final var start = DocComments.position(lineIndex + 1, line.codePointCount(0, i));
					comments.add(new Comment(
							start,
							DocComments.position(lineIndex + 1, line.codePointCount(0, line.length())),
							line.substring(i)
					));
					break;
				}
				else if (line.startsWith("/*", i)) {
					block = new StringBuilder("/*");
					blockStart = DocComments.position(lineIndex + 1, line.codePointCount(0, i));
					i += 2;
				}
				else if (line.startsWith("\"\"\"", i)) {
					inTextBlock = true;
					i += 3;
				}
				else if (line.charAt(i) == '"' || line.charAt(i) == '\'') {
					final var quote = line.charAt(i++);
					while (i < line.length() && line.charAt(i) != quote)
						i += line.charAt(i) == '\\' ? 2 : 1;
					++i;
				}
				else
					++i;
			}
		}
		return comments;
	}

	private SourceComments() {
	}
}