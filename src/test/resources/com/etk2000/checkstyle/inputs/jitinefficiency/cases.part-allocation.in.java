package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: allocation_append_concat_and_empty_string_concat_on_one_line ===
class InputJitInefficiencyAllocationAppendConcatAndEmptyStringConcatOnOneLineSliceViolation {
	void m(StringBuilder sb, int a) {
		sb.append("" + a); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'. // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: allocation_append_concat_bracket_index_arithmetic ===
class InputJitInefficiencyAllocationAppendConcatBracketIndexArithmeticSliceViolation {
	void m(StringBuilder sb, String[] data, int n) {
		for (var i = 0; i < n; ++i)
			sb.append("row " + data[i + 1]); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_cast_receiver ===
class InputJitInefficiencyAllocationAppendConcatCastReceiverSliceViolation {
	void m(Object o, String b) {
		((StringBuilder) o).append("a" + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_char_array_cast_operand_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatCharArrayCastOperandBailsSliceViolation {
	void m(StringBuilder sb, String prefix, Object o) {
		// the brackets of an array cast are a sibling of the element type, not part of it
		sb.append(prefix + (char[]) o); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatCharArrayOperandBailsSliceViolation {
	void m(StringBuilder sb, String prefix, char[] chars) {
		// `prefix + chars` appends the array's toString, while append(char[]) appends its contents
		sb.append(prefix + chars); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_char_matrix_cast_operand ===
class InputJitInefficiencyAllocationAppendConcatCharMatrixCastOperandSliceViolation {
	void m(StringBuilder sb, String prefix, Object o) {
		// a char[][] has no append overload of its own, so both forms reach append(Object)
		sb.append(prefix + (char[][]) o); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_index_op_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatIndexOpCharArrayOperandBailsSliceViolation {
	private char[][] grid;

	void m(StringBuilder sb, String prefix) {
		sb.append(prefix + grid[0]); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_index_op_char_element_operand ===
class InputJitInefficiencyAllocationAppendConcatIndexOpCharElementOperandSliceViolation {
	private char[][] grid;

	void m(StringBuilder sb, String prefix) {
		// one index deeper is a char, which appends the same either way
		sb.append(prefix + grid[0][0]); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_leading_char_literal ===
class InputJitInefficiencyAllocationAppendConcatLeadingCharLiteralSliceViolation {
	void m(StringBuilder sb) {
		sb.append('a' + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_leading_dot_float ===
class InputJitInefficiencyAllocationAppendConcatLeadingDotFloatSliceViolation {
	void m(StringBuilder sb) {
		sb.append(.5 + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_leading_signed_dot_float ===
class InputJitInefficiencyAllocationAppendConcatLeadingSignedDotFloatSliceViolation {
	void m(StringBuilder sb) {
		sb.append(-.5 + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_leading_signed_number ===
class InputJitInefficiencyAllocationAppendConcatLeadingSignedNumberSliceViolation {
	void m(StringBuilder sb) {
		sb.append(-1 + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_lhs_literal ===
class InputJitInefficiencyAllocationAppendConcatLhsLiteralSliceViolation {
	void m(StringBuilder sb, String value) {
		sb.append("key=" + value); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_lhs_literal_three_operands ===
class InputJitInefficiencyAllocationAppendConcatLhsLiteralThreeOperandsSliceViolation {
	void m(StringBuilder sb, String b, String c) {
		sb.append("a" + b + c); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_lhs_literal_with_paren ===
class InputJitInefficiencyAllocationAppendConcatLhsLiteralWithParenSliceViolation {
	void m(StringBuilder sb, String b) {
		sb.append("x.append(" + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_lhs_second_of_chain ===
class InputJitInefficiencyAllocationAppendConcatLhsSecondOfChainSliceViolation {
	void m(StringBuilder sb, String x, String z) {
		sb.append(x).append("y" + z); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_lhs_var ===
class InputJitInefficiencyAllocationAppendConcatLhsVarSliceViolation {
	void m(StringBuilder sb, String value) {
		sb.append(value + "=tail"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_no_literal_operand ===
class InputJitInefficiencyAllocationAppendConcatNoLiteralOperandSliceViolation {
	void m(StringBuilder sb, String a, String b) {
		sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_numeric_leading_chain ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatNumericLeadingChainSliceViolation {
	void m(StringBuilder sb) {
		sb.append(1 + 2 + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_outer_this_receiver ===
class InputJitInefficiencyAllocationAppendConcatOuterThisReceiverSliceViolation {
	class Inner {
		void m(String a, String b) {
			InputJitInefficiencyAllocationAppendConcatOuterThisReceiverSliceViolation.this.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}

	private final StringBuilder sb = new StringBuilder();
}
// === end ===

// === case: allocation_append_concat_outer_this_receiver_self_reference_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatOuterThisReceiverSelfReferenceBailsSliceViolation {
	class Inner {
		void m(String x) {
			InputJitInefficiencyAllocationAppendConcatOuterThisReceiverSelfReferenceBailsSliceViolation.this.sb.append(x + sb.length()); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}

	private final StringBuilder sb = new StringBuilder();
}
// === end ===

// === case: allocation_append_concat_receiver_after_dot_operand ===
class InputJitInefficiencyAllocationAppendConcatReceiverAfterDotOperandSliceViolation {
	static class Holder {
		String sb = "h";
	}

	void m(StringBuilder sb, Holder foo) {
		sb.append("a" + foo.sb + "b"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_receiver_self_reference ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatReceiverSelfReferenceSliceViolation {
	void m(StringBuilder sb) {
		sb.append("a" + sb.length() + "b"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_receiver_self_reference_leading ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatReceiverSelfReferenceLeadingSliceViolation {
	void m(StringBuilder sb) {
		sb.append(sb.length() + "x"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_receiver_self_reference_var_leading ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatReceiverSelfReferenceVarLeadingSliceViolation {
	void m(StringBuilder sb, String value) {
		sb.append(value + sb.length() + "tail"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_receiver_substring_operand ===
class InputJitInefficiencyAllocationAppendConcatReceiverSubstringOperandSliceViolation {
	void m(StringBuilder sb, String sbExtra) {
		sb.append("a" + sbExtra + "b"); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_string_buffer_receiver ===
class InputJitInefficiencyAllocationAppendConcatStringBufferReceiverSliceViolation {
	void m(StringBuffer buf, String value) {
		buf.append("key=" + value); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_super_receiver ===
class InputJitInefficiencyAllocationAppendConcatSuperReceiverSliceViolationBase {
	protected final StringBuilder sb = new StringBuilder();
}

class InputJitInefficiencyAllocationAppendConcatSuperReceiverSliceViolation
		extends InputJitInefficiencyAllocationAppendConcatSuperReceiverSliceViolationBase {
	void m(String a, String b) {
		super.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_super_receiver_self_reference_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatSuperReceiverSelfReferenceBailsSliceViolationBase {
	protected final StringBuilder sb = new StringBuilder();
}

class InputJitInefficiencyAllocationAppendConcatSuperReceiverSelfReferenceBailsSliceViolation
		extends InputJitInefficiencyAllocationAppendConcatSuperReceiverSelfReferenceBailsSliceViolationBase {
	void m(String x) {
		// splitting would read the length after the first append rather than before it
		super.sb.append(x + super.sb.length()); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_this_as_argument ===
class InputJitInefficiencyAllocationAppendConcatThisAsArgumentSliceViolation {
	void m(StringBuilder sb, String x) {
		// `this` here names no receiver, so the operand does not alias one
		sb.append(x + render(this)); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}

	private String render(Object o) {
		return String.valueOf(o);
	}
}
// === end ===

// === case: allocation_append_concat_this_receiver_self_reference_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatThisReceiverSelfReferenceBailsSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	void m(String x) {
		this.sb.append(x + this.sb.length()); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_this_receiver_sibling_field ===
class InputJitInefficiencyAllocationAppendConcatThisReceiverSiblingFieldSliceViolation {
	private final String other = "o";
	private final StringBuilder sb = new StringBuilder();

	void m(String x) {
		// both sides resolve to a field name, so a different field reads as a different name
		this.sb.append(x + this.other); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_this_receiver_unrelated_operand ===
class InputJitInefficiencyAllocationAppendConcatThisReceiverUnrelatedOperandSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	void m(String x, String y) {
		this.sb.append(x + y); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_to_char_array_call_operand_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatToCharArrayCallOperandBailsSliceViolation {
	void m(StringBuilder sb, String prefix, String name) {
		// reflection spells the return [C, which is the same char[] under another name
		sb.append(prefix + name.toCharArray()); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_to_string_call_operand ===
class InputJitInefficiencyAllocationAppendConcatToStringCallOperandSliceViolation {
	void m(StringBuilder sb, String prefix, String name) {
		sb.append(prefix + name.trim()); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_unary_increment_operand ===
class InputJitInefficiencyAllocationAppendConcatUnaryIncrementOperandSliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("a" + ++i); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_var_alias_receiver ===
class InputJitInefficiencyAllocationAppendConcatVarAliasReceiverSliceViolation {
	void m(StringBuilder sb, String prefix, String name) {
		final var out = sb;
		out.append(prefix + name); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_var_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatVarCharArrayOperandBailsSliceViolation {
	void m(StringBuilder sb, String prefix, String name) {
		final var chars = name.toCharArray();
		sb.append(prefix + chars); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_append_concat_var_string_operand ===
class InputJitInefficiencyAllocationAppendConcatVarStringOperandSliceViolation {
	void m(StringBuilder sb, String prefix, String name) {
		final var trimmed = name.trim();
		sb.append(prefix + trimmed); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: allocation_boxed_constructor_space_before_paren ===
class InputJitInefficiencyAllocationBoxedConstructorSpaceBeforeParenSliceViolation {
	void m() {
		final var n = new Integer (42); // violation: Use 'Integer.valueOf(...)' instead of 'new Integer(...)'.
		System.out.println(n);
	}
}
// === end ===

// === case: allocation_empty_string_concat_array_access ===
class InputJitInefficiencyAllocationEmptyStringConcatArrayAccessSliceViolation {
	void m(int[] arr, int idx) {
		final var s = "" + arr[idx]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_block_comment_in_args ===
class InputJitInefficiencyAllocationEmptyStringConcatBlockCommentInArgsSliceViolation {
	void m(Object x) {
		final var s = "" + f(x /*,*/); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(Object o) {
		return o;
	}
}
// === end ===

// === case: allocation_empty_string_concat_call_arg_comparison_before_comma ===
class InputJitInefficiencyAllocationEmptyStringConcatCallArgComparisonBeforeCommaSliceViolation {
	void m(int a, int b, int c) {
		final var s = "" + f(a > b, c); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(boolean flag, int c) {
		return c;
	}
}
// === end ===

// === case: allocation_empty_string_concat_call_arg_comparison_ternary ===
class InputJitInefficiencyAllocationEmptyStringConcatCallArgComparisonTernarySliceViolation {
	void m(int x, int y, int p, int q) {
		final var s = "" + Math.max(x > y ? p : q, 0); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_chain ===
class InputJitInefficiencyAllocationEmptyStringConcatChainSliceViolation {
	void m(int a, int b) {
		final var s = "" + a + b; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_chain_reversed ===
class InputJitInefficiencyAllocationEmptyStringConcatChainReversedSliceViolation {
	void m(int a, int b) {
		final var s = a + b + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_char_literal ===
class InputJitInefficiencyAllocationEmptyStringConcatCharLiteralSliceViolation {
	void m() {
		final var s = "" + 'x'; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_escaped_quote_char_literal ===
class InputJitInefficiencyAllocationEmptyStringConcatEscapedQuoteCharLiteralSliceViolation {
	void m() {
		final var s = "" + f('\''); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(char c) {
		return c;
	}
}
// === end ===

// === case: allocation_empty_string_concat_generic_witness ===
class InputJitInefficiencyAllocationEmptyStringConcatGenericWitnessSliceViolation {
	interface Holder {
		<T> T get();
	}

	void m(Holder obj) {
		final var s = "" + obj.<String>get(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_index_comparison_ternary ===
class InputJitInefficiencyAllocationEmptyStringConcatIndexComparisonTernarySliceViolation {
	void m(int[] arr, int i, int j, int k) {
		final var s = "" + arr[i > 0 ? j : k]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_inside_call_arg ===
class InputJitInefficiencyAllocationEmptyStringConcatInsideCallArgSliceViolation {
	void m(int x, int y) {
		g("" + x, y); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}

	private void g(String a, int b) {
	}
}
// === end ===

// === case: allocation_empty_string_concat_inside_println ===
class InputJitInefficiencyAllocationEmptyStringConcatInsidePrintlnSliceViolation {
	void m(int x) {
		System.out.println("" + x); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: allocation_empty_string_concat_left ===
class InputJitInefficiencyAllocationEmptyStringConcatLeftSliceViolation {
	void m(int x) {
		final var s = "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_left_decoy_in_comment ===
class InputJitInefficiencyAllocationEmptyStringConcatLeftDecoyInCommentSliceViolation {
	void m(int x) {
		final var s = /* "" + */ "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_less_than_in_call_arg ===
class InputJitInefficiencyAllocationEmptyStringConcatLessThanInCallArgSliceViolation {
	void m(int a, int b) {
		final var s = "" + f(a < b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(boolean flag) {
		return flag;
	}
}
// === end ===

// === case: allocation_empty_string_concat_multi_arg_generic_witness ===
class InputJitInefficiencyAllocationEmptyStringConcatMultiArgGenericWitnessSliceViolation {
	interface Maker {
		<A, B> A make();
	}

	void m(Maker obj) {
		final var s = "" + obj.<Integer, String>make(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_multiline_continuation ===
class InputJitInefficiencyAllocationEmptyStringConcatMultilineContinuationSliceViolation {
	void m(Object foo, Object bar) {
		final var s = "" + foo // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
				+ bar;
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_nested_generic_witness ===
class InputJitInefficiencyAllocationEmptyStringConcatNestedGenericWitnessSliceViolation {
	interface Holder {
		<T> T get();
	}

	void m(Holder obj) {
		final var s = "" + obj.<java.util.List<String>>get(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_nested_plus_in_call ===
class InputJitInefficiencyAllocationEmptyStringConcatNestedPlusInCallSliceViolation {
	void m(int a, int b) {
		final var s = "" + f(a + b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(int v) {
		return v;
	}
}
// === end ===

// === case: allocation_empty_string_concat_parenthesized_comparison ===
class InputJitInefficiencyAllocationEmptyStringConcatParenthesizedComparisonSliceViolation {
	void m(int a, int b) {
		final var s = "" + (a > b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_plus_inside_char_literal ===
class InputJitInefficiencyAllocationEmptyStringConcatPlusInsideCharLiteralSliceViolation {
	void m() {
		final var s = "" + f('+'); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(char c) {
		return c;
	}
}
// === end ===

// === case: allocation_empty_string_concat_right ===
class InputJitInefficiencyAllocationEmptyStringConcatRightSliceViolation {
	void m(String name) {
		final var t = name + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(t);
	}
}
// === end ===

// === case: allocation_empty_string_concat_shift_in_call_arg ===
class InputJitInefficiencyAllocationEmptyStringConcatShiftInCallArgSliceViolation {
	void m(int a, int b) {
		final var s = "" + f(a >> b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(int v) {
		return v;
	}
}
// === end ===

// === case: allocation_empty_string_concat_string_literal_containing_stop_chars ===
class InputJitInefficiencyAllocationEmptyStringConcatStringLiteralContainingStopCharsSliceViolation {
	void m() {
		final var s = "" + f(",;)//"); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f(String v) {
		return v;
	}
}
// === end ===

// === case: allocation_empty_string_concat_ternary_true_branch ===
class InputJitInefficiencyAllocationEmptyStringConcatTernaryTrueBranchSliceViolation {
	void m(boolean cond, String a, String b) {
		final var s = cond ? "" + a : b; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_trailing_block_comment ===
class InputJitInefficiencyAllocationEmptyStringConcatTrailingBlockCommentSliceViolation {
	void m(Object foo) {
		final var s = "" + foo /* note */; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_trailing_line_comment ===
class InputJitInefficiencyAllocationEmptyStringConcatTrailingLineCommentSliceViolation {
	void m(Object foo) {
		final var s = "" + foo; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_empty_string_concat_two_on_one_line ===
class InputJitInefficiencyAllocationEmptyStringConcatTwoOnOneLineSliceViolation {
	void m(int x, int y) {
		g("" + x, "" + y); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string. // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}

	private void g(String a, String b) {
	}
}
// === end ===

// === case: allocation_new_string_comment_in_arg ===
class InputJitInefficiencyAllocationNewStringCommentInArgSliceViolation {
	void m(String existing) {
		final var b = new String(/* c */ existing); // violation: Use the String variable directly instead of wrapping it in 'new String(...)'.
		System.out.println(b);
	}
}
// === end ===

// === case: allocation_new_string_foreign_qualifier_bails ===
// skip-reason: cannot remove the redundant 'new String(...)' wrapper: this shape is not supported
class InputJitInefficiencyAllocationNewStringForeignQualifierBailsSliceViolation {
	static class Foreign {
		static class String {
			String(java.lang.String value) {
				System.out.println(value);
			}
		}
	}

	void m() {
		final var a = new Foreign.String("hello"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		System.out.println(a);
	}
}
// === end ===

// === case: allocation_new_string_fqn ===
class InputJitInefficiencyAllocationNewStringFqnSliceViolation {
	void m() {
		final var a = new java.lang.String("hello"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		System.out.println(a);
	}
}
// === end ===

// === case: allocation_new_string_literal ===
class InputJitInefficiencyAllocationNewStringLiteralSliceViolation {
	void m() {
		final var a = new String("hello"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		System.out.println(a);
	}
}
// === end ===

// === case: allocation_new_string_literal_escaped_quote ===
class InputJitInefficiencyAllocationNewStringLiteralEscapedQuoteSliceViolation {
	void m() {
		final var a = new String("a\"b"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		System.out.println(a);
	}
}
// === end ===

// === case: allocation_new_string_literal_with_paren ===
class InputJitInefficiencyAllocationNewStringLiteralWithParenSliceViolation {
	void m() {
		final var a = new String("a)b("); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		System.out.println(a);
	}
}
// === end ===

// === case: allocation_new_string_var ===
class InputJitInefficiencyAllocationNewStringVarSliceViolation {
	void m(String existing) {
		final var b = new String(existing); // violation: Use the String variable directly instead of wrapping it in 'new String(...)'.
		System.out.println(b);
	}
}
// === end ===

// === case: allocation_new_string_var_alias ===
class InputJitInefficiencyAllocationNewStringVarAliasSliceViolation {
	void m(String text) {
		final var str = text;
		System.out.println(new String(str)); // violation: Use the String variable directly instead of wrapping it in 'new String(...)'.
	}
}
// === end ===

// === case: allocation_string_buffer_explicit_type_bails ===
// skip-reason: cannot replace the local 'StringBuffer': this shape is not supported
class InputJitInefficiencyAllocationStringBufferExplicitTypeBailsSliceViolation {
	void m() {
		// only the class name inside the `new` is replaced, so an explicit declaration would be
		// left saying StringBuffer over a StringBuilder initializer
		final StringBuffer sb = new StringBuffer(); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		sb.append("x");
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_string_buffer_foreign_qualifier_bails ===
// skip-reason: cannot replace the local 'StringBuffer': this shape is not supported
class InputJitInefficiencyAllocationStringBufferForeignQualifierBailsSliceViolation {
	static class Foreign {
		static class StringBuffer {
		}
	}

	void m() {
		final var sb = new Foreign.StringBuffer(); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_string_buffer_fqn_constructor ===
class InputJitInefficiencyAllocationStringBufferFqnConstructorSliceViolation {
	void m() {
		final var sb = new java.lang.StringBuffer(); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_string_buffer_local ===
class InputJitInefficiencyAllocationStringBufferLocalSliceViolation {
	void m() {
		final var sb = new StringBuffer(); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		sb.append("x");
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_string_buffer_local_with_constructor_arg ===
class InputJitInefficiencyAllocationStringBufferLocalWithConstructorArgSliceViolation {
	void m() {
		final var sb = new StringBuffer("hi"); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_to_array_sized_annotated_type ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedAnnotatedTypeSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
	}

	void m(List<String> list) {
		final var a = list.toArray(new @A String[5]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_arithmetic_size_bails ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedArithmeticSizeBailsSliceViolation {
	void m(List<String> list, int n) {
		final var a = list.toArray(new String[n + 1]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_bare_ident_size ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedBareIdentSizeSliceViolation {
	void m(List<String> list, int n) {
		final var a = list.toArray(new String[n]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_cast_size_bails ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedCastSizeBailsSliceViolation {
	void m(List<String> list, double d) {
		final var a = list.toArray(new String[(int) d]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_hex_literal ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedHexLiteralSliceViolation {
	void m(List<String> list) {
		final var a = list.toArray(new String[0x0F]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_length_suffix_size ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedLengthSuffixSizeSliceViolation {
	void m(List<String> list, String key) {
		final var a = list.toArray(new String[key.length()]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_literal ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedLiteralSliceViolation {
	void m(List<String> list) {
		final var a = list.toArray(new String[5]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_negative_literal_size_bails ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedNegativeLiteralSizeBailsSliceViolation {
	void m(List<String> list) {
		// a negative size throws where `new String[0]` would not, so the value is not droppable
		final var a = list.toArray(new String[-1]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_other_receiver_size_bails ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedOtherReceiverSizeBailsSliceViolation {
	void m(List<String> list, List<String> other) {
		// a size() on a different collection is not this one's count, so dropping it changes the
		// returned array's length whenever the two differ
		final var a = list.toArray(new String[other.size()]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_qualified_type ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.Date
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedQualifiedTypeSliceViolation {
	void m(List<Date> list) {
		final var a = list.toArray(new java.util.Date[5]); // violation: Use 'toArray(new java.util.Date[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_side_effecting_size ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedSideEffectingSizeSliceViolation {
	void m(List<String> list, int x) {
		final var a = list.toArray(new String[x++]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_size_expr ===
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedSizeExprSliceViolation {
	void m(List<String> list) {
		final var b = list.toArray(new String[list.size()]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(b.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_ternary_size_bails ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedTernarySizeBailsSliceViolation {
	void m(List<String> list, boolean cond, int n) {
		final var a = list.toArray(new String[cond ? n : 1]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_this_qualified_size ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedThisQualifiedSizeSliceViolation {
	int n;

	void m(List<String> list) {
		final var a = list.toArray(new String[this.n]); // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_wrapped_call ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedWrappedCallSliceViolation {
	void m(List<String> list, int n) {
		final var a = list.toArray(new String[ // violation: Use 'toArray(new String[0])' instead of a sized array (faster on modern JVMs).
				n]);
		System.out.println(a.length);
	}
}
// === end ===