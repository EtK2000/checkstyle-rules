package com.etk2000.checkstyle.format;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.format.SpanReformat.CannotReformat;
import com.etk2000.checkstyle.format.SpanReformat.Reason;
import com.etk2000.checkstyle.format.SpanReformat.Reformatted;
import com.etk2000.checkstyle.format.SpanReformat.Result;
import com.etk2000.checkstyle.gradle.fix.LineLength;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Re-lays-out a multi-line call or definition argument list: the whole list is collapsed onto one line
 * when it fits within the caller's max line width, otherwise the opening {@code (} keeps its head, each
 * argument (itself collapsed onto one line) sits on its own line at the continuation indent, and the
 * closing {@code )} lands on its own line, unless the caller picks another {@link Layout}.
 *
 * <p>The list is sliced at the {@code (}, each top-level {@code ,} (an {@code ELIST}/{@code PARAMETERS}
 * comma read off the AST, so a comma inside a generic type, string, or nested call is carried verbatim
 * within its argument), and the {@code )}. Because the whole list is re-emitted, this also satisfies
 * the opening/closing layout rules on the same call. An argument that cannot (or should not) be collapsed
 * onto one line (it spans a text block or multi-line block comment, a mid-argument {@code //} comment would
 * swallow the rest of it, or it contains a multi-line braced block, a lambda, anonymous-class, or switch
 * body, that a collapse would cram) is emitted verbatim while its siblings still collapse/split around it. A {@code //}
 * comment that leaked past a {@code ,} (it leads the next argument's slice, being a trailing comment on
 * the previous line) is lifted back onto the previous argument's line (or the {@code (} head), so it is
 * preserved rather than blocking the re-layout. Re-layout is refused entirely (the caller keeps the
 * source as-is or falls back to a layout-preserving move) when an argument needs its own
 * opening-line shape (an inline-block or ternary configuration, per
 * {@link ArgLayoutClassifier#isSpecialLayoutConfiguration}), or when the span spells a delimiter as a
 * Unicode escape, since the literal scan cannot see where it opens a literal or comment.
 */
public final class JavaArgListReformatter {
	/** How the items of a list that does not stay as it is are laid out. */
	public enum Layout {
		/** Every item on a line of its own. */
		PER_ITEM,
		/** The items together on one line after the {@code (} line when that fits, else {@link #PER_ITEM}. */
		SHARED_CONTINUATION,
		/** The whole list on the {@code (} line when that fits, else {@link #PER_ITEM}. */
		WHOLE_LINE
	}

	/**
	 * The first of {@code owner}'s list items, or of the separators between them: the first child of
	 * the node holding them, or for an annotation, whose items are its own children, the one after its
	 * {@code (}. For an empty list, null, or an annotation's {@code )}.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST firstListChild(@Nonnull DetailAST owner) {
		return switch (owner.getType()) {
			case TokenTypes.ANNOTATION -> owner.findFirstToken(TokenTypes.LPAREN).getNextSibling();
			case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF -> owner.findFirstToken(TokenTypes.PARAMETERS).getFirstChild();
			case TokenTypes.RECORD_DEF -> owner.findFirstToken(TokenTypes.RECORD_COMPONENTS).getFirstChild();
			case TokenTypes.RESOURCE_SPECIFICATION -> owner.findFirstToken(TokenTypes.RESOURCES).getFirstChild();
			default -> owner.findFirstToken(TokenTypes.ELIST).getFirstChild();
		};
	}

	/**
	 * Re-lays-out the argument/parameter list of {@code owner} (a {@code METHOD_CALL},
	 * {@code LITERAL_NEW}, {@code SUPER_CTOR_CALL}, {@code METHOD_DEF} or {@code CTOR_DEF}). Collapses the
	 * whole list onto one line when it fits within {@code maxLineWidth} (tabs expanded to
	 * {@link LineLength#TAB_WIDTH}); otherwise puts each argument on its own line. {@code lines} are the
	 * current source lines the {@code owner} AST was parsed from.
	 */
	@CheckReturnValue
	@Nonnull
	public static Result reformat(@Nonnull List<String> lines, @Nonnull DetailAST owner, int maxLineWidth) {
		final var lparen = owner.findFirstToken(TokenTypes.LPAREN);
		final var openIdx = (lparen != null ? lparen.getLineNo() : owner.getLineNo()) - 1;
		return reformat(
				lines,
				owner,
				maxLineWidth,
				Layout.WHOLE_LINE,
				SpanReformat.lexerStateAt(lines, openIdx),
				SpanReformat.leadingTabs(lines.get(openIdx))
		);
	}

	/**
	 * {@link #reformat(List, DetailAST, int)} laid out as {@code layout}, for an {@code owner} that may
	 * also be a {@code CTOR_CALL}, an {@code ENUM_CONSTANT_DEF}, an {@code ANNOTATION} with a
	 * parenthesized list, a {@code RECORD_DEF} or a try's {@code RESOURCE_SPECIFICATION}, whose resources
	 * part at their {@code ;} rather than a {@code ,}. {@code openState} is the state the line holding
	 * the {@code (} begins in, and {@code baseTabs} the tabs a split list's {@code (} and {@code )}
	 * lines are indented by.
	 */
	@CheckReturnValue
	@Nonnull
	public static Result reformat(
			@Nonnull List<String> lines,
			@Nonnull DetailAST owner,
			int maxLineWidth,
			@Nonnull Layout layout,
			@Nonnull LexerState openState,
			int baseTabs
	) {
		final var rparen = owner.findFirstToken(TokenTypes.RPAREN);
		// getString/computeIfAbsent/put configs never reach the reformatter (they are classified inline-block
		// and routed elsewhere), so only the structural/name-based configs matter here, hence the empty
		// contextSpecial predicate
		if (ArgLayoutClassifier.isSpecialLayoutConfiguration(owner, node -> false))
			return new CannotReformat(Reason.SPECIAL_ARG);

		final var separatorType = owner.getType() == TokenTypes.RESOURCE_SPECIFICATION ? TokenTypes.SEMI : TokenTypes.COMMA;
		final var separator = separatorType == TokenTypes.SEMI ? ";" : ",";
		final var lparen = owner.findFirstToken(TokenTypes.LPAREN);
		final var openIdx = (lparen != null ? lparen.getLineNo() : owner.getLineNo()) - 1;
		final var openCol = SpanReformat.charColumn(lines, lparen != null ? lparen : owner);
		final var closeIdx = rparen.getLineNo() - 1;
		final var closeCol = SpanReformat.charColumn(lines, rparen);

		final var boundaries = new ArrayList<int[]>();
		boundaries.add(new int[]{openIdx, openCol});
		// the argument nodes in order: segment i corresponds to argNodes[i]
		final var argNodes = new ArrayList<DetailAST>();
		for (var child = firstListChild(owner); child != null && child != rparen; child = child.getNextSibling()) {
			if (child.getType() == separatorType)
				boundaries.add(new int[]{child.getLineNo() - 1, SpanReformat.charColumn(lines, child)});
			else
				argNodes.add(child);
		}
		boundaries.add(new int[]{closeIdx, closeCol});

		if (SpanReformat.hasEscapedDelimiter(lines, openIdx, closeIdx))
			return new CannotReformat(Reason.ESCAPED_DELIMITER);

		final var beginsInLiteral = SpanReformat.beginsInMultilineLiteralByLine(lines, openIdx, closeIdx, openState);

		final var verbatim = new boolean[boundaries.size() - 1];
		var anyVerbatim = false;
		for (var i = 0; i + 1 < boundaries.size(); ++i) {
			for (var ln = boundaries.get(i)[0] + 1; ln <= boundaries.get(i + 1)[0]; ++ln) {
				if (beginsInLiteral[ln - openIdx]) {
					verbatim[i] = true;
					anyVerbatim = true;
					break;
				}
			}
			if (!verbatim[i] && i < argNodes.size() && ArgLayoutClassifier.containsMultilineBracedBlock(argNodes.get(i))) {
				verbatim[i] = true;
				anyVerbatim = true;
			}
		}

		final var segments = new ArrayList<List<String>>();
		for (var i = 0; i + 1 < boundaries.size(); ++i) {
			final var a = boundaries.get(i);
			final var b = boundaries.get(i + 1);
			segments.add(SpanReformat.slice(lines, a[0], a[1] + 1, b[0], b[1]));
		}
		final var leadingComment = new String[segments.size()];
		// physical line of an own-line leaked comment (fragment index > 0), so a verbatim re-emission can drop
		// exactly that line rather than the first interior line whose text matches (which could be a distinct,
		// identical comment the argument legitimately contains); -1 when no comment or it trailed the previous `,`
		final var leadingCommentLine = new int[segments.size()];
		Arrays.fill(leadingCommentLine, -1);
		var anyLeadingComment = false;
		for (var i = 0; i < segments.size(); ++i) {
			final var segment = segments.get(i);
			// lift the leaked comment even when the segment is already verbatim (a text block / braced block),
			// so it re-attaches to the previous argument's line rather than being re-emitted inside the block
			if (SpanReformat.beginsWithLineComment(segment)) {
				for (var f = 0; f < segment.size(); ++f) {
					if (!segment.get(f).isBlank()) {
						leadingComment[i] = segment.get(f).strip();
						if (f > 0)
							leadingCommentLine[i] = boundaries.get(i)[0] + f;
						segment.set(f, "");
						anyLeadingComment = true;
						break;
					}
				}
			}
			// every segment starts just past a `(` or `,`, which is code, so it begins in NONE
			if (!verbatim[i] && SpanReformat.swallowsComment(segment, LexerState.NONE)) {
				verbatim[i] = true;
				anyVerbatim = true;
			}
		}

		final var arguments = new ArrayList<String>(segments.size());
		for (var segment : segments)
			arguments.add(SpanReformat.collapse(segment));
		// a trailing `//` on any argument blocks the one-line collapse (it would swallow the following
		// separator or the closing `)`), but the multi-line shape keeps it: the `,` is hoisted ahead of the
		// comment so each argument still lands on its own line with its comment intact
		var anyTrailingComment = false;
		for (var i = 0; i < arguments.size(); ++i) {
			if (!verbatim[i] && SpanReformat.hasTrailingLineComment(arguments.get(i))) {
				anyTrailingComment = true;
				break;
			}
		}

		final var suffix = lines.get(closeIdx).substring(closeCol);

		final var head = lines.get(openIdx).substring(0, openCol + 1);
		if (!anyVerbatim && !anyTrailingComment && !anyLeadingComment) {
			final var joined = String.join(separator + " ", arguments);
			if (layout == Layout.WHOLE_LINE) {
				final var oneLine = SpanReformat.firstLineIndent(lines, openIdx, openState) + head.strip() + joined + suffix;
				if (LineLength.tabExpandedLength(oneLine) <= maxLineWidth)
					return new Reformatted(openIdx, closeIdx, List.of(oneLine));
			}
			else if (layout == Layout.SHARED_CONTINUATION) {
				final var shared = JavaSpanReindenter.reindent(List.of(head, joined, suffix), baseTabs, openState);
				if (LineLength.tabExpandedLength(shared.get(1)) <= maxLineWidth)
					return new Reformatted(openIdx, closeIdx, shared);
			}
		}

		final var broken = new ArrayList<String>();
		// a `//` comment that led the first segment sits on the `(` line; keep it there (args on later lines
		// never join back onto it, so it cannot swallow)
		broken.add(leadingComment[0] != null ? head + " " + leadingComment[0] : head);
		for (var i = 0; i < arguments.size(); ++i) {
			final var comma = i + 1 < arguments.size() ? separator : "";
			final var trailing = i + 1 < leadingComment.length && leadingComment[i + 1] != null
					? " " + leadingComment[i + 1] : "";
			if (verbatim[i]) {
				final var a = boundaries.get(i);
				final var b = boundaries.get(i + 1);
				final var segLines = new ArrayList<String>();
				// the physical line each kept entry came from, so the separator guard below can look up the true
				// lexer state at the last one; -1 marks a partial line that starts at a code boundary, where
				// LexerState.NONE is already correct and no lookup is needed
				final var segLineIdx = new ArrayList<Integer>();
				final var firstLine = lines.get(a[0]).substring(a[1] + 1);
				// skip the first line when it is only the leaked comment already lifted to the previous line
				if (leadingComment[i] == null && !firstLine.isBlank()) {
					segLines.add(firstLine);
					segLineIdx.add(-1);
				}
				var interiorStart = a[0] + 1;
				// an own-line leaked `//` comment was lifted to the previous line; the interior lines before it are
				// all blank (it is the segment's first non-blank fragment), so resume just past it and drop any
				// blank lines it was separated from the argument by, leaving the argument's real content
				if (leadingCommentLine[i] >= 0) {
					interiorStart = leadingCommentLine[i] + 1;
					while (interiorStart < b[0] && lines.get(interiorStart).isBlank())
						++interiorStart;
				}
				for (var ln = interiorStart; ln < b[0]; ++ln) {
					segLines.add(lines.get(ln));
					segLineIdx.add(ln);
				}
				// the literal has closed before the ,/) boundary; drop any non-significant trailing whitespace
				final var lastPart = lines.get(b[0]).substring(0, b[1]).stripTrailing();
				if (!lastPart.isBlank()) {
					segLines.add(lastPart);
					segLineIdx.add(b[0]);
				}
				// blank lines between the argument's last real line and the ,/) boundary must not steal the
				// separator (a text block's closing delimiter is its last line, so this only drops layout blanks)
				while (!segLines.isEmpty() && segLines.getLast().isBlank()) {
					segLines.removeLast();
					segLineIdx.removeLast();
				}

				// the insert scans from LexerState.NONE, which is wrong on a line that begins inside a literal:
				// it reads the prose as code, so a `//` in a URL becomes a phantom comment, and a real trailing
				// `//` behind an apostrophe or a text-block delimiter is masked. Both are only untrustworthy
				// when the NONE scan actually disagrees with the line's true entry state (a `*/` is invisible to
				// a NONE scan, so a block comment closing mid-line re-synchronises and its position is exact),
				// so compare the two and decline only on a disagreement. Threading the state into the insert, so
				// these fix rather than decline, is TODO-arglist-separator-lexer-state.md
				final var lastLineIdx = segLineIdx.getLast();
				if ((!comma.isEmpty() || !trailing.isEmpty()) && lastLineIdx >= 0
						&& JavaLineScanner.firstLineComment(segLines.getLast(), LexerState.NONE)
								!= JavaLineScanner.firstLineComment(segLines.getLast(), SpanReformat.lexerStateAt(lines, lastLineIdx)))
					return new CannotReformat(Reason.MULTILINE_LITERAL);
				// the separator goes on the code, not after a trailing `//`: a verbatim argument's last kept
				// line can itself be an own-line comment sitting between the argument and its `,`
				segLines.set(segLines.size() - 1, SpanReformat.insertBeforeTrailingComment(segLines.getLast(), comma) + trailing);
				broken.addAll(segLines);
			}
			else
				broken.add(SpanReformat.insertBeforeTrailingComment(arguments.get(i), comma) + trailing);
		}
		broken.add(suffix);
		return new Reformatted(openIdx, closeIdx, JavaSpanReindenter.reindent(broken, baseTabs, openState));
	}

	private JavaArgListReformatter() {
	}
}