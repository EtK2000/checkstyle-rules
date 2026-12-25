package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: else_body_labeled_if_not_merged ===
class InputControlFlowBracesElseBodyLabeledIfNotMergedSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: Multi-line control flow body must have braces.
			label: if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_after_braced_then ===
class InputControlFlowBracesElseIfSplitAfterBracedThenSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		}
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_basic ===
class InputControlFlowBracesElseIfSplitBasicSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_blank_line_between ===
class InputControlFlowBracesElseIfSplitBlankLineBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.

			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_char_slash ===
class InputControlFlowBracesElseIfSplitCharSlashSliceViolation {
	void m(boolean a, char c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (c == '/')
				System.out.println(c);
	}
}
// === end ===

// === case: else_if_split_comment_header_opens_block_comment ===
class InputControlFlowBracesElseIfSplitCommentHeaderOpensBlockCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) /* c
				d */
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_comment_header_opens_text_block ===
class InputControlFlowBracesElseIfSplitCommentHeaderOpensTextBlockSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) { final var s = """
					text
					""";
				System.out.println(s);
			}
	}
}
// === end ===

// === case: else_if_split_comment_on_else_and_before_if ===
class InputControlFlowBracesElseIfSplitCommentOnElseAndBeforeIfSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* b */ if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_cuddled_close_brace ===
class InputControlFlowBracesElseIfSplitCuddledCloseBraceSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_cuddled_comment_and_inner_header_comment ===
class InputControlFlowBracesElseIfSplitCuddledCommentAndInnerHeaderCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) { // c
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_cuddled_comment_header_opens_block_comment ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitCuddledCommentHeaderOpensBlockCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) /* c
				d */ {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_cuddled_directive ===
// skip-reason: cannot write 'else if': a tool directive after the 'else' would start acting on the 'if'
class InputControlFlowBracesElseIfSplitCuddledDirectiveSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // NOSONAR // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_cuddled_inner_empty_statement_comment_before_if ===
class InputControlFlowBracesElseIfSplitCuddledInnerEmptyStatementCommentBeforeIfSliceViolation {
	boolean advance() {
		return true;
	}

	void m(boolean a) {
		if (a) {
			System.out.println(a);
			System.out.println(a);
		} else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (advance());
	}
}
// === end ===

// === case: else_if_split_cuddled_multiline_comment_between ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitCuddledMultilineCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* a
			   b */
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_cuddled_own_line_comment_between ===
class InputControlFlowBracesElseIfSplitCuddledOwnLineCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			// note
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_cuddled_trailing_comment ===
class InputControlFlowBracesElseIfSplitCuddledTrailingCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_directive_before_if ===
class InputControlFlowBracesElseIfSplitDirectiveBeforeIfSliceViolation {
	private boolean advance() {
		return true;
	}

	void cuddledHeaderSpansLines(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* NOSONAR */ if (b
					&& a)
				System.out.println(b);
	}

	void headerComment(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* NOSONAR */ if (b) // why
				System.out.println(b);
	}

	void headerSpansLines(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* NOSONAR */ if (b
					&& a)
				System.out.println(b);
	}

	void inCommentSpanningLines(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* why
			NOSONAR */ if (b)
				System.out.println(b);
	}

	void innerEmptyStatement(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* NOSONAR */ if (b) {
				while (advance())
					; // drain
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_inline_block_comment_before_if ===
class InputControlFlowBracesElseIfSplitInlineBlockCommentBeforeIfSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_inner_allman ===
class InputControlFlowBracesElseIfSplitInnerAllmanSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
			{
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_inner_body_comment_below ===
class InputControlFlowBracesElseIfSplitInnerBodyCommentBelowSliceViolation {
	void behindOpenComment(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b); /* a

b */
				// below
		System.out.println("after");
	}

	void directive(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
				// moved
				// NOSONAR
				// left
		System.out.println("after");
	}
}
// === end ===

// === case: else_if_split_inner_braced ===
class InputControlFlowBracesElseIfSplitInnerBracedSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_inner_close_brace_comment ===
class InputControlFlowBracesElseIfSplitInnerCloseBraceCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
				System.out.println(b);
			/* done */ }
		System.out.println("after");
	}
}
// === end ===

// === case: else_if_split_inner_close_brace_comment_in_loop ===
class InputControlFlowBracesElseIfSplitInnerCloseBraceCommentInLoopSliceViolation {
	void m(boolean a, int[] values) {
		for (var value : values) // violation: Multi-line control flow body must have braces.
			if (a)
				System.out.println(a);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (value > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
					System.out.println(value);
				/* done */ }
	}
}
// === end ===

// === case: else_if_split_inner_close_brace_comment_then_else ===
class InputControlFlowBracesElseIfSplitInnerCloseBraceCommentThenElseSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
				System.out.println(b);
			/* done */ }
			else
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_inner_else ===
class InputControlFlowBracesElseIfSplitInnerElseSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_inner_else_comment_ahead ===
class InputControlFlowBracesElseIfSplitInnerElseCommentAheadSliceViolation {
	void columnZero(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
// c
			else
				System.out.println(a);
	}

