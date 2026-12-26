package com.etk2000.checkstyle;

import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.ast.AstDisplay;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.LineLength;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that enforces optimal lambda parameter types:
 * <ul>
 *   <li>Prefer implicit types over explicit types or {@code var}
 *       when no annotations are present</li>
 *   <li>Prefer {@code var} over explicit types when annotations are present
 *       (annotations require {@code var} or explicit types)</li>
 *   <li>Prefer naked single parameter ({@code x ->}) over
 *       parenthesized ({@code (x) ->})</li>
 * </ul>
 */
public class LambdaParameterTypeCheck extends AbstractLineLimitCheck {
	/**
	 * One parameter as the rewrite needs it. {@code modifiers} is the text from where the parameter's
	 * own text begins (just past the {@code (} or the preceding {@code ,}) through its last modifier,
	 * annotation or {@code final}, so a comment written ahead of them rides along and a {@code final}
	 * after an annotation is kept; it is null when the parameter carries none.
	 */
	public record LambdaParam(@Nonnull String name, @Nullable TextSpan modifiers, boolean implicitType) {}

	/** A lambda's parameter list: the span from its {@code (} to its {@code )}, and its parameters. */
	public record LambdaParams(
			@Nonnull TextSpan listSpan,
			@Nonnull List<LambdaParam> params,
			boolean anyAnnotated
	) {}

	private static final int JAVA_VAR_LAMBDA_PARAMETERS = 11;
	static final String MSG_IMPLICIT = "lambda.param.use.implicit";
	static final String MSG_PARENS = "lambda.param.unnecessary.parens";
	static final String MSG_VAR = "lambda.param.use.var";

