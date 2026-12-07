package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: array_fill ===
class InputPreferBulkOperationArrayFillSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_boolean_value ===
class InputPreferBulkOperationArrayFillBooleanValueSliceViolation {
	void m(boolean[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, true)' instead of a loop that assigns a constant.
			arr[i] = true;
	}
}
// === end ===

// === case: array_fill_boxed_byte_variable_value ===
class InputPreferBulkOperationArrayFillBoxedByteVariableValueSliceViolation {
	void m(Byte[] arr, Byte value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_boxed_integer_int_value ===
class InputPreferBulkOperationArrayFillBoxedIntegerIntValueSliceViolation {
	void m(Integer[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_braced ===
class InputPreferBulkOperationArrayFillBracedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		}
	}
}
// === end ===

// === case: array_fill_byte_variable_value ===
class InputPreferBulkOperationArrayFillByteVariableValueSliceViolation {
	void m(byte[] arr, byte value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_char_literal_close_brace ===
class InputPreferBulkOperationArrayFillCharLiteralCloseBraceSliceViolation {
	void m(char[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, '}')' instead of a loop that assigns a constant.
			arr[i] = '}';
		}
	}
}
// === end ===

// === case: array_fill_char_literal_slash_value ===
class InputPreferBulkOperationArrayFillCharLiteralSlashValueSliceViolation {
	void m(char[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, '/')' instead of a loop that assigns a constant.
			arr[i] = '/';
		}
	}
}
// === end ===

// === case: array_fill_comment_in_the_bound ===
class InputPreferBulkOperationArrayFillCommentInTheBoundSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr /* grid */ .length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_comment_text_in_string_literal_kept ===
class InputPreferBulkOperationArrayFillCommentTextInStringLiteralKeptSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) /* x */ // violation: Use 'Arrays.fill(arr, "/* x */")' instead of a loop that assigns a constant.
			arr[i] = "/* x */";
	}
}
// === end ===

// === case: array_fill_directive_comment_skipped ===
// skip-reason: cannot use the bulk operation: a comment inside the loop is a tool directive or holds an escaped line break, which merging it into one trailing comment would change
class InputPreferBulkOperationArrayFillDirectiveCommentSkippedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // @formatter:off // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_double_int_value ===
class InputPreferBulkOperationArrayFillDoubleIntValueSliceViolation {
	void m(double[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_float_long_value ===
class InputPreferBulkOperationArrayFillFloatLongValueSliceViolation {
	void m(float[] arr, long value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_int_boxed_value ===
class InputPreferBulkOperationArrayFillIntBoxedValueSliceViolation {
	void m(int[] arr, Integer value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_int_char_value ===
class InputPreferBulkOperationArrayFillIntCharValueSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 'x')' instead of a loop that assigns a constant.
			arr[i] = 'x';
	}
}
// === end ===

// === case: array_fill_long_int_value ===
class InputPreferBulkOperationArrayFillLongIntValueSliceViolation {
	void m(long[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_multi_line_close_bracket ===
class InputPreferBulkOperationArrayFillMultiLineCloseBracketSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -a[b[0]])' instead of a loop that assigns a constant.
			arr[i] = -a[b[0
					]];
	}
}
// === end ===

// === case: array_fill_multi_line_unary_split ===
class InputPreferBulkOperationArrayFillMultiLineUnarySplitSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, - a[b[0]])' instead of a loop that assigns a constant.
			arr[i] = -
					a[b[0]];
	}
}
// === end ===

// === case: array_fill_multi_line_value ===
class InputPreferBulkOperationArrayFillMultiLineValueSliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -a[b[0]])' instead of a loop that assigns a constant.
			arr[i] = -a[b[
					0]];
	}
}
// === end ===

// === case: array_fill_negated_early_return_pattern ===
class InputPreferBulkOperationArrayFillNegatedEarlyReturnPatternSliceViolation {
	byte[] arr = new byte[3];

	void m(Object o) {
		if (!(o instanceof int[] arr))
			return;
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_nested_under_if ===
class InputPreferBulkOperationArrayFillNestedUnderIfSliceViolation {
	void m(boolean flag, int[] arr) {
		if (flag)
			for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
				arr[i] = 0;
			};
	}
}
// === end ===

// === case: array_fill_non_zero_value ===
class InputPreferBulkOperationArrayFillNonZeroValueSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -1)' instead of a loop that assigns a constant.
			arr[i] = -1;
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
class InputPreferBulkOperationArrayFillNumberIntValueSliceViolation {
	void m(Number[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_one_liner ===
class InputPreferBulkOperationArrayFillOneLinerSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) arr[i] = 0; // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
	}
}
// === end ===

// === case: array_fill_post_inc ===
class InputPreferBulkOperationArrayFillPostIncSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; i++) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_record_pattern_component ===
class InputPreferBulkOperationArrayFillRecordPatternComponentSliceViolation {
	record Holder(int[] values) {}

	byte[] arr = new byte[3];

