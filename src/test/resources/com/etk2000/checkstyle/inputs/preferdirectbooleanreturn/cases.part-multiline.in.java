package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: multiline_cond_atomic_forward ===
class InputPreferDirectBooleanReturnMultilineCondAtomicForwardSliceViolation {
	boolean m(String s) {
		if (s // violation: Return the condition directly instead of an if returning boolean literals.
				.isEmpty()) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_atomic_negated ===
class InputPreferDirectBooleanReturnMultilineCondAtomicNegatedSliceViolation {
	boolean m(String s) {
		if (s // violation: Return the condition directly instead of an if returning boolean literals.
				.isEmpty()) return false;
		return true;
	}
}
// === end ===

// === case: multiline_cond_block_comment_inline ===
class InputPreferDirectBooleanReturnMultilineCondBlockCommentInlineSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a /* note */ // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_block_comment_spans ===
class InputPreferDirectBooleanReturnMultilineCondBlockCommentSpansSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				/* spanning
				block */ && b) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_braced_body ===
class InputPreferDirectBooleanReturnMultilineCondBracedBodySliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) {
			return true;
		}
		return false;
	}
}
// === end ===

// === case: multiline_cond_braced_else ===
class InputPreferDirectBooleanReturnMultilineCondBracedElseSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) {
			return true;
		}
		else {
			return false;
		}
	}
}
// === end ===

// === case: multiline_cond_break_before_dot ===
class InputPreferDirectBooleanReturnMultilineCondBreakBeforeDotSliceViolation {
	boolean m(String s) {
		if (s // violation: Return the condition directly instead of an if returning boolean literals.
				.isEmpty())
			return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_char_paren ===
class InputPreferDirectBooleanReturnMultilineCondCharParenSliceViolation {
	boolean m(char c, boolean flag) {
		if (c == ')' // violation: Return the condition directly instead of an if returning boolean literals.
				&& flag) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_comment_only_line ===
class InputPreferDirectBooleanReturnMultilineCondCommentOnlyLineSliceViolation {
	boolean m(boolean flag) {
		if (flag // violation: Return the condition directly instead of an if returning boolean literals.
				// comment
				) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_deep_indent ===
class InputPreferDirectBooleanReturnMultilineCondDeepIndentSliceViolation {
	class Inner1 {
		class Inner2 {
			boolean m(boolean a, boolean b) {
				if (a // violation: Return the condition directly instead of an if returning boolean literals.
						&& b) return true;
				return false;
			}
		}
	}
}
// === end ===

// === case: multiline_cond_empty_comment ===
class InputPreferDirectBooleanReturnMultilineCondEmptyCommentSliceViolation {
	boolean m(boolean flag) {
		if (flag // // violation: Return the condition directly instead of an if returning boolean literals.
			) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_inline_body ===
class InputPreferDirectBooleanReturnMultilineCondInlineBodySliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_inline_body_else_unbraced ===
class InputPreferDirectBooleanReturnMultilineCondInlineBodyElseUnbracedSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return true;
		else
			return false;
	}
}
// === end ===

// === case: multiline_cond_line_comment_middle ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentMiddleSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b // middle
				&& c) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_line_comment_negated ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentNegatedSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // note // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return false;
		return true;
	}
}
// === end ===

// === case: multiline_cond_line_comment_nonatomic ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentNonatomicSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // note // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_line_comment_relocated ===
class InputPreferDirectBooleanReturnMultilineCondLineCommentRelocatedSliceViolation {
	boolean m(boolean flag) {
		if (flag // comment // violation: Return the condition directly instead of an if returning boolean literals.
			) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_multi_comments ===
class InputPreferDirectBooleanReturnMultilineCondMultiCommentsSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		if (a // c1 // violation: Return the condition directly instead of an if returning boolean literals.
				&& b // c2
				&& c) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_negated_nonatomic ===
class InputPreferDirectBooleanReturnMultilineCondNegatedNonatomicSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) return false;
		return true;
	}
}
// === end ===

// === case: multiline_cond_nested_parens_spanning ===
class InputPreferDirectBooleanReturnMultilineCondNestedParensSpanningSliceViolation {
	boolean m(boolean a, boolean b, boolean flag) {
		if ((a // violation: Return the condition directly instead of an if returning boolean literals.
				|| b) && flag) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_next_line_body ===
class InputPreferDirectBooleanReturnMultilineCondNextLineBodySliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b)
			return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_next_line_else_unbraced ===
class InputPreferDirectBooleanReturnMultilineCondNextLineElseUnbracedSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b)
			return true;
		else
			return false;
	}
}
// === end ===

// === case: multiline_cond_pattern_instanceof ===
class InputPreferDirectBooleanReturnMultilineCondPatternInstanceofSliceViolation {
	boolean m(Object obj) {
		if (obj instanceof String s // violation: Return the condition directly instead of an if returning boolean literals.
				&& !s.isEmpty()) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_string_paren ===
class InputPreferDirectBooleanReturnMultilineCondStringParenSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("a)b") // violation: Return the condition directly instead of an if returning boolean literals.
				&& flag) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_string_slashes ===
class InputPreferDirectBooleanReturnMultilineCondStringSlashesSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("//x") // violation: Return the condition directly instead of an if returning boolean literals.
				&& flag) return true;
		return false;
	}
}
// === end ===

// === case: multiline_cond_text_block ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMultilineCondTextBlockSliceViolation {
	boolean m(boolean flag) {
		if (flag // violation: Return the condition directly instead of an if returning boolean literals.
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
		if (""" // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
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
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b
				&& c) return true;
		return false;
	}
}
// === end ===