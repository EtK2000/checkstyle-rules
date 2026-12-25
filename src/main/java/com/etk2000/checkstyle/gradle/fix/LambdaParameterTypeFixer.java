package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.LambdaParameterTypeCheck;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Rewrites a lambda's parameter list to the form {@link LambdaParameterTypeCheck} asked for. The
 * list, its parameters and the spans to slice all come from the check, so neither side re-derives
 * the decision from text.
 *
 * <p>The written type is never re-emitted, only dropped or replaced by {@code var}. That is what
 * keeps a C-style {@code int a[]} and a varargs {@code String... a} from leaving brackets or an
 * ellipsis behind: there is no type span to get the extent of wrong.
 */
class LambdaParameterTypeFixer implements CheckstyleFixer {
	@CheckReturnValue
	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var params = FixerAst.locate(
				lines,
				lineIndex,
				charColumn,
				(root, line, column) -> LambdaParameterTypeCheck.paramsAt(root, lines, line, column)
		);
		if (params == null)
			return FixerAst.noTarget(lines, lineIndex, charColumn);

		// the check gated this too, but on checkstyle's own file text; this buffer is the one earlier
		// fixes in the same pass have been editing, so the decision is taken again against it
		final var emitted = LambdaParameterTypeCheck.rewrittenList(lines, params);
		if (emitted == null)
			return new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNSLICEABLE);
		if (!LambdaParameterTypeCheck.collapsible(lines, FixerAst.maskAll(lines), params, LineLength.max()))
			return new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNCOLLAPSIBLE);
		// a group fix earlier in the pass may already have rewritten the whole list
		final var span = params.listSpan();
		if (emitted.equals(AstSpan.sliceVerbatim(lines, span.start(), span.end())))
			return new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_ALREADY_FIXED);
		// a comment the rewritten list does not carry follows it, so its text survives the dropped type
		final var fix = SpanRewrite.replacingKeepingComments(lines, span, emitted);
		return fix != null ? fix : new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNSLICEABLE);
	}
}