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

// === case: cinit_anonymous_class_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: java.util.Objects
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAnonymousClassCloserBeforeDeclOnSameLineSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	});
}
// === end ===

// === case: cinit_assignment_after_block_comment_closing_on_its_line_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAssignmentAfterBlockCommentClosingOnItsLineKeepsCommentSliceViolation {
	static {
		/* alias for
		   the shared constant */
		init();
	}
}
// === end ===

// === case: cinit_assignment_after_block_comment_closing_on_its_line_removes_block_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAssignmentAfterBlockCommentClosingOnItsLineRemovesBlockKeepsCommentSliceViolation {

	/* alias for
	   the shared constant */
}
// === end ===

// === case: cinit_assignment_block_comment_opened_after_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentBlockCommentOpenedAfterSemiReturnsCinitSkipSliceViolation {
	private static final int X;
	static {
		X = Foo.X; /* note
			more */
	}
}
// === end ===

// === case: cinit_assignment_closing_static_block_after_other_statements_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentClosingStaticBlockAfterOtherStatementsReturnsCinitSkipSliceViolation {
	private static final int X;

	static {
		a();
		X = Foo.X; }
}
// === end ===

// === case: cinit_assignment_sharing_line_with_trailing_statement_keeps_statement ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAssignmentSharingLineWithTrailingStatementKeepsStatementSliceViolation {

	static {
		int y = 0;
	}
}
// === end ===

// === case: cinit_assignment_spanning_multiple_lines_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentSpanningMultipleLinesReturnsCinitSkipSliceViolation {
	private static final int X;

	static {
		X =
				Foo.X;
	}
}
// === end ===

// === case: cinit_assignment_with_closed_trailing_block_comment_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAssignmentWithClosedTrailingBlockCommentRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_assignment_with_leading_assignment_statement_on_same_line_keeps_statement ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitAssignmentWithLeadingAssignmentStatementOnSameLineKeepsStatementSliceViolation {

	static {
		int y = 0;
	}
}
// === end ===

// === case: cinit_blank_final_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_blank_final_with_block_comment_closing_on_decl_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithBlockCommentClosingOnDeclLineReturnsSkipSliceViolation {
	/* opens
	*/ private static final int X;

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_closer_line_keeps_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticCloserLineKeepsBlockSliceViolation {

	static {
	/* close note */ }
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_opener_line_keeps_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticOpenerLineKeepsBlockSliceViolation {

	static { // open note
	}
}
// === end ===

// === case: cinit_blank_final_with_decl_after_static_block_on_same_line_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithDeclAfterStaticBlockOnSameLineRemovesBlockSliceViolation {

	private static final int Y = 0;
}
// === end ===

// === case: cinit_blank_final_with_decl_before_static_block_on_same_opener_line_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithDeclBeforeStaticBlockOnSameOpenerLineRemovesBlockSliceViolation {

	private int Z = 7;
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_in_static_block_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentInStaticBlockRemovesBlockSliceViolation {

	// alias of Foo.X
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_on_cinit_line_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentOnCinitLineRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_blank_final_with_line_comment_above_assignment_and_statement_following_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithLineCommentAboveAssignmentAndStatementFollowingKeepsCommentSliceViolation {
	private static int y;
	static {
		// group
		y = 2;
	}
}
// === end ===

// === case: cinit_blank_final_with_qualified_assignment_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithQualifiedAssignmentIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_blank_final_with_stray_semicolons_in_static_block_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithStraySemicolonsInStaticBlockIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_in_static_block_keeps_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentInStaticBlockKeepsBlockSliceViolation {

	static {
		// trailing note
	}
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_on_cinit_line_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentOnCinitLineRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_block_comment_before_static_on_its_line_deletes_comment_with_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitBlockCommentBeforeStaticOnItsLineDeletesCommentWithBlockSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: cinit_block_comment_straddling_into_annotation_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlockCommentStraddlingIntoAnnotationReturnsCinitSkipSliceViolation {
	/* note
	*/ @Deprecated
	private static final int X;
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_checkstyle_off_above_assignment_keeps_directive_and_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitCheckstyleOffAboveAssignmentKeepsDirectiveAndBlockSliceViolation {
	static {
		// CHECKSTYLE:OFF
	}
}
// === end ===

// === case: cinit_class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	static class A {
	}
}
// === end ===

