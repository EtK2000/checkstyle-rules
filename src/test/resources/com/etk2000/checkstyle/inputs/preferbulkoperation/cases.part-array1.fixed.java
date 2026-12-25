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

// === case: array_copy_fold_already_over_line_budget ===
class InputPreferBulkOperationArrayCopyFoldAlreadyOverLineBudgetSliceViolation {
	void m(int[] dst, int[] sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX) {
		System.arraycopy(
				sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX,
				0,
				dst,
				0,
				sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX.length
		);
	}
}
// === end ===

// === case: array_copy_fold_body_line_over_budget ===
class InputPreferBulkOperationArrayCopyFoldBodyLineOverBudgetSliceViolation {
	void m(int[] destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX, int[] sourceElementsToBeCopiedIntoIt) {
		System.arraycopy(
				sourceElementsToBeCopiedIntoIt,
				0,
				destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX,
				0,
				sourceElementsToBeCopiedIntoIt.length
		);
	}
}
// === end ===

// === case: array_copy_fold_over_budget_only_after_tab_expansion ===
class InputPreferBulkOperationArrayCopyFoldOverBudgetOnlyAfterTabExpansionSliceViolation {
	void m(boolean flag, int[] destinationForCopyOpsXY, int[] sourceElementsToCopyInX) {
		if (flag) {
			synchronized (this) {
				System.arraycopy(
						sourceElementsToCopyInX, 0, destinationForCopyOpsXY, 0, sourceElementsToCopyInX.length
				);
			}
		}
	}
}
// === end ===

// === case: array_copy_fold_over_line_budget ===
class InputPreferBulkOperationArrayCopyFoldOverLineBudgetSliceViolation {
	void m(int[] destinationForTheCopyOpsX, int[] sourceElementsToBeCopiedIn) {
		System.arraycopy(
				sourceElementsToBeCopiedIn, 0, destinationForTheCopyOpsX, 0, sourceElementsToBeCopiedIn.length
		);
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