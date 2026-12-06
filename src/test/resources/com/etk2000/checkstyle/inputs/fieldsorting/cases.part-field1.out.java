package com.etk2000.checkstyle.inputs.fieldsorting;

@interface AnnV {}

@interface BnnV {}

@interface Min {
	int value();
}

// === case: field_annotation_consolidation ===
class InputFieldSortingFieldAnnotationConsolidationSliceViolation {
	@NonNull
	final String currencyCode, equityNumber, source;
	@Nullable
	final String engName, engSymbol, exchange;
}
// === end ===

// === case: field_annotation_consolidation_skips_trailing_comment ===
class InputFieldSortingFieldAnnotationConsolidationSkipsTrailingCommentSliceViolation {
	int height;
	int width; // in pixels
}
// === end ===

// === case: field_annotation_empty_parens_normalization ===
class InputFieldSortingFieldAnnotationEmptyParensNormalizationSliceViolation {
	@Deprecated()
	String alpha;
	@SuppressWarnings("unused")
	String beta;
}
// === end ===

// === case: field_annotation_ignores_at_in_block_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInBlockCommentSliceViolation {
	// @Nullable
	String alpha, beta;
}
// === end ===

// === case: field_annotation_ignores_at_in_initializer ===
class InputFieldSortingFieldAnnotationIgnoresAtInInitializerSliceViolation {
	Object alpha, beta = new @TypeUse Object();
}
// === end ===

// === case: field_annotation_ignores_at_in_line_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInLineCommentSliceViolation {
	String alpha;
	String beta; // @Deprecated docs
}
// === end ===

// === case: field_annotation_ignores_at_in_string ===
class InputFieldSortingFieldAnnotationIgnoresAtInStringSliceViolation {
	String alpha = "hello", beta = "@Zebra";
}
// === end ===

// === case: field_annotation_ignores_at_in_text_block ===
class InputFieldSortingFieldAnnotationIgnoresAtInTextBlockSliceViolation {
	String alpha = "hello";
	String beta = """
		@FakeAnnotation
		""";
}
// === end ===

// === case: field_annotation_ignores_at_in_text_block_escaped_triple_quote ===
class InputFieldSortingFieldAnnotationIgnoresAtInTextBlockEscapedTripleQuoteSliceViolation {
	String alpha = "hello";
	String beta = """
		line with \""" and @FakeAnnotation
		more content
		""";
}
// === end ===

// === case: field_annotation_ignores_at_in_type_arg ===
// imports: java.util.List
class InputFieldSortingFieldAnnotationIgnoresAtInTypeArgSliceViolation {
	List<@Zebra String> typeArgAnnotated;
	@Alpha
	List<String> fieldAnnotated;
}
// === end ===

// === case: field_annotation_ignores_at_in_type_arg_with_initializer ===
// imports: java.util.List
class InputFieldSortingFieldAnnotationIgnoresAtInTypeArgWithInitializerSliceViolation {
	final List<String> alpha = null;
	final List<@Zebra String> beta = null;
}
// === end ===

// === case: field_annotation_multi_line ===
class InputFieldSortingFieldAnnotationMultiLineSliceViolation {
	int alpha = 2;
	@SuppressWarnings(
		"unused"
	)
	int beta = 1;
}
// === end ===

// === case: field_annotation_multi_line_block_comment_state_threaded ===
class InputFieldSortingFieldAnnotationMultiLineBlockCommentStateThreadedSliceViolation {
	@AnnV
	@BnnV
	String alpha = "a";
	@AnnV
	/* @FakeAnno1
	   @FakeAnno2 */
	@BnnV
	String zebra = "z";
}
// === end ===

// === case: field_annotation_multi_line_with_text_block_value ===
class InputFieldSortingFieldAnnotationMultiLineWithTextBlockValueSliceViolation {
	@SuppressWarnings(
			"""
			ignored text block with parens ( ) and "quotes"
			"""
	)
	String alpha;
	@SuppressWarnings(
			"""
			ignored text block with parens ( ) and "quotes"
			"""
	)
	String zebra;
}
// === end ===

// === case: field_annotation_order_different_annotations ===
class InputFieldSortingFieldAnnotationOrderDifferentAnnotationsSliceViolation {
	@Deprecated
	String alpha;
	@SuppressWarnings("unused")
	String beta;
}
// === end ===

