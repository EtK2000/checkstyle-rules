package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: alias_qualified_use_shadowed_by_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX;

	IntUnaryOperator clamp() {
		return MAX -> Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX;

	int clamp(int value) {
		final var MAX = value * 2;
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByParameterReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX;

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByPatternVariableReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX;

	int clamp(Object value) {
		if (value instanceof Integer MAX)
			return Math.min(MAX, Foo.MAX);
		return 0;
	}
}
// === end ===

// === case: alias_without_qualified_use_beside_same_named_parameter_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantAliasWithoutQualifiedUseBesideSameNamedParameterIsAutoFixedSliceViolation {

	int clamp(int MAX) {
		return MAX;
	}
}
// === end ===

// === case: annotated_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ANNOTATED_ALIAS
class InputPreferStaticImportConstantAnnotatedAliasSliceViolation {
}
// === end ===

// === case: annotation_arg_containing_equals_before_real_equals_honors_private ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnnotationArgContainingEqualsBeforeRealEqualsHonorsPrivateSliceViolation {
}
// === end ===

// === case: annotation_arg_containing_private_string_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationArgContainingPrivateStringDoesNotMisidentifyVisibilitySliceViolation {
	@SuppressWarnings("private-key") static final int X = Foo.X;
}
// === end ===

// === case: annotation_arg_unbalanced_paren_inside_string_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationArgUnbalancedParenInsideStringDoesNotMisidentifyVisibilitySliceViolation {
	@Description("foo) private bar(") static final int X = Foo.X;
}
// === end ===

// === case: annotation_string_with_semicolon_and_paren_on_decl_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnnotationStringWithSemicolonAndParenOnDeclLineIsAutoFixedSliceViolation {
}
// === end ===

// === case: anonymous_class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnonymousClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	Object o = new Object() {
		int y;
	};
}
// === end ===

// === case: anonymous_class_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: java.util.Objects
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnonymousClassCloserBeforeDeclOnSameLineSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	});
}
// === end ===

// === case: anonymous_class_closer_before_decl_with_wrapped_initializer ===
// imports: foo.Foo
// imports: java.util.Objects
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnonymousClassCloserBeforeDeclWithWrappedInitializerSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	});
}
// === end ===

// === case: anonymous_class_field_initializer_closer_before_decl ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAnonymousClassFieldInitializerCloserBeforeDeclSliceViolation {
	private static final Object O = new Object() {
	};
}
// === end ===

// === case: array_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ARRAY_ALIAS
class InputPreferStaticImportConstantArrayAliasSliceViolation {
}
// === end ===

// === case: block_comment_straddling_into_multi_var_annotation_returns_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoMultiVarAnnotationReturnsSkipSliceViolation {
	/* note
	*/ @Deprecated
	private static final int A = 0, B = Foo.B;
}
// === end ===

// === case: block_comment_straddling_into_multi_var_decl_returns_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoMultiVarDeclSliceViolation {
	/* note
	*/ private static final int A = 0, B = Foo.B;
}
// === end ===

// === case: block_comment_straddling_into_separated_annotation_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoSeparatedAnnotationSliceViolation {
	/* note
	*/ @Deprecated

	private static final int X = Foo.X;
}
// === end ===

// === case: c_style_array_suffix_field_name_parses ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCStyleArraySuffixFieldNameParsesSliceViolation {
}
// === end ===

// === case: c_style_array_suffix_with_whitespace_parses ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCStyleArraySuffixWithWhitespaceParsesSliceViolation {
}
// === end ===

// === case: canonical_alias_blank_above_only_deletes_line_only ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X1
class InputPreferStaticImportConstantCanonicalAliasBlankAboveOnlyDeletesLineOnlySliceViolation {
	private static final int A_BEFORE = 1;

	private static final int Z_AFTER = 2;
}
// === end ===

// === case: canonical_alias_no_blanks_deletes_line_only ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X2
class InputPreferStaticImportConstantCanonicalAliasNoBlanksDeletesLineOnlySliceViolation {
	private static final int A_BEFORE = 1;
	private static final int Z_AFTER = 2;
}
// === end ===

// === case: canonical_alias_with_surrounding_blanks_collapses_pair ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X3
class InputPreferStaticImportConstantCanonicalAliasWithSurroundingBlanksCollapsesPairSliceViolation {
	private static final int A_BEFORE = 1;

	private static final int Z_AFTER = 2;
}
// === end ===

// === case: char_literal_in_method_body_is_preserved_during_rewrite ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCharLiteralInMethodBodyIsPreservedDuringRewriteSliceViolation {

	int use() {
		char q = '\''; return X;
	}
}
// === end ===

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

