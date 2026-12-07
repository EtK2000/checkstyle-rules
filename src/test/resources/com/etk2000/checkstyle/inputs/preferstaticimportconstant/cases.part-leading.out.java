package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: leading_annotation_above_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingAnnotationAboveDeletesAnnotationSliceViolation {
}
// === end ===

// === case: leading_block_comment_above_field_is_kept_when_field_goes ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentAboveFieldIsKeptWhenFieldGoesSliceViolation {
	int y;
	/*
	 * Documents X.
	 */
}
// === end ===

// === case: leading_block_comment_above_with_member_after_blank_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentAboveWithMemberAfterBlankKeepsCommentSliceViolation {
	/* about X */

	private static final int Y = 5;
}
// === end ===

// === case: leading_block_comment_before_decl_on_same_line_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentBeforeDeclOnSameLineDeletesCommentSliceViolation {
}
// === end ===

// === case: leading_block_comment_checkstyle_off_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentCheckstyleOffAboveIsKeptSliceViolation {
	/* CHECKSTYLE:OFF */
}
// === end ===

// === case: leading_block_comment_ending_with_noinspection_word_with_member_following_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentEndingWithNoinspectionWordWithMemberFollowingIsKeptSliceViolation {
	/* see Foo, and
	noinspection is not needed */
	private static final int Y = 5;
}
// === end ===

// === case: leading_block_comment_region_directive_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentRegionDirectiveAboveIsKeptSliceViolation {
	/* region Aliases */
}
// === end ===

// === case: leading_checkstyle_off_above_javadoc_keeps_directive_deletes_javadoc ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCheckstyleOffAboveJavadocKeepsDirectiveDeletesJavadocSliceViolation {
	// CHECKSTYLE:OFF
}
// === end ===

// === case: leading_checkstyle_off_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCheckstyleOffCommentAboveIsKeptSliceViolation {
	// CHECKSTYLE:OFF
}
// === end ===

// === case: leading_code_and_wrapped_annotation_closing_on_decl_line_splits_twice ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCodeAndWrappedAnnotationClosingOnDeclLineSplitsTwiceSliceViolation {
	int z;
}
// === end ===

// === case: leading_code_before_annotation_above_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCodeBeforeAnnotationAboveDeclOnSameLineSliceViolation {
	int z;
}
// === end ===

// === case: leading_code_starting_with_block_comment_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCodeStartingWithBlockCommentBeforeDeclOnSameLineSliceViolation {
	/* note */ int z;
}
// === end ===

// === case: leading_comment_run_containing_region_directive_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCommentRunContainingRegionDirectiveIsKeptSliceViolation {
	// region Aliases
	// the X alias
}
// === end ===

// === case: leading_comment_run_with_checkstyle_off_on_later_line_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingCommentRunWithCheckstyleOffOnLaterLineIsKeptSliceViolation {
	// the X alias
	// CHECKSTYLE:OFF
}
// === end ===

// === case: leading_editor_fold_close_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingEditorFoldCloseCommentAboveIsKeptSliceViolation {
	// </editor-fold>
}
// === end ===

// === case: leading_editor_fold_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingEditorFoldCommentAboveIsKeptSliceViolation {
	// <editor-fold desc="Aliases">
}
// === end ===

// === case: leading_empty_block_comment_above_with_member_following_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingEmptyBlockCommentAboveWithMemberFollowingIsKeptSliceViolation {
	/**/
	private static final int Y = 5;
}
// === end ===

// === case: leading_endregion_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingEndregionCommentAboveIsKeptSliceViolation {
	// endregion
}
// === end ===

// === case: leading_flagged_alias_before_alias_on_same_line_both_deleted ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingFlaggedAliasBeforeAliasOnSameLineBothDeletedSliceViolation {
}
// === end ===

// === case: leading_formatter_off_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingFormatterOffCommentAboveIsKeptSliceViolation {
	// @formatter:off
}
// === end ===

// === case: leading_hash_endregion_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingHashEndregionCommentAboveIsKeptSliceViolation {
	//#endregion
}
// === end ===

// === case: leading_hash_region_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingHashRegionCommentAboveIsKeptSliceViolation {
	//#region Aliases
}
// === end ===

// === case: leading_javadoc_above_deletes_comment_with_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocAboveDeletesCommentWithFieldSliceViolation {
}
// === end ===

// === case: leading_javadoc_above_with_member_following_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocAboveWithMemberFollowingDeletesCommentSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_continuation_above_deletes_comment_with_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocContinuationAboveDeletesCommentWithFieldSliceViolation {
}
// === end ===

// === case: leading_javadoc_then_block_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocThenBlockCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_then_checkstyle_off_above_keeps_whole_run ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocThenCheckstyleOffAboveKeepsWholeRunSliceViolation {
	/** Max retries. */
	// CHECKSTYLE:OFF
}
// === end ===

// === case: leading_javadoc_then_line_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocThenLineCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_then_noinspection_above_with_member_following_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingJavadocThenNoinspectionAboveWithMemberFollowingDeletesBothSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_field_is_kept_when_field_goes ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveFieldIsKeptWhenFieldGoesSliceViolation {
	// explains why
}
// === end ===

