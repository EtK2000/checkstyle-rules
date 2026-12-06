package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: multi_var_multi_line_block_comment_above_decl_does_not_confuse_mask ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
class InputPreferStaticImportConstantMultiVarMultiLineBlockCommentAboveDeclDoesNotConfuseMaskSliceViolation {
	/* block
	   comment with """ markers */
	private static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_non_private_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarNonPrivateReturnsVisibilitySkipSliceViolation {
	static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_on_continuation_line_removes_continuation_variable ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.X
class InputPreferStaticImportConstantMultiVarOnContinuationLineRemovesContinuationVariableSliceViolation {
	private static final int X = Foo.X,
			Y = Bar.Y; // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_partial_keep_with_javadoc_above_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarPartialKeepWithJavadocAboveKeepsCommentSliceViolation {
	/** Documents X and Y. */
	private static final int X = Foo.X, Y = 1; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_partial_keep_with_separated_annotation_above ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarPartialKeepWithSeparatedAnnotationAboveSliceViolation {
	@Deprecated

	private static final int A = 0, B = Foo.B; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_private_modifier_on_own_line_above_decl_partial_keep ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarPrivateModifierOnOwnLineAboveDeclPartialKeepSliceViolation {
	private
	static final int A = 0, B = Foo.B; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_qualified_annotation_on_decl_line_is_preserved_in_rebuild ===
// imports: foo.Foo
// imports: foo.Bar
// imports: static other.Other.Y
class InputPreferStaticImportConstantMultiVarQualifiedAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
	@java.lang.SuppressWarnings("unused") private static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_range_directive_pair_between_converted_names_kept_in_order ===
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRangeDirectivePairBetweenConvertedNamesKeptInOrderSliceViolation {
	private static final int X = Foo.X, /* CHECKSTYLE:OFF */ Y = Bar.Y /* CHECKSTYLE:ON */; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_rebuild_keeps_trailing_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRebuildKeepsTrailingCommentSliceViolation {
	private static final int X = Foo.X, Y = 1; // note // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_after_wrapped_ternary_question_in_kept_initializer_rewrites_it ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasAfterWrappedTernaryQuestionInKeptInitializerRewritesItSliceViolation {
	private static final boolean FLAG = true;
	private static final int A = Foo.B, C = FLAG ? // violation: Replace 'A' alias of 'Foo.B' with a static import.
			A : 2;
}
// === end ===

// === case: multi_var_renamed_alias_in_block_comment_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasInBlockCommentInKeptInitializerIsNotRewrittenSliceViolation {
	private static final int A = Foo.B, C = /* A */ A + 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_in_multi_line_block_comment_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasInMultiLineBlockCommentInKeptInitializerIsNotRewrittenSliceViolation {
	private static final int A = Foo.B, C = /* A // violation: Replace 'A' alias of 'Foo.B' with a static import.
			A */ A + 1;
}
// === end ===

// === case: multi_var_renamed_alias_in_string_literal_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasInStringLiteralInKeptInitializerIsNotRewrittenSliceViolation {
	private static final String A = Foo.B, C = "A" + A; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_in_text_block_in_kept_initializer_is_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasInTextBlockInKeptInitializerIsNotRewrittenSliceViolation {
	private static final String A = Foo.B, C = """
			A
			""" + A; // violation@opener: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_label_in_kept_initializer_lambda_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasLabelInKeptInitializerLambdaIsPreservedSliceViolation {
	private static final Runnable A = Foo.B, C = () -> { // violation: Replace 'A' alias of 'Foo.B' with a static import.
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
	private static final Object A = Foo.B, C = new Object() { final int B = 1; }; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_member_used_bare_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'PI'
// imports: foo.Foo
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantMultiVarRenamedAliasMemberUsedBareReturnsRenameTargetSkipSliceViolation {
	private static final double RENAMED = Foo.PI, TAU = 2; // violation: Replace 'RENAMED' alias of 'Foo.PI' with a static import.

	double area(double r) {
		return PI * r * r + RENAMED + TAU;
	}
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_after_supplementary_name_in_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceAfterSupplementaryNameInKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier A = Foo.B, 𝑪 = Other::A; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	private static final int A = Foo.B, C = 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.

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
	private static final IntSupplier A = Foo.B, C = self()::A; // violation: Replace 'A' alias of 'Foo.B' with a static import.

	private static InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnExpressionInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation self() {
		return null;
	}

	int A() {
		return 0;
	}
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_in_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassInKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier A = Foo.B, C = Other::A; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_in_wrapped_kept_initializer_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassInWrappedKeptInitializerIsKeptSliceViolation {
	private static final IntSupplier A = Foo.B, // violation: Replace 'A' alias of 'Foo.B' with a static import.
			C = Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_on_other_class_with_initializer_on_next_line_is_kept ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceOnOtherClassWithInitializerOnNextLineIsKeptSliceViolation {
	private static final IntSupplier A = Foo.B, C = // violation: Replace 'A' alias of 'Foo.B' with a static import.
			Other::A;
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_qualified_by_declaring_class_in_kept_initializer_is_kept ===
// imports: foo.Base
// imports: foo.Foo
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation extends Base {
	private static final IntSupplier A = Foo.B, C = InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation::A; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_named_like_enum_switch_case_label_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Mode
class InputPreferStaticImportConstantMultiVarRenamedAliasNamedLikeEnumSwitchCaseLabelReturnsShadowSkipSliceViolation {
	private static final int LIMIT = Foo.MAX, OTHER = 2; // violation: Replace 'LIMIT' alias of 'Foo.MAX' with a static import.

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
class InputPreferStaticImportConstantMultiVarRenamedAliasOnLastVariableRewritesUsagesSliceViolation {
	private static final int X = Foo.X, RENAMED = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'RENAMED' alias of 'Bar.Y' with a static import.

	int use() {
		return X + RENAMED;
	}
}
// === end ===

// === case: multi_var_renamed_alias_qualified_by_source_class_in_kept_initializer_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedBySourceClassInKeptInitializerIsAutoFixedSliceViolation {
	private static final int A = Foo.B, C = Foo.A + 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_qualified_in_kept_initializer_returns_qualified_reference_skip ===
// skip-reason: cannot replace the alias: a variable kept in its declaration refers to 'A' through a qualifier, which the static import cannot replace
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation {
	private static final int A = Foo.B, C = InputPreferStaticImportConstantMultiVarRenamedAliasQualifiedInKeptInitializerReturnsQualifiedReferenceSkipSliceViolation.A + 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_referenced_beside_longer_identifier_in_kept_initializer_rewrites_whole_name_only ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedBesideLongerIdentifierInKeptInitializerRewritesWholeNameOnlySliceViolation {
	private static final int AA = 1;
	private static final int A = Foo.B, C = AA + A; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_referenced_in_kept_initializer_rewrites_it ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedInKeptInitializerRewritesItSliceViolation {
	private static final int A = Foo.B, C = A + 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_referenced_in_wrapped_kept_initializer_rewrites_it ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasReferencedInWrappedKeptInitializerRewritesItSliceViolation {
	private static final int A = Foo.B, C = A // violation: Replace 'A' alias of 'Foo.B' with a static import.
			+ A;
}
// === end ===

// === case: multi_var_renamed_alias_rewrites_usages ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedAliasRewritesUsagesSliceViolation {
	private static final int RENAMED = Foo.X, Y = Bar.Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.

	int use() {
		return RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_lambda_parameter_in_kept_initializer_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByLambdaParameterInKeptInitializerReturnsShadowSkipSliceViolation {
	private static final IntUnaryOperator A = Foo.B, C = A -> A + 1; // violation: Replace 'A' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X, Y = Bar.Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.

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
	private static final int RENAMED = Foo.X, Y = Bar.Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.

	static class Inner {
		int RENAMED;
	}
}
// === end ===

// === case: multi_var_renamed_onto_kept_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedOntoKeptSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX = Foo.LIMIT, LIMIT = 5; // violation: Replace 'MAX' alias of 'Foo.LIMIT' with a static import.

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
	private static final int X = Foo.X, RENAMED = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'RENAMED' alias of 'Bar.Y' with a static import.

	int use() {
		final int Y = 1;
		return X + RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_sibling_rewrites_sibling_usage ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedSiblingRewritesSiblingUsageSliceViolation {
	private static final int X = Foo.X + 1, RENAMED = Bar.Y; // violation: Replace 'RENAMED' alias of 'Bar.Y' with a static import.

	int use() {
		return X + RENAMED;
	}
}
// === end ===

// === case: multi_var_sibling_member_name_collides_returns_conflict_skip ===
// skip-reason: cannot add the static import: the file already statically imports a different constant with the same name
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarSiblingMemberNameCollidesReturnsConflictSkipSliceViolation {
	private static final int A = Foo.MAX, B = Bar.MAX; // violation: Replace 'A' alias of 'Foo.MAX' with a static import. // violation: Replace 'B' alias of 'Bar.MAX' with a static import.
}
// === end ===

// === case: multi_var_single_line_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarSingleLineRemovesLastVariableSliceViolation {
	private static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_string_literal_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarStringLiteralInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object X = Foo.X, Y = "hello"; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_string_literal_with_comma_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarStringLiteralWithCommaInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object X = Foo.X, Y = "hello, world"; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_string_literal_with_escaped_quote_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarStringLiteralWithEscapedQuoteInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object X = Foo.X, Y = "a\"b"; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_string_literal_with_semicolon_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarStringLiteralWithSemicolonInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object X = Foo.X, Y = "a;b"; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_string_literal_with_slash_star_above_decl_does_not_confuse_block_comment_mask ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarStringLiteralWithSlashStarAboveDeclDoesNotConfuseBlockCommentMaskSliceViolation {
	String S = "has /* marker";
	private static final int X = Foo.X, // violation: Replace 'X' alias of 'Foo.X' with a static import.
			Y = Bar.Y; // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_supplementary_char_kept_name_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarSupplementaryCharKeptNameIsPreservedInRebuildSliceViolation {
	private static final int 𝑨 = 1, B = Foo.B; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_supplementary_char_kept_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarSupplementaryCharKeptSiblingIsPreservedInRebuildSliceViolation {
	private static final int A = Foo.A, 𝑩 = 1; // violation: Replace 'A' alias of 'Foo.A' with a static import.
}
// === end ===

// === case: multi_var_text_block_closer_before_decl_partial_keep ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTextBlockCloserBeforeDeclPartialKeepSliceViolation {
	private static final String S = String.valueOf("""
			text
			"""); private static final int X = Foo.X, Y = 1; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_text_block_closes_and_continues_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTextBlockClosesAndContinuesOnSameLineSliceViolation {
	private static final String S = """
		hello
		""", Y = Foo.Y; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.
}
// === end ===

// === case: multi_var_text_block_in_first_variable_preserved_when_alias_is_second ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTextBlockInFirstVariablePreservedWhenAliasIsSecondSliceViolation {
	private static final String S = """
		text
		""",
		Y = Foo.Y; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.
}
// === end ===

// === case: multi_var_text_block_in_sibling_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiVarTextBlockInSiblingSliceViolation {
	private static final Object TB_SIBLING_ALIAS = AnchorClass.X1, TB_SIBLING_BLOCK = """
			a;b,c
			"""; // violation@opener: Replace 'TB_SIBLING_ALIAS' alias of 'AnchorClass.X1' with a static import.
}
// === end ===

// === case: multi_var_text_block_with_backslash_escape_in_content_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiVarTextBlockWithBackslashEscapeInContentSliceViolation {
	private static final Object TB_BACKSLASH_ALIAS = AnchorClass.X2, TB_BACKSLASH_BLOCK = """
		a\\nb
		"""; // violation@opener: Replace 'TB_BACKSLASH_ALIAS' alias of 'AnchorClass.X2' with a static import.
}
// === end ===

// === case: multi_var_text_block_with_final_keyword_in_content_does_not_confuse_find_declaration_start ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTextBlockWithFinalKeywordInContentDoesNotConfuseFindDeclarationStartSliceViolation {
	private static final String DOC = """
		public static final int Z = 0;
		""";
	private static final int A = Foo.A, B = Foo.B; // violation: Replace 'A' alias of 'Foo.A' with a static import. // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_text_block_with_internal_quotes_in_sibling_is_preserved_in_rebuild ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiVarTextBlockWithInternalQuotesInSiblingSliceViolation {
	private static final Object TB_QUOTES_ALIAS = AnchorClass.X3, TB_QUOTES_BLOCK = """
			he said "hello".
			"""; // violation@opener: Replace 'TB_QUOTES_ALIAS' alias of 'AnchorClass.X3' with a static import.
}
// === end ===

// === case: multi_var_text_block_with_line_comment_marker_in_content_does_not_bail ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiVarTextBlockWithLineCommentMarkerInContentSliceViolation {
	private static final Object TB_MARKER_ALIAS = AnchorClass.X4, TB_MARKER_BLOCK = """
		code with // marker
		"""; // violation@opener: Replace 'TB_MARKER_ALIAS' alias of 'AnchorClass.X4' with a static import.
}
// === end ===

// === case: multi_var_three_variables_on_last_continuation_line_removes_last_variable ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarThreeVariablesOnLastContinuationLineRemovesLastVariableSliceViolation {
	private static final int A = Foo.A, // violation: Replace 'A' alias of 'Foo.A' with a static import.
			B = Foo.B, // violation: Replace 'B' alias of 'Foo.B' with a static import.
			C = Foo.C; // violation: Replace 'C' alias of 'Foo.C' with a static import.
}
// === end ===

// === case: multi_var_three_variables_removes_last_variable ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarThreeVariablesRemovesLastVariableSliceViolation {
	private static final int A = Foo.A, B = Foo.B, C = Foo.C; // violation: Replace 'A' alias of 'Foo.A' with a static import. // violation: Replace 'B' alias of 'Foo.B' with a static import. // violation: Replace 'C' alias of 'Foo.C' with a static import.
}
// === end ===

// === case: multi_var_trailing_block_comment_after_semi_is_kept ===
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTrailingBlockCommentAfterSemiIsKeptSliceViolation {
	private static final int X = Foo.X, Y = Bar.Y; /* note */ // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_two_aliases_different_members_rewrite_each_to_own_member ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTwoAliasesDifferentMembersRewriteEachToOwnMemberSliceViolation {
	private static final int LO = Foo.MIN, HI = Foo.MAX; // violation: Replace 'LO' alias of 'Foo.MIN' with a static import. // violation: Replace 'HI' alias of 'Foo.MAX' with a static import.

	int span() {
		return HI - LO;
	}
}
// === end ===

// === case: multi_var_two_aliases_qualified_usages_rewrite_each_to_own_member ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTwoAliasesQualifiedUsagesRewriteEachToOwnMemberSliceViolation {
	private static final int LO = Foo.MIN, HI = Foo.MAX; // violation: Replace 'LO' alias of 'Foo.MIN' with a static import. // violation: Replace 'HI' alias of 'Foo.MAX' with a static import.

	int span() {
		return Foo.MAX - Foo.MIN;
	}
}
// === end ===

// === case: multi_var_two_kept_siblings_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarTwoKeptSiblingsRebuildSliceViolation {
	private static final int A = 0, B = Foo.B, C = 1; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: multi_var_two_line_block_comment_above_decl_start ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarTwoLineBlockCommentAboveDeclStartSliceViolation {
	private static final int X = Foo.X, /* line 1 // violation: Replace 'X' alias of 'Foo.X' with a static import.
		line 2 */
			Y = Bar.Y; // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_two_line_block_directive_between_converted_names_kept_as_written ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarTwoLineBlockDirectiveBetweenConvertedNamesKeptAsWrittenSliceViolation {
	private static final int X = Foo.X, /* NOSONAR: kept for // violation: Replace 'X' alias of 'Foo.X' with a static import.
		binary compat */
			Y = Bar.Y; // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_unrenamed_sibling_qualified_use_shadowed_by_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarUnrenamedSiblingQualifiedUseShadowedByParameterReturnsShadowSkipSliceViolation {
	private static final int A = Foo.B, MAX = Foo.MAX; // violation: Replace 'A' alias of 'Foo.B' with a static import. // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX) + A;
	}
}
// === end ===

// === case: multi_var_url_in_string_literal_in_sibling_is_preserved_in_rebuild ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarUrlInStringLiteralInSiblingIsPreservedInRebuildSliceViolation {
	private static final Object X = Foo.X, Y = "https://example.com"; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_var_with_annotation_on_separated_line_above_does_not_misidentify_own_decl_as_shadow ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarWithAnnotationOnSeparatedLineAboveDoesNotMisidentifyOwnDeclAsShadowSliceViolation {
	@SuppressWarnings("unused")

	private static final int RENAMED = Foo.X, Y = Bar.Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.

	int use() {
		return RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_with_block_comment_closing_on_decl_line_does_not_confuse_find_declaration_start ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarWithBlockCommentClosingOnDeclLineDoesNotConfuseFindDeclarationStartSliceViolation {
	/* opens block
	*/ private static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_with_parens_removes_last_variable ===
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarWithParensRemovesLastVariableSliceViolation {
	private static final int X = (Foo.X), Y = (Bar.Y); // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_wrapped_annotation_closing_on_decl_line_all_aliases ===
// imports: foo.Bar
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarWrappedAnnotationClosingOnDeclLineAllAliasesSliceViolation {
	@SuppressWarnings(
			"unused") private static final int X = Foo.X, Y = Bar.Y; // violation: Replace 'X' alias of 'Foo.X' with a static import. // violation: Replace 'Y' alias of 'Bar.Y' with a static import.
}
// === end ===

// === case: multi_var_wrapped_annotation_closing_on_decl_line_partial_keep ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarWrappedAnnotationClosingOnDeclLinePartialKeepSliceViolation {
	@SuppressWarnings(
			"unused") private static final int X = Foo.X, Y = 1; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multi_wildcard ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
// imports: java.util.*
class InputPreferStaticImportConstantMultipleWildcardImportsFireFromCheckSliceViolation {
	private static final int MULTI_WILDCARD_X = AnchorClass.MULTI_WILDCARD_X; // violation: Replace 'MULTI_WILDCARD_X' alias of 'AnchorClass.MULTI_WILDCARD_X' with a static import.
}
// === end ===