// === case: cinit_assignment_sharing_line_with_trailing_statement_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentSharingLineWithTrailingStatementReturnsCinitSkipSliceViolation {
	private static final int X;

	static {
		X = Foo.X; int y = 0;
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

// === case: cinit_assignment_with_leading_assignment_statement_on_same_line_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentWithLeadingAssignmentStatementOnSameLineReturnsCinitSkipSliceViolation {
	private static final int X;

	static {
		int y = 0; X = Foo.X;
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

// === case: cinit_inside_record_body_with_comment_heading_static_block_collapses_to_empty_body ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitInsideRecordBodyWithCommentHeadingStaticBlockCollapsesToEmptyBodySliceViolation {
	record R(int x) {}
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

// === case: cinit_line_comment_above_removed_static_block_above_field_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveRemovedStaticBlockAboveFieldDeletesCommentSliceViolation {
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

// === case: cinit_line_comment_above_with_blank_before_next_member_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeNextMemberDeletesCommentSliceViolation {

	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_removed_static_block_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeRemovedStaticBlockDeletesCommentSliceViolation {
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

// === case: cinit_line_comments_above_field_and_removed_static_block_with_blank_after_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithBlankAfterDeletesBothSliceViolation {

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

// === case: cinit_multi_declarator_comment_before_last_name_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeLastNameReturnsMultiVarSkipSliceViolation {
	private static final int X, /* c */ Y;

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_before_semi_on_last_name_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeSemiOnLastNameReturnsMultiVarSkipSliceViolation {
	private static final int X, Y /* c */;

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_line_comment_above_removed_static_block_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorLineCommentAboveRemovedStaticBlockDeletesCommentSliceViolation {
	private static final int Y;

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

// === case: cinit_multi_declarator_violation_on_first_name_rebuilds_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorViolationOnFirstNameRebuildsDeclarationSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_violation_on_later_name_rebuilds_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorViolationOnLaterNameRebuildsDeclarationSliceViolation {
	private static final int X;

	static {
		X = 1;
	}
}
// === end ===

// === case: cinit_multi_declarator_violation_on_middle_name_rebuilds_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorViolationOnMiddleNameRebuildsDeclarationSliceViolation {
	private static final int X, Z;

	static {
		X = 1;
		Z = 3;
	}
}
// === end ===

// === case: cinit_multi_declarator_with_comment_in_removed_span_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorWithCommentInRemovedSpanReturnsMultiVarSkipSliceViolation {
	private static final int X /* first */, Y;

	static {
		X = Foo.X;
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_wrapped_first_name_rebuilds_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorWrappedFirstNameRebuildsDeclarationSliceViolation {
	private static final int Y;

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_wrapped_later_name_removes_static_block ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantCinitMultiDeclaratorWrappedLaterNameRemovesStaticBlockSliceViolation {
	private static final int A = 1;
}
// === end ===

// === case: cinit_multi_declarator_wrapped_later_name_with_same_line_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorWrappedLaterNameWithSameLineStaticBlockReturnsCinitSkipSliceViolation {
	private static final int A = 1,
			Y; static { Y = Foo.Y; }
}
// === end ===

// === case: cinit_multi_declarator_wrapped_renamed_onto_earlier_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorWrappedRenamedOntoEarlierSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int LIMIT,
			MAX;

	static {
		LIMIT = 5;
		MAX = Foo.LIMIT;
	}
}
// === end ===

// === case: cinit_multi_line_annotated_blank_final_with_equals_in_annotation_arg_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedBlankFinalWithEqualsInAnnotationArgIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_block_comment_before_annotation_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithBlockCommentBeforeAnnotationIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_content_before_annotation_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithContentBeforeAnnotationIsAutoFixedSliceViolation {
	int z;
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_intermediate_blank_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithIntermediateBlankLineIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_intermediate_comment_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithIntermediateCommentLineIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_trailing_block_comment_after_field_semi_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithTrailingBlockCommentAfterFieldSemiIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_trailing_statement_after_field_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithTrailingStatementAfterFieldSemiReturnsCinitSkipSliceViolation {
	@SuppressWarnings("u")
	private static final int X; private int Y;

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_zero_indent_annotation_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithZeroIndentAnnotationIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multi_line_blank_final_with_trailing_line_comment_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiLineBlankFinalWithTrailingLineCommentIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_multiple_wildcards_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.*
// imports: bar.*
class InputPreferStaticImportConstantCinitMultipleWildcardsReturnsSkipSliceViolation {
	private static final int X;
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_non_private_blank_final_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantCinitNonPrivateBlankFinalReturnsVisibilitySkipSliceViolation {
	public static final int X;

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_private_modifier_on_own_line_above_decl_deletes_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitPrivateModifierOnOwnLineAboveDeclDeletesDeclarationSliceViolation {
}
// === end ===

// === case: cinit_qualified_lhs_with_internal_whitespace_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitQualifiedLhsWithInternalWhitespaceIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_renamed_alias_member_used_bare_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'PI'
// imports: foo.Foo
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantCinitRenamedAliasMemberUsedBareReturnsRenameTargetSkipSliceViolation {
	private static final double RENAMED;

	static {
		RENAMED = Foo.PI;
	}

	double area(double r) {
		return PI * r * r + RENAMED;
	}
}
// === end ===

// === case: cinit_renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {

	IntSupplier use() {
		return Other::RENAMED;
	}
}
// === end ===

// === case: cinit_renamed_alias_named_like_enum_switch_case_label_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Mode
class InputPreferStaticImportConstantCinitRenamedAliasNamedLikeEnumSwitchCaseLabelReturnsShadowSkipSliceViolation {
	private static final int LIMIT;

	static {
		LIMIT = Foo.MAX;
	}

	int use(Mode mode) {
		return switch (mode) {
			case LIMIT -> 1;
			default -> LIMIT;
		};
	}
}
// === end ===

// === case: cinit_renamed_alias_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitRenamedAliasShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int RENAMED;

	static {
		RENAMED = Foo.X;
	}

	int use() {
		int RENAMED = 5;
		return RENAMED;
	}
}
// === end ===

// === case: cinit_renamed_alias_shadowed_by_nested_class_field_between_decl_and_cinit_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a field with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitRenamedAliasShadowedByNestedClassFieldBetweenDeclAndCinitReturnsShadowSkipSliceViolation {
	private static final int RENAMED;
	static class Inner {
		private static final int RENAMED = 0;
	}

	static {
		RENAMED = Foo.X;
	}
}
// === end ===

// === case: cinit_renamed_alias_target_collides_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitRenamedAliasTargetCollidesReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED;

	static {
		RENAMED = Foo.X;
	}

	int X() {
		return 0;
	}
}
// === end ===

// === case: cinit_renamed_with_bare_local_usage_rewrites_to_constant ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithBareLocalUsageRewritesToConstantSliceViolation {


	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_renamed_with_javadoc_above_and_body_usage_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithJavadocAboveAndBodyUsageDeletesCommentSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_renamed_with_no_body_usage_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithNoBodyUsageIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_renamed_with_qualified_local_usage_rewrites_to_constant ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithQualifiedLocalUsageRewritesToConstantSliceViolation {


	int use() {
		return X + X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_after_class_header_trims_kept_header ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitAfterClassHeaderTrimsKeptHeaderSliceViolation {
	static class A {
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_after_leading_code_deletes_blank_remainder ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitAfterLeadingCodeDeletesBlankRemainderSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_after_record_header ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitAfterRecordHeaderSliceViolation {
	record R(int a) {
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_block_comment_opened_after_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitBlockCommentOpenedAfterStaticBlockReturnsCinitSkipSliceViolation {
	int y;
	private static final int X; static { X = Foo.X; } /* note
		more */
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitIsAutoFixedSliceViolation {   }
// === end ===

// === case: cinit_same_line_decl_and_cinit_no_whitespace_around_static_keyword_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitNoWhitespaceAroundStaticKeywordIsAutoFixedSliceViolation {  }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_alias_shadowed_by_local_in_kept_static_block_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedAliasShadowedByLocalInKeptStaticBlockReturnsShadowSkipSliceViolation {
	private static final int MAX; static { MAX = Foo.LIMIT; final var MAX = 2; use(MAX); }

	static void use(int value) {
		System.out.println(value);
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_alias_shadowed_by_local_later_on_line_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedAliasShadowedByLocalLaterOnLineReturnsShadowSkipSliceViolation { private static final int MAX; static { MAX = Foo.LIMIT; } int use() { final var MAX = 1; return MAX; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_onto_field_later_on_line_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedOntoFieldLaterOnLineReturnsRenameTargetSkipSliceViolation {
	private static final int MAX; static { MAX = Foo.LIMIT; } private static final int LIMIT = 5;

	int use() {
		return MAX;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_onto_local_in_kept_static_block_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedOntoLocalInKeptStaticBlockReturnsRenameTargetSkipSliceViolation {
	private static final int MAX; static { MAX = Foo.LIMIT; final var LIMIT = 2; use(MAX); }

	static void use(int value) {
		System.out.println(value);
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_target_collides_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedTargetCollidesReturnsRenameTargetSkipSliceViolation { private static final int RENAMED; static { RENAMED = Foo.X; } int X() { return 0; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_body_usage_after_leading_code_deletes_blank_remainder ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithBodyUsageAfterLeadingCodeDeletesBlankRemainderSliceViolation {
	int y;
	int f() {
		return X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_body_usage_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithBodyUsageIsAutoFixedSliceViolation {   int use() { return X; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_javadoc_above_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithJavadocAboveDeletesCommentSliceViolation {
	int y;
	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_method_reference_member_later_on_line_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithMethodReferenceMemberLaterOnLineIsNotRewrittenSliceViolation {   IntSupplier use() { return Other::RENAMED; } int value() { return X; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_method_reference_member_on_other_line_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithMethodReferenceMemberOnOtherLineIsNotRewrittenSliceViolation {

	IntSupplier use() {
		return Other::RENAMED;
	}

	int value() {
		return X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_no_body_usage_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithNoBodyUsageIsAutoFixedSliceViolation {   }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_substring_in_tail_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithSubstringInTailIsAutoFixedSliceViolation {   int RENAMEDISH() { return 1; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_usage_on_earlier_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithUsageOnEarlierLineIsAutoFixedSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_usage_on_other_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithUsageOnOtherLineIsAutoFixedSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_annotated_field_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithAnnotatedFieldIsAutoFixedSliceViolation {   }
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_annotation_on_prior_line_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithAnnotationOnPriorLineReturnsCinitSkipSliceViolation {
	@SuppressWarnings("unused")
	private static final int X; static { X = Foo.X; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_closed_trailing_block_comment_deletes_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithClosedTrailingBlockCommentDeletesLineSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_comment_after_assignment_in_static_block_keeps_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithCommentAfterAssignmentInStaticBlockKeepsBlockSliceViolation {
	int y;
	static {  /* note */ }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_comment_after_leading_code_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithCommentAfterLeadingCodeDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_comment_before_lhs_in_kept_block_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithCommentBeforeLhsInKeptBlockDeletesCommentSliceViolation {
	static { System.out.println(); }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_comment_before_lhs_only_in_static_block_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithCommentBeforeLhsOnlyInStaticBlockRemovesBlockSliceViolation {   }
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_equals_in_annotation_arg_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithEqualsInAnnotationArgReturnsCinitSkipSliceViolation {
	@SuppressWarnings(value = "unused") private static final int X; static { X = Foo.X; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_extra_statement_in_static_block_keeps_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithExtraStatementInStaticBlockKeepsBlockSliceViolation {  static {  int y = 0; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_javadoc_above_and_kept_static_block_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithJavadocAboveAndKeptStaticBlockKeepsCommentSliceViolation {
	int y;
	/** Documents X. */
	static {  int z = 0; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_javadoc_above_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithJavadocAboveDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_kept_block_and_block_comment_opened_after_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithKeptBlockAndBlockCommentOpenedAfterIsAutoFixedSliceViolation {
	static {  System.out.println(); } /* note
		more */
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_leading_block_comment_on_line_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithLeadingBlockCommentOnLineDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_line_comment_above_and_closing_brace_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithLineCommentAboveAndClosingBraceDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_line_comment_above_and_member_following_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithLineCommentAboveAndMemberFollowingKeepsCommentSliceViolation {
	int y;
	// about X
	int z;
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_multi_line_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithMultiLineStaticBlockReturnsCinitSkipSliceViolation { private static final int X; static { X = Foo.X;
}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_trailing_formatter_off_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithTrailingFormatterOffReturnsCinitSkipSliceViolation {
	int y;
	private static final int X; static { X = Foo.X; } // @formatter:off
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_trailing_line_comment_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithTrailingLineCommentDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: cinit_same_line_decl_and_fqn_cinit_is_auto_fixed ===
// package: x
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndFqnCinitIsAutoFixedSliceViolation {   }
// === end ===

// === case: cinit_same_line_decl_and_qualified_cinit_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndQualifiedCinitIsAutoFixedSliceViolation {   }
// === end ===

// === case: cinit_same_line_text_block_closer_before_decl_keeps_static_block_at_member_indent ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineTextBlockCloserBeforeDeclKeepsStaticBlockAtMemberIndentSliceViolation {
	private static final String S = String.valueOf("""
			text
			""");
	static {  int z = 0; }
}
// === end ===

// === case: cinit_static_keyword_after_block_comment_closer_keeps_closer ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitStaticKeywordAfterBlockCommentCloserKeepsCloserSliceViolation {
	int y; /* note
	*/
}
// === end ===

// === case: cinit_with_leading_non_assign_statement_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitWithLeadingNonAssignStatementIsAutoFixedSliceViolation {

	static {
		System.out.println();
	}
}
// === end ===

// === case: cinit_with_sibling_fields_between_field_and_cinit_preserves_them ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitWithSiblingFieldsBetweenFieldAndCinitPreservesThemSliceViolation {
	private int other1;
	private int other2;

}
// === end ===

// === case: cinit_with_text_block_sibling_field_preserves_content ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitWithTextBlockSiblingFieldPreservesContentSliceViolation {
	private static final String DOC = """
			X = Bar.X
			""";

}
// === end ===

// === case: cinit_wrapped_annotation_closing_on_decl_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitWrappedAnnotationClosingOnDeclLineIsAutoFixedSliceViolation {
}
// === end ===

// === case: cinit_wrapped_annotation_with_equals_closing_on_decl_line_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitWrappedAnnotationWithEqualsClosingOnDeclLineIsAutoFixedSliceViolation {
}
// === end ===

// === case: class_body_opened_and_closed_on_decl_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantClassBodyOpenedAndClosedOnDeclLineReturnsSkipSliceViolation {
	static class Holder { private static final int X = Foo.X; }
}
// === end ===

// === case: class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	static class Holder {
		int y;
	}
}
// === end ===

// === case: class_body_opened_before_decl_with_trailing_comment_after_semi_splits ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantClassBodyOpenedBeforeDeclWithTrailingCommentAfterSemiSplitsSliceViolation {
	static class Holder {
		int y;
	}
}
// === end ===

// === case: class_field_with_stray_semicolon_sibling ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.CLASS_STRAY_SEMI
class InputPreferStaticImportConstantClassFieldWithStraySemicolonSiblingSliceViolation {
	;
}
// === end ===

// === case: comment_between_leading_code_and_decl_on_same_line_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCommentBetweenLeadingCodeAndDeclOnSameLineDeletesCommentSliceViolation {
	int y;
}
// === end ===

// === case: comment_closing_block_comment_opened_on_code_line_above_field_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCommentClosingBlockCommentOpenedOnCodeLineAboveFieldIsKeptSliceViolation {
	int y; /* about y,
	 * continued */
}
// === end ===

// === case: comment_separated_by_blank_line_above_field_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCommentSeparatedByBlankLineAboveFieldIsKeptSliceViolation {
	// unrelated

	int y;
}
// === end ===

// === case: deeply_nested_dot_chain ===
// imports: static a0.a1.a2.a3.a4.a5.a6.a7.a8.a9.a10.a11.a12.a13.a14.a15.a16.a17.a18.a19.a20.a21.a22.a23.a24.a25.a26.a27.a28.a29.a30.a31.a32.a33.a34.a35.a36.a37.a38.a39.a40.a41.a42.a43.a44.a45.a46.a47.a48.a49
class InputPreferStaticImportConstantDeeplyNestedDotChainSliceViolation {
}
// === end ===

// === case: deeply_nested_parens_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X23
class InputPreferStaticImportConstantDeeplyNestedParensAliasSliceViolation {
}
// === end ===

// === case: enum_constant_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
enum InputPreferStaticImportConstantEnumConstantBodyOpenedBeforeDeclOnSameLineSliceViolation {
	A {
		int y;
	}
}
// === end ===

// === case: enum_constants_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
enum InputPreferStaticImportConstantEnumConstantsBeforeDeclOnSameLineSliceViolation {
	A, B;
}
// === end ===

// === case: enum_field ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_FIELD
class InputPreferStaticImportConstantEnumFieldSliceViolation {
	enum InnerEnum {
		A
	}
}
// === end ===

// === case: enum_field_only_member ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_ONLY_MEMBER
class InputPreferStaticImportConstantEnumFieldOnlyMemberSliceViolation {
	enum InnerEnum {
		;
	}
}
// === end ===

// === case: enum_field_with_content_after_semi ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_CONTENT_AFTER_SEMI
class InputPreferStaticImportConstantEnumFieldWithContentAfterSemiSliceViolation {
	enum InnerEnum {
		A; /* note */
	}
}
// === end ===

// === case: enum_field_with_multi_blank_before_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_MULTI_BLANK_SEMI
class InputPreferStaticImportConstantEnumFieldWithMultiBlankBeforeSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A
	}
}
// === end ===

// === case: enum_field_with_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_SEMI_OWN_LINE
class InputPreferStaticImportConstantEnumFieldWithSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A
	}
}
// === end ===

// === case: enum_field_with_single_blank_before_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_SINGLE_BLANK_SEMI
class InputPreferStaticImportConstantEnumFieldWithSingleBlankBeforeSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A
	}
}
// === end ===

// === case: equals_inside_comment_before_real_equals_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantEqualsInsideCommentBeforeRealEqualsResolvesSliceViolation {
}
// === end ===

// === case: explicit_import_wins_over_wildcard ===
// imports: other.Foo
// imports: wild.*
// imports: static other.Foo.X
class InputPreferStaticImportConstantExplicitImportWinsOverWildcardSliceViolation {
}
// === end ===

// === case: explicit_java_lang_import_overrides_whitelist ===
// imports: java.lang.Integer
// imports: static java.lang.Integer.MAX_VALUE
class InputPreferStaticImportConstantExplicitJavaLangImportOverridesWhitelistSliceViolation {
}
// === end ===

// === case: explicit_non_java_lang_integer_import_wins_over_whitelist ===
// imports: other.Integer
// imports: static other.Integer.MAX_VALUE
class InputPreferStaticImportConstantExplicitNonJavaLangIntegerImportWinsOverWhitelistSliceViolation {
}
// === end ===

// === case: find_statement_end_accepts_trailing_block_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantFindStatementEndAcceptsTrailingBlockCommentSliceViolation {
}
// === end ===

// === case: find_statement_end_skips_block_comment_spanning_lines ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantFindStatementEndSkipsBlockCommentSpanningLinesSliceViolation {
}
// === end ===

// === case: find_statement_end_skips_line_comment_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantFindStatementEndSkipsLineCommentOnSameLineSliceViolation {
}
// === end ===

// === case: find_statement_end_starts_in_block_comment_for_single_var_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantFindStatementEndStartsInBlockCommentForSingleVarReturnsSkipSliceViolation {
	/* opens
	*/ private static final int X = Foo.X;
}
// === end ===

// === case: fq_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X15
class InputPreferStaticImportConstantFqAliasSliceViolation {
}
// === end ===

// === case: fq_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X25
class InputPreferStaticImportConstantFqCinitSliceViolation {
}
// === end ===

// === case: fully_qualified_chain_usage_in_method_body_rewritten ===
// imports: static pkg.Foo.X
class InputPreferStaticImportConstantFullyQualifiedChainUsageInMethodBodyRewrittenSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: fully_qualified_rhs_resolves_as_is ===
// imports: static pkg.Foo.X
class InputPreferStaticImportConstantFullyQualifiedRhsResolvesAsIsSliceViolation {
}
// === end ===

// === case: generic_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: java.util.List
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.GENERIC_ALIAS
class InputPreferStaticImportConstantGenericAliasSliceViolation {
}
// === end ===

// === case: import_inside_text_block_ignored_for_fqcn_resolution ===
// imports: com.fake.Foo
// imports: static com.fake.Foo.X
class InputPreferStaticImportConstantImportInsideTextBlockIgnoredForFqcnResolutionSliceViolation {
	String doc = """
		""";
}
// === end ===

// === case: import_line_with_leading_block_comment_resolves ===
// imports: /* legacy */ import foo.Foo;
// imports: static foo.Foo.X
class InputPreferStaticImportConstantImportLineWithLeadingBlockCommentResolvesSliceViolation {
}
// === end ===

// === case: import_line_with_trailing_comment_resolves ===
// imports: import foo.Foo; // historical note
// imports: static foo.Foo.X
class InputPreferStaticImportConstantImportLineWithTrailingCommentResolvesSliceViolation {
}
// === end ===

// === case: import_line_with_url_in_block_comment_resolves ===
// imports: import foo.Foo; /* see https://example.com */
// imports: static foo.Foo.X
class InputPreferStaticImportConstantImportLineWithUrlInBlockCommentResolvesSliceViolation {
}
// === end ===

// === case: int_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.INT_ALIAS
class InputPreferStaticImportConstantIntAliasSliceViolation {
}
// === end ===

// === case: java_lang_implicit_import_resolves_for_simple_var ===
// imports: static java.lang.Integer.MAX_VALUE
class InputPreferStaticImportConstantJavaLangImplicitImportResolvesForSimpleVarSliceViolation {
}
// === end ===

// === case: java_lang_whitelist_wins_over_single_wildcard_fallback ===
// imports: other.*
// imports: static java.lang.Math.PI
class InputPreferStaticImportConstantJavaLangWhitelistWinsOverSingleWildcardFallbackSliceViolation {
}
// === end ===

// === case: javadoc_above_annotation_above_field_deletes_comment_and_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantJavadocAboveAnnotationAboveFieldDeletesCommentAndAnnotationSliceViolation {
}
// === end ===

// === case: javadoc_above_wrapped_annotation_closing_on_decl_line_deletes_comment_and_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantJavadocAboveWrappedAnnotationClosingOnDeclLineDeletesCommentAndAnnotationSliceViolation {
}
// === end ===

// === case: leading_annotation_above_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingAnnotationAboveDeletesAnnotationSliceViolation {
}
// === end ===

// === case: leading_block_comment_above_deletes_comment_with_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentAboveDeletesCommentWithFieldSliceViolation {
	int y;
}
// === end ===

// === case: leading_block_comment_above_with_member_after_blank_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingBlockCommentAboveWithMemberAfterBlankDeletesCommentSliceViolation {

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

// === case: leading_line_comment_above_deletes_comment_with_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveDeletesCommentWithFieldSliceViolation {
}
// === end ===

// === case: leading_line_comment_above_javadoc_with_closing_brace_following_deletes_both ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveJavadocWithClosingBraceFollowingDeletesBothSliceViolation {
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

// === case: leading_line_comment_above_with_blank_line_above_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentAboveWithBlankLineAboveDeletesCommentSliceViolation {
	int y;

}
// === end ===

// === case: leading_line_comment_below_code_line_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeLineDeletesCommentSliceViolation {
	private int count;
}
// === end ===

// === case: leading_line_comment_below_code_with_trailing_block_comment_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentBelowCodeWithTrailingBlockCommentDeletesCommentSliceViolation {
	private int count; /* cached */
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

// === case: leading_line_comment_starting_with_region_word_prefix_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLeadingLineCommentStartingWithRegionWordPrefixDeletesCommentSliceViolation {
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
	String a = "x"
		* /* assigned */ "y=";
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

// === case: line_comment_above_annotation_above_field_deletes_comment_and_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLineCommentAboveAnnotationAboveFieldDeletesCommentAndAnnotationSliceViolation {
}
// === end ===

// === case: lowercase_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X7
class InputPreferStaticImportConstantLowercaseAliasSliceViolation {
}
// === end ===

// === case: lowercase_local_field_name_rewritten_to_uppercase_constant_name ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantLowercaseLocalFieldNameRewrittenToUppercaseConstantNameSliceViolation {

	int use() {
		return MAX;
	}
}
// === end ===

// === case: marker_annotation_on_same_line_as_private_fixer_succeeds ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMarkerAnnotationOnSameLineAsPrivateFixerSucceedsSliceViolation {
}
// === end ===

// === case: method_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMethodCloserBeforeDeclOnSameLineSliceViolation {
	void f() {
	}
}
// === end ===

// === case: modifier_before_wrapped_annotation_closing_on_decl_line_deletes_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantModifierBeforeWrappedAnnotationClosingOnDeclLineDeletesDeclarationSliceViolation {
}
// === end ===

// === case: modifiers_on_own_line_above_type_and_name_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantModifiersOnOwnLineAboveTypeAndNameReturnsMultiVarSkipSliceViolation {
	private static final
	int X = Foo.X;
}
// === end ===

// === case: multi_line_alias_deletes_all_lines ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X27
class InputPreferStaticImportConstantMultiLineAliasDeletesAllLinesSliceViolation {
}
// === end ===

// === case: multi_line_alias_with_whitespace_around_dot ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X28
class InputPreferStaticImportConstantMultiLineAliasWithWhitespaceAroundDotSliceViolation {
}
// === end ===

// === case: multi_statement_on_alias_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantMultiStatementOnAliasLineReturnsSkipSliceViolation {
	private static final int X = Foo.X; int leftover = 7;
}
// === end ===

// === case: multi_statement_with_mid_line_block_comment_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class Holder { private static final int X = Foo.X; /* note */ }
// === end ===

// === case: multi_var_alias_in_anonymous_class_qualified_by_enclosing_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasInAnonymousClassQualifiedByEnclosingClassInKeptInitializerIsAutoFixedSliceViolation {
	static final int A = 1;
	static final Object HOLDER = new Object() {
		private static final int C = InputPreferStaticImportConstantMultiVarAliasInAnonymousClassQualifiedByEnclosingClassInKeptInitializerIsAutoFixedSliceViolation.A + 1;
	};
}
// === end ===

// === case: multi_var_alias_in_local_class_qualified_by_local_class_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasInLocalClassQualifiedByLocalClassInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	int use() {
		class Local {
			private static final int A = Foo.A, C = Local.A + 1;
		}
		return Local.C;
	}
}
// === end ===

// === case: multi_var_alias_qualified_by_enclosing_outer_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasQualifiedByEnclosingOuterClassInKeptInitializerIsAutoFixedSliceViolation {
	static class Inner {
		private static final int C = InputPreferStaticImportConstantMultiVarAliasQualifiedByEnclosingOuterClassInKeptInitializerIsAutoFixedSliceViolation.A + 1;
	}

	static final int A = 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_expression_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedByExpressionInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final int A = Foo.A, C = self().A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_imported_other_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasQualifiedByImportedOtherClassInKeptInitializerIsAutoFixedSliceViolation {
	private static final int C = Bar.A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_java_lang_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.MAX_VALUE
class InputPreferStaticImportConstantMultiVarAliasQualifiedByJavaLangClassInKeptInitializerIsAutoFixedSliceViolation {
	private static final int C = Integer.MAX_VALUE - 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_nested_declaring_class_chain_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedByNestedDeclaringClassChainInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	static class Inner {
		private static final int A = Foo.A, C = InputPreferStaticImportConstantMultiVarAliasQualifiedByNestedDeclaringClassChainInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation.Inner.A + 1;
	}
}
// === end ===

// === case: multi_var_alias_qualified_by_package_qualified_declaring_class_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// package: x
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedByPackageQualifiedDeclaringClassInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final int A = Foo.A, C = x.InputPreferStaticImportConstantMultiVarAliasQualifiedByPackageQualifiedDeclaringClassInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation.A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_source_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Limits
// imports: static foo.Limits.MAX
class InputPreferStaticImportConstantMultiVarAliasQualifiedBySourceClassInKeptInitializerIsAutoFixedSliceViolation {
	private static final int HALF = Limits.MAX / 2;
}
// === end ===

// === case: multi_var_alias_qualified_by_variable_of_declaring_type_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableOfDeclaringTypeInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	static final InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableOfDeclaringTypeInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation INSTANCE = new InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableOfDeclaringTypeInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation();
	private static final int A = Foo.A, C = INSTANCE.A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_by_variable_under_wildcard_import_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.*
class InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableUnderWildcardImportInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	static final InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableUnderWildcardImportInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation INSTANCE = new InputPreferStaticImportConstantMultiVarAliasQualifiedByVariableUnderWildcardImportInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation();
	private static final int A = Foo.A, C = INSTANCE.A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final int A = Foo.A, C = InputPreferStaticImportConstantMultiVarAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation.A + 1;
}
// === end ===

// === case: multi_var_alias_qualified_use_shadowed_by_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantMultiVarAliasQualifiedUseShadowedByLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX, OTHER = 2;

	IntUnaryOperator clamp() {
		return MAX -> Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: multi_var_alias_qualified_use_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedUseShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX, OTHER = 2;

	int clamp(int value) {
		final var MAX = value * 2;
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: multi_var_alias_qualified_use_shadowed_by_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAliasQualifiedUseShadowedByPatternVariableReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX, OTHER = 2;

	int clamp(Object value) {
		if (value instanceof Integer MAX)
			return Math.min(MAX, Foo.MAX);
		return 0;
	}
}
// === end ===

// === case: multi_var_alias_referenced_in_kept_initializer_keeps_reference ===
// imports: foo.Foo
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasReferencedInKeptInitializerKeepsReferenceSliceViolation {
	private static final int C = A + 1;
}
// === end ===

// === case: multi_var_all_aliases_no_usages_with_own_line_annotation ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesNoUsagesWithOwnLineAnnotationSliceViolation {
}
// === end ===

// === case: multi_var_all_aliases_with_javadoc_above_and_usages_deletes_comment ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithJavadocAboveAndUsagesDeletesCommentSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_all_aliases_with_javadoc_above_deletes_comment ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithJavadocAboveDeletesCommentSliceViolation {
}
// === end ===

