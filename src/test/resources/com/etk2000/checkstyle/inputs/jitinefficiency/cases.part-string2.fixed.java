package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: string_concat_do_while_tier3_while_no_space_fixed ===
class InputJitInefficiencyStringConcatDoWhileTier3WhileNoSpaceFixedSliceViolation {
	void m() {
		final var sb = new StringBuilder();
		do sb.append("y");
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
		var s = "";
		for (var x : list) {
			if (x != null)
				s = s + x;
			else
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
		var s = "";
		for (var x : list) {
			if (x != null)
				s = s + x;
			else
				log("skip");
		}
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_explicit_braced_body ===
// imports: java.util.List
class InputJitInefficiencyStringConcatExplicitBracedBodySliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(x);
		final var s = sb.toString();
		System.out.println(s);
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
		for (var x : list)
			this.f = f + x;
		sb.append(f);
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
			this.f = f + x;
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
			this.f = f + x;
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
			this.f = f + x;
	}
}
// === end ===

// === case: string_concat_gap_cross_scope_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatGapCrossScopeBailsSliceViolation {
	void g() {
		final var s = "in g";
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
		var s = "";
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
		var s = "";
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
		var s = new HashMap<String, Integer>().toString();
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
		var s = "";
		for (var x : list) {
			if (x == null)
				log("skip");
			else
				s = s + x;
		}
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_init_block_lambda_semicolon_bails ===
// imports: java.util.List
// imports: java.util.function.Supplier
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatInitBlockLambdaSemicolonBailsSliceViolation {
	void m(List<String> list) {
		var s = supply(() -> { return "seed"; });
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
		var s = String.join("-", a, b);
		for (var x : list)
			s = s + x;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_later_append_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatLaterAppendReadsAccumulatorBailsSliceViolation {
	String f() {
		var s = "";
		for (var i = 0; i < 3; ++i)
			s = s + "-" + s.length();
		return s;
	}
}
// === end ===

// === case: string_concat_middle_append_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatMiddleAppendReadsAccumulatorBailsSliceViolation {
	String f(String x) {
		var s = "";
		for (var i = 0; i < 3; ++i)
			s = s + "-" + s.length() + x;
		return s;
	}
}
// === end ===

// === case: string_concat_nested_assignment_lhs_mismatch_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatNestedAssignmentLhsMismatchBailsSliceViolation {
	String f(String x) {
		var a = "";
		var s = "";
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
		for (var x : list) {
			if (x != null) {
				if (!x.isEmpty())
					sb.append(x);
			}
		}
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
		var s = compute();
		for (var x : list)
			s += x;
		System.out.println(s);
	}

	private String compute() {
		return "x";
	}
}
// === end ===

// === case: string_concat_non_empty_init_var ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatNonEmptyInitVarSliceViolation {
	void m(List<String> list, String otherVar) {
		var s = otherVar;
		for (var x : list)
			s = s + x;
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_packed_second_statement_in_decl_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatPackedSecondStatementInDeclBailsSliceViolation {
	void m(List<String> xs) {
		final var sb = new StringBuilder();
		final var first = true;
		for (var x : xs)
			sb.append(x);
		final var s = sb.toString();
		use(s, first);
	}

	void use(String a, boolean b) {
	}
}
// === end ===

// === case: string_concat_plus_assign_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatPlusAssignCharArrayOperandBailsSliceViolation {
	void m(int n, char[] buf) {
		// the operand gets its own append, where append(char[]) writes the characters
		var s = "";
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
		do sb.append("x");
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
		var s = "";
		for (var i = 0; i < n; ++i)
			s += null;
		System.out.println(s);
	}
}
// === end ===