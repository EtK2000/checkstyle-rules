package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: alias_inside_field_chunk_keeps_neighbors ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantAliasInsideFieldChunkKeepsNeighborsSliceViolation {
	private static final int A = 1;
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

// === case: line_comment_above_annotation_above_field_keeps_comment_deletes_annotation ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantLineCommentAboveAnnotationAboveFieldKeepsCommentDeletesAnnotationSliceViolation {
	// documents X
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

// === case: package_private_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPackagePrivateAliasReturnsVisibilitySkipSliceViolation {
	static final int X = Foo.X;
}
// === end ===

// === case: package_private_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantPackagePrivateRenamedAliasReturnsVisibilitySkipSliceViolation {
	static final int PACKAGE_PRIVATE_ALIAS = AnchorClass.X1;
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

// === case: protected_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantProtectedAliasReturnsVisibilitySkipSliceViolation {
	protected static final int X = Foo.X;
}
// === end ===

// === case: protected_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantProtectedRenamedAliasReturnsVisibilitySkipSliceViolation {
	protected static final int PROTECTED_ALIAS = AnchorClass.X2;
}
// === end ===