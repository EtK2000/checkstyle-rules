package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: header_block_comment_after_last_line ===
class InputControlFlowBracesHeaderBlockCommentAfterLastLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) /* why */ {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_after_body ===
class InputControlFlowBracesHeaderCommentAfterBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			x = x
					+ 1; // note
		}
	}
}
// === end ===

// === case: header_comment_closing_on_last_line ===
class InputControlFlowBracesHeaderCommentClosingOnLastLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a /* it's
				fine */ && b) { // why
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_line_before_body ===
class InputControlFlowBracesHeaderCommentLineBeforeBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			// why
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_line_inside_header ===
class InputControlFlowBracesHeaderCommentLineInsideHeaderSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				// both
				&& b) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_on_keyword_line ===
class InputControlFlowBracesHeaderCommentOnKeywordLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // first
				&& b) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_open_after_body ===
class InputControlFlowBracesHeaderCommentOpenAfterBodySliceViolation {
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

// === case: header_comment_open_after_earlier_opener_in_string ===
class InputControlFlowBracesHeaderCommentOpenAfterEarlierOpenerInStringSliceViolation {
	void m(boolean a, boolean b, String s, int x) {
		if (a
				&& s.equals("/*") /* x */ && b) { /* why
				   so */
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_open_after_else ===
class InputControlFlowBracesHeaderCommentOpenAfterElseSliceViolation {
	void m(boolean a, int x) {
		if (a)
			--x;
		else { /* why
		   so */
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_comment_open_after_header ===
class InputControlFlowBracesHeaderCommentOpenAfterHeaderSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) { /* why
				   so */
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_continuation_at_body_indent ===
class InputControlFlowBracesHeaderContinuationAtBodyIndentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
			&& b) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_continuation_at_statement_indent ===
class InputControlFlowBracesHeaderContinuationAtStatementIndentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
		&& b) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_directives_stay_on_their_lines ===
class InputControlFlowBracesHeaderDirectivesStayOnTheirLinesSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // NOSONAR
				&& b) { // NOPMD
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_harmless_escape_in_comment ===
class InputControlFlowBracesHeaderHarmlessEscapeInCommentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) { // guard \u002a\u002f
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_line_comment_after_last_line ===
class InputControlFlowBracesHeaderLineCommentAfterLastLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) { // why
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_body_then_arm_close ===
class InputControlFlowBracesHeaderMissingBracesBodyThenArmCloseSliceViolation {
	void m(boolean b, boolean c, int x, int[] values) {
		switch (x) {
			case 1 -> {
				log();
				if (b
						&& c) {
					for (var value : values)
						use(value);
				}
			}
			default -> done();
		}
	}
}
// === end ===

// === case: header_missing_braces_body_then_block_close ===
class InputControlFlowBracesHeaderMissingBracesBodyThenBlockCloseSliceViolation {
	void m(boolean a, boolean b, boolean c, int[] values) {
		if (a) {
			log();
			if (b
					&& c) {
				for (var value : values)
					use(value);
			}
		}
	}
}
// === end ===

// === case: header_missing_braces_body_then_lambda_close ===
class InputControlFlowBracesHeaderMissingBracesBodyThenLambdaCloseSliceViolation {
	void m(boolean b, boolean c, int[] values) {
		run(() -> {
			log();
			if (b
					&& c) {
				for (var value : values)
					use(value);
			}
		});
	}
}
// === end ===

// === case: header_missing_braces_braced_inner_body_then_statement ===
class InputControlFlowBracesHeaderMissingBracesBracedInnerBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			for (var i = 0; i < x; ++i) {
				use(i);
				use(x);
			}
		}
		use(x);
	}
}
// === end ===

// === case: header_missing_braces_cuddled_else_if ===
class InputControlFlowBracesHeaderMissingBracesCuddledElseIfSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a) {
			--x;
			++x;
		} else if (b
				&& c) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_dangling_else_stays_inside ===
class InputControlFlowBracesHeaderMissingBracesDanglingElseStaysInsideSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a
				&& b) {
			if (c)
				--x;
			else
				++x;
		}
	}
}
// === end ===

