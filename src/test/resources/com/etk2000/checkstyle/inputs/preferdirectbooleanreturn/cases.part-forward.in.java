package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: forward_comments_on_header_then_and_paired_lines_merged ===
class InputPreferDirectBooleanReturnForwardCommentsOnHeaderThenAndPairedLinesMergedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // why // violation: Return the condition directly instead of an if returning boolean literals.
			return true; // then
		return false; // otherwise
	}
}
// === end ===

// === case: forward_in_braced_parent_leaves_unnecessary_braces ===
class InputPreferDirectBooleanReturnForwardInBracedParentLeavesUnnecessaryBracesSliceViolation {
	static class Inner {
		boolean m(boolean flag, boolean other) {
			if (other) {
				if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
					return true;
				return false;
			}
			return other;
		}
	}
}
// === end ===

// === case: forward_inline_method_brace_on_paired_return_line ===
class InputPreferDirectBooleanReturnForwardInlineMethodBraceOnPairedReturnLineSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false; }
}
// === end ===

// === case: forward_inline_mixed_tab_space_indent ===
class InputPreferDirectBooleanReturnForwardInlineMixedTabSpaceIndentSliceViolation {
	boolean m(boolean flag) {
	    if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
	    return false;
	}
}
// === end ===