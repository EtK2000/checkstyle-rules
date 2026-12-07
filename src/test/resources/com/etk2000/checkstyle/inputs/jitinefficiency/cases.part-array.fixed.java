package com.etk2000.checkstyle.inputs.jitinefficiency;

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
		final var sb = new StringBuilder();
		sb.append(obj.f[k]);
		for (var x : list)
			sb.append(x);
		obj.f[k] = sb.toString();
		obj = newObj();
	}

	Obj newObj() {
		return new Obj();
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
		final var sb = new StringBuilder();
		sb.append(obj.f[k]);
		for (var x : list)
			sb.append(x);
		obj.f[k] = sb.toString();
		obj.f = newArr();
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
		matrix.cells[i][j] = "";
		final var sb = new StringBuilder();
		sb.append(matrix.cells[i][j]);
		for (var x : list)
			sb.append(x);
		matrix.cells[i][j] = sb.toString();
		this.matrix = pickNew();
	}

	Matrix pickNew() {
		return new Matrix();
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
		for (var entry : matrix.names)
			matrix.cells[k][j] = matrix.cells[k][j] + entry;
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
			matrix.cells[a][b] = matrix.cells[a][b] + j;
	}

	Matrix pickNew() {
		return new Matrix();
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
		matrix.cells[i][j] = "";
		final var sb = new StringBuilder();
		sb.append(matrix.cells[i][j]);
		for (var x : list) {
			/* this.matrix is fine */
			sb.append(x);
		}
		matrix.cells[i][j] = sb.toString();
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
		matrix.cells[i][j] = "";
		final var sb = new StringBuilder();
		sb.append(matrix.cells[i][j]);
		for (var x : list) {
			// this.matrix is fine
			sb.append(x);
		}
		matrix.cells[i][j] = sb.toString();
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
		matrix.cells[i][j] = "";
		final var sb = new StringBuilder();
		sb.append(matrix.cells[i][j]);
		for (var x : list) {
			log("this.matrix is fine");
			sb.append(x);
		}
		matrix.cells[i][j] = sb.toString();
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
		a.b[0] = "";
		for (var x : list) {
			a.b = newArr();
			a.b[0] = a.b[0] + x;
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
		matrix.cells[i][j] = "";
		for (var x : list) {
			this.matrix = pickNew();
			matrix.cells[i][j] = matrix.cells[i][j] + x;
		}
	}

	Matrix pickNew() {
		return new Matrix();
	}
}
// === end ===