	/**
	 * Whether the rewrite can fold {@code params} onto its start line without losing anything. A list
	 * written across lines is folded onto one: a literal inside it is refused, while its comments move to
	 * the end of the folded line as one trailing comment, which counts toward its width, unless one is
	 * not {@linkplain SpanComments#mergeable mergeable}, which is refused as well. So is a list on one
	 * line with a comment that {@linkplain SpanComments#hidesCode hides code}. A fold that no longer
	 * fits and is wider than every line it replaces would widen the file's widest line, leaving an
	 * over-long line no fixer can clear. Reporting either costs a violation whose only outcome is
	 * "cannot fix", so the check stays silent and the fixer refuses.
	 */
	@CheckReturnValue
	public static boolean collapsible(
			@Nonnull List<String> lines, @Nonnull List<String> masked, @Nonnull LambdaParams params, int maxLineLength
	) {
		final var span = params.listSpan();
		final var first = span.start().line();
		final var last = span.end().line();
		// the mask is checked separately because it is a second buffer: it is length-preserving per
		// line, but a caller could still pass a shorter list
		if (AstSpan.outOfBounds(lines, span.start(), span.end()) || last >= masked.size())
			return false;

		// only a list written across lines has its comments moved: folding one already on a single
		// line moves nothing, and a comment there goes with the type it annotates
		var state = LexerState.NONE;
		for (var line = first; first != last && line <= last; ++line) {
			final var from = line == first ? span.start().index() : 0;
			final var to = line == last ? span.end().index() : lines.get(line).length();
			if (masked.get(line).length() < to)
				return false;
			final var text = lines.get(line).substring(from, to);
			if (!literalFreeOutsideComments(text, masked.get(line).substring(from, to), state))
				return false;
			state = JavaLineScanner.stateAfter(text, state);
		}
		final var comments = SpanComments.inside(lines, span, List.of());
		if (SpanComments.hidesCode(comments) || first != last && !SpanComments.mergeable(comments))
			return false;
		final var moved = first == last ? "" : SpanComments.merge(comments);

		final var rewritten = rewrittenList(lines, params);
		if (rewritten == null)
			return false;
		// a single-line list is measured too. `var` is longer than a one-character type name, so an
		// annotated list whose parameters are written `@A T t` grows by two characters each, and a
		// line already near the limit crosses it
		final var folded = lines.get(first).substring(0, span.start().index())
				+ rewritten
				+ lines.get(last).substring(span.end().index())
				+ (moved.isEmpty() ? "" : ' ' + moved);
		final var foldedLength = LineLength.tabExpandedLength(folded);
		if (foldedLength <= maxLineLength)
			return true;
		for (var line = first; line <= last; ++line) {
			if (foldedLength <= LineLength.tabExpandedLength(lines.get(line)))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static List<DetailAST> collectParamDefs(@Nonnull DetailAST parameters) {
		final var paramDefs = new ArrayList<DetailAST>();
		for (var child = parameters.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.PARAMETER_DEF)
				paramDefs.add(child);
		}
		return paramDefs;
	}

	/**
	 * {@code lambda}'s parameter list, or null when it has no parenthesized list to rewrite (a naked
	 * single parameter, or a shape whose tokens the parse did not produce).
	 */
	@CheckReturnValue
	@Nullable
	private static LambdaParams describe(@Nonnull DetailAST lambda, @Nonnull List<String> lines) {
		final var parameters = lambda.findFirstToken(TokenTypes.PARAMETERS);
		final var lparen = lambda.findFirstToken(TokenTypes.LPAREN);
		final var rparen = lambda.findFirstToken(TokenTypes.RPAREN);
		if (parameters == null || lparen == null || rparen == null)
			return null;

		final var listStart = AstSpan.tokenStart(lines, lparen);
		final var listEnd = AstSpan.tokenEnd(lines, rparen);
		if (listStart == null || listEnd == null)
			return null;

		final var params = new ArrayList<LambdaParam>();
		var anyAnnotated = false;
		var textStart = AstSpan.tokenEnd(lines, lparen);
		for (var child = parameters.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.COMMA) {
				textStart = AstSpan.tokenEnd(lines, child);
				continue;
			}
			if (child.getType() != TokenTypes.PARAMETER_DEF)
				continue;

			final var ident = child.findFirstToken(TokenTypes.IDENT);
			if (ident == null || textStart == null)
				return null;
			final var modifiers = child.findFirstToken(TokenTypes.MODIFIERS);
			final var lastModifier = modifiers == null ? null : modifiers.getLastChild();
			final TextSpan modifiersSpan;
			if (lastModifier == null)
				modifiersSpan = null;
			else {
				final var modifiersEnd = AstSpan.spanEnd(lines, lastModifier);
				if (modifiersEnd == null)
					return null;
				modifiersSpan = new TextSpan(textStart, modifiersEnd);
			}
			anyAnnotated |= hasAnnotations(child);
			params.add(new LambdaParam(ident.getText(), modifiersSpan, isImplicitType(child)));
		}
		return params.isEmpty() ? null : new LambdaParams(new TextSpan(listStart, listEnd), params, anyAnnotated);
	}

	@CheckReturnValue
	private static boolean hasAnnotations(@Nonnull DetailAST paramDef) {
		final var mods = paramDef.findFirstToken(TokenTypes.MODIFIERS);
		return mods != null && mods.findFirstToken(TokenTypes.ANNOTATION) != null;
	}

