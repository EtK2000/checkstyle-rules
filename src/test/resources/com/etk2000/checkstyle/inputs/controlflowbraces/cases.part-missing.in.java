package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: missing_braces_break_after_body_in_case_group ===
class InputControlFlowBracesMissingBracesBreakAfterBodyInCaseGroupSliceViolation {
	void m(boolean b, int x, int[] values) {
		switch (x) {
			case 1:
				log();
			case 2:
				if (b) // violation: Multi-line control flow body must have braces.
					for (var value : values)
						use(value); break;

			default:
				done();
		}
	}
}
// === end ===

// === case: missing_braces_comment_open_after_next_statement ===
class InputControlFlowBracesMissingBracesCommentOpenAfterNextStatementSliceViolation {
	void m(boolean b, int[] values) {
		if (b) // violation: Multi-line control flow body must have braces.
			for (var value : values)
				use(value); /* a */ done(); /* c
					d */
	}
}
// === end ===

// === case: missing_braces_comment_then_statement_after_body ===
class InputControlFlowBracesMissingBracesCommentThenStatementAfterBodySliceViolation {
	void m(boolean a, boolean b, int[] values) {
		if (a)
			log();
		else if (b) // violation: Multi-line control flow body must have braces.
			for (var value : values)
				use(value); /* why */ done();
	}
}
// === end ===

// === case: missing_braces_comment_then_statement_after_call_body ===
class InputControlFlowBracesMissingBracesCommentThenStatementAfterCallBodySliceViolation {
	void m(boolean b) {
		if (b) // violation: Multi-line control flow body must have braces.
			f(
					1
			); /* why */ g();
	}
}
// === end ===

// === case: missing_braces_control_body_then_catch_prefixed_identifier ===
class InputControlFlowBracesMissingBracesControlBodyThenCatchPrefixedIdentifierSliceViolation {
	int catchCount;

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			}
		catchCount = 1;
	}
}
// === end ===

// === case: missing_braces_control_body_then_else_prefixed_identifier ===
class InputControlFlowBracesMissingBracesControlBodyThenElsePrefixedIdentifierSliceViolation {
	boolean elseFlag;

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			}
		elseFlag = true;
	}
}
// === end ===

// === case: missing_braces_control_body_then_else_supplementary_identifier ===
class InputControlFlowBracesMissingBracesControlBodyThenElseSupplementaryIdentifierSliceViolation {
	boolean else𝐀;

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			}
		else𝐀 = true;
	}
}
// === end ===

// === case: missing_braces_control_body_then_finally_prefixed_identifier ===
class InputControlFlowBracesMissingBracesControlBodyThenFinallyPrefixedIdentifierSliceViolation {
	boolean finallyRan;

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			}
		finallyRan = true;
	}
}
// === end ===

// === case: missing_braces_control_body_with_array_init ===
class InputControlFlowBracesMissingBracesControlBodyWithArrayInitSliceViolation {
	void m(boolean cond, int[] arr) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (arr == null)
				arr = new int[]{1, 2};
		System.out.println(arr);
	}
}
// === end ===

// === case: missing_braces_control_body_with_multiline_anon_class ===
class InputControlFlowBracesMissingBracesControlBodyWithMultilineAnonClassSliceViolation {
	private abstract static class Task {
		abstract void go();

		abstract void stop();
	}

	private static void submit(Task task) {
		task.go();
	}

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			submit(new Task() {
				@Override
				void go() {
					System.out.println(x);
				}

				@Override
				void stop() {
					System.out.println(-x);
				}
			});
		System.out.println(x);
	}
}
// === end ===

// === case: missing_braces_control_body_with_multiline_lambda ===
class InputControlFlowBracesMissingBracesControlBodyWithMultilineLambdaSliceViolation {
	private static void run(Runnable action) {
		action.run();
	}

	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			run(() -> {
				System.out.println(x);
				System.out.println(-x);
			});
		System.out.println(x);
	}
}
// === end ===