// === case: multi_var_all_aliases_with_line_comment_above_and_closing_brace_deletes_comment ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithLineCommentAboveAndClosingBraceDeletesCommentSliceViolation {
}
// === end ===

// === case: multi_var_all_aliases_with_line_comment_above_and_member_following_keeps_comment ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithLineCommentAboveAndMemberFollowingKeepsCommentSliceViolation {
	// aliases
	private static final int Z = 5;
}
// === end ===

// === case: multi_var_all_aliases_with_usages_and_own_line_annotation ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithUsagesAndOwnLineAnnotationSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_annotation_on_decl_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_annotation_on_first_line_multi_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnnotationOnFirstLineMultiLineIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_annotation_with_body_on_decl_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnnotationWithBodyOnDeclLineIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_annotation_with_internal_comma_and_equals_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
@interface Ann { int a(); int b(); }
class InputPreferStaticImportConstantMultiVarAnnotationWithInternalCommaAndEqualsIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_anonymous_class_closer_before_decl ===
// multi-fix-expected
// imports: foo.Bar
// imports: foo.Foo
// imports: java.util.Objects
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnonymousClassCloserBeforeDeclSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	});
}
// === end ===

// === case: multi_var_array_initializer_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarArrayInitializerInSiblingIsPreservedInRebuildSliceViolation {
	private static final int[] Y = {1, 2, 3};
}
// === end ===

