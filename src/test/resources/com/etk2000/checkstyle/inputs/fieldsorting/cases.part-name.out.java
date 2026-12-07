package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: name_alpha_after_zebra ===
class InputFieldSortingNameAlphaAfterZebraSliceViolation {
	final int alpha = 2, zebra = 1;
}
// === end ===

// === case: name_order_qualified_generic_type ===
// imports: java.util.Map
class InputFieldSortingNameOrderQualifiedGenericTypeSliceViolation {
	Map.Entry<String, Integer> alpha, zebra;
}
// === end ===

// === case: name_within_decl_annotated_line_count_window_reorders ===
class InputFieldSortingNameWithinDeclAnnotatedLineCountWindowReordersSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	@Deprecated
	private int alpha = 7, zeta = 42;
}
// === end ===

// === case: name_within_decl_comment_escaped_line_terminator_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclCommentEscapedLineTerminatorSkipsSliceViolation {
	// \u000a
	String zebra, alpha;
}
// === end ===

// === case: name_within_decl_continuation_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclContinuationCommentSkipsSliceViolation {
	String zebra, // note
			alpha;
}
// === end ===

// === case: name_within_decl_directive_on_annotation_line_reorders ===
class InputFieldSortingNameWithinDeclDirectiveOnAnnotationLineReordersSliceViolation {
	@Deprecated //$NON-NLS-1$
	String alpha, zebra;
}
// === end ===

// === case: name_within_decl_directive_on_line_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration's line holds a tool directive, which may count names by position
class InputFieldSortingNameWithinDeclDirectiveOnLineSkipsSliceViolation {
	private String title = "Title", key = "k"; //$NON-NLS-2$
}
// === end ===

// === case: name_within_decl_final_blank_names_not_split ===
class InputFieldSortingNameWithinDeclFinalBlankNamesNotSplitSliceViolation {
	final int alpha, beta;

