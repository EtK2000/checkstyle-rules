package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: name_within_decl_final_split_group ===
class InputFieldSortingNameWithinDeclFinalSplitGroupSliceViolation {
	final int beta = 1, gamma = 2;

	final int alpha;
	int delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_in_order ===
// multi-fix-expected
class InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation {
	final int beta = 1, alpha;
	int charlie, delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_inline_annotation ===
class InputFieldSortingNameWithinDeclInlineAnnotationSliceViolation {
	@Deprecated
	private int x, y;
}
// === end ===

// === case: name_within_decl_inline_annotation_c_style_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclInlineAnnotationCStyleSkipsSliceViolation {
	@Deprecated
	private int y[], x;
}
// === end ===

// === case: name_within_decl_inline_annotation_interior_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInlineAnnotationInteriorCommentSkipsSliceViolation {
	@Deprecated
	private int zebra, /* keep me */ alpha;
}
// === end ===

// === case: name_within_decl_inline_annotation_wrapped ===
class InputFieldSortingNameWithinDeclInlineAnnotationWrappedSliceViolation {
	@Deprecated
	private int x, y;
}
// === end ===