package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: braced_body_comment_before_close_brace_variants ===
class InputControlFlowBracesBracedBodyCommentBeforeCloseBraceVariantsSliceViolation {
	void m(int x, int y) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x = x + y;
		/* d */ } while (x < 100);
		do { // g // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		/* d */ } while (x > 0);
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		/* d */ } /* e */ while (x > 0);
		--x; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		/* d */ } while (x > 0);
	}
}
// === end ===

// === case: braced_body_comment_spanning_to_close_brace ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBracedBodyCommentSpanningToCloseBraceSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* a
				b */ }
		while (x > 0);
	}
}
// === end ===

// === case: braced_body_comment_spanning_to_close_brace_and_while ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesBracedBodyCommentSpanningToCloseBraceAndWhileSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; /* a
				b */ } while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_block_comment_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterBlockCommentSplitsLineSliceViolation {
	void m(int x) {
		/* first */ do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_case_arrow_brace_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterCaseArrowBraceSplitsLineSliceViolation {
	void m(int x, int k) {
		switch (k) {
			case 1 -> { do { // violation: Remove the unnecessary braces from the single-line control flow body.
				--x;
			} while (x > 0); }
			default -> --x;
		}
	}
}
// === end ===

// === case: braced_body_do_after_case_colon_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterCaseColonSplitsLineSliceViolation {
	void m(int x, int k) {
		switch (k) {
			case 1: do { // violation: Remove the unnecessary braces from the single-line control flow body.
				--x;
			} while (x > 0);
			case 2:
				--x;
		}
	}
}
// === end ===

// === case: braced_body_do_after_if_open_brace_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterIfOpenBraceSplitsLineSliceViolation {
	void m(int x, boolean b) {
		if (b) { do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
		}
	}
}
// === end ===

// === case: braced_body_do_after_lambda_open_brace_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterLambdaOpenBraceSplitsLineSliceViolation {
	void m(int[] x) {
		final Runnable r = () -> { do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x[0];
		} while (x[0] > 0); };
	}
}
// === end ===

