package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enumkeyword_in_text_block ===
class OuterEnumKeywordInTextBlock {
	static final String docs = """
			preamble
			content with enum keyword
			""";
}

enum InputFieldSortingEnumKeywordInTextBlockSliceViolation {
	ZEBRA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'ZEBRA' (alphabetical order).
}
// === end ===

// === case: enumkeyword_in_text_block_above_class ===
class InputFieldSortingEnumKeywordInTextBlockAboveClassSliceViolation {
	static final String docs = """
			line one
			describes enum constants list
			more lines
			""";
	final int beta = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumkeyword_lookback_across_block_comment_47_lines ===
enum
/*
 * 1
 * 2
 * 3
 * 4
 * 5
 * 6
 * 7
 * 8
 * 9
 * 10
 * 11
 * 12
 * 13
 * 14
 * 15
 * 16
 * 17
 * 18
 * 19
 * 20
 * 21
 * 22
 * 23
 * 24
 * 25
 * 26
 * 27
 * 28
 * 29
 * 30
 * 31
 * 32
 * 33
 * 34
 * 35
 * 36
 * 37
 * 38
 * 39
 * 40
 * 41
 * 42
 * 43
 * 44
 * 45
 * 46
 * 47
 */
InputFieldSortingEnumkeywordLookbackAcrossBlockComment47LinesSliceViolation {
	BETA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).
}
// === end ===

// === case: enumkeyword_lookback_across_block_comment_48_lines ===
enum
/*
 * 1
 * 2
 * 3
 * 4
 * 5
 * 6
 * 7
 * 8
 * 9
 * 10
 * 11
 * 12
 * 13
 * 14
 * 15
 * 16
 * 17
 * 18
 * 19
 * 20
 * 21
 * 22
 * 23
 * 24
 * 25
 * 26
 * 27
 * 28
 * 29
 * 30
 * 31
 * 32
 * 33
 * 34
 * 35
 * 36
 * 37
 * 38
 * 39
 * 40
 * 41
 * 42
 * 43
 * 44
 * 45
 * 46
 * 47
 * 48
 */
InputFieldSortingEnumkeywordLookbackAcrossBlockComment48LinesSliceViolation {
	BETA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).
}
// === end ===

// === case: enumkeyword_lookback_stops_at_sibling_close_brace ===
enum InputFieldSortingEnumKeywordLookbackStopsAtSiblingCloseBraceOuter {
	A;

	int someMethod() {
		return 1;
	}
}

class InputFieldSortingEnumKeywordLookbackStopsAtSiblingCloseBraceSliceViolation {
	final int beta = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumkeyword_sibling_enum_lookback_boundary ===
enum InputFieldSortingEnumKeywordSiblingEnumA {
	A
}

class InputFieldSortingEnumKeywordSiblingEnumLookbackBoundarySliceViolation {
	final int beta = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumsameline_inner ===
class InputFieldSortingEnumSameLineInnerSliceViolation {
	enum Inner {
		ALPHA, BETA // violation: Enum constant 'BETA' must be on its own line.
	}
}
// === end ===

// === case: enumsameline_interior_block_comment ===
enum InputFieldSortingEnumSameLineInteriorBlockCommentSliceViolation {
	ALPHA, /* mid */ BETA, GAMMA // violation: Enum constant 'BETA' must be on its own line. // violation: Enum constant 'GAMMA' must be on its own line.
}
// === end ===

// === case: enumsameline_text_block_arg ===
enum InputFieldSortingEnumSameLineTextBlockArgSliceViolation {
	ALPHA("""x"""), BETA // violation: Enum constant 'BETA' must be on its own line.
}
// === end ===

// === case: enumsameline_trailing_block_comment_fake_comma ===
enum InputFieldSortingEnumSameLineTrailingBlockCommentFakeCommaSliceViolation {
	ALPHA, BETA; /* fake , Z */ // violation: Enum constant 'BETA' must be on its own line.

	static final int VAL = 1;
}
// === end ===

// === case: enumsameline_whole_enum_one_line ===
enum InputFieldSortingEnumSameLineWholeEnumOneLineSliceViolation { ALPHA, BETA } // violation: Enum constant 'BETA' must be on its own line.
// === end ===

// === case: enumsameline_with_body_brace_depth ===
enum InputFieldSortingEnumSameLineWithBodyBraceDepthSliceViolation {
	BETA { void foo() {} }, ALPHA // violation: Enum constant 'ALPHA' must be on its own line. // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).
}
// === end ===

// === case: enumsplit_annotated_same_line ===
enum InputFieldSortingEnumSplitAnnotatedSameLineSliceViolation {
	@Deprecated ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_annotation_arg_structural_chars ===
enum InputFieldSortingEnumSplitAnnotationArgStructuralCharsSliceViolation {
	ALPHA, @SuppressWarnings("{ } , // /*") ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_blank_line_between_constants ===
enum InputFieldSortingEnumSplitBlankLineBetweenConstantsSliceViolation {
	ALPHA,

