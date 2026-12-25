package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: brace_on_own_line_do_after_statement_splits_line ===
class InputControlFlowBracesBraceOnOwnLineDoAfterStatementSplitsLineSliceViolation {
	void m(int x) {
		--x; do // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_block_comment_before_brace ===
class InputControlFlowBracesBraceOnOwnLineDoBlockCommentBeforeBraceSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
			/* multi
			   line */
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_block_comment_blank_line_before_brace ===
class InputControlFlowBracesBraceOnOwnLineDoBlockCommentBlankLineBeforeBraceSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
			/* multi

			   line */
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_body_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoBodyOnBraceLineSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		{ --x;
		} while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_close_brace_shares_while ===
class InputControlFlowBracesBraceOnOwnLineDoCloseBraceSharesWhileSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_comment_before_brace ===
class InputControlFlowBracesBraceOnOwnLineDoCommentBeforeBraceSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
			// note
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_comment_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoCommentOnBraceLineSliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		/* note */ {
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_tier2 ===
class InputControlFlowBracesBraceOnOwnLineDoTier2SliceViolation {
	void m(int x) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_tier3 ===
class InputControlFlowBracesBraceOnOwnLineDoTier3SliceViolation {
	void m(int x, int y) {
		do // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			x = x + y;
		}
		while (x < 100);
	}
}
// === end ===

// === case: brace_on_own_line_do_tier3_with_comment_on_do ===
class InputControlFlowBracesBraceOnOwnLineDoTier3WithCommentOnDoSliceViolation {
	void m(int x, int y) {
		do // note // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			x = x + y;
		}
		while (x < 100);
	}
}
// === end ===

// === case: brace_on_own_line_do_with_comment_on_do ===
class InputControlFlowBracesBraceOnOwnLineDoWithCommentOnDoSliceViolation {
	void m(int x) {
		do // note // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_with_comment_on_do_and_body ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoWithCommentOnDoAndBodySliceViolation {
	void m(int x) {
		do // note // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x; // pending
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_do_with_comment_on_do_and_brace ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineDoWithCommentOnDoAndBraceSliceViolation {
	void m(int x) {
		do // note // violation: Remove the unnecessary braces from the single-line control flow body.
		{ // brace note
			--x;
		}
		while (x > 0);
	}
}
// === end ===

// === case: brace_on_own_line_else ===
class InputControlFlowBracesBraceOnOwnLineElseSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			++x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_for ===
class InputControlFlowBracesBraceOnOwnLineForSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			System.out.println(i);
		}
	}
}
// === end ===

// === case: brace_on_own_line_for_each ===
// imports: java.util.List
class InputControlFlowBracesBraceOnOwnLineForEachSliceViolation {
	void m(List<String> list) {
		for (var item : list) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			System.out.println(item);
		}
	}
}
// === end ===

// === case: brace_on_own_line_if ===
class InputControlFlowBracesBraceOnOwnLineIfSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_body_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBraceOnOwnLineIfBodyOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{ --x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_close_brace_after_text_block ===
class InputControlFlowBracesBraceOnOwnLineIfCloseBraceAfterTextBlockSliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			s = """
} """; }
		System.out.println(s);
	}
}
// === end ===

// === case: brace_on_own_line_if_close_brace_cuddled_after_do_while ===
class InputControlFlowBracesBraceOnOwnLineIfCloseBraceCuddledAfterDoWhileSliceViolation {
	void m(boolean b, int x) {
		if (b) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			do --x;
			while (x > 0); }
	}
}
// === end ===

// === case: brace_on_own_line_if_comment_before_brace ===
class InputControlFlowBracesBraceOnOwnLineIfCommentBeforeBraceSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
			// only when positive
		{
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_comment_before_close_brace ===
class InputControlFlowBracesBraceOnOwnLineIfCommentBeforeCloseBraceSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		/* trailing note */ }
	}
}
// === end ===