// === case: header_missing_braces_do_while_body ===
class InputControlFlowBracesHeaderMissingBracesDoWhileBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			do --x;
			while (x > 0);
		}
	}
}
// === end ===

// === case: header_missing_braces_else_body ===
class InputControlFlowBracesHeaderMissingBracesElseBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
		else {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_else_if_then_else ===
class InputControlFlowBracesHeaderMissingBracesElseIfThenElseSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else if (b
				&& c) {
			x = x
					+ 1;
		}
		else
			++x;
	}
}
// === end ===

// === case: header_missing_braces_for_classic ===
class InputControlFlowBracesHeaderMissingBracesForClassicSliceViolation {
	void m(int x) {
		for (var i = 0;
				i < x;
				++i) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_for_each ===
class InputControlFlowBracesHeaderMissingBracesForEachSliceViolation {
	void m(int[] values, int x) {
		for (var value
				: values) {
			x = x
					+ value;
		}
	}
}
// === end ===

// === case: header_missing_braces_for_each_array_initializer ===
class InputControlFlowBracesHeaderMissingBracesForEachArrayInitializerSliceViolation {
	void m(int x) {
		for (var value : new int[]{
				1, 2
		}) {
			x = x
					+ value;
		}
	}
}
// === end ===

// === case: header_missing_braces_if_block_lambda_condition ===
class InputControlFlowBracesHeaderMissingBracesIfBlockLambdaConditionSliceViolation {
	void m(int x) {
		if (check(() -> {
			use(1);
			return true;
		})) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_if_call_arguments ===
class InputControlFlowBracesHeaderMissingBracesIfCallArgumentsSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (check(
				a, b
		)) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_if_call_body ===
class InputControlFlowBracesHeaderMissingBracesIfCallBodySliceViolation {
	Object m(Object first, int column, boolean b) {
		if (first != null && column > 0
				&& b) {
			return build(
					first, column
			);
		}
		return null;
	}
}
// === end ===

// === case: header_missing_braces_if_close_paren_on_own_line ===
class InputControlFlowBracesHeaderMissingBracesIfCloseParenOnOwnLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b
		) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_if_split_at_dot ===
class InputControlFlowBracesHeaderMissingBracesIfSplitAtDotSliceViolation {
	void m(String s, int x) {
		if (s
				.isEmpty()) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_if_text_block_condition ===
class InputControlFlowBracesHeaderMissingBracesIfTextBlockConditionSliceViolation {
	void m(boolean a, String s, int x) {
		if (a
				&& s.equals("""
						text
						""")) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_labeled_while ===
class InputControlFlowBracesHeaderMissingBracesLabeledWhileSliceViolation {
	void m(boolean a, int x) {
		outer: while (a
				&& x > 0) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_missing_braces_loop_body_then_else ===
class InputControlFlowBracesHeaderMissingBracesLoopBodyThenElseSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			for (var i = 0; i < x; ++i)
				--x;
		}
		else
			++x;
	}
}
// === end ===

// === case: header_missing_braces_nested_headers ===
class InputControlFlowBracesHeaderMissingBracesNestedHeadersSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a
				&& b) {
			if (b
					&& c) {
				x = x
						+ 1;
			}
		}
	}
}
// === end ===

// === case: header_missing_braces_second_keyword_on_last_line ===
class InputControlFlowBracesHeaderMissingBracesSecondKeywordOnLastLineSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a
				&& b) {
			if (c) {
				x = x
						+ 1;
			}
		}
	}
}
// === end ===

// === case: header_missing_braces_switch_body_then_statement ===
class InputControlFlowBracesHeaderMissingBracesSwitchBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			log();
		else if (b
				&& c) {
			switch (x) {
				case 1 -> use(x);
				default -> log();
			}
		}
		done();
	}
}
// === end ===

