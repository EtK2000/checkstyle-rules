package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: name_alpha_after_zebra ===
class InputFieldSortingNameAlphaAfterZebraSliceViolation {
	final int zebra = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_order_qualified_generic_type ===
// imports: java.util.Map
class InputFieldSortingNameOrderQualifiedGenericTypeSliceViolation {
	Map.Entry<String, Integer> zebra;
	Map.Entry<String, Integer> alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_annotated_line_count_window_reorders ===
class InputFieldSortingNameWithinDeclAnnotatedLineCountWindowReordersSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	@Deprecated // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int zeta = 42, alpha = 7;
}
// === end ===

// === case: name_within_decl_comment_escaped_line_terminator_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclCommentEscapedLineTerminatorSkipsSliceViolation {
	// \u000a
	String zebra, alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_continuation_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclContinuationCommentSkipsSliceViolation {
	String zebra, // note // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
			alpha;
}
// === end ===

// === case: name_within_decl_directive_on_annotation_line_reorders ===
class InputFieldSortingNameWithinDeclDirectiveOnAnnotationLineReordersSliceViolation {
	@Deprecated //$NON-NLS-1$ // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String zebra, alpha;
}
// === end ===

// === case: name_within_decl_directive_on_line_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration's line holds a tool directive, which may count names by position
class InputFieldSortingNameWithinDeclDirectiveOnLineSkipsSliceViolation {
	private String title = "Title", key = "k"; //$NON-NLS-2$ // violation: Field 'key' must appear before 'title' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_final_blank_names_not_split ===
class InputFieldSortingNameWithinDeclFinalBlankNamesNotSplitSliceViolation {
	final int beta, alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	InputFieldSortingNameWithinDeclFinalBlankNamesNotSplitSliceViolation() {
		alpha = 1;
		beta = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_annotation_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitAnnotationTrailingCommentSliceViolation {
	@Deprecated // why // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitAnnotationTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_array ===
class InputFieldSortingNameWithinDeclFinalSplitArraySliceViolation {
	final int[] beta = {1}, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitArraySliceViolation() {
		alpha = new int[2];
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentAboveSliceViolation {
	/* in pixels */
	final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_between_annotations ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentBetweenAnnotationsSliceViolation {
	@Deprecated /* why */ @SuppressWarnings("unused") // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentBetweenAnnotationsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_multiline_above_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentMultilineAboveAnnotationSliceViolation {
	/* in
	pixels */
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentMultilineAboveAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_c_style_array_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclFinalSplitCStyleArraySkipsSliceViolation {
	final int beta[] = {1}, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitCStyleArraySkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAboveSliceViolation {
	// in pixels
	final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_above_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAboveStaticSliceViolation {
	// px
	private static final int ALPHA, BETA = 1; // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_after_modifier ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierSliceViolation {
	final /* px */ int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_after_modifier_unspaced ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierUnspacedSliceViolation {
	final/* px */int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierUnspacedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesSliceViolation {
	private final int /* px */ alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private final int /* px */ alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	private static final int /* px */ ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineSliceViolation {
	private final int // px // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
			alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	private final int // px
			alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	private static final int // px
			ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineStaticSliceViolation {
	private static final int // px // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
			ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesStaticSliceViolation {
	private static final int /* px */ ALPHA, BETA = 1; // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_unspaced ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesUnspacedSliceViolation {
	final int/* px */alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesUnspacedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeSliceViolation {
	/* px */ final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_and_names ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAndNamesSliceViolation {
	/* a */ final int /* b */ alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAndNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	/* px */ private final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedStaticSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	/* px */ private static final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeStaticSliceViolation {
	/* px */ private static final int ALPHA, BETA = 1; // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_and_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAndAnnotationSliceViolation {
	// in pixels
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAndAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_and_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAndMultilineAnnotationSliceViolation {
	// in pixels
	@SuppressWarnings({ // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
			"unused"
	})
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAndMultilineAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_annotations ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenAnnotationsSliceViolation {
	@Deprecated // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	// why
	@SuppressWarnings("unused")
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenAnnotationsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_dependency_across_blank ===
class InputFieldSortingNameWithinDeclFinalSplitDependencyAcrossBlankSliceViolation {
	final int beta = 1, alpha, gamma = beta + 1; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value). // violation: Field 'gamma' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitDependencyAcrossBlankSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_dependency_order ===
class InputFieldSortingNameWithinDeclFinalSplitDependencyOrderSliceViolation {
	final int zeta = 1, alpha, beta = zeta; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'zeta' (final with inline value). // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitDependencyOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_group ===
class InputFieldSortingNameWithinDeclFinalSplitGroupSliceViolation {
	final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int gamma = 2; // violation: Field 'gamma' (final with inline value) must appear before final without inline value fields.
	int delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_in_order ===
class InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation {
	final int beta = 1, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).
	int delta;
	int charlie; // violation: Field 'charlie' must appear before 'delta' (alphabetical order, same type).

	InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_init_forward_read_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingNameWithinDeclFinalSplitGroupInitForwardReadSkipsSliceViolation {
	final int gamma = this.beta + 1, alpha, beta = Integer.parseInt("2"); // violation: Field 'alpha' (final without inline value) must not share a declaration with 'gamma' (final with inline value). // violation: Field 'beta' (final with inline value) must appear before final without inline value fields. // violation: Field 'gamma' must appear after 'beta' (dependency order).
	int delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupInitForwardReadSkipsSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_static_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitGroupStaticAnnotatedSliceViolation {
	@Deprecated // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
	private static final int ALPHA, BETA = 1;
	private static int gamma;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderSliceViolation {
	final int beta = 1, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAboveSliceViolation {
	// in pixels
	final int beta = 1, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_comment_ahead_of_names ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAheadOfNamesSliceViolation {
	final int /* px */ beta = 1, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAheadOfNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_javadoc_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitInOrderJavadocSkipsSliceViolation {
	/** In pixels. */
	final int beta = 1, alpha; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderJavadocSkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_static ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderStaticSliceViolation {
	private static final int BETA = 1, ALPHA; // violation: Field 'ALPHA' (final without inline value) must not share a declaration with 'BETA' (final with inline value).

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_three_names ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesSliceViolation {
	final int gamma = 1, alpha, beta; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'gamma' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesSliceViolation() {
		alpha = 2;
		beta = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_three_names_unsorted ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesUnsortedSliceViolation {
	final int gamma = 1, beta, alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type). // violation: Field 'beta' (final without inline value) must not share a declaration with 'gamma' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesUnsortedSliceViolation() {
		alpha = 2;
		beta = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderTrailingCommentSliceViolation {
	private final int beta = 1, alpha; // in pixels // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitInOrderTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_javadoc_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitJavadocSkipsSliceViolation {
	/** In pixels. */
	final int alpha, beta = 1; // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitJavadocSkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_modifier_line ===
class InputFieldSortingNameWithinDeclFinalSplitModifierLineSliceViolation {
	private // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitModifierLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSliceViolation {
	@SuppressWarnings({ // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
			"unused"
	})
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_multiline_annotation_closes_on_decl_line ===
class InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationClosesOnDeclLineSliceViolation {
	@SuppressWarnings({ // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.
			"unused"}) final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationClosesOnDeclLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_static ===
class InputFieldSortingNameWithinDeclFinalSplitStaticSliceViolation {
	private static final int ALPHA, BETA = 1; // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_static_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitStaticMultilineAnnotationSliceViolation {
	@SuppressWarnings({ // violation: Field 'BETA' (final with inline value) must appear before final without inline value fields.
			"unused"
	})
	private static final int ALPHA, BETA = 1;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_three_names ===
class InputFieldSortingNameWithinDeclFinalSplitThreeNamesSliceViolation {
	final int gamma, alpha = 1, beta; // violation: Field 'alpha' (final with inline value) must appear before final without inline value fields. // violation: Field 'beta' (final without inline value) must not share a declaration with 'alpha' (final with inline value).

	InputFieldSortingNameWithinDeclFinalSplitThreeNamesSliceViolation() {
		beta = 2;
		gamma = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_three_names_valued_last ===
class InputFieldSortingNameWithinDeclFinalSplitThreeNamesValuedLastSliceViolation {
	final int beta = 1, alpha, gamma = 2; // violation: Field 'alpha' (final without inline value) must not share a declaration with 'beta' (final with inline value). // violation: Field 'gamma' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitThreeNamesValuedLastSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitTrailingCommentSliceViolation {
	private final int alpha, beta = 1; // in pixels // violation: Field 'beta' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclFinalSplitTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_valued_names_not_split ===
class InputFieldSortingNameWithinDeclFinalValuedNamesNotSplitSliceViolation {
	final int beta = 1, alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_initialized_reorders ===
class InputFieldSortingNameWithinDeclInitializedReordersSliceViolation {
	int beta = 1, alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_inline_annotation ===
class InputFieldSortingNameWithinDeclInlineAnnotationSliceViolation {
	@Deprecated private int y, x; // violation: Field 'x' must appear before 'y' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_inline_annotation_c_style_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclInlineAnnotationCStyleSkipsSliceViolation {
	@Deprecated private int y[], x; // violation: Field 'x' (type 'int') must appear before 'y' (type 'int[]').
}
// === end ===

// === case: name_within_decl_inline_annotation_interior_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInlineAnnotationInteriorCommentSkipsSliceViolation {
	@Deprecated private int zebra, /* keep me */ alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_inline_annotation_wrapped ===
class InputFieldSortingNameWithinDeclInlineAnnotationWrappedSliceViolation {
	@Deprecated private int y, // violation: Field 'x' must appear before 'y' (alphabetical order, same type).
			x;
}
// === end ===

// === case: name_within_decl_interior_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInteriorCommentSkipsSliceViolation {
	String zebra, /* keep me */ alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_interior_comment_with_semicolon_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInteriorCommentWithSemicolonSkipsSliceViolation {
	String zebra, alpha /* x; y */; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_line_count_window_from_below_wrapped_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowFromBelowWrappedSkipsSliceViolation {
	private int zeta = 42, // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
			alpha = 7;
	// CHECKSTYLE IGNORE MagicNumber FOR -2 LINES
}
// === end ===

// === case: name_within_decl_line_count_window_one_line_reorders ===
class InputFieldSortingNameWithinDeclLineCountWindowOneLineReordersSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zeta = 42, alpha = 7; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_line_count_window_rewrap_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowRewrapSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zetaWithALongNameToForceAWrap = 42, alphaWithALongNameToForceAWrap = 7, betaWithALongNameToForceAWrap = 9; // violation: Field 'alphaWithALongNameToForceAWrap' must appear before 'zetaWithALongNameToForceAWrap' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_line_count_window_wrapped_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowWrappedSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zeta = 42, // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
			alpha = 7;
}
// === end ===

// === case: name_within_decl_multiline_annotation ===
class InputFieldSortingNameWithinDeclMultilineAnnotationSliceViolation {
	@SuppressWarnings({ // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
			"unused"
	})
	int zebra, alpha;
}
// === end ===

// === case: name_within_decl_non_final_mixed_not_split ===
class InputFieldSortingNameWithinDeclNonFinalMixedNotSplitSliceViolation {
	int beta = 1, alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_sorted_names_c_style_prev_declarator ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclSortedNamesCStylePrevDeclaratorSliceViolation {
	int alpha[], beta; // violation: Field 'beta' (type 'int') must appear before 'alpha' (type 'int[]').
}
// === end ===

// === case: name_within_decl_sorted_names_chunk_violation ===
class InputFieldSortingNameWithinDeclSortedNamesChunkViolationSliceViolation {
	final int a, b = 1; // violation: Field 'b' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingNameWithinDeclSortedNamesChunkViolationSliceViolation() {
		a = 2;
	}
}
// === end ===

// === case: name_within_decl_supplementary_char_value_reorders ===
class InputFieldSortingNameWithinDeclSupplementaryCharValueReordersSliceViolation {
	int zeta = "𝑥".length(), alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: name_within_decl_switch_directive_on_annotation_line_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclSwitchDirectiveOnAnnotationLineSkipsSliceViolation {
	@Deprecated // @formatter:off // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int zeta = 42,
			alpha = 7;
	// @formatter:on
}
// === end ===

// === case: name_within_decl_unsorted_reported_when_placed ===
class InputFieldSortingNameWithinDeclUnsortedReportedWhenPlacedSliceViolation {
	long alpha, zeta, beta; // violation: Field 'beta' must appear before 'zeta' (alphabetical order, same type).
	long gamma;
}
// === end ===

// === case: name_within_declaration_trailing_comment ===
class InputFieldSortingNameWithinDeclarationTrailingCommentSliceViolation {
	String zebra, alpha; // keep me // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_declaration_unsorted ===
class InputFieldSortingNameWithinDeclarationUnsortedSliceViolation {
	String zebra, alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: name_within_declaration_wraps ===
class InputFieldSortingNameWithinDeclarationWrapsSliceViolation {
	String wrapZebraaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, wrapAlphaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa; // violation: Field 'wrapAlphaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' must appear before 'wrapZebraaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (alphabetical order, same type).
}
// === end ===