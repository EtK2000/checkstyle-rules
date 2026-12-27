package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: instance_init_pinned_sorts_rest ===
class InputConstructorAssignInstanceInitPinnedSortsRestSliceViolation {
	StringBuilder alpha, beta, gamma;

	{
		this.gamma = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		final var length = alpha.length();
		this.gamma = length;
	}
}
// === end ===

// === case: pinned_after_moved_local_converges ===
class InputConstructorAssignPinnedAfterMovedLocalConvergesSliceViolation {
	int alpha, delta, gamma;

	InputConstructorAssignPinnedAfterMovedLocalConvergesSliceViolation() {
		this.gamma = 1;
		final var count = 0;
		this.delta = 2; // violation: Assignment 'this.delta' must appear before 'this.gamma' (alphabetical order).
		this.alpha = 3;
		register(alpha, count);
	}
}
// === end ===

// === case: pinned_between_unpinned_reports_order ===
class InputConstructorAssignPinnedBetweenUnpinnedSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedBetweenUnpinnedSliceViolation() {
		this.gamma = new StringBuilder();
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_blank_line_before ===
class InputConstructorAssignPinnedBlankLineBeforeSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedBlankLineBeforeSliceViolation() {
		this.gamma = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).

		this.alpha = new StringBuilder("x");
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_by_trailing_local_sorts_rest ===
class InputConstructorAssignPinnedByTrailingLocalSortsRestSliceViolation {
	StringBuilder alpha, beta, gamma;

	InputConstructorAssignPinnedByTrailingLocalSortsRestSliceViolation() {
		this.gamma = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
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
		this.gamma = new StringBuilder();
		this.delta = new StringBuilder(); // violation: Assignment 'this.delta' must appear before 'this.gamma' (alphabetical order).
		this.alpha = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.delta' (alphabetical order).
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_read_by_later_assignment_dependency_wins ===
class InputConstructorAssignPinnedReadByLaterAssignmentSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignPinnedReadByLaterAssignmentSliceViolation() {
		this.gamma = new StringBuilder();
		this.delta = new StringBuilder(); // violation: Assignment 'this.delta' must appear before 'this.gamma' (alphabetical order).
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
		this.delta = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.delta' (alphabetical order).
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
		this.gamma = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
		this.alpha = new StringBuilder("x");
		alpha.append(1);
	}
}
// === end ===

// === case: setup_call_name_no_pin ===
class InputConstructorAssignSetupCallNameNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupCallNameNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder("x"); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		alpha();
	}

	void alpha() {}
}
// === end ===

// === case: setup_catch_param_shadow_no_pin ===
class InputConstructorAssignSetupCatchParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupCatchParamShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		for (var alpha : "ab".toCharArray())
			register(alpha);
	}
}
// === end ===

// === case: setup_for_loop_var_shadow_no_pin ===
class InputConstructorAssignSetupForLoopVarShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupForLoopVarShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		for (var alpha = 0; alpha < 2; ++alpha)
			register(alpha);
	}
}
// === end ===

// === case: setup_instanceof_pattern_shadow_no_pin ===
class InputConstructorAssignSetupInstanceofPatternShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupInstanceofPatternShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		if (register(0) instanceof String alpha)
			register(alpha);
	}
}
// === end ===

// === case: setup_lambda_param_shadow_no_pin ===
class InputConstructorAssignSetupLambdaParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLambdaParamShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder("x"); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		"a".chars().forEach(alpha -> register(alpha));
	}
}
// === end ===

// === case: setup_local_class_member_shadow_no_pin ===
class InputConstructorAssignSetupLocalClassMemberShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupLocalClassMemberShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		register(alpha);
	}
}
// === end ===

// === case: setup_method_ref_name_no_pin ===
class InputConstructorAssignSetupMethodRefNameNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupMethodRefNameNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		"a".chars().forEach(this::alpha);
	}

	void alpha(int n) {}
}
// === end ===

// === case: setup_nested_block_local_shadow_no_pin ===
class InputConstructorAssignSetupNestedBlockLocalShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupNestedBlockLocalShadowNoPinSliceViolation(boolean flag) {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder("x"); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		register(other.alpha);
	}
}
// === end ===

// === case: setup_param_shadow_no_pin ===
class InputConstructorAssignSetupParamShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupParamShadowNoPinSliceViolation(StringBuilder alpha) {
		this.beta = new StringBuilder();
		this.alpha = alpha; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		gamma.append(1);
	}
}
// === end ===

// === case: setup_reads_two_run_fields_keeps_input_order ===
class InputConstructorAssignSetupReadsTwoRunFieldsSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignSetupReadsTwoRunFieldsSliceViolation() {
		this.gamma = new StringBuilder();
		this.delta = new StringBuilder(); // violation: Assignment 'this.delta' must appear before 'this.gamma' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder("x"); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		gamma.append(1);
	}
}
// === end ===

// === case: setup_try_resource_shadow_no_pin ===
class InputConstructorAssignSetupTryResourceShadowNoPinSliceViolation {
	StringBuilder alpha, beta;

	InputConstructorAssignSetupTryResourceShadowNoPinSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.beta = new StringBuilder();
		this.alpha = alpha; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.alpha = new StringBuilder(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		final var length = gamma.length();
		register(length);
	}
}
// === end ===