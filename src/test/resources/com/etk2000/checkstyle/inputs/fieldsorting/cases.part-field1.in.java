package com.etk2000.checkstyle.inputs.fieldsorting;

@interface AnnV {}

@interface BnnV {}

@interface Min {
	int value();
}

// === case: field_annotation_consolidation ===
class InputFieldSortingFieldAnnotationConsolidationSliceViolation {
	@NonNull
	final String currencyCode;
	@Nullable
	final String engName, engSymbol;
	@NonNull // violation: Field 'equityNumber' (annotated @NonNull) must appear before 'engName' (annotated @Nullable) (annotation order, same type).
	final String equityNumber;
	@Nullable
	final String exchange;
	@NonNull // violation: Field 'source' (annotated @NonNull) must appear before 'exchange' (annotated @Nullable) (annotation order, same type).
	final String source;
}
// === end ===

// === case: field_annotation_consolidation_skips_trailing_comment ===
class InputFieldSortingFieldAnnotationConsolidationSkipsTrailingCommentSliceViolation {
	int width; // in pixels
	int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_empty_parens_normalization ===
class InputFieldSortingFieldAnnotationEmptyParensNormalizationSliceViolation {
	@SuppressWarnings("unused")
	String beta;
	@Deprecated() // violation: Field 'alpha' (annotated @Deprecated) must appear before 'beta' (annotated @SuppressWarnings) (annotation order, same type).
	String alpha;
}
// === end ===

// === case: field_annotation_ignores_at_in_block_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInBlockCommentSliceViolation {
	String /* @Nullable */ beta;
	String alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_initializer ===
class InputFieldSortingFieldAnnotationIgnoresAtInInitializerSliceViolation {
	Object beta = new @TypeUse Object();
	Object alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_line_comment ===
class InputFieldSortingFieldAnnotationIgnoresAtInLineCommentSliceViolation {
	String beta; // @Deprecated docs
	String alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_string ===
class InputFieldSortingFieldAnnotationIgnoresAtInStringSliceViolation {
	String beta = "@Zebra";
	String alpha = "hello"; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_text_block ===
class InputFieldSortingFieldAnnotationIgnoresAtInTextBlockSliceViolation {
	String beta = """
		@FakeAnnotation
		""";
	String alpha = "hello"; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_text_block_escaped_triple_quote ===
class InputFieldSortingFieldAnnotationIgnoresAtInTextBlockEscapedTripleQuoteSliceViolation {
	String beta = """
		line with \""" and @FakeAnnotation
		more content
		""";
	String alpha = "hello"; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_type_arg ===
// imports: java.util.List
class InputFieldSortingFieldAnnotationIgnoresAtInTypeArgSliceViolation {
	@Alpha
	List<String> fieldAnnotated;
	List<@Zebra String> typeArgAnnotated; // violation: Field 'typeArgAnnotated' (unannotated) must appear before 'fieldAnnotated' (annotated @Alpha) (annotation order, same type).
}
// === end ===

// === case: field_annotation_ignores_at_in_type_arg_with_initializer ===
// imports: java.util.List
class InputFieldSortingFieldAnnotationIgnoresAtInTypeArgWithInitializerSliceViolation {
	final List<@Zebra String> beta = null;
	final List<String> alpha = null; // violation: Field 'alpha' (type argument unannotated) must appear before 'beta' (type argument annotated @Zebra) (annotation order, same type).
}
// === end ===

// === case: field_annotation_multi_line ===
class InputFieldSortingFieldAnnotationMultiLineSliceViolation {
	@SuppressWarnings(
		"unused"
	)
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' (unannotated) must appear before 'beta' (annotated @SuppressWarnings) (annotation order, same type).
}
// === end ===

// === case: field_annotation_multi_line_block_comment_state_threaded ===
class InputFieldSortingFieldAnnotationMultiLineBlockCommentStateThreadedSliceViolation {
	@AnnV
	/* @FakeAnno1
	   @FakeAnno2 */
	@BnnV
	String zebra = "z";
	@AnnV // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	@BnnV
	String alpha = "a";
}
// === end ===

// === case: field_annotation_multi_line_with_text_block_value ===
class InputFieldSortingFieldAnnotationMultiLineWithTextBlockValueSliceViolation {
	@SuppressWarnings(
			"""
			ignored text block with parens ( ) and "quotes"
			"""
	)
	String zebra;

