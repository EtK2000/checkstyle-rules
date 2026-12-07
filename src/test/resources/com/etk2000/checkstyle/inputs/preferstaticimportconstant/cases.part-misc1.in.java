package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: alias_inside_field_chunk_keeps_neighbors ===
// imports: foo.Foo
class InputPreferStaticImportConstantAliasInsideFieldChunkKeepsNeighborsSliceViolation {
	private static final int A = 1;
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Z = 2;

	int f() {
		return A + X + Z + Foo.OTHER;
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	IntUnaryOperator clamp() {
		return MAX -> Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_local_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByLocalReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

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
	private static final int MAX = Foo.MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	int clamp(int MAX) {
		return Math.min(MAX, Foo.MAX);
	}
}
// === end ===

// === case: alias_qualified_use_shadowed_by_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantAliasQualifiedUseShadowedByPatternVariableReturnsShadowSkipSliceViolation {
	private static final int MAX = Foo.MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	int clamp(Object value) {
		if (value instanceof Integer MAX)
			return Math.min(MAX, Foo.MAX);
		return 0;
	}
}
// === end ===

// === case: alias_without_qualified_use_beside_same_named_parameter_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantAliasWithoutQualifiedUseBesideSameNamedParameterIsAutoFixedSliceViolation {
	private static final int MAX = Foo.MAX; // violation: Replace 'MAX' alias of 'Foo.MAX' with a static import.

	int clamp(int MAX) {
		return MAX;
	}
}
// === end ===

// === case: annotated_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantAnnotatedAliasSliceViolation {
	@Deprecated
	private static final int ANNOTATED_ALIAS = AnchorClass.ANNOTATED_ALIAS; // violation: Replace 'ANNOTATED_ALIAS' alias of 'AnchorClass.ANNOTATED_ALIAS' with a static import.
}
// === end ===

