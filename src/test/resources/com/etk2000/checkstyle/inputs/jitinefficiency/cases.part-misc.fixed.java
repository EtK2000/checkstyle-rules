package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: explicit_form_array_lhs_this_array ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsThisArraySliceViolation {
	String[] arr;

	void m(int k, List<String> list) {
		arr[k] = "";
		final var sb = new StringBuilder();
		sb.append(arr[k]);
		for (var x : list)
			sb.append(x);
		arr[k] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_array_lhs_this_chained_index ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsThisChainedIndexSliceViolation {
	String[][] grid;

	void m(int k, int j, List<String> list) {
		grid[k][j] = "";
		final var sb = new StringBuilder();
		sb.append(grid[k][j]);
		for (var x : list)
			sb.append(x);
		grid[k][j] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_deep_nested_field ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormDeepNestedFieldSliceViolation {
	static class Holder {
		Holder next;
		String value;
	}

	final Holder holder = new Holder();

	void m(List<String> list) {
		holder.next.value = "";
		final var sb = new StringBuilder();
		sb.append(holder.next.value);
		for (var x : list)
			sb.append(x);
		holder.next.value = sb.toString();
	}
}
// === end ===

// === case: explicit_form_do_while_tier3 ===
class InputJitInefficiencyExplicitFormDoWhileTier3SliceViolation {
	void m() {
		final var sb = new StringBuilder();
		do sb.append("x");
		while (sb.length() < 5);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: explicit_form_fqn_array_lhs ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormFqnArrayLhsSliceViolation {
	void m(int k, List<String> list) {
		final var local = new String[10];
		local[k] = "";
		final var sb = new StringBuilder();
		sb.append(local[k]);
		for (var x : list)
			sb.append(x);
		local[k] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_this_dot_nested ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormThisDotNestedSliceViolation {
	static class Holder {
		Holder next;
		String value;
	}

	final Holder holder = new Holder();

	void m(List<String> list) {
		holder.value = "";
		final var sb = new StringBuilder();
		sb.append(holder.value);
		for (var x : list)
			sb.append(x);
		holder.value = sb.toString();
	}
}
// === end ===

// === case: field_lhs_tier2_do_while_after_statement_label_bails ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyFieldLhsTier2DoWhileAfterStatementLabelBailsSliceViolation {
	private String out = "";

	void m(String out, String x, boolean c) {
		this.out = out;
		outer:
		do
			this.out = this.out + x;
		while (c);
	}
}
// === end ===

// === case: foreign_category_enum_values_field_lhs_does_not_borrow_concat_rewrite ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyForeignCategoryEnumValuesFieldLhsDoesNotBorrowConcatRewriteSliceViolation {
	enum Color {
		BLUE
	}

	int total;

	int m() {
		// the loop rewriter's field path synthesizes a String declaration without resolving the
		// field's type, so reaching it from another category emitted `this.total = sb.toString();`
		for (var i = 0; i < 3; ++i)
			this.total = total + Color.values().length;
		return total;
	}
}
// === end ===

// === case: foreign_category_reusable_object_does_not_borrow_concat_rewrite ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyForeignCategoryReusableObjectDoesNotBorrowConcatRewriteSliceViolation {
	int total;

	int m() {
		for (var i = 0; i < 3; ++i)
			this.total = total + Pattern.compile("a").pattern().length();
		return total;
	}
}
// === end ===

// === case: structural_double_brace_fqn ===
// imports: java.util.ArrayList
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
class InputJitInefficiencyStructuralDoubleBraceFqnSliceViolation {
	void m() {
		final var list = new ArrayList<String>() {{
			add("a");
		}};
		System.out.println(list);
	}
}
// === end ===