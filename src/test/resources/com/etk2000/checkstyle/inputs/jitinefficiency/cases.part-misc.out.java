package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: boxed_constructor_boolean_false_literal ===
class InputJitInefficiencyBoxedConstructorBooleanFalseLiteralSliceViolation {
	void m() {
		final var c = Boolean.FALSE;
		System.out.println(c);
	}
}
// === end ===

// === case: boxed_constructor_boolean_literal ===
class InputJitInefficiencyBoxedConstructorBooleanLiteralSliceViolation {
	void m() {
		final var c = Boolean.TRUE;
		System.out.println(c);
	}
}
// === end ===

// === case: boxed_constructor_boolean_literal_with_padding ===
class InputJitInefficiencyBoxedConstructorBooleanLiteralWithPaddingSliceViolation {
	void m() {
		final var c = Boolean.TRUE;
		System.out.println(c);
	}
}
// === end ===

// === case: boxed_constructor_boolean_string_arg_with_paren ===
class InputJitInefficiencyBoxedConstructorBooleanStringArgWithParenSliceViolation {
	void m() {
		final var c = Boolean.valueOf("true)");
		System.out.println(c);
	}
}
// === end ===

// === case: boxed_constructor_boolean_variable ===
class InputJitInefficiencyBoxedConstructorBooleanVariableSliceViolation {
	void m(boolean flag) {
		final var d = Boolean.valueOf(flag);
		System.out.println(d);
	}
}
// === end ===

// === case: boxed_constructor_byte_constructor ===
class InputJitInefficiencyBoxedConstructorByteConstructorSliceViolation {
	void m() {
		final var h = Byte.valueOf((byte) 1);
		System.out.println(h);
	}
}
// === end ===

// === case: boxed_constructor_character_constructor ===
class InputJitInefficiencyBoxedConstructorCharacterConstructorSliceViolation {
	void m() {
		final var i = Character.valueOf('c');
		System.out.println(i);
	}
}
// === end ===

// === case: boxed_constructor_double_constructor ===
class InputJitInefficiencyBoxedConstructorDoubleConstructorSliceViolation {
	void m() {
		final var e = Double.valueOf(3.14);
		System.out.println(e);
	}
}
// === end ===

// === case: boxed_constructor_float_constructor ===
class InputJitInefficiencyBoxedConstructorFloatConstructorSliceViolation {
	void m() {
		final var f = Float.valueOf(1.5f);
		System.out.println(f);
	}
}
// === end ===

// === case: boxed_constructor_float_double_argument_bails ===
// skip-reason: cannot rewrite the boxed constructor: it is qualified
class InputJitInefficiencyBoxedConstructorFloatDoubleArgumentBailsSliceViolation {
	void m() {
		// Float is the one boxed type whose valueOf is narrower than its constructor: there is no
		// Float.valueOf(double), so the rewrite would not compile
		final var f = new Float(1.5);
		System.out.println(f);
	}
}
// === end ===

// === case: boxed_constructor_float_variable_argument_bails ===
// skip-reason: cannot rewrite the boxed constructor: it is qualified
class InputJitInefficiencyBoxedConstructorFloatVariableArgumentBailsSliceViolation {
	void m(float g) {
		// safe in fact, but the suffix is all the fixer reads, so an identifier is refused
		final var f = new Float(g);
		System.out.println(f);
	}
}
// === end ===

// === case: boxed_constructor_foreign_qualifier ===
// skip-reason: cannot rewrite the boxed constructor: it is qualified
class InputJitInefficiencyBoxedConstructorForeignQualifierSliceViolation {
	void m() {
		final var x = new com.example.Integer(42);
		System.out.println(x);
	}
}
// === end ===

// === case: boxed_constructor_integer_constructor ===
class InputJitInefficiencyBoxedConstructorIntegerConstructorSliceViolation {
	void m() {
		final var a = Integer.valueOf(42);
		System.out.println(a);
	}
}
// === end ===

// === case: boxed_constructor_long_constructor ===
class InputJitInefficiencyBoxedConstructorLongConstructorSliceViolation {
	void m() {
		final var b = Long.valueOf(100L);
		System.out.println(b);
	}
}
// === end ===

// === case: boxed_constructor_short_constructor ===
class InputJitInefficiencyBoxedConstructorShortConstructorSliceViolation {
	void m() {
		final var g = Short.valueOf((short) 1);
		System.out.println(g);
	}
}
// === end ===

// === case: enum_constant_field_concat_in_loop ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyEnumConstantFieldConcatInLoopSliceViolation {
	enum Mode {
		plain;

		static void grow(int n) {
			for (var i = 0; i < n; ++i)
				plain.label = plain.label + "x";
		}

		String label = "";
	}
}
// === end ===

// === case: enum_constant_receiver_regex_in_loop_not_reported ===
class InputJitInefficiencyEnumConstantReceiverRegexInLoopNotReportedSliceViolation {
	enum Mode {
		plain;

