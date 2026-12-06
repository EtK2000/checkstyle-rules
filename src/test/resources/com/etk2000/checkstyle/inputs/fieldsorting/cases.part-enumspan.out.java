package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enumspan_annotation_arg_array_value ===
enum InputFieldSortingEnumSpanAnnotationArgArrayValueSliceViolation {
	ZETA,
	@SuppressWarnings({"a", "b"}) ALPHA
}
// === end ===

// === case: enumspan_annotation_arg_empty_parens ===
enum InputFieldSortingEnumSpanAnnotationArgEmptyParensSliceViolation {
	ZETA,
	@Deprecated() ALPHA
}
// === end ===

// === case: enumspan_annotation_arg_member_value_pair ===
enum InputFieldSortingEnumSpanAnnotationArgMemberValuePairSliceViolation {
	ZETA,
	@SuppressWarnings(value = "unused") ALPHA
}
// === end ===

// === case: enumspan_annotation_arg_structural_chars ===
enum InputFieldSortingEnumSpanAnnotationArgStructuralCharsSliceViolation {
	ZETA,
	@SuppressWarnings("{ } , // /*") ALPHA
}
// === end ===

// === case: enumspan_blank_line_between_constants ===
enum InputFieldSortingEnumSpanBlankLineBetweenConstantsSliceViolation {
	ZETA,

	ALPHA
}
// === end ===

// === case: enumspan_block_comment_before_terminator ===
enum InputFieldSortingEnumSpanBlockCommentBeforeTerminatorSliceViolation {
	BETA,
	ALPHA,
	ZETA /* note */;

	int legacy;
}
// === end ===

// === case: enumspan_block_comment_before_terminator_line ===
enum InputFieldSortingEnumSpanBlockCommentBeforeTerminatorLineSliceViolation {
	GREEN,
	BLUE
	/* Shared helper. */
	;

	void helper() {
	}
}
// === end ===

// === case: enumspan_brace_close_shared ===
enum InputFieldSortingEnumSpanBraceCloseSharedSliceViolation {
	ALPHA,
	BETA
}
// === end ===

// === case: enumspan_brace_open_shared ===
enum InputFieldSortingEnumSpanBraceOpenSharedSliceViolation { BETA,
	ALPHA
}
// === end ===

// === case: enumspan_brace_shared_with_semi_body ===
enum InputFieldSortingEnumSpanBraceSharedWithSemiBodySliceViolation {
	ALPHA,
	BETA;

	static final int VAL = 1;
}
// === end ===

// === case: enumspan_code_suffix_text_block ===
enum InputFieldSortingEnumSpanCodeSuffixTextBlockSliceViolation {
	ZETA,
	ALPHA; String d = """
			x
			""";
}
// === end ===

// === case: enumspan_comment_before_constant_ident ===
enum InputFieldSortingEnumSpanCommentBeforeConstantIdentSliceViolation {
	ZETA,
	/* c */ ALPHA
}
// === end ===

// === case: enumspan_comment_before_separator ===
enum InputFieldSortingEnumSpanCommentBeforeSeparatorSliceViolation {
	ZETA /* t */,
	ALPHA
}
// === end ===

// === case: enumspan_comment_between_annotation_and_constant ===
enum InputFieldSortingEnumSpanCommentBetweenAnnotationAndConstantSliceViolation {
	ZETA,
	@Deprecated
	// note
	ALPHA
}
// === end ===

// === case: enumspan_comment_between_stacked_annotations ===
enum InputFieldSortingEnumSpanCommentBetweenStackedAnnotationsSliceViolation {
	ZETA,
	@Deprecated /* x */ @SuppressWarnings("y")
	ALPHA
}
// === end ===

// === case: enumspan_comment_block_trailer ===
enum InputFieldSortingEnumSpanCommentBlockTrailerSliceViolation {
	ZETA,
	ALPHA
	// tail
}
// === end ===

// === case: enumspan_comment_escaped_line_terminator_warns ===
enum InputFieldSortingEnumSpanCommentEscapedLineTerminatorWarnsSliceViolation {
	// \u000a
	ZETA,
	ALPHA
}
// === end ===

// === case: enumspan_comment_in_argument_list ===
enum InputFieldSortingEnumSpanCommentInArgumentListSliceViolation {
	ZETA(1),
	ALPHA(/* c */ 2);

	private final int value;