// === case: missing_braces_control_body_with_split_block_comment ===
class InputControlFlowBracesMissingBracesControlBodyWithSplitBlockCommentSliceViolation {
	int x;

	void m(boolean cond) {
		while (cond) // violation: Multi-line control flow body must have braces.
			x = /* multi
				line */ x + 1;
	}
}
// === end ===

// === case: missing_braces_do_body_with_cuddled_while ===
class InputControlFlowBracesMissingBracesDoBodyWithCuddledWhileSliceViolation {
	void m(int x, int z) {
		do // violation: Multi-line control flow body must have braces.
			if (x > 0)
				--x;
			else
				--z; while (x > 0);
		while (z > 0)
			--z;
	}
}
// === end ===

// === case: missing_braces_do_body_with_dotted_continuation ===
// imports: java.util.List
class InputControlFlowBracesMissingBracesDoBodyWithDottedContinuationSliceViolation {
	void m(List<Integer> list) {
		do // violation: Multi-line control flow body must have braces.
			list
					.add(1);
		while (list.size() < 10);
	}
}
// === end ===

// === case: missing_braces_do_body_with_inner_while ===
class InputControlFlowBracesMissingBracesDoBodyWithInnerWhileSliceViolation {
	void m(int x, boolean inner) {
		do // violation: Multi-line control flow body must have braces.
			while (inner)
				--x;
		while (x > 0);
	}
}
// === end ===

// === case: missing_braces_do_body_with_multiline_block_comment ===
class InputControlFlowBracesMissingBracesDoBodyWithMultilineBlockCommentSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			x = /* multi
				line */ x + 1;
		while (x > 0);
	}
}
// === end ===

// === case: missing_braces_do_with_if ===
class InputControlFlowBracesMissingBracesDoWithIfSliceViolation {
	void m(int x) {
		do // violation: Multi-line control flow body must have braces.
			if (x > 0)
				--x;
		while (x > 0);
	}
}
// === end ===

