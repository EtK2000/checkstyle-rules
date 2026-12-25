package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: one_liner_after_block_comment_close_reading_do ===
class InputControlFlowBracesOneLinerAfterBlockCommentCloseReadingDoSliceViolation {
	void m(int x) {
		/* note:
		do the decrement */ if (x > 0)
			--x;
	}
}
// === end ===

// === case: one_liner_after_comment_below_statement_keeps_comment ===
class InputControlFlowBracesOneLinerAfterCommentBelowStatementKeepsCommentSliceViolation {
	void m(int x) {
		a();
		/* note */ if (x > 0)
			b();
	}
}
// === end ===

// === case: one_liner_after_statement_body_spanning_lines ===
class InputControlFlowBracesOneLinerAfterStatementBodySpanningLinesSliceViolation {
	void m(boolean flag) {
		a();
		if (flag) {
			b(
					1
			);
		}
	}
}
// === end ===

// === case: one_liner_after_statement_comment_open_after_body ===
class InputControlFlowBracesOneLinerAfterStatementCommentOpenAfterBodySliceViolation {
	void m(boolean flag) {
		a();
		if (flag) {
			b(
					1
			); /* a
				b */
		}
	}
}
// === end ===

// === case: one_liner_after_statement_for ===
class InputControlFlowBracesOneLinerAfterStatementForSliceViolation {
	void m() {
		a();
		for (var i = 0; i < 10; ++i)
			b(i);
	}
}
// === end ===

// === case: one_liner_after_statement_if ===
class InputControlFlowBracesOneLinerAfterStatementIfSliceViolation {
	void m(boolean flag) {
		a();
		if (flag)
			b();
	}
}
// === end ===

// === case: one_liner_after_statement_labeled_for ===
class InputControlFlowBracesOneLinerAfterStatementLabeledForSliceViolation {
	void m() {
		a();
		outer: for (var i = 0; i < 10; ++i)
			b(i);
	}
}
// === end ===

// === case: one_liner_after_statement_spanning_lines ===
class InputControlFlowBracesOneLinerAfterStatementSpanningLinesSliceViolation {
	void m(boolean flag) {
		a(
				1
		);
		if (flag)
			b();
	}
}
// === end ===

// === case: one_liner_after_statement_while ===
class InputControlFlowBracesOneLinerAfterStatementWhileSliceViolation {
	void m(boolean flag) {
		a();
		while (flag)
			b();
	}
}
// === end ===

// === case: one_liner_body_spanning_lines ===
class InputControlFlowBracesOneLinerBodySpanningLinesSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (var i = 0; i < 10; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: one_liner_comment_open_after_next_statement ===
class InputControlFlowBracesOneLinerCommentOpenAfterNextStatementSliceViolation {
	void m(int x, int[] values) {
		if (x > 0) {
			for (var value : values)
				use(value);
		}
		done(); /* a
			b */
	}
}
// === end ===

// === case: one_liner_comments_and_header_braces ===
class InputControlFlowBracesOneLinerCommentsAndHeaderBracesSliceViolation {
	void m(int x) {
		for (var s : new String[]{"a"})
			System.out.println(s);
		if (x > 0) /* pre */
			--x;
		if (x > 1)
			--x; // note
		if (x > 2)
			--x; /* note */
		if (x > 3)
			--x;
		++x;
	}
}
// === end ===

// === case: one_liner_cuddled_else ===
class InputControlFlowBracesOneLinerCuddledElseSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		} else
			--x;
	}
}
// === end ===

// === case: one_liner_do_while_body ===
class InputControlFlowBracesOneLinerDoWhileBodySliceViolation {
	private InputControlFlowBracesOneLinerDoWhileBodySliceViolation helper() {
		return this;
	}

	void m(int x) {
		if (x > 0) {
			do
				x = helper().value();
			while (x > 0);
		}
	}

	private int value() {
		return 0;
	}
}
// === end ===

// === case: one_liner_dotted_continuation_body ===
// imports: java.util.List
class InputControlFlowBracesOneLinerDottedContinuationBodySliceViolation {
	void m(int x, List<Integer> list) {
		if (x > 0) {
			list
					.add(1);
		}
	}
}
// === end ===

