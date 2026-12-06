package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.PreferBulkOperationCheck;
import com.etk2000.checkstyle.PreferBulkOperationCheck.BulkOp;

import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Fixer for {@code PreferBulkOperationCheck}. Reuses the check's
 * {@link PreferBulkOperationCheck#classifyAt AST classifier} to read the flagged one-at-a-time loop
 * or {@code forEach} call, then rewrites the reported span into the bulk operation.
 */
class PreferBulkOperationFixer implements CheckstyleFixer {
	@CheckReturnValue
	@Nonnull
	private static String buildCall(@Nonnull BulkOp op) {
		return switch (op.kind()) {
			case ADD_ALL -> op.first() + ".addAll(" + op.second() + ")";
			case ARRAY_COPY -> "System.arraycopy(" + op.first() + ", 0, " + op.second() + ", 0, " + op.first() + ".length)";
			case COLLECTIONS_ADD_ALL -> "Collections.addAll(" + op.first() + ", " + op.second() + ")";
			case FILL -> "Arrays.fill(" + op.first() + ", " + op.second() + ")";
			case PUT_ALL -> op.first() + ".putAll(" + op.second() + ")";
		};
	}

	@CheckReturnValue
	@Nonnull
	private static Set<String> requiredImports(@Nonnull BulkOp op) {
		return switch (op.kind()) {
			case COLLECTIONS_ADD_ALL -> Set.of("java.util.Collections");
			case FILL -> Set.of("java.util.Arrays");
			default -> Set.of();
		};
	}

	/**
	 * Where the replaced region ends: past every empty statement following the loop, so that the
	 * terminator this fixer writes is the only one left. The loop's own span already carries the
	 * terminator of a braceless body, and a stray {@code ;} after it is a separate statement that
	 * would otherwise survive beside the emitted one. Only the span's last line is read, so a
	 * {@code ;} written on a line of its own is left where the author put it, and the scan stops at
	 * the first character that is neither whitespace nor {@code ;}, so a comment standing between
	 * the loop and a {@code ;} keeps that {@code ;} where it is.
	 */
	@CheckReturnValue
	private static int statementEnd(@Nonnull List<String> lines, @Nonnull BulkOp op) {
		if (!op.statementForm())
			return op.endIndex();

		final var line = lines.get(op.endLine());
		var end = op.endIndex();
		var scan = end;
		while (scan < line.length() && (Character.isWhitespace(line.charAt(scan)) || line.charAt(scan) == ';')) {
			if (line.charAt(scan) == ';')
				end = scan + 1;
			++scan;
		}

		return end;
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var op = FixerAst.locate(
				lines,
				lineIndex,
				charColumn,
				(root, line, column) -> PreferBulkOperationCheck.classifyAt(root, lines, line, column, FixContext.getFilePath())
		);
		if (op == null)
			return FixerAst.noTarget(lines, lineIndex, charColumn);

		final var start = new TextPos(op.startLine(), op.startIndex());
		final var span = new TextSpan(start, new TextPos(op.endLine(), statementEnd(lines, op)));
		final var emitted = buildCall(op) + (op.statementForm() ? ";" : "");
		final var fix = SpanRewrite.replacingKeepingComments(lines, span, emitted);
		if (fix == null) {
			return new SkipResult(SpanRewrite.mergesAnUnmergeableComment(lines, span, emitted)
					? SkipMessages.PREFER_BULK_SKIP_UNMERGEABLE_COMMENT
					: SkipMessages.PREFER_BULK_SKIP_COMMENT
			);
		}
		if (SpanRewrite.lengthensPastBudget(lines, span, fix))
			return new SkipResult(SkipMessages.PREFER_BULK_SKIP_LINE_BUDGET);

		final var imports = requiredImports(op);
		return imports.isEmpty()
				? fix
				: new FixResult(fix.startLine(), fix.endLine(), fix.replacement(), imports);
	}
}