	InputFieldSortingEnumSpanCommentInArgumentListSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: enumspan_comment_in_constant_body ===
enum InputFieldSortingEnumSpanCommentInConstantBodySliceViolation {
	ZETA {
		// z note
	},
	ALPHA {
		// a note
	}
}
// === end ===

// === case: enumspan_comment_open_after_comma ===
enum InputFieldSortingEnumSpanCommentOpenAfterCommaSliceViolation {
	ZETA, /* ZETA is legacy;
	see #123 */
	ALPHA
}
// === end ===

// === case: enumspan_comment_open_after_terminator ===
enum InputFieldSortingEnumSpanCommentOpenAfterTerminatorSliceViolation {
	ZETA,
	ALPHA,
	BETA; /*
	legacy ordinal order is load-bearing
	*/

	int rgb;
}
// === end ===

// === case: enumspan_comment_open_on_header_line ===
enum InputFieldSortingEnumSpanCommentOpenOnHeaderLineSliceViolation { /*
ordinal order is load-bearing
*/
	ZETA,
	ALPHA
}
// === end ===

// === case: enumspan_comment_straddles_comma ===
enum InputFieldSortingEnumSpanCommentStraddlesCommaSliceViolation {
	ZETA, /*a*/
	/*b*/ ALPHA
}
// === end ===

// === case: enumspan_escaped_triple_quote ===
enum InputFieldSortingEnumSpanEscapedTripleQuoteSliceViolation {
	ZETA,
	@SuppressWarnings("\"\"\"") ALPHA
}
// === end ===

// === case: enumspan_generic_implements_header ===
enum InputFieldSortingEnumSpanGenericImplementsHeaderSliceViolation implements Comparable<InputFieldSortingEnumSpanGenericImplementsHeaderSliceViolation> {
	ZETA,
	ALPHA
}
// === end ===

// === case: enumspan_header_line_comment ===
enum InputFieldSortingEnumSpanHeaderLineCommentSliceViolation { // note
	ZETA,
	ALPHA
}
// === end ===

// === case: enumspan_javadoc_after_comma_warns ===
enum InputFieldSortingEnumSpanJavadocAfterCommaWarnsSliceViolation {
	ZETA, /** doc */
	ALPHA
}
// === end ===

// === case: enumspan_javadoc_before_terminator_line_warns ===
enum InputFieldSortingEnumSpanJavadocBeforeTerminatorLineWarnsSliceViolation {
	GREEN,
	BLUE
	/** Shared helper. */
	;

	void helper() {
	}
}
// === end ===

// === case: enumspan_javadoc_before_terminator_warns ===
enum InputFieldSortingEnumSpanJavadocBeforeTerminatorWarnsSliceViolation {
	BETA,
	ALPHA,
	ZETA /** @deprecated */;

	int legacy;
}
// === end ===

// === case: enumspan_javadoc_multiline ===
enum InputFieldSortingEnumSpanJavadocMultilineSliceViolation {
	/**
	 * zeta.
	 */
	ZETA,
	/**
	 * alpha.
	 */
	ALPHA
}
// === end ===

// === case: enumspan_lead_both_owners ===
enum InputFieldSortingEnumSpanLeadBothOwnersSliceViolation {
	// note-z
	ZETA,
	// note-a
	ALPHA
}
// === end ===

// === case: enumspan_lead_first_not_sorted ===
enum InputFieldSortingEnumSpanLeadFirstNotSortedSliceViolation {
	// note
	ZETA,
	ALPHA
}
// === end ===

// === case: enumspan_lead_first_stays_first ===
enum InputFieldSortingEnumSpanLeadFirstStaysFirstSliceViolation {
	// note
	ALPHA,
	BETA
}
// === end ===

// === case: enumspan_list_tail_block_comment_multiline ===
enum InputFieldSortingEnumSpanListTailBlockCommentMultilineSliceViolation {
	ZOMBIE,
	ACTIVE
	/* line1

	   line3 */
	;

	int x;
}
// === end ===

// === case: enumspan_list_tail_comment_no_trailing_comma ===
enum InputFieldSortingEnumSpanListTailCommentNoTrailingCommaSliceViolation {
	ZOMBIE,
	ACTIVE
	// NOTE: order is serialized to disk
	;

	int x;
}
// === end ===

// === case: enumspan_list_tail_comment_own_line ===
enum InputFieldSortingEnumSpanListTailCommentOwnLineSliceViolation {
	ZOMBIE,
	ACTIVE,
	// NOTE: order is serialized to disk
	;

	int x;
}
// === end ===

// === case: enumspan_member_shares_terminator_line ===
class InputFieldSortingEnumSpanMemberSharesTerminatorLineSliceViolation {
	enum Inner {
		ZETA,
		ALPHA; static final int VAL = 1;
	}
}
// === end ===

// === case: enumspan_multiline_annotation_first_line_shared ===
enum InputFieldSortingEnumSpanMultilineAnnotationFirstLineSharedSliceViolation {
	BETA, @SuppressWarnings(
			"x")
	ALPHA
}
// === end ===

// === case: enumspan_nested_type_after_terminator ===
enum InputFieldSortingEnumSpanNestedTypeAfterTerminatorSliceViolation {
	ZETA,
	ALPHA;

