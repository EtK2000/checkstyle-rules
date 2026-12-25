package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: masked_block_comment_balanced_atomic ===
class InputPreferDirectBooleanReturnMaskedBlockCommentBalancedAtomicSliceViolation {
	boolean m(String s) {
		if (s.equals(/*()*/"x")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_block_comment_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentHiddenOrNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(/*(*/"x") || s.contains(/*)*/"y")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_block_comment_leading_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLeadingNegatedSliceViolation {
	boolean m(boolean flag) {
		if (/* ( */ flag) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_block_comment_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLoneCloseNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(/*)*/"x")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_block_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(/*(*/"x")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_block_comment_spans_lines_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentSpansLinesNegatedSliceViolation {
	boolean m(String s) {
		if (/* // violation: Return the condition directly instead of an if returning boolean literals.
				( */ s.isEmpty())
			return false;
		return true;
	}
}
// === end ===

// === case: masked_block_comment_spans_lines_nested_negated ===
class InputPreferDirectBooleanReturnMaskedBlockCommentSpansLinesNestedNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals( // violation: Return the condition directly instead of an if returning boolean literals.
				/*
				( */ "x"
		))
			return false;
		return true;
	}
}
// === end ===

// === case: masked_chain_before_literal_paren_negated ===
class InputPreferDirectBooleanReturnMaskedChainBeforeLiteralParenNegatedSliceViolation {
	boolean m(String s) {
		if (s.trim().equals("(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_backslash_escape_negated ===
class InputPreferDirectBooleanReturnMaskedCharBackslashEscapeNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit('\\')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_balanced_chain_atomic ===
class InputPreferDirectBooleanReturnMaskedCharBalancedChainAtomicSliceViolation {
	boolean m() {
		if (String.valueOf('(').equals(String.valueOf(')'))) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_escaped_quote_negated ===
class InputPreferDirectBooleanReturnMaskedCharEscapedQuoteNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit('\'')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedCharHiddenOrNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit('(') || Character.isLetter(')')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedCharLoneCloseNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit(')')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCharLoneOpenNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit('(')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_char_quote_negated ===
class InputPreferDirectBooleanReturnMaskedCharQuoteNegatedSliceViolation {
	boolean m() {
		if (Character.isDigit('"')) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_combine_and_double_negation_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndDoubleNegationNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (!s.equals("(") && s.contains(")")) return false; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return flag;
	}
}
// === end ===

// === case: masked_combine_and_hidden_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndHiddenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("(") && s.contains(")")) return false; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return flag;
	}
}
// === end ===

// === case: masked_combine_and_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCombineAndLoneOpenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("(")) return false; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return flag;
	}
}
// === end ===

// === case: masked_combine_or_double_negation_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrDoubleNegationNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (!s.equals("(")) return flag; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return true;
	}
}
// === end ===

// === case: masked_combine_or_hidden_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrHiddenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("(") || s.contains(")")) return flag; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return true;
	}
}
// === end ===

// === case: masked_combine_or_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedCombineOrLoneOpenNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals("(")) return flag; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return true;
	}
}
// === end ===

// === case: masked_double_negation_hidden_or ===
class InputPreferDirectBooleanReturnMaskedDoubleNegationHiddenOrSliceViolation {
	boolean m(String s) {
		if (!s.equals("(") || s.contains(")")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_double_negation_lone_open ===
class InputPreferDirectBooleanReturnMaskedDoubleNegationLoneOpenSliceViolation {
	boolean m(String s) {
		if (!s.equals("(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDirectBooleanReturnMaskedEscapedCommentEndSkippedSliceViolation {
	boolean m(int x) {
		if (x > 0) // violation: Return the condition directly instead of an if returning boolean literals.
			return true; /* first \u002a\u002f else if (x < -5) return true; /* second */
		else
			return false;
	}
}
// === end ===

// === case: masked_escaped_quote_before_paren_negated ===
class InputPreferDirectBooleanReturnMaskedEscapedQuoteBeforeParenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("\"(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_javadoc_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedJavadocCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(/**(*/"x")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_line_comment_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedLineCommentLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		if (s // ( // violation: Return the condition directly instead of an if returning boolean literals.
				.isEmpty())
			return false;
		return true;
	}
}
// === end ===

// === case: masked_line_comment_quote_negated ===
class InputPreferDirectBooleanReturnMaskedLineCommentQuoteNegatedSliceViolation {
	boolean m(String s) {
		if (s // say "( // violation: Return the condition directly instead of an if returning boolean literals.
				.isEmpty())
			return false;
		return true;
	}
}
// === end ===

// === case: masked_string_backslash_escape_negated ===
class InputPreferDirectBooleanReturnMaskedStringBackslashEscapeNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("(\\")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_balanced_atomic ===
class InputPreferDirectBooleanReturnMaskedStringBalancedAtomicSliceViolation {
	boolean m(String s) {
		if (s.equals("()")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_block_comment_opener_negated ===
class InputPreferDirectBooleanReturnMaskedStringBlockCommentOpenerNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("/*(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_empty_literal_negated ===
class InputPreferDirectBooleanReturnMaskedStringEmptyLiteralNegatedSliceViolation {
	boolean m(String s) {
		if (s.contains("")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_hidden_or_forward ===
class InputPreferDirectBooleanReturnMaskedStringHiddenOrForwardSliceViolation {
	boolean m(String s) {
		if (s.equals("(") || s.contains(")")) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: masked_string_hidden_or_negated ===
class InputPreferDirectBooleanReturnMaskedStringHiddenOrNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("(") || s.contains(")")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_lone_close_negated ===
class InputPreferDirectBooleanReturnMaskedStringLoneCloseNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(")")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_lone_open_negated ===
class InputPreferDirectBooleanReturnMaskedStringLoneOpenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_slashes_hide_paren_negated ===
class InputPreferDirectBooleanReturnMaskedStringSlashesHideParenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals(")//(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_supplementary_paren_negated ===
class InputPreferDirectBooleanReturnMaskedStringSupplementaryParenNegatedSliceViolation {
	boolean m(String s) {
		if (s.equals("𝐀(")) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_string_unbalanced_close_or_negated ===
class InputPreferDirectBooleanReturnMaskedStringUnbalancedCloseOrNegatedSliceViolation {
	boolean m(String s, boolean flag) {
		if (s.equals(")") || flag) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: masked_text_block_lone_open_negated ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMaskedTextBlockLoneOpenNegatedSliceViolation {
	boolean m() {
		if (""" // violation: Return the condition directly instead of an if returning boolean literals.
				(
				""".isEmpty())
			return false;
		return true;
	}
}
// === end ===