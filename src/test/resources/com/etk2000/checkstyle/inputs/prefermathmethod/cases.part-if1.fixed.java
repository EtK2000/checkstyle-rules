package com.etk2000.checkstyle.inputs.prefermathmethod;

// === case: if_init_overwrite_merge_into_decl ===
class InputPreferMathMethodIfInitOverwriteMergeIntoDeclSliceViolation {
	void m(int a, int b) {
		final var r = Math.max(a, b);
		System.out.println(r);
	}
}
// === end ===

// === case: if_max_array_target_split_by_comment_refuses ===
// skip-reason: cannot rewrite the if-else: this shape is not supported
class InputPreferMathMethodIfMaxArrayTargetSplitByCommentRefusesSliceViolation {
	void m(int a, int b, int[] r, int i) {
		if (a > b) {
			r[/* idx */
					i] = a;
		}
		else
			r[i] = b;
	}
}
// === end ===

// === case: if_max_bare_return_below_no_collapse ===
class InputPreferMathMethodIfMaxBareReturnBelowNoCollapseSliceViolation {
	void m(int a, int b) {
		final int r;
		r = Math.max(a, b);
		return;
	}
}
// === end ===

// === case: if_max_decl_return_expression_falls_back_to_bare ===
class InputPreferMathMethodIfMaxDeclReturnExpressionFallsBackToBareSliceViolation {
	int m(int a, int b) {
		final int r;
		r = Math.max(a, b);
		return r + 1;
	}
}
// === end ===