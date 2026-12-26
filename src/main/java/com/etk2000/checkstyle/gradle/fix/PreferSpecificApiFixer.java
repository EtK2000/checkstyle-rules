package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ast.AstQuery.argumentsIn;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.afterLparenOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.argumentsOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.asReceiver;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.discardsAComment;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.firstCommaOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.parenthesizeIfNeeded;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.receiverOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.reemittableReceiverOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.rparenOf;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.spliceNegated;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.spliceNode;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.spliceSpan;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.spliceTail;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.spliceTailToLparen;
import static com.etk2000.checkstyle.gradle.fix.AstSplice.textBetween;
import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.PreferSpecificApiCheck;
import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiRule;
import com.etk2000.checkstyle.PreferSpecificApiCheck.ApiTarget;
import com.etk2000.checkstyle.PreferSpecificApiCheck.AssertImport;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.AstSplice.Rewrite;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Rewrites the one call the check reported, located through
 * {@link PreferSpecificApiCheck#locateAt} rather than by matching the line's text.
 *
 * <p>Every rewrite is a splice of one or two spans on one line, except a {@code replaceAll} whose
 * replacement literal is respelled on a later line, and the spans are anchored so
 * that the parts the rewrite keeps are never re-generated from the tree. A tail rewrite starts
 * at the {@code .} introducing the call's own name, so a receiver spanning several lines is left
 * untouched instead of being flattened. Argument text that survives a rewrite is copied verbatim
 * from the source rather than re-sliced per argument, so a comment between two arguments survives
 * with it.
 */
class PreferSpecificApiFixer implements CheckstyleFixer {
	/** The single argument of {@code call} as a call itself, or null when it is not one. */
	@CheckReturnValue
	@Nullable
	private static DetailAST innerCallOf(@Nonnull DetailAST call) {
		final var arguments = argumentsIn(call);
		if (arguments.size() != 1)
			return null;
		final var argument = arguments.getFirst();
		final var inner = argument.getType() == TokenTypes.EXPR ? argument.getFirstChild() : argument;
		return inner != null && inner.getType() == TokenTypes.METHOD_CALL ? inner : null;
	}

	/**
	 * Drops the literal argument and renames the call. Both edits are spliced into the one line
	 * in right-to-left order so the first does not invalidate the second's offsets, and the text
	 * between the surviving arguments is never regenerated, so a comment among them survives.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteAssertion(@Nonnull List<String> lines, @Nonnull ApiTarget target) {
		final var call = target.node();
		final var replacement = requireNonNull(target.replacement());
		final var literal = requireNonNull(target.argument());
		final var arguments = argumentsIn(call);
		final var index = arguments.indexOf(literal);
		if (index < 0)
			return null;

		// take the separator on whichever side exists, so exactly one comma goes with the argument
		final var dropFrom = index == 0
				? AstSpan.spanStart(lines, literal)
				: AstSpan.spanEnd(lines, arguments.get(index - 1));
		final var dropTo = index == 0
				? AstSpan.spanStart(lines, arguments.get(index + 1))
				: AstSpan.spanEnd(lines, literal);

		final var head = AstSpan.spanStart(lines, call);
		final var afterLparen = afterLparenOf(lines, call);
		if (dropFrom == null || dropTo == null || head == null || afterLparen == null)
			return null;
		// the ( sits between the head and the dropped span, so it shares their line
		if (dropFrom.line() != head.line() || dropTo.line() != head.line())
			return null;

		final String prefix;
		if (receiverOf(call) == null)
			prefix = "";
		else {
			final var text = reemittableReceiverOf(lines, call);
			if (text == null)
				return null;
			prefix = text + ".";
		}

		// this arm is the one rewrite that never reaches spliceSpan, so the comment guard has to be
		// applied by hand to both spans it rewrites: the head it regenerates and the argument it
		// drops. A queued import is discarded with the null, so refusing here is clean
		if (discardsAComment(lines, head, afterLparen, prefix + replacement + "(")
				|| discardsAComment(lines, dropFrom, dropTo, ""))
			return null;

		final var line = lines.get(head.line());
		final var withoutLiteral = line.substring(0, dropFrom.index()) + line.substring(dropTo.index());
		return new Rewrite(
				head.line(),
				withoutLiteral.substring(0, head.index()) + prefix + replacement + "("
						+ withoutLiteral.substring(afterLparen.index())
		);
	}

	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteCollectionsSort(@Nonnull List<String> lines, @Nonnull DetailAST call) {
		final var arguments = argumentsIn(call);
		if (arguments.isEmpty() || arguments.size() > 2)
			return null;

		final var afterLparen = afterLparenOf(lines, call);
		final var rparen = rparenOf(lines, call);
		if (arguments.size() == 1) {
			final var list = textBetween(lines, afterLparen, rparen);
			return list == null
					? null
					: spliceNode(lines, call, asReceiver(arguments.getFirst(), list.strip()) + ".sort(null)");
		}

		final var comma = firstCommaOf(lines, call);
		if (comma == null)
			return null;
		final var list = textBetween(lines, afterLparen, comma);
		final var comparator = textBetween(lines, new TextPos(comma.line(), comma.index() + 1), rparen);
		if (list == null || comparator == null)
			return null;
		return spliceNode(
				lines, call, asReceiver(arguments.getFirst(), list.strip()) + ".sort(" + comparator.strip() + ")"
		);
	}

	/** A size/length or strip-length comparison against zero, collapsed to the boolean-returning call. */
	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteComparison(
			@Nonnull List<String> lines,
			@Nonnull ApiTarget target,
			@Nonnull String suffix
	) {
		final var subject = target.argument();
		final var replacement = target.replacement();
		if (subject == null || replacement == null)
			return null;
		final var receiverText = reemittableReceiverOf(lines, subject);
		if (receiverText == null)
			return null;
		// both detectors spell the negated form with a leading '!', whatever follows it
		return replacement.startsWith("!")
				? spliceNegated(lines, target.node(), receiverText + suffix)
				: spliceNode(lines, target.node(), receiverText + suffix);
	}

	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteIndexOfChar(@Nonnull List<String> lines, @Nonnull ApiTarget target) {
		final var literal = target.argument();
		if (literal == null || literal.getType() != TokenTypes.STRING_LITERAL)
			return null;
		final var charLiteral = PreferSpecificApiCheck.stringLiteralToCharLiteral(literal.getText());
		return charLiteral == null ? null : spliceNode(lines, literal, charLiteral);
	}

	/**
	 * {@code r.get(r.size() - 1)} to {@code r.getLast()}, which evaluates {@code r} once where the
	 * source evaluated it twice. Safe only for a receiver with no side effects, so a call like
	 * {@code getList().remove(getList().size() - 1)} is refused rather than quietly changing how
	 * many times {@code getList()} runs.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteLastAccess(
			@Nonnull List<String> lines,
			@Nonnull DetailAST call,
			@Nonnull String suffix
	) {
		final var receiver = receiverOf(call);
		if (receiver == null || !AstQuery.isSideEffectFree(receiver))
			return null;
		return spliceTail(lines, call, call, suffix);
	}

	/**
	 * {@code s.replaceAll("x", "a\\\\b")} to {@code s.replace("x", "a\\b")}: the method name and
	 * the replacement literal are two edits, and the literal may sit on a later line than the
	 * {@code (}, so the result covers every line from the first edit to the second. The literal
	 * lies after the {@code (}, so editing it first leaves the method name's position intact.
	 */
	@CheckReturnValue
	@Nullable
	private static FixResult rewriteRespelledReplaceAll(@Nonnull List<String> lines, @Nonnull ApiTarget target) {
		final var respelled = target.replacement();
		final var literal = target.argument();
		if (respelled == null || literal == null)
			return null;

		final var literalEdit = spliceNode(lines, literal, respelled);
		if (literalEdit == null)
			return null;
		final var edited = new ArrayList<>(lines);
		edited.set(literalEdit.line(), literalEdit.text());

		final var methodEdit = spliceTailToLparen(edited, target.node(), target.node(), ".replace(");
		if (methodEdit == null)
			return null;
		edited.set(methodEdit.line(), methodEdit.text());
		return new FixResult(
				methodEdit.line(),
				literalEdit.line(),
				List.copyOf(edited.subList(methodEdit.line(), literalEdit.line() + 1))
		);
	}

	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteStreamFindFirst(@Nonnull List<String> lines, @Nonnull DetailAST call) {
		final var findFirst = receiverOf(call);
		final var stream = receiverOf(findFirst);
		if (stream == null)
			return null;
		final var receiverText = reemittableReceiverOf(lines, stream);
		return receiverText == null ? null : spliceNegated(lines, call, receiverText + ".isEmpty()");
	}

	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteStringFormat(@Nonnull List<String> lines, @Nonnull DetailAST call) {
		final var arguments = argumentsIn(call);
		if (arguments.size() < 2)
			return null;
		final var first = arguments.getFirst();
		final var inner = first.getType() == TokenTypes.EXPR ? first.getFirstChild() : first;
		if (inner == null || inner.getType() != TokenTypes.STRING_LITERAL)
			return null;

		final var comma = firstCommaOf(lines, call);
		if (comma == null)
			return null;
		final var format = AstSpan.sliceNode(lines, first);
		final var rest = textBetween(lines, new TextPos(comma.line(), comma.index() + 1), rparenOf(lines, call));
		if (format == null || rest == null)
			return null;
		return spliceNode(lines, call, format + ".formatted(" + rest.strip() + ")");
	}

	@CheckReturnValue
	@Nullable
	private static Rewrite rewriteToArray(@Nonnull List<String> lines, @Nonnull ApiTarget target) {
		final var typeName = target.replacement();
		final var arguments = argumentsIn(target.node());
		if (typeName == null || arguments.size() != 1)
			return null;
		final var argument = arguments.getFirst();
		final var inner = argument.getType() == TokenTypes.EXPR ? argument.getFirstChild() : argument;
		return inner == null ? null : spliceNode(lines, inner, typeName + "[]::new");
	}

	/** The rewritten line, or null when this target cannot be rewritten here. */
	@CheckReturnValue
	@Nullable
	private static Rewrite rewrittenLine(
			@Nonnull List<String> lines,
			@Nonnull ApiTarget target,
			@Nonnull Set<String> imports
	) {
		final var node = target.node();
		return switch (target.rule()) {
			case ARRAYS_AS_LIST -> {
				imports.add("java.util.List");
				yield spliceSpan(lines, AstSpan.spanStart(lines, node), afterLparenOf(lines, node), "List.of(");
			}
			case ASSERT -> rewriteAssertion(lines, target);
			case COLLECT_TO_LIST -> spliceTail(lines, node, node, ".toList()");
			case COLLECTIONS_COPY_OF, COLLECTIONS_FACTORY -> {
				final var prefix = target.replacement();
				if (prefix == null)
					yield null;
				imports.add("java.util." + prefix.substring(0, prefix.indexOf('.')));
				yield spliceSpan(lines, AstSpan.spanStart(lines, node), afterLparenOf(lines, node), prefix + "(");
			}
			case COLLECTIONS_SORT -> rewriteCollectionsSort(lines, node);
			case EQUALS_EMPTY -> spliceTail(lines, node, node, ".isEmpty()");
			case GET_FIRST -> spliceTail(lines, node, node, ".getFirst()");
			case GET_LAST -> rewriteLastAccess(lines, node, ".getLast()");
			case INDEX_OF_CHAR -> rewriteIndexOfChar(lines, target);
			// the check reports this one but no rewrite is defined: contains() takes the needle,
			// not the comparison, so the edit is a restructure rather than a substitution
			case INDEX_OF_CONTAINS -> null;
			case MAP_CHAIN -> {
				final var method = target.replacement();
				yield method == null
						? null
						: spliceTailToLparen(lines, receiverOf(node), node, "." + method + "(");
			}
			case REMOVE_FIRST -> spliceTail(lines, node, node, ".removeFirst()");
			case REMOVE_LAST -> rewriteLastAccess(lines, node, ".removeLast()");
			case REPLACE_ALL -> spliceTailToLparen(lines, node, node, ".replace(");
			case SIZE_IS_EMPTY -> rewriteComparison(lines, target, ".isEmpty()");
			case STREAM_COUNT -> spliceTail(lines, receiverOf(node), node, ".size()");
			case STREAM_FIND_FIRST -> rewriteStreamFindFirst(lines, node);
			case STREAM_FOR_EACH -> spliceTailToLparen(lines, receiverOf(node), node, ".forEach(");
			case STRING_FORMAT_FORMATTED -> rewriteStringFormat(lines, node);
			case STRING_FORMAT_STRIP -> {
				final var only = argumentsOf(lines, node);
				final var arguments = argumentsIn(node);
				yield only == null || arguments.size() != 1
						? null
						: spliceNode(lines, node, parenthesizeIfNeeded(node, arguments.getFirst(), only.strip()));
			}
			case STRIP_IS_BLANK -> spliceTail(lines, target.argument(), node, ".isBlank()");
			case STRIP_LENGTH_IS_BLANK -> rewriteComparison(lines, target, ".isBlank()");
			case TO_ARRAY_GENERATOR -> rewriteToArray(lines, target);
			case UNMODIFIABLE_AS_LIST -> {
				final var inner = innerCallOf(node);
				if (inner == null)
					yield null;
				final var arguments = argumentsOf(lines, inner);
				if (arguments == null)
					yield null;
				imports.add("java.util.List");
				yield spliceNode(lines, node, "List.of(" + arguments + ")");
			}
		};
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var filePath = FixContext.getFilePath();
		final var target = FixerAst.locate(
				lines,
				lineIndex,
				charColumn,
				(root, line, column) -> PreferSpecificApiCheck.locateAt(
						root, line, column, PreferSpecificApiCheck.siblingTypesBeside(filePath, root)
				)
		);
		if (target == null)
			return FixerAst.noTarget(lines, lineIndex, charColumn);
		if (PreferSpecificApiCheck.listOfCopiesArray(target.rule(), target.node()))
			return new SkipResult(SkipMessages.PREFER_API_SKIP_COPY);

		if (target.rule() == ApiRule.REPLACE_ALL && target.replacement() != null) {
			final var respelled = rewriteRespelledReplaceAll(lines, target);
			return respelled == null ? new SkipResult(SkipMessages.PREFER_API_SKIP) : respelled;
		}

		final var imports = new TreeSet<String>();
		if (target.rule() == ApiRule.ASSERT && receiverOf(target.node()) == null) {
			final var replacement = requireNonNull(target.replacement());
			final var assertImport = PreferSpecificApiCheck.assertImportFor(target.node(), replacement);
			if (assertImport == AssertImport.CONFLICT)
				return new SkipResult(SkipMessages.PREFER_API_ASSERT_SKIP_IMPORT_CONFLICT);
			if (assertImport == AssertImport.SHADOWED)
				return new SkipResult(SkipMessages.PREFER_API_ASSERT_SKIP_REPLACEMENT_SHADOWED);
			if (assertImport == AssertImport.ADD)
				imports.add("static " + PreferSpecificApiCheck.junitHolderFqcn(target.node()) + "." + replacement);
		}
		final var rewritten = rewrittenLine(lines, target, imports);
		if (rewritten == null)
			return new SkipResult(SkipMessages.PREFER_API_SKIP);

		return new FixResult(rewritten.line(), rewritten.line(), List.of(rewritten.text()), imports);
	}
}