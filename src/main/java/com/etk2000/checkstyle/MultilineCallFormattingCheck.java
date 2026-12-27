package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.format.ArgLayoutClassifier;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that enforces multiline call/signature formatting:
 * no arguments on the opening paren line, and no arguments on the closing paren line.
 * <p>
 * Exception ("ternary"): calls with exactly one argument that is a ternary expression. The
 * condition stays on the opening paren line, and the closing paren goes on its own line (not on
 * the same line as the last ternary branch).
 * <p>
 * Exception ("inline block"): calls with exactly one argument that is a lambda, anonymous class,
 * constructor call, or special processing method ({@code List.of}, {@code Map.of},
 * {@code Arrays.asList}, {@code Context.getString},
 * {@code Context.getResources().getQuantityString}) are exempt: the argument stays on the
 * opening paren line and its closing brace/paren on the closing paren line. For braceless
 * (expression) lambdas that extend past the opening line, the closing paren goes on its own line
 * instead. For constructor calls followed by method chaining (e.g. {@code new Foo().bar()}), the
 * constructor starts on the opening paren line and the closing paren goes on its own line (same
 * rule as braceless lambdas that extend past the opening line). Exception to both: when the argument's
 * last line starts with a closer whose opener is on the opening paren line and has the same leading
 * whitespace as the opening paren line, the closing paren stacks onto it ({@code ).fadeIn());}). A
 * stacked closer at any other indent is a violation, after a plain constructor too.
 * <p>
 * Exception ("method call arg"): calls with exactly one argument that is a plain method call.
 * The inner call stays on the opening paren line and closing parens are stacked on the same line.
 * This also applies when there are exactly two arguments and the first is {@code this} or an
 * Android resource identifier.
 * <p>
 * Exception ("text block"): when the last argument is a bare text block whose opening {@code """} is
 * on the opening paren line and whose closing {@code """} is on the closing paren line
 * ({@code log("""} ... {@code """);}, {@code assertEquals(expected, """} ... {@code """);}), neither the
 * opening nor the closing rule applies. A text block wrapped in a call, cast, operator or parentheses
 * ({@code """.formatted(x)}, {@code """ + x}) does not count.
 * <p>
 * Both ternary and inline block exceptions also apply when there are exactly two arguments and
 * the first is {@code this} or an Android resource identifier ({@code R.xxx.yyy} or
 * {@code android.R.xxx.yyy}).
 * <p>
 * The inline block exception also applies to {@code Handler.postDelayed} with a braced lambda
 * as the first argument and the delay as the second. When that lambda's body is a single expression
 * statement and the whole call fits on one line (without crossing a multi-line literal), the call
 * must be written on one line instead.
 * <p>
 * The inline block exception also applies to {@code computeIfAbsent} with a braced lambda as the
 * second argument (the key stays on the opening paren line and the lambda's closing brace/paren on
 * the closing paren line). This is gated on the method name specifically, not on any two-argument
 * call with a lambda, because a {@code computeIfAbsent} key is short whereas an arbitrary method's
 * first argument may be long and should not be forced onto the opening line.
 * <p>
 * The inline block exception also applies to a two-argument {@code put} whose second argument is an
 * inline block (a chained constructor such as {@code new JSONObject().put(...)}, a lambda, or an
 * anonymous class): the key stays on the opening paren line and the value's closing brace/paren on
 * the closing paren line. Like {@code computeIfAbsent} this is gated on the method name
 * specifically, because a {@code put} key is short.
 * <p>
 * Separately, a {@code new JSONObject().put(k, v)} expression (a fresh {@code new JSONObject()} with
 * exactly one {@code .put}, not chained further) whose value is simple (a literal, variable, or
 * single non-chained method call, i.e. not a nested {@code new JSONObject()}, chained call, ternary,
 * or lambda) must be written on one line when its collapsed form fits within the configured line
 * limit; splitting the {@code new JSONObject()} from its {@code .put} across lines is a violation.
 * Multi-{@code put} builders and non-simple values stay multiline.
 * <p>
 * {@code getString} is recognized with a known Context receiver: a variable assigned from
 * {@code requireContext()}/{@code getContext()}/{@code requireActivity()}/{@code getActivity()},
 * a parameter typed as {@code Context}, or calling directly on one of those methods.
 */
