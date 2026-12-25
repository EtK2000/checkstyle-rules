package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: multi_var_partial_keep_with_separated_annotation_above ===
// imports: foo.Foo
// imports: static foo.Foo.B
class InputPreferStaticImportConstantMultiVarPartialKeepWithSeparatedAnnotationAboveSliceViolation {
	@Deprecated
	private static final int A = 0;
}
// === end ===

// === case: multi_var_qualified_annotation_on_decl_line_is_preserved_in_rebuild ===
// imports: static other.Other.Y
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarQualifiedAnnotationOnDeclLineIsPreservedInRebuildSliceViolation {
	@SuppressWarnings("unused")
	private static final int Y = Bar.Y;
}
// === end ===

// === case: multi_var_renamed_alias_member_declared_in_kept_initializer_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'B'
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedAliasMemberDeclaredInKeptInitializerReturnsRenameTargetSkipSliceViolation {
	private static final Object A = Foo.B, C = new Object() {
		final int B = 1;
	};
}
// === end ===

// === case: multi_var_renamed_alias_method_reference_qualified_by_declaring_class_in_kept_initializer_is_kept ===
// imports: foo.Base
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation extends Base {
	private static final IntSupplier C =
			InputPreferStaticImportConstantMultiVarRenamedAliasMethodReferenceQualifiedByDeclaringClassInKeptInitializerIsKeptSliceViolation::A;
}
// === end ===

// === case: multi_var_renamed_alias_on_last_variable_rewrites_usages ===
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarRenamedAliasOnLastVariableRewritesUsagesSliceViolation {
	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_rewrites_usages ===
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarRenamedAliasRewritesUsagesSliceViolation {
	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_renamed_alias_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Bar
class InputPreferStaticImportConstantMultiVarRenamedAliasShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X, Y = Bar.Y;

	int use() {
		final var RENAMED = 5;
		return RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_onto_kept_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantMultiVarRenamedOntoKeptSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int LIMIT = 5, MAX = Foo.LIMIT;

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
		final var Y = 1;
		return X + RENAMED + Y;
	}
}
// === end ===

// === case: multi_var_renamed_sibling_rewrites_sibling_usage ===
// imports: foo.Foo
// imports: static foo.Bar.Y
class InputPreferStaticImportConstantMultiVarRenamedSiblingRewritesSiblingUsageSliceViolation {
	private static final int X = Foo.X + 1;

	int use() {
		return X + Y;
	}
}
// === end ===

// === case: multi_var_text_block_closer_before_decl_partial_keep ===
class InputPreferStaticImportConstantMultiVarTextBlockCloserBeforeDeclPartialKeepSliceViolation {
	private static final int Y = 1;
	private static final String S = String.valueOf("""
			text
			""");
}
// === end ===

// === case: multi_var_two_aliases_different_members_rewrite_each_to_own_member ===
// imports: static foo.Foo.MAX
// imports: static foo.Foo.MIN
class InputPreferStaticImportConstantMultiVarTwoAliasesDifferentMembersRewriteEachToOwnMemberSliceViolation {
	int span() {
		return MAX - MIN;
	}
}
// === end ===

// === case: multi_var_two_aliases_qualified_usages_rewrite_each_to_own_member ===
// imports: static foo.Foo.MAX
// imports: static foo.Foo.MIN
class InputPreferStaticImportConstantMultiVarTwoAliasesQualifiedUsagesRewriteEachToOwnMemberSliceViolation {
	int span() {
		return MAX - MIN;
	}
}
// === end ===

// === case: multi_var_with_annotation_on_separated_line_above_does_not_misidentify_own_decl_as_shadow ===
// imports: static foo.Bar.Y
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultiVarWithAnnotationOnSeparatedLineAboveDoesNotMisidentifyOwnDeclAsShadowSliceViolation {
	int use() {
		return X + Y;
	}
}
// === end ===