// === case: same_literal_extract_parent_nested_for_in_if ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentNestedForInIfSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) {
			for (var i = 0; i < 2; ++i) {
				if (s.isEmpty())
					s.isBlank();
				return true;
			}
		}
		return false;
	}
}
// === end ===

// === case: same_literal_text_block_effect_unbraced_parent ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnSameLiteralTextBlockEffectUnbracedParentSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) {
			if ((s = """
					text
					""") != null)
				return true;
			else
				return true;
		}
		return false;
	}
}
// === end ===