package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: array_copy ===
class InputPreferBulkOperationArrayCopySliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_braced ===
class InputPreferBulkOperationArrayCopyBracedSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i) { // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
		}
	}
}
// === end ===

// === case: array_copy_byte_to_byte ===
class InputPreferBulkOperationArrayCopyByteToByteSliceViolation {
	void m(byte[] dst, byte[] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_c_style_destination ===
class InputPreferBulkOperationArrayCopyCStyleDestinationSliceViolation {
	void m(int dst[], int[] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_comment_after_stray_semicolon ===
class InputPreferBulkOperationArrayCopyCommentAfterStraySemicolonSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i) { // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
		}; // note
	}
}
// === end ===

// === case: array_copy_fold_already_over_line_budget ===
class InputPreferBulkOperationArrayCopyFoldAlreadyOverLineBudgetSliceViolation {
	void m(int[] dst, int[] sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX) {
		for (var i = 0; i < sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX.length; ++i) // violation: Use 'System.arraycopy(sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX, 0, dst, 0, sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX.length)' instead of a loop that copies elements one at a time.
			dst[i] = sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX[i];
	}
}
// === end ===

// === case: array_copy_fold_at_line_budget ===
class InputPreferBulkOperationArrayCopyFoldAtLineBudgetSliceViolation {
	void m(int[] destinationForTheCopyOps, int[] sourceElementsToBeCopiedIn) {
		for (var i = 0; i < sourceElementsToBeCopiedIn.length; ++i) // violation: Use 'System.arraycopy(sourceElementsToBeCopiedIn, 0, destinationForTheCopyOps, 0, sourceElementsToBeCopiedIn.length)' instead of a loop that copies elements one at a time.
			destinationForTheCopyOps[i] = sourceElementsToBeCopiedIn[i];
	}
}
// === end ===

// === case: array_copy_fold_body_line_over_budget ===
class InputPreferBulkOperationArrayCopyFoldBodyLineOverBudgetSliceViolation {
	void m(int[] destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX, int[] sourceElementsToBeCopiedIntoIt) {
		for (var i = 0; i < sourceElementsToBeCopiedIntoIt.length; ++i) // violation: Use 'System.arraycopy(sourceElementsToBeCopiedIntoIt, 0, destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX, 0, sourceElementsToBeCopiedIntoIt.length)' instead of a loop that copies elements one at a time.
			destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX[i] = sourceElementsToBeCopiedIntoIt[i];
	}
}
// === end ===

// === case: array_copy_fold_over_budget_only_after_tab_expansion ===
class InputPreferBulkOperationArrayCopyFoldOverBudgetOnlyAfterTabExpansionSliceViolation {
	void m(boolean flag, int[] destinationForCopyOpsXY, int[] sourceElementsToCopyInX) {
		if (flag) {
			synchronized (this) {
				for (var i = 0; i < sourceElementsToCopyInX.length; ++i) // violation: Use 'System.arraycopy(sourceElementsToCopyInX, 0, destinationForCopyOpsXY, 0, sourceElementsToCopyInX.length)' instead of a loop that copies elements one at a time.
					destinationForCopyOpsXY[i] = sourceElementsToCopyInX[i];
			}
		}
	}
}
// === end ===

// === case: array_copy_fold_over_line_budget ===
class InputPreferBulkOperationArrayCopyFoldOverLineBudgetSliceViolation {
	void m(int[] destinationForTheCopyOpsX, int[] sourceElementsToBeCopiedIn) {
		for (var i = 0; i < sourceElementsToBeCopiedIn.length; ++i) // violation: Use 'System.arraycopy(sourceElementsToBeCopiedIn, 0, destinationForTheCopyOpsX, 0, sourceElementsToBeCopiedIn.length)' instead of a loop that copies elements one at a time.
			destinationForTheCopyOpsX[i] = sourceElementsToBeCopiedIn[i];
	}
}
// === end ===

// === case: array_copy_fold_over_line_budget_with_directive_comment ===
class InputPreferBulkOperationArrayCopyFoldOverLineBudgetWithDirectiveCommentSliceViolation {
	void m(int[] destinationForTheCopyOpsX, int[] sourceElementsToBeCopiedIn) {
		for (var i = 0; i < sourceElementsToBeCopiedIn.length; ++i) // violation: Use 'System.arraycopy(sourceElementsToBeCopiedIn, 0, destinationForTheCopyOpsX, 0, sourceElementsToBeCopiedIn.length)' instead of a loop that copies elements one at a time.
			destinationForTheCopyOpsX[i] = sourceElementsToBeCopiedIn[i]; // NOSONAR
	}
}
// === end ===

// === case: array_copy_hex_zero_start ===
class InputPreferBulkOperationArrayCopyHexZeroStartSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0x0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_boxed_integer_to_int ===
class InputPreferBulkOperationArrayCopyNotReportedBoxedIntegerToIntSliceViolation {
	void m(int[] dst, Integer[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_call_valued_destination ===
class InputPreferBulkOperationArrayCopyNotReportedCallValuedDestinationSliceViolation {
	void m(int[] src) {
		for (var i = 0; i < src.length; ++i)
			next()[i] = src[i];
	}

	int[] next() {
		return new int[3];
	}
}
// === end ===

// === case: array_copy_not_reported_call_valued_source ===
class InputPreferBulkOperationArrayCopyNotReportedCallValuedSourceSliceViolation {
	void m(int[] dst) {
		for (var i = 0; i < next().length; ++i)
			dst[i] = next()[i];
	}

	int[] next() {
		return new int[3];
	}
}
// === end ===

// === case: array_copy_not_reported_char_to_int ===
class InputPreferBulkOperationArrayCopyNotReportedCharToIntSliceViolation {
	void m(int[] dst, char[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_destination_reads_the_loop_variable ===
class InputPreferBulkOperationArrayCopyNotReportedDestinationReadsTheLoopVariableSliceViolation {
	void m(double[][] dst, double[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i][i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_int_to_boxed_integer ===
class InputPreferBulkOperationArrayCopyNotReportedIntToBoxedIntegerSliceViolation {
	void m(Integer[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_int_to_long ===
class InputPreferBulkOperationArrayCopyNotReportedIntToLongSliceViolation {
	void m(long[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_int_to_object ===
class InputPreferBulkOperationArrayCopyNotReportedIntToObjectSliceViolation {
	void m(Object[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_null_local_destination ===
class InputPreferBulkOperationArrayCopyNotReportedNullLocalDestinationSliceViolation {
	void m(int[] src) {
		final int[] dst = null;
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_self_copy ===
class InputPreferBulkOperationArrayCopyNotReportedSelfCopySliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = arr[i];
	}
}
// === end ===

// === case: array_copy_not_reported_source_reads_the_loop_variable ===
class InputPreferBulkOperationArrayCopyNotReportedSourceReadsTheLoopVariableSliceViolation {
	void m(int[] dst, int[][] src) {
		for (var i = 0; i < src[i].length; ++i)
			dst[i] = src[i][i];
	}
}
// === end ===

// === case: array_copy_not_reported_unproven_source_type ===
// imports: java.util.Objects
class InputPreferBulkOperationArrayCopyNotReportedUnprovenSourceTypeSliceViolation {
	void m(int[] dst, int[] source) {
		final var src = Objects.requireNonNull(source);
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_not_reported_unproven_target_type ===
// imports: java.util.Objects
class InputPreferBulkOperationArrayCopyNotReportedUnprovenTargetTypeSliceViolation {
	void m(int[] src, int[] target) {
		final var dst = Objects.requireNonNull(target);
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_post_inc ===
class InputPreferBulkOperationArrayCopyPostIncSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; i++) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_string_to_object ===
class InputPreferBulkOperationArrayCopyStringToObjectSliceViolation {
	void m(Object[] dst, String[] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_string_to_string ===
class InputPreferBulkOperationArrayCopyStringToStringSliceViolation {
	void m(String[] dst, String[] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_trailing_comment_after_brace ===
class InputPreferBulkOperationArrayCopyTrailingCommentAfterBraceSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i) { // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
		} // note
	}
}
// === end ===

// === case: array_copy_two_dim_destination_row_of_a_parameter ===
class InputPreferBulkOperationArrayCopyTwoDimDestinationRowOfAParameterSliceViolation {
	void m(int[][] dst, int[] src, int row) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst[row], 0, src.length)' instead of a loop that copies elements one at a time.
			dst[row][i] = src[i];
	}
}
// === end ===

// === case: array_copy_two_dim_int ===
class InputPreferBulkOperationArrayCopyTwoDimIntSliceViolation {
	void m(int[][] dst, int[][] src) {
		for (var i = 0; i < src.length; ++i) // violation: Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time.
			dst[i] = src[i];
	}
}
// === end ===

// === case: array_copy_two_dim_source_row_of_a_parameter ===
class InputPreferBulkOperationArrayCopyTwoDimSourceRowOfAParameterSliceViolation {
	void m(int[] dst, int[][] src, int row) {
		for (var i = 0; i < src[row].length; ++i) // violation: Use 'System.arraycopy(src[row], 0, dst, 0, src[row].length)' instead of a loop that copies elements one at a time.
			dst[i] = src[row][i];
	}
}
// === end ===

// === case: array_fill_escaped_comment_end_skipped ===
// skip-reason: cannot use the bulk operation: a comment inside the loop is a tool directive or holds an escaped line break, which merging it into one trailing comment would change
class InputPreferBulkOperationArrayFillEscapedCommentEndSkippedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) /* first \u002a\u002f if (i > 1) /* second */ // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===