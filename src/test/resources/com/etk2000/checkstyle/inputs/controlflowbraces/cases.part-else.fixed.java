package com.etk2000.checkstyle.inputs.controlflowbraces;

// === case: else_if_split_cuddled_comment_header_opens_block_comment ===
// skip-reason: cannot reshape the body: a block comment or text block does not close on the line it opens
class InputControlFlowBracesElseIfSplitCuddledCommentHeaderOpensBlockCommentSliceViolation {
	void m(boolean a, boolean b) {
		if (a) {
			System.out.println(a);
			System.out.println(b);
		} else // note
			if (b) { /* c
				d */
				System.out.println(a);
				System.out.println(b);
			}
	}
}
// === end ===

// === case: else_if_split_inner_allman ===
class InputControlFlowBracesElseIfSplitInnerAllmanSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else if (b) {
			System.out.println(a);
			System.out.println(b);
		}
	}
}
// === end ===