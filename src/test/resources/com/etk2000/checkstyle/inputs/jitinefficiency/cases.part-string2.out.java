package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: string_concat_do_while_decoy_while_in_block_comment_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatDoWhileDecoyWhileInBlockCommentBailsSliceViolation {
	void m(String target) {
		var s = "";
		do {
		/*
		while (decoy);
		*/
			s = s + "y";
		}
		while (s.equals(target));
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_do_while_decoy_while_in_text_block_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatDoWhileDecoyWhileInTextBlockBailsSliceViolation {
	void m(String target) {
		var s = "";
		do {
			final var tb = """
		while (decoy);
			""";
			s = s + "y";
			System.out.println(tb);
		}
		while (s.equals(target));
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_do_while_tier3_while_no_space_fixed ===
class InputJitInefficiencyStringConcatDoWhileTier3WhileNoSpaceFixedSliceViolation {
	void m() {
		final var sb = new StringBuilder();
		do
			sb.append("y");
		while(sb.length() < 5);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_else_brace_no_space_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatElseBraceNoSpaceBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x != null)
				s = s + x;
			else{
				log("skip");
			}
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_else_branch_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatElseBranchBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x != null)
				s = s + x;
			else
				log("skip");
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_else_word_in_comment_continuation_still_fixes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatElseWordInCommentContinuationStillFixesSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list) {
			sb.append(x);
			/* note:
			else nope */
		}
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_explicit_braced_body ===
// imports: java.util.List
class InputJitInefficiencyStringConcatExplicitBracedBodySliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list) {
			sb.append(x);
		}
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_explicit_double_lhs_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatExplicitDoubleLhsBailsSliceViolation {
	void m(List<String> list) {
		var s = "a";
		for (var x : list)
			s = s + s;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_explicit_reverse_multi_prepend ===
// imports: java.util.List
class InputJitInefficiencyStringConcatExplicitReverseMultiPrependSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.insert(0, "<" + x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_explicit_while ===
class InputJitInefficiencyStringConcatExplicitWhileSliceViolation {
	void m(boolean cond) {
		final var sb = new StringBuilder();
		while (cond)
			sb.append(getNext());
		final var s = sb.toString();
		System.out.println(s);
	}

	private String getNext() {
		return "x";
	}
}
// === end ===

// === case: string_concat_field_lhs_sb_taken ===
// imports: java.util.List
class InputJitInefficiencyStringConcatFieldLhsSbTakenSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	String f;

	void m(List<String> list) {
		this.f = "";
		final var stringBuilder = new StringBuilder();
		stringBuilder.append(this.f);
		for (var x : list)
			stringBuilder.append(x);
		this.f = stringBuilder.toString();
		sb.append(this.f);
	}
}
// === end ===

// === case: string_concat_field_stored_before_another_statement_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatFieldStoredBeforeAnotherStatementBailsSliceViolation {
	String f;

	void m(List<String> list) {
		this.f = "";
		log();
		for (var x : list)
			this.f = this.f + x;
	}
}
// === end ===

// === case: string_concat_field_stored_from_call_before_loop_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatFieldStoredFromCallBeforeLoopBailsSliceViolation {
	String f;

	void m(List<String> list) {
		this.f = compute();
		for (var x : list)
			this.f = this.f + x;
	}
}
// === end ===

// === case: string_concat_field_stored_qualified_before_unqualified_loop_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatFieldStoredQualifiedBeforeUnqualifiedLoopBailsSliceViolation {
	String f;

	void m(List<String> list) {
		this.f = "";
		for (var x : list)
			f = f + x;
	}
}
// === end ===

// === case: string_concat_field_stored_unqualified_before_qualified_loop_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatFieldStoredUnqualifiedBeforeQualifiedLoopBailsSliceViolation {
	String f;

	void m(List<String> list) {
		f = "";
		for (var x : list)
			this.f = this.f + x;
	}
}
// === end ===

// === case: string_concat_for_header_array_initializer_braced ===
class InputJitInefficiencyStringConcatForHeaderArrayInitializerBracedSliceViolation {
	void m() {
		final var sb = new StringBuilder();
		for (var x : new String[]{"a", "b"}) {
			sb.append(x);
			System.out.println(x);
		}
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_for_header_in_carried_comment_no_decoy_paren_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatForHeaderInCarriedCommentNoDecoyParenBailsSliceViolation {
	String f;

	void m(String f) {
		this.f = f;
		/* note
		*/ for (var i = 0; i < 3; ++i)
			this.f = this.f + "x";
	}
}
// === end ===

// === case: string_concat_for_header_no_space ===
// imports: java.util.List
class InputJitInefficiencyStringConcatForHeaderNoSpaceSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for(var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_for_header_trailing_comment_braced ===
// imports: java.util.List
class InputJitInefficiencyStringConcatForHeaderTrailingCommentBracedSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list) { // accumulate
			sb.append(x);
			System.out.println(x);
		}
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_gap_cross_scope_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatGapCrossScopeBailsSliceViolation {
	void g() {
		final String s = "in g";
		System.out.println(s);
	}

	// the accumulator is a parameter here, so the backward scan for its declaration runs past the
	// method boundary and lands on g()'s local
	String h(List<String> list, String s) {
		for (var x : list)
			s = s + x;
		return s;
	}
}
// === end ===

// === case: string_concat_gap_nested_scope_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatGapNestedScopeBailsSliceViolation {
	String m(boolean flag, List<String> list) {
		String s = "";
		if (flag) {
			for (var x : list)
				s = s + x;
		}
		return s;
	}
}
// === end ===

// === case: string_concat_gap_text_block_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatGapTextBlockBailsSliceViolation {
	String m(List<String> list) {
		String s = "";
		final var note = """
				note""";
		for (var x : list)
			s = s + x;
		return s + note;
	}
}
// === end ===

