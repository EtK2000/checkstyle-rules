package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.LineColumns;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.PreferImportCheck;
import com.etk2000.checkstyle.SourceComments;
import com.etk2000.checkstyle.SourceComments.Comment;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
import com.etk2000.checkstyle.ast.DocComments;
import com.etk2000.checkstyle.format.SpanEdges;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Fixer for {@link com.etk2000.checkstyle.PreferImportCheck}: replaces a fully-qualified type name
 * with its simple name. Where the simple name already binds that type in this file (a single-type
 * import, a same-package type, the implicit {@code java.lang} import, an on-demand import that brings
 * it, a member type the scope inherits) only the qualifier goes. Anywhere else the fix also asks for
 * {@code import <FQN>;} ({@link PreferImportCheck#importNeeded}).
 *
 * <p>It strips only to a single simple name. A nested type such as {@code java.util.Map.Entry} becomes
 * {@code Entry} with an import of the nested type, even when {@code Map} is imported: {@code Map.Entry}
 * is itself a qualified name the check re-flags.
 *
 * <p>The name to strip is the node the check reports ({@link PreferImportCheck#reportedNameAt}),
 * resolved by its dotted name whatever is written between its segments. Its whole span
 * ({@link AstSpan#nameSpan}) is replaced: a line break inside it is folded away, its comments are
 * kept, and a type annotation on its last segment stays in front of the simple name, whatever its
 * {@code @Target}: in front of a declaration javac still applies it to the type (JLS 9.7.4). One on an
 * earlier segment is skipped, and so is one also written in front of the name.
 */
final class PreferImportFixer implements CheckstyleFixer {
	/**
	 * Whether folding {@code span}, a name written across lines, would put code under a tool
	 * directive acting on the line it is written on: a block comment in front of the name on its
	 * first line, or a comment past it on its last ({@code List.of(); // NOSONAR}).
	 */
	@CheckReturnValue
	private static boolean foldMovesUnderDirective(@Nonnull List<String> lines, @Nonnull TextSpan span) {
		final var startLine = span.start().line() + 1;
		final var endLine = span.end().line() + 1;
		final var nameStart = DocComments.position(
				startLine, LineText.columnOfCharIndex(lines.get(span.start().line()), span.start().index())
		);
		final var nameEnd = DocComments.position(
				endLine, LineText.columnOfCharIndex(lines.get(span.end().line()), span.end().index())
		);
		for (var comment : SourceComments.scan(lines)) {
			final var beside = comment.start() < nameStart && comment.end() > DocComments.position(startLine, 0)
					|| comment.start() >= nameEnd && DocComments.line(comment.start()) == endLine;
			if (beside && SourceComments.isDirective(comment.text()))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code comment}, written on a line of its own, is a tool directive acting on the
	 * statement below it ({@code //noinspection}, {@code // language=JSON}), rather than one switching
	 * a tool off or on.
	 */
	@CheckReturnValue
	private static boolean leadsStatement(@Nonnull Comment comment) {
		return SourceComments.isDirective(comment.text()) && !SourceComments.isRangeDirective(comment.text());
	}

	/**
	 * The line a comment moved out of {@code statement} goes above: the statement's first line, past
	 * any comment or text block that line starts inside, and then above the directives leading it
	 * ({@link #leadsStatement}), which would otherwise act on the moved comment instead. Those are
	 * the comments on lines of their own right above it, blank lines and other comments between them
	 * included.
	 */
	@CheckReturnValue
	private static int lineAbove(@Nonnull List<String> lines, @Nonnull DetailAST statement) {
		var line = AstQuery.firstLine(statement) - 1;
		while (FixerAst.entryState(lines, line).inMultilineLiteral())
			--line;
		final var columns = new LineColumns(lines);
		final var comments = SourceComments.scan(lines);
		var to = DocComments.position(line + 1, 0);
		for (var i = SourceComments.commentsFrom(comments, to) - 1; i >= 0; --i) {
			final var comment = comments.get(i);
			final var startLine = DocComments.line(comment.start());
			if (!SourceComments.isBlank(columns, comment.end(), to)
					|| !SourceComments.isBlank(columns, DocComments.position(startLine, 0), comment.start()))
				break;
			if (leadsStatement(comment))
				line = startLine - 1;
			to = comment.start();
		}
		return line;
	}

	/**
	 * Whether one of {@code annotations}, those on the last segment of {@code name}, is also written in
	 * front of the declared type {@code name} heads, by simple name. javac applies that one to the
	 * declaration alone while a package follows it, and to the type as well once the name is shortened
	 * (JLS 9.7.4), which would then carry it twice.
	 */
	@CheckReturnValue
	private static boolean repeatsAnnotationInFront(@Nonnull DetailAST name, @Nonnull DetailAST annotations) {
		var head = name;
		while (head.getParent().getType() == TokenTypes.DOT)
			head = head.getParent();
		final var type = head.getParent();
		if (type.getType() != TokenTypes.TYPE)
			return false;
		final var declaration = type.getParent();
		final var written = AstQuery.collectAnnotations(annotations).stream().map(AstText::annotationName).toList();
		// a record component has ANNOTATIONS in place of MODIFIERS, and those after a method's type
		// parameters are in the TYPE, as are an array dimension's, which follow the name
		return Stream.of(
						declaration.findFirstToken(TokenTypes.MODIFIERS),
						declaration.findFirstToken(TokenTypes.ANNOTATIONS),
						AstText.previousRealSibling(head)
				)
				.filter(Objects::nonNull)
				.flatMap(inFront -> AstQuery.collectAnnotations(inFront).stream())
				.map(AstText::annotationName)
				.anyMatch(written::contains);
	}

	/**
	 * Whether the dotted name {@code name} starts the type-body member or top-level declaration it is
	 * written in ({@link AstQuery#enclosingStatement}), where a doc comment in front of it would
	 * document that declaration. A statement in a block, a local declaration included, has no doc
	 * comment.
	 */
	@CheckReturnValue
	private static boolean startsDocumentedDeclaration(@Nonnull DetailAST name) {
		final var first = AstText.firstSegment(name);
		final var statement = AstQuery.enclosingStatement(name);
		return statement.getParent().getType() != TokenTypes.SLIST
				&& DocComments.firstToken(statement) == DocComments.position(first);
	}

	/**
	 * Replaces the reported name {@code name}, written over {@code span}, with {@code simpleName}, or
	 * with nothing ahead of a type annotation on its last segment, which then stands in front of that
	 * segment, the type it annotated. What the name spelled across lines is folded onto its first
	 * line. Its block comments go in front of what replaces it, each joined onto one line, or after the
	 * simple name when one of them is a doc comment and the name starts a member or top-level
	 * declaration ({@link #startsDocumentedDeclaration}), where that comment would document it. Its
	 * line comments, which nothing may follow, go into one comment trailing the folded line, or, when
	 * that line leaves a block comment or text block open, on a line of their own above the statement
	 * the name is in ({@link AstQuery#enclosingStatement}, {@link #lineAbove}), at its indentation.
	 * When the fold would put code under a directive ({@link #foldMovesUnderDirective}), the line
	 * break stays instead: the first line keeps what came before the name, and its line comments, and
	 * the last line takes the block comments and the simple name in place of the name.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt strip(
			@Nonnull List<String> lines,
			@Nonnull DetailAST name,
			@Nonnull TextSpan span,
			@Nonnull String simpleName,
			@Nonnull Set<String> importsToAdd
	) {
		for (var segment = AstText.firstRealChild(name); segment.getType() == TokenTypes.DOT; segment = AstText.firstRealChild(segment)) {
			if (segment.findFirstToken(TokenTypes.ANNOTATIONS) != null)
				return new SkipResult(SkipMessages.IMPORT_SKIP_QUALIFIER_ANNOTATION);
		}

		final var annotations = name.findFirstToken(TokenTypes.ANNOTATIONS);
		if (annotations != null && repeatsAnnotationInFront(name, annotations))
			return new SkipResult(SkipMessages.IMPORT_SKIP_REPEATED_ANNOTATION);
		final var replaced = annotations == null
				? span
				: new TextSpan(span.start(), requireNonNull(AstSpan.spanStart(lines, annotations)));
		final var blockComments = new ArrayList<String>();
		final var lineComments = new ArrayList<String>();
		for (var comment : SpanComments.insideOnOneLine(lines, replaced)) {
			// a directive acts on the line it is written on, which a fold joins to others, and a column
			// directive on what follows it on that line too, which moving it in front of the name changes
			if (SourceComments.isColumnDirective(comment)
					|| replaced.start().line() != replaced.end().line()
							&& SourceComments.isAnyDirective(comment))
				return new SkipResult(SkipMessages.IMPORT_SKIP_UNMOVABLE_COMMENT);
			(comment.startsWith("//") ? lineComments : blockComments).add(comment);
		}
		if (!SpanComments.mergeable(lineComments))
			return new SkipResult(SkipMessages.FIX_UNMERGEABLE_COMMENT);

		final var edges = SpanEdges.of(
				lines, replaced.start().line(), replaced.start().index(), replaced.end().line(), replaced.end().index()
		);
		final var carried = blockComments.isEmpty() ? "" : String.join(" ", blockComments) + ' ';
		final var kept = annotations == null ? simpleName : "";
		var body = carried + kept;
		var suffix = edges.suffix();
		// the lines from the one after the folded line to the one the name ends on, past an annotation on its last segment
		final var after = new ArrayList<String>();
		if (blockComments.stream().anyMatch(DocComments::isDocComment) && startsDocumentedDeclaration(name)) {
			final var docs = ' ' + carried.strip();
			if (annotations == null)
				body = kept + docs;
			else if (span.end().line() == replaced.end().line()) {
				final var nameEnd = span.end().index() - replaced.end().index();
				body = "";
				suffix = suffix.substring(0, nameEnd) + docs + suffix.substring(nameEnd);
			}
			else {
				body = "";
				after.addAll(lines.subList(replaced.end().line() + 1, span.end().line() + 1));
				final var last = after.removeLast();
				after.add(last.substring(0, span.end().index()) + docs + last.substring(span.end().index()));
			}
		}
		final var trailing = SpanComments.merge(lineComments);
		final var replacement = new ArrayList<String>();
		var from = replaced.start().line();
		if (replaced.start().line() != replaced.end().line() && !edges.prefix().isBlank()
				&& foldMovesUnderDirective(lines, replaced)) {
			replacement.add(edges.prefix().stripTrailing() + (trailing.isEmpty() ? "" : ' ' + trailing));
			replacement.add(LineText.extractIndent(lines.get(replaced.end().line())) + body + suffix);
		}
		else {
			final var rewritten = edges.prefix() + SpanCarry.separated(lines, replaced, body) + suffix;
			if (trailing.isEmpty())
				replacement.add(rewritten);
			else if (!edges.appendableComment(trailing).isEmpty())
				replacement.add(rewritten + ' ' + trailing);
			else {
				from = lineAbove(lines, AstQuery.enclosingStatement(name));
				replacement.add(LineText.extractIndent(lines.get(from)) + trailing);
				replacement.addAll(lines.subList(from, replaced.start().line()));
				replacement.add(rewritten);
			}
		}
		replacement.addAll(after);
		return new FixResult(from, replaced.end().line() + after.size(), replacement, importsToAdd);
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var name = FixerAst.locate(lines, lineIndex, column, PreferImportCheck::reportedNameAt);
		if (name == null)
			return FixerAst.noTarget(lines, lineIndex, column);
		// the tree was parsed from these lines, so both ends of the name sit on one of them
		final var span = requireNonNull(AstSpan.nameSpan(lines, name));
		final var fqn = AstText.dottedName(name);
		final var simpleName = fqn.substring(fqn.lastIndexOf('.') + 1);
		return strip(
				lines,
				name,
				span,
				simpleName,
				PreferImportCheck.importNeeded(name, fqn, FixContext.getFilePath()) ? Set.of(fqn) : Set.of()
		);
	}
}