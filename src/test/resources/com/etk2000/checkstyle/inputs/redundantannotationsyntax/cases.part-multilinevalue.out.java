package com.etk2000.checkstyle.inputs.redundantannotationsyntax;

@interface A {
	String[] value();
}
@interface B {}
@interface C {
	int value();
}
@interface D {
	B value();
}
@interface Dbl {
	double value();
}
@interface E {
	B[] value();
}
@interface F {
	D value();
}
@interface G {
	D[] value();
}
@interface Ä {
	int value() default 0;
}
class 𝕏Box {}

// === case: multi_line_explicit_value_already_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueAlreadyOverLimitSliceViolation {
	@A(
			"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_annotation ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueAnnotationSliceViolation {
	@D(@B)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_blank_before ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlankBeforeSliceViolation {
	@A("x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_blank_line_before_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlankLineBeforeEqSliceViolation {
	@A("x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_blank_line_before_eq_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlankLineBeforeEqCommentAfterValueSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_after_eq_value_below ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentAfterEqValueBelowSliceViolation {
	@A(/* note */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeSliceViolation {
	@A(/* note */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before_value_fallback ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeValueFallbackSliceViolation {
	@A( // note
			/* keep */ "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before_value_on_value_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeValueOnValueLineSliceViolation {
	@A(/* keep */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_crosses_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentCrossesAfterValueSliceViolation {
	@A(
			"x" /* a
			b */
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_crosses_before_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentCrossesBeforeValueSliceViolation {
	@A(
			/*
			note */ "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_crosses_between_key_and_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentCrossesBetweenKeyAndEqSliceViolation {
	@A(
			/*
			note */ "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_crosses_between_key_and_eq_on_open_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentCrossesBetweenKeyAndEqOnOpenLineSliceViolation {
	@A( /*
			note */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_glued_before_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentGluedBeforeEqSliceViolation {
	@A(/* c */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_glued_before_eq_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentGluedBeforeEqCommentAfterValueSliceViolation {
	@A(
			/* c */"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_then_line_comment_between_key_and_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockThenLineCommentBetweenKeyAndValueSliceViolation {
	@A(
			/* a */ // b
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_close_on_value_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCloseOnValueLineSliceViolation {
	@C(5)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_after_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentAfterEqSliceViolation {
	@A(/* keep */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentAfterValueSliceViolation {
	@A("x" /* keep */)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_pushes_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentPushesOverLimitSliceViolation {
	@A(
			/* a comment long enough that folding it in is what crosses the limit */
			"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_deep_tab_indent_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueDeepTabIndentOverLimitSliceViolation {
	static class Inner {
		static class Deeper {
			@A(
					"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
					+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			)
			int field;
		}
	}
}
// === end ===

// === case: multi_line_explicit_value_eq_on_own_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueEqOnOwnLineSliceViolation {
	@A("x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_eq_on_own_line_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueEqOnOwnLineCommentAfterValueSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_key_and_value_split_collapse_widens ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueKeyAndValueSplitCollapseWidensSliceViolation {
	@interface SomeAnnotationWithAFairlyLongName {
		String value();
	}

	@SomeAnnotationWithAFairlyLongName(
		"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_key_and_value_split_eq_on_value_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueKeyAndValueSplitEqOnValueLineSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_key_and_value_split_key_on_own_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueKeyAndValueSplitKeyOnOwnLineSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_key_and_value_split_trailing_line_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueKeyAndValueSplitTrailingLineCommentSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqSliceViolation {
	@A(
			// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq_at_column_0 ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqAtColumn0SliceViolation {
	@A(
// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq_directive ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqDirectiveSliceViolation {
	@A(
			// NOSONAR
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq_no_space ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqNoSpaceSliceViolation {
	@A( // note
			"x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq_on_open_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqOnOpenLineSliceViolation {
	@A( // note
			"x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq_text_block_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqTextBlockValueSliceViolation {
	@A(
			// note
			"""
			x"""
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_key ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterKeySliceViolation {
	@A(
			// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_key_on_open_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterKeyOnOpenLineSliceViolation {
	@A( // note
			"x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterValueSliceViolation {
	@A(
			"x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_in_span ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentInSpanSliceViolation {
	@A(
			// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_own_line_between_eq_and_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentOwnLineBetweenEqAndValueSliceViolation {
	@A(
			// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_own_line_between_key_and_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentOwnLineBetweenKeyAndEqSliceViolation {
	@A(
			// note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_comment_decoy ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineCommentDecoySliceViolation {
	@A(
			/*
			value = decoy
			*/
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_expr ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineExprSliceViolation {
	@A("a" + "b")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_expr_overflow ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineExprOverflowSliceViolation {
	@A(
			"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_no_spaces ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueNoSpacesSliceViolation {
	@A("x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_block_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineBlockCommentSliceViolation {
	@A(/* c */ "x")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_block_then_line_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineBlockThenLineCommentSliceViolation {
	@A( /* c */ // note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineCommentSliceViolation {
	@A( // note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_comment_value_below ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineCommentValueBelowSliceViolation {
	@A( // note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_padded_equals ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValuePaddedEqualsSliceViolation {
	@A("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_paren_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueParenValueSliceViolation {
	@C((1 + 2) * 3)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_text_block ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueTextBlockSliceViolation {
	@A(
			"""
			x"""
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_width_at_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWidthAtLimitSliceViolation {
	@A("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" + "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb")
	int field;
}
// === end ===

// === case: multi_line_explicit_value_width_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWidthOverLimitSliceViolation {
	@A(
			"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_with_array ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWithArraySliceViolation {
	@A({"x", "y"})
	int field;
}
// === end ===