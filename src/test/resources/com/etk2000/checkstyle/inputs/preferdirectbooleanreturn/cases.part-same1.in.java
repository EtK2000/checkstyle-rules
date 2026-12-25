package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: same_literal_both ===
class InputPreferDirectBooleanReturnSameLiteralBothSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Remove the redundant if (both branches return the same literal).
		return true;
	}
}
// === end ===

// === case: same_literal_chained_comparison ===
class InputPreferDirectBooleanReturnSameLiteralChainedComparisonSliceViolation {
	boolean m(int index, int size, String s) {
		if (index < size == s.isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_diamond_call ===
// imports: java.util.ArrayList
class InputPreferDirectBooleanReturnSameLiteralDiamondCallSliceViolation {
	boolean m() {
		if (new ArrayList<>().isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_drop_array_index ===
class InputPreferDirectBooleanReturnSameLiteralDropArrayIndexSliceViolation {
	boolean m(boolean[] flags, int i) {
		if (flags[i]) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_drop_cast ===
class InputPreferDirectBooleanReturnSameLiteralDropCastSliceViolation {
	boolean m(Object obj) {
		if ((boolean) obj) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_drop_division ===
class InputPreferDirectBooleanReturnSameLiteralDropDivisionSliceViolation {
	boolean m(int a, int b) {
		if (a / b > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_drop_nan_comparison ===
class InputPreferDirectBooleanReturnSameLiteralDropNanComparisonSliceViolation {
	// d != d is the NaN test; dropping it is safe only because both branches already returned true
	boolean m(double d) {
		if (d != d) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_else_form ===
class InputPreferDirectBooleanReturnSameLiteralElseFormSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_and_both ===
class InputPreferDirectBooleanReturnSameLiteralExtractAndBothSliceViolation {
	boolean m(String s) {
		if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_and_instanceof ===
class InputPreferDirectBooleanReturnSameLiteralExtractAndInstanceofSliceViolation {
	private Object box() {
		return null;
	}

	boolean m() {
		if (box() instanceof String && sideEffect()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}

	private boolean sideEffect() {
		return true;
	}
}
// === end ===

// === case: same_literal_extract_and_left ===
class InputPreferDirectBooleanReturnSameLiteralExtractAndLeftSliceViolation {
	boolean m(boolean a, String s) {
		if (s.isEmpty() && a) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_and_paren_right ===
class InputPreferDirectBooleanReturnSameLiteralExtractAndParenRightSliceViolation {
	boolean m(boolean flag, String s) {
		if (s.isEmpty() && (flag = s.isBlank())) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractAssignSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag = other) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_assign_comparison ===
class InputPreferDirectBooleanReturnSameLiteralExtractAssignComparisonSliceViolation {
	boolean m(boolean found, int a, int b) {
		if (found = a > b) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_assign_paren_comparison ===
class InputPreferDirectBooleanReturnSameLiteralExtractAssignParenComparisonSliceViolation {
	boolean m(int len, String s) {
		if ((len = s.length()) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_assign_postfix_rhs ===
class InputPreferDirectBooleanReturnSameLiteralExtractAssignPostfixRhsSliceViolation {
	boolean m(int i, int x) {
		if ((x = i++) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_band_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractBandAssignSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag &= other) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_bor_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractBorAssignSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag |= other) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_braced_parent_else ===
class InputPreferDirectBooleanReturnSameLiteralExtractBracedParentElseSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			return false;
		else {
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		}
	}
}
// === end ===

// === case: same_literal_extract_braced_parent_if_then ===
class InputPreferDirectBooleanReturnSameLiteralExtractBracedParentIfThenSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) {
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		}
		return false;
	}
}
// === end ===

// === case: same_literal_extract_bsr_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractBsrAssignSliceViolation {
	boolean m(int x) {
		if ((x >>>= 1) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_budget_braced_exactly_max ===
class InputPreferDirectBooleanReturnSameLiteralExtractBudgetBracedExactlyMaxSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) {
			if (s.equals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")) // violation [maxLineLength>=120]: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		}
		return false;
	}
}
// === end ===

// === case: same_literal_extract_budget_wrapped_exactly_max ===
class InputPreferDirectBooleanReturnSameLiteralExtractBudgetWrappedExactlyMaxSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			if (s.equals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")) // violation [maxLineLength>=120]: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: same_literal_extract_bxor_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractBxorAssignSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag ^= other) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_case_group ===
class InputPreferDirectBooleanReturnSameLiteralExtractCaseGroupSliceViolation {
	boolean m(int x, boolean flag, String s) {
		switch (x) {
			case 1:
				flag = !flag;
				if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
					return true;
				else
					return true;

			case 2:
				flag = !flag;
			default:
				return flag;
		}
	}
}
// === end ===

// === case: same_literal_extract_cast_call ===
class InputPreferDirectBooleanReturnSameLiteralExtractCastCallSliceViolation {
	private Object box() {
		return null;
	}

	boolean m() {
		if ((boolean) box()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_cast_instanceof_prefix ===
class InputPreferDirectBooleanReturnSameLiteralExtractCastInstanceofPrefixSliceViolation {
	private Object instanceofCheck() {
		return null;
	}

	boolean m() {
		if ((boolean) instanceofCheck()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_cast_nested ===
class InputPreferDirectBooleanReturnSameLiteralExtractCastNestedSliceViolation {
	private Object box() {
		return null;
	}

	boolean m() {
		if ((boolean) (Boolean) box()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_cast_paren ===
class InputPreferDirectBooleanReturnSameLiteralExtractCastParenSliceViolation {
	private Object box() {
		return null;
	}

	boolean m() {
		if (((boolean) box())) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_div_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractDivAssignSliceViolation {
	boolean m(int x) {
		if ((x /= 2) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_else_form_guard ===
class InputPreferDirectBooleanReturnSameLiteralExtractElseFormGuardSliceViolation {
	boolean m(String s) {
		if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_else_form_noguard ===
class InputPreferDirectBooleanReturnSameLiteralExtractElseFormNoguardSliceViolation {
	boolean m(String s) {
		if (s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else
			return true;
	}
}
// === end ===

// === case: same_literal_extract_eq ===
class InputPreferDirectBooleanReturnSameLiteralExtractEqSliceViolation {
	boolean m(int i) {
		if (++i == 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_ge ===
class InputPreferDirectBooleanReturnSameLiteralExtractGeSliceViolation {
	boolean m(String s) {
		if (s.length() >= 2) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_generic_call ===
// imports: java.util.HashSet
class InputPreferDirectBooleanReturnSameLiteralExtractGenericCallSliceViolation {
	boolean m() {
		if (new HashSet<String>().add("x")) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_gt ===
class InputPreferDirectBooleanReturnSameLiteralExtractGtSliceViolation {
	boolean m(String s) {
		if (s.length() > 2) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_le ===
class InputPreferDirectBooleanReturnSameLiteralExtractLeSliceViolation {
	boolean m(String s) {
		if (s.length() <= 5) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_lt ===
class InputPreferDirectBooleanReturnSameLiteralExtractLtSliceViolation {
	boolean m(int i) {
		if (++i < 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_method_call ===
class InputPreferDirectBooleanReturnSameLiteralExtractMethodCallSliceViolation {
	boolean m(String s) {
		if (s.isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_minus_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractMinusAssignSliceViolation {
	boolean m(int x) {
		if ((x -= 1) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_mod_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractModAssignSliceViolation {
	boolean m(int x) {
		if ((x %= 2) > 0) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_ne ===
class InputPreferDirectBooleanReturnSameLiteralExtractNeSliceViolation {
	boolean m(String s) {
		if (s.length() != 3) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_receiver_call ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenReceiverCallSliceViolation {
	boolean m(String s) {
		if ((s).isEmpty()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_receiver_instanceof ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenReceiverInstanceofSliceViolation {
	private Object box() {
		return null;
	}

	boolean m() {
		if ((box()) instanceof String && sideEffect()) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}

	private boolean sideEffect() {
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_whole_assign ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenWholeAssignSliceViolation {
	boolean m(boolean flag, boolean other) {
		if ((flag = other)) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_whole_call ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenWholeCallSliceViolation {
	boolean m(String s) {
		if ((s.isEmpty())) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_whole_comparison ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenWholeComparisonSliceViolation {
	boolean m(int size, String s) {
		if ((size <= s.length())) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_paren_whole_shortcircuit ===
class InputPreferDirectBooleanReturnSameLiteralExtractParenWholeShortcircuitSliceViolation {
	boolean m(boolean a, String s) {
		if ((a && s.isEmpty())) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: same_literal_extract_parent_do ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentDoSliceViolation {
	boolean m(boolean flag, String s) {
		do
			if (s.isEmpty() && s.isBlank()) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		while (flag);
	}
}
// === end ===

// === case: same_literal_extract_parent_do_inline ===
class InputPreferDirectBooleanReturnSameLiteralExtractParentDoInlineSliceViolation {
	boolean m(boolean flag, String s) {
		do if (s.isEmpty() && s.isBlank()) return true; // violation: Remove the redundant if (both branches return the same literal).
		else return true;
		while (flag);
	}
}
// === end ===