	/**
	 * Whether {@code paramDef}'s written type carries a type-use annotation anywhere: on a qualified
	 * name's segment, an array dimension, varargs or a type argument. Neither an implicit type nor
	 * {@code var} can carry one, so the rewrite would delete it.
	 */
	@CheckReturnValue
	private static boolean hasTypeAnnotation(@Nonnull DetailAST paramDef) {
		for (var child = paramDef.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.MODIFIERS
					&& !AstQuery.collectMatching(child, node -> node.getType() == TokenTypes.ANNOTATION).isEmpty())
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isImplicitType(@Nonnull DetailAST paramDef) {
		final var type = paramDef.findFirstToken(TokenTypes.TYPE);
		return type == null || type.getFirstChild() == null;
	}

	@CheckReturnValue
	private static boolean isVarType(@Nonnull DetailAST paramDef) {
		final var type = paramDef.findFirstToken(TokenTypes.TYPE);
		if (type == null)
			return false;
		final var ident = type.findFirstToken(TokenTypes.IDENT);
		return ident != null && "var".equals(ident.getText());
	}

	/**
	 * Whether {@code text}, read from {@code state}, matches {@code masked} everywhere outside its
	 * comments. The mask blanks comments and literals alike, so whatever else differs is a literal.
	 */
	@CheckReturnValue
	private static boolean literalFreeOutsideComments(
			@Nonnull String text, @Nonnull String masked, @Nonnull LexerState state
	) {
		var pos = 0;
		var scanState = state;
		while (pos < text.length()) {
			final var marker = JavaLineScanner.firstCommentMarker(text.substring(pos), scanState);
			final var codeEnd = marker < 0 ? text.length() : pos + marker;
			if (!text.substring(pos, codeEnd).equals(masked.substring(pos, codeEnd)))
				return false;
			if (marker < 0 || !scanState.inBlockComment() && text.startsWith("//", codeEnd))
				return true;
			final var close = text.indexOf("*/", scanState.inBlockComment() ? codeEnd : codeEnd + 2);
			if (close < 0)
				return true;
			scanState = LexerState.NONE;
			pos = close + 2;
		}
		return true;
	}

	/**
	 * The parameter list of the lambda reported at the 0-based {@code (line, column)}, or null when no
	 * lambda is reported there. A violation lands either on the {@code LAMBDA} itself (the
	 * unnecessary-parens rule) or on one of its {@code PARAMETER_DEF}s, so both are matched.
	 */
	@CheckReturnValue
	@Nullable
	public static LambdaParams paramsAt(
			@Nonnull DetailAST root, @Nonnull List<String> lines, int line, int column
	) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.LAMBDA && reportsAt(node, line, column))
				return describe(node, lines);
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return null;
	}

	/** Whether {@code lambda} or one of its parameters is positioned at the 0-based {@code (line, column)}. */
	@CheckReturnValue
	private static boolean reportsAt(@Nonnull DetailAST lambda, int line, int column) {
		if (lambda.getLineNo() == line + 1 && lambda.getColumnNo() == column)
			return true;
		final var parameters = lambda.findFirstToken(TokenTypes.PARAMETERS);
		if (parameters == null)
			return false;
		for (var param : collectParamDefs(parameters)) {
			if (param.getLineNo() == line + 1 && param.getColumnNo() == column)
				return true;
		}
		return false;
	}

	/**
	 * The parameter list as the rewrite will write it, parentheses included, or the bare name when
	 * the parentheses go too. Java requires one form across a lambda's parameters, so a group with
	 * any annotated parameter puts every parameter on {@code var}.
	 *
	 * <p>Null when an annotation's text cannot be sliced, which is what a span crossing a comment or
	 * a literal does. Returning the parameter without its annotations instead would delete them.
	 */
	@CheckReturnValue
	@Nullable
	public static String rewrittenList(@Nonnull List<String> lines, @Nonnull LambdaParams params) {
		final var written = params.params();
		if (written.size() == 1 && !params.anyAnnotated())
			return written.getFirst().name();

		final var sb = new StringBuilder("(");
		for (var i = 0; i < written.size(); ++i) {
			if (i > 0)
				sb.append(", ");
			final var text = rewrittenParam(lines, written.get(i), params.anyAnnotated());
			if (text == null)
				return null;
			sb.append(text);
		}
		return sb.append(')').toString();
	}

	@CheckReturnValue
	@Nullable
	private static String rewrittenParam(
			@Nonnull List<String> lines, @Nonnull LambdaParam param, boolean anyAnnotated
	) {
		if (!anyAnnotated || param.implicitType())
			return param.name();
		final var modifiers = param.modifiers();
		if (modifiers == null)
			return "var " + param.name();
		final var text = AstSpan.sliceSpan(lines, modifiers.start(), modifiers.end());
		return text == null ? null : text.strip() + " var " + param.name();
	}

	/**
	 * Whether the written parameter types of {@code lambda} may be what javac infers the generic
	 * method it is passed to from: the lambda is an argument of a bare or type-qualified call, such as
	 * {@code Comparator.comparing}, whose result has no target type to infer from instead, because it
	 * is the receiver of another call ({@code comparing(...).reversed()}) or initializes a
	 * {@code var}. An implicitly typed lambda is not pertinent to applicability (JLS 15.12.2.2), so
	 * dropping its types, or writing {@code var} for them, can leave the type parameter
	 * {@code Object} and the body no longer compiling.
	 */
	@CheckReturnValue
	private static boolean typesMayDriveInference(@Nonnull DetailAST lambda) {
		var argument = lambda.getParent();
		if (argument.getType() == TokenTypes.EXPR)
			argument = argument.getParent();
		final var call = argument.getType() == TokenTypes.ELIST ? argument.getParent() : null;
		if (call == null || call.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var callee = call.getFirstChild();
		final var qualifier = callee.getType() == TokenTypes.DOT ? callee.getFirstChild() : null;
		final var typeName = qualifier == null ? null
				: qualifier.getType() == TokenTypes.DOT ? qualifier.getLastChild() : qualifier;
		if (callee.getType() != TokenTypes.IDENT
				&& (typeName == null || typeName.getType() != TokenTypes.IDENT
						|| !JavaNaming.looksLikeType(typeName.getText())))
			return false;

		final var holder = call.getParent();
		if (holder.getType() == TokenTypes.DOT)
			return holder.getFirstChild() == call;

		final var assign = holder.getType() == TokenTypes.EXPR ? holder.getParent() : null;
		final var declaration = assign == null || assign.getType() != TokenTypes.ASSIGN ? null : assign.getParent();
		return declaration != null && declaration.getType() == TokenTypes.VARIABLE_DEF && isVarType(declaration);
	}

	private int javaRelease = Integer.MAX_VALUE;
	private List<String> maskedLines = List.of(), sourceLines = List.of();

	@Override
	public void beginTree(@Nullable DetailAST rootAST) {
		sourceLines = List.of(getLines());
		maskedLines = JavaLineScanner.maskAll(sourceLines);
	}

	@CheckReturnValue
	private boolean collapsible(@Nonnull DetailAST lambda) {
		final var described = describe(lambda, sourceLines);
		return described != null && collapsible(sourceLines, maskedLines, described, maxLineLength());
	}

	@Override
	public void finishTree(@Nullable DetailAST rootAST) {
		maskedLines = List.of();
		sourceLines = List.of();
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.LAMBDA};
	}

	/**
	 * Called by Checkstyle via reflection when {@code javaRelease} is set in the config: below
	 * {@value #JAVA_VAR_LAMBDA_PARAMETERS} a lambda parameter cannot be {@code var}, so an annotated
	 * one is not told to use it.
	 */
	public void setJavaRelease(int javaRelease) {
		this.javaRelease = AbstractJavaReleaseCheck.positiveJavaRelease(javaRelease);
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		final var params = ast.findFirstToken(TokenTypes.PARAMETERS);
		if (params == null)
			return;

		final var paramDefs = collectParamDefs(params);
		if (paramDefs.isEmpty() || !collapsible(ast))
			return;

		if (paramDefs.size() == 1 && isImplicitType(paramDefs.getFirst()) && !hasAnnotations(paramDefs.getFirst())) {
			log(ast, MSG_PARENS);
			return;
		}
		if (typesMayDriveInference(ast) || paramDefs.stream().anyMatch(LambdaParameterTypeCheck::hasTypeAnnotation))
			return;

		var anyAnnotated = false;
		for (var param : paramDefs) {
			if (hasAnnotations(param)) {
				anyAnnotated = true;
				break;
			}
		}

		for (var param : paramDefs) {
			if (isImplicitType(param))
				continue;

			if (anyAnnotated) {
				if (!isVarType(param) && javaRelease >= JAVA_VAR_LAMBDA_PARAMETERS)
					log(param, MSG_VAR, AstDisplay.parameterTypeText(param));
			}
			else
				log(param, MSG_IMPLICIT, AstDisplay.parameterTypeText(param));
		}
	}
}