// === case: annotation_arg_containing_equals_before_real_equals_honors_private ===
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationArgContainingEqualsBeforeRealEqualsHonorsPrivateSliceViolation {
	@SuppressWarnings(value = "rawtypes") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: annotation_arg_containing_private_string_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationArgContainingPrivateStringDoesNotMisidentifyVisibilitySliceViolation {
	@SuppressWarnings("private-key") static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: annotation_arg_unbalanced_paren_inside_string_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationArgUnbalancedParenInsideStringDoesNotMisidentifyVisibilitySliceViolation {
	@Description("foo) private bar(") static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: annotation_string_with_semicolon_and_paren_on_decl_line_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantAnnotationStringWithSemicolonAndParenOnDeclLineIsAutoFixedSliceViolation {
	@SuppressWarnings(";)") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: anonymous_class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantAnonymousClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	Object o = new Object() { private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		int y;
	};
}
// === end ===

// === case: anonymous_class_closer_before_decl_on_same_line ===
// imports: foo.Foo
// imports: java.util.Objects
class InputPreferStaticImportConstantAnonymousClassCloserBeforeDeclOnSameLineSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	}); private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: anonymous_class_closer_before_decl_with_wrapped_initializer ===
// imports: foo.Foo
// imports: java.util.Objects
class InputPreferStaticImportConstantAnonymousClassCloserBeforeDeclWithWrappedInitializerSliceViolation {
	private static final Object O = Objects.requireNonNull(new Object() {
	}); private static final int X = // violation: Replace 'X' alias of 'Foo.X' with a static import.
			Foo.X;
}
// === end ===

// === case: anonymous_class_field_initializer_closer_before_decl ===
// imports: foo.Foo
class InputPreferStaticImportConstantAnonymousClassFieldInitializerCloserBeforeDeclSliceViolation {
	private static final Object O = new Object() {
	}; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: array_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantArrayAliasSliceViolation {
	private static final int[] ARRAY_ALIAS = AnchorClass.ARRAY_ALIAS; // violation: Replace 'ARRAY_ALIAS' alias of 'AnchorClass.ARRAY_ALIAS' with a static import.
}
// === end ===

// === case: block_comment_straddling_into_multi_var_annotation_returns_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoMultiVarAnnotationReturnsSkipSliceViolation {
	/* note
	*/ @Deprecated
	private static final int A = 0, B = Foo.B; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: block_comment_straddling_into_multi_var_decl_returns_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoMultiVarDeclSliceViolation {
	/* note
	*/ private static final int A = 0, B = Foo.B; // violation: Replace 'B' alias of 'Foo.B' with a static import.
}
// === end ===

// === case: block_comment_straddling_into_separated_annotation_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantBlockCommentStraddlingIntoSeparatedAnnotationSliceViolation {
	/* note
	*/ @Deprecated

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: c_style_array_suffix_field_name_parses ===
// imports: foo.Foo
class InputPreferStaticImportConstantCStyleArraySuffixFieldNameParsesSliceViolation {
	private static final int X[][] = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: c_style_array_suffix_with_whitespace_parses ===
// imports: foo.Foo
class InputPreferStaticImportConstantCStyleArraySuffixWithWhitespaceParsesSliceViolation {
	private static final int X [] = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: canonical_alias_blank_above_only_deletes_line_only ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantCanonicalAliasBlankAboveOnlyDeletesLineOnlySliceViolation {
	private static final int A_BEFORE = 1;

	private static final int CANONICAL_BLANK_ABOVE = AnchorClass.X1; // violation: Replace 'CANONICAL_BLANK_ABOVE' alias of 'AnchorClass.X1' with a static import.
	private static final int Z_AFTER = 2;
}
// === end ===

// === case: canonical_alias_no_blanks_deletes_line_only ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantCanonicalAliasNoBlanksDeletesLineOnlySliceViolation {
	private static final int A_BEFORE = 1;
	private static final int CANONICAL_NO_BLANKS = AnchorClass.X2; // violation: Replace 'CANONICAL_NO_BLANKS' alias of 'AnchorClass.X2' with a static import.
	private static final int Z_AFTER = 2;
}
// === end ===

// === case: canonical_alias_with_surrounding_blanks_collapses_pair ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantCanonicalAliasWithSurroundingBlanksCollapsesPairSliceViolation {
	private static final int A_BEFORE = 1;

	private static final int CANONICAL_SURROUND = AnchorClass.X3; // violation: Replace 'CANONICAL_SURROUND' alias of 'AnchorClass.X3' with a static import.

	private static final int Z_AFTER = 2;
}
// === end ===

// === case: char_literal_in_method_body_is_preserved_during_rewrite ===
// imports: foo.Foo
class InputPreferStaticImportConstantCharLiteralInMethodBodyIsPreservedDuringRewriteSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		char q = '\''; return Foo.X;
	}
}
// === end ===

// === case: class_body_opened_and_closed_on_decl_line_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantClassBodyOpenedAndClosedOnDeclLineReturnsSkipSliceViolation {
	static class Holder { private static final int X = Foo.X; } // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: class_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantClassBodyOpenedBeforeDeclOnSameLineSliceViolation {
	static class Holder { private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		int y;
	}
}
// === end ===

// === case: class_body_opened_before_decl_with_trailing_comment_after_semi_splits ===
// imports: foo.Foo
class InputPreferStaticImportConstantClassBodyOpenedBeforeDeclWithTrailingCommentAfterSemiSplitsSliceViolation {
	static class Holder { private static final int X = Foo.X; // legacy alias // violation: Replace 'X' alias of 'Foo.X' with a static import.
		int y;
	}
}
// === end ===

// === case: class_field_with_stray_semicolon_sibling ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantClassFieldWithStraySemicolonSiblingSliceViolation {
	;
	private static final int CLASS_STRAY_SEMI = AnchorClass.CLASS_STRAY_SEMI; // violation: Replace 'CLASS_STRAY_SEMI' alias of 'AnchorClass.CLASS_STRAY_SEMI' with a static import.
}
// === end ===

