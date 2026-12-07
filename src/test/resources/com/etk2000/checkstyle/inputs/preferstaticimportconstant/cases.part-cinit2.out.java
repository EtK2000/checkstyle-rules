package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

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

// === case: cinit_multi_declarator_with_comment_in_removed_span_is_carried ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitMultiDeclaratorWithCommentInRemovedSpanIsCarriedSliceViolation {
	// first
	private static final int Y;

	static {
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

// === case: cinit_nested_class_with_a_same_name_field_and_its_own_static_block_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitNestedClassWithASameNameFieldAndItsOwnStaticBlockIsAutoFixedSliceViolation {

	static class Inner {
		private static final int X;

		static {
			if (Boolean.getBoolean("x"))
				X = 1;
			else
				X = 2;
		}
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

// === case: cinit_one_line_static_block_apart_from_decl_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitOneLineStaticBlockApartFromDeclRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_one_line_static_block_below_decl_removes_block ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitOneLineStaticBlockBelowDeclRemovesBlockSliceViolation {
}
// === end ===

// === case: cinit_one_line_static_block_with_second_statement_keeps_statement ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitOneLineStaticBlockWithSecondStatementKeepsStatementSliceViolation {

	static { a(); }
}
// === end ===

// === case: cinit_one_line_static_block_with_trailing_comment_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitOneLineStaticBlockWithTrailingCommentKeepsCommentSliceViolation {

	// note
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

// === case: cinit_same_line_decl_and_cinit_with_line_comment_above_and_closing_brace_keeps_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithLineCommentAboveAndClosingBraceKeepsCommentSliceViolation {
	int y;
	// about X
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