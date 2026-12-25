package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: public_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantPublicAliasReturnsVisibilitySkipSliceViolation {
	public static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: public_renamed_alias_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantPublicRenamedAliasReturnsVisibilitySkipSliceViolation {
	public static final int PUBLIC_ALIAS = AnchorClass.X3; // violation: Replace 'PUBLIC_ALIAS' alias of 'AnchorClass.X3' with a static import.
}
// === end ===

// === case: qualified_cinit ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantQualifiedCinitSliceViolation {
	private static final int QUALIFIED_CINIT; // violation: Replace 'QUALIFIED_CINIT' alias of 'AnchorClass.X26' with a static import.

	static {
		InputPreferStaticImportConstantQualifiedCinitSliceViolation.QUALIFIED_CINIT = AnchorClass.X26;
	}
}
// === end ===

// === case: qualified_usage_before_field_decl_is_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageBeforeFieldDeclIsRewrittenSliceViolation {
	int use() {
		return Foo.X;
	}

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: qualified_usage_inside_block_comment_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentIsPreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	/** See {@link Foo#X} for details. */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_block_comment_spanning_lines_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentSpanningLinesIsPreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	/*
	 * mentions Foo.X here
	 */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_line_comment_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideLineCommentIsPreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		return 0; // see Foo.X above
	}
}
// === end ===

// === case: qualified_usage_inside_string_literal_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideStringLiteralIsPreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	String use() {
		return "Foo.X";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideTextBlockIsPreservedSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	String use() {
		return """
			does Foo.X stuff
			""";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_with_backslash_escape_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideTextBlockWithBackslashEscapeIsPreservedSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	String use() {
		return """
			RENAMED \"escaped\" and Foo.X stuff
			""";
	}
	int val() { return RENAMED; }
}
// === end ===

// === case: qualified_usage_preceded_by_dot_on_different_object_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsagePrecededByDotOnDifferentObjectNotRewrittenSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use(Other other) {
		return Foo.X + other.Foo.X;
	}
}
// === end ===

// === case: qualified_usage_with_longer_suffix_is_not_rewritten ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageWithLongerSuffixIsNotRewrittenSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		return Foo.X + Foo.XLong;
	}
}
// === end ===

// === case: record_body_opened_before_decl_on_same_line_collapses_to_empty_body ===
// imports: foo.Foo
class InputPreferStaticImportConstantRecordBodyOpenedBeforeDeclOnSameLineCollapsesToEmptyBodySliceViolation {
	record R(int a) { private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	}
}
// === end ===

// === case: record_field ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantRecordFieldSliceViolation {
	record InnerRecord(int x) {
		private static final int RECORD_FIELD = AnchorClass.RECORD_FIELD; // violation: Replace 'RECORD_FIELD' alias of 'AnchorClass.RECORD_FIELD' with a static import.
	}
}
// === end ===

// === case: record_field_with_javadoc_above_collapses_to_empty_body ===
// imports: foo.Foo
class InputPreferStaticImportConstantRecordFieldWithJavadocAboveCollapsesToEmptyBodySliceViolation {
	record InnerRecord(int x) {
		/** Documents X. */
		private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	}
}
// === end ===

// === case: record_field_with_kept_directive_comment_above_is_not_collapsed ===
// imports: foo.Foo
class InputPreferStaticImportConstantRecordFieldWithKeptDirectiveCommentAboveIsNotCollapsedSliceViolation {
	record InnerRecord(int x) {
		// CHECKSTYLE:OFF
		private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	}
}
// === end ===

// === case: record_field_with_lcurly_line_content ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantRecordFieldWithLcurlyLineContentSliceViolation {
	record InnerRecord(int x) { /* note */
		private static final int RECORD_LCURLY_CONTENT = AnchorClass.RECORD_LCURLY_CONTENT; // violation: Replace 'RECORD_LCURLY_CONTENT' alias of 'AnchorClass.RECORD_LCURLY_CONTENT' with a static import.
	}
}
// === end ===

// === case: record_field_with_rcurly_line_content ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantRecordFieldWithRcurlyLineContentSliceViolation {
	record InnerRecord(int x) {
		private static final int RECORD_RCURLY_CONTENT = AnchorClass.RECORD_RCURLY_CONTENT; // violation: Replace 'RECORD_RCURLY_CONTENT' alias of 'AnchorClass.RECORD_RCURLY_CONTENT' with a static import.
	/* note */ }
}
// === end ===

// === case: record_field_with_stray_semicolon_sibling ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantRecordFieldWithStraySemicolonSiblingSliceViolation {
	record InnerRecord(int x) {
		;
		private static final int RECORD_STRAY_SEMI = AnchorClass.RECORD_STRAY_SEMI; // violation: Replace 'RECORD_STRAY_SEMI' alias of 'AnchorClass.RECORD_STRAY_SEMI' with a static import.
	}
}
// === end ===