// === case: brace_on_own_line_if_comment_on_brace_line ===
class InputControlFlowBracesBraceOnOwnLineIfCommentOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		/* note */ {
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_hidden_code_after_body ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesBraceOnOwnLineIfHiddenCodeAfterBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x; /* first \u002a\u002f x += 7; /* second */
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_hidden_code_after_brace ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputControlFlowBracesBraceOnOwnLineIfHiddenCodeAfterBraceSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{ /* first \u002a\u002f x += 7; /* second */
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_if_with_else ===
class InputControlFlowBracesBraceOnOwnLineIfWithElseSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		} else {
			++x;
			System.out.println(x);
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_close_brace_cuddled ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderCloseBraceCuddledSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Remove the unnecessary braces from the single-line control flow body.
				&& b)
		{
			do --x;
			while (x > 0); }
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_else_if ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderElseIfSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else if (b // violation: Remove the unnecessary braces from the single-line control flow body.
				&& c)
		{
			++x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_for ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderForSliceViolation {
	void m(int x) {
		for (var i = 0; // violation: Remove the unnecessary braces from the single-line control flow body.
				i < x; ++i)
		{
			use(i);
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_for_each ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderForEachSliceViolation {
	void m(int[] values) {
		for (var value // violation: Remove the unnecessary braces from the single-line control flow body.
				: values)
		{
			use(value);
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_if ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderIfSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Remove the unnecessary braces from the single-line control flow body.
				&& b)
		{
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_multiline_header_while_comment_before_brace ===
class InputControlFlowBracesBraceOnOwnLineMultilineHeaderWhileCommentBeforeBraceSliceViolation {
	void m(boolean a, int x) {
		while (a // violation: Remove the unnecessary braces from the single-line control flow body.
				&& x > 0)
			// why
		{
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_while ===
class InputControlFlowBracesBraceOnOwnLineWhileSliceViolation {
	void m(int x) {
		while (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{
			--x;
		}
	}
}
// === end ===

// === case: brace_on_own_line_with_block_comment_on_brace ===
class InputControlFlowBracesBraceOnOwnLineWithBlockCommentOnBraceSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the unnecessary braces from the single-line control flow body.
		{ /* important */
			--x;
		}
	}
}
// === end ===

// === case: braced_body_block_comment_before_while ===
class InputControlFlowBracesBracedBodyBlockCommentBeforeWhileSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} /* loop while positive */ while (x > 0);
	}
}
// === end ===

// === case: braced_body_block_comment_opens_on_close_brace_line ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesBracedBodyBlockCommentOpensOnCloseBraceLineSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} /* multi
		     line */
		while (x > 0);
	}
}
// === end ===

// === case: braced_body_block_comment_opens_on_do_brace_line ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesBracedBodyBlockCommentOpensOnDoBraceLineSliceViolation {
	void m(int x) {
		do { /* multi // violation: Remove the unnecessary braces from the single-line control flow body.
			line */ --x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_comment_before_close_brace ===
class InputControlFlowBracesBracedBodyCommentBeforeCloseBraceSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		/* trailing note */ } while (x > 0);
	}
}
// === end ===

// === case: braced_body_containing_char_with_comment_delimiters ===
class InputControlFlowBracesBracedBodyContainingCharWithCommentDelimitersSliceViolation {
	void m(int[] arr, int i, boolean cond) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			arr[i] = '/';
		} while (cond);
	}
}
// === end ===

// === case: braced_body_containing_string_with_line_comment_delimiters ===
class InputControlFlowBracesBracedBodyContainingStringWithLineCommentDelimitersSliceViolation {
	void m(String s, boolean cond) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			s = "// not a comment";
		} while (cond);
	}
}
// === end ===

// === case: braced_body_do_after_block_comment_close_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterBlockCommentCloseSplitsLineSliceViolation {
	void m(int x) {
		/* counts
		   down */ do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_sibling_do_while_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterSiblingDoWhileSplitsLineSliceViolation {
	void m(int x, int y) {
		do --y;
		while (y > 0); do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_do_after_statement_splits_line ===
class InputControlFlowBracesBracedBodyDoAfterStatementSplitsLineSliceViolation {
	void m(int x) {
		--x; do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_if_after_statement ===
class InputControlFlowBracesBracedBodyIfAfterStatementSliceViolation {
	void m(int x) {
		--x; if (x > 0) { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
	}
}
// === end ===

// === case: braced_body_no_line_opens_with_close_brace ===
// skip-reason: cannot reshape the body: the block does not end where the body does
class InputControlFlowBracesBracedBodyNoLineOpensWithCloseBraceSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x = x
					- 1; } while (x > 0); } }
// === end ===

// === case: braced_body_no_space_after_do ===
class InputControlFlowBracesBracedBodyNoSpaceAfterDoSliceViolation {
	void m(int x) {
		do{ // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}while (x > 0);
	}
}
// === end ===

// === case: braced_body_on_open_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesBracedBodyOnOpenBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) { --x; // violation: Remove the unnecessary braces from the single-line control flow body.
		}
	}
}
// === end ===

// === case: braced_body_spans_lines_before_cuddled_close_brace ===
// skip-reason: cannot remove the braces: the do-while body spans multiple lines
class InputControlFlowBracesBracedBodySpansLinesBeforeCuddledCloseBraceSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x = x
					- 1; } while (x > 0);
	}
}
// === end ===

// === case: braced_body_while_word_in_close_line_comment ===
class InputControlFlowBracesBracedBodyWhileWordInCloseLineCommentSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} // meanwhile, keep counting
		while (x > 0);
	}
}
// === end ===

