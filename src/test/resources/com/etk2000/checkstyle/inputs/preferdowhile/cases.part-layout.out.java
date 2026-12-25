package com.etk2000.checkstyle.inputs.preferdowhile;

// === case: assignment_in_condition ===
class InputPreferDoWhileAssignmentInConditionSliceViolation {
	void m(int n, int i) {
		do ++i;
		while ((n = next()) != -1);
	}

	int next() {
		return 1;
	}
}
// === end ===

// === case: blank_line_between ===
class InputPreferDoWhileBlankLineBetweenSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
	}
}
// === end ===

// === case: block_comment_in_condition ===
class InputPreferDoWhileBlockCommentInConditionSliceViolation {
	void m(int i) {
		do ++i;
		while (i /* counts up */ < 10);
	}
}
// === end ===

// === case: block_comment_opened_after_loop ===
class InputPreferDoWhileBlockCommentOpenedAfterLoopSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10); /* open
			close */
	}
}
// === end ===

// === case: block_comment_opened_after_loop_comment_moved_above ===
class InputPreferDoWhileBlockCommentOpenedAfterLoopCommentMovedAboveSliceViolation {
	void m(int i) {
		// advance
		do ++i;
		while (i < 10); /* open
			close */
	}
}
// === end ===

// === case: block_comment_spanning_lines_before_while ===
class InputPreferDoWhileBlockCommentSpanningLinesBeforeWhileSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10); // advance // until done
	}
}
// === end ===

// === case: comment_before_body_terminator ===
class InputPreferDoWhileCommentBeforeBodyTerminatorSliceViolation {
	void m(int i) {
		do ++i /* kept */;
		while (i < 10); // moved
	}
}
// === end ===

// === case: comment_lookalike_in_literal ===
class InputPreferDoWhileCommentLookalikeInLiteralSliceViolation {
	void m(String s, int i) {
		do s = "// not a comment";
		while (i < 10);
	}
}
// === end ===

// === case: comment_on_pre_line ===
class InputPreferDoWhileCommentOnPreLineSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10); // comment
	}
}
// === end ===

// === case: condition_with_nested_parens ===
class InputPreferDoWhileConditionWithNestedParensSliceViolation {
	boolean check(int i) {
		return true;
	}

	void m(int i) {
		do ++i;
		while ((i < 10) && check(i));
	}
}
// === end ===

// === case: directive_comment_on_while_line_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDoWhileDirectiveCommentOnWhileLineSkippedSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) // NOSONAR
			++i;
	}
}
// === end ===

// === case: infinite_condition ===
class InputPreferDoWhileInfiniteConditionSliceViolation {
	void m(int i) {
		do ++i;
		while (true);
	}
}
// === end ===

// === case: multiline_body_after_block_comment_end ===
class InputPreferDoWhileMultilineBodyAfterBlockCommentEndSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// keep inserting
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_after_block_comment_end_line_comment_lookalike ===
class InputPreferDoWhileMultilineBodyAfterBlockCommentEndLineCommentLookalikeSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// keep // inserting
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_after_block_comment_on_its_line ===
class InputPreferDoWhileMultilineBodyAfterBlockCommentOnItsLineSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// keep
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_block_comment_opened_after_loop ===
class InputPreferDoWhileMultilineBodyBlockCommentOpenedAfterLoopSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// first
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10); /* open
		close */
	}
}
// === end ===

// === case: multiline_body_block_comment_spanning_lines_before_while ===
class InputPreferDoWhileMultilineBodyBlockCommentSpanningLinesBeforeWhileSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// advance // until done
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_braced_loop ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyBracedLoopSliceViolation {
	void m(List<Thread> tasks, int limit) {
		do {
			tasks.add(new Thread() {
				@Override
				public void run() {
					process();
				}
			});
		} while (tasks.size() < limit);
	}
}
// === end ===

