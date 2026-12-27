package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: instance_init_pinned_sorts_rest ===
class InputConstructorAssignInstanceInitPinnedSortsRestSliceViolation {
	StringBuilder alpha, beta, gamma;

	{
		this.beta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder("x");
		alpha.append(1);
	}
}
// === end ===

// === case: local_between_assignments_reads_field_no_pin ===
class InputConstructorAssignLocalBetweenAssignmentsReadsFieldSliceViolation {
	int gamma;
	StringBuilder alpha, beta;

	InputConstructorAssignLocalBetweenAssignmentsReadsFieldSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();

		final var length = alpha.length();
		this.gamma = length;
	}
}
// === end ===

// === case: pinned_after_moved_local_converges ===
class InputConstructorAssignPinnedAfterMovedLocalConvergesSliceViolation {
	int alpha, delta, gamma;

	InputConstructorAssignPinnedAfterMovedLocalConvergesSliceViolation() {
		this.delta = 2;
		this.gamma = 1;
		this.alpha = 3;
		final var count = 0;
		register(alpha, count);
	}
}
// === end ===

// === case: pinned_between_unpinned_reports_order ===
class InputConstructorAssignPinnedBetweenUnpinnedSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedBetweenUnpinnedSliceViolation() {
		this.beta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder();
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_blank_line_before ===
class InputConstructorAssignPinnedBlankLineBeforeSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedBlankLineBeforeSliceViolation() {
		this.beta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder("x");
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_by_trailing_local_sorts_rest ===
class InputConstructorAssignPinnedByTrailingLocalSortsRestSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedByTrailingLocalSortsRestSliceViolation() {
		this.beta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder();
		final var length = alpha.length();
		register(length);
	}
}
// === end ===

// === case: pinned_not_last_moves_last_when_fixing ===
class InputConstructorAssignPinnedNotLastMovesLastSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignPinnedNotLastMovesLastSliceViolation() {
		this.beta = new StringBuilder();
		this.delta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder();
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_read_by_later_assignment_dependency_wins ===
class InputConstructorAssignPinnedReadByLaterAssignmentSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignPinnedReadByLaterAssignmentSliceViolation() {
		this.delta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder("x");
		this.beta = new StringBuilder(alpha);
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_simple_after_multi_group ===
class InputConstructorAssignPinnedSimpleAfterMultiGroupSliceViolation {
	Object gamma;
	StringBuilder alpha, beta, delta;

	InputConstructorAssignPinnedSimpleAfterMultiGroupSliceViolation() {
		this.beta = new StringBuilder();
		this.delta = new StringBuilder();

		this.gamma = new Object() {
			@Override
			public String toString() {
				return "gamma";
			}
		};

		this.alpha = new StringBuilder();
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_sorts_rest_alphabetically ===
class InputConstructorAssignPinnedSortsRestAlphabeticallySliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedSortsRestAlphabeticallySliceViolation() {
		this.beta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder("x");
		alpha.append(1);
	}
}
// === end ===

// === case: setup_call_name_no_pin ===
class InputConstructorAssignSetupCallNameNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupCallNameNoPinSliceViolation() {
		this.alpha = new StringBuilder("x");
		this.beta = new StringBuilder();
		alpha();
	}

	void alpha() {}
}
// === end ===

// === case: setup_catch_param_shadow_no_pin ===
class InputConstructorAssignSetupCatchParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupCatchParamShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		try {
			register(0);
		}
		catch (IllegalStateException alpha) {
			register(alpha);
		}
	}
}
// === end ===

// === case: setup_for_each_var_shadow_no_pin ===
class InputConstructorAssignSetupForEachVarShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupForEachVarShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		for (var alpha : "ab".toCharArray())
			register(alpha);
	}
}
// === end ===

// === case: setup_for_loop_var_shadow_no_pin ===
class InputConstructorAssignSetupForLoopVarShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupForLoopVarShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		for (var alpha = 0; alpha < 2; ++alpha)
			register(alpha);
	}
}
// === end ===

// === case: setup_instanceof_pattern_shadow_no_pin ===
class InputConstructorAssignSetupInstanceofPatternShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupInstanceofPatternShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		if (register(0) instanceof String alpha)
			register(alpha);
	}
}
// === end ===

// === case: setup_lambda_param_shadow_no_pin ===
class InputConstructorAssignSetupLambdaParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLambdaParamShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder("x");
		this.beta = new StringBuilder();
		"a".chars().forEach(alpha -> register(alpha));
	}
}
// === end ===