// === case: multi_var_array_type_removes_first_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarArrayTypeRemovesFirstVariableSliceViolation {
}
// === end ===

// === case: multi_var_blank_final_alias_before_initialized_name_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarBlankFinalAliasBeforeInitializedNameReturnsSkipSliceViolation {
	private static final int X, A = 1;

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: multi_var_block_comment_above_decl_with_final_in_body_does_not_confuse_find_declaration_start ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentAboveDeclWithFinalInBodyDoesNotConfuseFindDeclarationStartSliceViolation {
}
// === end ===

// === case: multi_var_block_comment_after_converted_rhs_is_deleted ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentAfterConvertedRhsIsDeletedSliceViolation {
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_block_comment_before_converted_equals_is_deleted ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeConvertedEqualsIsDeletedSliceViolation {
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_block_comment_before_converted_name_is_deleted ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeConvertedNameIsDeletedSliceViolation {
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_block_comment_before_first_kept_equals_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeFirstKeptEqualsIsPreservedInRebuildSliceViolation {
	private static final int X /* n */ = 0;
}
// === end ===

// === case: multi_var_block_comment_before_kept_name_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeKeptNameIsPreservedInRebuildSliceViolation {
	private static final int /* ABI */ Y /* n */ = 1;
}
// === end ===

// === case: multi_var_block_comment_between_type_and_converted_first_name_is_deleted ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBetweenTypeAndConvertedFirstNameIsDeletedSliceViolation {
	private static final int Y = 2;
}
// === end ===

// === case: multi_var_block_comment_between_type_and_kept_first_name_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBetweenTypeAndKeptFirstNameIsPreservedInRebuildSliceViolation {
	private static final int /* the Y value */ Y = 1;
}
// === end ===

// === case: multi_var_block_comment_in_prefix_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentInPrefixIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_block_comment_inside_kept_rhs_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentInsideKeptRhsIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_block_comment_with_line_comment_marker_in_content_does_not_bail ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentWithLineCommentMarkerInContentDoesNotBailSliceViolation {
}
// === end ===

// === case: multi_var_c_style_array_suffix_on_kept_name_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarCStyleArraySuffixOnKeptNameIsPreservedInRebuildSliceViolation {
	private static final int A[] = {1};
}
// === end ===

// === case: multi_var_char_literal_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarCharLiteralInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = ',';
}
// === end ===

// === case: multi_var_char_literal_with_escape_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarCharLiteralWithEscapeInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = '\n';
}
// === end ===

// === case: multi_var_class_body_opened_and_closed_on_decl_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarClassBodyOpenedAndClosedOnDeclLineReturnsSkipSliceViolation {
	static class A { private static final int X = Foo.X, Y = Bar.Y; }
}
// === end ===

// === case: multi_var_class_body_opened_before_decl_on_same_line ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	static class A {
	}
}
// === end ===

// === case: multi_var_comment_on_decl_line_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarCommentOnDeclLineReturnsMultiVarSkipSliceViolation {
	private static final int X = Foo.X, Y = Bar.Y; // important note
}
// === end ===

// === case: multi_var_conflicting_first_alias_is_kept ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.X
// imports: static foo.Bar.Y
class InputPreferStaticImportConstantMultiVarConflictingFirstAliasIsKeptSliceViolation {
	private static final int X = Foo.X;
}
// === end ===

// === case: multi_var_conflicting_sibling_is_kept ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarConflictingSiblingIsKeptSliceViolation {
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_converted_sibling_named_like_renamed_member_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.LIMIT
class InputPreferStaticImportConstantMultiVarConvertedSiblingNamedLikeRenamedMemberIsAutoFixedSliceViolation {

	int use() {
		return LIMIT + LIMIT;
	}
}
// === end ===

// === case: multi_var_decl_line_char_literal_with_slash ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarDeclLineCharLiteralWithSlashSliceViolation {
	private static final Object S = '/';
}
// === end ===

// === case: multi_var_decl_line_string_literal_contains_slash_slash ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarDeclLineStringLiteralContainsSlashSlashSliceViolation {
	private static final Object S = "//";
}
// === end ===

// === case: multi_var_four_variables_removes_last_variable ===
// imports: foo.Foo
// imports: static foo.Foo.A
// imports: static foo.Foo.B
// imports: static foo.Foo.C
// imports: static foo.Foo.D
class InputPreferStaticImportConstantMultiVarFourVariablesRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_fqcn_removes_last_variable ===
// imports: static com.foo.Bar.Y
// imports: static com.foo.Foo.X
class InputPreferStaticImportConstantMultiVarFqcnRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_generic_type_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: java.util.Map
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarGenericTypeRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_initialized_name_before_blank_final_alias_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarInitializedNameBeforeBlankFinalAliasReturnsMultiVarSkipSliceViolation {
	private static final int A = 1, Y;

	static {
		Y = Foo.Y;
	}
}
// === end ===

// === case: multi_var_java_lang_implicit_import_on_last_variable ===
// imports: foo.Foo
// imports: static foo.Foo.A
// imports: static java.lang.Integer.MAX_VALUE
class InputPreferStaticImportConstantMultiVarJavaLangImplicitImportOnLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_leading_field_all_aliases ===
// multi-fix-expected
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarLeadingFieldAllAliasesSliceViolation {
	int z;
}
// === end ===

// === case: multi_var_leading_field_partial_keep ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarLeadingFieldPartialKeepSliceViolation {
	int z;
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_line_comment_followed_by_slash_star_does_not_confuse_block_comment_mask ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarLineCommentFollowedBySlashStarDoesNotConfuseBlockCommentMaskSliceViolation {
}
// === end ===

// === case: multi_var_line_comment_on_continuation_line_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarLineCommentOnContinuationLineReturnsMultiVarSkipSliceViolation {
	private static final int X = Foo.X, // note
			Y = Bar.Y;
}
// === end ===

// === case: multi_var_method_call_rhs_in_non_alias_segment_does_not_confuse_detection ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarMethodCallRhsInNonAliasSegmentDoesNotConfuseDetectionSliceViolation {
	private static final int X = compute(1, 2);
	static int compute(int a, int b) { return a + b; }
}
// === end ===

// === case: multi_var_mixed_alias_removes_alias_variable ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarMixedAliasRemovesAliasVariableSliceViolation {
	private static final int X = 0;
}
// === end ===

