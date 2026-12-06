package com.etk2000.checkstyle.inputs.infiniteemptyloop;

// === case: do_while_true_braced ===
class InputInfiniteEmptyLoopDoWhileTrueBracedSliceViolation {
	void m() {
		do {
		} while (true);
	}
}
// === end ===

// === case: do_while_true_braced_block_comment ===
class InputInfiniteEmptyLoopDoWhileTrueBracedBlockCommentSliceViolation {
	void m() {
		do { /* spin */ } while (true);
	}
}
// === end ===

// === case: do_while_true_braced_line_comment ===
class InputInfiniteEmptyLoopDoWhileTrueBracedLineCommentSliceViolation {
	void m() {
		do {
			// spin
		} while (true);
	}
}
// === end ===

// === case: do_while_true_condition_comment ===
class InputInfiniteEmptyLoopDoWhileTrueConditionCommentSliceViolation {
	void m() {
		do {} while (/* c */ true);
	}
}
// === end ===

// === case: do_while_true_condition_trailing_comment ===
class InputInfiniteEmptyLoopDoWhileTrueConditionTrailingCommentSliceViolation {
	void m() {
		do {} while (true /* c */);
	}
}
// === end ===

// === case: do_while_true_naked ===
class InputInfiniteEmptyLoopDoWhileTrueNakedSliceViolation {
	void m() {
		do;
		while (true);
	}
}
// === end ===

// === case: do_while_true_naked_comment_before_semi ===
class InputInfiniteEmptyLoopDoWhileTrueNakedCommentBeforeSemiSliceViolation {
	void m() {
		do /* spin */;
		while (true);
	}
}
// === end ===

// === case: for_each_empty_body_not_reported ===
// imports: java.util.List
class InputInfiniteEmptyLoopForEachEmptyBodyNotReportedSliceViolation {
	void m(List<String> list) {
		for (var x : list) {}
	}
}
// === end ===

// === case: for_empty_braced ===
class InputInfiniteEmptyLoopForEmptyBracedSliceViolation {
	void m() {
		for (;;) {
		}
	}
}
// === end ===

// === case: for_empty_braced_block_comment ===
class InputInfiniteEmptyLoopForEmptyBracedBlockCommentSliceViolation {
	void m() {
		for (;;) { /* spin */ }
	}
}
// === end ===

// === case: for_empty_braced_line_comment ===
class InputInfiniteEmptyLoopForEmptyBracedLineCommentSliceViolation {
	void m() {
		for (;;) {
			// spin
		}
	}
}
// === end ===

// === case: for_empty_naked ===
class InputInfiniteEmptyLoopForEmptyNakedSliceViolation {
	void m() {
		for (;;);
	}
}
// === end ===

// === case: for_empty_naked_comment_before_semi ===
class InputInfiniteEmptyLoopForEmptyNakedCommentBeforeSemiSliceViolation {
	void m() {
		for (;;) /* spin */;
	}
}
// === end ===

// === case: for_init_and_iterator_braced ===
class InputInfiniteEmptyLoopForInitAndIteratorBracedSliceViolation {
	void m() {
		for (var i = 0;; i += 2) {}
	}
}
// === end ===

// === case: for_init_naked ===
class InputInfiniteEmptyLoopForInitNakedSliceViolation {
	void m() {
		for (var i = 0;;);
	}
}
// === end ===

// === case: for_iterator_binary_operators_naked ===
class InputInfiniteEmptyLoopForIteratorBinaryOperatorsNakedSliceViolation {
	void m(int i, int j, int k) {
		for (;; i = (i & j) | (i ^ j) | i >> j | i >>> j | i << j, k = i * j - j + i);
	}
}
// === end ===

// === case: for_iterator_compound_assignments_naked ===
class InputInfiniteEmptyLoopForIteratorCompoundAssignmentsNakedSliceViolation {
	void m(int i, int j) {
		for (;; i &= j, i |= j, i ^= j, i >>= j, i >>>= j, i *= j, i -= j);
	}
}
// === end ===

// === case: for_iterator_literals_naked ===
class InputInfiniteEmptyLoopForIteratorLiteralsNakedSliceViolation {
	void m(char c, double d, float f, long l, boolean flag) {
		for (;; c = 'a', d = 1.5, f = 1.5f, l = 10000000000L, flag = true, flag = false);
	}
}
// === end ===