// === case: rename_target_collides_in_multi_var_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantRenameTargetCollidesInMultiVarSkipsFixSliceViolation {
	private static final int A = Foo.A, RENAMED = Foo.X; // violation: Replace 'A' alias of 'Foo.A' with a static import. // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	static class X {}
}
// === end ===

// === case: rhs_comment_between_class_and_dot_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantRhsCommentBetweenClassAndDotResolvesSliceViolation {
	private static final int X = Foo /* mid */ . X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: rhs_fivefold_nested_parens_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantRhsFivefoldNestedParensResolvesSliceViolation {
	private static final int X = (((((Foo.X))))); // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: rhs_nested_parens_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantRhsNestedParensResolvesSliceViolation {
	private static final int X = ((Foo.X)); // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: rhs_parenthesized_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantRhsParenthesizedResolvesSliceViolation {
	private static final int X = (Foo.X); // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: rhs_triple_nested_parens_resolves ===
// imports: foo.Foo
class InputPreferStaticImportConstantRhsTripleNestedParensResolvesSliceViolation {
	private static final int X = (((Foo.X))); // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: same_class_static_import_already_present_does_not_conflict ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSameClassStaticImportAlreadyPresentDoesNotConflictSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: same_class_used_in_field_and_qualified_method_body_rewrites_usage ===
// imports: foo.Foo
class InputPreferStaticImportConstantSameClassUsedInFieldAndQualifiedMethodBodyRewritesUsageSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.

	int use() {
		return Foo.X;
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
class InputPreferStaticImportConstantSameFileTypeWithAnotherNameIsAutoFixedSliceViolation {
	enum Mode {
		A
	}

	private static final int X = Integer.MAX_VALUE; // violation: Replace 'X' alias of 'Integer.MAX_VALUE' with a static import.
}
// === end ===

// === case: same_package ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
class InputPreferStaticImportConstantSamePackageResolvableFiresSliceViolation {
	private static final int MAX = InputPreferStaticImportConstantSamePackageHelper.MAX; // violation: Replace 'MAX' alias of 'InputPreferStaticImportConstantSamePackageHelper.MAX' with a static import.
}
// === end ===

// === case: separated_annotation_above_non_renamed_deletes_annotation_too ===
// imports: foo.Foo
class InputPreferStaticImportConstantSeparatedAnnotationAboveNonRenamedSliceViolation {
	@SuppressWarnings("unused")

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: separated_annotation_above_non_renamed_with_qualified_usage_rewrites ===
// imports: foo.Foo
class InputPreferStaticImportConstantSeparatedAnnotationAboveNonRenamedWithUsageSliceViolation {
	@SuppressWarnings("unused")

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	int use() {
		return Foo.X;
	}
}
// === end ===

// === case: separated_annotation_with_trailing_line_comment_above_deletes_all ===
// imports: foo.Foo
class InputPreferStaticImportConstantSeparatedAnnotationWithTrailingLineCommentAboveSliceViolation {
	@SuppressWarnings("unused") // keep

	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: shadowing_annotation_type_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingAnnotationTypeWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	@interface X {}
}
// === end ===

// === case: shadowing_array_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingArrayTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		int[] RENAMED = new int[5];
	}
}
// === end ===

// === case: shadowing_catch_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a catch parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingCatchParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		try {} catch (Exception RENAMED) {}
	}
}
// === end ===

// === case: shadowing_constructor_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a constructor parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingConstructorParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	InputPreferStaticImportConstantShadowingConstructorParameterSkipsFixSliceViolation(int RENAMED) {}
}
// === end ===

// === case: shadowing_enum_constant_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingEnumConstantWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	enum E { X }
}
// === end ===

// === case: shadowing_for_each_var_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a for-each variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingForEachVarSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use(int[] arr) {
		for (var RENAMED : arr) {}
	}
}
// === end ===

// === case: shadowing_for_init_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a for-loop variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingForInitSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		for (int RENAMED = 0; RENAMED < 10; ++RENAMED) {}
	}
}
// === end ===

// === case: shadowing_generic_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		Map<String, Integer> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_lambda_multi_param_without_types_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLambdaMultiParamWithoutTypesSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		do2((a, RENAMED) -> RENAMED + 1);
	}
}
// === end ===

// === case: shadowing_lambda_single_param_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLambdaSingleParamSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		java.util.stream.Stream.of(1).map(RENAMED -> RENAMED + 1);
	}
}
// === end ===