// === case: one_liner_else_if_multi_line_body_then_statement ===
class InputControlFlowBracesOneLinerElseIfMultiLineBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, int[] values) {
		if (a)
			log();
		else if (b) {
			for (var value : values)
				use(value);
		}
		done();
	}
}
// === end ===

// === case: one_liner_else_if_return_spanning_lines_then_statement ===
class InputControlFlowBracesOneLinerElseIfReturnSpanningLinesThenStatementSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			log();
		else if (b) {
			return f(
					1
			);
		}
		g();
	}
}
// === end ===

// === case: one_liner_else_if_return_then_statement ===
class InputControlFlowBracesOneLinerElseIfReturnThenStatementSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			log();
		else if (b)
			return;
		done();
	}
}
// === end ===

// === case: one_liner_else_text_block_blank_line ===
class InputControlFlowBracesOneLinerElseTextBlockBlankLineSliceViolation {
	private boolean a;
	private String s;

	private void b() { }

	void m() {
		if (a)
			b();
		else {
			s = """

					t
					""";
		}
	}
}
// === end ===

// === case: one_liner_else_with_trailing_statement ===
class InputControlFlowBracesOneLinerElseWithTrailingStatementSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
		else {
			for (var i = 0; i < 2; ++i)
				--x;
		}
		System.out.println(x);
	}
}
// === end ===

// === case: one_liner_for_loop ===
class InputControlFlowBracesOneLinerForLoopSliceViolation {
	void m() {
		for (int i = 0; i < 10; ++i)
			System.out.println(i);
	}
}
// === end ===

// === case: one_liner_if_comment_before_else ===
class InputControlFlowBracesOneLinerIfCommentBeforeElseSliceViolation {
	void m(int x) {
		if (x > 0)
			--x; /* why */
		else
			++x;
	}
}
// === end ===

// === case: one_liner_if_else_if_same_line ===
class InputControlFlowBracesOneLinerIfElseIfSameLineSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else if (x < 0)
			++x;
	}
}
// === end ===

// === case: one_liner_if_else_same_line ===
class InputControlFlowBracesOneLinerIfElseSameLineSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else
			++x;
	}
}
// === end ===

// === case: one_liner_if_statement ===
class InputControlFlowBracesOneLinerIfStatementSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
	}
}
// === end ===

// === case: one_liner_if_with_else_on_next_line ===
class InputControlFlowBracesOneLinerIfWithElseOnNextLineSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
		else
			++x;
	}
}
// === end ===

// === case: one_liner_lambda_block_body ===
class InputControlFlowBracesOneLinerLambdaBlockBodySliceViolation {
	private static void run(Runnable action) {
		action.run();
	}

	void m(int x) {
		if (x > 0) {
			run(() -> {
				System.out.println(x);

				System.out.println(-x);
			});
		}
	}
}
// === end ===

// === case: one_liner_last_else_multi_line_body_then_statement ===
class InputControlFlowBracesOneLinerLastElseMultiLineBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, int[] values) {
		if (a)
			log();
		else if (b)
			done();
		else {
			for (var value : values)
				use(value);
		}
		done();
	}
}
// === end ===

// === case: one_liner_multi_line_body_then_block_close ===
class InputControlFlowBracesOneLinerMultiLineBodyThenBlockCloseSliceViolation {
	void m(boolean a, boolean b, int[] values) {
		if (a) {
			log();
			if (b) {
				for (var value : values)
					use(value);
			}
		}
	}
}
// === end ===

// === case: one_liner_multi_line_body_then_else ===
class InputControlFlowBracesOneLinerMultiLineBodyThenElseSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (var i = 0; i < 2; ++i)
				--x;
		}
		else {
			++x;
			System.out.println(x);
		}
	}
}
// === end ===

// === case: one_liner_multi_line_body_then_statement ===
class InputControlFlowBracesOneLinerMultiLineBodyThenStatementSliceViolation {
	private static void log(int value) {
		System.out.println(value);
	}

	private static void run(Runnable action) {
		action.run();
	}

	void m(int x) {
		if (x > 0) {
			run(() -> {
				log(x);
			});
		}
		log(-x);
	}
}
// === end ===

// === case: one_liner_multi_line_body_unterminated_block_comment ===
class InputControlFlowBracesOneLinerMultiLineBodyUnterminatedBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) {
			x = x
					+ 1; /* multi
					       line */
		}
		System.out.println(x);
	}
}
// === end ===

