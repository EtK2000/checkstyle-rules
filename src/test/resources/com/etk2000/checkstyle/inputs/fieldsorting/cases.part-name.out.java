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

// === case: name_within_decl_final_split_comment_above_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitCommentAboveSkipsSliceViolation {
	// in pixels
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitCommentAboveSkipsSliceViolation() {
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
// multi-fix-expected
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

// === case: name_within_decl_final_split_multiline_annotation_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSkipsSliceViolation {
	@SuppressWarnings({
			"unused"
	})
	final int alpha, beta = 1;

	InputFieldSortingNameWithinDeclFinalSplitMultilineAnnotationSkipsSliceViolation() {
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