		static int count(int n) {
			var total = 0;
			for (var i = 0; i < n; ++i)
				total += plain.matches("a+") ? 1 : 0;
			return total;
		}

		boolean matches(String regex) {
			return false;
		}
	}
}
// === end ===

// === case: explicit_form_array_lhs_chained_index ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsChainedIndexSliceViolation {
	void m(int k, int j, List<String> list) {
		final var matrix = new String[10][10];
		matrix[k][j] = "";
		final var sb = new StringBuilder();
		sb.append(matrix[k][j]);
		for (var x : list)
			sb.append(x);
		matrix[k][j] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_array_lhs_classic_for ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyExplicitFormArrayLhsClassicForSliceViolation {
	void m(int n) {
		final var arr = new String[n];
		for (var i = 0; i < n; ++i)
			arr[i] = arr[i] + "!";
	}
}
// === end ===

// === case: explicit_form_array_lhs_external_index ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsExternalIndexSliceViolation {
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

// === case: explicit_form_array_lhs_this_array ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsThisArraySliceViolation {
	String[] arr;

	void m(int k, List<String> list) {
		this.arr[k] = "";
		final var sb = new StringBuilder();
		sb.append(this.arr[k]);
		for (var x : list)
			sb.append(x);
		this.arr[k] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_array_lhs_this_chained_index ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormArrayLhsThisChainedIndexSliceViolation {
	String[][] grid;

	void m(int k, int j, List<String> list) {
		this.grid[k][j] = "";
		final var sb = new StringBuilder();
		sb.append(this.grid[k][j]);
		for (var x : list)
			sb.append(x);
		this.grid[k][j] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_chained ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormChainedSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(", ").append(x);
		final var result = sb.toString();
		System.out.println(result);
	}
}
// === end ===

// === case: explicit_form_classic_for ===
class InputJitInefficiencyExplicitFormClassicForSliceViolation {
	void m(int n) {
		final var sb = new StringBuilder();
		for (var i = 0; i < n; ++i)
			sb.append(i);
		final var result = sb.toString();
		System.out.println(result);
	}
}
// === end ===

// === case: explicit_form_deep_chain ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormDeepChainSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(x).append(",").append(" ").append(x);
		final var result = sb.toString();
		System.out.println(result);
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
		this.holder.next.value = "";
		final var sb = new StringBuilder();
		sb.append(this.holder.next.value);
		for (var x : list)
			sb.append(x);
		this.holder.next.value = sb.toString();
	}
}
// === end ===

// === case: explicit_form_do_while_tier2 ===
class InputJitInefficiencyExplicitFormDoWhileTier2SliceViolation {
	void m() {
		final var sb = new StringBuilder();
		do sb.append("y");
		while (sb.length() < 5);
		final var s = sb.toString();
		System.out.println(s);
	}
}
// === end ===

// === case: explicit_form_do_while_tier3 ===
class InputJitInefficiencyExplicitFormDoWhileTier3SliceViolation {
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

// === case: explicit_form_field_on_obj ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormFieldOnObjSliceViolation {
	String f;

	void m(InputJitInefficiencyExplicitFormFieldOnObjSliceViolation obj, List<String> list) {
		obj.f = "";
		final var sb = new StringBuilder();
		sb.append(obj.f);
		for (var x : list)
			sb.append(x);
		obj.f = sb.toString();
	}
}
// === end ===

// === case: explicit_form_field_this ===
// imports: java.util.List
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyExplicitFormFieldThisSliceViolation {
	String f;

	void m(List<String> list, String f) {
		this.f = f;
		for (var x : list)
			this.f = this.f + x;
		System.out.println(this.f);
	}
}
// === end ===

// === case: explicit_form_for_each ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormForEachSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(x);
		final var result = sb.toString();
		System.out.println(result);
	}
}
// === end ===

// === case: explicit_form_fqn_array_lhs ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormFqnArrayLhsSliceViolation {
	void m(int k, List<String> list) {
		final java.lang.String[] local = new java.lang.String[10];
		local[k] = "";
		final var sb = new StringBuilder();
		sb.append(local[k]);
		for (var x : list)
			sb.append(x);
		local[k] = sb.toString();
	}
}
// === end ===

// === case: explicit_form_fqn_type ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormFqnTypeSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.append(x);
		final var result = sb.toString();
		System.out.println(result);
	}
}
// === end ===

// === case: explicit_form_in_for_iterator ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyExplicitFormInForIteratorSliceViolation {
	void m(int n) {
		var s = "";
		for (var i = 0; i < n; s = s + i)
			System.out.println(i);
	}
}
// === end ===

// === case: explicit_form_middle ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormMiddleSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.insert(0, ">>").append(x);
		final var result = sb.toString();
		System.out.println(result);
	}
}
// === end ===

// === case: explicit_form_nested_loop_inner_index ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyExplicitFormNestedLoopInnerIndexSliceViolation {
	void m(int m, int n) {
		final var local = new String[n];
		for (var k = 0; k < m; ++k) {
			for (var i = 0; i < n; ++i)
				local[i] = local[i] + k;
		}
	}
}
// === end ===

