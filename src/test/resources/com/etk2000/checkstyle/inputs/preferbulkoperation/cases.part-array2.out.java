package com.etk2000.checkstyle.inputs.preferbulkoperation;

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
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillCommentInTheBoundSliceViolation {
	void m(int[] arr) {
		Arrays.fill(arr, 0); // grid
	}
}
// === end ===

// === case: array_fill_comment_text_in_string_literal_kept ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillCommentTextInStringLiteralKeptSliceViolation {
	void m(String[] arr) {
		Arrays.fill(arr, "/* x */"); // x
	}
}
// === end ===

// === case: array_fill_directive_comment_skipped ===
// skip-reason: cannot use the bulk operation: a comment inside the loop is a tool directive or holds an escaped line break, which merging it into one trailing comment would change
class InputPreferBulkOperationArrayFillDirectiveCommentSkippedSliceViolation {
	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i) // @formatter:off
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

// === case: array_fill_one_liner ===
// imports: java.util.Arrays
class InputPreferBulkOperationArrayFillOneLinerSliceViolation {
	void m(int[] arr) {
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