public class MultilineCallFormattingCheck extends AbstractLineLimitCheck {
	/**
	 * A layout violation on {@code node}. {@code realign} marks a closing violation whose {@code )} line starts
	 * with a {@link #stackedCloser stacked closer} at the wrong indent.
	 */
	record LayoutViolation(@Nonnull DetailAST node, @Nonnull String messageKey, boolean realign) {
		LayoutViolation(@Nonnull DetailAST node, @Nonnull String messageKey) {
			this(node, messageKey, false);
		}
	}

	static final String MSG_CLOSING = "multiline.args.on.closing.paren";
	static final String MSG_LAMBDA_NOT_ON_CLOSING = "multiline.lambda.not.on.closing.paren";
	static final String MSG_LAMBDA_NOT_ON_OPENING = "multiline.lambda.not.on.opening.paren";
	static final String MSG_OPENING = "multiline.args.on.opening.paren";
	private static final String MSG_POSTDELAYED_ONE_LINE = "multiline.postdelayed.one.line";
	private static final String MSG_PUT_COLLAPSIBLE = "multiline.put.collapsible";
	static final String MSG_SHARED_LINE = "multiline.args.shared.line";
	static final String MSG_TERNARY_COLON_LINE = "multiline.ternary.colon.wrong.line";
	static final String MSG_TERNARY_NOT_ON_CLOSING = "multiline.ternary.not.on.closing.paren";
	static final String MSG_TERNARY_NOT_ON_OPENING = "multiline.ternary.not.on.opening.paren";
	static final String MSG_TERNARY_QUESTION_LINE = "multiline.ternary.question.wrong.line";

