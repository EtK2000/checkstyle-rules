package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: alias_without_qualified_use_beside_same_named_parameter_is_auto_fixed ===
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantAliasWithoutQualifiedUseBesideSameNamedParameterIsAutoFixedSliceViolation {
	int clamp(int MAX) {
		return MAX;
	}
}
// === end ===

// === case: annotation_arg_containing_private_string_does_not_misidentify_visibility ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
class InputPreferStaticImportConstantAnnotationArgContainingPrivateStringDoesNotMisidentifyVisibilitySliceViolation {
	@SuppressWarnings("private-key")
	static final int X = Foo.X;
}
// === end ===

// === case: annotation_arg_unbalanced_paren_inside_string_does_not_misidentify_visibility ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
class InputPreferStaticImportConstantAnnotationArgUnbalancedParenInsideStringDoesNotMisidentifyVisibilitySliceViolation {
	@Description("foo) private bar(")
	static final int X = Foo.X;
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

// === case: char_literal_in_method_body_is_preserved_during_rewrite ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantCharLiteralInMethodBodyIsPreservedDuringRewriteSliceViolation {
	int use() {
		final var q = '\'';
		return X;
	}
}
// === end ===

// === case: enum_constants_before_decl_on_same_line ===
enum InputPreferStaticImportConstantEnumConstantsBeforeDeclOnSameLineSliceViolation {
	A,
	B
}
// === end ===

// === case: enum_field_only_member ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_ONLY_MEMBER
class InputPreferStaticImportConstantEnumFieldOnlyMemberSliceViolation {
	enum InnerEnum {
	}
}
// === end ===

// === case: enum_field_with_content_after_semi ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.ENUM_CONTENT_AFTER_SEMI
class InputPreferStaticImportConstantEnumFieldWithContentAfterSemiSliceViolation {
	enum InnerEnum {
		A /* note */
	}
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

// === case: lowercase_local_field_name_rewritten_to_uppercase_constant_name ===
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantLowercaseLocalFieldNameRewrittenToUppercaseConstantNameSliceViolation {
	int use() {
		return MAX;
	}
}
// === end ===

// === case: multiple_qualified_usages_on_same_line_all_rewritten ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantMultipleQualifiedUsagesOnSameLineAllRewrittenSliceViolation {
	int use() {
		return X + X;
	}
}
// === end ===

// === case: multiple_usage_lines_with_intermediate_line_preserved ===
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

// === case: multivar_tri ===
class InputPreferStaticImportConstantTriSliceViolation {
}
// === end ===

// === case: nested_annotation_arg_does_not_misidentify_visibility ===
// imports: foo.Foo
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
class InputPreferStaticImportConstantNestedAnnotationArgDoesNotMisidentifyVisibilitySliceViolation {
	@MyAnno(@Other("private"))
	static final int X = Foo.X;
}
// === end ===

// === case: nested_class_chain_usage_in_method_body_rewritten ===
// imports: static foo.Outer.Inner.X
class InputPreferStaticImportConstantNestedClassChainUsageInMethodBodyRewrittenSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: no_method_body_usage_deletes_field_only ===
class InputPreferStaticImportConstantNoMethodBodyUsageDeletesFieldOnlySliceViolation {
	int use() {
		return 0;
	}
}
// === end ===