package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: cinit_multi_declarator_wrapped_later_name_with_same_line_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorWrappedLaterNameWithSameLineStaticBlockReturnsCinitSkipSliceViolation {
	private static final int A = 1;

	private static final int Y;
	static { Y = Foo.Y; }
}
// === end ===

// === case: cinit_multi_line_annotated_field_with_trailing_statement_after_field_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
class InputPreferStaticImportConstantCinitMultiLineAnnotatedFieldWithTrailingStatementAfterFieldSemiReturnsCinitSkipSliceViolation {
	private int Y;
}
// === end ===

// === case: cinit_nested_class_with_a_same_name_field_and_its_own_static_block_is_auto_fixed ===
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

// === case: cinit_renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantCinitRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	IntSupplier use() {
		return Other::RENAMED;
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
		final var RENAMED = 5;
		return RENAMED;
	}
}
// === end ===

// === case: cinit_renamed_with_bare_local_usage_rewrites_to_constant ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithBareLocalUsageRewritesToConstantSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: cinit_renamed_with_qualified_local_usage_rewrites_to_constant ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCinitRenamedWithQualifiedLocalUsageRewritesToConstantSliceViolation {
	int use() {
		return X + X;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_after_record_header ===
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitAfterRecordHeaderSliceViolation {
	record R(int a) {}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_block_comment_opened_after_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitBlockCommentOpenedAfterStaticBlockReturnsCinitSkipSliceViolation {
	int y;
	private static final int X;
	static { X = Foo.X; } /* note
		more */
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_alias_shadowed_by_local_in_kept_static_block_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedAliasShadowedByLocalInKeptStaticBlockReturnsShadowSkipSliceViolation {
	private static final int MAX;
	static {
		MAX = Foo.LIMIT;
		final var MAX = 2;
		use(MAX);
	}

	static void use(int value) {
		System.out.println(value);
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_alias_shadowed_by_local_later_on_line_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedAliasShadowedByLocalLaterOnLineReturnsShadowSkipSliceViolation {
	private static final int MAX;
	static { MAX = Foo.LIMIT; }
	int use() {
		final var MAX = 1;
		return MAX;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_onto_field_later_on_line_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedOntoFieldLaterOnLineReturnsRenameTargetSkipSliceViolation {
	private static final int MAX;
	static { MAX = Foo.LIMIT; }
	private static final int LIMIT = 5;

	int use() {
		return MAX;
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_onto_local_in_kept_static_block_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedOntoLocalInKeptStaticBlockReturnsRenameTargetSkipSliceViolation {
	private static final int MAX;
	static {
		MAX = Foo.LIMIT;
		final var LIMIT = 2;
		use(MAX);
	}

	static void use(int value) {
		System.out.println(value);
	}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_target_collides_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedTargetCollidesReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED;
	static { RENAMED = Foo.X; }
	int X() { return 0; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_method_reference_member_later_on_line_is_not_rewritten ===
// imports: static foo.Foo.X
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitRenamedWithMethodReferenceMemberLaterOnLineIsNotRewrittenSliceViolation {
	IntSupplier use() { return Other::RENAMED; }
	int value() { return X; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_renamed_with_method_reference_member_on_other_line_is_not_rewritten ===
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

// === case: cinit_same_line_decl_and_cinit_with_annotation_on_prior_line_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithAnnotationOnPriorLineReturnsCinitSkipSliceViolation {
	@SuppressWarnings("unused")
	private static final int X;
	static { X = Foo.X; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_equals_in_annotation_arg_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithEqualsInAnnotationArgReturnsCinitSkipSliceViolation {
	@SuppressWarnings("unused")
	private static final int X;
	static { X = Foo.X; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_extra_statement_in_static_block_keeps_block ===
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithExtraStatementInStaticBlockKeepsBlockSliceViolation {  static {  final var y = 0; } }
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_javadoc_above_and_kept_static_block_keeps_comment ===
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithJavadocAboveAndKeptStaticBlockKeepsCommentSliceViolation {
	int y;
	/** Documents X. */
	static {  final var z = 0; }
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_multi_line_static_block_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithMultiLineStaticBlockReturnsCinitSkipSliceViolation {
	private static final int X;
	static { X = Foo.X;
}
}
// === end ===

// === case: cinit_same_line_decl_and_cinit_with_trailing_formatter_off_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitSameLineDeclAndCinitWithTrailingFormatterOffReturnsCinitSkipSliceViolation {
	int y;
	private static final int X;
	static { X = Foo.X; } // @formatter:off
}
// === end ===

// === case: cinit_same_line_text_block_closer_before_decl_keeps_static_block_at_member_indent ===
class InputPreferStaticImportConstantCinitSameLineTextBlockCloserBeforeDeclKeepsStaticBlockAtMemberIndentSliceViolation {
	private static final String S = String.valueOf("""
			text
			""");
	static {  final var z = 0; }
}
// === end ===

// === case: cinit_with_leading_non_assign_statement_is_auto_fixed ===
class InputPreferStaticImportConstantCinitWithLeadingNonAssignStatementIsAutoFixedSliceViolation {
	static {
		System.out.println();
	}
}
// === end ===

// === case: cinit_with_sibling_fields_between_field_and_cinit_preserves_them ===
class InputPreferStaticImportConstantCinitWithSiblingFieldsBetweenFieldAndCinitPreservesThemSliceViolation {
	private int other1, other2;
}
// === end ===

// === case: cinit_with_text_block_sibling_field_preserves_content ===
class InputPreferStaticImportConstantCinitWithTextBlockSiblingFieldPreservesContentSliceViolation {
	private static final String DOC = """
			X = Bar.X
			""";
}
// === end ===