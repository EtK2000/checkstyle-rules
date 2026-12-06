package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: renamed_alias_after_wrapped_ternary_question_in_method_body_is_rewritten ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasAfterWrappedTernaryQuestionInMethodBodyIsRewrittenSliceViolation {
	int use(boolean flag) {
		return flag ?
				X : 0;
	}
}
// === end ===

// === case: renamed_alias_label_targeted_by_break_and_continue_is_preserved ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelTargetedByBreakAndContinueIsPreservedSliceViolation {
	int use() {
		RENAMED:
		for (var i = 0; i < 5; ++i) {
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
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasLabelWithSameNameInMethodBodyIsPreservedSliceViolation {
	int use() {
		RENAMED:
		for (var i = 0; i < 5; ++i) {
			if (i > 0)
				return X;
		}
		return 0;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_annotation_element_argument_is_auto_fixed ===
// imports: foo.Ann
// imports: static foo.Foo.MAX
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeAnnotationElementArgumentIsAutoFixedSliceViolation {
	@Ann(MAX = 1)
	int use() {
		return MAX;
	}
}
// === end ===

// === case: renamed_alias_member_named_like_label_is_auto_fixed ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasMemberNamedLikeLabelIsAutoFixedSliceViolation {
	int use() {
		X:
		for (var i = 0; i < 5; ++i) {
			if (i > 2)
				break X;
		}
		return X;
	}
}
// === end ===

// === case: renamed_alias_member_used_qualified_beside_static_wildcard_import_is_auto_fixed ===
// imports: static foo.Foo.PI
// imports: static java.lang.Math.*
class InputPreferStaticImportConstantRenamedAliasMemberUsedQualifiedBesideStaticWildcardImportIsAutoFixedSliceViolation {
	double area(double r) {
		return Math.PI * abs(r) + PI;
	}
}
// === end ===

// === case: renamed_alias_method_reference_member_in_method_body_is_not_rewritten ===
// imports: foo.Other
// imports: java.util.function.IntSupplier
class InputPreferStaticImportConstantRenamedAliasMethodReferenceMemberInMethodBodyIsNotRewrittenSliceViolation {
	IntSupplier use() {
		return Other::RENAMED;
	}
}
// === end ===

// === case: renamed_alias_named_like_annotation_element_is_auto_fixed_keeping_element_name ===
// imports: static foo.Foo.VALUE
class InputPreferStaticImportConstantRenamedAliasNamedLikeAnnotationElementIsAutoFixedKeepingElementNameSliceViolation {
	@SuppressWarnings("unchecked")
	int use() {
		return VALUE.length();
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_literal_switch_is_renamed ===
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

// === case: renamed_alias_named_like_case_label_of_switch_on_for_each_variable_is_renamed ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForEachVariableIsRenamedSliceViolation {
	int use(int[] keys) {
		var total = 0;
		for (var key : keys) {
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
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnForLoopVariableIsRenamedSliceViolation {
	int use() {
		var total = 0;
		for (var key = 0; key < 3; ++key) {
			total += switch (key) {
				case X -> 1;
				default -> 0;
			};
		}
		return total;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_local_is_renamed ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasNamedLikeCaseLabelOfSwitchOnLocalIsRenamedSliceViolation {
	int use() {
		final var key = 2;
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
		final var key = 2;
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
		final var mode = 2;
		return result + mode;
	}
}
// === end ===

// === case: renamed_alias_named_like_case_label_of_switch_on_var_local_is_renamed ===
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

// === case: renamed_alias_own_declaration_is_not_its_own_shadow ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasOwnDeclarationIsNotItsOwnShadowSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_method_body_rewritten_to_constant_name ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInMethodBodyRewrittenToConstantNameSliceViolation {
	int use() {
		return X;
	}
}
// === end ===

// === case: renamed_alias_referenced_in_string_literal_is_preserved ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasReferencedInStringLiteralIsPreservedSliceViolation {
	String use() {
		return "RENAMED";
	}
	int val() { return X; }
}
// === end ===

// === case: renamed_alias_used_as_method_reference_qualifier_is_rewritten ===
// imports: java.util.function.Supplier
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasUsedAsMethodReferenceQualifierIsRewrittenSliceViolation {
	Supplier<String> trimmed() {
		return X::trim;
	}
}
// === end ===

// === case: renamed_alias_with_both_qualified_and_local_usages_rewritten ===
// imports: static foo.Foo.X
class InputPreferStaticImportConstantRenamedAliasWithBothQualifiedAndLocalUsagesRewrittenSliceViolation {
	int use() {
		return X + X;
	}
}
// === end ===