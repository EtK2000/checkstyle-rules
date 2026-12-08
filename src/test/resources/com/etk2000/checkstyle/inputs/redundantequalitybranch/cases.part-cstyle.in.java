package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: decl_c_style_array_matches_return_collapses ===
class InputRedundantEqualityDeclCStyleArrayMatchesReturnSliceViolation {
	int[] m(int[] a, int[] b) {
		final int r[];
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			r = a;
		else
			r = b;
		return r;
	}
}
// === end ===