	interface Marker {
	}
}
// === end ===

// === case: enumspan_non_canonical_indent ===
enum InputFieldSortingEnumSpanNonCanonicalIndentSliceViolation {
			ZETA,
			ALPHA
}
// === end ===

// === case: enumspan_perm_acb ===
enum InputFieldSortingEnumSpanPermAcbSliceViolation {
	// L-A
	AAA, // T-A
	// L-C
	CCC, // T-C
	// L-B
	BBB // T-B
}
// === end ===

// === case: enumspan_perm_bac ===
enum InputFieldSortingEnumSpanPermBacSliceViolation {
	// L-B
	BBB, // T-B
	// L-A
	AAA, // T-A
	// L-C
	CCC // T-C
}
// === end ===

// === case: enumspan_perm_bca ===
enum InputFieldSortingEnumSpanPermBcaSliceViolation {
	// L-B
	BBB, // T-B
	// L-C
	CCC, // T-C
	// L-A
	AAA // T-A
}
// === end ===

// === case: enumspan_perm_cab ===
enum InputFieldSortingEnumSpanPermCabSliceViolation {
	// L-C
	CCC, // T-C
	// L-A
	AAA, // T-A
	// L-B
	BBB // T-B
}
// === end ===

// === case: enumspan_perm_cba ===
enum InputFieldSortingEnumSpanPermCbaSliceViolation {
	// L-C
	CCC, // T-C
	// L-B
	BBB, // T-B
	// L-A
	AAA // T-A
}
// === end ===

// === case: enumspan_stacked_annotations_after_previous ===
enum InputFieldSortingEnumSpanStackedAnnotationsAfterPreviousSliceViolation {
	ZETA,
	/* mid */ @Deprecated
	@SuppressWarnings("x")
	ALPHA
}
// === end ===

// === case: enumspan_string_delimiter_before_annotation ===
enum InputFieldSortingEnumSpanStringDelimiterBeforeAnnotationSliceViolation {
	@SuppressWarnings(
			"unchecked") @Deprecated
	BETA,
	ALPHA
}
// === end ===

// === case: enumspan_string_with_block_comment_marker ===
enum InputFieldSortingEnumSpanStringWithBlockCommentMarkerSliceViolation {
	ZETA,
	@SuppressWarnings("/* not a comment */") ALPHA
}
// === end ===

// === case: enumspan_suffix_unclosed_comment_after_brace ===
enum InputFieldSortingEnumSpanSuffixUnclosedCommentAfterBraceSliceViolation {
	ZETA,
	ALPHA,
	BETA } /*
still open
*/
// === end ===

// === case: enumspan_supplementary_annotation_arg ===
enum InputFieldSortingEnumSpanSupplementaryAnnotationArgSliceViolation {
	ZETA,
	@SuppressWarnings("𝐀") ALPHA
}
// === end ===

// === case: enumspan_supplementary_constant_name ===
enum InputFieldSortingEnumSpanSupplementaryConstantNameSliceViolation {
	ZETA,
	ALPHA𝐀
}
// === end ===

// === case: enumspan_text_block_arg_multiline ===
enum InputFieldSortingEnumSpanTextBlockArgMultilineSliceViolation {
	ZETA("""
			x
			"""),
	ALPHA
}
// === end ===

// === case: enumspan_text_block_in_constant_body ===
enum InputFieldSortingEnumSpanTextBlockInConstantBodySliceViolation {
	ZETA {
		String v() {
			return """
					z""";
		}
	},
	ALPHA {
		String v() {
			return """
					a""";
		}
	}
}
// === end ===

// === case: enumspan_trailing_comma ===
enum InputFieldSortingEnumSpanTrailingCommaSliceViolation {
	BETA,
	ALPHA,
}
// === end ===

// === case: enumspan_trailing_comma_terminator_comment_multiline ===
enum InputFieldSortingEnumSpanTrailingCommaTerminatorCommentMultilineSliceViolation {
	ZETA,
	ALPHA, // done
	// more
	;

	int x;
}
// === end ===

// === case: enumspan_trailing_comma_then_terminator_comment ===
enum InputFieldSortingEnumSpanTrailingCommaThenTerminatorCommentSliceViolation {
	ZETA,
	ALPHA, // done
	;

	int x;
}
// === end ===

// === case: enumspan_trailing_comment_multiline ===
enum InputFieldSortingEnumSpanTrailingCommentMultilineSliceViolation {
	ZETA /* a */
	/* b */, ALPHA
}
// === end ===