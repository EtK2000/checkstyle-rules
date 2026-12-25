package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: close_brace_comment_directive ===
class InputControlFlowBracesCloseBraceCommentDirectiveSliceViolation {
	void m(int x) {
		if (x > 0)
			use(x);
			/* NOSONAR */
	}
}
// === end ===

// === case: close_brace_comment_every_keyword ===
class InputControlFlowBracesCloseBraceCommentEveryKeywordSliceViolation {
	void elseIf(boolean a, boolean b, int x) {
		if (a)
			--x;
		else if (b)
			++x;
			/* d */
		else
			x = 0;
	}

	void forEachLoop(int[] values) {
		for (var value : values)
			use(value);
			/* d */
	}

	void forLoop(int x) {
		for (var i = 0; i < x; ++i)
			use(i);
			/* d */
	}

	void whileLoop(int x) {
		while (x > 0)
			--x;
			/* d */
	}
}
// === end ===

// === case: close_brace_comment_harmless_escape ===
class InputControlFlowBracesCloseBraceCommentHarmlessEscapeSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
			/* d \u0041 */
	}
}
// === end ===

// === case: close_brace_comment_inside_added_braces ===
class InputControlFlowBracesCloseBraceCommentInsideAddedBracesSliceViolation {
	void doLoop(int x) {
		do {
			if (x > 5)
				--x;
				/* d */
		} while (x > 0);
	}

	void elseBody(boolean a, int[] values) {
		if (a)
			log();
		else {
			for (var value : values)
				use(value);
				/* d */
		}
	}

	void elseIf(boolean a, boolean b, int x) {
		if (a)
			log();
		else if (b) {
			while (x > 0)
				--x;
				/* d */
		}
	}

	void forEachLoop(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
				/* d */
		}
	}

	void forLoop(int x) {
		for (var i = 0; i < x; ++i) {
			if (i > 5)
				use(i);
				/* d */
		}
	}

	void ifBody(boolean a, int[] values) {
		if (a) {
			for (var value : values)
				use(value);
				/* d */
		}
	}

	void whileLoop(int x) {
		while (next(x)) {
			if (x > 0)
				use(x);
				/* d */
		}
	}
}
// === end ===

// === case: close_brace_comment_kinds ===
class InputControlFlowBracesCloseBraceCommentKindsSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
			/** d */
		if (x > 1)
			--x;
			/* a */ /* b */
		if (x > 2)
			--x; // n
			/* d */
		if (x > 3)
			--x; /* a
				b */ /* c */
	}
}
// === end ===

// === case: close_brace_comment_multiline_headers ===
class InputControlFlowBracesCloseBraceCommentMultilineHeadersSliceViolation {
	void elseIf(boolean a, boolean b, boolean c, int x) {
		if (a
				&& b)
			--x;
			/* d */
		else if (b
				&& c)
			++x;
			/* e */
	}

	void forEachLoop(int[] values) {
		for (var value
				: values)
			use(value);
			/* d */
	}

	void forLoop(int x) {
		for (var i = 0;
				i < x; ++i)
			use(i);
			/* d */
	}

	void whileLoop(boolean a, int x) {
		while (a
				&& x > 0)
			--x;
			/* d */
	}
}
// === end ===

// === case: close_brace_comment_nested_parents ===
class InputControlFlowBracesCloseBraceCommentNestedParentsSliceViolation {
	void m(boolean a, int x, int[] values) {
		if (a) {
			for (var value : values) {
				while (next(x)) {
					if (value > 0)
						use(value);
						/* d */
				}
			}
		}
		done();
	}
}
// === end ===

// === case: close_brace_comment_one_liner_parent ===
class InputControlFlowBracesCloseBraceCommentOneLinerParentSliceViolation {
	void m(boolean a, int[] values) {
		if (a) {
			for (var value : values)
				use(value);
				/* d */
		}
	}
}
// === end ===

