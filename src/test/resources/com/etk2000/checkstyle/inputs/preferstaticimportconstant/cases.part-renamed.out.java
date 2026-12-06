package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: renamed ===
// imports: com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass
// imports: static com.etk2000.checkstyle.inputs.preferstaticimportconstant.support.AnchorClass.X6
class InputPreferStaticImportConstantRenamedSliceViolation {
}
// === end ===

// === case: renamed_alias_after_wrapped_ternary_question_in_method_body_is_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasAfterWrappedTernaryQuestionInMethodBodyIsRewrittenSliceViolation {

	int use(boolean flag) {
		return flag ?
				X : 0;
	}
}
// === end ===

// === case: renamed_alias_label_targeted_by_break_and_continue_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelTargetedByBreakAndContinueIsPreservedSliceViolation {

	int use() {
		RENAMED:
		for (int i = 0; i < 5; ++i) {
			if (i == 1)
				continue RENAMED;
			if (i > 2)
				break RENAMED;
		}
		return X;
	}
}
// === end ===

// === case: renamed_alias_label_with_same_name_in_method_body_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelWithSameNameInMethodBodyIsPreservedSliceViolation {

	int use() {
		RENAMED:
		for (int i = 0; i < 5; ++i) {
			if (i > 0)
				return X;
		}
		return 0;
	}
}
// === end ===

// === case: renamed_alias_member_named_bare_in_own_annotation_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMemberNamedBareInOwnAnnotationIsAutoFixedSliceViolation {
}
// === end ===

