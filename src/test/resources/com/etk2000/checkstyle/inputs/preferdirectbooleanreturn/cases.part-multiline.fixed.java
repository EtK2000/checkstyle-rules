package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: multiline_cond_text_block ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnMultilineCondTextBlockSliceViolation {
	boolean m(boolean flag) {
		if (flag
				|| """
				text
				""".isEmpty())
			return true;
		return false;
	}
}
// === end ===