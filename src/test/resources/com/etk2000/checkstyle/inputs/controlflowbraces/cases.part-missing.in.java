package com.etk2000.checkstyle.inputs.controlflowbraces;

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
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesMissingBracesIfKeywordLineUnterminatedBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* multi // violation: Multi-line control flow body must have braces.
		   line */
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_after_body_terminator ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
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

// === case: missing_braces_while_with_braced_do_while ===
class InputControlFlowBracesMissingBracesWhileWithBracedDoWhileSliceViolation {
	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			do {
				System.out.println(x);
				System.out.println(-x);
			}
			while (x > 0);
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_while_with_braced_if_else ===
class InputControlFlowBracesMissingBracesWhileWithBracedIfElseSliceViolation {
	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			}
			else {
				System.out.println(0);
				System.out.println(1);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_while_with_braced_if_else_block_comment ===
class InputControlFlowBracesMissingBracesWhileWithBracedIfElseBlockCommentSliceViolation {
	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			if (x > 0) {
				System.out.println(x);
				System.out.println(-x);
			} /* trailing note */
			else {
				System.out.println(0);
				System.out.println(1);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_while_with_braced_synchronized ===
class InputControlFlowBracesMissingBracesWhileWithBracedSynchronizedSliceViolation {
	void m(boolean cond, int x, Object lock) {
		while (cond) // violation: Multi-line control flow body must have braces.
			synchronized (lock) {
				System.out.println(x);
				System.out.println(-x);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_while_with_braced_try_catch ===
class InputControlFlowBracesMissingBracesWhileWithBracedTryCatchSliceViolation {
	void m(boolean cond, int x) {
		while (cond) // violation: Multi-line control flow body must have braces.
			try {
				System.out.println(x);
				System.out.println(-x);
			}
			catch (RuntimeException e) {
				System.out.println(e);
				System.out.println(x);
			}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_while_with_if ===
class InputControlFlowBracesMissingBracesWhileWithIfSliceViolation {
	void m(int x) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
	}
}
// === end ===

// === case: missing_braces_while_with_if_else ===
class InputControlFlowBracesMissingBracesWhileWithIfElseSliceViolation {
	void m(int x) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
			else
				x = 0;
	}
}
// === end ===

// === case: missing_braces_while_with_if_else_word_in_string ===
class InputControlFlowBracesMissingBracesWhileWithIfElseWordInStringSliceViolation {
	void m(int x, String s) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				s = "a; else b";
			else
				s = "c";
	}
}
// === end ===

// === case: missing_braces_while_with_if_then_else_prefixed_identifier ===
class InputControlFlowBracesMissingBracesWhileWithIfThenElsePrefixedIdentifierSliceViolation {
	void m(int x, boolean elseFlag) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
		elseFlag = false;
	}
}
// === end ===

// === case: missing_braces_while_with_if_then_else_supplementary_identifier ===
class InputControlFlowBracesMissingBracesWhileWithIfThenElseSupplementaryIdentifierSliceViolation {
	void m(int x, boolean else𝐀) {
		while (x > 0) // violation: Multi-line control flow body must have braces.
			if (x > 5)
				--x;
		else𝐀 = false;
	}
}
// === end ===

// === case: missing_braces_while_with_label_on_own_line ===
class InputControlFlowBracesMissingBracesWhileWithLabelOnOwnLineSliceViolation {
	void m(boolean c, int x) {
		while (c) // violation: Multi-line control flow body must have braces.
			loop:
			for (var i = 0; i < 2; ++i) {
				System.out.println(i);
				break loop;
			}
		System.out.println(x);
	}
}
// === end ===

// === case: missing_braces_while_with_labeled_for_then_trailing_stmt ===
class InputControlFlowBracesMissingBracesWhileWithLabeledForThenTrailingStmtSliceViolation {
	void m(boolean c, int x) {
		while (c) // violation: Multi-line control flow body must have braces.
			loop: for (var i = 0; i < 2; ++i) {
				System.out.println(i);
				break loop;
			}
		System.out.println(x);
	}
}
// === end ===

// === case: missing_braces_while_with_stacked_labels ===
class InputControlFlowBracesMissingBracesWhileWithStackedLabelsSliceViolation {
	void m(boolean c, int x) {
		while (c) // violation: Multi-line control flow body must have braces.
			outer: inner: for (var i = 0; i < 2; ++i) {
				System.out.println(i);
				break outer;
			}
		System.out.println(x);
	}
}
// === end ===

// === case: missing_braces_while_with_supplementary_label ===
class InputControlFlowBracesMissingBracesWhileWithSupplementaryLabelSliceViolation {
	void m(boolean c, int x) {
		while (c) // violation: Multi-line control flow body must have braces.
			loop𝐀: for (var i = 0; i < 2; ++i) {
				System.out.println(i);
				break loop𝐀;
			}
		System.out.println(x);
	}
}
// === end ===