// === case: for_iterator_naked ===
class InputInfiniteEmptyLoopForIteratorNakedSliceViolation {
	void m(int i) {
		for (;; ++i);
	}
}
// === end ===

// === case: for_iterator_true_condition_naked ===
class InputInfiniteEmptyLoopForIteratorTrueConditionNakedSliceViolation {
	void m(int i, int j) {
		for (; true; --i, j <<= 1);
	}
}
// === end ===

// === case: for_iterator_unary_operators_naked ===
class InputInfiniteEmptyLoopForIteratorUnaryOperatorsNakedSliceViolation {
	void m(int i, boolean flag) {
		for (;; i = ~i, flag = !flag, i = +i, i = -i);
	}
}
// === end ===

// === case: for_iterator_with_call_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithCallNotReportedSliceViolation {
	void m(Iterator<String> it) {
		for (;; it.next());
	}
}
// === end ===

// === case: for_iterator_with_cast_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithCastNotReportedSliceViolation {
	void m(int i, long l) {
		for (;; i = (int) l);
	}
}
// === end ===

// === case: for_iterator_with_division_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithDivisionNotReportedSliceViolation {
	void m(int i, int j) {
		for (;; i /= j);
	}
}
// === end ===

// === case: for_iterator_with_field_access_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithFieldAccessNotReportedSliceViolation {
	int i;

	void m(int i) {
		for (;; ++this.i);
	}
}
// === end ===

// === case: for_iterator_with_index_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithIndexNotReportedSliceViolation {
	void m(int[] values, int i) {
		for (;; values[++i] = 0);
	}
}
// === end ===

// === case: for_iterator_with_modulo_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithModuloNotReportedSliceViolation {
	void m(int i, int j) {
		for (;; i = i % j);
	}
}
// === end ===

// === case: for_iterator_with_new_not_reported ===
class InputInfiniteEmptyLoopForIteratorWithNewNotReportedSliceViolation {
	void m(Object holder) {
		for (;; holder = new Object());
	}
}
// === end ===

// === case: for_true_braced ===
class InputInfiniteEmptyLoopForTrueBracedSliceViolation {
	void m() {
		for (;true;) {
		}
	}
}
// === end ===

// === case: for_true_condition_comment ===
class InputInfiniteEmptyLoopForTrueConditionCommentSliceViolation {
	void m() {
		for (; /* c */ true;) {}
	}
}
// === end ===

// === case: for_true_naked ===
class InputInfiniteEmptyLoopForTrueNakedSliceViolation {
	void m() {
		for (;true;);
	}
}
// === end ===

// === case: while_true_braced ===
class InputInfiniteEmptyLoopWhileTrueBracedSliceViolation {
	void m() {
		while (true) {
		}
	}
}
// === end ===

// === case: while_true_braced_block_comment ===
class InputInfiniteEmptyLoopWhileTrueBracedBlockCommentSliceViolation {
	void m() {
		while (true) { /* spin */ }
	}
}
// === end ===

// === case: while_true_braced_line_comment ===
class InputInfiniteEmptyLoopWhileTrueBracedLineCommentSliceViolation {
	void m() {
		while (true) {
			// spin
		}
	}
}
// === end ===

// === case: while_true_condition_comment ===
class InputInfiniteEmptyLoopWhileTrueConditionCommentSliceViolation {
	void m() {
		while (/* c */ true) {}
	}
}
// === end ===

// === case: while_true_condition_trailing_comment ===
class InputInfiniteEmptyLoopWhileTrueConditionTrailingCommentSliceViolation {
	void m() {
		while (true /* c */) {}
	}
}
// === end ===

// === case: while_true_naked ===
class InputInfiniteEmptyLoopWhileTrueNakedSliceViolation {
	void m() {
		while (true);
	}
}
// === end ===

// === case: while_true_naked_comment_before_semi ===
class InputInfiniteEmptyLoopWhileTrueNakedCommentBeforeSemiSliceViolation {
	void m() {
		while (true) /* spin */;
	}
}
// === end ===

// === case: while_true_naked_with_comment ===
class InputInfiniteEmptyLoopWhileTrueNakedWithCommentSliceViolation {
	void m() {
		while (true); // spin on purpose
	}
}
// === end ===