// === case: braced_body_with_comment_line_before_while ===
class InputControlFlowBracesBracedBodyWithCommentLineBeforeWhileSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		}
		// count down
		while (x > 0);
	}
}
// === end ===

// === case: braced_body_with_comment_on_do_brace ===
class InputControlFlowBracesBracedBodyWithCommentOnDoBraceSliceViolation {
	void m(int x) {
		do { // guard // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_body_with_line_comment_inside_block ===
class InputControlFlowBracesBracedBodyWithLineCommentInsideBlockSliceViolation {
	void m(int x, boolean cond) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			/* contains // tricky */ x = 5;
		} while (cond);
	}
}
// === end ===

// === case: braced_comment_bracketed_code ===
class InputControlFlowBracesBracedCommentBracketedCodeSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			/* pre */ x = 5; /* post */
		} while (x > 0);
	}
}
// === end ===

// === case: braced_simple_bare_method_call ===
class InputControlFlowBracesBracedSimpleBareMethodCallSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			next();
		} while (x > 0);
	}

	private void next() { }
}
// === end ===

// === case: braced_statement_with_line_comment_containing_block_opener ===
class InputControlFlowBracesBracedStatementWithLineCommentContainingBlockOpenerSliceViolation {
	void m(int x, boolean cond) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; // contains /* note
		} while (cond);
	}
}
// === end ===

// === case: braced_statement_with_trailing_comment ===
class InputControlFlowBracesBracedStatementWithTrailingCommentSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; // pending
		} while (x > 0);
	}
}
// === end ===

// === case: braced_statement_with_trailing_comment_while_on_separate_line ===
class InputControlFlowBracesBracedStatementWithTrailingCommentWhileOnSeparateLineSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			--x; // pending
		}
		while (x > 0);
	}
}
// === end ===

// === case: braced_tab_before_brace ===
class InputControlFlowBracesBracedTabBeforeBraceSliceViolation {
	void m(int x) {
		do	{ // violation: Remove the unnecessary braces from the single-line control flow body.
			--x;
		} while (x > 0);
	}
}
// === end ===

// === case: braced_tier2_dotted_method_call ===
// imports: java.util.List
class InputControlFlowBracesBracedTier2DottedMethodCallSliceViolation {
	private boolean hasNext() {
		return false;
	}

	void m() {
		final var list = List.of("a");
		final var item = "b";
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			list.add(item);
		} while (hasNext());
	}
}
// === end ===

// === case: braced_tier3_chained_call ===
// imports: java.util.List
class InputControlFlowBracesBracedTier3ChainedCallSliceViolation {
	void m(int x) {
		final var list = List.of("a");
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			list.stream().close();
		} while (x > 0);
	}
}
// === end ===

// === case: braced_tier3_complex_rhs ===
class InputControlFlowBracesBracedTier3ComplexRhsSliceViolation {
	void m(int x, int y) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			x += 5 * y;
		} while (x < 100);
	}
}
// === end ===

// === case: braced_tier3_new_object ===
class InputControlFlowBracesBracedTier3NewObjectSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			new Object();
		} while (x > 0);
	}
}
// === end ===

// === case: braced_tier3_this_chained_call ===
class InputControlFlowBracesBracedTier3ThisChainedCallSliceViolation {
	private void chain() { }

	private InputControlFlowBracesBracedTier3ThisChainedCallSliceViolation helper() {
		return this;
	}

	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			this.helper().chain();
		} while (x > 0);
	}
}
// === end ===

// === case: braced_while_on_separate_line ===
class InputControlFlowBracesBracedWhileOnSeparateLineSliceViolation {
	void m(int x) {
		do { // violation: Remove the unnecessary braces from the single-line control flow body.
			++x;
		}
		while (x < 10);
	}
}
// === end ===

// === case: deep_indent ===
class InputControlFlowBracesDeepIndentSliceViolation {
	void m(int x) {
		if (true) {
			if (true) {
				do { // violation: Remove the unnecessary braces from the single-line control flow body.
					--x;
				} while (x > 0);
			}
		}
	}
}
// === end ===

// === case: missing_braces_text_block_opens_after_body ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesMissingBracesTextBlockOpensAfterBodySliceViolation {
	void m(String s, int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			x = x
					+ 1; s = """
				t
				""";
	}
}
// === end ===

// === case: multiline_header_missing_braces ===
class InputControlFlowBracesMultilineHeaderMissingBracesSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Multi-line control flow body must have braces.
				&& b)
			if (x > 0)
				--x;
	}
}
// === end ===

