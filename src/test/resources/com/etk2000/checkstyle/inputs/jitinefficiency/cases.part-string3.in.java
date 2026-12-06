package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: string_concat_plus_assign_while ===
class InputJitInefficiencyStringConcatPlusAssignWhileSliceViolation {
	void m(boolean cond) {
		String s = "";
		while (cond)
			s += getNext(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private String getNext() {
		return "x";
	}
}
// === end ===

// === case: string_concat_post_loop_write_behind_carried_comment_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatPostLoopWriteBehindCarriedCommentBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		/* note:
		   don't */ s = s.trim();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_prepend_char_array_joined_with_sibling ===
class InputJitInefficiencyStringConcatPrependCharArrayJoinedWithSiblingSliceViolation {
	void m(int n, char[] buf, String a) {
		// two prepends are joined into one insert, whose argument is a String however buf renders
		String s = "";
		for (var i = 0; i < n; ++i)
			s = a + buf + s; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_prepend_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatPrependCharArrayOperandBailsSliceViolation {
	void m(int n, char[] buf) {
		// a lone prepend becomes insert(0, buf), which binds insert(int, char[])
		String s = "";
		for (var i = 0; i < n; ++i)
			s = buf + s; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_prepend_insert_sb_taken ===
// imports: java.util.List
class InputJitInefficiencyStringConcatPrependInsertSbTakenSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder("seed");
		String s = "";
		for (var x : list)
			s = ">>" + s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + sb);
	}
}
// === end ===

// === case: string_concat_prepend_operand_unsafe_method_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatPrependOperandUnsafeMethodBailsSliceViolation {
	void m(List<String> list) {
		var s = "a";
		for (var x : list)
			s = s.replace('x', 'y') + s; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_prepend_then_append_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatPrependThenAppendReadsAccumulatorBailsSliceViolation {
	String f(String p) {
		String s = "";
		for (int i = 0; i < 3; ++i)
			s = p + s + s.length(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_reassigned_after_loop_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatReassignedAfterLoopBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		s = s.trim();
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_relational_gt_init_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatRelationalGtInitPassesSliceViolation {
	String m(int n, int mm, List<String> values) {
		String s = n > mm ? "x" : "y";
		for (var v : values)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_relational_lt_single_declarator_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatRelationalLtSingleDeclaratorPassesSliceViolation {
	String m(int n, int mm, List<String> values) {
		String s = n < mm ? "x" : "y";
		for (var v : values)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_same_line_else_body_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatSameLineElseBodyBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x != null)
				s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			else log("skip");
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_sb_and_stringbuilder_and_sb2_taken ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbAndStringbuilderAndSb2TakenSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder("a");
		final var stringBuilder = new StringBuilder("b");
		final var sb2 = new StringBuilder("c");
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + sb + stringBuilder + sb2);
	}
}
// === end ===

// === case: string_concat_sb_and_stringbuilder_taken ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbAndStringbuilderTakenSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder("a");
		final var stringBuilder = new StringBuilder("b");
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + sb + stringBuilder);
	}
}
// === end ===

// === case: string_concat_sb_free_in_block_comment ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbFreeInBlockCommentSliceViolation {
	void m(List<String> list) {
		/* sb */
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_sb_free_in_line_comment ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbFreeInLineCommentSliceViolation {
	void m(List<String> list) {
		// sb is not used here
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_sb_free_in_string_literal ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbFreeInStringLiteralSliceViolation {
	void m(List<String> list) {
		System.out.println("sb");
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_sb_free_in_text_block ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbFreeInTextBlockSliceViolation {
	void m(List<String> list) {
		final var tb = """
				sb
				""";
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + tb);
	}
}
// === end ===

// === case: string_concat_sb_substring_identifier_free ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbSubstringIdentifierFreeSliceViolation {
	void m(List<String> list) {
		final var sbCount = list.size();
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + sbCount);
	}
}
// === end ===

// === case: string_concat_sb_taken_by_field ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbTakenByFieldSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	void m(List<String> list) {
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		sb.append(s);
	}
}
// === end ===

// === case: string_concat_sb_taken_by_local ===
// imports: java.util.List
class InputJitInefficiencyStringConcatSbTakenByLocalSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder("seed");
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s + sb);
	}
}
// === end ===

// === case: string_concat_single_append_reads_accumulator ===
class InputJitInefficiencyStringConcatSingleAppendReadsAccumulatorSliceViolation {
	String f() {
		String s = "";
		for (int i = 0; i < 3; ++i)
			s = s + s.length(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_text_block_above_body_line ===
// imports: java.util.List
class InputJitInefficiencyStringConcatTextBlockAboveBodyLineSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			final var note = """
					note
					""";
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(note);
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_text_block_below_loop_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatTextBlockBelowLoopBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(x);
		}
		final var tb = """
				note
				""";
		System.out.println(s + tb);
	}
}
// === end ===

// === case: string_concat_text_block_close_line_reads_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatTextBlockCloseLineReadsAccumulatorBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			final var note = """
					note""" + s;
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(note);
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_text_block_containing_brace_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatTextBlockContainingBraceBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list) {
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			final var tb = """
}
	""";
			System.out.println(tb);
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_this_qualified_read_of_bare_qualified_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatThisQualifiedReadOfBareQualifiedAccumulatorBailsSliceViolation {
	static class Holder {
		String value = "";
	}

	private final Holder holder = new Holder();

	void m(List<String> list) {
		for (var x : list) {
			holder.value = holder.value + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			// the same storage with `this.` put back: the other direction of the alias rule
			System.out.println(this.holder.value);
		}
	}
}
// === end ===

// === case: string_concat_tier2_body_call_with_paren_argument_stays_tier2 ===
// imports: java.util.List
class InputJitInefficiencyStringConcatTier2BodyCallWithParenArgumentStaysTier2SliceViolation {
	void m(List<String> list, int i) {
		var s = "";
		do s += list.get(i); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (--i > 0);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_accepts_tab_separator ===
class InputJitInefficiencyStringConcatTier2DoWhileAcceptsTabSeparatorSliceViolation {
	void m() {
		String s = "";
		do	s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_array_lhs_external_index ===
class InputJitInefficiencyStringConcatTier2DoWhileArrayLhsExternalIndexSliceViolation {
	void m(int k) {
		final var arr = new String[10];
		do arr[k] = arr[k] + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (arr[k].length() < 5);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_array_lhs_mutated_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileArrayLhsMutatedIndexBailsSliceViolation {
	void m(String[] arr, int k) {
		do arr[k] = arr[k] + (++k); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (arr[k] != null);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_bare_read_of_this_qualified_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileBareReadOfThisQualifiedAccumulatorBailsSliceViolation {
	private String f = "";

	void m() {
		// the rewrite never updates `f`, so a condition reading it would never stop
		do this.f = this.f + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (f.length() < 5);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_block_comment_in_do_line_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileBlockCommentInDoLineBailsSliceViolation {
	void m() {
		String s = "";
		do /* note */ s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_block_comment_in_while_line_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileBlockCommentInWhileLineBailsSliceViolation {
	void m() {
		String s = "";
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (/* note */ s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_chained_expands_to_tier3 ===
class InputJitInefficiencyStringConcatTier2DoWhileChainedExpandsToTier3SliceViolation {
	void m(String x) {
		String s = "";
		do s = s + ", " + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_chained_index ===
class InputJitInefficiencyStringConcatTier2DoWhileChainedIndexSliceViolation {
	void m(int k, int j) {
		final var matrix = new String[10][10];
		do matrix[k][j] = matrix[k][j] + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (matrix[k][j].length() < 5);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_char_array_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileCharArrayOperandBailsSliceViolation {
	void m(char[] buf) {
		// the tier-2 rewrite is its own function, so it needs the operand gate of its own
		String s = "";
		do s = s + buf; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_char_literal_paren_stays_tier2 ===
class InputJitInefficiencyStringConcatTier2DoWhileCharLiteralParenStaysTier2SliceViolation {
	void m() {
		String s = "";
		do s += '('; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_field_lhs_sb_taken ===
class InputJitInefficiencyStringConcatTier2DoWhileFieldLhsSbTakenSliceViolation {
	private final StringBuilder sb = new StringBuilder();

	String f;

	void m() {
		this.f = "";
		do this.f = this.f + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (this.f.length() < 5);
		sb.append(this.f);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_field_this ===
class InputJitInefficiencyStringConcatTier2DoWhileFieldThisSliceViolation {
	String f;

	void m() {
		do this.f = this.f + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (this.f.length() < 5);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_gap_mentions_var_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileGapMentionsVarBailsSliceViolation {
	void m() {
		String s = "";
		log(s);
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_tier2_do_while_mismatched_while_indent_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileMismatchedWhileIndentBailsSliceViolation {
	void m() {
		String s = "";
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_nested_scope_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileNestedScopeBailsSliceViolation {
	String m(boolean flag) {
		String s = "";
		if (flag) {
			do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			while (s.length() < 5);
		}
		return s;
	}
}
// === end ===

// === case: string_concat_tier2_do_while_no_space_terminator ===
class InputJitInefficiencyStringConcatTier2DoWhileNoSpaceTerminatorSliceViolation {
	void m() {
		String s = "";
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while(s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_paren_in_literal_stays_tier2 ===
class InputJitInefficiencyStringConcatTier2DoWhileParenInLiteralStaysTier2SliceViolation {
	void m() {
		String s = "";
		do s += "("; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_prepend_and_append_expands_to_tier3 ===
class InputJitInefficiencyStringConcatTier2DoWhilePrependAndAppendExpandsToTier3SliceViolation {
	void m() {
		String s = "";
		do s = "<" + s + ">"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_prepend_stays_tier2 ===
class InputJitInefficiencyStringConcatTier2DoWhilePrependStaysTier2SliceViolation {
	void m() {
		String s = "";
		do s = "<" + s; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_reassigned_after_loop_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileReassignedAfterLoopBailsSliceViolation {
	void m(int n) {
		String result = "";
		var x = n;
		do result = result + "a"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (--x > 0);
		result = result.trim();
		System.out.println(result);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_sb_taken ===
class InputJitInefficiencyStringConcatTier2DoWhileSbTakenSliceViolation {
	void m() {
		final var sb = new StringBuilder("seed");
		String s = "";
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s + sb);
	}
}
// === end ===

// === case: string_concat_tier2_do_while_unsafe_method_in_while_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier2DoWhileUnsafeMethodInWhileBailsSliceViolation {
	void m(String target) {
		String s = "";
		do s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.equals(target));
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_tier3_do_while_unsafe_method_in_while_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatTier3DoWhileUnsafeMethodInWhileBailsSliceViolation {
	void m(String target) {
		var s = "";
		do
			s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.equals(target));
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_unary_increment_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatUnaryIncrementOperandBailsSliceViolation {
	int count;

	String f(int n) {
		String s = "";
		for (int i = 0; i < n; ++i)
			s = s + ++count; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_unary_plus_operand_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatUnaryPlusOperandBailsSliceViolation {
	String f(int n, int b) {
		String s = "";
		for (int i = 0; i < n; ++i)
			s = s + +b; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_var_decl ===
// imports: java.util.List
class InputJitInefficiencyStringConcatVarDeclSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list)
			s += x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_after_closed_block_comment ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatWhileHeaderAfterClosedBlockCommentSliceViolation {
	String f;

	void m(boolean cond, String f) {
		this.f = f;
		/* note
		foo( */
		while (cond)
			this.f = this.f + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_while_header_in_carried_block_comment_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatWhileHeaderInCarriedBlockCommentBailsSliceViolation {
	String f;

	void m(boolean cond, String f) {
		this.f = f;
		/* note
		foo( */ while (cond)
			this.f = this.f + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_while_header_no_space ===
class InputJitInefficiencyStringConcatWhileHeaderNoSpaceSliceViolation {
	void m(boolean cond) {
		String s = "";
		while(cond)
			s = s + getNext(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private String getNext() {
		return "x";
	}
}
// === end ===

// === case: string_concat_while_header_packed_statement_braced ===
class InputJitInefficiencyStringConcatWhileHeaderPackedStatementBracedSliceViolation {
	void m(int n) {
		String s = "";
		while (n > 0) { --n;
			s += "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_reads_length ===
class InputJitInefficiencyStringConcatWhileHeaderReadsLengthSliceViolation {
	void m() {
		String s = "";
		while (s.length() < 10)
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_unsafe_method_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatWhileHeaderUnsafeMethodBailsSliceViolation {
	void m(String target) {
		String s = "";
		while (!s.equals(target))
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_wraps_braced ===
class InputJitInefficiencyStringConcatWhileHeaderWrapsBracedSliceViolation {
	void m(int n) {
		String s = "";
		while (n > 0
				&& n < 100) {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			--n;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_wraps_reads_length ===
class InputJitInefficiencyStringConcatWhileHeaderWrapsReadsLengthSliceViolation {
	void m(int n) {
		String s = "";
		while (n > 0
				&& s.length() < 10) {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			--n;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_while_header_wraps_unsafe_method_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatWhileHeaderWrapsUnsafeMethodBailsSliceViolation {
	void m(int n, String target) {
		String s = "";
		while (n > 0
				&& !s.equals(target)) {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			--n;
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_wrapped_for_header_braced ===
class InputJitInefficiencyStringConcatWrappedForHeaderBracedSliceViolation {
	void m(int n) {
		String s = "";
		for (var i = 0;
				i < n; ++i) {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_wrapped_while_header_reads_length_sb_taken ===
class InputJitInefficiencyStringConcatWrappedWhileHeaderReadsLengthSbTakenSliceViolation {
	String f() {
		final var sb = new StringBuilder("seed");
		String s = "";
		while (s.length()
				< 10)
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s + sb;
	}
}
// === end ===