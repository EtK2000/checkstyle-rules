package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: add_all_indexed ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: add_all_indexed_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedBothTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: add_all_indexed_get_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedGetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: add_all_indexed_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		for (var i = 0; i < extras.size(); ++i)
			out.add(extras.get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_side_effecting_call_source ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSideEffectingCallSourceSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> target) {
		for (var i = 0; i < nextBucket().size(); ++i)
			target.add(nextBucket().get(i));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: add_all_indexed_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		for (var i = 0; i < source.size(); ++i)
			nextBucket().add(source.get(i));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: add_all_indexed_not_reported_source_reads_the_loop_variable ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSourceReadsTheLoopVariableSliceViolation {
	void m(List<String> target, List<String>[] sources) {
		for (var i = 0; i < sources[i].size(); ++i)
			target.add(sources[i].get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		for (var i = 0; i < list.size(); ++i)
			list.add(list.get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_target_reads_the_loop_variable ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedTargetReadsTheLoopVariableSliceViolation {
	void m(List<String>[] buckets, List<String> source) {
		for (var i = 0; i < source.size(); ++i)
			buckets[i].add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_post_inc ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedPostIncSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: add_all_indexed_source_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedSourceElementOfAParameterSliceViolation {
	void m(List<String> target, List<String>[] sources, int row) {
		target.addAll(sources[row]);
	}
}
// === end ===

// === case: add_all_indexed_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedTargetElementOfAParameterSliceViolation {
	void m(List<String>[] buckets, List<String> source, int row) {
		buckets[row].addAll(source);
	}
}
// === end ===

// === case: add_all_indexed_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: array_copy ===
class InputPreferBulkOperationArrayCopySliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_braced ===
class InputPreferBulkOperationArrayCopyBracedSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_byte_to_byte ===
class InputPreferBulkOperationArrayCopyByteToByteSliceViolation {
	void m(byte[] dst, byte[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_c_style_destination ===
class InputPreferBulkOperationArrayCopyCStyleDestinationSliceViolation {
	void m(int dst[], int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_comment_after_stray_semicolon ===
class InputPreferBulkOperationArrayCopyCommentAfterStraySemicolonSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length); // note
	}
}
// === end ===

// === case: array_copy_fold_already_over_line_budget ===
class InputPreferBulkOperationArrayCopyFoldAlreadyOverLineBudgetSliceViolation {
	void m(int[] dst, int[] sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX) {
		System.arraycopy(sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX, 0, dst, 0, sourceArrayWhoseNameIsLongEnoughToPushTheLoopHeaderPastTheLineLengthBudgetAllByItselfXXXXXXXXXXX.length);
	}
}
// === end ===

// === case: array_copy_fold_at_line_budget ===
class InputPreferBulkOperationArrayCopyFoldAtLineBudgetSliceViolation {
	void m(int[] destinationForTheCopyOps, int[] sourceElementsToBeCopiedIn) {
		System.arraycopy(sourceElementsToBeCopiedIn, 0, destinationForTheCopyOps, 0, sourceElementsToBeCopiedIn.length);
	}
}
// === end ===

// === case: array_copy_fold_body_line_over_budget ===
class InputPreferBulkOperationArrayCopyFoldBodyLineOverBudgetSliceViolation {
	void m(int[] destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX, int[] sourceElementsToBeCopiedIntoIt) {
		System.arraycopy(sourceElementsToBeCopiedIntoIt, 0, destinationArrayWithAVeryLongNameThatPushesOnlyTheBodyLinePastTheBudgetXXXX, 0, sourceElementsToBeCopiedIntoIt.length);
	}
}
// === end ===

// === case: array_copy_fold_over_budget_only_after_tab_expansion ===
// skip-reason: cannot use the bulk operation: folding the loop onto one line would exceed the line-length budget
class InputPreferBulkOperationArrayCopyFoldOverBudgetOnlyAfterTabExpansionSliceViolation {
	void m(boolean flag, boolean other, int[] destinationForCopyOpsXY, int[] sourceElementsToCopyInX) {
		if (flag) {
			if (other) {
				for (var i = 0; i < sourceElementsToCopyInX.length; ++i)
					destinationForCopyOpsXY[i] = sourceElementsToCopyInX[i];
			}
		}
	}
}
// === end ===

// === case: array_copy_fold_over_line_budget ===
// skip-reason: cannot use the bulk operation: folding the loop onto one line would exceed the line-length budget
class InputPreferBulkOperationArrayCopyFoldOverLineBudgetSliceViolation {
	void m(int[] destinationForTheCopyOpsX, int[] sourceElementsToBeCopiedIn) {
		for (var i = 0; i < sourceElementsToBeCopiedIn.length; ++i)
			destinationForTheCopyOpsX[i] = sourceElementsToBeCopiedIn[i];
	}
}
// === end ===

// === case: array_copy_hex_zero_start ===
class InputPreferBulkOperationArrayCopyHexZeroStartSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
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
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_string_to_object ===
class InputPreferBulkOperationArrayCopyStringToObjectSliceViolation {
	void m(Object[] dst, String[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_string_to_string ===
class InputPreferBulkOperationArrayCopyStringToStringSliceViolation {
	void m(String[] dst, String[] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_trailing_comment_after_brace ===
class InputPreferBulkOperationArrayCopyTrailingCommentAfterBraceSliceViolation {
	void m(int[] dst, int[] src) {
		System.arraycopy(src, 0, dst, 0, src.length); // note
	}
}
// === end ===

// === case: array_copy_two_dim_destination_row_of_a_parameter ===
class InputPreferBulkOperationArrayCopyTwoDimDestinationRowOfAParameterSliceViolation {
	void m(int[][] dst, int[] src, int row) {
		System.arraycopy(src, 0, dst[row], 0, src.length);
	}
}
// === end ===

// === case: array_copy_two_dim_int ===
class InputPreferBulkOperationArrayCopyTwoDimIntSliceViolation {
	void m(int[][] dst, int[][] src) {
		System.arraycopy(src, 0, dst, 0, src.length);
	}
}
// === end ===

// === case: array_copy_two_dim_source_row_of_a_parameter ===
class InputPreferBulkOperationArrayCopyTwoDimSourceRowOfAParameterSliceViolation {
	void m(int[] dst, int[][] src, int row) {
		System.arraycopy(src[row], 0, dst, 0, src[row].length);
	}
}
// === end ===

// === case: array_fill ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_boolean_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillBooleanValueSliceViolation {
	void m(boolean[] arr) {
		Arrays.fill(arr, true);
	}
}
// === end ===

// === case: array_fill_boxed_byte_variable_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillBoxedByteVariableValueSliceViolation {
	void m(Byte[] arr, Byte value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_boxed_integer_int_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillBoxedIntegerIntValueSliceViolation {
	void m(Integer[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_braced ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillBracedSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_byte_variable_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillByteVariableValueSliceViolation {
	void m(byte[] arr, byte value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_char_literal_close_brace ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillCharLiteralCloseBraceSliceViolation {
	void m(char[] arr) {
		Arrays.fill(arr, '}');
	}
}
// === end ===

// === case: array_fill_char_literal_slash_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillCharLiteralSlashValueSliceViolation {
	void m(char[] arr) {
		Arrays.fill(arr, '/');
	}
}
// === end ===

// === case: array_fill_comment_in_the_bound ===
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationArrayFillCommentInTheBoundSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr /* grid */ .length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_double_int_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillDoubleIntValueSliceViolation {
	void m(double[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_float_long_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillFloatLongValueSliceViolation {
	void m(float[] arr, long value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_int_boxed_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillIntBoxedValueSliceViolation {
	void m(int[] arr, Integer value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_int_char_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillIntCharValueSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 'x');
	}
}
// === end ===

// === case: array_fill_long_int_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillLongIntValueSliceViolation {
	void m(long[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_multi_line_close_bracket ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillMultiLineCloseBracketSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		Arrays.fill(arr, -a[b[0]]);
	}
}
// === end ===

// === case: array_fill_multi_line_unary_split ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillMultiLineUnarySplitSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		Arrays.fill(arr, - a[b[0]]);
	}
}
// === end ===

// === case: array_fill_multi_line_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillMultiLineValueSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		Arrays.fill(arr, -a[b[0]]);
	}
}
// === end ===

// === case: array_fill_negated_early_return_pattern ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillNegatedEarlyReturnPatternSliceViolation {
	byte[] arr = new byte[3];

	void m(Object o) {
		if (!(o instanceof int[] arr))
			return;
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_nested_under_if ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillNestedUnderIfSliceViolation {
	void m(boolean flag, int[] arr) {
		if (flag)
			Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_non_zero_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillNonZeroValueSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, -1);
	}
}
// === end ===

// === case: array_fill_not_reported_array_reads_the_loop_variable ===
class InputPreferBulkOperationArrayFillNotReportedArrayReadsTheLoopVariableSliceViolation {
	void m(int[][] grid) {
		for (var i = 0; i < grid[i].length; ++i)
			grid[i][i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_boxed_byte_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedBoxedByteIntConstantSliceViolation {
	void m(Byte[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_boxed_character_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedBoxedCharacterIntConstantSliceViolation {
	void m(Character[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 65;
	}
}
// === end ===

// === case: array_fill_not_reported_boxed_short_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedBoxedShortIntConstantSliceViolation {
	void m(Short[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_byte_char_constant ===
class InputPreferBulkOperationArrayFillNotReportedByteCharConstantSliceViolation {
	void m(byte[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 'x';
	}
}
// === end ===

// === case: array_fill_not_reported_byte_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedByteIntConstantSliceViolation {
	void m(byte[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_byte_negative_constant ===
class InputPreferBulkOperationArrayFillNotReportedByteNegativeConstantSliceViolation {
	void m(byte[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = -1;
	}
}
// === end ===

// === case: array_fill_not_reported_call_valued_array ===
class InputPreferBulkOperationArrayFillNotReportedCallValuedArraySliceViolation {
	int[] get() {
		return new int[3];
	}

	void m() {
		for (var i = 0; i < get().length; ++i)
			get()[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_char_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedCharIntConstantSliceViolation {
	void m(char[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 65;
	}
}
// === end ===

// === case: array_fill_not_reported_flow_pattern_hides_an_int_array_field ===
class InputPreferBulkOperationArrayFillNotReportedFlowPatternHidesAnIntArrayFieldSliceViolation {
	int[] arr = new int[3];

	void m(Object o) {
		if (!(o instanceof byte[] arr))
			return;
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_null_local_array ===
class InputPreferBulkOperationArrayFillNotReportedNullLocalArraySliceViolation {
	void m() {
		final int[] arr = null;
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_pattern_of_a_completed_if_hides_an_int_array_field ===
class InputPreferBulkOperationArrayFillNotReportedPatternOfACompletedIfHidesAnIntArrayFieldSliceViolation {
	int[] arr = new int[3];

	void m(Object o) {
		if (o instanceof byte[] arr)
			System.out.println(arr.length);
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_short_int_constant ===
class InputPreferBulkOperationArrayFillNotReportedShortIntConstantSliceViolation {
	void m(short[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_unproven_array_type ===
// imports: java.util.Objects
class InputPreferBulkOperationArrayFillNotReportedUnprovenArrayTypeSliceViolation {
	void m(int[] source) {
		final var arr = Objects.requireNonNull(source);
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_not_reported_unproven_value_into_boxed_byte ===
class InputPreferBulkOperationArrayFillNotReportedUnprovenValueIntoBoxedByteSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Byte> {
		class Sub extends Inner {
			void m(Byte[] arr) {
				for (var i = 0; i < arr.length; ++i)
					arr[i] = item;
			}
		}
	}
}
// === end ===

// === case: array_fill_not_reported_unproven_value_into_boxed_character ===
class InputPreferBulkOperationArrayFillNotReportedUnprovenValueIntoBoxedCharacterSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Character> {
		class Sub extends Inner {
			void m(Character[] arr) {
				for (var i = 0; i < arr.length; ++i)
					arr[i] = item;
			}
		}
	}
}
// === end ===

// === case: array_fill_not_reported_unproven_value_into_boxed_short ===
class InputPreferBulkOperationArrayFillNotReportedUnprovenValueIntoBoxedShortSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Short> {
		class Sub extends Inner {
			void m(Short[] arr) {
				for (var i = 0; i < arr.length; ++i)
					arr[i] = item;
			}
		}
	}
}
// === end ===

// === case: array_fill_not_reported_unproven_value_type ===
class InputPreferBulkOperationArrayFillNotReportedUnprovenValueTypeSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Integer> {
		class Sub extends Inner {
			void m(int[] arr) {
				for (var i = 0; i < arr.length; ++i)
					arr[i] = item;
			}
		}
	}
}
// === end ===

// === case: array_fill_not_reported_value_indexes_by_the_filled_array ===
class InputPreferBulkOperationArrayFillNotReportedValueIndexesByTheFilledArraySliceViolation {
	void m(int[] arr, int[] lut) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = +lut[arr[0]];
	}
}
// === end ===

// === case: array_fill_not_reported_value_reads_a_local_named_like_the_qualified_array ===
class InputPreferBulkOperationArrayFillNotReportedValueReadsALocalNamedLikeTheQualifiedArraySliceViolation {
	int[] arr = new int[3];

	void m(InputPreferBulkOperationArrayFillNotReportedValueReadsALocalNamedLikeTheQualifiedArraySliceViolation holder, int[] arr) {
		for (var i = 0; i < holder.arr.length; ++i)
			holder.arr[i] = -arr[0];
	}
}
// === end ===

// === case: array_fill_not_reported_value_reads_a_name_of_the_qualified_array ===
class InputPreferBulkOperationArrayFillNotReportedValueReadsANameOfTheQualifiedArraySliceViolation {
	int[] arr = new int[3];

	void m(InputPreferBulkOperationArrayFillNotReportedValueReadsANameOfTheQualifiedArraySliceViolation holder) {
		for (var i = 0; i < holder.arr.length; ++i)
			holder.arr[i] = -holder.arr[0];
	}
}
// === end ===

// === case: array_fill_not_reported_value_reads_the_filled_array ===
class InputPreferBulkOperationArrayFillNotReportedValueReadsTheFilledArraySliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = -arr[0];
	}
}
// === end ===

// === case: array_fill_not_reported_wildcard_component ===
class InputPreferBulkOperationArrayFillNotReportedWildcardComponentSliceViolation {
	static class Box<T> {
		T[] items;
	}

	void m(Box<?> box) {
		final var arr = box.items;
		for (var i = 0; i < arr.length; ++i)
			arr[i] = null;
	}
}
// === end ===

// === case: array_fill_number_int_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillNumberIntValueSliceViolation {
	void m(Number[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_post_inc ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillPostIncSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_record_pattern_component ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillRecordPatternComponentSliceViolation {
	record Holder(int[] values) {}

	byte[] arr = new byte[3];

	void m(Object o) {
		if (o instanceof Holder(int[] arr)) {
			Arrays.fill(arr, 0);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: array_fill_row_of_a_parameter ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillRowOfAParameterSliceViolation {
	void m(int[][] grid, int row) {
		Arrays.fill(grid[row], 0);
	}
}
// === end ===

// === case: array_fill_short_variable_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillShortVariableValueSliceViolation {
	void m(short[] arr, short value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_source_has_field_name_starting_with_length ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillSourceHasFieldNameStartingWithLengthSliceViolation {
	static class Holder {
		int[] lengthArray;
	}

	void m(Holder obj) {
		Arrays.fill(obj.lengthArray, 0);
	}
}
// === end ===

// === case: array_fill_source_name_has_length_prefix ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillSourceNameHasLengthPrefixSliceViolation {
	void m(int[] lengthValues) {
		Arrays.fill(lengthValues, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_blocked_by_block_comment ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBlockedByBlockCommentSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0); /* c */ ;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBracedSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBracedDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced_triple ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBracedTripleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braceless ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBracelessSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braceless_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonBracelessDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_followed_by_statement ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonFollowedByStatementSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0); arr[0] = 1;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_line_comment_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonLineCommentDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0); // note
	}
}
// === end ===

// === case: array_fill_stray_semicolon_nested_under_if_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonNestedUnderIfDoubleSliceViolation {
	void m(boolean flag, int[] arr) {
		if (flag)
			Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonNextLineSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
		;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonNextLineDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
		;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_spaced ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonSpacedSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_spaced_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonSpacedDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_tabbed ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonTabbedSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_stray_semicolon_tabbed_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStraySemicolonTabbedDoubleSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_string_literal_close_brace ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringLiteralCloseBraceSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "}");
	}
}
// === end ===

// === case: array_fill_string_literal_open_brace ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringLiteralOpenBraceSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "{");
	}
}
// === end ===

// === case: array_fill_string_null_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringNullValueSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, null);
	}
}
// === end ===

// === case: array_fill_string_value_with_escaped_quote ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringValueWithEscapedQuoteSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "a\"b");
	}
}
// === end ===

// === case: array_fill_string_value_with_semicolon ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringValueWithSemicolonSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "a;b");
	}
}
// === end ===

// === case: array_fill_string_value_with_slashes ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillStringValueWithSlashesSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "http://x");
	}
}
// === end ===

// === case: array_fill_super_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillSuperValueSliceBase {
	int x;
}

class InputPreferBulkOperationArrayFillSuperValueSliceViolation extends InputPreferBulkOperationArrayFillSuperValueSliceBase {
	void m(int[] arr) {
		Arrays.fill(arr, super.x);
	}
}
// === end ===

// === case: array_fill_switch_case_pattern ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillSwitchCasePatternSliceViolation {
	byte[] arr = new byte[3];

	void m(Object o) {
		switch (o) {
			case int[] arr -> {
				Arrays.fill(arr, 0);
				System.out.println(arr.length);
			}
			default -> System.out.println(o);
		}
	}
}
// === end ===

// === case: array_fill_trailing_whitespace_after_terminator ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillTrailingWhitespaceAfterTerminatorSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0);
	}
}
// === end ===

// === case: array_fill_type_variable_value ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillTypeVariableValueSliceViolation {
	<T> void m(T[] arr, T value) {
		Arrays.fill(arr, value);
	}
}
// === end ===

// === case: array_fill_unary_minus_byte_into_int ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusByteIntoIntSliceViolation {
	void m(int[] arr, byte[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_double_into_boxed_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusDoubleIntoBoxedDoubleSliceViolation {
	void m(Double[] arr, double[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_double_into_double ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusDoubleIntoDoubleSliceViolation {
	void m(double[] arr, double[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_float_into_boxed_float ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusFloatIntoBoxedFloatSliceViolation {
	void m(Float[] arr, float[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_float_into_float ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusFloatIntoFloatSliceViolation {
	void m(float[] arr, float[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_long_into_boxed_long ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusLongIntoBoxedLongSliceViolation {
	void m(Long[] arr, long[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_long_into_long ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusLongIntoLongSliceViolation {
	void m(long[] arr, long[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_plus_byte_into_long ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusPlusByteIntoLongSliceViolation {
	void m(long[] arr, byte[] other) {
		Arrays.fill(arr, -+other[0]);
	}
}
// === end ===

// === case: array_fill_unary_minus_short_into_boxed_integer ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryMinusShortIntoBoxedIntegerSliceViolation {
	void m(Integer[] arr, short[] other) {
		Arrays.fill(arr, -other[0]);
	}
}
// === end ===

// === case: array_fill_unary_plus_char_into_int ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryPlusCharIntoIntSliceViolation {
	void m(int[] arr, char[] other) {
		Arrays.fill(arr, +other[0]);
	}
}
// === end ===

// === case: array_fill_unary_plus_constant ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnaryPlusConstantSliceViolation {
	void m(int[] arr, int[] other) {
		Arrays.fill(arr, +other[0]);
	}
}
// === end ===

// === case: array_fill_unproven_value_into_boxed_integer ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillUnprovenValueIntoBoxedIntegerSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Integer> {
		class Sub extends Inner {
			void m(Integer[] arr) {
				Arrays.fill(arr, item);
			}
		}
	}
}
// === end ===

// === case: array_fill_value_contains_bracket_not_arraycopy ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillValueContainsBracketNotArraycopySliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		Arrays.fill(arr, -a[b[0]]);
	}
}
// === end ===

// === case: array_fill_value_contains_unary_plus_and_bracket ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillValueContainsUnaryPlusAndBracketSliceViolation {
	void m(int[] arr, int[] otherArr) {
		Arrays.fill(arr, +otherArr[0]);
	}
}
// === end ===

// === case: collections_add_all_import_present ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllImportPresentSliceViolation {
	void m(List<String> target, String[] source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_method_call_array_source ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllMethodCallArraySourceSliceViolation {
	void m(List<String> target, String csv) {
		Collections.addAll(target, csv.split(","));
	}
}
// === end ===

// === case: collections_add_all_nested_loop_var_element ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllNestedLoopVarElementSliceViolation {
	void m(List<String> target, String[][] grid) {
		for (var row : grid) {
			Collections.addAll(target, row);
		}
	}
}
// === end ===

// === case: collections_add_all_not_reported_var_local_named_like_a_record ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferBulkOperationCollectionsAddAllNotReportedVarLocalNamedLikeARecordSliceViolation {
	record Circle(String[] r) {}

	static class Shape {
		int[] r = {1};
	}

	void m(Supplier<Shape> source, List<Integer> target) {
		final var Circle = source.get();
		for (var value : Circle.r)
			target.add(value);
	}
}
// === end ===

// === case: collections_add_all_object_array ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllObjectArraySliceViolation {
	void m(List<String> target, String[] source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_paren_source ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllParenSourceSliceViolation {
	void m(List<String> target, String[] source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_negated_early_return ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterANegatedEarlyReturnSliceViolation {
	void m(List<String> target, Object o) {
		if (!(o instanceof String[] arr))
			return;
		Collections.addAll(target, arr);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_while_loop ===
// imports: java.util.Collections
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterAWhileLoopSliceViolation {
	void m(List<String> target, Iterator<Object> it) {
		var current = it.next();
		while (!(current instanceof String[] arr))
			current = it.next();
		Collections.addAll(target, arr);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_case ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInACaseSliceViolation {
	void m(List<String> target, Object o) {
		switch (o) {
			case String[] arr -> {
				Collections.addAll(target, arr);
				System.out.println(arr.length);
			}
			default -> System.out.println(o);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_for_body ===
// imports: java.util.Collections
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInAForBodySliceViolation {
	void m(List<String> target, Iterator<Object> it) {
		for (var current = it.next(); current instanceof String[] arr; current = it.next()) {
			Collections.addAll(target, arr);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_negated_else ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInANegatedElseSliceViolation {
	void m(List<String> target, Object o) {
		if (!(o instanceof String[] arr))
			System.out.println(o);
		else {
			Collections.addAll(target, arr);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_record_component ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInARecordComponentSliceViolation {
	record Holder(String[] values) {}

	void m(List<String> target, Object o) {
		if (o instanceof Holder(String[] arr)) {
			Collections.addAll(target, arr);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_while_body ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInAWhileBodySliceViolation {
	void m(List<String> target, Object o) {
		var current = o;
		while (current instanceof String[] arr) {
			Collections.addAll(target, arr);
			current = null;
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_scope ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInScopeSliceViolation {
	void m(List<String> target, Object o) {
		if (o instanceof String[] arr) {
			Collections.addAll(target, arr);
		}
	}
}
// === end ===

// === case: collections_add_all_two_dim_object_array ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllTwoDimObjectArraySliceViolation {
	void m(List<String[]> target, String[][] source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_type_named_static_array_field ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllTypeNamedStaticArrayFieldSliceViolation {
	static class Square {
		static String[] r;
	}

	void m(List<String> target) {
		Collections.addAll(target, Square.r);
	}
}
// === end ===

// === case: collections_add_all_var_local_from_dotted_call ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarLocalFromDottedCallSliceViolation {
	void m(List<String> target, String csv) {
		final var parts = csv.split(",");
		Collections.addAll(target, parts);
	}
}
// === end ===

// === case: collections_add_all_varargs ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsSliceViolation {
	void m(List<String> target, String... source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_varargs_array_element ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsArrayElementSliceViolation {
	void m(List<String[]> target, String[]... source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_varargs_primitive_array_element ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsPrimitiveArrayElementSliceViolation {
	void m(List<int[]> target, int[]... source) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_varargs_record_component ===
// imports: java.util.Collections
// imports: java.util.List
record InputPreferBulkOperationCollectionsAddAllVarargsRecordComponentSliceViolation(String... source) {
	void m(List<String> target) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_varargs_record_component_array_element ===
// imports: java.util.Collections
// imports: java.util.List
record InputPreferBulkOperationCollectionsAddAllVarargsRecordComponentArrayElementSliceViolation(String[]... source) {
	void m(List<String[]> target) {
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: collections_add_all_varargs_var_alias ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsVarAliasSliceViolation {
	void m(List<String> target, String... parts) {
		final var source = parts;
		Collections.addAll(target, source);
	}
}
// === end ===

// === case: for_each_add_all_annotated_type_witness ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllAnnotatedTypeWitnessSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
	}

	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_anon_inherited_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllAnonInheritedTargetSliceViolation {
	static class Base {
		final List<String> target = new ArrayList<>();
	}

	Base holder = new Base() {
		void run(List<String> source) {
			target.addAll(source);
		}
	};
}
// === end ===

// === case: for_each_add_all_braced ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllBracedSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_braceless ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllBracelessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_braceless_with_trailing_comment ===
// imports: java.util.List
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachAddAllBracelessWithTrailingCommentSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // some message
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_dotted_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDottedTargetTypeWitnessSliceViolation {
	List<String> target;

	void m(List<String> source) {
		this.target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_double_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDoubleParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_enum_constant_target ===
// imports: java.util.ArrayList
// imports: java.util.List
enum InputPreferBulkOperationForEachAddAllEnumConstantTargetSliceViolation {
	A {
		@Override
		void go(List<String> source) {
			target.addAll(source);
		}
	};

	final List<String> target = new ArrayList<>();

	void go(List<String> source) {
	}
}
// === end ===

// === case: for_each_add_all_generic_call_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllGenericCallSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(List.<String>copyOf(source));
	}
}
// === end ===

// === case: for_each_add_all_generic_call_source_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllGenericCallSourceTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(List.<String>copyOf(source));
	}
}
// === end ===

// === case: for_each_add_all_method_call_source ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachAddAllMethodCallSourceSliceViolation {
	void m(List<String> target, Map<String, String> map) {
		target.addAll(map.values());
	}
}
// === end ===

// === case: for_each_add_all_multi_line_dotted_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineDottedSourceSliceViolation {
	void m(List<String> target, List<String> src) {
		target.addAll(src.subList(0, 1));
	}
}
// === end ===

// === case: for_each_add_all_multi_line_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineParenSourceSliceViolation {
	List<String> getList(int a, int b) {
		return List.of();
	}

	void m(List<String> target, int a, int b) {
		target.addAll(getList(a, b));
	}
}
// === end ===

// === case: for_each_add_all_multi_line_string_literal_mid_span ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineStringLiteralMidSpanSliceViolation {
	void m(List<String> target, List<String> src) {
		target.addAll(src.subList("a".length(), 2));
	}
}
// === end ===

// === case: for_each_add_all_multi_line_supplementary_end_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineSupplementaryEndLineSliceViolation {
	void m(List<String> target, List<String> src) {
		target.addAll(src.subList(0, "𝐀".length()));
	}
}
// === end ===

// === case: for_each_add_all_nested_generic_type_witness ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachAddAllNestedGenericTypeWitnessSliceViolation {
	void m(List<Map<String, Integer>> target, List<Map<String, Integer>> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_nested_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNestedParenSourceSliceViolation {
	List<String> getList(int a, int b) {
		return List.of();
	}

	void m(List<String> target, int a, int b) {
		target.addAll(getList(a, b));
	}
}
// === end ===

// === case: for_each_add_all_not_reported_cast_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedCastTargetTypeWitnessSliceViolation {
	void m(List<String> source, Object o) {
		for (var item : source)
			((List) o).<String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_enum_constant_super_method_target ===
// imports: java.util.ArrayList
// imports: java.util.List
enum InputPreferBulkOperationForEachAddAllNotReportedEnumConstantSuperMethodTargetSliceViolation {
	A {
		@Override
		void go(List<String> source) {
			for (var item : source)
				super.target().add(item);
		}
	};

	final List<String> items = new ArrayList<>();

	void go(List<String> source) {
	}

	List<String> target() {
		return items;
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_for_each_variable_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedForEachVariableTargetSliceViolation {
	void m(List<List<String>> lists, List<String> extras) {
		for (var out : lists) {
			out = null;
			for (var item : extras)
				out.add(item);
		}
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_for_init_variable_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedForInitVariableTargetSliceViolation {
	void m(List<String> extras, List<String> seed) {
		for (var out = seed; out != null; out = null) {
			out = null;
			for (var item : extras)
				out.add(item);
		}
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out;
		out = null;
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_local_target_replaced_before_the_loop ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullLocalTargetReplacedBeforeTheLoopSliceViolation {
	List<String> m(List<String> extras) {
		List<String> out = null;
		out = new ArrayList<>();
		for (var item : extras)
			out.add(item);
		return out;
	}
}
// === end ===

// === case: for_each_add_all_not_reported_parenthesized_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedParenthesizedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = (null);
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		for (var item : source)
			nextBucket().add(item);
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_add_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private List<String> names = new ArrayList<>();

	void reset() {
		for (var name : seeded())
			names.add(name);
	}

	private List<String> seeded() {
		names = new ArrayList<>();
		return List.of("a", "b");
	}
}
// === end ===

// === case: for_each_add_all_not_reported_source_assigns_the_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSourceAssignsTheTargetSliceViolation {
	void m(List<String>[] lists, List<String> other, List<String> out) {
		for (var item : lists[(out = other).size() - 1])
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		for (var item : list)
			list.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_reads_the_element ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetReadsTheElementSliceViolation {
	void m(List<Integer> indices, List<Integer>[] buckets) {
		for (var index : indices)
			buckets[index].add(index);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_selects_a_field_named_like_the_element ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetSelectsAFieldNamedLikeTheElementSliceViolation {
	private final List<Integer> index = new ArrayList<>();

	void m(List<Integer> indices) {
		for (var index : indices)
			this.index.add(index);
	}
}
// === end ===

// === case: for_each_add_all_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_qualified_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllQualifiedTargetTypeWitnessSliceViolation {
	static class Holder {
		static List<String> list;
	}

	void m(List<String> source) {
		Holder.list.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_qualified_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllQualifiedTypeWitnessSliceViolation {
	static class Box {
		static class Item {
		}
	}

	void m(List<Box.Item> target, List<Box.Item> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_side_effecting_source_local_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSideEffectingSourceLocalTargetSliceViolation {
	private List<String> names = new ArrayList<>();

	List<String> reset() {
		final List<String> copy = new ArrayList<>();
		copy.addAll(seeded());
		return copy;
	}

	private List<String> seeded() {
		names = new ArrayList<>();
		return List.of("a", "b");
	}
}
// === end ===

// === case: for_each_add_all_spaced_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSpacedTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_before_stray_semicolon ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryBeforeStraySemicolonSliceViolation {
	void m(List<String> target𝐀, List<String> source) {
		target𝐀.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_before_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryBeforeTargetSliceViolation {
	void m(List<String> target𝐀, List<String> source) {
		target𝐀.addAll(source);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_inside_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryInsideSourceSliceViolation {
	void m(List<String> target) {
		target.addAll(List.of("𝐀", "x"));
	}
}
// === end ===

// === case: for_each_add_all_supplementary_trailing_only ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryTrailingOnlySliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source); // 𝐀
	}
}
// === end ===

// === case: for_each_add_all_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllTargetElementOfAParameterSliceViolation {
	void m(List<Integer>[] buckets, List<Integer> indices, int row) {
		buckets[row].addAll(indices);
	}
}
// === end ===

// === case: for_each_add_all_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: for_each_lambda_add_all ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_block_body_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBlockBodyMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_dotted_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllDottedTargetSliceViolation {
	List<String> other;

	void m(List<String> list) {
		this.other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List) o).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target_generic ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetGenericSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List<String>) o).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target_parenthesized_operand ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetParenthesizedOperandSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List) (o)).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_complex_ternary_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedComplexTernaryTargetSliceViolation {
	void m(List<String> list, List<String> a, List<String> b, boolean cond) {
		list.forEach(item -> (cond ? a : b).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		extras.forEach(item -> out.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		source.forEach(item -> nextBucket().add(item));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final List<String> names = new ArrayList<>();
	private int next;

	void m(List<String>[] lists) {
		lists[next++].forEach(item -> names.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach(item -> list.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_target_reads_the_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedTargetReadsTheParameterSliceViolation {
	void m(List<Integer> indices, List<Integer>[] buckets) {
		indices.forEach(index -> buckets[index].add(index));
	}
}
// === end ===

// === case: for_each_lambda_add_all_parenthesized ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllParenthesizedSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_side_effecting_source_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSideEffectingSourceLocalTargetSliceViolation {
	private int next;

	void m(List<String>[] lists, List<String> names) {
		names.addAll(lists[next++]);
	}
}
// === end ===

// === case: for_each_lambda_add_all_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetElementOfAParameterSliceViolation {
	void m(List<Integer>[] buckets, List<Integer> indices, int row) {
		buckets[row].addAll(indices);
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_block_body_multi_line_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyMultiLinePutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_block_body_multiple_comment_lines ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachLambdaBlockBodyMultipleCommentLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			// first comment
			// second comment
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_containing_put ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentContainingPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> real) {
		source.forEach((k, v) -> {
			/* future cleanup:
			   target.put(k, v);
			*/
			real.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_no_star_prefix ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentNoStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			/* this is a
			   multi-line comment */
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_star_prefix ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			/*
			 * multi-line
			 */
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_line_comment ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationForEachLambdaBlockBodyWithLineCommentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			// this key/value mapping is noteworthy
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_whitespace_lines ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithWhitespaceLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_fixed ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaNestedForEachInnerFixedSliceViolation {
	void m(Map<String, List<String>> map, List<String> target) {
		map.forEach((k, v) -> target.addAll(v));
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_fixed_on_a_qualified_generic_receiver ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.StringJoiner
class InputPreferBulkOperationForEachLambdaNestedForEachInnerFixedOnAQualifiedGenericReceiverSliceViolation {
	static class Outer<Q> {
		class Inner<V> extends ArrayList<V> {
		}
	}

	void m(Outer<StringJoiner>.Inner<List<String>> lists, List<String> target) {
		lists.forEach(list -> target.addAll(list));
	}
}
// === end ===

// === case: for_each_lambda_preserves_leading_if_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPreservesLeadingIfStatementSliceViolation {
	void m(boolean flag, Map<String, String> source, Map<String, String> target) {
		if (flag) target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_both_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllBothTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_dotted_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllDottedTargetSliceViolation {
	Map<String, String> target;

	void m(Map<String, String> source) {
		this.target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_complex_ternary_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedComplexTernaryTargetSliceViolation {
	void m(Map<String, String> source, Map<String, String> a, Map<String, String> b, boolean cond) {
		source.forEach((k, v) -> (cond ? a : b).put(k, v));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_null_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedNullLocalTargetSliceViolation {
	void m(Map<String, String> extras) {
		final Map<String, String> out = null;
		extras.forEach((key, value) -> out.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<Map<String, String>> maps = new ArrayList<>();
	private int next;

	void m(Map<String, String> source) {
		source.forEach((key, value) -> nextMap().put(key, value));
	}

	private Map<String, String> nextMap() {
		++next;
		return maps.get(next % maps.size());
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final Map<String, String> out = new HashMap<>();
	private int next;

	void m(Map<String, String>[] maps) {
		maps[next++].forEach((key, value) -> out.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			target.put(k, v);;
		});
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((key, value) -> map.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_reads_the_key ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetReadsTheKeySliceViolation {
	void m(Map<Map<Object, Object>, Object> map) {
		map.forEach((key, value) -> key.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_reads_the_value ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetReadsTheValueSliceViolation {
	void m(Map<String, Map<String, Object>> map) {
		map.forEach((key, value) -> value.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_preserves_trailing_content ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllPreservesTrailingContentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); done();
	}
}
// === end ===

// === case: for_each_lambda_put_all_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSourceTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_element_of_a_parameter ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetElementOfAParameterSliceViolation {
	void m(Map<String, String>[] targets, Map<String, String> source, int row) {
		targets[row].putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_single_line_block_body_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaSingleLineBlockBodyPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_add ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_dotted_receiver ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddDottedReceiverSliceViolation {
	List<String> other;

	void m(List<String> list) {
		this.other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_parenthesized_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedParenthesizedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach((list)::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_side_effecting_qualifier_field_source ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedSideEffectingQualifierFieldSourceSliceViolation {
	private List<String> items = new ArrayList<>();

	void m() {
		items.forEach(replaceItems()::add);
	}

	private List<String> replaceItems() {
		final var previous = items;
		items = new ArrayList<>();
		return previous;
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_side_effecting_source_field_qualifier ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedSideEffectingSourceFieldQualifierSliceViolation {
	private final List<String> names = new ArrayList<>();
	private int next;

	void m(List<String>[] lists) {
		lists[next++].forEach(names::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach(list::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_null_local_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNullLocalQualifierSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		out.addAll(extras);
	}
}
// === end ===

// === case: for_each_method_ref_add_parenthesized_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddParenthesizedQualifierSliceViolation {
	void m(List<String> list, List<String> a, List<String> b, boolean cond) {
		(cond ? a : b).addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_side_effecting_call_qualifier ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSideEffectingCallQualifierSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		nextBucket().addAll(source);
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_method_ref_add_side_effecting_source_local_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSideEffectingSourceLocalQualifierSliceViolation {
	private int next;

	void m(List<String>[] lists, List<String> names) {
		names.addAll(lists[next++]);
	}
}
// === end ===

// === case: for_each_method_ref_add_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_supplementary_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSupplementaryQualifierSliceViolation {
	void m(List<String> list, List<String> other𝐀) {
		other𝐀.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_add_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_method_ref_put ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_all_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutAllStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);;
	}
}
// === end ===

// === case: for_each_method_ref_put_as_method_argument ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutAsMethodArgumentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		consume(target.putAll(source));
	}
}
// === end ===

// === case: for_each_method_ref_put_block_comment_before_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutBlockCommentBeforeReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_inside_synchronized_block ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutInsideSynchronizedBlockSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock) {
		synchronized (lock) { target.putAll(source); }
	}
}
// === end ===

// === case: for_each_method_ref_put_multi_line_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutMultiLineReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_not_reported_parenthesized_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutNotReportedParenthesizedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((map)::put);
	}
}
// === end ===

// === case: for_each_method_ref_put_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSourceTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_supplementary_before_call ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSupplementaryBeforeCallSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock𝐀) {
		synchronized (lock𝐀) { target.putAll(source); }
	}
}
// === end ===

// === case: for_each_method_ref_put_ternary_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTernarySourceSliceViolation {
	void m(Map<String, String> a, Map<String, String> b, boolean cond, Map<String, String> target) {
		target.putAll((cond ? a : b));
	}
}
// === end ===

// === case: for_each_method_ref_put_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: indexed_add_all_braced ===
// imports: java.util.List
class InputPreferBulkOperationIndexedAddAllBracedSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: indexed_add_all_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationIndexedAddAllParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: put_all_entry_set ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_block_comment_with_fake_brace ===
// imports: java.util.Map
// skip-reason: cannot use the bulk operation: a comment inside the loop would be lost when it is folded onto one line
class InputPreferBulkOperationPutAllEntrySetBlockCommentWithFakeBraceSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.entrySet()) {
			/* fake } brace
			   inside comment */
			target.put(entry.getKey(), entry.getValue());
		}
	}
}
// === end ===

// === case: put_all_entry_set_both_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetBothTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_braced ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetBracedSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_null_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedNullLocalTargetSliceViolation {
	void m(Map<String, String> extras) {
		final Map<String, String> out = null;
		for (var entry : extras.entrySet())
			out.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedSideEffectingCallTargetSliceViolation {
	private final List<Map<String, String>> maps = new ArrayList<>();
	private int next;

	void m(Map<String, String> source) {
		for (var entry : source.entrySet())
			nextMap().put(entry.getKey(), entry.getValue());
	}

	private Map<String, String> nextMap() {
		++next;
		return maps.get(next % maps.size());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_side_effecting_source_field_target ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final Map<String, String> out = new HashMap<>();
	private int next;

	void m(Map<String, String>[] maps) {
		for (var entry : maps[next++].entrySet())
			out.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		for (var entry : map.entrySet())
			map.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_target_reads_the_entry ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedTargetReadsTheEntrySliceViolation {
	void m(Map<String, Map<String, String>> targets, Map<String, String> source) {
		for (var entry : source.entrySet())
			targets.get(entry.getKey()).put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_paren_source ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetParenSourceSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_paren_whole_call ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetParenWholeCallSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_side_effecting_source_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSideEffectingSourceLocalTargetSliceViolation {
	private int next;

	void m(Map<String, String>[] maps, Map<String, String> out) {
		out.putAll(maps[next++]);
	}
}
// === end ===

// === case: put_all_entry_set_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSourceTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_target_element_of_a_parameter ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetTargetElementOfAParameterSliceViolation {
	void m(Map<String, String>[] targets, Map<String, String> source, int row) {
		targets[row].putAll(source);
	}
}
// === end ===

// === case: put_all_entry_set_target_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetTargetTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		target.putAll(source);
	}
}
// === end ===

// === case: type_shadowing_add_all_array_list_declared_in_a_sibling_class ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllArrayListDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void m(ArrayList<String> target, List<String> source) {
			target.addAll(source);
		}
	}

	static class Other {
		static class ArrayList<E> {
		}
	}
}
// === end ===

// === case: type_shadowing_add_all_beside_a_type_not_named_array_list ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllBesideATypeNotNamedArrayListSliceViolation {
	static class Bag<E> {
		void add(E element) {
		}
	}

	void m(ArrayList<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: type_shadowing_add_all_not_reported_nested_array_list_class ===
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllNotReportedNestedArrayListClassSliceViolation {
	static class ArrayList<E> {
		void add(E element) {
		}
	}

	void m(ArrayList<String> target, List<String> source) {
		for (var item : source)
			target.add(item);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_local_named_system ===
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedLocalNamedSystemSliceViolation {
	void m(int[] dst, int[] src) {
		final Object System = dst;
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
		java.lang.System.out.println(System);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_on_demand_import_of_another_system ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SystemHolder.*
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedOnDemandImportOfAnotherSystemSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_parameter_named_system ===
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedParameterNamedSystemSliceViolation {
	void m(int[] dst, int[] src, Object System) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
		java.lang.System.out.println(System);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_single_type_import_of_another_system ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SystemHolder.System
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedSingleTypeImportOfAnotherSystemSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}

	Object type() {
		return System.class;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_on_demand_import_of_another_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.*
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedOnDemandImportOfAnotherCollectionsSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_parameter_named_collections ===
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedParameterNamedCollectionsSliceViolation {
	void m(List<String> target, String[] source, Object Collections) {
		for (var item : source)
			target.add(item);
		System.out.println(Collections);
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_single_type_import_of_another_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedSingleTypeImportOfAnotherCollectionsSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}

	Object type() {
		return Collections.class;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_static_imported_field_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedStaticImportedFieldNamedCollectionsSliceViolation {
	Object m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
		return Collections;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_static_imported_member_type_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedStaticImportedMemberTypeNamedCollectionsSliceViolation {
	List<String> m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_nested_class_named_arrays ===
class InputPreferBulkOperationTypeShadowingFillNotReportedNestedClassNamedArraysSliceViolation {
	static class Arrays {
	}

	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_on_demand_import_of_another_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
class InputPreferBulkOperationTypeShadowingFillNotReportedOnDemandImportOfAnotherArraysSliceViolation {
	void m(int[] key) {
		for (var i = 0; i < key.length; ++i)
			key[i] = 0;
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_parameter_named_arrays ===
class InputPreferBulkOperationTypeShadowingFillNotReportedParameterNamedArraysSliceViolation {
	void m(int[] arr, Object Arrays) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
		System.out.println(Arrays);
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_single_type_import_of_another_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays
class InputPreferBulkOperationTypeShadowingFillNotReportedSingleTypeImportOfAnotherArraysSliceViolation {
	void m(int[] key) {
		for (var i = 0; i < key.length; ++i)
			key[i] = 0;
	}

	Object type() {
		return Arrays.class;
	}
}
// === end ===