// === case: leading_line_comment_above_javadoc_with_closing_brace_following_keeps_line_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveJavadocWithClosingBraceFollowingKeepsLineCommentSliceViolation {
	// Constants
}
// === end ===

// === case: leading_line_comment_above_javadoc_with_member_following_keeps_line_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveJavadocWithMemberFollowingKeepsLineCommentSliceViolation {
	// Constants
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_noinspection_with_member_following_keeps_line_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveNoinspectionWithMemberFollowingKeepsLineCommentSliceViolation {
	// Constants
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_with_blank_line_above_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveWithBlankLineAboveKeepsCommentSliceViolation {
	int y;

	// about X
}
// === end ===

// === case: leading_line_comment_below_code_line_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeLineKeepsCommentSliceViolation {
	private int count;
	// about X
}
// === end ===

// === case: leading_line_comment_below_code_with_trailing_block_comment_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeWithTrailingBlockCommentKeepsCommentSliceViolation {
	private int count; /* cached */
	// about X
}
// === end ===

// === case: leading_line_comment_continuing_trailing_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentContinuingTrailingCommentAboveIsKeptSliceViolation {
	private int count; // cached size, recomputed
	// lazily on the first add
}
// === end ===

// === case: leading_line_comment_group_header_followed_by_member_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentGroupHeaderFollowedByMemberIsKeptSliceViolation {
	// Constants
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_starting_with_region_word_prefix_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentStartingWithRegionWordPrefixKeepsCommentSliceViolation {
	// regional settings
}
// === end ===

// === case: leading_line_comment_with_comment_line_following_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentWithCommentLineFollowingIsKeptSliceViolation {
	// about X
	// about Y
	private static final int Y = 5;
}
// === end ===

// === case: leading_multi_line_block_comment_endregion_directive_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingMultiLineBlockCommentEndregionDirectiveAboveIsKeptSliceViolation {
	/*
	 * endregion
	 */
}
// === end ===

// === case: leading_multi_line_javadoc_then_line_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingMultiLineJavadocThenLineCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_multi_line_javadoc_with_region_word_and_member_following_deletes_javadoc ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingMultiLineJavadocWithRegionWordAndMemberFollowingDeletesJavadocSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_noinspection_comment_above_deletes_comment_with_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveDeletesCommentWithFieldSliceViolation {
}
// === end ===

// === case: leading_noinspection_comment_above_with_blank_following_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveWithBlankFollowingDeletesCommentSliceViolation {

	private static final int Y = 5;
}
// === end ===

// === case: leading_noinspection_comment_above_with_member_following_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveWithMemberFollowingDeletesCommentSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_non_flagged_alias_before_alias_on_same_line ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingNonFlaggedAliasBeforeAliasOnSameLineSliceViolation {
	private final int y = Bar.Y;
}
// === end ===

// === case: leading_private_field_before_package_private_alias_on_same_line_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingPrivateFieldBeforePackagePrivateAliasOnSameLineReturnsVisibilitySkipSliceViolation {
	private int z; static final int X = Foo.X;
}
// === end ===

// === case: leading_region_comment_above_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingRegionCommentAboveIsKeptSliceViolation {
	// region Aliases
}
// === end ===

// === case: leading_star_with_equals_does_not_trigger_skip ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStarWithEqualsDoesNotTriggerSkipSliceViolation {
	int a = 1
		* /* assigned */ "y=".length();
}
// === end ===

// === case: leading_star_with_semicolon_does_not_trigger_skip ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStarWithSemicolonDoesNotTriggerSkipSliceViolation {
	int z = 1
		* 2;
}
// === end ===

// === case: leading_statement_with_escaped_quote_in_char_literal_is_spliced ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStatementWithEscapedQuoteInCharLiteralIsSplicedSliceViolation {
	char Q = '\'';
}
// === end ===

// === case: leading_statement_with_escaped_quote_in_string_literal_is_spliced ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStatementWithEscapedQuoteInStringLiteralIsSplicedSliceViolation {
	String A = "a\";b";
}
// === end ===

// === case: leading_statement_with_semicolon_in_char_literal_is_spliced ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStatementWithSemicolonInCharLiteralIsSplicedSliceViolation {
	char SEMI = ';';
}
// === end ===

// === case: leading_statement_with_semicolon_in_string_literal_is_spliced ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingStatementWithSemicolonInStringLiteralIsSplicedSliceViolation {
	String A = "a;b;c";
}
// === end ===

// === case: leading_two_javadocs_above_with_member_following_deletes_last_javadoc_only ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingTwoJavadocsAboveWithMemberFollowingDeletesLastJavadocOnlySliceViolation {
	/** Constants. */
	// grouped below
	private static final int Y = 5;
}
// === end ===

// === case: leading_uninitialized_field_before_alias_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingUninitializedFieldBeforeAliasOnSameLineSliceViolation {
	int z;
}
// === end ===