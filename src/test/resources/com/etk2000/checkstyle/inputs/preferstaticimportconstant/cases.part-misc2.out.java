package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: public_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPublicAliasReturnsVisibilitySkipSliceViolation {
	public static final int X = Foo.X;
}
// === end ===

// === case: public_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantPublicRenamedAliasReturnsVisibilitySkipSliceViolation {
	public static final int PUBLIC_ALIAS = AnchorClass.X3;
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

// === case: same_file_nested_type_beside_a_wildcard_import_not_reported ===
// imports: java.util.*
class InputPreferStaticImportConstantSameFileNestedTypeBesideAWildcardImportNotReportedSliceViolation {
	enum Mode {
		A
	}

	static final Mode FIRST = Mode.A;
}
// === end ===

// === case: same_file_nested_type_chain_not_reported ===
class InputPreferStaticImportConstantSameFileNestedTypeChainNotReportedSliceViolation {
	static class Integer {
		static class Box {
			static final int MAX = 1;
		}
	}

	private static final int X = Integer.Box.MAX;
}
// === end ===

// === case: same_file_nested_type_named_like_a_java_lang_class_not_reported ===
class InputPreferStaticImportConstantSameFileNestedTypeNamedLikeAJavaLangClassNotReportedSliceViolation {
	enum Error {
		A
	}

	static final Error FIRST = Error.A;
}
// === end ===

// === case: same_file_top_level_type_named_like_a_java_lang_class_not_reported ===
class InputPreferStaticImportConstantSameFileTopLevelTypeNamedLikeAJavaLangClassNotReportedSliceViolation {
	static final Error FIRST = Error.A;
}

enum Error {
	A
}
// === end ===

// === case: same_file_type_with_another_name_is_auto_fixed ===
// imports: static java.lang.Integer.MAX_VALUE
class InputPreferStaticImportConstantSameFileTypeWithAnotherNameIsAutoFixedSliceViolation {
	enum Mode {
		A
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

// === case: single_var_escaped_comment_end_after_the_class_brace_skips_fix ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarEscapedCommentEndAfterTheClassBraceSkipsFixSliceViolation {
	static class Holder { private static final int X = /* first \u002a\u002f -5 + /* second */ Foo.X;
		int y;
	}
}
// === end ===

// === case: single_var_escaped_comment_end_skips_fix ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarEscapedCommentEndSkipsFixSliceViolation {
	private static final int X = /* first \u002a\u002f -5 + /* second */ Foo.X;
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