	@CheckReturnValue
	public static boolean containsChainedConstructor(@Nonnull DetailAST ast) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(ast);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.LITERAL_NEW && node.getParent() != null
					&& node.getParent().getType() == TokenTypes.DOT)
				return true;
			if (node.getType() == TokenTypes.ELIST || node.getType() == TokenTypes.OBJBLOCK
					|| node.getType() == TokenTypes.SLIST)
				continue;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * Which calls of the file {@code root} is the tree of are {@code getString}/{@code getQuantityString}
	 * calls on a {@code Context}, the inline-block arguments this check recognizes by their receiver.
	 */
	@CheckReturnValue
	@Nonnull
	public static Predicate<DetailAST> contextSpecialCalls(@Nonnull DetailAST root) {
		final var index = new ContextReceiverIndex();
		index.prime(root);
		return index::isContextSpecial;
	}

	@CheckReturnValue
	@Nullable
	static DetailAST findFirstArg(@Nonnull DetailAST ast) {
		return switch (ast.getType()) {
			case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF -> {
				final var params = ast.findFirstToken(TokenTypes.PARAMETERS);
				yield params == null ? null : params.findFirstToken(TokenTypes.PARAMETER_DEF);
			}
			case TokenTypes.LITERAL_NEW, TokenTypes.METHOD_CALL, TokenTypes.SUPER_CTOR_CALL -> {
				final var elist = ast.findFirstToken(TokenTypes.ELIST);
				yield elist == null ? null : elist.getFirstChild();
			}
			default -> null;
		};
	}

	@CheckReturnValue
	@Nullable
	static DetailAST findLastArg(@Nonnull DetailAST ast) {
		return switch (ast.getType()) {
			case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF -> {
				final var params = ast.findFirstToken(TokenTypes.PARAMETERS);
				yield params == null ? null : AstQuery.lastChildOfType(params, TokenTypes.PARAMETER_DEF);
			}
			case TokenTypes.LITERAL_NEW, TokenTypes.METHOD_CALL, TokenTypes.SUPER_CTOR_CALL -> {
				final var arguments = AstQuery.argumentsIn(ast);
				yield arguments.isEmpty() ? null : arguments.getLast();
			}
			default -> null;
		};
	}

	@CheckReturnValue
	public static boolean isDirectBracelessLambda(@Nonnull DetailAST ast) {
		final var node = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		return node != null && node.getType() == TokenTypes.LAMBDA
				&& node.findFirstToken(TokenTypes.SLIST) == null;
	}

	@CheckReturnValue
	private static boolean isDirectMethodCall(@Nonnull DetailAST ast) {
		final var node = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		return node != null && node.getType() == TokenTypes.METHOD_CALL;
	}

	@CheckReturnValue
	private static boolean isDirectPlainConstructor(@Nonnull DetailAST ast) {
		final var node = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		return node != null && node.getType() == TokenTypes.LITERAL_NEW
				&& node.findFirstToken(TokenTypes.OBJBLOCK) == null;
	}

	@CheckReturnValue
	public static boolean isSingleMethodCallArg(@Nonnull DetailAST ast) {
		final var arguments = AstQuery.argumentsIn(ast);
		return arguments.size() == 1 && isDirectMethodCall(arguments.getFirst());
	}

	/**
	 * Whether {@code arg} is a bare text block (not wrapped in a call, cast, operator or parentheses) whose
	 * opening delimiter is on {@code openLine} and whose closing delimiter is on {@code closeLine}.
	 */
	@CheckReturnValue
	private static boolean isTextBlockSpanningParens(@Nullable DetailAST arg, int openLine, int closeLine) {
		if (arg == null)
			return false;
		final var literal = arg.getType() == TokenTypes.EXPR ? arg.getFirstChild() : arg;
		return literal != null && literal.getType() == TokenTypes.TEXT_BLOCK_LITERAL_BEGIN
				&& literal.getLineNo() == openLine && AstQuery.lastLine(literal) == closeLine;
	}

	@CheckReturnValue
	private static boolean isThisAndMethodCallArgs(@Nonnull DetailAST ast) {
		final var arguments = AstQuery.argumentsIn(ast);
		return arguments.size() == 2 && ArgLayoutClassifier.isCompactFirstArg(arguments.getFirst())
				&& isDirectMethodCall(arguments.get(1));
	}

	/** The last node of the operand {@code first} starts, the parentheses around it included. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST lastNodeOfOperand(@Nonnull DetailAST first) {
		var last = first;
		while (last.getType() == TokenTypes.LPAREN)
			last = last.getNextSibling();
		while (last.getNextSibling().getType() == TokenTypes.RPAREN)
			last = last.getNextSibling();
		return last;
	}

	final ContextReceiverIndex contextReceivers = new ContextReceiverIndex();
	@Nullable
	private String[] cachedLines, primedLines;

	private void addSharedLineViolations(@Nonnull DetailAST ast, @Nonnull List<LayoutViolation> out) {
		final var firstArg = findFirstArg(ast);
		final var lastArg = findLastArg(ast);
		if (firstArg == null || lastArg == null || firstArg.getLineNo() == lastArg.getLineNo())
			return;

		final var argList = switch (ast.getType()) {
			case TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF ->
					ast.findFirstToken(TokenTypes.PARAMETERS);
			case TokenTypes.LITERAL_NEW, TokenTypes.METHOD_CALL, TokenTypes.SUPER_CTOR_CALL ->
					ast.findFirstToken(TokenTypes.ELIST);
			default -> null;
		};
		if (argList == null)
			return;

		final var isParams = argList.getType() == TokenTypes.PARAMETERS;
		DetailAST prev = null;
		for (var child = argList.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (isParams) {
				if (child.getType() != TokenTypes.PARAMETER_DEF)
					continue;
			}
			else if (child.getType() == TokenTypes.COMMA)
				continue;

			if (prev != null && child.getLineNo() <= AstQuery.lastLine(prev))
				out.add(new LayoutViolation(child, MSG_SHARED_LINE));
			prev = child;
		}
	}

	/**
	 * The single layout-analysis pass shared by the check and the fixer. Returns every layout
	 * violation the given call/signature would emit.
	 */
	@CheckReturnValue
	@Nonnull
	List<LayoutViolation> analyzeLayout(@Nonnull DetailAST ast) {
		final var out = new ArrayList<LayoutViolation>();

		final var openToken = ArgLayoutClassifier.openParen(ast);
		final var openLine = openToken.getLineNo();

		final var rparen = ArgLayoutClassifier.closeParen(ast);
		if (rparen == null)
			return out;

		final var closeLine = rparen.getLineNo();

		// the `.put` is single-line, so this must run before the same-line early return below
		if (ast.getType() == TokenTypes.METHOD_CALL
				&& JsonObjectPutCollapse.isViolation(ast, sourceLines(), maxLineLength())) {
			out.add(new LayoutViolation(openToken, MSG_PUT_COLLAPSIBLE));
			return out;
		}

		if (openLine == closeLine)
			return out;

		final var firstArg = findFirstArg(ast);
		if (firstArg == null)
			return out;

		if (ArgLayoutClassifier.isTernaryConfiguration(ast)) {
			final var ternaryArg = findLastArg(ast);
			final var question = ternaryArg != null && ternaryArg.getType() == TokenTypes.EXPR
					? ternaryArg.getFirstChild() : ternaryArg;
			final var condition = question != null ? question.getFirstChild() : null;
			if (condition != null && condition.getLineNo() != openLine)
				out.add(new LayoutViolation(openToken, MSG_TERNARY_NOT_ON_OPENING));

			if (condition != null) {
				final var colon = question.findFirstToken(TokenTypes.COLON);
				final var conditionEndLine = AstQuery.lastLine(lastNodeOfOperand(condition));
				if (question.getLineNo() != conditionEndLine
						|| (colon != null && colon.getLineNo() != question.getLineNo())) {
					if (question.getLineNo() != conditionEndLine + 1)
						out.add(new LayoutViolation(question, MSG_TERNARY_QUESTION_LINE));
					if (colon != null && colon.getLineNo() != AstQuery.lastLine(colon.getPreviousSibling()) + 1)
						out.add(new LayoutViolation(colon, MSG_TERNARY_COLON_LINE));

					if (AstQuery.lastLine(ternaryArg) == closeLine)
						out.add(new LayoutViolation(rparen, MSG_CLOSING));
				}
				else if (AstQuery.lastLine(ternaryArg) != closeLine)
					out.add(new LayoutViolation(rparen, MSG_TERNARY_NOT_ON_CLOSING));
			}
			return out;
		}

		if (ArgLayoutClassifier.isPostDelayedWithInlineBlock(ast)) {
			final var lambda = ArgLayoutClassifier.directBracedLambda(firstArg);
			final var slist = lambda != null ? lambda.findFirstToken(TokenTypes.SLIST) : null;
			if (slist != null && AstQuery.singleExpressionStatementBody(slist) != null
					&& !crossesMultilineLiteral(openLine, closeLine)
					&& LineCollapse.fitsOnOneLine(sourceLines(), openLine, closeLine, maxLineLength()))
				out.add(new LayoutViolation(openToken, MSG_POSTDELAYED_ONE_LINE));
			else {
				if (AstQuery.firstLine(firstArg) != openLine)
					out.add(new LayoutViolation(openToken, MSG_LAMBDA_NOT_ON_OPENING));
				if (AstQuery.lastLine(firstArg) != closeLine)
					out.add(new LayoutViolation(rparen, MSG_LAMBDA_NOT_ON_CLOSING));
			}
			return out;
		}

		// an inline block whose first argument cannot be pulled up onto the `(` line is laid out by the generic
		// rules: its own closing rule would stack `)` onto an argument the `(` line does not hold
		if (ArgLayoutClassifier.isInlineBlockConfiguration(ast, contextReceivers::isContextSpecial)
				&& (AstQuery.firstLine(firstArg) == openLine
						|| inlineBlockOpeningPullUpFeasible(findLastArg(ast), openLine, closeLine))) {
			final var lastArg = findLastArg(ast);
			if (AstQuery.firstLine(firstArg) != openLine)
				out.add(new LayoutViolation(openToken, MSG_LAMBDA_NOT_ON_OPENING));

			if (lastArg != null) {
				if ((isDirectBracelessLambda(lastArg) || containsChainedConstructor(lastArg))
						&& AstQuery.lastLine(lastArg) != openLine) {
					if (AstQuery.lastLine(lastArg) == closeLine) {
						final var stacked = stackedCloser(lastArg, openLine, closeLine);
						if (!stacked || !indentsMatch(openLine, closeLine))
							out.add(new LayoutViolation(rparen, MSG_CLOSING, stacked));
					}
				}
				else if (AstQuery.lastLine(lastArg) != closeLine)
					out.add(new LayoutViolation(rparen, MSG_LAMBDA_NOT_ON_CLOSING));
				else if (isDirectPlainConstructor(lastArg) && !indentsMatch(openLine, closeLine)
						&& stackedCloser(lastArg, openLine, closeLine))
					out.add(new LayoutViolation(rparen, MSG_CLOSING, true));
			}
			return out;
		}

		final var lastArg = findLastArg(ast);
		if (lastArg != null && (isSingleMethodCallArg(ast) || isThisAndMethodCallArgs(ast))
				&& AstQuery.firstLine(lastArg) == openLine) {
			if (AstQuery.lastLine(lastArg) != closeLine)
				out.add(new LayoutViolation(rparen, MSG_LAMBDA_NOT_ON_CLOSING));
			return out;
		}

		if (isTextBlockSpanningParens(lastArg, openLine, closeLine))
			return out;

		if (firstArg.getLineNo() == openLine)
			out.add(new LayoutViolation(openToken, MSG_OPENING));

		if (lastArg != null && AstQuery.lastLine(lastArg) == closeLine)
			out.add(new LayoutViolation(rparen, MSG_CLOSING));

		if (ast.getType() != TokenTypes.METHOD_CALL || !ArgLayoutClassifier.isStaticSpecialInlineMethodCall(ast))
			addSharedLineViolations(ast, out);

		return out;
	}

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		cachedLines = null;
		contextReceivers.clear();
		primedLines = null;
		// a comments-only or empty file has no compilation unit, so checkstyle passes a null root
		if (rootAST != null)
			contextReceivers.prime(rootAST);
	}

	/**
	 * Whether {@code [fromLine .. toLine)} crosses a text block or multi-line block comment. The
	 * width gate refuses only text blocks, because the joiners it answers for join whole lines and so
	 * keep a block comment intact; {@code JavaPostDelayedReformatter} instead slices within lines at
	 * AST columns, where a block comment cannot survive, so that caller needs the wider refusal or it
	 * reports a violation its own reformatter will always decline.
	 */
	@CheckReturnValue
	private boolean crossesMultilineLiteral(int fromLine, int toLine) {
		final var lines = sourceLines();
		var state = JavaLineScanner.LexerState.NONE;
		for (var line = fromLine; line < toLine; ++line) {
			if (line < 1 || line > lines.length)
				continue;
			state = JavaLineScanner.stateAfter(lines[line - 1], state);
			if (state.inMultilineLiteral())
				return true;
		}
		return false;
	}

	/** Drops what would otherwise pin this file's tree and lines, the resolver behind {@link #contextReceivers} too. */
	@Override
	public void finishTree(@Nullable DetailAST rootAST) {
		cachedLines = null;
		contextReceivers.clear();
		ProvenTypes.clearForRoot();
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.CTOR_DEF,
				TokenTypes.LITERAL_NEW,
				TokenTypes.METHOD_CALL,
				TokenTypes.METHOD_DEF,
				TokenTypes.SUPER_CTOR_CALL
		};
	}

	/** Whether lines {@code openLine} and {@code closeLine} have the same raw leading whitespace. */
	@CheckReturnValue
	private boolean indentsMatch(int openLine, int closeLine) {
		final var lines = sourceLines();
		return LineText.extractIndent(lines[closeLine - 1]).equals(LineText.extractIndent(lines[openLine - 1]));
	}

	/**
	 * Whether the fixer could pull the first argument of an inline-block configuration onto the {@code (}
	 * line. A single-physical-line value ({@code lastArg} on one line) has only one clean shape, the whole
	 * call collapsed onto one line, so the pull-up is feasible only when that line fits within the
	 * configured line limit. A multi-line value keeps its tail, so the pull-up joins the {@code (} line
	 * through the value's first line: a {@code //} comment on any joined line but that last (kept) one
	 * would swallow the value, making the pull-up infeasible.
	 */
	@CheckReturnValue
	private boolean inlineBlockOpeningPullUpFeasible(@Nullable DetailAST lastArg, int openLine, int closeLine) {
		if (lastArg != null && AstQuery.firstLine(lastArg) == AstQuery.lastLine(lastArg))
			return LineCollapse.fitsOnOneLine(sourceLines(), openLine, closeLine, true, maxLineLength());

		// scan the argument lines the pull-up would join (the key line(s) between the ( line and the value's
		// first line), not the ( line itself: joining the ( line keeps its code and appends the argument, so a
		// // comment there is a separate concern the fixer skips on, not a swallow this rule suppresses. The
		// lexer state is threaded from the ( line so a // inside a text block / block comment on a key line is
		// masked, not mistaken for a real trailing comment; a line that begins inside such a literal carries no
		// code-level comment and is skipped
		final var lines = sourceLines();
		final var headEnd = lastArg != null ? AstQuery.firstLine(lastArg) : closeLine;
		var state = JavaLineScanner.LexerState.NONE;
		for (var line = openLine; line < headEnd; ++line) {
			if (line < 1 || line > lines.length)
				continue;
			final var raw = lines[line - 1];
			final var beganInLiteral = state.inTextBlock() || state.inBlockComment();
			state = JavaLineScanner.stateAfter(raw, state);
			if (line == openLine || beganInLiteral)
				continue;
			if (JavaLineScanner.firstLineComment(raw, JavaLineScanner.LexerState.NONE) >= 0)
				return false;
		}
		return true;
	}

	/**
	 * Redirects the layout-feasibility gates to the source text the fixer parsed its AST from, so
	 * they read real lines when a static resolver runs {@link #analyzeLayout} on an otherwise
	 * uninitialized check instance.
	 */
	void primeLines(@Nonnull List<String> lines) {
		primedLines = lines.toArray(String[]::new);
	}

	/**
	 * The file's lines, memoized because {@code getLines()} hands back a fresh copy of the whole file
	 * on every call and the width gates ask for it once per candidate call.
	 */
	@CheckReturnValue
	@Nonnull
	private String[] sourceLines() {
		if (primedLines != null)
			return primedLines;
		if (cachedLines == null)
			cachedLines = getLines();
		return cachedLines;
	}

	/**
	 * Whether line {@code closeLine} starts with the closing paren of a call or constructor inside {@code arg}
	 * whose opening paren is on {@code openLine} (a stacked closer, as in {@code ).fadeIn());} closing a
	 * {@code new Dialog(} written on the opening paren line).
	 *
	 * <p>A child is followed only while no later sibling starts before {@code closeLine}: siblings are in
	 * source order, so such a child ends before that line and cannot hold its first token.
	 */
	@CheckReturnValue
	private boolean stackedCloser(@Nonnull DetailAST arg, int openLine, int closeLine) {
		final var closerColumn = LineText.extractIndent(sourceLines()[closeLine - 1]).length();
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(arg);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.LITERAL_NEW || node.getType() == TokenTypes.METHOD_CALL) {
				final var rparen = ArgLayoutClassifier.closeParen(node);
				if (rparen != null && rparen.getLineNo() == closeLine && rparen.getColumnNo() == closerColumn)
					return ArgLayoutClassifier.openParen(node).getLineNo() == openLine;
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
				final var next = child.getNextSibling();
				if (next == null || next.getLineNo() >= closeLine)
					stack.push(child);
			}
		}
		return false;
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		for (var violation : analyzeLayout(ast))
			log(violation.node(), violation.messageKey());
	}
}