// === case: missing_braces_else_with_for ===
class InputControlFlowBracesMissingBracesElseWithForSliceViolation {
	void m(int x) {
		if (x > 0)
			System.out.println("positive");
		else // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_for_with_braced_switch ===
class InputControlFlowBracesMissingBracesForWithBracedSwitchSliceViolation {
	void m(int x) {
		for (int i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			switch (i) {
				case 0 -> System.out.println(i);
				default -> System.out.println(-i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_for_with_braced_try_finally ===
class InputControlFlowBracesMissingBracesForWithBracedTryFinallySliceViolation {
	void m(int x) {
		for (int i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			try {
				System.out.println(i);
				System.out.println(-i);
			}
			finally {
				System.out.println(x);
				System.out.println(i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_for_with_if ===
class InputControlFlowBracesMissingBracesForWithIfSliceViolation {
	void m(int x) {
		for (int i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			if (i > 0)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_for_with_if_braced_else ===
class InputControlFlowBracesMissingBracesForWithIfBracedElseSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			if (i > 0)
				System.out.println(i);
			else {
				System.out.println(-i);
				System.out.println(0);
			}
	}
}
// === end ===

// === case: missing_braces_for_with_if_else ===
class InputControlFlowBracesMissingBracesForWithIfElseSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			if (i > 0)
				System.out.println(i);
			else
				System.out.println(-i);
	}
}
// === end ===

// === case: missing_braces_for_with_if_else_if_chain ===
class InputControlFlowBracesMissingBracesForWithIfElseIfChainSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			if (i > 5)
				System.out.println("big");
			else if (i > 0)
				System.out.println("small");
			else
				System.out.println("zero");
	}
}
// === end ===

// === case: missing_braces_for_with_nested_if_else ===
class InputControlFlowBracesMissingBracesForWithNestedIfElseSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Multi-line control flow body must have braces.
			if (i > 5) // violation: Multi-line control flow body must have braces.
				if (i > 10)
					System.out.println("huge");
				else
					System.out.println("big");
			else
				System.out.println("small");
	}
}
// === end ===

// === case: missing_braces_foreach_with_if ===
// imports: java.util.List
class InputControlFlowBracesMissingBracesForeachWithIfSliceViolation {
	void m() {
		final var list = List.of("a");
		for (var item : list) // violation: Multi-line control flow body must have braces.
			if (item != null)
				System.out.println(item);
	}
}
// === end ===

// === case: missing_braces_foreach_with_if_else ===
// imports: java.util.List
class InputControlFlowBracesMissingBracesForeachWithIfElseSliceViolation {
	void m(List<String> list) {
		for (var item : list) // violation: Multi-line control flow body must have braces.
			if (item != null)
				System.out.println(item);
			else
				System.out.println("null");
	}
}
// === end ===

// === case: missing_braces_if_compact_multi_line_body ===
class InputControlFlowBracesMissingBracesIfCompactMultiLineBodySliceViolation {
	void m(int x) {
		if(x > 0) // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_if_for_body_with_outer_else ===
class InputControlFlowBracesMissingBracesIfForBodyWithOuterElseSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		else
			System.out.println("done");
	}
}
// === end ===

// === case: missing_braces_if_keyword_line_closes_block_comment_with_apostrophe ===
class InputControlFlowBracesMissingBracesIfKeywordLineClosesBlockCommentWithApostropheSliceViolation {
	void m(int x) {
		/* a
			b it's */ if (x > 0) // note // violation: Multi-line control flow body must have braces.
			x = x
					+ 1;
	}
}
// === end ===

// === case: missing_braces_if_keyword_line_unterminated_block_comment ===
class InputControlFlowBracesMissingBracesIfKeywordLineUnterminatedBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* multi // violation: Multi-line control flow body must have braces.
		   line */
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: missing_braces_if_keyword_line_unterminated_block_comment_blank_line ===
class InputControlFlowBracesMissingBracesIfKeywordLineUnterminatedBlockCommentBlankLineSliceViolation {
	void m(int x) {
		if (x > 0) /* first */ /* multi // violation: Multi-line control flow body must have braces.

		   line */
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_after_body_terminator ===
class InputControlFlowBracesMissingBracesIfWithBlockCommentAfterBodyTerminatorSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x; /* multi
				        line */
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_containing_slash_slash ===
class InputControlFlowBracesMissingBracesIfWithBlockCommentContainingSlashSlashSliceViolation {
	void m(int x) {
		if (x > 0) /* contains // tricky */ // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithBlockCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			/* note */ for (int i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_braced_inner_then_trailing_stmt ===
class InputControlFlowBracesMissingBracesIfWithBracedInnerThenTrailingStmtSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_braced_while_then_trailing_stmt ===
class InputControlFlowBracesMissingBracesIfWithBracedWhileThenTrailingStmtSliceViolation {
	void m(boolean cond, int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			while (cond) {
				System.out.println(x);
				System.out.println(-x);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_braceless_do_then_else ===
class InputControlFlowBracesMissingBracesIfWithBracelessDoThenElseSliceViolation {
	void m(boolean c, int p, int q) {
		if (p > 0) // violation: Multi-line control flow body must have braces.
			do // violation: Multi-line control flow body must have braces.
				if (q > 0)
					--q;
			while (c);
		else
			++p;
	}
}
// === end ===

// === case: missing_braces_if_with_braceless_do_while_body ===
// imports: java.util.List
class InputControlFlowBracesMissingBracesIfWithBracelessDoWhileBodySliceViolation {
	void m(boolean a, int x, List<Integer> list) {
		if (a) // violation: Multi-line control flow body must have braces.
			do
				list.subList(0, 1).clear();
			while (x > 0);
	}
}
// === end ===

// === case: missing_braces_if_with_code_after_body_terminator ===
class InputControlFlowBracesMissingBracesIfWithCodeAfterBodyTerminatorSliceViolation {
	private void f(int a, int b) { }

	private void g() { }

	void m(boolean a) {
		if (a) // violation: Multi-line control flow body must have braces.
			f(
					1,
					2
			); g();
	}
}
// === end ===

// === case: missing_braces_if_with_comment_after_body_terminator ===
class InputControlFlowBracesMissingBracesIfWithCommentAfterBodyTerminatorSliceViolation {
	private void f(int a, int b) { }

	void m(boolean a) {
		if (a) // violation: Multi-line control flow body must have braces.
			f(
					1,
					2
			); // note
	}
}
// === end ===

// === case: missing_braces_if_with_comment_ending_in_semicolon ===
class InputControlFlowBracesMissingBracesIfWithCommentEndingInSemicolonSliceViolation {
	void m(int x) {
		if (x > 0) // note; // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: missing_braces_if_with_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			// leading comment before the inner statement
			for (int i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_dotted_continuation ===
// imports: java.util.List
class InputControlFlowBracesMissingBracesIfWithDottedContinuationSliceViolation {
	void m(int x, List<Integer> list) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			list
					.add(1);
	}
}
// === end ===

// === case: missing_braces_if_with_for ===
class InputControlFlowBracesMissingBracesIfWithForSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_if_with_if_else ===
class InputControlFlowBracesMissingBracesIfWithIfElseSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
			else
				++x;
	}
}
// === end ===

// === case: missing_braces_if_with_if_suffixed_call_then_else ===
class InputControlFlowBracesMissingBracesIfWithIfSuffixedCallThenElseSliceViolation {
	void m(boolean cond, int x) {
		if (cond) // violation: Multi-line control flow body must have braces.
			while (x > 0)
				not𝐀if(x);
		else
			other();
	}

	private void not𝐀if(int x) { }

	private void other() { }
}
// === end ===

// === case: missing_braces_if_with_inner_braced_else_then_outer_else ===
class InputControlFlowBracesMissingBracesIfWithInnerBracedElseThenOuterElseSliceViolation {
	void m(int x, int y) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
			else {
				--x;
				++y;
			}
		else
			++y;
	}
}
// === end ===

// === case: missing_braces_if_with_inner_braced_for_then_outer_else ===
class InputControlFlowBracesMissingBracesIfWithInnerBracedForThenOuterElseSliceViolation {
	void m(int x, int y) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			for (var i = 0; i < x; ++i) {
				--x;
				++y;
			}
		else
			++y;
	}
}
// === end ===

// === case: missing_braces_if_with_inner_braced_if_then_outer_else ===
class InputControlFlowBracesMissingBracesIfWithInnerBracedIfThenOuterElseSliceViolation {
	void m(int x, int y) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5) {
				--x;
				++y;
			}
			else
				--x;
		else
			++y;
	}
}
// === end ===

// === case: missing_braces_if_with_multiline_block_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithMultilineBlockCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Multi-line control flow body must have braces.
			/*
			 * note line one
			 * note line two
			 */
			for (int i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_quote_char_literal ===
class InputControlFlowBracesMissingBracesIfWithQuoteCharLiteralSliceViolation {
	void m(char ch, int x) {
		if (ch == '"') // guard // violation: Multi-line control flow body must have braces.
			if (x > 0)
				System.out.println('"');
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_block_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* guard */ // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_block_then_line_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingBlockThenLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* note */ // guard // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingCommentSliceViolation {
	void m(int x) {
		if (x > 0) // guard // violation: Multi-line control flow body must have braces.
			for (int i = 0; i < x; ++i)
				System.out.println(i);
	}
}
// === end ===

// === case: missing_braces_multiline_header_statement_after_body ===
class InputControlFlowBracesMissingBracesMultilineHeaderStatementAfterBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Multi-line control flow body must have braces.
				&& b)
			check(
					x
			); use(x);
	}
}
// === end ===

// === case: missing_braces_nested_body_then_do_terminator ===
class InputControlFlowBracesMissingBracesNestedBodyThenDoTerminatorSliceViolation {
	void m(boolean a, boolean b, int x, int[] values) {
		do // violation: Multi-line control flow body must have braces.
			while (a) // violation: Multi-line control flow body must have braces.
				if (b) // violation: Multi-line control flow body must have braces.
					for (var value : values)
						use(value); while (x > 0);
	}
}
// === end ===

// === case: missing_braces_statement_after_do_while_body ===
class InputControlFlowBracesMissingBracesStatementAfterDoWhileBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a)
			log();
		else if (b) // violation: Multi-line control flow body must have braces.
			do use(x);
			while (x > 0); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_else_if_body ===
class InputControlFlowBracesMissingBracesStatementAfterElseIfBodySliceViolation {
	void m(boolean a, boolean b, int[] values) {
		if (a)
			log();
		else if (b) // violation: Multi-line control flow body must have braces.
			for (var value : values)
				use(value); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_for_under_for_each ===
class InputControlFlowBracesMissingBracesStatementAfterForUnderForEachSliceViolation {
	void m(boolean b, int[] values) {
		for (var value : values) // violation: Multi-line control flow body must have braces.
			for (var i = 0; i < value; ++i) // violation: Multi-line control flow body must have braces.
				if (b)
					use(i);
				else
					log(); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_if_under_while ===
class InputControlFlowBracesMissingBracesStatementAfterIfUnderWhileSliceViolation {
	void m(boolean b, boolean c, int[] values) {
		while (c) // violation: Multi-line control flow body must have braces.
			if (b) // violation: Multi-line control flow body must have braces.
				for (var value : values)
					use(value); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_labeled_for_each ===
class InputControlFlowBracesMissingBracesStatementAfterLabeledForEachSliceViolation {
	void m(boolean b, int[] values) {
		outer:
		for (var value : values) // violation: Multi-line control flow body must have braces.
			if (b)
				use(value); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_last_else_body ===
class InputControlFlowBracesMissingBracesStatementAfterLastElseBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a)
			log();
		else if (b)
			done();
		else // violation: Multi-line control flow body must have braces.
			while (more())
				use(x); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_nested_body_in_block ===
class InputControlFlowBracesMissingBracesStatementAfterNestedBodyInBlockSliceViolation {
	void m(boolean b, int[] values) {
		if (b) // violation: Multi-line control flow body must have braces.
			for (var value : values)
				use(value); done();
	}
}
// === end ===

// === case: missing_braces_statement_after_return_body ===
class InputControlFlowBracesMissingBracesStatementAfterReturnBodySliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			log();
		else if (b) // violation: Multi-line control flow body must have braces.
			return f(
					1
			); g();
	}
}
// === end ===

// === case: missing_braces_statement_after_while_under_else ===
class InputControlFlowBracesMissingBracesStatementAfterWhileUnderElseSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a)
			log();
		else // violation: Multi-line control flow body must have braces.
			while (more()) // violation: Multi-line control flow body must have braces.
				if (b)
					use(x); done();
	}
}
// === end ===

// === case: missing_braces_text_block_body ===
class InputControlFlowBracesMissingBracesTextBlockBodySliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) // violation: Multi-line control flow body must have braces.
			s = """
					text
					""";
		System.out.println(s);
	}
}
// === end ===

// === case: missing_braces_text_block_body_with_quote_in_content ===
class InputControlFlowBracesMissingBracesTextBlockBodyWithQuoteInContentSliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) // violation: Multi-line control flow body must have braces.
			s = """
					a " b
					""";
		System.out.println(s);
	}
}
// === end ===