	void levelWithElse(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			// c
			else
				System.out.println(a);
	}

	void spanningLines(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
				/* c
				d */
			else
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_inner_else_if_chain ===
class InputControlFlowBracesElseIfSplitInnerElseIfChainSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else if (c)
				System.out.println(c);
			else
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementSliceViolation {
	boolean advance() {
		return true;
	}

	void m(boolean a) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (advance());
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_comment_and_header_comment ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementCommentAndHeaderCommentSliceViolation {
	boolean advance() {
		return true;
	}

	void m(boolean a) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (advance()); // why
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_comment_before_if ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementCommentBeforeIfSliceViolation {
	boolean advance() {
		return true;
	}

	void m(boolean a) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (advance());
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_comment_off_semicolon_line ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementCommentOffSemicolonLineSliceViolation {
	boolean advance() {
		return true;
	}

	void semicolonBelow(boolean a) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (advance())
				;
	}

	void spanningCondition(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */ if (advance()
					&& b);
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_comment_on_every_line ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementCommentOnEveryLineSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // why // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			// then
			/* handled by caller */ if (b);
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_multiline_comment_after_line_comment ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementMultilineCommentAfterLineCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			// then
			/* handled
			by caller */ if (b);
	}
}
// === end ===

// === case: else_if_split_inner_empty_statement_multiline_comment_before_if ===
class InputControlFlowBracesElseIfSplitInnerEmptyStatementMultilineCommentBeforeIfSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // why // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* handled
			by caller */ if (b);
	}
}
// === end ===

// === case: else_if_split_inner_header_trailing_comment ===
class InputControlFlowBracesElseIfSplitInnerHeaderTrailingCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) // why
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_inner_multiline_braceless ===
class InputControlFlowBracesElseIfSplitInnerMultilineBracelessSliceViolation {
	void m(boolean a, boolean b, int n) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) // violation: Multi-line control flow body must have braces.
				for (var i = 0; i < n; ++i)
					System.out.println(i);
	}
}
// === end ===

// === case: else_if_split_inner_multiline_condition ===
class InputControlFlowBracesElseIfSplitInnerMultilineConditionSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b
					&& c)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_inner_multiline_condition_missing_braces ===
class InputControlFlowBracesElseIfSplitInnerMultilineConditionMissingBracesSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b // violation: Multi-line control flow body must have braces.
					&& c)
				x = x
						+ 1;
	}
}
// === end ===

// === case: else_if_split_inner_multiline_condition_unnecessary_braces ===
class InputControlFlowBracesElseIfSplitInnerMultilineConditionUnnecessaryBracesSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b // violation: Remove the unnecessary braces from the single-line control flow body.
					&& c) {
				++x;
			}
	}
}
// === end ===

// === case: else_if_split_inner_not_indented ===
class InputControlFlowBracesElseIfSplitInnerNotIndentedSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
		if (b)
			System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_inner_one_liner ===
