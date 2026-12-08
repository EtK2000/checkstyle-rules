package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: paren_mixed_target_assign ===
class InputRedundantEqualityParenMixedTargetAssignSliceViolation {
	int r;

	void m(int a, int b) {
		r = b;
	}
}
// === end ===

// === case: paren_nested_target_assign ===
class InputRedundantEqualityParenNestedTargetAssignSliceViolation {
	int r;

	void m(int a, int b) {
		r = b;
	}
}
// === end ===

// === case: paren_target_assign ===
class InputRedundantEqualityParenTargetAssignSliceViolation {
	int m(int a, int b) {
		var r = a;
		r = b;
		return ++r;
	}
}
// === end ===

// === case: paren_target_decl_return ===
class InputRedundantEqualityParenTargetDeclReturnSliceViolation {
	int m(int a, int b) {
		return b;
	}
}
// === end ===