// === case: comment_between_leading_code_and_decl_on_same_line_deletes_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantCommentBetweenLeadingCodeAndDeclOnSameLineDeletesCommentSliceViolation {
	int y; /** Documents X. */ private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: comment_closing_block_comment_opened_on_code_line_above_field_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantCommentClosingBlockCommentOpenedOnCodeLineAboveFieldIsKeptSliceViolation {
	int y; /* about y,
	 * continued */
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: comment_separated_by_blank_line_above_field_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantCommentSeparatedByBlankLineAboveFieldIsKeptSliceViolation {
	// unrelated

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	int y;
}
// === end ===

// === case: deeply_nested_dot_chain ===
class InputPreferStaticImportConstantDeeplyNestedDotChainSliceViolation {
	private static final int DEEPLY_NESTED_DOT_CHAIN = a0.a1.a2.a3.a4.a5.a6.a7.a8.a9.a10.a11.a12.a13.a14.a15.a16.a17.a18.a19.a20.a21.a22.a23.a24.a25.a26.a27.a28.a29.a30.a31.a32.a33.a34.a35.a36.a37.a38.a39.a40.a41.a42.a43.a44.a45.a46.a47.a48.a49; // violation: Replace 'DEEPLY_NESTED_DOT_CHAIN' alias of 'a0.a1.a2.a3.a4.a5.a6.a7.a8.a9.a10.a11.a12.a13.a14.a15.a16.a17.a18.a19.a20.a21.a22.a23.a24.a25.a26.a27.a28.a29.a30.a31.a32.a33.a34.a35.a36.a37.a38.a39.a40.a41.a42.a43.a44.a45.a46.a47.a48.a49' with a static import.
}
// === end ===

// === case: deeply_nested_parens_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantDeeplyNestedParensAliasSliceViolation {
	private static final int DEEPLY_NESTED_PARENS_ALIAS = (((AnchorClass.X23))); // violation: Replace 'DEEPLY_NESTED_PARENS_ALIAS' alias of 'AnchorClass.X23' with a static import.
}
// === end ===

// === case: enum_constant_body_opened_before_decl_on_same_line ===
// imports: foo.Foo
enum InputPreferStaticImportConstantEnumConstantBodyOpenedBeforeDeclOnSameLineSliceViolation {
	A { private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		int y;
	}
}
// === end ===

// === case: enum_constants_before_decl_on_same_line ===
// imports: foo.Foo
enum InputPreferStaticImportConstantEnumConstantsBeforeDeclOnSameLineSliceViolation {
	A, B; private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: enum_field ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldSliceViolation {
	enum InnerEnum {
		A;

		private static final int ENUM_FIELD = AnchorClass.ENUM_FIELD; // violation: Replace 'ENUM_FIELD' alias of 'AnchorClass.ENUM_FIELD' with a static import.
	}
}
// === end ===

// === case: enum_field_only_member ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldOnlyMemberSliceViolation {
	enum InnerEnum {
		;
		private static final int ENUM_ONLY_MEMBER = AnchorClass.ENUM_ONLY_MEMBER; // violation: Replace 'ENUM_ONLY_MEMBER' alias of 'AnchorClass.ENUM_ONLY_MEMBER' with a static import.
	}
}
// === end ===

// === case: enum_field_with_content_after_semi ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldWithContentAfterSemiSliceViolation {
	enum InnerEnum {
		A; /* note */
		private static final int ENUM_CONTENT_AFTER_SEMI = AnchorClass.ENUM_CONTENT_AFTER_SEMI; // violation: Replace 'ENUM_CONTENT_AFTER_SEMI' alias of 'AnchorClass.ENUM_CONTENT_AFTER_SEMI' with a static import.
	}
}
// === end ===

// === case: enum_field_with_multi_blank_before_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldWithMultiBlankBeforeSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A


		;
		private static final int ENUM_MULTI_BLANK_SEMI = AnchorClass.ENUM_MULTI_BLANK_SEMI; // violation: Replace 'ENUM_MULTI_BLANK_SEMI' alias of 'AnchorClass.ENUM_MULTI_BLANK_SEMI' with a static import.
	}
}
// === end ===

// === case: enum_field_with_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldWithSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A
		;
		private static final int ENUM_SEMI_OWN_LINE = AnchorClass.ENUM_SEMI_OWN_LINE; // violation: Replace 'ENUM_SEMI_OWN_LINE' alias of 'AnchorClass.ENUM_SEMI_OWN_LINE' with a static import.
	}
}
// === end ===

