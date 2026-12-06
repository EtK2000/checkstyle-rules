package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: array_copy_c_style_destination ===
class InputPreferBulkOperationArrayCopyCStyleDestinationSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_comment_after_stray_semicolon ===
class InputPreferBulkOperationArrayCopyCommentAfterStraySemicolonSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
		// note
	}
}
// === end ===

// === case: array_copy_trailing_comment_after_brace ===
class InputPreferBulkOperationArrayCopyTrailingCommentAfterBraceSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
		// note
	}
}
// === end ===