// === case: field_annotation_order_multi_annotation ===
@interface Ann {}

@interface Bnn {}

class InputFieldSortingFieldAnnotationOrderMultiAnnotationSliceViolation {
	@Ann
	@Bnn
	String abField;
	@Bnn
	String bField;
}
// === end ===

// === case: field_annotation_order_qualified ===
class InputFieldSortingFieldAnnotationOrderQualifiedSliceViolation {
	@java.lang.Deprecated
	String alpha;
	@java.lang.SuppressWarnings("unused")
	String beta;
}
// === end ===

// === case: field_annotation_paren_balanced_with_block_comment ===
class InputFieldSortingFieldAnnotationParenBalancedWithBlockCommentSliceViolation {
	// fake )
	@SuppressWarnings(/* fake ) */ "unused")
	String alpha, zebra;
}
// === end ===

// === case: field_annotation_same_annotation_name_order ===
class InputFieldSortingFieldAnnotationSameAnnotationNameOrderSliceViolation {
	@Deprecated
	String alpha, zebra;
}
// === end ===

// === case: field_annotation_with_inline_block_comment_prefix ===
class InputFieldSortingFieldAnnotationWithInlineBlockCommentPrefixSliceViolation {
	@Deprecated
	String alpha;
	/* keep */ @Deprecated
	String zebra;
}
// === end ===

// === case: field_array_type_order ===
class InputFieldSortingFieldArrayTypeOrderSliceViolation {
	int x;
	int[] arr;
}
// === end ===

// === case: field_brace_in_char_literal_between_field_and_class_open ===
class InputFieldSortingFieldBraceInCharLiteralBetweenFieldAndClassOpenSliceViolation {
	final char alpha = 'a', zebra = '{';
}
// === end ===

// === case: field_braces_in_single_line_string_between_field_and_class_open ===
class InputFieldSortingFieldBracesInSingleLineStringBetweenFieldAndClassOpenSliceViolation {
	final String alpha = "a", zebra = "{ fake brace }";
}
// === end ===

// === case: field_c_style_array_declarator_refused ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingFieldCStyleArrayDeclaratorRefusedSliceViolation {
	private int y[], x;
}
// === end ===

// === case: field_chunk_keywords_in_block_comment ===
class InputFieldSortingFieldChunkKeywordsInBlockCommentSliceViolation {
	// static final =
	String /* static final = */ alpha, zebra;
}
// === end ===

// === case: field_chunk_keywords_in_string ===
class InputFieldSortingFieldChunkKeywordsInStringSliceViolation {
	final String alpha = "static final =", zebra = "static final =";
}
// === end ===

// === case: field_chunk_order ===
class InputFieldSortingFieldChunkOrderSliceViolation {
	final int finalWithValue = 1;

	int nonFinal;
}
// === end ===

// === case: field_chunk_order_all_three_chunks ===
class InputFieldSortingFieldChunkOrderAllThreeChunksSliceViolation {
	final int a = 1;

	final int b;

	int c;
}
// === end ===

// === case: field_circular_dependency ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingFieldCircularDependencySliceViolation {
	static final int A = InputFieldSortingFieldCircularDependencySliceViolation.B + 1;
	static final int B = A + 1;
	static final int y = 0;
	static final int x = 0;
}
// === end ===

// === case: field_class_body_end_walks_through_text_block_brace ===
@SuppressWarnings("unused")
class InputFieldSortingFieldClassBodyEndWalksThroughTextBlockBraceSliceViolation {
	static final String docs = """
			line one
			contains } fake brace
			line three
			""";
	final String alpha = "a", zebra = "z";
}
// === end ===

// === case: field_comment_escaped_line_terminator_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldCommentEscapedLineTerminatorSkipsSliceViolation {
	private int zeta = 1; // \u000a { alpha = 9; }
	private int alpha = 3;
}
// === end ===

// === case: field_consolidation_annotation_param_order_merges ===
class InputFieldSortingFieldConsolidationAnnotationParamOrderMergesSliceViolation {
	@Multi(b = 2, a = 1)
	private long alpha, zeta;
}
// === end ===

// === case: field_consolidation_base_annotation_line_comment ===
class InputFieldSortingFieldConsolidationBaseAnnotationLineCommentSliceViolation {
	private int count;
	@Deprecated // set in onBind
	private String body, title;
}
// === end ===