// === case: one_liner_multiline_header_after_statement ===
class InputControlFlowBracesOneLinerMultilineHeaderAfterStatementSliceViolation {
	void m(boolean a, boolean b, int x) {
		use(x);
		if (a
				&& b)
			--x;
	}
}
// === end ===

// === case: one_liner_multiline_header_block_comment_before_body ===
class InputControlFlowBracesOneLinerMultilineHeaderBlockCommentBeforeBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) /* pre */
			--x;
	}
}
// === end ===

// === case: one_liner_multiline_header_body_spanning_lines ===
class InputControlFlowBracesOneLinerMultilineHeaderBodySpanningLinesSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			check(
					x
			);
		}
	}
}
// === end ===

// === case: one_liner_multiline_header_close_paren_on_own_line ===
class InputControlFlowBracesOneLinerMultilineHeaderCloseParenOnOwnLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b
		)
			--x;
	}
}
// === end ===

// === case: one_liner_multiline_header_comment_before_else ===
class InputControlFlowBracesOneLinerMultilineHeaderCommentBeforeElseSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x; /* why */
		else
			++x;
	}
}
// === end ===

// === case: one_liner_multiline_header_comment_open_after_body ===
class InputControlFlowBracesOneLinerMultilineHeaderCommentOpenAfterBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			x = x
					+ 1; /* multi
					       line */
		}
	}
}
// === end ===

// === case: one_liner_multiline_header_do_while ===
class InputControlFlowBracesOneLinerMultilineHeaderDoWhileSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			do --x;
			while (x > 0);
		}
	}
}
// === end ===

// === case: one_liner_multiline_header_else_if ===
class InputControlFlowBracesOneLinerMultilineHeaderElseIfSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else if (b
				&& c)
			++x;
	}
}
// === end ===

// === case: one_liner_multiline_header_else_next_line ===
class InputControlFlowBracesOneLinerMultilineHeaderElseNextLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
		else
			++x;
	}
}
// === end ===

// === case: one_liner_multiline_header_else_same_line ===
class InputControlFlowBracesOneLinerMultilineHeaderElseSameLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
		else
			++x;
	}
}
// === end ===

// === case: one_liner_multiline_header_for ===
class InputControlFlowBracesOneLinerMultilineHeaderForSliceViolation {
	void m(int[] values, int x) {
		for (var i = 0;
				i < values.length; ++i)
			x += values[i];
	}
}
// === end ===

// === case: one_liner_multiline_header_for_each ===
class InputControlFlowBracesOneLinerMultilineHeaderForEachSliceViolation {
	void m(int[] values, int x) {
		for (var value
				: values)
			x += value;
	}
}
// === end ===

// === case: one_liner_multiline_header_if ===
class InputControlFlowBracesOneLinerMultilineHeaderIfSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
	}
}
// === end ===

// === case: one_liner_multiline_header_nested_body_then_statement ===
class InputControlFlowBracesOneLinerMultilineHeaderNestedBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, boolean c, int[] values) {
		if (a)
			log();
		else if (b
				&& c) {
			for (var value : values)
				use(value);
		}
		done();
	}
}
// === end ===

// === case: one_liner_multiline_header_nested_if ===
class InputControlFlowBracesOneLinerMultilineHeaderNestedIfSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a
				&& b) {
			if (c)
				--x;
		}
	}
}
// === end ===

// === case: one_liner_multiline_header_nested_labeled_while ===
class InputControlFlowBracesOneLinerMultilineHeaderNestedLabeledWhileSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			outer: while (x > 0)
				--x;
		}
	}
}
// === end ===

// === case: one_liner_multiline_header_second_statement ===
class InputControlFlowBracesOneLinerMultilineHeaderSecondStatementSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
		++x;
	}
}
// === end ===

// === case: one_liner_multiline_header_supplementary_char ===
class InputControlFlowBracesOneLinerMultilineHeaderSupplementaryCharSliceViolation {
	void m(boolean a, int 𝐀) {
		if (a
				&& 𝐀 > 0)
			--𝐀;
	}
}
// === end ===

// === case: one_liner_multiline_header_text_block_condition ===
class InputControlFlowBracesOneLinerMultilineHeaderTextBlockConditionSliceViolation {
	void m(boolean a, String s, int x) {
		if (a
				&& s.equals("""
						text
						"""))
			--x;
	}
}
// === end ===

