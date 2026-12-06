package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: array_lhs_array_mentioned_in_block_comment_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsArrayMentionedInBlockCommentPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			/* arr is debug-only */
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_array_mentioned_in_char_literal_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsArrayMentionedInCharLiteralPassesSliceViolation {
	void m(int k, List<String> list) {
		final var a = new String[10];
		a[k] = "";
		for (var x : list) {
			log('a');
			a[k] = a[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private void log(char c) {
	}
}
// === end ===

// === case: array_lhs_array_mentioned_in_line_comment_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsArrayMentionedInLineCommentPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			// arr is dead
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_array_mentioned_in_string_literal_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsArrayMentionedInStringLiteralPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			log("debug arr");
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private void log(String s) {
	}
}
// === end ===

// === case: array_lhs_array_mentioned_in_text_block_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsArrayMentionedInTextBlockBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			log("""
					arr referenced here: arr[k]
					""");
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private void log(String s) {
	}
}
// === end ===

// === case: array_lhs_body_line_packs_chain_prefix_cousin_name_not_match_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsBodyLinePacksChainPrefixCousinNameNotMatchPassesSliceViolation {
	static class Obj {
		String[] f;
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list, String myObj) {
		obj.f[k] = "";
		for (var x : list)
			obj.f[k] = obj.f[k] + myObj.length(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_body_line_packs_chain_prefix_simple_assign_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsBodyLinePacksChainPrefixSimpleAssignBailsSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list)
			obj.f[k] = obj.f[k] + x; obj = newObj(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}

	Obj newObj() {
		return new Obj();
	}
}
// === end ===

// === case: array_lhs_body_line_packs_chain_prefix_string_literal_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsBodyLinePacksChainPrefixStringLiteralPassesSliceViolation {
	static class Obj {
		String[] f;
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list)
			obj.f[k] = obj.f[k] + "obj = newObj()"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_body_line_packs_full_chain_reassigned_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsBodyLinePacksFullChainReassignedBailsSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list)
			obj.f[k] = obj.f[k] + x; obj.f = newArr(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}

	String[] newArr() {
		return new String[10];
	}
}
// === end ===

// === case: array_lhs_body_line_packs_this_chain_prefix_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsBodyLinePacksThisChainPrefixMutatedBailsSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	Matrix matrix = new Matrix();

	void m(int i, int j, List<String> list) {
		this.matrix.cells[i][j] = "";
		for (var x : list)
			this.matrix.cells[i][j] = this.matrix.cells[i][j] + x; this.matrix = pickNew(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}

	Matrix pickNew() {
		return new Matrix();
	}
}
// === end ===

// === case: array_lhs_chain_prefix_behind_carried_comment_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsChainPrefixBehindCarriedCommentBailsSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list) {
			/* note:
			   don't */ obj = newObj();
			obj.f[k] = obj.f[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	Obj newObj() {
		return new Obj();
	}
}
// === end ===

// === case: array_lhs_chain_prefix_embedded_in_longer_name_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsChainPrefixEmbeddedInLongerNamePassesSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list, Obj myObj, Obj objTail) {
		obj.f[k] = "";
		for (var x : list) {
			myObj.f[k] = "left-embed";
			objTail.f[k] = "right-embed";
			obj.f[k] = obj.f[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_chain_prefix_in_carried_block_comment_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsChainPrefixInCarriedBlockCommentPassesSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list) {
			/* note:
			   obj is stale */
			obj.f[k] = obj.f[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_for_header_array_length_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderArrayLengthBailsSliceViolation {
	void m(int k) {
		final var arr = new String[10];
		for (var j = 0; j < arr.length; ++j)
			arr[k] = arr[k] + j; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_array_reassigned_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsForHeaderArrayReassignedBailsSliceViolation {
	static final int CONSTANT = 0;

	void m() {
		var arr = new String[10];
		int j;
		for (arr = newArr(), j = 0; j < arr.length; ++j)
			arr[CONSTANT] = arr[CONSTANT] + j; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}

	String[] newArr() {
		return new String[10];
	}
}
// === end ===

// === case: array_lhs_for_header_block_comment_binding_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsForHeaderBlockCommentBindingBailsSliceViolation {
	void m(List<Integer> list) {
		final var arr = new String[10];
		for (/* note */ var x : list)
			arr[x] = arr[x] + "!"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_chain_prefix_mentioned_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsForHeaderChainPrefixMentionedBailsSliceViolation {
	static class Matrix {
		List<String> names;
		String[][] cells;
	}

	final Matrix matrix = new Matrix();

	void m(int k, int j) {
		for (var entry : this.matrix.names)
			this.matrix.cells[k][j] = this.matrix.cells[k][j] + entry; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_chain_prefix_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsForHeaderChainPrefixMutatedBailsSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	Matrix matrix = new Matrix();

	void m(int a, int b, int n) {
		int j;
		for (this.matrix = pickNew(), j = 0; j < n; ++j)
			this.matrix.cells[a][b] = this.matrix.cells[a][b] + j; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}

	Matrix pickNew() {
		return new Matrix();
	}
}
// === end ===

// === case: array_lhs_for_header_classic_multiline_comment_mentions_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderClassicMultilineCommentMentionsIndexBailsSliceViolation {
	void m(int k, int n) {
		final var arr = new String[10];
		for (var j = 0; /* advance
				using k */ j < n; ++j)
			arr[k] = arr[k] + j; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_foreach_multiline_comment_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsForHeaderForeachMultilineCommentIndexBailsSliceViolation {
	void m(int[] indices) {
		final var arr = new String[10];
		for (var i : /* over
				all */ indices)
			arr[i] = arr[i] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_line_comment_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsForHeaderLineCommentIndexBailsSliceViolation {
	void m(int[] indices) {
		final var arr = new String[10];
		for ( // trailing
				var i : indices)
			arr[i] = arr[i] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_multiline_comment_index_in_header_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsForHeaderMultilineCommentIndexInHeaderBailsSliceViolation {
	void m() {
		final var arr = new String[10];
		for (var j = 0; /* count
				down */ j < arr.length; ++j)
			arr[j] = arr[j] + j; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_multiline_comment_mentions_index_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderMultilineCommentMentionsIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		for (var x : /* pick the
				source using k */ list)
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_multiline_comment_nested_open_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderMultilineCommentNestedOpenBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		for (var x : /* outer /* still
				open */ list)
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_multiline_comment_no_index_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderMultilineCommentNoIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		for (var x : /* pick
				the source */ list)
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_multiline_comment_spans_rparen_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderMultilineCommentSpansRparenBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		for (var x : list /* trailing
				note */)
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_string_literal_with_paren_bails ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsForHeaderStringLiteralWithParenBailsSliceViolation {
	void m(int k) {
		final var arr = new String[10];
		for (var x : List.of("("))
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_for_header_text_block_in_parens_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsForHeaderTextBlockInParensBailsSliceViolation {
	void m(int k) {
		final var arr = new String[10];
		for (var x : List.of("""
				src""".lines().toList()))
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_index_mutation_in_string_literal_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsIndexMutationInStringLiteralPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			log("reset ++k");
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private void log(String s) {
	}
}
// === end ===

// === case: array_lhs_integer_literal_index ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsIntegerLiteralIndexSliceViolation {
	void m(List<String> list) {
		final var arr = new String[10];
		for (var x : list)
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_longer_name_not_substring_match_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsLongerNameNotSubstringMatchPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			final var myArr = compute();
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private String compute() {
		return "x";
	}
}
// === end ===

// === case: array_lhs_loop_after_statement_label_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsLoopAfterStatementLabelBailsSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		outer:
		for (var x : list)
			obj.f[k] = obj.f[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_member_k_does_not_count_as_mutation ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsMemberKDoesNotCountAsMutationSliceViolation {
	static class Obj {
		int k;
	}

	final Obj obj = new Obj();

	void m(int k, List<String> list) {
		final var arr = new String[10];
		for (var x : list) {
			obj.k = 5;
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_nested_loop_inner_var_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyArrayLhsNestedLoopInnerVarBailsSliceViolation {
	void m(int m, int n) {
		final var arr = new String[10];
		for (var k = 0; k < m; ++k) {
			for (var i = 0; i < n; ++i)
				arr[i] = arr[i] + k; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_prefix_name_not_substring_match_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsPrefixNameNotSubstringMatchPassesSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			final var arrayList = newList();
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private String newList() {
		return "x";
	}
}
// === end ===

// === case: array_lhs_right_shift_compound_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsRightShiftCompoundIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k >>>= 1;
		}
	}
}
// === end ===

// === case: array_lhs_right_shift_regular_compound_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsRightShiftRegularCompoundIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k >>= 1;
		}
	}
}
// === end ===

// === case: array_lhs_root_identifier_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsRootIdentifierMutatedBailsSliceViolation {
	static class Obj {
		String[] f = new String[10];
	}

	Obj obj = new Obj();

	void m(int k, List<String> list) {
		obj.f[k] = "";
		for (var x : list) {
			obj = newObj();
			obj.f[k] = obj.f[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	Obj newObj() {
		return new Obj();
	}
}
// === end ===

// === case: array_lhs_shift_compound_index_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsShiftCompoundIndexBailsSliceViolation {
	void m(int k, List<String> list) {
		final var arr = new String[10];
		arr[k] = "";
		for (var x : list) {
			arr[k] = arr[k] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			k <<= 1;
		}
	}
}
// === end ===

// === case: array_lhs_this_chain_in_block_comment_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsThisChainInBlockCommentPassesSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	final Matrix matrix = new Matrix();

	void m(int i, int j, List<String> list) {
		this.matrix.cells[i][j] = "";
		for (var x : list) {
			/* this.matrix is fine */
			this.matrix.cells[i][j] = this.matrix.cells[i][j] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_this_chain_in_comment_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsThisChainInCommentPassesSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	final Matrix matrix = new Matrix();

	void m(int i, int j, List<String> list) {
		this.matrix.cells[i][j] = "";
		for (var x : list) {
			// this.matrix is fine
			this.matrix.cells[i][j] = this.matrix.cells[i][j] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: array_lhs_this_chain_in_string_literal_passes ===
// imports: java.util.List
class InputJitInefficiencyArrayLhsThisChainInStringLiteralPassesSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	final Matrix matrix = new Matrix();

	void m(int i, int j, List<String> list) {
		this.matrix.cells[i][j] = "";
		for (var x : list) {
			log("this.matrix is fine");
			this.matrix.cells[i][j] = this.matrix.cells[i][j] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	private void log(String s) {
	}
}
// === end ===

// === case: array_lhs_this_chain_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsThisChainMutatedBailsSliceViolation {
	static class Inner {
		String[] b;
	}

	final Inner a = new Inner();

	void m(List<String> list) {
		this.a.b[0] = "";
		for (var x : list) {
			this.a.b = newArr();
			this.a.b[0] = this.a.b[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	String[] newArr() {
		return new String[10];
	}
}
// === end ===

// === case: array_lhs_this_chain_prefix_mutated_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyArrayLhsThisChainPrefixMutatedBailsSliceViolation {
	static class Matrix {
		String[][] cells;
	}

	Matrix matrix = new Matrix();

	void m(int i, int j, List<String> list) {
		this.matrix.cells[i][j] = "";
		for (var x : list) {
			this.matrix = pickNew();
			this.matrix.cells[i][j] = this.matrix.cells[i][j] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}

	Matrix pickNew() {
		return new Matrix();
	}
}
// === end ===

// === case: array_lhs_typed_array_parameter ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsTypedArrayParameterSliceViolation {
	void m(List<String> list, String[] arr) {
		for (var x : list)
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_varargs_array_parameter ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsVarargsArrayParameterSliceViolation {
	void m(List<String> list, String[]... arr) {
		for (var x : list)
			arr[0][0] = arr[0][0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===

// === case: array_lhs_varargs_parameter ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyArrayLhsVarargsParameterSliceViolation {
	void m(List<String> list, String... arr) {
		for (var x : list)
			arr[0] = arr[0] + x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
	}
}
// === end ===