// === case: multi_var_mixed_alias_with_qualified_usage_above_decl_rebuilds ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarMixedAliasWithQualifiedUsageAboveDeclRebuildsSliceViolation {
	int use() {
		return B;
	}

	private static final int A = 0;
}
// === end ===

// === case: multi_var_mixed_alias_with_qualified_usage_rebuilds ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarMixedAliasWithQualifiedUsageRebuildsSliceViolation {
	private static final int A = 0;

	int use() {
		return A + B;
	}
}
// === end ===

// === case: multi_var_mixed_initialized_and_blank_final_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarMixedInitializedAndBlankFinalReturnsMultiVarSkipSliceViolation {
	private static final int A = Foo.A, B;
	static {
		B = 2;
	}
}
// === end ===

// === case: multi_var_multi_line_block_comment_above_decl_does_not_confuse_mask ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarMultiLineBlockCommentAboveDeclDoesNotConfuseMaskSliceViolation {
}
// === end ===

// === case: multi_var_non_private_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarNonPrivateReturnsVisibilitySkipSliceViolation {
	static final int X = Foo.X, Y = Bar.Y;
}
// === end ===

// === case: multi_var_on_continuation_line_removes_continuation_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarOnContinuationLineRemovesContinuationVariableSliceViolation {
}
// === end ===

// === case: multi_var_partial_keep_with_javadoc_above_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarPartialKeepWithJavadocAboveKeepsCommentSliceViolation {
	/** Documents X and Y. */
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_partial_keep_with_separated_annotation_above ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarPartialKeepWithSeparatedAnnotationAboveSliceViolation {
	@Deprecated

	private static final int A = 0;
}
// === end ===

// === case: multi_var_private_modifier_on_own_line_above_decl_partial_keep ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarPrivateModifierOnOwnLineAboveDeclPartialKeepSliceViolation {
	private
	static final int A = 0;
}
// === end ===

// === case: multi_var_qualified_annotation_on_decl_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarQualifiedAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
}
// === end ===

// === case: multi_var_renamed_alias_after_wrapped_ternary_question_in_kept_initializer_rewrites_it ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasAfterWrappedTernaryQuestionInKeptInitializerRewritesItSliceViolation {
	private static final boolean FLAG = true;
	private static final int C = FLAG ?
			B : 2;
}
// === end ===

// === case: multi_var_renamed_alias_in_block_comment_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasInBlockCommentInKeptInitializerIsNotRewrittenSliceViolation {
	private static final int C = /* A */ B + 1;
}
// === end ===

// === case: multi_var_renamed_alias_in_multi_line_block_comment_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasInMultiLineBlockCommentInKeptInitializerIsNotRewrittenSliceViolation {
	private static final int C = /* A
			A */ B + 1;
}
// === end ===

// === case: multi_var_renamed_alias_in_string_literal_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasInStringLiteralInKeptInitializerIsNotRewrittenSliceViolation {
	private static final String C = "A" + B;
}
// === end ===

// === case: multi_var_renamed_alias_in_text_block_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasInTextBlockInKeptInitializerIsNotRewrittenSliceViolation {
	private static final String C = """
			A
			""" + B;
}
// === end ===

// === case: multi_var_renamed_alias_label_in_kept_initializer_lambda_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasLabelInKeptInitializerLambdaIsPreservedSliceViolation {
	private static final Runnable C = () -> {
		A:
		for (;;)
			break A;
	};
}
// === end ===

// === case: multi_var_renamed_alias_member_declared_in_kept_initializer_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'B'
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasMemberDeclaredInKeptInitializerReturnsRenameTargetSkipSliceViolation {
	private static final Object A = Foo.B, C = new Object() { final int B = 1; };
}
// === end ===

// === case: multi_var_renamed_alias_member_used_bare_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'PI'
// imports: foo.Foo
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantMultiVarRenamedAliasMemberUsedBareReturnsRenameTargetSkipSliceViolation {
	private static final double RENAMED = Foo.PI, TAU = 2;

	double area(double r) {
		return PI * r * r + RENAMED + TAU;
	}
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_after_supplementary_name_in_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceAfterSupplementaryNameInKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier 𝑪 = Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	private static final int C = 1;

	IntSupplier use() {
		return Other::A;
	}
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_expression_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnExpressionInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final IntSupplier A = Foo.B, C = self()::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_in_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassInKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier C = Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_in_wrapped_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassInWrappedKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier C = Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_with_initializer_on_next_line_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassWithInitializerOnNextLineIsKeptSliceViolation {
	private static final IntSupplier C = Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_qualified_by_declaring_class_in_kept_initializer_is_kept ===
// imports: foo.Base
// imports: foo.Foo
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation extends Base {
	private static final IntSupplier C = InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation::A;
}
// === end ===

// === case: multi_var_renamed_alias_named_like_enum_switch_case_label_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Mode
class InputPreferStaticImportConstantMultiVarRenamedAliasNamedLikeEnumSwitchCaseLabelReturnsShadowSkipSliceViolation {
	private static final int LIMIT = Foo.MAX, OTHER = 2;

	int use(Mode mode) {
		return switch (mode) {
			case LIMIT -> 1;
			default -> LIMIT;
		};
	}
}
// === end ===

// === case: multi_var_renamed_alias_on_last_variable_rewrites_usages ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarRenamedAliasOnLastVariableRewritesUsagesSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_qualified_by_source_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedBySourceClassInKeptInitializerIsAutoFixedSliceViolation {
	private static final int C = Foo.A + 1;
}
// === end ===

// === case: multi_var_renamed_alias_qualified_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final int A = Foo.B, C = InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation.A + 1;
}
// === end ===

// === case: multi_var_renamed_alias_referenced_beside_longer_identifier_in_kept_initializer_rewrites_whole_name_only ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedBesideLongerIdentifierInKeptInitializerRewritesWholeNameOnlySliceViolation {
	private static final int AA = 1;
	private static final int C = AA + B;
}
// === end ===

// === case: multi_var_renamed_alias_referenced_in_kept_initializer_rewrites_it ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedInKeptInitializerRewritesItSliceViolation {
	private static final int C = B + 1;
}
// === end ===

// === case: multi_var_renamed_alias_referenced_in_wrapped_kept_initializer_rewrites_it ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedInWrappedKeptInitializerRewritesItSliceViolation {
	private static final int C = B
			+ B;
}
// === end ===

// === case: multi_var_renamed_alias_rewrites_usages ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarRenamedAliasRewritesUsagesSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_lambda_parameter_in_kept_initializer_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByLambdaParameterInKeptInitializerReturnsShadowSkipSliceViolation {
	private static final IntUnaryOperator A = Foo.B, C = A -> A + 1;
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X, Y = Bar.Y;

	int use() {
		int RENAMED = 5;
		return RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_nested_class_field_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a field with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByNestedClassFieldReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X, Y = Bar.Y;

	static class Inner {
		int RENAMED;
	}
}
// === end ===

// === case: multi_var_renamed_onto_kept_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedOntoKeptSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX = Foo.LIMIT, LIMIT = 5;

	int use() {
		return MAX + LIMIT;
	}
}
// === end ===

// === case: multi_var_renamed_sibling_rename_target_collides_returns_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'Y'
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedSiblingRenameTargetCollidesReturnsSkipSliceViolation {
	private static final int X = Foo.X, RENAMED = Bar.Y;

	int use() {
		final int Y = 1;
		return X + RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_sibling_rewrites_sibling_usage ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarRenamedSiblingRewritesSiblingUsageSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_sibling_member_name_collides_returns_conflict_skip ===
// skip-reason: cannot add the static import: the file already statically imports a different constant with the same name
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarSiblingMemberNameCollidesReturnsConflictSkipSliceViolation {
	private static final int A = Foo.MAX, B = Bar.MAX;
}
// === end ===

// === case: multi_var_single_line_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarSingleLineRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_single_line_triple_quote_sequence_not_treated_as_text_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarSingleLineTripleQuoteSequenceNotTreatedAsTextBlockSliceViolation {
	private static final Object Y = """oneliner""";
}
// === end ===

// === case: multi_var_string_literal_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarStringLiteralInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = "hello";
}
// === end ===

// === case: multi_var_string_literal_with_comma_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarStringLiteralWithCommaInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = "hello, world";
}
// === end ===

// === case: multi_var_string_literal_with_escaped_quote_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarStringLiteralWithEscapedQuoteInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = "a\"b";
}
// === end ===

// === case: multi_var_string_literal_with_semicolon_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarStringLiteralWithSemicolonInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = "a;b";
}
// === end ===

// === case: multi_var_string_literal_with_slash_star_above_decl_does_not_confuse_block_comment_mask ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarStringLiteralWithSlashStarAboveDeclDoesNotConfuseBlockCommentMaskSliceViolation {
	String S = "has /* marker";
}
// === end ===

// === case: multi_var_supplementary_char_kept_name_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarSupplementaryCharKeptNameIsPreservedInRebuildSliceViolation {
	private static final int 𝑨 = 1;
}
// === end ===

// === case: multi_var_supplementary_char_kept_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarSupplementaryCharKeptSiblingIsPreservedInRebuildSliceViolation {
	private static final int 𝑩 = 1;
}
// === end ===

// === case: multi_var_text_block_closer_before_decl_partial_keep ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarTextBlockCloserBeforeDeclPartialKeepSliceViolation {
	private static final String S = String.valueOf("""
			text
			""");
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_text_block_closes_and_continues_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarTextBlockClosesAndContinuesOnSameLineSliceViolation {
	private static final String S = """
		hello
		""";
}
// === end ===

// === case: multi_var_text_block_in_first_variable_preserved_when_alias_is_second ===
// imports: foo.Foo
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarTextBlockInFirstVariablePreservedWhenAliasIsSecondSliceViolation {
	private static final String S = """
		text
		""";
}
// === end ===

// === case: multi_var_text_block_in_sibling_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X1
class InputPreferStaticImportConstantMultiVarTextBlockInSiblingSliceViolation {
	private static final Object TB_SIBLING_BLOCK = """
			a;b,c
			""";
}
// === end ===

// === case: multi_var_text_block_with_backslash_escape_in_content_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X2
class InputPreferStaticImportConstantMultiVarTextBlockWithBackslashEscapeInContentSliceViolation {
	private static final Object TB_BACKSLASH_BLOCK = """
		a\\nb
		""";
}
// === end ===

// === case: multi_var_text_block_with_final_keyword_in_content_does_not_confuse_find_declaration_start ===
// imports: foo.Foo
// imports: static foo.Foo.A
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarTextBlockWithFinalKeywordInContentDoesNotConfuseFindDeclarationStartSliceViolation {
	private static final String DOC = """
		public static final int Z = 0;
		""";
}
// === end ===