// === case: cinit_default_package_bare_lhs_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitDefaultPackageBareLhsIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_field_block_comment_opened_after_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitFieldBlockCommentOpenedAfterSemiReturnsCinitSkipSliceViolation {
	private static final int X; /* kept for binary compat,
		see JDK-123 */
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_find_field_def_disambiguates_by_column_on_same_line_nested_classes ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitFindFieldDefDisambiguatesByColumnOnSameLineNestedClassesSliceViolation { static class A {   } static class B { private static final int X = 5; } }
// === end ===

// === case: cinit_fqn_lhs_assignment_is_auto_fixed ===
// package: x
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitFqnLhsAssignmentIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_fqn_lhs_with_leading_non_assign_statement_is_auto_fixed ===
// package: x
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitFqnLhsWithLeadingNonAssignStatementIsAutoFixedSliceViolation {

	static {
		System.out.println();
	}
}
// === end ===

// === case: cinit_inside_enum_body_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitInsideEnumBodyIsAutoFixedSliceViolation {
	enum E {
		A
	}
}
// === end ===

// === case: cinit_inside_record_body_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitInsideRecordBodyIsAutoFixedSliceViolation {
	record R(int x) {}
}
// === end ===

// === case: cinit_inside_record_body_with_comment_heading_static_block_keeps_comment_in_body ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitInsideRecordBodyWithCommentHeadingStaticBlockKeepsCommentInBodySliceViolation {
	record R(int x) {
		// keep in sync with Foo
	}
}
// === end ===

// === case: cinit_inside_record_body_with_directive_between_field_and_static_block_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitInsideRecordBodyWithDirectiveBetweenFieldAndStaticBlockKeepsCommentSliceViolation {
	record R(int x) {
		// @formatter:off
	}
}
// === end ===

// === case: cinit_java_lang_implicit_import_is_auto_fixed ===
// imports: static java.lang.Math.PI
class InputPreferStaticImportConstantCinitJavaLangImplicitImportIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_javadoc_above_field_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitJavadocAboveFieldDeletesCommentSliceViolation {
}
// === end ===

// === case: cinit_javadoc_above_removed_static_block_with_decl_after_on_same_line_deletes_javadoc ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitJavadocAboveRemovedStaticBlockWithDeclAfterOnSameLineDeletesJavadocSliceViolation {
	private static final int Y = 0;
}
// === end ===

// === case: cinit_javadoc_above_removed_static_block_with_member_following_deletes_javadoc ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitJavadocAboveRemovedStaticBlockWithMemberFollowingDeletesJavadocSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: cinit_leading_final_field_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLeadingFinalFieldBeforeDeclOnSameLineSliceViolation {
	final int z = 1;
}
// === end ===

// === case: cinit_line_comment_above_removed_static_block_above_field_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveRemovedStaticBlockAboveFieldKeepsCommentSliceViolation {
	// Resolved at class-init time.
}
// === end ===

// === case: cinit_line_comment_above_removed_static_block_above_field_with_directive_between_keeps_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveRemovedStaticBlockAboveFieldWithDirectiveBetweenKeepsBothSliceViolation {
	// Resolved at class-init time.
	// @formatter:off
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_next_member_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeNextMemberKeepsCommentSliceViolation {
	// about X

	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_removed_static_block_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeRemovedStaticBlockKeepsCommentSliceViolation {
	// about X
	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comment_above_with_decl_after_adjacent_static_block_on_same_line_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithDeclAfterAdjacentStaticBlockOnSameLineKeepsCommentSliceViolation {
	// about X
	private static final int Y = 0;
}
// === end ===

// === case: cinit_line_comment_above_with_kept_static_block_below_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithKeptStaticBlockBelowKeepsCommentSliceViolation {
	// about X
	static {
		System.out.println();
	}
}
// === end ===

// === case: cinit_line_comment_above_with_member_after_static_block_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithMemberAfterStaticBlockIsKeptSliceViolation {
	// about X
	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_blank_after_keeps_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithBlankAfterKeepsBothSliceViolation {
	// about X
	// Resolved at class-init time.

	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_member_following_keeps_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithMemberFollowingKeepsBothSliceViolation {
	// about X
	// Resolved at class-init time.
	private static final int Y = 5;
}
// === end ===

// === case: cinit_multi_declarator_alias_qualified_use_shadowed_by_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasQualifiedUseShadowedByLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int MAX, OTHER;

	static {
		MAX = Foo.MAX;
		OTHER = 2;
	}

	IntUnaryOperator clamp() {
		return MAX -> Math.min(MAX, Foo.MAX) + OTHER;
	}
}
// === end ===

// === case: cinit_multi_declarator_alias_qualified_use_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasQualifiedUseShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int MAX, OTHER;

	static {
		MAX = Foo.MAX;
		OTHER = 2;
	}

	int clamp(int value) {
		final var MAX = value * OTHER;
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: cinit_multi_declarator_alias_qualified_use_shadowed_by_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasQualifiedUseShadowedByParameterReturnsShadowSkipSliceViolation {
	private static final int MAX, OTHER;

	static {
		MAX = Foo.MAX;
		OTHER = 2;
	}

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX) + OTHER;
	}
}
// === end ===