	@SuppressWarnings( // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
			"""
			ignored text block with parens ( ) and "quotes"
			"""
	)
	String alpha;
}
// === end ===

// === case: field_annotation_order_different_annotations ===
class InputFieldSortingFieldAnnotationOrderDifferentAnnotationsSliceViolation {
	@SuppressWarnings("unused")
	String beta;
	@Deprecated // violation: Field 'alpha' (annotated @Deprecated) must appear before 'beta' (annotated @SuppressWarnings) (annotation order, same type).
	String alpha;
}
// === end ===

// === case: field_annotation_order_multi_annotation ===
@interface Ann {}

@interface Bnn {}

class InputFieldSortingFieldAnnotationOrderMultiAnnotationSliceViolation {
	@Bnn
	String bField;
	@Ann // violation: Field 'abField' (annotated @Ann) must appear before 'bField' (annotated @Bnn) (annotation order, same type).
	@Bnn
	String abField;
}
// === end ===

// === case: field_annotation_order_qualified ===
class InputFieldSortingFieldAnnotationOrderQualifiedSliceViolation {
	@java.lang.SuppressWarnings("unused")
	String beta;
	@java.lang.Deprecated // violation: Field 'alpha' (annotated @Deprecated) must appear before 'beta' (annotated @SuppressWarnings) (annotation order, same type).
	String alpha;
}
// === end ===

// === case: field_annotation_paren_balanced_with_block_comment ===
class InputFieldSortingFieldAnnotationParenBalancedWithBlockCommentSliceViolation {
	@SuppressWarnings(/* fake ) */ "unused")
	String zebra;

	@SuppressWarnings(/* fake ) */ "unused") // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String alpha;
}
// === end ===

// === case: field_annotation_same_annotation_name_order ===
class InputFieldSortingFieldAnnotationSameAnnotationNameOrderSliceViolation {
	@Deprecated
	String zebra;
	@Deprecated // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String alpha;
}
// === end ===

// === case: field_annotation_with_inline_block_comment_prefix ===
class InputFieldSortingFieldAnnotationWithInlineBlockCommentPrefixSliceViolation {
	/* keep */ @Deprecated
	String zebra;

	@Deprecated // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String alpha;
}
// === end ===

// === case: field_array_type_order ===
class InputFieldSortingFieldArrayTypeOrderSliceViolation {
	int[] arr;
	int x; // violation: Field 'x' (type 'int') must appear before 'arr' (type 'int[]').
}
// === end ===

// === case: field_brace_in_char_literal_between_field_and_class_open ===
class InputFieldSortingFieldBraceInCharLiteralBetweenFieldAndClassOpenSliceViolation {
	final char zebra = '{';
	final char alpha = 'a'; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_braces_in_single_line_string_between_field_and_class_open ===
class InputFieldSortingFieldBracesInSingleLineStringBetweenFieldAndClassOpenSliceViolation {
	final String zebra = "{ fake brace }";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_c_style_array_declarator_refused ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingFieldCStyleArrayDeclaratorRefusedSliceViolation {
	private int y[], x; // violation: Field 'x' (type 'int') must appear before 'y' (type 'int[]').
}
// === end ===

// === case: field_chunk_keywords_in_block_comment ===
class InputFieldSortingFieldChunkKeywordsInBlockCommentSliceViolation {
	String /* static final = */ zebra;

