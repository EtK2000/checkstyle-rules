package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: paren_mixed_target_assign ===
class InputRedundantEqualityParenMixedTargetAssignSliceViolation {
	int r;

	void m(int a, int b) {
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			(r) = a;
		else
			r = b;
	}
}
// === end ===

// === case: paren_nested_target_assign ===
class InputRedundantEqualityParenNestedTargetAssignSliceViolation {
	int r;

	void m(int a, int b) {
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			((r)) = a;
		else
			((r)) = b;
	}
}
// === end ===

// === case: paren_target_assign ===
class InputRedundantEqualityParenTargetAssignSliceViolation {
	int m(int a, int b) {
		var r = a;
		if (r == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			(r) = r;
		else
			(r) = b;
		return ++r;
	}
}
// === end ===

// === case: paren_target_decl_return ===
class InputRedundantEqualityParenTargetDeclReturnSliceViolation {
	int m(int a, int b) {
		final int r;
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			(r) = a;
		else
			(r) = b;
		return r;
	}
}
// === end ===