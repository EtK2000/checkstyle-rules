package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: allocation_append_concat_this_receiver_self_reference_bails ===
// skip-reason: cannot rewrite the string concatenation inside 'append(...)': this shape is not supported
class InputJitInefficiencyAllocationAppendConcatThisReceiverSelfReferenceBailsSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	void m(String x) {
		sb.append(x + sb.length());
	}
}
// === end ===

// === case: allocation_append_concat_this_receiver_sibling_field ===
class InputJitInefficiencyAllocationAppendConcatThisReceiverSiblingFieldSliceViolation {
	private final String other = "o";
	private final StringBuilder sb = new StringBuilder();

	void m(String x) {
		// both sides resolve to a field name, so a different field reads as a different name
		sb.append(x).append(other);
	}
}
// === end ===

// === case: allocation_append_concat_this_receiver_unrelated_operand ===
class InputJitInefficiencyAllocationAppendConcatThisReceiverUnrelatedOperandSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	void m(String x, String y) {
		sb.append(x).append(y);
	}
}
// === end ===

// === case: allocation_empty_string_concat_nested_generic_witness ===
// imports: java.util.List
class InputJitInefficiencyAllocationEmptyStringConcatNestedGenericWitnessSliceViolation {
	interface Holder {
		<T> T get();
	}

	void m(Holder obj) {
		final var s = String.valueOf(obj.<List<String>>get());
		System.out.println(s);
	}
}
// === end ===

// === case: allocation_string_buffer_explicit_type_bails ===
// skip-reason: cannot replace the local 'StringBuffer': this shape is not supported
class InputJitInefficiencyAllocationStringBufferExplicitTypeBailsSliceViolation {
	void m() {
		// only the class name inside the `new` is replaced, so an explicit declaration would be
		// left saying StringBuffer over a StringBuilder initializer
		final var sb = new StringBuilder();
		sb.append("x");
		System.out.println(sb);
	}
}
// === end ===

// === case: allocation_to_array_sized_qualified_type ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.Date
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedQualifiedTypeSliceViolation {
	void m(List<Date> list) {
		final var a = list.toArray(new Date[5]);
		System.out.println(a.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_size_expr ===
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedSizeExprSliceViolation {
	void m(List<String> list) {
		final var b = list.toArray(String[]::new);
		System.out.println(b.length);
	}
}
// === end ===

// === case: allocation_to_array_sized_this_qualified_size ===
// skip-reason: cannot rewrite the presized 'toArray(...)': this shape is not supported
// imports: java.util.List
class InputJitInefficiencyAllocationToArraySizedThisQualifiedSizeSliceViolation {
	int n;

	void m(List<String> list) {
		final var a = list.toArray(new String[n]);
		System.out.println(a.length);
	}
}
// === end ===