	String /* static final = */ alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_chunk_keywords_in_string ===
class InputFieldSortingFieldChunkKeywordsInStringSliceViolation {
	final String zebra = "static final =";
	final String alpha = "static final ="; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_chunk_order ===
class InputFieldSortingFieldChunkOrderSliceViolation {
	int nonFinal;
	final int finalWithValue = 1; // violation: Field 'finalWithValue' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: field_chunk_order_all_three_chunks ===
class InputFieldSortingFieldChunkOrderAllThreeChunksSliceViolation {
	int c;
	final int b; // violation: Field 'b' (final without inline value) must appear before non-final fields.
	final int a = 1; // violation: Field 'a' (final with inline value) must appear before final without inline value fields.
}
// === end ===

// === case: field_circular_dependency ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingFieldCircularDependencySliceViolation {
	static final int A = InputFieldSortingFieldCircularDependencySliceViolation.B + 1; // violation: Field 'A' must appear after 'B' (dependency order).
	static final int B = A + 1;
	static final int y = 0;
	static final int x = 0; // violation: Field 'x' must appear before 'y' (alphabetical order, same type).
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
	final String zebra = "z";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_comment_escaped_line_terminator_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldCommentEscapedLineTerminatorSkipsSliceViolation {
	private int zeta = 1; // \u000a { alpha = 9; }
	private int alpha = 3; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_annotation_param_order_merges ===
class InputFieldSortingFieldConsolidationAnnotationParamOrderMergesSliceViolation {
	@Multi(a = 1, b = 2)
	private long zeta;
	@Multi(b = 2, a = 1) // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private long alpha;
}
// === end ===

// === case: field_consolidation_base_annotation_line_comment ===
class InputFieldSortingFieldConsolidationBaseAnnotationLineCommentSliceViolation {
	@Deprecated
	private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
	@Deprecated // set in onBind
	private String body;
}
// === end ===

// === case: field_consolidation_base_carried_close_reorders ===
class InputFieldSortingFieldConsolidationBaseCarriedCloseReordersSliceViolation {
	private int width;
	/* in
	*/ private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_base_comment_before_type ===
class InputFieldSortingFieldConsolidationBaseCommentBeforeTypeSliceViolation {
	int beta;
	/* px */ int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_base_empty_block_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseEmptyBlockCommentReordersSliceViolation {
	private int width;
	/**/
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_base_leading_comment_reorders ===
class InputFieldSortingFieldConsolidationBaseLeadingCommentReordersSliceViolation {
	private int width;
	// in pixels
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_block_comment_contains_double_slash ===
class InputFieldSortingFieldConsolidationBlockCommentContainsDoubleSlashSliceViolation {
	String zebra /* fake // comment */;

	String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_candidate_annotation_line_comment ===
class InputFieldSortingFieldConsolidationCandidateAnnotationLineCommentSliceViolation {
	@Deprecated // set in onBind
	private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
	@Deprecated
	private String body;
}
// === end ===

// === case: field_consolidation_candidate_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeSemicolonSliceViolation {
	int beta /* px */;
	int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_candidate_comment_before_type ===
class InputFieldSortingFieldConsolidationCandidateCommentBeforeTypeSliceViolation {
	/* px */ int beta;
	int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_comment_line_splits_three_fields ===
class InputFieldSortingFieldConsolidationCommentLineSplitsThreeFieldsSliceViolation {
	private int beta;
	// note
	private int zeta;
	private int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_hoisted_comments_source_order ===
class InputFieldSortingFieldConsolidationHoistedCommentsSourceOrderSliceViolation {
	@Deprecated // set by native code
	private int zeta;
	@Deprecated // read by tests // violation: Field 'beta' must appear before 'zeta' (alphabetical order, same type).
	private int beta;
	@Deprecated // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
	private int alpha;
	private final int limit = 3; // violation: Field 'limit' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: field_consolidation_inline_base_stacked_commented_candidate ===
class InputFieldSortingFieldConsolidationInlineBaseStackedCommentedCandidateSliceViolation {
	@Deprecated // set in onBind
	private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
	@Deprecated private String body;
}
// === end ===

// === case: field_consolidation_keeps_directive_on_base ===
class InputFieldSortingFieldConsolidationKeepsDirectiveOnBaseSliceViolation {
	@Deprecated
	private int zeta;
	@Deprecated // NOSONAR // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int alpha;
}
// === end ===

// === case: field_consolidation_long_initializer_reorders_without_merge ===
class InputFieldSortingFieldConsolidationLongInitializerReordersWithoutMergeSliceViolation {
	int zeta = 1_000_000 + 2_000_000 + 3_000_000;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_moves_near_miss_directive ===
class InputFieldSortingFieldConsolidationMovesNearMissDirectiveSliceViolation {
	@Deprecated // NOSONA
	private int zeta;
	@Deprecated // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int alpha;
}
// === end ===

// === case: field_consolidation_nested_type_merges ===
class InputFieldSortingFieldConsolidationNestedTypeMergesSliceViolation {
	private ViewGroup.LayoutParams outer;
	private ViewGroup.LayoutParams inner; // violation: Field 'inner' must appear before 'outer' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_repeated_annotation_comment_closes_on_decl_line ===
class InputFieldSortingFieldConsolidationRepeatedAnnotationCommentClosesOnDeclLineSliceViolation {
	@Deprecated /* set in
	 */private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
	@Deprecated /* set in
	 */ private String body;
}
// === end ===

// === case: field_consolidation_repeated_annotation_line_comment_merges ===
class InputFieldSortingFieldConsolidationRepeatedAnnotationLineCommentMergesSliceViolation {
	@Deprecated // set in onBind
	private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
	@Deprecated // set in onBind
	private String body;
}
// === end ===

// === case: field_consolidation_repeated_directive_not_moved ===
class InputFieldSortingFieldConsolidationRepeatedDirectiveNotMovedSliceViolation {
	@Deprecated // NOSONAR
	private int zeta;
	@Deprecated // NOSONAR // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int alpha;
}
// === end ===

// === case: field_consolidation_shared_prefix_comment_merges ===
class InputFieldSortingFieldConsolidationSharedPrefixCommentMergesSliceViolation {
	/* px */ int zebra;
	/* px */ int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_across_block_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossBlockCommentLineSliceViolation {
	private int width;
	/* in pixels */
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_across_line_comment_line ===
class InputFieldSortingFieldConsolidationSkipsAcrossLineCommentLineSliceViolation {
	private int width;
	// in pixels
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_comment_before_semicolon ===
class InputFieldSortingFieldConsolidationSkipsBaseCommentBeforeSemicolonSliceViolation {
	int beta;
	int alpha /* px */; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_javadoc ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocSliceViolation {
	private int width;
	/** Height in pixels. */
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_annotation ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterAnnotationSliceViolation {
	@Deprecated private int width;
	@Deprecated /** d */ private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_close_at_column_zero ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCloseAtColumnZeroSliceViolation {
	private int width;
	/* in
*/ /** d */ private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_close_at_index_one ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCloseAtIndexOneSliceViolation {
	private int width;
	/* in
	*/ /** d */ private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_javadoc_after_carried_comment ===
class InputFieldSortingFieldConsolidationSkipsBaseJavadocAfterCarriedCommentSliceViolation {
	private int width;
	/* in
	 pixels */ /** doc */ private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_markdown_doc_comment ===
class InputFieldSortingFieldConsolidationSkipsBaseMarkdownDocCommentSliceViolation {
	private int width;
	/// Height in pixels.
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_base_starred_javadoc ===
class InputFieldSortingFieldConsolidationSkipsBaseStarredJavadocSliceViolation {
	private int width;
	/***/
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_candidate_with_block_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithBlockCommentSliceViolation {
	/* keep me */
	String zebra;

	String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_candidate_with_javadoc ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithJavadocSliceViolation {
	/** keep me */
	String zebra;

	String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_candidate_with_line_comment ===
class InputFieldSortingFieldConsolidationSkipsCandidateWithLineCommentSliceViolation {
	// keep me
	String zebra;

	String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_different_transient ===
class InputFieldSortingFieldConsolidationSkipsDifferentTransientSliceViolation {
	transient int zebra;
	int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_different_visibility ===
class InputFieldSortingFieldConsolidationSkipsDifferentVisibilitySliceViolation {
	int zebra;
	private int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_directive_ahead_of_base_type ===
class InputFieldSortingFieldConsolidationSkipsDirectiveAheadOfBaseTypeSliceViolation {
	int zeta;
	/* NOSONAR */ int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_directive_on_base_line ===
class InputFieldSortingFieldConsolidationSkipsDirectiveOnBaseLineSliceViolation {
	private int zeta;
	private int alpha; // NOSONAR // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_hoist_below_base_leading_comment_line ===
class InputFieldSortingFieldConsolidationSkipsHoistBelowBaseLeadingCommentLineSliceViolation {
	/* w */ private int width;
	// in pixels
	private int height; // violation: Field 'height' must appear before 'width' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_moved_directive_ahead_of_type ===
class InputFieldSortingFieldConsolidationSkipsMovedDirectiveAheadOfTypeSliceViolation {
	/* NOSONAR */ int zeta;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_skips_moved_directive_on_annotation_line ===
class InputFieldSortingFieldConsolidationSkipsMovedDirectiveOnAnnotationLineSliceViolation {
	@Deprecated // NOSONAR
	private int zeta;
	@Deprecated // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private int alpha;
}
// === end ===

// === case: field_consolidation_skips_other_run_of_same_key ===
class InputFieldSortingFieldConsolidationSkipsOtherRunOfSameKeySliceViolation {
	final int alpha = 1;
	final int beta;
	final int delta;
	final int gamma = 2; // violation: Field 'gamma' (final with inline value) must appear before final without inline value fields.

	InputFieldSortingFieldConsolidationSkipsOtherRunOfSameKeySliceViolation() {
		beta = 0;
		delta = 0;
	}
}
// === end ===

// === case: field_consolidation_skips_repeated_annotation_order ===
class InputFieldSortingFieldConsolidationSkipsRepeatedAnnotationOrderSliceViolation {
	@Tag("y")
	@Tag("x")
	String zebra;
	@Tag("x") // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	@Tag("y")
	String alpha;
}
// === end ===

// === case: field_consolidation_skips_same_simple_name_annotations ===
class InputFieldSortingFieldConsolidationSkipsSameSimpleNameAnnotationsSliceViolation {
	@javax.annotation.Nullable
	String zebra;
	@org.jetbrains.annotations.Nullable // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String alpha;
}
// === end ===

// === case: field_consolidation_skips_same_simple_nested_type ===
class InputFieldSortingFieldConsolidationSkipsSameSimpleNestedTypeSliceViolation {
	private ViewGroup.LayoutParams outer;
	private LinearLayout.LayoutParams inner; // violation: Field 'inner' must appear before 'outer' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_trailing_block_comment ===
class InputFieldSortingFieldConsolidationTrailingBlockCommentSliceViolation {
	int beta;
	int alpha; /* px */ // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_two_stacked_annotations ===
class InputFieldSortingFieldConsolidationTwoStackedAnnotationsSliceViolation {
	@Deprecated
	@SuppressWarnings("unused")
	private long zeta;
	@Deprecated // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	@SuppressWarnings("unused")
	private long alpha;
}
// === end ===

// === case: field_consolidation_wrapped_base_after_equals ===
class InputFieldSortingFieldConsolidationWrappedBaseAfterEqualsSliceViolation {
	private long timeout;
	private long delay = // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			60;
}
// === end ===

// === case: field_consolidation_wrapped_base_block_comment ===
class InputFieldSortingFieldConsolidationWrappedBaseBlockCommentSliceViolation {
	private long timeout;
	private long delay = 60 // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			/* ms */ * 1000;
}
// === end ===

// === case: field_consolidation_wrapped_base_dot ===
class InputFieldSortingFieldConsolidationWrappedBaseDotSliceViolation {
	private String timeout;
	private String delay = "60" // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			.trim();
}
// === end ===

// === case: field_consolidation_wrapped_base_equals_on_continuation ===
class InputFieldSortingFieldConsolidationWrappedBaseEqualsOnContinuationSliceViolation {
	private long timeout;
	private long delay // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			= 60;
}
// === end ===

// === case: field_consolidation_wrapped_base_minus ===
class InputFieldSortingFieldConsolidationWrappedBaseMinusSliceViolation {
	private long timeout;
	private long delay = 60 // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			- 1;
}
// === end ===

// === case: field_consolidation_wrapped_base_plus ===
class InputFieldSortingFieldConsolidationWrappedBasePlusSliceViolation {
	private long timeout;
	private long delay = 60 // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			+ 1000;
}
// === end ===

// === case: field_consolidation_wrapped_base_star ===
class InputFieldSortingFieldConsolidationWrappedBaseStarSliceViolation {
	private long timeout;
	private long delay = 60 // violation: Field 'delay' must appear before 'timeout' (alphabetical order, same type).
			* 1000;
}
// === end ===

// === case: field_consolidation_wrapped_candidate ===
class InputFieldSortingFieldConsolidationWrappedCandidateSliceViolation {
	private long beta = 60
			* 1000;
	private long alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_wrapped_multi_var_base ===
class InputFieldSortingFieldConsolidationWrappedMultiVarBaseSliceViolation {
	private long zeta;
	private long alpha, // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
			beta;
}
// === end ===

// === case: field_consolidation_wraps_one_name_per_line ===
class InputFieldSortingFieldConsolidationWrapsOneNamePerLineSliceViolation {
	final String nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaC;
	final String nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaB; // violation: Field 'nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaB' must appear before 'nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaC' (alphabetical order, same type).
	final String nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaA; // violation: Field 'nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaA' must appear before 'nameAaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaB' (alphabetical order, same type).
}
// === end ===

// === case: field_consolidation_wraps_when_merged_too_long ===
class InputFieldSortingFieldConsolidationWrapsWhenMergedTooLongSliceViolation {
	final String veryLongNameGammaaaaaaaaa;
	final String veryLongNameEpsilonaaaaaa; // violation: Field 'veryLongNameEpsilonaaaaaa' must appear before 'veryLongNameGammaaaaaaaaa' (alphabetical order, same type).
	final String veryLongNameDeltaaaaaaaaa; // violation: Field 'veryLongNameDeltaaaaaaaaa' must appear before 'veryLongNameEpsilonaaaaaa' (alphabetical order, same type).
	final String veryLongNameBetaaaaaaaaaa; // violation: Field 'veryLongNameBetaaaaaaaaaa' must appear before 'veryLongNameDeltaaaaaaaaa' (alphabetical order, same type).
	final String veryLongNameAlphaaaaaaaaa; // violation: Field 'veryLongNameAlphaaaaaaaaa' must appear before 'veryLongNameBetaaaaaaaaaa' (alphabetical order, same type).
}
// === end ===

// === case: field_dependency_initializer_on_continuation_line ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingFieldDependencyInitializerOnContinuationLineSliceViolation {
	int beta = 1 // violation: Field 'beta' must appear after 'alpha' (dependency order).
			+ this.alpha;
	int alpha = 10;
}
// === end ===

// === case: field_dependency_order ===
class InputFieldSortingFieldDependencyOrderSliceViolation {
	static final int B = InputFieldSortingFieldDependencyOrderSliceViolation.A + 1; // violation: Field 'B' must appear after 'A' (dependency order).
	static final int A = 0;
}
// === end ===

// === case: field_depth_tracked_allfieldnames_excludes_inner_field ===
class InputFieldSortingFieldDepthTrackedAllfieldnamesExcludesInnerFieldSliceViolation {
	int zebra = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).

	class Inner {
		int beta = 5;
	}
}
// === end ===

// === case: field_depth_tracked_allfieldnames_excludes_nested_local ===
class InputFieldSortingFieldDepthTrackedAllfieldnamesExcludesNestedLocalSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	void m() {
		int charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_duplicate_text_below_does_not_steal_endidx ===
@SuppressWarnings("unused")
class InputFieldSortingFieldDuplicateTextBelowDoesNotStealEndIdxSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	void method() {
		int alpha = 2;
		System.out.println(alpha);
	}
}
// === end ===