// === case: multiline_header_unnecessary_braces ===
class InputControlFlowBracesMultilineHeaderUnnecessaryBracesSliceViolation {
	void m(boolean a, boolean b) {
		if (a // violation: Remove the unnecessary braces from the single-line control flow body.
				&& b) {
			System.out.println(a);
		}
	}
}
// === end ===

// === case: nested_inner_for_with_if ===
class InputControlFlowBracesNestedInnerForWithIfSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (int i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
				if (i > 0)
					System.out.println(i);
		}
	}
}
// === end ===

// === case: no_indent ===
class InputControlFlowBracesNoIndentSliceViolation {
void m(int x) {
do { // violation: Remove the unnecessary braces from the single-line control flow body.
	--x;
} while (x > 0);
}
}
// === end ===

// === case: non_do_while_one_liners ===
// imports: java.util.List
class InputControlFlowBracesNonDoWhileOneLinersSliceViolation {
	void elseOneLiner(int x) {
		if (x > 0)
			System.out.println("positive");
		else System.out.println("negative"); // violation: Control flow body must be on its own line.
	}

	void method(int x) {
		if (x > 0) System.out.println("positive"); // violation: Control flow body must be on its own line.
		while (x > 0) --x; // violation: Control flow body must be on its own line.
		for (int i = 0; i < x; ++i) System.out.println(i); // violation: Control flow body must be on its own line.
		final var list = List.of("a");
		for (var item : list) System.out.println(item); // violation: Control flow body must be on its own line.
	}
}
// === end ===

// === case: one_liner_text_block_opens_after_body ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOneLinerTextBlockOpensAfterBodySliceViolation {
	void m(String s, int x) {
		if (x > 0) x = x // violation: Control flow body must be on its own line.
				+ 1; s = """
				t
				""";
	}
}
// === end ===

// === case: own_line_blank_line_before_while ===
class InputControlFlowBracesOwnLineBlankLineBeforeWhileSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			--x;

		while (x > 0);
	}
}
// === end ===

// === case: own_line_body_with_cuddled_while ===
class InputControlFlowBracesOwnLineBodyWithCuddledWhileSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			--x; while (x > 0);
	}
}
// === end ===

// === case: own_line_comment_before_multi_line_body ===
class InputControlFlowBracesOwnLineCommentBeforeMultiLineBodySliceViolation {
	void m(boolean c, int x) {
		do // violation: Multi-line control flow body must have braces.
			// note
			if (x > 0)
				--x;
		while (c);
	}
}
// === end ===

// === case: own_line_comment_bracketed_code ===
class InputControlFlowBracesOwnLineCommentBracketedCodeSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			/* pre */ x = 5; /* post */
		while (x > 0);
	}
}
// === end ===

// === case: own_line_comment_on_while_line ===
class InputControlFlowBracesOwnLineCommentOnWhileLineSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			--x;
		/* note */ while (x > 0);
	}
}
// === end ===

// === case: own_line_statement_with_trailing_comment ===
class InputControlFlowBracesOwnLineStatementWithTrailingCommentSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			--x; // pending
		while (x > 0);
	}
}
// === end ===

// === case: own_line_while_on_block_comment_close_line ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesOwnLineWhileOnBlockCommentCloseLineSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			x = 1; /* multi
			line */ while (x > 0);
	}
}
// === end ===

// === case: own_line_with_comment_on_do ===
class InputControlFlowBracesOwnLineWithCommentOnDoSliceViolation {
	void m(int x) {
		do // note // violation: Do-while body must be on the 'do' line.
			--x;
		while (x > 0);
	}
}
// === end ===

// === case: text_block_body_refused ===
// skip-reason: cannot reshape the do-while body: it contains a text block
class InputControlFlowBracesTextBlockBodyRefusedSliceViolation {
	void m(String s) {
		do s = """
				text
				"""; // violation@opener: Multi-line control flow body must have braces.
		while (true);
	}
}
// === end ===

// === case: tier_simple_body_on_own_line_decrement ===
class InputControlFlowBracesTierSimpleBodyOnOwnLineDecrementSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			--x;
		while (x > 0);
	}
}
// === end ===

// === case: tier_simple_body_on_own_line_list_add ===
// imports: java.util.List
class InputControlFlowBracesTierSimpleBodyOnOwnLineListAddSliceViolation {
	void m() {
		final var list = List.of("a");
		do // violation: Do-while body must be on the 'do' line.
			list.add("b");
		while (list.size() < 10);
	}
}
// === end ===

// === case: tier_simple_body_on_own_line_method_call ===
class InputControlFlowBracesTierSimpleBodyOnOwnLineMethodCallSliceViolation {
	void m(int x) {
		do // violation: Do-while body must be on the 'do' line.
			next(x);
		while (x > 0);
	}

	private int next(int x) {
		return x - 1;
	}
}
// === end ===