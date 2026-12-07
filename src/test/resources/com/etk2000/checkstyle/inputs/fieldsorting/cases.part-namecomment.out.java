package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: name_within_decl_final_split_comment_between_modifiers ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersSliceViolation {
	private /* px */ final int beta = 1;

	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedSliceViolation {
	@Deprecated
	private /* px */ final int beta = 1;

	@Deprecated
	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersAnnotatedStaticSliceViolation {
	@Deprecated
	private static /* px */ final int BETA = 1;

	@Deprecated
	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineSliceViolation {
	private // px
	final int beta = 1;

	private
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedSliceViolation {
	@Deprecated
	private // px
	final int beta = 1;

	@Deprecated
	private
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineAnnotatedStaticSliceViolation {
	@Deprecated
	private static // px
	final int BETA = 1;

	@Deprecated
	private static
	final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_line_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersLineStaticSliceViolation {
	private static // px
	final int BETA = 1;

	private static
	final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_modifiers_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenModifiersStaticSliceViolation {
	private static /* px */ final int BETA = 1;

	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_line_after_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationSliceViolation {
	@Deprecated
	// px
	private final int beta = 1;

	@Deprecated
	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_line_after_annotation_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentLineAfterAnnotationStaticSliceViolation {
	@Deprecated
	// px
	private static final int BETA = 1;

	@Deprecated
	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_after_modifier ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierSliceViolation {
	final /* in
	 * pixels */ int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_after_modifier_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierAnnotatedSliceViolation {
	@Deprecated
	final /* in
	 * pixels */ int beta = 1;

	@Deprecated
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAfterModifierAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_ahead_of_type ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeSliceViolation {
	/* in
	 * pixels */ final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_ahead_of_type_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeAnnotatedSliceViolation {
	@Deprecated
	/* in
	 * pixels */ final int beta = 1;

	@Deprecated
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineAheadOfTypeAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_between_modifiers ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersSliceViolation {
	private /* in
	 * pixels */ final int beta = 1;

	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_multiline_between_modifiers_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersAnnotatedSliceViolation {
	@Deprecated
	private /* in
	 * pixels */ final int beta = 1;

	@Deprecated
	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentMultilineBetweenModifiersAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===