class InputControlFlowBracesElseIfSplitInnerOneLinerSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) System.out.println(b); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: else_if_split_inner_unnecessary_braces ===
class InputControlFlowBracesElseIfSplitInnerUnnecessaryBracesSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) { // violation: Remove the unnecessary braces from the single-line control flow body.
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_javadoc_comment_between ===
class InputControlFlowBracesElseIfSplitJavadocCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/** note */
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_line_at_limit ===
class InputControlFlowBracesElseIfSplitLineAtLimitSliceViolation {
	void m(boolean a, boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_line_over_limit ===
class InputControlFlowBracesElseIfSplitLineOverLimitSliceViolation {
	void m(boolean a, boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				System.out.println(a);
	}
}
// === end ===

// === case: else_if_split_misleading_dangling_else ===
class InputControlFlowBracesElseIfSplitMisleadingDanglingElseSliceViolation {
	void m(boolean o, boolean a, boolean b) {
		if (o) // violation: Multi-line control flow body must have braces.
			if (a)
				System.out.println(a);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (b)
					System.out.println(b);
		else
			System.out.println(o);
	}
}
// === end ===

// === case: else_if_split_multiline_block_comment_between ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitMultilineBlockCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else /* a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			b */
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_multiline_comment_closes_before_if ===
class InputControlFlowBracesElseIfSplitMultilineCommentClosesBeforeIfSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* a
			   b */ if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_nested ===
class InputControlFlowBracesElseIfSplitNestedSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (c)
					System.out.println(c);
	}
}
// === end ===

// === case: else_if_split_nested_comment_below ===
class InputControlFlowBracesElseIfSplitNestedCommentBelowSliceViolation {
	void levelWithBody(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (c)
					System.out.println(c);
					// done
	}

	void levelWithOuterIf(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (c)
					System.out.println(c);
			// done
	}
}
// === end ===

// === case: else_if_split_nested_inner_refused ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitNestedInnerRefusedSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else /* a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				b */
				if (c)
					System.out.println(c);
	}
}
// === end ===

// === case: else_if_split_nested_inner_refused_comment_below ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitNestedInnerRefusedCommentBelowSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else /* a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				b */
				if (c)
					System.out.println(c);
					// done
	}
}
// === end ===

// === case: else_if_split_nested_three_levels ===
class InputControlFlowBracesElseIfSplitNestedThreeLevelsSliceViolation {
	void m(boolean a, boolean b, boolean c, boolean d) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (c)
					System.out.println(c);
				else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
					if (d)
						System.out.println(d);
	}
}
// === end ===

// === case: else_if_split_own_line_block_comment_between ===
class InputControlFlowBracesElseIfSplitOwnLineBlockCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* note */
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_own_line_comment_between ===
class InputControlFlowBracesElseIfSplitOwnLineCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			// note
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_own_line_multiline_block_comment_between ===
class InputControlFlowBracesElseIfSplitOwnLineMultilineBlockCommentBetweenSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* a
			   b */
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_own_line_multiline_comment_continuation_not_indented ===
class InputControlFlowBracesElseIfSplitOwnLineMultilineCommentContinuationNotIndentedSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			/* a
b */
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_split_after_inline_else_if ===
class InputControlFlowBracesElseIfSplitSplitAfterInlineElseIfSliceViolation {
	void m(boolean a, boolean b, boolean c, boolean d) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
			else if (c)
				System.out.println(c);
			else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
				if (d)
					System.out.println(d);
	}
}
// === end ===

// === case: else_if_split_string_containing_else_and_brace ===
class InputControlFlowBracesElseIfSplitStringContainingElseAndBraceSliceViolation {
	void m(boolean a, String s) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (s.equals("else {"))
				System.out.println(s);
	}
}
// === end ===

// === case: else_if_split_text_block_body ===
class InputControlFlowBracesElseIfSplitTextBlockBodySliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				final var s = """
						text
						""";
				System.out.println(s);
			}
	}
}
// === end ===

// === case: else_if_split_text_block_content_at_column_zero ===
class InputControlFlowBracesElseIfSplitTextBlockContentAtColumnZeroSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) {
				final var s = """
text
						""";
				System.out.println(s);
			}
	}
}
// === end ===

// === case: else_if_split_trailing_block_comment_on_else ===
class InputControlFlowBracesElseIfSplitTrailingBlockCommentOnElseSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else /* note */ // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_trailing_comment_on_else_and_inner_header ===
class InputControlFlowBracesElseIfSplitTrailingCommentOnElseAndInnerHeaderSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // a // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b) // c
				System.out.println(b);
	}
}
// === end ===

// === case: else_if_split_trailing_line_comment_on_else ===
class InputControlFlowBracesElseIfSplitTrailingLineCommentOnElseSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else // note // violation: 'else' whose body is an 'if' on the next line must be written as 'else if'.
			if (b)
				System.out.println(b);
	}
}
// === end ===