// === case: shadowing_local_declaration_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingLocalDeclarationSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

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
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int X() { return 0; }
}
// === end ===

// === case: shadowing_nested_class_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedClassWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	static class X {}
}
// === end ===

// === case: shadowing_nested_enum_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedEnumWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	enum X { A }
}
// === end ===

// === case: shadowing_nested_field_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a field with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedFieldWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	static class Inner {
		int RENAMED;
	}
}
// === end ===

// === case: shadowing_nested_generic_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() {
		Map<String, List<Integer>> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_nested_interface_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedInterfaceWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	interface X {}
}
// === end ===

// === case: shadowing_nested_record_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingNestedRecordWithSameNameSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	record X(int n) {}
}
// === end ===

// === case: shadowing_parameter_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a method parameter elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingParameterSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(int RENAMED) {
		return RENAMED;
	}
}
// === end ===

// === case: shadowing_reference_type_local_skips_fix ===
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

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
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	void use() throws Exception {
		try (java.io.Closeable RENAMED = null) {}
	}
}
// === end ===

// === case: shadowing_type_parameter_with_same_name_skips_fix ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'X'
// imports: foo.Foo
class InputPreferStaticImportConstantShadowingTypeParameterWithSameNameSkipsFixSliceViolation<X> {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: single_var_block_comment_opened_after_semi_returns_skip ===
// skip-reason: cannot replace the alias: the initializer is not a SimpleClass.IDENT alias or its FQCN cannot be resolved
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarBlockCommentOpenedAfterSemiReturnsSkipSliceViolation {
	private static final int X = Foo.X; /* kept for binary compat, // violation: Replace 'X' alias of 'Foo.X' with a static import.
		see JDK-123 */
}
// === end ===

// === case: single_var_escaped_comment_end_after_the_class_brace_skips_fix ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarEscapedCommentEndAfterTheClassBraceSkipsFixSliceViolation {
	static class Holder { private static final int X = /* first \u002a\u002f -5 + /* second */ Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
		int y;
	}
}
// === end ===

// === case: single_var_escaped_comment_end_skips_fix ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarEscapedCommentEndSkipsFixSliceViolation {
	private static final int X = /* first \u002a\u002f -5 + /* second */ Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: single_var_with_annotation_arg_containing_comma_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarWithAnnotationArgContainingCommaIsNotMisidentifiedAsMultiVarSliceViolation {
	@SuppressWarnings({"a", "b"}) private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: single_var_with_comment_containing_comma_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
class InputPreferStaticImportConstantSingleVarWithCommentContainingCommaIsNotMisidentifiedAsMultiVarSliceViolation {
	private static final int /* note, see also Foo */ X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: single_var_with_generic_type_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: java.util.Map
class InputPreferStaticImportConstantSingleVarWithGenericTypeIsNotMisidentifiedAsMultiVarSliceViolation {
	private static final Map<String, Integer> X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: single_var_with_three_arg_generic_type_is_not_misidentified_as_multi_var ===
// imports: foo.Foo
// imports: java.util.function.BiFunction
class InputPreferStaticImportConstantSingleVarWithThreeArgGenericTypeIsNotMisidentifiedAsMultiVarSliceViolation {
	private static final BiFunction<Integer, Integer, Integer> X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: split_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantSplitAliasSliceViolation {
	private static final int SPLIT_ALIAS; // violation: Replace 'SPLIT_ALIAS' alias of 'AnchorClass.X24' with a static import.

	static {
		SPLIT_ALIAS = AnchorClass.X24;
	}
}
// === end ===

// === case: stacked_annotations_first_wrapped_closing_on_decl_line_deletes_annotations ===
// imports: foo.Foo
class InputPreferStaticImportConstantStackedAnnotationsFirstWrappedClosingOnDeclLineDeletesAnnotationsSliceViolation {
	@SuppressWarnings(
			"unused") @Deprecated private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: static_import_inside_text_block_ignored_for_conflict_detection ===
// imports: foo.Foo
class InputPreferStaticImportConstantStaticImportInsideTextBlockIgnoredForConflictDetectionSliceViolation {
	String doc = """
		import static other.X;
		""";
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: string_alias ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
class InputPreferStaticImportConstantStringAliasSliceViolation {
	private static final String STRING_ALIAS = AnchorClass.STRING_ALIAS; // violation: Replace 'STRING_ALIAS' alias of 'AnchorClass.STRING_ALIAS' with a static import.
}
// === end ===

// === case: supplementary_char_alias_name_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantSupplementaryCharAliasNameIsAutoFixedSliceViolation {
	private static final int 𝑿 = Foo.𝑿; // violation: Replace '𝑿' alias of 'Foo.𝑿' with a static import.
}
// === end ===

// === case: supplementary_char_alias_name_renamed_rewrites_usages ===
// imports: foo.Foo
class InputPreferStaticImportConstantSupplementaryCharAliasNameRenamedRewritesUsagesSliceViolation {
	private static final int 𝑿 = Foo.X; // violation: Replace '𝑿' alias of 'Foo.X' with a static import.
	int use() {
		return 𝑿;
	}
}
// === end ===

// === case: supplementary_char_annotation_name_with_equals_in_argument_is_auto_fixed ===
// imports: foo.Foo
class InputPreferStaticImportConstantSupplementaryCharAnnotationNameWithEqualsInArgumentIsAutoFixedSliceViolation {
	@interface 𝑨 {
		String v();
	}

	@𝑨(v = "a=b") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
	private static final int Y = 5;
}
// === end ===

// === case: switch_case_at_column_zero_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantSwitchCaseAtColumnZeroReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(int k) {
		switch (k) {
case RENAMED:
			return 1;
		default:
			return 0;
		}
	}
}
// === end ===

// === case: switch_case_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantSwitchCaseReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(int k) {
		switch (k) {
			case RENAMED:
				return 1;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: ternary_block_comment_between_question_and_ident_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantTernaryBlockCommentBetweenQuestionAndIdentReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(boolean flag) {
		return flag ? /* note */ RENAMED : 0;
	}
}
// === end ===

// === case: ternary_multi_line_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantTernaryMultiLineReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(boolean flag) {
		return flag
				? RENAMED
				: 0;
	}
}
// === end ===

// === case: ternary_no_whitespace_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantTernaryNoWhitespaceReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(boolean flag) {
		return flag?RENAMED:0;
	}
}
// === end ===