// === case: string_concat_generic_type_args_init_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.HashMap
// imports: java.util.List
class InputJitInefficiencyStringConcatGenericTypeArgsInitBailsSliceViolation {
	void m(List<String> values) {
		String s = new HashMap<String, Integer>().toString();
		for (var v : values)
			s = s + v;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_if_else_above_body_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatIfElseAboveBodyBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x == null)
				log("skip");
			else
				s = s + x;
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_index_of_char_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatIndexOfCharBailsSliceViolation {
	void m(List<String> list) {
		var s = "a";
		for (var x : list) {
			if (s.indexOf('x') < 0)
				s = s + x;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_init_block_lambda_semicolon_bails ===
// imports: java.util.List
// imports: java.util.function.Supplier
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatInitBlockLambdaSemicolonBailsSliceViolation {
	void m(List<String> list) {
		String s = supply(() -> { return "seed"; });
		for (var x : list)
			s = s + x;
		System.out.println(s);
	}

	private String supply(Supplier<String> f) {
		return f.get();
	}
}
// === end ===

// === case: string_concat_init_call_arg_comma_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatInitCallArgCommaBailsSliceViolation {
	void m(List<String> list, String a, String b) {
		String s = String.join("-", a, b);
		for (var x : list)
			s = s + x;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_init_literal_comma_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatInitLiteralCommaPassesSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("a,b");
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_inside_block_comment_not_rewritten ===
class InputJitInefficiencyStringConcatInsideBlockCommentNotRewrittenSliceViolation {
	String m() {
		final var s = "";
		final var sb = new StringBuilder();
		// the commented-out accumulation has no node, so the check never reports it and the
		// rewrite below cannot reach it
		for (var i = 0; i < 3; ++i) {
			/* commented out
			s += "x";
			*/
			sb.append("y");
		}
		final var t = sb.toString();
		return s + t;
	}
}
// === end ===

// === case: string_concat_last_index_of_char_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatLastIndexOfCharBailsSliceViolation {
	void m(List<String> list) {
		var s = "a";
		for (var x : list) {
			if (s.lastIndexOf('x') < 0)
				s = s + x;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_later_append_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatLaterAppendReadsAccumulatorBailsSliceViolation {
	String f() {
		String s = "";
		for (int i = 0; i < 3; ++i)
			s = s + "-" + s.length();
		return s;
	}
}
// === end ===

// === case: string_concat_loop_close_line_has_closed_block_comment ===
// imports: java.util.List
class InputJitInefficiencyStringConcatLoopCloseLineHasClosedBlockCommentSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list) {
			sb.append(x);
			System.out.println(x);
		} /* trailing */
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_loop_close_line_opens_block_comment_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatLoopCloseLineOpensBlockCommentBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list) {
			s = s + x;
			System.out.println(x);
		} /* trailing
		*/
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_char_at ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadCharAtSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.charAt(0)).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_chars ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadCharsSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.chars()).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_code_point_at ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadCodePointAtSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.codePointAt(0)).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_code_points ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadCodePointsSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.codePoints()).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_is_empty ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadIsEmptySliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.isEmpty()).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_is_empty_of_other_string ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadIsEmptyOfOtherStringSliceViolation {
	void m(List<String> list, String other) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(other.isEmpty()).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_is_empty_on_field_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadIsEmptyOnFieldBailsSliceViolation {
	String s = "z";

	void m(List<String> list) {
		for (var x : list)
			s = s + s.isEmpty() + x;
	}
}
// === end ===

// === case: string_concat_mid_loop_read_is_empty_plus_assign ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadIsEmptyPlusAssignSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.isEmpty() ? x : x.trim());
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_length_in_if_cond ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadLengthInIfCondSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list) {
			if (sb.length() < 100)
				sb.append(x);
		}
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_read_sub_sequence ===
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopReadSubSequenceSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("z");
		for (var x : list)
			sb.append(sb.subSequence(0, 1)).append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_mid_loop_unsafe_method_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatMidLoopUnsafeMethodBailsSliceViolation {
	void m(String target, List<String> list) {
		var s = "abc";
		for (var x : list) {
			if (s.equals(target))
				s = s + x;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_middle_append_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatMiddleAppendReadsAccumulatorBailsSliceViolation {
	String f(String x) {
		String s = "";
		for (int i = 0; i < 3; ++i)
			s = s + "-" + s.length() + x;
		return s;
	}
}
// === end ===

// === case: string_concat_multi_var_decl_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatMultiVarDeclBailsSliceViolation {
	void m(List<String> list) {
		String s = "", t = "x";
		for (var v : list)
			s = s + v;
		t = s;
		System.out.println(t);
	}
}
// === end ===

// === case: string_concat_multivar_relational_rebalanced_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatMultivarRelationalRebalancedBailsSliceViolation {
	String f(int n, int mm, int j, int k) {
		String s = n < mm ? "x" : "y", t = j > k ? "p" : "q";
		for (var i = 0; i < 3; ++i)
			s += i;
		t = t.trim();
		return s + t;
	}
}
// === end ===

// === case: string_concat_nested_assignment_lhs_mismatch_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatNestedAssignmentLhsMismatchBailsSliceViolation {
	String f(String x) {
		String a = "";
		String s = "";
		// the check reports the inner assignment to `s`, while the line scanner stops at the first
		// `=` and reads `a`, so the two disagree about which variable the rewrite would replace
		for (var i = 0; i < 3; ++i)
			a = s = s + x;
		return a + s;
	}
}
// === end ===

