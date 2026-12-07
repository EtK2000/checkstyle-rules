package com.etk2000.checkstyle.inputs.jitinefficiency;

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
		final var box = new Outer.Inner();
		return "" + box.v;
	}
}
// === end ===

// === case: empty_string_concat_record_accessor_this_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordAccessorThisCharArrayBailsSliceViolation(char[] data) {
	String dump() {
		// the qualified spelling must reach the same component the bare one does
		return "" + data();
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_array_this_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsArrayThisBailsSliceViolation(char[]... rows) {
	String dump() {
		return "" + rows[0];
	}
}
// === end ===

// === case: empty_string_concat_record_component_varargs_this_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
record InputJitInefficiencyEmptyStringConcatRecordComponentVarargsThisCharArrayBailsSliceViolation(char... cs) {
	String dump() {
		// the qualified spelling reads the component's type directly, with no dimension to re-add
		return "" + cs;
	}
}
// === end ===

// === case: empty_string_concat_switch_expression ===
class InputJitInefficiencyEmptyStringConcatSwitchExpressionSliceViolation {
	String m(int kind) {
		final var label = String.valueOf(switch (kind) {
			case 1 -> "a";
			default -> "b";
		});
		return label;
	}
}
// === end ===

// === case: empty_string_concat_switch_expression_operand_plus ===
class InputJitInefficiencyEmptyStringConcatSwitchExpressionOperandPlusSliceViolation {
	String m(int kind, String a, String b) {
		final String label = String.valueOf(switch (kind) {
			case 1 -> a + b;
			default -> "c";
		});
		return label;
	}
}
// === end ===

// === case: empty_string_concat_ternary_char_array_paren_condition_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTernaryCharArrayParenConditionBailsSliceViolation {
	char[] a = { 'h', 'i' }, b = { 'y', 'o' };

	String m(int n) {
		// a grouping paren is a sibling, so it takes the slot the condition would sit in
		return "" + ((n > 0) ? a : b);
	}
}
// === end ===

// === case: empty_string_concat_ternary_char_array_paren_false_branch_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatTernaryCharArrayParenFalseBranchBailsSliceViolation {
	char[] a = { 'h', 'i' }, b = { 'y', 'o' };

	String m(boolean flag) {
		// the last child here is the RPAREN, not the branch
		return "" + (flag ? a : (b));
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
		return "" + pick();
	}
}
// === end ===