	InputFieldSortingNameWithinDeclFinalBlankNamesNotSplitSliceViolation() {
		alpha = 1;
		beta = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitAnnotatedSliceViolation {
	@Deprecated
	private final int beta = 1;

	@Deprecated
	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_annotation_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitAnnotationTrailingCommentSliceViolation {
	@Deprecated // why
	final int beta = 1;

	@Deprecated
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitAnnotationTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_array ===
class InputFieldSortingNameWithinDeclFinalSplitArraySliceViolation {
	final int[] beta = {1};

	final int[] alpha;

	InputFieldSortingNameWithinDeclFinalSplitArraySliceViolation() {
		alpha = new int[2];
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentAboveSliceViolation {
	/* in pixels */
	final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_between_annotations ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentBetweenAnnotationsSliceViolation {
	@Deprecated /* why */ @SuppressWarnings("unused")
	final int beta = 1;

	@Deprecated @SuppressWarnings("unused")
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentBetweenAnnotationsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_block_comment_multiline_above_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitBlockCommentMultilineAboveAnnotationSliceViolation {
	/* in
	pixels */
	@Deprecated
	final int beta = 1;

	@Deprecated
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitBlockCommentMultilineAboveAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_c_style_array_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclFinalSplitCStyleArraySkipsSliceViolation {
	final int beta[] = {1}, alpha;

	InputFieldSortingNameWithinDeclFinalSplitCStyleArraySkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAboveSliceViolation {
	// in pixels
	final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_above_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAboveStaticSliceViolation {
	// px
	private static final int BETA = 1;

	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_after_modifier ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierSliceViolation {
	final /* px */ int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_after_modifier_unspaced ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierUnspacedSliceViolation {
	final/* px */int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAfterModifierUnspacedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesSliceViolation {
	private final int beta = 1;

	private final int /* px */ alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedSliceViolation {
	@Deprecated
	private final int beta = 1;

	@Deprecated
	private final int /* px */ alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesAnnotatedStaticSliceViolation {
	@Deprecated
	private static final int BETA = 1;

	@Deprecated
	private static final int /* px */ ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineSliceViolation {
	private final int // px
			beta = 1;

	private final int
			alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedSliceViolation {
	@Deprecated
	private final int // px
			beta = 1;

	@Deprecated
	private final int
			alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineAnnotatedStaticSliceViolation {
	@Deprecated
	private static final int // px
			BETA = 1;

	@Deprecated
	private static final int
			ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_line_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesLineStaticSliceViolation {
	private static final int // px
			BETA = 1;

	private static final int
			ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesStaticSliceViolation {
	private static final int BETA = 1;

	private static final int /* px */ ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_names_unspaced ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesUnspacedSliceViolation {
	final int beta = 1;

	final int /* px */alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfNamesUnspacedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeSliceViolation {
	/* px */ final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_and_names ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAndNamesSliceViolation {
	/* a */ final int beta = 1;

	final int /* b */ alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAndNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedSliceViolation {
	@Deprecated
	/* px */ private final int beta = 1;

	@Deprecated
	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_annotated_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeAnnotatedStaticSliceViolation {
	@Deprecated
	/* px */ private static final int BETA = 1;

	@Deprecated
	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_ahead_of_type_static ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAheadOfTypeStaticSliceViolation {
	/* px */ private static final int BETA = 1;

	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_and_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAndAnnotationSliceViolation {
	// in pixels
	@Deprecated
	final int beta = 1;

	@Deprecated
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAndAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_and_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitCommentAndMultilineAnnotationSliceViolation {
	// in pixels
	@SuppressWarnings({
			"unused"
	})
	final int beta = 1;

	@SuppressWarnings({
			"unused"
	})
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentAndMultilineAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_comment_between_annotations ===
class InputFieldSortingNameWithinDeclFinalSplitCommentBetweenAnnotationsSliceViolation {
	@Deprecated
	// why
	@SuppressWarnings("unused")
	final int beta = 1;

	@Deprecated
	@SuppressWarnings("unused")
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitCommentBetweenAnnotationsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_dependency_across_blank ===
class InputFieldSortingNameWithinDeclFinalSplitDependencyAcrossBlankSliceViolation {
	final int beta = 1, gamma = beta + 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitDependencyAcrossBlankSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_dependency_order ===
class InputFieldSortingNameWithinDeclFinalSplitDependencyOrderSliceViolation {
	final int zeta = 1, beta = zeta;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitDependencyOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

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
class InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation {
	final int beta = 1;

	final int alpha;

	int charlie, delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupInOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_init_forward_read_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingNameWithinDeclFinalSplitGroupInitForwardReadSkipsSliceViolation {
	final int gamma = this.beta + 1, alpha, beta = Integer.parseInt("2");
	int delta;

	InputFieldSortingNameWithinDeclFinalSplitGroupInitForwardReadSkipsSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_group_static_annotated ===
class InputFieldSortingNameWithinDeclFinalSplitGroupStaticAnnotatedSliceViolation {
	@Deprecated
	private static final int BETA = 1;

	@Deprecated
	private static final int ALPHA;
	private static int gamma;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderSliceViolation {
	final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitInOrderSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_comment_above ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAboveSliceViolation {
	// in pixels
	final int beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAboveSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_comment_ahead_of_names ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAheadOfNamesSliceViolation {
	final int /* px */ beta = 1;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitInOrderCommentAheadOfNamesSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_javadoc_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitInOrderJavadocSkipsSliceViolation {
	/** In pixels. */
	final int beta = 1, alpha;

	InputFieldSortingNameWithinDeclFinalSplitInOrderJavadocSkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_static ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderStaticSliceViolation {
	private static final int BETA = 1;

	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_three_names ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesSliceViolation {
	final int gamma = 1;

	final int alpha, beta;

	InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesSliceViolation() {
		alpha = 2;
		beta = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_three_names_unsorted ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesUnsortedSliceViolation {
	final int gamma = 1;

	final int alpha, beta;

	InputFieldSortingNameWithinDeclFinalSplitInOrderThreeNamesUnsortedSliceViolation() {
		alpha = 2;
		beta = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_in_order_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitInOrderTrailingCommentSliceViolation {
	private final int beta = 1;

	private final int alpha; // in pixels

	InputFieldSortingNameWithinDeclFinalSplitInOrderTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_javadoc_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitJavadocSkipsSliceViolation {
	/** In pixels. */
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitJavadocSkipsSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_modifier_line ===
class InputFieldSortingNameWithinDeclFinalSplitModifierLineSliceViolation {
	private
	final int beta = 1;

	private
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitModifierLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSliceViolation {
	@SuppressWarnings({
			"unused"
	})
	final int beta = 1;

	@SuppressWarnings({
			"unused"
	})
	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_multiline_annotation_closes_on_decl_line ===
class InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationClosesOnDeclLineSliceViolation {
	@SuppressWarnings({
			"unused"}) final int beta = 1;

	@SuppressWarnings({
			"unused"}) final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationClosesOnDeclLineSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_static ===
class InputFieldSortingNameWithinDeclFinalSplitStaticSliceViolation {
	private static final int BETA = 1;

	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_static_multiline_annotation ===
class InputFieldSortingNameWithinDeclFinalSplitStaticMultilineAnnotationSliceViolation {
	@SuppressWarnings({
			"unused"
	})
	private static final int BETA = 1;

	@SuppressWarnings({
			"unused"
	})
	private static final int ALPHA;

	static {
		ALPHA = 2;
	}
}
// === end ===

// === case: name_within_decl_final_split_three_names ===
class InputFieldSortingNameWithinDeclFinalSplitThreeNamesSliceViolation {
	final int alpha = 1;

	final int beta, gamma;

	InputFieldSortingNameWithinDeclFinalSplitThreeNamesSliceViolation() {
		beta = 2;
		gamma = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_three_names_valued_last ===
class InputFieldSortingNameWithinDeclFinalSplitThreeNamesValuedLastSliceViolation {
	final int beta = 1, gamma = 2;

	final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitThreeNamesValuedLastSliceViolation() {
		alpha = 3;
	}
}
// === end ===

// === case: name_within_decl_final_split_trailing_comment ===
class InputFieldSortingNameWithinDeclFinalSplitTrailingCommentSliceViolation {
	private final int beta = 1; // in pixels

	private final int alpha;

	InputFieldSortingNameWithinDeclFinalSplitTrailingCommentSliceViolation() {
		alpha = 2;
	}
}
// === end ===

// === case: name_within_decl_final_valued_names_not_split ===
class InputFieldSortingNameWithinDeclFinalValuedNamesNotSplitSliceViolation {
	final int alpha = 2, beta = 1;
}
// === end ===

// === case: name_within_decl_initialized_reorders ===
class InputFieldSortingNameWithinDeclInitializedReordersSliceViolation {
	int alpha = 2, beta = 1;
}
// === end ===

// === case: name_within_decl_inline_annotation ===
class InputFieldSortingNameWithinDeclInlineAnnotationSliceViolation {
	@Deprecated private int x, y;
}
// === end ===

// === case: name_within_decl_inline_annotation_c_style_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclInlineAnnotationCStyleSkipsSliceViolation {
	@Deprecated private int y[], x;
}
// === end ===

// === case: name_within_decl_inline_annotation_interior_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInlineAnnotationInteriorCommentSkipsSliceViolation {
	@Deprecated private int zebra, /* keep me */ alpha;
}
// === end ===

// === case: name_within_decl_inline_annotation_wrapped ===
class InputFieldSortingNameWithinDeclInlineAnnotationWrappedSliceViolation {
	@Deprecated private int x, y;
}
// === end ===

// === case: name_within_decl_interior_comment_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInteriorCommentSkipsSliceViolation {
	String zebra, /* keep me */ alpha;
}
// === end ===

// === case: name_within_decl_interior_comment_with_semicolon_skips ===
// skip-reason: cannot reorder fields: a multi-variable declaration contains a comment
class InputFieldSortingNameWithinDeclInteriorCommentWithSemicolonSkipsSliceViolation {
	String zebra, alpha /* x; y */;
}
// === end ===

// === case: name_within_decl_line_count_window_from_below_wrapped_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowFromBelowWrappedSkipsSliceViolation {
	private int zeta = 42,
			alpha = 7;
	// CHECKSTYLE IGNORE MagicNumber FOR -2 LINES
}
// === end ===

// === case: name_within_decl_line_count_window_one_line_reorders ===
class InputFieldSortingNameWithinDeclLineCountWindowOneLineReordersSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int alpha = 7, zeta = 42;
}
// === end ===

// === case: name_within_decl_line_count_window_rewrap_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowRewrapSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zetaWithALongNameToForceAWrap = 42, alphaWithALongNameToForceAWrap = 7, betaWithALongNameToForceAWrap = 9;
}
// === end ===

// === case: name_within_decl_line_count_window_wrapped_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclLineCountWindowWrappedSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zeta = 42,
			alpha = 7;
}
// === end ===

// === case: name_within_decl_multiline_annotation ===
class InputFieldSortingNameWithinDeclMultilineAnnotationSliceViolation {
	@SuppressWarnings({
			"unused"
	})
	int alpha, zebra;
}
// === end ===

// === case: name_within_decl_non_final_mixed_not_split ===
class InputFieldSortingNameWithinDeclNonFinalMixedNotSplitSliceViolation {
	int alpha, beta = 1;
}
// === end ===

// === case: name_within_decl_sorted_names_c_style_prev_declarator ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingNameWithinDeclSortedNamesCStylePrevDeclaratorSliceViolation {
	int alpha[], beta;
}
// === end ===

// === case: name_within_decl_sorted_names_chunk_violation ===
class InputFieldSortingNameWithinDeclSortedNamesChunkViolationSliceViolation {
	final int b = 1;

	final int a;

	InputFieldSortingNameWithinDeclSortedNamesChunkViolationSliceViolation() {
		a = 2;
	}
}
// === end ===

// === case: name_within_decl_supplementary_char_value_reorders ===
class InputFieldSortingNameWithinDeclSupplementaryCharValueReordersSliceViolation {
	int alpha, zeta = "𝑥".length();
}
// === end ===

// === case: name_within_decl_switch_directive_on_annotation_line_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingNameWithinDeclSwitchDirectiveOnAnnotationLineSkipsSliceViolation {
	@Deprecated // @formatter:off
	private int zeta = 42,
			alpha = 7;
	// @formatter:on
}
// === end ===

// === case: name_within_decl_unsorted_reported_when_placed ===
class InputFieldSortingNameWithinDeclUnsortedReportedWhenPlacedSliceViolation {
	long alpha, beta, gamma, zeta;
}
// === end ===

// === case: name_within_declaration_trailing_comment ===
class InputFieldSortingNameWithinDeclarationTrailingCommentSliceViolation {
	String alpha, zebra; // keep me
}
// === end ===

// === case: name_within_declaration_unsorted ===
class InputFieldSortingNameWithinDeclarationUnsortedSliceViolation {
	String alpha, zebra;
}
// === end ===

// === case: name_within_declaration_wraps ===
class InputFieldSortingNameWithinDeclarationWrapsSliceViolation {
	String wrapAlphaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			wrapZebraaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
}
// === end ===