	void m(Object o) {
		if (o instanceof Holder(int[] arr)) {
			for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
				arr[i] = 0;
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: array_fill_row_of_a_parameter ===
class InputPreferBulkOperationArrayFillRowOfAParameterSliceViolation {
	void m(int[][] grid, int row) {
		for (var i = 0; i < grid[row].length; ++i) // violation: Use 'Arrays.fill(grid[row], 0)' instead of a loop that assigns a constant.
			grid[row][i] = 0;
	}
}
// === end ===

// === case: array_fill_short_variable_value ===
class InputPreferBulkOperationArrayFillShortVariableValueSliceViolation {
	void m(short[] arr, short value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_source_has_field_name_starting_with_length ===
class InputPreferBulkOperationArrayFillSourceHasFieldNameStartingWithLengthSliceViolation {
	static class Holder {
		int[] lengthArray;
	}

	void m(Holder obj) {
		for (var i = 0; i < obj.lengthArray.length; ++i) // violation: Use 'Arrays.fill(obj.lengthArray, 0)' instead of a loop that assigns a constant.
			obj.lengthArray[i] = 0;
	}
}
// === end ===

// === case: array_fill_source_name_has_length_prefix ===
class InputPreferBulkOperationArrayFillSourceNameHasLengthPrefixSliceViolation {
	void m(int[] lengthValues) {
		for (var i = 0; i < lengthValues.length; ++i) // violation: Use 'Arrays.fill(lengthValues, 0)' instead of a loop that assigns a constant.
			lengthValues[i] = 0;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_blocked_by_block_comment ===
class InputPreferBulkOperationArrayFillStraySemicolonBlockedByBlockCommentSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};; /* c */ ;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced ===
class InputPreferBulkOperationArrayFillStraySemicolonBracedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced_double ===
class InputPreferBulkOperationArrayFillStraySemicolonBracedDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braced_triple ===
class InputPreferBulkOperationArrayFillStraySemicolonBracedTripleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};;;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braceless ===
class InputPreferBulkOperationArrayFillStraySemicolonBracelessSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_braceless_double ===
class InputPreferBulkOperationArrayFillStraySemicolonBracelessDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;;;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_followed_by_statement ===
class InputPreferBulkOperationArrayFillStraySemicolonFollowedByStatementSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};; arr[0] = 1;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_line_comment_double ===
class InputPreferBulkOperationArrayFillStraySemicolonLineCommentDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};; // note
	}
}
// === end ===

// === case: array_fill_stray_semicolon_nested_under_if_double ===
class InputPreferBulkOperationArrayFillStraySemicolonNestedUnderIfDoubleSliceViolation {
	void m(boolean flag, int[] arr) {
		if (flag)
			for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
				arr[i] = 0;;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line ===
class InputPreferBulkOperationArrayFillStraySemicolonNextLineSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		}
		;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_next_line_double ===
class InputPreferBulkOperationArrayFillStraySemicolonNextLineDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		};
		;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_spaced ===
class InputPreferBulkOperationArrayFillStraySemicolonSpacedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		} ;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_spaced_double ===
class InputPreferBulkOperationArrayFillStraySemicolonSpacedDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		} ; ;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_tabbed ===
class InputPreferBulkOperationArrayFillStraySemicolonTabbedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		}	;
	}
}
// === end ===

// === case: array_fill_stray_semicolon_tabbed_double ===
class InputPreferBulkOperationArrayFillStraySemicolonTabbedDoubleSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
		}	;	;
	}
}
// === end ===

// === case: array_fill_string_literal_close_brace ===
class InputPreferBulkOperationArrayFillStringLiteralCloseBraceSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, "}")' instead of a loop that assigns a constant.
			arr[i] = "}";
		}
	}
}
// === end ===

// === case: array_fill_string_literal_open_brace ===
class InputPreferBulkOperationArrayFillStringLiteralOpenBraceSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) { // violation: Use 'Arrays.fill(arr, "{")' instead of a loop that assigns a constant.
			arr[i] = "{";
		}
	}
}
// === end ===

// === case: array_fill_string_null_value ===
class InputPreferBulkOperationArrayFillStringNullValueSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, null)' instead of a loop that assigns a constant.
			arr[i] = null;
	}
}
// === end ===

// === case: array_fill_string_value_with_escaped_quote ===
class InputPreferBulkOperationArrayFillStringValueWithEscapedQuoteSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, "a\"b")' instead of a loop that assigns a constant.
			arr[i] = "a\"b";
	}
}
// === end ===

// === case: array_fill_string_value_with_semicolon ===
class InputPreferBulkOperationArrayFillStringValueWithSemicolonSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, "a;b")' instead of a loop that assigns a constant.
			arr[i] = "a;b";
	}
}
// === end ===

// === case: array_fill_string_value_with_slashes ===
class InputPreferBulkOperationArrayFillStringValueWithSlashesSliceViolation {
	void m(String[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, "http://x")' instead of a loop that assigns a constant.
			arr[i] = "http://x";
	}
}
// === end ===