// === case: close_brace_comment_supplementary_and_tab ===
class InputControlFlowBracesCloseBraceCommentSupplementaryAndTabSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0)
			--𝐀;
			/* 𝐁 */
		use(𝐀);
	}
}
// === end ===

// === case: close_brace_comment_then_code ===
class InputControlFlowBracesCloseBraceCommentThenCodeSliceViolation {
	void m(int x) {
		if (x > 0)
			--x;
			/* d */
		else {
			++x;
			use(x);
		}
		if (x > 1)
			--x;
			/* d */
		use(x);
		if (x > 2)
			--x;
			/* d */
		// end
		if (x > 3)
			--x; /* a
				b */
		else {
			++x;
			use(x);
		}
	}
}
// === end ===

// === case: close_brace_comment_then_code_after_added_braces ===
class InputControlFlowBracesCloseBraceCommentThenCodeAfterAddedBracesSliceViolation {
	void afterBrace(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
				/* d */
			// end
		}
	}

	void aheadOfComment(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
				/* d */
		}
		// then
		done();
	}

	void aheadOfElse(boolean a, int[] values) {
		if (a) {
			for (var value : values)
				use(value);
				/* d */
		}
		else
			log();
	}
}
// === end ===

// === case: comment_line_below_body ===
class InputControlFlowBracesCommentLineBelowBodySliceViolation {
	void blankLineInComment(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
				/* a

b */
		}
		done();
	}

	void closingOnNextStatement(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
		}
				/* next
		step */ done();
	}

	void deeperThanKeyword(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
				// kept
				/* also
					kept */
		}
		done();
	}

	void pastBlankLine(int[] values) {
		for (var value : values) {
			if (value > 0)
				use(value);
		}

			// apart
		done();
	}

	void withNextStatement(int kind, int[] values) {
		switch (kind) {
			case 1: for (var value : values) {
					if (value > 0)
						use(value);
			}
				// then
				done();
			case 2:
				done();
				done();
		}
	}
}
// === end ===

// === case: comment_line_below_body_directive ===
class InputControlFlowBracesCommentLineBelowBodyDirectiveSliceViolation {
	void fallThrough(int kind, int[] values) {
		switch (kind) {
			case 1: for (var value : values) {
					if (value > 0)
						use(value);
				// kept
			}
				// fall through
			case 2:
				done();
				done();
		}
	}

	void oneLiner(int[] values) {
		if (values != null) {
			for (var value : values)
				use(value);
		}
			/* why */ // NOSONAR
			// left
		done();
	}
}
// === end ===

// === case: comment_open_after_body_every_keyword ===
class InputControlFlowBracesCommentOpenAfterBodyEveryKeywordSliceViolation {
	void elseBody(boolean a, int x) {
		if (a)
			log();
		else {
			x = x
					+ 1; /* a
						b */
		}
	}

	void forEachLoop(int[] values, int x) {
		for (var value : values) {
			x = x
					+ value; /* a
						b */
		}
	}

	void forLoop(int x) {
		for (var i = 0; i < 9; ++i) {
			x = x
					+ i; /* a
						b */
		}
	}

	void whileLoop(int x) {
		while (x < 9) {
			x = x
					+ 1; /* a
						b */
		}
	}
}
// === end ===

// === case: comment_open_after_body_multiline_headers ===
class InputControlFlowBracesCommentOpenAfterBodyMultilineHeadersSliceViolation {
	void elseIf(boolean a, boolean b, boolean c, int x) {
		if (a)
			log();
		else if (b
				&& c) {
			x = x
					+ 1; /* a
						b */
		}
	}

	void forEachLoop(int[] values, int x) {
		for (var value
				: values) {
			x = x
					+ value; /* a
						b */
		}
	}

	void forLoop(int x) {
		for (var i = 0;
				i < 9; ++i) {
			x = x
					+ i; /* a
						b */
		}
	}

	void whileLoop(boolean a, int x) {
		while (a
				&& x < 9) {
			x = x
					+ 1; /* a
						b */
		}
	}
}
// === end ===

