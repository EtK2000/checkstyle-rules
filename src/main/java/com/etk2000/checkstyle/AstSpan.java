package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstText;
import com.etk2000.checkstyle.format.SpanReformat;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Maps an AST subtree back to the source text it was parsed from: the boundaries of the span it
 * occupies, and the text inside those boundaries taken verbatim.
 *
 * <p>This sits beside {@link LineText} and {@link JavaLineScanner} rather than in
 * {@code com.etk2000.checkstyle.ast} because it needs both of them, and that package's contract
 * (see its {@code package-info}) is that {@code AstText} depends on nothing outside checkstyle's own
 * API and {@code AstQuery} only on {@code JavaNumericLiterals}. Siting the span primitives there
 * would break that and make the {@code ast} package depend on more of the root it sits below.
 *
 * <p>Public because {@code com.etk2000.checkstyle.gradle.fix} consumes it. Note the two column
 * spaces this class straddles: a {@link DetailAST} position counts code points, while a
 * {@link TextPos#index} is a char index into its own line. Everything here converts at the
 * boundary, so a caller that builds a {@code TextPos} must convert too rather than passing a
 * column through.
 */
public final class AstSpan {
	/**
	 * A resolved source position: a 0-based line index and a <em>char</em> index into that line.
	 * Distinct from a {@link DetailAST} position, whose column counts code points, so every value
	 * that reaches a {@code substring} here is this type rather than a bare column.
	 *
	 * @see LineText#charIndexOfColumn
	 */
	public record TextPos(int line, int index) {}

	/** A half-open source region {@code [start, end)}, both ends resolved as a {@link TextPos}. */
	public record TextSpan(@Nonnull TextPos start, @Nonnull TextPos end) {}

	/**
	 * {@code [start, end)} widened to the end of {@code end}'s line when only a comment follows it
	 * there, else unchanged.
	 *
	 * <p>A rewrite that re-emits its span on fewer lines has to decide what to do with a comment
	 * trailing the last token. Left outside the span, it ends up after whatever the rewrite relocates
	 * and swallows it; taken inside, it merges into that one relocated comment in source order. The
	 * widening stops at a literal still open at the line's end, which extending over would cut in half.
	 */
	@CheckReturnValue
	@Nonnull
	public static TextSpan extendedOverTrailingComment(
			@Nonnull List<String> lines, @Nonnull TextPos start, @Nonnull TextPos end
	) {
		final var endLine = lines.get(end.line());
		final var rest = endLine.substring(end.index());
		return JavaLineScanner.stripCommentsAndStrings(rest, JavaLineScanner.LexerState.NONE).isBlank()
				&& !JavaLineScanner.stateAfter(rest, JavaLineScanner.LexerState.NONE).inMultilineLiteral()
				? new TextSpan(start, new TextPos(end.line(), endLine.length()))
				: new TextSpan(start, end);
	}

	/**
	 * The parts of {@code span} that {@code covered} leaves out, in source order, one before each
	 * covered range and one after the last. {@code covered} has to be in source order and
	 * non-overlapping, which the children of one parsed node always are.
	 *
	 * <p>For a caller re-emitting a span token by token: the tokens are what it knows, and the text
	 * between them is whatever it must carry rather than drop.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<TextSpan> gaps(@Nonnull TextSpan span, @Nonnull List<TextSpan> covered) {
		final var gaps = new ArrayList<TextSpan>(covered.size() + 1);
		var at = span.start();
		for (var range : covered) {
			gaps.add(new TextSpan(at, range.start()));
			at = range.end();
		}
		gaps.add(new TextSpan(at, span.end()));
		return gaps;
	}

	/**
	 * Whether the source actually reads {@code node}'s text at {@code node}'s position. An imaginary
	 * node carries its own token name as {@code getText()} and borrows its position from a child (or,
	 * when childless, from the token that follows), so its length says nothing about the source and
	 * must never measure a span.
	 *
	 * <p>Asking the source rather than comparing the text to the node's token name: an identifier may
	 * legitimately be spelled like one, and {@code TokenTypes.IDENT} appears throughout this project.
	 */
	@CheckReturnValue
	private static boolean isRealToken(@Nonnull List<String> lines, @Nonnull DetailAST node) {
		final var lineIndex = node.getLineNo() - 1;
		if (lineIndex < 0 || lineIndex >= lines.size())
			return false;
		final var text = lines.get(lineIndex);
		final var start = LineText.charIndexOfColumn(text, node.getColumnNo());
		return start >= 0 && text.startsWith(node.getText(), start);
	}

	/**
	 * The span of the dotted name {@code name} (an {@code IDENT} or a {@code DOT} chain) from its first
	 * segment's first char to its last segment's last char, across however many lines it is written
	 * on, or null when either end does not sit on its line of {@code lines}. Whatever is written between
	 * the segments (whitespace, a comment, a line break, a type annotation) is inside the span.
	 *
	 * <p>The last token is the name's own last identifier, so type arguments hanging off the top
	 * {@code DOT} stay outside the span.
	 */
	@CheckReturnValue
	@Nullable
	public static TextSpan nameSpan(@Nonnull List<String> lines, @Nonnull DetailAST name) {
		var last = name;
		for (var child = name.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.IDENT)
				last = child;
		}
		final var start = tokenStart(lines, AstText.firstSegment(name));
		final var end = tokenEnd(lines, last);
		return outOfBounds(lines, start, end) ? null : new TextSpan(start, end);
	}

	/**
	 * Whether {@code [start, end)} is not a region of {@code lines} that can be sliced: either end
	 * absent, the two running backwards, or either falling off its line. Checked rather than left to
	 * {@code substring}, whose throw out of a check's {@code visitToken} fails the whole file instead
	 * of skipping one fix.
	 *
	 * <p>Public so a caller indexing a span itself can ask the same question the slicers ask, rather
	 * than hand-rolling a test that drifts from theirs.
	 */
	@CheckReturnValue
	public static boolean outOfBounds(
			@Nonnull List<String> lines, @Nullable TextPos start, @Nullable TextPos end
	) {
		if (start == null || end == null)
			return true;
		if (start.line() > end.line() || (start.line() == end.line() && start.index() > end.index()))
			return true;
		if (start.line() < 0 || end.line() >= lines.size())
			return true;
		return start.index() < 0 || start.index() > lines.get(start.line()).length()
				|| end.index() < 0 || end.index() > lines.get(end.line()).length();
	}

	/** The verbatim source text of {@code node}'s own subtree, or null when it does not slice. */
	@CheckReturnValue
	@Nullable
	public static String sliceNode(@Nonnull List<String> lines, @Nonnull DetailAST node) {
		return sliceSpan(lines, spanStart(lines, node), spanEnd(lines, node));
	}

	/**
	 * Slices the source text of the span {@code [start, end)}, or {@code null} when either end is
	 * absent or they run backwards. A single-line span is returned verbatim. A multi-line span is
	 * refused when a comment or a text block falls inside it (collapsing it to one line would
	 * comment out the trailing code, or strip the line terminator a text block's opening delimiter
	 * requires); otherwise its lines are joined, each stripped, with a single space where one is
	 * needed to keep adjacent tokens apart (see {@link SpanReformat#joinsTight}).
	 */
	@CheckReturnValue
	@Nullable
	public static String sliceSpan(@Nonnull List<String> lines, @Nullable TextPos start, @Nullable TextPos end) {
		return sliceSpan(lines, start, end, SpanReformat::joinsTight);
	}

	/**
	 * {@link #sliceSpan(List, TextPos, TextPos)}, joining a multi-line span's lines without a space
	 * wherever {@code joinsTight} accepts the text joined so far and the next line's stripped text.
	 */
	@CheckReturnValue
	@Nullable
	public static String sliceSpan(
			@Nonnull List<String> lines,
			@Nullable TextPos start,
			@Nullable TextPos end,
			@Nonnull BiPredicate<StringBuilder, String> joinsTight
	) {
		if (outOfBounds(lines, start, end))
			return null;
		if (start.line() == end.line())
			return lines.get(start.line()).substring(start.index(), end.index());
		// The span starts on a code token, so the lexer state at its start column is NONE. Scan
		// only the span's region [from, to) of each line (not the whole line) so a comment BEFORE
		// the span cannot mask one inside it, and carry the state over that region alone.
		var state = JavaLineScanner.LexerState.NONE;
		final var joined = new StringBuilder();
		for (var i = start.line(); i <= end.line(); ++i) {
			final var line = lines.get(i);
			final var from = i == start.line() ? start.index() : 0;
			final var to = i == end.line() ? end.index() : line.length();
			final var region = line.substring(from, to);
			if (state.inMultilineLiteral())
				return null;
			if (JavaLineScanner.firstCommentMarker(region, state) >= 0)
				return null;
			final var fragment = region.strip();
			if (!fragment.isEmpty()) {
				if (!joined.isEmpty() && !joinsTight.test(joined, fragment))
					joined.append(' ');
				joined.append(fragment);
			}
			state = JavaLineScanner.stateAfter(region, state);
		}
		return joined.isEmpty() ? null : joined.toString();
	}

	/**
	 * The source text of {@code [start, end)} exactly as written, line terminators included, or null
	 * when the span does not resolve. The counterpart to {@link #sliceSpan(List, TextPos, TextPos)}
	 * for a caller that re-emits the text across the same lines it came from: nothing is stripped,
	 * collapsed or refused, so a text block keeps the line breaks its content depends on and the
	 * caller carries the obligation to handle any comment inside.
	 */
	@CheckReturnValue
	@Nullable
	public static String sliceVerbatim(
			@Nonnull List<String> lines, @Nullable TextPos start, @Nullable TextPos end
	) {
		if (outOfBounds(lines, start, end))
			return null;
		if (start.line() == end.line())
			return lines.get(start.line()).substring(start.index(), end.index());
		final var joined = new StringBuilder();
		for (var i = start.line(); i <= end.line(); ++i) {
			final var line = lines.get(i);
			joined.append(line, i == start.line() ? start.index() : 0, i == end.line() ? end.index() : line.length());
			if (i < end.line())
				joined.append('\n');
		}
		return joined.toString();
	}

	/**
	 * The position immediately past the last token in {@code ast}'s subtree, or null when that
	 * token does not describe a span on its own line. Tokens do not overlap, so the real token
	 * whose start position is furthest right is the last one; its length gives the end.
	 *
	 * <p>Found in two passes rather than by filtering one. Taking the furthest-right node that
	 * {@link #isRealToken} accepts would make any rejection of the true last token fall back to
	 * something to its left, silently shortening the span; a short span still looks like source and
	 * goes to disk. So the first pass takes the furthest-right position over every node, imaginary
	 * ones included, which is sound because structure always borrows its position from a real token.
	 * The second pass looks only at that one position and takes the longest text the source actually
	 * reads there, so a node borrowing the position contributes its token name only if nothing real
	 * is there to beat it. Nothing verified at the end position means no answer, not a nearer one.
	 *
	 * <p>Verifying only at the end position also keeps the cost off the node count: the conversion
	 * in {@code isRealToken} walks the line, and running it per node is quadratic on a generated
	 * single-line file.
	 */
	@CheckReturnValue
	@Nullable
	public static TextPos spanEnd(@Nonnull List<String> lines, @Nonnull DetailAST ast) {
		var top = ast;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			// both sides are AST columns, so this comparison stays in code-point space
			if (node.getLineNo() > top.getLineNo()
					|| (node.getLineNo() == top.getLineNo() && node.getColumnNo() > top.getColumnNo()))
				top = node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}

		DetailAST best = null;
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getLineNo() == top.getLineNo() && node.getColumnNo() == top.getColumnNo()
					&& (best == null || node.getText().length() > best.getText().length())
					&& isRealToken(lines, node))
				best = node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		if (best == null)
			return null;

		// no bounds re-checked here: isRealToken already required the line to be in range, the column
		// to convert, and the text to fit on the line, all on these same inputs. Re-testing them
		// would be three branches no input can reach
		final var line = best.getLineNo() - 1;
		final var text = lines.get(line);
		// convert the token's start, then add its char length: adding a char length to a
		// code-point column mixes the units and loses one char per supplementary code point
		// earlier on the line
		return new TextPos(line, LineText.charIndexOfColumn(text, best.getColumnNo()) + best.getText().length());
	}

	/**
	 * The position of the first token in {@code ast}'s subtree (its leftmost, topmost position), or
	 * null when that position does not fall on a line of {@code lines}.
	 */
	@CheckReturnValue
	@Nullable
	public static TextPos spanStart(@Nonnull List<String> lines, @Nonnull DetailAST ast) {
		return tokenStart(lines, startToken(ast));
	}

	/**
	 * The leftmost, topmost token of {@code ast}'s subtree. Not always {@code ast} itself: a node
	 * standing for a construct is positioned on the token that built it, which one of its own
	 * children can precede. The {@code TYPE} over {@code java.util.List} sits on the outer dot, so a
	 * type written across lines has a {@code TYPE} on a later line than the name it names.
	 */
	@CheckReturnValue
	@Nonnull
	public static DetailAST startToken(@Nonnull DetailAST ast) {
		var first = ast;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			// both sides are AST columns, so this comparison stays in code-point space
			if (node.getLineNo() < first.getLineNo()
					|| (node.getLineNo() == first.getLineNo() && node.getColumnNo() < first.getColumnNo()))
				first = node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return first;
	}

	/**
	 * The position immediately past {@code token}'s own text, ignoring its subtree, or null when the
	 * token does not sit on a line of {@code lines}. For a structural token such as the {@code (} a
	 * {@code METHOD_CALL} is named after, or the {@code instanceof} keyword that carries its operands as
	 * children, this is the boundary {@link #spanEnd} cannot give, because that answers for the whole
	 * subtree.
	 */
	@CheckReturnValue
	@Nullable
	public static TextPos tokenEnd(@Nonnull List<String> lines, @Nonnull DetailAST token) {
		final var start = tokenStart(lines, token);
		return start == null ? null : new TextPos(start.line(), start.index() + token.getText().length());
	}

	/**
	 * The position of {@code token}'s own text, ignoring its subtree, or null when the token does not
	 * sit on a line of {@code lines}.
	 *
	 * @see #tokenEnd
	 */
	@CheckReturnValue
	@Nullable
	public static TextPos tokenStart(@Nonnull List<String> lines, @Nonnull DetailAST token) {
		final var line = token.getLineNo() - 1;
		if (line < 0 || line >= lines.size())
			return null;
		final var index = LineText.charIndexOfColumn(lines.get(line), token.getColumnNo());
		return index < 0 ? null : new TextPos(line, index);
	}

	private AstSpan() {
	}
}