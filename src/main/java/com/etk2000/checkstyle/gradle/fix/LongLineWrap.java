package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ast.DocComments.position;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.EmptyBodyCheck;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineColumns;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.MultilineCallFormattingCheck;
import com.etk2000.checkstyle.SourceComments;
import com.etk2000.checkstyle.SourceComments.Comment;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.DocComments;
import com.etk2000.checkstyle.format.ArgLayoutClassifier;
import com.etk2000.checkstyle.format.JavaArgListReformatter;
import com.etk2000.checkstyle.format.JavaArgListReformatter.Layout;
import com.etk2000.checkstyle.format.JavaSpanReindenter;
import com.etk2000.checkstyle.format.JavaTernaryReformatter;
import com.etk2000.checkstyle.format.SpanReformat;
import com.etk2000.checkstyle.format.SpanReformat.Reformatted;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Shortens the lines a fix pass left longer than the configured line limit. One step
 * rewrites one line, the first of these that applies:
 * <ol>
 * <li>the comments written wholly on it move onto lines of their own. A line inside a case group,
 * a switch rule's arm, an array initializer, an annotation's array value or arguments, an argument
 * list, a parameter list or record components gets them directly above itself; a line of an
 * {@code else}, {@code catch} or {@code finally}, or of its body without braces, above that keyword;
 * any other line above the statement it belongs to, past its annotations. Either goes past the
 * comments right above it. A block comment right before an argument labels it and stays, while a doc
 * comment after code, a comment that keeps a no-op ({@link #keepsNoOp}) and one with a unicode escape
 * that may end it ({@link SpanComments#mergeable}) keep every comment of the line where it is, as
 * does an escaped delimiter in the line's code ({@link SpanReformat#hasEscapedDelimiter});</li>
 * <li>a declaration of several names wraps after its commas ({@link LineLength#wrapFieldList});</li>
 * <li>a binary expression written wholly on the line breaks before the operators of its loosest
 * level, keeping parenthesized and tighter-binding parts whole: as many operands as fit stay on each
 * line, and each line after the first starts with its operator two tabs deeper. It is taken only
 * when the first line fits and the last is no short comparison ({@link #isShortComparison}), for the
 * whole value of a {@code return}, {@code yield}, switch rule's arrow, assignment statement or
 * declarator, a condition, a {@code case} guard (after the operators and lists of the arm's body:
 * {@link #bodySplitFirst}), an argument or annotation value alone on its line, an expression lambda's
 * body, a ternary branch led by its {@code ?} or {@code :}, a ternary condition ending the line, or
 * the operand a line led by its operator holds. A {@code &&} or {@code ||} expression the line holds
 * only a part of breaks too, and the lines after the first keep the line's indent when it is led by
 * an operator of that level ({@link #continuedBreak});</li>
 * <li>a declaration or statement assigning with {@code =} or a compound operator breaks after the
 * operator when the line below then fits, or its first operand does ({@link #settlesBelow});</li>
 * <li>the {@code &&} or {@code ||} of a parenthesized group written wholly on the line breaks as an
 * operator of step 3 does, the outermost group first and of several side by side the last, outside a
 * {@code for} header and any list opened or closed on the line. One in a short comparison's operand
 * ({@link #isInShortComparison}) stays whole, as does one followed by the line's long part
 * ({@link #leavesLongTail});</li>
 * <li>a parenthesized list written wholly on the line splits: a call's arguments, a declaration's
 * parameters or record components, an annotation's or an enum constant's arguments, a try's
 * resources, but nothing in a {@code for} header. The outermost goes first, the last of several side
 * by side (a chain's last call, unless its arguments are short: {@link #widestOfChain}), and a list
 * it cannot split gives way to the ones inside it that the multi-line call layout lets split
 * on their own. The items share one line two tabs deeper when that fits, else each gets its own
 * (record components always do), and the {@code )} returns to the line's indent
 * ({@link JavaArgListReformatter}). An argument list that keeps its first argument on the {@code (}
 * line ({@link ArgLayoutClassifier#isInlineBlockConfiguration}) breaks inside that argument instead:
 * after an expression lambda's arrow, inside a block lambda's braces, or before a chained
 * constructor's first call;</li>
 * <li>a ternary breaks before its {@code ?} and its {@code :}: as {@link JavaTernaryReformatter} lays
 * it out when it is the sole argument of a call, {@code new}, {@code super(...)}, {@code this(...)}
 * or an enum constant (or follows {@code this} or a resource id) and the calls around it on the line
 * may stay whole, otherwise the branches two tabs deeper, when it leads the line, follows a
 * {@code ?} or {@code :} leading it, is returned, or is the value of an assignment statement or a
 * statement-level declarator. One whose condition holds a {@code &&} or {@code ||}, or whose
 * condition's call to split has short arguments ({@link #hasShortCallCondition}), goes before the two
 * steps above. A call's sole argument only does when its condition holds a {@code &&} or {@code ||} and
 * the list that would split ({@link #isInCondition});</li>
 * <li>the break of step 4 when nothing else shortens the line. An assigned value that steps 5 to 7
 * would leave a first line too long for goes here too.</li>
 * </ol>
 * The lines a step produces are new text, so the next round takes them up while they are still too
 * long. A wrap, break or split is only taken when every line it produces is shorter than the one it
 * replaces, and a moved comment ends up alone on its line, which no step moves again, so the rounds
 * end. The lines steps 2 to 8 write are indented with tabs only, a space-indented line's indent
 * counted at {@link LineLength#TAB_WIDTH} columns a tab, and a line that begins by closing a text block
 * indented from the line the text block opens on. A line holding a tool directive is left
 * alone, since the directive acts on the line it is written on. Steps 2 to 8 leave a line alone
 * when it holds any comment, and steps 3 and 5 to 7 when it holds a statement label or more than one
 * statement, or starts with a closing brace, except that steps 3 and 5 still break the condition of
 * a do-while's {@code while} on the line its body's closing brace leads.
 */
final class LongLineWrap {
	/** The {@code rewrap} that splits a line in the list of {@code owner}. */
	private record ListSplit(@Nonnull DetailAST owner, @Nonnull Rewrap rewrap) {}

	record Rewrap(int startLine, int endLine, @Nonnull List<String> replacement) {}

	/**
	 * A file's {@code lines} as one round reads them: the text the round parsed, which its rewrites of
	 * the live lines below a line leave unchanged, their columns, the nodes by line
	 * ({@link #nodesByLine}), those of them in a {@code case} guard ({@link #guardNodes}), the comments
	 * ({@link SourceComments#scan}), the lexer state each line begins in, and which calls are
	 * {@code getString} calls on a {@code Context}.
	 */
	record Round(
			@Nonnull List<String> lines,
			@Nonnull LineColumns columns,
			@Nonnull List<List<DetailAST>> nodesByLine,
			@Nonnull Set<DetailAST> guardNodes,
			@Nonnull List<Comment> comments,
			@Nonnull List<LexerState> states,
			@Nonnull Predicate<DetailAST> contextSpecial
	) {
		@CheckReturnValue
		@Nonnull
		static Round of(@Nonnull List<String> lines, @Nonnull DetailAST root) {
			final var states = new ArrayList<LexerState>(lines.size());
			var state = LexerState.NONE;
			for (var line : lines) {
				states.add(state);
				state = JavaLineScanner.stateAfter(line, state);
			}
			final var nodesByLine = LongLineWrap.nodesByLine(root, lines.size());
			final var snapshot = List.copyOf(lines);
			return new Round(
					snapshot,
					new LineColumns(snapshot),
					nodesByLine,
					LongLineWrap.guardNodes(nodesByLine),
					SourceComments.scan(lines),
					states,
					MultilineCallFormattingCheck.contextSpecialCalls(root)
			);
		}
	}

	/** The {@link #binaryLevel} of {@code ==} and {@code !=}, and of the other comparisons. */
	private static final int EQUALITY_LEVEL = 6, RELATIONAL_LEVEL = 7;
	/** The columns up to which code is too short to be worth a line of its own. */
	private static final int SHORT_WIDTH = 20;
	/** What may follow an expression that ends its line's code. */
	private static final String CLOSING = ")];,{ ";
	private static final String NO_SPACE_AFTER = "([";
	private static final String NO_SPACE_BEFORE = ",;)]";

	/**
	 * What {@code owner}'s parentheses hold, or an empty text when they are not wholly on line
	 * {@code lineIndex} or there are none.
	 */
	@CheckReturnValue
	@Nonnull
	private static String argumentsText(@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner) {
		final var open = ArgLayoutClassifier.openParen(owner);
		final var close = ArgLayoutClassifier.closeParen(owner);
		if (close == null || open.getLineNo() != lineIndex + 1 || close.getLineNo() != lineIndex + 1)
			return "";
		return round.lines().get(lineIndex).substring(
				round.columns().charIndex(open) + 1, round.columns().charIndex(close)
		).strip();
	}

	@CheckReturnValue
	@Nullable
	private static Rewrap assignmentBreak(@Nonnull Round round, int lineIndex) {
		final var line = round.lines().get(lineIndex);
		final var operator = assignmentOn(round.nodesByLine().get(lineIndex + 1), line, lineIndex + 1);
		if (operator == null)
			return null;
		final var operatorEnd = LineText.charIndexOfColumn(line, operator.getColumnNo()) + operator.getText().length();
		final var left = head(round, lineIndex, operatorEnd).stripTrailing();
		return shorter(
				round, lineIndex, List.of(left, continuation(round, lineIndex) + line.substring(operatorEnd).strip())
		);
	}

	/**
	 * The assignment operator a statement written on line {@code lineNo} breaks after: a single
	 * declarator's {@code =}, or the outermost operator of an expression statement. Null when there is
	 * none, or when the statement does not end on that line with nothing after its {@code ;}.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST assignmentOn(@Nonnull List<DetailAST> nodes, @Nonnull String line, int lineNo) {
		for (var node : nodes) {
			if (node.getType() == TokenTypes.ASSIGN && node.getParent().getType() == TokenTypes.VARIABLE_DEF) {
				final var declarator = node.getParent();
				if (isStatementLevel(declarator) && AstQuery.isSoleDeclarator(declarator)
						&& endsLine(line, semicolonOf(declarator, declarator), lineNo))
					return node;
			}
			else if (node.getType() == TokenTypes.EXPR && isExpressionStatement(node)
					&& AstQuery.isAssignmentOperator(node.getFirstChild().getType())
					&& endsLine(line, node.getNextSibling(), lineNo))
				return node.getFirstChild();
		}
		return null;
	}

	/**
	 * How many tabs the code on line {@code lineIndex} of {@code round} is indented by
	 * ({@link #indentTabs}), counted on the line the text block or block comment it begins inside
	 * opens on, whose whitespace belongs to the literal.
	 */
	@CheckReturnValue
	private static int baseTabs(@Nonnull Round round, int lineIndex) {
		var index = lineIndex;
		while (round.states().get(index).inMultilineLiteral())
			--index;
		return indentTabs(round.lines().get(index));
	}

	/**
	 * The precedence level of the binary operator {@code type}, {@code ||} the lowest at 1 and
	 * {@code *}, {@code /} and {@code %} the highest at 10, or 0 for a token that is no binary
	 * operator.
	 */
	@CheckReturnValue
	private static int binaryLevel(int type) {
		return switch (type) {
			case TokenTypes.BAND -> 5;
			case TokenTypes.BOR -> 3;
			case TokenTypes.BSR, TokenTypes.SL, TokenTypes.SR -> 8;
			case TokenTypes.BXOR -> 4;
			case TokenTypes.DIV, TokenTypes.MOD, TokenTypes.STAR -> 10;
			case TokenTypes.EQUAL, TokenTypes.NOT_EQUAL -> EQUALITY_LEVEL;
			case TokenTypes.GE, TokenTypes.GT, TokenTypes.LE, TokenTypes.LITERAL_INSTANCEOF, TokenTypes.LT -> RELATIONAL_LEVEL;
			case TokenTypes.LAND -> 2;
			case TokenTypes.LOR -> 1;
			case TokenTypes.MINUS, TokenTypes.PLUS -> 9;
			default -> 0;
		};
	}

	/**
	 * {@code guardBreak}, a break of line {@code lineIndex} in its {@code case} guard, or the split of a
	 * list in the arm's body in place of it when the line up to that list's {@code (} then fits. Null
	 * when {@code guardBreak} is.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap bodySplitFirst(@Nonnull Round round, int lineIndex, @Nullable Rewrap guardBreak) {
		if (guardBreak == null)
			return null;
		final var split = listSplit(round, lineIndex, owner -> !round.guardNodes().contains(owner));
		return split == null || overBudget(split.rewrap().replacement().getFirst()) ? guardBreak : split.rewrap();
	}

	/**
	 * Line {@code lineIndex} broken after the arrow of {@code lambda}, the expression lambda ending
	 * {@code owner}'s arguments: the body on a line of its own, then the {@code )}.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap breakAfterArrow(
			@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner, @Nonnull DetailAST lambda
	) {
		final var line = round.lines().get(lineIndex);
		final var arrowEnd = LineText.charIndexOfColumn(line, lambda.getColumnNo()) + lambda.getText().length();
		final var close = closeIndex(line, owner);
		return reindented(
				round,
				lineIndex,
				List.of(line.substring(0, arrowEnd), line.substring(arrowEnd, close).strip(), line.substring(close))
		);
	}

	/** Line {@code lineIndex} broken before the operators of {@code root}'s own level, two tabs deeper. */
	@CheckReturnValue
	@Nullable
	private static Rewrap breakAtOperators(@Nonnull Round round, int lineIndex, @Nonnull DetailAST root) {
		return breakAtOperators(round, lineIndex, root, levelOperators(root), continuation(round, lineIndex));
	}

	/**
	 * Line {@code lineIndex} broken before {@code operators}, operators of {@code root}'s own level
	 * written on it: as many operands as fit stay on each line, and each line after the first is
	 * {@code indent} and its operator. An operand too long to fit gets a line of its own. Null when the
	 * first line would not fit, the last would hold only a short comparison
	 * ({@link #isShortComparison}), nothing would move off the first, or a line would not be shorter.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap breakAtOperators(
			@Nonnull Round round,
			int lineIndex,
			@Nonnull DetailAST root,
			@Nonnull List<DetailAST> operators,
			@Nonnull String indent
	) {
		final var line = round.lines().get(lineIndex);
		final var starts = new int[operators.size()];
		for (var i = 0; i < starts.length; ++i)
			starts[i] = round.columns().charIndex(operators.get(i));
		final var wrapped = new ArrayList<String>();
		var current = head(round, lineIndex, starts[0]).stripTrailing();
		var leading = 0;
		for (var i = 0; i < starts.length; ++i) {
			final var end = i + 1 < starts.length ? starts[i + 1] : line.length();
			final var operator = operators.get(i).getText();
			final var piece = operator + " " + line.substring(starts[i] + operator.length(), end).strip();
			final var joined = current + " " + piece;
			if (overBudget(joined)) {
				wrapped.add(current);
				current = indent + piece;
				leading = i;
			}
			else
				current = joined;
		}
		wrapped.add(current);
		return wrapped.size() < 2 || overBudget(wrapped.getFirst())
				|| isShortComparison(round, operators.get(leading), root)
				? null
				: shorter(round, lineIndex, wrapped);
	}

	/**
	 * Line {@code lineIndex} broken before the first call chained onto the constructor
	 * {@code argument}, the last of {@code owner}'s arguments, starts with: the calls on a line of
	 * their own, then the {@code )}. Null when {@code argument} is not such a chain.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap breakBeforeChain(
			@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner, @Nonnull DetailAST argument
	) {
		var node = argument.getType() == TokenTypes.EXPR ? argument.getFirstChild() : argument;
		while (node.getType() == TokenTypes.DOT || node.getType() == TokenTypes.METHOD_CALL)
			node = node.getFirstChild();
		if (node.getType() != TokenTypes.LITERAL_NEW)
			return null;
		final var line = round.lines().get(lineIndex);
		final var dot = LineText.charIndexOfColumn(line, node.getParent().getColumnNo());
		final var close = closeIndex(line, owner);
		return reindented(
				round,
				lineIndex,
				List.of(
						line.substring(0, dot).stripTrailing(),
						line.substring(dot, close).strip(),
						line.substring(close)
				)
		);
	}

	/** The index into {@code line} of the {@code )} closing {@code owner}'s list. */
	@CheckReturnValue
	private static int closeIndex(@Nonnull String line, @Nonnull DetailAST owner) {
		return LineText.charIndexOfColumn(line, ArgLayoutClassifier.closeParen(owner).getColumnNo());
	}

	@CheckReturnValue
	@Nullable
	private static Rewrap commentMove(@Nonnull Round round, int lineIndex) {
		final var comments = round.comments();
		final var lines = round.lines();
		final var lineNo = lineIndex + 1;
		final var nodes = round.nodesByLine().get(lineNo);
		final var moved = new ArrayList<Comment>();
		for (var i = firstCommentReaching(comments, lineNo); i < comments.size(); ++i) {
			final var comment = comments.get(i);
			if (DocComments.line(comment.start()) > lineNo)
				break;
			if (DocComments.line(comment.end()) < lineNo)
				continue;
			if (SourceComments.isAnyDirective(comment.text()))
				return null;
			if (DocComments.line(comment.start()) != lineNo || DocComments.line(comment.end()) != lineNo
					|| labelsArgument(lines.get(lineIndex), nodes, comment))
				continue;
			if (!SpanComments.mergeable(List.of(comment.text())))
				return null;
			// moved above the statement, a doc comment trailing its code would document it, not the next declaration
			if (DocComments.isDocComment(comment.text())
					&& !leadsLine(round, lineNo, DocComments.column(comment.start())))
				return null;
			moved.add(comment);
		}
		if (moved.isEmpty())
			return null;

		var code = lines.get(lineIndex);
		for (var i = moved.size() - 1; i >= 0; --i)
			code = withoutComment(code, moved.get(i));
		// an escaped delimiter in the code can leave a literal open for javac alone, with the comment inside it
		if (code.isBlank() || nodes.isEmpty() || SpanReformat.hasEscapedDelimiter(List.of(code), 0, 0))
			return null;

		// a line led by a closing brace ends the block above it, so the comment cannot go above the line
		final var first = firstToken(nodes);
		if (first.getType() == TokenTypes.RCURLY)
			return null;
		final int top;
		final String indent;
		if (isInList(first)) {
			if (first.getType() == TokenTypes.TEXT_BLOCK_LITERAL_END || !leadsLine(round, lineNo, first.getColumnNo()))
				return null;
			top = lineIndex;
			indent = LineText.extractIndent(lines.get(lineIndex));
		}
		else {
			final var start = startOf(enclosingBranch(first));
			if (!leadsLine(round, DocComments.line(start), DocComments.column(start)))
				return null;
			top = commentTarget(round, DocComments.line(start) - 1);
			indent = LineText.extractIndent(lines.get(DocComments.line(start) - 1));
		}
		if (keepsNoOp(round, lineIndex, moved, top))
			return null;
		final var replacement = new ArrayList<String>();
		for (var comment : moved)
			replacement.add(indent + comment.text());
		replacement.addAll(lines.subList(top, lineIndex));
		replacement.add(code);
		return new Rewrap(top, lineIndex, replacement);
	}

	/**
	 * Where comments moved above the statement or branch starting on line {@code statementIndex} go:
	 * that line, climbing past every comment written on lines of its own right above it.
	 */
	@CheckReturnValue
	private static int commentTarget(@Nonnull Round round, int statementIndex) {
		final var comments = round.comments();
		var top = statementIndex;
		for (var i = SourceComments.commentsFrom(comments, position(top + 1, 0)) - 1; i >= 0; --i) {
			final var comment = comments.get(i);
			if (DocComments.line(comment.end()) != top || !standsAlone(round.lines(), comment))
				break;
			top = DocComments.line(comment.start()) - 1;
		}
		return top;
	}

	/**
	 * The indent of a line continuing the statement on line {@code lineIndex}: two tabs deeper
	 * ({@link #baseTabs}).
	 */
	@CheckReturnValue
	@Nonnull
	private static String continuation(@Nonnull Round round, int lineIndex) {
		return "\t".repeat(baseTabs(round, lineIndex) + 2);
	}

	/**
	 * Line {@code lineIndex} broken before the {@code &&} or {@code ||} of {@code last}'s own level
	 * written on it, {@code last} being the last of them, when the line holds only a part of the
	 * expression around them. The operator leading the line at {@code lead} ({@link #leadPosition})
	 * stays, and the lines after it take its indent when it is of that level. Null when the expression
	 * is not all of what holds it ({@link #fillsContext}) or is in parentheses, another of its operators
	 * is on the line, or the line ends inside an operand ({@link #endsBetweenOperands}).
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap continuedBreak(@Nonnull Round round, int lineIndex, @Nonnull DetailAST last, long lead) {
		final var lineNo = lineIndex + 1;
		final var type = last.getType();
		final var operators = new ArrayList<DetailAST>();
		for (var node = last; node.getType() == type && node.getLineNo() == lineNo; node = node.getFirstChild())
			operators.add(node);
		Collections.reverse(operators);
		final var isLed = position(operators.getFirst()) == lead;
		if (isLed)
			operators.removeFirst();
		if (operators.isEmpty())
			return null;
		var isLeadOperand = false;
		var root = last;
		while (!isInParentheses(root) && binaryLevel(root.getParent().getType()) != 0) {
			final var operator = root.getParent();
			if (operator.getLineNo() == lineNo) {
				if (position(operator) != lead || root != operator.getLastChild())
					return null;
				isLeadOperand = true;
			}
			root = operator;
		}
		if (isInParentheses(root))
			return null;
		final var rootLine = DocComments.line(startOf(root));
		final var start = isLed ? lead : startOf(last);
		if (!isLed && !isLeadOperand && rootLine != lineNo
				|| isExcluded(last, start, lineNo) || !endsBetweenOperands(round, root, lineNo)
				|| !fillsContext(round, root, leadPosition(round, rootLine), AstQuery.lastLine(root)))
			return null;
		final var indent = isLed ? "\t".repeat(baseTabs(round, lineIndex)) : continuation(round, lineIndex);
		return breakAtOperators(round, lineIndex, last, operators, indent);
	}

	/**
	 * The token ending the statement-level {@code declarator}: the {@code ,} after it, or the
	 * {@code ;} of its declaration ({@link #semicolonOf}) when it is the last.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST declaratorEnd(@Nonnull DetailAST declarator) {
		final var next = declarator.getNextSibling();
		if (next != null && next.getType() == TokenTypes.COMMA)
			return next;
		var first = declarator;
		while (first.getPreviousSibling() != null && first.getPreviousSibling().getType() == TokenTypes.COMMA)
			first = first.getPreviousSibling().getPreviousSibling();
		return semicolonOf(first, declarator);
	}

	@CheckReturnValue
	@Nullable
	private static Rewrap declaratorWrap(@Nonnull Round round, int lineIndex) {
		final var lines = round.lines();
		final var line = lines.get(lineIndex);
		for (var node : round.nodesByLine().get(lineIndex + 1)) {
			if (node.getType() != TokenTypes.VARIABLE_DEF || !isStatementLevel(node) || AstQuery.isSoleDeclarator(node))
				continue;
			final var names = new ArrayList<String>();
			var declarator = node;
			while (true) {
				final var comma = declarator.getNextSibling();
				final var isLast = comma == null || comma.getType() != TokenTypes.COMMA;
				final var end = isLast ? semicolonOf(node, declarator) : comma;
				if (isLast ? !endsLine(line, end, lineIndex + 1) : end.getLineNo() != lineIndex + 1)
					return null;
				names.add(
						line.substring(
								nameIndex(line, declarator), LineText.charIndexOfColumn(line, end.getColumnNo())
						).strip()
				);
				if (isLast)
					break;
				declarator = comma.getNextSibling();
			}
			final var wrapped = LineLength.wrapFieldList(
					head(round, lineIndex, nameIndex(line, node)), names, ";", continuation(round, lineIndex)
			);
			return wrapped.size() < 2 ? null : shorter(round, lineIndex, wrapped);
		}
		return null;
	}

	/**
	 * The innermost {@code else}, {@code catch} or {@code finally} of {@code node}'s own statement
	 * ({@link AstQuery#enclosingStatement}) that {@code node} is written in, or that statement when it
	 * is in none.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST enclosingBranch(@Nonnull DetailAST node) {
		final var statement = AstQuery.enclosingStatement(node);
		for (var ancestor = node; ancestor != statement; ancestor = ancestor.getParent()) {
			final var type = ancestor.getType();
			if (type == TokenTypes.LITERAL_CATCH || type == TokenTypes.LITERAL_ELSE
					|| type == TokenTypes.LITERAL_FINALLY)
				return ancestor;
		}
		return statement;
	}

	/**
	 * Whether the binary expression {@code root} ends on line {@code lineNo}, or goes on below it with
	 * an operator that is in no parentheses {@code root} is not in.
	 */
	@CheckReturnValue
	private static boolean endsBetweenOperands(@Nonnull Round round, @Nonnull DetailAST root, int lineNo) {
		if (AstQuery.lastLine(root) == lineNo)
			return true;
		var next = lineNo + 1;
		while (round.nodesByLine().get(next).isEmpty())
			++next;
		var node = firstToken(round.nodesByLine().get(next));
		while (node != root && !isInParentheses(node) && binaryLevel(node.getType()) != 0)
			node = node.getParent();
		return node == root;
	}

	/** Whether {@code semicolon} is on line {@code lineNo}, {@code line}, with nothing after it. */
	@CheckReturnValue
	private static boolean endsLine(@Nonnull String line, @Nonnull DetailAST semicolon, int lineNo) {
		return semicolon.getLineNo() == lineNo
				&& line.substring(LineText.charIndexOfColumn(line, semicolon.getColumnNo()) + 1).isBlank();
	}

	/**
	 * Line {@code lineIndex} with the statements of {@code body}, a block lambda's body written on it,
	 * each on a line of its own between the braces. Null for an empty body.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap expandLambdaBody(@Nonnull Round round, int lineIndex, @Nonnull DetailAST body) {
		final var line = round.lines().get(lineIndex);
		final var starts = new ArrayList<Integer>();
		for (var child = body.getFirstChild(); child != null; child = child.getNextSibling()) {
			final var previous = child.getPreviousSibling();
			final var type = child.getType();
			// a declaration list's later declarators continue its statement, their type copied from the first
			if (type != TokenTypes.COMMA && type != TokenTypes.RCURLY && type != TokenTypes.SEMI
					&& (previous == null || previous.getType() != TokenTypes.COMMA))
				starts.add(LineText.charIndexOfColumn(line, DocComments.column(startOf(child))));
		}
		if (starts.isEmpty())
			return null;
		final var end = LineText.charIndexOfColumn(line, body.getLastChild().getColumnNo());
		final var parts = new ArrayList<String>();
		parts.add(line.substring(0, LineText.charIndexOfColumn(line, body.getColumnNo()) + 1));
		for (var i = 0; i < starts.size(); ++i)
			parts.add(line.substring(starts.get(i), i + 1 < starts.size() ? starts.get(i + 1) : end).strip());
		parts.add(line.substring(end));
		return reindented(round, lineIndex, parts);
	}

	/**
	 * Whether {@code root}, a binary expression ending on line {@code lastLine} whose first line is led
	 * by the code at {@code lead} ({@link #leadPosition}), is all of what holds it there: the value of a
	 * {@code return}, {@code yield} or switch rule's arrow, of an assignment statement or a
	 * statement-level declarator; the condition of an {@code if}, {@code while}, {@code do}-{@code while}
	 * or {@code switch}; a {@code case} guard; an argument a list split left on a line of its own, or an
	 * annotation's single value; the body of an expression lambda, which counts as leading the line when
	 * nothing comes before it; a ternary's branch led by its {@code ?} or {@code :}, which a ternary
	 * around it then holds as one of its own branches, or its condition when the {@code ?} is on a later
	 * line. What ends it (a statement's {@code ;}, a condition's {@code )}, an argument's {@code ,} or
	 * the list's {@code )} on a later line) must end {@code lastLine}, unless it is a ternary's condition
	 * or true branch, whose ternary goes on past the line.
	 */
	@CheckReturnValue
	private static boolean fillsContext(@Nonnull Round round, @Nonnull DetailAST root, long lead, int lastLine) {
		final var line = round.lines().get(lastLine - 1);
		var node = root;
		var assigned = false;
		var endsHere = true;
		var led = false;
		while (true) {
			final var parent = node.getParent();
			switch (parent.getType()) {
				case TokenTypes.ANNOTATION -> {
					return (led || startOf(node) == lead)
							&& (!endsHere || ArgLayoutClassifier.closeParen(parent).getLineNo() > lastLine);
				}
				case TokenTypes.ELIST -> {
					if (!ArgLayoutClassifier.isCallLike(parent.getParent()) || !led && startOf(node) != lead)
						return false;
					if (!endsHere)
						return true;
					final var next = node.getNextSibling();
					return next != null
							? endsLine(line, next, lastLine)
							: ArgLayoutClassifier.closeParen(parent.getParent()).getLineNo() > lastLine;
				}
				case TokenTypes.EXPR -> {
					if (assigned) {
						return isExpressionStatement(parent)
								&& (!endsHere || endsLine(line, parent.getNextSibling(), lastLine));
					}
					node = parent;
				}
				case TokenTypes.LAMBDA -> {
					led |= startOf(node) == lead;
					node = parent;
				}
				case TokenTypes.LITERAL_DO, TokenTypes.LITERAL_IF, TokenTypes.LITERAL_SWITCH,
				     TokenTypes.LITERAL_WHILE -> {
					return !endsHere || node.getNextSibling().getLineNo() == lastLine;
				}
				case TokenTypes.LITERAL_RETURN, TokenTypes.LITERAL_YIELD, TokenTypes.SWITCH_RULE -> {
					return !endsHere || endsLine(line, node.getNextSibling(), lastLine);
				}
				case TokenTypes.LITERAL_WHEN -> {
					return true;
				}
				case TokenTypes.QUESTION -> {
					final var colon = parent.findFirstToken(TokenTypes.COLON);
					final var start = position(node);
					if (start < position(parent)) {
						if (parent.getLineNo() == lastLine)
							return false;
						endsHere = false;
					}
					else {
						final var isTrueBranch = start < position(colon);
						if (isTrueBranch && colon.getLineNo() <= lastLine
								|| !led && position(isTrueBranch ? parent : colon) != lead)
							return false;
						if (isTrueBranch)
							endsHere = false;
						led = true;
					}
					node = parent;
				}
				default -> {
					if (!AstQuery.isAssignmentOperator(parent.getType()))
						return false;
					final var target = parent.getParent();
					if (target.getType() == TokenTypes.VARIABLE_DEF) {
						return isStatementLevel(target)
								&& (!endsHere || endsLine(line, declaratorEnd(target), lastLine));
					}
					if (target.getType() != TokenTypes.EXPR && !AstQuery.isAssignmentOperator(target.getType()))
						return false;
					assigned = true;
					node = parent;
				}
			}
		}
	}

	/**
	 * The first node {@code matches} accepts in the condition of the ternary {@code question}, outside
	 * the arguments of its calls, later operands before earlier ones, or null when it accepts none.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST findInCondition(@Nonnull DetailAST question, @Nonnull Predicate<DetailAST> matches) {
		final var stack = new ArrayDeque<DetailAST>();
		for (var child = question.getFirstChild(); position(child) < position(question); child = child.getNextSibling())
			stack.push(child);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (matches.test(node))
				return node;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child.getType() != TokenTypes.ELIST)
					stack.push(child);
			}
		}
		return null;
	}

	/**
	 * The index of the first of {@code comments} that could reach line {@code lineNo}: the last one
	 * starting before it, which a block comment may run on from, or else the first starting on it.
	 */
	@CheckReturnValue
	private static int firstCommentReaching(@Nonnull List<Comment> comments, int lineNo) {
		return Math.max(0, SourceComments.commentsFrom(comments, position(lineNo, 0)) - 1);
	}

	/**
	 * The innermost of {@code nodes}, the nodes of one line sorted by column, at the line's first
	 * column: the token the line's code starts with, rather than a node that merely starts there too.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST firstToken(@Nonnull List<DetailAST> nodes) {
		var first = nodes.getFirst();
		for (var i = 1; i < nodes.size() && nodes.get(i).getColumnNo() == first.getColumnNo(); ++i)
			first = nodes.get(i);
		return first;
	}

	/** The nodes of {@code nodesByLine} written in a {@code case} guard, and not in a block or class body there. */
	@CheckReturnValue
	@Nonnull
	private static Set<DetailAST> guardNodes(@Nonnull List<List<DetailAST>> nodesByLine) {
		final var guardNodes = new HashSet<DetailAST>();
		final var pending = new ArrayDeque<DetailAST>();
		for (var nodes : nodesByLine) {
			for (var node : nodes) {
				if (node.getType() == TokenTypes.LITERAL_WHEN)
					pending.push(node);
			}
		}
		while (!pending.isEmpty()) {
			for (var child = pending.pop().getFirstChild(); child != null; child = child.getNextSibling()) {
				final var type = child.getType();
				if (guardNodes.add(child) && type != TokenTypes.OBJBLOCK && type != TokenTypes.SLIST
						&& type != TokenTypes.SWITCH_RULE)
					pending.push(child);
			}
		}
		return guardNodes;
	}

	/**
	 * Whether the condition of the ternary {@code question} holds a {@code &&} or {@code ||} outside the
	 * arguments of its calls.
	 */
	@CheckReturnValue
	private static boolean hasLogicalCondition(@Nonnull DetailAST question) {
		return findInCondition(question, node -> isLogical(node.getType())) != null;
	}

	/**
	 * Whether the call the list split would split in the condition of the ternary {@code question}, the
	 * last one outside other calls' arguments ({@link #widestOfChain}), has short arguments
	 * ({@link #isShort}).
	 */
	@CheckReturnValue
	private static boolean hasShortCallCondition(@Nonnull Round round, int lineIndex, @Nonnull DetailAST question) {
		final var call = findInCondition(question, node -> listOwner(node, lineIndex + 1) != null);
		return call != null
				&& isShort(argumentsText(
						round, lineIndex, widestOfChain(round, lineIndex, listOwner(call, lineIndex + 1))
				));
	}

	/**
	 * Line {@code lineIndex} of {@code round} up to the index {@code end}, its indent written with
	 * tabs ({@link #indentTabs}), unless the line begins inside a text block or block comment, whose
	 * whitespace belongs to it.
	 */
	@CheckReturnValue
	@Nonnull
	private static String head(@Nonnull Round round, int lineIndex, int end) {
		final var line = round.lines().get(lineIndex);
		if (round.states().get(lineIndex).inMultilineLiteral())
			return line.substring(0, end);
		return "\t".repeat(indentTabs(line)) + line.substring(LineText.extractIndent(line).length(), end);
	}

	/**
	 * Whether a line of {@code lines} is over the budget and not one of {@code sourceLines}. Without
	 * one there is nothing to re-wrap, so the file need not be parsed.
	 */
	@CheckReturnValue
	private static boolean holdsLongLine(@Nonnull List<String> lines, @Nonnull Set<String> sourceLines) {
		for (var line : lines) {
			if (overBudget(line) && !sourceLines.contains(line))
				return true;
		}
		return false;
	}

	/**
	 * How many tabs the statement on {@code line} is indented by: its leading whitespace's width in
	 * tabs, rounded down.
	 */
	@CheckReturnValue
	private static int indentTabs(@Nonnull String line) {
		return LineLength.tabExpandedLength(LineText.extractIndent(line)) / LineLength.TAB_WIDTH;
	}

	/**
	 * Line {@code lineIndex} broken inside the argument {@code owner}, an inline-block configuration,
	 * keeps on its {@code (} line: after an expression lambda's arrow, between a one-line block
	 * lambda's braces, or before a chained constructor's calls. Null for any other argument, whose
	 * own lists split instead.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap inlineBlock(@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner) {
		final var elist = owner.findFirstToken(TokenTypes.ELIST);
		final var block =
				ArgLayoutClassifier.isPostDelayedWithInlineBlock(owner) ? elist.getFirstChild() : elist.getLastChild();
		if (MultilineCallFormattingCheck.isDirectBracelessLambda(block))
			return breakAfterArrow(round, lineIndex, owner, block);
		final var lambda = ArgLayoutClassifier.directBracedLambda(block);
		if (lambda != null)
			return expandLambdaBody(round, lineIndex, lambda.findFirstToken(TokenTypes.SLIST));
		return MultilineCallFormattingCheck.containsChainedConstructor(block)
				? breakBeforeChain(round, lineIndex, owner, block)
				: null;
	}

	/**
	 * Line {@code lineIndex} broken before the {@code &&} or {@code ||} of one of the parenthesized
	 * groups on it ({@link #isLogicalGroup}), the outermost first and of those side by side the last, or
	 * of the operand a line led by an operator of such a group holds. Those in a {@code case} guard wait
	 * for a list in the arm's body ({@link #bodySplitFirst}). Null when none breaks.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap innerLogicalBreak(@Nonnull Round round, int lineIndex) {
		if (SpanReformat.hasEscapedDelimiter(round.lines(), lineIndex, lineIndex))
			return null;
		final var lineNo = lineIndex + 1;
		final var lead = leadPosition(round, lineNo);
		final var candidates = new LinkedHashSet<DetailAST>();
		final var inGuard = new LinkedHashSet<DetailAST>();
		for (var node : round.nodesByLine().get(lineNo)) {
			if (isLogicalGroup(node) || isLogical(node.getType()) && isLogicalGroupOperand(node, lineNo, lead))
				(round.guardNodes().contains(node) ? inGuard : candidates).add(node);
		}
		final var broken = tryLogical(round, lineIndex, null, nestedIn(candidates));
		return broken != null
				? broken
				: bodySplitFirst(round, lineIndex, tryLogical(round, lineIndex, null, nestedIn(inGuard)));
	}

	/**
	 * Whether {@code node} is a block a statement on line {@code lineNo} sits directly in, opened on
	 * an earlier line: a block, a class body, or the file.
	 */
	@CheckReturnValue
	private static boolean isBlockOpenedBefore(@Nonnull DetailAST node, int lineNo) {
		return switch (node.getType()) {
			case TokenTypes.COMPILATION_UNIT -> true;
			case TokenTypes.OBJBLOCK -> node.findFirstToken(TokenTypes.LCURLY).getLineNo() < lineNo;
			case TokenTypes.SLIST -> node.getLineNo() < lineNo;
			default -> false;
		};
	}

	/**
	 * Whether steps 3 and 5 to 7 leave {@code node}, whose code starts at {@code start}
	 * ({@link DocComments#position}), alone because of where it sits on line {@code lineNo}: under a
	 * parent it waits for ({@link #wrapsFirst}), in the condition of a ternary configuration's ternary
	 * whose own token comes after {@code start}, which the multi-line call layout wants on the {@code (}
	 * line, or in an item of a list split over lines that shares the line with another item of that
	 * list, which a split would leave sharing lines with it.
	 */
	@CheckReturnValue
	private static boolean isExcluded(@Nonnull DetailAST node, long start, int lineNo) {
		var child = node;
		var spreadChecked = false;
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			if (wrapsFirst(parent, start, lineNo))
				return true;
			if (parent.getType() == TokenTypes.QUESTION && start < position(parent)
					&& position(parent.getFirstChild()) > start
					&& ternaryArgumentOwner(parent) != null)
				return true;
			if (!spreadChecked && parent.getType() == TokenTypes.ELIST && isSpreadList(parent.getParent(), lineNo)) {
				spreadChecked = true;
				if (sharesLine(child, lineNo))
					return true;
			}
			child = parent;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isExpressionStatement(@Nonnull DetailAST expr) {
		final var next = expr.getNextSibling();
		if (next == null || next.getType() != TokenTypes.SEMI)
			return false;
		return switch (expr.getParent().getType()) {
			case TokenTypes.LITERAL_DO, TokenTypes.LITERAL_ELSE, TokenTypes.LITERAL_FOR, TokenTypes.LITERAL_IF,
			     TokenTypes.LITERAL_WHILE, TokenTypes.SLIST, TokenTypes.SWITCH_RULE -> true;
			default -> false;
		};
	}

	/** Whether {@code node} is written in the condition of the ternary {@code question}. */
	@CheckReturnValue
	private static boolean isInCondition(@Nonnull DetailAST node, @Nonnull DetailAST question) {
		var part = node;
		while (part != null && part.getParent() != question)
			part = part.getParent();
		return part != null && position(part) < position(question);
	}

	/** Whether {@code node} is written in a {@code for}'s header, and not in a block or class body there. */
	@CheckReturnValue
	private static boolean isInForHeader(@Nonnull DetailAST node) {
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			switch (parent.getType()) {
				case TokenTypes.FOR_CONDITION, TokenTypes.FOR_EACH_CLAUSE, TokenTypes.FOR_INIT, TokenTypes.FOR_ITERATOR -> {
					return true;
				}
				case TokenTypes.OBJBLOCK, TokenTypes.SLIST -> {
					return false;
				}
				default -> {}
			}
		}
		return false;
	}

	/**
	 * Whether {@code token}, the first on its line, is inside a case group, a switch rule, an array
	 * initializer, an annotation's array value or arguments, an argument list, a parameter list or
	 * record components that its own statement is not: the statement would then be the switch, call
	 * or declaration around the list.
	 */
	@CheckReturnValue
	private static boolean isInList(@Nonnull DetailAST token) {
		for (var node = token; ; node = node.getParent()) {
			switch (node.getType()) {
				case TokenTypes.ANNOTATION_ARRAY_INIT, TokenTypes.ANNOTATION_MEMBER_VALUE_PAIR, TokenTypes.ARRAY_INIT,
				     TokenTypes.CASE_GROUP, TokenTypes.ELIST, TokenTypes.PARAMETERS, TokenTypes.RECORD_COMPONENTS,
				     TokenTypes.SWITCH_RULE -> {
					return true;
				}
				default -> {
					final var parent = node.getParent().getType();
					// an annotation's single value, while its @ and name lead the annotation itself
					if (parent == TokenTypes.ANNOTATION && node.getType() == TokenTypes.EXPR)
						return true;
					if (parent == TokenTypes.COMPILATION_UNIT || parent == TokenTypes.OBJBLOCK
							|| parent == TokenTypes.SLIST)
						return false;
				}
			}
		}
	}

	/**
	 * Whether {@code node} is in an argument list, an annotation or a try's resources with its {@code (}
	 * or {@code )} on line {@code lineNo}.
	 */
	@CheckReturnValue
	private static boolean isInListClosingOrOpening(@Nonnull DetailAST node, int lineNo) {
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			final var owner = switch (parent.getType()) {
				case TokenTypes.ANNOTATION, TokenTypes.RESOURCE_SPECIFICATION -> parent;
				case TokenTypes.ELIST -> ArgLayoutClassifier.isCallLike(parent.getParent()) ? parent.getParent() : null;
				default -> null;
			};
			if (owner != null && (ArgLayoutClassifier.openParen(owner).getLineNo() == lineNo
					|| ArgLayoutClassifier.closeParen(owner).getLineNo() == lineNo))
				return true;
		}
		return false;
	}

	/** Whether the expression {@code node} is in parentheses of its own. */
	@CheckReturnValue
	private static boolean isInParentheses(@Nonnull DetailAST node) {
		return node.getPreviousSibling() != null && node.getPreviousSibling().getType() == TokenTypes.LPAREN;
	}

	/**
	 * Whether {@code node}, on line {@code lineNo}, is in the right operand of a comparison on that line
	 * which is too short to stand alone ({@link #isShortComparison}): the line breaks elsewhere, not
	 * inside that operand.
	 */
	@CheckReturnValue
	private static boolean isInShortComparison(@Nonnull Round round, @Nonnull DetailAST node, int lineNo) {
		for (var parent = node.getParent(); parent != null; parent = parent.getParent()) {
			final var type = parent.getType();
			if (type == TokenTypes.ELIST || type == TokenTypes.OBJBLOCK || type == TokenTypes.SLIST)
				return false;
			final var level = binaryLevel(type);
			if (level != EQUALITY_LEVEL && level != RELATIONAL_LEVEL
					|| parent.getLineNo() != lineNo || position(parent) > position(node))
				continue;
			var root = parent;
			while (binaryLevel(root.getParent().getType()) == level)
				root = root.getParent();
			if (AstQuery.lastLine(root) == lineNo && isShortComparison(round, parent, root))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isLogical(int type) {
		return type == TokenTypes.LAND || type == TokenTypes.LOR;
	}

	@CheckReturnValue
	private static boolean isLogicalGroup(@Nonnull DetailAST node) {
		return isLogical(node.getType()) && isInParentheses(node);
	}

	/**
	 * Whether {@code node} is the operand a line led by its operator holds ({@link #operandLineRoot}) in
	 * a logical group.
	 */
	@CheckReturnValue
	private static boolean isLogicalGroupOperand(@Nonnull DetailAST node, int lineNo, long lead) {
		if (binaryLevel(node.getParent().getType()) == 0)
			return false;
		final var root = operandLineRoot(node, lineNo, lead);
		return root != null && isLogicalGroup(root);
	}

	/**
	 * Whether {@code operand}, a binary expression that is the right operand of a looser one, is what
	 * a line led by that looser operator holds: a line an earlier operator break left still too long,
	 * with no operator of an expression around it after it on the line, and the expression it ends a
	 * part of all of what holds it ({@link #fillsContext}). {@code lead} is the position of the code
	 * leading line {@code lineNo} ({@link #leadPosition}).
	 */
	@CheckReturnValue
	private static boolean isOperandLine(@Nonnull Round round, @Nonnull DetailAST operand, int lineNo, long lead) {
		final var root = operandLineRoot(operand, lineNo, lead);
		return root != null
				&& fillsContext(
						round, root, leadPosition(round, DocComments.line(startOf(root))), AstQuery.lastLine(root)
				);
	}

	/**
	 * Whether {@code construct} is empty and {@link EmptyBodyFixer} may delete it once no comment is in
	 * it. An {@code if} with an {@code else} only goes once the {@code else} has. A body whose
	 * {@code ;} shares its line with a comment is not reported. {@code known} holds the answers so far,
	 * so asking for each {@code if} of a chain from the last up walks the chain once.
	 */
	@CheckReturnValue
	private static boolean isRemovedOnceUncommented(
			@Nonnull List<Comment> comments, @Nonnull DetailAST construct, @Nonnull Map<DetailAST, Boolean> known
	) {
		var node = construct;
		var removed = known.get(node);
		while (removed == null) {
			final var body = EmptyBodyFixer.emptyBodyOf(node);
			if (body == null || body.getType() == TokenTypes.EMPTY_STAT && touchesComment(comments, body.getLineNo())) {
				removed = false;
				break;
			}
			final var elseAst =
					node.getType() == TokenTypes.LITERAL_IF ? node.findFirstToken(TokenTypes.LITERAL_ELSE) : null;
			if (elseAst == null) {
				removed = true;
				break;
			}
			final var elseBody = elseAst.getFirstChild();
			node = elseBody.getType() == TokenTypes.LITERAL_IF ? elseBody : elseAst;
			removed = known.get(node);
		}
		known.put(construct, removed);
		return removed;
	}

	@CheckReturnValue
	private static boolean isShort(@Nonnull String text) {
		return LineLength.tabExpandedLength(text) <= SHORT_WIDTH;
	}

	/**
	 * Whether {@code operator} is a comparison and what follows it in {@code root}, the expression of
	 * its level, is too short to stand alone on a line: {@link #SHORT_WIDTH} columns or less with the
	 * operator, without what closes the expression.
	 */
	@CheckReturnValue
	private static boolean isShortComparison(
			@Nonnull Round round, @Nonnull DetailAST operator, @Nonnull DetailAST root
	) {
		final var level = binaryLevel(operator.getType());
		if (level != EQUALITY_LEVEL && level != RELATIONAL_LEVEL)
			return false;
		final var end = AstSpan.spanEnd(round.lines(), root);
		return isShort(round.lines().get(end.line()).substring(round.columns().charIndex(operator), end.index()));
	}

	/**
	 * Whether {@code call} is written in the arguments of {@code owner}, a ternary configuration
	 * ({@link ArgLayoutClassifier#isTernaryConfiguration}), and the call its chain would split has short
	 * arguments ({@link #isShort}).
	 */
	@CheckReturnValue
	private static boolean isShortConditionCall(
			@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner, @Nonnull DetailAST call
	) {
		return ArgLayoutClassifier.isCallLike(owner)
				&& ArgLayoutClassifier.isTernaryConfiguration(owner)
				&& position(ArgLayoutClassifier.openParen(call)) > position(ArgLayoutClassifier.openParen(owner))
				&& isShort(argumentsText(round, lineIndex, widestOfChain(round, lineIndex, call)));
	}

	/**
	 * Whether {@code owner} holds an argument list the multi-line call layout checks the lines of
	 * that is not written wholly on line {@code lineNo}. A parameter list needs no check: the only
	 * lists inside a parameter are annotations, which never split while sharing their line.
	 */
	@CheckReturnValue
	private static boolean isSpreadList(@Nonnull DetailAST owner, int lineNo) {
		return switch (owner.getType()) {
			case TokenTypes.LITERAL_NEW, TokenTypes.METHOD_CALL, TokenTypes.SUPER_CTOR_CALL ->
					ArgLayoutClassifier.openParen(owner).getLineNo() != lineNo
							|| ArgLayoutClassifier.closeParen(owner).getLineNo() != lineNo;
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isStatementLevel(@Nonnull DetailAST declarator) {
		final var parent = declarator.getParent().getType();
		return parent == TokenTypes.OBJBLOCK || parent == TokenTypes.SLIST;
	}

	/**
	 * Whether moving {@code moved}, comments of line {@code lineIndex}, above line {@code top} would
	 * let {@link EmptyBodyFixer} delete a no-op or leave one without its reason. One of them is on the
	 * line of a clause body's {@code ;}, which {@link EmptyBodyCheck} accepts for that comment alone,
	 * or would leave an empty construct the fixer only refuses for the comments in it. A comment on
	 * lines of its own in the construct never moves, so it keeps the construct by itself.
	 */
	@CheckReturnValue
	private static boolean keepsNoOp(@Nonnull Round round, int lineIndex, @Nonnull List<Comment> moved, int top) {
		final var comments = round.comments();
		final var removed = new IdentityHashMap<DetailAST, Boolean>();
		final var seen = new HashSet<DetailAST>();
		for (var node : round.nodesByLine().get(lineIndex + 1)) {
			if (node.getType() == TokenTypes.EMPTY_STAT && EmptyBodyCheck.isRequiredClauseBody(node)
					&& node.getParent().getType() != TokenTypes.LABELED_STAT)
				return true;
			for (var ancestor = node; ancestor != null && seen.add(ancestor); ancestor = ancestor.getParent()) {
				// an empty `else if` goes from its `else` on, whose line need not hold the `if`
				final var elseIf = ancestor.getType() == TokenTypes.LITERAL_ELSE
						&& ancestor.getFirstChild().getType() == TokenTypes.LITERAL_IF;
				final var construct = elseIf ? ancestor.getFirstChild() : ancestor;
				if (!isRemovedOnceUncommented(comments, construct, removed))
					continue;
				final var start =
						construct.getParent().getType() == TokenTypes.LITERAL_ELSE ? construct.getParent() : construct;
				if (top >= start.getLineNo())
					continue;
				// what leads the construct's line keeps the fixer off it too
				final var from = position(
						start.getLineNo(),
						leadsLine(round, start.getLineNo(), start.getColumnNo()) ? 0 : start.getColumnNo()
				);
				final var to = position(EmptyBodyFixer.bodyEnd(EmptyBodyFixer.emptyBodyOf(construct)));
				final var inside = comments.subList(
						SourceComments.commentsFrom(comments, from), SourceComments.commentsFrom(comments, to)
				);
				if (!Collections.disjoint(inside, moved)
						&& inside.stream().noneMatch(comment -> standsAlone(round.lines(), comment)))
					return true;
			}
		}
		return false;
	}

	/**
	 * Whether {@code comment}, a block comment written wholly on {@code line}, labels the argument
	 * that starts right after it on that line, as a parameter name written before the value does.
	 * {@code nodes} are the line's nodes, sorted by column.
	 */
	@CheckReturnValue
	private static boolean labelsArgument(
			@Nonnull String line, @Nonnull List<DetailAST> nodes, @Nonnull Comment comment
	) {
		var next = LineText.charIndexOfColumn(line, DocComments.column(comment.end()));
		while (next < line.length() && Character.isWhitespace(line.charAt(next)))
			++next;
		if (next == line.length())
			return false;
		final var column = LineText.columnOfCharIndex(line, next);
		// the innermost node there, the last of the nodes starting at that column
		for (var i = nodes.size() - 1; i >= 0; --i) {
			if (nodes.get(i).getColumnNo() != column)
				continue;
			var argument = nodes.get(i);
			while (argument.getParent() != null && argument.getParent().getType() != TokenTypes.ELIST)
				argument = argument.getParent();
			return argument.getParent() != null && argument.getType() != TokenTypes.COMMA
					&& startOf(argument) == position(nodes.get(i).getLineNo(), column);
		}
		return false;
	}

	/**
	 * The position ({@link DocComments#position}) of the code leading line {@code lineNo} of
	 * {@code round}, a line holding code ({@link #leadsLine}), or -1 when none leads it.
	 */
	@CheckReturnValue
	private static long leadPosition(@Nonnull Round round, int lineNo) {
		final var column = round.nodesByLine().get(lineNo).getFirst().getColumnNo();
		return leadsLine(round, lineNo, column) ? position(lineNo, column) : -1;
	}

	/**
	 * Whether nothing but whitespace and comments written wholly before it comes before column
	 * {@code column} of line {@code lineNo}: not the end of a block comment or a text block, nor
	 * another statement.
	 */
	@CheckReturnValue
	private static boolean leadsLine(@Nonnull Round round, int lineNo, int column) {
		final var comments = round.comments();
		final var line = round.lines().get(lineNo - 1);
		final var prefix = new StringBuilder(line.substring(0, LineText.charIndexOfColumn(line, column)));
		final var end = position(lineNo, column);
		for (var i = firstCommentReaching(comments, lineNo); i < comments.size() && comments.get(i).end() <= end; ++i) {
			final var comment = comments.get(i);
			if (DocComments.line(comment.start()) == lineNo) {
				final var to = LineText.charIndexOfColumn(line, DocComments.column(comment.end()));
				for (var c = LineText.charIndexOfColumn(line, DocComments.column(comment.start())); c < to; ++c)
					prefix.setCharAt(c, ' ');
			}
		}
		return prefix.toString().isBlank();
	}

	/**
	 * Whether {@code last}, the last line that breaking the group {@code logical} makes of line
	 * {@code lineIndex}, is only over the limit because of what follows the group, such as a ternary's
	 * branches. Closing brackets and punctuation don't count, nor does a last line that a call with long
	 * arguments in the group's last operand can still split.
	 */
	@CheckReturnValue
	private static boolean leavesLongTail(
			@Nonnull Round round, int lineIndex, @Nonnull DetailAST logical, @Nonnull String last
	) {
		final var end = AstSpan.spanEnd(round.lines(), logical).index();
		final var tail = round.lines().get(lineIndex).substring(end).stripTrailing();
		if (!overBudget(last) || overBudget(last.substring(0, last.length() - tail.length()))
				|| tail.chars().allMatch(c -> CLOSING.indexOf(c) >= 0))
			return false;
		final var operator = round.columns().charIndex(logical);
		for (var node : round.nodesByLine().get(lineIndex + 1)) {
			final var owner = listOwner(node, lineIndex + 1);
			if (owner == null)
				continue;
			final var open = round.columns().charIndex(ArgLayoutClassifier.openParen(owner));
			if (open > operator && open < end && !isShort(argumentsText(round, lineIndex, owner)))
				return false;
		}
		return true;
	}

	/** The operators of the binary expression {@code root}'s own level, in the order they are written. */
	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> levelOperators(@Nonnull DetailAST root) {
		final var level = binaryLevel(root.getType());
		final var operators = new ArrayList<DetailAST>();
		var node = root;
		while (true) {
			operators.add(node);
			if (binaryLevel(node.getFirstChild().getType()) != level)
				break;
			node = node.getFirstChild();
		}
		Collections.reverse(operators);
		return operators;
	}

	/**
	 * The owner of the parenthesized list {@code node} opens, when step 6 can split it on line
	 * {@code lineNo}: its {@code )} on that line too, and an item between the two.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST listOwner(@Nonnull DetailAST node, int lineNo) {
		final var owner = switch (node.getType()) {
			case TokenTypes.LPAREN -> switch (node.getParent().getType()) {
				case TokenTypes.ANNOTATION, TokenTypes.CTOR_CALL, TokenTypes.CTOR_DEF, TokenTypes.ENUM_CONSTANT_DEF,
				     TokenTypes.LITERAL_NEW, TokenTypes.METHOD_DEF, TokenTypes.RECORD_DEF, TokenTypes.RESOURCE_SPECIFICATION,
				     TokenTypes.SUPER_CTOR_CALL -> node.getParent();
				default -> null;
			};
			case TokenTypes.METHOD_CALL -> node;
			default -> null;
		};
		if (owner == null || ArgLayoutClassifier.openParen(owner) != node)
			return null;
		final var rparen = ArgLayoutClassifier.closeParen(owner);
		final var first = JavaArgListReformatter.firstListChild(owner);
		return rparen.getLineNo() == lineNo && first != null && first != rparen ? owner : null;
	}

	/**
	 * Line {@code lineIndex} with one of the lists written wholly on it whose owner {@code splits}
	 * accepts split, the outermost first and of those side by side the last, or null when none splits.
	 * Those in a {@code for} header never do.
	 */
	@CheckReturnValue
	@Nullable
	private static ListSplit listSplit(@Nonnull Round round, int lineIndex, @Nonnull Predicate<DetailAST> splits) {
		final var owners = new LinkedHashSet<DetailAST>();
		for (var node : round.nodesByLine().get(lineIndex + 1)) {
			final var owner = listOwner(node, lineIndex + 1);
			if (owner != null && splits.test(owner))
				owners.add(owner);
		}
		final var inner = nestedIn(owners);
		for (var owner : inner.getOrDefault(null, List.of()).reversed()) {
			if (!isInForHeader(owner)
					&& !isExcluded(owner, position(ArgLayoutClassifier.openParen(owner)), lineIndex + 1)) {
				final var split = tryOwner(round, lineIndex, owner, inner);
				if (split != null)
					return split;
			}
		}
		return null;
	}

	/** The index into {@code line} of {@code declarator}'s name, written on it. */
	@CheckReturnValue
	private static int nameIndex(@Nonnull String line, @Nonnull DetailAST declarator) {
		return LineText.charIndexOfColumn(line, declarator.findFirstToken(TokenTypes.IDENT).getColumnNo());
	}

	/**
	 * {@code nodes} by the one of them each is nearest inside, in the order given: those in none of the
	 * others are under null.
	 */
	@CheckReturnValue
	@Nonnull
	private static Map<DetailAST, List<DetailAST>> nestedIn(@Nonnull Set<DetailAST> nodes) {
		final var nested = new IdentityHashMap<DetailAST, List<DetailAST>>();
		for (var node : nodes) {
			var enclosing = node.getParent();
			while (enclosing != null && !nodes.contains(enclosing))
				enclosing = enclosing.getParent();
			nested.computeIfAbsent(enclosing, key -> new ArrayList<>()).add(node);
		}
		return nested;
	}

	/**
	 * The nodes of {@code root} by the 1-based number of the line their own token is on, each line's
	 * sorted by column, a node ahead of the nodes inside it.
	 */
	@CheckReturnValue
	@Nonnull
	static List<List<DetailAST>> nodesByLine(@Nonnull DetailAST root, int lineCount) {
		final var byLine = new ArrayList<List<DetailAST>>(lineCount + 1);
		for (var i = 0; i <= lineCount; ++i)
			byLine.add(new ArrayList<>());
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			byLine.get(node.getLineNo()).add(node);
			for (var child = node.getLastChild(); child != null; child = child.getPreviousSibling())
				stack.push(child);
		}
		for (var nodes : byLine)
			nodes.sort(Comparator.comparingInt(DetailAST::getColumnNo));
		return byLine;
	}

	/**
	 * Whether the list of {@code inner}, written in {@code owner}'s list or before its {@code (} on
	 * the same line, may split while {@code owner}'s stays whole, the multi-line call layout still
	 * holding for {@code owner}: any inside a list that is not a call's; one written before the
	 * {@code (} (an earlier call of a chain); or one in the last argument of a call whose last
	 * argument may start on its {@code (} line and end on its {@code )} line (a ternary
	 * configuration's condition, an inline-block configuration's argument, a sole call), unless that
	 * argument is a {@code postDelayed} delay, or an expression lambda or holds a chained
	 * constructor, which must end before the {@code )} line. The configurations are weighed in the
	 * order the multi-line call layout weighs them, so a sole call holding a chained constructor is
	 * an inline-block argument.
	 */
	@CheckReturnValue
	private static boolean opensInward(@Nonnull Round round, @Nonnull DetailAST owner, @Nonnull DetailAST inner) {
		if (!ArgLayoutClassifier.isCallLike(owner)
				|| position(ArgLayoutClassifier.openParen(inner)) < position(ArgLayoutClassifier.openParen(owner)))
			return true;

		var argument = inner;
		while (argument.getParent().getType() != TokenTypes.ELIST || argument.getParent().getParent() != owner)
			argument = argument.getParent();
		if (argument.getNextSibling() != null)
			return false;
		if (ArgLayoutClassifier.isTernaryConfiguration(owner))
			return true;
		if (ArgLayoutClassifier.isInlineBlockConfiguration(owner, round.contextSpecial())) {
			return !ArgLayoutClassifier.isPostDelayedWithInlineBlock(owner)
					&& !MultilineCallFormattingCheck.isDirectBracelessLambda(argument)
					&& !MultilineCallFormattingCheck.containsChainedConstructor(argument);
		}
		return MultilineCallFormattingCheck.isSingleMethodCallArg(owner);
	}

	/**
	 * Whether {@code owner}'s list may split on line {@code lineNo} while the lists of the calls
	 * around it opened on that line stay whole ({@link #opensInward} for each).
	 */
	@CheckReturnValue
	private static boolean opensInwardOfAll(@Nonnull Round round, @Nonnull DetailAST owner, int lineNo) {
		for (var node = owner.getParent(); node != null; node = node.getParent()) {
			if (node.getType() == TokenTypes.ELIST && ArgLayoutClassifier.isCallLike(node.getParent())
					&& ArgLayoutClassifier.openParen(node.getParent()).getLineNo() == lineNo
					&& !opensInward(round, node.getParent(), owner))
				return false;
		}
		return true;
	}

	/**
	 * The whole expression {@code operand}, a binary expression in a looser one, is an operand of, when
	 * it is the right operand of the operator at {@code lead}, the position of the code leading line
	 * {@code lineNo}, and no operator of an expression around it follows it on the line. Null otherwise.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST operandLineRoot(@Nonnull DetailAST operand, int lineNo, long lead) {
		final var operator = operand.getParent();
		if (operand != operator.getLastChild() || position(operator) != lead)
			return null;
		var root = operator;
		while (binaryLevel(root.getParent().getType()) != 0) {
			root = root.getParent();
			if (root.getLineNo() == lineNo)
				return null;
		}
		return root;
	}

	/**
	 * Line {@code lineIndex} broken before the operators of its first binary expression the operator
	 * break takes ({@link #operatorBreakOf}), one in a {@code case} guard after any in the arm's body and
	 * after a list there ({@link #bodySplitFirst}). Null when there is none, or the line spells a
	 * delimiter as a Unicode escape, which the comment and literal scans cannot see.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap operatorBreak(@Nonnull Round round, int lineIndex) {
		if (SpanReformat.hasEscapedDelimiter(round.lines(), lineIndex, lineIndex))
			return null;
		final var lead = leadPosition(round, lineIndex + 1);
		Rewrap guardBreak = null;
		for (var node : round.nodesByLine().get(lineIndex + 1)) {
			final var broken = binaryLevel(node.getType()) != 0 ? operatorBreakOf(round, lineIndex, node, lead) : null;
			if (broken != null) {
				if (!round.guardNodes().contains(node))
					return broken;
				if (guardBreak == null)
					guardBreak = broken;
			}
		}
		return bodySplitFirst(round, lineIndex, guardBreak);
	}

	/**
	 * Line {@code lineIndex} broken before the operators of the binary expression {@code node}
	 * ({@link #breakAtOperators}), when it is written wholly on the line, under no ternary, block or
	 * list it waits for ({@link #isExcluded}), and is either the whole of what holds it
	 * ({@link #fillsContext}) and not in parentheses of its own, or the operand a line led by its
	 * operator holds ({@link #isOperandLine}); or before the {@code &&} or {@code ||} of a condition the
	 * line holds a part of ({@link #continuedBreak}). Null otherwise.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap operatorBreakOf(@Nonnull Round round, int lineIndex, @Nonnull DetailAST node, long lead) {
		final var lineNo = lineIndex + 1;
		final var parent = node.getParent();
		final var takes = binaryLevel(parent.getType()) == 0
				? !isInParentheses(node) && fillsContext(round, node, lead, lineNo)
				: isOperandLine(round, node, lineNo, lead);
		if (takes) {
			final var start = startOf(node);
			if (DocComments.line(start) == lineNo && AstQuery.lastLine(node) == lineNo
					&& !isExcluded(node, start, lineNo))
				return breakAtOperators(round, lineIndex, node);
		}
		final var isLastOfLevel = parent.getType() != node.getType() || parent.getLineNo() != lineNo
				|| parent.getFirstChild() != node;
		return isLogical(node.getType()) && isLastOfLevel ? continuedBreak(round, lineIndex, node, lead) : null;
	}

	/**
	 * The statement {@code node}, on line {@code lineNo}, belongs to, counting a statement in a block
	 * opened on that line as part of the one around the block. {@code known} holds the answer for the
	 * nodes looked at before, and takes it for every node this walk passes.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST outermostStatement(
			@Nonnull DetailAST node, int lineNo, @Nonnull Map<DetailAST, DetailAST> known
	) {
		final var passed = new ArrayList<DetailAST>();
		var current = node;
		var statement = known.get(current);
		while (statement == null) {
			passed.add(current);
			final var parent = current.getParent();
			if (isBlockOpenedBefore(parent, lineNo))
				statement = current;
			else {
				current = parent;
				statement = known.get(current);
			}
		}
		for (var visited : passed)
			known.put(visited, statement);
		return statement;
	}

	@CheckReturnValue
	private static boolean overBudget(@Nonnull String line) {
		return LineLength.tabExpandedLength(line) > LineLength.max();
	}

	/** The call or {@code new} that {@code call} is chained onto, or null when there is none. */
	@CheckReturnValue
	@Nullable
	private static DetailAST receiverCall(@Nonnull DetailAST call) {
		if (call.getType() != TokenTypes.METHOD_CALL)
			return null;
		var receiver = call.getFirstChild();
		while (receiver.getType() == TokenTypes.DOT)
			receiver = receiver.getFirstChild();
		return receiver.getType() == TokenTypes.LITERAL_NEW || receiver.getType() == TokenTypes.METHOD_CALL
				? receiver
				: null;
	}

	/**
	 * {@code parts}, the pieces line {@code lineIndex} breaks into, indented as their brackets and
	 * statements nest ({@link JavaSpanReindenter}), when every one is shorter than the line. Null for
	 * a line spelling a delimiter as a Unicode escape, whose literals and comments the reindent
	 * cannot see.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap reindented(@Nonnull Round round, int lineIndex, @Nonnull List<String> parts) {
		final var lines = round.lines();
		if (SpanReformat.hasEscapedDelimiter(lines, lineIndex, lineIndex))
			return null;
		return shorter(
				round,
				lineIndex,
				JavaSpanReindenter.reindent(parts, baseTabs(round, lineIndex), round.states().get(lineIndex))
		);
	}

	/**
	 * The step that shortens line {@code lineIndex} of {@code round}, or null when none applies.
	 * Package-visible for the unit rows no fix pass can reach.
	 */
	@CheckReturnValue
	@Nullable
	static Rewrap rewrap(@Nonnull Round round, int lineIndex) {
		final var moved = commentMove(round, lineIndex);
		if (moved != null)
			return moved;
		if (touchesComment(round.comments(), lineIndex + 1))
			return null;
		final var declarators = declaratorWrap(round, lineIndex);
		if (declarators != null)
			return declarators;
		final var nodes = round.nodesByLine().get(lineIndex + 1);
		final var first = nodes.isEmpty() ? null : firstToken(nodes);
		final var doWhileTail = first != null && first.getType() == TokenTypes.RCURLY
				&& first.getParent().getParent().getType() == TokenTypes.LITERAL_DO;
		final var refused = first == null || first.getType() == TokenTypes.RCURLY && !doWhileTail
				|| spansStatements(nodes, lineIndex + 1);
		final var operators = refused ? null : operatorBreak(round, lineIndex);
		if (operators != null)
			return operators;
		final var assignment = assignmentBreak(round, lineIndex);
		if (refused || assignment != null && settlesBelow(round, lineIndex, assignment))
			return assignment;
		if (doWhileTail)
			return innerLogicalBreak(round, lineIndex);
		return Stream.<Supplier<Rewrap>>of(
						() -> ternaryWrap(round, lineIndex, true),
						() -> innerLogicalBreak(round, lineIndex),
						() -> {
							final var split = listSplit(round, lineIndex, owner -> true);
							return split == null ? null : split.rewrap();
						},
						() -> ternaryWrap(round, lineIndex, false)
				)
				.map(Supplier::get)
				.filter(direct ->
						direct != null && (assignment == null || !overBudget(direct.replacement().getFirst()))
				)
				.findFirst()
				.orElse(assignment);
	}

	/**
	 * Rewrites the lines of {@code lines} longer than the budget that are not in
	 * {@code sourceLines}, the text the pass started from, until no step applies, leaving alone a line
	 * whose 1-based number {@code suppressed} accepts (a suppression of LineLength there). How many of
	 * those long lines were rewritten, a line a step produced not counting again. A round that leaves
	 * {@code lines}, the text of {@code fileName}, unparseable throws {@link FixBrokeParseError}; a
	 * buffer that does not parse to begin with is left alone.
	 */
	@CheckReturnValue
	static int rewrapAll(
			@Nonnull List<String> lines,
			@Nonnull Set<String> sourceLines,
			@Nonnull IntPredicate suppressed,
			@Nonnull String fileName
	) {
		if (!holdsLongLine(lines, sourceLines))
			return 0;
		final var produced = Collections.<String>newSetFromMap(new IdentityHashMap<>());
		final var rewritten = Collections.<String>newSetFromMap(new IdentityHashMap<>());
		while (true) {
			final var applied = FixerAst.withAstUncached(
					lines, root -> rewrapRound(lines, sourceLines, suppressed, produced, rewritten, root)
			);
			if (applied == null && !rewritten.isEmpty())
				throw new FixBrokeParseError("Wrapping the long lines of " + fileName + " left it unparseable");
			if (!Boolean.TRUE.equals(applied))
				return rewritten.size();
		}
	}

	/**
	 * One round over {@code lines}, bottom up so a rewrite leaves the positions of the lines above it
	 * valid. Whether any line was rewritten. Each line a step rewrites goes into {@code rewritten}
	 * unless a step produced it, and the lines a step writes anew into {@code produced}, both by
	 * identity; a line a comment move merely carries down (any between where the comment goes and the
	 * line it leaves) is not one of them, so rewriting it later still counts.
	 */
	@CheckReturnValue
	private static boolean rewrapRound(
			@Nonnull List<String> lines,
			@Nonnull Set<String> sourceLines,
			@Nonnull IntPredicate suppressed,
			@Nonnull Set<String> produced,
			@Nonnull Set<String> rewritten,
			@Nonnull DetailAST root
	) {
		if (!holdsLongLine(lines, sourceLines))
			return false;
		final var round = Round.of(lines, root);
		var applied = false;
		var i = lines.size() - 1;
		while (i >= 0) {
			final var line = lines.get(i);
			final var rewrap = overBudget(line) && !sourceLines.contains(line) && !suppressed.test(i + 1)
					? rewrap(round, i)
					: null;
			if (rewrap == null) {
				--i;
				continue;
			}
			if (!produced.contains(line))
				rewritten.add(line);
			final var replaced = lines.subList(rewrap.startLine(), rewrap.endLine() + 1);
			final var kept = Collections.<String>newSetFromMap(new IdentityHashMap<>());
			kept.addAll(replaced);
			replaced.clear();
			lines.addAll(rewrap.startLine(), rewrap.replacement());
			for (var replacement : rewrap.replacement()) {
				if (!kept.contains(replacement))
					produced.add(replacement);
			}
			applied = true;
			i = rewrap.startLine() - 1;
		}
		return applied;
	}

	/**
	 * The {@code ;} ending the statement-level declaration {@code last} is the final declarator of: a
	 * field declaration keeps it inside its first declarator, a local one after its last.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST semicolonOf(@Nonnull DetailAST first, @Nonnull DetailAST last) {
		final var next = last.getNextSibling();
		return next != null && next.getType() == TokenTypes.SEMI ? next : first.findFirstToken(TokenTypes.SEMI);
	}

	/**
	 * Whether {@code broken}, the break of line {@code lineIndex} after its assignment operator, leaves
	 * a value that fits the limit, or a binary expression whose first operand does, which the operator
	 * break then takes unless it would leave a short comparison ({@link #isShortComparison}). The value
	 * of a statement assigning to several names ({@code a = b = c}) is the last one's.
	 */
	@CheckReturnValue
	private static boolean settlesBelow(@Nonnull Round round, int lineIndex, @Nonnull Rewrap broken) {
		final var below = broken.replacement().getLast();
		if (!overBudget(below))
			return true;
		final var line = round.lines().get(lineIndex);
		final var assignment = assignmentOn(round.nodesByLine().get(lineIndex + 1), line, lineIndex + 1);
		DetailAST value;
		if (assignment.getParent().getType() == TokenTypes.VARIABLE_DEF)
			value = assignment.getFirstChild().getFirstChild();
		else {
			value = assignment.getLastChild();
			while (AstQuery.isAssignmentOperator(value.getType()))
				value = value.getLastChild();
		}
		if (binaryLevel(value.getType()) == 0)
			return false;
		final var first = levelOperators(value).getFirst();
		if (isShortComparison(round, first, value))
			return false;
		final var afterFirst = line.stripTrailing().length() - round.columns().charIndex(first);
		return !overBudget(below.substring(0, below.length() - afterFirst).stripTrailing());
	}

	/** Whether the list item before {@code item} ends on line {@code lineNo}, or the one after starts on it. */
	@CheckReturnValue
	private static boolean sharesLine(@Nonnull DetailAST item, int lineNo) {
		final var previous = item.getPreviousSibling() != null ? item.getPreviousSibling().getPreviousSibling() : null;
		final var next = item.getNextSibling() != null ? item.getNextSibling().getNextSibling() : null;
		return previous != null && AstQuery.lastLine(previous) == lineNo
				|| next != null && AstQuery.firstLine(next) == lineNo;
	}

	/**
	 * A rewrap of line {@code lineIndex} into {@code produced} when every line of it is shorter than
	 * the line, else null.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap shorter(@Nonnull Round round, int lineIndex, @Nonnull List<String> produced) {
		final var length = LineLength.tabExpandedLength(round.lines().get(lineIndex));
		for (var line : produced) {
			if (LineLength.tabExpandedLength(line) >= length)
				return null;
		}
		return new Rewrap(lineIndex, lineIndex, produced);
	}

	/**
	 * Whether line {@code lineNo}, whose nodes are {@code nodes}, holds a statement label or code of
	 * more than one statement.
	 */
	@CheckReturnValue
	private static boolean spansStatements(@Nonnull List<DetailAST> nodes, int lineNo) {
		final var known = new IdentityHashMap<DetailAST, DetailAST>();
		final var statements = Collections.<DetailAST>newSetFromMap(new IdentityHashMap<>());
		for (var node : nodes) {
			final var type = node.getType();
			if (type == TokenTypes.LABELED_STAT)
				return true;
			if (type != TokenTypes.COMMA && type != TokenTypes.COMPILATION_UNIT && type != TokenTypes.RCURLY
					&& type != TokenTypes.SEMI)
				statements.add(outermostStatement(node, lineNo, known));
		}
		return statements.size() > 1;
	}

	/**
	 * Line {@code lineIndex} with {@code owner}'s list split, or broken inside the argument of an
	 * inline-block configuration ({@link #inlineBlock}). Null for a ternary configuration, whose
	 * ternary step 7 wraps, and for an annotation sharing its line with other code, which the
	 * annotation layout joins back onto one line.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap splitOwner(@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner) {
		if (owner.getType() == TokenTypes.ANNOTATION) {
			final var line = round.lines().get(lineIndex);
			final var at = LineText.charIndexOfColumn(line, owner.findFirstToken(TokenTypes.AT).getColumnNo());
			if (!line.substring(0, at).isBlank() || !line.substring(closeIndex(line, owner) + 1).isBlank())
				return null;
		}
		if (ArgLayoutClassifier.isCallLike(owner)) {
			if (ArgLayoutClassifier.isTernaryConfiguration(owner))
				return null;
			if (ArgLayoutClassifier.isInlineBlockConfiguration(owner, round.contextSpecial()))
				return inlineBlock(round, lineIndex, owner);
		}
		final var layout = owner.getType() == TokenTypes.RECORD_DEF ? Layout.PER_ITEM : Layout.SHARED_CONTINUATION;
		final var lines = round.lines();
		final var result = JavaArgListReformatter.reformat(
				lines, owner, LineLength.max(), layout, round.states().get(lineIndex), baseTabs(round, lineIndex)
		);
		return result instanceof Reformatted reformatted ? shorter(round, lineIndex, reformatted.lines()) : null;
	}

	/** Whether {@code comment} is the only thing on the lines it is written on. */
	@CheckReturnValue
	private static boolean standsAlone(@Nonnull List<String> lines, @Nonnull Comment comment) {
		final var startLine = lines.get(DocComments.line(comment.start()) - 1);
		final var endLine = lines.get(DocComments.line(comment.end()) - 1);
		return startLine.substring(
				0, LineText.charIndexOfColumn(startLine, DocComments.column(comment.start()))
		).isBlank()
				&& endLine.substring(LineText.charIndexOfColumn(endLine, DocComments.column(comment.end()))).isBlank();
	}

	/**
	 * The position of the first node of {@code ast}, as {@link DocComments#position} packs it. Unlike
	 * {@link DocComments#firstToken} it counts a static initializer's own node, the only one at its
	 * {@code static}.
	 */
	@CheckReturnValue
	private static long startOf(@Nonnull DetailAST ast) {
		return position(AstSpan.startToken(ast));
	}

	/**
	 * The call, {@code new}, {@code super(...)}, {@code this(...)} or enum constant {@code question}
	 * is the ternary argument of, when its arguments are a ternary configuration
	 * ({@link ArgLayoutClassifier#isTernaryConfiguration}), else null.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST ternaryArgumentOwner(@Nonnull DetailAST question) {
		final var argument = question.getParent();
		if (argument.getType() != TokenTypes.EXPR || argument.getParent().getType() != TokenTypes.ELIST)
			return null;
		final var owner = argument.getParent().getParent();
		return ArgLayoutClassifier.isTernaryConfiguration(owner) ? owner : null;
	}

	/**
	 * Line {@code lineIndex} with its outermost ternary whose {@code ?} and {@code :} are both on it
	 * broken before them, or null when there is none step 7 wraps. {@code beforeCalls} passes over the
	 * ternaries that wait for a call to split: a call's sole argument unless its condition holds a
	 * {@code &&} or {@code ||} ({@link #hasLogicalCondition}) and the call that would split
	 * ({@link #listSplit}), any other whose condition holds neither operator nor ends in a call
	 * with short arguments ({@link #hasShortCallCondition}).
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap ternaryWrap(@Nonnull Round round, int lineIndex, boolean beforeCalls) {
		final var lineNo = lineIndex + 1;
		final var lines = round.lines();
		final var line = lines.get(lineIndex);
		var searchedLists = false;
		ListSplit split = null;
		for (var node : round.nodesByLine().get(lineNo)) {
			if (node.getType() != TokenTypes.QUESTION || node.findFirstToken(TokenTypes.COLON).getLineNo() != lineNo)
				continue;
			final var owner = ternaryArgumentOwner(node);
			if (isExcluded(node, position(node), lineNo))
				continue;
			if (beforeCalls) {
				final var logical = hasLogicalCondition(node);
				// splitting the lists is the costly part, and the same for every ternary of the line
				if (owner != null && logical && !searchedLists) {
					searchedLists = true;
					split = listSplit(round, lineIndex, listOwner -> true);
				}
				final var wrapsBeforeCalls = owner != null
						? logical && split != null && isInCondition(split.owner(), node)
						: logical || hasShortCallCondition(round, lineIndex, node);
				if (!wrapsBeforeCalls)
					continue;
			}
			if (owner != null) {
				if (ArgLayoutClassifier.openParen(owner).getLineNo() != lineNo
						|| ArgLayoutClassifier.closeParen(owner).getLineNo() != lineNo
						|| !opensInwardOfAll(round, owner, lineNo))
					continue;
				return JavaTernaryReformatter.reformat(
						lines, node, round.states().get(lineIndex), baseTabs(round, lineIndex)
				) instanceof Reformatted reformatted
						? shorter(round, lineIndex, reformatted.lines())
						: null;
			}
			final var start = startOf(node);
			if (DocComments.line(start) != lineNo
					|| !wrapsAfter(
							node, line.substring(0, LineText.charIndexOfColumn(line, DocComments.column(start))).strip()
					))
				continue;
			final var question = LineText.charIndexOfColumn(line, node.getColumnNo());
			final var colon = LineText.charIndexOfColumn(line, node.findFirstToken(TokenTypes.COLON).getColumnNo());
			final var indent = continuation(round, lineIndex);
			final var wrapped = List.of(
					head(round, lineIndex, question).stripTrailing(),
					indent + "? " + line.substring(question + 1, colon).strip(),
					indent + ": " + line.substring(colon + 1).strip()
			);
			return shorter(round, lineIndex, wrapped);
		}
		return null;
	}

	/**
	 * Whether a comment is written on line {@code lineNo}, in whole or in part: the last one starting
	 * before the next line reaches it, since comments never overlap.
	 */
	@CheckReturnValue
	private static boolean touchesComment(@Nonnull List<Comment> comments, int lineNo) {
		final var next = SourceComments.commentsFrom(comments, position(lineNo + 1, 0));
		return next > 0 && DocComments.line(comments.get(next - 1).end()) >= lineNo;
	}

	/**
	 * Line {@code lineIndex} broken at one of the logical expressions {@code nested} maps
	 * {@code outer} to, the last first, or failing that inside it. One is left alone when it is not
	 * wholly on the line, sits in a {@code for} header or a list opened or closed on the line, or waits
	 * for something around it ({@link #isExcluded}), when it is in a short comparison's operand
	 * ({@link #isInShortComparison}), or when what follows it is the line's long part
	 * ({@link #leavesLongTail}). Null when none breaks.
	 */
	@CheckReturnValue
	@Nullable
	private static Rewrap tryLogical(
			@Nonnull Round round,
			int lineIndex,
			@Nullable DetailAST outer,
			@Nonnull Map<DetailAST, List<DetailAST>> nested
	) {
		final var lineNo = lineIndex + 1;
		for (var logical : nested.getOrDefault(outer, List.of()).reversed()) {
			final var start = startOf(logical);
			if (DocComments.line(start) == lineNo && AstQuery.lastLine(logical) == lineNo && !isInForHeader(logical)
					&& !isInListClosingOrOpening(logical, lineNo) && !isExcluded(logical, start, lineNo)
					&& !isInShortComparison(round, logical, lineNo)) {
				final var broken = breakAtOperators(round, lineIndex, logical);
				if (broken != null && !leavesLongTail(round, lineIndex, logical, broken.replacement().getLast()))
					return broken;
			}
			final var inside = tryLogical(round, lineIndex, logical, nested);
			if (inside != null)
				return inside;
		}
		return null;
	}

	/**
	 * Line {@code lineIndex} with {@code owner}'s list split, or failing that one of the lists inside
	 * it that may split on its own ({@link #opensInward}) and nothing keeps whole ({@link #isExcluded}),
	 * the last first, but a call with short arguments in a ternary argument's condition after the others
	 * ({@link #isShortConditionCall}); {@code inner} maps each of the line's list owners to the ones
	 * nearest inside it, in column order. Null when none splits, or when something keeps the call
	 * {@code owner}'s chain would split ({@link #widestOfChain}) whole: a ternary argument then wraps
	 * instead.
	 */
	@CheckReturnValue
	@Nullable
	private static ListSplit tryOwner(
			@Nonnull Round round,
			int lineIndex,
			@Nonnull DetailAST owner,
			@Nonnull Map<DetailAST, List<DetailAST>> inner
	) {
		final var preferred = widestOfChain(round, lineIndex, owner);
		if (preferred != owner
				&& isExcluded(preferred, position(ArgLayoutClassifier.openParen(preferred)), lineIndex + 1))
			return null;
		final var preferredSplit = splitOwner(round, lineIndex, preferred);
		if (preferredSplit != null)
			return new ListSplit(preferred, preferredSplit);
		final var split = preferred == owner ? null : splitOwner(round, lineIndex, owner);
		if (split != null)
			return new ListSplit(owner, split);
		final var nested = new ArrayList<>(inner.getOrDefault(owner, List.of()).reversed());
		nested.sort(Comparator.comparing(candidate -> isShortConditionCall(round, lineIndex, owner, candidate)));
		for (var candidate : nested) {
			if (!isExcluded(candidate, position(ArgLayoutClassifier.openParen(candidate)), lineIndex + 1)
					&& opensInward(round, owner, candidate)) {
				final var innerSplit = tryOwner(round, lineIndex, candidate, inner);
				if (innerSplit != null)
					return innerSplit;
			}
		}
		return null;
	}

	/**
	 * The call to split in the chain {@code owner} is the last call of: {@code owner}, unless its
	 * arguments are short ({@link #isShort}), then the one of the chain's calls written on line
	 * {@code lineIndex} with the widest arguments, the last of equally wide ones.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST widestOfChain(@Nonnull Round round, int lineIndex, @Nonnull DetailAST owner) {
		var widest = owner;
		var widestArguments = argumentsText(round, lineIndex, owner);
		if (owner.getType() != TokenTypes.METHOD_CALL || !isShort(widestArguments))
			return owner;
		for (var call = receiverCall(owner); call != null; call = receiverCall(call)) {
			final var arguments = argumentsText(round, lineIndex, call);
			if (LineLength.tabExpandedLength(arguments) > LineLength.tabExpandedLength(widestArguments)) {
				widest = call;
				widestArguments = arguments;
			}
		}
		return widest;
	}

	/**
	 * {@code line} without {@code comment} and the whitespace after it. When nothing follows, the
	 * whitespace before it goes too; a comment leading the line leaves the indent; otherwise exactly
	 * one space parts the code on its two sides, none after {@code (} or {@code [} or before
	 * {@code ,}, {@code ;}, {@code )} or {@code ]}.
	 */
	@CheckReturnValue
	@Nonnull
	private static String withoutComment(@Nonnull String line, @Nonnull Comment comment) {
		final var before = line.substring(0, LineText.charIndexOfColumn(line, DocComments.column(comment.start())));
		var after = LineText.charIndexOfColumn(line, DocComments.column(comment.end()));
		while (after < line.length() && Character.isWhitespace(line.charAt(after)))
			++after;
		final var rest = line.substring(after);
		if (rest.isEmpty())
			return before.stripTrailing();
		if (before.isBlank())
			return before + rest;
		final var left = before.stripTrailing();
		final var glued = NO_SPACE_AFTER.indexOf(left.charAt(left.length() - 1)) >= 0
				|| NO_SPACE_BEFORE.indexOf(rest.charAt(0)) >= 0;
		return left + (glued ? "" : " ") + rest;
	}

	/**
	 * Whether the ternary {@code question}, written after {@code prefix} (stripped) on its line, is
	 * one step 7 wraps on lines of its own: it leads the line or follows a {@code ?} or {@code :}
	 * leading it, or it is what a {@code return}, an assignment statement or a statement-level
	 * declarator gives (not a {@code for} header's).
	 */
	@CheckReturnValue
	private static boolean wrapsAfter(@Nonnull DetailAST question, @Nonnull String prefix) {
		final var parent = question.getParent();
		return switch (prefix) {
			case "", ":", "?", "return" -> true;
			default -> AstQuery.isAssignmentOperator(parent.getType()) && isExpressionStatement(parent.getParent())
					|| parent.getType() == TokenTypes.EXPR && parent.getParent().getType() == TokenTypes.ASSIGN
							&& parent.getParent().getParent().getType() == TokenTypes.VARIABLE_DEF
							&& isStatementLevel(parent.getParent().getParent());
		};
	}

	/**
	 * Whether {@code node}, a parent of code starting at {@code start} on line {@code lineNo}, is
	 * something that code waits for: a ternary whose {@code ?} and {@code :} are both on the line with
	 * the code in a branch, which step 7 wraps first, or a block or class body opened on the line.
	 */
	@CheckReturnValue
	private static boolean wrapsFirst(@Nonnull DetailAST node, long start, int lineNo) {
		return switch (node.getType()) {
			case TokenTypes.OBJBLOCK -> node.findFirstToken(TokenTypes.LCURLY).getLineNo() == lineNo;
			case TokenTypes.QUESTION ->
					node.getLineNo() == lineNo && node.findFirstToken(TokenTypes.COLON).getLineNo() == lineNo
							&& start > position(node);
			case TokenTypes.SLIST -> node.getLineNo() == lineNo && node.findFirstToken(TokenTypes.RCURLY) != null;
			default -> false;
		};
	}

	private LongLineWrap() {
	}
}