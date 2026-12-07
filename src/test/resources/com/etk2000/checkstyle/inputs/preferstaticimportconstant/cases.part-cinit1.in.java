package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: cinit_alias_with_qualified_use_beside_same_named_parameter_keeps_qualified_use ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAliasWithQualifiedUseBesideSameNamedParameterKeepsQualifiedUseSliceViolation {
	private static final int MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	static {
		MAX = Foo.MAX;
	}

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: cinit_anonymous_class_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: java.util.Objects
class InputPreferStaticImportConstantCinitAnonymousClassCloserBeforeDeclOnSameLineSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	}); private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_assignment_after_block_comment_closing_on_its_line_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentAfterBlockCommentClosingOnItsLineKeepsCommentSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		/* alias for
		   the shared constant */ X = Foo.X;
		init();
	}
}
// === end ===

// === case: cinit_assignment_after_block_comment_closing_on_its_line_removes_block_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentAfterBlockCommentClosingOnItsLineRemovesBlockKeepsCommentSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		/* alias for
		   the shared constant */ X = Foo.X;
	}
}
// === end ===

// === case: cinit_assignment_block_comment_opened_after_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentBlockCommentOpenedAfterSemiReturnsCinitSkipSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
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
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		a();
		X = Foo.X; }
}
// === end ===

// === case: cinit_assignment_sharing_line_with_trailing_statement_keeps_statement ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentSharingLineWithTrailingStatementKeepsStatementSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X; int y = 0;
	}
}
// === end ===

// === case: cinit_assignment_spanning_multiple_lines_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentSpanningMultipleLinesReturnsCinitSkipSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X =
				Foo.X;
	}
}
// === end ===

// === case: cinit_assignment_with_closed_trailing_block_comment_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentWithClosedTrailingBlockCommentRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X; /* note */
	}
}
// === end ===

// === case: cinit_assignment_with_leading_assignment_statement_on_same_line_keeps_statement ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitAssignmentWithLeadingAssignmentStatementOnSameLineKeepsStatementSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		int y = 0; X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_block_comment_closing_on_decl_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithBlockCommentClosingOnDeclLineReturnsSkipSliceViolation {
	/* opens
	*/ private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_closer_line_keeps_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticCloserLineKeepsBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	/* close note */ }
}
// === end ===

// === case: cinit_blank_final_with_comment_on_static_opener_line_keeps_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithCommentOnStaticOpenerLineKeepsBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static { // open note
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_decl_after_static_block_on_same_line_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithDeclAfterStaticBlockOnSameLineRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	} private static final int Y = 0;
}
// === end ===

// === case: cinit_blank_final_with_decl_before_static_block_on_same_opener_line_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithDeclBeforeStaticBlockOnSameOpenerLineRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	private int Z = 7; static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_in_static_block_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentInStaticBlockRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		// alias of Foo.X
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_leading_comment_on_cinit_line_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithLeadingCommentOnCinitLineRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		/* lead */ X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_line_comment_above_assignment_and_statement_following_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithLineCommentAboveAssignmentAndStatementFollowingKeepsCommentSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static int y;
	static {
		// group
		X = Foo.X;
		y = 2;
	}
}
// === end ===

// === case: cinit_blank_final_with_qualified_assignment_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithQualifiedAssignmentIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		InputPreferStaticImportConstantCinitBlankFinalWithQualifiedAssignmentIsAutoFixedSliceViolation.X = Foo.X;
	}
}
// === end ===

// === case: cinit_blank_final_with_stray_semicolons_in_static_block_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithStraySemicolonsInStaticBlockIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		;
		X = Foo.X;
		;
	}
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_in_static_block_keeps_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentInStaticBlockKeepsBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
		// trailing note
	}
}
// === end ===

// === case: cinit_blank_final_with_trailing_comment_on_cinit_line_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlankFinalWithTrailingCommentOnCinitLineRemovesBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X; // trailing
	}
}
// === end ===

// === case: cinit_block_comment_before_static_on_its_line_deletes_comment_with_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlockCommentBeforeStaticOnItsLineDeletesCommentWithBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	/* init */ static {
		X = Foo.X;
	}
	private static final int Y = 5;
}
// === end ===

// === case: cinit_block_comment_straddling_into_annotation_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitBlockCommentStraddlingIntoAnnotationReturnsCinitSkipSliceViolation {
	/* note
	*/ @Deprecated
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_checkstyle_off_above_assignment_keeps_directive_and_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitCheckstyleOffAboveAssignmentKeepsDirectiveAndBlockSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		// CHECKSTYLE:OFF
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	static class A { private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		static {
			X = Foo.X;
		}
	}
}
// === end ===

