package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: unnecessary_braces_close_brace_after_text_block ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceAfterTextBlockSliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			s = """
} """; }
		System.out.println(s);
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_after_braced_do_while ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledAfterBracedDoWhileSliceViolation {
	void m(boolean b, int x) {
		if (b) {
			do { // violation: Remove the unnecessary braces from the single-line control flow body.
				--x;
			} while (x > 0); }
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_after_do_while ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledAfterDoWhileSliceViolation {
	void m(boolean b, int x) {
		if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
			do --x;
			while (x > 0); }
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_after_do_while_trailing_comment ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledAfterDoWhileTrailingCommentSliceViolation {
	void m(boolean b, int x) {
		if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
			do --x;
			while (x > 0); } // done
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_after_multiline_statement ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledAfterMultilineStatementSliceViolation {
	void m(boolean b, int x) {
		if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
			x = x
					- 1; }
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_after_tier3_braced_do_while ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledAfterTier3BracedDoWhileSliceViolation {
	void m(boolean b, int x) {
		if (b) {
			do { // violation: Remove the unnecessary braces from the single-line control flow body.
				x = Math.max(x - 1, 0);
			} while (x > 0); }
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_cuddled_on_body_line_behind_comment ===
// skip-reason: cannot reshape the body: the block does not end where the body does
class InputControlFlowBracesUnnecessaryBracesCloseBraceCuddledOnBodyLineBehindCommentSliceViolation {
	void m(boolean b, int x) {
		if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
			// c
			x = 1; }
		System.out.println(x);
	}
}
// === end ===

// === case: unnecessary_braces_close_brace_in_block_comment ===
class InputControlFlowBracesUnnecessaryBracesCloseBraceInBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* note
		} */ }
	}
}
// === end ===

// === case: unnecessary_braces_comment_after_empty_loop ===
class InputControlFlowBracesUnnecessaryBracesCommentAfterEmptyLoopSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			while (next(x));
		/* d */ }
	}
}
// === end ===