// === case: multi_var_text_block_with_internal_quotes_in_sibling_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X3
class InputPreferStaticImportConstantMultiVarTextBlockWithInternalQuotesInSiblingSliceViolation {
	private static final Object TB_QUOTES_BLOCK = """
			he said "hello".
			""";
}
// === end ===

// === case: multi_var_text_block_with_line_comment_marker_in_content_does_not_bail ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X4
class InputPreferStaticImportConstantMultiVarTextBlockWithLineCommentMarkerInContentSliceViolation {
	private static final Object TB_MARKER_BLOCK = """
		code with // marker
		""";
}
// === end ===

// === case: multi_var_three_variables_on_last_continuation_line_removes_last_variable ===
// imports: foo.Foo
// imports: static foo.Foo.A
// imports: static foo.Foo.B
// imports: static foo.Foo.C
class InputPreferStaticImportConstantMultiVarThreeVariablesOnLastContinuationLineRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_three_variables_removes_last_variable ===
// imports: foo.Foo
// imports: static foo.Foo.A
// imports: static foo.Foo.B
// imports: static foo.Foo.C
class InputPreferStaticImportConstantMultiVarThreeVariablesRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_trailing_block_comment_after_semi_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTrailingBlockCommentAfterSemiReturnsMultiVarSkipSliceViolation {
	private static final int X = Foo.X, Y = Bar.Y; /* note */
}
// === end ===

// === case: multi_var_two_aliases_different_members_rewrite_each_to_own_member ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
// imports: static foo.Foo.MIN
class InputPreferStaticImportConstantMultiVarTwoAliasesDifferentMembersRewriteEachToOwnMemberSliceViolation {

	int span() {
		return MAX - MIN;
	}
}
// === end ===

// === case: multi_var_two_aliases_qualified_usages_rewrite_each_to_own_member ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
// imports: static foo.Foo.MIN
class InputPreferStaticImportConstantMultiVarTwoAliasesQualifiedUsagesRewriteEachToOwnMemberSliceViolation {

	int span() {
		return MAX - MIN;
	}
}
// === end ===

// === case: multi_var_two_kept_siblings_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarTwoKeptSiblingsRebuildSliceViolation {
	private static final int A = 0, C = 1;
}
// === end ===

// === case: multi_var_two_line_block_comment_above_decl_start ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarTwoLineBlockCommentAboveDeclStartSliceViolation {
}
// === end ===

// === case: multi_var_unrenamed_sibling_qualified_use_shadowed_by_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarUnrenamedSiblingQualifiedUseShadowedByParameterReturnsShadowSkipSliceViolation {
	private static final int A = Foo.B, MAX = Foo.MAX;

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX) + A;
	}
}
// === end ===

// === case: multi_var_url_in_string_literal_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarUrlInStringLiteralInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object Y = "https://example.com";
}
// === end ===

// === case: multi_var_with_annotation_on_separated_line_above_does_not_misidentify_own_decl_as_shadow ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarWithAnnotationOnSeparatedLineAboveDoesNotMisidentifyOwnDeclAsShadowSliceViolation {

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_with_block_comment_closing_on_decl_line_does_not_confuse_find_declaration_start ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarWithBlockCommentClosingOnDeclLineDoesNotConfuseFindDeclarationStartSliceViolation {
	/* opens block
	*/ private static final int X = Foo.X, Y = Bar.Y;
}
// === end ===

// === case: multi_var_with_parens_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarWithParensRemovesLastVariableSliceViolation {
}
// === end ===

// === case: multi_var_wrapped_annotation_closing_on_decl_line_all_aliases ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarWrappedAnnotationClosingOnDeclLineAllAliasesSliceViolation {
}
// === end ===

// === case: multi_var_wrapped_annotation_closing_on_decl_line_partial_keep ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarWrappedAnnotationClosingOnDeclLinePartialKeepSliceViolation {
	@SuppressWarnings(
			"unused")
	private static final int Y = 1;
}
// === end ===

// === case: multi_wildcard ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
// imports: java.util.*
class InputPreferStaticImportConstantMultipleWildcardImportsFireFromCheckSliceViolation {
	private static final int MULTI_WILDCARD_X = AnchorClass.MULTI_WILDCARD_X;
}
// === end ===

// === case: multiple_annotations_on_same_line_fixer_succeeds ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultipleAnnotationsOnSameLineFixerSucceedsSliceViolation {
}
// === end ===

// === case: multiple_qualified_usages_on_same_line_all_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultipleQualifiedUsagesOnSameLineAllRewrittenSliceViolation {

	int use() {
		return X + X;
	}
}
// === end ===

// === case: multiple_separated_annotations_above_delete_all_annotation_lines ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultipleSeparatedAnnotationsAboveSliceViolation {
}
// === end ===

// === case: multiple_usage_lines_with_intermediate_line_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultipleUsageLinesWithIntermediateLinePreservedSliceViolation {

	int a() {
		return X;
	}

	int b() {
		return X;
	}
}
// === end ===

// === case: multiple_wildcards_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.*
// imports: bar.*
class InputPreferStaticImportConstantMultipleWildcardsReturnsSkipSliceViolation {
	private static final int X = Foo.X;
}
// === end ===

// === case: multivar_fq ===
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X11
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X12
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantFqSliceViolation {
}
// === end ===

// === case: multivar_map ===
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X13
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X14
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: java.util.Map
class InputPreferStaticImportConstantMapSliceViolation {
}
// === end ===

// === case: multivar_mixed ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X5
class InputPreferStaticImportConstantMixedSliceViolation {
	private static final int MIXED_A = 0;
}
// === end ===

// === case: multivar_multi ===
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X3
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X4
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiSliceViolation {
}
// === end ===

// === case: multivar_paren ===
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X10
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X9
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantParenSliceViolation {
}
// === end ===

// === case: multivar_tri ===
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X6
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X7
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X8
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantTriSliceViolation {
}
// === end ===

// === case: nested_annotation_arg_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantNestedAnnotationArgDoesNotMisidentifyVisibilitySliceViolation {
	@MyAnno(@Other("private")) static final int X = Foo.X;
}
// === end ===

// === case: nested_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.Inner.X16
class InputPreferStaticImportConstantNestedCinitSliceViolation {
}
// === end ===

// === case: nested_class ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.NESTED
class InputPreferStaticImportConstantNestedClassSliceViolation {
	static class NestedClass {
	}
}
// === end ===

// === case: nested_class_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.Inner.X16
class InputPreferStaticImportConstantNestedClassAliasSliceViolation {
}
// === end ===

// === case: nested_class_chain_usage_in_method_body_rewritten ===
// imports: foo.Outer
// imports: static foo.Outer.Inner.X
class InputPreferStaticImportConstantNestedClassChainUsageInMethodBodyRewrittenSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: nested_class_rhs_resolves_via_simple_class ===
// imports: foo.Outer
// imports: static foo.Outer.Inner.X
class InputPreferStaticImportConstantNestedClassRhsResolvesViaSimpleClassSliceViolation {
}
// === end ===

// === case: nested_type_import_resolves_to_full_path ===
// imports: foo.Bar.Inner
// imports: static foo.Bar.Inner.X
class InputPreferStaticImportConstantNestedTypeImportResolvesToFullPathSliceViolation {
}
// === end ===

// === case: no_method_body_usage_deletes_field_only ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantNoMethodBodyUsageDeletesFieldOnlySliceViolation {

	int use() {
		return 0;
	}
}
// === end ===

// === case: non_conflicting_static_import_succeeds ===
// imports: foo.Foo
// imports: static other.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantNonConflictingStaticImportSucceedsSliceViolation {
}
// === end ===

// === case: other_suppress_key ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.OTHER_SUPPRESS_KEY
class InputPreferStaticImportConstantOtherSuppressKeySliceViolation {
}
// === end ===

// === case: package_private_alias_fires ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X1
class InputPreferStaticImportConstantPackagePrivateAliasFiresSliceViolation {
	static final int PACKAGE_PRIVATE_ALIAS = AnchorClass.X1;
}
// === end ===

// === case: package_private_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPackagePrivateAliasReturnsVisibilitySkipSliceViolation {
	static final int X = Foo.X;
}
// === end ===

// === case: paren_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X23
class InputPreferStaticImportConstantParenCinitSliceViolation {
}
// === end ===

// === case: parenthesized_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X11
class InputPreferStaticImportConstantParenthesizedAliasSliceViolation {
}
// === end ===

// === case: private_inside_comment_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPrivateInsideCommentDoesNotMisidentifyVisibilitySliceViolation {
	public /* private */ static final int X = Foo.X;
}
// === end ===

// === case: private_modifier_on_own_line_above_decl_deletes_declaration ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantPrivateModifierOnOwnLineAboveDeclDeletesDeclarationSliceViolation {
}
// === end ===

// === case: protected_alias_fires ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X2
class InputPreferStaticImportConstantProtectedAliasFiresSliceViolation {
	protected static final int PROTECTED_ALIAS = AnchorClass.X2;
}
// === end ===

// === case: protected_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantProtectedAliasReturnsVisibilitySkipSliceViolation {
	protected static final int X = Foo.X;
}
// === end ===

// === case: public_alias_fires ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X3
class InputPreferStaticImportConstantPublicAliasFiresSliceViolation {
	public static final int PUBLIC_ALIAS = AnchorClass.X3;
}
// === end ===

// === case: public_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPublicAliasReturnsVisibilitySkipSliceViolation {
	public static final int X = Foo.X;
}
// === end ===

// === case: qualified_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X26
class InputPreferStaticImportConstantQualifiedCinitSliceViolation {
}
// === end ===

// === case: qualified_usage_before_field_decl_is_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageBeforeFieldDeclIsRewrittenSliceViolation {
	int use() {
		return X;
	}

}
// === end ===

// === case: qualified_usage_inside_block_comment_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentIsPreservedSliceViolation {

	/** See {@link Foo#X} for details. */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_block_comment_spanning_lines_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentSpanningLinesIsPreservedSliceViolation {

	/*
	 * mentions Foo.X here
	 */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_line_comment_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideLineCommentIsPreservedSliceViolation {

	int use() {
		return 0; // see Foo.X above
	}
}
// === end ===

// === case: qualified_usage_inside_string_literal_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideStringLiteralIsPreservedSliceViolation {

	String use() {
		return "Foo.X";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideTextBlockIsPreservedSliceViolation {

	String use() {
		return """
			does Foo.X stuff
			""";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_with_backslash_escape_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageInsideTextBlockWithBackslashEscapeIsPreservedSliceViolation {

	String use() {
		return """
			RENAMED \"escaped\" and Foo.X stuff
			""";
	}
	int val() { return X; }
}
// === end ===

// === case: qualified_usage_preceded_by_dot_on_different_object_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsagePrecededByDotOnDifferentObjectNotRewrittenSliceViolation {

	int use(Other other) {
		return X + other.Foo.X;
	}
}
// === end ===

// === case: qualified_usage_with_longer_suffix_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageWithLongerSuffixIsNotRewrittenSliceViolation {

	int use() {
		return X + Foo.XLong;
	}
}
// === end ===

// === case: record_body_opened_before_decl_on_same_line_collapses_to_empty_body ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRecordBodyOpenedBeforeDeclOnSameLineCollapsesToEmptyBodySliceViolation {
	record R(int a) {}
}
// === end ===

// === case: record_field ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.RECORD_FIELD
class InputPreferStaticImportConstantRecordFieldSliceViolation {
	record InnerRecord(int x) {}
}
// === end ===

// === case: record_field_with_javadoc_above_collapses_to_empty_body ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRecordFieldWithJavadocAboveCollapsesToEmptyBodySliceViolation {
	record InnerRecord(int x) {}
}
// === end ===