// === case: string_concat_nested_if_body ===
// imports: java.util.List
class InputJitInefficiencyStringConcatNestedIfBodySliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			if (x != null)
				if (!x.isEmpty())
					sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_non_empty_init_concatenation ===
// imports: java.util.List
class InputJitInefficiencyStringConcatNonEmptyInitConcatenationSliceViolation {
	void m(List<String> list, boolean open, String tag) {
		final var sb = new StringBuilder();
		sb.append(open ? "<" + tag : tag + ">");
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_non_empty_init_literal ===
// imports: java.util.List
class InputJitInefficiencyStringConcatNonEmptyInitLiteralSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		sb.append("prefix");
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_non_empty_init_method_call ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatNonEmptyInitMethodCallSliceViolation {
	void m(List<String> list) {
		String s = compute();
		for (var x : list)
			s += x;
		System.out.println(s);
	}

	private String compute() {
		return "x";
	}
}
// === end ===

// === case: string_concat_non_empty_init_new ===
// imports: java.util.List
class InputJitInefficiencyStringConcatNonEmptyInitNewSliceViolation {
	void m(List<String> list, char[] chars) {
		final var sb = new StringBuilder();
		sb.append(new String(chars));
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_non_empty_init_sb_taken ===
// imports: java.util.List
class InputJitInefficiencyStringConcatNonEmptyInitSbTakenSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder("seed");
		final var stringBuilder = new StringBuilder();
		stringBuilder.append("prefix");
		for (var x : list)
			stringBuilder.append(x);
		final var s = stringBuilder.toString();
		System.out.println(s + sb);
	}
}
// === end ===

// === case: string_concat_non_empty_init_var ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatNonEmptyInitVarSliceViolation {
	void m(List<String> list, String otherVar) {
		String s = otherVar;
		for (var x : list)
			s = s + x;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_operand_unsafe_method_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatOperandUnsafeMethodBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list)
			s = s + s.replace('x', 'y');
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_packed_second_statement_in_decl_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatPackedSecondStatementInDeclBailsSliceViolation {
	void m(List<String> xs) {
		String s = ""; final boolean first = true;
		for (var x : xs)
			s += x;
		use(s, first);
	}

	void use(String a, boolean b) {
	}
}
// === end ===

// === case: string_concat_plus_assign_accepts_tab_between_lhs_and_op ===
// imports: java.util.List
class InputJitInefficiencyStringConcatPlusAssignAcceptsTabBetweenLhsAndOpSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_plus_assign_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatPlusAssignCharArrayOperandBailsSliceViolation {
	void m(int n, char[] buf) {
		// the operand gets its own append, where append(char[]) writes the characters
		String s = "";
		for (var i = 0; i < n; ++i)
			s += buf;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_plus_assign_do_while_tier3 ===
class InputJitInefficiencyStringConcatPlusAssignDoWhileTier3SliceViolation {
	void m() {
		final var sb = new StringBuilder();
		do
			sb.append("x");
		while (sb.length() < 5);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_plus_assign_null_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatPlusAssignNullOperandBailsSliceViolation {
	void m(int n) {
		// append(null) picks no overload, so the rewrite would not compile
		String s = "";
		for (var i = 0; i < n; ++i)
			s += null;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_plus_assign_unsafe_method_rhs_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatPlusAssignUnsafeMethodRhsBailsSliceViolation {
	void m(List<String> list) {
		var s = "abc";
		for (var x : list)
			s += s.replace('x', 'y');
		System.out.println(s);
	}
}
// === end ===