package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: multi_statement_on_alias_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
class InputPreferStaticImportConstantMultiStatementOnAliasLineReturnsSkipSliceViolation {
	int leftover = 7;
}
// === end ===

// === case: multi_var_alias_in_anonymous_class_qualified_by_enclosing_class_in_kept_initializer_is_auto_fixed ===
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasInAnonymousClassQualifiedByEnclosingClassInKeptInitializerIsAutoFixedSliceViolation {
	static final int A = 1;
	static final Object HOLDER = new Object() {
		private static final int C =
				InputPreferStaticImportConstantMultiVarAliasInAnonymousClassQualifiedByEnclosingClassInKeptInitializerIsAutoFixedSliceViolation.A + 1;
	};
}
// === end ===

// === case: multi_var_alias_qualified_by_enclosing_outer_class_in_kept_initializer_is_auto_fixed ===
// imports: static foo.Foo.A
class InputPreferStaticImportConstantMultiVarAliasQualifiedByEnclosingOuterClassInKeptInitializerIsAutoFixedSliceViolation {
	static class Inner {
		private static final int C =
				InputPreferStaticImportConstantMultiVarAliasQualifiedByEnclosingOuterClassInKeptInitializerIsAutoFixedSliceViolation.A + 1;
	}

	static final int A = 1;
}
// === end ===

// === case: multi_var_all_aliases_with_javadoc_above_and_usages_deletes_comment ===
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithJavadocAboveAndUsagesDeletesCommentSliceViolation {
	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_all_aliases_with_usages_and_own_line_annotation ===
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarAllAliasesWithUsagesAndOwnLineAnnotationSliceViolation {
	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_annotation_on_decl_line_is_preserved_in_rebuild ===
// imports: static other.Other.Y
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
	@Deprecated
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_annotation_on_first_line_multi_line_is_preserved_in_rebuild ===
// imports: static other.Other.X
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarAnnotationOnFirstLineMultiLineIsPreservedInRebuildSliceViolation {
	@Deprecated
	private static final int X = Foo.X;
}
// === end ===

// === case: multi_var_annotation_with_body_on_decl_line_is_preserved_in_rebuild ===
// imports: static other.Other.Y
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarAnnotationWithBodyOnDeclLineIsPreservedInRebuildSliceViolation {
	@SuppressWarnings("unused")
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_annotation_with_internal_comma_and_equals_is_preserved_in_rebuild ===
// imports: static other.Other.Y
// imports: foo.Bar
@interface Ann {
	int a();
	int b();
}
class InputPreferStaticImportConstantMultiVarAnnotationWithInternalCommaAndEqualsIsPreservedInRebuildSliceViolation {
	@Ann(a = 1, b = 2)
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_blank_final_alias_before_initialized_name_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
class InputPreferStaticImportConstantMultiVarBlankFinalAliasBeforeInitializedNameReturnsSkipSliceViolation {
	private static final int A = 1;
}
// === end ===

// === case: multi_var_c_style_array_suffix_on_kept_name_is_preserved_in_rebuild ===
class InputPreferStaticImportConstantMultiVarCStyleArraySuffixOnKeptNameIsPreservedInRebuildSliceViolation {
	private static final int[] A = {1};
}
// === end ===

// === case: multi_var_conflicting_first_alias_is_kept ===
// imports: static other.Other.X
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarConflictingFirstAliasIsKeptSliceViolation {
	private static final int X = Foo.X;
}
// === end ===

// === case: multi_var_conflicting_sibling_is_kept ===
// imports: static other.Other.Y
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarConflictingSiblingIsKeptSliceViolation {
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_converted_sibling_named_like_renamed_member_is_auto_fixed ===
// imports: static foo.Foo.LIMIT
class InputPreferStaticImportConstantMultiVarConvertedSiblingNamedLikeRenamedMemberIsAutoFixedSliceViolation {
	int use() {
		return LIMIT + LIMIT;
	}
}
// === end ===

// === case: multi_var_initialized_name_before_blank_final_alias_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
class InputPreferStaticImportConstantMultiVarInitializedNameBeforeBlankFinalAliasReturnsMultiVarSkipSliceViolation {
	private static final int A = 1;
}
// === end ===

// === case: multi_var_mixed_initialized_and_blank_final_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
class InputPreferStaticImportConstantMultiVarMixedInitializedAndBlankFinalReturnsMultiVarSkipSliceViolation {
	private static final int B;

	static {
		B = 2;
	}
}
// === end ===