// === case: header_missing_braces_synchronized_body_then_statement ===
class InputControlFlowBracesHeaderMissingBracesSynchronizedBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, boolean c, Object lock) {
		if (a)
			log();
		else if (b
				&& c) {
			synchronized (lock) {
				log();
				more();
			}
		}
		done();
	}
}
// === end ===

// === case: header_missing_braces_text_block_body ===
class InputControlFlowBracesHeaderMissingBracesTextBlockBodySliceViolation {
	void m(boolean a, boolean b, String s) {
		if (a
				&& b) {
			s = """
					text
					""";
		}
	}
}
// === end ===

// === case: header_missing_braces_try_body_then_statement ===
class InputControlFlowBracesHeaderMissingBracesTryBodyThenStatementSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			log();
		else if (b
				&& c) {
			try (var r = open()) {
				use(r);
				more();
			}
		}
		done();
	}
}
// === end ===

// === case: header_missing_braces_while ===
class InputControlFlowBracesHeaderMissingBracesWhileSliceViolation {
	void m(boolean a, int x) {
		while (a
				&& x > 0) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_multi_line_comment_before_body ===
class InputControlFlowBracesHeaderMultiLineCommentBeforeBodySliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			/* why
			   so */
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_slashes_in_string_on_last_line ===
class InputControlFlowBracesHeaderSlashesInStringOnLastLineSliceViolation {
	void m(boolean a, String s, int x) {
		if (a
				&& s.equals("//")) {
			x = x
					+ 1;
		}
	}
}
// === end ===

// === case: header_unnecessary_braces_block_comment_on_brace ===
class InputControlFlowBracesHeaderUnnecessaryBracesBlockCommentOnBraceSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) /* guard */
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_block_lambda_condition ===
class InputControlFlowBracesHeaderUnnecessaryBracesBlockLambdaConditionSliceViolation {
	void m(int x) {
		if (check(() -> {
			use(1);
			return true;
		}))
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_body_on_brace_line ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesHeaderUnnecessaryBracesBodyOnBraceLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) { --x;
		}
	}
}
// === end ===

// === case: header_unnecessary_braces_brace_in_keyword_line_comment ===
class InputControlFlowBracesHeaderUnnecessaryBracesBraceInKeywordLineCommentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // {
				&& b)
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_close_brace_cuddled ===
class InputControlFlowBracesHeaderUnnecessaryBracesCloseBraceCuddledSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) {
			do --x;
			while (x > 0);
		}
	}
}
// === end ===

// === case: header_unnecessary_braces_close_paren_on_own_line ===
class InputControlFlowBracesHeaderUnnecessaryBracesCloseParenOnOwnLineSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b
		)
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_else_if_then_else ===
class InputControlFlowBracesHeaderUnnecessaryBracesElseIfThenElseSliceViolation {
	void m(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else if (b
				&& c)
			++x;
		else
			x = 0;
	}
}
// === end ===

// === case: header_unnecessary_braces_for ===
class InputControlFlowBracesHeaderUnnecessaryBracesForSliceViolation {
	void m(int x) {
		for (var i = 0;
				i < x; ++i)
			use(i);
	}
}
// === end ===

// === case: header_unnecessary_braces_for_each ===
class InputControlFlowBracesHeaderUnnecessaryBracesForEachSliceViolation {
	void m(int[] values) {
		for (var value
				: values)
			use(value);
	}
}
// === end ===

// === case: header_unnecessary_braces_line_comment_on_brace ===
class InputControlFlowBracesHeaderUnnecessaryBracesLineCommentOnBraceSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a
				&& b) // guard
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_text_block_condition ===
class InputControlFlowBracesHeaderUnnecessaryBracesTextBlockConditionSliceViolation {
	void m(boolean a, String s, int x) {
		if (a
				&& s.equals("""
						text
						"""))
			--x;
	}
}
// === end ===

// === case: header_unnecessary_braces_while ===
class InputControlFlowBracesHeaderUnnecessaryBracesWhileSliceViolation {
	void m(boolean a, int x) {
		while (a
				&& x > 0)
			--x;
	}
}
// === end ===