// === case: enum_field_with_single_blank_before_semi_on_own_line ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantEnumFieldWithSingleBlankBeforeSemiOnOwnLineSliceViolation {
	enum InnerEnum {
		A

		;
		private static final int ENUM_SINGLE_BLANK_SEMI = AnchorClass.ENUM_SINGLE_BLANK_SEMI; // violation: Replace 'ENUM_SINGLE_BLANK_SEMI' alias of 'AnchorClass.ENUM_SINGLE_BLANK_SEMI' with a static import.
	}
}
// === end ===

// === case: equals_inside_comment_before_real_equals_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantEqualsInsideCommentBeforeRealEqualsResolvesSliceViolation {
	private static final int X /* = note */ = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: explicit_import_wins_over_wildcard ===
// imports: other.Foo
// imports: wild.*
class InputPreferStaticImportConstantExplicitImportWinsOverWildcardSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: explicit_java_lang_import_overrides_whitelist ===
// imports: java.lang.Integer
class InputPreferStaticImportConstantExplicitJavaLangImportOverridesWhitelistSliceViolation {
	private static final int X = Integer.MAX_VALUE; // violation: Replace 'X' alias of 'Integer.MAX_VALUE' with a static import.
}
// === end ===

// === case: explicit_non_java_lang_integer_import_wins_over_whitelist ===
// imports: other.Integer
class InputPreferStaticImportConstantExplicitNonJavaLangIntegerImportWinsOverWhitelistSliceViolation {
	private static final int X = Integer.MAX_VALUE; // violation: Replace 'X' alias of 'Integer.MAX_VALUE' with a static import.
}
// === end ===

// === case: find_statement_end_accepts_trailing_block_comment ===
// imports: foo.Foo
class InputPreferStaticImportConstantFindStatementEndAcceptsTrailingBlockCommentSliceViolation {
	private static final int X = Foo.X; /* tail */ // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: find_statement_end_skips_block_comment_spanning_lines ===
// imports: foo.Foo
class InputPreferStaticImportConstantFindStatementEndSkipsBlockCommentSpanningLinesSliceViolation {
	private static final int X = /* multi-line // violation: Replace 'X' alias of 'Foo.X' with a static import.
		comment ; ignore */ Foo.X;
}
// === end ===

// === case: find_statement_end_skips_line_comment_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantFindStatementEndSkipsLineCommentOnSameLineSliceViolation {
	private static final int X = Foo.X; // a trailing line comment // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: find_statement_end_starts_in_block_comment_for_single_var_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantFindStatementEndStartsInBlockCommentForSingleVarReturnsSkipSliceViolation {
	/* opens
	*/ private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: fq_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantFqAliasSliceViolation {
	private static final int FQ_ALIAS = com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X15; // violation: Replace 'FQ_ALIAS' alias of 'com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X15' with a static import.
}
// === end ===

// === case: fq_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantFqCinitSliceViolation {
	private static final int FQ_CINIT; // violation: Replace 'FQ_CINIT' alias of 'com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X25' with a static import.

	static {
		FQ_CINIT = com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X25;
	}
}
// === end ===

// === case: fully_qualified_chain_usage_in_method_body_rewritten ===
class InputPreferStaticImportConstantFullyQualifiedChainUsageInMethodBodyRewrittenSliceViolation {
	private static final int X = pkg.Foo.X; // violation: Replace 'X' alias of 'pkg.Foo.X' with a static import.

	int use() {
		return pkg.Foo.X;
	}
}
// === end ===

// === case: fully_qualified_rhs_resolves_as_is ===
class InputPreferStaticImportConstantFullyQualifiedRhsResolvesAsIsSliceViolation {
	private static final int X = pkg.Foo.X; // violation: Replace 'X' alias of 'pkg.Foo.X' with a static import.
}
// === end ===

// === case: generic_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: java.util.List
class InputPreferStaticImportConstantGenericAliasSliceViolation {
	private static final List<String> GENERIC_ALIAS = AnchorClass.GENERIC_ALIAS; // violation: Replace 'GENERIC_ALIAS' alias of 'AnchorClass.GENERIC_ALIAS' with a static import.
}
// === end ===

