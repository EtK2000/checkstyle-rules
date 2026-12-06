package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: missing_braces_else_with_for ===
class InputControlFlowBracesMissingBracesElseWithForSliceViolation {
	void m(int x) {
		if (x > 0)
			System.out.println("positive");
		else {
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_for_with_braced_switch ===
class InputControlFlowBracesMissingBracesForWithBracedSwitchSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) {
			switch (i) {
				case 0 -> System.out.println(i);
				default -> System.out.println(-i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_for_with_braced_try_finally ===
class InputControlFlowBracesMissingBracesForWithBracedTryFinallySliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) {
			try {
				System.out.println(i);
				System.out.println(-i);
			}
			finally {
				System.out.println(x);
				System.out.println(i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_for_with_if ===
class InputControlFlowBracesMissingBracesForWithIfSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) {
			if (i > 0)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_compact_multi_line_body ===
class InputControlFlowBracesMissingBracesIfCompactMultiLineBodySliceViolation {
	void m(int x) {
		if(x > 0) {
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_containing_slash_slash ===
class InputControlFlowBracesMissingBracesIfWithBlockCommentContainingSlashSlashSliceViolation {
	void m(int x) {
		if (x > 0) /* contains // tricky */ {
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_with_block_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithBlockCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) {
			/* note */ for (var i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_braced_inner_then_trailing_stmt ===
class InputControlFlowBracesMissingBracesIfWithBracedInnerThenTrailingStmtSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (var i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) {
			// leading comment before the inner statement
			for (var i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_for ===
class InputControlFlowBracesMissingBracesIfWithForSliceViolation {
	void m(int x) {
		if (x > 0) {
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_with_multiline_block_comment_then_braced_inner ===
class InputControlFlowBracesMissingBracesIfWithMultilineBlockCommentThenBracedInnerSliceViolation {
	void m(int x) {
		if (x > 0) {
			/*
			 * note line one
			 * note line two
			 */
			for (var i = 0; i < x; ++i) {
				System.out.println(i);
				System.out.println(-i);
			}
		}
		System.out.println("after");
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_block_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* guard */ {
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_block_then_line_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingBlockThenLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) /* note */ { // guard
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===

// === case: missing_braces_if_with_trailing_comment ===
class InputControlFlowBracesMissingBracesIfWithTrailingCommentSliceViolation {
	void m(int x) {
		if (x > 0) { // guard
			for (var i = 0; i < x; ++i)
				System.out.println(i);
		}
	}
}
// === end ===