// === case: ternary_reference_renamed_field ===
// imports: foo.Foo
class InputPreferStaticImportConstantTernaryReferenceRenamedFieldSliceViolation {
	private static final int RENAMED = Foo.X; // violation: Replace 'RENAMED' alias of 'Foo.X' with a static import.

	int use(boolean flag) {
		return flag ? RENAMED : 0;
	}
}
// === end ===

// === case: text_block_closer_before_decl_on_same_line ===
// imports: foo.Foo
class InputPreferStaticImportConstantTextBlockCloserBeforeDeclOnSameLineSliceViolation {
	private static final String S = String.valueOf("""
			text
			"""); private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: trailing_comment_on_leading_code_line_above_field_is_kept ===
// imports: foo.Foo
class InputPreferStaticImportConstantTrailingCommentOnLeadingCodeLineAboveFieldIsKeptSliceViolation {
	int y; // about y
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wildcard ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.*
class InputPreferStaticImportConstantWildcardImportResolvesAndFiresSliceViolation {
	private static final int WILDCARD_X = AnchorClass.WILDCARD_X; // violation: Replace 'WILDCARD_X' alias of 'AnchorClass.WILDCARD_X' with a static import.
}
// === end ===

// === case: wildcard_before_explicit_still_picks_explicit ===
// imports: wild.*
// imports: other.Foo
class InputPreferStaticImportConstantWildcardBeforeExplicitStillPicksExplicitSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wildcard_import_fallback ===
// imports: foo.*
class InputPreferStaticImportConstantWildcardImportFallbackSliceViolation {
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wrapped_annotation_closed_above_decl_line_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantWrappedAnnotationClosedAboveDeclLineDeletesAnnotationSliceViolation {
	@SuppressWarnings(
			"unused")
	private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wrapped_annotation_closing_on_decl_line_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantWrappedAnnotationClosingOnDeclLineDeletesAnnotationSliceViolation {
	@SuppressWarnings(
			"unused") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wrapped_annotation_closing_on_decl_line_with_wrapped_initializer_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantWrappedAnnotationClosingOnDeclLineWithWrappedInitializerDeletesAnnotationSliceViolation {
	@SuppressWarnings(
			"unused") private static final int X = // violation: Replace 'X' alias of 'Foo.X' with a static import.
					Foo.X;
}
// === end ===

// === case: wrapped_annotation_paren_alone_on_decl_line_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantWrappedAnnotationParenAloneOnDeclLineDeletesAnnotationSliceViolation {
	@SuppressWarnings(
			"unused"
	) private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===

// === case: wrapped_annotation_with_equals_closing_on_decl_line_deletes_annotation ===
// imports: foo.Foo
class InputPreferStaticImportConstantWrappedAnnotationWithEqualsClosingOnDeclLineDeletesAnnotationSliceViolation {
	@SuppressWarnings(
			value = "unused") private static final int X = Foo.X; // violation: Replace 'X' alias of 'Foo.X' with a static import.
}
// === end ===