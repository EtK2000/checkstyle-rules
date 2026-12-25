package com.etk2000.checkstyle.inputs.emptybody;

// === case: body ===
class InputEmptyBodyViolation {
	void emptyElse(int x) {
		if (x > 0)
			System.out.println("positive");
		else { // violation: Remove the empty else body.
		}
	}

	void emptyElseIfBlock(int x) {
		if (x > 0)
			System.out.println("positive");
		else if (x < 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}

	void emptyElseIfStatement(int x) {
		if (x > 0)
			System.out.println("positive");
		else if (x < 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	void emptyElseIfStatementNextLine(int x) {
		if (x > 0)
			System.out.println("positive");
		else if (x < 0) // violation: Remove the empty if body (preserve any side effects in the condition).
			;
	}

	void emptyElseStatement(int x) {
		if (x > 0)
			System.out.println("positive");
		else; // violation: Remove the empty else body.
	}

	void emptyElseStatementNextLine(int x) {
		if (x > 0)
			System.out.println("positive");
		else // violation: Remove the empty else body.
			;
	}

	void emptyIfBlock(int x) {
		if (x > 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}

	void emptyIfStatement(int x) {
		if (x > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	void emptyIfStatementNextLine(int x) {
		if (x > 0) // violation: Remove the empty if body (preserve any side effects in the condition).
			;
	}

	void emptyIfWithSideEffects(int x) {
		if (++x > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: do_side_effect_condition_warns ===
class InputEmptyBodyDoSideEffectConditionWarnsSliceViolation {
	void m() {
		do; // violation (warning): Consider removing the empty do-while body (preserve any side effects in the condition).
		while (next());
	}

	boolean next() {
		return false;
	}
}
// === end ===

// === case: else_if_chain_tail_removed ===
class InputEmptyBodyElseIfChainTailRemovedSliceViolation {
	void m(boolean a, boolean b, boolean c) {
		if (a)
			System.out.println("a");
		else if (b)
			System.out.println("b");
		else if (c) { // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}
}
// === end ===

// === case: else_if_condition_side_effect_returns_skip ===
// skip-reason: cannot remove the construct: the condition's side effect would move out of the else branch and run unconditionally
class InputEmptyBodyElseIfConditionSideEffectReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0)
			System.out.println("positive");
		else if (++x < 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}
}
// === end ===

// === case: else_if_merge_keeps_reason_on_long_line ===
// skip-reason: cannot remove the construct: a comment inside it would be lost
class InputEmptyBodyElseIfMergeKeepsReasonOnLongLineSliceViolation {
	void m(boolean first, boolean second) {
		if (first)
			System.out.println("first");
		else
			if (second) { // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww // violation: Remove the empty if body (preserve any side effects in the condition).
			}
	}
}
// === end ===

// === case: else_in_braceless_then_returns_skip ===
// skip-reason: cannot remove the else: a later else would bind to a nearer if
class InputEmptyBodyElseInBracelessThenReturnsSkipSliceViolation {
	void m(boolean a, boolean b) {
		if (a)
			if (b)
				System.out.println("both");
			else { // violation: Remove the empty else body.
			}
		else
			System.out.println("neither");
	}
}
// === end ===

// === case: for_condition_call_warns ===
class InputEmptyBodyForConditionCallWarnsSliceViolation {
	void m() {
		for (var i = 0; next(); ++i); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}

	boolean next() {
		return false;
	}
}
// === end ===

// === case: for_each_side_effecting_iterable_warns ===
// imports: java.util.List
class InputEmptyBodyForEachSideEffectingIterableWarnsSliceViolation {
	List<String> items() {
		return null;
	}

	void m() {
		for (var s : items()); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}
}
// === end ===

// === case: for_init_call_warns ===
class InputEmptyBodyForInitCallWarnsSliceViolation {
	int compute() {
		return 0;
	}

	void m() {
		for (var i = compute(); i < 3; ++i); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}
}
// === end ===

// === case: for_init_expression_list_warns ===
class InputEmptyBodyForInitExpressionListWarnsSliceViolation {
	void m() {
		int i;
		for (i = 0; i < 3; ++i); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}
}
// === end ===

// === case: for_iterator_array_element_warns ===
class InputEmptyBodyForIteratorArrayElementWarnsSliceViolation {
	void m(int[] data) {
		for (var i = 0; i < data.length; ++data[i]); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}
}
// === end ===

// === case: for_iterator_calls_method_warns ===
class InputEmptyBodyForIteratorCallsMethodWarnsSliceViolation {
	void m() {
		for (var i = 0; i < 3; step()); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}

	void step() {
		System.out.println("step");
	}
}
// === end ===

// === case: for_update_mutates_outer_variable_warns ===
class InputEmptyBodyForUpdateMutatesOuterVariableWarnsSliceViolation {
	void m(int x) {
		for (var i = 0; i < 3; ++x); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}
}
// === end ===

// === case: if_array_creation_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfArrayCreationConditionReturnsSkipSliceViolation {
	void m(int size) {
		if (new int[size] != null); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_array_creation_dimension_call_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfArrayCreationDimensionCallReturnsSkipSliceViolation {
	void m() {
		if (new int[size()].length > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	int size() {
		return 1;
	}
}
// === end ===

// === case: if_array_index_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfArrayIndexConditionReturnsSkipSliceViolation {
	void m(int[] values, int i) {
		if (values[i] > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_braced_with_block_comment_inside_returns_skip ===
// skip-reason: cannot remove the construct: a comment inside it would be lost
class InputEmptyBodyIfBracedWithBlockCommentInsideReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
			/* the caller already handled it */
		}
	}
}
// === end ===

// === case: if_braced_with_comment_before_close_brace_returns_skip ===
// skip-reason: cannot remove the construct: a comment inside it would be lost
class InputEmptyBodyIfBracedWithCommentBeforeCloseBraceReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
		/* the caller already handled it */ }
	}
}
// === end ===

// === case: if_braced_with_line_comment_on_opener_returns_skip ===
// skip-reason: cannot remove the construct: a comment inside it would be lost
class InputEmptyBodyIfBracedWithLineCommentOnOpenerReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0) { // the caller already handled it // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}
}
// === end ===

// === case: if_call_qualified_inner_creation_hoists_whole ===
class InputEmptyBodyIfCallQualifiedInnerCreationHoistsWholeSliceViolation {
	class Inner {
	}

	void m() {
		if (make().new Inner() != null); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	InputEmptyBodyIfCallQualifiedInnerCreationHoistsWholeSliceViolation make() {
		return this;
	}
}
// === end ===

// === case: if_cast_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfCastConditionReturnsSkipSliceViolation {
	void m(Object value) {
		if ((String) value != null); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_assignment_hoists_assignment ===
class InputEmptyBodyIfConditionAssignmentHoistsAssignmentSliceViolation {
	int compute() {
		return 1;
	}

	void m(int x) {
		if ((x = compute()) > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_boolean_negated_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionBoxedBooleanNegatedReturnsSkipSliceViolation {
	void m(Boolean flag) {
		if (!flag); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_boolean_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionBoxedBooleanReturnsSkipSliceViolation {
	void m(Boolean flag) {
		if (flag); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_call_result_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionBoxedCallResultReturnsSkipSliceViolation {
	void m() {
		if (ready()); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	Boolean ready() {
		return null;
	}
}
// === end ===

// === case: if_condition_boxed_integer_compared_with_null_removed ===
class InputEmptyBodyIfConditionBoxedIntegerComparedWithNullRemovedSliceViolation {
	void m(Integer n) {
		if (n == null); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_integer_comparison_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionBoxedIntegerComparisonReturnsSkipSliceViolation {
	void m(Integer n) {
		if (n > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_integer_equals_zero_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionBoxedIntegerEqualsZeroReturnsSkipSliceViolation {
	void m(Integer n) {
		if (n == 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_boxed_reference_equality_removed ===
class InputEmptyBodyIfConditionBoxedReferenceEqualityRemovedSliceViolation {
	void m(Integer a, Integer b) {
		if (a == b); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_concatenates_object_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionConcatenatesObjectReturnsSkipSliceViolation {
	void m(Object o, String suffix, String s) {
		if (o + suffix == s); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_concatenates_string_and_int_removed ===
class InputEmptyBodyIfConditionConcatenatesStringAndIntRemovedSliceViolation {
	void m(String s, int i, String t) {
		if (s + i == t); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_generic_result_unproven_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfConditionGenericResultUnprovenReturnsSkipSliceViolation {
	void m(int n) {
		if (pick(n) > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	<T> T pick(T value) {
		return value;
	}
}
// === end ===

// === case: if_condition_primitive_boolean_removed ===
class InputEmptyBodyIfConditionPrimitiveBooleanRemovedSliceViolation {
	void m(boolean flag) {
		if (flag); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_condition_primitive_call_result_hoisted ===
class InputEmptyBodyIfConditionPrimitiveCallResultHoistedSliceViolation {
	void m() {
		if (ready()); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	boolean ready() {
		return true;
	}
}
// === end ===

// === case: if_condition_two_calls_hoists_both ===
class InputEmptyBodyIfConditionTwoCallsHoistsBothSliceViolation {
	int first() {
		return 1;
	}

	void m() {
		if (first() > second()); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	int second() {
		return 2;
	}
}
// === end ===

// === case: if_division_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfDivisionConditionReturnsSkipSliceViolation {
	void m(int a, int b) {
		if (a / b > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_division_inside_hoisted_call_hoists_call ===
class InputEmptyBodyIfDivisionInsideHoistedCallHoistsCallSliceViolation {
	boolean check(int value) {
		return value > 0;
	}

	void m(int a, int b) {
		if (check(a / b)); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_in_braced_block_with_siblings_removed ===
class InputEmptyBodyIfInBracedBlockWithSiblingsRemovedSliceViolation {
	void m(boolean busy, boolean ready) {
		if (ready) {
			if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
			System.out.println("first");
			System.out.println("second");
		}
	}
}
// === end ===

// === case: if_in_braceless_do_returns_skip ===
// skip-reason: cannot remove the construct: its enclosing clause would be left without a body
class InputEmptyBodyIfInBracelessDoReturnsSkipSliceViolation {
	void m(boolean busy, int x) {
		do
			if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
		while (x > 0);
	}
}
// === end ===

// === case: if_in_braceless_for_returns_skip ===
// skip-reason: cannot remove the construct: its enclosing clause would be left without a body
class InputEmptyBodyIfInBracelessForReturnsSkipSliceViolation {
	void m(boolean busy) {
		for (var i = 0; i < 3; ++i)
			if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_in_braceless_if_returns_skip ===
// skip-reason: cannot remove the construct: its enclosing clause would be left without a body
class InputEmptyBodyIfInBracelessIfReturnsSkipSliceViolation {
	void m(boolean busy, boolean ready) {
		if (ready)
			if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_in_braceless_while_returns_skip ===
// skip-reason: cannot remove the construct: its enclosing clause would be left without a body
class InputEmptyBodyIfInBracelessWhileReturnsSkipSliceViolation {
	void m(boolean busy, int x) {
		while (x > 0)
			if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_in_labelled_statement_returns_skip ===
// skip-reason: cannot remove the construct: its enclosing clause would be left without a body
class InputEmptyBodyIfInLabelledStatementReturnsSkipSliceViolation {
	void m(boolean busy) {
		skip:
		if (busy); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_multiline_side_effect_returns_skip ===
// skip-reason: cannot remove the construct: the condition's side effect spans multiple lines
class InputEmptyBodyIfMultilineSideEffectReturnsSkipSliceViolation {
	int count() {
		return 1;
	}

	void m() {
		if (self() // violation: Remove the empty if body (preserve any side effects in the condition).
				.count() > 0);
	}

	InputEmptyBodyIfMultilineSideEffectReturnsSkipSliceViolation self() {
		return this;
	}
}
// === end ===

// === case: if_multiplication_condition_removed ===
class InputEmptyBodyIfMultiplicationConditionRemovedSliceViolation {
	void m(int a, int b) {
		if (a * b > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_or_short_circuit_side_effect_returns_skip ===
// skip-reason: cannot remove the construct: the condition's side effect sits under a short-circuit operator
class InputEmptyBodyIfOrShortCircuitSideEffectReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0 || next()); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	boolean next() {
		return false;
	}
}
// === end ===

// === case: if_other_object_field_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfOtherObjectFieldConditionReturnsSkipSliceViolation {
	int count;

	void m(InputEmptyBodyIfOtherObjectFieldConditionReturnsSkipSliceViolation other) {
		if (other.count > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_outer_this_field_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfOuterThisFieldConditionReturnsSkipSliceViolation {
	class Inner {
		void m(int count) {
			if (InputEmptyBodyIfOuterThisFieldConditionReturnsSkipSliceViolation.this.count > count); // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}

	int count;
}
// === end ===

// === case: if_qualified_inner_creation_hoists_whole ===
class InputEmptyBodyIfQualifiedInnerCreationHoistsWholeSliceViolation {
	class Inner {
	}

	void m(InputEmptyBodyIfQualifiedInnerCreationHoistsWholeSliceViolation outer) {
		if (outer.new Inner() != null); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_qualified_instanceof_type_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfQualifiedInstanceofTypeReturnsSkipSliceViolation {
	static class Holder {
	}

	void m(Object value) {
		if (value instanceof InputEmptyBodyIfQualifiedInstanceofTypeReturnsSkipSliceViolation.Holder); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_remainder_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfRemainderConditionReturnsSkipSliceViolation {
	void m(int a) {
		if (a % 2 == 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_semi_with_comment_above_still_violates ===
class InputEmptyBodyIfSemiWithCommentAboveStillViolatesSliceViolation {
	void m(int x) {
		// a comment above annotates the clause, it does not mark the body deliberate
		if (x > 0) // violation: Remove the empty if body (preserve any side effects in the condition).
			;
	}
}
// === end ===

// === case: if_sharing_line_with_lambda_body_returns_skip ===
// skip-reason: cannot remove the construct: it shares its first or last line with other code
class InputEmptyBodyIfSharingLineWithLambdaBodyReturnsSkipSliceViolation {
	void m(int x) {
		final Runnable r = () -> { if (x > 0); }; // violation: Remove the empty if body (preserve any side effects in the condition).
		r.run();
	}
}
// === end ===

// === case: if_short_circuit_side_effect_returns_skip ===
// skip-reason: cannot remove the construct: the condition's side effect sits under a short-circuit operator
class InputEmptyBodyIfShortCircuitSideEffectReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0 && next()); // violation: Remove the empty if body (preserve any side effects in the condition).
	}

	boolean next() {
		return false;
	}
}
// === end ===

// === case: if_static_field_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfStaticFieldConditionReturnsSkipSliceViolation {
	static class Holder {
		static int count;
	}

	void m() {
		if (Holder.count > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_super_field_condition_returns_skip ===
// skip-reason: cannot remove the construct: evaluating its condition can throw or initialize a class
class InputEmptyBodyIfSuperFieldConditionReturnsSkipSliceViolation {
	static class Base {
		int count;
	}

	static class Sub extends Base {
		void m(int count) {
			if (super.count > count); // violation: Remove the empty if body (preserve any side effects in the condition).
		}
	}
}
// === end ===

// === case: if_ternary_side_effect_returns_skip ===
// skip-reason: cannot remove the construct: the condition's side effect sits under a short-circuit operator
class InputEmptyBodyIfTernarySideEffectReturnsSkipSliceViolation {
	int compute() {
		return 1;
	}

	void m(int x) {
		if (compute() > (x > 0 ? 1 : 2)); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_this_field_condition_removed ===
class InputEmptyBodyIfThisFieldConditionRemovedSliceViolation {
	int count;

	void m(int count) {
		if (this.count > count); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: if_trailing_comment_after_close_brace ===
class InputEmptyBodyIfTrailingCommentAfterCloseBraceSliceViolation {
	void m(int x) {
		if (x > 0) { // violation: Remove the empty if body (preserve any side effects in the condition).
		} // the branch is unreachable
	}
}
// === end ===

// === case: if_with_else_branch_returns_skip ===
// skip-reason: cannot remove the empty if body: its else branch would have to be re-attached to a negated condition
class InputEmptyBodyIfWithElseBranchReturnsSkipSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Remove the empty if body (preserve any side effects in the condition).
			;
		else
			System.out.println(x);
	}
}
// === end ===

// === case: initializer ===
class InputEmptyInitializerViolation {
	static {} // violation: Remove the empty static initializer block.
}

class InputEmptyInitializerStaticTwoLinesViolation {
	static { // violation: Remove the empty static initializer block.
	}
}

class InputEmptyInitializerInstanceViolation {
	{} // violation: Remove the empty instance initializer block.
}

class InputEmptyInitializerInstanceTwoLinesViolation {
	{ // violation: Remove the empty instance initializer block.
	}
}
// === end ===

// === case: loop_warns ===
// imports: java.util.List
class InputEmptyLoopViolation {
	void emptyDoWhileBlock(int x) {
		do { // violation (warning): Consider removing the empty do-while body (preserve any side effects in the condition).
		} while (x > 0);
	}

	void emptyDoWhileStatement(int x) {
		do; // violation (warning): Consider removing the empty do-while body (preserve any side effects in the condition).
		while (x > 0);
	}

	void emptyForBlock(int x) {
		for (int i = 0; i < x; ++i) { // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
		}
	}

	void emptyForEachStatement(List<String> list) {
		for (String s : list); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}

	void emptyForStatement(int x) {
		for (int i = 0; i < x; ++i); // violation (warning): Consider removing the empty for body (preserve any side effects in the condition/update).
	}

	void emptyWhileBlock(int x) {
		while (x > 0) { // violation (warning): Consider removing the empty while body (preserve any side effects in the condition).
		}
	}

	void emptyWhileStatement(int x) {
		while (x > 0); // violation (warning): Consider removing the empty while body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: mixed_severity ===
class InputEmptyBodyMixedSeverityViolation {
	void m(int x) {
		while (x > 0); // violation (warning): Consider removing the empty while body (preserve any side effects in the condition).
		if (x > 0); // violation: Remove the empty if body (preserve any side effects in the condition).
	}
}
// === end ===

// === case: stray_semi_alone ===
class InputEmptyBodyStraySemiAloneSliceViolation {
	void m(int x) {
		System.out.println(x);
		; // violation: Remove the stray empty statement.
	}
}
// === end ===

// === case: stray_semi_in_nested_block ===
class InputEmptyBodyStraySemiInNestedBlockSliceViolation {
	void m(int x) {
		{
			System.out.println(x);
			; // violation: Remove the stray empty statement.
		}
	}
}
// === end ===

// === case: stray_semi_in_static_init ===
class InputEmptyBodyStraySemiInStaticInitSliceViolation {
	static {
		System.out.println("init");
		; // violation: Remove the stray empty statement.
	}
}
// === end ===

// === case: stray_semi_in_switch_rule_block ===
class InputEmptyBodyStraySemiInSwitchRuleBlockSliceViolation {
	void m(int x) {
		switch (x) {
			case 1 -> {
				System.out.println(x);
				System.out.println(-x);
				; // violation: Remove the stray empty statement.
			}
			default -> System.out.println(0);
		}
	}
}
// === end ===

// === case: stray_semi_sharing_line_with_braces ===
class InputEmptyBodyStraySemiSharingLineWithBracesSliceViolation {
	void m() {
		{ ; } // violation: Remove the stray empty statement.
	}
}
// === end ===

// === case: stray_semi_with_trailing_comment ===
class InputEmptyBodyStraySemiWithTrailingCommentSliceViolation {
	void m(int x) {
		System.out.println(x);
		; // a note that outlives the semicolon // violation: Remove the stray empty statement.
	}
}
// === end ===

// === case: while_condition_call_warns ===
class InputEmptyBodyWhileConditionCallWarnsSliceViolation {
	void m() {
		while (next()); // violation (warning): Consider removing the empty while body (preserve any side effects in the condition).
	}

	boolean next() {
		return false;
	}
}
// === end ===

// === case: while_in_braceless_else_warns ===
class InputEmptyBodyWhileInBracelessElseWarnsSliceViolation {
	void m(boolean ready, int x) {
		if (ready)
			System.out.println("ready");
		else
			while (x > 0); // violation (warning): Consider removing the empty while body (preserve any side effects in the condition).
	}
}
// === end ===