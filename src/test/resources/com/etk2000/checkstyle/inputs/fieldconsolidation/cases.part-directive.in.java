package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: directive_ahead_of_first_type_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveAheadOfFirstTypeSkips {
	/* NOSONAR */ int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_ahead_of_rebuilt_wrapped_first_declaration_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveAheadOfRebuiltWrappedFirstDeclarationSkips {
	/* NOSONAR */ int zeta,
			beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_ahead_of_split_first_declaration_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveAheadOfSplitFirstDeclarationSkips {
	/* NOSONAR */ int alpha
			;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_ahead_of_wrapped_first_declaration_in_order_merges ===
class InputFieldConsolidationViolationDirectiveAheadOfWrappedFirstDeclarationInOrderMerges {
	/* NOSONAR */ int alpha,
			beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_among_first_declarators_in_order_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveAmongFirstDeclaratorsInOrderSkips {
	int alpha, /* NOSONAR */ beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_among_later_declarators_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveAmongLaterDeclaratorsSkips {
	int alpha;
	int beta, /* NOSONAR */ gamma; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_before_later_semicolon_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveBeforeLaterSemicolonSkips {
	int alpha;
	int beta /* NOSONAR */; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_block_ahead_of_type_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveBlockAheadOfTypeSkips {
	int alpha;
	/* NOSONAR */ int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_block_ending_on_join_line_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveBlockEndingOnJoinLineSkips {
	int alpha, /* NOSONAR
			*/ beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_checkstyle_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveCheckstyleSkips {
	int alpha;
	int beta; // CHECKSTYLE IGNORE MagicNumber // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_formatter_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationDirectiveFormatterSkips {
	int alpha;
	int beta; // @formatter:off // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_inside_first_initializer_in_order_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideFirstInitializerInOrderSkips {
	int alpha = /* NOSONAR */ 1;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_inside_later_initializer_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideLaterInitializerSkips {
	int alpha;
	int beta = /* NOSONAR */ 1; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_inside_rebuilt_first_initializer_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideRebuiltFirstInitializerSkips {
	int zeta = /* NOSONAR */ 1;
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_inside_rebuilt_first_initializer_sorted_after_initialized_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideRebuiltFirstInitializerSortedAfterInitializedSkips {
	int zeta = /* NOSONAR */ 1;
	int alpha = 2; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_leading_an_earlier_field_merges ===
class InputFieldConsolidationViolationDirectiveLeadingAnEarlierFieldMerges {
	//noinspection unused
	boolean label;
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_led_declaration_left_between_merges ===
class InputFieldConsolidationViolationDirectiveLedDeclarationLeftBetweenMerges {
	int alpha;
	String label; //noinspection unused
	int beta;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_led_declaration_skipped_later_ones_merge ===
class InputFieldConsolidationViolationDirectiveLedDeclarationSkippedLaterOnesMerge {
	//noinspection unused
	int alpha;
	int beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_middle_of_three_skips_whole_run ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveMiddleOfThreeSkipsWholeRun {
	int alpha;
	int beta; // NOSONAR // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_formatter_without_colon_merges ===
class InputFieldConsolidationViolationDirectiveNearMissFormatterWithoutColonMerges {
	int alpha;
	int beta; // @formatter off // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_language_capitalised_above_base_merges ===
class InputFieldConsolidationViolationDirectiveNearMissLanguageCapitalisedAboveBaseMerges {
	// Language=SQL
	private String query = "select 1";
	private String label = "x"; // violation: Fields 'label' and 'query' (type 'String') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_lowercase_checkstyle_merges ===
class InputFieldConsolidationViolationDirectiveNearMissLowercaseCheckstyleMerges {
	int alpha;
	int beta; // checkstyle:off // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_lowercase_nosonar_merges ===
class InputFieldConsolidationViolationDirectiveNearMissLowercaseNosonarMerges {
	int alpha;
	int beta; // nosonar // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_noinspection_capitalised_merges ===
class InputFieldConsolidationViolationDirectiveNearMissNoinspectionCapitalisedMerges {
	int alpha;
	int beta; // NoInspection // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_non_nls_without_dollar_merges ===
class InputFieldConsolidationViolationDirectiveNearMissNonNlsWithoutDollarMerges {
	int alpha;
	int beta; // NON-NLS-1 // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_nopm_merges ===
class InputFieldConsolidationViolationDirectiveNearMissNopmMerges {
	int alpha;
	int beta; // NOPM // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_nosona_merges ===
class InputFieldConsolidationViolationDirectiveNearMissNosonaMerges {
	int alpha;
	int beta; // NOSONA // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_plain_comment_between_annotation_and_type_merges ===
class InputFieldConsolidationViolationDirectiveNearMissPlainCommentBetweenAnnotationAndTypeMerges {
	@Deprecated
	// plain
	private String alpha;
	@Deprecated
	private String beta; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: directive_near_miss_spotless_without_colon_merges ===
class InputFieldConsolidationViolationDirectiveNearMissSpotlessWithoutColonMerges {
	int alpha;
	int beta; // spotless off // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_noinspection_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveNoinspectionSkips {
	int alpha;
	int beta; //noinspection unused // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_non_nls_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveNonNlsSkips {
	String alpha;
	String beta = "b"; //$NON-NLS-1$ // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: directive_nopmd_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveNopmdSkips {
	int alpha;
	int beta; // NOPMD // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_nosonar_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveNosonarSkips {
	int alpha;
	int beta; // NOSONAR // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_on_annotation_line_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveOnAnnotationLineSkips {
	@Deprecated
	int alpha;
	@Deprecated // NOSONAR
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_on_field_outside_run_merges ===
class InputFieldConsolidationViolationDirectiveOnFieldOutsideRunMerges {
	int alpha;
	String label; // NOSONAR
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_on_first_annotation_line_kept ===
class InputFieldConsolidationViolationDirectiveOnFirstAnnotationLineKept {
	@Deprecated // NOSONAR
	int alpha;
	@Deprecated
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_on_rebuilt_first_declaration_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveOnRebuiltFirstDeclarationSkips {
	int zeta /* NOSONAR */;
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_on_wrapped_continuation_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveOnWrappedContinuationSkips {
	int alpha;
	int beta, // NOSONAR // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
			gamma;
}
// === end ===

// === case: directive_repeating_kept_trailing_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveRepeatingKeptTrailingSkips {
	int alpha; // NOSONAR
	int beta; // NOSONAR // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_spotless_skips ===
// skip-reason: cannot consolidate: a comment around the fields switches a tool off or on for the lines after it or counts lines, and the merge would move names into or out of its reach
class InputFieldConsolidationViolationDirectiveSpotlessSkips {
	int alpha;
	int beta; // spotless:off // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_statement_scoped_near_miss_capitalised_merges ===
class InputFieldConsolidationViolationDirectiveStatementScopedNearMissCapitalisedMerges {
	// NoInspection unused
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_text_in_string_merges ===
class InputFieldConsolidationViolationDirectiveTextInStringMerges {
	String alpha;
	String beta = "// NOSONAR"; // violation: Fields 'beta' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: directive_trailing_first_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveTrailingFirstSkips {
	int alpha; // NOSONAR
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_trailing_line_above_not_statement_merges ===
class InputFieldConsolidationViolationDirectiveTrailingLineAboveNotStatementMerges {
	boolean label; // NOSONAR
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: directive_with_plain_comment_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveWithPlainCommentSkips {
	int alpha;
	int beta; // why // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma; // NOSONAR // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===