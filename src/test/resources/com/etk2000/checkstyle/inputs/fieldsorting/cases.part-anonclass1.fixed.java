package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_anon_ctor_arg_reads_later_plain ===
class InputFieldSortingAnonClassAnonCtorArgReadsLaterPlainSliceViolation {
	final String label = "w";
	final Thread worker = new Thread(label) {
	};
}
// === end ===

// === case: anonclass_anon_plain_anon_plain_partial ===
class InputFieldSortingAnonClassAnonPlainAnonPlainPartialSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread first = new Thread() {}, second = new Thread() {};
}
// === end ===

// === case: anonclass_double_violation_same_field ===
class InputFieldSortingAnonClassDoubleViolationSameFieldSliceViolation {
	final String label = "w";
	final Thread beta = new Thread() {}, alpha = new Thread() {};
}
// === end ===

// === case: anonclass_lambda_forward_reference ===
class InputFieldSortingAnonClassLambdaForwardReferenceSliceViolation {
	final String name = "test";
	final Runnable action = () -> System.out.println(name);
}
// === end ===

// === case: anonclass_order_tie_released_together ===
class InputFieldSortingAnonClassOrderTieReleasedTogetherSliceViolation {
	final String label = "w";
	final Thread aLPHA = new Thread() {}, alpha = new Thread() {};
}
// === end ===