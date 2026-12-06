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
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_annotation ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueAnnotationSliceViolation {
	@D( // violation: Remove the redundant 'value =' from annotation '@D'.
			value = @B
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_blank_before ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlankBeforeSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.

			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			/* note */
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before_value_fallback ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeValueFallbackSliceViolation {
	@A( // note // violation: Remove the redundant 'value =' from annotation '@A'.
			/* keep */ value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_before_value_on_value_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentBeforeValueOnValueLineSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			/* keep */ value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_block_comment_crosses_before_value ===
// skip-reason: cannot simplify the annotation: a block comment inside it runs across lines
class InputRedundantAnnotationSyntaxMultiLineExplicitValueBlockCommentCrossesBeforeValueSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = /*
			note */ "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_close_on_value_line ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCloseOnValueLineSliceViolation {
	@C( // violation: Remove the redundant 'value =' from annotation '@C'.
			value = 5)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_after_eq ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentAfterEqSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = /* keep */ "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentAfterValueSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "x" /* keep */
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_comment_pushes_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueCommentPushesOverLimitSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			/* a comment long enough that folding it in is what crosses the limit */
			value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_deep_tab_indent_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueDeepTabIndentOverLimitSliceViolation {
	static class Inner {
		static class Deeper {
			@A( // violation: Remove the redundant 'value =' from annotation '@A'.
					value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
					+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			)
			int field;
		}
	}
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_eq ===
// skip-reason: cannot simplify the annotation: joining its lines would comment out the text after a // comment
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterEqSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = // note
			"x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_after_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentAfterValueSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "x" // note
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_line_comment_in_span ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueLineCommentInSpanSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			// note
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_comment_decoy ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineCommentDecoySliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			/*
			value = decoy
			*/
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_expr ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineExprSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "a"
			+ "b"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_multiline_expr_overflow ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueMultilineExprOverflowSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_no_spaces ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueNoSpacesSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value="x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_block_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineBlockCommentSliceViolation {
	@A( /* c */ // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_block_then_line_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineBlockThenLineCommentSliceViolation {
	@A( /* c */ // note // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_open_line_comment ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueOpenLineCommentSliceViolation {
	@A( // note // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "x"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_paren_value ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueParenValueSliceViolation {
	@C( // violation: Remove the redundant 'value =' from annotation '@C'.
			value = (1 + 2) * 3
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_text_block ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueTextBlockSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = """
			x"""
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_width_at_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWidthAtLimitSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_width_over_limit ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWidthOverLimitSliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			+ "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	)
	int field;
}
// === end ===

// === case: multi_line_explicit_value_with_array ===
class InputRedundantAnnotationSyntaxMultiLineExplicitValueWithArraySliceViolation {
	@A( // violation: Remove the redundant 'value =' from annotation '@A'.
			value = {"x", "y"}
	)
	int field;
}
// === end ===