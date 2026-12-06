package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: anonymous_class_in_cond ===
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInCondSliceViolation {
	boolean m(Object o) {
		if (new Object() { // violation: Remove the redundant if (both branches return the same literal).
			@Override
			public String toString() {
				return "x";
			}
		}.equals(o))
			return true;
		return true;
	}
}
// === end ===

// === case: anonymous_class_in_cond_combine ===
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInCondCombineSliceViolation {
	boolean m(Object o, String s) {
		if (new Object() { // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
			@Override
			public String toString() {
				return "x";
			}
		}.equals(o))
			return s.isEmpty();
		return false;
	}
}
// === end ===

// === case: anonymous_class_in_cond_opposite ===
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInCondOppositeSliceViolation {
	boolean m(Object o) {
		if (new Object() { // violation: Return the condition directly instead of an if returning boolean literals.
			@Override
			public String toString() {
				return "x";
			}
		}.equals(o))
			return true;
		return false;
	}
}
// === end ===

// === case: anonymous_class_in_cond_unbraced_parent ===
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInCondUnbracedParentSliceViolation {
	boolean m(boolean flag, Object o) {
		if (flag)
			if (new Object() { // violation: Remove the redundant if (both branches return the same literal).
				@Override
				public String toString() {
					return "x";
				}
			}.equals(o))
				return true;
			else
				return true;
		return false;
	}
}
// === end ===

// === case: anonymous_class_in_guard ===
// imports: java.util.List
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInGuardSliceViolation {
	boolean m(Object o, List<String> list) {
		if (new Object() { // violation: Remove the redundant if (both branches return the same literal).
			@Override
			public String toString() {
				return "x";
			}
		}.equals(o) && list.remove("x"))
			return true;
		return true;
	}
}
// === end ===

// === case: anonymous_class_single_line_in_cond ===
class InputPreferDirectBooleanReturnAnonymousClassSingleLineInCondSliceViolation {
	boolean m(Object o) {
		if (new Object() { }.equals(o)) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: array_index_cond_negated ===
class InputPreferDirectBooleanReturnArrayIndexCondNegatedSliceViolation {
	boolean m(boolean[] flags, int i) {
		if (flags[i]) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: atomic_dollar_sign ===
class InputPreferDirectBooleanReturnAtomicDollarSignSliceViolation {
	boolean m(boolean foo$bar) {
		if (foo$bar) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: atomic_method_call_negated ===
class InputPreferDirectBooleanReturnAtomicMethodCallNegatedSliceViolation {
	boolean m(String s) {
		if (s.isEmpty()) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: atomic_supplementary_codepoint ===
class InputPreferDirectBooleanReturnAtomicSupplementaryCodepointSliceViolation {
	boolean m(boolean 𝐀) {
		if (𝐀) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: atomic_underscore_digit ===
class InputPreferDirectBooleanReturnAtomicUnderscoreDigitSliceViolation {
	boolean m(boolean my_flag2) {
		if (my_flag2) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: atomic_whitespace ===
class InputPreferDirectBooleanReturnAtomicWhitespaceSliceViolation {
	boolean m(String s) {
		if (s . isEmpty()) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: blank_line_between_body_and_trailing ===
class InputPreferDirectBooleanReturnBlankLineBetweenBodyAndTrailingSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.

		return false;
	}
}
// === end ===

// === case: block_comment_with_paren_in_cond ===
class InputPreferDirectBooleanReturnBlockCommentWithParenInCondSliceViolation {
	boolean m(boolean flag) {
		if (/* ) */ flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: block_comment_with_star_mid_body ===
class InputPreferDirectBooleanReturnBlockCommentWithStarMidBodySliceViolation {
	boolean m(boolean flag) {
		if (/* a * b ) */ flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: braced_body_close_brace_indent_mismatch ===
class InputPreferDirectBooleanReturnBracedBodyCloseBraceIndentMismatchSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
	}
		return false;
	}
}
// === end ===

// === case: braced_body_comment_after_return ===
class InputPreferDirectBooleanReturnBracedBodyCommentAfterReturnSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
			// explains the body
		}
		return false;
	}
}
// === end ===

// === case: braced_body_comment_before_return ===
class InputPreferDirectBooleanReturnBracedBodyCommentBeforeReturnSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			// explains the body
			return true;
		}
		return false;
	}
}
// === end ===

// === case: braced_else_close_brace_indent_mismatch ===
class InputPreferDirectBooleanReturnBracedElseCloseBraceIndentMismatchSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		}
		else {
			return false;
	}
	}
}
// === end ===

// === case: braced_if_body_trailing_return ===
class InputPreferDirectBooleanReturnBracedIfBodyTrailingReturnSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		}
		return false;
	}
}
// === end ===

// === case: braced_if_body_trailing_return_negated ===
class InputPreferDirectBooleanReturnBracedIfBodyTrailingReturnNegatedSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		}
		return true;
	}
}
// === end ===

