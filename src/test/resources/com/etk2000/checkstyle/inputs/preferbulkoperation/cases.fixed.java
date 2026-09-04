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

// === case: collections_add_all_nested_loop_var_element ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllNestedLoopVarElementSliceViolation {
	void m(List<String> target, String[][] grid) {
		for (var row : grid)
			Collections.addAll(target, row);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_scope ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInScopeSliceViolation {
	void m(List<String> target, Object o) {
		if (o instanceof String[] arr)
			Collections.addAll(target, arr);
	}
}
// === end ===

// === case: for_each_add_all_dotted_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDottedTargetTypeWitnessSliceViolation {
	List<String> target;

	void m(List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_lambda_add_all_dotted_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllDottedTargetSliceViolation {
	List<String> other;

	void m(List<String> list) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_preserves_leading_if_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPreservesLeadingIfStatementSliceViolation {
	void m(boolean flag, Map<String, String> source, Map<String, String> target) {
		if (flag)
			target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_dotted_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllDottedTargetSliceViolation {
	Map<String, String> target;

	void m(Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_add_dotted_receiver ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddDottedReceiverSliceViolation {
	List<String> other;

	void m(List<String> list) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_put_all_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutAllStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===