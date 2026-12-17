package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: qualified_usage_before_field_decl_is_rewritten ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsageBeforeFieldDeclIsRewrittenSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: qualified_usage_inside_block_comment_is_preserved ===
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentIsPreservedSliceViolation {
	/** See {@link Foo#X} for details. */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_block_comment_spanning_lines_is_preserved ===
class InputPreferStaticImportConstantQualifiedUsageInsideBlockCommentSpanningLinesIsPreservedSliceViolation {
	/*
	 * mentions Foo.X here
	 */
	int use() { return 0; }
}
// === end ===

// === case: qualified_usage_inside_line_comment_is_preserved ===
class InputPreferStaticImportConstantQualifiedUsageInsideLineCommentIsPreservedSliceViolation {
	int use() {
		return 0; // see Foo.X above
	}
}
// === end ===

// === case: qualified_usage_inside_string_literal_is_preserved ===
class InputPreferStaticImportConstantQualifiedUsageInsideStringLiteralIsPreservedSliceViolation {
	String use() {
		return "Foo.X";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_is_preserved ===
class InputPreferStaticImportConstantQualifiedUsageInsideTextBlockIsPreservedSliceViolation {
	String use() {
		return """
			does Foo.X stuff
			""";
	}
}
// === end ===

// === case: qualified_usage_inside_text_block_with_backslash_escape_is_preserved ===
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
// imports: static foo.Foo.X
class InputPreferStaticImportConstantQualifiedUsagePrecededByDotOnDifferentObjectNotRewrittenSliceViolation {
	int use(Other other) {
		return X + other.Foo.X;
	}
}
// === end ===

// === case: qualified_usage_with_longer_suffix_is_not_rewritten ===
// imports: static foo.Foo.X
// imports: foo.Foo
class InputPreferStaticImportConstantQualifiedUsageWithLongerSuffixIsNotRewrittenSliceViolation {
	int use() {
		return X + Foo.XLong;
	}
}
// === end ===

// === case: same_class_used_in_field_and_qualified_method_body_rewrites_usage ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantSameClassUsedInFieldAndQualifiedMethodBodyRewritesUsageSliceViolation {
	int use() {
		return X;
	}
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

// === case: shadowing_array_type_local_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingArrayTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		final var RENAMED = new int[5];
	}
}
// === end ===

// === case: shadowing_for_init_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a for-loop variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingForInitSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		for (var RENAMED = 0; RENAMED < 10; ++RENAMED) {}
	}
}
// === end ===

// === case: shadowing_generic_reference_type_local_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		final Map<String, Integer> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_lambda_single_param_skips_fix ===
// imports: foo.Foo
// imports: java.util.stream.Stream
// skip-reason: cannot replace the alias: its local name clashes with a lambda parameter elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingLambdaSingleParamSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		Stream.of(1).map(RENAMED -> RENAMED + 1);
	}
}
// === end ===

// === case: shadowing_local_declaration_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingLocalDeclarationSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int use() {
		final var RENAMED = 5;
		return RENAMED;
	}
}
// === end ===

// === case: shadowing_nested_generic_reference_type_local_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingNestedGenericReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() {
		final Map<String, List<Integer>> RENAMED = null;
	}
}
// === end ===

// === case: shadowing_reference_type_local_skips_fix ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: its local name clashes with a local variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingReferenceTypeLocalSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	int use() {
		final Foo RENAMED = null;
		return 0;
	}
}
// === end ===

// === case: shadowing_try_with_resources_variable_skips_fix ===
// imports: foo.Foo
// imports: java.io.Closeable
// skip-reason: cannot replace the alias: its local name clashes with a try-with-resources variable elsewhere (rename it manually to avoid scope conflicts)
class InputPreferStaticImportConstantShadowingTryWithResourcesVariableSkipsFixSliceViolation {
	private static final int RENAMED = Foo.X;

	void use() throws Exception {
		try (Closeable RENAMED = null) {}
	}
}
// === end ===

// === case: switch_case_at_column_zero_reference_renamed_field ===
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
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryBlockCommentBetweenQuestionAndIdentReferenceRenamedFieldSliceViolation {
	int use(boolean flag) {
		return flag ? /* note */ X : 0;
	}
}
// === end ===

// === case: ternary_multi_line_reference_renamed_field ===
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
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryNoWhitespaceReferenceRenamedFieldSliceViolation {
	int use(boolean flag) {
		return flag?X:0;
	}
}
// === end ===

// === case: ternary_reference_renamed_field ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantTernaryReferenceRenamedFieldSliceViolation {
	int use(boolean flag) {
		return flag ? X : 0;
	}
}
// === end ===