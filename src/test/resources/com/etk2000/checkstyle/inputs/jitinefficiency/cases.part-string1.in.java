package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: string_concat_accumulator_name_in_literal_operand ===
// imports: java.util.List
class InputJitInefficiencyStringConcatAccumulatorNameInLiteralOperandSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			s = s + x + "s"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_array_lhs_array_mutated_by_method_call_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.Arrays
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsArrayMutatedByMethodCallBailsSliceViolation {
	void m(List<String> list) {
		final var arr = new String[3];
		arr[0] = "";
		for (var x : list) {
			Arrays.fill(arr, "");
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: string_concat_array_lhs_array_var_reassigned_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsArrayVarReassignedBailsSliceViolation {
	void m(List<String> list) {
		var arr = new String[3];
		arr[0] = "";
		for (var x : list) {
			arr = newArr();
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private String[] newArr() {
		return new String[3];
	}
}
// === end ===

// === case: string_concat_array_lhs_body_line_mutates_index_external_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsBodyLineMutatesIndexExternalBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list)
			arr[k] = arr[k] + (x + ++k); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_chained_index_inner_var_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatArrayLhsChainedIndexInnerVarBailsSliceViolation {
	void m(int k) {
		final var matrix = new String[3][3];
		for (var i = 0; i < 3; ++i)
			matrix[k][i] = matrix[k][i] + "!"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_compound_assign_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsCompoundAssignIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k += 1;
		}
	}
}
// === end ===

// === case: string_concat_array_lhs_dotted_prefix_reassigned_unindented_below_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsDottedPrefixReassignedUnindentedBelowBailsSliceViolation {
	static class Obj {
		String[] f = new String[3];
	}

	Obj obj = new Obj();

	void m(List<String> list) {
		obj.f[0] = "";
		for (var x : list) {
			obj.f[0] = obj.f[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
obj = newObj();
		}
	}

	private Obj newObj() {
		return new Obj();
	}
}
// === end ===

// === case: string_concat_array_lhs_for_each_iter_var_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatArrayLhsForEachIterVarBailsSliceViolation {
	void m(int[] indices) {
		final var arr = new String[3];
		for (var x : indices)
			arr[x] = arr[x] + "!"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_multi_line_for_each_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatArrayLhsMultiLineForEachBailsSliceViolation {
	void m(int[] indices) {
		final var arr = new String[3];
		for (var i :
				indices)
			arr[i] = arr[i] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_multi_line_for_each_continuation_line_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatArrayLhsMultiLineForEachContinuationLineBailsSliceViolation {
	void m(int[] indices) {
		final var arr = new String[3];
		for (
				int i : indices)
			arr[i] = arr[i] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_mutated_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsMutatedIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			++k;
		}
	}
}
// === end ===

// === case: string_concat_array_lhs_negative_literal_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsNegativeLiteralIndexBailsSliceViolation {
	void m(List<String> list) {
		final var arr = new String[3];
		arr[2] = "";
		for (var x : list)
			arr[-1] = arr[-1] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_non_simple_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsNonSimpleIndexBailsSliceViolation {
	static class Index {
		int field;
	}

	void m(Index k, List<String> list) {
		final var arr = new String[10];
		arr[k.field] = "";
		for (var x : list)
			arr[k.field] = arr[k.field] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: string_concat_array_lhs_post_decrement_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsPostDecrementIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k--;
		}
	}
}
// === end ===

// === case: string_concat_array_lhs_post_increment_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsPostIncrementIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k++;
		}
	}
}
// === end ===

// === case: string_concat_array_lhs_reassigned_unindented_below_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsReassignedUnindentedBelowBailsSliceViolation {
	void m(List<String> list) {
		var arr = new String[3];
		arr[0] = "";
		for (var x : list) {
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
arr = newArr();
		}
	}

	private String[] newArr() {
		return new String[3];
	}
}
// === end ===

// === case: string_concat_array_lhs_simple_assign_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsSimpleAssignIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k = otherK();
		}
	}

	private int otherK() {
		return 0;
	}
}
// === end ===

