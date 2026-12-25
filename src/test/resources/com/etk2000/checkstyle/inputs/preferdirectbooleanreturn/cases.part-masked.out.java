package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: masked_block_comment_balanced_atomic ===
class InputPreferDirectBooleanReturnMaskedBlockCommentBalancedAtomicSliceViolation {
	boolean m(String s) {
		return !s.equals(/*()*/"x");
	}
}
// === end ===

// === case: masked_block_comment_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentHiddenOrNegatedSliceViolation {
	boolean m(String s) {
		return !(s.equals(/*(*/"x") || s.contains(/*)*/"y"));
	}
}
// === end ===

// === case: masked_block_comment_leading_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLeadingNegatedSliceViolation {
	boolean m(boolean flag) {
		return !(/* ( */ flag);
	}
}
// === end ===

// === case: masked_block_comment_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLoneCloseNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(/*)*/"x");
	}
}
// === end ===

// === case: masked_block_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(/*(*/"x");
	}
}
// === end ===

// === case: masked_block_comment_spans_lines_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentSpansLinesNegatedSliceViolation {
	boolean m(String s) {
		return !(/* ( */ s.isEmpty());
	}
}
// === end ===

// === case: masked_block_comment_spans_lines_nested_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentSpansLinesNestedNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(/* ( */ "x");
	}
}
// === end ===

// === case: masked_chain_before_literal_paren_negated ===
class InputPreferDirectBooleanReturnMaskedChainBeforeLiteralParenNegatedSliceViolation {
	boolean m(String s) {
		return !s.trim().equals("(");
	}
}
// === end ===

// === case: masked_char_backslash_escape_negated ===
class InputPreferDirectBooleanReturnMaskedCharBackslashEscapeNegatedSliceViolation {
	boolean m() {
		return !Character.isDigit('\\');
	}
}
// === end ===

// === case: masked_char_balanced_chain_atomic ===
class InputPreferDirectBooleanReturnMaskedCharBalancedChainAtomicSliceViolation {
	boolean m() {
		return !String.valueOf('(').equals(String.valueOf(')'));
	}
}
// === end ===

// === case: masked_char_escaped_quote_negated ===
class InputPreferDirectBooleanReturnMaskedCharEscapedQuoteNegatedSliceViolation {
	boolean m() {
		return !Character.isDigit('\'');
	}
}
// === end ===

// === case: masked_char_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedCharHiddenOrNegatedSliceViolation {
	boolean m() {
		return !(Character.isDigit('(') || Character.isLetter(')'));
	}
}
// === end ===

// === case: masked_char_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedCharLoneCloseNegatedSliceViolation {
	boolean m() {
		return !Character.isDigit(')');
	}
}
// === end ===

// === case: masked_char_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCharLoneOpenNegatedSliceViolation {
	boolean m() {
		return !Character.isDigit('(');
	}
}
// === end ===

// === case: masked_char_quote_negated ===
class InputPreferDirectBooleanReturnMaskedCharQuoteNegatedSliceViolation {
	boolean m() {
		return !Character.isDigit('"');
	}
}
// === end ===

// === case: masked_combine_and_double_negation_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndDoubleNegationNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !(!s.equals("(") && s.contains(")")) && flag;
	}
}
// === end ===

// === case: masked_combine_and_hidden_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndHiddenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !(s.equals("(") && s.contains(")")) && flag;
	}
}
// === end ===

// === case: masked_combine_and_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndLoneOpenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !s.equals("(") && flag;
	}
}
// === end ===

// === case: masked_combine_or_double_negation_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrDoubleNegationNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return s.equals("(") || flag;
	}
}
// === end ===

// === case: masked_combine_or_hidden_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrHiddenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !(s.equals("(") || s.contains(")")) || flag;
	}
}
// === end ===

// === case: masked_combine_or_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrLoneOpenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !s.equals("(") || flag;
	}
}
// === end ===

// === case: masked_double_negation_hidden_or ===
class InputPreferDirectBooleanReturnMaskedDoubleNegationHiddenOrSliceViolation {
	boolean m(String s) {
		return !(!s.equals("(") || s.contains(")"));
	}
}
// === end ===

// === case: masked_double_negation_lone_open ===
class InputPreferDirectBooleanReturnMaskedDoubleNegationLoneOpenSliceViolation {
	boolean m(String s) {
		return s.equals("(");
	}
}
// === end ===

// === case: masked_escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDirectBooleanReturnMaskedEscapedCommentEndSkippedSliceViolation {
	boolean m(int x) {
		if (x > 0)
			return true; /* first \u002a\u002f else if (x < -5) return true; /* second */
		else
			return false;
	}
}
// === end ===

// === case: masked_escaped_quote_before_paren_negated ===
class InputPreferDirectBooleanReturnMaskedEscapedQuoteBeforeParenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals("\"(");
	}
}
// === end ===

// === case: masked_javadoc_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedJavadocCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(/**(*/"x");
	}
}
// === end ===

// === case: masked_line_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedLineCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		return !s.isEmpty(); // (
	}
}
// === end ===

// === case: masked_line_comment_quote_negated ===
class InputPreferDirectBooleanReturnMaskedLineCommentQuoteNegatedSliceViolation {
	boolean m(String s) {
		return !s.isEmpty(); // say "(
	}
}
// === end ===

// === case: masked_string_backslash_escape_negated ===
class InputPreferDirectBooleanReturnMaskedStringBackslashEscapeNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals("(\\");
	}
}
// === end ===

// === case: masked_string_balanced_atomic ===
class InputPreferDirectBooleanReturnMaskedStringBalancedAtomicSliceViolation {
	boolean m(String s) {
		return !s.equals("()");
	}
}
// === end ===

// === case: masked_string_block_comment_opener_negated ===
class InputPreferDirectBooleanReturnMaskedStringBlockCommentOpenerNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals("/*(");
	}
}
// === end ===

// === case: masked_string_empty_literal_negated ===
class InputPreferDirectBooleanReturnMaskedStringEmptyLiteralNegatedSliceViolation {
	boolean m(String s) {
		return !s.contains("");
	}
}
// === end ===

// === case: masked_string_hidden_or_forward ===
class InputPreferDirectBooleanReturnMaskedStringHiddenOrForwardSliceViolation {
	boolean m(String s) {
		return s.equals("(") || s.contains(")");
	}
}
// === end ===

// === case: masked_string_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedStringHiddenOrNegatedSliceViolation {
	boolean m(String s) {
		return !(s.equals("(") || s.contains(")"));
	}
}
// === end ===

// === case: masked_string_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedStringLoneCloseNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(")");
	}
}
// === end ===

// === case: masked_string_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedStringLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals("(");
	}
}
// === end ===

// === case: masked_string_slashes_hide_paren_negated ===
class InputPreferDirectBooleanReturnMaskedStringSlashesHideParenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals(")//(");
	}
}
// === end ===

// === case: masked_string_supplementary_paren_negated ===
class InputPreferDirectBooleanReturnMaskedStringSupplementaryParenNegatedSliceViolation {
	boolean m(String s) {
		return !s.equals("𝐀(");
	}
}
// === end ===

// === case: masked_string_unbalanced_close_or_negated ===
class InputPreferDirectBooleanReturnMaskedStringUnbalancedCloseOrNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		return !(s.equals(")") || flag);
	}
}
// === end ===

// === case: masked_text_block_lone_open_negated ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMaskedTextBlockLoneOpenNegatedSliceViolation {
	boolean m() {
		if ("""
				(
				""".isEmpty())
			return false;
		return true;
	}
}
// === end ===