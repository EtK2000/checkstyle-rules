package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: array_fill_stray_semicolon_blocked_by_block_comment ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBlockedByBlockCommentSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
		/* c */
	}
}
// === end ===

// === case: array_fill_stray_semicolon_followed_by_statement ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonFollowedByStatementSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
		arr[0] = 1;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_line_comment_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonLineCommentDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
		// note
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonNextLineSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonNextLineDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===