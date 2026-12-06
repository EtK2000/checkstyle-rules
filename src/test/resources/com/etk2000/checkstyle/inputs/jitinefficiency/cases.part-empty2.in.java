package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: empty_string_concat_pattern_variable_bitwise_or_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableBitwiseOrBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o, boolean flag) {
		if (flag | o instanceof String chars)
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_braceless_body ===
class InputJitInefficiencyEmptyStringConcatPatternVariableBracelessBodySliceViolation {
	char[] chars = { 'h', 'i' };

	void m(Object o) {
		// a braceless body that is an expression statement is an EXPR, like the condition is, so
		// telling them apart by token type would read this as the field
		if (o instanceof String chars)
			System.out.println("" + chars); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableCharArrayBailsSliceViolation {
	String m(Object o) {
		// the binding hangs off the instanceof, not off any enclosing scope's child list
		if (o instanceof char[] arr)
			return "" + arr; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_left_operand_of_and_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableLeftOperandOfAndBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	boolean m(Object o) {
		// the left operand runs before the match, so this reads the field, not the pattern
		return ("" + chars).isEmpty() && o instanceof String chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_negated_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableNegatedBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o) {
		// the branch is taken when the match FAILED, so this is the field and not the pattern
		if (!(o instanceof String chars))
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_or_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableOrOperandBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o, boolean flag) {
		// the left operand alone can take the branch, so the pattern is not assigned here
		if (flag || o instanceof String chars)
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_out_of_scope_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableOutOfScopeBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o) {
		if (o instanceof String chars)
			System.out.println(chars);
		// the pattern is out of scope here, so this is the char[] field and not the String
		return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_paren_right_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableParenRightOperandBailsSliceViolation {
	String chars = "x";

	boolean m(Object o) {
		// a fully parenthesized right operand is not the && node's last child, the RPAREN is
		return o instanceof char[] chars && (("" + chars).isEmpty()); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_right_operand_of_and ===
class InputJitInefficiencyEmptyStringConcatPatternVariableRightOperandOfAndSliceViolation {
	char[] chars = { 'h', 'i' };

	boolean m(Object o) {
		// the right operand runs only once the match is made, so this is the String pattern
		return o instanceof String chars && ("" + chars).isEmpty(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_shadows_field ===
class InputJitInefficiencyEmptyStringConcatPatternVariableShadowsFieldSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o) {
		// inside the branch the pattern governs, the pattern shadows the field, so this is a
		// String and the rewrite is legal
		if (o instanceof String chars)
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_string_operand ===
class InputJitInefficiencyEmptyStringConcatPatternVariableStringOperandSliceViolation {
	String m(Object o) {
		if (o instanceof String text)
			return "" + text; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===

// === case: empty_string_concat_qualified_owner_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatQualifiedOwnerCharArrayBailsSliceViolation {
	static class Outer {
		static class Inner {
			char[] v = { 'h', 'i' };
		}
	}

	String dump() {
		// the local's declared type is written qualified, which only a dotted lookup resolves
		final Outer.Inner box = new Outer.Inner();
		return "" + box.v; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_bare_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordAccessorBareCharArrayBailsSliceViolation(char[] data) {
	String dump() {
		// an implicit accessor is no METHOD_DEF, so the component is what names its return type
		return "" + data(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_bare_string_operand ===
record InputJitInefficiencyEmptyStringConcatRecordAccessorBareStringOperandSliceViolation(String name) {
	String dump() {
		return "" + name(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatRecordAccessorCharArrayBailsSliceViolation {
	record Payload(char[] buf) {}

	String m(Payload p) {
		// an implicit accessor has no METHOD_DEF, so its type comes from the component
		return "" + p.buf(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_string_operand ===
class InputJitInefficiencyEmptyStringConcatRecordAccessorStringOperandSliceViolation {
	record Payload(String name) {}

	String m(Payload p) {
		return "" + p.name(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_this_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordAccessorThisCharArrayBailsSliceViolation(char[] data) {
	String dump() {
		// the qualified spelling must reach the same component the bare one does
		return "" + this.data(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatRecordComponentCharArrayBailsSliceViolation {
	record Payload(char[] chars) {
		String dump() {
			// a component hangs off the RECORD_DEF rather than its body, so a body-only scan
			// misses it and the operand reads as unknown
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_array_accessor_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsArrayAccessorBailsSliceViolation(char[]... rows) {
	String dump() {
		return "" + rows()[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_array_bare_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsArrayBareBailsSliceViolation(char[]... rows) {
	String dump() {
		// the component declares a dimension of its own, so the varargs one is the second, not the
		// only: reading it as char[] would make this element read as a scalar char
		return "" + rows[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_array_this_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsArrayThisBailsSliceViolation(char[]... rows) {
	String dump() {
		return "" + this.rows[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_array_whole_operand ===
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsArrayWholeOperandSliceViolation(char[]... rows) {
	String dump() {
		// char[][] is not char[], so this one is safe to rewrite and must not be over-suppressed
		return "" + rows; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsCharArrayBailsSliceViolation(char... cs) {
	String dump() {
		// a component's binding already carries the varargs dimension, so the bare read must not
		// add a second one and report char[][]
		return "" + cs; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_string_operand ===
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsStringOperandSliceViolation(String... xs) {
	String dump() {
		return "" + xs; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_this_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsThisCharArrayBailsSliceViolation(char... cs) {
	String dump() {
		// the qualified spelling reads the component's type directly, with no dimension to re-add
		return "" + this.cs; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_same_file_char_array_call_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatSameFileCharArrayCallBailsSliceViolation {
	private char[] buf;

	String dump() {
		// resolved from the declaration rather than reflection, so it is spelled char[] not [C
		return "" + mk(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}

	private char[] mk() {
		return buf;
	}
}
// === end ===

// === case: empty_string_concat_super_qualified_char_array_call_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatSuperQualifiedCharArrayCallBailsSliceViolationBase {
	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}

class InputJitInefficiencyEmptyStringConcatSuperQualifiedCharArrayCallBailsSliceViolation
		extends InputJitInefficiencyEmptyStringConcatSuperQualifiedCharArrayCallBailsSliceViolationBase {
	String m() {
		// a super. qualifier names a method the supertypes declare
		return "" + super.pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_switch_expression ===
class InputJitInefficiencyEmptyStringConcatSwitchExpressionSliceViolation {
	String m(int kind) {
		final String label = "" + switch (kind) { case 1 -> "a"; default -> "b"; }; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return label;
	}
}
// === end ===

// === case: empty_string_concat_switch_expression_operand_plus ===
class InputJitInefficiencyEmptyStringConcatSwitchExpressionOperandPlusSliceViolation {
	String m(int kind, String a, String b) {
		final String label = "" + switch (kind) { case 1 -> a + b; default -> "c"; }; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return label;
	}
}
// === end ===

// === case: empty_string_concat_ternary_char_array_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTernaryCharArrayOperandBailsSliceViolation {
	void m(boolean flag, char[] a, char[] b) {
		// both branches agree on char[], so the whole ternary is one
		final var s = "" + (flag ? a : b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_ternary_char_array_paren_condition_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTernaryCharArrayParenConditionBailsSliceViolation {
	char[] a = { 'h', 'i' };
	char[] b = { 'y', 'o' };

	String m(int n) {
		// a grouping paren is a sibling, so it takes the slot the condition would sit in
		return "" + ((n > 0) ? a : b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_ternary_char_array_paren_false_branch_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTernaryCharArrayParenFalseBranchBailsSliceViolation {
	char[] a = { 'h', 'i' };
	char[] b = { 'y', 'o' };

	String m(boolean flag) {
		// the last child here is the RPAREN, not the branch
		return "" + (flag ? a : (b)); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_ternary_mixed_operand ===
class InputJitInefficiencyEmptyStringConcatTernaryMixedOperandSliceViolation {
	void m(boolean flag, char[] a, String b) {
		// the branches disagree, so no type is resolved and the rewrite goes ahead
		final var s = "" + (flag ? a : b); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_text_block_bail ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTextBlockBailSliceViolation {
	void m() {
		final var s = """
				body
				""" + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_this_qualified_char_array_call_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatThisQualifiedCharArrayCallBailsSliceViolation {
	char[] pick() {
		return new char[] { 'h', 'i' };
	}

	String m() {
		// a this. qualifier names a method of this very type, exactly as the bare spelling does
		return "" + this.pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_to_char_array_call_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatToCharArrayCallOperandBailsSliceViolation {
	void m(String name) {
		// reflection spells this return [C rather than char[]; both name the same type
		final var s = "" + name.toCharArray(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_to_string_call_operand ===
class InputJitInefficiencyEmptyStringConcatToStringCallOperandSliceViolation {
	void m(String name) {
		final var s = "" + name.trim(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_var_char_array_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatVarCharArrayOperandBailsSliceViolation {
	void m(String name) {
		final var chars = name.toCharArray();
		final var s = "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_var_string_operand ===
class InputJitInefficiencyEmptyStringConcatVarStringOperandSliceViolation {
	void m(String name) {
		final var trimmed = name.trim();
		final var s = "" + trimmed; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_varargs_char_array_element_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatVarargsCharArrayElementOperandBailsSliceViolation {
	String m(char[]... rows) {
		return "" + rows[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_varargs_char_array_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatVarargsCharArrayOperandBailsSliceViolation {
	String m(char... cs) {
		// the ELLIPSIS carries the dimension the declared type does not spell
		return "" + cs; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_varargs_char_array_whole_operand ===
class InputJitInefficiencyEmptyStringConcatVarargsCharArrayWholeOperandSliceViolation {
	String m(char[]... rows) {
		return "" + rows; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_varargs_char_element_operand ===
class InputJitInefficiencyEmptyStringConcatVarargsCharElementOperandSliceViolation {
	String m(char... cs) {
		return "" + cs[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_varargs_string_element_operand ===
class InputJitInefficiencyEmptyStringConcatVarargsStringElementOperandSliceViolation {
	String m(String... names) {
		return "" + names[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_varargs_string_operand ===
class InputJitInefficiencyEmptyStringConcatVarargsStringOperandSliceViolation {
	String m(String... names) {
		return "" + names; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===