// === case: braced_if_else ===
class InputPreferDirectBooleanReturnBracedIfElseSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		}
		else {
			return false;
		}
	}
}
// === end ===

// === case: braced_then_unbraced_else ===
class InputPreferDirectBooleanReturnBracedThenUnbracedElseSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		}
		else
			return false;
	}
}
// === end ===

// === case: cast_intersection_in_cond ===
// imports: java.io.Serializable
class InputPreferDirectBooleanReturnCastIntersectionInCondSliceViolation {
	boolean m(Object r) {
		if (((Runnable & Serializable) r) != null) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: chain_inner_fires ===
class InputPreferDirectBooleanReturnChainInnerFiresSliceViolation {
	boolean m(int x, int y) {
		if (x > 0)
			++x;
		if (y > 0) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: char_literal_escape ===
class InputPreferDirectBooleanReturnCharLiteralEscapeSliceViolation {
	boolean m(char c) {
		if (c == '\'') return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: char_literal_with_paren ===
class InputPreferDirectBooleanReturnCharLiteralWithParenSliceViolation {
	boolean m(char c) {
		if (c == ')') return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: comment_above_if_preserved ===
class InputPreferDirectBooleanReturnCommentAboveIfPreservedSliceViolation {
	boolean m(boolean flag) {
		// why we check
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: comment_after_cond_relocated ===
class InputPreferDirectBooleanReturnCommentAfterCondRelocatedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // comment // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: comment_after_paired_return_preserved ===
class InputPreferDirectBooleanReturnCommentAfterPairedReturnPreservedSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
		// nothing follows
	}
}
// === end ===

// === case: comment_before_if_same_line ===
class InputPreferDirectBooleanReturnCommentBeforeIfSameLineSliceViolation {
	boolean m(boolean flag) {
		/* why */ if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: comment_between_if_and_paren ===
class InputPreferDirectBooleanReturnCommentBetweenIfAndParenSliceViolation {
	boolean m(boolean flag) {
		if /* why */ (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: comment_over_budget_still_reported ===
class InputPreferDirectBooleanReturnCommentOverBudgetStillReportedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // budget note budget note budget note budget note budget note budget note budget note budget note budget note // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: comparison_negated ===
class InputPreferDirectBooleanReturnComparisonNegatedSliceViolation {
	boolean m(int x) {
		if (x > 0) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: comparison_negated_adds_parens ===
class InputPreferDirectBooleanReturnComparisonNegatedAddsParensSliceViolation {
	boolean m(int x) {
		if (x > 0) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: cond_in_quotes_ignored ===
class InputPreferDirectBooleanReturnCondInQuotesIgnoredSliceViolation {
	boolean m(String s) {
		if (s.equals(")")) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: cond_unicode_escape_char_literal ===
class InputPreferDirectBooleanReturnCondUnicodeEscapeCharLiteralSliceViolation {
	boolean m(char c) {
		if (c == '\u0041') return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: cond_unicode_escape_string_literal ===
class InputPreferDirectBooleanReturnCondUnicodeEscapeStringLiteralSliceViolation {
	boolean m(String s) {
		if (s.equals("\u0041")) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: cond_with_string_escape ===
class InputPreferDirectBooleanReturnCondWithStringEscapeSliceViolation {
	boolean m(String s) {
		if (s.equals("\"")) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: cond_with_string_literal_is_not_atomic ===
class InputPreferDirectBooleanReturnCondWithStringLiteralIsNotAtomicSliceViolation {
	boolean m(String s) {
		if ("x".equals(s)) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: directive_comment_after_cond_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDirectBooleanReturnDirectiveCommentAfterCondSkippedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // NOSONAR // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: double_negation_simplifies ===
class InputPreferDirectBooleanReturnDoubleNegationSimplifiesSliceViolation {
	boolean m(boolean flag) {
		if (!flag) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: double_negative_cond ===
class InputPreferDirectBooleanReturnDoubleNegativeCondSliceViolation {
	boolean m(boolean flag) {
		if (!flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: else_line_trailing_comment ===
class InputPreferDirectBooleanReturnElseLineTrailingCommentSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		else // otherwise
			return false;
	}
}
// === end ===

// === case: enum_constant_body_return_pair ===
class InputPreferDirectBooleanReturnEnumConstantBodyReturnPairSliceViolation {
	enum Kind {
		FIRST {
			@Override
			boolean m(boolean flag) {
				if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
					return true;
				return false;
			}
		};

		abstract boolean m(boolean flag);
	}
}
// === end ===

// === case: forward_inline_false_true ===
class InputPreferDirectBooleanReturnForwardInlineFalseTrueSliceViolation {
	boolean m(boolean flag) {
		if (flag) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: forward_inline_true_false ===
class InputPreferDirectBooleanReturnForwardInlineTrueFalseSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: if_no_space_before_paren ===
class InputPreferDirectBooleanReturnIfNoSpaceBeforeParenSliceViolation {
	boolean m(boolean flag) {
		if(flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: indentation_preserved ===
class InputPreferDirectBooleanReturnIndentationPreservedSliceViolation {
	class Inner1 {
		class Inner2 {
			boolean m(boolean flag) {
				if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
				return false;
			}
		}
	}
}
// === end ===

// === case: inline_then_braced_else ===
class InputPreferDirectBooleanReturnInlineThenBracedElseSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		else {
			return false;
		}
	}
}
// === end ===

// === case: instanceof_pattern_binding_combine ===
class InputPreferDirectBooleanReturnInstanceofPatternBindingCombineSliceViolation {
	boolean m(Object o) {
		if (o instanceof String s) // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
			return s.isEmpty();
		return false;
	}
}
// === end ===

// === case: instanceof_pattern_binding_forward ===
class InputPreferDirectBooleanReturnInstanceofPatternBindingForwardSliceViolation {
	boolean m(Object o) {
		if (o instanceof String s) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: instanceof_pattern_binding_negated ===
class InputPreferDirectBooleanReturnInstanceofPatternBindingNegatedSliceViolation {
	boolean m(Object o) {
		if (!(o instanceof String s)) // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
			return false;
		return s.isEmpty();
	}
}
// === end ===

// === case: javadoc_form_comment_in_cond ===
class InputPreferDirectBooleanReturnJavadocFormCommentInCondSliceViolation {
	boolean m(boolean flag) {
		if (/** why */ flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: land_condition_forward ===
class InputPreferDirectBooleanReturnLandConditionForwardSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a && b) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: land_condition_negated_adds_parens ===
class InputPreferDirectBooleanReturnLandConditionNegatedAddsParensSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a && b) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: land_condition_not_negated_no_parens ===
class InputPreferDirectBooleanReturnLandConditionNotNegatedNoParensSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a && b) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: method_call_cond ===
class InputPreferDirectBooleanReturnMethodCallCondSliceViolation {
	boolean m(String s) {
		if (s.isEmpty()) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: mixed_3c_assign_wraps ===
class InputPreferDirectBooleanReturnMixed3cAssignWrapsSliceViolation {
	boolean m(boolean flag, boolean x, String s) {
		if (flag) return true; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return x = s.isEmpty();
	}
}
// === end ===

// === case: mixed_3c_basic ===
class InputPreferDirectBooleanReturnMixed3cBasicSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) return true; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return s.isEmpty();
	}
}
// === end ===

// === case: mixed_3c_else_form ===
class InputPreferDirectBooleanReturnMixed3cElseFormSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) { // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
			return true;
		}
		else {
			return s.isEmpty();
		}
	}
}
// === end ===

// === case: mixed_3c_ternary_wraps ===
class InputPreferDirectBooleanReturnMixed3cTernaryWrapsSliceViolation {
	boolean m(boolean a, boolean b, boolean c, boolean d) {
		if (a) return true; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return b ? c : d;
	}
}
// === end ===

// === case: mixed_3d_basic ===
class InputPreferDirectBooleanReturnMixed3dBasicSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) return false; // violation: Combine into a single short-circuit return instead of an if returning a boolean literal.
		return s.isEmpty();
	}
}
// === end ===

// === case: negation_not_flipped_on_comparison ===
class InputPreferDirectBooleanReturnNegationNotFlippedOnComparisonSliceViolation {
	// a flipped operator would diverge on NaN: !(a < b) is true where a >= b is false
	boolean m(double a, double b) {
		if (a < b) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: nested_parens_in_condition ===
class InputPreferDirectBooleanReturnNestedParensInConditionSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		if ((a || b) && c) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: nested_parens_in_condition_negated ===
class InputPreferDirectBooleanReturnNestedParensInConditionNegatedSliceViolation {
	boolean m(boolean a, boolean b, boolean c) {
		if ((a || b) && c) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: next_line_body_trailing_return ===
class InputPreferDirectBooleanReturnNextLineSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: next_line_body_trailing_return_negated ===
class InputPreferDirectBooleanReturnNextLineBodyTrailingReturnNegatedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: next_line_then_braced_else ===
class InputPreferDirectBooleanReturnNextLineThenBracedElseSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		else {
			return false;
		}
	}
}
// === end ===

// === case: not_equal_cond_negated ===
class InputPreferDirectBooleanReturnNotEqualCondNegatedSliceViolation {
	boolean m(int a, int b) {
		if (a != b) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: not_ident_forward ===
class InputPreferDirectBooleanReturnNotIdentForwardSliceViolation {
	boolean m(boolean flag) {
		if (!flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: not_ident_in_precedence ===
class InputPreferDirectBooleanReturnNotIdentInPrecedenceSliceViolation {
	boolean m(boolean a, boolean b) {
		if (!a && b) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: not_ident_not_negated_kept_as_is ===
class InputPreferDirectBooleanReturnNotIdentNotNegatedKeptAsIsSliceViolation {
	boolean m(boolean flag) {
		if (!flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: not_parenthesized_simplifies ===
class InputPreferDirectBooleanReturnNotParenthesizedSimplifiesSliceViolation {
	boolean m(boolean flag) {
		if (!(flag)) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: or_condition_negated_adds_parens ===
class InputPreferDirectBooleanReturnOrConditionNegatedAddsParensSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a || b) return false; // violation: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: paired_return_trailing_block_comment ===
class InputPreferDirectBooleanReturnPairedReturnTrailingBlockCommentSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false; /* fallthrough */
	}
}
// === end ===

// === case: paired_return_trailing_block_comment_spans ===
class InputPreferDirectBooleanReturnPairedReturnTrailingBlockCommentSpansSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false; /* note
				continues */
	}
}
// === end ===

// === case: record_pattern_cond ===
class InputPreferDirectBooleanReturnRecordPatternCondSliceViolation {
	record Point(int x, int y) {}

	boolean m(Object o) {
		if (o instanceof Point(int x, int y)) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: redundant_grid_braced_else_braced ===
class InputPreferDirectBooleanReturnRedundantGridBracedElseBracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Remove the redundant if (both branches return the same literal).
			return true;
		}
		else {
			return true;
		}
	}
}
// === end ===

// === case: redundant_grid_braced_else_unbraced ===
class InputPreferDirectBooleanReturnRedundantGridBracedElseUnbracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Remove the redundant if (both branches return the same literal).
			return true;
		}
		else
			return true;
	}
}
// === end ===

// === case: redundant_grid_braced_trailing ===
class InputPreferDirectBooleanReturnRedundantGridBracedTrailingSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Remove the redundant if (both branches return the same literal).
			return true;
		}
		return true;
	}
}
// === end ===

// === case: redundant_grid_inline_else_braced ===
class InputPreferDirectBooleanReturnRedundantGridInlineElseBracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Remove the redundant if (both branches return the same literal).
		else {
			return true;
		}
	}
}
// === end ===

// === case: redundant_grid_inline_else_unbraced ===
class InputPreferDirectBooleanReturnRedundantGridInlineElseUnbracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Remove the redundant if (both branches return the same literal).
		else
			return true;
	}
}
// === end ===

// === case: redundant_grid_next_line_else_braced ===
class InputPreferDirectBooleanReturnRedundantGridNextLineElseBracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		else {
			return true;
		}
	}
}
// === end ===

// === case: redundant_grid_next_line_trailing ===
class InputPreferDirectBooleanReturnRedundantGridNextLineTrailingSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Remove the redundant if (both branches return the same literal).
			return true;
		return true;
	}
}
// === end ===

// === case: redundant_grid_parent_if_then_unbraced ===
class InputPreferDirectBooleanReturnRedundantGridParentIfThenUnbracedSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag)
			if (other) // violation: Remove the redundant if (both branches return the same literal).
				return true;
			else
				return true;
		throw new IllegalStateException();
	}
}
// === end ===

// === case: return_block_comment_before_literal ===
class InputPreferDirectBooleanReturnReturnBlockCommentBeforeLiteralSliceViolation {
	boolean m(boolean flag) {
		if (flag) return /* always */ true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: switch_rule_block_return_pair ===
class InputPreferDirectBooleanReturnSwitchRuleBlockReturnPairSliceViolation {
	boolean m(int x, boolean flag) {
		switch (x) {
			case 1 -> {
				flag = !flag;
				if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
					return true;
				return false;
			}
			default -> flag = !flag;
		}
		return flag;
	}
}
// === end ===

// === case: then_close_brace_trailing_comment ===
class InputPreferDirectBooleanReturnThenCloseBraceTrailingCommentSliceViolation {
	boolean m(boolean flag) {
		if (flag) { // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		} // done
		else {
			return false;
		}
	}
}
// === end ===

// === case: trailing_comment_after_close_paren_relocated ===
class InputPreferDirectBooleanReturnTrailingCommentAfterCloseParenRelocatedSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a // violation: Return the condition directly instead of an if returning boolean literals.
				&& b) // trailing
			return true;
		return false;
	}
}
// === end ===

// === case: trailing_return_indent_mismatch ===
class InputPreferDirectBooleanReturnTrailingReturnIndentMismatchSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
	return false;
	}
}
// === end ===

// === case: with_else_false_true ===
class InputPreferDirectBooleanReturnWithElseFalseTrueSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		else
			return true;
	}
}
// === end ===

// === case: with_else_true_false ===
class InputPreferDirectBooleanReturnWithElseTrueFalseSliceViolation {
	boolean m(boolean flag) {
		if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		else
			return false;
	}
}
// === end ===