// === case: string_concat_array_lhs_this_qualified_prefix_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatArrayLhsThisQualifiedPrefixMutatedBailsSliceViolation {
	static class Obj {
		String[] f = new String[3];
	}

	Obj obj = new Obj();

	void m(List<String> list) {
		obj.f[0] = "";
		for (var x : list) {
			this.obj = newObj();
			obj.f[0] = obj.f[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private Obj newObj() {
		return new Obj();
	}
}
// === end ===

// === case: string_concat_array_lhs_wrapped_for_header_braced ===
class InputJitInefficiencyStringConcatArrayLhsWrappedForHeaderBracedSliceViolation {
	void m(int n) {
		final var arr = new String[3];
		arr[0] = "";
		for (var i = 0;
				i < n; ++i) {
			arr[0] = arr[0] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(i);
		}
		System.out.println(arr[0]);
	}
}
// === end ===

// === case: string_concat_bare_indexed_read_of_this_qualified_array_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBareIndexedReadOfThisQualifiedArrayAccumulatorBailsSliceViolation {
	String[] arr;

	void m(int k, List<String> list) {
		this.arr[k] = "";
		for (var x : list) {
			this.arr[k] = this.arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			// the same slot under its other spelling, carried with its index
			System.out.println(arr[k]);
		}
	}
}
// === end ===

// === case: string_concat_bare_operand_reads_accumulator_alias_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBareOperandReadsAccumulatorAliasBailsSliceViolation {
	private String f = "";

	void m(List<String> list) {
		for (var x : list) {
			// the operand reads the accumulator under its other spelling, on the assignment's
			// own line, where only the spelling the rewrite redirects would have been caught
			this.f = this.f + f.length(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(x(list));
	}

	private String x(List<String> list) {
		return list.toString();
	}
}
// === end ===

// === case: string_concat_bare_read_of_nested_this_qualified_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBareReadOfNestedThisQualifiedAccumulatorBailsSliceViolation {
	static class Holder {
		String value = "";
	}

	private final Holder holder = new Holder();

	void m(List<String> list) {
		for (var x : list) {
			this.holder.value = this.holder.value + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			// the same storage one segment deeper, which a whole-identifier scan cannot see
			log(holder.value);
		}
	}

	private void log(String v) {
		System.out.println(v);
	}
}
// === end ===

// === case: string_concat_bare_read_of_this_qualified_accumulator_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBareReadOfThisQualifiedAccumulatorBailsSliceViolation {
	private String s = "";

	void m(List<String> list) {
		for (var v : list) {
			this.s = this.s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			// the same field under its other spelling, which the write-back only reaches after
			// the loop, so rewriting would feed this read the pre-loop value every iteration
			log(s);
		}
	}

	private void log(String v) {
		System.out.println(v);
	}
}
// === end ===

// === case: string_concat_block_comment_containing_brace_finds_real_close ===
// imports: java.util.List
class InputJitInefficiencyStringConcatBlockCommentContainingBraceFindsRealCloseSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			/* old code:
		}
		*/
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_block_comment_in_gap_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBlockCommentInGapBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		/* note: } unrelated brace */
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_block_comment_on_body_line_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBlockCommentOnBodyLineBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list)
			s = s + /* a + b */ x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_body_line_packs_second_statement_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBodyLinePacksSecondStatementBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list)
			s = s + x; log(x); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private void log(String x) {
	}
}
// === end ===

// === case: string_concat_body_line_text_block_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBodyLineTextBlockBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list) {
			s = s + """
					tail
					"""; // violation@opener: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_braced_close_line_packs_safe_use_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatBracedCloseLinePacksSafeUsePassesSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list) {
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(x);
		} log(s.length());
		System.out.println(s);
	}

	private void log(int n) {
	}
}
// === end ===

// === case: string_concat_braced_close_line_packs_unsafe_use_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBracedCloseLinePacksUnsafeUseBailsSliceViolation {
	void m(List<String> list, String target) {
		var s = "";
		for (var x : list) {
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			System.out.println(x);
		} log(s.equals(target));
		System.out.println(s);
	}

	private void log(boolean b) {
	}
}
// === end ===