// === case: record_field_with_kept_directive_comment_above_is_not_collapsed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRecordFieldWithKeptDirectiveCommentAboveIsNotCollapsedSliceViolation {
	record InnerRecord(int x) {
		// CHECKSTYLE:OFF
	}
}
// === end ===

// === case: record_field_with_lcurly_line_content ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.RECORD_LCURLY_CONTENT
class InputPreferStaticImportConstantRecordFieldWithLcurlyLineContentSliceViolation {
	record InnerRecord(int x) { /* note */
	}
}
// === end ===

// === case: record_field_with_rcurly_line_content ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.RECORD_RCURLY_CONTENT
class InputPreferStaticImportConstantRecordFieldWithRcurlyLineContentSliceViolation {
	record InnerRecord(int x) {
	/* note */ }
}
// === end ===

// === case: record_field_with_stray_semicolon_sibling ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.RECORD_STRAY_SEMI
class InputPreferStaticImportConstantRecordFieldWithStraySemicolonSiblingSliceViolation {
	record InnerRecord(int x) {
		;
	}
}
// === end ===

// === case: rename_target_collides_in_multi_var_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantRenameTargetCollidesInMultiVarSkipsFixSliceViolation {
	private static final int A = Foo.A, RENAMED = Foo.X;

	static class X {}
}
// === end ===

// === case: renamed ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X6
class InputPreferStaticImportConstantRenamedSliceViolation {
}
// === end ===

// === case: renamed_alias_after_wrapped_ternary_question_in_method_body_is_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasAfterWrappedTernaryQuestionInMethodBodyIsRewrittenSliceViolation {

	int use(boolean flag) {
		return flag ?
				X : 0;
	}
}
// === end ===

// === case: renamed_alias_label_targeted_by_break_and_continue_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelTargetedByBreakAndContinueIsPreservedSliceViolation {

	int use() {
		RENAMED:
		for (int i = 0; i < 5; ++i) {
			if (i == 1)
				continue RENAMED;
			if (i > 2)
				break RENAMED;
		}
		return X;
	}
}
// === end ===

// === case: renamed_alias_label_with_same_name_in_method_body_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelWithSameNameInMethodBodyIsPreservedSliceViolation {

	int use() {
		RENAMED:
		for (int i = 0; i < 5; ++i) {
			if (i > 0)
				return X;
		}
		return 0;
	}
}
// === end ===

// === case: renamed_alias_member_named_bare_in_own_annotation_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMemberNamedBareInOwnAnnotationIsAutoFixedSliceViolation {
}
// === end ===

// === case: renamed_alias_member_named_like_annotation_element_argument_is_auto_fixed ===
// imports: foo.Ann
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeAnnotationElementArgumentIsAutoFixedSliceViolation {

	@Ann(MAX = 1)
	int use() {
		return MAX;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_instanceof_pattern_variable_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeInstanceofPatternVariableReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		if (o instanceof Integer MAX)
			return MAX + RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_label_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeLabelIsAutoFixedSliceViolation {

	int use() {
		X:
		for (int i = 0; i < 5; ++i) {
			if (i > 2)
				break X;
		}
		return X;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_record_component_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
record InputPreferStaticImportConstantRenamedAliasMemberNamedLikeRecordComponentReturnsRenameTargetSkipSliceViolation(int MAX) {
	private static final int RENAMED = Foo.MAX;

	int use() {
		return MAX + RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_record_pattern_component_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
// imports: foo.Point
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeRecordPatternComponentReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		if (o instanceof Point(int MAX, int y))
			return MAX + y + RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_switch_case_pattern_variable_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeSwitchCasePatternVariableReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		return switch (o) {
			case Integer MAX -> MAX + RENAMED;
			default -> RENAMED;
		};
	}
}
// === end ===

// === case: renamed_alias_member_used_bare_as_qualifier_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'separator'
// imports: foo.Foo
// imports: static java.io.File.*
class InputPreferStaticImportConstantRenamedAliasMemberUsedBareAsQualifierReturnsRenameTargetSkipSliceViolation {
	private static final String RENAMED = Foo.separator;

	int length() {
		return separator.length() + RENAMED.length();
	}
}
// === end ===

// === case: renamed_alias_member_used_bare_through_static_wildcard_import_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'PI'
// imports: foo.Foo
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantRenamedAliasMemberUsedBareThroughStaticWildcardImportReturnsRenameTargetSkipSliceViolation {
	private static final double RENAMED = Foo.PI;

	double area(double r) {
		return PI * r * r + RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_used_qualified_beside_static_wildcard_import_is_auto_fixed ===
// imports: foo.Foo
// imports: static java.lang.Math.*
// imports: static foo.Foo.PI
class InputPreferStaticImportConstantRenamedAliasMemberUsedQualifiedBesideStaticWildcardImportIsAutoFixedSliceViolation {

	double area(double r) {
		return Math.PI * abs(r) + PI;
	}
}
// === end ===

// === case: renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {

	IntSupplier use() {
		return Other::RENAMED;
	}
}
// === end ===

// === case: renamed_alias_named_like_annotation_element_is_auto_fixed_keeping_element_name ===
// imports: foo.Foo
// imports: static foo.Foo.VALUE
class InputPreferStaticImportConstantRenamedAliasNamedLikeAnnotationElementIsAutoFixedKeepingElementNameSliceViolation {

	@SuppressWarnings(value = "unchecked")
	int use() {
		return VALUE.length();
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_literal_switch_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfLiteralSwitchIsRenamedSliceViolation {

	int use() {
		return switch (2) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_string_switch_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfStringSwitchIsRenamedSliceViolation {

	int use(String key) {
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_field_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnFieldIsRenamedSliceViolation {
	private int key;

	int use() {
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_for_each_variable_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForEachVariableIsRenamedSliceViolation {

	int use(int[] keys) {
		var total = 0;
		for (int key : keys) {
			total += switch (key) {
				case X -> 1;
				default -> 0;
			};
		}
		return total;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_for_loop_variable_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForLoopVariableIsRenamedSliceViolation {

	int use() {
		var total = 0;
		for (int key = 0; key < 3; ++key) {
			total += switch (key) {
				case X -> 1;
				default -> 0;
			};
		}
		return total;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_inherited_name_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnInheritedNameReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int use() {
		return switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	IntUnaryOperator use() {
		return key -> switch (key) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_local_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLocalIsRenamedSliceViolation {

	int use() {
		final int key = 2;
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_local_of_enclosing_method_in_anonymous_class_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLocalOfEnclosingMethodInAnonymousClassReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	IntSupplier use() {
		final int key = 2;
		return new IntSupplier() {
			@Override
			public int getAsInt() {
				return switch (key) {
					case RENAMED -> 1;
					default -> 0;
				};
			}
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_method_call_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnMethodCallReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	int key() {
		return 2;
	}

	int use() {
		return switch (key()) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_name_declared_after_it_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnNameDeclaredAfterItReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int use() {
		final var result = switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
		final int mode = 2;
		return result + mode;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_name_only_another_method_declares_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnNameOnlyAnotherMethodDeclaresReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int other(int mode) {
		return mode;
	}

	int use() {
		return switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_outer_class_field_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnOuterClassFieldReturnsShadowSkipSliceViolation {
	static class Inner {
		int use() {
			return switch (key) {
				case RENAMED -> 1;
				default -> 0;
			};
		}
	}

	private static final int RENAMED = Foo.X;
	private static int key;
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_record_component_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnRecordComponentReturnsShadowSkipSliceViolation {
	record Pair(int key) {
		private static final int RENAMED = Foo.X;

		int use() {
			return switch (key) {
				case RENAMED -> 1;
				default -> 0;
			};
		}
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_var_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnVarLocalReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	int use() {
		final var key = 2;
		return switch (key) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_enum_switch_case_label_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Mode
class InputPreferStaticImportConstantRenamedAliasNamedLikeEnumSwitchCaseLabelReturnsShadowSkipSliceViolation {
	private static final int LIMIT = Foo.MAX;

	int use(Mode mode) {
		return switch (mode) {
			case LIMIT -> 1;
			default -> LIMIT;
		};
	}
}
// === end ===

// === case: renamed_alias_own_declaration_is_not_its_own_shadow ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasOwnDeclarationIsNotItsOwnShadowSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_method_body_rewritten_to_constant_name ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInMethodBodyRewrittenToConstantNameSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_string_literal_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInStringLiteralIsPreservedSliceViolation {

	String use() {
		return "RENAMED";
	}
	int val() { return X; }
}
// === end ===

// === case: renamed_alias_shadowed_by_annotation_element_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a member of an annotation type elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByAnnotationElementReturnsShadowSkipSliceViolation {
	@interface Ann {
		int RENAMED();
	}

	private static final int RENAMED = Foo.X;

	@Ann(RENAMED = 1)
	int use() {
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_shadowed_by_instanceof_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByInstanceofPatternVariableReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	int use(Object o) {
		if (o instanceof Integer RENAMED)
			return RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_shadowed_by_record_component_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a record component with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByRecordComponentReturnsShadowSkipSliceViolation {
	record Pair(int RENAMED) {
		int twice() {
			return RENAMED * 2;
		}
	}

	private static final int RENAMED = Foo.X;
}
// === end ===

// === case: renamed_alias_used_as_method_reference_qualifier_is_rewritten ===
// imports: foo.Foo
// imports: java.util.function.Supplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasUsedAsMethodReferenceQualifierIsRewrittenSliceViolation {

	Supplier<String> trimmed() {
		return X::trim;
	}
}
// === end ===

// === case: renamed_alias_with_annotation_on_separated_line_above_does_not_misidentify_own_decl_as_shadow ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithAnnotationOnSeparatedLineAboveDoesNotMisidentifyOwnDeclAsShadowSliceViolation {
}
// === end ===

// === case: renamed_alias_with_both_qualified_and_local_usages_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithBothQualifiedAndLocalUsagesRewrittenSliceViolation {

	int use() {
		return X + X;
	}
}
// === end ===

// === case: renamed_alias_with_javadoc_above_and_body_usage_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithJavadocAboveAndBodyUsageDeletesCommentSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_with_separated_annotation_and_body_usage_rewrites ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithSeparatedAnnotationAndBodyUsageRewritesSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_with_supplementary_prefixed_identifier_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasWithSupplementaryPrefixedIdentifierIsNotRewrittenSliceViolation {
	int use(int 𝑨X) {
		return 𝑨X + MAX + 𝑨Foo.MAX;
	}
}
// === end ===

// === case: renamed_alias_with_supplementary_suffixed_identifier_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasWithSupplementarySuffixedIdentifierIsNotRewrittenSliceViolation {
	int use(int X𝑨) {
		return X𝑨 + MAX + Foo.MAX𝑨;
	}
}
// === end ===

// === case: rhs_comment_between_class_and_dot_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRhsCommentBetweenClassAndDotResolvesSliceViolation {
}
// === end ===

// === case: rhs_fivefold_nested_parens_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRhsFivefoldNestedParensResolvesSliceViolation {
}
// === end ===

// === case: rhs_nested_parens_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRhsNestedParensResolvesSliceViolation {
}
// === end ===

// === case: rhs_parenthesized_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRhsParenthesizedResolvesSliceViolation {
}
// === end ===

// === case: rhs_triple_nested_parens_resolves ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRhsTripleNestedParensResolvesSliceViolation {
}
// === end ===

// === case: same_class_static_import_already_present_does_not_conflict ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSameClassStaticImportAlreadyPresentDoesNotConflictSliceViolation {
}
// === end ===

// === case: same_class_used_in_field_and_qualified_method_body_rewrites_usage ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSameClassUsedInFieldAndQualifiedMethodBodyRewritesUsageSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: same_package ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.InputPreferStaticImportConstantSamePackageHelper.MAX
class InputPreferStaticImportConstantSamePackageResolvableFiresSliceViolation {
}
// === end ===

// === case: separated_annotation_above_non_renamed_deletes_annotation_too ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSeparatedAnnotationAboveNonRenamedSliceViolation {
}
// === end ===

// === case: separated_annotation_above_non_renamed_with_qualified_usage_rewrites ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSeparatedAnnotationAboveNonRenamedWithUsageSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: separated_annotation_with_trailing_line_comment_above_deletes_all ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSeparatedAnnotationWithTrailingLineCommentAboveSliceViolation {
}
// === end ===

// === case: shadowing_annotation_type_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingAnnotationTypeWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	@interface X {}
}
// === end ===

// === case: shadowing_array_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingArrayTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		int[] RENAMED = new int[5];
	}
}
// === end ===

// === case: shadowing_catch_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a catch parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingCatchParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		try {} catch (Exception RENAMED) {}
	}
}
// === end ===

// === case: shadowing_constructor_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a constructor parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingConstructorParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	InputPreferStaticImportConstantShadowingConstructorParameterSkipsFixSliceViolation(int RENAMED) {}
}
// === end ===

// === case: shadowing_enum_constant_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingEnumConstantWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	enum E { X }
}
// === end ===

// === case: shadowing_for_each_var_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a for-each variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingForEachVarSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use(int[] arr) {
		for (var RENAMED : arr) {}
	}
}
// === end ===

// === case: shadowing_for_init_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a for-loop variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingForInitSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		for (int RENAMED = 0; RENAMED < 10; ++RENAMED) {}
	}
}
// === end ===

// === case: shadowing_generic_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		Map<String, Integer> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_lambda_multi_param_without_types_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLambdaMultiParamWithoutTypesSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		do2((a, RENAMED) -> RENAMED + 1);
	}
}
// === end ===

// === case: shadowing_lambda_single_param_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLambdaSingleParamSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		java.util.stream.Stream.of(1).map(RENAMED -> RENAMED + 1);
	}
}
// === end ===

// === case: shadowing_local_declaration_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLocalDeclarationSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int use() {
		int RENAMED = 5;
		return RENAMED;
	}
}
// === end ===

// === case: shadowing_method_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingMethodWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int X() { return 0; }
}
// === end ===