// === case: multiline_body_braced_loop_comment_inside_braces ===
class InputPreferDoWhileMultilineBodyBracedLoopCommentInsideBracesSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// keep inserting
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_braced_loop_comments_after_statement ===
class InputPreferDoWhileMultilineBodyBracedLoopCommentsAfterStatementSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		// inserted done
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_braced_loop_directive_after_last_line ===
class InputPreferDoWhileMultilineBodyBracedLoopDirectiveAfterLastLineSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		do {
			sb.insert(
					0,
					text
			); // NOSONAR
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_braced_loop_directive_block_comment_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDoWhileMultilineBodyBracedLoopDirectiveBlockCommentSkippedSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) {
			sb.insert(
					0,
					text
			); /* NOSONAR
			*/
		}
	}
}
// === end ===

// === case: multiline_body_braced_loop_while_line_over_limit ===
class InputPreferDoWhileMultilineBodyBracedLoopWhileLineOverLimitSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, StringBuilder sb, String text) {
		do {
			sb.insert(
					0,
					text
			);
		} while (i < firstLimitValue && i < secondLimitValue && i < fourthLimitValue && i < margin && i < firstLimitValue + 1);
	}
}
// === end ===

// === case: multiline_body_case_label_comment_moved_above ===
class InputPreferDoWhileMultilineBodyCaseLabelCommentMovedAboveSliceViolation {
	void m(int x, StringBuilder sb, String text, int i) {
		switch (x) {
			case 1:
				System.out.println(i);
				// falls through
			case 2:
				// first
				do {
					sb.insert(
							0,
							text
					);
				} while (i < 10);
				break;

			default:
				System.out.println(i);
		}
	}
}
// === end ===

// === case: multiline_body_line_comment_before_terminator ===
class InputPreferDoWhileMultilineBodyLineCommentBeforeTerminatorSliceViolation {
	void m(int i) {
		do {
			++i // why
			;
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_over_indented_block_comment ===
class InputPreferDoWhileMultilineBodyOverIndentedBlockCommentSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		do {
			sb.insert(
					/*
					 * position
					 */
					0,
					text
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_body_text_block_opened_on_later_line ===
class InputPreferDoWhileMultilineBodyTextBlockOpenedOnLaterLineSliceViolation {
	void m(StringBuilder sb, int i) {
		do {
			sb.append(
					"""
				line
				"""
			);
		} while (i < 10);
	}
}
// === end ===

// === case: multiline_condition_after_op ===
class InputPreferDoWhileMultilineConditionAfterOpSliceViolation {
	void m(int i, int j) {
		do ++i;
		while (i < 10 && j > 0);
	}
}
// === end ===

// === case: multiline_condition_before_op ===
class InputPreferDoWhileMultilineConditionBeforeOpSliceViolation {
	void m(int i, int j) {
		do ++i;
		while (i < 10 && j > 0);
	}
}
// === end ===

// === case: multiline_condition_comment_skipped ===
// skip-reason: cannot convert to do-while: a text block or comment inside the loop condition cannot survive the collapse
class InputPreferDoWhileMultilineConditionCommentSkippedSliceViolation {
	void m(int i, int j) {
		++i;
		while (i < 10
				// both bounds matter
				&& j > 0)
			++i;
	}
}
// === end ===

// === case: pre_statement_deeper_mixed_indent ===
class InputPreferDoWhilePreStatementDeeperMixedIndentSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
	}
}
// === end ===

// === case: pre_statement_shallower_indent ===
class InputPreferDoWhilePreStatementShallowerIndentSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
	}
}
// === end ===

// === case: string_literal_lookalikes ===
class InputPreferDoWhileStringLiteralLookalikesSliceViolation {
	void m(String s, int i) {
		do s = "while (x) /* still a string */";
		while (i < 10);
	}
}
// === end ===

// === case: trailing_comment_after_body ===
class InputPreferDoWhileTrailingCommentAfterBodySliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10); // comment
	}
}
// === end ===

// === case: while_line_has_trailing_comment ===
class InputPreferDoWhileWhileLineHasTrailingCommentSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10); // loop
	}
}
// === end ===