// === case: explicit_form_nested_loop_outer_index ===
class InputJitInefficiencyExplicitFormNestedLoopOuterIndexSliceViolation {
	void m(int m, int n) {
		final var local = new String[m];
		for (var k = 0; k < m; ++k) {
			local[k] = "";
			final var sb = new StringBuilder();
			sb.append(local[k]);
			for (var i = 0; i < n; ++i)
				sb.append(i);
			local[k] = sb.toString();
		}
	}
}
// === end ===

// === case: explicit_form_reversed ===
// imports: java.util.List
class InputJitInefficiencyExplicitFormReversedSliceViolation {
	void m(List<String> list) {
		final var sb = new StringBuilder();
		for (var x : list)
			sb.insert(0, x);
		final var result = sb.toString();
		System.out.println(result);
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
		this.holder.value = "";
		final var sb = new StringBuilder();
		sb.append(this.holder.value);
		for (var x : list)
			sb.append(x);
		this.holder.value = sb.toString();
	}
}
// === end ===

// === case: explicit_form_var_from_method ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyExplicitFormVarFromMethodSliceViolation {
	void m(List<String> list) {
		var result = compute();
		for (var x : list)
			result = result + x;
		System.out.println(result);
	}

	private String compute() {
		return "x";
	}
}
// === end ===

// === case: explicit_form_while_loop ===
class InputJitInefficiencyExplicitFormWhileLoopSliceViolation {
	void m(boolean cond) {
		final var sb = new StringBuilder();
		while (cond) {
			sb.append(getNext());
			cond = sb.length() < 5;
		}
		final var result = sb.toString();
		System.out.println(result);
	}

	private String getNext() {
		return "x";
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
		do this.out = this.out + x;
		while (c);
	}
}
// === end ===

// === case: foreign_category_enum_values_array_lhs_does_not_borrow_concat_rewrite ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyForeignCategoryEnumValuesArrayLhsDoesNotBorrowConcatRewriteSliceViolation {
	enum Color {
		BLUE
	}

	int[] totals = new int[4];

	int m() {
		for (var i = 0; i < 3; ++i)
			totals[0] = totals[0] + Color.values().length;
		return totals[0];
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
			this.total = this.total + Color.values().length;
		return this.total;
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
			this.total = this.total + Pattern.compile("a").pattern().length();
		return this.total;
	}
}
// === end ===

// === case: structural_double_brace_fqn ===
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
class InputJitInefficiencyStructuralDoubleBraceFqnSliceViolation {
	void m() {
		final var list = new java.util.ArrayList<String>() {{
			add("a");
		}};
		System.out.println(list);
	}
}
// === end ===

// === case: structural_double_brace_list ===
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
// imports: java.util.ArrayList
class InputJitInefficiencyStructuralDoubleBraceListSliceViolation {
	void m() {
		final var list = new ArrayList<String>() {{
			add("a");
			add("b");
		}};
		System.out.println(list);
	}
}
// === end ===

// === case: structural_double_brace_map ===
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
// imports: java.util.HashMap
class InputJitInefficiencyStructuralDoubleBraceMapSliceViolation {
	void m() {
		final var map = new HashMap<String, String>() {{
			put("k", "v");
		}};
		System.out.println(map);
	}
}
// === end ===

// === case: structural_pattern_compile_in_constructor ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyStructuralPatternCompileInConstructorSliceViolation {
	private final Pattern instancePattern;

	InputJitInefficiencyStructuralPatternCompileInConstructorSliceViolation(String s) {
		final var p = Pattern.compile("\\d+");
		this.instancePattern = p;
		System.out.println(s);
	}
}
// === end ===

// === case: structural_reusable_date_time_formatter ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.time.format.DateTimeFormatter
// imports: java.util.Date
class InputJitInefficiencyStructuralReusableDateTimeFormatterSliceViolation {
	void m(Date d) {
		final var fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		System.out.println(fmt + " " + d);
	}
}
// === end ===

// === case: structural_reusable_decimal_format ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.text.DecimalFormat
class InputJitInefficiencyStructuralReusableDecimalFormatSliceViolation {
	void m(double n) {
		final var fmt = new DecimalFormat("#,##0.00");
		System.out.println(fmt.format(n));
	}
}
// === end ===

// === case: structural_reusable_pattern_compile ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyStructuralReusablePatternCompileSliceViolation {
	void m(String s) {
		final var matched = Pattern.compile("\\d+").matcher(s).matches();
		System.out.println(matched);
	}
}
// === end ===

// === case: structural_reusable_simple_date_format ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.text.SimpleDateFormat
// imports: java.util.Date
class InputJitInefficiencyStructuralReusableSimpleDateFormatSliceViolation {
	void m(Date d) {
		final var fmt = new SimpleDateFormat("yyyy-MM-dd");
		System.out.println(fmt.format(d));
	}
}
// === end ===