// === case: import_inside_text_block_ignored_for_fqcn_resolution ===
// imports: com.fake.Foo
class InputPreferStaticImportConstantImportInsideTextBlockIgnoredForFqcnResolutionSliceViolation {
	String doc = """
		""";
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: import_line_with_leading_block_comment_resolves ===
// imports: /* legacy */ import foo.Foo;
class InputPreferStaticImportConstantImportLineWithLeadingBlockCommentResolvesSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: import_line_with_trailing_comment_resolves ===
// imports: import foo.Foo; // historical note
class InputPreferStaticImportConstantImportLineWithTrailingCommentResolvesSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: import_line_with_url_in_block_comment_resolves ===
// imports: import foo.Foo; /* see https://example.com */
class InputPreferStaticImportConstantImportLineWithUrlInBlockCommentResolvesSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: int_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantIntAliasSliceViolation {
	private static final int INT_ALIAS = AnchorClass.INT_ALIAS; // violation: Replace 'INT_ALIAS' alias of 'AnchorClass.INT_ALIAS' with a static import.
}
// === end ===

// === case: java_lang_implicit_import_resolves_for_simple_var ===
class InputPreferStaticImportConstantJavaLangImplicitImportResolvesForSimpleVarSliceViolation {
	private static final int X = Integer.MAX_VALUE; // violation: Replace 'X' alias of 'Integer.MAX_VALUE' with a static import.
}
// === end ===

// === case: java_lang_whitelist_wins_over_single_wildcard_fallback ===
// imports: other.*
class InputPreferStaticImportConstantJavaLangWhitelistWinsOverSingleWildcardFallbackSliceViolation {
	private static final double X = Math.PI; // violation: Replace 'X' alias of 'Math.PI' with a static import.
}
// === end ===

// === case: javadoc_above_annotation_above_field_deletes_comment_and_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantJavadocAboveAnnotationAboveFieldDeletesCommentAndAnnotationSliceViolation {
	/** Documents X. */
	@Deprecated
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: javadoc_above_wrapped_annotation_closing_on_decl_line_deletes_comment_and_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantJavadocAboveWrappedAnnotationClosingOnDeclLineDeletesCommentAndAnnotationSliceViolation {
	/** Documents X. */
	@SuppressWarnings(
			"unused") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: line_comment_above_annotation_above_field_keeps_comment_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantLineCommentAboveAnnotationAboveFieldKeepsCommentDeletesAnnotationSliceViolation {
	// documents X
	@Deprecated
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: lowercase_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantLowercaseAliasSliceViolation {
	private static final int lowercase_alias = AnchorClass.X7; // violation: Replace 'lowercase_alias' alias of 'AnchorClass.X7' with a static import.
}
// === end ===

// === case: lowercase_local_field_name_rewritten_to_uppercase_constant_name ===
// imports: foo.Foo
class InputPreferStaticImportConstantLowercaseLocalFieldNameRewrittenToUppercaseConstantNameSliceViolation {
	private static final int max = Foo.MAX; // violation: Replace 'max' alias of 'Foo.MAX' with a static import.

	int use() {
		return max;
	}
}
// === end ===

// === case: marker_annotation_on_same_line_as_private_fixer_succeeds ===
// imports: foo.Foo
class InputPreferStaticImportConstantMarkerAnnotationOnSameLineAsPrivateFixerSucceedsSliceViolation {
	@Deprecated private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: method_closer_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantMethodCloserBeforeDeclOnSameLineSliceViolation {
	void f() {
	} private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: modifier_before_wrapped_annotation_closing_on_decl_line_deletes_declaration ===
// imports: foo.Foo
class InputPreferStaticImportConstantModifierBeforeWrappedAnnotationClosingOnDeclLineDeletesDeclarationSliceViolation {
	private @SuppressWarnings(
			"unused") static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: modifiers_on_own_line_above_type_and_name_returns_multi_var_skip ===
// skip-reason: cannot replace the alias: the multi-variable declaration contains content that cannot be safely rebuilt, typically a // comment (remove the comment or split the declaration, then re-run)
// imports: foo.Foo
class InputPreferStaticImportConstantModifiersOnOwnLineAboveTypeAndNameReturnsMultiVarSkipSliceViolation {
	private static final
	int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multiple_annotations_on_same_line_fixer_succeeds ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultipleAnnotationsOnSameLineFixerSucceedsSliceViolation {
	@Deprecated @SuppressWarnings("unused") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multiple_qualified_usages_on_same_line_all_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultipleQualifiedUsagesOnSameLineAllRewrittenSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		return Foo.X + Foo.X;
	}
}
// === end ===

// === case: multiple_separated_annotations_above_delete_all_annotation_lines ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultipleSeparatedAnnotationsAboveSliceViolation {
	@Deprecated
	@SuppressWarnings("unused")

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multiple_usage_lines_with_intermediate_line_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantMultipleUsageLinesWithIntermediateLinePreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int a() {
		return Foo.X;
	}

	int b() {
		return Foo.X;
	}
}
// === end ===

// === case: multiple_wildcards_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.*
// imports: bar.*
class InputPreferStaticImportConstantMultipleWildcardsReturnsSkipSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: multivar_fq ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantFqSliceViolation {
	private static final int FQ_A = com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X11, // violation: Replace 'FQ_A' alias of 'com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X11' with a static import.
			FQ_B = com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X12; // violation: Replace 'FQ_B' alias of 'com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X12' with a static import.
}
// === end ===

// === case: multivar_map ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: java.util.Map
class InputPreferStaticImportConstantMapSliceViolation {
	private static final Map<String, Integer> MAP_A = AnchorClass.X13, // violation: Replace 'MAP_A' alias of 'AnchorClass.X13' with a static import.
			MAP_B = AnchorClass.X14; // violation: Replace 'MAP_B' alias of 'AnchorClass.X14' with a static import.
}
// === end ===

// === case: multivar_mixed ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMixedSliceViolation {
	private static final int MIXED_A = 0,
			MIXED_B = AnchorClass.X5; // violation: Replace 'MIXED_B' alias of 'AnchorClass.X5' with a static import.
}
// === end ===

// === case: multivar_multi ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantMultiSliceViolation {
	private static final int MULTI_A = AnchorClass.X3, // violation: Replace 'MULTI_A' alias of 'AnchorClass.X3' with a static import.
			MULTI_B = AnchorClass.X4; // violation: Replace 'MULTI_B' alias of 'AnchorClass.X4' with a static import.
}
// === end ===

// === case: multivar_paren ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantParenSliceViolation {
	private static final int PAREN_A = (AnchorClass.X9), // violation: Replace 'PAREN_A' alias of 'AnchorClass.X9' with a static import.
			PAREN_B = (AnchorClass.X10); // violation: Replace 'PAREN_B' alias of 'AnchorClass.X10' with a static import.
}
// === end ===

// === case: multivar_tri ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantTriSliceViolation {
	private static final int TRI_A = AnchorClass.X6, // violation: Replace 'TRI_A' alias of 'AnchorClass.X6' with a static import.
			TRI_B = AnchorClass.X7, // violation: Replace 'TRI_B' alias of 'AnchorClass.X7' with a static import.
			TRI_C = AnchorClass.X8; // violation: Replace 'TRI_C' alias of 'AnchorClass.X8' with a static import.
}
// === end ===

// === case: nested_annotation_arg_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantNestedAnnotationArgDoesNotMisidentifyVisibilitySliceViolation {
	@MyAnno(@Other("private")) static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: nested_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantNestedCinitSliceViolation {
	private static final int NESTED_CINIT; // violation: Replace 'NESTED_CINIT' alias of 'AnchorClass.Inner.X16' with a static import.

	static {
		NESTED_CINIT = AnchorClass.Inner.X16;
	}
}
// === end ===

// === case: nested_class ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantNestedClassSliceViolation {
	static class NestedClass {
		private static final int NESTED = AnchorClass.NESTED; // violation: Replace 'NESTED' alias of 'AnchorClass.NESTED' with a static import.
	}
}
// === end ===

