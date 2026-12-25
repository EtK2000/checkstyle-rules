package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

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

	private static InputPreferStaticImportConstantMultiVarAliasQualifiedByExpressionInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation self() {
		return null;
	}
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

// === case: multi_var_all_aliases_with_annotation_on_decl_line_and_usages_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
// imports: static foo.Foo.Y
class InputPreferStaticImportConstantMultiVarAllAliasesWithAnnotationOnDeclLineAndUsagesDeletesAnnotationSliceViolation {
	int f() {
		return X + Y;
	}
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

// === case: multi_var_all_aliases_with_line_comment_above_and_closing_brace_keeps_comment ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithLineCommentAboveAndClosingBraceKeepsCommentSliceViolation {
	// the aliases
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
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
	@Deprecated private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_annotation_on_first_line_multi_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.X
// imports: static foo.Bar.Y
class InputPreferStaticImportConstantMultiVarAnnotationOnFirstLineMultiLineIsPreservedInRebuildSliceViolation {
	@Deprecated private static final int X = Foo.X;
}
// === end ===

// === case: multi_var_annotation_with_body_on_decl_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAnnotationWithBodyOnDeclLineIsPreservedInRebuildSliceViolation {
	@SuppressWarnings("unused") private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_annotation_with_internal_comma_and_equals_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
// imports: static foo.Foo.X
@interface Ann { int a(); int b(); }
class InputPreferStaticImportConstantMultiVarAnnotationWithInternalCommaAndEqualsIsPreservedInRebuildSliceViolation {
	@Ann(a = 1, b = 2) private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_anonymous_class_closer_before_decl ===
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
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarArrayTypeRemovesFirstVariableSliceViolation {
	private static final int[] Y = Bar.Y;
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
	// opens block this comment has final keyword spanning multiple lines
}
// === end ===

// === case: multi_var_block_comment_after_converted_rhs_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentAfterConvertedRhsIsKeptSliceViolation {
	// c
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_block_comment_before_converted_equals_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeConvertedEqualsIsKeptSliceViolation {
	// n
	private static final int Y = 1;
}
// === end ===

// === case: multi_var_block_comment_before_converted_name_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBeforeConvertedNameIsKeptSliceViolation {
	// about X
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

// === case: multi_var_block_comment_between_type_and_converted_first_name_is_kept ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentBetweenTypeAndConvertedFirstNameIsKeptSliceViolation {
	// the X alias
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
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentInPrefixIsPreservedInRebuildSliceViolation {
	private /* note */ static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_block_comment_inside_kept_rhs_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentInsideKeptRhsIsPreservedInRebuildSliceViolation {
	private static final int Y = Bar /* note */ . Y;
}
// === end ===

// === case: multi_var_block_comment_opened_after_semi_is_kept_in_rebuild ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentOpenedAfterSemiIsKeptInRebuildSliceViolation {
	private static final int Y = 1; /* kept for
		binary compat */
}
// === end ===

// === case: multi_var_block_comment_opened_after_semi_stays_after_deletion ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentOpenedAfterSemiStaysAfterDeletionSliceViolation {
	/* kept for
		binary compat */
}
// === end ===

// === case: multi_var_block_comment_with_line_comment_marker_in_content_does_not_bail ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarBlockCommentWithLineCommentMarkerInContentDoesNotBailSliceViolation {
	// x has // marker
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

// === case: multi_var_comment_on_decl_line_is_kept ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarCommentOnDeclLineIsKeptSliceViolation {
	// important note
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

// === case: multi_var_directive_comment_between_converted_names_kept_on_own_line ===
// imports: foo.Bar
// imports: foo.Foo
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarDirectiveCommentBetweenConvertedNamesKeptOnOwnLineSliceViolation {
	/* NOSONAR */
}
// === end ===

// === case: multi_var_directive_comment_in_converted_name_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarDirectiveCommentInConvertedNameSkippedSliceViolation {
	private static final int X /* NOSONAR */ = Foo.X, Y = 1;
}
// === end ===

// === case: multi_var_escaped_comment_end_skipped ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarEscapedCommentEndSkippedSliceViolation {
	private static final int X = Foo.X, /* first \u002a\u002f Z = 3, /* second */ Y = Foo.Y;
}
// === end ===

// === case: multi_var_four_variables_removes_last_variable ===
// imports: foo.Foo
// imports: static other.Other.A
// imports: static other.Other.B
// imports: static other.Other.C
// imports: static foo.Foo.D
class InputPreferStaticImportConstantMultiVarFourVariablesRemovesLastVariableSliceViolation {
	private static final int A = Foo.A, B = Foo.B, C = Foo.C;
}
// === end ===

// === case: multi_var_fqcn_removes_last_variable ===
// imports: static other.Other.X
// imports: static com.foo.Bar.Y
class InputPreferStaticImportConstantMultiVarFqcnRemovesLastVariableSliceViolation {
	private static final int X = com.foo.Foo.X;
}
// === end ===

// === case: multi_var_generic_type_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: java.util.Map
// imports: static other.Other.X
// imports: static foo.Bar.Y
class InputPreferStaticImportConstantMultiVarGenericTypeRemovesLastVariableSliceViolation {
	private static final Map<String, Integer> X = Foo.X;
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
	// stray /* in line comment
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