// === case: string_concat_braced_do_while ===
class InputJitInefficiencyStringConcatBracedDoWhileSliceViolation {
	void m() {
		String s = "";
		do {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_braced_do_while_condition_wraps_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatBracedDoWhileConditionWrapsBailsSliceViolation {
	void m(boolean flag) {
		String s = "";
		do {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		while (s.length() < 5
				&& flag);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_braced_do_while_cuddled_terminator ===
class InputJitInefficiencyStringConcatBracedDoWhileCuddledTerminatorSliceViolation {
	void m() {
		String s = "";
		do {
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		} while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_braced_do_while_field_after_statement_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatBracedDoWhileFieldAfterStatementBailsSliceViolation {
	String f;

	void m(String f) {
		this.f = f;
		do {
			log();
			this.f = this.f + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		while (more());
	}
}
// === end ===

// === case: string_concat_braced_do_while_field_first_statement ===
class InputJitInefficiencyStringConcatBracedDoWhileFieldFirstStatementSliceViolation {
	String f;

	void m(String f) {
		this.f = f;
		do {
			this.f = this.f + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			log();
		}
		while (more());
	}
}
// === end ===

// === case: string_concat_braced_do_while_sibling_unsafe_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatBracedDoWhileSiblingUnsafeBailsSliceViolation {
	void m(String target) {
		var s = "a";
		do {
			log(s.equals(target));
			s = s + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		while (s.length() < 5);
		System.out.println(s);
	}

	private void log(boolean b) {
	}
}
// === end ===

// === case: string_concat_braced_do_while_unsafe_method_in_while_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatBracedDoWhileUnsafeMethodInWhileBailsSliceViolation {
	void m(String target) {
		var s = "";
		do {
			s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		while (s.equals(target));
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_braced_single_if_body ===
// imports: java.util.List
class InputJitInefficiencyStringConcatBracedSingleIfBodySliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			if (x != null)
				s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_bracket_index_arithmetic ===
class InputJitInefficiencyStringConcatBracketIndexArithmeticSliceViolation {
	String m(String[] data, int n) {
		String s = "";
		for (var i = 0; i < n; ++i)
			s = s + data[i + 1]; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		return s;
	}
}
// === end ===

// === case: string_concat_buried_assign_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatBuriedAssignBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		for (var x : list) {
			s = s.trim();
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_buried_in_if_with_braced_loop ===
// imports: java.util.List
class InputJitInefficiencyStringConcatBuriedInIfWithBracedLoopSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list) {
			log(x);
			if (x != null)
				s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			other();
		}
		System.out.println(s);
	}

	private void log(String x) {
	}

	private void other() {
	}
}
// === end ===

// === case: string_concat_commented_out_decl_above_is_skipped ===
// imports: java.util.List
class InputJitInefficiencyStringConcatCommentedOutDeclAboveIsSkippedSliceViolation {
	void m(List<String> list) {
		/* legacy:
		String s = "old";
		*/
		String s = "";
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_cuddled_else_below_body_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatCuddledElseBelowBodyBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x != null) {
				s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			} else {
				log("skip");
			}
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_cuddled_else_no_space_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatCuddledElseNoSpaceBailsSliceViolation {
	void m(List<String> list) {
		String s = "";
		for (var x : list)
			if (x != null) {
				s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			}else {
				log("skip");
			}
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_decl_null_initializer_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclNullInitializerBailsSliceViolation {
	void m(List<String> list) {
		// the initializer is spliced into its own append, and append(null) picks no overload
		String s = null;
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_decl_parenthesized_null_initializer_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclParenthesizedNullInitializerBailsSliceViolation {
	void m(List<String> list) {
		// grouping parens do not change which append overload the null picks
		String s = (null);
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_decl_parenthesized_seed_initializer ===
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclParenthesizedSeedInitializerSliceViolation {
	void m(List<String> list) {
		// the same parenthesized shape as the null bail, but nothing ambiguous inside it
		String s = ("seed");
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_decl_seed_initializer ===
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclSeedInitializerSliceViolation {
	void m(List<String> list) {
		String s = "seed";
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_decl_with_gap ===
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclWithGapSliceViolation {
	void m(List<String> list) {
		String s = "";
		final int x = compute();
		log("start");
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private int compute() {
		return 0;
	}

	private void log(String x) {
	}
}
// === end ===

// === case: string_concat_decl_with_gap_brace_in_string_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclWithGapBraceInStringPassesSliceViolation {
	void m(List<String> list) {
		String s = "";
		log("open brace: {");
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private void log(String x) {
	}
}
// === end ===

// === case: string_concat_decl_with_gap_mentions_var_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclWithGapMentionsVarBailsSliceViolation {
	void m(List<String> list) {
		var s = "";
		log(s);
		for (var x : list)
			s = s + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private void log(String s) {
	}
}
// === end ===

// === case: string_concat_decl_with_gap_string_mentions_var_passes ===
// imports: java.util.List
class InputJitInefficiencyStringConcatDeclWithGapStringMentionsVarPassesSliceViolation {
	void m(List<String> list) {
		String s = "";
		final int x = compute();
		log("track s now");
		for (var v : list)
			s = s + v; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private int compute() {
		return 0;
	}

	private void log(String x) {
	}
}
// === end ===

// === case: string_concat_do_while_close_comment_shares_while_line_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatDoWhileCloseCommentSharesWhileLineBailsSliceViolation {
	void m() {
		var s = "";
		do
			s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		/* note
		*/ while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_do_while_close_comment_shares_while_line_no_space_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyStringConcatDoWhileCloseCommentSharesWhileLineNoSpaceBailsSliceViolation {
	void m() {
		var s = "";
		do
			s = s + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		/* note
		*/ while(s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: string_concat_do_while_cuddled_terminator_decoy_while_below ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyStringConcatDoWhileCuddledTerminatorDecoyWhileBelowSliceViolation {
	private String f = "";

	void m(boolean c, int n, String f) {
		this.f = f;
		do
			if (c) {
				this.f = this.f + "y"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			} while (n < 3);
		System.out.println(this.f);
		do
			n = next(n);
		while (n < 9);
	}

	private int next(int x) {
		return x + 1;
	}
}
// === end ===