// === case: cinit_default_package_bare_lhs_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitDefaultPackageBareLhsIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_field_block_comment_opened_after_semi_returns_cinit_skip ===
// skip-reason: cannot replace the split-assignment cinit alias: ambiguous match, mismatched qualifier, non-Class.IDENT RHS, or the file did not re-parse cleanly (remove both the field and the cinit assignment manually, then add the static import)
// imports: foo.Foo
class InputPreferStaticImportConstantCinitFieldBlockCommentOpenedAfterSemiReturnsCinitSkipSliceViolation {
	private static final int X; /* kept for binary compat, // violation: Replace 'X' alias of 'Foo.X' with a static import.
		see JDK-123 */
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_find_field_def_disambiguates_by_column_on_same_line_nested_classes ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitFindFieldDefDisambiguatesByColumnOnSameLineNestedClassesSliceViolation { static class A { private static final int X; static { X = Foo.X; } } static class B { private static final int X = 5; } } // violation: Replace 'X' alias of 'Foo.X' with a static import.
// === end ===

// === case: cinit_fqn_lhs_assignment_is_auto_fixed ===
// package: x
// imports: foo.Foo
class InputPreferStaticImportConstantCinitFqnLhsAssignmentIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		x.InputPreferStaticImportConstantCinitFqnLhsAssignmentIsAutoFixedSliceViolation.X = Foo.X;
	}
}
// === end ===

// === case: cinit_fqn_lhs_with_leading_non_assign_statement_is_auto_fixed ===
// package: x
// imports: foo.Foo
class InputPreferStaticImportConstantCinitFqnLhsWithLeadingNonAssignStatementIsAutoFixedSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		System.out.println();
		x.InputPreferStaticImportConstantCinitFqnLhsWithLeadingNonAssignStatementIsAutoFixedSliceViolation.X = Foo.X;
	}
}
// === end ===

// === case: cinit_inside_enum_body_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitInsideEnumBodyIsAutoFixedSliceViolation {
	enum E {
		A;
		private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

		static {
			X = Foo.X;
		}
	}
}
// === end ===

// === case: cinit_inside_record_body_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitInsideRecordBodyIsAutoFixedSliceViolation {
	record R(int x) {
		private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

		static {
			X = Foo.X;
		}
	}
}
// === end ===

// === case: cinit_inside_record_body_with_comment_heading_static_block_keeps_comment_in_body ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitInsideRecordBodyWithCommentHeadingStaticBlockKeepsCommentInBodySliceViolation {
	record R(int x) {
		private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		// keep in sync with Foo
		static {
			X = Foo.X;
		}
	}
}
// === end ===

// === case: cinit_inside_record_body_with_directive_between_field_and_static_block_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitInsideRecordBodyWithDirectiveBetweenFieldAndStaticBlockKeepsCommentSliceViolation {
	record R(int x) {
		private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		// @formatter:off
		static {
			X = Foo.X;
		}
	}
}
// === end ===

// === case: cinit_java_lang_implicit_import_is_auto_fixed ===
class InputPreferStaticImportConstantCinitJavaLangImplicitImportIsAutoFixedSliceViolation {
	private static final double X; // violation: Replace 'X' alias of 'Math.PI' with a static import.

	static {
		X = Math.PI;
	}
}
// === end ===

// === case: cinit_javadoc_above_field_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitJavadocAboveFieldDeletesCommentSliceViolation {
	/** Documents X. */
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_javadoc_above_removed_static_block_with_decl_after_on_same_line_deletes_javadoc ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitJavadocAboveRemovedStaticBlockWithDeclAfterOnSameLineDeletesJavadocSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	/** Resolved at class-init time. */
	static {
		X = Foo.X;
	} private static final int Y = 0;
}
// === end ===

// === case: cinit_javadoc_above_removed_static_block_with_member_following_deletes_javadoc ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitJavadocAboveRemovedStaticBlockWithMemberFollowingDeletesJavadocSliceViolation {
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	/** Resolved at class-init time. */
	static {
		X = Foo.X;
	}
	private static final int Y = 5;
}
// === end ===

// === case: cinit_leading_final_field_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLeadingFinalFieldBeforeDeclOnSameLineSliceViolation {
	final int z = 1; private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
}
// === end ===

// === case: cinit_line_comment_above_removed_static_block_above_field_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveRemovedStaticBlockAboveFieldKeepsCommentSliceViolation {
	// Resolved at class-init time.
	static {
		X = Foo.X;
	}
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: cinit_line_comment_above_removed_static_block_above_field_with_directive_between_keeps_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveRemovedStaticBlockAboveFieldWithDirectiveBetweenKeepsBothSliceViolation {
	// Resolved at class-init time.
	static {
		X = Foo.X;
	}
	// @formatter:off
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_next_member_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeNextMemberKeepsCommentSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
	}

	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comment_above_with_blank_before_removed_static_block_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveWithBlankBeforeRemovedStaticBlockKeepsCommentSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		X = Foo.X;
	}
	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comment_above_with_decl_after_adjacent_static_block_on_same_line_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveWithDeclAfterAdjacentStaticBlockOnSameLineKeepsCommentSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
	} private static final int Y = 0;
}
// === end ===

// === case: cinit_line_comment_above_with_kept_static_block_below_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveWithKeptStaticBlockBelowKeepsCommentSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
		System.out.println();
	}
}
// === end ===

