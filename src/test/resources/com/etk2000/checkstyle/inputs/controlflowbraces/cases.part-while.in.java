package com.etk2000.checkstyle.inputs.controlflowbraces;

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