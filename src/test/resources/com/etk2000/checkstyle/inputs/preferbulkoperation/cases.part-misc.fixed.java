package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: collections_add_all_nested_loop_var_element ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllNestedLoopVarElementSliceViolation {
	void m(List<String> target, String[][] grid) {
		for (var row : grid)
			Collections.addAll(target, row);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_scope ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInScopeSliceViolation {
	void m(List<String> target, Object o) {
		if (o instanceof String[] arr)
			Collections.addAll(target, arr);
	}
}
// === end ===