// === case: array_fill_super_value ===
class InputPreferBulkOperationArrayFillSuperValueSliceBase {
	int x;
}

class InputPreferBulkOperationArrayFillSuperValueSliceViolation extends InputPreferBulkOperationArrayFillSuperValueSliceBase {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, super.x)' instead of a loop that assigns a constant.
			arr[i] = super.x;
	}
}
// === end ===

// === case: array_fill_switch_case_pattern ===
class InputPreferBulkOperationArrayFillSwitchCasePatternSliceViolation {
	byte[] arr = new byte[3];

	void m(Object o) {
		switch (o) {
			case int[] arr -> {
				for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
					arr[i] = 0;
				System.out.println(arr.length);
			}
			default -> System.out.println(o);
		}
	}
}
// === end ===

// === case: array_fill_trailing_whitespace_after_terminator ===
class InputPreferBulkOperationArrayFillTrailingWhitespaceAfterTerminatorSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant.
			arr[i] = 0;
	}
}
// === end ===

// === case: array_fill_type_variable_value ===
class InputPreferBulkOperationArrayFillTypeVariableValueSliceViolation {
	<T> void m(T[] arr, T value) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, value)' instead of a loop that assigns a constant.
			arr[i] = value;
	}
}
// === end ===

// === case: array_fill_unary_minus_byte_into_int ===
class InputPreferBulkOperationArrayFillUnaryMinusByteIntoIntSliceViolation {
	void m(int[] arr, byte[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_double_into_boxed_double ===
class InputPreferBulkOperationArrayFillUnaryMinusDoubleIntoBoxedDoubleSliceViolation {
	void m(Double[] arr, double[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_double_into_double ===
class InputPreferBulkOperationArrayFillUnaryMinusDoubleIntoDoubleSliceViolation {
	void m(double[] arr, double[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_float_into_boxed_float ===
class InputPreferBulkOperationArrayFillUnaryMinusFloatIntoBoxedFloatSliceViolation {
	void m(Float[] arr, float[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_float_into_float ===
class InputPreferBulkOperationArrayFillUnaryMinusFloatIntoFloatSliceViolation {
	void m(float[] arr, float[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_long_into_boxed_long ===
class InputPreferBulkOperationArrayFillUnaryMinusLongIntoBoxedLongSliceViolation {
	void m(Long[] arr, long[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_long_into_long ===
class InputPreferBulkOperationArrayFillUnaryMinusLongIntoLongSliceViolation {
	void m(long[] arr, long[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_plus_byte_into_long ===
class InputPreferBulkOperationArrayFillUnaryMinusPlusByteIntoLongSliceViolation {
	void m(long[] arr, byte[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -+other[0])' instead of a loop that assigns a constant.
			arr[i] = -+other[0];
	}
}
// === end ===

// === case: array_fill_unary_minus_short_into_boxed_integer ===
class InputPreferBulkOperationArrayFillUnaryMinusShortIntoBoxedIntegerSliceViolation {
	void m(Integer[] arr, short[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -other[0])' instead of a loop that assigns a constant.
			arr[i] = -other[0];
	}
}
// === end ===

// === case: array_fill_unary_plus_char_into_int ===
class InputPreferBulkOperationArrayFillUnaryPlusCharIntoIntSliceViolation {
	void m(int[] arr, char[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, +other[0])' instead of a loop that assigns a constant.
			arr[i] = +other[0];
	}
}
// === end ===

// === case: array_fill_unary_plus_constant ===
class InputPreferBulkOperationArrayFillUnaryPlusConstantSliceViolation {
	void m(int[] arr, int[] other) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, +other[0])' instead of a loop that assigns a constant.
			arr[i] = +other[0];
	}
}
// === end ===

// === case: array_fill_unproven_value_into_boxed_integer ===
class InputPreferBulkOperationArrayFillUnprovenValueIntoBoxedIntegerSliceViolation {
	static class Outer<T> {
		class Inner {
			T item;
		}
	}

	static class Host extends Outer<Integer> {
		class Sub extends Inner {
			void m(Integer[] arr) {
				for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, item)' instead of a loop that assigns a constant.
					arr[i] = item;
			}
		}
	}
}
// === end ===

// === case: array_fill_value_contains_bracket_not_arraycopy ===
class InputPreferBulkOperationArrayFillValueContainsBracketNotArraycopySliceViolation {
	void m(int[] arr, int[] a, int[] b) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, -a[b[0]])' instead of a loop that assigns a constant.
			arr[i] = -a[b[0]];
	}
}
// === end ===

// === case: array_fill_value_contains_unary_plus_and_bracket ===
class InputPreferBulkOperationArrayFillValueContainsUnaryPlusAndBracketSliceViolation {
	void m(int[] arr, int[] otherArr) {
		for (var i = 0; i < arr.length; ++i) // violation: Use 'Arrays.fill(arr, +otherArr[0])' instead of a loop that assigns a constant.
			arr[i] = +otherArr[0];
	}
}
// === end ===