// === case: setup_local_class_member_shadow_no_pin ===
class InputConstructorAssignSetupLocalClassMemberShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLocalClassMemberShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		register(new Object() {
			final int alpha = 1;

			@Override
			public String toString() {
				return String.valueOf(alpha);
			}
		});
	}
}
// === end ===

// === case: setup_local_class_method_name_no_pin ===
class InputConstructorAssignSetupLocalClassMethodNameNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLocalClassMethodNameNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		register(new Object() {
			void alpha() {}
		});
	}
}
// === end ===

// === case: setup_local_class_method_param_shadow_no_pin ===
class InputConstructorAssignSetupLocalClassMethodParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLocalClassMethodParamShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		register(new Object() {
			void apply(StringBuilder alpha) {
				alpha.append(1);
			}
		});
	}
}
// === end ===

// === case: setup_local_shadow_no_pin ===
class InputConstructorAssignSetupLocalShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLocalShadowNoPinSliceViolation() {
		final var alpha = "x";
		System.out.println(alpha);
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		register(alpha);
	}
}
// === end ===

// === case: setup_method_ref_name_no_pin ===
class InputConstructorAssignSetupMethodRefNameNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupMethodRefNameNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		"a".chars().forEach(this::alpha);
	}

	void alpha(int n) {}
}
// === end ===

// === case: setup_nested_block_local_shadow_no_pin ===
class InputConstructorAssignSetupNestedBlockLocalShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupNestedBlockLocalShadowNoPinSliceViolation(boolean flag) {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		if (flag) {
			final var alpha = "x";
			register(alpha);
		}
	}
}
// === end ===

// === case: setup_other_receiver_no_pin ===
class InputConstructorAssignSetupOtherReceiverNoPin {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupOtherReceiverNoPin(InputConstructorAssignSetupOtherReceiverNoPin other) {
		this.alpha = new StringBuilder("x");
		this.beta = new StringBuilder();
		register(other.alpha);
	}
}
// === end ===

// === case: setup_param_shadow_no_pin ===
class InputConstructorAssignSetupParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupParamShadowNoPinSliceViolation(StringBuilder alpha) {
		this.alpha = alpha;
		this.beta = new StringBuilder();
		alpha.append(1);
	}
}
// === end ===

// === case: setup_reads_earlier_run_field_no_pin ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignSetupReadsEarlierRunFieldSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignSetupReadsEarlierRunFieldSliceViolation() {
		this.gamma = new StringBuilder();
		gamma.append(0);
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder();
		gamma.append(1);
	}
}
// === end ===

// === case: setup_reads_two_run_fields_keeps_input_order ===
class InputConstructorAssignSetupReadsTwoRunFieldsSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignSetupReadsTwoRunFieldsSliceViolation() {
		this.delta = new StringBuilder();
		this.gamma = new StringBuilder();
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder();
		register(alpha, beta);
	}
}
// === end ===

// === case: setup_reads_unassigned_field_no_pin ===
class InputConstructorAssignSetupReadsUnassignedFieldSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignSetupReadsUnassignedFieldSliceViolation() {
		this.alpha = new StringBuilder("x");
		this.beta = new StringBuilder();
		gamma.append(1);
	}
}
// === end ===

// === case: setup_reads_unpinned_earlier_run_field_no_pin ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignSetupReadsUnpinnedEarlierRunFieldSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignSetupReadsUnpinnedEarlierRunFieldSliceViolation() {
		this.gamma = new StringBuilder();
		System.out.println(1);
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder();
		gamma.append(1);
	}
}
// === end ===

// === case: setup_try_resource_shadow_no_pin ===
class InputConstructorAssignSetupTryResourceShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupTryResourceShadowNoPinSliceViolation() {
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder();
		try (var alpha = open()) {
			register(alpha);
		}
	}
}
// === end ===

// === case: trailing_local_param_shadow_no_pin ===
class InputConstructorAssignTrailingLocalParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignTrailingLocalParamShadowNoPinSliceViolation(StringBuilder alpha) {
		this.alpha = alpha;
		this.beta = new StringBuilder();
		final var length = alpha.length();
		register(length);
	}
}
// === end ===

// === case: trailing_local_reads_earlier_run_field_no_pin ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignTrailingLocalReadsEarlierRunFieldSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignTrailingLocalReadsEarlierRunFieldSliceViolation() {
		this.gamma = new StringBuilder();
		gamma.append(0);
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder();
		final var length = gamma.length();
		register(length);
	}
}
// === end ===