// === case: unnecessary_braces_comment_before_close_brace ===
class InputControlFlowBracesUnnecessaryBracesCommentBeforeCloseBraceSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		/* trailing note */ }
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_comment ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfCommentSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* a */ // violation: Remove the unnecessary braces from the single-line control flow body.
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_comment_non_empty_body ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfCommentNonEmptyBodySliceViolation {
	void m(boolean c, int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* a */ // violation: Remove the unnecessary braces from the single-line control flow body.
			if (c) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_comment_spans_lines ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfCommentSpansLinesSliceViolation {
	void behindDirective(boolean c, int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* NOSONAR */ /* a // violation: Remove the unnecessary braces from the single-line control flow body.
				b */ if (c) { --x; }
		}
	}

	void m(boolean c, int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* a // violation: Remove the unnecessary braces from the single-line control flow body.
				b */ if (c) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_directive ===
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfDirectiveSliceViolation {
	void aheadOfBrace(int x) {
		if (x > 5) {
			--x;
			++x;
		} else /* NOSONAR */ { // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}

	void blockComment(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* NOSONAR */ // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}

	void bothSides(int x) {
		if (x > 5) {
			--x;
			++x;
		} else /* why */ { // NOSONAR // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}

	void lineComment(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { // NOSONAR // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}

	void regionMarker(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { // region tuning // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}

	void secondOfTwo(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { /* why */ /* NOSONAR */ // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_directive_after_if ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfDirectiveAfterIfSliceViolation {
	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; } // NOSONAR
		}
	}
}
// === end ===

// === case: unnecessary_braces_cuddled_else_sole_if_directive_ahead_of_if ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesCuddledElseSoleIfDirectiveAheadOfIfSliceViolation {
	void m(int x) {
		if (x > 5) {
			--x;
			++x;
		} else { // violation: Remove the unnecessary braces from the single-line control flow body.
			/* NOSONAR */ if (check(x)) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_do_while ===
class InputControlFlowBracesUnnecessaryBracesDoWhileSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: unnecessary_braces_else ===
class InputControlFlowBracesUnnecessaryBracesElseSliceViolation {
	void m(int x) {
		if (x > 0)
			++x;
		else { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_boundary_no_dangling_if ===
class InputControlFlowBracesUnnecessaryBracesElseRebindBoundaryNoDanglingIfSliceViolation {
	void m(boolean a) {
		if (a) { // violation: Remove the unnecessary braces from the single-line control flow body.
			x();
		}
		else
			y();
	}

	void x() {
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_boundary_no_enclosing_else ===
class InputControlFlowBracesUnnecessaryBracesElseRebindBoundaryNoEnclosingElseSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a) {
		if (a) { // violation: Remove the unnecessary braces from the single-line control flow body.
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_dangling_if ===
class InputControlFlowBracesUnnecessaryBracesElseRebindDanglingIfSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a) {
		if (a) {
			if (x > 0 && advance());
		}
		else
			y();
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_else_if_chain ===
class InputControlFlowBracesUnnecessaryBracesElseRebindElseIfChainSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a, boolean c) {
		if (a) {
			if (x > 0 && advance());
		}
		else if (c)
			y();
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_labeled_statement ===
class InputControlFlowBracesUnnecessaryBracesElseRebindLabeledStatementSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a) {
		if (a) {
			skip: if (x > 0 && advance());
		}
		else
			y();
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_one_liner_inner_if ===
class InputControlFlowBracesUnnecessaryBracesElseRebindOneLinerInnerIfSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			if (b) x(); // violation: Control flow body must be on its own line.
		}
		else
			y();
	}

	void x() {
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_rebind_through_while ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseRebindThroughWhileSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x, boolean a, boolean c) {
		if (a) // violation: Multi-line control flow body must have braces.
			while (c) {
				if (x > 0 && advance());
			}
		else
			y();
	}

	void y() {
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_comment ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfCommentSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5)
			--x;
		else { /* a */ // violation: Remove the unnecessary braces from the single-line control flow body.
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_comment_on_else_and_brace ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfCommentOnElseAndBraceSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5)
			--x;
		else // why // violation: Remove the unnecessary braces from the single-line control flow body.
		{ // a
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_comment_own_line_brace ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfCommentOwnLineBraceSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5)
			--x;
		else // violation: Remove the unnecessary braces from the single-line control flow body.
		{ /* a */
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_comment_spans_lines ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfCommentSpansLinesSliceViolation {
	void m(boolean c, int x) {
		if (x > 5)
			--x;
		else { /* a // violation: Remove the unnecessary braces from the single-line control flow body.
				b */ if (c) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_directive ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfDirectiveSliceViolation {
	void m(int x) {
		if (x > 5)
			--x;
		else { // NOSONAR // violation: Remove the unnecessary braces from the single-line control flow body.
			if (check(x)) { --x; }
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_line_comment ===
// multi-fix-expected
class InputControlFlowBracesUnnecessaryBracesElseSoleIfLineCommentSliceViolation {
	boolean advance() {
		return true;
	}

	void m(int x) {
		if (x > 5)
			--x;
		else { // a // violation: Remove the unnecessary braces from the single-line control flow body.
			if (x > 0 && advance());
		}
	}
}
// === end ===

// === case: unnecessary_braces_else_sole_if_one_liner_keeps_braces ===
class InputControlFlowBracesUnnecessaryBracesElseSoleIfOneLinerKeepsBracesSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else { // violation: Remove the unnecessary braces from the single-line control flow body.
			if (b) System.out.println(b); // violation: Control flow body must be on its own line.
		}
	}
}
// === end ===

// === case: unnecessary_braces_final_prefixed_identifier_body ===
class InputControlFlowBracesUnnecessaryBracesFinalPrefixedIdentifierBodySliceViolation {
	void m(int x) {
		var finalCount = 1;
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			finalCount = 2;
		}
		System.out.println(finalCount);
	}
}
// === end ===

// === case: unnecessary_braces_for_loops ===
// imports: java.util.List
class InputControlFlowBracesUnnecessaryBracesForLoopsSliceViolation {
	void m(int x) {
		for (int i = 0; i < x; ++i) { // violation: Remove the unnecessary braces from the single-line control flow body.
			System.out.println(i);
		}

		final var list = List.of("a", "b");
		for (var item : list) { // violation: Remove the unnecessary braces from the single-line control flow body.
			System.out.println(item);
		}
	}
}
// === end ===

// === case: unnecessary_braces_if ===
class InputControlFlowBracesUnnecessaryBracesIfSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			System.out.println("positive");
		}
	}
}
// === end ===

// === case: unnecessary_braces_if_cuddled_else ===
class InputControlFlowBracesUnnecessaryBracesIfCuddledElseSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} else {
			++x;
			System.out.println(x);
		}
	}
}
// === end ===

// === case: unnecessary_braces_if_else_pair ===
class InputControlFlowBracesUnnecessaryBracesIfElsePairSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			System.out.println("positive");
		}
		else { // violation: Remove the unnecessary braces from the single-line control flow body.
			System.out.println("negative");
		}
	}
}
// === end ===

// === case: unnecessary_braces_statement_kinds ===
class InputControlFlowBracesUnnecessaryBracesStatementKindsSliceViolation {
	void asserts(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			assert x > 0;
		}
	}

	void labelledJumps(int x) {
		outer:
		for (var i = 0; i < x; ++i) {
			while (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
				break outer;
			}
		}
		inner:
		for (var i = 0; i < x; ++i) {
			while (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
				continue inner;
			}
		}
	}

	void loops(int x) {
		for (var i = 0; i < x; ++i) {
			if (i > 5) { // violation: Remove the unnecessary braces from the single-line control flow body.
				break;
			}
		}
		for (var i = 0; i < x; ++i) {
			if (i > 5) { // violation: Remove the unnecessary braces from the single-line control flow body.
				continue;
			}
		}
	}

	void returnsAndThrows(int x) {
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			return;
		}
		if (x < -1) { // violation: Remove the unnecessary braces from the single-line control flow body.
			throw new IllegalStateException();
		}
	}
}
// === end ===

// === case: unnecessary_braces_var_prefixed_identifier_body ===
class InputControlFlowBracesUnnecessaryBracesVarPrefixedIdentifierBodySliceViolation {
	void m(int x) {
		var varCount = 1;
		if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			varCount = 2;
		}
		System.out.println(varCount);
	}
}
// === end ===

// === case: unnecessary_braces_while ===
class InputControlFlowBracesUnnecessaryBracesWhileSliceViolation {
	void m(int x) {
		while (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_block_comment_on_brace ===
class InputControlFlowBracesUnnecessaryBracesWithBlockCommentOnBraceSliceViolation {
	void m(int x) {
		if (x > 0) { /* guard */ // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_comment_on_brace ===
class InputControlFlowBracesUnnecessaryBracesWithCommentOnBraceSliceViolation {
	void m(int x) {
		if (x > 0) { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_comment_on_brace_after_block_comment ===
class InputControlFlowBracesUnnecessaryBracesWithCommentOnBraceAfterBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* note */ { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_comment_on_brace_and_char_literal ===
class InputControlFlowBracesUnnecessaryBracesWithCommentOnBraceAndCharLiteralSliceViolation {
	void m(char ch, int x) {
		if (ch == '"') { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_comment_on_brace_and_string_literal ===
class InputControlFlowBracesUnnecessaryBracesWithCommentOnBraceAndStringLiteralSliceViolation {
	void m(String s, int x) {
		if (s.equals("//")) { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: unnecessary_braces_with_comment_on_brace_sole_if_one_liner_keeps_braces ===
class InputControlFlowBracesUnnecessaryBracesWithCommentOnBraceSoleIfOneLinerKeepsBracesSliceViolation {
	void m(int x, int y) {
		if (x > 0) { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			if (y > 0) --x; // violation: Control flow body must be on its own line.
		}
	}
}
// === end ===

// === case: unnecessary_braces_yield_body ===
class InputControlFlowBracesUnnecessaryBracesYieldBodySliceViolation {
	void m(int k, int a, int b, boolean c) {
		final var v = switch (k) {
			default -> {
				if (c) { // violation: Remove the unnecessary braces from the single-line control flow body.
					yield a;
				}
				yield b;
			}
		};
		System.out.println(v);
	}
}
// === end ===