// === case: nested_class_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantNestedClassAliasSliceViolation {
	private static final int NESTED_CLASS_ALIAS = AnchorClass.Inner.X16; // violation: Replace 'NESTED_CLASS_ALIAS' alias of 'AnchorClass.Inner.X16' with a static import.
}
// === end ===

// === case: nested_class_chain_usage_in_method_body_rewritten ===
// imports: foo.Outer
class InputPreferStaticImportConstantNestedClassChainUsageInMethodBodyRewrittenSliceViolation {
	private static final int X = Outer.Inner.X; // violation: Replace 'X' alias of 'Outer.Inner.X' with a static import.

	int use() {
		return Outer.Inner.X;
	}
}
// === end ===

// === case: nested_class_rhs_resolves_via_simple_class ===
// imports: foo.Outer
class InputPreferStaticImportConstantNestedClassRhsResolvesViaSimpleClassSliceViolation {
	private static final int X = Outer.Inner.X; // violation: Replace 'X' alias of 'Outer.Inner.X' with a static import.
}
// === end ===

// === case: nested_type_import_resolves_to_full_path ===
// imports: foo.Bar.Inner
class InputPreferStaticImportConstantNestedTypeImportResolvesToFullPathSliceViolation {
	private static final int X = Inner.X; // violation: Replace 'X' alias of 'Inner.X' with a static import.
}
// === end ===

