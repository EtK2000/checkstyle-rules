package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.RecordFormattingCheck;
import com.etk2000.checkstyle.RecordFormattingCheck.RecordHeader;
import com.etk2000.checkstyle.format.SpanReformat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Fixes record formatting violations:
 * <ul>
 *   <li>Brace formatting: collapses whitespace/newlines between the anchor token (closing paren
 *       or end of implements clause) and the opening brace to exactly one space, carrying any
 *       single-line block comments between them onto the anchor line; joins empty-body braces;
 *       splits non-empty single-line bodies. A fix to the closing brace also moves an opening brace
 *       that is off its anchor line, so both events settle in one pass.</li>
 *   <li>Component layout: rebuilds the component list between the parens the check located to
 *       either single-line form (if the {@code (} line fits in {@link LineLength#MAX_LINE_LENGTH}
 *       columns) or multi-line form with each component on its own line. Lines before the
 *       {@code (} are kept as written.</li>
 * </ul>
 */
class RecordFormattingFixer implements CheckstyleFixer {
	// must be a character that cannot open a string, char, comment, or text block (i.e. not '"' or '/')
	private static final char PROBE_SENTINEL = 'X';

	@CheckReturnValue
	@Nonnull
	private static FixAttempt collapseEmptyBodyClose(@Nonnull List<String> lines, int lineIndex, int column) {
		final var rcurlyLine = lines.get(lineIndex);
		if (!rcurlyLine.substring(0, column).isBlank() || !rcurlyLine.substring(column + 1).isBlank())
			return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_EMPTY_BODY_CONTENT);

		// Mask the whole file once so the backward brace scan reads each line with its true cross-line
		// lexer state: a `{` on a line interior to a multi-line block comment or text block is blanked,
		// not mistaken for the record's opening brace.
		final var maskedLines = JavaLineScanner.maskAll(lines);
		var lcurlyLineIdx = -1;
		var lcurlyCol = -1;
		for (var i = lineIndex - 1; i >= 0; --i) {
			final var prev = lines.get(i);
			final var col = maskedLines.get(i).lastIndexOf('{');
			if (col >= 0) {
				if (!prev.substring(col + 1).isBlank())
					return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_EMPTY_BODY_CONTENT);
				lcurlyLineIdx = i;
				lcurlyCol = col;
				break;
			}
			if (!prev.isBlank())
				return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_EMPTY_BODY_CONTENT);
		}
		if (lcurlyLineIdx < 0)
			return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_CONSTRUCT_CHANGED);

		final var newLine = lines.get(lcurlyLineIdx).substring(0, lcurlyCol) + "{}";
		return withOpenBraceAnchored(lines, new FixResult(lcurlyLineIdx, lineIndex, List.of(newLine)), lcurlyCol);
	}

	/**
	 * The first problem with collapsing the component list between {@code (lparenIdx, lparenCol)}
	 * and {@code (rparenIdx, rparenCol)}: a {@code //} comment (joining the lines would swallow the
	 * code after it) or a block comment or text block spanning lines (joining them would change it).
	 * Null when there is none.
	 */
	@CheckReturnValue
	@Nullable
	private static String componentListRefusal(@Nonnull List<String> lines, int lparenIdx, int lparenCol, int rparenIdx, int rparenCol) {
		// the `(` is a code token, so the list begins outside any literal or comment
		var state = LexerState.NONE;
		for (var i = lparenIdx; i <= rparenIdx; ++i) {
			final var line = lines.get(i);
			final var region = line.substring(i == lparenIdx ? lparenCol + 1 : 0, i == rparenIdx ? rparenCol : line.length());
			if (JavaLineScanner.firstLineComment(region, state) >= 0)
				return SkipMessages.RECORD_FORMATTING_SKIP_HEADER_LINE_COMMENT;
			state = JavaLineScanner.stateAfter(region, state);
			if (i < rparenIdx && state.inMultilineLiteral())
				return SkipMessages.RECORD_FORMATTING_SKIP_HEADER_MULTILINE_SPAN;
		}
		return null;
	}

	/**
	 * Each component's text between the parens, commas excluded, joined onto one line. The split
	 * points are the list's own comma tokens, so a comma, paren or {@code record} inside an
	 * annotation, literal or comment is never mistaken for structure. A comment between two
	 * components travels with the component after it.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> componentTexts(@Nonnull List<String> lines, @Nonnull RecordHeader header) {
		final var texts = new ArrayList<String>();
		var startIdx = header.lparen().getLineNo() - 1;
		var startCol = SpanReformat.charColumn(lines, header.lparen()) + 1;
		for (var component : header.components()) {
			final var comma = component.getNextSibling();
			final var end = comma == null ? header.rparen() : comma;
			final var endIdx = end.getLineNo() - 1;
			final var endCol = SpanReformat.charColumn(lines, end);
			texts.add(flatten(lines, startIdx, startCol, endIdx, endCol));
			startIdx = endIdx;
			startCol = endCol + 1;
		}
		return texts;
	}

	/**
	 * True if the line, entered in {@code state}, ends inside a {@code //}, or an unterminated
	 * {@code /*}, string, char, or text block. The {@link #PROBE_SENTINEL} appended to the line is
	 * blanked by {@link JavaLineScanner#stripCommentsAndStrings} exactly when the end-of-line lexer
	 * position is inside a literal or comment, and survives when it is code.
	 */
	@CheckReturnValue
	private static boolean endsInComment(@Nonnull String line, @Nonnull LexerState state) {
		return JavaLineScanner.stripCommentsAndStrings(line + PROBE_SENTINEL, state).charAt(line.length()) == ' ';
	}

	@CheckReturnValue
	private static boolean endsInMemberDot(@Nonnull StringBuilder joined) {
		final var length = joined.length();
		return joined.charAt(length - 1) == '.' && (length < 2 || joined.charAt(length - 2) != '.');
	}

	/**
	 * Column of the {@code &#123;} matching the {@code &#125;} at {@code closeCol}, scanning
	 * forward with awareness of string/char literals, text blocks, and comments. Returns -1
	 * if no match (also when an unterminated literal/comment prevents safe matching).
	 */
	@CheckReturnValue
	private static int findMatchingOpenBrace(@Nonnull String line, int closeCol) {
		final var prefix = line.substring(0, closeCol);
		if (endsInComment(prefix, LexerState.NONE))
			return -1;
		final var masked = JavaLineScanner.stripCommentsAndStrings(prefix, LexerState.NONE);
		final var stack = new ArrayDeque<Integer>();
		for (var i = 0; i < masked.length(); ++i) {
			final var c = masked.charAt(i);
			if (c == '{')
				stack.push(i);
			else if (c == '}' && !stack.isEmpty())
				stack.pop();
		}
		return stack.isEmpty() ? -1 : stack.pop();
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixCloseBrace(@Nonnull List<String> lines, int lineIndex, int column) {
		final var openOnSameLine = findMatchingOpenBrace(lines.get(lineIndex), column);
		return openOnSameLine >= 0
				? splitSameLineBody(lines, lineIndex, openOnSameLine, column)
				: collapseEmptyBodyClose(lines, lineIndex, column);
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixComponentLayout(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var header = FixerAst.locate(lines, lineIndex, charColumn, RecordFormattingCheck::headerAt);
		if (header == null)
			return notLocated(lines);

		final var lparenIdx = header.lparen().getLineNo() - 1;
		final var lparenCol = SpanReformat.charColumn(lines, header.lparen());
		final var rparenIdx = header.rparen().getLineNo() - 1;
		final var rparenCol = SpanReformat.charColumn(lines, header.rparen());
		final var refusal = componentListRefusal(lines, lparenIdx, lparenCol, rparenIdx, rparenCol);
		if (refusal != null)
			return new SkipResult(refusal);

		final var components = componentTexts(lines, header);
		final var prefix = lines.get(lparenIdx).substring(0, lparenCol);
		final var suffix = lines.get(rparenIdx).substring(rparenCol + 1);
		final var collapsed = prefix + "(" + String.join(", ", components) + ")" + suffix;
		if (LineLength.tabExpandedLength(collapsed) <= LineLength.MAX_LINE_LENGTH)
			return new FixResult(lparenIdx, rparenIdx, List.of(collapsed));

		final var indent = recordIndent(lines, header);
		final var compIndent = indent + "\t\t";
		final var result = new ArrayList<String>();
		result.add(prefix + "(");
		for (var i = 0; i < components.size(); ++i)
			result.add(compIndent + components.get(i) + (i < components.size() - 1 ? "," : ""));
		result.add(indent + ")" + suffix);
		return new FixResult(lparenIdx, rparenIdx, result);
	}

	/**
	 * Moves the {@code &#123;} at {@code column} up to its anchor: the nearest code above it,
	 * which is the closing paren or the end of the implements clause. Single-line block comments
	 * between the two travel with the brace, in order, so {@code )} / {@code /* c *}{@code /} /
	 * {@code &#123;} becomes {@code ) /* c *}{@code / &#123;}.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixOpenBrace(@Nonnull List<String> lines, int lineIndex, int column) {
		final var line = lines.get(lineIndex);
		final var comments = new ArrayDeque<String>();
		var text = line.substring(0, column);
		for (var idx = lineIndex; ; --idx) {
			final var trailing = text.stripTrailing();
			if (!trailing.isEmpty()) {
				final var entry = FixerAst.entryState(lines, idx);
				if (endsInComment(trailing, entry))
					return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_OPEN_BRACE_ANCHOR);
				if (!JavaLineScanner.stripCommentsAndStrings(trailing, entry).isBlank()) {
					final var between = comments.isEmpty() ? "" : " " + String.join(" ", comments);
					return new FixResult(idx, lineIndex, List.of(trailing + between + " " + line.substring(column)));
				}
				// a comment-only line that began inside a block comment holds the end of one spanning lines
				if (entry.inBlockComment())
					return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_OPEN_BRACE_COMMENT);
				comments.push(trailing.strip());
			}
			if (idx == 0)
				return new SkipResult(SkipMessages.RECORD_FORMATTING_SKIP_CONSTRUCT_CHANGED);
			text = lines.get(idx - 1);
		}
	}

	/**
	 * The text of {@code [(startIdx, startCol), (endIdx, endCol))} on one line: each line stripped
	 * and joined with a space, or with none where {@link SpanReformat#joinsTight} says the tokens
	 * close up or the text so far ends in a member-access {@code .} (an ellipsis is not one).
	 */
	@CheckReturnValue
	@Nonnull
	private static String flatten(@Nonnull List<String> lines, int startIdx, int startCol, int endIdx, int endCol) {
		final var joined = new StringBuilder();
		for (var i = startIdx; i <= endIdx; ++i) {
			final var line = lines.get(i);
			final var piece = line.substring(i == startIdx ? startCol : 0, i == endIdx ? endCol : line.length()).strip();
			if (piece.isEmpty())
				continue;
			if (!joined.isEmpty() && !SpanReformat.joinsTight(joined, piece) && !endsInMemberDot(joined))
				joined.append(' ');
			joined.append(piece);
		}
		return joined.toString();
	}

	/** Why the check's header could not be found at the reported position. */
	@CheckReturnValue
	@Nonnull
	private static SkipResult notLocated(@Nonnull List<String> lines) {
		return new SkipResult(FixerAst.parseOrNull(lines) == null
				? SkipMessages.RECORD_FORMATTING_SKIP_UNPARSEABLE
				: SkipMessages.RECORD_FORMATTING_SKIP_CONSTRUCT_CHANGED
		);
	}

	/**
	 * The indentation of the line holding the {@code record} keyword, which a rebuilt header or body
	 * closes at whichever line its {@code (} or braces sit on.
	 */
	@CheckReturnValue
	@Nonnull
	private static String recordIndent(@Nonnull List<String> lines, @Nonnull RecordHeader header) {
		return LineText.extractIndent(lines.get(header.keyword().getLineNo() - 1));
	}

	@CheckReturnValue
	@Nonnull
	private static FixAttempt splitSameLineBody(@Nonnull List<String> lines, int lineIndex, int openCol, int closeCol) {
		final var header = FixerAst.locate(lines, lineIndex, closeCol, RecordFormattingCheck::headerAt);
		if (header == null)
			return notLocated(lines);

		final var line = lines.get(lineIndex);
		final var body = line.substring(openCol + 1, closeCol).trim();
		final var indent = recordIndent(lines, header);
		final var replacement = new ArrayList<String>();
		replacement.add(line.substring(0, openCol + 1));
		if (!body.isEmpty())
			replacement.add(indent + "\t" + body);
		replacement.add(indent + "}" + line.substring(closeCol + 1));
		return withOpenBraceAnchored(lines, new FixResult(lineIndex, lineIndex, replacement), openCol);
	}

	/**
	 * {@code fix}, which leaves the record's {@code &#123;} on its first replacement line at
	 * {@code lcurlyCol}, extended to also move that brace up to its anchor when it is off it. The
	 * check reports both braces, but a fix to the {@code &#125;} rewrites the {@code &#123;}'s line
	 * and so holds its event back to the next pass; folding the move in settles both in this one.
	 * When the move refuses, {@code fix} lands alone and the {@code &#123;} event keeps its own refusal.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixResult withOpenBraceAnchored(@Nonnull List<String> lines, @Nonnull FixResult fix, int lcurlyCol) {
		final var candidate = new ArrayList<>(lines.subList(0, fix.startLine()));
		candidate.addAll(fix.replacement());
		if (!(fixOpenBrace(candidate, fix.startLine(), lcurlyCol) instanceof FixResult moved))
			return fix;
		final var replacement = new ArrayList<>(moved.replacement());
		replacement.addAll(fix.replacement().subList(1, fix.replacement().size()));
		return new FixResult(moved.startLine(), fix.endLine(), replacement);
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var line = lines.get(lineIndex);
		if (charColumn == line.length())
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);

		return switch (line.charAt(charColumn)) {
			case '{' -> fixOpenBrace(lines, lineIndex, charColumn);
			case '}' -> fixCloseBrace(lines, lineIndex, charColumn);
			default -> fixComponentLayout(lines, lineIndex, charColumn);
		};
	}
}