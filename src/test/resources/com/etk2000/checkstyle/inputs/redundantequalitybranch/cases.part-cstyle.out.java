package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: decl_c_style_array_matches_return_collapses ===
class InputRedundantEqualityDeclCStyleArrayMatchesReturnSliceViolation {
	int[] m(int[] a, int[] b) {
		return b;
	}
}
// === end ===