// === case: renamed_alias_member_named_like_annotation_element_argument_is_auto_fixed ===
// imports: foo.Ann
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeAnnotationElementArgumentIsAutoFixedSliceViolation {

	@Ann(MAX = 1)
	int use() {
		return MAX;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_instanceof_pattern_variable_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeInstanceofPatternVariableReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		if (o instanceof Integer MAX)
			return MAX + RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_label_is_auto_fixed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeLabelIsAutoFixedSliceViolation {

	int use() {
		X:
		for (int i = 0; i < 5; ++i) {
			if (i > 2)
				break X;
		}
		return X;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_record_component_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
record InputPreferStaticImportConstantRenamedAliasMemberNamedLikeRecordComponentReturnsRenameTargetSkipSliceViolation(int MAX) {
	private static final int RENAMED = Foo.MAX;

	int use() {
		return MAX + RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_record_pattern_component_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
// imports: foo.Point
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeRecordPatternComponentReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		if (o instanceof Point(int MAX, int y))
			return MAX + y + RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_switch_case_pattern_variable_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'MAX'
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeSwitchCasePatternVariableReturnsRenameTargetSkipSliceViolation {
	private static final int RENAMED = Foo.MAX;

	int use(Object o) {
		return switch (o) {
			case Integer MAX -> MAX + RENAMED;
			default -> RENAMED;
		};
	}
}
// === end ===

// === case: renamed_alias_member_used_bare_as_qualifier_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'separator'
// imports: foo.Foo
// imports: static java.io.File.*
class InputPreferStaticImportConstantRenamedAliasMemberUsedBareAsQualifierReturnsRenameTargetSkipSliceViolation {
	private static final String RENAMED = Foo.separator;

	int length() {
		return separator.length() + RENAMED.length();
	}
}
// === end ===

// === case: renamed_alias_member_used_bare_through_static_wildcard_import_returns_rename_target_skip ===
// skip-reason: cannot replace the alias: the rename target collides with existing identifier 'PI'
// imports: foo.Foo
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantRenamedAliasMemberUsedBareThroughStaticWildcardImportReturnsRenameTargetSkipSliceViolation {
	private static final double RENAMED = Foo.PI;

	double area(double r) {
		return PI * r * r + RENAMED;
	}
}
// === end ===

// === case: renamed_alias_member_used_qualified_beside_static_wildcard_import_is_auto_fixed ===
// imports: foo.Foo
// imports: static java.lang.Math.*
// imports: static foo.Foo.PI
class InputPreferStaticImportConstantRenamedAliasMemberUsedQualifiedBesideStaticWildcardImportIsAutoFixedSliceViolation {

	double area(double r) {
		return Math.PI * abs(r) + PI;
	}
}
// === end ===

// === case: renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Foo
// imports: foo.Other
// imports: java.util.function.IntSupplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {

	IntSupplier use() {
		return Other::RENAMED;
	}
}
// === end ===

// === case: renamed_alias_named_like_annotation_element_is_auto_fixed_keeping_element_name ===
// imports: foo.Foo
// imports: static foo.Foo.VALUE
class InputPreferStaticImportConstantRenamedAliasNamedLikeAnnotationElementIsAutoFixedKeepingElementNameSliceViolation {

	@SuppressWarnings(value = "unchecked")
	int use() {
		return VALUE.length();
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_literal_switch_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfLiteralSwitchIsRenamedSliceViolation {

	int use() {
		return switch (2) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_string_switch_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfStringSwitchIsRenamedSliceViolation {

	int use(String key) {
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_field_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnFieldIsRenamedSliceViolation {
	private int key;

	int use() {
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_for_each_variable_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForEachVariableIsRenamedSliceViolation {

	int use(int[] keys) {
		var total = 0;
		for (int key : keys) {
			total += switch (key) {
				case X -> 1;
				default -> 0;
			};
		}
		return total;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_for_loop_variable_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForLoopVariableIsRenamedSliceViolation {

	int use() {
		var total = 0;
		for (int key = 0; key < 3; ++key) {
			total += switch (key) {
				case X -> 1;
				default -> 0;
			};
		}
		return total;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_inherited_name_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnInheritedNameReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int use() {
		return switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_lambda_parameter_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntUnaryOperator
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLambdaParameterReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	IntUnaryOperator use() {
		return key -> switch (key) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_local_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLocalIsRenamedSliceViolation {

	int use() {
		final int key = 2;
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_local_of_enclosing_method_in_anonymous_class_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLocalOfEnclosingMethodInAnonymousClassReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	IntSupplier use() {
		final int key = 2;
		return new IntSupplier() {
			@Override
			public int getAsInt() {
				return switch (key) {
					case RENAMED -> 1;
					default -> 0;
				};
			}
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_method_call_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnMethodCallReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	int key() {
		return 2;
	}

	int use() {
		return switch (key()) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_name_declared_after_it_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnNameDeclaredAfterItReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int use() {
		final var result = switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
		final int mode = 2;
		return result + mode;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_name_only_another_method_declares_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Base
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnNameOnlyAnotherMethodDeclaresReturnsShadowSkipSliceViolation extends Base {
	private static final int RENAMED = Foo.X;

	int other(int mode) {
		return mode;
	}

	int use() {
		return switch (mode) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_outer_class_field_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnOuterClassFieldReturnsShadowSkipSliceViolation {
	static class Inner {
		int use() {
			return switch (key) {
				case RENAMED -> 1;
				default -> 0;
			};
		}
	}

	private static final int RENAMED = Foo.X;
	private static int key;
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_record_component_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnRecordComponentReturnsShadowSkipSliceViolation {
	record Pair(int key) {
		private static final int RENAMED = Foo.X;

		int use() {
			return switch (key) {
				case RENAMED -> 1;
				default -> 0;
			};
		}
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_var_local_is_renamed ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnVarLocalIsRenamedSliceViolation {

	int use() {
		final var key = 2;
		return switch (key) {
			case X -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_var_local_of_unproven_type_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnVarLocalOfUnprovenTypeReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	<T> T pick(T value) {
		return value;
	}

	int use() {
		final var key = pick(2);
		return switch (key) {
			case RENAMED -> 1;
			default -> 0;
		};
	}
}
// === end ===

// === case: renamed_alias_named_like_enum_switch_case_label_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a case label of a switch that may be over an enum elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
// imports: foo.Mode
class InputPreferStaticImportConstantRenamedAliasNamedLikeEnumSwitchCaseLabelReturnsShadowSkipSliceViolation {
	private static final int LIMIT = Foo.MAX;

	int use(Mode mode) {
		return switch (mode) {
			case LIMIT -> 1;
			default -> LIMIT;
		};
	}
}
// === end ===

// === case: renamed_alias_own_declaration_is_not_its_own_shadow ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasOwnDeclarationIsNotItsOwnShadowSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_method_body_rewritten_to_constant_name ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInMethodBodyRewrittenToConstantNameSliceViolation {

	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_string_literal_is_preserved ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInStringLiteralIsPreservedSliceViolation {

	String use() {
		return "RENAMED";
	}
	int val() { return X; }
}
// === end ===

// === case: renamed_alias_shadowed_by_annotation_element_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a member of an annotation type elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByAnnotationElementReturnsShadowSkipSliceViolation {
	@interface Ann {
		int RENAMED();
	}

	private static final int RENAMED = Foo.X;

	@Ann(RENAMED = 1)
	int use() {
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_shadowed_by_instanceof_pattern_variable_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a pattern variable elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByInstanceofPatternVariableReturnsShadowSkipSliceViolation {
	private static final int RENAMED = Foo.X;

	int use(Object o) {
		if (o instanceof Integer RENAMED)
			return RENAMED;
		return RENAMED;
	}
}
// === end ===

// === case: renamed_alias_shadowed_by_record_component_returns_shadow_skip ===
// skip-reason: cannot replace the alias: its local name clashes with a record component with the same name elsewhere (rename it manually to avoid scope conflicts)
// imports: foo.Foo
class InputPreferStaticImportConstantRenamedAliasShadowedByRecordComponentReturnsShadowSkipSliceViolation {
	record Pair(int RENAMED) {
		int twice() {
			return RENAMED * 2;
		}
	}

	private static final int RENAMED = Foo.X;
}
// === end ===

// === case: renamed_alias_used_as_method_reference_qualifier_is_rewritten ===
// imports: foo.Foo
// imports: java.util.function.Supplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasUsedAsMethodReferenceQualifierIsRewrittenSliceViolation {

	Supplier<String> trimmed() {
		return X::trim;
	}
}
// === end ===

// === case: renamed_alias_with_annotation_on_separated_line_above_does_not_misidentify_own_decl_as_shadow ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithAnnotationOnSeparatedLineAboveDoesNotMisidentifyOwnDeclAsShadowSliceViolation {
}
// === end ===

// === case: renamed_alias_with_both_qualified_and_local_usages_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithBothQualifiedAndLocalUsagesRewrittenSliceViolation {

	int use() {
		return X + X;
	}
}
// === end ===

// === case: renamed_alias_with_javadoc_above_and_body_usage_deletes_comment ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithJavadocAboveAndBodyUsageDeletesCommentSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_with_separated_annotation_and_body_usage_rewrites ===
// imports: foo.Foo
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithSeparatedAnnotationAndBodyUsageRewritesSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_with_supplementary_prefixed_identifier_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasWithSupplementaryPrefixedIdentifierIsNotRewrittenSliceViolation {
	int use(int 𝑨X) {
		return 𝑨X + MAX + 𝑨Foo.MAX;
	}
}
// === end ===

// === case: renamed_alias_with_supplementary_suffixed_identifier_is_not_rewritten ===
// imports: foo.Foo
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasWithSupplementarySuffixedIdentifierIsNotRewrittenSliceViolation {
	int use(int X𝑨) {
		return X𝑨 + MAX + Foo.MAX𝑨;
	}
}
// === end ===