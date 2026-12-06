package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: multiline_cond_atomic_forward ===
class InputPreferDirectBooleanReturnMultilineCondAtomicForwardSliceViolation {
	boolean m(String s) {
		return s.isEmpty();
	}
}
// === end ===

// === case: multiline_cond_atomic_negated ===
class InputPreferDirectBooleanReturnMultilineCondAtomicNegatedSliceViolation {
	boolean m(String s) {
		return !s.isEmpty();
	}
}
// === end ===

// === case: multiline_cond_block_comment_inline ===
class InputPreferDirectBooleanReturnMultilineCondBlockCommentInlineSliceViolation {
	boolean m(boolean a, boolean b) {
		return a /* note */ && b;
	}
}
// === end ===

// === case: multiline_cond_block_comment_spans ===
class InputPreferDirectBooleanReturnMultilineCondBlockCommentSpansSliceViolation {
	boolean m(boolean a, boolean b) {
		return a /* spanning block */ && b;
	}
}
// === end ===

// === case: multiline_cond_braced_body ===
class InputPreferDirectBooleanReturnMultilineCondBracedBodySliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_braced_else ===
class InputPreferDirectBooleanReturnMultilineCondBracedElseSliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_break_before_dot ===
class InputPreferDirectBooleanReturnMultilineCondBreakBeforeDotSliceViolation {
	boolean m(String s) {
		return s.isEmpty();
	}
}
// === end ===

// === case: multiline_cond_char_paren ===
class InputPreferDirectBooleanReturnMultilineCondCharParenSliceViolation {
	boolean m(char c, boolean flag) {
		return c == ')' && flag;
	}
}
// === end ===

// === case: multiline_cond_comment_only_line ===
class InputPreferDirectBooleanReturnMultilineCondCommentOnlyLineSliceViolation {
	boolean m(boolean flag) {
		return flag; // comment
	}
}
// === end ===

// === case: multiline_cond_deep_indent ===
class InputPreferDirectBooleanReturnMultilineCondDeepIndentSliceViolation {
	class Inner1 {
		class Inner2 {
			boolean m(boolean a, boolean b) {
				return a && b;
			}
		}
	}
}
// === end ===

// === case: multiline_cond_empty_comment ===
class InputPreferDirectBooleanReturnMultilineCondEmptyCommentSliceViolation {
	boolean m(boolean flag) {
		return flag;
	}
}
// === end ===

// === case: multiline_cond_inline_body ===
class InputPreferDirectBooleanReturnMultilineCondInlineBodySliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_inline_body_else_unbraced ===
class InputPreferDirectBooleanReturnMultilineCondInlineBodyElseUnbracedSliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_line_comment_middle ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentMiddleSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		return a && b && c; // middle
	}
}
// === end ===

// === case: multiline_cond_line_comment_negated ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentNegatedSliceViolation {
	boolean m(boolean a, boolean b) {
		return !(a && b); // note
	}
}
// === end ===

// === case: multiline_cond_line_comment_nonatomic ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentNonatomicSliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b; // note
	}
}
// === end ===

// === case: multiline_cond_line_comment_relocated ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentRelocatedSliceViolation {
	boolean m(boolean flag) {
		return flag; // comment
	}
}
// === end ===

// === case: multiline_cond_multi_comments ===
class InputPreferDirectBooleanReturnMultilineCondMultiCommentsSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		return a && b && c; // c1 c2
	}
}
// === end ===

// === case: multiline_cond_negated_nonatomic ===
class InputPreferDirectBooleanReturnMultilineCondNegatedNonatomicSliceViolation {
	boolean m(boolean a, boolean b) {
		return !(a && b);
	}
}
// === end ===

// === case: multiline_cond_nested_parens_spanning ===
class InputPreferDirectBooleanReturnMultilineCondNestedParensSpanningSliceViolation {
	boolean m(boolean a, boolean b, boolean flag) {
		return (a || b) && flag;
	}
}
// === end ===

// === case: multiline_cond_next_line_body ===
class InputPreferDirectBooleanReturnMultilineCondNextLineBodySliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_next_line_else_unbraced ===
class InputPreferDirectBooleanReturnMultilineCondNextLineElseUnbracedSliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: multiline_cond_pattern_instanceof ===
class InputPreferDirectBooleanReturnMultilineCondPatternInstanceofSliceViolation {
	boolean m(Object obj) {
		return obj instanceof String s && !s.isEmpty();
	}
}
// === end ===

// === case: multiline_cond_string_paren ===
class InputPreferDirectBooleanReturnMultilineCondStringParenSliceViolation {
	boolean m(String s, boolean flag) {
		return s.equals("a)b") && flag;
	}
}
// === end ===

// === case: multiline_cond_string_slashes ===
class InputPreferDirectBooleanReturnMultilineCondStringSlashesSliceViolation {
	boolean m(String s, boolean flag) {
		return s.equals("//x") && flag;
	}
}
// === end ===

// === case: multiline_cond_text_block ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMultilineCondTextBlockSliceViolation {
	boolean m(boolean flag) {
		if (flag
				|| """
				text
				""".isEmpty()) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_text_block_combine ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMultilineCondTextBlockCombineSliceViolation {
	boolean m(String s) {
		if ("""
				text
				""".isEmpty())
			return s.isEmpty();
		return false;
	}
}
// === end ===

// === case: multiline_cond_three_line ===
class InputPreferDirectBooleanReturnMultilineCondThreeLineSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		return a && b && c;
	}
}
// === end ===