// === case: no_method_body_usage_deletes_field_only ===
// imports: foo.Foo
class InputPreferStaticImportConstantNoMethodBodyUsageDeletesFieldOnlySliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		return 0;
	}
}
// === end ===

// === case: non_conflicting_static_import_succeeds ===
// imports: foo.Foo
// imports: static other.Bar.Y
class InputPreferStaticImportConstantNonConflictingStaticImportSucceedsSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: other_suppress_key ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantOtherSuppressKeySliceViolation {
	@SuppressWarnings("unused")
	private static final int OTHER_SUPPRESS_KEY = AnchorClass.OTHER_SUPPRESS_KEY; // violation: Replace 'OTHER_SUPPRESS_KEY' alias of 'AnchorClass.OTHER_SUPPRESS_KEY' with a static import.
}
// === end ===

// === case: package_private_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPackagePrivateAliasReturnsVisibilitySkipSliceViolation {
	static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: package_private_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantPackagePrivateRenamedAliasReturnsVisibilitySkipSliceViolation {
	static final int PACKAGE_PRIVATE_ALIAS = AnchorClass.X1; // violation: Replace 'PACKAGE_PRIVATE_ALIAS' alias of 'AnchorClass.X1' with a static import.
}
// === end ===

// === case: paren_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantParenCinitSliceViolation {
	private static final int PAREN_CINIT; // violation: Replace 'PAREN_CINIT' alias of 'AnchorClass.X23' with a static import.

	static {
		PAREN_CINIT = (AnchorClass.X23);
	}
}
// === end ===

// === case: parenthesized_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantParenthesizedAliasSliceViolation {
	private static final int PARENTHESIZED_ALIAS = (AnchorClass.X11); // violation: Replace 'PARENTHESIZED_ALIAS' alias of 'AnchorClass.X11' with a static import.
}
// === end ===

// === case: private_inside_comment_does_not_misidentify_visibility ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPrivateInsideCommentDoesNotMisidentifyVisibilitySliceViolation {
	public /* private */ static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: private_modifier_on_own_line_above_decl_deletes_declaration ===
// imports: foo.Foo
class InputPreferStaticImportConstantPrivateModifierOnOwnLineAboveDeclDeletesDeclarationSliceViolation {
	private
	static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: protected_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantProtectedAliasReturnsVisibilitySkipSliceViolation {
	protected static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: protected_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantProtectedRenamedAliasReturnsVisibilitySkipSliceViolation {
	protected static final int PROTECTED_ALIAS = AnchorClass.X2; // violation: Replace 'PROTECTED_ALIAS' alias of 'AnchorClass.X2' with a static import.
}
// === end ===