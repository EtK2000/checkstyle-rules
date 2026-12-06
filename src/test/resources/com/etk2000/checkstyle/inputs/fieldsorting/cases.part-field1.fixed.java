package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_annotation_consolidation_skips_trailing_comment ===
class InputFieldSortingFieldAnnotationConsolidationSkipsTrailingCommentSliceViolation {
	int height, width; // in pixels
}
// === end ===

// === case: field_annotation_empty_parens_normalization ===
class InputFieldSortingFieldAnnotationEmptyParensNormalizationSliceViolation {
	@Deprecated
	String alpha;
	@SuppressWarnings("unused")
	String beta;
}
// === end ===

// === case: field_annotation_ignores_at_in_block_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInBlockCommentSliceViolation {
	String /* @Nullable */ alpha, beta;
}
// === end ===

// === case: field_annotation_ignores_at_in_line_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInLineCommentSliceViolation {
	String alpha, beta; // @Deprecated docs
}
// === end ===

// === case: field_annotation_multi_line_block_comment_state_threaded ===
class InputFieldSortingFieldAnnotationMultiLineBlockCommentStateThreadedSliceViolation {
	@AnnV
	/* @FakeAnno1
	   @FakeAnno2 */
	@BnnV
	String alpha = "a", zebra = "z";
}
// === end ===

// === case: field_annotation_multi_line_with_text_block_value ===
class InputFieldSortingFieldAnnotationMultiLineWithTextBlockValueSliceViolation {
	@SuppressWarnings(
			"""
			ignored text block with parens ( ) and "quotes"
			"""
	)
	String alpha, zebra;
}
// === end ===

// === case: field_annotation_order_qualified ===
class InputFieldSortingFieldAnnotationOrderQualifiedSliceViolation {
	@Deprecated
	String alpha;
	@SuppressWarnings("unused")
	String beta;
}
// === end ===

// === case: field_annotation_with_inline_block_comment_prefix ===
class InputFieldSortingFieldAnnotationWithInlineBlockCommentPrefixSliceViolation {
	/* keep */ @Deprecated
	String alpha, zebra;
}
// === end ===

// === case: field_consolidation_annotation_param_order_merges ===
class InputFieldSortingFieldConsolidationAnnotationParamOrderMergesSliceViolation {
	@Multi(a = 1, b = 2)
	private long alpha, zeta;
}
// === end ===

// === case: field_consolidation_base_annotation_line_comment ===
class InputFieldSortingFieldConsolidationBaseAnnotationLineCommentSliceViolation {
	private int count;
	// set in onBind
	@Deprecated
	private String body, title;
}
// === end ===

// === case: field_consolidation_base_carried_close_reorders ===
class InputFieldSortingFieldConsolidationBaseCarriedCloseReordersSliceViolation {
	/* in
	*/ private int height, width;
}
// === end ===

// === case: field_consolidation_base_comment_before_type ===
class InputFieldSortingFieldConsolidationBaseCommentBeforeTypeSliceViolation {
	// px
	int alpha, beta;
}
// === end ===

// === case: field_consolidation_base_empty_block_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseEmptyBlockCommentReordersSliceViolation {
	/**/
	private int height, width;
}
// === end ===

// === case: field_consolidation_base_leading_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseLeadingCommentReordersSliceViolation {
	// in pixels
	private int height, width;
}
// === end ===

// === case: field_consolidation_block_comment_contains_double_slash ===
class InputFieldSortingFieldConsolidationBlockCommentContainsDoubleSlashSliceViolation {
	// fake // comment
	String alpha, zebra;
}
// === end ===

// === case: field_consolidation_candidate_annotation_line_comment ===
class InputFieldSortingFieldConsolidationCandidateAnnotationLineCommentSliceViolation {
	private int count;
	@Deprecated // set in onBind
	private String body, title;
}
// === end ===

// === case: field_consolidation_candidate_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeSemicolonSliceViolation {
	// px
	int alpha, beta;
}
// === end ===

// === case: field_consolidation_candidate_comment_before_type ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeTypeSliceViolation {
	/* px */ int alpha, beta;
}
// === end ===

// === case: field_consolidation_comment_line_splits_three_fields ===
class InputFieldSortingFieldConsolidationCommentLineSplitsThreeFieldsSliceViolation {
	// note
	private int alpha, beta, zeta;
}
// === end ===

// === case: field_consolidation_inline_base_stacked_commented_candidate ===
class InputFieldSortingFieldConsolidationInlineBaseStackedCommentedCandidateSliceViolation {
	private int count;
	@Deprecated // set in onBind
	private String body, title;
}
// === end ===

