package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: earlier_call_writer_nested_in_expression ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterNestedInExpressionSliceViolation {
	int base = 1 + bump(), count = 0;

	private int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: earlier_commented_write ===
class InputExplicitInitEarlierCommentedWriteSliceViolation {
	int base = /* this.count = 5 */ 1, count;
}
// === end ===

// === case: earlier_compound_concat_literal_no_to_string ===
class InputExplicitInitEarlierCompoundConcatLiteralNoToStringSliceViolation {
	private String text = "", label = text += "y", value;

	@Override
	public String toString() {
		value = "z";
		return "x";
	}
}
// === end ===

// === case: earlier_compound_concat_this_to_string_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCompoundConcatThisToStringWritesSliceViolation {
	private String text = "", label = text += this, value = null;

	@Override
	public String toString() {
		value = "z";
		return "x";
	}
}
// === end ===

// === case: earlier_external_call_named_like_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallNamedLikeWriterSliceViolation {
	private final StringBuilder log = new StringBuilder(), copy = log.append('x');
	private int count = 0;

	private void append() {
		count = 5;
	}
}
// === end ===