// === case: comment_open_after_body_several ===
class InputControlFlowBracesCommentOpenAfterBodySeveralSliceViolation {
	void m(int x) {
		if (x > 0) {
			x = x
					+ 1; /* a
						b */ /** c

						d */ // NOSONAR
		}
	}
}
// === end ===

// === case: comment_open_after_body_supplementary_tab_escape ===
class InputControlFlowBracesCommentOpenAfterBodySupplementaryTabEscapeSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0) {
			𝐀 = 𝐀
					+ 1;	/* 𝐁 \u0041
						𝐁 */
		}
		use(𝐀);
	}
}
// === end ===

// === case: comment_open_after_body_then_code ===
class InputControlFlowBracesCommentOpenAfterBodyThenCodeSliceViolation {
	void closeBrace(boolean a, boolean b, int[] values) {
		if (a) {
			log();
			if (b) {
				for (var value : values)
					use(value); /* a
						b */
			}
		}
	}

	void doWhile(boolean a, int[] values, int x) {
		do {
			while (a) {
				for (var value : values)
					use(value); /* a
						b */
			}
		} while (x > 0);
	}

	void elseKeyword(boolean a, int x) {
		if (a) {
			x = x
					+ 1; /* a
						b */
		}
		else
			++x;
	}

	void statement(boolean a, boolean b, int x) {
		if (a)
			log();
		else if (b) {
			x = x
					+ 1; /* a
						b */
		}
		done();
	}
}
// === end ===

// === case: comment_open_after_empty_statement_body ===
class InputControlFlowBracesCommentOpenAfterEmptyStatementBodySliceViolation {
	void m(int x) {
		if (x > 0) {
			while (next(x))
				; /* spin
				     until zero */
		}
	}
}
// === end ===

// === case: comment_open_after_nested_bodies ===
class InputControlFlowBracesCommentOpenAfterNestedBodiesSliceViolation {
	void m(boolean a, int[] values) {
		if (a) {
			for (var value : values) {
				if (value > 0)
					use(value); /* a
						b */
			}
		}
	}
}
// === end ===

// === case: comment_open_ahead_of_keyword ===
class InputControlFlowBracesCommentOpenAheadOfKeywordSliceViolation {
	void bracedBody(boolean a, int x) {
		if (a)
			log(); /* a
						b */
		while (x > 0)
			--x;
			/* d */
	}

	void oneLiner(boolean a, int x) {
		if (a) {
			x = x
					+ 1; /* a
						b */
		}
		else {
			x = x
					- 1;
		}
	}
}
// === end ===

// === case: comments_beside_both_braces ===
class InputControlFlowBracesCommentsBesideBothBracesSliceViolation {
	void m(int x) {
		if (x > 0) /* g */
			--x;
			/* d */
		if (x > 1) // g
			--x; /* a
				b */
		if (x > 2) /* a
				b */ --x; /* c
				d */
	}
}
// === end ===

// === case: comments_open_after_header_and_body ===
class InputControlFlowBracesCommentsOpenAfterHeaderAndBodySliceViolation {
	void m(int x) {
		if (x > 0) { /* h
				i */
			x = x
					+ 1; /* a
						b */
		}
	}
}
// === end ===

// === case: do_comment_open_after_body ===
class InputControlFlowBracesDoCommentOpenAfterBodySliceViolation {
	void m(int x) {
		do {
			if (x > 5)
				--x; /* a

					b */
		} while (x > 0);
		do {
			x = x
					+ 1; /* a
					b */
		} while (x < 9);
	}
}
// === end ===

// === case: one_liner_comment_open_after_body_every_keyword ===
class InputControlFlowBracesOneLinerCommentOpenAfterBodyEveryKeywordSliceViolation {
	void elseBody(boolean a, int x) {
		if (a)
			log();
		else {
			x = x
					- 1; /* a

						b */
		}
	}

	void forEachLoop(int[] values, int x) {
		for (var value : values) {
			x = x
					- value; /* a

						b */
		}
	}

