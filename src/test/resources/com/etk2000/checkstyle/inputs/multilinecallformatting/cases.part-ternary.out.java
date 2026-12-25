package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: android_resource_id_question_two_after ===
class InputMultilineCallAndroidResourceIdQuestionTwoAfterSliceViolation {
	void m() {
		method(android.R.string.ok, true
				? "a"
				: "b"
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: colon_after_multiline_true_branch ===
class InputMultilineCallColonAfterMultilineTrueBranchSliceViolation {
	void m() {
		method(true
				? "a" + "b"
				: "c"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: colon_on_question_line ===
class InputMultilineCallTernaryPositionColonOnQuestionLineSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: colon_two_lines_after_true ===
class InputMultilineCallTernaryPositionColonTwoLinesAfterTrueSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: constructor_ternary_question_on_condition_line ===
class InputMultilineCallConstructorTernaryQuestionOnConditionLineSliceViolation {
	void m() {
		new Foo(true
				? "a"
				: "b"
		);
	}
}
// === end ===

// === case: false_branch_multiline ===
class InputMultilineCallFalseBranchMultilineSliceViolation {
	void m() {
		method(true
				? "a"
				: "b" + "c"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: nested_ternary_false_branch_preserved ===
class InputMultilineCallNestedTernaryFalseBranchPreservedSliceViolation {
	void m() {
		method(true
				? "a"
				: (b ? "c" : "d")
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: question_after_multiline_condition ===
class InputMultilineCallQuestionAfterMultilineConditionSliceViolation {
	void m() {
		method(a && b
				? "c"
				: "d"
		);
	}

	void method(Object o) {
	}
}
// === end ===

// === case: question_and_colon_both_shared ===
class InputMultilineCallQuestionAndColonBothSharedSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: question_on_condition_line ===
class InputMultilineCallTernaryPositionQuestionOnConditionLineSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: question_two_lines_after_condition ===
class InputMultilineCallTernaryPositionQuestionTwoLinesAfterConditionSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: resource_id_colon_on_question_line ===
class InputMultilineCallResourceIdColonOnQuestionLineSliceViolation {
	void m() {
		method(R.string.ok, true
				? "a"
				: "b"
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: resource_id_ternary_not_on_opening ===
class InputMultilineCallThisTernaryResourceIdNotOnOpeningSliceViolation {
	void m() {
		method(R.string.ok, true
				? "a"
				: "b"
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: single_line_ternary_wrong_close ===
class InputMultilineCallTernarySingleLineTernaryWrongCloseSliceViolation {
	void m() {
		method(true ? "a" : "b");
	}

	void method(Object a) {
	}
}
// === end ===

// === case: super_ternary_question_on_condition_line ===
class InputMultilineCallSuperTernaryQuestionOnConditionLineSliceViolation extends SuperTernaryBase {
	InputMultilineCallSuperTernaryQuestionOnConditionLineSliceViolation() {
		super(true
				? "a"
				: "b"
		);
	}
}
// === end ===

// === case: ternary_block_comment_branch ===
class InputMultilineCallTernaryBlockCommentBranchSliceViolation {
	void m() {
		method(true
				? /* line1
				line2 */ "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_branch_string_with_operators ===
class InputMultilineCallTernaryBranchStringWithOperatorsSliceViolation {
	void m() {
		method(true
				? "x ? y"
				: "z )"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_closing_over_120 ===
class InputMultilineCallTernaryClosingOver120SliceViolation {
	void m() {
		method(true
				? "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_colon_and_closing ===
class InputMultilineCallTernaryColonAndClosingSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_dot_chain_true_branch ===
class InputMultilineCallTernaryDotChainTrueBranchSliceViolation {
	void m() {
		method(true
				? obj.toString()
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_exactly_120 ===
class InputMultilineCallTernaryExactly120SliceViolation {
	void m() {
		method(true
				? "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_formatted_text_block_receiver ===
class InputMultilineCallTernaryFormattedTextBlockReceiverSliceViolation {
	String m(boolean flag) {
		return """
				abc %s
				""".formatted(flag
						? "a"
						: "b"
				);
	}
}
// === end ===

// === case: ternary_multiline_condition_comment_swallow ===
// skip-reason: cannot re-lay-out the ternary: a comment on a joined line would swallow the rest
class InputMultilineCallTernaryMultilineConditionCommentSwallowSliceViolation {
	void m() {
		method(cond1 + // note
				cond2 ?
				"a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_multiline_condition_nested_call ===
class InputMultilineCallTernaryMultilineConditionNestedCallSliceViolation {
	void m() {
		method(value(a, b)
				? "x"
				: "y"
		);
	}

	void method(Object a) {
	}

	Object value(Object a, Object b) {
		return a;
	}
}
// === end ===

// === case: ternary_not_on_opening ===
class InputMultilineCallTernaryNotOnOpeningSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_not_on_opening_and_question ===
class InputMultilineCallTernaryNotOnOpeningAndQuestionSliceViolation {
	void m() {
		method(true
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_on_closing ===
class InputMultilineCallTernaryOnClosingSliceViolation {
	void m() {
		method(true ? "a" : "b");
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_over_120 ===
class InputMultilineCallTernaryOver120SliceViolation {
	void m() {
		method(true
				? "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_blank_line_before_colon ===
class InputMultilineCallTernaryParenthesizedConditionBlankLineBeforeColonSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_blank_line_before_question ===
class InputMultilineCallTernaryParenthesizedConditionBlankLineBeforeQuestionSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_closing ===
class InputMultilineCallTernaryParenthesizedConditionClosingSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b) ? x : y);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_colon_on_question_line ===
class InputMultilineCallTernaryParenthesizedConditionColonOnQuestionLineSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_not_on_opening ===
class InputMultilineCallTernaryParenthesizedConditionNotOnOpeningSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_over_lines_question_on_last ===
class InputMultilineCallTernaryParenthesizedConditionOverLinesQuestionOnLastSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_question_on_condition_line ===
class InputMultilineCallTernaryParenthesizedConditionQuestionOnConditionLineSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_condition_wrong_close ===
class InputMultilineCallTernaryParenthesizedConditionWrongCloseSliceViolation {
	void m(boolean a, boolean b, int x, int y) {
		take((a && b) ? x : y);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_parenthesized_true_branch_colon_on_last_line ===
class InputMultilineCallTernaryParenthesizedTrueBranchColonOnLastLineSliceViolation {
	void m(boolean a, int x, int y, int z) {
		take(a
				? (x + z)
				: y
		);
	}

	void take(int value) {
	}
}
// === end ===

// === case: ternary_single_line_fits ===
class InputMultilineCallTernarySingleLineFitsSliceViolation {
	void m() {
		method(true ? "a" : "b");
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_single_line_over_120 ===
class InputMultilineCallTernarySingleLineOver120SliceViolation {
	void m() {
		method(true
				? "aLongEnoughStringLiteralValueThatMakesTheCollapsedTernaryExpressionExceedOneHundredTwentyColumnsForSure"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_textblock_branch ===
class InputMultilineCallTernaryTextblockBranchSliceViolation {
	void m() {
		method(true
				? """
				abc"""
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_textblock_branch_question_ends_line ===
class InputMultilineCallTernaryTextblockBranchQuestionEndsLineSliceViolation {
	void m() {
		method(true
				? """
				abc"""
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_textblock_false_branch ===
class InputMultilineCallTernaryTextblockFalseBranchSliceViolation {
	void m() {
		method(true
				? "a"
				: """
				abc"""
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_textblock_false_branch_colon_ends_line ===
class InputMultilineCallTernaryTextblockFalseBranchColonEndsLineSliceViolation {
	void m() {
		method(true
				? "a"
				: """
				abc"""
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: ternary_trailing_comment ===
class InputMultilineCallTernaryTrailingCommentSliceViolation {
	void m() {
		method(true // note
				? "a"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: this_question_on_condition_line ===
class InputMultilineCallThisQuestionOnConditionLineSliceViolation {
	void m() {
		method(this, true
				? "a"
				: "b"
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: this_single_line_ternary_wrong_close ===
class InputMultilineCallThisTernarySingleLineWrongCloseSliceViolation {
	void m() {
		method(this, true ? "a" : "b");
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: this_ternary_not_on_opening ===
class InputMultilineCallThisTernaryNotOnOpeningSliceViolation {
	void m() {
		method(this, true
				? "a"
				: "b"
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: this_ternary_on_closing ===
class InputMultilineCallThisTernaryOnClosingSliceViolation {
	void m() {
		method(this, true ? "a" : "b");
	}

	void method(Object a, Object b) {
	}
}
// === end ===