// === case: cinit_multi_declarator_alias_qualified_use_shadowed_by_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasQualifiedUseShadowedByPatternVariableReturnsShadowSkipSliceViolation {
	private static final int MAX, OTHER;

	static {
		MAX = Foo.MAX;
		OTHER = 2;
	}

	int clamp(Object value) {
		if (value instanceof Integer MAX)
			return Math.min(MAX, Foo.MAX);
		return OTHER;
	}
}
// === end ===

// === case: cinit_multi_declarator_alias_without_qualified_use_beside_same_named_parameter_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasWithoutQualifiedUseBesideSameNamedParameterIsAutoFixedSliceViolation {
	private static final int OTHER;

	static {
		OTHER = 2;
	}

	int clamp(int MAX) {
		return MAX + OTHER;
	}
}
// === end ===

// === case: cinit_multi_declarator_block_comment_ending_in_brace_keeps_its_blank_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorBlockCommentEndingInBraceKeepsItsBlankLineSliceViolation {
	private static final int A, Y; /* see {

	*/

	static {
		A = 2;
		Y = 1;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_before_last_name_is_carried ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeLastNameIsCarriedSliceViolation {
	// c
	private static final int X;

	static {
		X = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_before_semi_on_last_name_is_carried ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeSemiOnLastNameIsCarriedSliceViolation {
	// c
	private static final int X;

	static {
		X = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_in_kept_part_stays ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentInKeptPartStaysSliceViolation {
	private static final int /* k */ X;

	static {
		X = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_directive_comment_in_removed_span_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorDirectiveCommentInRemovedSpanSkippedSliceViolation {
	private static final int X, /* NOSONAR */ Y;

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_line_comment_above_removed_static_block_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorLineCommentAboveRemovedStaticBlockKeepsCommentSliceViolation {
	private static final int Y;

	// Sets X.

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX, LIMIT;

	static {
		MAX = Foo.LIMIT;
		LIMIT = 5;
	}

	int use() {
		return MAX + LIMIT;
	}
}
// === end ===

// === case: cinit_multi_declarator_renamed_rewrites_usages ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedRewritesUsagesSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_renamed_with_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedWithMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}

	IntSupplier use() {
		return Other::RENAMED;
	}

	int value() {
		return X + Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_comment_before_lhs_in_kept_block_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineCommentBeforeLhsInKeptBlockDeletesCommentSliceViolation {
	private static final int Y; static { Y = 2; }
}
// === end ===

// === case: cinit_multi_declarator_same_line_only_assignment_removes_static_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineOnlyAssignmentRemovesStaticBlockSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX, LIMIT; static { MAX = Foo.LIMIT; LIMIT = 5; }
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_first_name_keeps_static_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnFirstNameKeepsStaticBlockSliceViolation {
	private static final int Y; static {  Y = 2; }
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_later_name_keeps_static_block ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnLaterNameKeepsStaticBlockSliceViolation {
	private static final int X; static {  X = 1; }
}
// === end ===

// === case: cinit_multi_declarator_static_block_above_declaration_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorStaticBlockAboveDeclarationRemovesBlockSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}
}
// === end ===