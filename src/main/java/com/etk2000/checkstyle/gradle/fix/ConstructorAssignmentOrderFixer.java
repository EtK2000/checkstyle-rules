package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck;
import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck.Assignment;
import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck.BodyClassification;
import com.etk2000.checkstyle.ConstructorAssignmentOrderCheck.LocalVar;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Fixer for {@code ConstructorAssignmentOrderCheck}. Reuses the check's
 * {@link ConstructorAssignmentOrderCheck#classify AST classifier} to read the constructor/
 * initializer body's {@code this.xxx = ...} assignments and local-variable declarations, then
 * reorders them by group (simple, multi-line, variable-dependent), sub-group (variable
 * declaration order), and field name, honoring field-to-field dependencies. Each local variable
 * is emitted just before the first assignment that references it; an unreferenced one is moved to
 * the tail.
 */
class ConstructorAssignmentOrderFixer implements CheckstyleFixer {
	private record ClassifiedBody(@Nonnull DetailAST body, @Nonnull BodyClassification classification) {}

	private static void addCoverage(@Nonnull int[] cover, int regionStart, int start, int end) {
		for (var i = start; i <= end; ++i)
			++cover[i - regionStart];
	}

	/**
	 * Whether an assignment reads a field that a later one writes. The dependency sort hoists that
	 * write above the read, which then sees the written value instead of the one it read before.
	 */
	@CheckReturnValue
	private static boolean readsALaterWrite(@Nonnull List<Assignment> assignments) {
		for (var read : assignments) {
			for (var write : assignments) {
				if (write.startLine() > read.startLine() && read.fieldRefs().contains(write.fieldName()))
					return true;
			}
		}
		return false;
	}

	@Nonnull
	private static List<String> rebuild(
			@Nonnull List<String> lines,
			@Nonnull List<Assignment> ordered,
			@Nonnull List<LocalVar> regionVars
	) {
		// declaration order is a valid topological order (a var reads only earlier-declared vars),
		// so emitting each var at its slot, scanned in declaration order, always places a var after
		// the vars it depends on
		final var slot = ConstructorAssignmentOrderCheck.emissionSlots(ordered, regionVars);
		final var replacement = new ArrayList<String>();
		final var placed = new boolean[regionVars.size()];
		var prevGroup = -1;
		var prevSubGroup = -1;
		for (var a = 0; a < ordered.size(); ++a) {
			final var entry = ordered.get(a);
			if (!replacement.isEmpty()
					&& (entry.group() != prevGroup
					|| (entry.group() == ConstructorAssignmentOrderCheck.GROUP_VAR
							&& entry.subGroup() != prevSubGroup)))
				replacement.add("");

			for (var i = 0; i < regionVars.size(); ++i) {
				if (slot[i] == a) {
					placed[i] = true;
					final var lv = regionVars.get(i);
					replacement.addAll(lines.subList(lv.startLine(), lv.endLine() + 1));
				}
			}

			replacement.addAll(lines.subList(entry.startLine(), entry.endLine() + 1));
			prevGroup = entry.group();
			prevSubGroup = entry.subGroup();
		}

		for (var i = 0; i < regionVars.size(); ++i) {
			if (!placed[i]) {
				final var lv = regionVars.get(i);
				replacement.addAll(lines.subList(lv.startLine(), lv.endLine() + 1));
			}
		}
		return replacement;
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var classified = FixerAst.locate(
				lines,
				lineIndex,
				charColumn,
				(root, line, column) -> {
					final var found = ConstructorAssignmentOrderCheck.bodyAt(root, line, column);
					return found == null
							? null
							: new ClassifiedBody(found, ConstructorAssignmentOrderCheck.classify(found));
				}
		);
		if (classified == null)
			return FixerAst.noTarget(lines, lineIndex, charColumn);

		final var body = classified.body();
		final var classification = classified.classification();
		final var assignments = classification.assignments();
		if (assignments.size() < 2)
			return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_TOO_FEW);

		// a field assigned more than once cannot be sorted by field name without changing which
		// value a later read of that field sees, so refuse
		final var seenFields = new HashSet<String>();
		for (var a : assignments) {
			if (!seenFields.add(a.fieldName()))
				return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_DUPLICATE_FIELD);
		}

		final var bodyStartLine = body.getLineNo() - 1;
		final var region = ConstructorAssignmentOrderCheck.region(classification, lines, bodyStartLine);
		final var regionEnd = region.end();
		final var regionStart = region.start();
		// whole-line replacement would carry the body's own `{` or `}` along with the assignment
		if (regionStart <= bodyStartLine || regionEnd >= body.getLastChild().getLineNo() - 1)
			return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_SHARED_LINE);

		final var regionVars = region.vars();

		// every region line must belong to exactly one assignment or region-local var decl, or be
		// blank. A line shared by two of them (or by one of them and another statement) can't be
		// reordered by whole-line replacement without duplicating or dropping content; a stray
		// comment or statement on its own line can't be reordered without losing it or changing
		// execution order. Refuse in every such case.
		final var cover = new int[regionEnd - regionStart + 1];
		for (var a : assignments)
			addCoverage(cover, regionStart, a.startLine(), a.endLine());
		for (var lv : regionVars)
			addCoverage(cover, regionStart, lv.startLine(), lv.endLine());
		for (var i = regionStart; i <= regionEnd; ++i) {
			final var covered = cover[i - regionStart];
			final var isStatement = classification.statementLines().contains(i);
			if (covered == 0) {
				if (lines.get(i).isBlank())
					continue;
				return new SkipResult(isStatement
						? SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_STATEMENT
						: SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_COMMENT
				);
			}
			if (covered >= 2 || isStatement)
				return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_SHARED_LINE);
		}

		final var ordered = ConstructorAssignmentOrderCheck.orderByDependency(assignments);
		if (ordered == null)
			return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_CYCLE);
		if (readsALaterWrite(assignments))
			return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_READ_BEFORE_WRITE);

		// A var no assignment reads is emitted after every assignment, which moves its
		// initializer's side effects (a lock acquisition, a timestamp, a log call) past
		// the field writes. The output still compiles, so only runtime ordering changes.
		final var slots = ConstructorAssignmentOrderCheck.emissionSlots(ordered, regionVars);
		for (var i = 0; i < regionVars.size(); ++i) {
			if (slots[i] != Integer.MAX_VALUE)
				continue;
			final var assign = regionVars.get(i).ast().findFirstToken(TokenTypes.ASSIGN);
			final var initializer = assign == null ? null : assign.getFirstChild();
			if (initializer != null && !AstQuery.isSideEffectFree(initializer))
				return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_VAR_SIDE_EFFECT);
		}

		// a var is emitted just ahead of the assignment at its slot, or after them all, so it reads
		// a field the way it did only while it stays on the same side of that field's write
		for (var i = 0; i < regionVars.size(); ++i) {
			final var lv = regionVars.get(i);
			for (var w = 0; w < ordered.size(); ++w) {
				final var write = ordered.get(w);
				if (lv.fieldRefs().contains(write.fieldName())
						&& (lv.startLine() < write.startLine()) != (slots[i] <= w))
					return new SkipResult(SkipMessages.CONSTRUCTOR_ASSIGN_SKIP_VAR_READS_FIELD);
			}
		}

		return new FixResult(regionStart, regionEnd, rebuild(lines, ordered, regionVars));
	}
}