// === case: field_consolidation_base_carried_close_reorders ===
class InputFieldSortingFieldConsolidationBaseCarriedCloseReordersSliceViolation {
	/* in
	*/ private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_base_comment_before_type ===
class InputFieldSortingFieldConsolidationBaseCommentBeforeTypeSliceViolation {
	/* px */ int alpha, beta;
}
// === end ===

// === case: field_consolidation_base_empty_block_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseEmptyBlockCommentReordersSliceViolation {
	/**/
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_base_leading_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseLeadingCommentReordersSliceViolation {
	// in pixels
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_block_comment_contains_double_slash ===
class InputFieldSortingFieldConsolidationBlockCommentContainsDoubleSlashSliceViolation {
	String alpha;
	String zebra /* fake // comment */;
}
// === end ===

// === case: field_consolidation_candidate_annotation_line_comment ===
class InputFieldSortingFieldConsolidationCandidateAnnotationLineCommentSliceViolation {
	private int count;
	// set in onBind
	@Deprecated
	private String body, title;
}
// === end ===

// === case: field_consolidation_candidate_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeSemicolonSliceViolation {
	int alpha;
	int beta /* px */;
}
// === end ===

// === case: field_consolidation_candidate_comment_before_type ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeTypeSliceViolation {
	// px
	int alpha, beta;
}
// === end ===

// === case: field_consolidation_comment_line_splits_three_fields ===
class InputFieldSortingFieldConsolidationCommentLineSplitsThreeFieldsSliceViolation {
	private int alpha;
	private int beta;
	// note
	private int zeta;
}
// === end ===

// === case: field_consolidation_hoisted_comments_source_order ===
class InputFieldSortingFieldConsolidationHoistedCommentsSourceOrderSliceViolation {
	private final int limit = 3;

	// set by native code read by tests
	@Deprecated
	private int alpha, beta, zeta;
}
// === end ===

// === case: field_consolidation_inline_base_stacked_commented_candidate ===
class InputFieldSortingFieldConsolidationInlineBaseStackedCommentedCandidateSliceViolation {
	private int count;
	// set in onBind
	@Deprecated private String body, title;
}
// === end ===

// === case: field_consolidation_keeps_directive_on_base ===
class InputFieldSortingFieldConsolidationKeepsDirectiveOnBaseSliceViolation {
	@Deprecated // NOSONAR
	private int alpha, zeta;
}
// === end ===