// === case: one_liner_multiline_header_trailing_comment ===
class InputControlFlowBracesOneLinerMultilineHeaderTrailingCommentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x; // note
	}
}
// === end ===

// === case: one_liner_multiline_header_while ===
class InputControlFlowBracesOneLinerMultilineHeaderWhileSliceViolation {
	void m(boolean a, int x) {
		while (a
				&& x > 0)
			--x;
	}
}
// === end ===

// === case: one_liner_nested_for ===
class InputControlFlowBracesOneLinerNestedForSliceViolation {
	void m() {
		for (var i = 0; i < 3; ++i) {
			for (var j = 0; j < 3; ++j)
				System.out.println(i + j);
		}
	}
}
// === end ===

// === case: one_liner_nested_if ===
class InputControlFlowBracesOneLinerNestedIfSliceViolation {
	void m(int x) {
		if (x > 0) {
			if (x > 5)
				--x;
		}
	}
}
// === end ===

// === case: one_liner_nested_if_with_else ===
class InputControlFlowBracesOneLinerNestedIfWithElseSliceViolation {
	void m(int x) {
		if (x > 0) {
			if (x > 5)
				--x;
			else
				++x;
		}
	}
}
// === end ===

// === case: one_liner_return_then_block_close ===
class InputControlFlowBracesOneLinerReturnThenBlockCloseSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			log();
			if (b)
				return;
		}
		done();
	}
}
// === end ===

// === case: one_liner_semicolon_on_next_line ===
class InputControlFlowBracesOneLinerSemicolonOnNextLineSliceViolation {
	void m(int x) {
		if (x > 0) {
			System.out.println(x)
					;
		}
	}
}
// === end ===

// === case: one_liner_statement_kinds ===
class InputControlFlowBracesOneLinerStatementKindsSliceViolation {
	void m(int x) {
		int[] arr = {1, 2};
		var name = "a";
		if (x > 0)
			return;
		if (x < 0)
			throw new IllegalStateException();
		if (x > 5)
			arr = new int[]{3, 4};
		if (x > 6)
			name = ";";
		if (x > 7)
			System.out.println(/* ; */ name + arr.length);
		while (x > 8)
			break;
		for (var i = 0; i < x; ++i)
			continue;
	}
}
// === end ===

// === case: one_liner_supplementary_char ===
class InputControlFlowBracesOneLinerSupplementaryCharSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0)
			System.out.println(𝐀);
	}
}
// === end ===

// === case: one_liner_supplementary_char_before_else ===
class InputControlFlowBracesOneLinerSupplementaryCharBeforeElseSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0)
			--𝐀;
		else
			++𝐀;
	}
}
// === end ===

// === case: one_liner_switch_body ===
class InputControlFlowBracesOneLinerSwitchBodySliceViolation {
	void m(int x) {
		if (x > 0) {
			switch (x) {
				case 1 -> System.out.println(1);
				default -> System.out.println(x);
			}
		}
	}
}
// === end ===

// === case: one_liner_tab_after_keyword ===
class InputControlFlowBracesOneLinerTabAfterKeywordSliceViolation {
	void m(int x) {
		if	(x > 0)
			--x;
	}
}
// === end ===

// === case: one_liner_text_block_body ===
class InputControlFlowBracesOneLinerTextBlockBodySliceViolation {
	void m(int x) {
		var s = "";
		if (x > 0) {
			s = """
					text
					""";
		}
		System.out.println(s);
	}
}
// === end ===

// === case: one_liner_try_body ===
class InputControlFlowBracesOneLinerTryBodySliceViolation {
	void m(int x) {
		if (x > 0) {
			try {
				System.out.println(x);
			}
			finally {
				System.out.println(-x);
			}
		}
	}
}
// === end ===

// === case: one_liner_under_while_multi_line_body_then_statement ===
class InputControlFlowBracesOneLinerUnderWhileMultiLineBodyThenStatementSliceViolation {
	void m(boolean b, boolean c, int[] values) {
		while (c) {
			if (b) {
				for (var value : values)
					use(value);
			}
		}
		done();
	}
}
// === end ===

// === case: one_liner_while_loop ===
class InputControlFlowBracesOneLinerWhileLoopSliceViolation {
	void m(int x) {
		while (x > 0)
			--x;
	}
}
// === end ===