	BETA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_brace_open_shared ===
enum InputFieldSortingEnumSplitBraceOpenSharedSliceViolation { ALPHA, BETA, // violation: Enum constant 'BETA' must be on its own line.
	ZETA
}
// === end ===

// === case: enumsplit_comment_after_comma ===
enum InputFieldSortingEnumSplitCommentAfterCommaSliceViolation {
	ALPHA, /* mid */ ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_comment_before_separator ===
enum InputFieldSortingEnumSplitCommentBeforeSeparatorSliceViolation {
	ALPHA /* t */, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_comment_between_annotation_and_constant ===
enum InputFieldSortingEnumSplitCommentBetweenAnnotationAndConstantSliceViolation {
	@Deprecated
	// note
	ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_comment_open_after_terminator ===
// skip-reason: cannot split enum constants onto their own lines: a comment between them does not close on the line it opens
enum InputFieldSortingEnumSplitCommentOpenAfterTerminatorSliceViolation {
	ALPHA, BETA, // violation: Enum constant 'BETA' must be on its own line.
	ZETA; /*
	legacy ordinal order is load-bearing
	*/

	int rgb;
}
// === end ===

// === case: enumsplit_comment_open_on_header_line ===
// skip-reason: cannot split enum constants onto their own lines: a comment between them does not close on the line it opens
enum InputFieldSortingEnumSplitCommentOpenOnHeaderLineSliceViolation { /*
ordinal order is load-bearing
*/
	ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_constant_ending_on_shared_line_non_nls_skips ===
// skip-reason: cannot split enum constants onto their own lines: a tool directive shares their line and would then act on only one of them
enum InputFieldSortingEnumSplitConstantEndingOnSharedLineNonNlsSkipsSliceViolation {
	ALPHA("a"), BETA("b", // violation: Enum constant 'BETA' must be on its own line.
		"x"), GAMMA("c"); //$NON-NLS-1$

	InputFieldSortingEnumSplitConstantEndingOnSharedLineNonNlsSkipsSliceViolation(String... values) {
	}
}
// === end ===

// === case: enumsplit_constant_ending_on_shared_line_nosonar_skips ===
// skip-reason: cannot split enum constants onto their own lines: a tool directive shares their line and would then act on only one of them
enum InputFieldSortingEnumSplitConstantEndingOnSharedLineNosonarSkipsSliceViolation {
	ALPHA("a"), BETA("b", // violation: Enum constant 'BETA' must be on its own line.
		"x"), GAMMA("c"); // NOSONAR

	InputFieldSortingEnumSplitConstantEndingOnSharedLineNosonarSkipsSliceViolation(String... values) {
	}
}
// === end ===

// === case: enumsplit_constant_ending_on_shared_line_splits ===
enum InputFieldSortingEnumSplitConstantEndingOnSharedLineSplitsSliceViolation {
	ALPHA("a"), BETA("b", // violation: Enum constant 'BETA' must be on its own line.
		"x"), GAMMA("c");

	InputFieldSortingEnumSplitConstantEndingOnSharedLineSplitsSliceViolation(String... values) {
	}
}
// === end ===

// === case: enumsplit_directive_on_unshared_line_splits ===
enum InputFieldSortingEnumSplitDirectiveOnUnsharedLineSplitsSliceViolation {
	ALPHA, // NOSONAR
	BETA, GAMMA // violation: Enum constant 'GAMMA' must be on its own line.
}
// === end ===

// === case: enumsplit_formatter_off_above_header_splits ===
// @formatter:off
enum InputFieldSortingEnumSplitFormatterOffAboveHeaderSplitsSliceViolation {
	ALPHA, BETA // violation: Enum constant 'BETA' must be on its own line.
}
// === end ===

// === case: enumsplit_formatter_off_on_header_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
enum InputFieldSortingEnumSplitFormatterOffOnHeaderSkipsSliceViolation { // @formatter:off
	ALPHA, BETA // violation: Enum constant 'BETA' must be on its own line.
}
// === end ===

// === case: enumsplit_header_line_comment ===
enum InputFieldSortingEnumSplitHeaderLineCommentSliceViolation { // note
	ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_javadoc_after_comma ===
enum InputFieldSortingEnumSplitJavadocAfterCommaSliceViolation {
	ALPHA, BETA, /** doc */ // violation: Enum constant 'BETA' must be on its own line.
	ZETA
}
// === end ===

// === case: enumsplit_javadoc_before_terminator ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
enum InputFieldSortingEnumSplitJavadocBeforeTerminatorSliceViolation {
	ALPHA, BETA, // violation: Enum constant 'BETA' must be on its own line.
	ZETA /** @deprecated */;