// === case: field_consolidation_moves_near_miss_directive ===
class InputFieldSortingFieldConsolidationMovesNearMissDirectiveSliceViolation {
	@Deprecated // NOSONA
	private int alpha, zeta;
}
// === end ===

// === case: field_consolidation_repeated_annotation_comment_closes_on_decl_line ===
class InputFieldSortingFieldConsolidationRepeatedAnnotationCommentClosesOnDeclLineSliceViolation {
	private int count;
	/* set in
	 */
	@Deprecated /* set in
	 */private String body, title;
}
// === end ===

// === case: field_consolidation_skips_across_block_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossBlockCommentLineSliceViolation {
	/* in pixels */
	private int height, width;
}
// === end ===

// === case: field_consolidation_skips_across_line_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossLineCommentLineSliceViolation {
	// in pixels
	private int height, width;
}
// === end ===

// === case: field_consolidation_skips_base_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationSkipsBaseCommentBeforeSemicolonSliceViolation {
	// px
	int alpha, beta;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_annotation ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterAnnotationSliceViolation {
	// d
	@Deprecated
	private int height, width;
}
// === end ===

// === case: field_consolidation_skips_candidate_with_block_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithBlockCommentSliceViolation {
	/* keep me */
	String alpha, zebra;
}
// === end ===

// === case: field_consolidation_skips_candidate_with_line_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithLineCommentSliceViolation {
	// keep me
	String alpha, zebra;
}
// === end ===

// === case: field_consolidation_skips_hoist_below_base_leading_comment_line ===
class InputFieldSortingFieldConsolidationSkipsHoistBelowBaseLeadingCommentLineSliceViolation {
	// in pixels
	// w
	private int height, width;
}
// === end ===

// === case: field_consolidation_skips_moved_directive_on_annotation_line ===
class InputFieldSortingFieldConsolidationSkipsMovedDirectiveOnAnnotationLineSliceViolation {
	@Deprecated // NOSONAR
	private int alpha, zeta;
}
// === end ===

// === case: field_consolidation_skips_other_run_of_same_key ===
class InputFieldSortingFieldConsolidationSkipsOtherRunOfSameKeySliceViolation {
	final int alpha = 1, gamma = 2;
	final int beta, delta;

	InputFieldSortingFieldConsolidationSkipsOtherRunOfSameKeySliceViolation() {
		beta = 0;
		delta = 0;
	}
}
// === end ===

// === case: field_consolidation_trailing_block_comment ===
class InputFieldSortingFieldConsolidationTrailingBlockCommentSliceViolation {
	// px
	int alpha, beta;
}
// === end ===

// === case: field_consolidation_two_stacked_annotations ===
class InputFieldSortingFieldConsolidationTwoStackedAnnotationsSliceViolation {
	@Deprecated
	@SuppressWarnings("unused")
	private long alpha, zeta;
}
// === end ===

// === case: field_consolidation_wrapped_base_after_equals ===
class InputFieldSortingFieldConsolidationWrappedBaseAfterEqualsSliceViolation {
	private long delay = 60, timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_dot ===
class InputFieldSortingFieldConsolidationWrappedBaseDotSliceViolation {
	private String delay = "60".trim(), timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_equals_on_continuation ===
class InputFieldSortingFieldConsolidationWrappedBaseEqualsOnContinuationSliceViolation {
	private long delay = 60, timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_minus ===
class InputFieldSortingFieldConsolidationWrappedBaseMinusSliceViolation {
	private long delay = 60 - 1, timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_plus ===
class InputFieldSortingFieldConsolidationWrappedBasePlusSliceViolation {
	private long delay = 60 + 1000, timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_star ===
class InputFieldSortingFieldConsolidationWrappedBaseStarSliceViolation {
	private long delay = 60 * 1000, timeout;
}
// === end ===

// === case: field_consolidation_wrapped_candidate ===
class InputFieldSortingFieldConsolidationWrappedCandidateSliceViolation {
	private long alpha, beta = 60 * 1000;
}
// === end ===

// === case: field_consolidation_wrapped_multi_var_base ===
class InputFieldSortingFieldConsolidationWrappedMultiVarBaseSliceViolation {
	private long alpha, beta, zeta;
}
// === end ===

// === case: field_depth_tracked_allfieldnames_excludes_nested_local ===
class InputFieldSortingFieldDepthTrackedAllfieldnamesExcludesNestedLocalSliceViolation {
	int alpha = 2, beta = 1;

	void m() {
		final var charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_duplicate_text_below_does_not_steal_endidx ===
@SuppressWarnings("unused")
class InputFieldSortingFieldDuplicateTextBelowDoesNotStealEndIdxSliceViolation {
	int alpha = 2, beta = 1;

	void method() {
		final var alpha = 2;
		System.out.println(alpha);
	}
}
// === end ===