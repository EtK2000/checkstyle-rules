package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: alphabetical_simple ===
class InputConstructorAssignViolation {
	int alpha, beta;

	InputConstructorAssignViolation(int alpha, int beta) {
		this.beta = beta;
		this.alpha = alpha; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: alphabetical_three_fields ===
class InputConstructorAssignAlphabeticalThreeFieldsSliceViolation {
	int alpha, beta, gamma;

	InputConstructorAssignAlphabeticalThreeFieldsSliceViolation(int a, int b, int c) {
		this.gamma = c;
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.gamma' (alphabetical order).
		this.beta = b;
	}
}
// === end ===

// === case: assignment_shares_line_with_close_brace ===
// skip-reason: cannot reorder assignments: multiple statements share a line
class InputConstructorAssignSharesLineWithCloseBraceSliceViolation {
	int alpha, beta;

	InputConstructorAssignSharesLineWithCloseBraceSliceViolation(int beta, int alpha) {
		this.beta = beta;
		this.alpha = alpha; } // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
}
// === end ===

// === case: assignment_shares_line_with_open_brace ===
// skip-reason: cannot reorder assignments: multiple statements share a line
class InputConstructorAssignSharesLineWithOpenBraceSliceViolation {
	int alpha, beta;

	InputConstructorAssignSharesLineWithOpenBraceSliceViolation() { this.beta = 1;
		this.alpha = 2; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: assignment_shares_line_with_statement ===
// skip-reason: cannot reorder assignments: multiple statements share a line
class InputConstructorAssignSharesLineWithStatementSliceViolation {
	int alpha, beta;

	InputConstructorAssignSharesLineWithStatementSliceViolation() {
		this.beta = 2;
		bar(); this.alpha = 1; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}

	void bar() {}
}
// === end ===

// === case: bare_dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignBareDependencyViolation {
	int alpha, beta;

	InputConstructorAssignBareDependencyViolation() {
		this.beta = alpha; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
		this.alpha = 3;
	}
}
// === end ===

// === case: bare_in_string_not_dependency ===
class InputConstructorAssignBareInStringNotDependency {
	String alpha, beta;

	InputConstructorAssignBareInStringNotDependency(String x) {
		this.beta = x;
		this.alpha = "beta"; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: bare_lambda_dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignBareLambdaDependencyViolation {
	int value;
	Runnable alpha;

	InputConstructorAssignBareLambdaDependencyViolation(int seed) {
		this.alpha = () -> System.out.println(value); // violation: Assignment 'this.alpha' must appear after 'this.value' (dependency order).
		this.value = seed;
	}
}
// === end ===

// === case: bare_substring_not_matched ===
class InputConstructorAssignBareSubstringNotMatched {
	int alpha, beta;

	InputConstructorAssignBareSubstringNotMatched(int betaValue) {
		this.beta = betaValue;
		this.alpha = betaValue; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: bare_var_dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignBareVarDependencyViolation {
	int alpha, beta;

	InputConstructorAssignBareVarDependencyViolation(int x) {
		final var c = x;
		this.alpha = c + beta; // violation: Assignment 'this.alpha' must appear after 'this.beta' (dependency order).
		this.beta = c;
	}
}
// === end ===

// === case: blank_between_assignments ===
class InputConstructorAssignBlankBetweenAssignments {
	int alpha, beta;

	InputConstructorAssignBlankBetweenAssignments(int a, int b) {
		this.beta = b;

		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: block_comment_between_assignments ===
// skip-reason: cannot reorder assignments: an interleaved comment would be lost
class InputConstructorAssignBlockCommentBetweenAssignmentsSliceViolation {
	int alpha, beta;

	InputConstructorAssignBlockCommentBetweenAssignmentsSliceViolation(int a, int b) {
		this.beta = b;
		/* keep beta
		   before alpha */
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: case_body_reads_field_is_dependency ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignCaseBodyReadsFieldIsDependencySliceViolation {
	enum Mode {
		alpha,
		beta
	}

	int alpha, zeta;

	InputConstructorAssignCaseBodyReadsFieldIsDependencySliceViolation(Mode mode) {
		this.zeta = switch (mode) { // violation: Assignment 'this.zeta' must appear after 'this.alpha' (dependency order).
			case beta -> alpha;
			default -> 2;
		};
		this.alpha = switch (mode) {
			case beta -> 3;
			default -> 4;
		};
	}
}
// === end ===

// === case: case_label_named_like_field_not_dependency ===
class InputConstructorAssignCaseLabelNamedLikeFieldNotDependencySliceViolation {
	enum Mode {
		alpha,
		beta
	}

	int alpha, zeta;

	InputConstructorAssignCaseLabelNamedLikeFieldNotDependencySliceViolation(Mode mode) {
		this.zeta = switch (mode) {
			case alpha -> 1;
			default -> 2;
		};
		this.alpha = switch (mode) { // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
			case beta -> 3;
			default -> 4;
		};
	}
}
// === end ===

// === case: case_multi_label_not_dependency ===
class InputConstructorAssignCaseMultiLabelNotDependencySliceViolation {
	enum Mode {
		alpha,
		beta,
		gamma
	}

	int alpha, beta, zeta;

	InputConstructorAssignCaseMultiLabelNotDependencySliceViolation(Mode mode) {
		this.zeta = switch (mode) {
			case alpha, beta -> 1;
			default -> 2;
		};
		this.alpha = switch (mode) { // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
			case gamma -> 3;
			default -> 4;
		};
	}
}
// === end ===

// === case: case_pattern_binding_named_like_field_not_dependency ===
class InputConstructorAssignCasePatternBindingNamedLikeFieldNotDependencySliceViolation {
	int alpha, zeta;

	InputConstructorAssignCasePatternBindingNamedLikeFieldNotDependencySliceViolation(Object value, int a) {
		this.zeta = switch (value) {
			case String alpha -> alpha.length();
			default -> 2;
		};
		this.alpha = switch (a) { // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
			case 1 -> 3;
			default -> 4;
		};
	}
}
// === end ===

// === case: case_pattern_binding_scope_ends_at_rule ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignCasePatternBindingScopeEndsAtRuleSliceViolation {
	int alpha, zeta;

	InputConstructorAssignCasePatternBindingScopeEndsAtRuleSliceViolation(Object value, int a) {
		this.zeta = switch (value) { // violation: Assignment 'this.zeta' must appear after 'this.alpha' (dependency order).
			case String alpha -> alpha.length();
			default -> alpha;
		};
		this.alpha = switch (a) {
			case 1 -> 3;
			default -> 4;
		};
	}
}
// === end ===

// === case: comment_between_assignments ===
// skip-reason: cannot reorder assignments: an interleaved comment would be lost
class InputConstructorAssignCommentBetweenAssignmentsSliceViolation {
	int alpha, beta;

	InputConstructorAssignCommentBetweenAssignmentsSliceViolation(int a, int b) {
		this.beta = b;
		// keep beta initialized before alpha
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: compact_ctor_reorder ===
record InputConstructorAssignCompactCtorReorderSliceViolation(int seed) {
	static int alpha, beta;

	InputConstructorAssignCompactCtorReorderSliceViolation {
		final var temp = seed + 1;
		this.beta = temp + 1;
		this.alpha = temp; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: dependency_cycle ===
// skip-reason: cannot reorder assignments: a field dependency cycle has no valid order
class InputConstructorAssignDependencyCycleSliceViolation {
	int alpha, beta, delta, gamma, zeta;

	InputConstructorAssignDependencyCycleSliceViolation() {
		this.alpha = beta + 1;
		this.beta = gamma + 1;
		this.gamma = alpha + 1;
		this.zeta = 1;
		this.delta = 2; // violation: Assignment 'this.delta' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: dependency_four_cycle_not_reported ===
class InputConstructorAssignDependencyFourCycleNotReportedSliceViolation {
	int alpha, beta, delta, gamma;

	InputConstructorAssignDependencyFourCycleNotReportedSliceViolation() {
		this.alpha = beta + 1;
		this.beta = delta + 1;
		this.delta = gamma + 1;
		this.gamma = alpha + 1;
	}
}
// === end ===

// === case: dependency_three_cycle_not_reported ===
class InputConstructorAssignDependencyThreeCycleNotReportedSliceViolation {
	int alpha, beta, gamma;

	InputConstructorAssignDependencyThreeCycleNotReportedSliceViolation() {
		this.alpha = beta + 1;
		this.beta = gamma + 1;
		this.gamma = alpha + 1;
	}
}
// === end ===

// === case: dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignDependencyViolation {
	int alpha, beta;

	InputConstructorAssignDependencyViolation(int alpha) {
		this.beta = this.alpha + 1; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
		this.alpha = alpha;
	}
}
// === end ===

// === case: duplicate_field_assignment ===
// skip-reason: cannot reorder assignments: a field is assigned more than once
class InputConstructorAssignDuplicateFieldAssignmentSliceViolation {
	int x, y;

	InputConstructorAssignDuplicateFieldAssignmentSliceViolation() {
		this.x = 1;
		this.y = x; // violation: Assignment 'this.y' must appear after 'this.x' (dependency order).
		this.x = 2;
	}
}
// === end ===

// === case: generic_param_shadow ===
// imports: java.util.Map
class InputConstructorAssignGenericParamShadow {
	int tracks, value;

	InputConstructorAssignGenericParamShadow(Map<String, Integer> value) {
		this.value = value.size();
		this.tracks = value.size() + 1; // violation (warning): Assignment 'this.tracks' must appear before 'this.value' (alphabetical order).
	}
}
// === end ===

// === case: instance_init_bare_dependency ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignInstanceInitBareDependency {
	int alpha, value;

	{
		this.alpha = value + 1; // violation: Assignment 'this.alpha' must appear after 'this.value' (dependency order).
		this.value = 5;
	}
}
// === end ===

// === case: lambda_body_reads_field_is_dependency ===
// imports: java.util.List
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignLambdaBodyReadsFieldIsDependencySliceViolation {
	List<String> zeta;
	String alpha;

	InputConstructorAssignLambdaBodyReadsFieldIsDependencySliceViolation(List<String> names, String a) {
		this.zeta = names.stream().filter(name -> name.equals(alpha)).toList(); // violation: Assignment 'this.zeta' must appear after 'this.alpha' (dependency order).
		this.alpha = a;
	}
}
// === end ===

// === case: lambda_param_named_like_field_not_dependency ===
// imports: java.util.List
class InputConstructorAssignLambdaParamNamedLikeFieldNotDependencySliceViolation {
	List<String> zeta;
	String alpha;

	InputConstructorAssignLambdaParamNamedLikeFieldNotDependencySliceViolation(List<String> names, String a) {
		this.zeta = names.stream().filter(alpha -> alpha.length() > 1).toList();
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: lambda_param_scope_ends_at_lambda ===
// imports: java.util.List
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignLambdaParamScopeEndsAtLambdaSliceViolation {
	String alpha, zeta;

	InputConstructorAssignLambdaParamScopeEndsAtLambdaSliceViolation(List<String> names, String a) {
		this.zeta = alpha + names.stream().filter(alpha -> alpha.length() > 1).count(); // violation: Assignment 'this.zeta' must appear after 'this.alpha' (dependency order).
		this.alpha = a;
	}
}
// === end ===

// === case: lambda_params_parenthesized_not_dependency ===
// imports: java.util.List
class InputConstructorAssignLambdaParamsParenthesizedNotDependencySliceViolation {
	String alpha, zeta;

	InputConstructorAssignLambdaParamsParenthesizedNotDependencySliceViolation(List<String> names, String a) {
		this.zeta = names.stream().reduce("", (alpha, other) -> alpha + other);
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: leading_statement_before_var_group ===
class InputConstructorAssignLeadingStatementBeforeVarGroupSliceViolation {
	int alpha, beta;

	InputConstructorAssignLeadingStatementBeforeVarGroupSliceViolation(int x) {
		System.out.println(x);
		final var v = x + 1;
		this.beta = v;
		this.alpha = v; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: leading_var_blank_separator ===
class InputConstructorAssignLeadingVarBlankSeparatorSliceViolation {
	int alpha, beta;

	InputConstructorAssignLeadingVarBlankSeparatorSliceViolation(int x) {
		final var v = x + 1;

		this.beta = v;
		this.alpha = v; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: local_moved_past_field_write_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignLocalMovedPastFieldWriteSliceViolation {
	int alpha, zeta;

	InputConstructorAssignLocalMovedPastFieldWriteSliceViolation(int x) {
		final var snapshot = alpha;
		this.zeta = snapshot;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: local_reads_field_before_later_local_of_same_name_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignLocalReadsFieldBeforeLaterLocalSliceViolation {
	int alpha, beta;

	InputConstructorAssignLocalReadsFieldBeforeLaterLocalSliceViolation(int x) {
		final var snapshot = beta;
		final var beta = x;
		this.beta = beta;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: masked_var_in_char_stays_simple ===
class InputConstructorAssignMaskedVarInChar {
	int alpha, beta;

	InputConstructorAssignMaskedVarInChar(int x) {
		final var c = x + 1;
		this.beta = c;
		this.alpha = 'c'; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: masked_var_in_multiline_string_stays_multi ===
class InputConstructorAssignMaskedVarInMultilineString {
	int beta;
	Object alpha;

	InputConstructorAssignMaskedVarInMultilineString(int x) {
		final var factory = x + 1;
		this.beta = factory;
		this.alpha = new Object() { // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
			@Override
			public String toString() {
				return "factory";
			}
		};
	}
}
// === end ===

// === case: masked_var_in_string_stays_simple ===
class InputConstructorAssignMaskedVarInString {
	int beta;
	String alpha;

	InputConstructorAssignMaskedVarInString(int x) {
		final var size = x + 1;
		this.beta = size;
		this.alpha = "size"; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: method_name_not_dependency ===
class InputConstructorAssignMethodNameNotDependency {
	static int value() {
		return 7;
	}

	int beta, value;

	InputConstructorAssignMethodNameNotDependency() {
		this.value = value();
		this.beta = value(); // violation (warning): Assignment 'this.beta' must appear before 'this.value' (alphabetical order).
	}
}
// === end ===

// === case: method_ref_name_not_dependency ===
// imports: java.util.function.IntSupplier
class InputConstructorAssignMethodRefNameNotDependencySliceViolation {
	int alpha;
	IntSupplier beta;

	InputConstructorAssignMethodRefNameNotDependencySliceViolation() {
		this.beta = this::alpha;
		this.alpha = 1; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}

	int alpha() {
		return 0;
	}
}
// === end ===

// === case: multi_alphabetical ===
class InputConstructorAssignMultiAlphabetical {
	Object alpha, beta;

	InputConstructorAssignMultiAlphabetical(Object a, Object b) {
		this.beta = new Object() {
			@Override
			public String toString() {
				return b.toString();
			}
		};
		this.alpha = new Object() { // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
			@Override
			public String toString() {
				return a.toString();
			}
		};
	}
}
// === end ===

// === case: multi_before_simple ===
class InputConstructorAssignMultiBeforeSimple {
	int alpha;
	Object beta;

	InputConstructorAssignMultiBeforeSimple(int alpha, Object beta) {
		this.beta = new Object() {
			@Override
			public String toString() {
				return beta.toString();
			}
		};
		this.alpha = alpha; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: multiline_local_var_decl_untracked ===
class InputConstructorAssignMultilineLocalVarDeclUntrackedSliceViolation {
	int alpha, beta;

	InputConstructorAssignMultilineLocalVarDeclUntrackedSliceViolation(int a) {
		this.beta = a;
		final var x =
				compute(a);
		this.alpha = a; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}

	int compute(int value) {
		return value;
	}
}
// === end ===

// === case: no_shadow_dependency_returns_skip ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignNoShadowDependencyReturnsSkipSliceViolation {
	int alpha, beta;

	InputConstructorAssignNoShadowDependencyReturnsSkipSliceViolation() {
		this.beta = this.alpha + 1; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
		this.alpha = 5;
	}
}
// === end ===

// === case: param_shadow_alphabetical ===
class InputConstructorAssignParamShadowAlphabetical {
	int tracks, value;

	InputConstructorAssignParamShadowAlphabetical(int value) {
		this.value = value;
		this.tracks = value + 1; // violation: Assignment 'this.tracks' must appear before 'this.value' (alphabetical order).
	}
}
// === end ===

// === case: partial_var_name_not_matched ===
class InputConstructorAssignPartialVarNameNotMatchedSliceViolation {
	int alpha, beta;

	InputConstructorAssignPartialVarNameNotMatchedSliceViolation(int x) {
		this.beta = x;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: primitive_array_local_var ===
class InputConstructorAssignPrimitiveArrayLocalVarSliceViolation {
	int alpha;
	int[] beta;

	InputConstructorAssignPrimitiveArrayLocalVarSliceViolation(int[] src) {
		final var arr = src;
		this.beta = arr;
		this.alpha = 1; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: primitive_local_var ===
class InputConstructorAssignPrimitiveLocalVarSliceViolation {
	int alpha, beta;

	InputConstructorAssignPrimitiveLocalVarSliceViolation(int x) {
		final var size = x + 1;
		this.beta = size;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: qualified_chain_dependency ===
class InputConstructorAssignQualifiedChainDependency {
	int alpha;
	String value;

	InputConstructorAssignQualifiedChainDependency(String value) {
		this.alpha = this.value.length(); // violation (warning): Assignment 'this.alpha' must appear after 'this.value' (dependency order).
		this.value = value;
	}
}
// === end ===

// === case: qualified_outer_this_not_dependency ===
class InputConstructorAssignQualifiedOuterThisSliceViolation {
	class Inner {
		int alpha, zeta;

		Inner() {
			this.zeta = 1;
			this.alpha = InputConstructorAssignQualifiedOuterThisSliceViolation.this.zeta; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
		}
	}

	int zeta;
}
// === end ===

// === case: qualified_own_this_dependency ===
class InputConstructorAssignQualifiedOwnThisSliceViolation {
	class Inner {
		int alpha, beta, zeta;

		Inner() {
			this.zeta = 1;
			this.beta = Inner.this.zeta;
			this.alpha = 2; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: read_of_field_written_earlier_reorders_rest ===
class InputConstructorAssignReadOfFieldWrittenEarlierReordersRestSliceViolation {
	int alpha, beta, zeta;

	InputConstructorAssignReadOfFieldWrittenEarlierReordersRestSliceViolation(int x) {
		this.zeta = x;
		this.beta = zeta;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: shared_line_statements ===
// skip-reason: cannot reorder assignments: multiple statements share a line
class InputConstructorAssignSharedLineStatementsSliceViolation {
	int alpha, beta;

	InputConstructorAssignSharedLineStatementsSliceViolation() {
		this.beta = 2; this.alpha = 1; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: split_after_equals_moves_both_lines ===
class InputConstructorAssignSplitAfterEqualsMovesBothLinesSliceViolation {
	int alpha, beta;

	InputConstructorAssignSplitAfterEqualsMovesBothLinesSliceViolation() {
		this.beta =
				1;
		this.alpha = 2; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: split_before_equals_both_multi_order ===
class InputConstructorAssignSplitBeforeEqualsBothMultiOrderSliceViolation {
	int alpha, beta;

	InputConstructorAssignSplitBeforeEqualsBothMultiOrderSliceViolation() {
		this.beta
				= 1;
		this.alpha
				= 2; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: split_before_equals_instance_init ===
class InputConstructorAssignSplitBeforeEqualsInstanceInitSliceViolation {
	int alpha, beta;

	{
		this.beta
				= 1;
		this.alpha = 2; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: split_before_equals_moves_both_lines ===
class InputConstructorAssignSplitBeforeEqualsMovesBothLinesSliceViolation {
	int alpha, beta;

	InputConstructorAssignSplitBeforeEqualsMovesBothLinesSliceViolation() {
		this.beta
				= 1;
		this.alpha = 2; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: split_before_equals_statement_between ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignSplitBeforeEqualsStatementBetweenSliceViolation {
	static class Box {
		int count;
	}

	final Box box = new Box();
	int alpha, beta;

	InputConstructorAssignSplitBeforeEqualsStatementBetweenSliceViolation(int a, int b) {
		this.beta = b;
		box.count
				= 3;
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: statement_after_second_assignment ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignStatementAfterSecondAssignmentSliceViolation {
	int alpha, beta, gamma;

	InputConstructorAssignStatementAfterSecondAssignmentSliceViolation(int a, int b, int c) {
		this.gamma = c;
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.gamma' (alphabetical order).
		foo();
		this.beta = b;
	}

	void foo() {}
}
// === end ===

// === case: statement_between_assignments ===
// skip-reason: cannot reorder assignments: an interleaved statement would change execution order
class InputConstructorAssignStatementBetweenAssignmentsSliceViolation {
	int alpha, beta;

	InputConstructorAssignStatementBetweenAssignmentsSliceViolation(int a, int b) {
		this.beta = b;
		System.out.println(a);
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: string_with_braces ===
class InputConstructorAssignStringWithBracesSliceViolation {
	String alpha, beta;

	InputConstructorAssignStringWithBracesSliceViolation(String a) {
		this.beta = "{}";
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: tail_local_reads_field_written_earlier_reorders ===
class InputConstructorAssignTailLocalReadsFieldWrittenEarlierSliceViolation {
	int alpha, beta;

	InputConstructorAssignTailLocalReadsFieldWrittenEarlierSliceViolation(int x) {
		this.beta = x;
		final var snapshot = beta;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: tail_local_reads_field_written_later_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignTailLocalReadsFieldWrittenLaterSliceViolation {
	int alpha, beta;

	InputConstructorAssignTailLocalReadsFieldWrittenLaterSliceViolation(int x) {
		final var snapshot = beta;
		this.beta = x;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: tail_local_reads_parameter_shadowing_field_reorders ===
class InputConstructorAssignTailLocalReadsParameterShadowingFieldSliceViolation {
	int alpha, beta;

	InputConstructorAssignTailLocalReadsParameterShadowingFieldSliceViolation(int beta, int x) {
		final var snapshot = beta;
		this.beta = x;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: tail_local_reads_qualified_field_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignTailLocalReadsQualifiedFieldSliceViolation {
	int alpha, beta;

	InputConstructorAssignTailLocalReadsQualifiedFieldSliceViolation(int x) {
		final var snapshot = this.beta;
		this.beta = x;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: text_block_escaped_quote ===
class InputConstructorAssignTextBlockEscapedQuoteSliceViolation {
	String alpha, beta;

	InputConstructorAssignTextBlockEscapedQuoteSliceViolation(String a) {
		this.beta = """
				he said \"hi\"
				""";
		this.alpha = a; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: text_block_multiple_braces ===
class InputConstructorAssignTextBlockMultipleBracesSliceViolation {
	String alpha, beta;

	InputConstructorAssignTextBlockMultipleBracesSliceViolation(String a) {
		this.beta = """
				{ } { }
				""";
		this.alpha = a; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: text_block_unbalanced_open_brace ===
class InputConstructorAssignTextBlockUnbalancedOpenBraceSliceViolation {
	String alpha, beta;

	InputConstructorAssignTextBlockUnbalancedOpenBraceSliceViolation(String a) {
		this.beta = """
				if (a != null) {
				""";
		this.alpha = a; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: text_block_with_brace ===
class InputConstructorAssignTextBlockWithBraceSliceViolation {
	String alpha, beta;

	InputConstructorAssignTextBlockWithBraceSliceViolation(String a) {
		this.beta = """
				}
				""";
		this.alpha = a; // violation: Simple assignment 'this.alpha' must appear before multi-line assignments.
	}
}
// === end ===

// === case: three_var_subgroups ===
class InputConstructorAssignThreeVarSubgroupsSliceViolation {
	int alpha, beta, gamma;

	InputConstructorAssignThreeVarSubgroupsSliceViolation(int x) {
		final var first = x + 1;
		final var second = x + 2;
		final var third = x + 3;
		this.alpha = first;
		this.gamma = third;
		this.beta = second; // violation: Assignment 'this.beta' must appear before 'this.gamma' (variable declaration order).
	}
}
// === end ===

// === case: unused_local_new_initializer_returns_skip ===
// skip-reason: cannot reorder assignments: relocating an unused local would move its initializer's side effects
class InputConstructorAssignUnusedLocalNewInitializerSliceViolation {
	int alpha, beta;

	InputConstructorAssignUnusedLocalNewInitializerSliceViolation(int a) {
		this.beta = a;
		final var spare = new StringBuilder();
		this.alpha = a; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: unused_local_var_tail ===
class InputConstructorAssignUnusedLocalVarTailSliceViolation {
	int alpha, beta;

	InputConstructorAssignUnusedLocalVarTailSliceViolation(int x) {
		final var unused = x + 1;
		this.beta = x;
		this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===