	int legacy;
}
// === end ===

// === case: enumsplit_line_count_window_ending_above_header_splits ===
class InputFieldSortingEnumSplitLineCountWindowEndingAboveHeaderSplitsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	static final int LIMIT = 42;

	enum Inner {
		ALPHA, BETA // violation: Enum constant 'BETA' must be on its own line.
	}
}
// === end ===

// === case: enumsplit_line_count_window_from_below_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
enum InputFieldSortingEnumSplitLineCountWindowFromBelowSkipsSliceViolation {
	ALPHA(42), ZETA(7); // violation: Enum constant 'ZETA' must be on its own line.
	// CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
	static final int OTHER = 1;
}
// === end ===

// === case: enumsplit_line_count_window_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
enum InputFieldSortingEnumSplitLineCountWindowSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	ALPHA(42), ZETA(7) // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_list_tail_comment_no_trailing_comma ===
enum InputFieldSortingEnumSplitListTailCommentNoTrailingCommaSliceViolation {
	ACTIVE, ZOMBIE // violation: Enum constant 'ZOMBIE' must be on its own line.
	// NOTE: order is serialized to disk
	;

	int x;
}
// === end ===

// === case: enumsplit_list_tail_comment_own_line ===
enum InputFieldSortingEnumSplitListTailCommentOwnLineSliceViolation {
	ACTIVE, ZOMBIE, // violation: Enum constant 'ZOMBIE' must be on its own line.
	// NOTE: order is serialized to disk
	;

	int x;
}
// === end ===

// === case: enumsplit_member_shares_terminator_line ===
class InputFieldSortingEnumSplitMemberSharesTerminatorLineSliceViolation {
	enum Inner {
		ALPHA, ZETA; static final int VAL = 1; // violation: Enum constant 'ZETA' must be on its own line.
	}
}
// === end ===

// === case: enumsplit_multiline_annotation_first_line_shared ===
enum InputFieldSortingEnumSplitMultilineAnnotationFirstLineSharedSliceViolation {
	ALPHA, @SuppressWarnings(
			"x")
	BETA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_non_canonical_indent ===
enum InputFieldSortingEnumSplitNonCanonicalIndentSliceViolation {
			ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_non_nls_tail_skips ===
// skip-reason: cannot split enum constants onto their own lines: a tool directive shares their line and would then act on only one of them
enum InputFieldSortingEnumSplitNonNlsTailSkipsSliceViolation {
	FAIL("fail"), OK("ok") //$NON-NLS-1$ //$NON-NLS-2$ // violation: Enum constant 'OK' must be on its own line.
}
// === end ===

// === case: enumsplit_nosonar_block_comment_closing_on_shared_line_skips ===
// skip-reason: cannot split enum constants onto their own lines: a tool directive shares their line and would then act on only one of them
enum InputFieldSortingEnumSplitNosonarBlockCommentClosingOnSharedLineSkipsSliceViolation {
	/* NOSONAR
	 */ ALPHA, BETA // violation: Enum constant 'BETA' must be on its own line.
}
// === end ===

// === case: enumsplit_nosonar_tail_skips ===
// skip-reason: cannot split enum constants onto their own lines: a tool directive shares their line and would then act on only one of them
enum InputFieldSortingEnumSplitNosonarTailSkipsSliceViolation {
	ALPHA, ZETA // NOSONAR // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_stacked_annotations_after_previous ===
enum InputFieldSortingEnumSplitStackedAnnotationsAfterPreviousSliceViolation {
	ALPHA, /* mid */ @Deprecated @SuppressWarnings("x") ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_switch_directive_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
enum InputFieldSortingEnumSplitSwitchDirectiveSkipsSliceViolation {
	// @formatter:off
	ALPHA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
	// @formatter:on
}
// === end ===

// === case: enumsplit_text_block_arg_multiline ===
enum InputFieldSortingEnumSplitTextBlockArgMultilineSliceViolation {
	ALPHA("""
			x
			"""), BETA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===

// === case: enumsplit_trailing_comma ===
enum InputFieldSortingEnumSplitTrailingCommaSliceViolation {
	ALPHA, BETA, // violation: Enum constant 'BETA' must be on its own line.
}
// === end ===

// === case: enumsplit_trailing_comma_then_terminator_comment ===
enum InputFieldSortingEnumSplitTrailingCommaThenTerminatorCommentSliceViolation {
	ALPHA, ZETA, // done // violation: Enum constant 'ZETA' must be on its own line.
	;

	int x;
}
// === end ===

// === case: enumsplit_trailing_comment_multiline ===
// skip-reason: cannot relocate a comment trailing an enum constant: it spans multiple lines
enum InputFieldSortingEnumSplitTrailingCommentMultilineSliceViolation {
	ALPHA /* a */
	/* b */, BETA, ZETA // violation: Enum constant 'ZETA' must be on its own line.
}
// === end ===