// === case: field_consolidation_long_initializer_reorders_without_merge ===
class InputFieldSortingFieldConsolidationLongInitializerReordersWithoutMergeSliceViolation {
	int alpha;
	int zeta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: field_consolidation_moves_near_miss_directive ===
class InputFieldSortingFieldConsolidationMovesNearMissDirectiveSliceViolation {
	// NOSONA
	@Deprecated
	private int alpha, zeta;
}
// === end ===

// === case: field_consolidation_nested_type_merges ===
class InputFieldSortingFieldConsolidationNestedTypeMergesSliceViolation {
	private ViewGroup.LayoutParams inner, outer;
}
// === end ===

// === case: field_consolidation_repeated_annotation_comment_closes_on_decl_line ===
class InputFieldSortingFieldConsolidationRepeatedAnnotationCommentClosesOnDeclLineSliceViolation {
	private int count;
	@Deprecated /* set in
	 */ private String body;
	@Deprecated /* set in
	 */private String title;
}
// === end ===

// === case: field_consolidation_repeated_annotation_line_comment_merges ===
class InputFieldSortingFieldConsolidationRepeatedAnnotationLineCommentMergesSliceViolation {
	private int count;
	// set in onBind
	@Deprecated // set in onBind
	private String body, title;
}
// === end ===

// === case: field_consolidation_repeated_directive_not_moved ===
class InputFieldSortingFieldConsolidationRepeatedDirectiveNotMovedSliceViolation {
	@Deprecated // NOSONAR
	private int alpha;
	@Deprecated // NOSONAR
	private int zeta;
}
// === end ===

// === case: field_consolidation_shared_prefix_comment_merges ===
class InputFieldSortingFieldConsolidationSharedPrefixCommentMergesSliceViolation {
	// px
	/* px */ int alpha, zebra;
}
// === end ===

// === case: field_consolidation_skips_across_block_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossBlockCommentLineSliceViolation {
	/* in pixels */
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_across_line_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossLineCommentLineSliceViolation {
	// in pixels
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationSkipsBaseCommentBeforeSemicolonSliceViolation {
	int alpha /* px */;
	int beta;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocSliceViolation {
	/** Height in pixels. */
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_annotation ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterAnnotationSliceViolation {
	@Deprecated /** d */ private int height;
	@Deprecated private int width;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_close_at_column_zero ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCloseAtColumnZeroSliceViolation {
	/* in
*/ /** d */ private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_close_at_index_one ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCloseAtIndexOneSliceViolation {
	/* in
	*/ /** d */ private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_comment ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCommentSliceViolation {
	/* in
	 pixels */ /** doc */ private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_markdown_doc_comment ===
class InputFieldSortingFieldConsolidationSkipsBaseMarkdownDocCommentSliceViolation {
	/// Height in pixels.
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_base_starred_javadoc ===
class InputFieldSortingFieldConsolidationSkipsBaseStarredJavadocSliceViolation {
	/***/
	private int height;
	private int width;
}
// === end ===

// === case: field_consolidation_skips_candidate_with_block_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithBlockCommentSliceViolation {
	String alpha;
	/* keep me */
	String zebra;
}
// === end ===

// === case: field_consolidation_skips_candidate_with_javadoc ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithJavadocSliceViolation {
	String alpha;
	/** keep me */
	String zebra;
}
// === end ===

// === case: field_consolidation_skips_candidate_with_line_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithLineCommentSliceViolation {
	String alpha;
	// keep me
	String zebra;
}
// === end ===

// === case: field_consolidation_skips_different_transient ===
class InputFieldSortingFieldConsolidationSkipsDifferentTransientSliceViolation {
	int alpha;
	transient int zebra;
}
// === end ===

// === case: field_consolidation_skips_different_visibility ===
class InputFieldSortingFieldConsolidationSkipsDifferentVisibilitySliceViolation {
	private int alpha;
	int zebra;
}
// === end ===

// === case: field_consolidation_skips_directive_ahead_of_base_type ===
class InputFieldSortingFieldConsolidationSkipsDirectiveAheadOfBaseTypeSliceViolation {
	/* NOSONAR */ int alpha;
	int zeta;
}
// === end ===

// === case: field_consolidation_skips_directive_on_base_line ===
class InputFieldSortingFieldConsolidationSkipsDirectiveOnBaseLineSliceViolation {
	private int alpha; // NOSONAR
	private int zeta;
}
// === end ===

// === case: field_consolidation_skips_hoist_below_base_leading_comment_line ===
class InputFieldSortingFieldConsolidationSkipsHoistBelowBaseLeadingCommentLineSliceViolation {
	// in pixels
	private int height;
	/* w */ private int width;
}
// === end ===

// === case: field_consolidation_skips_moved_directive_ahead_of_type ===
class InputFieldSortingFieldConsolidationSkipsMovedDirectiveAheadOfTypeSliceViolation {
	int alpha;
	/* NOSONAR */ int zeta;
}
// === end ===

// === case: field_consolidation_skips_moved_directive_on_annotation_line ===
class InputFieldSortingFieldConsolidationSkipsMovedDirectiveOnAnnotationLineSliceViolation {
	@Deprecated
	private int alpha;
	@Deprecated // NOSONAR
	private int zeta;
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

// === case: field_consolidation_skips_repeated_annotation_order ===
class InputFieldSortingFieldConsolidationSkipsRepeatedAnnotationOrderSliceViolation {
	@Tag("x")
	@Tag("y")
	String alpha;
	@Tag("y")
	@Tag("x")
	String zebra;
}
// === end ===

// === case: field_consolidation_skips_same_simple_name_annotations ===
class InputFieldSortingFieldConsolidationSkipsSameSimpleNameAnnotationsSliceViolation {
	@org.jetbrains.annotations.Nullable
	String alpha;
	@javax.annotation.Nullable
	String zebra;
}
// === end ===

// === case: field_consolidation_skips_same_simple_nested_type ===
class InputFieldSortingFieldConsolidationSkipsSameSimpleNestedTypeSliceViolation {
	private LinearLayout.LayoutParams inner;
	private ViewGroup.LayoutParams outer;
}
// === end ===

// === case: field_consolidation_trailing_block_comment ===
class InputFieldSortingFieldConsolidationTrailingBlockCommentSliceViolation {
	int alpha; /* px */
	int beta;
}
// === end ===

// === case: field_consolidation_two_stacked_annotations ===
class InputFieldSortingFieldConsolidationTwoStackedAnnotationsSliceViolation {
	@Deprecated
	@SuppressWarnings("unused")
	private long alpha;
	@Deprecated
	@SuppressWarnings("unused")
	private long zeta;
}
// === end ===

// === case: field_consolidation_wrapped_base_after_equals ===
class InputFieldSortingFieldConsolidationWrappedBaseAfterEqualsSliceViolation {
	private long delay =
			60;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_block_comment ===
class InputFieldSortingFieldConsolidationWrappedBaseBlockCommentSliceViolation {
	private long delay = 60
			/* ms */ * 1000;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_dot ===
class InputFieldSortingFieldConsolidationWrappedBaseDotSliceViolation {
	private String delay = "60"
			.trim();
	private String timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_equals_on_continuation ===
class InputFieldSortingFieldConsolidationWrappedBaseEqualsOnContinuationSliceViolation {
	private long delay
			= 60;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_minus ===
class InputFieldSortingFieldConsolidationWrappedBaseMinusSliceViolation {
	private long delay = 60
			- 1;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_plus ===
class InputFieldSortingFieldConsolidationWrappedBasePlusSliceViolation {
	private long delay = 60
			+ 1000;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_base_star ===
class InputFieldSortingFieldConsolidationWrappedBaseStarSliceViolation {
	private long delay = 60
			* 1000;
	private long timeout;
}
// === end ===

// === case: field_consolidation_wrapped_candidate ===
class InputFieldSortingFieldConsolidationWrappedCandidateSliceViolation {
	private long alpha;
	private long beta = 60
			* 1000;
}
// === end ===

// === case: field_consolidation_wrapped_multi_var_base ===
class InputFieldSortingFieldConsolidationWrappedMultiVarBaseSliceViolation {
	private long alpha,
			beta;
	private long zeta;
}
// === end ===

// === case: field_consolidation_wraps_one_name_per_line ===
class InputFieldSortingFieldConsolidationWrapsOneNamePerLineSliceViolation {
	final String nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaA,
			nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaB,
			nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaC;
}
// === end ===

// === case: field_consolidation_wraps_when_merged_too_long ===
class InputFieldSortingFieldConsolidationWrapsWhenMergedTooLongSliceViolation {
	final String veryLongNameAlphaaaaaaaaa, veryLongNameBetaaaaaaaaaa, veryLongNameDeltaaaaaaaaa,
			veryLongNameEpsilonaaaaaa, veryLongNameGammaaaaaaaaa;
}
// === end ===

// === case: field_dependency_initializer_on_continuation_line ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingFieldDependencyInitializerOnContinuationLineSliceViolation {
	int beta = 1
			+ this.alpha;
	int alpha = 10;
}
// === end ===

// === case: field_dependency_order ===
class InputFieldSortingFieldDependencyOrderSliceViolation {
	static final int A = 0;
	static final int B = InputFieldSortingFieldDependencyOrderSliceViolation.A + 1;
}
// === end ===

// === case: field_depth_tracked_allfieldnames_excludes_inner_field ===
class InputFieldSortingFieldDepthTrackedAllfieldnamesExcludesInnerFieldSliceViolation {
	int alpha = 2, zebra = 1;

	class Inner {
		int beta = 5;
	}
}
// === end ===

// === case: field_depth_tracked_allfieldnames_excludes_nested_local ===
class InputFieldSortingFieldDepthTrackedAllfieldnamesExcludesNestedLocalSliceViolation {
	int alpha = 2, beta = 1;

	void m() {
		int charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_duplicate_text_below_does_not_steal_endidx ===
@SuppressWarnings("unused")
class InputFieldSortingFieldDuplicateTextBelowDoesNotStealEndIdxSliceViolation {
	int alpha = 2, beta = 1;

	void method() {
		int alpha = 2;
		System.out.println(alpha);
	}
}
// === end ===