// === case: braced_body_do_after_multiline_statement_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterMultilineStatementSplitsLineSliceViolation {
	void m(int x) {
		x = 1 > 0
				? x : 1; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_statement_and_comment_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterStatementAndCommentSplitsLineSliceViolation {
	void m(int x) {
		--x; /* then */ do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_statement_comment_on_do_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterStatementCommentOnDoSplitsLineSliceViolation {
	void m(int x) {
		--x; do { /* loop */ // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_statement_tier3_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterStatementTier3SplitsLineSliceViolation {
	void m(int x, StringBuilder sb) {
		--x; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			sb.append(x).append(x);
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_statement_trailing_comment_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterStatementTrailingCommentSplitsLineSliceViolation {
	void m(int x) {
		--x; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0); // done
	}
}
// === end ===

// === case: braced_body_do_after_text_block_close_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterTextBlockCloseSplitsLineSliceViolation {
	void m(int x) {
		final var s = """
				ab
				"""; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x += s.length();
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_two_statements_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterTwoStatementsSplitsLineSliceViolation {
	void m(int x, int y) {
		--y; ++y; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_as_if_body_splits_line ===
class InputControlFlowBracesBracedBodyDoAsIfBodySplitsLineSliceViolation {
	void m(int x, boolean b) {
		if (b) do { // violation: Control flow body must be on its own line. // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_with_two_labels_keeps_labels ===
class InputControlFlowBracesBracedBodyDoWithTwoLabelsKeepsLabelsSliceViolation {
	void m(int x) {
		a: b: do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_labeled_do_after_statement_splits_line ===
class InputControlFlowBracesBracedBodyLabeledDoAfterStatementSplitsLineSliceViolation {
	void m(int x) {
		--x; outer: do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_labeled_do_comment_before_do_splits_line ===
class InputControlFlowBracesBracedBodyLabeledDoCommentBeforeDoSplitsLineSliceViolation {
	void m(int x) {
		--x; outer: /* c */ do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_labeled_do_keeps_label ===
class InputControlFlowBracesBracedBodyLabeledDoKeepsLabelSliceViolation {
	void m(int x) {
		outer: do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_braced_complex_body ===
class InputControlFlowBracesConditionSpansLinesBracedComplexBodySliceViolation {
	void m(boolean a, int x, int y) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x = x + y;
		} while (a
				&& x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_braced_simple_body ===
class InputControlFlowBracesConditionSpansLinesBracedSimpleBodySliceViolation {
	void m(boolean a, int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (a
				&& x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_missing_braces ===
class InputControlFlowBracesConditionSpansLinesMissingBracesSliceViolation {
	void m(boolean a, int x) {
		do // violation: Multi-line control flow body must have braces.
			x = x
					+ 1;
		while (a
				&& x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_one_liner ===
class InputControlFlowBracesConditionSpansLinesOneLinerSliceViolation {
	void m(boolean a, int x, int y) {
		do x = x + y; // violation: Control flow body must be on its own line.
		while (a
				&& x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_own_line_brace ===
class InputControlFlowBracesConditionSpansLinesOwnLineBraceSliceViolation {
	void m(boolean a, int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
		while (a
				&& x > 0);
	}
}
// === end ===

// === case: condition_spans_lines_text_block ===
class InputControlFlowBracesConditionSpansLinesTextBlockSliceViolation {
	void m(boolean a, String s, int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (a
				&& s.equals("""
						text
						"""));
	}
}
// === end ===

// === case: condition_spans_lines_while_on_do_line ===
class InputControlFlowBracesConditionSpansLinesWhileOnDoLineSliceViolation {
	void m(boolean a, int x) {
		do --x; while (a // violation: Do-while 'while' clause must be on its own line.
				&& x > 0);
	}
}
// === end ===

// === case: do_while_tier2_assign_unary_minus_rhs ===
class InputControlFlowBracesDoWhileTier2AssignUnaryMinusRhsSliceViolation {
	void m(int x) {
		do x = -x; while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier2_while_same_line_list_add ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier2WhileSameLineListAddSliceViolation {
	void m() {
		final var list = List.of("a");
		do list.add("b"); while (list.size() < 10); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier2_while_same_line_simple ===
class InputControlFlowBracesDoWhileTier2WhileSameLineSimpleSliceViolation {
	void m(int x) {
		do --x; while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_as_tier2_complex_rhs ===
class InputControlFlowBracesDoWhileTier3AsTier2ComplexRhsSliceViolation {
	void m(int x, int y) {
		do x += 5 * y; // violation: Control flow body must be on its own line.
		while (x < 100);
	}
}
// === end ===

// === case: do_while_tier3_as_tier2_dotted_chain ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3AsTier2DottedChainSliceViolation {
	void m() {
		final var list = List.of("a");
		do list.subList(0, 1).clear(); // violation: Control flow body must be on its own line.
		while (!list.isEmpty());
	}
}
// === end ===

// === case: do_while_tier3_assign_chained_rhs ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3AssignChainedRhsSliceViolation {
	void m(int x) {
		final var list = List.of("a");
		do x = list.subList(0, 1).size(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_assign_new_rhs ===
class InputControlFlowBracesDoWhileTier3AssignNewRhsSliceViolation {
	void m(int x, Object o) {
		do o = new Object(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_assign ===
class InputControlFlowBracesDoWhileTier3OneLinerAssignSliceViolation {
	void m(int x, int y) {
		do x = x + y; while (x < 100); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_for ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedForSliceViolation {
	void m(int x) {
		do for (;;) { break; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if_block_comment_brace ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfBlockCommentBraceSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } /* } */ while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_if_while_on_next_line ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedIfWhileOnNextLineSliceViolation {
	void m(int x) {
		do if (x > 5) { --x; } // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_switch ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedSwitchSliceViolation {
	void m(int x) {
		do switch (x) { default -> --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_synchronized ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedSynchronizedSliceViolation {
	void m(int x) {
		final var lock = new Object();
		do synchronized (lock) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_try_with_resources ===
// imports: java.io.StringReader
class InputControlFlowBracesDoWhileTier3OneLinerBracedTryWithResourcesSliceViolation {
	void m(int x) {
		do try (var r = new StringReader("a")) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_braced_while ===
class InputControlFlowBracesDoWhileTier3OneLinerBracedWhileSliceViolation {
	void m(int x) {
		do while (x > 5) { --x; } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_dotted_chain ===
// imports: java.util.List
class InputControlFlowBracesDoWhileTier3OneLinerDottedChainSliceViolation {
	void m(int x) {
		final var list = List.of("a");
		do list.subList(0, 1).clear(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_one_liner_new ===
class InputControlFlowBracesDoWhileTier3OneLinerNewSliceViolation {
	void m(int x) {
		do new Object(); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: do_while_tier3_while_same_line_chained_call ===
class InputControlFlowBracesDoWhileTier3WhileSameLineChainedCallSliceViolation {
	void m(int x) {
		do // violation: Do-while 'while' clause must be on its own line.
			x = text().trim().length(); while (x > 0);
	}

	private String text() {
		return " a ";
	}
}
// === end ===

// === case: do_while_tier3_while_same_line_complex_rhs ===
class InputControlFlowBracesDoWhileTier3WhileSameLineComplexRhsSliceViolation {
	void m(int x, int y) {
		do // violation: Do-while 'while' clause must be on its own line.
			x = x + y; while (x < 100);
	}
}
// === end ===

// === case: on_do_line_after_statement_body_spans_lines ===
class InputControlFlowBracesOnDoLineAfterStatementBodySpansLinesSliceViolation {
	void m(int x) {
		--x; do x = x // violation: Multi-line control flow body must have braces.
				+ 1;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_after_statement_tier3_splits_line ===
class InputControlFlowBracesOnDoLineAfterStatementTier3SplitsLineSliceViolation {
	void m(int x, StringBuilder sb) {
		--x; do sb.append(x).append(x); // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_after_statement_tier3_while_same_line_splits_line ===
class InputControlFlowBracesOnDoLineAfterStatementTier3WhileSameLineSplitsLineSliceViolation {
	void m(int x, StringBuilder sb) {
		--x; do sb.append(x).append(x); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: on_do_line_after_statement_while_same_line_splits_line ===
class InputControlFlowBracesOnDoLineAfterStatementWhileSameLineSplitsLineSliceViolation {
	void m(int x) {
		--x; do --x; while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_block_comment_opens ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOnDoLineBlockCommentOpensSliceViolation {
	void m(int x) {
		do /* multi // violation: Do-while body must be on the 'do' line.
		   line */
			x = 5;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_braced_if_spans_lines ===
class InputControlFlowBracesOnDoLineBodyBracedIfSpansLinesSliceViolation {
	void m(int x) {
		do if (x > 5) { // violation: Multi-line control flow body must have braces.
			--x;
			use(x);
		}
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_braced_if_while_cuddled ===
class InputControlFlowBracesOnDoLineBodyBracedIfWhileCuddledSliceViolation {
	void m(int x) {
		do if (x > 5) { // violation: Multi-line control flow body must have braces.
			--x;
			use(x);
		} while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_call_ending_in_do_word ===
class InputControlFlowBracesOnDoLineBodyCallEndingInDoWordSliceViolation {
	void m(int x) {
		do undo(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}

	private void undo() { }
}
// === end ===

// === case: on_do_line_body_call_starting_with_do_word ===
class InputControlFlowBracesOnDoLineBodyCallStartingWithDoWordSliceViolation {
	private void doWork() { }

	void m(int x) {
		do doWork(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_body_call_supplementary_after_do_word ===
class InputControlFlowBracesOnDoLineBodyCallSupplementaryAfterDoWordSliceViolation {
	private void do𝐀() { }

	void m(int x) {
		do do𝐀(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_body_call_supplementary_before_do_word ===
class InputControlFlowBracesOnDoLineBodyCallSupplementaryBeforeDoWordSliceViolation {
	void m(int x) {
		do 𝐀do(); while (x > 0); // violation: Do-while 'while' clause must be on its own line.
	}

	private void 𝐀do() { }
}
// === end ===

// === case: on_do_line_body_lambda_spans_lines ===
class InputControlFlowBracesOnDoLineBodyLambdaSpansLinesSliceViolation {
	void m(int x) {
		do run(() -> { // violation: Multi-line control flow body must have braces.
			use(x);
			use(x);
		});
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_runs_onto_while_line ===
// imports: java.util.List
class InputControlFlowBracesOnDoLineBodyRunsOntoWhileLineSliceViolation {
	void m(List<Integer> list) {
		do list // violation: Multi-line control flow body must have braces.
				.add(1); while (list.size() < 10);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines ===
class InputControlFlowBracesOnDoLineBodySpansLinesSliceViolation {
	void m(int x) {
		do x = x // violation: Multi-line control flow body must have braces.
				+ 1;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_comment_before_while ===
class InputControlFlowBracesOnDoLineBodySpansLinesCommentBeforeWhileSliceViolation {
	void m(int x) {
		do x = x // violation: Multi-line control flow body must have braces.
				+ 1;
		// note
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_compound_assign ===
class InputControlFlowBracesOnDoLineBodySpansLinesCompoundAssignSliceViolation {
	void m(long accumulated, boolean flag) {
		do accumulated += // violation: Multi-line control flow body must have braces.
				3000000000L;
		while (flag);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_labeled ===
class InputControlFlowBracesOnDoLineBodySpansLinesLabeledSliceViolation {
	void m(int x) {
		outer: do x = x // violation: Multi-line control flow body must have braces.
				+ 1;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_semicolon_on_next_line ===
class InputControlFlowBracesOnDoLineBodySpansLinesSemicolonOnNextLineSliceViolation {
	void m(int x) {
		do --x // violation: Multi-line control flow body must have braces.
				;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_semicolon_on_while_line ===
class InputControlFlowBracesOnDoLineBodySpansLinesSemicolonOnWhileLineSliceViolation {
	void m(int x) {
		do --x // violation: Multi-line control flow body must have braces.
		; while (x < 3);
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_text_block ===
class InputControlFlowBracesOnDoLineBodySpansLinesTextBlockSliceViolation {
	void m(String s) {
		do s = s.isEmpty() // violation: Multi-line control flow body must have braces.
				? """
				abc

				def"""
				: s;
		while (s.isEmpty());
	}
}
// === end ===

// === case: on_do_line_body_spans_lines_trailing_comment ===
class InputControlFlowBracesOnDoLineBodySpansLinesTrailingCommentSliceViolation {
	void m(int x) {
		do x = x // note // violation: Multi-line control flow body must have braces.
				+ 1;
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_body_starting_with_while_word ===
class InputControlFlowBracesOnDoLineBodyStartingWithWhileWordSliceViolation {
	void m(int x) {
		var whileCount = 0;
		do whileCount = x + 1; // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_comment_line_before_while ===
class InputControlFlowBracesOnDoLineCommentLineBeforeWhileSliceViolation {
	void m(int x, int y) {
		do x = x + y; // violation: Control flow body must be on its own line.
		// keep going
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_false_while_in_body ===
class InputControlFlowBracesOnDoLineFalseWhileInBodySliceViolation {
	void m() {
		final int whileTimer = 5;
		var whileVar = 0;
		do ++whileVar; while (whileTimer > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_nested_do_while_terminator ===
class InputControlFlowBracesOnDoLineNestedDoWhileTerminatorSliceViolation {
	void m(int x) {
		do do { --x; ++x; } while (x > 5); while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: on_do_line_preceded_by_sibling_do_while ===
// skip-reason: cannot reshape the do-while: it shares its line with another do-while
class InputControlFlowBracesOnDoLinePrecededBySiblingDoWhileSliceViolation {
	void m(int x, int y) {
		do; while (x > 0); do --y; while (y > 0); // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_sibling_while_loop_after_terminator ===
class InputControlFlowBracesOnDoLineSiblingWhileLoopAfterTerminatorSliceViolation {
	void m(int x, int y) {
		do --x; while (x > 0); while (y > 0) { --y; } // violation: Do-while 'while' clause must be on its own line.
	}
}
// === end ===

// === case: on_do_line_while_deeper_indent ===
class InputControlFlowBracesOnDoLineWhileDeeperIndentSliceViolation {
	void m(int x, int y) {
		do x = x + y; // violation: Control flow body must be on its own line.
			while (x < 100);
	}
}
// === end ===

// === case: on_do_line_while_inside_comment_body ===
class InputControlFlowBracesOnDoLineWhileInsideCommentBodySliceViolation {
	void m(int x, int y) {
		do x = x + y; // ; while // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: on_do_line_while_inside_string_body ===
// imports: java.util.List
class InputControlFlowBracesOnDoLineWhileInsideStringBodySliceViolation {
	void m(List<String> list) {
		String s;
		do s = list.getFirst().replace("; while", ""); // violation: Control flow body must be on its own line.
		while (s != null);
	}
}
// === end ===

// === case: on_do_line_while_nested_in_braced_body ===
class InputControlFlowBracesOnDoLineWhileNestedInBracedBodySliceViolation {
	void m(int x, int d) {
		do if (d > 0) { --x; while (d > 0) { --d; } } while (x > 0); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: on_do_line_while_nested_in_condition_lambda ===
// imports: java.util.function.BooleanSupplier
class InputControlFlowBracesOnDoLineWhileNestedInConditionLambdaSliceViolation {
	private boolean a, c;

	private void b() { }

	void m() {
		do b(); while (test(() -> { if (a) { b(); } while (c) { b(); } return true; })); // violation: Do-while 'while' clause must be on its own line.
	}

	private boolean test(BooleanSupplier s) {
		return s.getAsBoolean();
	}
}
// === end ===

// === case: on_do_line_while_word_inside_body ===
class InputControlFlowBracesOnDoLineWhileWordInsideBodySliceViolation {
	void m(int x) {
		final var whileCount = 0;
		do x = whileCount + 1; // violation: Control flow body must be on its own line.
		while (x > 0);
	}
}
// === end ===

// === case: own_line_body_do_after_statement_splits_line ===
class InputControlFlowBracesOwnLineBodyDoAfterStatementSplitsLineSliceViolation {
	void m(int x) {
		--x; do // violation: Do-while body must be on the 'do' line.
			--x;
		while (x > 0);
	}
}
// === end ===

// === case: own_line_body_semicolon_on_while_line ===
class InputControlFlowBracesOwnLineBodySemicolonOnWhileLineSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			--x
		; while (x < 3);
	}
}
// === end ===

// === case: own_line_body_semicolon_on_while_line_block_comment_after ===
class InputControlFlowBracesOwnLineBodySemicolonOnWhileLineBlockCommentAfterSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			--x
		; /* note */ while (x < 3);
	}
}
// === end ===

// === case: own_line_body_semicolon_on_while_line_block_comment_before ===
class InputControlFlowBracesOwnLineBodySemicolonOnWhileLineBlockCommentBeforeSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			--x
		/* note */ ; while (x < 3);
	}
}
// === end ===

// === case: own_line_body_spans_lines_semicolon_on_while_line ===
class InputControlFlowBracesOwnLineBodySpansLinesSemicolonOnWhileLineSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			x
					-= 1
		; while (x < 3);
	}
}
// === end ===