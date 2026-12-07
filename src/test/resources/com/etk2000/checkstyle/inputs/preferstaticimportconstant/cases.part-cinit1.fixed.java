package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: cinit_alias_with_qualified_use_beside_same_named_parameter_keeps_qualified_use ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantCinitAliasWithQualifiedUseBesideSameNamedParameterKeepsQualifiedUseSliceViolation {
	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: cinit_assignment_after_block_comment_closing_on_its_line_removes_block_keeps_comment ===
class InputPreferStaticImportConstantCinitAssignmentAfterBlockCommentClosingOnItsLineRemovesBlockKeepsCommentSliceViolation {
	/* alias for
	   the shared constant */
}
// === end ===

// === case: cinit_assignment_sharing_line_with_trailing_statement_keeps_statement ===
class InputPreferStaticImportConstantCinitAssignmentSharingLineWithTrailingStatementKeepsStatementSliceViolation {
	static {
		final var y = 0;
	}
}
// === end ===

// === case: cinit_assignment_with_leading_assignment_statement_on_same_line_keeps_statement ===
class InputPreferStaticImportConstantCinitAssignmentWithLeadingAssignmentStatementOnSameLineKeepsStatementSliceViolation {
	static {
		final var y = 0;
	}
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_closer_line_keeps_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticCloserLineKeepsBlockSliceViolation {
	static {
	/* close note */ }
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_opener_line_keeps_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticOpenerLineKeepsBlockSliceViolation {
	static { // open note
	}
}
// === end ===

// === case: cinit_blank_final_with_decl_after_static_block_on_same_line_removes_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithDeclAfterStaticBlockOnSameLineRemovesBlockSliceViolation {
	private static final int Y = 0;
}
// === end ===

// === case: cinit_blank_final_with_decl_before_static_block_on_same_opener_line_removes_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithDeclBeforeStaticBlockOnSameOpenerLineRemovesBlockSliceViolation {
	private int Z = 7;
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_in_static_block_removes_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentInStaticBlockRemovesBlockSliceViolation {
	// alias of Foo.X
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_on_cinit_line_removes_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentOnCinitLineRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_in_static_block_keeps_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentInStaticBlockKeepsBlockSliceViolation {
	static {
		// trailing note
	}
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_on_cinit_line_removes_block ===
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentOnCinitLineRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_fqn_lhs_with_leading_non_assign_statement_is_auto_fixed ===
// package: x
class InputPreferStaticImportConstantCinitFqnLhsWithLeadingNonAssignStatementIsAutoFixedSliceViolation {
	static {
		System.out.println();
	}
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_next_member_keeps_comment ===
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeNextMemberKeepsCommentSliceViolation {
	private static final int Y = 5;

	// about X
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_removed_static_block_keeps_comment ===
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeRemovedStaticBlockKeepsCommentSliceViolation {
	private static final int Y = 5;

	// about X
}
// === end ===

// === case: cinit_line_comment_above_with_member_after_static_block_is_kept ===
class InputPreferStaticImportConstantCinitLineCommentAboveWithMemberAfterStaticBlockIsKeptSliceViolation {
	private static final int Y = 5;

	// about X
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_blank_after_keeps_both ===
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithBlankAfterKeepsBothSliceViolation {
	private static final int Y = 5;

	// about X
	// Resolved at class-init time.
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_member_following_keeps_both ===
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithMemberFollowingKeepsBothSliceViolation {
	private static final int Y = 5;

	// about X
	// Resolved at class-init time.
}
// === end ===

// === case: cinit_multi_declarator_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int LIMIT, MAX;

	static {
		MAX = Foo.LIMIT;
		LIMIT = 5;
	}

	int use() {
		return MAX + LIMIT;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_comment_before_lhs_in_kept_block_deletes_comment ===
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineCommentBeforeLhsInKeptBlockDeletesCommentSliceViolation {
	private static final int Y;
	static { Y = 2; }
}
// === end ===

// === case: cinit_multi_declarator_same_line_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int LIMIT, MAX;
	static {
		MAX = Foo.LIMIT;
		LIMIT = 5;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_first_name_keeps_static_block ===
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnFirstNameKeepsStaticBlockSliceViolation {
	private static final int Y;
	static {  Y = 2; }
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_later_name_keeps_static_block ===
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnLaterNameKeepsStaticBlockSliceViolation {
	private static final int X;
	static {  X = 1; }
}
// === end ===