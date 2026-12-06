package com.etk2000.checkstyle.inputs.infiniteemptyloop;

// === case: do_while_true_braced ===
class InputInfiniteEmptyLoopDoWhileTrueBracedSliceViolation {
	void m() {
		do { // violation: Infinite do-while loop must not have an empty body (it will hang).
		} while (true);
	}
}
// === end ===

// Pins for the permanent comment-node opt-out: each case with a comment inside the loop goes
// silent if the check ever opts in, so they are the regression net for a guaranteed hang. The
// bare forms are NOT pins, they fire either way.
// === case: do_while_true_braced_block_comment ===
class InputInfiniteEmptyLoopDoWhileTrueBracedBlockCommentSliceViolation {
	void m() {
		do { /* spin */ } while (true); // violation: Infinite do-while loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: do_while_true_braced_line_comment ===
class InputInfiniteEmptyLoopDoWhileTrueBracedLineCommentSliceViolation {
	void m() {
		do { // violation: Infinite do-while loop must not have an empty body (it will hang).
			// spin
		} while (true);
	}
}
// === end ===

// === case: do_while_true_condition_comment ===
class InputInfiniteEmptyLoopDoWhileTrueConditionCommentSliceViolation {
	void m() {
		do {} while (/* c */ true); // violation: Infinite do-while loop must not have an empty body (it will hang).
	}
}
// === end ===

// Unlike while and for, do-while reaches its EXPR backwards from the `)`, so a trailing comment
// is a pin here too.
// === case: do_while_true_condition_trailing_comment ===
class InputInfiniteEmptyLoopDoWhileTrueConditionTrailingCommentSliceViolation {
	void m() {
		do {} while (true /* c */); // violation: Infinite do-while loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: do_while_true_naked ===
class InputInfiniteEmptyLoopDoWhileTrueNakedSliceViolation {
	void m() {
		do; // violation: Infinite do-while loop must not have an empty body (it will hang).
		while (true);
	}
}
// === end ===

// === case: do_while_true_naked_comment_before_semi ===
class InputInfiniteEmptyLoopDoWhileTrueNakedCommentBeforeSemiSliceViolation {
	void m() {
		do /* spin */; // violation: Infinite do-while loop must not have an empty body (it will hang).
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
		for (;;) { // violation: Infinite for loop must not have an empty body (it will hang).
		}
	}
}
// === end ===

// === case: for_empty_braced_block_comment ===
class InputInfiniteEmptyLoopForEmptyBracedBlockCommentSliceViolation {
	void m() {
		for (;;) { /* spin */ } // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_empty_braced_line_comment ===
class InputInfiniteEmptyLoopForEmptyBracedLineCommentSliceViolation {
	void m() {
		for (;;) { // violation: Infinite for loop must not have an empty body (it will hang).
			// spin
		}
	}
}
// === end ===

// === case: for_empty_naked ===
class InputInfiniteEmptyLoopForEmptyNakedSliceViolation {
	void m() {
		for (;;); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_empty_naked_comment_before_semi ===
class InputInfiniteEmptyLoopForEmptyNakedCommentBeforeSemiSliceViolation {
	void m() {
		for (;;) /* spin */; // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_init_and_iterator_braced ===
class InputInfiniteEmptyLoopForInitAndIteratorBracedSliceViolation {
	void m() {
		for (var i = 0;; i += 2) {} // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_init_naked ===
class InputInfiniteEmptyLoopForInitNakedSliceViolation {
	void m() {
		for (var i = 0;;); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_binary_operators_naked ===
class InputInfiniteEmptyLoopForIteratorBinaryOperatorsNakedSliceViolation {
	void m(int i, int j, int k) {
		for (;; i = (i & j) | (i ^ j) | i >> j | i >>> j | i << j, k = i * j - j + i); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_compound_assignments_naked ===
class InputInfiniteEmptyLoopForIteratorCompoundAssignmentsNakedSliceViolation {
	void m(int i, int j) {
		for (;; i &= j, i |= j, i ^= j, i >>= j, i >>>= j, i *= j, i -= j); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_literals_naked ===
class InputInfiniteEmptyLoopForIteratorLiteralsNakedSliceViolation {
	void m(char c, double d, float f, long l, boolean flag) {
		for (;; c = 'a', d = 1.5, f = 1.5f, l = 10000000000L, flag = true, flag = false); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_naked ===
class InputInfiniteEmptyLoopForIteratorNakedSliceViolation {
	void m(int i) {
		for (;; ++i); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_true_condition_naked ===
class InputInfiniteEmptyLoopForIteratorTrueConditionNakedSliceViolation {
	void m(int i, int j) {
		for (; true; --i, j <<= 1); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_iterator_unary_operators_naked ===
class InputInfiniteEmptyLoopForIteratorUnaryOperatorsNakedSliceViolation {
	void m(int i, boolean flag) {
		for (;; i = ~i, flag = !flag, i = +i, i = -i); // violation: Infinite for loop must not have an empty body (it will hang).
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
		for (;true;) { // violation: Infinite for loop must not have an empty body (it will hang).
		}
	}
}
// === end ===

// === case: for_true_condition_comment ===
class InputInfiniteEmptyLoopForTrueConditionCommentSliceViolation {
	void m() {
		for (; /* c */ true;) {} // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: for_true_naked ===
class InputInfiniteEmptyLoopForTrueNakedSliceViolation {
	void m() {
		for (;true;); // violation: Infinite for loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: while_true_braced ===
class InputInfiniteEmptyLoopWhileTrueBracedSliceViolation {
	void m() {
		while (true) { // violation: Infinite while loop must not have an empty body (it will hang).
		}
	}
}
// === end ===

// === case: while_true_braced_block_comment ===
class InputInfiniteEmptyLoopWhileTrueBracedBlockCommentSliceViolation {
	void m() {
		while (true) { /* spin */ } // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: while_true_braced_line_comment ===
class InputInfiniteEmptyLoopWhileTrueBracedLineCommentSliceViolation {
	void m() {
		while (true) { // violation: Infinite while loop must not have an empty body (it will hang).
			// spin
		}
	}
}
// === end ===

// === case: while_true_condition_comment ===
class InputInfiniteEmptyLoopWhileTrueConditionCommentSliceViolation {
	void m() {
		while (/* c */ true) {} // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===

// For while and for, a comment after the condition leaves EXPR's first child alone, so this one
// fires either way. It is the boundary partner that makes the do-while trailing pin meaningful.
// === case: while_true_condition_trailing_comment ===
class InputInfiniteEmptyLoopWhileTrueConditionTrailingCommentSliceViolation {
	void m() {
		while (true /* c */) {} // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: while_true_naked ===
class InputInfiniteEmptyLoopWhileTrueNakedSliceViolation {
	void m() {
		while (true); // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===

// === case: while_true_naked_comment_before_semi ===
class InputInfiniteEmptyLoopWhileTrueNakedCommentBeforeSemiSliceViolation {
	void m() {
		while (true) /* spin */; // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===

// A comment on the semicolon excuses an empty clause body for EmptyBodyCheck, but a
// guaranteed hang is a bug whatever the comment says, so this check ignores comments.
// The comment here trails the `;` and so attaches past the loop entirely: it fires either way,
// which is what distinguishes it from the pin above.
// === case: while_true_naked_with_comment ===
class InputInfiniteEmptyLoopWhileTrueNakedWithCommentSliceViolation {
	void m() {
		while (true); // spin on purpose // violation: Infinite while loop must not have an empty body (it will hang).
	}
}
// === end ===