	void forLoop(int x) {
		for (var i = 0; i < 9; ++i) {
			x = x
					- i; /* a

						b */
		}
	}

	void multilineElseIf(boolean a, boolean b, boolean c, int x) {
		if (a)
			log();
		else if (b
				&& c) {
			x = x
					- 1; /* a

						b */
		}
	}

	void whileLoop(int x) {
		while (x > 0) {
			x = x
					- 1; /* a

						b */
		}
	}
}
// === end ===

// === case: one_liner_comment_open_after_body_then_code ===
class InputControlFlowBracesOneLinerCommentOpenAfterBodyThenCodeSliceViolation {
	void elseKeyword(int x) {
		if (x > 0) {
			x = x
					+ 1; /* a
						b */
		}
		else
			++x;
	}

	void statement(int x) {
		if (x > 0) {
			x = x
					+ 1; /* a
						b */
		}
		done();
	}
}
// === end ===

// === case: one_liner_single_line_body_comment_open ===
class InputControlFlowBracesOneLinerSingleLineBodyCommentOpenSliceViolation {
	void m(int x) {
		if (x > 0)
			--x; /* a
				b */
	}
}
// === end ===

// === case: one_liner_single_line_body_comment_open_then_code ===
class InputControlFlowBracesOneLinerSingleLineBodyCommentOpenThenCodeSliceViolation {
	void m(int x) {
		if (x > 0)
			--x; /* a
				b */ done();
	}
}
// === end ===

// === case: open_brace_comment_cuddled_else ===
class InputControlFlowBracesOpenBraceCommentCuddledElseSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		} else /* g */
			++x;
	}
}
// === end ===

// === case: open_brace_comment_directives ===
class InputControlFlowBracesOpenBraceCommentDirectivesSliceViolation {
	void m(int x) {
		if (x > 0) /* NOSONAR */
			--x;
		if (x > 1) // noinspection ResultOfMethodCallIgnored
			--x;
	}
}
// === end ===

// === case: open_brace_comment_every_keyword ===
class InputControlFlowBracesOpenBraceCommentEveryKeywordSliceViolation {
	void elseIf(boolean a, boolean b, int x) {
		if (a)
			--x;
		else if (b) /* g */
			++x;
		else /* h */
			x = 0;
	}

	void forEachLoop(int[] values) {
		for (var value : values) /* g */
			use(value);
	}

	void forLoop(int x) {
		for (var i = 0; i < x; ++i) /* g */
			use(i);
	}

	void whileLoop(int x) {
		while (x > 0) /* g */
			--x;
	}
}
// === end ===

// === case: open_brace_comment_harmless_escape ===
class InputControlFlowBracesOpenBraceCommentHarmlessEscapeSliceViolation {
	void m(int x) {
		if (x > 0) /* g \u0041 */
			--x;
	}
}
// === end ===

// === case: open_brace_comment_kinds ===
class InputControlFlowBracesOpenBraceCommentKindsSliceViolation {
	void m(int x) {
		if (x > 0) /** g */
			--x;
		if (x > 1) /* a */ /* b */
			--x;
		if (x > 2) /* a */ // b
			--x;
		if (x > 3) /* { */ /* g */
			--x;
	}
}
// === end ===

// === case: open_brace_comment_multiline_headers ===
class InputControlFlowBracesOpenBraceCommentMultilineHeadersSliceViolation {
	void elseIf(boolean a, boolean b, boolean c, int x) {
		if (a)
			--x;
		else if (b
				&& c) /* g */
			++x;
	}

	void forEachLoop(int[] values) {
		for (var value
				: values) /* g */
			use(value);
	}

	void forLoop(int x) {
		for (var i = 0;
				i < x; ++i) /* g */
			use(i);
	}

	void whileLoop(boolean a, int x) {
		while (a
				&& x > 0) /* g */
			--x;
	}
}
// === end ===

