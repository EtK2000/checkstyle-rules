package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: name_within_decl_final_split_comment_between_modifiers ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersSliceViolation {
	private /* px */ final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private /* px */ final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	private static /* px */ final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineSliceViolation {
	private // px // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private // px
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	private static // px
	final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineStaticSliceViolation {
	private static // px // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersStaticSliceViolation {
	private static /* px */ final int ALPHA, BETA = 1; // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_line_after_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	// px
	private final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_line_after_annotation_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	// px
	private static final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_after_modifier ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierSliceViolation {
	final /* in // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	 * pixels */ int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_after_modifier_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final /* in
	 * pixels */ int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_ahead_of_type ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeSliceViolation {
	/* in
	 * pixels */ final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_ahead_of_type_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	/* in
	 * pixels */ final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_between_modifiers ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersSliceViolation {
	private /* in // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	 * pixels */ final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_between_modifiers_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private /* in
	 * pixels */ final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===