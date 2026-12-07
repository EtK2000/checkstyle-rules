package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: same_literal_extract_parent_else ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentElseSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			return false;
		else
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
	}
}
// === end ===

// === case: same_literal_extract_parent_else_if ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentElseIfSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			return false;
		else if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_parent_for ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentForSliceViolation {
	boolean m(String s) {
		for (var i = 0; i < 2; ++i)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_for_each ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentForEachSliceViolation {
	boolean m(String s, String[] names) {
		for (var name : names)
			if (name.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_for_each_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentForEachInlineSliceViolation {
	boolean m(String s, String[] names) {
		for (var name : names) if (name.isEmpty() && s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_for_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentForInlineSliceViolation {
	boolean m(String s) {
		for (var i = 0; i < 2; ++i) if (s.isEmpty() && s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_braced_else_braced ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenBracedElseBracedSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isEmpty() && s.isBlank()) { // violation: Remove the redundant if (both branches return the same literal).
				return true;
			}
			else {
				return true;
			}
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_comment ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenCommentSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isEmpty() && s.isBlank()) /* why */ // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_comment_block_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenCommentBlockInlineSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (/* c */ s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_comment_line_between ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenCommentLineBetweenSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			// why
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_dangling_else ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenDanglingElseSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		else
			return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_header_comment ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenHeaderCommentSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) // why
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenInlineSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) if (s.isEmpty() && s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_inline_noguard ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenInlineNoguardSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) if (s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_mixed_tab_space_indent ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenMixedTabSpaceIndentSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
	        if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
	            return true;
	        else
	            return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_multiline_cond ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenMultilineCondSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isEmpty() // violation: Remove the redundant if (both branches return the same literal).
					&& s.isBlank())
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_noguard ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenNoguardSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_if_then_suffix ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentIfThenSuffixSliceViolation {
	boolean m(boolean flag, boolean other, String s) {
		if (flag) {
			if (other)
				if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
					return true;
				else
					return true; }
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_labeled ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentLabeledSliceViolation {
	boolean m(String s) {
		check:
		if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_parent_labeled_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentLabeledInlineSliceViolation {
	boolean m(String s) {
		check: if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_parent_multiline_header ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentMultilineHeaderSliceViolation {
	boolean m(boolean flag, boolean other, String s) {
		if (flag
				&& other)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_nested_for_in_if ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentNestedForInIfSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			for (var i = 0; i < 2; ++i)
				if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
					return true;
				else
					return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_while ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentWhileSliceViolation {
	boolean m(boolean flag, String s) {
		while (flag)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_parent_while_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentWhileInlineSliceViolation {
	boolean m(boolean flag, String s) {
		while (flag) if (s.isEmpty() && s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_plus_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractPlusAssignSliceViolation {
	boolean m(int x) {
		if ((x += 1) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_postfix_dec ===
class InputPreferDirectBooleanReturnSameLiteralExtractPostfixDecSliceViolation {
	boolean m(int i) {
		if (i-- > 0) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_postfix_inc ===
class InputPreferDirectBooleanReturnSameLiteralExtractPostfixIncSliceViolation {
	boolean m(int i) {
		if (i++ > 0) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_postfix_index ===
class InputPreferDirectBooleanReturnSameLiteralExtractPostfixIndexSliceViolation {
	boolean m(int[] arr, int i) {
		if (arr[i]++ > 0) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_prefix_dec ===
class InputPreferDirectBooleanReturnSameLiteralExtractPrefixDecSliceViolation {
	boolean m(int i) {
		if (--i > 0) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_prefix_inc ===
class InputPreferDirectBooleanReturnSameLiteralExtractPrefixIncSliceViolation {
	boolean m(int i) {
		if (++i > 0) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_prefix_inc_reversed ===
class InputPreferDirectBooleanReturnSameLiteralExtractPrefixIncReversedSliceViolation {
	boolean m(int i) {
		if (0 < ++i) // violation: Remove the redundant if (both branches return the same literal).
			return false;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_shift ===
class InputPreferDirectBooleanReturnSameLiteralExtractShiftSliceViolation {
	boolean m(int a, int b, String s) {
		if (a >> b == s.length()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_shift_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractShiftAssignSliceViolation {
	boolean m(int x) {
		if ((x <<= 1) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_shift_left ===
class InputPreferDirectBooleanReturnSameLiteralExtractShiftLeftSliceViolation {
	boolean m(int a, int b, String s) {
		if (a << b == s.length()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_shift_right_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractShiftRightAssignSliceViolation {
	boolean m(int n) {
		if ((n >>= 1) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_shortcircuit ===
class InputPreferDirectBooleanReturnSameLiteralExtractShortcircuitSliceViolation {
	boolean m(boolean a, String s) {
		if (a && s.isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_star_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractStarAssignSliceViolation {
	boolean m(int x) {
		if ((x *= 2) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_two_parent_hoists ===
class InputPreferDirectBooleanReturnSameLiteralExtractTwoParentHoistsSliceViolation {
	boolean m(boolean flag, boolean other, String s) {
		if (flag)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		if (other)
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_false ===
class InputPreferDirectBooleanReturnSameLiteralFalseSliceViolation {
	boolean m(boolean flag) {
		if (flag) return false; // violation: Remove the redundant if (both branches return the same literal).
		return false;
	}
}
// === end ===

// === case: same_literal_generic_tight_call ===
// imports: java.util.HashSet
class InputPreferDirectBooleanReturnSameLiteralGenericTightCallSliceViolation {
	boolean m() {
		if (new HashSet<String>().size()>0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_lambda_in_cond ===
// imports: java.util.List
class InputPreferDirectBooleanReturnSameLiteralLambdaInCondSliceViolation {
	boolean m(List<Integer> list) {
		if (list.removeIf(x -> x > 0)) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_land_cond ===
class InputPreferDirectBooleanReturnSameLiteralLandCondSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a && b) return true; // violation: Remove the redundant if (both branches return the same literal).
		return true;
	}
}
// === end ===

// === case: same_literal_multiline_cond ===
class InputPreferDirectBooleanReturnSameLiteralMultilineCondSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Remove the redundant if (both branches return the same literal).
				&& b)
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_nested_generics_close_run ===
// imports: java.util.Map
class InputPreferDirectBooleanReturnSameLiteralNestedGenericsCloseRunSliceViolation {
	boolean m(Object o) {
		if (((Map<String, Map<String, Map<String, Integer>>>) o).isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_text_block_effect ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnSameLiteralTextBlockEffectSliceViolation {
	boolean m(String s) {
		if ((s = """ // violation: Remove the redundant if (both branches return the same literal).
				text
				""") != null)
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_text_block_effect_unbraced_parent ===
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnSameLiteralTextBlockEffectUnbracedParentSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if ((s = """ // violation: Remove the redundant if (both branches return the same literal).
					text
					""") != null)
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_text_block_guard ===
// imports: java.util.List
// skip-reason: cannot collapse the if: it would destroy a text block's significant whitespace
class InputPreferDirectBooleanReturnSameLiteralTextBlockGuardSliceViolation {
	boolean m(List<String> list) {
		if (""" // violation: Remove the redundant if (both branches return the same literal).
				text
				""".isEmpty() && list.remove("x"))
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_tight_comparison ===
class InputPreferDirectBooleanReturnSameLiteralTightComparisonSliceViolation {
	boolean m(String s) {
		if (s.length()>2) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===