// === case: open_brace_comment_reads_like_declaration ===
class InputControlFlowBracesOpenBraceCommentReadsLikeDeclarationSliceViolation {
	void m(int x) {
		if (x > 0) /* only the
				first pass */ --x;
	}
}
// === end ===

// === case: open_brace_comment_spans_lines ===
class InputControlFlowBracesOpenBraceCommentSpansLinesSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (x > 0) /* a
				b */ --x;
		if (a
				&& b) /* a
				b */ --x;
	}
}
// === end ===

// === case: open_brace_comment_supplementary_and_tab ===
class InputControlFlowBracesOpenBraceCommentSupplementaryAndTabSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0) /* 𝐁 */
			--𝐀;
	}
}
// === end ===

// === case: open_brace_comment_then_code ===
// skip-reason: cannot remove the braces: other content shares the brace line
class InputControlFlowBracesOpenBraceCommentThenCodeSliceViolation {
	void m(int x) {
		if (x > 0) { /* g */ --x;
		}
	}
}
// === end ===

// === case: own_line_brace_comment_both_sides ===
class InputControlFlowBracesOwnLineBraceCommentBothSidesSliceViolation {
	void m(int x) {
		if (x > 0)
			/* n */
			/* g */
			--x;
	}
}
// === end ===

// === case: own_line_brace_comment_every_keyword ===
class InputControlFlowBracesOwnLineBraceCommentEveryKeywordSliceViolation {
	void elseBody(boolean a, int x) {
		if (a)
			--x;
		else /* g */
			++x;
	}

	void forEachLoop(int[] values) {
		for (var value : values) /* g */
			use(value);
	}

	void forLoop(int x) {
		for (var i = 0; i < x; ++i) /* g */
			use(i);
	}

	void multilineIf(boolean a, boolean b, int x) {
		if (a
				&& b) /* g */
			--x;
	}

	void whileLoop(int x) {
		while (x > 0) /* g */
			--x;
	}
}
// === end ===

// === case: own_line_brace_comment_header_has_comment ===
class InputControlFlowBracesOwnLineBraceCommentHeaderHasCommentSliceViolation {
	void m(int x) {
		if (x > 0) // why
			// g
			--x;
		if (x > 1) /* why */
			/* g */
			--x;
		if (x > 2)
			// why
			// g
			--x;
	}
}
// === end ===

// === case: own_line_brace_comment_reads_like_declaration ===
class InputControlFlowBracesOwnLineBraceCommentReadsLikeDeclarationSliceViolation {
	void m(int x) {
		if (x > 0) /* only the
				first pass */ --x;
	}
}
// === end ===

// === case: own_line_brace_comment_spans_lines ===
class InputControlFlowBracesOwnLineBraceCommentSpansLinesSliceViolation {
	void m(int x) {
		if (x > 0) /* a
				b */ --x;
		if (x > 1)
			/* a

			   b */
			--x;
		if (x > 2) /* a
				b */
			--x;
	}
}
// === end ===

// === case: own_line_brace_directive ===
class InputControlFlowBracesOwnLineBraceDirectiveSliceViolation {
	void m(int x) {
		if (check(x))
			// NOSONAR
			--x;
		if (x > 1)
			// region Tuning
			--x;
	}
}
// === end ===

// === case: own_line_brace_do_comment_before_close_brace ===
class InputControlFlowBracesOwnLineBraceDoCommentBeforeCloseBraceSliceViolation {
	void m(int x) {
		do --x;
			/* d */
		while (x > 0);
	}
}
// === end ===

// === case: own_line_brace_line_comment ===
class InputControlFlowBracesOwnLineBraceLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) // g
			--x;
	}
}
// === end ===

// === case: own_line_brace_supplementary_and_tab ===
class InputControlFlowBracesOwnLineBraceSupplementaryAndTabSliceViolation {
	void m(int 𝐀) {
		if (𝐀 > 0)
			/* 𝐁 */
			--𝐀;
	}
}
// === end ===