// === case: cinit_line_comment_above_with_member_after_static_block_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentAboveWithMemberAfterStaticBlockIsKeptSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	static {
		X = Foo.X;
	}
	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_blank_after_keeps_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithBlankAfterKeepsBothSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	// Resolved at class-init time.
	static {
		X = Foo.X;
	}

	private static final int Y = 5;
}
// === end ===

// === case: cinit_line_comments_above_field_and_removed_static_block_with_member_following_keeps_both ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitLineCommentsAboveFieldAndRemovedStaticBlockWithMemberFollowingKeepsBothSliceViolation {
	// about X
	private static final int X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	// Resolved at class-init time.
	static {
		X = Foo.X;
	}
	private static final int Y = 5;
}
// === end ===

// === case: cinit_multi_declarator_alias_qualified_use_shadowed_by_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasQualifiedUseShadowedByLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int MAX, OTHER; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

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
	private static final int MAX, OTHER; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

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
	private static final int MAX, OTHER; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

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
	private static final int MAX, OTHER; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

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
class InputPreferStaticImportConstantCinitMultiDeclaratorAliasWithoutQualifiedUseBesideSameNamedParameterIsAutoFixedSliceViolation {
	private static final int MAX, OTHER; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	static {
		MAX = Foo.MAX;
		OTHER = 2;
	}

	int clamp(int MAX) {
		return MAX + OTHER;
	}
}
// === end ===

// === case: cinit_multi_declarator_block_comment_ending_in_brace_keeps_its_blank_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorBlockCommentEndingInBraceKeepsItsBlankLineSliceViolation {
	private static final int A, X, // violation: Replace 'X' alias of 'Foo.X' with a static import.
			Y; /* see {

	*/

	static {
		A = 2;
		X = Foo.X;
		Y = 1;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_before_last_name_is_carried ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeLastNameIsCarriedSliceViolation {
	private static final int X, /* c */ Y; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_before_semi_on_last_name_is_carried ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentBeforeSemiOnLastNameIsCarriedSliceViolation {
	private static final int X, Y /* c */; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_comment_in_kept_part_stays ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorCommentInKeptPartStaysSliceViolation {
	private static final int /* k */ X, Y; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_directive_comment_in_removed_span_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorDirectiveCommentInRemovedSpanSkippedSliceViolation {
	private static final int X, /* NOSONAR */ Y; // violation: Replace 'Y' alias of 'Foo.Y' with a static import.

	static {
		X = 2;
		Y = Foo.Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_line_comment_above_removed_static_block_keeps_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorLineCommentAboveRemovedStaticBlockKeepsCommentSliceViolation {
	private static final int X, Y; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	// Sets X.
	static {
		X = Foo.X;
	}

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX, LIMIT; // violation: Replace 'MAX' alias of 'Foo.LIMIT' with a static import.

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
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedRewritesUsagesSliceViolation {
	private static final int RENAMED, Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	static {
		RENAMED = Foo.X;
		Y = 2;
	}

	int use() {
		return RENAMED + Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_renamed_with_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantCinitMultiDeclaratorRenamedWithMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	private static final int RENAMED, Y; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	static {
		RENAMED = Foo.X;
		Y = 2;
	}

	IntSupplier use() {
		return Other::RENAMED;
	}

	int value() {
		return RENAMED + Y;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_comment_before_lhs_in_kept_block_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineCommentBeforeLhsInKeptBlockDeletesCommentSliceViolation {
	private static final int X, Y; static { /* from Foo */ X = Foo.X; Y = 2; } // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: cinit_multi_declarator_same_line_only_assignment_removes_static_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineOnlyAssignmentRemovesStaticBlockSliceViolation {
	private static final int X, Y; static { X = Foo.X; } // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		Y = 2;
	}
}
// === end ===

// === case: cinit_multi_declarator_same_line_renamed_onto_sibling_name_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'LIMIT'
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineRenamedOntoSiblingNameReturnsRenameTargetSkipSliceViolation {
	private static final int MAX, LIMIT; static { MAX = Foo.LIMIT; LIMIT = 5; } // violation: Replace 'MAX' alias of 'Foo.LIMIT' with a static import.
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_first_name_keeps_static_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnFirstNameKeepsStaticBlockSliceViolation {
	private static final int X, Y; static { X = Foo.X; Y = 2; } // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: cinit_multi_declarator_same_line_violation_on_later_name_keeps_static_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorSameLineViolationOnLaterNameKeepsStaticBlockSliceViolation {
	private static final int X, Y; static { Y = Foo.Y; X = 1; } // violation: Replace 'Y' alias of 'Foo.Y' with a static import.
}
// === end ===

// === case: cinit_multi_declarator_static_block_above_declaration_removes_block ===
// imports: foo.Foo
class InputPreferStaticImportConstantCinitMultiDeclaratorStaticBlockAboveDeclarationRemovesBlockSliceViolation {
	static {
		X = Foo.X;
	}

	private static final int X, Y; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	static {
		Y = 2;
	}
}
// === end ===