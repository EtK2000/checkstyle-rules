package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: leading_annotation_above_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingAnnotationAboveDeletesAnnotationSliceViolation {
	@Deprecated
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_block_comment_above_field_is_kept_when_field_goes ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentAboveFieldIsKeptWhenFieldGoesSliceViolation {
	int y;
	/*
	 * Documents X.
	 */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_block_comment_above_with_member_after_blank_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentAboveWithMemberAfterBlankKeepsCommentSliceViolation {
	/* about X */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	private static final int Y = 5;
}
// === end ===

// === case: leading_block_comment_before_decl_on_same_line_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentBeforeDeclOnSameLineDeletesCommentSliceViolation {
	/* note */ private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_block_comment_checkstyle_off_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentCheckstyleOffAboveIsKeptSliceViolation {
	/* CHECKSTYLE:OFF */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_block_comment_ending_with_noinspection_word_with_member_following_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentEndingWithNoinspectionWordWithMemberFollowingIsKeptSliceViolation {
	/* see Foo, and
	noinspection is not needed */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_block_comment_region_directive_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingBlockCommentRegionDirectiveAboveIsKeptSliceViolation {
	/* region Aliases */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_checkstyle_off_above_javadoc_keeps_directive_deletes_javadoc ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCheckstyleOffAboveJavadocKeepsDirectiveDeletesJavadocSliceViolation {
	// CHECKSTYLE:OFF
	/** Documents X. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_checkstyle_off_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCheckstyleOffCommentAboveIsKeptSliceViolation {
	// CHECKSTYLE:OFF
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_code_and_wrapped_annotation_closing_on_decl_line_splits_twice ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCodeAndWrappedAnnotationClosingOnDeclLineSplitsTwiceSliceViolation {
	int z; @SuppressWarnings(
			"unused") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_code_before_annotation_above_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCodeBeforeAnnotationAboveDeclOnSameLineSliceViolation {
	int z; @SuppressWarnings("u")
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_code_starting_with_block_comment_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCodeStartingWithBlockCommentBeforeDeclOnSameLineSliceViolation {
	/* note */ int z; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_comment_run_containing_region_directive_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCommentRunContainingRegionDirectiveIsKeptSliceViolation {
	// region Aliases
	// the X alias
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_comment_run_with_checkstyle_off_on_later_line_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingCommentRunWithCheckstyleOffOnLaterLineIsKeptSliceViolation {
	// the X alias
	// CHECKSTYLE:OFF
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_editor_fold_close_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingEditorFoldCloseCommentAboveIsKeptSliceViolation {
	// </editor-fold>
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_editor_fold_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingEditorFoldCommentAboveIsKeptSliceViolation {
	// <editor-fold desc="Aliases">
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_empty_block_comment_above_with_member_following_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingEmptyBlockCommentAboveWithMemberFollowingIsKeptSliceViolation {
	/**/
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_endregion_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingEndregionCommentAboveIsKeptSliceViolation {
	// endregion
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_flagged_alias_before_alias_on_same_line_both_deleted ===
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingFlaggedAliasBeforeAliasOnSameLineBothDeletedSliceViolation {
	private static final int Y = Bar.Y; private static final int X = Foo.X; // violation: Replace 'Y' alias of 'Bar.Y' with a static import. // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_formatter_off_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingFormatterOffCommentAboveIsKeptSliceViolation {
	// @formatter:off
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_hash_endregion_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingHashEndregionCommentAboveIsKeptSliceViolation {
	//#endregion
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_hash_region_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingHashRegionCommentAboveIsKeptSliceViolation {
	//#region Aliases
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_javadoc_above_deletes_comment_with_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocAboveDeletesCommentWithFieldSliceViolation {
	/** Important note. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_javadoc_above_with_member_following_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocAboveWithMemberFollowingDeletesCommentSliceViolation {
	/** Documents X. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_continuation_above_deletes_comment_with_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocContinuationAboveDeletesCommentWithFieldSliceViolation {
	/**
	 * doc.
	 */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_javadoc_then_block_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocThenBlockCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	/** Max retries. */
	/* see Foo */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_then_checkstyle_off_above_keeps_whole_run ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocThenCheckstyleOffAboveKeepsWholeRunSliceViolation {
	/** Max retries. */
	// CHECKSTYLE:OFF
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_javadoc_then_line_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocThenLineCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	/** Max retries. */
	// see Foo
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_javadoc_then_noinspection_above_with_member_following_deletes_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingJavadocThenNoinspectionAboveWithMemberFollowingDeletesBothSliceViolation {
	/** Max retries. */
	//noinspection unused
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_field_is_kept_when_field_goes ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentAboveFieldIsKeptWhenFieldGoesSliceViolation {
	// explains why
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_above_javadoc_with_closing_brace_following_keeps_line_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentAboveJavadocWithClosingBraceFollowingKeepsLineCommentSliceViolation {
	// Constants
	/** Documents X. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_above_javadoc_with_member_following_keeps_line_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentAboveJavadocWithMemberFollowingKeepsLineCommentSliceViolation {
	// Constants
	/** Documents X. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_noinspection_with_member_following_keeps_line_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentAboveNoinspectionWithMemberFollowingKeepsLineCommentSliceViolation {
	// Constants
	//noinspection unused
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_above_with_blank_line_above_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentAboveWithBlankLineAboveKeepsCommentSliceViolation {
	int y;

	// about X
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_below_code_line_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeLineKeepsCommentSliceViolation {
	private int count;
	// about X
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_below_code_with_trailing_block_comment_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeWithTrailingBlockCommentKeepsCommentSliceViolation {
	private int count; /* cached */
	// about X
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_continuing_trailing_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentContinuingTrailingCommentAboveIsKeptSliceViolation {
	private int count; // cached size, recomputed
	// lazily on the first add
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_group_header_followed_by_member_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentGroupHeaderFollowedByMemberIsKeptSliceViolation {
	// Constants
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_line_comment_starting_with_region_word_prefix_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentStartingWithRegionWordPrefixKeepsCommentSliceViolation {
	// regional settings
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_line_comment_with_comment_line_following_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingLineCommentWithCommentLineFollowingIsKeptSliceViolation {
	// about X
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	// about Y
	private static final int Y = 5;
}
// === end ===

// === case: leading_multi_line_block_comment_endregion_directive_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingMultiLineBlockCommentEndregionDirectiveAboveIsKeptSliceViolation {
	/*
	 * endregion
	 */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_multi_line_javadoc_then_line_comment_above_with_member_following_deletes_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingMultiLineJavadocThenLineCommentAboveWithMemberFollowingDeletesBothSliceViolation {
	/**
	 * Max retries.
	 */
	// see Foo
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_multi_line_javadoc_with_region_word_and_member_following_deletes_javadoc ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingMultiLineJavadocWithRegionWordAndMemberFollowingDeletesJavadocSliceViolation {
	/**
	 * region of the retry limits
	 */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_noinspection_comment_above_deletes_comment_with_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveDeletesCommentWithFieldSliceViolation {
	//noinspection unused
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_noinspection_comment_above_with_blank_following_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveWithBlankFollowingDeletesCommentSliceViolation {
	//noinspection unused
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	private static final int Y = 5;
}
// === end ===

// === case: leading_noinspection_comment_above_with_member_following_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveWithMemberFollowingDeletesCommentSliceViolation {
	//noinspection unused
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_non_flagged_alias_before_alias_on_same_line ===
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingNonFlaggedAliasBeforeAliasOnSameLineSliceViolation {
	private final int y = Bar.Y; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_private_field_before_package_private_alias_on_same_line_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingPrivateFieldBeforePackagePrivateAliasOnSameLineReturnsVisibilitySkipSliceViolation {
	private int z; static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_region_comment_above_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingRegionCommentAboveIsKeptSliceViolation {
	// region Aliases
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_star_with_equals_does_not_trigger_skip ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStarWithEqualsDoesNotTriggerSkipSliceViolation {
	int a = 1
		* /* assigned */ "y=".length();
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_star_with_semicolon_does_not_trigger_skip ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStarWithSemicolonDoesNotTriggerSkipSliceViolation {
	int z = 1
		* 2;
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_statement_with_escaped_quote_in_char_literal_is_spliced ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStatementWithEscapedQuoteInCharLiteralIsSplicedSliceViolation {
	char Q = '\''; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_statement_with_escaped_quote_in_string_literal_is_spliced ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStatementWithEscapedQuoteInStringLiteralIsSplicedSliceViolation {
	String A = "a\";b"; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_statement_with_semicolon_in_char_literal_is_spliced ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStatementWithSemicolonInCharLiteralIsSplicedSliceViolation {
	char SEMI = ';'; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_statement_with_semicolon_in_string_literal_is_spliced ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingStatementWithSemicolonInStringLiteralIsSplicedSliceViolation {
	String A = "a;b;c"; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: leading_two_javadocs_above_with_member_following_deletes_last_javadoc_only ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingTwoJavadocsAboveWithMemberFollowingDeletesLastJavadocOnlySliceViolation {
	/** Constants. */
	// grouped below
	/** Max retries. */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: leading_uninitialized_field_before_alias_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingUninitializedFieldBeforeAliasOnSameLineSliceViolation {
	int z; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===