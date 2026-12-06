package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: for_each_add_all_dotted_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDottedTargetTypeWitnessSliceViolation {
	List<String> target;

	void m(List<String> source) {
		target.addAll(source);
	}
}
// === end ===