// === case: shadowing_nested_class_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedClassWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	static class X {}
}
// === end ===

// === case: shadowing_nested_enum_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedEnumWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	enum X { A }
}
// === end ===

// === case: shadowing_nested_field_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a field with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedFieldWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	static class Inner {
		int RENAMED;
	}
}
// === end ===

// === case: shadowing_nested_generic_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		Map<String, List<Integer>> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_nested_interface_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedInterfaceWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	interface X {}
}
// === end ===

// === case: shadowing_nested_record_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedRecordWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	record X(int n) {}
}
// === end ===

// === case: shadowing_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int use(int RENAMED) {
		return RENAMED;
	}
}
// === end ===

// === case: shadowing_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int use() {
		Foo RENAMED = null;
		return 0;
	}
}
// === end ===

// === case: shadowing_try_with_resources_variable_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a try-with-resources variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingTryWithResourcesVariableSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() throws Exception {
		try (java.io.Closeable RENAMED = null) {}
	}
}
// === end ===

// === case: shadowing_type_parameter_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingTypeParameterWithSameNameSkipsFixSliceViolation<X> {
	private static final int RENAMED = Foo.X;
}
// === end ===

// === case: single_var_block_comment_opened_after_semi_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarBlockCommentOpenedAfterSemiReturnsSkipSliceViolation {
	private static final int X = Foo.X; /* kept for binary compat,
		see JDK-123 */
}
// === end ===

// === case: single_var_with_annotation_arg_containing_comma_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSingleVarWithAnnotationArgContainingCommaIsNotMisidentifiedAsMultiVarSliceViolation {
}
// === end ===

// === case: single_var_with_comment_containing_comma_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSingleVarWithCommentContainingCommaIsNotMisidentifiedAsMultiVarSliceViolation {
}
// === end ===

// === case: single_var_with_generic_type_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: java.util.Map
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSingleVarWithGenericTypeIsNotMisidentifiedAsMultiVarSliceViolation {
}
// === end ===

// === case: single_var_with_three_arg_generic_type_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: java.util.function.BiFunction
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSingleVarWithThreeArgGenericTypeIsNotMisidentifiedAsMultiVarSliceViolation {
}
// === end ===

// === case: split_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X24
class InputPreferStaticImportConstantSplitAliasSliceViolation {
}
// === end ===

// === case: stacked_annotations_first_wrapped_closing_on_decl_line_deletes_annotations ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantStackedAnnotationsFirstWrappedClosingOnDeclLineDeletesAnnotationsSliceViolation {
}
// === end ===

// === case: static_import_inside_text_block_ignored_for_conflict_detection ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantStaticImportInsideTextBlockIgnoredForConflictDetectionSliceViolation {
	String doc = """
		import static other.X;
		""";
}
// === end ===

// === case: string_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.STRING_ALIAS
class InputPreferStaticImportConstantStringAliasSliceViolation {
}
// === end ===

// === case: supplementary_char_alias_name_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.𝑿
class InputPreferStaticImportConstantSupplementaryCharAliasNameIsAutoFixedSliceViolation {
}
// === end ===

// === case: supplementary_char_alias_name_renamed_rewrites_usages ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSupplementaryCharAliasNameRenamedRewritesUsagesSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: supplementary_char_annotation_name_with_equals_in_argument_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSupplementaryCharAnnotationNameWithEqualsInArgumentIsAutoFixedSliceViolation {
	@interface 𝑨 {
		String v();
	}

	private static final int Y = 5;
}
// === end ===

// === case: switch_case_at_column_zero_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSwitchCaseAtColumnZeroReferenceRenamedFieldSliceViolation {

	int use(int k) {
		switch (k) {
case X:
			return 1;
		default:
			return 0;
		}
	}
}
// === end ===

// === case: switch_case_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSwitchCaseReferenceRenamedFieldSliceViolation {

	int use(int k) {
		switch (k) {
			case X:
				return 1;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: ternary_block_comment_between_question_and_ident_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryBlockCommentBetweenQuestionAndIdentReferenceRenamedFieldSliceViolation {

	int use(boolean flag) {
		return flag ? /* note */ X : 0;
	}
}
// === end ===

// === case: ternary_multi_line_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryMultiLineReferenceRenamedFieldSliceViolation {

	int use(boolean flag) {
		return flag
				? X
				: 0;
	}
}
// === end ===

// === case: ternary_no_whitespace_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryNoWhitespaceReferenceRenamedFieldSliceViolation {

	int use(boolean flag) {
		return flag?X:0;
	}
}
// === end ===

// === case: ternary_reference_renamed_field ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryReferenceRenamedFieldSliceViolation {

	int use(boolean flag) {
		return flag ? X : 0;
	}
}
// === end ===

// === case: text_block_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTextBlockCloserBeforeDeclOnSameLineSliceViolation {
	private static final String S = String.valueOf("""
			text
			""");
}
// === end ===

// === case: trailing_comment_on_leading_code_line_above_field_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTrailingCommentOnLeadingCodeLineAboveFieldIsKeptSliceViolation {
	int y; // about y
}
// === end ===

// === case: wildcard ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.WILDCARD_X
class InputPreferStaticImportConstantWildcardImportResolvesAndFiresSliceViolation {
}
// === end ===

// === case: wildcard_before_explicit_still_picks_explicit ===
// imports: wild.*
// imports: other.Foo
// imports: static other.Foo.X
class InputPreferStaticImportConstantWildcardBeforeExplicitStillPicksExplicitSliceViolation {
}
// === end ===

// === case: wildcard_import_fallback ===
// imports: foo.*
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWildcardImportFallbackSliceViolation {
}
// === end ===

// === case: wrapped_annotation_closed_above_decl_line_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWrappedAnnotationClosedAboveDeclLineDeletesAnnotationSliceViolation {
}
// === end ===

// === case: wrapped_annotation_closing_on_decl_line_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWrappedAnnotationClosingOnDeclLineDeletesAnnotationSliceViolation {
}
// === end ===

// === case: wrapped_annotation_closing_on_decl_line_with_wrapped_initializer_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWrappedAnnotationClosingOnDeclLineWithWrappedInitializerDeletesAnnotationSliceViolation {
}
// === end ===

// === case: wrapped_annotation_paren_alone_on_decl_line_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWrappedAnnotationParenAloneOnDeclLineDeletesAnnotationSliceViolation {
}
// === end ===

// === case: wrapped_annotation_with_equals_closing_on_decl_line_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantWrappedAnnotationWithEqualsClosingOnDeclLineDeletesAnnotationSliceViolation {
}
// === end ===